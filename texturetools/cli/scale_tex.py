# SPDX-License-Identifier: GPL-3.0-only
"""
scale_tex.py - upscale an image by a whole-number ratio with nearest-neighbor
sampling, so every source pixel becomes an exact N x N block (pixel art stays
crisp, no blur, no new colors). The image mode is kept (palette images stay
palette images) and no gAMA/sRGB/ICC metadata is written.

Usage:
    python scale_tex.py <input> [output] (--factor N | --size S | --size WxH)
                        [--trim] [--canvas S|WxH [--anchor topleft|center]]
    python scale_tex.py <input> [output] --down N [--down-method mode|topleft] [--trim] [--canvas ...]

Arguments:
    input       Source image
    output      Where to save the result. Default: next to the input, named
                <stem>_<width>.png (square) or <stem>_<width>x<height>.png

Options:
    --factor N  Multiply both sides by N (N >= 1)
    --size S    Target size, S square or WxH. Each side must be the same
                whole-number multiple of the source side; otherwise the script
                stops instead of stretching. With --canvas, --size may instead
                be omitted and the largest factor that fits the canvas is used.
    --down N    Scale down by N instead (2026-12-05, texture-tooling #2): each N x N block becomes one
                pixel; the sides must divide by N. Output is RGBA.
    --down-method M
                mode (default): the block's most common opaque color (ties: first in reading order),
                topleft: the block's top-left pixel. Neither makes a new color.
    --crop X,Y,W,H
                Cut this rectangle out of the input first (an atlas region), before --trim
                (2026-12-05, texture-tooling #2). With nothing else given the crop is saved as is.
    --trim      Crop to the non-transparent area before scaling (drops
                transparent padding).
    --canvas S  Place the scaled image on a transparent canvas of this size
                (S square or WxH), e.g. art that can't reach the canvas by a
                whole-number factor.
    --anchor    Where the image sits on the canvas: topleft (default) or
                center (odd leftovers go right/bottom).

Examples:
    python scale_tex.py packart/filtered/background/blueprint_large.png --size 512
    python scale_tex.py icon.png icon_x4.png --factor 4
    python scale_tex.py blueprint_large.png --trim --canvas 512
        (48x48 art in a 64x64 file -> 10x = 480, padded to 512)
"""

import argparse
import os
import sys

import numpy as np
from PIL import Image

from texturetools.core.scale import *  # noqa: F401,F403 (the old module's names, for importers)
from texturetools.core.scale import (DOWN_METHODS, default_output, fit_factor, parse_size, place_on_canvas, resolve_factor,
									 scale_image, trim)


def main(argv=None):
	parser = argparse.ArgumentParser(
		description="Upscale an image by a whole-number ratio (nearest-neighbor)."
	)
	parser.add_argument("input", help="Source image")
	parser.add_argument("output", nargs="?", help="Output path (default: <stem>_<size>.png)")
	group = parser.add_mutually_exclusive_group()
	group.add_argument("--factor", type=int, help="Whole-number scale factor")
	group.add_argument("--size", help="Target size: S (square) or WxH")
	parser.add_argument("--trim", action="store_true", help="Crop transparent padding first")
	parser.add_argument("--canvas", help="Pad the result onto a transparent canvas: S or WxH")
	parser.add_argument("--anchor", choices=("topleft", "center"), default="topleft",
						help="Placement on the canvas (default: topleft)")
	# texture-tooling #2 flags; the usage line stays the old one (error output is part of the T2b parity), the
	# module docstring documents them.
	parser.usage = parser.format_usage()[len("usage: "):].rstrip("\n")
	parser.add_argument("--down", type=int, metavar="N", help="Whole-number scale-down factor (see the docstring)")
	parser.add_argument("--crop", metavar="X,Y,W,H", help="Cut this rectangle out first (see the docstring)")
	parser.add_argument("--down-method", choices=tuple(DOWN_METHODS), default="mode",
						help="Scale-down pick: mode (default, most common opaque color) or topleft")
	args = parser.parse_args(argv)
	if args.down is not None and (args.factor is not None or args.size is not None):
		parser.error("--down does not go with --factor or --size")
	if args.crop and args.factor is None and args.size is None and args.canvas is None and args.down is None:
		args.factor = 1
	if args.factor is None and args.size is None and args.canvas is None and args.down is None:
		parser.error("give --factor, --size or --canvas")

	if not os.path.isfile(args.input):
		sys.stderr.write("Error: input file not found: {0}\n".format(args.input))
		sys.exit(1)

	img = Image.open(args.input)
	img.load()
	src = img
	if args.crop:
		try:
			x, y, w, h = (int(v) for v in args.crop.split(","))
		except ValueError:
			sys.stderr.write("Error: --crop wants X,Y,W,H\n")
			sys.exit(1)
		if w < 1 or h < 1 or x < 0 or y < 0 or x + w > img.size[0] or y + h > img.size[1]:
			sys.stderr.write("Error: --crop {0} falls outside the {1}x{2} input\n".format(args.crop, *img.size))
			sys.exit(1)
		src = img.crop((x, y, x + w, y + h))
	src = trim(src) if args.trim else src
	try:
		canvas = parse_size(args.canvas) if args.canvas else None
		size = parse_size(args.size) if args.size else None
		if args.down is not None:
			arr = DOWN_METHODS[args.down_method](np.array(src.convert("RGBA")), args.down)
			out = Image.fromarray(arr, "RGBA")
			if canvas:
				out = place_on_canvas(out, canvas, args.anchor)
			output = args.output or default_output(args.input, out.size)
			out.save(output)
			print("Input:   {0} ({1}x{2}, {3})".format(args.input, img.size[0], img.size[1], img.mode))
			if args.trim:
				print("Trimmed: {0}x{1}".format(*src.size))
			print("Down:    1/{0} ({1})".format(args.down, args.down_method))
			print("Saved:   {0} ({1}x{2})".format(output, out.size[0], out.size[1]))
			return
		if args.factor is None and size is None:
			factor = fit_factor(src.size, canvas)
		else:
			factor = resolve_factor(src.size, args.factor, size)
		out = scale_image(src, factor)
		if canvas:
			out = place_on_canvas(out, canvas, args.anchor)
	except ValueError as e:
		sys.stderr.write("Error: {0}\n".format(e))
		sys.exit(1)
	output = args.output or default_output(args.input, out.size)
	save_kwargs = {}
	if "transparency" in out.info:
		save_kwargs["transparency"] = out.info["transparency"]
	out.save(output, **save_kwargs)

	print("Input:   {0} ({1}x{2}, {3})".format(args.input, img.size[0], img.size[1], img.mode))
	if args.trim:
		print("Trimmed: {0}x{1}".format(*src.size))
	print("Factor:  {0}x ({1}x{2})".format(factor, src.size[0] * factor, src.size[1] * factor))
	print("Saved:   {0} ({1}x{2})".format(output, out.size[0], out.size[1]))


if __name__ == "__main__":
	main()
