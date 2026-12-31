# SPDX-License-Identifier: GPL-3.0-only
from areas import *; import heapq               # which biome lies where: families in provinces per climate band, height decides the part of the family, tree line and snow line, patches, swamp blobs, volcanoes, islands
NB=[n.split(':')[1] for n in K.table()[3]]; IX={n:i for i,n in enumerate(NB)}; NO=255
GAP=(650,1400)                                 # distance between the middles of two areas (one area = one biome per height tier)
# height where the high part of a family starts, the tree line, the snow line (frozen: the summits; warm, hot: bare tops)
LINES=((126,185,185),(114,156,175),(114,156,206),(116,186,999),(112,150,999))
FAMILY=(dict(Snowy=.74,Ice=.26),dict(Forest=.60,Plains=.40),dict(Forest=.62,Plains=.38),dict(Jungle=.5,Savanna=.5),dict(Sand=.5,Red=.25,Terra=.25))
def W(s): v=s.split(); return {IX[a]:float(b) for a,b in zip(v[::2],v[1::2])}
POOL={(0,'Snowy','low'):W('snowy_plains 2.05 cold_shrubland 1.9 wintry_lowlands .4 snowy_taiga 2.7 siberian_taiga 2 wintry_forest .8'),(0,'Snowy','high'):W('alpine_grove .9 grove .5 windswept_hills .3 windswept_gravelly_hills .3 snowy_slopes .4 snowy_taiga .5 snowy_plains .4'),
(0,'Ice','low'):W('ice_marsh 1.7 ice_spikes .6 glacial_chasm .5'),(0,'Ice','high'):W('frozen_cliffs .8 glacial_chasm .4 snowy_badlands .5 snowy_slopes .3'),(0,'','bare'):W('frozen_peaks .5 snowy_slopes .3 scarlet_mountains .25 emerald_peaks .12'),
(1,'Forest','low'):W('taiga 1.9 old_growth_spruce_taiga .7 old_growth_pine_taiga .7 forest .4 lush_valley .5'),(1,'Forest','high'):W('forested_highlands 1.4 cloud_forest .6 windswept_forest .4 siberian_grove .25 snowy_maple_forest .25 grove .2'),
(1,'Plains','low'):W('plains .9 steppe .6 rocky_shrubland .5 yosemite_lowlands .5 gravel_desert .5'),(1,'Plains','high'):W('shield 1.2 alpine_highlands .4 temperate_highlands .3 meadow .4 windswept_gravelly_hills .2'),
(1,'','bare'):W('rocky_mountains .7 stony_spires .25 yosemite_cliffs .25 windswept_hills .35 windswept_spires .3 snowy_shield .3 meadow .3'),(1,'','snow'):W('frozen_peaks .7 jagged_peaks .7 snowy_slopes .5 rocky_mountains .15 scarlet_mountains .2 emerald_peaks .12'),
(2,'Forest','low'):W('forest 2.6 dark_forest 1.2 birch_forest .5 old_growth_birch_forest .4 old_growth_spruce_taiga .9 old_growth_pine_taiga .8 taiga .3'),(2,'Forest','high'):W('forested_highlands .7 windswept_forest .3 haze_mountain .55 birch_taiga .3'),
(2,'Plains','low'):W('plains 1.5 steppe .7 yosemite_lowlands .7'),(2,'Plains','high'):W('highlands .6 temperate_highlands .5 alpine_highlands .7 meadow .5'),
(2,'','bare'):W('rocky_mountains .9 stony_spires .3 yosemite_cliffs .3 meadow .15'),(2,'','snow'):W('jagged_peaks 1'),
(3,'Jungle','low'):W('jungle 1.8 sparse_jungle 1.3 bamboo_jungle .7 tropical_jungle .7'),(3,'Jungle','high'):W('rocky_jungle .6 jungle_mountains .6'),
(3,'Savanna','low'):W('savanna 1.8 brushland 1.2 arid_highlands .8 hot_shrubland .65 shrubland .5'),(3,'Savanna','high'):W('savanna_slopes .4 savanna_plateau .4 ashen_savanna .25 windswept_savanna .3 fractured_savanna .3'),(3,'','bare'):W('stony_peaks .77 granite_cliffs .36 stony_spires .23'),
(4,'Sand','low'):W('desert 2.5 lush_desert 2.2 desert_spires 1 sandstone_valley 1'),(4,'Sand','high'):W('desert .9 desert_canyon 1.1 sandstone_valley .5'),(4,'Sand','bare'):W('granite_cliffs .4 desert_canyon .4 desert .3'),
(4,'Red','low'):W('ancient_sands 2.2 badlands .8'),(4,'Red','high'):W('ancient_sands 2.2 badlands .8'),(4,'Red','bare'):W('ancient_sands 1 badlands 1'),
(4,'Terra','low'):W('eroded_badlands 1.1 badlands .8 white_mesa .7 savanna_badlands .4 bryce_canyon .4'),(4,'Terra','high'):W('badlands 1.2 bryce_canyon .5 eroded_badlands .6 wooded_badlands .2'),(4,'Terra','bare'):W('wooded_badlands .6 painted_mountains 1 badlands .7')}
NORTHERN=[IX[n] for n in ('wintry_forest','snowy_badlands')]; NPEAK=[IX[n] for n in ('scarlet_mountains','emerald_peaks')]      # only in the northernmost fifth of the frozen land; the northernmost summits of a band
FLOWER={1:('moonlight_valley .5 blooming_plateau .2 blooming_valley .2','moonlight_grove 1.5 lavender_forest 1'),2:('lavender_valley .5 sunflower_plains .4 blooming_plateau .3 sakura_valley .3 blooming_valley .3','sakura_grove 1 flower_forest .6'),3:('amethyst_rainforest 1 amethyst_canyon .6',)*2}      # open, wooded
FL=dict(share={1:.03,2:.095,3:.095},size=(450,950),apart=1250,blob=2.6); CLEAR=dict(share=.013,size=(150,300),apart=700); OASIS=dict(share=.035,size=(200,420),apart=1000)      # share of the band; blocks across; blob: km²
SWAMP=dict(km2={3:(2.,2.9),2:(1.5,2.2)},warm=2,temperate=(2,3),apart=2800,floor=62.6,keep=.12); YELLOW=dict(km2=(.7,1.1),apart=3500); CONE=dict(rim=(120,160),foot=(330,430),up=(45,75),deep=(20,60)); STRETCH=(1,1.5); STRIP=dict(share=.40,up=(13,7),patch=(.3,.45),most=4)      # part of the jungle coast; blocks above the sea; thick patches: km², how many
SMALL=dict(red_oasis=(.16,(500,900),1400))      # small patches of their own: share of the red sand land; blocks across; apart
SIDE={-4580275824698940846:{3:('Jungle','Savanna')}}      # wishes for one seed: band -> its two families, the first in the east, the second in the west
SHORE=(dict(snowy_beach=.85),dict(gravel_beach=.38,beach=.4),dict(gravel_beach=.27,beach=.58),dict(gravel_beach=.24,beach=.6),dict(beach=.4)); CLIFF=({},dict(white_cliffs=.28),dict(white_cliffs=.16,stony_shore=.3),{},{})      # parts of the low and of the high coast per climate band
def low_(a,k=3):
	for _ in range(k): a=blur(a)
	return a
