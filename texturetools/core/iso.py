# SPDX-License-Identifier: GPL-3.0-only
"""
Isometric render of Minecraft block models, for preview sheets only (never a source of pack textures).

Assets are read from folders that hold `assets/` and from jars, nested jar-in-jar included; the first root that
has a file wins. Models follow their parents. Elements with their UVs, face rotation, element rotation, tintindex
and the blockstate's y rotation are honored. The view looks from +x +y +z (top, south face left, east face right).

As in the game, faces turned away are not drawn and a later surface in the same place covers an earlier one (grass
overlay). A face is lit by where it ends up, so every `view` is lit alike (in the game the light stays with the
compass). Vanilla blocks get plains biome colors unless a tint is given (tint False: none). Blocks the game draws by
code get their shape from entity_shapes.py; flat item models show their layers. A model named
framed:<block name> is a FramedBlocks block without a block inside, shaped by the mod's own code (framed_shapes.py);
its sloped faces are lit between the two sides they lean to.

Partly transparent pixels follow the block's draw layer: translucent blends them back to front, cutout draws them
solid and drops the nearly clear ones, solid draws everything. The layer is the part's own `layer`, else the model's
Forge render_type, else the game's list of translucent vanilla blocks, else cutout (a mod can also set it in code,
which cannot be read here).
"""

import io
import json
import math
import re
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image

from . import entity_shapes, framed_shapes

COS45 = math.sqrt(0.5)
SIN30, COS30 = 0.5, math.sqrt(3) / 2
MISSING = np.array([[[248, 0, 248, 255], [0, 0, 0, 255]], [[0, 0, 0, 255], [248, 0, 248, 255]]], dtype=np.float32)
FACE_LIGHT = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "west": 0.6, "east": 0.6}


class Assets:
	"""Read-only lookup of resource paths across folders and jars."""

	def __init__(self, roots):
		self.sources = []  # (kind, object)
		for root in map(Path, roots):
			if root.is_dir() and (root / "assets").is_dir():
				self.sources.append(("dir", root))
			elif root.is_dir():
				for jar in sorted(root.glob("*.jar")):
					self._add_zip(zipfile.ZipFile(jar))
			elif root.is_file():
				self._add_zip(zipfile.ZipFile(root))

	def _add_zip(self, z):
		names = set(z.namelist())
		self.sources.append(("zip", (z, names)))
		for name in sorted(names):
			if name.endswith(".jar"):
				self._add_zip(zipfile.ZipFile(io.BytesIO(z.read(name))))

	def read(self, path):
		for kind, source in self.sources:
			if kind == "dir":
				file = source / path
				if file.is_file():
					return file.read_bytes()
			elif path in source[1]:
				return source[0].read(path)
		raise FileNotFoundError(path)

	def jar_with(self, path):
		"""The file of the first jar root that holds `path`."""
		for kind, source in self.sources:
			if kind == "zip" and path in source[1] and source[0].filename:
				return source[0].filename
		raise FileNotFoundError(path)

	def has_texture(self, ref):
		ns, _, name = ref.rpartition(":")
		try:
			self.read(f"assets/{ns or 'minecraft'}/textures/{name}.png")
		except FileNotFoundError:
			return False
		return True

	def json(self, ref, folder):
		ns, _, name = ref.rpartition(":")
		return json.loads(self.read(f"assets/{ns or 'minecraft'}/{folder}/{name}.json"))

	def texture(self, ref):
		ns, _, name = ref.rpartition(":")
		path = f"assets/{ns or 'minecraft'}/textures/{name}.png"
		image = Image.open(io.BytesIO(self.read(path))).convert("RGBA")
		try:
			animation = json.loads(self.read(path + ".mcmeta")).get("animation")
		except FileNotFoundError:
			animation = None
		if animation is not None:  # first frame; only textures the game animates are cut
			side = min(image.size)
			width, height = animation.get("width"), animation.get("height")
			if width is None and height is None:
				width = height = side
			image = image.crop((0, 0, width or image.width, height or image.height))
		return np.asarray(image, dtype=np.float32)


# lowest alpha (0 to 255) a layer draws, from the game's shaders; translucent blends instead
_CUTOFF = {"solid": 0.0, "cutout": 25.5, "cutout_mipped": 127.5, "cutout_mipped_all": 127.5}
LAYERS = (*_CUTOFF, "translucent")
_TRANSLUCENT = re.compile(r"(minecraft:)?block/(ice|frosted_ice_\d|nether_portal_\w+|\w+_stained_glass(_pane_\w+)?"
						  r"|tinted_glass|slime_block|honey_block|frogspawn|water)")


