#!/usr/bin/env python3
"""Judges earth fill on the placed blocks (scratch queue SQ-EFB, SQ-WGE-03b; run r1102b). Pure reader.

    efb_judge.py under LOG [--box X0 Z0 X1 Z1] [--id REGEX] [--except REGEX] [--fail CHECK]... [--need CHECK] [--level LEVEL]
                       [--biome REGEX] [--keep-earth REGEX] [--grass-dirt]
    efb_judge.py log LOG [--box X0 Z0 X1 Z1] [--id REGEX]
    efb_judge.py vslog LOG [--box X0 Z0 X1 Z1] [--id REGEX] [--except REGEX] [--level LEVEL]
    efb_judge.py gone LEVEL LOG [--box X0 Z0 X1 Z1] [--id REGEX]
    efb_judge.py starts LEVEL [--box X0 Z0 X1 Z1] [--id REGEX]
    efb_judge.py layouts LEVEL_A LEVEL_B [--box X0 Z0 X1 Z1] [--id REGEX]
    efb_judge.py stilts LEVEL --id REGEX [--except REGEX] [--box X0 Z0 X1 Z1]

LOG is a server log (logs/latest.log); LEVEL the world folder. --box is in block coordinates and filters on the start
chunk. --id filters structure ids (Python regex, searched).
under:  every "[cdevtest] verb=under id=..." line of /cdevtest under (Creative Devtools, since 2026-11-16) and every
        "[zq] under ..." line of the retired /zq under (zq_probe.js, older logs), deduplicated by structure and start
        chunk; a summary
        per structure id and the offenders of each CHECK:
          over6      a column hangs more than 6 over air (beardReach)
          deepwater  water-below max over 2 (waterReach)
          basewater  water in the bottom 3 layers of the base
          foreign    base earth the native ring does not have
          waterbelow any column with water right under the built bottom (wanted for earth_fill/wet_ok stilts)
        --fail CHECK: exit 1 when a start (not matching --except) fails CHECK. --need CHECK: exit 1 when NO start (not
        matching --except) fails CHECK (SQ-EFB-16: with earth fill off the probe must find hard cases).
        --level LEVEL (under, vslog; `save-all flush` first): starts with over6, water-below or base water are counted again on the
        saved blocks, in the base only. The live verb takes the lowest solid block anywhere in a column of the piece
        boxes, so house eaves, tree leaves and natural overhangs inside a box read as a floor over air (r1203a SQ-EFB-02,
        -04: all 8 + 2 + 1 columns). Earth fill judges the bottom 3 template layers (baseLayers, structure_tuning.md
        3.13), so a column counts only when its lowest solid block is in the bottom 3 layers of the lowest piece there.
        Base water counts at sea level and below only (a farm's or a well's own water inland is the template's).
        Terrain-matching pieces (village streets, field_stone_ruins_rocks) are left out, as earth fill skips them.
        --keep-earth REGEX (under): base earth ids that are no finding in any start (ground matching leaves them alone)
        --grass-dirt (under): dirt is no finding where the ring shows grass, podzol or coarse dirt (dirt lies under them)
        --biome REGEX (under, needs --level): only starts in a matching surface biome, by the saved world: the start chunk
        or the middle of any piece (a village reaching into the biome counts). A start the world does not hold stays in.
        Exit 1 when no start is left: a square without a sample proves nothing (SQ-EFB-09).
log:    the [earth-fill] lines (generation only: "(predicted)" lines skipped), deduplicated: kept / CANCELLED by the
        first limit crossed (water, air, mound, too wet) / pruned, per structure id and in total.
vslog:  each probed start paired with its [earth-fill] line (SQ-EFB-11); flags a start the probe finds worse than its
        line (more columns over 6 air than the line's air limit allows, so the start should have been canceled; logged 0
        over water but water-below max > 2). Fewer over6 columns than the limit are a note. --except leaves out ids
        earth fill never judges. Exit 1 on a flag.
gone:   CANCELLED starts must be absent from the region files and pruned starts must hold N - K pieces (SQ-EFB-12,
        -13). A pruned start that became the anchor or a part of a meta structure is saved under the meta's id: its piece
        count then comes from the meta's index piece, whatever --id says. Only chunks the region files hold count; exit 1 on a contradiction.
starts: the structure starts saved in the region files: id, start chunk, piece count, surface biome of the start chunk.
layouts: starts saved in both worlds (same seed) compared piece by piece (template, x, z, rotation): identical, a subset
        (earth fill pruned pieces in one world) or different (SQ-WGE-06d, canonical pool order). Exit 1 on a difference
        or when no start is in both.
stilts: pieces that stand in water on purpose (earth_fill/wet_ok), on the saved blocks (`save-all flush` first). --id and
        --except match the piece's template, else the structure id, so a witch hut inside a meta coven counts. Per piece:
        the floor columns (lowest solid block in the bottom 3 layers) with water anywhere under them (`under` counts only
        water touching the floor; a swamp hut's floor hangs one block above it), and how much of the ring 3 out stands in
        water. FILLED = ring at least half water, under half of the floor columns over water. Exit 1 on FILLED or when no
        piece stands over water.
"""
import collections
import glob
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import region_blocks as rb  # noqa: E402  (pure reader helpers: nbt, chunks, biome_at)

