#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Review grids of the stone building blocks of all mods with the most overlap (block dedup,
plan_block_dedup.md): one sheet per material, ordered by shape so look-alikes sit together, each block with its display
name and id. Renders only compose the jars' own art.

    python3 tools/render_stone_grid.py      # writes feature_writeup/renders/block_cut/stone/*.png and stone/blocks.csv
"""
import csv, json, os, re, sys
from multiprocessing import Pool
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import structure_render as S  # noqa: E402
import render_block_review as B  # noqa: E402

OUT = B.OUT / 'stone'
# a block belongs to the first material its id matches
MATERIALS = {'calcite': 'calcite', 'dripstone': 'dripstone', 'tuff': r'(?<!s)tuff', 'end_stone': r'end_?stone', 'deepslate': 'deepslate',
	'andesite': 'andesite', 'diorite': 'diorite', 'granite': 'granite', 'blackstone': 'blackstone', 'basalt': 'basalt',
	'soul_sandstone': r'soul_?sandstone', 'red_sandstone': r'red_?sandstone', 'sandstone': 'sandstone',
	'cobblestone': r'cobble(?:d_)?stone|cobble(?![a-z])', 'limestone': 'limestone', 'scoria': r'scoria|scorchia', 'prismarine': 'prismarine',
	'quartz': 'quartz', 'purpur': 'purpur', 'nether_brick': r'nether_?brick', 'mud_brick': r'mud_?brick', 'obsidian': 'obsidian',
	'shale': 'shale', 'jasper': 'jasper', 'marble': 'marble', 'slate': r'(?<![a-z])slate', 'stone': r'(?<![a-z])stone(?![a-z])'}
# not building blocks: ores, plants, machines, furniture and natural growths
SKIP = re.compile(r'chest|_tank|headstone|chimney|_button|pressure_plate|cabinet|_ore$|_ore_|pointed|spike|stalac|geyser|crop|sapling|drill|cluster|_bud|ender(?!stone)|_rock$|pile|layer|infested'
	r'|createdeco:(?:locked_)?andesite_|create:andesite_(?:door|bars)|silverfish|grindstone|stonecutter|furnace|cauldron|_mine$|_table|chair|bench|sofa|_lamp_post|redstone|glowstone|lodestone')
SMALL = 4  # a material with fewer sets than this goes on the shared sheet of small ones
# not a duplicate of anything by its nature: machines, furniture pieces, SecurityCraft's reinforced copies, one block per flower
APART = re.compile(r'^botania:|millstone|crushing_wheel|_pilot$|stepping_stones|_trim$|^securitycraft:|copycat|framed_|oneway|compressed|_nub$|sturdy|^floralench:')
# a block without a set stays when its shape words say it can double another, or another mod has one of the same name
DOUBLES = re.compile(r'pillar|column|chiseled|cracked|brick|tile|polished|cut_|mossy|smooth|heavy|sandy|snowy|_bond|_pane|_bars')
SHAPES = ('Block', 'Slab', 'Stairs', 'Wall / pane / bars', 'Vertical slab')
KINDS = ('Natural', 'Polished', 'Cut', 'Bricks', 'Tiles', 'Smooth')


def split(i):
	"""(family, column): quark:calcite_bricks_slab -> (quark:calcite_brick, 1)."""
	ns, n = i.split(':')
	col = 0
	for c, suffix in ((4, '_vertical_slab'), (1, '_slab'), (2, '_stairs'), (3, '_wall'), (3, '_pane'), (3, '_bars')):
		if n.endswith(suffix):
			n, col = n[:-len(suffix)], c
			break
	if col == 0:
		n = re.sub(r'_block$', '', n)  # quartz_block sits with quartz_slab and quartz_stairs
	n = re.sub(r'(brick|tile)s$', r'\1', n)
	return ns + ':' + n, col


def kind(family):
	n = family.split(':')[1]
	return 4 if 'tile' in n else 3 if 'brick' in n else 1 if 'polished' in n else 2 if n.startswith('cut') else 5 if 'smooth' in n else 0


PX, TEXT, WIDE = 64, 17, 10  # half a block's width in the picture, caption size, columns in a band
TYPES = ('chiseled', 'cracked', 'pillar', 'column', 'tile', 'brick', 'polished', 'smooth', 'lamp')
# the end stone sets the owner chose (2027-01-02); they are the columns at the top of the end stone sheet. A
# (shape, full block) pair is a block that does not exist yet, drawn as the vanilla brick shape with that block's texture
IW, AP, SMOOTH = 'immersive_weathering:cracked_end_stone_brick', 'architects_palette:', 'geode:smooth_end_stone'
DONORS = ('', 'minecraft:end_stone_brick_slab', 'minecraft:end_stone_brick_stairs', 'minecraft:end_stone_brick_wall',
	'quark:end_stone_brick_vertical_slab')


def planned(full, shapes=(1, 2, 3, 4)):
	return tuple((k, full) for k in shapes)


END_SET = (('Natural', ('minecraft:end_stone', *planned('minecraft:end_stone'))),
	('Bricks', ('minecraft:end_stone_bricks', *DONORS[1:])),
	('Cracked', (IW + 's', IW + '_slab', IW + '_stairs', IW + '_wall', IW + '_vertical_slab')),
	*((name, (AP + i + '_end_stone_bricks', *planned(AP + i + '_end_stone_bricks')))
		for name, i in (('Choral', 'choral'), ('Heavy', 'heavy'), ('Heavy cracked', 'heavy_cracked'))),
	('Smooth', (SMOOTH, SMOOTH + '_slab', SMOOTH + '_stairs', SMOOTH + '_wall', *planned(SMOOTH, (4,)))))


def chosen(mat, families):
	"""The sets chosen so far (owner, 2027-01-02) for a stone Create cuts: natural, vanilla polished, Create's cut (to be
	called Smooth), small bricks, and for andesite Quark's polished andesite bricks (to be called Andesite Bricks): [(column, family)]."""
	out = []
	for stone in (mat, 'scorchia') if mat == 'scoria' else (mat,):
		if 'create:cut_' + stone not in families:
			continue
		natural = next((f for f in (f'minecraft:{stone}', f'create:{stone}') if f in families), None)
		for name, fam in (('Natural', natural), ('Polished', 'minecraft:polished_' + stone), ('Smooth', 'create:cut_' + stone),
				('Bricks', 'quark:andesite_brick' if stone == 'andesite' else ''),
				('Small bricks', f'create:small_{stone}_brick')):
			if fam in families:
				out.append((name if stone == mat else f'{stone.title()} {name.lower()}', fam))
	return out


