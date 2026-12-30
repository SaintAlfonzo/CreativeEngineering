# SPDX-License-Identifier: GPL-3.0-only
from links import *; from multiprocessing import Pool; from PIL import Image,ImageDraw,ImageFont
OUT='feature_writeup/seed_preview/'; INK,INK2,BG=(25,25,25),(96,96,96),(255,255,255); G,B,C=(np.array(v,float) for v in ((74,145,58),(38,98,196),(240,140,30)))
F=lambda s,b=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
W=48000; M=80; cc=(slice(M,-M),)*2; PS=(.568,.55,.53); LK=(0,600,800,1000); km=(STEP/1000)**2
def make(a,p,w,kind='links'):
    t=level(p); m=a>=t; i=isles(a)
    if not w: return m|i,np.zeros_like(m)
    o=opened(a,w/2)>=t; k=links(m,o) if kind=='links' else m&~o; return (m&~k)|i,k&~i
def num(x):
    seed,p,w,kind=x; a=raw(seed,W,f'n{seed}'); base=(a>=level(.568))|isles(a); m,k=make(a,p,w,kind); m,k,base=m[cc],k[cc],base[cc]; A,_,_=pieces(m); return x,(m.mean(),(m!=base).mean(),A.max()/A.sum(),(A*km>=20).sum(),chord(m)*STEP,chord(~m)*STEP,k.mean())
def pic(m,k=None,T=600):
    c=np.where(m[...,None],G,B); 
    if k is not None: c=np.where(k[...,None],C,c)
    return Image.fromarray(c.astype('uint8')).resize((T,T),Image.BOX if T<800 else 0)
def sheet(name,title,sub,cols,rows,cell,T=600,cutkey=False):
    X0,Y0,GX,GY=(150 if rows[0] else 20),(150 if any(cols) else 116),16,58; im=Image.new('RGB',(X0+len(cols)*(T+GX)+8,Y0+len(rows)*(T+GY)+6),BG); d=ImageDraw.Draw(im)
    d.text((20,14),title,font=F(26,True),fill=INK); d.text((20,50),sub,font=F(16),fill=INK2); x=20
    for c,t in (((G,'Land'),(B,'Sea')) if 'separate' not in sub else ((B,'Sea'),))+(((C,'Land that is cut'),) if cutkey else ()): d.rounded_rectangle((x,82,x+18,100),3,fill=tuple(int(v) for v in c)); d.text((x+26,82),t,font=F(15),fill=INK); x+=100
    x+=60*cutkey; d.rectangle((x,82,x+18,100),outline=INK,width=2); d.text((x+26,82),'16,000 x 16,000 blocks, a border of 8,000',font=F(15),fill=INK)
    for j,c in enumerate(cols): d.text((X0+j*(T+GX)+T/2,Y0-18),c,font=F(18,True),fill=INK,anchor='ms')
    for i,r in enumerate(rows):
        y=Y0+i*(T+GY)
        for n,t in enumerate(r): d.text((20,y+T/2-24+n*24),t,font=F(17 if n==0 else 14,n==0),fill=INK if n==0 else INK2)
        for j in range(len(cols)):
            p,cap,today=cell(i,j); x=X0+j*(T+GX); im.paste(p,(x,y)); q=T/2*16000/40000; X,Y=x+T/2,y+T/2
            d.rectangle((X-q-1,Y-q-1,X+q+1,Y+q+1),outline=BG,width=4); d.rectangle((X-q,Y-q,X+q,Y+q),outline=INK,width=2)
            if today: d.rectangle((x-5,y-5,x+T+4,y+T+4),outline=(214,48,49),width=5)
            d.text((x,y+T+7),cap,font=F(15),fill=INK2)
    im.quantize(64,dither=0).save(OUT+name,optimize=True)
cap=lambda r: f'largest piece {r[2]*100:.0f} %, {r[3]:.0f} bodies, land {r[4]/1000:.1f}k, sea {r[5]/1000:.1f}k across'
def grid(x):
    seed,name,title,N=x; a=raw(seed,W,f'g{seed}')
    sheet(name,title,'40,000 x 40,000 blocks. Left to right: a little more sea. Top to bottom: thin links between larger bodies are cut. Numbers: averages of 12 seeds.',
      ['57 % land (today)','55 % land','53 % land'],[('Links stay',)]+[('Links cut',f'under {w} wide') for w in LK[1:]],lambda i,j:(pic(make(a,PS[j],LK[i])[0][cc]),cap(N[PS[j],LK[i],'links']),i==0 and j==0))
def what(x):
    seed,N=x; a=raw(seed,W,f'w{seed}'); I=[(.568,0,'links'),(.55,800,'links'),(.55,800,'all')]
    def cell(i,j):
        p,w,k=I[j]; m,c=make(a,p,w,k); return pic(m[cc],c[cc],800),cap(N[p,w,k])+(f', cut {N[p,w,k][6]*100:.1f} %' if j else ''),j==0
    sheet('continent_links_what_goes.png','What is cut','Seed of the measured world, 40,000 x 40,000 blocks. Middle and right: 55 % land before the cut, links under 800 blocks.',['Today','Only links between two bodies','All thin land: links, headlands, small islands'],[()],cell,800,True)
if __name__=='__main__':
    level(.5); K=[(p,w,'links') for p in PS for w in LK]+[(.55,800,'all')]
    with Pool(4) as P:
        R={}
        for x,r in P.imap_unordered(num,[(s,)+k for s in range(3000,3012) for k in K],chunksize=4): R.setdefault(x[1:],[]).append(r)
        N={k:np.mean(v,0) for k,v in R.items()}
        for k in K: print(k,' '.join('%.3g'%v for v in N[k]))
        j=[P.apply_async(grid,((SEED,'continent_links.png','Today\'s continents with thin links cut: seed of the measured world',N),)),P.apply_async(grid,((424242,'continent_links_seed2.png','Today\'s continents with thin links cut: another seed',N),)),P.apply_async(what,((SEED,N),))]
        [x.get() for x in j]
