// requires: creativeengineering
// Creative Engineering.
ServerEvents.recipes(e => {
	console.log('Treated wood starting')

	const R = global.NCH.forPack('creativeengineering')
	var i = global.item
	var f = global.fluid

	// ── Treated wood: creosote filling, Create and IE ──
	// Createaddition's tag recipe (125 mB, any planks) is replaced by the pack's own pair at the same amount.
	R.remove({ id: 'createaddition:filling/treated_wood_planks' }, e)

	R.createFilling(i.treated_wood_horizontal, [Fluid.of(f.creosote, 125), i.planks], e, 'treated_wood_planks')
	R.ieBottling(i.treated_wood_horizontal, f.t_creosote, i.planks, e, 'treated_wood_planks', 125)

	console.log('Treated wood finished')
})
