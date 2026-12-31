# SPDX-License-Identifier: GPL-3.0-only
import sys,csv,pickle,time,numpy as np
from PIL import Image,ImageDraw,ImageFont
SP=sys.argv[1]; no=int(sys.argv[2]); T0=time.time()
F=lambda k,b=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),k)
G={'Frozen sea':'#dcebf5','Cold sea':'#8fb0cc','Normal sea':'#7fa8d6','Warm sea':'#79c3cf','Deep frozen sea':'#a9c0d4','Deep cold sea':'#64839f','Deep normal sea':'#567caa','Desert':'#ecd9a0','Mesa':'#d39a78','Savanna':'#c9c08a','Jungle':'#7fae72','Forest':'#97b98a','Conifer':'#86a596','Plains':'#bdd3a0','Flowers':'#d6c3d6','Swamp':'#8f9a78','Mountain':'#b4b2ad','Snowy':'#eef1f3','Ice':'#cfe2ef','Volcanic':'#7d7478','Coast':'#e6dfc6','Rare island':'#cdb0d8'}
fam={r['biome']:(r['family'],r['subgroup']) for r in csv.DictReader(open('feature_writeup/seed_preview/biome_groups.csv'))}
M={'Sand':'Desert','Terracotta':'Mesa','Red sand':'Mesa','Savanna':'Savanna','Jungle':'Jungle','Plains':'Plains','Flower':'Flowers','Swamp':'Swamp','Rock':'Mountain','Snowy':'Snowy','Ice':'Ice','Volcanic':'Volcanic','Rare island':'Rare island','Coast':'Coast','Clearing':'Plains'}
def grp(n):
	n=n.split(':')[1]
	if n.endswith('ocean'):
		c='Frozen' if 'frozen' in n else 'Cold' if 'cold' in n else 'Warm' if 'warm' in n else 'Normal'; return ('Deep '+c.lower()+' sea') if n.startswith('deep') and c!='Warm' else c+' sea'
	f=fam.get(n); return 'Plains' if not f else 'Conifer' if f==('Forest','conifer') else 'Mountain' if f==('Forest','high') and 0 else 'Forest' if f[0]=='Forest' else M[f[0]]
z=np.load(f'{SP}/layers/seed_{no}.npz'); N=[str(v) for v in z['names']]; gr=[grp(n) for n in N]; lut=np.array([[int(G[a][i:i+2],16) for i in (1,3,5)] for a in gr],np.float32); b=z['biome']; base=lut[b]
h=z['height'].astype(np.float32); sh=np.clip((np.roll(h,1,0)-np.roll(h,-1,0)+np.roll(h,1,1)-np.roll(h,-1,1))*-1.1,-26,26); sh[z['sea']]=0; base=np.clip(base+sh[...,None],0,255); base[z['lake']]=(96,140,200)
im0=Image.fromarray(base.astype('uint8')); d=ImageDraw.Draw(im0); px=lambda p: [((x+8000)/20,(y+20000)/20) for x,y in p]
def lines(d,a,c,w): 
	for i in np.unique(a[:,2]): v=a[a[:,2]==i][:,1::-1]; d.line(px(v),fill=c,width=w,joint='curve')
lines(d,z['rivers'],(84,128,196),2)
o=pickle.load(open(SP+'/out/roll1.pkl','rb')); S=o['first'][no]; tg=o['tags']; big=tg['priority/big_settlements']|{'creativeworldgen:meta/town_villages','creativeworldgen:meta/fortified_ruins','creativeworldgen:meta/fortified_camps'}
B_,O_,A_='#257de0','#f47230','#00b894'
def dots(im,L):
	d=ImageDraw.Draw(im)
	for x,y,r,c,k in L:
		if r<2: X,Y=px([(x,y)])[0]; d.rectangle((X-1,Y-1,X+1,Y+1),fill=c)
	L=[v for v in L if v[2]>=2]
	for x,y,r,c,k in L:
		X,Y=px([(x,y)])[0]
		if k=='o': d.ellipse((X-r-2,Y-r-2,X+r+2,Y+r+2),fill='white'); d.ellipse((X-r,Y-r,X+r,Y+r),fill=c,outline='#191919')
		elif k=='s': d.rectangle((X-r-2,Y-r-2,X+r+2,Y+r+2),fill='white'); d.rectangle((X-r,Y-r,X+r,Y+r),fill=c,outline='#191919')
		else: d.polygon([(X,Y-r-4),(X+r+4,Y+r+2),(X-r-4,Y+r+2)],fill='white'); d.polygon([(X,Y-r-1),(X+r+1,Y+r),(X-r-1,Y+r)],fill=c,outline='#191919')
