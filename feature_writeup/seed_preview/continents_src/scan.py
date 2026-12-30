# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ['WB']='72000'        # looks for seeds with a compact continent around 0, 0 that ends inside the border of 10,000
from bigger import *
RB=200; LIM=float(os.environ.get('LIM','55'))  # border in cells of 50 blocks; seconds to spend
def score(s):
	land=shape_big(s,.68)[1]; L=label(land); A=np.bincount(L.ravel())*.0025; A[0]=0; m=len(L)//2; c=slice(m-RB,m+RB); ins=np.bincount(L[c,c].ravel(),minlength=len(A))*.0025; ins[0]=0
	near=L[m-30:m+30,m-30:m+30]; k=int(np.bincount(near[near>0].ravel(),minlength=2).argmax()) if (near>0).any() else 0
	if not k or A[k]<20: return s,None
	I=np.argwhere(L==k)-m; cen=np.hypot(*I.mean(0))*STEP; ext=np.abs(I).max()*STEP; big=[q for q in np.argsort(-ins) if A[q]>=20 and ins[q]>=2]; W=L==k; core=morph(W.astype(np.float32),600,np.minimum)>.5; wide=(morph(core.astype(np.float32),600,np.maximum)>.5)&W      # share of the continent wider than 1,200 blocks
	box=np.ptp(I,0)+1; return s,dict(area=A[k],inside=ins[k]/A[k],center=cen,extent=ext,wide=wide.sum()/W.sum(),fill=W.sum()/np.prod(box),land=(L[c,c]>0).mean(),bodies=len(big),others=[(round(ins[q]),round(A[q])) for q in big if q!=k][:6],zero=bool(L[m,m]==k))
if __name__=='__main__':
	t=time.time(); f=D+'scan.pkl'; import pickle; R=pickle.load(open(f,'rb')) if os.path.exists(f) else {}; gen=iter(lambda: secrets.randbits(64)-2**63,None); n=0
	with Pool(6) as Q_:
		while time.time()-t<LIM:
			for s,r in Q_.imap_unordered(score,[next(gen) for _ in range(12)]): R[s]=r; n+=1
	pickle.dump(R,open(f,'wb')); G=[(s,r) for s,r in R.items() if r and r['inside']>=.97 and 50<=r['area']<=190 and r['bodies']>=3]
	G.sort(key=lambda q: -(q[1]['wide']+q[1]['fill']-q[1]['center']/9000+min(q[1]['area'],120)/300)); print(f'{n} new, {len(R)} looked at, {len(G)} fit, %.0f s'%(time.time()-t))
	for s,r in G[:14]: print(s,{k:(round(float(v),2) if isinstance(v,(float,np.floating)) else v) for k,v in r.items()})
