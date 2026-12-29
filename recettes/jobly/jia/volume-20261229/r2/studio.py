"""J'IA • C01 private study. Original volumes in millimetre-like drafting
coordinates (2200 px/m). Front orthographic convention x right, y down, z out.
No borrowed geometry. Source textures must remain inside the review environment.
"""
import io,base64,sys,json,hashlib,math,struct
from pathlib import Path
import numpy as np
from scipy.interpolate import PchipInterpolator as Pchip
from scipy.ndimage import distance_transform_edt as edt, gaussian_filter
from PIL import Image,ImageDraw,ImageFont
def reference(raw,sha):
 assert hashlib.sha1(b'blob %d\0'%len(raw)+raw).hexdigest()==sha
 return np.array(Image.open(io.BytesIO(raw)).convert('RGB'))
catalog=[{"path":"assets/jia/reference-photos/IMG-20260921-WA6436.jpg","bytes":772038,"gitBlobSha1":"8c300fbc67a594e6d9d42d2f0ba533f4ab20f1bd","kind":"photo"},{"path":"assets/jia/reference-photos/IMG-20260921-WA6216.jpg","bytes":855445,"gitBlobSha1":"1f3460290d63dc3dd5cc7443f114e2a55c1171d0","kind":"photo"},{"path":"assets/jia/reference-photos/IMG-20260921-WA1399.jpg","bytes":894143,"gitBlobSha1":"4bdecffd108a4456c46c0fe4e0b3982aed9f1b08","kind":"photo"},{"path":"assets/jia/reference-photos/IMG-20260921-WA9562.jpg","bytes":937260,"gitBlobSha1":"b94c4d9056c3f8e36967cae0b7bf905bd3cac3d0","kind":"photo"}]
if '--pipe' in sys.argv:
 blobs=[base64.b64decode(v) for v in json.loads(input())]
else:
 blobs=[(Path(sys.argv[1])/r['path']).read_bytes() for r in catalog]
photos=[reference(b,r['gitBlobSha1']) for b,r in zip(blobs,catalog)]
A,B,C,D=photos
rng=np.random.default_rng(418)
pi=np.pi; sin=np.sin; cos=np.cos; exp=np.exp
def sat(x):return np.clip(x,0.,1.)
def smooth(x):x=sat(x);return x*x*(3-2*x)
def ip(x,y):return Pchip(x,y,extrapolate=True)
def stack(*q):return np.stack(np.broadcast_arrays(*q),-1).astype('f')
def unit(x):return x/np.maximum(np.linalg.norm(x,axis=-1,keepdims=True),1.e-8)
def gaussian(x,y,x0,y0,w,h):return exp(-((x-x0)/w)**2-((y-y0)/h)**2)
def line(points,n,closed=False):
 a=np.array(points,float)
 if closed:a=np.vstack([a,a[0]])
 u=np.r_[0,np.linalg.norm(np.diff(a,axis=0),axis=1).cumsum()]
 return ip(u,a)(np.linspace(0,u[-1],n))
# Frame paths measured in the front source. Geometry is separate from skin.
rim=np.array([[557,360],[561,344],[577,332],[600,328],[626,328],[655,333],[675,343],[686,358],[688,377],[681,401],[669,419],[652,430],[627,436],[603,435],[583,428],[567,412],[559,390]])
bridge=[[686,360],[700,356],[717,355],[733,359]]
def mirror(a):return [[1421-x,y-2] for x,y in a]
# Remove the frame from the sampled skin albedo to avoid double projection.
mask=Image.new('L',(1408,1472));d=ImageDraw.Draw(mask)
for path in [rim,mirror(rim),bridge,[[544,349],[557,350]],[[864,348],[879,348]]]:
 d.line([tuple(p) for p in line(path,140,len(path)>4)],fill=255,width=8)
inside=np.asarray(mask)>0
idx=edt(inside,return_distances=False,return_indices=True)
clean=A.copy();clean[inside]=A[tuple(idx[:,inside])]
for c in range(3):
 a=clean[:,:,c];a[inside]=gaussian_filter(a,1.9)[inside]
# Atlas packing. Remove black background from surface sampling at occlusion edges.
atlas=np.full((2048,2048,3),[24,18,22],dtype='uint8')
rects={}
def pack(name,im,x,y,w,h,ax,ay):
 a=im[y:y+h,x:x+w].copy()
 assert a.shape[:2]==(h,w)
 bg=(a.max(2)<25)
 if name in ('palm','sleeve'):
  skin=(a[:,:,0]>135)&(a[:,:,0].astype(int)>a[:,:,2].astype(int)+49)&(a[:,:,1]>62)
  bg|=(edt(skin)<3)&(np.indices(bg.shape)[0]<501)
 if name in ('palm','sleeve'):
  yy,xx=np.indices(bg.shape)
  bg|=(yy>555)&((a[:,:,2].astype(int)<a[:,:,0].astype(int)+22)&(np.abs(xx-186)>75))
 if name=='suit':
  bg|=(a[:,:,2].astype(int)<a[:,:,0].astype(int)+14)&(np.abs(np.indices(bg.shape)[1]-584)>354)
 if name!='face':
  idx=edt(bg,return_distances=False,return_indices=True)
  a[bg]=a[tuple(idx[:,bg])]
 atlas[ay:ay+h,ax:ax+w]=a
 rects[name]=(x,y,w,h,ax,ay)
