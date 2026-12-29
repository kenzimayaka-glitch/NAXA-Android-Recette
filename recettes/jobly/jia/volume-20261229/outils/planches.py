# Use next to studio.py, with the checked out repository as first argument
from studio import *
def font(n,b=False):
 return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans'+('-Bold' if b else '')+'.ttf',n)
def show(img,label='jpg',quality=90):
 f=io.BytesIO();img.convert('RGB').save(f,'JPEG',quality=quality,optimize=True);Path(label+".jpg").write_bytes(f.getvalue())
def sheet(w,h,title,sub):
 im=Image.new('RGB',(w,h),'#f5f2e9');d=ImageDraw.Draw(im)
 d.rectangle((0,0,w,102),'#0c2447');d.rectangle((25,24,32,79),'#ffe331')
 d.text((54,16),title,font=font(34,True),fill='white')
 d.text((55,62),sub,font=font(19),fill='#c8def7')
 return im,d

def cropview(yaw,e):
 return render(yaw,e,res=680,crop=(709,363,842)).convert('RGB').resize((465,465),Image.Resampling.LANCZOS)
im,d=sheet(1450,1188,"J’IA    /    02     Épreuve de volume C01","Rendu logiciel du GLB réimporté    •    Caméra orthographique    •    Identité et matériaux en revue privée")
smile={'mouthSmileLeft':.92,'mouthSmileRight':.92,'jawOpen':.69,'browInnerUp':.12}
for i,ang in enumerate([-15,0,15]):
 x=20+i*475
 for j,e in enumerate([{},smile]):
  y=120+j*525
  view=cropview(ang,e)
  im.paste(view,(x,y))
  d.text((x+2,y+474),("Sourire" if j else "Repos")+"    /    "+str(ang)+"°",font=font(20,True),fill='#132b4a')
show(im,"angles",91)
im,d=sheet(1480,997,"J’IA    /    03     De la référence au maillage","Même géométrie en deux poses    •    Références en première colonne    •    Ce banc local ne reproduit pas la lumière Android")
for i,caption in enumerate(["Photo du dépôt","Relief sans albédo","Rendu texturé"]):
 x=18+i*484
 d.text((x+4,118),caption,font=font(22,True),fill='#0a2c51')
for j,e in enumerate([{},smile]):
 y=162+j*407
 if j==0:photo=Image.fromarray(A).crop((287,0,1129,842))
 else: photo=Image.fromarray(C)
 im.paste(photo.resize((391,391),Image.Resampling.LANCZOS),(55,y))
 for k in range(2):
  opts=dict(crop=(709,421,842)) if j==0 else dict(crop=(704,735,1594),pose={head:[0,0,6]})
  im.paste(render(0,e,res=686,clay=k==0,**opts).convert("RGB").resize((391,391),Image.Resampling.LANCZOS),(542+k*484,y))
show(im,"compare",91)
im,d=sheet(1460,1000,"J’IA    /    04     Écoute, articulation et geste","Contrôle du buste    •    Joints et déformations du même GLB    •    Les expressions sont pilotées manuellement, sans audio")
for i,(expr,pose,caption) in enumerate([
 ({"eyeBlinkLeft":1,"eyeBlinkRight":1,"mouthClose":.12,"jawOpen":.12},{head:[0,4,4]},"Clignement"),
 ({"jawOpen":.45,"mouthFunnel":.9,"mouthPucker":.75},{head:[0,-6,-2]},"Voyelle arrondie"),
 ({"jawOpen":.77,"mouthSmileLeft":.85,"mouthSmileRight":.85},{head:[-2,2,4],"JIA_WRIST_L":[0,0,-4]},"Accueil")]):
 x=17+i*479
 im.paste(render(0,expr,pose,res=614,crop=(709,410,615)).convert('RGB').crop((0,84,614,516)).resize((471,332),Image.Resampling.LANCZOS),(x,116))
 im.paste(render(0,expr,pose,res=740,crop=(704,742,1634)).convert('RGB').resize((471,471),Image.Resampling.LANCZOS),(x,463))
 d.text((x,945),caption,font=font(22,True),fill='#132b4a')
show(im,"poses",91)

