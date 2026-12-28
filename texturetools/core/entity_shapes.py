# SPDX-License-Identifier: GPL-3.0-only
"""
Shapes of the vanilla blocks the game draws by code, for the isometric preview (iso.py). Box sizes, sheet positions
and transforms are those of the 1.19.2 block entity renderers; fronts face south, at rest (lids closed, no sway).

Names (after block/): <wood>_sign, <wood>_wall_sign (any namespace with a textures/entity/signs/<wood>.png), chest,
trapped_chest, ender_chest, chest_double, trapped_chest_double, bed and <color>_bed (both halves), banner,
<color>_banner and <color>_wall_banner (no patterns), shulker_box and <color>_shulker_box, skull, skeleton_skull,
wither_skeleton_skull, zombie_head, creeper_head, player_head, dragon_head, conduit; bell_* get their bell body.
"""

import math

import numpy as np

DYES = {"white": 0xF9FFFE, "orange": 0xF9801D, "magenta": 0xC74EBD, "light_blue": 0x3AB3DA, "yellow": 0xFED83D,
		"lime": 0x80C71F, "pink": 0xF38BAA, "gray": 0x474F52, "light_gray": 0x9D9D97, "cyan": 0x169C9C,
		"purple": 0x8932B8, "blue": 0x3C44AA, "brown": 0x835432, "green": 0x5E7C16, "red": 0xB02E26, "black": 0x1D1D21}


def _move(x, y, z):
	m = np.eye(4)
	m[:3, 3] = x, y, z
	return m


def _scale(x, y, z):
	return np.diag([x, y, z, 1.0])


def _turn(axis, degrees):
	i, j = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[axis]
	c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
	m = np.eye(4)
	m[i, i], m[i, j], m[j, i], m[j, j] = c, -s, s, c
	return m


def _box(pose, texture, sheet, at, corner, size, grow=0.0, mirror=False, double=False, **extra):
	"""Quads of one model box (ModelPart.Cube): `at` is its place on the sheet, `corner` and `size` its geometry."""
	u, v = at
	w, h, d = size
	(x, y, z), (x2, y2, z2) = (c - grow for c in corner), (c + s + grow for c, s in zip(corner, size))
	if mirror:
		x, x2 = x2, x
	# corner at (u0, v0), corner at (u1, v0), corner at (u0, v1), then u0 v0 u1 v1
	sides = [
		((x, y, z2), (x2, y, z2), (x, y, z), (u + d, v, u + d + w, v + d)),
		((x, y2, z), (x2, y2, z), (x, y2, z2), (u + d + w, v + d, u + d + 2 * w, v)),
		((x, y, z2), (x, y, z), (x, y2, z2), (u, v + d, u + d, v + d + h)),
		((x, y, z), (x2, y, z), (x, y2, z), (u + d, v + d, u + d + w, v + d + h)),
		((x2, y, z), (x2, y, z2), (x2, y2, z), (u + d + w, v + d, u + 2 * d + w, v + d + h)),
		((x2, y, z2), (x, y, z2), (x2, y2, z2), (u + 2 * d + w, v + d, u + 2 * (d + w), v + d + h))]
	quads = []
	for o, r, b, (u0, v0, u1, v1) in sides:
		o, r, b = ((pose @ np.array([*p, 1.0]))[:3] for p in (o, r, b))
		front = (o, r, b, (u0, v0, u1, v1))
		back = (r, o, r + b - o, (u1, v0, u0, v1))  # the same picture seen from behind
		for o, r, b, (u0, v0, u1, v1) in ([front, back] if double else [back if mirror else front]):
			quads.append({"points": (o, r, b), "texture": texture, **extra, "uv": (
				u0 * 16 / sheet[0], v0 * 16 / sheet[1], u1 * 16 / sheet[0], v1 * 16 / sheet[1])})
	return quads


