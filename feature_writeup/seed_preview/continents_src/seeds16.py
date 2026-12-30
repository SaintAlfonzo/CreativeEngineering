# SPDX-License-Identifier: GPL-3.0-only
import sys,os; H=os.path.dirname(os.path.abspath(__file__)); sys.path[:0]=[H,os.path.dirname(H)+'/viz']
from islsheet import *; import climate as K; from colors import COL; import secrets,time,json
DEEP=os.environ.get('DEEP')=='1'; TAG='d16' if DEEP else 's16'     # DEEP=1: the first look, where the swell also pushes the open sea down
NAMES=json.load(open(D+'names.json')) if os.path.exists(D+'names.json') else []
MG=6000; WB=int(os.environ.get('WB',20000+2*MG)); NF=640; FP=20000/NF     # border square plus margin for the shape steps; blocks per point of the picture
def blur(a):
    for ax in (0,1): a=(np.roll(a,1,ax)+2*a+np.roll(a,-1,ax))/4
    return a
def up(a):                                      # 50-block grid with margin -> 25-block picture
    x=(np.arange(NF)*FP+FP/2+MG)/STEP-.5; i=x.astype(int); u=(x-i).astype(np.float32); a=a[i]*(1-u[:,None])+a[i+1]*u[:,None]; return a[:,i]*(1-u)+a[:,i+1]*u
def far(m):                                     # rough distance in blocks to the nearest True, up to 1,500
    d=np.full(m.shape,1500.,np.float32)
    for r in (1200,900,600,300,150): d[morph(m.astype(np.float32),r,np.maximum)>.5]=r
    d[m]=0; return d
def shape(seed):                                # change of the raw number that gives setting D with strongly clumped islands
    f,m,rare,w=base(seed,'D',WB); n=np.clip(swell(seed,'D',WB,1,'s'),-2.2,2.2); A,b,join=Q['strong']; sw=(A*n+b)*w; new=(f+sw>=0)&(w>0); x=new.astype(np.float32)
    new|=(morph(morph(x,join,np.maximum),join,np.minimum)>.5)&(w>0); land=(m&(w==0))|new; g=f+(sw if DEEP else np.maximum(sw,0)); tgt=np.where(land,np.maximum(g,.02),np.where(g>=0,-.02-.3*far(land)/1500,g)); return blur(tgt-f)
def one(seed):
    t=level(SET['D']['p']); d=up(shape(seed)); a=raw25(seed,SET['D']['z'])+d; U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; T0=.568
    rk=np.where(a>=t,1-(1-F)/p*T0,F/lo*(1-T0)); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32)
    ev=K.Ev(seed,f'0 0 20000 {NF}',f'{TAG}{seed}',given={'minecraft:overworld/continents':c.ravel()}).fetch(NAMES); T,y=K.params(ev); Tb=K.table(); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),Tb,NF).reshape(NF,NF); y=y.reshape(NF,NF); N=Tb[3]; np.savez_compressed(f'{D}{TAG}_{seed}.npz',b=b.astype(np.uint8),y=y.astype(np.float32),t=T[:,0].reshape(NF,NF).astype(np.float32),c=T[:,2].reshape(NF,NF).astype(np.float32)); return seed
def draw(seed):
    z=np.load(f'{D}{TAG}_{seed}.npz'); b,y,te,c=z['b'].astype(int),z['y'],z['t'],z['c']; N=K.table()[3]
    rgb=np.array([COL[q][1] for q in N],float); oc=np.array(['ocean' in q or q.endswith('river') for q in N])[b]; low=~oc&(y<50)&(not DEEP); sea=np.array([N.index('minecraft:'+q) for q in ('frozen_ocean','cold_ocean','ocean','lukewarm_ocean','warm_ocean')])[np.digitize(te,(-.45,-.15,.2,.55))]; b=np.where(low,sea,b); oc|=low; gy,gx=np.gradient(y,FP); lit=np.where(oc,np.clip(1-(63-y)/220,.7,1),np.clip(1-(gx+gy)*1.1,.65,1.25)*(.92+np.clip((y-63)/500,0,.25)))
    u,cnt=np.unique(b,return_counts=True); land=~np.array(['ocean' in q for q in N])[b]; A,_,_=pieces(land); return seed,Image.fromarray(np.clip(rgb[b]*lit[...,None],0,255).astype('uint8')),(land.mean(),(cnt>=8).sum(),A.max()*(FP/1000)**2,((c<-.455).mean(),(c<-1.05).mean(),low.mean()))
