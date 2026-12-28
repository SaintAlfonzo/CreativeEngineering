#!/usr/bin/env python3
"""Shields: offline checks for the tier shields and the damage tags they read.

Reads the live [shields] section of config/creativeequipment-common.toml, the code defaults in
Creative Equipment's ShieldTier.java and the damage tag files in Creative Common, then prints:

  1. the effective ladder per tier (what the game uses right now, from the toml)
  2. where the toml differs from the ShieldTier.java defaults (a fresh toml would get the code values)
  3. problems: unknown repair items, bad effect entries, dangling #includes, tiers with no recipe
  4. how every message id in the category tags classifies (first match wins, same order as
     ShieldCategory), listing only ids that sit in more than one of them
  5. with --matrix FILE: what each tier blocks per damage source. FILE is a CSV whose first columns
     (MATRIX_INPUT) describe the sources; the rest is recomputed from the tags, the toml and the code
     defaults with the rules of ShieldBlocking.verdict and ShieldBlockHandler. --write saves FILE.

Static only: tags that come from live DamageSource flags (melee from the attacker, magic/fire flags
on modded sources) are not visible here. Use [damage_tags] logSeenSources in game for those.

    python3 tools/shield_check.py        exit code 1 when section 3 found a problem
    python3 tools/shield_check.py --matrix feature_writeup/investigations_1.4.0/shields_matrix.csv --write
"""
import argparse
import csv
import json
import re
import sys
from pathlib import Path

import toml

INSTANCE = Path(__file__).resolve().parent.parent
TOML = INSTANCE / 'config/creativeequipment-common.toml'
if not TOML.exists():
	TOML = INSTANCE / 'config/creativeengineering-common.toml'
TIER_JAVA = INSTANCE / 'development/creativeEquipment/src/main/java/com/SaintAlfonzo/creativeequipment/shield/ShieldTier.java'
TAG_GLOB = 'development/*/src/main/resources/data/*/damage_tags/*.json'
TAG_NS = 'creativecommon'                                      # DamageTags.NAMESPACE: keys without a namespace
ITEM_DICT = INSTANCE / 'development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js'
RECIPES = [INSTANCE / 'kubejs/data/creativeequipment/kubejs/equipment/shield.js',
		   INSTANCE / 'kubejs/data/creativeequipment/kubejs/equipment/end_gear.js']

GROUPS = ('physical', 'elemental', 'magic')
ELEMENTS = ('fire', 'electric', 'cold', 'chemical')            # ElementalKind declaration order
CATEGORIES = ('explosion', 'fire_physical', 'projectile', 'magic', 'elemental', 'melee')  # ShieldCategory order, OTHER last
ITEM_KEY = {'iron': 'shield'}                                  # item_dict key per tier, else ce_<tier>_shield

problems = []


def code_defaults():
	"""Parse the enum constants in ShieldTier.java (id, durability, repair, phys, elem, magic, ..., kb, effects)."""
	src = TIER_JAVA.read_text()
	out = {}
	pat = re.compile(r'^\s*[A-Z]+\("(\w+)",\s*(\d+),\s*"([^"]*)",\s*(\d+),\s*(new int\[\]\{[^}]*\}|\d+),\s*(\d+),'
					 r'\s*(true|false),\s*Rarity\.\w+,\s*(\d+)(?:,\s*"([^"]*)",\s*"([^"]*)")?', re.M)
	for m in pat.finditer(src):
		tid, dur, rep, phys, elem, magic, _fp, kb, shielder, attacker = m.groups()
		if elem.startswith('new'):
			breakdown = [int(x) for x in re.findall(r'-?\d+', elem)]
			blanket = 0
		else:
			breakdown = [-1] * 4
			blanket = int(elem)
		out[tid] = {
			'durability': int(dur), 'repairItem': rep, 'knockbackThreshold': int(kb),
			'reduction': {'physical': int(phys), 'elemental': blanket, 'magic': int(magic)},
			'elemental_breakdown': dict(zip(ELEMENTS, breakdown)),
			'shielderEffects': shielder or '', 'attackerEffects': attacker or '',
		}
	return out


def effective_reductions(cfg):
	bd = cfg.get('elemental_breakdown', {})
	red = cfg.get('reduction', {})
	if any(bd.get(k, -1) >= 0 for k in ELEMENTS):
		elem = '/'.join(f'{k[:4]} {max(bd.get(k, -1), 0)}' for k in ELEMENTS)
	else:
		elem = f"{red.get('elemental', 0)} (blanket)"
	return red.get('physical', 0), elem, red.get('magic', 0)


