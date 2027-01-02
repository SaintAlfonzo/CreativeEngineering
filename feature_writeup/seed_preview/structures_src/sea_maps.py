# SPDX-License-Identifier: GPL-3.0-only
# maps of the sea of one seed on the chart of its floor: ocean biomes with temperature bands, meteorites, ruins, small finds, sea floor, close-ups (STP-174, STP-207). Rules: ocean_sites.py, ships: ocean_ships.py
# sea_maps.py [seed] [maps]: places ships first, since graveyards keep towns away and ship groups keep magma boulders away
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D, ocean_sites as O
from scipy.spatial import cKDTree
from PIL import Image,ImageDraw,ImageFont
ndi=D.ndi; F,HX,HZ=20,8000,20000; OUT='feature_writeup/seed_preview/'; INK=(24,24,28); fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n)
CORPSE=dict(n=500,deep=2/3,gap=150)                                                       # ancient corpses on the sea floor per world, 100 blocks and more from a shore (STP-189, STP-209)
GEODE=dict(monument=(4,8),fortress=(1,3),way=(35,120),open=1.)                            # prismarine geodes around each, blocks from its middle, and per km2 of other deep sea (STP-188)
BOULDER=dict(clump=(3,7),way=45,volcano=12,island=(3,8),apart=38,inside=10,deep=60,ships=100)      # boulders in a clump and its radius; clumps in the sea 500 blocks around a volcano, under each sky island (STP-240: blocks between two, and every boulder so far inside the footprint), in deep sea; blocks from ship groups, villages on the coast and straits (STP-208)
BLANKET=dict(km2=950.,uneven=.7,patch=90,gap=11,meteorite=22,thin=60)                      # half buried magma rocks all over the floor of an impact crater (STP-239): per km2 in the middle of its density, how strong and how wide the thick and thin spots are, blocks between two, blocks kept from the meteorite; they thin out over so many blocks toward the edge
FALL=dict(n=(3,7),aside=(20,55),way=34,least=12)                                          # half buried magma rocks near every other meteorite, strewn to one side and not around it (STP-238): how many, middle of the spot from the meteorite, its spread, blocks from the meteorite
KELP=dict(frozen=.30,cold=.30,temperate=.30,warm=.20,hot=.20,deep=.5,patch=70,kind=350,reef=60)      # share of the shallow sea with kelp by temperature band; the deep sea has so much of that; width of a forest and of the stretches of one kind in blocks; blocks from reefs (STP-217)
GROWS=dict(frozen=(('polar',),('polar',)),cold=(('kelp',),('polar','kelp')),temperate=(('kelp',),('kelp',)),warm=(('ochre','tongue'),('kelp','ochre')),hot=((),('ochre',)))      # what grows in the shallow and in the deep sea of every band; the line between two bands is hard (STP-236)
GRAPES=dict(n=(3,6),large=.02,gap=18)                                                     # single sea grapes in a patch of normal kelp of so many km2 and more; fewer in smaller ones, by area; blocks between two (STP-237)
THORN=dict(coast=(30,120),grave=60,monument=150,sky=40,border=(70,250))                   # thorny kelp alone grows so many blocks around: coasts of volcanoes, scarlet mountains, emerald peaks and mangrove swamps, every wreck of a graveyard, monuments and fortresses, under sky islands, along the world border; two numbers: the width wavers between them; as thick there in the deep as in the shallows (STP-218, STP-223)
BANDS=('frozen','cold','temperate','warm','hot')
SPINY=('volcanic_peaks','volcanic_crater','scarlet_mountains','emerald_peaks','mangrove_swamp')
KINDS=dict(kelp=(70,170,40),ochre=(226,196,60),polar=(60,214,150),thorny=(170,118,88),tongue=(236,84,104))
COL=dict(monument=(70,200,170),fortress=(160,110,230),town=(255,214,40),lone=(255,150,40),small=(150,150,156),around=(226,226,230),group=(96,62,40),vmagma=(228,40,24),vrest=(250,170,150),open=(255,255,255),buried=(150,92,46),crater=(255,196,0),hit=(230,36,36),fossil=(244,240,214),vfossil=(244,240,214),cabin=(122,78,44),corpse=(40,160,70),treasure=(255,196,0),geode=(60,220,214),boulder=(28,20,22),glow=(244,96,12),reef=(255,92,190),volcano=(214,92,84),sky=(206,170,255),grape=(40,60,190))
def features(no,S,x,ships,graves):                                                    # everything that only the maps need
	s,deep,d=S['sea'],S['deep'],S['shore']; W=S['W']; r=np.random.default_rng([no,101]); out={}; cell=x['cell']; ok=s&(d>=100)&(S['rim']>=60)
	def away(p,l): m=np.ones(s.shape,bool); m[cell(p)]=False; return ndi.distance_transform_edt(m)*F>=l
	n=round(CORPSE['n']*CORPSE['deep']); out['corpse']=np.concatenate([O.scatter(r,(ok&m&(S['rav']>=15)).astype(float),k,CORPSE['gap'],W) for m,k in ((deep,n),(~deep,CORPSE['n']-n))])
	g=[]; [g.extend(O.beside(r,S,x['sites'][m],[0]*int(m.sum()),GEODE[k],GEODE['way'])) for k,m in (('monument',~x['fort']),('fortress',x['fort']))]; out['geode']=np.array(g+list(O.scatter(r,(ok&deep&away(x['sites'],400)).astype(float),round(float(deep.sum())*4e-4*GEODE['open']),300,W)))
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); free=s&(d>=60)&(S['rav']>=40)&away(np.concatenate([x['sites'],x['towns']]),150)&away(ships,BOULDER['ships']+BOULDER['way']); C=[]; out['volcano']=O.peaks(z,nm)
	for m in out['volcano']: C+=list(O.scatter(r,(free&(ndi.distance_transform_edt(~m)*F<=500)).astype(float),BOULDER['volcano'],90,W))
	out['sky']=sky=z['sky']>0; J,n=ndi.label(ndi.binary_dilation(sky,iterations=3))
	B=[]; C2=[]; under=[]
	def clump(c,ok_):
		g=[c]
		for _ in range(200):
			if len(g)>=r.integers(BOULDER['clump'][0],BOULDER['clump'][1]+1): break
			p=c+r.normal(0,BOULDER['way']/2,2)
			if all(np.hypot(*(p-q))>=15 for q in g) and ok_(p): g.append(p)
		return g
	bare_of=s&away(np.concatenate([x['sites'],x['towns']]),110)&(S['rav']>=25)
	for k in range(1,n+1):                                                                # sky islands: the whole clump stays below the island
		m=sky&(J==k)
		if m.sum()<40 or not (m&s).any(): continue
		i=ndi.distance_transform_edt(np.pad(m,1))[1:-1,1:-1]*F-F/2; i=(i>=BOULDER['inside'])&bare_of; q=O.scatter(r,i.astype(float),int(r.integers(BOULDER['island'][0],BOULDER['island'][1]+1)),BOULDER['apart'],W) if i.any() else []; C2+=list(q); under.append(len(q)); hit=lambda p:bool(cell(p[None])[0][0]<s.shape[0] and i[cell(p[None])][0])
		for c in q: B+=clump(c,hit)
	C+=list(O.scatter(r,(free&deep&(S['rim']>=100)).astype(float),BOULDER['deep'],500,W))
	for c in C: B+=clump(c,lambda p:True)
	C+=C2; rocks=[]; soft=lambda b:(lambda u:u/u.std())(ndi.gaussian_filter(r.normal(size=s.shape),b/F/2)); lump=np.exp(BLANKET['uneven']*soft(BLANKET['patch'])); clear=away(np.concatenate([x['sites'],x['towns']]),90)
	for c in S['craters']:                                                                # a thin uneven blanket over the whole floor of each impact crater
		m=S['blob']==S['blob'][c['cell']]; i=ndi.distance_transform_edt(m)*F; w=lump*m*clear*np.interp(i,(0,BLANKET['thin']),(.25,1)); n_=r.poisson(BLANKET['km2']*(w/lump[m].mean()*4e-4)); g=np.argwhere(n_>0); p=np.repeat(g,n_[n_>0],0)[:,::-1]*F-np.array((HX,HZ)); p=p+r.uniform(0,F,p.shape); p=p[r.permutation(len(p))]; p=p[np.hypot(*(p-np.array(c['at'])).T)>=BLANKET['meteorite']]; T_=cKDTree(p); gone=np.zeros(len(p),bool)
		for a,b in sorted(T_.query_pairs(BLANKET['gap'])):
			if not gone[a]: gone[b]=True
		rocks+=list(p[~gone])
	n0=len(rocks); M=x['met']
	for q in np.concatenate([M['open'],M['buried']]):
		a,l=r.uniform(0,6.283),r.uniform(*FALL['aside']); mid=q+l*np.array((np.cos(a),np.sin(a))); g=[]; want=int(r.integers(FALL['n'][0],FALL['n'][1]+1))
		for _ in range(400):
			if len(g)>=want: break
			v=mid+r.normal(0,FALL['way'],2)
			if np.hypot(*(v-q))>=FALL['least'] and all(np.hypot(*(v-w_))>=12 for w_ in g): g.append(v)
		rocks+=g
	rocks=np.array(rocks); i=cell(rocks); ok_=s[i]&(S['rav'][i]>=15); rocks=rocks[ok_]; out['rock']=rocks; out['blanket']=int(ok_[:n0].sum())
	out.update(clumps=len(C),boulder=np.array(B),under=under); u,v=soft(KELP['patch']),soft(KELP['kind']); m=s&(d>=30)&(ndi.distance_transform_edt(~x['reef'])*F>=KELP['reef'])&away(x['met']['small'],O.FALL['crater'][1]/2)
	near_noise=soft(90); waver=lambda q:np.interp(near_noise,(-1.5,1.5),q)
	shoreland=~s&(ndi.distance_transform_edt(~s)*F<=60)&np.isin(nm[z['biome']],SPINY); thorn=(ndi.distance_transform_edt(~shoreland)*F<=waver(THORN['coast']))|~away(graves,THORN['grave'])|~away(x['sites'],THORN['monument'])|(ndi.distance_transform_edt(~sky)*F<=THORN['sky'])|(S['rim']<=waver(THORN['border'])); out['thorn']=thorn&s
	share=np.array([KELP[k] for k in BANDS])[S['zone']]*np.where(deep&~thorn,KELP['deep'],1.); rank=np.zeros(s.shape); rank[s]=np.argsort(np.argsort(-u[s]))/s.sum(); m&=rank<share; k=np.zeros(s.shape,np.uint8); names=list(KINDS); vr=np.zeros(s.shape); vr[s]=np.argsort(np.argsort(v[s]))/s.sum()
	for b,two in GROWS.items():
		for where,g in zip((~deep,deep),two):
			for i,a in enumerate(g): k[m&where&(S['zone']==BANDS.index(b))&(vr>=i/len(g))&(vr<=(i+1)/len(g))]=names.index(a)+1
	k[m&thorn]=names.index('thorny')+1
	P,n=ndi.label(k==names.index('kelp')+1,np.ones((3,3))); G_=[]; out['patches']=[]
	for i,b in enumerate(ndi.find_objects(P)):                                            # single sea grapes in the patches of normal kelp
		c=np.argwhere(P[b]==i+1)+[b[0].start,b[1].start]; a=len(c)*4e-4; want=int(r.integers(GRAPES['n'][0],GRAPES['n'][1]+1)); want=want if a>=GRAPES['large'] else int(r.random()<a/GRAPES['large']*want%1)+int(a/GRAPES['large']*want); g=[]
		for q in c[r.integers(0,len(c),60)]:
			if len(g)>=want: break
			p=q[::-1]*F+r.uniform(2,F-2,2)-np.array((HX,HZ))
			if all(np.hypot(*(p-w_))>=GRAPES['gap'] for w_ in g): g.append(p)
		G_+=g; out['patches'].append((a,len(g)))
	out['grape']=np.array(G_); out['kelp']=k; out['treasure']=O.treasure(no,S)[0]; return out
