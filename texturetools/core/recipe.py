# SPDX-License-Identifier: GPL-3.0-only
"""Texture recipes stored in PNG metadata: an iTXt chunk named "recipe" holding JSON.

{"v": 1, "source": "...", "tool": "...", "note": "...", "pixels": "<sha256 of size + RGBA>",
 "inputs": [{"ref": "repo/path.png", "recipe": {...}}]}

Only the text chunk is added or replaced; every other chunk is copied byte for byte, so pixels never change.
"pixels" shows whether a recipe still describes the image it sits in. Values must not name machine paths or emails.

sync() is the automatic rule: a PNG covered by an approved row (status ok) of
feature_writeup/texture_sources/sources.csv gets that row's source and tool, for rows added or changed after
BASELINE. Older rows are the backfill (include_old=True).
"""
import csv
import fnmatch
import hashlib
import io
import json
import os
import re
import struct
import subprocess
import zlib

from PIL import Image

KEY = "recipe"
VERSION = 1
BASELINE = "b34a3e607"  # sources.csv rows unchanged since this commit are left to the backfill
CSV_REL = "feature_writeup/texture_sources/sources.csv"
_SIG = b"\x89PNG\r\n\x1a\n"
_PRIVATE = re.compile(r"""(?:^|[\s'"=(;,|])(?:~/|/(?:home|Users|tmp|root|mnt|media|var)/|[A-Za-z]:\\)"""
					  r"""|[\w.+-]+@[\w-]+\.[A-Za-z]{2,}""")
_PNG_REF = re.compile(r"[\w./-]+\.png")
_MAX_DEPTH = 16


def _chunks(data):
	if not data.startswith(_SIG):
		raise ValueError("not a PNG file")
	pos = len(_SIG)
	while pos + 12 <= len(data):
		length = struct.unpack(">I", data[pos:pos + 4])[0]
		end = pos + 12 + length
		yield data[pos + 4:pos + 8], data[pos + 8:pos + 8 + length], data[pos:end]
		pos = end


def _is_recipe(kind, body):
	return kind in (b"tEXt", b"zTXt", b"iTXt") and body.split(b"\0", 1)[0] == KEY.encode()


def pixel_hash(path):
	with Image.open(path) as im:
		rgba = im.convert("RGBA")
		return hashlib.sha256(("%dx%d" % rgba.size).encode() + rgba.tobytes()).hexdigest()


def read(path):
	"""The recipe dict, or None. A plain-text field (not JSON) comes back as {"note": text}."""
	with Image.open(path) as im:
		im.load()
		text = getattr(im, "text", {}).get(KEY)
	if text is None:
		return None
	try:
		doc = json.loads(str(text))
	except ValueError:
		return {"note": str(text)}
	return doc if isinstance(doc, dict) else {"note": str(text)}


def private_values(doc):
	"""Strings in doc that name a machine path or an email address."""
	if isinstance(doc, dict):
		return [s for v in doc.values() for s in private_values(v)]
	if isinstance(doc, list):
		return [s for v in doc for s in private_values(v)]
	return [doc] if isinstance(doc, str) and _PRIVATE.search(doc) else []


def write(path, doc):
	"""Put doc in path's recipe chunk. Raises ValueError for a private value or a non-PNG."""
	bad = private_values(doc)
	if bad:
		raise ValueError("recipe names a machine path or email address: %r" % bad[0][:80])
	with open(path, "rb") as f:
		data = f.read()
	body = KEY.encode() + b"\0\0\0\0\0" + json.dumps(doc, sort_keys=True, ensure_ascii=False).encode("utf-8")
	chunk = struct.pack(">I", len(body)) + b"iTXt" + body + struct.pack(">I", zlib.crc32(b"iTXt" + body))
	out = [_SIG]
	for kind, old_body, raw in _chunks(data):
		if _is_recipe(kind, old_body):
			continue
		if kind == b"IEND":
			out.append(chunk)
		out.append(raw)
	tmp = path + ".tmp"
	with open(tmp, "wb") as f:
		f.write(b"".join(out))
	os.replace(tmp, path)


def _depth(doc):
	return 1 + max((_depth(i.get("recipe") or {}) for i in doc.get("inputs", [])), default=0) if doc else 0


def build(path, source="", tool="", note="", inputs=(), root=None):
	"""Recipe for path. Each input image that carries a recipe is nested, which is what chains the steps."""
	doc = {"v": VERSION, "pixels": pixel_hash(path)}
	for key, value in (("source", source), ("tool", tool), ("note", note)):
		if value:
			doc[key] = value
	nested = []
	for ref in inputs:
		full = os.path.join(root, ref) if root else ref
		child = read(full)
		name = os.path.relpath(full, root).replace(os.sep, "/") if root else os.path.basename(ref)
		entry = {"ref": name}
		if child and _depth(child) < _MAX_DEPTH:
			entry["recipe"] = child
		nested.append(entry)
	if nested:
		doc["inputs"] = nested
	return doc


def _rows(text):
	lines = [ln for ln in text.splitlines(True) if not ln.startswith("#")]
	table = list(csv.reader(io.StringIO("".join(lines))))
	header = table[0]
	# (all cells, named cells): the cells identify a row even where one has more of them than the header
	return [(tuple(r), dict(zip(header, r))) for r in table[1:] if r and r[0]]


def _git(root, *args):
	return subprocess.run(["git", *args], cwd=root, capture_output=True, text=True, check=True).stdout


def sync(root, write_files=False, include_old=False, baseline=BASELINE):
	"""(paths whose recipe is missing or out of date, error strings). With write_files they are written."""
	with open(os.path.join(root, CSV_REL), encoding="utf-8", newline="") as f:
		rows = _rows(f.read())
	old = set()
	if not include_old:
		old = {cells for cells, _row in _rows(_git(root, "show", "%s:%s" % (baseline, CSV_REL)))}
	matchers = [(re.compile(fnmatch.translate(r["pattern"])).match, (cells, r)) for cells, r in rows]
	changed, errors = [], []
	files = _git(root, "ls-files", "-z", "-co", "--exclude-standard", "--", "*.png").split("\0")
	for rel in sorted(set(filter(None, files))):
		found = next((hit for match, hit in matchers if match(rel)), None)  # first match wins, as in the ledger
		cells, row = found if found else (None, {})
		if row.get("status") != "ok" or cells in old:
			continue
		path = os.path.join(root, rel)
		if not os.path.isfile(path):
			continue
		try:
			refs = [p for p in _PNG_REF.findall(row.get("source", ""))
					if p != rel and not p.startswith("/") and os.path.isfile(os.path.join(root, p))]
			doc = build(path, row.get("source", ""), row.get("tool", ""), inputs=refs, root=root)
			have = read(path)
			if have:
				earlier = have.get("earlier") if "v" in have else have.get("note")
				if earlier:
					doc["earlier"] = earlier
			if have != doc:
				if write_files:
					write(path, doc)
				changed.append(rel)
		except (OSError, ValueError) as e:
			errors.append("%s: %s" % (rel, e))
	return changed, errors
