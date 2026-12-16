// requires: creativeatmosphere
// priority: 1000
// Creative Atmosphere server scripts (feature_writeup/plan_cold_sweat.md section 5, row creative-split #1). Authored here
// in the pack folder (loads on /reload); the Elements build copies this tree into the jar at the same path
// (data/creativeatmosphere/kubejs/). tags/: walking on blocks (surface_tags.js), pass-through blocks (passthrough_tags.js),
// melting (melting_tags.js) and item physics (item_physics_tags.js). Their tag ids keep the creativecompat namespace.
// snow_recipes.js and snow_loot.js: snow block, layer and snowball recipes and drops (mod-integration #64).
// The startup half (item_physics.js) ships in the jar's kubejs_startup/creativeatmosphere/.
// Each script pack has its own scope: these scripts read only global.* (NCH, tags, item, blocks, fluid) at event time.
ServerEvents.loaded(e => {
	if (!global.itemPhysics) console.error('[creativeatmosphere] global.itemPhysics missing: the Elements jar\'s startup ' +
		'scripts did not run (Creative Common without the startup loader, or no creativeatmosphere jar in mods/)')
})
