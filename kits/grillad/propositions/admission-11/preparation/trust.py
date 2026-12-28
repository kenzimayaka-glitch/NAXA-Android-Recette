"""Read-only offline attestation checks. Never creates a signature or authorises a release."""
import base64, hashlib, json, os, re, subprocess, tempfile
from pathlib import Path
from cryptography import x509
from cryptography.x509.oid import ObjectIdentifier
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey
from cryptography.exceptions import InvalidSignature

class Reject(Exception):
    pass

def need(condition, reason):
    if condition is not True:
        raise Reject(reason)

def sha(data):
    return hashlib.sha256(data).hexdigest()

def canonical(obj):
    return json.dumps(obj,sort_keys=True,ensure_ascii=False,allow_nan=False,separators=(',',':')).encode()

def parse(raw):
    def unique(items):
        out={}
        for k,v in items:
            need(k not in out,'duplicate')
            out[k]=v
        return out
    def invalid(_):
        raise Reject('constant')
    return json.loads(raw,object_pairs_hook=unique,parse_constant=invalid)

def equal(a,b,reason):
    need(canonical(a)==canonical(b),reason)

def detached(public, data, signature):
    # Verification only. The caller must provide a separately pinned public key.
    need(len(public)==32 and len(signature)==64,'detached-format')
    try:
        Ed25519PublicKey.from_public_bytes(public).verify(signature,data)
    except InvalidSignature:
        raise Reject('detached-signature') from None

def extension(cert,number,expected):
    # Fulcio UTF8String fields. Only accept a single canonical value.
    value=expected.encode()
    need(0<len(value)<256,'extension-length')
    encoded=b'\x0c'+(b'\x81' if len(value)>127 else b'')+bytes([len(value)])+value
    oid=ObjectIdentifier('1.3.6.1.4.1.57264.1.'+str(number))
    need(cert.extensions.get_extension_for_oid(oid).value.value==encoded,'fulcio-'+str(number))

def verify_bundle(cli,cli_sha,root,root_sha,artifact,bundle,context):
    # Only this low-level function is exercised with the external public control.
    binary=Path(cli)
    need(binary.is_absolute() and sha(binary.read_bytes())==cli_sha,'cli-pin')
    need(sha(root)==root_sha,'trust-root')
    need(type(artifact) is bytes and 0<len(artifact)<=16777216,'size')
    need(bundle['mediaType']=='application/vnd.dev.sigstore.bundle.v0.3+json','bundle-version')
    env=bundle['dsseEnvelope']
    need(len(env['signatures'])==1 and env['payloadType']=='application/vnd.in-toto+json','envelope')
    origin='https://github.com/'+context['repo']
    with tempfile.TemporaryDirectory() as td:
        d=Path(td)
        (d/'input').write_bytes(artifact)
        (d/'bundle.json').write_bytes(canonical(bundle)+b'\n')
        (d/'trust.jsonl').write_bytes(b''.join(canonical(parse(line))+b'\n' for line in root.splitlines() if line.strip()))
        args=[str(binary),'attestation','verify','input','--bundle','bundle.json','--custom-trusted-root','trust.jsonl',
              '--repo',context['repo'],'--cert-identity',context['san'],'--cert-oidc-issuer','https://token.actions.githubusercontent.com',
              '--predicate-type',context['type'],'--deny-self-hosted-runners','--source-ref','refs/heads/main',
              '--source-digest',context['control'],'--signer-digest',context['signer'],'--format','json']
        if context['visibility']=='private':
            args.append('--no-public-good')
        proc=subprocess.run(args,cwd=td,env={'HOME':td,'GH_CONFIG_DIR':td,'GH_NO_UPDATE_NOTIFIER':'1',
                            'GH_PROMPT_DISABLED':'1','PATH':'/usr/bin:/bin'},capture_output=True,timeout=30)
        if proc.returncode and context['visibility']=='public':
            msg=proc.stderr.lower()
            for term in ('unknown flag','unrecognized','no attestations','root','identity','signer','certificate','policy','issuer','bundle','digest','timestamp','transparency','unsupported'):
                if term.encode() in msg: print("VERIFY_DIAG "+term.upper())
        need(proc.returncode==0,'sigstore')
        result=parse(proc.stdout)
        need(type(result) is list and len(result)==1,'ambiguous')
    cert=x509.load_der_x509_certificate(base64.b64decode(bundle['verificationMaterial']['certificate']['rawBytes'],validate=True))
    for number,expected in {
        8:'https://token.actions.githubusercontent.com',9:context['san'],10:context['signer'],11:'github-hosted',
        12:origin,13:context['control'],14:'refs/heads/main',15:str(context['repo_id']),16:origin.rsplit('/',1)[0],
        17:str(context['owner_id']),18:origin+'/'+context['workflow']+'@refs/heads/main',19:context['control'],
        20:'workflow_dispatch',21:origin+'/actions/runs/'+str(context['run'])+'/attempts/1',22:context['visibility']
    }.items():
        extension(cert,number,expected)
    statement=parse(base64.b64decode(env['payload'],validate=True))
    need(statement['_type']=='https://in-toto.io/Statement/v1' and statement['predicateType']==context['type'],'type')
    equal(statement['subject'],[{'name':context['name'],'digest':{'sha256':sha(artifact)}}],'subject')
    return statement['predicate']

def verified_report(tools,lock,proc,run,artifact,bundle,claim):
    repo=lock['executor']['name']
    need(lock['executor']['private'] is True and lock['executor']['owner'] not in (287622093,337470304),'executor')
    need(repo not in ('kenzimayaka-glitch/NAXA','kenzimayaka-glitch/NAXA-Android-Recette'),'scope')
    context=dict(repo=repo,repo_id=lock['executor']['id'],owner_id=lock['executor']['owner'],visibility='private',
        control=lock['J'],signer=lock['J'],run=run,workflow=proc['path'],name='evidence.zip',
        san='https://github.com/'+repo+'/'+proc['path']+'@refs/heads/main',
        type='https://github.com/kenzimayaka-glitch/GrillaD/predicates/qualification/v1')
    value=verify_bundle(*tools,artifact,bundle,context)
    equal(value,claim,'predicate')
    return sha(artifact)
