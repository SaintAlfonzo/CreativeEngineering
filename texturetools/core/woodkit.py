# SPDX-License-Identifier: GPL-3.0-only
"""Wood kit: one set of block templates recolored into many woods (TODO texture-tooling #14).

A spec (JSON) has:
  woods   name -> planks texture (the palette)
  blocks  name -> {"template": texture, "passes": [{"region": ..., "options": {...}}]}
Each pass is a palette swap (core/swap.py) of the template with that wood's planks; "options" are SwapOptions fields on
top of the legacy defaults (palette_swap.py's own). The first pass covers the whole texture; a later pass replaces only
its region: {"border": n} (pixels within n of the edge) or {"inside": n} (the rest). The pass still ranks the whole
template, so both regions stay on one shade scale.
A texture path is a file, or "archive.jar!entry".
"""
import io
import json
import zipfile

import numpy as np
from PIL import Image

from texturetools.core.swap import SwapOptions, swap_image


def load_texture(path):
	"""RGBA uint8 array; an animated strip gives its first frame."""
	if "!" in path:
		archive, entry = path.split("!", 1)
		with zipfile.ZipFile(archive) as z:
			im = Image.open(io.BytesIO(z.read(entry))).convert("RGBA")
	else:
		im = Image.open(path).convert("RGBA")
	return np.array(im.crop((0, 0, im.width, min(im.height, im.width))), dtype=np.uint8)


def region_mask(shape, region):
	h, w = shape[:2]
	if not region:
		return np.ones((h, w), dtype=bool)
	(kind, n), = region.items()
	if kind not in ("border", "inside"):
		raise ValueError("region must be border or inside, not {0!r}".format(kind))
	border = np.ones((h, w), dtype=bool)
	border[n:h - n, n:w - n] = False
	return border if kind == "border" else ~border


def build(template, planks, passes=None):
	out = None
	for p in passes or [{}]:
		done = swap_image(template, planks, SwapOptions.legacy(**p.get("options", {})))
		if out is None:
			out = done
		else:
			mask = region_mask(template.shape, p.get("region"))
			out[mask] = done[mask]
	return out


def load_spec(path):
	with open(path, encoding="utf-8") as f:
		spec = json.load(f)
	if not spec.get("woods") or not spec.get("blocks"):
		raise ValueError("a wood kit spec needs woods and blocks")
	return spec


def run(spec, woods=None, blocks=None):
	"""Yields (wood, block, array)."""
	templates = {b: load_texture(d["template"]) for b, d in spec["blocks"].items() if not blocks or b in blocks}
	for wood, path in spec["woods"].items():
		if woods and wood not in woods:
			continue
		planks = load_texture(path)
		for block, template in templates.items():
			yield wood, block, build(template, planks, spec["blocks"][block].get("passes"))
