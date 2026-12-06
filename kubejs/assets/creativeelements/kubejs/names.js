// requires: creativeelements
// SPDX-License-Identifier: GPL-3.0-only
// Creative Elements: display names.
ClientEvents.lang('en_us', e => {
	// Cold Sweat (plan_cold_sweat.md 2.14): its smokestack is the Hearth's chimney, not Steam 'n' Rails' smokestacks;
	// its boiler is a heater, not Create's steam boiler or the decorative boilers
	e.renameItem(global.item.cs_smokestack, 'Hearth Smokestack')
	e.renameItem(global.item.cs_boiler, 'Heating Boiler')
})