def check_effects(tier, field, raw):
	for entry in filter(None, (e.strip() for e in raw.split(','))):
		f = entry.split(';')
		ok = len(f) >= 2 and re.fullmatch(r'[a-z0-9_.-]+:[a-z0-9_/.-]+', f[0].strip()) and f[1].strip().isdigit()
		if ok and len(f) > 3:
			names = set(CATEGORIES) | set(GROUPS) | {'other'}
			ok = all(n.strip() in names for n in f[3].split('|') if n.strip())
		if not ok:
			problems.append(f'[shields.{tier}].{field}: bad entry "{entry}"')


def load_tags():
	"""Tag -> entries over all our jars: 'fire' for creativecommon:fire, 'creativedelight:stoves' for the rest."""
	tags = {}
	for p in sorted(INSTANCE.glob(TAG_GLOB)):
		ns = p.parent.parent.name
		tags[p.stem if ns == TAG_NS else f'{ns}:{p.stem}'] = json.loads(p.read_text()).get('values', [])
	if not all(c in tags for c in CATEGORIES):
		problems.append(f'damage tags: not all category tags found under {TAG_GLOB}')
	return tags


def members(tags, name, seen=None):
	"""Message ids (and globs) in a tag, #includes resolved."""
	seen = seen if seen is not None else set()
	if name in seen:
		return set()
	seen.add(name)
	out = set()
	for v in tags.get(name, []):
		if v.startswith('#'):
			inc = v[1:].removeprefix(TAG_NS + ':')
			if inc not in tags:
				problems.append(f'damage_tags/{name}.json: #include {v} has no file')
				continue
			out |= members(tags, inc, seen)
		else:
			out.add(v)
	return out


# --- section 5: the matrix -------------------------------------------------------------------------------------------

MATRIX_INPUT = ('id', 'variant', 'from', 'flags', 'position', 'effect', 'hit', 'evidence')
FLAG_TAGS = {'A': 'armor_piercing', 'Fi': 'fire', 'Mg': 'magic', 'Ex': 'explosion', 'Pr': 'projectile', 'Me': 'melee',
			 'Iv': 'bypasses_invulnerability'}                 # live DamageSource flags that shields read
GATES = {'burn_tick': 'blocksBurnTicks', 'contact_tick': 'blocksContactTicks', 'freeze_tick': 'blocksFreezeTicks'}
GATE_FROM = {'burn_tick': 'netherite', 'contact_tick': 'diamond', 'freeze_tick': 'echo'}  # ShieldTier#defaultBlocksTicks
NO_POSITION = ('from_above', 'from_below', 'machine_hit')      # blocked by looking up, down or at the machine
CATEGORY_GROUP = {'magic': 'magic', 'elemental': 'elemental'}  # everything else is physical


def lists(ids, mid):
	"""True when a resolved tag names this message id, exactly or by a * glob."""
	return any(re.fullmatch('.*'.join(map(re.escape, i.split('*'))), mid) for i in ids)


def tags_of(mid, flags, resolved, raw):
	"""DamageTagSnapshot#tagsFor: live flags, ids and globs, then includes until nothing changes."""
	out = {FLAG_TAGS[f] for f in flags if f in FLAG_TAGS}
	for name, ids in resolved.items():
		if lists(ids, mid):
			out.add(name)
	while True:
		more = {n for n, vals in raw.items() if n not in out
				and any(v[1:].removeprefix(TAG_NS + ':') in out for v in vals if v.startswith('#'))}
		if not more:
			return out
		out |= more


def classify(tags):
	"""ShieldCategory#classify."""
	if 'explosion' not in tags:
		if 'fire_physical' in tags or 'fire' in tags and tags & {'projectile', 'melee'}:
			return 'fire_physical'
		if 'projectile' in tags and 'chemical' in tags:
			return 'elemental'
	return next((c for c in CATEGORIES if c in tags), 'other')


def percent(cfg, category, element):
	group = CATEGORY_GROUP.get(category, 'physical')
	bd = cfg['elemental_breakdown']
	if category == 'fire_physical':
		pct = (percent(cfg, 'elemental', 'fire') + cfg['reduction']['physical']) / 2
		return int(pct) if pct == int(pct) else pct
	if group == 'elemental' and any(v >= 0 for v in bd.values()):
		return max(bd.get(element, 0), 0)
	return cfg['reduction'][group]


