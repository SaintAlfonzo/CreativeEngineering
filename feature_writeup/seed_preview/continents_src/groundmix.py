# SPDX-License-Identifier: GPL-3.0-only
import sys,numpy as np; from targets import run      # expected top blocks of the sand, red sand and terracotta biomes with the new rules
_,_,_,out,bt=run(*sys.argv[1:3])
def mix(red):
	S=dict(sand=0,red=0,terracotta=0,other=0); w={n:v[0] for (n,q),v in out.items() if q==4}
	fam={'red':'badlands red_oasis ancient_sands'.split(),'terra':'eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa'.split()}; tr=sum(w[n] for n in fam['red']); tt=sum(w[n] for n in fam['terra'])
	for n,s in w.items():
		if n in fam['red']: s=s*red*(tr+tt)/tr
		elif n in fam['terra']: s=s*(1-red)*(tr+tt)/tt
		h=out[n,4][1]
		if n=='red_oasis': S['red']+=s
		elif n=='ancient_sands': S['red']+=s/2; S['sand']+=s/2
		elif n=='badlands': S['red']+=s*(h<90).mean(); S['terracotta']+=s*(h>=90).mean()
		elif n=='lush_desert': S['sand']+=s*.61; S['other']+=s*.39
		elif n=='bryce_canyon': S['red']+=s*.18; S['terracotta']+=s*.46; S['other']+=s*.36
		elif n=='wooded_badlands': S['terracotta']+=s*.03; S['other']+=s*.97
		elif n in fam['terra']: S['terracotta']+=s
		elif n in ('desert','desert_canyon','desert_oasis','desert_spires','sandstone_valley'): S['sand']+=s
		else: S['other']+=s
	t=sum(S.values()); return {k:round(v/t*100) for k,v in S.items()}
for r in (.5,.6,.7): print('red sand biomes %.0f %% of the two families:'%(r*100),mix(r))
h=out['badlands',4][1]; print('badlands: below 90 %.0f %%, mean %.0f, terracotta part %.0f'%((h<90).mean()*100,h.mean(),h[h>=90].mean()))
# badlands counted as terracotta: 50 % sand biomes, 25 red (oasis two thirds, ancient sands one third), 25 terracotta with badlands by their present sizes
w={n:v[0] for (n,q),v in out.items() if q==4}; T='badlands eroded_badlands bryce_canyon painted_mountains wooded_badlands savanna_badlands white_mesa'.split(); s=sum(w[n] for n in T); b=(h<90).mean(); red=25*(2/3+1/6)+25/s*(w['badlands']*b+w['bryce_canyon']*.18); ter=25/s*(w['badlands']*(1-b)+w['bryce_canyon']*.46+w['wooded_badlands']*.03+sum(w[n] for n in ('eroded_badlands','painted_mountains','savanna_badlands','white_mesa'))); print('badlands as terracotta: red %.0f terracotta %.0f'%(red,ter))
