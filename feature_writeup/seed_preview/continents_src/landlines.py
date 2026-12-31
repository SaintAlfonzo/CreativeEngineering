# SPDX-License-Identifier: GPL-3.0-only
import os; os.environ.update(WB='46000',BOUNDS='1')      # land, water and climate lines of many seeds, without ground: python3 landlines.py sheet.png "dict(...)" 31 32 ...   (settings of SEP and CRACK, PART)
import sys; ARG=sys.argv[1:]; sys.argv=sys.argv[:1]
from bigger import *; B=bounds; n=WB//STEP; m=n//2; x_=B.grid(n,STEP); BD=B.edge(x_,x_); COL4=((60,95,245),(0,205,215),(250,215,40),(255,120,0)); NMB=('frozen','cold','temperate','warm','hot')
def breaks(a):                                 # sea between two lands, by the way it runs: km² of straits running north-south and east-west, up to 3,000 blocks wide, inside the border
	def gap(m):                                # length of the sea run a cell lies in, along axis 1; large where it is open at an end
		o=np.full(m.shape,9999)
		for i in np.flatnonzero(m.any(1)):
			e=np.flatnonzero(np.diff(np.r_[1,m[i].astype(int),1])); 
			for p,q in zip(e[::2],e[1::2]): o[i,p:q]=q-p
		return o
	h,v=gap(a),gap(a.T).T; i=BD>500; return ((h<=60)&(h<v)&~a&i).sum()*.0025,((v<=60)&(v<h)&~a&i).sum()*.0025
def go(q):
	no,c=q; s=int(open(D+'seeds_named.txt').read().split()[no-17]); c=eval(c); SET['D'].update(z=B.SIZE,p=c.pop('PART',B.PART),gap=B.GAP,w=B.NECK,g=400); B.CRACK.update(c.pop('CRACK',{})); B.COAST.update(c.pop('COAST',{})); B.SEP.update(c); import inspect,hashlib; key=hashlib.md5(repr((s,SET['D'],B.SEP,B.CRACK,B.LAND,B.PULL,B.KEEP,B.BAND,B.BACK,[inspect.getsource(v) for v in (B.pull,B.rift,B.seps,B.cracks,B.limit,shape_big)])).encode()).hexdigest()[:12]; fn=f'{D}ll_{key}.npy'; a=np.load(fn) if os.path.exists(fn) else shape_big(s,B.LAND)[1]&(BD>=500); np.save(fn,a); os.system(f'rm -f {D}r_{os.getpid()}_*')
	L=label(a); A=np.bincount(L.ravel())*.0025; A[0]=0; W=[np.ptp(np.flatnonzero((L==k).any(0)))*.05 for k in np.flatnonzero(A>=20)]; w=label(~a); sea=~a&(np.bincount(w.ravel())[w]>=400); P=B.climate_lines(s,sea,np.zeros_like(sea),m-190,m+190); k=B.shares(P,n)[1]; box=a&(BD>0); return no,s,a,P,box.sum()/(BD>0).sum()*100,np.sort(A[A>=20])[::-1].round().astype(int),np.mean(W),breaks(a),np.round(np.bincount(k[box],minlength=5)/box.sum()*100).astype(int)
if __name__=='__main__':
	from finepic import F as F_; NO=[int(v) for v in ARG[2:]]; w,h=390,960; g=30; im=Image.new('RGB',(60+len(NO)*(w+g)-g,130+h+150),(250,250,248)); d=ImageDraw.Draw(im); d.text((30,18),f'Land, water and climate lines, seeds {min(NO)} to {max(NO)}',font=F_(40,True),fill=(20,20,20)); X=30
	for t,c in zip(('Frozen | Cold','Cold | Temperate','Temperate | Warm','Warm | Hot'),COL4): d.line((X,92,X+44,92),fill=(20,20,30),width=11); d.line((X+1,92,X+43,92),fill=c,width=7); d.text((X+54,76),t,font=F_(24),fill=(40,40,40)); X+=90+d.textlength(t,font=F_(24))
	d.text((X,76),'Black frame: border of 15,000 x 40,000 blocks, north at the top. No mountains yet, so the lines follow only the sea and the breaks here.',font=F_(24),fill=(90,90,90))
	with Pool(6,maxtasksperchild=1) as Q_:
		for i,(no,s,a,P,l,A,W,br,c) in enumerate(Q_.imap(go,[(v,ARG[1]) for v in NO],chunksize=1)):
			x=30+i*(w+g); z=4; hw,hh=172,424; q=Image.fromarray(np.where(a[m-hh:m+hh,m-hw:m+hw,None],(200,192,150),(58,106,176)).astype('uint8')).resize((2*hw*z,2*hh*z),Image.BICUBIC); g_=ImageDraw.Draw(q); g_.rectangle(((hw-150)*z,(hh-400)*z,(hw+150)*z,(hh+400)*z),outline=(0,0,0),width=5)
			for p,co in zip(P,COL4):
				v=[((b/50+hw)*z,(e/50+hh)*z) for e,b in p if abs(b)<=7500]
				for wd,cc in ((17,(20,20,30)),(10,co)): g_.line(v,fill=cc,width=wd,joint='curve')
			im.paste(q.resize((w,h),Image.LANCZOS),(x,130)); d.text((x,h+140),f'{no}: {l:.0f} % land',font=F_(28,True),fill=(20,20,20)); d.text((x,h+178),'Landmasses: '+', '.join(map(str,A[:6]))+' km²',font=F_(19),fill=(70,70,70)); d.text((x,h+206),'Land by band, north to south:',font=F_(19),fill=(70,70,70)); d.text((x,h+232),' / '.join(map(str,c))+' %',font=F_(19),fill=(70,70,70)); print(no,'land %.0f, landmasses %s, mean width %.1f km, straits N-S / E-W %.0f / %.0f km2, by band %s'%(l,A.tolist(),W,*br,c.tolist()),flush=True)
	im.save(ARG[0],optimize=True); print(im.size)
