# SPDX-License-Identifier: GPL-3.0-only
import sys,pickle,numpy as np; from PIL import Image,ImageDraw,ImageFont; from families import rgb      # average height of every land biome by family: python3 heightchart.py needs.pkl out.png
# family: mark color (lightness, chroma, hue), then subgroups; every subgroup steps the same hue, so it is close within and clearly apart between
FAM=[('Volcanic',(.45,.13,22),{'peaks':'volcanic_peaks scarlet_mountains emerald_peaks caldera volcanic_crater','other':'basalt_cliffs yellowstone'}),
('Rock',(.52,.02,70),{'stone':'stony_peaks jagged_peaks rocky_mountains stony_spires yosemite_cliffs white_cliffs granite_cliffs windswept_hills windswept_spires','gravel':'gravel_desert windswept_gravelly_hills'}),
('Ice',(.62,.12,222),{'extreme':'frozen_peaks frozen_cliffs glacial_chasm snowy_slopes snowy_badlands','flat':'ice_marsh ice_spikes'}),
('Snowy',(.70,.09,285),{'forest':'snowy_taiga siberian_taiga wintry_forest grove snowy_maple_forest siberian_grove alpine_grove','flat':'snowy_plains wintry_lowlands cold_shrubland snowy_shield'}),
('Terracotta',(.50,.15,34),{'all':'eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa'}),
('Red sand',(.68,.17,55),{'all':'badlands red_oasis ancient_sands'}),
('Sand',(.80,.12,88),{'all':'desert lush_desert desert_canyon desert_oasis desert_spires sandstone_valley'}),
('Savanna',(.62,.12,106),{'high':'savanna_plateau savanna_slopes fractured_savanna windswept_savanna ashen_savanna','low':'savanna brushland shrubland hot_shrubland arid_highlands'}),
('Jungle',(.66,.21,142),{'high':'rocky_jungle jungle_mountains','low':'jungle sparse_jungle bamboo_jungle tropical_jungle amethyst_rainforest amethyst_canyon'}),
('Forest',(.48,.12,150),{'high':'forested_highlands windswept_forest cloud_forest haze_mountain','broadleaf':'forest birch_forest old_growth_birch_forest dark_forest lush_valley','conifer':'taiga old_growth_pine_taiga old_growth_spruce_taiga birch_taiga'}),
('Plains',(.75,.16,124),{'high':'highlands temperate_highlands alpine_highlands meadow shield','low':'plains steppe yosemite_lowlands rocky_shrubland'}),
('Flower',(.62,.18,330),{'wooded':'flower_forest sakura_grove lavender_forest moonlight_grove','open':'sunflower_plains blooming_valley blooming_plateau lavender_valley moonlight_valley sakura_valley'}),
('Swamp',(.42,.06,185),{'all':'swamp orchid_swamp mangrove_swamp'}),
('Coast',(.80,.05,95),{'all':'beach snowy_beach gravel_beach stony_shore'}),
('Rare island',(.55,.24,345),{'all':'mushroom_fields mirage_isles warped_mesa skylands_spring skylands_summer skylands_autumn skylands_winter'}),
('Clearing',(.60,.03,130),{'all':'shield_clearing valley_clearing'})]
def color(c,k,n): L,C,h=c; return rgb(float(np.clip(L+(0 if n==1 else (-.09,.09)[k] if n==2 else (-.12,0,.12)[k]),.3,.88)),C,h)
if __name__=='__main__':
	NM,b,Y,_,_=pickle.load(open(sys.argv[1],'rb')); km={n:len(v)*.0025 for n,v in Y.items() if 'skylands' not in n}; F=lambda s,k=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if k else ''),s)
	INK,INK2,GR=(25,25,25),(95,95,95),(228,228,228); R=[]; none=[]
	for f,c,s in FAM:
		r=[(n,u,color(c,k,len(s)),Y[n]) for k,(u,m) in enumerate(s.items()) for n in m.split() if km.get(n,0)>=.05]; none+=[n for m in s.values() for n in m.split() if km.get(n,0)<.05]
		if r: R.append((f,sorted(r,key=lambda v:(list(s).index(v[1]),-v[3].mean())),len(s)))
	R.sort(key=lambda v:-np.mean([q[3].mean() for q in v[1]])); rh,hh=27,50; X0,X1=520,1470; top=250; H=top+sum(hh+rh*len(r) for _,r,_ in R)+110; im=Image.new('RGB',(1640,H*1),(255,255,255)); d=ImageDraw.Draw(im); x=lambda v: X0+(v-60)/(220-60)*(X1-X0)
	d.text((40,30),'Average height of the land biomes, by family',font=F(38,True),fill=INK); d.text((40,88),'Seeds 34, 35 and 36. Dot: average height (y) of the ground. Line: the middle 80 % of the land of that biome.',font=F(21),fill=INK2); d.text((40,118),'Families from high to low; inside a family the subgroups have their own shade. The preview knows no overhangs or jagged ground.',font=F(21),fill=INK2)
	bot=H-90
	for v in range(80,221,20): d.line((x(v),top-20,x(v),bot),fill=GR,width=1); t=f'y {v}'; d.text((x(v)-d.textlength(t,font=F(19))/2,top-50),t,font=F(19),fill=INK2)
	d.line((x(62),top-20,x(62),bot),fill=(120,150,190),width=2); d.text((x(62)-30,top-50),'sea 62',font=F(19),fill=(70,100,150)); d.text((X1+68,top-50),'average',font=F(19),fill=INK2); y=top-10
	for f,r,ns in R:
		y+=hh-34; d.text((40,y),f,font=F(24,True),fill=INK); a=np.mean([q[3].mean() for q in r]); d.line((40,y+32,1600,y+32),fill=(205,205,205),width=1); y+=34; last=None
		for n,u,c,v in r:
			m=y+rh/2; nm=n.replace('_',' '); d.text((64,y+2),nm,font=F(19),fill=INK)
			if ns>1 and u!=last: d.text((X0-40-d.textlength(u,font=F(17)),y+4),u,font=F(17),fill=INK2)
			last=u; lo,hi=np.quantile(v,(.1,.9)); d.rounded_rectangle((x(lo),m-3,x(hi),m+3),3,fill=c); p=x(v.mean()); d.ellipse((p-9,m-9,p+9,m+9),fill=(255,255,255)); d.ellipse((p-7,m-7,p+7,m+7),fill=c,outline=(70,70,70)); t='%.0f'%v.mean(); d.text((X1+130-d.textlength(t,font=F(19)),y+2),t,font=F(19),fill=INK); y+=rh
	t='Too little or no land to measure: '+', '.join(n.replace('_',' ') for n in none)+'.'; w=''; yy=bot+18
	for q in t.split(' '):
		if d.textlength(w+q,font=F(19))>1540: d.text((40,yy),w,font=F(19),fill=INK2); yy+=27; w=''
		w+=q+' '
	d.text((40,yy),w,font=F(19),fill=INK2); im.save(sys.argv[2],optimize=True); print(im.size,len(none),[(f,round(np.mean([q[3].mean() for q in r]))) for f,r,_ in R]); print(','.join('#%02x%02x%02x'%color(c,0,1) for f,c,s in FAM[:13]))
