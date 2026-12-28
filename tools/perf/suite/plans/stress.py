# SPDX-License-Identifier: GPL-3.0-only
"""Ramp to fault, STRS- (feature_writeup/plan_performance.md PFR-3 to PFR-5, row performance-and-server #30). Flat lab,
one site per scenario; every scenario is a ramp: the load doubles each step (ID@1, ID@2, ID@4 ...), each step on fresh
ground 2000 blocks south of the last, held 2 min after a 20 s settle, until a PFR-3 fault (crash, hang, MSPT mean over
50 ms for a minute, heap floor rising every slice) or the cap. Order PFR-4: pack jars (Creative Common, Compat,
Elements, Delight, Brewing, Engineering, Flesh), then Create, Immersive Engineering, PneumaticCraft. Worldgen mods are
stressed separately.

    python3 tools/perf/suite/perf_suite.py plan stress --check-ids        dry print, no server
    setsid nohup python3 tools/perf/suite/perf_suite.py run stress st1 > /dev/null 2>&1 &
    python3 tools/perf/suite/perf_suite.py run stress st1 --only STRS-20   one mod's ramp

Each scene: `prep` spawns the bot hovering over the site center and force-loads the build area, the runner waits
`prep_wait` s for the chunks, `setup` builds and releases the force-load (the bot keeps the site loaded; a crash
mid-setup is cleaned by the next step's `forceload remove all`). `unit` in each title is what one step of x1 adds.
"""
import math

from builders import FLAT_Y, walls, summon_scatter, item_grid, grid_fill, side_for, gamerules_fixed

GROUND = FLAT_Y - 1  # the flat lab's top block
PERSIST = '{PersistenceRequired:1b,Tags:["strs"]}'
ITEM_TAIL = "Age:-32768s,PickupDelay:32767s"


def scene(k, build, settle=20, prep_wait=10):
	"""Scenario fields for a site scene. build(ctx, x, z) -> (half extent of the build area, commands)."""
	def prep(ctx):
		x, z = ctx.site(k)
		half, _ = build(ctx, x, z)
		if half > 120:
			raise ValueError(f"site {k} build area half {half} too big for one forceload (256 chunks)")
		return ["forceload remove all", f"pbot spawn bot1 {x} {FLAT_Y + 10} {z}",
				f"forceload add {x - half} {z - half} {x + half} {z + half}"]

	def setup(ctx):
		x, z = ctx.site(k)
		return build(ctx, x, z)[1] + ["forceload remove all"]

	return dict(prep=prep, prep_wait=prep_wait, setup=setup, settle=settle)


def ramp(start, cap):
	return dict(start=start, factor=2, cap=cap)


# ---------------------------------------------------------------- Creative Common: its effects on many mobs

COMMON_EFFECTS = ["creativecommon:shocked", "creativedelight:brain_freeze", "creativecommon:magic_resistance",
				  "creativecommon:wither_immunity"]


def common_effects(ctx, x, z):
	n = 64 * ctx.scale
	h = side_for(n, 1.0, 16) // 2
	cmds = walls(x - h - 1, z - h - 1, x + h, z + h, FLAT_Y, "minecraft:oak_fence", 2)
	cmds += summon_scatter(["minecraft:cow", "minecraft:sheep", "minecraft:pig", "minecraft:chicken"], n,
						   x - h, z - h, x + h - 1, z + h - 1, FLAT_Y, PERSIST)
	cmds += [f"execute positioned {x} {FLAT_Y} {z} run effect give @e[tag=strs,distance=..{2 * h + 4}] {e} 1000000 0 true"
			 for e in COMMON_EFFECTS]
	return h + 4, cmds


# ---------------------------------------------------------------- Creative Compat: corpse decay ticks

CORPSE_NBT = '{Death:{PlayerName:"Test",MainInventory:[{Slot:0b,id:"minecraft:stone",Count:1b}]}}'


def compat_corpses(ctx, x, z):
	n = 64 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	x0, z0 = x - cols, z - cols  # 2 blocks apart
	cmds = [f"summon corpse:corpse {x0 + (i % cols) * 2 + 0.5} {FLAT_Y} {z0 + (i // cols) * 2 + 0.5} {CORPSE_NBT}"
			for i in range(n)]
	return cols + 4, cmds