def _chest(texture, x, width, lock_x, lock_width):
	pose, sheet = np.eye(4), (64, 64)
	return (_box(pose, texture, sheet, (0, 19), (x, 0, 1), (width, 10, 14))
			+ _box(pose, texture, sheet, (0, 0), (x, 9, 1), (width, 5, 14))
			+ _box(pose, texture, sheet, (0, 0), (lock_x, 7, 15), (lock_width, 4, 1)))


def _shift(quads, x, y, z):
	return [dict(q, points=tuple(p + (x, y, z) for p in q["points"])) for q in quads]


def _sign(texture, wall):
	pose = _move(8, 8, 8) @ (_move(0, -5, -7) if wall else np.eye(4)) @ _scale(2 / 3, -2 / 3, -2 / 3)
	board = _box(pose, texture, (64, 32), (0, 0), (-12, -14, -1), (24, 12, 2))
	return board if wall else board + _box(pose, texture, (64, 32), (0, 14), (-1, -2, -1), (2, 14, 2))


def _bed(color):
	texture, sheet, quads = f"minecraft:entity/bed/{color}", (64, 64), []
	# place on the sheet of the mattress; then each leg's place, corner and roll
	for z, mattress, legs in (
			(0, (0, 0), (((50, 6), (0, 6, 0), 90), ((50, 18), (-16, 6, 0), 180))),
			(-16, (0, 22), (((50, 0), (0, 6, -16), 0), ((50, 12), (-16, 6, -16), 270)))):
		pose = _move(0, 9, z) @ _turn("x", 90) @ _move(8, 8, 8) @ _turn("z", 180) @ _move(-8, -8, -8)
		quads += _box(pose, texture, sheet, mattress, (0, 0, 0), (16, 16, 6))
		for at, corner, roll in legs:
			quads += _box(pose @ _turn("z", roll) @ _turn("x", 90), texture, sheet, at, corner, (3, 3, 3))
	return quads


def _banner(color, wall):
	base, sheet = "minecraft:entity/banner_base", (64, 64)
	place = _move(8, -8 / 3, 8) @ _move(0, -5, -7) if wall else _move(8, 8, 8)
	pose = place @ _scale(2 / 3, -2 / 3, -2 / 3)
	quads = [] if wall else _box(pose, base, sheet, (44, 0), (-1, -30, -1), (2, 42, 2))
	quads += _box(pose, base, sheet, (0, 42), (-10, -32, -1), (20, 2, 2))
	flag = pose @ _move(0, -32, 0) @ _turn("x", -0.0125 * 180)
	cloth = ((0, 0), (-10, 0, -2), (20, 40, 1))
	dye = tuple(DYES[color].to_bytes(3, "big"))
	return quads + _box(flag, base, sheet, *cloth) + _box(
		flag, "minecraft:entity/banner/base", sheet, *cloth, tint=dye, layer="translucent")


def _shulker_box(color):
	texture = "minecraft:entity/shulker/shulker" + (f"_{color}" if color else "")
	pose = _move(8, 8, 8) @ _scale(0.9995, -0.9995, -0.9995) @ _move(0, -16, 0) @ _move(0, 24, 0)
	return (_box(pose, texture, (64, 64), (0, 0), (-8, -16, -8), (16, 12, 16), double=True)
			+ _box(pose, texture, (64, 64), (0, 28), (-8, -8, -8), (16, 8, 16), double=True))


_HEADS = {"skeleton_skull": ("skeleton/skeleton", 32), "wither_skeleton_skull": ("skeleton/wither_skeleton", 32),
		  "creeper_head": ("creeper/creeper", 32), "zombie_head": ("zombie/zombie", 64), "player_head": ("steve", 64)}


def _head(name):
	texture, height = _HEADS[name]
	pose = _move(8, 0, 8) @ _scale(-1, -1, 1) @ _turn("y", 180)
	quads = _box(pose, f"minecraft:entity/{texture}", (64, height), (0, 0), (-4, -8, -4), (8, 8, 8))
	if height == 64:  # humanoid sheets have the outer (hat) layer
		quads += _box(pose, f"minecraft:entity/{texture}", (64, 64), (32, 0), (-4, -8, -4), (8, 8, 8), 0.25, double=True)
	return quads


