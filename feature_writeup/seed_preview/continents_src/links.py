# SPDX-License-Identifier: GPL-3.0-only
import sys,os; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from lib import *
STEP=50                                   # blocks per point
def raw(seed,W,name='',amps='1,1,2,2,1,1,0,0',o=-10,size=1,noise='minecraft:continentalness',cx=0,cz=0):
    n=W//STEP; f=f'{D}r_{seed}_{W}_{name}'; run([f'{f} {seed} {o} {amps} {size} 0 0 {cx} {cz} {W} {n} raw {noise}']); return np.fromfile(f,'<f4').reshape(n,n)
def sh(a,dy,dx,fill):
    b=np.full_like(a,fill); H,W=a.shape; b[max(0,-dy):H-max(0,dy),max(0,-dx):W-max(0,dx)]=a[max(0,dy):H-max(0,-dy),max(0,dx):W-max(0,-dx)]; return b
def disc(r):                              # points of a disc of r blocks: rim and half-way ring are enough for a smooth field
    k=r/STEP; out={(0,0)}
    for q,n in ((k,16),(k*.5,8)): out|={(int(round(q*np.sin(t))),int(round(q*np.cos(t)))) for t in np.arange(n)*2*np.pi/n}
    return out
def opened(a,r):                          # land narrower than 2r goes, everything else keeps its coast
    lo=a.copy()
    for d in disc(r): np.minimum(lo,sh(a,*d,9),out=lo)
    hi=lo.copy()
    for d in disc(r): np.maximum(hi,sh(lo,*d,-9),out=hi)
    return np.minimum(hi,a)
Q=None
def level(p):                             # value above which a share p of the world lies (12 seeds)
    global Q
    if Q is None:
        run([f'{D}rq{i} {1000+i} -10 1,1,2,2,1,1,0,0 1 0 0 0 0 200000 400 raw' for i in range(12)]); Q=np.sort(np.concatenate([np.fromfile(f'{D}rq{i}','<f4') for i in range(12)]))
    return float(np.quantile(Q,1-p))
def isles(a): return a<np.quantile(Q,.0053)
def runs(r):                              # a full disc as rows: (dy, half width)
    k=r/STEP; return [(y,int((k*k-y*y)**.5)) for y in range(-int(k),int(k)+1)]
def rowm(a,h,f):                          # running min/max over 2h+1 points of a row, by doubling
    n=2*h+1; b=a; w=1
    while w*2<=n: b=f(b,sh(b,0,w,9 if f is np.minimum else -9)); w*=2
    b=f(b,sh(b,0,n-w,9 if f is np.minimum else -9)); return sh(b,0,-h,9 if f is np.minimum else -9)
def morph(a,r,f):
    e=9 if f is np.minimum else -9; c={}; out=None
    for y,h in runs(r):
        if h not in c: c[h]=rowm(a,h,f)
        t=sh(c[h],y,0,e); out=t if out is None else f(out,t)
    return out
def opened(a,r): return np.minimum(a,morph(morph(a,r,np.minimum),r,np.maximum))
def label(m):                             # pieces as a picture of numbers
    H,W=m.shape; par=[0]; L=np.zeros((H,W),np.int32); prev=[]
    def find(i):
        while par[i]!=i: par[i]=par[par[i]]; i=par[i]
        return i
    for y in range(H):
        e=np.flatnonzero(np.diff(np.r_[0,m[y].astype(np.int8),0])).tolist(); cur=[]; j=0
        for a,b in zip(e[::2],e[1::2]):
            k=len(par); par.append(k); L[y,a:b]=k; cur.append((a,b,k))
            while j<len(prev) and prev[j][1]<=a: j+=1
            t=j
            while t<len(prev) and prev[t][0]<b: par[find(k)]=find(prev[t][2]); t+=1
        prev=cur
    return np.array([find(i) for i in range(len(par))],np.int32)[L]
def split(m,o):                           # cut land: 1 island, 2 headland (touches one body), 3 link (touches the main land twice or more)
    cut=m&~o; R=label(cut); O=label(o); n=int(R.max())+1; pairs=[]
    for dy,dx in ((0,1),(1,0),(0,-1),(-1,0)):
        q=sh(O,dy,dx,0); k=(R>0)&(q>0); pairs.append(np.stack([R[k],q[k]],1))
    p=np.unique(np.concatenate(pairs),axis=0); deg=np.bincount(p[:,0],minlength=n); kind=np.where(deg==0,1,np.where(deg==1,2,3)); kind[0]=0; return np.where(cut,kind[R],0)
def links(m,o,see=1500,least=1.0):        # thin land that joins two bodies which are separate within 'see' blocks around it
    cut=m&~o; R=label(cut); out=np.zeros(m.shape,bool); g=int(see/STEP); ys,xs=np.nonzero(R)
    if not len(ys): return out
    v=R[ys,xs]; s=np.argsort(v,kind='stable'); v,ys,xs=v[s],ys[s],xs[s]; b=np.r_[0,np.flatnonzero(np.diff(v))+1,len(v)]
    for i,j in zip(b[:-1],b[1:]):
        if j-i<2: continue
        y0,y1,x0,x1=ys[i:j].min(),ys[i:j].max(),xs[i:j].min(),xs[i:j].max(); c=(slice(max(0,y0-g),y1+g+1),slice(max(0,x0-g),x1+g+1))
        r=R[c]==v[i]; near=(sh(r,0,1,False)|sh(r,1,0,False)|sh(r,0,-1,False)|sh(r,-1,0,False))&o[c]
        if not near.any(): continue
        L=label(o[c]); t=np.unique(L[near]); A=np.bincount(L.ravel())[t]*(STEP/1000)**2
        if (A>=least).sum()>=2: out[c]|=r
    return out
