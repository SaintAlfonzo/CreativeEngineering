# SPDX-License-Identifier: GPL-3.0-only
import sys,csv,pickle,numpy as np; from heightchart import FAM      # expected share and height of every land biome after the tweaks (an estimate, no map): python3 targets.py needs.pkl bandy.pkl out.csv
BN=['frozen','cold','temperate','warm','hot']; ONLY=dict(scarlet_mountains='FC',emerald_peaks='FC',yellowstone='C',caldera='C',basalt_cliffs='W',volcanic_peaks='W',volcanic_crater='W',shield_clearing='C',valley_clearing='T',savanna_badlands='H',white_mesa='H',frozen_peaks='FCT',snowy_badlands='F',wintry_forest='F',wintry_lowlands='F',lavender_forest='C',siberian_taiga='F',cold_shrubland='F',windswept_savanna='W',fractured_savanna='W',jungle_mountains='W',amethyst_rainforest='W',granite_cliffs='WH',rocky_shrubland='C',haze_mountain='TW',windswept_forest='CT',sakura_valley='T',stony_shore='T',snowy_slopes='FC',grove='FC',alpine_grove='F')
FIX=dict(siberian_taiga=2,lavender_forest=1.5,lush_desert=2.5,snowy_badlands=.3,wintry_forest=.8,yellowstone=.9,caldera=.1,scarlet_mountains=.4,emerald_peaks=.2,basalt_cliffs=.45,volcanic_peaks=.12,volcanic_crater=.05,shield_clearing=.31,valley_clearing=.35)      # % of all land
SHARE=[dict(Snowy=60,Ice=25,Rock=5,Coast=4),dict(Forest=33,Plains=22,Rock=15,Flower=12,Swamp=5,Ice=2,Snowy=3.5,Coast=3),dict(Forest=40,Plains=23,Flower=15,Rock=8,Swamp=5,Ice=3,Coast=6),dict(Jungle=37,Savanna=37,Rock=8,Swamp=6,Coast=8),{'Sand':49,'Red sand':24,'Terracotta':24,'Rock':2,'Coast':1}]
PEAK='volcanic_peaks scarlet_mountains emerald_peaks stony_peaks jagged_peaks rocky_mountains frozen_peaks painted_mountains caldera'.split(); HIGH='volcanic_crater yellowstone basalt_cliffs white_cliffs granite_cliffs yosemite_cliffs stony_spires windswept_hills windswept_spires windswept_gravelly_hills frozen_cliffs snowy_slopes grove alpine_grove siberian_grove snowy_maple_forest snowy_shield meadow stony_shore birch_taiga'.split()
FA={n:(f,u) for f,_,s in FAM for u,m in s.items() for n in m.split()}
def place(p,f,u,n): return .95 if n in PEAK else .74 if n in HIGH or u=='high' and n not in ('shield','temperate_highlands','highlands','alpine_highlands','forested_highlands') else .62 if u=='high' else .22 if f in('Coast','Swamp') else .40
def run(needs,bandy):
	NM,b,Y,_,own=pickle.load(open(needs,'rb')); BY,BE=pickle.load(open(bandy,'rb')); r=np.random.default_rng(5); tot=b.sum(); bt=b.sum(0)/tot*100; out={}
	for q in range(5):
		y,e=BY[q],BE[q]; M=60000; low=y[e>=-.38]; mt=y[e<-.38]
		if q<2: H=np.r_[r.choice(mt,M//4),r.choice(low,M-M//4)+30*(r.random(M-M//4)<.35)]      # high north: mountains 25 % of the land, about a third of the rest 30 blocks higher
		else: H=r.choice(y,M)
		H=np.sort(H); W={}
		for n,(f,u) in FA.items():
			if f=='Rare island': continue
			k=NM.index(n)
			if 'FCTWH'[q] not in ONLY.get(n,''.join('FCTWH'[j] for j in range(5) if own[n][j])): continue
			if n in FIX: W[n]=-FIX[n]/bt[q]*100/len(ONLY.get(n,'x')); continue
			W[n]=np.clip(b[k,q]/b[:,q].sum()*100,1.,99)
		for f in {FA[n][0] for n in W}:
			m=[n for n in W if FA[n][0]==f and W[n]>0]; left=SHARE[q].get(f,0)+sum(W[n] for n in W if FA[n][0]==f and W[n]<0); s=sum(W[n] for n in m)
			for n in m: W[n]=W[n]/s*max(left,.3*len(m)) if f in SHARE[q] else 0
		W={n:abs(v) for n,v in W.items() if v}; s=sum(W.values()); names=list(W); c=r.choice(len(names),M,p=[W[n]/s for n in names]); rank=np.searchsorted(np.sort(y),[Y[n].mean() if n in Y else np.median(y) for n in names])/len(y); base=np.array([rank[i] if q==4 else place(rank[i],*FA[n],n) for i,n in enumerate(names)])+.12*(rank-.5); key=base[c]+r.normal(0,.17,M); a=np.argsort(key,kind='stable')
		for i,n in enumerate(names):
			h=H[c[a]==i]
			if n in('badlands','eroded_badlands','wooded_badlands'): h=np.where(h>90,62+(h-62)*1.5,h)      # taller terracotta
			out[n,q]=(W[n]/s*bt[q],h)
	return NM,b,Y,out,bt
if __name__=='__main__':
	NM,b,Y,out,bt=run(*sys.argv[1:3]); tot=b.sum(); pickle.dump({k:(v[0],np.quantile(v[1],np.linspace(0,1,201)),v[1].mean()) for k,v in out.items()},open(sys.argv[3].replace('.csv','.pkl'),'wb'))
	with open(sys.argv[3],'w',newline='',encoding='utf-8') as f:
		c=csv.writer(f,lineterminator='\n'); c.writerow(['band','family','subgroup','biome','height_now','height_expected','pct_of_land_now','pct_of_land_target'])
		for q in (4,3,2,1,0):
			for n in sorted((n for n,k in out if k==q),key=lambda n:(list(dict.fromkeys(FA[m][0] for m in FA)).index(FA[n][0]),FA[n][1],-out[n,q][1].mean())): v=out[n,q]; k=NM.index(n); c.writerow([BN[q],*FA[n],n,'%.0f'%Y[n].mean() if n in Y and len(Y[n])>=20 else '','%.0f'%v[1].mean(),'%.2f'%(b[k,q]/tot*100),'%.2f'%v[0]])
	T={}
	for (n,q),v in out.items(): T[n]=T.get(n,0)+v[0]
	print('under .15:',[(n,round(v,2)) for n,v in T.items() if v<.15],'over 2.5:',[(n,round(v,1)) for n,v in T.items() if v>2.5]); print('all',round(sum(T.values()),1))
