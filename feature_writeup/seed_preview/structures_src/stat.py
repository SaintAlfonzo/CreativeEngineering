# SPDX-License-Identifier: GPL-3.0-only
import pickle,sys,numpy as np
from collections import defaultdict
d=pickle.load(open(sys.argv[1],'rb')); C=d['count']; n=len(C)
print('group: mean per world, min..max; dropped by peaceful radius',np.mean([c[3] for c in C]))
for g in d['sets']: v=[c[2][g] for c in C]; print(f'{g:22s} {np.mean(v):7.1f} {min(v)}..{max(v)}')
R=[]
for g,ids in d['sets'].items():
	for i in ids: v=np.array([c[1][(g,i)] for c in C]); R.append((v.mean(),(v==0).mean(),g,i))
R.sort(); print(len(R),'members; mean 0:',sum(r[0]==0 for r in R),'| mean<1:',sum(0<r[0]<1 for r in R),'| 1-3:',sum(1<=r[0]<3 for r in R),'| 3-10:',sum(3<=r[0]<10 for r in R),'| 10-50:',sum(10<=r[0]<50 for r in R),'| 50+:',sum(r[0]>=50 for r in R))
print('missing per world: mean %.1f, best %d'%(np.mean([sum(c[1][(r[2],r[3])]==0 for r in R if r[0]>0) for c in C]),min(sum(c[1][(r[2],r[3])]==0 for r in R if r[0]>0) for c in C)))
for r in R:
	if r[0]<3: print('%.2f absent %.0f%% %s %s'%(r[0],r[1]*100,r[2],r[3]))
print('top'); 
for r in R[::-1][:22]: print('%.0f %s %s'%(r[0],r[2],r[3]))
# distances, from the first roll of each map
for no,o in d['first'].items():
	P=defaultdict(list)
	for a in o: P[a[0]].append((a[3],a[4]))
	for g in ('settlements','pillager_settlements','remote','ruins'):
		p=np.array(P[g],float); D=np.hypot(*(p[:,None]-p[None]).transpose(2,0,1)); np.fill_diagonal(D,1e9); nn=D.min(1); print(no,g,len(p),'nearest same group median %.0f, 10%% %.0f, 90%% %.0f; nearest to 0,0 %.0f'%(np.median(nn),*np.percentile(nn,(10,90)),np.hypot(*p.T).min()))
	z=np.load(sys.argv[2]+f'/seed_{no}.npz'); s=np.array(P['settlements'],float); yy,xx=np.mgrid[0:2000:20,0:800:20]; land=~z['sea'][yy,xx]; q=np.c_[xx.ravel()*20-8000,yy.ravel()*20-20000][land.ravel()].astype(float); m=np.array([np.hypot(*(s-v).T).min() for v in q]); print(no,'land > 1500 from any settlement %.0f%%, > 3000 %.0f%%'%((m>1500).mean()*100,(m>3000).mean()*100),'land share %.0f%%'%(100-z['sea'].mean()*100))
