# SPDX-License-Identifier: GPL-3.0-only
from climate import *
ev=Ev(1,'0 0 1000 4','nm'); ev.memo; params(ev); n=[k for k in ev.memo if any(os.path.exists(f"{b}/{k.split(':')[0]}/worldgen/noise/{k.split(':')[1]}.json") for b in BASES)]; n=[k for k in n if not k.endswith('continentalness')]; json.dump(n,open(D+'names.json','w')); print(n)
