# SPDX-License-Identifier: GPL-3.0-only
"""region_look.py OUT X Z HALF [cut x|z AT]...: top view (left) and cross sections (rows of 1 block) from region files of a preview world. REG: region folder, MCJAR: client jar for the colors, NOTREES=1, LO: lowest y of the cuts"""
import sys,struct,zlib,re,io,os,zipfile,numpy as np,pickle
from PIL import Image,ImageDraw
S=os.path.dirname(os.path.abspath(__file__)); D=os.environ.get('REG',os.path.expanduser('~/.local/share/atlauncher/instances/GenTest/saves/s35_n1/dimensions/creativepreview/s35_n1/region/')); I=os.path.expanduser('~/.local/share/atlauncher/instances/CreativeEngineering2/')
def nbt(b):
	p=0
	def rd(t):
		nonlocal p
		if t==1: p+=1; return b[p-1]
		if t==2: p+=2; return struct.unpack_from('>h',b,p-2)[0]
		if t==3: p+=4; return struct.unpack_from('>i',b,p-4)[0]
		if t==4: p+=8; return struct.unpack_from('>q',b,p-8)[0]
		if t==5: p+=4; return 0
		if t==6: p+=8; return 0
		if t==7: n=rd(3); p+=n; return b[p-n:p]
		if t==8: n=struct.unpack_from('>H',b,p)[0]; p+=2+n; return b[p-n:p].decode('utf8','replace')
		if t==9:
			k=b[p]; p+=1; n=rd(3); return [rd(k) for _ in range(n)]
		if t==10:
			o={}
			while True:
				k=b[p]; p+=1
				if k==0: return o
				n=rd(8); o[n]=rd(k)
		if t==11: n=rd(3); p+=4*n; return np.frombuffer(b,'>i4',n,p-4*n)
		if t==12: n=rd(3); p+=8*n; return np.frombuffer(b,'>u8',n,p-8*n).astype(np.uint64)
	p=1; rd(8); return rd(10)
NAMES=['minecraft:air']; IDX={'minecraft:air':0}
def chunk(cx,cz,cache={}):
	f=D+f'r.{cx>>5}.{cz>>5}.mca'
	if f not in cache: cache[f]=open(f,'rb').read() if os.path.exists(f) else b''
	d=cache[f]; n=((cz&31)*32+(cx&31))*4
	if len(d)<8192: return None
	o=struct.unpack_from('>I',d,n)[0]
	if not o: return None
	p=(o>>8)*4096; l=struct.unpack_from('>I',d,p)[0]; c=nbt(zlib.decompress(d[p+5:p+4+l])); a=np.zeros((448,16,16),np.int16)
	if c.get('Status') not in ('full','minecraft:full'): return None
	for s in c['sections']:
		b=s.get('block_states'); y=s['Y']; y=y-256 if y>127 else y
		if not b or not -4<=y<24: continue
		pal=[]
		for e in b['palette']:
			n=e['Name']+('~' if e.get('Properties',{}).get('waterlogged')=='true' else '')
			if n not in IDX: IDX[n]=len(NAMES); NAMES.append(n)
			pal.append(IDX[n])
		pal=np.array(pal,np.int16)
		if 'data' in b:
			k=max(4,(len(pal)-1).bit_length()); per=64//k; L=b['data']; v=np.stack([(L>>np.uint64(k*q))&np.uint64((1<<k)-1) for q in range(per)],1).ravel()[:4096].astype(int); v=pal[v]
		else: v=np.full(4096,pal[0],np.int16)
		a[(y+4)*16:(y+5)*16]=v.reshape(16,16,16)
	return a
def area(x0,z0,x1,z1):
	A=np.full((448,z1-z0,x1-x0),-1,np.int16)
	for cz in range(z0>>4,(z1-1>>4)+1):
		for cx in range(x0>>4,(x1-1>>4)+1):
			a=chunk(cx,cz)
			if a is None: continue
			X=cx*16-x0; Z=cz*16-z0; u0,u1=max(0,-Z),min(16,z1-z0-Z); v0,v1=max(0,-X),min(16,x1-x0-X); A[:,Z+u0:Z+u1,X+v0:X+v1]=a[:,u0:u1,v0:v1]
	return A
