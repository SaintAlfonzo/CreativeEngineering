# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # how often the biome differs some way to both sides of a range or river, and between two places as far apart anywhere: python3 areastat.py 35 ...
def go(no):
	w,R=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); y2,b,sea,x=sea_of(w); y=w['y']; r=np.random.default_rng(1); n=len(y); inn=lambda q: ((q>=0)&(q<n)).all(1); o=[f'seed {no}']; rg=B.ranges(w['e'],y,low_sea(y)); rv=[v for v in rivers_of(w,R,y2,b,sea)['curves'] if len(v)>30]; Rg=np.concatenate(rg)
	def share(L,off):
		same=al=0
		for v in L:
			v=B.even(v,100)
			if len(v)<3: continue
			g=np.gradient(v,axis=0); g/=np.hypot(*g.T)[:,None]+1e-9; m=np.stack([-g[:,1],g[:,0]],1)*off; a,c=((v+m)/STEP).astype(int),((v-m)/STEP).astype(int); k=inn(a)&inn(c); a,c=a[k],c[k]; k=~sea[a[:,0],a[:,1]]&~sea[c[:,0],c[:,1]]; a,c=a[k],c[k]; al+=len(a); same+=(b[a[:,0],a[:,1]]!=b[c[:,0],c[:,1]]).sum()
		return same/max(al,1)*100
	p=np.argwhere(~sea&(BD>0)); p=p[r.integers(len(p),size=6000)]*STEP+25.; far=np.array([np.hypot(*(Rg-q).T).min()>700 for q in p[:3000]]); t=r.uniform(0,np.pi,3000); L=[np.stack([q-160*np.array((np.sin(u),np.cos(u))),q,q+160*np.array((np.sin(u),np.cos(u)))]) for q,u,k in zip(p,t,far) if k]
	return ' '.join(o)+': biome differs this far to both sides of ranges / rivers / any line on open land: '+', '.join('%d blocks %.0f / %.0f / %.0f %%'%(d,share(rg,d),share(rv,d),share(L,d)) for d in (100,200,300))+f'; {len(np.unique(b[~sea&(BD>0)]))} land biomes'
if __name__=='__main__':
	with Pool(4) as Q_:
		for o in Q_.imap(go,map(int,sys.argv[1:])): print(o,flush=True)
