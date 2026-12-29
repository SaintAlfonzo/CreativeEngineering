// requires: creativeloot
// Loot meta tags: item groups the chest-loot rules (loot/07_rules.js) tune as one unit.
// A '#tag' rule reads the tag's members from this same reload (loot/95_tag_capture.js), so
// anything added here or nested in later is picked up by the next /reload.

var t = global.tags
var i = global.item
var b = global.blocks

ServerEvents.tags('item', e => {
	// every chalk stick (nested #chalk:chalks, so new colors follow) + the chalk box
	t.add(e, i.t_loot_chalk, [i.t_chalks, i.chalk_box])

	// golden food: golden apple / carrot + Golden Food's plain golden foods (the enchanted ones and
	// the notch apple stay out: they're the rare tier)
	t.add(e, i.t_loot_golden_food, [i.golden_apple, i.golden_carrot])
	// (not the golden cake slice, which is only cut from the cake)
	t.addMatching(e, i.t_loot_golden_food, 'goldenfood:golden_*', { except: i.golden_cake_slice })

	// cold-weather wear for the cold equipment table (creativeloot:chests/cold_equipment, one piece a roll; CS-124,
	// row corpses #11): curated, not #minecraft:freeze_immune_wearables (that one also holds powered armor, Pneumatic
	// armor, the ice pendant and horse armor). The table gives the leather pieces extra weight on top of this tag.
	t.add(e, i.t_loot_cold_warm_wear, [
		i.leather_boots, i.leather_chestplate, i.leather_leggings, i.leather_helmet,
		i.cs_goat_fur_boots, i.cs_goat_fur_chestplate, i.cs_goat_fur_leggings, i.cs_goat_fur_helmet,
		i.snowy_boots, i.snowy_chestplate, i.snowy_leggings, i.snowy_helmet,
		i.taiga_boots, i.taiga_chestplate, i.taiga_leggings, i.taiga_helmet,
		i.ia_robe_boots, i.ia_robe_chestplate, i.ia_robe_leggings, i.ia_robe_helmet,
		i.frontier_cap,
	])
})

// Oceanic Delight fishing net tags (block, coral item and biome) are Creative Delight's (oceanic_delight/fishing_net_tags.js).
