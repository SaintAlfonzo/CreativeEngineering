#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Numbers of the End rows of r1231 (creative-compat-publish #69). Reads worlds and Distant Horizons' databases, writes only
r1231_end.json in the current folder (the server's). Exits 1 on any BAD line.

In the server folder (qrun's `shell`, a pair's `srv:shell`):
    size LABEL [--dim the_end|overworld]    files and sections of the dimension now, kept under LABEL
    same A B                                as many chunks in the region files and as many sections in the database at B as at A
    took LABEL chunky|pregen RADIUS         time of the last finished job in logs/latest.log, chunks a second, kept under LABEL
    heap LABEL                              live heap after a full collection (tools/scratch_query/live_heap.sh), kept under LABEL
    wait REGEX SECONDS [--free GB]          until a log line written from now on (or in the last 20 s) matches; under GB free on this
                                            disk both jobs are canceled through in.fifo and the row fails
    report [--to CHUNKS]                    every kept number; --to: time and size of a square of that radius, scaled by chunks
In the client's game folder (`cli:shell`):
    client --at=X,Z [--at=X,Z] [--dim D] [--reach N] [--old=X,Z] [--min SHARE] [--max N]
                                            full detail sections stored farther than 12 chunks from every --at (chunk coordinates).
                                            --min: the share of the sections that the server may send (inside --reach of 0, 0 and of the
                                            first --at) that is there; --old: only those out of reach from that former place; --max: at
                                            most N of any kind
A full detail section is 4 x 4 chunks (FullData.DetailLevel 0).
"""
import argparse, glob, json, os, re, sqlite3, struct, subprocess, sys, time

INST = os.environ.get('INST') or os.path.join(os.path.dirname(os.path.abspath(__file__)), *['..'] * 4)
KEEP = 'r1231_end.json'
NEAR = 12  # chunks around a player that the game itself loads at render distance 8, with room
bad = 0


def check(ok, text):
	global bad
	bad += not ok
	print(('ok   ' if ok else 'BAD  ') + text)


def kept():
	return json.load(open(KEEP)) if os.path.exists(KEEP) else {}


def keep(label, **values):
	d = kept()
	d.setdefault(label, {}).update(values)
	with open(KEEP, 'w') as f:
		json.dump(d, f, indent=1)


def folder(dim):
	level = re.search(r'^level-name=(.*)$', open('server.properties').read(), re.M).group(1).strip()
	return os.path.join(level, 'DIM1') if dim == 'the_end' else level


def bytes_of(*patterns):
	return sum(os.path.getsize(f) for p in patterns for f in glob.glob(p))


def sections(path):
	"""Full detail sections (x, z) with data, and the number of chunks the database knows."""
	if not os.path.exists(path):
		return set(), 0
	c = sqlite3.connect('file:%s?mode=ro' % path, uri=True, timeout=30)
	try:
		return set(c.execute('select PosX, PosZ from FullData where DetailLevel = 0')), c.execute('select count(*) from ChunkHash').fetchone()[0]
	finally:
		c.close()


def away(section, chunk):
	"""Chunks from a chunk to the nearest edge of a section, the larger of the two axes."""
	return max(max(4 * s - c, c - (4 * s + 3), 0) for s, c in zip(section, chunk))


def cmd_size(a):
	d = folder(a.dim)
	chunks = far = 0
	for f in glob.glob(os.path.join(d, 'region', 'r.*.mca')):
		rx, rz = (int(v) for v in os.path.basename(f).split('.')[1:3])
		head = open(f, 'rb').read(4096)
		for i, at in enumerate(struct.unpack('>1024I', head) if len(head) == 4096 else ()):
			if at:
				chunks += 1
				far = max(far, abs(rx * 32 + i % 32), abs(rz * 32 + i // 32))
	db = os.path.join(d, 'data', 'DistantHorizons.sqlite')
	have, known = sections(db)
	v = {'chunks': chunks, 'farthest_chunk': far, 'region_mb': round(bytes_of(os.path.join(d, 'region', '*.mca')) / 1e6, 1),
		 'db_mb': round(bytes_of(db + '*') / 1e6, 1), 'sections': len(have), 'sections_past_12': sum(away(s, (0, 0)) > NEAR for s in have),
		 'db_chunks': known, 'folder_mb': round(sum(os.path.getsize(os.path.join(p, f)) for p, _, fs in os.walk(d) for f in fs) / 1e6, 1)}
	keep(a.label, **v)
	print('size', a.label, a.dim, ' '.join('%s=%s' % kv for kv in v.items()))


def cmd_same(a):
	d = kept()
	for k in ('chunks', 'sections'):
		x, y = d[a.a][k], d[a.b][k]
		check(x == y and x > 0, '%s: %s at %s, %s at %s' % (k, x, a.a, y, a.b))
	print('     database %s -> %s MB' % (d[a.a]['db_mb'], d[a.b]['db_mb']))


def clock(line):
	h, m, s = re.search(r'\b(\d\d):(\d\d):(\d\d)\b', line).groups()
	return int(h) * 3600 + int(m) * 60 + int(s)


def cmd_took(a):
	lines = open('logs/latest.log', errors='replace').read().splitlines()
	if a.job == 'chunky':
		m = [re.search(r'Task finished for minecraft:the_end.*Processed: (\d+) chunks.*Total time: (\d+):(\d+):(\d+)', l) for l in lines]
		m = [x for x in m if x]
		check(bool(m), 'Chunky finished a job in the End')
		if not m:
			return
		n, h, mi, s = map(int, m[-1].groups())
		secs = h * 3600 + mi * 60 + s
	else:
		start = [l for l in lines if 'Starting pregen' in l]
		end = [l for l in lines if 'Pregen is complete' in l]
		check(bool(start and end), 'Distant Horizons finished a pregeneration')
		if not (start and end):
			return
		secs, n = (clock(end[-1]) - clock(start[-1])) % 86400, (2 * a.radius) ** 2
	keep(a.label, **{a.job + '_s': secs, a.job + '_chunks': n})
	print('took', a.label, a.job, '%d s for %d chunks, %.1f a second' % (secs, n, n / max(secs, 1)))


def cmd_heap(a):
	out = subprocess.run(['bash', os.path.join(INST, 'tools/scratch_query/live_heap.sh'), os.getcwd()], capture_output=True, text=True).stdout
	m = re.search(r'LIVEHEAP (\d+) MB', out)
	check(bool(m), 'heap read')
	if m:
		keep(a.label, heap_mb=int(m.group(1)))
		print('heap', a.label, m.group(1), 'MB live after a full collection')


def free_gb():
	s = os.statvfs('.')
	return s.f_bavail * s.f_frsize / 1e9


def cmd_wait(a):
	log, began = 'logs/latest.log', time.time()
	first = clock(time.strftime('%H:%M:%S')) - 20
	while time.time() - began < a.seconds:
		if a.free and free_gb() < a.free:
			for c in ('chunky cancel', 'dh pregen stop'):
				subprocess.run(['timeout', '10', 'bash', '-c', 'echo "$1" > in.fifo', '_', c])
			check(False, 'stopped: %.1f GB free, the limit is %g' % (free_gb(), a.free))
			return
		for l in open(log, errors='replace'):
			if re.search(a.regex, l) and re.search(r'\b\d\d:\d\d:\d\d\b', l) and (clock(l) - first) % 86400 < 43200:
				print('ok   after %d s, %.1f GB free: %s' % (time.time() - began, free_gb(), l.strip()[-150:]))
				return
		time.sleep(10)
	check(False, 'no line matches %s after %d s' % (a.regex, a.seconds))


def cmd_report(a):
	d = kept()
	for label, v in d.items():
		print(label, ' '.join('%s=%s' % kv for kv in v.items()))
	small = d.get('small', {})
	if a.to and small.get('chunks'):
		n = (2 * a.to + 1) ** 2
		for job in ('chunky', 'pregen'):
			for v in d.values():
				if v.get(job + '_s') and job + '_chunks' in v:
					print('to %d chunks: %s about %d minutes' % (a.to, job, v[job + '_s'] * n / v[job + '_chunks'] / 60))
					break
		print('to %d chunks: about %d MB for the End folder, %d MB of it the database (void ring in the small one: the outer islands take more)'
			  % (a.to, small['folder_mb'] * n / small['chunks'], small['db_mb'] * n / small['chunks']))
	print('free: %.1f GB' % free_gb())


def cmd_client(a):
	hits = [p for p in glob.glob('Distant_Horizons_server_data/**/DistantHorizons.sqlite', recursive=True) if a.dim in p]
	have = set().union(*[sections(p)[0] for p in hits]) if hits else set()
	at = [tuple(int(v) for v in p.split(',')) for p in a.at]
	far = {s for s in have if all(away(s, p) > NEAR for p in at)}
	print('client %s: %d sections stored, %d of them past %d chunks, %d database(s)' % (a.dim, len(have), len(far), NEAR, len(hits)))
	if a.max is not None:
		check(len(far) <= a.max, 'past %d chunks: %d, at most %d' % (NEAR, len(far), a.max))
	if a.min is not None:
		def reach(s, p):
			return sum(max(4 * x - c, c - (4 * x + 3), 0) ** 2 for x, c in zip(s, p)) ** 0.5
		r = a.reach
		want = {(x, z) for x in range(-(r // 4), r // 4) for z in range(-(r // 4), r // 4) if away((x, z), at[0]) > NEAR and reach((x, z), at[0]) < r - 2}
		if a.old:
			o = tuple(int(v) for v in a.old.split(','))
			want = {s for s in want if away(s, o) > r + 4}
		got = len(want & have)
		check(want and got >= a.min * len(want), '%d of the %d sections in reach are there, %.0f %% wanted' % (got, len(want), 100 * a.min))
		out = [s for s in far if away(s, (0, 0)) > r + 4 and all(away(s, p) > NEAR for p in at)]
		check(not out, '%d sections past the %d chunks of the area' % (len(out), r))


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	sub = ap.add_subparsers(dest='cmd', required=True)
	p = sub.add_parser('size'); p.add_argument('label'); p.add_argument('--dim', default='the_end'); p.set_defaults(run=cmd_size)
	p = sub.add_parser('same'); p.add_argument('a'); p.add_argument('b'); p.set_defaults(run=cmd_same)
	p = sub.add_parser('took'); p.add_argument('label'); p.add_argument('job', choices=('chunky', 'pregen')); p.add_argument('radius', type=int); p.set_defaults(run=cmd_took)
	p = sub.add_parser('heap'); p.add_argument('label'); p.set_defaults(run=cmd_heap)
	p = sub.add_parser('wait'); p.add_argument('regex'); p.add_argument('seconds', type=int); p.add_argument('--free', type=float, default=0); p.set_defaults(run=cmd_wait)
	p = sub.add_parser('report'); p.add_argument('--to', type=int); p.set_defaults(run=cmd_report)
	p = sub.add_parser('client'); p.add_argument('--at', action='append', required=True); p.add_argument('--dim', default='the_end'); p.add_argument('--reach', type=int, default=24)
	p.add_argument('--old'); p.add_argument('--min', type=float); p.add_argument('--max', type=int); p.set_defaults(run=cmd_client)
	a = ap.parse_args()
	a.run(a)
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main()
