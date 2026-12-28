// requires: creativecompat
// Creative Compat: Curios slot membership for the pack's own slots (data: kubejs/data/creativeengineering/curios/;
// feature_writeup/curios_slots.md). Curios takes an item into a slot when it is in the item tag curios:<slot>.
// Botania's masks, the Cob Pipe and the stepstools stay in the pack file.

ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item

	// Hands: the Falconry Glove (no mod registered a hands slot, so it had nowhere to go).
	t.add(e, i.t_curios_hands, i.falconry_glove)

	// Eyes: Simple Hats' masks, glasses and eyepatch. Mouth: its chalk stick, smoking pipe and lollipop (creative-compat-publish
	// #58, #50). Simple Hats adds every hat to curios:head through a mixin, so these stay valid in a head slot too.
	t.add(e, i.t_curios_eyes, [
		i.simplehats_angrymask, i.simplehats_cucumbereyemask, i.simplehats_ghostmask,
		i.simplehats_hockeymask, i.simplehats_horsemask, i.simplehats_sleepeyemask,
		i.simplehats_circular_glasses, i.simplehats_dorkglassesandteeth, i.simplehats_eyepatch, i.simplehats_goggles,
		i.simplehats_monocle, i.simplehats_rgbsunglasses, i.simplehats_sport_sunglasses, i.simplehats_sunglasses,
		i.simplehats_sunglassesbig, i.simplehats_triangleshades,
	])
	t.add(e, i.t_curios_mouth, [i.simplehats_chalk_stick, i.simplehats_smokingpipe, i.simplehats_stuck_lollipop])

	// Rings: MCA's five rings (creative-compat-publish #41).
	t.add(e, i.t_curios_ring, [
		i.engagement_ring, i.engagement_ring_rg, i.wedding_ring, i.wedding_ring_rg, i.matchmaker_ring,
	])

	// Charm: the Wayward Lantern works worn as it does placed (pets/PetNet, plan_pet_overhaul.md PET-19, PET-20).
	t.add(e, i.t_curios_charm, i.wayward_lantern)

	// Cosmetic armor slots and armor stands (compat/CosmeticFit; creative-compat-publish #55, gameplay/misc #14): items worn
	// only for their look, no rings, charms, backpacks or the breathing reed. The Curios slot tag picks the armor place.
	t.addMatching(e, i.t_cosmetic_curios, 'botania:cosmetic_*')
	t.addMatching(e, i.t_cosmetic_curios, 'simplehats:*', {
		except: ['simplehats:hatbag_*', 'simplehats:hatscraps_*', 'simplehats:haticon', 'simplehats:hatdisplay'],
	})
	t.add(e, i.t_cosmetic_curios, [
		i.book_hat, i.book_hat_2, i.book_hat_3, i.lantern_on_a_stick, i.soul_lantern_on_a_stick,
		i.chiton, i.leather_apron, i.hardened_leather_apron, i.brewing_apron, i.fishing_apron,
	])
	t.add(e, i.t_cosmetic_curios, ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray',
		'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'].map(c => i[c + '_scarf']))
})
