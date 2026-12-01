#!/usr/bin/env python3
"""Surface rule for the Visceral Heap: vanilla's Nether noise settings with the Heap's rule spliced in.

Biomes O' Plenty adds this rule through TerraBlender, which the pack does not run, and vanilla builds its rules before mod
blocks exist, so a mixin could not name flesh. The pack overrides the whole file instead (feature_writeup/visceral_heap.md).

Input:  kubejs/generation_scripts/worldgen/vanilla_nether_noise_settings.json (vanilla 1.19.2, from the data generator reports)
Output: the Creative Worldgen packs/biomesoplenty+creativeflesh data pack, loaded only while Biomes O' Plenty and Creative
Flesh are both loaded (plan_creative_flesh.md A3): the Nether noise settings, and the Entrails worldgen
(plan_flesh_that_hates.md 3.7, R12, A7): the vein noise, the floor and ceiling band in the surface rule, the wall vein
feature (Creative Flesh's creativeflesh:entrails_wall_veins, same noise and band), the glob ore feature and the biome
modifier that adds both features to the Heap. Creative Flesh requires Architects' Palette, so its Entrails are present.

Run: python3 tools/gen_visceral_heap.py    (or /cdevgen run visceral_heap)
Then rebuild Creative Worldgen. New chunks only.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / 'kubejs/generation_scripts/worldgen/vanilla_nether_noise_settings.json'
OUT = ROOT / 'development/creativeWorldgen/src/main/resources/packs/biomesoplenty+creativeflesh/data/minecraft/worldgen/noise_settings/nether.json'

# After the two bedrock rules, ahead of vanilla's belowTop(5) netherrack rule (index 2) so the band under the roof is
# flesh too. BOP inserts its own rules one later (after that netherrack rule); the Heap goes first because it is flesh
# at every depth (plan_bugfix_1114.md 6.4, owner).
INSERT_AT = 2
PACK = ROOT / 'development/creativeWorldgen/src/main/resources/packs/biomesoplenty+creativeflesh/data'
FLESH = {'type': 'minecraft:block', 'result_state': {'Name': 'biomesoplenty:flesh'}}
HEAP = 'biomesoplenty:visceral_heap'

# Entrails veins (A7, first guesses, tuned in the eval): a dedicated 2D noise; the band around 0 draws long thin lines,
# 1 to 2 blocks wide, about 3 % of the surface. Floors and ceilings: 1 to 3 blocks deep (secondary depth). Walls: the
# exposed block and 1 to 2 behind it.
ENTRAILS = 'architects_palette:entrails'
VEIN_NOISE = 'creativeflesh:entrails_vein'
VEIN_NOISE_PARAMS = {'firstOctave': -6, 'amplitudes': [1.0, 0.5]}
VEIN_BAND = (-0.01, 0.01)
VEIN_SECONDARY_DEPTH = 2
WALL_DEPTH = {'type': 'minecraft:uniform', 'value': {'min_inclusive': 1, 'max_inclusive': 2}}
HEAP_Y = (1, 126)
# Globs: ore blobs inside flesh, never touching air.
GLOB_SIZE = 48
GLOBS_PER_CHUNK = 3


def surface(kind):
	return {
		'type': 'minecraft:condition',
		'if_true': {'type': 'minecraft:stone_depth', 'offset': 0, 'add_surface_depth': True,
					'secondary_depth_range': 0, 'surface_type': kind},
		'then_run': FLESH,
	}


# Floor and ceiling first (the top layer, as BOP), then flesh unconditionally: every default-block (netherrack) position in
# the Heap becomes flesh at any depth, cave walls included. Porous flesh, tendons, eyebulbs and flesh balls are features
# and still place on top. Carvers cut only #minecraft:nether_carver_replaceables, so flesh joins that tag
# (kubejs/data/creativeworldgen/kubejs/tags/visceral_heap.js); it stays out of #minecraft:base_stone_nether, so Nether ores
# do not place inside the Heap.
def vein_surface(kind):
	return {
		'type': 'minecraft:condition',
		'if_true': {'type': 'minecraft:stone_depth', 'offset': 0, 'add_surface_depth': False,
					'secondary_depth_range': VEIN_SECONDARY_DEPTH, 'surface_type': kind},
		'then_run': {'type': 'minecraft:block', 'result_state': {'Name': ENTRAILS}},
	}


# Entrails lines first, the way vanilla stony peaks paint calcite: inside the noise band the floor and ceiling layers are
# Entrails (plan_flesh_that_hates.md 3.7).
VEIN_RULE = {
	'type': 'minecraft:condition',
	'if_true': {'type': 'minecraft:noise_threshold', 'noise': VEIN_NOISE, 'min_threshold': VEIN_BAND[0],
				'max_threshold': VEIN_BAND[1]},
	'then_run': {'type': 'minecraft:sequence', 'sequence': [vein_surface('ceiling'), vein_surface('floor')]},
}

HEAP_RULE = {
	'type': 'minecraft:condition',
	'if_true': {'type': 'minecraft:biome', 'biome_is': [HEAP]},
	'then_run': {'type': 'minecraft:sequence', 'sequence': [VEIN_RULE, surface('ceiling'), surface('floor'), FLESH]},
}


def entrails_files():
	flesh_targets = ['biomesoplenty:flesh', 'biomesoplenty:porous_flesh']
	biome = {'type': 'minecraft:biome'}
	return {
		'creativeflesh/worldgen/noise/entrails_vein.json': VEIN_NOISE_PARAMS,
		'creativeflesh/worldgen/configured_feature/entrails_wall_veins.json': {
			'type': 'creativeflesh:entrails_wall_veins',
			'config': {'noise': VEIN_NOISE, 'min_threshold': VEIN_BAND[0], 'max_threshold': VEIN_BAND[1],
					   'min_y': HEAP_Y[0], 'max_y': HEAP_Y[1], 'depth': WALL_DEPTH, 'targets': ['biomesoplenty:flesh'],
					   'state': {'Name': ENTRAILS}},
		},
		'creativeflesh/worldgen/placed_feature/entrails_wall_veins.json': {
			'feature': 'creativeflesh:entrails_wall_veins', 'placement': [biome],
		},
		'creativeflesh/worldgen/configured_feature/entrails_globs.json': {
			'type': 'minecraft:ore',
			'config': {'size': GLOB_SIZE, 'discard_chance_on_air_exposure': 1.0,
					   'targets': [{'target': {'predicate_type': 'minecraft:block_match', 'block': b},
									'state': {'Name': ENTRAILS}} for b in flesh_targets]},
		},
		'creativeflesh/worldgen/placed_feature/entrails_globs.json': {
			'feature': 'creativeflesh:entrails_globs',
			'placement': [
				{'type': 'minecraft:count', 'count': GLOBS_PER_CHUNK},
				{'type': 'minecraft:in_square'},
				{'type': 'minecraft:height_range', 'height': {'type': 'minecraft:uniform',
					'min_inclusive': {'absolute': HEAP_Y[0]}, 'max_inclusive': {'absolute': HEAP_Y[1]}}},
				biome,
			],
		},
		'creativeflesh/forge/biome_modifier/entrails.json': {
			'type': 'forge:add_features', 'biomes': [HEAP],
			'features': ['creativeflesh:entrails_globs', 'creativeflesh:entrails_wall_veins'],
			'step': 'underground_ores',
		},
	}


def main():
	settings = json.loads(SOURCE.read_text())
	sequence = settings['surface_rule']['sequence']
	rule = sequence[INSERT_AT]
	if (rule['if_true'].get('type') != 'minecraft:y_above'
			or rule['then_run'].get('result_state', {}).get('Name') != 'minecraft:netherrack'):
		raise SystemExit('vanilla Nether surface rule has an unexpected shape at index %d' % INSERT_AT)
	sequence.insert(INSERT_AT, HEAP_RULE)
	OUT.parent.mkdir(parents=True, exist_ok=True)
	OUT.write_text(json.dumps(settings, indent=2) + '\n')
	print('wrote %s (%d surface rules)' % (OUT.relative_to(ROOT), len(sequence)))
	for rel, obj in entrails_files().items():
		path = PACK / rel
		path.parent.mkdir(parents=True, exist_ok=True)
		path.write_text(json.dumps(obj, indent=2) + '\n')
	print('wrote %d Entrails worldgen files under %s' % (len(entrails_files()), PACK.relative_to(ROOT)))


if __name__ == '__main__':
	main()
