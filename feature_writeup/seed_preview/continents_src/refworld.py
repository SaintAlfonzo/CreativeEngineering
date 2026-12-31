# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle,json,zlib      # compact copy of finished worlds, one point per 20 blocks, for work outside the preview: python3 refworld.py outdir 34 35 36
def go(q):
	out,no=q; s=seed_of(no); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); s,y,b,sea,x,yf,bf,sf=loaded(w); q=STEP//FS; h,wd=w['zone'].shape; v0=(J0-I0)*q; box=(slice(0,h*2,2),slice(v0,v0+wd*2,2)); up5=lambda a: np.repeat(np.repeat(a[I0:I1,I0:I1],q,0),q,1); r=rivers_of(w,R,y,b,sea)
	z=(I0*STEP-WB/2+(np.arange(h)+.5)*GS,J0*STEP-WB/2+(np.arange(wd)+.5)*GS); i=np.abs(z[0])<B.HZ; j=np.abs(z[1])<B.HX; c=np.ix_(i,j); cv=[np.asarray(v,np.float32)-WB/2 for v in r['curves'] if len(v)>1]
	np.savez_compressed(f'{out}/reference_seed_{no}.npz',seed=np.int64(s),names=np.array(K.table()[3]),biome=np.where(sf,up5(b),bf)[box][c].astype(np.uint8),height=yf[box][c].round().astype(np.int16),lake=up5(r['lake'])[box][c],band=w['zone'][c].astype(np.uint8),sky=w['sky'][c],z0=np.int32(z[0][i][0]),x0=np.int32(z[1][j][0]),step=np.int32(GS),river=np.concatenate(cv).round().astype(np.int16),river_start=np.cumsum([0]+[len(v) for v in cv])[:-1].astype(np.int32)); return no,os.path.getsize(f'{out}/reference_seed_{no}.npz')
if __name__=='__main__':
	with Pool(1,maxtasksperchild=1) as Q_: print(Q_.map(go,[(sys.argv[1],int(v)) for v in sys.argv[2:]],chunksize=1))
