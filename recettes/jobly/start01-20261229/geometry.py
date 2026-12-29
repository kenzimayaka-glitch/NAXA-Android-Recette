from math import sin,cos
import re,sys
from itertools import combinations
def phase(t,a,b):
 x=max(0,min(1,(t-a)/(b-a)));return x**3*(10+x*(-15+6*x))
def check(kotlin,path):
 from PIL import Image,ImageChops
 atlas=Image.open(path).getchannel('A')
 ink={}
 pixelOverlap=0
 family=[]
 for l in re.findall(r'Brand\("([^"]+)", ([\d, ]+)\)',kotlin):
  x,y,w,p,lft,top,sw,sh=map(int,l[1].split(', '))
  ink[l[0]]=atlas.crop((lft,top,lft+sw,top+sh))
  family.append((l[0],x,y,w,p,sh/sw))
 assert len(family)==23 and family[-2][0]=='jobly' and family[-3][0]=='kiosko'
 assert not ('rotate(' in kotlin or 'scaleX' in kotlin)
 overlaps={}
 for ms in range(1501):
  t=ms/1500
  zoom=phase(t,.483,.713)
  visible=[]
  for i,(name,x,y,w,p,r) in enumerate(family):
   if p in (1,2):
    outer=p==1
    d=.064*(.5+.5*cos(i*1.83))+(.038 if outer else 0)
    onset=phase(t,.07+d,.251+d)
    ex=phase(t,.459+d*.38,.631+d*.42) if outer else phase(t,.433+d*.33,.563+d*.27)
    depth=(1-onset)*(.051 if outer else .097)-ex*.076+(.47-t)*.047*p
    tang=(1-onset)*15+(t-.43)*9*p-ex*5
    x,y=x+(x-540)*depth-(y-940)/820*tang,y+(y-940)*depth+(x-540)/460*tang
    w=w*(.77+.23*onset-.29*ex);a=onset*(1-ex)
   elif p==0:
    parent=phase(t,0,.16);out=phase(t,.428,.562)
    y=892+31*(1-parent)-98*out;w=501+55*(1-phase(t,0,.36))-100*out
    a=(.84+.16*parent)*(1-out)
   else:
    a=phase(t,.091,.301)
    y=(y+23*(1-a))*(1-zoom)+811*zoom
    w=w*(.79+.21*a)*(1-zoom)+min(445,430/r)*zoom
   if a>=.012:visible.append((name,x,y,w,w*r,a))
  for (a,x,y,w,h,u),(b,X,Y,W,H,v) in combinations(visible,2):
   if abs(X-x)<(w+W)/2 and abs(Y-y)<(h+H)/2:
    def place(k,x,y,w,h):
     im=Image.new('L',(1080,1920))
     im.paste(ink[k].resize((round(w),round(h)),Image.Resampling.BILINEAR),(round(x-w/2),round(y-h/2)))
     return im
    if ImageChops.multiply(place(a,x,y,w,h),place(b,X,Y,W,H)).getbbox():pixelOverlap+=1
    overlaps[(a,b)]=max(round(min(u,v),4),overlaps.get((a,b),0))
 print("GEOMETRY",len(family),len(overlaps),pixelOverlap)
 assert not pixelOverlap
if __name__=="__main__":check(open(sys.argv[1]).read(),sys.argv[2])
