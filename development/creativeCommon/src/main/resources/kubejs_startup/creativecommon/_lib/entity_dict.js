// priority: 1000
// SPDX-License-Identifier: GPL-3.0-only
// Entity type ids (global.entity), same role as item_dict.js for items and profession_dict.js for professions:
// scripts reference global.entity.<key> instead of repeating 'namespace:id' strings (mobs/tweaks #4).
// An id whose mod is absent stays in the dict; consumers guard with global.has(<mod>) where it matters.
global.entity = {};

var en = global.entity;

// ############################## Vanilla ##############################
en.chicken = 'minecraft:chicken';
en.cat = 'minecraft:cat';
en.cod = 'minecraft:cod';
en.cow = 'minecraft:cow';
en.dolphin = 'minecraft:dolphin';
en.fox = 'minecraft:fox';
en.frog = 'minecraft:frog';
en.goat = 'minecraft:goat';
en.glow_squid = 'minecraft:glow_squid';
en.llama = 'minecraft:llama';
en.ocelot = 'minecraft:ocelot';
en.pig = 'minecraft:pig';
en.rabbit = 'minecraft:rabbit';
en.salmon = 'minecraft:salmon';
en.sheep = 'minecraft:sheep';
en.squid = 'minecraft:squid';
en.trader_llama = 'minecraft:trader_llama';
en.turtle = 'minecraft:turtle';

// ############################## Alex's Mobs ##############################
en.banana_slug = 'alexsmobs:banana_slug';
en.jerboa = 'alexsmobs:jerboa';
en.mudskipper = 'alexsmobs:mudskipper';
en.platypus = 'alexsmobs:platypus';
en.raccoon = 'alexsmobs:raccoon';
en.rain_frog = 'alexsmobs:rain_frog';
en.roadrunner = 'alexsmobs:roadrunner';
en.skunk = 'alexsmobs:skunk';
en.tasmanian_devil = 'alexsmobs:tasmanian_devil';
en.warped_toad = 'alexsmobs:warped_toad';
en.cachalot_whale = 'alexsmobs:cachalot_whale';
en.frilled_shark = 'alexsmobs:frilled_shark';
en.giant_squid = 'alexsmobs:giant_squid';
en.grizzly_bear = 'alexsmobs:grizzly_bear';
en.giant_squid_part = 'alexsmobs:giant_squid_part';
en.hammerhead_shark = 'alexsmobs:hammerhead_shark';
en.orca = 'alexsmobs:orca';
en.seal = 'alexsmobs:seal';

// ############################## Cozy's Improved Cats, Quark, Untitled Duck Mod ##############################
en.improved_cat = 'cozys-improved-cats:improved_cat';
en.crab = 'quark:crab';
en.duck = 'untitledduckmod:duck';

// ############################## More Mooblooms ##############################
en.moobloom = 'moremooblooms:moobloom';

// ############################## Entity type tags ##############################
// Rabbit trap catch list (farming_for_blockheads.md 2.3.1, ruling D11; CD rabbit_trap.js fills it)
// Cold-adapted mobs: no freezing, stand on deep snow (plan_cold_sweat.md 6.1, blockrunner #30; Creative Atmosphere snow_tags.js)
en.t_freeze_immune_entity_types = 'minecraft:freeze_immune_entity_types';
en.t_rabbit_trap_capturable = 'farmingforblockheads:rabbit_trap_capturable';
