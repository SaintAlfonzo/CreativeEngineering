# SPDX-License-Identifier: GPL-3.0-only
import numpy as np,subprocess,os
S=os.path.dirname(os.path.dirname(os.path.abspath(__file__))); D=S+'/cont/data/'; SEED=int(open(D+'seed').read())
def run(lines): subprocess.run(['nice','java','-Xmx1500m','-XX:ActiveProcessorCount=4','-cp',S+'/cont/h/out:'+open(S+'/cont/cp.txt').read().strip(),'Cont'],input='\n'.join(lines),text=True,check=True,stderr=subprocess.DEVNULL)
L=[-1.05,-.7,-.05,1]; V=[-1.2,-.95,-.19,1]
SHAPES={'today':('-10','1,1,2,2,1,1,0,0'),'calmer':('-10','1,1,1,1,1,1'),'calm':('-10','1,.7,.6,.6,.6,.6'),'round':('-10','1,.4,.4,.4,.4,.4')}
def fields(jobs):   # (name, seed, shape, size, cx, cz, width, px)
    run([f'{D}{n} {s} {SHAPES[sh][0]} {SHAPES[sh][1]} {k} 0 0 {cx} {cz} {w} {px}' for n,s,sh,k,cx,cz,w,px in jobs])
    return [np.fromfile(D+j[0],'<f4').reshape(j[7],j[7]) for j in jobs]
def quant(shape):   # value distribution of a shape, from 12 other seeds (independent of size)
    f=fields([(f'q{i}',1000+i,shape,1,0,0,200000,400) for i in range(12)]); return np.sort(np.concatenate([a.ravel() for a in f]))
def land(a,q,share,isles=.0053):     # land: the top 'share' minus today's rare ocean islands, which are the lowest values
    return (a>=np.quantile(q,1-(share-isles)))|(a<np.quantile(q,isles))
def pieces(m):                      # connected pieces: list of (pixels, box size in pixels, touches the edge)
    H,W=m.shape; par=[]; R=[]; prev=[]
    def find(i):
        while par[i]!=i: par[i]=par[par[i]]; i=par[i]
        return i
    for y in range(H):
        e=np.flatnonzero(np.diff(np.r_[0,m[y].astype(np.int8),0])).tolist(); cur=[]; j=0
        for a,b in zip(e[::2],e[1::2]):
            k=len(par); par.append(k); R.append((y,a,b)); cur.append((a,b,k))
            while j<len(prev) and prev[j][1]<=a: j+=1
            t=j
            while t<len(prev) and prev[t][0]<b: par[find(k)]=find(prev[t][2]); t+=1
        prev=cur
    if not R: return []
    R=np.array(R); r=np.array([find(i) for i in range(len(par))]); u,g=np.unique(r,return_inverse=True); n=len(u)
    A=np.bincount(g,R[:,2]-R[:,1]); y0=np.full(n,H);y1=np.zeros(n);x0=np.full(n,W);x1=np.zeros(n)
    np.minimum.at(y0,g,R[:,0]);np.maximum.at(y1,g,R[:,0]+1);np.minimum.at(x0,g,R[:,1]);np.maximum.at(x1,g,R[:,2])
    return A,np.maximum(y1-y0,x1-x0),(y0==0)|(x0==0)|(y1==H)|(x1==W)
def chord(m):                       # half of the area lies on lines across that are longer than this (pixels)
    l=[]
    for r in m: e=np.flatnonzero(np.diff(np.r_[0,r.astype(np.int8),0])); l.append(e[1::2]-e[::2])
    l=np.sort(np.concatenate(l)); c=np.cumsum(l); return l[np.searchsorted(c,c[-1]/2)]
