from PIL import Image, ImageSequence
import io,sys,base64,hashlib,json
def pack(raw):
 im=Image.open(io.BytesIO(raw)).convert('RGBA')
 frames=[]
 for i in range(6):
  x=(i%3)*256;y=(i//3)*256
  frames.append(im.crop((x,y,x+256,y+256)))
 out=io.BytesIO()
 frames[0].save(out,format='WEBP',save_all=True,append_images=frames[1:],lossless=True,exact=True,
        loop=1,duration=[430,565,555,330,520,600],minimize_size=False,kmin=1,kmax=1,background=(0,0,0,0))
 data=out.getvalue()
 read=Image.open(io.BytesIO(data))
 assert read.n_frames==6
 for i,frame in enumerate(ImageSequence.Iterator(read)):
  for src,got in zip(frames[i].get_flattened_data(),frame.convert('RGBA').get_flattened_data()):
   assert src==got or src[3]==got[3]==0
 return data
if __name__=='__main__':
 data=pack(base64.b64decode(input()))
 print(hashlib.sha256(data).hexdigest())
 print(base64.b64encode(data).decode())
