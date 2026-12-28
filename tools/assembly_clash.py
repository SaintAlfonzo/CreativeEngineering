#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Sequenced assembly clash check (plan_1.4.0_build.md B113): do two assemblies accept the same start item and the same
first step? Create takes the first assembly it finds for the item in the machine, so the other one can never be started.

Two assemblies clash when all three hold:
  start      their start ingredients share an item (tags expanded)
  machine    their first steps are the same recipe type (Deployer, Spout, Press, Saw ...)
  first step the held items or the fluids of that step share an entry (tags expanded, amounts ignored, as Create picks the
             recipe before it looks at the amount); a Press or Saw step holds nothing, so it always matches

Sources, so a new recipe is seen before the next dump:
  scripts    every startup and server script run without the game (tools/assembly_test/): its assemblies, recipe removals and
             tag changes. Every mod counts as loaded and config values are the shipped defaults.
  jars       the mods' own assembly JSON in mods/ (nested jars too), only ids that the recipe dump lists (conditions already
             applied), minus the ids the scripts remove
  tags       kubejs/exported/tags/, plus tag files of our own source trees, plus the scripts' tag calls

    python3 tools/assembly_clash.py            clashes; exit 1 when there is one that is not in ACCEPTED
    python3 tools/assembly_clash.py --list     every assembly: start, steps, loops, result
    python3 tools/assembly_clash.py --standalone   also plain recipes that an assembly's first step hides (report only)
