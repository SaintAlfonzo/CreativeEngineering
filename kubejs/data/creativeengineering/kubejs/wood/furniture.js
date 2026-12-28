// SPDX-License-Identifier: GPL-3.0-only
// requires: creativeengineering
// Creative Engineering: recipes that the variants of the five modded full woods (ancient, azalea, blossom, twisted,
// cherry) lack (wood-recipes #3, ruling B93; investigations_1.4.0/wood_types.md 4.3). Driftwood's own are in driftwood.js.
ServerEvents.recipes(e => {
	const R = global.NCH.forPack('creativeengineering')
	var i = global.item

	// ── Handcrafted ──
	// Every Compat makes each furniture recipe from its own board, which nothing makes, and copies the counter's recipe
	// id for the cupboard, so that one never loads. Both as Handcrafted has them for the vanilla woods: board from the
	// Create saw (4 at 10 %), cupboard from boards, planks and a chest.
	;[
		['ancient', i.planks_ancient, i.ancient_board, i.ancient_cupboard],
		['azalea', i.planks_azalea, i.azalea_board, i.azalea_cupboard],
		['blossom', i.planks_blossom, i.blossom_board, i.blossom_cupboard],
		['twisted', i.planks_twisted, i.twisted_board, i.twisted_cupboard],
		['cherry', i.cherry_planks, i.cherry_board, i.cherry_cupboard],
	].forEach(row => {
		if (!global.has(row[1], row[2], row[3])) return
		R.createSaw(Item.of(row[2], 4).withChance(0.1), row[1], e, row[0] + '_board')
		R.shaped(Item.of(row[3], 2), ['BBB', 'PCP', 'BBB'], { B: row[2], P: row[1], C: i.chest }, e, row[0] + '_cupboard')
	})

	// ── Dramatic Doors ──
	// It registers the cherry doors itself but ships no recipe: 1 door cuts into 2 short ones, 3 doors make 2 tall ones
	if (global.has(i.cherry_door, i.short_cherry_door, i.tall_cherry_door)) {
		R.stonecutting(Item.of(i.short_cherry_door, 2), i.cherry_door, e, 'short_cherry_door')
		R.shaped(Item.of(i.tall_cherry_door, 2), ['D', 'D', 'D'], { D: i.cherry_door }, e, 'tall_cherry_door')
	}
})