pack('face',clean,277,0,858,800,0,0)
pack('suit',B,118,595,1180,877,865,0)
pack('palm',C,0,476,375,996,0,810)
pack('sleeve',C,1030,476,378,996,382,890)
# Dedicated UV padding from interior curl regions for occluded flanks.
hairAtlas=A.copy()
ry,rx=np.indices(A.shape[:2])
side=rx<709
bad=((A.max(2)<16)|(A[:,:,0].astype(float)-A[:,:,2]>55)|(A.min(2)>170))
bad|=((rx>483)&(rx<933)&(ry>350))
bad|=(ry<16)
def refl(q,period):return np.abs((q+period)%(period*2)-period)
tx=np.where(side,397+refl(rx-397,98),943+refl(rx-943,69))
ty=228+refl(ry-228,193)
patch=A[ty,tx]
hairAtlas[bad]=patch[bad]
pack('curl',hairAtlas,252,0,883,740,773,914)
pack('bite',D,550,499,275,124,1660,915)
def uv(k,x,y):
 a,b,w,h,u,v=rects[k]
 return stack((np.clip(x-a,1,w-2)+u+.5)/2048,(np.clip(y-b,1,h-2)+v+.5)/2048)
materials={'photo':(1,1,1),'gold':(1,.73,.32),'hair':(.114,.069,.067),'glint':(.24,.145,.112),'skin':(.67,.345,.22),'palm':(.85,.504,.344),'teeth':(.995,.933,.856),'cavity':(.17,.037,.049),'tongue':(.61,.21,.22),'blue':(.035,.18,.485),'lens':(.85,.94,1),'lashes':(.069,.035,.031)}
morphNames=['eyeBlinkLeft','eyeBlinkRight','jawOpen','mouthSmileLeft','mouthSmileRight','mouthFunnel','mouthPucker','browInnerUp','browDownLeft','browDownRight','eyeWideLeft','eyeWideRight','mouthClose']
bones={}
def bone(name,xyz,parent=None):bones[name]=(np.array(xyz,dtype='f'),parent);return name
root=bone('JIA_ROOT',[705,1450,0])
spine=bone('JIA_SPINE',[705,980,0],root)
neck=bone('JIA_THROAT',[705,675,0],spine)
head=bone('JIA_HEAD',[705,520,0],neck)
pieces=[]
def grid(name,p,mat,joint,tex=None,second=None,mix=0,morph=None,invert=False):
 h,w=p.shape[:2]
 a=np.arange(h*w).reshape(h,w)[:-1,:-1].ravel()
 tri=np.vstack([stack(a,a+1,a+w),stack(a+1,a+w+1,a+w)]).astype('i')
 if invert:tri=tri[:,::-1]
 if tex is None:tex=np.zeros((h,w,2),'f')
 v=p.reshape(-1,3)
 weights=np.broadcast_to(mix,(h,w)).astype('f').flatten()
 jj=np.zeros((len(v),4),dtype='uint16');jj[:,0]=list(bones).index(joint);jj[:,1]=list(bones).index(second or joint)
 wt=stack(1-weights,weights,0,0)
 if morph is not None:morph=morph.reshape(len(morphNames),-1,3)
 pieces.append((name,v,tri,tex.reshape(-1,2),mat,jj,wt,morph))
def tube(name,points,radius,mat,joint,n=7,texture=None,second=None,mix=0):
 path=np.array(points,float)
 T=unit(np.gradient(path,axis=0));z=np.array([0,0,1.])
 if abs(T@z).max()>.99:z=np.array([0,1.,0])
 U=unit(np.cross(T,z));V=unit(np.cross(T,U))
 th=np.linspace(0,2*pi,n+1)
 vec=U[:,None,:]*cos(th)[None,:,None]+V[:,None,:]*sin(th)[None,:,None]
 p=path[:,None,:]+vec*np.broadcast_to(radius,len(T))[:,None,None]
 grid(name,p,mat,joint,texture(p) if texture else None,second,mix,invert=True)
