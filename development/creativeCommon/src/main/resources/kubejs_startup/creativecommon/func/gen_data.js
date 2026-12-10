// priority: 2000
// global.genText(path): text of a file under the instance's kubejs/ folder, or null when missing, like
// JsonIO.readString. For generated data (kubejs/generation_scripts/...) a missing instance file falls back to the copy
// inside the Creative jar that ships it (WorldgenFiles), so the jars work in an instance without the pack's kubejs/
// folder. The instance file always wins: /cdevgen output and hand edits apply with /reload, no rebuild.
//   var cfg = JSON.parse(String(global.genText('kubejs/generation_scripts/worldgen/season_types.json')))
// global.genJson(path): the same, parsed; null when missing.

global.genText = function (path) {
	var text = global.genText._files.readText(String(path))
	return text == null ? null : String(text)
}
global.genText._files = Java.loadClass('com.SaintAlfonzo.creativecommon.util.WorldgenFiles')

global.genJson = function (path) {
	var text = global.genText(path)
	return text == null ? null : JSON.parse(text)
}

// global.genCsv(path): the rows of a CSV file (header row, UTF-8, RFC 4180 quoting) as objects keyed by the header, read
// like global.genText (instance first, then the jar copy of generated data); null when missing. Blank lines and lines
// starting with '#' are skipped.
//   var rows = global.genCsv('kubejs/generation_scripts/electrified/insulated_overrides.csv')
global.genCsv = function (path) {
	var text = global.genText(path)
	return text == null ? null : global.genCsv.parse(text)
}
global.genCsv.parse = function (text) {
	var lines = [], row = [], field = '', quoted = false, i, c
	text = String(text).replace(/^\uFEFF/, '')
	for (i = 0; i < text.length; i++) {
		c = text.charAt(i)
		if (quoted) {
			if (c === '"' && text.charAt(i + 1) === '"') { field += '"'; i++ }
			else if (c === '"') quoted = false
			else field += c
		} else if (c === '"') quoted = true
		else if (c === ',') { row.push(field); field = '' }
		else if (c === '\n' || c === '\r') {
			if (c === '\r' && text.charAt(i + 1) === '\n') i++
			row.push(field); lines.push(row); row = []; field = ''
		} else field += c
	}
	if (field !== '' || row.length > 0) { row.push(field); lines.push(row) }
	lines = lines.filter(function (r) { return !(r.length === 1 && r[0].trim() === '') && r[0].charAt(0) !== '#' })
	if (lines.length === 0) return []
	var head = lines[0].map(function (h) { return h.trim() })
	return lines.slice(1).map(function (r) {
		var o = {}
		head.forEach(function (h, k) { o[h] = r[k] === undefined ? '' : r[k].trim() })
		return o
	})
}
