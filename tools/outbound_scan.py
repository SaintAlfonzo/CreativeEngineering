#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Which mods/ jars can contact an outside host (privacy.md 4.2, PV-7): http(s) hosts in class constant pools, nested jars
included. Hosts that only appear as links a player clicks (update pages, wikis, issue trackers) are listed too: the
class name says what it is.

    python3 tools/outbound_scan.py [--mods DIR] [JARGLOB ...]
"""
import fnmatch
import io
import re
import sys
import zipfile
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
URL = re.compile(rb'https?://[A-Za-z0-9.%/_\-]{4,100}')
NET = re.compile(rb'java/net/(?:URL|HttpURLConnection|URLConnection|http/HttpClient)|org/apache/http|okhttp|java/net/URI')


def scan(data, label, out, depth=0):
	try:
		z = zipfile.ZipFile(io.BytesIO(data))
	except zipfile.BadZipFile:
		return
	for n in z.namelist():
		if n.endswith('.jar') and depth < 2:
			scan(z.read(n), label + '!' + n.rsplit('/', 1)[-1], out, depth + 1)
		elif n.endswith('.class'):
			b = z.read(n)
			if b'http' in b and NET.search(b):
				for u in sorted(set(URL.findall(b))):
					out.append((label, n[:-6], u.decode()))


def one(path):
	out = []
	scan(path.read_bytes(), path.name, out)
	return out


def main(argv):
	mods = ROOT / 'mods'
	if '--mods' in argv:
		i = argv.index('--mods')
		mods = Path(argv[i + 1])
		del argv[i:i + 2]
	jars = [j for j in sorted(mods.glob('*.jar')) if not argv or any(fnmatch.fnmatch(j.name, g) for g in argv)]
	with ProcessPoolExecutor(6) as ex:
		for rows in ex.map(one, jars):
			for r in rows:
				print('%s\t%s\t%s' % r)


if __name__ == '__main__':
	main(sys.argv[1:])
