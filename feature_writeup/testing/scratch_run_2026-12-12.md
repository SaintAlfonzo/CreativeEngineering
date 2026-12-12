# Scratch run 2026-12-12 (r1212)

## 1. r1212 wave 1: out-of-date tests of the 1.3.0 and 1.3.1 plans

Owner request 2026-12-12 01:05: "execute the latest out of date scratch testing for 1.3 and 1.3.1. run server tests
and then client. if this finishes before my intervention, continue on to testing the oldest unrun/out-of-date scratch
tests. monitor system resources, use subagents, run autonomously."

Scope as read (narrowest reading, skill "Unattended running"): the open-tier TODO rows whose `plan` is
`plan_1.3.0.md` or `plan_1.3.1.md` (`qbacklog.py r1212bk plan_1.3.0.md plan_1.3.1.md`: 46 rows, 13 with server ids,
6 with client ids, 27 unmapped), their test ids minus those whose newest verdict is a PASS on or after 2026-12-10
(SQ-CDS-02, SQ-UPG-01, SQ-UPG-11, SQ-WCT-05: up to date). Every other id is never run, last LOOK / FAIL / HARNESS, or
last run before 2026-12-10.

- Server: 55 ids, `perf/runs/r1212s/plan.json` (25 drive steps, about 3 h).
- Client: 8 ids, `perf/runs/r1212s/client_ids.txt` (CQ-CMP-14, CQ-TT-07, CQ-RB-01, CQ-PF-04, CQ-IDS-02, -03, -04, -06),
  after the server drive.
- Wave 2 (after wave 1, until the owner intervenes): the oldest never-run or out-of-date ids of all open-tier rows
  (as r1210s1, scratch_run_2026-12-10.md section 13).
- Targeted run: no perf session (run default 4; r1210u and r1210s1 did the same).

Preflight (01:11 to 01:15): RUNNER.md claimed; `check_all.py --fast` 68 run, 0 failed; `game_jvms.sh` empty; disk 23.1
-> 25.0 GB free after `qclean.py --old --apply --need 25`; `jarstamp.py pending`: creativeCommon
1.3.0+492e99636.dirty-e83722.2612120111 built, not installed (prep_srv.sh swaps it in and pins it).

Prescreen (`perf/runs/r1212s/prescreen.txt`): 25 steps, 115 likely findings on 9 rows, 4 risk, 42 stale. Dead
`@@code` paths (Compat -> Elements split) on SQ-MELT-11, -12, -15, -16, SQ-PS15-17, SQ-POT-02; bot or forceload
missing on SQ-SPF-100, SQ-HH-218; marker on SQ-PTH-07. Fixed by a helper agent before the first boot (notes below).

### Run notes

- 01:15 prescreen fixes handed to a general-purpose agent (batch files only). Result: SQ-MELT-11, -12, -15, -16,
  SQ-PS15-17, SQ-POT-02 `@@code` re-pointed to Creative Elements (and SQ-MELT-15's two `endNoFire` toml lines to
  `creativeelements-common.toml`, where the key lives now); SQ-SPF-100 spawns its own bot qa; SQ-HH-218 forceloads its
  own chunk and spawns hb1; SQ-PTH-07 left (continues SQ-PTH-06; qneeds brings -06 along as setup, the prescreen does
  not apply qneeds). Prescreen after: 1 likely (SQ-PTH-07, false positive), 3 risk, 42 stale. Not in this plan, still
  on the Compat toml: SQ-MELT-24 and the vanillaLightMelting lines at MELT.qb:481, :498 (for a later rewrite).