def grow(start,n,cost,ok):                     # the n cells that are cheapest to reach from start
	h,w=ok.shape; H=[(0.,start)]; seen=set(); out=[]; best={start:0.}
	while H and len(out)<n:
		d,c=heapq.heappop(H)
		if c in seen: continue
		seen.add(c); out.append(c)
		for a,b,l in ((1,0,1),(-1,0,1),(0,1,1),(0,-1,1),(1,1,1.42),(1,-1,1.42),(-1,1,1.42),(-1,-1,1.42)):
			q=(c[0]+a,c[1]+b)
			if 0<=q[0]<h and 0<=q[1]<w and ok[q] and q not in seen:
				e=d+l*float(cost[q])
				if e<best.get(q,1e18): best[q]=e; heapq.heappush(H,(e,q))
	return tuple(np.array(out).T)
def provinces(r,seed,mask,cost,shares,gap=3000,least=1700,want=7,east=None):      # land of one band in provinces: number of the family for every cell; east: for each family 1 (east), -1 (west) or 0
	m_=len(shares); t=np.array(shares)/sum(shares); A=mask.sum()*4e-4; g=np.clip(1000*np.sqrt(A/want)*.85,least,gap)/GS; S=[]; h,w=mask.shape
	for v in steady(seed,26,mask,.15):
		i,j=divmod(int(v),w)
		if all((i-a)**2+(j-b)**2>=g*g for a,b in S): S.append((i,j))
	if not S: return np.zeros(mask.shape,int)
	P=owners(np.where(mask,cost,400),np.array([i*w+j for i,j in S])); m=len(S); size=np.bincount(P[mask],minlength=m).astype(float); size/=size.sum(); best=None; x=np.zeros(m)
	if east is not None: x=np.bincount(P[mask],np.nonzero(mask)[1],m)/np.maximum(np.bincount(P[mask],minlength=m),1); mid=np.average(x,weights=size); x=(x-mid)/np.abs(x-mid).max(); east=np.array(east)
	bad=lambda f: np.abs(np.bincount(f,size,m_)-t).sum()-(0 if east is None else .9*(size*x*east[f]).sum())
	for _ in range(60):
		f=r.integers(0,m_,m); c=bad(f); go=True
		while go:
			go=False
			for a in r.permutation(m):
				for v in range(m_):
					o=f[a]; f[a]=v; d=bad(f)
					if d<c-1e-9: c=d; go=True
					else: f[a]=o
		if best is None or c<best[0]: best=(c,f.copy())
	return best[1][P]
def fill(ids,size,pool,only=None):             # one biome per unit so that every biome comes near its share; large units first. only: biome -> units it may take
	names=list(pool); w=np.array([pool[n] for n in names]); want=w/w.sum()*size.sum(); have=np.zeros(len(names)); out=np.zeros(len(ids),int); o=np.argsort(-size)
	can=np.ones((len(ids),len(names)),bool)
	if only:
		for k,n in enumerate(names):
			if n in only: can[:,k]=only[n]
	for u in o: v=np.where(can[u],want-have,-1e18); k=int(v.argmax()); out[u]=k; have[k]+=size[u]
	for k in np.argsort(want):                 # a biome without land takes the unit that fits it best from one that has several
		if have[k]>0: continue
		c=[u for u in range(len(ids)) if can[u,k] and (out==out[u]).sum()>1]
		if c: u=min(c,key=lambda u: abs(size[u]-want[k])); have[out[u]]-=size[u]; out[u]=k; have[k]+=size[u]
	return np.array([names[k] for k in out],int)
