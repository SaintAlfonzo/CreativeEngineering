# SPDX-License-Identifier: GPL-3.0-only
# the rest of the sea, one family after the other. Rules: plan_structure_placement.md sections 5.8, 5.10 and 5.12 to 5.14. Counts; the one picture is the meteorite map (ocean_sites.py meteorites <seed>, STP-174)
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D
from scipy.spatial import cKDTree
ndi=D.ndi; F,HX,HZ=20,8000,20000
MONUMENT=dict(least=750,mean=1500,pull=(.03,1800,2),room=60,border=200,spawn=1000)                     # blocks between two: at least, and on average to the nearest other; chance beside the shore against far out, from how far on it is full, and how steeply it rises; the whole building and so many blocks around lie in deep sea; blocks from the border; blocks from spawn (STP-146, STP-147, STP-178)
def sea(no):
	f=D.fields(no); z=np.load(D.path(no)); s=z['sea']; H,W=s.shape; x=np.where(s,np.maximum(ndi.zoom(D.new(f)[0],4,order=1,grid_mode=True,mode='nearest'),.02),0); deep=s&(x>=1)
	zz,xx=np.mgrid[:H,:W]; rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F
	shore=ndi.distance_transform_edt(s)*F; spawn=np.hypot(xx*F+10-HX,zz*F+10-HZ); C,blob=craters(no,s,deep,x,shore,rim,spawn); deep=deep|blob>0      # the craters come first: where one reaches into shallow sea, that turns deep
	return dict(sea=s,x=x,deep=deep,shore=shore,inside=ndi.distance_transform_edt(np.pad(deep,1))[1:-1,1:-1]*F,rim=rim,W=W,spawn=spawn,craters=C,blob=blob,off=ndi.distance_transform_edt(blob==0)*F if C else None)
# impact craters (STP-173): wide and flat, in the deepest sea far from every shore
CRATER=dict(n=(3,5),km2=(.25,.6),apart=3000,spawn=1000,border=500,shore=250,shallow=2.2,wild=.45,clear=100)      # per world; area; blocks between two, from spawn, from the border, from a shore to the edge; how much slower the crater grows over shallow floor; unevenness of the edge; blocks kept free around it by everything large
def craters(no,s,deep,x,shore,rim,spawn):
	from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import dijkstra
	c=CRATER; r=np.random.default_rng([no,41]); want=int(r.integers(c['n'][0],c['n'][1]+1)); ok=deep&(rim>=c['border']+300)&(spawn>=c['spawn']+400)&(shore>=600); H,W=s.shape; blob=np.zeros(s.shape,np.uint8); out=[]
	rank=lambda a:np.argsort(np.argsort(a))/len(a); i=np.flatnonzero(ok); score=rank(np.where(rim>=1500,ndi.gaussian_filter(x,6),1.).ravel()[i])+2*rank(np.minimum(shore,rim).ravel()[i])      # the deepest and the farthest from shore at once; the border counts as a shore, or all would lie along it, where the sea is made deeper
	for k in i[np.argsort(-score)]:
		if len(out)>=want: break
		y,a=divmod(k,W)
		if any(np.hypot(y-o['cell'][0],a-o['cell'][1])*F<c['apart'] for o in out): continue
		n=45; b=(slice(max(y-n,0),min(y+n+1,H)),slice(max(a-n,0),min(a+n+1,W))); h,w=blob[b].shape; u=ndi.gaussian_filter(r.normal(size=(h,w)),5); way=np.exp(c['wild']*u/u.std())*np.where(deep[b],1.,c['shallow']); free=s[b]&(shore[b]>=c['shore'])&(rim[b]>=c['border']); I,J,V=[],[],[]; ids=np.arange(h*w).reshape(h,w)
		for dy,dx,l in ((0,1,1.),(1,0,1.),(1,1,1.414),(1,-1,1.414)): p=ids[:h-dy,max(0,-dx):w-max(0,dx)].ravel(); q=ids[dy:,max(0,dx):w-max(0,-dx)].ravel(); m=free.ravel()[p]&free.ravel()[q]; I.append(p[m]); J.append(q[m]); V.append(l*(way.ravel()[p]+way.ravel()[q])[m]/2)
		d=dijkstra(coo_matrix(tuple((np.concatenate(V),(np.concatenate(I),np.concatenate(J)))),shape=(h*w,)*2).tocsr(),False,ids[y-b[0].start,a-b[1].start]).reshape(h,w); size=r.uniform(*c['km2']); m=d<=np.sort(d.ravel())[int(size*1e6/F/F)]; m=ndi.binary_fill_holes(ndi.gaussian_filter(m.astype(float),4)>.5)&free; q=np.argwhere(m)
		blob[b][m]=len(out)+1; q=q[((q-q.mean(0))**2).sum(1).argmin()]+[b[0].start,b[1].start]; e=np.linalg.eigvalsh(np.cov(np.argwhere(m).T)); out.append(dict(cell=(y,a),low=int((np.argwhere(m)[:,0].max()+b[0].start+1)*F-HZ),at=(int(q[1]*F+10-HX),int(q[0]*F+10-HZ)),km2=float(m.sum()*F*F/1e6),long=int(4*e[1]**.5*F),wide=int(4*e[0]**.5*F),shallow=float((~deep[b][m]).mean()),shore=int(shore[b][m].min())))      # the meteorite lies in the middle
	return out,blob
