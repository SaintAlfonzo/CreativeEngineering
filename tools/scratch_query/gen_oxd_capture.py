#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Generate the Creative Oxidation render capture batch (owner request 2026-12-08).

One client row per target block (34, plan_creative_oxidation.md section 2 and R18), plus one item frame row. Each row builds white
concrete backdrops at a fixed spot in the air and places the block at its four stages (unaffected, exposed,
weathered, oxidized) in a grid, then shoots it; one block per shot, all the shown states from that angle.

Two sets per block, shot apart (owner, 2026-12-08):
  facing  every facing / axis value (other properties default); pipes and bars: a representative connection set
  props   the properties that change the look (door open and hinge, lamp lit and inverted, glass pipe alt, valve
          axis and enabled, scaffolding bottom, catwalk bottom, coin layers, tank sizes), in the orientations that
          matter only

Placement (owner, 2026-12-08):
  standard  floor grid (straight down + 3/4 high), north wall grid (horizontal + 3/4 high), ceiling grid (looking
            up); every orientation in every grid
  attached  (lamps, valve handle, support, steam engine, smart pipe, ladder) only on the face they attach to: floor,
            ceiling, or the wall on their attach side (north, east, south or west wall); ladder: walls only
  support   (scaffolding, coin stack, doors) floor grid; on a wall grid each cell stands on a white concrete shelf;
            no ceiling grid for scaffolding and coin stacks (they fall or need ground)

