// Startup script in the CB jar: runs after the pack folder and CD; CB rebuild + restart.
// ============================================================================
//  ALL custom-potion + potion-brewing logic for the pack lives in this one file.
//
//   1. (the creativecommon:* potions are registered by Creative Common, effects/potions.js)
//   2. MoreJSEvents.registerPotionBrewing  — brewing-stand mixes as item-agnostic
//        PotionBrewing.Mix entries (so they ALSO drive Create Automatic Brewing,
//        the Create Mechanical Mixer, and the IE Mixer multiblock — none of those
//        need their own recipes)
//   3. StartupEvents.postInit              — drop Create's dragon's-breath
//        Automatic-Brewing recipe (Creative Common does that conversion as a fluid brew)
//
//  Machine coverage (nothing else to write anywhere):
//   • Brewing stand       — the Mix entries below.
//   • Create Auto Brewing — Create builds PotionMixingRecipes from PotionBrewing
//        .POTION_MIXES after common setup (1000 mB, automatic, shows in JEI).
//   • Create Mechanical Mixer — same list.
//   • IE Mixer multiblock — IE's mixer_potion_list is generated from the same
//        PotionBrewing.POTION_MIXES; Creative Brewing PotionRecipeGeneratorsMixin
//        redirects its fluid in/out to create:potion @ 1500 mB (1000 mB into lingering), and
//        PotionHelperMixin un-skips the thick / mundane base potions so brews
//        from those bases are craftable on the multiblock too.
//   • Splash / lingering  — vanilla CONTAINER_MIXES (universal) + Creative Common's
//        dragon-breath fluid brew. Nothing to add.
//
//  Not here (separate machines, separate files / memory):
//   • create:potion  ->  potion / splash / lingering ITEM  — engineering/potion_bottling.js
//   • create:potion  ->  tipped arrow                       — equipment/tipped_arrows.js
// ============================================================================

// name -> how the BASE potion is brewed. The potions themselves (effect, timings, which long_ / strong_ exist) are
// registered by Creative Common as creativecommon:<name> (kubejs_startup/creativecommon/effects/potions.js,
// global.creativePotions; plan_cb_polish.md 2, 2026-11-06).
//   base        : vanilla base potion (awkward | thick | mundane)
//   reagent     : brewing-stand ingredient for the base brew
// lengthen step is always redstone, amplify step is always glowstone dust.
const CUSTOM_POTIONS = {
	resistance:     { base: 'awkward', reagent: global.item.block_iron },
	health_boost:   { base: 'thick',   reagent: global.item.golden_apple },
	absorption:     { base: 'mundane', reagent: global.item.golden_apple },
	glowing:        { base: 'awkward', reagent: global.item.glow_ink },
	// no saturation: the Saturation brew (thick + golden carrot) is dropped (potions/potions #8);
	// creativecommon:saturation stays registered so saved bottles keep their potion
	wither:         { base: 'mundane', reagent: global.item.wither_rose },
	levitation:     { base: 'awkward', reagent: [global.item.shulker_meat_slice, global.item.shulker_shell] },
	mining_fatigue: { base: 'awkward', reagent: global.item.prismarine_crystals },
	hunger:         { base: 'thick',   reagent: global.item.rotten_flesh },
	nausea:         { base: 'thick',   reagent: global.item.pufferfish },
	blindness:      { base: 'mundane', reagent: global.item.ink_sac },
	darkness:       { base: 'mundane', reagent: global.item.echo_shard },
}

