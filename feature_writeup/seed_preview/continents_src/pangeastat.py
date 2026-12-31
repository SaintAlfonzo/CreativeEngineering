# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # numbers of the new generation, and river density by biome group for it and for the baseline
def km_by(r,b,N,m):
	G=B.biome_classes(N)[b]; o=np.zeros(5); land=np.array([((G==g)&m).sum()*.0025 for g in range(5)])
	for v in r['curves']:
		if len(v)<2: continue
		i=np.clip((v/STEP).astype(int),0,len(b)-1); d=np.hypot(*np.diff(v,axis=0).T); q=m[i[:-1,0],i[:-1,1]]; o+=np.bincount(G[i[:-1,0],i[:-1,1]][q],d[q]/1e3,5)
	return land,o
if __name__=='__main__':
	no=int(sys.argv[1]); s=seed_of(no); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); y,b,sea,x=sea_of(w); N=K.table()[3]; r=rivers_of(w,R,y,b,sea); box=BD>0; c=BD>=1500; dn=np.array(['deep_' in v for v in N]); oc=np.array([v.endswith('ocean') for v in N])
	L=label(~sea); A=np.bincount(L.ravel())*.0025; A[0]=0; print('land in the border %.0f %% = %.0f km2, of the part 1,000 in from it %.0f %%; outside %.2f'%((~sea)[box].mean()*100,(~sea&box).sum()*.0025,(~sea)[BD>1000].mean()*100,(~sea&~box).sum()*.0025),'| landmasses',np.sort(A[A>=20]).round()[::-1],'islands',((A<20)&(A>.05)).sum())
	S=~sea&box; C=w['core']; Lc=label(C); print('deep pools',np.round(np.bincount(Lc.ravel())[1:][np.bincount(Lc.ravel())[1:]>0]*.0025,1)); print('closest land to the border %.0f'%BD[S].min()); I=slice(320,1120); JJ=slice(570,870); q=np.where(S[I,JJ],BD[I,JJ],1e9)
	for nm,v in (('west',(S[I,JJ].argmax(1)*50+25)[S[I,JJ].any(1)]),('east',(S[I,JJ][:,::-1].argmax(1)*50+25)[S[I,JJ].any(1)]),('north',(S[I,JJ].argmax(0)*50+25)[S[I,JJ].any(0)]),('south',(S[I,JJ][::-1].argmax(0)*50+25)[S[I,JJ].any(0)])): print(nm,'first land in from the border, 5/25/50/75/95 %:',np.quantile(v,(.05,.25,.5,.75,.95)).round())
	for nm,m in (('center (from 1,500 in)',c),('skirt (up to 1,500)',box&~c),('outer 250',box&(BD<250)),('all',box)): k=m&sea&oc[b]; print('deep share of ocean biomes',nm,'%.0f %%'%(dn[b][k].mean()*100))
	for k in range(5): m=S&(np.arange(1440)[:,None]//160==k+2); print('fifth',k+1,'from north, land by class frozen/cold/middle/warm/hot',np.round(np.bincount(np.digitize(w['tq'][m],(-.45,-.15,.2,.55)),minlength=5)/max(1,m.sum())*100))
	l,o=km_by(r,b,N,S); print('new      arid/dry/neither/wet/wetland: land km2',l.round(),'river km',o.round(),'per km2',(o/l).round(2),'total %.0f'%o.sum()); inn=lambda v: BD[int(v[0]),int(v[1])]>0; print('added side rivers, links',r['added'],'river ponds',sum(v[3]>0 and inn(v) for v in r['ponds']),'lakes',(np.bincount(label(r['lake']&box).ravel())[1:]>=8).sum())
	r_=wetter(water_of(R,y),y,b,sea,s); H=B.jungle(b,N)>.5
	for nm,q in (('before',r_),('now',r)):
		def kms(m): return sum((np.hypot(*np.diff(v,axis=0).T)*m[tuple(np.clip((v[:-1]/STEP).astype(int),0,1439).T)]).sum() for v in q['curves'] if len(v)>1)/1e3
		def pds(m): return sum(bool(v[3]>0 and m[int(np.clip(v[0]+.5,0,1439)),int(np.clip(v[1]+.5,0,1439))]) for v in q['ponds'])
		C_=S&(w['tq']<-.15); W_=S&(w['tq']>=-.15); print(nm,'river ponds per 100 km of river: frozen and cold %.0f (%d ponds, %.0f km), other land %.0f'%(pds(C_)/max(kms(C_),.1)*100,pds(C_),kms(C_),pds(W_)/max(kms(W_),.1)*100),'| jungle: %.0f km2, %.0f km, of it on ground above 110: %.1f km'%((S&H).sum()*.0025,kms(S&H),kms(S&H&(y>110))))
	if not os.path.exists(f'{D}route_wide_{s}.pkl'): sys.exit()
	z=np.load(f'{D}rt_{s}_w72000_0.68.npz'); y0,b0,sea0,_=newsea(z['y'],z['b'],s); r0=water_of(pickle.load(open(f'{D}route_wide_{s}.pkl','rb')),y0); m=np.zeros_like(sea0); m[520:920,520:920]=True
	for nm,m in (('baseline',m),('base wide',np.ones_like(m))): l,o=km_by(r0,b0,N,m&~sea0); print(nm,'arid/dry/neither/wet/wetland: land km2',l.round(),'river km',o.round(),'per km2',(o/l).round(2),'total %.0f'%o.sum())
