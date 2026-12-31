# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle; from famcol import colors,SEA,fams; from survey import go as count,NM      # flat map, one color per biome, families in similar shades, with the share of land: python3 famgrid.py out.png "title" 34 35 36 (OLD=1: from before)
PURPLE=('amethyst_rainforest','amethyst_canyon'); OUTL=(150,30,225); PW,PH=1120,2800; BG=(250,250,248); INK=(24,24,28); INK2=(92,92,98); FC=colors(); g=60
def panel(no):
	s=seed_of(no); w,_=pickle.load(open(f"{D}{'r4_' if os.environ.get('OLD') and os.path.exists(f'{D}r4_{s}.pkl') else 'pangea_'}{s}.pkl",'rb')); s,y2,b2,sea,x,yf,bf,sf=loaded(w); q=STEP//FS; C=np.zeros((len(NM),3),np.uint8)
	for i,n in enumerate(NM): C[i]=FC[n][2] if n in FC else SEA.get(n,(58,98,160))
	sb=np.repeat(np.repeat(b2[I0:I1,I0:I1],q,0),q,1); a=C[np.where(sf,sb,bf)]; k=np.repeat(np.repeat(w['sky'],2,0),2,1); v0=(J0-I0)*q; part=a[:k.shape[0],v0:v0+k.shape[1]]; part[k>0]=C[k[k>0]]; fl=np.isin(np.where(sf,255,bf),[LY.IX[n] for n in PURPLE]); g_=fl.copy()
	for _ in range(3): g_=g_|np.roll(g_,1,0)|np.roll(g_,-1,0)|np.roll(g_,1,1)|np.roll(g_,-1,1)
	i_=fl.copy()
	for _ in range(3): i_=i_&np.roll(i_,1,0)&np.roll(i_,-1,0)&np.roll(i_,1,1)&np.roll(i_,-1,1)
	a[g_&~i_]=OUTL; im=Image.fromarray(a[(slice(240,4240)),1440:3040]).resize((PW,PH),Image.NEAREST); d=ImageDraw.Draw(im); z=PW/16000
	for L,wd,c in ((w['lines'],7,(255,255,255)),(w['lines'],3,(20,20,24))):
		for v in L: d.line([((x_+8000)*z,(z_+20000)*z) for z_,x_ in v],fill=c,width=wd)
	d.rectangle((0,0,PW-1,PH-1),outline=INK,width=3); return no,im,s,count(no),{x:sum(i[0]=='skylands '+x[9:] for i in w['info']) for x in FC if x.startswith('skylands')}
if __name__=='__main__':
	NO=[int(v) for v in sys.argv[3:]]; n=len(NO); LW=1080; W_=g*2+n*(PW+36)+LW; top=230; out=Image.new('RGB',(W_,top+PH+70),BG); d=ImageDraw.Draw(out)
	with Pool(3,maxtasksperchild=1) as Q_: R=Q_.map(panel,NO,chunksize=1)
	d.text((g,24),sys.argv[2],font=F(54,True),fill=INK); d.text((g,96),'Inside the border of 16,000 x 40,000 blocks, north at the top. One color per biome; biomes of one family have similar shades. Purple outline: flower biomes of the jungle. Lines: borders of the climate bands. Worked out outside the game.',font=F(28),fill=INK2)
	for k,(no,im,s,c,_) in enumerate(R): x=g+k*(PW+36); out.paste(im,(x,top)); d.text((x,top-66),f'Seed {no}',font=F(42,True),fill=INK); d.text((x+240,top-52),f"{c[1]/6.4:.0f} % land, {sum(v['km2']>0 for k_,v in c[2].items() if k_ in FC)} land biomes",font=F(28),fill=INK2)
	X0=g+n*(PW+36)+10; d.text((X0,top-66),'Share of the land in %',font=F(34,True),fill=INK); x,y=X0,top-8; cw=LW//2-12; fs=F(20); fb=F(23,True); pc=lambda c,m: 100*c[2][m]['km2']/c[1]
	for f,_,subs in fams():
		m=[(u,sorted(v,key=lambda b: -sum(pc(r[3],b) for r in R))) for u,v in subs.items()]; al=[b for _,v in m for b in v]; h=36+len(al)*27+(len(m)*25 if len(m)>1 else 0)+14
		if y+h>top+PH: x+=cw+18; y=top-8
		d.text((x,y),f,font=fb,fill=INK); t=' '.join('%.1f'%sum(pc(r[3],b) for b in al) for r in R); d.text((x+cw-d.textlength(t,font=fs),y+3),t,font=fs,fill=INK); y+=34
		for u,v_ in m:
			if len(m)>1: d.text((x,y),u,font=fs,fill=INK2); y+=25
			for b in v_:
				d.rectangle((x,y+2,x+30,y+22),fill=FC[b][2],outline=OUTL if b in PURPLE else (120,120,120),width=4 if b in PURPLE else 1); v=[pc(r[3],b) for r in R]; sk=b.startswith('skylands'); d.text((x+40,y),b.replace('_',' '),font=fs,fill=(190,40,40) if sum(v)==0 and not sk else INK); t=' '.join('-' if not q else '%.1f'%q if q>=.05 else '<.1' for q in v)
				if sk: t='groups '+' '.join(str(r[4][b]) for r in R)
				d.text((x+cw-d.textlength(t,font=fs),y),t,font=fs,fill=INK2); y+=27
		y+=14
	out.save(sys.argv[1],optimize=True); print(out.size,'%.1f MB'%(os.path.getsize(sys.argv[1])/1e6))