def raw25(seed,z):
    f=f'{D}f25_{TAG}{seed}'; run([f'{f} {seed} -10 1,1,2,2,1,1,0,0 {z} 0 0 0 0 20000 {NF} raw']); r=np.fromfile(f,'<f4').reshape(NF,NF); os.remove(f); return r
import links as _l
if __name__=='__main__' or True:
    level(.5); Q_ALL=_l.Q
if __name__=='__main__':
    t=time.time(); sf=D+'seeds16.txt'
    if not os.path.exists(sf): open(sf,'w').write('\n'.join(str(secrets.randbits(64)-2**63) for _ in range(16)))
    SD=[int(v) for v in open(sf).read().split()][:int(sys.argv[1]) if len(sys.argv)>1 else 16]
    todo=[s for s in SD if not os.path.exists(f'{D}{TAG}_{s}.npz')]
    with Pool(5) as P: P.map(one,todo,chunksize=1); print('worked out %d in %.0f s'%(len(todo),time.time()-t),flush=True); R=P.map(draw,SD)
    TT=640; X0,Y0,GX,GY=20,122,16,62; im=Image.new('RGB',(X0+4*(TT+GX)+4,Y0+-(-len(SD)//4)*(TT+GY)+4),BG); d=ImageDraw.Draw(im)
    d.text((20,14),'16 new random seeds with the new continents, in biome colors',font=F(30,True),fill=INK); d.text((20,54),'Each picture is the whole world inside a border of 10,000: 20,000 x 20,000 blocks around 0, 0. Setting D, strongly clumped islands'+(', deeper seas with more rare islands.' if DEEP else '.'),font=F(18),fill=INK2); x=20
    for q,n in (('minecraft:deep_ocean','Deep sea'),('minecraft:ocean','Sea'),('minecraft:warm_ocean','Warm sea'),('minecraft:plains','Grass'),('minecraft:forest','Forest'),('minecraft:savanna','Savanna'),('minecraft:desert','Sand'),('minecraft:badlands','Red sand'),('minecraft:stony_peaks','Rock'),('minecraft:snowy_plains','Snow')):
        d.rounded_rectangle((x,88,x+20,108),3,fill=tuple(int(v) for v in COL[q][1]),outline=(120,120,120)); d.text((x+28,88),n,font=F(17),fill=INK); x+=66+int(d.textlength(n,font=F(17)))
    for i,(s,p,r) in enumerate(R):
        x=X0+i%4*(TT+GX); y=Y0+i//4*(TT+GY); im.paste(p.resize((TT,TT),Image.LANCZOS),(x,y)); d.rectangle((x-1,y-1,x+TT,y+TT),outline=(120,120,120)); d.line((x+TT/2-7,y+TT/2,x+TT/2+7,y+TT/2),fill=(214,48,49),width=3); d.line((x+TT/2,y+TT/2-7,x+TT/2,y+TT/2+7),fill=(214,48,49),width=3)
        d.text((x,y+TT+5),f'{i+1}   seed {s}',font=F(18,True),fill=INK); d.text((x,y+TT+29),f'{r[0]*100:.0f} % land, {r[1]} biomes, largest landmass {r[2]:.0f} km²',font=F(16),fill=INK2)
    im.quantize(256).save(OUT+('seeds_16_deep_sea.png' if DEEP else 'seeds_16.png'),optimize=True) if len(SD)==16 else im.save(S+'/try16.png'); print('%.0f s'%(time.time()-t),*['%.2f land, %d biomes, %.0f km2, deep %.3f rare %.3f drowned %.3f'%(*r[:3],*r[3]) for _,_,r in R],sep='\n')
