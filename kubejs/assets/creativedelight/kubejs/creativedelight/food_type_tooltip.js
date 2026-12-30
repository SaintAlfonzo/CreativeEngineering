// requires: creativedelight
// The food type line on every typed food ("Feast", "Sweets", "Fruit"), switch [qol] foodTypeTooltip. The types and their
// foods: feature_writeup/food.md 2.1, kubejs/generation_scripts/food/food_types.json, tags from food_type_tags.js. A
// nested type is in its parents' tags too, so the deeper types come first. Tags sync on join, so the check runs per
// tooltip. tools/test_food_type_labels.sh fails when a type has no label.
var FOOD_TYPE_LABELS = [
	['t_food_raw_veggie_sliced', 'Raw Vegetable Cut'],
	['t_food_raw_veggie', 'Raw Vegetable'],
	['t_food_raw_fruit', 'Fruit'],
	['t_food_raw_meat_sliced', 'Raw Meat Cut'],
	['t_food_raw_meat', 'Raw Meat'],
	['t_food_raw_fish_sliced', 'Raw Fish Cut'],
	['t_food_raw_fish', 'Raw Fish'],
	['t_food_cooked_veggie_sliced', 'Cooked Vegetable Cut'],
	['t_food_cooked_veggie', 'Cooked Vegetable'],
	['t_food_cooked_fruit', 'Cooked Fruit'],
	['t_food_cooked_meat_sliced', 'Cooked Meat Cut'],
	['t_food_cooked_meat', 'Cooked Meat'],
	['t_food_cooked_fish_sliced', 'Cooked Fish Cut'],
	['t_food_cooked_fish', 'Cooked Fish'],
	['t_food_egg', 'Egg'],
	['t_food_baked', 'Baked'],
	['t_food_dairy', 'Dairy'],
	['t_food_sweet_pancake', 'Pancakes'],
	['t_food_sweet', 'Sweets'],
	['t_food_handheld_skewer', 'Skewer'],
	['t_food_handheld', 'Handheld'],
	['t_food_salad', 'Salad'],
	['t_food_soup', 'Soup'],
	['t_food_meal_feast', 'Feast'],
	['t_food_meal', 'Meal'],
	['t_food_drink_alcohol', 'Alcohol'],
	['t_food_drink', 'Drink'],
	['t_food_golden_enchanted', 'Enchanted Golden Food'],
	['t_food_golden', 'Golden Food'],
	['t_food_ingredient', 'Ingredient'],
	['t_food_hazard', 'Risky Food'],
	['t_food_special', 'Special'],
	['t_food_canned', 'Canned Food'],
]

ItemEvents.tooltip(e => {
	if (!global.CD) return
	var i = global.item
	var tagOf = key => String(i[key]).replace(/^#/, '')
	var T_ANY = tagOf('t_food_type')
	var types = FOOD_TYPE_LABELS.map(row => ({ tag: tagOf(row[0]), label: row[1] }))
	e.addAdvancedToAll((item, advanced, text) => {
		if (!item.hasTag(T_ANY) || !global.CD.qol('foodTypeTooltip')) return
		for (var n = 0; n < types.length; n++) {
			if (!item.hasTag(types[n].tag)) continue
			text.add(Text.of(global.tooltips.buildTooltipLine([types[n].label, global.tooltips.col.text])))
			return
		}
	})
})
