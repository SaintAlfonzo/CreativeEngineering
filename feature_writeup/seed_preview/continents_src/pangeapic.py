# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # the pictures: biome colors with rivers, lakes and river ponds, 19,000 x 44,000 blocks; 'bands': mountain chains and climate bands on top
M=int(os.environ.get('M',5500)); V=M/W; PX=round(2*VX*V); X0=round((RF-VX)*V); CHN=(214,40,46); BAND=((40,70,235),(0,150,170),(250,215,40),(255,120,0)); NMB=('Frozen','Cold','Temperate','Warm','Hot'); B.ice(COL,K.table()); LEG=[v for v in LEG if v[0]!='Snow']+[('Snowy','snowy_plains'),('Frozen','ice_spikes')]
def paint(n,c):                                # own color on the detail map
	k=[q for q in COL if q.endswith(':'+n)]
	for q in k: v=list(COL[q]); v[1]=np.array(c,float); COL[q]=tuple(v)
for n,c in dict(badlands=(172,78,44),eroded_badlands=(158,68,42),wooded_badlands=(138,82,48),painted_mountains=(190,98,66),bryce_canyon=(182,86,40),savanna_badlands=(166,92,56),white_mesa=(204,146,112),red_oasis=(222,136,52),ancient_sands=(232,150,66),volcanic_peaks=(58,50,54),volcanic_crater=(196,66,24),scarlet_mountains=(116,112,108),emerald_peaks=(120,118,112),basalt_cliffs=(84,78,88),skylands_spring=(236,130,196),skylands_summer=(250,214,70),skylands_autumn=(226,120,40),skylands_winter=(226,240,255),rocky_mountains=(124,120,114)).items(): paint(n,c)
LEG=[(a,'red_oasis' if a=='Red sand' else b) for a,b in LEG]; k=[a for a,_ in LEG].index('Red sand'); LEG.insert(k+1,('Terracotta','badlands')); COL.update({'minecraft:red_oasis':COL['terralith:red_oasis']})
def view(no,bands=False):
	s=seed_of(no); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); A_=loaded(w); s,y,b,sea,x,yf,bf,sf=A_; r=rivers_of(w,R,y,b,sea); r['ponds']=[v for v in r['ponds'] if v[3]>0]; pool=(yf<62)&~sf; Lp=label(pool); pool&=np.bincount(Lp.ravel())[Lp]>=20
	base=np.asarray(biome(no,A_,M,True),np.float32).copy(); base*=1-(.38*np.clip((56-up(np.where(sea,y,62)[C0,C0],M))/44,0,1))[...,None]      # deep sea darker in every climate
	for q,co in ((3,DK),(0,BR[2])):
		m=pool.astype(np.float32)
		for _ in range(q): m=np.maximum.reduce([m]+[np.roll(m,z,a) for a in (0,1) for z in (1,-1)])
		a=np.clip((up(blur(m)[CF,CF],M)-.5)*3+.5,0,1)[...,None]*(up(sf[CF,CF].astype(np.float32),M)<.5)[...,None]; base=base*(1-a)+np.array(co,np.float32)*a
	if 'sky' in w:                             # floating skylands
		full=np.zeros((NF_,NF_),np.uint8); q_=STEP//FS; v0=(J0-I0)*q_; k=np.repeat(np.repeat(w['sky'],2,0),2,1); full[:k.shape[0],v0:v0+k.shape[1]]=k; k=np.asarray(Image.fromarray(full[CF,CF]).resize((M,M),Image.NEAREST)); g=k>0; c_=np.array([COL[n][1] for n in K.table()[3]],np.float32); base=np.array(base); base[g]=c_[k[g]]; e_=g&~(np.roll(g,1,0)&np.roll(g,-1,0)&np.roll(g,1,1)&np.roll(g,-1,1)); base[e_]=(30,30,40)
	im=Image.fromarray(np.clip(base,0,255).astype('uint8')); del base; ch=B.ranges(w['e'],w['y'],sea) if bands else []
	if bands:
		Q=2; k=M*Q/W; bg=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(bg); L=[v+WB/2 for v in w['lines']]; ln=lambda v,co,wd: d.line([((q-E0)*k,(a-E0)*k) for a,q in v],fill=co,width=max(1,round(wd*M/5500)),joint='curve')      # where a climate line runs on a range, its color lies inside the red
		for v in L: ln(v,(18,18,34),19)
		for v in ch: ln(v,DK,23)
		for v in ch: ln(v,CHN,16)
		for v,co in zip(L,BAND): ln(v,co,9)
		im=bg.resize((M,M),Image.LANCZOS)
	return water(im,r,WIN,3.4*M/5500,Q=2,cols=BR[1:],case=DK).crop((X0,0,X0+PX,M)),w,r,ch
def facts(w,r,ch):
	y,b,sea,x=sea_of(w); box=BD>0; S_=~sea&box; N=K.table()[3]; dn=np.array(['deep_' in v for v in N]); oc=np.array([v.endswith('ocean') for v in N]); c=(BD>=1500)&sea&oc[b]; inn=lambda v: BD[tuple(np.clip((np.asarray(v)/STEP).astype(int),0,len(y)-1).T)]>0
	km=lambda X: sum((np.hypot(*np.diff(v,axis=0).T)*inn(v[:-1])).sum() for v in X if len(v)>1)/1e3; lk=int((np.bincount(label(r['lake']&box).ravel())[1:]>=8).sum()); pn=sum(bool(inn(np.array([(v[0]+.5)*STEP,(v[1]+.5)*STEP])[None])[0]) for v in r['ponds'] if v[3]>0)
	return dict(land=S_.sum()/box.sum()*100,km2=S_.sum()*.0025,deep=dn[b][c].mean()*100,rivers=km(r['curves']),lakes=lk,ponds=pn,chains=km(ch))
