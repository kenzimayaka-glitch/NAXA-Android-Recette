"""Collect 35. Pure ports, no remote default. Only call from an authenticated private transport."""
from base64 import b64encode
from hashlib import sha256
from cryptography.hazmat.primitives import serialization as der, hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa
from authority import PRODUCT, require
import re

def public(key):
    require(isinstance(key,rsa.RSAPublicKey) and 2048<=key.key_size<=6144)
    raw=key.public_bytes(der.Encoding.DER,der.PublicFormat.SubjectPublicKeyInfo)
    require(re.fullmatch(rb'[A-Za-z0-9+/]{350,1024}={0,2}', b64encode(raw)))
    return raw

def parameters(admitted, resolve, excluded):
    # admitted must come from an independent protected review, never from the discovery response.
    require(admitted and set(admitted)=={'JOIN','NOTICE'} and excluded)
    require(admitted['JOIN'][0]!=admitted['NOTICE'][0])
    values={}
    seen=set(excluded)
    for purpose in ('JOIN','NOTICE'):
        host,version,digest=admitted[purpose]
        require(host and len(host)<=253 and re.fullmatch(r'([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?[.])+[a-z]{2,63}',host))
        require(not host.endswith(('.local','.invalid','.example','.test','.localhost')) and version)
        material=public(resolve(PRODUCT,purpose,version))
        pin=sha256(material).hexdigest()
        require(pin==digest and pin not in seen)
        seen.add(pin)
        values['NAXA_COLLECT_'+purpose+'_HOST']=host
        values['NAXA_COLLECT_'+purpose+'_SPKI']=b64encode(material).decode('ascii')
    return values

class SignPort:
    def __init__(self,role,key,operation):
        require(role in ('JOIN','NOTICE'))
        public(key)
        self.algorithm='SHA256withRSA'
        self.purpose='collect-'+role.lower()
        self.role=role
        self.key=key
        self.bits=key.key_size
        self.op=operation
    def sign(self,raw):
        contract,limit={'JOIN':(b'collect-membership-v1',3072),'NOTICE':(b'collect-release-v1',16384)}[self.role]
        require(raw.startswith(contract+b'\n'+PRODUCT.encode()+b'\n') and len(raw)<=limit)
        proof=self.op(raw)
        self.key.verify(proof,raw,padding.PKCS1v15(),hashes.SHA256())
        return proof

class PrivateIngress:
    def __init__(self, resolve, directory, db):
        self.resolve,self.directory,self.db=resolve,directory,db
    def context(self, socket, headers):
        require(not any(k.lower() in ('authorization','cookie','forwarded','x-collect-subject')
            or k.lower().startswith(('x-forwarded-','cf-access-','x-client-cert')) for k in headers))
        der_peer=socket.getpeercert(binary_form=True)
        require(der_peer)
        ctx=self.resolve(sha256(der_peer).digest())
        require(ctx is not None and self.directory.authenticate(ctx,PRODUCT))
        return ctx
    def audience(self, ctx, ref):
        # Call for each read, including Range. Isolated institution-bound test audience.
        subject=self.directory.authenticate(ctx,PRODUCT)
        require(subject and ref)
        with self.db.locked() as tx:
            row=tx.read(ref)
            require(row and row.subject==subject and row.phase=='APPROVED' and not row.outstanding)
            scope=self.directory.assignment(subject,ref)
            require(scope and scope.subject==subject and scope.valid() and self.directory.permitted(PRODUCT,ref,scope))
            require(row.stamp==scope.stamp())
