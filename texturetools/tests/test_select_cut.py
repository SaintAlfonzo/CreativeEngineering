# SPDX-License-Identifier: GPL-3.0-only
"""texture-tooling #2 tests: color selection (cut, keep only) in palette_swap, the keep and cut mask modes in
combine_tex, and the whole-number scale-down in scale_tex. Synthetic arrays only; files in a temp dir.
"""

import os
import shutil
import subprocess
import sys
import tempfile

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, ROOT)

from texturetools.core import select as S  # noqa: E402
from texturetools.core.combine import Layer, combine_stack, combine_keep, combine_cut  # noqa: E402
from texturetools.core.scale import downscale_mode_array, downscale_array  # noqa: E402

results = [0, 0]


def check(ok, what):
	results[0] += 1
	if not ok:
		results[1] += 1
		print("FAIL  " + what)


def px(*rgba):
	return np.array(rgba, dtype=np.uint8)


def strip():
	"""1x5: red, orange, blue, gray, transparent red."""
	a = np.zeros((1, 5, 4), dtype=np.uint8)
	a[0, 0] = (255, 0, 0, 255)
	a[0, 1] = (255, 128, 0, 255)
	a[0, 2] = (0, 0, 255, 255)
	a[0, 3] = (128, 128, 128, 255)
	a[0, 4] = (255, 0, 0, 0)
	return a


def selection():
	a = strip()
	m = S.select_mask(a, "#ff0000")
	check(m.tolist() == [[True, False, False, False, False]], "exact color picks only the opaque red")
	m = S.select_mask(a, "#fe0101", tol=1)
	check(m[0, 0] and not m[0, 1], "tolerance reaches red, not orange")
	m = S.select_mask(a, "h=0..40,s>=0.5")
	check(m.tolist() == [[True, True, False, False, False]], "warm hue range picks red and orange")
	m = S.select_mask(a, "h=340..20,s>0.5")
	check(m.tolist() == [[True, False, False, False, False]], "wrapping hue range")
	m = S.select_mask(a, "s<0.1")
	check(m.tolist() == [[False, False, False, True, False]], "gray by saturation")
	m = S.select_mask(a, "#0000ff;s<0.1")
	check(m.tolist() == [[False, False, True, True, False]], "clauses are or-ed")
	m = S.select_mask(a, "h=0..40,s>=0.5,v<0.9")
	check(not m.any(), "terms inside a clause are and-ed")
	out = S.cut(a, "h=0..40")
	check(out[0, 0, 3] == 0 and out[0, 1, 3] == 0 and out[0, 2, 3] == 255, "cut clears the selection")
	out = S.keep_only(a, "#0000ff")
	check(out[:, :, 3].tolist() == [[0, 0, 255, 0, 0]], "keep only clears the rest")
	check(np.array_equal(a, strip()), "cut and keep_only leave the input untouched")
	out = S.apply_cuts(a, cut_spec="#0000ff", keep_spec="s>=0.5")
	check(out[:, :, 3].tolist() == [[255, 255, 0, 0, 0]], "keep only first, then cut")
	for bad in ("", "x=1", "h>=1..2", "#12345"):
		try:
			S.parse_spec(bad)
			check(False, "bad spec {0!r} refused".format(bad))
		except ValueError:
			check(True, "bad spec refused")


def cli_select(tmp):
	src = os.path.join(tmp, "src.png")
	Image.fromarray(strip(), "RGBA").save(src)
	out = os.path.join(tmp, "out.png")
	tool = os.path.join(ROOT, "textureswapper", "palette_swap.py")
	r = subprocess.run([sys.executable, tool, src, "none", out, "--keep-only", "h=0..40,s>=0.5"],
					   capture_output=True, text=True)
	check(r.returncode == 0, "palette none runs: " + r.stderr.strip())
	if r.returncode == 0:
		got = np.array(Image.open(out).convert("RGBA"))
		check(got[:, :, 3].tolist() == [[255, 255, 0, 0, 0]], "CLI keep-only with palette none")
		check(np.array_equal(got[0, :2], strip()[0, :2]), "palette none keeps the source colors")
	pal = os.path.join(tmp, "pal.png")
	Image.fromarray(np.array([[[10, 20, 30, 255], [200, 210, 220, 255]]], dtype=np.uint8), "RGBA").save(pal)
	r = subprocess.run([sys.executable, tool, src, pal, out, "--cut", "#0000ff;s<0.1"], capture_output=True, text=True)
	check(r.returncode == 0, "cut then swap runs: " + r.stderr.strip())
	if r.returncode == 0:
		got = np.array(Image.open(out).convert("RGBA"))
		check(got[0, 2, 3] == 0 and got[0, 3, 3] == 0 and got[0, 0, 3] == 255, "cut pixels stay clear after the swap")
	r = subprocess.run([sys.executable, tool, src, "none", out, "--cut", "q=1"], capture_output=True, text=True)
	check(r.returncode == 1 and "bad selection term" in r.stderr, "bad spec exits 1 with a message")