def _fluid(ref):
	name = ref.removeprefix("minecraft:")
	if name not in ("block/water", "block/lava"):
		return None
	spec = {"texture": f"minecraft:{name}_still", **({"tintindex": 0} if name == "block/water" else {})}
	return [{"from": (0, 0, 0), "to": (16, 14, 16), "faces": {face: spec for face in FACE_LIGHT}}]


def load_model(assets, ref):
	"""(textures, elements, Forge render_type or None) of a block or item model with its parents merged."""
	textures, elements, layer, seen = {}, _fluid(ref), None, set()
	while ref and not ref.startswith("builtin/") and ref not in seen:
		seen.add(ref)
		model = assets.json(ref, "models")
		for key, value in model.get("textures", {}).items():
			textures.setdefault(key, value)
		if elements is None:
			elements = model.get("elements")
		layer = layer or model.get("render_type")
		ref = model.get("parent")
	return textures, elements or [], layer


_PLAINS = {"#91bd59": ("grass_block", "grass", "tall_grass_bottom", "tall_grass_top", "fern", "large_fern_bottom",
					   "large_fern_top", "sugar_cane"),
		   "#77ab2f": ("oak_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "vine"),
		   "#619961": ("spruce_leaves",), "#80a755": ("birch_leaves",), "#208030": ("lily_pad",), "#3f76e4": ("water",),
		   "#e0c71c": ("attached_melon_stem", "attached_pumpkin_stem")}


def stem_color(age):
	return (age * 32, 255 - age * 8, age * 4)


def default_tint(model):
	"""The plains color the game would put on a vanilla model's tinted faces, or None."""
	ns, _, path = model.rpartition(":")
	if ns not in ("", "minecraft") or not path.startswith("block/"):
		return None
	name = path[len("block/"):]
	for stem in ("melon_stem_stage", "pumpkin_stem_stage"):
		if name.startswith(stem):
			return stem_color(int(name[len(stem):]))
	for color, names in _PLAINS.items():
		if name in names:
			return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))
	return None


def _corners(face, a, b):
	x1, y1, z1 = a
	x2, y2, z2 = b
	# top left, top right, bottom left as seen from outside the face
	return {
		"north": ((x2, y2, z1), (x1, y2, z1), (x2, y1, z1)),
		"south": ((x1, y2, z2), (x2, y2, z2), (x1, y1, z2)),
		"west": ((x1, y2, z1), (x1, y2, z2), (x1, y1, z1)),
		"east": ((x2, y2, z2), (x2, y2, z1), (x2, y1, z2)),
		"up": ((x1, y2, z1), (x2, y2, z1), (x1, y2, z2)),
		"down": ((x1, y1, z2), (x2, y1, z2), (x1, y1, z1)),
	}[face]


def _default_uv(face, a, b):
	x1, y1, z1 = a
	x2, y2, z2 = b
	return {
		"north": (16 - x2, 16 - y2, 16 - x1, 16 - y1),
		"south": (x1, 16 - y2, x2, 16 - y1),
		"west": (z1, 16 - y2, z2, 16 - y1),
		"east": (16 - z2, 16 - y2, 16 - z1, 16 - y1),
		"up": (x1, z1, x2, z2),
		"down": (x1, 16 - z2, x2, 16 - z1),
	}[face]


def _rotate(point, axis, angle, origin, rescale=False):
	i, j = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[axis]
	c, s = math.cos(math.radians(angle)), math.sin(math.radians(angle))
	p = [point[k] - origin[k] for k in range(3)]
	p[i], p[j] = p[i] * c - p[j] * s, p[i] * s + p[j] * c
	if rescale and c:
		p[i] /= abs(c)
		p[j] /= abs(c)
	return [p[k] + origin[k] for k in range(3)]


def _turn(point, view):
	"""The whole scene turned clockwise (seen from above) about the first block's center: the camera angle."""
	return _rotate(point, "y", -view, (8, 8, 8)) if view else point


def _project(point, scale, size):
	x, y, z = (point[k] - 8 for k in range(3))
	sx = (x - z) * COS45
	sy = (x + z) * COS45 * SIN30 - y * COS30
	depth = (x + z) * COS45 * COS30 + y * SIN30
	return size[0] / 2 + sx * scale, size[1] / 2 + sy * scale, depth


