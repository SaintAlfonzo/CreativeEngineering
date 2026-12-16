// SPDX-License-Identifier: GPL-3.0-only
// Scratch-only probe (r1211, 2026-12-11): Creative Atmosphere crop season reads for CR-112 to CR-118 and WE-37
// (crops.md 2.12.1, weather.md). qrun copies it into a scratch server's kubejs/server_scripts as zz_csf_probe.js;
// never into the pack. Calendar classes load lazily (inside the handlers), so the probe registers without the jar.
// Overloads are called by signature (CS['typeOf(...BlockState)']): plain CS.typeOf(state) is ambiguous in Rhino (r1211w1).
// Chunks: never call a /csf verb on an unloaded chunk (gotchas "Rhino and KubeJS probes"): forceload the column and
// read it once with `/cdevtest state` (Java) first.
//   /csf at TAG X Y Z ID     place block ID (default state, flags 18: no neighbor updates) at X Y Z unless ID is
//                            `keep`, then read it
//   /csf top TAG X Z ID      the same one block above the WORLD_SURFACE heightmap at X Z
//   /csf near TAG X Y Z BIOME DY ID   the first position in X Z's own chunk (every 2nd column, y Y, Y-4, Y+4, Y-8, Y+8,
//                            Y+16) whose biome is BIOME, moved DY blocks up, then as `at` (locate's point can sit just
//                            outside the biome at the probe's y; only the already loaded chunk is read); error when none
//   /csf item TAG ID         the planting item's crop type and its tooltip lines (CropSeasonTooltip.summary) as
//                            translation keys with their arguments: key(arg,arg) per line, lines joined by ' | '
//   /csf rain TAG X Z        isRainingAt one block above the MOTION_BLOCKING heightmap, level raining and thundering
// Replies:
//   "[csf] tag=TAG pos=X,Y,Z block=ID type=T display=D fert=F open=O family=FAM biome=B"
//     type = CropSeasons.typeOf(state), display = displayTypeOf(state), fert = fertility(level, pos, state) (what the
//     WTHIT here-line shows: FERTILE green, OFF red, NEUTRAL nothing), open = fertility ignoring greenhouse glass,
//     family = familyAt (grape families; null in a fungal biome or an unlisted dimension)
//   "[csf] tag=TAG item=ID type=T display=D lines=N summary=LINE | LINE"
//   "[csf] tag=TAG rain pos=X,Y,Z biome=B raining_at=bool level_raining=bool thundering=bool"
//   every call ends "[csf] tag=TAG done=1", or "[csf] tag=TAG error=... done=0"
(() => {
	const $CsfStr = Java.loadClass('com.mojang.brigadier.arguments.StringArgumentType')
	const $CsfInt = Java.loadClass('com.mojang.brigadier.arguments.IntegerArgumentType')
	const $CsfPos = Java.loadClass('net.minecraft.core.BlockPos')
	const $CsfRL = Java.loadClass('net.minecraft.resources.ResourceLocation')
	const $CsfReg = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')
	const $CsfHm = Java.loadClass('net.minecraft.world.level.levelgen.Heightmap$Types')
	let csfOut = function (s) { console.info('[csf] ' + s) }
	let csfSeasons = function () { return Java.loadClass('com.SaintAlfonzo.creativeatmosphere.seasons.CropSeasons') }
	let csfFlat = function (c) {
		let s = ''
		let ct = c.getContents()
		let done = false
		try {
			let k = String(ct.getKey())
			let args = ct.getArgs()
			let parts = []
			for (let i = 0; i < args.length; i++) {
				let x = args[i]
				let t = ''
				try { t = csfFlat(x) } catch (e) { t = String(x) }
				parts.push(t)
			}
			s += k + (parts.length > 0 ? '(' + parts.join(',') + ')' : '')
			done = true
		} catch (e) { }
		if (!done) {
			try { s += String(ct.text()) } catch (e) { }
		}
		let sib = c.getSiblings()
		for (let i = 0; i < sib.size(); i++) s += csfFlat(sib.get(i))
		return s
	}
	let csfBiome = function (level, pos) {
		try { return String(level.getBiome(pos).unwrapKey().get().location()) } catch (e) { return 'error:' + e }
	}
	let csfRead = function (level, tag, pos) {
		let CS = csfSeasons()
		let state = level.getBlockState(pos)
		let id = String($CsfReg.BLOCKS.getKey(state.getBlock()))
		let type = 'error', display = 'error', fert = 'error', open = 'error', fam = 'error'
		try { type = String(CS['typeOf(net.minecraft.world.level.block.state.BlockState)'](state)) } catch (e) { type = 'error:' + e }
		try { display = String(CS['displayTypeOf(net.minecraft.world.level.block.state.BlockState)'](state)) } catch (e) { display = 'error:' + e }
		try { fert = String(CS['fertility(net.minecraft.world.level.Level,net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState)'](level, pos, state)) } catch (e) { fert = 'error:' + e }
		try {
			let t = CS['typeOf(net.minecraft.world.level.block.state.BlockState)'](state)
			open = t == null ? 'NEUTRAL' : String(CS['fertility(net.minecraft.world.level.Level,net.minecraft.core.BlockPos,com.SaintAlfonzo.creativeatmosphere.seasons.CropSeasons$Type,boolean)'](level, pos, t, false))
		} catch (e) { open = 'error:' + e }
		try { fam = String(CS.familyAt(level, pos)) } catch (e) { fam = 'error:' + e }
		csfOut('tag=' + tag + ' pos=' + pos.getX() + ',' + pos.getY() + ',' + pos.getZ() + ' block=' + id + ' type=' + type +
			' display=' + display + ' fert=' + fert + ' open=' + open + ' family=' + fam + ' biome=' + csfBiome(level, pos))
	}
	let csfPlace = function (level, pos, id) {
		if (id == 'keep') return
		let b = $CsfReg.BLOCKS.getValue(new $CsfRL(id))
		level.setBlock(pos, b.defaultBlockState(), 18)
	}
	let csfRun = function (tag, f) {
		try {
			f()
			csfOut('tag=' + tag + ' done=1')
		} catch (e) {
			csfOut('tag=' + tag + ' error="' + String(e).replace(/"/g, "'") + '" done=0')
		}
		return 1
	}
	let csfAt = function (src, tag, x, y, z, id) {
		return csfRun(tag, () => {
			let level = src.getLevel()
			let pos = $CsfPos.of($CsfPos.asLong(x, y, z))
			csfPlace(level, pos, id)
			csfRead(level, tag, pos)
		})
	}
	let csfTop = function (src, tag, x, z, id) {
		return csfRun(tag, () => {
			let level = src.getLevel()
			let y = level.getHeight($CsfHm.WORLD_SURFACE, x, z)
			let pos = $CsfPos.of($CsfPos.asLong(x, y, z))
			csfPlace(level, pos, id)
			csfRead(level, tag, pos)
		})
	}
	let csfNear = function (src, tag, x, y, z, biome, dy, id) {
		return csfRun(tag, () => {
			let level = src.getLevel()
			let cx = Math.floor(x / 16) * 16, cz = Math.floor(z / 16) * 16
			let found = null
			let dys = [0, -4, 4, -8, 8, 16]
			for (let k = 0; k < dys.length && found == null; k++) {
				for (let i = 0; i < 256 && found == null; i += 2) {
					let px = cx + (i % 16), pz = cz + Math.floor(i / 16) * 2
					if (pz >= cz + 16) continue
					let p = $CsfPos.of($CsfPos.asLong(px, y + dys[k], pz))
					if (csfBiome(level, p) == biome) found = p
				}
			}
			if (found == null) throw 'no ' + biome + ' in the chunk of ' + x + ' ' + z
			let pos = $CsfPos.of($CsfPos.asLong(found.getX(), found.getY() + dy, found.getZ()))
			csfPlace(level, pos, id)
			csfRead(level, tag, pos)
		})
	}
	let csfItem = function (tag, id) {
		return csfRun(tag, () => {
			let CS = csfSeasons()
			let Tip = Java.loadClass('com.SaintAlfonzo.creativeatmosphere.seasons.CropSeasonTooltip')
			let stack = Item.of(id)
			let t = CS['typeOf(net.minecraft.world.item.ItemStack)'](stack)
			let d = CS['displayTypeOf(net.minecraft.world.item.ItemStack)'](stack)
			let lines = []
			if (d != null) {
				let l = Tip.summary(d)
				for (let i = 0; i < l.size(); i++) lines.push(csfFlat(l.get(i)))
			}
			csfOut('tag=' + tag + ' item=' + id + ' type=' + String(t) + ' display=' + String(d) + ' lines=' + lines.length +
				' summary=' + lines.join(' | '))
		})
	}
	let csfRain = function (src, tag, x, z) {
		return csfRun(tag, () => {
			let level = src.getLevel()
			let y = level.getHeight($CsfHm.MOTION_BLOCKING, x, z)
			let pos = $CsfPos.of($CsfPos.asLong(x, y, z))
			csfOut('tag=' + tag + ' rain pos=' + x + ',' + y + ',' + z + ' biome=' + csfBiome(level, pos) + ' raining_at=' +
				level.isRainingAt(pos) + ' level_raining=' + level.isRaining() + ' thundering=' + level.isThundering())
		})
	}
	ServerEvents.commandRegistry(e => {
		const { commands: C } = e
		let W = (n) => C.argument(n, $CsfStr.word())
		let I = (n) => C.argument(n, $CsfInt.integer())
		let S = (ctx, n) => String($CsfStr.getString(ctx, n))
		let N = (ctx, n) => $CsfInt.getInteger(ctx, n)
		let L = (n) => C.literal(n)
		e.register(C.literal('csf').requires(s => s.hasPermission(2))
			.then(L('at').then(W('tag').then(I('x').then(I('y').then(I('z').then(C.argument('id', $CsfStr.greedyString())
				.executes(ctx => csfAt(ctx.source, S(ctx, 'tag'), N(ctx, 'x'), N(ctx, 'y'), N(ctx, 'z'), S(ctx, 'id')))))))))
			.then(L('top').then(W('tag').then(I('x').then(I('z').then(C.argument('id', $CsfStr.greedyString())
				.executes(ctx => csfTop(ctx.source, S(ctx, 'tag'), N(ctx, 'x'), N(ctx, 'z'), S(ctx, 'id'))))))))
			.then(L('near').then(W('tag').then(I('x').then(I('y').then(I('z').then(C.argument('biome', $CsfStr.string())
				.then(I('dy').then(C.argument('id', $CsfStr.greedyString())
				.executes(ctx => csfNear(ctx.source, S(ctx, 'tag'), N(ctx, 'x'), N(ctx, 'y'), N(ctx, 'z'), S(ctx, 'biome'), N(ctx, 'dy'), S(ctx, 'id')))))))))))
			.then(L('item').then(W('tag').then(C.argument('id', $CsfStr.greedyString())
				.executes(ctx => csfItem(S(ctx, 'tag'), S(ctx, 'id'))))))
			.then(L('rain').then(W('tag').then(I('x').then(I('z')
				.executes(ctx => csfRain(ctx.source, S(ctx, 'tag'), N(ctx, 'x'), N(ctx, 'z'))))))))
	})
})()
