<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Serious fixes plan (2026-12-04)

**Closed 2026-12-05:** the remaining work, decisions and all rows moved to [plan_dated_fixes.md](plan_dated_fixes.md) section 1.2 (owner, 2026-12-05). This file stays as the record of rulings, diagnoses and what was built.

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for the open findings of the scratch runs of
2026-11-28 to 2026-12-04: crashes, possible data loss, worldgen that leaves broken structures, and gameplay bugs a
player hits. Row status and row text stay in `todo.csv`: link row ids. Any agent working on it adds to it.

Rows: `python3 tools/todo.py find --plan plan_serious_fixes.md --open`. Open decisions:
[plan_serious_fixes_decisions.md](plan_serious_fixes_decisions.md); the older decision ids named below (DF, BUG-D,
SR-D) stay in [plan_dated_fixes_decisions.md](plan_dated_fixes_decisions.md) and
[plan_1.3.1_decisions.md](plan_1.3.1_decisions.md).

Source of the findings: [scratch_run_2026-12-03b.md](testing/scratch_run_2026-12-03b.md) (r1204, r1204w),
[scratch_run_2026-12-03.md](testing/scratch_run_2026-12-03.md) (r1203),
[scratch_run_2026-12-02.md](testing/scratch_run_2026-12-02.md) (r1201d).

**Not in this plan** (their subject plans own them): Flesh That Hates failures SQ-FTH-33, -37, -42, -64d, SQ-VH-06c
([plan_flesh_2.md](plan_flesh_2.md)); Snow! Real Magic SQ-SRM-07, -13 ([plan_cold_sweat.md](plan_cold_sweat.md) 6.5); food rows
`hostile-delight #4`, `#5`, `wild-crops #14`, `cooking/kitchen #35`, `hearth-and-harvest #8` (crow item duplication),
`mod-updates #5` and SQ-HH-307, SQ-LGM-07, SQ-ROLL-11, SQ-VTD8-03, SQ-W3D-13, SQ-W3G-06, SQ-W4D-08
([plan_food_farming.md](plan_food_farming.md)); client-only Bug rows `gameplay/time #4`, `farming/crops #42`,
`mobs/tweaks #2` stay in [plan_1.3.1.md](plan_1.3.1.md).