UNDER = re.compile(r'\[zq\] under (\S+) chunk (-?\d+) (-?\d+) box (-?\d+) (-?\d+) (-?\d+) to (-?\d+) (-?\d+) (-?\d+) \| pieces (\d+) cols (\d+)'
				   r'.*?\| air-below (\d+) max (\d+) over6 (\d+) \| water-below (\d+) max (\d+) \| base water (\d+) \| base earth: (.*?) \| ring: (.*?) \| foreign: (.*)$')
CDT_UNDER = re.compile(r'\[cdevtest\] verb=under id=')
CDT_KV = re.compile(r'(\w+)=("(?:[^"\\]|\\.)*"|\S*)')
EF = re.compile(r'\[earth-fill\] (\S+) at chunk \[(-?\d+), (-?\d+)\](?P<pred> \(predicted\))?(?P<rest>.*)$')
NUM = r'(\d+)(\+?)'
EF_VALUES = re.compile(r': ' + NUM + r' earth, ' + NUM + r' over water \(limit (\d+)\), ' + NUM + r' over air after beard \(limit (\d+)\), '
					   + NUM + r' mound columns.*?\(limit (\d+)\)(.*) -> (CANCELLED|kept)')
EF_PRUNE = re.compile(r': pruned (\d+) of (\d+) pieces')


def opts(a):
	o = {'box': None, 'id': None, 'except': None, 'fail': [], 'need': None, 'level': None, 'biome': None, 'keep-earth': None, 'grass-dirt': False}
	pos, i = [], 0
	while i < len(a):
		k = a[i]
		if k == '--box':
			o['box'] = [int(v) for v in a[i + 1:i + 5]]; i += 5
		elif k in ('--id', '--except', '--need', '--level', '--biome', '--keep-earth'):
			o[k[2:]] = a[i + 1]; i += 2
		elif k == '--grass-dirt':
			o['grass-dirt'] = True; i += 1
		elif k == '--fail':
			o['fail'].append(a[i + 1]); i += 2
		else:
			pos.append(k); i += 1
	return pos, o


def in_box(cx, cz, box):
	return rb.in_box(cx, cz, box) if box else True


def keep_id(sid, o):
	return not o['id'] or re.search(o['id'], sid)


