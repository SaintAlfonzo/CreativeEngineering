# SPDX-License-Identifier: GPL-3.0-only
"""Tabs machine_fuel and reservoirs, and the Botany Pot rows of hoe_shovel and pouring: recipe types whose mod has no JEI
category (jei-coverage #2; feature_writeup/jei_coverage.md 4). Read from the recipe files, only ids in the recipe dump.

Numbers behind the notes, read in the decompiled mods:
- Diesel Generator (IE 9.2.4): burnTime is ticks per bucket; serverconfig dieselGen_output 4096 a tick (default).
- Thermoelectric Generator (IE): each opposite pair of sides makes int(sqrt(temperature difference) / 2) a tick
  (thermoelectric_output 1.0); a fluid counts at its own temperature.
- Garden Cloche (IE): one dose lasts 6000 ticks (garden_cloche.fertilizer).
- Liquid Compressor (PneumaticCraft): air per bucket, and burn_rate multiplies both the air made and the fuel used.
- Matter Cannon (AE2 12.9.12): damage = ceil(weight / 20); breaks blocks of hardness under weight / 9.
- Reservoirs (Immersive Petroleum): one weighted pick among the types allowed in the dimension; sizes in mB.
"""
import math

from .common import block, block_tag, fluid, fluids, item, items, mod_of, row, tag, used_in

IE = 'immersiveengineering'
IP = 'immersivepetroleum'
PNC = 'pneumaticcraft'
GENERATOR_FE = 4096
# Recipes a script makes, so no file holds them: id -> (item, growth modifier). creativedelight hearthandharvest/recipes.js
SCRIPT_FERTILIZER = {'creativedelight:iefertilizer/manure': ('hearthandharvest:manure', 1.25)}
ANY_FLUID = 'Every fluid counts at its own temperature'


def short(n):
	return f'{n / 1e6:.1f} million'.replace('.0 ', ' ') if n >= 1e6 else f'{round(n, -3):,.0f}'


def percent(modifier):
	return f'{round((modifier - 1) * 100)}%'


def known(ctx, type_, scripted=()):
	found, missing = ctx.live_recipes(type_)
	for rid in missing:
		if rid not in scripted:
			ctx.warn(f'{type_}: {rid} has no recipe file, add it to tab_machines.py')
	return found


def generator(ctx):
	found = known(ctx, f'{IE}:generator_fuel')
	tags = {r['fluidTag']: r['burnTime'] for r in found.values()}
	rows = []
	for t, ticks in sorted(tags.items(), key=lambda e: -e[1]):
		# a fluid with a fuel tag of its own is not repeated under the wider tag (sulfuric diesel is also in forge:diesel)
		own = {f for o in tags if o != t and o.startswith(t + '_') for f in ctx.tag_fluids(o)}
		rows.append(row([fluids([f for f in ctx.tag_fluids(t) if f not in own])], [used_in([f'{IE}:diesel_generator'])],
						notes=[f'One bucket runs it for {ticks / 20:g} s: {short(ticks * GENERATOR_FE)} FE'], requires=[IE]))
	return rows


def thermoelectric(ctx):
	rows = []
	out = [used_in([f'{IE}:thermoelectric_generator'], label='Beside the generator')]
	sources = []
	for r in known(ctx, f'{IE}:thermoelectric_source').values():
		slot = block(r['singleBlock']) if 'singleBlock' in r else block_tag(r['blockTag'])
		sources.append((r['tempKelvin'], slot))
	sources += [(300, fluid('minecraft:water', label=ANY_FLUID)), (1300, fluid('minecraft:lava', label=ANY_FLUID))]
	hottest, coldest = max(s[0] for s in sources), min(s[0] for s in sources)
	for kelvin, slot in sorted(sources, key=lambda s: s[0]):
		other = hottest if hottest - kelvin >= kelvin - coldest else coldest
		best = int(math.sqrt(abs(other - kelvin)) / 2)
		rows.append(row([slot], out, notes=[f'Counts as {kelvin} K', f'With {other} K on the opposite side: {best} FE a tick'], requires=[IE]))
	return rows


def cloche(ctx):
	found = known(ctx, f'{IE}:fertilizer', SCRIPT_FERTILIZER)
	pairs = [(r['input']['item'], r['growthModifier']) for r in found.values()] + list(SCRIPT_FERTILIZER.values())
	return [row([items([i for i, m in pairs if m == mod])], [used_in([f'{IE}:cloche'])],
				notes=[f'Crops grow {percent(mod)} faster', 'One lasts 5 minutes'], requires=[IE]) for mod in sorted({m for _, m in pairs})]


