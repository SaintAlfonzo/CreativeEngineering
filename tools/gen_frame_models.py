#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Blockstates, models and item icons of Creative Frames (plan_creative_frames.md step 4, CF9, CF47).

Written to development/creativeFrames/src/main/resources/assets/creativeframes/: a blockstate and an item model for each
block of the mod, the frames and the metal behind them, the framed wood icon of each copycat item (models/item/icon/) and
icons.json, the list client/FrameModels.java puts in place of the other mods' icons. Also the one model override in
kubejs/assets/ that turns every empty copycat from zinc into framed wood. An icon takes the other mod's model as parent
and names another texture, so nothing of theirs is copied; the texture keys are read from the jars in mods/.

Usage: gen_frame_models.py            write
       gen_frame_models.py --check    FAIL when a file differs, a state has no model, or a parent or texture is missing
"""
import io
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "development/creativeFrames/src/main/resources"
OUT = RES / "assets/creativeframes"
BASE = ROOT / "kubejs/assets/create/models/block/copycat_base/block.json"
TABLE = RES / "creativeframes/blocks.json"
JARS = ("copycats-*.jar", "create-1.19.2-*.jar", "FramedBlocks-*.jar", "Steam_Rails-*.jar", "DramaticDoors-*.jar")
ZINC = {"create:block/copycat_base", "copycats:block/large_cogwheel"}
WOOD = "framedblocks:block/framed_block"
CUTOUT = "minecraft:cutout"

METALS = {m: f"{m}_iron" if m in ("exposed", "weathered", "rusted") else m
		  for m in ("exposed", "weathered", "rusted", "gold", "silver", "lead", "tooth", "netherite")}
BUTTONS = ("iron", "gold", "exposed_copper", "weathered_copper", "oxidized_copper")

# Empty they are drawn as the FramedBlocks block (CF26), so they take its icon
FRAMED_ICONS = {"slab": "slab", "flat_pane": "horizontal_pane", "pane": "pane", "board": "floor_board", "stairs": "stairs",
				"vertical_stairs": "vertical_stairs", "slope": "slope", "wooden_button": "button", "trapdoor": "trapdoor",
				"door": "door"}
# No model file gives framed wood in these shapes: the icon is the placed block in this state
PLACED_ICONS = {"copycats:copycat_slope_layer": {"facing": "south", "layers": "2"}, "copycats:copycat_large_cogwheel": {"axis": "y"}}
# Made in client/FrameModels.java from a state of the framed slope
CODE_ICONS = {"copycats:copycat_vertical_slope"}
HEADSTOCKS = ("", "_buffer", "_link_and_pin", "_link_and_pin_linkless", "_knuckle_coupler", "_split_knuckle_coupler", "_screwlink_coupler")


class Jars:
	def __init__(self):
		self.zips = []
		for pattern in JARS:
			self.zips += [zipfile.ZipFile(p) for p in sorted((ROOT / "mods").glob(pattern))]
		libraries = ROOT.parents[1] / "libraries/net/minecraft/client"
		self.zips += [zipfile.ZipFile(p) for p in sorted(libraries.glob("1.19.2-*/client-*-extra.jar"))[-1:]]

	def read(self, path):
		for folder in (RES, ROOT / "kubejs"):
			if (folder / path).is_file():
				return (folder / path).read_bytes()
		for z in self.zips:
			if path in z.NameToInfo:
				return z.read(path)
		return None

	def model(self, ref):
		space, _, name = ref.rpartition(":")
		data = self.read(f"assets/{space or 'minecraft'}/models/{name}.json")
		return None if data is None else json.load(io.BytesIO(data))

	def textures(self, ref):
		"""Every texture key of a model and its parents."""
		found = {}
		while ref and (model := self.model(ref)):
			for key, value in model.get("textures", {}).items():
				found.setdefault(key, value)
			ref = model.get("parent")
		return found


def variants(model):
	return {"variants": {"": {"model": model}}}


def box(a, b, texture, uv):
	"""An element with these faces; uv gives face -> uv."""
	return {"from": a, "to": b, "faces": {face: {"uv": list(area), "texture": texture} for face, area in uv.items()}}


def door_item():
	"""The closed door from the front, both halves, as flat as the framed door's own picture."""
	sides = {"north": (0, 0, 16, 16), "south": (0, 0, 16, 16), "east": (0, 0, 3, 16), "west": (13, 0, 16, 16)}
	elements = []
	for texture in ("#behind", "#frame"):
		for y in (-8, 8):
			ends = {"down": (0, 13, 16, 16)} if y < 0 else {"up": (0, 0, 16, 3)}
			elements.append(box([0, y, 6.5], [16, y + 16, 9.5], texture, {**sides, **ends}))
	half = [0.5, 0.5, 0.5]
	hand = {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.275, 0.275, 0.275]}
	first = {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.34, 0.34, 0.34]}
	return {"gui_light": "front", "render_type": CUTOUT, "textures": {"behind": "minecraft:block/iron_block", "frame": WOOD, "particle": WOOD}, "elements": elements,
			"display": {"gui": {"scale": half}, "fixed": {"rotation": [0, 180, 0], "scale": half},
						"ground": {"translation": [0, 2, 0], "scale": [0.25, 0.25, 0.25]},
						"head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": half},
						"thirdperson_righthand": hand, "firstperson_righthand": first}}


