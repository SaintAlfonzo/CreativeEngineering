# SPDX-License-Identifier: GPL-3.0-only
import csv,pickle,sys,numpy as np; from families import colors      # joins survey runs into one table: python3 surveycsv.py out.csv a.pkl b.pkl ...
FC=colors(); R=sum((pickle.load(open(f,'rb')) for f in sys.argv[2:]),[]); NB=['frozen','cold','temperate','warm','hot']; pc=lambda r,n: 100*r[2][n]['km2']/r[1]
with open(sys.argv[1],'w',newline='',encoding='utf-8') as f:
	c=csv.writer(f,lineterminator='\n'); c.writerow(['biome','family','mean_pct','min_pct','max_pct','seeds_with_a_patch_of_200x200','largest_patch_km2','bands_pct']+[f'seed_{r[0]}_pct' for r in R])
	for n in sorted(FC,key=lambda n: -np.mean([pc(r,n) for r in R])):
		p=[pc(r,n) for r in R]; b=sum(r[2][n]['bands'] for r in R); c.writerow([n,FC[n][0],'%.2f'%np.mean(p),'%.2f'%min(p),'%.2f'%max(p),sum(r[2][n]['big']>=.04 for r in R),'%.2f'%max(r[2][n]['big'] for r in R),' '.join(f'{k} {v/b.sum()*100:.0f}' for k,v in zip(NB,b) if b.sum() and v/b.sum()>.02)]+['%.2f'%v for v in p])
print(len(FC),'biomes;',[(r[0],sum(r[2][n]['big']>=.04 for n in FC)) for r in R])
