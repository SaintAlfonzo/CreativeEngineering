# SPDX-License-Identifier: GPL-3.0-only
# map_colors.csv (color of every biome in the full look) and the simple colors in map_kinds.csv: average of each kind by land share, then a little lighter and clearer: python3 mkcolors.py col.txt
import csv,sys,numpy as np
S='feature_writeup/seed_preview/'; R=[l.strip().split(',') for l in open(sys.argv[1])]; H=lambda c: [int(c[i:i+2],16) for i in (1,3,5)]
A=np.array([[.4122214708,.5363325363,.0514459929],[.2119034982,.6806995451,.1073969566],[.0883024619,.2817188376,.6299787005]]); B=np.array([[.2104542553,.7936177850,-.0040720468],[1.9779984951,-2.4285922050,.4505937099],[.0259040371,.7827717662,-.8086757660]])
def lab(c): c=np.asarray(c)/255.; c=np.where(c<=.04045,c/12.92,((c+.055)/1.055)**2.4); return B.dot(np.cbrt(A.dot(c)))
def rgb(l): c=np.linalg.inv(A).dot(np.linalg.inv(B).dot(l)**3); c=np.where(c<=.0031308,c*12.92,1.055*np.clip(c,1e-9,None)**(1/2.4)-.055); return '#%02x%02x%02x'%tuple(int(round(v)) for v in np.clip(c,0,1)*255)
K=list(csv.DictReader(open(S+'map_kinds.csv'))); avg={}
for k in {r[1] for r in R}-{'','land behind'}: q=[(lab(H(r[3])),max(float(r[4]),.01)) for r in R if r[1]==k]; avg[k]=sum(l*w for l,w in q)/sum(w for _,w in q)
sea={'warm_ocean':['warm_ocean'],'lukewarm_ocean':['ocean','lukewarm_ocean'],'cold_ocean':['cold_ocean','frozen_ocean']}; C={r[0]:r[3] for r in R}
for k,v in sea.items(): avg[k]=sum(lab(H(C[n])) for n in v)/len(v)
avg['frozen']=lab(H(C['ice_marsh'])); avg['cold']=lab(H(C['snowy_plains']))
# (lighter, clearer, turn in degrees) on top of the average
T=dict(desert=(.03,1.0,0),mesa=(.08,.8,0),jungle=(.09,.85,0),savanna=(.12,1.0,-6),forest=(.05,1.1,14),plains=(.14,1.35,4),swamp=(.02,.8,-24),mountain=(-.09,1,0),cold=(-.02,1,0),frozen=(.03,.75,0),volcanic=(-.12,1,0),warm_ocean=(-.02,.7,0),lukewarm_ocean=(.03,.68,-6),cold_ocean=(-.01,.6,-4)); FIX=dict(flower='#c58fb4',volcanic='#5d4a4f',special='#8f6fa8')
out={}
for k,l in avg.items():
	if k in FIX: out[k]=FIX[k]; continue
	d,c,h=T[k]; a=np.deg2rad(h); x,y=l[1]*c,l[2]*c; out[k]=rgb(np.array([l[0]+d,x*np.cos(a)-y*np.sin(a),x*np.sin(a)+y*np.cos(a)]))
print({k:(rgb(avg[k]),out[k]) for k in out})
w=csv.writer(open(S+'map_colors.csv','w',newline=''),lineterminator='\n'); w.writerow(['biome','kind','color']); w.writerows([r[0],r[1],r[3]] for r in sorted(R))
f=['kind','label','color','rough_color','painted_on']; w=csv.DictWriter(open(S+'map_kinds.csv','w',newline=''),f,lineterminator='\n'); w.writeheader()
for q in K: q['rough_color']=q.get('rough_color') or q['color']; q['color']=out[q['kind']]; w.writerow(q)
