#!/usr/bin/env python3
"""
texture_provenance.py - where every pack-owned texture came from, and which ones break the texture rule.

Texture rule (feature_writeup/texture_sources.md section 1): every texture is human-made (upstream art or the
owner's own), or made from human art by the owner's tools (textureswapper/palette_swap.py, combine_tex.py,
scale_tex.py, upscale_sprites.py) on a source and palette a human picked. Nothing drawn or transformed by AI.

What it does, for every PNG under development/**/textures and kubejs/assets/**/textures (build output skipped):
  1. Pixel match against every third-party texture on disk (mods/, server_mods/, devmods/, disabledmods/,
     jar_archive/, DecompiledMods/, *_upstream/, development/**/libs, vanilla 1.19.2, resourcepacks/*.zip;
     the pack's own jars are skipped). Exact RGBA match = copy.
  2. Otherwise the same alpha silhouette as a third-party sprite (or, for opaque squares, a third-party texture
     sharing a name word): color-map test. Each source color going to exactly one output colour = recolour;
     pixels off that map = edited (painted by someone). Nothing similar = unmatched.
  3. Transcript evidence (optional, --transcripts DIR, Claude Code session logs, which start 2026-10-14):
     calls that named the file and ran the owner's tools (owned), ran ad-hoc pixel code (paint), or a script.
  4. feature_writeup/texture_sources/sources.csv (hand-kept, first matching glob wins) sets origin, source,
     tool, use and status; rows it does not cover get an automatic origin from 1-3.

With --write, writes feature_writeup/texture_sources/ledger.csv; without it, a check: prints counts per status and
how many ledger rows would change, and writes nothing (plan_process_overhaul.md P3.4 d). Ties between equal sources
break the same way every run: shortest path, then name.

    python3 tools/texture_provenance.py [--write] [--no-cache] [--transcripts DIR]

The third-party index is cached per archive (and per top folder of loose PNGs) in tools/.cache/texture_index,
keyed by path, size and mtime; a rerun decodes only what changed. --no-cache rebuilds without it.
    python3 tools/texture_provenance.py --commits [BASE]   # FAIL: a texture added or changed since BASE has no row
    python3 tools/texture_provenance.py --backlog          # own-mod textures with no row, from the ledger
    python3 tools/texture_provenance.py --sheet swap,redo OUT.png              # contact sheet from the ledger
    python3 tools/texture_provenance.py --sheet confirm:edited,unmatched OUT.png

Rows are required (texture_sources.md section 1): every texture added or changed under development/ or kubejs/assets/
needs a sources.csv row (source, tool and its arguments, use), copies included. `--commits` checks that for every
commit after BASE (default BASELINE below, the rule's start, 2026-12-01) plus uncommitted and untracked files, using
git only (fast; check_all `texture_rows`). The backlog is the textures made before the rule that are neither a pixel
copy (the ledger names their upstream file) nor covered by a row; the ones whose source could not be found are listed
for the owner in texture_sources/source_unknown.csv and counted apart. --write and the check print both counts.

Statuses: ok | redo (AI transform of human art: redo with the owner's tools from the recorded source) |
swap (AI art: replace with human art) | confirm (no evidence either way: owner to say). Needs Pillow.
"""
import argparse, fnmatch, glob, hashlib, io, json, os, re, subprocess, sys, zipfile
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOC = os.path.join(ROOT, 'feature_writeup', 'texture_sources')
SOURCES = os.path.join(DOC, 'sources.csv')
LEDGER = os.path.join(DOC, 'ledger.csv')
UNKNOWN = os.path.join(DOC, 'source_unknown.csv')
BASELINE = '819129056'   # textures added or changed after this commit need a sources.csv row (slim-down session 4)
TEX = re.compile(r'^(development/.+|kubejs/assets/.+)/textures/.+\.png$')
LEDGER_HEAD = ['path', 'pixel_class', 'pixel_match', 'pixel_detail', 'transcript', 'origin', 'source', 'tool',
			   'used_for', 'status', 'note']
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import table_io  # noqa: E402
OWN_JAR = re.compile(r'^(backported|repacked|creative|exposureBackport|solraspberrypie|babyMobs|moreMooblooms|'
					 r'incubationAdditions|patcherMod)', re.I)