def _dragon_head():
	texture, sheet = "minecraft:entity/enderdragon/dragon", (256, 256)
	head = (_move(8, 0, 8) @ _scale(-1, -1, 1) @ _move(0, -0.374375 * 16, 0) @ _scale(0.75, 0.75, 0.75)
			@ _turn("y", 180))
	quads = []
	for at, corner, size, mirror in (
			((176, 44), (-6, -1, -24), (12, 5, 16), False), ((112, 30), (-8, -8, -10), (16, 16, 16), False),
			((0, 0), (-5, -12, -4), (2, 4, 6), True), ((112, 0), (-5, -3, -22), (2, 2, 4), True),
			((0, 0), (3, -12, -4), (2, 4, 6), False), ((112, 0), (3, -3, -22), (2, 2, 4), False)):
		quads += _box(head, texture, sheet, at, corner, size, mirror=mirror)
	jaw = head @ _move(0, 4, -8) @ _turn("x", math.degrees(0.2))
	return quads + _box(jaw, texture, sheet, (176, 65), (-6, 0, -16), (12, 4, 16))


def _bell_body():
	texture = "minecraft:entity/bell/bell_body"
	return (_box(_move(8, 12, 8), texture, (32, 32), (0, 0), (-3, -6, -3), (6, 7, 6))
			+ _box(np.eye(4), texture, (32, 32), (0, 13), (4, 4, 4), (8, 2, 8)))


def extra_shape(ref):
	"""Quads the game adds by code to a block that also has a model."""
	return _bell_body() if ref.removeprefix("minecraft:") in (
		"block/bell_floor", "block/bell_ceiling", "block/bell_wall", "block/bell_between_walls") else []


def shape(ref, has_texture):
	"""
	Quads for a block (or its item) that has no shape of its own, or None: dicts with points (top left, top right,
	bottom left as seen from outside, model units), texture, uv, and maybe tint and layer.
	"""
	ns, _, path = ref.rpartition(":")
	ns = ns or "minecraft"
	folder, _, name = path.partition("/")
	if folder not in ("block", "item"):
		return None
	if name.endswith("_sign"):
		wall = name.endswith("_wall_sign")
		texture = f"{ns}:entity/signs/{name.removesuffix('_wall_sign' if wall else '_sign')}"
		return _sign(texture, wall) if has_texture(texture) else None
	if ns != "minecraft":
		return None
	chests = {"chest": "normal", "trapped_chest": "trapped", "ender_chest": "ender"}
	if name in chests:
		return _chest(f"minecraft:entity/chest/{chests[name]}", 1, 14, 7, 2)
	if name in ("chest_double", "trapped_chest_double"):
		sheet = f"minecraft:entity/chest/{chests[name.removesuffix('_double')]}"
		return _chest(sheet + "_left", 0, 15, 0, 1) + _shift(_chest(sheet + "_right", 1, 15, 15, 1), -16, 0, 0)
	for suffix, make in (("_wall_banner", lambda c: _banner(c, True)), ("_banner", lambda c: _banner(c, False)),
						 ("_bed", _bed), ("_shulker_box", _shulker_box)):
		if name.endswith(suffix) and name.removesuffix(suffix) in DYES:
			return make(name.removesuffix(suffix))
	if name in _HEADS or name == "skull":
		return _head("skeleton_skull" if name == "skull" else name)
	single = {"banner": lambda: _banner("white", False), "bed": lambda: _bed("white"),
			  "shulker_box": lambda: _shulker_box(None), "dragon_head": _dragon_head,
			  "conduit": lambda: _box(_move(8, 8, 8), "minecraft:entity/conduit/base", (32, 16), (0, 0), (-3, -3, -3), (6, 6, 6))}
	return single[name]() if name in single else None
