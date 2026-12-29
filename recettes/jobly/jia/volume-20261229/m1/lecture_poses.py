from PIL import Image
import json,io,base64,sys
import numpy as np
def inspect(b):
 im=np.array(Image.open(io.BytesIO(b)).convert("RGBA"),dtype=int)
 frames=np.array([im[i//3*256:i//3*256+256,i%3*256:i%3*256+256] for i in range(6)])
 rgb=frames[:,:,:,:3]
 def y(a):return a@np.array([.2126,.7152,.0722])
 eyes=y(rgb[:,62:78,103:150])
 mouth=y(rgb[:,86:103,112:143])
 def result(a):return dict(p10=np.round(np.percentile(a,10,(1,2)),1).tolist(),p90=np.round(np.percentile(a,90,(1,2)),1).tolist())
 return dict(eyeBand=result(eyes),mouth=result(mouth),adjacentMeanAbsoluteDelta=np.round(np.mean(np.abs(np.diff(rgb,axis=0)),axis=(1,2,3)),2).tolist(),idleReturnMeanAbsoluteDelta=float(np.mean(np.abs(rgb[0]-rgb[-1]))))
if __name__=='__main__':
 print(json.dumps({f:inspect(open(f,"rb").read()) for f in sys.argv[1:]},indent=2))
