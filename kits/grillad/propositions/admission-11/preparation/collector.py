"""GitHub read-only collector. No repo creation, dispatch, writes or key operations."""
import base64, hashlib, io, os, re, stat, urllib.request, urllib.parse, urllib.error, zipfile
from pathlib import Path, PurePosixPath
from datetime import datetime
from trust import Reject, need, sha, parse, canonical, equal, verified_report

class StopRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args):
        return None

def stamp(iso):
    value=datetime.fromisoformat(iso.replace('Z','+00:00'))
    need(value.tzinfo is not None,'time-zone')
    return value.timestamp()

def read_limited(response,limit):
    b=response.read(limit+1)
    need(len(b)<=limit,'too-large')
    return b

class GitHub:
    def __init__(self,repo,credential=None):
        need(bool(re.fullmatch(r'[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+',repo)) and '..' not in repo,'repo')
        self.repo=repo
        self.base='https://api.github.com/repos/'+repo
        self.opener=urllib.request.build_opener(urllib.request.ProxyHandler({}),StopRedirect())
        self.headers={'Accept':'application/vnd.github+json','User-Agent':'GrillaD-review',
                      'X-GitHub-Api-Version':'2022-11-28'}
        if credential:
            self.headers['Authorization']='Bearer '+credential

    def get(self,path='',**params):
        need((not path or path.startswith('/')) and '..' not in path and not any(c in path for c in '?#%\\'),'api-path')
        url=self.base+urllib.parse.quote(path,safe='/:')+('?' + urllib.parse.urlencode(params) if params else '')
        req=urllib.request.Request(url,headers=self.headers)
        with self.opener.open(req,timeout=15) as r:
            need(r.status==200 and r.url==url,'api')
            return parse(read_limited(r,16*1024*1024))

    def pages(self,path,key=None,**params):
        rows=[]
        count=None
        for n in range(1,101):
            page=self.get(path,page=n,per_page=100,**params)
            if key:
                if 'total_count' in page:
                    if count is None: count=page['total_count']
                    need(count==page['total_count'],'pagination-drift')
                page=page[key]
            need(type(page) is list and len(page)<=100,'pagination')
            rows.extend(page)
            if len(page)<100:
                need(count is None or count==len(rows),'incomplete')
                ids=[x['id'] for x in rows if 'id' in x]
                need(len(set(ids))==len(ids),'duplicate-id')
                return rows
        raise Reject('pagination-limit')

    def download(self,aid):
        need(type(aid) is int and aid>0,'artifact-id')
        req=urllib.request.Request(self.base+'/actions/artifacts/'+str(aid)+'/zip',headers=self.headers)
        try:
            with self.opener.open(req,timeout=15):
                raise Reject('expected-download-redirect')
        except urllib.error.HTTPError as err:
            need(err.code==302,'download-api')
            target=err.headers['Location']
            err.close()
        u=urllib.parse.urlsplit(target)
        need(u.scheme=='https' and u.port in (None,443) and u.username is None and u.password is None and
             u.hostname is not None and u.hostname.endswith(('.blob.core.windows.net','.actions.githubusercontent.com')),'storage')
        # Fresh request, no credentials, no redirects and no query logging.
        with self.opener.open(urllib.request.Request(target),timeout=30) as r:
            need(r.status==200,'storage-status')
            return read_limited(r,16777216)

def identity(api,pin):
    r=api.get()
    equal([r['full_name'],r['id'],r['owner']['id'],r['private'],r['fork'],r['archived'],r['disabled']],
          [pin['name'],pin['id'],pin['owner'],True,False,False,False],'repository-identity')
    branch=api.get('/branches/'+pin['branch'])
    need(branch['protected'] is True and branch['name']==pin['branch'] and
         branch['commit']['sha']==pin['tip'],'branch')
    need(api.get('/git/ref/heads/'+pin['branch'])['object']['sha']==pin['tip'],'ref')

