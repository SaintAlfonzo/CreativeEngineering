# SPDX-License-Identifier: GPL-3.0-only
"""Wood kit: one set of block templates recolored into many woods, and whole wood sets recolored by a color rule
(TODO texture-tooling #14).

A spec (JSON) has:
  woods   name -> planks texture (the palette), or {"planks": texture, "rule": rule name} when the planks are recolored
          by a rule first
  blocks  name -> {"template": texture, "passes": [{"region": ..., "options": {...}}], "keep": KEEP}
          or {"copy": "planks"}: the wood's planks as they are (blocks whose model shows the planks)
  rules   name -> {"wood": WOOD, "steps": [STEP, ...]} (optional)
  sets    name -> {"rule": rule name, "source": prefix, "textures": {name: {"keep": KEEP, "as": output name}}} (optional):
          textures of one wood recolored in place; a texture is read from <prefix><name>.png

Each pass is a palette swap (core/swap.py) of the template with that wood's planks; "options" are SwapOptions fields on
top of the legacy defaults (palette_swap.py's own). The first pass covers the whole texture; a later pass replaces only
its region: {"border": n} (pixels within n of the edge) or {"inside": n} (the rest). The pass still ranks the whole
template, so both regions stay on one shade scale.

KEEP names pixels left as drawn, a list of any of:
  {"border": n}              pixels within n of the edge (the bark ring of a log top)
  {"rows": [y0, y1]}         rows y0 to y1, both included
  {"pixels": [[x, y], ...]}
  {"books": true}            a bookshelf's books: x 1..14, y 2..6 and 9..14, HSV value > 0.45
  {"colors_not_in": texture}  colors another texture of the set does not have (a frame or mark drawn over the wood)
In a block the kept pixels still count in the shade ranking; they are put back after the passes.

WOOD says which colors a rule may change (HSV, all keys optional): "hue": [from, to] in degrees, both included, may wrap
past 360; "sat_above", "sat_below", "val_above", "val_below", all exclusive.

STEP, applied in order, each on the rounded 8-bit color of the step before:
  {"blend": {"from": planks, "to": planks, "amount": f, "sat": s}}
                          the change that a Lab mix (f) of "from" toward its own palette swap onto "to", then saturation
                          +s, makes to each color of "from", interpolated by the color's Lab lightness (ends clamped)
  {"hue": degrees}        hue shift, the Lab lightness put back
  {"lab": {"l": d, "ab": k}}  Lab lightness + d (0..100), a and b times k
  {"swap": planks}        plain palette swap of the rule's wood pixels only; must be the only step
A texture path is a file, or "archive.jar!entry".
"""
import colorsys
import io
import json
import zipfile

import numpy as np
from PIL import Image

from texturetools.core.palette import hsv_shift_color
from texturetools.core.swap import SwapOptions, lab_to_rgb, mix, rgb_to_lab, swap_image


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


def _hsv(c):
	return colorsys.rgb_to_hsv(*[v / 255 for v in c[:3]])


def keep_mask(arr, keep, load=None):
	"""Pixels a KEEP list leaves as drawn. load(name) gives the array a "colors_not_in" names."""
	h, w = arr.shape[:2]
	mask = np.zeros((h, w), dtype=bool)
	for item in keep or []:
		(kind, value), = item.items()
		if kind == "border":
			mask |= region_mask(arr.shape, item)
		elif kind == "rows":
			mask[value[0]:value[1] + 1] = True
		elif kind == "pixels":
			for x, y in value:
				mask[y, x] = True
		elif kind == "books":
			for y in (*range(2, 7), *range(9, 15)):
				for x in range(1, 15):
					mask[y, x] |= _hsv(arr[y, x].tolist())[2] > 0.45
		elif kind == "colors_not_in":
			known = {tuple(c) for c in load(value).reshape(-1, 4).tolist()}
			mask |= np.array([[tuple(c) not in known for c in row] for row in arr.tolist()], dtype=bool)
		else:
			raise ValueError("keep must be border, rows, pixels, books or colors_not_in, not {0!r}".format(kind))
	return mask


def is_wood(c, wood):
	"""Whether a rule's WOOD covers the RGBA color c."""
	if c[3] == 0:
		return False
	h, s, v = _hsv(c)
	if "hue" in wood:
		lo, hi = wood["hue"]
		h *= 360
		if not (lo <= h <= hi if lo <= hi else h >= lo or h <= hi):
			return False
	return (s > wood.get("sat_above", -1) and s < wood.get("sat_below", 2)
			and v > wood.get("val_above", -1) and v < wood.get("val_below", 2))


def _lab(c):
	return rgb_to_lab(np.array(c[:3], dtype=np.float64))


def _rgb(lab):
	return tuple(int(round(float(v))) for v in np.clip(lab_to_rgb(np.array(lab)), 0, 255))


