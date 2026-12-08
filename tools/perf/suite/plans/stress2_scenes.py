# SPDX-License-Identifier: GPL-3.0-only
"""Stress round 2 scenes with no round 1 command route (row performance-and-server #39, STRS-40 to STRS-44; site keys
30 to 34). Imported by plans/stress2.py as SCENES_39; ramps and the fault rule as round 1 (plans/stress.py, PFR-3 to
PFR-5). Each scene has a `probe`: console reads after the window that show the scene really ran.

Routes (block ids, states, NBT keys and template offsets read from the jars in mods/, 2026-12-07):

- IE multiblocks (STRS-40 crusher, STRS-41 arc furnace): `place template immersiveengineering:multiblocks/<name>`
  puts the unformed blocks at the origin with no rotation; `/cdevtest use` with the Engineer's Hammer on the trigger
  block's south face forms it (TemplateMultiblock: rotation from NORTH to the clicked side's opposite, so south =
  none; the formed multiblock faces north and its front, with the output, is the south side). Positions below are
  template offsets (IETemplateMultiblock master / trigger, the block entities' energy and output positions).
- IE wires (STRS-42 and the row ends of STRS-43): a non-relay connector takes ONE wire
  (EnergyConnectorBlockEntity.canConnectCable), relays take many. A wire is one `/cdevtest use` on the second
  connector with a copper coil whose NBT already links the first (WireLink: linkingPos {X,Y,Z,index}, linkingDim,
  linkingOffset, linkingTarget {side,hitX,hitY,hitZ}); the fake player's inventory is cleared each call, so the
  two-click route cannot work. Connector `facing` points at the block it is mounted on; its energy side is that face.
- Creative Engineering electrified rows (STRS-43): waxed copper between two LV connectors mounted on its ends, both
  wired to a creative energy source, then the hammer on one end connector (Rows.onHammer) stores the row. A cow on
  each row's top gets Shocked I (live top) every second, which drains the sources.
- Create mixers (STRS-44): mixers are small cogs with no shaft, so a row of 32 meshes along x, driven by a cogwheel on
  a creative motor at its west end; basins 2 below (BasinOperatingBlockEntity.getBasin) hold andesite and iron
  nuggets (create:mixing/andesite_alloy, no heat). Motor last, so the speed change starts the mixers.
"""
import math

from builders import FLAT_Y, stacks_nbt
from stress import strs, ramp, FURNACE, PERSIST

HAMMER = "immersiveengineering:hammer"
CE_SOURCE = "createaddition:creative_energy"  # pushes FE to every side (round 1 STRS-23)
SIDE = {"down": 0, "up": 1, "north": 2, "south": 3, "west": 4, "east": 5}


def coil(x, y, z, side):
	"""A copper wire coil already linked to the LV connector at x y z (clicked on `side`)."""
	return (f"immersiveengineering:wirecoil_copper{{linkingPos:{{X:{x},Y:{y},Z:{z},index:0}},"
			f"linkingDim:'minecraft:overworld',linkingOffset:{{X:0,Y:0,Z:0}},"
			f"linkingTarget:{{side:{SIDE[side]},hitX:0.5f,hitY:0.5f,hitZ:0.5f}}}}")


def wire(a, a_side, b, b_side):
	"""Wire from connector a to connector b: one use of a coil linked to a, on b."""
	return f"cdevtest use {b[0]} {b[1]} {b[2]} held={coil(*a, a_side)} face={b_side}"


