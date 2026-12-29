from PIL import Image
import numpy as np,io,base64,json,sys,hashlib
def audit(d,l):
 images=[Image.open(io.BytesIO(z)) for z in (d,l)]
 D,L=[np.asarray(img.convert("RGB"),dtype=int) for img in images]
 assert D.shape==L.shape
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
 result=dict(hashes=[hashlib.sha256(z).hexdigest() for z in (db,lb)],window=window,dark=bgd.tolist(),light=bgl.tolist(),exactClear=int(clear.sum()),outer6px=int(ring.sum()),outsideDiff=int((ring & ~clear).sum()),hairBand=statsHair)
 print(json.dumps(result,indent=2))

from pathlib import Path
window=list(map(int,sys.argv[3:7]))
db,lb=[Path(x).read_bytes() for x in sys.argv[1:3]]
audit(db,lb)
