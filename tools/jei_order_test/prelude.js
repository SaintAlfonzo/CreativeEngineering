// Stubs for loading the pack's startup scripts outside the game (tools/test_jei_order.sh)
var global = {}
var StartupEvents = { postInit: function () {}, registry: function () {} }
var Java = { loadClass: function () { return {} } } // only stored at load, never called here
var warnings = []
var console = { log: function () {}, info: function () {}, warn: function (s) { warnings.push(String(s)) }, error: function (s) { warnings.push(String(s)) } }
// every mod counts as present: the dumps hold the ids of the installed ones
global.has = function () { return true }
global.has.mod = function () { return true }
global.has.namespace = function (s) { return String(s).replace(/^[#@]/, '').split(':')[0] }
// the generated files a script names in global.genJson('...'), put here by JeiOrderTest
var genFiles = {}
global.genJson = function (path) { return genFiles[path] || null }
