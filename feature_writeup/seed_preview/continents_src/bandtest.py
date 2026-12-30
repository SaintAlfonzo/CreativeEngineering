# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # shares of the climate bands on land, from the ground already worked out
for no in map(int,sys.argv[1:]):
	w,_=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); sea=low_sea(w['y']); u,ch,L=B.climate(w['s'],w['y'],w['e'],sea,I0,I1,J0,J1); m=(BD>0)&~sea; c=np.digitize(B.warmth(u),(-.45,-.15,.2,.55)); k=slice(720-150,720+150); print(no,'land by band %',np.round(np.bincount(c[m],minlength=5)/m.sum()*100),'lines',[(round(v[k].min()),round(v[k].max())) for v in L])