def _quads(assets, part, view=0):
	"""
	(quads, flat textures) of one part. Quads are dicts with points (top left, top right, bottom left, turned and
	moved into the scene), texture, uv, turn, tint, shade and layer; a flat item model gives its textures instead.
	"""
	ref = part["model"]
	if ref.startswith("framed:"):
		jar = assets.jar_with(framed_shapes.PROBE)
		quads = [{"tint": None, "layer": "cutout", **q} for q in framed_shapes.quads(jar, ref[len("framed:"):])]
		if not quads:
			raise ValueError(f"{ref}: nothing to draw")
		return _place(quads, part, view), None
	coded = entity_shapes.shape(ref, assets.has_texture)
	try:
		textures, elements, layer = load_model(assets, ref)
	except FileNotFoundError:
		if coded is None:  # names such as red_bed have a shape but no model file
			raise
		textures, elements, layer = {}, [], None
	if not elements and "layer0" in textures:
		return [], textures
	tint = part.get("tint")
	tint = default_tint(ref) if tint is None else tint
	if part.get("layer"):
		layer = part["layer"]
		if layer not in LAYERS:
			raise ValueError(f"{ref}: unknown layer {layer} (use {', '.join(LAYERS)})")
	else:
		layer = (layer or "").removeprefix("minecraft:")
		if layer not in LAYERS:  # none given, or a layer a mod added
			layer = "translucent" if _TRANSLUCENT.fullmatch(ref) else "cutout"
	quads = []
	for element in elements:
		a, b = element["from"], element["to"]
		rotation = element.get("rotation")
		for face, spec in element.get("faces", {}).items():
			texture, seen = spec["texture"], set()
			while texture and texture.startswith("#"):  # a key that leads back to itself counts as undefined
				texture = None if texture in seen else (seen.add(texture) or textures.get(texture[1:]))
			points = _corners(face, a, b)
			if rotation:
				points = [_rotate(p, rotation["axis"], rotation["angle"], rotation["origin"], rotation.get("rescale", False))
						  for p in points]
			quads.append({"points": points, "texture": texture, "uv": spec.get("uv") or _default_uv(face, a, b),
						  "turn": spec.get("rotation", 0), "tint": tint if "tintindex" in spec else None,
						  "shade": element.get("shade", True), "layer": layer})
	for quad in entity_shapes.extra_shape(ref) + (coded or [] if not elements else []):
		quads.append({"turn": 0, "tint": None, "shade": True, "layer": "cutout", **quad})
	if not quads:
		raise ValueError(f"{ref}: nothing to draw (no shape in its model, and none known here)")
	return _place(quads, part, view), None


def _place(quads, part, view):
	"""The quads turned by the part's y, moved by its offset and turned for the camera."""
	offset = part.get("offset", (0, 0, 0))

	def place(p):
		if part.get("y"):  # blockstate y is clockwise seen from above
			p = _rotate(p, "y", -part["y"], (8, 8, 8))
		return _turn([p[k] + offset[k] for k in range(3)], view)

	for quad in quads:
		if "vertices" in quad:
			quad["vertices"] = [(place(p), uv) for p, uv in quad["vertices"]]
		else:
			quad["points"] = [place(p) for p in quad["points"]]
	return quads


def _fit(quads, scale, size):
	"""(scale, shift): unchanged while everything fits the tile, else shrunk and centered, so single blocks compare."""
	points = []
	for quad in quads:
		if "vertices" in quad:
			points += [_project(p, 1, (0, 0))[:2] for p, _uv in quad["vertices"]]
			continue
		o, r, b = (np.array(p, dtype=np.float64) for p in quad["points"])
		points += [_project(p, 1, (0, 0))[:2] for p in (o, r, b, r + b - o)]
	if not points:
		return scale, (0, 0)
	xs, ys = zip(*points)
	if (max(map(abs, xs)) * scale <= size[0] / 2) and (max(map(abs, ys)) * scale <= size[1] / 2):
		return scale, (0, 0)
	scale = min(scale, (size[0] - 4) / (max(xs) - min(xs)), (size[1] - 4) / (max(ys) - min(ys)))
	return scale, (-(max(xs) + min(xs)) / 2 * scale, -(max(ys) + min(ys)) / 2 * scale)


