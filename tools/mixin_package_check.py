#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""A mixin package may hold only mixin classes (plan_serious_fixes.md D2).

Mixin refuses to load any class from a package named in a *.mixins.json "package" (IllegalClassLoadError at the first
call), so a helper method, field, interface or class there crashes the game the first time a mixin reaches it (the
milk bottle crash, server-stability #6). Source-based, headless: for every own *.mixins.json under
development/**/src/main/resources, every Java file under that package (subpackages included) in the same project is
read; each declared class (nested included) that is not annotated @Mixin is a non-mixin class. A non-mixin class is a
hit when it declares a method or field that code elsewhere in the package uses, or when another class in the package
names it. A non-mixin outer class that only holds nested @Mixin classes is fine.

Exit 1 on any hit. usage: python3 tools/mixin_package_check.py [-q]
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEV = ROOT / 'development'
DECL = re.compile(r'\b(class|interface|enum|record)\s+([A-Za-z_]\w*)')
MEMBER = re.compile(r'([A-Za-z_$][\w$]*)\s*(\(|=|;)')


def strip(src):
	"""Comments and string/char literals blanked, offsets kept."""
	out, i, n = list(src), 0, len(src)
	while i < n:
		c = src[i]
		if src.startswith('//', i):
			j = src.find('\n', i)
			j = n if j < 0 else j
		elif src.startswith('/*', i):
			j = src.find('*/', i + 2)
			j = n if j < 0 else j + 2
		elif src.startswith('"""', i):
			j = src.find('"""', i + 3)
			j = n if j < 0 else j + 3
		elif c in '"\'':
			j = i + 1
			while j < n and src[j] != c:
				j += 2 if src[j] == '\\' else 1
			j += 1
		else:
			i += 1
			continue
		for k in range(i, min(j, n)):
			if out[k] != '\n':
				out[k] = ' '
		i = j
	return ''.join(out)


def blank_annotation_args(s):
	"""Arguments of every annotation blanked (they may hold braces, e.g. @Mixin({A.class, B.class}))."""
	out = list(s)
	for m in re.finditer(r'@[\w.]+\s*\(', s):
		depth, j = 0, m.end() - 1
		while j < len(s):
			if s[j] == '(':
				depth += 1
			elif s[j] == ')':
				depth -= 1
				if depth == 0:
					break
			j += 1
		for k in range(m.end(), j):
			if out[k] != '\n':
				out[k] = ' '
	return ''.join(out)


def match_brace(s, i):
	depth = 0
	for j in range(i, len(s)):
		if s[j] == '{':
			depth += 1
		elif s[j] == '}':
			depth -= 1
			if depth == 0:
				return j
	return len(s) - 1


def classes(path):
	"""[(name, is_mixin, body_start, body_end, direct_members)] for one source file."""
	s = blank_annotation_args(strip(path.read_text(encoding='utf-8', errors='replace')))
	found = []
	for m in DECL.finditer(s):
		pre = s[:m.start()]
		cut = max(pre.rfind(';'), pre.rfind('{'), pre.rfind('}'))
		head = pre[cut + 1:]
		if re.search(r'\.\s*$', pre) or 'new ' in head:
			continue   # Foo.class literal or anonymous class
		open_ = s.find('{', m.end())
		if open_ < 0:
			continue
		end = match_brace(s, open_)
		found.append([m.group(2), '@Mixin' in head, open_, end, s])
	for c in found:
		name, mixin, a, b, s = c
		# direct members: the body with nested class bodies blanked
		body = list(s[a + 1:b])
		for o in found:
			if o is not c and a < o[2] and o[3] <= b:
				for k in range(o[2] - a - 1, o[3] - a):
					if 0 <= k < len(body):
						body[k] = ' '
		flat = ''.join(body)
		members = set()
		depth = 0
		seg_start = 0
		for k, ch in enumerate(flat):
			if ch == '{':
				if depth == 0:
					seg = re.sub(r'@[\w.]+', ' ', flat[seg_start:k])
					mm = list(MEMBER.finditer(seg))
					if mm and mm[0].group(2) == '(':
						members.add(mm[0].group(1))
				depth += 1
			elif ch == '}':
				depth -= 1
				if depth == 0:
					seg_start = k + 1
			elif ch == ';' and depth == 0:
				seg = re.sub(r'@[\w.]+', ' ', flat[seg_start:k])
				mm = MEMBER.search(seg)
				if mm and not re.match(r'\s*(import|package)\b', seg):
					members.add(mm.group(1))
				seg_start = k + 1
		members -= {name, 'super', 'this', 'return', 'if', 'for', 'while', 'switch', 'synchronized', 'catch', 'new'}
		c.append(members)
	return found


def project_of(cfg):
	parts = cfg.relative_to(DEV).parts
	return DEV / parts[0]


def java_roots(project):
	return [p for p in project.rglob('src/main/java') if '/build/' not in str(p) and p.is_dir()]


def check(cfg):
	data = json.loads(cfg.read_text(encoding='utf-8'))
	pkg = data.get('package')
	if not pkg:
		return []
	files = []
	for root in java_roots(project_of(cfg)):
		d = root / pkg.replace('.', '/')
		if d.is_dir():
			files += sorted(d.rglob('*.java'))
	decls = {f: classes(f) for f in files}
	texts = {f: next(iter(v))[4] if v else strip(f.read_text(encoding='utf-8', errors='replace')) for f, v in decls.items()}
	hits = []
	for f, cs in decls.items():
		for name, mixin, a, b, s, members in cs:
			if mixin:
				continue
			why = []
			# named from another file of the package, or from outside its own body in the same file
			ref = re.compile(r'(?<![\w$])' + re.escape(name) + r'(?![\w$])')
			for g, t in texts.items():
				spans = [(0, len(t))]
				if g == f:
					head_start = s.rfind('\n', 0, a)
					spans = [(0, max(head_start, 0)), (b + 1, len(t))]
				for x, y in spans:
					for m in ref.finditer(t, x, y):
						line = t[t.rfind('\n', 0, m.start()) + 1:t.find('\n', m.start())]
						if re.match(r'\s*import\b', line):
							continue
						why.append(f'named in {g.name}')
						break
				if why:
					break
			for mem in sorted(members):
				use = re.compile(r'(?<![\w$])' + re.escape(mem) + r'(?![\w$])')
				for g, t in texts.items():
					rng = [(0, a), (b, len(t))] if g == f else [(0, len(t))]
					inner = []
					if g == f:   # nested classes of this one also count as callers
						inner = [(o[2], o[3]) for o in decls[f] if o[2] > a and o[3] < b]
					if any(use.search(t, x, y) for x, y in rng + inner):
						why.append(f'member {mem} used')
						break
			if why:
				hits.append((cfg, f, name, why[0]))
	return hits


def main():
	ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
	ap.add_argument('-q', action='store_true', help='print hits only')
	args = ap.parse_args()
	cfgs = sorted(p for p in DEV.rglob('*.mixins.json') if 'src/main/resources' in str(p) and '/build/' not in str(p))
	hits = []
	for cfg in cfgs:
		hits += check(cfg)
	for cfg, f, name, why in hits:
		print(f'FAIL {f.relative_to(ROOT)}: non-mixin class {name} in mixin package of {cfg.name} ({why}); '
			  'move it out of the mixin package')
	if not args.q:
		print(f'{len(cfgs)} mixin configs, {len(hits)} hits')
	return 1 if hits else 0


if __name__ == '__main__':
	sys.exit(main())
