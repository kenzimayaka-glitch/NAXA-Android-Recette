import io,base64,sys,json,hashlib,math,struct,zlib
import numpy as np
from PIL import Image
from pathlib import Path
def sat(x):return np.clip(x,0.,1.)
def stack(*q):return np.stack(np.broadcast_arrays(*q),-1).astype('f')
def unit(x):return x/np.maximum(np.linalg.norm(x,axis=-1,keepdims=True),1.e-8)
materials={'photo':(1,1,1),'gold':(1,.73,.32),'hair':(.114,.069,.067),'glint':(.24,.145,.112),'skin':(.67,.345,.22),'palm':(.85,.504,.344),'teeth':(.995,.933,.856),'cavity':(.17,.037,.049),'tongue':(.61,.21,.22),'blue':(.035,.18,.485),'lens':(.85,.94,1),'lashes':(.069,.035,.031)}
morphNames=['eyeBlinkLeft','eyeBlinkRight','jawOpen','mouthSmileLeft','mouthSmileRight','mouthFunnel','mouthPucker','browInnerUp','browDownLeft','browDownRight','eyeWideLeft','eyeWideRight','mouthClose']
def normals(p,t):
 x,y,z=p[t].transpose(1,0,2)
 n=np.cross(y-x,z-x)
 N=np.zeros_like(p)
 for j in range(3):np.add.at(N,t[:,j],n)
 N[np.linalg.norm(N,axis=1)<1e-11]=[0,0,1]
 return unit(N)

def decode(raw):
 size=struct.unpack_from('<I',raw,12)[0]
 g=json.loads(raw[20:20+size]);blob=memoryview(raw)[28+size:]
 def view(i):
  v=g["bufferViews"][i];start=v['byteOffset'];return blob[start:start+v['byteLength']]
 def acc(i):
  a=g['accessors'][i]
  return np.frombuffer(view(a['bufferView']),dtype='<f4' if a['componentType']==5126 else '<u2').reshape(a['count'],-1)
 texture=np.array(Image.open(io.BytesIO(view(g['images'][0]['bufferView']))))
 decoded=[]
 for m in g['meshes']:
  prim=m['primitives'][0];a=prim['attributes'];p=acc(a['POSITION']);t=acc(prim['indices']).reshape(-1,3)
  assert t.max()<len(p) and np.isfinite(p).all()
  mat=g['materials'][prim['material']]['name']
  j=acc(a['JOINTS_0']);w=acc(a['WEIGHTS_0']);assert np.allclose(w.sum(1),1) and j.max()<len(bones)
  morph=np.array([acc(q['POSITION'])*[2200,-2200,2200] for q in prim.get('targets',[])]) if 'targets' in prim else None
  decoded.append((m['name'],mat,p*[2200,-2200,2200]+[704,760,0],t[:,::-1],acc(a['TEXCOORD_0']),j,w,morph))
 return decoded,texture,g

# CPU reference raster. Triangles and UVs are read back from the binary, not
# drawn from source photographs. Orthographic validation rig + depth test.
from scipy.spatial.transform import Rotation
from scipy.ndimage import map_coordinates
def skin(v,j,w,m,expression,pose):
 verts=v.copy()
 if m is not None:
  for key,value in expression.items():verts+=m[morphNames.index(key)]*value
 transforms={}
 for bone,(origin,parent) in bones.items():
  rot=Rotation.from_euler("xyz",pose.get(bone,[0,0,0]),degrees=True).as_matrix()
  a=np.eye(4);a[:3,:3]=rot;a[:3,3]=origin-rot@origin
  transforms[bone]=transforms[parent]@a if parent else a
 tr=np.array(list(transforms.values()))
 p=np.column_stack([verts,np.ones(len(v))])
 return sum((tr[j[:,q],:3,:]@p[:,:,None]).squeeze(-1)*w[:,q,None] for q in (0,1))
