#!/usr/bin/env python3
"""Prints the donor-jar download list (folder, file, sha1, source) as a Markdown table, read from every
UpstreamJars.java under development/ (the same `new Jar("file", "sha1", Fetch.X, "url", "source")` lines
tools/build_deploy.py reads). For the README and the Creative Brewing / Creative Delight project pages
(creative_brewing.md 9.5, R2).
The Java is the one source of the donor list: --write-csv writes tools/donor_fetch/donors.csv (the standalone fetch
script's list) from it, --check-csv fails when that file differs (check_all donors_csv; plan_update_pipeline.md R10).
Usage: tools/donor_jars_md.py [--mods creativebrewing,creativedelight]   (default: every jar)
       tools/donor_jars_md.py --write-csv | --check-csv"""
import csv, glob, io, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# project folder -> mod id of the jar a player installs (the folder's donor is needed only with that jar)
OWNER = {'backportedTempad': 'tempad', 'creativeBrewing': 'creativebrewing', 'creativeCompat': 'creativecompat', 'creativeDelight': 'creativedelight', 'creativeEngineering': 'creativeengineering', 'creativePaths': 'creativepaths', 'creativeWorldgen': 'creativeworldgen'}
JAR = re.compile(r'new Jar\(\s*"([^"]+)",\s*"([0-9a-f]{40})",\s*Fetch\.(DIRECT|BROWSER|PACK),\s*"([^"]*)",\s*"((?:[^"\\]|\\.)*)"\)', re.S)
CSV = os.path.join(ROOT, 'tools', 'donor_fetch', 'donors.csv')


def rows():
	out = []
	for f in sorted(glob.glob(os.path.join(ROOT, 'development', '**', 'UpstreamJars.java'), recursive=True)):
		rel = os.path.relpath(f, ROOT)
		if 'moved_code_backup' in rel or os.sep + 'build' + os.sep in rel:
			continue
		s = open(f, encoding='utf-8').read()
		m = re.search(r'FOLDER\s*=\s*"([^"]+)"', s)
		folder = m.group(1) if m else 'upstream'  # Worldgen's donor names its folder elsewhere
		owner = OWNER.get(rel.split(os.sep)[1], rel.split(os.sep)[1])
		for j in JAR.finditer(s):
			out.append((owner, folder, j.group(1), j.group(2), j.group(5).strip(), j.group(3).lower(), j.group(4)))
	return out


def donors_csv():
	"""donors.csv text: one row per jar file (a file two ports read is listed once). No field may hold a comma: the
	standalone script splits lines plainly."""
	buf = io.StringIO()
	w = csv.writer(buf, lineterminator='\n')
	w.writerow(['file', 'sha1', 'method', 'url', 'needed_by'])
	seen = {}
	for owner, folder, name, sha1, src, method, url in rows():
		if name in seen:
			if seen[name] != (sha1, method, url):
				sys.exit(f'donor {name} is pinned twice with different sha1, method or url')
			continue
		seen[name] = (sha1, method, url)
		for field in (name, url):
			if ',' in field:
				sys.exit(f'donor {name}: a comma in {field!r} would break the plain split in DonorFetch.java')
		w.writerow([name, sha1, method, url, owner])
	return buf.getvalue()


def main():
	if '--write-csv' in sys.argv or '--check-csv' in sys.argv:
		text = donors_csv()
		have = open(CSV, encoding='utf-8').read() if os.path.exists(CSV) else ''
		if '--write-csv' in sys.argv:
			if have != text:
				open(CSV, 'w', encoding='utf-8').write(text)
			print(f'{os.path.relpath(CSV, ROOT)}: {text.count(chr(10)) - 1} donors')
			return
		if have != text:
			print(f'{os.path.relpath(CSV, ROOT)} differs from the UpstreamJars.java lines: run tools/donor_jars_md.py --write-csv')
			sys.exit(1)
		print('donors.csv matches the UpstreamJars.java lines')
		return
	want = None
	if '--mods' in sys.argv:
		want = set(sys.argv[sys.argv.index('--mods') + 1].split(','))
	print('| Needed by | Folder (in the game directory) | File | sha1 | Where to get it |')
	print('|---|---|---|---|---|')
	for owner, folder, name, sha1, src, method, url in rows():
		if want and owner not in want:
			continue
		where = url or 'ships with the pack'
		note = src.replace(chr(92) + chr(34), chr(34)).replace('|', '/')
		print(f'| {owner} | `{folder}/` | `{name}` | `{sha1}` | {where} ({note}) |')


if __name__ == '__main__':
	main()
