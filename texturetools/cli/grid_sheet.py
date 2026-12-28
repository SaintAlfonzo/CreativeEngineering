# SPDX-License-Identifier: GPL-3.0-only
"""
grid_sheet.py: one labeled grid image from textures and block models, for review.

    python3 textureswapper/grid_sheet.py OUT.png --manifest tiles.csv
    python3 textureswapper/grid_sheet.py OUT.png a.png b.png c.png --columns 4

    python3 textureswapper/grid_sheet.py OUT.png a.png --background white

Manifest (CSV with a header): row, label, source, then optionally y, tint, offset, layer, plus, plus_y, plus_tint,
plus_offset, plus_layer, ground, ground_size, view, background.
  row     tiles with the same value share a grid row, in file order
  source  an image path or texture:<namespace>:<path> (upscaled with nearest neighbor to fit the tile), or
          model:<namespace>:<model path> (rendered isometrically)
          model:framed:<block name> is a FramedBlocks block, shaped by the mod's own code (core/framed_shapes.py)
  y       blockstate y rotation in degrees (models)
  tint    #rrggbb for faces that carry a tintindex, stem:<age> for the vanilla stem color, or none; left empty,
          vanilla blocks get their plains color
  offset  "x y z" in model units (16 = one block)
  layer   how partly transparent pixels are drawn: solid, cutout, cutout_mipped or translucent (empty: looked up)
  background  color behind this tile, #rrggbb or a name such as white (empty: --background)
  plus*   a second model in the same tile (an attached stem beside its fruit)
  ground  a block model laid as an isometric floor one block below (minecraft:block/farmland_moist)
  ground_size  blocks along each side of the floor, centered on the first model (default 3)
  view    camera angle: 0, 90, 180 or 270 degrees

Models come from --assets (folders holding assets/, jar folders, or jars and zips; first hit wins). The defaults are
the pack's overrides, its Fancy Crops resource pack, mods/ and the extracted vanilla assets, so run from the instance
root. Nothing here is a pack texture:
the sheet only shows existing art, so it needs no texture_sources row.
"""

import argparse
import csv
import sys
from pathlib import Path

from PIL import Image, ImageColor, ImageDraw, ImageFont

from texturetools.core import iso

DEFAULT_ASSETS = ["kubejs", "resourcepacks/Fancy Crops v1.2.zip", "mods", "DecompiledMods/minecraft"]


def parse_tint(value):
	if not value:
		return None
	if value == "none":
		return False
	if value.startswith("stem:"):
		return iso.stem_color(int(value[5:]))
	return tuple(int(value.lstrip("#")[i:i + 2], 16) for i in (0, 2, 4))


def _part(row, prefix, source):
	offset = row.get(prefix + "offset") or "0 0 0"
	return {"model": source.removeprefix("model:"), "y": float(row.get(prefix + "y") or 0),
			"tint": parse_tint(row.get(prefix + "tint")), "offset": tuple(float(v) for v in offset.split()),
			"layer": row.get(prefix + "layer") or None}


def tile_image(row, assets, scale, size):
	source = row["source"]
	if source.startswith("model:"):
		parts = [_part(row, "", source)]
		if row.get("plus"):
			parts.append(_part(row, "plus_", row["plus"]))
		if row.get("ground"):
			count = int(row.get("ground_size") or 3)
			low = -(count // 2)
			parts += [{"model": row["ground"].removeprefix("model:"), "offset": (16 * x, -16, 16 * z)}
					  for x in range(low, low + count) for z in range(low, low + count)]
		try:
			return iso.render(assets, parts, scale, size, float(row.get("view") or 0))
		except ValueError as error:  # keep the sheet: say so in the tile
			print(f"Warning: {error}", file=sys.stderr)
			tile = Image.new("RGBA", size)
			ImageDraw.Draw(tile).text((8, size[1] // 2), "cannot draw", fill=(255, 120, 120), font=ImageFont.load_default())
			return tile
	if source.startswith("texture:"):
		image = Image.fromarray(assets.texture(source[len("texture:"):]).astype("uint8"), "RGBA")
	else:
		image = Image.open(source).convert("RGBA")
	factor = max(1, min(size[0] // image.width, size[1] // image.height))
	return image.resize((image.width * factor, image.height * factor), Image.NEAREST)


def build_sheet(rows, assets=None, scale=8, size=(200, 220), background=(58, 58, 62)):
	"""The grid image for manifest rows (dicts)."""
	lines = {}
	for row in rows:
		lines.setdefault(row.get("row") or "", []).append(row)
	font = ImageFont.load_default()
	cell_w, cell_h = size[0] + 16, size[1] + 28
	sheet = Image.new("RGB", (cell_w * max(map(len, lines.values())), cell_h * len(lines)), tuple(background))
	draw = ImageDraw.Draw(sheet)
	for y, line in enumerate(lines.values()):
		for x, row in enumerate(line):
			image = tile_image(row, assets, scale, size)
			left, top = x * cell_w, y * cell_h
			behind = ImageColor.getrgb(row["background"])[:3] if row.get("background") else tuple(background)
			draw.rectangle((left, top, left + cell_w - 1, top + cell_h - 1), fill=behind)
			bright = 0.299 * behind[0] + 0.587 * behind[1] + 0.114 * behind[2] > 128
			sheet.paste(image, (left + (cell_w - image.width) // 2, top + (size[1] - image.height) // 2 + 4), image)
			label = row.get("label") or ""
			draw.text((left + (cell_w - draw.textlength(label, font=font)) // 2, top + size[1] + 10), label,
					  fill=(40, 40, 40) if bright else (255, 240, 180), font=font)
	return sheet


def main(argv=None):
	parser = argparse.ArgumentParser(description="Labeled grid of textures and isometric block models.")
	parser.add_argument("output", type=Path)
	parser.add_argument("images", nargs="*", help="images to tile (instead of --manifest)")
	parser.add_argument("--manifest", type=Path, help="CSV of tiles, see the module text")
	parser.add_argument("--columns", type=int, default=4, help="columns for bare images (default 4)")
	parser.add_argument("--assets", nargs="+", default=DEFAULT_ASSETS, help="asset roots, first hit wins")
	parser.add_argument("--scale", type=float, default=8, help="pixels per model unit (default 8)")
	parser.add_argument("--tile", type=int, nargs=2, default=(200, 220), metavar=("W", "H"))
	parser.add_argument("--background", default="#3a3a3e", help="solid color behind every tile, #rrggbb or a name "
						"such as white (default #3a3a3e)")
	args = parser.parse_args(argv)
	try:
		background = ImageColor.getrgb(args.background)[:3]
	except ValueError as error:
		parser.error(str(error))
	if args.manifest:
		with open(args.manifest, newline="", encoding="utf-8") as handle:
			rows = list(csv.DictReader(handle))
	else:
		rows = [{"row": str(i // args.columns), "label": Path(p).stem, "source": p} for i, p in enumerate(args.images)]
	if not rows:
		parser.error("give images or --manifest")
	assets = iso.Assets(args.assets) if any(r["source"].startswith(("model:", "texture:")) for r in rows) else None
	args.output.parent.mkdir(parents=True, exist_ok=True)
	build_sheet(rows, assets, args.scale, tuple(args.tile), background).save(args.output)
	print(f"{len(rows)} tiles -> {args.output}")
	return 0


if __name__ == "__main__":
	sys.exit(main())
