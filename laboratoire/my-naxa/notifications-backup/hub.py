"""Offline My NAXA policy engine. Instantiate once per product and environment.
No credentials, OAuth client, HTTP route, network or Android code.
Caller injects verified, product-local ports. No implicit authority.
"""
from dataclasses import dataclass, asdict
import hashlib
import json
import os
import sqlite3
import threading
import uuid
from cryptography.hazmat.primitives.ciphers.aead import AESGCM


class Refused(Exception):
    pass


class Deferred(Exception):
    """Provider guarantees the request was NOT accepted."""


def require(ok):
    if not ok:
        raise Refused("not allowed")


def canonical(obj):
    return json.dumps(obj, separators=(",", ":"), sort_keys=True,
                      ensure_ascii=True, allow_nan=False).encode()


def digest(data):
    return hashlib.sha256(data).hexdigest()


def ref():
    return str(uuid.uuid4())


@dataclass(frozen=True)
class Tenant:
    environment: str
    app: str
    organisation: str
    site: str


@dataclass(frozen=True)
class Subject:
    tenant: Tenant
    user: str


@dataclass(frozen=True)
class Provider:
    environment: str
    app: str
    project: str
    principal: str
    package: str
    certificate: str
    brand: str
    icon: str
    # Tuples (domain event, local route), never URLs supplied by callers.
    routes: tuple
    receipt_evidence: str
    drive_scope: str = ""
    drive_approval: str = ""


def registry(providers):
    """Private reviewed allow-list. Only lab identities are executable in this kit."""
    checked = {}
    seen = set()
    for p in providers:
        require(p.environment in ("lab", "lab2") and p.app.startswith("fixture-"))
        name = p.app.removeprefix("fixture-")
        require(name in ("kiosko", "widemeet", "owner", "vendor"))
        prefix = "fixture-" + p.environment + "-" + name
        require(p.package == "invalid." + p.environment + "." + name)
        require(p.project == prefix + "-project" and p.principal == prefix + "-worker")
        require(p.certificate == prefix + "-cert")
        if name in ("kiosko","widemeet"):
            require(not p.drive_scope and not p.drive_approval)
        require(p.principal.startswith("fixture-") and p.receipt_evidence.startswith("fixture-"))
        require(all((p.brand, p.icon, p.certificate, p.routes)))
        require(p.drive_scope in ("", "drive.file", "drive.appdata"))
        require(bool(p.drive_scope) == bool(p.drive_approval))
        require(len(dict(p.routes)) == len(p.routes))
        require(all(route.isidentifier() and kind.isidentifier() for kind, route in p.routes))
        # Distinct application/environment execution principals, projects and package variants.
        for kind in ("project", "principal", "package"):
            pair = (kind, getattr(p, kind))
            require(pair not in seen)
            seen.add(pair)
        key = (p.environment, p.app)
        require(key not in checked)
        checked[key] = p
    return checked


@dataclass(frozen=True)
class Event:
    subject: Subject
    kind: str
    installation: str
    generation: int
    expires: int


