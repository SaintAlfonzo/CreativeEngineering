# SPDX-License-Identifier: GPL-3.0-only
import sys; FILES=sys.argv[1:]; sys.argv=['x']
from route import *; import pickle
from collections import Counter
for f in FILES:
    S,R,*_=pickle.load(open(D+f,'rb')); o=[]; w=[0,0,0]; k0=Counter(); km=la=0; fk=[]
    for r in R:
        C=r['curves']; la+=r['land'].sum()*.0025; J=[c[0] if k.startswith('arm') else c[-1] for (_,k),c in zip(r['rivers'],C) if k.startswith('arm') or k=='river']; J=np.array(J); q=np.hypot(J[:,None,0]-J[None,:,0],J[:,None,1]-J[None,:,1]); np.fill_diagonal(q,1e9); fk+=list(q.min(1))
        for g,((p,k),c) in enumerate(zip(r['rivers'],C)):
            km+=len(c)*.012; k0[k]+=1; e=c[75:] if k.startswith('arm') else c; e=e[:-75] if k=='river' else e
            if not len(e): continue
            O=np.concatenate([x[::3] for h,x in enumerate(C) if h!=g]); d=np.array([np.hypot(*(O-v).T).min() for v in e[::6]]); i=np.clip((e[::6]/STEP).astype(int),0,639); d=np.where(np.hypot(*(J[None]-e[::6,None]).transpose(2,0,1)).min(1)<900,9999,d) if True else d; w[0]+=(d<500).sum(); w[1]+=(d<700).sum(); w[2]+=len(d)
            if k.startswith('arm') and k!='arm lake': o.append(np.hypot(*(O-c[-1]).T).min())
    print(f,'km/km2 %.2f; within 500 / 700 of another river, 900 blocks away from any join: %.1f / %.1f %%; pond and dry branch ends to other rivers 10%% / median %.0f / %.0f; joins apart 10%% / median %.0f / %.0f;'%(km/la,w[0]/w[2]*100,w[1]/w[2]*100,*np.percentile(o,(10,50)),*np.percentile(fk,(10,50))),dict(k0))