// long_reach / phantom_bane use a modded effect (better_beacons:*) — KubeJS's own
// StartupEvents.registry('potion', ...) runs too early to ever see it (see Creative Brewing's
// potion/BetterBeaconsPotions), so that class registers
// creativebrewing:long_reach / phantom_bane (+ long_/strong_ variants) as REAL
// DeferredRegister<Potion> entries instead. Brewing mixes for them are added below
// alongside AM_POTION_MIXES. [reagent, fromPotion, toPotion]
const CB_POTION_MIXES = [
	// pack-original effect (CB's CommonPotions.java, same timing dance as
	// above since KubeJS's own 'potion' registry runs too early to see even its own
	// 'mob_effect' registrations - see magic_resistance.js).
	[global.item.amethyst_shard, 'minecraft:thick',                    'creativecommon:magic_resistance'],
	[global.item.redstone,       'creativecommon:magic_resistance',   'creativecommon:long_magic_resistance'],
	[global.item.glowstone, 'creativecommon:magic_resistance',   'creativecommon:strong_magic_resistance'],
]
// Long Reach / Phantom Bane exist only with Better Beacons (CommonPotions skips them otherwise); their base brews use
// Geode's shards.
if (global.has('better_beacons')) {
	CB_POTION_MIXES.push(
		[global.item.redstone,       'creativebrewing:long_reach',   'creativebrewing:long_long_reach'],
		[global.item.glowstone, 'creativebrewing:long_reach',   'creativebrewing:strong_long_reach'],
		[global.item.redstone,       'creativebrewing:phantom_bane', 'creativebrewing:long_phantom_bane'])
	// no glowstone step: Phantom Bane is levelless (CommonPotions, like Night Vision)
	if (global.has('geode')) {
		CB_POTION_MIXES.push(
			[global.item.wrappist_shard,  'minecraft:thick', 'creativebrewing:long_reach'],
			[global.item.celestite_shard, 'minecraft:thick', 'creativebrewing:phantom_bane'])
	}
}

// Cat's Grace (mobs/tweaks #16): the potions are Creative Common's, the whisker Creative Compat's, which has it with
// Domestication Innovation only (its cats' nap and play)
if (global.has(global.item.cat_whisker, 'domesticationinnovation')) {
	CB_POTION_MIXES.push(
		[global.item.cat_whisker, 'minecraft:strong_swiftness', 'creativecommon:cats_grace'],
		[global.item.redstone,    'creativecommon:cats_grace',  'creativecommon:long_cats_grace'])
}

// Fleet-Footed and Climbing (potions/potions #7): the potions are Creative Common's (effect/CommonPotions), no strong
// step. Climbing keeps the Jump Boost I of the potion it is made from.
if (global.has(global.item.roadrunner_feather)) {
	CB_POTION_MIXES.push(
		[global.item.roadrunner_feather, 'minecraft:strong_swiftness', 'creativecommon:fleet_footed'],
		[global.item.redstone,           'creativecommon:fleet_footed', 'creativecommon:long_fleet_footed'])
}
if (global.has(global.item.dried_banana, 'vinery')) {
	CB_POTION_MIXES.push(
		[global.item.dried_banana, 'minecraft:leaping',       'creativecommon:climbing'],
		[global.item.redstone,     'creativecommon:climbing', 'creativecommon:long_climbing'])
}

// Water Walker, Lava Walker, Magnet and Experience (potions/potions #7, L21 of plan_1.4.0_leftovers.md): Vinery's effects, the
// potions are Creative Common's (effect/CommonPotions). Lava Walker is Water Walker turned with a fermented spider eye,
// the long one too, as vanilla does. No strong walkers: both do the same at every level. Magnet starts from a Thick
// Potion because awkward + iron block is Resistance.
if (global.has('vinery')) {
	CB_POTION_MIXES.push(
		[global.item.lily_pad,             'minecraft:awkward',                'creativecommon:water_walker'],
		[global.item.redstone,             'creativecommon:water_walker',      'creativecommon:long_water_walker'],
		[global.item.fermented_spider_eye, 'creativecommon:water_walker',      'creativecommon:lava_walker'],
		[global.item.fermented_spider_eye, 'creativecommon:long_water_walker', 'creativecommon:long_lava_walker'],
		[global.item.redstone,             'creativecommon:lava_walker',       'creativecommon:long_lava_walker'],
		[global.item.block_iron,           'minecraft:thick',                  'creativecommon:magnet'],
		[global.item.redstone,             'creativecommon:magnet',            'creativecommon:long_magnet'],
		[global.item.glowstone,            'creativecommon:magnet',            'creativecommon:strong_magnet'],
		[global.item.experience_bottle,    'minecraft:awkward',                'creativecommon:experience'],
		[global.item.redstone,             'creativecommon:experience',        'creativecommon:long_experience'],
		[global.item.glowstone,            'creativecommon:experience',        'creativecommon:strong_experience'])
}

