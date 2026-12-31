# SPDX-License-Identifier: GPL-3.0-only
import numpy as np                              # surface biomes in families, and one color per biome: the family gives the hue, its members differ in lightness and a little in hue
FAMS=[                                         # name, (hue from, to in degrees), chroma, (lightness from, to), members; colors in OKLCH
('Sand',(82,100),.10,(.93,.70),'desert lush_desert desert_oasis desert_canyon desert_spires sandstone_valley'),
('Red sand',(50,66),.165,(.82,.62),'ancient_sands red_oasis badlands'),
('Terracotta',(28,44),.15,(.62,.34),'eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa warped_mesa snowy_badlands'),
('Savanna and scrub',(100,114),.125,(.80,.45),'savanna savanna_plateau savanna_slopes windswept_savanna fractured_savanna ashen_savanna brushland arid_highlands hot_shrubland shrubland steppe'),
('Jungle',(134,146),.21,(.84,.50),'jungle sparse_jungle bamboo_jungle tropical_jungle rocky_jungle jungle_mountains'),
('Forest',(136,150),.12,(.66,.36),'forest dark_forest birch_forest old_growth_birch_forest windswept_forest birch_taiga lush_valley flower_forest'),
('Plains and highlands',(118,130),.13,(.90,.60),'plains sunflower_plains meadow highlands temperate_highlands alpine_highlands forested_highlands yosemite_lowlands blooming_valley blooming_plateau valley_clearing'),
('Taiga and cold land',(172,192),.075,(.74,.42),'taiga old_growth_pine_taiga old_growth_spruce_taiga shield shield_clearing cold_shrubland rocky_shrubland windswept_hills cloud_forest haze_mountain'),
('Swamp',(150,165),.06,(.50,.28),'swamp orchid_swamp mangrove_swamp'),
('Blossom',(345,5),.13,(.86,.60),'sakura_grove sakura_valley'),
('Lavender and amethyst',(292,318),.15,(.78,.42),'lavender_forest lavender_valley moonlight_grove moonlight_valley amethyst_rainforest amethyst_canyon'),
('Rock',(60,80),.012,(.82,.45),'stony_peaks stony_spires jagged_peaks rocky_mountains windswept_spires windswept_gravelly_hills yosemite_cliffs white_cliffs granite_cliffs gravel_desert stony_shore gravel_beach'),
('Volcanic',(5,22),.075,(.60,.24),'yellowstone emerald_peaks scarlet_mountains caldera basalt_cliffs volcanic_peaks volcanic_crater'),
('Beach',(95,100),.05,(.96,.90),'beach snowy_beach'),
('Snowy',(240,280),.018,(.99,.84),'snowy_plains snowy_taiga snowy_slopes grove snowy_maple_forest snowy_shield alpine_grove siberian_taiga siberian_grove wintry_forest wintry_lowlands'),
('Ice',(215,232),.085,(.88,.62),'frozen_peaks frozen_cliffs glacial_chasm ice_spikes ice_marsh'),
('Rare islands',(330,345),.24,(.72,.50),'mushroom_fields mirage_isles alpha_islands alpha_islands_winter skylands_spring skylands_summer skylands_autumn skylands_winter')]
SEA=dict(warm_ocean=(74,170,190),lukewarm_ocean=(66,132,178),deep_lukewarm_ocean=(50,104,146),ocean=(58,98,160),deep_ocean=(42,72,126),cold_ocean=(62,82,144),deep_cold_ocean=(46,60,112),frozen_ocean=(112,122,176),deep_frozen_ocean=(82,90,142))
def rgb(L,C,h):
	a,b=C*np.cos(np.radians(h)),C*np.sin(np.radians(h)); l,m,s=(L+.3963377774*a+.2158037573*b)**3,(L-.1055613458*a-.0638541728*b)**3,(L-.0894841775*a-1.291485548*b)**3; v=np.array((4.0767416621*l-3.3077115913*m+.2309699292*s,-1.2684380046*l+2.6097574011*m-.3413193965*s,-.0041960863*l-.7034186147*m+1.707614701*s)).clip(0,1); return tuple(int(round(x*255)) for x in np.where(v<=.0031308,12.92*v,1.055*v**(1/2.4)-.055))
def colors():
	o={}
	for f,(a,b),c,(l0,l1),m in FAMS:
		m=m.split(); b=b+360 if b<a else b
		for k,n in enumerate(m): u=k/max(1,len(m)-1); o[n]=(f,rgb(l0+(l1-l0)*u,c,a+(b-a)*((k*.618)%1)))
	return o
if __name__=='__main__':
	import pickle,sys; NM=pickle.load(open(sys.argv[1],'rb'))[0]; o=colors(); print('no family:',[n for n in NM if n.split(':')[1] not in o and n.split(':')[1] not in SEA and 'cave' not in n]); print('not a biome:',[n for n in o if not any(q.endswith(':'+n) for q in NM)]); print('double colors:',len(o)-len({v[1] for v in o.values()}),len(o))
