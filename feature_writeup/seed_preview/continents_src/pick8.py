# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # land and water of several seeds with the clustered world, one sheet to pick from
NOS=range(int(sys.argv[1]),int(sys.argv[2])+1) if len(sys.argv)>2 else range(23,31); PW,PH=475,1100      # picture of 19,000 x 44,000 blocks, 40 blocks per point
def form(s): return s,shape_big(s,P)[0]
def part(q): r=ground_at(q); return q[0],q[1],r[2]
if __name__=='__main__':
	t=time.time(); f=D+'pick8.pkl'; SD=[seed_of(k) for k in NOS]
	with Pool(6) as Q_:
		A=dict(Q_.imap_unordered(form,SD,chunksize=1)); print('land %.0f s'%(time.time()-t),flush=True); Y={s:np.full((WB//STEP,)*2,40,np.float32) for s in SD}
		for s,i,y in Q_.imap_unordered(part,[(s,i,J0,384,STEP,A[s],'k') for s in SD for i in (272,656,1040)],chunksize=1): Y[s][i:i+384,J0:J1]=y
	print('ground %.0f s'%(time.time()-t)); LAND,WATER,LINE=(196,190,150),(58,106,176),(40,44,40); gx,g0,top=24,30,176; im=Image.new('RGB',(2*g0+len(SD)*(PW+gx)-gx,top+PH+120),BG); d=ImageDraw.Draw(im); lo=(WB//2-VX)//STEP; box=BD>0
	d.text((g0,16),'Eight seeds to pick from: larger continents, land and water',font=F(44,True),fill=INK); d.text((g0,76),'Each picture is 19,000 x 44,000 blocks, north at the top, one point per 50 blocks. Black frame: border of 15,000 x 40,000. Red cross: 0, 0. Picked from 24 random seeds: at least 45 % land and two separate continents.',font=F(25),fill=INK2)
	X=g0
	for n_,c in (('Land',LAND),('Water',WATER)): d.rounded_rectangle((X,122,X+34,150),5,fill=c,outline=(110,110,110)); d.text((X+44,120),n_,font=F(25),fill=INK); X+=150
	for k,(no,s) in enumerate(zip(NOS,SD)):
		y=np.where(BD<500,np.minimum(Y[s],40),Y[s]); sea=low_sea(y); L=label(~sea); A_=np.bincount(L.ravel())*.0025; A_[0]=0; big=np.sort(A_[A_>=20])[::-1]; m=len(y)//2; x=g0+k*(PW+gx);
		c=np.asarray(Image.fromarray(blur((~sea).astype(np.float32))[I0+8:I1-8,lo:lo+2*VX//STEP]).resize((PW*3,PH*3),Image.BICUBIC)); a=c>.5; e=np.zeros_like(a)
		for ax in (0,1):
			for z in (1,2,-1): e|=np.roll(a,z,ax)!=a
		p=np.where(a[...,None],LAND,WATER); p=np.where(e[...,None],LINE,p); p=Image.fromarray(p.astype('uint8')).resize((PW,PH),Image.LANCZOS); im.paste(p,(x,top)); K_=PW/(2*VX); cx,cy=x+PW/2,top+PH/2; d.rectangle((cx-7500*K_,cy-20000*K_,cx+7500*K_,cy+20000*K_),outline=(15,15,15),width=3)
		for wd,co in ((8,(255,255,255)),(4,(214,48,49))): d.line((cx-12,cy,cx+12,cy),fill=co,width=wd); d.line((cx,cy-12,cx,cy+12),fill=co,width=wd)
		at=L[m,m]; la=(~sea&box); d.text((x,top+PH+10),f'Seed {no}',font=F(32,True),fill=INK); d.text((x,top+PH+50),f'{la[box].mean()*100:.0f} % land, {la.sum()*.0025:.0f} km²; 0, 0 is '+('on land' if at else 'in the sea'),font=F(22),fill=INK2); d.text((x,top+PH+80),'Large: '+', '.join(f'{v:.0f}' for v in big[:6])+' km²',font=F(22),fill=INK2); print(no,s,'land %.0f %%'%(la[box].mean()*100),big.round(),'islands',int(((A_<20)&(A_>=.1)).sum()),'nearest %.0f'%BD[la].min(),'0,0',bool(at))
	im.save(OUT+f'clustered_seeds_{NOS[0]}_{NOS[-1]}.png',optimize=True); print(im.size,'%.0f s'%(time.time()-t))
