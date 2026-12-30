# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
from collections import Counter
TS=json.load(open(S+'/cont/ter/data/terralith/worldgen/density_function/overworld/dune/size_spline.json'))['argument']['argument']['spline']
def fix(d):              # short names in Terralith's file
    if isinstance(d,dict): return {k:('minecraft:'+v if k=='coordinate' and v.startswith('overworld/') else fix(v)) for k,v in d.items()}
    return [fix(v) for v in d] if isinstance(d,list) else d
TS=fix(TS); st=lambda x,a,b: (lambda u: u*u*(3-2*u))(np.clip((x-a)/(b-a),0,1))
def zone(s):
    z=np.load(f'{D}s16_{s}.npz'); n=640; ev=K.Ev(s,f'0 0 20000 {n}',f'dz{s}',given={'minecraft:overworld/temperature':z['t'].ravel(),'tectonic:overworld/continents':z['c'].ravel()}).fetch(['minecraft:erosion','minecraft:ridge','tectonic:offset/1','tectonic:offset/2','tectonic:offset/3'])
    f=f'{D}am{s}'; run([f"{f} {s} -12 1.0,0.85 0.05 0 0 0 0 20000 {n} raw terralith:math/dune/amount"]); ev.given['terralith:overworld/dune/amount']=np.fromfile(f,'<f4'); os.remove(f)
    te,r,c,t=ev('tectonic:overworld/erosion'),ev('tectonic:overworld/ridges'),z['c'].ravel(),z['t'].ravel()
    wt=st(t,.55,.6)*st(-te,.35,.5)*st(c,.025,.25)*st(abs(r),.15,.3); size=ev.spl(TS); top=54+(1.6+size-1.75)/(6/266); wl=np.clip((top-z['y'].ravel())/20,0,1); return s,wt.reshape(n,n).astype(np.float32),wl.reshape(n,n).astype(np.float32),z['b']
if __name__=='__main__':
    SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; N=np.array(K.table()[3])
    with Pool(5) as P: R=P.map(zone,SD,chunksize=1)
    desk=lambda b: np.char.find(N[b],'desert')>=0; cb=[Counter(),Counter()]; best=[]
    for i,(s,a,l,b) in enumerate(R):
        q=lambda m,k=16: m[:640//k*k,:640//k*k].reshape(640//k,k,640//k,k).mean((1,3)); qa,ql=q(a),q(l); both=np.minimum(qa,ql); j=[np.unravel_index(v.argmax(),v.shape) for v in (qa,ql,both)]
        best.append((i+1,[(round(float(v[k]),2),int((k[1]*16+8)*31.25-10000),int((k[0]*16+8)*31.25-10000)) for v,k in zip((qa,ql,both),j)])); print(i+1,'Tectonic %.2f%%  Terralith %.2f%%  desert-named biomes %.2f%%'%((a>.5).mean()*100,(l>.5).mean()*100,desk(b).mean()*100),best[-1][1]); cb[0].update(N[b[a>.5]]); cb[1].update(N[b[l>.5]])
    for n,c in zip(('Tectonic','Terralith'),cb): t=sum(c.values()); print(n,'%.2f%% of map'%(t/16/640/640*100),[(k,round(v/t*100)) for k,v in c.most_common(9)])