def _blend_step(spec):
	src, to = load_texture(spec["from"]), load_texture(spec["to"])
	swapped = swap_image(src, to, SwapOptions.legacy())
	pairs = {}
	for a, b in zip(src.reshape(-1, 4).tolist(), swapped.reshape(-1, 4).tolist()):
		d = hsv_shift_color(tuple(mix(a, b, spec["amount"], "lab"))[:3] + (255,), sat=spec.get("sat", 0.0))
		pairs.setdefault(tuple(a[:3]), []).append(_lab(d) - _lab(a))
	keys = sorted(pairs, key=lambda c: float(_lab(c)[0]))
	light = [float(_lab(c)[0]) for c in keys]
	delta = np.array([np.mean(pairs[c], axis=0) for c in keys])

	def step(c):
		lab = _lab(c)
		return _rgb(lab + [np.interp(lab[0], light, delta[:, i]) for i in range(3)])
	return step


def _hue_step(degrees):
	def step(c):
		lab = _lab(hsv_shift_color(tuple(c) + (255,), hue=degrees))
		lab[0] = _lab(c)[0]
		return _rgb(lab)
	return step


def _lab_step(spec):
	def step(c):
		l, a, b = _lab(c)
		return _rgb([min(100, max(0, l + spec.get("l", 0))), a * spec.get("ab", 1), b * spec.get("ab", 1)])
	return step


class Rule:
	"""A color rule of a spec, ready to apply."""

	def __init__(self, spec):
		self.wood, self.swap, self.steps, self._done = spec["wood"], None, [], {}
		for item in spec["steps"]:
			(kind, value), = item.items()
			if kind == "swap":
				if len(spec["steps"]) > 1:
					raise ValueError("a swap step must be the only step of its rule")
				self.swap = load_texture(value)
			elif kind in ("blend", "hue", "lab"):
				self.steps.append({"blend": _blend_step, "hue": _hue_step, "lab": _lab_step}[kind](value))
			else:
				raise ValueError("a step must be blend, hue, lab or swap, not {0!r}".format(kind))

	def color(self, c):
		"""The (r, g, b) a wood color becomes (rules with a swap have no fixed color map)."""
		c = tuple(c[:3])
		if c not in self._done:
			out = c
			for step in self.steps:
				out = step(out)
			self._done[c] = out
		return self._done[c]

	def apply(self, arr, kept=None):
		out = arr.copy()
		mask = np.array([[is_wood(c, self.wood) for c in row] for row in arr.tolist()], dtype=bool)
		if kept is not None:
			mask &= ~kept
		if self.swap is not None:
			if mask.any():
				only = arr.copy()
				only[~mask, 3] = 0
				out[mask] = swap_image(only, self.swap, SwapOptions.legacy())[mask]
			return out
		for y, x in zip(*np.nonzero(mask)):
			out[y, x, :3] = self.color(arr[y, x].tolist())
		return out


def build(template, planks, passes=None, keep=None):
	out = None
	for p in passes or [{}]:
		done = swap_image(template, planks, SwapOptions.legacy(**p.get("options", {})))
		if out is None:
			out = done
		else:
			mask = region_mask(template.shape, p.get("region"))
			out[mask] = done[mask]
	if keep:
		mask = keep_mask(template, keep)
		out[mask] = template[mask]
	return out


def load_spec(path):
	with open(path, encoding="utf-8") as f:
		spec = json.load(f)
	if not spec.get("woods") or not spec.get("blocks"):
		raise ValueError("a wood kit spec needs woods and blocks")
	rules = spec.get("rules", {})
	for name, d in [*spec["woods"].items(), *spec.get("sets", {}).items()]:
		rule = d.get("rule") if isinstance(d, dict) else None
		if rule and rule not in rules:
			raise ValueError("{0}: no rule named {1!r}".format(name, rule))
	return spec


def load_planks(spec, wood):
	"""A wood's planks, after its rule if it has one."""
	entry = spec["woods"][wood]
	if isinstance(entry, str):
		return load_texture(entry)
	planks = load_texture(entry["planks"])
	return Rule(spec["rules"][entry["rule"]]).apply(planks) if entry.get("rule") else planks


def run(spec, woods=None, blocks=None):
	"""Yields (wood, block, array)."""
	chosen = {b: d for b, d in spec["blocks"].items() if not blocks or b in blocks}
	for b, d in chosen.items():
		if d.get("copy", "planks") != "planks":
			raise ValueError("{0}: copy must be planks, not {1!r}".format(b, d["copy"]))
	templates = {b: load_texture(d["template"]) for b, d in chosen.items() if "copy" not in d}
	for wood in spec["woods"]:
		if woods and wood not in woods:
			continue
		planks = load_planks(spec, wood)
		for block, d in chosen.items():
			yield wood, block, (planks.copy() if "copy" in d
								else build(templates[block], planks, d.get("passes"), d.get("keep")))


def run_sets(spec, sets=None):
	"""Yields (set, output name, array)."""
	for name, d in spec.get("sets", {}).items():
		if sets and name not in sets:
			continue
		rule = Rule(spec["rules"][d["rule"]])

		def load(texture, prefix=d["source"]):
			return load_texture(prefix + texture + ".png")
		for texture, options in d["textures"].items():
			arr = load(texture)
			yield name, options.get("as", texture), rule.apply(arr, keep_mask(arr, options.get("keep"), load))
