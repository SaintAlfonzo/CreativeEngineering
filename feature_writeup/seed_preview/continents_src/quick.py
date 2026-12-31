# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle      # rough look at many seeds: ground at one point per 50 blocks, no rivers; flat colors for 16 kinds of land and sea: python3 quick.py work 39 ... | python3 quick.py draw out.png 39 ...
OUT=lambda s: f'{D}quick_{s}.npz'; Q50=STEP//FS
KIND=dict(warm_ocean=('Warm ocean',(84,205,215)),lukewarm_ocean=('Lukewarm ocean',(58,128,205)),cold_ocean=('Cold ocean',(38,62,132)),desert=('Desert',(242,216,128)),mesa=('Mesa',(205,88,42)),jungle=('Jungle',(48,178,28)),savanna=('Savanna',(178,160,52)),forest=('Forest',(24,98,44)),plains=('Plains',(164,216,104)),swamp=('Swamp',(98,70,44)),mountain=('Mountain',(124,124,128)),cold=('Cold',(240,243,248)),frozen=('Frozen',(148,212,250)),flower=('Flower',(255,128,200)),volcanic=('Volcanic',(112,8,24)),special=('Special',(136,40,214)))
def work(no):
	s=seed_of(no); t=time.time(); T=[]; say=lambda v: T.append('%s %.0f'%(v,time.time()-t)); n=WB//STEP; f=f'{D}q7_{s}.npz'
	with Pool(3) as Q_:
		if os.path.exists(f): z=np.load(f); y,e,isl=z['y'],z['e'],z['isl']
		else:
			a,ld,_=shape_big(s,P); isl=reach(B.ISL,100); a=(a.astype(np.float32),*B.north(s,edt(~ld))); say('land'); y=np.full((n,n),40,np.float32); e=np.zeros((n,n),np.float32)
			for i,j,y_,e_ in Q_.imap_unordered(coarse,[(s,i,j,128,STEP,a,'c') for i in range(I0,I1,128) for j in range(J0,J1,128)]): y[i:i+128,j:j+128]=y_; e[i:i+128,j:j+128]=e_
			y=np.where(BD<np.where(isl,150,B.KEEP-B.heads(s,n)),np.minimum(y,40),y); np.savez(f,y=y,e=e,isl=isl)
	yf=np.full((NF_,NF_),40,np.float32); yf[:(I1-I0)*Q50,:(I1-I0)*Q50]=np.asarray(Image.fromarray(y[I0:I1,I0:I1]).resize(((I1-I0)*Q50,)*2,Image.BICUBIC)); y,yf=no_slivers(y,yf,isl); say('ground'); sea=low_sea(y); ts,ch,L,C=B.climate(s,y,e,sea,I0,I1,J0,J1); say('climate')
	h,w=(I1-I0)*STEP//GS,(J1-J0)*STEP//GS; z0,x0=I0*STEP-WB/2,J0*STEP-WB/2; v0=(J0-I0)*Q50; box=(slice(0,h*2),slice(v0,v0+w*2)); Z=B.zones(L,NF_,FS)[box][::2,::2].astype(int); C=[v-WB/2 for v in C]
	S20=np.asarray(Image.fromarray(sea[I0:I1,J0:J1].astype(np.float32)).resize((w,h),Image.BILINEAR))>.02; Y20=yf[box].reshape(h,2,w,2).mean((1,3)); land=~((yf[box][::2,::2]<62)&S20); AREA['gap']=LY.GAP; p=LY.Plan(s,land,Y20,Z,Areas(s,land,z0,x0,C,L,Z),z0,x0); say('layout')
	np.savez_compressed(OUT(s),bio=p.bio,land=p.land,zone=p.Z.astype(np.uint8),sky=p.sky,bd=p.bd.astype(np.float32)); return no,'; '.join(T)
def kinds():                                   # biome number -> kind; None: takes the kind of the land behind it
	from famcol import colors; FC=colors(); R={}
	for k,n in enumerate(LY.NB):
		if n not in FC: continue
		f=FC[n][0]; R[k]={'Sand':'desert','Red sand':'desert','Terracotta':'mesa','Savanna':'savanna','Jungle':'jungle','Forest':'forest','Clearing':'forest','Plains':'plains','Swamp':'swamp','Rock':'mountain','Snowy':'cold','Ice':'cold','Coast':None,'Flower':'flower','Volcanic':'volcanic'}.get(f,'special')
		if n in ('frozen_peaks','snowy_slopes','frozen_cliffs'): R[k]='mountain'
		if n=='gravel_desert': R[k]='plains'
		if n.startswith('amethyst'): R[k]='flower'
	return R
