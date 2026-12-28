# SPDX-License-Identifier: GPL-3.0-only
"""Follow-up scenarios (ruling S36, TODO row pack/server #35): what no earlier plan drove. Ids are those of
feature_writeup/audits/2026-12-24/perf_scenarios.csv (C02 ... W20); A21-* are the three mobs of default A21 and FM01 to
FM21 the 21 Alex's Mobs never measured before (alexs_mobs.csv); AMB-* are the mobs whose cost Creative Compat's Am* mixins change, to be run on the old and the new jar.

    python3 tools/perf/suite/perf_suite.py plan followup --check-ids      dry print, no server
    setsid nohup python3 tools/perf/suite/perf_suite.py run followup fu1 > /dev/null 2>&1 &
    PERF_JARS=<old creativecompat jar> python3 tools/perf/suite/perf_suite.py run followup fu1old \\
        --only AMB-elephant,AMB-gorilla,AMB-grizzly,AMB-glider,AMB-ant,AMB-squid,AMB-pupfish

Player actions run inside the server tick through probes/fu_probe.js (`/fu job ...`): a command over RCON runs between
two ticks and never shows in the MSPT. A window with actions starts with a quiet part; `parts` in results.jsonl and in
summary.md has one row per piece (before = quiet, NAME = the actions, after_NAME = what follows).
Groups: FU scenes on the flat lab, FM mobs on the flat lab, FN a normal world (pupfish search, dimension travel).
"""
import json
import os

from builders import FLAT_Y, walls, summon_scatter, grid_fill, stacks_nbt, gamerules_fixed

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.path.abspath(os.path.join(HERE, "../../../.."))
GROUND = FLAT_Y - 1  # the flat lab's top block
FIELD_Y = 70  # crops: Creative Atmosphere's seasons and Serene Seasons reach the surface only, not the lab's y -60
PROBE = "tools/perf/suite/probes/fu_probe.js"


def at(base, step=""):
	"""A /fu placeholder: at(2000, "%16*4") -> {i%16*4+2000}."""
	return "{i%s%+d}" % (step, base)


def jobs(*lines):
	return ["fu clear"] + ["fu job " + line for line in lines]


def scene(k, half, build, stand=(0, 0), **fields):
	"""Scenario fields for a site scene: bot1 joins at the site, the build area is force-loaded, built, released.
	build(x, z) -> commands; stand: the bot's block offset from the site center."""
	if half > 120:
		raise ValueError(f"site {k}: half {half} too big for one forceload (256 chunks)")

	def prep(ctx):
		x, z = ctx.site(k)
		return ["forceload remove all", f"pbot spawn bot1 {x + stand[0]} {FLAT_Y} {z + stand[1]}",
				f"forceload add {x - half} {z - half} {x + half} {z + half}"]

	def setup(ctx):
		return build(*ctx.site(k)) + ["forceload remove all"]

	out = dict(prep=prep, prep_wait=6, setup=setup, settle=10, jfr=True)
	for key, v in fields.items():
		out[key] = (lambda ctx, fn=v: fn(*ctx.site(k))) if callable(v) else v
	return out


def hold(item):
	return ["pbot inv bot1 clear", "pbot inv bot1 select 0", f"item replace entity bot1 weapon.mainhand with {item}"]


def clones(x, y, z, sx, sy, sz, step, n, axis):
	"""Copies the box at x y z (size sx sy sz) to n boxes in a row, `step` apart along axis x or z, by doubling."""
	out, have = [], 1
	while have < n:
		take = min(have, n - have)
		length = (take - 1) * step + (sx if axis == "x" else sz)
		ex, ez = (length, sz) if axis == "x" else (sx, length)
		if ex * sy * ez > 32768:
			raise ValueError("clone over 32768 blocks")
		dx, dz = (have * step, 0) if axis == "x" else (0, have * step)
		out.append(f"clone {x} {y} {z} {x + ex - 1} {y + sy - 1} {z + ez - 1} {x + dx} {y} {z + dz}")
		have += take
	return out


# ---------------------------------------------------------------- C02 cooking table over 1,000 foods

FOODS = 1000


def food_counters():
	"""NBT lists for the counters: FOODS different foods of the pack's own dump, as many per counter as one command
	holds (27 slots at most)."""
	with open(os.path.join(INST, "kubejs/exported/food/foods.json")) as fh:
		foods = [f for f in json.load(fh)["foods"] if f["stackSize"] >= 8]
	step = len(foods) / FOODS
	picked = [foods[int(i * step)]["id"] for i in range(FOODS)]
	lists, cur, size = [], [], 0
	for f in picked:
		entry = f'{{Slot:{len(cur)}b,id:"{f}",Count:8b}}'
		if len(cur) == 27 or size + len(entry) > 1250:
			lists.append(cur)
			cur, size = [], 0
			entry = f'{{Slot:0b,id:"{f}",Count:8b}}'
		cur.append(entry)
		size += len(entry) + 1
	return [",".join(c) for c in lists + [cur]]


def kitchen(x, z):
	"""The table, and the counters in rows of 15 touching it from behind."""
	cmds = [f"setblock {x} {FLAT_Y} {z} cookingforblockheads:cooking_table"]
	for i, items in enumerate(food_counters()):
		cmds.append(f"setblock {x - 7 + i % 15} {FLAT_Y} {z - 1 - i // 15} "
					f"cookingforblockheads:counter{{ItemHandler:{{Size:27,Items:[{items}]}}}}")
	return cmds


C02 = scene(0, 16, kitchen, stand=(0, 3), measure=62, parts=True,
			start=lambda x, z: ["pbot inv bot1 clear"] + jobs(f"open 400 40 20 use bot1 {x} {FLAT_Y} {z}"),
			probe=lambda x, z: ["fu stat", f"fu kitchen bot1 {x} {FLAT_Y} {z}",
								f"cdevtest count {x - 8} {FLAT_Y} {z - 8} {x + 8} {FLAT_Y} {z} cookingforblockheads:counter"])


