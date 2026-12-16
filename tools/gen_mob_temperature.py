#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Mob temperature table (plan_cold_sweat.md 2.8, rows temperature #9, #21 to #25; ruling EX-14).

Writes feature_writeup/cold_sweat/mob_temperature.csv: one row per mob that spawns in the pack (kubejs/exported/spawns.json)
plus the vanilla mobs the rulings name. Columns:
  entity   entity type id
  kind     how it reacts (Creative Atmosphere temperature/MobRules.Kind): animal, water, villager, skeleton, zombie, fire,
           heat, flesh, slime, magma_cube, creeper, bug, generic, immune
  range    where it is comfortable, as a level shift: cold (-1), temperate (0), warm (+1), hot (+2), none (immune)
  size     small or large (animals only); depth: spawns acclimated to its depth reading (CS-144)
  basis    "ruling" (plan 2.8 names it) or "spawn" (EX-14: range from where it spawns)
  spawns   share of its spawn weight by climate (cold / temperate / warm / nether / end)
  note

The Creative Atmosphere jar ships this file (build.gradle copies it to creativeatmosphere/mob_temperature.csv); the
[temperature.mobs] overrides config list changes single rows on a server. Edit RULED / SMALL below and rerun, or edit
the CSV by hand for review (a rerun overwrites hand edits).
"""
import csv
import json
import os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
SPAWNS = os.path.join(ROOT, 'kubejs/exported/spawns.json')
SEASONS = os.path.join(ROOT, 'kubejs/generation_scripts/worldgen/season_types.json')
OUT = os.path.join(ROOT, 'feature_writeup/cold_sweat/mob_temperature.csv')

# kind, range ('' = from spawns), note
RULED = {
	# immune (2.8): endermen and End mobs, phantoms, golems and constructs, bosses
	'minecraft:enderman': ('immune', 'none', 'End mob'),
	'minecraft:endermite': ('immune', 'none', 'End mob'),
	'minecraft:shulker': ('immune', 'none', 'End mob'),
	'minecraft:ender_dragon': ('immune', 'none', 'boss'),
	'minecraft:wither': ('immune', 'none', 'boss'),
	'minecraft:warden': ('immune', 'none', 'boss (reading)'),
	'minecraft:elder_guardian': ('immune', 'none', 'boss (reading)'),
	'minecraft:phantom': ('immune', 'none', ''),
	'minecraft:iron_golem': ('immune', 'none', 'golem'),
	'minecraft:snow_golem': ('frozen', 'temperate', 'golem; frozen kind (CS-74); melts by vanilla rules'),
	'minecraft:vex': ('immune', 'none', 'spirit (reading)'),
	'minecraft:allay': ('immune', 'none', 'spirit (reading)'),
	'minecraft:giant': ('immune', 'none', 'unused boss-size zombie (reading)'),
	'alexsmobs:endergrade': ('immune', 'none', 'End mob'),
	'alexsmobs:enderiophage': ('immune', 'none', 'End mob'),
	'alexsmobs:cosmaw': ('immune', 'none', 'End mob'),
	'alexsmobs:cosmic_cod': ('immune', 'none', 'End mob'),
	'alexsmobs:void_worm': ('immune', 'none', 'End boss'),
	'alexsmobs:mimicube': ('immune', 'none', 'End mob'),
	'alexsmobs:spectre': ('immune', 'none', 'End mob'),
	'canned_goods:canned_golem': ('immune', 'none', 'construct'),
	'quark:stoneling': ('immune', 'none', 'construct (reading)'),
	'create_confectionery:little_gingerbread_man': ('immune', 'none', 'construct (reading)'),
	'mca:grim_reaper': ('immune', 'none', 'boss'),
	# villagers, pillagers, witches (#22)
	'minecraft:villager': ('villager', 'temperate', 'acclimated and dressed for the village biome (EX-10)'),
	'minecraft:wandering_trader': ('villager', 'temperate', ''),
	'minecraft:pillager': ('villager', 'temperate', ''),
	'minecraft:vindicator': ('villager', 'temperate', 'pillager kin (reading)'),
	'minecraft:evoker': ('villager', 'temperate', 'pillager kin (reading)'),
	'minecraft:illusioner': ('villager', 'temperate', 'pillager kin (reading)'),
	'minecraft:witch': ('villager', 'temperate', ''),
	'mca:male_villager': ('villager', 'temperate', 'MCA draws the armor'),
	'mca:female_villager': ('villager', 'temperate', 'MCA draws the armor'),
	'supplementaries:red_merchant': ('villager', 'temperate', 'trader (reading)'),
	'vinery:wandering_winemaker': ('villager', 'temperate', 'trader (reading)'),
	'immersiveengineering:bulwark': ('villager', 'temperate', 'illager (reading)'),
	'immersiveengineering:commando': ('villager', 'temperate', 'illager (reading)'),
	'immersiveengineering:fusilier': ('villager', 'temperate', 'illager (reading)'),
	'takesapillage:archer': ('villager', 'temperate', 'illager (reading)'),
	'takesapillage:legioner': ('villager', 'temperate', 'illager (reading)'),
	'takesapillage:skirmisher': ('villager', 'temperate', 'illager (reading)'),
	'campsite_structures:camper': ('villager', 'temperate', 'human (reading)'),
	# undead (#21)
	'minecraft:skeleton': ('skeleton', 'temperate', 'turns into a stray'),
	'quark:forgotten': ('skeleton', 'temperate', 'no conversion'),
	'minecraft:zombie': ('zombie', 'temperate', 'turns Frostbitten or husk'),
	'minecraft:zombie_villager': ('zombie', 'temperate', 'no conversion'),
	'mca:male_zombie_villager': ('zombie', 'temperate', 'no conversion'),
	'mca:female_zombie_villager': ('zombie', 'temperate', 'no conversion'),
	'minecraft:stray': ('frozen', 'temperate', 'cold skeleton; frozen kind (CS-74)'),
	'minecraft:husk': ('generic', 'warm', 'desert zombie (reading)'),
	'frostbittenbackport:frostbitten': ('frozen', 'temperate', 'Frostbitten Backport: 26.4 Frostbite; frozen kind (CS-74)'),
	'frostbittenbackport:parched': ('generic', 'warm', 'Frostbitten Backport: 26.4 Parched, desert skeleton; hot skeletons turn into it (CS-120)'),
	# Nether (#23): fire and heat families
	'minecraft:blaze': ('fire', 'hot', ''),
	'minecraft:strider': ('fire', 'hot', ''),
	'minecraft:ghast': ('fire', 'hot', ''),
	'minecraft:wither_skeleton': ('fire', 'hot', ''),
	'alexsmobs:bone_serpent': ('fire', 'hot', ''),
	'quark:foxhound': ('fire', 'hot', ''),
	'alexsmobs:laviathan': ('fire', 'hot', ''),
	'alexsmobs:stradpole': ('fire', 'hot', 'young strider (reading)'),
	'create_dd:seething_ablaze': ('fire', 'hot', 'blaze kin (reading)'),
	'create_dd:inert_blazeling': ('fire', 'hot', 'blaze kin (reading)'),
	'minecraft:piglin': ('heat', 'hot', ''),
	'minecraft:piglin_brute': ('heat', 'hot', ''),
	'minecraft:zombified_piglin': ('heat', 'hot', 'piglin (reading)'),
	'minecraft:hoglin': ('heat', 'hot', ''),
	'minecraft:zoglin': ('heat', 'hot', 'hoglin (reading)'),
	'alexsmobs:warped_toad': ('heat', 'hot', ''),
	'alexsmobs:crimson_mosquito': ('heat', 'hot', ''),
	'alexsmobs:warped_mosco': ('heat', 'hot', 'mosquito kin (reading)'),
	'alexsmobs:straddler': ('heat', 'hot', ''),
	'alexsmobs:dropbear': ('heat', 'hot', ''),
	'alexsmobs:soul_vulture': ('heat', 'hot', 'Nether mob (reading)'),
	# slimes, magma cubes, creepers (#24, #25)
	'minecraft:slime': ('slime', 'temperate', ''),
	'minecraft:magma_cube': ('magma_cube', 'hot', ''),
	'minecraft:creeper': ('creeper', 'temperate', 'knockback 0.25x to 3x'),
	# bugs (#25)
	# warm bugs (CS-144, CS-185; feature_writeup/cold_sweat/bug_mob_list.csv); the firefly is pinned (temperature #116)
	'minecraft:spider': ('bug', 'warm', 'warm bug (CS-185)'),
	'minecraft:cave_spider': ('bug', 'warm', 'warm bug (CS-185)'),
	'minecraft:silverfish': ('bug', 'warm', 'warm bug (CS-185)'),
	'minecraft:bee': ('bug', 'warm', 'also a small animal in 2.8; bug rules apply (CS-74); warm bug (CS-185)'),
	'alexsmobs:cockroach': ('bug', 'warm', 'warm bug (CS-185)'),
	'alexsmobs:fly': ('bug', 'warm', 'warm bug (CS-185)'),
	'alexsmobs:tarantula_hawk': ('bug', 'warm', 'wasp (reading); warm bug (CS-185)'),
	'alexsmobs:leafcutter_ant': ('bug', 'warm', 'ant (reading); warm bug (CS-185)'),
	'neapolitan:plantain_spider': ('bug', 'warm', 'spider; warm bug (CS-185)'),
	'supplementaries:firefly': ('bug', 'warm', 'warm bug for now (CS-185); no such entity in Supplementaries 2.4.20; row temperature #116'),
	# cave centipede (CS-144, CS-185): exempt, temperate, spawns acclimated to its depth (size "depth")
	'alexsmobs:centipede_head': ('bug', 'temperate', 'cave centipede: acclimated to its depth (CS-144)'),
	'alexsmobs:centipede_body': ('bug', 'temperate', 'cave centipede part: acclimated to its depth (CS-144)'),
	'alexsmobs:centipede_tail': ('bug', 'temperate', 'cave centipede part: acclimated to its depth (CS-144)'),
	# water mobs that are not WaterAnimal
	'minecraft:axolotl': ('water', '', ''),
	'minecraft:turtle': ('water', '', ''),
	'minecraft:dolphin': ('water', '', ''),
	'alexsmobs:cachalot_whale': ('water', '', ''),
	'alexsmobs:orca': ('water', '', ''),
	'alexsmobs:mantis_shrimp': ('water', '', ''),
	'alexsmobs:mimic_octopus': ('water', '', ''),
	'alexsmobs:terrapin': ('water', '', ''),
	'alexsmobs:crocodile': ('animal', '', 'large; lives on land and in water'),
	'minecraft:drowned': ('water', 'temperate', 'feels the water it walks in (reading)'),
	'minecraft:guardian': ('water', 'warm', 'ocean monuments are warm-sea structures (reading)'),
	'cozys-improved-cats:improved_cat': ('animal', 'temperate', 'village cat'),
}
for e in ('biomancy:flesh_blob', 'biomancy:hungry_flesh_blob', 'biomancy:legacy_flesh_blob', 'biomancy:primordial_flesh_blob',
		  'biomancy:primordial_hungry_flesh_blob', 'flesh_that_hates:big_scp_6106', 'flesh_that_hates:infected_pillager',
		  'flesh_that_hates:scp_6101', 'flesh_that_hates:scp_61010', 'flesh_that_hates:scp_61011', 'flesh_that_hates:scp_6102',
		  'flesh_that_hates:scp_6103', 'flesh_that_hates:scp_6105', 'flesh_that_hates:scp_6107', 'flesh_that_hates:scp_6108',
		  'flesh_that_hates:scp_6109', 'flesh_that_hates:small_scp_6106'):
	RULED[e] = ('flesh', 'warm', 'flesh mob')

# small animals (2.8: chicken, rabbit, fox, bees; pets follow their size). Others are large.
# spawn acclimated to their depth reading (size column "depth", MobRules.Profile#depthAcclimated)
DEPTH = {'alexsmobs:centipede_head', 'alexsmobs:centipede_body', 'alexsmobs:centipede_tail'}

SMALL = {
	'minecraft:chicken', 'minecraft:rabbit', 'minecraft:fox', 'minecraft:cat', 'minecraft:ocelot', 'minecraft:parrot',
	'minecraft:frog', 'minecraft:tadpole', 'minecraft:bat', 'minecraft:wolf',
	'alexsmobs:bald_eagle', 'alexsmobs:banana_slug', 'alexsmobs:blue_jay', 'alexsmobs:capuchin_monkey', 'alexsmobs:crow',
	'alexsmobs:flutter', 'alexsmobs:hummingbird', 'alexsmobs:jerboa', 'alexsmobs:mudskipper', 'alexsmobs:platypus',
	'alexsmobs:potoo', 'alexsmobs:rain_frog', 'alexsmobs:rattlesnake', 'alexsmobs:roadrunner', 'alexsmobs:seagull',
	'alexsmobs:skunk', 'alexsmobs:sugar_glider', 'alexsmobs:sunbird', 'alexsmobs:tasmanian_devil', 'alexsmobs:toucan',
	'alexsmobs:raccoon', 'alexsmobs:gelada_monkey', 'alexsmobs:maned_wolf', 'alexsmobs:mungus', 'alexsmobs:shoebill',
	'quark:crab', 'quark:shiba', 'untitledduckmod:duck', 'untitledduckmod:goose', 'hearthandharvest:crow',
	'upgrade_aquatic:goose', 'cozys-improved-cats:improved_cat', 'alexsmobs:bunfungus',
}

# a range other than temperate needs this share of the spawn weight
MAJORITY = 0.6

COLD = {'frozen', 'cold', 'permanent_winter'}
WARM = {'arid', 'dry', 'tropical', 'permanent_summer'}


def main():
	spawns = json.load(open(SPAWNS))
	seasons = json.load(open(SEASONS))
	climate = {}
	for k, ids in seasons.items():
		if k.startswith('_') or not isinstance(ids, list):
			continue
		for b in ids:
			if k in COLD:
				climate[b] = 'cold'
			elif k in WARM:
				climate[b] = 'warm'
	weights = {}
	for b, v in spawns['biomes'].items():
		dims = v.get('dimensions') or []
		if 'minecraft:the_nether' in dims:
			c = 'nether'
		elif 'minecraft:the_end' in dims:
			c = 'end'
		elif 'minecraft:overworld' in dims:
			c = climate.get(b, 'temperate')
		else:
			continue
		for lst in (v.get('spawners') or {}).values():
			for s in lst:
				w = weights.setdefault(s['type'], {})
				w[c] = w.get(c, 0) + max(1, s.get('weight', 1))
	ents = dict(spawns['entities'])
	for e in RULED:
		ents.setdefault(e, {})
	rows = []
	for e in sorted(ents):
		v = ents[e]
		sup = [s.rsplit('.', 1)[-1] for s in v.get('superclasses', [])]
		cat = v.get('category', '')
		w = weights.get(e, {})
		tot = sum(w.values())
		shares = ' / '.join('%s %d%%' % (c, round(100 * w[c] / tot)) for c in sorted(w, key=lambda c: -w[c])) if tot else ''
		if e in RULED:
			kind, rng, note = RULED[e]
			basis = 'ruling'
		else:
			note = ''
			basis = 'spawn'
			if cat in ('water_creature', 'water_ambient') or 'WaterAnimal' in sup:
				kind = 'water'
			elif 'Animal' in sup or 'AbstractHorse' in sup or 'AgeableMob' in sup:
				kind = 'animal'
			elif cat in ('misc',) or not sup:
				continue
			else:
				kind = 'generic'
			rng = ''
		if not rng:
			if tot == 0:
				rng = 'temperate'
				note = (note + '; ' if note else '') + 'no natural spawns: temperate'
			elif w.get('end', 0) * 2 >= tot:
				rng = 'none'
				kind = 'immune'
				note = (note + '; ' if note else '') + 'End mob'
			elif w.get('nether', 0) * 2 >= tot:
				rng = 'hot'
			elif w.get('cold', 0) >= MAJORITY * tot:
				rng = 'cold'
			elif w.get('warm', 0) >= MAJORITY * tot:
				rng = 'warm'
			else:
				rng = 'temperate'
		size = ''
		if kind == 'animal':
			size = 'small' if e in SMALL else 'large'
		elif e in DEPTH:
			size = 'depth'
		rows.append([e, kind, rng, size, basis, shares, note])
	os.makedirs(os.path.dirname(OUT), exist_ok=True)
	with open(OUT, 'w', newline='', encoding='utf-8') as f:
		wr = csv.writer(f, lineterminator='\n')
		wr.writerow(['entity', 'kind', 'range', 'size', 'basis', 'spawns', 'note'])
		wr.writerows(rows)
	print('wrote %s (%d mobs)' % (os.path.relpath(OUT, ROOT), len(rows)))


if __name__ == '__main__':
	main()
