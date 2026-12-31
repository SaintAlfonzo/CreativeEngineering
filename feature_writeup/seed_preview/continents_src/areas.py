# SPDX-License-Identifier: GPL-3.0-only
from finepic import *; import bounds as B, desert as Y, ctypes as ct      # biome areas: land falls into areas that end at mountain ranges, water and climate lines (hard) and at rivers (soft); every area gets its own humidity and variant, unlike its neighbors
H_=os.path.dirname(os.path.abspath(__file__)); _O=ct.CDLL(H_+'/own.so').own; _P=ct.c_void_p; _O.argtypes=[ct.c_int,ct.c_int,_P,ct.c_int,_P,_P]; _O.restype=None
AREA=dict(gap=(1200,2500),both=dict(range=(650,220,1),river=(1700,330,.35)),range=150,line=150,river=20,lake=4,sea=5,rough=(.55,.4),local=.3,spill=1.12,least=.12)      # distance between the middles of two areas in blocks; along a range or river an area starts on each side (every so many blocks, this far from it, chance); cost of crossing a range, a climate line, a river, and of a step on a lake or at sea (land = 1); how ragged open borders are; share of today's humidity noise left inside an area, and how far it may leave the area's humidity class; a piece of land of this many km² has an area of its own
UNLIKE=dict(range=4.5,sea=1.4,river=1.0,open=.5)      # how much it costs when two neighbors look alike, by what lies between them
FROM=dict(bin=.45,sign=.3,group=1.6)           # cost of leaving today's humidity class by one, and today's variant; once rivers are there: of turning wet or arid land into another kind or the other way round
HB=((-1,-.35),(-.35,-.1),(-.1,.1),(.1,.3),(.3,1)); GS=20      # humidity classes of the biome table; size of a cell in blocks
def drawn(L,h,w,z0,x0,wide=1):                 # lines (z, x in blocks from the center) as cells, closed for sideways steps
	im=Image.new('1',(w,h)); d=ImageDraw.Draw(im)
	for v in L:
		if len(v)>1: d.line([((x-x0)/GS,(z-z0)/GS) for z,x in v],fill=1,width=wide)
	m=np.array(im); return m|np.roll(m,1,1) if wide==1 else m
