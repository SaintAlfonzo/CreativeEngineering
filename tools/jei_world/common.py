"""Shared helpers for tools/gen_jei_world.py modules (the world-interaction JEI tabs).

A module is tools/jei_world/tab_<name>.py with a `build(ctx)` that returns {tab_id: [row, ...]}. Rows use the
format documented in Creative Common compat/jei/world/WorldRow.java; build them with the small helpers below so the
JSON stays uniform. Tab ids are the ones in compat/jei/world/WorldTab.java.
"""
import csv
import functools
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MODS = ROOT / 'mods'
KUBEJS_DATA = ROOT / 'kubejs' / 'data'
EXPORTED = ROOT / 'kubejs' / 'exported'
OUT = ROOT / 'kubejs' / 'assets' / 'creativecommon' / 'jei_world'


@functools.lru_cache(maxsize=None)
def removed_items():
	"""Ids of the pack's removed and merged items, and every id a swap list replaces or drops: no row names one."""
	import food_dict
	import pack_paths
	key_val = pack_paths.parse_item_dict()[1]
	out = food_dict.removed_ids(key_val) | pack_paths.jar_removed_ids(key_val)
	for f in ROOT.glob('development/**/src/main/resources/data/*/swaps/*.json'):
		if '/build/' in str(f):
			continue
		lists = json.loads(f.read_text(encoding='utf-8'))
		out |= set(lists.get('removed', []))
		out |= {old for part in ('replaces', 'merges') for olds in lists.get(part, {}).values() for old in olds}
	return frozenset(out)


class Context:
	"""Read-only view of the pack's data: mod jars with kubejs/data on top, and the /dump* exports."""

	def __init__(self):
		self._live = None  # recipe type -> ids in the recipe dump
		self._index = None  # data path -> (jar Path or None for kubejs/data, entry name)
		self.warnings = []

	def warn(self, text):
		self.warnings.append(text)

	def _build_index(self):
		index = {}
		for jar in sorted(MODS.glob('*.jar')):
			try:
				with zipfile.ZipFile(jar) as z:
					for name in z.namelist():
						if name.startswith('data/') and name.endswith('.json'):
							index.setdefault(name[len('data/'):], (jar, name))
			except zipfile.BadZipFile:
				self.warn(f'bad jar {jar.name}')
		if KUBEJS_DATA.is_dir():
			for f in KUBEJS_DATA.rglob('*.json'):
				index[f.relative_to(KUBEJS_DATA).as_posix()] = (None, f)
		self._index = index

	def data_file(self, path):
		"""Parsed data/<path>, or None when no jar and no kubejs/data file has it."""
		if self._index is None:
			self._build_index()
		jar, name = self._index.get(path, (None, None))
		if name is None:
			return None
		if jar is None:
			return json.loads(Path(name).read_text(encoding='utf-8'))
		with zipfile.ZipFile(jar) as z:
			return json.loads(z.read(name).decode('utf-8'))

	def data_files(self, subpath):
		"""{'<ns>/<subpath>/<rest>.json': parsed json} for every data file under data/<ns>/<subpath>/, any namespace.

        kubejs/data wins over a jar with the same path (datapack order); between jars the first by name wins.
        """
		if self._index is None:
			self._build_index()
		out = {}
		for path, (jar, name) in sorted(self._index.items()):
			parts = path.split('/', 1)
			if len(parts) < 2 or not parts[1].startswith(subpath.rstrip('/') + '/'):
				continue
			try:
				if jar is None:
					text = Path(name).read_text(encoding='utf-8')
				else:
					with zipfile.ZipFile(jar) as z:
						text = z.read(name).decode('utf-8')
				out[path] = json.loads(text)
			except (ValueError, KeyError, OSError) as e:
				self.warn(f'{path}: {e}')
		return out

	def live_recipes(self, type_):
		"""{recipe id: json} of one recipe type, from the jars and kubejs/data, only ids the recipe dump holds. Warns for
		dumped ids with no file (made by a script or a nested jar): those need a hand-written row."""
		if self._live is None:
			self._live = {}
			with open(EXPORTED / 'recipes/all.csv', encoding='utf-8', newline='') as f:
				for r in csv.DictReader(f):
					self._live.setdefault(r['type'], set()).add(r['id'])
		out = {}
		for rid in sorted(self._live.get(type_, ())):
			ns, rest = rid.split(':', 1)
			data = self.data_file(f'{ns}/recipes/{rest}.json')
			if data is not None:
				out[rid] = data
		return out, sorted(self._live.get(type_, set()) - set(out))

	def tag_items(self, tag_id):
		"""Items of an item tag in the dump, without the pack's removed and merged items."""
		return [i for i in (self.exported('tags/item_tags.json') or {}).get(tag_id.lstrip('#'), []) if i not in removed_items()]

	def tag_fluids(self, tag_id):
		"""Source fluids of a fluid tag in the dump."""
		found = (self.exported('tags/fluid_tags.json') or {}).get(tag_id.lstrip('#'), [])
		return [f for f in found if 'flowing' not in f]

	def exported(self, relpath):
		"""Parsed kubejs/exported/<relpath>, or None when missing."""
		p = EXPORTED / relpath
		if not p.exists():
			self.warn(f'missing dump kubejs/exported/{relpath}')
			return None
		return json.loads(p.read_text(encoding='utf-8'))


