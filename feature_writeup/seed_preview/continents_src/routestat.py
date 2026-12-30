# SPDX-License-Identifier: GPL-3.0-only
from routepic import *
from collections import Counter
if __name__=='__main__':
    pickd,R=pickle.load(open(D+'route.pkl','rb')); T=[0]*4; K1=Counter()
    for s,r in zip(pickd,R):
        inn=lambda q: (q[:,0]>=MG)&(q[:,0]<MG+20000)&(q[:,1]>=MG)&(q[:,1]<MG+20000); i0=int(MG/STEP); i1=i0+400; land=r['land'][i0:i1,i0:i1].sum()*.0025; ln=0; hi=0; w=0
        for p,k in r['rivers']:
            c=curve(p,r['bend']); q=inn(c[:-1]); l=np.hypot(*np.diff(c,axis=0).T)*q; ln+=l.sum()/1e3; i=np.clip((c[:-1]/STEP).astype(int),0,639); h=r['y'][i[:,0],i[:,1]]; lk=r['lake'][i[:,0],i[:,1]]; hi+=(l*(h>100)*~lk).sum()/1e3; w+=(l*(h>140)*~lk).sum()/1e3
            if q.any(): K1[k]+=1
        L=label(r['lake'][i0:i1,i0:i1]); a=np.bincount(L.ravel())[1:]*.0025; pd=sum(i0<=x[0]<i1 and i0<=x[1]<i1 for x in r['ponds']); print('land %.0f km2, rivers %.0f km = %.2f per km2, over 100: %.0f%%, over 140: %.0f%%; lakes %d, median %.3f largest %.2f km2, %.1f%% of land; ponds %d'%(land,ln,ln/land,hi/ln*100,w/ln*100,(a>0).sum(),np.median(a[a>0]),a.max(),a.sum()/land*100,pd)); T=[t+v for t,v in zip(T,(land,ln,(a>0).sum(),pd))]
    print('all',T,'%.2f'%(T[1]/T[0]),K1)
    z=np.load(D+'feat.npz'); r=z['r']; e=z['e']; y=z['y']; ld=(z['c']>-.12); g=r
    for _ in range(5): g=blur(g)
    cr=(g[:,:-1]*g[:,1:]<0)[:-1]&ld[:-1,:-1]; cz=(g[:-1]*g[1:]<0)[:,:-1]&ld[:-1,:-1]; wet=(y<64)[:-1,:-1]; f=lambda m: (m.sum())*10/1000*np.pi/4; print('today, seed 9 part: river line %.2f km per km2 land, open water %.2f; and underground'%((f(cr)+f(cz))/(ld.sum()*1e-4),(f(cr&wet)+f(cz&wet))/(ld.sum()*1e-4)))
