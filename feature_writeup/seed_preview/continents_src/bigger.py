# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
def shape_big(seed,p2,reach_=2500):            # setting D with larger landmasses: each one grows outward into its shallow sea; all land of setting D stays, and the sea of 1,000 blocks between landmasses
	f,m,rare,w=base(seed,'D',WB); dl=level(SET['D']['p'])-level(p2); n=np.clip(swell(seed,'D',WB,1,'s'),-2.2,2.2); A,b,join=Q['strong']; sw=(A*n+b)*w; new=(f+sw>=0)&(w>0); x=new.astype(np.float32)
	new|=(morph(morph(x,join,np.maximum),join,np.minimum)>.5)&(w>0); old=(m&(w==0))|new; dl=dl*bounds.room(seed,len(m)) if bounds.ON else dl; big=bodies(m&(w==0),20)[0]>0; can=((opened(f+dl,300)>=0)&(f+dl>=0))|big
	def grow(L,where,steps):                   # each number spreads into the free cells next to it
		for _ in range(steps):
			N=L
			for a,z in ((0,1),(0,-1),(1,0),(-1,0)): N=np.where(N>0,N,np.roll(L,(a,z),(0,1)))
			L=np.where((L==0)&where,N,L)
		return L
	core=label(morph(big.astype(np.float32),500,np.minimum)>.5); P0=grow(core,big,60); rest=label(big&(P0==0)); P0=np.where(rest>0,rest+core.max(),P0)      # a landmass falls into its broad parts, so straits between two of its parts stay open too
	L=grow(P0,can,int(reach_/STEP)); isl=bodies(old&~big,.1)[0]; whole=bodies(m&(w==0),20)[0]; own_=np.zeros(P0.max()+1,int); own_[P0[big]]=whole[big]; q=lambda v: np.unique(v,return_inverse=True)[1].reshape(v.shape)
	for Z,g in ((own_[L],SET['D']['gap']/2),(L,300),(np.where(isl>0,isl+L.max(),L),200))[:1 if bounds.ON else 3]:      # sea between landmasses, between parts of one, and around islands from 0.1 square kilometers
		zc,_,_=contest(q(Z),g); L=np.where(~big&(morph(zc.astype(np.float32),g,np.maximum)>.5),0,L); L=np.where(isl>0,0,L); land=old|(L>0); B_=(L>0).astype(np.float32); near=np.zeros(m.shape,np.float32)
	for q in range(4): near+=.25*(morph(B_,100+q*200,np.maximum)>.5)
	if bounds.ON: land&=bounds.limit(seed,len(land)); L=np.where(land,L,0)
	if bounds.ON: from sea import edt; bounds.ISL=isl_=bounds.isles_of(seed,land,f-bounds.PB,edt); land=land|isl_
	h=f+np.maximum(sw,0)*(L==0)+dl*near*np.clip(1-np.maximum(f,0)/np.maximum(2*dl,1e-6),0,1);      # deep inland the ground stays as it is
	tgt=np.where(land,np.maximum(h,np.where(isl_,.10,.02) if bounds.ON else .02),np.where(h>=0,-.02-.3*far(land)/1500,h)); return blur(tgt-f)+bounds.PB,land,L>0
def land_now(seed):
	f,m,rare,w=base(seed,'D',WB); n=np.clip(swell(seed,'D',WB,1,'s'),-2.2,2.2); A,b,join=Q['strong']; sw=(A*n+b)*w; new=(f+sw>=0)&(w>0); x=new.astype(np.float32); new|=(morph(morph(x,join,np.maximum),join,np.minimum)>.5)&(w>0); return (m&(w==0))|new
c0=slice(int(MG/STEP),int((MG+20000)/STEP))
PS=(0,.68,.84)
def tst(s): return [((s,p),shape_big(s,p)[1] if p else land_now(s)) for p in PS]      # one process per seed: the noise files are named by seed
if __name__=='__main__':
	t=time.time(); sf=D+'seeds_new4.txt'
	if not os.path.exists(sf): open(sf,'w').write('\n'.join(str(secrets.randbits(64)-2**63) for _ in range(4)))
	SD=[int(v) for v in open(sf).read().split()]
	with Pool(4) as P: R=dict(q for l in P.imap_unordered(tst,SD) for q in l)
	for p in PS:
		o=[]
		for s in SD:
			a=R[s,p]; big=bodies(a,20)[0]>0; big0=bodies(R[s,0],20)[0]>0; i0=R[s,0]&~big0; i1=a&~big; o.append((a[c0,c0].mean()*100,big[c0,c0].sum()/max(1,big0[c0,c0].sum()),(i0&a)[c0,c0].sum()/i0[c0,c0].sum()*100,i1[c0,c0].sum()*.0025,(big0&~a)[c0,c0].sum()/big0[c0,c0].sum()*100))
		print(p,'land %, landmass area x, old islands still land %, island km2, old landmass now sea %:',' | '.join('%.0f %.2f %.0f %.0f %.1f'%q for q in o),' mean %.0f %.2f %.0f %.0f %.1f'%tuple(np.mean(o,0)))
	print(SD,'%.0f s'%(time.time()-t))