def ell(name,ctr,r,mat,j,fn=None,m=10,n=15):
 a,b=np.meshgrid(np.linspace(-pi,pi,n+1),np.linspace(-pi/2,pi/2,m+1))
 p=stack(cos(b)*sin(a),sin(b),cos(b)*cos(a))*r+ctr
 grid(name,p,mat,j,fn(p) if fn else None)
def faceShape(x,y):
 # Glabella, supraorbital ridges, eye sockets, malar fat pads, nasal
 # bridge, wings, alar creases, philtrum, lip cushions and chin.
 X=x-709
 g=lambda h,k,w,r:gaussian(X,y,h,k,w,r)
 D=12*g(0,300,52,60)+24*g(0,495,95,88)+22*g(0,580,57,36)
 for s in [-1,1]:
  D+=11*g(83*s,309,68,21)-17*g(s*77,365,60,31)+12*g(s*78,364,30,16)
  D+=13*g(s*98,425,46,44)+13*g(s*28,451,15,12)-8*g(s*24,459,12,6)
  D+=3*g(s*9,480,5,14)-5*g(s*63,512,11,14)
 D+=41*g(1,414,23,61)+39*g(1,441,25,18)-6*g(0,472,23,7)
 D+=13*g(0,505,47,13)+15*g(0,529,49,14)-4*g(0,551,48,8)
 return D
levels=[88,125,172,226,294,360,415,472,516,549,580,604,615,619]
width=ip(levels,[9,92,136,161,174,170,163,153,138,114,77,45,22,4])
center=ip(levels,[0,0,4,7,6,5,8,18,39,64,96,130,147,152])
depth=ip(levels,[10,91,136,166,180,181,179,162,140,104,61,21,6,1])
def fz(x,y):
 y=np.clip(y,88,619)
 k=np.sqrt(np.maximum(0,1-((x-709)/width(y))**2))
 return center(y)+depth(y)*k**.75+faceShape(x,y)*smooth(k*2)
def motion(x,y,z,bot,mask):
 X=x-709;Y=y-515;u=np.abs(X)
 m=np.zeros((13,)+x.shape+(3,),dtype='f')
 g=lambda h,k,w,r:gaussian(X,y,h,k,w,r)
 for s,i in [(1,0),(-1,1)]:
  # lid mesh closes progressively over the ocular prominence
  side=s*X
  mid=365-.12*(side-77)
  openmask=smooth((56-np.abs(side-77))/14)
  a=openmask*smooth((y-mid+45)/20)*smooth((mid+39-y)/17)
  m[i,...,1]=a*(mid+6-y)*.998
  m[i,...,2]=a*(6+.42*(mid-y))
  smile=g(58*s,514,43,37)
  m[3+i,...,0]=s*12*smile
  m[3+i,...,1]=-16*smile-4*g(84*s,449,60,48)
  m[3+i,...,2]=-5*smile+3*g(90*s,443,50,48)
  m[8+i,...,1]=10*g(52*s,304,53,23)
  m[10+i,...,1]=-.28*m[i,...,1]
 m[7,...,1]=-13*g(0,307,78,24)
 gap=sat(1-(X/58)**2)**.85
 spread=exp(-(Y/51)**2)
 m[2,...,1]=np.where(bot,27*gap*spread+12*g(0,569,105,73)*smooth((y-517)/32),-5*gap*spread)
 m[2,...,2]=np.where(bot,-9*g(0,557,104,65)*smooth((y-517)/27),0)
 for k,scale in [(5,.9),(6,1.12)]:
  m[k,...,0]=-scale*.45*X*g(0,516,78,39)
  m[k,...,2]=scale*15*g(0,516,65,36)
  m[k,...,1]=(np.where(bot,3,-3) if k==5 else np.where(bot,1,-1))*gap*spread
 m[12,...,1]=-m[2,...,1]
 m[12,...,2]=-m[2,...,2]+3*g(0,516,73,32)
 return m*mask[None,:,:,None]
# Separate upper and lower loops terminate on the lip line.
for bot in [False,True]:
 y0=np.r_[88:275:14,275:335:7,335:400:5,400:475:6,475:515:3.5,515] if not bot else np.r_[515:549:3,549:616:6,617,619]
 ang,y=np.meshgrid(np.r_[np.linspace(-pi,-1.38,8)[:-1],np.linspace(-1.38,1.38,71),np.linspace(1.38,pi,8)[1:]],y0)
 x=709+sin(ang)*width(y)
 y=y+1.2*cos((x-709)/19)*exp(-((y-515)/8)**2)
 k=cos(ang)
 z=np.where(k>=0,fz(x,y),center(y)+depth(y)*k)
 # Behind the temples and below the jaw the face turns into scalp.
 px=709+(x-709)*(.924+.076*smooth(k*2))
 py=np.minimum(y,611)
 p=stack(x,y,z)
 grid("JIA_FACE_LOCKED",p,"photo",head,uv("face",px,py),morph=motion(x,y,z,bot,smooth(k*3)))