class Reskin(S.Look):
	"""Draws a block with every face in one texture."""

	def __init__(self, texture):
		super().__init__(PX, 'plains', 0)
		self.texture = texture

	def quads(self, st):
		return [(q[0], self.texture, *q[2:]) for q in super().quads(st)]


# planned walls that use the outlined-post templates (tools/gen_outlined_wall_models.py): full block -> template suffix
OUTLINED = {'minecraft:polished_andesite': '', 'architects_palette:heavy_end_stone_bricks': '_dark',
	'architects_palette:heavy_cracked_end_stone_bricks': '_dark'}


class Outlined(S.Look):
	"""Draws a wall state with an outlined-post template in one texture."""

	def __init__(self, texture, suffix):
		super().__init__(PX, 'plains', 0)
		self.texture, self.suffix = texture, suffix

	def quads(self, st):
		props, out = dict(st[1]), []
		# in the 2 by 2 run the lower blocks' arms are tall (a wall above), the upper ones' low
		foot = 'bottom' if 'tall' in props.values() else 'top'
		parts = [(f'post_{foot}', 0)] + [('side_tall' if props[d] == 'tall' else 'side', y)
			for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) if props.get(d) in ('low', 'tall')]
		for part, y in parts:
			_, els, _, _, _ = S.R.load_model(f'creativecommon:block/template_outlined_wall{self.suffix}_{part}')
			for e in els:
				out += self.element(e, {'wall': self.texture}, 0, y)
		return out


def wrap(text, font, width):
	"""Lines no wider than width, broken at spaces, after ':' and after '_'."""
	lines, cur = [], ''
	for part in re.findall(r'[^ :_]+[ :_]?', text):
		if cur and font.getlength((cur + part).rstrip()) > width:
			lines.append(cur.rstrip())
			cur = ''
		cur += part
	return lines + [cur.rstrip()]


