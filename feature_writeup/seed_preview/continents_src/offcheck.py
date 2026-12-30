# SPDX-License-Identifier: GPL-3.0-only
from finepic import *; from bigger import shape_big; import pickle      # with the bounds off, everything must come out as before
s=seed_of(22); R=pickle.load(open(f'{D}route_wide_{s}.pkl','rb')); J=parts(s); print('bounds on:',bounds.ON); J.sort(key=lambda j:-(j[4]>=62).sum())
with Pool(4) as Q_: R2=Q_.map(one,J,chunksize=1)
print('rivers, lakes, ponds the same:',len(R)==len(R2) and all((a[3]==b[3]).all() and len(a[4])==len(b[4]) and all(np.array_equal(u,v) for u,v in zip(a[4],b[4])) and a[6]==b[6] for a,b in zip(R,R2)))
