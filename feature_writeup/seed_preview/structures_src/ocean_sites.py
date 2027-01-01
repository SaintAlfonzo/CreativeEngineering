# SPDX-License-Identifier: GPL-3.0-only
# the rest of the sea, one family after the other. Rules: plan_structure_placement.md sections 5.8 and 5.10. Counts only, no pictures (STP-143)
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D
from scipy.spatial import cKDTree
ndi=D.ndi; F,HX,HZ=20,8000,20000
MONUMENT=dict(least=750,mean=1500,pull=(.03,1800,2),room=60,border=200)                     # blocks between two: at least, and on average to the nearest other; chance beside the shore against far out, from how far on it is full, and how steeply it rises; the whole building and so many blocks around lie in deep sea; blocks from the border (STP-146, STP-147)
def sea(no):
	f=D.fields(no); z=np.load(D.path(no)); s=z['sea']; H,W=s.shape; x=np.where(s,np.maximum(ndi.zoom(D.new(f)[0],4,order=1,grid_mode=True,mode='nearest'),.02),0); deep=s&(x>=1)
	zz,xx=np.mgrid[:H,:W]; rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F
	return dict(deep=deep,shore=ndi.distance_transform_edt(s)*F,inside=ndi.distance_transform_edt(np.pad(deep,1))[1:-1,1:-1]*F,rim=rim,W=W)
