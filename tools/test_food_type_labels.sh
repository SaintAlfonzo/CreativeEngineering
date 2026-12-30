#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Runs the food type tooltip script (kubejs/assets/creativedelight/kubejs/creativedelight/food_type_tooltip.js) and
# global.tooltips.addTooltipTags in node, against every type of food_types.json and the item dictionary: each type gives
# its own label, once, and a food without a type gets no line. No game needed.
set -euo pipefail
cd "$(dirname "$0")/.."
node - <<'JS'
const fs = require('fs'), vm = require('vm')
const dict = fs.readFileSync('development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js', 'utf8')
const item = {}
for (const m of dict.matchAll(/^i\.(t_\w+)\s*=\s*'(#[^']+)'/gm)) item[m[1]] = m[2]
let checks = 0, fails = 0
const eq = (got, want, what) => { checks++; if (JSON.stringify(got) !== JSON.stringify(want)) { fails++; console.log(`FAIL ${what}: got ${JSON.stringify(got)}, want ${JSON.stringify(want)}`) } }
let on = true, handlers = []
const e = { addAdvancedToAll: f => handlers.push(f), add() {} }
const g = { item, CD: { qol: id => id === 'foodTypeTooltip' && on } }
const run = (file, extra) => vm.runInNewContext(fs.readFileSync(file, 'utf8'), { global: g, console, Text: { of: x => x }, ItemEvents: { tooltip: f => f(e) }, Java: { loadClass: () => ({}) }, ...extra })
run('kubejs/assets/creativecommon/kubejs/_lib/tooltips.js')
run('kubejs/assets/creativedelight/kubejs/creativedelight/food_type_tooltip.js')
eq(handlers.length, 1, 'one tooltip handler')
const lines = tags => { const text = []; text.add = l => text.push(l); handlers.forEach(h => h({ hasTag: t => tags.includes(t) }, false, text)); return text.map(l => l.text) }
const seen = {}
for (const type of Object.keys(JSON.parse(fs.readFileSync('kubejs/generation_scripts/food/food_types.json', 'utf8')).types)) {
	const parts = type.split('/'), tags = ['creativedelight:food_type']
	parts.forEach((_, n) => tags.push('creativedelight:food_type/' + parts.slice(0, n + 1).join('/')))
	const got = lines(tags)
	eq(got.length, 1, type + ' has one line')
	eq(seen[got[0]], undefined, type + ' has a label of its own, "' + got[0] + '"')
	seen[got[0]] = type
}
eq([seen['Feast'], seen['Sweets'], seen['Fruit']], ['meal/feast', 'sweet', 'raw/fruit'], 'labels sit on their types')
eq(lines([]), [], 'no type, no line')
on = false
eq(lines(['creativedelight:food_type', 'creativedelight:food_type/soup']), [], 'switched off')
handlers = []
g.tooltips.addTooltipTags(e, ['#a:b', ['one', 'gray'], ['two', 'green']], ['#c:d', ['three', 'gray']])
eq([lines(['a:b']), lines(['c:d']), lines(['x:y'])], [['one', 'two'], ['three'], []], 'addTooltipTags')
console.log(fails ? `${fails} FAILED of ${checks}` : `ALL ${checks} OK`)
process.exit(fails ? 1 : 0)
JS
