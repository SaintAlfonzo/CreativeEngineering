# SPDX-License-Identifier: GPL-3.0-only
"""Wood kit (core/woodkit.py): a pass without a region covers everything, a border pass only the edge."""
import unittest

import numpy as np

from texturetools.core import woodkit


def _img(colors):
	return np.array(colors, dtype=np.uint8)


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


if __name__ == "__main__":
	unittest.main()