"""
import argparse
import glob
import io
import json
import re
import subprocess
import sys
import tempfile
import zipfile
from itertools import combinations
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEST = ROOT / 'tools/assembly_test'
DUMP = ROOT / 'kubejs/exported/food/recipes.json'
ITEM_TAGS = ROOT / 'kubejs/exported/tags/item_tags.json'
FLUID_TAGS = ROOT / 'kubejs/exported/tags/fluid_tags.json'
ASSEMBLY = 'create:sequenced_assembly'
# pairs no step order can split (the same ingredients in both): frozenset of the two ids -> why
CE = 'creativeengineering:createsequencedassembly/'
ACCEPTED = {
	frozenset((CE + 'steel_wire_coil_sequenced_assembly', CE + 'wirecoil_hv_sequenced_assembly')):
		'spool + steel wire: the HV coil is steel and aluminum wire, and both wires alone make their own coil (2026-12-27)',
}


def skip(why):
	print(f'skipped: {why}')
	sys.exit(0)


def load(path):
	if not path.exists():
		# the dumps are not tracked: a checkout without them has nothing to check, which is not a failure
		skip(f'no {path.relative_to(ROOT)} (run /dumpall in game)')
	return json.loads(path.read_text(encoding='utf-8'))


# ---- scripts -----------------------------------------------------------------------------------------------------------

def priority(path):
	m = re.search(r'^// priority: (-?\d+)', path.read_text(encoding='utf-8', errors='replace')[:3000], re.M)
	return -int(m.group(1)) if m else 0


def script_files():
	"""Startup scripts (Creative Common, then the pack folder, then the other jars) and server scripts, in load order."""
	def ordered(paths):
		return [str(p.relative_to(ROOT)) for p in sorted(paths, key=lambda p: (priority(p), str(p)))]
	jars = [p for p in ROOT.glob('development/*/src/main/resources/kubejs_startup/**/*.js')]
	common = [p for p in jars if 'creativeCommon' in p.parts]
	startup = ordered(common) + ordered(ROOT.glob('kubejs/startup_scripts/**/*.js')) + ordered(set(jars) - set(common))
	server = list(ROOT.glob('kubejs/data/*/kubejs/**/*.js')) + list(ROOT.glob('kubejs/server_scripts/**/*.js'))
	return startup, ordered(server)


def run_scripts():
	rhino = sorted(ROOT.glob('mods/rhino-forge-*.jar'))
	gson = Path.home() / '.local/share/atlauncher/libraries/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar'
	if not rhino or not gson.exists():
		skip('no Rhino jar in mods/ or no launcher libraries')
	cp = f'{rhino[0]}:{gson}'
	startup, server = script_files()
	with tempfile.TemporaryDirectory() as tmp:
		subprocess.run(['javac', '-proc:none', '-cp', cp, '-d', tmp, str(TEST / 'AsmRun.java')], check=True)
		r = subprocess.run(['java', '-cp', f'{tmp}:{cp}', 'AsmRun', str(ROOT), str(TEST / 'prelude.js'), '--startup', *startup,
							'--server', *server], capture_output=True, text=True)
	if r.returncode:
		print('FAIL the script runner stopped\n' + r.stderr[-2000:])
		sys.exit(1)
	return [json.loads(line) for line in r.stdout.splitlines()]


# ---- tags --------------------------------------------------------------------------------------------------------------

class Tags:
	def __init__(self, dumped):
		self.m = {k: set(v) for k, v in dumped.items()}
		self.refs = {}
		self.ids = sorted(set().union(*self.m.values()))

	def add(self, tag, entry):
		tag, entry = tag.lstrip('#'), str(entry)
		if entry.startswith('#'):
			self.refs.setdefault(tag, set()).add(entry[1:])
		else:
			self.m.setdefault(tag, set()).update(self.match(entry))

	def match(self, entry):
		if entry.startswith('/'):
			body, _, flags = entry[1:].rpartition('/')
			rx = re.compile(body, re.I if 'i' in flags else 0)
			return {x for x in self.ids if rx.search(x)}
		if entry.startswith('@'):
			return {x for x in self.ids if x.startswith(entry[1:] + ':')}
		return {entry}

	def remove(self, tag, entry):
		tag, entry = tag.lstrip('#'), str(entry)
		if entry.startswith('#'):
			self.refs.get(tag, set()).discard(entry[1:])
			gone = self.of(entry[1:])
		else:
			gone = self.match(entry)
		if tag in self.m:
			self.m[tag] -= gone

	def of(self, tag, seen=()):
		out = set(self.m.get(tag, ()))
		for r in self.refs.get(tag, ()):
			if r not in seen:
				out |= self.of(r, (*seen, tag))
		return out


def own_tag_files(tags, kind):
	pats = ['kubejs/data/*/tags/%s/**/*.json', 'development/*/src/main/resources/data/*/tags/%s/**/*.json',
			'development/*/members/*/src/main/resources/data/*/tags/%s/**/*.json']
	for pat in pats:
		for f in ROOT.glob(pat % kind):
			parts = f.relative_to(ROOT).parts
			k = len(parts) - 1 - parts[::-1].index('tags')
			try:
				values = json.loads(f.read_text(encoding='utf-8')).get('values', [])
			except ValueError:
				continue
			for v in values:
				tags.add(parts[k - 1] + ':' + '/'.join(parts[k + 2:])[:-5], v['id'] if isinstance(v, dict) else v)


def script_tags(rows, kind, tags):
	def each(v):
		return v if isinstance(v, list) else [v]
	for r in rows:
		if r.get('kind') != 'tags:' + kind:
			continue
		call, args = r['rec']['call'], r['rec'].get('args', [])
		if call in ('e.add', 'e.remove') and len(args) > 1:
			for t in each(args[0]):
				for x in each(args[1]):
					(tags.add if call == 'e.add' else tags.remove)(str(t), x)
		elif call == 'e.removeAll' and args:
			for t in each(args[0]):
				tags.m[str(t).lstrip('#')] = set()
				tags.refs.pop(str(t).lstrip('#'), None)
		elif call == 'e.removeAllTagsFrom' and args:
			gone = {x for v in each(args[0]) for x in tags.match(str(v))}
			for members in tags.m.values():
				members -= gone


# ---- ingredients -------------------------------------------------------------------------------------------------------

class Expand:
	def __init__(self, items, fluids):
		self.items, self.fluids = items, fluids

	def item(self, v):
		"""Set of item ids an ingredient accepts: an id, '#tag', a list of choices, or ingredient JSON."""
		if isinstance(v, list):
			return set().union(set(), *(self.item(x) for x in v))
		if isinstance(v, str):
			v = re.sub(r'^\d+x ', '', v)
			return self.items.of(v[1:]) if v.startswith('#') else {v}
		if isinstance(v, dict):
			for key in ('ing', 'id', 'item', 'base', 'children', 'base_ingredient', 'ingredient'):
				if v.get(key):
					return self.item(v[key])
			if v.get('tag'):
				return self.items.of(v['tag'])
		return set()

	def fluid(self, v):
		if isinstance(v, list):
			return set().union(set(), *(self.fluid(x) for x in v))
		if isinstance(v, str):
			return self.fluids.of(v[1:]) if v.startswith('#') else {v}
		tag = v.get('fluidTag') or v.get('tag')
		if tag:
			return self.fluids.of(tag.lstrip('#')) or {'#' + tag}
		return self.fluid(v['fluid']) if v.get('fluid') else set()


def is_fluid(v):
	return isinstance(v, dict) and ('fluid' in v or 'fluidTag' in v)


def show(v):
	if isinstance(v, list):
		return '[' + ' | '.join(show(x) for x in v) + ']'
	if isinstance(v, dict):
		if is_fluid(v):
			return f"{v.get('amount', '?')} mB {v.get('fluid') or '#' + v['fluidTag']}"
		for key in ('ing', 'id', 'item'):
			if v.get(key):
				return (f"{v['count']}x " if v.get('count', 1) != 1 else '') + show(v[key])
		if v.get('tag'):
			return '#' + v['tag']
		return json.dumps(v)
	return str(v)


def script_step(s):
	"""(recipe type, what the machine holds) of a step call."""
	if 'call' not in s:
		return json_step(s)   # a step written as JSON (a fluid tag, cd_food.js assemble)
	call, args = s['call'], s.get('args', [])
	if call == 'e.custom':
		return json_step(args[0])
	held = [x for x in (args[1] if len(args) > 1 and isinstance(args[1], list) else [])][1:]
	return 'create:' + call.rsplit('.', 1)[1], held


def json_step(j):
	ing = j.get('ingredients', [])
	return j.get('type', '?'), (ing if isinstance(ing, list) else [ing])[1:]


# ---- assemblies --------------------------------------------------------------------------------------------------------

def script_assemblies(rows):
	out = []
	for r in rows:
		rec = r.get('rec')
		if not rec or r['kind'] != 'recipes':
			continue
		chain = {c['call']: c.get('args', []) for c in rec.get('chain', [])}
		if rec['call'].endswith('.sequenced_assembly'):
			res, start, steps = rec['args'][:3]
			steps = [script_step(s) for s in (steps if isinstance(steps, list) else [steps]) if s]
			out.append(dict(id=str((chain.get('id') or ['?'])[0]), start=start, steps=steps, result=res,
							loops=int((chain.get('loops') or [5])[0]), src=r['file']))
		elif rec['call'] == 'e.custom' and isinstance(rec['args'][0], dict) and rec['args'][0].get('type') == ASSEMBLY:
			out.append(from_json(str((chain.get('id') or ['?'])[0]), rec['args'][0], r['file']))
	return out


def from_json(rid, j, src):
	return dict(id=rid, start=j.get('ingredient'), steps=[json_step(s) for s in j.get('sequence', [])],
				result=j.get('results', []), loops=j.get('loops', 5), src=src)


def jar_assemblies():
	out = {}

	def scan(z, name):
		for n in z.namelist():
			if n.endswith('.jar'):
				try:
					scan(zipfile.ZipFile(io.BytesIO(z.read(n))), name)
				except zipfile.BadZipFile:
					pass
				continue
			m = re.match(r'(?:.*/)?data/([^/]+)/recipes/(.+)\.json$', n)
			if not m:
				continue
			raw = z.read(n)
			if ASSEMBLY.encode() not in raw:
				continue
			try:
				j = json.loads(raw)
			except ValueError:
				continue
			if j.get('type') == 'forge:conditional':
				j = next((x['recipe'] for x in j.get('recipes', []) if x.get('recipe', {}).get('type') == ASSEMBLY), {})
			if j.get('type') == ASSEMBLY:
				out[f'{m.group(1)}:{m.group(2)}'] = from_json(f'{m.group(1)}:{m.group(2)}', j, name)
	for jar in sorted(glob.glob(str(ROOT / 'mods/*.jar'))):
		try:
			scan(zipfile.ZipFile(jar), Path(jar).name)
		except zipfile.BadZipFile:
			pass
	return out


def removed_by(rows, dumped):
	"""Ids the scripts remove, of the dumped assemblies: id, type, mod and output filters."""
	gone = set()

	def hit(f, r):
		if isinstance(f, list):
			return any(hit(x, r) for x in f)
		if isinstance(f, str):
			return f == r['id']
		if not isinstance(f, dict) or not f or set(f) - {'id', 'type', 'mod', 'output'}:
			return False
		def same(want, have):
			want = str(want)
			if want.startswith('/'):
				return re.search(want[1:want.rindex('/')], have) is not None
			return want == have
		return all(any(same(w, h) for w in (v if isinstance(v, list) else [v])
					   for h in {'id': [r['id']], 'type': [r['type']], 'mod': [r['id'].split(':')[0]],
								 'output': [o['id'] for o in r['out']]}[k]) for k, v in f.items())
	filters = [r['rec']['args'][0] for r in rows if r.get('rec') and r['kind'] == 'recipes' and r['rec']['call'] == 'e.remove'
			   and r['rec'].get('args')]
	# most filters name one id: looked up, not tried on every recipe
	flat, ids, rest = list(filters), set(), []
	while flat:
		f = flat.pop()
		if isinstance(f, list):
			flat += f
			continue
		one = f.get('id') if isinstance(f, dict) and set(f) == {'id'} else f
		if isinstance(one, str) and (f is one or not one.startswith('/')):
			ids.add(one)
		elif isinstance(f, dict):
			rest.append(f)
	for r in dumped:
		if r['id'] in ids or any(hit(f, r) for f in rest):
			gone.add(r['id'])
	return gone


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--list', action='store_true', help='print every assembly')
	ap.add_argument('--standalone', action='store_true', help='also list plain recipes hidden by an assembly (report only)')
	args = ap.parse_args()

	dump = load(DUMP)['recipes']
	items, fluids = Tags(load(ITEM_TAGS)), Tags(load(FLUID_TAGS))
	rows = run_scripts()
	for kind, folder, tags in (('item', 'items', items), ('fluid', 'fluids', fluids)):
		own_tag_files(tags, folder)
		script_tags(rows, kind, tags)
	ex = Expand(items, fluids)

	dumped = [r for r in dump if r['type'] == ASSEMBLY]
	gone = removed_by(rows, dumped)
	made = script_assemblies(rows)
	mine = {a['id'] for a in made}
	jars = jar_assemblies()
	asm = made + [jars[r['id']] for r in dumped if r['id'] in jars and r['id'] not in gone and r['id'] not in mine]

	bad = 0
	# a script that makes assemblies and stops in the stubs would leave them unchecked without a word
	for r in rows:
		if 'error' in r and r['phase'] == 'recipes' and re.search(r'[Ss]equencedAssembly|Assemble', (ROOT / r['error']).read_text(encoding='utf-8')):
			print(f"NOT CHECKED {r['error']}: {r['message']} (a script error, or a stub missing in tools/assembly_test/)")
			bad += 1

	for a in asm:
		a['items'] = ex.item(a['start'])
		a['first'], a['held'] = a['steps'][0] if a['steps'] else ('?', [])
		a['accepts'] = [ex.fluid(h) if is_fluid(h) else ex.item(h) for h in a['held']]

	if args.list:
		for a in sorted(asm, key=lambda x: x['id']):
			steps = ', '.join(t.split(':')[1] + (' ' + ' + '.join(map(show, h)) if h else '') for t, h in a['steps'])
			print(f"{a['id']}: {show(a['start'])} -> {steps} (x{a['loops']}) -> {show(a['result'])}  [{a['src']}]")

	def meets(x, y):
		return len(x) == len(y) and all(p & q for p, q in zip(x, y))
	for a, b in combinations(asm, 2):
		if a['first'] != b['first'] or not (a['items'] & b['items']) or not meets(a['accepts'], b['accepts']):
			continue
		why = ACCEPTED.get(frozenset((a['id'], b['id'])))
		if why:
			print(f"known  {a['id']} <-> {b['id']}: {why}")
			continue
		bad += 1
		both = sorted(a['items'] & b['items'])
		held = [sorted(p & q) for p, q in zip(a['accepts'], b['accepts'])]
		print(f"CLASH  {a['id']} <-> {b['id']}\n       start {', '.join(both[:3])}{' ...' if len(both) > 3 else ''}; "
			  f"{a['first']} {'; '.join(', '.join(h[:3]) + (' ...' if len(h) > 3 else '') for h in held)}\n"
			  f"       {a['src']} | {b['src']}")

	if args.standalone:
		types = {a['first'] for a in asm}
		for r in dump:
			if r['type'] not in types or not r.get('in'):
				continue
			ing = [json.loads(x) for x in r['in']]
			start, held = ex.item(ing[0]), [ex.item(h) for h in ing[1:]] + [set(f['f']) for f in r.get('fin', [])]
			for a in asm:
				if a['first'] == r['type'] and a['items'] & start and meets(a['accepts'], held):
					print(f"HIDDEN {r['id']} ({r['type']}) by {a['id']}")

	print(f'{len(asm)} assemblies checked ({len(made)} from scripts, {len(asm) - len(made)} from mod jars): {bad} problem(s)')
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main()
