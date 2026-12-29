# SPDX-License-Identifier: GPL-3.0-only
"""Wood kit (core/woodkit.py): passes, kept pixels, plank copies, color rules, sets and the kitchen spec's own names."""
import contextlib
import io
import json
import os
import sys
import tempfile
import unittest

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, ROOT)

from texturetools.cli import wood_kit
from texturetools.core import woodkit

SPEC = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "specs", "wood_kit_kitchen.json")
RED = {"hue": [340, 18], "sat_above": 0.3, "val_above": 0.08, "val_below": 0.62}


def _img(colors):
	return np.array(colors, dtype=np.uint8)


def _light(c):
	return float(woodkit._lab(c)[0])


class WoodKitTest(unittest.TestCase):
	def setUp(self):
		dark, light = (10, 10, 10, 255), (200, 200, 200, 255)
		self.template = _img([[dark, light, dark, light]] * 4)
		self.planks = _img([[(100, 50, 20, 255), (180, 120, 60, 255)]])

	def test_plain_swap_takes_palette_colors(self):
		out = woodkit.build(self.template, self.planks)
		self.assertEqual({tuple(p) for p in out.reshape(-1, 4)}, {(100, 50, 20, 255), (180, 120, 60, 255)})

	def test_border_pass_changes_only_the_edge(self):
		plain = woodkit.build(self.template, self.planks)
		out = woodkit.build(self.template, self.planks,
							[{}, {"region": {"border": 1}, "options": {"val_shift": -0.2}}])
		self.assertTrue((out[1:3, 1:3] == plain[1:3, 1:3]).all())
		self.assertFalse((out[0] == plain[0]).all())

	def test_unknown_region_fails(self):
		with self.assertRaises(ValueError):
			woodkit.region_mask((4, 4, 4), {"ring": 1})

	def test_kept_pixels_stay_and_still_count_in_the_ranking(self):
		self.template[0, 0] = (255, 255, 255, 255)   # brighter than the wood: the light wood is no longer the top shade
		planks = _img([[(20, 0, 0, 255), (90, 0, 0, 255), (160, 0, 0, 255), (250, 0, 0, 255)]])
		out = woodkit.build(self.template, planks, keep=[{"pixels": [[0, 0]]}])
		self.assertEqual(tuple(out[0, 0]), (255, 255, 255, 255))
		self.assertEqual(tuple(out[0, 1]), (160, 0, 0, 255))


class KeepTest(unittest.TestCase):
	def test_rows_border_and_unknown(self):
		arr = np.zeros((16, 16, 4), dtype=np.uint8)
		rows = woodkit.keep_mask(arr, [{"rows": [11, 15]}])
		self.assertTrue(rows[11:].all())
		self.assertFalse(rows[:11].any())
		self.assertEqual(int(woodkit.keep_mask(arr, [{"border": 1}]).sum()), 60)
		self.assertFalse(woodkit.keep_mask(arr, None).any())
		with self.assertRaises(ValueError):
			woodkit.keep_mask(arr, [{"ring": 1}])

	def test_books_are_the_bright_pixels_of_the_two_book_rows(self):
		arr = np.full((16, 16, 4), 255, dtype=np.uint8)
		mask = woodkit.keep_mask(arr, [{"books": True}])
		self.assertEqual(sorted(set(np.nonzero(mask)[0])), [2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14])
		self.assertEqual((np.nonzero(mask)[1].min(), np.nonzero(mask)[1].max()), (1, 14))
		arr[..., :3] = 100
		self.assertFalse(woodkit.keep_mask(arr, [{"books": True}]).any())

	def test_colors_not_in_keeps_what_the_plain_texture_lacks(self):
		plain = _img([[(1, 1, 1, 255), (2, 2, 2, 255)]])
		framed = _img([[(2, 2, 2, 255), (9, 9, 9, 255)]])
		mask = woodkit.keep_mask(framed, [{"colors_not_in": "plain"}], {"plain": plain}.get)
		self.assertEqual(mask.tolist(), [[False, True]])


