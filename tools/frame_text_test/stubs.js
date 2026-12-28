// What the client scripts of Creative Frames reach: events that call back at once, a tooltip helper that notes its rows.
var global = { item: {}, blocks: {}, fluids: {} }
var out = { names: [], tooltips: [], errors: [] }
var console = { error: function (t) { out.errors.push(String(t)) }, info: function () {}, log: function () {}, warn: function () {} }
global.tooltips = {
	col: { norm: 'gray', hint: 'green' },
	addTooltips: function (e) {
		for (var n = 1; n < arguments.length; n++) {
			var row = arguments[n]
			for (var k = 1; k < row.length; k++) if (row[k].length !== 2 || !row[k][1]) out.errors.push('bad line: ' + JSON.stringify(row[k]))
			out.tooltips.push([[].concat(row[0]), row.slice(1).map(function (l) { return l[0] })])
		}
	},
}
var ClientEvents = { lang: function (code, run) { run({ add: function (ns, key, name) { out.names.push([ns, key, name]) } }) } }
var ItemEvents = { tooltip: function (run) { run({}) } }
var StartupEvents = { init: function () {}, postInit: function () {}, registry: function () {} }   // item_dict.js
