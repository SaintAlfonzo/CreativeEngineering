# SPDX-License-Identifier: GPL-3.0-only
from route import *
import pickle
HC=[(40,(150,176,120)),(64,(172,196,140)),(90,(200,208,156)),(120,(222,212,164)),(160,(212,184,140)),(200,(196,160,130)),(240,(236,232,228))]; RC=(20,84,205); LC=(16,60,150); PC=(60,170,245)
def ground(y,sea,M,win):                      # height colors with relief for a square window (blocks from the corner)
    x0,z0,w=win; ii=(np.arange(M)+.5)*w/M; f=lambda a: Image.fromarray(np.asarray(a,np.float32)).transform((M,M),Image.AFFINE,(w/M/STEP,0,x0/STEP,0,w/M/STEP,z0/STEP),Image.BICUBIC)
    yy=np.asarray(f(y)); se=np.clip((np.asarray(f(blur(sea.astype(np.float32))))-.5)*4+.5,0,1)[...,None]; g=np.stack([np.interp(yy,[h for h,_ in HC],[q[k] for _,q in HC]) for k in range(3)],-1); gy,gx=np.gradient(yy,w/M); g*=np.clip(1-(gx+gy)*.7,.68,1.22)[...,None]; dp=np.clip((62-yy)/60,0,1)[...,None]
    g=g*(1-se)+(np.array((150,190,222))*(1-dp)+np.array((84,124,176))*dp)*se; return Image.fromarray(np.clip(g,0,255).astype('uint8'))
def water(im,r,win,minw=2.2,Q=3):             # rivers with their real width where it can be seen; drawn large and scaled down for soft edges
    M=im.width; x0,z0,w=win; k=M*Q/w; big=im.resize((M*Q,M*Q),Image.BICUBIC); d=ImageDraw.Draw(big); lk=Image.fromarray((np.clip(blur(r['lake'].astype(np.float32)),0,1)*255).astype('uint8')).transform((M*Q,M*Q),Image.AFFINE,(1/k/STEP,0,x0/STEP,0,1/k/STEP,z0/STEP),Image.BICUBIC).point(lambda v: 255 if v>118 else 0)
    met=[p[-1] for p,kd in r['rivers']]
    for path,kd in r['rivers']:
        c=(curve(path,r['bend'])-np.array((z0,x0)))*k; n=len(c); wd=np.interp(np.linspace(0,1,n),(0,.12,1),(52,36,26) if kd!='sea' else (52,34,34)); 
        if kd=='sea': wd=np.maximum(wd,np.interp(np.linspace(0,1,n),(.88,1),(30,52)))
        for a,b,v in zip(c[:-1],c[1:],wd): v=max(v*k,minw*Q); d.line((a[1],a[0],b[1],b[0]),fill=RC,width=int(round(v))); d.ellipse((b[1]-v/2,b[0]-v/2,b[1]+v/2,b[0]+v/2),fill=RC)
    big.paste(LC,(0,0),lk)
    for i,j,q,e in r['ponds']: x,y=((j+.5)*STEP+r['bend'][1][i,j]*e-x0)*k,((i+.5)*STEP+r['bend'][0][i,j]*e-z0)*k; q=max(q*k,(3.4 if e else 1.6)*Q); d.ellipse((x-q*1.15,y-q*.85,x+q*1.15,y+q*.85),fill=PC)
    return big.resize((M,M),Image.LANCZOS)
def oldwater(s,M,win):                        # today's rivers for the same place
    f=f'{D}old_{s}_{win[0]}_{win[2]}.npy'; n=640
    x0,z0,w=win; cx,cz=x0+w/2-WB/2,z0+w/2-WB/2; e=K.Ev(s,f'{cx:.0f} {cz:.0f} {w} {M}',f'ol{s}').fetch(['minecraft:ridge','minecraft:erosion']); r=e('tectonic:overworld/ridges').reshape(M,M); te=e('tectonic:overworld/erosion').reshape(M,M)
    for _ in range(4): r=blur(r)
    gy,gx=np.gradient(r); return np.clip(1.6-abs(r)/np.maximum(np.hypot(gx,gy),1e-9),0,1)*(abs(te)>.25)