STOP = {'block', 'blocks', 'side', 'top', 'bottom', 'front', 'back', 'item', 'stage', 'base', 'overlay', 'inner',
		'outer', 'texture', 'interior', 'full', 'level', 'end', 'raw', 'cooked', 'small', 'large', 'medium'}


def rgba(data):
	try:
		return Image.open(io.BytesIO(data)).convert('RGBA')
	except Exception:
		return None


def mask_key(im):
	a = bytes(1 if p > 0 else 0 for p in im.getchannel('A').tobytes())
	return hashlib.sha1(f'{im.size}'.encode() + a).hexdigest(), a.count(1)


def words(name):
	return {w for w in re.split(r'[_\-\d]+', name) if len(w) > 2 and w not in STOP}


CACHE_DIR = os.path.join(ROOT, 'tools', '.cache', 'texture_index')   # untracked; --no-cache skips it
CACHE_VERSION = 1   # bump when record() changes
USE_CACHE = True


def record(label, data):
	"""One third-party texture as the index keeps it: (label, pixel sha1, size, RGBA bytes or None, mask keys)."""
	im = rgba(data)
	if im is None:
		return None
	sha = hashlib.sha1(im.tobytes()).hexdigest()
	if im.size[0] * im.size[1] > 65536:
		return (label, sha, im.size, None, ())
	frames = [im]
	w, h = im.size
	if h > w and h % w == 0:
		frames.append(im.crop((0, 0, w, w)))
	masks = tuple(k for k, n in map(mask_key, frames) if n > 8)
	return (label, sha, im.size, im.tobytes(), masks)


class Index:
	def __init__(self):
		self.pix, self.mask, self.img, self.by_word = {}, {}, {}, {}

	def add(self, label, data):
		self.add_record(record(label, data))

	def add_record(self, rec):
		if rec is None:
			return
		label, sha, size, raw, masks = rec
		self.pix.setdefault(sha, []).append(label)
		if raw is None:
			return
		self.img[label] = Image.frombytes('RGBA', size, raw)
		for k in masks:
			self.mask.setdefault(k, []).append(label)
		for wd in words(os.path.basename(label)[:-4]):
			self.by_word.setdefault(wd, []).append(label)

	def zip_records(self, z, label, depth=0):
		out = []
		for n in z.namelist():
			if n.endswith('.png') and '/textures/' in n:
				out.append(record(f'{label}!{n}', z.read(n)))
			elif n.endswith('.jar') and depth < 2:
				try:
					out += self.zip_records(zipfile.ZipFile(io.BytesIO(z.read(n))), f'{label}!{os.path.basename(n)}',
											depth + 1)
				except Exception:
					pass
		return out

	def walk_zip(self, z, label, depth=0):
		for rec in self.zip_records(z, label, depth):
			self.add_record(rec)


def stat_key(path):
	st = os.stat(path)
	return '%d:%s:%d:%d' % (CACHE_VERSION, path, st.st_size, st.st_mtime_ns)


def cached(key, make):
	"""make() unless the cache holds key's result; a cache file per key, named by its hash."""
	import gzip, pickle
	if not USE_CACHE:
		return make()
	f = os.path.join(CACHE_DIR, hashlib.sha1(key.encode()).hexdigest() + '.pkl.gz')
	cached.used.add(f)
	if os.path.isfile(f):
		try:
			with gzip.open(f, 'rb') as fh:
				return pickle.load(fh)
		except Exception:
			pass
	val = make()
	os.makedirs(CACHE_DIR, exist_ok=True)
	with gzip.open(f + '.tmp', 'wb', compresslevel=1) as fh:
		pickle.dump(val, fh, protocol=pickle.HIGHEST_PROTOCOL)
	os.replace(f + '.tmp', f)
	return val


