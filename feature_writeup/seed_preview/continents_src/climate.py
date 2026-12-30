# SPDX-License-Identifier: GPL-3.0-only
import sys,os,json,gzip,functools; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from lib import *
BASES=['kubejs/data',S+'/cont/tec/resourcepacks/terratonic/data',S+'/cont/tec/resourcepacks/tectonic/data',S+'/cont/ter/data']
CFG=dict(terrain_scale=1.125,deeper_oceans=1,desert_dunes=1,lava_rivers=1,underground_rivers=1,horizontal_mountain_scale=.25)
VAN={'minecraft:overworld/continents':{'type':'shifted_noise','noise':'minecraft:continentalness','xz_scale':.25}}
@functools.lru_cache(None)
def load(kind,name):
    if kind=='density_function' and name in VAN: return VAN[name]
    ns,p=name.split(':')
    for b in BASES:
        f=f'{b}/{ns}/worldgen/{kind}/{p}.json'
        if os.path.exists(f): return json.load(open(f))
    raise KeyError(kind+' '+name)
class Ev:                                   # reads the pack's own density function files, for many places at once
    def __init__(s,seed,where,tag,y=0,given=None): s.seed,s.where,s.tag,s.y,s.memo,s.given=seed,where,tag,y,{},given or {}; s.jobs={}
    def noise(s,name):
        if name not in s.memo:
            n=load('noise',name); f=f'{D}c_{s.tag}_'+name.replace(':','_').replace('/','_'); run([f"{f} {s.seed} {n['firstOctave']} {','.join(map(str,n['amplitudes']))} 1 0 0 {s.where} raw {name}"]); s.memo[name]=np.fromfile(f,'<f4').astype(np.float32); os.remove(f)
        return s.memo[name]
    def fetch(s,names):                     # all noises in one start of the harness
        fs=[f'{D}c_{s.tag}_{i}' for i in range(len(names))]; ns=[load('noise',n) for n in names]; run([f"{f} {s.seed} {n['firstOctave']} {','.join(map(str,n['amplitudes']))} 1 0 0 {s.where} raw {name}" for f,n,name in zip(fs,ns,names)])
        for f,n in zip(fs,names): s.memo[n]=np.fromfile(f,'<f4').astype(np.float32); os.remove(f)
        return s
    def __call__(s,d):
        if isinstance(d,(int,float)): return np.float32(d)
        if isinstance(d,str):
            if d in s.given: return s.given[d]
            if d=='minecraft:y': return np.float32(s.y)
            if d not in s.memo: s.memo[d]=s(load('density_function',d))
            return s.memo[d]
        t=d['type'].split(':')[-1]; a=lambda k: s(d[k])
        if t in ('flat_cache','cache_2d','cache_once','interpolated'): return a('argument')
        if t in ('shifted_noise','noise','erosion_noise'): return s.noise(d['noise'])
        if t=='config': v=CFG[d['option']]; return np.float32(v if 'true_argument' not in d else d['true_argument'] if v else d['false_argument'])
        if t=='add': return a('argument1')+a('argument2')
        if t=='mul': return a('argument1')*a('argument2')
        if t=='min': return np.minimum(a('argument1'),a('argument2'))
        if t=='max': return np.maximum(a('argument1'),a('argument2'))
        if t=='abs': return np.abs(a('argument'))
        if t=='blend_offset': return np.float32(0)
        if t=='blend_alpha': return np.float32(1)
        if t=='range_choice': x=a('input'); return np.where((x>=d['min_inclusive'])&(x<d['max_exclusive']),a('when_in_range'),a('when_out_of_range'))
        if t=='spline': return s.spl(d['spline'])
        if t=='y_clamped_gradient': return np.float32(d['from_value']+min(1,max(0,(s.y-d['from_y'])/(d['to_y']-d['from_y'])))*(d['to_value']-d['from_value']))
        if t=='clamp': return np.clip(a('input'),d['min'],d['max'])
        if t in ('square','cube'): return a('argument')**(2 if t=='square' else 3)
        raise KeyError(t)
    def spl(s,p):
        if isinstance(p,(int,float)): return np.float32(p)
        x=np.asarray(s(p['coordinate'])); P=p['points']; L=np.array([q['location'] for q in P],np.float32); V=[s.spl(q['value']) for q in P]; G=[q['derivative'] for q in P]
        shape=np.broadcast_shapes(x.shape,*(np.shape(v) for v in V)); x=np.broadcast_to(x,shape)
        i=np.searchsorted(L,x,side='right')-1; out=np.zeros(x.shape,np.float32)
        pick=lambda v,m: v[m] if np.ndim(v) else v
        for k in range(-1,len(P)):
            m=i==k
            if not m.any(): continue
            if k==-1: out[m]=pick(V[0],m)+G[0]*(x[m]-L[0])
            elif k==len(P)-1: out[m]=pick(V[k],m)+G[k]*(x[m]-L[k])
            else: w=L[k+1]-L[k]; u=(x[m]-L[k])/w; v0,v1=pick(V[k],m),pick(V[k+1],m); A=G[k]*w-(v1-v0); C=-G[k+1]*w+(v1-v0); out[m]=v0+u*(v1-v0)+u*(1-u)*(A+u*(C-A))
        return out