def panel(no):
	z=np.load(OUT(seed_of(no))); land,Z,bio=z['land'],z['zone'],z['bio'].copy(); K_=list(KIND); R=kinds(); T=np.full(256,255,np.uint8)
	for k,v in R.items():
		if v: T[k]=K_.index(v)
	g=T[bio]; low=np.isin(g,[K_.index(v) for v in ('forest','plains','cold')]); g[land&low&(Z==1)]=K_.index('cold'); g[land&low&(Z==0)]=K_.index('frozen'); hole=land&(g==255); g[~land]=254
	for _ in range(40):                        # shores
		if not hole.any(): break
		for a in ((0,1),(0,-1),(1,0),(-1,0)): q=np.roll(g,a,(0,1)); t=hole&(q<250); g[t]=q[t]; hole&=~t
	g[land&(g>250)]=K_.index('plains'); g[~land]=np.array([K_.index(v) for v in ('cold_ocean','cold_ocean','lukewarm_ocean','lukewarm_ocean','warm_ocean')])[Z[~land]]; ins=z['bd']>0; share=np.bincount(g[land&ins],minlength=len(K_))/(land&ins).sum()*100; g[z['sky']>0]=K_.index('special')
	i=np.flatnonzero(ins.any(1)); j=np.flatnonzero(ins.any(0)); c=(slice(i[0],i[-1]+1),slice(j[0],j[-1]+1)); names={LY.NB[k] for k in np.unique(bio[land&ins]) if k in R}; bands=np.bincount(Z[land&ins],minlength=5)/(land&ins).sum()*100
	return no,np.array([v[1] for v in KIND.values()],np.uint8)[g[c]],share,(land&ins).sum()/ins.sum()*100,len(names),bands
if __name__=='__main__':
	NO=[int(v) for v in sys.argv[2 if sys.argv[1]=='work' else 3:]]
	if sys.argv[1]=='work':
		for no in NO: print(*work(no),flush=True)
		sys.exit()
	PW,PH,G=460,1150,34; F_=lambda n,b=False: ImageFont.truetype('DejaVuSans-Bold.ttf' if b else 'DejaVuSans.ttf',n); O=Image.new('RGB',(G+len(NO)*(PW+G),190+PH+70),(250,250,248)); d=ImageDraw.Draw(O); d.text((G,18),f'Rough look at seeds {NO[0]} to {NO[-1]}',font=F_(44,True),fill=(24,24,28)); d.text((G,74),'Border 16,000 x 40,000 blocks, north at the top. No rivers, coarse ground. Cold and frozen: all low land of those bands. Flower: also the jungle ones. Special: rare islands and skylands.',font=F_(24),fill=(92,92,98)); X=G
	for n,c in KIND.values(): d.rectangle((X,120,X+34,146),fill=c,outline=(90,90,95)); d.text((X+42,119),n,font=F_(23),fill=(24,24,28)); X+=70+d.textlength(n,font=F_(23))
	for k,no in enumerate(NO):
		no,a,sh,l,nb,bands=panel(no); x=G+k*(PW+G); d.text((x,158),f'Seed {no}',font=F_(28,True),fill=(24,24,28)); d.text((x+150,163),f'{l:.0f} % land',font=F_(22),fill=(92,92,98)); O.paste(Image.fromarray(a).resize((PW,PH),Image.NEAREST),(x,196)); d.rectangle((x,196,x+PW-1,196+PH-1),outline=(24,24,28)); d.text((x,204+PH),' '.join(f'{v:.0f}' for v in bands)+' % by band',font=F_(20),fill=(92,92,98)); print(no,'land %.0f, biomes %d, bands %s'%(l,nb,bands.round().astype(int).tolist()),{n:round(float(v),1) for n,v in zip(KIND,sh) if v})
	O.save(sys.argv[2],optimize=True); print(O.size)
