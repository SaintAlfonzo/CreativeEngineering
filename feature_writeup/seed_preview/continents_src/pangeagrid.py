# SPDX-License-Identifier: GPL-3.0-only
import os; os.environ.setdefault('M','2500')      # several worlds side by side with everything drawn: python3 pangeagrid.py grid.png "title" 33 37 38 32
from pangeapic import *
def panel(no): im,w,r,ch=view(no,True); return no,im,w['s'],facts(w,r,ch),(np.bincount(np.digitize(w['tq'][(BD>0)&~low_sea(w['y'])],(-.45,-.15,.2,.55)),minlength=5)/((BD>0)&~low_sea(w['y'])).sum()*100).round().astype(int)
if __name__=='__main__':
	NO=[int(v) for v in sys.argv[3:]]; z=M/2500; g=round(70*z); gap=round(36*z); W_=2*g+len(NO)*PX+(len(NO)-1)*gap; top=round((330 if len(NO)>2 else 520)*z); out=Image.new('RGB',(W_,top+round(140*z)+M+round(80*z)),BG); d=ImageDraw.Draw(out); FT=lambda k,b=False: F(round(k*z),b)
	d.text((g,26*z),sys.argv[2],font=FT(64,True),fill=INK); d.text((g,112*z),'Border 15,000 x 40,000 blocks, north at the top, one point per 10 blocks of ground. Dashed rivers run underground. Ranges are red, climate lines are the four colored lines from west to east. Worked out outside the game.',font=FT(33),fill=INK2); X=g; yy=182*z
	for t,c,k in [('Mountain range',CHN,1),('River',BR[1],1),('Lake',BR[2],0),('Pond at the end of a river',BR[3],0)]+[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),0) for t,q in LEG]+[(f'{NMB[k]} | {NMB[k+1]}',c,1) for k,c in enumerate(BAND)]:
		tw=d.textlength(t,font=FT(33))
		if X+60*z+tw>W_-g: X=g; yy+=58*z
		if k: d.line((X,yy+20*z,X+44*z,yy+20*z),fill=(18,18,34),width=round(15*z)); d.line((X+2*z,yy+20*z,X+42*z,yy+20*z),fill=c,width=round(9*z))
		else: d.rounded_rectangle((X,yy+3*z,X+44*z,yy+37*z),6*z,fill=c,outline=(110,110,110))
		d.text((X+56*z,yy),t,font=FT(33),fill=INK); X+=94*z+tw
	with Pool(2,maxtasksperchild=1) as Q_:
		for i,(no,im,s,a,c) in enumerate(Q_.imap(panel,NO)):
			x=g+i*(PX+gap); y=top+round(140*z); out.paste(im,(x,y)); d.text((x,top),f'Seed {no}',font=FT(50,True),fill=INK); d.text((x+285*z,top+16*z),str(s),font=FT(32),fill=INK2)
			d.text((x,top+64*z),f"{a['land']:.0f} % land, {a['rivers']:.0f} km of rivers, {a['lakes']} lakes, {a['ponds']} river ponds",font=FT(30),fill=INK2); d.text((x,top+100*z),'Land: '+', '.join(f'{n_.lower()} {v} %' for n_,v in zip(NMB,c)),font=FT(30),fill=INK2)
			qx=lambda v: x+PX/2+v*V; qy=lambda v: y+M/2+v*V
			for wd,co,e in ((round(11*z),(255,255,255),3*z),(round(5*z),(20,20,20),0)): d.rectangle((qx(-7500)-e,qy(-20000)-e,qx(7500)+e,qy(20000)+e),outline=co,width=max(1,wd))
			for wd,co in ((9,(255,255,255)),(4,(214,48,49))): wd=max(1,round(wd*z)); k=18*z; d.line((qx(0)-k,qy(0),qx(0)+k,qy(0)),fill=co,width=wd); d.line((qx(0),qy(0)-k,qx(0),qy(0)+k),fill=co,width=wd)
			for v in (-7500,0,7500): t=f'{v:,}'; f=FT(26); d.text((qx(v)-d.textlength(t,font=f)/2,y+M+10*z),t,font=f,fill=INK2)
			if i==0:
				for v in range(-20000,20001,10000): f=FT(26); t=f'{v:,}'; tl=Image.new('RGB',(int(d.textlength(t,font=f))+2,round(34*z)),BG); ImageDraw.Draw(tl).text((0,0),t,font=f,fill=INK2); tl=tl.rotate(90,expand=True); out.paste(tl,(round(x-42*z),round(qy(v)-tl.height/2)))
			print(no,a,c.tolist(),flush=True)
	out.point(lambda v: v&252 if v<252 else v).save(sys.argv[1],optimize=True); print(out.size,'%.1f MB'%(os.path.getsize(sys.argv[1])/1e6))
