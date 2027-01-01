# SPDX-License-Identifier: GPL-3.0-only
# trial: ships by distance from shore, river boats, boats off villages, graveyard islands, on the sea depth of depth.py
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D, ocean_count as O, structure_map as SM
from multiprocessing import Pool
from scipy.spatial import cKDTree
P=lambda d:.05+.45*np.minimum(d/2000,1); V=lambda d:.04+.50*(1-np.minimum(d/1200,1))      # chance of a pillager / villager ship on a slot, by blocks from shore
def job(q):
	no,K=q; f=D.fields(no); z=np.load(D.path(no)); rng=np.random.default_rng(no); out=[]; f['rim']=D.new(f)[0]
	ndi=D.ndi
	s=f['sea']; shore=ndi.distance_transform_edt(s)*80; at=lambda a,x,zz:a[min(max((zz+20000)//80,0),499),min(max((x+8000)//80,0),199)]
	for cx,cz in SM.slots(f['seed'],K['sets']['boats']['p']):
		x,zz=cx*16+8,cz*16+8
		if abs(x)>=7872 or abs(zz)>=19872 or not at(s,x,zz): continue
		d=at(shore,x,zz); u=rng.random()
		if u<P(d): out.append(('pillager',x,zz,d))
		elif u<P(d)+V(d): out.append(('villager',x,zz,d))
	w=O.load(no); S=[r for r in SM.place(w,K,False,only=('settlements',)) if at(shore,r[3],r[4])==0]; sea=np.argwhere(s&(shore>=160)&(shore<=320)); T=cKDTree(sea*80-(20000-40,8000-40)); c=0
	for r in S:
		dd,i=T.query((r[4],r[3]))
		if dd<500: c+=1; (rng.random()<.2) and out.append(('off village',int(sea[i][1]*80-7960),int(sea[i][0]*80-19960),0))
	g=np.load(f'tools/.world_map/regions_{no}.npz'); wild=g['wild']; rv=z['rivers']; i=((rv[:,0]+20000)//20).astype(int).clip(0,1999); j=((rv[:,1]+8000)//20).astype(int).clip(0,799); ok=wild[i,j]&(z['height'][i,j]<=68)&~z['sea'][i,j]; R=rv[ok]; n=0
	for k in rng.permutation(len(R)):
		if n>=14: break
		if all((R[k][1]-a[1])**2+(R[k][0]-a[2])**2>1500**2 for a in out if a[0]=='river'): out.append(('river',int(R[k][1]),int(R[k][0]),0)); n+=1
	L,A=f['L'],f['A']; C=[]
	for k in range(1,len(A)):
		if .02<=A[k]<=.8: p=np.argwhere(L==k).mean(0); e=f['d1'][tuple(p.astype(int))] if True else 0; C.append((float(D.ndi.distance_transform_edt(~np.isin(L,f['big']))[tuple(p.astype(int))]*80),p,A[k]))
	cand=[c_ for c_ in C if c_[0]>=500]; cand.sort(key=lambda c_:rng.random()); G=[]
	for d,p,a in cand:
		if len(G)<3 and all(np.hypot(*(p-q[0]))*80>4000 for q in G): G.append((p,a))
	for p,a in G:
		r0=(a*1e6/np.pi)**.5
		for _ in range(int(rng.integers(18,30))):
			for t in range(20):
				an,rr=rng.uniform(0,6.28),r0+rng.uniform(0,1)**1.5*350; x,zz=int(p[1]*80-7960+np.cos(an)*rr),int(p[0]*80-19960+np.sin(an)*rr)
				if at(s,x,zz): out.append(('graveyard',x,zz,0)); break
	return f,out,dict(no=no,coastal_villages=c,islands_fit=len(cand),graveyards=len(G),**{k:sum(o[0]==k for o in out) for k in ('pillager','villager','off village','river','graveyard')},pill=np.median([o[3] for o in out if o[0]=='pillager']).round(),vill=np.median([o[3] for o in out if o[0]=='villager']).round(),deep=round(float((f['rim'][s]>=1).mean()),2))
if __name__=='__main__':
	K=SM.pack(); K={k:K[k] for k in ('sets','pools','chance','harsh','harsh_groups','hostile')}; K['sets']={n:K['sets'][n] for n in ('boats','settlements')}
	with Pool(3) as Q: R=Q.map(job,[(n,K) for n in (34,35,36)])
	from PIL import Image,ImageDraw,ImageFont; fo=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n); INK=(24,24,28); col={'pillager':(214,40,40),'villager':(70,190,90),'off village':(250,140,30),'river':(250,140,30),'graveyard':(20,20,20)}
	def sheet(name,title,panels,foot,q=3):
		W,H=200*q,500*q; g=24; im=Image.new('RGB',(g+len(panels)*(W+g),118+H+60),(252,252,250)); dr=ImageDraw.Draw(im); dr.text((g,12),title,font=fo(34,True),fill=INK)
		for n,(h,f,x,pts) in enumerate(panels):
			x0=g+n*(W+g); t=np.clip((x-.2)/1.6,0,1)[...,None]; a=np.array([170,208,234])*(1-t)+np.array([70,110,164])*t; a=np.where((x>=1)[...,None],np.array([44,78,132]),a); a=np.where(f['sea'][...,None],a,(226,222,210)).astype(np.uint8); im.paste(Image.fromarray(a).resize((W,H),Image.NEAREST),(x0,110)); dr.rectangle((x0-1,109,x0+W,110+H),outline=INK); dr.text((x0,66),h,font=fo(24,True),fill=INK)
			for k,x_,z_,_ in pts: X,Z=x0+(x_+8000)/80*q,110+(z_+20000)/80*q; r=2 if k=='graveyard' else 5; dr.ellipse((X-r,Z-r,X+r,Z+r),fill=col[k],outline=None if r==2 else INK)
		dr.text((g,H+124),foot,font=fo(21),fill=(70,70,76)); im.save(name); print(name,im.size)
	o='feature_writeup/seed_preview/'
	sheet(o+'ship_trial.png','Ships by distance from shore, trial',[(f"Seed {f['no']}",f,f['rim'],pts) for f,pts,_ in R],'Red: pillager ships. Green: villager ships and rafts. Orange: pillager boats in rivers and off coastal villages. Black dots: wrecks and debris around a graveyard island.')
	for *_,s in R: print(s)
