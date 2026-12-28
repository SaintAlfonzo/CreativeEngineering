#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Sets the "current" weight of one pool piece in a scratch server's pool_config.json (run in srv/, server down).

    pool_weight.py POOL ELEMENT WEIGHT

The pack's PoolTuner sets every pool's weights from this file at start, over any mod config."""
import json
import sys

PATH = 'kubejs/generation_scripts/worldgen/pool_config.json'
pool, element, weight = sys.argv[1], sys.argv[2], float(sys.argv[3])
with open(PATH, encoding='utf-8') as f:
	data = json.load(f)
data['pools'][pool]['elements'][element]['current'] = weight
with open(PATH, 'w', encoding='utf-8') as f:
	json.dump(data, f, indent=2)
print(pool, element, weight)
