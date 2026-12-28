#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Creative Oxidation survey for plan_creative_oxidation.md R25, R26 (mod-integration #147): which upstream
Create: Oxidized 1.0.0 aged sprites nothing in the pack would use, and which Create 6 textures next to copper changed
since the pack's Create 0.5.1. Writes CSVs and contact sheets under feature_writeup/renders/oxidation_compare/.

    python3 tools/oxd_create6_survey.py [--px 64]
    python3 tools/oxd_create6_survey.py --family [--game DIR]   copper_family.png only; DIR: the game instance whose
        resource packs (options.txt, in its order), kubejs/ and mods/ draw "pack now" (default: the owner's player
        instance ../CreativeEngineeringClient)

copper_family.png: the pack's copper metal set (every item in a forge:<kind>/copper or /raw_copper tag, plus Create's
copper items) as the pack draws it now, next to Create 0.5.1's and Create 6.0.10's texture for the same role.

unused.csv / unused_*.png: every upstream aged sprite, with the pack block(s) that would use it. A sprite is used when
its clean texture is referenced by a model of a block the pack has (the block id exists in the pack's jar of that
mod); `X_connected` and `X_top_connected` count as used with X. Tiles: clean (newest upstream mod) and the 3 stages.

adjacent.csv / adjacent_*.png: Create textures that changed between 0.5.1.i and 6.0.10 and sit next to copper: (a) the
non-copper parts of the oxidizable and R26 blocks' models, (b) Create's copper items, (c) changed Create textures of the same
family: the file stem or folder of a copper block texture (creative fluid tank, dyed valve handles, ...). Tiles: 0.5.1 vs 6.0.10, flat sprite and the item render.

