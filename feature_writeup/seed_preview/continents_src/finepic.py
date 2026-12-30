# SPDX-License-Identifier: GPL-3.0-only
from fine import *                             # three maps of one seed, 30,000 x 30,000 blocks: landmass sizes, biome colors, every feature
import pickle; from sea import FL,DEEP; from bigger import shape_big
E0=WB//2-RF; W=2*RF; WIN=(E0,E0,W); C0=slice(E0//STEP,(E0+W)//STEP); CF=slice(MA//FS,(MA+W)//FS); G=70; H=210; CAT=((86,176,92),(214,94,78),(240,188,72),(122,82,160),(232,130,182),(148,92,50),(246,240,226),(70,186,180)); SEA=(38,98,196); ISL=(150,170,142); NN=W//FS
def load(no):
	s=seed_of(no); y,b=ground_maps(s,P); y2,b2,sea,x=newsea(y,b,s); yf,bf=work(s); o=(E0-MA)//STEP; n=WF//STEP; q=STEP//FS; near=reach(sea,2*STEP)[o:o+n,o:o+n]; sf=(yf<62)&np.kron(near,np.ones((q,q),bool))
	xf=np.asarray(Image.fromarray(x[o:o+n,o:o+n].astype(np.float32)).resize((NF_,NF_),Image.BICUBIC)); w=np.clip(xf*DEEP/150,0,1); yf=np.where(sf,np.minimum(np.interp(xf,*FL)*w+np.maximum(yf,50)*(1-w),61),yf).astype(np.float32); return s,y2,b2,sea,x,yf,bf,sf
def rivers(s,y):
	f=f'{D}route_wide_{s}.pkl'; R=[r for r in pickle.load(open(f if os.path.exists(f) else D+'route_wide.pkl','rb')) if r[0]==s]; n=len(y); lake=np.zeros((n,n),bool); cv=[]; kd=[]; pd=[]
	for _,i,j,l,c,k,p in R: lake[i:i+l.shape[0],j:j+l.shape[1]]|=l; cv+=c; kd+=k; pd+=p
	return dict(y=y,lake=lake,curves=cv,rivers=[((),k) for k in kd],ponds=pd)
def up(a,M,m=Image.BICUBIC): return np.asarray(Image.fromarray(np.asarray(a,np.float32)).resize((M,M),m))
def frame(im,title,l1,l2,legend,name,tail='Border of 10,000'):      # title, legend, coordinates, border
	M=im.width; out=Image.new('RGB',(M+2*G,H+M+G),BG); out.paste(im,(G,H)); d=ImageDraw.Draw(out); z=M/3000; f=F(round(24*z)) if z>1 else F(24); d.text((G,16),title,font=F(44,True),fill=INK); d.text((G,74),l1,font=F(25),fill=INK2); d.text((G,108),l2,font=F(25),fill=INK2); X=G
	for t,q,kind in legend:
		if kind=='line': d.line((X,164,X+34,164),fill=q,width=6)
		elif kind=='hatch' or kind=='hatch2':
			d.rectangle((X,150,X+34,178),outline=q,width=2)
			for k in (0,11,22): d.line((X+k,178,X+k+11,150) if kind=='hatch' else (X+k,150,X+k+11,178),fill=q,width=3)
		elif kind=='open': d.rectangle((X,150,X+34,178),outline=q,width=4); d.rectangle((X-1,149,X+35,179),outline=(60,60,60))
		elif kind=='peak': d.polygon((X+5,176,X+29,176,X+17,152),fill=q)
		else: d.rounded_rectangle((X,150,X+34,178),5,fill=q,outline=(110,110,110))
		d.text((X+43,149),t,font=F(24),fill=INK); X+=66+int(d.textlength(t,font=F(24)))
	d.rectangle((X,150,X+34,178),outline=(20,20,20),width=4); d.text((X+43,149),tail,font=F(24),fill=INK)
	p=lambda v: M/2+v*M/W
	for v in range(-RF,RF+1,5000):
		t=f'{v:,}'; tw=d.textlength(t,font=F(21)); d.line((G+p(v),H+M,G+p(v),H+M+10),fill=INK2,width=2); d.text((min(max(G+p(v)-tw/2,4),M+2*G-tw-4),H+M+14),t,font=F(21),fill=INK2); d.line((G-10,H+p(v),G,H+p(v)),fill=INK2,width=2); tl=Image.new('RGB',(int(tw)+2,26),BG); ImageDraw.Draw(tl).text((0,0),t,font=F(21),fill=INK2); tl=tl.rotate(90,expand=True); out.paste(tl,(G-40,int(min(max(H+p(v)-tl.height/2,H-20),H+M-tl.height+20))))
	d.text((G+p(2500)-8,H+M+34),'x (east)',font=F(21),fill=INK2); a,w=p(-10000),20000*M/W
	for wd,co,e in ((9,(255,255,255),3),(4,(20,20,20),0)): d.rectangle((G+a-e,H+a-e,G+a+w+e,H+a+w+e),outline=co,width=wd)
	for wd,co in ((9,(255,255,255)),(4,(214,48,49))): d.line((G+M/2-18,H+M/2,G+M/2+18,H+M/2),fill=co,width=wd); d.line((G+M/2,H+M/2-18,G+M/2,H+M/2+18),fill=co,width=wd)
	d.rectangle((G-1,H-1,G+M,H+M),outline=(110,110,110)); out=out.point(lambda v: v&252 if v<252 else v); out.save(OUT+name,optimize=True); return f'{name} {os.path.getsize(OUT+name)/1e6:.1f} MB'