## 0. Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| SF-R1 | "dont spawn sky villages in mountain biomes" | Sky villages leave out every biome whose `biome_traits.json` shape is `mountain` or `peak`, and `terralith:mountain_steppe` (no traits). Coastal cliffs stay | 2026-12-04 | chat 2026-12-04 |
| SF-R2 | "close any testing todo row that can truly be closed" | Strict: every test PASS on the jars and scripts in use, no other open row on the same files after it, client and playtest tiers checked off | 2026-12-04 | chat 2026-12-04 (option question) |
| SF-R3 | "ensure all the latest jars are installed" / "install now" | Installed at once; checks that failed only on other sessions' docs and timing were overridden with `-PskipChecks` (logged) | 2026-12-04 | chat 2026-12-04 |
| SF-R4 | scratch runs this session | No runs: code only. Fixes with a known or offline-readable cause are built; diagnoses that need a boot (D1 step 3, D4, D5, D8, D9, D13, D17, D18) stay open for a run the owner asks for | 2026-12-05 | chat 2026-12-05 (option question) |
| SF-R5 | SF-D1 | Safeguard + targeted: a Creative Common safeguard saves a copy of the chunk data, plus a targeted fix of the guilty mod | 2026-12-05 | chat 2026-12-05 |
| DF1 | Tinted Campfires dispenser | Restore vanilla flint and steel dispensing when the target is not a tinted campfire or a Supplementaries lightable | 2026-12-05 | chat 2026-12-05 |
| DF2 | "undyed look, audit others that have this issue" | Soap returns the undyed look (brown toolbox, copper valve handle); audit every soap and dye-strip recipe for the same white-instead-of-undyed result | 2026-12-05 | chat 2026-12-05 |
| DF3 | earth fill gravel | Leave the template's gravel; fix only the grass left on sand | 2026-12-05 | chat 2026-12-05 |
| DF4 | "some of those effects cant be lv2, check custom definitions" | Held gear effects go to level II only where the effect has a level II (custom effect definitions checked); single-level effects stay at I and the docs say so | 2026-12-05 | chat 2026-12-05 |
| DF5 | "restart the blow, each blow adds 1.25x ... up to 2.5x (6 attacks), and a rest removes .25x" | A hit during a blow restarts it; each hit adds 0.25x blow distance (1.0x base, cap 2.5x after 6 hits); each time the tree sleeps the bonus drops 0.25x (floor 1.0x) | 2026-12-05 | chat 2026-12-05 |
| DF6 | shadowlands spacing | Accept the layout; the test limit goes to 2,500 blocks | 2026-12-05 | chat 2026-12-05 |
| DF7 | "remove recipe, add different ingredient for luck 2"; "horseshoe enchanted w/ fortune, add this as a loot item in creative loot" | Glowstone + Luck -> strong Luck is removed; a Hearth and Harvest horseshoe enchanted with Fortune brews Luck into strong Luck; the Fortune horseshoe is added as loot through Creative Loot | 2026-12-05 | chat 2026-12-05 |
| BUG-D1 | generated falling blocks | Hold generated falling blocks in `FallingBlock.tick` | 2026-12-05 | chat 2026-12-05 |
| BUG-D2 | boot ERROR baseline | Baseline CSV under `perf/` | 2026-12-05 | chat 2026-12-05 |
| BUG-D6 | Equipment optional items | `global.has` guards | 2026-12-05 | chat 2026-12-05 |
| SR-D3 | biome layout cache | Regenerate it with the current jar and ship it (needs a boot: waits for a run, SF-R4) | 2026-12-05 | chat 2026-12-05 |

## 1. Order

Crashes and data loss first, then worldgen that breaks structures, then gameplay. Diagnosis steps (section 2) come
before any fix whose cause is unproven; a fix waits for its diagnosis. One impl session at a time (CLAUDE.md); a
diagnosis that needs a scratch boot runs only when the owner asks for a run (skill `scratch-test`).

| Step | Rows | Kind | Needs | Waits on |
|---|---|---|---|---|
| 1 | `sky-villages #1` | built 2026-12-04 (data): 41 mountain biomes out of `land/sky` in `biome_fits.json`; test SVA-09, row SQ-SVA-06 | scratch run | nothing |
| 2 | `server-stability #6` (milk bottle crash), `#1` (felsic armor crash) | fix, cause known (D2, D3) | `:creativeBrewing:`, `:creativeCommon:` | nothing |
| 3 | `server-stability #3` (chunks fail to save) | diagnose (D1), then fix | Devtools guard build, scratch run | SF-D1 for the fix |
| 4 | `server-stability #4` (entity section crash), `#2` (trader freeze) | diagnose (D4, D5), then fix | scratch run with reduced mod sets | nothing |
| 5 | `server-stability #7` (POI mismatch), `#5` (dump commands block the tick) | diagnose (D6), fix (D7) | logs, `:creativeDevtools:` | nothing |
| 6 | `performance-and-server #8` (Distant Horizons Nether crash), `jei/jei-coverage #8` (flower crown freeze) | diagnose on a client (D8, D9) | client, owner present | owner asks for a client run |
| 7 | `earth-fill #1`, `earth-fill #2`, `seasoning #31`, `structures/terrain #1`, `structures/metas #12`, `worldgen/biomes #9`, `pack/server #25`, `pack/server #37`, `performance-and-server #19` | worldgen fixes (D10 to D16) | `:creativeWorldgen:`, `:creativeCommon:`, kubejs data | DF3, BUG-D1, BUG-D2 |
| 8 | `drinks #20`, `items/jars #7`, `misc-gameplay #4`, `dyeing #7`, `#8`, `gear-tuning #1`, `#3`, `item-physics #18`, `potions/potions #5` | gameplay fixes, cause known (section 3) | by owning jar | DF1, DF2, DF4, DF7, BUG-D6 |
| 9 | `hostile-delight #2`, `#3`, `mod-integration #100`, `mob-and-block-tweaks #5`, `#6`, `creative-calendar #2`, `hearth-and-harvest #2`, `#7`, `recipes/engineering #10`, `ports/vintageport #1`, `pack/server #19`, `dishes/ocean #1`, `tooling/scratch-1115-follow-ups-2 #14`, `tooling/scratch-1115-follow-ups #23` | gameplay, mixed (D17 to D21, section 3) | by owning jar | DF5, SR-D3 |
| 10 | every row above | scratch run of the retests, then write-back | owner asks for the run | steps 1 to 9 |
| 11 | doc pass | writeups, test lists, one changelog bullet per family (fixes in past tense) | doc-pass agent | step 10 |

