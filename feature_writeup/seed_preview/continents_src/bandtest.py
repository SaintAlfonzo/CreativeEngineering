# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # climate lines on the ground already worked out: python3 bandtest.py 31 32 ...; land by band, and what the lines run along inside the border
def go(no):
	w,_=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); y,e=w['y'],w['e']; sea=low_sea(y); land=(BD>0)&~sea; on=np.zeros(sea.shape,bool)
	for v in B.ranges(e,y,sea):
		for p in B.usable(v): i=(p/STEP).astype(int); on[i[:,0],i[:,1]]=True
	P=B.climate(w['s'],y,e,sea,I0,I1,J0,J1)[2]; k=sum((~B.north_of(B.drawn(p,len(y)))).astype(int) for p in P); d=np.minimum(edt(~sea),4000.); dr=edt(on); q=np.concatenate(P); q=q[np.abs(q[:,1])<HX_]; i=((q+len(y)*25)/STEP).astype(int); s_=sea[i[:,0],i[:,1]]; r=(dr[i[:,0],i[:,1]]<=75); s_&=~r; z=d[i[:,0],i[:,1]][s_]
	im=Image.fromarray(np.where(sea[...,None],(120,160,205),np.stack([np.interp(y,(62,110,170),v) for v in ((190,150,110),(205,185,150),(150,130,100))],-1)).astype('uint8')[300:1140,540:900]).resize((1080,2520)); g=ImageDraw.Draw(im); pt=lambda v,o: [((b/STEP-540+o)*3,(a/STEP-300+o)*3) for a,b in v]
	for v in B.ranges(e,y,sea): g.line(pt(v,0),fill=(150,50,50),width=3)
	for v,co in zip(P,((40,70,235),(0,120,140),(250,215,40),(255,120,0))): g.line(pt(v,len(y)/2),fill=co,width=5)
	im.save(f'{D}bt_{no}.png')
	return no,'land by band %',np.round(np.bincount(k[land],minlength=5)/land.sum()*100).astype(int).tolist(),'lines: sea %.0f, range %.0f, open land %.0f %%; at sea, middle distance to the coast %.0f blocks, under 150 blocks %.0f %%'%(s_.mean()*100,r.mean()*100,(~s_&~r).mean()*100,np.median(z),(z<150).mean()*100),'ends west/east',[(round(p[0,0]),round(p[-1,0])) for p in P]
HX_=B.HX
if __name__=='__main__':
	with Pool(4) as Q_:
		for o in Q_.imap(go,map(int,sys.argv[1:])): print(*o,flush=True)
