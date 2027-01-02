// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r0102 (batches/r0102/fu_server.qb copies it into the server's kubejs/server_scripts). Never into the pack.
//   /zsv food ITEM   what Raspberry Pie and Spice of Life hold for ITEM: "[zsv] food ITEM diversity=.. drink=.. counted=.."
//   /zsv mixin CLASS PART   whether CLASS has a method whose name holds PART, that is: whether that mixin is in
(() => {
	const $ZStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $ZReg = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	function run(line) {
		try {
			const a = line.split(' ')
			if (a[0] == 'mixin') {
				const all = Java.loadClass('java.util.Arrays').toString(Java.loadClass('org.apache.commons.lang3.ClassUtils').getClass(a[1]).getDeclaredMethods())
				console.info('[zsv] mixin ' + a[1] + ' ' + a[2] + '=' + (String(all).indexOf(a[2]) >= 0)); return
			}
			const item = $ZReg.ITEMS.getValue(new ResourceLocation(a[1]))
			if (String($ZReg.ITEMS.getKey(item)) != a[1]) throw 'no item ' + a[1]
			console.info('[zsv] food ' + a[1] + ' diversity=' + Java.loadClass('com.SaintAlfonzo.solraspberrypie.logic.Diversity').value(item)
				+ ' drink=' + Java.loadClass('com.SaintAlfonzo.solraspberrypie.logic.Drinks').isDrink(item)
				+ ' counted=' + Java.loadClass('com.tarinoita.solsweetpotato.SOLSweetPotatoConfig').shouldCount(item))
		} catch (err) { console.info('[zsv] error ' + line + ': ' + err) }
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zsv').requires(s => s.hasPermission(2)).then(C.argument('line', $ZStr.greedyString()).executes(ctx => {
			run($ZStr.getString(ctx, 'line'))
			return 1
		})))
	})
})()