# ── chart
STEP=(.35,.7,1.,1.5,2.,2.7); SEA=np.array([(206,236,244),(168,216,236),(128,190,224),(84,148,200),(56,112,172),(36,80,142),(22,52,108)],np.float32)
class Chart:
	def __init__(c,no,S,e,w,box=None,bpp=20/3):                                             # box: x, z, width, height in blocks
		c.S,c.e,c.w,c.b,c.P=S,e,w,box or (-HX,-HZ,2*HX,2*HZ),bpp; W,H=(round(v/bpp) for v in c.b[2:]); c.size=(W,H)
		def up(a,order=1):
			zs,xs=(np.arange(H)+.5)*bpp+c.b[1]+HZ,(np.arange(W)+.5)*bpp+c.b[0]+HX; i,j=(zs/F-.5).clip(0,a.shape[0]-1),(xs/F-.5).clip(0,a.shape[1]-1)
			if not order: return a[np.rint(i).astype(int)][:,np.rint(j).astype(int)]
			i0,j0=np.floor(i).astype(int).clip(0,a.shape[0]-2),np.floor(j).astype(int).clip(0,a.shape[1]-2); u,v=(i-i0)[:,None].astype(np.float32),(j-j0)[None].astype(np.float32); a=a.astype(np.float32); return (a[i0][:,j0]*(1-v)+a[i0][:,j0+1]*v)*(1-u)+(a[i0+1][:,j0]*(1-v)+a[i0+1][:,j0+1]*v)*u
		c.up=up; bl=S['blob']>0; z=w['height']; g=np.digitize(up(np.where(bl,np.maximum(S['x'],1),S['x'])),STEP); a=SEA[g]; t=np.zeros(g.shape,bool); t[:-1]|=g[:-1]!=g[1:]; t[:,:-1]|=g[:,:-1]!=g[:,1:]; a[t]*=.86; h=up(z); sh=np.clip((np.roll(h,2,0)-np.roll(h,-2,0)+np.roll(h,2,1)-np.roll(h,-2,1))*-1.1,-20,20); sh[:2]=sh[-2:]=0; sh[:,:2]=sh[:,-2:]=0; land=np.repeat((196+sh)[...,None],3,2)
		v=up(np.any(e['volcano'],0)) if e['volcano'] else 0*h; land+=v[...,None]*(np.array(COL['volcano'],np.float32)-land)*.75; c.wet=up(S['sea'])>.5; a=np.where(c.wet[...,None],a,land); m=up(bl)>.5; a[m]=a[m]*.45+np.array((10,20,52))*.55; c.a=a; c.rim(m,COL['crater'],4)
	def rim(c,m,col,n): c.a[m&~ndi.binary_erosion(m,iterations=n)]=col
	def tint(c,m,col,f): c.a[m]=c.a[m]*(1-f)+np.array(col,np.float32)*f
	def sky(c): m=c.up(c.e['sky'])>.5; c.tint(m&c.wet,COL['sky'],.35); c.rim(m,(120,60,200),2)
	def start(c): c.im=Image.fromarray(c.a.clip(0,255).astype(np.uint8)); c.d=ImageDraw.Draw(c.im); return c
	def pt(c,p): return (p[0]-c.b[0])/c.P,(p[1]-c.b[1])/c.P
	def inside(c,p,m=200): return c.b[0]-m<p[0]<c.b[0]+c.b[2]+m and c.b[1]-m<p[1]<c.b[1]+c.b[3]+m
	def box(c,p,r,col,w=1,ink=INK): u,v=c.pt(p); c.d.rectangle((u-r,v-r,u+r,v+r),fill=col,outline=ink,width=w)
	def put(c,ps,k,r,w=1,ink=INK): [c.box(p,r,COL[k],w,ink) for p in ps if c.inside(p)]
	def ring(c): u,v=c.pt((0,0)); r=1000/c.P; c.d.ellipse((u-r,v-r,u+r,v+r),outline=INK,width=3); c.d.line((u-9,v,u+9,v),fill=INK,width=3); c.d.line((u,v-9,u,v+9),fill=INK,width=3)
	def small(c,M,w=3):
		for p,l in zip(M['small'],M['wide']):
			if c.inside(p): u,v=c.pt(p); r=max(l/2/c.P,13); c.d.ellipse((u-r,v-r,u+r,v+r),fill=(24,44,92),outline=COL['crater'],width=w)
	def falls(c,M,r=9): c.small(M); [c.put(M[k],k,r,3) for k in ('open','buried')]
