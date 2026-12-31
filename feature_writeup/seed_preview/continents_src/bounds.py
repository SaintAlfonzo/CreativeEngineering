# SPDX-License-Identifier: GPL-3.0-only
import os,json,numpy as np; from PIL import Image
ON=os.environ.get('BOUNDS')=='1'              # one clustered land mass in a wide ocean, inside a rectangular border; off unless asked for
HX,HZ=8000,20000; KEEP=500; BAND=2600         # half sides of the border; always sea this far in; then the band where land is pulled back
SIZE,LAND=1.4,.70                            # size of the continents (0.85 without the bounds) and how far they grow (0.68)
PART,GAP,NECK=.74,1100,1500                              # share of land before the pull, sea between landmasses, necks up to this width between two landmasses are cut
BACK=800                                      # some stretches of coast are held back up to about this much more
PULL=.9; SOFT=1.7; TAIL=.04; RC=3500                   # strength at the end of the band, faint pull before it, rounding of the corners
FAR,ROUND,LEAST=880.,300,.5; RING=430         # deep pools in the center: distance to land, smallest half width, smallest size in km²; width of the deep sea along the border
OWN=.03; BEND=400                             # share of today's noise (ragged edge of the bands only), height of the waves in the starting lines
COAST=dict(on=True,land=4.5,sea=.10,shore=.6,off=650,brk=.5,range=.03,gate=(450,1.1),away=9500,wander=(.7,.4),calm=.35,smooth=220,apart=1400,hold=450)      # climate lines look for the sea and for mountain ranges: cost of land, of open sea, added at the shore and gone this far off it (so a line keeps to the middle of a strait or this far from a coast), share of the cost inside a break, cost on the ridge of a range, land this near the ends of a range costs only this, distance from the starting line that costs 1, random part of the cost (long and short) on land, share of it at sea, bends smoothed over away from ranges, least distance between two lines, a line stays on a ridge at least this long
LEASTS=(.13,.14,.26,.14,.13)                  # least share of the land for frozen, cold, temperate, warm and hot; the starting lines move until every band has it
WARMER=dict(warm=.04,cold=.015)               # then the warm band takes about this share of the land from the temperate one, and the temperate one this much from the cold one
TAKE=dict(under=.75,tries=(1,.7,.45),rounds=6)      # a band with less than this part of its least share takes a piece of the next continent, from the neighbor with more to spare; sizes tried, in parts of what is missing
ENDS=dict(differ=(1500,6500),apart=3600)       # climate lines: how much farther north or south the east end starts than the west end; least distance between the ends of two lines
RANGE=dict(least=700,turn=.8,ring=.5,window=5000)      # which parts of a range a line may follow: least length in blocks, at least this much east-west per north-south, ends of a stretch at least this share of its length apart (less = a ring)
def grid(n,step): c=(np.arange(n)+.5)*step-n*step/2; return c
def inside(x,z):                              # blocks to the border, corners rounded; negative outside
	q=np.abs(z)[:,None]-(HZ-RC); p=np.abs(x)[None]-(HX-RC); return RC-np.hypot(np.maximum(q,0),np.maximum(p,0))-np.minimum(np.maximum(q,p),0)
def edge(x,z): return np.minimum(HZ-np.abs(z)[:,None],HX-np.abs(x)[None])
def soft(rng,n,cells): a=np.asarray(Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC)); return a/a.std()
def rng(seed,k): return np.random.default_rng((abs(seed)*5+k)%2**63)
SEP=dict(two=.6,half=(260,1500),swing=((6500,2300),(2600,1000),(1000,380),(450,150)),ends=(2500,9500),apart=3600,far=8000,bridge=.25,fill=.03)      # one or two breaks that run west to east. at random places; two = chance of a second one; half width in blocks; bends as (length, height); how much farther north or south one end lies than the other; least distance between two breaks and between their middles; chance of a land bridge; how much the other land is raised so that it stays joined
BASE=(-13500,-7000,6000,13200)                 # where the four climate lines start from
def line1(r,x,far): k=int(80000/far)+3; q=np.interp(x/far+40000/far+1,np.arange(k),r.normal(size=k)); w=max(1,int(far/50*.5)); g=np.exp(-.5*(np.arange(-w,w+1)/(w*.45))**2); q=np.convolve(np.pad(q,w,'edge'),g/g.sum(),'valid'); return q/.62      # soft random line over x
def bandlines(seed):                           # climate lines before they look for the sea, breaks and ranges: every line with its own two ends
	r=rng(seed,11); x=grid(1440,50); W=[]; E=[]
	for b in BASE: d=r.choice((-1,1))*r.uniform(*ENDS['differ'])/2; m=b+r.uniform(-700,700); W.append(m-d); E.append(m+d)
	for q in (W,E):
		q[0]=max(q[0],-HZ+3000); q[3]=min(q[3],HZ-3000)
		for k in (1,2): q[k]=max(q[k],q[k-1]+ENDS['apart'])
		for k in (2,1,0): q[k]=min(q[k],q[k+1]-ENDS['apart'])
	return [w+(e-w)*np.clip((x+HX)/(2*HX),0,1)+BEND*line1(r,x,5500) for w,e in zip(W,E)]
