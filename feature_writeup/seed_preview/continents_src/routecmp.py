# SPDX-License-Identifier: GPL-3.0-only
from routepic import *
if __name__=='__main__':
    pickd,R,*_=pickle.load(open(D+'route.pkl','rb')); s,r=pickd[0],R[0]; TT=1500; G=24; win=(16000,14000,10000); im=Image.new('RGB',(2*TT+3*G,190+TT+G),BG); d=ImageDraw.Draw(im)      # x 0 to 10,000, z -2,000 to 8,000
    d.text((G,16),'Rivers and lakes: today and with the new rules',font=F(40,True),fill=INK); d.text((G,70),'Seed 9, x 0 to 10,000 and z -2,000 to 8,000, the same place as the feature map. Rivers about 35 blocks wide, wider at the mouth. The new land also has slightly larger continents and the gradual sea. New valleys are not carved in yet.',font=F(24),fill=INK2)
    y0=np.load(f'{D}feat.npz')['y']; old=Image.fromarray(np.clip(np.asarray(Image.fromarray(y0)),0,300)); M=TT
    z=np.load(f'{D}feat.npz'); rr=z['r']; 
    for _ in range(5): rr=blur(rr)
    up=lambda a: np.asarray(Image.fromarray(np.asarray(a,np.float32)).resize((M,M),Image.BICUBIC)); N=np.array(K.table()[3]); oc=np.char.find(N[z['b']],'ocean')>=0; L=label(oc|(z['y']<50)); A=np.bincount(L.ravel()); edge=np.unique(np.r_[L[0],L[-1],L[:,0],L[:,-1]]); sea=(L>0)&((A[L]>=10000)|np.isin(L,edge)); basin=(L>0)&~sea
    g=ground(r['y'],r['sea'],M,win); q=up(rr); gy,gx=np.gradient(q); a=np.clip(2.6-abs(q)/np.maximum(np.hypot(gx,gy),1e-9),0,1); land=np.clip(up(~sea)*3-1,0,1); a=a*land*(up((z['y']<66).astype(np.float32))>.12); b=np.clip(up(basin)*3-1,0,1); A0=np.asarray(g,np.float32).copy()
    for m,c in ((a,RC),(b,LC)): A0=A0*(1-m[...,None])+np.array(c,np.float32)*m[...,None]
    for i,(n,p) in enumerate((('Today',Image.fromarray(A0.astype('uint8'))),('New: lakes first, then routes from sea to sea',water(g,r,win,3)))): X=G+i*(TT+G); d.text((X,118),n,font=F(30,True),fill=INK); im.paste(p,(X,170)); d.rectangle((X-1,169,X+TT,170+TT),outline=(120,120,120))
    im.save(OUT+'rivers_compare.png',optimize=True)
