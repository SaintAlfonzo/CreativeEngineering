# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ.update(WB='72000',BOUNDS='1',RF='22000')      # one clustered land mass inside a border of 15,000 x 40,000: ground, climate, sea, water, picture
from finepic import *; import bounds as B; from bigger import shape_big; from wetter import wetter
I0,I1,J0,J1=272,1168,528,912; VX=9500          # the part worked out, in cells of 50 blocks (rows north to south); half width drawn
P=B.LAND; SET['D'].update(z=B.SIZE,p=B.PART,gap=B.GAP,w=B.NECK,g=400); XZ=B.grid(WB//STEP,STEP); BD=B.edge(XZ,XZ)
def ground_at(q):                              # height, mountain number and climate of a square of n x n points, corner at cell i0,j0 (50 blocks)
	s,i0,j0,n,fs,a,tag=q; w=n*fs; cz=i0*STEP-WB/2+w/2; cx=j0*STEP-WB/2+w/2; x=lambda c: (c-w/2+np.arange(n)*fs+fs/2+WB/2)/STEP-.5; i,j=x(cz),x(cx); I,J=np.floor(i).astype(int),np.floor(j).astype(int); u,v=(i-I)[:,None],(j-J)[None]
	at=lambda a: (a[I][:,J]*(1-u)*(1-v)+a[I+1][:,J]*u*(1-v)+a[I][:,J+1]*(1-u)*v+a[I+1][:,J+1]*u*v).astype(np.float32); g=f'{D}pg{s}_{tag}_{i0}_{j0}'; where=f'{cx:.0f} {cz:.0f} {w} {n}'
	run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 {where} raw"]); r=np.fromfile(g,'<f4').reshape(n,n)+at(a); os.remove(g)
	t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,r)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(r>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32); tg=f'pg{s}_{tag}_{i0}_{j0}'
	r=K.Ev(s,where,tg+'a').fetch(['minecraft:ridge'])('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22); ev=K.Ev(s,where,tg+'b',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge'])
	T,y=K.params(ev); f=lambda v: np.broadcast_to(v,n*n).reshape(n,n).astype(np.float32); return i0,j0,f(y),f(ev('tectonic:overworld/erosion')),T.astype(np.float32),at
def coarse(q): return ground_at(q)[:5]
def finish(T,ts,n): T[:,0]=B.warmth(ts.ravel()+B.OWN/B.SPAN*T[:,0]); return K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),n).reshape(n,n).astype(np.uint8)
def cbiome(q): i,j,T,ts=q; return i,j,finish(T,ts,128)
def fbiome(q): i,j,y,e,T,at=ground_at(q[:-1]); return i,j,y,finish(T,at(q[-1]),len(y))
def low_sea(y): L=label(y<62); return (y<62)&(np.bincount(L.ravel())[L]>=400)
def distances(sea,cap=80): I=label(~sea); big=~sea&(np.bincount(I.ravel())[I]>=20); return np.minimum(edt(big,cap),1.4*edt(~sea,cap))
def make(s,Q_):
	t=time.time(); say=lambda v: print('%-10s %.0f s'%(v,time.time()-t),flush=True); n=WB//STEP; a=shape_big(s,P)[0]; say('land'); y=np.full((n,n),40,np.float32); e=np.zeros((n,n),np.float32); oc=K.table()[3].index('minecraft:ocean'); b=np.full((n,n),oc,np.uint8); cells=[(i,j) for i in range(I0,I1,128) for j in range(J0,J1,128)]; T={}
	for i,j,y_,e_,T_ in Q_.imap_unordered(coarse,[(s,i,j,128,STEP,a,'c') for i,j in cells]): y[i:i+128,j:j+128]=y_; e[i:i+128,j:j+128]=e_; T[i,j]=T_
	y=np.where(BD<500,np.minimum(y,40),y); say('ground'); sea=low_sea(y); ts,ch,_=B.climate(s,y,e,sea,I0,I1,J0,J1); say('climate')
	for i,j,b_ in Q_.imap_unordered(cbiome,[(i,j,T[i,j],ts[i:i+128,j:j+128]) for i,j in cells]): b[i:i+128,j:j+128]=b_
	tq=B.warmth(ts)
	for (i,j),v in T.items(): tq[i:i+128,j:j+128]=B.warmth(v[:,0].reshape(128,128)*B.OWN/B.SPAN+ts[i:i+128,j:j+128])
	yf=np.full((NF_,NF_),40,np.float32); bf=np.full((NF_,NF_),oc,np.uint8); q=STEP//FS
	for i,j,y_,b_ in Q_.imap_unordered(fbiome,[(s,i,j,640,FS,a,'f',ts) for i,j in cells]): u,v=(i-I0)*q,(j-(J0-256))*q; yf[u:u+640,v:v+640]=y_; bf[u:u+640,v:v+640]=b_
	yf[np.repeat(np.repeat(BD[I0:I1,I0:I1]<500,q,0),q,1)&(yf>40)]=40; say('detail'); return dict(s=s,y=y,b=b,e=e,ts=ts,tq=tq,chain=ch,yf=yf,bf=bf)
