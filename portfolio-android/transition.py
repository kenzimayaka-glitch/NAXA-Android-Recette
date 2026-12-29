"""Generate a reversible private review patch. Never writes to a ref."""
from generate import *
from difflib import unified_diff
import os

LOCK='.github/android/approved.sha256'
def patch_pair(previous,new):
    def render(a,b):
        lines=[]
        for path in (PATH,LOCK):
            def side(source,prefix):
                return prefix+'/'+path if source.get(path) is not None else '/dev/null'
            if a.get(path)==b.get(path):continue
            lines+=unified_diff((a.get(path) or '').splitlines(True),(b.get(path) or '').splitlines(True),
                              fromfile=side(a,'a'),tofile=side(b,'b'),n=3)
        return ''.join(lines)
    need(set(previous)=={PATH,LOCK} and set(new)==set(previous),'scope')
    for v in [*previous.values(),*new.values()]:
        need(v is None or (v.endswith('\n') and '\r' not in v),'noncanonical baseline')
    return render(previous,new),render(new,previous)

def prepare(head,approved,directory):
    hexid(head,40)
    hexid(approved)
    def get(url):
        return subprocess.run(['gh','api','repos/'+REPO+'/'+url],check=True,capture_output=True).stdout
    def still():
        need(parse(get('git/ref/heads/main'))['object']['sha']==head,'changed main')
    still()
    tree=parse(get('git/trees/'+head+'?recursive=1'))
    need(not tree['truncated'],'truncated tree')
    entries={x['path']:x for x in tree['tree'] if x['path'] in (PATH,LOCK)}
    previous={PATH:None,LOCK:None}
    for path,entry in entries.items():
        need(entry['type']=='blob' and entry['mode']=='100644','unsafe target')
        blob=parse(get('git/blobs/'+entry['sha']))
        need(blob['encoding']=='base64','encoding')
        previous[path]=base64.b64decode(blob['content']).decode()
    new={PATH:yaml.safe_dump(workflow(),sort_keys=False,allow_unicode=True,width=120),LOCK:approved+'\n'}
    forward,back=patch_pair(previous,new)
    need(forward and back,'nothing to promote')
    still()
    os.umask(0o077)
    directory.mkdir(mode=0o700)
    for name,content in [('apply.patch',forward),('restore.patch',back)]:
        (directory/name).write_text(content)
    info={'head':head,'before':{k:v['sha'] for k,v in entries.items()},
          'after':{k:digest(v.encode()) for k,v in new.items()},
          'forward':digest(forward.encode()),'rollback':digest(back.encode())}
    (directory/'review.json').write_bytes(encode(info))

if __name__=='__main__':
    _,head,approved,out=sys.argv
    prepare(head,Path(approved).read_text().strip(),Path(out))