def owners(cost,seeds): c=np.ascontiguousarray(cost,np.float32); s=np.ascontiguousarray(seeds,np.int32); o=np.empty(c.shape,np.int32); _O(c.shape[0],c.shape[1],c.ctypes.data,len(s),s.ctypes.data,o.ctypes.data); return o
def steady(seed,k,m,part): q=B.rng(seed,k).random(m.shape).ravel(); i=np.flatnonzero(m.ravel()&(q<part)); return i[np.argsort(q[i])]      # some of the marked cells in a random order that hardly changes when the map changes elsewhere
class Areas:
	def __init__(self,seed,land,z0,x0,C,P,zone,R=(),lake=None):   # land, zone: cells of 20 blocks; C: ranges, P: climate lines, R: rivers
		self.seed=seed; self.r=r=B.rng(seed,16); self.land=land; self.z0,self.x0=z0,x0; h,w=land.shape; self.h,self.w=h,w; n=max(h,w); s=lambda b: B.soft(r,n,max(3,n*GS//b))[:h,:w]; self.zone=zone
		self.rg=drawn(C,h,w,z0,x0); self.ln=drawn(P,h,w,z0,x0); self.rough=np.exp(AREA['rough'][0]*s(700)+AREA['rough'][1]*s(260)).astype(np.float32); self.cost=np.where(land,self.rough,AREA['sea']); self.rv=drawn(R,h,w,z0,x0)&land; self.cost[self.rv]=AREA['river']; self.cost[self.ln]=AREA['line']; self.cost[self.rg]=AREA['range']
		if lake is not None: self.cost[lake&land]=AREA['lake']
		a,b=AREA['gap']; gap=a+(b-a)*np.clip(.45+.4*s(5000),0,1); wall=self.rg|self.ln; keep=[]; cs=400//GS*5; G={}
		put=lambda i,j: (G.setdefault((i//cs,j//cs),[]).append((i,j)),keep.append(i*w+j))
		for L_,nm in ((C,'range'),(R,'river')):    # one area on each side
			st,off,p=AREA['both'][nm]
			for v in L_:
				if len(v)<3: continue
				v=B.even(np.asarray(v,float),20); g_=np.gradient(v,axis=0); g_/=np.hypot(*g_.T)[:,None]+1e-9
				if len(v)*20<600: continue
				for q in np.arange(int(min(st,len(v)*20)/40),len(v),st//20):
					if r.random()>p: continue
					m=np.array((-g_[q,1],g_[q,0]))*off; two=[((np.array(v[q]+sg*m)-(z0,x0))/GS).astype(int) for sg in (-1,1)]
					if all(3<i<h-3 and 3<j<w-3 and land[i,j] and not wall[i,j] and all((i-a)**2+(j-b)**2>=(1.2*off/GS)**2 for k in G.values() for a,b in k) for i,j in two): [put(int(i),int(j)) for i,j in two]
		for v in steady(seed,25,land&~(wall|np.roll(wall,6,0)|np.roll(wall,-6,0)|np.roll(wall,6,1)|np.roll(wall,-6,1)),.33):
			i,j=divmod(int(v),w); g=gap[i,j]/GS; k=(i//cs,j//cs)
			if all((i-q[0])**2+(j-q[1])**2>=g*g for a in (-1,0,1) for b in (-1,0,1) for q in G.get((k[0]+a,k[1]+b),())): G.setdefault(k,[]).append((i,j)); keep.append(v)
		L=label(land&~wall); A=np.bincount(L.ravel()); has=np.zeros(len(A),bool); has[L.ravel()[keep]]=True; first=np.unique(L,return_index=True); big={int(k):int(v) for k,v in zip(*first) if k and not has[k] and A[k]*GS*GS/1e6>=AREA['least']}; self.seeds=np.array(keep+list(big.values())); self.own=owners(self.cost,self.seeds)
	def pairs(self,kinds):                     # neighbors and what lies between them, with the length of the border
		o,k=self.own,4; W={}
		for dy,dx in ((0,2*k),(2*k,0)):
			a=o[:self.h-dy,:self.w-dx]; b=o[dy:,dx:]; m=a!=b; mi=(slice(k*(dy>0),self.h-dy+k*(dy>0)),slice(k*(dx>0),self.w-dx+k*(dx>0)))
			kd=np.full(a.shape,3,np.int8)
			for q in (2,1,0): kd[kinds[q][mi]]=q
			lo,hi=np.minimum(a,b)[m],np.maximum(a,b)[m]; u,c=np.unique(lo.astype(np.int64)*100000+hi*10+kd[m],return_counts=True)
			for v,q in zip(u.tolist(),c.tolist()): W[v]=W.get(v,0)+q
		return [(v//100000,v%100000//10,v%10,q) for v,q in W.items()]
	def choose(self,T,ok,COL,tab,rivers=False):             # T: today's climate on the cells, ok: where it is known. For every area: humidity class and variant, near today's but unlike the neighbors'
		o=self.own; n=len(self.seeds); r=self.r; N=tab[3]; k=np.array([int(v) for v in range(n)]); wide=np.flatnonzero((self.land&ok&~self.rg).ravel()); q=wide[r.permutation(len(wide))]; q=q[np.argsort(o.ravel()[q],kind='stable')]; lab=o.ravel()[q]; st=np.searchsorted(lab,np.arange(n)); en=np.searchsorted(lab,np.arange(n),'right'); X=T.reshape(-1,6); S=[]; ow=[]
		for a in range(n): v=q[st[a]:en[a]][:14]; S.append(v); ow+=[a]*len(v)
		S=np.concatenate(S); ow=np.array(ow); t=X[S].astype(np.float32); hz=self.zone.ravel()[S]==4; nat=np.zeros(len(S),int)
		if Y.DESERT['on']:
			if hz.any(): nat[hz]=Y.family(N)[climate_biomes(np.trunc(t[hz]*1e4).astype(np.float32),Y.tables()[4])]
			self.F=Y.provinces(self.seed,self.land&(self.zone==4),self.cost,owners,o,n,S[hz],nat[hz])
		else: self.F=np.zeros(n,int)
		kd=np.where(hz,self.F[ow],0)
		h=np.bincount(ow,t[:,1],n)/np.maximum(np.bincount(ow,minlength=n),1); sg=np.where(np.bincount(ow,np.sign(t[:,5]),n)>=0,1,-1); now=np.clip(np.digitize(h,(-.35,-.1,.1,.3)),0,4); cols=np.array([COL[v][1] if v in COL else (120,120,120) for v in N],np.float32); cand=[(b,s) for b in range(5) for s in (-1,1)]; LK=np.zeros((n,10,3),np.float32); cnt=np.maximum(np.bincount(ow,minlength=n),1)[:,None]; ID=np.zeros((n,10),int)
		for c,(b,s) in enumerate(cand):
			t2=t.copy(); a_,b_=HB[b]; t2[:,1]=np.clip((a_+b_)/2,-.5,.5); t2[:,5]=s*np.abs(t[:,5]); f=climate_biomes(np.trunc(t2*1e4).astype(np.float32),tab,kd)
			for x in range(3): LK[:,c,x]=np.bincount(ow,cols[f][:,x],n)/cnt[:,0]
			M=np.zeros((n,len(N))); np.add.at(M,(ow,f),1); ID[:,c]=M.argmax(1)
		base=np.array([[FROM['bin']*abs(b-now[a])+FROM['sign']*(s!=sg[a]) for b,s in cand] for a in range(n)])+r.random((n,10))*.25; E=[[] for _ in range(n)]
		if rivers: g=B.biome_classes(N); kind=lambda i: np.where(g[i]>=3,2,np.where(g[i]==0,0,1)); M=np.zeros((n,3)); np.add.at(M,(ow,kind(climate_biomes(np.trunc(t*1e4).astype(np.float32),tab,kd))),1); base+=FROM['group']*(kind(ID)!=M.argmax(1)[:,None])
		wt=(UNLIKE['range'],UNLIKE['sea'],UNLIKE['river'],UNLIKE['open'])
		for a,b,kd,l in self.pairs((self.rg|np.roll(self.rg,2,0)|np.roll(self.rg,2,1),~self.land,self.rv|np.roll(self.rv,2,0)|np.roll(self.rv,2,1))): z=wt[kd]*min(1,l/40); E[a].append((b,z)); E[b].append((a,z))
		pick=base.argmin(1); like=lambda a,b,c: np.exp(-(((LK[a]-LK[b,c])**2).sum(1)/45**2))+.6*(ID[a]==ID[b,c])
		for _ in range(6):
			ch=0
			for a in r.permutation(n):
				e=base[a].copy()
				for b,z in E[a]: e+=z*like(a,b,pick[b])
				c=int(e.argmin()); ch+=c!=pick[a]; pick[a]=c
			if not ch: break
		cb=np.array(cand)[pick]; self.H=np.array(HB,np.float32)[cb[:,0]]; self.S=cb[:,1].astype(np.float32); self.h=np.float32(h); self.ID=ID[np.arange(n),pick]; self.E=E; self.LK=LK[np.arange(n),pick]; self.h_,self.w_=o.shape; return self
	def light(self): import copy; a=copy.copy(self); a.__dict__={k:self.__dict__[k] for k in ('H','S','h','F')}; return a      # only what a tile needs
	def climate(self,T,o,zone):                # climate of cells (any grid) with owners o and bands zone: temperature held in its band, humidity and variant from the area
		T=T.copy(); lo,hi=self.H[o].T; mid=np.clip((lo+hi)/2,-.5,.5); half=np.minimum((hi-lo)/2,.25)*AREA['spill']; T[:,0]=B.held(T[:,0],zone); T[:,1]=np.clip(mid+AREA['local']*(T[:,1]-self.h[o]),mid-half,mid+half); T[:,5]=self.S[o]*np.abs(T[:,5]); return T
	def kinds(self,o,zone): return np.where(zone==4,self.F[o],0)      # which table of desert.py a cell uses
def climate_biomes(T,tab,kind=None):           # deep sea floors lie outside the table; the same row stays the nearest
	T=T.copy(); T[:,4]=np.maximum(T[:,4],-3500)
	if kind is None or not Y.DESERT['on']: return K.biomes(T,tab,2048)
	def some(t_,m): o=np.zeros(len(T),int); o[m]=K.biomes(T[m],t_,2048); return o
	return Y.biomes_of(kind,some)
