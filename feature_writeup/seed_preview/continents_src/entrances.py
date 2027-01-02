# SPDX-License-Identifier: GPL-3.0-only
"""entrances.py OUT.png: how far the entrances of underground rivers of s35_n1 are sunk and stretched, and why (plan_rivers.md 12.2)"""
import os,sys,zipfile,json,numpy as np
from PIL import Image,ImageDraw,ImageFont
os.environ['REG']=os.path.expanduser('~/.local/share/atlauncher/instances/GenTest/saves/s35_n1/dimensions/creativepreview/s35_n1/region/'); import region_look as look
z=zipfile.ZipFile(os.path.expanduser('~/.cache/ce_preview/worlds/s35_n1.zip')); m=json.load(z.open('meta.json')); g=m['grid']; gr=np.frombuffer(z.read('ground'),'<f4').reshape(g['h'],g['w'])
def at(x,zz):
	u=(x-g['x0'])/10-.5; v=(zz-g['z0'])/10-.5; j,i=np.floor(u).astype(int),np.floor(v).astype(int); t,s=u-j,v-i; return gr[i,j]*(1-t)*(1-s)+gr[i,j+1]*t*(1-s)+gr[i+1,j]*(1-t)*s+gr[i+1,j+1]*t*s
line=lambda r:np.array(r['points'],float); T=[(i,line(r)) for i,r in enumerate(m['rivers']) if r['kind']=='tunnel']; O=[(i,line(r)) for i,r in enumerate(m['rivers']) if r['kind']!='tunnel']
def along(P,lo,hi):                                                   # blocks lo..hi from P[0]
	d=np.r_[0,np.cumsum(np.hypot(*np.diff(P[:,:2],axis=0).T))]; s=np.arange(lo,min(hi,int(d[-1]))); return s,np.interp(s,d,P[:,0]),np.interp(s,d,P[:,1])
H=96; off=np.arange(-40,41); Y0,Y1=50,150; M=[]
for i,P in T:
	for side in (0,1):
		Q=P[::-1] if side else P; best=None
		for j,o in O:
			for e in (0,1):
				R=o[::-1] if e else o; d=np.hypot(*(R[0,:2]-Q[0,:2]))
				if d<14 and len(R)>6 and (best is None or d<best[0]): best=(d,j,R)
		if best is None: continue
		qd=np.r_[0,np.cumsum(np.hypot(*np.diff(Q[:,:2],axis=0).T))]; k0=int(round(qd[np.hypot(Q[:8,0]-best[2][0,0],Q[:8,1]-best[2][0,1]).argmin()])); s1,x1,z1=along(Q,k0,60); s0,x0,z0=along(best[2],1,70)
		if len(s1)<35 or len(s0)<45: continue
		s=np.r_[k0-s0[::-1],s1]; px=np.r_[x0[::-1],x1]; pz=np.r_[z0[::-1],z1]; k=np.ones(9)/9; f=lambda a:np.convolve(np.pad(a,4,'edge'),k,'valid'); px,pz=f(px),f(pz); tx,tz=np.gradient(px),np.gradient(pz); l=np.hypot(tx,tz)+1e-9; tx/=l; tz/=l
		cx,cz=int(Q[0,0]),int(Q[0,1]); A=look.area(cx-H,cz-H,cx+H,cz+H)
		if (A[0]<0).mean()>.15: continue
		M.append((i,side,cx,cz,best[2][0,3],Q[0,3],s,px,pz,tx,tz,A))
