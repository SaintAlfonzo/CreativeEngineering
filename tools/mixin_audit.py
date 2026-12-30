#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Static audit of an in-tree mod's mixins against the real target bytecode (javap), the load-time guard before a boot.

Copies Mixin 0.8 target selection: a name-only method selector matches only the FIRST method of that name in class file
order; "name*" matches every method of that name; "name(desc)" matches exactly; "/regex/" or "name=/regex/" matches
names by regex. Then it counts the INVOKE / FIELD targets in the chosen methods. A selector that matches nothing, a
target class missing from the jars or an INVOKE / FIELD target with zero hits is a problem (exit 1). A name-only
selector with overloads is a WARN.

Jars searched: the instance's Forge client jar (patched classes), the SRG Minecraft client jar, the Forge universal jar
and every jar in mods/ (pack_paths). Mixins are found under development/<mod>/src/main/java/**/mixin/.

usage: python3 tools/mixin_audit.py [MOD ...] [--jar J ...] [-q]   (default MOD: creativeFlesh)
"""
import argparse
import glob
import re
import subprocess
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pack_paths as P  # noqa: E402

ROOT = P.INSTANCE


def default_jars():
	jars = []
	mc = P.MC_VERSION
	for kind in ('client', 'universal'):
		j = P.forge_jar(kind)
		if j:
			jars.append(j)
	srg = sorted(glob.glob(str(P.libraries_dir() / f'net/minecraft/client/{mc}-*/client-{mc}-*-srg.jar')))
	jars += [Path(s) for s in srg[:1]]
	jars += sorted(P.MODS.glob('*.jar'))
	return jars


def build_index(jars):
	index = {}
	for j in jars:
		try:
			with zipfile.ZipFile(j) as z:
				for n in z.namelist():
					if n.endswith('.class') and not n.startswith('META-INF/'):
						index.setdefault(n[:-6].replace('/', '.'), str(j))
		except (OSError, zipfile.BadZipFile):
			continue
	return index


def parse_javap(out):
	"""{class name: [(method name, descriptor, body lines)]} from one javap -c -p -s run over several classes."""
	result = {}
	cur_cls, methods, cur = None, None, None
	lines = out.split('\n')
	i = 0
	while i < len(lines):
		l = lines[i]
		mc = re.match(r'^(?:Compiled from .*)$', l)
		if mc:
			i += 1
			continue
		mh = re.match(r'^(?:[\w ]+ )?(?:class|interface|enum) ([\w.$]+)', l)
		if mh and not l.startswith(' '):
			cur_cls = mh.group(1)
			methods = result.setdefault(cur_cls, [])
			cur = None
			i += 1
			continue
		m = re.match(r'^  (?:[\w<>\[\],.$? ]+ )?(?:[\w$]+\.)*([\w$<>]+)\((.*)\)(?: throws .*)?;$', l) or re.match(r'^  (?:static )?\{\};$', l)
		if m and methods is not None and i + 1 < len(lines) and 'descriptor:' in lines[i + 1]:
			name = m.group(1) if m.lastindex else '<clinit>'
			if name == cur_cls.split('.')[-1] or name == cur_cls:
				name = '<init>'
			cur = [name, lines[i + 1].split('descriptor:')[1].strip(), []]
			methods.append(cur)
			i += 2
			continue
		if cur is not None:
			cur[2].append(l)
		i += 1
	return result


def annotations(text):
	"""Yield (kind, args text, offset) for each injector annotation, balancing parentheses."""
	for m in re.finditer(r'@(Inject|Redirect|ModifyArg|ModifyArgs|ModifyVariable|ModifyConstant|Overwrite)\b', text):
		k = m.group(1)
		j = m.end()
		if j < len(text) and text[j] == '(':
			depth, s = 0, j
			while True:
				if text[j] == '(':
					depth += 1
				elif text[j] == ')':
					depth -= 1
					if depth == 0:
						break
				j += 1
			yield k, text[s + 1:j], m.start()
		else:
			yield k, '', m.start()


def strings(expr):
	return [s.replace('\\\\', '\\') for s in re.findall(r'"((?:[^"\\]|\\.)*)"', expr)]


def select(ms, s):
	"""Methods a selector picks, and a warning or None."""
	rx = re.match(r'^(?:name\s*=\s*)?/(.*)/$', s)
	if rx:
		pat = re.compile(rx.group(1))
		return [m for m in ms if pat.search(m[0])], None
	if '(' in s:
		n, d = s[:s.index('(')], s[s.index('('):]
		return [m for m in ms if m[0] == n and m[1] == d], None
	named = [m for m in ms if m[0] == s.rstrip('*')]
	if s.endswith('*'):
		return named, None
	warn = f'name-only "{s}" has {len(named)} overloads; Mixin takes the first {named[0][1]}' if len(named) > 1 else None
	return named[:1], warn


def mixin_files(mod):
	base = ROOT / 'development' / mod / 'src/main/java'
	for d in sorted(base.rglob('mixin')):
		if d.is_dir():
			for p in sorted(d.rglob('*.java')):
				yield d, p


def audit(mod, index, quiet):
	problems = 0
	parsed = []
	needed = set()
	for mdir, p in mixin_files(mod):
		t = p.read_text()
		imports = dict((i.split('.')[-1], i) for i in re.findall(r'^import ([\w.$]+);', t, re.M))
		mm = re.search(r'@Mixin\((.*?)\)\s*(?:public |abstract |final )*(?:class|interface)', t, re.S)
		if not mm:
			continue
		targets = [imports.get(c.split('.')[-1], c) for c in re.findall(r'([\w.]+)\.class', mm.group(1))]
		tm = re.search(r'targets\s*=\s*(\{[^}]*\}|"[^"]*")', mm.group(1))
		targets += strings(tm.group(1)) if tm else []
		parsed.append((p.relative_to(mdir), t, targets))
		needed.update(targets)
	by_jar = {}
	for c in needed:
		if c in index:
			by_jar.setdefault(index[c], []).append(c)
	classes = {}
	for j, cs in by_jar.items():
		out = subprocess.run(['javap', '-cp', j, '-c', '-p', '-s'] + sorted(cs), capture_output=True, text=True).stdout
		classes.update(parse_javap(out))

	def say(line):
		if not quiet or not line.startswith('ok'):
			print(line)

	for rel, t, targets in parsed:
		for kind, args, pos in annotations(t):
			if kind == 'Overwrite':
				say(f'NOTE {mod}/{rel}: @Overwrite present (check by hand)')
				continue
			mexpr = re.search(r'method\s*=\s*(\{[^}]*\}|"(?:[^"\\]|\\.)*")', args)
			sels = strings(mexpr.group(1)) if mexpr else []
			atv = re.search(r'@At\(\s*(?:value\s*=\s*)?"(\w+)"', args)
			at = atv.group(1) if atv else '?'
			tgt = re.search(r'target\s*=\s*"([^"]*)"', args)
			tgt = tgt.group(1) if tgt else None
			req = re.search(r'require\s*=\s*(\d+)', args)
			req = int(req.group(1)) if req else None
			for cls in targets:
				short = cls.split('.')[-1]
				ms = classes.get(cls)
				if ms is None:
					say(f'MISS {mod}/{rel}: target class {cls} not in the jars')
					problems += 1
					continue
				chosen = []
				for s in sels:
					got, warn = select(ms, s)
					chosen += got
					if warn:
						say(f'WARN {mod}/{rel} {short}: {warn}')
				if not chosen:
					say(f'FAIL {mod}/{rel} {short}: no method matches {sels}')
					problems += 1
					continue
				if at in ('HEAD', 'RETURN', 'TAIL'):
					say(f'ok   {mod}/{rel} {short}: {at} in {len(chosen)} method(s)')
					continue
				if not tgt:
					say(f'?    {mod}/{rel} {short}: at={at} without target')
					continue
				if at == 'INVOKE':
					mt = re.match(r'L([\w/$]+);([\w$<>]+)(\(.*)', tgt)
					if mt:
						owner, name, desc = mt.groups()
					else:
						owner, (name, desc) = None, re.match(r'([\w$<>]+)(\(.*)', tgt).groups()
					pat = re.compile(r'invoke\w+ .*// (?:Interface)?Method (?:([\w/$]+)\.)?([\w$<>"]+):(\S+)')
					cnt = 0
					for m in chosen:
						for l in m[2]:
							x = pat.search(l)
							if not x:
								continue
							o = x.group(1) or cls.replace('.', '/')
							if x.group(2) == name and x.group(3) == desc and (owner is None or o == owner):
								cnt += 1
				elif at == 'FIELD':
					mt = re.match(r'L([\w/$]+);([\w$]+):(\S+)', tgt)
					owner, name, desc = mt.groups()
					cnt = sum(1 for m in chosen for l in m[2]
							  if re.search(r'(get|put)(static|field) .*// Field (?:' + re.escape(owner) + r'\.)?' + re.escape(name)
										   + ':' + re.escape(desc) + r'$', l))
				else:
					say(f'?    {mod}/{rel}: at={at} not audited')
					continue
				if not cnt:
					problems += 1
				say(f'{"ok  " if cnt else "FAIL"} {mod}/{rel} {short}: {at} {tgt.split(";")[-1][:60]} x{cnt} in '
					f'{len(chosen)} method(s) require={req}')
	return problems


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('mods', nargs='*', default=['creativeFlesh'])
	ap.add_argument('--jar', action='append', default=[], help='extra jar to search (first wins)')
	ap.add_argument('-q', '--quiet', action='store_true', help='print only problems and warnings')
	a = ap.parse_args()
	index = build_index([Path(j) for j in a.jar] + default_jars())
	problems = sum(audit(m, index, a.quiet) for m in a.mods)
	print('problems:', problems)
	sys.exit(1 if problems else 0)


if __name__ == '__main__':
	main()
