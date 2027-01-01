// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe for run r0101 (batches/r0101/k_ui.qb, by --file into kubejs/server_scripts). Never into the pack. It
// reads what the client of a singleplayer world shows or holds, so that text and numbers need no picture.
//   /zui fov LABEL           the player's view factor from speed: "fov LABEL 1.234567"
//   /zui fovshare A B C      of the labels plain, with the bonus, with the bonus at [fleet_footed] fov 1: "fovshare 0.125"
//   /zui fogcolor LABEL      fog color of the biome the player is in: "fogcolor LABEL minecraft:basalt_deltas 000000"
//   /zui books               enchanted books in the order of the JEI list: "books n=.. enchantments=.. split=.. unordered=.. gaps=.."
//   /zui panel LABEL         loss list of the open Diet Bonuses panel: "panel LABEL n=.. op=..", then one "panel LABEL i: text"
//   /zui ladder LABEL        icons of the Diet Ladder page: one "ladder LABEL threshold=.. n=.. cols=.. rows=.. more=.." per point
//   /zui liquid LABEL        Liquid Diet Log: counts, columns, page, tasted items
//   /zui slots LABEL         the open JEI page: "slots LABEL recipes=.. slots=.. items=.." (slots and items of the first recipe)
//   /zui brews               JEI's brewing recipes: "brews n=.. swiftness=.. dioxide=.."
//   /zui info ITEM           sentences of ITEM's JEI information pages: "info ITEM i: text"
//   /zui collapsed EFFECT    "collapsed EFFECT true"
//   /zui overlay LABEL       the line above the hotbar: "overlay LABEL time=.. text=.."
//   /zui claims LABEL X Z    claim of a chunk as Xaero's map gets it: "claims LABEL true tip=.."
//   /zui tipshown LABEL      loading tips of this player: "tipshown LABEL all=.. nether=.. end=.. hidden_nether=.. hidden_end=.."
//   /zui tip LABEL ID        one tip: "tip LABEL weight=.. shows=.. text=.."
//   /zui deck ID PLAIN       draws from a real deck until PLAIN came 20 times: "deck ID=.. PLAIN=.."
//   /zui mixins              "mixin SignTextDistance ok" (or "missing ..."), "seasons seasonal=.. dimension=.. config=..": remembered answers
//   /zui dh                  "dh ignored nether=true overworld=false", and "dh level NAME nogeneration=.." per level
// Output: "[zui] ..." lines in logs/latest.log; a fault prints "[zui] error ...".
(() => {
	const $ZStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $ZFields = Java.loadClass('org.apache.commons.lang3.reflect.FieldUtils')
	const $ZList = Java.loadClass('java.util.ArrayList')
	const $ZMc = Java.loadClass('net.minecraft.client.Minecraft')
	const kept = {}
	function out(s) { console.info('[zui] ' + s) }
	function rd(o, field) { return $ZFields.readField(o, field, true) }
	// the lists of the game's classes are often immutable, which Rhino cannot call
	function list(c) { return new $ZList(c) }
	function streamed(s) {
		return Java.loadClass('org.apache.commons.lang3.stream.Streams')['stream(java.util.stream.Stream)'](s).collect(Java.loadClass('java.util.stream.Collectors').toList())
	}
	function jei() {
		return $ZFields.readDeclaredStaticField(Java.loadClass('com.SaintAlfonzo.cdevcapture.compat.CaptureJeiPlugin'), 'runtime', true)
	}
	function recipes(type) { return streamed(jei().getRecipeManager().createRecipeLookup(type).get()) }
	function rl(id) { return new ResourceLocation(id) }
	function screen(name) {
		var s = $ZMc.getInstance().screen
		if (s == null || String(s).indexOf(name) < 0) throw 'open screen is ' + s + ', not ' + name
		return s
	}
	function idOf(stack) { return String(Java.loadClass('net.minecraftforge.registries.ForgeRegistries').ITEMS.getKey(stack.getItem())) }
	function tips() { return list(Java.loadClass('com.SaintAlfonzo.creativecommon.loadingtips.LoadingTips').tips()) }
	function reader() { return Java.loadClass('com.SaintAlfonzo.creativecommon.loadingtips.ClientTipReader').get() }
	function tipOf(id) {
		var all = tips()
		for (var k = 0; k < all.size(); k++) if (String(all.get(k).id()) == id) return all.get(k)
		throw 'no tip ' + id
	}

	function books() {
		var found = list(Java.loadClass('com.SaintAlfonzo.cdevcapture.compat.CaptureJeiPlugin').search('enchanted book'))
		var runs = [], n = 0
		for (var k = 0; k < found.size(); k++) {
			var st = found.get(k)
			if (idOf(st) != 'minecraft:enchanted_book' || st.nbt == null) continue
			var on = st.nbt.getList('StoredEnchantments', 10)
			if (on.size() != 1) continue
			n++
			var id = String(on.getCompound(0).getString('id')), lvl = on.getCompound(0).getShort('lvl')
			if (runs.length == 0 || runs[runs.length - 1].id != id) runs.push({ id: id, lvls: [] })
			runs[runs.length - 1].lvls.push(Number(lvl))
		}
		var seen = {}, split = [], bad = [], gaps = [], multi = 0
		runs.forEach(r => {
			if (seen[r.id]) split.push(r.id)
			seen[r.id] = true
			for (var q = 1; q < r.lvls.length; q++) if (r.lvls[q] <= r.lvls[q - 1]) { bad.push(r.id + '=' + r.lvls.join('/')); break }
			var ench = Java.loadClass('net.minecraftforge.registries.ForgeRegistries').ENCHANTMENTS.getValue(rl(r.id))
			if (ench == null) return
			if (ench.getMaxLevel() > 1) multi++
			if (r.lvls[0] != ench.getMinLevel() || r.lvls[r.lvls.length - 1] != ench.getMaxLevel()) gaps.push(r.id + '=' + r.lvls.join('/') + ' of ' + ench.getMaxLevel())
		})
		out('books n=' + n + ' enchantments=' + Object.keys(seen).length + ' with_levels=' + multi + ' split=' + split.length + ' unordered=' + bad.length + ' gaps=' + gaps.length)
		split.slice(0, 8).forEach(s => out('books split ' + s))
		bad.slice(0, 8).forEach(s => out('books unordered ' + s))
		gaps.slice(0, 8).forEach(s => out('books gap ' + s))
	}

	function ladder(label) {
		var pages = list(rd(screen('FoodBookScreen'), 'pages')), page = null
		for (var k = 0; k < pages.size(); k++) if (String(pages.get(k)).indexOf('ProgressPage') >= 0) page = pages.get(k)
		if (page == null) throw 'no ladder page'
		var shown = list(rd(page, 'shown')), spots = list(rd(page, 'spots')), more = list(rd(page, 'more')), at = {}, order = []
		for (var q = 0; q < shown.size(); q++) {
			var t = String(rd(shown.get(q), 'threshold')).replace(/\.0$/, '')
			if (!at[t]) { at[t] = { cells: [], more: 0 }; order.push(t) }
			at[t].cells.push([Number(spots.get(q)[0]), Number(spots.get(q)[1])])
		}
		// a "+N" cell belongs to the point whose own cells are nearest
		for (var m = 0; m < more.size(); m++) {
			var best = null, far = 1e9
			order.forEach(key => at[key].cells.forEach(c => {
				var d = Math.abs(c[0] - more.get(m)[0]) + Math.abs(c[1] - more.get(m)[1])
				if (d < far) { far = d; best = key }
			}))
			at[best].cells.push([Number(more.get(m)[0]), Number(more.get(m)[1])]); at[best].more = Number(more.get(m)[2])
		}
		order.forEach(key => {
			var xs = {}, ys = {}, low = {}, cells = at[key].cells
			cells.forEach(c => { xs[c[0]] = true; ys[c[1]] = (ys[c[1]] || 0) + 1 })
			var rows = Object.keys(ys).map(Number).sort((a, b) => b - a).map(y => ys[y])
			out('ladder ' + label + ' threshold=' + key + ' n=' + cells.length + ' cols=' + Object.keys(xs).length + ' rows_from_below=' + rows.join('/') + ' more=' + at[key].more)
		})
	}

	function run(server, line) {
		try {
			var a = String(line).split(' '), mc = $ZMc.getInstance()
			switch (a[0]) {
			case 'fov': {
				var eff = mc.options.fovEffectScale(), was = Number(eff.get())
				if (was != 1) eff.set(Java.loadClass('java.lang.Double').valueOf(1))
				kept[a[1]] = Number(mc.player.getFieldOfViewModifier())
				if (was != 1) eff.set(Java.loadClass('java.lang.Double').valueOf(was))
				out('fov ' + a[1] + ' ' + kept[a[1]].toFixed(6) + ' option=' + was + ' walk=' + Number(mc.player.getAbilities().getWalkingSpeed()).toFixed(3) + ' speed='
					+ Number(mc.player.getAttributeValue(Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes').MOVEMENT_SPEED)).toFixed(3)); return
			}
			case 'fovshare': {
				var whole = kept[a[3]] - kept[a[1]]
				if (!(whole > 0.005)) { out('error the bonus at share 1 widens the view by ' + whole); return }
				out('fovshare ' + ((kept[a[2]] - kept[a[1]]) / whole).toFixed(3)); return
			}
			case 'fogcolor': {
				// BiomeFog answers on the render thread only
				var label = a[1]
				mc.execute(() => {
					try {
						var held = mc.level.getBiome(mc.player.blockPosition()), hex = ('000000' + Number(held.value().getFogColor()).toString(16)).slice(-6).toUpperCase()
						out('fogcolor ' + label + ' ' + held.unwrapKey().get().location() + ' ' + hex)
					} catch (err) { out('error fogcolor ' + label + ': ' + err) }
				})
				return
			}
			case 'books': books(); return
			case 'panel': {
				var pre = rd(screen('EffectScreen'), 'preview')
				if (pre == null) { out('error no panel is open'); return }
				var lines = list(rd(pre, 'lines')), yellow = list(rd(pre, 'yellow'))
				out('panel ' + a[1] + ' n=' + lines.size() + ' op=' + rd(pre, 'op') + ' before=' + rd(pre, 'before') + ' after=' + rd(pre, 'after'))
				for (var k = 0; k < lines.size(); k++) out('panel ' + a[1] + ' ' + (k + 1) + ': ' + lines.get(k).getString() + (String(yellow.get(k)) == 'true' ? ' [yellow]' : ''))
				return
			}
			case 'ladder': ladder(a[1]); return
			case 'liquid': {
				var log = screen('LiquidDietLogScreen'), tasted = list(rd(log, 'tasted')), names = []
				for (var q = 0; q < tasted.size(); q++) names.push(idOf(tasted.get(q)))
				var types = list(rd(log, 'types')), sum = 0
				for (var w = 0; w < types.size(); w++) sum += Number(rd(types.get(w), 'had'))
				out('liquid ' + a[1] + ' had=' + rd(log, 'had') + ' all=' + rd(log, 'all') + ' cols=' + rd(log, 'cols') + ' page=' + rd(log, 'page') + ' pages=' + list(rd(log, 'grids')).size()
					+ ' types=' + types.size() + ' had_by_type=' + sum + ' tasted=' + names.join(','))
				return
			}
			case 'slots': {
				var rows = list(rd(rd(screen('RecipesGui'), 'layouts'), 'recipeLayoutsWithButtons'))
				if (rows.size() == 0) { out('error no recipe on the page'); return }
				var slots = list(rd(rd(rows.get(0), 'recipeLayout'), 'recipeCategorySlots')), per = []
				for (var z = 0; z < slots.size(); z++) per.push(list(rd(slots.get(z), 'allIngredients')).size())
				out('slots ' + a[1] + ' recipes=' + rows.size() + ' slots=' + slots.size() + ' items=' + per.join('/')); return
			}
			case 'brews': {
				var all = recipes(Java.loadClass('mezz.jei.api.constants.RecipeTypes').BREWING), swift = 0, diox = 0
				for (var b = 0; b < all.size(); b++) {
					var tag = all.get(b).getPotionOutput().nbt, pot = tag == null ? '' : String(tag.getString('Potion'))
					if (pot == 'minecraft:swiftness') swift++
					if (pot.indexOf('dioxid') >= 0) diox++
				}
				out('brews n=' + all.size() + ' swiftness=' + swift + ' dioxide=' + diox); return
			}
			case 'info': {
				var pagesOf = recipes(Java.loadClass('mezz.jei.api.constants.RecipeTypes').INFORMATION), nth = 0
				for (var i = 0; i < pagesOf.size(); i++) {
					var on = list(pagesOf.get(i).getIngredients()), hit = false
					for (var j = 0; j < on.size(); j++) { var g = on.get(j).getIngredient(); if (String(g).indexOf(a[1].split(':')[1]) >= 0 && g.getItem && idOf(g) == a[1]) hit = true }
					if (!hit) continue
					var said = list(pagesOf.get(i).getDescription())
					// JEI wraps the text into lines of its page: join them again
					var whole = []
					for (var d = 0; d < said.size(); d++) whole.push(String(said.get(d).getString()))
					out('info ' + a[1] + ' ' + (++nth) + ': ' + whole.join(' '))
				}
				out('info ' + a[1] + ' lines=' + nth); return
			}
			case 'collapsed': {
				var fx = Java.loadClass('net.minecraftforge.registries.ForgeRegistries').MOB_EFFECTS.getValue(rl(a[1]))
				if (fx == null) { out('error no effect ' + a[1]); return }
				out('collapsed ' + a[1] + ' ' + Java.loadClass('com.SaintAlfonzo.creativecompat.compat.jei.EffectPages')['collapsed(net.minecraft.world.effect.MobEffect)'](fx)); return
			}
			case 'overlay': { // Gui.overlayMessageString and overlayMessageTime
				var line = rd(mc.gui, 'f_92990_'), time = rd(mc.gui, 'f_92991_')
				out('overlay ' + a[1] + ' time=' + time + ' text=' + (line == null || Number(time) <= 0 ? '-' : line.getString())); return
			}
			case 'claims': {
				var $Map = Java.loadClass('com.SaintAlfonzo.creativecompat.claims.FtbClaims$Highlighter'), hl = new $Map(), dim = Java.loadClass('net.minecraft.world.level.Level').OVERWORLD
				var tip = hl.getChunkHighlightSubtleTooltip(dim, parseInt(a[2]), parseInt(a[3]))
				out('claims ' + a[1] + ' ' + hl.chunkIsHighlit(dim, parseInt(a[2]), parseInt(a[3])) + ' tip=' + (tip == null ? '-' : tip.getString())); return
			}
			case 'tipshown': {
				var c = { all: 0, nether: 0, end: 0, hidden_nether: 0, hidden_end: 0 }, each = tips(), me = reader()
				for (var t = 0; t < each.size(); t++) {
					var where = String(each.get(t).dimension()), shows = each.get(t).shows(me) == true
					if (shows) c.all++
					if (where == 'minecraft:the_nether') c[shows ? 'nether' : 'hidden_nether']++
					if (where == 'minecraft:the_end') c[shows ? 'end' : 'hidden_end']++
				}
				out('tipshown ' + a[1] + ' ' + Object.keys(c).map(x => x + '=' + c[x]).join(' ')); return
			}
			case 'tip': { var one = tipOf(a[2]); out('tip ' + a[1] + ' weight=' + one.weight() + ' shows=' + one.shows(reader()) + ' text=' + one.textFor(reader())); return }
			case 'deck': {
				var deck = new (Java.loadClass('com.SaintAlfonzo.creativecommon.loadingtips.TipDeck'))(tips(), new (Java.loadClass('java.util.Random'))(7)), heavy = 0, plain = 0, draw = 0
				tipOf(a[1]); tipOf(a[2])
				for (; draw < 200000 && plain < 20; draw++) {
					var got = String(deck.next(x => true).id())
					if (got == a[1]) heavy++
					if (got == a[2]) plain++
				}
				out('deck draws=' + draw + ' heavy=' + heavy + ' plain=' + plain); return
			}
			case 'mixins': {
				var check = (name, test) => { try { var r = test(); out('mixin ' + name + (r === true ? ' ok' : ' missing ' + r)) } catch (err) { out('mixin ' + name + ' missing ' + err) } }
				check('SignTextDistance', () => { var f = Number($ZFields.readDeclaredStaticField(Java.loadClass('net.minecraft.client.renderer.blockentity.SignRenderer'), 'TEXT_DISTANCE', true)); return f == 24 ? true : f })
				check('SeasonAnswers', () => {
					var got = $ZFields.readDeclaredStaticField(Java.loadClass('com.SaintAlfonzo.creativeatmosphere.seasons.SeasonAnswers'), 'answers', true)
					var size = ['seasonal', 'tropical', 'lessColour', 'dimension', 'config'].map(f => f + '=' + rd(got, f).size())
					out('seasons ' + size.join(' '))
					return true
				})
				return
			}
			case 'dh': {
				var csv = Java.loadClass('com.seibel.distanthorizons.core.config.eventHandlers.IgnoredDimensionCsvHandler').INSTANCE
				var levels = Java.loadClass('com.seibel.distanthorizons.core.api.internal.SharedApi').getAbstractDhWorld().getAllLoadedLevels().iterator()
				while (levels.hasNext()) {
					var lvl = levels.next()
					try { out('dh level ' + lvl.getLevelWrapper().getDimensionName() + ' nogeneration=' + rd(lvl, 'creativeengineering$noGeneration')) } catch (err) { out('dh level ' + lvl + ' missing ' + err) }
				}
				out('dh ignored nether=' + csv.dimensionNameShouldBeIgnored('minecraft:the_nether') + ' overworld=' + csv.dimensionNameShouldBeIgnored('minecraft:overworld'))
				return
			}
			}
			out('error unknown verb ' + a[0])
		} catch (err) { out('error ' + line + ': ' + err) }
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		e.register(C.literal('zui').requires(s => s.hasPermission(2)).then(C.argument('line', $ZStr.greedyString()).executes(ctx => {
			run(ctx.source.server, $ZStr.getString(ctx, 'line'))
			return 1
		})))
	})
})()
