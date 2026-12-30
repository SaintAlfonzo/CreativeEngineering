# SPDX-License-Identifier: GPL-3.0-only
from route import *
def g(s):
    for p in ((0,.68,.84) if s in A[:2] else (0,)): base_maps(s,p)
if __name__=='__main__':
    t=time.time(); A=[int(v) for v in open(D+'seeds_new4.txt').read().split()]
    with Pool(2) as P: P.map(g,A,chunksize=1)
    print('grounds %.0f s'%(time.time()-t))