# Recessed, curved oral cavity. Teeth are behind the lip edge.
tx,ty=np.meshgrid(np.linspace(-69,69,36),np.linspace(482,558,15))
grid('mouth-cavity',stack(709+tx,ty,173-.005*tx**2),'cavity',head)
tx,ty=np.meshgrid(np.linspace(-54,54,42),np.linspace(-1,1,14))
# Upper arcade is convex in depth with the natural lower dental edge.
sx=677+tx*1.28
sy=570+.17*(sx-677)-.0025*(sx-677)**2+ty*12
grid('enamel',stack(709+tx,512+ty*10.5-.002*tx**2,191-.006*tx**2-ty*ty*3),'photo',head,uv('bite',sx,sy))
ell("tongue",[709,546,173],[40,10,6],"tongue",head)
for s in [-1,1]:
 ell('stud',[709+s*174,452,102],[5,6,5],'gold',head,m=6,n=8)
 ell('ear',[709+s*165,401,82],[30,64,28],'photo',head,lambda p:uv("face",np.clip(p[:,:,0],520,901),p[:,:,1]))
 th=np.linspace(0,2*pi,41)
 tube("creole",stack(709+s*174+16*cos(th),484+30*sin(th),96+12*cos(th)),4.4,'gold',head,7)
# Separate frame, temples and optically clear lenses
for i,path in enumerate([rim,mirror(rim),bridge]):
 xy=line(path,65 if i<2 else 12,i<2)
 x,y=xy.T
 z=237-0.00156*(x-710)**2
 tube("rim",stack(x,y,z),1.82 if i<2 else 1.95,'gold',head,6)
 if i<2:
  c=xy.mean(0)
  l=np.linspace(.001,.994,4)[:,None,None];u=c+(xy[None,:,:]-c)*l
  grid("lens",stack(u[:,:,0],u[:,:,1],236-.00156*(u[:,:,0]-710)**2),"lens",head)
for s in [-1,1]:
 tube("temple",line([[710+s*154,348,205],[710+s*170,348,198],[710+s*179,353,70],[710+s*178,359,-5]],20),3.0,'gold',head)

# Hair is a closed crown and two side volumes with individual twist locks.
# The locks terminate in free 3D coils. Their roots follow the same skull.
hairTop=ip([315,344,400,492,550,650,740,835,936,1000,1065,1098],[330,234,150,70,35,2,0,14,68,130,248,327])
hairEnd=ip([315,337,378,419,468,510,534,547,594,649,696,769,815,850,873,896,924,976,1012,1052,1098],[378,468,546,589,631,659,661,575,306,206,178,163,191,224,309,651,645,602,549,455,360])
def hairUV(x,y):return uv('curl',x,y)
def hairBack(x,y):
 return uv("curl",414+refl(x-402,81),186+refl(y-186,278))
def curlTube(p):
 return hairUV(p[:,:,0],p[:,:,1])
# Underlayers surround the nape and are recessed behind the lobes.
ell('nape',[708,369,-175],[304,320,191],"photo",head,lambda p:hairBack(p[:,:,0],p[:,:,1]),28,38)
# Construct closed lateral silhouettes from hand placed cross-sections.
for right in [False,True]:
 data=[[52,547,598,45,40],[99,449,596,50,98],[164,386,588,68,131],[217,354,574,60,144],[288,322,564,38,155],[343,315,521,18,151],[419,328,503,-10,127],[487,347,486,-18,114],[533,384,503,-27,118],[605,443,555,-52,86],[653,493,549,-56,49],[665,516,533,-51,9]]
 if right:data=[[65,845,879,10,20],[109,841,947,31,100],[192,859,1030,36,105],[259,881,1061,25,120],[340,899,1090,21,118],[421,913,1071,-8,104],[488,908,1059,-24,119],[541,897,1018,-32,110],[608,849,966,-56,84],[641,872,922,-68,38],[647,888,896,-69,5]]
 sec=np.array(data);q,y=np.meshgrid(np.linspace(-pi,pi,29),np.linspace(sec[0,0],sec[-1,0],36))
 left,rgt,z0,depth0=ip(sec[:,0],sec[:,1:])(y).transpose(2,0,1)
 x=.5*(left+rgt)+.5*(rgt-left)*sin(q)
 z=z0+depth0*cos(q)
 x+=6*sin(y*.18+q)*sin(q*4+y*.062)
 z+=8*cos(y*.10)*sin(x*.166)
 grid("coils",stack(x,y,z),"photo",head,hairUV(x,y))
 for side in [0,1]:
  for j in range(12):
   yc=240+j*28
   yy=np.linspace(yc-40,min(sec[-1,0]-2,yc+33),11)
   a,b,c,e=ip(sec[:,0],sec[:,1:])(yy).T
   phase=yy*.224+j
   xx=(a if not side else b)+6*cos(phase)+rng.uniform(-6,6)
   zz=c+14+8*sin(phase)
   if yc>540:continue
   tube('ringlet',stack(xx,yy,zz),rng.uniform(4,9)*(1+cos(phase)*.18),'photo',head,4,curlTube)
