# Source tree inclusion test. No Android or release authority.
import hashlib, os, json
from pathlib import Path
def encode(x):
    return json.dumps(x,sort_keys=True,separators=(',',':'),ensure_ascii=False).encode()
def digest(b):
    return hashlib.sha256(b).hexdigest()
def require(ok,why):
    if not ok: raise ValueError(why)
def source():
    obj=json.loads(Path(__file__).with_name('trees.json').read_bytes())
    head=obj['tree']
    require(obj['repo']=='audreymendomo23-netizen/FAMILLE-NAXA' and obj['repo_id']==1457255045 and
            obj['source']=='07ef9155253043d908ece59845ca51f31da2e33e' and head=='85b08a3803026f14ea65c77d6ef01b201077060d' and
            obj['path']=='apps/android/grillad/src/main/java/cm/naxa/grillad/GrilladReceipt.kt' and obj['blob']=='67e7df3166e7168884e5a7c6d0faecc12da07aa8','source')
    visited=[]
    for seg in obj['path'].split('/'):
        rows=obj['trees'][head]
        raw=b''.join(mode.lstrip('0').encode()+b' '+name.encode()+b'\0'+bytes.fromhex(oid) for mode,name,oid in rows)
        require(hashlib.sha1(b'tree %d\0'%len(raw)+raw).hexdigest()==head,'tree')
        visited.append(head)
        entries=[r for r in rows if r[1]==seg]
        require(len(entries)==1 and entries[0][0]==('100644' if seg.endswith('.kt') else '040000'),'entry')
        head=entries[0][2]
    require(head==obj['blob'] and len(visited)==10 and set(visited)==set(obj['trees']),'leaf')
    return {**{k:obj[k] for k in ('repo','repo_id','source','tree','path','blob')},
            'tree_records':digest(encode(obj['trees'])),'depth':len(visited),'suite':'git-tree-inclusion-v1',
            'recipe':digest(Path(__file__).read_bytes()),'commercial':False}
if __name__=='__main__':
    x=source()
    x['run']=int(os.environ['GITHUB_RUN_ID'])
    x['control']=os.environ['GITHUB_SHA']
    Path('report.json').write_bytes(encode(x))
    print('GIT_TREE_INCLUSION_OK',x['depth'])
