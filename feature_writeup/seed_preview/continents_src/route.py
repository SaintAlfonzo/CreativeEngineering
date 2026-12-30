# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
from links import label
import heapq
# All lengths in blocks. The knobs of the new water:
KN=dict(lake_cell=1500,lake_p=.62,lake_r=(70,260),region=6000,few=.25,many=1.9,pond_cell=600,pond_p=.32,mouth=2600,far=2500,min_land=2.5,fail=3.4,mountain=1.5,lake_cost=.15,river_cost=.35,shore=300)
WET=[(('ocean','beach','shore'),0),(('desert','badlands','canyon','sands','mesa','volcan','caldera','yellowstone','ashen','steppe','oasis'),.06),(('savanna','shrub','arid','spires'),.3),(('peaks','cliffs','mountain','slopes','crags','scarlet'),.35),(('swamp','marsh','bog','mangrove'),1.6),(('taiga','siberian','cold','snowy','frozen','ice','glacier','winter'),1.25)]
def base_maps(s):                             # ground with mountains, coasts and hills but no rivers; 640 x 640 at 50 blocks
    f=f'{D}rt_{s}.npz'
    if os.path.exists(f): z=np.load(f); return z['y'],z['b']
    n=640; a=shape(s); g=f'{D}rr{s}'; run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 0 0 {WB} {n} raw"]); a=np.fromfile(g,'<f4').reshape(n,n)+a; os.remove(g)
    t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(a>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32)
    where=f'0 0 {WB} {n}'; e0=K.Ev(s,where,f'rt{s}').fetch(['minecraft:ridge']); r=e0('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22)          # today's river valleys taken out
    ev=K.Ev(s,where,f'ru{s}',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge']); T,y=K.params(ev); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),n)
    y=np.broadcast_to(y,n*n).reshape(n,n).astype(np.float32); np.savez(f,y=y,b=b.reshape(n,n).astype(np.uint8)); return y,b.reshape(n,n).astype(np.uint8)
def smooth_noise(rng,n,cells):                # soft random hills, -1 to 1
    a=Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC); a=np.asarray(a); return a/abs(a).max()
def reach(m,r): return morph(m.astype(np.float32),r,np.maximum)>.5
def plan(s,kn=KN):
    y,b=base_maps(s); n=len(y); rng=np.random.default_rng(abs(s)%2**63); N=np.array(K.table()[3]); oc=np.char.find(N[b],'ocean')>=0; low=oc|(y<60); L=label(low); A=np.bincount(L.ravel()); sea=low&(A[L]>=400); old=low&~sea; land=~sea
    w=np.ones(len(N)); 
    for i,q in enumerate(N):
        for ks,v in WET:
            if any(k in q for k in ks): w[i]=v; break
    W=w[b]; ys=y
    for _ in range(3): ys=blur(ys)
    dsea=np.full((n,n),2000.); 
    for r in (1500,1000,700,500,300,200,100): dsea[reach(sea,r)]=r
    reg=np.exp(np.interp(smooth_noise(rng,n,WB//kn['region']),(-.6,.6),(np.log(kn['few']),np.log(kn['many']))))
    water=old.copy(); lakes=[]; big=rng.integers(0,2**31); gx,gy=np.meshgrid(np.arange(n),np.arange(n)); warp=[smooth_noise(rng,n,110),smooth_noise(rng,n,110)]
    def spots(cell,p):                         # one try per cell, at the lowest of a few random places
        k=int(WB//cell)
        for i in range(k):
            for j in range(k):
                q=[(int((i+u)*cell/STEP),int((j+v)*cell/STEP)) for u,v in rng.random((6,2))]; hit=rng.random(); q=[v for v in q if v[0]<n and v[1]<n and land[v]]
                if q: v=min(q,key=lambda v: ys[v]); 
                if q and hit<p*W[v]*reg[v]: yield v
    for (i,j) in spots(kn['lake_cell'],kn['lake_p']):
        a,z=kn['lake_r']; r=a*(z/a)**(rng.random()**1.4); 
        if dsea[i,j]<=300 or ys[i,j]>150: continue
        th=rng.random()*np.pi; dx,dy=gx-j+warp[0]*5,gy-i+warp[1]*5; u=(dx*np.cos(th)+dy*np.sin(th))*STEP; v=(-dx*np.sin(th)+dy*np.cos(th))*STEP; m=((u/(r*1.35))**2+(v/(r*.8))**2<1)&land&(ys<ys[i,j]+25); water|=m; lakes.append((i,j,r))
    lake=water.copy(); wind=1+1.1*smooth_noise(rng,n,WB//350)+.8*smooth_noise(rng,n,WB//1100)
    bend=[(smooth_noise(rng,n,WB//900)*190+smooth_noise(rng,n,WB//330)*80).astype(np.float32) for _ in (0,1)]      # the same shift for all rivers at one place, so joins stay joined
    cost=(1+np.maximum((ys-68)/24,0)**kn['mountain'])*np.clip(wind,.3,2.4)+np.where(dsea<=kn['shore'],1.6,0); cost=np.where(lake,kn['lake_cost'],cost); riv=np.zeros((n,n),int); rivers=[]; ponds=[]
    G=label(land); area=np.bincount(G.ravel())*(STEP/1000)**2; coast=land&reach(sea,STEP); NB=[(a,c,(a*a+c*c)**.5) for a in (-2,-1,0,1,2) for c in (-2,-1,0,1,2) if (a or c) and max(abs(a),abs(c))*(a*a+c*c!=5)<2 or a*a+c*c==5]; ends=[]
    order=[k for k in np.argsort(-area) if k and area[k]>=kn['min_land']]
    for k in order:
        pts=np.argwhere(coast&(G==k)); pts=pts[(pts.min(1)>3)&(pts.max(1)<n-4)]; rng.shuffle(pts)
        for m0 in pts:
            if any((m0[0]-e[0])**2+(m0[1]-e[1])**2<(kn['mouth']/STEP)**2 for e in ends): continue
            if rng.random()>.8: ends.append(tuple(m0)); continue
            m0=tuple(int(v) for v in m0); dist={m0:0.}; prev={}; H=[(0.,m0)]; best=None; seen=set(); far=kn['far']/STEP; lim=1e9
            while H:
                c,p=heapq.heappop(H)
                if p in seen: continue
                seen.add(p); 
                if best and c>best[0]*2.2: break
                d=((p[0]-m0[0])**2+(p[1]-m0[1])**2)**.5
                if coast[p] and d>=far and p[0]>3 and p[1]>3 and p[0]<n-4 and p[1]<n-4 and all((p[0]-e[0])**2+(p[1]-e[1])**2>400 for e in ends if riv[p]==0):
                    q=c/d
                    if best is None or q<best[1]: best=(c,q,p)
                for a,z,l in NB:
                    v=(p[0]+a,p[1]+z)
                    if not(0<=v[0]<n and 0<=v[1]<n) or sea[v]: continue
                    w2=min(cost[v],kn['river_cost']) if riv[v] else cost[v]; e=c+w2*l
                    if e<dist.get(v,1e9): dist[v]=e; prev[v]=p; heapq.heappush(H,(e,v))
            def back(p):
                r=[p]
                while r[-1]!=m0: r.append(prev[r[-1]])
                return r[::-1]
            kind='sea'
            if best and best[1]<=kn['fail']:
                path=back(best[2])
            else:                              # no sea in reach: the nearest lake or river that is not next to the mouth
                t=[(c,p) for p,c in dist.items() if p in seen and (lake[p] or riv[p]) and (p[0]-m0[0])**2+(p[1]-m0[1])**2>=(600/STEP)**2]; t=min(t) if t else None
                if t and t[0]<=1800/STEP*kn['fail']: path=back(t[1]); kind='lake'
                else:                          # nothing at all: go inland as far as it is cheap, pond at the best place of the last half
                    t=[(dsea[p]/STEP-c*.35+rng.random(),p) for p,c in dist.items() if p in seen and c<=2200/STEP]; path=back(max(t)[1]) if t else [m0]; kind='pond'
            cut=[]                             # stop where it meets an older river
            for q,p in enumerate(path):
                cut.append(p)
                if q>3 and riv[p]: kind='river'; break
            path=cut
            if len(path)*STEP<450: ends.append(m0); continue
            if kind=='pond': h=len(path)//2; e=min(range(h,len(path)),key=lambda q: ys[path[q]]+.6*(len(path)-q)+8*(abs(np.gradient(ys)[0][path[q]])+abs(np.gradient(ys)[1][path[q]]))); path=path[:e+1]; ponds.append((path[-1][0],path[-1][1],rng.uniform(45,90),1))
            for p in path: riv[p]=len(rivers)+1
            q=lambda p: min(((abs(a)+abs(c),(p[0]+a,p[1]+c)) for a in range(-4,5) for c in range(-4,5) if 0<=p[0]+a<n and 0<=p[1]+c<n and sea[p[0]+a,p[1]+c]),default=(0,p))[1]      # ends reach into the sea
            rivers.append(([q(m0)]+path+([q(path[-1])] if kind=='sea' else []),kind)); ends.append(m0); 
            if kind=='sea': ends.append(path[-1])
    near=reach((riv>0)|lake|sea,200)
    for (i,j) in spots(kn['pond_cell'],kn['pond_p']):
        if not near[i,j]: ponds.append((i,j,rng.uniform(12,38),0))
    return dict(y=y,b=b,sea=sea,lake=lake,rivers=rivers,ponds=ponds,lakes=lakes,land=land,area=area,bend=bend)
def curve(path,bend,k=2):                 # path of cells -> smooth line in blocks from the corner
    p=(np.array(path,float)+.5)*STEP; i=np.array(path); p=p+np.stack([bend[0][i[:,0],i[:,1]],bend[1][i[:,0],i[:,1]]],1)
    for _ in range(k):
        if len(p)>4: q=p.copy(); q[1:-1]=(p[:-2]+2*p[1:-1]+p[2:])/4; p=q
    for _ in range(3): a=p[:-1]*.75+p[1:]*.25; b=p[:-1]*.25+p[1:]*.75; p=np.concatenate([p[:1],np.stack([a,b],1).reshape(-1,2),p[-1:]])
    return p
if __name__=='__main__':
    t=time.time(); SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; pickd=[SD[i] for i in (8,5,0,12)]
    with Pool(4) as P: R=P.map(plan,pickd,chunksize=1)
    import pickle; pickle.dump((pickd,R),open(D+'route.pkl','wb'))
    from collections import Counter
    for r in R:                            # high ground on the way: a deep gorge or a tunnel
        h=np.concatenate([[r['y'][p] for p in q if not r['lake'][p]] for q,_ in r['rivers']]); print('river line under ground over 80 / 100 / 140: %.2f %.2f %.2f'%tuple((h>v).mean() for v in (80,100,140)))
    for s,r in zip(pickd,R):
        kd=Counter(k for _,k in r['rivers']); ln=[len(p)*STEP*1.15 for p,_ in r['rivers']]; la=r['land'].sum()*(STEP/1000)**2; print(SD.index(s)+1,dict(kd),'lakes',len(r['lakes']),'ponds',len(r['ponds']),'length km %.0f, longest %.1f, per km2 land %.2f'%(sum(ln)/1e3,max(ln)/1e3,sum(ln)/1e3/la))
    print('%.0f s'%(time.time()-t))