def isw(i): return 'shipwreck' in i or 'wreck' in i or 'raft' in i
P=[('Base: biome groups, rivers, ridges',[],[]),('Settlements',[],[]),('Sea: ruins, wrecks, ships',[],[]),('Meta structures (no sea ruins, driftwood, dead wood)',[],[])]
for g,i,anc,x,y,bi in S:
	if g=='settlements': P[1][1].append((x,y,9 if i in big else 5,O_ if i in big else B_,'o'))
	if g=='ocean_ruins': P[2][1].append((x,y,1,B_ if not isw(i) else O_,'o' if not isw(i) else 's'))
	if g in('boats','ocean_dungeons'): P[2][1].append((x,y,5,A_,'t'))
	if '/meta/' in i or ':meta/' in i:
		if g not in ('deadwood','flotsam','ocean_ruins'): c={'settlements':(B_,'o'),'pillager_settlements':(O_,'s'),'vehicles':(O_,'s')}.get(g,(A_,'t')); P[3][1].append((x,y,7 if g=='settlements' else 4,*c))
cnt=lambda p,c: sum(q[3]==c for q in P[p][1])
P[1][2].extend([(B_,'o','Village',cnt(1,B_)),(O_,'o','Fortified town',cnt(1,O_))]); P[2][2].extend([(B_,'o','Sunken ruin',cnt(2,B_)),(O_,'s','Wreck, raft',cnt(2,O_)),(A_,'t','Ship, monument',cnt(2,A_))]); P[3][2].extend([(B_,'o','Settlement',cnt(3,B_)),(O_,'s','Pillagers',cnt(3,O_)),(A_,'t','Other',cnt(3,A_))])
W,H=800,2000; m=36; top=210; out=Image.new('RGB',(4*(W+m)+m,top+H+140),'white'); D=ImageDraw.Draw(out); D.text((m,22),f'Seed {no}: today\'s structure settings on the clustered world (trial)',font=F(38,True),fill='#191919')
D.text((m,76),"16,000 x 40,000 blocks, north at the top. Grid, pick, frequency and meta share as in the game; overlaps, ground checks and real village sizes are not in it.",font=F(23),fill='#666666')
for k,(t,L,lg) in enumerate(P):
	X=m+k*(W+m); im=im0.copy()
	if k==0: lines(ImageDraw.Draw(im),z['ridges'],(150,60,60),4)
	L.sort(key=lambda v:v[2]); dots(im,L); out.paste(im,(X,top)); D.rectangle((X-1,top-1,X+W,top+H),outline='#9c9c9c'); D.text((X,120),t,font=F(27,True),fill='#191919'); q=X
	for c,s,n,a in lg:
		if s=='o': D.ellipse((q,170,q+18,188),fill=c)
		elif s=='s': D.rectangle((q,170,q+18,188),fill=c)
		else: D.polygon([(q+9,168),(q+20,188),(q-2,188)],fill=c)
		tx=f'{n} {a}'; D.text((q+26,166),tx,font=F(20),fill='#191919'); q+=44+D.textlength(tx,font=F(20))
q,y=m,top+H+24; seen=set(gr)
for a,c in list(G.items())+[('River','#5480c4'),('Ridge','#963c3c')]:
	if a in G and a not in seen: continue
	w=D.textlength(a,font=F(23))+70
	if q+w>out.width-m: q=m; y+=44
	D.rectangle((q,y,q+30,y+28),fill=c,outline='#9c9c9c'); D.text((q+40,y),a,font=F(23),fill='#191919'); q+=w
f=f'feature_writeup/seed_preview/structures_trial_{no}.png'; out.quantize(255,dither=0).save(f,optimize=True); print(f,out.size,'%.1f s'%(time.time()-T0))
