# SPDX-License-Identifier: GPL-3.0-only
# ocean structures on the clustered worlds: starts, distances, depth, coast. Uses the placement of tools/structure_map.py unchanged
import sys,os,json,time,pickle,csv; ROOT=os.getcwd(); sys.path.insert(0,'tools')
from collections import Counter,defaultdict
from multiprocessing import Pool
import numpy as np
import structure_map as SM
HERE=os.path.dirname(os.path.abspath(__file__)); FINE,CELL,HX,HZ=20,80,8000,20000
SM.RULES['left_out']=['nether_ruins','underground_dungeons']
OCEAN=('ocean_ruins','ocean_dungeons','boats','flotsam','underground_cabins','sky')
SIZES=json.load(open(HERE+'/ocean_sizes.json')); SIZES['minecraft:monument']=[[-29,0,-29,29,22,29,1]]; SIZES['minecraft:ocean_ruin_cold']=SIZES['minecraft:ocean_ruin_warm']=[[0,0,0,7,5,7,1]]*7+[[0,0,0,16,7,16,1]]*3      # code-built: small 70 %, large 30 %, without its cluster
OFF={'philipsruins:ocean_fortress':-5,'philipsruins:ocean_ruins':-3,'revamped_shipwrecks:shipwreck':3}
SEABED={i for i in SIZES if i.startswith(('hopo','philips','revamped','minecraft:ocean'))}
def path(no):
	for p in (f'feature_writeup/seed_preview/layers/seed_{no}.npz',HERE+f'/layers/seed_{no}.npz',f'feature_writeup/seed_preview/structures_src/layers/seed_{no}.npz'):
		if os.path.exists(p): return p
def load(no):
	z=np.load(path(no)); w=dict(no=no,seed=int(z['seed'][0]),names=[str(v) for v in z['names']],biome=z['biome'],y=z['height'].astype(np.float32),sea=z['sea'],zone=z['zone'])
	k=CELL//FINE; c=lambda a,f:f(a.reshape(a.shape[0]//k,k,a.shape[1]//k,k),axis=(1,3)); w['c_band']=w['zone'][k//2::k,k//2::k]; land=c(~w['sea'],np.mean)>.5; w['shore']=SM.far(land,100)*CELL; return w
def boxes(rows,rng):
	out=[]
	for r in rows:
		s=SIZES.get(r[2]); b=s[rng.integers(len(s))] if s else [0]*7; out.append([r[3]+b[0],r[4]+b[2],r[3]+b[3],r[4]+b[5],b[1],b[4]])
	return np.array(out,float).reshape(-1,6)
def nearest(P,Q=None):                       # distance to the nearest other point
	same=Q is None; Q=P if same else Q
	if len(Q)<(2 if same else 1) or not len(P): return np.full(len(P),np.nan)
	from scipy.spatial import cKDTree
	d,_=cKDTree(Q).query(P,k=2 if same else 1); return d[:,1] if same else d
def job(q):
	no,rolls,K=q; w=load(no); N=w['names']; sea0=w['seed']; B=w['biome']; oc=np.array([n.endswith('ocean') for n in N]); area=np.bincount(B[w['sea']],minlength=len(N))*(FINE/1000)**2
	res=dict(no=no,seed=sea0,area={N[i]:float(area[i]) for i in np.flatnonzero(area) if oc[i]},sea=float(w['sea'].sum()*4e-4),rolls=[]); rng=np.random.default_rng(no)
	fl=w['y'][w['sea']]; res['floor']={N[i]:np.percentile(w['y'][w['sea']&(B==i)],(5,50,95)).tolist() for i in np.flatnonzero(oc) if area[i]>.5}; sh=np.kron(w['shore'],np.ones((4,4),np.float32))[w['sea']]; res['shore']={t:float((sh>t).mean()) for t in (300,600,1000,1500,2500)}
	fb=B[w['sea']]; res['low']={N[i]:float((w['y'][w['sea']][fb==i]<35).sum()*4e-4) for i in np.flatnonzero(oc) if area[i]>0}; res['all_area']={N[i]:float(v) for i,v in enumerate(np.bincount(B.ravel(),minlength=len(N))*4e-4) if v>0}
	S=np.pad((~w['sea']).astype(np.int32).cumsum(0).cumsum(1),((1,0),(1,0)))
	for k in range(rolls):
		w['seed']=sea0+k*1000003; R=SM.place(w,K,False,only=OCEAN); R=[r for r in R if r[5].endswith('ocean') or r[0] in ('ocean_ruins','boats','ocean_dungeons','flotsam')]; R=[r for r in R if r[0]!='underground_cabins' or 'ocean_cabin' in r[1]]
		i=np.array([(r[4]+HZ)//FINE for r in R]); j=np.array([(r[3]+HX)//FINE for r in R]); y=w['y'][i,j]; d=w['shore'][i//4,j//4]; b=boxes(R,rng)
		x0,z0,x1,z1=((b[:,0]+HX)//FINE).clip(0,799).astype(int),((b[:,1]+HZ)//FINE).clip(0,1999).astype(int),((b[:,2]+HX)//FINE).clip(0,799).astype(int)+1,((b[:,3]+HZ)//FINE).clip(0,1999).astype(int)+1
		land=(S[z1,x1]-S[z0,x1]-S[z1,x0]+S[z0,x0])/((z1-z0)*(x1-x0)); res['rolls'].append([(r[0],r[1],r[2],r[3],r[4],r[5],float(y[n]),float(d[n]),float(land[n]),*b[n].tolist()) for n,r in enumerate(R)] if k==0 else Counter((r[0],r[1],r[2]) for r in R))
	return res
if __name__=='__main__':
	t=time.time(); nos=[int(a) for a in sys.argv[3:]]; rolls=int(sys.argv[2]); K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; print('pack %.0f s'%(time.time()-t))
	K['sets']={n:s for n,s in K['sets'].items() if n in OCEAN or n in ('settlements',)}
	with Pool(min(6,len(nos))) as Q: R=Q.map(job,[(n,rolls,K) for n in nos],chunksize=1)
	pickle.dump((R,K),open(sys.argv[1],'wb')); print('%.0f s'%(time.time()-t))
	for r in R: c=Counter(o[0] for o in r['rolls'][0]); print(r['no'],'sea %.0f km2'%r['sea'],dict(c),{k:round(v,2) for k,v in r['shore'].items()})
