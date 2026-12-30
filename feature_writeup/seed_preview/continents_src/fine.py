# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ['WB']='72000'        # one seed in detail: 30,000 blocks at one point per 10 blocks, inside the wide map of 72,000
from routewide import *
FS=10; RF=15000; MA=400; WF=2*(RF+MA); NF_=WF//FS; TL=770          # step, half the drawn width, margin for the smoothing, points per side
def tile(q):                                   # ground and biomes of one tile; same steps as ground_maps, the shape change read from the 50-block grid
	s,i0,j0,a=q; tag=f'fi{s}_{i0}_{j0}'; w=TL*FS; cz=-WF/2+i0*FS+w/2; cx=-WF/2+j0*FS+w/2; x=lambda c: (c-w/2+np.arange(TL)*FS+FS/2+WB/2)/STEP-.5
	i=x(cz); j=x(cx); I,J=i.astype(int),j.astype(int); u,v=(i-I)[:,None],(j-J)[None]; d=(a[I][:,J]*(1-u)*(1-v)+a[I+1][:,J]*u*(1-v)+a[I][:,J+1]*(1-u)*v+a[I+1][:,J+1]*u*v).astype(np.float32)
	g=f'{D}{tag}'; run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 {cx:.0f} {cz:.0f} {w} {TL} raw"]); a=np.fromfile(g,'<f4').reshape(TL,TL)+d; os.remove(g)
	t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(a>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32); where=f'{cx:.0f} {cz:.0f} {w} {TL}'
	r=K.Ev(s,where,tag+'a').fetch(['minecraft:ridge'])('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22)
	ev=K.Ev(s,where,tag+'b',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge']); T,y=K.params(ev); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),TL)
	return i0,j0,np.broadcast_to(y,TL*TL).reshape(TL,TL).astype(np.float32),b.reshape(TL,TL).astype(np.uint8)
def work(s):
	f=f'{D}fine_{s}.npz'
	if not os.path.exists(f):
		a=shape_big(s,P)[0]; y=np.zeros((NF_,NF_),np.float32); b=np.zeros((NF_,NF_),np.uint8)
		with Pool(5) as Q_:
			for i,j,u,v in Q_.imap_unordered(tile,[(s,i,j,a) for i in range(0,NF_,TL) for j in range(0,NF_,TL)],chunksize=1): y[i:i+TL,j:j+TL]=u; b[i:i+TL,j:j+TL]=v
		np.savez(f,y=y,b=b)
	z=np.load(f); return z['y'],z['b']
if __name__=='__main__':
	from bigger import shape_big
	t=time.time(); s=int(open(D+'seeds_new4.txt').read().split()[int(sys.argv[1])-17]); y,b=work(s); print('%.0f s'%(time.time()-t)); yc,bc=ground_maps(s,P); k=FS; o=(WB-WF)//2//STEP; n=WF//STEP; q=STEP//FS
	m=y.reshape(n,q,n,q).mean((1,3)); e=abs(m-yc[o:o+n,o:o+n]); print('against the 50-block map: height difference median %.2f, 99 %% %.1f; same biome at the middle point %.3f'%(np.median(e),np.quantile(e,.99),(b[q//2::q,q//2::q]==bc[o:o+n,o:o+n]).mean()))
