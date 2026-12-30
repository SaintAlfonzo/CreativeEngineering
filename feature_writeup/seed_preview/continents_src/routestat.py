# SPDX-License-Identifier: GPL-3.0-only
from routepic import *
from collections import Counter
if __name__=='__main__':
    pickd,R,*_=pickle.load(open(D+(sys.argv[1] if len(sys.argv)>1 else 'route.pkl'),'rb')); T=[0]*4; K1=Counter()
    for s,r in zip(pickd,R):
        inn=lambda q: (q[:,0]>=MG)&(q[:,0]<MG+20000)&(q[:,1]>=MG)&(q[:,1]<MG+20000); i0=int(MG/STEP); i1=i0+400; land=r['land'][i0:i1,i0:i1].sum()*.0025; ln=0; hi=0; w=0
        for (p,k),c in zip(r['rivers'],r['curves']):
            q=inn(c[:-1]); l=np.hypot(*np.diff(c,axis=0).T)*q; ln+=l.sum()/1e3; i=np.clip((c[:-1]/STEP).astype(int),0,639); h=r['y'][i[:,0],i[:,1]]; lk=r['lake'][i[:,0],i[:,1]]; hi+=(l*(h>100)*~lk).sum()/1e3; w+=(l*(h>110)*~lk).sum()/1e3
            if q.any(): K1[k]+=1
        L=label(r['lake'][i0:i1,i0:i1]); a=np.bincount(L.ravel())[1:]*.0025; pd=sum(i0<=x[0]<i1 and i0<=x[1]<i1 for x in r['ponds']); print('land %.0f km2, rivers %.0f km = %.2f per km2, over 100: %.0f%%, over 110: %.0f%%; lakes %d, median %.3f largest %.2f km2, %.1f%% of land; ponds %d'%(land,ln,ln/land,hi/ln*100,w/ln*100,(a>0).sum(),np.median(a[a>0]),a.max(),a.sum()/land*100,pd)); T=[t+v for t,v in zip(T,(land,ln,(a>0).sum(),pd))]
    for s,r in zip(pickd,R):                   # rules: no sea in the middle of a river, none along the coast, none on small land
        sea=r['sea']; n=len(sea); ds=np.full((n,n),2000.)
        for q in (1000,700,500,300,200,100): ds[reach(sea,q)]=q
        G=label(r['land']); ar=np.bincount(G.ravel())*(STEP/1000)**2; mid=0; co=0; to=0; sm=0
        for (p,k),c in zip(r['rivers'],r['curves']):
            i=np.clip((c/STEP).astype(int),0,n-1); w=sea[i[:,0],i[:,1]]; mid+=w[20:-20].any(); u=ds[i[:,0],i[:,1]][50:-50]; co+=(u<=200).sum(); to+=len(c); g=G[i[len(c)//2][0],i[len(c)//2][1]]; sm+=g>0 and ar[g]<9
        oth=[]
        for g,((p,k),c) in enumerate(zip(r['rivers'],r['curves'])):
            if k.endswith('dry'): oth.append(min(np.hypot(*(np.concatenate([(np.argwhere(r['lake'])+.5)*STEP]+[q for h,q in enumerate(r['curves']) if h!=g])-c[-1]).T).min(),np.hypot(*(np.array([(v[0]+.5,v[1]+.5) for v in r['ponds']])*STEP-c[-1]).T).min()))
        print('dry ends %d, nearest other water %.0f blocks'%(len(oth),min(oth,default=0)),end='; ')
        print('sea in the middle %d of %d; within 200 of the coast apart from the ends %.1f%%; on land under 9 km2: %d'%(mid,len(r['curves']),co/to*100,sm))
    print('all',T,'%.2f'%(T[1]/T[0]),K1)
    z=np.load(D+'feat.npz'); r=z['r']; e=z['e']; y=z['y']; ld=(z['c']>-.12); g=r
    for _ in range(5): g=blur(g)
    cr=(g[:,:-1]*g[:,1:]<0)[:-1]&ld[:-1,:-1]; cz=(g[:-1]*g[1:]<0)[:,:-1]&ld[:-1,:-1]; wet=(y<64)[:-1,:-1]; f=lambda m: (m.sum())*10/1000*np.pi/4; print('today, seed 9 part: river line %.2f km per km2 land, open water %.2f; and underground'%((f(cr)+f(cz))/(ld.sum()*1e-4),(f(cr&wet)+f(cz&wet))/(ld.sum()*1e-4)))

    for nm,f in (('before','route_before.pkl'),('now',sys.argv[1] if len(sys.argv)>1 else 'route.pkl')):      # how close rivers come to each other away from where they join, and crossings
        pk,Q,*_=pickle.load(open(D+f,'rb')); t=[0,0,0,0]
        for r in Q:
            C=r['curves']
            for k,c in enumerate(C):
                if k==0: continue
                kd=r['rivers'][k][1]; q=c[50:] if kd.startswith('arm') else c; q=q[:-50] if kd.endswith('river') else q; t[2]+=len(c)
                if not len(q): continue
                li=np.clip((q/STEP).astype(int),0,639); q=q[~r['lake'][li[:,0],li[:,1]]]; O=np.concatenate([x for x in C[:k]]); m=np.array([np.hypot(*(O-v).T).min() for v in q[::3]]) if len(q) else np.array([999]); t[0]+=(m<150).sum()*3; t[1]+=(m<320).sum()*3; t[3]+=(m<20).any()
        print(nm,'river length within 150 / 320 blocks of another river away from the joins: %.1f%% / %.1f%%; rivers that cross another: %d'%(t[0]/t[2]*100,t[1]/t[2]*100,t[3]))
    for nm,f in (('before','route_before.pkl'),('now',sys.argv[1] if len(sys.argv)>1 else 'route.pkl')):
        pk,Q,*_=pickle.load(open(D+f,'rb')); a=np.zeros(6)
        for r in Q:
            G=label(r['land']); ar=np.bincount(G.ravel())*.0025; isl=r['land']&(ar[G]>=.3)&(ar[G]<=12); hi=r['land']&(r['y']>110); pts=[(min(639,max(0,int(v[0]))),min(639,max(0,int(v[1])))) for v in r["ponds"]]; L=label(r['lake']&isl); ids=set(np.unique(G[isl])); wl=set(np.unique(G[r['lake']&isl]))
            a+=[sum(hi[p] for p in pts),hi.sum()*.0025,sum(not hi[p] for p in pts),(r['land']&~hi).sum()*.0025,len(wl),len(ids)]
        print(nm,'ponds per km2 over y 110 %.2f, lower %.2f; islands of 0.3 to 12 km2 with a lake %d of %d'%(a[0]/a[1],a[2]/a[3],a[4],a[5]))

    for nm,f in (('before','route_before.pkl'),('now',sys.argv[1] if len(sys.argv)>1 else 'route.pkl')):
        pk,Q,*_=pickle.load(open(D+f,'rb')); near_=[]; inl=0; tot=0
        for r in Q:
            v=np.array([(x[0]+.5,x[1]+.5) for x in r['ponds']])*STEP; d=np.hypot(v[:,None,0]-v[None,:,0],v[:,None,1]-v[None,:,1]); np.fill_diagonal(d,1e9); near_+=list(d.min(1)); lk=(np.argwhere(r['lake'])+.5)*STEP; inl+=sum(np.hypot(*(lk-a).T).min()<x[2]+30 for a,x in zip(v,r['ponds'])); tot+=len(v)
        a=np.array(near_); print(nm,'ponds %d, touching a lake %d; next pond nearer than 300 blocks %.0f%%, than 600 %.0f%%, median %.0f'%(tot,inl,(a<300).mean()*100,(a<600).mean()*100,np.median(a)))
