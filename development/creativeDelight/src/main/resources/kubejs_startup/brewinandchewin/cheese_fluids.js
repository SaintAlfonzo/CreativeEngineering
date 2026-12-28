// requires: brewinandchewin
// The Keg's fluids of Chalky Cheese (red_mushroom_cheese) and Cyan Cheese (warped_cheese) (dishes/ingredients #9): like
// Brewin's cheese fluids they are only poured into an unripe wheel. Textures: Brewin's in the unripe wheels' colors.
// Restart to apply.
StartupEvents.registry('fluid', e => {
	var f = global.fluid
	var reg = global.reg.forPack('creativedelight')
	;[[f.red_mushroom_cheese, 'Chalky Cheese', 'red_mushroom_cheese'], [f.warped_cheese, 'Cyan Cheese', 'warped_cheese']].forEach(c =>
		reg.fluid(e, c[0]).displayName(c[1]).stillTexture('creativedelight:block/cheese/' + c[2] + '_still')
			.flowingTexture('creativedelight:block/cheese/' + c[2] + '_flow').noBucket().noBlock())
})
