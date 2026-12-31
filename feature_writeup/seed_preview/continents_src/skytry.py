# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import types,importlib      # skies() alone, many draws on finished rough seeds: old rule, new rule
import layout_r9 as OLD
def go(q):
	no,name=q; M=dict(old=OLD,new=LY)[name]; z=np.load(f'{D}quick_{seed_of(no)}.npz'); z={k:z[k][::4,::4] for k in ('land','zone','bd')}; G=80; h,w=z['land'].shape; o=[]; m=z['land']; d=edt(m,60)*(G/STEP); F_=d
	for k in range(16):
		p=object.__new__(M.Plan); p.h,p.w=h,w; p.land=z['land']; p.Z=z['zone']; p.bd=z['bd']; p.sky=np.zeros((h,w),np.uint8); p.info=[]; p.seed=seed_of(no); p.r=B.rng(p.seed+k,99); zz=(np.arange(h)+.5-h/2)*G; xx=(np.arange(w)+.5-w/2)*G; p.zz,p.xx=[a.copy() for a in np.meshgrid(zz,xx,indexing='ij')]; p.s=lambda b,p=p: np.asarray(Image.fromarray(p.r.normal(size=(max(3,h*G//b),max(3,w*G//b))).astype(np.float32)).resize((w,h),Image.BILINEAR)); p.far=lambda m,f=F_: f; p.skies(); i,j=np.nonzero(p.sky); o.append((np.histogram(abs(zz[i]),[0,5e3,1e4,1.5e4,2e4])[0]*64e-4,np.histogram(abs(xx[j]),[0,2e3,4e3,6e3,8e3])[0]*64e-4,len(p.info)))
	sea=~z['land']&(z['bd']>650); S=np.histogram(abs(p.zz[sea]),[0,5e3,1e4,1.5e4,2e4])[0]*64e-4; return name,no,sum(v[0] for v in o)/16,sum(v[1] for v in o)/16,np.mean([v[2] for v in o]),S
if __name__=='__main__':
	NO=[39,41,42,44,45,46]
	with Pool(6) as Q_: R=Q_.map(go,[(n,k) for k in ('old','new') for n in NO],chunksize=1)
	for k in ('old','new'):
		r=[v for v in R if v[0]==k]; a=sum(v[2] for v in r); s=sum(v[5] for v in r); print(k,'km2 per seed %.2f, groups %.1f; skylands per 100 km2 of open sea by distance N-S (5,000 each)'%(a.sum()/len(r),np.mean([v[4] for v in r])),(a/s*100).round(2),'| km2 E-W (2,000 each)',(sum(v[3] for v in r)/len(r)).round(2))
