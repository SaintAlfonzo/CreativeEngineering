# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ.update(WB='72000',BOUNDS='1',RF='22000')      # one clustered land mass inside a border of 15,000 x 40,000: ground, climate, sea, water, picture
from finepic import *; import bounds as B; from bigger import shape_big; from wetter import wetter,spread; from areas import Areas,GS,climate_biomes,Y
I0,I1,J0,J1=272,1168,528,912; VX=9500          # the part worked out, in cells of 50 blocks (rows north to south); half width drawn
P=B.LAND; SET['D'].update(z=B.SIZE,p=B.PART,gap=B.GAP,w=B.NECK,g=400); XZ=B.grid(WB//STEP,STEP); BD=B.edge(XZ,XZ)
def ground_at(q):                              # height, mountain number and climate of a square of n x n points, corner at cell i0,j0 (50 blocks)
	s,i0,j0,n,fs,a,tag=q; w=n*fs; cz=i0*STEP-WB/2+w/2; cx=j0*STEP-WB/2+w/2; x=lambda c: (c-w/2+np.arange(n)*fs+fs/2+WB/2)/STEP-.5; i,j=x(cz),x(cx); I,J=np.floor(i).astype(int),np.floor(j).astype(int); u,v=(i-I)[:,None],(j-J)[None]
	at=lambda a: (a[I][:,J]*(1-u)*(1-v)+a[I+1][:,J]*u*(1-v)+a[I][:,J+1]*(1-u)*v+a[I+1][:,J+1]*u*v).astype(np.float32); g=f'{D}pg{s}_{tag}_{i0}_{j0}'; where=f'{cx:.0f} {cz:.0f} {w} {n}'
	run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 {where} raw"]); r=np.fromfile(g,'<f4').reshape(n,n)+at(a); os.remove(g)
	t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,r)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(r>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32); tg=f'pg{s}_{tag}_{i0}_{j0}'
	r=K.Ev(s,where,tg+'a').fetch(['minecraft:ridge'])('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22); ev=K.Ev(s,where,tg+'b',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge'])
	T,y=K.params(ev); f=lambda v: np.broadcast_to(v,n*n).reshape(n,n).astype(np.float32); return i0,j0,f(y),f(ev('tectonic:overworld/erosion')),T.astype(np.float32),at
def coarse(q): return ground_at(q)[:4]
def fground(q): i,j,y,e,T,at=ground_at(q); np.save(f'{D}gT_{q[0]}_{i}_{j}.npy',T.astype(np.float16)); return i,j,y
def early(q): s,i,j=q; return i,j,np.load(f'{D}gT_{s}_{i}_{j}.npy',mmap_mode='r').reshape(640,640,6)[::2,::2].copy()      # climate on cells of 20 blocks
def fbiome(q):                                 # biomes of one tile from today's climate, its areas and its bands
	s,i,j,ts,o,zone,A=q; T=np.load(f'{D}gT_{s}_{i}_{j}.npy').astype(np.float32); x=(np.arange(640)+.5)*FS/STEP-.5; I=np.clip(np.floor(x).astype(int),-1,128)+1; u=(x-np.floor(x)); at=lambda a: (a[I][:,I]*(1-u)[:,None]+a[I+1][:,I]*u[:,None])*(1-u)[None]+(a[I][:,I+1]*(1-u)[:,None]+a[I+1][:,I+1]*u[:,None])*u[None]
	T[:,0]=B.warmth(at(ts).ravel()); o=np.repeat(np.repeat(o,2,0),2,1).ravel(); T=np.trunc(A.climate(T,o,zone.ravel())*1e4).astype(np.float32)
	if not Y.DESERT['on']: return i,j,K.biomes_fast(T,K.table(),640).reshape(640,640).astype(np.uint8)
	def some(t_,m):
		if m.mean()>.15: return K.biomes_fast(T,t_,640)
		r=np.zeros(len(T),int); r[m]=climate_biomes(T[m],t_); return r
	return i,j,Y.biomes_of(A.kinds(o,zone.ravel()),some).reshape(640,640).astype(np.uint8)
