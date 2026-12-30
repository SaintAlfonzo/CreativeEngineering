# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ['WB']='72000'        # one seed in detail: 30,000 blocks at one point per 10 blocks, inside the wide map of 72,000
from routewide import *
FS=10; RF=int(os.environ.get('RF',15000)); MA=400; WF=2*(RF+MA); NF_=WF//FS; TL=770          # step, half the drawn width, margin for the smoothing, points per side
def seed_of(no): return int(open(D+'seeds_named.txt').read().split()[no-17])
def tile(q):                                   # ground and biomes of one tile; same steps as ground_maps, the shape change read from the 50-block grid
	s,i0,j0,a,FS,TL,WF=q; tag=f'fi{s}_{FS}_{i0}_{j0}'; w=TL*FS; cz=-WF/2+i0*FS+w/2; cx=-WF/2+j0*FS+w/2; a=np.pad(a,((0,1),(0,1)),'edge'); x=lambda c: (c-w/2+np.arange(TL)*FS+FS/2+WB/2)/STEP-.5
	i=x(cz); j=x(cx); I,J=i.astype(int),j.astype(int); u,v=(i-I)[:,None],(j-J)[None]; d=(a[I][:,J]*(1-u)*(1-v)+a[I+1][:,J]*u*(1-v)+a[I][:,J+1]*(1-u)*v+a[I+1][:,J+1]*u*v).astype(np.float32)
	g=f'{D}{tag}'; run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 {cx:.0f} {cz:.0f} {w} {TL} raw"]); a=np.fromfile(g,'<f4').reshape(TL,TL)+d; os.remove(g)
	t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(a>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32); where=f'{cx:.0f} {cz:.0f} {w} {TL}'
	r=K.Ev(s,where,tag+'a').fetch(['minecraft:ridge'])('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22)
	ev=K.Ev(s,where,tag+'b',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge']); T,y=K.params(ev); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),TL)
	q=lambda v: np.broadcast_to(v,TL*TL).reshape(TL,TL).astype(np.float32); return i0,j0,q(y),b.reshape(TL,TL).astype(np.uint8),q(ev('tectonic:overworld/erosion'))
def work(s):
	f=f'{D}fine_{s}.npz'; g=f'{D}rt_{s}_w{WB}_{P}.npz'; todo=[v for v in ((g,STEP,360,WB),(f,FS,TL,WF)) if not os.path.exists(v[0])]      # the wide ground of ground_maps, and the detail
	if todo:
		a=shape_big(s,P)[0]; M={v[0]:[np.zeros((v[3]//v[1],)*2,t) for t in (np.float32,np.uint8,np.float32)] for v in todo}
		with Pool(6) as Q_:
			for i,j,*r in Q_.imap_unordered(tile,[(s,i,j,a,k,t,w) for _,k,t,w in todo for i in range(0,w//k,t) for j in range(0,w//k,t)],chunksize=1):
				m=M[f if len(r[0])==TL else g]; t=len(r[0])
				for u,v in zip(m,r): u[i:i+t,j:j+t]=v
		for k,(y,b,e) in M.items(): np.savez(k,y=y,b=b,e=e)
	z=np.load(f); return z['y'],z['b']
if __name__=='__main__':
	from bigger import shape_big
	t=time.time(); s=seed_of(int(sys.argv[1])); y,b=work(s); print('ground %.0f s'%(time.time()-t)); yc,bc=ground_maps(s,P); k=FS; o=(WB-WF)//2//STEP; n=WF//STEP; q=STEP//FS
	m=y.reshape(n,q,n,q).mean((1,3)); e=abs(m-yc[o:o+n,o:o+n]); print('against the 50-block map: height difference median %.2f, 99 %% %.1f; same biome at the middle point %.3f'%(np.median(e),np.quantile(e,.99),(b[q//2::q,q//2::q]==bc[o:o+n,o:o+n]).mean()))
	r=f'{D}route_wide_{s}.pkl'
	if not os.path.exists(r):                   # rivers, lakes and ponds of this seed alone, landmass by landmass as in routewide.py
		import pickle; J=parts(s); J.sort(key=lambda j:-(j[4]>=62).sum())
		with Pool(6) as Q_: R=Q_.map(one,J,chunksize=1)
		pickle.dump(R,open(r,'wb')); print('rivers %.0f s'%(time.time()-t))