def seps(seed):                               # the breaks from north to south: height and half width for every column of the 1440 grid, and a land bridge or None
	r=rng(seed,12); x=grid(1440,50); lo,hi=-HZ+4500,HZ-4500; c=[r.uniform(lo,hi)]
	if r.random()<SEP['two']:
		o=[q for q in r.uniform(lo,hi,40) if abs(q-c[0])>=SEP['far']]
		if o: c.append(o[0])
	out=[]
	for m in sorted(c):
		z=sum(h*line1(r,x,l) for l,h in SEP['swing']); z=z-z[570:870].mean()+m+r.choice((-1,1))*r.uniform(*SEP['ends'])/2*x/HX
		if out: z=np.maximum(z,out[-1][0]+SEP['apart'])
		a,b=SEP['half']; h=a+(b-a)*np.clip(.33+.33*line1(r,x,2600)+.16*line1(r,x,900),0,1)**1.3; out.append((z,h,(r.uniform(-4500,4500),r.uniform(450,800),r.uniform(-.7,.7)) if r.random()<SEP['bridge'] else None))
	return out
def rift(seed,n0):                            # 0 to 1: how much a place is cut by a break; and how far between two breaks it lies
	n=1440; k=slice((n-n0)//2,(n+n0)//2); r=rng(seed,7); wob=soft(r,n,n*50//1500)*170+soft(r,n,n*50//700)*120+soft(r,n,n*50//350)*60; from sea import edt; Z=grid(n,50)[:,None]; o=np.zeros((n,n)); near=np.full((n,n),9999.)
	side=soft(r,n,n*50//2200)*420+soft(r,n,n*50//800)*170; X=grid(n,50)[None]
	for z,h,br in seps(seed):
		u=np.linspace(0,n-1.001,n*12); on=np.zeros((n,n),bool); on[np.clip(np.rint((np.interp(u,np.arange(n),z)+n*25)/50-.5).astype(int),0,n-1),np.rint(u).astype(int)]=True; d=edt(on)-h[None]+wob
		if br: a=np.abs(Z-z[None]); d=np.maximum(d,br[1]+.35*np.maximum(a-250,0)-np.abs(X-br[0]-br[2]*(Z-z[None])+side))      # a land bridge: leaning, with ragged sides, wider toward both shores
		o=np.maximum(o,np.clip(-d/250,0,1)); near=np.minimum(near,d)
	return o[k,k],np.clip(near/900,0,1)[k,k]
CRACK=dict(size=4300,on=-.05,half=(130,800),ends=700)      # random straits in any direction between the breaks: size of the pieces, part of them left closed (higher = more closed), half width, how softly they end
def cracks(seed,n0):
	n=1440; W=n*50; k=slice((n-n0)//2,(n+n0)//2); r=rng(seed,13); f=soft(r,n,W//CRACK['size'])+.45*soft(r,n,W//1900)+.13*soft(r,n,W//700); d=np.abs(f)/np.maximum(np.hypot(*np.gradient(f)),.004)*50; a,b=CRACK['half']; h=(a+(b-a)*np.clip(.45+.4*soft(r,n,W//2600),0,1))*np.clip((soft(r,n,W//5000)-CRACK['on']+.5)/.6,0,1)-120*(1-np.clip(soft(r,n,W//5000)+1,0,1)); o=np.clip((h-d)/200,0,1)
	from links import label; L=label(o>0); return np.where(np.bincount(L.ravel())[L]>=1100,o,0)[k,k]      # short pieces and small rings are left out
HEAD=dict(least=150,rare=1.25)                 # headlands: in a few stretches the land may come this close to the border (elsewhere KEEP)
def heads(seed,n0): n=1440; r=rng(seed,19); k=slice((n-n0)//2,(n+n0)//2); return np.clip((soft(r,n,n*50//3500)-HEAD['rare'])/.35,0,1)[k,k]*(KEEP-HEAD['least'])      # blocks closer than KEEP
NORTH=dict(three=1,rx=(3400,4800),rz=(2500,3400),lift=22,off=(150,650))      # three high regions, two in the cold and one in the frozen land: chance of that one, half sizes, blocks added inland, how far from the coast they begin
def north(seed,sea_far):                       # 0 to 1: how much a place belongs to a high region; a second erosion noise whose zero lines are the added ranges. sea_far: blocks to the sea on the 1440 grid
	n=1440; r=rng(seed,20); x=grid(n,50); wob=.22*soft(r,n,n*50//2600)+.10*soft(r,n,n*50//900); u=np.zeros((n,n)); sd=r.choice((-1,1)); C=[(r.uniform(-11800,-9800),sd*r.uniform(2200,4200)),(r.uniform(-10800,-8600),-sd*r.uniform(2200,4200))]      # two in the cold band, one on each side; the third in the frozen one
	if r.random()<NORTH['three']: C.append((r.uniform(-17200,-15200),r.uniform(-3500,3500)))
	for z,q in C: d=np.hypot((x[:,None]-z)/r.uniform(*NORTH['rz']),(x[None]-q)/r.uniform(*NORTH['rx'])); u=np.maximum(u,np.clip((1.1-d-wob)/.35,0,1))
	a,b=NORTH['off']; u=u*np.clip((sea_far-a)/b,0,1); e2=.75*soft(r,n,n*50//3600)+.30*soft(r,n,n*50//1500)+.13*soft(r,n,n*50//600); return u.astype(np.float32),e2.astype(np.float32)
def more_ranges(e,u,e2):                       # the zero lines of both noises become ranges, a little wider than usual
	m=e*e2/np.sqrt(e*e+e2*e2+1e-4)*1.6; return np.where(u>0,e*(1-u)+m*u,e).astype(np.float32)
ROOM=2400                                      # landmasses stop growing outward gradually over this many blocks before the cutoff, so the coast mostly ends by itself
def room(seed,n0): n=1440; r=rng(seed,23); k=slice((n-n0)//2,(n+n0)//2); x=grid(n,50); d=edge(x,x)-KEEP+heads_all(seed)+soft(r,n,n*50//2600)*420+soft(r,n,n*50//900)*180; return np.clip((d-650)/ROOM,0,1)[k,k].astype(np.float32)
def heads_all(seed): return heads(seed,1440)
ISLE=dict(over=1.75,open_=2.35,far=450,least=.07,most=.8,edge=350,per=2,apart=2600)      # small islands of the land noise: how high the noise must be where land was cancelled, how much higher in the open sea; least distance to other land; size in km²; distance to the border; at most so many in each fifth of the way north to south; blocks between two
def isles_of(seed,land,f0,dist):               # f0: today's land number without the pull (land from 0); dist: blocks to the nearest marked cell
	n0=len(land); n=1440; r=rng(seed,24); k=slice((n-n0)//2,(n+n0)//2); s=lambda b: soft(r,n,n*50//b)[k,k]; g=.72*s(1500)+.50*s(700)+.26*s(330)+.35*np.clip(f0/max(f0.std(),1e-6),-1,1); g=g/g.std(); x=grid(n0,50); bd=edge(x,x); c=ISLE
	lost=(f0>=0)|(bd<2600); m=(g>=np.where(lost,c['over'],c['open_'])+np.clip((900-bd)/420,0,2))&~land&(dist(land)>=c['far'])&(bd>=c['edge']+20)
	from links import label; L=label(m); A=np.bincount(L.ravel())*.0025; A[0]=0; o=np.zeros(m.shape,bool); cut=1.
	big=np.flatnonzero(A>c['most'])              # too large ones keep only their core
	for q in big:
		v=np.sort(g[L==q])[::-1]; o|=(L==q)&(g>=v[min(len(v)-1,int(c['most']*r.uniform(.4,1)/.0025))])
	o|=(A[L]>=c['least'])&(A[L]<=c['most']); L=label(o); A=np.bincount(L.ravel())*.0025; A[0]=0; C=[]
	for q in np.flatnonzero(A>=c['least']): i,j=np.nonzero(L==q); C.append((int(q),x[i].mean(),x[j].mean(),A[q]))
	keep=[]
	for q,z,w,a in sorted(C,key=lambda v: -min(v[3],.45)-.25*r.random()):      # the better sized ones first, spread over the map
		if sum(int((k[1]+HZ)//(HZ*2/5))==int((z+HZ)//(HZ*2/5)) for k in keep)<c['per'] and all((z-k[1])**2+(w-k[2])**2>=c['apart']**2 for k in keep): keep.append((q,z,w))
	return np.isin(L,[k[0] for k in keep])
def pull(seed,a,t,low):                       # what is added to the raw land number a (land where a>=t); low: smallest value allowed, below it lie the rare islands
	n0=len(a); n=max(n0,1440); W=n*50; x=grid(n0,50); r=rng(seed,1); d=inside(x,x); cut=slice((n-n0)//2,(n+n0)//2); m=soft(r,n,W//3000)*300+soft(r,n,W//1100)*150+soft(r,n,W//450)*60; back=np.clip(soft(r,n,W//6500)*.6+.15,0,1.5)*BACK; m,back=m[cut,cut],back[cut,cut]; hd=heads(seed,n0); hk=hd/(KEEP-HEAD['least']); back=back*(1-hk); d=d+hd+hk*500      # the bends are drawn for the largest grid, so smaller ones give the same coast
	u=np.clip((d-KEEP-np.clip(m-60,-700,700)-back)/BAND,0,1); p=PULL*(1-u)**SOFT+TAIL*np.clip(1-(d-KEEP-BAND)/2000,0,1); b=np.where(p>0,np.maximum(a-p,low),a); hard=d<KEEP+60+np.clip(m,0,200)*.5
	c,mid=rift(seed,n0); c=np.maximum(c,cracks(seed,n0)); b=b+SEP['fill']*mid*u; return np.where(hard,low,np.where(c>0,np.maximum(b-1.5*c,low),b))-a
LAT=((0,.13,.29,.71,.87,1),(-.72,-.45,-.15,.2,.55,.86))      # share of the way north to south, temperature: the temperate middle is the widest band
def warmth(u): return np.interp(u,*LAT).astype(np.float32)
SPAN=1.6                                      # temperature from end to end, to turn bends into shares of the way
def limit(seed,n0):                           # land ends here at the latest: 500 blocks from the border, in bends of about 350 more
	n=1440; r=rng(seed,6); k=slice((n-n0)//2,(n+n0)//2); x=grid(n0,50); hd=heads(seed,n0); return edge(x,x)>=KEEP-hd+np.clip(350+soft(r,n,32)*130+soft(r,n,72)*110+soft(r,n,150)*60,20,800)[k,k]*(1-hd/(KEEP-HEAD['least']))
def inland(sea):                              # blocks to the sea; ponds and lakes do not count, sea is already without them
	from sea import edt; return np.minimum(edt(sea),4000.)
def ranges(e,h,sea):                          # mountain chains as smooth lines in blocks from the corner
	from seeds16 import blur; from contours import contours; out=[]
	for _ in range(4): e=blur(e)
	for _ in range(6): h=blur(h)
	for p in contours(e,~sea):
		i=np.clip(np.rint(p).astype(int),0,len(h)-1); hi=np.convolve(h[i[:,0],i[:,1]]>112,np.ones(9)/9,'same')>.5; q=np.flatnonzero(np.diff(np.r_[0,hi.astype(int),0]))
		for a,z in zip(q[::2],q[1::2]):
			if (z-a)*50>=900:
				v=(p[a:z]+.5)*50
				for _ in range(12): v[1:-1]=(v[:-2]+2*v[1:-1]+v[2:])/4
				out.append(v)
	return out
def usable(v):                                # the stretches of a range that a climate line may follow: running more east-west than north-south, and not part of a ring
	c=RANGE; g=np.r_[0,np.cumsum(np.hypot(*np.diff(v,axis=0).T))]; at=lambda q: np.stack([np.interp(q,g,v[:,k]) for k in (0,1)],1); d=np.abs(at(g+500)-at(g-500)); ok=d[:,1]>=c['turn']*d[:,0]; w=min(c['window'],g[-1]); m=np.clip(g,w/2,g[-1]-w/2)
	ok&=np.hypot(*(at(m+w/2)-at(m-w/2)).T)>=c['ring']*w; z=np.abs(v[-1]-v[0]); ok&=(g[-1]>w)|(z[1]>=c['turn']*z[0]); q=np.flatnonzero(np.diff(np.r_[0,ok.astype(int),0])); return [v[a:b] for a,b in zip(q[::2],q[1::2]) if g[b-1]-g[a]>=c['least']]
def climate_lines(seed,sea,rg,j0,j1):         # moves the starting lines up to eight times by up to 1,500 blocks until the bands have their least share of the land; keeps the best try
	n=len(sea); g=grid(n,50); land=~sea&(edge(g,g)>0); mv=np.zeros(4); best=None; keep={}; good=mv.copy()
	for _ in range(12):
		P,k=lines_once(seed,sea,rg,j0,j1,mv,keep)
		if P is None: mv=(good+mv)/2; continue      # moved too far: half the way
		good=mv.copy()
		q=np.bincount(k[land],minlength=5)/land.sum(); miss=np.maximum(np.array(LEASTS)-q,0)
		bad=float((miss*(3,1,1,1,3)).sum())      # frozen and hot count most
		if best is None or bad<best[0]-1e-9: best=(bad,P,mv.copy(),q)
		if miss.sum()<.004: break
		spare=np.maximum(q-np.array(LEASTS),0)
		for b in np.flatnonzero(miss>.002):   # a band that is too small pushes the line toward the side with more to spare
			up=spare[:b].sum(); dn=spare[b+1:].sum(); step=min(1500,400+miss[b]*14000)
			if up>=dn: mv[int(np.flatnonzero(spare[:b]>0)[-1]):b]-=step
			else: mv[b:b+1+int(np.flatnonzero(spare[b+1:]>0)[0])]+=step
	P,q0=best[1],best[3]; f=WARMER['cold']     # then the warm band takes a little land from the temperate one, and that one some from the cold one
	P=detour(seed,sea,land,P,2,WARMER['warm'],keep,j0,j1); P=detour(seed,sea,land,P,1,f,keep,j0,j1); return take(seed,sea,land,P,keep,j0,j1)
def take(seed,sea,land,P,keep,j0,j1):          # bands that are still too small: their line goes around a piece of the next continent, to the north or to the south
	L=np.array(LEASTS); n=len(sea); given=set()
	def parts(P): k=sum((~north_of(drawn(p,n))).astype(int) for p in P); return np.bincount(k[land],minlength=5)/land.sum()
	for _ in range(TAKE['rounds']):
		q=parts(P); low=[b for b in np.argsort(q/L) if q[b]<TAKE['under']*L[b] and b not in given]
		if not low: break
		b=int(low[0]); done=False
		for d in sorted([v for v in (b-1,b+1) if 0<=v<5],key=lambda v: L[v]-q[v]):
			for f,x in [(f,x) for x in (False,True) for f in TAKE['tries'][:3-2*x]]:
				w=min(L[b]-q[b],q[d]-L[d]*.9)*f
				if w<.012: continue
				new=(detour if d<b else south)(seed,sea,land,P,b-(d<b),w,keep,j0,j1,x); g=parts(new)
				if g[b]>q[b]+.4*w and g[d]>=.88*L[d]: P=new; done=True; break
			if done: break
		if not done: given.add(b)
	return P
def south(seed,sea,land,P,q,want,keep,j0,j1,across=False):  # detour() to the south: the same on the map turned upside down
	f=lambda p: p*np.array((-1,1)); r=keep['ridge'].copy(); r[:,0]*=-1; k=dict(near=keep['near'][::-1],ridge=r); return [f(p) for p in detour(seed,sea[::-1],land[::-1],[f(p) for p in P[::-1]],3-q,want,k,j0,j1,across)[::-1]]
def detour(seed,sea,land,P,q,want,keep,j0,j1,across=False):  # line q goes north around a piece of land of about this share: the cheapest way through one more point, so it follows ranges and necks
	from PIL import Image,ImageDraw; from sea import edt; from route import ways; n=len(sea); c=COAST; x=grid(n,50); M=drawn(P[q],n); mine=~north_of(M); up=north_of(M); block=np.abs(x)[:,None]*np.ones(n)>HZ-900
	if q>0: up=up&~north_of(drawn(P[q-1],n)); block=block|(edt(drawn(P[q-1],n),int(c['apart']/50)+1)<c['apart'])|north_of(drawn(P[q-1],n))
	if q<3: block|=~north_of(drawn(P[q+1],n))|(edt(drawn(P[q+1],n),int(c['apart']/50)+1)<c['apart'])
	block[:,:j0]=block[:,j1+1:]=True
	ends=[(int(np.clip(round((p[0]-x[0])/50),1,n-2)),j) for p,j in ((P[q][0],j0),(P[q][-1],j1))]; near=keep['near']+.02; two=[]
	for e in ends: b=block.copy(); b[e]=False; two.append(ways(near,b,e,goal=np.zeros((n,n),bool))[1:3])
	def back(prev,v,e):
		o=[v]
		while o[-1]!=e: k=int(prev[o[-1]]); o.append((k//n,k%n))
		return o
	i,j=np.meshgrid(np.arange(8,n-8,12),np.arange(j0+8,j1-8,12),indexing='ij'); i,j=i.ravel(),j.ravel(); ok=up[i,j]&land[i,j]&np.isfinite(two[0][0][i,j])&np.isfinite(two[1][0][i,j])&(two[0][0][i,j]<1e8)&(two[1][0][i,j]<1e8); i,j=i[ok],j[ok]; cost=two[0][0][i,j]+two[1][0][i,j]; best=None; tot=land.sum(); base=(mine&land).sum()/tot
	def gain(w): im=Image.new('1',(n,n)); ImageDraw.Draw(im).polygon([(-9,int(w[0,0])),*[(int(z),int(y)) for y,z in w],(n+9,int(w[-1,0])),(n+9,n+9),(-9,n+9)],fill=1); return (np.asarray(im)&land).sum()/tot-base
	if across:                                 # a solid continent: from one coast through a point to the other; its column is shut, so one half comes from the west and one from the east
		k=((i//12)%3==0)&((j//12)%2==0); own=block.copy()
		for v in zip(i[k].tolist(),j[k].tolist()):
			b=own.copy(); b[:,v[1]-1:v[1]+2]=True; b[v[0],v[1]-1:v[1]+2]=False; h=[]
			for e in ends:
				g=np.zeros((n,n),bool); g[v]=True; c_=b.copy(); c_[e]=False; end,_,prev,_=ways(near,c_,e,goal=g)
				if end is None: break
				h.append(back(prev,v,e))
			if len(h)<2 or set(h[0][1:])&set(h[1][1:]): continue
			w=np.array(h[0][::-1]+h[1][1:]); g=gain(w); u=near[w[:,0],w[:,1]].sum(); off=max(abs(g-want)-.25*want,0)*60+u/400
			if best is None or off<best[0]: best=(off,w,g)
	for k in () if across else np.argsort(cost):
		v=(int(i[k]),int(j[k])); a=back(two[0][1],v,ends[0])[::-1]; b=back(two[1][1],v,ends[1])
		if set(a[:-1])&set(b[1:]): continue      # a spur, not a way around
		w=np.array(a+b[1:]); g=gain(w); off=max(abs(g-want)-.25*want,0)*60+cost[k]/cost.min()-1
		if best is None or off<best[0]: best=(off,w,g)
	if best is None or abs(best[2]-want)>.8*want: return P
	p=clean((best[1]+.5)*50-n*25,keep['ridge']); return [p if r==q else s for r,s in enumerate(P)]
def lines_once(seed,sea,rg,j0,j1,mv,keep):         # the four lines as points (z, x), west to east: cheapest way between their two ends over a map of costs; they may turn back on themselves. rg: stretches of ranges they may follow, as points in blocks from the corner
	from sea import edt; from route import ways; c=COAST; n=len(sea); m=(1440-n)//2; x=grid(n,50)
	if not keep:                               # the map of costs, once
		r=rng(seed,14); d=np.minimum(edt(~sea),4000.); near=np.where(sea,c['sea']+c['shore']*(1-np.clip(d/c['off'],0,1))**1.5,c['land']); near=np.where(sea&(rift(seed,n)[0]>0),near*c['brk'],near)
		w1,w2=soft(r,1440,1440*50//2600),soft(r,1440,1440*50//1000); near=near*np.exp((c['wander'][0]*w1+c['wander'][1]*w2)[m:m+n,m:m+n]*np.where(sea,c['calm'],1)); on=np.zeros((n,n),bool); G=[]
		for i,v in enumerate(rg):
			g=np.r_[0,np.cumsum(np.hypot(*np.diff(v,axis=0).T))]; u=np.arange(0,g[-1],20); v=np.stack([np.interp(u,g,v[:,q]) for q in (0,1)],1); G.append(np.c_[v-n*25,np.full(len(v),i),np.arange(len(v))]); k=(v/50).astype(int); on[k[:,0],k[:,1]]=True
			for e in (v[0],v[-1]): d2=np.hypot(x[:,None]+n*25-e[0],x[None]+n*25-e[1]); near=np.where((d2<c['gate'][0])&~sea,np.minimum(near,c['gate'][1]),near)      # land between the end of a range and the coast
		keep['near']=np.where(on,c['range'],near); keep['ridge']=np.concatenate(G) if G else np.zeros((0,4))
	near=keep['near']; block=np.zeros((n,n),bool); block[:,:j0]=block[:,j1+1:]=True; zone=np.zeros((n,n),int); out=[]; S=[s[m:m+n]+v for s,v in zip(bandlines(seed),mv)]; need=lambda q: max(0,*(S[q][j]+c['apart']+700-S[q+1][j] for j in (j0,j1)))
	for _ in range(12):                        # moved lines push their neighbors, so they keep their distance at both ends
		for q in range(3): e=need(q); S[q]=S[q]-e/2; S[q+1]=S[q+1]+e/2
		S[0]=S[0]+max(0,-HZ+1800-min(S[0][j0],S[0][j1])); S[3]=S[3]-max(0,max(S[3][j0],S[3][j1])-HZ+1800)
	for q in range(3): S[q+1]=S[q+1]+need(q)
	for q,s in enumerate(S):
		b=block.copy(); a,z=(int(np.clip(round((s[j]-x[0])/50),1,n-2)) for j in (j0,j1))
		b[a,j0]=b[z,j1]=False; g=np.zeros((n,n),bool); g[z,j1]=True; end,_,prev,_=ways(near+((x[:,None]-s[None])/c['away'])**2,b,(a,j0),goal=g); p=[(z,j1)]
		if end is None: return None,None
		while p[-1]!=(a,j0): v=int(prev[p[-1]]); p.append((v//n,v%n))
		p=clean((np.array(p[::-1])+.5)*50-n*25,keep['ridge']); out.append(p)
		M=drawn(p,n); u=north_of(M); zone+=~u; block|=u|(edt(M,int(c['apart']/50)+1)<c['apart'])
	return out,zone
def even(p,step=20): l=np.r_[0,np.cumsum(np.hypot(*np.diff(p,axis=0).T))]; u=np.linspace(0,l[-1],max(2,int(l[-1]/step)+1)); return np.stack([np.interp(u,l,p[:,i]) for i in (0,1)],1)
def calm(p):                                  # smoothed, both ends stay where they are
	p=even(p)
	for _ in range(int((COAST['smooth']/20)**2*2)): p[1:-1]=(p[:-2]+2*p[1:-1]+p[2:])/4
	return p
def clean(p,ridge):                           # on a range the line is the ridge itself, point by point; between ranges it is smooth and starts and ends exactly on them
	if not len(ridge): return calm(p)
	near=[]; at=[]
	for q in p: d=np.hypot(ridge[:,0]-q[0],ridge[:,1]-q[1]); k=int(d.argmin()); at.append(k); near.append(d[k]<=45)
	near=np.array(near); at=np.array(at); out=[]; last=0; i=0
	while i<len(p):
		if not near[i]: i+=1; continue
		j=i; id_=ridge[at[i],2]
		while j+1<len(p) and (near[j+1] and ridge[at[j+1],2]==id_ or j+2<len(p) and near[j+2] and ridge[at[j+2],2]==id_): j+=1
		a,b=at[i],at[j]
		if ridge[b,2]==id_ and abs(b-a)*20>=COAST['hold']:
			s=ridge[a:b+1,:2] if b>=a else ridge[b:a+1,:2][::-1]; f=np.concatenate([out[-1][-1:] if out else p[:1],p[last+1:i],s[:1]])
			out.append(calm(f)); out.append(s); last=j
		i=j+1
	out.append(calm(np.concatenate([out[-1][-1:] if out else p[:1],p[last+1:]]))); return np.concatenate(out)
def zones(P,n,step):                          # which band a cell lies in, 0 = frozen to 4 = hot, exact on a grid of n x n cells of this size around 0, 0
	from PIL import ImageDraw; k=np.zeros((n,n),np.uint8); w=n*step/2
	for p in P: im=Image.new('1',(n,n)); q=[((b+w)/step-.5,(a+w)/step-.5) for a,b in p]; ImageDraw.Draw(im).polygon([(-9,q[0][1]),*q,(n+9,q[-1][1]),(n+9,n+9),(-9,n+9)],fill=1); k+=np.asarray(im)
	return k
def held(t,k): lo=np.array((-9,-.45,-.15,.2,.55))[k]+.004; hi=np.array((-.45,-.15,.2,.55,9))[k]-.004; return np.clip(t,lo,hi)      # temperature stays inside its band, so the bands change exactly on the lines
def drawn(p,n):                               # a line as cells, carried on straight to both sides of the grid
	i=np.clip(((p+n*25)/50).astype(int),0,n-1); M=np.zeros((n,n),bool); M[i[:,0],i[:,1]]=True; M[i[0,0],:i[0,1]+1]=True; M[i[-1,0],i[-1,1]:]=True; return M
def north_of(M): from links import label; L=label(~M); return L==L[0,0]
def shares(P,n):                              # share of the way north to south between the lines, by the distance to the two next ones
	from sea import edt; Ms=[drawn(p,n) for p in P]; U=np.array(LAT[0]); Z=np.broadcast_to(grid(n,50)[:,None],(n,n)); D=[np.maximum(Z+HZ-1000,0)]+[edt(M,200) for M in Ms]+[np.maximum(HZ-1000-Z,0)]; k=sum((~north_of(M)).astype(int) for M in Ms); u=np.zeros((n,n))
	for q in range(5): u=np.where(k==q,U[q]+(U[q+1]-U[q])*D[q]/np.maximum(D[q]+D[q+1],1),u)
	return u.astype(np.float32),k
def climate(seed,y,e,sea,i0,i1,j0,j1):        # share of the way north to south on the 50-block grid: four lines that look for the sea, breaks and mountain ranges
	from seeds16 import blur; n=len(y); h=y; f=e
	for _ in range(6): h=blur(h)
	for _ in range(4): f=blur(f)
	g=np.hypot(*np.gradient(f)); ch=(np.abs(f)<np.maximum(g*1.6,.02))&(h>108)&~sea; C=ranges(e,y,sea); L=climate_lines(seed,sea,[p for v in C for p in usable(v)],j0,j1); return shares(L,n)[0],ch,L,C
def seafloor(d,bd,seed,dist,opened,pieces):   # how deep a sea cell is, 1 = the deep sea starts; d: blocks to land; dist, opened, pieces: from pangea.py
	from seeds16 import blur; n=len(d); r=rng(seed,3); w1,w2=soft(r,n,n*50//2500),soft(r,n,n*50//700); s=d
	for _ in range(10): s=blur(s)
	core=opened((s*(1+.10*w1.clip(-2,2))>FAR)&(inside(grid(n,50),grid(n,50))+(w1*260+w2*110).clip(-700,500)>1500),ROUND); L=pieces(core); A=np.bincount(L.ravel())*.0025; A[0]=0; core=A[L]>=LEAST      # round pools at the points farthest from land
	o=dist(core); x=np.where(core,1+np.minimum(dist(~core),900)/650,np.maximum(np.minimum(d/(d+o+1),.97),np.minimum(d/1500,.85))); ring=np.interp(bd+(w1*230+w2*110+soft(r,n,n*50//5000)*160).clip(-650,300),(0,RING,1500),(2.2,1,.1)); ring=np.where(bd<=250,np.maximum(ring,1.05),np.minimum(ring,np.maximum(d/300,.0)))
	return np.where(bd<=0,2.4,np.maximum(x,ring)),core
def biome_classes(N):                         # the pack's own groups: 0 arid, 1 dry, 2 neither, 3 wet; 4 wetland: swamps and marshes among them
	B='kubejs/generation_scripts/worldgen/'; s=json.load(open(B+'season_types.json')); t=json.load(open(B+'biome_traits.json'))['biomes']; f=lambda q: 4 if any(k in q for k in ('swamp','marsh','bog')) else 0 if q in s['arid'] else 1 if q in s['dry'] or 'dry' in t.get(q,'').split() else 3 if 'wet' in t.get(q,'').split() or (q in s['tropical'] and 'peaks' not in q) else 2
	return np.array([f(q) for q in N])
RIV=dict(cost=(2,1.4,.8,.2,.15),many=(.8,1.1,2.1,10,11),end=(24,22,16,7,5))      # river rules by group: cost of a step, chance of a start, weight of an end (16 = neutral, more = avoided)
DRY=dict(least=.42,tries=((2,.6,24),(1.5,.9,20),(1.1,1.2,16),(.8,2,12),(.6,3,9)))      # a landmass with 3 km² of arid land or more: least km of river per km² there, and what is tried in turn for arid land until it has them (cost, chance of a start, weight of an end)
KNW=dict(far=2000,broken=.25,give_up=.15,crowd=650)      # knobs of route.py that go with them; keeps the total length about where it was (rtest.py)
GORGE=dict(cost=.13,reach=900,top=170,deep=60)      # jungle rivers: share of the usual cost of high ground, this far around the jungle too; wetter.py may go up to this height; how much deeper the open gorge is cut
def jungle(b,N):                              # 0 to 1: in and around jungle
	from seeds16 import blur; from links import morph
	m=np.array(['jungle' in q or 'rainforest' in q for q in N])[b]; m=morph(m.astype(np.float32),GORGE['reach'],np.maximum).clip(0,1)
	for _ in range(6): m=blur(m)
	return m
COLD=dict(drop=.2,dry=.3)                      # frozen and cold land: share of the side rivers with an end pond that go, share of the main rivers with one that dry up instead
def cold_ponds(r,tq,seed):
	r=dict(r); cv=r['curves']; kd=[k for _,k in r['rivers']]; g=rng(seed,8); n=len(tq); c=lambda p: tuple(np.clip((np.asarray(p)/50).astype(int),0,n-1)); dist=lambda p,o: np.hypot(*(o-p).T).min(); gone=set(); lost=[]
	for k,(v,t) in enumerate(zip(cv,kd)):
		if not len(v) or not t.endswith('pond') or tq[c(v[-1])]>=-.15: continue
		if t.startswith('arm') and g.random()<COLD['drop']: gone.add(k); lost.append(v[-1])
		elif not t.startswith('arm') and g.random()<COLD['dry']: kd[k]=t.replace('pond','dry'); lost.append(v[-1])
	while True:                                # what hangs on a dropped river only goes with it
		new=set()
		for k,(v,t) in enumerate(zip(cv,kd)):
			if k in gone or not len(v) or not (t.startswith('arm') or t=='river'): continue
			for p in ([v[0]] if t.startswith('arm') else [])+([v[-1]] if t.endswith('river') else []):
				if any(dist(p,cv[q])<150 for q in gone) and not any(q!=k and q not in gone and len(o) and dist(p,o)<150 for q,o in enumerate(cv)): new.add(k); lost.append(v[-1]); break
		if not new: break
		gone|=new
	keep=[k for k in range(len(cv)) if k not in gone]; L=np.array(lost).reshape(-1,2); r['curves']=[cv[k] for k in keep]; r['rivers']=[((),kd[k]) for k in keep]; r['ponds']=[p for p in r['ponds'] if p[3]<=0 or not len(L) or dist(np.array(((p[0]+.5)*50,(p[1]+.5)*50)),L)>60]; r['cut']=len(gone); return r
def ice(COL,tab,blue=(140,200,246),white=(250,252,254)):      # ice blue: ice and frozen by name, and frozen kinds without snow cover; snow white: every other biome with snow
	_,_,_,N=tab; d=json.load(open('kubejs/exported/biome_data.json')); fz=json.load(open('kubejs/generation_scripts/worldgen/season_types.json'))['frozen']; O=[]
	for q in N:
		if 'ocean' in q or 'river' in q or q not in COL or not (q in fz or d.get(q,{}).get('snows')): continue
		only=any(k in q for k in ('ice_','frozen','glacial')) or not d.get(q,{}).get('snows'); v=list(COL[q]); g=float(np.mean(v[1])); k=.86+.14*min(g/235,1) if only else 1; v[1]=np.array(blue if only else white,float)*k; COL[q]=tuple(v); O.append((q,only))
	return O