# asymmetric part and crown
f=ip([338,375,407,462,539,584,633,695,774,828,871,925,984,1020,1078],
 [[256,298,4,16],[180,311,64,72],[132,346,63,101],[69,365,67,136],[17,331,92,125],[4,270,112,101],[-9,206,124,98],[-18,172,120,79],[-12,163,115,78],[4,191,98,94],[31,277,65,93],[60,326,41,111],[119,326,32,66],[174,318,30,68],[296,320,2,19]])
x,q=np.meshgrid(np.linspace(338,1078,66),np.linspace(-pi,pi,29))
top,bot,mid,r=f(x).transpose(2,0,1)
y=(top+bot)*.5+(bot-top)*.5*sin(q)
z=mid+r*cos(q)+6*cos(y*.076+x*.145)
y+=7*cos(x*.13+q*3)*sin(x*.041)
grid("curl-sweep",stack(x,y,z),"photo",head,hairUV(x,y))
for j in range(41):
 right=j>=24
 frac=(j-24)/16 if right else j/23
 tipx=1070-151*frac if right else 322+192*frac
 tipy=346+232*sin(frac*pi*.95)+rng.uniform(-19,36)
 tipz=72+28*rng.random()
 ctrl=[(tipx+836)/2+(56 if right else -84),53+73*frac,208]
 path0=np.array([805+11*rng.normal(),54+70*rng.random(),134+42*rng.random()])
 u=np.linspace(0,1,33)[:,None]
 p=(1-u)**2*path0+2*u*(1-u)*ctrl+u*u*[tipx,tipy,tipz]
 phase=u[:,0]*rng.uniform(68,98)+j
 p+=stack(7*cos(phase),5*sin(phase),9*sin(phase))
 rad=(5+7*rng.random())*(1+.22*cos(phase))*np.minimum(1,(1-u[:,0])*8+.18)
 tube('twist',p,rad,'photo',head,4,curlTube)
# Collar and neck. The surface moves with the throat as well as the jaw.
def loft(rows,ny,nx,shape=1.):
 R=np.array(rows);q,y=np.meshgrid(np.linspace(-pi,pi,nx+1),np.linspace(R[0,0],R[-1,0],ny))
 mid,w,off,r=np.moveaxis(ip(R[:,0],R[:,1:])(y),-1,0)
 return mid+w*sin(q),y,off+r*np.sign(cos(q))*np.abs(cos(q))**shape,cos(q)
x,y,z,k=loft([[478,709,88,6,80],[543,709,105,17,87],[644,707,116,12,106],[713,698,147,20,115],[862,690,162,20,159],[989,689,106,3,149]],20,28)
v=stack(x,y,z)
mx=np.zeros((13,*x.shape,3),'f')
for i in range(13):
 mx[i,:,:,2]=(1.8 if i==2 else .12)*sin((i+2)*x/180)*gaussian(x,y,709,606,74,60)*sat(k)
