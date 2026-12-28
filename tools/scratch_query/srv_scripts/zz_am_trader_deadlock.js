// SPDX-License-Identifier: GPL-3.0-only
// Scratch servers only (copied by prep_srv.sh). Alex's Mobs checks for an elephant beside a wandering trader in the live
// world, also when a structure places the trader during chunk generation, and the server deadlocks (r1203d step 19,
// r1204e step 2; run doc scratch_run_2026-12-03b.md). Chance 0 skips the check. Remove when the pack fixes it.
(function () {
	const AMConfig = Java.loadClass('com.github.alexthe666.alexsmobs.config.AMConfig')
	AMConfig.elephantTraderSpawnChance = 0
	console.info('[scratch] elephantTraderSpawnChance ' + AMConfig.elephantTraderSpawnChance)
})()
