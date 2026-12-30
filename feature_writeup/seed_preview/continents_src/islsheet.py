# SPDX-License-Identifier: GPL-3.0-only
from look import *; import time
Q={'no':(0,0,0),'gentle':(.2,-.06,200),'strong':(.35,-.13,200)}; NM={'no':'islands as they are','gentle':'gently clumped','strong':'strongly clumped'}
def wk(x):
    s,c=x; st=base(s,c,W2); n=swell(s,c,W2,1,'f'); r={}
    for q,v in Q.items():
        m=clump(st,n,*v); A,_,_=pieces(m); A=A*km; I=A[A<20]; big=st[1][cc]&(st[3][cc]==0)
        r[q]=(paint(m),((I<.1).sum(),((I>=.1)&(I<1)).sum(),((I>=1)&(I<5)).sum(),(I>=5).sum(),(A>=20).sum(),(np.sort(I)[::-1].cumsum()>=I.sum()/2).argmax() and np.sort(I)[::-1][(np.sort(I)[::-1].cumsum()>=I.sum()/2).argmax()],m.mean()*100,(np.sort(A)[-1]/A.sum())*100))
    return x,r
def sheet3(name,title,sub,cells,cols,W,T):
    n=len(cells); X0,Y0,GX,GY=20,116,16,58; im=Image.new('RGB',(X0+cols*(T+GX)+4,Y0+(n//cols)*(T+GY)+4),BG); d=ImageDraw.Draw(im); d.text((20,14),title,font=F(28,True),fill=INK); d.text((20,52),sub,font=F(17),fill=INK2); x=20
    for c,t in ((B,'Sea'),(CL[0],'Landmass, 20 km² and up'),(CL[3],'Large island, 5 to 20 km²'),(CL[2],'Medium, 1 to 5 km²'),(CL[1],'Small, under 1 km²')):
        d.rounded_rectangle((x,84,x+18,102),3,fill=tuple(int(v) for v in c)); d.text((x+26,83),t,font=F(16),fill=INK); x+=60+int(d.textlength(t,font=F(16)))
    d.rectangle((x,84,x+18,102),outline=INK,width=2); d.text((x+26,83),'border of 10,000 at 0, 0',font=F(16),fill=INK)
    for i,(p,t) in enumerate(cells):
        x=X0+i%cols*(T+GX); y=Y0+i//cols*(T+GY); h=p.shape[0]; k=int(W/STEP/2); p=p[h//2-k:h//2+k,h//2-k:h//2+k]; im.paste(Image.fromarray(p).resize((T,T),Image.BOX),(x,y)); q=T*10000/W; X,Y=x+T/2,y+T/2
        d.rectangle((X-q-1,Y-q-1,X+q+1,Y+q+1),outline=BG,width=4); d.rectangle((X-q,Y-q,X+q,Y+q),outline=INK,width=2); d.text((x,y+T+7),t,font=F(16),fill=INK2)
    im.quantize(64,dither=0).save(OUT+name,optimize=True)
if __name__=='__main__':
    t=time.time(); level(.5)
    with Pool(6) as P: R=dict(P.imap_unordered(wk,[(s,c) for s in SEEDS for c in SET]))
    print('per map: specks<.1 small<1 medium large | landmasses | typical island km2 | land % | largest %')
    for c in SET:
        for q in Q: print(c,q,' '.join('%6.1f'%v for v in np.mean([R[s,c][q][1] for s in SEEDS],0)))
    sub='Islands only: the landmasses and their coasts are the same in every picture of a row.'
    sheet3('continent_islands.png','Clumped islands, setting C','40,000 x 40,000 blocks. '+sub,[(R[s,'C'][q][0],f'Seed {s}: {NM[q]}') for s in (SEEDS[0],3001) for q in Q],3,40000,800)
    for c in SET: sheet3(f'continent_islands_wide_{c}.png',f'Setting {c} with strongly clumped islands on six seeds','Each picture is 80,000 x 80,000 blocks.',[(R[s,c]['strong'][0],f'Seed {s}'+(' (measured world)' if s==SEED else '')+f": land {R[s,c]['strong'][1][6]:.0f} %") for s in SEEDS],3,80000,800)
    print('%.0f s'%(time.time()-t))