def scatter(rng,rate,n,least,W):                                                         # up to n places by weight, never closer than least
	c=np.flatnonzero(rate); c=rng.choice(c,min(len(c),12000),False); order=c[np.argsort(-rng.random(len(c))**(1/rate.ravel()[c]))]; p=np.stack([(order%W)*F+10-HX,(order//W)*F+10-HZ],1); out=[]; free=np.ones(len(p),bool); i=0
	while len(out)<n and free.any(): i=int(free.argmax()); out.append(p[i]); free&=((p-p[i])**2).sum(1)>=least**2
	return np.array(out)
near=lambda p:cKDTree(p).query(p,2)[0][:,1]
def monuments(no,S,count=None):
	M=MONUMENT; d=S['shore']; rate=(M['pull'][0]+(1-M['pull'][0])*np.minimum(d/M['pull'][1],1)**M['pull'][2])*(S['inside']>=29*2**.5+M['room'])*(S['rim']>=M['border']); get=lambda n,k:scatter(np.random.default_rng([no,21,k]),rate,n,M['least'],S['W'])
	if count is None:                                                                      # the number whose mean distance over eight draws comes closest: fewer are farther apart
		lo,hi=6,len(get(999,0)); every=[get(999,k) for k in range(8)]                        # the first n of a full draw are a draw of n
		count=min(range(lo,hi),key=lambda n:abs(np.mean([near(p[:n]).mean() for p in every])-M['mean']))
	return count,get(count,0),rate,get
# the other families (STP-150 to STP-162). Every rate and distance without a ruling is an agent default
SHORE=100                                                                                # all ruins, fossils and cabins: blocks from the shore (STP-159)
FORT=1/3                                                                                  # fortresses among the sites of the monuments (STP-155)
TOWN=dict(clusters=12,apart=2500,towns=(3,5),step=(170,420),gap=170,inner=120)            # sunken towns: clusters per world, blocks between two; towns in one, their way from the middle and from each other; blocks of deep sea around a town's middle (STP-154, STP-162)
SMALL=dict(shallow=6.,deep=2.,uneven=.35,patch=1500,gap=120)                              # small ruins per km2; strength and width of the denser and thinner areas (STP-160)
FOSSIL=dict(cold=.8,warm=2.,deep=2.,both=3.,gap=150)                                      # fossils per km2: shallow frozen to normal, shallow lukewarm and warm, deep, deep and warm (STP-156)
CABIN=dict(deep=4.,gap=150)                                                           # cabins per km2 (STP-157)
KEEP=dict(site=150,town=120,small=60)                                                     # blocks between a family and those placed before it
POOL=dict(cold=dict(vanilla=.45,hopo=.5,philips=.05),warm=dict(vanilla=.4,hopo=.45,philips=.15),deepcold=dict(vanilla=.3,hopo=.3,philips=.4),deepwarm=dict(vanilla=.3,hopo=.3,philips=.4))      # small ruins by source
PHILIPS=dict(cold=(4,),warm=(4,9,10),deepcold=(1,2,3,4,5,6,7,8,11),deepwarm=(1,2,3,4,5,6,7,8,9,10,11))      # prismarine only deep, sandstone only warm; 8 holds six sandstone blocks and 10 one of prismarine, both ignored (STP-153)
def place(no,S):
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); oc=np.array([n.endswith('ocean') for n in nm]); s=z['sea']; q=ndi.distance_transform_edt(~(oc[z['biome']]&s),return_distances=False,return_indices=True); b=nm[z['biome'][q[0],q[1]]]; warm=np.isin(b,[a+n for a in ('','deep_') for n in ('lukewarm_ocean','warm_ocean')]); frozen=np.isin(b,['frozen_ocean','deep_frozen_ocean'])
	deep,d=S['deep'],S['shore']; ok=s&(d>=SHORE)&(S['rim']>=100); W=S['W']; H=s.shape[0]; km=F*F/1e6; cell=lambda p:(((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)); out={}
	def away(p,r): m=np.ones(s.shape,bool); m[cell(p)]=False; return ndi.distance_transform_edt(m)*F>=r
	n,sites,_,_=monuments(no,S); r=np.random.default_rng([no,31]); f=np.zeros(len(sites),bool); f[r.permutation(len(sites))[:round(len(sites)*FORT)]]=True; out['monument'],out['fortress']=sites[~f],sites[f]
	mid=scatter(r,(deep&(S['inside']>=300)&(S['rim']>=400)&away(sites,400)).astype(float),TOWN['clusters'],TOWN['apart'],W); T=[]; good=deep&(S['inside']>=TOWN['inner'])&(d>=SHORE)&away(sites,KEEP['site']+60); groups=[]
	for c in mid:
		g=[]
		for _ in range(300):
			if len(g)>=r.integers(TOWN['towns'][0],TOWN['towns'][1]+1): break
			a,l=r.uniform(0,6.283),r.uniform(0 if not g else TOWN['step'][0],60 if not g else TOWN['step'][1]); p=c+l*np.array([np.cos(a),np.sin(a)]); i=cell(p[None])
			if 0<=i[0][0]<H and 0<=i[1][0]<W and good[i][0] and all(np.hypot(*(p-o))>=TOWN['gap'] for o in g): g.append(p)
		T+=g; groups.append(len(g))
	out['town']=np.array(T); big=np.concatenate([sites,out['town']]); free=ok&away(big,KEEP['town']); u=ndi.gaussian_filter(r.normal(size=s.shape),SMALL['patch']/F/2.5); lump=np.exp(SMALL['uneven']*u/u.std()); lump/=lump[ok].mean()
	def spread(rate,gap): return scatter(r,rate*free,int(round(rate[ok].sum()*km)),gap,W)
	out['small']=spread(np.where(deep,SMALL['deep'],SMALL['shallow'])*lump*ok,SMALL['gap']); free&=away(out['small'],KEEP['small'])
	out['fossil']=spread(np.where(deep,np.where(warm,FOSSIL['both'],FOSSIL['deep']),np.where(warm,FOSSIL['warm'],FOSSIL['cold']))*ok,FOSSIL['gap']); free&=away(out['fossil'],KEEP['small']); out['cabin']=spread(deep*CABIN['deep']*ok,CABIN['gap'])
	kind=np.where(deep,np.where(warm,'deepwarm','deepcold'),np.where(warm,'warm','cold')); k=kind[cell(out['small'])]; parts=dict(vanilla=0.,hopo=0.,philips=0.); each=np.zeros(12)
	for a in k:
		for v,w in POOL[a].items(): parts[v]+=w
		for v in PHILIPS[a]: each[v]+=POOL[a]['philips']/len(PHILIPS[a])
	return out,dict(groups=groups,parts=parts,each=each,deep=deep,warm=warm,frozen=frozen,cell=cell,d=d,ok=ok)
if __name__=='__main__':
	if 'all' in sys.argv:
		for no in [int(a) for a in sys.argv[1:] if a!='all'] or [35]:
			S=sea(no); o,x=place(no,S); print('seed',no,'towns per cluster',x['groups'],'| small ruins by source',{k:round(v) for k,v in x['parts'].items()},'| Philip\'s 1 to 11',x['each'][1:].round().astype(int).tolist())
			for k,p in o.items():
				i=x['cell'](p); a=near(p); print(f"   {k:9s} {len(p):5d} | deep {x['deep'][i].mean()*100:3.0f} % warm {x['warm'][i].mean()*100:3.0f} % frozen {x['frozen'][i].mean()*100:3.0f} % | nearest same {np.percentile(a,(5,50,95)).round()} | from shore at least {x['d'][i].min():.0f}")
			q=np.concatenate([o[k] for k in ('monument','fortress','town','small','fossil','cabin')]); a=near(q); print('   all',len(q),'nearest other of any kind',np.percentile(a,(5,50,95)).round())
		sys.exit()
	for no in [int(a) for a in sys.argv[1:]] or [35]:
		S=sea(no); n,p,rate,get=monuments(no,S); a=near(p); i=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int); d=S['shore'][i]; deep=S['shore'][S['deep']]; full=len(get(999,0))
		print(f"seed {no}: {len(p)} monuments (at most {full} fit 750 apart), deep sea {S['deep'].sum()*4e-4:.0f} km2; nearest other: least {a.min():.0f}, mean {a.mean():.0f}, most {a.max():.0f}; from the shore: {np.percentile(d,(10,50,90)).round()} (deep sea itself {np.percentile(deep,(10,50,90)).round()})")
		b=[0,600,1000,1500,1e5]; km=np.histogram(deep,b)[0]*4e-4; some=[np.histogram(S['shore'][((q[:,1]+HZ)//F).astype(int),((q[:,0]+HX)//F).astype(int)],b)[0] for q in (get(n,k) for k in range(8))]; print('   per 10 km2 of deep sea up to 600, 1000, 1500 blocks from the shore and beyond, eight draws:',(np.mean(some,0)/km*10).round(1),'area',km.round())