// Toxin and the Antidote (ruling DF23, ocean-foods #2): both potions are Creative Common's (effect/CommonPotions), one
// each, no long or strong step. Toxin from Poison II + fugu slice (Ocean's Delight); the Antidote from Toxin + fermented
// spider eye, or awkward + raw lionfish (Upgrade Aquatic). [reagent, fromPotion, toPotion]
const TOXIN_POTION_MIXES = []
if (global.has(global.item.fugu_slice)) {
	TOXIN_POTION_MIXES.push(
	[global.item.fugu_slice,           'minecraft:strong_poison', 'creativecommon:toxin'],
	[global.item.fermented_spider_eye, 'creativecommon:toxin',    'creativecommon:antidote'])
}
if (global.has(global.item.lionfish)) {
	TOXIN_POTION_MIXES.push([global.item.lionfish, 'minecraft:awkward', 'creativecommon:antidote'])
}

// Dioxide (potions #13): awkward + fugu slice gives Hostile Delight's potion. Its own brew from the
// Guardian Fillet stays off (Creative Delight's DioxideBrewingMixin). [reagent, fromPotion, toPotion]
const DIOXIDE_POTION_MIXES = []
if (global.has('hostiledelight') && global.has(global.item.fugu_slice)) {
	DIOXIDE_POTION_MIXES.push([global.item.fugu_slice, 'minecraft:awkward', 'hostiledelight:dioxiding'])
}

// Haste (potions/effects #17): golden coffee beans, Rustic Delight's reagent, so only with it loaded
if (global.has(global.item.golden_coffee_beans)) {
	CUSTOM_POTIONS.haste = { base: 'awkward', reagent: global.item.golden_coffee_beans }
}

const LENGTHEN_REAGENT = global.item.redstone
const AMPLIFY_REAGENT = global.item.glowstone

// Luck / Unluck: the potion types are vanilla minecraft:luck plus buzzier_bees's unluck and long_ variants (no
// CUSTOM_POTIONS registration needed). Buzzier Bees brews them itself (clover base, redstone / glowstone steps,
// fermented spider eye corruption); those mixes are all removed in section 2 and these are the only luck brews.
// Base brew + lengthen + amplify; no fermented spider eye corruption step.
// [reagent, fromPotion, toPotion]

const LUCK_POTION_MIXES = []
// every potion a Buzzier Bees luck mix can output; removeByPotion(null, null, <this>) clears them
const LUCK_POTIONS = []
if (global.has('buzzier_bees')) {
	LUCK_POTION_MIXES.push(
	[global.item.four_leaf_clover,  'minecraft:awkward',   'minecraft:luck'],
	[global.item.redstone,          'minecraft:luck',      'buzzier_bees:long_luck'],
	// Luck -> strong Luck: a Fortune-enchanted horseshoe, not glowstone (DF7, potions/potions #5); an enchantment test,
	// so it is Java (Creative Brewing FortuneHorseshoeBrewing), registered with Hearth and Harvest loaded

	[global.item.silverfish_bottle, 'minecraft:awkward',   'buzzier_bees:unluck'],
	[global.item.redstone,          'buzzier_bees:unluck', 'buzzier_bees:long_unluck'],
	[global.item.glowstone,         'buzzier_bees:unluck', 'buzzier_bees:strong_unluck'])
	LUCK_POTIONS.push('minecraft:luck', 'buzzier_bees:long_luck', 'buzzier_bees:strong_luck',
		'buzzier_bees:unluck', 'buzzier_bees:long_unluck', 'buzzier_bees:strong_unluck')
}
// potions/effects #9: Resilience (Quark) duplicates Knockback Resistance and goes; Restfulness and Insomnia (Upgrade
// Aquatic) go with the Flare, which only an Insomnia potion on a Phantom can make. Every mix that outputs one is
// removed; the effects themselves are refused or swapped by Creative Brewing ([effects] remap / removed).
const REMOVED_POTIONS = []
if (global.has('quark')) {
	REMOVED_POTIONS.push('quark:resilience', 'quark:long_resilience', 'quark:strong_resilience')
}
if (global.has('upgrade_aquatic')) {
	REMOVED_POTIONS.push('upgrade_aquatic:restfulness', 'upgrade_aquatic:restfulness_strong',
		'upgrade_aquatic:insomnia', 'upgrade_aquatic:insomnia_strong')
}

