# SPDX-License-Identifier: GPL-3.0-only
from routepic import *
from collections import Counter
NAME={0:('today','Continents as chosen (setting D)'),0.68:('slightly_larger','Continents slightly larger'),0.84:('moderately_larger','Continents moderately larger')}
def pic(x):                                    # one picture per world
    no,s,p,r,base_=x; TT=2000; G=24; H=196; win=(MG,MG,20000); im=Image.new('RGB',(TT+2*G,H+TT+G),BG); d=ImageDraw.Draw(im); i0=int(MG/STEP); c=slice(i0,i0+400); L=label(r['land']); A=np.bincount(L.ravel())*.0025; A[0]=0; big=(A[L]>=20)[c,c]; land=r['land'][c,c]
    inn=lambda q: ((q>=MG)&(q<MG+20000)).all(1).any(); k=Counter(q.replace('arm ','') for (_,q),v in zip(r['rivers'],r['curves']) if inn(v)); ln=0
    for v in r['curves']: m=((v[:-1]>=MG)&(v[:-1]<MG+20000)).all(1); ln+=(np.hypot(*np.diff(v,axis=0).T)*m).sum()/1e3
    st=dict(land=land.mean()*100,big=big.sum()*.0025,isl=(land&~big).sum()*.0025,km=ln,dens=ln/(land.sum()*.0025),k=dict(k))
    d.text((G,14),f'Seed {no}: '+NAME[p][1],font=F(40,True),fill=INK); d.text((G,68),f'{s}. The world inside a border of 10,000: 20,000 x 20,000 blocks around 0, 0 (cross). '+f"{st['land']:.0f} % land"+(f", landmasses {(st['big']/base_-1)*100:+.0f} % in area" if p and base_ else '')+'.',font=F(23),fill=INK2)
    d.text((G,100),f"Rivers and branches: {k['sea']} from sea to sea, {k['river']} join a river, {k['lake']} end in a lake, {k['pond']} in a pond, {k['dry']} dry up.",font=F(23),fill=INK2); X=G
    for n,q in (('River',RC),('Lake',LC),('Pond',PC)): d.rounded_rectangle((X,144,X+32,170),5,fill=q); d.text((X+42,142),n,font=F(23),fill=INK); X+=90+int(d.textlength(n,font=F(23)))
    d.text((X,142),'Dashed: underground. A line that thins out: the river dries up. Land colored by height. Worked out outside the game.',font=F(23),fill=INK2)
    q=water(ground(r['y'],r['sea'],TT,win),r,win,3); im.paste(q,(G,H)); a,b=G+TT//2,H+TT//2
    for w,cc_ in ((7,(255,255,255)),(3,(214,48,49))): d.line((a-14,b,a+14,b),fill=cc_,width=w); d.line((a,b-14,a,b+14),fill=cc_,width=w)
    d.rectangle((G-1,H-1,G+TT,H+TT),outline=(120,120,120)); f=f'rivers_seed_{no}'+('' if not p else '_'+NAME[p][0])+'.png'; im.point(lambda v: v&252 if v<252 else v).save(OUT+f,optimize=True); return f,st,os.path.getsize(OUT+f)/1e6
if __name__=='__main__':
    t=time.time(); SD,R,PS=pickle.load(open(D+'route_new.pkl','rb')); a,b,c_=pickle.load(open(D+'route_size.pkl','rb')); SD,R,PS=SD[:4]+a,R[:4]+b,PS[:4]+c_; no={s:17+i for i,s in enumerate(dict.fromkeys(SD))}; i0=int(MG/STEP); c=slice(i0,i0+400); B0={}
    for s,r,p in zip(SD,R,PS):
        if not p: L=label(r['land']); A=np.bincount(L.ravel())*.0025; A[0]=0; B0[s]=(A[L]>=20)[c,c].sum()*.0025
    with Pool(4) as P:
        for f,st,mb in P.imap(pic,[(no[s],s,p,r,B0.get(s)) for s,r,p in zip(SD,R,PS)],chunksize=1): print(f,'%.1f MB'%mb,{k:(round(v,2) if not isinstance(v,dict) else v) for k,v in st.items()},flush=True)
    print('%.0f s'%(time.time()-t))
