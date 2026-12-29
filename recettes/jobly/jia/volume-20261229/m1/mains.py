from demo import *
from scipy.spatial import cKDTree
name,mat,v,t,tex,j,w,m=next(record for record in decoded if record[0]=='C01_photo')
def group(pattern):return np.isin(j[:,0],[i for i,n in enumerate(bones) if pattern(n)])
def hand(side):return group(lambda n:n.startswith(('JIA_WRIST_','JIA_INDEX_','JIA_MIDDLE_','JIA_RING_','JIA_PINKY_','JIA_THUMB_')) and n.split('_')[2]==side)
L=hand('L');R=hand('R')
assert not np.any(L & R)
assert L.sum()>500 and R.sum()>500
centers=[];dist=[];elev=[];extents=[]
for tick in range(0,2401,20):
 ps,expr=sample(tick)
 p=skin(v,j,w,m,expr,ps)
 assert np.isfinite(p).all()
 centers.append([p[z].mean(0) for z in (R,L)])
 dist.append(cKDTree(p[L]).query(p[R])[0].min())
 elev.append([p[z,1].min() for z in (R,L)])
 extents.append([*p.min(0),*p.max(0)])
centers=np.array(centers)
assert np.max(abs(centers[-1]-centers[0]))<1e-5
assert np.min(elev[0])>950
result=dict(sha256=hashlib.sha256(raw).hexdigest(),samples=len(centers),timestepMs=20,handVertexGroupsRL=[int(R.sum()),int(L.sum())],minInterHandVertexDistanceMM=round(float(min(dist)/2.2),3),peakHandCentersMm=np.round(np.linalg.norm(centers-centers[0],axis=-1).max(0)/2.2,3).tolist(),returnErrorMm=float(np.max(abs(centers[-1]-centers[0]))/2.2),topOfHandAtRestDraftUnits=np.round(elev[0],1).tolist(),topOfHandAtPeakDraftUnits=np.round(elev[50],1).tolist(),maxStepMm=np.round(np.linalg.norm(np.diff(centers,axis=0),axis=-1).max(0)/2.2,3).tolist())
print(json.dumps(result,indent=2))