// priority: -50
// requires: goldenfood
// Golden and gilded food values and effects (food.md 3.16, golden_food.md 3.6; TODO food/types-and-tuning #3, #24). A
// golden food's hunger is its input food's times the golden multiplier, a gilded (enchanted golden) food's times the
// gilded multiplier, capped at maxHunger; the saturation modifier stays the input's, so saturation points scale with
// hunger. Its own effects go and it takes the golden or gilded set of its family (fruit, veggie, carrot, meat and fish,
// sweets, meals); all can be eaten at full hunger. Multipliers, sets and members: `golden` in
// kubejs/generation_scripts/food/food_tuning.json. A member without an input (Golden Roll slice, golden cake slices)
// keeps its hunger and saturation. Not here: a bite of the placed golden and gilded cakes (GoldenCakeBlock, same sweets sets). Creative Delight
// startup script, loaded from the jar after the pack's startup_scripts; priority -50 so the input foods' own changes are
// in first. comfort_nourishment.js (-100) sets Nourishment again from the same sets. Restart to apply.
ItemEvents.modification(e => {
	var i = global.item
	var path = 'kubejs/generation_scripts/food/food_tuning.json'
	// The instance file, else the copy shipped in the Creative Delight jar (global.genText); skip with a warning if neither.
	var raw = global.genText(path)
	var json = null
	try { json = raw == null ? null : JSON.parse(String(raw)) } catch (err) {
		console.error('[golden values] could not read ' + path + ': ' + err)
		return
	}
	if (json == null) { console.warn('[golden values] ' + path + ' not found - golden and gilded values left as upstream'); return }
	var cfg = json.golden
	if (!cfg || !cfg.sets || !cfg.foods) { console.error('[golden values] ' + path + ' has no golden section with sets and foods'); return }
	var $GoldenRegistries = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	var $GoldenRL = Java.loadClass('net.minecraft.resources.ResourceLocation')
	var $GoldenBuilder = Java.loadClass('net.minecraft.world.food.FoodProperties$Builder')
	var $GoldenEffect = Java.loadClass('net.minecraft.world.effect.MobEffectInstance')
	// A vanilla input the pack made a non-food (Pumpkin Pie is a placed pie, eaten as slices) keeps its vanilla
	// values for the golden math: read net.minecraft.world.food.Foods (PUMPKIN_PIE = 8 / 0.3). A missing static
	// field throws in Rhino, hence the try.
	var $GoldenFoods = Java.loadClass('net.minecraft.world.food.Foods')
	var vanillaFood = inputId => {
		var parts = String(inputId).split(':')
		if (parts[0] != 'minecraft') return null
		try { return $GoldenFoods[parts[1].toUpperCase()] || null } catch (err) { return null }
	}
	var idOf = key => {
		var id = i[key]
		if (typeof id === 'string') return Platform.isLoaded(id.split(':')[0]) ? id : null
		console.warn('[golden values] ' + key + ' is not in item_dict')
		return null
	}
	var done = 0
	var apply = (inputKey, targetKey, mult, set) => {
		var inputId = inputKey ? idOf(inputKey) : null
		var id = idOf(targetKey)
		if (!id || (inputKey && !inputId)) return
		e.modify(id, item => {
			var food = item.getFoodProperties()
			if (inputId) {
				var src = $GoldenRegistries.ITEMS.getValue(new $GoldenRL(inputId))
				food = (src ? src.getFoodProperties() : null) || vanillaFood(inputId)
			}
			if (!food) { console.warn('[golden values] ' + (inputId || id) + ' is not a food'); return }
			var hunger = inputId ? Math.min(cfg.maxHunger, Math.round(food.getNutrition() * mult)) : food.getNutrition()
			var b = new $GoldenBuilder().nutrition(hunger).saturationMod(food.getSaturationModifier()).alwaysEat()
			var own = item.getFoodProperties()
			if (own && own.isMeat()) b.meat()
			if (own && own.isFastFood()) b.fast()
			set.forEach(fx => {
				var me = global.effect.resolve(fx.effect)
				if (!me) { console.warn('[golden values] ' + targetKey + ': effect ' + fx.effect + ' skipped'); return }
				b.effect(new $GoldenEffect(me, fx.seconds * 20, fx.amplifier || 0), 1.0)
			})
			item.setFoodProperties(b.build())
		})
		done++
	}
	Object.keys(cfg.foods).forEach(family => {
		var sets = cfg.sets[family]
		if (!sets) { console.error('[golden values] no effect set for ' + family); return }
		// [input, golden, gilded], item_dict keys; null = none
		cfg.foods[family].forEach(row => {
			if (row[1]) apply(row[0], row[1], cfg.golden, sets.golden)
			if (row[2]) apply(row[0], row[2], cfg.gilded, sets.gilded)
		})
	})
	console.log('[golden values] ' + done + ' golden and gilded foods queued (x' + cfg.golden + ', x' + cfg.gilded + ', hunger cap ' + cfg.maxHunger + ')')
})
