# SPDX-License-Identifier: GPL-3.0-only
from heightchart import FAM,color; from families import rgb,SEA      # one color per biome: a subgroup has its shade of the family, its members lie close around it
import colorsys
MOVE={'scarlet_mountains':('Rock','stone'),'emerald_peaks':('Rock','stone'),'amethyst_rainforest':('Jungle','flower'),'amethyst_canyon':('Jungle','flower'),'badlands':('Terracotta','all'),'snowy_shield':('Snowy','mountain'),'siberian_grove':('Snowy','mountain'),'alpine_grove':('Snowy','mountain'),'snowy_maple_forest':('Snowy','mountain')}
def fams():
	o=[]
	for f,c,s in FAM:
		t={u:[n for n in m.split() if MOVE.get(n,(f,u))==(f,u)] for u,m in s.items()}
		for n,(g,u) in MOVE.items():
			if g==f: t.setdefault(u,[]); t[u]+=[n] if n not in t[u] else []
		o.append((f,c,t))
	return o
def colors():                                  # name -> (family, subgroup, color)
	o={}
	for f,c,s in fams():
		L,C,h=c; k_=len(s); st=[0] if k_==1 else [-.085,.085] if k_==2 else [-.12,.0,.12]
		for k,(u,m) in enumerate(s.items()):
			for i,n in enumerate(m): v=(i/(len(m)-1)-.5) if len(m)>1 else 0; o[n]=(f,u,rgb(float(min(.95,max(.22,L+st[k]+v*(.16 if k_==1 else .10)))),C*(1-.15*(i%2)),h+(6 if i%2 else -6)+(k-(k_-1)/2)*8))
	return o
if __name__=='__main__': c=colors(); print(len(c),len({v[2] for v in c.values()}))