def framed(im,no,title,lines,bands):
	z=M/5500; g=round(90*z); FT=lambda k,b=False: F(round(k*z),b); H_=round((232+34*len(lines)+46*bands)*z); out=Image.new('RGB',(PX+2*g,H_+M+g),BG); out.paste(im,(g,H_)); d=ImageDraw.Draw(out); d.text((g,18*z),title,font=FT(50,True),fill=INK); yy=88*z
	for l in lines: d.text((g,yy),l,font=FT(26),fill=INK2); yy+=34*z
	X=g; yy+=12*z; lg=[('Mountain chain',CHN,1)]*bands+[('River',BR[1],1),('Lake',BR[2],0),('Pond at the end of a river',BR[3],0)]+[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),0) for t,q in LEG]+[(f'{NMB[k]} | {NMB[k+1]}',c,1) for k,c in enumerate(BAND)]*bands+[('Border',(20,20,20),2)]
	for t,c,k in lg:
		tw=d.textlength(t,font=FT(27))
		if X+48*z+tw>g+PX: X=g; yy+=46*z
		if k==1: d.line((X,yy+16*z,X+36*z,yy+16*z),fill=(18,18,34),width=round(12*z)); d.line((X+2*z,yy+16*z,X+34*z,yy+16*z),fill=c,width=round(7*z))
		elif k==2: d.rectangle((X,yy+2*z,X+36*z,yy+30*z),outline=c,width=max(1,round(4*z)))
		else: d.rounded_rectangle((X,yy+2*z,X+36*z,yy+30*z),5*z,fill=c,outline=(110,110,110))
		d.text((X+46*z,yy),t,font=FT(27),fill=INK); X+=76*z+tw
	qx=lambda v: g+PX/2+v*V; qy=lambda v: H_+M/2+v*V
	for wd,co,e in ((round(11*z),(255,255,255),3*z),(round(5*z),(20,20,20),0)): d.rectangle((qx(-8000)-e,qy(-20000)-e,qx(8000)+e,qy(20000)+e),outline=co,width=max(1,wd))
	for wd,co in ((11,(255,255,255)),(5,(214,48,49))): wd=max(1,round(wd*z)); k=22*z; d.line((qx(0)-k,qy(0),qx(0)+k,qy(0)),fill=co,width=wd); d.line((qx(0),qy(0)-k,qx(0),qy(0)+k),fill=co,width=wd)
	for v in range(-20000,20001,5000):
		t=f'{v:,}'; f=FT(24); tw=d.textlength(t,font=f); tl=Image.new('RGB',(int(tw)+2,max(1,round(30*z))),BG); ImageDraw.Draw(tl).text((0,0),t,font=f,fill=INK2); tl=tl.rotate(90,expand=True); out.paste(tl,(round(g-46*z),round(qy(v)-tl.height/2))); d.line((g-12*z,qy(v),g,qy(v)),fill=INK2,width=2)
	for v in (-8000,-5000,0,5000,8000): t=f'{v:,}'; f=FT(24); d.text((qx(v)-d.textlength(t,font=f)/2,H_+M+16*z),t,font=f,fill=INK2); d.line((qx(v),H_+M,qx(v),H_+M+12*z),fill=INK2,width=2)
	d.text((qx(2500)-60*z,H_+M+16*z),'x (east)',font=FT(24),fill=INK2); f=FT(30,True)
	for t,yy in (('North',H_+14*z),('South',H_+M-52*z)): d.text((g+PX-d.textlength(t,font=f)-20*z,yy),t,font=f,fill=(255,255,255))
	return out
def job2(q):
	no,bands,to=q; im,w,r,ch=view(no,bands); a=facts(w,r,ch); L=[f'{w["s"]}. 19,000 x 44,000 blocks around 0, 0 (cross), one point per 10 blocks. Light and shade come from the height.',
		f"Inside the border of 16,000 x 40,000: {a['land']:.0f} % land ({a['km2']:.0f} km²), {a['rivers']:.0f} km of rivers (dashed: underground), {a['lakes']} lakes from 0.02 km², {a['ponds']} ponds at the end of a river"+(f", {a['chains']:.0f} km of mountain chains." if bands else '. Single ponds are left out.'),
		f"Deep sea is dark in every climate: a belt along the border, and {a['deep']:.0f} % of the ocean biomes in the center. Worked out outside the game, before any new balancing of the biomes."]
	o=framed(im,no,f'Seed {no}: clustered world'+(' with mountain chains and climate bands' if bands else ''),L,bands); f=(to or OUT+f'seed_{no}_clustered_')+('bands' if bands else 'world')+'.png'; o.point(lambda v: v&252 if v<252 else v).save(f,optimize=True); return f,o.size,'%.1f MB'%(os.path.getsize(f)/1e6),a
if __name__=='__main__':
	with Pool(2) as Q_:
		for r in Q_.imap_unordered(job2,[(int(sys.argv[1]),b,sys.argv[2] if len(sys.argv)>2 else None) for b in (False,True)]): print(*r,flush=True)
