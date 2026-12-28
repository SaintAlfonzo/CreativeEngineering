// SPDX-License-Identifier: GPL-3.0-only
// Held effects with unlessCrouching (B4): runs Creative Common's kubejs/effects/tool_effects.js and armor_effects.js on
// stubs. Run by tools/test_effect_rules.sh from the repo root.
const fs = require('fs')
const vm = require('vm')
const COMMON = 'development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/effects/'

let kept = [], ticks = {}, bad = 0, ok = 0
const check = (name, got, want) => {
	if (JSON.stringify(got) === JSON.stringify(want)) ok++
	else { bad++; console.log(`FAIL ${name}: got ${JSON.stringify(got)}, want ${JSON.stringify(want)}`) }
}
const effect = id => ({ id, getCategory: () => 'BENEFICIAL' })
const ctx = vm.createContext({
	console: { log() {}, warn: console.log },
	global: { effect: { resolve: effect } },
	Java: { loadClass: name => name.endsWith('GearEffects')
		? { keep: (p, me, dur, amp) => kept.push([me.id, dur, amp]), hitItem: () => '' }
		: { mark() {}, HARMFUL: 'HARMFUL', capAmplifier: (me, amp) => me.id === 'minecraft:darkness' ? 0 : amp } },
	EntityEvents: { hurt() {} },
	PlayerEvents: { tick: f => { ticks.held = f } },
})
for (const f of [COMMON + 'armor_effects.js', COMMON + 'tool_effects.js', 'kubejs/data/creativecommon/kubejs/effects/tool_effects.js']) {
	vm.runInContext(`(function () {${fs.readFileSync(f, 'utf8')}\n})()`, ctx, { filename: f })
}
const G = ctx.global
G.toolEffects.held('t:pick', { effect: 'minecraft:haste', amplifier: 1, unlessCrouching: true })
G.toolEffects.held('t:pick', { effect: 'minecraft:night_vision' })
const stack = id => ({ isEmpty: () => !id, getItem: () => ({ getId: () => id }) })
const run = crouching => {
	kept = []
	ticks.held({ getPlayer: () => ({ getLevel: () => ({ isClientSide: () => false }), isCrouching: () => crouching,
		getMainHandItem: () => stack('t:pick'), getOffhandItem: () => stack(null) }) })
	return kept
}
check('standing', run(false), [['minecraft:haste', 10, 1], ['minecraft:night_vision', 40, 0]])
check('crouching', run(true), [['minecraft:night_vision', 40, 0]])
const lines = G.armorEffects._buildTooltipLines('While held', G.toolEffects.HELD['t:pick'])
check('tooltip', [lines.length, /Haste II .*\(infinite, not while crouching\)$/.test(lines[1]), /\(infinite\)$/.test(lines[2])], [3, true, true])
const capped = G.armorEffects._buildTooltipLines('On hit', [{ effect: 'minecraft:darkness', amplifier: 1 }])
check('tooltip shows the capped level', / II/.test(capped[1]), false)
console.log(`held effects: ${ok} ok, ${bad} failed`)
process.exit(bad ? 1 : 0)