class Partition:
    """All durable tables belong to this adapter only, never a global dispatcher.
    Session port returns (subject, set of actions, expiry, fresh_mfa_until).
    Provider and authority must independently validate generation at side effect.
    """
    def __init__(self, provider, authority, transport, db, now, quota=2):
        p = provider
        registry([p])
        require(transport.provider == p == authority.provider)
        require(quota > 0)
        self.p, self.auth, self.transport = p, authority, transport
        self.now, self.quota = now, quota
        self.lock = threading.RLock()
        self.db = sqlite3.connect(db, timeout=5, check_same_thread=False)
        self.db.executescript("""
            CREATE TABLE IF NOT EXISTS binding(singleton INTEGER PRIMARY KEY CHECK(singleton=1), pin TEXT);
            CREATE TABLE IF NOT EXISTS outbox(
              event TEXT PRIMARY KEY, pin TEXT, phase TEXT, retry INTEGER, attempts INTEGER,
              lease INTEGER, delivery TEXT);
            CREATE TABLE IF NOT EXISTS budgets(
              bucket TEXT, period INTEGER, used INTEGER, PRIMARY KEY(bucket,period));
        """)
        with self.db:
            pin = digest(canonical(asdict(p)))
            self.db.execute("INSERT OR IGNORE INTO binding VALUES (1,?)", (pin,))
            bound = self.db.execute("SELECT pin FROM binding").fetchone()[0]
        if bound != pin:
            self.db.close()
            raise Refused("wrong partition")

    def close(self):
        self.db.close()

    def session(self, ticket, action):
        record = self.auth.lookup(ticket)
        require(record is not None)
        actor, rights, end, fresh = record
        require(action in rights and self.now() < end and self.auth.active(actor))
        require((actor.tenant.environment, actor.tenant.app) == (self.p.environment, self.p.app))
        require(all(asdict(actor.tenant).values()) and actor.user)
        if action in ("submit", "inspect", "withdraw", "backup", "preview", "confirm"):
            require(self.now() < fresh)
        return actor

    def event(self, ticket, action, eid):
        actor = self.session(ticket, action)
        require(type(eid) is str and len(eid) == 36)
        e = self.auth.event(eid)
        require(e is not None and actor.tenant == e.subject.tenant)
        require(self.auth.mandate(actor, eid, action))
        require(e.kind in dict(self.p.routes))
        fp = digest(canonical(asdict(e)))
        row = self.db.execute("SELECT pin FROM outbox WHERE event=?", (eid,)).fetchone()
        require(row is None or row[0] == fp)
        return e, fp

    def eligible(self, e):
        return (0 < e.expires - self.now() <= 120 and self.auth.active(e.subject)
                and self.auth.opted_in(e.subject, e.kind)
                and self.auth.bound(e.subject, e.installation, e.generation))

    def submit(self, ticket, eid):
        # No client-supplied recipient, brand, route, message, project, token or topic.
        with self.lock, self.db:
            e, pin = self.event(ticket, "submit", eid)
            require(self.eligible(e))
            self.db.execute("INSERT OR IGNORE INTO outbox VALUES (?,?,'queued',0,0,0,NULL)", (eid, pin))
            phase, = self.db.execute("SELECT phase FROM outbox WHERE event=? AND pin=?", (eid, pin)).fetchone() or (None,)
            require(phase is not None)
            return phase

    def inspect(self, ticket, eid):
        with self.lock:
            self.event(ticket, "inspect", eid)
            row = self.db.execute("SELECT phase FROM outbox WHERE event=?", (eid,)).fetchone()
            require(row)
            return row[0]

    def withdraw(self, ticket, eid):
        with self.lock, self.db:
            self.event(ticket, "withdraw", eid)
            # Does not promise recall of messages accepted by the provider.
            return self.db.execute("""UPDATE outbox SET phase='cancelled' WHERE event=?
                AND phase IN ('queued','retry')""", (eid,)).rowcount == 1

    def _claim(self, ticket, eid):
        # Atomic reservation across processes. No retry after an ambiguous call.
        with self.db:
            self.db.execute("BEGIN IMMEDIATE")
            e, pin = self.event(ticket, "dispatch", eid)
            row = self.db.execute("SELECT phase,retry,attempts,lease FROM outbox WHERE event=?", (eid,)).fetchone()
            require(row)
            phase, retry, tries, lease = row
            now = self.now()
            if phase == "sending" and lease <= now:
                self.db.execute("UPDATE outbox SET phase='unknown' WHERE event=?", (eid,))
                return "unknown"
            if phase not in ("queued", "retry"):
                return phase
            if not self.eligible(e):
                self.db.execute("UPDATE outbox SET phase='closed' WHERE event=?", (eid,))
                return "closed"
            if now < retry:
                return "retry"
            # Independent ceilings per project and tenant, with a single transaction.
            buckets = ["project", digest(canonical(asdict(e.subject.tenant)))]
            period = now // 60
            for bucket in buckets:
                used = self.db.execute("SELECT used FROM budgets WHERE bucket=? AND period=?",
                                       (bucket, period)).fetchone()
                if used and used[0] >= self.quota:
                    return "quota"
            for bucket in buckets:
                self.db.execute("""INSERT INTO budgets VALUES(?,?,1)
                    ON CONFLICT(bucket,period) DO UPDATE SET used=used+1""", (bucket, period))
            self.db.execute("DELETE FROM budgets WHERE period<?", (period - 1,))
            self.db.execute("UPDATE outbox SET phase='sending', attempts=attempts+1,lease=? WHERE event=?",
                            (now + 15, eid))
            return e, tries + 1, pin

    def dispatch(self, ticket, eid):
        with self.lock:
            claim = self._claim(ticket, eid)
            if type(claim) is str:
                return claim
            e, tries, pin = claim
            receipt = None
            try:
                # Re-read permissions and registration immediately before handoff.
                again, current = self.event(ticket, "dispatch", eid)
                require(pin == current and self.eligible(again))
                # Port must validate the caller's binding atomically. Token resolved only by that port.
                receipt = self.transport.accept(ticket, eid, e, {
                    "app_id": self.p.app, "notification_id": eid
                }, e.expires - self.now())
                phase = "accepted" if receipt == eid else "unknown"
            except Deferred:
                phase = "retry" if tries < 3 else "closed"
            except Refused:
                phase = "closed"
            except Exception:
                phase = "unknown"
            with self.db:
                self.db.execute("""UPDATE outbox SET phase=?,retry=?,delivery=?
                   WHERE event=? AND phase='sending'""",
                   (phase, self.now()+2**tries, eid if phase == "accepted" else None, eid))
            return self.db.execute("SELECT phase FROM outbox WHERE event=?", (eid,)).fetchone()[0]

    def open_notice(self, ticket, eid):
        # Simulated authenticated client lookup. One-time resolution, no arbitrary URL.
        with self.lock, self.db:
            self.db.execute("BEGIN IMMEDIATE")
            e, _ = self.event(ticket, "open", eid)
            require(self.session(ticket, "open") == e.subject and self.eligible(e))
            require(self.auth.uses(ticket, e.installation, e.generation))
            require(self.db.execute("""UPDATE outbox SET phase='opened'
                WHERE event=? AND phase='accepted' AND delivery=?""", (eid, eid)).rowcount == 1)
            return self.p.package, self.p.brand, self.p.icon, dict(self.p.routes)[e.kind]

