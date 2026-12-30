# SPDX-License-Identifier: GPL-3.0-only
from isl import *
CL=np.array([(74,125,62),(250,235,170),(245,185,70),(225,95,50)],float)   # landmass, small <1, medium 1-5, large 5-20
def paint(m):
    L=label(m); A=np.bincount(L.ravel())*km; A[0]=0; k=np.where(A>=20,0,np.where(A>=5,3,np.where(A>=1,2,1))); return np.where(m[...,None],CL[k[L]],B).astype('uint8')
if __name__=='__main__':
    level(.5); s=3001; st=base(s,'C',56000); P=[]
    for k,q in ((1,(0,0,0)),(1,(0,0,350)),(1,(.2,0,200)),(1,(.35,-.08,200)),(.6,(.35,-.08,200)),(1.6,(.35,-.08,200))): P.append(Image.fromarray(paint(clump(st,swell(s,'C',56000,k,'l'),*q))).resize((720,720),Image.BOX))
    im=Image.new('RGB',(3*730,2*730),BG); [im.paste(p,(i%3*730,i//3*730)) for i,p in enumerate(P)]; im.save(S+'/look.png')
