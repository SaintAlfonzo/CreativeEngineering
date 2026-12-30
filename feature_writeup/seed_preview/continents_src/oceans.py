# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
from collections import Counter
SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; n=320
def today(s):
    ev=K.Ev(s,f'0 0 20000 {n}',f'td{s}').fetch(NAMES+['minecraft:continentalness']); T,y=K.params(ev); return K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),n).astype(np.uint8),np.broadcast_to(y,n*n).astype(np.float32)
if __name__=='__main__':
    N=np.array(K.table()[3])
    with Pool(5) as P: R=P.map(today,SD,chunksize=1)
    A=[np.load(f'{D}s16_{s}.npz') for s in SD]; sh=lambda b: np.bincount(b.ravel(),minlength=len(N))/b.size*100
    new=np.array([sh(a['b']) for a in A]); old=np.array([sh(r[0]) for r in R]); oc=np.array(['ocean' in q for q in N]); rare=[i for i,q in enumerate(N) if any(k in q for k in ('mushroom','mirage','warped_mesa','alpha_islands'))]
    print('all ocean new %.1f (%.1f-%.1f) today %.1f'%(new[:,oc].sum(1).mean(),new[:,oc].sum(1).min(),new[:,oc].sum(1).max(),old[:,oc].sum(1).mean())); T,U=new[:,oc].sum(1).mean(),old[:,oc].sum(1).mean()
    for i in sorted(np.flatnonzero(oc),key=lambda i:-new[:,i].mean()): print('%-36s new %.2f%% of map, %.1f%% of ocean, seeds %.1f-%.1f | today %.2f%%, %.1f%% of ocean'%(N[i],new[:,i].mean(),new[:,i].mean()/T*100,new[:,i].min(),new[:,i].max(),old[:,i].mean(),old[:,i].mean()/U*100))
    for i in rare: print('rare',N[i],'new %.3f today %.3f seeds with it %d'%(new[:,i].mean(),old[:,i].mean(),(new[:,i]>.01).sum()))
