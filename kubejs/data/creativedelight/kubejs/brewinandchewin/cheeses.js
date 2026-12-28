// requires: creativedelight
// requires: brewinandchewin
// Chalky Cheese (red_mushroom_cheese) and Cyan Cheese (warped_cheese) (dishes/ingredients #9), made as Brewin's Flaxen and
// Scarlet Cheese, with the same sweetener slots (creativebrewing brewinandchewin/alcohol.js): the Keg ferments
// 1000 mB of cow or goat milk, a honeycomb takes it out as an unripe wheel, which ripens when placed. Blocks and items:
// food/cheese/CheeseRegistry.java. Keg times follow the other cheeses.
ServerEvents.recipes(e => {
	if (!global.CD) return

	var i = global.item
	var f = global.fluid
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		R.bncFermenting(Fluid.of(f.red_mushroom_cheese, 1000), [i.red_mushroom, i.red_mushroom, i.any_sweetener_brewing], f.t_animal_milk, e,
			'red_mushroom_cheese_from_milk', { temperature: 4, category: 'meals' })
		R.bncFermenting(Fluid.of(f.warped_cheese, 1000), [i.warped_fungus, i.nether_wart, i.sugar], f.t_animal_milk, e,
			'warped_cheese_from_milk', { temperature: 5, category: 'meals' })
		;['red_mushroom_cheese', 'warped_cheese'].forEach(n => {
			var wheel = i[n + '_wheel'], wedge = i[n + '_wedge']
			R.bncPouring(i['unripe_' + n + '_wheel'], f[n], e, 'unripe_' + n + '_wheel', 1000, i.honeycomb)
			R.fdCutting(wheel, i.any_knife, Item.of(wedge, 4), e, n + '_wheel')
			R.shaped(wheel, ['ww', 'ww'], { w: wedge }, e, n + '_wheel_from_wedges')
		})
	})
})
