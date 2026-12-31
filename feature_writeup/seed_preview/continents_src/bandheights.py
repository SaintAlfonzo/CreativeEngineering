# SPDX-License-Identifier: GPL-3.0-only
from pangea import *; import pickle      # heights and relief of the land of every climate band, from finished worlds: python3 bandheights.py out.pkl 34 35 36
o={q:[] for q in range(5)}; e={q:[] for q in range(5)}
for no in map(int,sys.argv[2:]):
	s=seed_of(no); w,_=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); y=w['y']; land=(BD>0)&~low_sea(y); z=np.digitize(w['tq'],(-.45,-.15,.2,.55))
	for q in range(5): m=land&(z==q); o[q].append(y[m]); e[q].append(w['e'][m])
pickle.dump(({q:np.concatenate(v) for q,v in o.items()},{q:np.concatenate(v) for q,v in e.items()}),open(sys.argv[1],'wb')); print({q:len(np.concatenate(v))*.0025 for q,v in o.items()})
