# SPDX-License-Identifier: GPL-3.0-only
import seeds16 as Z; from seeds16 import *; from collections import Counter
CX,CZ,WF,NP=5000,3000,10000,1000; PX=WF//NP; SD9=-1432047310347215367
def work():
    f=f'{D}feat.npz'
    if os.path.exists(f): return np.load(f)
    x0=lambda c: (c-WF/2+np.arange(NP)*PX+PX/2+WB/2)/STEP-.5
    a=shape(SD9); i=x0(CZ); j=x0(CX); I,J=i.astype(int),j.astype(int); u,v=(i-I)[:,None],(j-J)[None]
    d=(a[I][:,J]*(1-u)*(1-v)+a[I+1][:,J]*u*(1-v)+a[I][:,J+1]*(1-u)*v+a[I+1][:,J+1]*u*v).astype(np.float32)
    g=D+'featraw'; run([f"{g} {SD9} -10 1,1,2,2,1,1,0,0 {SET['D']['z']} 0 0 {CX} {CZ} {WF} {NP} raw"]); a=np.fromfile(g,'<f4').reshape(NP,NP)+d
    t=level(SET['D']['p']); U=np.array(Q_ALL); F=np.searchsorted(U,a)/len(U); p=SET['D']['p']; lo=1-p; T0=.568; rk=np.where(a>=t,1-(1-F)/p*T0,F/lo*(1-T0)); rk=np.where(F<.0053,F,rk); c=np.interp(rk,np.linspace(0,1,len(U)),U).astype(np.float32)
    ev=K.Ev(SD9,f'{CX} {CZ} {WF} {NP}','feat',given={'minecraft:overworld/continents':c.ravel()}).fetch(NAMES); T,y=K.params(ev); b=K.biomes_fast(np.trunc(T*1e4).astype(np.float32),K.table(),NP)
    q=lambda v: np.broadcast_to(v,NP*NP).reshape(NP,NP).astype(np.float32); np.savez(f,b=b.reshape(NP,NP),y=q(y),r=q(ev('tectonic:overworld/ridges')),e=q(ev('tectonic:overworld/erosion')),c=q(ev('tectonic:overworld/continents')),t=q(T[:,0])); return np.load(f)