def read_under(log, o):
	seen = {}
	for line in open(log, errors='replace'):
		s = cdevtest_under(line.rstrip('\n'))
		if s:
			if keep_id(s['id'], o) and in_box(s['cx'], s['cz'], o['box']):
				seen[(s['id'], s['cx'], s['cz'])] = s
			continue
		m = UNDER.search(line.rstrip('\n'))
		if not m: continue
		sid, cx, cz = m.group(1), int(m.group(2)), int(m.group(3))
		if not keep_id(sid, o) or not in_box(cx, cz, o['box']): continue
		g = m.groups()
		seen[(sid, cx, cz)] = {
			'id': sid, 'cx': cx, 'cz': cz, 'minY': int(g[4]), 'pieces': int(g[9]), 'cols': int(g[10]),
			'air': int(g[11]), 'gap': int(g[12]), 'over6': int(g[13]), 'wat': int(g[14]), 'watmax': int(g[15]),
			'basewater': int(g[16]), 'earth': g[17], 'ring': g[18], 'foreign': g[19].strip()}
	return seen


def cdevtest_under(line):
	"""One /cdevtest under start line as read_under's dict (maps keep the line's id:n,id:n form), else None."""
	i = line.find('[cdevtest] verb=under id=')
	if i < 0: return None
	kv = {}
	for k, v in CDT_KV.findall(line[i + len('[cdevtest] '):]):
		if v.startswith('"'): v = re.sub(r'\\(.)', r'\1', v[1:-1])
		kv[k] = v
	try:
		cx, cz = (int(v) for v in kv['chunk'].split(','))
		box = [int(v) for v in kv['box'].split(',')]
		return {'id': kv['id'], 'cx': cx, 'cz': cz, 'minY': box[1], 'pieces': int(kv['pieces']), 'cols': int(kv['cols']),
				'air': int(kv['air_below']), 'gap': int(kv['air_max']), 'over6': int(kv['over6']),
				'wat': int(kv['water_below']), 'watmax': int(kv['water_max']), 'basewater': int(kv['base_water']),
				'earth': 'none' if kv['base_earth'] == '-' else kv['base_earth'], 'ring': kv['ring'],
				'foreign': 'none' if kv['foreign'] == '-' else kv['foreign']}
	except (KeyError, ValueError):
		return None


def checks(s):
	return {'over6': s['over6'] > 0, 'deepwater': s['watmax'] > 2, 'basewater': s['basewater'] > 0,
			'foreign': s['foreign'] != 'none', 'waterbelow': s['wat'] > 0}


def read_log(log, o):
	out = {}
	for line in open(log, errors='replace'):
		m = EF.search(line.rstrip('\n'))
		if not m or m.group('pred'): continue
		sid, cx, cz = m.group(1), int(m.group(2)), int(m.group(3))
		if not keep_id(sid, o) or not in_box(cx, cz, o['box']): continue
		rest = m.group('rest')
		e = out.setdefault((sid, cx, cz), {'id': sid, 'cx': cx, 'cz': cz})
		p = EF_PRUNE.search(rest)
		if p:
			e['pruned'] = (int(p.group(1)), int(p.group(2)))
			continue
		v = EF_VALUES.search(rest)
		if not v: continue
		g = v.groups()
		e['water'], e['water_lim'] = int(g[2]), int(g[4])
		e['air'], e['air_lim'] = int(g[5]), int(g[7])
		e['mound'], e['mound_lim'] = int(g[8]), int(g[10])
		e['outcome'] = g[12]
		why = []
		if 'too wet' in g[11]: why.append('too wet')
		if e['water'] > e['water_lim']: why.append('water')
		if e['air'] > e['air_lim']: why.append('air')
		if e['mound'] > e['mound_lim']: why.append('mound')
		e['why'] = why or ['?']
	return out