# ---------------------------------------------------------------- C04, C17, C26, C23 the crop field

# 16 types, 4 rows of 64 each: 256 blocks a type, 4,096 in all
CROPS = ["minecraft:wheat", "farmersdelight:cabbages", "minecraft:carrots", "corn_delight:corn_crop",
		 "minecraft:potatoes", "farmersdelight:onions", "minecraft:beetroots", "farmersdelight:budding_tomatoes",
		 "rusticdelight:cotton", "rusticdelight:bell_peppers", "rusticdelight:coffee", "veggiesdelight:broccoli_crop",
		 "veggiesdelight:cauliflower_crop", "veggiesdelight:sweet_potato_crop", "vintagedelight:cucumber_crop",
		 "vintagedelight:peanut_crop"]
WILD = ["farmersdelight:wild_cabbages", "farmersdelight:wild_onions", "farmersdelight:wild_carrots",
		"farmersdelight:wild_beetroots", "farmersdelight:wild_potatoes", "farmersdelight:wild_tomatoes",
		"corn_delight:wild_corn", "rusticdelight:wild_cotton", "rusticdelight:wild_bell_peppers",
		"veggiesdelight:wild_broccoli", "vintagedelight:wild_cucumbers", "vintagedelight:wild_peanuts"]
SOIL_ROWS = (4, 5)  # the types over rich soil in C17: half of 512 blocks each


