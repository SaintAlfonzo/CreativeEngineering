// priority: 1000
// Creative Atmosphere core: global.CAL (feature_writeup/creative_calendar.md 4.4). Startup script in the Calendar jar,
// loaded by Creative Common's startup loader after the pack's startup_scripts folder and before Creative Delight's and
// Creative Brewing's packs (both order AFTER creativeatmosphere), so global.NCH, global.tags and the dicts exist here, and
// CD and CB scripts can read global.CAL. Calendar has no nested members.
//
//   global.CAL.on('sereneseasons')    mod loaded (Platform.isLoaded); the seasons code steers Serene Seasons,
//                                     SeasonHUD, Better Days, Xaero's Minimap and Pretty Rain
//   global.CAL.feature('<id>')        a feature switch in creativeatmosphere-common.toml: 'seasons', 'crop_seasons',
//                                     'time' (each section's enabled key); read it inside an event callback (the config
//                                     loads after startup scripts)
//   global.CAL.recipes(() => { ... }) every recipe id the NCH helpers write inside is creativeatmosphere:<type>/<suffix>
//                                     (Calendar has no recipes yet)
console.info('[creativeatmosphere] core starting')

var $CalendarConfig = Java.loadClass('com.SaintAlfonzo.creativeatmosphere.CalendarConfig')

global.CAL = {
	modId: 'creativeatmosphere',

	on(modId) {
		return Platform.isLoaded(modId)
	},

	feature(id) {
		return !!$CalendarConfig.feature(id)
	},

	recipes(fn) {
		return global.NCH.withNamespace(global.CAL.modId, fn)
	},
}

console.info('[creativeatmosphere] core finished')
