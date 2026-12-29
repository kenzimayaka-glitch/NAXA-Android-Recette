"""Laboratory ports only. No Firebase, credential, service token, Drive client or network."""
from dataclasses import replace
from hub import *


def fixture(name, scope="", environment="lab"):
    label, icon, channel, route = {
        "kiosko": ("Kiosko", "stat_notify_more", "kiosko_attention", "workspace"),
        "widemeet": ("WideMeet", "ic_dialog_info", "widemeet-notices", "inbox"),
        "owner": ("Test Owner", "owner", "owner", "home"),
        "vendor": ("Test Vendor", "vendor", "vendor", "home"),
    }[name]
    ident = "fixture-" + environment + "-" + name
    return Provider(environment, "fixture-"+name, ident+"-project", ident+"-worker",
                    "invalid."+environment+"."+name, ident+"-cert", label, icon,
                    (("notice",route),), "fixture-only", scope, "lab" if scope else ""), channel


class Clock:
    value = 600
    def __call__(self):
        return self.value


class LocalAuthority:
    def __init__(self, p, clock):
        self.provider, self.clock = p, clock
        tenant = Tenant(p.environment,p.app,"org1","site1")
        self.client = Subject(tenant,"user1")
        self.staff = Subject(tenant,"agent1")
        self.worker = Subject(tenant,p.principal)
        self.version = 1
        self.blocked = set()
        self.consent = True
        self.events, self.grants, self.sessions = {}, {}, {}
        self.staff_ticket = self.login(self.staff, {"submit","inspect","withdraw"})
        self.worker_ticket = self.login(self.worker, {"dispatch"})
        self.client_ticket = self.login(self.client, {"open","backup","preview","confirm"})

    def login(self, actor, rights):
        t = ref()
        self.sessions[t] = (actor,rights,self.clock()+900,self.clock()+540)
        return t

    def issue(self):
        i = ref()
        self.events[i] = Event(self.client,"notice","device1",self.version,self.clock()+115)
        self.grants[i] = (self.client,self.staff,self.worker)
        return i

    def lookup(self, ticket): return self.sessions.get(ticket)
    def active(self, actor): return actor not in self.blocked
    def owner(self, actor): return actor == self.client
    def event(self, i): return self.events.get(i)
    def mandate(self, actor, eid, action):
        allowed = self.grants.get(eid)
        return (allowed and self.events[eid].subject == allowed[0] and self.active(allowed[1])
                and actor == allowed[{"open":0,"dispatch":2}.get(action,1)])
    def opted_in(self, subject, kind): return self.consent and subject == self.client and kind=="notice"
    def bound(self, subject, device, generation):
        return subject == self.client and device == "device1" and self.version == generation
    def uses(self, ticket, device, generation):
        return ticket == self.client_ticket and self.bound(self.client,device,generation)


class Interruption(BaseException):
    pass


class FakeProvider:
    def __init__(self, auth):
        self.auth, self.provider = auth, auth.provider
        self.sent, self.mode = [], None

    def accept(self, ticket, eid, event, payload, ttl):
        a = self.auth
        require(ticket == a.worker_ticket and a.provider == self.provider)
        require(a.active(a.worker) and a.active(event.subject) and a.clock() < a.lookup(ticket)[2])
        require(a.mandate(a.worker,eid,"dispatch") and event == a.event(eid))
        require(a.opted_in(event.subject,event.kind) and a.bound(event.subject,event.installation,event.generation))
        require(payload == {"notification_id":eid,"app_id":self.provider.app} and 0 < ttl <= 120)
        if self.mode == "busy": raise Deferred()
        self.sent.append((self.provider.project,self.provider.package,payload))
        if self.mode == "timeout": raise TimeoutError()
        if self.mode == "crash": raise Interruption()
        return eid


class FakeOwnerPort:
    max_bytes = 256
    def __init__(self, p, subject):
        self.provider, self.owner = p, subject
        self.scope, self.consent_revision = p.drive_scope, 1
        self.objects, self.operations = {}, {}
        self.keys, self.current = {1:os.urandom(32)}, 1
        self.limit, self.revision = 3, 0
        self.staged, self.payload = {}, b"lab:private-snapshot-1"
        self.lose_reply = False

    def consent(self, subject, scope): return self.owner == subject and self.scope == scope
    def key(self,k):
        require(k in self.keys)
        return self.keys[k]
    def active_key(self): return self.current
    def can_upload(self): return self.latest() < self.limit
    def lookup(self,operation): return self.operations.get(operation)
    def latest(self): return len(self.objects)
    def read_portable_snapshot(self,owner):
        require(owner == self.owner)
        return 1,self.payload
    def valid_schema(self,b): return b.startswith(b"lab:")
    def summary(self,b): return {"size": len(b)}
    def create(self, owner, revision, header, ciphertext):
        version,k,op,schema = header
        require(owner==self.owner and revision==self.consent_revision and self.scope==self.provider.drive_scope)
        require(self.can_upload() and version==self.latest()+1 and op not in self.operations)
        self.objects[version] = (header,ciphertext)
        self.operations[op] = version
        if self.lose_reply: raise TimeoutError()
        return version
    def fetch(self, owner, version):
        require(owner == self.owner and version in self.objects)
        return self.objects[version]
    def local_revision(self): return self.revision
    def stage_once(self, owner, generation, revision, pin, snapshot):
        require(owner == self.owner and self.consent_revision == generation and revision == self.revision)
        require(self.scope == self.provider.drive_scope and pin not in self.staged)
        self.staged[pin] = snapshot
        self.revision += 1
        return "staged"


def lab(p,clock,path):
    auth = LocalAuthority(p,clock)
    provider = FakeProvider(auth)
    return (Partition(p,auth,provider,path,clock),auth,provider)


def export_packets():
    # Same dispatch entry point as the policy suite. No emulator or app receives an access token.
    from pathlib import Path
    profiles = [fixture("kiosko"), fixture("widemeet")]
    registry([p for p,_ in profiles])
    packets = []
    for p,channel in profiles:
        hub,a,s = lab(p,Clock(),":memory:")
        i = a.issue()
        require(hub.submit(a.staff_ticket,i) == "queued")
        require(hub.dispatch(a.worker_ticket,i) == "accepted")
        project,package,data = s.sent[0]
        require(project==p.project and package==p.package)
        j = a.issue()
        hub.submit(a.staff_ticket,j)
        require(hub.dispatch(a.worker_ticket,j) == "accepted")
        packets.append({"second":s.sent[1][2],"project":project,"package":package,"channel":channel,"brand":p.brand,
                        "icon":p.icon,"route":dict(p.routes)["notice"],"data":data})
        hub.close()
    for pos,packet in enumerate(packets):
        # Provider-specific data payload, no notification block or remote UI instructions.
        epoch=ref()
        for field in ("data","second"):
            event_id=packet[field]["notification_id"]
            packet[field] = ({"event":"kiosko_attention","epoch":epoch,"delivery":event_id}
                if packet["package"]=="invalid.lab.kiosko" else
                {"app_id":"WIDEMEET","notification_id":event_id})
        if pos==0:
            packet["binding"]=epoch
    for pos,packet in enumerate(packets):
        name = packet["package"].split(".")[-1]
        folder = Path("mobile/src") / name / "assets"
        folder.mkdir(parents=True,exist_ok=True)
        (folder/"local.json").write_bytes(canonical(packet))
        (folder/"foreign.json").write_bytes(canonical(packets[1-pos]))


if __name__ == "__main__":
    export_packets()
