"""Shared pure validation. Also embedded verbatim into the reviewed Jobly controller."""
import hashlib, json, re

REPO = 'kenzimayaka-glitch/NAXA'
PATH = '.github/workflows/android-portfolio.yml'

def need(condition, label):
    if not condition:
        raise ValueError(label)

def digest(data):
    return hashlib.sha256(data).hexdigest()

def encode(obj):
    return json.dumps(obj, sort_keys=True, separators=(',', ':'), allow_nan=False).encode()

def parse(data):
    def unique(pairs):
        need(len(pairs) == len(dict(pairs)), 'duplicate key')
        return dict(pairs)
    return json.loads(data, object_pairs_hook=unique)

def hexid(value,n=64):
    need(isinstance(value,str) and re.fullmatch('[a-f0-9]{%d}'%n,value) and value!='0'*n,'invalid digest')

def positive(n):
    need(type(n) is int and 0 < n < 2**53,'integer')

def qualify(row,catalog,history):
    need(set(row)==set('app source manifest profile unsigned cert package code version previous previous_code build gates'.split()),'candidate fields')
    app=row['app']
    need(app in catalog,'unmapped identity')
    # P107 requires a dedicated signing extension. Never strip this obligation.
    need(app!='naxa-btp','P107 specific adapter required; v28 already signed')
    hexid(row['source'],40)
    for key in ('manifest','profile','unsigned','cert','previous'):
        hexid(row[key])
    need(row['unsigned']!=row['previous'],'same apk')
    for k in ('code','previous_code'):positive(row[k])
    need(row['previous_code']<row['code']<=2100000000,'non-increasing version')
    need(re.fullmatch(r'[A-Za-z]\w*(?:\.[a-zA-Z]\w*)+',row['package'],re.ASCII),'package')
    need(re.fullmatch(r'[a-zA-Z0-9.+_-]{1,96}',row['version']),'version')
    prior=[x for x in history if x['app']==app]
    need(prior,'missing verified baseline')
    last=max(prior,key=lambda x:x['code'])
    need(last['state']=='signed_install_verified' and
         [last[k] for k in ('signed','cert','package','code')]==
         [row[k] for k in ('previous','cert','package','previous_code')],'baseline drift')
    need(not any(x['app']!=app and x['package']==row['package'] for x in history),'foreign package')
    b=row['build']
    need(set(b)=={'run','sha','zip','path','branch','event'},'build fields')
    positive(b['run'])
    hexid(b['sha'],40)
    hexid(b['zip'])
    need(b['branch']=='qa/android/'+app+'/'+row['source'] and
         b['path']=='.github/workflows/qa-'+app+'.yml' and b['event']=='push','recipe scope')
    need(set(row['gates'])==set('MUIP'),'missing gate')
    for gate in row['gates'].values():
        need(set(gate)=={'source','result','proof'} and gate['source']==row['source']
             and gate['result']=='pass','gate')
        hexid(gate['proof'])
    return app

def batch(doc,catalog,history):
    need(set(doc)=={'candidates','approval'} and type(doc['candidates']) is list and doc['candidates'],'empty')
    approval=doc['approval']
    rows=doc['candidates']
    need(set(approval)=={'decision','pilot','sha256'} and approval['decision']=='approve'
         and re.fullmatch('[A-Za-z0-9_-]{1,64}',approval['pilot'])
         and approval['sha256']==digest(encode(rows)),'explicit exact pilot approval required')
    apps=[qualify(r,catalog,history) for r in rows]
    for keys in (apps,[catalog[a]['keystore'] for a in apps],[catalog[a]['password'] for a in apps],
                 [r['package'] for r in rows],[r['cert'] for r in rows]):
        need(len(set(keys))==len(keys),'duplicate identity')
    return {r['app']:r for r in rows}

def origin(ref,pin):
    need(ref['id']==pin['run'] and ref['run_attempt']==1 and ref['head_sha']==pin['sha']
        and ref['path']==pin['path'] and ref['event']==pin['event'] and ref['head_branch']==pin['branch']
        and ref['repository']['full_name']==ref['head_repository']['full_name']==REPO
        and ref['status']=='completed' and ref['conclusion']=='success','untrusted build')

def artifact(items,name,run,expected=None):
    hits=[x for x in items if x['name']==name]
    need(len(hits)==1,'ambiguous or missing transfer')
    x=hits[0]
    need(x['expired'] is False and x['workflow_run']['id']==run and 0<x['size_in_bytes']<=400000000,'stale transfer')
    positive(x['id'])
    sha=x['digest']
    need(sha.startswith('sha256:'),'missing artifact digest')
    hexid(sha[7:])
    need(expected is None or sha[7:]==expected,'transfer changed')
    return x['id'],sha[7:]

def accept_archive(row,receipt,archived,download):
    need(all(receipt.get(k)==v for k,v in row.items()),'receipt changed')
    need(receipt['app']==row['app'] and receipt['code']==row['code']
         and receipt['source']==row['source'] and receipt['cert']==row['cert']
         and receipt['unsigned']==row['unsigned'] and receipt['package']==row['package']
         and receipt['previous']==row['previous'],'wrong receipt')
    need(receipt['trials']==['26:fresh','26:upgrade','35:fresh','35:upgrade'],'missing trials')
    hexid(receipt['signed'])
    need(digest(archived)==receipt['signed']==digest(download),'archive reread failed')
    return dict(receipt,state='signed_install_verified')

def confirmed_job(run,jobs,name,title,head):
    need(run['status']=='completed' and run['event']=='workflow_dispatch' and run['head_branch']=='main'
         and run['run_attempt']==1 and run['head_sha']==head and run['path']==PATH
         and run['display_title']==title and run['repository']['full_name']==run['head_repository']['full_name']==REPO,
         'unauthorized workflow')
    hits=[j for j in jobs if j['name']==name]
    need(len(hits)==1 and hits[0]['conclusion']=='success' and hits[0]['run_id']==run['id']
         and hits[0]['head_sha']==head and hits[0]['run_attempt']==1,'missing successful job')
    return hits[0]['id']
