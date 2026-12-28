# SPDX-License-Identifier: GPL-3.0-only
"""Loot piles before and after (feature_writeup/plan_item_piles.md; rows performance-and-server #61 to #63). One jar:
Creative Atmosphere's [perf.loot_piles] switches go off (before) and on (after) with `/cdevbench lootpiles` (Creative
Devtools), so nothing else differs. IP01 measures one and the same pile in six states, off again at the end (drift). IP02 to
IP04 and the harvest and felling of plans/followup.py run three times: off, without restingFluids, with the defaults.
Run ip1 (2026-12-27) had the first three switches only: its -on is all of them, its rows -KEY one switch alone.

    python3 tools/perf/suite/perf_suite.py plan lootpiles --check-ids      dry print, no server
    setsid nohup python3 tools/perf/suite/perf_suite.py run lootpiles ip2 > /dev/null 2>&1 &

Every probe repeats the switches and the item count: a row counts only when both are as its title says.
"""
import followup as F
from builders import FLAT_Y, gamerules_fixed

ITEMS = ["wheat", "wheat_seeds", "spruce_log", "stick", "cobblestone", "raw_iron", "bread", "glass_bottle"]
NBT = '{Item:{id:"minecraft:%s",Count:64b},Tags:["%s"],Age:-32768s,PickupDelay:32767s}'
FIRST = ("collidableOnly", "restingChecks")  # the pack as measured in ip1, less cachedRules
SHIPPED = FIRST + ("restingFluids",)  # the defaults


def switch(*on):
	"""Every switch off, then the named ones on ("all" for all)."""
	return ["cdevbench lootpiles all false"] + [f"cdevbench lootpiles {k} true" for k in on]


def pile(x, z, tag, step_x, step_z, copies, y=FLAT_Y):
	"""32 full stacks (8 x 4, eight items; full stacks never merge), then each command in copies doubles them."""
	cmds = [f"summon item {x + step_x * i + 0.5} {y} {z + step_z * j + 0.5} " + NBT % (ITEMS[(i + j) % 8], tag)
			for j in range(4) for i in range(8)]
	n = 32
	for dx, dz in copies:
		# a copy keeps no item, so one command per item: 8 per doubling
		cmds += [f'execute at @e[type=item,tag={tag},nbt={{Item:{{id:"minecraft:{it}"}}}}] run summon item '
				 f"~{dx} ~ ~{dz} " + NBT % (it, tag + "n") for it in ITEMS]
		cmds += [f"tag @e[type=item,tag={tag}n] add {tag}", f"tag @e[type=item,tag={tag}] remove {tag}n"]
		n *= 2
	return cmds, n


def spread(x, z):
	"""2,048 stacks over 64 x 64, as after the harvest of C12."""
	return pile(x - 32, z - 32, "ipa", 1, 2, [(8, 0), (16, 0), (32, 0), (0, 8), (0, 16), (0, 32)])[0]


def dense(x, z):
	"""1,024 stacks in 8 x 4 blocks."""
	return pile(x - 4, z - 2, "ipb", 1, 1, [(0, 0)] * 5)[0]


def pond(x, z):
	"""512 stacks in still water, 3 deep: some float, some sink."""
	return ([f"fill {x - 17} {FLAT_Y - 3} {z - 17} {x + 16} {FLAT_Y - 1} {z + 16} minecraft:water"]
			+ pile(x - 16, z - 16, "ipc", 1, 2, [(8, 0), (16, 0), (0, 8), (0, 16)])[0])


def boats(x, z):
	"""The spread pile with 48 boats and 16 shulkers on it: what the index still has to test."""
	cmds = pile(x - 32, z - 32, "ipd", 1, 2, [(8, 0), (16, 0), (32, 0), (0, 8), (0, 16), (0, 32)])[0]
	for i in range(64):
		at = f"{x - 28 + 8 * (i % 8)} {FLAT_Y} {z - 28 + 8 * (i // 8)}"
		cmds.append(f"summon shulker {at} {{NoAI:1b,PersistenceRequired:1b}}" if i % 4 == 3 else f"summon boat {at}")
	return cmds


def probe(tag=None):
	sel = f"@e[type=item,tag={tag}]" if tag else "@e[type=item]"
	return ["cdevbench lootpiles", f"execute if entity {sel}"]


def pile_scenes(sid, title, build, k, half, tag, states):
	"""One pile, measured once per state; it stays in place between the windows and goes after the last."""
	out = []
	for i, (suffix, on, text) in enumerate(states):
		row = dict(id=f"{sid}-{suffix}", title=f"{title}: {text}", features=["items", "lootpiles"], measure=60)
		if i == 0:
			row.update(F.scene(k, half, build, stand=(0, half - 4), measure=60))
			row["start"] = []
		else:
			row.update(keep_bots=True, jfr=True)
		first = row.get("setup") or (lambda ctx: [])
		row["setup"] = (lambda ctx, fn=first, sw=switch(*on): sw + fn(ctx))
		row["settle"] = 20 if i == 0 else 8
		row["probe"] = probe(tag)
		if i == len(states) - 1:
			row["teardown"] = ["kill @e[type=item]", "kill @e[type=boat]", "kill @e[type=shulker]"]
		out.append(row)
	return out


def played(sid, title, k, half, build, stand, measure, start, checks):
	"""A followup scene with real tool use on two fresh sites: before, then after."""
	out = []
	for i, (suffix, on, text) in enumerate(BEFORE_AFTER):
		row = dict(id=f"{sid}-{suffix}", title=f"{title}: {text}", features=["items", "lootpiles"],
				   **F.scene(k + i, half, build, stand=stand, measure=measure, parts=True, start=start))
		row["setup"] = (lambda ctx, fn=row["setup"], sw=switch(*on): sw + fn(ctx))
		row["probe"] = ["fu stat"] + checks
		row["teardown"] = ["fu clear", "kill @e[type=item]"]
		out.append(row)
	return out


BEFORE_AFTER = [("off", (), "all off"), ("ab", FIRST, "without restingFluids"), ("on", SHIPPED, "the defaults")]
EACH = [("off", (), "all off"), ("fluids", ("restingFluids",), "only restingFluids"), ("ab", FIRST, "without restingFluids"),
		("on", SHIPPED, "the defaults"), ("all", ("all",), "cachedRules too"), ("off2", (), "all off again")]

SCENES = [dict(id="IP00", title="baseline: one bot, no items", features=["items"],
			   **F.scene(0, 16, lambda x, z: [], measure=60))]
SCENES += pile_scenes("IP01", "2,048 resting stacks over 64 x 64", spread, 1, 40, "ipa", EACH)
SCENES += pile_scenes("IP02", "1,024 stacks in 8 x 4 blocks", dense, 2, 16, "ipb", BEFORE_AFTER)
SCENES += pile_scenes("IP03", "512 stacks in water", pond, 3, 24, "ipc", BEFORE_AFTER)
SCENES += pile_scenes("IP04", "2,048 stacks among 48 boats and 16 shulkers", boats, 4, 40, "ipd", BEFORE_AFTER)
SCENES += played("IP05", "hoe harvest of 64 x 64 ripe wheat (C12)", 5, 40, F.hoe_field, (0, -34), 94, F.hoe_start, probe())
SCENES += played("IP06", "TreeChop: 50 spruces of 60 logs (W18-tree)", 8, 60, F.trees, (-46, -22), 125, F.trees_start, probe())

GROUPS = [dict(id="IP", title="loot piles, flat lab", world="flat", level="ip", props=F.FLAT, init=F.INIT,
			   probes=[F.PROBE], scenarios=SCENES)]
