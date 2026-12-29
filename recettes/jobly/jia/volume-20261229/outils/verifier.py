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
def metrics(v,t,tex,j,w,m):
 vals=[]
 for frame in range(0,361,6):
  e,P=channels(0,frame)
  res=skin(v,j,w,m,e,P)
  assert np.isfinite(res).all()
  vals.append(res)
 return np.array(vals)
def delta(a,b):return np.linalg.norm(a-b,axis=-1)
out={}
for name,mat,v,t,tex,j,w,m in decoded:
 if name not in ('C01_photo','JIA_FACE_LOCKED'):continue
 poses=metrics(v,t,tex,j,w,m)
 report={'frames':len(poses),'peakDisplacementMM':round(float(delta(poses,poses[0]).max()/2.2),3),'returnMM':round(float(delta(poses[-1],poses[0]).max()/2.2),6)}
 out[name]=report
 if name=='C01_photo':
  for boneID in ['JIA_INDEX_L','JIA_INDEX_R','JIA_WRIST_L','JIA_WRIST_R','JIA_PINKY_R']:
   mask=j[:,0]==list(bones).index(boneID)
   report[boneID]=round(float(delta(poses[:,mask,:],poses[0,mask,:]).max()/2.2),2)
 else:
  count=len(pieces[0][1]);s=int((v[:count,1]>508).sum())
  n=next(i for i in range(1,len(v)) if v[i,0]==v[0,0] and v[i,1]!=v[0,1]) if False else pieces[0][2].shape[0]//(2*(len(np.r_[88:275:9,275:475:5,475:515:2.5,515])-1))+1
  a=slice(count-n,count);b=slice(count,count+n)
  for label,weights in [('rest',{}),('jaw',{'jawOpen':1}),('close',{'jawOpen':1,'mouthClose':1}),('round',{'mouthFunnel':1,'jawOpen':.32})]:
   vv=skin(v,j,w,m,weights,{})
   diff=delta(vv[a],vv[b])
   report[label+'_maxGapMM']=round(float(diff.max()/2.2),5)
  for i in range(13):
   e,P=channels(1,30+60*i)
   assert e[morphNames[i]]>.999 and sum(e.values())==1
  report['isolatedExpressionPeaks']=13
print(json.dumps(out))