Usage: gen_oxd_capture.py OUT.qb   (prints the row and shot counts)
"""
import math
import sys

STAGES = ["unaffected", "exposed", "weathered", "oxidized"]
BX, BY, BZ = 5000, 120, 0   # booth anchor; grids are built around it, one at a time
GAP = 1                     # empty blocks between cells
MAXH = 11                   # tallest grid (blocks along the variant axis, screen vertical) in one shot
TAN = math.tan(math.radians(35))   # half of vertical fov 70 (options fov:0.0)
ASPECT = 16 / 9
HIDE = "hide=hud"           # F1: no hand, crosshair or hotbar

OPP = {"north": "south", "south": "north", "east": "west", "west": "east", "up": "down", "down": "up"}
H4 = ["north", "east", "south", "west"]
D6 = ["north", "east", "south", "west", "up", "down"]

# attach side -> grid: down = floor, up = ceiling, a horizontal side = that wall
def attach_grid(side):
	return {"down": "floor", "up": "ceiling"}.get(side, "wall_" + side)


def V(name, cells, attach=None):
	"""A variant: name, cells [(dx, dy, dz, props-string)], attach side (None = standard)."""
	return {"name": name, "cells": cells, "attach": attach}


def one(props="", attach=None, name=None):
	return V(name or (props.replace(",", "_").replace("=", "-") or "default"), [(0, 0, 0, props)], attach)


def facing6(extra="", attached=False):
	out = []
	for f in D6:
		p = f"facing={f}" + ("," + extra if extra else "")
		out.append(one(p, OPP[f] if attached else None, name=f"facing-{f}"))
	return out


def facing4(extra=""):
	return [one(f"facing={f}" + ("," + extra if extra else ""), name=f"facing-{f}") for f in H4]


def axes(prop="axis", extra=""):
	return [one(f"{prop}={a}" + ("," + extra if extra else ""), name=f"{prop}-{a}") for a in "xyz"]


def face_attached():
	"""FaceAttachedHorizontalDirectionalBlock: face floor / ceiling / wall x facing 4."""
	out = []
	for f in H4:
		out.append(one(f"face=floor,facing={f}", "down", name=f"floor-{f}"))
	for f in H4:
		out.append(one(f"face=ceiling,facing={f}", "up", name=f"ceiling-{f}"))
	for f in H4:
		out.append(one(f"face=wall,facing={f}", OPP[f], name=f"wall-{f}"))
	return out


def conn6(sides):
	return ",".join(f"{d}={'true' if d in sides else 'false'}" for d in D6)


PIPE_SHAPES = [("none", ""), ("end-n", "north"), ("straight-x", "east west"), ("straight-y", "up down"),
			   ("straight-z", "north south"), ("elbow-ne", "north east"), ("elbow-un", "up north"),
			   ("tee-nse", "north south east"), ("cross-h", "north south east west"), ("all6", "north south east west up down")]


def pipes():
	return [one(conn6(s.split()), name=n) for n, s in PIPE_SHAPES]


def conn4(sides):
	return ",".join(f"{d}={'true' if d in sides else 'false'}" for d in H4)


BAR_SHAPES = [("post", ""), ("end-n", "north"), ("straight-ns", "north south"), ("straight-ew", "east west"),
			  ("corner-ne", "north east"), ("tee-nes", "north east south"), ("cross", "north east south west")]


def bars():
	return [one(conn4(s.split()), name=n) for n, s in BAR_SHAPES]


def door(facing, hinge, opened, extra="", sliding=False):
	# Create's sliding and folding doors: an open door is visible=false (its block entity draws the moved panels); a
	# visible open door drew the closed block model under the open panels (TODO mod-integration #152)
	vis = (",visible=false" if opened else ",visible=true") if sliding else ""
	base = f"facing={facing},hinge={hinge},open={'true' if opened else 'false'}{vis}" + ("," + extra if extra else "")
	return V(f"{facing}-{hinge}-{'open' if opened else 'closed'}",
			 [(0, 0, 0, base + ",half=lower"), (0, 1, 0, base + ",half=upper")])


def doors(extra="", sliding=False):
	facing = [door(f, "left", False, extra, sliding) for f in H4]
	props = [door("south", h, o, extra, sliding) for h in ("left", "right") for o in (False, True)]
	return facing, props


def tank(w, h):
	return V(f"tank-{w}x{w}x{h}", [(x, y, z, "") for x in range(w) for y in range(h) for z in range(w)])


def lamps():
	facing = facing6("lit=false,inverted=false", attached=True)
	props = []
	for f, side in (("up", "down"), ("south", "north")):
		for lit in ("false", "true"):
			for inv in ("false", "true"):
				props.append(one(f"facing={f},lit={lit},inverted={inv}", side, name=f"{f}-lit-{lit}-inv-{inv}"))
	return facing, props


# kind: standard / attached / support (needs ground) / ground (support, and no ceiling grid) / wallonly
BLOCKS = []


def add(bid, facing, props=None, kind="standard", flags=18, note="", retired=False):
	# retired: no longer a target; keeps its row number so later CQ-OXD ids do not shift, but writes no row
	BLOCKS.append({"id": bid, "facing": facing, "props": props or [], "kind": kind, "flags": flags, "note": note,
				   "retired": retired})


add("create:copper_casing", [one()])
add("create:fluid_pipe", pipes())
add("create:encased_fluid_pipe", pipes())
add("create:glass_fluid_pipe", axes(extra="alt=false"), [one(f"axis=z,alt={a}", name=f"alt-{a}") for a in ("false", "true")])
add("create:mechanical_pump", facing6())
add("create:smart_fluid_pipe", face_attached(), kind="attached")
add("create:fluid_valve", facing6("axis_along_first=false,enabled=false"),
	[one(f"facing=south,axis_along_first={a},enabled={e}", name=f"along-{a}-enabled-{e}")
	 for a in ("false", "true") for e in ("false", "true")])
add("create:copper_valve_handle", facing6(attached=True), kind="attached")
add("create:fluid_tank", [tank(1, 1)], [tank(1, 2), tank(1, 3), tank(2, 2), tank(3, 2)], flags=3,
	note="tanks are placed with block updates (flags 3) so they form; window shapes need a wrench, not covered")
add("create:hose_pulley", facing4())
add("create:item_drain", [one()])
add("create:spout", [one()])
add("create:portable_fluid_interface", facing6())
add("create:steam_engine", face_attached(), kind="attached",
	note="engines sit on white concrete, not a tank; placed without updates so they stay")
add("create:copper_ladder", [one(f"facing={f}", OPP[f], name=f"facing-{f}") for f in H4], kind="wallonly")
add("create:copper_bars", bars())
add("create:copper_scaffolding", [one()], [V("overhang", [(0, 0, 0, ""), (0, 1, 0, ""), (1, 1, 0, "")])],
	kind="ground", flags=3, note="placed with updates; the overhang's right block computes bottom=true itself")
f, p = doors(sliding=True)
add("create:copper_door", f, p, kind="support")
for c in ("blue", "green", "red", "yellow"):
	f, p = lamps()
	add(f"createdeco:{c}_copper_lamp", f, p, kind="attached")
add("createdeco:copper_bars", bars())
add("createdeco:copper_bars_overlay", bars())
add("createdeco:copper_catwalk", [one()], [one(f"bottom={b}", name=f"bottom-{b}") for b in ("false", "true")])
add("createdeco:copper_catwalk_stairs", facing4())
# CQ-OXD-36: the copper coin stack is a target again (plan R28, mod-integration #157)
add("createdeco:copper_coinstack_block", [one("layers=1")], [one(f"layers={n}", name=f"layers-{n}") for n in range(2, 9)],
	kind="ground")
add("createdeco:copper_hull", facing6())
add("createdeco:copper_mesh_fence", bars())
add("createdeco:copper_sheet_metal", [one()])
add("createdeco:copper_support", facing6(attached=True), kind="attached")
f, p = doors()
add("createdeco:locked_copper_door", f, p, kind="support")
add("design_decor:copper_large_chain", axes())
add("design_decor:copper_light", [one()])


def state(bid, props, stage):
	parts = [p for p in props.split(",") if p] + [f"creativeoxidation_stage={stage}"]
	return f"{bid}[{','.join(parts)}]"


def bbox(v):
	xs = [c[0] for c in v["cells"]]
	ys = [c[1] for c in v["cells"]]
	zs = [c[2] for c in v["cells"]]
	return max(xs) + 1, max(ys) + 1, max(zs) + 1


def grids_for(block, variants):
	"""grid name -> variants placed there."""
	out = {}
	kind = block["kind"]
	for v in variants:
		if kind in ("attached", "wallonly") and v["attach"]:
			g = [attach_grid(v["attach"])]
		elif kind == "ground":
			g = ["floor", "wall_north"]
		else:
			g = ["floor", "wall_north", "ceiling"]
		for name in g:
			out.setdefault(name, []).append(v)
	order = ["floor", "wall_north", "wall_east", "wall_south", "wall_west", "ceiling"]
	return [(g, out[g]) for g in order if g in out]


def chunks(variants, along):
	"""Split variants so each shot's grid is at most MAXH blocks along the variant axis."""
	out, cur, w = [], [], 0
	for v in variants:
		vw = along(v)
		if cur and w + GAP + vw > MAXH:
			out.append(cur)
			cur, w = [], 0
		w += (GAP if cur else 0) + vw
		cur.append(v)
	if cur:
		out.append(cur)
	return out


