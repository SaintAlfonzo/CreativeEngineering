# SPDX-License-Identifier: GPL-3.0-only
from seeds16 import *
from dz import TS
s=-1432047310347215367; CX,CZ,WF=-250,-7250,1000; G=250                  # seed 9, a red desert; one value per 4 blocks, drawn per block
def nz(name,o,a,scale,cx=CX,cz=CZ,w=WF,g=G): f=D+'dp'; run([f"{f} {s} {o} {','.join(map(str,a))} {.25/scale} 0 0 {cx} {cz} {w} {g} raw {name}"]); r=np.fromfile(f,'<f4').reshape(g,g); os.remove(f); return r
big=lambda a,n=WF: np.asarray(Image.fromarray(np.asarray(a,np.float32)).resize((n,n),Image.BICUBIC))
def tectonic():                              # 0 to 0.105, in the unit of Tectonic's height curve
    w=2000; g=500; wp=big(nz('tectonic:dune/warp',-6,[1.3],.3)); n=nz('tectonic:dune/ridge',-8,[1,1.5,1.2,1,1],.4,w=w,g=g); I,J=np.mgrid[0:WF,0:WF].astype(np.float32); q=lambda v: (v+(w-WF)/2+wp*50/.4+.5)/(w/g)-.5
    i,j=q(I),q(J); a,b=i.astype(int),j.astype(int); u,v=i-a,j-b; m=(n[a,b]*(1-u)+n[a+1,b]*u)*(1-v)+(n[a,b+1]*(1-u)+n[a+1,b+1]*u)*v; return .105-.35*abs(-.3+np.clip(abs(m)-.05,0,.6))
def terralith():                             # blocks above ground; its own rule stands on sand at 63
    hb=nz('terralith:math/dune/height_boost',-10,[.2,.075],1); h=big(nz('terralith:math/dune/height',-6,[1,.5,.7,.625],.15)); tw=big(nz('terralith:math/dune/twist',-6,[.525,.25,.35],.2)); am=nz('terralith:math/dune/amount',-12,[1,.85],5)
    size=big(np.interp(am,(-1.1,-1,0,1,1.1),(.7,.75,1.7,.75,.7))); dh=1.6*(1+big(hb)-.6*abs(h+tw))**2; return np.maximum(54+(dh+size-1.75)/(6/266)-63,0)
def blk(a): return np.round(a)
def view(y,col,W=1240,H=560):
    ys=y
    for _ in range(3): ys=blur(ys)
    y=np.round(y)
    def sh(v,k): return np.roll(v,k,1)                # slanted view from the south, heights at true scale
    n=WF; im=np.zeros((H,W,3),np.float32)+np.array((206,222,240)); lo=y.min(); gy,gx=np.gradient(ys); lit=np.clip(.92+gx*.85-gy*.35,.42,1.22); shade=np.max([sh(ys,k)-k*.38 for k in range(3,90,3)],0)-ys; lit*=1-.3*np.clip(shade/3,0,1); lit*=1+.02*(y%2); rows=np.arange(H)[:,None]
    for z in range(n):
        d=z/n; k=.74+.5*d; xs=((np.arange(W)-W/2)/(W/n*k)+n/2); ix=np.clip(xs.astype(int),0,n-1); base=150+(H-150)*d**1.25*.98; top=base-(y[z,ix]-lo)*k*W/n*.95
        m=(rows>=top[None])&(xs>=0)[None]&(xs<n)[None]&(rows<base+(60 if z==n-1 else 40)); im[m]=np.broadcast_to((col*lit[z,ix][:,None])[None],(H,W,3))[m]
    return Image.fromarray(np.clip(im,0,255).astype('uint8'))
if __name__=='__main__':
    t0=time.time(); zc=np.load(f'{D}s16_{s}.npz'); x=(np.arange(G)*4+2+CX-WF/2+10000)/31.25-.5; zz=(np.arange(G)*4+2+CZ-WF/2+10000)/31.25-.5
    pick=lambda a: np.array([np.interp(x,np.arange(640),r) for r in np.array([np.interp(zz,np.arange(640),a[:,k]) for k in range(640)]).T]); c=pick(zc['c']).astype(np.float32); N=np.array(K.table()[3]); bi=zc['b'][int(zz[125]),int(x[125])]
    ev=K.Ev(s,f'{CX} {CZ} {WF} {G}','dq',given={'tectonic:overworld/continents':c.ravel()}); y0=big(128+128*(np.broadcast_to(ev('minecraft:overworld/offset'),G*G).reshape(G,G)+K.DEP)); print('biome in the middle',N[bi],'ground %.0f to %.0f'%(y0.min(),y0.max()))
    a=tectonic(); a=a*1.125*128; b=terralith(); print('Tectonic height %.1f max, median %.1f; Terralith %.1f max, median %.1f, covered %.2f'%(a.max(),np.median(a),b.max(),np.median(b),(b>0).mean())); a=np.maximum(a,0)
    A=[('Today: no dunes',y0),("Tectonic's dunes: long, low, winding ridges",y0+a),("Terralith's dunes: steep, sharp-crested hills",y0+b)]; col=np.array(COL['minecraft:desert'][1],float)
    PW,PH=1240,560; im=Image.new('RGB',(2*PW-260,150+3*(PH+64)),BG); d=ImageDraw.Draw(im); d.text((24,16),'What the two kinds of dunes look like',font=F(36,True),fill=INK); d.text((24,66),'The same 1,000 x 1,000 blocks of desert (seed 9, x -250, z -7,250), drawn from the formulas and noises of the two mods. Views at true scale.',font=F(20),fill=INK2)
    d.text((24,94),"Drawn as if dunes were allowed on this whole desert. Terralith's stand on sand at sea level in its own rule; here they stand on today's ground.",font=F(20),fill=INK2)
    for k,(n,y) in enumerate(A):
        Y=150+k*(PH+64); d.text((24,Y-8),n,font=F(24,True),fill=INK); im.paste(view(y,col),(24,Y+30)); X=PW+60; w=im.width-X-30; d.text((X,Y+30),'Cut through the middle, west to east, heights stretched %.1f times'%((PH-110)/150*WF/(w-44)),font=F(18,True),fill=INK2); r=blk(y[500]); lo,hi=50,200; sy=lambda v: Y+PH-10-(v-lo)/(hi-lo)*(PH-110); 
        for v in (63,100,150,200): d.line((X+44,sy(v),X+w,sy(v)),fill=(222,222,218)); d.text((X,sy(v)-11),str(v) if v!=63 else '63',font=F(17),fill=INK2)
        pts=[(X+44+i*(w-44)/WF,sy(v)) for i,v in enumerate(r)]; d.polygon([(X+44,sy(lo))]+pts+[(X+w,sy(lo))],fill=(226,208,150)); d.line(pts,fill=(140,108,40),width=3)
        if k: g=[(X+44+i*(w-44)/WF,sy(v)) for i,v in enumerate(blk(y0[500]))]; d.line(g,fill=(80,80,80),width=2); d.text((X+44,Y+58),'gray line: today\'s ground',font=F(17),fill=INK2)
        q=y-y0; print(n,'height over ground: max %.0f'%q.max(), 'steepest 1%% slope %.2f'%np.quantile(np.hypot(*np.gradient(blur(y))),.99))
    im.save(OUT+'dunes_two_kinds.png',optimize=True); print('%.0f s'%(time.time()-t0))
