# SPDX-License-Identifier: GPL-3.0-only
# trial on the approved sea depth: inhabited ships, wrecks, driftwood; one map each. Rules: plan_structure_placement.md section 5.6
import sys,os,csv,time; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D, ocean_count as O, structure_map as SM
from collections import Counter
from scipy.spatial import cKDTree
from PIL import Image,ImageDraw,ImageFont
ndi=D.ndi; F,HX,HZ=20,8000,20000; OUT='feature_writeup/seed_preview/'; KM=(F/1000)**2
SHIPS=dict(pillager=90,villager=77,raft=108)                                              # starts at sea: three quarters of the first trial (STP-85), rafts 1.5 times that (STP-90)
LEAST=dict(pillager=500,villager=0,raft=150)                                              # smallest distance from a shore
WANT=dict(pillager='deep',villager='shallow',raft=None); AGAIN=320                        # a start in the other depth gets one more try, up to so many blocks away along each axis; where that misses too it stays
CHANCE=dict(pillager=lambda d,x,z:(.1+.9*min(d/2000,1))*(.35+1.3*abs(z)/HZ),              # more far from shores and far north and south
	villager=lambda d,x,z:(.04+.50*(1-min(d/1200,1)))*(.35+1.3*(1-abs(x)/HX)),            # more near shores and near x = 0
	raft=lambda d,x,z:.35+.65*(1-min(d/3000,1)))                                          # slightly more near shores
