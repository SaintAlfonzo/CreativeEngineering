# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
from links import label
from sea import edt,newsea
import ctypes as ct
_C=ct.CDLL(H+'/dij.so').route; _P=ct.c_void_p; _C.argtypes=[ct.c_int,_P,_P,ct.c_int,ct.c_double,_P,ct.c_double,_P,_P,ct.c_double,_P,_P,_P]
def ways(cost,block,s,maxc=1e17,goal=None,gd=0,skip=None,target=None,far=0):      # cheapest ways from cell s (dij.c)
    n=len(cost); u=lambda m: None if m is None else np.ascontiguousarray(m,np.uint8); a=[np.ascontiguousarray(cost,np.float32),u(block),u(goal),u(skip),u(target)]; p=[None if v is None else v.ctypes.data for v in a]; dist=np.empty((n,n)); prev=np.empty((n,n),np.int32); seen=np.empty((n,n),np.uint8)
    q=_C(n,p[0],p[1],s[0]*n+s[1],maxc,p[2],gd,p[3],p[4],far,dist.ctypes.data,prev.ctypes.data,seen.ctypes.data); return (None if q<0 else (q//n,q%n)),dist,prev,seen>0
def coastal(d,kd,k):                           # runs along the coast instead of inland; k: points in 600 blocks, left out at a mouth
    e=d[k:-k] if kd=='sea' else d[k:]; return d.max()<650 or len(e)<k//2 or (e<450).mean()>.12
# All lengths in blocks. The knobs of the new water:
KN=dict(lake_cell=1500,lake_p=.62,lake_r=(70,260),isle=(.3,12),isle_cell=900,isle_p=1.1,pond_high=((85,120,170),(1,3.5,6)),region=6000,few=.25,many=1.9,pond_cell=450,pond_p=.26,pond_gap=(650,1000),mouth=1450,far=3000,min_land=9,fail=9,give_up=.2,early=550,arm_every=100,arm_p=1,arm=(900,2000),fork=850,apart=500,arm_budget=200,clear=600,arm2_p=1,arm_lake=.25,arm_dry=.27,broken=.36,broken_dry=.6,mountain=1.9,mouth_p=1,crowd=800,lake_cost=.15,river_cost=.35,shore=300)
WET=[(('ocean','beach','shore'),0),(('desert','badlands','canyon','sands','mesa','volcan','caldera','yellowstone','ashen','steppe','oasis'),.06),(('savanna','shrub','arid','spires'),.3),(('peaks','cliffs','mountain','slopes','crags','scarlet'),.35),(('swamp','marsh','bog','mangrove'),1.6),(('taiga','siberian','cold','snowy','frozen','ice','glacier','winter'),1.25)]
def ground_maps(s,p2):                             # ground with mountains, coasts and hills but no rivers; 640 x 640 at 50 blocks
    f=f'{D}rt_{s}'+('' if WB==32000 else f'_w{WB}')+(f'_{p2}' if p2 else '')+'.npz'      # p2: larger landmasses (bigger.py)
    if os.path.exists(f): z=np.load(f); return z['y'],z['b']
    if p2: from bigger import shape_big
    n=WB//STEP; a=shape_big(s,p2)[0] if p2 else shape(s); g=f'{D}rr{s}'; run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 0 0 {WB} {n} raw"]); a=np.fromfile(g,'<f4').reshape(n,n)+a; os.remove(g)
    t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; rk=np.where(a>=t,1-(1-F)/p*.568,F/lo*.432); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32)
    where=f'0 0 {WB} {n}'; e0=K.Ev(s,where,f'rt{s}{p2}').fetch(['minecraft:ridge']); r=e0('tectonic:overworld/ridges'); r=np.where(r<0,-1,1)*np.maximum(abs(r),.22)          # today's river valleys taken out
    ev=K.Ev(s,where,f'ru{s}{p2}',given={'minecraft:overworld/continents':c.ravel(),'tectonic:overworld/ridges':r.astype(np.float32)}).fetch([k for k in NAMES if k!='minecraft:ridge']); T,y=K.params(ev); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),n)
    y=np.broadcast_to(y,n*n).reshape(n,n).astype(np.float32); np.savez(f,e=np.broadcast_to(ev('tectonic:overworld/erosion'),n*n).reshape(n,n).astype(np.float32),y=y,b=b.reshape(n,n).astype(np.uint8)); return y,b.reshape(n,n).astype(np.uint8)
