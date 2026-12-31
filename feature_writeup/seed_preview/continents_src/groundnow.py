# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle,random; from ground_of import block      # blocks on top in hot land: python3 groundnow.py 34 35 36 (OLD=1: from before)
random.seed(3); N=K.table()[3]
for no in map(int,sys.argv[1:]):
	s=seed_of(no); w,_=pickle.load(open(f"{D}{'r4_' if os.environ.get('OLD') else 'pangea_'}{s}.pkl",'rb')); y=w['y']; m=(BD>0)&~low_sea(y)&(w['tq']>=.55); p=np.argwhere(m); p=p[np.random.default_rng(no).integers(len(p),size=6000)]; F=Y.family(N); c={}; r2=0
	for i,j in p: b=w['b'][i,j]; k=block(N[b],float(y[i,j])).split(':')[-1]; k='terracotta' if 'terracotta' in k else k; c[k]=c.get(k,0)+1; r2+=F[b]==2
	print(no,{k:round(v/60,1) for k,v in sorted(c.items(),key=lambda q:-q[1])[:7]},'red sand family %.0f %%'%(r2/60))