GROUPS=dict(fleet=.35,convoy=.3,merchants=.4); OFF=dict(share=.2,fleet=.75,way=(240,420))  # share of the starts that become a group; villages with pillagers off the shore, share of fleets among them, blocks off the shore
PILL={'blocky_siege:pillager_ship':1,'illager_viking_longship:illager_longship':1,'illagerwarship:warship':1,'towns_and_towers:pillager_outpost_ocean':1,'unwrecked_ships:ship':.25}
VILL={'antiquetradingship:antique_trading_ship':1,'towns_and_towers:village_ocean':1,'unwrecked_ships:ship':.75}
UNIQUE={'volcanic_peaks':'Volcano','volcanic_crater':'Volcano','mirage_isles':'Mirage isle','scarlet_mountains':'Scarlet mountains','emerald_peaks':'Emerald peaks','mushroom_fields':'Mushroom island','warped_mesa':'Warped mesa'}
CLIFF=('white_cliffs','basalt_cliffs','stony_shore','frozen_cliffs','granite_cliffs','yosemite_cliffs','glacial_chasm')
SIZES=('debris','partial','full')
LONE=dict(partial=450,full=150); SHALLOW=2/3                                               # wrecks outside graveyards and fleets; share of all partial and full wrecks at sea that lies in shallow water
COAST=22.; OPEN=3.5; BORDER=14.; DEEP=3.5; EDGE=(600,1400)                               # debris per km²: at the shore, in shallow water away from it, at the border up to 600 blocks (normal again at 1,400), on the deep floor
BEACHED=dict(debris=450,partial=30,full=5)
GRAVE=dict(sigma=230,reach=550,n=(16,29),mix=(.40,.45,.15),some=.6,others=5)               # one graveyard: spread and largest distance in blocks, pieces, debris / partial / full; share of the unique islands that have any; graveyards elsewhere
WOOD=dict(thin=2.5,high=10.,flotillas=6)                                                  # against the first trial; rate off mangrove swamps and jungle in warm seas (others 1, deserts 0); flotillas per world
def info_noise(x,z):                                                                      # the game's Biome.BIOME_INFO_NOISE (the same in every world); checked against the 1.19.2 class
	r=SM.Rnd(2345); [(r.bits(26),r.bits(27)) for _ in range(3)]; p=list(range(256))
	for l in range(256): j=r.below(256-l); p[l],p[l+j]=p[l+j],p[l]
	p=np.array(p); G=np.array([(1,1),(-1,1),(1,-1),(-1,-1),(1,0),(-1,0),(1,0),(-1,0),(0,1),(0,-1),(0,1),(0,-1)],float); g=(3-3**.5)/6
	s=(x+z)*.5*(3**.5-1); i=np.floor(x+s).astype(int); j=np.floor(z+s).astype(int); t=(i+j)*g; a=x-(i-t); b=z-(j-t); k=(a>b).astype(int); l=1-k; Q=lambda v:p[v&255]
	c=lambda q,u,v:np.maximum(.5-u*u-v*v,0)**4*(G[q%12,0]*u+G[q%12,1]*v)
	return 70*(c(Q((i&255)+Q(j&255)),a,b)+c(Q((i&255)+k+Q((j&255)+l)),a-k+g,b-l+g)+c(Q((i&255)+1+Q((j&255)+1)),a-1+2*g,b-1+2*g))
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
	X_=(np.arange(W)*F-HX+8)/400; Z_=(np.arange(H)*F-HZ+8)/400; reef=shal&(base=='warm_ocean')&(info_noise(*np.meshgrid(X_,Z_))>0)      # corals: minecraft:warm_ocean_vegetation, 20 x noise tries per chunk
	cliff=~s&(inland<=100)&np.isin(short,CLIFF)[bio]; C=ndi.distance_transform_edt(~cliff)*F
	def around(rng,c,n,lo,hi,gap,kind,got):
		for _ in range(n):
			for t in range(24):
				a,r=rng.uniform(0,6.283),rng.uniform(lo,hi); X,Z=c[0]+np.cos(a)*r,c[1]+np.sin(a)*r
				if abs(X)<HX and abs(Z)<HZ and at(s,X,Z) and all(np.hypot(X-g[1],Z-g[2])>=gap for g in got): got.append((kind() if callable(kind) else kind,X,Z)); break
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
		n=w['names'][at(B,X,Z)]; c=[(i,v) for i,v in pool.items() if n in K['pools'].get(i,())]
		return c and c[rng.choice(len(c),p=np.array([v for _,v in c])/sum(v for _,v in c))][0]
	def where(rng,size,X,Z):                                                               # position of a piece
		if not at(s,X,Z): return 'beached'
		if at(deep,X,Z): u=rng.random(); return 'frozen' if at(base,X,Z)=='frozen_ocean' and u<.2 else 'floating' if u>.94 else 'sunk'
		u=rng.random(); return 'frozen' if at(base,X,Z)=='frozen_ocean' and u<.45 else 'floating' if u>1-dict(debris=.35,partial=.12,full=.06)[size] else 'sunk'
	piece=lambda rng,size,X,Z:((size,where(rng,size,X,Z)),X,Z)
	def fleet(rng,X,Z,sym):
		g=around(rng,(X,Z),int(rng.integers(1,3)),36,96,40,sym,[(sym,X,Z)]); m=len(g); g=around(rng,(X,Z),int(rng.integers(2,6)),16,100,18,'x',g); WR.append(('wreckage of a fleet',[piece(rng,'partial' if rng.random()<.5 else 'debris',a,c) for _,a,c in g[m:]],True)); return g[:m]
	SL=[]; moved=Counter()
	for cx,cz in SM.slots(f['seed'],K['sets']['boats']['p']):
		X,Z=cx*16+8,cz*16+8
		if abs(X)>=HX-128 or abs(Z)>=HZ-128 or not at(s,X,Z): continue
		o={}
		for k in SHIPS:
			a,c,m=X,Z,None
			if WANT[k]:
				m=deep if WANT[k]=='deep' else shal
				if at(m,X,Z): m=None
				else:
					u,v=X+rng.uniform(-AGAIN,AGAIN),Z+rng.uniform(-AGAIN,AGAIN)
					if abs(u)<HX-128 and abs(v)<HZ-128 and at(m,u,v): a,c=u,v
					m=(a,c)!=(X,Z)
			d=at(shore,a,c); o[k]=(a,c,d,CHANCE[k](d,a,c) if d>=LEAST[k] else 0.,m)
		SL.append(o)
	up={k:n/sum(o[k][3] for o in SL) for k,n in SHIPS.items()}
	for o in SL:
		u=rng.random(); q=0.; k=None
		for t in SHIPS:
			q+=up[t]*o[t][3]
			if u<q: k=t; break
		if not k: continue
		X,Z,d,_,m=o[k]; moved[k,{None:'right depth at once',True:'moved',False:'stayed'}[m]]+=1
		if k=='raft': I.append(('raft convoy',around(rng,(X,Z),int(rng.integers(1,5)),10,44,12,'raft',[('raft',X,Z)]),True) if rng.random()<GROUPS['convoy'] else ('raft',[('raft',X,Z)],False)); dist[k].append(d); continue
		i=ship(PILL if k=='pillager' else VILL,X,Z)
		if not i: continue
		dist[k].append(d); names[i]+=1; pos[k].append((X,Z))
		if k=='pillager': I.append(('pillager fleet',fleet(rng,X,Z,'pillager'),True) if 'unwrecked' not in i and rng.random()<GROUPS['fleet'] else (k,[(k,X,Z)],False))
		elif 'village_ocean' in i: g=around(rng,(X,Z),int(rng.integers(1,3)),85,130,60,'villager',[('villager',X,Z)]); I.append(('floating market',around(rng,(X,Z),int(rng.integers(2,5)),60,110,20,'raft',g),True))
		elif rng.random()<GROUPS['merchants']: g=around(rng,(X,Z),int(rng.integers(1,3)),55,110,55,'villager',[('villager',X,Z)]); I.append(('merchant convoy',around(rng,(X,Z),int(rng.integers(0,3)),25,80,20,'raft',g),True))
		else: I.append((k,[(k,X,Z)],False))
	rng=R(3); wat=np.argwhere(s&(shore>=OFF['way'][0])&(shore<=OFF['way'][1])&(rim>=200)); T=cKDTree(wat*F+(F/2-HZ,F/2-HX))
	for r in SM.place(w,K,False,only=('settlements',)):
		if at(s,r[3],r[4]): continue
		dd,i=T.query((r[4],r[3]))
		if dd>=600: continue
		I.append(('coastal village',[('village',r[3],r[4])],False)); a,c=wat[i][1]*F+F/2-HX,wat[i][0]*F+F/2-HZ
		if rng.random()<OFF['share']: I.append(('pillager fleet off a village',fleet(rng,a,c,'off village'),True) if rng.random()<OFF['fleet'] else ('pillager ship off a village',[('off village',a,c)],False))
	rng=R(4); wild=np.load(f'tools/.world_map/regions_{no}.npz')['wild']; rv=z['rivers']; i=((rv[:,0]+HZ)//F).astype(int).clip(0,H-1); j=((rv[:,1]+HX)//F).astype(int).clip(0,W-1); L=rv[wild[i,j]&(h[i,j]<=68)&~s[i,j]&~ndi.binary_dilation(z['lake'],iterations=3)[i,j]]; got=[]
	for k in rng.permutation(len(L)):
		if len(got)<10 and all(np.hypot(L[k][1]-a,L[k][0]-c)>1500 for a,c in got): got.append((L[k][1],L[k][0]))
	I+=[('river',[('pillager',*p)],False) for p in got]
	# ── graveyards: 1 to 3 around some unique islands by size, a few at corals and high cliffs
	rng=R(5); J,n=ndi.label(~s,np.ones((3,3))); A=np.bincount(J.ravel())*KM; A[0]=0; box=ndi.find_objects(J); U=[]; centers=[]; taken=Near()
	for k in range(1,n+1):
		if .02<=A[k]<2:
			m=J[box[k-1]]==k; t=short[np.bincount(bio[box[k-1]][m],minlength=len(short)).argmax()]
			if t in UNIQUE: U.append((k,UNIQUE[t],float(A[k])))
	keep=rng.random(len(U))<GRAVE['some']
	while keep.sum()<min(3,len(U)): keep[rng.integers(len(U))]=True
	for (k,t,a),on in zip(U,keep):
		if not on: continue
		d=ndi.distance_transform_edt(J!=k)*F; m=1 if a<.35 else 2 if a<.8 else 3; yy,xx_=np.nonzero(J==k); c=(yy.mean(),xx_.mean()); C0=np.argwhere(s&(d>=150)&(d<=450)&(rim>=300)); an=np.arctan2(C0[:,0]-c[0],C0[:,1]-c[1]); t0=rng.uniform(0,6.283)
		for q in range(m):
			e=np.abs((an-t0-q*6.283/m+np.pi)%(2*np.pi)-np.pi); S=C0[e<.45]; S=S if len(S) else C0[[e.argmin()]]; p=S[rng.integers(len(S))]; centers.append((p[1]*F-HX,p[0]*F-HZ,t,k)); taken.add(*centers[-1][:2])
	zones=[('Coral reef',reef&(shore>=200)),('Cliffs',shal&(C<=450)&(shore>=120))]; zones=[q for q in zones if q[1].any()]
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
	# ── lone wrecks: larger ones farther out, two thirds in shallow water
	rng=R(6); wk=Near(); [wk.add(a[1],a[2]) for g in WR for a in g[1]]; big=[a for g in WR for a in g[1] if a[0][0]!='debris' and a[0][1]!='beached']; gs=sum(bool(at(shal,a[1],a[2])) for a in big); tot=sum(LONE.values()); ns=min(tot,max(0,round(SHALLOW*(tot+len(big))-gs)))
	hump=lambda mid,width,floor:np.exp(-(np.log((shore+20)/mid)/width)**2/2)+floor; wt=dict(partial=hump(280,.65,.08),full=hump(560,.45,.04)); inner=rim>=40; share=dict(partial=.79,full=.21)      # of the shallow ones
	for k in ('full','partial'):
		a=round(ns*share[k]); 
		for m,n_ in ((shal,a),(deep,max(0,LONE[k]-a))):
			for X,Z in spots(rng,np.where(m&inner,wt[k] if m is shal else 1.,0),n_,90,wk,k):
				g=[piece(rng,k,X,Z)]; meta=rng.random()<.3
				if meta: g+=[piece(rng,'debris',a_,c_) for _,a_,c_ in around(rng,(X,Z),int(rng.integers(1,5)),12,48,14,'x',[('x',X,Z)])[1:]]
				WR.append(('wreck with debris' if len(g)>1 else 'wreck',g,len(g)>1))
	# ── debris: thick at the shore and along the border, a thin uneven blanket on the deep floor
	wave=np.clip(1+.55*soft(rng,60)+.25*soft(rng,18),.15,2.3); edge=np.interp(rim,EDGE,(1,0)); rate=np.where(shal,OPEN+(COAST-OPEN)*np.exp(-shore/170),DEEP*wave); rate=np.where(s&inner,np.maximum(rate,edge*BORDER*(.6+.4*wave)),0); n_=int(rate.sum()*KM); db=Near()
	WR+=[('debris',[piece(rng,'debris',X,Z)],False) for X,Z in spots(rng,rate,n_,40,db,'debris')]
	beach=(~s&(inland<=40)&(h<=70)&(C>60)).astype(float); [WR.extend(('beached',[((k,'beached'),X,Z)],False) for X,Z in spots(rng,beach,n_,45,db,'beached '+k)) for k,n_ in BEACHED.items()]
	# ── driftwood: shallow water only, by the land behind the coast
	rng=R(7); land=~s&~np.isin(fm,('Coast','Water',''))[bio]; q=ndi.distance_transform_edt(~land,return_distances=False,return_indices=True); lb=bio[q[0],q[1]]; lf=fm[lb]; ln=short[lb]; warm=np.isin(base,('warm_ocean','lukewarm_ocean')); hi=warm&((lf=='Jungle')|(ln=='mangrove_swamp')); dry=np.isin(lf,('Sand','Red sand'))|(ln=='gravel_desert')
	today=.5*len([r for r in SM.place(w,K,False,only=('flotsam',))])*shal.sum()/s.sum(); n_=round(today/WOOD['thin']); rt=np.where(shal&inner,np.where(dry,0,np.where(hi,WOOD['high'],1.)),0); far=shore>=np.percentile(shore[rt>0],90); wd=Near()
	fl=spots(rng,rt*far,WOOD['flotillas'],1500,wd,'flotillas'); lone=spots(rng,rt*(.25+np.exp(-shore/350)),n_-len(fl),60,wd,'driftwood'); DW=[('flotilla',around(rng,c,int(rng.integers(8,17)),0,26,4,'log',[('raft',*c)] if rng.random()<.5 else []),True) for c in fl]+[('driftwood',[('wood',*c)],False) for c in lone]
	zone=lambda c:'mangrove and jungle' if at(hi,*c) else 'other'; wood=dict(n=n_,first=round(today),high=sum(zone(c)[0]=='m' for c in lone),high_area=round(float((hi&shal).sum()/shal.sum()),3),dry_area=round(float((dry&shal).sum()/shal.sum()),3),flot_dist=[int(at(shore,*c)) for c in fl],limit=int(np.percentile(shore[rt>0],90)))
	allp=[a for g in WR for a in g[1]]; sea=[a for a in allp if a[0][1]!='beached']; fr={k:round(float(np.mean([at(shal,a[1],a[2]) for a in sea if a[0][0]==k])),2) for k in SIZES}; fr['partial and full']=round(float(np.mean([at(shal,a[1],a[2]) for a in sea if a[0][0]!='debris'])),3)
	med={k:np.percentile([at(shore,a[1],a[2]) for a in sea if a[0][0]==k and at(shal,a[1],a[2])],(10,50,90)).astype(int).tolist() for k in SIZES}
	return dict(no=no,z=z,x=x,base=base,reef=reef,cliff=cliff,hi=hi,dry=dry,shore=shore,inland=inland,I=I,WR=WR,DW=DW,graves=graves,unique=U,shallow=fr,shallow_dist=med,pieces=Counter(a[0] for a in allp),count=(Counter(g[0] for g in I),Counter(g[0] for g in WR),Counter(g[0] for g in DW)),dist={k:(len(v),int(np.median(v))) for k,v in dist.items()},names=names,moved=moved,third={'pillager, outer third north and south':np.mean([abs(a[1])>HZ*2/3 for a in pos['pillager']]).round(2),'same share of the sea':round(float((s&(np.abs(zz*F-HZ)>HZ*2/3)).sum()/s.sum()),2),'villager, middle third east to west':np.mean([abs(a[0])<HX/3 for a in pos['villager']]).round(2),'same share of the sea ':round(float((s&(np.abs(xx*F-HX)<HX/3)).sum()/s.sum()),2),'pillager deep':np.mean([at(deep,*a) for a in pos['pillager']]).round(2),'villager shallow':np.mean([at(shal,*a) for a in pos['villager']]).round(2)},wood=wood,share=round(float(deep.sum()/s.sum()),3),reef_km=round(float(reef.sum()*KM),1))
# ── drawing
fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); INK=(24,24,28); rgb=lambda h:tuple(int(h[i:i+2],16) for i in (1,3,5)); PINK=(255,92,190); RED=(226,30,30)
COL=dict(debris=(190,122,66),partial=(158,92,40),full=(112,60,22),pillager=(226,34,34),villager=(40,196,72),raft=(168,66,226),village=(255,226,40),wood=(160,98,48),log=(160,98,48)); COL['off village']=(255,146,24)
SIZE=dict(debris=6,partial=11,full=17,raft=12,pillager=12,villager=12,village=14,wood=10,log=5); SIZE['off village']=12; ORDER=['log','debris','partial','full','wood','raft','villager','pillager','village','off village']; SHAPE=dict(sunk='circle',frozen='pentagon',beached='square',floating='square')
def ground(r):
	C={q['biome']:rgb(q['color']) for q in csv.DictReader(open(OUT+'map_colors.csv')) if q['biome'].endswith('ocean')}; z,x=r['z'],r['x']; a=np.zeros(x.shape+(3,),np.float32); t=np.clip(x,0,1)[...,None]; u=np.clip(x-1,0,1)[...,None]
	for n in np.unique(r['base']):
		if n in C: m=r['base']==n; s0=np.array(C[n],np.float32); s1=np.array(C['deep_'+n if n!='warm_ocean' else 'deep_lukewarm_ocean'],np.float32); a[m]=np.where(x[...,None]<1,(s0+(255-s0)*.30*(1-t))*(1-.10*t),s1*(1-.22*u))[m]
	h=z['height'].astype(np.float32); sh=np.clip((np.roll(h,1,0)-np.roll(h,-1,0)+np.roll(h,1,1)-np.roll(h,-1,1))*-.7,-16,16); g=np.repeat((172+sh)[...,None],3,2); g[z['lake']]=140; return np.where(z['sea'][...,None],a,g).clip(0,255)
