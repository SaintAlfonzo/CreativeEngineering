# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle      # hot and warm land: share of each dry family, how often the same family lies next door, and ponds along the rivers: python3 desertstat.py 35 (OLD=1: from before)
from wetter import Net
def go(no):
	s=seed_of(no); old=bool(os.environ.get('OLD')); w,R=pickle.load(open(f"{D}{'r4_' if old else 'pangea_'}{s}.pkl",'rb')); NM=K.table()[3]; F=Y.family(NM)[w['b']]; y=w['y']; land=(BD>0)&~low_sea(y); z=np.digitize(w['tq'],(-.45,-.15,.2,.55)); o=[f'seed {no}'+(' before' if old else '')]
	for k,n in ((3,'warm'),(4,'hot')): m=land&(z==k); c=np.bincount(F[m],minlength=4)/m.sum()*100; o.append(f'{n} {m.sum()*.0025:.0f} km2: sand {c[1]:.0f} red {c[2]:.0f} terracotta {c[3]:.0f} other {c[0]:.0f} %')
	m=land&(z==4)&(F>0); g=[]
	for d in (10,20,40): a=m[:-d]&m[d:]; b=m[:,:-d]&m[:,d:]; g.append(((F[:-d]==F[d:])[a].sum()+(F[:,:-d]==F[:,d:])[b].sum())/(a.sum()+b.sum())*100)
	o.append('same family 500/1000/2000 blocks away: %.0f / %.0f / %.0f %%'%tuple(g))
	y2,b,sea,x=sea_of(w)
	if old: import importlib.util as U; sp=U.spec_from_file_location('w4',H_+'/r4/wetter.py'); v=U.module_from_spec(sp); sp.loader.exec_module(v); r=v.wetter(B.cold_ponds(water_of(R,y2),w['tq'],s),y2,b,sea,s,w['tq'])
	else: r=rivers_of(w,R,y2,b,sea)
	cv=[c for c in r['curves'] if len(c)>1]; kd=[k for c,(_,k) in zip(r['curves'],r['rivers']) if len(c)>1]; nt=Net(cv); J=[(k,nt.start.get(k,{}).get(0,nt.at[k]) if t.startswith('arm') else nt.at[k+1]-1) for k,t in enumerate(kd) if t.endswith('pond')]; E=np.array([cv[k][-1] for k,_ in J]); D1=[]
	for a,(k,q) in enumerate(J):              # along the water to the next pond offshoot
		nt.d[:]=1e9; nt.mark(q,4000); D1.append(min([nt.d[p] for c,(_,p) in enumerate(J) if c!=a]+[4000]))
	D2=[np.sort(np.hypot(*(E-e).T))[1] for e in E]; arm=[a for a,(k,_) in enumerate(J) if kd[k].startswith('arm')]; D3=np.array(D1)[arm]
	km=sum(np.hypot(*np.diff(c,axis=0).T).sum() for c in cv)/1e3; o.append(f'{km:.0f} km river, {len(J)} river ponds ({len(arm)} offshoots); offshoot to next pond along the river: least {D3.min():.0f}, 10 % {np.quantile(D3,.1):.0f}, median {np.median(D3):.0f}, under 1000: {(D3<1000).sum()}; pond to pond in the air: least {min(D2):.0f}, median {np.median(D2):.0f}')
	return '\n  '.join(o)
H_=os.path.dirname(os.path.abspath(__file__))
if __name__=='__main__':
	for no in map(int,sys.argv[1:]): print(go(no),flush=True)
