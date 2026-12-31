# SPDX-License-Identifier: GPL-3.0-only
# reads finished worlds only: heights, slopes, spill and climate needs of every land biome
from pangea import *; import pickle; from families import colors
FC=colors(); E,O,I,N_=K.table(); NM=[n.split(':')[1] for n in N_]; Z=(-.45,-.15,.2,.55); NB=['frozen','cold','temperate','warm','hot']; lo=np.array([-9,-.45,-.15,.2,.55]); hi=np.array([-.45,-.15,.2,.55,9])
own={n:[((E[I==b][:,0,1]/1e4>l+.01)&(E[I==b][:,0,0]/1e4<h-.01)).any() for l,h in zip(lo,hi)] for b,n in enumerate(NM)}
Yh={}; D2={}; T=[]; bands=np.zeros((len(NM),5)); C=[]
for no in (34,35,36):
	s=seed_of(no); w,_=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); y=w['y']; land=(BD>0)&~low_sea(y); z=np.digitize(w['tq'],Z); b=w['b']; ds=np.minimum(edt(~land),4000)
	for q in range(5): bands[:,q]+=np.bincount(b[land&(z==q)],minlength=len(NM))
	for k in np.unique(b[land]): m=land&(b==k); Yh.setdefault(k,[]).append(y[m]); D2.setdefault(k,[]).append(ds[m])
	for i in range(I0,I1,128):
		for j in range(J0,J1,128):
			m=land[i:i+128,j:j+128]
			if m.any(): t=np.load(f'{D}gT_{s}_{i}_{j}.npy',mmap_mode='r').reshape(640,640,6)[2::5,2::5][m].astype(np.float32).copy(); t[:,0]=w['tq'][i:i+128,j:j+128][m]; T.append(t)
T=np.concatenate(T); tot=bands.sum()
pickle.dump((NM,bands,{NM[k]:np.concatenate(v) for k,v in Yh.items()},{NM[k]:np.concatenate(v) for k,v in D2.items()},own),open(D+'needs.pkl','wb'))
print('SPILL per band, % of band land:'); 
for q in range(5): f=np.array([0 if own[n][q] else bands[k,q] for k,n in enumerate(NM)]); print(' ',NB[q],'%.1f'%(f.sum()/bands[:,q].sum()*100),[(NM[k],round(f[k]/bands[:,q].sum()*100,1)) for k in np.argsort(-f)[:8] if f[k]])
print('NEEDS'); ax='temp humid inland erosion depth weird'.split()
for n in 'ashen_savanna jungle_mountains siberian_grove snowy_shield amethyst_canyon flower_forest grove glacial_chasm fractured_savanna wintry_lowlands lush_valley savanna_plateau sakura_valley windswept_forest birch_taiga wintry_forest snowy_badlands cloud_forest caldera emerald_peaks yellowstone scarlet_mountains basalt_cliffs volcanic_peaks volcanic_crater savanna_slopes rocky_jungle'.split():
	k=NM.index(n); r=E[I==k]/1e4; u=[(r[:,a,0].min(),r[:,a,1].max()) for a in range(6)]; share=[]
	inn=np.zeros(len(T),bool)
	for row in r: inn|=np.all([(T[:,a]>=row[a,0])&(T[:,a]<=row[a,1]) for a in (0,1,2,3,5)],axis=0)
	ps=[np.mean((T[:,a]>=u[a][0])&(T[:,a]<=u[a][1]))*100 for a in (0,1,2,3,5)]
	print('%-18s rows %2d off %d T%.2f..%.2f H%.2f..%.2f C%.2f..%.2f E%.2f..%.2f W%.2f..%.2f | land in range T%.0f H%.0f C%.0f E%.0f W%.0f all %.2f%% | got %.2f%%'%(n,len(r),O[I==k].min(),*u[0],*u[1],*u[2],*u[3],*u[5],*ps,inn.mean()*100,bands[k].sum()/tot*100))
