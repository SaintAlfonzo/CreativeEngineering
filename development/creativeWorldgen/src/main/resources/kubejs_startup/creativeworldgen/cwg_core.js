// priority: 1000
// Creative Worldgen core: global.CWG (feature_writeup/creative_split.md 3.9, wave 5). Startup script in the Worldgen jar,
// loaded by Creative Common's startup loader after the pack's startup_scripts folder, so global.NCH, global.tags and the
// dicts already exist here. The server scripts are in kubejs/data/creativeworldgen/kubejs/ (_worldgen_core.js).
//
//   global.CWG.on('moremooblooms')     mod loaded; read it inside an event callback
//   global.CWG.recipes(() => { ... })   every recipe id the NCH helpers write inside is creativeworldgen:<type>/<suffix>
//                                       (no Worldgen script writes recipes yet)
// Loot rules go to Creative Loot's engine: global.LOOT.rules(L => { ... }) (kubejs_startup/creativeloot/loot_core.js).
console.info('[creativeworldgen] core starting')

global.CWG = {
	modId: 'creativeworldgen',

	on(member) {
		return Platform.isLoaded(member)
	},

	// idLoaded('farmersdelight:rice') / idLoaded('creativeworldgen:wild/cave_carrots/core'): the id's mod is loaded and,
	// for a worldgen id this jar only defines in an optional packs/<modid>/ folder (ModDataPacks), that pack is on.
	// The mod guard of every worldgen server script: a namespace check alone passes creativeworldgen ids whose
	// data names another mod, and a biome modifier naming an absent feature fails datapack validation.
	idLoaded(id) {
		var s = String(id)
		if (s.charAt(0) === '#') s = s.substring(1)
		var c = s.indexOf(':')
		var ns = c < 0 ? 'minecraft' : s.substring(0, c)
		if (ns !== 'minecraft' && ns !== 'creativeworldgen' && !Platform.isLoaded(ns)) return false
		return global.CWG._packs().available(c < 0 ? 'minecraft:' + s : s) == true
	},

	_packs() {
		return global.CWG._packsClass || (global.CWG._packsClass = Java.loadClass('com.SaintAlfonzo.creativeworldgen.compat.ModDataPacks'))
	},

	recipes(fn) {
		return global.NCH.withNamespace(global.CWG.modId, fn)
	},
}

// The config sections of CWGConfig: NCH.cfg finds them by section name.
global.NCH.registerConfig(global.CWG.modId, 'com.SaintAlfonzo.creativeworldgen.CWGConfig')

console.info('[creativeworldgen] core finished')