n=[e.split(':')[1].rstrip('~') for e in look.NAMES]; soft={'air','cave_air','void_air','grass','tall_grass','fern','large_fern','vine','cave_vines','cave_vines_plant','snow','hanging_roots','spore_blossom','glow_lichen','moss_carpet','azalea','flowering_azalea','big_dripleaf','big_dripleaf_stem','dandelion','poppy','icicle'}
SP=[]; air=np.array([e in soft or any(k in e for k in('leaves','_log','flower','tulip','bluet','allium','daisy','valley','mushroom','sapling')) for e in n]); wat=np.array([e in('water','seagrass','tall_seagrass','kelp','kelp_plant','ice') for e in n]); out=[]
for i,side,cx,cz,ho,ht,s,px,pz,tx,tz,A in M:
	X=np.floor(px[:,None]-tz[:,None]*off).astype(int)-cx+H; Z=np.floor(pz[:,None]+tx[:,None]*off).astype(int)-cz+H; ok=(X>=0)&(X<2*H)&(Z>=0)&(Z<2*H); V=A[:,Z.clip(0,2*H-1),X.clip(0,2*H-1)][Y0+64:Y1+64]; rock=~air[V]&~wat[V]; cov=np.flip(np.maximum.accumulate(np.flip(rock,0),0),0); code=np.where(~ok[None],3,np.where(rock,1,np.where(wat[V],np.where(cov,5,4),np.where(cov,2,0))))
	mid=np.abs(off)<=2; c=cov[65-Y0][:,mid].mean(1)>.5; w=np.convolve(c,np.ones(8),'valid')>=7; h=np.flatnonzero(w&c[:len(w)]&(s[:len(w)]>-15))
	if not len(h): continue
	q=h[0]; roof=int(s[q]); nat=at(px[:,None]-tz[:,None]*off,pz[:,None]+tx[:,None]*off); rec={}
	ceil=np.array([next((y for y in range(64,Y1) if rock[y-Y0,min(q+4,len(s)-1),40+o]),0) for o in (-2,0,2)]).max()
	for y in (68,72,76,80,84,88):
		op=(code[y-Y0]==0)|(code[y-Y0]==2); side_=[]
		for sg in (-1,1):                                            # edge of the cut on each side, by distance along the river
			e=np.array([next((a for a in range(0,40) if code[y-Y0][k,40+sg*a]==1),40) for k in range(len(s))]); side_.append(e)
		natw=(nat<y); far=max(0,q-45); W=side_[0]+side_[1]; wide=np.median(W[far:far+8]); near_=np.median(W[max(0,q-3):q]) if q>3 else 0; rec[y]=(int(wide),int(np.median(W[q-25:q-20])) if q>25 else -1,int(np.median(W[q-12:q-8])) if q>12 else -1,int(near_))
	natroof=nat[:,mid].mean(1); need=np.flatnonzero((natroof>=ceil+4)&(s>-60)); k=q
	while k>0 and natroof[k-1]>=ceil+4: k-=1
	st={}
	for y in (65,70,76,82):
		op=code[y-Y0]!=1; W=np.array([next((a for a in range(0,40) if not op[k,40+a]),40)+next((a for a in range(0,40) if not op[k,40-a]),40) for k in range(q)]); W=np.convolve(np.pad(W,2,'edge'),np.ones(5)/5,'valid'); full=np.median(W[:12]); e=q-1
		while e>0 and W[e]<.85*full: e-=1
		st[y]=(int(full),int(s[q]-s[e]))
	print('   full width of the cut and blocks from there to the roof, by level',st); SP.append([st[y][1] for y in (65,70,76,82)] if ho>10 else [np.nan]*4)
	out.append(dict(r=i,side=side,x=int(px[q]),z=int(pz[q]),ho=ho,ht=ht,roof=roof,could=int(s[k]),ceil=int(ceil),rec=rec,code=code,s=s,q=q,nat=nat,gx=px[:,None]-tz[:,None]*off,gy=pz[:,None]+tx[:,None]*off)); print(i,side,(int(px[q]),int(pz[q])),f'half open {ho:.0f} tunnel {ht:.0f} roof starts {roof}, ceiling y {ceil}, map ground would cover it from {int(s[k])}; width of the cut by level 45, 22, 10, 2 blocks before the roof',rec)
v=np.array([(o['roof'],o['ho'],o['roof']-o['could']) for o in out],float); print(len(out),'median roof start, half of open river, could be moved forward',np.median(v,0))
print('median by level 65,70,76,82',np.nanmedian(np.array(SP,float),0)); print('inland: could be moved forward',sorted(int(o['roof']-o['could']) for o in out if o['ho']>10))
R=m['rivers']
def dist(P,x,y):                                         # distance to a line minus its half width, and position along it
	P=np.array(P,float); best=np.full(x.shape,1e9);
	for a,b in zip(P[:-1],P[1:]):
		v=b[:2]-a[:2]; t=np.clip(((x-a[0])*v[0]+(y-a[1])*v[1])/max((v**2).sum(),1e-6),0,1); best=np.minimum(best,np.hypot(x-a[0]-v[0]*t,y-a[1]-v[1]*t)-(a[3]+(b[3]-a[3])*t))
	return best
pick=[o for o in out if o['ho']>10]; tot=[]
for o in pick:
	T=np.array(R[o['r']]['points'],float); Q=T[::-1] if o['side'] else T; d=np.r_[0,np.cumsum(np.hypot(*np.diff(Q[:,:2],axis=0).T))]; ends=[]
	for j,r in enumerate(R):
		if r['kind']!='tunnel':
			for e in (0,-1):
				p=np.array(r['points'][e],float); k=np.hypot(Q[:8,0]-p[0],Q[:8,1]-p[1]);
				if k.min()<9: ends.append((round(float(d[k.argmin()]),0),round(float(p[3]),1)))
	print(o['r'],o['side'],'open river ends this far inside the tunnel line, half width:',ends,'-> sum',[round(a+b) for a,b in ends],'roof starts',o['roof'])
