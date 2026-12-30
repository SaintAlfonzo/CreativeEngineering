# SPDX-License-Identifier: GPL-3.0-only
from climate import *
r=np.linspace(-.6,.6,1201).astype(np.float32); z=np.zeros_like(r)
def prof(c,te):
    ev=Ev(1,'0 0 1000 4','bd',given={'tectonic:overworld/continents':z+c,'tectonic:overworld/erosion':z+te,'tectonic:overworld/ridges':r}); ev.memo.update({n:z for n in ('tectonic:offset/1','tectonic:offset/2','tectonic:offset/3')})
    off=np.broadcast_to(ev('minecraft:overworld/offset'),r.shape); return 128+128*(off+DEP),np.broadcast_to(ev('minecraft:overworld/ridges'),r.shape)
print('ground at the river line / 0.05 / 0.1 / 0.2 / 0.5 away; |r| up to which ground is under 63; |r| up to which the biome can be river')
for c in (-.1,.05,.2,.5,.9):
    for te in (0,.15,.24,.3,.45,.8):
        y,q=prof(c,te); at=lambda v: y[np.argmin(abs(r-v))]; w=abs(r[y<63]); rv=abs(r[abs(q)<=.05]); print('c %.2f e %.2f | %s | wet %.3f biome %.3f'%(c,te,' '.join('%4.0f'%at(v) for v in (0.001,.05,.1,.2,.5)),w.max() if len(w) else 0,rv.max() if len(rv) else 0))