// Alex's Mobs modifier steps. AM locks its own brews to the regular potion item +
// exact NBT, so lengthen / amplify / upgrade stop working once a potion is
// splash / lingering and are invisible to the mixers. Re-add them as item-agnostic
// PotionBrewing.Mix entries. [reagent, fromPotion, toPotion]
const AM_POTION_MIXES = []
if (global.has('alexsmobs')) {
	AM_POTION_MIXES.push(
	[global.item.redstone,       'alexsmobs:knockback_resistance', 'alexsmobs:long_knockback_resistance'],
	[global.item.redstone,       'alexsmobs:lava_vision',          'alexsmobs:long_lava_vision'],
	[global.item.redstone,       'alexsmobs:bug_pheromones',       'alexsmobs:long_bug_pheromones'],
	[global.item.redstone,       'alexsmobs:soulsteal',            'alexsmobs:long_soulsteal'],
	[global.item.redstone,       'alexsmobs:clinging',             'alexsmobs:long_clinging'],
	[global.item.komodo_spit,    'alexsmobs:poison_resistance',    'alexsmobs:long_poison_resistance'],
	[global.item.glowstone, 'alexsmobs:knockback_resistance', 'alexsmobs:strong_knockback_resistance'],
	[global.item.glowstone, 'alexsmobs:soulsteal',            'alexsmobs:strong_soulsteal'],
	[global.item.gazelle_horn,   'minecraft:strong_swiftness',     'alexsmobs:speed_iii'],

	// AM brews poison_resistance from an alexsmobs:poison_bottle item — the mixers can't see a
	// non-potion base (Creative Common cancels the broken auto-generated {Potion:empty} recipe).
	// Re-base it onto Potion of Poison II so it brews everywhere (stand + both mixers) and
	// picks up splash/lingering parity for free. AM's poison-bottle stand recipe still works.
	[global.item.centipede_leg,  'minecraft:strong_poison',        'alexsmobs:poison_resistance'])
	// crab shell: Quark's Resilience reagent, now a second Knockback Resistance base next to AM's Strength + bear fur
	if (global.has('quark')) {
		AM_POTION_MIXES.push([global.item.crab_shell, 'minecraft:awkward', 'alexsmobs:knockback_resistance'])
	}
}

// Frost Immunity, Creative Atmosphere's potion in place of Cold Sweat's Ice Resistance (row temperature #130, CA-14, CA-32):
// mint in a Mundane Potion; without Neapolitan, Fire Resistance turned with a fermented spider eye. Atmosphere registers it
// with Cold Sweat only.
const FROST_POTION_MIXES = []
if (global.has('creativeatmosphere') && global.has('cold_sweat')) {
	FROST_POTION_MIXES.push([global.item.redstone, 'creativeatmosphere:frost_immunity', 'creativeatmosphere:long_frost_immunity'])
	if (global.has('neapolitan')) {
		FROST_POTION_MIXES.push([global.item.mint_leaves, 'minecraft:mundane', 'creativeatmosphere:frost_immunity'])
	} else {
		FROST_POTION_MIXES.push(
		[global.item.fermented_spider_eye, 'minecraft:fire_resistance',      'creativeatmosphere:frost_immunity'],
		[global.item.fermented_spider_eye, 'minecraft:long_fire_resistance', 'creativeatmosphere:long_frost_immunity'])
	}
}

// Frostbitten Backport's Freezing brews are registered by that jar itself as potion mixes (row creative-split #11),
// so the brewing stand and every mixer below see them without a row here.

// 1. The potions are registered by Creative Common (kubejs_startup/creativecommon/effects/potions.js).

