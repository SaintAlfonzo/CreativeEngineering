# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle            # ocean biomes of the skirt (outer 1,000 blocks in the border) by climate band
for no in map(int,sys.argv[1:]):
	w=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb'))[0]; y,b,sea,x=sea_of(w); N=K.table()[3]; c=np.digitize(w['tq'],(-.45,-.15,.2,.55))
	for nm,m in (('outer 250',(BD>0)&(BD<=250)),('250 to 1,000',(BD>250)&(BD<=1000))):
		for k,t in enumerate(('frozen','cold','temperate','warm','hot')): v,q=np.unique(b[m&sea&(c==k)],return_counts=True); print(no,nm,t,{N[i].split(':')[1]:f'{a/q.sum()*100:.0f} %' for i,a in sorted(zip(v,q),key=lambda z:-z[1])})
	h=c==4; S=(BD>0)&(BD<=250)&sea&h; so=(B.HZ-XZ)[:,None]<=250; e=(B.HX-np.abs(XZ))[None]<=250
	for nm,m in (('south edge, 1,000 from the corners',S&so&((B.HX-np.abs(XZ))[None]>1000)),('west and east edge, 1,000 from the corners',S&e&((B.HZ-XZ)[:,None]>1000))): v,q=np.unique(b[m],return_counts=True); print(no,'hot',nm,{N[i].split(':')[1]:f'{a/q.sum()*100:.0f} %' for i,a in zip(v,q)},'floor about %.0f'%np.median(y[m]))
