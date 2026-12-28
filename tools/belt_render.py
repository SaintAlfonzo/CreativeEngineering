#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Belts in the pack side by side (row temperature #101, CS-180): Wardrobe's fletcher's belt art beside the items in
the Curios belt slot.

    python3 tools/belt_render.py [-o DIR]

Writes belts.png under feature_writeup/cold_sweat/cs121/. A render for review, not a texture (texture_sources.md): item
icons come from the jars' own art through cs121_mob_render.py; the worn-art strip is the jar's worn texture cropped to
its painted area and scaled up. Wardrobe registers no fletcher's belt item, so its card shows the icon art the jar ships.
"""
import argparse
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import cs121_mob_render as C  # noqa: E402
import villager_armor_render as V  # noqa: E402

# (title, item id or None, icon texture path when there is no item, worn texture or None, note)
BELTS = [
	("Fletcher's belt", None, 'assets/wardrobe/textures/items/fletchers_belt_item.png', None,
		'Wardrobe: art only, no item'),
	("Sojourner's Sash", 'botania:travel_belt', None, 'assets/botania/textures/model/belt_travel.png', 'Botania, belt slot'),
	("Globetrotter's Sash", 'botania:super_travel_belt', None, 'assets/botania/textures/model/belt_travel_super.png',
		'Botania, belt slot'),
	("Tectonic Girdle", 'botania:knockback_belt', None, 'assets/botania/textures/model/belt_knockback.png',
		'Botania, belt slot'),
	("Planestrider's Sash", 'botania:speed_up_belt', None, 'assets/botania/textures/model/belt_speed.png',
		'Botania, belt slot'),
	('Quiver', 'nock_enough_arrows:quiver', None, None, 'Nock Enough Arrows, belt slot'),
	('Quiver', None, 'assets/supplementaries/textures/items/quiver_full.png', None, 'Supplementaries (own slot)'),
	('Spyglass', 'minecraft:spyglass', None, None, 'belt slot (Spyglass Improvements)'),
]


def icon(item, path, px=96):
	if item:
		return C.item_icon(item, -1, px)
	return V.asset_img(path).resize((px, px), Image.NEAREST)


def worn(path, width=150):
	t = V.asset_img(path)
	t = t.crop(t.getbbox())
	k = max(1, width // t.width)
	return t.resize((t.width * k, t.height * k), Image.NEAREST)


def build(outdir):
	cards = []
	for title, item, path, worn_path, note in BELTS:
		ic = icon(item, path)
		strip = worn(worn_path) if worn_path else None
		w = max(170, V.text(title).width + 16, V.text(note, scale=1).width + 16)
		h = 30 + ic.height + 10 + (strip.height + 22 if strip else 0) + 20
		c = Image.new('RGBA', (w, h), (30, 30, 36, 255))
		c.alpha_composite(V.text(title, (255, 255, 255)), (8, 4))
		c.alpha_composite(ic, ((w - ic.width) // 2, 30))
		y = 30 + ic.height + 10
		if strip:
			c.alpha_composite(V.text('worn art', (170, 170, 190), 1), (8, y))
			c.alpha_composite(strip, ((w - strip.width) // 2, y + 14))
			y += strip.height + 22
		c.alpha_composite(V.text(note, (170, 170, 190), 1), (8, h - 14))
		cards.append(c)
	width = sum(c.width + 10 for c in cards) + 10
	parts = [V.row('Belts in the pack', cards, width)]
	note = V.text("Fletcher's belt: Wardrobe ships icon art and a model file but registers no item or worn model.",
				(200, 200, 140), 2)
	foot = Image.new('RGBA', (width, note.height + 10), (16, 16, 20, 255))
	foot.alpha_composite(note, (10, 5))
	parts.append(foot)
	sheet = Image.new('RGBA', (width, sum(p.height + 6 for p in parts)), (8, 8, 10, 255))
	y = 0
	for p in parts:
		sheet.alpha_composite(p, (0, y))
		y += p.height + 6
	outdir.mkdir(parents=True, exist_ok=True)
	out = outdir / 'belts.png'
	sheet.save(out)
	return out


if __name__ == '__main__':
	ap = argparse.ArgumentParser()
	ap.add_argument('-o', default=str(ROOT / 'feature_writeup/cold_sweat/cs121'))
	print(build(Path(ap.parse_args().o)))