// ── 2. brewing mixes (brewing stand + every mixer) ────────────────────────── MoreJS supplies the
// event; it is a hard dependency of Creative Brewing (mods.toml, owner).
MoreJSEvents.registerPotionBrewing(event => {
	const Registry = Java.loadClass('net.minecraft.core.Registry')
	const ResourceLocation = Java.loadClass('net.minecraft.resources.ResourceLocation')
	const POTIONS = Registry.POTION

	const potion = id => {
		const rl = new ResourceLocation(id)
		return POTIONS.containsKey(rl) ? POTIONS.get(rl) : null
	}

	// A reagent is an id, a #tag, or a list of item ids: the first registered one is used (the levitation reagent is
	// End's Delight's shulker meat slice, the merge target of Ender's filet; shulker shell if the slice is missing).
	// An unknown item or an empty ingredient skips that one mix with a warning instead of failing the whole event.
	const ITEMS = Registry.ITEM
	const known = id => String(id).startsWith('#') || ITEMS.containsKey(new ResourceLocation(id))
	let added = 0
	const mix = (reagent, fromId, toId) => {
		const from = potion(fromId)
		const to = potion(toId)
		if (from === null || to === null) {
			console.warn(`[CE potions] mix skipped: ${fromId} + ${reagent} -> ${toId} (potion not registered)`)
			return
		}
		const pick = Array.isArray(reagent) ? reagent.filter(known)[0] : (known(reagent) ? reagent : undefined)
		let ing = null
		try { ing = pick === undefined ? null : Ingredient.of(pick) } catch (e) { ing = null }
		if (ing === null || ing.isEmpty()) {
			console.warn(`[CE potions] mix skipped: ${fromId} + ${reagent} -> ${toId} (reagent not registered or empty)`)
			return
		}
		// addPotionBrewing(reagentIngredient, fromPotion, toPotion) -> real PotionBrewing.Mix
		event.addPotionBrewing(ing, from, to)
		added++
	}

	// custom potions: base brew, then lengthen / amplify
	Object.keys(CUSTOM_POTIONS).forEach(name => {
		const p = CUSTOM_POTIONS[name]
		mix(p.reagent, 'minecraft:' + p.base, 'creativecommon:' + name)
		const reg = global.creativePotions[name] || {}
		if (reg.long) mix(LENGTHEN_REAGENT, 'creativecommon:' + name, 'creativecommon:long_' + name)
		if (reg.strong) mix(AMPLIFY_REAGENT, 'creativecommon:' + name, 'creativecommon:strong_' + name)
	})

	// Alex's Mobs modifier steps
	AM_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))

	// Creative Common-registered potions (modded effect, can't go through CUSTOM_POTIONS — see above)
	CB_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))

	// Luck / Unluck — Buzzier Bees' own mixes out (MoreJS fires in client / dedicated-server setup, after
	// its commonSetup enqueueWork registered them), then the pack's base + lengthen rows
	LUCK_POTIONS.forEach(id => {
		const p = potion(id)
		if (p !== null) event.removeByPotion(null, null, p)
	})
	LUCK_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))

	// Hearth and Harvest (hearth_and_harvest.md 3.1, N23-8, D22). Lengthen redstone, amplify glowstone, as every pack potion.
	// No long Bad Omen (3.1); Bad Omen + fermented spider eye gives Luck, strong Bad Omen strong Luck (N23-8).
	const I = global.item
	;[
		[I.poisonous_potato, 'minecraft:awkward', 'hearthandharvest:pungent'],
		[I.redstone, 'hearthandharvest:pungent', 'hearthandharvest:long_pungent'],
		[I.glowstone, 'hearthandharvest:pungent', 'hearthandharvest:strong_pungent'],
		[I.fermented_spider_eye, 'hearthandharvest:pungent', 'hearthandharvest:tempting'],
		[I.redstone, 'hearthandharvest:tempting', 'hearthandharvest:long_tempting'],
		[I.glowstone, 'hearthandharvest:tempting', 'hearthandharvest:strong_tempting'],
		[I.crow_feather, 'minecraft:awkward', 'hearthandharvest:bad_omen'],
		[I.glowstone, 'hearthandharvest:bad_omen', 'hearthandharvest:strong_bad_omen'],
		[I.fermented_spider_eye, 'hearthandharvest:bad_omen', 'minecraft:luck'],
	].forEach(row => mix(row[0], row[1], row[2]))
	// strong Luck is Buzzier Bees's potion: only with it loaded (potions #11, no warn on the chain set)
	if (global.has('buzzier_bees')) mix(I.fermented_spider_eye, 'hearthandharvest:strong_bad_omen', 'buzzier_bees:strong_luck')

	// Resilience, Restfulness, Insomnia: out (REMOVED_POTIONS)
	REMOVED_POTIONS.forEach(id => {
		const p = potion(id)
		if (p !== null) event.removeByPotion(null, null, p)
	})

	// Frost Immunity: Creative Atmosphere's potions
	FROST_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))


	// Toxin and the Antidote — Creative Common's potions
	TOXIN_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))

	// Dioxide: Hostile Delight's potion
	DIOXIDE_POTION_MIXES.forEach(row => mix(row[0], row[1], row[2]))

	console.log(`[CE potions] added ${added} item-agnostic potion mixes`)
})