def base_maps(s,p2): y,b=ground_maps(s,p2); return newsea(y,b,s)[:2]
def smooth_noise(rng,n,cells):                # soft random hills, -1 to 1
    a=Image.fromarray(rng.normal(size=(cells+3,cells+3)).astype(np.float32)).resize((n,n),Image.BICUBIC); a=np.asarray(a); return a/abs(a).max()
def reach(m,r): return morph(m.astype(np.float32),r,np.maximum)>.5
def plan(s,kn=KN,p2=.68,maps=None):          # maps: ground and biomes of one landmass (routewide.py)
    y,b=maps or base_maps(s,p2); n=len(y); WB=n*STEP; rng=np.random.default_rng(abs(s)%2**63); N=np.array(K.table()[3]); oc=np.char.find(N[b],'ocean')>=0; low=oc|(y<60); L=label(low); A=np.bincount(L.ravel()); sea=low&(A[L]>=400); old=low&~sea; land=~sea
    w=np.ones(len(N)); 
    for i,q in enumerate(N):
        for ks,v in WET:
            if any(k in q for k in ks): w[i]=v; break
    W=w[b]; ys=y
    for _ in range(3): ys=blur(ys)
    dsea=np.minimum(edt(sea),2000)
    reg=np.exp(np.interp(smooth_noise(rng,n,WB//kn['region']),(-.6,.6),(np.log(kn['few']),np.log(kn['many']))))
    water=old.copy(); lakes=[]; big=rng.integers(0,2**31); gx,gy=np.meshgrid(np.arange(n),np.arange(n)); warp=[smooth_noise(rng,n,110),smooth_noise(rng,n,110)]
    def spots(cell,p,rng=rng,W=W,low=1):       # one try per cell, at the lowest of a few random places (or, with chance 1-low, at any)
        k=int(WB//cell)
        for i in range(k):
            for j in range(k):
                q=[(int((i+u)*cell/STEP),int((j+v)*cell/STEP)) for u,v in rng.random((6,2))]; hit=rng.random(); q=[v for v in q if v[0]<n and v[1]<n and land[v]]
                if q: v=min(q,key=lambda v: ys[v]) if low==1 or rng.random()<low else q[0]
                if q and hit<p*W[v]*reg[v]: yield v
    for (i,j) in spots(kn['lake_cell'],kn['lake_p']):
        a,z=kn['lake_r']; r=a*(z/a)**(rng.random()**1.4); 
        if dsea[i,j]<=300 or ys[i,j]>150: continue
        th=rng.random()*np.pi; dx,dy=gx-j+warp[0]*5,gy-i+warp[1]*5; u=(dx*np.cos(th)+dy*np.sin(th))*STEP; v=(-dx*np.sin(th)+dy*np.cos(th))*STEP; m=((u/(r*1.35))**2+(v/(r*.8))**2<1)&land&(ys<ys[i,j]+25); water|=m; lakes.append((i,j,r))
    G=label(land); area=np.bincount(G.ravel())*(STEP/1000)**2; r2=np.random.default_rng((abs(s)*7+3)%2**63); isle=land&(area[G]>=kn['isle'][0])&(area[G]<=kn['isle'][1])
    for (i,j) in spots(kn['isle_cell'],kn['isle_p'],r2,np.where(isle,W,0)):      # islands get tries of their own, with a lake that fits
        a,z=kn['lake_r']; r=min(a*(z/a)**(r2.random()**1.4),dsea[i,j]*.55)
        if dsea[i,j]<=200 or ys[i,j]>150 or water[max(0,i-6):i+7,max(0,j-6):j+7].any(): continue
        th=r2.random()*np.pi; dx,dy=gx-j+warp[0]*3,gy-i+warp[1]*3; u=(dx*np.cos(th)+dy*np.sin(th))*STEP; v=(-dx*np.sin(th)+dy*np.cos(th))*STEP; m=((u/(r*1.3))**2+(v/(r*.8))**2<1)&land&(ys<ys[i,j]+25); m[i,j]=True; water|=m; lakes.append((i,j,r))
    lake=water.copy(); wind=1+.4*smooth_noise(rng,n,WB//400)+1.1*smooth_noise(rng,n,WB//1300)
    bend=[(smooth_noise(rng,n,WB//1500)*260+smooth_noise(rng,n,WB//600)*40).astype(np.float32) for _ in (0,1)]      # the same shift for all rivers at one place, so joins stay joined
    cost=(1+np.maximum((ys-72)/13,0)**kn['mountain'])*np.clip(wind,.3,2.4)+np.interp(dsea,(100,400,700,1200),(9,7,2.5,0)); cost=np.where(lake,kn['lake_cost'],cost); riv=np.zeros((n,n),int); rivers=[]; ponds=[]
    coast=land&reach(sea,STEP); NB=[(a,c,(a*a+c*c)**.5) for a in (-2,-1,0,1,2) for c in (-2,-1,0,1,2) if (a or c) and max(abs(a),abs(c))*(a*a+c*c!=5)<2 or a*a+c*c==5]; ends=[]; ne=0; endm=np.zeros((n,n),bool); dry=np.zeros((n,n),bool); gi=np.mgrid[0:n,0:n]; disc=lambda p,r: (gi[0]-p[0])**2+(gi[1]-p[1])**2<(r/STEP)**2
    RD=20; kern=np.hypot(*np.mgrid[-RD:RD+1,-RD:RD+1]).astype(np.float32); apart=np.full((n+2*RD,n+2*RD),99.,np.float32); fld=[0,None]      # distance to the nearest river in cells, kept up to date river by river
    def crowd():                               # extra cost near older rivers, more the nearer: rivers keep apart unless they join
        if fld[0]!=len(rivers) or fld[1] is None:
            for q,_ in rivers[fld[0]:]:
                for v in set(q): np.minimum(apart[v[0]:v[0]+2*RD+1,v[1]:v[1]+2*RD+1],kern,out=apart[v[0]:v[0]+2*RD+1,v[1]:v[1]+2*RD+1])
            a=apart[RD:-RD,RD:-RD]*STEP; fld[:]=[len(rivers),1.5*(a<=kn['crowd'])+2.5*(a<=kn['crowd']*.7)+5*(a<=350)]
        return fld[1]
    order=[k for k in np.argsort(-area) if k and area[k]>=kn['min_land']]
    for k in order:
        pts=np.argwhere(coast&(G==k)); pts=pts[(pts.min(1)>3)&(pts.max(1)<n-4)]; rng.shuffle(pts); gap=1.; fails=[]
        for m0 in pts:
            if any((m0[0]-e[0])**2+(m0[1]-e[1])**2<(kn['mouth']*gap/STEP)**2 for e in ends): continue
            if any((m0[0]-e[0])**2+(m0[1]-e[1])**2<(550/STEP)**2 for e in fails): continue
            gap=rng.uniform(.6,1.7)          # uneven spacing
            if rng.random()>kn['mouth_p']: ends.append(tuple(m0)); continue
            m0=tuple(int(v) for v in m0); far=kn['far']/STEP; fr=np.zeros((n,n),bool); fr[4:-4,4:-4]=True
            while ne<len(ends): endm|=disc(ends[ne],1000); ne+=1
            best,dist,prev,seen=ways(np.where(riv>0,np.minimum(cost,kn['river_cost']),cost+crowd()),sea|dry,m0,target=coast&fr&((riv>0)|~endm),far=far)
            if best: best=(dist[best],dist[best]/np.hypot(best[0]-m0[0],best[1]-m0[1]),best)
            def back(p):
                r=[tuple(int(v) for v in p)]
                while r[-1]!=m0: v=int(prev[r[-1]]); r.append((v//n,v%n))
                return r[::-1]
            dm=np.hypot(gi[0]-m0[0],gi[1]-m0[1])*STEP; at=lambda f,ok: (float(np.where(ok,f,1e18).min()),np.unravel_index(int(np.where(ok,f,1e18).argmin()),(n,n))) if ok.any() else None
            kind='sea'
            if best and best[1]<=kn['fail'] and rng.random()>kn['give_up']:
                path=back(best[2])
            else:                              # no sea in reach: the nearest lake or river that is not next to the mouth
                t=at(dist,seen&(lake|(riv>0))&(dm>=600))
                if t and t[0]<=1800/STEP*kn['fail']: path=back(t[1]); kind='lake'
                else:                          # nothing at all: go inland as far as it is cheap, pond at the best place of the last half
                    t=at(dist*.35-dsea/STEP-rng.random((n,n)),seen&(dist<=3600/STEP)); path=back(t[1]) if t else [m0]; kind='pond'
            if kind=='sea' and len(path)>8:    # the sea is near and nearer than the target: run out there
                deep=np.maximum.accumulate([dsea[v] for v in path])
                for q in range(len(path)//3,len(path)):
                    p=path[q]; to=lambda a: ((p[0]-a[0])**2+(p[1]-a[1])**2)**.5*STEP
                    if to(m0)>1800 and deep[q]>=700 and dsea[p]<=kn['early']-50 and to(path[-1])>dsea[p]+400 and not lake[p]:
                        z=min(((v[0]-p[0])**2+(v[1]-p[1])**2,tuple(int(w) for w in v)) for v in np.argwhere(coast[max(0,p[0]-14):p[0]+15,max(0,p[1]-14):p[1]+15])+np.array((max(0,p[0]-14),max(0,p[1]-14)))) if coast[max(0,p[0]-14):p[0]+15,max(0,p[1]-14):p[1]+15].any() else None
                        if z: k2=max(1,int(z[0]**.5)//2); path=path[:q+1]+[(int(round(p[0]+(z[1][0]-p[0])*t/k2)),int(round(p[1]+(z[1][1]-p[1])*t/k2))) for t in range(1,k2+1)]; break
            cut=[]                             # stop where it meets an older river
            for q,p in enumerate(path):
                cut.append(p)
                if q>3:                        # beside an older river: join it instead of running along
                    a,z=max(0,p[0]-3),max(0,p[1]-3); w3=np.argwhere((riv*~dry)[a:p[0]+4,z:p[1]+4])
                    if len(w3): v=w3[np.hypot(w3[:,0]+a-p[0],w3[:,1]+z-p[1]).argmin()]; cut.append((int(v[0]+a),int(v[1]+z))); kind='river'; break
            path=cut
            if kind!='pond' and len(path)*STEP>1400 and rng.random()<kn['broken']*(1 if kind=='sea' else .6):      # does not get there: dries up or ends in a pond on the way
                path=path[:max(20,int(len(path)*rng.uniform(.3,.8)))]; kind='dry' if rng.random()<kn['broken_dry'] else 'pond'
            if len(path)*STEP<900 or coastal(np.array([dsea[p] for p in path]),kind,9): fails.append(m0); continue      # too short, or along the coast
            if kind=='dry':                    # a dry end keeps clear of all other water; no room for that: a pond
                o=reach((riv>0)|lake,550); z=len(path)
                while z>14 and o[path[z-1]]: z-=1
                if z>14: path=path[:z]; dry|=disc(path[-1],650)
                else: kind='pond'
            if kind=='pond': h=len(path)//2; e=min(range(h,len(path)),key=lambda q: ys[path[q]]+.6*(len(path)-q)+8*(abs(np.gradient(ys)[0][path[q]])+abs(np.gradient(ys)[1][path[q]]))); path=path[:e+1]; ponds.append((path[-1][0],path[-1][1],rng.uniform(45,90),1))
            for p in path: riv[p]=len(rivers)+1
            q=lambda p: min(((abs(a)+abs(c),(p[0]+a,p[1]+c)) for a in range(-4,5) for c in range(-4,5) if 0<=p[0]+a<n and 0<=p[1]+c<n and sea[p[0]+a,p[1]+c]),default=(0,p))[1]      # ends reach into the sea
            rivers.append(([q(m0)]+path+([q(path[-1])] if kind=='sea' else []),kind)); ends.append(m0); 
            if kind=='sea': ends.append(path[-1])
    def away(): crowd(); return apart[RD:-RD,RD:-RD]*STEP<=kn['clear']
    wide=reach(lake,550); mains=len(rivers)                          # side arms: from a river away into the land, to a lake, another river or a pond
    forks=[p[-1] for p,k in rivers if k=='river']; t=-1
    while t+1<len(rivers):                     # the arms themselves are visited too, with a lower chance
        t+=1; P=rivers[t][0]; q=6; two=len(rivers) if t<=mains else two; ap=kn['arm_p'] if t<mains else kn['arm2_p'] if t<two else 0
        stop=int(len(P)*.5) if rivers[t][1].endswith('dry') else len(P)      # nothing branches off where a river is drying up
        while q<len(P)-6:
            q+=max(8,int(kn['arm_every']/STEP/1.4*rng.uniform(.5,1.5)))
            if q>=stop: break
            if q>=len(P)-5 or rng.random()>ap or lake[P[q]]: continue
            p0=P[q]
            if dsea[p0]<500 or any((p0[0]-v[0])**2+(p0[1]-v[1])**2<(kn['fork']/STEP)**2 for v in forks): continue
            aw=away(); L=rng.uniform(*kn['arm'])/STEP; tl=rng.random()<kn['arm_lake']; da=np.hypot(gi[0]-p0[0],gi[1]-p0[1])
            goal,dist,prev,seen=ways(cost+crowd()*np.where(da>7,1,.4),sea|(riv>0)|dry,p0,L*2.4+kn['arm_budget'],lake if tl else None,14,None if tl else lake); kd='lake'
            if goal is None:
                ok=seen&(da>max(L*.65,14))&(da<L*1.15)&(dsea>450)&~aw&~lake
                if not ok.any(): continue
                goal=np.unravel_index(int(np.where(ok,ys*.05+dist*.15-da*.5+rng.random((n,n))*4,1e18).argmin()),(n,n)); goal=tuple(int(v) for v in goal); kd='dry' if rng.random()<kn['arm_dry'] and not wide[goal] else 'pond'
            r=[goal]
            while r[-1]!=p0: v=int(prev[r[-1]]); r.append((v//n,v%n))
            r=r[::-1]; forks.append(p0)
            for p in r[1:]: riv[p]=len(rivers)+1
            rivers.append((r,'arm '+kd)); dry|=disc(goal,650) if kd=='dry' else False
            if kd=='pond': ponds.append((goal[0],goal[1],rng.uniform(35,80),1))
    why={}; no=lambda t: why.__setitem__(t,why.get(t,0)+1); narm=sum(k.startswith('arm') for _,k in rivers)
    curves=[]; tree=[]                         # smooth lines with meanders; ends that touch an older river are set onto its line
    for path,kd in rivers:
        p=curve(path,bend); sg=np.r_[0,np.cumsum(np.hypot(*np.diff(p,axis=0).T))]; m=max(int(sg[-1]/12),6); u=np.linspace(0,sg[-1],m); p=np.stack([np.interp(u,sg,p[:,k]) for k in (0,1)],1)
        T=np.gradient(p,axis=0); T/=np.maximum(np.hypot(*T.T),1e-9)[:,None]; i=np.clip((p/STEP).astype(int),0,n-1); hi=y[i[:,0],i[:,1]]; arm=kd.startswith('arm'); p0=p; g=lambda st,a,z: np.interp(u,np.arange(0,sg[-1]+2*st,st),rng.uniform(a,z,len(np.arange(0,sg[-1]+2*st,st))))
        def snap(end,p):
            if not tree: return p
            o=np.concatenate(tree); d=o-p[end]; j=np.hypot(*d.T).argmin(); far_=np.hypot(*d[j])>450
            if far_: return p[:0]
            f=np.clip(1-(np.abs(np.arange(len(p))-(0 if end==0 else len(p)-1))*12)/500,0,1)[:,None]; return p+d[j]*f*f*(3-2*f)
        def close(p): return np.concatenate([np.sqrt(((p[a:a+64,None]-O[None])**2).sum(2).min(1)) for a in range(0,len(p),64)])
        if arm and not tree: curves.append(p[:0]); continue
        O=np.concatenate(tree) if tree else None; own=np.concatenate([np.full(len(q),h) for h,q in enumerate(curves)]) if tree else None; best=None
        for t in range(8):                     # other curves, then flatter ones, until none turns close to another river
            wv=rng.uniform(1300,2400); ph=np.cumsum(12/wv*2*np.pi*(1+.35*g(200,-1,1))); A=g(400,110,330)*(1,1,1,1,1,.6,.35,.12)[t]*min(1,sg[-1]/2600)*np.clip((150-hi)/60,.25,1)*np.where(lake[i[:,0],i[:,1]],.3,1); k=np.ones(61)/61; A=np.convolve(np.pad(A,30,'edge'),k,'valid')*np.clip(np.minimum(u,sg[-1]-u)/500,0,1)
            q=p0+np.stack([-T[:,1],T[:,0]],1)*(A*np.sin(ph+rng.random()*6))[:,None]; k2=kd
            if kd=='river':
                o=snap(-1,q)
                if len(o): q=o
                else: k2='dry'                 # the river it joined is gone
            if arm: q=snap(0,q)
            if arm and not len(q): no('arm parent gone')
            if not len(q): best=(0,q,k2); break
            bad=0
            if O is not None: c=close(q[::4]); c=c[19:] if arm else c; c=c[:-19] if k2=='river' else c; bad=(c<560).sum()
            if best is None or bad<best[0]: best=(bad,q,k2)
            if bad==0: break
        _,p,k2=best
        if k2!=kd: kd=k2; rivers[len(curves)]=(path,kd)
        if not len(p): curves.append(p); continue
        if not kd.startswith('arm'):           # from the sea onto the land, and over as soon as it touches the sea again
            i=np.clip((p/STEP).astype(int),0,n-1); sw=sea[i[:,0],i[:,1]]; on=np.flatnonzero(~sw)
            if len(on):
                a=max(0,on[0]-4); z=np.flatnonzero(sw[on[0]+15:]); e=min(len(p),on[0]+15+z[0]+4) if len(z) else len(p); 
                if len(z) and e<len(p)-6 and kd!='sea': rivers[len(curves)]=(path,'sea'); kd='sea'
                p=p[a:e]; i=i[a:e]
        else:
            i=np.clip((p/STEP).astype(int),0,n-1)
            if sea[i[:,0],i[:,1]].any(): p=p[:0]; i=i[:0]
        if not len(p): curves.append(p); continue
        if O is not None:                      # reaches another river: ends there and merges
            c=close(p); w=np.flatnonzero(c>260); a=w[0] if len(w) else len(p); hit=np.flatnonzero((c[a:]<170)&~lake[i[a:,0],i[a:,1]])
            if arm and a==len(p): no('arm never leaves'); curves.append(p[:0]); continue
            if len(hit):
                if arm: no('arm hits'); curves.append(p[:0]); continue      # a branch does not run into another river
                z=a+hit[0]+1; p=snap(-1,p[:z]); i=i[:z]; kd='river'; rivers[len(curves)]=(path,kd)
            e=close(p); e[lake[i[:len(p),0],i[:len(p),1]]]=9999; e=e[75:] if arm else e; e=e[:-75] if kd=='river' else e
            if arm and len(e) and (e<kn['apart']).any(): no('arm close')
            if arm and (len(p)<50 or (e<kn['apart']).any()) or not arm and len(e) and (e<kn['apart']).mean()>.08: curves.append(p[:0]); continue      # too close to another river: cancelled
        i=np.clip((p/STEP).astype(int),0,n-1); ds=dsea[i[:,0],i[:,1]]
        if arm and (ds<400).mean()>.05: no('arm coast')
        if (ds<400).mean()>.05 if arm else (len(p)*12<900 or coastal(ds,kd,50)): p=p[:0]      # too short, or along the coast
        if len(p)>40:
            i=np.clip((p/STEP).astype(int),0,n-1)
            if sea[i[20:-20,0],i[20:-20,1]].any(): p=p[:0]      # clipped the sea on its way to a join
        curves.append(p); tree+=[p] if len(p) else []
    if os.environ.get('WHY'): print('branches planned',narm,'drawn',sum(len(c)>0 for c,(_,k) in zip(curves,rivers) if k.startswith('arm')),why,'main planned',len(rivers)-narm,'drawn',sum(len(c)>0 for c,(_,k) in zip(curves,rivers) if not k.startswith('arm')),flush=True)
    lp=(np.argwhere(lake)+.5)*STEP
    for k,(path,kd) in enumerate(rivers):      # the drawn dry end too: shortened until 350 blocks clear of all other water
        c=curves[k]
        if not kd.endswith('dry') or not len(c): continue
        o=np.concatenate([lp]+[q for g,q in enumerate(curves) if g!=k and len(q)]); z=len(c)
        while z>len(c)*.5 and np.hypot(*(o-c[z-1]).T).min()<350: z-=5
        if z>len(c)*.5 and z*12>450: curves[k]=c[:z]
        else: rivers[k]=(path,kd.replace('dry','pond')); ponds.append((path[-1][0],path[-1][1],rng.uniform(40,80),1))
    for k,(path,kd) in enumerate(rivers):      # end ponds sit at the end of the drawn line
        if kd.endswith('pond') and len(curves[k]):
            a,z=(int(v/STEP) for v in curves[k][-1])
            if lake[max(0,a-3):a+4,max(0,z-3):z+4].any(): rivers[k]=(path,kd.replace('pond','lake')); continue      # already at a lake
        if kd.endswith('pond') and len(curves[k]): g=next(q for q,v in enumerate(ponds) if v[3]==1 and (v[0],v[1])==tuple(path[-1])); ponds[g]=(curves[k][-1][0]/STEP-.5,curves[k][-1][1]/STEP-.5,ponds[g][2],2)
    kp=[k for k in range(len(rivers)) if len(curves[k])]
    al=[]; k2=[]
    for k in kp:                               # an arm goes with its river
        if not rivers[k][1].startswith('arm') or (al and np.hypot(*(np.concatenate(al)-curves[k][0]).T).min()<150): k2.append(k); al.append(curves[k])
    kp=k2; ponds=[v for v in ponds if v[3]==0 or v[3]==2 and any(np.hypot((v[0]+.5)*STEP-curves[k][-1][0],(v[1]+.5)*STEP-curves[k][-1][1])<60 for k in kp)]
    rivers=[rivers[k] for k in kp]; curves=[curves[k] for k in kp]; near=reach((riv>0)|lake|sea,200)
    for c,(_,kd) in zip(curves,rivers): near|=disc(c[-1]/STEP,450) if kd.endswith('dry') else False
    hy=np.interp(ys,*kn['pond_high']); WP=np.where(ys>85,np.maximum(W,.8*(W>.1)),W)*hy      # more ponds the higher the ground
    tries=list(spots(kn['pond_cell'],kn['pond_p'],rng,WP/np.sqrt(reg),.25)); rng.shuffle(tries); lk2=reach(lake,250)
    ponds=[v for v in ponds if not lk2[min(n-1,max(0,int(v[0]))),min(n-1,max(0,int(v[1])))] or v[3]==2]
    for (i,j) in tries:                        # ponds keep their distance from each other, so they do not clump
        i,j=int(i),int(j); g=rng.uniform(*kn['pond_gap'])/STEP
        if not near[i,j] and not lk2[i,j] and all((i-v[0])**2+(j-v[1])**2>g*g for v in ponds): ponds.append((i,j,rng.uniform(12,38),0))
    if len(lp):                                # last look: a pond that touches a lake goes, its river ends in the lake
        ok=[]
        for v in ponds:
            c=np.array((v[0]+.5,v[1]+.5))*STEP
            if np.hypot(*(lp-c).T).min()>v[2]+60: ok.append(v); continue
            for k,(path,kd) in enumerate(rivers):
                if kd.endswith('pond') and np.hypot(*(curves[k][-1]-c))<60: rivers[k]=(path,kd.replace('pond','lake'))
        ponds=ok
    return dict(curves=curves,y=y,b=b,sea=sea,lake=lake,rivers=rivers,ponds=ponds,lakes=lakes,land=land,area=area,bend=bend)
def curve(path,bend,k=10):                 # path of cells -> smooth line in blocks from the corner
    p=(np.array(path,float)+.5)*STEP; i=np.array(path); p=p+np.stack([bend[0][i[:,0],i[:,1]],bend[1][i[:,0],i[:,1]]],1)
    for _ in range(k):
        if len(p)>4: q=p.copy(); q[1:-1]=(p[:-2]+2*p[1:-1]+p[2:])/4; p=q
    for _ in range(3): a=p[:-1]*.75+p[1:]*.25; b=p[:-1]*.25+p[1:]*.75; p=np.concatenate([p[:1],np.stack([a,b],1).reshape(-1,2),p[-1:]])
    return p
if __name__=='__main__':
    import pickle; from collections import Counter; t=time.time(); rd=lambda f: [int(v) for v in open(D+f).read().split()]; SD=rd('seeds16.txt'); kn=dict(KN,**eval('dict(%s)'%os.environ.get('KNOBS',''))); out=os.environ.get('OUT_PKL','route.pkl')
    J=[(SD[i],.68) for i in (8,5,0,12)] if len(sys.argv)<2 else [(s,p) for s in rd('seeds_new4.txt') for p in (.68,)]
    with Pool(int(os.environ.get('PROCS',4))) as P: R=P.starmap(plan,[(s,kn,p) for s,p in J],chunksize=1)
    pickle.dump(([s for s,_ in J],R,[p for _,p in J]),open(D+out,'wb')); print('%s: %.0f s'%(out,time.time()-t))
