// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: temperature tooltip lines and JEI pages for clothing and food (plan_cold_sweat.md 2.7, 2.13,
// 6.2; rulings SN-H16; rows blockrunner #30, temperature #8, #19, #28).
// - "Warm clothing" on every item in #minecraft:freeze_immune_wearables (snow_tags.js fills it).
//   and "Very warm clothing" on the ones for cold weather (temperature #121).
// - "Cool clothing" on every item in #creativeatmosphere:cool_clothing, "Temperate clothing" on every item in
//   #creativeatmosphere:temperate_clothing (temperature_tags.js).
// - Each kind also gets "Works in a cosmetic armor slot" (Cosmetic Armor Reworked slots count for temperature).
// - "Warming food", "Cooling food", "Spicy food" on the food/warm, food/cold and food/spicy tags.
// Tags sync from the server on join, so each tooltip checks the tags (addAdvancedToAll), as Creative Delight's
// placeable_tooltip.js does. Helpers and palette: global.tooltips (Creative Common), read at event time.

ItemEvents.tooltip(e => {
	var T = global.tooltips
	if (!T) { console.error('[creativeatmosphere] global.tooltips missing: Creative Common\'s client scripts did not run'); return }
	var i = global.item
	var id = tag => String(tag).replace(/^#/, '')
	var WARM = id(i.t_freeze_immune_wearables), COOL = id(i.t_cool_clothing), TEMPERATE = id(i.t_temperate_clothing)
	var FOOD_WARM = id(i.t_food_warm), FOOD_COLD = id(i.t_food_cold), FOOD_SPICY = id(i.t_food_spicy)
	var HOT = id(i.t_clothing_warm_cold)
	// the temperature icons' background colors (temperature/TempColors.java, row tooltips #27): only the words that name
	// the family or the temperature are colored
	var tone = { chilly: '#BCCCE9', comfortable: '#649832', warm: '#FFC100', hot: '#E38A1D' }
	var named = (name, color, rest) => {
		var line = Text.of(name).color(color)
		return rest ? Text.of('').append(line).append(Text.of(rest).color(T.col.gray)) : line
	}
	var warm = named('Warm clothing', tone.warm)
	var hot = named('Very warm clothing', tone.hot)
	var cool = named('Cool clothing', tone.chilly)
	var temperate = named('Temperate clothing', tone.comfortable)
	var cosmetic = Text.of(T.buildTooltipLine(['Works in a cosmetic armor slot', T.col.dark_gray]))
	var foodWarm = named('Warming food', tone.warm, ': 1 level warmer for 3 minutes')
	var foodCold = named('Cooling food', tone.chilly, ': 1 level cooler for 3 minutes')
	var foodSpicy = named('Spicy food', tone.hot, ': burns half a heart every 3 seconds for 30 seconds; warms you to hot, fire and heat do not hurt')
	e.addAdvancedToAll((item, advanced, text) => {
		var w = item.hasTag(WARM), c = item.hasTag(COOL), m = item.hasTag(TEMPERATE)
		if (w) text.add(item.hasTag(HOT) ? hot : warm)
		if (c) text.add(cool)
		if (m) text.add(temperate)
		if (w || c || m) text.add(cosmetic)
		if (item.hasTag(FOOD_SPICY)) text.add(foodSpicy)
		else if (item.hasTag(FOOD_WARM)) text.add(foodWarm)
		else if (item.hasTag(FOOD_COLD)) text.add(foodCold)
	})
})

// JEI is optional for this jar (mods.toml): without it JEIEvents is not defined (CQ-CCB-03).
if (Platform.isLoaded('jei')) {
	JEIEvents.information(e => {
		var i = global.item
		e.addItem(i.t_freeze_immune_wearables, [
			Text.of('Warm clothing: wearing any piece keeps you from freezing in powder snow; deep snow and powder snow need more pieces the deeper you are, from the boots up.'),
			Text.of('Warm boots stand on top of deep snow and powder snow. Crouch to sink, jump to climb back up; letting go of crouch stops at the next half block.'),
			Text.of('Without them you sink into deep snow up to half its height and wade slowly.'),
			Text.of('Warm clothing (leather, robes, earmuffs) warms you by 1.5 levels for a full set, Very warm clothing (cold-weather fur and wool) by 2.5. Your body temperature also changes more slowly. Works in a cosmetic armor slot.'),
		])
		e.addItem(i.t_cool_clothing, [
			Text.of('Cool clothing: cools you in the heat; your body temperature changes a little more slowly.'),
			Text.of('Metal: 1 level cooler, from hot down to just above freezing, and it reflects much of the heat of fires and other hot blocks. Diamond: 2 levels cooler in the same range.'),
			Text.of('Bone and shell: half a level cooler. Cool clothing: 1.5 levels cooler (half of that when not warm). Sun hats: cooler in the heat only.'),
			Text.of('Values are for a full set; each piece does its share. A cosmetic armor slot replaces the real one for temperature.'),
		])
		e.addItem(i.t_temperate_clothing, [
			Text.of('Temperate clothing: moves you toward comfortable from cold and heat alike, never past it.'),
			Text.of('Netherite: 2 levels toward comfortable, from heat and cold alike, never past it. Botania, echo, felsic, pneumatic and Thermoweave armor: 3 levels. Each felsic piece keeps out a quarter of the cold below chilly; a full set keeps you from getting colder than chilly. A full dragon set keeps you comfortable.'),
			Text.of('Wooden: half a level when cold or hot. Aprons, explorer and fishing hats, fez, bandanas: 1 level.'),
			Text.of('Values are for a full set; each piece does its share. A cosmetic armor slot replaces the real one for temperature.'),
		])
		e.addItem(i.t_food_warm, [Text.of('Warming food: body temperature 1 level warmer for 3 minutes, never past comfortable.')])
		e.addItem(i.t_food_cold, [Text.of('Cooling food: body temperature 1 level cooler for 3 minutes, never past comfortable.')])
		e.addItem(i.t_food_spicy, [Text.of('Spicy food: Spicy for 30 seconds. It burns you from the inside, half a heart every 3 seconds, past armor and shields. Fire, lava and heat do not hurt meanwhile, there are no heat penalties, and body temperature rises to hot.')])
	})
}