def pieces(L): from survey import label2; return label2(L)
class Plan:
	def __init__(self,seed,land,y,Z,A,z0,x0):
		self.seed=seed; self.land=land.copy(); self.Z=Z; self.z0,self.x0=z0,x0; self.h,self.w=h,w=land.shape; self.y=y.astype(np.float32).copy(); self.y0=y.astype(np.float32).copy(); r=self.r=B.rng(seed,21); n=max(h,w); self.s=lambda b: np.clip(B.soft(self.r,n,max(3,n*GS//b))[:h,:w],-2.2,2.2); self.own=A.own; self.cost=A.cost; self.wall=A.rg|A.ln; self.ln=A.ln; self.zz=(z0+(np.arange(h)+.5)*GS)[:,None]*np.ones((1,w)); self.xx=(x0+(np.arange(w)+.5)*GS)[None]*np.ones((h,1)); self.info=[]
		self.most(); self.bd=np.minimum(B.HZ-np.abs(self.zz),B.HX-np.abs(self.xx)); self.bio=np.full((h,w),NO,np.uint8); self.keep=np.zeros((h,w),bool); self.sky=np.zeros((h,w),np.uint8); self.ys=low_(np.where(land,self.y,62),3); self.dsea=self.far(~land); self.km=land.sum()*4e-4
		q=pieces(self.land.astype(int)); a=np.bincount(q.ravel())*4e-4; self.main=self.land&(a[q]>=4)      # blobs only start on land of 4 km² or more
		self.families(); self.tiers(); self.swamps(); self.base(); self.stretch(); self.patches(); self.coast(); self.land0=self.land.copy(); self.islets(); self.skies(); self.dunes(); self.tidy(); self.ensure()
	def most(self):                            # the cold band gets the largest share of mountains (from y 150): its heights above the sea are stretched until it leads by 2 %
		s=lambda y,q: ((y>=150)&self.land&(self.Z==q)).sum()/max(1,(self.land&(self.Z==q)).sum()); goal=max(s(self.y,q) for q in (0,2,3,4))+.02; k=low_((self.Z==1).astype(np.float32),25); k=np.where(self.Z==1,np.clip(k*2-.6,0,1),0); g=1.
		for g in np.arange(1,1.61,.03):
			v=self.y+k*(g-1)*np.maximum(self.y-66,0); v=np.where(v>240,240+(v-240)*.45,v)
			if s(v,1)>=goal: break
		self.y=np.where(self.land&(g>1),np.maximum(v,np.minimum(self.y,v)),self.y).astype(np.float32); self.info.append(('cold heights x',round(float(g),2)))
	def far(self,m): d=edt(m[::2,::2],110)*(GS*2/STEP); return np.repeat(np.repeat(d,2,0),2,1)[:self.h,:self.w]      # blocks to the nearest marked cell
	def families(self):
		self.fam=np.zeros((self.h,self.w),np.int8)
		for q in range(5):
			m=self.land&(self.Z==q)
			if m.sum()<50: continue
			f=provinces(self.r,self.seed,m,self.cost,list(FAMILY[q].values())); w=SIDE.get(self.seed,{}).get(q)
			if w: f=provinces(B.rng(self.seed,36),self.seed,m,self.cost,list(FAMILY[q].values()),east=[(n==w[0])*1-(n==w[1]) for n in FAMILY[q]])
			u=self.own[m]; k=len(FAMILY[q]); H=np.zeros((self.own.max()+1,k)); np.add.at(H,(u,f[m]),1); self.fam[m]=H.argmax(1)[u]      # whole areas
	def tiers(self):                           # 0 low, 1 high, 2 above the tree line, 3 above the snow line
		wob=4*self.s(500)+3*self.s(180); v=self.ys+wob; L=np.array(LINES)[self.Z]; self.tier=((v>=L[...,0]).astype(np.int8)+(v>=L[...,1])+(v>=L[...,2])); self.tier[self.Z==0]=np.minimum(self.tier[self.Z==0],2); self.v=v
	def site(self,score,ok,apart=0,old=()):    # best cell
		q=np.where(ok,score,-1e9)
		for i,j in old: q[(self.zz-self.zz[i,j])**2+(self.xx-self.xx[i,j])**2<apart**2]=-1e9
		k=int(q.argmax()); return None if q.flat[k]<-1e8 else divmod(k,self.w)
	def drawn(self,chance,ok,apart=0,old=()):  # a random cell, by its chance
		q=np.where(ok,chance,0).astype(np.float64)
		for i,j in old: q[(self.zz-self.zz[i,j])**2+(self.xx-self.xx[i,j])**2<apart**2]=0
		c=np.cumsum(q.ravel()); return None if c[-1]<=0 else divmod(int(np.searchsorted(c,self.r.random()*c[-1],side='right')),self.w)
	def paint(self,c,name): self.bio[c]=IX[name] if isinstance(name,str) else name; self.keep[c]=True
	def swamps(self):                          # two blobs of mangrove in the warm band, two or three of swamp with orchid swamp in the temperate one; low ground, better at a coast
		old=self.r; q=[3]+([1,2] if old.random()<.5 else [int(old.choice((1,2)))])      # the draws of the sixth round, so that the other biomes stay where they were
		for v in q: self.s(3000); old.uniform(); self.s(500); self.s(180); v!=3 and self.s(650)
		r=self.r=B.rng(self.seed,31); sm=low_(self.ys,14); L=[]; near=np.clip(1-self.dsea/900,0,1); todo=[3,2]*2+[2]*(int(r.integers(SWAMP['temperate'][0],SWAMP['temperate'][1]+1))-2); free=self.main&~self.wall; self.swamp=np.zeros((self.h,self.w),bool)
		for q in todo:
			ok=free&(self.Z==q)&(self.dsea>120)&(self.bd>800); p=self.site(-np.maximum(sm-66,0)/9+2.2*near+.7*self.s(3000),ok,SWAMP['apart'],L)
			if p is None: continue
			n=int(r.uniform(*SWAMP['km2'][q])/4e-4); c=grow(p,n,np.exp(.5*self.s(500)+.3*self.s(180))*(1+np.maximum(self.ys-70,0)/7)*(1.5-.8*near),free&(self.Z==q)); L.append(p); self.swamp[c]=True
			if q==3: self.paint(c,'mangrove_swamp')
			else: mix=self.s(650); a=np.quantile(mix[c],.58); self.paint(c,'swamp'); o=mix[c]>a; self.paint((c[0][o],c[1][o]),'orchid_swamp')
			self.info.append(('swamp','FCTWH'[q],round(len(c[0])*4e-4,2),'coast' if self.dsea[c].min()<60 else 'inland',tuple(int(v) for v in (self.xx[p],self.zz[p]))))
		self.r=old; k=low_(self.swamp.astype(np.float32),5); k=np.where(self.land,k,0); t=SWAMP['floor']+SWAMP['keep']*np.maximum(self.y-62,0); self.y=np.where((self.y>=62),np.maximum(self.y*(1-k)+np.minimum(t,self.y)*k,62.1),self.y).astype(np.float32)      # the ground sinks to about sea level
	def base(self):
		r=self.r; big=self.land&~self.keep; un=self.own.astype(np.int64)*100+self.Z*10+self.tier; cold=np.quantile(self.zz[self.land&(self.Z==0)],.2) if (self.land&(self.Z==0)).any() else -1e9; T=('low','high','bare','snow')
		for q in range(5):
			names=list(FAMILY[q])
			for t in range(4):
				for f in range(-1,len(names)):
					key=(q,names[f] if f>=0 else '',T[t])
					if key not in POOL: continue
					m=big&(self.Z==q)&(self.tier==t)&((self.fam==f) if f>=0 else True)
					if not m.any(): continue
					ids,inv,size=np.unique(un[m],return_inverse=True,return_counts=True); z=np.bincount(inv,self.zz[m])/size; only={n:z<=cold for n in NORTHERN}
					if any(n in POOL[key] for n in NPEAK):
						o=np.argsort(z); k=size[o].cumsum()<=max(.4*size.sum(),size[o[0]]); s=np.zeros(len(z),bool); s[o[k]]=True; only.update({n:s for n in NPEAK})
					self.bio[m]=fill(ids,size.astype(float),POOL[key],only)[inv]
	def stretch(self):                         # terracotta mesas: 1 to 1.5 times their height above the sea, changing slowly from place to place
		t=np.isin(self.bio,[IX[n] for n in ('badlands','eroded_badlands','wooded_badlands')])&self.land; k=low_(t.astype(np.float32),8); a,b=STRETCH; self.f=a+(b-a)*np.clip(.5+.45*self.s(2600)+.12*self.s(900),0,1); u=np.clip((self.y-76)/20,0,1); v=self.y+k*u*u*(3-2*u)*(self.f-1)*(self.y-62); self.y=np.where((k>0)&(v>230),np.maximum(230+(v-230)*.45,np.minimum(self.y,v)),v).astype(np.float32); self.mesa=t      # tops flatten above y 230, so they stay under the world height
	def sprinkle(self,ok,km2,size,apart,name,note):          # many small patches; name: function of the start cell -> biome
		r=self.r; got=0.; S=[]; rough=np.exp(.55*self.s(260)); g=(apart/GS)**2; k=0
		for v in steady(self.seed,27,ok,.2):
			if got>=km2: break
			p=divmod(int(v),self.w)
			if self.keep[p] or any((p[0]-a)**2+(p[1]-b)**2<g for a,b in S): continue
			d=r.uniform(*size)/GS; c=grow(p,int(np.pi*d*d/4),rough,ok&~self.keep)
			if len(c[0])<40: continue
			S.append(p); self.paint(c,name(p)); got+=len(c[0])*4e-4; k+=1
		self.info.append((note,k,round(got,2)))
	def big_flower(self,q,km2):                # one large blob of all flower biomes of a band
		r=self.r; two=[W(v) for v in FLOWER[q]]; ok=self.main&(self.Z==q)&(self.tier==0)&~self.keep&~self.wall&((self.fam==0) if q==3 else True); g=pieces(ok.astype(int)); v=np.bincount(g.ravel(),weights=ok.ravel())*4e-4; room=ok&(v[g]>=min(1.2*km2,v.max()))      # only where the whole blob fits
		p=self.site(self.s(2500)+low_(ok.astype(np.float32),25)*3,room&(self.dsea>(500 if q==2 else 250)))
		if p is None: return 0
		c=grow(p,int(km2/4e-4),np.exp(.5*self.s(500)+.3*self.s(180)),ok); m=np.zeros(ok.shape,bool); m[c]=True; S=[]
		for v in r.permutation(len(c[0])):
			a=(int(c[0][v]),int(c[1][v]))
			if all((a[0]-x)**2+(a[1]-y)**2>=(300/GS)**2 for x,y in S): S.append(a)
		o=owners(np.where(m,np.exp(.6*self.s(260)),400),np.array([a*self.w+b for a,b in S])); al={**two[0],**two[1]}; al={n:.5+.5*v for n,v in al.items()}; hv={}; T=[]
		for _ in S: n=max(al,key=lambda n: al[n]/(1+hv.get(n,0))+r.random()*1e-3); hv[n]=hv.get(n,0)+1; T.append(n)
		self.bio[m]=np.array(T)[o[m]]; self.keep|=m; self.info.append(('flower blob','FCTWH'[q],round(m.sum()*4e-4,2),len(hv),tuple(int(v) for v in (self.xx[p],self.zz[p])))); return m.sum()*4e-4
	def patches(self):
		r=self.r; have={}
		def pick(w):                            # the one that is farthest behind its share
			n=max(w,key=lambda n: w[n]/(1+have.get(n,0))+r.random()*1e-3); have[n]=have.get(n,0)+1; return n
		km=lambda q: (self.land&(self.Z==q)).sum()*4e-4
		blob={}
		for q in (2,3):
			blob[q]=self.big_flower(q,min(FL['blob'],.45*FL['share'][q]*km(q)))
		for q in (1,2,3):
			two=[W(v) for v in FLOWER[q]]; left=FL['share'][q]*km(q)-blob.get(q,0); fo=self.fam==0; base=self.land&(self.Z==q)&(self.tier==0)&~self.wall&(fo if q==3 else True)      # in the warm band only in the jungle
			self.sprinkle(base&~self.keep,left,FL['size'],FL['apart'],lambda p: pick(two[1] if fo[p] else two[0]),f"flower patches {'FCTWH'[q]}")
			if q<3: self.sprinkle(self.land&(self.Z==q)&fo&(self.tier<=1)&~self.wall&~self.keep,CLEAR['share']*km(q),CLEAR['size'],CLEAR['apart'],lambda p: 'shield_clearing' if q==1 else 'valley_clearing',f"clearings {'FCTWH'[q]}")
		self.sprinkle(self.land&(self.Z==4)&(self.fam==0)&(self.tier==0)&~self.keep,OASIS['share']*km(4),OASIS['size'],OASIS['apart'],lambda p:'desert_oasis','oases')
		self.r,old=B.rng(self.seed,35),self.r; red=self.land&(self.Z==4)&(self.fam==1)      # small patches of their own
		u,size,apart=SMALL['red_oasis']; self.sprinkle(red&(self.tier<2)&~self.keep,u*red.sum()*4e-4,size,apart,lambda p:'red_oasis','red oasis')
		self.r=old
		k=int(r.integers(1,4)); L=[]; ok=self.land&(self.Z==1)&~self.keep&~self.ln&(self.bd>900); hi=low_(self.ys,6)      # yellowstone around a caldera, in the mountains of the cold band
		for _ in range(k):
			p=self.site(np.minimum(hi,190)+9*self.s(2500),ok&(self.dsea>400)&~self.keep,YELLOW['apart'],L)
			if p is None: break
			L.append(p); c=grow(p,int(r.uniform(*YELLOW['km2'])/4e-4),np.exp(.4*self.s(300))*(1+np.maximum(118-self.ys,0)/12),ok&~self.keep); self.paint(c,'yellowstone'); m=np.zeros(ok.shape,bool); m[c]=True; d=int(np.pi*(r.uniform(260,380)/GS/2)**2); a=grow(p,d,np.exp(.3*self.s(260)),m); self.paint(a,'caldera'); b=np.zeros(ok.shape,np.float32); b[a]=1; b=low_(b,3); self.y-=b*22
			for _ in range(int(r.integers(2,5))):
				f=m&(((self.zz-self.zz[p])**2+(self.xx-self.xx[p])**2)>330**2)
				if not f.any(): break
				v=divmod(int(r.choice(np.flatnonzero(f))),self.w); a=grow(v,int(np.pi*(r.uniform(70,130)/GS/2)**2)+1,np.ones(ok.shape),m); self.paint(a,'caldera'); b=np.zeros(ok.shape,np.float32); b[a]=1; self.y-=low_(b,2)*10
			self.info.append(('yellowstone',round(len(c[0])*4e-4,2),int(self.y0[p]),tuple(int(v) for v in (self.xx[p],self.zz[p]))))
	def strips(self):                          # a thin strip of basalt cliffs at the water, mostly 20 blocks wide, along part of the jungle coast; low cliffs, the ground behind stays
		self.r=B.rng(self.seed,33); d=edt(~self.land,40)*(GS/STEP); hem=self.land&(self.Z==3)&(self.fam==0)&~self.swamp&(self.bio!=IX['volcanic_crater'])&~self.ln; shore=hem&(d<=30); m=np.zeros(hem.shape,bool)
		if shore.any(): v=self.s(1500)+.35*self.s(500); m=hem&(d<=np.where(self.s(320)>1,41,21))&(v>=np.quantile(v[shore],1-STRIP['share']))
		q=pieces((low_(m.astype(np.float32),1)>0).astype(int)); m&=np.bincount(q.ravel(),weights=m.ravel())[q]>=12; self.paint(m,'basalt_cliffs'); self.strip=m
		top=62+STRIP['up'][0]+STRIP['up'][1]*np.clip(self.s(400)+.5*self.s(150),-1,1); self.y=np.where(m,np.maximum(self.y,top),self.y).astype(np.float32)
		self.info.append(('basalt strips',len(np.unique(q[m])),round(m.sum()*4e-4,2),'share of the jungle coast',round(float((m&(d<=21)).sum()/max((hem&(d<=21)).sum(),1)),2),'coast km',round((hem&(d<=21)).sum()*GS/1e3,1),'y',[int(v) for v in np.percentile(self.y[m],(10,50,90))] if m.any() else []))
	def coast(self):
		self.strips(); self.r=r=B.rng(self.seed,32); d=self.dsea; L=[]; got=0      # few thick basalt patches that the thin strips run into
		near=low_(self.strip.astype(np.float32),12); near/=max(near.max(),1e-6); ok=self.land&(self.Z==3)&(self.fam==0)&(d<=420)&~self.swamp&~self.ln
		for _ in range(STRIP['most']):
			if got>=.0034*self.km: break
			p=self.site(np.minimum(self.ys,130)/30+5*near+.6*self.s(1500),ok&(~self.keep|self.strip),1900,L)
			if p is None: break
			L.append(p); c=grow(p,int(r.uniform(*STRIP['patch'])/4e-4),np.exp(.4*self.s(260))*(1+d/220),ok&(~self.keep|self.strip))
			if len(c[0])<200: continue
			self.paint(c,'basalt_cliffs'); got+=len(c[0])*4e-4
		self.info.append(('basalt patches',len(L),round(got,2))); self.shores()
	def shores(self):                          # beaches on the low coast, white cliffs and stony shore on the high one; what is left is the land behind
		self.r=B.rng(self.seed,34); d=edt(~self.land,40)*(GS/STEP); free=self.land&~self.keep&~self.ln&(low_(self.strip.astype(np.float32),7)<1e-6); v=self.s(1200)+.35*self.s(400); wide=np.clip(95+25*self.s(300),50,140); low=self.y<84+3*self.s(400); done=np.zeros(free.shape,bool); y0=self.y.copy()
		for part,where,deep in ((SHORE,low,wide),(CLIFF,(self.ys>=78)&(self.ys<170),wide-15)):
			for q in range(5):
				m=free&~done&(self.Z==q)&where; e=m&(d<=30); all_=(free&(self.Z==q)&(d<=30)).sum()
				if e.sum()<50: continue
				a=0.
				for n,u in part[q].items():        # each kind takes its own stretch of the noise, so kinds lie side by side
					lo,hi=np.quantile(v[e],(a,min(a+u,1))); a+=u; c=m&(d<=deep)&(v>=lo)&(v<hi); k=pieces(c.astype(int)); c&=np.bincount(k.ravel())[k]>=14; done|=c; self.paint(c,n)
					if part is SHORE: self.y=np.where(c,np.minimum(self.y,63+d/10),self.y).astype(np.float32)
					elif n=='white_cliffs': self.y=np.where(c,np.maximum(self.y,86+7*np.clip(self.s(350),-1,1)),self.y).astype(np.float32)
					self.info.append(('shore',n,'FCTWH'[q],'km2',round(c.sum()*4e-4,2),'of the coast',round(float((c&e).sum()/max(all_,1)),2)))
	def cone(self,p,top,m,wide):               # the volcano: foot, ring of peaks, crater; wide: blocks from its middle to the coast
		r=self.r; z,x=self.zz[p],self.xx[p]; d=np.hypot(self.zz-z,self.xx-x)*(1+.08*self.s(260)); R=min(r.uniform(*CONE['rim']),.62*max(wide,150)); F=R*2.6; dp=r.uniform(*CONE['deep']); u=np.clip((F-d)/(F-R),0,1); v=np.clip(d/R,0,1); self.y=np.where(m,np.where(d<R,top-dp*(1-v**2.2),np.maximum(self.y,self.y+(top-self.y)*u*u*(3-2*u))),self.y).astype(np.float32); c=(d<R*1.08)&m; self.bio[c]=IX['volcanic_crater']; self.info.append(('volcano rim',round(top),'crater deep',round(dp),'crater across',round(2*R)))
	def rise(self,m,top,flat=.0):              # an island of the land noise gets a higher middle; its coast stays
		d=self.far(~m); d=low_(np.where(m,d,0),2); u=np.clip(d/max(d.max(),1)/(1-flat),0,1); self.y=np.where(m,np.maximum(self.y,63+(top-63)*u**.9),self.y).astype(np.float32); return float(d.max())
	def islets(self):                          # the small islands of the land noise: special biomes where one fits, otherwise a rare one of their band
		r=self.r; L=pieces(self.land.astype(int)); A=np.bincount(L.ravel(),minlength=L.max()+1)*4e-4; ids=[q for q in np.flatnonzero((A>=.05)&(A<=1.3)) if self.land[L==q].all()]; I=[]
		for q in ids:
			m=L==q; I.append(dict(m=m,km=float(A[q]),z=float(self.zz[m].mean()),x=float(self.xx[m].mean()),b=int(np.bincount(self.Z[m]).argmax()),far=float(self.far(self.land&~m)[m].min())))
		self.free=[v for v in I if v['far']>=240]; jungle=self.far(self.land&(self.Z==3)&(self.fam==0)); hot=self.Z==4; line=float(np.median(self.zz[np.minimum(hot.argmax(0),self.h-1),0][hot.any(0)])); S=lambda v: (v['z']+B.HZ)/(2*B.HZ)
		def take(name,bands,score,least=.05):
			c=[v for v in self.free if v['b'] in bands and v['km']>=least and score(v) is not None]
			if not c: return None
			v=max(c,key=score); self.free=[u for u in self.free if u is not v]; self.bio[v['m']]=IX[name]; self.keep[v['m']]=True; self.info.append((name,'km2',round(v['km'],2),'from land',round(v['far']),(round(v['x']),round(v['z'])))); return v
		v=take('volcanic_peaks',(3,4),lambda v: None if v['z']>(line+B.HZ)/2 else 14000*S(v)**3-1.1*max(float(jungle[v['m']].min())-1500,0)+2500*min(v['km'],.5),.16)      # the only volcano: cheaper the farther south, off a jungle, not past the middle of the hot sea
		if v is None: v=self.made('volcanic_peaks',(3,4),260,lambda: 14000*np.clip((self.zz+B.HZ)/(2*B.HZ),0,1)**3-1.1*np.maximum(jungle-1500,0),self.zz<=(line+B.HZ)/2)
		if v is not None:
			top=r.uniform(118,130); d=self.rise(v['m'],top); q=low_(np.where(v['m'],self.far(~v['m']),0),2); self.cone(divmod(int(q.argmax()),self.w),r.uniform(160,190),v['m'],d)
		take('scarlet_mountains',(0,1),lambda v: -v['z']) and self.rise(self.last('scarlet_mountains'),r.uniform(125,165))
		if take('warped_mesa',(3,4),lambda v: 3*S(v)+v['km']) is None: self.made('warped_mesa',(3,4),190,lambda: 9000*np.clip((self.zz+B.HZ)/(2*B.HZ),0,1),True)
		self.rise(self.last('warped_mesa'),r.uniform(95,118),.5)
		if take('mirage_isles',(0,1,2),lambda v: v['far']/3000+.6*v['km']) is None: self.made('mirage_isles',(0,1,2),190,lambda: self.far(self.land),True)
		if take('mushroom_fields',(0,1,2,3,4),lambda v: v['far']/3000+v['km']) is None: self.made('mushroom_fields',(0,1,2,3,4),200,lambda: self.far(self.land),True)
		if len([v for v in self.free if v['b']<2])>1: take('emerald_peaks',(0,1),lambda v: -v['z']) and self.rise(self.last('emerald_peaks'),r.uniform(120,155))
		for v in self.free:                      # the others: the rarest biome of the band so far
			have=np.bincount(self.bio[self.land],minlength=256)*4e-4; k=min(self.own_of(v['b']),key=lambda k: have[k]+1e-4*k); self.bio[v['m']]=k; self.keep[v['m']]=True; self.info.append(('island',NB[k],round(v['km'],2),(round(v['x']),round(v['z']))))
	def last(self,name): return self.bio==IX[name]
	def made(self,name,bands,rad,score,also):  # only when the land noise has no island that fits: one more, with a ragged coast
		far=self.far(self.land); ok=~self.land&np.isin(self.Z,bands)&(self.bd>=420+rad)&(far>=450+rad)&also; p=self.site(score()+400*self.s(2600),ok)
		if p is None: self.info.append((name,'no room')); return None
		d=np.hypot(self.zz-self.zz[p],self.xx-self.xx[p])*np.clip(1+.24*self.s(520)+.12*self.s(200),.6,1.7); m=d<rad; self.y=np.where(m,63+10*np.clip(1-d/rad,0,1),self.y).astype(np.float32); self.land|=m; self.bio[m]=IX[name]; self.keep|=m; self.info.append((name,'added','km2',round(m.sum()*4e-4,2),(round(float(self.xx[p])),round(float(self.zz[p]))))); return dict(m=m)
	def own_of(self,q): return [k for (b,_,t),p in POOL.items() if b==q and t in('low','high') for k in p if NB[k] not in ('badlands',)]+[k for v in FLOWER.get(q,()) for k in W(v)]
	def ensure(self,least=.07):                # every land biome of a band has at least a patch
		km=lambda k: (self.land&(self.bio==k)).sum()*4e-4; fixed=[]
		for q in range(5):
			want=[(k,b,f,t) for (b,f,t),p in POOL.items() if b==q for k in p]+[(k,q,'','low') for v in FLOWER.get(q,()) for k in W(v)]
			for k,_,f,t in want:
				if km(k)>=least: continue
				T=('low','high','bare','snow').index(t); base=self.land&(self.Z==q)&~self.keep&~self.ln; fam=(self.fam==list(FAMILY[q]).index(f)) if f else True; r=self.r
				for ok in (base&fam&(self.tier==T),base&(self.tier==T),base&fam,base):
					if ok.sum()>=400: break
				for _ in range(6):
					v=int(r.choice(np.flatnonzero(ok))); big=low_(ok.astype(np.float32),8).ravel(); c=np.flatnonzero(ok); c=c[r.integers(0,len(c),40)]; v=int(c[big[c].argmax()]); g=grow(divmod(v,self.w),int(r.uniform(.12,.2)/4e-4),np.exp(.5*self.s(260)),ok)
					if len(g[0])*4e-4>=least: break
				self.bio[g]=k; self.keep[g]=True; fixed.append(NB[k])
		if fixed: self.info.append(('placed so that none is missing',fixed))
	def dunes(self):                           # Terralith's steep dunes on the red sand: the ground stays the foot of a dune, crests rise from it
		n=self.h; x0=(n-self.w)//2; w=n*GS; f=[f'{D}du{self.seed}_{k}' for k in range(4)]; run([f"{q} {self.seed} {o} {a} {.25/c} 0 0 0 0 {w} {n} raw terralith:math/dune/{m}" for q,(m,o,a,c) in zip(f,(('height_boost',-10,'.2,.075',1),('height',-6,'1,.5,.7,.625',.15),('twist',-6,'.525,.25,.35',.2),('amount',-12,'1,.85',5)))])
		hb,h,tw,am=(np.fromfile(q,'<f4').reshape(n,n)[:,x0:x0+self.w] for q in f); [os.remove(q) for q in f]; size=np.interp(am,(-1.1,-1,0,1,1.1),(.7,.75,1.7,.75,.7)); u=(1.6*(1+hb-.6*np.abs(h+tw))**2+size)*(266/6)
		m=self.land&((self.bio==IX['ancient_sands'])|((self.bio==IX['badlands'])&(self.y<90))); self.dune=m
		if not m.any(): return
		lo,hi=np.quantile(u[m],(.25,.995)); k=low_(m.astype(np.float32),5)*m; add=k*np.clip((u-lo)/(hi-lo),0,1.1)*38; self.y=(self.y+add).astype(np.float32); self.info.append(('dunes km2',round(m.sum()*4e-4,1),'crests up to',round(float(add.max())),'middle',round(float(np.median(add[m])))))
	def skies(self):                           # floating skylands over the sea: one or two groups of each season, the two of a season in different halves of the map; the farther north or south of spawn, the likelier, the more and the larger
		r=self.r; far=self.far(self.land); sea=~self.land; L=[]; chance=np.abs(self.zz)/B.HZ*np.clip(far/2000,0,1)**2      # the chance of a place grows evenly with its distance north or south of spawn, not east or west, and toward open sea
		for name,zones in (('winter',(0,1)),('summer',(3,4)),('spring',(1,2)),('autumn',(2,3))):
			hf=None
			for g in range(2):
				ok=sea&np.isin(self.Z,zones)&(self.bd>650)&(far>=700)
				if hf is not None: ok&=(self.xx>0)!=hf
				p=self.drawn(chance,ok,2000,L)
				if p is None: continue
				out=float(np.abs(self.zz[p]))/B.HZ      # 0 at spawn, 1 at the north and south border
				if g and r.random()>out: continue      # the second group
				L.append(p); hf=self.xx[p]>0
				for _ in range(int(round(2+4*out+r.uniform(-.5,.5)))):
					a,b=r.uniform(0,2*np.pi),r.uniform(0,480); d=np.hypot(self.zz-self.zz[p]-b*np.sin(a),self.xx-self.xx[p]-b*np.cos(a))*(1+.18*self.s(300)); self.sky[(d<r.uniform(90,150+110*out))]=IX['skylands_'+name]
				self.info.append(('skylands '+name,tuple(int(v) for v in (self.xx[p],self.zz[p]))))
	def tidy(self,least=45):                   # specks go to their neighbors in the same band
		b=self.bio.astype(int); L=pieces(np.where(self.land&(b!=NO),b+1,0)); A=np.bincount(L.ravel(),minlength=L.max()+1); small=self.land&((A[L]<least)&~self.keep|(b==NO)); b[small]=-1; b[~self.land]=-2
		for _ in range(60):
			t=b==-1
			if not t.any(): break
			for a,z in ((0,1),(0,-1),(1,0),(-1,0)): q=np.roll(b,(a,z),(0,1)); s=np.roll(self.Z,(a,z),(0,1)); g=(b==-1)&(q>=0)&(s==self.Z); b[g]=q[g]
		b[b<0]=NO; self.bio=b.astype(np.uint8)
	def snap(self,own):                        # once the rivers are there: borders between two biomes move onto them
		m=self.land&~self.keep&(self.bio!=NO)&(own>=0); u=own.astype(np.int64)*100+self.Z*10+self.tier; ids,inv=np.unique(u[m],return_inverse=True); c=np.bincount(inv*256+self.bio[m],minlength=len(ids)*256).reshape(-1,256); self.bio[m]=c.argmax(1)[inv]; self.tidy(); self.ensure(); return self
	def spread_out(self,k=4):                  # biome under every cell, a few cells out to sea, for the finer grid
		b=self.bio.astype(int)
		for _ in range(k):
			for a,z in ((0,1),(0,-1),(1,0),(-1,0)): q=np.roll(b,(a,z),(0,1)); g=(b==NO)&(q!=NO); b[g]=q[g]
		return b.astype(np.uint8)