cached.used = set()


def build_index():
	"""Every third-party texture on disk. Each archive's records are cached by path, size and mtime (CACHE_DIR), so
	a rerun decodes only jars that changed; cache files no run used any more are deleted."""
	idx = Index()
	jars = []
	for d in ['mods', 'server_mods', 'client_mods', 'disabledmods', 'devmods', 'jar_archive', 'DecompiledMods',
			  'jarmods']:
		jars += glob.glob(os.path.join(ROOT, d, '**', '*.jar'), recursive=True)
	jars += glob.glob(os.path.join(ROOT, '*_upstream', '**', '*.jar'), recursive=True)
	jars += [p for p in glob.glob(os.path.join(ROOT, 'development', '**', '*.jar'), recursive=True)
			 if '/build/' not in p and 'gradle' not in p]
	jars += [os.path.expanduser('~/.minecraft/versions/1.19.2/1.19.2.jar')]
	jars += glob.glob(os.path.join(ROOT, 'resourcepacks', '*.zip'))
	for j in sorted(set(jars)):
		if OWN_JAR.match(os.path.basename(j)) or not os.path.isfile(j):
			continue
		rel = os.path.relpath(j, ROOT)
		try:
			recs = cached(stat_key(j), lambda: idx.zip_records(zipfile.ZipFile(j), rel))
		except Exception as e:
			print('skip', j, e, file=sys.stderr)
			continue
		for rec in recs:
			idx.add_record(rec)
	for d in ['DecompiledMods'] + [os.path.basename(p) for p in glob.glob(os.path.join(ROOT, '*_upstream'))]:
		groups = {}   # one cache file per top folder (DecompiledMods/<mod>, <x>_upstream/<y>)
		for p in sorted(glob.glob(os.path.join(ROOT, d, '**', 'textures', '**', '*.png'), recursive=True)):
			groups.setdefault('/'.join(os.path.relpath(p, ROOT).split('/')[:2]), []).append(p)
		for g, ps in groups.items():
			key = '\n'.join(stat_key(p) for p in ps)
			recs = cached(key, lambda: [record(os.path.relpath(p, ROOT), open(p, 'rb').read()) for p in ps])
			for rec in recs:
				idx.add_record(rec)
	if USE_CACHE and os.path.isdir(CACHE_DIR):
		for f in os.listdir(CACHE_DIR):
			if os.path.join(CACHE_DIR, f) not in cached.used:
				os.remove(os.path.join(CACHE_DIR, f))
	return idx


def colour_map(src, out):
	"""(consistency, off-map pixels, share of pixels unchanged) of out read as a per-color recolour of src."""
	if out.size != src.size:
		out = out.crop((0, 0) + src.size)
	m, same, tot = {}, 0, 0
	for a, b in zip(src.getdata(), out.getdata()):
		if a[3] == 0:
			continue
		tot += 1
		same += a == b
		m.setdefault(a, {}).setdefault(b, 0)
		m[a][b] += 1
	if not tot:
		return 0, 0, 0
	ok = sum(max(v.values()) for v in m.values())
	return ok / tot, tot - ok, same / tot


def tiekey(label):
	return len(label), label


def classify(idx, path):
	im = Image.open(os.path.join(ROOT, path)).convert('RGBA')
	h = hashlib.sha1(im.tobytes()).hexdigest()
	if h in idx.pix:
		return 'copy', min(idx.pix[h], key=tiekey), ''
	cands = []
	w, ht = im.size
	for f in ([im] + ([im.crop((0, 0, w, w))] if ht > w and ht % w == 0 else [])):
		k, n = mask_key(f)
		opaque = n == f.size[0] * f.size[1]
		if not opaque:
			cands += sorted(idx.mask.get(k, []), key=tiekey)[:60]
		else:   # an opaque square matches every opaque square: use name words instead
			for wd in words(os.path.basename(path)[:-4]):
				cands += [c for c in sorted(idx.by_word.get(wd, []), key=tiekey)[:400] if idx.img[c].size == f.size]
	best = None
	for c in sorted(dict.fromkeys(cands), key=tiekey):   # strict > below: the first (shortest) wins a tie
		r = colour_map(idx.img[c], im)
		if best is None or (r[0], r[2]) > (best[1][0], best[1][2]):
			best = (c, r)
	if best is None or best[1][0] < 0.6:
		return 'unmatched', '', ''
	c, (cons, off, same) = best
	cls = 'recolour' if cons >= 0.999 else 'edited'
	return cls, c, f'consistency={cons:.3f} offmap_px={off} unchanged={same:.2f}'