class OwnerBackup:
    """Runs in the owner's app boundary, separate from the My NAXA control plane.
    Driver owns its own private index, immutable objects and keyring. No OAuth tokens here.
    """
    def __init__(self, partition, owner, driver):
        require(driver.owner == owner and driver.provider == partition.p)
        require((owner.tenant.environment, owner.tenant.app) ==
                (partition.p.environment, partition.p.app))
        require(partition.p.drive_scope in ("drive.file", "drive.appdata") and partition.p.drive_approval)
        self.partition, self.owner, self.driver = partition, owner, driver
        self.previews = {}
        self.lock = threading.RLock()

    def _permit(self, ticket, action):
        p = self.partition
        require(p.session(ticket, action) == self.owner)
        require(p.auth.owner(self.owner))
        require(self.driver.consent(self.owner, p.p.drive_scope))
        require(self.driver.owner == self.owner and self.driver.provider == p.p)
        return self.driver.consent_revision

    def _aad(self, version, key_id, operation, schema):
        return canonical({"format": "owner-v1", "schema": schema, "sequence": version,
                          "key_id": key_id, "operation": operation, "owner": asdict(self.owner),
                          "provider": self.partition.p.project,
                          "package": self.partition.p.package, "scope": self.partition.p.drive_scope})

    def backup(self, ticket, operation):
        # Snapshot, encryption and transfer stay with owner. Input is a local operation handle.
        with self.lock:
            revision = self._permit(ticket, "backup")
            require(type(operation) is str and len(operation) == 36)
            d = self.driver
            previous = d.lookup(operation)
            if previous is not None:
                return previous
            require(d.can_upload())
            schema, raw = d.read_portable_snapshot(self.owner)
            require(type(schema) is int and schema == 1 and 0 < len(raw) <= d.max_bytes)
            version, key_id = d.latest() + 1, d.active_key()
            aad = self._aad(version, key_id, operation, schema)
            iv = os.urandom(12)
            enc = iv + AESGCM(d.key(key_id)).encrypt(iv, raw, aad)
            require(self._permit(ticket, "backup") == revision)
            # Port must implement create-only sequence + operation CAS, even after lost response.
            return d.create(self.owner, revision, (version, key_id, operation, schema), enc)

    def _read(self, version):
        require(type(version) is int and version > 0)
        header, enc = self.driver.fetch(self.owner, version)
        require(len(header) == 4 and header[0] == version and header[3] == 1)
        require(28 < len(enc) <= self.driver.max_bytes + 28)
        aad = self._aad(*header)
        try:
            plain = AESGCM(self.driver.key(header[1])).decrypt(enc[:12], enc[12:], aad)
        except Exception:
            raise Refused("archive not verified") from None
        require(self.driver.valid_schema(plain))
        return plain, digest(aad + enc)

    def preview(self, ticket, version):
        with self.lock:
            generation = self._permit(ticket, "preview")
            target = self.driver.local_revision()
            raw, pin = self._read(version)
            require(generation == self._permit(ticket, "preview"))
            handle = ref()
            self.previews.clear()
            self.previews[handle] = (ticket, version, pin, generation, target, self.partition.now() + 60)
            # Only the owner receives the local preview; never expose it to a staff dashboard.
            return handle, version, self.driver.summary(raw)

    def confirm(self, ticket, handle, confirmed):
        with self.lock:
            generation = self._permit(ticket, "confirm")
            spec = self.previews.pop(handle, None)
            require(confirmed is True and spec and ticket == spec[0])
            _, version, pin, revision, target, deadline = spec
            require(revision == generation and self.partition.now() < deadline)
            raw, actual = self._read(version)
            require(actual == pin and revision == self._permit(ticket, "confirm"))
            require(self.partition.now() < deadline)
            # Staging only. Do not overwrite cloud data or downgrade an installed schema.
            return self.driver.stage_once(self.owner, revision, target, pin, raw)
