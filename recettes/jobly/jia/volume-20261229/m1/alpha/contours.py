from PIL import Image
import numpy as np,io,base64,json,sys,hashlib
def audit(s,d,l):
 images=[Image.open(io.BytesIO(z)) for z in (s,d,l)]
 poses=np.asarray(images[0].convert('RGBA'))
 assert poses.shape==(512,768,4)
 D,L=[np.asarray(img.convert('RGB'),dtype=int) for img in images[1:]]
 assert D.shape==L.shape
 stats=[]
 for i in range(6):
  a=poses[i//3*256:i//3*256+256,i%3*256:i%3*256+256,3]
  n=int((a==0).sum());m=int((a==255).sum())
  stats.append([n,65536-n-m,m])
  assert n>8500 and m>7000
 # Window pixel positions from PixelCopy must be supplied for the actual API.
 x,y,w,h=window
 roi=(slice(y,y+h),slice(x,x+w))
 d,l=D[roi],L[roi]
 bgd=D[y+6,x-6];bgl=L[y+6,x-6]
 assert np.linalg.norm(bgl-bgd)>100
 gap=(bgl-bgd).astype(float)
 clear=np.all((d==bgd)&(l==bgl),axis=2)
 # Observed relative transmittance on both real backgrounds, not a generated matte.
 tr=((l-d)@gap)/(gap@gap)
 alpha=1-tr
 discrepancy=np.max(abs((l-d)-tr[:,:,None]*gap),axis=2)
 ring=np.ones_like(clear);ring[6:-6,6:-6]=False
 hair=alpha[:int(h*.38),:]
 region=(hair>.015)&(hair<.985)
 statsHair=dict(partial=int(region.sum()),underflow=int((hair<-.02).sum()),overflow=int((hair>1.02).sum()),p95ColorResidual=float(round(np.percentile(discrepancy[:len(hair)][region],95),2)) if region.any() else None)
 result=dict(hashes=[hashlib.sha256(z).hexdigest() for z in (s,db,lb)],poseAlphaClearPartialSolid=stats,window=window,dark=bgd.tolist(),light=bgl.tolist(),exactClear=int(clear.sum()),outer6px=int(ring.sum()),outsideDiff=int((ring & ~clear).sum()),hairBand=statsHair)
 print(json.dumps(result,indent=2))
if __name__=='__main__':
 from pathlib import Path
 window=list(map(int,sys.argv[4:8]))
 sb,db,lb=[Path(arg).read_bytes() for arg in sys.argv[1:4]]
 audit(sb,db,lb)
