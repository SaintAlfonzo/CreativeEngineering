#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes feature_writeup/testing/capture_specs/RP-PAGE.json: the Raspberry Pie page shots (generators-and-tests #43, #44).

    rp_pages.py            write the spec; then: run_captures.py RP-PAGE [--only ID]

The shots are the placeholders of project_pages/raspberry_pie.md. A food set is a list in FOODS: each food is really eaten
(Hunger, then `eat`), so the diet log fills as in play.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
FOODS = """apple baked_potato beef beetroot beetroot_soup bread carrot chicken cod cooked_beef cooked_chicken cooked_cod
cooked_mutton cooked_porkchop cooked_rabbit cooked_salmon cookie dried_kelp glow_berries golden_apple golden_carrot
honey_bottle melon_slice mushroom_stew mutton porkchop potato pumpkin_pie rabbit rabbit_stew salmon sweet_berries""".split()
RESET = [{"macro": "clean_shot"}, {"screen": "close"}, {"cmd": "solrp reset @s", "allow_fail": True},
		 {"cmd": "solrp carrot reset @s", "allow_fail": True}, {"cmd": "gamemode survival"}, {"fly": False}, {"wait": "20"}]
NEXT = {"click_widget": {"class": "PageFlipButton", "n": 1}}
BONUS = {"press": "key.solraspberrypie.open"}


def cmd(c, ok=True):
	return {"cmd": c} if ok else {"cmd": c, "allow_fail": True}


def eat(foods):
	out = []
	for f in foods:
		out += [cmd("effect give @s minecraft:hunger 60 255"), cmd("effect clear @s minecraft:nausea", False),
				cmd("item replace entity @s weapon.mainhand with minecraft:%s 2" % f), {"wait": "15"}, {"eat": True}]
	return out + [cmd("effect clear @s", False)]


def book(item):
	return [cmd("item replace entity @s weapon.mainhand with %s" % item), {"wait": "5"}, {"use": "item"}, {"wait": "10"}]


def slot(n):
	"""Fills the lowest empty slot with the n-th offered effect."""
	return [{"click_widget": "Choose"}, {"wait": "5"}, {"click_widget": n}, {"wait": "10"}]


def test(tid, title, expect, steps, *caps):
	return {"id": "RP-PG-%02d" % tid, "covers": [], "title": title, "expect": expect, "steps": RESET + steps,
			"capture": [dict({"crop": "gui"}, **c) for c in caps] or [{"crop": "gui"}]}


div = lambda n: cmd("solrp diversity set @s %s" % n)  # noqa: E731
TESTS = [
	test(1, "Ladder after diversity went up, then down", "The ladder page shows the lower diversity now and the higher one as highest.",
		 [div(40), {"wait": "20"}, div(22), {"wait": "20"}] + book("solapplepie:food_book") + [{"widgets": True}, NEXT, {"wait": "10"}]),
	test(2, "Full diet of vanilla foods", "The Diet Log lists the foods eaten.", eat(FOODS) + book("solapplepie:food_book") + [{"widgets": True}]),
	test(3, "Diet Bonuses screen with four slots", "Four slots with effects.",
		 [div(50), {"wait": "20"}, BONUS, {"wait": "10"}] + slot(0) + slot(0) + slot(0) + slot(0)),
	test(4, "A grayed slot that kept its choice", "Slot 3 is grayed and still shows its effect.",
		 [div(50), {"wait": "20"}, BONUS, {"wait": "10"}] + slot(0) + slot(0) + slot(0) + [{"screen": "close"}, div(20), {"wait": "20"}, BONUS,
																								  {"wait": "10"}]),
	test(5, "Action bar message", "The message about a lost bonus is readable (shot a few ticks after it appears).",
		 [div(50), {"wait": "20"}, BONUS, {"wait": "10"}] + slot(0) + slot(0) + slot(0) + [{"screen": "close"}, div(20), {"wait": "5"}],
		 {"crop": "full"}),
	test(6, "Inventory diet bar", "The inventory with the diet bar, one icon hovered.",
		 [div(50), {"wait": "20"}, BONUS, {"wait": "10"}] + slot(0) + slot(0) + [{"screen": "close"}, {"screen": "inventory"}, {"wait": "10"}],
		 {"crop": "full"}),
	test(7, "Drop confirm panel", "The panel lists the foods that age out and the bonus lost.",
		 eat(FOODS[:24]) + [BONUS, {"wait": "10"}] + slot(0) + slot(0) + slot(0) + [{"click_widget": "Drop"}, {"wait": "10"}]),
	test(8, "Carrot Food Dictionary", "The eaten foods page, then the uneaten pages.", eat(FOODS[:12]) + book("solcarrot:food_book") + [{"widgets": True}]),
	test(9, "Liquid Diet Log", "The log lists milk and a potion.",
		 [cmd("item replace entity @s weapon.mainhand with minecraft:milk_bucket"), {"wait": "10"}, {"eat": True},
		  cmd("item replace entity @s weapon.mainhand with minecraft:potion{Potion:\"minecraft:swiftness\"}"), {"wait": "10"}, {"eat": True}]
		 + book("solraspberrypie:liquid_diet_log") + [{"widgets": True}]),
	test(10, "Diet Log recipe", "The Just Enough Items recipe of the Diet Log.", [{"screen": "jei_recipes:solapplepie:food_book"}, {"wait": "20"}]),
	test(11, "Liquid Diet Log recipe", "The Just Enough Items recipe of the Liquid Diet Log.",
		 [{"screen": "jei_recipes:solraspberrypie:liquid_diet_log"}, {"wait": "20"}]),
	test(12, "Food tooltip beside a drink's", "The food has a Diversity line, the drink has none.",
		 [div(22), {"tooltip": "minecraft:golden_carrot"}], {"name": "food", "crop": "auto"}),
]

if __name__ == "__main__":
	out = ROOT / "feature_writeup/testing/capture_specs/RP-PAGE.json"
	out.write_text(json.dumps({"group": "RP-PAGE", "world": "flat_creative", "client_config": {}, "tests": TESTS}, indent=1) + "\n")
	print(out.relative_to(ROOT), len(TESTS), "shots")
