# SPDX-License-Identifier: GPL-3.0-only
# trial: sea depth by the gap between continents, on saved layers
import sys,os,time; import numpy as np
from multiprocessing import Pool
from scipy import ndimage as ndi
from scipy.sparse import coo_matrix
from scipy.sparse.csgraph import dijkstra
ROOT='feature_writeup/seed_preview/'; HERE=os.path.dirname(os.path.abspath(__file__)); C=80; HX,HZ=8000,20000
KN=dict(continent=2.,thin=700.,far=2100.,ring=430.)          # km2 from which land counts as a continent; gaps up to thin: no deep sea; from far on: deep sea from far/3 blocks off the shore
def path(no):
	for p in (ROOT+f'layers/seed_{no}.npz',HERE+f'/layers/seed_{no}.npz',ROOT+f'structures_src/layers/seed_{no}.npz'):
		if os.path.exists(p): return p
def fields(no):
	z=np.load(path(no)); s=z['sea']; H,W=s.shape; sea=s.reshape(H//4,4,W//4,4).mean((1,3))>.5; land=~sea; L,n=ndi.label(land,np.ones((3,3))); A=np.bincount(L.ravel())*(C/1000)**2; A[0]=0; big=[k for k in range(1,n+1) if A[k]>=KN['continent']]
	h,w=sea.shape; idx=np.arange(h*w).reshape(h,w); I=[];J=[];V=[]
	for dy,dx,l in ((0,1,1),(1,0,1),(1,1,1.414),(1,-1,1.414)):
		a=(slice(0,h-dy),slice(max(0,-dx),w-max(0,dx))); b=(slice(dy,h),slice(max(0,dx),w-max(0,-dx))); cont=np.isin(L,big); ok=~(cont[a]&cont[b]); I.append(idx[a][ok]); J.append(idx[b][ok]); V.append(np.full(ok.sum(),l*C))
	I,J,V=map(np.concatenate,(I,J,V)); G=coo_matrix((V,(I,J)),shape=(h*w,)*2).tocsr()
	# way over water from every continent; land cells only start a way
	D=np.stack([np.where(L==k,0,dijkstra(G,False,np.flatnonzero((L==k).ravel()),min_only=True).reshape(h,w)) for k in big]); D.sort(0); d1,d2=D[0],D[1] if len(D)>1 else np.full((h,w),1e9)
	zz,xx=np.mgrid[:h,:w]; bd=np.minimum(np.minimum(xx,w-1-xx),np.minimum(zz,h-1-zz))*C
	return dict(no=no,seed=int(z['seed'][0]),sea=sea,L=L,A=A,big=big,d1=d1,d2=d2,isl=ndi.distance_transform_edt(~(land&~np.isin(L,big)))*C if (land&~np.isin(L,big)).any() else np.full((h,w),1e9),bd=bd,names=[str(v) for v in z['names']],biome=z['biome'][2::4,2::4],y=z['height'][2::4,2::4],zone=z['zone'][2::4,2::4])
def new(f,k=KN):
	rng=np.random.default_rng(abs(f['seed'])%2**62); sh=f['sea'].shape; soft=lambda c:(lambda a:(a-a.mean())/a.std())(ndi.zoom(rng.normal(size=(sh[0]//c+3,sh[1]//c+3)),c,order=3)[:sh[0],:sh[1]]); w=1+.10*soft(31).clip(-2,2)+.05*soft(9).clip(-2,2)
	gap=f['d1']+f['d2']; start=np.minimum(gap/3,k['far']/3); d=np.minimum(f['d1'],np.maximum(f['isl']*1.0+k['far']/3-300,0)) ; x=d*w/np.maximum(start,1)      # small islands: shallow for about 300 blocks
	x*=np.interp(gap,(k['thin']*.85,k['thin']*1.15),(.6,1)); x=ndi.gaussian_filter(x,1.2)
	core=x>=1; L,n=ndi.label(core); A=np.bincount(L.ravel())*(C/1000)**2; x=np.where(core&(A[L]<.15),.97,x)
	ring=np.interp(f['bd']*w,(0,k['ring'],1500),(2.2,1,.1)); ring=np.where(f['bd']<=250,np.maximum(ring,1.05),np.minimum(ring,f['d1']/300)); inner=x; return np.where(f['sea'],np.maximum(x,ring),0),np.where(f['sea'],inner,0),gap
def stat(no):
	f=fields(no); x,inner,gap=new(f); s=f['sea']; N=np.array(f['names']); old=np.char.find(N,'deep_')>=0; od=old[f['biome']]&s; mid=s&(f['d2']-f['d1']<C*1.5)&(f['bd']>1000); core=s&(f['bd']>1500)
	g=gap[mid]; b=s&(f['bd']>1000); r=lambda a,m:float(a[m].mean()) if m.any() else 0
	isl=[(f['A'][k]) for k in range(1,len(f['A'])) if .02<=f['A'][k]<KN['continent']]
	return f,x,inner,gap,dict(no=no,conts=len(f['big']),gaps=np.percentile(g,(10,25,50,75,90)).round().astype(int).tolist(),old=r(od,s),new=r(x>=1,s),old_in=r(od,core),new_in=r(x>=1,core),thin=r(x>=1,b&(gap<700)),avg=r(x>=1,b&(gap>=800)&(gap<2100)),far=r(x>=1,b&(gap>=2100)),area=[round(float((b&m).sum()*.0064)) for m in (gap<700,(gap>=700)&(gap<2100),gap>=2100)],islands=len(isl))
if __name__=='__main__':
	t=time.time(); nos=[n for n in (34,35,36,40,41,42,43,44,46,47,48,49) if path(n)]
	with Pool(6) as Q: R=Q.map(stat,nos,chunksize=1)
	for *_,s in R: print({k:(round(v,2) if isinstance(v,float) else v) for k,v in s.items()})
	print('mean',{k:round(float(np.mean([r[-1][k] for r in R])),3) for k in ('old','new','old_in','new_in','thin','avg','far')},'%.0f s'%(time.time()-t))
	from PIL import Image,ImageDraw,ImageFont; fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); q=2; W,H=200*q,500*q; g=20; im=Image.new('RGB',(g+6*(W+g),110+H+60),(252,252,250)); dr=ImageDraw.Draw(im); dr.text((g,12),'Deep sea today and by the gap between continents',font=fo(32,True),fill=(24,24,28)); x0=g
	for f,x,inner,gap,s in R[:3]:
		old=np.char.find(np.array(f['names']),'deep_')>=0; warm=np.char.find(np.array(f['names']),'warm_ocean')>=0
		for name,deep in (('today',f['sea']&((old[f['biome']])|(f['y']<32))),('trial',x>=1)):
			a=np.where(f['sea'][...,None],np.where(deep[...,None],(36,66,118),(160,200,230)),(226,222,210)).astype(np.uint8); im.paste(Image.fromarray(a).resize((W,H),Image.NEAREST),(x0,100)); dr.rectangle((x0-1,99,x0+W,100+H),outline=(24,24,28)); dr.text((x0,62),f"Seed {f['no']} {name}: {100*deep.sum()/f['sea'].sum():.0f}% deep",font=fo(22,True),fill=(24,24,28)); x0+=W+g
	dr.text((g,H+115),'Dark blue: deep sea. 16,000 x 40,000 blocks, north at the top.',font=fo(20),fill=(80,80,86)); im.save(sys.argv[1])
