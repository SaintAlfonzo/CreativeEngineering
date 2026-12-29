#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The before/after wood world of 1.4.0 build step 3c (d_wood_before.qb, d_wood_after.qb; README_step3.md).

    wood_world.py feed GROUP          write the placing commands of GROUP to ./in.fifo (a row's shell step runs in OUT/srv)
    wood_world.py commands GROUP      print them; GROUP is table, sweep, items, lanes, computers, go, marks or marks2
    wood_world.py count GROUP         how many commands
    wood_world.py computers WORLD     write the start-up program of the six station computers (930 to 935)
    wood_world.py trains SECONDS      ask the console every 2 s which train stands at which end of its lane
    wood_world.py snapshot WORLD OUT  read a saved world: blocks and block entities of the fixture area, the two bots'
                                      inventories, the Lightman's trader data and the Create track graph -> OUT (JSON)
    wood_world.py known SNAP          SNAP against what this file placed (the before boot: is the fixture complete?)
    wood_world.py compare OLD NEW     OLD (before the cut) against NEW, through step3c_cuts.csv
    wood_world.py selftest            the comparison on made-up snapshots: a good one and one of each kind of loss
WORLD '@' is the level of ./server.properties. known and compare print BAD lines and one total, exit 1 on any BAD;
with --console they also send the total and the first 25 BAD lines to the server console as `say [qshell] ...`.

compare: each id of step3c_cuts.csv must have become its new id, the same block state properties, the same block entity
data under the kept block entity type (RETYPE), the same track material (gauge included) and sign wood; everything else must
be exactly as it was. An id, key, item, amount or text that is gone or different is BAD; a key only the new save has is
a NOTE. Nothing here writes to a world.
"""
import csv
import glob
import hashlib
import json
import os
import re
import struct
import sys
import time
import uuid
import zlib
from pathlib import Path

HERE = Path(__file__).resolve().parent
CUTS = HERE.parent / "step3c_cuts.csv"

X0, Z0 = 290000, 30000          # table and sweep; z 29984 to 29999 is the marker strip compare leaves out
LANE_X = 290200                 # six train lanes, 48 blocks apart
BOXES = [(290000, 30000, 290127, 30127), (290192, 30000, 290495, 30047)]
FLOOR = -60                     # the superflat ground is y -61
BOTS = ("wdbot", "wdpick")


# ---- values for commands: Python data that prints as SNBT

class T:
	"""A number with its SNBT suffix."""
	def __init__(self, v, s): self.v, self.s = v, s


def b(v): return T(v, "b")


def snbt(v):
	if isinstance(v, T): return "%s%s" % (v.v, v.s)
	if isinstance(v, dict): return "{" + ",".join("%s:%s" % (k, snbt(x)) for k, x in v.items()) + "}"
	if isinstance(v, list): return "[" + ",".join(snbt(x) for x in v) + "]"
	if isinstance(v, str): return "'" + v.replace("\\", "\\\\").replace("'", "\\'") + "'"
	return str(v)


def plain(v):
	if isinstance(v, T): return v.v
	if isinstance(v, dict): return {k: plain(x) for k, x in v.items()}
	if isinstance(v, list): return [plain(x) for x in v]
	return v


def stack(item, n=1, slot=None, tag=None):
	d = {}
	if slot is not None: d["Slot"] = b(slot)
	d.update(id=item, Count=b(n))
	if tag: d["tag"] = tag
	return d


def items(*pairs):
	return {"Items": [stack(i, n, s) for s, i, n in pairs]}


def text(*lines):
	d = {"Color": "black", "GlowingText": b(0), "AntiqueInk": b(0)}
	for n, line in enumerate(lines, 1): d["Text%d" % n] = json.dumps({"text": line}, separators=(",", ":"))
	return {"TextHolder": d}


def coins(**n):
	return {"type": "lightmanscurrency:coins", "Chain": "main",
			"Value": [{"Coin": "lightmanscurrency:coin_" + k, "Amount": v} for k, v in n.items()]}


# ---- the fixture: one row of the table in step3c_results.md per group

def fixture():
	"""[(group, x, y, z, state, nbt)] in placing order."""
	out, row = [], {"z": Z0 + 2, "x": X0 + 2}

	def line():
		row["z"] += 4; row["x"] = X0 + 2

	def add(group, state, nbt=None, dx=0, dy=0, dz=0, step=3):
		out.append((group, row["x"] + dx, FLOOR + dy, row["z"] + dz, state, nbt))
		row["x"] += step

	EC = "everycomp:"
	# 1 Quark chests
	q = EC + "q/create_dd/smoked_"
	add("chest", q + "chest[facing=north]", items((0, "minecraft:diamond", 3), (13, "minecraft:apple", 17), (26, "minecraft:stick", 64)))
	add("chest", q + "chest[facing=east]", items(*[(s, "minecraft:gold_nugget", s + 1) for s in range(27)]))
	add("double chest", q + "chest[facing=north,type=left]", items((0, "minecraft:emerald", 5), (26, "minecraft:bone", 26)), step=1)
	add("double chest", q + "chest[facing=north,type=right]", items((0, "minecraft:coal", 9), (26, "minecraft:clay_ball", 11)))
	add("trapped chest", q + "trapped_chest[facing=south]", items((4, "minecraft:redstone", 40), (20, "minecraft:tnt", 2)))
	line()
	# 2 Handcrafted storage
	hc = EC + "hc/create_dd/smoked_"
	for n, kind in enumerate(("cupboard_1", "cupboard_2", "drawer_1", "drawer_2", "drawer_3", "drawer_4")):
		add("handcrafted storage", hc + kind + "[facing=south]",
			items((0, "minecraft:iron_ingot", 10 + n), (n + 1, "minecraft:paper", 20 + n), (26, "minecraft:string", 30 + n)))
	line()
	# 3 one item or sheet
	for kind, item in (("counter_1", "minecraft:granite"), ("counter_2", "minecraft:diorite"), ("counter_3", "minecraft:andesite"),
					   ("shelf_1", "minecraft:clock"), ("desk", "minecraft:book"), ("nightstand", "minecraft:lantern"),
					   ("side_table", "handcrafted:red_sheet"), ("table", "handcrafted:white_sheet")):
		add("handcrafted single", hc + kind, {"Item": stack(item)})
	line()
	# 4 cushions and bed sheets
	for kind, item in (("chair", "handcrafted:white_cushion"), ("couch", "handcrafted:red_cushion"),
					   ("bench", "handcrafted:white_cushion")):
		add("handcrafted seat", hc + kind + "[facing=south]", {"Item": stack(item)})
	add("handcrafted seat", hc + "dining_bench[facing=south]")   # Handcrafted's dining bench takes no cushion (r1228b)
	add("bed", hc + "fancy_bed[facing=south,part=foot]", {"Item": stack("handcrafted:white_sheet")}, step=0)
	add("bed", hc + "fancy_bed[facing=south,part=head]", {"Item": stack("handcrafted:red_cushion")}, dz=1)
	line()
	# 5 Storage Drawers
	for size in ("full", "half"):
		for n in (1, 2, 4):
			fill = [("minecraft:cobblestone", 700), ("minecraft:oak_sapling", 65), ("minecraft:wheat", 130), ("minecraft:feather", 1)][:n]
			nbt = {"Drawers": [{"Item": stack(i), "Count": c + n} for i, c in fill]}
			if (size, n) == ("full", 1):
				nbt["Upgrades"] = [stack("storagedrawers:iron_storage_upgrade", 1, 0)]
				nbt["Lock"] = b(3)
			add("storage drawers", EC + "sd/create_dd/smoked_%s_drawers_%d[facing=north]" % (size, n), nbt)
	line()
	# 6 kept woods
	add("kept", "quark:azalea_chest[facing=north]", items((3, "minecraft:flint", 7)))
	add("kept", "quark:ancient_chest[facing=north]", items((5, "minecraft:leather", 8)))
	add("kept", EC + "q/vinery/cherry_chest[facing=north]", items((7, "minecraft:brick", 9)))
	add("kept", EC + "q/upgrade_aquatic/driftwood_chest[facing=north]", items((8, "minecraft:kelp", 10)))
	add("kept", EC + "hc/quark/azalea_cupboard_1[facing=south]", items((9, "minecraft:sugar", 11)))
	add("kept", EC + "hc/quark/ancient_drawer_2[facing=south]", items((10, "minecraft:snowball", 12)))
	add("kept", EC + "sd/quark/ancient_full_drawers_2[facing=north]",
		{"Drawers": [{"Item": stack("minecraft:sand"), "Count": 333}, {"Item": stack("minecraft:gravel"), "Count": 44}]})
	add("kept", EC + "hc/quark/azalea_chair[facing=south]", {"Item": stack("handcrafted:white_cushion")})
	line()
	# 7 other containers
	add("containers", EC + "fd/create_dd/smoked_cabinet[facing=north]", items((0, "minecraft:bowl", 6), (26, "minecraft:carrot", 12)))
	add("containers", EC + "af/create_dd/smoked_drawer", items((0, "minecraft:slime_ball", 13)))
	add("containers", EC + "af/create_dd/smoked_shelf", items((0, "minecraft:compass", 1)))
	for kind, last in (("fruit_basket", 26), ("spice_rack", 8), ("tool_rack", 1)):
		add("racks", "creativedelight:smoked_" + kind,
			{"ItemHandler": items((0, "minecraft:potato", 1), (last, "minecraft:beetroot", 1))})
	line()
	# 8 Lightman's Currency traders: stock, price and money live in the world data (lightmanscurrency_trader_data.dat)
	for n, (block, kind) in enumerate((("lightmanscurrency:shelf_biomesoplenty_fir", "item_trader"),
									   ("lightmanscurrency:shelf_2x2_biomesoplenty_fir", "item_trader"),
									   ("lightmanscurrency:card_display_biomesoplenty_fir", "item_trader"),
									   ("lightmanscurrency:card_display_biomesoplenty_fir_blue", "item_trader"),
									   (EC + "lc/create_dd/shelf_smoked", "item_trader"),
									   (EC + "lc/create_dd/shelf_2x2_smoked", "item_trader"),
									   (EC + "lc/create_dd/bookshelf_trader_smoked", "item_trader_book"))):
		sold = "minecraft:book" if kind.endswith("book") else "minecraft:bread"
		add("traders", block, {"CustomTrader": {
			"Type": "lightmanscurrency:" + kind, "TraderBlock": block, "Name": "Wood trader %d" % n,
			"ItemStorage": [{"id": sold, "Count": 100 + n}],
			"Trades": [{"Items": [stack(sold, 2, 0)], "TradeDirection": "SALE", "CustomName1": "", "CustomName2": "",
						"Price": coins(iron=2 + n % 3)}],
			"StoredMoney": [coins(gold=3, copper=1 + n)]}})
	line()
	# 9 signs and item shelves
	SIGN = "supplementaries:%s/hanging_sign_%s"
	for ns, wood in (("create_dd", "smoked"), ("upgrade_aquatic", "river")):
		sign = text("Wood " + wood, "line two", "", "", "")
		sign.update(items((0, "minecraft:cookie", 1)))
		add("hanging sign", "minecraft:stone", None, dy=1, step=0)
		add("hanging sign", SIGN % (ns, wood), sign)
	for ns, wood in (("create_dd", "smoked"), ("upgrade_aquatic", "river")):
		side = {"Active": b(1), "Left": b(0), "Yaw": T(90.0, "f"), "WoodType": "%s:%s" % (ns, wood)}
		post = {"Mimic": {"Name": "minecraft:spruce_fence"}, "SignUp": side, "SignDown": dict(side, Left=b(1), Yaw=T(0.0, "f"))}
		post.update(text("To " + wood, "And back"))
		add("sign post", "supplementaries:sign_post", post)
	for ns, wood in (("create_dd", "smoked"), ("upgrade_aquatic", "river")):
		add("item shelf", "suppsquared:%s/item_shelf_%s" % (ns, wood), items((0, "minecraft:spyglass", 1)))
	line()
	# 10 doors: a tall, a short, a sliding one; each closed and open
	for is_open in ("false", "true"):
		for y, third in enumerate(("lower", "middle", "upper")):
			add("tall door", "dramaticdoors:tall_bop_fir_door[facing=east,hinge=right,open=%s,third=%s]" % (is_open, third),
				dy=y, step=3 if y == 2 else 0)
		add("short door", "dramaticdoors:short_bop_fir_door[facing=south,open=%s]" % is_open)
		for y, half in enumerate(("lower", "upper")):
			add("smoked door", "create_dd:smoked_door[facing=west,hinge=left,open=%s,half=%s]" % (is_open, half),
				dy=y, step=3 if y == 1 else 0)
	return out


# ---- world copies of the cut list

def cuts():
	with open(CUTS, encoding="utf-8") as f:
		rows = [(r["old id"], r["kind"], r["new id"]) for r in csv.DictReader(f)]
	return rows + [("creativedelight:smoked_" + k, "block+item", "creativedelight:oak_" + k)
				   for k in ("fruit_basket", "spice_rack", "tool_rack")]


def sweep():
	"""Every cut block in its default state, 2 apart, no neighbor updates."""
	ids = [o for o, kind, _ in cuts() if "block" in kind]
	return [(X0 + 2 + 2 * (n % 60), FLOOR, Z0 + 100 + 2 * (n // 60), i) for n, i in enumerate(ids)]


def item_chests():
	"""Every cut item in vanilla chests: 27 kinds each, 1 to 5 of each."""
	ids = [o for o, kind, _ in cuts() if "item" in kind]
	out = []
	for c in range(0, len(ids), 27):
		n = c // 27
		out.append((X0 + 2 + 2 * n, FLOOR, Z0 + 122,
					{"Items": [stack(i, 1 + (c + s) % 5, s) for s, i in enumerate(ids[c:c + 27])]}))
	picked = {"tile": {"Drawers": [{"Item": stack("minecraft:cobblestone"), "Count": 321}, {"Item": stack("minecraft:wheat"), "Count": 54}]}}
	out.append((X0 + 2 + 2 * len(out), FLOOR, Z0 + 122,
				{"Items": [stack("everycomp:sd/create_dd/smoked_full_drawers_2", 1, 0, picked),
						   stack("everycomp:sd/quark/ancient_full_drawers_2", 1, 1, picked)]}))
	return out


# ---- six train lanes: smoked and fir in standard, wide and narrow gauge

LANES = [(w + g, m + s, bogey) for w, m in (("S", "railways:track_create_dd_smoked"), ("F", "railways:track_biomesoplenty_fir"))
		 for g, s, bogey in (("N", "", "create:small_bogey"), ("W", "_wide", "railways:wide_doubleaxle_bogey"),
							 ("G", "_narrow", "railways:narrow_small_bogey"))]


def lane_cmds():
	"""x leg X..X+14 at z Z, z leg Z+10..Z+26 at X+24, on wide gauge 6 blocks shorter each, as its curve needs a radius of 16
	(r1228b) (the curve between them is a bot's: d_wood_before.qb), two stations,
	a one-bogey train at the west one, its computer. The first lane's train carries a smoked chest and smoked planks."""
	out = []
	for n, (name, track, bogey) in enumerate(LANES):
		x, z, y = LANE_X + 48 * n, Z0 + 10, FLOOR
		cut = 6 if track.endswith("_wide") else 0
		out += ["fill %d %d %d %d %d %d %s[shape=xo]" % (x, y, z, x + 14 - cut, y, z, track),
				"fill %d %d %d %d %d %d %s[shape=zo]" % (x + 24, y, z + 10 + cut, x + 24, y, z + 26, track),
				"setblock %d %d %d create:track_station{TargetTrack:{X:0,Y:0,Z:4},TargetDirection:1b}" % (x + 2, y, z - 4),
				"setblock %d %d %d create:track_station{TargetTrack:{X:4,Y:0,Z:0},TargetDirection:0b}" % (x + 20, y, z + 24),
				"setblock %d %d %d %s[axis=x]" % (x + 3, y + 1, z, bogey),
				"fill %d %d %d %d %d %d minecraft:slime_block" % (x + 2, y + 2, z, x + 4, y + 2, z),
				"setblock %d %d %d create:controls[facing=east]" % (x + 2, y + 3, z),
				"setblock %d %d %d create:blaze_burner[blaze=smouldering]" % (x + 3, y + 3, z),
				"setblock %d %d %d create:controls[facing=west]" % (x + 4, y + 3, z)]
		if n == 0:
			out += ["setblock %d %d %d everycomp:q/create_dd/smoked_chest[facing=south]%s"
					% (x + 3, y + 2, z + 1, snbt(items((2, "minecraft:quartz", 22)))),
					"setblock %d %d %d create_dd:smoked_planks" % (x + 4, y + 2, z + 1)]
	return out


PROGRAM = """-- the train is built once; after a restart its schedule goes on by itself
if fs.exists('built') then return end
local s = peripheral.find('Create_Station')
local o = fs.open('out.txt', 'w')
local function t(n, f, ...) local ok, e = pcall(f, ...) o.writeLine(n .. ' ' .. tostring(ok) .. ' ' .. tostring(e)) o.flush() end
local function go(x) return {instruction = {id = 'create:destination', data = {text = x}}, conditions = {{{id = 'create:delay', data = {value = 3, time_unit = 1}}}}} end
t('name', s.setStationName, 'West')
t('mode', s.setAssemblyMode, true)
sleep(1)
t('assemble', s.assemble)
sleep(1)
t('train', s.setTrainName, 'Lane %s')
while not rs.getInput('top') do sleep(0.5) end
t('schedule', s.setSchedule, {cyclic = true, entries = {go('Track Station'), go('West')}})
o.close()
fs.open('built', 'w').close()
"""


def computers(world):
	for n, (name, _, _) in enumerate(LANES):
		d = Path(world) / "computercraft" / "computer" / str(930 + n)
		d.mkdir(parents=True, exist_ok=True)
		(d / "startup.lua").write_text(PROGRAM % name, encoding="utf-8")


def trains(seconds):
	"""`say TRAIN <lane> WEST|EAST` for each train that is there, every 2 s."""
	for _ in range(int(seconds) // 2):
		for n, (name, _, _) in enumerate(LANES):
			x = LANE_X + 48 * n
			for end, bx, bz, dx, dz in (("WEST", x - 2, Z0 + 7, 10, 6), ("EAST", x + 20, Z0 + 27, 8, 13)):
				console(["execute if entity @e[type=create:carriage_contraption,x=%d,y=%d,z=%d,dx=%d,dy=8,dz=%d] run say TRAIN %s %s"
						 % (bx, FLOOR - 1, bz, dx, dz, name, end)])
		time.sleep(1.4)


def commands(group):
	if group == "table":
		out = []
		for _, x, y, z, state, nbt in fixture():
			out.append("cdevtest place %d %d %d %s flags=18" % (x, y, z, state))
			if nbt: out.append("data merge block %d %d %d %s" % (x, y, z, snbt(nbt)))
		return out
	if group == "sweep":
		return ["cdevtest place %d %d %d %s flags=18" % c for c in sweep()]
	if group == "items":
		return ["setblock %d %d %d minecraft:chest%s" % (x, y, z, snbt(nbt)) for x, y, z, nbt in item_chests()]
	if group == "lanes":
		return lane_cmds()
	if group == "computers":
		return ["setblock %d %d %d computercraft:computer_advanced{ComputerId:%d,On:1b}" % (LANE_X + 48 * n + 2, FLOOR, Z0 + 5, 930 + n) for n in range(6)]
	if group == "go":
		return ["setblock %d %d %d minecraft:redstone_block" % (LANE_X + 48 * n + 2, FLOOR + 1, Z0 + 5) for n in range(6)]
	if group in ("marks", "marks2"):
		# after the load: touch every chunk of the area two blocks under the ground, add a trader and a track, so that
		# save-all writes the chunks, the trader data and the track graph again in their new form
		again = group == "marks2"
		stone = "diorite" if again else "andesite"
		return ["fill %d -63 29984 %d -63 30127 minecraft:%s" % (X0, X0 + 127, stone),
				"fill 290192 -63 30000 290495 -63 30047 minecraft:" + stone,
				"setblock %d -60 29988 create:track[shape=xo]" % (290120 + 3 * again),
				'setblock %d -60 29988 lightmanscurrency:shelf_oak{CustomTrader:{Type:"lightmanscurrency:item_trader",'
				'TraderBlock:"lightmanscurrency:shelf_oak",Name:"Marker"}}' % (290110 + 3 * again)]
	sys.exit("unknown group " + group)


# ---- reading a saved world

TYPES = {1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}


def nbt(d, i, t):
	if t in TYPES:
		s = struct.calcsize(TYPES[t]); return struct.unpack_from(TYPES[t], d, i)[0], i + s
	if t == 8:
		n = struct.unpack_from(">H", d, i)[0]; return d[i + 2:i + 2 + n].decode("utf8", "replace"), i + 2 + n
	if t == 9:
		et, n = d[i], struct.unpack_from(">i", d, i + 1)[0]; i += 5; out = []
		for _ in range(n):
			v, i = nbt(d, i, et); out.append(v)
		return out, i
	if t == 10:
		out = {}
		while True:
			tt = d[i]; i += 1
			if tt == 0: return out, i
			n = struct.unpack_from(">H", d, i)[0]; name = d[i + 2:i + 2 + n].decode("utf8", "replace")
			out[name], i = nbt(d, i + 2 + n, tt)
	if t in (7, 11, 12):
		n = struct.unpack_from(">i", d, i)[0]; f = {7: "b", 11: "i", 12: "q"}[t]
		return list(struct.unpack_from(">%d%s" % (n, f), d, i + 4)), i + 4 + n * struct.calcsize(">" + f)
	raise ValueError("nbt type %d" % t)


def root(raw):
	return nbt(raw, 3 + struct.unpack_from(">H", raw, 1)[0], 10)[0]


def dat(path):
	raw = Path(path).read_bytes()
	return root(zlib.decompress(raw, 47) if raw[:2] == b"\x1f\x8b" else raw)


def chunks(world):
	for path in sorted(glob.glob(os.path.join(world, "region", "*.mca"))):
		rx, rz = map(int, re.search(r"r\.(-?\d+)\.(-?\d+)\.mca$", path).groups())
		if not any(a <= rx * 512 + 511 and rx * 512 <= c and q <= rz * 512 + 511 and rz * 512 <= e for a, q, c, e in BOXES): continue
		data = Path(path).read_bytes()
		for k in range(1024):
			cx, cz = rx * 32 + (k & 31), rz * 32 + (k >> 5)
			if not any(a >> 4 <= cx <= c >> 4 and q >> 4 <= cz <= e >> 4 for a, q, c, e in BOXES): continue
			off = int.from_bytes(data[k * 4:k * 4 + 3], "big") * 4096
			if not off: continue
			n, kind = struct.unpack_from(">iB", data, off)
			if kind != 2: raise ValueError("chunk %d %d of %s: compression %d is not read" % (cx, cz, path, kind))
			yield cx, cz, root(zlib.decompress(data[off + 5:off + 4 + n]))


def snapshot(world):
	snap = {"chunks": 0, "blocks": {}, "be": {}, "bots": {}, "traders": {}, "tracks": None}
	for cx, cz, c in chunks(world):
		snap["chunks"] += 1
		for sec in c.get("sections") or []:
			states = sec.get("block_states") or {}
			pal, base = states.get("palette") or [], sec.get("Y", 0) * 16
			if base + 15 < FLOOR or not pal or all(p["Name"] == "minecraft:air" for p in pal): continue
			names = [(p["Name"], p.get("Properties") or {}) for p in pal]
			bits = max(4, (len(pal) - 1).bit_length()); per, mask = 64 // bits, (1 << bits) - 1
			data = states.get("data")
			for k in range(4096):
				v = (data[k // per] >> (k % per * bits)) & mask if data and len(pal) > 1 else 0
				y = base + (k >> 8)
				if y < FLOOR or names[v][0] == "minecraft:air": continue
				snap["blocks"]["%d %d %d" % (cx * 16 + (k & 15), y, cz * 16 + ((k >> 4) & 15))] = names[v]
		for e in c.get("block_entities") or []:
			key = "%d %d %d" % (e["x"], e["y"], e["z"])
			snap["be"][key] = {k: v for k, v in e.items() if k not in ("x", "y", "z", "keepPacked")}
	for who in BOTS:
		path = os.path.join(world, "playerdata", str(uuid.UUID(bytes=hashlib.md5(("OfflinePlayer:" + who).encode()).digest(), version=3)) + ".dat")
		if os.path.exists(path): snap["bots"][who] = {k: dat(path).get(k) for k in ("Inventory", "EnderItems")}
	path = os.path.join(world, "data", "lightmanscurrency_trader_data.dat")
	if os.path.exists(path):
		for t in dat(path)["data"].get("TraderData") or []:
			if t.get("Name", "").startswith("Wood trader"): snap["traders"][t["Name"]] = t
	path = os.path.join(world, "data", "create_tracks.dat")
	if os.path.exists(path): snap["tracks"] = dat(path)["data"]
	return snap


# ---- comparing

RETYPE = {"q_chest": "quark:variant_chest", "q_trapped_chest": "quark:variant_trapped_chest", "hc_cupboard_1": "handcrafted:storage",
		  "hc_counter_1": "handcrafted:counter", "hc_shelf_1": "handcrafted:shelf", "hc_bench": "handcrafted:wooden_bench"}
RETYPE.update({"hc_" + k: "handcrafted:" + k for k in ("desk", "nightstand", "side_table", "table", "chair", "couch", "dining_bench", "fancy_bed")})
RETYPE.update({"sd_%s_drawers_%d" % (s, n): "storagedrawers:standard_drawers_%d" % n for s in ("full", "half") for n in (1, 2, 4)})
RETYPE = {"everycomp:" + k: v for k, v in RETYPE.items()}
# sliding door block entity and property: oak has neither
DROPPED_BE = {"create_dd:sliding_door"}
DROPPED_PROPS = {"visible"}
WOODS = {"create_dd:smoked", "create_dd:rubber", "create_dd:spirit", "create_dd:rose", "upgrade_aquatic:river"}


class Compare:
	def __init__(self):
		self.ids = {o: n for o, _, n in cuts()}
		self.bad, self.note, self.ok = [], [], 0

	def check(self, good, what):
		if good: self.ok += 1
		else: self.bad.append(what)

	def value(self, old, key=None):
		"""What the string old must read after the cut."""
		if key == "Material" and re.match(r"(create_dd|biomesoplenty):", old):
			return "railways:oak" + (re.search(r"_(wide|narrow)$", old) or [""])[0]
		if key == "WoodType" and old in WOODS: return "minecraft:oak"
		return self.ids.get(old, old)

	def tree(self, old, new, where, key=None):
		if isinstance(old, dict) and isinstance(new, dict):
			for k in old:
				if k not in new: self.check(False, "%s.%s is gone (was %s)" % (where, k, short(old[k])))
				else: self.tree(old[k], new[k], where + "." + k, k)
			for k in new:
				if k not in old: self.note.append("%s.%s is new: %s" % (where, k, short(new[k])))
		elif isinstance(old, list) and isinstance(new, list):
			self.check(len(old) == len(new), "%s: %d entries, were %d" % (where, len(new), len(old)))
			for n, (a, c) in enumerate(zip(old, new)): self.tree(a, c, "%s[%d]" % (where, n), key)
		elif isinstance(old, str):
			self.check(new == self.value(old, key), "%s: %s, expected %s (was %s)" % (where, short(new), short(self.value(old, key)), short(old)))
		else:
			self.check(old == new, "%s: %s, was %s" % (where, short(new), short(old)))

	def run(self, old, new):
		self.check(new["chunks"] == old["chunks"], "chunks read: %d, were %d" % (new["chunks"], old["chunks"]))
		moving = {k for k, (i, _) in old["blocks"].items() if lane(k) and "track_" not in i or i == "create:track_station"}
		for pos, (i, props) in old["blocks"].items():
			if pos in moving: continue
			got = new["blocks"].get(pos)
			want = self.ids.get(i, i)
			if got is None or got[0] != want:
				self.check(False, "%s: %s, expected %s (was %s)" % (pos, got and got[0], want, i)); continue
			drop = DROPPED_PROPS if i in self.ids else set()
			lost = {k: v for k, v in props.items() if k not in drop and got[1].get(k) != v}
			self.check(not lost, "%s %s: state %s, was %s" % (pos, want, {k: got[1].get(k) for k in lost}, lost))
		for pos, (i, _) in new["blocks"].items():
			if pos not in old["blocks"] and not lane(pos): self.check(False, "%s: %s where nothing was" % (pos, i))
		for pos, was in old["be"].items():
			if pos in moving or int(pos.split()[1]) < FLOOR: continue
			got, kind = new["be"].get(pos), was.get("id")
			if kind in DROPPED_BE and old["blocks"][pos][0] in self.ids:
				self.check(got is None, "%s: %s still has a block entity" % (pos, kind)); continue
			cut = old["blocks"].get(pos, ("", 0))[0] in self.ids
			want = RETYPE.get(kind, kind) if cut else kind
			if got is None: self.check(False, "%s: block entity %s is gone" % (pos, kind)); continue
			self.check(got.get("id") == want, "%s: block entity %s, expected %s (was %s)" % (pos, got.get("id"), want, kind))
			self.tree({k: v for k, v in was.items() if k != "id"}, {k: v for k, v in got.items() if k != "id"}, pos + " " + want)
		for who, was in old["bots"].items():
			self.tree(was, new["bots"].get(who, {}), who)
		for name, was in old["traders"].items():
			got = new["traders"].get(name)
			if got is None: self.check(False, "trader data of %s is gone" % name); continue
			self.tree({k: v for k, v in was.items() if k != "Logger"}, got, name)
		if old["tracks"]: self.tracks(old["tracks"], new["tracks"] or {})
		return self

	def tracks(self, old, new):
		"""The graph is written in no fixed order and trains move: counts and materials only."""
		for key in ("RailGraphs", "Trains"):
			a, c = old.get(key) or [], new.get(key) or []
			self.check(len(c) >= len(a), "create_tracks.dat %s: %d, were %d" % (key, len(c), len(a)))
		count = lambda t: sorted(self.value(m, "Material") for m in strings(t.get("RailGraphs"), "Material"))
		a, c = count(old), sorted(strings(new.get("RailGraphs"), "Material"))
		lost = list(a)
		for m in c:
			if m in lost: lost.remove(m)
		self.check(not lost, "create_tracks.dat curve materials: %d gone, e.g. %s" % (len(lost), lost[:3]))
		for s in strings(new.get("RailGraphs")):
			if s in self.ids or re.match(r"(create_dd|biomesoplenty):", s): self.check(False, "create_tracks.dat still names " + s)
		left = sorted({s for s in strings(new.get("Trains")) if s in self.ids})
		self.check(not left, "a train still carries " + ", ".join(left[:5]))
		for s in sorted({s for s in strings(new.get("Trains")) if s in RETYPE}):
			self.note.append("a train's saved contraption keeps the old block entity id %s (it is retyped each time it is read)" % s)


def lane(pos):
	return int(pos.split()[0]) >= 290192


def strings(v, key=None, at=None):
	if isinstance(v, dict):
		for k, x in v.items(): yield from strings(x, key, k)
	elif isinstance(v, list):
		for x in v: yield from strings(x, key, at)
	elif isinstance(v, str) and (key is None or key == at): yield v


def short(v):
	s = v if isinstance(v, str) else json.dumps(v)
	return s if len(s) < 90 else s[:87] + "..."


def missing(want, got, where, key=None):
	"""Differences between known contents and a save; got may hold more keys."""
	if isinstance(want, dict):
		if not isinstance(got, dict): return ["%s: %s" % (where, short(got))]
		return [m for k, v in want.items() for m in (missing(v, got[k], where + "." + k, k) if k in got else ["%s.%s missing" % (where, k)])]
	if isinstance(want, list):
		if not isinstance(got, list) or len(got) != len(want): return ["%s: %s entries, placed %d" % (where, len(got) if isinstance(got, list) else got, len(want))]
		return [m for n, (a, c) in enumerate(zip(want, got)) for m in missing(a, c, "%s[%d]" % (where, n), key)]
	return [] if want == got else ["%s: %s, placed %s" % (where, short(got), short(want))]


def known(snap):
	c = Compare()
	for group, x, y, z, state, data in fixture():
		pos = "%d %d %d" % (x, y, z)
		i, _, props = state.partition("[")
		got = snap["blocks"].get(pos)
		if not got or got[0] != i: c.check(False, "%s %s: %s, placed %s" % (group, pos, got and got[0], i)); continue
		want = dict(p.split("=") for p in props.rstrip("]").split(",") if p)
		c.check(all(got[1].get(k) == v for k, v in want.items()), "%s %s: state %s, placed %s" % (group, pos, got[1], want))
		if not data: continue
		data = plain(data)
		if "CustomTrader" in data:
			trader = snap["traders"].get(data["CustomTrader"]["Name"])
			diff = missing(data["CustomTrader"], trader, "%s %s" % (group, pos)) if trader else ["%s %s: no trader data" % (group, pos)]
		else:
			diff = missing(data, snap["be"].get(pos), "%s %s" % (group, pos))
		c.ok += not diff; c.bad += diff
	for x, y, z, i in sweep():
		got = snap["blocks"].get("%d %d %d" % (x, y, z))
		c.check(got and got[0] == i, "sweep %d %d %d: %s, placed %s" % (x, y, z, got and got[0], i))
	for x, y, z, data in item_chests():
		diff = missing(plain(data), snap["be"].get("%d %d %d" % (x, y, z)), "items %d %d %d" % (x, y, z))
		c.ok += not diff; c.bad += diff
	c.check(set(snap["bots"]) == set(BOTS), "bots saved: %s" % sorted(snap["bots"]))
	tracks = snap["tracks"] or {}
	c.check(len(tracks.get("Trains") or []) == len(LANES), "trains: %d, built %d" % (len(tracks.get("Trains") or []), len(LANES)))
	found = set(strings(tracks.get("RailGraphs"), "Material"))
	for _, track, _ in LANES:
		m = track.replace("railways:track_create_dd_", "create_dd:").replace("railways:track_biomesoplenty_", "biomesoplenty:")
		c.check(m in found, "no curve of %s in create_tracks.dat (has %s)" % (m, sorted(found)))
	return c


# ---- output

def console(lines):
	with open("in.fifo", "w") as f:
		for line in lines:
			f.write(line + "\n"); f.flush()
			time.sleep(0.05)


def report(c, what, to_console):
	for line in c.note: print("NOTE", line)
	for line in c.bad: print("BAD", line)
	total = "%s ok=%d bad=%d notes=%d" % (what, c.ok, len(c.bad), len(c.note))
	print(total)
	if to_console: console(["say [qshell] BAD " + short(x) for x in c.bad[:25]] + ["say [qshell] " + total])
	return 1 if c.bad else 0


def synthetic():
	"""A before snapshot of the fixture as a save would hold it (selftest)."""
	snap = {"chunks": 1, "blocks": {}, "be": {}, "bots": {w: {"Inventory": [plain(stack("create_dd:smoked_planks", 17, 0))], "EnderItems": []} for w in BOTS},
			"traders": {}, "tracks": {"RailGraphs": [{"Nodes": [{"Connections": [{"Material": m} for m in (
				"create_dd:smoked", "create_dd:smoked_wide", "create_dd:smoked_narrow", "biomesoplenty:fir", "biomesoplenty:fir_wide", "biomesoplenty:fir_narrow")]}]}],
				"Trains": [{}] * len(LANES)}}
	kinds = {"q/create_dd/smoked_chest": "everycomp:q_chest", "sd/create_dd/smoked_full_drawers_1": "everycomp:sd_full_drawers_1",
			 "hc/create_dd/smoked_drawer_4": "everycomp:hc_cupboard_1"}
	for _, x, y, z, state, data in fixture():
		pos, (i, _, props) = "%d %d %d" % (x, y, z), state.partition("[")
		snap["blocks"][pos] = (i, dict(p.split("=") for p in props.rstrip("]").split(",") if p))
		if data and "CustomTrader" in data:
			t = plain(data["CustomTrader"]); snap["traders"][t["Name"]] = t; data = {"TraderID": 1}
		if data: snap["be"][pos] = dict(plain(data), id=kinds.get(i.replace("everycomp:", ""), "x:" + i.split(":")[1]))
	for x, y, z, i in sweep(): snap["blocks"]["%d %d %d" % (x, y, z)] = (i, {})
	for x, y, z, data in item_chests():
		snap["blocks"]["%d %d %d" % (x, y, z)] = ("minecraft:chest", {}); snap["be"]["%d %d %d" % (x, y, z)] = dict(plain(data), id="minecraft:chest")
	return json.loads(json.dumps(snap))


def selftest():
	fails = []
	old = synthetic()
	k = known(old)
	if k.bad: fails.append("known: %s" % k.bad[:3])
	base = json.dumps(old)
	# the after save, by plain text replacement (longest id first): not the comparison's own code
	after = base
	for o, _, n in sorted(cuts(), key=lambda r: -len(r[0])): after = after.replace('"%s"' % o, '"%s"' % n)
	for o, n in (("create_dd:smoked", "minecraft:oak"), ("upgrade_aquatic:river", "minecraft:oak")):
		after = after.replace('"WoodType": "%s"' % o, '"WoodType": "%s"' % n)
	for o in ("create_dd:smoked", "biomesoplenty:fir"):
		for g in ("", "_wide", "_narrow"): after = after.replace('"Material": "%s%s"' % (o, g), '"Material": "railways:oak%s"' % g)
	for o, n in (("q_chest", "quark:variant_chest"), ("sd_full_drawers_1", "storagedrawers:standard_drawers_1"), ("hc_cupboard_1", "handcrafted:storage")):
		after = after.replace('"everycomp:%s"' % o, '"%s"' % n)
	good = Compare().run(old, json.loads(after))
	if good.bad: fails.append("a good save: %s" % good.bad[:5])
	same = Compare().run(old, json.loads(base))
	if not same.bad: fails.append("nothing swapped passes")

	def broken(what, edit):
		new = json.loads(after); edit(new)
		if not Compare().run(old, new).bad: fails.append(what + " passes")
	at = {g: "%d %d %d" % (x, y, z) for g, x, y, z, _, nb in reversed(fixture()) if nb}
	broken("a lost item", lambda s: s["be"][at["chest"]]["Items"].pop())
	broken("a changed count", lambda s: s["be"][at["storage drawers"]]["Drawers"][0].update(Count=1))
	broken("a lost lock", lambda s: s["be"][at["storage drawers"]].pop("Lock"))
	broken("a changed text", lambda s: s["be"][at["sign post"]]["TextHolder"].update(Text1="{}"))
	broken("lost money", lambda s: s["traders"]["Wood trader 0"].update(StoredMoney=[]))
	broken("a changed price", lambda s: s["traders"]["Wood trader 1"]["Trades"][0]["Price"]["Value"][0].update(Amount=9))
	broken("an old block entity type", lambda s: s["be"][at["chest"]].update(id="everycomp:q_chest"))
	broken("a gauge change", lambda s: s["tracks"]["RailGraphs"][0]["Nodes"][0]["Connections"][1].update(Material="railways:oak"))
	broken("a changed kept block", lambda s: s["blocks"].update({at["kept"]: ["quark:oak_chest", {"facing": "north"}]}))
	broken("a turned door", lambda s: next(v for v in s["blocks"].values() if "tall_oak_door" in v[0])[1].update(open="maybe"))
	broken("a lost stack in a bot", lambda s: s["bots"]["wdbot"].update(Inventory=[]))
	broken("a lost train", lambda s: s["tracks"]["Trains"].pop())
	broken("a gone block", lambda s: s["blocks"].pop(at["containers"]))
	for f in fails: print("FAIL", f)
	print("selftest: %d table commands, %d sweep, %d item chests, %d lane; %s"
		  % (len(commands("table")), len(commands("sweep")), len(commands("items")), len(commands("lanes")), "FAIL" if fails else "ok"))
	return 1 if fails else 0


def level(world):
	if world != "@": return world
	return next(l.split("=", 1)[1].strip() for l in open("server.properties") if l.startswith("level-name="))


def main(a):
	to_console = "--console" in a
	a = [x for x in a if x != "--console"]
	if a[:1] == ["selftest"]: return selftest()
	if len(a) == 2 and a[0] == "commands": print("\n".join(commands(a[1]))); return 0
	if len(a) == 2 and a[0] == "count": print(len(commands(a[1]))); return 0
	if len(a) == 2 and a[0] == "feed": console(commands(a[1])); print(len(commands(a[1])), "commands sent"); return 0
	if len(a) == 2 and a[0] == "computers": computers(level(a[1])); return 0
	if len(a) == 2 and a[0] == "trains": trains(a[1]); return 0
	if len(a) == 3 and a[0] == "snapshot":
		world = level(a[1])
		if not os.path.isdir(os.path.join(world, "region")): sys.exit("no region folder in " + world)
		snap = snapshot(world)
		Path(a[2]).parent.mkdir(parents=True, exist_ok=True)
		Path(a[2]).write_text(json.dumps(snap, indent=0), encoding="utf-8")
		print("snapshot: %d chunks, %d blocks, %d block entities, %d traders, %d bots" % (
			snap["chunks"], len(snap["blocks"]), len(snap["be"]), len(snap["traders"]), len(snap["bots"])))
		return 0 if snap["chunks"] else 1
	load = lambda p: json.loads(Path(p).read_text(encoding="utf-8"))
	if len(a) == 2 and a[0] == "known": return report(known(load(a[1])), "known", to_console)
	if len(a) == 3 and a[0] == "compare": return report(Compare().run(load(a[1]), load(a[2])), "compare", to_console)
	sys.exit(__doc__)


if __name__ == "__main__":
	sys.exit(main(sys.argv[1:]))
