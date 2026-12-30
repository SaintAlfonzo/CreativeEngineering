# SPDX-License-Identifier: GPL-3.0-only
"""Tab rich_soil, the harvest bonus rows: which soil gives how much more of which produce (feature_writeup/crop_yields.md).
Soils and their config keys: Creative Delight's soil_yield.json. Shares: config/creativedelight-common.toml
[crop_drops.soil_yield]. Produce per crop: the crop table in kubejs/data/creativedelight/.../soil_yield.js."""
import json
import re

from .common import ROOT, block, items, removed_items, row

TABLE = ROOT / 'development/creativeDelight/src/main/resources/creativedelight/soil_yield.json'
SCRIPT = ROOT / 'kubejs/data/creativedelight/kubejs/creativedelight/soil_yield.js'
CONFIG = ROOT / 'config/creativedelight-common.toml'
# soil -> the plants that can stand on it: field crops, bushes (and the crops that need no farmland), nether plants
FIELD, OPEN, NETHER = 'field', 'open', 'nether'
STANDS = {
	'farmersdelight:rich_soil_farmland': (FIELD,),
	'farmersdelight:rich_soil': (OPEN,),
	'immersive_weathering:mulch_block': (FIELD, OPEN),
	'nethersdelight:rich_soul_soil': (NETHER,),
	'immersive_weathering:nulch_block': (NETHER,),
}
OPEN_CROPS = {'rice', 'adzuki'}
NETHER_CROPS = {'nether_wart', 'ghost_pepper', 'crimson_fungus_colony', 'warped_fungus_colony'}


def section(name):
	"""{key: raw value} of one section of the config file."""
	body = re.search(r'^\s*\[' + re.escape(name) + r'\]\s*$(.*?)(?=^\s*\[|\Z)', CONFIG.read_text(encoding='utf-8'), re.M | re.S)
	return dict(re.findall(r'^\s*(\w+) = (\S+)', body.group(1), re.M))


def produce():
	"""crop key -> produce ids, from the crop table of the script."""
	import pack_paths
	key_val = pack_paths.parse_item_dict()[1]
	src = SCRIPT.read_text(encoding='utf-8')
	out = {}
	for m in re.finditer(r"\{ key: '(\w+)',(.*?)produce: \[([^\]]*)\]", src, re.S):
		ids = [key_val[k] for k in re.findall(r'\bi\.(\w+)', m.group(3)) if k in key_val]
		out.setdefault(m.group(1), []).extend(i for i in ids if i not in removed_items())
	return out


def build(ctx):
	shares, bushes, crops = (section(f'crop_drops.soil_yield{s}') for s in ('', '.bushes', '.crops'))
	soils = json.loads(TABLE.read_text(encoding='utf-8'))['soils']
	made = produce()
	on = {**crops, **bushes}
	group = {k: NETHER if k in NETHER_CROPS else OPEN if k in bushes or k in OPEN_CROPS else FIELD for k in made}
	rows = []
	for soil, key in soils.items():
		share = float(shares[key])
		if share <= 0:
			continue
		if soil not in STANDS:
			ctx.warn(f'rich_soil: {soil} is not in STANDS')
			continue
		found = list(dict.fromkeys(i for k in made if on.get(k) == 'true' and group[k] in STANDS[soil] for i in made[k]))
		rows.append(row([block(soil, label='Under the plant')], [items(found, use=True, label='Grown on this soil')],
						notes=[f'{round(share * 100)}% more produce from a ripe plant, on average'], requires=['creativedelight', soil.split(':')[0]]))
	return {'rich_soil': rows}