def mark(d,k,X,Y,s,shape='square'):
	n={'circle':0,'square':4,'pentagon':5}[shape]; edge=INK if s>=6 else None; c=COL[k]; r=s/2
	if k=='village': d.polygon([(X+np.sin(i*np.pi/5)*(s if i%2==0 else s*.42),Y-np.cos(i*np.pi/5)*(s if i%2==0 else s*.42)) for i in range(10)],fill=c,outline=INK)
	elif n==0: d.ellipse((X-r,Y-r,X+r,Y+r),fill=c,outline=edge)
	elif n==5: r*=1.25; d.polygon([(X+np.sin(i*np.pi*.4)*r,Y-np.cos(i*np.pi*.4)*r) for i in range(5)],fill=c,outline=edge)
	else: a=(round(X-r),round(Y-r)); d.rectangle((*a,a[0]+s-1,a[1]+s-1),fill=c,outline=edge)
def picture(r,base,M,x0,z0,w,h,bpp,k=1.,reef=False):
	im=Image.fromarray(base.astype(np.uint8)).resize((int(w/bpp),int(h/bpp)),Image.NEAREST,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)); d=ImageDraw.Draw(im); pt=lambda X,Z:((X-x0)/bpp,(Z-z0)/bpp); rv=r['z']['rivers']
	for i in np.unique(rv[:,2]): v=rv[rv[:,2]==i]; d.line([pt(a[1],a[0]) for a in v],fill=(120,128,140),width=max(1,round(12/bpp)))
	if reef:
		m=np.asarray(Image.fromarray(r['reef'].astype(np.uint8)*255).resize(im.size,Image.BILINEAR,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)))>127; e=m&~ndi.binary_erosion(m,iterations=max(2,round(2*k))); a=np.asarray(im).copy(); a[e]=PINK; im=Image.fromarray(a); d=ImageDraw.Draw(im)
	S=[]
	for g,parts,meta in M:
		q=[]
		for s,X,Z in parts: t=s if isinstance(s,str) else s[0]; q.append((t,*pt(X,Z),round(SIZE[t]*k),'square' if isinstance(s,str) else SHAPE[s[1]]))
		S+=q
		if meta and q and -200<q[0][1]<im.width+200 and -200<q[0][2]<im.height+200: p=4; d.rectangle((min(a[1]-a[3]/2 for a in q)-p,min(a[2]-a[3]/2 for a in q)-p,max(a[1]+a[3]/2 for a in q)+p,max(a[2]+a[3]/2 for a in q)+p),outline=(255,255,255),width=2 if g=='graveyard' else 1)
	for s,X,Y,n,sh in sorted(S,key=lambda a:ORDER.index(a[0])): -20<X<im.width+20 and -20<Y<im.height+20 and mark(d,s,X,Y,n,sh)
	return im