def origin(api,lock):
    source=lock['source']
    identity(api,source)
    need(lock['S']==source['tip'],'tip')
    commit=api.get('/git/commits/'+lock['S'])
    equal([commit['sha'],commit['tree']['sha']],[lock['S'],lock['T']],'commit')
    for ancestor in (lock['anchor'],lock['prior']):
        cmp=api.get('/compare/'+ancestor+'...'+lock['S'],per_page=1)
        need(cmp['status']=='ahead' and cmp['ahead_by']>0 and cmp['behind_by']==0 and
             cmp['merge_base_commit']['sha']==ancestor and cmp['base_commit']['sha']==ancestor,'ancestry')

def check_pr(api,pr,source,reviewers,base):
    number=str(pr)
    item=api.get('/pulls/'+number)
    need(item['merged'] is True and item['merge_commit_sha']==source['tip'] and
         item['base']['ref']==source['branch'] and item['base']['sha']==base and
         item['head']['repo']['id']==item['base']['repo']['id']==source['id'],'integration')
    reviews=api.pages('/pulls/'+number+'/reviews')
    last={}
    for r in sorted(reviews,key=lambda x:x['id']):
        uid=r['user']['id']
        if r['state']!='COMMENTED':
            last[uid]=r
    need(bool(reviewers) and item['user']['id'] not in reviewers,'independent-review')
    need(not any(r['state']=='CHANGES_REQUESTED' for r in last.values()),'changes-requested')
    for uid in reviewers:
        r=last[uid]
        need(r['state']=='APPROVED' and r['commit_id']==item['head']['sha'] and
             stamp(r['submitted_at'])<=stamp(item['merged_at']),'stale-review')

def oid(kind,raw):
    return hashlib.sha1(kind+b' '+str(len(raw)).encode()+b'\0'+raw).hexdigest()

def check_objects(api,root,directory):
    # Control-owned read-only export, never an executable checkout.
    directory=Path(directory)
    need(not directory.is_symlink() and directory.is_dir(),'mount')
    manifest=[]
    seen=set()
    def walk(h,d,depth):
        need(depth<96,'depth')
        node=api.get('/git/trees/'+h)
        need(node['sha']==h and node['truncated'] is False,'truncated-tree')
        raw=bytearray()
        for row in node['tree']:
            name,mode,child=row['path'],row['mode'],row['sha']
            need(mode in ('100644','100755','040000') and name not in ('.','..','') and
                 name.casefold()!='.git' and '/' not in name and '\\' not in name,'git-mode')
            raw.extend(mode.lstrip('0').encode()+b' '+name.encode()+b'\0'+bytes.fromhex(child))
            p=d/name
            rel=p.relative_to(directory).as_posix()
            need(not p.is_symlink() and rel.casefold() not in seen,'path')
            seen.add(rel.casefold())
            if mode=='040000':
                need(p.is_dir() and row['type']=='tree','dir')
                walk(child,p,depth+1)
            else:
                need(row['type']=='blob' and p.is_file() and p.stat().st_nlink==1 and
                     bool(p.stat().st_mode & 0o111)==(mode=='100755'),'file')
                rawfile=p.read_bytes()
                need(not rawfile.startswith(b'version https://git-lfs.github.com/spec/') and
                     oid(b'blob',rawfile)==child and row['size']==len(rawfile),'blob')
                manifest.append([rel,mode,child,len(rawfile),sha(rawfile)])
        need(oid(b'tree',raw)==h,'tree')
    walk(root,directory,0)
    actual=list(directory.rglob('*'))
    need(len(actual)==len(seen) and {p.relative_to(directory).as_posix().casefold() for p in actual}==seen,'extra')
    return sha(canonical(sorted(manifest)))

def report(raw):
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        need(len(z.infolist())==1,'zip-layout')
        info=z.infolist()[0]
        need(info.orig_filename=='report.json' and info.filename=='report.json' and
             stat.S_IFMT(info.external_attr>>16) in (0,stat.S_IFREG) and
             info.file_size<=2**20 and not info.flag_bits & 1,'report-file')
        return parse(z.read(info))