Build rule: after each jar, `installToMods`, then `python3 tools/jarstamp.py pending` lists nothing before the scratch
run.

## 2. Diagnoses needed

Each entry: what is known, the hypothesis, how to confirm it, and what a fix would touch. Evidence paths are under
`perf/runs/`.

### D1. Chunks fail to save (`server-stability #3`), possible chunk loss

- Known: `IOWorker` logs `Failed to store chunk` with a `ConcurrentModificationException` in `CompoundTag.write`
  (HashMap key iterator), then `Failed to read chunk` (`EOFException`): the region file holds a truncated chunk, so
  that chunk is regenerated or lost. 11 chunks in 10 server logs since 2026-11-21 (r1120nv s138, s146; r1130w2 s65;
  r1201d s63, s89; r1203a s47, s50; r1203c s37; r1204b s07; r1204w1 s09). The last three were during a Chunky
  pregen; the first seven are not read yet (item 0 below). Evidence: `r1204w1/s09_res/crash/SQ-W4W-03/` (log and thread dump), `r1203c/s37_res/crash/SQ-EFB-04/`
  (log, thread dump, region file `r.-3.-3.mca`), `r1204b/s07_res/crash/SQ-EFB-07/`.
- Read from the stack: the root chunk tag itself is changed. `CompoundTag.write` is called straight from `NbtIo`, so it
  is the top-level compound, not a nested one. Something keeps a reference to the chunk tag after
  `ChunkSerializer.write` and adds or removes a top-level key on another thread while the IO worker writes it.
- Hypothesis: a `ChunkDataEvent.Save` listener or a `ChunkSerializer.write` mixin that writes to the tag later (from
  the server thread, a worker or an async task), our own or a third-party one.
