from studio import *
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


import subprocess,os
import base64,io,os,subprocess,hashlib
from PIL import Image

import base64,io,os,subprocess,hashlib
from PIL import Image
v=(Path(sys.argv[1])/'assets/jia/reference-photos/VID-20260921-WA0826.mp4').read_bytes()
assert hashlib.sha1(b'blob %d\0'%len(v)+v).hexdigest()=='08cffed0b0d5241ef9dcf32b9e57991f0c7b651c'
fd=os.memfd_create('C01.mp4');os.write(fd,v);os.lseek(fd,0,0)
b=subprocess.check_output(['ffmpeg','-v','error','-i','/proc/self/fd/'+str(fd),'-map','0:v:0','-an','-vf','select=eq(n\\,0)+eq(n\\,60)+eq(n\\,121),scale=572:572,tile=3x1','-frames:v','1','-f','image2pipe','-c:v','mjpeg','-q:v','2','-'],pass_fds=(fd,))

ref=Image.open(io.BytesIO(b)).convert("RGB")
im,d=sheet(1460,1155,"J’IA    /    08     Lecture du mouvement de tête","VID-20260921-WA0826    •    Repères visuels, sans pose calibrée    •    Comparaison au buste ±15°, sans correction du regard")
for i,(n,yaw) in enumerate([(1,0),(61,15),(122,-15)]):
 x=20+i*480
 im.paste(ref.crop((i*572+109,0,i*572+463,354)).resize((459,459),Image.Resampling.LANCZOS),(x,120))
 d.text((x,590),"Vidéo    /    image "+str(n),font=font(21,True),fill='#132b4a')
 im.paste(render(0,pose={head:[0,yaw,0]},res=618,crop=(709,435,879)).convert('RGB').resize((459,459),Image.Resampling.LANCZOS),(x,645))
 d.text((x,1114),"Volume R2    /    "+str(yaw)+"°",font=font(21,True),fill='#132b4a')
show(im,'vid',90)