# ---------------------------------------------------------------- Creative Atmosphere: item physics, shrapnel

FLOAT_ITEMS = ["minecraft:oak_log", "minecraft:iron_ingot", "minecraft:cobblestone", "minecraft:wheat",
			   "minecraft:bone", "minecraft:apple", "minecraft:string", "minecraft:feather", "minecraft:gold_ingot",
			   "minecraft:oak_planks"]


def elements_float(ctx, x, z):
	"""Items in a one-deep water pool (ItemSurfaceFloat: floating and sinking by physics family)."""
	n = 128 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	h = int(math.ceil(cols * 1.5 / 2)) + 2
	cmds = [f"fill {x - h} {GROUND} {z - h} {x + h} {GROUND} {z + h} minecraft:water"]
	cmds += item_grid(FLOAT_ITEMS, n, x - h + 2, z - h + 2, GROUND + 0.6, spacing=1.5, cols=cols)
	return h + 4, cmds


def elements_tnt_site(ctx, x, z):
	n = 8 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	return cols * 2 + 8, []


def elements_tnt_start(k):
	"""Primed TNT 4 apart, lit after the start marker: the blasts and their shrapnel fall inside the window."""
	def start(ctx):
		x, z = ctx.site(k)
		n = 8 * ctx.scale
		cols = int(math.ceil(math.sqrt(n)))
		x0, z0 = x - cols * 2, z - cols * 2
		return [f"summon minecraft:tnt {x0 + (i % cols) * 4 + 0.5} {FLAT_Y} {z0 + (i // cols) * 4 + 0.5} {{Fuse:60s}}"
				for i in range(n)]
	return start


# ---------------------------------------------------------------- Creative Delight: grills, field sprinklers

GRILL_ENTRY = '{{Time:0,Duration:6000,Flipped:0b,Burnt:0b,Item:{{id:"minecraft:{}",Count:1b}}}}'
GRILL = ("barbequesdelight:grill[has_campfire=true,lit=true]{Entries:["
		 + GRILL_ENTRY.format("beef") + "," + GRILL_ENTRY.format("porkchop") + "]}")


def delight_grills(ctx, x, z):
	"""Lit grills with two raw meats each, 5 min to cook (nothing finishes or burns inside a step)."""
	n = 64 * ctx.scale
	w = side_for(n, 1.0, 8)
	return w // 2 + 4, grid_fill(x - w // 2, z - w // 2, n, w, FLAT_Y, GRILL)


SPRINKLER = ('hearthandharvest:sprinkler{Tank:{FluidName:"minecraft:water",Amount:10000},'
			 'Fertilizer:{Size:1,Items:[{Slot:0,id:"minecraft:bone_meal",Count:64b}]}}')


def delight_sprinklers(ctx, x, z):
	"""Full field sprinklers 3 apart over young wheat: watering every 2 s, bone meal every 5 s, 15 x 15 each."""
	n = 16 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	side = cols * 3
	x0, z0 = x - side // 2, z - side // 2
	x1, z1 = x0 + side - 1, z0 + side - 1
	cmds = [f"fill {x0} {GROUND} {z0} {x1} {GROUND} {z1} minecraft:farmland[moisture=7]",
			f"fill {x0} {FLAT_Y} {z0} {x1} {FLAT_Y} {z1} minecraft:wheat[age=0]"]
	cmds += [f"setblock {x0 + 1 + (i % cols) * 3} {FLAT_Y} {z0 + 1 + (i // cols) * 3} {SPRINKLER}" for i in range(n)]
	return side // 2 + 4, cmds


# ---------------------------------------------------------------- Creative Brewing: kegs, fermentation barrels

def brewing_kegs(ctx, x, z):
	"""Brewin' kegs: each scans 5 x 5 x 5 blocks for heat and cold every 80 ticks."""
	n = 64 * ctx.scale
	w = side_for(n, 1.0, 8)
	return w // 2 + 4, grid_fill(x - w // 2, z - w // 2, n, w, FLAT_Y, "brewinandchewin:keg")


BARREL = ('vinery:fermentation_barrel{Items:[{Slot:1b,id:"minecraft:glow_berries",Count:64b},'
		  '{Slot:2b,id:"minecraft:sugar",Count:64b},{Slot:4b,id:"vinery:wine_bottle",Count:64b}],'
		  'FluidLevel:1000,JuiceType:"white_general"}')


