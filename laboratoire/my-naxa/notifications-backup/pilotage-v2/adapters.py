"""Isolated ports, no remote credentials. Synthetic archived items are NOT business rows."""
from fixtures import *
from pathlib import Path


def deny(func,*args):
    try:
        func(*args)
    except Refused:
        return
    raise AssertionError("not refused")


def send():
    p,_=fixture("widemeet")
    clock=Clock()
    partition,a,provider=lab(p,clock,":memory:")
    delivery=[]
    previous=None
    for who in ("A","B"):
        a.client=replace(a.client,user=who)
        a.client_ticket=a.login(a.client,{"open"})
        e=a.issue()
        assert partition.submit(a.staff_ticket,e)=="queued"
        assert partition.dispatch(a.worker_ticket,e)=="accepted"
        assert partition.dispatch(a.worker_ticket,e)=="accepted"
        assert provider.sent[-1][2]["notification_id"]==e
        delivery.append(dict(id=e,actor=who,project=provider.sent[-1][0],pkg=provider.sent[-1][1]))
        if previous:
            old,oldticket=previous
            deny(partition.open_notice,oldticket,old)
            deny(partition.open_notice,a.client_ticket,old)
            assert partition.inspect(a.staff_ticket,e)=="accepted"
            assert partition.open_notice(a.client_ticket,e)[-1]=="inbox"
            deny(partition.open_notice,a.client_ticket,e)
        else:
            previous=e,a.client_ticket
            a.version+=1
    assert len(provider.sent)==2
    partition.close()
    Path("issued.json").write_bytes(canonical(delivery))
    print("MN_HUB old_after_new_refused_same_installation")


class OwnerFixture(FakeOwnerPort):
    """Versioned synthetic preview index. Historical native formats verified separately."""
    max_bytes=4096
    def __init__(self,p,owner,product):
        super().__init__(p,owner)
        require((p.app,product) in (("fixture-owner","kiosko"),("fixture-vendor","grillad")))
        self.product=product
        self.google="local-one"
        self.approved=True
        self.offer=True
        self.table=[]
        self.write_count=0

    def consent(self,subject,scope):
        return self.approved and self.google=="local-one" and super().consent(subject,scope) and scope=="drive.file"

    def read_portable_snapshot(self,owner):
        require(self.offer and self.owner==owner and self.valid_schema(self.payload))
        return 1,self.payload

    def valid_schema(self,b):
        x=json.loads(b)
        return x.get("product")==self.product and x.get("owner")==asdict(self.owner) and (
            (self.product=="kiosko" and x["revision"]==1 and x["type"]=="requests") or
            (self.product=="grillad" and x["revision"] in (1,2,3) and x["type"]=="preview")
        )

    def snapshot(self,v):
        self.payload=canonical(dict(product=self.product,revision=v,owner=asdict(self.owner),
            type="requests" if self.product=="kiosko" else "preview",items=[ref()]))

    def stage_once(self,owner,generation,revision,pin,snapshot):
        require(self.valid_schema(snapshot) and self.consent(owner,"drive.file"))
        status=super().stage_once(owner,generation,revision,pin,snapshot)
        self.table=list(json.loads(self.staged[pin])["items"])
        self.write_count+=1
        return status


def instance(name,product,owner=None):
    p,_=fixture(name,"drive.file")
    h,a,_=lab(p,Clock(),":memory:")
    if owner:
        a.client=owner
        a.client_ticket=a.login(owner,{"backup","preview","confirm"})
    port=OwnerFixture(p,a.client,product)
    return h,a,port,OwnerBackup(h,a.client,port)


def backup():
    previous=None
    for name,product,versions in (("owner","kiosko",(1,1)),("vendor","grillad",(1,2,3))):
        h,a,d,b=instance(name,product)
        t=a.client_ticket
        d.snapshot(4)
        deny(b.backup,t,ref())
        d.snapshot(1)
        d.approved=False
        deny(b.backup,t,ref())
        d.approved=True
        for idx,v in enumerate(versions,1):
            d.snapshot(v)
            op=ref()
            if idx==1:
                d.lose_reply=True
                try:b.backup(t,op)
                except TimeoutError:pass
                else:raise AssertionError("simulated loss")
                d.lose_reply=False
                expected=json.loads(d.payload)["items"]
            assert b.backup(t,op)==idx
            assert b.backup(t,op)==idx
        if product=="kiosko":
            d.offer=False
            deny(b.backup,t,ref())
        # Historical reading remains separate from the right to create new backups.
        if previous:
            orig=d.objects[1],d.keys[1]
            d.objects[1],d.keys[1]=previous
            deny(b.preview,t,1)
            d.objects[1],d.keys[1]=orig
        previous=d.objects[1],d.keys[1]
        for change in ("user","site","organisation"):
            who=replace(a.client,user="elsewhere") if change=="user" else replace(a.client,tenant=replace(a.client.tenant,**{change:"elsewhere"}))
            other,ac,vault,reader=instance(name,product,who)
            vault.objects[1],vault.keys[1]=previous
            deny(reader.preview,ac.client_ticket,1)
            other.close()
        handle=b.preview(t,1)[0]
        d.google="other"
        deny(b.confirm,t,handle,True)
        d.google="local-one"
        d.consent_revision+=1
        deny(b.confirm,t,handle,True)
        handle=b.preview(t,1)[0]
        d.approved=False
        deny(b.confirm,t,handle,True)
        d.approved=True
        d.consent_revision+=1
        deny(b.confirm,t,handle,True)
        assert d.write_count==0
        handle=b.preview(t,1)[0]
        assert b.confirm(t,handle,True)=="staged" and d.table==expected and d.write_count==1
        deny(b.confirm,t,handle,True)
        assert len(d.objects)==len(versions) and d.write_count==1
        h.close()
        print("MN_DRIVE",product,"consent_owner_scope_version1_staged",len(versions))

if __name__=="__main__":
    send()
    import sys
    if "--route-only" not in sys.argv: backup()