def dist(width, height):
	"""Eye distance so a width x height face fits the frame with a half-block margin."""
	return max((height / 2 + 0.5) / TAN, (width / 2 + 0.5) / (TAN * ASPECT))


class Row:
	def __init__(self):
		self.lines = []
		self.shots = 0
		self.clear = []
		self.cells = []

	def cmd(self, c):
		self.lines.append("> " + c)

	def fill(self, a, b, blk, track=True):
		x1, y1, z1 = a
		x2, y2, z2 = b
		self.cmd(f"fill {x1} {y1} {z1} {x2} {y2} {z2} {blk}")
		if track:
			self.clear.append((a, b))

	def look(self, frm, at=None, yaw=None, pitch=None):
		o = {"from": " ".join(f"{c:g}" for c in frm)}
		if at is not None:
			o["at"] = " ".join(f"{c:g}" for c in at)
		else:
			o["yaw"], o["pitch"] = yaw, pitch
		self.last_look = 'do {"look": %s}' % _json(o)
		self.lines.append(self.last_look)

	def shot(self, name):
		self.lines.append('do {"wait": "chunks"}')
		self.lines.append('do {"wait": 10}')
		# look again just before the shot: a teleported player can drift (r1208oxd CQ-OXD-28, 2.5 blocks)
		self.lines.append(self.last_look)
		self.lines.append('do {"wait": 2}')
		self.lines.append(f"shot {name} {HIDE}")
		self.shots += 1

	def at(self, x, y, z):
		"""Record a placed cell so reset clears it too (a grid must not show in the next grid's shots)."""
		self.cells.append((x, y, z))

	def reset(self):
		if self.cells:
			lo = [min(c[i] for c in self.cells) - 1 for i in range(3)]
			hi = [max(c[i] for c in self.cells) + 1 for i in range(3)]
			self.fill(tuple(lo), tuple(hi), "minecraft:air", track=False)
			self.cells = []
		for a, b in self.clear:
			self.fill(a, b, "minecraft:air", track=False)
		self.clear = []