def brewing_barrels(ctx, x, z):
	"""Vinery fermentation barrels loaded for praetorian wine (recipe lookup every second, fermenting)."""
	n = 64 * ctx.scale
	w = side_for(n, 1.0, 8)
	return w // 2 + 4, grid_fill(x - w // 2, z - w // 2, n, w, FLAT_Y, BARREL)


# ---------------------------------------------------------------- Creative Engineering: Dragon Breathing fans

def engineering_fans(ctx, x, z):
	"""Banks of 64 rows: creative motor -> encased fan -> dragon head (the catalyst) -> 16 apples per row blown
	through (apple -> chorus fruit). Banks 8 blocks apart, so the next bank's motors stop the items."""
	n = 16 * ctx.scale
	rows = 64
	banks = int(math.ceil(n / rows))
	x0 = x - banks * 4
	z0 = z - min(n, rows) // 2
	cmds = []
	for b in range(banks):
		r = min(rows, n - b * rows)
		bx = x0 + b * 8
		za, zb = z0, z0 + r - 1
		cmds += [f"fill {bx + 2} {FLAT_Y} {za} {bx + 2} {FLAT_Y} {zb} minecraft:dragon_wall_head[facing=east]",
				 f"fill {bx + 1} {FLAT_Y} {za} {bx + 1} {FLAT_Y} {zb} create:encased_fan[facing=east]",
				 f"fill {bx} {FLAT_Y} {za} {bx} {FLAT_Y} {zb} create:creative_motor[facing=east]"]
		cmds += [f'summon item {bx + 4.5} {FLAT_Y} {za + j + 0.5} {{Item:{{id:"minecraft:apple",Count:16b}},{ITEM_TAIL}}}'
				 for j in range(r)]
	return max(banks * 4, rows // 2) + 6, cmds


# ---------------------------------------------------------------- Creative Flesh: flesh mobs

FLESH = ["flesh_that_hates:scp_6101", "flesh_that_hates:scp_6102", "flesh_that_hates:scp_6103",
		 "flesh_that_hates:scp_6105", "flesh_that_hates:scp_6109", "flesh_that_hates:infected_pillager"]


def flesh_mobs(ctx, x, z):
	"""Flesh mobs (no incubators, so the count stays put) in a dark stone box; the bot hovers above it."""
	n = 16 * ctx.scale
	h = side_for(n, 1.5, 16) // 2
	cmds = [f"fill {x - h - 1} {FLAT_Y} {z - h - 1} {x + h + 1} {FLAT_Y + 5} {z + h + 1} minecraft:stone hollow"]
	cmds += summon_scatter(FLESH, n, x - h, z - h, x + h, z + h, FLAT_Y, PERSIST)
	return h + 4, cmds


# ---------------------------------------------------------------- Create: kinetic networks, contraptions

def create_presses(ctx, x, z):
	"""Rows of 32 mechanical presses on one axis, each row driven by a creative motor at its west end (16 RPM)."""
	n = 128 * ctx.scale
	rows = n // 32
	x0, z0 = x - 16, z - rows // 2
	y = FLAT_Y + 2
	return max(18, rows // 2) + 4, [
		f"fill {x0 + 1} {y} {z0} {x0 + 32} {y} {z0 + rows - 1} create:mechanical_press[facing=east]",
		f"fill {x0} {y} {z0} {x0} {y} {z0 + rows - 1} create:creative_motor[facing=east]",
	]


def create_bearings(ctx, x, z):
	"""Mechanical bearings on creative motors, 2 apart, each turning a one-block contraption (one entity each).
	Plank first, motor last: the bearing assembles when its speed changes."""
	n = 16 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	x0, z0 = x - cols, z - cols
	pos = [(x0 + (i % cols) * 2, z0 + (i // cols) * 2) for i in range(n)]
	cmds = [f"setblock {px} {FLAT_Y + 2} {pz} minecraft:oak_planks" for px, pz in pos]
	cmds += [f"setblock {px} {FLAT_Y + 1} {pz} create:mechanical_bearing[facing=up]" for px, pz in pos]
	cmds += [f"setblock {px} {FLAT_Y} {pz} create:creative_motor[facing=up]" for px, pz in pos]
	return cols + 4, cmds


# ---------------------------------------------------------------- Immersive Engineering: conveyors, heaters

CONVEYOR = "immersiveengineering:conveyor_basic"
LOOP_ITEMS = ["minecraft:cobblestone", "minecraft:iron_ingot", "minecraft:wheat", "minecraft:bone"]


def ie_conveyors(ctx, x, z):
	"""Closed conveyor loops 2 x 16 (32 belts), 8 items riding each; up to 32 loops per band, bands 18 apart."""
	loops = 4 * ctx.scale
	length = 16
	per_band = 32
	bands = int(math.ceil(loops / per_band))
	x0 = x - min(loops, per_band)
	z0 = z - bands * 9
	cmds = []
	for i in range(loops):
		lx = x0 + (i % per_band) * 2
		a = z0 + (i // per_band) * (length + 2)
		b = a + length - 1
		cmds += [f"fill {lx} {FLAT_Y} {a} {lx} {FLAT_Y} {b - 1} {CONVEYOR}[facing=south]",
				 f"setblock {lx} {FLAT_Y} {b} {CONVEYOR}[facing=east]",
				 f"fill {lx + 1} {FLAT_Y} {a + 1} {lx + 1} {FLAT_Y} {b} {CONVEYOR}[facing=north]",
				 f"setblock {lx + 1} {FLAT_Y} {a} {CONVEYOR}[facing=west]"]
		for m in range(8):
			side, step = divmod(m, 4)
			cmds.append(f'summon item {lx + side + 0.5} {FLAT_Y + 0.2} {a + 1 + step * 4 + 0.5} '
						f'{{Item:{{id:"{LOOP_ITEMS[m % 4]}",Count:1b}},{ITEM_TAIL}}}')
	return max(per_band, bands * 9) + 6, cmds


FURNACE = 'minecraft:furnace{Items:[{Slot:0b,id:"minecraft:raw_iron",Count:64b}]}'


def ie_heaters(ctx, x, z):
	"""Columns of creative energy (Create Crafts & Additions, pushes FE to every side) -> furnace heater (input on its
	facing side, west) -> furnace with raw iron and no fuel; 32 per column."""
	n = 64 * ctx.scale
	rows = 32
	cols = int(math.ceil(n / rows))
	x0, z0 = x - cols * 3 // 2, z - rows // 2
	cmds = []
	for c in range(cols):
		r = min(rows, n - c * rows)
		cx = x0 + c * 3
		cmds += [f"fill {cx + 2} {FLAT_Y} {z0} {cx + 2} {FLAT_Y} {z0 + r - 1} {FURNACE}",
				 f"fill {cx + 1} {FLAT_Y} {z0} {cx + 1} {FLAT_Y} {z0 + r - 1} immersiveengineering:furnace_heater[facing=west]",
				 f"fill {cx} {FLAT_Y} {z0} {cx} {FLAT_Y} {z0 + r - 1} createaddition:creative_energy"]
	return max(cols * 3 // 2, rows // 2) + 6, cmds


# ---------------------------------------------------------------- PneumaticCraft: air and heat networks

def pnc_tubes(ctx, x, z):
	"""A plane of pressure tubes fed along its north edge by creative compressors set to 4 bar (tubes burst over 5)."""
	n = 256 * ctx.scale
	w = side_for(n, 1.0, 16)
	x0, z0 = x - w // 2, z - w // 2
	cmds = grid_fill(x0, z0, n, w, FLAT_Y, "pneumaticcraft:pressure_tube")
	cmds.append(f"fill {x0} {FLAT_Y} {z0 - 1} {x0 + w - 1} {FLAT_Y} {z0 - 1} pneumaticcraft:creative_compressor{{setpoint:4.0f}}")
	return w // 2 + 5, cmds


def pnc_heat(ctx, x, z):
	"""A plane of heat pipes over a lava sheet set into the ground (the ground around holds it)."""
	n = 256 * ctx.scale
	w = side_for(n, 1.0, 16)
	x0, z0 = x - w // 2, z - w // 2
	rows = int(math.ceil(n / w))
	cmds = [f"fill {x0} {GROUND} {z0} {x0 + w - 1} {GROUND} {z0 + rows - 1} minecraft:lava"]
	cmds += grid_fill(x0, z0, n, w, FLAT_Y, "pneumaticcraft:heat_pipe")
	return w // 2 + 5, cmds


# ---------------------------------------------------------------- combinations (row performance-and-server #31, PFR-13)
# Two mods on the same entities or blocks, both loads doubled each step (perf_stress.md section 4; run r1206pr).

def combo_contraptions_conveyors(ctx, x, z):
	"""STRS-30: IE conveyor loops (as STRS-22, 2 loops = 64 belts and 16 riding items per unit) with mechanical
	bearings hanging over them (8 per unit, 4 per loop): creative motor (facing down) -> bearing (facing down) -> a
	2-sail arm one block over the belts (sails attach to each other in their plane, so the belts stay put), sweeping
	both belt columns of its loop."""
	loops = 2 * ctx.scale
	length = 16
	per_band = 32
	bands = int(math.ceil(loops / per_band))
	x0 = x - min(loops, per_band)
	z0 = z - bands * 9
	cmds = []
	for i in range(loops):
		lx = x0 + (i % per_band) * 2
		a = z0 + (i // per_band) * (length + 2)
		b = a + length - 1
		cmds += [f"fill {lx} {FLAT_Y} {a} {lx} {FLAT_Y} {b - 1} {CONVEYOR}[facing=south]",
				 f"setblock {lx} {FLAT_Y} {b} {CONVEYOR}[facing=east]",
				 f"fill {lx + 1} {FLAT_Y} {a + 1} {lx + 1} {FLAT_Y} {b} {CONVEYOR}[facing=north]",
				 f"setblock {lx + 1} {FLAT_Y} {a} {CONVEYOR}[facing=west]"]
		for m in range(8):
			side, step = divmod(m, 4)
			cmds.append(f'summon item {lx + side + 0.5} {FLAT_Y + 0.2} {a + 1 + step * 4 + 0.5} '
						f'{{Item:{{id:"{LOOP_ITEMS[m % 4]}",Count:1b}},{ITEM_TAIL}}}')
		for j in range(4):
			bz = a + 1 + j * 4 + (i % 2) * 2  # odd loops offset 2 in z: no two arms touch, so each assembles alone
			cmds += [f"fill {lx} {FLAT_Y + 1} {bz} {lx + 1} {FLAT_Y + 1} {bz} create:white_sail[facing=down]",
					 f"setblock {lx} {FLAT_Y + 2} {bz} create:mechanical_bearing[facing=down]",
					 f"setblock {lx} {FLAT_Y + 3} {bz} create:creative_motor[facing=down]"]
	return max(per_band, bands * 9) + 6, cmds


COMBO_BLOCKS = [GRILL, "brewinandchewin:keg", BARREL]


def combo_food_flesh(ctx, x, z):
	"""STRS-31: lit grills, kegs and fermentation barrels (as STRS-14, -16, -17; 32 blocks per unit, one in three of
	each) on every other floor tile of a dark stone box holding Creative Flesh's infected mobs (8 per unit)."""
	nb = 32 * ctx.scale
	nm = 8 * ctx.scale
	cols = int(math.ceil(math.sqrt(nb)))
	h = max(cols, side_for(nm, 1.5, 16) // 2) + 1
	cmds = [f"fill {x - h - 1} {FLAT_Y} {z - h - 1} {x + h + 1} {FLAT_Y + 5} {z + h + 1} minecraft:stone hollow"]
	x0, z0 = x - cols + 1, z - cols + 1
	cmds += [f"setblock {x0 + (i % cols) * 2} {FLAT_Y} {z0 + (i // cols) * 2} {COMBO_BLOCKS[i % 3]}" for i in range(nb)]
	cmds += summon_scatter(FLESH, nm, x - h, z - h, x + h, z + h, FLAT_Y + 1, PERSIST)
	return h + 4, cmds


def combo_float_fans(ctx, x, z):
	"""STRS-32: items floating in a one-deep water pool (as STRS-12, 128 per unit) blown by encased fans on creative
	motors along the pool's west rim (4 per unit, facing east, blowing at the water surface)."""
	n = 128 * ctx.scale
	nf = 4 * ctx.scale
	cols = int(math.ceil(math.sqrt(n)))
	h = int(math.ceil(cols * 1.5 / 2)) + 2
	cmds = [f"fill {x - h} {GROUND} {z - h} {x + h} {GROUND} {z + h} minecraft:water"]
	cmds += item_grid(FLOAT_ITEMS, n, x - h + 2, z - h + 2, GROUND + 0.6, spacing=1.5, cols=cols)
	span = 2 * h + 1
	for i in range(nf):
		fz = z - h + (i * span) // nf
		cmds += [f"setblock {x - h - 1} {FLAT_Y} {fz} create:encased_fan[facing=east]",
				 f"setblock {x - h - 2} {FLAT_Y} {fz} create:creative_motor[facing=east]"]
	return h + 5, cmds


def strs(sid, k, title, build, r, **kw):
	d = dict(id=sid, title=title, ramp=r, **scene(k, build))
	d.update(kw)
	return d


R = dict(
	id="R", title="flat lab, ramp to fault, one site per scenario (steps 2000 apart)", world="flat", level="pgR",
	props={"difficulty": "normal", "spawn-monsters": "false", "spawn-animals": "true"},
	init=lambda ctx: gamerules_fixed(6000) + ["gamerule doMobSpawning false", "gamerule doFireTick false"],
	scenarios=[
		# pack jars
		strs("STRS-10", 0, "Common: Common effects on penned animals (unit 64 mobs)", common_effects, ramp(1, 32)),
		strs("STRS-11", 1, "Compat: corpses with decay ticks (unit 64 corpses)", compat_corpses, ramp(1, 32)),
		strs("STRS-12", 2, "Elements: items floating in a water pool (unit 128 items)", elements_float, ramp(2, 16)),
		strs("STRS-13", 3, "Elements: primed TNT, blasts and shrapnel in the window (unit 8 TNT)", elements_tnt_site,
			 ramp(2, 64), start=elements_tnt_start(3)),
		strs("STRS-14", 4, "Delight: lit grills cooking two meats (unit 64 grills)", delight_grills, ramp(4, 32)),
		strs("STRS-15", 5, "Delight: field sprinklers over wheat (unit 16 sprinklers)", delight_sprinklers, ramp(4, 64)),
		strs("STRS-16", 6, "Brewing: kegs scanning for heat (unit 64 kegs)", brewing_kegs, ramp(4, 32)),
		strs("STRS-17", 7, "Brewing: fermentation barrels fermenting (unit 64 barrels)", brewing_barrels, ramp(4, 32)),
		strs("STRS-18", 8, "Engineering: Dragon Breathing fans blowing apples (unit 16 fans)", engineering_fans,
			 ramp(1, 64)),
		strs("STRS-19", 9, "Flesh: flesh mobs in a dark box (unit 16 mobs)", flesh_mobs, ramp(1, 32)),
		# Create, Immersive Engineering, PneumaticCraft
		strs("STRS-20", 10, "Create: presses on creative-motor rows (unit 128 presses)", create_presses, ramp(2, 16)),
		strs("STRS-21", 11, "Create: bearing contraptions on creative motors (unit 16 contraptions)", create_bearings,
			 ramp(2, 64)),
		strs("STRS-22", 12, "IE: conveyor loops with riding items (unit 4 loops = 128 belts, 32 items)", ie_conveyors,
			 ramp(1, 16)),
		strs("STRS-23", 13, "IE: furnace heaters on creative energy (unit 64 heater + furnace)", ie_heaters,
			 ramp(1, 16)),
		strs("STRS-24", 14, "PneumaticCraft: pressure tube plane at 4 bar (unit 256 tubes)", pnc_tubes, ramp(1, 8)),
		strs("STRS-25", 15, "PneumaticCraft: heat pipe plane over lava (unit 256 pipes)", pnc_heat, ramp(1, 8)),
		# combinations (row performance-and-server #31)
		strs("STRS-30", 16, "Create + IE: bearing contraptions over conveyor loops (unit 8 contraptions, 64 belts)",
			 combo_contraptions_conveyors, ramp(1, 8)),
		strs("STRS-31", 17, "Delight + Brewing + Flesh: grills, kegs, barrels in a box of flesh mobs (unit 32 blocks, "
			 "8 mobs)", combo_food_flesh, ramp(1, 32)),
		strs("STRS-32", 18, "Elements + Create: floating items blown by encased fans (unit 128 items, 4 fans)",
			 combo_float_fans, ramp(1, 16)),
	],
)

GROUPS = [R]
