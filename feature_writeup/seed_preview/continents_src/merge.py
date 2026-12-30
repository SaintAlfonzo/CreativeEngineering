# SPDX-License-Identifier: GPL-3.0-only
from bigger import *
PS=(.6,.68,.76,.84)
def j(s):
    a0=land_now(s); f,m,rare,w=base(s,'D',WB); L0=bodies(m&(w==0),20)[0]; Lm=bodies(m,20)[0]; o=[]
    big0=(bodies(a0,20)[0]>0)[c0,c0].sum()
    for p in PS:
        _,a,g=shape_big(s,p); L=label(a); mer=0
        for k in np.unique(L[L0>0]):
            q=np.unique(L0[(L==k)&(L0>0)]); mer+=len(q)-1
        li=bodies(a0&(bodies(a0,20)[0]==0),.1)[0]; al=bodies(a,20)[0]>0; tot=li.max(); ab=len(np.unique(li[(li>0)&al]))
        o.append((p,'joined pairs %d'%mer,'islands joined to a landmass %d of %d'%(ab,tot),'x%.2f'%((bodies(a,20)[0]>0)[c0,c0].sum()/big0)))
    return s,o,[(k,(L0==k).sum()*.0025) for k in range(1,L0.max()+1)]
if __name__=='__main__':
    with Pool(4) as P:
        for r in P.imap(j,[int(v) for v in open(D+'seeds_new4.txt').read().split()]): print(r)
