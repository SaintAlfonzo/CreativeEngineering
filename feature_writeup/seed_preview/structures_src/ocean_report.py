import sys,os,pickle,csv; from collections import Counter,defaultdict; import numpy as np
from scipy.spatial import cKDTree
HERE=os.path.dirname(os.path.abspath(__file__)); R,K=pickle.load(open(sys.argv[1],'rb'))
OFF={'philipsruins:ocean_fortress':-5,'philipsruins:ocean_ruins':-3,'revamped_shipwrecks:shipwreck':3}
SURF=lambda i:any(s in i for s in ('outpost_ocean','village_ocean','trading_ship','pillager_ship','longship','warship','unwrecked','raft','wreckage_ocean'))
W=len(R); first=[r['rolls'][0] for r in R]; n_rolls=1+len(R[0]['rolls'])-1
grp={i:n for n,s in K['sets'].items() for i,_ in s['mem']}
# by member (anchor) for the base structures, metas by their own id; count = the slots each shows up as
cnt=defaultdict(list)
for r in R:
	for k,ro in enumerate(r['rolls']):
		c=Counter((o[0],o[1]) for o in ro) if k==0 else Counter(); 
		if k: 
			for (g,a,b),v in ro.items(): c[(g,a)]+=v
		cnt[r['no']].append(c)
area=lambda r,ids: sum(v for b,v in r['all_area'].items() if b in ids)
rows=[]; keys=sorted({k for L in cnt.values() for c in L for k in c if k[0]!='sky'})
for g,i in keys:
	S=K['sets'][g]; fit=set(K['pools'].get(i,())); 
	if i in S['skip']: fit&=set().union(*(K['pools'][a] for a,l in S['conv'].items() if any(m[0]==i for m in l)))
	now=[cnt[r['no']][0][(g,i)] for r in R]; allv=np.array([c[(g,i)] for r in R for c in cnt[r['no']]]); A=[area(r,fit) for r in R]
	same=[];anyd=[];dep=[];sh=[];ld=[];ex=[]
	for o in first:
		P=np.array([(a[3],a[4]) for a in o if a[1]==i and a[0]==g],float)
		if len(P)>1: same+=list(cKDTree(P).query(P,k=2)[0][:,1])
		for a in o:
			if a[1]==i and a[0]==g:
				dep.append(62-a[6]); sh.append(a[7]); ld.append(a[8]); ex.append(a[6]+OFF.get(a[2],0)+a[14]>62.5)
	sh=np.array(sh); dens=sum(now)/max(sum(A),1e-9)*10
	seabed=not SURF(i) and g!='flotsam' and 'monument' not in i and 'cabin' not in i
	rows.append(dict(group=g,structure=i,mean=round(allv.mean(),1),low=int(allv.min()),high=int(allv.max()),worlds_without=round(float((allv==0).mean()),2),fit_km2=round(np.mean(A),1),per_10km2=round(dens,2),one_per_blocks=round((1e6*sum(A)/max(sum(now),1))**.5),same_near_median=round(np.median(same)) if same else '',same_near_5pct=round(np.percentile(same,5)) if same else '',same_near_95pct=round(np.percentile(same,95)) if same else '',
		depth_median=round(np.median(dep)),beyond_600=round((sh>600).mean(),2),beyond_1500=round((sh>1500).mean(),2),touches_land=round((np.array(ld)>0).mean(),3),sticks_out=round(np.mean(ex),3) if seabed else ''))
out=sys.argv[2]
with open(out,'w',newline='') as f: o=csv.DictWriter(f,list(rows[0]),lineterminator='\n'); o.writeheader(); o.writerows(rows)
hdr='structure mean low high without fit/km2 per10 1per same5 same50 same95 depth >600 >1500 land out'.split(); print(*hdr)
for r in rows: print(r['group'][:8],r['structure'].split(':')[1][:30].ljust(30),*(r[k] for k in list(r)[2:]),sep='\t')
print('\n-- groups'); gd=defaultdict(list)
for r,o in zip(R,first):
	for g in {a[0] for a in o}:
		P=np.array([(a[3],a[4]) for a in o if a[0]==g],float); gd[g].append((len(P),len(P)/r['sea']*10,*np.percentile(cKDTree(P).query(P,k=2)[0][:,1],(1,50,99))))
for g,v in gd.items(): print(g,np.round(np.mean(v,0),1),'range',min(x[0] for x in v),max(x[0] for x in v))
print('\n-- per seed'); 
for r,o in zip(R,first): c=Counter(a[0] for a in o); print(r['no'],'sea',round(r['sea']),'deep %.0f%%'%(100*sum(v for b,v in r['area'].items() if 'deep' in b)/r['sea']),dict(c),{k:round(v,2) for k,v in r['shore'].items()})
print('\n-- floor by biome 5/50/95'); print({b.split(':')[1]:np.round(np.mean([r['floor'][b] for r in R if b in r['floor']],0)).tolist() for b in sorted({b for r in R for b in r['floor']})}); print({b.split(':')[1]:round(np.mean([r['area'].get(b,0) for r in R]),1) for b in R[0]['area']})
print('\n-- density of each group per 10 km2 by biome'); B=sorted({b for r in R for b in r['area'] if sum(q['area'].get(b,0) for q in R)>5}); print('group',*[b.split(':')[1].replace('_ocean','') for b in B],sep='\t')
for g in ('ocean_ruins','boats','ocean_dungeons','flotsam','underground_cabins'):
	c=Counter(a[5] for o in first for a in o if a[0]==g); print(g[:10],*[round(c[b]/sum(r['area'].get(b,0) for r in R)*10,1) for b in B],sep='\t')
