#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Common's plain effect rules: worn armor renewal (effect/GearRules, effects #23), phantoms
# (effect/PhantomRules, mob-and-block-tweaks #14), Steady (effect/SteadyMath, food-tuning #68), effect columns
# (client/EffectColumnWidths, raspberry-pie-publish #52), and the Haste potion ids of effects_potions.json (potions/effects
# #17), held effects that pause while crouching (tool_effects.js, B4), and the
# brewing mixes of potions.js (no clash, every potion made and named; potions/potions #7). Build first: ./gradlew :creativeCommon:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeCommon/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/effect_rules_test/EffectRulesTest.java
java -cp "$T:$CLS" EffectRulesTest
node tools/effect_rules_test/held_effects_test.js
node tools/effect_rules_test/potion_mixes_test.js
python3 - <<'PY'
import json, re, sys
res = 'development/creativeCommon/src/main/resources/'
swaps = json.load(open(res + 'data/creativecommon/swaps/effects_potions.json'))['replaces']
js = open(res + 'kubejs_startup/creativecommon/effects/potions.js').read()
lang = json.load(open(res + 'assets/creativecommon/lang/en_us.json'))
bad = []
rows = dict(re.findall(r'^\t(\w+):\s+\{ effect: (.*)$', js, re.M))
made = {p + n for n, r in rows.items() for p in ('', 'long_', 'strong_') if not p or (p[:-1] + ':') in r}
for p in ('', 'long_', 'strong_'):
	new = p + 'haste'
	if new not in made:
		bad.append(f'potions.js does not make {new}')
	for ns in ('rusticdelight', 'miners_delight'):
		if f'{ns}:{new}' not in swaps.get(f'creativecommon:{new}', []):
			bad.append(f'no swap entry {ns}:{new}')
	for kind in ('potion', 'splash_potion', 'lingering_potion', 'tipped_arrow'):
		if f'item.minecraft.{kind}.effect.{new}' not in lang:
			bad.append(f'no name for {kind} {new}')
olds = [o for v in swaps.values() for o in v]
bad += [f'{o} is listed twice' for o in set(olds) if olds.count(o) > 1]
for f in ('members/miners/src/main/java/com/sammy/minersdelight/registry/MDPotions.java',):
	if re.search(r'potion\("(long_|strong_)?haste"', open('development/creativeDelight/' + f).read()):
		bad.append(f'{f} still registers an old haste potion')
print('\n'.join('FAIL ' + b for b in bad) or 'haste ids: ok')
sys.exit(1 if bad else 0)
PY
