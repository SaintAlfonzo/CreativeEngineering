import sys; sys.argv=['x','34']
from pangeapic import *; import csv
import routepic,inspect
print('TUNNEL',routepic.TUNNEL if hasattr(routepic,'TUNNEL') else None,'BR',BR,'DK',DK,'BG',BG,'FL',FL,'NN',NN)
import finepic; print(inspect.getsource(finepic.land_colors)); print(inspect.getsource(finepic.blur))
G={r['biome']:r for r in csv.DictReader(open('feature_writeup/seed_preview/biome_groups.csv'))}
NMS=K.table()[3]; z=[np.load(f'feature_writeup/seed_preview/structures_src/layers/seed_{k}.npz') for k in (34,35,36)]
print([str(v) for v in z[0]['names']]==list(NMS))
c=sum(np.bincount(q['biome'][~q['sea']],minlength=len(NMS)) for q in z); c=c/c.sum()*100
for i,n in enumerate(NMS):
	s=n.split(':')[1]; g=G.get(s,{}); print(f"{s},{g.get('map_kind','')},{g.get('family','')},{'#%02x%02x%02x'%tuple(int(v) for v in COL[n][1])},{c[i]:.2f}")
s=seed_of(35); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); print([round(float(v[2])) for r in R for v in r[6]][:40]); print(sorted(w))
for l in w['lines']: print(np.asarray(l).shape)