def button_corners(height):
	"""Four posts at the corners of a filled button on the floor, where FramedBlocks marks its stone one."""
	posts = []
	for x, side in ((5, "west"), (10, "east")):
		for z, end in ((6, "north"), (9, "south")):
			# Cut from the texture's solid border, so no post falls into a hole of the frame
			posts.append(box([x, 0, z], [x + 1, height, z + 1], "#frame", {
				"up": (x, 0, x + 1, 1), "down": (x, 0, x + 1, 1), end: (x, 0, x + 1, height), side: (z, 0, z + 1, height)}))
	return {"elements": posts}


def build(jars):
	files, swap = {}, {}

	def model(name, body):
		files[OUT / "models" / f"{name}.json"] = body

	def block(name, cube, item):
		files[OUT / "blockstates" / f"{name}.json"] = variants(cube)
		model(f"item/{name}", item)

	model("item/metal_door", door_item())
	for name in METALS.values():
		behind = f"creativeframes:block/{name}_behind"
		cube = f"creativeframes:block/{name}_cube"
		model(f"block/{name}_cube", {"parent": "framedblocks:block/framed_iron_cube", "render_type": CUTOUT, "textures": {"underlay": behind}})
		block(f"{name}_door", cube, {"parent": "creativeframes:item/metal_door", "textures": {"behind": behind}})
		block(f"{name}_trapdoor", cube, {"parent": "framedblocks:item/framed_iron_trapdoor", "textures": {"underlay": behind}})
	for name in (*BUTTONS, "stone"):
		frame = f"creativeframes:block/{name}_frame"
		model(f"block/{name}_frame_cube", {"parent": "minecraft:block/cube_all", "render_type": CUTOUT, "textures": {"all": frame}})
		item = {"parent": "framedblocks:item/framed_button", "textures": {"texture": frame}}
		if name == "stone":  # FramedBlocks' own two, which mark their filled look themselves
			model("item/icon/framed_stone_button", item)
			model("item/icon/framed_large_stone_button", {**item, "parent": "framedblocks:item/framed_large_button"})
			for button in ("framed_stone_button", "framed_large_stone_button"):
				swap[f"framedblocks:{button}"] = f"creativeframes:item/icon/{button}"
			continue
		block(f"{name}_button", f"creativeframes:block/{name}_frame_cube", item)
		for state, height in (("", 2), ("_pressed", 1)):
			model(f"block/{name}_button_corners{state}", {"loader": "framedblocks:overlay", "center": [8, height / 2, 8],
														  "model": {"textures": {"frame": frame, "particle": frame}, **button_corners(height)}})
	block("short_framed_door", "framedblocks:block/framed_cube", {"parent": "framedblocks:item/framed_gate_door"})
	block("short_framed_iron_door", "framedblocks:block/framed_iron_cube", {"parent": "framedblocks:item/framed_iron_gate_door"})

	gate = "copycats:block/copycat_base/fence_gate"
	keys = [k for k, v in jars.textures(gate).items() if v in ZINC]
	layers = {part: {"parent": gate, "render_type": CUTOUT, "textures": dict.fromkeys(keys, texture)}
			  for part, texture in (("behind", "minecraft:block/iron_block"), ("frame", WOOD))}
	block("iron_fence_gate", "framedblocks:block/framed_iron_cube",
		  {"parent": gate, "loader": "forge:composite", "textures": {"particle": WOOD}, "children": layers, "item_render_order": list(layers)})
	wall = box([0, 0, 14], [16, 16, 16], "#frame", {"north": (0, 0, 16, 16), "south": (0, 0, 16, 16), "east": (0, 0, 2, 16), "west": (14, 0, 16, 16),
													"up": (0, 0, 16, 2), "down": (0, 14, 16, 16)})
	model("item/horizontal_layer", {"parent": "minecraft:block/block", "render_type": CUTOUT, "textures": {"frame": WOOD, "particle": WOOD}, "elements": [wall]})

	for item in copycat_items():
		short = item.partition("copycat_")[2]
		if item.startswith("copycats:") and short in FRAMED_ICONS:
			swap[item] = f"framedblocks:framed_{FRAMED_ICONS[short]}#inventory"
		elif item not in CODE_ICONS:
			source = item.replace(":", ":item/")
			keys = [k for k, v in jars.textures(source).items() if v in ZINC]
			if not keys:
				raise SystemExit(f"{item}: its icon names no copycat texture any more")
			name = item.partition(":")[2]
			model(f"item/icon/{name}", {"parent": source, "render_type": CUTOUT, "textures": dict.fromkeys(keys, WOOD)})
			swap[item] = f"creativeframes:item/icon/{name}"
	files[OUT / "icons.json"] = {"generated_by": "tools/gen_frame_models.py", "swap": dict(sorted(swap.items())), "placed": PLACED_ICONS}
	files[BASE] = {"parent": "framedblocks:block/framed_cube", "render_type": CUTOUT}
	return files


