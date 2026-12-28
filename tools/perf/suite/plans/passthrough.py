# SPDX-License-Identifier: GPL-3.0-only
"""Pass-through blocks, PT- (feature_writeup/plans_archive/plan_passthrough.md 7.2; perf_suite.md 5.1). Flat lab. Every scene
is measured with [surface.passthrough] on (a, c) and off (b, d), set over RCON with /cdevbench passthrough enabled
(Creative Devtools). PT01 to PT03 keep one herd on one site and switch in place, on, off, on, off: the repeats show the
noise. PT04 (items hang or fall by the switch at the throw) and PT05, PT06 use a fresh site per window. Budget (plan
7.2): under 0.5 ms added mean tick time at 500 affected entities.

    python3 tools/perf/suite/perf_suite.py plan passthrough --check-ids      dry print, no server
    setsid nohup python3 tools/perf/suite/perf_suite.py run passthrough pt3 > /dev/null 2>&1 &

A row counts only when its probe shows the switch as in the title, "Test passed" for every block check and the full
mob or item count. Run pt2 had no such probe and built before its chunks were loaded, so its scenes are not proven.
--scale is not used.
"""
import followup as F
from builders import FLAT_Y, walls, summon_scatter, gamerules_fixed

CORN_LOW = "corn_delight:corn_crop[age=7,upper=false]"
CORN_TOP = "corn_delight:corn_crop[age=7,upper=true]"
FARMLAND = "minecraft:farmland[moisture=7]"
WHEAT = "minecraft:wheat[age=7]"
ITEMS = ["minecraft:cobblestone", "minecraft:wheat_seeds", "minecraft:string", "minecraft:bone",
		 "minecraft:arrow", "minecraft:apple", "minecraft:dirt", "minecraft:stick"]
STATE = "cdevbench passthrough enabled"
Y = FLAT_Y


def switch(on):
	return [f"{STATE} {'true' if on else 'false'}"]


def field(x0, z0, x1, z1, low, top=None):
	"""Farmland at the surface, the crop on it (and its top block for a two-block crop)."""
	out = [f"fill {x0} {Y - 1} {z0} {x1} {Y - 1} {z1} {FARMLAND}", f"fill {x0} {Y} {z0} {x1} {Y} {z1} {low}"]
	if top:
		out.append(f"fill {x0} {Y + 1} {z0} {x1} {Y + 1} {z1} {top}")
	return out


def corners(x0, y, z0, x1, z1, block):
	return [f"execute if block {x} {y} {z} {block}" for x in (x0, x1) for z in (z0, z1)]


def cows(x, z):
	"""200 cows penned in a 32x32 corn field."""
	return (field(x - 16, z - 16, x + 15, z + 15, CORN_LOW, CORN_TOP)
			+ walls(x - 17, z - 17, x + 16, z + 16, Y, "minecraft:oak_fence", 2)
			+ summon_scatter(["minecraft:cow"], 200, x - 16, z - 16, x + 15, z + 15, Y))


def cows_ok(x, z):
	return corners(x - 16, Y + 1, z - 16, x + 15, z + 15, "corn_delight:corn_crop") + ["execute if entity @e[type=cow]"]


def farmers(x, z):
	"""50 farmer villagers in a ripe wheat field, a composter (their job site) each inside the fence."""
	nbt = '{PersistenceRequired:1b,VillagerData:{profession:"minecraft:farmer",level:2,type:"minecraft:plains"}}'
	cmds = field(x - 16, z - 16, x + 15, z + 15, WHEAT) + walls(x - 18, z - 18, x + 17, z + 17, Y, "minecraft:oak_fence", 2)
	for i in range(50):
		row, off = divmod(i, 32)
		cmds.append(f"setblock {x - 16 + off} {Y} {z - 17 if row == 0 else z + 16} minecraft:composter")
	return cmds + summon_scatter(["minecraft:villager"], 50, x - 16, z - 16, x + 15, z + 15, Y, nbt=nbt)


def farmers_ok(x, z):
	return corners(x - 16, Y, z - 16, x + 15, z + 15, "minecraft:wheat") + ["execute if entity @e[type=!player]"]


def zombies(x, z):
	"""100 zombies inside a 9x9x5 cobweb block, roofed (no sun)."""
	return ([f"fill {x - 5} {Y - 1} {z - 5} {x + 5} {Y + 5} {z + 5} minecraft:stone hollow",
			 f"fill {x - 4} {Y} {z - 4} {x + 4} {Y + 4} {z + 4} minecraft:cobweb"]
			+ summon_scatter(["minecraft:zombie"], 100, x - 4, z - 4, x + 4, z + 4, Y + 1))


def zombies_ok(x, z):
	return corners(x - 4, Y + 2, z - 4, x + 4, z + 4, "minecraft:cobweb") + ["execute if entity @e[type=zombie]"]


def items(x, z):
	"""500 items thrown down into a 25x20 web slab, 3 deep: they stick (on) or fall through (off)."""
	cmds = [f"fill {x - 13} {Y + 2} {z - 10} {x + 12} {Y + 4} {z + 10} minecraft:cobweb"]
	for i in range(500):
		cmds.append(f'summon item {x - 12 + i % 25 + 0.5} {Y + 8} {z - 10 + i // 25 + 0.5} {{Item:{{id:"{ITEMS[i % 8]}",'
					f'Count:1b}},Age:-32768s,PickupDelay:32767s,Motion:[0.0d,-0.6d,0.0d]}}')
	return cmds