// ── 3. Create Automatic Brewing: rebuild the recipe list, then blacklist ────
// PotionMixingRecipes.ALL / BY_ITEM are filled in a static {} block that runs the
// FIRST time the class is touched — which Create does DURING mod setup, i.e. before
// MoreJS (FMLCommonSetupEvent) has added our PotionBrewing.Mix entries. So the custom
// creativecommon:* potions never make it into Automatic Brewing.
//
// postInit (FMLLoadComplete) is always after common setup, so here we reflectively
// re-run PotionMixingRecipes.createRecipes() / sortRecipesByItem() against the now-
// complete PotionBrewing state and swap the results in. Then apply the dragon's-breath
// blacklist (lingering conversion — Creative Common does that as a fluid brew instead).
// Create supplies PotionMixingRecipes; without it (minimal instances) there is nothing to rebuild.
if (!Platform.isLoaded('create')) console.warn('[CE potions] create not present - skipping the Automatic Brewing rebuild')
else StartupEvents.postInit(() => {
	const PMR = Java.loadClass('com.simibubi.create.content.fluids.potion.PotionMixingRecipes')
	// KubeJS' Rhino has no ".class" (that's Nashorn syntax) — Java.loadClass() hands back a
	// NativeJavaClass wrapper, and asking it for ".class" makes it hunt for a nested class
	// named "$class" and throw. "__javaObject__" is Rhino's accessor for the real
	// java.lang.Class instance behind the wrapper, which is what reflection needs.
	const PMR_CLASS = PMR.__javaObject__
	const LIST_CLASS = Java.loadClass('java.util.List').__javaObject__

	// Same Rhino quirk as the while loop below: a const/let inside a nested block
	// (this try) throws "redeclaration of var". Declare once with function-scoped
	// var, assign inside the try.
	var createRecipes, sortRecipesByItem, fresh, freshByItem, DBB
	try {
		createRecipes = PMR_CLASS.getDeclaredMethod('createRecipes')
		sortRecipesByItem = PMR_CLASS.getDeclaredMethod('sortRecipesByItem', LIST_CLASS)
		createRecipes.setAccessible(true)
		sortRecipesByItem.setAccessible(true)

		fresh = createRecipes.invoke(null)
		freshByItem = sortRecipesByItem.invoke(null, fresh)

		PMR.ALL.clear()
		PMR.ALL.addAll(fresh)
		PMR.BY_ITEM.clear()
		PMR.BY_ITEM.putAll(freshByItem)
		console.log(`[CE potions] Automatic Brewing: rebuilt ${PMR.ALL.size()} recipes from PotionBrewing`)

		// Creative Common's DragonBreathBrewing appended its splash-fluid + dragon's-breath-fluid
		// -> lingering-fluid recipes to PMR.ALL during commonSetup — the clear() above (postInit,
		// runs later) just wiped them, so the dragon-breath lingering brews vanished from the
		// JEI "Automatic Brewing" category. FLUID_BREWING still holds them; re-append so JEI
		// shows them again. They carry no item ingredient, so the dragon_breath blacklist
		// loop below (item-ingredient test) leaves them alone.
		try {
			DBB = Java.loadClass('com.SaintAlfonzo.creativebrewing.fluidbrewing.DragonBreathBrewing')
			PMR.ALL.addAll(DBB.FLUID_BREWING)
			console.log(`[CE potions] Automatic Brewing: re-added ${DBB.FLUID_BREWING.size()} dragon-breath fluid brews`)
		} catch (dbErr) {
			console.warn(`[CE potions] could not re-add DragonBreathBrewing fluid brews: ${dbErr}`)
		}
	} catch (err) {
		console.error(`[CE potions] Automatic Brewing rebuild FAILED (custom potions may be missing): ${err}`)
	}

	// reagent ids whose Automatic-Brewing recipes should be removed
	const BLACKLIST = [global.item.dragon_breath] // lingering — replaced by Creative Common's fluid brew

	const stacks = BLACKLIST.map(id => Item.of(id))

	// declare loop-body vars ONCE with var — Rhino throws "redeclaration of var"
	// on a const/let inside a while loop.
	let removed = 0
	var ings, hit, k, s
	const it = PMR.ALL.iterator()
	while (it.hasNext()) {
		ings = it.next().getIngredients()
		hit = false
		for (k = 0; k < ings.size() && !hit; k++)
			for (s = 0; s < stacks.length && !hit; s++)
				if (ings.get(k).test(stacks[s])) hit = true
		if (hit) {
			it.remove()
			removed++
		}
	}
	stacks.forEach(st => PMR.BY_ITEM.remove(st.getItem()))

	console.log(`[CE potions] Automatic Brewing: removed ${removed} recipe(s) for [${BLACKLIST.join(', ')}]`)
})
