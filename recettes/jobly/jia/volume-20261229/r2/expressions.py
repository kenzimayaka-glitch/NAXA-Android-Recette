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


names=['Clignement G','Clignement D','Mandibule','Sourire G','Sourire D','Ouverture ronde','Lèvres pincées','Sourcils internes','Sourcil G','Sourcil D','Ouverture œil G','Ouverture œil D','Fermeture']
im,d=sheet(1440,1640,"J’IA    /    06     Déformations de contrôle","Séquence expression-check du GLB    •    Commandes isolées au maximum    •    C01 R2   /   sans phonation")
for j in range(15):
 x=20+(j%5)*282;y=128+(j//5)*500
 if j==0: e,p=channels(1,0);name="Repos";note="0 s"
 elif j<14:
  second=j*2-1;e,p=channels(1,second*30);name=names[j-1];note=str(second)+" s    /    "+morphNames[j-1]
  assert round(e[morphNames[j-1]],4)==1 and sum(e.values())==1
 else:e={'jawOpen':1,'mouthClose':1};p={};name='Test combiné';note='Ouverture et fermeture'
 im.paste(render(0,e,p,res=480,crop=(708,375,622)).convert('RGB').resize((268,268),Image.Resampling.LANCZOS),(x,y))
 d.text((x+1,y+278),name,font=font(20,True),fill='#132b4a')
 d.text((x+1,y+310),note,font=font(16),fill='#244159')
 center=349 if j in (1,2,8,9,10,11,12) else 514
 im.paste(render(0,e,p,res=408,crop=(708,center,398),clay=True).convert('RGB').crop((0,102,408,306)).resize((268,134),Image.Resampling.LANCZOS),(x,y+344))
show(im,'expressions',87)