def transcript_evidence(tdir):
	"""png basename -> set of 'owned' / 'paint' / 'script' from Claude Code session logs."""
	ev = {}
	draw = re.compile(r'putpixel|ImageDraw|\.rectangle\(|\.ellipse\(|\.polygon\(|px\[[^\]]+\]\s*=(?!=)|load\(\)\[')
	for f in glob.glob(os.path.join(tdir, '*.jsonl')):
		for line in open(f, errors='replace'):
			if '"tool_use"' not in line or '.png' not in line:
				continue
			try:
				o = json.loads(line)
			except Exception:
				continue
			for c in (o.get('message') or {}).get('content') or []:
				if not isinstance(c, dict) or c.get('type') != 'tool_use':
					continue
				inp = c.get('input') or {}
				t = inp.get('command') or inp.get('content') or inp.get('new_string') or ''
				if not isinstance(t, str) or '.jsonl' in t or 'transcript' in t:
					continue
				if re.search(r'palette_swap|combine_tex|scale_tex|upscale_sprites', t):
					kind = 'owned'
				elif draw.search(t) and re.search(r'\.save\(', t):
					kind = 'paint'
				elif re.search(r'(?:make|gen|generate)_[a-z_]+\.py|_texture\.py', t):
					kind = 'script'
				else:
					continue
				for n in set(re.findall(r'([A-Za-z0-9_\-]+)\.png', t)):
					ev.setdefault(n, set()).add(kind)
	return ev


def load_sources():
	rows = []
	if os.path.isfile(SOURCES):
		for r in table_io.read(SOURCES)[2]:
			rows.append((r + [''] * 7)[:7])
	return rows


def own_texture(rp):
	return bool(TEX.match(rp)) and not re.search(r'/(build|bin|run|jar_archive)/', rp)


_PATTERNS = {}


def covered(rp, src):
	# patterns compiled once: fnmatch's own cache holds 256 and sources.csv has more, so it recompiled every call
	for r in src:
		m = _PATTERNS.get(r[0])
		if m is None:
			m = _PATTERNS[r[0]] = re.compile(fnmatch.translate(os.path.normcase(r[0]))).match
		if m(os.path.normcase(rp)):
			return r
	return None


def unknown_list():
	return {r[0] for r in table_io.read(UNKNOWN)[2]} if os.path.isfile(UNKNOWN) else set()


def backlog(ledger_rows, src):
	"""(open, listed): own textures with no sources.csv row that are not pixel copies; listed = in source_unknown.csv."""
	listed = unknown_list()
	rows = [r for r in ledger_rows if not covered(r[0], src) and r[1] != 'copy']
	return [r for r in rows if r[0] not in listed], [r for r in rows if r[0] in listed]


def git(*a):
	return subprocess.run(['git', *a], cwd=ROOT, capture_output=True, text=True).stdout.splitlines()


