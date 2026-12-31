# SPDX-License-Identifier: GPL-3.0-only
# Rivers by the ridge noise for one section: today's ground with its beds, the tunnels, and the line of plain Minecraft's noise.
# python3 noise_rivers.py <programs folder> seed x0 z0 x1 z1 step out.npz
import sys,inspect; P_=sys.argv.pop(1); sys.path.insert(0,P_)
from pangea import *; import pangea as PG_
src=inspect.getsource(PG_.ground_at); keep="r=np.where(r<0,-1,1)*np.maximum(abs(r),.22);"; assert keep in src
src=src.replace('def ground_at','def both').replace(keep,"r0=r.copy(); r=r if OPEN else np.where(r<0,-1,1)*np.maximum(abs(r),.22);").replace("return i0,j0,f(y)","return f(r0),f(ev('minecraft:overworld/ridges')),f(y)")
exec(src)
def one_(q):
	global OPEN
	OPEN=False; r,_,y0,e,_,_=both(q); OPEN=True; q=q[:6]+(q[6]+'o',); _,m,y1,_,_,_=both(q); s,i0,j0,n,fs,a,tag=q; w=n*fs; cz=i0*STEP-WB/2+w/2; cx=j0*STEP-WB/2+w/2; g=f'{D}van{s}_{tag}_{i0}_{j0}'
	run([f"{g} {s} -7 1,2,1,0,0,0 1 0 0 {cx:.0f} {cz:.0f} {w} {n} raw minecraft:ridge"]); v=np.fromfile(g,'<f4').reshape(n,n); os.remove(g); return i0,j0,y1,r,m,e,v
if __name__=='__main__':
	s,x0,z0,x1,z1,fs=[int(v) for v in sys.argv[1:7]]; f=f'{D}shape_{s}.npz'
	if os.path.exists(f): z=np.load(f); a=z['a'],z['u'],z['e']
	else: a,ld,_=shape_big(s,P); a=(a.astype(np.float32),*B.north(s,edt(~ld))); np.savez_compressed(f,a=a[0],u=a[1],e=a[2])
	h,w=(z1-z0)//fs,(x1-x0)//fs; n=min(400,max(h,w)); T=[(s,(z0+i*fs+WB/2)/STEP,(x0+j*fs+WB/2)/STEP,n,fs,a,f'n{i}_{j}') for i in range(0,h,n) for j in range(0,w,n)]; O=[np.zeros((h+n,w+n),np.float32) for _ in range(5)]
	with Pool(3) as Q_:
		for i,j,*v in Q_.imap_unordered(one_,T,chunksize=1):
			i=round((i*STEP-WB/2-z0)/fs); j=round((j*STEP-WB/2-x0)/fs)
			for o,k in zip(O,v): o[i:i+n,j:j+n]=k
	np.savez_compressed(sys.argv[7],**{k:o[:h,:w] for k,o in zip(('ground','ridge','folded','erosion','vanilla'),O)}); print('done')
