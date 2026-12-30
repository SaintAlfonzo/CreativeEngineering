# SPDX-License-Identifier: GPL-3.0-only
from route import *
def g(s): ground_maps(s,.68)
if __name__=='__main__':
    t=time.time(); SD=[int(v) for v in open(D+'seeds16.txt').read().split()]; A=[int(v) for v in open(D+'seeds_new4.txt').read().split()]+[SD[i] for i in (8,5,0,12)]
    with Pool(2) as P: P.map(g,A,chunksize=1)
    print('grounds %.0f s'%(time.time()-t))