grid("JIA_NECK",v,'photo',neck,uv('suit',np.clip(x,595,793),np.clip(y+85,704,1092)),head,smooth((670-y)/130),mx)
# Jacket tailoring, raised folds following the scarf and lapel edges.
x,y,z,k=loft([[616,690,139,-3,102],[668,686,184,5,150],[706,686,244,0,169],[750,688,409,0,172],[812,688,494,0,175],[875,693,501,0,193],[1000,696,445,0,237],[1125,700,420,0,224],[1300,700,388,3,188],[1480,701,347,4,171],[1506,701,300,-11,153]],47,72,.73)
X=x-690
fy=y+85-136*smooth((y-970)/560)
front=smooth((k-.12)*3)
edge=136+47*np.sin(np.clip((y-630)/813,0,1)*pi)
lapel=292-.22*(y-828)
z+=front*(27*smooth((edge-np.abs(X))/17)+13*exp(-((np.abs(X)-lapel)/13)**2)+10*exp(-((np.abs(X)-edge)/10)**2)+9*sin(X/22+y/55)*smooth((edge-np.abs(X))/13))
opening=112*sat((915-y)/261)
z-=front*39*smooth((opening-np.abs(X))/24)
z-=front*52*smooth((695-y)/70)*smooth((155-np.abs(X))/55)
# Map shoulder fabric by location. The V is cut under the neck.
sx=np.where(k<.25,310+np.abs(X)%38,x)
sx=sx+(690+.73*X-sx)*smooth((opening-np.abs(X))/31)
sy=np.maximum(fy,694+.34*np.abs(X))
yy=y-(1-smooth((y-616)/79))*np.minimum(np.abs(X)*.11,14)+smooth((112-np.abs(X))/18)*smooth((674-y)/50)*42
grid('tailored-jacket',stack(x,yy,z),'photo',spine,uv("suit",sx,sy))
# Right and left sleeves each join the forearm at a flexed elbow.
def arm(s):
 side="L" if s==1 else "R"
 def coord(x):return 704+s*(704-x)
 def point(x,y,z):return [coord(x),y,z]
 shoulder=bone("JIA_SHOULDER_"+side,point(294,821,6),spine)
 elbow=bone("JIA_ELBOW_"+side,point(224,1364,175),shoulder)
 wrist=bone("JIA_WRIST_"+side,point(258,846,315),elbow)
 part='palm' if s==-1 else 'sleeve'
 def textile(x,y):
  return uv(part,coord(np.clip(x,157-.125*(y-1040),343)),np.clip(y,997,1464))
 x,y,z,k=loft([[745,291,10,5,15],[763,290,75,8,79],[822,285,116,16,117],[987,277,125,61,122],[1162,242,134,98,130],[1351,225,132,157,116],[1455,228,109,180,86],[1500,226,9,179,20]],25,23)
 z+=4*cos(y/16+x/35)*smooth(k)
 grid('tailored-upper',stack(coord(x),y,z),'photo',shoulder,uv("suit",np.where(s<0,227+(x-230)*.26,1156-(x-230)*.29),np.clip(y+161,916,1430)),elbow,smooth((y-1247)/220),invert=s>0)
 x,y,z,k=loft([[961,254,58,290,60],[985,254,72,295,75],[1036,254,88,301,99],[1132,250,102,310,112],[1266,236,125,287,132],[1377,230,128,235,133],[1464,227,92,197,96],[1498,226,11,190,13]],28,28)
 y+=smooth((1210-y)/249)*(114*sat(k)+37*(1-k*k))
 z+=4*sin(y*.045)*sat(k)
 grid('fitted-cuff',stack(coord(x),y,z),'photo',elbow,textile(x,y),invert=s>0)
 # turned cuff piping
 a=np.linspace(0,2*pi,48)
 
 x,y,z,k=loft([[640,146,11,327,6],[665,138,51,338,20],[686,139,64,340,31],[706,157,74,341,34],[726,182,86,337,36],[752,201,87,331,43],[781,225,90,324,47],[810,245,79,319,42],[858,263,54,309,49],[924,265,55,304,55],[1026,257,56,297,62],[1078,254,46,285,43],[1105,252,43,266,26]],33,24)
 def handUV(x,y):
  # right-hand region has the same pose but slightly different thumb angle
  sx=x+(np.clip(x,217,302)-x)*smooth((y-797)/62)
  return uv(part,coord(np.clip(sx,27,326)),np.minimum(1026,np.maximum(518,y)))
 grid("metacarpus",stack(coord(x),y,z),"photo",wrist,handUV(x,y),elbow,smooth((y-831)/95),invert=s>0)
 fingers=[
 ('INDEX',[[188,715,321,24],[139,645,325,20],[113,595,324,17],[90,557,321,16],[80,548,319,4]]),
 ('MIDDLE',[[159,716,336,23],[108,623,339,20],[79,560,335,17],[47,522,323,13],[34,514,312,3]]),
 ('RING',[[145,718,344,22],[90,650,358,19],[62,583,350,16],[35,547,339,12],[25,539,330,2]]),
 ('PINKY',[[134,727,349,17],[81,682,368,16],[58,634,364,13],[42,605,350,11],[36,595,345,2]]),
 ('THUMB',[[276,792,349,39],[254,724,362,29],[237,676,377,27],[221,635,372,17],[223,619,367,3]])]
 for finger,pts in fingers:
  chain=[];prev=wrist
  for i,(a,b,c,r) in enumerate(pts[:3]):
   prev=bone('JIA_'+finger+'_'+side+('' if i==0 else '_'+str(i)),point(a,b,c),prev)
   chain.append(prev)
  f=ip(np.arange(5),pts)
  for i in range(3):
   t=np.linspace(i,i+1 if i!=2 else 4,6 if i<2 else 11)
   xx,yy,zz,rr=f(t).T
   j=chain[i]
   p=stack(coord(xx),yy,zz)
   tube("digit",p,rr,'photo',j,7,lambda q:handUV(coord(q[:,:,0]),q[:,:,1]),chain[min(i+1,2)],smooth((t-i-.60)/.4)[:,None])
