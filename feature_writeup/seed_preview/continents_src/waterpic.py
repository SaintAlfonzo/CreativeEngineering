# SPDX-License-Identifier: GPL-3.0-only
from finepic import *                          # biome colors with water only: rivers, lakes and the ponds at the end of a river
if os.environ.get('ICE'): bounds.ice(COL,K.table()); LEG=[v for v in LEG if v[0]!='Snow']+[('Frozen','snowy_plains'),('Snow on cold heights','snowy_slopes')]
def watermap(no,A_):
	s,y,b,sea,x,yf,bf,sf=A_; M=4000; r=rivers(s,y); al=len(r['ponds']); r['ponds']=[v for v in r['ponds'] if v[3]>0]
	pool=(yf<62)&~sf; Lp=label(pool); pool&=np.bincount(Lp.ravel())[Lp]>=20; base=np.asarray(biome(no,A_,M,True),np.float32).copy()
	for q,co in ((3,DK),(0,BR[2])):            # low ground under the water line inland: drawn as lake, dark edge first
		m=pool.astype(np.float32)
		for _ in range(q): m=np.maximum.reduce([m]+[np.roll(m,z,a) for a in (0,1) for z in (1,-1)])
		a=np.clip((up(blur(m)[CF,CF],M)-.5)*3+.5,0,1)[...,None]*(up(sf[CF,CF].astype(np.float32),M)<.5)[...,None]; base=base*(1-a)+np.array(co,np.float32)*a
	im=water(Image.fromarray(np.clip(base,0,255).astype('uint8')),r,WIN,3.4,Q=2,cols=BR[1:],case=DK)
	inn=lambda v,e=E0,w=W: ((v>=e)&(v<e+w)).all(1); a0=WB//2-10000; km=lambda e,w: sum((np.hypot(*np.diff(v,axis=0).T)*inn(v[:-1],e,w)).sum() for v in r['curves'] if len(v)>1)/1e3
	def cnt(e,w): c=slice(e//STEP,(e+w)//STEP); L=label(r['lake'][c,c]); return int((np.bincount(L.ravel())[1:]>=8).sum()),sum(e<=(v[0]+.5)*STEP<e+w and e<=(v[1]+.5)*STEP<e+w for v in r['ponds'])
	m=len(y)//2; c=slice(m-200,m+200); La=label(~sea); A=np.bincount(La.ravel())*.0025; A[0]=0; ins=np.bincount(La[c,c].ravel(),minlength=len(A))*.0025; ins[0]=0; bd=np.unique(La[c,c][(0,-1),:]).tolist()+np.unique(La[c,c][:,(0,-1)]).tolist()
	big=[k for k in np.argsort(-ins) if A[k]>=20 and ins[k]>=.5]; dn=np.array(['deep_' in v for v in K.table()[3]]); oc=np.array([v.endswith('ocean') for v in K.table()[3]]); sb=b[c,c][sea[c,c]&oc[b[c,c]]]; W2=cnt(E0,W); B2=cnt(a0,20000)
	info=dict(land=round((~sea[c,c]).mean()*100),deep=round(dn[sb].mean()*100),bodies=[(round(A[k]),round(ins[k]),k in bd) for k in big],islands=int(((A<20)&(ins>0)).sum()),zero='land' if La[m,m] else 'sea',river_km=(round(km(E0,W)),round(km(a0,20000))),lakes_ponds=(W2,B2),kinds={k:sum(kd.endswith(k) for _,kd in r['rivers']) for k in ('sea','river','lake','pond','dry')},ponds_left_out=al-len(r['ponds']))
	return frame(im,f'Seed {no}: biome colors with rivers, lakes and river ponds',f'{s}. {W:,} x {W:,} blocks around 0, 0 (cross), one point per {FS} blocks. Light and shade come from the height; the sea gets darker with its depth.',f"Inside the border: {info['land']} % land, {info['deep']} % of the ocean biomes deep, {km(a0,20000):,.0f} km of rivers (dashed: underground), {B2[0]} lakes from 0.02 km², {B2[1]} ponds at the end of a river. Ponds that stand alone are left out. Worked out outside the game.",
		[('River',BR[1],'line'),('Lake',BR[2],''),('Pond at the end of a river',BR[3],'')]+[(t,tuple(int(v) for v in COL['minecraft:'+q][1]),'') for t,q in LEG],f'seed_{no}_biomes_water.png'),info
if __name__=='__main__': no=int(sys.argv[1]); t=time.time(); print(*watermap(no,load(no)),sep='\n'); print('%.0f s'%(time.time()-t))