def check_commits(base):
	"""Every texture added or changed after base (commits, working tree, untracked) has a sources.csv row."""
	changed = set()
	for line in git('diff', '--name-status', '--diff-filter=ACMR', base, '--', 'development', 'kubejs/assets'):
		parts = line.split('\t')
		changed.add(parts[-1])
	changed |= set(git('ls-files', '--others', '--exclude-standard', '--', 'development', 'kubejs/assets'))
	changed = sorted(p for p in changed if own_texture(p) and os.path.isfile(os.path.join(ROOT, p)))
	src = load_sources()
	missing = [p for p in changed if not covered(p, src)]
	for p in missing:
		print('FAIL %s: added or changed since %s with no row in %s' % (p, base, os.path.relpath(SOURCES, ROOT)))
	print('texture rows: %d texture(s) added or changed since %s, %d without a row: %s'
		  % (len(changed), base, len(missing), 'FAIL' if missing else 'OK'))
	bad = copper_rule(src)
	return 1 if missing or bad else 0


COPPER_ROW = re.compile(r'/creativeoxidation/|/textures/[^,]*/(exposed|weathered|oxidized)/')
COPPER_WORD = re.compile(r'copper|exposed|weathered|oxidi', re.I)


def copper_swap(r):
	"""True when a sources.csv row is a copper oxidation palette swap the copper rule covers. Not covered:
	a one-color edit (inline `colors:` palette with --keep-source, no palette image sampled, e.g. the pipe interior
	rows of ruling R60) and a swap whose source art is not copper (e.g. vanilla's iron cauldron recolored to a
	copper stage, R82/R89), which --copper would leave unchanged."""
	if not COPPER_ROW.search(r[0]) or 'palette_swap' not in r[3] or '--copper' in r[3]:
		return False
	if ' colors:' in r[3] and '--keep-source' in r[3]:
		return False
	return bool(COPPER_WORD.search(r[2].split('palette:')[0]))


def copper_rule(src):
	"""Owner rule 2026-12-09: a copper oxidation texture made with palette_swap passes --copper (non-copper colors
	neither feed the palette nor get recolored). Rows: sources.csv path under creativeoxidation or a stage folder."""
	bad = [r[0] for r in src if copper_swap(r)]
	for p in bad:
		print('FAIL %s: copper oxidation palette_swap without --copper (texture_sources.md, copper rule)' % p)
	print('copper rule: %d copper oxidation swap row(s) without --copper: %s' % (len(bad), 'FAIL' if bad else 'OK'))
	return bad


