# SPDX-License-Identifier: GPL-3.0-only
import os,sys; os.environ['WB']='72000'        # wide maps: 72,000 blocks worked out, the middle 64,000 drawn
from contours import *; from routepic import *
VW=64000; EDGE=(WB-VW)//2; P=.68
def g(s): t=time.time(); ground_maps(s,P); return time.time()-t
def parts(s):                                  # one job per landmass from 9 square kilometers, one for all smaller land
    y,b=ground_maps(s,P); y,b,sea,x=newsea(y,b,s); L=label(~sea); A=np.bincount(L.ravel())*.0025; A[0]=0; n=len(y); oc=K.table()[3].index('minecraft:ocean'); J=[]
    for k in np.flatnonzero(A>=9):
        m=L==k; I=np.flatnonzero(m.any(1)); Q=np.flatnonzero(m.any(0)); w=min(n,max(I[-1]-I[0],Q[-1]-Q[0])+81); i=int(np.clip((I[0]+I[-1]-w)//2,0,n-w)); j=int(np.clip((Q[0]+Q[-1]-w)//2,0,n-w)); c=(slice(i,i+w),slice(j,j+w)); o=~m[c]&~sea[c]; J.append((s,int(k),i,j,np.where(o,45,y[c]).astype(np.float32),np.where(o,oc,b[c]).astype(np.uint8)))
    m=A[L]>=9; J.append((s,0,0,0,np.where(m,45,y).astype(np.float32),np.where(m,oc,b).astype(np.uint8))); return J
def one(j):
    s,k,i0,j0,y,b=j; r=plan(s*31+k,maps=(y,b)); o=np.array((i0,j0)); return s,i0,j0,r['lake'],[c+o*STEP for c in r['curves']],[kd for _,kd in r['rivers']],[(v[0]+i0,v[1]+j0,*v[2:]) for v in r['ponds']]
def chains(s,y,sea):                           # middle lines of the mountain chains: where the erosion noise is zero, on high ground
    e=np.load(f'{D}rt_{s}_w{WB}_{P}.npz')['e']; h=y
    for _ in range(4): e=blur(e)
    for _ in range(6): h=blur(h)
    out=[]
    for p in contours(e,~sea):
        i=np.clip(np.rint(p).astype(int),0,len(y)-1); up=h[i[:,0],i[:,1]]>112; k=np.ones(9)/9; up=np.convolve(up,k,'same')>.5; q=np.flatnonzero(np.diff(np.r_[0,up.astype(int),0]))
        for a,z in zip(q[::2],q[1::2]):
            if (z-a)*STEP>=900:
                v=(p[a:z]+.5)*STEP
                for _ in range(12): v[1:-1]=(v[:-2]+2*v[1:-1]+v[2:])/4
                out.append(v)
    return out
RG=(176,32,36)
def draw(x):
    no,s,R=x; y,b=ground_maps(s,P); y,b,sea,x=newsea(y,b,s); n=len(y); lake=np.zeros((n,n),bool); cv=[]; kd=[]; pd=[]
    for _,i,j,l,c,k,p in R: lake[i:i+l.shape[0],j:j+l.shape[1]]|=l; cv+=c; kd+=k; pd+=p
    r=dict(y=y,sea=sea,lake=lake,curves=cv,rivers=[((),k) for k in kd],ponds=[v for v in pd if v[3]]); M=2400; G=24; H=196; win=(EDGE,EDGE,VW); ch=chains(s,y,sea); im=ground(y,sea,M,win); Q=3; k=M*Q/VW; bg=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(bg)
    for v in ch: q=[((b_-EDGE)*k,(a-EDGE)*k) for a,b_ in v]; d.line(q,fill=RG,width=6,joint='curve')
    im=water(bg.resize((M,M),Image.LANCZOS),r,win,1.9); out=Image.new('RGB',(M+2*G,H+M+G),BG); out.paste(im,(G,H)); d=ImageDraw.Draw(out); c=slice(EDGE//STEP,(EDGE+VW)//STEP); la=~sea[c,c]; A=np.bincount(label(~sea).ravel())*.0025; a=G+M/2-M*10000/VW; z=H+M/2-M*10000/VW; w=2*M*10000/VW
    for wd,co in ((7,(255,255,255)),(3,(20,20,20))): d.rectangle((a,z,a+w,z+w),outline=co,width=wd) if wd==3 else d.rectangle((a-2,z-2,a+w+2,z+w+2),outline=co,width=wd)
    inn=lambda v: ((v>=EDGE)&(v<EDGE+VW)).all(1); km=lambda V: sum((np.hypot(*np.diff(v,axis=0).T)*inn(v[:-1])).sum() for v in V if len(v)>1)/1e3
    d.text((G,14),f'Seed {no}, wide: continents with mountain and river lines',font=F(40,True),fill=INK); d.text((G,68),f'{s}. {VW:,} x {VW:,} blocks around 0, 0. {la.mean()*100:.0f} % land, {(x[c,c][sea[c,c]]>=1).mean()*100:.0f} % of the sea is deep. Land and sea floor colored by height. Worked out outside the game.',font=F(23),fill=INK2)
    d.text((G,100),f'{km(ch):,.0f} km of mountain chains, {km(cv):,.0f} km of rivers. Small ponds that stand alone are left out at this scale.',font=F(23),fill=INK2); X=G
    for t,q in (('Mountain chain',RG),('River',RC),('Lake',LC),('Pond at the end of a river',PC)): d.rounded_rectangle((X,144,X+32,170),5,fill=q); d.text((X+42,142),t,font=F(23),fill=INK); X+=84+int(d.textlength(t,font=F(23)))
    d.rectangle((X,144,X+30,170),outline=(20,20,20),width=3); d.text((X+42,142),'Border of 10,000. Dashed: underground. Lines are drawn wider than they are.',font=F(23),fill=INK2); d.rectangle((G-1,H-1,G+M,H+M),outline=(120,120,120)); f=f'wide_seed_{no}.png'; out.point(lambda v: v&252 if v<252 else v).save(OUT+f,optimize=True)
    return f'{f} {os.path.getsize(OUT+f)/1e6:.1f} MB, land {la.mean():.2f}, landmasses {(A[1:]>=20).sum()}, largest {A[1:].max():.0f} km2, chains {km(ch):.0f} km, rivers {km(cv):.0f} km = {km(cv)/(la.sum()*.0025):.2f} per km2, {len(cv)} lines'
if __name__=='__main__':
    t=time.time(); SD=[int(v) for v in open(D+'seeds_new4.txt').read().split()]; st=sys.argv[1]
    if st=='ground':
        with Pool(2) as Q_: print(['%.0f s'%v for v in Q_.imap(g,SD,chunksize=1)])
    else:
        import pickle
        if st=='all':
            with Pool(6) as Q_: J=[j for l in Q_.imap(parts,SD) for j in l]; J.sort(key=lambda j:-(j[4]>=62).sum()); print('jobs',len(J),'%.0f s'%(time.time()-t),flush=True); R=Q_.map(one,J,chunksize=1); print('rivers %.0f s'%(time.time()-t),flush=True)
            pickle.dump(R,open(D+'route_wide.pkl','wb'))
        R=pickle.load(open(D+'route_wide.pkl','rb'))
        with Pool(2) as Q_:
            for o in Q_.imap(draw,[(17+i,s,[r[0:] for r in R if r[0]==s]) for i,s in enumerate(SD)]): print(o,flush=True)
    print('%.0f s'%(time.time()-t))