def sizes(no,A_):
	s,y,b,sea,x,yf,bf,sf=A_; M=3000; L=label(~sea); A=np.bincount(L.ravel())*.0025; A[0]=0; g=L
	for _ in range(3):
		N=g
		for a,z in ((0,1),(0,-1),(1,0),(-1,0)): N=np.where(N>0,N,np.roll(g,(a,z),(0,1)))
		g=N
	m=len(y)//2; lf=np.kron(g[C0,C0],np.ones((STEP//FS,STEP//FS),int)); land=~sf[CF,CF]; ins=np.bincount(L[m-200:m+200,m-200:m+200].ravel(),minlength=len(A))*.0025; win=np.bincount(L[C0,C0].ravel(),minlength=len(A))*.0025; big=[k for k in np.argsort(-A) if A[k]>=20 and win[k]>.5]
	edge=set(np.unique(np.r_[L[0],L[-1],L[:,0],L[:,-1]])); nb={k:set() for k in big}; bg=np.where(A[L]>=20,L,0); zone={k:reach(bg==k,1200) for k in big}
	for k in big:
		for q in np.unique(bg[zone[k]]):
			if q in nb and q!=k: nb[k].add(q); nb[q].add(k)
	co={}; use=[0]*len(CAT)
	for k in big: c=min((c for c in range(len(CAT)) if c not in {co.get(q) for q in nb[k]}),key=lambda c: (use[c],c)); co[k]=c; use[c]+=1
	pal=np.array([ISL]*len(A),float); pal[0]=ISL
	for k in big: pal[k]=CAT[co[k]]
	im=np.where(land[...,None],pal[lf],np.array(SEA)); im=Image.fromarray(im.astype('uint8')).resize((M*2,M*2),Image.NEAREST).resize((M,M),Image.LANCZOS); d=ImageDraw.Draw(im); K_=M/(W/STEP); rows=[]
	def put(k,l1,l2,f1,f2):
		w=L[C0,C0]==k; gi,gj=np.indices(w.shape); nl=lambda u,m_: (abs(u-100)<m_)|(abs(u-500)<m_); mid=lambda u: (u>85)&(u<515); w2=w&~(nl(gi,16)&mid(gj))&~(nl(gj,34)&mid(gi)); w2=w2&(gi>100)&(gi<500)&(gj>100)&(gj<500) if ins[k]>=60 else w2; w=np.pad(w2 if f1>30 and w2.any() else w,1); e=edt(~w)[1:-1,1:-1]; i,j=np.unravel_index(e.argmax(),e.shape); X,Y=(j+.5)*K_,(i+.5)*K_; hh=f1+(f2+4 if l2 else 0); Y=min(max(Y-hh/2,6),M-hh-10)
		for t,f,yy in ((l1,F(f1,True),Y),(l2,F(f2),Y+f1+4)):
			if t: tw=d.textlength(t,font=f); d.text((min(max(X-tw/2,8),M-tw-8),yy),t,font=f,fill=(16,16,16),stroke_width=4,stroke_fill=(255,255,255))
	for i,k in enumerate(big): at='over ' if k in edge else ''; put(k,f'{i+1}: {at}{A[k]:.0f} km²',f'{ins[k]:.0f} inside the border' if ins[k]>=.5 else '',44,28); rows.append((i+1,at+f'{A[k]:.0f}',round(ins[k]),round(win[k])))
	small=[k for k in np.flatnonzero((A>=2)&(A<20)) if win[k]>=.6*A[k]]
	for k in small: put(k,f'{A[k]:.0f}','',26,0)
	inb=(A<20)&(ins>0); inb[0]=False; c=slice(m-200,m+200); ls=(~sea[c,c]).mean()*100; text=frame(im,f'Seed {no}: continent sizes',f'{s}. {W:,} x {W:,} blocks around 0, 0 (cross). Every landmass from 20 km² has its own color and number, by size; the size counts all of it, also what lies outside the picture. 1 km² = 1,000 x 1,000 blocks.',f'Inside the border: {ls:.0f} % land, {sum(r[2]>0 for r in rows)} landmasses with {sum(ins[k] for k in big):.0f} km², {inb.sum()} islands with {ins[inb].sum():.0f} km². Worked out outside the game.',[('Sea',SEA,''),('Island under 20 km² (size in km² from 2)',ISL,'')],f'seed_{no}_continent_sizes.png'); return text,rows
