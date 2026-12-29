"""Compare the two original, unmodified synthetic bench screens. No writing."""
from pathlib import Path
from PIL import Image
import io,base64,re
p=Path(__file__).resolve().parent
a=base64.b64decode(re.search(r'data:image/png;base64,([^"]+)',(p/'r1-api35.svg').read_text()).group(1),validate=True)
I=[Image.open(io.BytesIO(a)).convert('RGB'),Image.open(p/'r2-api35.png').convert('RGB')]
import numpy as np
a,b=map(np.array,I)
assert a.shape==b.shape==(2160,1080,3)
diff=(a!=b).any(2)
diff[:72]=False
diff[2016:]=False
diff[282:930,384:1032]=False
print("outsideStageDifferences",int(diff.sum()))
for i,im in enumerate((a,b)):
 y=(im.astype('d')@[.2126,.7152,.0722])
 mh=((im[:,:,0]>im[:,:,2].astype(int)+45)&(im[:,:,0]>140))
 print('R'+str(i+1))
 print('palmRects 429,505,555,651 and 858,505,986,651 red>140 red-blue>45')
 px=np.zeros(y.shape,bool)
 px[505:651,429:555]=True;px[505:651,858:986]=True
 p=y[mh & px]
 print('palmSample',len(p),'medianY',round(float(np.median(p)),1),'P95Y',round(float(np.percentile(p,95)),1),'above225',int((p>225).sum()))
 eyes=y[447:482,650:773]
 print('eyesROI 650,447,773,482 P05Y P95Y',np.round(np.percentile(eyes,[5,95]),1).tolist())
