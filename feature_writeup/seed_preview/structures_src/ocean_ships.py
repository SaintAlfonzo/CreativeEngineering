# SPDX-License-Identifier: GPL-3.0-only
# trial on the approved sea depth: inhabited ships, wrecks, driftwood; one map each. Rules: plan_structure_placement.md section 5.6
import sys,os,csv,time; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D, ocean_count as O, ocean_sites as SI, structure_map as SM
from collections import Counter
from scipy.spatial import cKDTree
from PIL import Image,ImageDraw,ImageFont
ndi=D.ndi; F,HX,HZ=20,8000,20000; OUT='feature_writeup/seed_preview/'; KM=(F/1000)**2
SHIPS=dict(pillager=57,villager=119,raft=127)                                             # starts at sea (ships on the slots of their group, rafts anywhere), set so that all pillager ships, villager ships and rafts of a world come out about equal (STP-136)
LEAST=dict(pillager=500,villager=0,raft=150)                                              # smallest distance from a shore
WANT=dict(pillager='deep',villager='shallow',raft=None); AGAIN=320                        # a start in the other depth gets one more try, up to so many blocks away along each axis; where that misses too it stays
LAND_END=5400                                                                             # mean distance of the outermost land from x = 0, nine worlds
CHANCE=dict(pillager=lambda d,x,z:(.1+.9*min(d/2000,1))*(.85+.3*abs(z)/HZ)*(.4+1.2*min(abs(x)/LAND_END,1)),      # more far from shores, a little more far north and south (STP-135), more far east and west up to where land ends on average (STP-122)
	villager=lambda d,x,z:(.04+.50*(1-min(d/1200,1)))*(.35+1.3*(1-abs(x)/HX)),            # more near shores and near x = 0
	raft=lambda d,x,z:.35+.65*(1-np.minimum(d/3000,1)))                                          # slightly more near shores
GROUPS=dict(fleet=.35,convoy=.3,merchants=.4); OFF=dict(share=.2,fleet=.75,way=(240,420))  # share of the starts that become a group; villages with pillagers off the shore, share of fleets among them, blocks off the shore
ICE=.35                                                                                   # ships and rafts in an iced over sea, against the same place without ice; rafts do not start there at all (STP-109, STP-247)
FROZEN=dict(shallow=.2,deep=.1)                                                            # share of the pieces in a frozen sea that lie on the ice (STP-126)
SAFE=1500                                                                                 # no pillagers of any kind so close to spawn (STP-132)
AVOID=dict(villager=500,raft=200)                                                         # villager ships and rafts keep so far from pillager ships and forts of any other group (STP-130, STP-140)
CLEAR=dict(monument=250,grave=300)                                                          # villager ships, their groups, ship villages and ships off villages: blocks from monuments and fortresses, and from every wreck of a graveyard; rafts alone are free (STP-178, STP-179)
DRIFT=dict(ship=25,raft=17,wreck=30,step=10,most=300,sky=40)                                    # blocks from the middle line of a ravine (it is up to 19 wide) for boats, rafts, and partial or full wrecks at sea; where one lies too near it moves to the nearest free place, up to so far (STP-206); blocks around the footprint of a sky island without boats (STP-219)
RAFTS=dict(gap=130,patch=1100,uneven=.75)                                                 # raft starts are free of the ships' slots: smallest distance between two, and how large and how strong the busy and empty patches of sea are (STP-137)
COASTAL=150                                                                               # a fort so close to the sea is a coast fort: pillager ships off its shore, as off an island fort; forts farther inland have none and are not on these maps (STP-138)
RAID=dict(n=(3,6),villager=(1,3),pillager=(1,3),sunk=(1,2),apart=2500,reach=150)           # raiding parties in deep sea: per world; villager ships or rafts, pillager ships, whole wrecks on the floor; blocks between two, size (STP-131)
BLOCK=dict(step=105,jitter=28,gap=85)                                                     # ships of a blockade along the channel: blocks between two, and at least; fleets at sea: from 44 (STP-134)
FLEET=(2,5)                                                                               # ships in a fleet, more of them the deeper the sea (STP-106)
STRAIT=dict(widest=1000,least=130,sea=3.,detour=2500,share=.35,gap=900,between=2500,land=45)            # blockades in straits: widest and narrowest from shore to shore in blocks, least water on both sides in km² (else it is a bay), shortest way around in blocks, share that gets one, longest way around first, blocks between two straits and between two blockades, blocks kept from land
FORK=dict(open=(200,650),arm=160,share=.5,mouth=.3)                                        # the same where three or more channels meet: distance of the middle from land, narrowest channel; share of the forks, share of the large river mouths (STP-127)
PORT=dict(medium=1,large=2,town=3)                                                        # villager ships off a village that touches the coast, by its size (STP-108)
SKY=dict(villages=7)                                               # villager groups beside sky villages over the sea; none at sky islands any more (STP-219)
LAKE=dict(raft=.3,least=.1,debris=6.); RIVER=dict(raft=.1,large=3000,every=5000)          # rafts: chance per lake of this size in km² and per river this long; debris: per km² of lake, one per so many blocks of river
MOUTH=dict(debris=(7,14),partial=(1,4),reach=380)                                         # at the sea end of a large river
FAN=dict(boost=dict(n=(40,66),long=950,half=.62),small=dict(n=(9,16),long=380,half=.5))   # driftwood at river mouths: pieces, length in blocks, half of the angle
UNDER=dict(km2=32.,skirt=120)                                                             # driftwood on the sea under sky islands and around their edge
STRANDED=(1,4)                                                                            # whole wrecks buried in sand deserts per world
WOODS=dict(oak=(186,148,92),spruce=(110,78,44),birch=(222,208,158),jungle=(196,116,84),acacia=(214,98,36),dark_oak=(62,40,22),mangrove=(138,38,46))
PILL={'blocky_siege:pillager_ship':1,'illager_viking_longship:illager_longship':1,'illagerwarship:warship':1,'towns_and_towers:pillager_outpost_ocean':1,'unwrecked_ships:ship':.25}
VILL={'antiquetradingship:antique_trading_ship':1,'towns_and_towers:village_ocean':.12,'unwrecked_ships:ship':.75}
UNIQUE={'volcanic_peaks':'Volcano','volcanic_crater':'Volcano','mirage_isles':'Mirage isle','scarlet_mountains':'Scarlet mountains','emerald_peaks':'Emerald peaks','mushroom_fields':'Mushroom island','warped_mesa':'Warped mesa'}
CLIFF=('white_cliffs','basalt_cliffs','stony_shore','frozen_cliffs','granite_cliffs','yosemite_cliffs','glacial_chasm')
SIZES=('debris','partial','full')
LONE=dict(partial=450,full=150); HUNG=(3,6); SHALLOW=2/3                                               # wrecks outside graveyards and fleets; whole wrecks hanging in a ravine, per world (STP-216); share of all partial and full wrecks at sea that lies in shallow water
COAST=22.; OPEN=3.5; BORDER=14.; DEEP=3.5; EDGE=(600,1400)                               # debris per km²: at the shore, in shallow water away from it, at the border up to 600 blocks (normal again at 1,400), on the deep floor
BEACHED=dict(debris=450,partial=30,full=5)
GRAVE=dict(sigma=230,reach=550,n=(16,29),mix=(.40,.45,.15),some=.6,others=5)               # one graveyard: spread and largest distance in blocks, pieces, debris / partial / full; share of the unique islands that have any; graveyards elsewhere
WOOD=dict(thin=2.5,high=10.,more=3.,flotillas=6,clear=30)                                 # against the first trial; rate off mangrove swamps and jungle in warm seas (others 1, deserts 0), and three times as much there without taking any from the other coasts (STP-243); flotillas per world; blocks it keeps from everything else at the surface: it comes last and gives way (STP-244)
PULL=dict(partial=14.,full=14.,reach=170)                                                 # large lone wrecks beside cliffs, against the best place elsewhere (1); how far from the cliffs (STP-242)
def wood_of(n,f,u):                                                                       # wood of a land biome (agent default)
	if n=='mangrove_swamp': return 'mangrove'
	if f=='Jungle' or n=='basalt_cliffs': return 'jungle'
	if f=='Savanna' or f in ('Sand','Red sand') or n=='savanna_badlands': return 'acacia'
	if 'birch' in n or n.startswith('sakura'): return 'birch'
	if n=='dark_forest' or f in ('Volcanic','Rare island') and n!='yellowstone': return 'dark_oak'
	if f in ('Snowy','Ice','Rock') or u in ('conifer','high') and f!='Savanna' or n=='yellowstone': return 'spruce'
	return 'oak'
