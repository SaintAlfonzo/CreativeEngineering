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
    val=wet&~sea&~basin&(abs(r)<.12); riv=(rv&(y<63))|val; bed=rv&~riv; inl=(wet|basin)&~sea&~riv; Lk=label(inl); cnt=np.bincount(Lk.ravel()); cnt[0]=0; bch=morph(sea.astype(np.float32),3,np.maximum)>.5; shore=np.unique(Lk[bch]); inl&=~(np.isin(Lk,shore)&~basin); lake=inl&(cnt[Lk]>=60); pond=inl&~lake&(cnt[Lk]>=4); cnt=np.bincount(np.where(lake|pond,Lk,0).ravel()); cnt[0]=0
    s3=y
    for _ in range(5): s3=blur(s3)
    g=lambda k,ax: s3-np.maximum(np.roll(s3,k,ax),np.roll(s3,-k,ax)); lowr=lambda k,ax: np.minimum(s3-np.roll(s3,k,ax),s3-np.roll(s3,-k,ax))
    dg=lambda k,q: np.minimum(s3-np.roll(np.roll(s3,k,0),q*k,1),s3-np.roll(np.roll(s3,-k,0),-q*k,1)); K9=9; prom=np.maximum.reduce([lowr(K9,0),lowr(K9,1),dg(7,1),dg(7,-1)]); near=np.maximum.reduce([lowr(1,0),lowr(1,1),dg(1,1),dg(1,-1)]); crest=(prom>9)&(near>=0)&(s3>120)&~water; crest[:12]=crest[-12:]=False; crest[:,:12]=crest[:,-12:]=False
    L=label(morph(crest.astype(np.float32),1.5,np.maximum)>.5); cn=np.bincount(L.ravel()); crest&=cn[L]>=60
    gy,gx=np.gradient(y,PX); sl=np.hypot(gx,gy); cliff=(sl>1.3)&~water
    V=2; up2=lambda m: np.kron(m,np.ones((V,V),bool)); yy=np.asarray(Image.fromarray(y).resize((NP*V,NP*V),Image.BILINEAR)); 
    H=[(40,(150,176,120)),(64,(172,196,140)),(90,(200,208,156)),(120,(222,212,164)),(160,(212,184,140)),(200,(196,160,130)),(240,(236,232,228))]; base=np.stack([np.interp(yy,[h for h,_ in H],[q[k] for _,q in H]) for k in range(3)],-1)
    GY,GX=np.gradient(yy,PX/V); base*=np.clip(1-(GX+GY)*.55,.72,1.2)[...,None]; w2=up2(sea); dp=np.clip((62-yy)/60,0,1)[...,None]; base=np.where(w2[...,None],np.array((150,190,222))*(1-dp)+np.array((84,124,176))*dp,base)
    step=np.floor(yy/25); ct=((step!=np.roll(step,1,0))|(step!=np.roll(step,1,1)))&~up2(water); bold=np.floor(yy/100); cb=((bold!=np.roll(bold,1,0))|(bold!=np.roll(bold,1,1)))&~up2(water)
    base[ct]=base[ct]*.8; base[cb]=base[cb]*.55
    ii=np.add.outer(np.arange(NP),np.arange(NP)); C={'cliff':(120,96,84),'ug':(20,150,170),'riv':(28,92,200),'bed':(120,150,205),'lake':(16,44,120),'pond':(110,60,190),'crest':(176,32,36)}
    for m,k in ((cliff,'cliff'),(bed,'bed'),(riv,'riv'),(lake,'lake'),(pond,'pond'),(ug&(ii%12<8),'ug'),(crest,'crest')): base[up2(m)]=C[k]
    im=Image.new('RGB',(NP*V+40,NP*V+190),BG); im.paste(Image.fromarray(np.clip(base,0,255).astype('uint8')),(20,160)); d=ImageDraw.Draw(im)
    tops=[]; m=np.where(water,0,s3).copy()
    for _ in range(14):
        i,j=np.unravel_index(m.argmax(),m.shape)
        if m[i,j]<130: break
        tops.append((i,j)); m[max(0,i-110):i+110,max(0,j-110):j+110]=0
    def tag(x,y,t,f=F(19,True)): 
        w=d.textlength(t,font=f); x=min(max(x,24),NP*V-w); d.text((x,y),t,font=f,fill=INK,stroke_width=3,stroke_fill=(255,255,255))
    for i,j in tops: X,Y=20+j*V,160+i*V; d.polygon([(X,Y-11),(X-10,Y+7),(X+10,Y+7)],fill=INK,outline=(255,255,255)); tag(X+13,Y-12,str(int(round(y[i,j]))))
    vol=[]
    vm=np.isin(nm[b],['terralith:caldera','terralith:volcanic_crater'])
    Lv=label(morph(vm.astype(np.float32),4,np.maximum)>.5); cv=np.bincount(Lv.ravel()); 
    for k in np.argsort(-cv):
        if k and cv[k]>=150: i,j=[int(v.mean()) for v in np.nonzero(Lv==k)]; vol.append((i,j)); X,Y=20+j*V,160+i*V; d.ellipse((X-15,Y-15,X+15,Y+15),outline=(255,255,255),width=9); d.ellipse((X-14,Y-14,X+14,Y+14),outline=(214,98,0),width=5)
    d.text((20,14),'Feature mode, trial: seed 9 (%d)'%SD9,font=F(32,True),fill=INK); d.text((20,58),'x 0 to 10,000 and z -2,000 to 8,000. Heights are the rough ones worked out from the seed; the color of the land shows height, not biome. Thin lines every 25 blocks, darker every 100.',font=F(20),fill=INK2); x=20
    for n,k in (('Mountain ridge','crest'),('River','riv'),('River biome on higher ground','bed'),('Lake','lake'),('Pond','pond'),('Underground river','ug'),('Cliff','cliff')): d.rounded_rectangle((x,104,x+26,126),4,fill=C[k]); d.text((x+34,102),n,font=F(20),fill=INK); x+=66+int(d.textlength(n,font=F(20)))
    d.polygon([(x+10,103),(x,123),(x+20,123)],fill=INK); d.text((x+30,102),'Summit with height',font=F(20),fill=INK); x+=62+int(d.textlength('Summit with height',font=F(20))); d.ellipse((x,102,x+24,126),outline=(214,98,0),width=5); d.text((x+34,102),'Crater or caldera (biome)',font=F(20),fill=INK)
    im.save(OUT+'feature_mode_trial.png',optimize=True); print('lakes',(cnt[1:]>=60).sum(),'ponds',((cnt>0)&(cnt<60)).sum(),'tops',len(tops),'craters',len(vol),'%.0f s'%(time.time()-t))
