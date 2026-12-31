# SPDX-License-Identifier: GPL-3.0-only
# trial: the pack's structure grids on finished clustered worlds. Exact: slots, weighted pick, frequency, meta share.
# Rough: biome read at the chunk center on the surface, peaceful radius by start distance. Left out: overlaps, earth fill, surface checks.
import sys,json,math,time,csv,os
from collections import Counter,defaultdict
from multiprocessing import Pool
import numpy as np
SP=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,'tools'); import gen_structure_groups as g
M48=(1<<48)-1; MUL=0x5DEECE66D; M64=(1<<64)-1
class Rnd:
	def __init__(s,seed): s.s=(seed^MUL)&M48
	def nx(s,b): s.s=(s.s*MUL+11)&M48; r=s.s>>(48-b); return r-(1<<b) if b==32 and r>>31 else r
	def int(s,n):
		if n&(n-1)==0: return (n*s.nx(31))>>31
		while True:
			r=s.nx(31); m=r%n
			if r-m+n-1<(1<<31): return m
	def long(s): return (s.nx(32)<<32)+s.nx(32)
def slot(seed,sp,sep,salt,tri,rx,rz):
	r=Rnd(rx*341873128712+rz*132897987541+seed+salt); n=sp-sep; f=(lambda:(r.int(n)+r.int(n))//2) if tri else (lambda:r.int(n)); x=f(); return rx*sp+x,rz*sp+f()
def jh(t):
	h=0
	for c in t: h=(h*31+ord(c))&0xffffffff
	return h-(1<<32) if h>>31 else h
def mix(z): z&=M64; z=((z^(z>>30))*0xBF58476D1CE4E5B9)&M64; z=((z^(z>>27))*0x94D049BB133111EB)&M64; return z^(z>>31)
def roll(seed,x,z,h): a=mix(seed^0x6A09E667F3BCC909); a=mix(a+x*0x9E3779B97F4A7C15); a=mix(a+z*0xC2B2AE3D27D4EB4F); a=mix(a+h*0x165667B19E3779F9); return (a>>11)*2.0**-53
leg=lambda i: i.replace('creativeworldgen:','creativeengineering:')
def setup():
	P=g.Pack(); freq=json.load(open(SP+'/sim/frequencies.json')); bf=json.load(open(SP+'/sim/biome_frequency.json')); G=json.load(open(g.GROUPS)); sets={}
	for n in G['groups']:
		f=f'{SP}/sim/creativeworldgen/worldgen/structure_set/group/{n}.json'; d=json.load(open(f)); mem=[(s['structure'],s['weight']) for s in d['structures']]
		conv=defaultdict(list); ids={i for i,_ in mem}
		for i in ids:
			if i in P.meta and P.meta[i].get('anchor'): A,sh=P.meta_entries(P.meta[i]['anchor'] if isinstance(P.meta[i]['anchor'],list) else [P.meta[i]['anchor']]),float(P.meta[i].get('share',0))
			elif i in P.replaces: A,sh={P.replaces[i]},P.converted[i]
			else: continue
			for a in A&ids: conv[a].append((i,sh))
		C={}
		for a,l in conv.items():
			at=0; C[a]=[]
			for i,sh in sorted(l): C[a].append((i,at,min(1,at+sh))); at=min(1,at+sh)
		sets[n]=dict(p=d['placement'],mem=mem,conv=C,skip={i for l in conv.values() for i,_ in l},freq=freq.get('creativeworldgen:group/'+n,{}))
	harsh=g.resolve_biome_tag('creativeworldgen:harsh',P._raw,{}); return P.pools,sets,harsh,G['priority']['peaceful']['hostile'],P.tag_members
def world(no,dseed=0,CTX=None):
	pools,sets,harsh,hostile,_=CTX; z=np.load(f'{SP}/layers/seed_{no}.npz'); B=z['biome']; N=[str(v) for v in z['names']]; seed=int(z['seed'][0])+dseed; out=[]; H,W=B.shape; hs={i for i,n in enumerate(N) if n in harsh}
	slots={}
	for n,S in sets.items():
		p=S['p']; sp=p['spacing']; slots[n]=[slot(seed,sp,p['separation'],p['salt'],p.get('spread_type')=='triangular',rx,rz) for rx in range(-(500//sp)-2,500//sp+2) for rz in range(-(1250//sp)-2,1250//sp+2)]
	for n,S in sets.items():
		p=S['p']; fit=[(i,w,frozenset(k for k,b in enumerate(N) if b in pools.get(i,()))) for i,w in S['mem'] if i not in S['skip']]; can=set().union(*[f for _,_,f in fit]) if fit else set(); pool={i:frozenset(k for k,b in enumerate(N) if b in pools.get(i,())) for i in S['skip']}; ex=p.get('exclusion_zone'); exs=None
		if ex: o=sets[ex['other_set'].split('group/')[1]]; c=ex['chunk_count']; exs={(x,z_) for a,b in slots[ex['other_set'].split('group/')[1]] for x in range(a-c,a+c+1) for z_ in range(b-c,b+c+1)}
		h={i:jh(leg(i)) for i,_ in S['mem']}; mh={a:jh('meta-share:'+leg(a)) for a in S['conv']}; F=S['freq']; tot0=sum(w for _,w in S['mem'])
		for x,z_ in slots[n]:
			c=(x*16+8+8000)//20; r_=(z_*16+8+20000)//20
			if not(0<=c<W and 0<=r_<H): continue
			b=int(B[r_,c])
			if b not in can or (exs and (x,z_) in exs): continue
			r=Rnd(seed); a1=r.long(); a2=r.long(); r=Rnd((x*a1)^(z_*a2)^seed); left=list(S['mem']); tot=tot0; fb=(1. if b in hs else .5) if n=='vehicles' else 1.
			while left:
				j=r.int(tot); k=0
				for k,(i,w) in enumerate(left):
					j-=w
					if j<0: break
				i,w=left.pop(k); tot-=w
				if i in S['skip'] or b not in pools_ix(i,fit): 
					if tot<=0: break
					continue
				if roll(seed,x,z_,h[i])<F.get(i,1.)*fb:
					got=i
					if i in S['conv']:
						u=roll(seed,x,z_,mh[i])
						for m,lo,hi in S['conv'][i]:
							if lo<=u<hi and b in pool[m]: got=m
					out.append((n,got,i,x*16+8,z_*16+8,N[b]))
				break
	pe=np.array([(o[3],o[4]) for o in out if o[0]=='settlements']); rm=np.array([(o[3],o[4]) for o in out if o[0]=='remote']); keep=[]
	for o in out:
		if o[0] in hostile and (np.abs(pe-(o[3],o[4])).max(1).min()<(8+4)*16 or np.abs(rm-(o[3],o[4])).max(1).min()<(3+1)*16): continue
		keep.append(o)
	return keep,len(out)-len(keep)
_px={}
def pools_ix(i,fit):
	if i not in _px: _px[i]=next(f for a,_,f in fit if a==i)
	return _px[i]
CTX=None
def job(q): global CTX; t=time.time(); r,d=world(q[0],q[1],CTX); return q,r,d,time.time()-t
if __name__=='__main__':
	t=time.time(); CTX=setup(); print('setup %.1f s'%(time.time()-t)); reps=int(sys.argv[1]); os.nice(10)
	jobs=[(no,k) for k in range(reps) for no in (34,35,36)]; cnt=[]; import pickle
	with Pool(5) as Q:
		res=Q.map(job,jobs,chunksize=1)
	print('rolled',len(jobs),'%.1f s, one world %.1f s'%(time.time()-t,np.mean([r[3] for r in res]))); pickle.dump(dict(first={r[0][0]:r[1] for r in res if r[0][1]==0},count=[(r[0],Counter((o[0],o[1]) for o in r[1]),Counter(o[0] for o in r[1]),r[2]) for r in res],sets={n:[i for i,_ in S['mem']] for n,S in CTX[1].items()},tags={k:set(v) for k,v in CTX[4].items()}),open(SP+'/out/roll.pkl','wb'))