A render for review, not a texture: it only composes existing art (oxd_compare_render, render_recipe).
"""
import argparse
import csv
import json
import re
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import oxd_compare_render as C  # noqa: E402

R = C.R
ROOT = R.ROOT
OUT = C.OUT
STAGES = C.STAGES
# namespace -> (newest upstream jar for the clean art, the pack's jar of that mod or None)
MODS = {
	'create': ('create-1.21.1-6.0.10.jar', 'create-1.19.2-0.5.1.i.jar'),
	'createdeco': ('createdeco-2.1.3.jar', 'createdeco-1.3.3-1.19.2.jar'),
	'dndecor': ('Design-n-Decor-1.21.1-2.2b.jar', None),  # pack has design_decor 0.4: blocks mapped by DNDECOR_IN_PACK
	'dndesires': (None, 'Create-DnDesire-1.19.2-1.2c.Beta Mid-Dev.jar'),
	'create_connected': (None, None),
	'createdieselgenerators': (None, None),
}
# Design n' Decor 2.2b block -> the pack's design_decor 0.4 block (the member's two Design n' Decor targets, R18)
DNDECOR_IN_PACK = {'copper_lamp': 'design_decor:copper_light', 'large_copper_chain': 'design_decor:copper_large_chain'}


def zsrc(name):
	return R._zip_source(C.DL / name, name) if name and (C.DL / name).exists() else None


def tex_users(src, ns):
	"""texture path (under block/) -> set of block ids, from every blockstate and every model folder of the jar."""
	users = {}
	names = src.zf.namelist()
	R.asset = lambda p: (src.get(p), src.label)

	def add_model(mid, bid):
		textures, *_ = R.load_model(mid)
		for v in textures.values():
			t = R.resolve_tex(textures, v)
			if t and t.startswith(f'{ns}:block/'):
				users.setdefault(t[len(f'{ns}:block/'):], set()).add(bid)

	for n in names:
		m = re.match(rf'assets/{ns}/blockstates/(.+)\.json$', n)
		if m:
			bid = m.group(1)
			txt = src.get(n).decode('utf-8', 'replace')
			for mid in set(re.findall(r'"model"\s*:\s*"([^"]+)"', txt)):
				add_model(mid, bid)
			continue
		m = re.match(rf'assets/{ns}/models/block/([^/]+)/(.+)\.json$', n)  # partial models: folder = block family
		if m:
			add_model(f'{ns}:block/{m.group(1)}/{m.group(2)}', m.group(1))
	return users


def pack_blocks(src, ns):
	return {re.match(rf'assets/{ns}/blockstates/(.+)\.json$', n).group(1) for n in src.zf.namelist()
		if re.match(rf'assets/{ns}/blockstates/(.+)\.json$', n)} if src else set()


def unused(up):
	rows = []
	names = [n for n in up.zf.namelist() if n.startswith('assets/createoxidized/textures/') and '/exposed/' in n and n.endswith('.png')]
	cache = {}
	for n in sorted(names):
		kind, sub = re.match(r'assets/createoxidized/textures/(block|item)/exposed/(.+)\.png$', n).groups()
		if sub.startswith('compat/'):
			_, ns, path = sub.split('/', 2)
		else:
			ns, path = 'create', sub
		newj, packj = MODS.get(ns, (None, None))
		if ns not in cache:
			s = zsrc(newj) or zsrc(packj)
			cache[ns] = (s, tex_users(s, ns) if s else {}, pack_blocks(zsrc(packj), ns))
		s, users, have = cache[ns]
		base = re.sub(r'(_top)?_connected$', r'\1', path) if path not in users else path
		base = base if base in users else re.sub(r'_top$', '', base)
		by = sorted(users.get(path, set()) | users.get(base, set()))
		if ns == 'dndecor':
			inpack = sorted({DNDECOR_IN_PACK[b] for b in by if b in DNDECOR_IN_PACK})
		elif kind == 'item':
			inpack = [f'{ns}:{Path(path).name}'] if Path(path).name in have else []
		else:
			inpack = [f'{ns}:{b}' for b in by if b in have]
		rows.append({'kind': kind, 'ns': ns, 'path': path, 'mod_in_pack': 'yes' if MODS.get(ns, (0, 0))[1] or ns == 'dndecor' else 'no',
			'upstream_blocks': ' '.join(by), 'pack_blocks': ' '.join(inpack), 'used': 'yes' if inpack else 'no',
			'clean_src': newj or packj or ''})
	return rows


def adjacent(old, new):
	"""Create textures changed 0.5.1 -> 6.0.10 next to copper. Returns rows {group, texture, blocks}."""
	c5, c6 = zsrc(MODS['create'][1]), zsrc(MODS['create'][0])
	u5 = tex_users(c5, 'create')
	targets = [v['id'].split(':')[1] for v in json.loads(C.TAG.read_text())['values'] if v['id'].startswith('create:')]
	r26 = ['copper_backtank', 'steam_whistle'] + [b for b in pack_blocks(c5, 'create') if re.search(r'copper_(shingle|tile)', b)]
	copperish = targets + r26
	aged = {n.split('/exposed/', 1)[1][:-4] for n in C.R._zip_source(ROOT / C.UPSTREAM, 'up').zf.namelist() if '/block/exposed/' in n and n.endswith('.png')}

	def changed(path, kind='block'):
		p = f'assets/create/textures/{kind}/{path}.png'
		a, b = c5.get(p), c6.get(p)
		return a is not None and b is not None and a != b

	rows, seen = [], set()
	part_tex = {t for t, bs in u5.items() if bs & set(copperish)}
	for t in sorted(part_tex):  # (a) non-copper parts of the copper blocks
		if 'copper' in t or t in aged or not changed(t):
			continue
		rows.append({'group': 'a part of a copper block', 'texture': f'create:block/{t}',
			'blocks': ' '.join(sorted(u5[t] & set(copperish)))})
		seen.add(t)
	for n in sorted(c5.zf.namelist()):  # (b) copper items
		m = re.match(r'assets/create/textures/(item|models/armor)/(.*copper.*)\.png$', n)
		if m and changed(m.group(2), m.group(1)):
			rows.append({'group': 'b copper item' if m.group(1) == 'item' else 'b copper armor (worn)',
				'texture': f'create:{m.group(1)}/{m.group(2)}', 'blocks': ''})
	listed = {r['texture'] for r in rows}
	stems = {re.sub(r'(_top|_inner|_window|_single|_connected|_side|_bottom|_\d+)+$', '', t.split('/')[-1]) for t in part_tex}
	stems = {x for x in stems if len(x) > 4 and x not in ('copper', 'axis', 'gearbox')}
	dirs = {t.rsplit('/', 1)[0] for t in part_tex if '/' in t}
	for n in sorted(c5.zf.namelist()):  # (c) same family: a copper block texture's stem or folder, any user
		m = re.match(r'assets/create/textures/block/(.+)\.png$', n)
		if not m:
			continue
		t = m.group(1)
		rid = f'create:block/{t}'
		if rid in listed or t in part_tex or not changed(t):
			continue
		if 'copper' in t or re.sub(r'_connected$', '', t) in part_tex:  # a copper block's own CT sheet: R25 covers it
			continue
		if any(st in t.split('/')[-1] for st in stems) or (('/' in t) and t.rsplit('/', 1)[0] in dirs):
			rows.append({'group': 'c same family', 'texture': rid, 'blocks': ' '.join(sorted(u5.get(t, set())))})
	return rows, c5, c6


def tile(src_list, rid, px):
	col = C.Column(src_list)
	return col.texture(rid).resize((px, px), Image.NEAREST)


def contact(rows, cols, px, path, title, label_w=330):
	pad, head = 6, 30
	w = max(label_w + len(cols) * (px + pad), 7 * len(title) + 12)
	h = head + len(rows) * (px + pad)
	im = Image.new('RGBA', (w, h), (40, 40, 44, 255))
	d = ImageDraw.Draw(im)
	d.text((6, 6), title, fill=(230, 230, 230))
	for i, c in enumerate(cols):
		d.text((label_w + i * (px + pad), 18), c, fill=(200, 200, 200))
	for r, (name, tiles) in enumerate(rows):
		y = head + r * (px + pad)
		d.text((6, y + 4), name, fill=(230, 230, 230))
		for i, t in enumerate(tiles):
			x = label_w + i * (px + pad)
			d.rectangle((x, y, x + px, y + px), fill=(150, 150, 155, 255))
			if t is not None:
				im.alpha_composite(t, (x, y))
	im.save(path)
	return path


FAMILY_EXTRA = ['create:copper_nugget', 'create:copper_sheet', 'create:crushed_raw_copper']
# role (forge tag kind) -> Create's texture for it
CREATE_ROLE = {'ingots': 'create:item/copper_ingot', 'nuggets': 'create:item/copper_nugget',
	'plates': 'create:item/copper_sheet', 'crushed': 'create:item/crushed_raw_copper'}


def game_sources(game):
	"""render_recipe.sources() for another instance: its enabled file resource packs (highest first), kubejs/, mods/."""
	game = Path(game)
	m = re.search(r'^resourcePacks:(.*)$', (game / 'options.txt').read_text(errors='replace'), re.M)
	out = []
	for name in reversed(json.loads(m.group(1)) if m else []):
		if name.startswith('file/'):
			p = game / 'resourcepacks' / name[5:]
			src = R._zip_source(p) if p.is_file() else (R.Source(p.name, folder=p) if p.is_dir() else None)
			if src:
				out.append(src)
	out.append(R.Source('kubejs', folder=game / 'kubejs'))
	for j in sorted((game / 'mods').glob('*.jar')):
		out += R._jar_and_nested(j)
	v = R.P.vanilla_jar()
	if v:
		out.append(R._zip_source(v, 'vanilla'))
	return [x for x in out if x]


def family(px, vanilla, game=None):
	asset0, tex0 = R.asset, R.texture  # the pack's own sources (render_recipe defaults)
	if game:
		gs = C.Column(game_sources(game))
		asset0, tex0 = gs.asset, gs.texture
	tags = json.loads((ROOT / 'kubejs/exported/tags/item_tags.json').read_text())
	items = {}
	for k, v in tags.items():
		m = re.match(r'forge:([a-z_]+)/(raw_)?copper$', k)
		if not m:
			continue
		for x in (v if isinstance(v, list) else v.get('values', v)):
			x = x.get('id') if isinstance(x, dict) else x
			items.setdefault(x, m.group(1))
	for x, role in (('create:copper_nugget', 'nuggets'), ('create:copper_sheet', 'plates'), ('create:crushed_raw_copper', 'crushed')):
		items.setdefault(x, role)
	c5, c6 = zsrc(MODS['create'][1]), zsrc(MODS['create'][0])
	order = ['ingots', 'nuggets', 'plates', 'crushed', 'dusts', 'raw_materials', 'storage_blocks', 'ores', 'rods',
		'wires', 'wire_coils', 'coil_blocks', 'sheetmetals', 'springs', 'components']
	rows = []
	for it, role in sorted(items.items(), key=lambda a: (order.index(a[1]) if a[1] in order else 99, a[0])):
		R.asset, R.texture = asset0, tex0
		there = asset0(R.res_path(R.item_model_id(it), 'models', 'json'))[0] is not None
		pack = R.render_item(it, px) if there else None
		ct = CREATE_ROLE.get(role)
		rows.append((f'{it}\n{role}' + ('' if there else '\nnot in this instance'), [pack, tile([c5] + vanilla, ct, px) if ct else None, tile([c6] + vanilla, ct, px) if ct else None]))
	return contact(rows, ['pack now', 'Create 0.5.1', 'Create 6.0.10'], px, OUT / 'copper_family.png',
		'Copper metal set: the pack now (player instance resource packs) vs Create 0.5.1 and Create 6.0.10 (its texture for that role)')


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--px', type=int, default=64)
	ap.add_argument('--family', action='store_true', help='copper_family.png only')
	ap.add_argument('--game', default=str(ROOT / '..' / 'CreativeEngineeringClient'), help='instance drawing "pack now"')
	a = ap.parse_args()
	if a.family:
		vanilla = [R._zip_source(R.P.vanilla_jar(), 'vanilla')] if R.P.vanilla_jar() else []
		print(family(a.px, vanilla, a.game).relative_to(ROOT))
		return 0
	OUT.mkdir(parents=True, exist_ok=True)
	up = R._zip_source(ROOT / C.UPSTREAM, 'createoxidized')
	vanilla = [R._zip_source(R.P.vanilla_jar(), 'vanilla')] if R.P.vanilla_jar() else []
	made = []

	rows = unused(up)
	with open(OUT / 'unused.csv', 'w', newline='') as f:
		w = csv.DictWriter(f, fieldnames=list(rows[0]))
		w.writeheader()
		w.writerows(rows)
	un = [r for r in rows if r['used'] == 'no']
	sheet_rows = []
	for r in un:
		ns, path, kind = r['ns'], r['path'], r['kind']
		clean_srcs = [s for s in (zsrc(r['clean_src']),) if s] + vanilla
		rid = f'{ns}:{kind}/{path}'
		tiles = [tile(clean_srcs, rid, a.px) if clean_srcs and clean_srcs[0].get(R.res_path(rid, 'textures', 'png')) else None]
		for st in STAGES:
			b = up.get(f'assets/createoxidized/textures/{kind}/{st}/{path if ns == "create" else "compat/" + ns + "/" + path}.png')
			tiles.append(C._img(b).resize((a.px, a.px), Image.NEAREST) if b else None)
		why = 'mod not in pack' if r['mod_in_pack'] == 'no' else ('block not in pack' if r['upstream_blocks'] else 'no user found')
		sheet_rows.append((f'{ns}:{path}\n{why}\n{r["upstream_blocks"][:44]}', tiles))
	for k in range(0, len(sheet_rows), 14):
		made.append(contact(sheet_rows[k:k + 14], ['clean', *STAGES], a.px, OUT / f'unused_{k // 14 + 1}.png',
			'Upstream Create: Oxidized aged sprites nothing in the pack would use (after R25, R26)'))

	adj, c5, c6 = adjacent(None, None)
	with open(OUT / 'adjacent.csv', 'w', newline='') as f:
		w = csv.DictWriter(f, fieldnames=['group', 'texture', 'blocks'])
		w.writeheader()
		w.writerows(adj)
	sheet_rows = []
	for r in adj:
		rid = r['texture']
		row = [tile([c5] + vanilla, rid, a.px), tile([c6] + vanilla, rid, a.px)]
		sheet_rows.append((f'{r["group"]}\n{rid.split(":")[1]}\n{r["blocks"][:44]}', row))
	for k in range(0, len(sheet_rows), 16):
		made.append(contact(sheet_rows[k:k + 16], ['Create 0.5.1', 'Create 6.0.10'], a.px, OUT / f'adjacent_{k // 16 + 1}.png',
			'Create textures next to copper that changed 0.5.1 -> 6.0.10'))
	print(f'upstream sprites {len(rows)}, unused {len(un)}; adjacent changed {len(adj)}')
	for m in made:
		print(m.relative_to(ROOT))
	return 0


if __name__ == '__main__':
	sys.exit(main())
