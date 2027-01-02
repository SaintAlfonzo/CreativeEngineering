#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Review grids of the stone building blocks of all mods with the most overlap (block dedup,
plan_block_dedup.md): one sheet per material, ordered by shape so look-alikes sit together, each block with its display
name and id. Renders only compose the jars' own art.

    python3 tools/render_stone_grid.py      # writes feature_writeup/renders/block_cut/stone/*.png and stone/blocks.csv
"""
import csv, json, re, sys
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
	r'|silverfish|grindstone|stonecutter|furnace|cauldron|_mine$|_table|chair|bench|sofa|_lamp_post|redstone|glowstone|lodestone')
MIN_FAMILIES = 4  # sets (block, slab, stairs, ...) a material needs before a sheet is worth drawing
COLS = ('Block', 'Slab', 'Stairs', 'Wall', 'Vertical slab')
KINDS = ('Natural', 'Polished', 'Cut', 'Bricks', 'Tiles', 'Smooth')


def split(i):
	"""(family, column): quark:calcite_bricks_slab -> (quark:calcite_brick, 1)."""
	ns, n = i.split(':')
	col = 0
	for c, suffix in ((4, '_vertical_slab'), (1, '_slab'), (2, '_stairs'), (3, '_wall')):
		if n.endswith(suffix):
			n, col = n[:-len(suffix)], c
			break
	n = re.sub(r'(brick|tile)s$', r'\1', n)
	return ns + ':' + n, col


def kind(family):
	n = family.split(':')[1]
	return 4 if 'tile' in n else 3 if 'brick' in n else 1 if 'polished' in n else 2 if n.startswith('cut') else 5 if 'smooth' in n else 0


def sheet(rows, title, out):
	"""rows: [(section or None, row label, {column: (picture, name, id)}, column count)]"""
	f, b, g = S.font(13), S.font(16), S.font(22)
	cells = [c for r in rows for c in r[2].values()]
	cw = max(max(c[0].width for c in cells), max(int(f.getlength(t)) for c in cells for t in c[1:])) + 16
	lw = max(int(b.getlength(r[1])) for r in rows) + 32
	ncol = max(max(r[2]) + 1 for r in rows)
	hs = [max(c[0].height for c in r[2].values()) + 50 + (34 if r[0] else 0) for r in rows]
	im = S.Image.new('RGB', (max(lw + cw * ncol, int(g.getlength(title)) + 40), sum(hs) + 70), S.BACK)
	d = S.ImageDraw.Draw(im)
	d.text((16, 12), title, fill=(20, 20, 20), font=g)
	for k, c in enumerate(COLS):
		d.text((lw + k * cw + (cw - b.getlength(c)) / 2, 46), c, fill=(20, 20, 20), font=b)
	y = 70
	for (section, label, got, _), h in zip(rows, hs):
		top = y
		if section:
			d.rectangle([0, y, im.width, y + 30], fill=(214, 218, 224))
			d.text((16, y + 6), section, fill=(20, 20, 20), font=b)
			top += 34
		d.line([(0, y + h - 2), (im.width, y + h - 2)], fill=(205, 208, 212))
		d.text((16, (top + y + h) // 2 - 12), label, fill=(20, 20, 20), font=b)
		for k, (p, name, rid) in got.items():
			x = lw + k * cw
			im.paste(p, (x + (cw - p.width) // 2, y + h - 44 - p.height), p)
			for n, (t, col) in enumerate(((name, (20, 20, 20)), (rid, (90, 90, 90)))):
				d.text((x + (cw - f.getlength(t)) / 2, y + h - 38 + n * 16), t, fill=col, font=f)
		y += h
	out.parent.mkdir(parents=True, exist_ok=True)
	im.save(out, optimize=True)
	print(f'{out.relative_to(S.R.ROOT)} {im.width}x{im.height} ({len(cells)} blocks)')


def main():
	blocks = json.load(open(S.R.ROOT / 'kubejs/exported/display_names.json'))['entries']['block']
	look = S.Look(32, 'plains', 0)
	table, ranking, per = [], [], {m: [] for m in MATERIALS}
	for b in blocks:
		n = b['id'].split(':')[1]
		m = next((m for m, rx in MATERIALS.items() if re.search(rx, n)), None)
		if m and b.get('hasItem') and not SKIP.search(b['id']):
			per[m].append(b)
	for mat, got in per.items():
		sets = {}
		for b in got:
			fam, col = split(b['id'])
			sets.setdefault(fam, set()).add(col)
		many = [f for f, c in sets.items() if len(c) > 1]
		ranking.append({'material': mat, 'blocks': len(got), 'families': len(many), 'mods': len({b['ns'] for b in got})})
		if len(many) < MIN_FAMILIES:
			(OUT / f'{mat}.png').unlink(missing_ok=True)
			continue
		families = {}
		for b in got:
			i = b['id']
			pic = S.draw(B.wall(i) if i.endswith('_wall') else {(0, 0, 0): B.state(i)}, look)
			fam, col = split(i)
			families.setdefault(fam, {})[col] = (pic, b['name'], i)
			table.append({'material': mat, 'id': i, 'name': b['name'], 'family': fam, 'mark': ''})
		order = lambda f: (kind(f), f.split(':')[1].replace('polished_', '').replace('cut_', ''), not f.startswith('minecraft:'), f)
		rows, last = [], None
		for fam in sorted((f for f, c in families.items() if len(c) > 1), key=order):
			section = KINDS[kind(fam)] if kind(fam) != last else None
			last = kind(fam)
			rows.append((section, fam, families[fam], 5))
		# blocks with no shape set, five to a row, look-alike names together
		singles = sorted((next(iter(c.values())) for c in families.values() if len(c) == 1),
			key=lambda c: (c[2].split(':')[1].split('_')[-1], c[2].split(':')[1], c[2]))
		for n in range(0, len(singles), 5):
			rows.append(('Single blocks (no slab or stair set)' if n == 0 else None, '', dict(enumerate(singles[n:n + 5])), 5))
		sheet(rows, f'{mat}: {len(got)} blocks from {len({b["ns"] for b in got})} mods', OUT / f'{mat}.png')
	with open(OUT / 'ranking.csv', 'w', newline='') as fh:
		w = csv.DictWriter(fh, ['material', 'blocks', 'families', 'mods'], lineterminator='\n')
		w.writeheader()
		w.writerows(sorted(ranking, key=lambda r: (-r['families'], -r['blocks'])))
	with open(OUT / 'blocks.csv', 'w', newline='') as fh:
		w = csv.DictWriter(fh, ['material', 'id', 'name', 'family', 'mark'], lineterminator='\n')
		w.writeheader()
		w.writerows(sorted(table, key=lambda r: (r['material'], r['family'], r['id'])))


if __name__ == '__main__':
	main()