def scatter(rng,rate,n,least,W):                                                         # up to n places by weight, never closer than least
	c=np.flatnonzero(rate); c=rng.choice(c,min(len(c),12000),False); order=c[np.argsort(-rng.random(len(c))**(1/rate.ravel()[c]))]; p=np.stack([(order%W)*F+10-HX,(order//W)*F+10-HZ],1); out=[]; free=np.ones(len(p),bool); i=0
	while len(out)<n and free.any(): i=int(free.argmax()); out.append(p[i]); free&=((p-p[i])**2).sum(1)>=least**2
	return np.array(out)
near=lambda p:cKDTree(p).query(p,2)[0][:,1]
def monuments(no,S,count=None):
	M=MONUMENT; d=S['shore']; rate=(M['pull'][0]+(1-M['pull'][0])*np.minimum(d/M['pull'][1],1)**M['pull'][2])*(S['inside']>=29*2**.5+M['room'])*(S['rim']>=M['border'])*(S['spawn']>=M['spawn'])*(S['off']>=CRATER['clear']+40); get=lambda n,k:scatter(np.random.default_rng([no,21,k]),rate,n,M['least'],S['W'])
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
CABIN=dict(deep=4.,gap=150)                                                           # cabins per km2 (STP-157)
KEEP=dict(site=150,town=120,small=60)                                                     # blocks between a family and those placed before it
POOL=dict(cold=dict(vanilla=.45,hopo=.5,philips=.05),warm=dict(vanilla=.4,hopo=.45,philips=.15),deepcold=dict(vanilla=.3,hopo=.3,philips=.4),deepwarm=dict(vanilla=.3,hopo=.3,philips=.4))      # small ruins by source
PHILIPS=dict(cold=(4,),warm=(4,9,10),deepcold=(1,2,3,4,5,6,7,8,11),deepwarm=(1,2,3,4,5,6,7,8,9,10,11))      # prismarine only deep, sandstone only warm; 8 holds six sandstone blocks and 10 one of prismarine, both ignored (STP-153)
def place(no,S):
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); oc=np.array([n.endswith('ocean') for n in nm]); s=z['sea']; q=ndi.distance_transform_edt(~(oc[z['biome']]&s),return_distances=False,return_indices=True); b=nm[z['biome'][q[0],q[1]]]; warm=np.isin(b,[a+n for a in ('','deep_') for n in ('lukewarm_ocean','warm_ocean')]); frozen=np.isin(b,['frozen_ocean','deep_frozen_ocean'])
	deep,d=S['deep'],S['shore']; ok=s&(d>=SHORE)&(S['rim']>=100); W=S['W']; H=s.shape[0]; km=F*F/1e6; cell=lambda p:(((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)); out={}
	def away(p,r): m=np.ones(s.shape,bool); m[cell(p)]=False; return ndi.distance_transform_edt(m)*F>=r
	n,sites,_,_=monuments(no,S); ok&=S['off']>0; r=np.random.default_rng([no,31]); f=np.zeros(len(sites),bool); f[r.permutation(len(sites))[:round(len(sites)*FORT)]]=True; out['monument'],out['fortress']=sites[~f],sites[f]
	mid=scatter(r,(deep&(S['inside']>=300)&(S['rim']>=400)&(S['off']>=TOWN['step'][1]+CRATER['clear'])&away(sites,400)).astype(float),TOWN['clusters'],TOWN['apart'],W); T=[]; good=deep&(S['inside']>=TOWN['inner'])&(d>=SHORE)&(S['off']>=CRATER['clear'])&away(sites,KEEP['site']+60); groups=[]
	for c in mid:
		g=[]
		for _ in range(300):
			if len(g)>=r.integers(TOWN['towns'][0],TOWN['towns'][1]+1): break
			a,l=r.uniform(0,6.283),r.uniform(0 if not g else TOWN['step'][0],60 if not g else TOWN['step'][1]); p=c+l*np.array([np.cos(a),np.sin(a)]); i=cell(p[None])
			if 0<=i[0][0]<H and 0<=i[1][0]<W and good[i][0] and all(np.hypot(*(p-o))>=TOWN['gap'] for o in g): g.append(p)
		T+=g; groups.append(len(g))
	out['town']=np.array(T); one=(deep&(S['inside']>=TOWN['inner'])&(d>=SHORE)&(S['off']>=CRATER['clear'])&away(np.concatenate([sites,out['town']]),400)).astype(float); out['lone town']=scatter(r,one,TOWN['lone'],600,W); big=np.concatenate([sites,out['town'],out['lone town']]); free=ok&away(big,KEEP['town']); u=ndi.gaussian_filter(r.normal(size=s.shape),SMALL['patch']/F/2.5); lump=np.exp(SMALL['uneven']*u/u.std()); lump/=lump[ok].mean()
	def spread(rate,gap): return scatter(r,rate*free,int(round(rate[ok].sum()*km)),gap,W)
	dense=np.where(deep,SMALL['deep'],SMALL['shallow'])*lump; out['ruin group']=scatter(r,(free&(dense>=np.quantile(dense[ok],1-GROUP['top']))).astype(float),GROUP['n'],GROUP['apart'],W); free&=away(out['ruin group'],KEEP['town'])
	out['small']=spread(np.where(deep,SMALL['deep'],SMALL['shallow'])*lump*ok,SMALL['gap']); free&=away(out['small'],KEEP['small'])
	out['fossil']=spread(np.where(deep,np.where(warm,FOSSIL['both'],FOSSIL['deep']),np.where(warm,FOSSIL['warm'],FOSSIL['cold']))*ok,FOSSIL['gap']); free&=away(out['fossil'],KEEP['small']); out['cabin']=spread(deep*CABIN['deep']*ok,CABIN['gap'])
	kind=np.where(deep,np.where(warm,'deepwarm','deepcold'),np.where(warm,'warm','cold')); k=kind[cell(out['small'])]; parts=dict(vanilla=0.,hopo=0.,philips=0.); each=np.zeros(12)
	for a in k:
		for v,w in POOL[a].items(): parts[v]+=w
		for v in PHILIPS[a]: each[v]+=POOL[a]['philips']/len(PHILIPS[a])
	around=round((len(sites)+len(out['town']))*np.mean(DEBRIS['n'])); ingroup=round(GROUP['n']*(1+np.mean(GROUP['small']))); met=meteorites(no,S,sites,big)
	return out,dict(around=around,ingroup=ingroup,met=met,sites=sites,fort=f,groups=groups,parts=parts,each=each,deep=deep,warm=warm,hot=np.isin(b,['warm_ocean','deep_warm_ocean']),frozen=frozen,cell=cell,d=d,ok=ok)
# meteorites besides the craters (STP-170 to STP-172)
FALL=dict(struck=(2,5),bed=(10,15),shallow=.04,gap=900,keep=250,buried=.5)                # monuments and fortresses hit per world; lone ones on the sea floor, chance in shallow sea against deep, blocks between two, blocks from monuments, fortresses, towns and craters; share that is half buried
def meteorites(no,S,sites,big):
	r=np.random.default_rng([no,61]); hit=sites[r.permutation(len(sites))[:int(r.integers(FALL['struck'][0],FALL['struck'][1]+1))]]; s=S['sea']; m=np.ones(s.shape,bool); m[((big[:,1]+HZ)//F).astype(int),((big[:,0]+HX)//F).astype(int)]=False
	rate=np.where(S['deep'],1.,FALL['shallow'])*(s&(S['shore']>=SHORE)&(S['rim']>=200)&(S['off']>=FALL['keep'])&(ndi.distance_transform_edt(m)*F>=FALL['keep'])); p=scatter(r,rate,int(r.integers(FALL['bed'][0],FALL['bed'][1]+1)),FALL['gap'],S['W']); k=np.zeros(len(p),bool); k[r.permutation(len(p))[:round(len(p)*FALL['buried'])]]=True
	return dict(struck=hit,open=p[~k],buried=p[k])
# buried treasure (STP-176): beaches, most in warm climates and on small islands
TREASURE=dict(n=60,sea=1.,temperate=.12,cold=.03,other=.06,small=25.,tiny=60.,gap=300)      # per world; weight of a sandy beach by climate, of gravel beaches and of sand at lakes and rivers; times more on islands under 0.3 km2, and under 0.03 km2 or 300 blocks and more from other land
def treasure(no,S):
	z=np.load(D.path(no)); nm=np.array([str(n).split(':')[1] for n in z['names']]); s=S['sea']; land=~s; q=ndi.distance_transform_edt(land,return_distances=False,return_indices=True); oc=np.array([n.endswith('ocean') for n in nm]); i=ndi.distance_transform_edt(~(oc[z['biome']]&s),return_distances=False,return_indices=True); b=nm[z['biome'][i[0],i[1]]]; hot=np.isin(b,[a+n for a in ('','deep_') for n in ('lukewarm_ocean','warm_ocean')]); mild=np.isin(b,['ocean','deep_ocean'])
	k=nm[z['biome']]; coast=land&(ndi.distance_transform_edt(land)*F<=60)&(z['height']<=68); sand=coast&np.isin(k,['beach','desert','ancient_sands']); gravel=coast&np.char.endswith(k,'beach')&~sand; water=z['lake'].copy(); v=z['rivers']; water[((v[:,0]+HZ)//F).astype(int).clip(0,s.shape[0]-1),((v[:,1]+HX)//F).astype(int).clip(0,s.shape[1]-1)]=True; inl=land&~coast&np.isin(k,['desert','ancient_sands','beach'])&(ndi.distance_transform_edt(~water)*F<=40)
	T=TREASURE; J,n=ndi.label(land,np.ones((3,3))); A=np.bincount(J.ravel())*4e-4; A[0]=9; a=A[J]; mul=np.where(a<.03,T['tiny'],np.where(a<.3,T['small'],1.)); w=np.where(sand,np.where(hot,T['sea'],np.where(mild,T['temperate'],T['cold'])),np.where(gravel|inl,T['other'],0.))*mul; r=np.random.default_rng([no,71]); p=scatter(r,w,T['n'],T['gap'],S['W']); c=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int)
	return p,dict(warm=int((sand&hot)[c].sum()),temperate=int((sand&mild)[c].sum()),cold=int((sand&~hot&~mild)[c].sum()),gravel=int(gravel[c].sum()),inland=int(inl[c].sum()),small_islands=int((a<.3)[c].sum())),dict(sandy_warm_km2=round(float((sand&hot).sum()*4e-4),2),sandy_mild_km2=round(float((sand&mild).sum()*4e-4),2),small_islands=int(((A[1:]<.3)).sum()))
def picture(no):                                                                          # sea floor by depth, meteorites, craters
	from PIL import Image,ImageDraw,ImageFont
	S=sea(no); o,q=place(no,S); M=q['met']; z=np.load(D.path(no)); W,H=S['W'],S['sea'].shape[0]; Q=3; P=F/Q; fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); INK=(24,24,28)
	up=lambda a:ndi.zoom(a.astype(np.float32),Q,order=1,grid_mode=True,mode='nearest'); bl=S['blob']>0; x=up(np.where(bl,np.maximum(S['x'],1),S['x'])); step=(.35,.7,1.,1.5,2.,2.7); col=np.array([(206,236,244),(168,216,236),(128,190,224),(84,148,200),(56,112,172),(36,80,142),(22,52,108)],np.float32); g=np.digitize(x,step); a=col[g]
	e=np.zeros(g.shape,bool); e[:-1]|=g[:-1]!=g[1:]; e[:,:-1]|=g[:,:-1]!=g[:,1:]; a[e]*=.86; t=np.clip(up(S['sea'])*2-.5,0,1)[...,None]; h=up(z['height']); sh=np.clip((np.roll(h,2,0)-np.roll(h,-2,0)+np.roll(h,2,1)-np.roll(h,-2,1))*-1.1,-20,20); land=np.repeat((196+sh)[...,None],3,2); a=np.where(up(S['sea'])[...,None]>.5,a,land)
	m=up(bl)>.5; a[m]=a[m]*.45+np.array((10,20,52))*.55; ed=m&~ndi.binary_erosion(m,iterations=4); a[ed]=(255,196,0); im=Image.fromarray(a.clip(0,255).astype(np.uint8)); d=ImageDraw.Draw(im); pt=lambda p:((p[0]+HX)/P,(p[1]+HZ)/P)
	def box(p,r,c,w=2): u,v=pt(p); d.rectangle((u-r,v-r,u+r,v+r),fill=c,outline=INK,width=w)
	COL=dict(monument=(70,200,170),fortress=(160,110,230),open=(255,255,255),buried=(150,92,46),crater=(255,196,0),hit=(230,36,36))
	def hit(p): u,v=pt(p); d.rectangle((u-17,v-17,u+17,v+17),outline=INK,width=8); d.rectangle((u-16,v-16,u+16,v+16),outline=COL['hit'],width=5)
	for k,f in (('monument',~q['fort']),('fortress',q['fort'])): [box(p,6,COL[k],1) for p in q['sites'][f]]
	for p in M['struck']: hit(p); box(p,8,COL['fortress' if q['fort'][(np.abs(q['sites']-p).sum(1)).argmin()] else 'monument'])
	for k in ('open','buried'): [box(p,9,COL[k],3) for p in M[k]]
	for c in S['craters']: u,v=pt(c['at']); d.ellipse((u-11,v-11,u+11,v+11),fill=COL['crater'],outline=INK,width=3); d.line((u-5,v,u+5,v),fill=INK,width=3); d.line((u,v-5,u,v+5),fill=INK,width=3); s=f"{c['long']} x {c['wide']}"; f=fo(26,True); d.text((u-f.getlength(s)/2,pt((0,c['low']))[1]+6),s,font=f,fill=(255,255,255),stroke_width=3,stroke_fill=INK)
	u,v=pt((0,0)); r=1000/P; d.ellipse((u-r,v-r,u+r,v+r),outline=INK,width=3); d.line((u-9,v,u+9,v),fill=INK,width=3); d.line((u,v-9,u,v+9),fill=INK,width=3); top=300; G=36; out=Image.new('RGB',(im.width+2*G,im.height+top+G),(252,252,250)); d=ImageDraw.Draw(out); out.paste(im,(G,top)); d.rectangle((G-1,top-1,G+im.width,top+im.height),outline=INK); d.text((G,14),f'Seed {no}: meteorites in the sea',font=fo(50,True),fill=INK)
	items=[('open',f"On the sea floor ({len(M['open'])})"),('buried',f"Partly buried ({len(M['buried'])})"),('crater',f"Impact crater ({len(S['craters'])}), length x width in blocks"),('hit',f"Struck monument or fortress ({len(M['struck'])})"),('monument',f"Monument ({int((~q['fort']).sum())})"),('fortress',f"Ocean fortress ({int(q['fort'].sum())})")]; u,v,f=G,88,fo(32)
	for k,s in items:
		l=f.getlength(s)+92
		if u+l>out.width-G: u,v=G,v+48
		if k=='crater': d.rectangle((u,v+2,u+44,v+36),fill=(30,48,92),outline=COL[k],width=4); d.ellipse((u+14,v+11,u+30,v+27),fill=COL[k],outline=INK)
		elif k=='hit': d.rectangle((u+4,v+2,u+38,v+36),outline=INK,width=8); d.rectangle((u+5,v+3,u+37,v+35),outline=COL[k],width=5); d.rectangle((u+13,v+11,u+29,v+27),fill=COL['monument'],outline=INK,width=2)
		else: d.rectangle((u+12,v+10,u+30,v+28),fill=COL[k],outline=INK,width=2)
		d.text((u+54,v),s,font=f,fill=INK); u+=l
	v+=54; u=G; f=fo(28); d.text((u,v),'Sea floor: shallow',font=f,fill=INK); u+=f.getlength('Sea floor: shallow')+12
	for i,c in enumerate(col): d.rectangle((u,v,u+70,v+34),fill=tuple(int(k) for k in c),outline=INK); u+=70+(14 if i==2 else 0)
	d.text((u+12,v),'deep. Circle: 1,000 blocks around spawn.',font=f,fill=INK); n=f'feature_writeup/seed_preview/meteorites_{no}.png'; out.save(n,optimize=True); print(n,out.size,'legend to',v+40)
if __name__=='__main__':
	if 'meteorites' in sys.argv: [picture(int(a)) for a in sys.argv[2:] or [35]]; sys.exit()
	if 'all' in sys.argv:
		for no in [int(a) for a in sys.argv[1:] if a!='all'] or [35]:
			S=sea(no); o,x=place(no,S); print('seed',no,'towns per cluster',x['groups'],'| small ruins by source',{k:round(v) for k,v in x['parts'].items()},'| Philip\'s 1 to 11',x['each'][1:].round().astype(int).tolist())
			for k,p in o.items():
				i=x['cell'](p); a=near(p); print(f"   {k:9s} {len(p):5d} | deep {x['deep'][i].mean()*100:3.0f} % warm {x['warm'][i].mean()*100:3.0f} % frozen {x['frozen'][i].mean()*100:3.0f} % | nearest same {np.percentile(a,(5,50,95)).round()} | from shore at least {x['d'][i].min():.0f}")
			q=np.concatenate([o[k] for k in ('monument','fortress','town','lone town','small','ruin group','fossil','cabin')]); a=near(q); print('   around towns, fortresses, monuments',x['around'],'small ruins; in ruin groups',x['ingroup'],'| meteorites',{k:len(v) for k,v in x['met'].items()},'| craters',[(c['at'],round(c['km2'],2),c['long'],c['wide'],'shallow %.0f %%'%(100*c['shallow']),'shore',c['shore']) for c in S['craters']]); ws=S['sea']&~S['deep']&x['hot']; R=reefs(no,ws,S['shore']); L,n=ndi.label(R); v=np.bincount(L.ravel())[1:]*4e-4; band=ws&(S['shore']>=50)&(S['shore']<=100); print('   reefs %.1f of %.1f km2 shallow warm, %d blobs, largest'%(R.sum()*4e-4,ws.sum()*4e-4,(v>.01).sum()),np.sort(v)[::-1][:5].round(2),'| only the band of 50 to 100 blocks: %.0f %%'%(100*band.sum()/max(ws.sum(),1))); print('   treasure',*treasure(no,S)[1:]); print('   all',len(q),'nearest other of any kind',np.percentile(a,(5,50,95)).round())
		sys.exit()
	for no in [int(a) for a in sys.argv[1:]] or [35]:
		S=sea(no); n,p,rate,get=monuments(no,S); a=near(p); i=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int); d=S['shore'][i]; deep=S['shore'][S['deep']]; full=len(get(999,0))
		print(f"seed {no}: {len(p)} monuments (at most {full} fit 750 apart), deep sea {S['deep'].sum()*4e-4:.0f} km2; nearest other: least {a.min():.0f}, mean {a.mean():.0f}, most {a.max():.0f}; from the shore: {np.percentile(d,(10,50,90)).round()} (deep sea itself {np.percentile(deep,(10,50,90)).round()})")
		b=[0,600,1000,1500,1e5]; km=np.histogram(deep,b)[0]*4e-4; some=[np.histogram(S['shore'][((q[:,1]+HZ)//F).astype(int),((q[:,0]+HX)//F).astype(int)],b)[0] for q in (get(n,k) for k in range(8))]; print('   per 10 km2 of deep sea up to 600, 1000, 1500 blocks from the shore and beyond, eight draws:',(np.mean(some,0)/km*10).round(1),'area',km.round())