def masks():
	base = np.full((2, 2, 4), 200.0)
	over = np.zeros((2, 2, 4))
	over[0, 0] = (1, 2, 3, 255)
	over[1, 1] = (9, 9, 9, 1)
	k = combine_keep(base, over)
	check(k[:, :, 3].tolist() == [[200, 0], [0, 200]], "keep: base stays under any overlay alpha")
	check(k[0, 0, :3].tolist() == [200, 200, 200], "keep: overlay colors are not drawn")
	c = combine_cut(base, over)
	check(c[:, :, 3].tolist() == [[0, 200], [200, 0]], "cut: base cleared under the overlay")
	b = Image.fromarray(np.full((2, 2, 4), 200, dtype=np.uint8), "RGBA")
	o = Image.fromarray(over.astype(np.uint8), "RGBA")
	out = combine_stack([Layer(image=b), Layer(image=o, mode="keep")])
	check(np.asarray(out)[:, :, 3].tolist() == [[200, 0], [0, 200]], "keep through combine_stack")


def down():
	a = np.zeros((4, 4, 4), dtype=np.uint8)
	a[0:2, 0:2] = (10, 10, 10, 255)
	a[0, 0] = (99, 0, 0, 255)  # one odd pixel at the top left
	a[0:2, 2] = (1, 1, 1, 255)
	a[0:2, 3] = (2, 2, 2, 255)  # 2 vs 2 tie
	a[2:4, 2:4] = (5, 5, 5, 255)
	a[2, 2] = (0, 0, 0, 0)
	m = downscale_mode_array(a, 2)
	check(m.shape == (2, 2, 4), "down by 2 halves each side")
	check(tuple(m[0, 0]) == (10, 10, 10, 255), "mode beats the top-left pixel")
	check(tuple(m[0, 1]) == (1, 1, 1, 255), "tie goes to the first in reading order")
	check(m[1, 0, 3] == 0, "transparent block stays transparent")
	check(tuple(m[1, 1]) == (5, 5, 5, 255), "transparent pixels do not count")
	check(tuple(downscale_array(a, 2)[0, 0]) == (99, 0, 0, 255), "topleft method keeps the top-left pixel")
	cols_in = {tuple(p) for p in a.reshape(-1, 4)}
	check({tuple(p) for p in m.reshape(-1, 4)} <= cols_in | {(0, 0, 0, 0)}, "no new colors")
	try:
		downscale_mode_array(np.zeros((3, 4, 4), dtype=np.uint8), 2)
		check(False, "odd size refused")
	except ValueError:
		check(True, "odd size refused")


def cli_down(tmp):
	a = np.zeros((4, 4, 4), dtype=np.uint8)
	a[:, :] = (7, 7, 7, 255)
	src = os.path.join(tmp, "big.png")
	Image.fromarray(a, "RGBA").save(src)
	out = os.path.join(tmp, "small.png")
	tool = os.path.join(ROOT, "textureswapper", "scale_tex.py")
	r = subprocess.run([sys.executable, tool, src, out, "--down", "2", "--canvas", "4", "--anchor", "center"],
					   capture_output=True, text=True)
	check(r.returncode == 0, "scale_tex --down runs: " + r.stderr.strip())
	if r.returncode == 0:
		got = np.array(Image.open(out).convert("RGBA"))
		check(got.shape == (4, 4, 4) and got[1, 1, 3] == 255 and got[0, 0, 3] == 0, "--down then canvas")
	r = subprocess.run([sys.executable, tool, src, out, "--down", "3"], capture_output=True, text=True)
	check(r.returncode == 1, "--down that does not divide exits 1")
	a[1, 2] = (9, 8, 7, 255)
	Image.fromarray(a, "RGBA").save(src)
	r = subprocess.run([sys.executable, tool, src, out, "--crop", "2,1,2,3"], capture_output=True, text=True)
	check(r.returncode == 0, "--crop alone runs: " + r.stderr.strip())
	if r.returncode == 0:
		got = np.array(Image.open(out).convert("RGBA"))
		check(got.shape == (3, 2, 4) and tuple(got[0, 0]) == (9, 8, 7, 255), "--crop cuts X,Y,W,H")
	r = subprocess.run([sys.executable, tool, src, out, "--crop", "3,3,2,2"], capture_output=True, text=True)
	check(r.returncode == 1, "--crop outside the input exits 1")


def main():
	tmp = tempfile.mkdtemp(prefix="tt_select_cut_")
	try:
		selection()
		cli_select(tmp)
		masks()
		down()
		cli_down(tmp)
	finally:
		shutil.rmtree(tmp, ignore_errors=True)
	print("{0}  select, mask modes, scale down: {1} checks, {2} failed".format("PASS" if not results[1] else "FAIL",
																			  *results))
	return 1 if results[1] else 0


if __name__ == "__main__":
	sys.exit(main())
