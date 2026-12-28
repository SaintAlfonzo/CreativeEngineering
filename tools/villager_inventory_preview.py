#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Headless preview of the MCA villager inventory screen (Creative Compat VillagerInventoryScreen, mob-and-block-tweaks
#11) against both chest textures: vanilla generic_54 and the Engineers GUIs pack's wooden one.

    python3 tools/villager_inventory_preview.py [--scale 3]

Composes the same blits as VillagerInventoryScreen.renderBg (worn-area fill, slot frames, villager box and its line,
label plaques copied from the pack's title plaque) plus the vanilla font, the button from widgets.png and a gray
stand-in for the villager, then checks the layout: the four labels evenly spaced, the slot rows centered on the middle
ones, no parchment in the worn area outside the label plaques, no two parts overlapping, no text over a slot. Slot
positions are read from VillagerInventoryMenu.java; the screen's own constants are mirrored below and must follow the
Java. Writes feature_writeup/renders/villager_inventory/vanilla.png, engineers.png and
engineers_long_name.png. Test renders, not pack textures: nothing is written into an assets folder.
"""
import argparse
import io
import re
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pack_paths as P  # noqa: E402
import render_recipe as R  # noqa: E402

ROOT = P.INSTANCE
OUT = ROOT / 'feature_writeup/renders/villager_inventory'
MENU = ROOT / 'development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/villagers/VillagerInventoryMenu.java'
ENGINEERS = ROOT / 'resourcepacks/Engineers_GUIs_1.18.2_v.01.0.zip'
GENERIC_54 = 'assets/minecraft/textures/gui/container/generic_54.png'
INVENTORY = 'assets/minecraft/textures/gui/container/inventory.png'
EMPTY_ICONS = ['assets/minecraft/textures/item/empty_armor_slot_%s.png' % n for n in ('helmet', 'chestplate', 'leggings', 'boots')]
WIDGETS = 'assets/minecraft/textures/gui/widgets.png'


def menu_constants():
	text = MENU.read_text()
	m = re.search(r'public static final int (WORN_X = .*?);', text)
	vals = {}
	for part in m.group(1).split(','):
		k, v = (s.strip() for s in part.split('='))
		vals[k] = eval(v, {}, dict(vals))  # only ints and earlier names
	return vals


C = menu_constants()
WORN_X, ARMOR_Y, CLOTHES_Y, STORAGE_Y, PLAYER_Y = (C[k] for k in ('WORN_X', 'ARMOR_Y', 'CLOTHES_Y', 'STORAGE_Y', 'PLAYER_Y'))
# mirrored from VillagerInventoryScreen
IMAGE_W, IMAGE_H = 176, PLAYER_Y + 82
SRC_TITLE_Y = 6
PANEL_TOP, PANEL_BOTTOM = 17, STORAGE_Y - 1
FILL_U, FILL_V, FILL_W, FILL_H, EDGE_V, LEFT_W, RIGHT_X = 78, 5, 91, 12, 21, 7, 169
LABEL_X = 8
LABEL_MAX = WORN_X - 2 - LABEL_X - 5
ARMOR_LABEL_Y, CLOTHES_LABEL_Y = ARMOR_Y + 4, CLOTHES_Y + 4
LEVEL_Y = CLOTHES_LABEL_Y + 18
BUTTON_Y, BUTTON_W, BUTTON_H = LEVEL_Y + 11, 110, 20
BUTTON_TEXT_SCALE = 0.75
INV_SLOT_U = INV_SLOT_V = 7
BOX_W, BOX_H = 36, 60
BOX_LEFT = (WORN_X - 1 + 4 * 18 + 2 + RIGHT_X - BOX_W) // 2
BOX_TOP = (ARMOR_Y - 2 + BUTTON_Y + BUTTON_H - BOX_H) // 2
BOX_RIGHT, BOX_BOTTOM = BOX_LEFT + BOX_W, BOX_TOP + BOX_H
BOX_BORDER = (0xB5, 0x87, 0x3E, 255)
INVENTORY_LABEL_Y = PLAYER_Y - 11
TITLE_MAX = IMAGE_W - 8 - LABEL_X - 5
# mirrored from TitlePlaqueLayout
PAD_LEFT, PAD_RIGHT, EDGE, MAX_TILE = 2, 1, 2, 16


def luma(p):
	return (p[0] * 299 + p[1] * 587 + p[2] * 114) // 1000


def is_fill(p):
	if p[3] < 0xC8:
		return False
	r, g, b = p[:3]
	return 0x60 <= luma(p) <= 0xD8 and r >= g >= b and 0x0C <= r - b <= 0x34


def find_plaque(tex, row, x_in):
	"""TitlePlaqueLayout.findPlaques, the plaque covering column x_in: (x0, x1, top, bottom, capW) or None."""
	px = tex.load()
	w, h = tex.size
	x = 0
	while x < w:
		if not is_fill(px[x, row]):
			x += 1
			continue
		x0 = x
		while x < w and is_fill(px[x, row]):
			x += 1
		x1 = x
		if x1 - x0 < 16:
			continue
		cx = (x0 + x1) // 2
		top = bottom = row
		while top > 0 and is_fill(px[cx, top - 1]):
			top -= 1
		while bottom < h - 1 and is_fill(px[cx, bottom + 1]):
			bottom += 1
		if not 6 <= bottom - top + 1 <= 24:
			continue

		def cap(start, d):
			for i in range(8):
				xx = start + d * i
				if not 0 <= xx < w:
					return -1
				if luma(px[xx, (top + bottom) // 2]) < 0x34:
					return i + 1
			return -1
		cw = max(cap(x0 - 1, -1), cap(x1, 1))
		if x0 <= x_in < x1:
			return x0, x1, top, bottom, cw if cw > 0 else 4
	return None


def fits(p, text_x, text_w):
	return text_x - PAD_LEFT >= p[0] and text_x + text_w + PAD_RIGHT <= p[1]


def copy_for(p, src_text_y, text_x, text_y, text_w):
	"""TitlePlaqueLayout.copyFor: blits (dstX, dstY, srcX, srcY, w, h)."""
	x0p, x1p, top, bottom, cap = p
	out = []
	x0, x1 = text_x - PAD_LEFT, text_x + text_w + PAD_RIGHT
	tile_x = x0p + EDGE + 1
	tile_w = min(MAX_TILE, (x1p - EDGE - 1) - tile_x)
	if tile_w <= 0 or x1 - x0 < 2 * EDGE:
		return out
	src_top = max(0, top - 1)
	h = (bottom + 1) - src_top + 1
	dst_top = src_top + text_y - src_text_y
	out.append((x0 - cap, dst_top, x0p - cap, src_top, cap + EDGE, h))
	x = x0 + EDGE
	while x < x1 - EDGE:
		out.append((x, dst_top, tile_x, src_top, min(tile_w, x1 - EDGE - x), h))
		x += tile_w
	out.append((x1 - EDGE, dst_top, x1p - EDGE, src_top, EDGE + cap, h))
	return out


def text_width(s):
	"""Font.width: glyph advances, trailing 1px included."""
	return sum(R.glyph(c)[1] for c in s)


def compose(tex, inv, icons, widgets, title, level_name, level_color):
	img = Image.new('RGBA', (IMAGE_W, IMAGE_H), (0, 0, 0, 0))
	parts = []  # (name, x0, y0, x1, y1) exclusive, for the overlap check

	def blit(dx, dy, u, v, w, h, src=tex):
		img.alpha_composite(src.crop((u, v, u + w, v + h)), (dx, dy))

	blit(0, 0, 0, 0, IMAGE_W, PANEL_TOP)
	for dy in range(PANEL_TOP, PANEL_BOTTOM, FILL_H):
		h = min(FILL_H, PANEL_BOTTOM - dy)
		blit(0, dy, 0, EDGE_V, LEFT_W, h)
		for dx in range(LEFT_W, RIGHT_X, FILL_W):
			blit(dx, dy, FILL_U, FILL_V, min(FILL_W, RIGHT_X - dx), h)
		blit(RIGHT_X, dy, RIGHT_X, EDGE_V, IMAGE_W - RIGHT_X, h)
	worn_only = img.copy()  # the fill before anything is drawn on it, for the plaque check
	blit(0, PANEL_BOTTOM, 0, 17, IMAGE_W, 54)
	blit(0, PANEL_BOTTOM + 54, 0, 126, IMAGE_W, 96)
	# worn slots: the inventory's armor slot (18 px at (7, 7) of inventory.png), the pixel column and row left of and above
	# the first slot closing the frame, the empty-slot icons over them (what Slot#getNoItemIcon draws)
	for i in range(4):
		for row_y, name in ((ARMOR_Y, 'armor'), (CLOTHES_Y, 'clothes')):
			blit(WORN_X + i * 18 - 1, row_y - 1, INV_SLOT_U, INV_SLOT_V, 18, 18, inv)
			img.alpha_composite(icons[i], (WORN_X + i * 18, row_y))
			parts.append((f'{name} slot {i}', WORN_X + i * 18 - 1, row_y - 1, WORN_X + i * 18 + 17, row_y + 17))
		blit(WORN_X + i * 18 - 1, ARMOR_Y - 2, INV_SLOT_U, INV_SLOT_V - 1, 18, 1, inv)
	for row_y in (ARMOR_Y, CLOTHES_Y):
		blit(WORN_X - 2, row_y - 1, INV_SLOT_U - 1, INV_SLOT_V, 1, 18, inv)
	blit(WORN_X - 2, ARMOR_Y - 2, INV_SLOT_U - 1, INV_SLOT_V - 1, 1, 1, inv)
	# villager box: a one pixel gold line, black inside (the temperature marks are not drawn here)
	bx, by, bw, bh = BOX_LEFT, BOX_TOP, BOX_W, BOX_H
	d = ImageDraw.Draw(img)
	d.rectangle((bx, by, bx + bw - 1, by + bh - 1), fill=BOX_BORDER)
	d.rectangle((bx + 1, by + 1, bx + bw - 2, by + bh - 2), fill=(0, 0, 0, 255))
	parts.append(('villager box', bx, by, bx + bw, by + bh))

	plaque = find_plaque(tex, SRC_TITLE_Y + 3, LABEL_X)
	plaque_rects = []

	def plaque_for(text_x, text_y, text_w, name):
		blits = copy_for(plaque, SRC_TITLE_Y, text_x, text_y, text_w)
		for b in blits:
			blit(b[0], b[1], b[2], b[3], b[4], b[5])
		if blits:
			r = (name + ' plaque', blits[0][0], blits[0][1], blits[-1][0] + blits[-1][4], blits[0][1] + blits[0][5])
			plaque_rects.append(r)
			return r

	title_w = min(text_width(title), TITLE_MAX)
	if plaque:
		if not fits(plaque, LABEL_X, title_w):
			plaque_for(LABEL_X, SRC_TITLE_Y, title_w, 'title')
		label_w = min(LABEL_MAX, max(text_width('Armor'), text_width('Clothes')))
		parts.append(plaque_for(LABEL_X, ARMOR_LABEL_Y, label_w, 'armor label'))
		parts.append(plaque_for(LABEL_X, CLOTHES_LABEL_Y, label_w, 'clothes label'))
		parts.append(plaque_for(LABEL_X, LEVEL_Y, text_width(level_name), 'level'))
	# stand-in for the villager (scale 26: about 16 x 51 px), feet 4 above the box bottom
	cx, feet = (BOX_LEFT + BOX_RIGHT) // 2, BOX_BOTTOM - 4
	d.rectangle((cx - 8, feet - 51, cx + 7, feet - 1), fill=(96, 96, 96, 255))
	# button: widgets.png normal state, left and right halves, label centered with shadow
	half = BUTTON_W // 2
	img.alpha_composite(widgets.crop((0, 66, half, 66 + BUTTON_H)), (LABEL_X, BUTTON_Y))
	img.alpha_composite(widgets.crop((200 - half, 66, 200, 66 + BUTTON_H)), (LABEL_X + half, BUTTON_Y))
	parts.append(('armor button', LABEL_X, BUTTON_Y, LABEL_X + BUTTON_W, BUTTON_Y + BUTTON_H))
	msg = 'Armor: when attacked'  # its label is drawn after the scale-up, see overlay_button_text

	texts = []

	def text(s, x, y, color):
		R.draw_text(img, s, x, y, color)
		texts.append((s, x, y, x + text_width(s) - 1, y + 8))

	name = title
	if text_width(name) > TITLE_MAX:
		while text_width(name + '...') > TITLE_MAX:
			name = name[:-1]
		name += '...'
	gray = (0x40, 0x40, 0x40)
	text(name, LABEL_X, SRC_TITLE_Y, gray)
	text('Inventory', 8, INVENTORY_LABEL_Y, gray)
	text('Armor', LABEL_X, ARMOR_LABEL_Y, gray)
	text('Clothes', LABEL_X, CLOTHES_LABEL_Y, gray)
	text(level_name, LABEL_X, LEVEL_Y, level_color)
	return img, worn_only, parts, plaque_rects, texts, plaque, msg


def overlay_button_text(big, msg, scale):
	"""The button label at BUTTON_TEXT_SCALE (smaller when wider than the button), centered, with the font shadow, onto
	the already enlarged image; returns the label's pixel box in gui units (x0, y0, x1, y1)."""
	w = text_width(msg)
	s = min(BUTTON_TEXT_SCALE, (BUTTON_W - 6) / max(1, w))
	layer = Image.new('RGBA', (w + 2, 10), (0, 0, 0, 0))
	R.draw_text(layer, msg, 0, 0, (255, 255, 255), shadow=True)
	size = (max(1, round((w + 2) * s * scale)), max(1, round(10 * s * scale)))
	layer = layer.resize(size, Image.NEAREST)
	cx = LABEL_X + BUTTON_W / 2
	x0 = cx - w * s / 2
	y0 = BUTTON_Y + (BUTTON_H - 8 * s) / 2
	big.alpha_composite(layer, (round(x0 * scale), round(y0 * scale)))
	return x0, y0, x0 + w * s, y0 + 8 * s


def overlaps(a, b):
	return a[1] < b[3] and b[1] < a[3] and a[2] < b[4] and b[2] < a[4]


def check(name, worn_only, parts, texts, plaque):
	problems = []
	rows = [SRC_TITLE_Y, ARMOR_LABEL_Y, CLOTHES_LABEL_Y, LEVEL_Y]
	if len({b - a for a, b in zip(rows, rows[1:])}) != 1:
		problems.append(f'labels not evenly spaced: {rows}')
	if ARMOR_Y + CLOTHES_Y + 16 != ARMOR_LABEL_Y + CLOTHES_LABEL_Y + 8:
		problems.append('the slot rows are not centered between the two middle labels')
	px = worn_only.load()
	stray = [(x, y) for y in range(PANEL_TOP, PANEL_BOTTOM) for x in range(IMAGE_W) if is_fill(px[x, y])]
	if stray:
		problems.append(f'{len(stray)} parchment pixels in the worn-area fill, first {stray[0]}')
	for i, a in enumerate(parts):
		for b in parts[i + 1:]:
			if overlaps(a, b):
				problems.append(f'{a[0]} overlaps {b[0]}')
	slots = [p for p in parts if ' slot ' in p[0] or p[0] in ('villager box', 'armor button')]
	for t in texts:
		for s in slots:
			if overlaps(('text',) + t[1:], s):
				problems.append(f'text "{t[0]}" over {s[0]}')
	print(f'{name}: plaque {plaque}, {len(parts)} parts, ' + ('OK' if not problems else 'PROBLEMS'))
	for p in problems:
		print('  ' + p)
	return not problems


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--scale', type=int, default=3)
	args = ap.parse_args()
	with zipfile.ZipFile(P.vanilla_jar()) as z:
		van = Image.open(io.BytesIO(z.read(GENERIC_54))).convert('RGBA')
		van_inv = Image.open(io.BytesIO(z.read(INVENTORY))).convert('RGBA')
		icons = [Image.open(io.BytesIO(z.read(n))).convert('RGBA') for n in EMPTY_ICONS]
		van_w = Image.open(io.BytesIO(z.read(WIDGETS))).convert('RGBA')
	with zipfile.ZipFile(ENGINEERS) as z:
		eng = Image.open(io.BytesIO(z.read(GENERIC_54))).convert('RGBA')
		eng_inv = Image.open(io.BytesIO(z.read(INVENTORY))).convert('RGBA')
		eng_w = Image.open(io.BytesIO(z.read(WIDGETS))).convert('RGBA')
	OUT.mkdir(parents=True, exist_ok=True)
	ok = True
	comfortable = ('Comfortable', (0x40, 0x40, 0x40))
	for out, tex, inv, widgets, title, level in (
			('vanilla.png', van, van_inv, van_w, 'Farmer', comfortable),
			('engineers.png', eng, eng_inv, eng_w, 'Farmer', comfortable),
			('engineers_long_name.png', eng, eng_inv, eng_w, 'Bartholomew the Cartographer', ('Burning', (0xC0, 0x20, 0x10)))):
		img, worn_only, parts, _, texts, plaque, msg = compose(tex, inv, icons, widgets, title, *level)
		big = img.resize((IMAGE_W * args.scale, IMAGE_H * args.scale), Image.NEAREST)
		box = overlay_button_text(big, msg, args.scale)
		ok &= check(out, worn_only, parts, texts, plaque)
		if not (LABEL_X + 2 <= box[0] and box[2] <= LABEL_X + BUTTON_W - 2 and BUTTON_Y + 2 <= box[1] and box[3] <= BUTTON_Y + BUTTON_H - 2):
			print(f'  button label outside the button: {box}')
			ok = False
		big.save(OUT / out)
	print('wrote', OUT.relative_to(ROOT))
	return 0 if ok else 1


if __name__ == '__main__':
	sys.exit(main())
