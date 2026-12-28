<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Brief: plan_1.3.1 F2 product FAILs (scratch run r1130w2 / r1201w2)

Investigation 2026-12-01 for [plan_1.3.1.md](../plan_1.3.1.md) section 3.3b step F2 and decision BF7. Read-only: no code,
row or TODO edit was made. Evidence is the r1130w2 / r1201w2r2 / r1201w2r3 row logs and verdicts under
`perf/runs/` (the deploy folder was restaged to 1.3.0 on 2026-12-01; the run's jar stamps are the evidence, not the
current deploy jars). Row text is from the removed queue files (`git show 819129056^:feature_writeup/testing/rows/<X>.qb`).

Classes: **batch** = the row or the test tool is wrong, product fine; **product** = pack code wrong; **open** = cause
not proven, a diagnostic is the next step.

## Verdict table

| Row | Class | Cause (confidence) | TODO row |
|---|---|---|---|
| SQ-FN-02, -03 | batch | `/loot spawn` sets ORIGIN to the command source (console, 0 0 0, a plain ocean), not the spawn target (high) | `dishes/ocean #1` |
| SQ-FDB-07 | batch | `minecraft:secondary_job_site` has no codec, so it is never in `Brain.memories` NBT (high) | `largecontent/mod-additions #18` |
| SQ-SPF-51 | batch (tool) | `pbot use` calls only `useItemOn`; buckets place through `Item.use` with the player's aim (high) | wrong row, see BF7 |
| SQ-FTH-59 | batch (tool) | Snatcher gets Resistance 101 for 85 ticks on spawn; `cdevtest kill` hits right after `finalizeSpawn` (high) | `mod-integration #39` |
| SQ-PF-01, -02 | batch | pig summoned in the same tick as `forceload add` is gone 3 s later; random, chunk, spawn hooks need a player in range (medium) | `pack/server #9` |
| SQ-SHB-08, -09 | product (open) | lure runs (AloneSince tracks game time) but no animal reaches the trap; navigation target, not the touch box (medium) | `mod-integration #44` |
| SQ-CORN-07 | open | tortilla trade is in the farmer L2 pool but drawn 1 of 86 L2 picks across runs (cornbread 13) (low) | `largecontent/mod-additions #24` |
| SQ-VTD4-04 | open | jar B's slot 7 held the honey before the break; `drops()` drops every slot; the item is gone 3 s later (low) | `creativedelight/members #37` |
| SQ-FF-26 | open | muffin sequenced assemblies load in s64 (SQ-INV-07) but not in s180/s181 with the same jar ids (low) | `baking/baked-goods #2` |

## Per FAIL

### SQ-FN-02, SQ-FN-03 (batch, high)

- Evidence: r1201w2r2 `s04_res/rows/SQ-FN-02.log`: in every biome the kelp table gives shrimp and the ocean_treasure
  pool (nautilus shell, heart of the sea), including `FN02 river kelp` (nautilus x5, heart of the sea x1); salmon eggs
  and coral never. The located plain ocean is `P = 0 70 0`.
- Cause: vanilla `LootCommand` builds the context with `ORIGIN = source.getPosition()`. The row's
  `> loot spawn {W1} 66 {W3} loot ...` runs from the console (position 0 0 0, a plain ocean), so
  `creativedelight:biome_tag` (`development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/loot/BiomeTagCondition.java`
  `test`) always reads ocean: shrimp_ocean and ocean pass, river and warm_ocean fail. Matches every count. The net
  itself (`members/oceanic/.../FishingNetItem.java:100`) sets ORIGIN to the searched block: product is fine.