def check_run(run,lock,pin):
    rid=pin['run']
    repo=lock['executor']
    equal([run['id'],run['workflow_id'],run['path'],run['head_sha'],run['head_branch'],run['repository']['id'],
           run['head_repository']['id'],run['event'],run['run_attempt'],run['status'],run['conclusion'],
           run['actor']['id'],run['triggering_actor']['id']],
          [rid,pin['workflow_id'],pin['path'],lock['J'],'main',repo['id'],repo['id'],'workflow_dispatch',
           1,'completed','success',lock['dispatcher'],lock['dispatcher']],'run')
    need(lock['start']<=stamp(run['created_at'])<=stamp(run['updated_at'])<lock['expires'],'run-time')

def collect(api,lock,name,tools):
    p=lock['procedures'][name]
    wid=str(p['workflow_id'])
    run=str(p['run'])
    w=api.get('/actions/workflows/'+wid)
    equal([w['id'],w['path'],w['state']],[p['workflow_id'],p['path'],'active'],'workflow')
    blob=api.get('/contents/'+p['path'],ref=lock['J'])
    need(blob['sha']==p['workflow_blob'] and blob['type']=='file','workflow-blob')
    listing=api.pages('/actions/workflows/'+wid+'/runs','workflow_runs',branch='main',head_sha=lock['J'],event='workflow_dispatch')
    newest=max(listing,key=lambda r:(stamp(r['created_at']),r['id']))
    need(newest['id']==p['run'],'latest')
    path='/actions/runs/'+run
    for r in (newest,api.get(path),api.get(path+'/attempts/1')):
        check_run(r,lock,p)
    jobs=api.pages(path+'/attempts/1/jobs','jobs')
    equal(sorted(j['name'] for j in jobs),sorted(p['steps']),'matrix')
    ids=[]
    for j in jobs:
        need(j['run_id']==p['run'] and j['run_attempt']==1 and j['head_sha']==lock['J'] and
             j['status']=='completed' and j['conclusion']=='success','job')
        equal([[s['number'],s['name'],s['conclusion']] for s in j['steps']],p['steps'][j['name']],'steps')
        ids.append(j['id'])
    items=api.pages(path+'/artifacts','artifacts')
    wanted='grillad-'+lock['campaign']+'-'+run
    match=[x for x in items if x['name']==wanted]
    need(len(match)==1,'artifact-count')
    aid=match[0]['id']
    item=api.get('/actions/artifacts/'+str(aid))
    for obj in (match[0],item):
        equal([obj['id'],obj['name'],obj['expired'],obj['workflow_run']['id'],obj['workflow_run']['head_sha'],
               obj['workflow_run']['repository_id'],obj['workflow_run']['head_repository_id']],
              [aid,wanted,False,p['run'],lock['J'],lock['executor']['id'],lock['executor']['id']],'artifact-identity')
    raw=api.download(aid)
    for obj in (match[0],item):
        equal([obj['digest'],obj['size_in_bytes']],['sha256:'+sha(raw),len(raw)],'artifact-digest')
    claims={k:lock[k] for k in ('S','T','M','J','campaign','capsule','policy_digest','source','executor')}
    claims.update(suite=name,procedure=p,attempt=1,jobs=sorted(ids),artifact_id=aid,sha256=sha(raw))
    values=api.pages('/attestations/sha256:'+sha(raw),'attestations')
    need(len(values)==1,'attestation-count')
    verified_report(tools,lock,p,p['run'],raw,values[0]['bundle'],claims)
    body=report(raw)
    equal(body['results'],p['results'],'report-content')
    need(body['campaign']==lock['campaign'] and body['S']==lock['S'],'report-source')
    if name=='signing-readiness':
        need(body['certificate_sha256']==lock['certificate_sha256'],'certificate')
    return claims