def legend(d,items,x,y,right,size):
	x0=x; f=fo(size); q=size
	for k,s in items:
		l=f.getlength(s)+q*(17.5 if k=='depth' else 2.8)
		if x+l>right: x,y=x0,y+round(q*1.5)
		b=(x,y+1,x+q*1.35,y+q*1.15)
		if k=='crater': d.rectangle(b,fill=(30,48,92),outline=COL[k],width=4); m=((b[0]+b[2])/2,(b[1]+b[3])/2); d.rectangle((m[0]-4,m[1]-4,m[0]+4,m[1]+4),fill=COL[k],outline=INK)
		elif k=='smallcrater': d.ellipse((x+2,y+1,x+q*1.25,y+q*1.15),fill=(24,44,92),outline=COL['crater'],width=3)
		elif k=='hit': d.rectangle(b,outline=COL[k],width=5); d.rectangle((x+q*.42,y+q*.35,x+q*.93,y+q*.83),fill=COL['monument'],outline=INK)
		elif k=='depth':
			d.text((x,y),s,font=f,fill=INK); u=x+f.getlength(s)+10
			for i,c in enumerate(SEA): d.rectangle((u,y,u+q*1.7,y+q*1.1),fill=tuple(int(v) for v in c),outline=INK); u+=q*1.7+(10 if i==2 else 0)
			d.text((u+8,y),'deep',font=f,fill=INK); x+=l; continue
		elif isinstance(k,tuple): d.rectangle(b,fill=k[0],outline=k[1],width=3)
		elif k: d.rectangle((x+q*.2,y+q*.15,x+q*1.1,y+q*1.02),fill=COL[k],outline=COL['glow'] if k=='boulder' else INK,width=3 if k=='boulder' else 2)
		d.text((x+(q*1.65 if k else 0),y),s,font=f,fill=INK); x+=l
	return y+round(q*1.5)
