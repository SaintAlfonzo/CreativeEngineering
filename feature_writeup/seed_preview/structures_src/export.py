# SPDX-License-Identifier: GPL-3.0-only
# compact layers of one finished clustered world (read only on the source)
import os,sys,time,pickle
OLD=sys.argv[1]; OUT=sys.argv[2]; no=int(sys.argv[3]); sys.argv=sys.argv[:1]; sys.path.insert(0,OLD); 0
from pangea import *
OUT=os.environ["LAYERS"]; t=time.time(); s=seed_of(no); w,R=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); s,y,b,sea,x,yf,bf,sf=loaded(w); r=rivers_of(w,R,y,b,sea); r['ponds']=[v for v in r['ponds'] if v[3]>0]
N=[n for n in K.table()[3]]
# fine arrays: rows z from -22400, cols x from -22400, 10 blocks; keep 20-block cells inside x +-9500, z +-22000
q=5; up5=lambda a: np.repeat(np.repeat(a[I0:I1,I0:I1],q,0),q,1)
bb=np.where(sf|(up5(sea)&(yf<62)),up5(b),bf); hh=np.where(sf,yf,yf)
i0,i1=(22400-20000)//10,(22400+20000)//10; j0,j1=(22400-8000)//10,(22400+8000)//10
c=(slice(i0,i1,2),slice(j0,j1,2)); lake=up5(r['lake'])[c]
ch=[np.asarray(v,np.float32)-WB/2 for v in B.ranges(w['e'],w['y'],sea)]
cv=[np.asarray(v,np.float32)-WB/2 for v in r['curves'] if len(v)>1]
full=np.zeros((NF_,NF_),np.uint8); k=np.repeat(np.repeat(w['sky'],2,0),2,1); v0=(J0-I0)*q; full[:k.shape[0],v0:v0+k.shape[1]]=k
z_=np.zeros((NF_,NF_),np.uint8); k=np.repeat(np.repeat(w['zone'].astype(np.uint8),2,0),2,1); z_[:k.shape[0],v0:v0+k.shape[1]]=k
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); from bend import bend
np.savez_compressed(f'{OUT}/seed_{no}.npz',**bend(dict(seed=np.array([s]),names=np.array(N),biome=bb[c].astype(np.uint8),height=np.round(hh[c]).astype(np.int16),sea=(up5(sea)&(yf<62))[c],lake=lake,sky=full[c],zone=z_[c],rivers=np.concatenate([np.c_[v,np.full(len(v),i)] for i,v in enumerate(cv)]).astype(np.float32),ridges=np.concatenate([np.c_[v,np.full(len(v),i)] for i,v in enumerate(ch)]).astype(np.float32),ponds=np.array([[ (v[0]+.5)*STEP-WB/2,(v[1]+.5)*STEP-WB/2] for v in r['ponds']],np.float32))))
print(no,s,'%.0f s'%(time.time()-t),os.path.getsize(f'{OUT}/seed_{no}.npz')/1e6,'MB')
