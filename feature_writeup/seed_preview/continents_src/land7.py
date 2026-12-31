# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ.update(WB='72000',BOUNDS='1',RF='22000')      # land shapes of several seeds and how much of the line where land is cut off touches land: python3 land7.py out.png 34 35 36
from finepic import *; import bounds as B, pickle
def go(q):
	no,=q; s=seed_of(no); SET['D'].update(z=B.SIZE,p=B.PART,gap=B.GAP,w=B.NECK,g=400); _,ld,_=shape_big(s,B.LAND); lim=B.limit(s,len(ld)); x=B.grid(len(ld),50); bd=B.edge(x,x); isl=B.ISL if hasattr(B,'ISL') else ld&False; main=ld&~isl
	rim=lim&~(np.roll(lim,1,0)&np.roll(lim,-1,0)&np.roll(lim,1,1)&np.roll(lim,-1,1)); L=label(isl); A=np.bincount(L.ravel())[1:]*.0025; A=A[A>0]; I=label(main); C=np.bincount(I.ravel())[1:]*.0025; C=C[C>0]
	return no,ld,isl,bd,(no,'land %% of the box %.1f'%(ld[bd>0].mean()*100),'land km2 %.0f'%(ld.sum()*.0025),'cutoff touched %.1f %%'%(main[rim].mean()*100),'islands',len(A),np.round(np.sort(A)[::-1],2).tolist(),'other small pieces',int(((C>=.03)&(C<1.2)).sum()),'large',np.round(np.sort(C[C>=9])[::-1]).tolist())
if __name__=='__main__':
	with Pool(3) as P: R=P.map(go,[(int(v),) for v in sys.argv[2:]])
	im=[]
	for no,ld,isl,bd,t in R: print(*t); a=np.zeros(ld.shape+(3,),np.uint8); a[:]=(58,98,160); a[bd<500]=(48,80,136); a[bd<0]=(30,40,80); a[ld]=(120,160,90); a[isl]=(230,60,160); im.append(a[310:1130,540:900])
	Image.fromarray(np.concatenate(im,1)).resize((1080*len(R)//3*2,1640),Image.NEAREST).save(sys.argv[1])
