# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *; import bounds as B            # hot land: provinces of one family each (sand, red sand, terracotta); hot biomes stay out of the warm band
DESERT=dict(on=True,share=(.5,.25,.25),gap=3400,least=2000,want=6,fit=.35)      # share of the hot dry land per family; distance between the middles of two provinces in blocks (smaller when there would be fewer than `want`); how much the lie of the land counts against the shares
FAM=dict(sand='desert desert_canyon desert_oasis desert_spires sandstone_valley lush_desert',red='ancient_sands red_oasis badlands',terra='eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa')
MOVE='savanna_badlands white_mesa'                    # warm biomes with a terracotta ground that go to the hot band
MESA=((5500,10000),(-10000,10000),(-1100,10000),(2000,5600),(0,0),(-10000,10000))      # white mesa: the flat ground of the terracotta provinces
_T={}
def family(N): f={b:k for k,v in enumerate(FAM.values(),1) for b in v.split()}; return np.array([f.get(n.split(':')[1],0) for n in N])
def tables():                                  # 0: all but the hot land biomes; 1 to 3: hot band, one family; 4: hot band, all families
	if not _T:
		E,O,I,N=K.table(); E=E.copy(); F=family(N)[I]; mv=np.isin(I,[k for k,n in enumerate(N) if n.split(':')[1] in MOVE.split()]); E[mv,0]=(5500,10000); name=lambda k: [n.split(':')[1] for n in N].index(k)
		wm=np.flatnonzero(I==name('white_mesa')); E[wm[0]]=MESA; m=np.ones(len(I),bool); m[wm[1:]]=False; O=O.copy(); O[I==name('savanna_badlands')]=2610; E,O,I,F=E[m],O[m],I[m],F[m]      # their old rows would lose to the others almost everywhere
		hot=E[:,0,1]>5600; only=hot&(E[:,0,0]>=5400)&(E[:,2,1]>-1900)      # land rows only: the sea keeps its own
		pick=lambda m: (E[m],O[m],I[m],N)
		_T[0]=pick(~only)
		for k in (1,2,3): _T[k]=pick(hot&(F==k))
		_T[4]=pick(hot)
	return _T
def biomes_of(kind,f):                         # f(table, cells asked for) gives a biome for all cells; a hot cell keeps a biome of no family (granite cliffs, volcano) where the climate gives one, else it takes the nearest of its family
	out=np.zeros(len(kind),int); F=family(K.table()[3])
	for k in np.unique(kind):
		m=kind==k; v=f(tables()[4 if k else 0],m)[m]
		if k: v=np.where(F[v]==0,v,f(tables()[int(k)],m)[m])
		out[m]=v
	return out
def provinces(seed,hot,cost,owners,own,n,sample,nat):      # hot: cells of hot land; own: area of every cell; sample, nat: some hot cells and the family the climate alone would give them. Returns the family of every area
	r=B.rng(seed,17); h,w=hot.shape; A=hot.sum()*4e-4; g=np.clip(1000*np.sqrt(A/DESERT['want'])*.85,DESERT['least'],DESERT['gap'])/20; S=[]
	for v in r.permutation(np.flatnonzero(hot)[::7]):
		i,j=divmod(int(v),w)
		if all((i-a)**2+(j-b)**2>=g*g for a,b in S): S.append((i,j))
	if not S: return np.ones(n,int)
	P=owners(cost,np.array([i*w+j for i,j in S])); m=len(S); H=np.zeros((n,m)); np.add.at(H,(own[hot],P[hot]),1); pa=H.argmax(1); size=np.bincount(pa,H.sum(1),m); fit=np.zeros((m,3)); q=pa[own.ravel()[sample]]; k=nat>0; np.add.at(fit,(q[k],nat[k]-1),1); fit/=np.maximum(fit.sum(1),1)[:,None]; t=np.array(DESERT['share'])
	def bad(f): s=np.bincount(f,size,3)/size.sum(); return np.abs(s-t).sum()+DESERT['fit']*(size*(1-fit[np.arange(m),f])).sum()/size.sum()
	best=None
	for _ in range(60):
		f=r.integers(0,3,m); c=bad(f); go=True
		while go:
			go=False
			for a in r.permutation(m):
				for v in range(3):
					o=f[a]; f[a]=v; d=bad(f)
					if d<c-1e-9: c=d; go=True
					else: f[a]=o
			for a in range(m):
				for b in range(a):
					f[a],f[b]=f[b],f[a]; d=bad(f)
					if d<c-1e-9: c=d; go=True
					else: f[a],f[b]=f[b],f[a]
		if best is None or c<best[0]: best=(c,f.copy())
	f=best[1]; return f[pa]+1
