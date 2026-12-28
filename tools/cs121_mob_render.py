#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""CS-121 review sheet: each humanoid mob drawn isometrically from its own entity texture, beside a 4-row table
(head, chest, legs, feet) of what it wears and what it drops, the dyed leather pieces drawn as items.

    python3 tools/cs121_mob_render.py [-o DIR] [--scale 7]

A render for review, not a texture (texture_sources.md): it only composes existing art (the entity textures, item
sprites and the pack's resource-pack stack, through render_recipe's asset lookup) and writes PNGs under
feature_writeup/cold_sweat/cs121/. Nothing goes into an assets folder. Gear is read from MobRules.java
(HUMANOID_GEAR), so the sheet follows the code.

Boxes use the 1.19.2 model of each mob (villager/trader/witch model, illager model); small model rotations (witch hat
tilt) are ignored, the crossed arms keep their -0.75 rad pitch. Dyed leather follows the game's rule: the base layer
is multiplied by the dye color, the overlay layer is not tinted. The illager and witch models draw no armor layer, so
the gear is shown as items only ("worn, not drawn").
"""
import argparse
import io
import math
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import render_recipe as R  # noqa: E402

MOBRULES = ROOT / 'development/creativeAtmosphere/src/main/java/com/SaintAlfonzo/creativeatmosphere/temperature/MobRules.java'
DEFAULT_LEATHER = 0xA06540
ROBE_DEFAULT = 0xB02E26
SLOTS = ['head', 'chest', 'legs', 'feet']
SLOT_NAMES = {'head': 'Head', 'chest': 'Chest', 'legs': 'Legs', 'feet': 'Feet'}


def tex(path):
	"""Entity or item texture at its real size (no animation crop)."""
	b, _ = R.asset(f'assets/minecraft/textures/{path}.png')
	if b is None:
		sys.exit(f'missing texture {path}')
	return Image.open(io.BytesIO(b)).convert('RGBA')


def ns_tex(ns, path):
	b, _ = R.asset(f'assets/{ns}/textures/{path}.png')
	return Image.open(io.BytesIO(b)).convert('RGBA') if b else None


# ---------------------------------------------------------------- gear from the code

def read_gear():
	src = MOBRULES.read_text()
	region = src[src.index('HUMANOID_GEAR ='):src.index('WITCH_HAT_DROP_CHANCE')]
	gear = {}
	parts = re.split(r'"minecraft:(\w+)", java\.util\.List\.of', region)
	for mob, body in zip(parts[1::2], parts[2::2]):
		slot_of = {'helmet': 'head', 'chestplate': 'chest', 'leggings': 'legs', 'boots': 'feet'}
		items = []
		for m in re.finditer(r'GearPiece\("(\w+)", "([\w:]+)", (-?\w+)\)|robe\("(\w+)", (-?\w+)\)', body):
			if m.group(1):
				sl, it, c = m.group(1), m.group(2), m.group(3)
			else:
				sl, it, c = slot_of[m.group(4)], 'immersive_armors:robe_' + m.group(4), m.group(5)
			items.append((sl, it, int(c, 16) if c.startswith('0x') else int(c)))
		gear[mob] = items
	return gear


# ---------------------------------------------------------------- item icons

def multiply(img, rgb):
	px = img.load()
	for y in range(img.height):
		for x in range(img.width):
			r, g, b, a = px[x, y]
			px[x, y] = (r * rgb[0] // 255, g * rgb[1] // 255, b * rgb[2] // 255, a)
	return img


def item_icon(item, color, px):
	ns, _, name = item.partition(':')
	if item.startswith('minecraft:leather_'):
		base = tex(f'item/{name}')
		col = DEFAULT_LEATHER if color < 0 else color
		multiply(base, ((col >> 16) & 255, (col >> 8) & 255, col & 255))
		base.alpha_composite(tex(f'item/{name}_overlay'))
		return base.resize((px, px), Image.NEAREST)
	if item.startswith('immersive_armors:robe_'):
		# robe: layer0 tinted like leather (undyed = the material color, Immersive Armors ROBE_ARMOR), overlay untinted
		color = ROBE_DEFAULT if color < 0 else color
		base = ns_tex('immersive_armors', f'item/{name}')
		multiply(base, ((color >> 16) & 255, (color >> 8) & 255, color & 255))
		ov = ns_tex('immersive_armors', f'item/{name}_overlay')
		if ov:
			base.alpha_composite(ov)
		return base.resize((px, px), Image.NEAREST)
	if ns == 'creativeatmosphere':  # the source tree, when the installed jar predates the item
		f = ROOT / f'development/creativeAtmosphere/src/main/resources/assets/creativeatmosphere/textures/item/{name}.png'
		if f.is_file():
			return Image.open(f).convert('RGBA').resize((px, px), Image.NEAREST)
	return R.render_item(item, px)


# ---------------------------------------------------------------- iso box renderer

class Box:
	def __init__(self, x, y, z, w, h, d, u, v, infl=0.0, mirror=False, pivot=(0, 0, 0), pitch=0.0, order=0):
		self.x, self.y, self.z, self.w, self.h, self.d = x - infl, y - infl, z - infl, w + 2 * infl, h + 2 * infl, d + 2 * infl
		self.uvw, self.uvh, self.uvd = w, h, d  # texture sizes ignore inflation
		self.u, self.v, self.mirror, self.pivot, self.pitch, self.order = u, v, mirror, pivot, pitch, order


def to_entity(px, py, pz, box):
	"""Model point (y down, front = -z) -> entity frame (ex = entity left, ey up, ef forward), feet at ey 0."""
	if box.pitch:
		cx, cy, cz = box.pivot
		dy, dz = py - cy, pz - cz
		c, s = math.cos(box.pitch), math.sin(box.pitch)
		py, pz = cy + dy * c - dz * s, cz + dy * s + dz * c
	return (px, 24.0 - py, -pz)


def project(p, s):
	ex, ey, ef = p
	return ((ex + ef) * 0.866 * s, (-ey + (ef - ex) * 0.5) * s)


def face_quads(b):
	"""Visible faces (top, front, entity-right side) as (origin3, u_vec3, v_vec3, tex rect (x, y, w, h), flipU)."""
	x0, x1 = b.x, b.x + b.w
	y0, y1 = b.y, b.y + b.h
	z0, z1 = b.z, b.z + b.d
	P = lambda x, y, z: to_entity(x, y, z, b)
	u, v, w, h, d = b.u, b.v, b.uvw, b.uvh, b.uvd
	# the tex rect is flipped horizontally for mirrored boxes (their side faces swap too)
	if not b.mirror:
		front = (P(x0, y0, z0), tuple(a - o for a, o in zip(P(x1, y0, z0), P(x0, y0, z0))),
				tuple(a - o for a, o in zip(P(x0, y1, z0), P(x0, y0, z0))), (u + d, v + d, w, h))
		rside = (P(x0, y0, z1), tuple(a - o for a, o in zip(P(x0, y0, z0), P(x0, y0, z1))),
				tuple(a - o for a, o in zip(P(x0, y1, z1), P(x0, y0, z1))), (u, v + d, d, h))
		top = (P(x0, y0, z1), tuple(a - o for a, o in zip(P(x1, y0, z1), P(x0, y0, z1))),
				tuple(a - o for a, o in zip(P(x0, y0, z0), P(x0, y0, z1))), (u + d, v, w, d))
	else:
		front = (P(x1, y0, z0), tuple(a - o for a, o in zip(P(x0, y0, z0), P(x1, y0, z0))),
				tuple(a - o for a, o in zip(P(x1, y1, z0), P(x1, y0, z0))), (u + d, v + d, w, h))
		# a mirrored box's entity-right face is the texture's left-side region
		rside = (P(x0, y0, z0), tuple(a - o for a, o in zip(P(x0, y0, z1), P(x0, y0, z0))),
				tuple(a - o for a, o in zip(P(x0, y1, z0), P(x0, y0, z0))), (u + d + w, v + d, d, h))
		top = (P(x1, y0, z1), tuple(a - o for a, o in zip(P(x0, y0, z1), P(x1, y0, z1))),
				tuple(a - o for a, o in zip(P(x1, y0, z0), P(x1, y0, z1))), (u + d, v, w, d))
	return [('top', top), ('front', front), ('rside', rside)]


def draw_box(canvas, texture, b, s, ox, oy, shade):
	for name, (o3, uv3, vv3, (tx, ty, tw, th)) in face_quads(b):
		if name == 'top' and False:
			continue
		o = project(o3, s)
		ue = project(tuple(o3[i] + uv3[i] for i in range(3)), s)
		ve = project(tuple(o3[i] + vv3[i] for i in range(3)), s)
		ux, uy = ue[0] - o[0], ue[1] - o[1]
		vx, vy = ve[0] - o[0], ve[1] - o[1]
		det = ux * vy - uy * vx
		if abs(det) < 1e-6:
			continue
		xs = [o[0], o[0] + ux, o[0] + vx, o[0] + ux + vx]
		ys = [o[1], o[1] + uy, o[1] + vy, o[1] + uy + vy]
		for py in range(int(min(ys)) - 1, int(max(ys)) + 2):
			for px in range(int(min(xs)) - 1, int(max(xs)) + 2):
				dx, dy = px + 0.5 - o[0], py + 0.5 - o[1]
				a = (dx * vy - dy * vx) / det
				c = (ux * dy - uy * dx) / det
				if 0 <= a < 1 and 0 <= c < 1:
					sx = min(tw - 1, int(a * tw)) + tx
					sy = min(th - 1, int(c * th)) + ty
					if b.mirror and name != 'rside':
						pass
					r, g, bl, al = texture.getpixel((sx, sy))
					if al < 128:
						continue
					canvas.putpixel((int(px + ox), int(py + oy)), (int(r * shade[name]), int(g * shade[name]), int(bl * shade[name]), 255))


SHADE = {'top': 1.0, 'front': 0.86, 'rside': 0.68}


def biped_boxes(arms_pivot_y, arms_pivot_z):
	b = []
	b.append(Box(-4, -10, -4, 8, 10, 8, 0, 0, order=3))  # head
	b.append(Box(-1, -3, -6, 2, 4, 2, 24, 0, order=4))  # nose (head child at y -2)
	b.append(Box(-4, 0, -3, 8, 12, 6, 16, 20, order=1))  # body
	b.append(Box(-4, 0, -3, 8, 18, 6, 0, 38, infl=0.5, order=2))  # jacket
	piv = (0, arms_pivot_y, arms_pivot_z)
	b.append(Box(-8, -2, -2, 4, 8, 4, 44, 22, pivot=piv, pitch=-0.75, order=5))
	b.append(Box(-4, 2, -2, 8, 4, 4, 40, 38, pivot=piv, pitch=-0.75, order=6))
	b.append(Box(4, -2, -2, 4, 8, 4, 44, 22, mirror=True, pivot=piv, pitch=-0.75, order=5))
	b.append(Box(-2 - 2, 12, -2, 4, 12, 4, 0, 22, order=0))  # right leg at x -2 (box -2..2 around pivot -2)
	b.append(Box(2 - 2, 12, -2, 4, 12, 4, 0, 22, mirror=True, order=0))
	return b


def fix_legs(boxes):
	"""Legs: pivot x -2 / +2, box -2..2 around it -> absolute x -4..0 and 0..4; y pivot 12 -> top at 12."""
	return boxes


def witch_hat():
	return [Box(-5, -10.03, -5, 10, 2, 10, 0, 64, order=6),
			Box(-3.25, -14.03, -3, 7, 4, 7, 0, 76, order=7),
			Box(-1.5, -18.03, -1, 4, 4, 4, 0, 87, order=8),
			Box(0.25, -20.03, 1, 1, 2, 1, 0, 95, infl=0.25, order=9)]


def render_mob(texture, boxes, s):
	canvas = Image.new('RGBA', (int(40 * s * 1.3) * 2, int(36 * s * 1.3) * 2), (0, 0, 0, 0))
	for b in sorted(boxes, key=lambda b: (b.order > 100, sum(to_entity(b.x + b.w / 2, b.y + b.h / 2, b.z + b.d / 2, b)[i] * k
			for i, k in ((0, -1), (1, 0.6), (2, 1))), b.order)):
		draw_box(canvas, texture, b, s, canvas.width / 2, canvas.height * 0.72, SHADE)
	bbox = canvas.getbbox()
	return canvas.crop(bbox) if bbox else canvas


# ---------------------------------------------------------------- sheet

def text(s, color=(235, 235, 235), scale=2):
	w = max(R.text_width(s), 1) + 2
	im = Image.new('RGBA', (w, 12), (0, 0, 0, 0))
	R.draw_text(im, s, 1, 1, color, shadow=True)
	return im.resize((im.width * scale, im.height * scale), Image.NEAREST)


MOBS = [
	('pillager', 'Pillager', 'entity/illager/pillager', 'illager'),
	('vindicator', 'Vindicator', 'entity/illager/vindicator', 'illager'),
	('evoker', 'Evoker', 'entity/illager/evoker', 'illager'),
	('illusioner', 'Illusioner', 'entity/illager/illusioner', 'illager'),
	('witch', 'Witch', 'entity/witch', 'witch'),
	('villager', 'Villager', 'entity/villager/villager', 'villager'),
	('cleric', 'Cleric Villager', 'entity/villager/villager', 'villager'),
	('wandering_trader', 'Wandering Trader', 'entity/wandering_trader', 'villager'),
]


def mob_texture(key, path):
	t = tex(path)
	if key in ('villager', 'cleric'):
		t.alpha_composite(tex('entity/villager/type/snow'))
	if key == 'cleric':
		t.alpha_composite(tex('entity/villager/profession/cleric'))
	return t


def hex_(c):
	return '-' if c < 0 else '#%06X' % c


def build(outdir, scale):
	gear = read_gear()
	# villagers in a cold biome: leather in feet, chest, legs by chance, never a helmet; undyed (MobRules.villagerLeather)
	gear['villager'] = [('feet', 'minecraft:leather_boots', -1), ('chest', 'minecraft:leather_chestplate', -1),
						('legs', 'minecraft:leather_leggings', -1)]
	gear['cleric'] = [('head', 'immersive_armors:robe_helmet', -1), ('chest', 'immersive_armors:robe_chestplate', -1),
						('legs', 'immersive_armors:robe_leggings', -1), ('feet', 'immersive_armors:robe_boots', -1)]
	palette = {'feet': 'dark', 'legs': 'neutral', 'head': 'neutral', 'chest': 'any color'}
	chance = {'villager': 'cold biomes, by chance; slot palettes, 1 in 4 any dye',
			'cleric': 'robes once a cleric, any biome; slot palettes', 'wandering_trader': 'robes, pulls to comfortable',
			'pillager': 'defense offset to vanilla', 'vindicator': 'defense offset to vanilla',
			'evoker': 'defense offset to vanilla', 'illusioner': 'defense offset to vanilla',
			'witch': 'defense offset to vanilla'}
	outdir.mkdir(parents=True, exist_ok=True)
	icon_px = 48
	panels = []
	for key, label, path, model in MOBS:
		t = mob_texture(key, path)
		if model == 'illager':
			boxes = biped_boxes(3, -1)
		elif model == 'witch':
			boxes = biped_boxes(3, -1) + witch_hat()
		else:
			boxes = biped_boxes(3, -1)
		# legs of this model stand at pivot y 12: fix absolute boxes (already y=12 top)
		fig = render_mob(t, boxes, scale)
		worn = {s: (i, c) for s, i, c in gear.get(key, [])}
		rows = []
		for slot in SLOTS:
			it = worn.get(slot)
			row = Image.new('RGBA', (640, icon_px + 12), (32, 32, 36, 255))
			row.alpha_composite(text(SLOT_NAMES[slot]), (10, icon_px // 2 - 6))
			if it:
				item, col = it
				ic = item_icon(item, col, icon_px)
				row.alpha_composite(ic, (110, 6))
				row.alpha_composite(ic, (380, 6))
				short = item.split(':')[1].replace('_', ' ')
				row.alpha_composite(text(short), (170, 6)) if False else None
				row.alpha_composite(text((hex_(col) if col >= 0 else (palette[slot] if key in ('villager', 'cleric') else 'undyed')) if ('leather' in item or 'robe' in item) else '-', (210, 210, 120)), (170, 8))
				dchance = '5%' if 'witch_hat' in item else '8.5%'
				row.alpha_composite(text(dchance, (150, 210, 150)), (480, 8))
				row.alpha_composite(text(short, (170, 170, 170), 1), (170, 34))
				row.alpha_composite(text('drop', (170, 170, 170), 1), (480, 34))
			else:
				row.alpha_composite(text('nothing', (120, 120, 120)), (110, icon_px // 2 - 6))
			rows.append(row)
		head = Image.new('RGBA', (640, 28), (20, 20, 24, 255))
		for x, s in ((10, 'Slot'), (110, 'Worn'), (170, 'Dye'), (380, 'Drops'), (480, 'Chance')):
			head.alpha_composite(text(s, (180, 200, 255)), (x, 6))
		table = Image.new('RGBA', (640, 28 + len(rows) * (icon_px + 12)), (0, 0, 0, 255))
		table.paste(head, (0, 0))
		for i, r in enumerate(rows):
			table.paste(r, (0, 28 + i * (icon_px + 12)))
		note = text(label, (255, 255, 255), 3)
		sub = text(chance.get(key, ''), (170, 170, 190), 2)
		joined = Image.new('RGBA', (max(note.width, sub.width), note.height + sub.height), (0, 0, 0, 0))
		joined.alpha_composite(note, (0, 0))
		joined.alpha_composite(sub, (0, note.height))
		note = joined
		h = max(fig.height + 20, table.height + note.height + 12)
		panel = Image.new('RGBA', (fig.width + 24 + 640 + 20, h), (24, 24, 28, 255))
		panel.alpha_composite(fig, (12, 10 + (h - fig.height - 20) // 2))
		panel.alpha_composite(note, (fig.width + 24, 4))
		panel.paste(table, (fig.width + 24, note.height + 8))
		panel.save(outdir / f'{key}.png')
		panels.append(panel)
	w = max(p.width for p in panels)
	sheet = Image.new('RGBA', (w, sum(p.height + 8 for p in panels)), (10, 10, 12, 255))
	y = 0
	for p in panels:
		sheet.paste(p, (0, y))
		y += p.height + 8
	sheet.save(outdir / 'sheet.png')
	return outdir / 'sheet.png'


if __name__ == '__main__':
	ap = argparse.ArgumentParser()
	ap.add_argument('-o', default=str(ROOT / 'feature_writeup/cold_sweat/cs121'))
	ap.add_argument('--scale', type=float, default=7)
	a = ap.parse_args()
	print(build(Path(a.o), a.scale))
