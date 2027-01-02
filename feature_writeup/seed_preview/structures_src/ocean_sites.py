# SPDX-License-Identifier: GPL-3.0-only
# the rest of the sea, one family after the other. Rules: plan_structure_placement.md sections 5.8, 5.10 and 5.12 to 5.14. Counts; the maps are drawn by sea_maps.py
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D
from scipy.spatial import cKDTree
ndi=D.ndi; F,HX,HZ=20,8000,20000
MONUMENT=dict(least=750,mean=1500,pull=(.03,1800,2),room=60,border=200,spawn=1000)                     # blocks between two: at least, and on average to the nearest other; chance beside the shore against far out, from how far on it is full, and how steeply it rises; the whole building and so many blocks around lie in deep sea; blocks from the border; blocks from spawn (STP-146, STP-147, STP-178)
def waters(z):                                                                            # ocean biome of every cell, the nearest one where a river or beach reaches into the sea
	nm=np.array([str(n).split(':')[1] for n in z['names']]); oc=np.array([n.endswith('ocean') for n in nm]); q=ndi.distance_transform_edt(~(oc[z['biome']]&z['sea']),return_distances=False,return_indices=True); return nm[z['biome'][q[0],q[1]]]
CLASSES=('frozen','cold','mild','warm','hot')                                                # what the rules call the sea: frozen band; cold is the cold band and the deep sea of the temperate band; mild the shallow temperate sea; warm the warm and the hot band; hot the warm ocean (shallow) of the hot band (STP-224)
def classes(z,s,deep):
	k=z['zone']; c=np.select([k==0,(k==1)|((k==2)&deep),k==2,(k==3)|deep],[0,1,2,3],4).astype(np.uint8); return np.where(s,c,0)
def sea(no):
	f=D.fields(no); z=np.load(D.path(no)); s=z['sea']; H,W=s.shape; x=np.where(s,np.maximum(ndi.zoom(D.new(f)[0],4,order=1,grid_mode=True,mode='nearest'),.02),0); deep=s&(x>=1)
	zz,xx=np.mgrid[:H,:W]; rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F
	shore=ndi.distance_transform_edt(s)*F; spawn=np.hypot(xx*F+10-HX,zz*F+10-HZ); C,blob=craters(no,s,deep,x,shore,rim,spawn); deep=deep|blob>0      # the craters come first: where one reaches into shallow sea, that turns deep
	b=waters(z); reef=reefs(no,s&~deep&np.isin(b,['warm_ocean','deep_warm_ocean']),shore); rav,half=ravines(no,s,deep,blob,shore,reef); tree=cKDTree(rav); cells=np.argwhere(s); rv=np.zeros(s.shape); rv[s]=tree.query(cells[:,::-1]*F+10-np.array((HX,HZ)),distance_upper_bound=400)[0]
	return dict(temp=classes(z,s,deep),zone=z['zone'],base=b,reef=reef,sea=s,x=x,deep=deep,shore=shore,inside=ndi.distance_transform_edt(np.pad(deep,1))[1:-1,1:-1]*F,rim=rim,W=W,spawn=spawn,craters=C,blob=blob,off=ndi.distance_transform_edt(blob==0)*F if C else np.full(s.shape,1e9),core=np.min([np.hypot(xx*F+10-HX-c['at'][0],zz*F+10-HZ-c['at'][1]) for c in C],0),rav=rv,lines=half,tree=tree)
