# SPDX-License-Identifier: GPL-3.0-only
import os,json,numpy as np; from PIL import Image
ON=os.environ.get('BOUNDS')=='1'              # one clustered land mass in a wide ocean, inside a rectangular border; off unless asked for
HX,HZ=7500,20000; KEEP=500; BAND=1000         # half sides of the border; always sea this far in; then the band where land is pulled back
PULL=.9; TAIL=.04; RC=3500                   # strength at the end of the band, faint pull before it, rounding of the corners
DIN=560.; DSK=250.                            # blocks from land where the deep sea starts: in the center, in the skirt
TN,TS=-.74,.88; WAVE=.16; OWN=.28; COOL=.10; WALL=.04      # temperature at the north and south end, slow bends, share of today's noise, cold of high ground, how much a mountain chain lets through
def grid(n,step): c=(np.arange(n)+.5)*step-n*step/2; return c
def inside(x,z):                              # blocks to the border, corners rounded; negative outside
	q=np.abs(z)[:,None]-(HZ-RC); p=np.abs(x)[None]-(HX-RC); return RC-np.hypot(np.maximum(q,0),np.maximum(p,0))-np.minimum(np.maximum(q,p),0)
def edge(x,z): return np.minimum(HZ-np.abs(z)[:,None],HX-np.abs(x)[None])
def soft(rng,n,cells): a=np.asarray(Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC)); return a/a.std()
def rng(seed,k): return np.random.default_rng((abs(seed)*5+k)%2**63)
def pull(seed,a,t,low):                       # what is added to the raw land number a (land where a>=t); low: smallest value allowed, below it lie the rare islands
	n=len(a); W=n*50; x=grid(n,50); r=rng(seed,1); d=inside(x,x); m=soft(r,n,W//2600)*190+soft(r,n,W//1000)*110+soft(r,n,W//450)*50; back=np.clip(soft(r,n,W//7000)*.5+.05,0,1.2)*600
	u=np.clip((d-KEEP-np.clip(m-60,-450,450)-back)/BAND,0,1); p=PULL*(1-u)**1.5+TAIL*np.clip(1-(d-KEEP-BAND)/2000,0,1); b=np.where(p>0,np.maximum(a-p,low),a); hard=d<KEEP+60+np.clip(m,0,200)*.5
	return np.where(hard,low,b)-a
def climate(seed,y,e,sea,i0,i1,j0,j1):        # slow part of the temperature on the 50-block grid: cold north, warm south, chains as walls
	from seeds16 import blur; n=len(y); h=y; 
	for _ in range(6): h=blur(h)
	f=e
	for _ in range(4): f=blur(f)
	g=np.hypot(*np.gradient(f)); ch=(np.abs(f)<np.maximum(g*1.6,.02))&(h>108)&~sea; c2=lambda a,fn: fn(a[i0:i1,j0:j1].reshape((i1-i0)//2,2,(j1-j0)//2,2),(1,3)); C=np.where(c2(ch,np.max),WALL,1.).astype(np.float32); H,W=C.shape
	z=(np.arange(H)+.5)*100+i0*50-n*25; lin=lambda v: TN+(TS-TN)*np.clip((v+HZ-1000)/(2*HZ-2000),0,1); T=np.repeat(lin(z)[:,None],W,1).astype(np.float32); hm=lambda a,b: 2*a*b/(a+b); D=hm(C[:-1],C[1:]); R=hm(C[:,:-1],C[:,1:]); P=lambda a,t,b,l,r_: np.pad(a,((t,b),(l,r_)))
	up,dn,lf,rt=P(D,1,0,0,0),P(D,0,1,0,0),P(R,0,0,1,0),P(R,0,0,0,1); s=up+dn+lf+rt; fix=(z<-HZ+1000)|(z>HZ-1000); ii,jj=np.indices(C.shape); red=(ii+jj)%2==0
	for k in range(1500):                     # heat flow: levels gather along the chains and bend through the gaps between them
		for c in (red,~red): q=np.pad(T,1,'edge'); v=(up*q[:-2,1:-1]+dn*q[2:,1:-1]+lf*q[1:-1,:-2]+rt*q[1:-1,2:])/s; T=np.where(c&~fix[:,None],T+1.93*(v-T),T)
	S=np.repeat(lin(grid(n,50))[:,None],n,1).astype(np.float32); S[i0:i1,j0:j1]=np.asarray(Image.fromarray(T).resize((j1-j0,i1-i0),Image.BICUBIC)); r=rng(seed,2); hh=h
	for _ in range(60): hh=blur(hh)
	return (S+WAVE*np.clip(soft(r,n,n*50//6500)*.6+soft(r,n,n*50//2600)*.22,-1.3,1.3)-COOL*np.clip((hh-95)/60,0,1)*~sea).astype(np.float32),ch,T
def seafloor(d,bd,seed,step=50):              # how deep a sea cell is, 1 = the deep sea starts; d: blocks to land
	n=len(d); r=rng(seed,3); k=np.clip((bd-KEEP)/BAND,0,1); wob=1+(.15*soft(r,n,n*step//2500)+.08*soft(r,n,n*step//700)).clip(-.4,.4)*k; x=d*wob/(DSK+(DIN-DSK)*k); return np.maximum(x,np.clip((750-bd)/500,0,2.4))
def warm_edge(bd,seed): n=len(bd); return bd>=1050+np.clip(soft(rng(seed,4),n,n*50//1500)*230,-400,400)      # inside it warm sea stays warm sea
def biome_classes(N):                         # the pack's own groups: 0 arid, 1 dry, 2 neither, 3 wet
	B='kubejs/generation_scripts/worldgen/'; s=json.load(open(B+'season_types.json')); t=json.load(open(B+'biome_traits.json'))['biomes']; f=lambda q: 0 if q in s['arid'] else 1 if q in s['dry'] or 'dry' in t.get(q,'').split() else 3 if 'wet' in t.get(q,'').split() or (q in s['tropical'] and 'peaks' not in q) else 2
	return np.array([f(q) for q in N])
RIV=dict(cost=(2.5,1.4,.7,.35),many=(.35,.75,1.8,4),end=(32,22,16,9))      # river rules by group: cost of a step, chance of a start, weight of an end (16 = neutral, more = avoided)
KNW=dict(far=2000,broken=.25,give_up=.15,crowd=650)      # knobs of route.py that go with them; keeps the total length about where it was (rtest.py)
