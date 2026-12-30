// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r1230 (tools/scratch_query/batches/r1230/a_server.qb). qrun.py copies it into a scratch
// server's kubejs/server_scripts; never into the pack.
//   /zr30 smith BASE|ADDITION     the smithing recipe that takes the two stacks ("id" or "id{snbt}"): recipe id, result, NBT
//   /zr30 stacks                  every entry of generation_scripts/stacks/stack_sizes.json against the live max stack size
// Output: "[zr30] ..." lines in logs/latest.log, then "[zr30] done".
(() => {
	const $RArgs = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $RReg = Java.loadClass('net.minecraft.core.Registry')
	const $RType = Java.loadClass('net.minecraft.world.item.crafting.RecipeType')
	const $RCont = Java.loadClass('net.minecraft.world.SimpleContainer')
	function out(s) { console.info('[zr30] ' + s) }
	function stackOf(cell) {
		let i = cell.indexOf('{')
		return i < 0 ? Item.of(cell, 1) : Item.of(cell.substring(0, i), 1, cell.substring(i))
	}
	function run(server, line) {
		try {
			let i = String(line).indexOf(' '), what = i < 0 ? String(line) : String(line).substring(0, i)
			if (what == 'smith') {
				let cells = String(line).substring(i + 1).split('|')
				let c = new $RCont['(int)'](2)
				c.setItem(0, stackOf(cells[0]))
				c.setItem(1, stackOf(cells[1]))
				let found = server.getRecipeManager().getRecipeFor($RType.SMITHING, c, server.overworld())
				if (!found.isPresent()) out('smith: no recipe')
				else {
					let res = found.get().assemble(c)
					out('smith: recipe ' + found.get().getId() + ' -> ' + res.getCount() + ' ' + $RReg.ITEM.getKey(res.getItem()) + ' nbt ' + res.nbt)
				}
			} else if (what == 'stacks') {
				let data = JSON.parse(String(JsonIO.readString('kubejs/generation_scripts/stacks/stack_sizes.json')))
				let ok = 0, bad = [], missing = []
				Object.keys(data.sizes).forEach(size => data.sizes[size].forEach(entry => {
					let id = entry.indexOf(':') >= 0 ? entry : global.item[entry]
					if (typeof id !== 'string') { missing.push(entry); return }
					let st = Item.of(id, 1)
					if (st.isEmpty()) { missing.push(id); return }
					if (st.getMaxStackSize() == Number(size)) ok++
					else bad.push(id + '=' + st.getMaxStackSize() + ' not ' + size)
				}))
				out('stacks: ok ' + ok + ' wrong ' + bad.length + ' missing ' + missing.length)
				if (bad.length) out('stacks wrong: ' + bad.slice(0, 25).join(', '))
				if (missing.length) out('stacks missing: ' + missing.slice(0, 25).join(', '))
			} else out('unknown ' + what)
		} catch (err) { out('error: ' + err) }
		out('done')
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zr30').then(C.argument('line', $RArgs.greedyString()).executes(ctx => {
			run(ctx.source.server, $RArgs.getString(ctx, 'line'))
			return 1
		})))
	})
})()
