// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r0102 (batches/r0102/fu_client.qb, by --file into kubejs/server_scripts). Never into the pack. It reads
// what the client of a singleplayer world shows or holds, so that text and numbers need no picture. r0101_ui_probe.js goes in with it.
//   /zfu brewsof POTION   JEI's brewing recipes that give POTION: one "brewsof POTION in=.. by=.. out=.." each, then "brewsof POTION n=.."
//   /zfu brewsby ITEM     how many brewing recipes take ITEM: "brewsby ITEM n=.."
//   /zfu bag LABEL        the open camera bag screen: slots, slots outside the panel, overlapping pairs, pictures the client has loaded
//   /zfu fov LABEL        the player's view factor from speed
//   /zfu ratio NAME A B   factor A / factor B
//   /zfu liquid LABEL     the drink types on the open Liquid Diet Log, as written: "liquid LABEL types=Milk 1/9;.."
//   /zfu tab ITEM TITLE   place of ITEM in the creative tab with that title (-1: not in it): "tab TITLE n=.. at=.."
// Output: "[zfu] ..." lines in logs/latest.log; a fault prints "[zfu] error ...".
(() => {
	const $ZStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $ZFields = Java.loadClass('org.apache.commons.lang3.reflect.FieldUtils')
	const $ZList = Java.loadClass('java.util.ArrayList')
	const $ZMc = Java.loadClass('net.minecraft.client.Minecraft')
	const kept = {}
	function out(s) { console.info('[zfu] ' + s) }
	function rd(o, field) { return $ZFields.readField(o, field, true) }
	function list(c) { return new $ZList(c) }
	function idOf(stack) { return String(Java.loadClass('net.minecraftforge.registries.ForgeRegistries').ITEMS.getKey(stack.getItem())) }
	function potionOf(stack) { return stack.nbt == null ? '-' : String(stack.nbt.getString('Potion')) }
	function screen(name) {
		var s = $ZMc.getInstance().screen
		if (s == null || String(s).indexOf(name) < 0) throw 'open screen is ' + s + ', not ' + name
		return s
	}
	function brews() {
		var jei = $ZFields.readDeclaredStaticField(Java.loadClass('com.SaintAlfonzo.cdevcapture.compat.CaptureJeiPlugin'), 'runtime', true)
		return Java.loadClass('org.apache.commons.lang3.stream.Streams')['stream(java.util.stream.Stream)'](
			jei.getRecipeManager().createRecipeLookup(Java.loadClass('mezz.jei.api.constants.RecipeTypes').BREWING).get())
			.collect(Java.loadClass('java.util.stream.Collectors').toList())
	}
	function ids(c, f) { var l = list(c), r = []; for (var i = 0; i < l.size(); i++) r.push(f(l.get(i))); return r }

	function run(line) {
		const a = line.split(' '), mc = $ZMc.getInstance()
		try {
			switch (a[0]) {
			case 'brewsof': {
				var all = brews(), n = 0
				for (var b = 0; b < all.size(); b++) {
					var o = all.get(b).getPotionOutput()
					if (potionOf(o) != a[1]) continue
					n++
					out('brewsof ' + a[1] + ' in=' + ids(all.get(b).getPotionInputs(), s => idOf(s) + '/' + potionOf(s)).join(',') + ' by=' + ids(all.get(b).getIngredients(), idOf).join(',') + ' out=' + idOf(o))
				}
				out('brewsof ' + a[1] + ' n=' + n); return
			}
			case 'brewsby': {
				var every = brews(), m = 0
				for (var c = 0; c < every.size(); c++) if (ids(every.get(c).getIngredients(), idOf).indexOf(a[1]) >= 0) m++
				out('brewsby ' + a[1] + ' n=' + m); return
			}
			case 'bag': {
				var s = screen('CameraBagScreen'), slots = list(s.getMenu().slots), outside = 0, over = 0, at = []
				var w = Number(s.getXSize()), h = Number(s.getYSize())
				for (var i = 0; i < slots.size(); i++) {
					var x = Number(slots.get(i).x), y = Number(slots.get(i).y)
					if (x < 8 || y < 17 || x + 16 > w - 8 || y + 16 > h - 8) outside++
					for (var j = 0; j < at.length; j++) if (Math.abs(at[j][0] - x) < 18 && Math.abs(at[j][1] - y) < 18) over++
					at.push([x, y])
				}
				var none = null, tex = mc.getTextureManager()
				var loaded = p => tex.getTexture(new ResourceLocation(p), none) != null
				out('bag ' + a[1] + ' slots=' + slots.size() + ' bag=' + s.getMenu().bagSize() + ' outside=' + outside + ' overlap=' + over + ' size=' + w + 'x' + h
					+ ' chest=' + loaded('minecraft:textures/gui/container/generic_54.png')
					+ ' solapplepie=' + (loaded('solapplepie:textures/gui/inventory.png') || loaded('solapplepie:textures/gui/slot.png'))); return
			}
			case 'fov': {
				var eff = mc.options.fovEffectScale(), was = Number(eff.get()), $ZD = Java.loadClass('java.lang.Double')
				if (was != 1) eff.set($ZD.valueOf(1))
				kept[a[1]] = Number(mc.player.getFieldOfViewModifier())
				if (was != 1) eff.set($ZD.valueOf(was))
				out('fov ' + a[1] + ' ' + kept[a[1]].toFixed(6) + ' speed='
					+ Number(mc.player.getAttributeValue(Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes').MOVEMENT_SPEED)).toFixed(4)); return
			}
			case 'ratio': out('ratio ' + a[1] + ' ' + (kept[a[2]] / kept[a[3]]).toFixed(4)); return
			case 'liquid': {
				var types = list(rd(screen('LiquidDietLogScreen'), 'types')), t = []
				for (var k = 0; k < types.size(); k++) t.push(rd(types.get(k), 'name') + ' ' + rd(types.get(k), 'had') + '/' + rd(types.get(k), 'all'))
				out('liquid ' + a[1] + ' types=' + t.join(';')); return
			}
			case 'tab': {
				var tabs = Java.loadClass('net.minecraft.world.item.CreativeModeTab').TABS, title = a.slice(2).join(' ')
				for (var q = 0; q < tabs.length; q++) {
					if (String(tabs[q].getDisplayName().getString()) != title) continue
					var got = Java.loadClass('net.minecraft.core.NonNullList').create()
					tabs[q].fillItemList(got)
					out('tab ' + title + ' n=' + got.size() + ' at=' + ids(got, idOf).indexOf(a[1])); return
				}
				out('error no tab ' + title); return
			}
			}
			out('error unknown verb ' + a[0])
		} catch (err) { out('error ' + line + ': ' + err) }
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zfu').requires(s => s.hasPermission(2)).then(C.argument('line', $ZStr.greedyString()).executes(ctx => {
			run($ZStr.getString(ctx, 'line'))
			return 1
		})))
	})
})()