# does the cut follow "tunnel nearer than river"?
off=np.arange(-40,41); B=[]
for o in pick:
	c=o['code']; s=o['s']; top=np.array(50+99-np.argmax((c[::-1]==1),0)); op=[r['points'] for r in R if r['kind']!='tunnel']; gx=o['gx']; gy=o['gy']
	near=[p for p in op if np.hypot(np.array(p)[:,0]-o['x'],np.array(p)[:,1]-o['z']).min()<90]; od=np.min([dist(p,gx,gy) for p in near],0); td=np.min([dist(r['points'],gx,gy) for r in R if r['kind']=='tunnel' and np.hypot(np.array(r['points'])[:,0]-o['x'],np.array(r['points'])[:,1]-o['z']).min()<90],0)
	k=(od>4)&(od<14)&(o['nat']>80)&(c[0]!=3)&(s[:,None]>-65)&(s[:,None]<45); B.append(np.c_[(td-od)[k],(o['nat']-top)[k]/(o['nat'][k]-63)])
B=np.concatenate(B); print('4 to 14 blocks beside the river, ground over y 80: share of the ground cut away, by (distance to tunnel - distance to river)');
for a in range(-24,28,4):
	q=B[(B[:,0]>=a)&(B[:,0]<a+4),1]; print(f'{a:4d}..{a+4:3d}: {np.median(q):.2f} ({len(q)})' if len(q)>20 else f'{a}: -')
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14); K=3; LV=(65,70,76,82,88); PAL=np.array([(236,240,244),(120,120,120),(255,200,120),(255,255,255),(70,120,215),(20,45,120)],np.uint8)
show=[o for o in pick if (o['r'],o['side']) in ((5,1),(11,1),(16,0),(5,0))]; w=81*K; lo,hi=-60,45; h=(hi-lo)*K; LW=(hi-lo)*K; W=70+len(LV)*(w+10)+LW+20; HH=h+34; I=Image.new('RGB',(W,HH*len(show)+62),'white'); D=ImageDraw.Draw(I)
D.text((8,6),'Entrances of underground rivers, seed 35 (s35_n1). Left: cuts at five heights seen from above, river runs in at the bottom, tunnel at the top. Right: cut along the middle.',fill='black',font=F)
x=8
for t,c in (('rock',1),('open to the sky',0),('open water',4),('water under the roof',5),('air under the roof',2)):
	D.rectangle((x,28,x+16,42),fill=tuple(int(v) for v in PAL[c]),outline='black'); D.text((x+22,27),t,fill='black',font=F); x+=40+D.textlength(t,font=F)
D.line((x,35,x+22,35),fill=(210,30,30),width=3); D.text((x+28,27),'hillside before the river was cut',fill='black',font=F); x+=290; D.line((x,35,x+22,35),fill=(30,150,60),width=2); D.text((x+28,27),'planned start of the tunnel',fill='black',font=F)
for n,o in enumerate(show):
	y0=62+n*HH; s=o['s']; a=np.searchsorted(s,lo); b=np.searchsorted(s,hi); D.text((6,y0+h//2-20),f"{o['x']},",fill='black',font=F); D.text((6,y0+h//2-2),f"{o['z']}",fill='black',font=F)
	for i,y in enumerate(LV):
		c=o['code'][y-50,a:b][::-1]; nat=o['nat'][a:b][::-1]; im=Image.fromarray(PAL[c]).resize((w,c.shape[0]*K),0); d=ImageDraw.Draw(im); hh=nat>=y
		for r,q in zip(*np.nonzero(hh[:,1:]!=hh[:,:-1])): d.line(((q+1)*K,r*K,(q+1)*K,r*K+K),fill=(210,30,30),width=2)
		for r,q in zip(*np.nonzero(hh[1:]!=hh[:-1])): d.line((q*K,(r+1)*K,q*K+K,(r+1)*K),fill=(210,30,30),width=2)
		g=int((s[b-1]-0)*K); d.line((0,g,w,g),fill=(30,150,60),width=2); X=70+i*(w+10); I.paste(im,(X,y0+20)); D.text((X,y0+2),f'y {y}',fill='black',font=F)
	c=o['code'][:60,a:b,40][::-1]; im=Image.fromarray(PAL[c]).resize((c.shape[1]*K,60*K),0); d=ImageDraw.Draw(im); nat=o['nat'][a:b,40]; d.line([(j*K,(109-v+.5)*K) for j,v in enumerate(nat)],fill=(210,30,30),width=2); g=int((0-s[a])*K); d.line((g,0,g,60*K),fill=(30,150,60),width=2); X=70+len(LV)*(w+10); I.paste(im,(X,y0+20)); D.text((X,y0+2),'along the middle, y 50 to 109',fill='black',font=F)
I.save(sys.argv[1],optimize=True); print(I.size)