def land_colors(yf,bf,sf):                     # land cells that carry an ocean biome take the land biome next to them
	N=K.table()[3]; oc=np.array([q.endswith('ocean') for q in N]); q=np.where(~sf&~oc[bf],bf.astype(np.int16),-1); left=~sf&(q<0)
	for _ in range(40):
		if not left.any(): break
		for a,z in ((0,1),(0,-1),(1,0),(-1,0)): q=np.where(left&(q<0),np.roll(q,(a,z),(0,1)),q)
		left=~sf&(q<0)
	return np.where(q>=0,q,N.index('minecraft:beach') if 'minecraft:beach' in N else 0)
def biome(no,A_,M=3000,only=False):            # only: just the picture, for the map with features
	s,y,b,sea,x,yf,bf,sf=A_; N=K.table()[3]; col=np.array([COL[q][1] for q in N],np.float32); oc=np.array([q.endswith('ocean') for q in N]); b=b.astype(int); q=np.where(sea&oc[b],b,-1)
	for _ in range(200):
		if not (sea&(q<0)).any(): break
		for a,z in ((0,1),(0,-1),(1,0),(-1,0)): q=np.where(sea&(q<0),np.roll(q,(a,z),(0,1)),q)
	ix={v:i for i,v in enumerate(N)}; sh=np.arange(len(N)); dp=sh.copy()
	for i,v in enumerate(N):
		if oc[i]: w=v.replace('deep_',''); sh[i]=ix.get(w,i); dp[i]=ix.get(w.replace('minecraft:','minecraft:deep_'),i)
	q=np.maximum(q,0); t=np.clip((58-y)/45,0,1)[...,None]; se=col[sh[q]]*(1-t)+col[dp[q]]*t; ws=sea.astype(np.float32); sm=np.zeros_like(se);
	fill=np.where(sea[...,None],se,0)
	for _ in range(3): fill=np.stack([blur(fill[...,i]) for i in range(3)],-1); ws=blur(ws)
	sm=np.where(sea[...,None],se,fill/np.maximum(ws,.02)[...,None]); sm=np.stack([up(blur(sm[...,i])[C0,C0],M) for i in range(3)],-1)
	lb=land_colors(yf,bf,sf); gy,gx=np.gradient(yf,FS); la=col[lb]*(np.clip(1-(gx+gy)*.6,.62,1.25)*(.93+np.clip((yf-63)/500,0,.25)))[...,None]; w=sf[...,None]; im=np.where(w[CF,CF],sm,la[CF,CF]) if M==NN else np.where(np.asarray(Image.fromarray(sf[CF,CF].astype('uint8')*255).resize((M,M),Image.BICUBIC))[...,None]>127,sm,np.asarray(Image.fromarray(np.clip(la[CF,CF],0,255).astype('uint8')).resize((M,M),Image.LANCZOS),np.float32)); im=Image.fromarray(np.clip(im,0,255).astype('uint8'))
	if only: return im
	m=len(y)//2; c=slice(NF_//2-1000,NF_//2+1000); lnd=~sf[c,c]; cnt=np.bincount(lb[c,c][lnd],minlength=len(N)); sb=b[m-200:m+200,m-200:m+200]; sb=sb[sea[m-200:m+200,m-200:m+200]&oc[sb]]; dn=np.array(['deep_' in v for v in N])
	return frame(im,f'Seed {no}: biome colors',f'{s}. {W:,} x {W:,} blocks around 0, 0 (cross), one point per {FS} blocks. Light and shade come from the height; the sea gets darker with its depth.',f'Inside the border: {lnd.mean()*100:.0f} % land, {(cnt>=100).sum()} land biomes from 0.01 km², {dn[sb].mean()*100:.0f} % of the ocean biomes are deep. Worked out outside the game, before any new balancing of the biomes.',[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),'') for t,q in LEG],f'seed_{no}_biomes.png'),[(N[i],round(cnt[i]/lnd.sum()*100,1)) for i in np.argsort(-cnt)[:8]]
