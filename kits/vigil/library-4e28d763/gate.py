"""Inactive private handoff contract. No network, GitHub, Library, ADB or signing access."""
import hashlib, hmac, json, os
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.hkdf import HKDF

class Refused(Exception): pass
def need(condition, code):
    if not condition: raise Refused(code)
def canonical(o):
    return json.dumps(o,sort_keys=True,separators=(',',':'),ensure_ascii=True,allow_nan=False).encode('ascii')
def sha(data): return hashlib.sha256(data).hexdigest()
def fp(pub): return sha(pub.public_bytes(serialization.Encoding.Raw,serialization.PublicFormat.Raw))
def fresh(): return X25519PrivateKey.generate()

# The independently checked approval is never taken from an incoming package.
def authorize(pinned, observed, now):
    need(canonical(pinned)==canonical(observed),'binding')
    need(pinned['attempt']==1 and pinned['event']=='push','attempt')
    need(pinned['issued']<=now<pinned['deadline']<=pinned['issued']+900,'window')
    need(pinned['protected'] is True and pinned['upstream']=='success' and pinned['issuerVerified'] is True,'provenance')
    need(pinned['code']==5 and pinned['version']=='0.1.4','version')
    need(len({pinned['buildJob'],pinned['signJob'],pinned['installJob']})==3,'separation')
    need(pinned['visibility']=='personal-private' and pinned['shared'] is False,'privacy')
    need(pinned['sender']!=pinned['receiver'],'parties')
    need(0<pinned['size']<=49000000,'size')
    need(all(isinstance(v,(str,bool,int)) and str(v) for v in pinned.values()),'unbound')

def install_gate(p,evidence):
    need(len(evidence)==2 and sorted(r['api'] for r in evidence)==[26,35],'apis')
    for r in evidence:
        need(r['isolated'] is True and r['debuggable'] is False,'isolation')
        need(r['package']==p['package'] and r['cert']==p['cert'] and r['oldCert']==p['cert'],'identity')
        need((r['oldCode'],r['newCode'])==(4,5) and r['oldBase']==p['oldSha'],'previous')
        need(r['cleanBase']==r['upgradedBase']==p['sha'],'installed')
        need(r['freshLaunch'] is True and r['upgradeLaunch'] is True and r['noUninstallDuringUpgrade'] is True,'launch')
        for name in ('uid','firstInstallTime','preferences'):
            need(r[name][0] and r[name][0]==r[name][1],'retention')

def codec(priv,peer,p,direction,sending):
    outgoing=direction=='file'
    need(direction in ('file','readback'),'direction')
    local,remote=('sender','receiver') if outgoing==sending else ('receiver','sender')
    need(fp(priv.public_key())==p[local] and fp(peer)==p[remote],'peer')
    context=canonical(['VIGIL-LIBRARY/1',direction,p])
    shared=priv.exchange(peer)
    k=HKDF(algorithm=hashes.SHA256(),length=32,salt=None,info=context).derive(shared)
    return AESGCM(k),context

def seal(priv,peer,p,direction,data):
    a,ctx=codec(priv,peer,p,direction,True)
    iv=os.urandom(12)
    return iv+a.encrypt(iv,data,ctx)
def unseal(priv,peer,p,direction,blob):
    a,ctx=codec(priv,peer,p,direction,False)
    need(28<=len(blob)<=49000028,'framing')
    try: return a.decrypt(blob[:12],blob[12:],ctx)
    except Exception: raise Refused('authentication') from None

def valid_payload(p,b):
    need(len(b)==p['size'] and hmac.compare_digest(sha(b),p['sha']),'bytes')

def issue(p,observed,proof,clock,key,recipient,payload,ledger):
    authorize(p,observed,clock())
    install_gate(p,proof)
    need(sha(canonical(proof))==p['installProof'],'proof')
    valid_payload(p,payload)
    blob=seal(key,recipient,p,'file',payload)
    need(ledger.issue(p,clock()),'replay')
    return blob

def verify_copy_meta(p,m):
    need(set(m)=={'owner','visibility','shared','name','libraryId','fileId','versionId','size'},'fields')
    for k in ('owner','visibility','shared','name','size'):
        need(m[k]==p[k],'destination')
    for k in ('libraryId','fileId','versionId'):
        need(type(m[k]) is str and 0<len(m[k])<256,'locator')

def receive(p,observed,clock,recipient,sender,blob,archive,ledger):
    authorize(p,observed,clock())
    archive.assert_private_target(p)
    payload=unseal(recipient,sender,p,'file',blob)
    valid_payload(p,payload)
    need(ledger.claim(p,clock()),'replay')
    try:
        authorize(p,observed,clock())
        created=archive.create_exclusive(p,payload)
        verify_copy_meta(p,created)
        # Require independent re-fetch by immutable identity, not a local upload cache.
        retrieved,copy=archive.download_version(dict(created))
        need(canonical(created)==canonical(retrieved),'version')
        valid_payload(p,copy)
        need(hmac.compare_digest(payload,copy),'readback')
        authorize(p,observed,clock())
        result={'copy':retrieved,'scope':sha(canonical(p)),'digest':sha(copy),
                'challengeDigest':sha(bytes.fromhex(p['challenge'])+copy),'kind':p['domain']}
        reply=seal(recipient,sender,p,'readback',canonical(result))
        need(ledger.record(p,sha(reply),clock()),'closed')
        return reply
    except Exception:
        ledger.quarantine(p)
        raise

def accept(p,observed,clock,sender,recipient,reply,expected,original,ledger):
    authorize(p,observed,clock())
    valid_payload(p,original)
    verify_copy_meta(p,expected)
    answer=json.loads(unseal(sender,recipient,p,'readback',reply))
    target={'copy':expected,'scope':sha(canonical(p)),'digest':sha(original),
            'challengeDigest':sha(bytes.fromhex(p['challenge'])+original),'kind':p['domain']}
    need(hmac.compare_digest(canonical(answer),canonical(target)),'confirmation')
    need(ledger.consume(p,sha(reply),clock()),'replay')