for side in [-1,1]:arm(side)

# glTF 2.0 packaging. Shared skinned hierarchy and compact texture atlas.
from collections import defaultdict
def normals(p,t):
 x,y,z=p[t].transpose(1,0,2)
 n=np.cross(y-x,z-x)
 N=np.zeros_like(p)
 for j in range(3):np.add.at(N,t[:,j],n)
 N[np.linalg.norm(N,axis=1)<1e-11]=[0,0,1]
 return unit(N)
def grouped():
 groups=defaultdict(list)
 for name,v,t,tex,mat,j,wt,m in pieces:
  groups[(name if m is not None else 'C01_'+mat,mat)].append((v,t,tex,j,wt,m))
 for (name,mat),group in groups.items():
  v,t,tex,j,wt,m=zip(*group)
  tri=np.vstack([q+n for q,n in zip(t,np.cumsum([0]+list(map(len,v))))])
  pts=np.round(np.vstack(v).astype('d'),3)
  # Collapse zero-area polar faces before export
  a,b,c=pts[tri].transpose(1,0,2)
  tri=tri[np.linalg.norm(np.cross(b-a,c-a),axis=1)>.0001]
  assert np.isfinite(pts).all() and tri.max()<65535
  yield name,mat,pts,tri,np.vstack(tex),np.vstack(j),np.vstack(wt),np.concatenate(m,axis=1) if m[0] is not None else None
