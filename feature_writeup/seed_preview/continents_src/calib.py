# SPDX-License-Identifier: GPL-3.0-only
from route import *; from sea import depth,DEEP
SHARE=.47                                      # wanted share of deep ocean biomes in all ocean biomes (CNT-27)
def q(s):                                      # distance to land of the sea cells inside the border, and which of them have a deep kind (warm ocean has none)
	y,b=ground_maps(s,.68); sea,d=depth(y,s); c=slice(120,520); N=np.array(K.table()[3]); oc=(np.char.find(N[b],'ocean')>=0)[c,c]&sea[c,c]; return d[c,c][oc],(N[b]!='minecraft:warm_ocean')[c,c][oc]
if __name__=='__main__':
	SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; A=[int(v) for v in open(D+'seeds_new4.txt').read().split()]+[SD[i] for i in (8,5,0,12)]
	with Pool(4) as P: R=P.map(q,A)
	f=lambda x: [float(((d>=x)&k).mean()*100) for d,k in R]; g=lambda x: np.concatenate([(d>=x)&k for d,k in R]).mean()
	print('warm ocean %.0f %% of the ocean biomes; now (%.0f blocks): deep %.0f %%, inner part %.0f %%'%(100-np.concatenate([k for _,k in R]).mean()*100,DEEP,g(DEEP)*100,np.concatenate([d>=DEEP for d,_ in R]).mean()*100))
	lo,hi=0.,1500.
	for _ in range(40): x=(lo+hi)/2; lo,hi=(x,hi) if g(x)>SHARE else (lo,x)
	for p in (.45,.47,.50): a=[v for v in np.arange(100,700,1.) if g(v)>=p]; print('%.0f %%: %.0f blocks, by seed %s, inner part %.0f %%'%(p*100,a[-1],[round(v) for v in f(a[-1])],np.concatenate([d>=a[-1] for d,_ in R]).mean()*100))
	if 'write' in __import__('sys').argv: s=open(H+'/sea.py').read(); i=s.index('DEEP='); j=s.index(' ',i); open(H+'/sea.py','w').write(s[:i]+'DEEP=%.0f.'%x+s[j:]); print('written %.0f'%x)
