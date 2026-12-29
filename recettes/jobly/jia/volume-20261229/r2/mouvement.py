from studio import *
# Sample the animation channels embedded in the re-imported GLB.
def channels(index,frame):
 n=struct.unpack_from('<I',raw,12)[0]
 binary=memoryview(raw)[28+n:]
 def get(acc):
  a=meta['accessors'][acc]
  v=meta['bufferViews'][a['bufferView']]
  pos=v['byteOffset']
  return np.frombuffer(binary[pos:pos+v['byteLength']],'<f4').reshape(a['count'],-1)
 anim=meta['animations'][index]
 pose={};expression={}
 for ch in anim['channels']:
  target=ch['target'];name=meta['nodes'][target['node']]['name']
  a=anim['samplers'][ch['sampler']]
  values=get(a['output'])
  if target['path']=='rotation':
   q=values[frame].copy()
   q[[0,2]]*=-1
   pose[name]=Rotation.from_quat(q).as_euler('xyz',degrees=True)
  if target['path']=='weights':
   expression=dict(zip(morphNames,values.reshape(-1,13)[frame]))
 return expression,pose
frames=[]
for frame in range(0,360,5):
 e,ps=channels(0,frame)
 frames.append(render(expr=e,pose=ps,res=456).convert('RGB').resize((364,364),Image.Resampling.LANCZOS))
out=io.BytesIO()
frames[0].save(out,'WEBP',save_all=True,append_images=frames[1:],loop=0,duration=[167,166,167]*24,quality=82,method=4)
with open("c01.webp","xb") as f:f.write(out.getvalue())
