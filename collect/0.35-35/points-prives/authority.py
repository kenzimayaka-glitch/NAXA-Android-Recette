"""My NAXA / Collect. Unregistered adapter. No listener, credentials or default authority.
Ports are synchronous and authoritative, outside the applicant's control.
The backing repository must serialize all operations, including withdrawal.
"""
import base64
import re
import uuid
from dataclasses import dataclass
from hashlib import sha256

PRODUCT = 'cm.naxa.collect'
PATH = '/collect/v1/membership'
MIME = 'text/plain; charset=utf-8'


class Refused(Exception):
    pass


def require(ok):
    if not ok:
        raise Refused()


def identifier(value, random=False):
    try:
        u = uuid.UUID(value)
        return str(u) == value and u.int != 0 and (not random or u.version == 4)
    except (ValueError, TypeError, AttributeError):
        return False


@dataclass(frozen=True, repr=False)
class Scope:
    subject: str
    organisation: str
    site: str
    actor: str
    project: str
    publishable: str
    binding: str

    def valid(self):
        return all(identifier(v) for v in (
            self.subject, self.organisation, self.site, self.actor, self.binding
        )) and bool(re.fullmatch('[a-z0-9]{20}', self.project) and
                    re.fullmatch('sb_publishable_[A-Za-z0-9_-]{16,160}', self.publishable))

    def stamp(self):
        return sha256('\n'.join((PRODUCT, self.subject, self.organisation, self.site,
                                  self.actor, self.project, self.publishable, self.binding)).encode()).hexdigest()


def parse(body):
    require(type(body) is bytes and 0 < len(body) <= 160)
    try:
        fields = body.decode('utf-8', 'strict').split('\n')
    except UnicodeError:
        raise Refused() from None
    require(len(fields) == 5 and fields[:2] == ['collect-membership-v1', PRODUCT])
    op, ref, nonce = fields[2:]
    require(op in ('REQUEST', 'STATUS') and identifier(ref, True)
            and identifier(nonce, True) and ref != nonce)
    return op, ref, nonce


class Authority:
    def __init__(self, repo, directory, signer):
        # Never use the APK certificate or the notice key.
        require(signer.algorithm == 'SHA256withRSA' and 2048 <= signer.bits <= 6144
                and signer.purpose == 'collect-join')
        self.db, self.port, self.signer = repo, directory, signer

    def decide(self, staff_context, ref, action, decision_id, evidence):
        """Private control plane, never exposed through the five-line endpoint."""
        require(action in ('APPROVE', 'DENY', 'WITHDRAW') and identifier(ref, True)
                and identifier(decision_id, True) and identifier(evidence))
        with self.db.locked() as tx:
            row = tx.read(ref)
            require(row is not None and row.phase in (
                ('APPROVED',) if action == 'WITHDRAW' else ('PENDING',)))
            # The authority port verifies current product delegation, role, MFA,
            # freshness, exact subject, evidence and organisation/site under lock.
            grant = self.port.review(staff_context, PRODUCT, action, ref, row.subject, evidence)
            require(grant and grant.current and grant.mfa and grant.authorized
                    and grant.product == PRODUCT and grant.subject == row.subject
                    and grant.request == ref and grant.action == action
                    and grant.evidence == evidence and identifier(grant.operator)
                    and grant.operator != row.subject)
            tx.consume_decision(decision_id, evidence)
            if action == 'APPROVE':
                # One authoritative mapping only. No account/site creation.
                target = self.port.assignment(row.subject, ref)
                require(target and target.valid() and target.subject == row.subject
                        and target.actor != grant.operator and grant.stamp == target.stamp()
                        and self.port.permitted(PRODUCT, ref, target))
                tx.approve(ref, target.stamp())
            else:
                require(grant.stamp == row.stamp)
                tx.retire(ref, row.phase == 'APPROVED')
            tx.audit(ref, action, grant.operator, decision_id)
        if action == 'WITHDRAW':
            return self.drain(ref)
        return 'APPROVED' if action == 'APPROVE' else 'REVOKED'

    def drain(self, ref):
        # Durable tombstone first. Never report institutional closure before re-read.
        with self.db.locked() as tx:
            row = tx.read(ref)
            require(row and row.phase == 'REVOKED')
            if row.outstanding:
                if not self.port.invalidate_and_verify(PRODUCT, ref, row.subject, row.stamp):
                    return 'REVOCATION_PENDING'
                tx.confirm(ref)
                tx.audit(ref, 'CLOSED', None, None)
        return 'REVOKED'

    def exchange(self, transport_context, method, path, mime, body):
        require(method == 'POST' and path == PATH and mime.lower() == MIME)
        # Authentication belongs to the private transport, never a client header.
        subject = self.port.authenticate(transport_context, PRODUCT)
        require(identifier(subject))
        self.db.throttle(subject)
        op, ref, nonce = parse(body)
        with self.db.locked() as tx:
            tx.consume_nonce(nonce)
        retire = False
        with self.db.locked() as tx:
            require(subject == self.port.authenticate(transport_context, PRODUCT))
            row = tx.read(ref)
            if not row:
                require(op == 'REQUEST')
                tx.create(ref, subject)
                tx.audit(ref, 'REQUEST', None, None)
                row = tx.read(ref)
            require(row.subject == subject)
            state = row.phase
            require(state in ('PENDING', 'REVOKED', 'APPROVED'))
            if state == 'APPROVED':
                target = self.port.assignment(subject, ref)
                if not (target and target.valid() and target.subject == subject
                        and target.stamp() == row.stamp and self.port.permitted(PRODUCT, ref, target)):
                    tx.retire(ref, True)
                    tx.audit(ref, 'SCOPE_LOST', None, None)
                    state, retire = 'REVOKED', True
                else:
                    state = '\n'.join(('APPROVED', 'LOGIN', '120', target.organisation,
                                       target.site, target.actor, target.project, target.publishable))
            result = body + b'\n' + state.encode('utf-8')
            require(len(result) <= 3072)
        if retire:
            self.drain(ref)
        # Fail closed on signer failure. Retrying requires a new nonce.
        with self.db.locked() as tx:
            require(subject == self.port.authenticate(transport_context, PRODUCT))
            current = tx.read(ref)
            require(current and current.subject == subject and current.phase == state.split('\n')[0])
            if current.phase == 'APPROVED':
                current_target = self.port.assignment(subject, ref)
                require(current_target == target and current.stamp == target.stamp()
                        and self.port.permitted(PRODUCT, ref, target))
            proof = self.signer.sign(result)
            require(len(proof) == (self.signer.bits + 7) // 8)
            return result, {'Content-Type': MIME, 'Cache-Control': 'no-store',
                            'Content-Length': str(len(result)),
                            'X-Collect-Signature': base64.b64encode(proof).decode('ascii')}
