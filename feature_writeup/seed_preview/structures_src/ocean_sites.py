# SPDX-License-Identifier: GPL-3.0-only
# the rest of the sea, one family after the other; so far the ocean monuments. Rules: plan_structure_placement.md section 5.7. Counts only, no pictures (STP-143)
import sys,os; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_depth as D
from scipy.spatial import cKDTree
ndi=D.ndi; F,HX,HZ=20,8000,20000
MONUMENT=dict(least=750,mean=1500,pull=(.03,1800,2),room=60,border=200)                     # blocks between two: at least, and on average to the nearest other; chance beside the shore against far out, from how far on it is full, and how steeply it rises; the whole building and so many blocks around lie in deep sea; blocks from the border (STP-146, STP-147)
def sea(no):
	f=D.fields(no); z=np.load(D.path(no)); s=z['sea']; H,W=s.shape; x=np.where(s,np.maximum(ndi.zoom(D.new(f)[0],4,order=1,grid_mode=True,mode='nearest'),.02),0); deep=s&(x>=1)
	zz,xx=np.mgrid[:H,:W]; rim=np.minimum(np.minimum(zz,H-1-zz),np.minimum(xx,W-1-xx))*F
	return dict(deep=deep,shore=ndi.distance_transform_edt(s)*F,inside=ndi.distance_transform_edt(np.pad(deep,1))[1:-1,1:-1]*F,rim=rim,W=W)
def scatter(rng,rate,n,least,W):                                                         # up to n places by weight, never closer than least
	c=np.flatnonzero(rate); c=rng.choice(c,min(len(c),12000),False); order=c[np.argsort(-rng.random(len(c))**(1/rate.ravel()[c]))]; p=np.stack([(order%W)*F+10-HX,(order//W)*F+10-HZ],1); out=[]; free=np.ones(len(p),bool); i=0
	while len(out)<n and free.any(): i=int(free.argmax()); out.append(p[i]); free&=((p-p[i])**2).sum(1)>=least**2
	return np.array(out)
near=lambda p:cKDTree(p).query(p,2)[0][:,1]
def monuments(no,S,count=None):
	M=MONUMENT; d=S['shore']; rate=(M['pull'][0]+(1-M['pull'][0])*np.minimum(d/M['pull'][1],1)**M['pull'][2])*(S['inside']>=29*2**.5+M['room'])*(S['rim']>=M['border']); get=lambda n,k:scatter(np.random.default_rng([no,21,k]),rate,n,M['least'],S['W'])
	if count is None:                                                                      # the number whose mean distance over eight draws comes closest: fewer are farther apart
		lo,hi=6,len(get(999,0)); every=[get(999,k) for k in range(8)]                        # the first n of a full draw are a draw of n
		count=min(range(lo,hi),key=lambda n:abs(np.mean([near(p[:n]).mean() for p in every])-M['mean']))
	return count,get(count,0),rate,get
if __name__=='__main__':
	for no in [int(a) for a in sys.argv[1:]] or [35]:
		S=sea(no); n,p,rate,get=monuments(no,S); a=near(p); i=((p[:,1]+HZ)//F).astype(int),((p[:,0]+HX)//F).astype(int); d=S['shore'][i]; deep=S['shore'][S['deep']]; full=len(get(999,0))
		print(f"seed {no}: {len(p)} monuments (at most {full} fit 750 apart), deep sea {S['deep'].sum()*4e-4:.0f} km2; nearest other: least {a.min():.0f}, mean {a.mean():.0f}, most {a.max():.0f}; from the shore: {np.percentile(d,(10,50,90)).round()} (deep sea itself {np.percentile(deep,(10,50,90)).round()})")
		b=[0,600,1000,1500,1e5]; km=np.histogram(deep,b)[0]*4e-4; some=[np.histogram(S['shore'][((q[:,1]+HZ)//F).astype(int),((q[:,0]+HX)//F).astype(int)],b)[0] for q in (get(n,k) for k in range(8))]; print('   per 10 km2 of deep sea up to 600, 1000, 1500 blocks from the shore and beyond, eight draws:',(np.mean(some,0)/km*10).round(1),'area',km.round())
