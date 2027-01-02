# SPDX-License-Identifier: GPL-3.0-only
"""How much water runs where, and lines that end where they should (feature_writeup/plan_rivers.md, section 10; RIV-133 to RIV-138, RIV-163 to RIV-167).
Used by water_net.py (ends, joins, lakes that grow) and world_export.py (width, depth, sections, water speed).

Flow rate = average cross section in blocks. Lines are arrays of (z, x), one point per 10 blocks."""
import math
import numpy as np
from scipy import ndimage as N
import sea_rivers as S
W = S.W; Q = W.CELL
KN = dict(own=(45000, 14, .41), most=78, lake_depth=(4, 9),              # volume of a lake in blocks that gives this flow rate, and how the rate grows with it; largest rate above sea level; depth of a small and a large lake
	width=(6, 20), depth=(2, 5), straight=48, shallow=(150, 600), lost=.45,    # above sea level: limits; least length of a straight; where a straight starts to get shallow and where it ends in a pond; share of the cross section gone by then
	sea=(95, 215), sea_width=(20, 48), sea_depth=(3, 7), deep=(38, 120),      # continental rivers: range of the rate, limits; underground rivers: range of the rate
	join=220, far=700, into_sea=70, hug=130)                                       # farthest gap closed at an end, and when nothing else is near, blocks a mouth runs on into the sea, distance to the sea at which a river that runs along a coast ends
SHAPE = dict(plains=6.5, forest=4.3, hills=3., stone=2., jungle=3.6, dry=5.5, swamp=8.)      # width by depth
VALLEY = dict(plains=(80, 120), forest=(40, 60), hills=(25, 40), stone=(10, 20), jungle=(22, 40), dry=(50, 80), swamp=(70, 110))      # blocks to each side
OPEN = dict(stone=130, jungle=170)                                        # ground up to this height is cut open, elsewhere up to y 95
SPEED = dict(plains=.8, dry=.8, swamp=.7, jungle=1.25, stone=1.25, hills=1.1, forest=1.)      # current of the water by land

def family(name):                                # one of SHAPE for a biome
	n = str(name).split(':')[-1]; has = lambda *k: any(v in n for v in k)
	if has('swamp', 'marsh', 'mangrove'): return 'swamp'
	if has('jungle', 'rainforest'): return 'jungle'
	if has('cliff', 'peak', 'stony', 'spire', 'rocky', 'mountain', 'jagged', 'volcan', 'canyon', 'chasm', 'slopes', 'caldera', 'yosemite', 'shield'): return 'stone'
	if has('badlands', 'desert', 'mesa', 'sands', 'savanna', 'brushland', 'shrubland', 'oasis', 'steppe'): return 'dry'
	if has('highland', 'windswept', 'hills', 'plateau', 'grove', 'bryce'): return 'hills'
	if has('forest', 'taiga', 'wood'): return 'forest'
	return 'plains'

def lands(w, p): c = cell(w.biome, p); return [family(w.short[k]) for k in c]

def length(p): return np.r_[0, np.cumsum(np.hypot(*np.diff(p, axis=0).T))]
def even(p, step=10): r = length(p); u = np.linspace(0, r[-1], max(2, round(r[-1] / step) + 1)); return np.stack([np.interp(u, r, p[:, a]) for a in (0, 1)], 1)
def cell(a, p): i, j = np.clip(np.floor((np.asarray(p) + (W.HZ, W.HX)) / Q).astype(int), 0, np.array(a.shape) - 1).T; return a[i, j]

def turn(p, at, along, n=9):                     # a smooth way from the last points of a line to a point of another river, arriving along its direction
	a = p[-1]; v = p[-1] - p[max(len(p) - 5, 0)]; v = v / max(np.hypot(*v), 1e-6); d = np.hypot(*(at - a)); t = np.linspace(0, 1, n)[1:, None]; m0, m1 = v * d, along * d
	return np.r_[p, (2 * t ** 3 - 3 * t ** 2 + 1) * a + (t ** 3 - 2 * t ** 2 + t) * m0 + (-2 * t ** 3 + 3 * t ** 2) * at + (t ** 3 - t ** 2) * m1]

