# SPDX-License-Identifier: GPL-3.0-only
from route import *
import pickle; from PIL import ImageFilter
HC=[(40,(150,176,120)),(64,(172,196,140)),(90,(200,208,156)),(120,(222,212,164)),(160,(212,184,140)),(200,(196,160,130)),(240,(236,232,228))]; RC=(20,84,205); LC=(16,60,150); PC=(60,170,245); TUNNEL=110
def ground(y,sea,M,win):                      # height colors with relief for a square window (blocks from the corner)
    x0,z0,w=win; ii=(np.arange(M)+.5)*w/M; f=lambda a: Image.fromarray(np.asarray(a,np.float32)).transform((M,M),Image.AFFINE,(w/M/STEP,0,x0/STEP,0,w/M/STEP,z0/STEP),Image.BICUBIC)
    yy=np.asarray(f(y)); se=np.clip((np.asarray(f(blur(sea.astype(np.float32))))-.5)*4+.5,0,1)[...,None]; g=np.stack([np.interp(yy,[h for h,_ in HC],[q[k] for _,q in HC]) for k in range(3)],-1); gy,gx=np.gradient(yy,w/M); g*=np.clip(1-(gx+gy)*.7,.68,1.22)[...,None]; dp=np.clip((62-yy)/60,0,1)[...,None]
    g=g*(1-se)+(np.array((150,190,222))*(1-dp)+np.array((84,124,176))*dp)*se; return Image.fromarray(np.clip(g,0,255).astype('uint8'))
def water(im,r,win,minw=2.2,Q=3,cols=None,case=None):             # rivers with their real width where it can be seen; drawn large and scaled down for soft edges
    M=im.width; x0,z0,w=win; k=M*Q/w; big=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(big); lk=Image.fromarray((np.clip(blur(r['lake'].astype(np.float32)),0,1)*255).astype('uint8')).transform((M*Q,M*Q),Image.AFFINE,(1/k/STEP,0,x0/STEP,0,1/k/STEP,z0/STEP),Image.BICUBIC).point(lambda v: 255 if v>118 else 0)
    rc,lc,pc=cols or (RC,LC,PC)
    for c0,gw in ([(case,1.7*Q)] if case else [])+[(rc,0)]:      # case: a dark edge around all water
        for (path,kd),cv in zip(r['rivers'],r['curves']):
            c=(cv-np.array((z0,x0)))*k; n=len(c); wd=np.interp(np.linspace(0,1,n),(0,.12,1),(24,20,16) if kd.startswith('arm') else (52,36,26) if kd!='sea' else (52,34,34)); 
            if kd=='sea': wd=np.maximum(wd,np.interp(np.linspace(0,1,n),(.88,1),(30,52)))
            i=np.clip((cv/STEP).astype(int),0,len(r['y'])-1); h=np.where(r['lake'][i[:,0],i[:,1]],0,r['y'][i[:,0],i[:,1]]); e=np.ones(25)/25; h=np.convolve(np.pad(h,12,'edge'),e,'valid') if n>25 else h; un=h>TUNNEL; tp=np.clip((1-np.linspace(0,1,n))/.4,0,1)**.7 if kd.endswith('dry') else np.ones(n)
            for g,(a,b,v) in enumerate(zip(c[:-1],c[1:],wd)):
                if un[g] and g%16>8: continue      # underground: dashed
                v=max(v*k,minw*Q)*max(tp[g],.22)+gw; d.line((a[1],a[0],b[1],b[0]),fill=c0,width=int(round(v))); d.ellipse((b[1]-v/2,b[0]-v/2,b[1]+v/2,b[0]+v/2),fill=c0)
    if case: big.paste(case,(0,0),lk.filter(ImageFilter.MaxFilter(7)))
    big.paste(lc,(0,0),lk)
    for i,j,q,e in r['ponds']: x,y=((j+.5)*STEP-x0)*k,((i+.5)*STEP-z0)*k; q=max(q*k,(4.4 if e else 1.6)*Q); d.ellipse((x-q*1.15-Q,y-q*.85-Q,x+q*1.15+Q,y+q*.85+Q),fill=case) if case else None; d.ellipse((x-q*1.15,y-q*.85,x+q*1.15,y+q*.85),fill=pc)
    return big.resize((M,M),Image.LANCZOS)
def oldwater(s,M,win):                        # today's rivers for the same place
    f=f'{D}old_{s}_{win[0]}_{win[2]}.npy'; n=640
    x0,z0,w=win; cx,cz=x0+w/2-WB/2,z0+w/2-WB/2; e=K.Ev(s,f'{cx:.0f} {cz:.0f} {w} {M}',f'ol{s}').fetch(['minecraft:ridge','minecraft:erosion']); r=e('tectonic:overworld/ridges').reshape(M,M); te=e('tectonic:overworld/erosion').reshape(M,M)
    for _ in range(4): r=blur(r)
    gy,gx=np.gradient(r); return np.clip(1.6-abs(r)/np.maximum(np.hypot(gx,gy),1e-9),0,1)*(abs(te)>.25)