def world(x):return (x-[704,760,0])*[1/2200,-1/2200,1/2200]
def packGlb():
 blob=bytearray()
 g=dict(asset={'version':'2.0','generator':'Jobly private C01 · direct section modelling · review only'},scene=0,scenes=[dict(nodes=[0])],nodes=[],meshes=[],materials=[],accessors=[],bufferViews=[],skins=[],images=[],textures=[dict(source=0,sampler=0)],samplers=[dict(minFilter=9987,magFilter=9729,wrapS=33071,wrapT=33071)])
 def add(b):
  while len(blob)%4:blob.extend(b'\0')
  g['bufferViews'].append(dict(buffer=0,byteOffset=len(blob),byteLength=len(b)))
  blob.extend(b)
  return len(g['bufferViews'])-1
 def accessor(x,kind='VEC3',fmt=5126,extent=False):
  if fmt==5126:
   x=np.round(np.asarray(x,dtype='d'),7)
   x[x==0]=0.
  a=np.ascontiguousarray(x,dtype='<f4' if fmt==5126 else '<u2')
  it=dict(componentType=fmt,bufferView=add(a.tobytes()),type=kind,count=len(a))
  if extent:it.update(min=a.min(0).tolist(),max=a.max(0).tolist())
  g['accessors'].append(it)
  return len(g['accessors'])-1
 out=io.BytesIO();Image.fromarray(atlas).resize((1536,1536),Image.Resampling.LANCZOS).save(out,'JPEG',quality=94,subsampling=0,optimize=True)
 g['images'].append(dict(mimeType='image/jpeg',bufferView=add(out.getvalue())))
 for mat,color in materials.items():
  rgb=np.array(color)**2.2
  pbr=dict(baseColorFactor=rgb.tolist()+[.055 if mat=='lens' else 1.],metallicFactor=.76 if mat=='gold' else 0.,roughnessFactor=.31 if mat in ('gold','lens') else .81)
  item=dict(name=mat,doubleSided=True,pbrMetallicRoughness=pbr)
  if mat=='photo':
   pbr['baseColorTexture']={'index':0}
   pbr['baseColorFactor']=[.48,.48,.48,1.]
   # Mixed baked and directional response for the reference-lit fabric and skin.
   item.update(emissiveTexture={'index':0},emissiveFactor=[.18,.18,.18])
  if mat=='lens':
   item.update(alphaMode='BLEND',extensions={'KHR_materials_unlit':{}})
   g['extensionsUsed']=['KHR_materials_unlit']
   pbr['baseColorFactor']=[.23,.29,.34,.025]
  g['materials'].append(item)
 ib=[]
 for name,(center,parent) in bones.items():
  pos=world(center)
  loc=pos.copy()
  if parent:
   loc-=world(bones[parent][0])
   g['nodes'][list(bones).index(parent)].setdefault("children",[]).append(len(g["nodes"]))
  g['nodes'].append(dict(name=name,translation=loc.tolist()))
  inv=np.eye(4);inv[:3,3]=-pos
  ib.append(inv.T.flatten())
 g['skins'].append(dict(name="C01",skeleton=0,joints=list(range(len(bones))),inverseBindMatrices=accessor(ib,'MAT4')))
 for name,mat,v,t,tex,j,wt,m in grouped():
  q=world(v);t=t[:,::-1]
  a={'POSITION':accessor(q,extent=True),'NORMAL':accessor(normals(q,t)),'TEXCOORD_0':accessor(tex,"VEC2"),'JOINTS_0':accessor(j,'VEC4',5123),'WEIGHTS_0':accessor(wt,'VEC4')}
  prim=dict(attributes=a,indices=accessor(t.flatten(),'SCALAR',5123),material=list(materials).index(mat))
  mesh=dict(name=name,primitives=[prim])
  if m is not None:
   prim.update(targets=[dict(POSITION=accessor(x*[1/2200,-1/2200,1/2200],extent=True)) for x in m])
   mesh.update(weights=[0.]*len(morphNames),extras=dict(targetNames=morphNames))
  g['scenes'][0]['nodes'].append(len(g['nodes']))
  g['nodes'].append(dict(name=name,mesh=len(g["meshes"]),skin=0))
  g["meshes"].append(mesh)
 # Embedded diagnostic action, separate from the playback clock.
 def channel(anim,k,node,values,kind):
  idx=len(anim['samplers']);anim['samplers'].append(dict(input=times,output=accessor(values,kind),interpolation='LINEAR'))
  anim['channels'].append(dict(sampler=idx,target=dict(node=node,path=k)))
 g['animations']=[]
 for label,seconds in [('greeting-listen-idle',12),('expression-check',26)]:
  anim={'name':label,'samplers':[],'channels':[]};g['animations'].append(anim)
  t=np.arange(seconds*30+1)/30;times=accessor(t[:,None],'SCALAR',extent=True)
  if seconds==12:
   kf=[0,1,2,3.1,4,4.55,5,5.5,6.1,7,8.4,10.2,11,12]
   for name,axis,deg in [
     ('JIA_HEAD',1,[0,1,-5,-4,1,2,3,2,1,0,12,-12,-4,0]),
     ('JIA_WRIST_L',2,[0,0,0,1,10,-8,11,-7,6,0,0,-5,0,0]),
     ('JIA_SHOULDER_L',2,[0,0,1,1,3,3,2,1,2,0,0,1,0,0]),
     ('JIA_ELBOW_R',0,[0,1,4,5,0,0,0,0,0,-4,1,0,0,0]),
     ('JIA_SPINE',0,[0,.5,1,.6,.2,0,0,.2,.6,.5,.1,.6,.4,0])]+[
     ('JIA_'+finger+'_'+side,0,[0,1,4,5,2,2,1,2,0,0,4,5,2,0]) for side in ['L','R'] for finger in ['INDEX','MIDDLE','RING','PINKY','THUMB']]:
    rad=ip(kf,deg)(t)*pi/360.;q=np.zeros((len(t),4));q[:,axis]=sin(rad);q[:,3]=cos(rad)
    channel(anim,'rotation',list(bones).index(name),q,'VEC4')
   w=np.zeros((len(t),13))
   w[:,0]=w[:,1]=np.maximum(0,1-(np.abs(t[:,None]-[1.15,3.5,7.22,10.71])/.12).min(1))
   w[:,3]=w[:,4]=ip([0,2,4.8,6,8,12],[0,.18,.84,.7,.2,0])(t)
   w[:,7]=.6*exp(-((t-2.7)/.52)**2)
  else:w=sat(1-np.abs(t[:,None]-np.arange(1,26,2)[None,:]))
  for i,node in enumerate(g['nodes']):
   if node['name'] in ['JIA_FACE_LOCKED','JIA_NECK']:channel(anim,'weights',i,w.flatten(),'SCALAR')
 while len(blob)%4:blob+=b'\0'
 g['buffers']=[dict(byteLength=len(blob))]
 data=json.dumps(g,separators=(',',':')).encode('utf8');data+=b' '*(-len(data)%4)
 return struct.pack('<4sIIII',b'glTF',2,28+len(data)+len(blob),len(data),0x4E4F534A)+data+struct.pack('<I4s',len(blob),b'BIN\x00')+blob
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
raw=packGlb()
decoded,texmap,meta=decode(raw)

if __name__=='__main__':
 path=Path(sys.argv[2])
 path.write_bytes(raw)
 print("STUDY",len(raw),hashlib.sha256(raw).hexdigest(),sum(len(x[2]) for x in decoded),sum(len(x[3]) for x in decoded),len(bones),len(morphNames))

 n=struct.unpack_from('<I',raw,12)[0]
 info=json.loads(raw[20:20+n])
 block=raw[n+28:]
 print("PARTS",*[hashlib.sha256(a).hexdigest() for a in (block[:info['bufferViews'][0]['byteLength']],b''.join(block[x['byteOffset']:x['byteOffset']+x['byteLength']] for x in info['bufferViews'][1:]))])