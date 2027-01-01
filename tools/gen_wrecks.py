#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
Wrecks by size and position (feature_writeup/plan_structure_placement.md section 5.6) -> data of Creative Worldgen.

  python3 tools/gen_wrecks.py            writes the files
  python3 tools/gen_wrecks.py --check    fails when the files are not what this script would write

Structures creativeworldgen:wreck/<position>_<size>: sunk, beached, floating, frozen; debris, partial, full. They are put together
from the templates of Revamped Shipwrecks, which are only named here, never copied: a start piece of our own (one jigsaw block)
asks for a middle part of the wanted state, and the mod's own pools add front, back and loose debris. In no structure set yet, so
nothing generates by itself; /place structure shows them.
"""
import glob, gzip, io, json, re, struct, sys, zipfile
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / 'development/creativeWorldgen/src/main/resources/packs/revamped_shipwrecks/data/creativeworldgen'      # loaded only with the mod
MOD, NS = 'revamped_shipwrecks', 'creativeworldgen'
LIE = dict(rightsideup=4, upsidedown=2, onleftside=2, onrightside=2, upward=1, downward=1)      # how often a wreck lies which way
FLAT = ('rightsideup', 'upsidedown', 'onleftside', 'onrightside')                                # upright bows and sterns only on the sea floor
# connector of the middle part, states it may have (None: any), share of the size
SIZES = dict(
	full=[('long_sea', r'midsection_(sunk|damaged)|combo', 1)],
	partial=[('long_sea', r'midsection_(degraded|destroyed)', 4), ('back_short_sea', r'_(degraded|destroyed|damaged|sunk)_', 3), ('front_short_sea', r'_(degraded|destroyed|damaged|sunk)_', 3)],
	debris=[('back_short_sea', r'midsection_debris', 2), ('front_short_sea', r'midsection_debris', 2), ('alternative_backend', r'backend_chunk', 3), ('alternative_front', r'front_chunk', 3), ('loose_debris', r'loose_debris/loose', 4)])
# heightmap, biomes, depth of the jigsaw tree, start height (lowest, highest) for hulls and for debris; a hull's bottom lies 2 to 4 blocks below start height - 1
WHERE = dict(
	sunk=('OCEAN_FLOOR_WG', '#minecraft:is_ocean', 7, (2, 3), (0, 0)),
	beached=('OCEAN_FLOOR_WG', '#minecraft:is_beach', 2, None, None),      # depth per template, see BURIED
	floating=('WORLD_SURFACE_WG', '#minecraft:is_ocean', 2, (0, 0), (-1, -1)),
	frozen=('WORLD_SURFACE_WG', ['minecraft:frozen_ocean', 'minecraft:deep_frozen_ocean'], 2, (3, 3), (0, 0)))      # on the ice sheet (sea level); up in icebergs needs code

# On the beach: share of the wrecks that are buried, and how much of their height stands out (STP-95); the others lie 2 to 4 blocks deep
BURIED, OUTSIDE = .7, (.10, .17)          # the least that stands out: the game picks one of several connectors, the others show 1 or 2 blocks more
AIR = ('minecraft:air', 'minecraft:structure_void', 'minecraft:jigsaw', 'minecraft:water')


def nbt_read(b):
	f = io.BytesIO(gzip.decompress(b) if b[:2] == b'\x1f\x8b' else b); u = lambda c, n: struct.unpack('>' + c, f.read(n))[0]; text = lambda: f.read(u('H', 2)).decode('utf8', 'replace'); num = {1: 'b1', 2: 'h2', 3: 'i4', 4: 'q8', 5: 'f4', 6: 'd8'}
	def v(t):
		if t in num: return u(num[t][0], int(num[t][1]))
		if t == 8: return text()
		if t == 9: k = u('b', 1); return [v(k) for _ in range(u('i', 4))]
		if t == 10:
			d = {}
			while (k := u('b', 1)): m = text(); d[m] = v(k)
			return d
		n = u('i', 4); return f.read(n) if t == 7 else [u(*(('i', 4) if t == 11 else ('q', 8))) for _ in range(n)]
	t = u('b', 1); text(); return v(t)


def nbt_write(d):                                # int, str, list, dict
	s = lambda x: struct.pack('>H', len(x.encode())) + x.encode(); kind = lambda x: 3 if isinstance(x, int) else 8 if isinstance(x, str) else 9 if isinstance(x, list) else 10
	def v(x):
		k = kind(x)
		return struct.pack('>i', x) if k == 3 else s(x) if k == 8 else struct.pack('>bi', kind(x[0]) if x else 0, len(x)) + b''.join(map(v, x)) if k == 9 else b''.join(bytes([kind(y)]) + s(n) + v(y) for n, y in x.items()) + b'\0'
	return gzip.compress(b'\x0a' + s('') + v(d), mtime=0)


def main():
	z = zipfile.ZipFile(next(iter(glob.glob(str(ROOT / 'mods/Revamped Shipwrecks*.jar'))))); names = set(z.namelist()); base = f'data/{MOD}/'; files = {}; cache = {}
	def read(loc):                               # connectors (name, orientation, y, wanted name, pool), lowest and highest block
		if loc not in cache:
			q = nbt_read(z.read(f'{base}structures/{loc.split(":")[1]}.nbt')); ys = [b['pos'][1] for b in q['blocks'] if q['palette'][b['state']]['Name'] not in AIR]
			cache[loc] = [(b['nbt']['name'].split(':')[-1], q['palette'][b['state']]['Properties']['orientation'], b['pos'][1], b['nbt']['target'], b['nbt']['pool']) for b in q['blocks'] if 'pool' in b.get('nbt', {})], min(ys), max(ys) + 1
		return cache[loc]
	links = lambda loc: {(a[0], a[1]) for a in read(loc)[0]}
	def reach(loc):                              # lowest and highest block with the bow and stern it gets on average
		J, lo, hi = read(loc)
		for _, _, y, target, name in J:
			f = f"{base}worldgen/template_pool/{name.split(':')[1]}.json"
			if target.split(':')[1] not in ('front', 'backend') or f not in names: continue
			kids = [(y - a[2] + read(k)[1], y - a[2] + read(k)[2]) for e in json.loads(z.read(f))['elements'] if (k := e['element'].get('location')) for a in read(k)[0] if 'minecraft:' + a[0] == target]
			if kids: lo = min(lo, round(sum(k[0] for k in kids) / len(kids))); hi = max(hi, round(sum(k[1] for k in kids) / len(kids)))
		return lo, hi
	found = {}                                   # template: its element in the mod's pools, with its processors
	for n in sorted(names):
		if n.startswith(base + 'worldgen/template_pool/') and n.endswith('.json'):
			for e in json.loads(z.read(n))['elements']:
				if 'location' in e['element']: found.setdefault(e['element']['location'], e['element'])
	way = lambda loc: (re.search(r'/orientation/(\w+)/', loc) or [0, 'loose'])[1]
	wood = lambda loc: loc.split('shipwreck/')[1].split('/')[0]
	def pool(name, elements): files[f'worldgen/template_pool/wreck/{name}.json'] = json.dumps(dict(name=f'{NS}:wreck/{name}', fallback='minecraft:empty', elements=elements), indent='\t') + '\n'
	def piece(name, want, link, y, below):       # start piece: one jigsaw block y blocks up
		block = dict(pos=[0, y, 0], state=0, nbt=dict(id='minecraft:jigsaw', name='minecraft:empty', target=f'minecraft:{link}', pool=f'{NS}:wreck/{want}', joint='rollable' if below else 'aligned', final_state='minecraft:structure_void'))
		void = [dict(pos=[0, 0, 0], state=1)] if y else []; palette = [dict(Name='minecraft:jigsaw', Properties=dict(orientation='up_north' if below else 'north_up'))] + ([dict(Name='minecraft:structure_void')] if y else [])
		files[f'structures/wreck/{name}.nbt'] = nbt_write(dict(size=[1, y + 1, 1], entities=[], blocks=void + [block], palette=palette, DataVersion=3120))
	single = lambda name, weight: dict(weight=weight, element=dict(element_type='minecraft:single_pool_element', location=f'{NS}:wreck/{name}', projection='rigid', processors='minecraft:empty'))
	report = {}; sand = {}                       # size: start height of its beached structure
	for flat in (False, True):
		for size, parts in SIZES.items():
			start = []
			for link, state, share in parts:
				got = defaultdict(list)
				for loc in sorted(found):
					if re.search(state, loc) and (not flat or way(loc) in FLAT + ('loose',)) and any(a == link for a, _ in links(loc)): got[wood(loc), way(loc)].append(loc)
				if not got: sys.exit(f'{size}: nothing has the connector {link}')
				most = max(LIE.get(w, 1) / len(l) for (_, w), l in got.items()); tail = f'{size}_{link}' + ('_flat' if flat else '')
				pool(tail, [dict(weight=max(1, round(60 * LIE.get(w, 1) / len(l) / most)), element=found[loc]) for (_, w), l in got.items() for loc in l]); report[tail] = (sum(map(len, got.values())), len({a for a, _ in got}), sorted({b for _, b in got}))
				up = {o for l in got.values() for loc in l for a, o in links(loc) if a == link}; below = all(o.startswith('down') for o in up)
				if not below and any(o.startswith(('down', 'up_')) for o in up): sys.exit(f'{tail}: mixed connectors {up}')
				y = 3 if size == 'debris' and not below else 0      # chunks stand on the jigsaw, middle parts hang 2 or 3 blocks below it
				piece(tail, tail, link, y, below); start.append(single(tail, share))
			pool(size + ('_flat' if flat else ''), start)
	# beached: templates that need the same depth share a pool; bottom of the template against the first free block of the beach = d
	for size, parts in SIZES.items():
		shown = []; group = defaultdict(lambda: defaultdict(float))      # (connector, height of the jigsaw over the beach, connector faces down): {template: weight}
		for link, state, share in parts:
			T = [loc for loc in sorted(found) if re.search(state, loc) and any(a == link for a, _ in links(loc))]; n = defaultdict(int)
			for loc in T: n[wood(loc), way(loc)] += 1
			W = {loc: LIE.get(way(loc), 1) / n[wood(loc), way(loc)] for loc in T}; total = sum(W.values())
			for loc in T:
				lo, hi = reach(loc); C = [(a[2], a[1].startswith('down')) for a in read(loc)[0] if a[0] == link]; below = C[0][1]; y = max(c[0] for c in C); out = sorted({max(1, round(q * (hi - lo))) for q in OUTSIDE})
				ways = [(v - hi, BURIED / len(out)) for v in out] + [(-(3 if hi - lo > 5 else 1 if hi - lo > 2 else 0) - lo, 1 - BURIED)]
				for d, w in ways: group[link, d + y - (1 if below else 0), below][loc] += share * w * W[loc] / total
				shown += [(v, hi - lo) for v in out]
		least = min(k[1] for k in group); sand[size] = least + 1; most = max(sum(g.values()) for g in group.values()); start = []
		for (link, y, below), g in sorted(group.items()):
			name = f'{size}_{link}_beach_{y - least}'; top = max(g.values()); pool(name, [dict(weight=max(1, round(60 * w / top)), element=found[loc]) for loc, w in g.items()]); piece(name, name, link, y - least, below); start.append(single(name, max(1, round(120 * sum(g.values()) / most))))
		pool(f'{size}_beach', start); q = [v / h for v, h in shown if h > 3]; report[f'{size} on the beach'] = (len(start), 'start pieces; buried ones show at least', f'{sum(q) / len(q):.0%} on average')
	for place, (height, biomes, depth, hull, loose) in WHERE.items():
		for size in SIZES:
			lo, hi = (sand[size],) * 2 if place == 'beached' else loose if size == 'debris' else hull; at = dict(absolute=lo) if lo == hi else dict(type='minecraft:uniform', min_inclusive=dict(absolute=lo), max_inclusive=dict(absolute=hi))
			files[f'worldgen/structure/wreck/{place}_{size}.json'] = json.dumps(dict(type='minecraft:jigsaw', biomes=biomes, step='surface_structures', terrain_adaptation='none', spawn_overrides={}, start_pool=f'{NS}:wreck/{size}' + ('' if place == 'sunk' else '_beach' if place == 'beached' else '_flat'), size=depth, start_height=at, project_start_to_heightmap=height, max_distance_from_center=100, use_expansion_hack=False), indent='\t') + '\n'
	bad = []; mine = {p.relative_to(OUT).as_posix() for d in ('worldgen/template_pool', 'worldgen/structure', 'structures') for p in (OUT / d / 'wreck').glob('*.*')}
	for p, text in files.items():
		data = text if isinstance(text, bytes) else text.encode(); q = OUT / p
		if '--check' in sys.argv: bad += [p] if not q.exists() or q.read_bytes() != data else []
		else: q.parent.mkdir(parents=True, exist_ok=True); q.write_bytes(data)
	for p in mine - set(files):
		if '--check' in sys.argv: bad.append(p)
		else: (OUT / p).unlink()
	if bad: sys.exit('not up to date, run python3 tools/gen_wrecks.py: ' + ', '.join(bad[:5]))
	for k, v in report.items(): print(k, v)
	print(len(files), 'files')


if __name__ == '__main__': main()
