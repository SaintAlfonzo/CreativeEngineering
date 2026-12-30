# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # the picture: biome colors with rivers, lakes and river ponds, 19,000 x 44,000 blocks
M=int(os.environ.get('M',5500)); V=M/W; PX=round(2*VX*V); X0=round((RF-VX)*V)
def view(no,info=''):
	s=seed_of(no); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); A_=loaded(w); s,y,b,sea,x,yf,bf,sf=A_; r=water_of(R,y); r['ponds']=[v for v in r['ponds'] if v[3]>0]; pool=(yf<62)&~sf; Lp=label(pool); pool&=np.bincount(Lp.ravel())[Lp]>=20
	base=np.asarray(biome(no,A_,M,True),np.float32).copy(); base*=1-(.38*np.clip((56-up(np.where(sea,y,62)[C0,C0],M))/44,0,1))[...,None]      # deep sea darker in every climate
	for q,co in ((3,DK),(0,BR[2])):
		m=pool.astype(np.float32)
		for _ in range(q): m=np.maximum.reduce([m]+[np.roll(m,z,a) for a in (0,1) for z in (1,-1)])
		a=np.clip((up(blur(m)[CF,CF],M)-.5)*3+.5,0,1)[...,None]*(up(sf[CF,CF].astype(np.float32),M)<.5)[...,None]; base=base*(1-a)+np.array(co,np.float32)*a
	im=water(Image.fromarray(np.clip(base,0,255).astype('uint8')),r,WIN,3.4,Q=2,cols=BR[1:],case=DK).crop((X0,0,X0+PX,M)); return im,A_,r
def framed(im,no,lines):
	z=M/5500; g=round(90*z); FT=lambda k,b=False: F(round(k*z),b); H_=round((250+34*len(lines))*z); out=Image.new('RGB',(PX+2*g,H_+M+g),BG); out.paste(im,(g,H_)); d=ImageDraw.Draw(out); d.text((g,18*z),f'Seed {no}: one clustered land mass, border of 15,000 x 40,000',font=FT(50,True),fill=INK); yy=88*z
	for l in lines: d.text((g,yy),l,font=FT(26),fill=INK2); yy+=34*z
	X=g; yy+=12*z; lg=[('River',BR[1],1),('Lake',BR[2],0),('Pond at the end of a river',BR[3],0)]+[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),0) for t,q in LEG]+[('Border',(20,20,20),2)]
	for t,c,k in lg:
		tw=d.textlength(t,font=FT(27))
		if X+48*z+tw>g+PX: X=g; yy+=46*z
		if k==1: d.line((X,yy+16*z,X+36*z,yy+16*z),fill=c,width=round(7*z))
		elif k==2: d.rectangle((X,yy+2*z,X+36*z,yy+30*z),outline=c,width=max(1,round(4*z)))
		else: d.rounded_rectangle((X,yy+2*z,X+36*z,yy+30*z),5*z,fill=c,outline=(110,110,110))
		d.text((X+46*z,yy),t,font=FT(27),fill=INK); X+=76*z+tw
	qx=lambda v: g+PX/2+v*V; qy=lambda v: H_+M/2+v*V
	for wd,co,e in ((round(11*z),(255,255,255),3*z),(round(5*z),(20,20,20),0)): d.rectangle((qx(-7500)-e,qy(-20000)-e,qx(7500)+e,qy(20000)+e),outline=co,width=max(1,wd))
	for wd,co in ((11,(255,255,255)),(5,(214,48,49))): wd=max(1,round(wd*z)); k=22*z; d.line((qx(0)-k,qy(0),qx(0)+k,qy(0)),fill=co,width=wd); d.line((qx(0),qy(0)-k,qx(0),qy(0)+k),fill=co,width=wd)
	for v in range(-20000,20001,5000):
		t=f'{v:,}'; f=FT(24); tw=d.textlength(t,font=f); tl=Image.new('RGB',(int(tw)+2,max(1,round(30*z))),BG); ImageDraw.Draw(tl).text((0,0),t,font=f,fill=INK2); tl=tl.rotate(90,expand=True); out.paste(tl,(round(g-46*z),round(qy(v)-tl.height/2))); d.line((g-12*z,qy(v),g,qy(v)),fill=INK2,width=2)
	for v in (-7500,-5000,0,5000,7500): t=f'{v:,}'; f=FT(24); d.text((qx(v)-d.textlength(t,font=f)/2,H_+M+16*z),t,font=f,fill=INK2); d.line((qx(v),H_+M,qx(v),H_+M+12*z),fill=INK2,width=2)
	d.text((qx(2500)-60*z,H_+M+16*z),'x (east)',font=FT(24),fill=INK2); t='North'; d.text((g+PX-d.textlength(t,font=FT(30,True))-20*z,H_+14*z),t,font=FT(30,True),fill=(255,255,255)); t='South'; d.text((g+PX-d.textlength(t,font=FT(30,True))-20*z,H_+M-52*z),t,font=FT(30,True),fill=(255,255,255)); return out
if __name__=='__main__':
	no=int(sys.argv[1]); lines=[l for l in open(D+f'pangea_{no}.txt').read().split('\n') if l] if os.path.exists(D+f'pangea_{no}.txt') else ['try']; im,_,_=view(no); o=framed(im,no,lines); f=sys.argv[2] if len(sys.argv)>2 else OUT+f'seed_{no}_clustered_world.png'; o.point(lambda v: v&252 if v<252 else v).save(f,optimize=True); print(f,o.size,'%.1f MB'%(os.path.getsize(f)/1e6))
