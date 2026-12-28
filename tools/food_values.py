#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Food values the startup scripts give, worked out without the game, against the food dump.

Runs every startup script headless (tools/food_values_test/, Rhino from mods/) over the foods of
kubejs/exported/food/foods.json and lists each food whose hunger, saturation modifier, flags or effects differ
afterwards. Before a restart that is the list of changes to come; after a restart and a new /dumpfood it is empty,
which is the one check that the game took every value.

    python3 tools/food_values.py                 list the foods that would change
    python3 tools/food_values.py --csv FILE      the same as a table
    python3 tools/food_values.py --check         exit 1 when any food differs from the scripts (run on a new dump)
    python3 tools/food_values.py --foods FILE    read this foods.json instead of the dump
    python3 tools/food_values.py --write FILE    write the foods.json the next dump should have
    python3 tools/food_values.py --test          self test: fixed values, and that a rerun of the scripts and of
                                                 gen_dish_values.py on their own result changes nothing

Canned foods follow their source food through tools/gen_can_types.py, not through this. A food that a script registers is
missing here until the dump has it.
"""
import argparse
import json
import subprocess
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import assembly_clash  # noqa: E402
import pack_paths  # noqa: E402
import table_io  # noqa: E402

ROOT = pack_paths.INSTANCE
TEST = ROOT / 'tools/food_values_test'
FOODS = ROOT / 'kubejs/exported/food/foods.json'
EFFECTS = ROOT / 'kubejs/exported/mob_effects.json'
FLAGS = (('meat', 'meat'), ('alwaysEat', 'always'), ('fast', 'fast'))


def run(foods, times=1):
	"""(food id -> values after the scripts, messages of the scripts)"""
	rhino = sorted(ROOT.glob('mods/rhino-forge-*.jar'))
	gson = Path.home() / '.local/share/atlauncher/libraries/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar'
	if not rhino or not gson.exists():
		assembly_clash.skip('no Rhino jar in mods/ or no launcher libraries')
	for f in (foods, EFFECTS):
		if not Path(f).exists():
			assembly_clash.skip(f'no {Path(f).name} (run /dumpall in game)')
	startup, _ = assembly_clash.script_files()
	startup = in_order(startup)
	cp = f'{rhino[0]}:{gson}'
	with tempfile.TemporaryDirectory() as tmp:
		subprocess.run(['javac', '-proc:none', '-cp', cp, '-d', tmp, str(assembly_clash.TEST / 'AsmRun.java'),
						str(TEST / 'FoodRun.java')], check=True)
		r = subprocess.run(['java', '-cp', f'{tmp}:{cp}', 'FoodRun', str(ROOT), str(assembly_clash.TEST / 'prelude.js'),
							str(TEST / 'foods.js'), str(foods), str(EFFECTS), str(times), *startup], capture_output=True, text=True)
	if r.returncode:
		sys.exit('FAIL the script runner stopped\n' + r.stderr[-2000:])
	first, _, said = r.stdout.partition('\n')
	number = lambda text: int(float(text)) if float(text) == int(float(text)) else float(text)
	return json.loads(first, parse_float=number), [s for s in said.splitlines() if s]


def in_order(paths):
	"""Creative Common, the pack folder, then the other jars with Creative Delight first (Creative Brewing uses its applier)."""
	def group(p):
		return 0 if '/creativeCommon/' in p else 1 if p.startswith('kubejs/') else 2 if '/creativeDelight/' in p else 3
	return sorted(paths, key=lambda p: (group(p), assembly_clash.priority(ROOT / p), p))


def effects(fx):
	"""Effects as sorted text: 'speed II 30 s', 'hunger 30 s 30 %'"""
	out = []
	for name, seconds, amplifier, chance in fx:
		level = ['', ' II', ' III', ' IV', ' V', ' VI', ' VII', ' VIII', ' IX', ' X'][amplifier] if amplifier < 10 else ' %d' % (amplifier + 1)
		out.append('%s%s %g s%s' % (name.split(':')[1], level, seconds, '' if chance >= 0.999 else ' %d %%' % round(chance * 100)))
	return ', '.join(sorted(out))


def dumped(f):
	"""A foods.json entry in the runner's shape."""
	return dict(n=f['nutrition'], s=f['saturationModifier'], meat=f['meat'], always=f['alwaysEat'], fast=f['fast'],
				fx=[[e['effect'], e['seconds'], e['amplifier'], e['chance']] for e in f['effects']])


def differences(before, after):
	"""rows [id, hunger, new, modifier, new, effects, new, flags]"""
	rows = []
	for fid in sorted(after):
		a, b = before.get(fid), after[fid]
		old = a or dict(n='', s='', meat=False, always=False, fast=False, fx=[])
		flags = ' '.join(('+' if b[k] else '-') + label for label, k in FLAGS if old[k] != b[k])
		if (a is None or a['n'] != b['n'] or abs(a['s'] - b['s']) > 1e-3 or effects(a['fx']) != effects(b['fx']) or flags):
			rows.append([fid, old['n'], b['n'], old['s'] if a is None else round(old['s'], 3), round(b['s'], 3),
						 effects(old['fx']), effects(b['fx']), flags])
	return rows


def patched(data, after):
	"""foods.json with the values after the scripts."""
	have = {f['id']: f for f in data['foods']}
	for fid, v in after.items():
		f = have.get(fid)
		if f is None:
			f = dict(id=fid, mod=fid.split(':')[0], name=fid, remainder=None, tags=[], classes=[], stackSize=64)
			data['foods'].append(f)
		f.update(nutrition=v['n'], saturationModifier=v['s'], meat=v['meat'], alwaysEat=v['always'], fast=v['fast'],
				 effects=[dict(effect=e, seconds=s, amplifier=a, chance=c) for e, s, a, c in v['fx']])
	return data


