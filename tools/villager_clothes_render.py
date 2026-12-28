#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""More villager clothing combinations, the Wardrobe chiton, and the Divine recipe ingredient sheet (row temperature
#98, #100, CS-121).

    python3 tools/villager_clothes_render.py [-o DIR] [--scale 5]

Writes villager_clothes.png, chiton.png and divine_ingredients.png under feature_writeup/cold_sweat/cs121/. A render for
review, not a texture (texture_sources.md): it composes existing art only, through villager_armor_render.py (MCA skin
layers, vanilla-style armor layers dyed by base times color) and cs121_mob_render.py (boxes, item icons). Pieces with
their own models (fox hats, frontier cap, wool vest, sun hats, job hats, aprons, belt, flower crowns, winemaker set,
roadrunner boots, emu leggings) are drawn as item icons beside the figure; Cold Sweat goat fur is drawn from its
vanilla-style layers (its own fur models are left out). Dyed Divine is a preview: base layer times the color, the way
robes dye; the in-game look follows the Divine dye mixin (row temperature #100).
"""
import argparse
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import cs121_mob_render as C  # noqa: E402
import villager_armor_render as V  # noqa: E402

LAYER_PATH = {'goat_fur': 'assets/cold_sweat/textures/models/armor/goat_fur_layer_{}.png'}


def layer(mat, slot, color):
	n = V.LAYER[slot]
	if mat in LAYER_PATH:
		img = V.asset_img(LAYER_PATH[mat].format(n))
		return V.tint(img, color) if color is not None else img
	if mat == 'divine' and color is not None:
		return V.tint(V.asset_img(f'assets/minecraft/textures/models/armor/divine_layer_{n}.png'), color)
	return V.armor_layer(mat, n, color)


def chiton_boxes():
	"""Wardrobe Modelprofession as ChitonRenderer draws it with chiton.png: a long body piece and two sleeves."""
	t = V.asset_img('assets/wardrobe/textures/entities/chiton.png')
	return [V.box(-4, 0, -3, 8, 20, 6, 0, 38, t, infl=0.25, order=6),
			V.box(-8, 0, -2, 4, 12, 4, 44, 22, t, infl=0.5, order=6),
			V.box(4, 0, -2, 4, 12, 4, 44, 22, t, infl=0.5, mirror=True, order=6)]


def figure(clothing, armor, s, chiton=False, back=False):
	boxes = V.player_boxes(V.villager_skin(clothing))
	for slot, (mat, col) in armor.items():
		if mat in V.WARDROBE:
			boxes += V.wardrobe_boxes(slot, mat)
		else:
			boxes += V.armor_boxes(slot, layer(mat, slot, col))
	if chiton:
		boxes += chiton_boxes()
	if back:  # turn the figure around: mirror x and z of every box
		for b in boxes:
			b.x, b.z = -(b.x + b.w), -(b.z + b.d)
	canvas = Image.new('RGBA', (int(60 * s), int(60 * s)), (0, 0, 0, 0))
	key = lambda b: (sum(C.to_entity(b.x + b.w / 2, b.y + b.h / 2, b.z + b.d / 2, b)[i] * k
						for i, k in ((0, -1), (1, 0.6), (2, 1))), b.order)
	for b in sorted(boxes, key=key):
		C.draw_box(canvas, b.tex, b, s, canvas.width / 2, canvas.height * 0.7, C.SHADE)
	return canvas.crop(canvas.getbbox())


def icons(ids, px=36):
	return [C.item_icon(i, -1, px) for i in ids]


def sheet(parts, width, out):
	img = Image.new('RGBA', (width, sum(p.height + 6 for p in parts)), (8, 8, 10, 255))
	y = 0
	for p in parts:
		img.alpha_composite(p, (0, y))
		y += p.height + 6
	img.save(out)
	return out


def foot(msg, width):
	n = V.text(msg, (200, 200, 140), 2)
	f = Image.new('RGBA', (width, n.height + 10), (16, 16, 20, 255))
	f.alpha_composite(n, (10, 5))
	return f


def clothes(outdir, s):
	rules = V.read_rules()
	rnd = random.Random(1212)
	roll = lambda slot, robe=False: V.villager_color(rules, slot, robe, [rnd.random() for _ in range(5)])
	col = lambda c: None if c < 0 else c
	L = lambda sl: ('leather', col(roll(sl)))
	W = lambda kind: (kind, None)
	G = ('goat_fur', None)
	P = ('prismarine', None)
	card, row = V.card, V.row

	def cleric(pattern):
		r = [rnd.random() for _ in range(5)]
		r[0] = {'one': 0.1, 'top': 0.5, 'ends': 0.9}[pattern]
		return V.cleric_colors(r)

	cold = [card('Goat fur, full', 'Cold Sweat goat fur 20%/slot', figure('none', {sl: G for sl in ('head', 'chest', 'legs', 'feet')}, s)),
			card('Snowy: covered hood', 'hood icon; set coat, goat legs', figure('none', {'feet': L('feet'), 'chest': W('snowy'),
					'legs': G}, s), icons(['wardrobe:snowy_hood_covered_helmet'])),
			card('Snowy: snow fox hat', 'fox hat icon; set + leather', figure('none', {'feet': W('snowy'), 'chest': W('snowy'),
					'legs': L('legs')}, s), icons(['wardrobe:snow_fox_hat_helmet'])),
			card('Taiga: fox hat', 'fox hat icon; taiga coat', figure('farmer', {'feet': W('taiga'), 'chest': W('taiga'),
					'legs': G}, s), icons(['wardrobe:fox_hat_helmet'])),
			card('Other cold: frontier', 'cap + wool vest icons', figure('none', {'feet': L('feet'), 'legs': L('legs')}, s),
				icons(['alexsmobs:frontier_cap', 'wardrobe:wool_vest_chestplate'])),
			card('Frozen coast', 'leather boots first 75%', figure('none', {'feet': L('feet'), 'chest': G, 'legs': P}, s))]
	hot = [card('Desert: straw hat', 'sun hats 5% each, one', figure('none', {sl: W('desert') for sl in ('chest', 'legs')}, s),
				icons(['vinery:straw_hat'])),
			card('Desert: summer hat', 'hat + roadrunner boots 10%', figure('none', {sl: W('desert') for sl in ('chest', 'legs')}, s),
				icons(['simplehats:summerhat', 'alexsmobs:roadrunner_boots'])),
			card('Savanna: emu leggings', 'emu 10% (dry, tropical)', figure('none', {'feet': W('savanna'), 'chest': W('savanna')}, s),
				icons(['alexsmobs:emu_leggings'])),
			card('Plains: flower crown', '3%, empty head, not cold', figure('none', {}, s),
				icons(['floralench:' + c + '_crown' for c in ('black', 'blue', 'pink', 'red')], 30)),
			card('', '...tulips, white, yellow', figure('none', {'feet': L('feet')}, s),
				icons(['floralench:' + c + '_crown' for c in ('tulips', 'white', 'yellow')], 30)),
			card('Coast: prismarine boots', 'first roll 25%', figure('fisherman', {'feet': P}, s))]
	jobs = [card('Farmer', "farmer's hat 30% / straw 15%", figure('farmer', {'feet': L('feet')}, s),
				icons(['wardrobe:farmers_hat_helmet', 'vinery:straw_hat'])),
			card('Farmer: winemaker', 'apron, legs, boots 10% each', figure('farmer', {}, s),
				icons(['vinery:vinemaker_apron', 'vinery:vinemaker_leggings', 'vinery:vinemaker_boots'])),
			card('Fletcher', "belt icon: texture missing upstream", figure('fletcher', {'feet': L('feet')}, s),
				icons(['wardrobe:fletchers_hat_helmet', 'wardrobe:fletchers_belt'])),
			card('Fisherman', 'plain hat 15%, apron 30%', figure('fisherman', {}, s),
				icons(['wardrobe:hat_helmet', 'wardrobe:fishing_apron'])),
			card('Leatherworker', 'top hat 20%, apron 30%', figure('leatherworker', {'feet': L('feet')}, s),
				icons(['wardrobe:leather_top_hat_helmet', 'wardrobe:leather_apron'])),
			card('Smiths, butcher', 'leather apron 20-30%', figure('armorer', {}, s), icons(['wardrobe:leather_apron'])),
			card('Librarian, cartographer', 'newsboy cap 15% / 25%', figure('librarian', {}, s),
				icons(['wardrobe:newsboy_cap_helmet']))]
	c1, c2, c3, c4 = cleric('one'), cleric('top'), cleric('ends'), cleric('top')
	divine = [card('Cleric: brewing apron', 'apron 15%, before the robe', figure('cleric', {'legs': ('robe', c1['legs']),
					'feet': ('robe', c1['feet'])}, s), icons(['wardrobe:brewing_apron'])),
			card('Divine hood + boots', 'dyed like the robe (5% each)', figure('cleric', {'head': ('divine', c2['head']),
					'chest': ('robe', c2['chest']), 'legs': ('robe', c2['legs']), 'feet': ('divine', c2['feet'])}, s)),
			card('Divine legs', 'ends/middle colors', figure('cleric', {'head': ('robe', c3['head']), 'chest': ('robe', c3['chest']),
					'legs': ('divine', c3['legs']), 'feet': ('robe', c3['feet'])}, s)),
			card('Divine chest (0.5%)', 'rare; dyed', figure('cleric', {'chest': ('divine', c4['chest']), 'legs': ('robe', c4['legs']),
					'feet': ('robe', c4['feet'])}, s)),
			card('Full Divine, dyed', 'one color (preview)', figure('cleric', {sl: ('divine', c1[sl]) for sl in
					('head', 'chest', 'legs', 'feet')}, s)),
			card('Divine, undyed', 'as today', figure('cleric', {sl: ('divine', None) for sl in ('head', 'chest', 'legs', 'feet')}, s))]
	width = 1500
	parts = [row('Cold pool: biome set 60%, goat fur, hats and vest, leather', cold, width),
			row('Hot and coast: sun hats, roadrunner, emu, flower crowns', hot, width),
			row('First job gear (empty or leather slots only)', jobs, width),
			row('Clerics: brewing apron, Divine pieces dyed like robes', divine, width),
			foot('Rates are agent defaults for owner review (MobRules.java). Icons = pieces with their own models; '
				'leather colors are sample rolls.', width)]
	return sheet(parts, width, outdir / 'villager_clothes.png')


def chiton(outdir, s):
	big = s * 1.4
	cards = [V.card('Chiton: front', 'Wardrobe chiton (curio)', figure('none', {}, big, chiton=True)),
			V.card('Chiton: back', 'Modelprofession, chiton.png', figure('none', {}, big, chiton=True, back=True)),
			V.card('Cleric + chiton', 'over MCA cleric clothes', figure('cleric', {}, big, chiton=True)),
			V.card('Item', 'wardrobe:chiton', Image.new('RGBA', (1, 1)), icons(['wardrobe:chiton'], 64))]
	width = sum(c.width + 10 for c in cards) + 10
	parts = [V.row('Wardrobe chiton', cards, width),
			foot('Shoulder straps and skirt; its sleeve area is blank.', width)]
	return sheet(parts, width, outdir / 'chiton.png')


INGREDIENTS = [
	('Robes (base)', ['immersive_armors:robe_helmet', 'immersive_armors:robe_chestplate', 'immersive_armors:robe_leggings',
		'immersive_armors:robe_boots']),
	('Divine today', ['immersive_armors:divine_helmet', 'immersive_armors:divine_chestplate', 'immersive_armors:divine_leggings',
		'immersive_armors:divine_boots']),
	('Owner named', ['minecraft:amethyst_shard', 'create:golden_sheet', 'immersiveengineering:plate_gold', 'minecraft:lapis_lazuli',
		'minecraft:totem_of_undying']),
	('Gold and gems', ['minecraft:gold_ingot', 'minecraft:gold_nugget', 'minecraft:gold_block', 'minecraft:amethyst_block',
		'minecraft:amethyst_cluster', 'minecraft:lapis_block', 'minecraft:emerald', 'minecraft:diamond',
		'minecraft:prismarine_crystals', 'minecraft:quartz']),
	('Vanilla magic', ['minecraft:ender_pearl', 'minecraft:ender_eye', 'minecraft:blaze_powder', 'minecraft:blaze_rod',
		'minecraft:ghast_tear', 'minecraft:glowstone_dust', 'minecraft:experience_bottle', 'minecraft:phantom_membrane',
		'minecraft:echo_shard', 'minecraft:heart_of_the_sea', 'minecraft:nautilus_shell', 'minecraft:dragon_breath',
		'minecraft:nether_star', 'minecraft:shulker_shell', 'minecraft:popped_chorus_fruit', 'minecraft:rabbit_foot',
		'minecraft:glistering_melon_slice', 'minecraft:golden_apple', 'minecraft:enchanted_golden_apple',
		'minecraft:enchanted_book', 'minecraft:book', 'minecraft:white_wool', 'minecraft:string']),
	('Pack magic (vanilla plus)', ['botania:mana_pearl', 'botania:mana_diamond', 'botania:manasteel_ingot', 'botania:pixie_dust',
		'botania:mana_powder', 'botania:life_essence', 'botania:rune_mana', 'botania:rune_water', 'botania:rune_fire',
		'botania:rune_air', 'botania:rune_earth', 'botania:manaweave_cloth',
		'create:experience_nugget', 'create:polished_rose_quartz']),
]


def ingredients(outdir):
	cell = 70
	per_row = 12
	width = per_row * (cell + 6) + 20
	parts = []
	n = 0
	for label, ids in INGREDIENTS:
		got = []
		for i in ids:
			try:
				got.append((i, C.item_icon(i, -1, 48)))
			except BaseException:  # item not in the pack: leave it out of the sheet
				continue
		lines = (len(got) + per_row - 1) // per_row
		r = Image.new('RGBA', (width, 34 + lines * (cell + 22)), (16, 16, 20, 255))
		r.alpha_composite(V.text(label, (180, 200, 255), 3), (10, 2))
		for k, (i, ic) in enumerate(got):
			n += 1
			x, y = 10 + (k % per_row) * (cell + 6), 32 + (k // per_row) * (cell + 22)
			c = Image.new('RGBA', (cell, cell + 18), (30, 30, 36, 255))
			c.alpha_composite(ic, ((cell - 48) // 2, 4))
			c.alpha_composite(V.text(str(n), (255, 255, 255), 2), (3, 2))
			name = i.split(':')[1][:13]
			c.alpha_composite(V.text(name, (170, 170, 190), 1), (3, cell + 4))
			r.alpha_composite(c, (x, y))
		parts.append(r)
	parts.append(foot('Numbered candidates for the Divine recipes (row temperature #100); pick items, then shapes.', width))
	return sheet(parts, width, outdir / 'divine_ingredients.png')


if __name__ == '__main__':
	ap = argparse.ArgumentParser()
	ap.add_argument('-o', default=str(ROOT / 'feature_writeup/cold_sweat/cs121'))
	ap.add_argument('--scale', type=float, default=5)
	a = ap.parse_args()
	out = Path(a.o)
	out.mkdir(parents=True, exist_ok=True)
	print(clothes(out, a.scale))
	print(chiton(out, a.scale))
	print(ingredients(out))
