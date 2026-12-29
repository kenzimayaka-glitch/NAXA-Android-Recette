# Embedded on fresh runners only. No checkout, candidate code or build credentials here.
import zlib, base64, io, os, pathlib, subprocess, sys, zipfile
P=pathlib.Path
env=os.environ
root=P(env['RUNNER_TEMP'])
os.umask(0o077)
os.chdir(root)
def api(path):
    return subprocess.run(['gh','api','repos/'+REPO+'/'+path],capture_output=True,check=True,timeout=100).stdout

def pages(path,key):
    for n in range(1,101):
        res=parse(api(path+('&' if '?' in path else '?')+'per_page=100&page='+str(n)))[key]
        yield from res
        if len(res)<100:return
    raise ValueError('incomplete pagination')

def call(*args,data=None):
    # Never propagate GitHub or signing credentials to SDK or CMS utilities.
    safe={k:env[k] for k in ('PATH','HOME','LANG','JAVA_HOME','ANDROID_HOME') if k in env}
    return subprocess.run(args,input=data,capture_output=True,check=True,timeout=120,env=safe).stdout

def unseal(data):
    return call('openssl','cms','-decrypt','-binary','-inform','DER','-recip','cert','-inkey','transport',data=data)

def transfer(run,name,files,expected=None):
    items=pages('actions/runs/%d/artifacts'%run,'artifacts')
    num,sha=artifact(items,name+'-'+str(run),run,expected)
    data=api('actions/artifacts/%d/zip'%num)
    need(digest(data)==sha,'corrupt archive')
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        need(sorted(z.namelist())==sorted(files) and sum(i.file_size for i in z.infolist())<=400000000,'bad envelope')
        return {key:z.read(key) for key in files}

def output(key,value):
    with open(env['GITHUB_OUTPUT'],'a') as out:
        print(key+'='+value,file=out)

def signed(apk,row,code):
    tools=max((p for p in (P(env['ANDROID_HOME'])/'build-tools').iterdir()
               if re.fullmatch(r'\d+\.\d+\.\d+',p.name) and (p/'apksigner').exists()),
               key=lambda p:tuple(map(int,p.name.split('.'))))
    info=call(tools/'aapt','dump','badging',apk)
    package(info,row,code)
    out=call(tools/'apksigner','verify','--verbose','--print-certs',apk).decode()
    need(re.search(r'(?m)^Verified using v[23](?:\.1)? scheme.*: true\s*$',out)
         and re.findall(r'(?m)^Signer #\d+ certificate SHA-256 digest: (\w+)',out)==[row['cert']],'cert')

def package(info,row,code):
    x=re.search(rb"(?m)^package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'",info)
    need(x and x[1].decode()==row['package'] and int(x[2])==code and
         (code!=row['code'] or x[3].decode()==row['version']) and
         b'application-debuggable' not in info and b'application-testOnly' not in info,'package')

def main():
    batch_id=env['LOCK']
    hexid(batch_id)
    need(env['GITHUB_REPOSITORY']==REPO and env['GITHUB_REF']=='refs/heads/main'
         and env['GITHUB_EVENT_NAME']=='workflow_dispatch' and env['GITHUB_RUN_ATTEMPT']=='1','context')
    head=env['GITHUB_SHA']
    need(parse(api('git/ref/heads/main'))['object']['sha']==head,'main moved')
    reviewed=parse(api('contents/.github/android/approved.sha256?ref='+head))
    need(base64.b64decode(reviewed['content']).decode().strip()==batch_id,'not admitted')
    sealed=base64.b64decode(env.pop('BUNDLE'),validate=True)
    need(digest(sealed)==batch_id,'wrong admission')
    for name,key in [('transport','TRANSPORT_KEY'),('cert','TRANSPORT_CERT')]:
        P(name).write_bytes(base64.b64decode(env.pop(key),validate=True))
    doc=parse(zlib.decompress(unseal(sealed)))
    rows=batch(doc['batch'],CATALOG,doc['history'])
    current=int(env['GITHUB_RUN_ID'])
    previous=env.get('RESUME','')
    run=int(previous) if previous else current
    positive(run)
    mode=env['MODE']
    if mode=='select':
        if not previous:
            for x in pages('actions/workflows/android-portfolio.yml/runs?event=workflow_dispatch&branch=main','workflow_runs'):
                need(x['display_title']!='sign-'+batch_id or x['id']==current,'already attempted')
        else:
            x=parse(api('actions/runs/'+str(run)))
            need(x['status']=='completed' and x['display_title']=='sign-'+batch_id and x['head_sha']==head
                 and x['path']==PATH and x['run_attempt']==1 and x['head_branch']=='main'
                 and x['repository']['full_name']==x['head_repository']['full_name']==REPO
                 and x['event']=='workflow_dispatch','wrong previous signing run')
        output('matrix',encode({'include':[dict(app=a,**CATALOG[a]) for a in sorted(rows)]}).decode())
        return
    app=env['APP']
    row=rows[app]
    b=row['build']
    origin(parse(api('actions/runs/'+str(b['run']))),b)
    files=transfer(b['run'],'input-'+app,['unsigned.cms','previous.cms'],b['zip'])
    pin=parse(base64.b64decode(env.pop('PINS'),validate=True))[app]
    need(pin['package']==row['package'] and pin['cert256']==row['cert'],'official pin mismatch')
    prior=unseal(files['previous.cms'])
    need(digest(prior)==row['previous'],'wrong previous apk')
    P('prior.apk').write_bytes(prior)
    signed('prior.apk',row,row['previous_code'])
    if mode=='sign':
        need(not previous,'no signing in resume')
        apk=unseal(files['unsigned.cms'])
        need(digest(apk)==row['unsigned'],'wrong candidate')
        P('sealed').mkdir(mode=0o700)
        P('sealed/in.cms').write_bytes(files['unsigned.cms'])
        P('sealed/row').write_bytes(encode(row))
        return
    need(mode=='verify','stage')
    jobs=[j for j in pages('actions/runs/%d/jobs'%run,'jobs') if j['name']=='Sign / '+app]
    need(len(jobs)==1 and jobs[0]['conclusion']=='success' and jobs[0]['head_sha']==head
         and jobs[0]['run_attempt']==1,'signing job not successful')
    signedfile=transfer(run,'protected-'+app,['release.cms'])
    raw=unseal(signedfile['release.cms'])
    P('verified').mkdir(mode=0o700)
    dest=P('verified',app+'.apk')
    dest.write_bytes(raw)
    signed(dest,row,row['code'])
    P('receipt.json').write_bytes(encode(dict(row,signed=digest(raw),sign_run=run,install_run=current,lock=batch_id)))
    recipient=base64.b64decode(doc['recipient_der'],validate=True)
    need(digest(recipient)==doc['recipient_sha256'],'recipient')
    P('recipient.pem').write_bytes(call('openssl','x509','-inform','DER','-checkend','0','-outform','PEM',data=recipient).split(b'-----END CERTIFICATE-----')[0]+b'-----END CERTIFICATE-----\n')
try:
    main()
except Exception:
    sys.exit('PORTFOLIO_GUARD_REFUSED')
finally:
    for x in ['cert','transport']:
        P(x).unlink(missing_ok=True)