PLB=(255,226,64); CO=dict(chain=(186,30,34),plat=(168,40,160),val=(10,104,44),low=(214,104,0),steep=(150,60,0),cliff=(112,88,76))
def features(no,A_): return detail(no,A_,True)
def detail(no,A_,bio=False):                   # bio: on biome colors, only chains, peaks, rivers, lakes, ponds and plateaus
	s,y,b,sea,x,yf,bf,sf=A_; M=4000; V=M/NN; r=rivers(s,y); N=np.array(K.table()[3]); o=(E0-MA)//STEP; n=WF//STEP; lk=np.kron(r['lake'][o:o+n,o:o+n],np.ones((5,5),bool)); pool=(yf<62)&~sf; Lp=label(pool); pool&=np.bincount(Lp.ravel())[Lp]>=20; wat=sf|lk|pool; crop=lambda a: a[CF,CF]; big=lambda a: up(crop(a),M)
	soft=lambda m,k=3: np.clip((big(blur(blur(np.asarray(m,np.float32))))-.5)*k+.5,0,1); mm=lambda m,k,f: morph(np.asarray(m,np.float32),k*STEP//5*1,f)       # k points of 10 blocks
	yy=big(yf); base=np.stack([np.interp(yy,[h for h,_ in HC],[q[k] for _,q in HC]) for k in range(3)],-1).astype(np.float32); gy,gx=np.gradient(big(blur(yf)),W/M); base*=np.clip(1-(gx+gy)*.6,.68,1.22)[...,None]; ws=soft(sf)[...,None]; dp=np.clip((62-yy)/54,0,1)[...,None]; base=base*(1-ws)+(np.array((160,198,226),np.float32)*(1-dp)+np.array((70,108,164),np.float32)*dp)*ws
	def put(a,col,k=1.): a=(a*k)[...,None].astype(np.float32); base[:]=base*(1-a)+np.array(col,np.float32)*a
	def zero(f,w): a,c=np.gradient(f); return np.clip(w/2+.5-abs(f)/np.maximum(np.hypot(a,c),1e-9),0,1)
	dry=1-soft(wat); ys=big(blur(blur(blur(yf)))); gg=np.hypot(*np.gradient(ys))
	if bio: base=np.asarray(biome(no,A_,M,True),np.float32).copy()
	for st,k,w in () if bio else ((50,.38,1.1),(100,.5,1.5)): lv=np.round(ys/st)*st; put(zero(ys-lv,w)*dry*(abs(ys-lv)<st*.4)*(gg>.02),(60,48,40),k)
	gy,gx=np.gradient(yf,FS); cliff=(np.hypot(gx,gy)>1.3)&~wat; put(soft(cliff)*dry,CO['cliff'],0 if bio else .55); s3=yf
	for _ in range(5): s3=blur(s3)
	s5=s3
	for _ in range(20): s5=blur(s5)
	sq=lambda m,k,f: up(m,NF_) if 0 else mor(m,k,f)
	def mor(a,k,f):                              # grow or shrink by k points, square, in steps along both axes
		a=np.asarray(a,np.float32)
		for ax in (0,1):
			z=a
			for q in range(1,k+1): z=f(z,f(np.roll(a,q,ax),np.roll(a,-q,ax)))
			a=z
		return a
	flat=((np.hypot(*np.gradient(s5,FS))<.17)&(s3>95)&~wat); flat=mor(mor(flat,4,np.maximum),4,np.minimum); flat=mor(mor(flat,9,np.minimum),9,np.maximum)>.5; L=label(flat); plat=flat&(np.bincount(L.ravel())[L]>=2500); npl=len(np.unique(L[CF,CF][crop(plat)])); p=plat.astype(np.float32)
	for _ in range(40): p=blur(p)
	p=big(p)-.5
	if bio: put(zero(p,8)*dry,DK,.85); put(zero(p,4)*dry,PLB)
	else: put(np.clip(p*3+.5,0,1)*dry,CO['plat'],.10); put(zero(p,2.6)*dry,CO['plat'],.9)
	nd=[]; ii,jj=np.mgrid[:M,:M]
	for q,cl,sg in (('minecraft:desert',CO['low'],1),('terralith:ancient_sands',CO['steep'],-1)):
		m=(N[bf]==q)&~wat; L=label(m); m&=np.bincount(L.ravel())[L]>=2500; nd.append((q,round(crop(m).sum()*1e-4,1))); f=m.astype(np.float32)
		for _ in range(4): f=blur(f)
		f=big(f)-.5; put((((ii+sg*jj)%18)<3)*np.clip(f*4+.5,0,1)*dry,cl,0 if bio else .8); put(zero(f,2.2)*dry,cl,0 if bio else 1)
	if bio: nd=[]
	del ii,jj
	K9=9; n3=-s3; lo=lambda k,a: np.minimum(n3-np.roll(n3,k,a),n3-np.roll(n3,-k,a)); dg=lambda k,q: np.minimum(n3-np.roll(np.roll(n3,k,0),q*k,1),n3-np.roll(np.roll(n3,-k,0),-q*k,1)); rv=np.zeros((NF_,NF_),bool)
	for v in r['curves']: q=((v-(E0-MA))/FS).astype(int); q=q[((q>=0)&(q<NF_)).all(1)]; rv[q[:,0],q[:,1]]=True
	sink=(np.maximum.reduce([lo(K9,0),lo(K9,1),dg(7,1),dg(7,-1)])>7)&(np.maximum.reduce([lo(1,0),lo(1,1),dg(1,1),dg(1,-1)])>=0)&~(mor(wat|rv,12,np.maximum)>.5); h=n3
	for _ in range(14): h=blur(h)
	gy,gx=np.gradient(h); hyy,hyx=np.gradient(gy); hxy,hxx=np.gradient(gx); hxy=(hxy+hyx)/2; lam=(hxx+hyy)/2-np.sqrt(((hxx-hyy)/2)**2+hxy**2); nx,ny=hxy,lam-hxx; k=abs(lam-hyy)>abs(lam-hxx); nx=np.where(k,lam-hyy,nx); ny=np.where(k,hxy,ny); g=[big(v) for v in (gx,gy,nx,ny,lam)]; gx,gy,nx,ny,lam=g; a=np.clip(2.2-abs(gx*nx+gy*ny)/np.maximum(np.hypot(nx,ny),1e-9)/np.maximum(-lam,1e-6)*V,0,1)*(lam<-.12)*soft(mor(sink,3,np.maximum)); q=M//1000; lw=mor(a.reshape(1000,q,1000,q).max((1,3))>.4,1,np.maximum)>.5; L=label(lw); keep=np.zeros(L.max()+1,bool); nv=0
	i,j=np.nonzero(L); l=L[i,j]; mn=[np.full(len(keep),9999) for _ in 'ab']; mx=[np.zeros(len(keep),int) for _ in 'ab']
	for q_,v in enumerate((i,j)): np.minimum.at(mn[q_],l,v); np.maximum.at(mx[q_],l,v)
	keep=np.hypot(np.maximum(mx[0]-mn[0],0),np.maximum(mx[1]-mn[1],0))*W/1000>=600; keep[0]=False; nv=int(keep.sum()); put(a*np.kron(keep[L],np.ones((q,q),np.float32)),CO['val'],0 if bio else 1)
	put(soft(pool),BR[2] if bio else LC); im=Image.fromarray(np.clip(base,0,255).astype('uint8')); del base; ch=chains(s,y,sea); Q=2; k=M*Q/W; bg=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(bg)
	for wd,co in ((17,DK),(9,BR[0])) if bio else ((9,CO['chain']),):
		for v in ch: d.line([((b_-E0)*k,(a-E0)*k) for a,b_ in v],fill=co,width=wd,joint='curve')
	im=water(bg.resize((M,M),Image.LANCZOS),r,WIN,3.4,Q=2,cols=BR[1:] if bio else None,case=DK if bio else None); d=ImageDraw.Draw(im); z=crop(s3).copy(); real=crop(yf); tops=[]
	while len(tops)<60:                          # highest points, at least 1,500 blocks apart
		i,j=np.unravel_index(z.argmax(),z.shape)
		if z[i,j]<170: break
		z[max(0,i-150):i+150,max(0,j-150):j+150]=0; c=real[max(0,i-8):i+9,max(0,j-8):j+9]; tops.append((i,j,c.max()))
	for i,j,h_ in tops:
		X,Y=(j+.5)*V,(i+.5)*V; d.polygon((X-10,Y+8,X+10,Y+8,X,Y-11),fill=(20,20,20),outline=(255,255,255)); t=f'{h_:.0f}'; tw=d.textlength(t,font=F(24,True)); X=X+14 if X+18+tw<M else X-16-tw; d.text((X,min(max(Y-15,2),M-34)),t,font=F(24,True),fill=(20,20,20),stroke_width=3,stroke_fill=(255,255,255))
	inn=lambda v: ((v>=E0)&(v<E0+W)).all(1); km=lambda X: sum((np.hypot(*np.diff(v,axis=0).T)*inn(v[:-1])).sum() for v in X if len(v)>1)/1e3; Lk=label(r['lake'][C0,C0]); nl=int((np.bincount(Lk.ravel())[1:]>=8).sum()); np_=sum(E0<=(v[0]+.5)*STEP<E0+W and E0<=(v[1]+.5)*STEP<E0+W for v in r['ponds']); la=(~crop(sf)).sum()*1e-4
	info=dict(land=la,plateaus=npl,plat_share=crop(plat).sum()*1e-4/la,valleys=nv,dunes=nd,chains=km(ch),rivers=km(r['curves']),lakes=nl,ponds=np_,pools=crop(pool).sum()*1e-4,tops=[round(float(v[2])) for v in tops[:5]])
	if bio: return frame(im,f'Seed {no}: biome colors with features',f'{s}. {W:,} x {W:,} blocks around 0, 0 (cross), one point per {FS} blocks. Light and shade come from the height; the numbers are the heights of the highest points.',f"{km(ch):,.0f} km of mountain chains, {km(r['curves']):,.0f} km of rivers (dashed: underground), {nl} lakes from 0.02 km², {np_:,} ponds, {npl} plateaus; the {len(tops)} highest peaks are marked. Worked out outside the game, before any new balancing of the biomes.",
		[('Mountain chain',BR[0],'line'),('Peak',(20,20,20),'peak'),('River',BR[1],'line'),('Lake',BR[2],''),('Pond',BR[3],''),('Plateau',PLB,'open')]+[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),'') for t,q in LEG],f'seed_{no}_biomes_features.png'),info
	return frame(im,f'Seed {no}: detailed map',f'{s}. {W:,} x {W:,} blocks around 0, 0 (cross), one point per {FS} blocks. Land and sea floor colored by height, thin lines every 50 blocks of height, brown where it is steep, numbers: height of the highest points.',f"{km(ch):,.0f} km of mountain chains, {km(r['curves']):,.0f} km of rivers (dashed: underground), {nl} lakes from 0.02 km², {np_:,} ponds, {npl} plateaus. {'Dune areas show where the two dune biomes lie; the dunes themselves are not in the heights' if any(v for _,v in nd) else 'No area of the two dune biomes reaches 0.25 km² here'}. Worked out outside the game.",
		[('Mountain chain',CO['chain'],'line'),('River',RC,'line'),('Lake',LC,''),('Pond',PC,''),('Valley floor without a river',CO['val'],'line'),('Plateau',CO['plat'],'open')]+[l for l,(_,v) in zip((('Low dunes: minecraft:desert',CO['low'],'hatch'),('Steep dunes: terralith:ancient_sands',CO['steep'],'hatch2')),nd) if v]+[(f'{h_}',HC[k][1],'') for k,h_ in ((1,64),(3,120),(5,200))]+[('240 and over',HC[6][1],'')],f'seed_{no}_detailed.png'),info
def job(q): t=time.time(); r=globals()[q[0]](q[1],load(q[1])); return r,'%.0f s'%(time.time()-t)
if __name__=='__main__':
	no=int(sys.argv[1]); which=sys.argv[2:] or ['sizes','biome','detail']
	with Pool(3) as Q_:
		for r in Q_.imap_unordered(job,[(w,no) for w in which]): print(r,flush=True)
