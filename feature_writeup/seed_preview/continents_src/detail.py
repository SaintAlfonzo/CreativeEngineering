# SPDX-License-Identifier: GPL-3.0-only
from pangea import *                           # finer ground of one section, for tools/world_map.py: python3 detail.py seed x0 z0 x1 z1 step layers.npz out.npz
def tile_(q): i,j,y=fground(q); return i,j,y
if __name__=='__main__':
	t=time.time(); s,x0,z0,x1,z1,fs=[int(v) for v in sys.argv[1:7]]; L=np.load(sys.argv[7]); H=L['height'].astype(np.float32); f=f'{D}shape_{s}.npz'; M=60      # M: margin, so that the correction has saved heights on all sides
	if os.path.exists(f): z=np.load(f); a=z['a'],z['u'],z['e']
	else: a,ld,_=shape_big(s,P); a=(a.astype(np.float32),*B.north(s,edt(~ld))); np.savez_compressed(f,a=a[0],u=a[1],e=a[2])
	print('land shape %.0f s'%(time.time()-t),flush=True); X0,Z0=x0-M,z0-M; h,w=-(-(z1+M-Z0)//fs),-(-(x1+M-X0)//fs); n=min(480,max(h,w)); n+=n*fs%2; n=n if n*fs%2==0 else n+1; T=[(s,(Z0+i*fs+WB/2)/STEP,(X0+j*fs+WB/2)/STEP,n,fs,a,f'd{i}_{j}') for i in range(0,h,n) for j in range(0,w,n)]; y=np.zeros((h+n,w+n),np.float32)
	with Pool(min(4,len(T))) as Q_:
		for i,j,v in Q_.imap_unordered(tile_,T,chunksize=1): i=round((i*STEP-WB/2-Z0)/fs); j=round((j*STEP-WB/2-X0)/fs); y[i:i+n,j:j+n]=v
	y=y[:h,:w]; print('noises %.0f s, %d points'%(time.time()-t,h*w),flush=True)
	def at(a,z,x): i=np.clip(np.floor(z).astype(int),0,a.shape[0]-2); j=np.clip(np.floor(x).astype(int),0,a.shape[1]-2); u=np.clip(z-i,0,1)[:,None]; v=np.clip(x-j,0,1)[None]; return a[i][:,j]*(1-u)*(1-v)+a[i+1][:,j]*u*(1-v)+a[i][:,j+1]*(1-u)*v+a[i+1][:,j+1]*u*v
	# the saved heights stand 5 blocks into their cells of 20; what the later steps changed (sea floor, dunes, lifted biomes) is the difference there, spread over the finer points
	cz=np.arange(-20000+5,20000,20); cx=np.arange(-8000+5,8000,20); I=np.flatnonzero((cz>=Z0+fs)&(cz<=z1+M-fs)); J=np.flatnonzero((cx>=X0+fs)&(cx<=x1+M-fs)); dl=H[I][:,J]-at(y,(cz[I]-Z0)/fs-.5,(cx[J]-X0)/fs-.5); g=lambda o,k,c: ((o+(np.arange(k)+.5)*fs)-c[0])/20
	ld=~L['sea'][I][:,J]; q=dl[ld] if ld.any() else dl; print('on land, saved minus new: middle %.2f, half within %.1f, 90 %% within %.1f blocks'%(np.median(q),np.median(abs(q)),np.quantile(abs(q),.9))); y=y+at(dl,g(Z0,h,cz[I]),g(X0,w,cx[J])); k=M//fs if M%fs==0 else 0
	if M%fs: sys.exit('step must divide 60')
	y=y[k:k+(z1-z0)//fs,k:k+(x1-x0)//fs]; np.savez_compressed(sys.argv[8],height=y.astype(np.float32).round(1)); print(y.shape,'%.0f s'%(time.time()-t))
