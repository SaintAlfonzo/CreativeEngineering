# SPDX-License-Identifier: GPL-3.0-only
import csv,pickle,sys,numpy as np; from heightchart import FAM,color      # proposed families and subgroups of the land biomes, with what finished worlds show today: python3 groups.py needs.pkl out.csv
G={
'Sand':{'all':'desert lush_desert desert_canyon desert_oasis desert_spires sandstone_valley'},'Red sand':{'all':'badlands red_oasis ancient_sands'},'Terracotta':{'all':'eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa'},
'Savanna':{'low':'savanna brushland shrubland hot_shrubland arid_highlands','high':'savanna_plateau savanna_slopes fractured_savanna windswept_savanna ashen_savanna'},
'Jungle':{'low':'jungle sparse_jungle bamboo_jungle tropical_jungle amethyst_rainforest amethyst_canyon','high':'rocky_jungle jungle_mountains'},
'Forest':{'broadleaf':'forest birch_forest old_growth_birch_forest dark_forest lush_valley','conifer':'taiga old_growth_pine_taiga old_growth_spruce_taiga birch_taiga','high':'forested_highlands windswept_forest cloud_forest haze_mountain'},
'Plains':{'low':'plains steppe yosemite_lowlands rocky_shrubland','high':'highlands temperate_highlands alpine_highlands meadow shield'},
'Flower':{'open':'sunflower_plains blooming_valley blooming_plateau lavender_valley moonlight_valley sakura_valley','wooded':'flower_forest sakura_grove lavender_forest moonlight_grove'},
'Swamp':{'all':'swamp orchid_swamp mangrove_swamp'},
'Rock':{'stone':'stony_peaks jagged_peaks scarlet_mountains emerald_peaks rocky_mountains stony_spires yosemite_cliffs white_cliffs granite_cliffs windswept_hills windswept_spires','gravel':'gravel_desert windswept_gravelly_hills'},
'Snowy':{'forest':'snowy_taiga siberian_taiga wintry_forest grove snowy_maple_forest siberian_grove alpine_grove','flat':'snowy_plains wintry_lowlands cold_shrubland snowy_shield'},
'Ice':{'flat':'ice_marsh ice_spikes','extreme':'frozen_peaks frozen_cliffs glacial_chasm snowy_slopes snowy_badlands'},
'Volcanic':{'special':'volcanic_peaks volcanic_crater basalt_cliffs yellowstone caldera'},
'Rare island':{'special':'mushroom_fields mirage_isles warped_mesa skylands_spring skylands_summer skylands_autumn skylands_winter'},
'Coast':{'all':'beach snowy_beach gravel_beach stony_shore'},'Clearing':{'all':'shield_clearing valley_clearing'}}
HX={n:'#%02x%02x%02x'%color(c,k,len(s)) for f,c,s in FAM for k,m in enumerate(s.values()) for n in m.split()}
NM,b,Y,D,own=pickle.load(open(sys.argv[1],'rb')); NB=['frozen','cold','temperate','warm','hot']; tot=b.sum(); bt=b.sum(0); n_=0
with open(sys.argv[2],'w',newline='',encoding='utf-8') as f:
	c=csv.writer(f,lineterminator='\n'); c.writerow(['biome','family','subgroup','own_bands','pct_of_land_now','average_height_now','pct_outside_own_bands_now','map_color'])
	for g,s in G.items():
		for u,m in s.items():
			for n in m.split(): k=NM.index(n); v=b[k]; o=np.array(own[n]); n_+=1; c.writerow([n,g,u,' '.join(q for q,z in zip(NB,o) if z),'%.2f'%(v.sum()/tot*100),'%.0f'%Y[n].mean() if n in Y and v.sum()*.0025>.02 else '','%.0f'%((v*~o).sum()/v.sum()*100) if v.sum()*.0025>.02 else '',HX[n]])
print(n_,'biomes; band share of land',(bt/tot*100).round(1))
for g,s in G.items():
	v=sum(b[NM.index(n)] for m in s.values() for n in m.split()); print('%-12s'%g,'total %.1f'%(v.sum()/tot*100),' '.join('%s %.0f'%(q,x) for q,x in zip(NB,v/bt*100) if x>=.5))
