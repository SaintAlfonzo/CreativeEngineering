// requires: creativeengineering
// Creative Engineering.
console.log('engineering tags starting')

ServerEvents.tags('item', e => {
	var t = global.tags
	var i = global.item
	var b = global.blocks

	// Bulb glass / carbon filament
	t.add(e, 'creativeengineering:bulb_glass', [
		i.glass, i.glass_bottle, i.quark_framed_glass,
		i.framed_glass, i.framed_glass_vertical, i.framed_glass_horizontal, i.framed_glass_tiled,
	])
	t.add(e, 'creativeengineering:carbon_filament', [i.paper, i.bamboo])

	t.add(e, 'forge:glass_panes', i.industrial_iron_window_pane)

	// Precision sawblade blueprint templates — the "shape reference" ingredient for the
	// vertical_planks / railing sawblades. No upstream tag exists for either shape, so the
	// blueprint recipes (server_scripts/engineering/blueprints.js, precision sawblades)
	// point at these. Keep in sync with the sawmill outputs generated in generation_scripts/sawmill.js.
	t.add(e, 'creativeengineering:vertical_planks', [
		i.vplanks_oak, i.vplanks_spruce, i.vplanks_birch,
		i.vplanks_jungle, i.vplanks_acacia, i.vplanks_dark_oak,
		i.vplanks_mangrove, i.vplanks_crimson, i.vplanks_warped,
		i.vplanks_ancient, i.vplanks_azalea, i.vplanks_blossom,
		i.vplanks_twisted,
	])
	t.add(e, 'creativeengineering:railings', [
		i.railing_oak, i.railing_spruce, i.railing_birch,
		i.railing_jungle, i.railing_acacia, i.railing_dark_oak,
		i.railing_mangrove, i.railing_crimson, i.railing_warped,
		i.railing_twisted,
		i.railing_ancient, i.railing_azalea, i.railing_blossom,
	])
})

ServerEvents.tags('block', e => {
	var t = global.tags
	var i = global.item

	// The industrial iron window and pane: the tags of Create's ornate iron pair.
	t.add(e, 'minecraft:impermeable', i.industrial_iron_window)
	t.add(e, 'forge:glass_panes', i.industrial_iron_window_pane)

	// Creative Oxidation's copper cauldron, as vanilla's
	t.add(e, 'minecraft:cauldrons', i.copper_cauldron)
	t.mineable(e, 'pickaxe', null, i.copper_cauldron)

	t.mineable(e, 'pickaxe', null, i.item_hatch)
})

console.log('engineering tags finished')
