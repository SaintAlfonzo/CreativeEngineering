#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Recolor block templates into every wood of a spec (core/woodkit.py).

Usage:
    python3 -m texturetools.cli.wood_kit <spec.json> <out dir> [--wood NAME ...] [--block NAME ...]

Writes <out dir>/<block>/<wood>.png. Run from the repo root (spec paths are relative to it).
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
	a = p.parse_args(argv)
	n = 0
	for wood, block, arr in woodkit.run(woodkit.load_spec(a.spec), a.wood, a.block):
		os.makedirs(os.path.join(a.out, block), exist_ok=True)
		Image.fromarray(arr, "RGBA").save(os.path.join(a.out, block, wood + ".png"))
		n += 1
	print("wrote {0} texture(s) to {1}".format(n, a.out))


if __name__ == "__main__":
	main()