def windmill(ctx):
	oceans = {'minecraft:is_ocean': 'ocean biomes'}
	return [row([item(f'{IE}:windmill')], [used_in([f'{IE}:dynamo'])],
				notes=[f'Turns {percent(r["modifier"])} faster in {oceans[r["biomeTag"]]}'], requires=[IE])
			for r in known(ctx, f'{IE}:windmill_biome').values()]


def compressor(ctx):
	rows = []
	machines = [used_in([f'{PNC}:liquid_compressor', f'{PNC}:advanced_liquid_compressor']), used_in([f'{PNC}:kerosene_lamp'], label='Burns it for light')]
	by_value = {}
	for r in known(ctx, f'{PNC}:fuel_quality').values():
		r = r['recipes'][0]['recipe'] if r['type'] == 'forge:conditional' else r
		by_value.setdefault((r['air_per_bucket'], r['burn_rate']), []).extend(ctx.tag_fluids(r['fluid']['tag']))
	for (air, rate), found in sorted(by_value.items(), reverse=True):
		rows.append(row([fluids(found)], machines, notes=[f'{air:,} mL of air a bucket',
														 'Normal speed' if rate == 1 else f'{rate:g} times the normal speed'], requires=[PNC]))
	rows.append(row([fluid('minecraft:lava', label='Any other fluid of 100 \u00b0C or more works too: hotter gives more air')], machines,
					notes=['40,000 mL of air a bucket', '0.25 times the normal speed'], requires=[PNC]))
	return rows


def cannon(ctx):
	rows = []
	for r in sorted(known(ctx, 'ae2:matter_cannon').values(), key=lambda r: -r['weight']):
		ammo = [r['ammo']['item']] if 'item' in r['ammo'] else ctx.tag_items(r['ammo']['tag'])
		damage = math.ceil(r['weight'] / 20)
		rows.append(row([items(ammo)], [used_in(['ae2:matter_cannon'])],
						notes=[f'{damage} damage a shot', f'Breaks blocks up to hardness {r["weight"] / 9:.1f}'], requires=['ae2']))
	return rows


def reservoirs(ctx):
	types = [r for r in known(ctx, f'{IP}:reservoirs').values()]

	def allowed(r, dim):
		d = r['dimensions']
		return (dim in d['list']) != d['isBlacklist']
	places = [('Overworld', 'minecraft:overworld'), ('Nether', 'minecraft:the_nether'), ('End', 'minecraft:the_end')]
	rows = []
	for r in sorted(types, key=lambda r: -r['weight']):
		share = []
		for name, dim in places:
			total = sum(o['weight'] for o in types if allowed(o, dim))
			if allowed(r, dim):
				share.append(f'{name} {round(100 * r["weight"] / total)}%')
		size = f'{r["fluidminimum"] // 1000:,} to {r["fluidcapacity"] // 1000:,} buckets'
		label = f'Then {r["fluidtrace"]} mB a tick forever' if r['fluidtrace'] else 'Then the well is dry'
		rows.append(row([item(f'{IP}:seismic_survey', label='Finds it'), item(f'{IP}:derrick', label='Drills the well')],
						[fluid(r['fluid'], label=label)], action=item(f'{IP}:pumpjack', label='On the finished well'),
						notes=[size, 'Share of fields: ' + ', '.join(share)], requires=[IP]))
	return rows


def pot_ingredient(json):
	found = json if isinstance(json, list) else [json]
	if 'tag' in found[0]:
		return tag(found[0]['tag'])
	return items([i['item'] for i in found])


def botany_pots(ctx):
	"""(tool rows, pouring rows)"""
	tools, pours = [], []
	for _, r in sorted(known(ctx, 'botanypots:pot_interaction').items()):
		drops = [d['item'] for d in r.get('drops', [])]
		held = pot_ingredient(r['held_ingredient'])
		if held.get('items') == ['minecraft:potion']:
			held = item('minecraft:potion', nbt='{Potion:"minecraft:water"}')
		made = row([pot_ingredient(r['soil_ingredient']), tag('botanypots:all_botany_pots', label='As the soil in the pot')],
				   [item(r['soil_output']['item'], label='The new soil in the pot')] + [item(d) for d in drops],
				   action=held, notes=['Right-click the pot'] + (['Uses up what you hold'] if r.get('consume_held') and not drops else []),
				   requires=['botanypots'] + sorted({mod_of(r['soil_output']['item'])} - {'minecraft'}))
		(tools if 'tag' in held else pours).append(made)
	return tools, pours


def build(ctx):
	tools, pours = botany_pots(ctx)
	return {
		'machine_fuel': generator(ctx) + thermoelectric(ctx) + windmill(ctx) + cloche(ctx) + compressor(ctx) + cannon(ctx),
		'reservoirs': reservoirs(ctx),
		'hoe_shovel': tools,
		'pouring': pours,
	}