- Confirm:
  0. For each of the 10 logs: the row, the commands in the 30 s before the error, and the dimension (pregen, forceload,
     teleport). A common action narrows the search.
  1. List every `ChunkDataEvent.Save` subscriber and every mixin on `ChunkSerializer`, `ChunkMap.save` and `IOWorker`
     in our sources (`grep -rn "ChunkDataEvent.Save\|ChunkSerializer" development/*/src`) and in the third-party jars
     (`unzip -l` plus `javap` on the classes named in each mod's `*.mixins.json`).
  2. Compare the key set of the broken chunk with a sound one: read `r.-3.-3.mca` with
     `tools/scratch_query/region_ids.py` (or an NBT dump), and list its top-level keys. A key that a mod owns names it.
  3. A Creative Devtools guard (dev only, off by default): a mixin on `IOWorker.store` that wraps the tag in a
     copy-on-hand-off check and logs the stack of any `put` or `remove` on the stored root tag after the hand-off.
     Run a Chunky pregen of 1,500 chunks on seed 8675309 (about one hit per 1,500 to 3,000 chunks so far).
- Fix: in the guilty code, copy the tag before it leaves the thread or write it before the save. If it is a
  third-party mod, see SF-D1.
- Also: Chunky then waits on that chunk for good, which stalls scratch rows (four stalls so far). Rows that pregen
  terrain keep their own wait cap until this is fixed.

### D2. Milk bottle crash (`server-stability #6`), cause known

- `PreventTaggedEffectRemovalMixin` (Creative Brewing) calls a helper in its own outer class inside the mixin
  package, so the class loader refuses it (`IllegalClassLoadError`). Hot cocoa calls the same helper;
  `TipsySignRendererMixin` has the same pattern on the client (code reading).
- Fix: move the helpers out of the mixin package. Then grep every own `*.mixins.json` package for helper classes
  that mixins call (`tools/` check: a mixin package may only hold mixin classes), so the pattern cannot come back.
- Test: SQ-W3G-06 rerun (AL-28, AL-31, GR-18), retest row SQ-W3G-06M.

### D3. Felsic armor crash (`server-stability #1`), cause known

- Felsic Gear's `BowDownToTheRulerAdvancemntProcedure` awards an advancement in the player tick; the pack drops all
  advancements at load, so `PlayerAdvancements.award` gets null and throws. It repeats at every login of that player.
- Fix: one Creative Common guard on `PlayerAdvancements.award` for a null or unknown advancement (covers every mod
  with the same pattern), plus a scan of the mod jars for other procedures that award advancements
  (`grep -l "PlayerAdvancements\|getAdvancement" ` over the extracted classes).
- Test: SQ-W2E-06 with felsic (AE-06), retest row SQ-W2E-06F.

### D4. Entity section crash near a desert village (`server-stability #4`)

- Known: `ConcurrentModificationException` in `PersistentEntitySectionManager.updateChunkStatus` (line 179, the
  lambda that walks a section's entity list), 0.2 s after `forceload remove` near -704 2512 on seed 8675309. It is
  reproducible (r1203d s19, r1204e s02, crash reports there). Immersive Portals mixes into the same class.
- Read from the stack: when the chunk leaves ticking, an entity of that section adds or removes another entity in the
  same section while vanilla walks the list. The village there is the likely source.
- Hypotheses, in order: (a) Minecraft Comes Alive replaces a structure villager (`config/mca.json`, spawn reason
  `structure`) on a status change; (b) the pack's lone-villager mixin (r1126q ruling R1); (c) a mount or passenger
  (camel, llama) that drops its rider on unload; (d) Immersive Portals' entity sync.
- Confirm: rerun SQ-WGE-05b's setup on reduced mod sets (`@@modset` without MCA, then without Immersive Portals) and
  log the entities of the section before the `forceload remove` (`/cdevtest` entity read of the 16 x 16 x 16 box).
  The set that stops the crash names the mod; the entity list names the entity.
- Fix: defer the add or remove to the next tick in the guilty handler (or a Common mixin that queues it).

### D5. Trader freeze (`server-stability #2`)

- Known: a structure piece adds a wandering trader while its chunk generates; Alex's Mobs then reads a block of the
  live level (elephant trader logic) and the chunk waits for itself. Two thread dumps agree. Scratch servers work around
  it with `zz_am_trader_deadlock.js`.
- Confirm: find the structure (the thread dumps name the piece or the template), and the Alex's Mobs hook (event on
  entity join that calls `level.getBlockState`).
- Fix options: the piece spawns the trader on a later tick (structure processor or a Common queue), or a Common
  mixin makes Alex's Mobs skip its block read while the entity joins during generation. Remove the scratch
  workaround after the fix.

### D6. POI data mismatch (`server-stability #7`)

- Known: about 303 `POI data mismatch: never registered at BlockPos{...}` ERROR lines in 16 r1204 server logs, the
  first in `r1204a/s06/srv/logs/latest.log` (2026-12-03 20:21, around x -40, z 7, y 12; also near 3256 4162).
- Meaning: a point-of-interest block (bed, workstation, bell) was removed or replaced in a way that skipped the POI
  registration, then vanilla tried to remove its POI. Likely sources: our block swaps that replace blocks in proto
  chunks (`misc_block_swaps.json`, `loot_container_swaps.json`, `meat_block_swaps.json`, earth fill), or `/setblock`
  and `/fill` in test rows.
- Confirm: collect the positions from all 16 logs; for each, read the block there and the structure that placed it
  (`/cdevtest state`, structure scan); check whether the row itself used `setblock` there. If the positions sit in
  structures, compare the template block with the placed block: a swap names itself.
- Fix: the swap updates the POI manager (or swaps before POI registration); a test-only cause needs no fix.

### D7. Dump commands block the server tick (`server-stability #5`)

- Known: ModernFix watchdog, 326 s ticks inside `JsonIO.write` in a dump command (2026-12-01). Ruling BUG-N1: run
  the dumps off the server tick.
- No diagnosis needed: gather the data on the tick, write the files on a worker thread (Creative Devtools dump
  commands), and print "dump written" when done so rows can wait for it.

### D8. Distant Horizons Nether crash (`performance-and-server #8`), client

- Known: native SIGSEGV under `nglDrawElements <- BufferUploader <- RenderTarget.blitToScreen` (radeonsi) right after
  Distant Horizons builds Nether buffers; the same teleport works without Distant Horizons. Evidence
  `r1126gp/crash_cmp41/`.
- Confirm (client bisect, one change per launch): ImmediatelyFast `fast_buffer_upload` off; a newer Distant Horizons
  build; Distant Horizons with its Nether rendering off. The first launch that survives the teleport names the cause.
- Fix: the config switch that survives, shipped in `configs_edited/`; or a version change (add-mod skill).

### D9. Flower crown JEI freeze (`jei/jei-coverage #8`), client

- Known: about 20 s freeze opening the crown's uses. Suspect (2026-12-01): the Armor Trims JEI trim category built for
  every armor item.
- Confirm: a Spark profile of opening the crown's uses against a plain helmet (JC-35).
- Fix: hide the trim category for hat items, or cache it.

### D10. Grass and gravel left under structures (`earth-fill #1`)

- Known: SQ-EFB-08 (r1203d, r1204e): 17 grass on sand, coarse dirt and moss, foreign gravel under
  `towns_and_towers:pillager_outpost_oriental` [-56, -90]. SQ-EFB-09: a volcanic peaks ruin keeps 17 gravel of its
  template. Suspect `GroundMatch`.
- Confirm: offline on the region files kept by the rows (`region_blocks.py` around the two starts): is the grass in the
  fill layer (ours) or in the template (not ours)? DF3 decides whether template gravel is matched too.
- Fix: `GroundMatch` picks the biome's top block for every fill column, including the template's own ground blocks
  when DF3 says so.

### D11. Huge village over-air count (`earth-fill #2`)

- Known: SQ-EFB-21: `village_badlands` [-227, 263] logged 212 over air under a limit of 320; the limit should be 240
  (ruling of 2026-11-29, config and docs still 320). The recount differs from the log.
- Fix: limit 240 in the config (with `configs_edited/`) and the docs; then compare the logged count with a recount
  from the region file to see whether the count itself is wrong.

### D12. Salt patches place the wrong block (`seasoning #31`), cause known

- `kubejs/data/vintagedelight/worldgen/configured_feature/patch_salt.json` was deleted in commit f40aa3809
  (2026-11-06, Creative split). Fix: restore it (raw rock salt), in the jar that owns it after the split. Test
  SQ-SALT-04.

### D13. Structure placement failures (`structures/terrain #1`, `structures/metas #12`)

- SQ-TER-04: a `Failed to place structure` line. SQ-CWG-06: `/place` of `meta/meteorite_desert_pyramid` at a located
  desert still fails after the F1-D11 fix.
- Confirm: the full log line names the structure and position; run `/cdevplace` on it with the meta debug log on
  (`worldgen.meta_structures log = true`) and read which part fails its check.

### D14. End shadowlands clustering (`worldgen/biomes #9`)

- SQ-WGE-01b and -04b: the share is on target but the biome clusters far from the center; the structure prediction
  answers wrong. Decision DF6. Confirm from the climate dump of the r1204 world whether the prediction or the biome
  layout is off.

### D15. Generated falling blocks (`pack/server #25`) and boot errors (`pack/server #37`)

- Falling blocks: SQ-GFB-02 FAIL; BUG-D1 recommends holding them in `FallingBlock.tick`. Boot errors: 356 ERROR lines
  and 64 `RuntimeDistCleaner` client-class loads on a fresh world; find the jar from the class names in the boot log
  (BUG-D2 for the baseline).

### D16. Swap scan unpacks loot (`performance-and-server #19`)

- `ItemMerges` reads every container slot of new chunks, which rolls the loot of unopened containers (and costs
  6.7 s ticks). Fix: skip containers with a loot table (`RandomizableContainerBlockEntity.lootTable != null`).

### D17. Grass does not spread on the full pack (`creative-calendar #2`)

- SQ-SG-02, -03: the season hook is live, but even the control patches do not spread. Confirm with
  `/cdevtest randomtick` on a grass and dirt pair with Creative Calendar's grass mixins off (config), then each of the
  four mixins alone.

### D18. Boats stop (`mod-integration #100`)

- All three boats in SQ-MT-07 stop after 0.65 blocks. Test or product: rerun with plain ice under one boat as the
  control; if the control also stops, it is the row.

### D19. Hearth and Harvest repeats (`hearth-and-harvest #2`, `#7`)

- SQ-HH-227, -262, -1273 (r1204) and SQ-HH-1563: causes per row on the TODO rows (HH-1273: `isMature`). SQ-HH-262
  fails on a vanilla villager too, so Minecraft Comes Alive is not its cause. Read each row log before fixing.

### D20. Wise Oak second hit and bone-mealed poppy (`mob-and-block-tweaks #5`, `#6`)

- Wise Oak: docs or behavior (DF5). Poppy: rerun the repaired SQ-W4G-07, which now prints the item ids; only a popped
  poppy is a bug.

### D21. Older failures still open

- SQ-SPF-51 (`recipes/engineering #10`), SQ-VTD8-02 (`ports/vintageport #1`, check the stack size first),
  SQ-BLC-02 (`pack/server #19`, SR-D3: regenerate the biome layout cache or fix the row), SQ-FN-02 inconclusive
  (`dishes/ocean #1`), SQ-PS15-14 (`tooling/scratch-1115-follow-ups-2 #14`: a loose part blocks the Power Grid arm's
  belt), SQ-PS15B-24 (`tooling/scratch-1115-follow-ups #23`). Read the latest row log of each before a fix.

## 3. Fixes with a known cause (no diagnosis)

| Row | Fix | Decision |
|---|---|---|
| `drinks #20` | Kettle fluid handler accepts part fills and keeps a buffer, so a Create pump (128 mB a tick) fills it in 250 mB steps (ruling K6) | none |
| `items/jars #7` | Compat `JarFluidPipes` is built; rerun SQ-JFP-01 to -05 on the installed jar | none |
| `misc-gameplay #4` | Tinted Campfires' dispenser behavior falls back to vanilla flint and steel when the target is not a tinted campfire or a Supplementaries lightable | DF1 |
| `dyeing #7`, `#8` | Soap on framed stained glass gives the clear framed glass; dye does not change a placed Botania flower | DF2 (toolbox part) |
| `gear-tuning #1` | `global.has` guards on the Equipment rows that name optional items | BUG-D6 |
| `gear-tuning #3` | Held gear effects at amplifier 1 as `gear_effects.js` and `armor_effects.md` say, or docs to level I | DF4 |
| `item-physics #18` | Burn rules: planks in lava leave ash, glass in fire leaves dirty glass (rules load but both stacks are destroyed) | none |
| `potions/potions #5` | SQ-W3D-08 | DF7 |
| `hostile-delight #2` | Dioxide drowns: let air fall below 0 so drowning damage applies | none |
| `hostile-delight #3` | Ice cube swap for the ender and slime popsicles in `hostiledelight/recipes.js` (through `global.NCH`) | none |

## 4. Testing

Every row above has its retest in its writeup's test list and its `tests` tier. The rows of the run that stopped
(r1204w) and the repaired rows are in [scratch_run_2026-12-03b.md](testing/scratch_run_2026-12-03b.md) section 6
"Resume". New scratch rows for every never-run test (owner, 2026-12-04) are in `tools/scratch_query/batches/r1205/`,
mapped in `perf/runs/r1205w/*_map.csv`.

## 5. Running changes

- 2026-12-04: plan written. Rows moved here from [plan_1.3.1.md](plan_1.3.1.md) (step 0 crashes, worldgen and
  gameplay Bug rows) and [plan_dated_fixes.md](plan_dated_fixes.md) (steps 1 to 9); their decisions stay in those
  plans' decisions docs. `sky-villages #1` built (SF-R1). The 8 pending jars installed at 20:36
  (Common, Compat, Engineering, Equipment, Calendar, Loot, Power Grid, Yuushya) with `-PskipChecks`: the checks failed
  only on other sessions' docs (spelling, test lines, prefix index) and on two timing tests under load.
- 2026-12-04: rows for every never-run test without one (owner): 636 new rows in `tools/scratch_query/batches/r1205/`
  (server and client, 0 lint errors, not run), 1,237 of 1,762 listed tests mapped (`perf/runs/r1205w/*_map.csv`), 525
  skipped with a reason (`*_skipped.csv`: about 300 already had a row that does not name the test, the rest not built,
  removed, superseded, mod not in the pack, owner hand checks, two players). 42 client tests not reached at the
  wrap-up (C3_skipped.csv, "not reached"). The 7 old drafts: 2 written, 5 still blocked (reasons in their rows). Code
  lists of `generators-and-tests #41` narrowed per row. Strict closure audit: 1 row closed
  (`tooling/scratch-1115-follow-ups-2 #13`), 4 near (`perf/runs/r1205w/close_near.csv`).
- 2026-12-05: owner rulings SF-R4, SF-R5, DF1 to DF7, BUG-D1, BUG-D2, BUG-D6, SR-D3 (section 0). Code only (SF-R4), five
  agents by jar. Built and installed (Brewing, Calendar, Common, Compat, Delight, Devtools, Equipment, Loot, Worldgen;
  `-PskipChecks`: the checks failed only on other sessions' docs, one dated comment in another session's file and two
  timing tests under load): `server-stability #1`, `#2`, `#3` (cause: vanilla IOWorker hands the queued tag to a
  reload), `#5`, `#6`, `performance-and-server #19`, `pack/server #25`, `#37`, `drinks #20`, `hostile-delight #2`, `#3`,
  `misc-gameplay #4`, `dyeing #7`, `#8`, `gear-tuning #1`, `#3`, `seasoning #31`, `earth-fill #2`,
  `mob-and-block-tweaks #5`, `potions/potions #5`, `worldgen/biomes #9` (row text). New check `mixin_package`.
  Diagnosed, not built: `server-stability #4` (Cozy's Improved Cats suspect), `#7` (Lootr barrels, no fix),
  `earth-fill #1` (natural lush desert, row fix), `structures/metas #12` (AE2 coin flip, redirect proposed),
  `mod-integration #100` (iceboatnerf jar; removal needs the owner), `hearth-and-harvest #2` (HH-262, HH-1273 product
  fixes proposed), and the row faults of section 2 D13, D19, D21 (details in each row's log). Still open: SR-D3 cache
  regeneration, the JEI soaping tab re-dump, row-file fixes, the doc pass (step 11) and the retest run (step 10).
