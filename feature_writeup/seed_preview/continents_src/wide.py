# SPDX-License-Identifier: GPL-3.0-only
from draw2 import *; import time
WS=80000; W2=WS+8000; T=800; SEEDS=[SEED,424242,3001,3002,3003,3004]
SET={'C':dict(z=1,p=.53,w=1000,g=300,gap=0),'D':dict(z=.85,p=.5,w=1000,g=300,gap=1000)}
PAL=np.array([(150,170,140),(214,96,77),(240,190,70),(120,80,160),(90,175,90),(230,130,180),(150,90,50),(245,240,225),(70,200,200)],float)
def bodies(m,least):
    L=label(m); u,inv=np.unique(L,return_inverse=True); L=inv.reshape(L.shape); A=np.bincount(L.ravel())*km; A[0]=0; ok=A>=least; new=np.zeros(len(A),int); new[ok]=np.argsort(np.argsort(-A[ok]))+1; return new[L],np.sort(A[ok])[::-1]
def contest(L,r):                          # sea or land within r of two different bodies: lowest and highest body number there
    n=L.max()+1.; hi=morph(np.where(L>0,L/n,-1).astype(np.float32),r,np.maximum); lo=morph(np.where(L>0,L/n,2).astype(np.float32),r,np.minimum); z=(hi>0)&(lo<1)&(hi>lo+1e-9); return z,np.rint(lo*n),np.rint(hi*n)
def world(seed,c,W=W2):
    a=raw(seed,W,f'W{seed}{c}',size=SET[c]['z']); s=SET[c]; m,k=make(a,s['p'],s['w']); m&=~(morph(k.astype(np.float32),s['g'],np.maximum)>.5)
    if s['gap']:
        z,_,_=contest(bodies(m,5)[0],s['gap']/2); m&=~(morph(z.astype(np.float32),s['gap']/2,np.maximum)>.5)
    return m[cc]
def job(x):
    seed,c=x; m=world(seed,c); L,A=bodies(m,20); z,lo,hi=contest(L,1500); E={}
    for i,j in np.unique(np.stack([lo[z],hi[z]],1),axis=0).astype(int): E.setdefault(i,set()).add(j); E.setdefault(j,set()).add(i)
    col=np.zeros(len(A)+1,int); used=np.zeros(9)
    for b in range(1,len(A)+1): f=[q for q in range(1,9) if q not in {col[n] for n in E.get(b,())}]; q=min(f,key=lambda q:used[q]) if f else 1; col[b]=q; used[q]+=1
    img=np.where(m[...,None],PAL[col[L]],B).astype('uint8'); g=np.median(chord(~m)); return x,Image.fromarray(img).resize((T,T),0),(m.mean(),A.max()/(m.sum()*km),len(A),np.median(A),chord(m)*STEP,chord(~m)*STEP)
def out(c,R,title,sub):
    X0,Y0,GX,GY=20,116,16,58; im=Image.new('RGB',(X0+3*(T+GX)+4,Y0+2*(T+GY)+4),BG); d=ImageDraw.Draw(im); d.text((20,14),title,font=F(28,True),fill=INK); d.text((20,52),sub,font=F(17),fill=INK2)
    d.rounded_rectangle((20,84,38,102),3,fill=tuple(int(v) for v in B)); d.text((46,83),'Sea',font=F(16),fill=INK); d.rounded_rectangle((110,84,128,102),3,fill=tuple(int(v) for v in PAL[0])); d.text((136,83),'Islands under 20 square kilometers',font=F(16),fill=INK); d.rectangle((470,84,488,102),outline=INK,width=2); d.text((496,83),'20,000 x 20,000 blocks, a border of 10,000, at 0, 0',font=F(16),fill=INK)
    for n,s in enumerate(SEEDS):
        x=X0+n%3*(T+GX); y=Y0+n//3*(T+GY); p,r=R[s,c]; im.paste(p,(x,y)); q=T*10000/WS; X,Y=x+T/2,y+T/2
        d.rectangle((X-q-1,Y-q-1,X+q+1,Y+q+1),outline=BG,width=4); d.rectangle((X-q,Y-q,X+q,Y+q),outline=INK,width=2)
        d.text((x,y+T+7),f'Seed {s}'+(' (measured world)' if s==SEED else '')+f': land {r[0]*100:.0f} %, {r[2]} bodies, largest {r[1]*100:.0f} % of all land',font=F(16),fill=INK2)
    im.quantize(64,dither=0).save(OUT+f'continent_wide_{c}.png',optimize=True)
if __name__=='__main__':
    t=time.time(); level(.5)
    with Pool(6) as P: R={x:(i,r) for x,i,r in P.imap_unordered(job,[(s,c) for s in SEEDS for c in SET])}
    for c in SET: print(c,' '.join('%.3g'%v for v in np.mean([R[s,c][1] for s in SEEDS],0)))
    sub='Each picture is 80,000 x 80,000 blocks. Neighboring landmasses have different colors.'
    out('C',R,'Setting C on six seeds: 53 % land before the cut, links under 1,000 blocks cut and widened',sub); out('D',R,'Setting D on the same seeds: continents at 85 % size, more sea, at least 1,000 blocks between landmasses',sub); print('%.0f s'%(time.time()-t))
