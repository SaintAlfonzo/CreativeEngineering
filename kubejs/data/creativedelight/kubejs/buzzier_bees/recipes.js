// requires: creativedelight
// requires: buzzier_bees
// Buzzier Bees food recipe changes. Non-member file: recipe ids are creativedelight:<type>/<suffix>
// (global.CD.recipes).
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {

		//Honey
		//Honey item removals
		R.remove({ id: 'buzzier_bees:honey/honey_apple' }, e)
		// Honey bread takes a honeycomb for the bottle (food-tuning #80); its pot recipe: create/filling_pot_mirrors.js
		R.replaceInput({ id: 'buzzier_bees:honey/honey_bread' }, i.honey_bottle, [i.honey_bottle, i.honeycomb], e)
		// Plain loaves only: toast with honey is More Delight's toast (moredelight/recipes.js)
		R.replaceInput({ id: 'buzzier_bees:honey/honey_bread' }, i.minecraft_bread, i.t_bread_loaf, e)
	})
})
