#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""More small islands in approved world layers (STP-225): off the coasts in shallow sea, between two lands without deep
water between them, and as outer islands around the rare islands. Everything else in the layers stays as it is.

  python3 small_islands.py <layers folder> <output folder> <seed> [<seed> ...]

Runs after special_islands.py and only once per layer file: the array `islets` (x, z, km2, kind) marks a finished file.
Every number except OFF is an agent default.
"""
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
from pathlib import Path
import numpy as np, ocean_depth as D
ndi=D.ndi; F,HX,HZ=20,8000,20000
OFF=50                                                     # blocks of water to any land, at least (owner)
BORDER,RIVER,SPAWN=600,160,400                             # blocks from the world border, from rivers, from spawn
SMALL,TINY=(.03,.16),(.004,.03)                            # km2
COAST=dict(per=.55,far=420,small=.45,gap=330)              # islands per km2 of shallow sea within so many blocks of a coast; share of small ones, the rest are tiny; blocks between two middles
BETWEEN=dict(n=24,gap=(260,1300),uneven=.3,small=.6,apart=380)      # at most so many; width of the water between the two lands; how far off the middle; blocks between two middles
RARE=dict(n=(3,6),far=420,small=.3,apart=130)              # per rare island
RARES=('volcanic_peaks','volcanic_crater','mirage_isles','scarlet_mountains','emerald_peaks','mushroom_fields','warped_mesa')
OWN=('mirage_isles','mushroom_fields','warped_mesa')       # their outer islands have the same biome; the others get a beach and the climate's own land
KINDS=('coast','between','rare')
def run(src,dst,no):
	a=dict(np.load(src/f'seed_{no}.npz'))
	if 'islets' in a: print(f'seed {no}: has its small islands already'); return
	names=[str(n).split(':')[1] for n in a['names']]; nm=np.array(names); sea,bio,h,zone=a['sea'],a['biome'],a['height'],a['zone']; H,W=sea.shape; r=np.random.default_rng([int(no),121]); zz,xx=np.mgrid[:H,:W]
	D.path=lambda _:str(src/f'seed_{no}.npz'); f=D.fields(no); x=np.where(sea,ndi.zoom(D.new(f)[0],4,order=1,grid_mode=True,mode='nearest'),0); shallow=sea&(x<1)
	rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F; wet=np.ones(sea.shape,bool); v=a['rivers']; wet[((v[:,0]+HZ)//F).astype(int).clip(0,H-1),((v[:,1]+HX)//F).astype(int).clip(0,W-1)]=False
	free=shallow&(a['sky']==0)&(rim>=BORDER)&(ndi.distance_transform_edt(wet)*F>=RIVER)&(np.hypot(zz*F+10-HZ,xx*F+10-HX)>=SPAWN); L,n=ndi.label(~sea,np.ones((3,3))); A=np.bincount(L.ravel())*4e-4; A[0]=0
	plain=~sea&~a['lake']&~np.isin(nm[bio],RARES+('deep_dark',))&np.array([not any(w in k for w in ('ocean','river','beach','shore','peaks','cliffs','caldera','skylands','oasis','mountain','spires','slopes','cave','chasm','canyon')) for k in names])[bio]
	near_plain=[ndi.distance_transform_edt(~(plain&(zone==k)) if (plain&(zone==k)).any() else ~plain,return_distances=False,return_indices=True) for k in range(5)]
	land=~sea; taken=[]; out=[]; mark=np.zeros(sea.shape,bool)
	def shape(km2):                                        # one ragged piece without holes, as cell offsets
		n=int((km2/np.pi)**.5*1000/F*2.2)+3; q=np.mgrid[-n:n+1,-n:n+1].astype(float); t=r.uniform(0,np.pi); s=r.uniform(1,1.55)**.5; u,v=q[0]*np.cos(t)+q[1]*np.sin(t),q[1]*np.cos(t)-q[0]*np.sin(t); g=ndi.gaussian_filter(r.normal(size=u.shape),max(1.2,n/5)); d=np.hypot(u*s,v/s)/n+.13*g/g.std()+.0*n
		I=d<=np.sort(d.ravel())[max(int(km2*1e6/F/F),5)]; P,_=ndi.label(I); I=ndi.binary_fill_holes(P==np.bincount(P.ravel())[1:].argmax()+1); return np.argwhere(I)-n
	def put(c,km2,kind,own=None):
		nonlocal land
		for _ in range(4):
			o=shape(km2)+c
			if o.min()<0 or (o[:,0]>=H).any() or (o[:,1]>=W).any(): continue
			i=o[:,0],o[:,1]; b=(slice(max(o[:,0].min()-4,0),o[:,0].max()+5),slice(max(o[:,1].min()-4,0),o[:,1].max()+5)); m=np.zeros(land[b].shape,bool); m[i[0]-b[0].start,i[1]-b[1].start]=True
			if not free[i].all() or (ndi.distance_transform_edt(~m)[land[b]]*F<OFF+F).any(): continue      # cell edges: one cell more
			k=int(np.bincount(zone[i]).argmax()); mid=np.round(o.mean(0)).astype(int); q=near_plain[k][:,mid[0],mid[1]]; inner=ndi.distance_transform_edt(np.pad(m,1))[1:-1,1:-1][i[0]-b[0].start,i[1]-b[1].start]; shore=names.index(('snowy_beach','gravel_beach','beach','beach','beach')[k]); tiny=len(o)*4e-4<SMALL[0]
			bio[i]=names.index(own) if own else np.where(tiny|(inner<=1.5),shore,bio[q[0],q[1]]); top=1.5 if tiny else r.uniform(4,11); h[i]=np.rint(63+top*np.clip((inner-1)/max(inner.max()-1,1),0,1)**1.3).astype(h.dtype); land[i]=True; mark[i]=True; taken.append(c); out.append((mid[1]*F+10-HX,mid[0]*F+10-HZ,len(o)*4e-4,KINDS.index(kind))); return True
		return False
	size=lambda p:float(np.exp(r.uniform(*np.log(SMALL if r.random()<p else TINY))))
	lone=lambda c,l:all(np.hypot(c[0]-t[0],c[1]-t[1])*F>=l for t in taken)
	def fill(cells,want,share,kind,gap,own=None):
		k=0
		for c in cells[r.permutation(len(cells))[:6000]]:
			if k>=want: break
			if lone(c,gap): k+=put(c,size(share),kind,own)
		return k
	# around the rare islands first
	for i in range(1,n+1):
		if not .1<=A[i]<4: continue
		m=L==i; c=np.bincount(bio[m],minlength=len(names)); rare=sum(c[names.index(k)] for k in RARES if k in names)
		if rare*4e-4<.1 or rare<.3*m.sum(): continue
		k=names[c.argmax()]; d=ndi.distance_transform_edt(~m)*F; want=int(r.integers(RARE['n'][0],RARE['n'][1]+1)); y,z_=np.argwhere(m).mean(0); got=fill(np.argwhere(free&(d>=OFF+40)&(d<=RARE['far'])),want,RARE['small'],'rare',RARE['apart'],k if k in OWN else None); print(f'seed {no}: {k} at {int(z_*F-HX)}, {int(y*F-HZ)}: {got} of {want} outer islands')
	# between two lands: the nearest two lands, water of a fitting width, no deep sea on the way from one to the other
	big=[i for i in range(1,n+1) if A[i]>=.3]; best=np.full((2,)+sea.shape,1e9,np.float32); idx=np.zeros((2,2)+sea.shape,np.int16)
	for i in big:
		e,q=ndi.distance_transform_edt(L!=i,return_indices=True); e=(e*F).astype(np.float32); m=e<best[0]; m2=~m&(e<best[1]); best[1]=np.where(m,best[0],np.where(m2,e,best[1])); idx[1]=np.where(m,idx[0],np.where(m2,q,idx[1])); best[0]=np.where(m,e,best[0]); idx[0]=np.where(m,q,idx[0])
	gap=best[0]+best[1]; c=np.argwhere(free&(gap>=BETWEEN['gap'][0])&(gap<=BETWEEN['gap'][1])&(best[1]-best[0]<=BETWEEN['uneven']*gap)); ok=np.ones(len(c),bool)
	for e in (0,1):
		t=idx[e][:,c[:,0],c[:,1]].T
		for s in np.linspace(0,1,24): p=np.rint(c+(t-c)*s).astype(int); ok&=x[p[:,0],p[:,1]]<1
	p,q=(idx[e][:,c[:,0],c[:,1]].T-c for e in (0,1)); ok&=(p*q).sum(1)<-.3*np.hypot(*p.T)*np.hypot(*q.T)      # the two lands lie on opposite sides
	got=fill(c[ok],BETWEEN['n'],BETWEEN['small'],'between',BETWEEN['apart'])
	d=ndi.distance_transform_edt(~(np.isin(L,[i for i in range(1,n+1) if A[i]>=1])))*F; band=free&(d>=OFF+40)&(d<=COAST['far']); want=round(float(band.sum())*4e-4*COAST['per']); cc=fill(np.argwhere(band),want,COAST['small'],'coast',COAST['gap'])
	sea[mark]=False; a['lake'][mark]=False; e=ndi.distance_transform_edt(~mark); s=np.clip(1-e/8,0,1); s=s*s*(3-2*s); floor=np.rint(h+(60-h)*s).astype(h.dtype); rise=sea&(floor>h); h[rise]=floor[rise]
	for i in np.unique(bio[rise]):
		t=names[i].replace('deep_','')
		if t!=names[i] and t in names: bio[rise&(bio==i)&(h>=40)]=names.index(t)
	a['islets']=np.array(out,np.float32); np.savez_compressed(dst/f'seed_{no}.npz',**a); z=a['islets']; L,n=ndi.label(~sea,np.ones((3,3))); B=np.bincount(L.ravel())[1:]*4e-4
	print(f"seed {no}: {len(z)} islands added: {cc} of {want} off coasts (band {band.sum()*4e-4:.0f} km2), {got} between two lands, {(z[:,3]==2).sum()} around rare ones; {(z[:,2]<SMALL[0]).sum()} tiny; {z[:,2].sum():.1f} km2; islands under .3 km2: {((A[1:]<.3)&(A[1:]>=.004)).sum()} -> {((B<.3)&(B>=.004)).sum()}; water to other land at least {min(ndi.distance_transform_edt(L!=i)[(L!=i)&~sea].min() for i in np.unique(L[mark]))*F-F:.0f}")
if __name__=='__main__':
	for s in sys.argv[3:]: run(Path(sys.argv[1]),Path(sys.argv[2]),s)