def tidy(lines, sea, lake, half=17):             # lines: [(points, can it be cut short)] in the order they were placed -> new points, and what each end meets
	away = N.distance_transform_edt(~sea, return_indices=True); dist = away[0] * Q; near = away[1]; wet = N.binary_dilation(lake, iterations=2); out = []; ends = []; done = []
	for p, _ in lines:
		p = np.asarray(p, float); tell = []
		for side in (0, 1):                          # one end after the other, always as the last point
			p = p[::-1]; k = len(p); got = None
			if cell(wet, p[-1:])[0]: tell.append('lake'); continue
			d = cell(dist, p); mid = k // 3
			hug = next((n for n in range(mid, k) if d[n] < KN['hug'] and (k - n) * 10 > 1.7 * d[n] + 80), None) if d[-1] < 200 else None      # along the coast: to the sea at once
			if hug is not None: p = p[:hug + 1]; d = d[:hug + 1]
			for reach in (KN['join'], KN['far']):      # farther only when nothing else is near
				best = (reach, None)
				for o in done:                             # another river: stop where it is first met, never on the far side
					r = np.hypot(p[mid:, None, 0] - o[None, :, 0], p[mid:, None, 1] - o[None, :, 1]); m = r.min(1); hit = np.flatnonzero(m < half + 9); n = int(hit[0]) if len(hit) else int(m.argmin())
					if hit.size and (k - mid - n) * 10 < 400 or m[n] < best[0] and not hit.size: best = (0 if hit.size else m[n], (o, n + mid, int(r[n].argmin())))
					if best[0] == 0: break
				if best[1] or d[-1] < 260: break
			if best[1] and (best[0] == 0 or best[0] < d[-1]):
				o, n, j = best[1]; p = p[:max(n - 2, 2)]; go = p[-1] - p[max(len(p) - 6, 0)]; t = o[min(j + 2, len(o) - 1)] - o[max(j - 2, 0)]; t = t / max(np.hypot(*t), 1e-6); s = 1 if t @ go >= 0 else -1; i = int(np.clip(j + 4 * s, 0, len(o) - 1)); p = turn(p, o[i], t * s); got = 'river'
			elif d[-1] < 260:                          # the sea: straight on into it
				q = near[(slice(None), *np.clip(np.floor((p[-1] + (W.HZ, W.HX)) / Q).astype(int), 0, np.array(sea.shape) - 1))] * Q + Q / 2 - (W.HZ, W.HX); v = q - p[-1]; L = max(np.hypot(*v), 1e-6); v = v / L if L > 15 else (p[-1] - p[-4]) / max(np.hypot(*(p[-1] - p[-4])), 1e-6); n = math.ceil((L + KN['into_sea']) / 10); p = np.r_[p, p[-1] + np.arange(1, n + 1)[:, None] * 10 * v]; f = len(p) - n; m_ = slice(max(f - 9, 1), min(f + 5, len(p) - 1)); p[m_] = N.uniform_filter1d(N.uniform_filter1d(p, 7, axis=0, mode='nearest'), 5, axis=0, mode='nearest')[m_]; got = 'sea'
			tell.append(got)
		p = even(p); out.append(p); ends.append(tuple(tell)); done.append(p)
	return out, ends

def own(wide):                                   # flow rate a lake has by itself
	v = math.pi * wide * wide / 4 * np.interp(wide, (120, 500), KN['lake_depth']); a, b, c = KN['own']; return float(min(b * (v / a) ** c, KN['most']))

def rates(flow):                                 # rivers above sea level (flowing.py) -> flow rate per point; lakes add up, joins add up, long straights lose some
	F = {k: e for k, e in enumerate(flow) if e['check']}; lake = {e['lake']: k for k, e in F.items()}; into = {}
	for k, e in F.items():
		if e['end'] == 'high lake' and e.get('to_lake') in lake: into[k] = (lake[e['to_lake']], 0)
		elif e['end'] == 'flowing river':
			o = min((float(np.hypot(*(f['points'] - e['points'][-1]).T).min()), j) for j, f in F.items() if j != k)[1] if len(F) > 1 else None
			if o is not None: into[k] = (o, int(np.hypot(*(F[o]['points'] - e['points'][-1]).T).argmin()))
	q = {k: np.full(len(e['points']), own(e['wide'])) for k, e in F.items()}
	for _ in range(len(F) + 1):
		new = {k: np.full(len(e['points']), own(e['wide'])) for k, e in F.items()}
		for k, (o, at) in into.items(): new[o][at:] += q[k][-1]
		for k, e in F.items():
			keep = np.ones(len(new[k]))
			for a, b, flat in parts(e['water']):
				if flat: x = np.clip((np.arange(b - a) * 10 - KN['shallow'][0]) / (KN['shallow'][1] - KN['shallow'][0]), 0, 1); keep[a:b] *= 1 - KN['lost'] * x; keep[b:] *= keep[b - 1] / max(keep[a], 1e-6)
			new[k] = np.minimum(new[k] * keep, KN['most'])
		if all(np.allclose(new[k], q[k]) for k in q): break
		q = new
	return q