- Fix: row text only: `> execute positioned {W1} 66 {W3} run loot spawn {W1} 66 {W3} loot ...` (all 10 bursts, and
  FN-03's). The r1201 "y 121 -> y 66" BF-FIX was a wrong diagnosis.
- Changelog: none.

### SQ-FDB-07 (batch, high)

- Evidence: r1130w2 `s64_res/rows/SQ-FDB-07.log` lines 4245-4259: vanilla farmer summoned, after the 600-tick warp
  `Brain.memories` holds only `job_site` and `last_worked_at_poi`; the zcount of the rich soil + mulch box reads
  `minecraft:wheat=10` (planting on the modded farmland worked).
- Cause: `MemoryModuleType.SECONDARY_JOB_SITE` is registered without a codec in 1.19.2, so `data get entity ...
  Brain.memories` can never show it. `VillagersTargetFarmlandMixin` (Farmer's member) looks correct.
- Fix: row text: judge by wheat on the mulch patch (8+ blocks from the composter, reachable only through the
  secondary job site) with the list on, and none planted there after `farmlandBlocks = []` (fresh patch, fresh
  villager); or add a `cdevtest` memory verb (devtools) that reads `Brain.getMemory`. Recommended: the wheat count,
  no code.
- Changelog: none.

### SQ-SPF-51 (batch, tool; and BF7)

- Evidence: r1130w2 `s72_res/rows/SQ-SPF-51.log`: `use PASS`, `Test failed` (no water), held item unchanged. The
  vanilla water bucket does the same through `pbot use` in r1120nv `s57_res/rows/SQ-HH-218.log` (`use PASS`, still
  `minecraft:water_bucket`).
- Cause: `development/creativeDevtools/members/perfbot/src/main/java/com/SaintAlfonzo/cdevperfbot/BotCommands.java:209-218`
  calls only `gameMode.useItemOn`. `BucketItem` has no `useOn`; it places through `use` with a ray trace from the
  player's eyes, which a client sends after a PASS block use and the bot never does.
- Fix (two options): (a) row: `tp qa <x> <y> <z> <yaw> <pitch>` aimed at the block, then `cdevtest useair as=qa`
  (exists, `TestWorld.java` `useAir`); (b) tool: `pbot use` falls back to `gameMode.useItem` after a PASS, with the
  bot turned to face the target, as a client does (`:perfBot:` build, dev-only jar, no changelog).
- BF7: `recipes/engineering #10` (wooden buckets with containers) is the wrong row. SQ-SPF-51 is the Equipment move
  check of the split; its row is `creativesplit/regression #14` (feature regression of every Creative jar after the
  split). The tool gap gets a new `Generators and Tests` row.

### SQ-FTH-59 (batch, tool)

- Evidence: r1130w2 `s103_res/rows/SQ-FTH-59.log:15`: `verb=kill type=flesh_that_hates:scp_6105 n=20 killed=0`,
  `drops=-`; the other 14 kill lines `killed=20`.
- Cause: `SCP6105OnInitialEntitySpawnProcedure` (FleshThatHates 1.0.1 jar) gives the Snatcher Resistance amplifier
  100 for 85 ticks (`MobEffects.DAMAGE_RESISTANCE`, its emerge animation): full immunity. `cdevtest kill`
  (`development/creativeDevtools/src/main/java/com/SaintAlfonzo/creativedevtools/test/TestWorld.java:511-516`) calls
  `finalizeSpawn`, then hits for 1000 at once. Upstream behavior, not Creative Flesh.
- Fix: devtools: a `kill` option `clearfx` that removes effects before the hit (or `nofinalize`); row adds it on the
  scp_6105 line. `:creativeDevtools:` build, dev-only, no changelog.

### SQ-PF-01, SQ-PF-02 (batch, medium)

- Evidence: r1130w2 `s135_res/rows/SQ-PF-01.log`: `Summoned new Pig`, 3 s later `kill @e[tag=pf01]` -> `No entity was
  found`; hooks not run: entity tick, random tick, fluid random tick, chunk tick, natural spawning, command blocks,
  scheduled ticks, AI goals. Same in r1201w2r3 `s01_res/rows/SQ-PF-02.log` (`No entity was found`, no Entity types
  table). The hopper hook ran.
- Cause: (1) the row runs `forceload add 0 0` and `summon` in the same breath (no `sleep`), unlike every passing row
  (SQ-FDB-07, SQ-VTD4-04 sleep 3 first); the pig lands in an entity section that is not loaded yet and never becomes
  accessible or ticking. (2) Random ticks, chunk ticks (weather) and natural spawning only run with a player within
  spawn range, which a scratch server without a bot lacks; command blocks and scheduled ticks need their own setup.
  The r1121b "all have run" boot had other activity before it.
- Fix: rows: `sleep 3` after forceload; spawn a `pbot` near 0 0 for the recording; place a repeating command block
  and a scheduled-tick block (redstone repeater pulse) if those hooks are to be judged; rewrite the `hooks:` expect to
  the hooks the row exercises (the worldgen and client JEI hooks cannot run on a flat server). Product code
  (`pack/server #9`) stays as is unless the pig still does not appear in the Entity types table after the rerun.
- Changelog: none.

### SQ-SHB-08, SQ-SHB-09 (product, open, medium)

- Evidence: r1130w2 `s100_res/rows/SQ-SHB-08.log`: trap data `AloneSince: 870L`, no `CaughtEntity`;
  SQ-SHB-09 traps `AloneSince: 2246L` and `2290L` read 2 s apart, so the lure branch runs every 10 ticks
  (`RabbitTrapBlockEntity.java:89-92`). Catch tag has the 18 types (`verb=tag ... rabbit_trap_capturable n=18`).
- Cause (leading): the 2026-11-28 touch-box fix (`inflate(0.5)`, `RabbitTrapBlockEntity.java:107`) was made from
  reading, without the "chicken placed next to the trap" check its plan asked for
  (`old_plans_need_execute/plan_scratch_fixes_r1126q.md` B2), and changed nothing: no animal gets there.
  `moveTo(center)` targets the trap's own block; the trap is `Material.WOOD` (solid), so
  `GroundPathNavigation.createPath` lifts the target to the block above, and the 13.25-high, non-full shape counts as
  passable to the node evaluator; the path is likely null or ends where the animal never touches the box.
- Fix: first the diagnostic (place a chicken on the adjacent block and read whether it is caught; log the chicken's
  `Pos` at 2 s steps). If adjacent works: path to the open neighbor block in front of the trap (facing side) and catch
  when the animal stands in that block. Creative Delight core (`development/creativeDelight/src/.../farm/rabbittrap/`),
  `:creativeDelight:` build.
- Row text: unchanged. Changelog: due when fixed (Rabbit trap: lured animals now walk in; fix, past tense).

### SQ-CORN-07 (open, low)

- Evidence: r1130w2 `s64_res/rows/SQ-CORN-07.log`: 20 L2 farmers, cornbread 8, tortilla 0. Across every farmer L2
  line in `perf/runs/`: 43 farmers, 86 L2 picks over a 10-trade pool: cornbread 13, strawberries 12, cabbage 12,
  mulberry 11, pumpkin 10, apple 10, rice 7, calf crate 6, pumpkin pie 4, tortilla 1 (r1121b, a PASS). The tortilla
  trade does show at L3 (`s64_res/rows/SQ-FGD-11.log`, 2 of 20), always in the second L2 slot.
- Code read: `kubejs/data/creativedelight/kubejs/corn_delight/trades.js:15-16` adds both through
  `global.trades.villager` identically; no handler moves or dedupes them (`economy/trades.js`, Fungi and Rustic
  members, `TradeListings.java`). 1 of 86 against about 8.6 expected is unlikely to be chance (about 1 percent), but
  no cause found in code.
- Next: a diagnostic verb or `ztrades` mode that lists the farmer L2 listing pool (class and `TradeListings.resultId`
  per listing). Then fix or relax the row (tortilla in L2 or L3 across 40 farmers).
- Changelog: none until a cause is found.

### SQ-VTD4-04 (open, low)

- Evidence: r1130w2 `s64_res/rows/SQ-VTD4-04.log`: jar B `{Slot: 7, fermented_garlic_honey}, {Slot: 9,
  glass_bottle}` before the 160-tick warp; after `setblock ... destroy` the zcount box holds the jar and the bottle,
  no honey. Jar A's hopper half passes.
- Code read: `FermentingJarBlock.onRemove` -> `FermentingJarBlockEntity.drops()` (lines 179-189) copies all 10 slots
  into a `SimpleContainer` and drops them; nothing extracts slot 7 without a container below. No item-entity removal
  found in Common or CD (`ItemMerges` is a swap list). ItemPhysic is installed.
- Next: one rerun with a `data get block` of jar B just before the break and a wider zcount box (5 x 3 x 5), plus a
  `/kill @e[type=item]` check before; if the honey is still missing, log `drops()` in the Vintage member. No previous
  run log of this row exists in `perf/runs/`, so "passed 2026-11-2x" cannot be checked.

### SQ-FF-26 (open, low)

- Evidence: r1130w2 `s181_res/rows/SQ-FF-26.log`: `rdetail text=orange_cranberry_muffin n=1` (only
  `baking/orange_cranberry_muffin`). The same id
  `creativedelight:createsequencedassembly/orange_cranberry_muffin_sequenced_assembly` loads in `s64_res/rows/SQ-INV-07.log`
  with the same jar stamps (`s64/pinned.json` vs `s181/pinned.json`). KubeJS `server.log`: s64 added 7901 recipes,
  s181 7892 (9 fewer: the 7 muffin assemblies plus 2); the failed-recipe lists match.
- Code read: `cd_food.js:180-189` `muffinBake` adds the assembly only when `global.fluid.t_milk` is set and Create is
  loaded; the oven half loads, so `muffinBake` ran. No config or script file changed between the two boots.
- Next: in the next boot, `cdevtest rdetail muffin_sequenced` and a log line in `muffinBake` when the assembly is
  skipped; compare the s64 and s181 mod sets. Not a row fault.

## Ordered build steps (one per jar)

1. **Creative Devtools** (`:creativeDevtools:build`, `:perfBot:build`, then their `installToMods` for scratch use;
   dev-only, no changelog): `kill clearfx` option (SQ-FTH-59); `pbot use` falls back to `useItem` aimed at the
   target (SQ-SPF-51 option b); optional farmer L2 pool listing (SQ-CORN-07 diagnostic).
2. **Creative Delight** (`:creativeDelight:build`, `installToMods`, restart): rabbit trap lure path to the open
   neighbor block (SQ-SHB-08, -09), after the adjacent-chicken diagnostic confirms the cause; changelog bullet due.
3. **No jar**: row-text fixes for SQ-FN-02/-03, SQ-FDB-07, SQ-PF-01/-02, SQ-SPF-51 (option a), SQ-FTH-59 (flag).
   These rows now live only in run batches (the standing queue was removed), so the fix goes into the next batch
   `.qb` that runs them.

SQ-VTD4-04, SQ-FF-26 and SQ-CORN-07 need a diagnostic run before any build.

## Decisions (recommended option first)

- D1 SQ-SPF-51: (a) row aims the bot and uses `cdevtest useair` (no build); (b) `pbot use` falls back to `useItem`.
- D2 BF7: (a) move the SQ-SPF-51 finding to `creativesplit/regression #14` and log the correction on
  `recipes/engineering #10`; (b) a new row for the Equipment move check.
- D3 SQ-FDB-07: (a) judge by wheat on the far mulch patch; (b) a devtools memory verb.
- D4 SQ-FTH-59: (a) `kill clearfx`; (b) drop the Snatcher from the kill list and judge its table by a loot-table
  roll (`/loot spawn ... kill`) instead.
- D5 SQ-SHB-08/-09: (a) diagnostic first, then the neighbor-block path; (b) build the path change straight away.
- D6 SQ-PF-01/-02 hooks expect: (a) list only the hooks the row sets up; (b) keep "all have run" and add a bot,
  command block and scheduled ticks.
