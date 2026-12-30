# SPDX-License-Identifier: GPL-3.0-only
import os,json,numpy as np; from PIL import Image
ON=os.environ.get('BOUNDS')=='1'              # one clustered land mass in a wide ocean, inside a rectangular border; off unless asked for
HX,HZ=7500,20000; KEEP=500; BAND=1000         # half sides of the border; always sea this far in; then the band where land is pulled back
SIZE,LAND=1.4,.70                            # size of the continents (0.85 without the bounds) and how far they grow (0.68)
PART,GAP,NECK=.58,1100,1500                              # share of land before the pull, sea between landmasses, necks up to this width between two landmasses are cut
BACK=800                                      # some stretches of coast are held back up to about this much more
PULL=.9; TAIL=.04; RC=3500                   # strength at the end of the band, faint pull before it, rounding of the corners
FAR,ROUND,LEAST=880.,300,.5; RING=430         # deep pools in the center: distance to land, smallest half width, smallest size in km²; width of the deep sea along the border
OWN=.03; BEND=650; PULLM=.8; SIDE=5200; LEASTL,DEEPL=.14,4200      # share of today's noise (ragged edge of the bands only), height of the waves, pull of mountain chains, width of the cold and the warm band, least share of the land and least depth for frozen and hot
def grid(n,step): c=(np.arange(n)+.5)*step-n*step/2; return c
def inside(x,z):                              # blocks to the border, corners rounded; negative outside
	q=np.abs(z)[:,None]-(HZ-RC); p=np.abs(x)[None]-(HX-RC); return RC-np.hypot(np.maximum(q,0),np.maximum(p,0))-np.minimum(np.maximum(q,p),0)