def parts(v):                                    # sections of a river: (from, to, is it a straight); flat pieces that are too short belong to the falling water around them
	v = np.asarray(v, float); flat = np.r_[abs(np.diff(v)) < .05, False]; flat[-1] = flat[-2] if len(v) > 1 else True; e = np.r_[0, np.flatnonzero(flat[1:] != flat[:-1]) + 1, len(v)]; out = []
	for a, b in zip(e[:-1], e[1:]):
		f = bool(flat[a] and (b - a) * 10 >= KN['straight'] and a > 0)      # every flow starts with falling water
		if out and out[-1][2] == f: out[-1] = (out[-1][0], b, f)
		else: out.append((int(a), int(b), f))
	return out

def size(q, fam, width, depth):                  # width and depth of a cross section by the land it runs through
	r = np.array([SHAPE[f] for f in fam]); r = N.uniform_filter1d(r, 9, mode='nearest'); w = np.clip(np.sqrt(q * r), *width); d = np.clip(q / w, *depth); return np.clip(q / d, *width), d

def speed(q, w, d, v=None, secs=()):             # water speed of every section: deep and narrow is fast, falling water faster by its slope
	s = np.zeros(len(w))
	for a, b, flat in secs or [(0, len(w), True)]:
		m = slice(a, b); base = .35 * math.sqrt(float(np.mean(d[m]))) * (float(np.mean(d[m])) / float(np.mean(w[m])) * 4) ** .35; fall = 0 if v is None or b - a < 2 else max(0., float(v[a] - v[b - 1])) / ((b - a) * 10); s[m] = base * (1 + 9 * fall)
	return s

def grown(flow):                                 # lakes too small for the water that leaves them: how much wider they have to be
	q = rates(flow); return {e['lake']: round(min((float(q[k][0]) / own(e['wide'])) ** (1 / (2.3 * KN['own'][2])), 1.7), 2) for k, e in enumerate(flow) if e['check'] and q[k][0] > 1.35 * own(e['wide'])}

def shallow_end(e):                              # a straight that runs on too long ends the river in a pond there -> index of that point, or nothing
	for a, b, flat in parts(e['water']):
		if flat and (b - a) * 10 > KN['shallow'][1] + 60: return a + KN['shallow'][1] // 10
	return None

def wave(rng, n, every, least=3):                # smooth random numbers along a line, about -1 to 1, one per point
	k = max(least, int(n * 10 / every) + 3); return np.interp(np.linspace(0, k - 1.001, n), np.arange(k), rng.uniform(-1, 1, k)) if n else np.zeros(0)

def soft(a, n): return N.uniform_filter1d(N.uniform_filter1d(np.asarray(a, float), n, mode='nearest'), n, mode='nearest')

def bend(p):                                     # -1 to 1 along a river: which side is the outside of the curve (Shaper.java, Near)
	if len(p) < 8: return np.zeros(len(p))
	x, z = soft(p[:, 1], 3), soft(p[:, 0], 3); a = np.unwrap(np.arctan2(np.gradient(z), np.gradient(x))); return np.clip(-soft(np.gradient(a), 5) / 10 * 45, -1, 1)

def mouths(w, d, n=5, much=.45):                 # wider and shallower where it meets other water
	k = np.minimum(np.arange(len(w)), np.arange(len(w))[::-1]); u = np.clip(1 - k / n, 0, 1); return w * (1 + much * u), d * (1 - .25 * u)

def valley(rng, fam, n): lo, hi = np.array([VALLEY[f] for f in fam], float).T; return soft(lo + (hi - lo) * (wave(rng, n, 300) * .5 + .5), 5)

