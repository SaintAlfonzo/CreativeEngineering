# SPDX-License-Identifier: GPL-3.0-only
# trial: ships by distance from shore, river boats, boats off villages, wrecks, graveyard islands, on the sea depth of ocean_depth.py
import sys,os,csv,time; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D, ocean_count as O, structure_map as SM
from collections import Counter
from multiprocessing import Pool
from scipy.spatial import cKDTree
from PIL import Image,ImageDraw,ImageFont
ndi=D.ndi; F,HX,HZ=20,8000,20000; OUT='feature_writeup/seed_preview/'
P=lambda d:.05+.45*np.minimum(d/2000,1); V=lambda d:.04+.50*(1-np.minimum(d/1200,1))      # chance of a pillager / villager ship on a slot, by blocks from shore
KEEP=.5; WRECK=lambda d:np.interp(d,(600,1500,2500),(1,.35,.05))                          # every sea group keeps half (STP-18); wrecks mostly within 600 blocks of a coast (STP-42)
PILL={'blocky_siege:pillager_ship':1,'illager_viking_longship:illager_longship':1,'illagerwarship:warship':1,'towns_and_towers:pillager_outpost_ocean':1,'unwrecked_ships:ship':.25}
VILL={'antiquetradingship:antique_trading_ship':1,'towns_and_towers:village_ocean':1,'unwrecked_ships:ship':.75,'villager_rafts:raft_1':1,'villager_rafts:raft_2':1,'villager_rafts:raft_3':1}
UNIQUE={'volcanic_peaks':'Volcano','volcanic_crater':'Volcano','mirage_isles':'Mirage isle','scarlet_mountains':'Scarlet mountains','emerald_peaks':'Emerald peaks','mushroom_fields':'Mushroom island','warped_mesa':'Warped mesa'}
GRAVES,OTHER,RING,APART,WHOLE=3,.5,350,4000,.6           # per world; chance that the last one is an ordinary island, the others are unique ones; blocks around its shore; blocks between two; share of wrecks, rest debris
def job(q):
	no,K=q; f=D.fields(no); z=np.load(D.path(no)); x80=D.new(f)[0]; w=O.load(no); s=z['sea']; H,W=s.shape; short=np.array([n.split(':')[1] for n in w['names']]); ix={n:i for i,n in enumerate(short)}
	x=np.where(s,np.maximum(ndi.zoom(x80,4,order=1,grid_mode=True,mode='nearest'),.02),0)
	# sea biomes follow the trial depth
	oc=np.array([n.endswith('ocean') for n in short]); near=ndi.distance_transform_edt(~(oc[z['biome']]&s),return_distances=False,return_indices=True); b=z['biome'][near[0],near[1]]; flat=np.array([ix.get(n.replace('deep_',''),i) for i,n in enumerate(short)]); deep=np.array([ix.get('deep_'+n,i) for i,n in enumerate(short)]); b=flat[b]; w['biome']=B=np.where(s,np.where(x>=1,deep[b],b),z['biome'])
	shore=ndi.distance_transform_edt(s)*F; cell=lambda X,Z:(min(max(int(Z+HZ)//F,0),H-1),min(max(int(X+HX)//F,0),W-1)); at=lambda a,X,Z:a[cell(X,Z)]; R=lambda k:np.random.default_rng([no,k]); M=[]                    # M: (group, [(symbol,x,z)], meta?)
	def around(rng,c,n,lo,hi,gap,kind,got):
		for _ in range(n):
			for t in range(24):
				a,r=rng.uniform(0,6.283),rng.uniform(lo,hi); X,Z=c[0]+np.cos(a)*r,c[1]+np.sin(a)*r
				if abs(X)<HX and abs(Z)<HZ and at(s,X,Z) and all(np.hypot(X-g[1],Z-g[2])>=gap for g in got): got.append((kind() if callable(kind) else kind,X,Z)); break
		return got
	rng=R(1); dist={'pillager':[],'villager':[]}; names=Counter()
	def ship(pool,X,Z):
		n=w['names'][at(B,X,Z)]; c=[(i,v) for i,v in pool.items() if n in K['pools'].get(i,())]
		return c and c[rng.choice(len(c),p=np.array([v for _,v in c])/sum(v for _,v in c))][0]
	for cx,cz in SM.slots(f['seed'],K['sets']['boats']['p']):
		X,Z=cx*16+8,cz*16+8; u=rng.random()
		if abs(X)>=HX-128 or abs(Z)>=HZ-128 or not at(s,X,Z): continue
		d=at(shore,X,Z); k='pillager' if u<P(d) else 'villager' if u<P(d)+V(d) else None
		i=k and ship(PILL if k=='pillager' else VILL,X,Z)
		if not i: continue
		dist[k].append(d); names[i]+=1
		if k=='pillager' and 'unwrecked' not in i and rng.random()<.35: M.append(('fleet',around(rng,(X,Z),int(rng.integers(2,6)),16,100,18,lambda:'wreck' if rng.random()<.5 else 'debris',around(rng,(X,Z),int(rng.integers(1,3)),36,96,40,'pillager',[('pillager',X,Z)])),True))
		elif 'raft' in i: M.append(('convoy',around(rng,(X,Z),int(rng.integers(1,5)),10,44,12,'raft',[('raft',X,Z)]),True) if rng.random()<.3 else ('raft',[('raft',X,Z)],False))
		else: M.append((k,[(k,X,Z)],False))
	# wrecks, flotillas, monuments on their own grids, with the trial depth
	rng=R(2)
	for g,i,_,X,Z,_,_ in SM.place(w,K,False,only=('ocean_ruins','flotsam','ocean_dungeons')):
		u=rng.random(); d=at(shore,X,Z); c=(X,Z)
		if u>=KEEP*(WRECK(d) if 'wreck' in i else 1) or abs(X)>=HX-128 or abs(Z)>=HZ-128: continue
		if i.endswith('meta/shipwreck_debris'): M.append(('wreck with debris',around(rng,c,int(rng.integers(0,7)),4,30,5,'debris',around(rng,c,int(rng.integers(1,4)),6,48,22,'debris',[('wreck',X,Z)])),True))
		elif i.endswith('meta/shipwreck_graveyard'): M.append(('wreck group',around(rng,c,int(rng.integers(2,8)),20,72,24,'wreck',[('wreck',X,Z)]),True))
		elif i.startswith('revamped_shipwrecks'): M.append(('beached' if 'beached' in i else 'wreck',[('wreck',X,Z)],False))
		elif i.endswith('wreckage_ocean'): M.append(('wreckage',[('debris',X,Z)],False))
		elif i.endswith('driftwood_flotilla'): M.append(('flotilla',around(rng,c,int(rng.integers(8,17)),0,26,4,'debris',[('raft',X,Z)] if rng.random()<.25 else []),True))
		elif i.endswith('struck_monument'): M.append(('struck monument',around(rng,c,1,8,20,0,'other',[('other',X,Z)]),True))
		elif i=='minecraft:monument': M.append(('monument',[('other',X,Z)],False))
	# villages at the coast, one in five with a pillager boat off its shore
	rng=R(3); wat=np.argwhere(s&(shore>=160)&(shore<=320)); T=cKDTree(wat*F+(F/2-HZ,F/2-HX))
	for r in SM.place(w,K,False,only=('settlements',)):
		if at(s,r[3],r[4]): continue
		dd,i=T.query((r[4],r[3]))
		if dd<500: M.append(('coastal village',[('village',r[3],r[4])],False)); (rng.random()<.2) and M.append(('off village',[('off village',wat[i][1]*F+F/2-HX,wat[i][0]*F+F/2-HZ)],False))
	rng=R(4); wild=np.load(f'tools/.world_map/regions_{no}.npz')['wild']; rv=z['rivers']; i=((rv[:,0]+HZ)//F).astype(int).clip(0,H-1); j=((rv[:,1]+HX)//F).astype(int).clip(0,W-1); L=rv[wild[i,j]&(z['height'][i,j]<=68)&~s[i,j]&~ndi.binary_dilation(z['lake'],iterations=3)[i,j]]; got=[]
	for k in rng.permutation(len(L)):
		if len(got)<14 and all(np.hypot(L[k][1]-a,L[k][0]-c)>1500 for a,c in got): got.append((L[k][1],L[k][0]))
	M+=[('river',[('pillager',*p)],False) for p in got]
	# graveyard islands: mostly the unique ones
	rng=R(5); I,n=ndi.label(~s,np.ones((3,3))); A=np.bincount(I.ravel())*4e-4; A[0]=0; coast=ndi.distance_transform_edt(~np.isin(I,np.flatnonzero(A>=2)))*F; box=ndi.find_objects(I); U=[];E=[]
	for k in range(1,n+1):
		if not .02<=A[k]<2: continue
		m=I[box[k-1]]==k; c=np.bincount(z['biome'][box[k-1]][m],minlength=len(short)); t=short[c.argmax()]; zz,xx=np.nonzero(m); p=((xx.mean()+box[k-1][1].start)*F-HX,(zz.mean()+box[k-1][0].start)*F-HZ); far=coast[box[k-1]][m].min()
		if t in UNIQUE and far>=300: U.append((k,p,UNIQUE[t]))
		elif far>=500 and A[k]<=.8: E.append((k,p,t.replace('_',' ').capitalize()))
	G=[]; plain=rng.random()<OTHER; found=dict(unique=[u[2] for u in U],others=len(E))
	while len(G)<GRAVES and (U or E):
		pool=E if E and (not U or len(G)==GRAVES-1 and plain) else U; g=pool.pop(int(rng.integers(len(pool))))
		if all(np.hypot(g[1][0]-h[1][0],g[1][1]-h[1][1])>APART for h in G): G.append(g)
	graves=[]
	for k,p,t in G:
		d=ndi.distance_transform_edt(I!=k)*F; C=np.argwhere(s&(d>0)&(d<=RING)); q=1.15-d[C[:,0],C[:,1]]/RING; n=int(rng.integers(18,30)*np.clip(len(C)*4e-4/.9,.8,1.8)); S=[]
		for c in C[rng.choice(len(C),min(len(C),400),False,q/q.sum())]:
			X,Z=c[1]*F+rng.uniform(0,F)-HX,c[0]*F+rng.uniform(0,F)-HZ
			if len(S)<n and all(np.hypot(X-a[1],Z-a[2])>=26 for a in S): S.append(('wreck' if rng.random()<WHOLE else 'debris',X,Z))
		M.append(('graveyard',S,False)); graves.append((p,t,len(S),sum(a[0]=='wreck' for a in S),float(A[k])))
	c=Counter(m[0] for m in M); md={k:int(np.median(v)) for k,v in dist.items()}
	return dict(no=no,z=dict(sea=s,height=z['height'],rivers=rv,lake=z['lake']),x=x,base=short[b],M=M,graves=graves,found=found,count=c,dist={k:(len(v),md[k]) for k,v in dist.items()},ships=names,deep=round(float((x[s]>=1).mean()),3))
# ── drawing
fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); INK=(24,24,28); rgb=lambda h:tuple(int(h[i:i+2],16) for i in (1,3,5))
COL=dict(debris=(166,96,44),wreck=(160,92,40),pillager=(226,34,34),villager=(40,196,72),raft=(168,66,226),other=(255,120,200),village=(255,226,40)); COL['off village']=(255,146,24); SIZE=dict(debris=4,wreck=7,raft=5,pillager=9,villager=9,other=9,village=11); SIZE['off village']=9; ORDER=['debris','wreck','other','raft','villager','pillager','village','off village']
def ground(r):
	C={q['biome']:rgb(q['color']) for q in csv.DictReader(open(OUT+'map_colors.csv')) if q['biome'].endswith('ocean')}; z,x=r['z'],r['x']; a=np.zeros(x.shape+(3,),np.float32)
	t=np.clip(x,0,1)[...,None]; u=np.clip(x-1,0,1)[...,None]
	for n in np.unique(r['base']):
		if n not in C: continue
		m=r['base']==n; s0=np.array(C[n],np.float32); s1=np.array(C['deep_'+n if n!='warm_ocean' else 'deep_lukewarm_ocean'],np.float32); c=np.where(x[...,None]<1,(s0+(255-s0)*.30*(1-t))*(1-.10*t),s1*(1-.22*u)); a[m]=c[m]
	h=z['height'].astype(np.float32); sh=np.clip((np.roll(h,1,0)-np.roll(h,-1,0)+np.roll(h,1,1)-np.roll(h,-1,1))*-.7,-16,16); g=np.repeat((172+sh)[...,None],3,2); g[z['lake']]=140; a=np.where(z['sea'][...,None],a,g); return a.clip(0,255).astype(np.uint8)
def mark(d,k,X,Y,s):
	if k=='village':
		p=[(X+np.sin(i*np.pi/5)*(s if i%2==0 else s*.42),Y-np.cos(i*np.pi/5)*(s if i%2==0 else s*.42)) for i in range(10)]; d.polygon(p,fill=COL[k],outline=INK); return
	a=(round(X-s/2),round(Y-s/2)); e=(a[0]+s-1,a[1]+s-1); d.rectangle((*a,*e),fill=COL[k],outline=INK if s>=5 else None)
def picture(r,base,x0,z0,w,h,bpp,k=1.):                     # a part of the world, bpp blocks per pixel, symbols k times as large
	im=Image.fromarray(base).resize((int(w/bpp),int(h/bpp)),Image.NEAREST if bpp<F else Image.BOX,((x0+HX)/F,(z0+HZ)/F,(x0+w+HX)/F,(z0+h+HZ)/F)); d=ImageDraw.Draw(im); pt=lambda X,Z:((X-x0)/bpp,(Z-z0)/bpp); rv=r['z']['rivers']
	for i in np.unique(rv[:,2]): v=rv[rv[:,2]==i]; d.line([pt(a[1],a[0]) for a in v],fill=(120,128,140),width=max(1,round(12/bpp)))
	S=[]
	for g,parts,meta in r['M']:
		q=[(s,*pt(X,Z),max(2,round(SIZE[s]*k*(.8 if meta and bpp>4 else 1)))) for s,X,Z in parts]; S+=q
		if meta and q: p=3; d.rectangle((min(a[1]-a[3]/2 for a in q)-p,min(a[2]-a[3]/2 for a in q)-p,max(a[1]+a[3]/2 for a in q)+p,max(a[2]+a[3]/2 for a in q)+p),outline=(255,255,255))
	for s,X,Y,n in sorted(S,key=lambda a:ORDER.index(a[0])): -20<X<im.width+20 and -20<Y<im.height+20 and mark(d,s,X,Y,n)
	return im
LEG=[('pillager','Pillager ship'),('off village','Pillager boat at a coastal village'),('villager','Villager ship'),('raft','Villager raft'),('wreck','Wreck'),('debris','Debris'),('village','Coastal village'),('other','Other (ocean monument)')]
def legend(d,x,y,width,size):
	x0=x; f=fo(size); pad=lambda k:size*(2.3 if k=='village' else 1.6)
	for k,t in LEG+[(None,'White outline: one meta structure and its parts')]:
		n=f.getlength(t)+pad(k)+size*1.4
		if x+n>x0+width: x=x0; y+=int(size*1.8)
		if k: mark(d,k,x+(pad(k)-size*.4)/2,y+size*.6,round(SIZE[k]*size/11))
		else: d.rectangle((x,y,x+size*1.2,y+size*1.2),fill=(90,120,180),outline=(255,255,255),width=2)
		d.text((x+pad(k),y),t,font=f,fill=INK); x+=n
	return y+int(size*1.8)
def main():
	t=time.time(); K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; K['sets']={n:K['sets'][n] for n in ('boats','settlements','ocean_ruins','flotsam','ocean_dungeons')}
	with Pool(3) as Q: R=Q.map(job,[(n,K) for n in (34,35,36)])
	B=[ground(r) for r in R]; bpp=8; W,H=2*HX//bpp,2*HZ//bpp; g=36; im=Image.new('RGB',(g+3*(W+g),300+H+g),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,18),'Ships and wrecks on the approved sea depth, trial',font=fo(60,True),fill=INK); legend(d,g,108,im.width-2*g,34)
	for n,(r,b) in enumerate(zip(R,B)):
		x=g+n*(W+g); p=picture(r,b,-HX,-HZ,2*HX,2*HZ,bpp); dr=ImageDraw.Draw(p)
		for (X,Z),name,*_ in r['graves']:
			s=name+' graveyard'; f=fo(30,True); l=f.getlength(s); u,v=(X+HX)/bpp,(Z+HZ)/bpp; u=min(max(u-l/2,8),W-l-8); dr.text((u,v-140 if v>160 else v+110),s,font=f,fill=(255,255,255),stroke_width=4,stroke_fill=INK)
		im.paste(p,(x,290)); d.rectangle((x-1,289,x+W,290+H),outline=INK); d.text((x,232),f"Seed {r['no']}",font=fo(44,True),fill=INK)
	im.save(OUT+'ship_trial.png',optimize=True); print(im.size)
	w=2200; c=int(w/2.5); im=Image.new('RGB',(g+3*(c+g),210+3*(c+70)),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,14),'Graveyard islands from close up, trial',font=fo(44,True),fill=INK); legend(d,g,80,im.width-2*g,26)
	for n,(r,b) in enumerate(zip(R,B)):
		for m,((X,Z),name,k,wh,A) in enumerate(r['graves']):
			x0=min(max(X-w/2,-HX),HX-w); z0=min(max(Z-w/2,-HZ),HZ-w); x,y=g+m*(c+g),240+n*(c+62); im.paste(picture(r,b,x0,z0,w,w,2.5,1.5),(x,y)); d.rectangle((x-1,y-1,x+c,y+c),outline=INK); d.text((x,y-34),f"Seed {r['no']}: {name}, {wh} wrecks, {k-wh} debris",font=fo(25,True),fill=INK)
	im.save(OUT+'ship_graveyards.png',optimize=True); print(im.size)
	with open(OUT+'ship_trial.csv','w',newline='') as h:
		o=csv.writer(h,lineterminator='\n'); o.writerow(['kind']+[f"seed_{r['no']}" for r in R]); [o.writerow([k]+[r['count'][k] for r in R]) for k in sorted(set().union(*[r['count'] for r in R]))]
		sym=[Counter(a[0] for m in r['M'] for a in m[1]) for r in R]; [o.writerow(['symbols: '+k]+[c[k] for c in sym]) for k in ORDER]
	for r in R: print(r['no'],'deep',r['deep'],r['dist'],dict(r['count']),'\n  ',r['graves'],r['found'],'\n  ',dict(r['ships']))
	print('%.0f s'%(time.time()-t))
if __name__=='__main__': main()