HEADER = ['item', 'hunger', 'new_hunger', 'modifier', 'new_modifier', 'effects', 'new_effects', 'flags']


def test(foods):
	data = json.loads(Path(foods).read_text(encoding='utf-8'))
	after, said = run(foods)
	bad = []

	def want(fid, n, s, fx, **flags):
		v = after.get(fid)
		if v is None:
			bad.append(f'{fid}: no food')
			return
		got = (v['n'], round(v['s'], 3), effects(v['fx']))
		if got != (n, s, fx) or any(v[k] != x for k, x in flags.items()):
			bad.append(f'{fid}: {got} {[v[k] for k in flags]}, expected {(n, s, fx)} {flags}')

	want('minecraft:golden_apple', 8, 0.3, 'nourishment 30 s, regeneration II 5 s, speed II 30 s', always=True)
	want('minecraft:glistering_melon_slice', 4, 0.3, 'nourishment 30 s, regeneration II 5 s, speed II 30 s', always=True)
	want('goldenfood:enchanted_golden_carrot', 12, 0.6, 'night_vision 120 s, nourishment 60 s, regeneration III 20 s', always=True)
	want('goldenfood:enchanted_golden_cooked_beef', 20, 0.8, 'absorption IV 120 s, nourishment 120 s, resistance IV 60 s', always=True)
	want('immersive_weathering:golden_moss_clump', 2, 0.2, 'jump_boost II 30 s, nourishment 30 s, regeneration II 5 s', always=True)
	want('miners_delight:golden_nutritional_bar', 20, 0.55, 'nourishment 30 s, regeneration II 5 s, speed II 15 s', always=True)
	want('rusticdelight:golden_coffee_beans', 4, 0.2, 'nourishment 30 s, regeneration II 5 s, speed II 15 s', always=True)
	want('roll_delight:golden_roll_slice', 10, 0.5, 'nourishment 30 s, regeneration II 5 s, speed II 15 s', always=True)
	want('hostiledelight:blazingapple', 6, 0.3, 'absorption III 30 s, fire_resistance 180 s')
	want('minecraft:chicken', 2, 0.3, 'hunger 30 s 30 %, poison 5 s 10 %', meat=True)
	want('minecraft:beef', 3, 0.3, 'hunger 30 s 30 %', meat=True)
	want('minecraft:cod', 2, 0.1, '')
	want('upgrade_aquatic:perch', data_of(data, 'upgrade_aquatic:perch')['n'], round(data_of(data, 'upgrade_aquatic:perch')['s'], 3), '')
	want('creativedelight:culture_poultry', 2, 0.3, 'hunger 30 s 30 %, poison 5 s 10 %', meat=True)
	want('creativedelight:culture_salmon', 2, 0.3, '', meat=False)
	want('barbequesdelight:raw_chicken_skewer', 5, 0.3, 'hunger 30 s 30 %, poison 5 s 10 %', meat=True)
	want('minecraft:suspicious_stew', 6, 0.6, '')
	want('hostiledelight:guardiantartar', 5, 0.5, 'regeneration 5 s, water_breathing 30 s')
	want('creativedelight:glowing_calamari_roll', 7, 0.6, 'glowing 30 s, water_breathing 15 s')
	want('vintagedelight:ghost_pepper', 3, 0.2, 'rage_aura 10 s')
	want('fruitsdelight:mango_jello', 1, 0.3, 'comfort 60 s, strength III 20 s')
	want('fruitsdelight:mango_tea', 0, 0, 'strength III 10 s')

	# the scripts on their own result: nothing moves
	with tempfile.TemporaryDirectory() as tmp:
		again = Path(tmp) / 'foods.json'
		again.write_text(json.dumps(patched(data, after)), encoding='utf-8')
		moved = differences(after, run(again)[0])
		bad += ['second run changes ' + ' | '.join(map(str, r)) for r in moved]
		r = subprocess.run([sys.executable, str(ROOT / 'tools/gen_dish_values.py'), '--check', '--foods', str(again)],
						   capture_output=True, text=True)
		if r.returncode:
			bad.append('gen_dish_values.py moves values on a dump that already has them: ' + (r.stdout + r.stderr).strip().splitlines()[-1])
	bad += [s for s in said if s.startswith('ERROR') and 'jei/order.js' not in s]   # needs the game's JEI helper
	for b in bad:
		print('FAIL ' + b)
	print('%d foods after the scripts, %s' % (len(after), '%d failed' % len(bad) if bad else 'all as expected'))
	return 1 if bad else 0


def data_of(data, fid):
	return next(dumped(f) for f in data['foods'] if f['id'] == fid)


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--foods', type=Path, default=FOODS)
	ap.add_argument('--csv', type=Path)
	ap.add_argument('--write', type=Path)
	ap.add_argument('--check', action='store_true')
	ap.add_argument('--test', action='store_true')
	args = ap.parse_args()
	if args.test:
		sys.exit(test(args.foods))
	after, said = run(args.foods)
	data = json.loads(args.foods.read_text(encoding='utf-8'))
	rows = differences({f['id']: dumped(f) for f in data['foods']}, after)
	if args.csv:
		table_io.write(args.csv, HEADER, rows)
	elif args.write:
		args.write.write_text(json.dumps(patched(data, after), indent='\t'), encoding='utf-8')
	else:
		for r in rows:
			print('%-52s %4s -> %-3s %5s -> %-5s [%s] -> [%s] %s' % tuple(r))
	for s in said:
		print('  ' + s)
	print('%d of %d foods differ from the dump' % (len(rows), len(after)))
	sys.exit(1 if args.check and rows else 0)


if __name__ == '__main__':
	main()