class Near:                                                                               # keeps pieces apart
	def __init__(s): s.g={}
	def free(s,x,z,d): k=int(d//64)+1; a,b=int(x//64),int(z//64); return all((x-u)**2+(z-v)**2>=d*d for i in range(a-k,a+k+1) for j in range(b-k,b+k+1) for u,v in s.g.get((i,j),()))
	def add(s,x,z): s.g.setdefault((int(x//64),int(z//64)),[]).append((x,z))
def job(no,K):
	f=D.fields(no); z=np.load(D.path(no)); x80=D.new(f)[0]; w=O.load(no); s=z['sea']; H,W=s.shape; h=z['height']; short=np.array([n.split(':')[1] for n in w['names']]); ix={n:i for i,n in enumerate(short)}; bio=z['biome']
	x=np.where(s,np.maximum(ndi.zoom(x80,4,order=1,grid_mode=True,mode='nearest'),.02),0); deep=s&(x>=1); shal=s&~deep
	oc=np.array([n.endswith('ocean') for n in short]); near=ndi.distance_transform_edt(~(oc[bio]&s),return_distances=False,return_indices=True); b=bio[near[0],near[1]]; flat=np.array([ix.get(n.replace('deep_',''),i) for i,n in enumerate(short)]); dp=np.array([ix.get('deep_'+n,i) for i,n in enumerate(short)]); b=flat[b]; w['biome']=B=np.where(s,np.where(deep,dp[b],b),bio); base=short[b]
	shore=ndi.distance_transform_edt(s)*F; inland=ndi.distance_transform_edt(~s)*F; zz,xx=np.mgrid[:H,:W]; rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F
	cell=lambda X,Z:(min(max(int(Z+HZ)//F,0),H-1),min(max(int(X+HX)//F,0),W-1)); at=lambda a,X,Z:a[cell(X,Z)]; R=lambda k:np.random.default_rng([no,k])
	fam={r['biome'].split(':')[-1]:(r['family'],r['subgroup']) for r in csv.DictReader(open(OUT+'biome_groups.csv'))}; fm=np.array([fam.get(n,('',''))[0] for n in short])
	soft=lambda rng,c:(lambda a:(a-a.mean())/a.std())(ndi.zoom(rng.normal(size=(H//c+3,W//c+3)),c,order=3)[:H,:W])
	reef=SI.reefs(no,shal&(base=='warm_ocean'),shore)      # corals in blobs, a third of the shallow warm sea (STP-180)
	cliff=~s&(inland<=100)&np.isin(short,CLIFF)[bio]; C=ndi.distance_transform_edt(~cliff)*F
	land=~s&~np.isin(fm,('Coast','Water',''))[bio]; q=ndi.distance_transform_edt(~land,return_distances=False,return_indices=True); lb=bio[q[0],q[1]]; kinds=list(WOODS); wn=np.array([kinds.index(wood_of(n,*fam.get(n,('','')))) for n in short],np.uint8)[lb]      # nearest land behind the beach, its wood
	safe=lambda X,Z,k:k not in ('pillager','off village') or np.hypot(X,Z)>=SAFE
	def around(rng,c,n,lo,hi,gap,kind,got):
		for _ in range(n):
			for t in range(24):
				a,r=rng.uniform(0,6.283),rng.uniform(lo,hi); X,Z=c[0]+np.cos(a)*r,c[1]+np.sin(a)*r
				if abs(X)<HX and abs(Z)<HZ and at(s,X,Z) and safe(X,Z,kind) and all(np.hypot(X-g[1],Z-g[2])>=gap for g in got): got.append((kind() if callable(kind) else kind,X,Z)); break
		return got
	def spots(rng,weight,n,gap,taken,name):                                                # n places by weight, at least gap blocks apart
		q=weight.ravel()/weight.sum(); pick=rng.choice(q.size,min(n*6,int((q>0).sum())),False,q); out=[]
		for c in pick:
			if len(out)>=n: break
			X,Z=(c%W)*F+rng.uniform(0,F)-HX,(c//W)*F+rng.uniform(0,F)-HZ
			if taken.free(X,Z,gap): taken.add(X,Z); out.append((X,Z))
		if len(out)<n: print('  only',len(out),'of',n,name)
		return out
	# ── inhabited
	rng=R(1); I=[]; WR=[]; names=Counter(); dist={k:[] for k in SHIPS}; pos=dict(pillager=[],villager=[])                # (group, [(symbol,x,z)], meta?)
	def ship(pool,X,Z):
		n=w['names'][at(B,X,Z)]; c=[(i,v) for i,v in pool.items() if n in K['pools'].get(i,()) or 'village_ocean' in i and not at(icy,X,Z)]
		return c and c[rng.choice(len(c),p=np.array([v for _,v in c])/sum(v for _,v in c))][0]
	def where(rng,size,X,Z):                                                               # position of a piece
		if not at(s,X,Z): return 'beached'
		if at(deep,X,Z): u=rng.random(); return 'frozen' if at(base,X,Z)=='frozen_ocean' and u<FROZEN['deep'] else 'floating' if u>.94 else 'sunk'
		u=rng.random(); return 'frozen' if at(base,X,Z)=='frozen_ocean' and u<FROZEN['shallow'] else 'floating' if u>1-dict(debris=.35,partial=.12,full=.06)[size] else 'sunk'
	piece=lambda rng,size,X,Z:((size,where(rng,size,X,Z)),X,Z)
	def merchants(rng,X,Z): g=around(rng,(X,Z),int(rng.integers(1,3)),55,110,55,'villager',[('villager',X,Z)]); return around(rng,(X,Z),0 if at(base,X,Z)=='frozen_ocean' else int(rng.integers(0,3)),25,80,20,'raft',g)
	def fleet(rng,X,Z,sym):
		n=FLEET[0]+rng.binomial(FLEET[1]-FLEET[0],min(max(at(x,X,Z)/2,0),1)*.9); big.append((round(float(at(x,X,Z)),2),int(n))); g=around(rng,(X,Z),int(n)-1,40,70+18*n,44,sym,[(sym,X,Z)]); m=len(g); g=around(rng,(X,Z),int(rng.integers(2,6)),16,100,18,'x',g); WR.append(('wreckage of a fleet',[piece(rng,'partial' if rng.random()<.5 else 'debris',a,c) for _,a,c in g[m:]],True)); return g[:m]
	SL=[]; moved=Counter(); big=[]; icy=base=='frozen_ocean'
	slots_=('pillager','villager')
	for cx,cz in SM.slots(f['seed'],K['sets']['boats']['p']):
		X,Z=cx*16+8,cz*16+8
		if abs(X)>=HX-128 or abs(Z)>=HZ-128 or not at(s,X,Z): continue
		o={}
		for k in slots_:
			a,c,m=X,Z,None
			if WANT[k]:
				m=deep if WANT[k]=='deep' else shal
				if at(m,X,Z): m=None
				else:
					u,v=X+rng.uniform(-AGAIN,AGAIN),Z+rng.uniform(-AGAIN,AGAIN)
					if abs(u)<HX-128 and abs(v)<HZ-128 and at(m,u,v): a,c=u,v
					m=(a,c)!=(X,Z)
			d=at(shore,a,c); o[k]=(a,c,d,CHANCE[k](d,a,c) if d>=LEAST[k] and safe(a,c,k) else 0.,m)
		SL.append(o)
	up={k:SHIPS[k]/sum(o[k][3] for o in SL) for k in slots_}
	for o in SL:
		u=rng.random(); q=0.; k=None
		for t in slots_:
			q+=up[t]*o[t][3]
			if u<q: k=t; break
		if not k: continue
		X,Z,d,_,m=o[k]; moved[k,{None:'right depth at once',True:'moved',False:'stayed'}[m]]+=1
		i=ship(PILL if k=='pillager' else VILL,X,Z)
		if not i: continue
		dist[k].append(d); names[i]+=1; pos[k].append((X,Z))
		if k=='pillager': I.append(('pillager fleet',fleet(rng,X,Z,'pillager'),True) if 'unwrecked' not in i and rng.random()<GROUPS['fleet'] else (k,[(k,X,Z)],False))
		elif 'village_ocean' in i: g=around(rng,(X,Z),int(rng.integers(1,3)),85,130,60,'villager',[('villager',X,Z)]); I.append(('floating market',around(rng,(X,Z),int(rng.integers(2,5)),60,110,20,'raft',g),True))
		elif rng.random()<GROUPS['merchants']: I.append(('merchant convoy',merchants(rng,X,Z),True))
		else: I.append((k,[(k,X,Z)],False))
	rng=R(16); u=ndi.gaussian_filter(rng.normal(size=(H,W)),RAFTS['patch']/F/2.5); zs,xs=np.mgrid[:H,:W]; rate=CHANCE['raft'](shore,xs*F-HX,zs*F-HZ)*np.exp(RAFTS['uneven']*u/u.std())*(s&(shore>=LEAST['raft'])&~icy&(rim>=128)); RS=spots(rng,rate,SHIPS['raft'],RAFTS['gap'],Near(),'rafts')
	for X,Z in RS: I.append(('raft convoy',around(rng,(X,Z),int(rng.integers(1,5)),10,44,12,'raft',[('raft',X,Z)]),True) if rng.random()<GROUPS['convoy'] else ('raft',[('raft',X,Z)],False)); dist['raft'].append(at(shore,X,Z))
	rng=R(3); wat=np.argwhere(s&(shore>=OFF['way'][0])&(shore<=OFF['way'][1])&(rim>=200)); T=cKDTree(wat*F+(F/2-HZ,F/2-HX))
	for r in SM.place(w,K,False,only=('settlements',)):
		if at(s,r[3],r[4]): continue
		dd,i=T.query((r[4],r[3]))
		if dd>=600: continue
		I.append(('coastal village',[('village',r[3],r[4])],False)); a,c=wat[i][1]*F+F/2-HX,wat[i][0]*F+F/2-HZ
		if rng.random()<OFF['share'] and np.hypot(a,c)>=SAFE: I.append(('pillager fleet off a village',fleet(rng,a,c,'off village'),True) if rng.random()<OFF['fleet'] else ('pillager ship off a village',[('off village',a,c)],False))
	rng=R(4); wild=np.load(f'tools/.world_map/regions_{no}.npz')['wild']; rv=z['rivers']; i=((rv[:,0]+HZ)//F).astype(int).clip(0,H-1); j=((rv[:,1]+HX)//F).astype(int).clip(0,W-1); L=rv[wild[i,j]&(h[i,j]<=68)&~s[i,j]&~ndi.binary_dilation(z['lake'],iterations=3)[i,j]]; got=[]
	for k in rng.permutation(len(L)):
		if len(got)<10 and np.hypot(*L[k][:2])>=SAFE and all(np.hypot(L[k][1]-a,L[k][0]-c)>1500 for a,c in got): got.append((L[k][1],L[k][0]))
	I+=[('river',[('pillager',*p)],False) for p in got]
	# ── ships by villages, islands with forts and castles, under the sky, in lakes and rivers
	rng=R(11); fp={r['structure']:(float(r['median_x'])*float(r['median_z']))**.5 for r in csv.DictReader(open(OUT+'structure_footprints.csv'))}; ports=Counter()
	def off(rng,X,Z,lo,hi,n,kind,gap=60):                                                   # n ships off the nearest shore of a place on land
		m=np.argwhere(s[(b0:=box_(X,Z,900))]&(shore[b0]>=lo)&(shore[b0]<=hi)); m=m+[b0[0].start,b0[1].start]
		if not len(m): return []
		e=np.hypot(m[:,0]*F-HZ-Z,m[:,1]*F-HX-X); m=m[e<=e.min()+140]; g=[]
		for _ in range(80):
			if len(g)>=n: break
			c=m[rng.integers(len(m))]; a,c=c[1]*F+10-HX,c[0]*F+10-HZ
			if safe(a,c,kind) and all(np.hypot(a-u[1],c-u[2])>=gap for u in g): g.append((kind,a,c))
		return g
	box_=lambda X,Z,r:(slice(max(int(Z+HZ-r)//F,0),min(int(Z+HZ+r)//F+1,H)),slice(max(int(X+HX-r)//F,0),min(int(X+HX+r)//F+1,W)))
	for r in SM.place(w,K,False,only=('settlements',)):
		a=r[2]
		if at(s,r[3],r[4]) or a not in fp: continue
		size='town' if 'town' in r[1] or 'fortified' in a else 'large' if fp[a]>=125 else 'medium' if fp[a]>=60 else 'small'
		if size=='small' or at(inland,r[3],r[4])>fp[a]/2+60: continue
		g=off(rng,r[3],r[4],60,160,PORT[size],'villager'); ports[size]+=1; g and I.append(('ships off a village',g,len(g)>1))
	inner=[]                                                                                # forts inland: only the distance counts here
	for r in csv.DictReader(open(OUT+'structure_meta_points.csv')):
		if int(r['seed'])!=no or r['kind'] not in ('fort','castle'): continue
		X,Z=int(r['x']),int(r['z']); k=r['kind']; isle='island' in r['note']
		if k=='castle' and not isle: continue
		if k=='fort' and not isle and at(inland,X,Z)>COASTAL: inner.append((X,Z)); continue
		I.append((k+(' island' if isle else ' at the coast'),[(k,X,Z)],False)); g=off(rng,X,Z,100,240,int(rng.integers(1,4)) if k=='fort' else int(rng.integers(1,3)),'pillager' if k=='fort' else 'villager'); g and I.append(('ships off a '+k+(' island' if isle else ' at the coast'),g,len(g)>1))
	sky=z['sky']>0; SJ,sn=ndi.label(ndi.binary_dilation(sky,iterations=3)); SD=ndi.distance_transform_edt(~sky)*F; skies=[]
	for k in range(1,sn+1):
		if (sky&(SJ==k)).sum()<40: continue
		skies.append(k)
	V=[r for r in SM.place(w,K,False,only=('sky',)) if 'skyvillage' in r[2] and at(s,r[3],r[4]) and 200<=at(shore,r[3],r[4])<=1000 and at(rim,r[3],r[4])>=1500]
	for r in [V[i] for i in rng.permutation(len(V))[:SKY['villages']]]:
		u=rng.uniform(0,6.283); a,c=r[3]+np.cos(u)*130,r[4]+np.sin(u)*130
		if at(s,a,c): I.append(('sky village',[('sky',r[3],r[4])],False)); I.append(('merchants beside a sky village',[g for g in merchants(rng,a,c) if np.hypot(g[1]-r[3],g[2]-r[4])>=70],True))
	LJ,ln_=ndi.label(z['lake']); LA=np.bincount(LJ.ravel())*KM; far_=ndi.distance_transform_edt(z['lake'])
	for k in range(1,ln_+1):
		if LA[k]>=LAKE['least'] and rng.random()<LAKE['raft']: c=np.unravel_index((far_*(LJ==k)).argmax(),far_.shape); I.append(('raft on a lake',[('raft',c[1]*F+10-HX,c[0]*F+10-HZ)],False))
	RV=[]
	for i in np.unique(rv[:,2]):
		v=rv[rv[:,2]==i][:,:2]; l=float(np.hypot(*np.diff(v,axis=0).T).sum()); e=[q_ for q_ in (v[0],v[-1]) if at(inland,q_[1],q_[0])<=100]; e=min(e,key=lambda q_:np.hypot(*q_)) if e else None; RV.append((int(i),v,l,e))      # sea level rivers flow toward spawn (RIV-25): of two sea ends the nearer one is the mouth
		if l>=RIVER['large'] and rng.random()<RIVER['raft']: c=v[rng.integers(len(v)//5,len(v)*4//5)]; I.append(('raft on a river, '+('underground' if at(h,c[1],c[0])>=95 else 'open'),[('raft',float(c[1]),float(c[0]))],False))
	thin=R(18); keep_=[]; iced=Counter()                                                   # every group that lies in iced over water stays with this chance
	for g in I:
		p_=[a for a in g[1] if a[0] in ('pillager','off village','villager','raft')]
		if p_ and at(s,*p_[0][1:]) and at(icy,*p_[0][1:]):
			if thin.random()>=ICE: iced['dropped']+=1; WR=[a for a in WR if a[0]!='wreckage of a fleet' or not a[1] or min(np.hypot(b_[1]-p_[0][1],b_[2]-p_[0][2]) for b_ in a[1])>130]; continue
			iced['kept']+=1
		keep_.append(g)
	I=keep_
	# ── straits: shallow water between two opposite shores that joins two wide waters, where the way around is long
	# the added small islands (STP-225) count as water here: they turned every gap beside them into a channel of its own (STP-241)
	rng=R(12); LL,_=ndi.label(~s,np.ones((3,3))); nl=ndi.distance_transform_edt(s,return_distances=False,return_indices=True); own=LL[nl[0],nl[1]]; added=np.isin(LL,[own[cell(a,c)] for a,c in z['islets'][:,:2]]) if 'islets' in z else np.zeros(s.shape,bool); real,rshore,rshal=s,shore,shal; s=s|added; shore=ndi.distance_transform_edt(s)*F; shal=shal|added
	soft_=ndi.gaussian_filter(shore,4); G=~s[::2,::2]|~s[1::2,::2]|~s[::2,1::2]|~s[1::2,1::2]; gy,gx=G.shape; ids=np.arange(G.size).reshape(G.shape); E=[]
	for dy,dx,c in ((0,1,1.),(1,0,1.),(1,1,1.414),(1,-1,1.414)):
		a=ids[:gy-dy,max(0,-dx):gx-max(dx,0)]; b_=ids[dy:,max(dx,0):gx+min(dx,0)]; m=~G.ravel()[a]&~G.ravel()[b_]; E.append((a[m],b_[m],np.full(m.sum(),c*2*F)))
	ea,eb,ec=(np.concatenate(q_) for q_ in zip(*E)); from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import dijkstra
	c=np.argwhere(shal&(shore>=STRAIT['least']/2)&(shore<=STRAIT['widest']/2)&(shore>=ndi.maximum_filter(shore,5)-8)&(rim>=400)); t_=np.linspace(0,np.pi,24,False); far2=np.full((2,24,len(c)),9e3)      # from every middle line cell to the shore on both sides, in 24 directions
	for g_ in (0,1):
		for n,t in enumerate(t_):
			u,v=(np.sin(t),np.cos(t)) if g_==0 else (-np.sin(t),-np.cos(t))
			for k in range(1,STRAIT['widest']//F): y=np.rint(c[:,0]+u*k).astype(int).clip(0,H-1); x_=np.rint(c[:,1]+v*k).astype(int).clip(0,W-1); far2[g_,n]=np.minimum(far2[g_,n],np.where(s[y,x_],9e3,k*F))
	wide_=far2.sum(0); n=wide_.argmin(0); k=np.arange(len(c)); w_=wide_[n,k]; off_=np.abs(far2[0,n,k]-far2[1,n,k]); straits=[]; good=[]; tries=0
	for q_ in np.argsort(w_):
		y,x_=c[q_]; X,Z=x_*F+10-HX,y*F+10-HZ; v_=np.array([-np.sin(t_[n[q_]]),np.cos(t_[n[q_]])])      # along the channel, as x and z are turned
		if w_[q_]>STRAIT['widest'] or off_[q_]>.3*w_[q_] or w_[q_]<STRAIT['least'] or np.hypot(X,Z)<SAFE+150 or any(np.hypot(X-a[1],Z-a[2])<STRAIT['gap'] for a in good+straits) or tries>=60: continue
		tries+=1; d_=np.array([np.cos(t_[n[q_]]),np.sin(t_[n[q_]])]); al=np.array([-d_[1],d_[0]]); gz,gx_=np.mgrid[:gy,:gx]; px=gx_*2*F+F-HX-X; pz=gz*2*F+F-HZ-Z; shut=(np.abs(px*al[0]+pz*al[1])<=45)&(np.abs(px*d_[0]+pz*d_[1])<=w_[q_]*.75); wet=~G&~shut; ends_=[]
		for g_ in (1,-1):
			r_=(np.hypot(px-g_*al[0]*160,pz-g_*al[1]*160)+(~wet)*1e6); i=int(r_.argmin()); ends_.append(i if r_.ravel()[i]<160 else None)
		if None in ends_: continue
		keep_=wet.ravel()[ea]&wet.ravel()[eb]; way_=float(dijkstra(coo_matrix((ec[keep_],(ea[keep_],eb[keep_])),shape=(G.size,)*2).tocsr(),directed=False,indices=ends_[0],limit=6000)[ends_[1]]); J_,_=ndi.label(wet,np.ones((3,3))); size_=[float((J_==J_.ravel()[i]).sum())*KM*4 for i in ends_]
		e=(round(float(w_[q_])),X,Z,way_,y,x_,float(np.arctan2(al[1],al[0]))); straits.append(e)
		if way_>=STRAIT['detour'] and min(size_)>=STRAIT['sea']: good.append(e)
	ridge=np.argwhere(shal&(soft_==ndi.maximum_filter(soft_,15))&(shore>=FORK['open'][0])&(shore<=FORK['open'][1])&(rim>=600)); forks=[]
	for y,x_ in ridge[np.argsort(-shore[ridge[:,0],ridge[:,1]])]:
		X,Z=x_*F+10-HX,y*F+10-HZ; r_=shore[y,x_]*1.8; t=np.linspace(0,2*np.pi,180,False); wet=np.array([at(s,X+np.cos(a)*r_,Z+np.sin(a)*r_) for a in t]); k=np.flatnonzero(wet&~np.roll(wet,1)); arms=[]
		for q_ in k: m=int(np.argmin(np.roll(wet,-q_))); m*r_*2*np.pi/180>=FORK['arm'] and arms.append(float(t[q_]+m*np.pi/180))
		if len(arms)>=3 and np.hypot(X,Z)>=SAFE+150 and all(np.hypot(X-a[1],Z-a[2])>=1500 for a in forks+good): forks.append((len(arms),X,Z,arms[0],r_,[float(a) for a in arms]))
	def joins(X,Z,r_,arms):                                                                # a fork joins waters: with it closed, two of its arms have a long way around to each other; else it lies in a bay or beside an island
		gz,gx_=np.mgrid[:gy,:gx]; e=np.hypot(gx_*2*F+F-HX-X,gz*2*F+F-HZ-Z); wet=~G&(e>r_*.8); J_,_=ndi.label(wet,np.ones((3,3))); keep_=wet.ravel()[ea]&wet.ravel()[eb]; M_=coo_matrix((ec[keep_],(ea[keep_],eb[keep_])),shape=(G.size,)*2).tocsr(); ends_=[]
		for a in arms:
			i=int((np.hypot(gx_*2*F+F-HX-X-np.cos(a)*r_*1.1,gz*2*F+F-HZ-Z-np.sin(a)*r_*1.1)+(~wet)*1e6).argmin())
			if (J_==J_.ravel()[i]).sum()*KM*4>=STRAIT['sea']: ends_.append(i)
		return len(ends_)>=3 and max(dijkstra(M_,directed=False,indices=ends_[k],limit=6000)[j] for k in range(len(ends_)) for j in ends_[:k])>=STRAIT['detour']
	forks=[a[:4] for a in forks if joins(a[1],a[2],a[4],a[5])]
	s,shore,shal=real,rshore,rshal
	some=lambda a,share:[a[i] for i in rng.permutation(len(a))[:max(1,round(len(a)*share))]]      # a fixed share per world, at least one
	picked=[]
	for q_ in sorted(good,key=lambda a:(-a[3],a[0])):
		if len(picked)<max(1,round(len(good)*STRAIT['share'])) and all(np.hypot(q_[1]-a[1],q_[2]-a[2])>=STRAIT['between'] for a in picked): picked.append(q_)
	shut_=[('strait',q_[1],q_[2],q_[6]) for q_ in picked]+[('fork',q_[1],q_[2],q_[3]) for q_ in some(forks,FORK['share'])]; ends=[]
	for i,v,l,e in RV:
		if l<RIVER['large'] or e is None: continue
		m=np.argwhere(s&(shore>=100)&(shore<=200)); k=m[np.hypot(m[:,0]*F+10-HZ-e[0],m[:,1]*F+10-HX-e[1]).argmin()]; X,Z=k[1]*F+10-HX,k[0]*F+10-HZ
		if np.hypot(X-e[1],Z-e[0])<500 and np.hypot(X,Z)>=SAFE+150: ends.append(('river mouth',X,Z,float(np.arctan2(Z-e[0],X-e[1]))))
	shut_+=some(ends,FORK['mouth']); I=[g for g in I if 'off a village' not in g[0] or g[1][0][0]!='off village' or all(np.hypot(g[1][0][1]-a[1],g[1][0][2]-a[2])>=600 for a in shut_)]      # a blockade takes the place of pillagers off a village beside it
	head={}
	for what,X,Z,turn in shut_:
		if turn is None:                                                                      # along the channel: across the shortest line from shore to shore
			turn=min((sum(next((k for k in range(1,200) if not at(s|added,X+np.cos(t)*k*10*g_,Z+np.sin(t)*k*10*g_)),900) for g_ in (1,-1)),t) for t in np.linspace(0,np.pi,24,False))[1]+np.pi/2
		v_=np.array([np.cos(turn),np.sin(turn)]); d_=np.array([-v_[1],v_[0]]); n=int(FLEET[0]+rng.binomial(FLEET[1]-FLEET[0],.6)); g=[]; side=rng.choice((1,-1)); q_=[]
		for k in range(n):                                                                    # staggered, all parallel, some the other way round
			for _ in range(40):
				P_=(np.array([X,Z])+v_*((k-(n-1)/2)*BLOCK['step']+rng.uniform(-1,1)*BLOCK['jitter'])+d_*side*(1 if k%2 else -1)*rng.uniform(20,max(60,min(.6*at(shore,X,Z),130))))
				if at(s,*P_) and at(shore,*P_)>=STRAIT['land'] and safe(*P_,'pillager') and all(np.hypot(P_[0]-a[1],P_[1]-a[2])>=BLOCK['gap'] for a in g): g.append(('pillager',float(P_[0]),float(P_[1]))); head[g[-1][1:]]=turn+(np.pi if k%2 else 0)*(k!=3); break
		for way in (1,-1):
			for _ in range(int(rng.integers(4,8))):
				P_=np.array([X,Z])+v_*rng.uniform(120,420)*way+d_*rng.normal(0,90)
				if at(s,*P_): q_.append(piece(rng,'partial' if rng.random()<.35 else 'debris',*P_))
		I.append(('blockade, '+what,g,True)); WR.append(('wrecks at a blockade, '+what,q_,True))
	# ── raiding parties: villagers caught by pillagers in deep sea, whole wrecks below
	rng=R(15); tk=Near(); [tk.add(*a) for a in inner]; [tk.add(a[1],a[2]) for g in I for a in g[1] if a[0] in ('pillager','off village','fort')]; gone=Counter(); want=int(rng.integers(RAID['n'][0],RAID['n'][1]+1)); open_=np.argwhere(deep&(rim>=500)&(shore>=400)&(~icy|(rng.random(s.shape)<ICE))); got=[]
	for c in open_[rng.permutation(len(open_))[:4000]]:
		if len(got)>=want: break
		X,Z=c[1]*F+10-HX,c[0]*F+10-HZ
		if np.hypot(X,Z)<SAFE or not tk.free(X,Z,700) or not all(np.hypot(X-a,Z-b_)>=RAID['apart'] for a,b_ in got): continue
		got.append((X,Z)); n=[int(rng.integers(a,b_+1)) for a,b_ in (RAID['villager'],RAID['pillager'],RAID['sunk'])]; ice=bool(at(icy,X,Z)); g=[]
		for q_,lo,hi,gap_,kind in ((n[0],0,60,40,None),(n[1],50,RAID['reach'],50,'pillager'),(n[2],20,120,30,('full','sunk'))):
			for _ in range(q_): g=around(rng,(X,Z),1,lo,hi,gap_,kind or ('villager' if ice or rng.random()<.5 else 'raft'),g)
		I.append(('raiding party',g,True)); WR.append(('whole wrecks at a raiding party',[a for a in g if a[0]==('full','sunk')],True))
	BED=SI.sea(no); drifted=Counter(); roof=SD<=DRIFT['sky']
	def drift(parts,least):                                                                  # off the ravines, in the same depth of sea
		out=[]
		for j,a in enumerate(parts):
			d_=least(a)
			boat_=isinstance(a[0],str)
			if d_ and at(s,a[1],a[2]) and (BED['tree'].query(a[1:])[0]<d_ or boat_ and at(roof,a[1],a[2])):
				rest=[b_ for k_,b_ in enumerate(parts) if k_!=j and k_>j]+out; rest=[b_ for b_ in rest if b_[0]!='village']; was=at(deep,a[1],a[2]); q_=None
				for l in range(DRIFT['step'],DRIFT['most']+1,DRIFT['step']):
					c=[(a[1]+np.cos(u)*l,a[2]+np.sin(u)*l) for u in np.linspace(0,2*np.pi,max(8,l//6),False)]; c=[p_ for p_ in c if abs(p_[0])<HX-20 and abs(p_[1])<HZ-20 and at(s,*p_) and at(deep,*p_)==was and not (boat_ and at(roof,*p_)) and at(shore,*p_)>=min(40,at(shore,a[1],a[2])) and all(np.hypot(p_[0]-b_[1],p_[1]-b_[2])>=(18 if 'raft' in (a[0],b_[0]) else 34) for b_ in rest)]
					c=[p_ for p_,e in zip(c,BED['tree'].query(c)[0]) if e>=d_] if c else c
					if c: q_=c[0]; break
				k_=a[0] if isinstance(a[0],str) else 'wreck'; drifted[k_+(' moved' if q_ else ' left out')]+=1
				if (a[1],a[2]) in head: t_=head.pop((a[1],a[2])); q_ and head.__setitem__(tuple(map(float,q_)),t_)
				if not q_: continue
				a=(a[0],float(q_[0]),float(q_[1]))
			out.append(a)
		return out
	boat=lambda a:DRIFT['raft'] if a[0]=='raft' else DRIFT['ship'] if a[0] in ('pillager','off village','villager') else DRIFT['wreck'] if a[0]==('full','sunk') else 0
	I=[(g[0],q_,g[2]) for g in I if (q_:=drift(g[1],boat))]
	foe=('pillager','off village','fort'); foes=[a[1:] for g in I for a in g[1] if a[0] in foe]+inner; FT=cKDTree(foes); keep_=[]
	for g in I:                                                                            # the villagers give way
		if not any(a[0] in foe for a in g[1]) and any(a[0] in ('villager','raft') and FT.query(a[1:])[0]<AVOID[a[0]] for a in g[1]): gone[g[0]]+=1
		else: keep_.append(g)
	I=keep_; n=Counter('pillager' if a[0]=='off village' else a[0] for g in I for a in g[1]); near_={k:round(min(FT.query(a[1:])[0] for g in I if g[0]!='raiding party' for a in g[1] if a[0]==k)) for k in AVOID}
	most=dict(ships={k:n[k] for k in SHIPS},parties=got,given_way=gone,nearest_foe=near_,raft_starts=RS,forts_inland=len(inner),foe_to_spawn=round(min(np.hypot(*a) for a in foes)),outer=round(float(np.mean([abs(a[1])>HZ*2/3 for a in foes])),2),far_side=round(float(np.mean([abs(a[0])>=LAND_END for a in foes])),2))
	# ── rivers and lakes: debris on the bed, wrecks at the mouths of the largest
	rng=R(13); mouths=[]
	for k in range(1,ln_+1):
		c=np.argwhere(LJ==k); [WR.append(('debris in a lake',[(('debris','sunk'),q_[1]*F+10-HX,q_[0]*F+10-HZ)],False)) for q_ in c[rng.integers(0,len(c),rng.poisson(LA[k]*LAKE['debris']))]]
	for i,v,l,e in RV:
		[WR.append(('debris in a river',[(('debris','sunk'),float(q_[1]),float(q_[0]))],False)) for q_ in v[rng.integers(0,len(v),rng.poisson(l/RIVER['every']))]]
		if e is None: continue
		c=np.argwhere(s&(shore<=40)); c=c[np.hypot(c[:,0]*F+10-HZ-e[0],c[:,1]*F+10-HX-e[1]).argmin()]; X,Z=c[1]*F+10-HX,c[0]*F+10-HZ; b0=box_(X,Z,320); m=np.argwhere(s[b0]); u=m[shore[b0][s[b0]]>=np.percentile(shore[b0][s[b0]],70)].mean(0)+[b0[0].start,b0[1].start]; mouths.append((i,X,Z,l,float(np.arctan2(u[0]-c[0],u[1]-c[1]))))
		if l>=RIVER['large']:
			g=[]
			for size,(lo,hi) in (('debris',MOUTH['debris']),('partial',MOUTH['partial'])):
				for _ in range(int(rng.integers(lo,hi))):
					for t in range(30):
						r_=MOUTH['reach']*rng.random()**.8; a=mouths[-1][4]+rng.normal(0,.7); P_=(X+np.cos(a)*r_,Z+np.sin(a)*r_)
						if at(s,*P_) and abs(P_[0])<HX and abs(P_[1])<HZ and all(np.hypot(P_[0]-q_[1],P_[1]-q_[2])>=24 for q_ in g): g.append(((size,'sunk'),*P_)); break
			WR.append(('wrecks at a river mouth',g,True))
	sand=~s&(fm[bio]=='Sand')&(inland>=150)&(h<=110)&(rim>=400); stranded=spots(rng,sand.astype(float),int(rng.integers(*STRANDED)),2500,Near(),'desert wrecks') if sand.any() else []; WR+=[('buried in the desert',[(('full','beached'),*c)],False) for c in stranded]
	# ── graveyards: 1 to 3 around some unique islands by size, a few at corals and high cliffs
	rng=R(5); J,n=ndi.label(~s,np.ones((3,3))); A=np.bincount(J.ravel())*KM; A[0]=0; box=ndi.find_objects(J); U=[]; centers=[]; taken=Near()
	for k in range(1,n+1):
		if .1<=A[k]<2:                                        # the small outer islands of the rare ones are none themselves (STP-225)
			m=J[box[k-1]]==k; t=short[np.bincount(bio[box[k-1]][m],minlength=len(short)).argmax()]
			if t in UNIQUE: U.append((k,UNIQUE[t],float(A[k])))
	keep=rng.random(len(U))<GRAVE['some']
	while keep.sum()<min(3,len(U)): keep[rng.integers(len(U))]=True
	for (k,t,a),on in zip(U,keep):
		if not on: continue
		d=ndi.distance_transform_edt(J!=k)*F; m=1 if a<.35 else 2 if a<.8 else 3; yy,xx_=np.nonzero(J==k); c=(yy.mean(),xx_.mean()); C0=np.argwhere(s&(d>=150)&(d<=450)&(rim>=300)); an=np.arctan2(C0[:,0]-c[0],C0[:,1]-c[1]); t0=rng.uniform(0,6.283)
		for q in range(m):
			e=np.abs((an-t0-q*6.283/m+np.pi)%(2*np.pi)-np.pi); S=C0[e<.45]; S=S if len(S) else C0[[e.argmin()]]; p=S[rng.integers(len(S))]; centers.append((p[1]*F-HX,p[0]*F-HZ,t,k)); taken.add(*centers[-1][:2])
	zones=[('Coral reef',reef&(shore>=200)),('Cliffs',shal&(C<=300)&(shore>=120))]; zones=[q for q in zones if q[1].any()]
	for q in range(GRAVE['others']):
		t,m=zones[q%len(zones)]; p=spots(rng,(m&(rim>=300)).astype(float),1,1800,taken,t); centers+=[(*a,t,-len(centers)-1) for a in p]
	graves=[]
	for X0,Z0,t,isl in centers:
		g=[]; n=int(rng.integers(*GRAVE['n']))
		for _ in range(900):
			if len(g)>=n: break
			q=rng.normal(0,GRAVE['sigma'],2); X,Z=X0+q[0],Z0+q[1]
			if np.hypot(*q)>GRAVE['reach'] or abs(X)>=HX-20 or abs(Z)>=HZ-20 or not (at(s,X,Z) or at(inland,X,Z)<=40 and at(h,X,Z)<=70 and rng.random()<.5) or not all(np.hypot(X-a[1],Z-a[2])>=34 for a in g): continue
			g.append(piece(rng,SIZES[rng.choice(3,p=GRAVE['mix'])],X,Z))
		WR.append(('graveyard',g,True)); graves.append((round(X0),round(Z0),t,len(g),isl))
	GT=cKDTree([a[1:] for g in WR if g[0]=='graveyard' for a in g[1]]); MT=cKDTree(SI.monuments(no,BED)[1]); lost=Counter(); keep_=[]      # villager ships give way to monuments and graveyards
	for g in I:
		v=[a[1:] for a in g[1] if a[0]=='villager']
		if v and g[0]!='raiding party': why='monument' if MT.query(v)[0].min()<CLEAR['monument'] else 'graveyard' if GT.query(v)[0].min()<CLEAR['grave'] else None
		else: why=None
		if why: lost[why]+=1
		else: keep_.append(g)
	I=keep_; n=Counter('pillager' if a[0]=='off village' else a[0] for g in I for a in g[1]); most['ships']={k:n[k] for k in SHIPS}; most['cleared']=dict(lost); most['iced']=dict(iced)
	# ── lone wrecks: larger ones farther out, two thirds in shallow water
	rng=R(6); wk=Near(); [wk.add(a[1],a[2]) for g in WR for a in g[1]]; most_=[a for g in WR for a in g[1] if a[0][0]!='debris' and a[0][1]!='beached' and at(s,a[1],a[2])]; gs=sum(bool(at(shal,a[1],a[2])) for a in most_); tot=sum(LONE.values()); ns=min(tot,max(0,round(SHALLOW*(tot+len(most_))-gs)))
	hump=lambda mid,width,floor:np.exp(-(np.log((shore+20)/mid)/width)**2/2)+floor; wt=dict(partial=hump(280,.65,.08),full=hump(560,.45,.04)); inner=rim>=40; share=dict(partial=.79,full=.21)      # of the shallow ones
	for k in ('full','partial'):
		a=round(ns*share[k]);
		for m,n_ in ((shal,a),(deep,max(0,LONE[k]-a))):
			for X,Z in spots(rng,np.where(m&inner,np.maximum(wt[k],PULL[k]*np.exp(-(C/PULL['reach'])**2)*(shore>=40)) if m is shal else 1.,0),n_,90,wk,k):
				g=[piece(rng,k,X,Z)]; meta=rng.random()<.3
				if meta: g+=[piece(rng,'debris',a_,c_) for _,a_,c_ in around(rng,(X,Z),int(rng.integers(1,5)),12,48,14,'x',[('x',X,Z)])[1:]]
				WR.append(('wreck with debris' if len(g)>1 else 'wreck',g,len(g)>1))
	WR=[(g[0],q_,g[2]) for g in WR if (q_:=drift(g[1],lambda a:0 if a[0][1]=='beached' or a[0][0]=='debris' and a[0][1]!='floating' else DRIFT['wreck']))]; most['ravines']=dict(drifted)
	rng=R(17); hung=[]
	for i in rng.permutation(len(BED['lines'])):
		v=BED['lines'][i]; X,Z=map(float,v[len(v)//2])
		if len(hung)>=rng.integers(HUNG[0],HUNG[1]+1): break
		if at(shore,X,Z)>=200 and wk.free(X,Z,200) and all(np.hypot(X-a,Z-c_)>=2500 for a,c_ in hung): hung.append((X,Z)); WR.append(('wreck hanging in a ravine',[(('full','sunk'),X,Z)],False))
	# ── debris: thick at the shore and along the border, a thin uneven blanket on the deep floor
	wave=np.clip(1+.55*soft(rng,60)+.25*soft(rng,18),.15,2.3); edge=np.interp(rim,EDGE,(1,0)); rate=np.where(shal,OPEN+(COAST-OPEN)*np.exp(-shore/170),DEEP*wave); rate=np.where(s&inner,np.maximum(rate,edge*BORDER*(.6+.4*wave)),0); n_=int(rate.sum()*KM); db=Near()
	WR+=[('debris',[piece(rng,'debris',X,Z)],False) for X,Z in spots(rng,rate,n_,40,db,'debris')]
	beach=(~s&(inland<=40)&(h<=70)&(C>60)).astype(float); [WR.extend(('beached',[((k,'beached'),X,Z)],False) for X,Z in spots(rng,beach,n_,45,db,'beached '+k)) for k,n_ in BEACHED.items()]
	# ── driftwood: shallow water only, by the land behind the coast
	rng=R(7); lf=fm[lb]; ln=short[lb]; warm=np.isin(base,('warm_ocean','lukewarm_ocean')); hi=warm&((lf=='Jungle')|(ln=='mangrove_swamp')); dry=np.isin(lf,('Sand','Red sand'))|(ln=='gravel_desert')
	top_=np.array([a[1:] for g in I for a in g[1]]+[a[1:] for g in WR for a in g[1] if a[0][0]!='debris' or a[0][1]!='sunk']); TT=cKDTree(top_); m=np.ones(s.shape,bool); m[((top_[:,1]+HZ)//F).astype(int).clip(0,H-1),((top_[:,0]+HX)//F).astype(int).clip(0,W-1)]=False; open_=ndi.distance_transform_edt(m)*F>=WOOD['clear']+F
	today=.5*len([r for r in SM.place(w,K,False,only=('flotsam',))])*shal.sum()/s.sum(); n_=round(today/WOOD['thin']); rt=np.where(shal&inner&open_,np.where(dry,0,np.where(hi,WOOD['high'],1.)),0); far=shore>=np.percentile(shore[rt>0],90); wd=Near()
	fl=spots(rng,rt*far,WOOD['flotillas'],1500,wd,'flotillas'); rt=rt*(.25+np.exp(-shore/350)); share_=rt[hi].sum()/rt.sum(); more=round((n_-len(fl))*share_*(WOOD['more']-1)); lone=spots(rng,rt*np.where(hi,WOOD['more'],1.),n_-len(fl)+more,45,wd,'driftwood'); DW=[('flotilla',around(rng,c,int(rng.integers(8,17)),0,26,4,'log',[('raft',*c)] if rng.random()<.5 else []),True) for c in fl]+[('driftwood',[('wood',*c)],False) for c in lone]
	rng=R(14); fans=Counter()
	for i,X,Z,l,a0 in mouths:                                                              # fans at river mouths
		k='boost' if hi[cell(X,Z)] else 'small' if z['zone'][cell(X,Z)]==2 and l>=600 and not at(dry,X,Z) else None
		if not k: continue
		o=FAN[k]; g=[]
		for _ in range(int(rng.integers(*o['n']))):
			for t in range(30):
				r_=30+(o['long']-30)*rng.random()**1.25; a=a0+rng.uniform(-1,1)*o['half']; P_=(X+np.cos(a)*r_,Z+np.sin(a)*r_)
				if abs(P_[0])<HX and abs(P_[1])<HZ and at(shal,*P_) and all(np.hypot(P_[0]-q_[1],P_[1]-q_[2])>=22 for q_ in g): g.append(('wood',*P_)); break
		if g: DW.append((('wide' if k=='boost' else 'small')+' fan at a river mouth',g,True)); fans[k]+=len(g)
	for k in skies:
		m=np.argwhere(s&(ndi.distance_transform_edt(~(sky&(SJ==k)))*F<=UNDER['skirt'])); g=[('wood',c[1]*F+rng.uniform(0,F)-HX,c[0]*F+rng.uniform(0,F)-HZ) for c in m[rng.permutation(len(m))[:int(len(m)*KM*UNDER['km2'])]]] if len(m) else []
		if g: DW.append(('under a sky island',g,False)); fans['sky']+=len(g)
	DW=[(g[0],q_,g[2]) for g in DW if (q_:=[a for a in g[1] if TT.query(a[1:])[0]>=WOOD['clear']])]
	zone=lambda c:'mangrove and jungle' if at(hi,*c) else 'other'; wood=dict(n=len(lone),before=n_-len(fl),first=round(today),high=sum(zone(c)[0]=='m' for c in lone),high_area=round(float((hi&shal).sum()/shal.sum()),3),dry_area=round(float((dry&shal).sum()/shal.sum()),3),flot_dist=[int(at(shore,*c)) for c in fl],limit=int(np.percentile(shore[rt>0],90)))
	c0=s&(shore<=250)&inner; cl=c0&(C<=250); big_=[a for g in WR if g[0]!='graveyard' for a in g[1] if a[0][0]!='debris' and a[0][1]!='beached']; most['large wrecks per km2']={t:round(sum(bool(at(m,a[1],a[2])) for a in big_)/max(m.sum()*KM,1e-9),2) for t,m in (('within 250 blocks of cliffs',cl),('of other coasts',c0&~cl))}; most['large wrecks at cliffs']=sum(bool(at(cl,a[1],a[2])) for a in big_),len(big_)
	allp=[a for g in WR for a in g[1]]; sea=[a for a in allp if a[0][1]!='beached']; fr={k:round(float(np.mean([at(shal,a[1],a[2]) for a in sea if a[0][0]==k])),2) for k in SIZES}; fr['partial and full']=round(float(np.mean([at(shal,a[1],a[2]) for a in sea if a[0][0]!='debris'])),3)
	med={k:np.percentile([at(shore,a[1],a[2]) for a in sea if a[0][0]==k and at(shal,a[1],a[2])],(10,50,90)).astype(int).tolist() for k in SIZES}
	return dict(most=most,no=no,wn=wn,sky=sky,fleets=big,ports=ports,straits=[q_[:4] for q_ in good],shut=shut_,forks=len(forks),head=head,mouths=mouths,stranded=stranded,fans=fans,z=z,x=x,base=base,reef=reef,cliff=cliff,hi=hi,dry=dry,shore=shore,inland=inland,I=I,WR=WR,DW=DW,graves=graves,grave_at=np.array([a[1:] for g in WR if g[0]=='graveyard' for a in g[1]]),BED=BED,unique=U,shallow=fr,shallow_dist=med,pieces=Counter(a[0] for a in allp),count=(Counter(g[0] for g in I),Counter(g[0] for g in WR),Counter(g[0] for g in DW)),dist={k:(len(v),int(np.median(v))) for k,v in dist.items()},names=names,moved=moved,third={'pillager, outer third north and south':np.mean([abs(a[1])>HZ*2/3 for a in pos['pillager']]).round(2),'same share of the sea':round(float((s&(np.abs(zz*F-HZ)>HZ*2/3)).sum()/s.sum()),2),'villager, middle third east to west':np.mean([abs(a[0])<HX/3 for a in pos['villager']]).round(2),'same share of the sea ':round(float((s&(np.abs(xx*F-HX)<HX/3)).sum()/s.sum()),2),'pillager deep':np.mean([at(deep,*a) for a in pos['pillager']]).round(2),'villager shallow':np.mean([at(shal,*a) for a in pos['villager']]).round(2)},wood=wood,share=round(float(deep.sum()/s.sum()),3),reef_km=round(float(reef.sum()*KM),1))
# ── drawing
fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); INK=(24,24,28); rgb=lambda h:tuple(int(h[i:i+2],16) for i in (1,3,5)); PINK=(255,92,190); RED=(226,30,30)
COL=dict(debris=(190,122,66),partial=(158,92,40),full=(112,60,22),pillager=(226,34,34),villager=(40,196,72),raft=(168,66,226),village=(255,226,40),wood=(160,98,48),log=(160,98,48)); COL['off village']=(255,146,24); COL.update(fort=(120,8,30),castle=(16,120,60),sky=(96,226,246)); AIRY=(206,170,255)
SIZE=dict(debris=6,partial=11,full=17,raft=12,pillager=12,villager=12,village=14,wood=10,log=5); SIZE['off village']=12; SIZE.update(fort=16,castle=16,sky=14); ORDER=['sky','fort','castle','log','debris','partial','full','wood','raft','villager','pillager','village','off village']
def ground(r):
	C={q['biome']:rgb(q['color']) for q in csv.DictReader(open(OUT+'map_colors.csv')) if q['biome'].endswith('ocean')}; z,x=r['z'],r['x']; a=np.zeros(x.shape+(3,),np.float32); t=np.clip(x,0,1)[...,None]; u=np.clip(x-1,0,1)[...,None]
	for n in np.unique(r['base']):
		if n in C: m=r['base']==n; s0=np.array(C[n],np.float32); s1=np.array(C['deep_'+n if n!='warm_ocean' else 'deep_lukewarm_ocean'],np.float32); a[m]=np.where(x[...,None]<1,(s0+(255-s0)*.30*(1-t))*(1-.10*t),s1*(1-.22*u))[m]
	h=z['height'].astype(np.float32); sh=np.clip((np.roll(h,1,0)-np.roll(h,-1,0)+np.roll(h,1,1)-np.roll(h,-1,1))*-.7,-16,16); g=np.repeat((172+sh)[...,None],3,2); g[z['lake']]=140; return np.where(z['sea'][...,None],a,g).clip(0,255)
EDGE_OF=dict(frozen=(255,255,255),beached=(255,214,40),floating=(255,214,40))               # all marks are squares (STP-181); the state of a wreck shows in the line around it
def mark(d,k,X,Y,s,state='sunk'):
	s+=(state in EDGE_OF)*2; a=(round(X-s/2),round(Y-s/2)); d.rectangle((*a,a[0]+s-1,a[1]+s-1),fill=COL[k],outline=EDGE_OF.get(state,INK if s>=6 else None),width=1+(state in EDGE_OF and s>=10)+(s>=18))
def picture(r,base,M,x0,z0,w,h,bpp,k=1.,reef=False):
	im=Image.fromarray(base.astype(np.uint8)).resize((int(w/bpp),int(h/bpp)),Image.NEAREST,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)); d=ImageDraw.Draw(im); pt=lambda X,Z:((X-x0)/bpp,(Z-z0)/bpp); rv=r['z']['rivers']
	for i in np.unique(rv[:,2]): v=rv[rv[:,2]==i]; d.line([pt(a[1],a[0]) for a in v],fill=(120,128,140),width=max(1,round(12/bpp)))
	if reef:
		m=np.asarray(Image.fromarray(r['reef'].astype(np.uint8)*255).resize(im.size,Image.BILINEAR,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)))>127; e=m&~ndi.binary_erosion(m,iterations=max(2,round(2*k))); a=np.asarray(im).copy(); a[e]=PINK; im=Image.fromarray(a); d=ImageDraw.Draw(im)
	m=np.asarray(Image.fromarray(r['sky'].astype(np.uint8)*255).resize(im.size,Image.BILINEAR,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)))>127
	if m.any(): e=m&~ndi.binary_erosion(m,iterations=max(2,round(2*k))); a=np.asarray(im).copy(); a[m]=a[m]*.6+np.array(AIRY)*.4; a[e]=(120,60,200); im=Image.fromarray(a); d=ImageDraw.Draw(im)
	(a,c),q=pt(0,0),SAFE/bpp; d.ellipse((a-q,c-q,a+q,c+q),outline=INK,width=6); d.ellipse((a-q+1,c-q+1,a+q-1,c+q-1),outline=(255,255,255),width=3); d.line((a-9,c,a+9,c),fill=INK,width=3); d.line((a,c-9,a,c+9),fill=INK,width=3)
	S=[]
	for g,parts,meta in M:
		q=[]
		for s,X,Z in parts: t=s if isinstance(s,str) else s[0]; q.append((t,*pt(X,Z),round(SIZE[t]*k),'sunk' if isinstance(s,str) else s[1]))
		S+=q
		if meta and q and -200<q[0][1]<im.width+200 and -200<q[0][2]<im.height+200: p=4; d.rectangle((min(a[1]-a[3]/2 for a in q)-p,min(a[2]-a[3]/2 for a in q)-p,max(a[1]+a[3]/2 for a in q)+p,max(a[2]+a[3]/2 for a in q)+p),outline=(255,255,255),width=2 if g=='graveyard' else 1)
	if bpp<2.2:                                                                            # hulls with a bow where the heading is set
		for (X,Z),t in r['head'].items():
			u,v=pt(X,Z); l,q=30/bpp,9/bpp; c,e=np.cos(t),np.sin(t); S=[a for a in S if not (abs(a[1]-u)<.01 and abs(a[2]-v)<.01)]
			if -20<u<im.width+20 and -20<v<im.height+20: d.polygon([(u+c*a-e*b_,v+e*a+c*b_) for a,b_ in ((l,0),(l*.45,q),(-l,q),(-l,-q),(l*.45,-q))],fill=COL['pillager'],outline=INK)
	for s,X,Y,n,sh in sorted(S,key=lambda a:ORDER.index(a[0])): -20<X<im.width+20 and -20<Y<im.height+20 and mark(d,s,X,Y,n,sh)
	return im
def legend(d,items,x,y,width,size,k=1.):
	x0=x; f=fo(size)
	for what,t in items:
		kind=what if isinstance(what,str) else what[0]; pad=size*2.2; n=f.getlength(t)+pad+size*1.2
		if x+n>x0+width: x=x0; y+=int(size*1.9)
		if kind in COL: mark(d,kind,x+size*.9,y+size*.6,round(SIZE[kind]*k),'sunk' if isinstance(what,str) else what[1])
		elif kind=='outline': d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=(90,120,180),outline=(255,255,255),width=2)
		elif kind=='ring': d.ellipse((x+2,y,x+size*1.5,y+size*1.3),outline=INK,width=6); d.ellipse((x+4,y+2,x+size*1.5-2,y+size*1.3-2),outline=(255,255,255),width=2)
		elif kind=='air': d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=AIRY,outline=(120,60,200),width=3)
		elif kind=='reef': d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=(90,210,230),outline=PINK,width=4)
		else: d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=what[1])
		d.text((x+pad,y),t,font=f,fill=INK); x+=n
	return y+int(size*1.9)
WRK=[(('debris','sunk'),'Debris, sunk'),(('partial','sunk'),'Partial wreck, sunk'),(('full','sunk'),'Mostly full wreck, sunk'),(('partial','frozen'),'Frozen (white line)'),(('partial','beached'),'Beached or floating (yellow line)'),('reef','Coral reef'),(('c',(214,92,92)),'High cliff coast'),('air','Sky island'),('ring','Spawn, 1,500 blocks'),('outline','One meta structure; thick: ship graveyard')]
PLACES=[('village','Coastal village'),('fort','Fort'),('castle','Castle on an island'),('sky','Sky village'),('air','Sky island'),('ring','Spawn: no pillagers within 1,500 blocks')]
def main():
	T0=time.time(); no=35; K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; K['sets']={n:K['sets'][n] for n in ('boats','settlements','flotsam','sky')}
	r=job(no,K); print('rules %.0f s'%(time.time()-T0)); b=ground(r); near=np.where(r['cliff'],np.clip(1.15-r['inland']/110,.15,1)*.85,0)[...,None]; cl=b*(1-near)+np.array(RED,np.float32)*near; coast=~r['z']['sea']&(r['inland']<=60); q=ndi.distance_transform_edt(~r['z']['sea'],return_distances=False,return_indices=True); wd=b.copy()
	for m,c in ((r['hi'],(28,120,52)),(r['dry'],(236,196,92))): wd[coast&m[q[0],q[1]]]=c
	bpp=6; W,H=int(2*HX/bpp),int(2*HZ/bpp); g=36
	def sheet(name,title,items,base,M,reef=False,labels=()):
		im=Image.new('RGB',(W+2*g,250+H+g),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,16),title,font=fo(50,True),fill=INK); y=legend(d,items,g,96,W,32,1.6); y0=250; p=picture(r,base,M,-HX,-HZ,2*HX,2*HZ,bpp,1.,reef); dr=ImageDraw.Draw(p); f=fo(30,True); im_=[]
		for X,Z,s in labels:
			l=f.getlength(s); u=min(max((X+HX)/bpp-l/2,8),W-l-8); v=(Z+HZ)/bpp-135; v=v if v>8 else v+235
			while any(abs(v-b_)<34 and abs(u-a_)<l for a_,b_ in im_): v+=36
			im_.append((u,v)); dr.text((u,v),s,font=f,fill=(255,255,255),stroke_width=4,stroke_fill=INK)
		im.paste(p,(g,y0)); d.rectangle((g-1,y0-1,g+W,y0+H),outline=INK); im.save(OUT+name); print(name,im.size,'legend to',y)
	sheet('ships_35_inhabited.png',f'Seed {no}: inhabited ships',[('pillager','Pillager ship'),('off village','Pillager ship off a coastal village'),('villager','Villager ship'),('raft','Villager raft'),(('full','sunk'),'Whole wreck at a raiding party'),*PLACES,('outline','One group')],b,r['I'])
	sheet('ships_35_wrecks.png',f'Seed {no}: wrecks',WRK,cl,r['WR'],True,[(X,Z,t) for X,Z,t in {c[4]:(c[0],c[1],c[2]) for c in r['graves'] if c[4]>0}.values()])
	sheet('ships_35_driftwood.png',f'Seed {no}: driftwood',[('wood','Driftwood, 1 to 4 logs'),('raft','Villager raft'),(('c',(28,120,52)),'Mangrove swamp or jungle at a warm sea: high rate'),(('c',(236,196,92)),'Desert: none'),(('c',(172,172,172)),'Other land: low rate'),('outline','Fan at a river mouth, or flotilla'),('air','Sky island')],wd,r['DW'])
	# close up: graveyards, cliffs, corals, border
	w=2400; c=960; G=r['graves']; I_=Counter(a[4] for a in G if a[4]>0); most=max(I_,key=I_.get); seen=Counter(); pick=[]
	for t in ('Emerald peaks','Volcano','Coral reef','Cliffs'):
		for a in G:
			if a[2]==t: pick.append((a[0],a[1],t+': 1 graveyard')); break
	B_=[a for a in G if a[4]==most]; pick.insert(0,(np.mean([a[0] for a in B_]),np.mean([a[1] for a in B_]),f'{B_[0][2]}, the largest: {len(B_)} graveyards')); pick.append((HX-w/2,-9600,'Deep sea at the world border (right edge)')); n=len(pick); rows=(n+2)//3; im=Image.new('RGB',(g+3*(c+g),270+rows*(c+66)),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,14),f'Seed {no}: wrecks from close up',font=fo(44,True),fill=INK); legend(d,WRK,g,84,im.width-2*g,27,1.4)
	for m,(X,Z,t) in enumerate(pick):
		x0=min(max(X-w/2,-HX),HX-w); z0=min(max(Z-w/2,-HZ),HZ-w); x,y=g+m%3*(c+g),270+m//3*(c+66); im.paste(picture(r,cl,r['WR'],x0,z0,w,w,2.5,1.5,True),(x,y)); d.rectangle((x-1,y-1,x+c,y+c),outline=INK); d.text((x,y-38),t,font=fo(28,True),fill=INK)
	im.save(OUT+'ships_35_wrecks_close.png'); print(im.size)
	# the new places from close up
	G=lambda M,n:next((g for g in M if n in g[0] and g[1]),None); mid=lambda g:(np.mean([a[-2] for a in g[1]]),np.mean([a[-1] for a in g[1]])); every=r['DW']+r['WR']+r['I']; towns=[g for g in r['I'] if g[0]=='ships off a village' and len(g[1])==3]
	P_=[('Raiding party in deep sea',G(r['I'],'raiding party')),('Blockade in a strait (hulls point the way they face)',G(r['I'],'blockade, strait')),('Blockade where channels fork',G(r['I'],'blockade, fork')),('Blockade at a river mouth',G(r['I'],'blockade, river mouth')),('Wide driftwood fan, warm river mouth',G(r['DW'],'wide fan')),('Small fan, temperate river mouth',G(r['DW'],'small fan')),('Whole wreck hanging in a ravine',G(r['WR'],'hanging')),('Merchants beside a sky village',G(r['I'],'beside a sky village')),('Pillager ships at a fort island',G(r['I'],'off a fort')),('Ships off a large coastal village',towns[0] if towns else None),('Raft on a large lake',G(r['I'],'raft on a lake')),('Wreck buried in the desert',G(r['WR'],'desert'))]; P_=[(t,mid(g)) for t,g in P_ if g]
	rows=(len(P_)+2)//3; im=Image.new('RGB',(36+3*(c+36),300+rows*(c+66)),(252,252,250)); d=ImageDraw.Draw(im); d.text((36,14),f'Seed {no}: the new places from close up',font=fo(44,True),fill=INK)
	legend(d,[('pillager','Pillager ship'),('villager','Villager ship'),('raft','Villager raft'),('wood','Driftwood'),(('debris','sunk'),'Debris, sunk'),(('partial','sunk'),'Partial wreck, sunk'),(('full','beached'),'Mostly full wreck, buried')]+PLACES+[('outline','One group')],36,84,im.width-72,27,1.4)
	for m,(t,(X,Z)) in enumerate(P_):
		w_=1800; x0=min(max(X-w_/2,-HX),HX-w_); z0=min(max(Z-w_/2,-HZ),HZ-w_); x,y=36+m%3*(c+36),300+m//3*(c+66); im.paste(picture(r,b,every,x0,z0,w_,w_,w_/c,1.6),(x,y)); d.rectangle((x-1,y-1,x+c,y+c),outline=INK); d.text((x,y-38),t,font=fo(28,True),fill=INK)
	im.save(OUT+'ships_35_places_close.png'); print('places',im.size)
	# wood of the nearest coast
	n=list(WOODS); k=np.array([WOODS[a] for a in n],np.float32)[r['wn']]; a=np.where(r['z']['sea'][...,None],k*(1-.18*np.clip(r['x'][...,None]-.5,0,1))+10,np.where((r['inland']<=120)[...,None],k*.75,214)).clip(0,255).astype(np.uint8); im=Image.new('RGB',(800+72,190+2000+36),(252,252,250)); d=ImageDraw.Draw(im); d.text((36,14),f'Seed {no}: wood of the nearest coast',font=fo(34,True),fill=INK); sh=r['z']['sea']; part=[round(float((sh&(r['wn']==i)).sum()/sh.sum()*100)) for i in range(len(n))]
	legend(d,[(('c',WOODS[q]),f"{q.replace('_',' ').capitalize()} {v} %") for q,v in zip(n,part)],36,74,800,22); im.paste(Image.fromarray(a),(36,190)); im.save(OUT+'ships_35_wood.png'); print('wood',dict(zip(n,part)))
	with open(OUT+'ships_35.csv','w',newline='') as h:
		o=csv.writer(h,lineterminator='\n'); o.writerow(('map','kind','count')); [o.writerow((m,k,v)) for m,C in zip(('inhabited','wrecks','driftwood'),r['count']) for k,v in sorted(C.items())]; [o.writerow(('wreck pieces',f'{a}, {p}',r['pieces'][a,p])) for a in SIZES for p in ('sunk','floating','frozen','beached')]
	for k in ('most','share','reef_km','dist','count','pieces','shallow','shallow_dist','graves','unique','wood','names','moved','third','ports','straits','forks','shut','stranded','fans'): print(k,r[k])
	print('%.0f s'%(time.time()-T0))
if __name__=='__main__': main()