if __name__=='__main__':
    t=time.time(); z=work(); b,y,r,e,c,te=(z[k] for k in 'byrect'); N=K.table()[3]; nm=np.array(N); print('%.0f s'%(time.time()-t)); rv=np.isin(nm[b],['minecraft:river','minecraft:frozen_river','terralith:warm_river']); oc=np.char.find(nm[b],'ocean')>=0
    land=~oc; wet=y<62; print('land %.2f river biome %.3f of it, with ground under the water line %.2f; wet and not river %.4f; height max %.0f, 1%% over %.0f'%(land.mean(),(rv&land).sum()/land.sum(),(rv&wet).sum()/max(1,rv.sum()),(wet&land&~rv).sum()/land.sum(),y.max(),np.quantile(y[land],.99)))
    from links import label
    sea=oc|((np.char.find(nm[b],'ocean')<0)&(y<50)); water=wet|rv|sea; ug=(abs(r)<.048)&(abs(e)<.27)&(c>=-.15)&~water&(y>76)
    Ls=label(sea); cs=np.bincount(Ls.ravel()); edge=np.unique(np.r_[Ls[0],Ls[-1],Ls[:,0],Ls[:,-1]]); basin=sea&(cs[Ls]<10000)&~np.isin(Ls,edge); sea&=~basin      # closed sea basins under 1 square kilometer
    val=wet&~sea&~basin&(abs(r)<.12); riv=(rv&(y<63))|val; bed=rv&~riv; inl=(wet|basin)&~sea&~riv; Lk=label(inl); cnt=np.bincount(Lk.ravel()); cnt[0]=0; bch=morph(sea.astype(np.float32),3*STEP,np.maximum)>.5; shore=np.unique(Lk[bch]); inl&=~(np.isin(Lk,shore)&(cnt[Lk]<400)); lake=inl&(cnt[Lk]>=60); pond=inl&~lake&(cnt[Lk]>=4); cnt=np.bincount(np.where(lake|pond,Lk,0).ravel()); cnt[0]=0
    s3=y
    for _ in range(5): s3=blur(s3)
    g=lambda k,ax: s3-np.maximum(np.roll(s3,k,ax),np.roll(s3,-k,ax)); lowr=lambda k,ax: np.minimum(s3-np.roll(s3,k,ax),s3-np.roll(s3,-k,ax))
    dg=lambda k,q: np.minimum(s3-np.roll(np.roll(s3,k,0),q*k,1),s3-np.roll(np.roll(s3,-k,0),-q*k,1)); K9=9; prom=np.maximum.reduce([lowr(K9,0),lowr(K9,1),dg(7,1),dg(7,-1)]); near=np.maximum.reduce([lowr(1,0),lowr(1,1),dg(1,1),dg(1,-1)]); crest=(prom>9)&(near>=0)&(s3>120)&~water; crest[:12]=crest[-12:]=False; crest[:,:12]=crest[:,-12:]=False
    L=label(crest); cn=np.bincount(L.ravel()); crest&=cn[L]>=60
    n3=-s3; lowr2=lambda k,ax: np.minimum(n3-np.roll(n3,k,ax),n3-np.roll(n3,-k,ax)); dg2=lambda k,q: np.minimum(n3-np.roll(np.roll(n3,k,0),q*k,1),n3-np.roll(np.roll(n3,-k,0),-q*k,1))
    g3y,g3x=np.gradient(s3,PX)
    sink=(np.maximum.reduce([lowr2(K9,0),lowr2(K9,1),dg2(7,1),dg2(7,-1)])>7)&(np.maximum.reduce([lowr2(1,0),lowr2(1,1),dg2(1,1),dg2(1,-1)])>=0)&~water&(abs(r)>.06)&(morph(water.astype(np.float32),3*STEP,np.maximum)<.5); sink[:12]=sink[-12:]=False; sink[:,:12]=sink[:,-12:]=False
    s5=s3
    for _ in range(20): s5=blur(s5)
    g5=np.hypot(*np.gradient(s5,PX)); flat=((g5<.17)&(s3>95)&~water).astype(np.float32); flat=morph(morph(flat,4*STEP,np.maximum),4*STEP,np.minimum); flat=morph(morph(flat,9*STEP,np.minimum),9*STEP,np.maximum)>.5; Lp=label(flat); plat=flat&(np.bincount(Lp.ravel())[Lp]>=1500)      # high flat land from 0.15 square kilometers
    gy,gx=np.gradient(y,PX); sl=np.hypot(gx,gy); cliff=(sl>1.3)&~water
    V=4; M=NP*V; X0,Y0=40,330                    # picture pixels per measured point; the data stay the same
    big=lambda a: np.asarray(Image.fromarray(np.asarray(a,np.float32)).resize((M,M),Image.BICUBIC)); soft=lambda m: np.clip((np.asarray(Image.fromarray(blur(blur(np.asarray(m,np.float32)))).resize((M,M),Image.BILINEAR))-.5)*3+.5,0,1)
    def zero(f,w):                               # thin line where f is zero, w pixels wide, soft edges
        gy,gx=np.gradient(f); return np.clip(w/2+.5-abs(f)/np.maximum(np.hypot(gx,gy),1e-9),0,1)
    grow=lambda m,k: morph(np.asarray(m,np.float32),k*STEP,np.maximum)>.5
    yy=big(y); H=[(40,(150,176,120)),(64,(172,196,140)),(90,(200,208,156)),(120,(222,212,164)),(160,(212,184,140)),(200,(196,160,130)),(240,(236,232,228))]; print('plateaus',len(np.unique(Lp[plat])),'%.1f %% of land'%(plat.sum()/land.sum()*100)); base=np.stack([np.interp(yy,[h for h,_ in H],[q[k] for _,q in H]) for k in range(3)],-1).astype(np.float32)
    GY,GX=np.gradient(big(blur(y)),PX/V); base*=np.clip(1-(GX+GY)*.55,.72,1.2)[...,None]; ws=soft(sea)[...,None]; dp=np.clip((62-yy)/60,0,1)[...,None]; base=base*(1-ws)+(np.array((150,190,222),np.float32)*(1-dp)+np.array((84,124,176),np.float32)*dp)*ws
    C={'cliff':(120,96,84),'ug':(0,140,150),'riv':(20,80,205),'bed':(105,125,215),'lake':(16,44,120),'pond':(60,170,245),'crest':(176,32,36),'valley':(10,96,40),'plateau':(176,40,160)}
    def put(a,col,k=1): 
        a=(a*k)[...,None]; base[:]=base*(1-a)+np.array(col,np.float32)*a
    dry=1-soft(sea|lake|pond); ys=big(blur(blur(y)))
    for st,k,w in ((25,.22,1),(100,.55,1.6)): lv=np.round(ys/st)*st; put(zero(ys-lv,w)*dry*(abs(ys-lv)<st*.4),(60,48,40),k)
    put(soft(cliff)*dry,C['cliff'],.6); put(soft(lake),C['lake']); put(soft(pond),C['pond'])
    rs=r
    for _ in range(5): rs=blur(rs)
    pf=big(blur(blur(blur(plat.astype(np.float32)))))-.5; put(np.clip(pf*3+.5,0,1)*dry,C['plateau'],.13); put(zero(pf,4)*dry,C['plateau'],.9)
    line=zero(big(rs),5); u=soft(grow(ug,1))*(1-soft(grow(riv,1)))
    put(line*u*dry,C['ug']); lo=soft(grow(riv|bed,2))*(1-u); put(line*lo*dry,C['riv'])
    def crestline(h,gate,least,w=3):             # middle line of long high strips of h; upside down: valley floors
        for _ in range(16): h=blur(h)
        gy,gx=np.gradient(h); hyy,hyx=np.gradient(gy); hxy,hxx=np.gradient(gx); gy,gx,hyy,hxy,hxx=[big(v) for v in (gy,gx,hyy,(hxy+hyx)/2,hxx)]
        lam=(hxx+hyy)/2-np.sqrt(((hxx-hyy)/2)**2+hxy**2); nx,ny=hxy,lam-hxx; k=abs(lam-hyy)>abs(lam-hxx); nx=np.where(k,lam-hyy,nx); ny=np.where(k,hxy,ny); q=np.maximum(np.hypot(nx,ny),1e-9)
        a=np.clip(w-abs(gx*nx+gy*ny)/q/np.maximum(-lam,1e-6)*V,0,1)*(lam<-.12)*soft(grow(gate,3)); lo=a.reshape(NP,V,NP,V).max((1,3))>.4; L=label(grow(lo,1)); keep=np.zeros(L.max()+1,bool)
        for k in np.flatnonzero(np.bincount(L[lo],minlength=len(keep))>=30):
            if k: i,j=np.nonzero(L==k); keep[k]=np.hypot(np.ptp(i),np.ptp(j))*PX>=least
        return a*np.kron(keep[L],np.ones((V,V),np.float32))
    put(crestline(-y,sink,400,2.6),C['valley']); put(crestline(y,crest,400),C['crest'])
    im=Image.new('RGB',(M+2*X0,M+Y0+X0),BG); im.paste(Image.fromarray(np.clip(base+2,0,255).astype('uint8')&252),(X0,Y0)); d=ImageDraw.Draw(im); del base
    tops=[]; m=np.where(water,0,s3).copy()
    for _ in range(14):
        i,j=np.unravel_index(m.argmax(),m.shape)
        if m[i,j]<130: break
        tops.append((i,j)); m[max(0,i-110):i+110,max(0,j-110):j+110]=0
    f=F(36,True)
    for i,j in tops:
        X,Y=X0+j*V,Y0+i*V; t=str(int(round(y[i,j]))); d.polygon([(X,Y-20),(X-18,Y+13),(X+18,Y+13)],fill=INK,outline=(255,255,255)); w=d.textlength(t,font=f); d.text((X+24 if X+30+w<X0+M else X-24-w,Y-22),t,font=f,fill=INK,stroke_width=5,stroke_fill=(255,255,255))
    vm=np.isin(nm[b],['terralith:caldera','terralith:volcanic_crater']); Lv=label(morph(vm.astype(np.float32),4*STEP,np.maximum)>.5); cv=np.bincount(Lv[vm],minlength=Lv.max()+1); vol=[k for k in range(1,len(cv)) if cv[k]>=150]
    for k in vol: i,j=[int(v.mean()) for v in np.nonzero(Lv==k)]; X,Y=X0+j*V,Y0+i*V; d.ellipse((X-28,Y-28,X+28,Y+28),outline=(255,255,255),width=14); d.ellipse((X-26,Y-26,X+26,Y+26),outline=(214,98,0),width=9)
    d.text((X0,26),'Feature mode, trial: seed 9 (%d)'%SD9,font=F(64,True),fill=INK); d.text((X0,116),'x 0 to 10,000 and z -2,000 to 8,000. Heights are the rough ones worked out from the seed; the color of the land shows height, not biome. Thin lines every 25 blocks, darker every 100.',font=F(38),fill=INK2); x=X0; y0=208; f=F(40)
    d.text((X0,164),'Rivers are drawn as their middle line; the water itself is wider.',font=F(38),fill=INK2); y0=250
    for n,k in (('Mountain ridge','crest'),('River','riv'),('Underground river','ug'),('Valley without a river','valley'),('Plateau (outline)','plateau')): d.line((x,y0+24,x+70,y0+24),fill=C[k],width=7); d.text((x+84,y0),n,font=f,fill=INK); x+=134+int(d.textlength(n,font=f))
    for n,k in (('Lake','lake'),('Pond','pond'),('Cliff','cliff')): d.rounded_rectangle((x,y0+4,x+48,y0+44),7,fill=C[k]); d.text((x+62,y0),n,font=f,fill=INK); x+=112+int(d.textlength(n,font=f))
    d.polygon([(x+20,y0+4),(x,y0+42),(x+40,y0+42)],fill=INK); d.text((x+56,y0),'Summit with height',font=f,fill=INK); x+=106+int(d.textlength('Summit with height',font=f)); d.ellipse((x,y0,x+48,y0+48),outline=(214,98,0),width=9); d.text((x+62,y0),'Crater or caldera (biome)',font=f,fill=INK); print('legend to',x+62+int(d.textlength('Crater or caldera (biome)',font=f)),'of',M+2*X0)
    im.save(OUT+'feature_mode_trial.png',optimize=True); print('tops',len(tops),'craters',len(vol))