def legend(d,items,x,y,width,size,k=1.):
	x0=x; f=fo(size)
	for what,t in items:
		kind=what if isinstance(what,str) else what[0]; pad=size*2.2; n=f.getlength(t)+pad+size*1.2
		if x+n>x0+width: x=x0; y+=int(size*1.9)
		if kind in COL: mark(d,kind,x+size*.9,y+size*.6,round(SIZE[kind]*k),'square' if isinstance(what,str) else what[1])
		elif kind=='outline': d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=(90,120,180),outline=(255,255,255),width=2)
		elif kind=='reef': d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=(90,210,230),outline=PINK,width=4)
		else: d.rectangle((x+2,y,x+size*1.6,y+size*1.2),fill=what[1])
		d.text((x+pad,y),t,font=f,fill=INK); x+=n
	return y+int(size*1.9)
WRK=[(('debris','circle'),'Debris, sunk'),(('partial','circle'),'Partial wreck, sunk'),(('full','circle'),'Mostly full wreck, sunk'),(('partial','pentagon'),'Frozen'),(('partial','square'),'Beached (on land) or floating (on water)'),('reef','Coral reef'),(('c',(214,92,92)),'High cliff coast'),('outline','One meta structure; thick: ship graveyard')]
def main():
	T0=time.time(); no=35; K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; K['sets']={n:K['sets'][n] for n in ('boats','settlements','flotsam')}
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
	sheet('ships_35_inhabited.png',f'Seed {no}: inhabited ships',[('pillager','Pillager ship'),('off village','Pillager ship off a coastal village'),('villager','Villager ship'),('raft','Villager raft'),('village','Coastal village'),('outline','One group: fleet, merchant convoy, floating market or raft convoy')],b,r['I'])
	sheet('ships_35_wrecks.png',f'Seed {no}: wrecks',WRK,cl,r['WR'],True,[(X,Z,t) for X,Z,t in {c[4]:(c[0],c[1],c[2]) for c in r['graves'] if c[4]>0}.values()])
	sheet('ships_35_driftwood.png',f'Seed {no}: driftwood',[('wood','Driftwood, 1 to 4 logs'),('raft','Villager raft'),('outline','Driftwood flotilla'),(('c',(28,120,52)),'Mangrove swamp or jungle at a warm sea: high rate'),(('c',(236,196,92)),'Desert: none'),(('c',(172,172,172)),'Other land: low rate')],wd,r['DW'])
	# close up: graveyards, cliffs, corals, border
	w=2400; c=960; G=r['graves']; I_=Counter(a[4] for a in G if a[4]>0); most=max(I_,key=I_.get); seen=Counter(); pick=[]
	for t in ('Emerald peaks','Volcano','Coral reef','Cliffs'):
		for a in G:
			if a[2]==t: pick.append((a[0],a[1],t+': 1 graveyard')); break
	B_=[a for a in G if a[4]==most]; pick.insert(0,(np.mean([a[0] for a in B_]),np.mean([a[1] for a in B_]),f'{B_[0][2]}, the largest: {len(B_)} graveyards')); pick.append((HX-w/2,-9600,'Deep sea at the world border (right edge)')); n=len(pick); rows=(n+2)//3; im=Image.new('RGB',(g+3*(c+g),270+rows*(c+66)),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,14),f'Seed {no}: wrecks from close up',font=fo(44,True),fill=INK); legend(d,WRK,g,84,im.width-2*g,27,1.4)
	for m,(X,Z,t) in enumerate(pick):
		x0=min(max(X-w/2,-HX),HX-w); z0=min(max(Z-w/2,-HZ),HZ-w); x,y=g+m%3*(c+g),270+m//3*(c+66); im.paste(picture(r,cl,r['WR'],x0,z0,w,w,2.5,1.5,True),(x,y)); d.rectangle((x-1,y-1,x+c,y+c),outline=INK); d.text((x,y-38),t,font=fo(28,True),fill=INK)
	im.save(OUT+'ships_35_wrecks_close.png'); print(im.size)
	with open(OUT+'ships_35.csv','w',newline='') as h:
		o=csv.writer(h,lineterminator='\n'); o.writerow(('map','kind','count')); [o.writerow((m,k,v)) for m,C in zip(('inhabited','wrecks','driftwood'),r['count']) for k,v in sorted(C.items())]; [o.writerow(('wreck pieces',f'{a}, {p}',r['pieces'][a,p])) for a in SIZES for p in ('sunk','floating','frozen','beached')]
	for k in ('share','reef_km','dist','count','pieces','shallow','shallow_dist','graves','unique','wood','names','moved','third'): print(k,r[k])
	print('%.0f s'%(time.time()-T0))
if __name__=='__main__': main()