def grid(n, x, z, cell_x, cell_z):
	"""Origins of n cells in a square-ish grid centered on x z; returns (origins, half extent)."""
	cols = int(math.ceil(math.sqrt(n)))
	rows = int(math.ceil(n / cols))
	x0, z0 = x - cols * cell_x // 2, z - rows * cell_z // 2
	return [(x0 + (i % cols) * cell_x, z0 + (i // cols) * cell_z) for i in range(n)], \
		max(cols * cell_x, rows * cell_z) // 2 + 6


def ends(items):
	"""First and last (the probe samples)."""
	return [items[0]] if len(items) == 1 else [items[0], items[-1]]


# ---------------------------------------------------------------- STRS-40 IE crushers
# template multiblocks/crusher 5 x 3 x 3 (x, y, z); master (2,1,1), trigger (2,1,2) (a steel fence on the south side);
# energy in at (4,1,1) face up; input: the top layer (y 2) item handler; output: master - (0,1,0) - 2 x facing (north)
# = (2,0,3), in front.

def crusher_layout(ctx, x, z):
	return grid(4 * ctx.scale, x, z, 8, 7)


def ie_crushers(ctx, x, z):
	"""Crushers on creative energy, a chest of cobblestone over a hopper into the top (2.5 items/s, 20 stacks: over
	8 min), a chest at the output. Cobblestone -> gravel, 1600 FE each (immersiveengineering:crusher/cobblestone)."""
	cells, half = crusher_layout(ctx, x, z)
	y = FLAT_Y
	feed = "minecraft:chest" + stacks_nbt("minecraft:cobblestone", 20)
	cmds = []
	for ox, oz in cells:
		cmds += [f"place template immersiveengineering:multiblocks/crusher {ox} {y} {oz}",
				 f"cdevtest use {ox + 2} {y + 1} {oz + 2} held={HAMMER} face=south",
				 f"setblock {ox + 4} {y + 2} {oz + 1} {CE_SOURCE}",
				 f"setblock {ox + 2} {y} {oz + 3} minecraft:chest",
				 f"setblock {ox + 2} {y + 3} {oz + 1} minecraft:hopper[facing=down]",
				 f"setblock {ox + 2} {y + 4} {oz + 1} {feed}"]
	return half, cmds


def ie_crushers_probe(ctx):
	x, z = ctx.site(30)
	cells, _ = crusher_layout(ctx, x, z)
	y = FLAT_Y
	out = []
	for ox, oz in ends(cells):
		out += [f"cdevtest state {ox + 2} {y + 1} {oz + 2}",           # formed: immersiveengineering:crusher
				f"cdevtest energy {ox + 4} {y + 1} {oz + 1} face=up",  # buffer filled by the source
				f"cdevtest inv {ox + 2} {y} {oz + 3}"]                 # gravel out
	return out


# ---------------------------------------------------------------- STRS-41 IE arc furnaces
# template multiblocks/arcfurnace 5 x 5 x 5; master (2,1,2), trigger (2,0,4) (south side); energy in at (1..3,1,0)
# face BACK (north, outside the z 0 wall); main output (2,0,4) + 1 south = (2,0,5); slag output (2,0,0) + 1 north =
# (2,0,-1). Inventory (ContainerHelper "Items"): inputs 0-11, additives 12-15, outputs 16-21, slag 22, electrodes 23-25.

ARC_ITEMS = ("{Items:[" + ",".join(f'{{Slot:{s}b,id:"minecraft:iron_ore",Count:64b}}' for s in range(12)) + ","
			 + ",".join(f'{{Slot:{s}b,id:"immersiveengineering:graphite_electrode",Count:1b}}' for s in (23, 24, 25))
			 + "]}")


def arc_layout(ctx, x, z):
	return grid(2 * ctx.scale, x, z, 9, 10)


def ie_arc_furnaces(ctx, x, z):
	"""Arc furnaces with three graphite electrodes and 12 x 64 iron ore (immersiveengineering:arcfurnace/ore_iron:
	10 s, 102400 FE each, so 512 FE/t per running process), three creative energy blocks on the power inputs, chests
	at the main and slag outputs."""
	cells, half = arc_layout(ctx, x, z)
	y = FLAT_Y
	cmds = []
	for ox, oz in cells:
		cmds += [f"place template immersiveengineering:multiblocks/arcfurnace {ox} {y} {oz}",
				 f"cdevtest use {ox + 2} {y} {oz + 4} held={HAMMER} face=south",
				 f"data merge block {ox + 2} {y + 1} {oz + 2} {ARC_ITEMS}",
				 f"fill {ox + 1} {y + 1} {oz - 1} {ox + 3} {y + 1} {oz - 1} {CE_SOURCE}",
				 f"setblock {ox + 2} {y} {oz + 5} minecraft:chest",
				 f"setblock {ox + 2} {y} {oz - 1} minecraft:chest"]
	return half, cmds


def ie_arc_furnaces_probe(ctx):
	x, z = ctx.site(31)
	cells, _ = arc_layout(ctx, x, z)
	y = FLAT_Y
	out = []
	for ox, oz in ends(cells):
		out += [f"cdevtest state {ox + 2} {y} {oz + 4}",                  # formed: immersiveengineering:arc_furnace
				f"cdevtest energy {ox + 2} {y + 1} {oz} face=north",      # buffer
				f"cdevtest inv {ox + 2} {y} {oz + 5}"]                    # iron ingots out
	return out


# ---------------------------------------------------------------- STRS-42 IE wire networks
# One network (6 wide in x, 18 deep in z): a spine of 9 LV relays 2 apart along z (on the ground, facing down), each
# wired to the next; beside each relay, 2 east, an LV connector mounted on the west face of a furnace heater (facing
# west, its energy side) with a furnace of raw iron east of it; the first heater's place holds the creative energy
# source. 1 source + 8 consumers, 17 wires. The first network is set block by block, the rest cloned from it (a clone
# copies blocks and block entities, not wires), then every network gets its own wires.

NET_W, NET_D, NET_N = 6, 18, 9


def wire_layout(ctx, x, z):
	return grid(2 * ctx.scale, x, z, NET_W, NET_D + 2)


def net_blocks(ox, oz):
	y = FLAT_Y
	cmds = []
	for i in range(NET_N):
		zi = oz + 2 * i
		cmds += [f"setblock {ox} {y} {zi} immersiveengineering:connector_lv_relay[facing=down]",
				 f"setblock {ox + 3} {y} {zi} " + (CE_SOURCE if i == 0 else
												   "immersiveengineering:furnace_heater[facing=west]"),
				 f"setblock {ox + 2} {y} {zi} immersiveengineering:connector_lv[facing=east]"]
		if i:
			cmds.append(f"setblock {ox + 4} {y} {zi} {FURNACE}")
	return cmds


def net_wires(ox, oz):
	y = FLAT_Y
	cmds = []
	for i in range(NET_N):
		zi = oz + 2 * i
		cmds.append(wire((ox, y, zi), "up", (ox + 2, y, zi), "west"))
		if i:
			cmds.append(wire((ox, y, zi - 2), "up", (ox, y, zi), "up"))
	return cmds


def ie_wires(ctx, x, z):
	"""IE LV wire networks feeding furnace heaters: unit 2 networks (2 sources, 16 heaters, 34 wires)."""
	cells, half = wire_layout(ctx, x, z)
	y = FLAT_Y
	(ax, az), rest = cells[0], cells[1:]
	cmds = net_blocks(ax, az)
	cmds += [f"clone {ax} {y} {az} {ax + NET_W - 1} {y} {az + NET_D - 1} {ox} {y} {oz}" for ox, oz in rest]
	for ox, oz in cells:
		cmds += net_wires(ox, oz)
	return half, cmds


def ie_wires_probe(ctx):
	x, z = ctx.site(32)
	cells, _ = wire_layout(ctx, x, z)
	y = FLAT_Y
	out = []
	for ox, oz in ends(cells):
		zl = oz + 2 * (NET_N - 1)  # the far end of the spine
		out += [f"cdevtest energy {ox + 3} {y} {zl} face=west",  # heater fed through 8 relays
				f"cdevtest state {ox + 4} {y} {zl}",              # furnace lit=true (no fuel of its own)
				f"cdevtest inv {ox + 4} {y} {zl}"]                # iron ingots in the result slot
	return out


# ---------------------------------------------------------------- STRS-43 Creative Engineering electrified rows
# Row along x at ground level: source A (creative energy, LV connector on top) | 2 air | end connector (facing east,
# mounted on the row) | 8 waxed copper | end connector (facing west) | 2 air | source B. Each end wired to its source
# (one wire per non-relay connector), then the hammer on the west end. Rows 3 apart in z, 32 per band, bands 20 apart
# in x. Row 0 is set block by block, the rest cloned from it; wires, hammer and cow per row.

ROW_LEN = 8
ROW_W = ROW_LEN + 8  # source, 2 air, end, row, end, 2 air, source
ROW_PER_BAND = 32


def row_layout(ctx, x, z):
	n = 8 * ctx.scale
	bands = int(math.ceil(n / ROW_PER_BAND))
	per = min(n, ROW_PER_BAND)
	x0, z0 = x - bands * (ROW_W + 4) // 2, z - per * 3 // 2
	cells = [(x0 + (i // ROW_PER_BAND) * (ROW_W + 4), z0 + (i % ROW_PER_BAND) * 3) for i in range(n)]
	return cells, max(bands * (ROW_W + 4), per * 3) // 2 + 6


def electrified_rows(ctx, x, z):
	"""Electrified copper rows, both ends wired to creative energy, a Shocked cow on each: unit 8 rows."""
	cells, half = row_layout(ctx, x, z)
	y = FLAT_Y
	(ax, az), rest = cells[0], cells[1:]
	cmds = [f"setblock {ax} {y} {az} {CE_SOURCE}",
			f"setblock {ax} {y + 1} {az} immersiveengineering:connector_lv[facing=down]",
			f"setblock {ax + 3} {y} {az} immersiveengineering:connector_lv[facing=east]",
			f"fill {ax + 4} {y} {az} {ax + 3 + ROW_LEN} {y} {az} minecraft:waxed_copper_block",
			f"setblock {ax + 4 + ROW_LEN} {y} {az} immersiveengineering:connector_lv[facing=west]",
			f"setblock {ax + ROW_W - 1} {y} {az} {CE_SOURCE}",
			f"setblock {ax + ROW_W - 1} {y + 1} {az} immersiveengineering:connector_lv[facing=down]"]
	cmds += [f"clone {ax} {y} {az} {ax + ROW_W - 1} {y + 1} {az} {ox} {y} {oz}" for ox, oz in rest]
	for ox, oz in cells:
		w, e = ox + 3, ox + 4 + ROW_LEN
		cmds += [wire((ox, y + 1, oz), "up", (w, y, oz), "west"),
				 wire((ox + ROW_W - 1, y + 1, oz), "up", (e, y, oz), "east"),
				 f"cdevtest use {w} {y} {oz} held={HAMMER} face=west"]
	# cows last: a row is live by the time one lands on it
	cmds += [f"summon minecraft:cow {ox + 4 + ROW_LEN / 2} {y + 1} {oz + 0.5} {PERSIST}" for ox, oz in cells]
	return half, cmds


def electrified_rows_probe(ctx):
	x, z = ctx.site(33)
	cells, _ = row_layout(ctx, x, z)
	y = FLAT_Y
	out = []
	for ox, oz in ends(cells):
		at = f"execute positioned {ox + 4 + ROW_LEN / 2} {y + 1} {oz + 0.5} run data get entity " \
			 f"@e[type=minecraft:cow,tag=strs,limit=1,sort=nearest]"
		out += [f"{at} ActiveEffects",                                         # creativecommon:shocked, amplifier 0
				f"{at} Pos",                                                   # still on the row
				f"cdevtest energy {ox} {y + 1} {oz} face=down"]                # source connector buffer
	return out


# ---------------------------------------------------------------- STRS-44 Create mixers over basins

MIX_ROW = 32
BASIN = ('create:basin{InputItems:{Size:9,Items:['
		 + ",".join(f'{{Slot:{s},id:"minecraft:andesite",Count:64b}}' for s in range(4)) + ","
		 + ",".join(f'{{Slot:{s},id:"minecraft:iron_nugget",Count:64b}}' for s in range(4, 8)) + "]}}")


def mixer_layout(ctx, x, z):
	rows = ctx.scale
	x0, z0 = x - MIX_ROW // 2, z - rows  # rows 2 apart: no two rows' mixers mesh
	return [(x0, z0 + 2 * r) for r in range(rows)], max(MIX_ROW // 2 + 2, rows) + 6


def create_mixers(ctx, x, z):
	"""Rows of 32 mechanical mixers (meshed small cogs) over basins of andesite and iron nuggets (256 andesite alloy
	each), a cogwheel on a creative motor (32 RPM) at each row's west end: unit 32 mixers. The mixer needs Create's
	medium speed (MechanicalMixerBlock min level MEDIUM, server config mediumSpeed 30): at the motor's default 16 RPM it
	turns but never starts a recipe (Running:0b), so the motor is set to 32 (ScrollValue)."""
	rows, half = mixer_layout(ctx, x, z)
	y = FLAT_Y
	cmds = []
	for x0, zr in rows:
		cmds += [f"fill {x0} {y} {zr} {x0 + MIX_ROW - 1} {y} {zr} {BASIN}",
				 f"fill {x0} {y + 2} {zr} {x0 + MIX_ROW - 1} {y + 2} {zr} create:mechanical_mixer",
				 f"setblock {x0 - 1} {y + 2} {zr} create:cogwheel[axis=y]",
				 f"setblock {x0 - 1} {y + 1} {zr} create:creative_motor[facing=up]{{ScrollValue:32}}"]
	return half, cmds


def create_mixers_probe(ctx):
	x, z = ctx.site(34)
	rows, _ = mixer_layout(ctx, x, z)
	y = FLAT_Y
	out = []
	for x0, zr in ends(rows):
		xl = x0 + MIX_ROW - 1  # the far end of the cog chain
		out += [f"cdevtest be {xl} {y + 2} {zr}",  # mixer: Speed 32.0f, Running 1b mid-batch
				f"cdevtest inv {xl} {y} {zr}"]     # basin: andesite, nuggets below 64; andesite_alloy in slot 9+
	return out


SCENES_39 = [
	strs("STRS-40", 30, "IE: crushers on creative energy, hopper-fed cobblestone (unit 4 crushers)", ie_crushers,
		 ramp(1, 32), probe=ie_crushers_probe),
	strs("STRS-41", 31, "IE: arc furnaces smelting iron ore on creative energy (unit 2 arc furnaces)", ie_arc_furnaces,
		 ramp(1, 32), probe=ie_arc_furnaces_probe),
	strs("STRS-42", 32, "IE: LV wire networks, relays to furnace heaters (unit 2 networks = 16 heaters, 34 wires)",
		 ie_wires, ramp(1, 16), probe=ie_wires_probe),
	strs("STRS-43", 33, "Engineering: electrified copper rows wired at both ends, a Shocked cow on each (unit 8 rows)",
		 electrified_rows, ramp(1, 16), probe=electrified_rows_probe),
	strs("STRS-44", 34, "Create: mixers over basins making andesite alloy (unit 32 mixers)", create_mixers,
		 ramp(1, 16), probe=create_mixers_probe),
]