# ground that has dirt right under it; the ring lists surface blocks only
GRASSY = re.compile(r'minecraft:(grass_block|podzol|coarse_dirt|rooted_dirt|mycelium)\b')
BASE_LAYERS = 3
SEA = 62  # highest water layer at sea level 63
WATERY = re.compile(r'^(water|kelp|kelp_plant|seagrass|tall_seagrass|bubble_column)$')
# not solid for TestJudges.kind (no collision material); a plant missing here only adds a column, never hides one
SOFT = re.compile(r'(^|_)(air|grass|fern|vines?|lichen|torch|carpet|tulip|orchid|daisy|sapling|bush|poppy|dandelion|rail|button|'
				  r'lever|ladder|cobweb|sprouts?|wheat|petals|lavender|lilac|peony|roots|reeds|sugar_cane|lily_pad|fire|snow|flower|redstone_wire)$')


class World:
	"""Block ids and structure starts of a saved level, read chunk by chunk."""

	def __init__(self, level):
		self.level, self.chunks, self.secs = level, {}, {}

	def load(self, x0, z0, x1, z1):
		want = {(cx, cz) for cx in range(x0 >> 4, (x1 >> 4) + 1) for cz in range(z0 >> 4, (z1 >> 4) + 1)} - set(self.chunks)
		for rx, rz in sorted({(cx >> 5, cz >> 5) for cx, cz in want}):
			f = os.path.join(self.level, 'region', 'r.%d.%d.mca' % (rx, rz))
			if os.path.exists(f):
				for d in rb.chunks(f, [x0, z0, x1, z1]):
					self.chunks.setdefault((d.get('xPos'), d.get('zPos')), d)
		for k in want:
			self.chunks.setdefault(k, None)

	def kind(self, x, y, z):
		"""S solid, W water, A air; None when the chunk is not saved."""
		k = (x >> 4, y >> 4, z >> 4)
		if k not in self.secs:
			d = self.chunks.get((k[0], k[2]))
			sec = next((q for q in (d or {}).get('sections') or [] if q.get('Y') == k[1]), None)
			self.secs[k] = None if d is None else rb.section_blocks(sec) if sec else ([], None)
		v = self.secs[k]
		if v is None: return None
		if not v[0]: return 'A'
		n = v[0][v[1][((y & 15) * 16 + (z & 15)) * 16 + (x & 15)]].split(':')[-1]
		return 'W' if WATERY.search(n) else 'A' if SOFT.search(n) else 'S'


def recount(starts, level):
	"""--level: over6 / gap / water-below of the flagged starts, base layers only (docstring)."""
	if not glob.glob(os.path.join(level, 'region', '*.mca')):
		sys.exit('--level %s: no region files' % level)
	w = World(level)
	for st in starts.values():
		if not (st['over6'] or st['wat'] or st['basewater']): continue
		w.load(st['cx'] * 16, st['cz'] * 16, st['cx'] * 16 + 15, st['cz'] * 16 + 15)
		d = w.chunks.get((st['cx'], st['cz']))
		saved = (((d or {}).get('structures') or {}).get('starts') or {}).get(st['id']) or {}
		kids = [c for c in saved.get('Children') or [] if c.get('BB')]
		if not kids:
			print('recount: %s chunk %d %d not in the saved world, live values kept' % (st['id'], st['cx'], st['cz'])); continue
		boxes = [c['BB'] for c in kids if (c.get('pool_element') or {}).get('projection') != 'terrain_matching']
		if not boxes:
			print('recount: %s chunk %d %d: only terrain-matching pieces, not judged' % (st['id'], st['cx'], st['cz']))
			st.update(over6=0, gap=0, wat=0, watmax=0, basewater=0)
			continue
		w.load(min(b[0] for b in boxes), min(b[2] for b in boxes), max(b[3] for b in boxes), max(b[5] for b in boxes))
		low = {}
		for b in boxes:
			for x in range(b[0], b[3] + 1):
				for z in range(b[2], b[5] + 1):
					low[x, z] = min(b[1], low.get((x, z), b[1]))
		over = gap = wat = watmax = flood = missing = 0
		for (x, z), y0 in low.items():
			if w.kind(x, y0, z) is None:
				missing += 1; continue
			y = next((y for y in range(y0, y0 + BASE_LAYERS) if w.kind(x, y, z) == 'S'), None)
			if y is None: continue
			flood += sum(w.kind(x, yy, z) == 'W' for yy in range(y + 1, min(y + BASE_LAYERS, SEA + 1)))
			if w.kind(x, y - 1, z) == 'S': continue
			run = []
			while len(run) < 64 and w.kind(x, y - 1 - len(run), z) in ('A', 'W'):
				run.append(w.kind(x, y - 1 - len(run), z))
			if run and run[0] == 'A':
				gap = max(gap, len(run)); over += len(run) > 6
			elif run:
				wat += 1; watmax = max(watmax, run.count('W'))
		print('recount: %s chunk %d %d: over6 %d -> %d, water-below max %d -> %d, base water %d -> %d%s' % (
			st['id'], st['cx'], st['cz'], st['over6'], over, st['watmax'], watmax, st['basewater'], flood, ', %d columns not saved' % missing if missing else ''))
		st.update(over6=over, gap=gap, wat=wat, watmax=watmax, basewater=flood)