def sea_of(w):                                 # floor and ocean biomes: gradual in the center, all deep along the border
	s,y,b=w['s'],w['y'],w['b'].copy(); N=K.table()[3]; sea=low_sea(y); x,core=B.seafloor(distances(sea),BD,s,lambda m: np.where(m.any(),edt(m),4000.),lambda m,r_: morph(morph(m.astype(np.float32),r_,np.minimum),r_,np.maximum)>.5,label); w['core']=core; y2=np.where(sea,np.minimum(np.interp(x,*FL),61),y).astype(np.float32); wt=np.clip(x*2,0,1); y2=np.where(sea,y2*wt+np.clip(y,50,61)*(1-wt),y).astype(np.float32); ix=N.index
	cls=np.digitize(w['tq'],(-.45,-.15,.2,.55)); sh=np.array([ix('minecraft:'+q) for q in ('frozen_ocean','cold_ocean','ocean','lukewarm_ocean','warm_ocean')]); dp=np.array([ix('minecraft:deep_'+q) for q in ('frozen_ocean','cold_ocean','ocean','lukewarm_ocean','lukewarm_ocean')])
	keep=np.array(['mushroom' in q or 'mirage' in q for q in N])[b]; far_=x>=1; o=sea&~keep; side=B.HX-np.abs(XZ)[None]; south=B.HZ-XZ[:,None]+B.soft(B.rng(s,15),len(y),len(y)*STEP//900)*160; warm_in=(cls==4)&((side>=1200)|(south<side)); b[o]=np.where(far_&~warm_in,dp[cls],sh[cls])[o]; return y2,b,sea,x      # warm sea has no deep kind: it stays warm ocean up to the south border and turns into deep lukewarm along the west and east border
def loaded(w):
	y2,b2,sea,x=sea_of(w); s,y,yf,bf=w['s'],w['y'],w['yf'],w['bf']; o=(E0-MA)//STEP; n=WF//STEP; q=STEP//FS; near=reach(sea,2*STEP)[o:o+n,o:o+n]; sf=(yf<62)&np.kron(near,np.ones((q,q),bool)); xf=up(x[o:o+n,o:o+n],NF_); k=np.clip(xf*2,0,1); yf=np.where(sf,np.minimum(np.interp(xf,*FL)*k+np.clip(yf,50,61)*(1-k),61),yf).astype(np.float32); return s,y2,b2,sea,x,yf,bf,sf
def lands(y,b,sea,s):                          # one job per landmass from 9 km², as parts() in routewide.py
	L=label(~sea); A=np.bincount(L.ravel())*.0025; A[0]=0; n=len(y); oc=K.table()[3].index('minecraft:ocean'); J=[]
	for k in np.flatnonzero(A>=9):
		m=L==k; I=np.flatnonzero(m.any(1)); Q=np.flatnonzero(m.any(0)); w=min(n,max(I[-1]-I[0],Q[-1]-Q[0])+81); i=int(np.clip((I[0]+I[-1]-w)//2,0,n-w)); j=int(np.clip((Q[0]+Q[-1]-w)//2,0,n-w)); c=(slice(i,i+w),slice(j,j+w)); o=~m[c]&~sea[c]; J.append((s,int(k),i,j,np.where(o,45,y[c]).astype(np.float32),np.where(o,oc,b[c]).astype(np.uint8)))
	m=A[L]>=9; c=slice(I0,I1); J.append((s,0,I0,I0,np.where(m,45,y).astype(np.float32)[c,c],np.where(m,oc,b).astype(np.uint8)[c,c])); return J
def rivers(q):                                 # one landmass; stronger river rules for arid land while it has too few rivers
	b=q[5]; ar=(B.biome_classes(K.table()[3])[b]==0)&(q[4]>=62); A=ar.sum()*.0025; best=None; old=dict(B.RIV)
	for t in B.DRY['tries']:
		B.RIV.update({k:(v,)+old[k][1:] for k,v in zip(('cost','many','end'),t)}); R=one(q); g=0.
		for c in R[4]:
			if len(c)>1: i=np.clip((c[:-1]/STEP).astype(int)-(q[2],q[3]),0,len(b)-1); g+=(np.hypot(*np.diff(c,axis=0).T)*ar[i[:,0],i[:,1]]).sum()/1e3
		if best is None or g>best[0]: best=(g,R)
		if A<3 or g>=B.DRY['least']*A: break
	B.RIV.update(old); return best[1]
def water_of(R,y):
	n=len(y); lake=np.zeros((n,n),bool); cv=[]; kd=[]; pd=[]
	for _,i,j,l,c,k,p in R: lake[i:i+l.shape[0],j:j+l.shape[1]]|=l; cv+=c; kd+=k; pd+=p
	return dict(y=y,lake=lake,curves=cv,rivers=[((),k) for k in kd],ponds=pd)
def rivers_of(w,R,y,b,sea): return wetter(B.cold_ponds(water_of(R,y),w['tq'],w['s']),y,b,sea,w['s'],w['tq'])      # all water of a world
if __name__=='__main__':
	import pickle; no=int(sys.argv[1]); s=seed_of(no); t=time.time(); f=f'{D}pangea_{s}.pkl'
	with Pool(6) as Q_:
		w=pickle.load(open(f,'rb'))[0] if 'again' in sys.argv else make(s,Q_); y2,b2,sea,x=sea_of(w); J=lands(y2,b2,sea,s); J.sort(key=lambda j:-(j[4]>=62).sum()); R=Q_.map(rivers,J,chunksize=1); print('rivers %.0f s'%(time.time()-t))
	pickle.dump((w,R),open(f,'wb'),4)