def verdict(row, tags, category, element, gate, cfg, unblockable):
	"""ShieldBlocking#verdict in order: (percent blocked with the shield raised toward the source, why not when 0)."""
	if 'bypasses_invulnerability' in tags:
		return 0, 'void'
	if row['effect'] and row['effect'] in unblockable:
		return 0, 'effect'
	if row['id'] == 'lava' and not row['variant']:
		return 0, 'lava'                                       # touching it; the fan and the Chemthrower are variants
	if gate and not cfg['gates'][gate]:
		return 0, 'gate'
	pct = percent(cfg, category, element)
	if pct <= 0:
		return 0, '0%'
	if gate:
		return pct, ''
	if category not in CATEGORY_GROUP:
		if tags & set(NO_POSITION):
			return pct, ''
		if 'armor_piercing' in tags:
			return 0, 'armor'
		# HitOrigin gives explosions and Immersive Engineering bullets a position
		if row['position'] != 'yes' and category != 'explosion' and not row['id'].startswith('ieRevolver_'):
			return 0, 'no position'
	return pct, ''


def through(hit, pct):
	"""ShieldBlockHandler#onShieldBlock: what is left of a hit; under 1 is rounded down to a full block."""
	left = hit - hit * pct / 100
	return 0 if pct and left < 1 - 1e-6 else round(left, 2)


def matrix(path, write, live, defaults, tags, resolved):
	with open(path, newline='', encoding='utf-8') as f:
		rows = list(csv.DictReader(f))
	tiers = list(defaults)
	unblockable = {e.strip() for e in live['unblockableEffectTicks'].split(',')}
	sets = {}
	for name, source in (('code', defaults), ('shipped', live)):
		for i, t in enumerate(tiers):
			c = source[t]
			sets[name, t] = {'reduction': c['reduction'], 'elemental_breakdown': c['elemental_breakdown'],
							 'gates': {g: live[t].get(key, i >= tiers.index(GATE_FROM[g])) for g, key in GATES.items()}}
	out = []
	for row in rows:
		new = {k: row[k] for k in MATRIX_INPUT}
		got = tags_of(row['id'], row['flags'].split(), resolved, tags)
		category = classify(got)
		element = next((k for k in ELEMENTS if k in got), '') if category == 'elemental' else ''
		gate = '' if 'projectile' in got else next((g for g in GATES if g in got), '')
		new.update(category=category, group=CATEGORY_GROUP.get(category, 'physical'), element=element, gate=gate,
				   armor_piercing='yes' if 'armor_piercing' in got else '', tagged='yes' if any(lists(ids, row['id']) for ids in resolved.values()) else 'no')
		cells = {}
		for (name, t), cfg in sets.items():
			pct, why = verdict(row, got, category, element, gate, cfg, unblockable)
			cells[f'{t}_{name}_blocked'] = pct if pct else why
			cells[f'{t}_{name}_left'] = through(float(row['hit']), pct) if row['hit'] else ''
		for t in tiers:                                        # tier by tier: code (ruled) beside shipped
			for name in ('code', 'shipped'):
				for k in ('blocked', 'left'):
					new[f'{t}_{name}_{k}'] = cells[f'{t}_{name}_{k}']
		out.append(new)
	print(f'\n== 5. Matrix {path}: {len(out)} sources\n')
	print(f"{'id':44} {'category':10} " + ' '.join(f'{t[:6]:>6}' for t in tiers) + '   (code values, % blocked or why not)')
	short = {'no position': 'nopos', 'effect': 'effect', 'armor': 'armor'}
	for r in out:
		cell = [str(r[f'{t}_code_blocked']) for t in tiers]
		print(f"{r['id'][:44]:44} {(r['element'] or r['category']):10} " + ' '.join(f'{short.get(c, c):>6}' for c in cell))
	if write:
		with open(path, 'w', newline='', encoding='utf-8') as f:
			w = csv.DictWriter(f, fieldnames=list(out[0]), lineterminator='\n')
			w.writeheader()
			w.writerows(out)
	return out


