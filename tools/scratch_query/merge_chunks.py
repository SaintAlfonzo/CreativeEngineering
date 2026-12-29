#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Copy single chunks from one stopped world's region file into another's, leaving every other chunk as it is.

    merge_chunks.py SRC.mca DST.mca X,Z [X,Z ...]     X,Z = any block position in the chunk

A test world built in two boots stays whole: copying the region file itself would drop the chunks only DST has.
"""
import os
import sys


def main(src, dst, spots):
	assert os.path.basename(src) == os.path.basename(dst), "different region files"
	rx, rz = (int(v) for v in os.path.basename(src).split(".")[1:3])
	s, d = open(src, "rb").read(), bytearray(open(dst, "rb").read())
	d.extend(b"\0" * (-len(d) % 4096))
	for spot in spots:
		cx, cz = (int(v) >> 4 for v in spot.split(","))
		assert (cx >> 5, cz >> 5) == (rx, rz), f"{spot} is not in this region"
		i = 4 * ((cx & 31) + 32 * (cz & 31))
		off, n = int.from_bytes(s[i:i + 3], "big"), s[i + 3]
		assert off, f"{spot}: no such chunk in {src}"
		# appended at the end, the old copy's sectors stay unused
		at = len(d) // 4096
		d.extend(s[off * 4096:(off + n) * 4096].ljust(n * 4096, b"\0"))
		d[i:i + 4] = at.to_bytes(3, "big") + bytes([n])
		d[4096 + i:4100 + i] = s[4096 + i:4100 + i]
		print(f"chunk {cx},{cz}: {n} sector(s) at {at}")
	with open(dst + ".tmp", "wb") as f:
		f.write(d)
	os.replace(dst + ".tmp", dst)


if __name__ == "__main__":
	if len(sys.argv) < 4:
		sys.exit(__doc__)
	main(sys.argv[1], sys.argv[2], sys.argv[3:])
