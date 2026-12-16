// requires: creativeatmosphere
// SPDX-License-Identifier: GPL-3.0-only
// Creative Atmosphere: display names.
ClientEvents.lang('en_us', e => {
	// Cold Sweat (plan_cold_sweat.md 2.14): its smokestack is the Hearth's chimney, not Steam 'n' Rails' smokestacks;
	// its boiler is a heater, not Create's steam boiler or the decorative boilers
	if (global.has('cold_sweat')) {
		e.renameItem(global.item.cs_smokestack, 'Hearth Smokestack')
		e.renameItem(global.item.cs_boiler, 'Heating Boiler')
	}
	// Power Grid's Thermometer block reads machine heat; Cold Sweat's Thermometer reads the air (plan_cold_sweat.md 2.6,
	// temperature #7). Lang keys, not an item id: Power Grid has no item_dict entry, and its display source shares the name.
	e.add('powergrid', 'block.powergrid.thermometer', 'Wire Thermometer')
	e.add('powergrid', 'powergrid.display_source.thermometer', 'Wire Thermometer')
})
