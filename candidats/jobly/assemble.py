"""Assemble the private working tree locally from the pinned Jobly gitlink, never from main."""
from pathlib import Path
import subprocess as sp,sys,hashlib,json,os
root=Path(__file__).resolve().parent
upstream=root/'base'
pin='2fe020b17c219b71614be083064020414c8f6d7b'
if len(sys.argv)!=2: sys.exit("Specify a new output directory")
dst=Path(sys.argv[1]).resolve()
if dst.exists() or dst.is_relative_to(root): sys.exit('Use an absent destination outside the candidate')
def git(*args):return sp.check_output(['git','-C',str(upstream),*args]).decode().strip()
if git('rev-parse','HEAD')!=pin or git('rev-parse','HEAD^{tree}')!='7c0754aab4860676e63b02641a6923e42da705c6':sys.exit('Base mismatch')
entries=json.loads((root/'manifest.json').read_text())
for name,h in entries.items():
    source=root/name
    if not source.resolve().is_relative_to(root) or hashlib.sha256(source.read_bytes()).hexdigest()!=h:sys.exit('Source mismatch')
git('worktree','add','--detach',str(dst),pin)
for name in entries:
    output=dst/name
    if not output.resolve().is_relative_to(dst) or output.is_symlink():sys.exit('Unsafe path')
    output.parent.mkdir(parents=True,exist_ok=True)
    output.write_bytes((root/name).read_bytes())
print('JOBLY',pin,len(entries))
