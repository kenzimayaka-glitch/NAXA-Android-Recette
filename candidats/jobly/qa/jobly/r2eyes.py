"""Private review only. Extend the exact R2 skeleton, without replacing the mesh or texture."""
import json,struct,math,hashlib,sys
from pathlib import Path
digest=lambda x:hashlib.sha256(x).hexdigest()
def rig(raw):
    if digest(raw)!="f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958":
        raise ValueError("Not the approved R2")
    n=struct.unpack_from('<I',raw,12)[0]
    g=json.loads(raw[20:20+n])
    b=bytearray(raw[n+28:])
    views=g['bufferViews']
    def off(i):return views[g['accessors'][i]['bufferView']]['byteOffset']
    skin=g['skins'][0]
    assert skin['joints']==list(range(40)) and g['nodes'][3]['name']=='JIA_HEAD'
    inv=b[off(0):off(0)+40*64]
    attr=g['meshes'][0]['primitives'][0]['attributes']
    assert (attr['POSITION'],attr['JOINTS_0'],attr['WEIGHTS_0'])==(1,4,5)
    def soften(t):
        t=max(0,min(1,t))
        return t*t*(3-2*t)
    counts=[]
    for sign,side in [(1,'L'),(-1,'R')]:
        joint=len(skin['joints'])
        pivot=[(5+77*sign)/2200,(760-365)/2200,117/2200]
        head=[1/2200,240/2200,0]
        node=len(g['nodes'])
        g['nodes'].append(dict(name='JIA_EYE_'+side,translation=[x-y for x,y in zip(pivot,head)]))
        g['nodes'][3].setdefault('children',[]).append(node)
        skin['joints'].append(node)
        inv.extend(struct.pack('<16f',1,0,0,0,0,1,0,0,0,0,1,0,*[-x for x in pivot],1))
        count=0
        for i in range(g['accessors'][1]['count']):
            px,py,pz=struct.unpack_from('<3f',b,off(1)+12*i)
            dx=sign*(px*2200-5)-77
            dy=395-py*2200+.12*dx
            if pz*2200<125:continue
            # Move the ocular centre with a soft fall-off before the fixed lid.
            w=soften((1-math.hypot(dx/34,dy/14))/.55)
            if w<=0:continue
            assert struct.unpack_from('<H',b,off(4)+i*8)[0]==3
            struct.pack_into('<4H',b,off(4)+i*8,3,joint,0,0)
            struct.pack_into('<4f',b,off(5)+i*16,1-w,w,0,0)
            count+=1
        assert count>20
        counts.append(count)
    g['accessors'][0].update(count=42,bufferView=len(views))
    views.append(dict(buffer=0,byteOffset=len(b),byteLength=len(inv)))
    b.extend(inv)
    g['buffers'][0]['byteLength']=len(b)
    a=json.dumps(g,separators=(',',':')).encode()
    a+=b' '*(-len(a)%4)
    out=struct.pack('<4sIII4s',b'glTF',2,len(a)+len(b)+28,len(a),b'JSON')+a+struct.pack('<I4s',len(b),b'BIN\0')+b
    # Texture, neutral positions, normals, UVs and all morph weights are byte identical.
    prior=raw[n+28:]
    assert prior[:off(4)]==b[:off(4)] and prior[off(6):]==b[off(6):len(prior)]
    return out,counts
if __name__=='__main__':
    out,counts=rig(Path(sys.argv[1]).read_bytes())
    Path(sys.argv[2]).write_bytes(out)
    print('R2_EYES',digest(out),len(out),*counts)
