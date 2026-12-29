import unittest
import tempfile
from concurrent.futures import ThreadPoolExecutor
from dataclasses import replace
from fixtures import *


class Case(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.path = temp.name + "/box.db"
        self.k, self.w = fixture("kiosko")[0], fixture("widemeet")[0]
        self.clock = Clock()
        self.h,self.a,self.s = lab(self.k,self.clock,self.path)
        self.addCleanup(self.h.close)
        self.i = self.a.issue()
        self.staff,self.worker,self.client = self.a.staff_ticket,self.a.worker_ticket,self.a.client_ticket
        self.no = lambda f,*args: self.assertRaises(Refused,f,*args)

    def queue(self):
        self.assertEqual(self.h.submit(self.staff,self.i),"queued")

    def deliver(self):
        self.queue()
        self.assertEqual(self.h.dispatch(self.worker,self.i),"accepted")

    def test_registry_and_partition(self):
        self.assertEqual(len(registry([self.k,self.w])),2)
        for attr in ("project","principal","package"):
            self.no(registry,[self.k,replace(self.w,**{attr:getattr(self.k,attr)})])
        self.no(registry,[replace(self.k,receipt_evidence="")])
        self.no(registry,[replace(self.k,environment="production")])
        self.no(registry,[replace(self.k,routes=(("notice","https://invalid"),))])
        self.no(registry,[replace(self.k,drive_scope="drive",drive_approval="fixture")])
        self.no(lab,self.w,self.clock,self.path)
        self.no(Partition,self.w,self.a,self.s,":memory:",self.clock)
        self.no(OwnerBackup,self.h,self.a.client,FakeOwnerPort(self.k,self.a.client))

    def test_two_projects(self):
        w,b,s = lab(self.w,self.clock,":memory:")
        self.addCleanup(w.close)
        j = b.issue()
        self.no(w.submit,self.staff,j)
        self.no(self.h.submit,self.staff,j)
        self.deliver()
        w.submit(b.staff_ticket,j)
        self.assertEqual(w.dispatch(b.worker_ticket,j),"accepted")
        self.assertEqual(self.h.inspect(self.staff,self.i),"accepted")
        for h,a,p,o,eid in ((self.h,self.a,self.k,self.s,self.i),(w,b,self.w,s,j)):
            self.assertEqual(o.sent,[(p.project,p.package,{"app_id":p.app,"notification_id":eid})])
            self.assertEqual(h.open_notice(a.client_ticket,eid),(p.package,p.brand,p.icon,dict(p.routes)["notice"]))
            self.no(h.open_notice,a.client_ticket,eid)
            self.assertEqual(h.submit(a.staff_ticket,eid),"opened")
            self.assertEqual(h.dispatch(a.worker_ticket,eid),"opened")
            self.assertEqual(len(o.sent),1)

    def test_no_crossing(self):
        tenant = self.a.client.tenant
        for key in ("organisation","site","app","environment"):
            bad=replace(self.a.staff,tenant=replace(tenant,**{key:"alien"}))
            self.no(self.h.submit,self.a.login(bad,{"submit"}),self.i)
        self.no(self.h.submit,self.client,self.i)
        self.no(self.h.dispatch,self.staff,self.i)
        self.no(self.h.inspect,ref(),self.i)
        self.queue()
        self.a.events[self.i]=replace(self.a.events[self.i],subject=replace(self.a.client,user="other"))
        self.no(self.h.dispatch,self.worker,self.i)
        self.assertFalse(self.s.sent)

    def test_withdraw_and_mfa(self):
        self.queue()
        self.no(self.h.withdraw,self.worker,self.i)
        self.assertTrue(self.h.withdraw(self.staff,self.i))
        self.assertEqual(self.h.dispatch(self.worker,self.i),"cancelled")
        self.assertFalse(self.s.sent)
        self.clock.value+=540
        self.no(self.h.submit,self.staff,self.a.issue())

    def test_cancel_before_send(self):
        for reason in ("revoked","opt-out","changed","expired","operator"):
            i=self.a.issue()
            self.h.submit(self.staff,i)
            if reason=="revoked": self.a.blocked.add(self.a.client)
            if reason=="opt-out": self.a.consent=False
            if reason=="changed": self.a.version+=1
            if reason=="expired": self.clock.value+=115
            if reason=="operator": self.a.blocked.add(self.a.staff)
            if reason=="operator": self.no(self.h.dispatch,self.worker,i)
            else: self.assertEqual(self.h.dispatch(self.worker,i),"closed")
            self.a.blocked.clear()
            self.a.consent=True
        self.assertFalse(self.s.sent)

    def test_recheck_on_open(self):
        self.deliver()
        self.no(self.h.open_notice,self.a.login(replace(self.a.client,user="other"),{"open"}),self.i)
        self.no(self.h.open_notice,self.a.login(self.a.client,{"open"}),self.i)
        self.a.version+=1
        self.no(self.h.open_notice,self.client,self.i)

    def test_competing_dispatchers(self):
        self.queue()
        peer=Partition(self.k,self.a,self.s,self.path,self.clock)
        self.addCleanup(peer.close)
        with ThreadPoolExecutor(max_workers=6) as pool:
            result=list(pool.map(lambda h:h.dispatch(self.worker,self.i),[self.h,peer]*5))
        self.assertIn("accepted",result)
        self.assertEqual(len(self.s.sent),1)

    def test_retry_quota_and_restart(self):
        self.queue()
        self.s.mode="busy"
        self.assertEqual(self.h.dispatch(self.worker,self.i),"retry")
        self.s.mode=None
        self.h.close()
        p=Partition(self.k,self.a,self.s,self.path,self.clock)
        self.addCleanup(p.close)
        self.assertEqual(p.dispatch(self.worker,self.i),"retry")
        self.clock.value+=2
        self.assertEqual(p.dispatch(self.worker,self.i),"accepted")
        x=self.a.issue()
        p.submit(self.staff,x)
        self.assertEqual(p.dispatch(self.worker,x),"quota")
        self.clock.value+=60
        self.assertEqual(p.dispatch(self.worker,x),"accepted")
        self.assertEqual(len(self.s.sent),2)

    def test_ambiguous_timeout(self):
        self.queue()
        self.s.mode="timeout"
        self.assertEqual(self.h.dispatch(self.worker,self.i),"unknown")
        self.assertEqual(self.h.dispatch(self.worker,self.i),"unknown")
        self.assertEqual(len(self.s.sent),1)

    def test_interrupt_no_repeat(self):
        self.queue()
        self.s.mode="crash"
        self.assertRaises(Interruption,self.h.dispatch,self.worker,self.i)
        p=Partition(self.k,self.a,self.s,self.path,self.clock)
        self.addCleanup(p.close)
        self.assertEqual(p.dispatch(self.worker,self.i),"sending")
        self.clock.value+=16
        self.assertEqual(p.dispatch(self.worker,self.i),"unknown")
        self.assertEqual(len(self.s.sent),1)


class Owner(unittest.TestCase):
    def setup_owner(self,p):
        h,a,s=lab(p,self.clock,":memory:")
        self.addCleanup(h.close)
        d=FakeOwnerPort(p,a.client)
        return OwnerBackup(h,a.client,d),d,a

    def setUp(self):
        self.clock=Clock()
        self.p=fixture("owner","drive.file")[0]
        self.b,self.d,self.a=self.setup_owner(self.p)
        self.t=self.a.client_ticket
        self.no=lambda f,*args:self.assertRaises(Refused,f,*args)
        self.op=ref()
        self.assertEqual(self.b.backup(self.t,self.op),1)

    def test_restore_owner(self):
        self.assertNotIn(self.d.payload,self.d.objects[1][1])
        self.assertEqual(self.b.backup(self.t,self.op),1)
        self.no(self.b.preview,self.a.staff_ticket,1)
        handle,version,info=self.b.preview(self.t,1)
        self.assertEqual(info,{"size":len(self.d.payload)})
        self.assertEqual(self.b.confirm(self.t,handle,True),"staged")
        self.assertEqual(list(self.d.staged.values()),[self.d.payload])
        self.no(self.b.confirm,self.t,handle,True)
        self.no(self.b.confirm,self.t,self.b.preview(self.t,1)[0],True)

    def test_authenticated_envelope_and_rotation(self):
        initial=self.d.objects[1]
        self.d.current=2
        self.d.keys[2]=os.urandom(32)
        self.assertEqual(self.b.backup(self.t,ref()),2)
        self.assertNotEqual(self.d.objects[2][1],initial[1])
        self.b.preview(self.t,1)
        self.b.preview(self.t,2)
        del self.d.keys[1]
        self.no(self.b.preview,self.t,1)
        self.b.preview(self.t,2)
        self.assertEqual(self.d.objects[1],initial)

    def test_foreign_and_tampered(self):
        h,enc=self.d.objects[1]
        for bad in (enc[:-1],enc[:-1]+bytes([enc[-1]^1]),bytes(12)+enc[12:]):
            self.d.objects[1]=(h,bad)
            self.no(self.b.preview,self.t,1)
        for field,val in enumerate((2,99,ref(),2)):
            header=list(h)
            header[field]=val
            self.d.objects[1]=(tuple(header),enc)
            self.no(self.b.preview,self.t,1)
        self.assertFalse(self.d.staged)

    def test_foreign_tenant_even_with_same_key(self):
        for field in ("app","site","organisation","user","environment","scope"):
            p=self.p
            if field=="app": p=fixture("vendor","drive.file")[0]
            if field=="environment": p=fixture("owner","drive.file","lab2")[0]
            if field=="scope": p=replace(p,drive_scope="drive.appdata")
            b,d,a=self.setup_owner(p)
            if field in ("site","organisation","user"):
                subject=replace(a.client,user="other") if field=="user" else replace(
                    a.client,tenant=replace(a.client.tenant,**{field:"other"}))
                a.client=d.owner=subject
                a.client_ticket=a.login(subject,{"preview"})
                b=OwnerBackup(b.partition,subject,d)
            d.keys=self.d.keys.copy()  # adversarial fixture, never allowed in production
            d.objects[1]=self.d.objects[1]
            self.no(b.preview,a.client_ticket,1)
            self.assertFalse(d.staged)

    def test_revocation_and_reauth(self):
        handle=self.b.preview(self.t,1)[0]
        self.d.scope=""
        self.no(self.b.preview,self.t,1)
        self.no(self.b.backup,self.t,ref())
        self.d.scope="drive.file"
        self.d.consent_revision+=1
        self.no(self.b.confirm,self.t,handle,True)
        self.a.blocked.add(self.a.client)
        self.no(self.b.preview,self.t,1)

    def test_conflict_expiry_and_cancel(self):
        for reason in ("cancel","expiry","local","changed"):
            handle=self.b.preview(self.t,1)[0]
            if reason=="expiry": self.clock.value+=60
            if reason=="local": self.d.revision+=1
            if reason=="changed":
                h,enc=self.d.objects[1]
                self.d.objects[1]=(h,enc[:-1])
            self.no(self.b.confirm,self.t,handle,reason!="cancel")
        self.assertFalse(self.d.staged)

    def test_quota_and_lost_reply(self):
        self.d.lose_reply=True
        second=ref()
        self.assertRaises(TimeoutError,self.b.backup,self.t,second)
        self.assertEqual(self.b.backup(self.t,second),2)
        self.d.limit=2
        self.no(self.b.backup,self.t,ref())
        self.assertEqual(len(self.d.objects),2)
        self.b.preview(self.t,1)


if __name__=="__main__":
    unittest.main()