def _facing(points):
	"""The compass name of the side a face (top left, top right, bottom left) ends up pointing to, or None."""
	o, r, b = (np.array(p, dtype=np.float64) for p in points)
	normal = np.cross(b - o, r - o)
	if not np.any(np.abs(normal) > 1e-9):
		return None
	axis = int(np.argmax(np.abs(normal)))
	return (("west", "east"), ("down", "up"), ("north", "south"))[axis][int(normal[axis] > 0)]


def _slanted_light(points):
	"""Light of a face at any angle: the sides it leans to, weighted by its normal squared. None if it has no area."""
	p = np.array(points, dtype=np.float64)
	normal = np.cross(p[2] - p[0], p[3] - p[1])  # the diagonals, so a quad pinched to a triangle still has one
	length = float((normal ** 2).sum())
	if length < 1e-9:
		return None
	sides = (("west", "east"), ("down", "up"), ("north", "south"))
	return float(sum(normal[k] ** 2 * FACE_LIGHT[sides[k][int(normal[k] > 0)]] for k in range(3)) / length)


def _flat(out, assets, textures, tint):
	"""An item model without a shape: its layers, scaled up whole-number to fit the tile."""
	layer = 0
	while f"layer{layer}" in textures:
		pixels = assets.texture(textures[f"layer{layer}"])
		if tint and layer == 0:
			pixels = pixels * np.array([*tint, 255], dtype=np.float32) / 255.0
		height, width = pixels.shape[:2]
		factor = max(1, min(out.shape[1] // width, out.shape[0] // height))
		big = np.repeat(np.repeat(pixels, factor, axis=0), factor, axis=1)[:out.shape[0], :out.shape[1]]
		top, left = (out.shape[0] - big.shape[0]) // 2, (out.shape[1] - big.shape[1]) // 2
		window = out[top:top + big.shape[0], left:left + big.shape[1]]
		_over(window, big, big[..., 3] >= 26)
		layer += 1


def _over(window, color, mask):
	"""Blend color (RGBA, 0 to 255) over window where mask is set."""
	if not mask.any():
		return
	top, under = color[mask], window[mask]
	alpha = top[:, 3:] / 255.0
	below = under[:, 3:] / 255.0 * (1 - alpha)
	total = alpha + below
	window[mask] = np.concatenate(
		[(top[:, :3] * alpha + under[:, :3] * below) / np.maximum(total, 1e-6), total * 255.0], axis=1)


def render(assets, parts, scale=10, size=(240, 270), view=0):
	"""
	RGBA image of one tile. `parts` is a list of dicts: model (ref), y (blockstate rotation, degrees), tint (RGB,
	None for the default, False for none), offset (model units, x y z), layer (one of LAYERS, None to look it up).
	Several parts share one depth buffer (a stem beside its fruit, the ground under both). `view` turns the whole
	scene, in degrees. Raises ValueError for a model with nothing to draw.
	"""
	out = np.zeros((size[1], size[0], 4), dtype=np.float32)
	depth = np.full((size[1], size[0]), -np.inf, dtype=np.float32)
	quads = []
	for part in parts:
		found, flat = _quads(assets, part, view)
		quads += found
		if flat:
			_flat(out, assets, flat, part.get("tint"))
	scale, shift = _fit(quads, scale, size)
	fragments = []
	for quad in quads:
		free = "vertices" in quad
		corners = [p for p, _uv in quad["vertices"]] if free else quad["points"]
		if free:
			light = _slanted_light(corners)
		else:
			side = _facing(corners)
			light = None if side is None else FACE_LIGHT[side]
		if light is None:
			continue
		points = [(x + shift[0], y + shift[1], d) for x, y, d in (_project(p, scale, size) for p in corners)]
		light = light if quad["shade"] else 1.0
		color = np.array([light, light, light, 1.0], dtype=np.float32)
		if quad["tint"]:
			color[:3] *= np.array(quad["tint"], dtype=np.float32) / 255.0
		# an undefined texture key shows as the game's missing texture, so a broken model is visible
		texture = assets.texture(quad["texture"]) if quad["texture"] else MISSING
		if free:
			uvs = [uv for _p, uv in quad["vertices"]]
			found = [_triangle(size, [points[i] for i in three], [uvs[i] for i in three], texture, color)
					 for three in ((0, 1, 2), (0, 2, 3))]
		else:
			found = [_raster(size, points, texture, quad["uv"], quad["turn"], color)]
		for fragment in filter(None, found):
			_fragment(fragments, quad["layer"], fragment)
	# opaque pixels first; then translucent ones from far to near, over whatever is behind them
	for area, solid, _clear, texel, d in fragments:
		window = depth[area]
		draw = solid & (d >= window - 1e-4)
		out[area][draw] = texel[draw]
		window[draw] = d[draw]
	blended = [f for f in fragments if f[2] is not None and f[2].any()]
	for area, _solid, clear, texel, d in sorted(blended, key=lambda f: float(f[4][f[2]].mean())):
		_over(out[area], texel, clear & (d >= depth[area] - 1e-4))
	return Image.fromarray(np.clip(out + 0.5, 0, 255).astype(np.uint8), "RGBA")


def _fragment(fragments, layer, fragment):
	"""Sort one face's pixels into solid and see-through ones, as its draw layer treats them."""
	area, inside, texel, d = fragment
	alpha = texel[..., 3]
	if layer == "translucent":
		fragments.append((area, inside & (alpha >= 254.5), inside & (alpha > 0) & (alpha < 254.5), texel, d))
	else:
		solid = inside & (alpha >= _CUTOFF[layer])
		texel[..., 3] = 255
		fragments.append((area, solid, None, texel, d))


def _triangle(size, points, uvs, texture, color):
	"""As _raster, for one triangle (counterclockwise seen from outside) with a UV per corner."""
	(ax, ay, ad), (bx, by, bd), (cx, cy, cd) = points
	ux, uy, vx, vy = cx - ax, cy - ay, bx - ax, by - ay
	det = ux * vy - uy * vx
	if det < 1e-6:  # edge on, turned away or without area
		return None
	x0, x1 = max(int(min(ax, bx, cx)), 0), min(int(max(ax, bx, cx)) + 2, size[0])
	y0, y1 = max(int(min(ay, by, cy)), 0), min(int(max(ay, by, cy)) + 2, size[1])
	if x0 >= x1 or y0 >= y1:
		return None
	gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5 - ax, np.arange(y0, y1) + 0.5 - ay)
	s = (gx * vy - gy * vx) / det  # weight of the third corner
	t = (gy * ux - gx * uy) / det  # weight of the second
	inside = (s >= -1e-9) & (t >= -1e-9) & (s + t <= 1 + 1e-9)
	if not inside.any():
		return None
	u, v = (uvs[0][k] + s * (uvs[2][k] - uvs[0][k]) + t * (uvs[1][k] - uvs[0][k]) for k in range(2))
	height, width = texture.shape[:2]
	tx = np.clip((u * width / 16 + 1e-6).astype(int), 0, width - 1)
	ty = np.clip((v * height / 16 + 1e-6).astype(int), 0, height - 1)
	return (slice(y0, y1), slice(x0, x1)), inside, texture[ty, tx] * color, ad + s * (cd - ad) + t * (bd - ad)


def _raster(size, points, texture, uv, turn, color):
	"""(tile area, pixels inside, their colors, their depths) of one face, or None if it is not seen."""
	(ox, oy, od), (rx, ry, rd), (bx, by, bd) = points
	ux, uy, vx, vy = rx - ox, ry - oy, bx - ox, by - oy
	det = ux * vy - uy * vx
	if det < 1e-6:  # edge on, or turned away
		return None
	xs = (ox, rx, bx, rx + vx)
	ys = (oy, ry, by, ry + vy)
	x0, x1 = max(int(min(xs)), 0), min(int(max(xs)) + 2, size[0])
	y0, y1 = max(int(min(ys)), 0), min(int(max(ys)) + 2, size[1])
	if x0 >= x1 or y0 >= y1:
		return None
	gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5 - ox, np.arange(y0, y1) + 0.5 - oy)
	s = (gx * vy - gy * vx) / det
	t = (gy * ux - gx * uy) / det
	inside = (s >= 0) & (s < 1) & (t >= 0) & (t < 1)
	if not inside.any():
		return None
	fs, ft = {0: (s, t), 90: (t, 1 - s), 180: (1 - s, 1 - t), 270: (1 - t, s)}[turn % 360]
	u = uv[0] + (uv[2] - uv[0]) * fs
	v = uv[1] + (uv[3] - uv[1]) * ft
	height, width = texture.shape[:2]
	tx = np.clip((u * width / 16).astype(int), 0, width - 1)
	ty = np.clip((v * height / 16).astype(int), 0, height - 1)
	return (slice(y0, y1), slice(x0, x1)), inside, texture[ty, tx] * color, od + s * (rd - od) + t * (bd - od)
