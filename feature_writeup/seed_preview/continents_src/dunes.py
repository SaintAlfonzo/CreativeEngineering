# SPDX-License-Identifier: GPL-3.0-only
from climate import *
T=S+'/cont/tec/resourcepacks/'; A=json.load(open(T+'terratonic/data/minecraft/worldgen/density_function/overworld/offset.json')); B=json.load(open(T+'tectonic/data/minecraft/worldgen/density_function/overworld/offset.json'))
sa,sb=json.dumps(A),json.dumps(B); print('offset files: terratonic',len(sa),sa.count('dunes/total'),'tectonic',len(sb),sb.count('dunes/total'))
def strip(d):          # tectonic's file with every dune spline replaced by its value without dunes
    return d
d=json.load(gzip.open('kubejs/generation_scripts/worldgen/climate/minecraft__overworld.json.gz')); P=np.array([p for p in d['points'] if p[0]==0]); print(d.keys(),P[:2])
def off(o,tag):
    ev=Ev(SEED,f'{D}xz.bin 0 0 0',tag); y=None; r=ev(o); return np.broadcast_to(r,len(P)),ev
a,ea=off(A,'d1'); b,eb=off(B,'d2'); df=abs(a-b)*128; print('blocks between the two files: over 2 at %.2f %% of points, max %.1f'%((df>2).mean()*100,df.max()))
Td,_=params(Ev(SEED,f'{D}xz.bin 0 0 0','d3')); game=P[:,5]/1e4
for n,o in (('terratonic (no dunes)',a),('tectonic (dunes)',b)):
    y=128+128*(o+DEP); top=np.maximum(y,63); dep=1.5-(top+64)*5.5/704+o-.075; k=df>2; e=(dep-game)[k]; print('%-24s depth error where they differ: median %.4f abs, spread %.4f, n %d'%(n,np.median(abs(e)),e.std(),k.sum()))
du=eb('tectonic:overworld/dunes/total'); print('dune value',np.quantile(du,(0,.1,.5,.9,1)).round(3)); bi=np.array(d['biomes'])[P[:,7]]; k=df>2
import collections; print(collections.Counter(bi[k]).most_common(8)); des=np.char.find(bi.astype(str),'desert')>=0; print('desert points',des.sum(),'of them differ',(k&des).sum())
h=[x for x in d.keys()]