def sheet(c,title,items,name):
	G=36; d=ImageDraw.Draw(Image.new('RGB',(9,9))); right=c.im.width+G; top=legend(d,items,G,88,right,30)+14; out=Image.new('RGB',(c.im.width+2*G,c.im.height+top+G),(252,252,250)); d=ImageDraw.Draw(out); out.paste(c.im,(G,top)); d.rectangle((G-1,top-1,G+c.im.width,top+c.im.height),outline=INK); d.text((G,14),title,font=fo(48,True),fill=INK); legend(d,items,G,88,right,30); out.save(OUT+name,optimize=True); print(name,out.size)
def main(no,which,r=None):
	if r is None:
		import ocean_ships as S_,structure_map as SM
		K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; K['sets']={n:K['sets'][n] for n in ('boats','settlements','flotsam','sky')}; r=S_.job(no,K)
	S=O.sea(no); o,x=O.place(no,S,r['grave_at']); x['towns']=np.concatenate([o['town'],o['lone town']]); M=x['met']; ships=np.array([a[1:] for g in r['I'] if g[2] or 'village' in g[0] for a in g[1]]+[q[1:3] for q in r['shut']]+[q[1:3] for q in r['straits']],float); e=features(no,S,x,ships,r['grave_at']); w=dict(height=r['z']['height']); n={k:len(v) for k,v in o.items()}; f=x['fort']; deep=S['deep']; km=4e-4; names=list(KINDS)
	at=lambda m,p:float(m[x['cell'](p)].mean()); print('corpses deep %.2f'%at(deep,e['corpse']),'geodes',len(e['geode']),'clumps',e['clumps'],'boulders',len(e['boulder']),'clumps under each sky island',e['under'],'rocks in craters',e['blanket'],'of',len(e['rock']),'sea grapes',len(e['grape']),'in',sum(a>=GRAPES['large'] for a,_ in e['patches']),'large and',sum(a<GRAPES['large'] for a,_ in e['patches']),'small patches, per large one',np.bincount([b for a,b in e['patches'] if a>=GRAPES['large']]),'cabins deep %.3f'%at(deep,o['cabin']),'treasure',len(e['treasure']),'kelp km2',{k:round(float((e['kelp']==i+1).sum()*km)) for i,k in enumerate(names)},'of',round(float(S['sea'].sum()*km))); print(n)
	T=cKDTree(e['treasure']); q=np.argwhere(S['sea'])[::50][:,::-1]*F+10.-np.array((HX,HZ)); l=T.query(q)[0]; print('treasure within 800, 2500 blocks of a place at sea: %.0f %%, %.0f %%; of a small ruin %.0f %%'%(100*(l<=800).mean(),100*(l<=2500).mean(),100*(T.query(o['small'])[0]<=2500).mean()))
	side=[('depth','Sea floor: shallow'),((COL['volcano'],INK),'Volcano'),('','Circle: 1,000 blocks around spawn')]
	def sites(c,r_): c.put(x['sites'][~f],'monument',r_,2); c.put(x['sites'][f],'fortress',r_,2)
	def craters(c,label=True):
		for k in S['craters']:
			if not c.inside(k['at']): continue
			c.box(k['at'],8,COL['crater'],2); u=c.pt(k['at'])[0]; t=f"{k['long']:,} x {k['wide']:,}"; g=fo(26,True); label and c.d.text((u-g.getlength(t)/2,c.pt((0,k['low']))[1]+6),t,font=g,fill=(255,255,255),stroke_width=3,stroke_fill=INK)
	def climate():
		N=['frozen_ocean','deep_frozen_ocean','cold_ocean','deep_cold_ocean','ocean','deep_ocean','lukewarm_ocean','deep_lukewarm_ocean','warm_ocean']; C=np.array([(214,226,250),(150,166,222),(122,164,214),(54,92,158),(96,178,226),(26,92,180),(104,222,214),(20,140,150),(250,214,110)],np.float32); z=np.load(D.path(no)); s=S['sea']; zone=z['zone']; b=np.char.replace(S['base'].astype(str),'deep_',''); k=np.zeros(s.shape,int)
		for i,a in enumerate(N[::2]): k[b==a]=2*i
		k=np.where(deep,np.minimum(k+1,7),k); part=np.bincount(k[s],minlength=9)/s.sum()*100; c=Chart(no,S,e,w); q=c.up(k,0); Z=c.up(zone,0); B=('Frozen','Cold','Temperate','Warm','Hot'); BC=[(120,96,214),(40,110,200),(44,150,70),(236,140,30),(214,40,40)]; h=c.up(w['height']); sh=np.clip((np.roll(h,2,0)-np.roll(h,-2,0)+np.roll(h,2,1)-np.roll(h,-2,1))*-1.1,-20,20); land=np.repeat((200+sh)[...,None],3,2); land=land*.72+np.array(BC,np.float32)[Z]*.28; c.a=np.where(c.wet[...,None],C[q],land)
		for i in range(5): m=Z==i; c.rim(m,BC[i],5)
		c.start(); g=fo(40,True)
		for i,t in enumerate(B):
			L,n_=ndi.label(Z==i); A=np.bincount(L.ravel())[1:]
			for j in range(n_):
				if A[j]<.012*Z.size: continue
				d=ndi.distance_transform_edt(np.pad(L[::4,::4]==j+1,1))[1:-1,1:-1]; v,u=np.unravel_index(d.argmax(),d.shape); c.d.text((min(max(u*4-g.getlength(t)/2,8),c.im.width-g.getlength(t)-8),v*4-22),t,font=g,fill=(255,255,255),stroke_width=5,stroke_fill=BC[i])
		c.ring(); sheet(c,f'Seed {no}: ocean biomes and temperature bands',[*[((tuple(int(v) for v in C[i]),INK),f"{a.replace('_',' ').capitalize()} {part[i]:.0f} %") for i,a in enumerate(N) if part[i]>=.05],*[(((255,255,255),BC[i]),f'{t} band') for i,t in enumerate(B)],('','Land: gray, tinted by its band')],f'sea_{no}_climate.png')
	if 'climate' in which: climate()
	def rocks(c):
		for p in e['rock']:
			if c.inside(p): u,v=c.pt(p); q=4 if c.P<4 else 1.6; c.d.pieslice((u-q,v-q,u+q,v+q),180,360,fill=COL['boulder'],outline=COL['glow']) if c.P<4 else c.d.ellipse((u-q,v-q,u+q,v+q),fill=COL['glow'],outline=COL['boulder'])
	if 'meteorites' in which:
		c=Chart(no,S,e,w).start(); sites(c,6)
		for p in M['struck']: u,v=c.pt(p); c.d.rectangle((u-17,v-17,u+17,v+17),outline=INK,width=8); c.d.rectangle((u-16,v-16,u+16,v+16),outline=COL['hit'],width=5); sites_=(np.abs(x['sites']-p).sum(1)).argmin(); c.box(p,8,COL['fortress' if f[sites_] else 'monument'],2)
		rocks(c); c.falls(M); craters(c); c.ring(); sheet(c,f'Seed {no}: meteorites in the sea',[('open',f"On the sea floor ({len(M['open'])})"),('buried',f"Partly buried ({len(M['buried'])})"),('smallcrater',f"{len(M['small'])} of both in a small crater, drawn larger than it is"),('crater',f"Impact crater ({len(S['craters'])}), length x width in blocks"),('boulder',f"Magma rock, half buried ({e['blanket']:,} in craters, {len(e['rock'])-e['blanket']} near meteorites)"),('hit',f"Struck monument or fortress ({len(M['struck'])})"),('monument',f"Monument ({(~f).sum()})"),('fortress',f"Ocean fortress ({f.sum()})"),*side],f'meteorites_{no}.png')
	if 'ruins' in which:
		c=Chart(no,S,e,w); c.start(); c.put(o['small'],'small',4); c.put(o['around'],'around',3); c.put(o['beside group'],'small',3)
		for p in o['ruin group']: u,v=c.pt(p); c.d.rectangle((u-11,v-11,u+11,v+11),outline=(255,255,255),width=2)
		c.put(o['ruin group'],'group',5); c.put(o['volcano rest'],'vrest',5); c.put(o['volcano magma'],'vmagma',5); c.put(o['lone town'],'lone',6,2); c.put(o['town'],'town',7,2); sites(c,9); c.ring(); sheet(c,f'Seed {no}: sea ruins, towns, monuments, fortresses',[('monument',f"Monument ({n['monument']})"),('fortress',f"Ocean fortress ({n['fortress']})"),('town',f"Sunken town ({n['town']})"),('lone',f"Lone town buildings ({n['lone town']})"),('group',f"Ruin group ({n['ruin group']})"),('small',f"Small ruin ({n['small']:,})"),('around',f"Small ruin beside a town, monument or fortress ({n['around']})"),('vmagma',f"Warm ruin with magma at a volcano ({n['volcano magma']})"),('vrest',f"Other warm ruin at a volcano ({n['volcano rest']})"),*side],f'sea_{no}_ruins.png')
	if 'finds' in which:
		c=Chart(no,S,e,w).start(); c.put(o['cabin'],'cabin',4); c.put(np.concatenate([o['fossil'],o['volcano fossil']]),'fossil',4); c.put(e['geode'],'geode',4); c.put(e['corpse'],'corpse',5); c.put(e['treasure'],'treasure',8,3); c.ring(); sheet(c,f'Seed {no}: fossils, cabins, corpses, treasure, geodes',[('treasure',f"Buried treasure ({len(e['treasure'])})"),('corpse',f"Ancient corpse ({len(e['corpse'])})"),('fossil',f"Fossil ({n['fossil']+n['volcano fossil']})"),('cabin',f"Ocean cabin ({n['cabin']})"),('geode',f"Prismarine geode ({len(e['geode'])})"),*side],f'sea_{no}_finds.png')
	def floor(c,k_=1.):
		kk=c.up(e['kelp'],0)
		for i,k in enumerate(names): c.tint((kk==i+1)&c.wet,KINDS[k],.62)
		m=(c.up(x['reef'])>.5)&c.wet; c.tint(m,COL['reef'],.45); c.rim(m,COL['reef'],max(2,round(2*k_))); c.sky(); c.start()
		if c.P<4: [c.d.ellipse((*[v-5/c.P for v in c.pt(p)],*[v+5/c.P for v in c.pt(p)]),fill=COL['boulder'],outline=COL['glow'],width=2) for p in e['boulder'] if c.inside(p)]
		else: c.put(e['boulder'],'boulder',3,1,COL['glow'])
		rocks(c)
		if c.P<4: c.put(e['grape'],'grape',5,2,(255,255,255))
		c.falls(M,8 if c.P>4 else 10); craters(c,c.P>4)
	key=[('boulder',f"Magma rocks: {len(e['boulder'])} in {e['clumps']} clumps, {e['blanket']:,} in impact craters, {len(e['rock'])-e['blanket']} near meteorites"),((COL['reef'],COL['reef']),'Coral reef'),('crater','Impact crater'),('smallcrater','Small crater'),*[((KINDS[k],INK),t) for k,t in (('polar','Polar kelp'),('kelp','Kelp'),('ochre','Ochre kelp'),('thorny','Thorny kelp'),('tongue','Tongue kelp'))],((COL['sky'],(120,60,200)),'Under a sky island')]
	if 'floor' in which: c=Chart(no,S,e,w); floor(c); c.ring(); sheet(c,f'Seed {no}: sea floor',key+side,f'sea_{no}_floor.png')
	if 'close' in which:
		W=1500; P=W/900; pick=[]; m=e['volcano'][0]; v=np.argwhere(m).mean(0); pick.append(('Volcano: ruins with magma, boulders',(v[1]*F-HX,v[0]*F-HZ)))
		R=ndi.uniform_filter(x['reef'].astype(float),45); i=np.unravel_index(R.argmax(),R.shape); pick.append(('Coral reefs in shallow warm sea',(i[1]*F-HX,i[0]*F-HZ)))
		sj,_=ndi.label(ndi.binary_dilation(e['sky'],iterations=3)); best=max(range(1,_+1),key=lambda k:(e['sky']&(sj==k)&S['sea']).sum()); i=np.argwhere((sj==best)&e['sky']).mean(0); pick.append(('Under a sky island',(i[1]*F-HX,i[0]*F-HZ)))
		p=M['small'][np.argmin(S['rav'][x['cell'](M['small'])])]; pick.append(('Meteorite in a small crater',tuple(p))); k=S['craters'][0]; pick.append((f"Impact crater, {k['long']:,} x {k['wide']:,}",k['at'])); t=cKDTree(S['lines'] and [v[0] for v in S['lines']]); b=o['town'][np.argmin(np.abs(S['inside'][x['cell'](o['town'])]-250))]; pick.append(('Sunken town near the edge of the deep sea',tuple(b))); G=36; im=Image.new('RGB',(G+3*(900+G),300+2*(900+70)),(252,252,250)); d=ImageDraw.Draw(im); d.text((G,14),f'Seed {no}: the sea floor from close up, {W:,} blocks wide each',font=fo(44,True),fill=INK)
		y=legend(d,key+[(((40,60,190),(255,255,255)),'Sea grape, one plant'),('monument','Monument'),('fortress','Ocean fortress'),('town','Sunken town'),('small','Small ruin'),('vmagma','Warm ruin with magma'),('vrest','Other warm ruin'),('fossil','Fossil'),('cabin','Cabin'),('corpse','Corpse'),('geode','Geode'),((((40,196,72)),INK),'Villager ship'),(((226,34,34),INK),'Pillager ship'),(((168,66,226),INK),'Raft')],G,84,im.width-G,26)
		for j,(t,p) in enumerate(pick):
			b=(min(max(p[0]-W/2,-HX),HX-W),min(max(p[1]-W/2,-HZ),HZ-W),W,W); c=Chart(no,S,e,w,b,P); floor(c,1.5)
			for k,key_,s_ in (('cabin','cabin',5),('fossil','fossil',5),('volcano fossil','fossil',5),('small','small',7),('around','small',7),('beside group','small',7),('ruin group','group',9),('volcano rest','vrest',8),('volcano magma','vmagma',8),('lone town','lone',14),('town','town',18)): c.put(o[k],key_,s_,2)
			c.put(e['corpse'],'corpse',5,2); c.put(e['geode'],'geode',5,2); sites(c,17)
			for g in r['I']: [c.box(a[1:],7,dict(villager=(40,196,72),raft=(168,66,226)).get(a[0],(226,34,34)),2) for a in g[1] if a[0] in ('villager','raft','pillager','off village') and c.inside(a[1:])]
			X,Y=G+j%3*(900+G),300+j//3*970; im.paste(c.im,(X,Y)); d.rectangle((X-1,Y-1,X+900,Y+900),outline=INK); d.text((X,Y-38),t,font=fo(28,True),fill=INK)
		im.save(OUT+f'sea_{no}_close.png',optimize=True); print('close',im.size,'legend to',y)
if __name__=='__main__':
	a=sys.argv[1:]; main(int(a[0]) if a and a[0].isdigit() else 35,[v for v in a if not v.isdigit()] or ['climate','meteorites','ruins','finds','floor','close'])
