# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *; from links import label
DEEP=507.                                     # blocks from land where the deep sea starts; set so that 35 % of the sea is deep
FL=((0,.25,.6,1,1.6,2.4),(60,53,43,32,17,8))  # floor height by distance, in parts of DEEP
def edt(m,R=80):                               # blocks to the nearest True cell, up to R cells
    n=len(m); g=np.where(m,0,R*2).astype(np.float32)
    for a in range(1,n): g[a]=np.minimum(g[a],g[a-1]+1)
    for a in range(n-2,-1,-1): g[a]=np.minimum(g[a],g[a+1]+1)
    g=g*g; o=g.copy()
    for k in range(1,R+1): o[:,k:]=np.minimum(o[:,k:],g[:,:-k]+k*k); o[:,:-k]=np.minimum(o[:,:-k],g[:,k:]+k*k)
    return np.sqrt(o)*STEP
def soft(rng,n,cells): a=np.asarray(Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC)); return a/abs(a).max()
def depth(y,seed):                             # sea cells, and how far out they are: distance to land, small specks count less, with slow bends in the lines
    N_=len(y); low=y<62; L=label(low); A=np.bincount(L.ravel()); sea=low&(A[L]>=400); I=label(~sea); B=np.bincount(I.ravel()); big=~sea&(B[I]>=20); d=np.minimum(edt(big),2.5*edt(~sea)); rng=np.random.default_rng((abs(seed)*3+11)%2**63); return sea,d*(1+.3*soft(rng,N_,WB//2500)+.15*soft(rng,N_,WB//700))
def newsea(y,b,seed):                          # floor sinks evenly from the coast; deep sea biomes only in the innermost part
    sea,d=depth(y,seed); x=d/DEEP; N=K.table()[3]; f=np.interp(x,*FL); rng=np.random.default_rng((abs(seed)*3+12)%2**63); f=f+3*soft(rng,len(y),WB//400)*np.clip(x*2,0,1); w=np.clip(d/150,0,1); y2=np.where(sea,np.minimum(f*w+np.maximum(y,50)*(1-w),61),y); b2=b.copy()
    for t in ('frozen','cold','','lukewarm'):
        s=N.index('minecraft:'+(t+'_' if t else '')+'ocean'); q='minecraft:deep_'+(t+'_' if t else '')+'ocean'
        if q in N: q=N.index(q); o=sea&((b==s)|(b==q)); b2[o&(x>=1)]=q; b2[o&(x<1)]=s
    return y2.astype(np.float32),b2,sea,x
