#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Recolor block templates into every wood of a spec, and wood sets by their color rule (core/woodkit.py).

Usage:
    python3 -m texturetools.cli.wood_kit <spec.json> <out dir> [--wood NAME ...] [--block NAME ...] [--set NAME ...]

Writes <out dir>/<block>/<wood>.png and <out dir>/<set>/<texture name>.png. With --wood or --block only blocks are
written, with --set only sets, with neither everything. Run from the repo root (spec paths are relative to it).
"""
import argparse
import os

from PIL import Image

from texturetools.core import woodkit


def main(argv=None):
	p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	p.add_argument("spec")
	p.add_argument("out")
	p.add_argument("--wood", action="append")
	p.add_argument("--block", action="append")
	p.add_argument("--set", action="append", dest="sets")
	a = p.parse_args(argv)
	spec = woodkit.load_spec(a.spec)
	for given, known, what in ((a.wood, spec["woods"], "wood"), (a.block, spec["blocks"], "block"),
							   (a.sets, spec.get("sets", {}), "set")):
		for name in given or []:
			if name not in known:
				p.error("no {0} named {1}".format(what, name))
	blocks, sets = a.wood or a.block or not a.sets, a.sets or not (a.wood or a.block)
	n = 0

	def save(folder, name, arr):
		path = os.path.join(a.out, folder, name + ".png")
		os.makedirs(os.path.dirname(path), exist_ok=True)
		Image.fromarray(arr, "RGBA").save(path)
	if blocks:
		for wood, block, arr in woodkit.run(spec, a.wood, a.block):
			save(block, wood, arr)
			n += 1
	if sets:
		for name, texture, arr in woodkit.run_sets(spec, a.sets):
			save(name, texture, arr)
			n += 1
	print("wrote {0} texture(s) to {1}".format(n, a.out))


if __name__ == "__main__":
	main()