def low_sea(y): L=label(y<62); return (y<62)&(np.bincount(L.ravel())[L]>=400)
def distances(sea,cap=80): I=label(~sea); big=~sea&(np.bincount(I.ravel())[I]>=20); return np.minimum(edt(big,cap),1.4*edt(~sea,cap))
def ground(s,Q_,say):                         # land and height; kept, because later steps do not change it
	f=f'{D}ground_{s}.npz'; n=WB//STEP; cells=[(i,j) for i in range(I0,I1,128) for j in range(J0,J1,128)]; q=STEP//FS
	if os.path.exists(f) and all(os.path.exists(f'{D}gT_{s}_{i}_{j}.npy') for i,j in cells): z=np.load(f); return z['y'],z['e'],z['yf'],cells
	a=shape_big(s,P)[0]; say('land'); y=np.full((n,n),40,np.float32); e=np.zeros((n,n),np.float32); yf=np.full((NF_,NF_),40,np.float32)
	for i,j,y_,e_ in Q_.imap_unordered(coarse,[(s,i,j,128,STEP,a,'c') for i,j in cells]): y[i:i+128,j:j+128]=y_; e[i:i+128,j:j+128]=e_
	for i,j,y_ in Q_.imap_unordered(fground,[(s,i,j,640,FS,a,'f') for i,j in cells]): u,v=(i-I0)*q,(j-(J0-256))*q; yf[u:u+640,v:v+640]=y_
	y=np.where(BD<500,np.minimum(y,40),y); yf[np.repeat(np.repeat(BD[I0:I1,I0:I1]<500,q,0),q,1)&(yf>40)]=40; np.savez(f,y=y,e=e,yf=yf); return y,e,yf,cells
def no_slivers(y,yf):                          # scraps of land that the border limit leaves along its edge turn into sea
	L=label(y>=62); A=np.bincount(L.ravel()); big=(y>=62)&(A[L]>=120); far=(BD<900)&~reach(big,150); q=STEP//FS
	def opened_(m,k):                          # without strips narrower than 2k+1 cells
		for f in (np.minimum,np.maximum):
			for ax in (0,1): m=f.reduce([np.roll(m,z,ax) for z in range(-k,k+1)])
		return m
	st=(BD<900)[I0:I1,I0:I1]; v=yf>=62; thin=v&~opened_(v,3)&np.repeat(np.repeat(st,q,0),q,1); yf=np.where(thin,np.minimum(yf,50),yf); n5=I1-I0; full=thin[:n5*q,:n5*q].reshape(n5,q,n5,q).sum((1,3))>=q*q//3; y=y.copy(); c=y[I0:I1,I0:I1]; c[full]=np.minimum(c[full],50); return np.where(far,np.minimum(y,50),y),np.where(np.repeat(np.repeat(far[I0:I1,I0:I1],q,0),q,1),np.minimum(yf,50),yf)
