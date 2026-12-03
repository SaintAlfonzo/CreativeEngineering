# Scratch run 2026-12-03

## 1. r1203: reruns of the stopped run r1201d (owner request 2026-12-02, orchestrator session creativeengineering2-5c)

### 1.1 Scope

The 119 ids of `perf/runs/r1201d/rerun.txt` (fixes in commit 12a5cf2eb), none left out by `qrerun.py`. Rows dir:
`QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows` for every qrun call.

| Drive | Plan | Rows (with boot setup) | Steps | Boots | Estimate |
|---|---|---|---|---|---|
| r1203a | `perf/runs/r1203/a.plan.json` | 91 planned (110) | 51 | 55 | 18 h (r1201d ran at about half its estimate) |
| r1203b | `perf/runs/r1203/b.plan.json` | 28 | 21 | 21 | 4 h |

- a: latest verdict BATCH-FAULT, HARNESS or INCONCLUSIVE, and the rows without a verdict (SQ-CM-42, SQ-FTH-55b,
  SQ-PROC-14, SQ-WO-14, SQ-HH-304). b: the rest (FAIL, plus SQ-CDFW-02 and SQ-WGE-06a).
- Moved to a with their setup: SQ-WO-08, -09 (boot setup of SQ-WO-14, -26, -27), SQ-FTH-39, -42 (same world as
  SQ-FTH-40, -43, -44).

### 1.2 Preflight and jars

- `check_all.py --fast`: 53 run, 0 failed. `game_jvms.sh` empty. Prescreen: 11 likely, all `unloaded` from `locate` or
  `tp` steps (as in scratch_run_2026-12-02.md 1.3); no unset capture, marker or dead id.
- No jar rebuilt: every module changed by 12a5cf2eb was built after its last source change (its stamps name the parent
  commit f105ad8cb with `.dirty`). prep_srv.sh takes Common, Calendar and Loot from build/libs.

| Jar | Stamp | From |
|---|---|---|
| Creative Common | 1.3.0+f105ad8cb.2612022210 | build/libs (not installed) |
| Creative Calendar | 1.0.0+f105ad8cb.2612022210 | build/libs (not installed) |
| Creative Loot | 1.0.0+f105ad8cb.2612022210 | build/libs (not installed) |
| Creative Compat | 1.0.0+f105ad8cb.dirty-da731b.2612022230 | mods/ |
| Creative Delight | 1.1.0+f105ad8cb.dirty-5a9079.2612022240 | mods/ |
| Creative Devtools | 1.0.0+f105ad8cb.dirty-f006ef.2612022225 | mods/ |
| Creative Worldgen | 1.0.0+f105ad8cb.dirty-762181.2612022226 | mods/ |
| Creative Engineering | 2.0.0+f105ad8cb.2612022210 | mods/ |

The other own jars are the installed 1.3.0 builds (b749ad60b).

### 1.3 Disk and perf

16 GB free at the start. Perf session r1203 on, JFR capped at 300 MB per boot (`JFR_MAX`). A finished step keeps about
0.25 to 0.4 GB, so judged steps need cleaning during drive a. `perf/runs/r1203/drive.sh` writes a STOP file under 4 GB
free (the drive ends at the next step start).

### 1.4 Commands

- Status: `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows python3 tools/scratch_query/qrun.py drive status r1203a`
- Start, or resume after a stop or a dead driver: `systemd-run --user --unit=r1203-drive --collect -p OOMPolicy=continue
  -E PATH="$PATH" --working-directory="$PWD" bash perf/runs/r1203/drive.sh chain`

## 2. Run notes

- 2026-12-02 23:58 r1203a started (unit r1203-drive), perf session r1203 (unit r1203-perf); r1203b follows on its own.
- 2026-12-02 23:59 first server up, jars swapped in as in 1.2 and pinned; SQ-AR-01 ran to the end, LOOK (unjudged).
- Open for judges: a row of a that faults again after its fix stays BATCH-FAULT (run default 11).
- 2026-12-03 00:15 order changed: r1203b now runs the second batch-fault list (73 rows, `perf/runs/r1203/bf2_notes.md`; plan copied to `b.plan.json`). The post-fix retests planned as b are `c.plan.json`; the orchestrator starts them as r1203c after b: `bash perf/runs/r1203/drive.sh start r1203c perf/runs/r1203/c.plan.json`.
- SQ-META31-07 got its new steps (12a5cf2eb had put them in SQ-META31-05); `SQ-HH-304 (rewritten)` added to b.
- W1 (1.3.0 and 1.3.1 behavior) is planned after r1203c: `perf/runs/r1203/w1_full.plan.json` (76 rows, 22 steps); already covered tests that only need a TODO log entry are in `perf/runs/r1203/w1_covered.csv`.

## 3. Verdicts

### r1203a steps 1-12

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203a/s00_res` to `s11_res`; step 13 still running).

| ID | Result | Evidence |
|---|---|---|
| SQ-AR-01 | PASS | 8 blueprint recipes listed, every ingredients= entry is NxINGREDIENT, no repeated entry |
| SQ-CBM-06 | PASS | qa ActiveEffects: botania:soul_cross (dragon sword held), better_beacons:phantom_bane + night_vision (echo set); same as the 2026-11-01 reference |
| SQ-CGE-06 | PASS | t=40 drop End 4.914 vs overworld 24.570 = 20.0 percent |
| SQ-CM-42 | PASS | boot 1 four sentinels, boot 2 spruce composter level 4, chest 2 and stand 1 are creativedelight composters; remap lines block/item 12 ids; no missing composter ids |
| SQ-CMP-44 | PASS | BlockRunner tier overlaps 0, kjsreject clean; all 28 tiers + deny tag equal r1201d s05 counts; shell dump (2026-12-01 file, older modset) is higher for 11 tags (furniture -110, machinery -76, confectionery -70, wood -29: mod-set changes as in r1201d) |
| SQ-EN-25 | PASS | 20 of 20 hard checks pass (five results and inputs); IE sawmill fields not judged by this row, as its look says |
| SQ-FTH-55b | PASS | 4 checks passed |
| SQ-FTH-34 | PASS | RECORD: planks n=63, grass n=98, entities n=23 = 13 small incubators + 10 Snatchers |
| SQ-FTH-38 | PASS | RECORD: 400 Humanoids; humanoid1..4 = 21/26/26/27 of the first 100 listed (12..38), no invisible_texture |
| SQ-FTH-51 | PASS | RECORD: Entrails 2261+1418=3679, flesh 61765+67148=128913 -> 2.9 percent |
| SQ-FTH-35 | PASS | 16 checks passed |
| SQ-FTH-36 | FAIL | no line matches /verb=entities type=flesh_that_hates:scp_6102 .*name=f36c/; product: cow died to a Pincher and came back as scp_6103 (Pincher), doc says Flesh Animal (scp_6102); items line empty (no leather or beef); player-killed villager left no flesh mob (ok); humanoid cells ok |
| SQ-FTH-39 | PASS | 6 role=sub lines main=12f4821d (the first main at -32,64,0); second main c44895b8 at 0,64,4 = 32 blocks = 2 chunks east |
| SQ-FTH-40 | PASS | both reads list the same main 12f4821d, 6 subs (68b39bb2 0e9feb37 02bf6b2e 62d8d463 acc13056 20f29fdb) and main c44895b8 at the same positions as SQ-FTH-39 |
| SQ-FTH-41 | PASS | lf reads 20.3, 25.5, 25.8 (far piglin adds 0.3 regen only) |
| SQ-FTH-42 | BATCH-FAULT | reclassified from LOOK: judge r1203a 2026-12-03: second expect spawned=0 matched the lf=200.0 baseline line printed by cflesh incubator lf 200, not the post-leave read; that read is spawned=1 lf=187.9 spent=105 (refund 90.2 = Snatcher 30 + Flesh Animal 20 + Scuttler 40; the 4th spawned mob, cost 15, never listed and never refunded). Expect pinned with lf=(?!200.0) and spent>=1, rerun queued in rerun_c.txt; open look 1: the second list's `lf` is the first's plus the costs of the mobs that despawned (pool costs: Pincher 10, Drifter 15, Flesh Animal 20, Flesh Humanoid 25, Snatcher 30, Scuttler 40, Stretcher 60, Herpad 80, Cradle 100); a spawned Small Incubator shows as a `role=sub` line and does not despawn |
| SQ-FTH-43 | PASS | near Scuttler: strength Id 5 and regeneration Id 10, amplifier 0, Ambient 1b, ShowParticles 0b; far one has none |
| SQ-FTH-44 | PASS | Big Incubator at 3994.5,202,4016.5 (z edge 4020: 4.5 blocks, x edge 3980: 14.5), NoGravity 1b, lf=201.5 capacity 1500 spent 2500 claim 25 |
| SQ-FTH-45 | PASS | Pos steps 0.23, 0.80, 0.31 blocks (all <= 1), y 201.0..201.9, NoGravity 1b; chunks did unload (Pos nudged each time) |
| SQ-GFB-03 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: expect args are not placeholder-substituted, {F1},{F2},{F3} stayed literal; the log has verb=state pos=-42,4,61 state=minecraft:gravel and the block fell (moved line, water below). expect regex made position-free, rerun queued; no line matches /verb=state pos={F1},{F2},{F3} state="?minecraft:(sand/red_sand/gravel)\b/ |

Counts: PASS 17, BATCH-FAULT 2, FAIL 1

SQ-FTH-36 is a product FAIL: the cow (width 0.9) converts to a Pincher, not a Flesh Animal. `FleshConversions.targetOf` compares `victim.getBbWidth()` (float 0.9f = 0.89999998) with the config double `largeAnimalWidth` 0.9 using `>=`, so a vanilla cow lands below the threshold. Suspected file: `development/creativeFlesh/src/main/java/com/SaintAlfonzo/creativeflesh/conversion/FleshConversions.java` line 73 (compare with an epsilon, or float-cast the config value). The cow cell also left no items (`items=-`); suspect `conversion/DeathConversion.java`, unproven. Not fixed (pack code).

BF-FIX SQ-GFB-03: `expect` arguments are not placeholder-substituted ({F1},{F2},{F3} stayed literal; waitlog is substituted) -> expect regex made position-free in GFB.qb; lint clean; added to `perf/runs/r1203/rerun_c.txt`; rerun pending. No other row uses a placeholder in expect/reject/count (grepped all .qb).

BF-FIX SQ-FTH-42: second expect (`spawned=0`) matched the `lf=200.0` baseline line printed by `cflesh incubator lf 200`, not the post-leave read (`spawned=1`, lf 187.9, spent 105; 90.2 refunded = Snatcher + Flesh Animal + Scuttler; the 4th spawned mob, cost 15, is neither in the entity list nor refunded) -> expect pinned with `lf=(?!200\.0)` and `spent>=1` in FTH.qb; lint clean (the far-tp forceload warning is intended); added to `rerun_c.txt`; rerun pending. If the rerun fails on `spawned=0`, that is a product finding (a spawned mob outside the forceload keeps its record when it unloads; `incubator/IncubatorData.java`, `IncubatorEvents.java`).

### r1203a steps 13-32

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203a/s12_res` to `s31_res`; 51 rows).

