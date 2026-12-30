# SPDX-License-Identifier: GPL-3.0-only
from route import *; from sea import depth
def q(s): y,b=ground_maps(s,.68); sea,d=depth(y,s); c=slice(120,520); N=np.array(K.table()[3]); return d[c,c][sea[c,c]],(np.char.find(N[b],'deep')>=0)[c,c][sea[c,c]].mean()
if __name__=='__main__':
    SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; A=[int(v) for v in open(D+'seeds_new4.txt').read().split()]+[SD[i] for i in (8,5,0,12)]
    with Pool(4) as P: R=P.map(q,A)
    x=np.quantile(np.concatenate([r[0] for r in R]),.65); print('DEEP for 35 %%: %.0f; per seed %s; before %s'%(x,[round((r[0]>=x).mean()*100) for r in R],[round(r[1]*100) for r in R]))
    s=open(H+'/sea.py').read(); i=s.index('DEEP='); j=s.index(' ',i); open(H+'/sea.py','w').write(s[:i]+'DEEP=%.0f.'%x+s[j:])
