# SPDX-License-Identifier: GPL-3.0-only
import sys,pickle,numpy as np; from PIL import Image,ImageDraw,ImageFont; from heightchart import FAM,color; from targets import run,FA      # heights by climate band, similar biomes merged, now and expected: python3 bandchart.py needs.pkl bandy.pkl out.png
NM,b,Y,out,bt=run(*sys.argv[1:3]); BN=['Frozen','Cold','Temperate','Warm','Hot']; tot=b.sum(); COL={(f,u):color(c,k,len(s)) for f,c,s in FAM for k,u in enumerate(s)}; F=lambda s,k=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if k else ''),s)
INK,INK2,GR=(25,25,25),(95,95,95),(230,230,230); G={}
for (n,q),(s,h) in out.items():
	if s>=.02: G.setdefault(q,{}).setdefault(FA[n],[]).append((n,s,h))
R=[]
for q in (4,3,2,1,0):
	r=[]
	for k,m in G[q].items():
		s=sum(v[1] for v in m); p=np.concatenate([np.random.default_rng(1).choice(v[2],max(20,int(v[1]*4000))) for v in m]); a=[(b[NM.index(v[0]),q],Y[v[0]].mean()) for v in m if v[0] in Y and b[NM.index(v[0]),q]*.0025>=.05]; now=sum(x*y for x,y in a)/sum(x for x,_ in a) if a else None
		r.append((k,sorted(m,key=lambda v:-v[2].mean()),s,p,now,sum(b[NM.index(v[0]),q] for v in m)/tot*100))
	R.append((q,sorted(r,key=lambda v:-v[3].mean())))
W_=2000; X0,X1=900,1650; f1,f2,f3=F(21),F(17),F(19); d0=ImageDraw.Draw(Image.new('RGB',(9,9)))
def wrap(m):
	L=[]; w=''
	for i,v in enumerate(m):
		t=f"{v[0].replace('_',' ')} {v[2].mean():.0f}"+(',' if i<len(m)-1 else '')
		if w and d0.textlength(w+' '+t,font=f2)>800: L.append(w); w=t
		else: w=(w+' '+t).strip()
	return L+[w]
rows=[(q,[(x,wrap(x[1])) for x in r]) for q,r in R]; H=250+sum(62+sum(40+22*len(l) for _,l in r) for _,r in rows)+70; im=Image.new('RGB',(W_,H),(255,255,255)); d=ImageDraw.Draw(im); x=lambda v: X0+(v-60)/(270-60)*(X1-X0)
d.text((40,28),'Expected land heights after the tweaks, by climate band',font=F(36,True),fill=INK)
for i,t in enumerate(('An estimate from the land of seeds 34, 35 and 36: no map was made, real heights come with the next previews. Similar biomes are merged.','Filled dot: expected average height. Line: middle 80 % of the land. Ring: average now. After each biome name: its expected average height.')): d.text((40,82+28*i),t,font=F(20),fill=INK2)
top=200
for v in range(80,261,20): d.line((x(v),top,x(v),H-60),fill=GR); t=f'y {v}'; d.text((x(v)-d.textlength(t,font=f3)/2,top-30),t,font=f3,fill=INK2)
d.line((x(62),top,x(62),H-60),fill=(120,150,190),width=2); d.text((x(62)-30,top-30),'sea 62',font=f3,fill=(70,100,150))
for t,u in (('now',1760),('expected',1860),('% of land',1970)): d.text((u-d.textlength(t,font=f3),top-30),t,font=f3,fill=INK2)
y=top+6
for q,r in rows:
	d.rectangle((0,y+10,W_,y+50),fill=(243,243,241)); d.text((40,y+15),BN[q],font=F(25,True),fill=INK); t='%.0f %% of the land'%bt[q]; d.text((1970-d.textlength(t,font=f3),y+20),t,font=f3,fill=INK2); y+=62
	for (k,m,s,p,now,sn),l in r:
		c=COL[k]; t=k[0]+('' if k[1]=='all' else ', '+k[1]); d.rounded_rectangle((40,y+5,58,y+23),4,fill=c); d.text((70,y),t,font=F(20,True),fill=INK); cy=y+22
		for i,w in enumerate(l): d.text((70,y+27+22*i),w,font=f2,fill=INK2)
		lo,hi=np.quantile(p,(.1,.9)); d.rounded_rectangle((x(lo),cy-4,x(hi),cy+4),4,fill=c)
		if now: a=x(now); d.ellipse((a-9,cy-9,a+9,cy+9),fill=(255,255,255),outline=(60,60,60),width=3)
		a=x(p.mean()); d.ellipse((a-11,cy-11,a+11,cy+11),fill=(255,255,255)); d.ellipse((a-9,cy-9,a+9,cy+9),fill=c,outline=(50,50,50),width=1)
		for t,u,ink in ((f'{now:.0f}' if now else '-',1760,INK2),(f'{p.mean():.0f}',1860,INK),(f'{s:.1f}',1970,INK2)): d.text((u-d.textlength(t,font=f1),cy-13),t,font=f1,fill=ink)
		y+=40+22*len(l)
d.text((40,H-42),'Without the rare islands (sea) and without dunes. Volcano heights are those of the mountains around them.',font=f3,fill=INK2)
im.save(sys.argv[3],optimize=True); print(im.size); [print(BN[q],[(k[0],k[1],round(now or 0),round(p.mean()),round(s,1)) for (k,m,s,p,now,sn),l in r]) for q,r in rows]
