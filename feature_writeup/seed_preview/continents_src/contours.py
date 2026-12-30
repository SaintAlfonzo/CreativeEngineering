# SPDX-License-Identifier: GPL-3.0-only
from route import *
def contours(f,ok):                            # lines where f is zero, as paths of points
    n=len(f); gy,gx=np.gradient(f); used=np.zeros((n,n),bool); out=[]; sx=(f[:,:-1]*f[:,1:]<0); C=np.argwhere(sx[:-1]&ok[:-1,:-1])
    def at(a,p): i,j=int(p[0]),int(p[1]); u,v=p[0]-i,p[1]-j; return (a[i,j]*(1-u)+a[i+1,j]*u)*(1-v)+(a[i,j+1]*(1-u)+a[i+1,j+1]*u)*v
    for c in C:
        if used[tuple(c)]: continue
        half=[]
        for sg in (1,-1):
            p=c.astype(float); P=[]; last=None
            for q in range(900):
                if not(3<p[0]<n-5 and 3<p[1]<n-5): break
                g=np.array((at(gy,p),at(gx,p))); m=np.hypot(*g)+1e-9; p=p-g/m*np.clip(at(f,p)/m,-1,1); i,j=int(round(p[0])),int(round(p[1]))
                if not ok[i,j] or (q>6 and used[i,j]): break
                P.append(p.copy()); t=np.array((-g[1],g[0]))/m*sg; t=t if last is None or t@last>0 else -t; last=t; p=p+t
            for a in P: used[int(round(a[0]))-1:int(round(a[0]))+2,int(round(a[1]))-1:int(round(a[1]))+2]=True
            half.append(P)
        P=half[1][::-1]+half[0][1:]
        if len(P)>8: out.append(np.array(P))
    return out
