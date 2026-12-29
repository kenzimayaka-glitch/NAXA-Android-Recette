from studio import *
# Private C01 R2 driver. Keep other rigs and the Android runtime unchanged.
def blend(jaw, funnel, pucker, close):
 def finite(x):return float(np.clip(x,0,1)) if np.isfinite(x) else 0.
 a,f,p,c=map(finite,[jaw,funnel,pucker,close])
 return dict(jawOpen=a,mouthFunnel=f*(1-c),mouthPucker=p*(1-c),mouthClose=a*c)
count=len(pieces[0][1]);n=85
i=np.arange(count-n,count)
_,_,v,_,_,j,w,m=decoded[0]
assert decoded[0][0]=="JIA_FACE_LOCKED"
def gap(expr):
 z=v.copy()[np.r_[i,i+n],1]
 for name,value in expr.items():z+=m[morphNames.index(name),np.r_[i,i+n],1]*value
 return (z[n:]-z[:n])/2.2
rawmin=gap({'mouthClose':1}).min()
assert rawmin<-14
cases=closed=0;lo=hi=0.
for q in np.ndindex(9,9,9,9):
 vals=np.array(q)/8
 E=blend(*vals)
 y=gap(E)
 assert np.isfinite(y).all() and y.min()>-1.e-5
 lo=min(lo,y.min());hi=max(hi,y.max());cases+=1
 if vals[3]==1:
  assert np.abs(y).max()<1.e-5
  closed+=1
for i0 in (np.nan,np.inf,-np.inf,-2,2):
 assert all(0<=f<=1 for f in blend(i0,1,i0,i0).values())
print(json.dumps(dict(C01="R2",signedYRawMinimumMM=round(float(rawmin),5),cases=cases,fullClosed=closed,points=n,signedYMinMM=round(float(lo),6),signedYMaxMM=round(float(hi),6),nonFiniteAndBounds=5)))
def font(n,b=False):
 return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans'+('-Bold' if b else '')+'.ttf',n)
def show(img,label='jpg',quality=90):
 f=io.BytesIO();img.convert('RGB').save(f,'JPEG',quality=quality,optimize=True);print(label,base64.b64encode(f.getvalue()).decode())
def sheet(w,h,title,sub):
 im=Image.new('RGB',(w,h),'#f5f2e9');d=ImageDraw.Draw(im)
 d.rectangle((0,0,w,102),'#0c2447');d.rectangle((25,24,32,79),'#ffe331')
 d.text((54,16),title,font=font(34,True),fill='white')
 d.text((55,62),sub,font=font(19),fill='#c8def7')
 return im,d


im,d=sheet(1440,680,"J’IA    /    07     Fermeture des lèvres","Banc local R2    •    Vue de contrôle du défaut et du mélange borné    •    Géométrie réimportée    •    Sans audio")
for j,(e,desc,info) in enumerate([({'mouthClose':1},"Commande brute","Croisement des lèvres"),(blend(0,0,0,1),"Fermeture corrigée","Mâchoire au repos"),(blend(.62,.45,.21,.3),"Articulation","Fermeture à 30 %"),(blend(.62,.45,.21,1),"Fermeture corrigée","Même attaque, fermeture à 100 %")]):
 x=18+j*354
 im.paste(render(0,e,res=516,crop=(708,410,548)).convert('RGB').resize((340,340),Image.Resampling.LANCZOS),(x,122))
 im.paste(render(0,e,res=440,crop=(708,515,201),clay=True).convert('RGB').crop((0,143,440,297)).resize((340,119),Image.Resampling.LANCZOS),(x,467))
 d.text((x,602),desc,font=font(22,True),fill='#132b4a')
 d.text((x,636),info,font=font(17),fill='#244159')
show(im,'bounds',90)