def items_ok(x, z):
	return corners(x - 13, Y + 3, z - 10, x + 12, z + 10, "minecraft:cobweb") + [
		"execute if entity @e[type=item]",
		# held in the webs, not on the ground under them
		f"execute if entity @e[type=item,x={x - 14},y={Y + 1.5},z={z - 11},dx=28,dy=4,dz=23]"]


def arrows(x, z):
	"""100 arrows a second into a 9x9x9 web block (five repeating command blocks); in the surrounded middle they hang
	(on), else they cross and stick in the stone behind (off). Pickable, so the life and per-chunk cap run too."""
	cmds = [f"fill {x - 4} {Y} {z - 4} {x + 4} {Y + 8} {z + 4} minecraft:cobweb",
			f"fill {x + 6} {Y} {z - 6} {x + 6} {Y + 10} {z + 6} minecraft:stone"]
	for i in range(5):
		ay, az = Y + 2 + i, z - 2 + i
		inner = f"summon arrow {x - 8} {ay + 0.5} {az + 0.5} {{pickup:1b,Motion:[2.0d,0.0d,0.0d]}}"
		cmds.append(f"setblock {x - 10} {ay} {az} minecraft:repeating_command_block[facing=up]"
					f"{{auto:1b,Command:\"{inner}\"}}")
	return cmds


def arrows_ok(x, z):
	return corners(x - 4, Y + 4, z - 4, x + 4, z + 4, "minecraft:cobweb") + ["execute if entity @e[type=arrow]"]


def arrows_stop(x, z):
	return [f"fill {x - 10} {Y} {z - 6} {x - 10} {Y + 10} {z + 6} minecraft:air", "kill @e[type=arrow]"]


def strip(x, z):
	"""One bot walking a straight line through a 16x96 corn strip, about 25 s."""
	return field(x - 8, z - 48, x + 7, z + 47, CORN_LOW, CORN_TOP)


def strip_ok(x, z):
	return corners(x - 8, Y + 1, z - 48, x + 7, z + 47, "corn_delight:corn_crop")


def walk(x, z):
	return [f"pbot path bot1 {x} {Y} {z + 50} 0.2"]


def row(sid, title, on, k, checks, **extra):
	out = dict(id=sid, title=f"{title} (pass-through {'on' if on else 'off'})", features=["passthrough"], **extra)
	first = out.get("setup") or (lambda ctx: [])
	out["setup"] = lambda ctx: switch(on) + first(ctx)
	out["probe"] = lambda ctx: [STATE] + checks(*ctx.site(k))
	return out


def in_place(sid, title, k, half, build, checks, kill, stand, settle=45):
	"""One herd, four windows: on, off, on, off. settle: until the herd's cost is level (200 cows need minutes: pt3)."""
	rows = []
	for i, suffix in enumerate("abcd"):
		extra = dict(keep_bots=True, jfr=True, settle=8, measure=60)
		if i == 0:
			extra = F.scene(k, half, build, stand=stand, settle=settle, measure=60)
		if i == 3:
			extra["teardown"] = [kill]
		rows.append(row(sid + suffix, title, i % 2 == 0, k, checks, **extra))
	return rows


def fresh(sid, title, k, half, build, checks, stand, suffixes="ab", **fields):
	"""A new site per window: on, off (and again)."""
	return [row(sid + s, title, i % 2 == 0, k + i, checks, **F.scene(k + i, half, build, stand=stand, **fields))
			for i, s in enumerate(suffixes)]


SCENES = [dict(id="PT00", title="baseline: one bot on an empty flat site",
			   **F.scene(0, 16, lambda x, z: [], settle=30, measure=60))]
SCENES += in_place("PT01", "200 cows in a 32x32 corn field", 1, 30, cows, cows_ok, "kill @e[type=cow]", (0, -24), settle=180)
SCENES += in_place("PT02", "50 farmer villagers in a wheat field", 2, 30, farmers, farmers_ok, "kill @e[type=!player]", (0, -24))
SCENES += in_place("PT03", "100 zombies in a 9x9x5 web block", 3, 28, zombies, zombies_ok, "kill @e[type=zombie]", (0, -24))
SCENES += fresh("PT04", "500 items thrown into webs", 4, 28, items, items_ok, (0, -24), "abcd", settle=25, measure=60,
				teardown=["kill @e[type=item]"])
SCENES += fresh("PT05", "100 arrows a second into a web block", 8, 32, arrows, arrows_ok, (0, -30), settle=20, measure=120,
				teardown=arrows_stop)
SCENES += fresh("PT06", "one bot walking through a corn strip", 10, 52, strip, strip_ok, (0, -50), settle=15, measure=25,
				start=walk)
SCENES.append(dict(id="PT99", title="switch back on", setup=lambda ctx: switch(True), settle=2, measure=5, jfr=False,
				   census=False))

GROUPS = [dict(
	id="P", title="flat lab, pass-through scenes (on and off)", world="flat", level="pgP",
	# spawn-animals=false would discard every animal each tick (general.py S); monsters off, zombies are summoned
	props={"difficulty": "normal", "spawn-monsters": "false", "spawn-animals": "true", "enable-command-block": "true"},
	init=lambda ctx: gamerules_fixed(6000) + ["gamerule doMobSpawning false", "gamerule randomTickSpeed 0",
											  "gamerule mobGriefing false", "gamerule doMobLoot false",
											  "gamerule maxEntityCramming 0"],
	scenarios=SCENES)]
