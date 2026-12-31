# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle,csv; from families import colors,SEA      # which biomes a world has inside the border and how much land: python3 survey.py out.csv 34 35 36 (OLD=1: the kept worlds from before)
NM=[n.split(':')[1] for n in K.table()[3]]; FC=colors()
def go(no):
	s=seed_of(no); w,_=pickle.load(open(f"{D}{'r4_' if os.environ.get('OLD') and os.path.exists(f'{D}r4_{s}.pkl') else 'pangea_'}{s}.pkl",'rb')); _,_,_,_,_,yf,bf,sf=loaded(w); q=STEP//FS; ins=np.repeat(np.repeat((BD>0)[I0:I1,I0:I1],q,0),q,1); c=slice((J0-I0)*q,(J1-I0)*q); land=(ins&~sf)[:,c]; b=bf[:,c]; z=np.repeat(np.repeat(np.digitize(w['tq'],(-.45,-.15,.2,.55))[I0:I1,J0:J1],q,0),q,1); A=land.sum()*1e-4; o={}; L=np.where(land,b.astype(int)+1,0)[::2,::2]; B2=b[::2,::2]; seab=np.bincount(b[(ins[:,c])&~land],minlength=len(NM))*1e-4
	lab=label2(L); u,n=np.unique(lab[L>0],return_counts=True); first={}
	bi=np.zeros(lab.max()+1,int); bi[lab.ravel()]=L.ravel()
	for a,k in zip(u,n): first.setdefault(bi[a]-1,[]).append(k*4e-4)
	for i in range(len(NM)): m=np.bincount(z[land&(b==i)],minlength=5)*1e-4 if i in first else np.zeros(5); o[NM[i]]=dict(km2=float(m.sum()),bands=m,big=max(first.get(i,[0])),n=sum(v>=.02 for v in first.get(i,[])),sea=float(seab[i]))
	return no,A,o
def label2(L):                                 # patches of equal value, 4 neighbors: union-find over rows
	h,w=L.shape; p=np.arange(h*w); f=L.ravel()
	e=[]
	for d,m in ((1,(L[:,1:]==L[:,:-1])),(w,(L[1:]==L[:-1]))): i=np.arange(h*w).reshape(h,w); a=(i[:,:-1] if d==1 else i[:-1])[m]; e.append((a,a+d))
	a=np.concatenate([x[0] for x in e]); b=np.concatenate([x[1] for x in e]); r=p
	while True:                                # hook and shortcut
		x,y=r[a],r[b]; k=x!=y
		if not k.any(): break
		a,b,x,y=a[k],b[k],x[k],y[k]; hi,lo=np.maximum(x,y),np.minimum(x,y); np.minimum.at(r,hi,lo)
		while True:
			t=r[r]
			if (t==r).all(): break
			r=t
	return r.reshape(h,w)
if __name__=='__main__':
	with Pool(3,maxtasksperchild=1) as Q_: R=sorted(Q_.map(go,map(int,sys.argv[2:]),chunksize=1),key=lambda v: v[0])
	pickle.dump(R,open(sys.argv[1].replace('.csv','.pkl'),'wb')); NB=['frozen','cold','temperate','warm','hot']
	with open(sys.argv[1],'w',newline='') as f:
		c=csv.writer(f); c.writerow(['biome','family','mean_pct_of_land']+[f'seed_{r[0]}_{k}' for r in R for k in ('pct','km2','patches','largest_km2')]+['bands'])
		for n in sorted(NM,key=lambda n: -np.mean([r[2][n]['km2']/r[1] for r in R])):
			if n not in FC: continue
			b=sum(r[2][n]['bands'] for r in R); c.writerow([n,FC[n][0],round(100*np.mean([r[2][n]['km2']/r[1] for r in R]),3)]+[v for r in R for v in (round(100*r[2][n]['km2']/r[1],3),round(r[2][n]['km2'],2),r[2][n]['n'],round(r[2][n]['big'],2))]+[' '.join(f'{k} {v/b.sum()*100:.0f}%' for k,v in zip(NB,b) if b.sum() and v/b.sum()>.02)])
	print([(r[0],round(r[1])) for r in R])
