#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes the cat morning gift tables and their biome tags into the pack's data.

    python3 tools/gen_cat_gifts.py [--check]

Item list: feature_writeup/cat_gifts/candidates.csv (approved, audit.md section 6) and the rows of proposed_gifts.csv with
status proposed. This file adds what the lists leave open: which biomes a family name means (FAMILIES, every overworld biome
of kubejs/exported/spawns.json is in one, audit.md G4) and which families an item rolls in (GROUPS). A biome's signature
items weigh SIGNATURE times their listed weight, so they outweigh the general finds (G6).

Output, under kubejs/data:
    minecraft/loot_tables/gameplay/cat_morning_gift.json     the gift roll (overrides vanilla's)
    creativecompat/loot_tables/gameplay/cat_gift_fish.json   fish of the cat's water, Fish Bones beside it 40 % (G2, G3)
    creativecompat/loot_tables/gameplay/cat_gift_witch.json  half of a Witchling cat's gifts (G8)
    creativecompat/tags/worldgen/biome/cat_gift/*.json       biome families and fish waters
"""
import csv
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / 'kubejs/data'
LISTS = ROOT / 'feature_writeup/cat_gifts'
SIGNATURE = 5
FISH_WEIGHT = 60
T = 'terralith:'


def ids(text, prefix='minecraft:'):
    return [w if ':' in w else prefix + w for w in text.split()]


# A biome may be in several families. Terralith names after the |.
FAMILY_TEXT = {
    'mushroom': 'mushroom_fields | mirage_isles cave/fungal_caves',
    'volcanic': '| volcanic_crater volcanic_peaks caldera basalt_cliffs ashen_savanna yellowstone cave/mantle_caves cave/thermal_caves',
    'desert': 'desert | ancient_sands desert_canyon desert_oasis desert_spires gravel_desert lush_desert red_oasis sandstone_valley cave/desert_caves',
    'badlands': 'badlands eroded_badlands wooded_badlands | bryce_canyon painted_mountains savanna_badlands snowy_badlands warped_mesa white_mesa',
    'savanna': 'savanna savanna_plateau windswept_savanna | arid_highlands ashen_savanna brushland fractured_savanna hot_shrubland savanna_badlands savanna_slopes shrubland',
    'jungle': 'jungle bamboo_jungle sparse_jungle | tropical_jungle rocky_jungle jungle_mountains amethyst_rainforest cave/underground_jungle',
    'forest': 'forest birch_forest dark_forest flower_forest old_growth_birch_forest windswept_forest | birch_taiga cloud_forest lavender_forest '
              'lush_valley moonlight_grove moonlight_valley sakura_grove skylands_autumn skylands_summer temperate_highlands yosemite_lowlands',
    'taiga': 'taiga old_growth_pine_taiga old_growth_spruce_taiga snowy_taiga grove | alpine_grove birch_taiga forested_highlands shield '
             'shield_clearing siberian_grove siberian_taiga snowy_maple_forest snowy_shield wintry_forest yosemite_lowlands',
    'snowy': 'snowy_plains ice_spikes snowy_slopes snowy_taiga snowy_beach grove frozen_peaks frozen_river frozen_ocean deep_frozen_ocean | '
             'alpha_islands_winter frozen_cliffs glacial_chasm ice_marsh siberian_grove skylands_winter snowy_badlands snowy_maple_forest '
             'snowy_shield wintry_forest wintry_lowlands cave/frostfire_caves cave/ice_caves',
    'mountain': 'stony_peaks jagged_peaks frozen_peaks windswept_hills windswept_gravelly_hills windswept_forest | emerald_peaks '
                'granite_cliffs haze_mountain mountain_steppe painted_mountains rocky_mountains scarlet_mountains stony_spires white_cliffs '
                'windswept_spires yosemite_cliffs basalt_cliffs frozen_cliffs jungle_mountains rocky_jungle',
    'swamp': 'swamp mangrove_swamp | orchid_swamp ice_marsh',
    'river': 'river frozen_river | warm_river desert_oasis red_oasis',
    'beach': 'beach snowy_beach stony_shore | gravel_beach alpha_islands alpha_islands_winter',
    'ocean': 'ocean deep_ocean cold_ocean deep_cold_ocean lukewarm_ocean deep_lukewarm_ocean warm_ocean deep_warm_ocean frozen_ocean deep_frozen_ocean |',
    'plains': 'plains sunflower_plains meadow | alpine_highlands cold_shrubland highlands mountain_steppe rocky_shrubland shrubland steppe '
              'valley_clearing skylands skylands_spring lush_valley temperate_highlands shield_clearing alpha_islands',
    'flower': 'flower_forest meadow sunflower_plains | blooming_plateau blooming_valley lavender_forest lavender_valley lush_valley '
              'sakura_grove sakura_valley skylands_spring',
    'sunflower': 'sunflower_plains | blooming_plateau',
    'sakura': '| sakura_grove sakura_valley',
    'lush_cave': 'lush_caves | cave/underground_jungle',
    'dripstone': 'dripstone_caves stony_peaks | cave/andesite_caves cave/diorite_caves cave/granite_caves cave/tuff_caves cave/crystal_caves cave/deep_caves',
    'amethyst': 'dripstone_caves | amethyst_canyon amethyst_rainforest cave/crystal_caves',
    'deep_dark': 'deep_dark |',
    'infested': '| cave/infested_caves',
}
# the dump's placeholder, Nether and End biomes; the Nether has its own entry below, the End only general finds
NOT_OVERWORLD = ('ae2:', 'biomesoplenty:', 'blueprint:', 'nullscape:', 'minecraft:end_', 'minecraft:the_', 'minecraft:small_end',
                 'minecraft:nether_wastes', 'minecraft:crimson_forest', 'minecraft:warped_forest', 'minecraft:soul_sand_valley',
                 'minecraft:basalt_deltas')
EXTRA = {'quark:glimmering_weald': 'mushroom'}

# candidates.csv id -> families; 'any' general find, 'underground' a bed deep below ground, 'fish:X' a fish water, 'nether'
GROUPS = {}
for line in '''
minecraft:brown_mushroom mushroom|minecraft:red_mushroom mushroom|alexsmobs:mungal_spores mushroom
fungidelight:morel_mushroom mushroom|fungidelight:inky_cap_mushroom mushroom
minecraft:spore_blossom lush_cave|minecraft:glow_berries lush_cave|minecraft:charcoal volcanic
minecraft:stick volcanic forest taiga jungle|minecraft:dead_bush desert badlands volcanic|minecraft:coal volcanic mountain
minecraft:flint beach desert mountain|minecraft:gunpowder volcanic desert|minecraft:basalt volcanic
alexsmobs:cockroach_ootheca infested volcanic underground|minecraft:bamboo jungle|minecraft:cocoa_beans jungle
minecraft:vine jungle swamp|alexsmobs:banana jungle|alexsmobs:acacia_blossom savanna|minecraft:melon_seeds jungle
minecraft:spruce_sapling taiga|minecraft:fern taiga|minecraft:snowball snowy|immersive_weathering:icicle snowy
minecraft:cactus desert badlands|minecraft:clay_ball swamp river lush_cave|minecraft:lily_pad swamp|minecraft:slime_ball swamp
minecraft:kelp ocean beach|minecraft:sea_pickle ocean beach|minecraft:nautilus_shell ocean beach|quark:crab_shell beach
twigs:bronzed_seashell beach ocean|twigs:opaline_seashell beach|twigs:roseate_seashell beach|twigs:tangerine_seashell beach
twigs:pebble any|twigs:twig forest|twigs:silt_ball river swamp beach|upgrade_aquatic:driftwood beach river
upgrade_aquatic:mulberry river swamp|minecraft:prismarine_shard ocean|minecraft:prismarine_crystals ocean
minecraft:ink_sac ocean river swamp|minecraft:scute beach|alexsmobs:crocodile_scute swamp|alexsmobs:moose_antler snowy
alexsmobs:gazelle_horn savanna|alexsmobs:froststalker_horn snowy|alexsmobs:ambergris ocean beach|alexsmobs:komodo_spit jungle
alexsmobs:rocky_shell mountain|minecraft:amethyst_shard amethyst|minecraft:pointed_dripstone dripstone
minecraft:echo_shard deep_dark|minecraft:sculk deep_dark|minecraft:sunflower sunflower|minecraft:cornflower flower plains
minecraft:azure_bluet flower plains|minecraft:oxeye_daisy flower plains|minecraft:allium flower|minecraft:poppy plains forest
minecraft:dandelion plains forest|minecraft:lilac flower forest|minecraft:peony flower forest
immersive_weathering:azalea_flowers lush_cave sakura|immersive_weathering:moss_clump lush_cave swamp jungle
hearthandharvest:blue_mum flower|hearthandharvest:sunflower_seeds plains|minecraft:wheat_seeds plains savanna
minecraft:beetroot_seeds plains|minecraft:dried_kelp beach ocean|minecraft:bone any|minecraft:bone_meal any|minecraft:leather any
minecraft:egg any|untitledduckmod:duck_egg river swamp beach|alexsmobs:emu_egg savanna badlands|minecraft:name_tag any
minecraft:lead any|minecraft:book any|minecraft:gold_nugget any|minecraft:iron_nugget any|create:copper_nugget any
create:zinc_nugget any|create:brass_nugget any|create:experience_nugget any|minecraft:raw_copper mountain underground
minecraft:raw_iron mountain underground|salt:salt beach desert ocean|salt:raw_rock_salt underground|alexsmobs:shark_tooth beach ocean
alexsmobs:cachalot_whale_tooth ocean|alexsmobs:fish_bones bones|minecraft:honeycomb flower forest|minecraft:cobweb underground infested
alexsmobs:centipede_leg underground|minecraft:sugar_cane brewing|minecraft:glow_lichen brewing|minecraft:crimson_fungus nether
minecraft:warped_fungus nether|minecraft:soul_sand nether|minecraft:poisonous_potato brewing
oceanic_delight:shrimp fish|oceanic_delight:squid_tentacles fish|oceanic_delight:salmon_eggs fish|miners_delight:squid fish
alexsmobs:lost_tentacle fish|farmersrespite:rose_hips forest taiga|farmersrespite:green_tea_leaves forest taiga jungle
farmersrespite:coffee_berries jungle savanna
'''.replace('\n', '|').split('|'):
    if line.strip():
        item, *groups = line.split()
        GROUPS[item] = groups
# brewing finds also roll in their own biomes
ALSO = {'minecraft:sugar_cane': ['swamp', 'river', 'beach', 'jungle'], 'minecraft:glow_lichen': ['lush_cave', 'underground'],
        'minecraft:poisonous_potato': ['plains']}

# waters of the fish the candidate list adds; the other fish have real biome lists in proposed_gifts.csv
OCEANS = ids('ocean deep_ocean cold_ocean deep_cold_ocean lukewarm_ocean deep_lukewarm_ocean')
WATERS = {
    'oceanic_delight:shrimp': ids('warm_ocean deep_warm_ocean mangrove_swamp'),
    'oceanic_delight:squid_tentacles': OCEANS + ids('river swamp'),
    'oceanic_delight:salmon_eggs': ids('river frozen_river cold_ocean deep_cold_ocean'),
    'miners_delight:squid': ids('lush_caves dripstone_caves deep_dark') + [T + 'cave/underground_jungle', T + 'cave/deep_caves'],
    'alexsmobs:lost_tentacle': ids('deep_ocean deep_cold_ocean deep_frozen_ocean deep_lukewarm_ocean'),
}
# shore waters: these live where the biome lists say beach, so the sea off it counts
SHORE = {'alexsmobs:lobster_tail', 'quark:crab_leg'}
# ponds and lakes in any other biome
POND = {'upgrade_aquatic:perch', 'alexsmobs:raw_catfish'}

# a Witchling's brewing half: the general brewing list, and what its old five-minute gifts held that brews
WITCH = [('minecraft:spider_eye', 10), ('minecraft:sugar', 10), ('minecraft:redstone', 8), ('minecraft:glowstone_dust', 6),
         ('minecraft:sugar_cane', 6), ('minecraft:rabbit_foot', 4), ('minecraft:glow_lichen', 4), ('minecraft:poisonous_potato', 4),
         ('minecraft:fermented_spider_eye', 3)]


def read(name):
    with open(LISTS / name, encoding='utf-8', newline='') as f:
        return list(csv.DictReader(f))


def build():
    problems = []
    with open(ROOT / 'kubejs/exported/spawns.json', encoding='utf-8') as f:
        dumped = set(json.load(f)['biomes'])
    overworld = {b for b in dumped if not b.startswith(NOT_OVERWORLD)}
    families = {}
    for name, text in FAMILY_TEXT.items():
        vanilla, terralith = text.split('|')
        families[name] = ids(vanilla) + ids(terralith, T)
    for biome, name in EXTRA.items():
        families[name].append(biome)
    covered = {b for biomes in families.values() for b in biomes}
    problems += [f'biome in no family: {b}' for b in sorted(overworld - covered)]
    problems += [f'unknown biome: {b}' for b in sorted(covered - dumped)]

    tags, entries, fish = dict(families), [], []

    def entry(item, weight, *conditions):
        out = {'type': 'minecraft:item', 'weight': weight, 'name': item}
        if conditions:
            out['conditions'] = list(conditions)
        return out

    def where(**key):
        return {'condition': 'creativecompat:cat_gift', **key}

    vanilla = [r for r in read('proposed_gifts.csv') if r['group'] == 'vanilla_gift']
    entries += [entry(r['item_id'], int(r['weight'])) for r in vanilla]

    for r in (r for r in read('proposed_gifts.csv') if r['status'] == 'proposed'):
        item, weight = r['item_id'], int(r['weight'])
        short = item.replace(':', '/')
        biomes = r['biomes'].split(';')
        if r['group'] == 'everywhere':
            entries.append(entry(item, weight))
        elif item in {'minecraft:cod', 'minecraft:salmon', 'minecraft:tropical_fish', 'minecraft:pufferfish', 'upgrade_aquatic:pike',
                      'upgrade_aquatic:lionfish', 'alexsmobs:flying_fish'} | SHORE | POND:
            if item in SHORE:
                biomes = biomes + OCEANS + ids('warm_ocean deep_warm_ocean')
            WATERS[item] = biomes
            fish.append((item, weight))
        else:
            tags['item/' + short] = biomes
            entries.append(entry(item, weight * SIGNATURE, where(biome=f'creativecompat:cat_gift/item/{short}')))

    listed = {r['item_id']: r for r in read('candidates.csv')}
    problems += [f'candidate without a group: {i}' for i in listed if i not in GROUPS]
    problems += [f'grouped but not a candidate: {i}' for i in GROUPS if i not in listed]
    for item, r in listed.items():
        weight = int(r['suggested_weight'])
        groups = [g for g in GROUPS.get(item, []) if g not in ('brewing', 'bones')] + ALSO.get(item, [])
        biome_groups = [g for g in groups if g in families]
        if 'any' in groups:
            entries.append(entry(item, weight))
        if 'fish' in groups:
            fish.append((item, weight))
        if 'nether' in groups:
            entries.append(entry(item, weight * SIGNATURE, where(biome='minecraft:is_nether')))
        conditions = [where(biome=f'creativecompat:cat_gift/{g}') for g in biome_groups]
        if 'underground' in groups:
            conditions.append(where(underground=True))
        if len(conditions) == 1:
            entries.append(entry(item, weight * SIGNATURE, conditions[0]))
        elif conditions:
            entries.append(entry(item, weight * SIGNATURE, {'condition': 'minecraft:alternative', 'terms': conditions}))

    # every fish has a water, and every water has a fish
    lived_in = {b for item, _ in fish for b in WATERS[item]}
    for item in POND:
        WATERS[item] = WATERS[item] + sorted(dumped - lived_in)
    for item, _ in fish:
        tags['water/' + item.replace(':', '/')] = WATERS[item]
    entries.append({'type': 'minecraft:loot_table', 'weight': FISH_WEIGHT, 'name': 'creativecompat:gameplay/cat_gift_fish',
                    'conditions': [where(any_water=True)]})

    files = {
        'minecraft/loot_tables/gameplay/cat_morning_gift.json': {
            'type': 'minecraft:gift', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': entries}]},
        'creativecompat/loot_tables/gameplay/cat_gift_fish.json': {
            'type': 'minecraft:gift', 'pools': [
                {'rolls': 1, 'bonus_rolls': 0, 'entries': [
                    entry(i, w, where(water='creativecompat:cat_gift/water/' + i.replace(':', '/'))) for i, w in fish]},
                {'rolls': 1, 'bonus_rolls': 0, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.4}],
                 'entries': [entry('alexsmobs:fish_bones', 1)]}]},
        'creativecompat/loot_tables/gameplay/cat_gift_witch.json': {
            'type': 'minecraft:gift', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [entry(i, w) for i, w in WITCH]}]},
    }
    for name, biomes in tags.items():
        files[f'creativecompat/tags/worldgen/biome/cat_gift/{name}.json'] = {
            'replace': False,
            'values': [b if b.startswith('minecraft:') else {'id': b, 'required': False} for b in sorted(set(biomes))]}

    for b in sorted(overworld):
        signature = sum(e['weight'] for e in entries if any(
            b in tags.get(c.get('biome', '').removeprefix('creativecompat:cat_gift/'), ())
            for cond in e.get('conditions', []) for c in cond.get('terms', [cond])))
        general = sum(e['weight'] for e in entries if 'conditions' not in e)
        if signature < general * 0.5:
            print(f'note: {b}: signature weight {signature} beside {general} general', file=sys.stderr)
    return files, problems


def main():
    files, problems = build()
    for p in problems:
        print('FAIL', p)
    if problems:
        return 1
    stale = 0
    for name, data in files.items():
        path, text = OUT / name, json.dumps(data, indent=1) + '\n'
        if '--check' in sys.argv:
            if not path.exists() or path.read_text(encoding='utf-8') != text:
                print('stale:', name)
                stale = 1
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text, encoding='utf-8')
    print(f'{len(files)} files')
    return stale


if __name__ == '__main__':
    sys.exit(main())
