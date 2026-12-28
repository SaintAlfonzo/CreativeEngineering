#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Villager spawn armor sheet (rows temperature #95, CS-121): MCA villagers (player model, MCA skin layers) in the
armor they spawn with, by biome and by trade, plus a preview of each cloth piece's color palette.

    python3 tools/villager_armor_render.py [-o DIR] [--scale 6]

A render for review, not a texture (texture_sources.md): it composes existing art only (MCA skin, face, hair and
clothing layers tinted by MCA's own colormaps; vanilla leather and Immersive Armors robe armor layers dyed by the game's
rule: base layer times the dye color, overlay untinted; Wardrobe items as icons) and writes PNGs under
feature_writeup/cold_sweat/cs121/. Box drawing comes from cs121_mob_render.py. Palettes and slot rolls are read from
MobRules.java (villagerColor is ported here) and MobParams.java, so the sheet follows the code.

Limits: Immersive Armors' robe skirt pieces (its own model parts) are left out, only its vanilla-style layers are
drawn. Wardrobe clothes and hats are drawn from their own models (Modelcoat, Modelleggings, Modelboots, Modelsnowy_hood,
Modeltaiga_hat, Modelvillager_hat); Alex's Mobs' sombrero is an icon. Piece counts on the cards are examples.
"""
import argparse
import io
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import cs121_mob_render as C  # noqa: E402
import render_recipe as R  # noqa: E402

MOBRULES = C.MOBRULES
MOBPARAMS = MOBRULES.with_name('MobParams.java')

# vanilla DyeColor texture diffuse colors (what dyeArmor gives for one dye)
DYES = {'white': 0xF9FFFE, 'orange': 0xF9801D, 'magenta': 0xC74EBD, 'light_blue': 0x3AB3DA, 'yellow': 0xFED83D,
		'lime': 0x80C71F, 'pink': 0xF38BAA, 'gray': 0x474F52, 'light_gray': 0x9D9D97, 'cyan': 0x169C9C,
		'purple': 0x8932B8, 'blue': 0x3C44AA, 'brown': 0x835432, 'green': 0x5E7C16, 'red': 0xB02E26, 'black': 0x1D1D21}


def asset_img(path):
	b, _ = R.asset(path)
	if b is None:
		sys.exit(f'missing {path}')
	return Image.open(io.BytesIO(b)).convert('RGBA')


def read_rules():
	src = MOBRULES.read_text()
	share = float(re.search(r'VILLAGER_ANY_SHARE = ([\d.]+)', src).group(1))
	arr = lambda name: [int(t, 16) if t.strip().startswith('0x') else int(t) for t in
						re.search(name + r' = \{([^}]*)\}', src).group(1).split(',')]
	p = MOBPARAMS.read_text()
	num = lambda k: float(re.search(k + r' = ([\d.]+)', p).group(1))
	rolls = {'boots': num('bootsChance'), 'chest': num('chestOnly'), 'legs': num('legsOnly'), 'both': num('chestAndLegs')}
	return share, {'feet': arr('DARK'), 'neutral': arr('NEUTRAL')}, rolls


def hsv(h, s, v):
	import colorsys
	r, g, b = colorsys.hsv_to_rgb(h % 1, s, v)
	return (round(r * 255) << 16) | (round(g * 255) << 8) | round(b * 255)


def mix(a, b, t, bright):
	out = 0
	for sh in (16, 8, 0):
		c = (((a >> sh) & 255) * (1 - t) + ((b >> sh) & 255) * t) * bright
		out |= int(max(0, min(255, round(c)))) << sh
	return out


def cleric_colors(r):
	"""Port of MobRules.clericColors: {head, chest, legs, feet}."""
	a = hsv(r[1], 0.6 + 0.4 * r[2], 0.5 + 0.45 * r[3])
	b = hsv(r[1] + 0.15 + 0.7 * r[4], 0.6 + 0.4 * r[3], 0.5 + 0.45 * r[2])
	if r[0] < 1 / 3:
		return {'head': a, 'chest': a, 'legs': a, 'feet': a}
	if r[0] < 2 / 3:
		return {'head': a, 'chest': a, 'legs': b, 'feet': b}
	return {'head': a, 'chest': b, 'legs': b, 'feet': a}


def villager_color(rules, slot, robe, r):
	"""Port of MobRules.villagerColor (same rolls, same result)."""
	share, pals, _ = rules
	if robe:
		return hsv(r[0], 0.6 + 0.4 * r[1], 0.5 + 0.45 * r[2])
	if slot == 'chest' or r[0] < share:
		return hsv(r[1], r[2], 0.12 + 0.88 * r[3])
	pal = pals['feet'] if slot == 'feet' else pals['neutral']
	i = min(len(pal) - 1, int(r[1] * len(pal)))
	if pal[i] < 0:
		return -1
	j = 1 + min(len(pal) - 2, int(r[2] * (len(pal) - 1)))
	return mix(pal[i], pal[j], r[3] * 0.5, 0.9 + 0.2 * r[4])


# ---------------------------------------------------------------- textures

def tint(img, rgb):
	return C.multiply(img.copy(), ((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255))


def villager_skin(clothing):
	skin_cm = asset_img('assets/mca/textures/colormap/villager_skin.png')
	hair_cm = asset_img('assets/mca/textures/colormap/villager_hair.png')
	sr, sg, sb, _ = skin_cm.getpixel((12, 12))
	hr, hg, hb, _ = hair_cm.getpixel((20, 10))
	t = tint(asset_img('assets/mca/skins/skin/male/0.png'), (sr << 16) | (sg << 8) | sb)
	t.alpha_composite(asset_img('assets/mca/skins/face/normal/male/0.png'))
	t.alpha_composite(asset_img(f'assets/mca/skins/clothing/normal/male/{clothing}/0.png'))
	t.alpha_composite(tint(asset_img('assets/mca/skins/hair/male/0.png'), (hr << 16) | (hg << 8) | hb))
	return t


def armor_layer(material, layer, color):
	ns = 'immersive_armors' if material == 'robe' else 'minecraft'
	base_path = f'assets/minecraft/textures/models/armor/{material}_layer_{layer}'
	base = asset_img(base_path + '.png')
	if color is None and material == 'robe':
		color = C.ROBE_DEFAULT
	if color is not None:
		base = tint(base, color)
	b, _ = R.asset(base_path + '_overlay.png')
	if b:
		base.alpha_composite(Image.open(io.BytesIO(b)).convert('RGBA'))
	return base


# ---------------------------------------------------------------- model

def box(x, y, z, w, h, d, u, v, tex, infl=0.0, mirror=False, order=0):
	b = C.Box(x, y, z, w, h, d, u, v, infl=infl, mirror=mirror, order=order)
	b.tex = tex
	return b


def player_boxes(skin):
	B = []
	for (x, y, z, w, h, d, u, v, ou, ov, oi) in (
			(-4, -8, -4, 8, 8, 8, 0, 0, 32, 0, 0.5),  # head, hat
			(-4, 0, -2, 8, 12, 4, 16, 16, 16, 32, 0.25),  # body, jacket
			(-8, 0, -2, 4, 12, 4, 40, 16, 40, 32, 0.25),  # right arm, sleeve
			(4, 0, -2, 4, 12, 4, 32, 48, 48, 48, 0.25),  # left arm, sleeve
			(-3.9, 12, -2, 4, 12, 4, 0, 16, 0, 32, 0.25),  # right leg, pants
			(-0.1, 12, -2, 4, 12, 4, 16, 48, 0, 48, 0.25)):  # left leg, pants
		B.append(box(x, y, z, w, h, d, u, v, skin, order=0))
		B.append(box(x, y, z, w, h, d, ou, ov, skin, infl=oi, order=1))
	return B


OUTFIT_TEX = {'snowy': 'snow_outfit', 'taiga': 'taiga_outfit', 'jungle': 'jungle_outfit', 'desert': 'desert_outfit',
				'savanna': 'savanna_outfit'}
HAT_TEX = {'snowy': 'snowy_hood_uncovered', 'taiga': 'taiga_hat', 'desert': 'desert_cap'}
WARDROBE = tuple(OUTFIT_TEX)


def wardrobe_hat(kind):
	"""Hats from Wardrobe's Modelsnowy_hood, Modeltaiga_hat, Modelvillager_hat (head part pose comes from the wearer)."""
	t = asset_img(f'assets/wardrobe/textures/entities/{HAT_TEX[kind]}.png')
	if kind == 'snowy':
		return [box(-4, -8, -4, 8, 8, 8, 0, 0, t, infl=0.51, order=8), box(-3.5, -4, -4, 7, 4, 0, 24, 0, t, infl=0.5, order=9),
				box(-4.5, -9, -6.5, 9, 3, 1, 20, 21, t, order=9), box(-4.5, -6, -5, 9, 3, 1, 0, 21, t, order=9),
				box(-5, -9, -6, 10, 2, 3, 0, 16, t, order=9), box(-5, -7, -6, 2, 8, 3, 0, 25, t, order=9),
				box(3, -7, -6, 2, 8, 3, 0, 25, t, order=9)]
	if kind == 'taiga':
		return [box(-4, -8, -4, 8, 8, 8, 0, 18, t, infl=0.51, order=8), box(-4, -8, -4, 8, 8, 8, 0, 2, t, infl=0.75, order=9),
				box(-5, -9, -6, 10, 3, 3, 0, 34, t, order=9), box(-5, -6, -5, 2, 7, 2, 32, 24, t, order=9),
				box(3, -6, -5, 2, 7, 2, 32, 24, t, order=9)]
	brim = C.Box(-8, 34.5, 0, 16, 16, 1, 30, 47, infl=0.75, pivot=(0, 18.5, 24), pitch=-1.5708, order=9)
	brim.tex = t
	return [box(-4, -10, -4, 8, 10, 8, 0, 0, t, infl=0.51, order=8), box(-4, -10, -4, 8, 10, 8, 32, 0, t, infl=0.75, order=9), brim]