def _json(o):
	import json
	return json.dumps(o, separators=(", ", ": "))


def place(row, bid, flags, v, origin, stage):
	ox, oy, oz = origin
	for dx, dy, dz, props in v["cells"]:
		row.at(ox + dx, oy + dy, oz + dz)
		row.cmd(f"cdevtest place {ox + dx} {oy + dy} {oz + dz} {state(bid, props, stage)} flags={flags}")


def build_grid(row, block, setname, grid, variants, shelf):
	"""Place one grid (all its chunks), shoot each chunk, clear.

	Stages run left to right on screen (unaffected .. oxidized), variants top to bottom (first variant on top; on the
	ceiling, seen from below, the first variant is at the bottom). A chunk is at most MAXH blocks along the variant axis."""
	bid, flags = block["id"], block["flags"]
	wall = grid.startswith("wall_")
	side = grid[5:] if wall else None
	rowh = (lambda v: bbox(v)[1] + (1 if shelf else 0)) if wall else (lambda v: bbox(v)[2])
	parts = chunks(variants, rowh)
	for k, part in enumerate(parts):
		tag = f"{setname}_{grid}" + (f"_{k + 1}" if len(parts) > 1 else "")
		cw = max(bbox(v)[0] for v in part)
		W = 4 * cw + 3 * GAP
		H = sum(rowh(v) for v in part) + GAP * (len(part) - 1)
		maxh = max(bbox(v)[1] for v in part)
		u0 = -(W // 2)
		if not wall:
			x0, z0 = BX + u0, BZ - H // 2
			if grid == "floor":
				row.fill((x0 - 14, BY, z0 - 14), (x0 + W + 14, BY, z0 + H + 14), "minecraft:white_concrete")
			else:
				yc = BY + 30
				row.fill((x0 - 12, yc, z0 - 12), (x0 + W + 12, yc, z0 + H + 12), "minecraft:white_concrete")
				# light under the hanging grid (invisible light blocks; the ceiling shades the sky)
				row.fill((x0 - 12, yc - maxh - 1, z0 - 12), (x0 + W + 12, yc - maxh - 1, z0 + H + 12), "minecraft:light[level=15]")
			z = z0
			for v in part:
				vx, vy, vz = bbox(v)
				y0 = BY + 1 if grid == "floor" else BY + 30 - vy
				for s, stage in enumerate(STAGES):
					place(row, bid, flags, v, (x0 + s * (cw + GAP), y0, z), stage)
				z += vz + GAP
			cx, cz = x0 + W / 2, z0 + H / 2
			if grid == "floor":
				top = BY + 1 + maxh
				d = dist(W, H)
				row.look((cx - 0.5, top + d, cz - 0.5), yaw=180, pitch=90)
				row.shot(tag + "_top")
				d = dist(W, H * 1.3) * 1.2
				h = d * math.sin(math.radians(45))
				cy = BY + 1 + maxh / 2
				row.look((cx - 0.5, cy + h, cz + h - 0.5), at=(cx - 0.5, cy - 0.5, cz - 0.5))
				row.shot(tag + "_34high")
			else:
				d = dist(W, H)
				row.look((cx - 0.5, BY + 30 - maxh - d, cz - 0.5), yaw=180, pitch=-90)
				row.shot(tag + "_up")
		else:
			deep = max(bbox(v)[2] for v in part)
			# wall plane and cell positions per side; u runs along the wall (screen right), n out from it
			if side == "north":
				wall_at = lambda u, y: (BX + u, y, BZ)
				cell = lambda u, y, n: (BX + u, y, BZ + 1 + n)
				out = (0, 0, 1)
			elif side == "south":
				wall_at = lambda u, y: (BX - u, y, BZ)
				cell = lambda u, y, n: (BX - u, y, BZ - 1 - n)
				out = (0, 0, -1)
			elif side == "east":
				wall_at = lambda u, y: (BX, y, BZ + u)
				cell = lambda u, y, n: (BX - 1 - n, y, BZ + u)
				out = (-1, 0, 0)
			else:
				wall_at = lambda u, y: (BX, y, BZ - u)
				cell = lambda u, y, n: (BX + 1 + n, y, BZ - u)
				out = (1, 0, 0)
			ybot = BY + 2
			row.fill(wall_at(u0 - 16, BY), wall_at(u0 + W + 16, ybot + H + 12), "minecraft:white_concrete")
			# floor in front of the wall
			row.fill(cell(u0 - 16, BY, 0), cell(u0 + W + 16, BY, 16), "minecraft:white_concrete")
			y = ybot + H
			for v in part:
				vx, vy, vz = bbox(v)
				y -= rowh(v)
				for s, stage in enumerate(STAGES):
					u = u0 + s * (cw + GAP)
					ys = y
					if shelf:
						for du in range(vx):
							for dn in range(vz):
								sx, sy, sz = cell(u + du, ys, dn)
								row.cmd(f"setblock {sx} {sy} {sz} minecraft:white_concrete")
						ys += 1
					for dx, dy, dz, props in v["cells"]:
						p = cell(u + dx, ys + dy, dz)
						row.at(*p)
						row.cmd(f"cdevtest place {p[0]} {p[1]} {p[2]} {state(bid, props, stage)} flags={flags}")
				y -= GAP
			mid = cell(u0 + W / 2, ybot + H / 2, deep / 2)
			tgt = (mid[0] - 0.5, mid[1] - 0.5, mid[2] - 0.5)
			d = dist(W, H) + deep / 2
			frm = tuple(mid[i] + out[i] * d for i in range(3))
			row.look((frm[0] - 0.5, frm[1], frm[2] - 0.5), at=tgt)
			row.shot(tag + "_front")
			d = dist(W, H * 1.3) * 1.2 + deep / 2
			h = d * math.sin(math.radians(45))
			frm = tuple(mid[i] + out[i] * h for i in range(3))
			row.look((frm[0] - 0.5, frm[1] + h, frm[2] - 0.5), at=tgt)
			row.shot(tag + "_34high")
		row.reset()


def gen(path):
	rows_out = []
	total_shots = 0
	for i, block in enumerate(BLOCKS):
		rid = f"CQ-OXD-{10 + i}"
		if block["retired"]:
			continue
		row = Row()
		row.lines.append('do {"macro": "clean_shot"}')
		row.cmd("time set noon")
		row.cmd(f"forceload add {BX - 48} {BZ - 48} {BX + 48} {BZ + 48}")
		row.lines.append("sleep 3")
		# clear the whole booth (a stopped earlier row may have left blocks); fill caps at 32768 blocks
		for y in range(BY, BY + 41, 5):
			row.fill((BX - 40, y, BZ - 40), (BX + 39, y + 4, BZ + 39), "minecraft:air", track=False)
		row.lines.append("pace 0.05")
		shelf = block["kind"] in ("support", "ground")
		for setname in ("facing", "props"):
			variants = block[setname]
			if not variants:
				continue
			for grid, vs in grids_for(block, variants):
				build_grid(row, block, setname, grid, vs, shelf)
		# the capture world is a void: leave the player standing on a block under the booth (gotchas.md, Clients)
		row.cmd(f"setblock {BX} {BY - 1} {BZ} minecraft:white_concrete")
		row.cmd(f"tp @s {BX} {BY} {BZ}")
		row.cmd(f"forceload remove {BX - 48} {BZ - 48} {BX + 48} {BZ + 48}")
		row.lines.append('do {"macro": "clean_shot_end"}')
		short = block["id"].split(":")[1]
		nf, np = len(block["facing"]), len(block["props"])
		head = [
			f"## {rid} | render capture: {block['id']}, 4 stages, {nf} facing and {np} property variants",
			"@group client",
			f"@commands Build white concrete backdrops at {BX} {BY} {BZ}; place {block['id']} at the four stages per variant "
			f"(cdevtest place); shoot floor (top, 3/4 high), walls (front, 3/4 high) and ceiling (up) grids; {row.shots} shots",
			"@pass every shot: columns or rows run unaffected, exposed, weathered, oxidized (near to far on floor and ceiling, "
			"bottom to top on walls); each stage shows its copper tint on every copper face, incl. moving parts; no purple-black, "
			"no plain copper face on an aged block, no z-fighting or missing face",
			"@fails purple-black: staged PNG missing or not stitched (OxidationClient); plain face on an aged block: "
			"QuadRemapper missed the sprite (oxidizable_textures.txt) or a partial model JSON; a variant missing from a grid: "
			"its state does not exist (check the cdevtest place reply)" + (f"; {block['note']}" if block["note"] else ""),
		]
		rows_out.append("\n".join(head + row.lines + [
			f"look each {short} shot: the four stages tint in order on every face; no missing texture; list any shot with a render fault"]))
		total_shots += row.shots
	# item frames (owner request): every target item at the four stages in fixed frames on a white wall, for the
	# item textures; items along the wall (8 per shot), stages top to bottom (unaffected on top)
	items = [b["id"] for b in BLOCKS if not b["retired"] and b["id"] not in ("create:glass_fluid_pipe", "create:encased_fluid_pipe")]
	# the coin stack block's item is the coin stack (PLACER_ITEMS); the loose coin is an item-only target (R28)
	items = ["createdeco:copper_coinstack" if i == "createdeco:copper_coinstack_block" else i for i in items]
	items.append("createdeco:copper_coin")
	rid = f"CQ-OXD-{10 + len(BLOCKS)}"
	row = Row()
	row.lines.append('do {"macro": "clean_shot"}')
	row.cmd("time set noon")
	row.cmd(f"forceload add {BX - 48} {BZ - 48} {BX + 48} {BZ + 48}")
	row.lines.append("sleep 3")
	box = f"x={BX - 40},y={BY},z={BZ - 40},dx=80,dy=40,dz=80"
	row.cmd(f"kill @e[type=item_frame,{box}]")
	for y in range(BY, BY + 41, 5):
		row.fill((BX - 40, y, BZ - 40), (BX + 39, y + 4, BZ + 39), "minecraft:air", track=False)
	row.lines.append("pace 0.05")
	per = 8
	for k in range(0, len(items), per):
		part = items[k:k + per]
		W, H = len(part), 4
		u0 = -(W // 2)
		ybot = BY + 2
		row.fill((BX + u0 - 16, BY, BZ), (BX + u0 + W + 16, ybot + H + 12, BZ), "minecraft:white_concrete")
		row.fill((BX + u0 - 16, BY, BZ + 1), (BX + u0 + W + 16, BY, BZ + 16), "minecraft:white_concrete")
		for i, item in enumerate(part):
			for s_, stage in enumerate(STAGES):
				y = ybot + H - 1 - s_
				tag = "" if stage == "unaffected" else ',tag:{CreativeOxidationStage:"%s"}' % stage
				row.cmd(f'summon minecraft:item_frame {BX + u0 + i} {y} {BZ + 1} {{Facing:3b,Fixed:1b,'
						f'Item:{{id:"{item}",Count:1b{tag}}}}}')
		mid = (BX + u0 + W / 2, ybot + H / 2, BZ + 1)
		d = dist(W, H)
		row.look((mid[0] - 0.5, mid[1], mid[2] + d - 0.5), at=(mid[0] - 0.5, mid[1] - 0.5, mid[2] - 0.5))
		row.shot(f"items_{k // per + 1}_front")
		row.cmd(f"kill @e[type=item_frame,{box}]")
		row.fill((BX + u0 - 16, BY, BZ), (BX + u0 + W + 16, ybot + H + 12, BZ), "minecraft:air", track=False)
		row.fill((BX + u0 - 16, BY, BZ + 1), (BX + u0 + W + 16, BY, BZ + 16), "minecraft:air", track=False)
		row.cmd(f"kill @e[type=item,{box}]")
	row.cmd(f"setblock {BX} {BY - 1} {BZ} minecraft:white_concrete")
	row.cmd(f"tp @s {BX} {BY} {BZ}")
	row.cmd(f"forceload remove {BX - 48} {BZ - 48} {BX + 48} {BZ + 48}")
	row.lines.append('do {"macro": "clean_shot_end"}')
	rows_out.append("\n".join([
		f"## {rid} | render capture: the {len(items)} target items at 4 stages in item frames on a wall",
		"@group client",
		f"@commands White concrete wall at {BX} {BY} {BZ}; fixed item frames (summon), items along the wall, 8 per shot, "
		f"stages top to bottom (unaffected, exposed, weathered, oxidized; stage tag CreativeOxidationStage); {row.shots} shots",
		"@pass every frame shows its item; each stage shows its copper tint on the item model; no purple-black, no empty frame",
		"@fails empty frame: the id has no item (check the summon reply); plain item at an aged stage: the baked model "
		"wrapper does not cover that item id (OxidationClient), or the stage tag key differs (OxidationItemData.STAGE_KEY)",
	] + row.lines + ["look each items shot: four rows tint in order on every item; no missing texture"]))
	total_shots += row.shots
	hdr = [
		"@@section 1",
		"@@title CQ-OXD render captures: every Creative Oxidation target at every stage, facing and look-changing property, 2026-12-08 "
		"([plan_creative_oxidation.md](../../../../feature_writeup/old_plans_need_execute/plan_creative_oxidation.md) sections 2 and 5, "
		"[creative_oxidation.md](../../../../feature_writeup/creative_oxidation.md) OXD-07; extends CQ-OXD-01)",
		"@@family client/world/tech",
		"@@feature create_oxidized",
		"@@date 2026-12-08",
		"@@jars creativeengineering creativedevtools",
		"@@sources development/creativeEngineering/members/creativeoxidation/src tools/scratch_query/gen_oxd_capture.py",
		"@@text",
		"@@text Generated by tools/scratch_query/gen_oxd_capture.py (do not hand-edit; rerun it). Owner request 2026-12-08: "
		"one block per shot, white concrete floor, walls and ceiling, stages 4 only (waxed states not placed: a possible later "
		"capture), attached blocks only on the face they attach to, pipes and bars a representative connection set. "
		"Run on this instance's mods and the owner's resource packs (run_captures.py serve defaults).",
		"@@table",
	]
	with open(path, "w") as f:
		f.write("# SPDX-License-Identifier: GPL-3.0-only\n" + "\n".join(hdr) + "\n" + "\n\n".join(rows_out) + "\n")
	print(f"{len(rows_out)} rows, {total_shots} shots -> {path}")


if __name__ == "__main__":
	gen(sys.argv[1])
