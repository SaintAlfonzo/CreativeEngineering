#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1129pf: writes jei_pass.qb, the client batch for one CQ-PF-04 / CQ-PF-01 pass (release jars, then the perf hold
jars) on the throwaway Workspace copy. The same batch runs on both passes; compare_pass.py diffs the READ lines.

    python3 gen_jei_pass.py      -> jei_pass.qb next to this file

Sample: every item whose id names a sapling, seed, fungus, propagule, lily pad, pie, plate, feast or cake, every
Display Delight placed-food source item, and every 25th id of the item dump (deterministic), plain and advanced (F3+H).
"""
import json
import os
import re

INST = os.path.abspath(os.path.join(os.path.dirname(__file__), '../../../..'))
EXP = os.path.join(INST, 'kubejs/exported')
HERE = os.path.dirname(os.path.abspath(__file__))

ids = []
d = os.path.join(EXP, 'items_by_mod')
for f in sorted(x for x in os.listdir(d) if x.endswith(".json")):
	try:
		ids += json.load(open(os.path.join(d, f))).get("items", [])
	except ValueError:
		pass
ids = sorted(set(ids))
pick = [i for i in ids if re.search(r'sapling|seed|fungus|propagule|lily_pad|_pie$|plate|feast|cake', i)]
pl = json.load(open(os.path.join(EXP, 'food/placeable.json'))).get('displayDelight', {}).get('placed', {})
pick += [i for i in pl if i in set(ids)]
pick += ids[::25]
skip = set(open(os.path.join(HERE, 'unregistered.txt')).read().split())  # prefilter.qb: CMD item replace -> 0
pick = sorted(set(pick) - skip)

SHOTS = ['minecraft:oak_sapling', 'minecraft:wheat_seeds', 'minecraft:crimson_fungus', 'minecraft:lily_pad',
		 'farmersdelight:apple_pie', 'minecraft:cooked_beef']
out = ['@@section 1',
	   '@@title r1129pf JEI pass: tooltip readback, six tooltip shots (CQ-PF-04), on the Workspace copy',
	   '@@date 2026-11-29',
	   '@@table',
	   '## CQ-PF-04 | Tooltip lines of %d items, plain and advanced; six tooltip shots' % len(pick),
	   '@group client SP',
	   '@commands tooltip_text per item, then F3+H; shots of six tooltips',
	   '@pass READ lines identical between the release pass and the hold pass (compare_pass.py)',
	   '@fails a diff names the item and the line',
	   ]
for k in range(0, len(pick), 100):
	out.append('do ' + json.dumps([{'tooltip_text': i} for i in pick[k:k + 100]]))
for k in range(0, len(pick), 100):
	out.append('do ' + json.dumps([{'tooltip_text': i, 'advanced': True} for i in pick[k:k + 100]]))
for s in SHOTS:
	out.append('do ' + json.dumps({'tooltip': s}))
	out.append('shot ' + s.split(':')[1])
out.append('look the six tooltip shots look the same on both passes (plantable line dark green, placeable lines gray)')
open(os.path.join(HERE, 'jei_pass.qb'), 'w').write('\n'.join(out) + '\n')
print(len(pick), 'items')