def rows():
	return [r for r in json.loads(TABLE.read_text(encoding="utf-8"))["rows"] if r["kind"] != "dropped"]


def copycat_items():
	items = [r["id"] for r in rows() if r["id"].startswith(("copycats:", "create:")) ]
	return items + [f"railways:copycat_headstock{style}" for style in HEADSTOCKS]


def references(jars, name, model, problems, inherited=None):
	"""Follows parents, composite children and loader models; every texture must exist."""
	textures, elements, seen, part = dict(inherited or {}), None, [], model
	while part is not None:
		for key, value in part.get("textures", {}).items():
			textures.setdefault(key, value)
		elements = elements or part.get("elements")
		for child in [*part.get("children", {}).values(), *([part["model"]] if "loader" in part and "model" in part else [])]:
			references(jars, name, child, problems, textures)
		parent = part.get("parent")
		if not parent or parent.startswith("builtin/") or parent in ("item/generated", "minecraft:item/generated"):
			break
		if parent in seen:
			problems.append(f"{name}: parents run in a circle at {parent}")
			break
		seen.append(parent)
		part = jars.model(parent)
		if part is None:
			problems.append(f"{name}: no model {parent}")

	def resolve(value):
		for _ in range(20):
			if not value or not value.startswith("#"):
				return value
			value = textures.get(value[1:])
		return None

	used = {k: v for k, v in textures.items() if k != "particle" or not v.startswith("#")}
	for face in (f for e in elements or [] for f in e["faces"].values()):
		if resolve(face["texture"]) is None and "loader" not in model:
			problems.append(f"{name}: no texture for {face['texture']}")
	for value in {resolve(v) for v in used.values()} - {None}:
		space, _, path = value.rpartition(":")
		if jars.read(f"assets/{space or 'minecraft'}/textures/{path}.png") is None:
			problems.append(f"{name}: no texture {value}")
		if value in ZINC and "/icon/" in name:
			problems.append(f"{name}: still shows {value}")


def check(files, jars):
	problems = []
	for path, body in files.items():
		if not path.is_file() or path.read_text(encoding="utf-8") != text(body):
			problems.append(f"{path.relative_to(ROOT)}: differs, run tools/gen_frame_models.py")
	known = set(files)
	for path in [*(OUT / "blockstates").glob("*.json"), *(OUT / "models").rglob("*.json")]:
		if path not in known:
			problems.append(f"{path.relative_to(ROOT)}: not made by tools/gen_frame_models.py")
	for path, body in files.items():
		name = str(path.relative_to(ROOT))
		if "/models/" in name:
			references(jars, name, body, problems)
		for key, variant in body.get("variants", {}).items():
			if key:
				problems.append(f"{name}: '{key}' may leave states without a model")  # "" covers every state
			if jars.model(variant["model"]) is None:
				problems.append(f"{name}: no model {variant['model']}")
	own = [r for r in rows() if r["id"].startswith("creativeframes:")]
	for row in own:
		name = row["id"].partition(":")[2]
		if row["block"] == row["id"] and OUT / "blockstates" / f"{name}.json" not in known:
			problems.append(f"{row['id']}: no blockstate")
		if OUT / "models/item" / f"{name}.json" not in known:
			problems.append(f"{row['id']}: no item model")
	icons = files[OUT / "icons.json"]
	for target, source in icons["swap"].items():
		if jars.model(target.replace(":", ":item/")) is None:
			problems.append(f"icons.json: {target} has no icon to replace")
		if jars.model(source.replace(":", ":item/").removesuffix("#inventory") if "#" in source else source) is None:
			problems.append(f"icons.json: no model {source}")
	missing = set(copycat_items()) - set(icons["swap"]) - CODE_ICONS
	problems += [f"{item}: keeps the zinc icon" for item in sorted(missing)]
	return problems, len(own)


def text(body):
	flat = re.sub(r"\[[^\[\]{}]*\]", lambda m: re.sub(r"\s+", " ", m[0]).replace("[ ", "[").replace(" ]", "]"), json.dumps(body, indent="\t"))
	return flat + "\n"


def main():
	jars = Jars()
	files = build(jars)
	if sys.argv[1:] == ["--check"]:
		problems, own = check(files, jars)
		for problem in problems:
			print("FAIL", problem)
		print(f"{len(problems)} FAILED" if problems else f"ALL OK: {len(files)} files, {own} own blocks and items, {len(copycat_items())} copycat icons")
		return 1 if problems else 0
	for path, body in files.items():
		path.parent.mkdir(parents=True, exist_ok=True)
		path.write_text(text(body), encoding="utf-8")
	print(f"wrote {len(files)} files")
	return 0


if __name__ == "__main__":
	sys.exit(main())
