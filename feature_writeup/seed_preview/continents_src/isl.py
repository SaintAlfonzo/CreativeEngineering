# SPDX-License-Identifier: GPL-3.0-only
from wide import *; import bounds,links as _lk
def links2(m,o,see=1500,big=6.0,least=1.0):       # as links(), but strips between islands stay: one side has to be a large body
	cut=m&~o; R=label(cut); out=np.zeros(m.shape,bool); g=int(see/STEP); ys,xs=np.nonzero(R); v=R[ys,xs]; s=np.argsort(v,kind='stable'); v,ys,xs=v[s],ys[s],xs[s]; b=np.r_[0,np.flatnonzero(np.diff(v))+1,len(v)]
	for i,j in zip(b[:-1],b[1:]):
		if j-i<2: continue
		y0,y1,x0,x1=ys[i:j].min(),ys[i:j].max(),xs[i:j].min(),xs[i:j].max(); c=(slice(max(0,y0-g),y1+g+1),slice(max(0,x0-g),x1+g+1)); r=R[c]==v[i]
		near=(sh(r,0,1,False)|sh(r,1,0,False)|sh(r,0,-1,False)|sh(r,-1,0,False))&o[c]
		if not near.any(): continue
		L=label(o[c]); t=np.unique(L[near]); A=np.sort(np.bincount(L.ravel())[t])[::-1]*km
		if len(A)>1 and A[0]>=big and A[1]>=least: out[c]|=r
	return out
def swell(seed,c,W,k,name):                        # slow noise, spread about 1
	n=raw(seed,W,f'sw{seed}{c}{name}','1,1,.3',-10,SET[c]['z']*k,'creative:islands'); return n/.3
def base(seed,c,W):                                # continents finished, islands as they are; heights over the sea; steps of distance to the landmasses
	s=SET[c]; a=raw(seed,W,f'I{seed}{c}',size=s['z']); t=level(s['p']); PB=bounds.pull(seed,a,t,float(np.quantile(_lk.Q,.02))) if bounds.ON else 0; bounds.PB=PB; a=a+PB; rare=isles(a); o=opened(a,s['w']/2)>=t; m=a>=t
	m&=~(morph(links(m,o).astype(np.float32),s['g'],np.maximum)>.5)
	if s['gap']:
		zc,_,_=contest(bodies(m,5)[0],s['gap']/2); m&=~(morph(zc.astype(np.float32),s['gap']/2,np.maximum)>.5)
	B=(bodies(m,20)[0]>0).astype(np.float32); g=max(s['gap'],600); w=np.zeros(m.shape,np.float32)
	for q in range(4): w+=.25*(morph(B,g+q*150,np.maximum)<.5)      # 0 up to g blocks from a landmass, 1 from g+450
	return a-t,m,rare,w
def clump(st,n,A,b,join):
	f,m,rare,w=st; isl=m&(w>0); new=isl
	if A: new=(f+np.where(m|(w==0),0,0)+(A*np.clip(n,-2.2,2.2)+b)*w>=0)&(w>0); new&=(isl|(n>-.3))
	if join:                                       # sea narrower than 2 x join between two islands is filled
		x=new.astype(np.float32); new=((morph(morph(x,join,np.maximum),join,np.minimum)>.5)&(w>0))|new
	return ((m&(w==0))|new|rare)[cc]
def sizes(m):
	A,w,e=pieces(m); A=A*km; f=6400/(m.size*km); return [((A<.1).sum())*f,((A>=.1)&(A<1)).sum()*f,((A>=1)&(A<5)).sum()*f,((A>=5)&(A<20)).sum()*f,(A>=20).sum()*f,A[(A<20)].sum()/(m.size*km)*100,A[A>=20].sum()/(m.size*km)*100]
KS=[(0,0,0),(0,0,200),(0,0,350),(.1,0,0),(.2,0,0),(.2,.03,0),(.1,0,200),(.2,0,200),(.2,-.03,200),(.3,-.05,200),(.2,0,300)]
def t1(x):
	s,c,k=x; st=base(s,c,56000); n=swell(s,c,56000,k,f'{k}'); return k,c,[sizes(clump(st,n,*q)) for q in KS]
if __name__=='__main__':
	level(.5)
	with Pool(6) as P: R=P.map(t1,[(s,'C',k) for s in (3001,3002,3004) for k in (.6,1)],chunksize=1)
	print('per 80,000 map: specks<.1  small .1-1  medium 1-5  large 5-20  landmass  | island area  landmass area')
	for k in (.6,1):
		M=np.mean([r for q,c,r in R if q==k],0)
		for q,r in zip(KS,M): print(k,q,' '.join('%6.1f'%v for v in r))