def sheet(bands, title, out, source=None):
	"""bands: [(heading, [row names], [(column name, {row: (picture, name, id)})])], one shape to a row and one source
	set to a column; a band wider than WIDE columns goes on below itself."""
	f, b, g = S.font(TEXT), S.font(22), S.font(30)
	cells = [c for _, _, cols in bands for _, got in cols for c in got.values()]
	cw, lh, lw = max(max(c[0].width for c in cells) + 12, 176), TEXT + 4, 150
	text = lambda c: [(t, (20, 20, 20)) for t in wrap(c[1], f, cw - 8)] + [(t, (95, 95, 95)) for t in wrap(c[2], f, cw - 8)]
	blocks = []  # (heading or None, row names, columns, picture height per row, text height per row)
	for heading, names, cols in bands:
		for n in range(0, len(cols), WIDE):
			part = cols[n:n + WIDE]
			used = [r for r in range(len(names)) if any(r in got for _, got in part)]
			ph = {r: max(got[r][0].height for _, got in part if r in got) for r in used}
			th = {r: max(len(text(got[r])) for _, got in part if r in got) * lh for r in used}
			blocks.append((heading if n == 0 else None, names, part, ph, th))
	ncol = max(len(p) for _, _, p, _, _ in blocks)
	top = max(60, source.height + 16) if source else 60
	height = top + sum((44 if h else 0) + 40 + sum(ph[r] + th[r] + 22 for r in ph) for h, _, _, ph, th in blocks)
	im = S.Image.new('RGB', (max(lw + cw * ncol, int(g.getlength(title)) + 40), height), S.BACK)
	d = S.ImageDraw.Draw(im)
	if source:  # the natural block the sheet's sets are made of
		im.paste(source, (12, 8), source)
	d.text((source.width + 28, top // 2 - 18) if source else (16, 12), title, fill=(20, 20, 20), font=g)
	y = top
	for heading, names, part, ph, th in blocks:
		if heading:
			d.rectangle([0, y, im.width, y + 38], fill=(214, 218, 224))
			d.text((16, y + 7), heading, fill=(20, 20, 20), font=b)
			y += 44
		for k, (name, _) in enumerate(part):
			for n, t in enumerate(wrap(name, f, cw - 8)[:2]):
				d.text((lw + k * cw + (cw - f.getlength(t)) / 2, y + n * lh), t, fill=(30, 70, 130), font=f)
		y += 40
		for r in ph:
			d.line([(0, y), (im.width, y)], fill=(205, 208, 212))
			for n, t in enumerate(wrap(names[r], f, lw - 20)):
				d.text((12, y + ph[r] // 2 + n * lh), t, fill=(20, 20, 20), font=f)
			for k, (_, got) in enumerate(part):
				if r not in got:
					continue
				c, x = got[r], lw + k * cw
				im.paste(c[0], (x + (cw - c[0].width) // 2, y + 6 + ph[r] - c[0].height), c[0])
				for n, (t, col) in enumerate(text(c)):
					d.text((x + (cw - f.getlength(t)) / 2, y + ph[r] + 10 + n * lh), t, fill=col, font=f)
			y += ph[r] + th[r] + 22
	out.parent.mkdir(parents=True, exist_ok=True)
	im.save(out, optimize=True)
	print(f'{out.relative_to(S.R.ROOT)} {im.width}x{im.height} ({len(cells)} blocks)', flush=True)


def lone_band(heading, lone):
	"""Blocks without a set: one type of block to a row, one mod to a column."""
	kinds = lambda i: next((w for w in TYPES if w in i.split(':')[1]), 'other')
	mods = sorted({c[2].split(':')[0] for c in lone}, key=lambda m: (m != 'minecraft', m))
	grid = {}
	for c in sorted(lone, key=lambda c: c[2]):
		grid.setdefault((kinds(c[2]), c[2].split(':')[0]), []).append(c)
	names, cols = [], [(m, {}) for m in mods]
	for t in (*TYPES, 'other'):
		deep = max((len(grid.get((t, m), ())) for m in mods), default=0)
		for n in range(deep):
			for k, m in enumerate(mods):
				if n < len(grid.get((t, m), ())):
					cols[k][1][len(names)] = grid[t, m][n]
			names.append(t.capitalize() if n == 0 else '')
	return heading, names, cols


def material(item):
	"""One material: draws its sheet, or for a small one returns its bands for the shared sheet. In its own process."""
	mat, got = item
	look = S.Look(PX, 'plains', 0)

	def cell(b):
		i = b['id']
		return (picture(i, look), new_name(b), i)

	def new_name(b):
		if b['id'].startswith('quark:andesite_bricks'):
			return b['name'].replace('Polished Andesite', 'Andesite')
		return smooth(b['name']) if b['id'].startswith('create:cut_') else b['name']

	def smooth(name):
		return re.sub(r'^Cut (?!.*Bricks?\b)', 'Smooth ', name)

	def picture(i, view):
		if i.endswith(B.JOINED):
			return B.patch(B.wall(i), view)
		return S.draw({(0, 0, 0): B.state(i)}, view)

	def new(shape, full):
		texture = look.quads(B.state(full))[0][1]
		skin = Outlined(texture, OUTLINED[full]) if shape == 3 and full in OUTLINED else Reskin(texture)
		name = f'{smooth(by[full]["name"]).removesuffix("s")} {SHAPES[shape].split(" /")[0].title()}'
		return picture(DONORS[shape], skin), name, 'new, not built yet'

	names = {}
	for b in got:
		names.setdefault(b['id'].split(':')[1], set()).add(b['ns'])
	families = {}
	for b in got:
		fam, col = split(b['id'])
		families.setdefault(fam, {})[col] = b
	for fam in list(families):  # a vertical slab for a vanilla stone stands in the vanilla column
		base = 'minecraft:' + fam.split(':')[1]
		if set(families[fam]) == {4} and base != fam and 4 not in families.get(base, {4: 0}):
			families[base][4] = families.pop(fam)[4]
	if mat != 'end_stone':  # the end stone sheet shows everything that is left
		for fam in list(families):
			if len(families[fam]) == 1:
				n = next(iter(families[fam].values()))['id'].split(':')[1]
				if not (DOUBLES.search(n) or len(names[n]) > 1 or re.fullmatch(rf'(?:{MATERIALS[mat]})(?:_block)?', n)):
					del families[fam]
	kept = [b for c in families.values() for b in c.values()]
	sets = [f for f, c in families.items() if len(c) > 1]
	row = {'material': mat, 'blocks': len(kept), 'families': len(sets), 'mods': len({b['ns'] for b in kept})}
	table = [{'material': mat, 'id': b['id'], 'name': b['name'], 'family': split(b['id'])[0], 'mark': ''} for b in kept]
	if not kept:
		return row, table, []
	bands, done = [], set()
	by = {b['id']: b for b in kept}
	picks = chosen(mat, families)
	if picks:
		cols = []
		for name, fam in picks:
			got_ = {k: cell(b) for k, b in families[fam].items()}
			if name.split()[-1].lower() != 'natural':  # every chosen set gets every shape
				got_.update({k: new(k, families[fam][0]['id']) for k in range(1, len(SHAPES)) if k not in got_})
			cols.append((name, got_))
			done |= {b['id'] for b in families[fam].values()}
		bands.append(('Chosen sets', SHAPES, cols))
	if mat == 'end_stone':
		cols = [(n, {r: new(*i) if isinstance(i, tuple) else cell(by[i]) for r, i in enumerate(ids)}) for n, ids in END_SET]
		done = {i for _, ids in END_SET for i in ids}
		bands.append(('The chosen end stone sets', SHAPES, cols))
		done |= {'minecraft:end_stone', AP + 'cracked_end_stone_bricks', 'supplementaries:end_stone_lamp'}  # source; cut; not shown
	rest = {f: {k: b for k, b in c.items() if b['id'] not in done} for f, c in families.items()}
	order = lambda f: (f.split(':')[1].replace('polished_', '').replace('cut_', ''), not f.startswith('minecraft:'), f)
	cols = [(f, {r: cell(b) for r, b in rest[f].items()}) for f in sorted(sets, key=lambda f: (kind(f), order(f))) if len(rest[f]) > 1]
	if cols:
		bands.append((('Sets not chosen yet: ' if picks else 'Sets: ') + ', '.join(dict.fromkeys(KINDS[kind(f)].lower() for f, _ in cols)) + ' (left to right)', SHAPES, cols))
	lone = [cell(b) for c in rest.values() if len(c) == 1 for b in c.values()]
	if lone:
		bands.append(lone_band('Single blocks', lone))
	if len(sets) < SMALL and mat != 'end_stone':
		return row, table, bands
	if mat == 'end_stone':
		sheet(bands, 'end_stone: the chosen sets', OUT / f'{mat}.png', picture('minecraft:end_stone', look))
	else:
		sheet(bands, f'{mat}: {len(kept)} blocks from {row["mods"]} mods', OUT / f'{mat}.png')
	return row, table, []


def candidates(blocks):
	"""The two sets that could become each stone's Cut set (owner, 2027-01-02), one band each, stones in the same order."""
	global WIDE
	look = S.Look(PX, 'plains', 0)
	by = {b['id']: b for b in blocks}
	stones = sorted(m[1] for i in by if (m := re.fullmatch(r'create:polished_cut_([a-z]+)', i)))
	bands = []
	for heading, block, part in (('Create polished cut', 'create:polished_cut_{}', 'create:polished_cut_{}'),
			("Design n' Decor castel tiles", 'design_decor:{}_castel_tiles', 'design_decor:{}_castel_tile')):
		cols = []
		for stone in stones:
			ids = [block.format(stone), *(part.format(stone) + e for e in ('_slab', '_stairs', '_wall'))]
			cols.append((stone, {r: (B.patch(B.wall(i), look) if r == 3 else S.draw({(0, 0, 0): B.state(i)}, look), by[i]['name'], i)
				for r, i in enumerate(ids) if i in by}))
		bands.append((heading, SHAPES, [c for c in cols if c[1]]))
	WIDE = max(len(c) for _, _, c in bands)
	sheet(bands, 'which set becomes Cut: polished cut or castel tiles', OUT / 'cut_candidates.png')


# the focused review sheets (owner, 2027-01-02): vanilla stone and cobblestone in any mod's variant, no other stone
# types. The Quark cobblestone brick sets are already cut (D3)
QUALIFIERS = set('mossy cracked chiseled smooth polished small cut brick bricks tile tiles castel pillar paver pavers very sandy '
	'snowy kelpy overgrown wall slab stairs vertical pane bars block the of'.split())
IWE, UA = 'immersive_weathering:', 'upgrade_aquatic:kelpy_'
# sheet -> (source block, [(band, [(column, family, chiseled block)])]); a chosen set gets every shape
FOCUS = {
	'stone': ('minecraft:stone', (
		('Chosen sets: stone', (('Stone', 'minecraft:stone', None), ('Snowy', IWE + 'snowy_stone', None),
			('Sandy', IWE + 'sandy_stone', None), ('Mossy', IWE + 'mossy_stone', None))),
		('Chosen sets: stone bricks', (('Bricks', 'minecraft:stone_brick', 'minecraft:chiseled_stone_bricks'),
			('Snowy bricks', IWE + 'snowy_stone_brick', IWE + 'snowy_chiseled_stone_bricks'),
			('Sandy bricks', IWE + 'sandy_stone_brick', IWE + 'sandy_chiseled_stone_bricks'),
			('Mossy bricks', 'minecraft:mossy_stone_brick', IWE + 'mossy_chiseled_stone_bricks'),
			('Cracked bricks', 'minecraft:cracked_stone_brick', None), ('Kelpy bricks', UA + 'stone_brick', None),
			('Small bricks', 'create_dd:small_stone_brick', None))),
		('Chosen set: smooth stone', (('Smooth', 'minecraft:smooth_stone', None),)))),
	'cobblestone': ('minecraft:cobblestone', (
		('Chosen sets', (('Cobblestone', 'minecraft:cobblestone', None), ('Snowy', IWE + 'snowy_cobblestone', None),
			('Sandy', IWE + 'sandy_cobblestone', None), ('Mossy', 'minecraft:mossy_cobblestone', None),
			('Bricks', 'twigs:cobblestone_brick', None), ('Mossy bricks', 'twigs:mossy_cobblestone_brick', None),
			('Cracked bricks', 'twigs:cracked_cobblestone_brick', None))),
		('Chosen sets, second row', (('Kelpy', UA + 'cobblestone', None),))))}


def focus(blocks):
	look = S.Look(PX, 'plains', 0)
	by = {b['id']: b for b in blocks}

	def picture(i, view):
		return B.patch(B.wall(i), view) if i.endswith(B.JOINED) else S.draw({(0, 0, 0): B.state(i)}, view)

	def cell(b):
		return picture(b['id'], look), b['name'], b['id']

	def new(shape, full):
		name = f'{by[full]["name"].removesuffix("s")} {SHAPES[shape].split(" /")[0].title()}'
		return picture(DONORS[shape], Reskin(look.quads(B.state(full))[0][1])), name, 'new, not built yet'

	families = {}
	for b in blocks:
		ns, n = b['id'].split(':')
		left = set(n.split('_')) - QUALIFIERS
		if (left in ({'stone'}, {'cobblestone'}) and b.get('hasItem') and not SKIP.search(b['id']) and not APART.search(b['id'])
				and not re.match(r'quark:(mossy_)?cobblestone_bricks', b['id'])):
			fam, col = split(b['id'])
			families.setdefault(fam, {})[col] = b
	for fam in list(families):  # shapes another mod adds to a vanilla set stand in the vanilla column
		base = 'minecraft:' + fam.split(':')[1]
		if base != fam and base in families and not set(families[base]) & set(families[fam]):
			families[base].update(families.pop(fam))
	taken = {f for _, bands in FOCUS.values() for _, cols in bands for _, f, _ in cols}
	chiseled = {c for _, bands in FOCUS.values() for _, cols in bands for _, _, c in cols if c}
	for sheet_name, (source, chosen_bands) in FOCUS.items():
		bands = []
		for title, spec in chosen_bands:
			cols = []
			for name, fam, carved in spec:
				got = {k: cell(b) for k, b in families[fam].items()}
				got.update({k: new(k, families[fam][0]['id']) for k in range(1, len(SHAPES)) if k not in got})
				if carved:
					got[len(SHAPES)] = cell(by[carved])
				cols.append((name, got))
			bands.append((title, (*SHAPES, 'Chiseled') if any(c for _, _, c in spec) else SHAPES, cols))
		cobbled = sheet_name == 'cobblestone'
		rest = sorted((f for f in families if f not in taken and ('cobblestone' in f) == cobbled),
			key=lambda f: (not f.startswith('minecraft:'), f))
		cols = [(f, {r: cell(b) for r, b in families[f].items()}) for f in rest if len(families[f]) > 1]
		if cols:
			bands.append(('Sets not chosen yet', SHAPES, cols))
		lone = [cell(b) for f in rest if len(families[f]) == 1 for b in families[f].values() if b['id'] not in chiseled]
		if lone:
			bands.append(lone_band('Single blocks', lone))
		sheet(bands, f'{sheet_name}: review sheet', OUT / f'focus_{sheet_name}.png', picture(source, look))


def main():
	blocks = json.load(open(S.R.ROOT / 'kubejs/exported/display_names.json'))['entries']['block']
	table, ranking, per = [], [], {m: [] for m in MATERIALS}
	for b in blocks:
		n = b['id'].split(':')[1]
		m = next((m for m, rx in MATERIALS.items() if re.search(rx, n)), None)
		if m and b.get('hasItem') and not SKIP.search(b['id']) and not APART.search(b['id']):
			per[m].append(b)
	with Pool(min(3, os.cpu_count() or 1)) as pool:
		small = []
		for (mat, _), (row, ids, rows) in zip(per.items(), pool.map(material, per.items(), chunksize=1)):
			ranking.append(row)
			table += ids
			if rows:
				small.append((mat, rows))
			if rows or not ids:
				(OUT / f'{mat}.png').unlink(missing_ok=True)
	sheet([(f'{m}: {h}', n, c) for m, its in small for h, n, c in its],
		f'stones with few sets: {", ".join(m for m, _ in small)}', OUT / 'small_stones.png')
	with open(OUT / 'blocks.csv', 'w', newline='') as fh:
		w = csv.DictWriter(fh, ['material', 'id', 'name', 'family', 'mark'], lineterminator='\n')
		w.writeheader()
		w.writerows(sorted(table, key=lambda r: (r['material'], r['family'], r['id'])))
	with open(OUT / 'ranking.csv', 'w', newline='') as fh:
		w = csv.DictWriter(fh, ['material', 'blocks', 'families', 'mods'], lineterminator='\n')
		w.writeheader()
		w.writerows(sorted(ranking, key=lambda r: (-r['families'], -r['blocks'])))
	candidates(blocks)
	focus(blocks)


if __name__ == '__main__':
	main()
