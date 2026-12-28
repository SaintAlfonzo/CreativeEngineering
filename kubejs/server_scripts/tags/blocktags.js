console.log('block tags starting')

var t = global.tags
var b = global.blocks
var item = global.item

ServerEvents.tags('block', e => {
	// Create D&D 1.2c Mid-Dev ships data/minecraft/tags/blocks/mineable/axe.json naming 7 creative_*
	// blocks that jar never registers. One missing required entry makes vanilla drop the WHOLE merged
	// tag, so no axe was effective on anything (wood mined at fist speed, WTHIT showed no tool).
	// KubeJS edits the raw entry lists before vanilla resolves them, so stripping the ghosts here works.
	// Literal ids on purpose: these blocks don't exist, so they have no item_dict/block_dict key.
	t.remove(e, 'minecraft:mineable/axe', [
		'create_dd:creative_encased_shaft', 'create_dd:creative_encased_cogwheel',
		'create_dd:creative_encased_large_cogwheel', 'create_dd:creative_encased_fluid_pipe',
		'create_dd:creative_depot', 'create_dd:creative_mixer', 'create_dd:creative_press',
	])

	t.add(e, 'minecraft:fire', b.dark_fire)

	// FramedBlocks takes as camo only solid blocks or #framedblocks:frameable; honey and slime join so a frame can carry
	// their walk speed (blockrunner #37, DF50, plan_dated_fixes.md 4.24)
	t.add(e, b.t_framedblocks_frameable, [item.honey_block, item.slime_block])

	// Layered Obsidian (startup_scripts/items/decor_blocks.js): mined like obsidian
	t.mineable(e, 'pickaxe', 'diamond', item.layered_obsidian)

	// Oven heat sources and the oven's stove heat and pickaxe tags: Creative Delight
	// (creativeengineering/kitchen_tags.js). Monster box, Rubidium blendable, campfire rain and no_world_dye tags:
	// Creative Compat (creativecompat/kubejs/tags/blocktags.js). Bakeware hammering (cutting board): Creative Delight
	// (creativeengineering/kitchen_tags.js). Counter supports / toppers (Cooking for Blockheads): Creative Delight
	// cookingforblockheads/kitchen.js. Villager ladders, structure ground match, earth fill, template trim and wild plant
	// soil tags: Creative Worldgen (creativeworldgen/kubejs/tags/blocktags.js).

	// Keg temperature + Vinery cold storage (Brewin port BnCHeatSources; Vinery WineYears.storageKind). The keg tag
	// already holds FD heat_sources; these only warm kegs, they don't let FD pots cook. Running gates are in
	// BnCHeatSources: lit/active/on must be true, blaze heaters (burner, liquid burner, enchanter) need fuel. Skipped
	// for now: machines whose running state lives only in the block entity (IE arc furnace, advanced blast furnace,
	// preheater; PneumaticCraft heat blocks; Create steam engines/boilers; Compressed Creativity heater, D&D furnace
	// engine). The Cooking for Blockheads oven gets a `lit` state from Creative Delight and comes in through FD heat_sources.
	t.add(e, b.t_keg_heat_sources, [
		b.furnace, b.blast_furnace, b.smoker, b.quark_deepslate_furnace, b.quark_blackstone_furnace,
		b.keypad_furnace, b.keypad_blast_furnace, b.keypad_smoker,
		b.bonfire, b.soul_bonfire, b.brazier, b.soul_brazier, b.siege_brazier_on,
		b.ie_coke_oven, b.ie_blast_furnace, b.ie_alloy_smelter, b.ie_furnace_heater,
		b.small_lab_furnace, b.small_electrical_furnace, b.small_waste_incinerator, b.clayworks_kiln,
		b.air_compressor, b.advanced_air_compressor, b.vibration_chamber,
		b.liquid_blaze_burner, b.blaze_enchanter, b.botania_blaze_block,
	])
	// #minecraft:ice nests the port's ice / packed / blue and adds frosted and rare ice
	t.add(e, b.t_keg_freeze_sources, [
		b.snow, b.snow_block, b.powder_snow, b.thin_ice, b.iw_permafrost, b.iw_cryosol,
		b.t_ice, b.polished_packed_ice, b.chiseled_packed_ice,
	])

	// Ore Excavation undo deny tag, forge:concrete / bricks / stone_bricks and the BlockRunner walk speed tiers:
	// Creative Compat (creativecompat/kubejs/tags/blocktags.js, filled by the jar itself, owner ruling N3).

	// Emu, duck and goose nests: Incubation Additions tags them into incubation:bird_nests itself

	// Crop parity (farmland soils and crops): Creative Delight (creativeengineering/crop_tags.js).
})

console.log('block tags finished')
