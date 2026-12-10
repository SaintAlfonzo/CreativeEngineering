#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Creative Oxidation comparison sheets: the pack's clean art vs the newest upstream clean art, with the member's
aged sprites on both models (mod-integration #155, plan_creative_oxidation.md P10, decision D1).

    python3 tools/oxd_compare_render.py [--px 96] [--only ID,ID] [-o DIR]

One line per target block (from the member's oxidizable_blocks tag), one tile per model view:
  pack clean | new clean | pack model + member exposed, weathered, oxidized | new model + member exposed, weathered, oxidized
Under each aged tile: aged/total textures the model uses (a part whose sprite has no aged copy stays clean).
Old art: Create 0.5.1.i, Create Deco 1.3.3, Design n' Decor 0.4 (the pack's versions). New art: Create 6.0.10, Create
Deco 2.1.3, Design n' Decor 2.2b (ids renamed to `dndecor:`). Jars are read from the launcher's downloads folder.

A render for review, not a texture: it composes existing art with render_recipe's block drawer (element and face
rotations ignored, as there) and writes PNGs under feature_writeup/renders/oxidation_compare/ only.
"""
import argparse
import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import render_recipe as R  # noqa: E402

ROOT = R.ROOT
DL = ROOT / '..' / '..' / 'downloads'
MEMBER = ROOT / 'development/creativeEngineering/members/creativeoxidation/src/main/resources'
TAG = MEMBER / 'data/creativeoxidation/tags/blocks/oxidizable_blocks.json'
OUT = ROOT / 'feature_writeup/renders/oxidation_compare'
STAGES = ('exposed', 'weathered', 'oxidized')
OLD_JARS = ('create-1.19.2-0.5.1.i.jar', 'createdeco-1.3.3-1.19.2.jar', 'design_decor-0.4-1.19.2.jar')
NEW_JARS = ('create-1.21.1-6.0.10.jar', 'createdeco-2.1.3.jar', 'Design-n-Decor-1.21.1-2.2b.jar')
NEW_ID = {'design_decor:copper_large_chain': 'dndecor:large_copper_chain', 'design_decor:copper_light': 'dndecor:copper_lamp'}
# extra model views per target (beyond the item model), as (label, model id under the block's namespace)
VIEWS = {
	'create:fluid_tank': [('top', 'create:block/fluid_tank/block_top'), ('single', 'create:block/fluid_tank/block_single')],
	'create:hose_pulley': [('magnet', 'create:block/hose_pulley/pulley_magnet'), ('rope', 'create:block/hose_pulley/rope')],
	'create:spout': [('bottom', 'create:block/spout/bottom'), ('top', 'create:block/spout/top')],
	'create:portable_fluid_interface': [('top', 'create:block/portable_fluid_interface/block_top')],
}
D1 = ('create:hose_pulley', 'create:item_drain', 'create:spout')


class Column:
	"""One art set: model and texture sources, plus an optional aged stage to remap textures to."""

	def __init__(self, sources, stage=None):
		self.sources, self.stage, self.hit, self.total = sources, stage, set(), set()

	def asset(self, path):
		for s in self.sources:
			b = s.get(path)
			if b is not None:
				return b, s.label
		return None, None

	def texture(self, rid):
		rid = rid if ':' in rid else 'minecraft:' + rid
		if self.stage and rid.split(':')[1].startswith('block/'):
			ns, p = rid.split(':', 1)
			sub = p[len('block/'):] if ns == 'create' else f'compat/{ns}/{p[len("block/"):]}'
			b = MEMBER_SRC.get(f'assets/creativeoxidation/textures/block/{self.stage}/{sub}.png')
			self.total.add(rid)
			if b is not None:
				self.hit.add(rid)
				return _img(b)
		b, _ = self.asset(R.res_path(rid, 'textures', 'png'))
		if b is None:
			return Image.new('RGBA', (16, 16), (248, 0, 248, 255))
		return _img(b)


def _img(b):
	import io
	im = Image.open(io.BytesIO(b)).convert('RGBA')
	return im.crop((0, 0, im.width, im.width)) if im.height > im.width else im


def render(col, model, px):
	R.asset, R.texture = col.asset, col.texture  # render_recipe reads both as module globals at call time
	col.hit, col.total = set(), set()
	textures, elements, generated, _, gui = R.load_model(model)
	if generated or not elements:
		t = R.resolve_tex(textures, textures.get('layer0') or textures.get('particle', '')) if textures else None
		return col.texture(t).resize((px, px), Image.NEAREST) if t else Image.new('RGBA', (px, px))
	return R.render_block(textures, elements, gui, px)


def views(bid, new):
	nid = NEW_ID.get(bid, bid) if new else bid
	ns, p = nid.split(':')
	out = [('item', f'{ns}:item/{p}')]
	for label, m in VIEWS.get(bid, []):
		out.append((label, m))
	return out


def sheet(rows, px, path, title):
	cols = ['pack clean', 'new clean'] + [f'pack {s}' for s in STAGES] + [f'new {s}' for s in STAGES]
	lab, pad, head = 230, 6, 28
	w = lab + len(cols) * (px + pad)
	h = head + len(rows) * (px + 18 + pad)
	im = Image.new('RGBA', (w, h), (40, 40, 44, 255))
	d = ImageDraw.Draw(im)
	d.text((6, 6), title, fill=(230, 230, 230))
	for i, c in enumerate(cols):
		d.text((lab + i * (px + pad), 16), c, fill=(200, 200, 200))
	for r, (name, tiles) in enumerate(rows):
		y = head + r * (px + 18 + pad)
		d.text((6, y + px // 2), name, fill=(230, 230, 230))
		for i, (tile, cap) in enumerate(tiles):
			x = lab + i * (px + pad)
			d.rectangle((x, y, x + px, y + px), fill=(150, 150, 155, 255))
			im.alpha_composite(tile, (x, y))
			if cap:
				n, t = cap.split()[0].split('/')
				d.text((x + 2, y + px + 2), cap, fill=(170, 220, 170) if n == t else (255, 210, 120))
	im.save(path)
	return path


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--px', type=int, default=96)
	ap.add_argument('--only', help='comma list of block ids')
	ap.add_argument('-o', '--out', default=str(OUT))
	a = ap.parse_args()
	global MEMBER_SRC
	MEMBER_SRC = R.Source('member', folder=MEMBER)
	vanilla = [s for s in [R._zip_source(R.P.vanilla_jar(), 'vanilla')] if s] if R.P.vanilla_jar() else []
	old = [R._zip_source(DL / j, j) for j in OLD_JARS] + vanilla
	new = [R._zip_source(DL / j, j) for j in NEW_JARS] + vanilla
	ids = [v['id'] for v in json.loads(TAG.read_text())['values']]
	if a.only:
		ids = [i for i in ids if i in a.only.split(',')]
	rows = {}
	for bid in ids:
		for (label, om), (_, nm) in zip(views(bid, False), views(bid, True)):
			tiles = [(render(Column(old), om, a.px), ''), (render(Column(new), nm, a.px), '')]
			for src, m in ((old, om), (new, nm)):
				for st in STAGES:
					c = Column(src, st)
					t = render(c, m, a.px)
					tiles.append((t, f'{len(c.hit)}/{len(c.total)} aged'))
			rows.setdefault(bid in D1, []).append((f'{bid}\n{label}', tiles))
	out = Path(a.out)
	out.mkdir(parents=True, exist_ok=True)
	made = []
	if rows.get(True):
		made.append(sheet(rows[True], a.px, out / 'd1_hose_drain_spout.png',
			'D1: Create 5 clean vs Create 6 clean, member aged sprites on both models'))
	rest = rows.get(False, [])
	for k in range(0, len(rest), 12):
		made.append(sheet(rest[k:k + 12], a.px, out / f'targets_{k // 12 + 1}.png',
			'Pack clean vs newest upstream clean (Create 6.0.10, Create Deco 2.1.3, Design n\' Decor 2.2b), aged on both'))
	for m in made:
		print(m.relative_to(ROOT))
	return 0


if __name__ == '__main__':
	sys.exit(main())
