# SPDX-License-Identifier: GPL-3.0-only
# four maps of one seed: where the outliers stand
import sys,os,pickle; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),'tools']
import numpy as np, ocean_count as O; from PIL import Image,ImageDraw,ImageFont; from scipy.spatial import cKDTree
R,K=pickle.load(open(sys.argv[1],'rb')); no=int(sys.argv[2]); r=next(q for q in R if q['no']==no); L=r['rolls'][0]; w=O.load(no); B=40; Q=2; W,H=16000//B,40000//B; font=lambda n,b=False:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n)
y=w['y'][1::2,1::2]; sea=w['sea'][1::2,1::2]; t=np.clip((y-8)/50,0,1)[...,None]; c=np.array([40,74,120])*(1-t)+np.array([176,208,232])*t; c=np.where(sea[...,None],c,np.array([226,222,210])); base=Image.fromarray(c.astype(np.uint8)).resize((W*Q,H*Q),Image.NEAREST)
pt=lambda x,z:((x+8000)/B*Q,(z+20000)/B*Q); INK=(24,24,28)
def panel(draw): im=base.copy(); d=ImageDraw.Draw(im); draw(d); return im
def dot(d,a,rad,col,edge=INK): x,z=pt(a[3],a[4]); d.ellipse((x-rad,z-rad,x+rad,z+rad),fill=col,outline=edge)
big=[a for a in L if a[2]=='hopo:underwater_ruins']; fort=[a for a in L if a[2]=='philipsruins:ocean_fortress']; X=big+fort; P=np.array([(a[3],a[4]) for a in X],float); b=np.array([a[9:13] for a in X]); pr=cKDTree(P).query_pairs(260,output_type='ndarray'); u,v=b[pr[:,0]],b[pr[:,1]]; hit=pr[(u[:,0]<v[:,2])&(v[:,0]<u[:,2])&(u[:,1]<v[:,3])&(v[:,1]<u[:,3])]; over=set(hit.ravel().tolist())
def p1(d):
	for n,a in enumerate(X):
		if n not in over: dot(d,a,3,(245,190,60))
	for n in over: dot(d,X[n],4,(214,40,40))
ships=[a for a in L if a[0]=='boats']
def p2(d):
	for a in ships: dot(d,a,4,(60,170,90) if a[7]<=600 else (245,190,60) if a[7]<=1500 else (214,40,40))
mon=[a for a in L if a[0]=='ocean_dungeons']
def p3(d):
	for a in mon: dot(d,a,6,(245,190,60) if 39-a[6]<20 else (214,40,40))
def p4(d):
	for a in L:
		if a[0]=='ocean_ruins': x,z=pt(a[3],a[4]); d.rectangle((x-1,z-1,x,z),fill=(120,10,40))
T=[('Big ruins and ocean fortresses',f'{len(X)}; red: {len(over)} overlap another one',p1),('Ships, rafts and fleets',f'{len(ships)}; green up to 600 blocks from land, yellow to 1,500, red beyond',p2),('Ocean monuments',f'{len(mon)}; red: sea floor 20 or more blocks below the base',p3),('All ruins and wrecks',f"{sum(a[0]=='ocean_ruins' for a in L):,}, one dot each",p4)]
g=24; im=Image.new('RGB',(g+4*(W*Q+g),150+H*Q+60),(252,252,250)); d=ImageDraw.Draw(im); d.text((g,14),f'Seed {no}: ocean structures with today\'s pack settings',font=font(34,True),fill=INK)
def fit(s,width,size):
	while font(size).getlength(s)>width: size-=1
	return font(size)
for k,(a,s,f) in enumerate(T): x=g+k*(W*Q+g); im.paste(panel(f),(x,140)); d.rectangle((x-1,139,x+W*Q,140+H*Q),outline=INK); d.text((x,70),a,font=font(26,True),fill=INK); d.text((x,105),s,font=fit(s,W*Q,21),fill=(80,80,86))
d.text((g,150+H*Q+10),'16,000 x 40,000 blocks, north at the top. Darker blue: deeper sea. Simulated starts, before the game drops some of them for ground or overlap.',font=font(20),fill=(80,80,86)); im.save(sys.argv[3]); print(im.size,len(X),len(over))
