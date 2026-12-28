#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Frostbitten Backport listing icon candidates (row creative-split #16): the Frostbitten head drawn isometrically,
looking right, from its own entity texture, framed by vanilla's powder snow frost overlay, on ice and snow block
backgrounds (Minecraft 26.4's new blocks first, then vanilla 1.19.2 ice and snow).

    python3 tools/frostbitten_icon_render.py [-o DIR] [--size 512] [--overlays | --matched | --depth | --pick [--head 22] [--frost STEM] [--blocks 2]]

--matched needs the frost scaled down first (owner's tool, whole factors, no stretching):
    python3 textureswapper/scale_tex.py --down N <overlay_src>/powder_snow_outline.png <overlay_src>/powder_snow_outline_downN.png
for N = 2, 4, 8, with powder_snow_outline.png copied from the 1.19.2 client.

A render for review, not a texture (texture_sources.md): it only composes existing art. The 26.4 textures come from
the first-launch asset cache (frostbittenbackport_assets/pack/, build it first), the vanilla ones from the 1.19.2
client through render_recipe's asset lookup. Output goes to frostbittenbackport_assets/renders/icon/ by default: the
images hold Mojang art, so they stay out of git (row creative-split #17).
"""
import argparse
import io
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import render_recipe as R  # noqa: E402
import cs121_mob_render as M  # noqa: E402

CACHE = ROOT / 'frostbittenbackport_assets/pack/assets/frostbittenbackport/textures'

# (label, source, path): 'fb' = the 26.4 cache, 'mc' = vanilla 1.19.2
BACKGROUNDS = [
	('Snow Bricks (26.4)', 'fb', 'block/snow_bricks'),
	('Packed Ice Bricks (26.4)', 'fb', 'block/packed_ice_bricks'),
	('Chiseled Packed Ice (26.4)', 'fb', 'block/chiseled_packed_ice'),
	('Brittle Ice (26.4)', 'fb', 'block/brittle_ice_0'),
	('Brittle Ice, cracked (26.4)', 'fb', 'block/brittle_ice_3'),
	('Ice', 'mc', 'block/ice'),
	('Packed Ice', 'mc', 'block/packed_ice'),
	('Blue Ice', 'mc', 'block/blue_ice'),
	('Snow Block', 'mc', 'block/snow'),
	('Powder Snow', 'mc', 'block/powder_snow'),
]


# Border-shaped screen overlays installed in the pack, for the overlay comparison (--overlays): (label, jar or 'mc', path)
OVERLAYS = [
	('Powder Snow frost (vanilla)', 'mc', 'misc/powder_snow_outline'),
	('Vignette (vanilla)', 'mc', 'misc/vignette'),
	('Pumpkin blur (vanilla)', 'mc', 'misc/pumpkinblur'),
	('Haze (Cold Sweat)', 'ColdSweat-2.4.5.jar', 'assets/cold_sweat/textures/gui/overlay/haze.png'),
	('Vignette (Numa Revive)', 'numarevive-1.19-1.2-RELEASE.jar', 'assets/numarevive/textures/hud/vignette.png'),
	('Insomnia (Upgrade Aquatic)', 'upgrade_aquatic-1.19.2-5.1.0.jar', 'assets/upgrade_aquatic/textures/gui/overlay/insomnia.png'),
	('Blur (PneumaticCraft)', 'pneumaticcraft-repressurized-1.19.2-4.3.15-52.jar', 'assets/pneumaticcraft/textures/render/blur.png'),
]


def overlay_tex(src, path):
	if src == 'mc':
		return tex('mc', path)
	import zipfile
	with zipfile.ZipFile(ROOT / 'mods' / src) as z:
		return Image.open(io.BytesIO(z.read(path))).convert('RGBA')


def overlay_sheet(outdir, size):
	"""Each overlay at its own resolution (size in the label): alone on gray, then over the head on Snow Bricks."""
	s = size * 0.58 / (16 * 0.866)
	h = head(True, s)
	bg = tex('fb', 'block/snow_bricks')
	cell, pad, label_h = 240, 12, 30
	sheet = Image.new('RGBA', (pad + len(OVERLAYS) * (cell + pad), 36 + 2 * (cell + label_h + pad)), (28, 30, 36, 255))
	sheet.alpha_composite(M.text('Border overlays in the pack: alone (top), on the icon (bottom)', scale=2), (pad, 6))
	for c, (label, src, path) in enumerate(OVERLAYS):
		ov = overlay_tex(src, path)
		x = pad + c * (cell + pad)
		alone = Image.new('RGBA', (cell, cell), (120, 120, 120, 255))
		alone.alpha_composite(ov.resize((cell, cell), Image.NEAREST))
		sheet.alpha_composite(alone, (x, 36))
		im = icon(bg, h, ov, size)
		im.save(outdir / f'overlay_{c + 1}_{path.split("/")[-1][:-4] if path.endswith(".png") else path.split("/")[-1]}.png')
		sheet.alpha_composite(im.resize((cell, cell), Image.NEAREST), (x, 36 + cell + label_h + pad))
		lab = M.text(f'{c + 1} {label}', scale=1)
		sheet.alpha_composite(lab.crop((0, 0, min(lab.width, cell), lab.height)), (x, 36 + cell + 4))
		lab = M.text(f'{ov.width}x{ov.height}', scale=1)
		sheet.alpha_composite(lab, (x, 36 + cell + 16))
	sheet.save(outdir / 'frostbitten_overlay_sheet.png')
	print(f'wrote {outdir.relative_to(ROOT)}/frostbitten_overlay_sheet.png')


SRC = ROOT / 'frostbittenbackport_assets/renders/icon/overlay_src'
GRID_TEXEL = 16  # screen pixels per block and head texel in the matched icons (512 / 16 = a 32-texel icon)


def matched_icon(bg, head_img, overlay, size):
	"""No stretching: the block tiles at GRID_TEXEL per texel, the overlay at a whole factor of the icon size."""
	tile = bg.resize((bg.width * GRID_TEXEL, bg.height * GRID_TEXEL), Image.NEAREST)
	out = Image.new('RGBA', (size, size))
	for y in range(0, size, tile.height):
		for x in range(0, size, tile.width):
			out.alpha_composite(tile, (x, y))
	out.alpha_composite(head_img, ((size - head_img.width) // 2, (size - head_img.height) // 2))
	f = size // overlay.width
	assert f * overlay.width == size, 'overlay size must divide the icon size'
	out.alpha_composite(overlay.resize((size, size), Image.NEAREST))
	return out


def matched_sheet(outdir, size):
	"""Powder Snow frost only, scaled down by textureswapper/scale_tex.py --down 2/4/8 (overlay_src/), against every
	background; blocks and head share one texel size so the rows differ only in the frost resolution."""
	overlays = [('frost 32x32', 'powder_snow_outline_down8'), ('frost 64x64', 'powder_snow_outline_down4'),
				('frost 128x128', 'powder_snow_outline_down2'), ('frost 256x256 (original)', 'powder_snow_outline')]
	ovs = []
	for name, stem in overlays:
		f = SRC / (stem + '.png')
		if not f.is_file():
			sys.exit(f'missing {f.relative_to(ROOT)}: run scale_tex.py --down first (see the docstring)')
		ovs.append((name, stem, Image.open(f).convert('RGBA')))
	h = head(True, GRID_TEXEL)
	cell, pad, label_h = 192, 12, 26
	cols = len(BACKGROUNDS)
	sheet = Image.new('RGBA', (pad + 130 + cols * (cell + pad), 36 + len(ovs) * (cell + label_h + pad)), (28, 30, 36, 255))
	sheet.alpha_composite(M.text('Powder Snow frost at four resolutions; blocks and head on one texel grid', scale=2), (pad, 6))
	for r, (name, stem, ov) in enumerate(ovs):
		y = 36 + r * (cell + label_h + pad)
		sheet.alpha_composite(M.text(name, scale=1), (pad, y + cell // 2))
		for c, (label, src, path) in enumerate(BACKGROUNDS):
			im = matched_icon(tex(src, path), h, ov, size)
			im.save(outdir / f'matched_{path.split("/")[-1]}_{stem.replace("powder_snow_outline", "frost")}.png')
			x = pad + 130 + c * (cell + pad)
			sheet.alpha_composite(im.resize((cell, cell), Image.LANCZOS), (x, y))
			lab = M.text(f'{r + 1}{"abcdefghij"[c]} {label}', scale=1)
			sheet.alpha_composite(lab.crop((0, 0, min(lab.width, cell), lab.height)), (x, y + cell + 4))
	sheet.save(outdir / 'frostbitten_icon_matched_sheet.png')
	print(f'wrote {outdir.relative_to(ROOT)}/frostbitten_icon_matched_sheet.png and {len(ovs) * cols} icons at {size}px')


# --depth: how far the frost reaches in. The frost frame stays 512 px (no rescale); the icon canvas around it changes,
# in steps of one block texel: a smaller canvas cuts the frame's outer edge off, a larger one leaves a band of
# background outside the frost. (label, canvas px)
DEPTHS = [('frost cut 4 texels', 384), ('frost cut 2 texels', 448), ('full frost frame', 512), ('2 texel border', 576)]
DEPTH_BGS = [('Snow Bricks (26.4)', 'fb', 'block/snow_bricks'), ('Packed Ice Bricks (26.4)', 'fb', 'block/packed_ice_bricks')]
DEPTH_HEADS = [20, 24]  # head texel px (blocks stay 16)
DEPTH_FROST = [('frost 32', 'powder_snow_outline_down8'), ('frost 64', 'powder_snow_outline_down4')]


def depth_icon(bg, head_img, overlay, canvas):
	tile = bg.resize((bg.width * GRID_TEXEL, bg.height * GRID_TEXEL), Image.NEAREST)
	out = Image.new('RGBA', (canvas, canvas))
	off = (canvas // 2) % tile.width  # tiles stay centered, like the frame
	for y in range(-tile.height + off, canvas, tile.height):
		for x in range(-tile.width + off, canvas, tile.width):
			out.alpha_composite(tile, (x, y)) if x >= 0 and y >= 0 else out.paste(tile, (x, y), tile)
	out.alpha_composite(head_img, ((canvas - head_img.width) // 2, (canvas - head_img.height) // 2))
	frame = overlay.resize((512, 512), Image.NEAREST)
	d = (canvas - 512) // 2
	out.paste(frame, (d, d), frame) if d < 0 else out.alpha_composite(frame, (d, d))
	return out


def depth_sheet(outdir):
	"""Bigger heads, frost at four depths, frost 32 and 64, on the two 26.4 brick blocks."""
	frosts = [(n, stem, Image.open(SRC / (stem + '.png')).convert('RGBA')) for n, stem in DEPTH_FROST]
	heads = {t: head(True, t) for t in DEPTH_HEADS}
	cols = [(bg, t, fr) for bg in DEPTH_BGS for fr in frosts for t in DEPTH_HEADS]
	cell, pad, label_h, left = 200, 12, 26, 150
	sheet = Image.new('RGBA', (left + pad + len(cols) * (cell + pad), 36 + len(DEPTHS) * (cell + label_h + pad)), (28, 30, 36, 255))
	sheet.alpha_composite(M.text('Bigger head, frost at four depths (blocks 16 px per texel, frame never rescaled)', scale=2), (pad, 6))
	for r, (dname, canvas) in enumerate(DEPTHS):
		y = 36 + r * (cell + label_h + pad)
		sheet.alpha_composite(M.text(f'{dname} ({canvas} px)', scale=1), (pad, y + cell // 2))
		for c, ((label, src, path), t, (fname, stem, ov)) in enumerate(cols):
			im = depth_icon(tex(src, path), heads[t], ov, canvas)
			im.save(outdir / f'depth_{path.split("/")[-1]}_{stem.replace("powder_snow_outline", "frost")}_head{t}_{canvas}.png')
			x = left + pad + c * (cell + pad)
			sheet.alpha_composite(im.resize((cell, cell), Image.LANCZOS), (x, y))
			lab = M.text(f'{r + 1}{"abcdefgh"[c]} {label.split(" (")[0]}, {fname}, head {t}', scale=1)
			sheet.alpha_composite(lab.crop((0, 0, min(lab.width, cell), lab.height)), (x, y + cell + 4))
	sheet.save(outdir / 'frostbitten_icon_depth_sheet.png')
	print(f'wrote {outdir.relative_to(ROOT)}/frostbitten_icon_depth_sheet.png and {len(DEPTHS) * len(cols)} icons')


def pick_sheet(outdir, head_texel, frost_stem, blocks):
	"""One chosen setup on every background: canvas = blocks x 16 texels x GRID_TEXEL px, frost frame 512 px."""
	canvas = blocks * 16 * GRID_TEXEL
	ov = Image.open(SRC / (frost_stem + '.png')).convert('RGBA')
	h = head(True, head_texel)
	cell, pad, label_h = 256, 12, 20
	cols = 5
	rows = (len(BACKGROUNDS) + cols - 1) // cols
	sheet = Image.new('RGBA', (pad + cols * (cell + pad), 36 + rows * (cell + label_h + pad)), (28, 30, 36, 255))
	tag = f'frost{ov.width}'
	sheet.alpha_composite(M.text(f'Powder Snow {tag}, head {head_texel} px per texel, {blocks}x{blocks} blocks ({canvas} px)', scale=2), (pad, 6))
	for i, (label, src, path) in enumerate(BACKGROUNDS):
		im = depth_icon(tex(src, path), h, ov, canvas)
		im.save(outdir / f'pick_{path.split("/")[-1]}_{tag}_head{head_texel}.png')
		x, y = pad + (i % cols) * (cell + pad), 36 + (i // cols) * (cell + label_h + pad)
		sheet.alpha_composite(im.resize((cell, cell), Image.LANCZOS), (x, y))
		sheet.alpha_composite(M.text(f'{i + 1} {label}', scale=1), (x, y + cell + 4))
	name = f'frostbitten_icon_pick_{tag}_head{head_texel}.png'
	sheet.save(outdir / name)
	print(f'wrote {outdir.relative_to(ROOT)}/{name} and {len(BACKGROUNDS)} icons at {canvas}px')


def tex(src, path):
	if src == 'fb':
		f = CACHE / (path + '.png')
		if not f.is_file():
			sys.exit(f'missing {f.relative_to(ROOT)}: build the asset cache first (start the client once, or AssetCache)')
		return Image.open(f).convert('RGBA')
	b, _ = R.asset(f'assets/minecraft/textures/{path}.png')
	if b is None:
		sys.exit(f'missing vanilla texture {path}')
	im = Image.open(io.BytesIO(b)).convert('RGBA')
	return im.crop((0, 0, im.width, im.width)) if im.height > im.width else im  # first animation frame


def head(frost_layer, s):
	"""The Frostbitten head (model y 16..24, entity height 0..8, so it sits on the canvas center): base head, the frost outer layer (0.25 out), the hat layer (0.5 out), face to the right."""
	base = tex('fb', 'entity/frostbitten')
	outer = tex('fb', 'entity/frostbitten_outer_layer')
	canvas = Image.new('RGBA', (int(40 * s), int(40 * s)), (0, 0, 0, 0))
	ox, oy = canvas.width / 2, canvas.height / 2
	parts = [(base, M.Box(-4, 16, -4, 8, 8, 8, 0, 0))]
	if frost_layer:
		parts.append((outer, M.Box(-4, 16, -4, 8, 8, 8, 0, 0, infl=0.25)))
	parts.append((base, M.Box(-4, 16, -4, 8, 8, 8, 32, 0, infl=0.5)))
	for t, b in parts:
		M.draw_box(canvas, t, b, s, ox, oy, M.SHADE)
	return canvas.crop(canvas.getbbox())


def icon(bg, head_img, outline, size):
	out = bg.resize((size, size), Image.NEAREST)
	hx = (size - head_img.width) // 2
	hy = (size - head_img.height) // 2
	out.alpha_composite(head_img, (hx, hy))
	out.alpha_composite(outline.resize((size, size), Image.NEAREST))
	return out


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument('-o', default=str(ROOT / 'frostbittenbackport_assets/renders/icon'))
	ap.add_argument('--size', type=int, default=512)
	ap.add_argument('--overlays', action='store_true', help='compare the border overlays installed in the pack instead')
	ap.add_argument('--matched', action='store_true', help='Powder Snow frost at 32/64/128/256 on one texel grid')
	ap.add_argument('--depth', action='store_true', help='bigger head, frost at four depths (needs the --matched frost files)')
	ap.add_argument('--pick', action='store_true', help='one setup (--head, --frost, --blocks) on every background')
	ap.add_argument('--head', type=int, default=22, help='--pick: head px per texel')
	ap.add_argument('--frost', default='powder_snow_outline_down4', help='--pick: frost file stem in overlay_src/')
	ap.add_argument('--blocks', type=int, default=2, help='--pick: background blocks per side')
	a = ap.parse_args()
	outdir = Path(a.o)
	outdir.mkdir(parents=True, exist_ok=True)
	if a.overlays:
		return overlay_sheet(outdir, a.size)
	if a.pick:
		return pick_sheet(outdir, a.head, a.frost, a.blocks)
	if a.depth:
		return depth_sheet(outdir)
	if a.matched:
		return matched_sheet(outdir, a.size)
	outline = tex('mc', 'misc/powder_snow_outline')
	s = a.size * 0.58 / (16 * 0.866)  # head about 58% of the icon width
	heads = {'frost layer': head(True, s), 'no frost layer': head(False, s)}
	cell, pad, label_h = 192, 12, 26
	cols = len(BACKGROUNDS)
	sheet = Image.new('RGBA', (pad + cols * (cell + pad), pad + len(heads) * (cell + label_h + pad) + 30), (28, 30, 36, 255))
	title = M.text('Frostbitten Backport icon candidates: head looking right, powder snow frost border', scale=2)
	sheet.alpha_composite(title, (pad, 6))
	for r, (hname, himg) in enumerate(heads.items()):
		for c, (label, src, path) in enumerate(BACKGROUNDS):
			im = icon(tex(src, path), himg, outline, a.size)
			slug = path.split('/')[-1]
			im.save(outdir / f'icon_{slug}_{hname.replace(" ", "_")}.png')
			x, y = pad + c * (cell + pad), 30 + pad + r * (cell + label_h + pad)
			sheet.alpha_composite(im.resize((cell, cell), Image.NEAREST), (x, y))
			lab = M.text(f'{c + 1}{"ab"[r]} {label}', scale=1)
			lab = lab.resize((lab.width * 1, lab.height * 1), Image.NEAREST)
			sheet.alpha_composite(lab.crop((0, 0, min(lab.width, cell), lab.height)), (x, y + cell + 4))
		rl = M.text(hname, scale=1)
		sheet.alpha_composite(rl, (pad, 30 + pad + r * (cell + label_h + pad) + cell + 14))
	sheet.save(outdir / 'frostbitten_icon_sheet.png')
	print(f'wrote {outdir.relative_to(ROOT) if outdir.is_relative_to(ROOT) else outdir}/frostbitten_icon_sheet.png and '
		  f'{len(heads) * cols} icons at {a.size}px')


if __name__ == '__main__':
	main()