def wardrobe_boxes(slot, kind):
	if slot == 'head':
		return wardrobe_hat(kind)
	tex = asset_img(f'assets/wardrobe/textures/entities/{OUTFIT_TEX[kind]}.png')
	if slot == 'chest':
		return [box(-4, 0, -2, 8, 20, 4, 0, 0, tex, infl=0.75, order=6),
				box(-3, -2, 2, 6, 3, 3, 36, 24, tex, order=6),
				box(-6, 1, 3, 12, 17, 1, 36, 30, tex, order=6),
				box(-6, -2, -4, 3, 3, 9, 39, 15, tex, order=7),
				box(3, -2, -4, 3, 3, 9, 39, 15, tex, mirror=True, order=7),
				box(-4, 0, -2, 8, 20, 4, 24, 0, tex, infl=0.5, order=5),
				box(-8, 0, -2, 4, 12, 4, 32, 48, tex, infl=0.5, order=6),
				box(4, 0, -2, 4, 12, 4, 16, 48, tex, infl=0.5, order=6)]
	if slot == 'legs':
		return [box(-3.9, 12, -2, 4, 12, 4, 0, 48, tex, infl=0.5, order=2),
				box(-0.1, 12, -2, 4, 12, 4, 0, 48, tex, infl=0.5, order=2)]
	return [box(-3.9, 12, -2, 4, 12, 4, 48, 48, tex, infl=0.5, order=3),
			box(-0.1, 12, -2, 4, 12, 4, 48, 48, tex, infl=0.5, order=3)]


