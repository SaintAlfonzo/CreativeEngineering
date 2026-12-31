# SPDX-License-Identifier: GPL-3.0-only
from route import *                            # wet land, after all rivers are drawn: more short side rivers that end in a pond, then short links between rivers
SP=dict(gap=(260,430),len=(270,950),dry=.12,clear=200,pond=260); LK=dict(gap=430,len=(300,1500),clear=165); TOP=125
def wetter(r,y,b,sea,seed,tq=None):              # tq: temperature; frozen and cold land gets none
	n=len(y); rn=np.random.default_rng((abs(seed)*5+9)%2**63); G=bounds.biome_classes(K.table()[3])[b]; wet=(G>=3)&(True if tq is None else tq>=-.15); jg=bounds.jungle(b,K.table()[3]); top=TOP+(bounds.GORGE['top']-TOP)*jg; lake=r['lake']; dsea=np.minimum(edt(sea),2000); cv=list(r['curves']); kd=[k for _,k in r['rivers']]; pd=list(r['ponds']); near=lambda p,o: np.hypot(*(o-p).T).min() if len(o) else 1e9
	pp=lambda: np.array([((v[0]+.5)*STEP,(v[1]+.5)*STEP) for v in pd]).reshape(-1,2); cell=lambda q: np.clip((q/STEP).astype(int),0,n-1)
	def good(q,skip0,skip1,clear,least=.45):    # on land, low, mostly wet, clear of all water away from its ends
		i=cell(q); a,c=i[:,0],i[:,1]
		if sea[a,c].any() or lake[a,c].any() or (y[a,c]>top[a,c]).any() or wet[a,c].mean()<least or dsea[a[-1],c[-1]]<200: return False
		g=np.r_[0,np.cumsum(np.hypot(*np.diff(q,axis=0).T))]; m=q[(g>skip0)&(g<g[-1]-skip1)][::3]; o=O[(np.abs(O-q.mean(0)).max(1)<g[-1]+clear+100)]; return not len(m) or not len(o) or min(near(p,o) for p in m)>clear
	def bow(p,q,amp): u=np.linspace(0,1,max(8,int(np.hypot(*(q-p))/12)))[:,None]; v=q-p; nr=np.array((-v[1],v[0])); return p+v*u+nr*(amp[0]*np.sin(np.pi*u)+amp[1]*np.sin(2*np.pi*u))
	starts=[c[0] for c,k in zip(cv,kd) if k.startswith('arm')]; ns=nl=0; O=np.concatenate(cv); main=len(cv)
	for k in rn.permutation(main):
		c=cv[k]; q=int(rn.integers(8,30))
		while q<len(c)-12:
			i=cell(c[q]); step=rn.uniform(*SP['gap'])*(1 if G[tuple(i)]==4 else 1.15)
			if wet[tuple(i)] and not lake[tuple(i)] and near(c[q],np.array(starts).reshape(-1,2))>step*.8:
				t=c[min(q+4,len(c)-1)]-c[q-4]; t/=np.hypot(*t)+1e-9
				for _ in range(18):
					a=rn.choice((-1,1))*(np.pi/2+rn.uniform(-.6,.6)); L=rn.uniform(*SP['len']); e=c[q]+L*np.array((t[0]*np.cos(a)-t[1]*np.sin(a),t[0]*np.sin(a)+t[1]*np.cos(a))); w=bow(c[q],e,(rn.uniform(-.2,.2),rn.uniform(-.09,.09)))
					if good(w,SP['clear']+90,0,SP['clear']) and near(e,pp())>SP['pond']:
						dry=rn.random()<SP['dry']; cv.append(w); kd.append('arm dry' if dry else 'arm pond'); starts.append(c[q]); O=np.concatenate((O,w)); ns+=1
						if not dry: pd.append((e[0]/STEP-.5,e[1]/STEP-.5,rn.uniform(30,75),2))
						break
			q+=max(6,int(step/12))
	ids=np.concatenate([np.full(len(c),k) for k,c in enumerate(cv[:main])]); M=np.concatenate(cv[:main]); ends=[]
	for k in rn.permutation(main):             # links: from one river to another one nearby
		c=cv[k]
		for q in range(10,len(c)-10,12):
			p=c[q]; i=tuple(cell(p))
			if not wet[i] or lake[i] or near(p,np.array(ends).reshape(-1,2))<LK['gap']: continue
			d=np.hypot(*(M-p).T); h=np.flatnonzero((ids!=k)&(d>LK['len'][0])&(d<LK['len'][1]))
			if not len(h): continue
			for _ in range(14):
				e=M[rn.choice(h[np.argsort(d[h])[:max(1,len(h)//2)]])]
				if near(e,np.array(ends).reshape(-1,2))<LK['gap']: continue
				w=bow(p,e,(rn.uniform(-.2,.2),rn.uniform(-.08,.08)))
				if good(w,LK['clear']+70,LK['clear']+70,LK['clear']): cv.append(w); kd.append('arm river'); ends+=[p,e]; O=np.concatenate((O,w)); nl+=1; break
	return dict(r,y=y-bounds.GORGE['deep']*jg,curves=cv,rivers=[((),k) for k in kd],ponds=pd,added=(ns,nl))