def auto(cls, match, ev):
	if cls == 'copy':
		return ('vanilla' if '1.19.2.jar' in match else 'upstream'), 'ok', ''
	if ev == {'owned'} or ('owned' in ev and 'paint' not in ev):
		return 'owned-tool', 'ok', 'transcript: made with the owner\'s tools'
	if 'paint' in ev and 'owned' not in ev:
		return 'ai-transform', 'redo', 'transcript: ad-hoc pixel script, not the owner\'s tools'
	if 'paint' in ev:
		return 'mixed', 'confirm', 'transcript: owner\'s tools and ad-hoc pixel code both touched it'
	return 'unknown', 'confirm', ''


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument('--transcripts', default=os.path.join(os.path.expanduser('~/.claude/projects'),
		re.sub(r'[^A-Za-z0-9]', '-', os.path.dirname(os.path.dirname(os.path.abspath(__file__))))))
	ap.add_argument('--sheet', nargs=2, metavar=('STATUS', 'OUT'))
	ap.add_argument('--write', action='store_true', help='write the ledger (default: check only)')
	ap.add_argument('--no-cache', action='store_true', help='decode every third-party jar again, without the index cache')
	ap.add_argument('--commits', nargs='?', const=BASELINE, metavar='BASE',
					help='FAIL when a texture added or changed since BASE has no sources.csv row (git only, fast)')
	ap.add_argument('--backlog', action='store_true', help='list own textures with no row, from the ledger (fast)')
	a = ap.parse_args()
	global USE_CACHE
	USE_CACHE = not a.no_cache

	if a.commits:
		return check_commits(a.commits)
	if a.backlog:
		open_, listed = backlog(table_io.read(LEDGER)[2], load_sources())
		for r in open_:
			print('backlog %s (%s, lead %s)' % (r[0], r[1], r[2] or 'none'))
		print('backlog: %d open, %d listed in %s (source not found)' % (len(open_), len(listed),
																		 os.path.relpath(UNKNOWN, ROOT)))
		return 1 if open_ else 0

	if a.sheet and os.path.isfile(LEDGER):
		return sheet(a.sheet[0], a.sheet[1])

	own = []
	for base in ['development', 'kubejs/assets']:
		for p in glob.glob(os.path.join(ROOT, base, '**', 'textures', '**', '*.png'), recursive=True):
			rp = os.path.relpath(p, ROOT)
			if not re.search(r'/(build|bin|run|jar_archive)/', rp):
				own.append(rp)
	idx = build_index()
	ev = transcript_evidence(a.transcripts) if os.path.isdir(a.transcripts) else {}
	src = load_sources()
	os.makedirs(DOC, exist_ok=True)
	counts = {}
	out = []
	if True:
		for rp in sorted(own):
			cls, match, detail = classify(idx, rp)
			e = ev.get(os.path.basename(rp)[:-4], set())
			row = covered(rp, src)
			if row:
				origin, source, tool, use, status, note = row[1:]
			else:
				origin, status, note = auto(cls, match, e)
				source, tool, use = (match if cls != 'unmatched' else ''), '', ''
			counts[status] = counts.get(status, 0) + 1
			out.append([rp, cls, match, detail, '+'.join(sorted(e)), origin, source, tool, use, status, note])
	counts_s = ' '.join(f'{k}={v}' for k, v in sorted(counts.items()))
	open_, listed = backlog(out, src)
	counts_s += ' | backlog: %d open, %d source not found (source_unknown.csv)' % (len(open_), len(listed))
	if a.write:
		table_io.write(LEDGER, LEDGER_HEAD, out)
		print('ledger:', os.path.relpath(LEDGER, ROOT), counts_s)
		# approved rows (status ok) get their recipe written into the PNG's metadata (texture_sources.md 1.1)
		sys.path.append(ROOT)
		from texturetools.core import recipe
		stamped, errors = recipe.sync(ROOT, write_files=True)
		print('recipes: %d written, %d error(s)' % (len(stamped), len(errors)))
		for line in errors:
			print('recipe error', line)
		return 0
	old = {r[0]: r for r in table_io.read(LEDGER)[2]}
	new = {r[0]: r for r in out}
	# the transcript column depends on local session logs, so it is left out of the comparison
	strip = lambda r: r[:4] + r[5:]
	diff = sorted(k for k in set(old) | set(new) if k not in old or k not in new or strip(old[k]) != strip(new[k]))
	print('ledger (check only, --write to update):', counts_s)
	if diff:
		print('%d ledger row(s) out of date, e.g. %s' % (len(diff), ', '.join(diff[:3])))
	return 0


def sheet(status, out):
	rows = table_io.read(LEDGER)[2]
	want, _, classes = status.partition(':')   # e.g. "swap,redo" or "confirm:edited,unmatched"
	rows = [r for r in rows if r[9] in want.split(',') and (not classes or r[1] in classes.split(','))]
	cell, cols = 48, 12
	from PIL import ImageDraw
	img = Image.new('RGBA', (cols * cell, ((len(rows) + cols - 1) // cols) * (cell + 10)), (60, 60, 60, 255))
	d = ImageDraw.Draw(img)
	for i, r in enumerate(rows):
		t = Image.open(os.path.join(ROOT, r[0])).convert('RGBA')
		if t.size[1] > t.size[0]:
			t = t.crop((0, 0, t.size[0], t.size[0]))
		t.thumbnail((cell - 8, cell - 8), Image.NEAREST)
		t = t.resize((cell - 8, cell - 8), Image.NEAREST)
		x, y = (i % cols) * cell + 4, (i // cols) * (cell + 10) + 2
		img.alpha_composite(t, (x, y))
		d.text((x - 2, y + cell - 8), os.path.basename(r[0])[:-4][:8], fill=(255, 255, 255, 255))
	img.save(out)
	print(out, len(rows), 'textures')


if __name__ == '__main__':
	sys.exit(main())