def armor_boxes(slot, tex):
	if slot == 'head':
		return [box(-4, -8, -4, 8, 8, 8, 0, 0, tex, infl=1.0, order=5)]
	if slot == 'chest':
		return [box(-4, 0, -2, 8, 12, 4, 16, 16, tex, infl=1.0, order=4),
				box(-8, 0, -2, 4, 12, 4, 40, 16, tex, infl=1.0, order=4),
				box(4, 0, -2, 4, 12, 4, 40, 16, tex, infl=1.0, mirror=True, order=4)]
	if slot == 'legs':
		return [box(-4, 0, -2, 8, 12, 4, 16, 16, tex, infl=0.5, order=2),
				box(-3.9, 12, -2, 4, 12, 4, 0, 16, tex, infl=0.5, order=2),
				box(-0.1, 12, -2, 4, 12, 4, 0, 16, tex, infl=0.5, mirror=True, order=2)]
	return [box(-3.9, 12, -2, 4, 12, 4, 0, 16, tex, infl=1.0, order=3),
			box(-0.1, 12, -2, 4, 12, 4, 0, 16, tex, infl=1.0, mirror=True, order=3)]


LAYER = {'head': 1, 'chest': 1, 'feet': 1, 'legs': 2}


def figure(clothing, armor, s):
	"""armor: {slot: (material, color or None)}."""
	boxes = player_boxes(villager_skin(clothing))
	for slot, (mat, col) in armor.items():
		if mat in WARDROBE:
			boxes += wardrobe_boxes(slot, mat)
		else:
			boxes += armor_boxes(slot, armor_layer(mat, LAYER[slot], col))
	canvas = Image.new('RGBA', (int(60 * s), int(60 * s)), (0, 0, 0, 0))
	key = lambda b: (sum(C.to_entity(b.x + b.w / 2, b.y + b.h / 2, b.z + b.d / 2, b)[i] * k
						for i, k in ((0, -1), (1, 0.6), (2, 1))), b.order)
	for b in sorted(boxes, key=key):
		C.draw_box(canvas, b.tex, b, s, canvas.width / 2, canvas.height * 0.7, C.SHADE)
	return canvas.crop(canvas.getbbox())


