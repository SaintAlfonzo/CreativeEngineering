# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle
s=seed_of(22); w,_=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); sea=low_sea(w['y']); f=lambda: B.climate(s,w['y'],w['e'],sea,I0,I1,J0,J1)
a,ch,_=f(); B.WALL=1.; c,_,_=f(); B.COOL=0.; b,_,_=f(); sl=(B.TS-B.TN)/38000; box=(BD>0)&~sea
print('chain cells share of land %.3f'%(ch&box).sum().__truediv__(box.sum())); d=abs(a-b)/sl; print('shift by mountains, blocks: median %.0f, 90%% %.0f, max %.0f; walls alone 90%% %.0f max %.0f'%(np.median(d[box]),np.quantile(d[box],.9),d[box].max(),np.quantile(abs(a-c)[box]/sl,.9),(abs(a-c)[box]/sl).max()))
K_=(-.45,-.15,.2,.55); near=reach(ch,150)&box
for n_,t in (('with',a),('without',b)): q=np.digitize(t,K_); e=((q!=np.roll(q,1,0))|(q!=np.roll(q,1,1)))&box; print(n_,'mountains: %.0f %% of the band lines on land lie at a chain (chains with 150 around are %.0f %% of the land)'%(near[e].mean()*100,near.sum()/box.sum()*100))