# Row and ingredient builders -------------------------------------------------------------------------------

def item(id_, **extra):
	return {'item': id_, **extra}


def items(ids, **extra):
	return {'items': list(ids), **extra}


def tag(tag_id, **extra):
	return {'tag': tag_id.lstrip('#'), **extra}


def block(id_, **extra):
	return {'block': id_, **extra}


def blocks(ids, **extra):
	return {'blocks': list(ids), **extra}


def nbt_stacks(ids, nbt=None, **extra):
	"""One slot cycling `ids`, every stack with the same item NBT (SNBT; None: the plain item)."""
	return {'stacks': [{'item': i, 'nbt': nbt} if nbt else {'item': i} for i in ids], **extra}


def oxidation_section(dump):
	"""tool_pairs.json `creativeoxidation` (Creative Oxidation's OxidationJeiData): (items, transitions by change),
	or ([], {}) when the member is missing or disabled."""
	ox = (dump or {}).get('creativeoxidation') or {}
	if not ox.get('enabled', True) or not ox.get('items'):
		return [], {}
	by_change = {}
	for t in ox.get('transitions', []):
		by_change.setdefault(t['change'], []).append(t)
	return list(ox['items']), by_change


def oxidation_row(items, t, action, notes, requires=None):
	"""A linked row: every target item in the from-state -> the same item in the to-state. Items of a missing mod
	drop out of the slot on the client, so only Creative Oxidation (plus `requires`) gates the row."""
	return row([nbt_stacks(items, t['from'].get('nbt'))], [nbt_stacks(items, t['to'].get('nbt'))],
			   action=action, notes=notes, linked=True, requires=['creativeoxidation'] + list(requires or []))


def block_tag(tag_id, **extra):
	return {'block_tag': tag_id.lstrip('#'), **extra}


def fluid(id_, amount=1000, **extra):
	return {'fluid': id_, 'amount': amount, **extra}


def fluids(ids, amount=1000, **extra):
	return {'fluids': list(ids), 'amount': amount, **extra}


def used_in(ids, **extra):
	"""An output slot naming the machine the inputs go into (found by its uses, never as a recipe)."""
	return {'items': list(ids), 'use': True, **extra}


def entity(id_, **extra):
	return {'entity': id_, **extra}


def row(inputs, outputs, action=None, notes=None, linked=False, requires=None):
	r = {}
	if requires:
		r['requires'] = sorted(set(requires))
	r['inputs'] = inputs
	if action:
		r['action'] = action
	r['outputs'] = outputs
	if notes:
		r['notes'] = notes
	if linked:
		r['linked'] = True
	return r


def mod_of(id_):
	"""Namespace of an id or tag ('#ns:path' too); 'minecraft' when there is none."""
	s = id_.lstrip('#')
	return s.split(':', 1)[0] if ':' in s else 'minecraft'