class RuleTest(unittest.TestCase):
	def setUp(self):
		self.tmp = tempfile.TemporaryDirectory()
		self.addCleanup(self.tmp.cleanup)

	def _save(self, name, colors):
		path = os.path.join(self.tmp.name, name + ".png")
		os.makedirs(os.path.dirname(path), exist_ok=True)
		Image.fromarray(_img(colors), "RGBA").save(path)
		return path

	def test_wood_range_wraps_past_red_and_skips_the_rest(self):
		self.assertTrue(woodkit.is_wood((91, 40, 34, 255), RED))       # hue 6
		self.assertTrue(woodkit.is_wood((90, 34, 44, 255), RED))       # hue 349
		self.assertFalse(woodkit.is_wood((91, 40, 34, 0), RED))        # transparent
		self.assertFalse(woodkit.is_wood((183, 102, 16, 255), RED))    # gold
		self.assertFalse(woodkit.is_wood((97, 100, 108, 255), RED))    # metal
		self.assertFalse(woodkit.is_wood((0, 0, 0, 255), RED))
		self.assertTrue(woodkit.is_wood((234, 219, 228, 255), {"sat_below": 0.25}))
		self.assertFalse(woodkit.is_wood((117, 179, 66, 255), {"sat_below": 0.25}))

	def test_lab_step_grays_and_lightens(self):
		rule = woodkit.Rule({"wood": {}, "steps": [{"lab": {"l": 7, "ab": 0}}]})
		out = rule.color((91, 40, 34))
		self.assertLessEqual(max(out) - min(out), 1)
		self.assertAlmostEqual(_light(out), _light((91, 40, 34)) + 7, delta=0.5)

	def test_hue_step_keeps_the_lightness(self):
		out = woodkit.Rule({"wood": {}, "steps": [{"hue": -24}]}).color((150, 100, 80))
		self.assertAlmostEqual(_light(out), _light((150, 100, 80)), delta=0.5)
		self.assertGreater(out[2], 80)

	def test_blend_step_ends_at_the_planks_change_and_clamps(self):
		a = self._save("a", [[(60, 30, 30, 255), (120, 60, 50, 255)]])
		b = self._save("b", [[(160, 160, 170, 255), (250, 250, 250, 255)]])
		rule = woodkit.Rule({"wood": {}, "steps": [{"blend": {"from": a, "to": b, "amount": 0.5}}]})
		mid = (_light((60, 30, 30)) + _light((160, 160, 170))) / 2
		self.assertAlmostEqual(_light(rule.color((60, 30, 30))), mid, delta=0.5)
		gain = _light(rule.color((60, 30, 30))) - _light((60, 30, 30))
		self.assertAlmostEqual(_light(rule.color((30, 12, 12))) - _light((30, 12, 12)), gain, delta=0.6)

	def test_rule_leaves_kept_and_other_pixels(self):
		arr = _img([[(91, 40, 34, 255), (91, 40, 34, 255), (0, 170, 44, 255), (91, 40, 34, 0)]])
		out = woodkit.Rule({"wood": RED, "steps": [{"lab": {"l": 10}}]}).apply(arr, _img([[0, 1, 0, 0]]).astype(bool))
		self.assertFalse((out[0, 0] == arr[0, 0]).all())
		self.assertTrue((out[0, 1:] == arr[0, 1:]).all())

	def test_swap_step_ranks_only_the_wood(self):
		planks = self._save("p", [[(30, 10, 0, 255), (90, 40, 20, 255)]])
		arr = _img([[(54, 27, 27, 255), (132, 63, 38, 255), (255, 255, 255, 255)]])
		out = woodkit.Rule({"wood": RED, "steps": [{"swap": planks}]}).apply(arr)
		self.assertEqual(out[0].tolist(), [[30, 10, 0, 255], [90, 40, 20, 255], [255, 255, 255, 255]])
		with self.assertRaises(ValueError):
			woodkit.Rule({"wood": RED, "steps": [{"swap": planks}, {"hue": 5}]})
		with self.assertRaises(ValueError):
			woodkit.Rule({"wood": RED, "steps": [{"tint": 1}]})

	def test_cli_writes_blocks_and_sets(self):
		planks = self._save("tex/planks", [[(60, 30, 30, 255), (120, 60, 50, 255)]])
		template = self._save("template", [[(10, 10, 10, 255), (200, 200, 200, 255)]])
		spec = {"woods": {"w": {"planks": planks, "rule": "r"}, "v": planks},
				"blocks": {"board": {"template": template}, "basin": {"copy": "planks"}},
				"rules": {"r": {"wood": RED, "steps": [{"lab": {"l": 20}}]}},
				"sets": {"s": {"rule": "r", "source": os.path.join(self.tmp.name, "tex", ""),
							   "textures": {"planks": {"as": "block/new"}}}}}
		path = os.path.join(self.tmp.name, "spec.json")

		def write():
			with open(path, "w", encoding="utf-8") as f:
				json.dump(spec, f)
		write()

		def files(*args):
			out = tempfile.mkdtemp(dir=self.tmp.name)
			with contextlib.redirect_stdout(io.StringIO()):
				wood_kit.main([path, out, *args])
			return out, sorted(os.path.relpath(os.path.join(d, n), out) for d, _, ns in os.walk(out) for n in ns)
		out, names = files()
		self.assertEqual(names, ["basin/v.png", "basin/w.png", "board/v.png", "board/w.png", "s/block/new.png"])

		def load(name):
			return woodkit.load_texture(os.path.join(out, name)).tolist()
		self.assertEqual(load("basin/v.png"), woodkit.load_texture(planks).tolist())
		self.assertEqual(load("basin/w.png"), load("s/block/new.png"))   # the rule runs before the block is made
		self.assertEqual(load("board/w.png"), load("basin/w.png"))
		self.assertNotEqual(load("board/w.png"), load("board/v.png"))
		self.assertEqual(files("--set", "s")[1], ["s/block/new.png"])
		self.assertEqual(files("--block", "board", "--wood", "v")[1], ["board/v.png"])
		spec["woods"]["w"]["rule"] = "gone"
		write()
		with self.assertRaises(ValueError):
			woodkit.load_spec(path)


class KitchenSpecTest(unittest.TestCase):
	def test_blossom_and_ancient_sets_match_and_every_keep_parses(self):
		spec = woodkit.load_spec(SPEC)
		names = {w: {t.replace(w, "*") for t in spec["sets"][w + "_set"]["textures"]} for w in ("blossom", "ancient")}
		self.assertEqual(names["blossom"], names["ancient"])
		self.assertEqual(sum("/chest/" in t for t in names["blossom"]), 10)
		blank = np.zeros((64, 64, 4), dtype=np.uint8)
		for d in [*spec["blocks"].values(), *(t for s in spec["sets"].values() for t in s["textures"].values())]:
			woodkit.keep_mask(blank, d.get("keep"), lambda _name: blank)


if __name__ == "__main__":
	unittest.main()
