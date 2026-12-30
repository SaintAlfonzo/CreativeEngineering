// SPDX-License-Identifier: GPL-3.0-only
// Runs Creative Brewing's potions.js with stubs and checks its brewing mixes (potions/potions #7): no two mixes take the
// same reagent on the same potion, every creativecommon potion a mix names is registered by Creative Common, and each
// of those has a name for all four bottle kinds; and the colors of the two walkers. Run by tools/test_effect_rules.sh.
const fs = require('fs')
const vm = require('vm')
const CC = 'development/creativeCommon/src/main/'
const LIB = CC + 'resources/kubejs_startup/creativecommon/'
const read = f => fs.readFileSync(f, 'utf8')

const mixes = []
const ctx = {
	console: { log() {}, warn: m => { throw new Error(m) }, error: m => { throw new Error(m) } },
	Java: { loadClass: () => ({
		POTION: { containsKey: () => true, get: rl => rl.id },
		ITEM: { containsKey: () => true },
	}) },
	Ingredient: { of: r => ({ r, isEmpty: () => false }) },
	Platform: { isLoaded: () => true },
	StartupEvents: { registry() {}, postInit() {} },
	MoreJSEvents: { registerPotionBrewing: f => f({
		addPotionBrewing: (ing, from, to) => mixes.push([ing.r, from, to]),
		removeByPotion() {},
	}) },
}
ctx.global = ctx
ctx.has = () => true
vm.createContext(ctx)
// new ResourceLocation(...) comes from the same stub: make it constructible
const cls = function (s) { this.id = String(s) }
cls.POTION = { containsKey: () => true, get: rl => rl.id }
cls.ITEM = { containsKey: () => true }
ctx.Java.loadClass = () => cls
for (const f of ['_lib/item_dict.js', '_lib/effect_dict.js', 'effects/potions.js']) vm.runInContext(`(function(){${read(LIB + f)}\n})()`, ctx)
vm.runInContext(`(function(){${read('development/creativeBrewing/src/main/resources/kubejs_startup/creativebrewing/potions.js')}\n})()`, ctx)

const bad = []
const seen = {}
for (const [r, from, to] of mixes) {
	const k = `${from} + ${r}`
	if (seen[k]) bad.push(`${k} gives ${seen[k]} and ${to}`)
	seen[k] = to
}

const java = read(CC + 'java/com/SaintAlfonzo/creativecommon/effect/CommonPotions.java')
const made = new Set([...java.matchAll(/POTIONS\.register\("(\w+)"/g)].map(m => m[1]))
for (const m of java.matchAll(/new Row\("(\w+)",[\s\S]*?(true|false)\)/g)) {
	made.add(m[1]).add('long_' + m[1])
	if (m[2] === 'true') made.add('strong_' + m[1])
}
for (const [n, p] of Object.entries(ctx.creativePotions)) {
	made.add(n)
	if (p.long) made.add('long_' + n)
	if (p.strong) made.add('strong_' + n)
}
const lang = JSON.parse(read(CC + 'resources/assets/creativecommon/lang/en_us.json'))
const used = new Set(mixes.flatMap(m => [m[1], m[2]]).filter(p => p.startsWith('creativecommon:')).map(p => p.slice(15)))
for (const n of used) {
	if (!made.has(n)) bad.push(`${n} is not registered`)
	for (const kind of ['potion', 'splash_potion', 'lingering_potion', 'tipped_arrow']) {
		if (!lang[`item.minecraft.${kind}.effect.${n}`]) bad.push(`no name for ${kind} ${n}`)
	}
}
const want = { 'minecraft:awkward + minecraft:lily_pad': 'water_walker', 'creativecommon:water_walker + minecraft:fermented_spider_eye': 'lava_walker',
	'minecraft:thick + minecraft:iron_block': 'magnet', 'minecraft:awkward + minecraft:experience_bottle': 'experience' }
for (const [k, v] of Object.entries(want)) if (seen[k] !== 'creativecommon:' + v) bad.push(`${k} gives ${seen[k]}, not ${v}`)

// Water Walker is blue (ruling L38), no other effect of the last dump has that color, Lava Walker keeps its orange-red
const VINERY = 'development/creativeBrewing/members/vinery/src/main/java/net/satisfy/vinery/core/effect/'
const color = f => parseInt(read(VINERY + f).match(/super\(MobEffectCategory\.\w+, 0x([0-9A-Fa-f]{6})\)/)[1], 16)
const water = color('WaterWalkerEffect.java')
if (!((water & 255) > 200 && (water & 255) > 2 * (water >> 16))) bad.push('Water Walker is not blue: ' + water.toString(16))
if (color('LavaWalkerEffect.java') !== 0xCC3300) bad.push('Lava Walker changed its color')
for (const mod of Object.values(JSON.parse(read('kubejs/exported/mob_effects.json')))) {
	for (const [id, e] of Object.entries(mod)) if (id !== 'vinery:water_walker' && parseInt(e.color.slice(1), 16) === water) bad.push(`${id} has Water Walker's color`)
}
console.log(bad.length ? bad.map(b => 'FAIL ' + b).join('\n') : `potion mixes: ok (${mixes.length} mixes, ${used.size} potions)`)
process.exit(bad.length ? 1 : 0)