def field_rows(z0, i):
	"""First and last z of type i's four rows: blocks of nine rows, the middle one water."""
	a = z0 + 9 * (i // 2) + 5 * (i % 2)
	return a, a + 3


def field_box(x, z):
	return x - 32, z - 36, x + 31, z + 35


def field_bed(x, z):
	x0, z0, x1, z1 = field_box(x, z)
	y = FIELD_Y - 1
	cmds = [f"fill {x0} {FIELD_Y} {z0} {x1} {FIELD_Y} {z1} air",
			f"fill {x0 - 1} {y - 1} {z0 - 1} {x1 + 1} {y - 1} {z1 + 5} minecraft:stone",
			f"fill {x0 - 1} {y} {z0 - 1} {x1 + 1} {y} {z1 + 1} minecraft:stone",
			f"fill {x0 - 1} {y} {z1 + 2} {x1 + 1} {y} {z1 + 5} minecraft:grass_block",
			f"fill {x0} {y} {z0} {x1} {y} {z1} minecraft:farmland[moisture=7]"]
	cmds += [f"fill {x0} {y} {z0 + 9 * b + 4} {x1} {y} {z0 + 9 * b + 4} minecraft:water" for b in range(8)]
	return cmds


def field_crops(x, z):
	x0, z0, x1, _ = field_box(x, z)
	cmds = []
	for i, crop in enumerate(CROPS):
		a, b = field_rows(z0, i)
		cmds.append(f"fill {x0} {FIELD_Y} {a} {x1} {FIELD_Y} {b} {crop}[age=0]")
	return cmds


def field_soil(x, z):
	"""C17: 512 rich soil farmland under two types and 512 compost below it."""
	x0, z0, x1, _ = field_box(x, z)
	cmds = []
	for i in SOIL_ROWS:
		a, b = field_rows(z0, i)
		cmds += [f"fill {x0} {FIELD_Y - 2} {a} {x1} {FIELD_Y - 2} {b} farmersdelight:organic_compost[composting=0]",
				 f"fill {x0} {FIELD_Y - 1} {a} {x1} {FIELD_Y - 1} {b} farmersdelight:rich_soil_farmland[moisture=7]"]
	return cmds


def field_wild(x, z):
	x0, _, _, z1 = field_box(x, z)
	return [f"fill {x0 + 5 * i} {FIELD_Y} {z1 + 2} {x0 + 5 * i + 4} {FIELD_Y} {z1 + 5} {w}" for i, w in enumerate(WILD)]


def field_probe(*blocks):
	def probe(x, z):
		x0, z0, x1, z1 = field_box(x, z)
		crop = f"{x0} {FIELD_Y} {z0} {x1} {FIELD_Y} {z1}"
		out = [f"cdevtest count {crop} #minecraft:crops"]
		out += [f"cdevtest ages {crop} {b}" for b in ("minecraft:wheat", "farmersdelight:onions", "rusticdelight:cotton",
													  "vintagedelight:peanut_crop")]
		out += [f"cdevtest count {x0 - 1} {FIELD_Y - 2} {z0} {x1 + 1} {FIELD_Y} {z1 + 5} {b}" for b in blocks]
		return out
	return probe


def field(build, speed, *blocks, **more):
	"""Every window sets the crops back to age 0; the tick speed counts from the window's start only. The bot stands on
	the lab floor under the field's edge (random ticks go by horizontal distance), so it tramples nothing."""
	base = dict(prep_wait=4, settle=5, measure=60, start=lambda x, z: [f"gamerule randomTickSpeed {speed}"],
				probe=field_probe("minecraft:farmland", *blocks), teardown=["gamerule randomTickSpeed 3"])
	return scene(1, 44, build, stand=(0, 40), **dict(base, **more))


SEASONS = [f"{part}_{s}" for s in ("SPRING", "SUMMER", "AUTUMN", "WINTER") for part in ("EARLY", "MID", "LATE")]


# ---------------------------------------------------------------- C12 hoe harvest

def hoe_field(x, z):
	return [f"fill {x - 32} {GROUND} {z - 32} {x + 31} {GROUND} {z + 31} minecraft:farmland[moisture=7]",
			f"fill {x - 32} {FLAT_Y} {z - 32} {x + 31} {FLAT_Y} {z + 31} minecraft:wheat[age=7]"]


def hoe_start(x, z):
	"""The netherite hoe takes 4 x 4 (tag creativedelight:hoe_harvest/4x4): the clicked block, one behind, two ahead
	of the look direction. 256 clicks cover the field: first one every 4 ticks, then, ripe again, one every tick."""
	use = f"use bot1 {at(x - 31, '%16*4')} {FLAT_Y} {at(z - 31, '/16*4')}"
	return (hold("minecraft:netherite_hoe{Unbreakable:1b}") + [f"tp bot1 {x} {FLAT_Y} {z - 34} -45 0"]
			+ jobs(f"every4 200 4 256 {use}",
				   f"reripe 1424 1 1 cmd fill {x - 32} {FLAT_Y} {z - 32} {x + 31} {FLAT_Y} {z + 31} minecraft:wheat[age=7]",
				   f"every1 1530 1 256 {use}"))


# ---------------------------------------------------------------- C14 cooking pots fed with no recipe

def pots(x, z):
	"""40 lit stoves with a pot, a hopper on each pot and an empty barrel on each hopper; the filled barrels wait aside."""
	def grid(dx, y, block):
		return grid_fill(x - 4 + dx, z - 2, 40, 8, y, block)
	return (grid(0, FLAT_Y, "farmersdelight:stove[facing=north,lit=true]")
			+ grid(0, FLAT_Y + 1, "farmersdelight:cooking_pot[facing=north,support=none]")
			+ grid(0, FLAT_Y + 2, "minecraft:hopper[facing=down]")
			+ grid(0, FLAT_Y + 3, "minecraft:barrel")
			+ grid(12, FLAT_Y, "minecraft:barrel" + stacks_nbt("minecraft:poisonous_potato", 8)))


def pots_start(x, z):
	return jobs(f"feed 600 1 1 cmd clone {x + 8} {FLAT_Y} {z - 2} {x + 15} {FLAT_Y} {z + 2} {x - 4} {FLAT_Y + 3} {z - 2}")


# ---------------------------------------------------------------- W04 crafting, stonecutter, smithing menus

def tables(x, z):
	return [f"setblock {x + 2} {FLAT_Y} {z} minecraft:crafting_table", f"setblock {x - 2} {FLAT_Y} {z} minecraft:stonecutter",
			f"setblock {x} {FLAT_Y} {z + 2} minecraft:smithing_table", f"tp bot1 {x}.5 {FLAT_Y} {z}.5"]


def tables_start(x, z):
	"""One click a tick. craft: six ingots laid one by one, 16 iron bars taken; bulk: 64 crafts of paper by one
	shift-click; stone: four recipes picked, 8 items cut; smith: an armor trim. Slots are the menus' own numbers."""
	craft, stone, smith = f"{x + 2} {FLAT_Y} {z}", f"{x - 2} {FLAT_Y} {z}", f"{x} {FLAT_Y} {z + 2}"
	trim = "g1=armor_trims:coast_armor_trim_smithing_template*1"
	return ["pbot inv bot1 clear"] + jobs(
		f"craft 200 1 480 seq bot1 {craft} clear open g37=minecraft:iron_ingot*64 37L 1R 2R 3R 4R 5R 6R m0 close",
		f"bulk 780 1 280 seq bot1 {craft} clear open g1=minecraft:sugar_cane*64 g2=minecraft:sugar_cane*64 "
		"g3=minecraft:sugar_cane*64 m0 close",
		f"stone 1160 1 320 seq bot1 {stone} clear open g0=minecraft:bricks*8 b0 b1 b2 m1 close",
		f"smith 1580 1 280 seq bot1 {smith} clear open g0=minecraft:iron_chestplate*1 {trim} g2=minecraft:gold_ingot*1 m3 "
		"close")


# ---------------------------------------------------------------- W11, W12, W13 the village

VILLAGE = 5  # site number
HUT_X, HUT_ROWS = [-26 + 11 * i for i in range(5)], (-14, 8)
JOB_BLOCKS = [("composter", "lectern", "barrel", "fletching_table"),
			  ("cartography_table", "loom", "smithing_table", "blast_furnace")]


def hut(x, z, blocks):
	"""7 x 7 planks hut (floor level with the ground), a door to the south, four beds, four job blocks."""
	y = FLAT_Y
	cmds = [f"fill {x} {y - 1} {z} {x + 6} {y + 3} {z + 6} minecraft:oak_planks hollow",
			f"setblock {x + 3} {y} {z + 6} minecraft:oak_door[facing=south,half=lower]",
			f"setblock {x + 3} {y + 1} {z + 6} minecraft:oak_door[facing=south,half=upper]"]
	for a in (1, 4):
		cmds += [f"fill {x + a} {y} {z + 2} {x + a + 1} {y} {z + 2} minecraft:red_bed[facing=north,part=foot]",
				 f"fill {x + a} {y} {z + 1} {x + a + 1} {y} {z + 1} minecraft:red_bed[facing=north,part=head]"]
	return cmds + [f"setblock {x + dx} {y} {z + 5 - (dx in (2, 4))} minecraft:{b}" for dx, b in zip((1, 2, 4, 5), blocks)]


def village(x, z):
	cmds = []
	for dz, blocks in zip(HUT_ROWS, JOB_BLOCKS):
		cmds += hut(x + HUT_X[0], z + dz, blocks)
		cmds += clones(x + HUT_X[0], GROUND, z + dz, 7, 5, 7, 11, 5, "x")
	cmds.append(f"setblock {x} {FLAT_Y} {z} minecraft:bell[attachment=floor,facing=north]")
	# without NBT: only then does Minecraft Comes Alive run its own spawn setup (age, traits, name)
	for i in range(40):
		cmds.append(f"summon mca:{'male' if i % 2 else 'female'}_villager {x - 20 + (i % 20) * 2} {FLAT_Y} {z - 2 + i // 20 * 5}")
	return cmds + [f"tag @e[type=mca:male_villager,x={x},y={FLAT_Y},z={z},distance=..60] add fuv",
				   f"tag @e[type=mca:female_villager,x={x},y={FLAT_Y},z={z},distance=..60] add fuv", "time set 3000"]


def near(x, z, r, rest):
	return f"@e[{rest},x={x},y={FLAT_Y},z={z},distance=..{r}]"


VILLAGE_PROBE = ["execute if entity @e[tag=fuv]",
				 'execute if entity @e[tag=fuv,nbt={Brain:{memories:{"minecraft:home":{}}}}]',
				 'execute if entity @e[tag=fuv,nbt={Brain:{memories:{"minecraft:job_site":{}}}}]', "fu asleep fuv"]

TRADERS = ["farmer", "librarian", "armorer", "butcher", "cleric", "fletcher", "mason", "shepherd", "toolsmith", "weaponsmith"]


def farm_at(x, z):
	return x, z - 38


def trade_hall(x, z):
	"""South of the huts a fenced hall with 20 master traders, north of them the iron farm: five villagers in a glass
	cell seeing a zombie over a fence (glass would block the sight). last_slept lies far ahead, which the golem check reads as slept lately."""
	hx, hz = x - 11, z + 24
	fx, fz = farm_at(x, z)
	cmds = [f"fill {fx - 6} {FLAT_Y} {fz - 2} {fx + 2} {FLAT_Y + 3} {fz + 2} minecraft:glass hollow",
			f"fill {fx - 2} {FLAT_Y + 1} {fz - 1} {fx - 2} {FLAT_Y + 1} {fz + 1} minecraft:oak_fence",
			f"summon minecraft:zombie {fx} {FLAT_Y + 1} {fz} "
			"{NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:[\"fuz\"]}"]
	cmds += walls(hx, hz, hx + 21, hz + 4, FLAT_Y, "minecraft:oak_fence", 2)
	for i in range(20):
		cmds.append(f"summon mca:{'male' if i % 2 else 'female'}_villager {hx + 1.5 + i} {FLAT_Y} {hz + 2.5} "
					f'{{VillagerData:{{profession:"minecraft:{TRADERS[i % 10]}",level:5,type:"minecraft:plains"}},'
					f'ageState:5,gender:{1 + (i + 1) % 2},PersistenceRequired:1b,Tags:["fut"]}}')
	for i in range(5):
		cmds.append(f"summon mca:male_villager {fx - 3.5 + i % 2 * 0.6} {FLAT_Y + 1} {fz - 0.5 + i * 0.5} "
					'{ageState:5,gender:1,PersistenceRequired:1b,Tags:["fuf"],'
					'Brain:{memories:{"minecraft:last_slept":{value:1000000000L}}}}')
	return cmds + [f"tp bot1 {x} {FLAT_Y} {hz - 2}", "time set 6000"]


def trade_start(x, z):
	"""A trade a second for 80 s; the golems are cleared every 5 s, as a farm's lava would (`hit` = there was one)."""
	fx, fz = farm_at(x, z)
	return ["pbot inv bot1 clear"] + jobs(
		"trade 400 20 80 trade bot1 fut",
		f"_golems 100 100 20 try kill {near(fx, fz, 24, 'type=minecraft:iron_golem')}")


def raid_start(x, z):
	"""Bad Omen inside the village starts a real raid (waves from about 15 s on). Each wave's raiders are removed after
	a while, so the next wave comes."""
	return jobs("raid 200 1 1 cmd effect give bot1 minecraft:bad_omen 30 1 true",
				f"_waves 1100 600 3 try kill {near(x, z, 120, 'type=#minecraft:raiders')}")


# ---------------------------------------------------------------- W18 TreeChop, Ore Excavation

TREE = 15  # trunk height


def trees(x, z):
	"""50 spruces: a 2 x 2 trunk of 15 (60 logs) with a 6 x 6 crown, 10 x 5, 9 apart."""
	x0, z0, y = x - 42, z - 20, FLAT_Y
	cmds = [f"fill {x0 - 2} {y + 8} {z0 - 2} {x0 + 3} {y + TREE + 1} {z0 + 3} "
			"minecraft:spruce_leaves[distance=1,persistent=false]",
			f"fill {x0} {y} {z0} {x0 + 1} {y + TREE - 1} {z0 + 1} minecraft:spruce_log"]
	cmds += clones(x0 - 2, y, z0 - 2, 6, TREE + 2, 6, 9, 10, "x")
	return cmds + clones(x0 - 2, y, z0 - 2, 87, TREE + 2, 6, 9, 5, "z")


def trees_start(x, z):
	return hold("minecraft:netherite_axe{Unbreakable:1b}") + jobs(
		f"fell 200 2 2100 fell bot1 {x - 42} {FLAT_Y} {z - 20} 10 9 50 {TREE}")


def veins(x, z):
	"""50 cubes of 4 x 4 x 4 iron ore (64 blocks, the limit is 128), 10 x 5, 8 apart."""
	x0, z0, y = x - 38, z - 18, FLAT_Y
	return ([f"fill {x0} {y} {z0} {x0 + 3} {y + 3} {z0 + 3} minecraft:iron_ore"]
			+ clones(x0, y, z0, 4, 4, 4, 8, 10, "x") + clones(x0, y, z0, 76, 4, 4, 8, 5, "z"))


# ---------------------------------------------------------------- W19 Lootr chests

LOOT = ["simple_dungeon", "abandoned_mineshaft", "stronghold_corridor", "desert_pyramid", "jungle_temple", "nether_bridge",
		"end_city_treasure", "woodland_mansion", "bastion_treasure", "village/village_toolsmith"]


def loot_chests(x, z):
	return [f"fill {x - 5} {FLAT_Y} {z - 10 + 2 * i} {x + 4} {FLAT_Y} {z - 10 + 2 * i} "
			f'lootr:lootr_chest[facing=north]{{LootTable:"minecraft:chests/{t}"}}' for i, t in enumerate(LOOT)]


# ---------------------------------------------------------------- W14 Immersive Weathering

WEATHER = ["minecraft:stone_bricks", "minecraft:bricks", "minecraft:copper_block", "immersive_weathering:cut_iron",
		   "immersive_weathering:plate_iron"]
WEATHERED = ["minecraft:mossy_stone_bricks", "minecraft:cracked_stone_bricks", "immersive_weathering:mossy_bricks",
			 "immersive_weathering:cracked_bricks", "minecraft:exposed_copper", "immersive_weathering:exposed_cut_iron",
			 "immersive_weathering:exposed_plate_iron"]


def layers(blocks, sources=()):
	"""Five open layers of 100 x 100, air between; `sources`: (layer, block) with three rows of moss to spread from."""
	def build(x, z):
		cmds = [f"fill {x - 50} {FLAT_Y + 2 * i} {z - 50} {x + 49} {FLAT_Y + 2 * i} {z + 49} {b}"
				for i, b in enumerate(blocks)]
		for i, b in sources:
			cmds += [f"fill {x - 50} {FLAT_Y + 2 * i} {z + dz} {x + 49} {FLAT_Y + 2 * i} {z + dz} {b}" for dz in (-30, 0, 30)]
		return cmds + [f"tp bot1 {x} {FLAT_Y} {z + 53}"]
	return build


def weathering(blocks, speed, sources=()):
	return scene(8, 56, layers(blocks, sources), stand=(0, 53), prep_wait=6, settle=5, measure=60,
				 start=lambda x, z: [f"gamerule randomTickSpeed {speed}"], teardown=["gamerule randomTickSpeed 3"],
				 probe=lambda x, z: [f"cdevtest count {x - 50} {FLAT_Y} {z - 50} {x + 49} {FLAT_Y + 8} {z + 49} {b}"
									 for b in WEATHER + WEATHERED])


MOSS = ((0, "minecraft:mossy_stone_bricks"), (1, "immersive_weathering:mossy_bricks"))

FU_SCENES = [
	dict(id="C02", title="cooking table opened 20 times over 1,000 foods in counters", features=["cooking", "kitchen"], **C02),
	dict(id="C04-base", title="crop field baseline: soil and water only, random ticks x20", features=["crops"],
		 **field(field_bed, 60, prep_wait=8)),
	dict(id="C04-r3", title="4,096 mixed crops, normal random ticks", features=["crops"], **field(field_crops, 3)),
	dict(id="C04-r60", title="4,096 mixed crops, random ticks x20", features=["crops"], **field(field_crops, 60)),
	dict(id="C17", title="the crop field over 1,024 rich soil and compost, random ticks x20", features=["crops", "compost"],
		 **field(lambda x, z: field_soil(x, z) + field_crops(x, z), 60, "farmersdelight:rich_soil_farmland",
				 "farmersdelight:organic_compost", "farmersdelight:rich_soil")),
	dict(id="C26", title="C17 with 240 wild crops at the edge, random ticks x20", features=["crops", "wild"],
		 **field(lambda x, z: field_soil(x, z) + field_wild(x, z) + field_crops(x, z), 60, *WILD)),
	dict(id="C23", title="12 season changes over the crop field, one every 5 s", features=["crops", "season"],
		 **field(field_crops, 3, measure=75, parts=True,
				 start=jobs("season 300 100 12 list " + " | ".join(f"season set {s}" for s in SEASONS)),
				 probe=lambda x, z: ["fu stat", "season get", "cdevtest season minecraft:plains"]
				 + field_probe()(x, z), teardown=["season set MID_SUMMER"])),
	dict(id="C12", title="hoe harvest of 64 x 64 ripe wheat, a click every 4 ticks, then every tick",
		 features=["crops", "hoe"],
		 **scene(2, 40, hoe_field, stand=(0, -34), measure=94, parts=True, start=hoe_start,
				 probe=lambda x, z: ["fu stat", f"cdevtest ages {x - 32} {FLAT_Y} {z - 32} {x + 31} {FLAT_Y} {z + 31} minecraft:wheat",
									 "execute if entity @e[type=minecraft:item]"])),
	dict(id="C14", title="hoppers feeding 40 cooking pots with food of no recipe", features=["cooking", "hopper"],
		 **scene(3, 20, pots, stand=(0, 6), measure=110, parts=True, start=pots_start,
				 probe=lambda x, z: ["fu stat", f"cdevtest inv {x - 4} {FLAT_Y + 1} {z - 2}", f"cdevtest inv {x + 3} {FLAT_Y + 1} {z + 2}",
									 f"cdevtest count {x - 4} {FLAT_Y + 1} {z - 2} {x + 3} {FLAT_Y + 1} {z + 2} farmersdelight:cooking_pot"])),
	dict(id="W04", title="crafting table, stonecutter and smithing table through their menus", features=["crafting"],
		 **scene(4, 16, tables, measure=96, parts=True, start=tables_start, probe=["fu stat"])),
	dict(id="W11-day", title="Minecraft Comes Alive village of 40 at work", features=["village", "mca"],
		 **scene(VILLAGE, 60, village, stand=(0, 3), settle=50, measure=90, probe=VILLAGE_PROBE)),
	dict(id="W11-night", title="the same village going to bed", features=["village", "mca"], keep_bots=True, settle=5, measure=75,
		 start=["time set 12500"], probe=VILLAGE_PROBE, teardown=["time set 6000"]),
	dict(id="W12", title="trading hall (80 trades) and iron farm beside the village", features=["village", "mca", "iron"],
		 **scene(VILLAGE, 60, trade_hall, stand=(0, 22), settle=10, measure=105, parts=True, start=trade_start,
				 probe=["fu stat", "execute if entity @e[tag=fut]", "execute if entity @e[tag=fuf]", "execute if entity @e[tag=fuz]"])),
	dict(id="W13", title="a raid on the same village", features=["village", "mca", "raid"],
		 **scene(VILLAGE, 60, lambda x, z: [f"tp bot1 {x} {FLAT_Y} {z + 3}", "time set 6000"], stand=(0, 3), settle=5,
				 measure=130, parts=True, start=raid_start,
				 probe=["fu stat", "execute if entity @e[type=#minecraft:raiders]", "execute if entity @e[tag=fuv]"],
				 teardown=["kill @e[type=#minecraft:raiders]"])),
	dict(id="W18-tree", title="TreeChop: 50 spruces of 60 logs", features=["treechop"],
		 **scene(6, 60, trees, stand=(-46, -22), measure=125, parts=True, start=trees_start,
				 probe=lambda x, z: ["fu stat", f"cdevtest count {x - 44} {FLAT_Y} {z - 22} {x + 44} {FLAT_Y + 16} {z + 20} minecraft:spruce_log",
									 f"cdevtest count {x - 44} {FLAT_Y} {z - 22} {x + 44} {FLAT_Y + 16} {z + 20} minecraft:spruce_leaves"])),
	dict(id="W18-ore", title="Ore Excavation: 50 veins of 64 iron ore", features=["excavation"],
		 **scene(9, 48, veins, stand=(-42, -20), measure=88, parts=True,
				 start=lambda x, z: hold("minecraft:netherite_pickaxe{Unbreakable:1b}")
				 + jobs(f"vein 200 30 50 vein bot1 {x - 38} {FLAT_Y} {z - 18} 10 8"),
				 probe=lambda x, z: ["fu stat", f"cdevtest count {x - 40} {FLAT_Y} {z - 20} {x + 40} {FLAT_Y + 3} {z + 20} minecraft:iron_ore",
									 "pbot inv bot1 get"])),
	dict(id="W19", title="100 Lootr chests opened by one player", features=["lootr", "loot"],
		 **scene(7, 20, loot_chests, stand=(0, 12), measure=65, parts=True,
				 start=lambda x, z: ["pbot inv bot1 clear"] + jobs(
					 f"loot 200 10 100 use bot1 {at(x - 5, '%10')} {FLAT_Y} {at(z - 10, '/10*2')}"),
				 probe=lambda x, z: ["fu stat", f"cdevtest count {x - 5} {FLAT_Y} {z - 10} {x + 4} {FLAT_Y} {z + 8} lootr:lootr_chest"])),
	dict(id="W14-base", title="weathering baseline: 50,000 smooth stone, random ticks x10", features=["weathering"],
		 **weathering(["minecraft:smooth_stone"] * 5, 30)),
	dict(id="W14-r3", title="50,000 weathering blocks, normal random ticks", features=["weathering"],
		 **weathering(WEATHER, 3, MOSS)),
	dict(id="W14-r30", title="50,000 weathering blocks, random ticks x10", features=["weathering"],
		 **weathering(WEATHER, 30, MOSS)),
]


# ---------------------------------------------------------------- AM21: ten each of the never-measured Alex's Mobs

def box(x0, z0, x1, z1, height, floor, inside="air", wall="minecraft:glass"):
	"""A closed pen on the ground; rebuilding it also mends what the last mob broke."""
	return [f"fill {x0} {FLAT_Y} {z0} {x1} {FLAT_Y + height} {z1} {wall} hollow",
			f"fill {x0 + 1} {FLAT_Y} {z0 + 1} {x1 - 1} {FLAT_Y + height - 1} {z1 - 1} {inside}",
			f"fill {x0 + 1} {GROUND} {z0 + 1} {x1 - 1} {GROUND} {z1 - 1} {floor}"]


# pen name -> (offset from the site center, height, floor, contents, wall); 24 x 24 each, the bot stands between them
PENS = {"land": (28, 0, 9, "minecraft:grass_block", "air", "minecraft:glass"),
		"sand": (-28, 0, 9, "minecraft:sand", "air", "minecraft:glass"),
		"water": (0, 28, 10, "minecraft:sand", "minecraft:water", "minecraft:glass"),
		"shore": (0, -28, 9, "minecraft:sand", "air", "minecraft:glass"),
		"lava": (30, 30, 8, "minecraft:netherrack", "minecraft:lava", "minecraft:glass"),
		"dark": (-30, 30, 9, "minecraft:stone", "air", "minecraft:stone")}


def pen(name, x, z):
	dx, dz, height, floor, inside, wall = PENS[name]
	cx, cz = x + dx, z + dz
	cmds = box(cx - 12, cz - 12, cx + 12, cz + 12, height, floor, inside, wall)
	if name == "shore":  # half of it a pool two deep in the ground
		cmds.append(f"fill {cx - 11} {GROUND - 1} {cz - 11} {cx} {GROUND} {cz + 11} minecraft:water")
	return cmds


def pens(x, z):
	return [c for name in PENS for c in pen(name, x, z)]


CLEAN = ["kill @e[type=!minecraft:player]"]


def ten(mob, where, extra=None):
	"""Ten of one mob in its pen, on a site all of them share. Without NBT, so the mob's own spawn setup runs (the void
	worm gets its length there); persistence and the tag come after. extra: more mobs 30 s into the window."""
	def build(x, z):
		if where:
			cx, cz = x + PENS[where][0], z + PENS[where][1]
			y = FLAT_Y + (3 if where in ("water", "lava") else 0)
			cmds = pen(where, x, z)
		else:
			cx, cz, y, cmds = x, z + 40, FLAT_Y + 40, []
		cmds += summon_scatter([mob], 10, cx - 9, cz - 9, cx + 9, cz + 9, y, "", seed=7)
		cmds.append(f"tag @e[type={mob}] add fum")
		if where:
			cmds.append("execute as @e[tag=fum] run data merge entity @s {PersistenceRequired:1b}")
		return [c.rstrip() for c in cmds]

	def start(x, z):
		if not extra:
			return ["fu clear"]
		cx, cz = x + PENS[where][0], z + PENS[where][1]
		y = FLAT_Y + (3 if where == "water" else 0)
		return jobs(f"prey 600 1 6 cmd summon {extra} {at(cx - 6, '*2')} {y} {cz}")

	name = mob.split(":")[1]
	return dict(title=f"10 x {name.replace('_', ' ')}" + (f", {extra.split(':')[1].replace('_', ' ')} from 30 s on" if extra else ""),
				features=["alexsmobs", name],
				**scene(0, 48, build, prep_wait=3, settle=5, measure=60, parts=bool(extra), start=start, teardown=CLEAN,
						probe=["fu stat", "execute if entity @e[tag=fum]", f"execute if entity @e[type={mob}]"]))


A21 = [("hammerhead_shark", "water", "minecraft:squid"), ("tarantula_hawk", "land", "minecraft:spider"),
	   ("laviathan", "lava")]
# by name; the void worms (no pen, they fly far) last
AM21 = [("bone_serpent", "lava"), ("comb_jelly", "water"), ("cosmaw", "land"), ("crimson_mosquito", "land"),
		("dropbear", "dark"), ("enderiophage", "land"), ("farseer", "land"), ("guster", "sand"), ("mantis_shrimp", "shore"),
		("mimicube", "land"), ("murmur", "dark"), ("platypus", "shore"), ("rain_frog", "sand"), ("sea_bear", "water"),
		("skelewag", "water"), ("skreecher", "dark"), ("sunbird", "land"), ("terrapin", "shore"), ("tusklin", "land"),
		("warped_mosco", "land"), ("void_worm", None)]


# ---------------------------------------------------------------- AMB: what Creative Compat's Am* mixins change

def herd(mob, leader, n, gap, half):
	"""Two herds out of each other's sight. West: the leader stands behind a wall, so every path of the first follower
	fails (AmCaravanCooldown's wait). East: leader and followers in one pen, a caravan that walks."""
	def build(x, z):
		cmds = []
		for cx, walled in ((x - 40, True), (x + 40, False)):
			cmds += walls(cx - half, z - half, cx + half, z + half, FLAT_Y, "minecraft:glass", 5)
			lead = f'{{{leader}:1b,PersistenceRequired:1b,Tags:["fub","full"]}}'
			if walled:
				cmds += walls(cx - half - gap, z - 4, cx - half, z + 4, FLAT_Y, "minecraft:glass", 5)
				cmds.append(f"summon {mob} {cx - half - gap // 2} {FLAT_Y} {z} {lead}")
			else:
				cmds.append(f"summon {mob} {cx} {FLAT_Y} {z} {lead}")
			cmds += summon_scatter([mob], n, cx - half + 2, z - half + 2, cx + half - 2, z + half - 2, FLAT_Y,
								   f'{{{leader}:0b,PersistenceRequired:1b,Tags:["fub"]}}', seed=3)
		return cmds
	return build


def bears(x, z):
	"""No beehive anywhere: every search reads its whole box (32 blocks around before AmSearchRange, 16 with it)."""
	return walls(x - 14, z - 14, x + 14, z + 14, FLAT_Y, "minecraft:glass", 5) + summon_scatter(
		["alexsmobs:grizzly_bear"], 20, x - 11, z - 11, x + 11, z + 11, FLAT_Y, '{PersistenceRequired:1b,Tags:["fub"]}', seed=3)


def gliders(x, z):
	"""40 sugar gliders between log walls in lanes one block wide, so each has a wall to hold on to."""
	y = FLAT_Y
	cmds = [f"fill {x - 6} {y} {z - 9} {x + 6} {y + 9} {z + 9} minecraft:oak_log"]
	for i in range(5):
		lane = x - 4 + 2 * i
		cmds.append(f"fill {lane} {y} {z - 8} {lane} {y + 8} {z + 8} air")
		cmds += [f"summon alexsmobs:sugar_glider {lane}.5 {y + 4} {z - 7 + 2 * j}.5 "
				 '{PersistenceRequired:1b,Tags:["fub"]}' for j in range(8)]
	return cmds


def ants(x, z):
	"""20 ants with a leaf and 20 without. The caravan goal needs both at once and never searches: no difference."""
	cmds = walls(x - 10, z - 10, x + 10, z + 10, FLAT_Y, "minecraft:glass", 5)
	for leaf in (1, 0):
		cmds += summon_scatter(["alexsmobs:leafcutter_ant"], 20, x - 8, z - 8, x + 8, z + 8, FLAT_Y,
							   f'{{Leaf:{leaf}b,PersistenceRequired:1b,Tags:["fub"]}}', seed=3 + leaf)
	return cmds


def squid_pool(x, z):
	"""10 giant squid and 3 cachalot whales in 46 x 46 x 14 of water. Since the 2026-11-24 jars the
	squid no longer flee whales but fight them; every kept Compat jar has that already, so old and new should match."""
	y = FLAT_Y
	cmds = walls(x - 24, z - 24, x + 23, z + 23, y, "minecraft:glass", 14)
	cmds.append(f"fill {x - 23} {y} {z - 23} {x + 22} {y + 13} {z + 22} minecraft:water")
	tail = '{PersistenceRequired:1b,Tags:["fub"]}'
	cmds += summon_scatter(["alexsmobs:giant_squid"], 10, x - 20, z - 20, x + 20, z + 20, y + 5, tail, seed=3)
	return cmds + summon_scatter(["alexsmobs:cachalot_whale"], 3, x - 12, z - 12, x + 12, z + 12, y + 6, tail, seed=5)


def amb(k, half, build, stand, mob, settle=6, **more):
	return scene(k, half, build, stand=stand, settle=settle, measure=60, teardown=CLEAN, start=["fu clear"],
				 probe=["execute if entity @e[tag=fub]", f"execute if entity @e[type={mob}]"] + more.pop("checks", []), **more)


FM_SCENES = [dict(id="FM00", title="the empty mob pens (baseline)", features=["alexsmobs"],
				  **scene(0, 48, pens, settle=10, measure=60, probe=["execute if entity @e[type=!minecraft:player]"]))]
FM_SCENES += [dict(id="A21-" + m[0].split("_")[0], **ten("alexsmobs:" + m[0], *m[1:])) for m in A21]
FM_SCENES += [dict(id=f"FM{i:02d}", **ten("alexsmobs:" + m[0], *m[1:])) for i, m in enumerate(AM21, 1)]
FM_SCENES += [
	dict(id="AMB-elephant", title="2 herds of 10 elephants, one behind a wall from its leader", features=["alexsmobs", "amb"],
		 **amb(1, 70, herd("alexsmobs:elephant", "Tusked", 10, 10, 12), (0, 0), "alexsmobs:elephant")),
	dict(id="AMB-gorilla", title="2 troops of 10 gorillas, one behind a wall from its silverback", features=["alexsmobs", "amb"],
		 **amb(2, 70, herd("alexsmobs:gorilla", "Silverback", 10, 6, 7), (0, 0), "alexsmobs:gorilla")),
	dict(id="AMB-grizzly", title="20 grizzly bears, no beehive in reach", features=["alexsmobs", "amb"],
		 **amb(3, 40, bears, (0, 20), "alexsmobs:grizzly_bear")),
	dict(id="AMB-glider", title="40 sugar gliders between log walls", features=["alexsmobs", "amb"],
		 **amb(4, 24, gliders, (0, 16), "alexsmobs:sugar_glider")),
	dict(id="AMB-ant", title="40 leafcutter ants, half of them with a leaf", features=["alexsmobs", "amb"],
		 **amb(5, 24, ants, (0, 16), "alexsmobs:leafcutter_ant")),
	dict(id="AMB-squid", title="10 giant squid and 3 cachalot whales in one pool", features=["alexsmobs", "amb"],
		 **amb(6, 40, squid_pool, (0, 30), "alexsmobs:giant_squid",
			   checks=["execute if entity @e[type=alexsmobs:cachalot_whale]"])),
]


# ---------------------------------------------------------------- FN: normal world

def travel_setup(ctx):
	"""First visits before the window (their chunks are generated then), with a glass floor in the Nether and the End."""
	cmds = []
	for dim, bx, by in (("the_nether", 8, 100), ("the_end", 1200, 70)):
		run = f"execute in minecraft:{dim} run "
		cmds += [run + f"forceload add {bx} 0", "@wait 6",
				 run + f"fill {bx - 2} {by} -2 {bx + 2} {by + 3} 2 air",
				 run + f"fill {bx - 2} {by - 1} -2 {bx + 2} {by - 1} 2 minecraft:glass",
				 run + f"forceload remove {bx} 0", run + f"tp bot1 {bx} {by} 0", "@wait 15"]
	return cmds + ["execute in minecraft:overworld run tp bot1 {} {} {}".format(*ctx.spawn)]


def travel_start(ctx):
	home = "execute in minecraft:overworld run tp bot1 {} {} {}".format(*ctx.spawn)
	return jobs("travel 200 200 11 list execute in minecraft:the_nether run tp bot1 8 100 0 | " + home
				+ " | execute in minecraft:the_end run tp bot1 1200 70 0 | " + home)


FN_SCENES = [
	# must be the first after the boot: the search ends when it finds the pool (seed 8675309: try 91, about 45 s at one
	# try per 10 ticks, about 15 min at one per 200)
	dict(id="AMB-pupfish", title="Alex's Mobs' pupfish pool search right after the boot", features=["alexsmobs", "amb"],
		 settle=0, measure=30, parts=True, start=jobs("column 400 5 30 pupcol"), probe=["fu stat"]),
	dict(id="W20", title="a dimension change every 10 s", features=["travel", "dimension"],
		 prep=lambda ctx: ["pbot spawn bot1 {} {} {}".format(*ctx.spawn)], prep_wait=10, setup=travel_setup, settle=20,
		 measure=125, parts=True, start=travel_start, probe=["fu stat", "cdevtest player bot1", "cdevtest tickets"]),
]

INIT = gamerules_fixed(6000) + ["gamerule doMobSpawning false", "gamerule randomTickSpeed 3", "difficulty normal"]
FLAT = {"difficulty": "normal", "spawn-monsters": "false", "spawn-animals": "true"}

GROUPS = [
	dict(id="FU", title="follow-up scenes, flat lab", world="flat", level="fu", props=FLAT, init=INIT, probes=[PROBE],
		 scenarios=FU_SCENES),
	# the pens' mobs drop nothing, and the warped mosco cannot break its pen
	dict(id="FM", title="Alex's Mobs, flat lab", world="flat", level="fm", props=FLAT,
		 init=INIT + ["gamerule doMobLoot false"], probes=[PROBE], scenarios=FM_SCENES),
	dict(id="FN", title="pupfish search and dimension travel, normal world", world="normal", level="fn",
		 props={"difficulty": "normal", "spawn-monsters": "false", "level-seed": "8675309"}, init=INIT, probes=[PROBE],
		 scenarios=FN_SCENES),
]