# ---------------------------------------------------------------- sheet

def text(s, color=(235, 235, 235), scale=2):
	return C.text(s, color, scale)


def leather_icon(piece, color, px=40):
	return C.item_icon(f'minecraft:leather_{piece}', -1 if color is None else color, px)


def card(title, sub, fig, extras=()):
	w = max(fig.width + 24, text(title).width + 16, text(sub, scale=1).width + 16, 150)
	ex_h = 44 if extras else 0
	h = 30 + fig.height + 16 + ex_h + 14
	c = Image.new('RGBA', (w, h), (30, 30, 36, 255))
	c.alpha_composite(text(title, (255, 255, 255)), (8, 4))
	c.alpha_composite(fig, ((w - fig.width) // 2, 30))
	x = 8
	for ic in extras:
		c.alpha_composite(ic, (x, 30 + fig.height + 8))
		x += ic.width + 4
	c.alpha_composite(text(sub, (170, 170, 190), 1), (8, h - 14))
	return c


def row(label, cards, width):
	h = max(c.height for c in cards) + 34
	r = Image.new('RGBA', (width, h), (16, 16, 20, 255))
	r.alpha_composite(text(label, (180, 200, 255), 3), (10, 2))
	x = 10
	for c in cards:
		r.alpha_composite(c, (x, 32))
		x += c.width + 10
	return r


def build(outdir, s):
	import random
	rules = read_rules()
	share, _, rolls = rules
	rnd = random.Random(1211)
	roll = lambda slot, robe=False: villager_color(rules, slot, robe, [rnd.random() for _ in range(5)])
	col = lambda c: None if c < 0 else c

	def leather_set(slots):
		return {sl: ('leather', col(roll(sl))) for sl in slots}

	L = lambda sl: ('leather', col(roll(sl)))
	W = lambda kind: (kind, None)
	P = ('prismarine', None)
	sombrero = [R.render_item('alexsmobs:sombrero', 40)]
	cold = [card('Always cold', 'leather boots 90%', figure('none', {'feet': L('feet'), 'chest': W('snowy'), 'head': W('snowy')}, s)),
			card('Snowy: 4 pieces', 'snowy set + leather', figure('none', {'feet': W('snowy'), 'chest': W('snowy'),
					'legs': L('legs'), 'head': W('snowy')}, s)),
			card('Snowy: 4 pieces', 'another roll', figure('farmer', {'feet': L('feet'), 'chest': W('snowy'),
					'legs': W('snowy'), 'head': W('snowy')}, s)),
			card('Taiga: 2 pieces', 'taiga set', figure('none', {'feet': W('taiga'), 'chest': W('taiga')}, s)),
			card('Taiga: 3 pieces', 'taiga set + leather', figure('none', {'feet': W('taiga'), 'legs': L('legs'),
					'chest': W('taiga')}, s)),
			card('Other cold: 2 pieces', 'leather, palette colors', figure('none', {'feet': L('feet'), 'legs': L('legs')}, s))]
	hot = [card('Desert: 3 pieces', 'desert set', figure('none', {sl: W('desert') for sl in ('feet', 'chest', 'legs')}, s)),
			card('Desert: 3 + sombrero', 'sombrero 5% (custom model, icon)', figure('none', {sl: W('desert') for sl in
					('feet', 'chest', 'legs')}, s), sombrero),
			card('Savanna: 2 pieces', 'savanna set', figure('none', {'feet': W('savanna'), 'legs': W('savanna')}, s)),
			card('Jungle: 3 pieces', 'jungle set', figure('none', {sl: W('jungle') for sl in ('feet', 'chest', 'legs')}, s)),
			card('Ocean nearby', 'prismarine boots 25%', figure('none', {'feet': P}, s)),
			card('Ocean nearby (rare)', 'others 5%, empty slots only', figure('none', {'feet': P, 'chest': P, 'legs': L('legs')}, s))]
	def robe(pattern):
		while True:
			r = [rnd.random() for _ in range(5)]
			want = {'one': 0.1, 'top': 0.5, 'ends': 0.9}[pattern]
			r[0] = want
			cc = cleric_colors(r)
			out = {sl: ('robe', cc[sl]) for sl in cc}
			if pattern == 'top':
				del out['head']
			if pattern == 'ends':
				out['chest'] = ('divine', None)
			return out
	trade = [card('Cleric: one color', 'vibrant robe, any biome', figure('cleric', robe('one'), s)),
			card('Cleric: top / bottom, no hood', 'hood 50%; chest, legs + boots', figure('cleric', robe('top'), s)),
			card('Cleric: Divine chest', 'Divine piece 5% each, undyed', figure('cleric', robe('ends'), s)),
			card('Divine set', 'lv2 robe (review)', figure('cleric', {sl: ('divine', None) for sl in ('head', 'chest', 'legs', 'feet')}, s),
				[C.item_icon(f'immersive_armors:divine_{p}', -1, 32) for p in ('helmet', 'chestplate', 'leggings', 'boots')]),
			card('Given armor', 'iron (any armor draws)', figure('farmer', {sl: ('iron', None) for sl in ('head', 'chest', 'legs', 'feet')}, s))]
	pieces = [('head', 'helmet', 'Helmet: neutral (between and near the palette)', False),
				('chest', 'chestplate', 'Chestplate: any color', False),
				('legs', 'leggings', 'Pants: neutral (between and near the palette)', False),
				('feet', 'boots', 'Boots: dark (between and near the palette)', False),
				('chest', 'chestplate', 'Cleric robe colors: vibrant', True)]
	width = 1240
	parts = [row('Cold biomes: pieces cover the cold, acclimation the rest', cold, width),
			row('Hot biomes and the coast', hot, width),
			row('By trade and other armor', trade, width)]
	for slot, piece, label, is_robe in pieces:
		r = Image.new('RGBA', (width, 84), (16, 16, 20, 255))
		r.alpha_composite(text(label, (180, 200, 255), 2), (10, 4))
		x = 10
		for _ in range(24):
			c = roll(slot, is_robe)
			ic = (C.item_icon(f'immersive_armors:robe_{piece}', c, 40) if is_robe
					else C.item_icon(f'minecraft:leather_{piece}', c, 40))
			cell = Image.new('RGBA', (48, 48), (30, 30, 36, 255))
			cell.alpha_composite(ic, (4, 4))
			r.alpha_composite(cell, (x, 30))
			x += 50
		parts.append(r)
	note = text(f'24 sample rolls per row. Neutral and dark pieces: {share * 100:.0f}% any color, plain leather counts '
				'as a palette entry.', (200, 200, 140), 2)
	foot = Image.new('RGBA', (width, note.height + 10), (16, 16, 20, 255))
	foot.alpha_composite(note, (10, 5))
	parts.append(foot)
	sheet = Image.new('RGBA', (width, sum(p.height + 6 for p in parts)), (8, 8, 10, 255))
	y = 0
	for p in parts:
		sheet.alpha_composite(p, (0, y))
		y += p.height + 6
	outdir.mkdir(parents=True, exist_ok=True)
	out = outdir / 'villager_armor.png'
	sheet.save(out)
	return out


if __name__ == '__main__':
	ap = argparse.ArgumentParser()
	ap.add_argument('-o', default=str(ROOT / 'feature_writeup/cold_sweat/cs121'))
	ap.add_argument('--scale', type=float, default=5)
	a = ap.parse_args()
	print(build(Path(a.o), a.scale))
