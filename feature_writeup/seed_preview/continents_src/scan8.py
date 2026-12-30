# SPDX-License-Identifier: GPL-3.0-only
import os; os.environ.update(WB='46000',BOUNDS='1')      # draws random seeds, keeps those with at least two separate large landmasses and enough land
from bigger import *; import pickle; B=bounds; SET['D'].update(z=B.SIZE,p=B.PART,gap=B.GAP,w=B.NECK,g=400); x_=B.grid(WB//STEP,STEP); BD=B.edge(x_,x_)
def go(s): a=shape_big(s,B.LAND)[1]&(BD>=500); os.system(f'rm -f {D}r_{os.getpid()}_*'); L=label(a); A=np.bincount(L.ravel())*.0025; A[0]=0; return s,a,(a&(BD>0)).sum()/(BD>0).sum()*100,np.sort(A[A>=20])[::-1].round()
if __name__=='__main__':
	t=time.time(); SD=[secrets.randbits(64)-2**63 for _ in range(int(sys.argv[1]))]
	with Pool(6) as Q_: R=Q_.map(go,SD,chunksize=1)
	pickle.dump(R,open(D+'scan8.pkl','wb')); ok=lambda l,A: 45<=l<=62 and len(A)>=2 and A[0]<=.68*A.sum() and (A>=35).sum()>=2
	w,h=190,440; m=WB//STEP//2; im=Image.new('RGB',(12*(w+8),((len(R)+11)//12)*(h+30)),(255,255,255)); d=ImageDraw.Draw(im)
	for k,(s,a,l,A) in enumerate(R): p=Image.fromarray(np.where(a[m-440:m+440,m-190:m+190,None],(196,190,150),(58,106,176)).astype('uint8')).resize((w,h),Image.LANCZOS); ImageDraw.Draw(p).rectangle((20,20,170,420),outline=(0,0,0)); x,y=k%12*(w+8),k//12*(h+30); im.paste(p,(x,y)); d.text((x,y+h+6),'%d%s %.0f %% %s'%(k,'*' if ok(l,A) else '',l,A[:4].astype(int).tolist()),fill=(0,0,0))
	im.save(sys.argv[2]); print('land mean %.0f'%np.mean([r[2] for r in R]),'fit',[k for k,r in enumerate(R) if ok(r[2],r[3])],'%.0f s'%(time.time()-t))