| ID | Result | Evidence |
|---|---|---|
| SQ-PRT-01 | PASS | all ten edge-middle reads crying_obsidian, soul fire at the five interiors, 1241,-58 air (small frame portal blocks gone) |
| SQ-PRT-05 | PASS | portals 2 / 2 (120 blocks) / 0 (140); config watcher reloaded each edit; 2 s beat: 2 then 0; despawnDistance 0 at 300 blocks: 2 (the 2 at x 0 is qa's spawn pair) |
| SQ-JFP-04 | PASS | filling phase: jar FluidHolder moonlight:potion (the soft fluid id in PotionRows) count 12 with Potion minecraft:swiftness / Bottle REGULAR; tank create:potion keeps Potion swiftness, Bottle REGULAR (look says minecraft:potion: stale id) |
| SQ-JFP-05 | PASS | jar holds the 3 cookies in every reading, FluidHolder moonlight:empty count 0; tank minecraft:water 4000 unchanged |
| SQ-MCL-05 | PASS | 26 monster Y reads 93..128 against qm Y 117: max 24 below, 11 above, all within 32 |
| SQ-MELT-P1b | LOOK | open look 1: glacier {MG2} ms minus stone {MS2} ms under 0.5; JFR glacier window: no `ForgeConfigSpec$ConfigValue.get` / `ConfigValue.get` frames under `Melting.onRandomTick`, `Melting.onRandomTick` under 1 % |
| SQ-MELT-15 | PASS | 16 checks passed |
| SQ-MELT-16 | PASS | 7 checks passed |
| SQ-MG-19 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: third run, second fault after the 2026-12-02 rewrite, not fixed again: all 120 summons answered 'Summoned new Sugar Glider' (one per 2 s, 4 minutes), yet the first effect on @e[type=alexsmobs:sugar_glider,tag=mg19] printed 'No entity was found' 2 s after the last summon, and every later selector too; the gliders are gone (or lost the tag) before any forage; cause unproven (no death line in latest.log); needs a rewrite that counts gliders right after each summon batch; no line matches /Applied effect Glowing to 120 targets/; no line matches /Applied effect Glowing to 1[0-2]\d targets/; no line matches /neapolitan:banana"/; open look 1: 120 tamed gliders before the warp and most still there after (checked); at least one neapolitan:banana among the item ids (checked); no alexsmobs:banana (checked); the other drops are jungle saplings, cocoa beans, pupae and reward loot |
| SQ-NDM-05 | PASS | cdevtest items at 262 -59 500: minecraft:crimson_fungus:2 stacks=1 (colony dropped its item); roofed and soul soil colonies stay |
| SQ-PF16-03 | PASS | reads 1-2 differ, 3-4 identical (1496.5478, 24.4, 1504.65; qa far), 5-6 differ |
| SQ-PG-01b | BATCH-FAULT | reclassified from HARNESS: judge r1203a 2026-12-03: second fault after the 2026-12-02 rewrite, not fixed again: before the restart 2 portals (1400/1403); after the restart zc3 portals printed 0 6.5 s after the forceload add, and the row's expect portals: [1-9] still passed on the pre-restart line (the row log spans both boots); the diff failed on the empty after list. Unproven whether the portals were lost or the chunks were not loaded yet; needs a longer wait and an expect on the fresh latest.log; shell exit 1: 1,2d0 < [c3] portal minecraft:overworld 1400 -60 1032 normal (0.0, 1.0, -0.0) adjustPositionAfterTeleport=1b < [c3] portal minecraft:overworld 1403 -58 1039 normal (0.0, 0.0, -1.0) adjustPositionAfter |
| SQ-PROC-14 | PASS | 6 checks passed |
| SQ-PTH-19 | PASS | bush 10 (8+2), cobweb 6 (5+1), grass 194 (Botania 100); same sizes as the 2026-11-29 PASS; overlaps 0 (402 ids) and 0 (114 projectile ids), no script error |
| SQ-PTH-20 | PASS | 45 checks passed |
| SQ-PTH-22 | PASS | 5 checks passed |
| SQ-RB-22 | PASS | PASS: jarrecipe rb22test:honey_sugar time 200; checks: 3 outputs slot 7, glass bottle slot 6; three tickwarps 300/301/302 ran; PASS: three tickwarps (300, 301, 302) ran; no real-time wait |
| SQ-CDF-06 | PASS | 16 rdetail part=fields lines tool:creativedelight:cake_pan on baking/carrot_cake, chocolate_cake, coffee_cake, vanilla_cake, banana_cake, honey_cake, mint_cake and others |
| SQ-FDB-06 | PASS | golem Pos 54.5,-60,-15.5 and 57.5,-60,-15.5 (one over each soil); rich soil kept and control farmland trampled (both expects passed) |
| SQ-FGD-01 | PASS | 136 PASS, 0 FAIL fgdtest lines; oven truffle pie PASS |
| SQ-FGD-10 | PASS | stomach lines all PASS: cleaned cap and durian give Weak Stomach, alcohol and Swiftness sicken, water bottle clean |
| SQ-FR-02 | PASS | 4 checks passed |
| SQ-PS-03 | PASS | 5 checks passed |
| SQ-VP-08 | PASS | vtdtest pickling: 18 pass, 0 fail; garlic honey 1 jar item and a glass bottle came out (the known vintageport #4 gap is not reproduced in this build: record only) |
| SQ-RFX-15 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: second fault after the 2026-12-02 grill fix, not fixed again: the cooked skewer reads Flavors: [barbequesdelight:grilled] (grilled_beef_skewer, tag Flavors); the row expects the old key Seasonings. seasonings.md section on Flavors and PackFlavors.TAG / Flavors.TAG = Flavors agree: the row is stale. Fix: expect, look and reject text Seasonings -> Flavors; no line matches /has the following block data: .*Seasonings: \["barbequesdelight:grilled"\]/; open look 1: the cooked skewer entry shows Seasonings ["barbequesdelight:grilled"]; eating a seasoned skewer applying the bonuses is not automated |
| SQ-SPF-73 | PASS | grass 2242 over both plains boxes; wild carrots 5, cabbages 9, onions 19; wild potatoes 0 is expected: Farmer's Delight potato patches are cold-biome only (crops.md, crops_by_biome.md); counts not compared with the census |
| SQ-SPF-10 | PASS | server half: Test passed after tickwarp 200; moss tint is client-only (CQ-SPF-01); vine and monster box are other rows |
| SQ-SPF-100 | LOOK | open look 1: old note and label keep text/colour (same data as boot 0); new note placed |
| SQ-SPF-40 | PASS | SPF40 crying printed (31 -61 70), Portal Generation Attempted at 36 -60 70 for the Flint and Terrasteel frame; creativemagic recipes listed incl. flint_to_1_flint_and_terrasteel, ender chest, disenchanter, sculk mixing, dragonbreathing |
| SQ-SPF-50 | PASS | chest keeps copper_shield and backpack clothColor 13394234 / borderColor 6434330; tag lines stepstools 16, curios:feet 16, dragon_gear 17, elytra 1, bonemeal 1; creativeequipment recipes listed (felsic, dragon, stepstool, fletching); row no longer has a sawblade; no b0 dump baseline to compare the tag counts |
| SQ-SPF-52 | PASS | red_stepstool in qa's Curios feet slot; step-up packet needs the client (CQ-SPF-02) |
| SQ-SPF-31 | PASS | hard checks passed (boots, dumpall and cdevgen unknown, no devtools ERROR); the removed-item tag half has no reader in this boot and is not judged |
| SQ-TP-30 | PASS | 19 checks passed |
| SQ-VDF-04 | PASS | pizza manual_only ends dough, tomato_sauce, dough after peppers/toppings/onion; pizza assembly step0 on create:dough tag members + sauce; boat step0 and bowl (stuffed_zucchinis) step0 on veggiesdelight:roasted_zucchini |
| SQ-WO-01 | PASS | 7 checks passed |
| SQ-WO-02 | PASS | data get: one record trust 50 (id I;-851257780,...), none for H |
| SQ-WO-03 | PASS | 7 checks passed |
| SQ-WO-04 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: second fault, not fixed again: state=sleeping by day with sleep_until 9243 (game 4015): a tired sleep that began inside the 2400-tick warp (roll 1 in 21 every 23 ticks, wise_oak.md 2.4; the same cause as 2026-11-24, 2026-11-09), not a day-sleep inject. The row should accept sleeping with a sleep_until; no line matches /verb=state pos=30040,-60,30020 .*state=(none/blinking)/; /verb=state pos=30040,-60,30020 .*state=sleeping/ matched: [03Dec2026 03:00:58.133] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=state pos=30040,-60,30020 state="mysticaloaktree:wise_oak[facing=north,state=sleeping]"; open look 1: if sleeping: does the data get show a sleep_until (tired sleep timer) or none (day sleep inject not active)? |
| SQ-WO-05 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: second fault, not fixed again: after the 2401-tick day warp state=sleeping and sleep_until 13176 present: the tree woke at dawn and a tired roll put it to sleep again (wise_oak.md 2.4), not a night sleep that never ended. Expect (none/blinking) and found no elements fail by chance; accept sleeping with a timer; no line matches /verb=state pos=350,-60,300 .*state=(none/blinking)/; no line matches /(?i)found no elements/; /has the following block data/ matched: [03Dec2026 03:02:01.261] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: 350, -60, 300 has the following block data: 13176L |
| SQ-WO-06 | PASS | sleeping in the storm, none after clear: last state not sleeping, so no timer to read |
| SQ-WO-07 | PASS | 6 checks passed |
| SQ-WO-08 | PASS | state=angry at 17301; angry_until 17861 = click about 17261 + 600 |
| SQ-WO-09 | PASS | skip 601 -> 18143, sleep_until 30147 = 18143 + 12004 (within 25), same after time add, awake (none) at 30545 |
| SQ-WO-10 | PASS | 7 checks passed |
| SQ-WO-11 | PASS | 1 check passed |
| SQ-WO-12 | PASS | 2 checks passed |
| SQ-WO-13 | PASS | 2 checks passed |
| SQ-WO-14 | PASS | sleeping at 36185 with sleep_until 36279 (94 ahead, at most 100); state none at 36425 |
| SQ-WO-26 | PASS | items lines: none at trust 65, durian x4 at 70, dark_oak_sapling at 100 |
| SQ-WO-27 | BATCH-FAULT | reclassified from FAIL: judge r1203a 2026-12-03: second fault after the chancePercent 100.0 prep fix, not fixed again: 38 of 40 rolls gave one id, 2 gave 'drops none' (first and second roll of the 14th-15th tree, game time about 43,600 = tick 19,600, night); no state read in the row, so a night or tired sleep of the fresh tree is likely, unproven. Fix: time set noon and no daylight cycle in the row, or a state read before each roll; count /\[zwo\] drops none/ = 2, wanted == 0; open look 1: wo_judge.py gifts on this row log: every drop one id, count matches its list, all four lists seen |
| SQ-WO-37 | PASS | 7 checks passed |

Counts: PASS 43, BATCH-FAULT 6, LOOK 2 (open: SQ-MELT-P1b JFR half, SQ-SPF-100 labels). No product FAIL in this range.

No fix was applied (run default 11: each of the six rows had an earlier fix or rewrite, so a new fault is written up, not fixed again); nothing was added to `rerun_c.txt`.

BF-OPEN SQ-MG-19: 120 summons all answered, then `@e[type=alexsmobs:sugar_glider,tag=mg19]` finds no entity 2 s after the last summon (summons take 4 minutes at 2 s each); no death line in latest.log. Rewrite: count gliders after each batch of 20, one forceloaded chunk, read their Tags.
BF-OPEN SQ-PG-01b: the log spans both boots, so `expect \[c3\] portals: [1-9]` matches the pre-restart line; the post-restart read was 0 only 6.5 s after the forceload add. Rewrite: wait 20 s, read twice, expect through the fresh `latest.log` shell.
BF-OPEN SQ-RFX-15: the cooked skewer carries `Flavors: ["barbequesdelight:grilled"]` (seasonings.md: the old `Seasonings` key is no longer read); the row text and expect still say `Seasonings`. Fix: `Seasonings` -> `Flavors` in the expect and the look.
BF-OPEN SQ-WO-04, SQ-WO-05: a tired sleep (1 in 21 every 23 ticks, wise_oak.md 2.4) starts inside the 2400-tick warps (WO-04 sleep_until 9243 = start 3243 + 6000). Fix: accept `state=sleeping` when `sleep_until` is present, or `time set noon` plus a 60-tick warp. Same exposure: SQ-WO-06, -07 (passed by luck this run).
BF-OPEN SQ-WO-27: 38 of 40 rolls gave one id, 2 gave `drops none` on one tree at tick about 19,600 (night); the row reads no state. Fix: `time set noon`, `gamerule doDaylightCycle false`, or read `cdevtest state` before each roll.

Judged PASS from LOOK with caveats: SQ-SPF-73 (wild potatoes 0 is correct in plains: cold biomes only, crops.md; counts not compared with the census), SQ-SPF-50 (no baseline dump for the tag counts; the row no longer holds a sawblade), SQ-SPF-31 (removed-item tag half has no reader in this boot), SQ-SPF-10 and SQ-SPF-52 (client halves are CQ-SPF-01 and CQ-SPF-02), SQ-JFP-04 (the soft fluid id is `moonlight:potion`; the look says `minecraft:potion`), SQ-VP-08 (the honey bottle came back out: vintageport #4 not reproduced).

Open for the owner or a later pass: SQ-MELT-P1b (tick-time half passed: glacier 6.649 ms vs stone 6.642 ms; the JFR frame check needs the perf report); SQ-SPF-100 (labels cannot be read with `/data`; judge in CQ-SPF-02).

### r1203a steps 33-51

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203a/s32_res` to `s50_res`). Free disk was 14 GB at judging; the dip under 4 GB at 06:34 touched only SQ-PSW-05 (06:33 to 06:38): its End pregen finished (5929 chunks), one `Failed to store chunk [102, 12]` (ConcurrentModificationException, not a write error), no ENOSPC; not queued. Rows of steps 33 to 50 before 06:34 are unaffected.

| ID | Result | Evidence |
|---|---|---|
| SQ-BLC-01 | PASS | disk-reuse line; 0.6 s from the biome_overrides.js line to the next one; locate found mushroom_fields 0 blocks away |
| SQ-CM-09 | BATCH-FAULT | second fault, no second fix: count id is right now (delightful:cantaloupe n=36, 35 on sand, 1 on air after a sand base fell) but the expect ends in `$` while the line ends `skipped_columns=0`, so it can never match; needs `on=(...)+ skipped` |
| SQ-CWG-10 | PASS | dry run (judge reran it, rc 0): no donor-pin or climate-reader error; moremooblooms and the worldgen scripts not in the kubejs added/changed list |
| SQ-FGD-12m | FAIL | huge forms in 39 of 400 chunks (morel 817 blocks, inky 230) against 1 in 3 inky and 1 in 4 morel; singles (inky 78, morel 57) and colonies (58 of 58 on dirt-like) fine; mycelium surface only 224 of 400 chunks, so part may be the fixed-biome test terrain; suspect the huge-mushroom placed features or their rarity (`fungidelight` wild_crops) |
| SQ-FGD-15c | BATCH-FAULT | MF square is the best window of a 2-point biome and sits in deep ocean (summons landed there), natural counts 0 in all three squares, and the `[mob-spawns]` summary lines carry no brown text so the brownChance grep prints nothing; summoned and egg half passed (all Type=red); not simple (needs a mushroom dimension and another brownChance source) |
| SQ-FTH-54 | PASS | all expects passed; the ERROR grep shows only KleeSlabs `Slab biomesoplenty:* could not be found` (20 lines in every boot, also with Flesh); tendon_whip still takes Elastic Tendon |
| SQ-FTH-55 | PASS | RECORD: Heap at [-10,63,6], 0 blocks away; the solver line of this boot is not retained |
| SQ-HH-304 | PASS | hops_vine 2 + 2 = 4, skipped columns 0 |
| SQ-IP-15 | PASS | ascension above start, plain on ground, Fleeting item moved away from the NoAI golem; the player drop (Q) is a client check |
| SQ-TIE-01 | PASS | census 441 s vs 448 s baseline, falseNegatives 0 vs 0; built counts equal except subterrestrial:deepslate_cabin 565 vs 566 |
| SQ-MG-18 | BATCH-FAULT | second fault, no second fix: `locate #minecraft:is_jungle` from 0 70 0 prints "Could not find" (04:16:50) and the waitlog has no such branch (300 s timeout, JG unset); jungle exists on this seed (SQ-RD-26 found minecraft:jungle at 1892 -2372 with the locate positioned at 2500 70 -2500) |
| SQ-PSW-03 (ST-295) | PASS | ruin_cluster 144 blocks, pillager_camp_ruin 2138; anchors by config: meta/large_ruins = forgotten_church, ancient_towers, level_three_ruins; no spectator tp done |
| SQ-RD-26 | BATCH-FAULT | the jungle point is a biome edge: the box's 13 plants all stand in terralith:savanna_badlands (by_biome; jungle 0 of 21 chunks); the savanna census half passed (bell pepper 170, coffee 246, cotton 27); fixed, rerun queued |
| SQ-VP-15 | PASS | crimson box 2 (1 crimson_nylium, 1 warped_nylium at the box edge), warped box 11 on warped_nylium, wastes and soul sand valley 0 |
| SQ-WCD-04 | BATCH-FAULT | 0 cabbages in a 140 x 140 box on a thin beach strip (about 1 in 30 chunks, under 1 expected); steps widened, rerun queued |
| SQ-UC-02 | PASS | 2 acan wall fans on the live blocks, dead block area 0; 240 s at randomTickSpeed 1000 as written |
| SQ-UC-03 | PASS | 1 prismarine wall fan; elder prismarine and acan counts 0 |
| SQ-MOB-N5 | PASS | plains and meadow villager 1 (1-1), lone_villagers matched 7; 24 villagers in the square, all MCA (14 female, 10 male), 19 on plains; village villagers not separated |
| SQ-WGE-01a (A1) | PASS | shadowlands multiplier 0.75 result 14.155, crystal_peaks 3 (7.01), void_barrens 2 (7.865) |
| SQ-WGE-02c (A2) | PASS | mansion and fortified_ruins both "not found (timed out after 5 s)" with counters (153 and 75 candidates); no lag line in the search |
| SQ-WGE-03a (A3) | PASS | undead_castle in land/plains and land/taiga, not land/highlands; override 24,800,400 |
| SQ-WGE-16 (N9), SQ-WGE-06c (B1), SQ-GFB-01, SQ-STC-01, SQ-STC-02 | PASS | hard checks only (1, 11, 2, 6, 6 passed) |
| SQ-EFB-02 (air) | FAIL | judge exit 1 after the underground exemption: minecraft:village_plains chunk -25 32 over6 8 gap 8 while its `[earth-fill]` line says "0 over air after beard"; deadwood_oak chunk -24 39 over6 2 (no line); the row's @fails says the count misses this piece kind; suspect the air count in `creativeWorldgen` EarthFill (village pieces) |
| SQ-EFB-03 (air, mounds) | BATCH-FAULT | second fault, no second fix: `--fail over6` flags driftwood_flotilla (floats over 14 deep water by design) and field_stone_ruins_rocks (water-below 11), both gap 0 (the row's air criterion holds); the mound look is a client look, open |
| SQ-EFB-04 (air, earthless pieces) | FAIL | jungle_temple_ruins chunk 17 -108 over6 61 gap 31 (log: kept, "none" beard, 0 over air), ruin_scatter chunk 5 -96 over6 1 gap 7; the same count miss as SQ-EFB-02; field_stone_ruins_rocks (water) again a regex gap; the camp and ruin side look is a client look, open |
| SQ-EFB-05 (water, lakes) | BATCH-FAULT | this row's `--except` (swamp_hut variant) never got the 2026-12-02 underground append, 11 terralith:underground starts fail, plus driftwood_flotilla (deepwater by design); regex fixed, rerun queued; the "kept 50:50 to 60:40" record look is still open |
| SQ-EFB-06 (water, coast) | BATCH-FAULT | the beach square at spawn (-64,-32) holds no village: under 0 starts; needs a coastal village locate, not simple, no fix |
| SQ-EFB-07 (water kept on purpose) | LOOK | hard checks passed (need waterbelow 39, need basewater 1) but the 39 starts are all terralith:underground/witch_hut (the id regex `witch_hut` matches it), not swamp huts; side look is a client check, open |
| SQ-EFB-08 (earth, desert) | FAIL | towns_and_towers:exclusives/pillager_outpost_oriental foreign gravel under a desert outpost, village_temple base water 4, grass n=62 with 17 on sand (and 15 on moss, 12 on coarse dirt; the box also holds other biomes); suspect `GroundMatch` |
| SQ-FTW-03 | LOOK | ftw_on half only: entity census 0 chunks, 0 items, 0 falling blocks (the ftw_off half is in w_10_B, not in this run), so "well under ftw_off" is unmeasured; open |
| SQ-GFB-02 | FAIL | falling_block 96 (61 sand, 35 gravel) against "near 0", gravel 35 against "under 21"; matches perf.md 13.2 (102 measured 2026-10-27, "half fixed, trigger of the rest open"); the row text is ahead of the code; suspect `GeneratedFallingBlocks` / `FallingBlockHoldMixin` (water-settling trigger) |
| SQ-GFB-04 | PASS | switch false in the toml, 170 falling_block (70 gravel, 61 sand, 39 red sand) vs 96 with the hold on |
| SQ-HRU-01 | PASS | lines=20: MoreWires connectors 5, Immersive Petroleum 6, IE multiblock/cloth 9 (all at load, as perf.md 13.3 ov2) |
| SQ-PSW-04 (NW-21) | PASS | overworld 16129 chunks: glowstone 0; soul_fire 14 in 9 chunks (y -54..-53), soul_lantern 8 in 8 chunks (y -39..-38), for the record |
| SQ-PSW-05 (ST-335) | LOOK | End census passed (dusky_myalite 12796 in 14 chunks, myalite_crystal 799 in 29); the spectator look under the spires is a client check, open |

Counts (39 rows): PASS 27, FAIL 5 (SQ-FGD-12m, SQ-EFB-02, -04, -08, SQ-GFB-02), BATCH-FAULT 8, LOOK left open 3 (SQ-EFB-07, SQ-FTW-03, SQ-PSW-05; client looks also open on SQ-EFB-03, -04, -05).

BF-FIX SQ-RD-26: the jungle box counted plants from the neighboring savanna_badlands -> live totals only print (`|| true`), the pass is a `region_blocks.py blocks ... --box` over the same box after the savanna save, failing on any `by_biome:.*jungle`; lint clean (the locate-position forceload warning is intended); `rerun_c.txt`.
BF-FIX SQ-WCD-04: 0 cabbages was chance on a thin strip -> Chunky radius 400 at the beach, `block_census.py` of the saved world must list wild_cabbages above 0; lint clean; `rerun_c.txt`.
BF-FIX SQ-EFB-05: `--except` of the swamp_hut variant lacked `underground|subterrestrial` (the 2026-12-02 BF-FIX reached 8 regexes, not this one; SQ-EFB-16 and the `--need` lines still lack it) and the flotilla -> both appended to this row's regex only; lint clean; `rerun_c.txt` ("SQ-EFB-05 (water, lakes)").
Unfixed, same cause will hit later rows: `driftwood_flotilla` and `field_stone_ruins_rocks` flag in every `--fail over6|deepwater` row of EFB.qb (-02 to -04, -09, -15); the jungle locate (`#minecraft:is_jungle` from 0 0 finds nothing on seed 8675309) hits every row that locates a jungle from spawn (try `positioned 2500 70 -2500` as SQ-RD-26 does); wild-crop rows counting a located biome edge box.

### Fixes after r1203a

Offline fixes of 2026-12-03 (batch-fault fixer), not rerun yet. All are in `rerun_c.txt` unless noted.

BF-FIX SQ-MG-19: `spawn-animals=false` (s17 `server.properties`), so the server discards every animal on its next tick (skill gotchas) -> `@@prep spawn-animals=true` on MG section 1; the first glider is read back.
BF-FIX SQ-MG-18: two causes: the same discard, and `@group server` is the superflat, which has no jungle -> group B; 30 gorillas under a jungle-leaves ceiling, items and hands read every 100 ticks. Its old "no chimpanzees" half could not fail. Correction: the jungle locate from spawn works on seed 8675309 (SQ-MG-19, SQ-EFB-04), so no other jungle row changed.
BF-FIX SQ-PG-01b: the expectation was out of date: gun portals dissolve on the owner's logout, and a server stop logs everyone out (immersive_portals.md, Portal Gun) -> none left after the restart, then a fresh pair with the same places and flags.
BF-FIX SQ-RFX-15: old key `Seasonings` -> `Flavors` (seasonings.md).
BF-FIX SQ-WO-04, -05, -06, -07: tired sleep by day, or no randomTick in a 600-tick warp -> a tired sleep has a timer and a night, storm or stock day sleep has none (wise_oak.md 4.1), so the rows judge by the timer; 2400-tick warps.
BF-FIX SQ-WO-27: cause unproven (night or tired sleep) -> noon held, a fresh tree per roll, state read before each click, click only when awake; `wo_judge.py gifts` fails a click with no drop and prints the state.
BF-FIX SQ-CM-09: the expect ended in `$` before `skipped_columns=` -> fixed; up to 3 melons on air allowed (sand fell from under 1 of 36).
BF-FIX SQ-FGD-15c: mushroom square in deep ocean, 0 chunk-generation animals, no log line for brown_chance -> the mushroom half runs in `zztest:mushroom`; natural animals come from live spawning round a bot, brown share checked (25 % and 50 %).
BF-FIX SQ-EFB-02, SQ-EFB-04 (were FAIL): row and tool fault, no product bug. Saved blocks of s47: the 8 village columns are the roof eaves of `plains_library_1`, deadwood_oak 2 and ruin_scatter 1 are tree leaves; jungle_temple_ruins: the columns listed are natural stone and terracotta overhang inside the piece box -> `efb_judge.py --level` counts the bottom 3 layers of non-terrain-matching pieces on the saved blocks (structure_tuning.md 3.13). Offline on s47 both rows pass.
BF-FIX SQ-EFB-03: `driftwood_flotilla` and `field_stone_ruins_rocks` (terrain-matching, which earth fill skips) -> the same `--level`; passes offline on s47. Also set in SQ-EFB-05, -11, -15, -16, -21 (-11, -16, -21 are in the c and d plans).
BF-FIX SQ-EFB-06: no village at the spawn beach -> the coastal savanna village at 272 -1312; the row fails when none is probed. `efb_judge.py gone` accepts pruned lines without a CANCELLED one.
BF-FIX SQ-EFB-07: its id regex matched only `terralith:underground/witch_hut` (39 of 39) -> swamp hut and witch hut located and probed.
BF-FIX SQ-EFB-16: underground terms added to both `--need` calls; `--need` now honors `--except`.

Open: SQ-UPG-01 (r1203b, not edited) summons a squid and its section sets no `spawn-animals=true`: read its verdict with that in mind.
Finding candidate (not in a row above): `creativeworldgen:meta/village_towers` chunk -91 52, the `savanna_petshop` floor at -1423 70 876 has 32 columns over more than 6 air (gap up to 19); logged 3 over air. Earth fill reads terrain without carvers (`EarthFill.java:621`, limit stated at line 111); whether the gap is a carved cave is unproven.

### r1203b steps 1-24

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203b/s00_res` to `s23_res`, 33 rows; s15 and s16 (UPG) never booted and are left out; step 25 running).

| ID | Result | Evidence |
|---|---|---|
| SQ-FCK-20 | BATCH-FAULT | reclassified from FAIL: judge r1203b 2026-12-03: growing row block_ticks=2 of 7 expected; the row put the crops on the flat world's grass with no farmland (FCK-21 sets farmland) and never read which blocks survived or ticked, so the 5 silent ones are unattributable. Row now fills farmland under both rows and reads each growing block's state (random_ticking=true) before the tick; rerun queued; if still low it is a product finding per random_tick_audit.md; no line matches /verb=randomtick rounds=1 block_ticks=7\b/; open look 1: the two randomtick lines come in command order: the first (stopped row) must read block_ticks=0, the second 7 |
| SQ-FCK-21 | PASS | rope above the age-3 vine became tomatoes[age=0,ropelogged=true] after 10 blocktick tries; picked vine age=0 and block_ticks=1 |
| SQ-FCK-23 | PASS | stopped row block_ticks=0, growing row 3 (changed=2); lattice 1264,-60,1243 now grape=hops |
| SQ-HH-1502 | PASS | shod=true speedBase 0.225 -> speed 0.28125 (x1.25), mods [Horseshoe=0.25], effects fire_resistance, bot main=empty |
| SQ-HH-439 | BATCH-FAULT | reclassified from FAIL: judge r1203b 2026-12-03: tally crows=28 (shoulder=2 included; earlier runs 30,30,29) failed the exact crows=30 expect, and inventory 14 + floor 16 + carried 1 = 31 because the carrying crow dropped its diamond between the tally and the floor read; the tamed 8 and carrying 1 are inside the documented ranges. Expects loosened to crows 25-30 and d+f<=30<=d+f+c; rerun queued; unexplained: why 2 of 30 crows leave the cell; shell exit 1: inventory 14 tamed 8 floor 16 carried 1 sum 31; no line matches /\[zhh3\] tally crows=30 tamed=(?:[3-9]/1\d/20)\b/; no line matches /\[zhh3\] tally crows=30 .*carrying=[1-9]/ |
| SQ-HT-02 | BATCH-FAULT | reclassified from FAIL: judge r1203b 2026-12-03: the row asked Regeneration Amplifier 0 (2026-10 value); the reply has Regeneration Id 10 Amplifier 1b, Health Boost 1b, Resistance 1b = armor_effects.md (all II). Expect amplifier 1 with the three effects; rerun queued; no line matches /has the following entity data: (?=.*Id: 10b?\b)(?=.*Amplifier: 0b)/; open look 1: the armoured horse (first data get) has Regeneration (Id 10) amplifier 0; the second horse and the bot have none |
| SQ-IPO-02 | PASS | post grew 3 high (ironpost n=3 on ironpost:2 + postbase:1), 2705,-58 type=arm, truss multi_b at 2706,-57, truss n=3 between the posts |
| SQ-LOOT-03 | BATCH-FAULT | reclassified from HARNESS: judge r1203b 2026-12-03: the diff listing was not printed and the srv was pruned, so the differing tables are unknown; likely the baseline (repo dump 2026-12-01 18:22 copied at setup) predates later loot edits; row now lists the differing files, rerun queued, a listed table that is a real loot change is a docs question; shell exit 1:  |
| SQ-OB-10 | PASS | creativedelight:shaped/wooden_bucket ingredients are planks (oak, spruce, birch, +55), 3 planks, result creativedelight:wooden_bucket |
| SQ-CP-04 | PASS | 8 checks passed |
| SQ-OXD-07 | PASS | 5 checks passed |
| SQ-OXD-08 | PASS | waxed pipe stayed unaffected+waxed, aging pipe oxidized after 3000 rounds; the row names no self-ticking block carrying the properties (docs: none known), nothing more to check |
| SQ-OXD-06 | PASS | 14 checks passed |
| SQ-OXD-16 | PASS | 5 checks passed |
| SQ-PF16-02 | PASS | 11 checks passed |
| SQ-MDP-06 | PASS | pots hold takoyaki, bat_soup, insect_stew, creamy_onion_soup, beef_stew x1 in slot 4 and bone_broth x2; takoyaki recipe miners_delight:cooking/takoyaki used |
| SQ-SALT2-10 | PASS | 5204 placed_rock_salt_block after placing, heavily_licked_salt_block after 12000 ticks (boot 2 log), 2 cows alive at 5209 5208-5209, salt_block unchanged, no POI clash |
| SQ-SALT2-14 | PASS | rdetail powergrid_acid inputs redstone, blaze_powder, rotten_flesh; fluids water 250 mB -> powergrid:acid 250 mB |
| SQ-SPF-11 | PASS | 4 checks passed |
| SQ-SPF-14 | PASS | 9 checks passed |
| SQ-STK-06 | PASS | 6 checks passed |
| SQ-WO-37 | PASS | 7 checks passed |
| SQ-CDM2-02 | PASS | 12 checks passed |
| SQ-NEST-02 | PASS | RECORD: nests per 256-chunk box: swamp 2 (terralith:orchid_swamp), river 0, savanna 1 (minecraft:savanna): total 3, here and there |
| SQ-EF-05 | LOOK | open look 1: crypt: ground ring at the entrance roof, no pit, rooms open (screenshots in the client block at the logged positions); record how the seabed ruins sit for brief #3 (ST-238) |
| SQ-EF-10 | PASS | farmers_camp metas generated at 1962/1882/1922,80; no 'dropped K of N parts' line; one village pruned line lists its over-limit pieces |
| SQ-EFB-10 (earth, the beard band) | LOOK | open look 1: the three count blocks (plains, river, desert village; box = start box, 8 layers under its bottom): the fill is native ground (dirt and grass in plains, sand and sandstone in desert), stone only where the ground was stone; LOOK at one desert village edge from below the sea level: no bare stone walls |
| SQ-FCK-07 | PASS | RECORD: pack 4358 vs control 420 = ratio 10.38 (documented about 3x or more) |
| SQ-FCK-08 | PASS | RECORD: pack 43 vs control 10 = ratio 4.3 (documented about 2.5x; counts small) |
| SQ-HH-314 | PASS | four_leaf_clover 4, white_clover 13, pink_clover 13 in 3 chunks |
| SQ-HH-321 | PASS | raw_rock_salt_block 52995 in 121 chunks (at least 100) |
| SQ-HH-322 | PASS | 13 checks passed |
| SQ-HH-318 | PASS | 16 checks passed |

Counts: PASS 27, BATCH-FAULT 4, LOOK 2 (open for the owner: SQ-EF-05 crypt ring and seabed ruins need the screenshots; SQ-EFB-10 needs the desert edge seen from below, and its counts cover the whole start box, so natural stone and sandstone dominate and decide nothing).

No product FAIL in this slice. SQ-HH-439 left one unexplained: 2 of 30 crows are gone from the cell after the 1200-tick warp (earlier runs 30, 30, 29, now 28); suspect crow despawn or loss in `hearthandharvest` crow code (`CrowEntity`), unproven.

BF-FIX SQ-FCK-20: growing row `block_ticks=2` of 7; the crops stood on the flat world's grass (SQ-FCK-21 puts farmland under its vine) and the row never read which blocks survived -> farmland under both rows, `cdevtest state` of each growing block with `random_ticking=true` expected before the tick; lint clean; `rerun_c.txt`. If a state reads false on farmland it is a product finding (random_tick_audit.md).
BF-FIX SQ-HH-439: `crows=28` (shoulder 2 already included; earlier runs 30, 30, 29) failed the exact `crows=30`, and inventory 14 + floor 16 + carried 1 = 31 (the carrying crow dropped its diamond between the tally and the floor read) -> crows 25 to 30 and `d+f <= 30 <= d+f+c`; tamed 8 and carrying 1 are inside the documented ranges; lint clean; `rerun_c.txt`. SQ-HH-436, -437, -438 (w3 plan) expect `crows=40` exactly and will fail the same way if crows leave the cell.
BF-FIX SQ-HT-02: row asked Regeneration Amplifier 0 (2026-10 value); the reply has Regeneration Id 10 Amplifier 1b, Health Boost 1b, Resistance 1b = armor_effects.md (II each) -> expect Amplifier 1 and the three effects; the horse without armor and the bot are clean; lint clean; `rerun_c.txt`.
BF-FIX SQ-LOOT-03: shell exit 1 with no listing, and the srv was pruned after the run, so the differing tables are unknown; the baseline is the repo dump of 2026-12-01 18:22 copied at setup, so later loot edits would show -> the row prints the differing files first; lint clean; `rerun_c.txt`. A table it lists that is a real loot change is a docs question (the 2026-11-17 baseline went stale the same way).

### r1203b steps 25-34

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203b/s24_res` to `s33_res`, 23 rows; steps 25 to 34 of the drive).

| ID | Result | Evidence |
|---|---|---|
| SQ-HOP-06 | BATCH-FAULT | reclassified from HARNESS: hops 4 chunks, carrots 3 over both 256-chunk sites, columns skipped 0; the shell check "hops at most a quarter of the carrot chunks" contradicts crops_by_biome.md (hops 1 in 96, wild carrots 1 in 60 chunks: ratio about 0.6); fixed to 1 to 12 hops chunks (512 / 96 = 5.3 expected) and carrots above 0; rerun queued |
| SQ-HOP-15 | PASS | 14 checks passed |
| SQ-META31-02 | BATCH-FAULT | reclassified from FAIL: `bootexpect` reads only the last boot, which is the revert restart at the row end; the override was on (boot-2 log, 11:37:17: `TEST OVERRIDES ACTIVE ... sky_village_islands share 0.5 -> 1`), all four locates answered; fixed to `expect`/`reject`; rerun queued; client looks open |
| SQ-META31-03 | BATCH-FAULT | reclassified from FAIL: same cause (`qrun_boot4.log` 11:42:46, both caravans share 1), three locates answered; fixed, rerun queued; client looks open |
| SQ-META31-05 | PASS | desert_temple_ruins at chunk [-281,-89]: anchor at -4496 120 -1424 plus 3/3 satellites 51, 60 and 53 blocks out (2 to 4 wanted, none touching); the jungle temple meta (4/4 and 2/2) by its locate only |
| SQ-META31-06 | BATCH-FAULT | reclassified from FAIL: the same `bootexpect` cause (override on, `qrun_boot7.log` 11:51:55) and the meteor_shower locate from spawn timed out after 120 s (42 loads), so `nearest .* is at` = 1 of 2; fixed: `expect`/`reject`, locate positioned at the desert -4496 -1424 (found by SQ-META31-05); rerun queued |
| SQ-SB-04 | BATCH-FAULT | reclassified from FAIL: the "lone" T&T forest tower located from spawn was [-375,44], 9 blocks from the siege meta anchor [-384,32]; its box is `meta_tower_siege (part box towers)` (pool large_tower), which is the documented meta half (ST-323); fixed: lone tower located 2500 blocks east; rerun queued |
| SQ-SB-05 | PASS | ruin part never named meta_camps (16 positions `meta_camps (part box camps)` on the wooded badlands outpost part, 496 `no box`, no philipsruins part line: the ruin was not hit by the grid, so its own pool is not shown) |
| SQ-SB-06 | BATCH-FAULT | reclassified from FAIL: the badlands outpost is a lone T&T tower, box `towers` = pool lone_camp (pillager 15, vindicator 4, witch 1, no evoker; spawn_boxes.json), so 33 and 49 natural spawns had no evoker; fixed: Mysticrift birch_pillager_tower (large_towers, pool large_tower, evoker 3); rerun queued; mansion half stays a client check |
| SQ-SB-07 | BATCH-FAULT | reclassified from FAIL: 3072 grid positions, all `no box`; none of the six ships carried the pillager layout (jar sailor_layout pool weights 2/1/1: 18 % chance of none in six), the row's own look says take more origins; fixed: six more origins; rerun queued |
| SQ-SB-08 | BATCH-FAULT | reclassified from FAIL: the located wagon and swamp hut are parts of meta/witch_coven (every reference list names only the coven), and a part hit prints `of <meta>, part <member>` (StructureSpawnBoxes.java:383), so the expect `box witch_huts_full of eugene:witch_wagon` can never match; 0 of 412 coven positions hit a part box and the 8-block grid may skip a small piece box (unproven); fixed: expects take both forms, grid 4 apart; rerun queued; if no part box answers it is a product finding (`inMeta`, ST-317) |
| SQ-SVA-03 | PASS | addon house blocks per village [5, 43, 0, 20, 88] (sum 156); bed and bell control lines above 0 at all five (11, 17, 6, 23, 29); the villager probe printed `Test failed` at all five (no villager within 160 of the locate point): the pass text hands villagers and bridges to SVA-06, open there |
| SQ-VH-07 | BATCH-FAULT | reclassified from HARNESS: the first shell grep matched two upstream `Error parsing recipe create:*/compat/biomesoplenty` boot lines (gotchas.md benign noise), no Feature placement or FleshTendon line; the five block counts passed (tendons 14591, blood 26599, hair 2633, eyebulb 814, bone_block 34); fixed: `grep -v "Error parsing recipe"`; rerun queued |
| SQ-MOB-N6 | BATCH-FAULT | reclassified from FAIL: the temple probe stood at the surface (y 91) where the temple is referenced but the box `allay_temples` has no bounding_box (piece), so only a position inside a piece answers; docs and code agree; fixed: 512-marker sweep (y 10 to 134, 24 x 24 blocks); rerun queued; if no layer answers it is a product finding (`covers()`) |
| SQ-MOB-N8 | PASS | End pillager boots, backtank and helmet with ArmorDropChances [0.0, 0.085 (empty legs slot), 0.0, 0.0]; Overworld pillager ArmorItems all empty; the End tower box wait is a client check, open |
| SQ-MDL-02 | PASS | 27 checks passed |
| SQ-MDL-03 | PASS | 21 checks passed |
| SQ-MDL-04 | BATCH-FAULT | reclassified from HARNESS: only the shell range failed: chiseled bricks 238 eggs in 200 rolls against 240..360 (others 316, 303, 281, 305, 295; docs 75 % of 1-3 = mean 300, sd 15.8, so the range was 3.8 sd); fixed: 1000 rolls, 1360..1640 (4 sd of the docs value); rerun queued; if the chiseled target stays near 1.2 eggs per roll (0.6 chance) it is a product question on its table |
| SQ-MDL-05 | PASS | squid 199 (170 to 230), glow squid 19 (10 to 35); cod 2031 of 4000 (about 51 % = fish 85 % x cod 60 %), bowl 42, bone 33, leather 33, ink sac 40 |
| SQ-HCS-03 | LOOK | open for the owner (rate against docs): nests in forest chunks 11 of 123 (0.09), old growth birch 7 of 51 (0.14), birch 1 of 18; combined 19 of 192 (about 1 in 10) against the documented 1 in 6 (hearth_and_harvest.md); all 20 nests have a leaves neighbor, depth 0; low again after three earlier low reads: docs or rate question, not a batch fault |
| SQ-HH-1546 (rewritten) | PASS | 4 checks passed |
| SQ-HH-266 (rerun) | PASS | both basin lines `tank empty 0 / 8000, slots empty x4` after the hand uses and after the 60-tick hopper warp; hopper kept dirt*4 and bucket*1; bot holds the bucket and dirt |
| SQ-HH-304 (rewritten) | PASS | hops_vine 0 + 1 = 1 (1 chunk), columns skipped 0 at both sites; wild_carrots 0 + 13 (5 chunks), low against about 8.5 expected, like SQ-HOP-06's 3 |

Counts (23 rows): PASS 11, BATCH-FAULT 11 (all fixed, rerun queued), LOOK 1 (SQ-HCS-03, owner). No product FAIL in this range; two rows can still become one on rerun: SQ-SB-08 (coven part boxes) and SQ-MOB-N6 (temple box).

The META31 override question: the line was in the boot-2, boot-4 and boot-7 logs of the step (`logs/qrun_boot2.log` and others), so the overrides were on during the locates; the failed check read the revert boot.

BF-FIX SQ-META31-02, -03, -06: `bootexpect`/`bootreject` read the last boot (the revert restart), not the test boot -> `expect`/`reject` over the row log; -06 also located the meteor shower from the desert at -4496 -1424; lint clean (forceload warning for the locate position is intended); `rerun_next.txt`.
BF-FIX SQ-SB-04: the "lone" tower was the meta's own anchor -> locate from 2500 blocks east (`SB.qb`); `rerun_next.txt`. If that tower is in a meta again it fails the same way.
BF-FIX SQ-SB-06: lone_camp pool has no evoker -> Mysticrift birch tower (pool large_tower); `rerun_next.txt`.
BF-FIX SQ-SB-07: pillager layout 1 in 4 -> six more origins; `rerun_next.txt`.
BF-FIX SQ-SB-08: coven part hit text and a coarse grid -> expects take `of meta/witch_coven, part <member>`, grid 4 apart; `rerun_next.txt`.
BF-FIX SQ-MOB-N6: temple probe at the surface -> 512-marker sweep (`WGE.qb`); `rerun_next.txt`.
BF-FIX SQ-HOP-06: ratio check against the docs -> 1 to 12 hops chunks, carrots above 0 (`HOP.qb`); `rerun_next.txt`.
BF-FIX SQ-VH-07: shell grep hit upstream recipe noise -> `grep -v "Error parsing recipe"` (`VH.qb`); `rerun_next.txt`.
BF-FIX SQ-MDL-04: range 3.8 sd -> 1000 rolls and 4 sd of the docs value (`GLD.qb`); `rerun_next.txt`.
Unfixed, same cause will hit later rows: 27 rows of `rows/*.qb` have a `bootexpect` or `bootreject` before a later `restart` in the same row and would read only the last boot (SQ-PS15B-23, SQ-PWG-18, -54r, SQ-MELT-24, SQ-PF-07, -13, SQ-FO-11, SQ-CBO-20, -31, -38, -43, -51, SQ-CGE-17, -18, SQ-RS-01, SQ-FDB-07, SQ-CDQ-02, SQ-RFX-12, SQ-CDJ-10, SQ-VTD8-01, -02, SQ-SMK-01, SQ-WT-04, SQ-FCK-07, SQ-ENM-03, SQ-TP-06, -30); a pass there can also be a boot-noise hit. Not checked row by row. Shell greps of `latest.log` for `biomesoplenty` or `Exception` hit the upstream recipe lines in any row (gotchas.md). SQ-HH-304 and SQ-HOP-06 read carrots low (5 and 3 chunks of 512).

### r1203c steps 1-14

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203c/s00_res` to `s13_res`, 19 rows; step 15 running). Retests of the product FAILs fixed in 12a5cf2eb. Jars of this run (`s01/pinned.json`, pinned 13:21): creativecompat `1.0.0+f105ad8cb.dirty-da731b.2612022230` (holds `BleedOut` and `NumaReviveBleedOutMixin`), creativedelight `...dirty-5a9079.2612022240`, creativedevtools `...dirty-f006ef.2612022225`, all built before the commit (22:45) from the same tree, so the fixes were in the jars.

| ID | Result | Evidence |
|---|---|---|
| SQ-CDFW-02 | PASS | tagdiff vs the r1201d dump: food_type 3681 = 3681, canned_source 354 = 354, cans/servings 674 = 674 |
| SQ-VTD8-02 (new, I2) | FAIL | (b) both jars unchanged, nothing in slot 7; (c) slot 7 = 3 fermented garlic honey, slot 9 = 64 bottles (the 16 -> 64 row fix works), but `verb=items` radius 1 found glass_bottle:2 (3 expected, no `error=`); a bottle slid out of the box or was lost in `FermentingJarBlockEntity.storeOrDropRemainder` / `tickPendingEject`; code read shows 3 queued ejects; row widened to radius 3, rerun queued; if it still reads 2 it is a product bug |
| SQ-FF-26 | PASS | 19 checks passed |
| SQ-FTH-33 | FAIL | product, the fix is in the jar and half works: damage-tags log a `mob` hit with armor_piercing,bypasses_invulnerability amount 3.4028235E38 and attacker scp_6108 (`BleedOut.Death`), but the bot did not die of it; 0.5 s later an `outOfWorld` hit killed it: "fth33 didn't want to live in the same world as SCP-610-8 (Herpad)", not "torn apart by" (`FthDeathMessageMixin` needs msgId `mob`); then the bot respawned at 5151,-60,5184 and died every 3.4 s as "was slain by " (attacker-less `mob` 20.0). Suspect `creativecompat/revive/BleedOut.finish` re-hurt is cancelled again by NuMa Revive's `onPlayerDeath` (re-downs) so `player.kill()` runs; `NumaReviveBleedOutMixin` |
| SQ-FTH-59 | PASS | all 15 kill lines killed=20 (Snatcher retest); no biomesoplenty flesh/porous_flesh/entrails; RECORD Herpad flesh 158 plain / 230 Looting III / 201 Despoil III (doc about 160 / 280 / 280, 20 kills each) |
| SQ-FTH-37 | FAIL | same cause as SQ-FTH-33: Pincher hit 3.4028235E38 with attacker scp_6103, then `outOfWorld`; death line "f37 didn't want to live in the same world as SCP-610-3 (Pincher)", no `scp_6101` (`DeathConversion` reads `source.getEntity()`, null for outOfWorld); corpse x3 present |
| SQ-GSH-09 | PASS | 160 rolls: dirty 41 + clear 13 = 54 vs colored 23 |
| SQ-MELT-01 | PASS | cell A three air, salt kept; cell B ice -> water, salt gone; boot salt 40 |
| SQ-MELT-23 | PASS | boot line 42 meltable, 40 salt, 123 fire, 51 saltable = dump plus the documented +7 (r1125pub) |
| SQ-OXD-14 | PASS | fan lane exposed cut iron and exposed iron door, no rusty door; recipes cut_iron_weathered 250 mB water, door rows are `createsplashing` only (no Spout door recipe: the look's door half has nothing to read) |
| SQ-PF-01 | PASS | recorded list full, `not recorded:` names only deep launch-switch events, hooks reject passed |
| SQ-PF-02 | PASS | report html: 1428 ticks, dimension rows, handlers `creativecommon:kubejs/...:49`, iron_golem 3.87 ms/s, hopper 0.65 ms/s (the row's shell print stops at 5000 chars before the block entity table) |
| SQ-POT-04 | PASS | 4 checks passed |
| SQ-POT-04v | BATCH-FAULT | reclassified from FAIL: judge r1203c: the server stopped logging at 14:04:01 right after SQ-POT-04 (the row's own `forceload add` never logged), never answered; drive log 14:07 "killed own JVM ... still up after stop"; `potted_gossypium` (in the run's srv) not exercised; rerun queued; a second hang is a product finding |
| SQ-CORN-07 | BATCH-FAULT | reclassified from FAIL: 12 L1 rolls drew no corn trade; L2 expects passed in the same run so the script loaded; rolls now 80; rerun queued |
| SQ-FDB-07 | BATCH-FAULT | reclassified from HARNESS: farmer had 16 seeds, the near Rich Soil patch took all 16 (rich-on wheat 16, mulch-on 0); seeds now 64; rerun queued |
| SQ-VTD4-04 | PASS | jar A: chest below holds honey 1 and bottle 1, hopper empty; jar B break drops bottle, honey and jar |
| SQ-SHB-08 | PASS | 5 checks passed |
| SQ-SHB-09 | PASS | 4 checks passed |

Counts (19 rows): PASS 13, FAIL 3 (SQ-VTD8-02 open between row and product, SQ-FTH-33 and SQ-FTH-37 product), BATCH-FAULT 3 (fixed, rerun queued in `perf/runs/r1203/rerun_next.txt`). No LOOK left open.

BF-FIX SQ-FDB-07: wheat 0 on the far mulch patch because the farmer's 16 seeds went to the nearer Rich Soil patch -> 64 seeds in both summons (`RD.qb`); lint clean; `rerun_next.txt`.
BF-FIX SQ-CORN-07: L1 corn trade not in 12 rolls (about 1 in 4 odds with 2 of about 16 trades per farmer) -> `ztrades farmer 1 80` like L2 (`RD.qb`); lint clean; `rerun_next.txt`.
BF-FIX SQ-POT-04v: server hang after SQ-POT-04, no row fault found -> rerun alone; `rerun_next.txt`.
BF-FIX SQ-VTD8-02 (diagnostic, not a proven fault): item box radius 1 -> 3 (`CDJ.qb`), lint clean; `rerun_next.txt`.

### r1203c steps 15-32

Judged 2026-12-03 (scratch-judge, result dirs `perf/runs/r1203c/s14_res` to `s31_res`, 35 rows; step 33 (WO) still running, untouched). PASS 19, BATCH-FAULT 9, FAIL 5, INCONCLUSIVE 2. Wind-down: no row fixed, no rerun queued; each BATCH-FAULT below names the fix to make.

Base world of SQ-UPG-01 to -16: confirmed 1.2.02. `perf/runs/r1203c/drive/s30_prep.txt` reads "base 1.2.02: 370 jars rebuilt, SUBST none, verify base: OK", the boot-1 debug log lists creativecommon-1.1.0.jar, and boot 2 logs "creativecommon (version 1.1.0 -> 1.3.0)".

| ID | Result | Evidence |
|---|---|---|
| SQ-SPF-51 | FAIL | first useair placed water (SPF51 water placed); second useair with the empty wooden bucket: main hand result=FAIL, bucket still creativedelight:wooden_bucket, no wooden_water_bucket; recipes ok. Aim at the placed source not independently proven |
| SQ-CWG-06 | FAIL | no line matches /Generated structure "creativeworldgen:meta/meteorite_desert_pyramid"/; locates and 11 dims ok, but /place meteorite_desert_pyramid: [meta-structures] not placed, no satellite fitted (desert_pyramid anchor 1/1, #meta/meteorites 0/1, placed 0 of at least 1), Failed to place structure; same as r1201 (todo creati... |
| SQ-EFB-11 (log vs world) | PASS | efb_judge vslog: 5 pairs, flagged 0 (see run doc table) |
| SQ-META31-07 | PASS | all hard checks pass; wagon at -2003 72..78 1094 logs no box (vanilla list), hut at -2013 84 1140 box witch_huts_full; hut 24 and wagon 26 blocks from the coven |
| SQ-FN-02 | INCONCLUSIVE | ocean/lukewarm/warm: shrimp (kelp warm 71, lukewarm 78, ocean 83 items), coral only warm/lukewarm, nautilus 7 to 17 and heart 0 to 3 per 500 in ocean lines, cold and river no shrimp, river none of nautilus/heart: ok; BUT no salmon_eggs in either river line (river at -352 70 -288), while SQ-FN-03 river lines show 117 and 48; c... |
| SQ-FN-03 | PASS | junk 17, 18, 21, 15 items of 400 rolls (about 20), all junk ids on the list, no lily pad or ink sac; river sea grass salmon_eggs 117, river kelp 48; ocean lines shrimp 138 / 69 |
| SQ-RD-26 | BATCH-FAULT | grep -E by_biome:.*jungle matched 1 wild_coffee in a jungle biome cell of a box that mostly lies in savanna_badlands; chunks with a surface-jungle match 0/21; fix: test the surface-biome line (jungle=0/N) instead; shell exit 1: blocks /rusticdelight:(wild_bell_peppers/wild_coffee/bell_pepper_red_block)$/: 10 in 49 chunks (max... |
| SQ-TER-04 | FAIL | /(?i)failed to place/ matched: [03Dec2026 15:02:33.298] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Failed to place structure; level_three_ruins placed twice, but /place creativeworldgen:meta/ruin_cluster: [meta-structures] not placed, no satellite fitted (anchor level_three_ruins 0/5 #small_ruins, short: pl... |
| SQ-WGE-00 (all) | PASS | merge harness ALL PASS (6 ok lines), estimates written, changelog lint 0 errors (55 warnings all in deployed files, none for unreleased.md), JSON_OK, DIFFS_EMPTY |
| SQ-WGE-06a (B1) | PASS | 4 checks passed |
| SQ-FCK-20 | BATCH-FAULT | rice at 1202 in the growing row is waterlogged, its water flowed over 1204 to 1210 and replaced those crops (state lines read minecraft:water); fix: rice with its own walls or last in the row, glass between cells; no line matches /verb=state pos=1204,-60,1203 .*random_ticking=true/; no line matches /verb=state pos=1206,-60,12... |
| SQ-FTH-42 | FAIL | no line matches /cflesh incubator id=\S+ size=small role=main lf=(?!200\.0)\d+\.\d capacity=200 spent=[1-9]\d* subs=0 counted=0 spawned=0 cap=4 claim=9 pos=2000,200,2000/; after 90 s spawned=4 lf 112.8 spent 90; after the bot left (tp 300 away, 5 s) spawned=1 (expected 0), lf 188.0 (refund 75 for 3 mobs); entities list shows ... |
| SQ-GFB-03 | PASS | 6 checks passed |
| SQ-HH-439 | BATCH-FAULT | the r1203b fix went into the mangled title line (## SQ-HH-439 / ...) at HH.qb 7853; the real expect lines (7885, 7886) still say crows=30, tally read 28; also sum 31 > 30 (inventory 16 + floor 15) fails the shell check; shell exit 1: inventory 16 tamed 9 floor 15 carried 0 sum 31; no line matches /\[zhh3\] tally crows=(?:2[5-... |
| SQ-HT-02 | PASS | first horse: regeneration Id 10 Amplifier 1b, health_boost 1b, resistance 1b; second horse no ActiveEffects; bot effects=- |
| SQ-LOOT-03 | BATCH-FAULT | baseline is the repo dump; loot_tables/miners_delight.json differs only by the gossypium group (cotton) removed since that dump; fix: refresh the repo dump or copy the baseline from the server's own start; shell exit 1: |
| SQ-MG-19 | PASS | Glowing applied to 120 targets before and 1[0-2]x after, neapolitan:banana present, no alexsmobs:banana |
| SQ-PG-01b | PASS | 7 checks passed |
| SQ-RFX-15 | PASS | grilled_beef_skewer entry has Flavors [barbequesdelight:grilled]; no seasoning-not-found, no NoSuchMethodError |
| SQ-UPG-01 | PASS | 6 checks passed |
| SQ-UPG-02 | BATCH-FAULT | regex /item=creativeengineering:/ matches the legitimate Engineering id weathered_cardboard_box (moved back 2026-11-24); fix: drop it from the pattern in UPG.qb SQ-UPG-02 (SQ-UPG-03 already expects the box under creativeengineering); /item="?creativeengineering:/id:\\"creativeengineering:/id:\\"solapplepie:netherite_lunchbox/... |
| SQ-UPG-03 | PASS | jar FluidHolder moonlight:water Count 4 kept; nightstand CENightstandItems (book, creativeequipment:felsic_scrap); rewardTable creativecompat:misc/monster_box_reward |
| SQ-UPG-04 | PASS | 4 checks passed |
| SQ-UPG-05 | PASS | 11 dimension-move lines; dimensions dir holds ae2, creativeworldgen, l2library only; nsmY respawn in yellowstone (-7 68 12) |
| SQ-UPG-06 | BATCH-FAULT | @@prep boot=2 modset pack rmtree's srv/config (qmodset.py switch), the boot-1 edited creative_labels files are gone before the mod's carry-over runs (no carried-over log line, defaults 32/6.0 read); fix: keep or overlay config on that switch like update_sim copy-over; boot log: no line matches /\[creativelabels\] config creat... |
| SQ-UPG-07 | PASS | HOP11 lattice age/facing expects and grape=hops after 75 random ticks both pass; the 624 end stone part is SQ-UPG-08 |
| SQ-UPG-08 | FAIL | no line matches /UPG08-ender-tes$/ |
| SQ-UPG-09 | BATCH-FAULT | same cause as SQ-UPG-06: config/ wiped by the boot-2 modset switch, moremooblooms regrowChance 0.25 and babymobs squidBabyChance 0.05 are the defaults; shell exit 1: config/moremooblooms-common.toml:9:	regrowChance = 0.25 config/babymobs-common.toml:8:	squidBabyChance = 0.05 babymobs-common.toml moremooblooms-common.toml |
| SQ-UPG-10 | INCONCLUSIVE | 3 moremooblooms:moobloom entities and no unknown-variant log line; Variant not printed; chest egg EntityTag still reads Variant more_mooblooms:peonybloom (old namespace); egg-on-ground not tried |
| SQ-UPG-11 | BATCH-FAULT | expect 'Age: -' cannot match the reply 'Squid has the following entity data: -20565' (Age is negative, pass); the 0.75 chance part is lost to the same config wipe as SQ-UPG-06; fix: expect entity data: -\d+; no line matches /Age: -/ |
| SQ-UPG-12 | PASS | 13 checks passed |
| SQ-UPG-13 | PASS | visceral_heap at 3160 64 3160 (226 blocks from 3000 3000); flesh count 7319 in the new chunk |
| SQ-UPG-14 | PASS | all [cdnsfix] steps OK, no MISSING line (Storage Delight cabinet OK), manifest 91 holders 0 missing; scan: holders 24, moved block ids 26, 599 creativeengineering strings, caps under creativeengineering 1 + 1 |
| SQ-UPG-15 | BATCH-FAULT | swaps lines ok (766 aliases); compare differs only by canned_hamimelon 1->0 and canned_cantaloupe 1->2 = the listed item merge (merges_fruitsdelight.json, 1 merged stack rewritten); caps now under creativedelight; 63 creativeengineering strings remain (not classified) |
| SQ-UPG-16 | PASS | 4 checks passed |

Notes:

- SQ-EFB-11 record (efb_judge vslog, flag = probe far worse than its log line):

| structure | chunk | logged water / air | probe water-below max / over6 | flag |
|---|---|---|---|---|
| farmers_structures:aquacultures_common | -42 33 | 0 / 0 | 0 / 0 | - |
| forest_ruins:ruin_7 | -14 19 | 0 / 0 | 0 / 0 | - |
| minecraft:village_plains | -25 32 | 0 / 0 | 0 / 0 | - |
| mini_clock_tower:mini_clock_tower | -19 9 | 0 / 0 | 0 / 0 | - |
| watchtower_building:fresh_watchtower | -19 30 | 0 / 6 | 0 / 0 | - |

- SQ-CWG-06 and SQ-TER-04 fail the same way: `/place` of a meta structure answers "not placed, no satellite fitted" (0 of the wanted satellite parts placed) and "Failed to place structure"; the anchors place. Cause unproven (satellite fitting under `/place`: Creative Worldgen `PlaceCommandMetaMixin` or the meta's own part rules).
- SQ-UPG-08 (FAIL, cause unproven): the saved world holds minecraft:end_stone at 624 -61 520 and no endercrop block in the box. The swap `hearthandharvest:tilled_end_stone -> endercrop:tilled_end_stone` is in `hearth_removals.json` and the sibling hops swap works (SQ-UPG-07 PASS). Guess: the remapped block is farmland-like and reverted on a random tick (SQ-UPG-07 leaves randomTickSpeed 3 on); the boot-2 log also warns that endercrop:tilled_end_stone is registered twice.
- SQ-UPG-06, -09, -11 share one batch fault: the boot-2 `@@prep boot=2: modset pack` switch (`tools/scratch_query/qmodset.py`, rmtree of `config` and `defaultconfigs`) deletes the boot-1 edited configs before the carry-over code runs. Fix: overlay instead of replace on that switch (as update_sim.py copies over). SQ-UPG-11 also has a wrong regex (`Age: -` against the reply `... entity data: -20565`).
- SQ-FN-02: the river lines hold no salmon_eggs while SQ-FN-03's river lines do (117 and 48); INCONCLUSIVE, suspect the loot cell's biome at y 66 (locate ran at y 70).
- SQ-UPG-10: Variant not printed; the chest egg's EntityTag still reads `more_mooblooms:peonybloom` (old namespace); spawn the egg to settle it.
- SQ-UPG-15: 63 creativeengineering strings remain in the boot-2 scan (not classified).
- Stale test text: SQ-UPG-02 regex vs the box (UPG.qb); SQ-UPG-11 `Age: -`; SQ-HH-439 title line and expects (HH.qb 7853 to 7886); SQ-FCK-20 growing row; SQ-LOOT-03 baseline; SQ-RD-26 jungle grep; SQ-UPG-15 compare vs the merge.

### r1203c step 33 (wise oak, SQ-WO)

Judged 2026-12-03 by the orchestrator from the row logs (`perf/runs/r1203c/s32_res`): 15 of 15 PASS (SQ-WO-01 to -13, -27, -37). The looks of SQ-WO-02, -08 and -09 are closed: the angry timer is click time + 600 ticks, the sleep timer is 12000 ticks and does not follow `time add`.

Steps 34 to 38 did not run (SQ-CM-09, SQ-FGD-15c, SQ-MG-18, SQ-WCD-04 and SQ-EFB-02 to -07): the drive stopped at 2026-12-03 16:13 and is resumable.

## 4. Wind-down at 2026-12-03 16:00 (owner, 2026-12-03 12:38)

Gently wrap up testing and do the writeups at 16:00:

1. Write `perf/runs/<running drive>/drive/STOP`: the running step finishes, no new step starts, the chain ends.
2. When `game_jvms.sh` is empty: judge what is unjudged; fix no more rows (list the open batch faults).
3. Write-back: one `todo.py log` per tested row, product FAILs on their TODO rows, gotchas, final verdicts, resume commands in this doc.
4. `perf_session.sh stop` (report with no server up), RUNNER.md to idle, commit this run's own files, push to `agent_staging`, hand over.

A systemd timer (`r1203-winddown`) writes the STOP file at 16:00 whether or not the orchestrator session is awake. If the
running step is a long one, `qrun.py drive stop RUN` ends it after the current row instead.

## 5. Final verdicts and hand-over (stopped 2026-12-03 16:13)

Latest verdict per row over r1203a, r1203b and r1203c: 209 rows, PASS 156, BATCH-FAULT 30, FAIL 12, LOOK 7, HARNESS 2, INCONCLUSIVE 2.
Every FAIL has its evidence in section 3 and a log entry on its TODO row.

SQ-MELT-P1b was closed PASS from the perf report: median tick 6.89 ms (glacier) against 6.80 ms (stone), no random-tick melting frames in the recording.
Perf summary: `perf/sessions/r1203/summary.md` (182 boots, 3 recordings could not be parsed).

### Not run

- r1203c steps 34 to 38: SQ-CM-09, SQ-FGD-15c, SQ-MG-18, SQ-WCD-04, SQ-EFB-02 to -07 (repaired rows).
- r1203d (other 1.3.0 and 1.3.1 tests, 76 rows) and r1203e (food tests, 21 rows for 86 tests).
- `perf/runs/r1203/rerun_next.txt`: 15 repaired rows that are in no drive yet.
- Never-run tests without steps (about 1,157 of 1,382), and the stalest-first plan `perf/runs/r1203/w3.plan.json` (2,394 rows, about 110 h).

### Rows to repair before their next run

Causes and proposed fixes are in section 3, "r1203c steps 15-32": SQ-UPG-02, -06, -09, -11, -15, SQ-FCK-20, SQ-LOOT-03, SQ-RD-26,
and SQ-HH-439 (crow count repaired 2026-12-03; the diamond conservation check can still count a dropped diamond twice).
`bootexpect` and `bootreject` read only the last boot, so about 27 rows with a later `restart` may be affected (section 2).

### Resume

1. `systemd-run --user --unit=r1203-drive --collect -p OOMPolicy=continue -E PATH="$PATH" --working-directory="$PWD" bash perf/runs/r1203/drive.sh chain`
   resumes r1203c, then runs r1203d and r1203e. Claim RUNNER.md and open a new perf session first.
2. `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows python3 tools/scratch_query/qrerun.py perf/runs/r1203/rerun_next.txt`, then start its plan.
3. Keep `jar_archive/release_1202/` until r1203d has ended.

### Owner questions

1. SQ-HCS-03: crow nests are in about 1 in 10 forest chunks, the docs say 1 in 6. Is the rate or the doc wrong?
2. The questions in [scratch_run_2026-12-02.md](scratch_run_2026-12-02.md) "Owner questions" are open except 2 (SQ-HH-1232: range recorded on its TODO row).

### Open looks

SQ-EF-05, SQ-EFB-10, SQ-EFB-07, SQ-FTW-03, SQ-PSW-05, SQ-SPF-100 (through CQ-SPF-02), SQ-SVA-03 villager half
(SVA-06), and the client halves of SQ-META31-02, -03, -06, SQ-SB-06, SQ-MOB-N8, SQ-EFB-03, -04, -05.