def table():
    g=json.loads(json.load(gzip.open('kubejs/generation_scripts/worldgen/biome_layout_cache.json.gz'))['files']['minecraft:dimension/overworld.json'])['generator']['biome_source']['biomes']
    q=lambda v: np.trunc(np.array(v if isinstance(v,list) else [v,v],np.float32)*np.float32(10000)); E=np.array([[q(e['parameters'][k]) for k in ('temperature','humidity','continentalness','erosion','depth','weirdness')] for e in g],np.float32); O=np.array([q(e['parameters']['offset'])[0] for e in g],np.float32)
    N=sorted({e['biome'] for e in g}); return E,O,np.array([N.index(e['biome']) for e in g]),N
def biomes(T,Tb,chunk=4096):                  # T: points x 6 (whole numbers, value x 10000)
    E,O,I,N=Tb; near=np.maximum(np.maximum(E[:,4,0]-T[:,4].max(),T[:,4].min()-E[:,4,1]),0)<4000; E,O,I=E[near],O[near]**2/1e8,I[near]; out=np.empty(len(T),int)
    for i in range(0,len(T),chunk):
        t=T[i:i+chunk]; f=np.tile(O,(len(t),1))
        for k in range(6): x=t[:,k,None]; f+=(np.maximum(np.maximum(E[:,k,0]-x,x-E[:,k,1]),0)/1e4)**2
        out[i:i+chunk]=I[f.argmin(1)]
    return out
def biomes_fast(T,Tb,n,q=10):               # same answer for an n x n picture: tiles of q x q points only look at table rows that can win there
    E,O,I,N=Tb; O=O**2/1e8; X=T.reshape(n,n,6); out=np.empty((n,n),int); lo,hi=E[:,:,0],E[:,:,1]
    for i in range(0,n,q):
        for j in range(0,n,q):
            t=X[i:i+q,j:j+q]; h,w=t.shape[:2]; t=t.reshape(-1,6); a,b=t.min(0),t.max(0)
            near=O+((np.maximum(np.maximum(lo-b,a-hi),0)/1e4)**2).sum(1); worst=O+((np.maximum(np.maximum(lo-a,b-hi),0)/1e4)**2).sum(1); k=np.flatnonzero(near<=worst.min()+1e-6)
            f=O[k]+((np.maximum(np.maximum(lo[k]-t[:,None],t[:,None]-hi[k]),0)/1e4)**2).sum(2); out[i:i+q,j:j+q]=I[k[f.argmin(1)]].reshape(h,w)
    return out.ravel()
def params(ev):                               # climate at the surface; y of the surface where the rough height is zero
    c=ev('tectonic:overworld/continents'); e=ev('minecraft:overworld/erosion'); r=ev('minecraft:overworld/ridges'); te=ev('tectonic:overworld/erosion'); off=ev('minecraft:overworld/offset'); tm=ev(load('density_function','minecraft:overworld/noise_router/temperature')); h=ev(load('density_function','minecraft:overworld/noise_router/vegetation'))
    y=128+128*(off+DEP); top=np.maximum(y,63); depth=1.5-(top+64)*5.5/704+off-.075
    cc=c+np.where((c>=-.25)&(c<-.15)&(te>=-.25)&(te<.25),.01,0); return np.stack([tm,h,cc,e,depth,r],1),y
DEP=0.03
if __name__=='__main__':
    d=json.load(gzip.open('kubejs/generation_scripts/worldgen/climate/minecraft__overworld.json.gz')); P=np.array([p for p in d['points'] if p[0]==0]); B=d['biomes']; Tb=table(); N=Tb[3]
    real=np.array([B[i] for i in P[:,7]]); nm=np.array(N)
    b=biomes(P[:,1:7].astype(np.float32),Tb); print('table with the game\'s own climate numbers: %.2f %%'%((nm[b]==real).mean()*100))
    ev=Ev(SEED,f'{D}xz.bin 0 0 0','val'); T,y=params(ev); Tq=np.trunc(T*1e4)
    for k,n in enumerate(('temperature','humidity','continents','erosion','depth','ridges')): x=abs(Tq[:,k]-P[:,k+1])/1e4; print('%-12s median error %.4f, 99 %% under %.4f; game median %.3f mine %.3f'%(n,np.median(x),np.quantile(x,.99),np.median(P[:,k+1])/1e4,np.median(T[:,k])))
    b=biomes(Tq.astype(np.float32),Tb); ok=nm[b]==real; print('biomes rebuilt from the seed alone: %.2f %%'%(ok.mean()*100))
    import collections; print(collections.Counter(zip(real[~ok],nm[b][~ok])).most_common(6))