FIX={'water':(50,90,190),'lava':(230,110,20),'grass_block':(110,150,70),'short_grass':None,'ice':(160,190,240),'packed_ice':(140,170,235),'blue_ice':(110,160,240),'snow':(245,250,250),'moss_block':(90,110,45),'seagrass':(40,110,90),'tall_seagrass':(40,110,90),'kelp':(40,100,60),'kelp_plant':(40,100,60),'vine':(70,110,40)}
def colors():
	import glob
	J=[os.environ['MCJAR'],*glob.glob(I+'mods/twigs*'),*glob.glob(I+'mods/immersive_weathering*')]; T={}
	for j in J:
		z=zipfile.ZipFile(j)
		for n in z.namelist():
			m=re.match(r'assets/([^/]+)/textures/blocks?/(.+)\.png$',n)
			if m: T[m[1]+':'+m[2]]=(z,n)
	def col(n):
		ns,b=n.rstrip('~').split(':')
		if b in FIX and FIX[b]: return FIX[b]
		for k in (b+'_top',b,b+'s',b+'_side',re.sub(r'_(stairs|slab|wall|block|wood|hyphae)$','',b),re.sub(r'_(stairs|slab|wall)$','',b)+'s',re.sub('^(infested|waxed)_','',b),b.replace('_wood','_log'),b+'_0',b+'_stage0'):
			if ns+':'+k in T:
				z,q=T[ns+':'+k]; a=np.asarray(Image.open(io.BytesIO(z.read(q))).convert('RGBA')).reshape(-1,4).astype(float); a=a[a[:,3]>10]
				if len(a): c=a[:,:3].mean(0); return tuple((c*(.55,.75,.35) if 'leaves' in b or b in('grass','fern','tall_grass','large_fern') else c).astype(int))
		return (255,0,255)
	return np.array([col(n) for n in NAMES],float)
def main():
	a=sys.argv; out,x,z,h=a[1],int(a[2]),int(a[3]),int(a[4]); cuts=[(a[i+1],int(a[i+2])) for i in range(5,len(a)) if a[i]=='cut']; A=area(x-h,z-h,x+h,z+h); C=colors(); miss=[NAMES[i] for i in np.flatnonzero((C==(255,0,255)).all(1))]; print('no color:',miss[:20])
	nm=np.array([n.split(':')[1].rstrip('~') for n in NAMES]); none=np.isin(nm,['air','cave_air','void_air']); wat=np.isin(nm,['water','seagrass','tall_seagrass','kelp','kelp_plant','bubble_column'])|np.array([n.endswith('~') for n in NAMES]); leafy=np.array(['leaves' in n or n.endswith('_log') or 'vine' in n for n in nm]) if os.environ.get('NOTREES') else np.zeros(len(nm),bool)
	Y=np.arange(448)[:,None,None]; solid=(A>0)&~none[A]&~leafy[A]; fl=solid&~wat[A]; top=np.where(solid.any(0),447-solid[::-1].argmax(0),0); bed=np.where(fl.any(0),447-fl[::-1].argmax(0),0); g=np.ogrid[:2*h,:2*h]; c=C[A[bed,g[0],g[1]]]; dep=np.clip(top-bed,0,12)*wat[A[top,g[0],g[1]]]; u=np.where(dep>0,.3+dep*.045,0)[...,None]; im=c*(1-u)+np.array((50,90,190))*u
	sh=np.clip(1+.12*(top-np.roll(top,1,0))+.06*(top-np.roll(top,1,1)),.55,1.35); im=np.clip(im*sh[...,None],0,255); im[A[0]<0]=255; k=max(1,1100//(2*h)); T=Image.fromarray(im.astype(np.uint8)).resize((2*h*k,2*h*k),0); d=ImageDraw.Draw(T); P=[]
	for ax,at in cuts:
		s=A[:,:,at-(x-h)] if ax=='x' else A[:,at-(z-h),:]; t=top[:,at-(x-h)] if ax=='x' else top[at-(z-h)]; lo=min(int(os.environ.get("LO",0))+64,int(t.max())-20); lo=max(lo,0); hi=min(t.max()+6,447); s=s[lo:hi]; c=C[np.maximum(s,0)]; c[(s<=0)|none[s]]=(225,235,245); q=Image.fromarray(c[::-1].astype(np.uint8)).resize((2*h*k,(hi-lo)*k),0); P.append((f'{ax}={at} y {lo-64}..{hi-64}',q)); p=(at-(x-h if ax=='x' else z-h))*k; d.line([(p,0),(p,2*h*k)] if ax=='x' else [(0,p),(2*h*k,p)],fill=(255,0,0))
	W=T.width+(10+max([q.width for _,q in P]) if P else 0); H=max(T.height,sum(q.height+16 for _,q in P)); O=Image.new('RGB',(W,H),'white'); O.paste(T,(0,0)); y=0
	for t,q in P: ImageDraw.Draw(O).text((T.width+12,y),t,fill='black'); O.paste(q,(T.width+10,y+14)); y+=q.height+16
	O.save(out); v,n=np.unique(A[bed,g[0],g[1]][dep>0],return_counts=True); print(O.size,'beds',[(nm[i],int(c)) for i,c in sorted(zip(v,n),key=lambda e:-e[1])[:14]])
if __name__=='__main__': main()
