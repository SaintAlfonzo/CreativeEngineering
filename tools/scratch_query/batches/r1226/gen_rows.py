#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes trees.qb (alcohol/vineryport #28) and drinks.qb (brewin-port #4) of run r1226: rows with one block of steps per
tree or drink. Drink values come from feature_writeup/audits/2026-12-24/drinks.csv."""
import csv
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.path.abspath(os.path.join(HERE, "../../../.."))
LICENSE = "# SPDX-License-Identifier: GPL-3.0-only\n# Written by gen_rows.py (run r1226, plan_1.4.0_setup.md follow-up).\n\n"

FD = {"bayberry": "spruce", "durian": "jungle", "fig": "oak", "hawberry": "spruce", "kiwi": "jungle", "lychee": "jungle",
	  "mango": "jungle", "mangosteen": "oak", "orange": "oak", "peach": "jungle", "pear": "birch", "persimmon": "spruce"}
TREES = [("apple", "vinery:apple", "vinery:apple_leaves", "vinery:apple_log", "vinery:apple_tree_sapling"),
		 ("cherry", "vinery:dark_cherry", "vinery:cherry_leaves", "vinery:cherry_log", "vinery:cherry_sapling")]
TREES += [(k, f"fruitsdelight:tree/{k}_tree", f"fruitsdelight:{k}_leaves", f"minecraft:{v}_log", f"fruitsdelight:{k}_sapling")
		  for k, v in FD.items()]
X0, Z0, GAP, Y = 20000, 20000, 32, -60


def box(i):
	x = X0 + i * GAP
	return x, Z0, x + GAP - 1, Z0 + GAP - 1


def lots(test):
	return f'shell [ {test} ] && echo ok || {{ echo "NOT {test}"; exit 1; }}'


def trees():
	o = [LICENSE + "@@section 1", "@@title r1226 server: fruit trees keep growing", "@@family server/blocks/farming",
		 "@@feature vinery", "@@date 2026-12-26", "@@reviewed 2026-12-26", "@@jars creativedelight creativebrewing creativedevtools",
		 "@@prep difficulty=normal spawn-monsters=false spawn-animals=false", ""]
	n = len(TREES)
	x2 = X0 + n * GAP - 1
	o += ["## SQ-VN-27 | Fruit trees: each of the 14 kinds grows one branch per 7 days, none before, one after a long absence",
		  "@group A",
		  "@commands one natural tree of each kind on grass; random ticks today, after 7 days, again the same day, after 100 more days; logs counted each time",
		  "@pass no log on the first day; 2 or 3 more logs after 7 days (a tree whose ends were all blocked may need the next day); none again the same day; at most 3 more after 100 days",
		  "@fails trees/FruitTreeGrowth, the two leaf mixins, [fruit_tree_growth.trees] in creativedelight-common.toml",
		  "@from alcohol/vineryport #28", "pace 0.1", "> gamerule doDaylightCycle false", "> gamerule doWeatherCycle false",
		  f"> forceload add {X0} {Z0} {x2} {Z0 + GAP - 1}", "sleep 6", "> time set 1000"]
	for i, (k, feat, leaves, log, _) in enumerate(TREES):
		x, z, xe, ze = box(i)
		o += [f"> fill {x} -61 {z} {xe} -61 {ze} minecraft:grass_block", f"> place feature {feat} {x + 16} {Y} {z + 16}",
			  f"> cdevtest count {x} {Y} {z} {xe} {Y + 45} {ze} {log}", f"capture A{i} verb=count .*\\bn=([1-9]\\d*)"]

	def grow(times=3):
		return [f"> cdevtest randomtick {box(i)[0]} {Y} {box(i)[1]} {box(i)[2]} {Y + 45} {box(i)[3]} {times}" for i in range(n)]

	def count(tag):
		out = []
		for i, t in enumerate(TREES):
			x, z, xe, ze = box(i)
			out += [f"> cdevtest count {x} {Y} {z} {xe} {Y + 45} {ze} {t[3]}", f"capture {tag}{i} verb=count .*\\bn=(\\d+)"]
		return out
	o += grow() + count("B")
	o += [lots(" -a ".join(f"{{B{i}}} -eq {{A{i}}}" for i in range(n)))]
	# 7 whole days: every tree is due (the first wait is 1 to 7 days); a second day for a tree with no free end the first time
	o += ["> time add 168000"] + grow() + count("C")
	o += grow() + count("D") + [lots(" -a ".join(f"{{D{i}}} -eq {{C{i}}}" for i in range(n)))]
	o += ["> time add 24000"] + grow() + count("E")
	o += [f'shell echo "{" ".join(f"{t[0]}:{{A{i}}}:{{E{i}}}" for i, t in enumerate(TREES))}" | tr " " "\\n" | awk -F: \'{{d=$3-$2; print $1, $2, $3; if (d<2 || d>3) bad=1}} END {{exit bad}}\'']
	o += ["> time add 2400000"] + grow() + count("F")
	o += [f'shell echo "{" ".join(f"{t[0]}:{{E{i}}}:{{F{i}}}" for i, t in enumerate(TREES))}" | tr " " "\\n" | awk -F: \'{{d=$3-$2; print $1, $2, $3; if (d<0 || d>3) bad=1; if (d>1) ok++}} END {{exit bad || ok<10}}\'']
	o += [f"look shell output: every tree gained 2 or 3 logs after 7 days and most again after 100 days",
		  "reject (\\[cdevtest\\] .*(done=0|error=)|Unknown or incomplete command|Incorrect argument for command)", ""]

	big = [("pear", 12), ("peach", 11), ("apple", 0)]
	bz, side, top = Z0 + 256, 71, 49
	o += ["## SQ-VN-28 | Fruit trees: 40 weeks of growth stay sound: more logs and leaves, no bare branch, no leaf rotting away",
		  "@group A", "@commands a pear, a peach and an apple tree with 72 x 72 blocks of room each, random ticks 40 times a week apart",
		  "@pass each gains 40 to 125 logs and more leaves; no leaves are left at distance 7",
		  "@fails FruitTreeGrowth.openEnd / touches (runs out of ends), leaf distances", "@from alcohol/vineryport #28", "pace 0.05",
		  "> gamerule doDaylightCycle false"]
	bx = [X0 + 96 * j for j in range(3)]
	for j, (k, i) in enumerate(big):
		x = bx[j]
		o += [f"> forceload add {x - 16} {bz - 16} {x + side + 8} {bz + side + 8}", "sleep 4", f"> fill {x} -61 {bz} {x + side} -61 {bz + side} minecraft:grass_block",
			  f"> place feature {TREES[i][1]} {x + 36} {Y} {bz + 36}",
			  f"> cdevtest count {x} {Y} {bz} {x + side} {Y + top} {bz + side} {TREES[i][3]}", f"capture G{j} verb=count .*\\bn=([1-9]\\d*)",
			  f"> cdevtest count {x} {Y} {bz} {x + side} {Y + top} {bz + side} {TREES[i][2]}", f"capture L{j} verb=count .*\\bn=(\\d+)"]
	o += ["repeat 41", "> time add 168000"]
	o += [f"> cdevtest randomtick {x + 16} {Y} {bz + 16} {x + side - 16} {Y + 30} {bz + side - 16} 2" for x in bx] + ["end"]
	for j, (k, i) in enumerate(big):
		x = bx[j]
		at = f"{x} {Y} {bz} {x + side} {Y + top} {bz + side}"
		o += [f"> cdevtest count {at} {TREES[i][3]}", f"capture H{j} verb=count .*\\bn=(\\d+)", f"> cdevtest count {at} {TREES[i][2]}", f"capture M{j} verb=count .*\\bn=(\\d+)",
			  f"> cdevtest ages {at} {TREES[i][2]} prop=distance"]
	o += ["look the three distance histograms have no 7 (or a handful about to fall)"]
	o += [f'shell echo "{" ".join(f"{k}:{{G{j}}}:{{H{j}}}:{{L{j}}}:{{M{j}}}" for j, (k, i) in enumerate(big))}" | tr " " "\\n" | awk -F: \'{{print; if ($3-$2<40 || $3-$2>125 || $5<=$4) bad=1}} END {{exit bad}}\'', ""]

	x, z = X0, Z0 + 96
	o += ["## SQ-VN-29 | Fruit trees: a branch takes nothing built: stone, planks and glass around a tree stay",
		  "@group A", "@commands a pear and an orange tree with every air block around them filled with stone, 30 weeks of random ticks",
		  "@pass the stone count does not change", "@fails FruitTreeGrowth.givesWay", "@from alcohol/vineryport #28", "pace 0.1",
		  "> gamerule doDaylightCycle false", f"> forceload add {x} {z} {x + 31} {z + 15}", "sleep 3", f"> fill {x} -61 {z} {x + 31} -61 {z + 15} minecraft:grass_block",
		  f"> place feature fruitsdelight:tree/pear_tree {x + 8} {Y} {z + 8}", f"> place feature fruitsdelight:tree/orange_tree {x + 24} {Y} {z + 8}",
		  f"> fill {x} {Y} {z} {x + 31} {Y + 14} {z + 15} minecraft:stone replace minecraft:air",
		  f"> cdevtest count {x} {Y} {z} {x + 31} {Y + 14} {z + 15} minecraft:stone", "capture S1 verb=count .*\\bn=(\\d+)",
		  "repeat 30", "> time add 168000", f"> cdevtest randomtick {x} {Y} {z} {x + 31} {Y + 14} {z + 15} 2", "end",
		  f"> cdevtest count {x} {Y} {z} {x + 31} {Y + 14} {z + 15} minecraft:stone", "capture S2 verb=count .*\\bn=(\\d+)",
		  lots("{S2} -ge {S1}"), f"> fill {x} {Y} {z} {x + 31} {Y + 14} {z + 15} minecraft:air", ""]

	x, z = X0 + 64, Z0 + 96
	o += ["## SQ-VN-30 | Fruit tree leaves drop a quarter of the saplings; other trees and every other drop as before",
		  "@group A", "@commands loot of one leaf of each fruit tree but durian (its leaves never drop saplings) 8,000 times, and of oak leaves",
		  "@pass 55 to 150 saplings each (5 % x 0.25 = 100); oak 320 to 480 (5 %)", "@fails FruitTreeSaplingsModifier, glm_entries.json, a leaf table without a sapling",
		  "@from alcohol/vineryport #28", "pace 0.1", f"> forceload add {x} {z} {x + 15} {z + 15}", "sleep 3"]
	# durian leaves never drop a sapling (Fruits Delight's own table)
	drop = [t for t in TREES if t[0] != "durian"]
	for k, _, leaves, log, sap in drop + [("oak", "", "minecraft:oak_leaves", "", "minecraft:oak_sapling")]:
		o += [f"> setblock {x + 4} {Y} {z + 4} {leaves}[persistent=false,distance=1]", f"> cdevtest loot {x + 4} {Y} {z + 4} rolls=8000",
			  f"capture N{k} verb=loot state=.*{leaves}.*{sap}:(\\d+)"]
	o += [f'shell echo "{" ".join(f"{t[0]}:{{N{t[0]}}}" for t in drop)}" | tr " " "\\n" | awk -F: \'{{print; if ($2<55 || $2>150) bad=1}} END {{exit bad}}\'',
		  lots("{Noak} -ge 320 -a {Noak} -le 480"), f"> setblock {x + 4} {Y} {z + 4} minecraft:air", ""]

	x, z = X0 + 128, Z0 + 96
	o += ["## SQ-VN-31 | Fruit tree settings: a tree switched off stands still and keeps its saplings, largestSize stops a tree",
		  "@group A", "@commands pear = false and largestSize = 8, restart; a pear, an orange and a persimmon tree, 6 weeks of random ticks; loot of a pear leaf",
		  "@pass the pear keeps its logs and gives 320 to 480 saplings of 8,000; the orange stops at 8 logs; the persimmon (over 8 from the start) gains none",
		  "@fails FruitTrees.build (read at server start), FruitTreeGrowth largestSize", "@from alcohol/vineryport #28", "pace 0.1",
		  'edit python3 "$INST/tools/scratch_query/qrun.py" toml config/creativedelight-common.toml fruit_tree_growth.trees pear false',
		  'edit python3 "$INST/tools/scratch_query/qrun.py" toml config/creativedelight-common.toml fruit_tree_growth largestSize 8',
		  "restart", "> gamerule doDaylightCycle false", f"> forceload add {x} {z} {x + 95} {z + 31}", "sleep 4", f"> fill {x} -61 {z} {x + 95} -61 {z + 31} minecraft:grass_block"]
	three = [("pear", "minecraft:birch_log"), ("orange", "minecraft:oak_log"), ("persimmon", "minecraft:spruce_log")]
	for j, (k, log) in enumerate(three):
		o += [f"> place feature fruitsdelight:tree/{k}_tree {x + 16 + 32 * j} {Y} {z + 16}", f"> cdevtest count {x + 32 * j} {Y} {z} {x + 32 * j + 31} {Y + 40} {z + 31} {log}", f"capture P{j} verb=count .*\\bn=([1-9]\\d*)"]
	o += ["repeat 6", "> time add 168000"] + [f"> cdevtest randomtick {x + 32 * j} {Y} {z} {x + 32 * j + 31} {Y + 40} {z + 31} 3" for j in range(3)] + ["end"]
	for j, (k, log) in enumerate(three):
		o += [f"> cdevtest count {x + 32 * j} {Y} {z} {x + 32 * j + 31} {Y + 40} {z + 31} {log}", f"capture Q{j} verb=count .*\\bn=(\\d+)"]
	o += [lots("{Q0} -eq {P0} -a {Q1} -eq 8 -a {Q2} -eq {P2}"), f"> setblock {x + 2} {Y} {z + 2} fruitsdelight:pear_leaves[persistent=false,distance=1]",
		  f"> cdevtest loot {x + 2} {Y} {z + 2} rolls=8000", "capture R verb=loot .*fruitsdelight:pear_sapling:(\\d+)", lots("{R} -ge 320 -a {R} -le 480"),
		  'edit python3 "$INST/tools/scratch_query/qrun.py" toml config/creativedelight-common.toml fruit_tree_growth.trees pear true',
		  'edit python3 "$INST/tools/scratch_query/qrun.py" toml config/creativedelight-common.toml fruit_tree_growth largestSize 0', "restart", ""]
	o = [y for x in o for y in (["sleep 0.6", x] if x.startswith("capture ") else [x])]  # the reply comes a moment after the command
	open(os.path.join(HERE, "trees.qb"), "w").write("\n".join(o))


def drinks():
	rows = list(csv.DictReader(open(os.path.join(INST, "feature_writeup/audits/2026-12-24/drinks.csv"))))
	o = [LICENSE + "@@section 1", "@@title r1226 server: drink values", "@@family server/data/food", "@@feature creative_delight_drinks alcohol raspberry_pie",
		 "@@date 2026-12-26", "@@reviewed 2026-12-26", "@@jars creativedelight creativebrewing creativedevtools", "@@prep difficulty=normal spawn-monsters=false spawn-animals=false", "",
		 "## SQ-DRK-12 | Every drink has the hunger and saturation of the owner's table",
		 "@group A", f"@commands `cdevtest food` for the {len(rows)} drinks of audits/2026-12-24/drinks.csv", "@pass hunger and saturation as in the column `proposed` (both egg nogs 4 hunger)",
		 "@fails alcohol_drinks.js, drinks.js, food_value_copies.js, delightful_foods.js", "@from brewin-port #4 S32", "pace 0.03"]
	for r in rows:
		hunger, sat = [v.strip() for v in r["proposed"].split("/")]
		if r["id"] in ("brewinandchewin:egg_grog", "brewinandchewin:dread_nog"):
			hunger = "4"  # owner, S32: both egg nogs at 2 shanks
		mark = r.get("mark") or ""
		o.append(f"> cdevtest food {r['id']}")
		sat = float(sat)
		pat = rf"{sat:.4f}".rstrip("0").rstrip(".")
		pat = re.escape(pat) + (r"(\.0+)?" if "." not in pat else r"\d*")
		want = f"food=true nutrition={hunger} modifier=\\S+ saturation={pat}"
		if hunger == "0" and sat == 0: want = f"(food=false|{want})"  # a drink without food values fills nothing either
		o.append(f"expect verb=food item={r['id']}\\*1 {want}")
	o = [x.rstrip() for x in o] + [""]
	open(os.path.join(HERE, "drinks.qb"), "w").write("\n".join(o))
	return rows


trees()
rows = drinks()
print(len(rows), "drinks;", {r["mark"] for r in rows if r["mark"]})
