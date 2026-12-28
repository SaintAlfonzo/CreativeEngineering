// requires: creativedevtools
// priority: 1000
// Creative Devtools server scripts (feature_writeup/creative_devtools.md 1). Authored here in the pack folder (loads on
// /reload when the Devtools jar is installed); the Devtools build copies this tree into the jar at the same path
// (data/creativedevtools/kubejs/). Never shipped to players. Folders: dump/ (/dumpall, the /dump* commands,
// /recipescan), create/ (test recipes), flowerworld/ (the Flower Test world).
//
// The pack's guard helper stays in its own script pack (server_scripts/_lib/java_guard.js: the loot scripts use it at
// runtime). A script pack only sees another pack's globals, so this wrapper gives the Devtools scripts the same name,
// resolved when called (after every pack has loaded). writeExportJson is Devtools' own (below).
function guardThrowable(fn) {
	return global.guardThrowable(fn)
}

// The dumps write off the server tick (plan_serious_fixes.md D7, ruling BUG-N1): the data is gathered and converted
// on the tick, then Creative Devtools' DumpWriter writes the file on its worker thread and logs
// "[creativedevtools] dump written: <path>" when it is on disk (rows wait for that line, not the chat reply).
// Same output and null-deletes rule as JsonIO.write; arrays are refused as in export_io.js.
var $DumpWriter = null
function writeExportJson(path, data) {
	if (Array.isArray(data)) {
		throw new Error(`writeExportJson(${path}): JsonIO.write turns an array into "delete the file" - wrap it in an object`)
	}
	if (!$DumpWriter) $DumpWriter = Java.loadClass('com.SaintAlfonzo.creativedevtools.dump.DumpWriter')
	$DumpWriter.writeJson(path, data)
}

ServerEvents.loaded(e => {
	if (!global.CDV) {
		console.error('[creativedevtools] global.CDV missing: the Devtools jar\'s startup script did not run ' +
			'(Creative Common without the startup loader, or no creativedevtools jar in mods/)')
		return
	}
	if (!global.guardThrowable) {
		console.error('[creativedevtools] global.guardThrowable missing: the pack\'s ' +
			'server_scripts/_lib/java_guard.js did not run; the dumps will fail')
	}
	console.info('[creativedevtools] server scripts ready')
})