def make(s,Q_):                                # ground -> climate lines -> areas -> rivers -> areas that end at rivers too -> biomes
	t=time.time(); say=lambda v: print('%-10s %.0f s'%(v,time.time()-t),flush=True); n=WB//STEP; oc=K.table()[3].index('minecraft:ocean'); y,e,yf,cells=ground(s,Q_,say); y,yf=no_slivers(y,yf); say('ground'); sea=low_sea(y); ts,ch,L,C=B.climate(s,y,e,sea,I0,I1,J0,J1); say('climate')
	h,w=(I1-I0)*STEP//GS,(J1-J0)*STEP//GS; z0,x0=I0*STEP-WB/2,J0*STEP-WB/2; q=STEP//FS; v0=(J0-I0)*q; box=(slice(0,h*2),slice(v0,v0+w*2)); Zf=B.zones(L,NF_,FS)[box]; Z=Zf[::2,::2]; S20=np.asarray(Image.fromarray(sea[I0:I1,J0:J1].astype(np.float32)).resize((w,h),Image.BILINEAR))>.02; land=~((yf[box][::2,::2]<62)&S20); T=np.zeros((h,w,6),np.float32); C=[v-WB/2 for v in C]
	for i,j,t_ in Q_.imap_unordered(early,[(s,i,j) for i,j in cells]): u,v=(i-I0)*STEP//GS,(j-J0)*STEP//GS; T[u:u+320,v:v+320]=t_
	T[...,0]=B.held(B.warmth(np.asarray(Image.fromarray(ts[I0:I1,J0:J1]).resize((w,h),Image.BILINEAR))),Z); A=Areas(s,land,z0,x0,C,L,Z).choose(T,np.ones_like(land),COL,K.table()); say('areas')
	k=np.clip(((np.arange(n*1)[I0:I1]-I0+.5)*STEP/GS).astype(int),0,h-1); k2=np.clip(((np.arange(J1-J0)+.5)*STEP/GS).astype(int),0,w-1); X=A.climate(T[k][:,k2].reshape(-1,6),A.own[k][:,k2].ravel(),Z[k][:,k2].ravel()); kX=A.kinds(A.own[k][:,k2].ravel(),Z[k][:,k2].ravel()); b=np.full((n,n),oc,np.uint8); b[I0:I1,J0:J1]=np.concatenate(Q_.starmap(quick,[(X[i:i+20000],kX[i:i+20000]) for i in range(0,len(X),20000)])).reshape(I1-I0,J1-J0)
	tq=B.held(B.warmth(ts),B.zones(L,n,STEP)); w_=dict(s=s,y=y,b=b,e=e,ts=ts,tq=tq,chain=ch,yf=yf,lines=L); y2,b2,sea,x=sea_of(w_); J=lands(y2,b2,sea,s); J.sort(key=lambda j:-(j[4]>=62).sum()); R=Q_.map(rivers,J,chunksize=1); say('rivers')
	r=spread(B.cold_ponds(water_of(R,y2),tq,s),s); lk=np.asarray(Image.fromarray(r['lake'][I0:I1,J0:J1].astype(np.float32)).resize((w,h),Image.BILINEAR))>.5; raw=T[...,1].copy(); T[...]=A.climate(T.reshape(-1,6),A.own.ravel(),Z.ravel()).reshape(T.shape); A=Areas(s,land,z0,x0,C,L,Z,[v-WB/2 for v in r['curves'] if len(v)>1],lk).choose(T,np.ones_like(land),COL,K.table(),True); m=land.ravel(); A.h=(np.bincount(A.own.ravel()[m],raw.ravel()[m],len(A.seeds))/np.maximum(np.bincount(A.own.ravel()[m],minlength=len(A.seeds)),1)).astype(np.float32); bf=np.full((NF_,NF_),oc,np.uint8); pad=np.pad(ts,1,'edge')
	for i,j,b_ in Q_.imap_unordered(fbiome,[(s,i,j,pad[i:i+130,j:j+130],A.own[(u:=(i-I0)*STEP//GS):u+320,(v:=(j-J0)*STEP//GS):v+320],Zf[u*2:u*2+640,v*2:v*2+640],A.light()) for i,j in cells]): u,v=(i-I0)*q,(j-(J0-256))*q; bf[u:u+640,v:v+640]=b_
	b[I0:I1,I0:I1]=bf[q//2::q,q//2::q][:I1-I0,:I1-I0]; w_.update(b=b,bf=bf,area=A.own,fam=A.F); say('biomes'); return w_,R
def quick(X,k): return climate_biomes(np.trunc(X*1e4).astype(np.float32),K.table(),k).astype(np.uint8)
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
def rivers_of(w,R,y,b,sea): return wetter(spread(B.cold_ponds(water_of(R,y),w['tq'],w['s']),w['s']),y,b,sea,w['s'],w['tq'])      # all water of a world
if __name__=='__main__':
	import pickle; no=int(sys.argv[1]); s=seed_of(no); t=time.time(); f=f'{D}pangea_{s}.pkl'
	with Pool(6) as Q_:
		w,R=make(s,Q_)
	pickle.dump((w,R),open(f,'wb'),4)