def render(angle=0,expr={},pose={},res=630,crop=(704,730,1620),clay=False,transparent=False):
 h=w=res;cx,cy,span=crop;scale=res/span
 rot=Rotation.from_euler('y',angle,degrees=True).as_matrix()
 frame=np.zeros((h*w,4),'f')
 if not transparent:
  frame[:,:3]=np.linspace([.81,.87,.95],[.9,.94,.97],h).repeat(w,axis=0);frame[:,3]=1.
 depth=np.full(w*h,-1e6,'d')
 for name,mat,v,t,tex,j,wts,m in sorted(decoded,key=lambda v:v[1]=='lens'):
  p=skin(v,j,wts,m,expr,pose)
  p=((p-[cx,cy,0])@rot.T)*scale+[w/2,h/2,0]
  n=normals(p,t)
  # Interpolate attributes and Z at the sample centres
  q=p[t];mn=np.maximum(0,np.ceil(q[:,:,:2].min(1))).astype(int);mx=np.minimum(h-1,np.floor(q[:,:,:2].max(1))).astype(int)
  ww,hh=(mx-mn+1).T;counts=np.where((ww>0)&(hh>0),ww*hh,0)
  dest=np.full(w*h,-1,dtype=int);coord=np.zeros((w*h,3),'f')
  ch=np.cumsum(counts)//200000
  for ix in np.unique(ch):
   a=np.flatnonzero((ch==ix)&(counts>0))
   if len(a)==0:continue
   ids=np.repeat(a,counts[a]);row=np.arange(len(ids))-np.repeat(counts[a].cumsum()-counts[a],counts[a])
   xx=mn[ids,0]+row%ww[ids];yy=mn[ids,1]+row//ww[ids]
   v0,v1,v2=q[ids].transpose(1,0,2)
   dx=xx-v0[:,0];dy=yy-v0[:,1]
   x1,y1,z1=(v1-v0).T;x2,y2,z2=(v2-v0).T
   den=x1*y2-y1*x2
   inv=np.divide(1,den,where=abs(den)>1.e-10,out=np.zeros_like(den))
   u=(dx*y2-dy*x2)*inv;b=(dy*x1-dx*y1)*inv
   z=v0[:,2]+u*z1+b*z2
   pixels=xx+w*yy
   ok=(inv!=0)&(u>=-1.e-7)&(b>=-1.e-7)&(u+b<=1.0000001)&(z>depth[pixels])
   sel=np.flatnonzero(ok)
   np.maximum.at(depth,pixels[sel],z[sel])
   sel=sel[z[sel]>=depth[pixels[sel]]-1.e-5]
   idx=pixels[sel];dest[idx]=ids[sel];coord[idx]=stack(1-u[sel]-b[sel],u[sel],b[sel])
  ix=np.flatnonzero(dest>=0)
  if not len(ix):continue
  tris=t[dest[ix]];weight=coord[ix,:,None]
  N=unit((n[tris]*weight).sum(1))
  N[N[:,2]<0]*=-1
  light=unit(np.array([-.42,-.45,.85]));diff=sat(N@light)
  rim=(1-N[:,2])**2
  shine=sat(N@unit(light+[0,0,1]))**36
  if mat=='photo' and not clay:
   st=texmap.shape[0]*(tex[tris]*weight).sum(1)-.5
   col=np.stack([map_coordinates(texmap[:,:,i],st.T[::-1],order=1) for i in range(3)],1)/255.
   rgb=col*(.82+.22*diff[:,None])+.025*rim[:,None]
  elif mat=='lens':
   rgb=frame[ix,:3]*.972+np.array([.026,.035,.05])+shine[:,None]*.052
  elif mat=='gold':
   rgb=(.38+.8*diff[:,None]+.25*rim[:,None])*materials[mat]+shine[:,None]*.8
  else:
   rgb=(.42+.63*diff[:,None]+.06*rim[:,None])*(np.array([.70,.73,.76]) if clay else materials[mat])+.05*shine[:,None]
  frame[ix,:3]=rgb;frame[ix,3]=1.
 return Image.fromarray((sat(frame).reshape(h,w,4)*255).astype('uint8'))

raw=zlib.decompress(base64.b64decode(input())) if len(sys.argv)<2 else Path(sys.argv[1]).read_bytes()
assert hashlib.sha256(raw).hexdigest()=='f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958'
g=json.loads(raw[20:20+struct.unpack_from('<I',raw,12)[0]])
bones={};parents={}
for i in g["skins"][0]["joints"]:
 n=g['nodes'][i];par=parents.get(i)
 xyz=np.array(n['translation'])*[2200,-2200,2200]+(bones[par][0] if par else [704,760,0])
 bones[n["name"]]=(xyz,par)
 for c in n.get("children",[]):parents[c]=n['name']
decoded,texmap,meta=decode(raw)
head='JIA_HEAD'
def show(a):
 buf=io.BytesIO();a.convert('RGB').save(buf,'JPEG',quality=92);print(base64.b64encode(buf.getvalue()).decode())
def pose(g=0,rz=16,flex=-4,roll=-32):
 out={}
 for k,s in [('R',1),('L',-1)]:
  q=1-(g if k=='R' else g*.022)
  out["JIA_SHOULDER_"+k]=[-2*g,0,-s*(5*g if k=="R" else g)]
  out['JIA_ELBOW_'+k]=[(-38 if k=='R' else -11)*q-22*4*g*(1-g)*(k=='R'),0,s*(73 if k=='R' else 80)*q]
  out['JIA_WRIST_'+k]=[flex*q,s*(roll if k=="R" else -25)*q,s*(34+rz)*q]
  for f in ['INDEX','MIDDLE','RING','PINKY']:
   out['JIA_'+f+'_'+k]=[12*q,0,0]
 return out
