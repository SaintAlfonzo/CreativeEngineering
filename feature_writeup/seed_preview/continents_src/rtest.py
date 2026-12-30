# SPDX-License-Identifier: GPL-3.0-only
from pangeastat import *; from route import plan,KN                            # river density by biome group for several rule settings, mean of 3 random numbers
C0_=dict(B.RIV)
V={'old rules':(False,{},{}),'now':(True,{},{}),'A':(True,dict(cost=(2.5,1.5,1,.6),many=(.35,.7,1.5,3),end=(32,22,16,9)),{}),'B':(True,dict(cost=(2.5,1.5,.8,.45),many=(.35,.7,1.5,3),end=(32,22,16,9)),dict(far=2200,broken=.3)),'C':(True,dict(cost=(2.5,1.4,.7,.35),many=(.35,.75,1.8,4),end=(32,22,16,9)),dict(far=2000,broken=.25,give_up=.15,crowd=650))}
def go(q):
	v,salt,j=q; wet,rv,kn=V[v]; B.RIV.update(C0_); B.RIV.update(rv); s,k,i0,j0,y,b=j; r=plan(s*31+k+salt*1009,kn=dict(KN,**kn),maps=(y,b),wet=wet); o=np.array((i0,j0)); return v,salt,(s,i0,j0,r['lake'],[c+o*STEP for c in r['curves']],[kd for _,kd in r['rivers']],[(p[0]+i0,p[1]+j0,*p[2:]) for p in r['ponds']])
if __name__=='__main__':
	s=seed_of(22); w,_=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); y,b,sea,x=sea_of(w); N=K.table()[3]; J=[j for j in lands(y,b,sea,s) if j[1]]; print([len(j[4]) for j in J]); R={}
	with Pool(7) as Q_:
		for v,z,r in Q_.imap_unordered(go,[(v,z,j) for j in J for v in V for z in range(3)],chunksize=1): R.setdefault((v,z),[]).append(r)
	for v in V: q=[km_by(water_of(R[v,z],y),b,N,~sea) for z in range(3)]; l=q[0][0]; o=np.mean([a[1] for a in q],0); print('%-10s'%v,'per km2 arid/dry/neither/wet',(o/l).round(2),'total %.0f, single'%o.sum(),[round(a[1].sum()) for a in q])