def biome_column(w, x, z):
	"""Surface biome at a block column of the saved world; None when its chunk is not saved in full."""
	w.load(x, z, x, z)
	d = w.chunks.get((x >> 4, z >> 4))
	hm = rb.surface(d) if d and rb.full(d) else None
	if not hm: return None
	return rb.biome_at({q.get('Y'): q for q in d.get('sections') or []}, x & 15, hm[(z & 15) * 16 + (x & 15)] + rb.MIN_Y - 1, z & 15)


def in_biome(starts, level, rx):
	"""--biome: the starts with the start chunk or a piece in a matching surface biome (docstring)."""
	if not glob.glob(os.path.join(level, 'region', '*.mca')):
		sys.exit('--level %s: no region files' % level)
	w, out, left = World(level), {}, collections.Counter()
	for k, st in starts.items():
		mid = (st['cx'] * 16 + 8, st['cz'] * 16 + 8)
		home = biome_column(w, *mid)
		saved = (((w.chunks.get((st['cx'], st['cz'])) or {}).get('structures') or {}).get('starts') or {}).get(st['id']) or {}
		boxes = [c['BB'] for c in saved.get('Children') or [] if c.get('BB')]
		seen = {home} | {biome_column(w, (b[0] + b[3]) // 2, (b[2] + b[5]) // 2) for b in boxes}
		if home is None or not boxes:
			print('biome: %s chunk %d %d not in the saved world, kept' % (st['id'], st['cx'], st['cz']))
			out[k] = st
		elif any(b and re.search(rx, b) for b in seen):
			out[k] = st
		else:
			left[home] += 1
	print('biome %s: %d of %d starts; left out: %s' % (rx, len(out), len(starts), ', '.join('%s %d' % kv for kv in left.most_common()) or 'none'))
	return out


def cmd_under(log, o):
	s = read_under(log, o)
	if o['keep-earth']:
		for st in s.values():
			st['foreign'] = ','.join(b for b in st['foreign'].split(',') if not re.fullmatch(o['keep-earth'], b)) or 'none'
	if o['grass-dirt']:
		for st in s.values():
			if GRASSY.search(st['ring']):
				st['foreign'] = ','.join(b for b in st['foreign'].split(',') if b != 'minecraft:dirt') or 'none'
	if o['biome']:
		if not o['level']: sys.exit('--biome needs --level')
		s = in_biome(s, o['level'], o['biome'])
	if o['level']: recount(s, o['level'])
	by = collections.defaultdict(lambda: collections.Counter())
	bad = collections.defaultdict(list)
	for st in s.values():
		c = by[st['id']]; c['starts'] += 1
		for k, v in checks(st).items():
			if v:
				c[k] += 1
				bad[k].append(st)
	print('under: %d starts, %d structures' % (len(s), len(by)))
	for sid in sorted(by):
		c = by[sid]
		print('  %-60s starts %3d  over6 %3d  deepwater %3d  basewater %3d  foreign %3d  waterbelow %3d'
			  % (sid, c['starts'], c['over6'], c['deepwater'], c['basewater'], c['foreign'], c['waterbelow']))
	rc = 0
	for k in ('over6', 'deepwater', 'basewater', 'foreign', 'waterbelow'):
		lst = bad.get(k, [])
		exc = [b for b in lst if o['except'] and re.search(o['except'], b['id'])]
		hard = [b for b in lst if b not in exc]
		print('%s: %d start(s)%s' % (k, len(hard), (' (+%d excepted)' % len(exc)) if exc else ''))
		for b in hard[:25]:
			print('    %s chunk %d %d: over6 %d gap %d, water-below max %d, base water %d, foreign %s, pieces %d'
				  % (b['id'], b['cx'], b['cz'], b['over6'], b['gap'], b['watmax'], b['basewater'], b['foreign'], b['pieces']))
		if k in o['fail'] and hard:
			rc = 1
	if o['need']:
		n = sum(1 for b in bad.get(o['need'], []) if not (o['except'] and re.search(o['except'], b['id'])))
		print('need %s: %s' % (o['need'], '%d start(s) show it' % n if n else 'no start shows it'))
		if not n: rc = 1
	if o['biome'] and not any(not (o['except'] and re.search(o['except'], st['id'])) for st in s.values()):
		print('biome %s: no start to judge' % o['biome'])
		rc = 1
	return rc


def cmd_log(log, o):
	e = read_log(log, o)
	by = collections.defaultdict(collections.Counter)
	tot = collections.Counter()
	for v in e.values():
		c = by[v['id']]
		if 'pruned' in v:
			c['pruned'] += 1; tot['pruned'] += 1
		if 'outcome' in v:
			c[v['outcome']] += 1; tot[v['outcome']] += 1
			if v['outcome'] == 'CANCELLED':
				for w in v['why']:
					c['cancel ' + w] += 1; tot['cancel ' + w] += 1
	print('earth-fill lines (generation): %d starts; %s' % (len(e), ', '.join('%s %d' % kv for kv in sorted(tot.items()))))
	for sid in sorted(by):
		print('  %-60s %s' % (sid, ', '.join('%s %d' % kv for kv in sorted(by[sid].items()))))
	return 0


def cmd_vslog(log, o):
	s = read_under(log, o)
	if o['level']: recount(s, o['level'])
	e = read_log(log, o)
	rows, flagged = 0, 0
	print('| structure | chunk | logged water / air | probe water-below max / over6 | flag |')
	print('|---|---|---|---|---|')
	for k, st in sorted(s.items()):
		ln = e.get(k)
		if not ln or 'outcome' not in ln: continue
		if o['except'] and re.search(o['except'], st['id']): continue
		rows += 1
		flag = []
		if ln['air'] == 0 and st['over6'] > ln['air_lim'] >= 0: flag.append('air worse')
		if ln['water'] == 0 and st['watmax'] > 2: flag.append('water worse')
		note = 'air within limit %d' % ln['air_lim'] if not flag and st['over6'] > ln['air'] else '-'
		flagged += 1 if flag else 0
		print('| %s | %d %d | %d / %d | %d / %d | %s |' % (st['id'], st['cx'], st['cz'], ln['water'], ln['air'], st['watmax'],
														 st['over6'], ', '.join(flag) or note))
	print('pairs: %d, flagged %d' % (rows, flagged))
	return 1 if flagged or rows == 0 else 0


def region_starts(level, o):
	out = {}
	for f in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in rb.chunks(f, o['box']):
			cx, cz = d.get('xPos', 0), d.get('zPos', 0)
			if not in_box(cx, cz, o['box']): continue
			st = ((d.get('structures') or {}).get('starts')) or {}
			secs = {s.get('Y'): s for s in d.get('sections') or []}
			parts = []  # (structure, meta id, pieces) of every meta structure's index piece; --id does not filter them
			hm = rb.surface(d) if rb.full(d) else None
			top = (hm[8 * 16 + 8] + rb.MIN_Y - 1) if hm else None
			for sid, v in st.items():
				if not isinstance(v, dict) or v.get('id') == 'INVALID': continue
				kids = v.get('Children') or []
				parts += [(p.get('structure'), sid, p.get('to', 0) - p.get('from', 0))
						  for c in kids if c.get('id') == 'creativeworldgen:meta_index' for p in c.get('parts') or []]
				if not keep_id(sid, o): continue
				sig = [((c.get('pool_element') or {}).get('location') if isinstance(c.get('pool_element'), dict) else c.get('id'),
						c.get('PosX'), c.get('PosZ'), c.get('rotation')) for c in kids]
				out[(sid, cx, cz)] = {'pieces': len(kids), 'sig': sig,
									  'biome': rb.biome_at(secs, 8, top, 8) if top is not None else '(not full)',
									  'status': str(d.get('Status', '')).replace('minecraft:', '')}
			out[('__chunk__', cx, cz)] = {'status': str(d.get('Status', '')).replace('minecraft:', ''), 'parts': parts}
	return out


def cmd_gone(level, log, o):
	rs = region_starts(level, o)
	e = read_log(log, o)
	bad, notes, checked_c, checked_p = [], [], 0, 0
	for k, v in e.items():
		ch = rs.get(('__chunk__', k[1], k[2]))
		if not ch or ch['status'] in ('', 'empty'): continue
		if v.get('outcome') == 'CANCELLED':
			checked_c += 1
			if k in rs: bad.append('CANCELLED but in the world: %s chunk %d %d (%d pieces)' % (k[0], k[1], k[2], rs[k]['pieces']))
		if 'pruned' in v and v.get('outcome') != 'CANCELLED':
			checked_p += 1
			kk, n = v['pruned']
			inmeta = [(m, c) for p, m, c in ch['parts'] if p == k[0]]
			if k not in rs and inmeta:
				if any(c == n - kk for m, c in inmeta):
					notes.append('pruned %d of %d, saved as a part of %s with %d pieces: %s chunk %d %d' % ((kk, n, inmeta[0][0], n - kk) + k))
				else:
					bad.append('pruned %d of %d but %s saved it with %s pieces: %s chunk %d %d' % (
						(kk, n, inmeta[0][0], ', '.join(str(c) for m, c in inmeta)) + k))
			elif k not in rs:
				others = [o2[0] for o2 in rs if o2[0] != '__chunk__' and o2[1:] == k[1:]]
				if others:
					notes.append('pruned start %s chunk %d %d not saved under its id; the chunk holds %s' % (k + (', '.join(others),)))
				else:
					bad.append('pruned start missing: %s chunk %d %d' % k)
			elif rs[k]['pieces'] != n - kk:
				bad.append('pruned %d of %d but %d pieces saved: %s chunk %d %d' % (kk, n, rs[k]['pieces'], k[0], k[1], k[2]))
	print('gone: %d CANCELLED and %d pruned lines in saved chunks checked' % (checked_c, checked_p))
	for b in bad[:40]:
		print('  ' + b)
	for b in notes[:20]:
		print('  note: ' + b)
	print('contradictions: %d' % len(bad))
	return 1 if bad or checked_c + checked_p == 0 else 0


def cmd_starts(level, o):
	rs = region_starts(level, o)
	n = 0
	for k, v in sorted(rs.items()):
		if k[0] == '__chunk__': continue
		n += 1
		print('start %s chunk %d %d (block %d %d): %d pieces, biome %s, status %s' % (k[0], k[1], k[2], k[1] * 16, k[2] * 16,
																					v['pieces'], v['biome'], v['status']))
	print('starts: %d' % n)
	return 0


def cmd_layouts(la, lb, o):
	ra, rb_ = region_starts(la, o), region_starts(lb, o)
	same = sub = diff = 0
	for k, v in sorted(ra.items()):
		if k[0] == '__chunk__' or k not in rb_: continue
		a, b = v['sig'], rb_[k]['sig']
		if a == b:
			same += 1
		elif set(a) <= set(b) or set(b) <= set(a):
			sub += 1
			print('  subset (pruned in one world): %s chunk %d %d: %d vs %d pieces' % (k[0], k[1], k[2], len(a), len(b)))
		else:
			diff += 1
			print('  DIFFERENT: %s chunk %d %d: %d vs %d pieces, first difference at piece %d'
				  % (k[0], k[1], k[2], len(a), len(b), next((i for i, (x, y) in enumerate(zip(a, b)) if x != y), min(len(a), len(b)))))
	print('layouts in both worlds: %d identical, %d pruned subsets, %d different' % (same, sub, diff))
	return 1 if diff or same == 0 else 0


def cmd_stilts(level, o):
	if not glob.glob(os.path.join(level, 'region', '*.mca')):
		sys.exit('%s: no region files' % level)
	w, pieces = World(level), []
	for f in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in rb.chunks(f, o['box']):
			for sid, v in (((d.get('structures') or {}).get('starts')) or {}).items():
				if not isinstance(v, dict) or not rb.full(d): continue
				for c in v.get('Children') or []:
					pe = c.get('pool_element')
					name = (pe.get('location') if isinstance(pe, dict) else None) or sid
					if c.get('BB') and keep_id(name, o) and not (o['except'] and re.search(o['except'], name)):
						pieces.append((name, sid, c['BB']))
	wet = filled = 0
	for name, sid, b in pieces:
		w.load(b[0] - 3, b[2] - 3, b[3] + 3, b[5] + 3)
		floor = over = depth = ring = ringwet = 0
		for x in range(b[0] - 3, b[3] + 4):
			for z in range(b[2] - 3, b[5] + 4):
				if x < b[0] or x > b[3] or z < b[2] or z > b[5]:
					if x in (b[0] - 3, b[3] + 3) or z in (b[2] - 3, b[5] + 3):
						ring += 1
						ringwet += w.kind(x, SEA, z) == 'W' and w.kind(x, SEA + 1, z) != 'S'
					continue
				y = next((y for y in range(b[1], b[1] + BASE_LAYERS) if w.kind(x, y, z) == 'S'), None)
				if y is None: continue
				floor += 1
				run = 0
				for yy in range(y - 1, y - 65, -1):
					k = w.kind(x, yy, z)
					if k not in ('A', 'W'): break
					run += k == 'W'
				over += run > 0
				depth = max(depth, run)
		bad = floor > 0 and ringwet * 2 >= ring and over * 2 < floor
		wet += over > 0 and not bad
		filled += bad
		print('stilts %s (%s) box %s: floor %d, over water %d (max %d deep), ring in water %d of %d%s' % (
			name, sid, ' '.join(map(str, b)), floor, over, depth, ringwet, ring, ' FILLED' if bad else ''))
	print('stilts: %d pieces, %d over water, %d filled' % (len(pieces), wet, filled))
	return 1 if filled or not wet else 0


def main():
	a = sys.argv[1:]
	if len(a) < 2:
		sys.exit(__doc__)
	pos, o = opts(a[1:])
	cmd = a[0]
	if cmd == 'under': rc = cmd_under(pos[0], o)
	elif cmd == 'log': rc = cmd_log(pos[0], o)
	elif cmd == 'vslog': rc = cmd_vslog(pos[0], o)
	elif cmd == 'gone': rc = cmd_gone(pos[0], pos[1], o)
	elif cmd == 'starts': rc = cmd_starts(pos[0], o)
	elif cmd == 'layouts': rc = cmd_layouts(pos[0], pos[1], o)
	elif cmd == 'stilts': rc = cmd_stilts(pos[0], o)
	else: sys.exit(__doc__)
	sys.exit(rc)


if __name__ == '__main__':
	main()
