// requires: brewinandchewin
// The Keg's fluids of the red mushroom and warped cheeses (dishes/ingredients #9): like Brewin's cheese fluids they are
// only poured into an unripe wheel. Drawn with the Flaxen and Scarlet Cheese fluids' textures. Restart to apply.
StartupEvents.registry('fluid', e => {
	var f = global.fluid
	var reg = global.reg.forPack('creativedelight')
	;[[f.red_mushroom_cheese, 'Red Mushroom Cheese', 'flaxen_cheese'], [f.warped_cheese, 'Warped Cheese', 'scarlet_cheese']].forEach(c =>
		reg.fluid(e, c[0]).displayName(c[1]).stillTexture('brewinandchewin:block/' + c[2] + '_still')
			.flowingTexture('brewinandchewin:block/' + c[2] + '_flow').noBucket().noBlock())
})
