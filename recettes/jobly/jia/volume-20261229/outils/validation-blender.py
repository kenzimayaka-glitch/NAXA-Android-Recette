from studio import *
import subprocess,os
fd=os.memfd_create("review.glb")
os.write(fd,raw);os.lseek(fd,0,0)
script="""
import bpy,os
bpy.ops.wm.read_factory_settings(use_empty=True)
s=bpy.ops.import_scene.gltf(filepath='/proc/self/fd/FDNUMBER',import_pack_images=True,merge_vertices=False)
print("IMPORTED",s)
print("BONES",[(o.name,len(o.data.bones)) for o in bpy.data.objects if o.type=='ARMATURE'])
print("OBJECTS",[(o.name,len(o.data.vertices),len(o.data.polygons),len(o.data.shape_keys.key_blocks) if o.data.shape_keys is not None else 0) for o in bpy.data.objects if o.type=='MESH'])
print("TEXTURES",[(o.name,list(o.size)) for o in bpy.data.images])
print("ACTIONS",[(a.name,list(a.frame_range)) for a in bpy.data.actions])
""".replace('FDNUMBER',str(fd))
r=subprocess.run(["blender","-b","--factory-startup","--disable-autoexec","--python-exit-code","4","--python-expr",script],pass_fds=(fd,),stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=60)
print(r.returncode,r.stdout.decode(errors="replace")[-1800:])