from lecture import *
def ease(t):
 t=max(0,min(1,t))
 return t*t*t*(10-15*t+6*t*t)
def strength(t):
 if t<860:return ease(t/860)
 return 1-ease((t-1220)/1060)
def cues(t):
 events=[(0,[0,0,0,0]),(350,[.77,.08,0,0]),(700,[.36,.86,.70,0]),(1350,[.42,.70,.8,.42]),(1800,[0,0,0,0]),(3000,[0,0,0,0])]
 for (t0,a),(t1,b) in zip(events,events[1:]):
  if t0<=t<t1:
   u=max(0,min(1,(t-t1+45)/45)) if any(a) else 0
   w=u*u*(3-2*u)
   jaw,f,p,c=np.array(a)*(1-w)+np.array(b)*w
   c=min(c,jaw)
   Q=1-c/jaw if jaw else 1
   return jaw,Q*f,Q*p,c
 return 0,0,0,0
def sample(t):
 g=strength(t)
 a=pose(g);a[head]=[-2*g,3*g,0]
 b=ease((t-1450)/95)*(1-ease((t-1570)/140))
 j,f,p,c=cues(t)
 e=dict(eyeBlinkLeft=b,eyeBlinkRight=b,mouthSmileLeft=.23*g,mouthSmileRight=.23*g,browInnerUp=.13*g,jawOpen=j,mouthFunnel=f,mouthPucker=p,mouthClose=c)
 return a,e
def demo():
 images=[]
 for i in range(48):
  t=max(0,i*62.5-250)
  a,e=sample(t)
  frame=render(expr=e,pose=a,res=600,crop=(704,749,1700),transparent=True)
  images.append(frame.resize((400,400),Image.Resampling.LANCZOS))
 movie=io.BytesIO()
 images[0].save(movie,'WEBP',save_all=True,append_images=images[1:],duration=[63,62]*24,loop=0,quality=90,method=4)
 return movie.getvalue()
if __name__=='__main__':
 with open('C01-M1.webp','xb') as f:f.write(demo())