print('\n-- kinds per biome share in ocean_ruins / boats')
for g in ('ocean_ruins','boats'):
	for b in B:
		c=Counter(a[2].split(':')[1] for o in first for a in o if a[0]==g and a[5]==b); t=sum(c.values()); print(g[:6],b.split(':')[1],{k:round(v/t,2) for k,v in c.most_common()})
print('\n-- overlaps inside ocean_ruins, boxes in XZ'); tot=Counter(); pc=Counter(); num=Counter()
for o in first:
	L=[a for a in o if a[0]=='ocean_ruins']; P=np.array([(a[3],a[4]) for a in L],float); b=np.array([a[9:13] for a in L]); pr=cKDTree(P).query_pairs(200,output_type='ndarray'); u,v=b[pr[:,0]],b[pr[:,1]]; hit=(u[:,0]<v[:,2])&(v[:,0]<u[:,2])&(u[:,1]<v[:,3])&(v[:,1]<u[:,3]); H=pr[hit]; tot['pairs']+=len(H); inv=set(H.ravel().tolist()); tot['in']+=len(inv); tot['n']+=len(L)
	for k in inv: pc[L[k][2]]+=1
	for a in L: num[a[2]]+=1
print('pairs/world',tot['pairs']/W,'share of starts',tot['in']/tot['n'],{k.split(':')[1]:round(pc[k]/num[k],2) for k in num})
print('\n-- cabins: y 24..44 against the floor'); c=[a for o in first for a in o if a[0]=='underground_cabins']
fl=np.array([a[6] for a in c]); y=np.random.default_rng(1).integers(24,45,len(c)); print('n/world',len(c)/W,'above floor (floating) %.3f'%np.mean(y-5>fl),'part above %.3f'%np.mean((y+5>fl)&(y-5<=fl)),'buried %.3f'%np.mean(y+5<=fl))
m=[a for o in first for a in o if a[0]=='ocean_dungeons']; print('\nmonument: floor below base y39, pct 5/50/95',np.percentile([39-a[6] for a in m],(5,50,95)),'land in box',np.mean([a[8]>0 for a in m]))

low=sum(sum(r['low'].values()) for r in R); print('\n-- floor under y 35: %.0f km2 per world, %.0f%% of the sea; by biome'%(low/W,100*low/sum(r['sea'] for r in R)),{b.split(':')[1]:round(sum(r['low'].get(b,0) for r in R)/W,1) for b in R[0]['low']})
print('deep biome share of sea',round(sum(v for r in R for b,v in r['area'].items() if 'deep' in b)/sum(r['sea'] for r in R),3),'old pack',round((8.5+6.64+6.3+3.25)/(8.5+6.64+6.3+3.25+5.13+3.23+3.02+2.99+1.35),3))
sh=np.mean([[r['shore'][t] for t in (300,600,1000,1500,2500)] for r in R],0).round(2); print('sea beyond 300/600/1000/1500/2500',sh)
bo=[a for o in first for a in o if a[0]=='boats']; d=np.array([a[7] for a in bo]); print('ships beyond 600: %.2f, 1500: %.2f'%((d>600).mean(),(d>1500).mean()))
big=[a for o in first for a in o if a[2] in('hopo:underwater_ruins','philipsruins:ocean_fortress')]; print('big anchors/world',len(big)/W)
rim=lambda a:min(8000-abs(a[3]),20000-abs(a[4])); print('\n-- within 1000 blocks of the border: share; box cut by the border: n/world')
for g,ids in (('deep big ruins',{'hopo:underwater_ruins'}),('fortress',{'philipsruins:ocean_fortress'}),('monument',{'minecraft:monument'}),('ship village',{'towns_and_towers:village_ocean'}),('TT pillager ship',{'towns_and_towers:pillager_outpost_ocean'}),('fossils',{'hopo:underwater_fossils'}),('ALL boats',{a[2] for o in first for a in o if a[0]=='boats'})):
	l=[a for o in first for a in o if a[2] in ids]; print(g,len(l)/W,round(np.mean([rim(a)<1000 for a in l]),2),'cut',round(sum(a[9]<-8000 or a[11]>8000 or a[10]<-20000 or a[12]>20000 for a in l)/W,1))
print('monuments per world',[sum(a[0]=='ocean_dungeons' for a in o) for o in first],'20+ above floor',round(np.mean([39-a[6]>=20 for a in m]),2))
n=np.mean([sum(a[0] in('ocean_ruins','boats','ocean_dungeons','flotsam') for a in o) for o in first]); print('all sea starts per world',n,'sea',np.mean([r['sea'] for r in R]))
