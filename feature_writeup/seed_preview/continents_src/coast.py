# SPDX-License-Identifier: GPL-3.0-only
from route import *; import pickle
for f in sys.argv[1:]:                         # share of river length within 450 blocks of the coast, 600 blocks at each mouth left out
    a=b=0; S,R,*_=pickle.load(open(D+f,'rb'))
    for r in R:
        d=edt(r['sea'])
        for (p,k),c in zip(r['rivers'],r['curves']): i=np.clip((c/STEP).astype(int),0,639); e=d[i[:,0],i[:,1]]; e=e if k.startswith('arm') else e[50:-50] if k=='sea' else e[50:]; a+=(e<450).sum(); b+=len(e)
    print(f,'%.1f %%'%(a/b*100))
