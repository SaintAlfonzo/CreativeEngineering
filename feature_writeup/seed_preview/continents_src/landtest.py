# SPDX-License-Identifier: GPL-3.0-only
import os; os.environ.update(WB='46000',BOUNDS='1')      # land shape alone for several settings (size, share, growth, sea between), as a sheet
from bigger import *; V=[tuple(float(x) for x in v.split(',')) for v in sys.argv[2:]]; x_=bounds.grid(WB//STEP,STEP); BD=bounds.edge(x_,x_); NO=(23,24,25,28,30)
def go(q): (z,p0,p,gap,w_,g_),s=q; SET['D'].update(z=z,p=p0,gap=gap,w=w_,g=g_); a=shape_big(s,p)[1]&(BD>=500); os.system(f'rm -f {D}r_{os.getpid()}_*'); L=label(a); A=np.bincount(L.ravel())*.0025; A[0]=0; return q,a,(a&(BD>0)).sum()/(BD>0).sum()*100,np.sort(A[A>=20])[::-1].round()
if __name__=='__main__':
	SD=[int(open(D+'seeds_named.txt').read().split()[k-17]) for k in NO]; O={}; n=WB//STEP; m=n//2; w,h=190,440; im=Image.new('RGB',(len(V)*(len(SD)*(w+8)+24),h+30),(255,255,255)); d=ImageDraw.Draw(im); x=0
	with Pool(6) as Q_:
		for q,a,l,A in Q_.imap(go,[(v,s) for v in V for s in SD],chunksize=1):
			O.setdefault(q[0],[]).append((l,A)); k=V.index(q[0])*(len(SD)*(w+8)+24)+(len(O[q[0]])-1)*(w+8); p=Image.fromarray(np.where(a[m-440:m+440,m-190:m+190,None],(196,190,150),(58,106,176)).astype('uint8')).resize((w,h),Image.LANCZOS); ImageDraw.Draw(p).rectangle((20,20,170,420),outline=(0,0,0)); im.paste(p,(k,0)); d.text((k,h+6),'%.0f %% %s'%(l,A[:4].astype(int).tolist()),fill=(0,0,0))
	im.save(sys.argv[1])
	for v in V: print(v,'land %.0f'%np.mean([l for l,_ in O[v]]),[round(l) for l,_ in O[v]],'count %.1f'%np.mean([len(A) for _,A in O[v]]))
