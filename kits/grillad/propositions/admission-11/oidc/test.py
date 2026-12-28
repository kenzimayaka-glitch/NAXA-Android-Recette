"""Bench only. Controlled values printed, no credentials, payloads, URLs or claims."""
import os,sys,subprocess,time,urllib.error
import proof,book,jwt_lab as jwt
from trust import Reject,need,equal,sha,canonical
from collector import GitHub

count=0
def deny(reason,f,*args):
    global count
    try: f(*args)
    except Reject as e:
        equal(str(e),reason,'wrong-rejection')
        count+=1
    else: raise Reject('accepted')

def private(c):
    need(c['repository_visibility']=='private','public')
    raise Reject('unapproved')

def main():
    env=os.environ
    opts={k:env.pop(k) for k in ('ACTIONS_ID_TOKEN_REQUEST_TOKEN','ACTIONS_ID_TOKEN_REQUEST_URL')}
    token=env.pop('GH_TOKEN')
    binding=dict(id=int(env['GITHUB_RUN_ID']),sha=env['GITHUB_SHA'],path='.github/workflows/grillad-android-oidcverify11.yml')
    api=GitHub(proof.REPO,token)
    current=api.get('/actions/runs/'+str(binding['id']))
    equal([current['repository']['id'],current['head_repository']['id'],current['head_sha'],current['path'],
           current['run_attempt'],current['head_branch'],current['event'],current['status']],
          [proof.RID,proof.RID,binding['sha'],binding['path'],1,proof.BRANCH,'push','in_progress'],'issuer-run')
    print('LAB_CURRENT_API')
    body=dict(proof.collect(token,deny),broker=binding)
    del token,api
    print('LAB_API_NEGATIVE',count)
    jwks=jwt.keys()
    print('LAB_DISCOVERY_JWKS')
    isolated={'PATH':env['PATH']}
    child=subprocess.Popen([sys.executable,'-I','-B','receipt.py'],env=isolated,stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
    pub=bytes.fromhex(child.stdout.readline().strip())
    need(len(pub)==32,'receipt-key')
    pin=sha(pub)
    body['verifier']=pin
    db=book.ledger('lab.db')
    nonce,start,aud=book.challenge(db,body)
    deny('duplicate-request',book.challenge,db,body)
    cmd="import sys,os;sys.path.insert(0,os.getcwd());import jwt_lab;sys.stdout.write(jwt_lab.issue(sys.argv[1]))"
    request=subprocess.run([sys.executable,'-I','-B','-c',cmd,aud],env=dict(isolated,**opts),
                           stdout=subprocess.PIPE,stderr=subprocess.DEVNULL,timeout=15)
    del opts
    need(request.returncode==0,'mint')
    raw=request.stdout.decode('ascii')
    del request
    c=jwt.signed(raw,jwks)
    i=raw.rindex('.')+1
    deny('signature',jwt.signed,raw[:i]+('A' if raw[i]!='A' else 'B')+raw[i+1:],jwks)
    deny('kid',jwt.signed,raw,[])
    del raw,jwks
    now=int(time.time())
    jti=jwt.validate(c,binding,aud,start,now)
    print('LAB_GITHUB_RS256_LIVE_OK')
    deny('public',private,c)
    for name in ('repository','repository_id','repository_owner','repository_owner_id','repository_visibility',
                 'event_name','workflow_ref','workflow_sha','ref','ref_type','sha','run_id','run_attempt','runner_environment'):
        deny('claim-'+name,jwt.validate,dict(c,**{name:'other'}),binding,aud,start,now)
    deny('subject',jwt.validate,dict(c,sub='other'),binding,aud,start,now)
    deny('iss',jwt.validate,dict(c,iss='other'),binding,aud,start,now)
    for k in ('origin','execution','broker','verifier'):
        deny('aud',jwt.validate,c,binding,jwt.audience(nonce,dict(body,**{k:None})),start,now)
    deny('aud',jwt.validate,c,binding,jwt.audience('other',body),start,now)
    deny('time',jwt.validate,c,binding,aud,start,c['exp'])
    deny('time',jwt.validate,dict(c,nbf=now+1),binding,aud,start,now)
    deny('time',jwt.validate,c,binding,aud,start,start+90)
    print('LAB_IDENTITY_AND_CONTEXT_REFUSALS',count)
    old=book.chain(db)
    deny('challenge',book.consume,db,nonce,dict(body,commercial=True),jti,now,c['exp'],old)
    checkpoint=book.consume(db,nonce,body,jti,int(time.time()),c['exp'],old)
    db.close()
    db=book.ledger('lab.db')
    deny('used',book.consume,db,nonce,body,jti,now,c['exp'],checkpoint)
    other=dict(body,extra=True)
    n,t,_=book.challenge(db,other)
    deny('replay',book.consume,db,n,other,jti,t,c['exp'],checkpoint)
    del c,jti
    msg=dict(kind='lab-only',commercial=False,response=body,checkpoint=checkpoint,challenge=aud,verified=now)
    digest=sha(canonical(msg))
    sig=bytes.fromhex(child.communicate(digest+'\n',timeout=5)[0].strip())
    equal(child.returncode,0,'isolated')
    book.check(pin,pub,msg,sig,checkpoint)
    deny('pin',book.check,'0'*64,pub,msg,sig,checkpoint)
    deny('detached-signature',book.check,pin,pub,dict(msg,commercial=True),sig,checkpoint)
    deny('detached-signature',book.check,pin,pub,msg,bytes(64),checkpoint)
    db.execute('update history set t=t+1')
    deny('checkpoint',book.check,pin,pub,msg,sig,book.chain(db))
    db.execute('delete from history')
    deny('checkpoint',book.check,pin,pub,msg,sig,book.chain(db))
    db.close()
    print('LAB_REPLAY_LEDGER_RECEIPT_OK')
    print('LAB_PUBLIC',pub.hex().upper())
    print('LAB_DIGEST',digest.upper())
    print('LAB_SIGNATURE',sig.hex().upper())
    print('LAB_REJECTED',count)
    print('LAB_NO_RELEASE_NO_APK')
    print('LAB_FINISHED')

try: main()
except Reject as e:
    print('LAB_FAIL',str(e).upper().replace('-','_'))
    raise
except urllib.error.HTTPError as e:
    print('LAB_HTTP',e.code)
    raise
