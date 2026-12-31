# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle      # biomes per climate band: anything outside its own pool is spill
ok=[set() for _ in range(5)]
for (q,_,_),p in LY.POOL.items(): ok[q]|=set(p)
ex=[('snowy_beach','mushroom_fields','mirage_isles','scarlet_mountains','emerald_peaks'),('beach','gravel_beach','swamp','orchid_swamp','yellowstone','caldera','shield_clearing','white_cliffs','moonlight_grove','mushroom_fields','mirage_isles','scarlet_mountains','emerald_peaks'),('beach','gravel_beach','stony_shore','white_cliffs','swamp','orchid_swamp','valley_clearing','mushroom_fields','mirage_isles'),('beach','gravel_beach','mangrove_swamp','volcanic_peaks','volcanic_crater','basalt_cliffs','mushroom_fields','warped_mesa'),('beach','red_oasis','painted_mountains','desert_oasis','mushroom_fields','warped_mesa','volcanic_peaks','volcanic_crater')]
for q in range(5): ok[q]|={LY.IX[n] for n in ex[q]}
for q in (1,2,3):
	for v in LY.FLOWER[q]: ok[q]|=set(LY.W(v))
for no in (34,35,36):
	w,_=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); q_=STEP//FS; v0=(J0-I0)*q_; h,wd=w['zone'].shape; b=w['bf'][:h*2,v0:v0+wd*2][::2,::2]; land=w['yf'][:h*2,v0:v0+wd*2][::2,::2]>=62; Z=w['zone']; out=[]
	for q in range(5):
		n=np.bincount(b[land&(Z==q)],minlength=256)*4e-4; out+=[('FCTWH'[q],LY.NB[k],round(n[k],2)) for k in np.flatnonzero(n) if k not in ok[q] and 'ocean' not in LY.NB[k]]
	m=land&(Z==2)&(w['tier']>=2); n=np.bincount(b[m],minlength=256); print(no,'spill km2:',round(sum(v[2] for v in out),2),sorted(out,key=lambda v:-v[2])[:6]); print('   temperate above the tree line %:',{LY.NB[k]:round(n[k]/n.sum()*100,1) for k in np.argsort(-n)[:7] if n[k]})