def table(p, level, width, depth, side, roof=0, lush=0, v=0):      # what the game reads, one row per point
	n = len(p); f = lambda a: np.broadcast_to(np.asarray(a, float), n); return np.c_[p[:, 1], p[:, 0], f(level), f(width) / 2, f(depth), f(side), f(roof), bend(p), f(lush), f(v)].round(3)

def continental(rng, p, fam, rate):              # one rate from start to end, width and depth by the land
	w, d = size(rate, fam, KN['sea_width'], KN['sea_depth']); w = soft(w, 7) * (1 + .12 * wave(rng, len(p), 220)); d = np.clip(rate / w, *KN['sea_depth']); s = speed(rate, w, d); return w, d, valley(rng, fam, len(p)), s

def tunnel(rng, p, joints):                      # 10 to 24 wide, 8 to 22 high, bulges up to 32 and pinches, a small mouth; joints: points where it forks, joins or comes out
	n = len(p); base = rng.uniform(13, 19); w = base * np.exp(.24 * wave(rng, n, 120)); h = rng.uniform(11, 16) * np.exp(.3 * wave(rng, n, 90)); d = np.clip(4.6 + 1.5 * wave(rng, n, 110), 3, 7); k = np.arange(n)
	for at in rng.uniform(0, n, rng.poisson(n / 32)): u = np.exp(-((k - at) / rng.uniform(1.6, 3.4)) ** 2); s = rng.choice((-1, 1)); w = w + s * u * rng.uniform(5, 11); h = h + s * u * rng.uniform(2, 7)
	w = np.clip(w, 7, 32); h = np.clip(h, 5, 22); far = np.full(n, 99.); near = np.full(n, 99.)
	for z, x, out in joints:
		r = np.hypot(p[:, 0] - z, p[:, 1] - x) / 10; near = np.minimum(near, r)
		if out: far = np.minimum(far, r)
	u = np.clip(1 - (far - 1.5) / 5, 0, 1); w = w * (1 - u) + rng.uniform(7, 10) * u; h = h * (1 - u) + rng.uniform(5, 7) * u; rate = w * d; s = speed(0, w, d) * 1.7; return w, d, h, np.clip(1.15 - near / 16, .12, 1), s

def elevated(rng, e, fam):                       # a river above sea level: rates of its sections, calm water wide and flat, a pond where it gives out
	q, v, p = e['rate'], e['water'], e['points']; secs = parts(v); w, d = size(q, fam, KN['width'], KN['depth']); W_, D_ = w.copy(), d.copy()
	for a, b, flat in secs: m = slice(a, b); W_[m], D_[m] = w[m].mean(), d[m].mean()
	w = soft(W_, 4); d = soft(D_, 4)
	for a, b, flat in secs:
		if flat: x = np.clip((np.arange(b - a) * 10 - KN['shallow'][0]) / (KN['shallow'][1] - KN['shallow'][0]), 0, 1); w[a:b] *= 1 + .5 * x; d[a:b] = np.maximum(d[a:b] * (1 - .6 * x), 1.2)
	w = np.clip(w * (1 + .16 * wave(rng, len(p), 90)), *KN['width']); s = speed(q, w, d, v, secs); w, d = mouths(w, d)
	if e['end'] == 'pond': r = np.clip(2.2 * math.sqrt(q[-1]) + 4, 11, 22); k = np.arange(len(p))[::-1]; w = np.maximum(w, 2 * np.sqrt(np.maximum(r * r - (k * 10.) ** 2, 0))); d = np.where(k < 3, 3.5, d)
	return w, d, np.minimum(valley(rng, fam, len(p)) * .7, 60), s, secs

def islets(y, step):                             # how much lower the ground gets so that islets sink and thin islands stay low (RIV-126, RIV-152)
	dry = y > 61.5; lab, _ = N.label(dry); area = np.bincount(lab.ravel()); area[0] = 0; main = lab == area.argmax(); far = N.distance_transform_edt(~main) * step; big = area[lab] * step * step >= 1000; isle = dry & ~main & big & (area[lab] * step * step < 250000)
	cap = np.where(~main & (far < 320) & ~(dry & big), 62 - 9 * np.clip((far - 15) / 40, 0, 1), 1e9); cap = np.where(isle, 64 + .9 * step * N.distance_transform_edt(isle), cap); less = np.minimum(cap - y, 0); return np.where(less < 0, less, N.gaussian_filter(less, 8 / step) * ~main)
