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
RG=(176,32,36); BR=((255,72,52),(110,215,255),(70,150,255),(170,240,255)); DK=(18,18,34); LEG=(('Deep sea','deep_ocean'),('Sea','ocean'),('Warm sea','warm_ocean'),('Frozen sea','frozen_ocean'),('Grass','plains'),('Forest','forest'),('Savanna','savanna'),('Sand','desert'),('Red sand','badlands'),('Rock','stony_peaks'),('Snow','snowy_plains'))
def biomes(y,b,sea,x,M):                       # biome colors with relief; the sea blends from its shallow to its deep color
    N=K.table()[3]; col=np.array([COL[q][1] for q in N],np.float32); oc=np.array([q.endswith('ocean') for q in N]); b=b.astype(int); ok=sea&oc[b]; q=np.where(ok,b,-1)
    for _ in range(200):                       # sea cells with a land biome take the ocean next to them
        if not (sea&(q<0)).any(): break
        for a,z in ((0,1),(0,-1),(1,0),(-1,0)): q=np.where(sea&(q<0),np.roll(q,(a,z),(0,1)),q)
    b=np.where(sea&(q>=0),q,b); ix={v:i for i,v in enumerate(N)}; sh=np.arange(len(N)); dp=sh.copy()
    for i,v in enumerate(N):
        if oc[i]: w=v.replace('deep_',''); sh[i]=ix.get(w,i); dp[i]=ix.get(w.replace('minecraft:','minecraft:deep_'),i)
    c=slice(EDGE//STEP,(EDGE+VW)//STEP); up=lambda a,m: np.asarray(Image.fromarray(np.asarray(a,np.float32)).resize((M,M),m)); k=4; n=(EDGE+VW)//STEP-EDGE//STEP
    big=lambda a: np.asarray(Image.fromarray(np.clip(a,0,255).astype('uint8')).resize((n*k,n*k),Image.NEAREST).resize((M,M),Image.LANCZOS),np.float32)
    t=np.clip((58-y)/45,0,1)[...,None]; se=col[sh[b]]*(1-t)+col[dp[b]]*t; yy=up(y[c,c],Image.BICUBIC); gy,gx=np.gradient(yy,VW/M); sm=np.stack([up(blur(np.where(sea,se[...,i],0))[c,c]/np.maximum(blur(sea.astype(np.float32))[c,c],.05),Image.BICUBIC) for i in range(3)],-1)
    w=np.clip((up(blur(sea.astype(np.float32))[c,c],Image.BICUBIC)-.5)*4+.5,0,1)[...,None]; la=big(col[b][c,c])*(np.clip(1-(gx+gy)*.7,.66,1.22)*(.93+np.clip((yy-63)/500,0,.25)))[...,None]; return Image.fromarray(np.clip(la*(1-w)+sm*w,0,255).astype('uint8'))
def draw(x):
    no,s,R,st=x; y,b=ground_maps(s,P); y,b,sea,x=newsea(y,b,s); n=len(y); lake=np.zeros((n,n),bool); cv=[]; kd=[]; pd=[]
    for _,i,j,l,c,k,p in R: lake[i:i+l.shape[0],j:j+l.shape[1]]|=l; cv+=c; kd+=k; pd+=p
    r=dict(y=y,sea=sea,lake=lake,curves=cv,rivers=[((),k) for k in kd],ponds=[v for v in pd if v[3]]); M=2400; G=24; H=196; win=(EDGE,EDGE,VW); ch=chains(s,y,sea); im=biomes(y,b,sea,x,M) if st else ground(y,sea,M,win); Q=3; k=M*Q/VW; bg=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(bg)
    for wd,co in ((11,DK),(6,BR[0])) if st else ((6,RG),):
        for v in ch: q=[((b_-EDGE)*k,(a-EDGE)*k) for a,b_ in v]; d.line(q,fill=co,width=wd,joint='curve')
    im=im if st==1 else water(bg.resize((M,M),Image.LANCZOS),r,win,1.9,cols=BR[1:] if st else None,case=DK if st else None); out=Image.new('RGB',(M+2*G,H+M+G),BG); out.paste(im,(G,H)); d=ImageDraw.Draw(out); c=slice(EDGE//STEP,(EDGE+VW)//STEP); la=~sea[c,c]; A=np.bincount(label(~sea).ravel())*.0025; a=G+M/2-M*10000/VW; z=H+M/2-M*10000/VW; w=2*M*10000/VW
    for wd,co in ((7,(255,255,255)),(3,(20,20,20))): d.rectangle((a,z,a+w,z+w),outline=co,width=wd) if wd==3 else d.rectangle((a-2,z-2,a+w+2,z+w+2),outline=co,width=wd)
    inn=lambda v: ((v>=EDGE)&(v<EDGE+VW)).all(1); km=lambda V: sum((np.hypot(*np.diff(v,axis=0).T)*inn(v[:-1])).sum() for v in V if len(v)>1)/1e3
    how='Biomes in their colors, light and shade from the height' if st else 'Land and sea floor colored by height'
    d.text((G,14),f'Seed {no}, wide: '+('continents with mountain and river lines','biome colors','biome colors with mountain and river lines')[st],font=F(40,True),fill=INK); d.text((G,68),f'{s}. {VW:,} x {VW:,} blocks around 0, 0. {la.mean()*100:.0f} % land, {(x[c,c][sea[c,c]]>=1).mean()*100:.0f} % of the sea is deep. {how}. Worked out outside the game.',font=F(23),fill=INK2)
    if st!=1: d.text((G,100),f'{km(ch):,.0f} km of mountain chains, {km(cv):,.0f} km of rivers. Small ponds that stand alone are left out at this scale.',font=F(23),fill=INK2)
    X=G; lg=[(t,q) for t,q in zip(('Mountain chain','River','Lake','Pond at the end of a river'),BR if st else (RG,RC,LC,PC))] if st!=1 else []; N=K.table()[3]
    if st: bl=[(t,tuple(int(v) for v in COL['minecraft:'+q][1])) for t,q in LEG]
    if st:
        for t,q in bl: d.rounded_rectangle((X,146,X+26,170),4,fill=q,outline=(120,120,120)); d.text((X+33,144),t,font=F(21),fill=INK); X+=52+int(d.textlength(t,font=F(21)))
    for t,q in lg: d.rounded_rectangle((X,146,X+26,170),4,fill=q,outline=DK if st else None); d.text((X+33,144),t if not st else t.split(' at')[0],font=F(21),fill=INK); X+=52+int(d.textlength(t if not st else t.split(' at')[0],font=F(21)))
    d.rectangle((X,144,X+30,170),outline=(20,20,20),width=3); d.text((X+42,142),'Border of 10,000'+('. Dashed: underground. Lines are drawn wider than they are.' if st==0 else ''),font=F(21),fill=INK2); d.rectangle((G-1,H-1,G+M,H+M),outline=(120,120,120)); f=f'wide_seed_{no}'+('','_biomes','_biomes_lines')[st]+'.png'; out.point(lambda v: v&252 if v<252 else v).save(OUT+f,optimize=True)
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
        with Pool(3) as Q_:
            for o in Q_.imap(draw,[(17+i,s,[r[0:] for r in R if r[0]==s],q) for i,s in enumerate(SD) for q in ((1,2) if st=='biomes' else (0,))]): print(o,flush=True)
    print('%.0f s'%(time.time()-t))
