# SPDX-License-Identifier: GPL-3.0-only
"""Color selection for cut and keep-only (texture-tooling #2): pick pixels by exact color or by HSV range, then
clear them (cut) or clear everything else (keep only). Works on RGBA uint8 arrays; cleared pixels get alpha 0.

Spec grammar (clauses joined by ';' are OR-ed, terms inside a clause joined by ',' are AND-ed):
    #rrggbb[,#rrggbb...]        exact colors (a tolerance applies per channel)
    h=20..60,s>=0.4,v>0.2       HSV terms: h in degrees 0..360 (a range may wrap, 340..20), s and v in 0..1,
                                a for alpha 0..255; operators =lo..hi, >=, <=, >, <
Transparent pixels (alpha 0) are never selected.
"""
import re

import numpy as np

_TERM = re.compile(r"^\s*([hsva])\s*(=|>=|<=|>|<)\s*(-?[0-9]*\.?[0-9]+)(?:\s*\.\.\s*(-?[0-9]*\.?[0-9]+))?\s*$")
_HEX = re.compile(r"^\s*#?([0-9a-fA-F]{6})\s*$")


def _hsv(arr):
	"""(h degrees, s 0..1, v 0..1) planes of an RGBA array."""
	rgb = arr[..., :3].astype(np.float64) / 255.0
	mx = rgb.max(axis=-1)
	mn = rgb.min(axis=-1)
	d = mx - mn
	r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
	h = np.zeros_like(mx)
	nz = d > 0
	safe = np.where(nz, d, 1.0)
	hr = ((g - b) / safe) % 6.0
	hg = (b - r) / safe + 2.0
	hb = (r - g) / safe + 4.0
	h = np.where(mx == r, hr, np.where(mx == g, hg, hb)) * 60.0
	h = np.where(nz, h, 0.0)
	s = np.where(mx > 0, d / np.where(mx > 0, mx, 1.0), 0.0)
	return h, s, mx


def parse_spec(spec):
	"""List of clauses; a clause is ("colors", [(r,g,b)...]) or ("hsv", [(channel, op, lo, hi)...]).
	Raises ValueError on a bad spec."""
	if not spec or not spec.strip():
		raise ValueError("empty selection spec")
	clauses = []
	for part in spec.split(";"):
		terms = [t for t in part.split(",") if t.strip()]
		if not terms:
			continue
		if all(_HEX.match(t) for t in terms):
			cols = []
			for t in terms:
				h = _HEX.match(t).group(1)
				cols.append((int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)))
			clauses.append(("colors", cols))
			continue
		hsv = []
		for t in terms:
			m = _TERM.match(t)
			if not m:
				raise ValueError("bad selection term: {0!r} (want #rrggbb or h/s/v/a with =lo..hi, >=, <=, >, <)"
								 .format(t.strip()))
			ch, op, a, b = m.group(1), m.group(2), float(m.group(3)), m.group(4)
			if op == "=":
				hi = float(b) if b is not None else a
				hsv.append((ch, "range", a, hi))
			else:
				if b is not None:
					raise ValueError("a range takes '=': {0!r}".format(t.strip()))
				hsv.append((ch, op, a, None))
		clauses.append(("hsv", hsv))
	if not clauses:
		raise ValueError("empty selection spec")
	return clauses


def select_mask(arr, spec, tol=0):
	"""Boolean HxW mask of the opaque-ish (alpha > 0) pixels the spec selects."""
	arr = np.asarray(arr)
	clauses = parse_spec(spec) if isinstance(spec, str) else spec
	visible = arr[..., 3] > 0
	out = np.zeros(arr.shape[:2], dtype=bool)
	planes = None
	for kind, items in clauses:
		if kind == "colors":
			rgb = arr[..., :3].astype(np.int16)
			hit = np.zeros(arr.shape[:2], dtype=bool)
			for c in items:
				hit |= (np.abs(rgb - np.array(c, dtype=np.int16)) <= tol).all(axis=-1)
			out |= hit
			continue
		if planes is None:
			h, s, v = _hsv(arr)
			planes = {"h": h, "s": s, "v": v, "a": arr[..., 3].astype(np.float64)}
		hit = np.ones(arr.shape[:2], dtype=bool)
		for ch, op, lo, hi in items:
			p = planes[ch]
			if op == "range":
				if ch == "h" and lo > hi:
					hit &= (p >= lo) | (p <= hi)
				else:
					hit &= (p >= lo) & (p <= hi)
			elif op == ">=":
				hit &= p >= lo
			elif op == "<=":
				hit &= p <= lo
			elif op == ">":
				hit &= p > lo
			else:
				hit &= p < lo
		out |= hit
	return out & visible


def cut(arr, spec, tol=0):
	"""Copy of arr with the selected pixels cleared (alpha 0, RGB 0)."""
	out = np.array(arr, dtype=np.uint8, copy=True)
	out[select_mask(out, spec, tol)] = 0
	return out


def keep_only(arr, spec, tol=0):
	"""Copy of arr with every pixel the spec does not select cleared."""
	out = np.array(arr, dtype=np.uint8, copy=True)
	out[~select_mask(out, spec, tol)] = 0
	return out


def apply_cuts(arr, cut_spec=None, keep_spec=None, tol=0):
	"""keep_only first, then cut; either may be None."""
	out = np.asarray(arr)
	if keep_spec:
		out = keep_only(out, keep_spec, tol)
	if cut_spec:
		out = cut(out, cut_spec, tol)
	return out
