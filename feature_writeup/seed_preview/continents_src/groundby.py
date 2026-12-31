# SPDX-License-Identifier: GPL-3.0-only
# reads finished worlds: height, land and top blocks of badlands and red oasis on seeds 34 to 36
from pangea import *; import pickle,random; from ground_of import block
random.seed(4); N=[n.split(':')[1] for n in K.table()[3]]; F=K.table()[3]
for want in ('badlands','red_oasis'):
	k=N.index(want); ys=[]
	for no in (34,35,36): w,_=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); m=(w['b']==k)&(BD>0)&~low_sea(w['y']); ys.append(w['y'][m])
	y=np.concatenate(ys); print(want,'km2',[round(len(v)*.0025,1) for v in ys],'height mean %.0f, 10/50/90 %s, below 74: %.1f %%'%(y.mean(),np.quantile(y,(.1,.5,.9)).round(),(y<74).mean()*100))
	for a,b in ((62,74),(76,100),(100,140),(140,200)):
		c={}
		for _ in range(1500): q=block(F[k],random.uniform(a,b)).split(':')[-1]; c[q]=c.get(q,0)+1
		print('   y',a,b,{q:round(v/15) for q,v in sorted(c.items(),key=lambda z:-z[1])})