def edge(x,z): return np.minimum(HZ-np.abs(z)[:,None],HX-np.abs(x)[None])
def soft(rng,n,cells): a=np.asarray(Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC)); return a/a.std()
def rng(seed,k): return np.random.default_rng((abs(seed)*5+k)%2**63)
def pull(seed,a,t,low):                       # what is added to the raw land number a (land where a>=t); low: smallest value allowed, below it lie the rare islands
	n0=len(a); n=max(n0,1440); W=n*50; x=grid(n0,50); r=rng(seed,1); d=inside(x,x); cut=slice((n-n0)//2,(n+n0)//2); m=soft(r,n,W//3000)*300+soft(r,n,W//1100)*150+soft(r,n,W//450)*60; back=np.clip(soft(r,n,W//6500)*.6+.15,0,1.5)*BACK; m,back=m[cut,cut],back[cut,cut]      # the bends are drawn for the largest grid, so smaller ones give the same coast
	u=np.clip((d-KEEP-np.clip(m-60,-700,700)-back)/BAND,0,1); p=PULL*(1-u)**1.5+TAIL*np.clip(1-(d-KEEP-BAND)/2000,0,1); b=np.where(p>0,np.maximum(a-p,low),a); hard=d<KEEP+60+np.clip(m,0,200)*.5
	return np.where(hard,low,b)-a
LAT=((0,.13,.29,.71,.87,1),(-.72,-.45,-.15,.2,.55,.86))      # share of the way north to south, temperature: the temperate middle is the widest band
def warmth(u): return np.interp(u,*LAT).astype(np.float32)
SPAN=1.6                                      # temperature from end to end, to turn bends into shares of the way
def limit(seed,n0):                           # land ends here at the latest: 500 blocks from the border, in bends of about 350 more
	n=1440; r=rng(seed,6); k=slice((n-n0)//2,(n+n0)//2); x=grid(n0,50); return edge(x,x)>=KEEP+np.clip(350+soft(r,n,32)*130+soft(r,n,72)*110+soft(r,n,150)*60,20,800)[k,k]
def climate(seed,y,e,sea,i0,i1,j0,j1):        # share of the way north to south on the 50-block grid: four smooth lines like sine waves, drawn a little to mountain chains, with a least share of land for frozen and hot
	from seeds16 import blur; n=len(y); h=y; f=e; x=grid(n,50); r=rng(seed,2)
	for _ in range(6): h=blur(h)
	for _ in range(4): f=blur(f)
	g=np.hypot(*np.gradient(f)); ch=(np.abs(f)<np.maximum(g*1.6,.02))&(h>108)&~sea; row=(~sea)[i0:i1,j0:j1].sum(1).cumsum()/(~sea)[i0:i1,j0:j1].sum(); at=lambda q: float(x[i0+min(int(np.searchsorted(row,q)),i1-i0-1)])
	fr=max(-HZ+1000+.13*(2*HZ-2000),at(LEASTL),at(.01)+DEEPL); ho=min(HZ-1000-.13*(2*HZ-2000),at(1-LEASTL),at(.99)-DEEPL); ph=r.uniform(0,2*np.pi,4); w1,w2=r.uniform(12000,17000),r.uniform(6500,9000); L=[]
	for k,b in enumerate((fr,fr+SIDE,ho-SIDE,ho)):
		s=b+BEND*(np.sin(2*np.pi*x/w1+ph[0]+(k>1)*ph[2]+.35*k)+.4*np.sin(2*np.pi*x/w2+ph[1]+(k>1)*ph[3]+.5*k)); dz=x[:,None]-s[None]; w=ch*np.exp(-(dz/900)**2); p=np.clip((w*dz).sum(0)/(w.sum(0)+3),-900,900); q=np.exp(-.5*(np.arange(-60,61)*50/1100)**2); L.append(s+PULLM*np.convolve(p,q/q.sum(),'same'))
	E=np.stack([np.full(n,-HZ+1000.),*L,np.full(n,HZ-1000.)]); U=np.array(LAT[0]); u=np.zeros((n,n)); Z=x[:,None]
	for k in range(5): u=np.where(Z>=E[k],U[k]+(U[k+1]-U[k])*np.clip((Z-E[k])/np.maximum(E[k+1]-E[k],500),0,1),u)
	return u.astype(np.float32),ch,L
def seafloor(d,bd,seed,dist,opened,pieces):   # how deep a sea cell is, 1 = the deep sea starts; d: blocks to land; dist, opened, pieces: from pangea.py
	from seeds16 import blur; n=len(d); r=rng(seed,3); w1,w2=soft(r,n,n*50//2500),soft(r,n,n*50//700); s=d
	for _ in range(10): s=blur(s)
	core=opened((s*(1+.10*w1.clip(-2,2))>FAR)&(inside(grid(n,50),grid(n,50))+(w1*260+w2*110).clip(-700,500)>1500),ROUND); L=pieces(core); A=np.bincount(L.ravel())*.0025; A[0]=0; core=A[L]>=LEAST      # round pools at the points farthest from land
	o=dist(core); x=np.where(core,1+np.minimum(dist(~core),900)/650,np.maximum(np.minimum(d/(d+o+1),.97),np.minimum(d/1500,.85))); ring=np.interp(bd+(w1*230+w2*110+soft(r,n,n*50//5000)*160).clip(-650,300),(0,RING,1500),(2.2,1,.1)); ring=np.where(bd<=250,np.maximum(ring,1.05),np.minimum(ring,np.maximum(d/300,.0)))
	return np.where(bd<=0,2.4,np.maximum(x,ring)),core
def biome_classes(N):                         # the pack's own groups: 0 arid, 1 dry, 2 neither, 3 wet; 4 wetland: swamps and marshes among them
	B='kubejs/generation_scripts/worldgen/'; s=json.load(open(B+'season_types.json')); t=json.load(open(B+'biome_traits.json'))['biomes']; f=lambda q: 4 if any(k in q for k in ('swamp','marsh','bog')) else 0 if q in s['arid'] else 1 if q in s['dry'] or 'dry' in t.get(q,'').split() else 3 if 'wet' in t.get(q,'').split() or (q in s['tropical'] and 'peaks' not in q) else 2
	return np.array([f(q) for q in N])
RIV=dict(cost=(5,1.6,.8,.2,.15),many=(.1,.65,1.3,7,9),end=(64,24,16,7,5))      # river rules by group: cost of a step, chance of a start, weight of an end (16 = neutral, more = avoided)
KNW=dict(far=2000,broken=.25,give_up=.15,crowd=650)      # knobs of route.py that go with them; keeps the total length about where it was (rtest.py)
def ice(COL,tab,blue=(140,200,246),white=(250,252,254)):      # ice blue: biomes placed (almost) only in the frozen climate; snow white: the other biomes with snow all year, like peaks and slopes
	E,_,I,N=tab; d=json.load(open('kubejs/exported/biome_data.json')); fz=json.load(open('kubejs/generation_scripts/worldgen/season_types.json'))['frozen']; O=[]
	for i,q in enumerate(N):
		if 'ocean' in q or 'river' in q or q not in COL or not (q in fz or d.get(q,{}).get('snows')): continue
		only=(np.minimum(E[I==i][:,0,1],1e4)<=-4400).mean()>=.75; v=list(COL[q]); g=float(np.mean(v[1])); k=.86+.14*min(g/235,1) if only else 1; v[1]=np.array(blue if only else white,float)*k; COL[q]=tuple(v); O.append((q,only))
	return O
