# SPDX-License-Identifier: GPL-3.0-only
from routepic import *
if __name__=='__main__':
    t=time.time(); pickd,R,*_=pickle.load(open(D+'route.pkl','rb')); SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; TT=1000; win=(MG,MG,20000); G=24
    im=Image.new('RGB',(2*TT+3*G,190+2*(TT+64)),BG); d=ImageDraw.Draw(im); d.text((G,16),'New continents, sea, rivers, lakes and ponds',font=F(38,True),fill=INK); d.text((G,68),'Four of the 16 seeds, 20,000 x 20,000 blocks each. Slightly larger continents, strongly clumped islands. Land and sea floor colored by height. Worked out outside the game.',font=F(20),fill=INK2); x=G
    for n,c in (('River',RC),('Lake',LC),('Pond',PC)): d.rounded_rectangle((x,112,x+30,136),5,fill=c); d.text((x+40,111),n,font=F(21),fill=INK); x+=84+int(d.textlength(n,font=F(21)))
    d.text((x,111),'Dashed: underground, below ground over y 110. A line that thins out: the river dries up. Rivers are drawn wider than they are at this scale.',font=F(20),fill=INK2)
    from collections import Counter
    for i,(s,r) in enumerate(zip(pickd,R)):
        X,Y=G+i%2*(TT+G),160+i//2*(TT+64); im.paste(water(ground(r['y'],r['sea'],TT,win),r,win),(X,Y)); d.rectangle((X-1,Y-1,X+TT,Y+TT),outline=(120,120,120)); inn=lambda p: any(MG<=v[0]*STEP<MG+20000 and MG<=v[1]*STEP<MG+20000 for v in p); k=Counter((q.replace('arm ','')) for p,q in r['rivers'] if inn(p)); d.text((X,Y+TT+6),f"Seed {SD.index(s)+1}",font=F(21,True),fill=INK); d.text((X+100,Y+TT+7),f"{k['sea']} from sea to sea, {k['river']} join a river; with branches {k['lake']} end in a lake, {k['pond']} in a pond, {k['dry']} dry up",font=F(20),fill=INK2)
    im.save(OUT+'rivers_new.png',optimize=True); print('%.0f s'%(time.time()-t))
