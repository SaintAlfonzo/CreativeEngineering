#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline snow drift judge for a scratch world's region files (run r1206cs, rows CWG-12 to CWG-15; creative_worldgen.md).

    drift_judge.py LEVEL --box X0 Z0 X1 Z1 [--min-drift N] [--max-walls N] [--max-wet N] [--glass] [--json FILE]

LEVEL is a world or dimension folder holding region/ ('@' = the level-name of ./server.properties). Every column of the
full chunks in the box is read from the WORLD_SURFACE top down: the pile is the run of snow layer cells (minecraft:snow by
its layers, any other block with 'snow' in its id and a layers property by its layers (Snow! Real Magic cells), and with
--glass minecraft:glass as 8: the debugGlass full cells), the support the first block under it. Snow blocks and powder
snow end the pile (drift cells are snow layers, natural mountain ground is snow blocks). A drift column has a pile of 3
layers or more (natural snow is 1).

Prints: columns and chunks read; drift columns and the chunks holding one (with the share of chunks); pile histogram
(layers, banded); supports under drift columns by id, split at 16 layers (cryosol up to 16, permafrost over 16);
`walls` = drift columns whose snow surface stands more than 1 block above both its own ground and a neighbor's top
(creative_worldgen.md: no snow wall taller than a block); `wet` = snow cells of drift columns with water or lava beside
them (6 sides; CWG-14 no snow beside water). Exit 1 when drift columns < --min-drift (default 1), walls > --max-walls or
wet > --max-wet (both default: no limit); exit 2 on a missing region folder. Pure reader: changes nothing.
"""
import collections, glob, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import region_blocks as rb  # noqa: E402  (main runs only as a script)

DRIFT_MIN = 3


def palette_states(sec):
	bs = sec.get('block_states') or {}
	pal = [(e.get('Name', '?'), e.get('Properties') or {}) for e in bs.get('palette') or []]
	if not pal: return [], None
	if len(pal) == 1 or not bs.get('data'): return pal, [0] * 4096
	return pal, rb.unpack(bs['data'], rb.bits_for(len(pal), 4), 4096)


def snow_layers(name, props, glass):
	if glass and name == 'minecraft:glass': return 8
	if 'snow' in name and 'layers' in props:
		try:
			return int(props['layers'])
		except ValueError:
			return 0
	return 0


def main():
	a = sys.argv[1:]
	if not a or a[0].startswith('-'):
		sys.exit(__doc__)
	level = a[0]
	if level == '@':
		level = [l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name=')][0]

	def opt(name, n=1, conv=str):
		if name not in a: return None
		i = a.index(name)
		v = [conv(x) for x in a[i + 1:i + 1 + n]]
		return v if n > 1 else v[0]

	box = opt('--box', 4, int)
	glass = '--glass' in a
	min_drift = opt('--min-drift', 1, int)
	max_walls = opt('--max-walls', 1, int)
	max_wet = opt('--max-wet', 1, int)
	rdir = os.path.join(level, 'region')
	if not os.path.isdir(rdir):
		print('no region folder in %s' % level)
		sys.exit(2)

	cells = {}      # (x, y, z) -> (name, props) for the columns' upper blocks only
	cols = {}       # (x, z) -> dict(top, pile, support, ground)
	chunks_read, chunks_drift = 0, set()
	for path in sorted(glob.glob(os.path.join(rdir, 'r.*.mca'))):
		for d in rb.chunks(path, box):
			if not rb.full(d): continue
			cx, cz = d.get('xPos'), d.get('zPos')
			if cx is None: continue
			if box and not rb.in_box(cx, cz, box): continue
			hm = rb.surface(d)
			if not hm: continue
			chunks_read += 1
			secs = {}
			for s in d.get('sections') or []:
				pal, idx = palette_states(s)
				if pal: secs[s.get('Y')] = (pal, idx)

			def at(x, y, z):
				s = secs.get(y >> 4)
				if not s: return ('minecraft:air', {})
				pal, idx = s
				return pal[idx[((y & 15) * 16 + (z & 15)) * 16 + (x & 15)]]

			for lz in range(16):
				for lx in range(16):
					x, z = cx * 16 + lx, cz * 16 + lz
					if box and not (min(box[0], box[2]) <= x <= max(box[0], box[2]) and min(box[1], box[3]) <= z <= max(box[1], box[3])):
						continue
					top = hm[lz * 16 + lx] - 1 + rb.MIN_Y
					y, pile, gl = top, 0, 0
					while y > rb.MIN_Y:
						st = at(x, y, z)
						n = snow_layers(st[0], st[1], glass)
						if not n: break
						cells[(x, y, z)] = st
						pile += n
						if st[0] == 'minecraft:glass': gl += 1
						y -= 1
					sup = at(x, y, z)
					cells[(x, y, z)] = sup
					for yy in range(y - 1, y - 3, -1):
						cells[(x, yy, z)] = at(x, yy, z)
					for yy in range(top + 1, top + 3):
						cells.setdefault((x, yy, z), at(x, yy, z))
					cols[(x, z)] = {'top': top, 'pile': pile, 'support': sup[0], 'ground': y + 1, 'chunk': (cx, cz), 'glass': gl}
					if pile >= DRIFT_MIN: chunks_drift.add((cx, cz))

	drift = {k: v for k, v in cols.items() if v['pile'] >= DRIFT_MIN}
	hist = collections.Counter()
	sup_shallow, sup_deep = collections.Counter(), collections.Counter()
	walls, wet = [], []
	for (x, z), c in drift.items():
		p = c['pile']
		hist['3-8' if p <= 8 else '9-16' if p <= 16 else '17-32' if p <= 32 else '33+'] += 1
		(sup_shallow if p <= 16 else sup_deep)[c['support']] += 1
		surf = c['ground'] + p / 8.0
		for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
			n = cols.get((x + dx, z + dz))
			if n is None: continue
			ntop = n['ground'] + n['pile'] / 8.0 if n['pile'] else n['top'] + 1
			if surf - max(ntop, c['ground']) > 1.0 + 1e-6:
				walls.append((x, z, p))
				break
		for y in range(c['ground'], c['top'] + 1):
			for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)):
				nb = cells.get((x + dx, y + dy, z + dz))
				if nb and nb[0] in ('minecraft:water', 'minecraft:lava'):
					wet.append((x, y, z))
					break

	# shapes = 8-connected groups of drift columns (a snowfield spans several chunks, so the chunk share is not the
	# placement rate: creative_worldgen.md rates are per chunk of shapes, r1206cs5)
	seen, shapes = set(), []
	for k in drift:
		if k in seen: continue
		seen.add(k)
		todo, peak, size, members = [k], 0, 0, []
		while todo:
			x, z = todo.pop()
			size += 1
			members.append((x, z))
			peak = max(peak, drift[(x, z)]['pile'])
			for dx in (-1, 0, 1):
				for dz in (-1, 0, 1):
					n = (x + dx, z + dz)
					if n in drift and n not in seen:
						seen.add(n)
						todo.append(n)
		shapes.append((size, peak))
		for m in members: drift[m]['peak'] = peak
	# with --glass: shapes that hold a debugGlass cell are the ones the drift feature placed (other 3+ layer piles are not)
	gshapes = 0
	if glass:
		gseen = set()
		for k, v in drift.items():
			if not v['glass'] or k in gseen: continue
			gshapes += 1
			todo = [k]
			gseen.add(k)
			while todo:
				x, z = todo.pop()
				for dx in (-1, 0, 1):
					for dz in (-1, 0, 1):
						n = (x + dx, z + dz)
						if n in drift and n not in gseen:
							gseen.add(n)
							todo.append(n)
	low_shapes = sum(1 for _, pk in shapes if pk < 8)
	deep_shapes = sum(1 for _, pk in shapes if pk >= 32)
	field_shapes = len(shapes) - deep_shapes
	big = sum(1 for sz, _ in shapes if sz >= 100)

	share = len(chunks_drift) / chunks_read if chunks_read else 0.0
	print('drift_judge %s box %s glass=%s: %d columns in %d chunks' % (os.path.basename(level.rstrip('/')), box, glass, len(cols), chunks_read))
	print('drift columns %d, chunks with a drift %d (share %.3f, 1 in %.1f)' % (len(drift), len(chunks_drift), share,
		  (1 / share) if share else 0.0))
	print('shapes %d (1 per %.1f chunks; peak pile under 32 layers: %d, 32 or more: %d; %d of 100+ columns)' % (
		len(shapes), (chunks_read / len(shapes)) if shapes else 0.0, field_shapes, deep_shapes, big))
	if glass:
		print('shapes with a peak pile under 8 layers (no full cell, no glass): %d of %d' % (low_shapes, len(shapes)))
		gc = [v for v in drift.values() if v['glass']]
		print('glass: %d columns hold a glass cell, %d shapes hold glass (1 per %.1f chunks)' % (len(gc), gshapes, (chunks_read / gshapes) if gshapes else 0.0))
	print('pile layers: %s; max %d' % (dict(sorted(hist.items())), max([c['pile'] for c in drift.values()] or [0])))
	print('support <=16 layers: %s' % dict(sup_shallow.most_common(8)))
	print('support >16 layers: %s' % dict(sup_deep.most_common(8)))
	print('walls %d %s' % (len(walls), walls[:10]))
	# the same reads for shapes that reach 8 layers or more (3 to 7 layer piles are mostly natural snow, r1206cs5)
	big_sh = {k for k, v in drift.items() if v['peak'] >= 8}
	bs, bd = collections.Counter(), collections.Counter()
	for k in big_sh: (bs if drift[k]['pile'] <= 16 else bd)[drift[k]['support']] += 1
	bw = [w for w in walls if (w[0], w[1]) in big_sh]
	print('shapes of 8+ layers: %d columns; support <=16 layers: %s; support >16 layers: %s; walls %d' % (
		len(big_sh), dict(bs.most_common(6)), dict(bd.most_common(6)), len(bw)))
	print('wet %d %s' % (len(wet), wet[:10]))
	res = {'columns': len(cols), 'chunks': chunks_read, 'drift_columns': len(drift), 'drift_chunks': len(chunks_drift),
		   'share': share, 'shapes': len(shapes), 'glass_shapes': gshapes, 'shapes_deep': deep_shapes, 'shapes_field': field_shapes, 'hist': hist, 'support_shallow': sup_shallow, 'support_deep': sup_deep, 'walls': walls, 'wet': wet, 'big_support_shallow': bs, 'big_support_deep': bd, 'big_walls': bw}
	out = opt('--json')
	if out:
		json.dump(res, open(out, 'w'), indent=1)
	bad = []
	if len(drift) < (min_drift if min_drift is not None else 1): bad.append('drift columns %d < %s' % (len(drift), min_drift or 1))
	if max_walls is not None and len(walls) > max_walls: bad.append('walls %d > %d' % (len(walls), max_walls))
	if max_wet is not None and len(wet) > max_wet: bad.append('wet %d > %d' % (len(wet), max_wet))
	print('RESULT %s' % ('; '.join(bad) if bad else 'ok'))
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main()