- 01:17 drive r1212s started: 28 steps, 57 rows (2 setup rows brought along); scratch_timer started.
- 03:35 drive r1212s finished 28/28 (raw: PASS 13, FAIL 5, LOOK 38). Three scratch-judge agents (s00-s09, s10-s19,
  s20-s27) filled every LOOK. BF-FIX (queued in `perf/runs/r1212s/rerun.txt`): SQ-SWP-01 (count check wanted 4 equal
  counts; Compat's sharp_icicle adds 1 merge Delight does not log -> 50/49 pairs, GLD.qb), SQ-FGD-11 (20 random
  wandering rolls missed morel -> 80, RD.qb), SQ-MELT-12 (blue ice is lava_only, random ticks only -> `cdevtest
  randomtick` before the tickwarp, MELT.qb), SQ-W4W-01 (expect ran 5 s before the line printed -> waitlog 90,
  w4_world.qb), SQ-OM-01 (keg stayed rice_wine beside a lit campfire; cause unproven -> weather / time pinned and a
  full keg read, w1_gameplay.qb), SQ-UPG-10 (row never read the Variants -> reads added, UPG.qb), SQ-SPF-51 (stays
  FAIL; a vanilla-bucket control added to tell aim from product, SPF.qb).
  Product FAILs: SQ-LOOT-08 (53 ancient corpses in 1024 chunks, expected about 32; 34 on 2026-12-03 on the same seed;
  suspect creativeLoot corpse feature or the 2026-12-06 snow drift worldgen change), SQ-PS15-15 (heated basin: Create
  automatic brewing turns water + redstone into potion, no powergrid:acid; already hearth-and-harvest #15),
  SQ-SPF-51 (wooden bucket does not refill on the second use; creativesplit/regression #14). INCONCLUSIVE: SQ-SPF-100
  (`@superseded` by CQ-SPF-02; the server cannot read labels).
- 03:39 capture client (pid 2848242, world r1212cap, --xmx 5G, DistantHorizons dropped, creativeCommon build jar by
  --jar); `qclient_list.py perf/runs/r1212s/client_list.txt` (5 lines, 8 ids). CQ-PF-04 SUPERSEDED (hand check), not
  run. 03:41 client crash: NullPointerException in Alex's Mobs `ClientEvents.updateAllChunks` (render-stage event,
  `LevelRenderer` chunk array null) during CQ-IDS-03/-04; evidence `perf/runs/r1212s/client/crash/`. Relaunched
  (pid 2859501): CQ-IDS-03, -04, -06 rerun clean (`rows_IDS_r2_res`, 3 LOOK). Client stopped 03:44.
- 03:45 rerun drive r1212sr started (7 steps, 8 rows); client rows handed to a scratch-judge agent.
- Client judge: OWNER (shots, every step ok) CQ-CMP-14, CQ-RB-01, CQ-IDS-02, CQ-IDS-03 (text: plaque truncation line
  and screen title present), CQ-IDS-04; BF-FIX CQ-TT-07 (line indices and reject regex predate the Legendary Tooltips
  title-break line at index 1 -> indices +1, TT.qb; client rerun queued in `perf/runs/r1212s/client_rerun.txt`);
  BATCH-FAULT not simple CQ-IDS-06 (`> cdevdumpicons` is a client command, `>` runs it on the server: needs a
  client-command step in the capture tool or `[debug.wthit] dumpIconsAtTitle`; tool change, deferred); CQ-PF-04
  SUPERSEDED. Crash at 03:41: first sighting (no earlier match in any run); stack through Immersive Portals'
  `redirectRenderingWorld`, so likely Immersive Portals rebuilding the chunk arrays under Alex's Mobs; once only.

### Verdicts

| ID | Result | Evidence |
|---|---|---|
| LOOT-14 | PASS | 200 rolls: warm pieces 193 (frontier cap 9, goat fur 19, robes 24, leather 91, wardrobe 50) about 200, one a roll; cold supplies ~382 picks (item counts / mean stack) about 400, 1-3 a roll; corpse table same |
| SQ-POT-02 | PASS | PP-SUM 557 plants; vanilla/framed/hanging 124 each, same as the 2026-12-01 PASS; Beautify 25 and Floral 17 match; PP-01/02 PASS, 0 FAIL PP-0[12] (Botania absent so box/planter counts below the table's, Vinery pot 367 vs 22 predates the Vinery tag change) |
| SQ-OM-01 | BATCH-FAULT | reclassified from FAIL: judge r1212 2026-12-12: lit campfire, keg heated and fermenting but FermentTime 4132 of 4800 after 5000 tickwarp ticks (about 0.83 per tick, rate under the pack heat scale); row expects the finished pale_jane in 5000, needs a longer warp (about 6500) or a poll on FermentTime; no line matches /FluidName: "brewinandchewin:pale_jane"/; no line matches /(Slot: 8, id: "minecraft:glass_bottle"/id: "minecraft:glass_bottle"[^}]*Slot: 8)/ |
| SQ-LOOT-08 | FAIL | 53 corpses in 1024 chunks (53 distinct chunks, 1 each), expected ~32 (chunk_chance 1/32) plus ocean ones; was 34 on 2026-12-03 same seed 8675309; y -7..11 all underground, no ocean ones; no feature error |
| SQ-LOOT-11 | PASS | 53 corpses: none empty, none NoGravity; sword or pickaxe main hand 37/53 (70%), offhand 11/53 (21%) |
| SQ-UPG-01 | PASS | 6 checks passed |
| SQ-UPG-02 | PASS | [swaps] remaps, 0 unresolved (bootreject ok); worn shield, ground items and Dark Fire under creativeequipment/creativemagic; Curios feet slot holds creativeequipment:blue_stepstool |
| SQ-UPG-03 | PASS | jar FluidHolder moonlight:water Count 4 kept, jar cap under creativecompat:jar_fluid_pipes; nightstand CENightstandItems present (book x3, felsic scrap...); rewardTable = creativecompat:misc/monster_box_reward |
| SQ-UPG-04 | PASS | 4 checks passed |
| SQ-UPG-05 | PASS | 11 dimension-move lines; world dimensions has only creativeworldgen (plus ae2, l2library); nsmY respawn creativeworldgen:yellowstone BlockPos 0 200 1; legacy-ids dimension rename logged; structure starts not covered by fixture |
| SQ-UPG-06 | PASS | three face_paper walls keep text, colour, special (star); noteLength 20 textDistance 10; old creative_labels files 0 (each face holds a single note, so layer order not exercised) |
| SQ-UPG-07 | PASS | lattices age4 and age2 loaded, grape=hops on both after 75 random ticks; (the tilled_end_stone 624 part has no step in the row, not judged) |
| SQ-UPG-08 | PASS | 1 check passed |
| SQ-UPG-09 | PASS | 3 checks passed |
| SQ-UPG-10 | PASS | Variants read sunbloom, rosebloom, lilybloom (moremooblooms: ids), 3 moobloom entities, legacy-variant shell reject passed; chest holds 3 moobloom_spawn_egg with EntityTag Variant more_mooblooms:peonybloom (legacy id kept in item NBT; no egg was spawned in this row) |
| SQ-UPG-12 | PASS | 13 checks passed |
| SQ-UPG-13 | PASS | locate: nearest biomesoplenty:visceral_heap at 3096 64 3256, 273 blocks from 3000 3000; biomesoplenty:flesh n=19377 in the new chunks, state at 3096,64,3256 is flesh in visceral_heap |
| SQ-UPG-14 | PASS | all [cdnsfix] steps OK; manifest: 91 holders, 0 missing, 0 command failures (no MISSING lines); scan 24 holders, 26 moved block ids, 597 creativeengineering ids, caps corner_storage and remainder_buffer 1 each |
| SQ-UPG-15 | PASS | compare b1 vs b2: only canned_cantaloupe 1->2 and canned_hamimelon 1->0 (cantaloupe merge); namespaces now creativedelight 528, creativeengineering 63 (undecoded stacks), caps moved to creativedelight, strings 0 |
| SQ-UPG-16 | PASS | 4 checks passed |
| SQ-SPF-00 | PASS | boots Done (10.7 s), no Mixin/NoClassDef failure naming our packages (13 hits are optional third-party mixin class misses), no KubeJS errors; 14 Creative jars (the 11 listed plus Elements, Flesh, Loot) plus exposureBackport |
| SQ-SPF-10 | PASS | moss block still at -39 -61 -39 after tickwarp 200 (Test passed); tint is client-only (CQ-SPF-01); vine and monster box are their own rows |
| SQ-SPF-12 | PASS | asphalt speed_bps 6.344 / grass 4.2292 = ratio 1.500 = the documented surface.speed 1.5 (the [surface] section is no longer in creativecompat-common.toml, grep empty; the row's @superseded note is a doc matter) |
| SQ-SPF-14 | PASS | 9 checks passed |
| SQ-SPF-22 | PASS | ccaltime date: world day 1 (Early Spring day 1) -> world day 3 after time add 48000 |
| SQ-SPF-50 | PASS | chest keeps copper_shield Damage 0 and backpack borderColor/clothColor; 6 tag reads n>=1 (stepstools 16, dragon_gear 17...); creativeequipment recipes n=183 (felsic assembly, dragon/echo gear, shield smithing, stepstool, archery, bullets, camera bag, backpack skin). Not covered: fixture holds no sawblade, no b0 tag dump to compare |
| SQ-SPF-51 | BATCH-FAULT | reclassified from FAIL: judge r1212 2026-12-12: vanilla bucket control fails the same refill, so the useair aim never reaches the source (not product); needs a rewrite that proves pickup with the vanilla bucket first; FAIL: vanilla bucket control also fails to refill at the same aim (useair main FAIL, source still there, SelectedItem minecraft:bucket): aim/harness, not the wooden bucket |
| SQ-SPF-31 | PASS | no devtools jar (ls mods 0): Done in 10.6 s, no devtools ERROR or NoClassDef, both dumpall and cdevgen Unknown or incomplete command (count 2). Removed-items-lose-tags half has no reader in this boot (row says client or skip): not judged |
| SQ-DEP-06 | PASS | grep gives only the INFO 'Lingerification: registered refinery list generator', no 'dragon's breath fluid brewing disabled' warning; full pack boot with Create and IE |
| SQ-CMV-04 | PASS | creativecommon-common.toml: [advancements] enabled = true, [creative_menu] disabled = false, no traderIntervalTicks / commonTrades / rareTrades or wandering_trader keys |
| SQ-CSN-01 | PASS | shell checks ok; 33 damage tags loaded, no unknown/#creativeengineering match, 33 files >= 32 |
| SQ-CSN-02 | PASS | 3 checks passed |
| SQ-SWP-01 | PASS | N=50 merges live (list), 49 from Creative Delight, 50-49=1 sharp_icicle; four counts agree per pair (50/49/50/49); toml has 5 swapper keys under [swappers] |
| SQ-SWP-06 | PASS | boot2 (toggle off) alexsmobs:banana kept; boot3 one 'player login: 1 merged stack(s)' line, neapolitan:banana x4; second join no new line (count 1) |
| SQ-FGD-11 | PASS | farmer L3 trades list brown_mushroom_colony and red_mushroom_colony (plus morel, inky cap) 4 -> 1 emerald; rolls #0, #4, #5 show them; wandering morel now seen |
| SQ-RSP-09 | PASS | createfilling and createemptying for milk_coffee, lavender_tea, matcha_latte, coffee all @250mB; no recipe parse error |
| SQ-SPF-100 | INCONCLUSIVE | reclassified from LOOK: r1212 judge 2026-12-12: labels are not block entities or entities; server cannot read them (row is @superseded, CQ-SPF-02 hand check). Only server fact: final bot 'use FAIL' on a new sticky note at a chest face, not conclusive without the client; open look 1: old note and label keep text/colour (same data as boot 0); new note placed |
| SQ-HH-218 | PASS | bucket: block data Amount 1000, hand minecraft:bucket; bottle: Amount 250, hand minecraft:glass_bottle |
| SQ-SPF-70 | PASS | 16 creative mod packs enabled; ruin_scatter, ruin_cluster, pillager_camp_ruins, sky_island all located (camp 2509 blocks, identical to 2026-11-24..12-02 runs); under ruin_scatter over6 0, deepwater 0 |
| SQ-SPF-72 | PASS | oak_leaves 56 before, 0 after 400 ticks; oak_leaf_pile 12 on grass/dirt; leaf_decay enabled |
| SQ-GAP-04 | PASS | clock, powered rail (rose_gold_rod), crafter, golden apple/pickaxe/chestplate/carrot list gold + mca/creativeengineering rose gold alternatives; nuggets->ingot and gold block literal; watering can addition gold_block/mca:rose_gold_block; createdeco sheet metal keeps literal gold_block; tags hold rose gold |
| SQ-PWG-80b | PASS | RECORD: no acid, no salt; Create potion recipe ran (water 1000 -> create:potion 1000, redstone consumed), blaze powder + rotten flesh left; basin settled; mixer speed 64 (known: hearth-and-harvest #15) |
| SQ-PS15-15 | FAIL | heated basin 1142: tanks create:potion 1000 (water became a mundane potion), redstone gone, blaze powder + rotten flesh left, no powergrid:acid, no water 750; unheated 1150 correct (redstone, blaze, flesh left, water 1000); recipe checks ok (only powergrid_acid, in_water n=0); mixer speed 64; same as r1210u, product row hearth-and-harvest #15 |
| SQ-GFB-03 | PASS | 6 checks passed |
| SQ-PS15-24 | PASS | soul torch on plain campfire, torch on soul campfire and torch on waterlogged campfire all result=FAIL, state lit=false, no extra torch consumed (stacks stay *2) |
| SQ-PS15-30 | PASS | plain campfire: torch*2, flint Damage:0, fire_charge*2 all lit=false and stacks unchanged; soul campfire: flint Damage:1 lit=true, soul_torch*2->1 lit=true (fizz sound not checkable in log) |
| SQ-PS15-29 | PASS | 12 checks passed |
| SQ-MELT-11 | PASS | 20 checks passed |
| SQ-MELT-12 | BATCH-FAULT | reclassified from FAIL: judge r1212 2026-12-12: BF-FIX random-ticked the blue ice cell (24,129,4) but blue ice never random ticks (block_ticks=0 changed=0); only the lava source's own tick (25,129,4) schedules the lava_only melt, so tick that cell or a 24..25 box; rest of the row passed; no line matches /SQ-MELT-12-blue_lava$/ |
| SQ-MELT-15 | PASS | 16 checks passed |
| SQ-MELT-16 | PASS | 7 checks passed |
| SQ-TP-04 | PASS | door target (30.5,-60,0.5); bot player x=29.0 after 20-tick walk (carried through, expect x 2x/3x matched); doors total 0 after 220 ticks |
| SQ-PS15-17 | PASS | snow layers=3 at gt1046, air from gt1529 (~76 s) on; ice cell water[level=0] at every sample; samples ~480 ticks apart so one-at-a-time not directly visible |
| SQ-W4W-01 | PASS | 36 checks passed |
| SQ-CS-04 | PASS | wheat mean age spring 3.506 vs summer 2.856, ratio 1.228 (>=1.15) |
| SQ-PTH-07 | PASS | before: ng=true, CreativeCompatPass key (StuckY -56.99); after: y -60.000 ng=false ground=true |
| CQ-RB-01 | LOOK | open look 1: two slot frames right of the output in both shots, the recipe book button present (open it by hand: GUI shifts); the oven, muffin bake (RB-12), plating flash (RB-14), pickling jar recycle (RB-16) and the dedicated-server half (RB-11, `qrun.py pair`) by hand |
| CQ-CMP-14 | LOOK | open look 1: armor_before: the corpse wears the iron armor and holds the sword; armor_after: no helmet, no sword, chestplate, leggings and boots still on; wither_corpse: a normal-size skeleton with the dark wither skeleton texture wearing the gold helmet |
| CQ-IDS-03 | FAIL | use: use: no block targeted; wait: timeout after 601 ticks; screen_info: screen_info: no line matches /forty character/; open look 1: the title plaque stretches to fit the name (shot); the overflow file was written now and holds the chest entry |
| CQ-IDS-04 | LOOK | open look 1: the overflow tint draws over the armor bar (more than 20 points with Detail Armor Bar) |
| CQ-IDS-06 | LOOK | open look 1: the icon dump file is written now; the driver itself loaded the world (this row runs on it); the grep prints nothing (no tool passes the old -Dcecapture.plan) |
| CQ-IDS-02 | LOOK | open look 1: the 19 World tabs right after Tipped Arrows, the four Delight tabs where they were, Baking unchanged, pages filled (compare with the 2026-11-06 client captures) |
| CQ-TT-07 | FAIL | tooltip_text: tooltip_text: /oak_sapling [4-9]: / matched: minecraft:oak_sapling 4: §9§oMinecraft; tooltip_text: tooltip_text: /crimson_fungus [4-9]: / matched: minecraft:crimson_fungus 4: §9§oMinecraft; no line matches /READ tooltip_text minecraft:oak_sapling 2: Pottable/; no line matches /READ tooltip_text minecraft:oak_sapling 3: .*Minecraft/; no line matches /READ tooltip_text minecraft:crimson_fungus 3: .*Minecraft/ |

Counts: PASS 50, LOOK 5, FAIL 4, BATCH-FAULT 3, INCONCLUSIVE 1

Judged counts (run notes above; LOOK rows are owner looks): PASS 50, FAIL 3 (SQ-LOOT-08, SQ-PS15-15, CQ-TT-07 pending its client rerun), BATCH-FAULT 4 (SQ-OM-01, SQ-SPF-51, SQ-MELT-12, CQ-IDS-06), INCONCLUSIVE 0, OWNER 5 (CQ-CMP-14, CQ-RB-01, CQ-IDS-02, -03, -04; the table still prints CQ-IDS-03 as FAIL from the first, crashed run and CQ-IDS-06 as LOOK), SUPERSEDED 2 (SQ-SPF-100 printed INCONCLUSIVE, CQ-PF-04 not run).

## 2. r1212w2 wave 2: oldest never-run or out-of-date ids (all other open-tier rows)

Second half of the owner request (section 1). Backlog `qbacklog.py r1212bk2` over every other plan plus `--no-plan`
(980 rows; 500 server ids in 180 steps, about 29.3 h; 193 client ids). Ordered by the new
`tools/scratch_query/qoldest.py` (never-run first, then oldest newest verdict; wave 1 ids skipped; PASS on or after
2026-12-10 left out as up to date): 398 candidates. Slice 1 = the 60 oldest (`perf/runs/r1212w2/plan.json`: 2 never
run, the rest last verdict 2026-11-1x to 2026-12-01 04:36; 54 server, 6 worldgen, 21 file-sections). Later slices
take the next oldest from `perf/runs/r1212w2/all_ordered.json`. Targeted run: no perf session.

Prescreen slice 1: 4 likely -> 0 after two simple fixes: SQ-BRA-01, -03, -07 `@@code` re-pointed to Creative Elements
`surface/` and its toml (BRA.qb, metadata only); SQ-MG-22 forceloads its own chunk (FCK.qb).

### Run notes

- 04:15 (wave 1) rerun drive r1212sr finished: SQ-W4W-01, SQ-UPG-01 (setup) PASS; SQ-MELT-12, SQ-OM-01 FAIL again after
  their fix (second fault: judged, not refixed); LOOK SQ-SWP-01, SQ-FGD-11, SQ-SPF-51, SQ-UPG-10 (scratch-judge).
- 04:16 drive r1212w2 started (slice 1, 21 steps); qclean --old freed 4.3 GB (18.6 -> 22.8 GB free).
- 04:30 (wave 1) r1212sr judged: PASS SQ-SWP-01 (N 50, Delight 49 + Compat sharp_icicle 1; for item_merges.md 6.1),
  SQ-FGD-11, SQ-UPG-10 (Variants moremooblooms:; egg spawn not exercised), SQ-W4W-01. BATCH-FAULT, second fault, not
  refixed (rewrite pass): SQ-SPF-51 (the vanilla-bucket control fails the same `useair` aim, so the r1212s "wooden
  bucket does not refill" FAIL is unproven: aim never reaches the source), SQ-MELT-12 (blue ice does not random tick by
  design; only the lava source's tick schedules the lava_only melt: randomtick the lava cell 25 129 4),
  SQ-OM-01 (keg heated and fermenting: FermentTime 4132 / 4800 after 5000 warped ticks, about 0.83 a tick: warp about
  6500 or poll FermentTime).
- 06:28 drive r1212w2 finished 23/23, step 14 (CBA.qb, 5 rows) failed: server not ready, FML "creativeelements
  requires geckolib3": the `port_chain` modset predates Creative Elements' geckolib3 and cold_sweat dependencies.
  Environment fix (rule 1): `tools/scratch_query/modsets/port_chain.toml` chain group + geckolib-forge, ColdSweat;
  every mandatory dependency of the 18 chain jars checked present. 06:29 rerun drive r1212w2r (SQ-CBA-01, -02, -03,
  -09, -15). Slice 1 judged by three scratch-judge agents (s00-s07, s08-s15, s16-s22).
- 06:36 r1212w2r: SQ-CBA-01, -02, -03, -09, -15 PASS (modset fix confirmed).
- Slice 1 judged (three scratch-judge agents): PASS 52 of 60 with the CBA reruns. Product FAIL: SQ-BRA-03 (9
  walkable untiered blocks new since 2026-11-30: creativeengineering insulated_bars, _block, _door, _fence,
  _fence_gate, pylon_hv, _lv, _mv, powergrid lv_button; `kubejs/exported/surface_audit.json`). Suspect, rerun queued:
  SQ-PSM-03 (no hostile spawn at all near the birch pillager tower over 10 x 30 s at night; 6 pillagers in
  r1130pubr2). BF-FIX, rerun queued: SQ-PS15B-02, -05 (`[surface.passthrough]` / `[debug.passthrough]` moved to
  `creativeelements-common.toml`; toml file and `cdevreload elements` re-pointed, PS15B.qb), SQ-PS15B-23 (heights stale
  since the Snow S3 deep-pile rules: 5 layers stand at y -59.75, wolves freeze-immune at -59.375; plan_cold_sweat.md
  6.1). BATCH-FAULT, not simple: SQ-PS15B-10 (snow-layer zombies convert to Frostbitten after 22 s in deep snow,
  temperature #30 / CS-86: needs `[conversions] powderSnow=false` in the test server or an earlier probe; other
  zombie-in-snow rows will hit it), SQ-PTH-02 (repeat fault: razor wire lifts z02r out of its cell; product fine).
  Same cause fixed ahead (run default 11): PTH.qb section preps (lines 197, 1379) re-pointed to the Elements toml
  for SQ-PTH-25 in slice 2. Other PS15B rows not in any slice yet still name the Compat toml (lines 821-837,
  1006-1146, 1243-1474: -12, -14, -15, -16, -20, -22, -26, -27): rewrite pass.

#### Slice 1 verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-AD-00 | PASS | 15 reg lines (ends/hostile/miners/oceanic/oceans delight) all done=1, no grollrecp error in row log |
| SQ-CAT-06 | PASS | 1 check passed |
| SQ-CORN-04 | PASS | first zcount corncob 7+3+2=12 (about 10); second zcount corn/seeds/husk, no cob (CN04 no cob by hand or on age 3) |
| SQ-DDP-01 | PASS | 6 checks passed |
| SQ-DDP-02 | PASS | 9 foods, one per block: duck_noodles, dragon_meat_stew, chorus_stew, green_tea, cave_soup, cheesy_pasta, grilled_strider, vegan_hamburger, food_plate |
| SQ-DF-01 | PASS | debug.log: repackedDelightful-3.4.1-ce-19.2-01.jar found valid |
| SQ-FDB-01 | PASS | toml placeAs=FARMERSDELIGHT, sneakToPlace=false, farmlandBlocks=[rich_soil_farmland, mulch_block] |
| SQ-FDB-04 | PASS | 4 use SUCCESS, 'leftovers stay' (block kept at 0 servings), 4 gleaming_salad found, bowl dropped, nourishment 2400 14 food; light not readable (CQ) |
| SQ-FDB-05 | PASS | all expects pass: FD pie at +54; board has no block above; knife gives pie_slice; no toml edit in this row so lanes +56/+58/+60 all stay farmersdelight:pumpkin_pie (live edit not picked up by design) |
| SQ-FDB-09 | PASS | vegetable_noodles has a mushroom tag (botania mushrooms +24 etc), dog_food a raw-meat tag (+39 ids); salvaging furniture recipes list planks per wood |
| SQ-FFB-00 | PASS | 3 checks passed |
| SQ-FGD-00 | PASS | shell: [mob-spawns] 23 of 23 rules matched (none idle); mushroom-spawns 9 modifiers in 9 tags; wild-crops load line present; item_dict check clean. Per-rule names not printed; note wild-crops live check 23 problems = rubber_tree_placement still in biomes (k... |
| SQ-KT-01 | PASS | 34 [kttest] PASS, 0 FAIL: KT-03a/b, 05a/b/c, 15a-d, 16a/b, 17; oven results KT-01 burn, 04a/b at 3s/16s |
| SQ-RD-08 | PASS | 10 kills: miners_delight:squid 2+6+2 = 10, no calamari/ink |
| SQ-VP-04 | PASS | 6 checks passed |
| SQ-VTD4-03 | PASS | 4 checks passed |
| SQ-VTD6-01 | PASS | all 12 lines: crop kept on soul soil/rich soul soil/nulch, popped on farmland/grass/nylium; wild same plus nylium kept |
| SQ-VTD6-02 | PASS | cucumber x1, ghost_pepper x1, zucchini x2 (age 4/5/5), 3 use CONSUME |
| SQ-CDFW-10 | PASS | shell: tool keys=105 misc keys=227 (baseline unchanged), both dicts loaded, no dict problems |
| SQ-CDJ-05 / SQ-DDP-01 rerun (I1) | PASS | fresh world: no 'removed id(s) dropped' line; swaps 44 lists, 49 removed ids, 50 merges, 1973 aliases |
| SQ-DDP-07 | PASS | after takeAll-true sneak: inventory cookie*2, state displaydelight:food_plate[support=false] (plate stays, not air); takeAll false sneak took one (cookie*1) |
| SQ-BBQ-01 | PASS | 4 checks passed |
| SQ-PS15B-01 | PASS | plain hp 84 (16); lone web hp 87 (13, ~x0.8); 3 stacked hp 90 (10, x0.62); 3-face web hp 100 (0); bush hp 84 (16 plain); z01u fall 12.37 at y -54.5 then 17.6, never about 1 |
| SQ-PS15B-02 | BATCH-FAULT | rerun in slice 2: reclassified from FAIL: judge r1212w2 2026-12-12: toml edit and /cdevreload compat target creativecompat-common.toml; [surface.passthrough] moved to creativeelements-common.toml (agent_notes/creative-elements-split.md); BF-FIX applied, rerun queued; /\[zpth... |
| SQ-PS15B-05 | BATCH-FAULT | rerun in slice 2: reclassified from FAIL: judge r1212w2 2026-12-12: timing toml edit and reload target creativecompat-common.toml, [debug.passthrough] moved to creativeelements-common.toml in the 2026-12-06 split; BF-FIX applied, rerun queued; count /\[passthrough-timing\] s... |
| SQ-PS15B-10 | BATCH-FAULT | reclassified from FAIL: judge r1212w2 2026-12-12: Frostbitten Backport powder snow conversion (7 s + 15 s) turns the snow-layer zombies into frostbitten before the paced mod probes; not simple (needs [conversions] powderSnow=false before boot or probing the... |
| SQ-PTH-25c | PASS | 2 checks passed |
| SQ-BRA-01 | PASS | 2 checks passed |
| SQ-BRA-03 | FAIL | exit=3, untiered list not empty. Row output is tail -40 so the walkable head is cut; the instance dump (2026-12-05) lists 9 walkable untiered blocks: creativeengineering insulated_bars/block/door/fence/fence_gate, pylon_hv/lv/mv, powergrid lv_button (new si... |
| SQ-PS15B-13 | PASS | 6 checks passed |
| SQ-BRA-07 | PASS | 4 checks passed |
| SQ-FSD-04 | PASS | all 5 placed (Generated structure lines); summed containers match: cacaos chest 1 + pot 1, fishs_stew pot 1 chest 0, ratatouilles chests 4 + pot 1, squids pot 1, shepherd_farms chests 2 + lootr_barrel 4; item frames: cacaos 2, stew 3 (+7 items), squids 7 (+... |
| SQ-META31-04b | PASS | placed line meteorite_desert_pyramid at chunk [362,-512] and [-1087,225]: desert_pyramid 1/1 plus ae2:meteorite 1/1; second located; no short line for it |
| SQ-TER-01b | PASS | bootexpect matched 'world load ... 7 sunk', bootreject no 'ancient_crypt ignored'; crypt located at -1568 ~ 928; sunk-vs-floating visual part goes to client tour |
| SQ-PSM-02 | PASS | locate pillager_tower_siege at 9888 = chunk 618*16; anchor part boxed 'meta_tower_siege (part box towers)', trebuchet part twice 'part box vehicles' (only one outworks part placed); no camp part, camps half untested (not a FAIL) |
| SQ-PSM-03 | FAIL | rerun in slice 2: count /PSM03 pillager in the tower/ = 0, wanted >= 3; open look 1: biome monsters (zombie/skeleton/creeper Pos lines) only outside the tower walls; mobcap shows the monster cap 70 at level 0; the tower base y is the ground 30 blocks east of the locate point |
| SQ-PST-12 | PASS | grassOffPenalty=0.5; both pads 0 blocks away; PST12S ratio 0.99, PST12W 0.96 (0.6-1.6) exit 0; plains spring mean 313 so ticks ran |
| SQ-PS15-21 | PASS | stacks A-C snow[layers=8] at gametime 943-1024 and 6224-6305 (about 4.4 min); stack D (salt) is air at 6345 |
| SQ-PTH-02 | BATCH-FAULT | reclassified from FAIL: judge r1212w2 2026-12-12: z02r read 'mod=none' (hp 974, y -58.999, ground=false): razor wire hits lift it out of its cell again despite knockback_resistance 1 (BF-FIX r1130pubr2); product ok: q02m/q02w walker steps 0.115-0.147 in web... |
| SQ-PS15B-23 | BATCH-FAULT | rerun in slice 2: reclassified from FAIL: judge r1212w2 2026-12-12: expectations stale since Snow S3 deep piles (plan_cold_sweat.md 6.1: 5 layers -> stand height 2 layers = y -59.75, not -60; wolf is freeze-immune so stands on top -59.375); all ten mobs present; expects set... |
| SQ-CBA-15 | PASS | 8 checks passed |
| SQ-SALT2-06 | PASS | shell: creativedelight-common.toml SaltBlockMeltingEnabled = false; ow_ice_water, ow_snow_air, ow_salt_kept, n_ice_air, n_snow_air all matched |
| SQ-VP-06 (rerun) | PASS | be lines name vintagedelight:pepper_jam and relish after the bottle try (bottle use PASS, jar kept); each empty_mason_jar use ends with pepper_jam_jar / relish_jar in main (CONSUME) |
| SQ-CBB-10 | PASS | 5 checks passed |
| SQ-CBB-12 | PASS | 4 checks passed |
| SQ-CMV-01 | PASS | 3 checks passed |
| SQ-MG-22 | PASS | coffee bush lower+upper became air after 1 block tick (changed=2); wheat age=3 untouched; items none (young bush) |
| SQ-FFB-02 | PASS | rdetail creativedelight:baking/sponge_cake: pie_crust, sponge, prismarine_shard, sugar/powdered_sugar/honey_bottle (+1) and sugar sweeteners, tool pie_tin |
| SQ-PS-06 | PASS | 4 checks passed |
| SQ-ENM-01 | PASS | 7 checks passed |
| SQ-ENM-03 | PASS | chorus flame ages 1,2 (mean 1.5) after 60 rounds; void pepper block survives on end_stone (n=1; no spread, survival is the writeup criterion); stew end result=minecraft:air; crushed void pepper: farmersdelight cutting (knives), create milling, S&D cutting,... |
| SQ-ENM-04b | PASS | members.endersadditions=false + reload: uses voidpepper alone=0, makes crushed_voidpepper n=0 and amberveil_stew n=0, recipes voidpepper n=0 (before: 4 recipes, alone=4); true restores |
| SQ-ENM-05b | PASS | 5 checks passed |
| SQ-GLD-05 | PASS | 6 checks passed |
| SQ-GLD-11 | PASS | bread and carrot sequenced assembly: start golden form, step0 deploy gold_ingot/rose_gold_ingot, step1 fill create_enchantment_industry:experience@125mB, step2 press; outputs goldenfood:enchanted_golden_bread/carrot |
| SQ-PF16-01 | PASS | 1 check passed |
| SQ-CBA-01 | PASS | 2 checks passed |
| SQ-CBA-02 | PASS | 1 check passed |
| SQ-CBA-03 | PASS | 8 checks passed |
| SQ-CBA-09 | PASS | 7 checks passed |

Counts: PASS 53, BATCH-FAULT 5, FAIL 2 (60 ids; long evidence cut, full text in `perf/runs/r1212w2/` and `perf/runs/r1212w2r/` verdicts).

### Slice 2

Next 60 oldest (`perf/runs/r1212w3/plan.json`, 1 never run, last verdicts up to 2026-12-02 08:38) plus the 4 slice-1
reruns. Prescreen 85 likely -> 3 (SQ-CWG-08 markers from SQ-CWG-08a, brought along by qneeds): helper agent re-pointed
SQ-SRM-01, -08, -10, -11 `@@code` to Creative Elements (and SQ-SRM-01's bootreject to `creative(compat|elements)`),
SQ-SPF-02 spawns its own bot, SQ-NM-01 forceloads its own chunk. The SRM sections' `@@jars` still name creativecompat
(left, as for MELT.qb).

- 06:36 drive r1212w3 started: 34 steps, 71 rows. qclean --old freed 2.0 GB (19.3 -> 21.2 GB).
