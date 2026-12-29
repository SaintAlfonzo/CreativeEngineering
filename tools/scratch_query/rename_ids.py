#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Rename ids inside a stopped scratch world, so that it looks like one saved with ids the current jars no longer have (swap tests).

    rename_ids.py LEVEL OLD=NEW [OLD=NEW ...]     run from OUT/srv, server down

Every NBT string that is exactly OLD becomes NEW in level.dat (the registry snapshot that Forge compares on load) and in
region/*.mca (block palettes, items, block entities). Use as OLD a donor block of the same shape, placed only for the test: it
leaves the snapshot. Refuses to run outside a scratch server. Prints the replacements; exits 1 when an OLD was not found.
"""
import glob, gzip, os, struct, sys, zlib


def swap(data, pairs, hits):
	for old, new in pairs:
		a, b = (struct.pack('>H', len(s)) + s.encode() for s in (old, new))
		n = data.count(a)
		if n:
			hits[old] = hits.get(old, 0) + n
			data = data.replace(a, b)
	return data


def region(path, pairs, hits):
	raw = open(path, 'rb').read()
	if len(raw) < 8192: return
	head, stamps, body, sector, changed = bytearray(4096), raw[4096:8192], b'', 2, False
	for i in range(1024):
		loc = struct.unpack('>I', raw[4 * i:4 * i + 4])[0]
		if not loc: continue
		at = (loc >> 8) * 4096
		size, kind = struct.unpack('>IB', raw[at:at + 5])
		chunk = raw[at + 5:at + 4 + size]
		if kind == 2:
			plain = zlib.decompress(chunk)
			new = swap(plain, pairs, hits)
			if new != plain: chunk, changed = zlib.compress(new), True
		elif kind & 128:
			sys.exit('external chunk in ' + path)
		block = struct.pack('>IB', len(chunk) + 1, kind) + chunk
		block += b'\0' * (-len(block) % 4096)
		head[4 * i:4 * i + 4] = struct.pack('>I', sector << 8 | len(block) // 4096)
		body += block
		sector += len(block) // 4096
	if changed: open(path, 'wb').write(bytes(head) + stamps + body)


def main(argv):
	level, pairs = argv[0], [a.split('=', 1) for a in argv[1:]]
	if os.path.basename(os.getcwd()) != 'srv' or not os.path.exists(os.path.join(level, 'level.dat')) or not pairs:
		sys.exit('run from OUT/srv with LEVEL and OLD=NEW')
	seen, blocks = {}, {}
	dat = os.path.join(level, 'level.dat')
	data = swap(gzip.open(dat).read(), pairs, seen)
	with gzip.open(dat, 'wb') as f: f.write(data)
	for path in glob.glob(os.path.join(level, 'region', '*.mca')): region(path, pairs, blocks)
	for old, new in pairs: print('%s -> %s: %d in level.dat, %d in chunks' % (old, new, seen.get(old, 0), blocks.get(old, 0)))
	sys.exit(0 if all(seen.get(o) and blocks.get(o) for o, _ in pairs) else 1)


if __name__ == '__main__':
	main(sys.argv[1:])
