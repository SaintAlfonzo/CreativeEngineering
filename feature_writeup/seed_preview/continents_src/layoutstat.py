# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle,csv; from famcol import colors,fams      # facts of finished worlds: python3 layoutstat.py 34 35 36
def go(no):
	w,R=pickle.load(open(f'{D}pangea_{seed_of(no)}.pkl','rb')); s,y2,b2,sea,x,yf,bf,sf=loaded(w); q=STEP//FS; c=slice((J0-I0)*q,(J1-I0)*q); h,w_=w['zone'].shape; b=bf[:,c][::2,::2]; land=~sf[:,c][::2,::2]; Z=w['zone']; y=yf[:,c][::2,::2]; FC=colors(); A=land.sum()*4e-4; o={}
	z=(I0*STEP-WB/2+(np.arange(h)+.5)*GS)[:,None]*np.ones((1,w_)); xx=(J0*STEP-WB/2+(np.arange(w_)+.5)*GS)[None]*np.ones((h,1)); bd=np.minimum(B.HZ-abs(z),B.HX-abs(xx))
	for n,i in LY.IX.items():
		m=land&(b==i)
		if m.any(): o[n]=(m.sum()*4e-4/A*100,np.bincount(Z[m],minlength=5)*4e-4/A*100,y[m].mean(),y[m][::7])
	trees=[LY.IX[n] for f,_,s_ in fams() if f in('Forest',) for v in s_.values() for n in v]; T=np.isin(b,trees)&land; snow=np.isin(b,[LY.IX[n] for n in ('frozen_peaks','jagged_peaks','snowy_slopes','scarlet_mountains','emerald_peaks')])&land
	mt=[round((land&(Z==k)&(w['y20']>=150)).sum()/max(1,(land&(Z==k)).sum())*100,1) for k in range(5)]
	r=dict(no=no,land=A,bands=[round((land&(Z==k)).sum()*4e-4/A*100,1) for k in range(5)],mount=mt,border=int(bd[land].min()),info=w['info'],present=[n for n in FC if n in o and o[n][0]*A/100>=.04],trees=[round(float(w['y0'][T&(Z==k)].max()) if (T&(Z==k)).any() else 0) for k in range(5)],treesq=[round(float(np.quantile(w['y0'][T&(Z==k)],.99))) if (T&(Z==k)).any() else 0 for k in range(5)],snowlow=[round(float(np.quantile(w['y0'][snow&(Z==k)],.01))) if (snow&(Z==k)).any() else 0 for k in range(5)],mesa=(w['y0'][land&(b==LY.IX['badlands'])],w['y20'][land&(b==LY.IX['badlands'])]))
	cv=rivers_of(w,R,y2,b2,sea); arid=0; r['facts']=(sum(np.hypot(*np.diff(v,axis=0).T).sum() for v in cv['curves'] if len(v)>1)/1e3,len([v for v in cv['ponds'] if v[3]>0])); return r,o
if __name__=='__main__':
	with Pool(3) as Q_: R=Q_.map(go,[int(v) for v in sys.argv[1:]],chunksize=1)
	pickle.dump(R,open(D+'layoutstat.pkl','wb')); FC=colors()
	for r,o in R:
		a,b=r.pop('mesa'); print('seed',r['no'],{k:(round(v,1) if isinstance(v,float) else v) for k,v in r.items() if k not in('info','present','no')}); print('   present',len(r['present']),'missing',[n for n in FC if n not in r['present'] and 'sky' not in n]); print('   badlands y before mean %.0f after %.0f; above y 90 %.0f -> %.0f; q90 %.0f -> %.0f max %.0f'%(a.mean(),b.mean(),a[a>90].mean(),b[a>90].mean(),*np.quantile(a,.9)[None],*np.quantile(b,.9)[None],b.max())); print('  ',*r['info'],sep='\n      ')
	T={r['biome']+r['band']:float(r['pct_of_land_target']) for r in csv.DictReader(open('feature_writeup/seed_preview/biome_targets.csv'))}; import collections; t=collections.Counter()
	for r in csv.DictReader(open('feature_writeup/seed_preview/biome_targets.csv')): t[r['biome']]+=float(r['pct_of_land_target'])
	F=collections.OrderedDict()
	for n,(f,u,c) in FC.items():
		for k,(r,o) in enumerate(R): F.setdefault((f,u),[0]*len(R))[k]+=o.get(n,(0,))[0]
	for k,v in F.items(): print('  ',*k,[round(x,1) for x in v])
	print('least area km2:',[sorted((round(o.get(n,(0,))[0]*r['land']/100,2),n) for n in FC if 'sky' not in n)[:5] for r,o in R],'skylands',[sorted({i[0] for i in r['info'] if i[0].startswith('sky')}) for r,o in R]); print('biomes over 2.5 or under .1 %:',[(n,[round(o.get(n,(0,))[0],2) for r,o in R]) for n in FC if (m:=np.mean([o.get(n,(0,))[0] for r,o in R]))>2.8 or m<.1])
