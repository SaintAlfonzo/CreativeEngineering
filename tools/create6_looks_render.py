#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Create 0.5.1 against Create 6.0.10 looks, and the Create 6 iron windows against Immersive Weathering's weathered iron
(mod-integration #227 and #228, plan_creative_oxidation.md decisions D18 and D19).

    python3 tools/create6_looks_render.py [--px 128]

Reuses oxd_compare_render's column and model drawer (render_recipe's block drawer: element and face rotations ignored,
so a rotated part may sit wrong; connected-texture windows show their base model only). Reads the decompiled Create
folders and the Immersive Weathering jar; writes PNGs under feature_writeup/renders/ only. A render for review, not a
texture: it places existing art side by side, nothing is drawn or edited.
"""
import argparse
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import render_recipe as R  # noqa: E402
import oxd_compare_render as O  # noqa: E402

ROOT = R.ROOT
OUT = ROOT / 'feature_writeup/renders'
OLD = 'DecompiledMods/create-1.19.2-0.5.1.i'
NEW = 'DecompiledMods/create-1.21.1-6.0.10'
IW = 'mods/immersive_weathering-1.19.2-1.2.10-forge.jar'


def c(ns, p):
	return f'{ns}:{p}'


FAMILIES = {
	'sheets': [(f'{n}_sheet', [('item', f'item/{n}_sheet')]) for n in ('iron', 'brass', 'copper', 'golden', 'sturdy')]
		+ [('unprocessed_obsidian_sheet', [('item', 'item/unprocessed_obsidian_sheet')])],
	'item_vault': [('item_vault', [('item', 'item/item_vault')])],
	'basin': [('basin', [('item', 'item/basin')])],
	'contraption_controls': [('contraption_controls', [('item', 'item/contraption_controls')])],
	'train_controls': [('controls', [('item', 'item/controls')])],
	'rope_pulley': [('rope_pulley', [('item', 'item/rope_pulley')])],
	'wood_windows': [(f'{w}_window', [('block', f'item/{w}_window'), ('pane', f'item/{w}_window_pane')])
		for w in ('oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'crimson', 'warped')],
	'potato_cannon': [('potato_cannon', [('item', 'item/potato_cannon/item'), ('cog', 'item/potato_cannon/cog')])],
	'linked_controller': [('linked_controller', [('item', 'item/linked_controller/item'), ('powered', 'item/linked_controller/powered'),
		('button', 'item/linked_controller/button')])],
}


def tile(col, model, px):
	try:
		return O.render(col, model, px)
	except Exception as e:  # a model the drawer cannot read: say so on the sheet
		print('skip', model, e, file=sys.stderr)
		return None


def sheet(rows, cols, path, title, px, lab=250):
	pad, head = 8, 34
	rh = px + 20 + pad
	im = Image.new('RGBA', (max(720, lab + len(cols) * (px + pad)), head + len(rows) * rh), (40, 40, 44, 255))
	d = ImageDraw.Draw(im)
	d.text((6, 6), title, fill=(230, 230, 230))
	for i, t in enumerate(cols):
		d.text((lab + i * (px + pad), 20), t, fill=(200, 200, 200))
	for r, (name, tiles) in enumerate(rows):
		y = head + r * rh
		d.text((6, y + px // 2), name, fill=(230, 230, 230))
		for i, (t, cap) in enumerate(tiles):
			x = lab + i * (px + pad)
			d.rectangle((x, y, x + px, y + px), fill=(150, 150, 155, 255))
			if t is not None:
				im.alpha_composite(t.resize((px, px), Image.NEAREST), (x, y))
			else:
				d.text((x + 4, y + 4), 'not drawable', fill=(255, 150, 150))
			d.text((x + 2, y + px + 3), cap, fill=(200, 200, 200))
	path.parent.mkdir(parents=True, exist_ok=True)
	im.save(path)
	print(path.relative_to(ROOT))


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--px', type=int, default=128)
	a = ap.parse_args()
	van = [s for s in [R._zip_source(R.P.vanilla_jar(), 'vanilla')] if s] if R.P.vanilla_jar() else []
	old = [R.Source('create 0.5.1', folder=ROOT / OLD)] + van
	new = [R.Source('create 6.0.10', folder=ROOT / NEW)] + van
	iw = [R._zip_source(ROOT / IW, 'iw')] + van
	px = a.px
	# D19: per family, old on the left, new on the right, per view
	for fam, items in FAMILIES.items():
		rows, cols = [], []
		views = max(len(v) for _, v in items)
		for k in range(views):
			cols += ['OLD (0.5.1)', 'NEW (Create 6)']
		for name, vs in items:
			tiles = []
			for label, m in vs:
				mid = f'create:{m}'
				tiles.append((tile(O.Column(old), mid, px), f'old {label}'))
				tiles.append((tile(O.Column(new), mid, px), f'new {label}'))
			rows.append((name, tiles))
		sheet(rows, cols, OUT / 'create6_looks' / f'{fam}.png', f'Create {fam}: 0.5.1 (left of each pair) vs Create 6.0.10 (right)', px)
	# D18: iron windows
	c6 = lambda p: ('create:' + p)
	rows = []
	for name, mid in (('industrial iron window', 'item/industrial_iron_window'), ('industrial iron window pane', 'item/industrial_iron_window_pane'),
			('industrial iron block', 'item/industrial_iron_block'),
			('weathered iron block', 'item/weathered_iron_block'), ('weathered iron window', 'item/weathered_iron_window'),
			('weathered iron window pane', 'item/weathered_iron_window_pane'), ('ornate iron window (0.5.1 has it)', 'item/ornate_iron_window')):
		rows.append((name, [(tile(O.Column(new), c6(mid), px), 'Create 6')]))
	for name, mid in (('IW weathered iron bars', 'item/weathered_iron_bars'), ('IW weathered iron trapdoor', 'item/weathered_iron_trapdoor'),
			('IW weathered iron door', 'item/weathered_iron_door'), ('IW exposed iron bars', 'item/exposed_iron_bars'),
			('IW rusted iron bars', 'item/rusted_iron_bars')):
		rows.append((name, [(tile(O.Column(iw), f'immersive_weathering:{mid}', px), 'Immersive Weathering')]))
	sheet(rows, ['Create 6.0.10 (top) / Immersive Weathering (bottom)'], OUT / 'create6_iron_windows.png',
		'Create 6 iron windows against Immersive Weathering weathered iron (it has no block, window or pane)', px)


if __name__ == '__main__':
	main()