def main():
	args = argparse.ArgumentParser(description='Offline checks for the tier shields; see the file header.')
	args.add_argument('--matrix', metavar='CSV', help='compute what each tier blocks for the sources in this CSV')
	args.add_argument('--write', action='store_true', help='save the computed columns back into the --matrix CSV')
	args = args.parse_args()
	live = toml.load(TOML).get('shields')
	if not live:
		print(f'no [shields] section in {TOML} (the jar has not run yet?)')
		return 1
	defaults = code_defaults()
	tiers = list(defaults)  # ladder order as declared
	item_dict = ITEM_DICT.read_text()
	recipe_src = '\n'.join(p.read_text() for p in RECIPES)

	print('== 1. Effective ladder (live toml)\n')
	print(f"global: enabled={live.get('enabled')} wearThreshold={live.get('wearThreshold')} "
		  f"disableCooldownTicks={live.get('disableCooldownTicks')} facing={live.get('facing')}")
	print(f"unblockableEffectTicks={live.get('unblockableEffectTicks', '(not in toml yet: code default)')}\n")
	print(f"{'tier':10} {'dur':>5} {'phys':>4}  {'elemental':32} {'magic':>5} {'kb':>3} {'burn':>4} {'thrn':>4} {'cold':>4}  repair / effects")
	for t in tiers:
		c = live.get(t, {})
		phys, elem, magic = effective_reductions(c)
		wear = c.get('durabilityCost', {})
		extra = '' if all(wear.get(g, 100) == 100 for g in GROUPS) else f' wear={wear}'
		eff = ' '.join(x for x in (c.get('shielderEffects'), c.get('attackerEffects') and '-> ' + c['attackerEffects']) if x)
		burn = c.get('blocksBurnTicks', tiers.index(t) >= tiers.index('netherite'))  # code defaults when not in toml yet
		cold = c.get('blocksFreezeTicks', tiers.index(t) >= tiers.index('echo'))
		thorn = c.get('blocksContactTicks', tiers.index(t) >= tiers.index('diamond'))
		print(f"{t:10} {c.get('durability', '?'):>5} {phys:>4}  {elem:32} {magic:>5} {c.get('knockbackThreshold', '?'):>3} {'yes' if burn else 'no':>4} {'yes' if thorn else 'no':>4} {'yes' if cold else 'no':>4}  "
			  f"{c.get('repairItem', '')} {eff}{extra}")

	print('\n== 2. Toml vs ShieldTier.java defaults\n')
	drift = 0
	for t in tiers:
		c, d = live.get(t, {}), defaults[t]
		for key in ('durability', 'repairItem', 'knockbackThreshold', 'shielderEffects', 'attackerEffects'):
			if c.get(key) != d[key]:
				print(f'{t}.{key}: toml {c.get(key)!r}, code {d[key]!r}'); drift += 1
		for sect in ('reduction', 'elemental_breakdown'):
			for k, v in d[sect].items():
				if c.get(sect, {}).get(k) != v:
					print(f'{t}.{sect}.{k}: toml {c.get(sect, {}).get(k)!r}, code {v!r}'); drift += 1
	print(f'{drift} difference(s)' if drift else 'none')

	for t in tiers:
		c = live.get(t, {})
		rep = c.get('repairItem', '')
		if rep and f"'{rep}'" not in item_dict:
			problems.append(f'[shields.{t}].repairItem {rep} is not in item_dict.js')
		check_effects(t, 'shielderEffects', c.get('shielderEffects', ''))
		check_effects(t, 'attackerEffects', c.get('attackerEffects', ''))
		key = ITEM_KEY.get(t, f'ce_{t}_shield')
		if not re.search(rf'Item\.of\(i\.{key}\b|\[i\.{key},', recipe_src):
			problems.append(f'{t}: no recipe producing i.{key} in shield.js / end_gear.js')

	tags = load_tags()
	resolved = {name: members(tags, name) for name in tags}

	print('\n== 3. Problems\n')
	print('\n'.join(problems) if problems else 'none')

	print('\n== 4. Message ids in more than one category tag (static; first match wins)\n')
	by_id = {}
	for cat in CATEGORIES:
		for mid in resolved.get(cat, ()):
			by_id.setdefault(mid, []).append(cat)
	shared = {m: cats for m, cats in by_id.items() if len(cats) > 1}
	for mid in sorted(shared):
		cats = shared[mid]
		win = cats[0]
		note = ''
		if win == 'elemental':
			kind = next((k for k in ELEMENTS if mid in resolved.get(k, ())), None)
			note = f' ({kind})'
		print(f'{mid:40} {" + ".join(cats):35} -> {win}{note}')
	print(f'\n{len(by_id)} ids across the category tags, {len(shared)} shared')
	if args.matrix:
		matrix(args.matrix, args.write, live, defaults, tags, resolved)
	return 1 if problems else 0


if __name__ == '__main__':
	sys.exit(main())