# ravines with magma (STP-204 to STP-206): cut after the craters and before everything else. Course and width as in Upgrade Aquatic's carver: 84 to 112 blocks long, 10 to 19 wide in the middle
RAVINE=dict(border=1/120,else_=1/200,band=150,half=9,reef=20)                                       # chance per chunk within so many blocks of the line between deep and shallow sea, and elsewhere (STP-213); half of the width; blocks kept from reefs (STP-214)
GAP=dict(ruin=12)                                                                         # blocks of sea floor left between a structure and the edge of a ravine (agent default)
def ravines(no,s,deep,blob,shore,reef):
	near_=ndi.distance_transform_edt(~reef)*F<RAVINE['reef']+RAVINE['half']+F/2 if reef.any() else reef; r=np.random.default_rng([no,81]); H,W=s.shape; line=(ndi.distance_transform_edt(deep)*F<=RAVINE['band'])&deep|(ndi.distance_transform_edt(~deep)*F<=RAVINE['band'])&s&~deep; c=np.argwhere(np.ones((H*F//16,W*F//16),bool)); p=c*16+r.uniform(0,16,c.shape); i=(p[:,0]//F).astype(int),(p[:,1]//F).astype(int); k=s[i]&(shore[i]>=40)&(r.random(len(c))<np.where(line[i],RAVINE['border'],RAVINE['else_'])); p=p[k][:,::-1]-np.array((HX,HZ)); n=len(p)
	l=(112*r.uniform(.75,1,n)).astype(int); a=r.uniform(0,2*np.pi,n); f=np.zeros(n); way=np.zeros((n,112,2))
	for j in range(112): way[:,j]=p; p=p+np.stack([np.cos(a),np.sin(a)],1); a=a+f*.05; f=f*.5+(r.random(n)-r.random(n))*r.random(n)*4
	lines=[]
	for v,m in zip(way,l):
		v=v[:m:4]; i=((v[:,1]+HZ)//F).astype(int).clip(0,H-1),((v[:,0]+HX)//F).astype(int).clip(0,W-1)
		if not blob[i].any() and not near_[i].any() and s[i].all(): lines.append(v)
	return np.concatenate(lines),lines
# impact craters (STP-173): wide and flat, in the deepest sea far from every shore
CRATER=dict(n=(3,5),km2=(.6,1.3),apart=3000,spawn=1000,border=500,shore=250,shallow=2.2,wild=.45,meteorite=60,edge=(180,300))      # per world; area (STP-196); blocks between two, from spawn, from the border, from a shore to the edge; how much slower the crater grows over shallow floor; unevenness of the edge; blocks kept free around the meteorite in the middle: craters are old, nothing else keeps away (STP-200); the last one of a world has its middle so far inside the edge of the deep sea and grows evenly into the shallows (STP-215)
def craters(no,s,deep,x,shore,rim,spawn):
	from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import dijkstra
	c=CRATER; r=np.random.default_rng([no,41]); want=int(r.integers(c['n'][0],c['n'][1]+1)); ok=deep&(rim>=c['border']+300)&(spawn>=c['spawn']+400)&(shore>=600); H,W=s.shape; blob=np.zeros(s.shape,np.uint8); out=[]
	rank=lambda a:np.argsort(np.argsort(a))/len(a); i=np.flatnonzero(ok); score=rank(np.where(rim>=1500,ndi.gaussian_filter(x,6),1.).ravel()[i])+2*rank(np.minimum(shore,rim).ravel()[i])      # the deepest and the farthest from shore at once; the border counts as a shore, or all would lie along it, where the sea is made deeper
	ins=ndi.distance_transform_edt(deep)*F; e=np.flatnonzero((ins>=c['edge'][0])&(ins<=c['edge'][1])&(rim>=1600)&(spawn>=c['spawn']+700)&(shore>=500)); part=lambda m:ndi.uniform_filter(m.astype(float),51).ravel()[e]; wide=np.minimum(part(s&~deep),.7*part(deep)); way_in=e[np.argsort(-wide*r.uniform(.7,1,len(e)))]; order=[(k,0) for k in i[np.argsort(-score)]]; order=order+[(k,1) for k in way_in]
	for k,at_edge in order:
		if len(out)>=(want if at_edge else want-1):
			if at_edge: break
			continue
		y,a=divmod(k,W)
		if any(np.hypot(y-o['cell'][0],a-o['cell'][1])*F<c['apart'] for o in out): continue
		n=75; b=(slice(max(y-n,0),min(y+n+1,H)),slice(max(a-n,0),min(a+n+1,W))); h,w=blob[b].shape; u=ndi.gaussian_filter(r.normal(size=(h,w)),5); way=np.exp(c['wild']*u/u.std())*np.where(deep[b],1.,1.2 if at_edge else c['shallow']); free=s[b]&(shore[b]>=c['shore'])&(rim[b]>=c['border']); I,J,V=[],[],[]; ids=np.arange(h*w).reshape(h,w)
		for dy,dx,l in ((0,1,1.),(1,0,1.),(1,1,1.414),(1,-1,1.414)): p=ids[:h-dy,max(0,-dx):w-max(0,dx)].ravel(); q=ids[dy:,max(0,dx):w-max(0,-dx)].ravel(); m=free.ravel()[p]&free.ravel()[q]; I.append(p[m]); J.append(q[m]); V.append(l*(way.ravel()[p]+way.ravel()[q])[m]/2)
		d=dijkstra(coo_matrix(tuple((np.concatenate(V),(np.concatenate(I),np.concatenate(J)))),shape=(h*w,)*2).tocsr(),False,ids[y-b[0].start,a-b[1].start]).reshape(h,w); size=r.uniform(*c['km2']); m=d<=np.sort(d.ravel())[int(size*1e6/F/F)]; m=ndi.binary_fill_holes(ndi.gaussian_filter(m.astype(float),4)>.5)&free; q=np.argwhere(m)
		blob[b][m]=len(out)+1; q=q[((q-q.mean(0))**2).sum(1).argmin()]+[b[0].start,b[1].start]; e=np.linalg.eigvalsh(np.cov(np.argwhere(m).T)); out.append(dict(edge=bool(at_edge),cell=(y,a),low=int((np.argwhere(m)[:,0].max()+b[0].start+1)*F-HZ),at=(int(q[1]*F+10-HX),int(q[0]*F+10-HZ)),km2=float(m.sum()*F*F/1e6),long=int(4*e[1]**.5*F),wide=int(4*e[0]**.5*F),shallow=float((~deep[b][m]).mean()),shore=int(shore[b][m].min())))      # the meteorite lies in the middle
	return out,blob
def scatter(rng,rate,n,least,W):                                                         # up to n places by weight, never closer than least
	c=np.flatnonzero(rate); c=rng.choice(c,min(len(c),12000),False); order=c[np.argsort(-rng.random(len(c))**(1/rate.ravel()[c]))]; p=np.stack([(order%W)*F+10-HX,(order//W)*F+10-HZ],1); out=[]; free=np.ones(len(p),bool); i=0
	while len(out)<n and free.any(): i=int(free.argmax()); out.append(p[i]); free&=((p-p[i])**2).sum(1)>=least**2
	return np.array(out)
near=lambda p:cKDTree(p).query(p,2)[0][:,1]
room=lambda half:RAVINE['half']+GAP['ruin']+half                                          # blocks from the middle line of a ravine to the middle of a structure
def monuments(no,S,count=None):
	M=MONUMENT; d=S['shore']; rate=(M['pull'][0]+(1-M['pull'][0])*np.minimum(d/M['pull'][1],1)**M['pull'][2])*(S['inside']>=29*2**.5+M['room'])*(S['rim']>=M['border'])*(S['spawn']>=M['spawn'])*(S['core']>=CRATER['meteorite']+41)*(S['rav']>=room(41)); get=lambda n,k:scatter(np.random.default_rng([no,21,k]),rate,n,M['least'],S['W'])
	if count is None:                                                                      # the number whose mean distance over eight draws comes closest: fewer are farther apart
		lo,hi=6,len(get(999,0)); every=[get(999,k) for k in range(8)]                        # the first n of a full draw are a draw of n
		count=min(range(lo,hi),key=lambda n:abs(np.mean([near(p[:n]).mean() for p in every])-M['mean']))
	return count,get(count,0),rate,get
# warm reefs (STP-180): large blobs, a third of the shallow warm sea, from 50 to 100 blocks off the coast outward
REEF=dict(share=.33,start=(50,100),patch=420)
def reefs(no,warmshallow,shore):
	r=np.random.default_rng([no,51]); H,W=shore.shape; u=ndi.gaussian_filter(r.normal(size=(H,W)),REEF['patch']/F/2.5); v=ndi.gaussian_filter(r.normal(size=(H,W)),6); edge=np.interp(v/v.std(),(-1.5,1.5),REEF['start']); m=warmshallow&(shore>=edge)
	if not m.any(): return m
	u=u/u.std()+.25*v/v.std(); return m&(u>=np.sort(u[m])[max(int(m.sum()-REEF['share']*warmshallow.sum()),0)])
# the other families (STP-150 to STP-162). Every rate and distance without a ruling is an agent default
SHORE=100                                                                                # all ruins, fossils and cabins: blocks from the shore (STP-159)
FORT=1/3                                                                                  # fortresses among the sites of the monuments (STP-155)
TOWN=dict(clusters=12,apart=2500,towns=(3,5),step=(170,420),gap=170,inner=120,large=(8,12),small=(2,5),lone=45,alone=(1,3))            # sunken towns: clusters per world, blocks between two; towns in one, their way from the middle and from each other; blocks of deep sea around a town's middle; buildings of the large one in the middle and of the small ones around it; lone ones per world and their buildings (STP-154, STP-162, STP-167)
DEBRIS=dict(n=(2,3),way=(45,95))                                                          # small ruins around every town of a cluster, fortress and monument, blocks from the middle plus half its size (STP-168)
GROUP=dict(n=30,top=.2,small=(2,4),way=(18,45),apart=400)                                 # one big vanilla ruin with small ones beside it, in the fifth of the sea where small ruins are densest (STP-169)
SMALL=dict(shallow=6.,deep=2.,uneven=.35,patch=1500,gap=120)                              # small ruins per km2; strength and width of the denser and thinner areas (STP-160)
FOSSIL=dict(cold=.8,warm=2.,deep=2.,both=3.,gap=150)                                      # fossils per km2: shallow frozen to normal, shallow lukewarm and warm, deep, deep and warm (STP-156)
CABIN=dict(deep=4.,shallow=1/6,gap=150)                                               # as many cabins as this many per km2 of deep sea make (STP-157); share of them in the shallows, five deep ones to each (STP-235)
KEEP=dict(site=150,town=120,small=60)                                                     # blocks between a family and those placed before it
POOL=dict(cold=dict(vanilla=.45,hopo=.5,philips=.05),warm=dict(vanilla=.4,hopo=.45,philips=.15),deepcold=dict(vanilla=.3,hopo=.3,philips=.4),deepwarm=dict(vanilla=.3,hopo=.3,philips=.4))      # small ruins by source
PHILIPS=dict(cold=(4,),warm=(4,9,10),deepcold=(1,2,3,4,5,6,7,8,11),deepwarm=(1,2,3,4,5,6,7,8,9,10,11))      # prismarine only deep, sandstone only warm; 8 holds six sandstone blocks and 10 one of prismarine, both ignored (STP-153)
TIGHT=dict(site=41,town=62,lone=25,small=9,group=14,fossil=14,cabin=10)                  # half the size of a structure in blocks, for the distance from ravines
GRAVES=300                                                                                # blocks between a town and a ship graveyard (STP-211)
VOLCANO=dict(reach=500,magma=(10,20),rest=(10,16),fossil=(3,6),gap=45)                    # extra ruins in the sea around each volcano: warm vanilla ones with magma, the other warm sea ruins, fossils (STP-198)
REST=('vanilla warm, no magma','hopo warm',"philip's 4, 9, 10")
def place(no,S,graves=None):                                                              # graves: places of the ship graveyards, from ocean_ships
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); s=z['sea']; b=S['base']; warm=np.isin(b,[a+n for a in ('','deep_') for n in ('lukewarm_ocean','warm_ocean')]); frozen=np.isin(b,['frozen_ocean','deep_frozen_ocean'])
	deep,d=S['deep'],S['shore']; ok=s&(d>=SHORE)&(S['rim']>=100); W=S['W']; H=s.shape[0]; km=F*F/1e6; cell=lambda p:(((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)); out={}
	def away(p,r): m=np.ones(s.shape,bool); m[cell(p)]=False; return ndi.distance_transform_edt(m)*F>=r
	n,sites,_,_=monuments(no,S); ok&=S['core']>=CRATER['meteorite']; rv=S['rav']; reef=S['reef']; far=away(np.asarray(graves),GRAVES) if graves is not None and len(graves) else np.ones(s.shape,bool); r=np.random.default_rng([no,31]); f=np.zeros(len(sites),bool); f[r.permutation(len(sites))[:round(len(sites)*FORT)]]=True; out['monument'],out['fortress']=sites[~f],sites[f]
	mid=scatter(r,(deep&(S['inside']>=300)&(S['rim']>=400)&far&(rv>=room(TIGHT['town']))&(S['core']>=150)&away(sites,400)).astype(float),TOWN['clusters'],TOWN['apart'],W); T=[]; good=deep&(S['inside']>=TOWN['inner'])&(d>=SHORE)&far&(rv>=room(TIGHT['town']))&(S['core']>=120)&away(sites,KEEP['site']+60); groups=[]
	for c in mid:
		g=[]
		for _ in range(300):
			if len(g)>=r.integers(TOWN['towns'][0],TOWN['towns'][1]+1): break
			a,l=r.uniform(0,6.283),r.uniform(0 if not g else TOWN['step'][0],60 if not g else TOWN['step'][1]); p=c+l*np.array([np.cos(a),np.sin(a)]); i=cell(p[None])
			if 0<=i[0][0]<H and 0<=i[1][0]<W and good[i][0] and all(np.hypot(*(p-o))>=TOWN['gap'] for o in g): g.append(p)
		T+=g; groups.append(len(g))
	out['town']=np.array(T); one=(deep&(S['inside']>=TOWN['inner'])&(d>=SHORE)&far&(rv>=room(TIGHT['lone']))&(S['core']>=100)&away(np.concatenate([sites,out['town']]),400)).astype(float); out['lone town']=scatter(r,one,TOWN['lone'],600,W); big=np.concatenate([sites,out['town'],out['lone town']]); met=meteorites(no,S,sites,big); free=ok&away(big,KEEP['town'])&away(np.concatenate([met['open'],met['buried']]),40)&away(met['small'],FALL['crater'][1]/2+20); around=beside(r,S,np.concatenate([sites,out['town']]),[30]*len(sites)+[40]*len(out['town']),DEBRIS['n'],DEBRIS['way']); out['around']=around; u=ndi.gaussian_filter(r.normal(size=s.shape),SMALL['patch']/F/2.5); lump=np.exp(SMALL['uneven']*u/u.std()); lump/=lump[ok].mean()
	def spread(rate,gap,half): return scatter(r,rate*free*(rv>=room(half)),int(round(rate[ok].sum()*km)),gap,W)
	dense=np.where(deep,SMALL['deep'],SMALL['shallow'])*lump; out['ruin group']=scatter(r,(free&~reef&(rv>=room(TIGHT['group']))&(dense>=np.quantile(dense[ok],1-GROUP['top']))).astype(float),GROUP['n'],GROUP['apart'],W); free&=away(out['ruin group'],KEEP['town']); out['beside group']=beside(r,S,out['ruin group'],[0]*GROUP['n'],GROUP['small'],GROUP['way']); out.update(volcano(no,S,z,nm,free&~reef)); free&=away(np.concatenate([out['volcano magma'],out['volcano rest'],out['volcano fossil']]),KEEP['small'])
	out['small']=spread(np.where(deep,SMALL['deep'],SMALL['shallow'])*lump*ok*~reef,SMALL['gap'],TIGHT['small']); free&=away(out['small'],KEEP['small'])
	out['fossil']=spread(np.where(deep,np.where(warm,FOSSIL['both'],FOSSIL['deep']),np.where(warm,FOSSIL['warm'],FOSSIL['cold']))*ok,FOSSIL['gap'],TIGHT['fossil']); free&=away(out['fossil'],KEEP['small']); n=(deep&ok).sum()*km*CABIN['deep']; can=(free&(rv>=room(TIGHT['cabin']))).astype(float); q=scatter(r,can*deep,round(n*(1-CABIN['shallow'])),CABIN['gap'],W); out['cabin']=np.concatenate([q,scatter(r,can*~deep*away(q,CABIN['gap']),round(n*CABIN['shallow']),CABIN['gap'],W)])
	kind=np.where(deep,np.where(warm,'deepwarm','deepcold'),np.where(warm,'warm','cold')); k=kind[cell(out['small'])]; parts=dict(vanilla=0.,hopo=0.,philips=0.); each=np.zeros(12)
	for a in k:
		for v,w in POOL[a].items(): parts[v]+=w
		for v in PHILIPS[a]: each[v]+=POOL[a]['philips']/len(PHILIPS[a])
	return out,dict(met=met,reef=reef,base=b,sites=sites,fort=f,groups=groups,parts=parts,each=each,deep=deep,warm=warm,hot=np.isin(b,['warm_ocean','deep_warm_ocean']),frozen=frozen,cell=cell,d=d,ok=ok)
def beside(r,S,mid,half,n,way):                                                          # small ruins around a structure, off the ravines
	s=S['sea']; out=[]
	for (x,z),h in zip(mid,half):
		g=[]
		for _ in range(int(r.integers(n[0],n[1]+1))):
			for _ in range(40):
				a,l=r.uniform(0,6.283),h+r.uniform(*way); p=(x+l*np.cos(a),z+l*np.sin(a)); i=(int(p[1]+HZ)//F,int(p[0]+HX)//F)
				if 0<=i[0]<s.shape[0] and 0<=i[1]<s.shape[1] and s[i] and S['shore'][i]>=60 and S['tree'].query(p)[0]>=room(TIGHT['small']) and all(np.hypot(p[0]-q[0],p[1]-q[1])>=22 for q in g): g.append(p); break
		out+=g
	return np.array(out)
def peaks(z,nm,least=.02):                                                                # volcanoes: masks of their land
	v=np.isin(nm[z['biome']],['volcanic_peaks','volcanic_crater']); L,n=ndi.label(ndi.binary_dilation(v,iterations=8)); return [m for k in range(1,n+1) if (m:=(L==k)&v).sum()*4e-4>=least]
def volcano(no,S,z,nm,free):
	r=np.random.default_rng([no,91]); out={k:[] for k in ('volcano magma','volcano rest','volcano fossil')}; taken=np.ones(free.shape,bool)
	for m in peaks(z,nm):
		near_=free&(ndi.distance_transform_edt(~m)*F<=VOLCANO['reach'])
		for k,half in (('magma','group'),('rest','small'),('fossil','fossil')):
			p=scatter(r,(near_&(S['rav']>=room(TIGHT[half]))&(ndi.distance_transform_edt(taken)*F>=VOLCANO['gap'] if not taken.all() else True)).astype(float),int(r.integers(VOLCANO[k][0],VOLCANO[k][1]+1)),VOLCANO['gap'],S['W']); out['volcano '+k]+=list(p)
			if len(p): taken[((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)]=False
	return {k:np.array(v).reshape(-1,2) for k,v in out.items()}
# meteorites besides the craters (STP-170 to STP-172, STP-201)
FALL=dict(struck=(2,5),bed=(10,15),shallow=.04,gap=900,keep=250,buried=.5,small=5,crater=(120,200),deep=8)                # monuments and fortresses hit per world; lone ones on the sea floor, chance in shallow sea against deep, blocks between two, blocks from monuments, fortresses, towns and craters; share that is half buried; how many lie in a small crater, its width and depth: no structures in it, hardly any plants (STP-201)
def meteorites(no,S,sites,big):
	r=np.random.default_rng([no,61]); hit=sites[r.permutation(len(sites))[:int(r.integers(FALL['struck'][0],FALL['struck'][1]+1))]]; s=S['sea']; m=np.ones(s.shape,bool); m[((big[:,1]+HZ)//F).astype(int),((big[:,0]+HX)//F).astype(int)]=False
	rate=np.where(S['deep'],1.,FALL['shallow'])*(s&(S['shore']>=SHORE)&(S['rim']>=200)&(S['off']>=FALL['keep'])&(S['rav']>=120)&(ndi.distance_transform_edt(m)*F>=FALL['keep'])); p=scatter(r,rate,int(r.integers(FALL['bed'][0],FALL['bed'][1]+1)),FALL['gap'],S['W']); k=np.zeros(len(p),bool); k[r.permutation(len(p))[:round(len(p)*FALL['buried'])]]=True
	c=r.permutation(len(p))[:FALL['small']]; return dict(struck=hit,open=p[~k],buried=p[k],small=p[c],wide=r.uniform(*FALL['crater'],len(c)))
# buried treasure (STP-176, STP-202): beaches, most in warm climates and on small islands
TREASURE=dict(n=150,sea=1.,temperate=.12,cold=.03,other=.03,small=70.,tiny=300.,gap=350)      # per world; weight of a sandy beach by climate, of gravel beaches and of sand at lakes and rivers; times more on islands under 0.3 km2, and under 0.03 km2 or 300 blocks and more from other land
def treasure(no,S):
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); s=S['sea']; land=~s; q=ndi.distance_transform_edt(land,return_distances=False,return_indices=True); oc=np.array([n.endswith('ocean') for n in nm]); i=ndi.distance_transform_edt(~(oc[z['biome']]&s),return_distances=False,return_indices=True); b=nm[z['biome'][i[0],i[1]]]; hot=np.isin(b,[a+n for a in ('','deep_') for n in ('lukewarm_ocean','warm_ocean')]); mild=np.isin(b,['ocean','deep_ocean'])
	k=nm[z['biome']]; coast=land&(ndi.distance_transform_edt(land)*F<=60)&(z['height']<=68); sand=coast&np.isin(k,['beach','desert','ancient_sands']); gravel=coast&np.char.endswith(k,'beach')&~sand; water=z['lake'].copy(); v=z['rivers']; water[((v[:,0]+HZ)//F).astype(int).clip(0,s.shape[0]-1),((v[:,1]+HX)//F).astype(int).clip(0,s.shape[1]-1)]=True; inl=land&~coast&np.isin(k,['desert','ancient_sands','beach'])&(ndi.distance_transform_edt(~water)*F<=40)
	T=TREASURE; J,n=ndi.label(land,np.ones((3,3))); A=np.bincount(J.ravel())*4e-4; A[0]=9; a=A[J]; mul=np.where(a<.03,T['tiny'],np.where(a<.3,T['small'],1.)); w=np.where(sand,np.where(hot,T['sea'],np.where(mild,T['temperate'],T['cold'])),np.where(gravel|inl,T['other'],0.))*mul; r=np.random.default_rng([no,71]); p=scatter(r,w,T['n'],T['gap'],S['W']); c=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)
	return p,dict(warm=int((sand&hot)[c].sum()),temperate=int((sand&mild)[c].sum()),cold=int((sand&~hot&~mild)[c].sum()),gravel=int(gravel[c].sum()),inland=int(inl[c].sum()),small_islands=int((a<.3)[c].sum())),dict(sandy_warm_km2=round(float((sand&hot).sum()*4e-4),2),sandy_mild_km2=round(float((sand&mild).sum()*4e-4),2),small_islands=int(((A[1:]<.3)).sum()))
if __name__=='__main__':
	if 'all' in sys.argv:
		for no in [int(a) for a in sys.argv[1:] if a!='all'] or [35]:
			S=sea(no); o,x=place(no,S); print('seed',no,'towns per cluster',x['groups'],'| small ruins by source',{k:round(v) for k,v in x['parts'].items()},'| Philip\'s 1 to 11',x['each'][1:].round().astype(int).tolist())
			for k,p in o.items():
				i=x['cell'](p); a=near(p); print(f"   {k:9s} {len(p):5d} | deep {x['deep'][i].mean()*100:3.0f} % warm {x['warm'][i].mean()*100:3.0f} % frozen {x['frozen'][i].mean()*100:3.0f} % | nearest same {np.percentile(a,(5,50,95)).round()} | from shore at least {x['d'][i].min():.0f}")
			q=np.concatenate([o[k] for k in ('monument','fortress','town','lone town','small','ruin group','volcano magma','volcano rest','volcano fossil','fossil','cabin')]); a=near(q); print('   ravines',len(S['lines']),'| meteorites',{k:len(v) for k,v in x['met'].items() if k!='wide'},'| craters',[(c['at'],round(c['km2'],2),c['long'],c['wide'],'shallow %.0f %%'%(100*c['shallow']),'shore',c['shore']) for c in S['craters']]); ws=S['sea']&~S['deep']&x['hot']; R=reefs(no,ws,S['shore']); L,n=ndi.label(R); v=np.bincount(L.ravel())[1:]*4e-4; band=ws&(S['shore']>=50)&(S['shore']<=100); print('   reefs %.1f of %.1f km2 shallow warm, %d blobs, largest'%(R.sum()*4e-4,ws.sum()*4e-4,(v>.01).sum()),np.sort(v)[::-1][:5].round(2),'| only the band of 50 to 100 blocks: %.0f %%'%(100*band.sum()/max(ws.sum(),1))); print('   treasure',*treasure(no,S)[1:]); print('   all',len(q),'nearest other of any kind',np.percentile(a,(5,50,95)).round())
		sys.exit()
	for no in [int(a) for a in sys.argv[1:]] or [35]:
		S=sea(no); n,p,rate,get=monuments(no,S); a=near(p); i=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int); d=S['shore'][i]; deep=S['shore'][S['deep']]; full=len(get(999,0))
		print(f"seed {no}: {len(p)} monuments (at most {full} fit 750 apart), deep sea {S['deep'].sum()*4e-4:.0f} km2; nearest other: least {a.min():.0f}, mean {a.mean():.0f}, most {a.max():.0f}; from the shore: {np.percentile(d,(10,50,90)).round()} (deep sea itself {np.percentile(deep,(10,50,90)).round()})")
		b=[0,600,1000,1500,1e5]; km=np.histogram(deep,b)[0]*4e-4; some=[np.histogram(S['shore'][((q[:,1]+HZ)//F).astype(int),((q[:,0]+HX)//F).astype(int)],b)[0] for q in (get(n,k) for k in range(8))]; print('   per 10 km2 of deep sea up to 600, 1000, 1500 blocks from the shore and beyond, eight draws:',(np.mean(some,0)/km*10).round(1),'area',km.round())
