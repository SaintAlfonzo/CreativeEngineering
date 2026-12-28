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
- 09:18 drive r1212w3 finished 34/34 (raw: PASS 20, FAIL 1, LOOK 49); three scratch-judge agents (s00-s11, s12-s22,
  s23-s33). Disk 16.0 GB: `qclean --old` freed 0.1 GB, so `--all --apply --need 28` (perf parse caches, closed-session
  recordings, finished srv data): 16.0 -> 28.1 GB.

- 09:40 slice 2 judged (70 rows): PASS 64, FAIL 2, BATCH-FAULT 3, OWNER 1. FAIL: SQ-WCD-01 (`[wild-crops] ... 23
  problems`: removed feature `minecraft:rubber_tree_placement` still in 23 biomes; crops #67, not the split; row
  baselines 62/49/12 stale, run 69/51/12), SQ-PS15B-23 (second fault after the w2 fix: the iron-helmet zombie reads
  y -58.95 then -59.03 at 30 to 36 s in 5-layer snow, the cow settles at -59.75; owner question: should a zombie
  settle like a cow, and how fast, given the 22 s Frostbitten conversion?). BATCH-FAULT, not simple: SQ-FGD-12,
  -13, -14 (the test squares hold the wrong biomes on this seed: mushroom square is deep ocean, fungi at Y 120-150,
  no plain conifer square; need new located coordinates). OWNER: SQ-BBQ2-04 (crafting-grid half is client).
  Reruns: SQ-PSM-03 PASS (pillagers in all 10 counts: slice 1 no-spawn result was a one-off), SQ-PS15B-02, -05 PASS.
  Owner question: SQ-PS15B-05, a cow on a one-row age-0 strip between ripe rows still reads mod -0.5 (box overlap).

#### Slice 2 verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-05 / SQ-DDP-01 rerun (I1) | PASS | fresh world: [swaps] list line 49 removed id(s), no Unidentified mapping, no removed-id-dropped line expected |
| SQ-CDJ-09 | PASS | five gives OK (Gave 1 x5), no backported jars in mods, members line ok; counts live in SQ-CDJ-09b (not in this drive); 499 error/exception lines, no baseline in row |
| SQ-CAT-01 | PASS | bootreject Error occurred while handling event clean, mixin names 3 hits in debug.log |
| SQ-FGD-06 | PASS | SQ-FGD-01 not in this drive; latest log r1203a/s24_res/rows/SQ-FGD-01.log: blocks 11 PASS 0 fail, done all 136 pass 0 fail (2026-12-03) |
| SQ-FGD-08 | PASS | r1203a SQ-FGD-01.log cows 4 PASS 0 fail (2026-12-03, not rerun this drive) |
| SQ-INV-07 | PASS | rdetail creativedelight:baking/zucchini_muffin serializer=creativedelight:baking; #forge:dough/wheat lists create:dough; OV-13 TODO note not written (judge forbidden from todo edits) |
| SQ-RSP-01 | PASS | 3 checks passed |
| SQ-RSP-02 | PASS | n=95 farmersrespitebrewing/, gamblers_tea rows present |
| SQ-RSP-05 | PASS | block data: honey_bottle slot 0 and glass_bottle slot 3 of Size 5 inventory (leftover slot) |
| SQ-RSP-06 | PASS | 2 checks passed |
| SQ-RSP-12 | PASS | 6 checks passed |
| SQ-RSP-14 | PASS | Inventory slot 4 farmersrespite:green_tea, Container glass_bottle gone from slots; same shape as SQ-RSP-06 black tea |
| SQ-SNF-02 | PASS | 19 flavor recipes; all expects pass; _on_corn_delight_popcorn rejected |
| SQ-VTD4-08 | PASS | 4 checks passed |
| SQ-FGD-14 | BATCH-FAULT | reclassified from FAIL: judge r1212w3 2026-12-12: squares BI (-208,-110) and SW (1712,-1838) are birch_taiga / terralith haze_mountain, cold-forest-like, not a conifer biome that is neither; needs a coordinate with plain non-taiga conifer biome (rewrite pas... |
| SQ-RD-11 | PASS | 4 checks passed |
| SQ-VG-00 | PASS | 1 check passed |
| SQ-WCD-01 | FAIL | [wild-crops] 69 crop modifiers / 51 off / 12 patches (baseline 62/49/12 stale), live check '23 problems': removed feature minecraft:rubber_tree_placement still in 23 biomes (swamp, grove, forest, jungle, terralith ...); pass wants no problems. Known tracked... |
| SQ-WCD-07 | PASS | 5 checks passed |
| SQ-SPF-02 | PASS | qa inventory slot 0 rusticdelight:roasted_coffee_beans x3; [swaps]/[itemMerges] stamp lines present |
| SQ-SRM-01 | PASS | creativecalendar 'Snow! Real Magic loaded: Serene Seasons still melts snow' exactly once (log line 172; the other 2 matches are creativeelements lines); no injection failure, no outside-tested-range line |
| SQ-STN-02 | PASS | after 12 s hoppers hold soup*2+bucket (pot, copper pot), bread*2+bucket (oven), pickle*2+bucket (jar); bowl/paper/jar containers and carrot slot 0 stay; jar side views list pickle (slot 0) and bucket (slot 2) in compacted numbering, not slots 7/9 as row tex... |
| SQ-VDF-09 | PASS | noodle soup effects=farmersdelight:nourishment, bone broth effects=-; _broth recipes for bat soup, cave soup, insect stew; golden bar can type lists honey_bottle (can_types.js); all checks pass |
| SQ-CWG-01 | PASS | 72 'from creativeworldgen.mixins.json' lines (71-74); moreMooblooms and babyMobs jars each seen, not in mods/; creativecommon.mixins.json still applies 6 mixins (ChunkGeneratorStructurePerf, LeafPiercingTrail, NaturalSpawnerPerf, PhantomSpawnerBaneSkip, Ste... |
| SQ-CWG-03 | PASS | all worldgen md/json files 'rewritten', no 'differs, not rewritten' line (only match is the command echo) |
| SQ-CWG-06 | PASS | pillager_camp_ruin located at [-336,~,2112] (no timeout); meteorite_desert_pyramid meta line shows punch r 3 column and ae2:meteorite; earth-fill and ground-match lines present |
| SQ-CWG-07 | PASS | all listed tags non-empty (earth_fill/earth 34, sand_base 44, stone_base 25, ground_match/grass 6, not_ground 149, plants 159, grass_like_soils 7); creativeworldgen:bubble_column_immune 10 |
| SQ-CWG-08 | PASS | clones 1 and 4 blocks = 08a; mooshroom n=3 (pair + calf), Type brown; oak_leaves replace count 0 (No blocks were filled); cdevperf mobcap/dumpspawns/cdevplace answered, no Unknown command (checks pass) |
| SQ-CWG-08a | PASS | village_plains generated at 80,63,50; bell/bed clones 1 and 4 blocks; 169 chunks forceloaded (stay); SA1 brown/red ok |
| SQ-CWG-09 | PASS | safv in the_end, y 479 after catch (x 210 -> 190), not dead, no fell-out line; pillager and witch wear copper diving helmet, backtank, boots; [farmers-donor] 177 files from Farmer's Structures 1.0.6 |
| SQ-CWG-10 | PASS | build_deploy dry-run exit 0, no error output (donor pin and climate reader checks run inside it); tail-40 shows no Worldgen script tree or data/moremooblooms in the payload lists |
| SQ-KT-21 | PASS | coaster 5,7,9 hold red_wine, hamburger, long_black_tea (use SUCCESS); coaster 11 (apple_jelly use FAIL) and 13 (golden_cookie CONSUME) hold Items [] |
| SQ-PS-05 | PASS | vacuumizing powdered_sugar_bucket = bucket + 4 sugar; milling and crushing results include powdered_sugar@0.5; batter recipes (sliceanddice, createmixing batter_egg_solution, rusticdelight cooking) list wheat_flour/cornmeal/rice grain slot |
| SQ-FGD-12 | BATCH-FAULT | reclassified from FAIL: judge r1212w3 2026-12-12: MF box (-4272,-4430) is deep ocean, mushroom_fields only 3 of 1444 chunks, so inky/huge-inky-in-mushroom-fields cannot be checked; region_blocks output has no inky/morel-by-surface-biome split. Needs a mushr... |
| SQ-FGD-13 | BATCH-FAULT | reclassified from FAIL: judge r1212w3 2026-12-12: same boxes as SQ-FGD-12 (MF is open ocean); query does not split deep rule from surface swamp colonies and the squares have no Y<50 fungi to test; needs a deep-only filter (--box with y range) and an MF coor... |
| SQ-INV-06 | PASS | nullscape:crystal_peaks found at [688,63,1170], nullscape:void_barrens at [592,63,722]; both found. TODO worldgen/biomes #8, #4 not written by judge (todo edits out of scope) |
| SQ-NM-01 | PASS | 8 cow/sheep/pig CustomNames (Miriam, Rocilde, ...), cow ForgeData creativeengineering:named_mob 2b, rabbit query printed nothing (no rabbits named), no LegacyRandomSource line |
| SQ-NM-02 | PASS | 1 check passed |
| SQ-NM-03 | PASS | 2 checks passed |
| SQ-WCD-02 | PASS | 7x7 chunk slices: cocoa 21/16/7/0, melon 13 on grass_block (other slices 0), 2nd beach wild_cabbages 6 and 13 on sand (first two slices 0, thin strip); checks pass |
| SQ-CM-01 | PASS | [itemMerges] creativedelight: 49 merges, 52 recipes swapped (baseline 49 holds); no item_merges/veggies_foods/canning script error |
| SQ-CM-07 | PASS | 7 checks passed |
| SQ-CM-10 | PASS | 4 checks passed |
| SQ-HOP-12 | PASS | tree/IE/botania/manure fertilizer: main *1 (one used), age 1->2; organic_mash *1, age 3; feather *2 PASS, age 1; items stack=0 (no hops dropped) |
| SQ-SRM-08 | PASS | 2 checks passed |
| SQ-SRM-10 | PASS | 4 checks passed |
| SQ-SRM-11 | PASS | 4 checks passed |
| SQ-FO-06 | PASS | fried_eggs_from_cooking_oil (cooking + mixing) result fried_egg*3 with rusticdelight:cooking_oil and 3 egg-group inputs; omelettes_from_fried_eggs result omelette*4 from 4 fried_egg |
| SQ-DA-01 | PASS | items: oceansdelight:guardian:5 (5 kills x 1), prismarine shard 9, crystals 1; no guardianfillet; loot-drops 114 table rewrites line present |
| SQ-DA-03 | PASS | 4 checks passed |
| SQ-PG-01a | PASS | server half: 0 ExitLift lines in log; jar has only IPExitLiftMixin (client list), no PortalGunExitLift class; wall/wall and wall/floor portal pairs all adjustPositionAfterTeleport=1b regardless of colour/geometry; old-save half needs fixture world (none kept) |
| SQ-EDL-03 | PASS | count n=1 after 30 random ticks; 'EN03 origin fruited' printed; fruiting sprout drops voidpepper:3, plain sprout 1 |
| SQ-FF-08 | PASS | quiche_meat/fungus/greens: 6 ingredients, filling slot twice; horror_lasagna: scarlet_cheese_wedge twice |
| SQ-FF-13 | PASS | 4 checks passed |
| SQ-FO-13 | PASS | 6 checks passed |
| SQ-PL-01 | PASS | both tags list wood_cup, tankards_milk, goblet; [placeable] placeable_on_coaster=365, no warning |
| SQ-GLD-09 | PASS | items lines: chalk present (cartographer/plains rolls), 0 botania/computercraft stacks, no goldenfood or book; loot-tuning 0 reverted to vanilla, 0 injections restored |
| SQ-VTDA-10 | PASS | 4 checks passed |
| SQ-RE-40 | PASS | rdetail creativedelight:shaped/wooden_cauldron: crafting_shaped, ingredients spruce_planks x7 in cauldron shape (P_P/P_P/PPP), result wooden_cauldron*1 |
| SQ-PTH-25 | PASS | bench ran (15 cases listed now, 10 in the row text is stale); tagged=true enabled=true; tick_field 391 ns, tick_web_cube 381 ns (<1000); tick_air 191 ns lowest tick case; json median_ns/p99_ns present; no watchdog crash (one startup Can't keep up warn only) |
| SQ-SPF-71 | PASS | first census had no moobloom or baby types (chance event, recorded); bred pair mooshrooms: calf Age -23817, parents Age 5816/5817, all Type red (red x red = red) |
| SQ-CM-08 | PASS | 5 checks passed |
| SQ-RD-24 | PASS | 14 checks passed |
| SQ-SPFX-07 | PASS | locate sky_island at [-480,~,512] 611 blocks; grass in y100-250 band 66+267+1068+1320=2721; structure_tag_report line 396 lists creativeworldgen:sky_island under sky |
| SQ-RD-10 | PASS | region_blocks: rusticdelight:cotton=41 in minecraft:savanna_plateau (4/54 chunks), 2 bell pepper blocks in brushland |
| SQ-BBQ2-04 | LOOK | open look 1: the powder vs sauce craft needs a crafting grid (client part of the row, CQ) |
| SQ-PS15B-02 | PASS | PASS: s02b 995.5 snowball stops z 1000.7 (edge cell) gone t=50, 3 ticks after stopping; pearl stops z 1000.79 gone t=50; P ends x 1091.526 z 1000.788 = pearl stop; s02a 994.5 and s02c 996.2 gone at z 1001.675 (broke inside cube); PASS: s02d with breakStallT... |
| SQ-PS15B-05 | PASS | counts first window 18 (592 calls), then 5,0,2,4,7,0 (single digits, 1200 calls); after harvest/replant 1,2,1,0,0; ages after harvest hist 0:7 mean 0. Cow at z 1155.2 on age-0 row still mod -0.5 (box overlaps ripe rows 1154/1156, ring count); Create harvest... |
| SQ-PS15B-23 | FAIL | no line matches /verb=entities type=minecraft:zombie uuid=\S+ x=1\d+(\.\d+)? y=-59\.75 z=/; 9 of 10 lines right (rabbit fox chicken cat cow-baby wolf boots-zombie -59.375; cow -59.75; tiger -59.75). Iron-helmet zombie read at y -58.95 (30 s after summon) an... |
| SQ-PSM-03 | PASS | rerun: 10 of 10 counts had pillagers in the tower (also evoker/illusioner/witch), probe line matches; no zombie/skeleton/creeper Pos lines in the tower box, so none inside the walls; cdevperf mobcap overworld level 0 (cap value 70 not printed, level 0 = unc... |

Counts: PASS 64, BATCH-FAULT 3, FAIL 2, LOOK 1 (70 ids; long evidence cut, full text in `perf/runs/r1212w3/s*_res` verdicts).

### Slice 3

Next 60 oldest (`perf/runs/r1212w4/plan.json`, 1 never run, last verdicts up to 2026-12-03 22:47; 26 steps).
Prescreen 5 likely -> 1: SQ-TIE-01 `@@code` (item physics) re-pointed to Creative Elements across IP.qb (IP.qb lint
48 -> 21 errors, the rest dead Compat paths of rows outside this slice); SQ-SPF-73 left (`locate biome` needs no
loaded chunk). IP.qb lines 591-610 (portal heartbeat keys) still edit `creativecompat-common.toml`, where the key still
lives: correct.

- 09:30 drive r1212w4 started while slice 2 is judged.
- 12:59 drive r1212w4 finished 29/29 (raw: PASS 12, FAIL 3, HARNESS 1, LOOK 44); three scratch-judge agents (s00-s09,
  s10-s19, s20-s28).

- 13:15 slice 3 judged (60 rows): PASS 50, FAIL 4, BATCH-FAULT 3 (rerun queued, `perf/runs/r1212w4/rerun.txt`), OWNER
  2 (SQ-TER-02, SQ-EF-05: client looks, no shots), INCONCLUSIVE 1 (SQ-WGE-06d, piece-list compare not automated).
  FAIL: SQ-HCS-03 (bee nests in about 1 in 16 forest chunks, docs 1 in 6; 1 in 10 on 2026-12-03; one nest at depth 8;
  owner question: doc rate or placement?), SQ-FGD-12m (huge Fungi forms in 37 of 400 chunks, writeup 1 in 3 inky / 1
  in 4 morel; 39 of 400 on 2026-12-03; owner question: are the writeup rates intended?), SQ-TER-04 (ruin_cluster: no
  satellite fitted, structures/terrain #1, same since 2026-12-02), SQ-WGE-00 (`configs_edited/root_config/
  creativeworldgen-common.toml` lacks the `[worldgen.snow_drifts]` section of the live toml: the 2026-12-06 snow drift
  change was not backed up; plus 5 bullet-length warnings in unreleased.md). BF-FIX: SQ-FGD-15c (mooshroom sample 18 <
  20 -> 30 rounds, FGD.qb), SQ-PF16-02 (one cow missed the whistle; 3 cows, any within 4 counts, PF16.qb; cause
  unproven), SQ-WGE-00b (`--check` no longer prints group members -> read structure_groups.json, WGE.qb). A judge's
  `gen_structure_groups.py --check` rewrote `kubejs/generation_scripts/worldgen/structure_group_estimates.md` (already
  modified in the tree; not committed by this run).

#### Slice 3 verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-05 / SQ-DDP-01 rerun (I1) | PASS | fresh world: '[swaps] 44 list file(s): ... 49 removed id(s) ...' logged, no 'removed id(s) dropped' line (expected on a fresh world), no Unidentified mapping; the Boot 0 world half (SQ-CDJ-11 world) not available here |
| SQ-VTD8-02 (new, I2) | PASS | PASS: (b) inv: slot0 4 cloves + slot1 honey; slots 0-1 2+2 cloves + slot2 honey; nothing in slot 7 after 1300 ticks; PASS: (c) slot 7 fermented_garlic_honey x3, slot 9 glass_bottle x64; items near the jar glass_bottle total 3 (2 stacks), none doubled |
| SQ-TER-01 | PASS | world load: 109 structures tagged, modes {NONE=6, SOFT=96}, 99 trimmed, 1 air-trimmed, 7 sunk starts; identical to the 2026-11-01 PASS (109/99/1/7); no 'ignored' warning (bootreject ok) |
| SQ-TER-02 | OWNER | row is @owner true (visual pad/notch/plinth look); structures placed with no 'failed to place' line, no shots taken |
| SQ-TER-04 | FAIL | /(?i)failed to place/ matched: [12Dec2026 09:31:26.688] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Failed to place structure; OWNER: visual look not judgeable; known product FAIL structures/terrain #1: ruin_cluster 'not placed, no satelli... |
| SQ-WGE-00 (all) | FAIL | shell exit 1: 641,698d640 < 	#Snow drifts: deep patches of snow layers in snowy biomes (wide snowfields in open snow, small patches and < 	#shallow buried balls in snowy forests, buried balls and mounds with a pock; merge harness ALL PASS, groups check no w... |
| SQ-WGE-00b (step 3 to 5, all) | BATCH-FAULT | rerun queued: swaps 1514/117, 0 worldgen problems, moobloom OK; `--check` no longer prints group members, judge reads structure_groups.json |
| SQ-WGE-06a (B1) | PASS | 4 checks passed |
| SQ-WGE-06c (B1) | PASS | 11 checks passed |
| SQ-WGE-01a (A1) | PASS | biome_config.json: shadowlands multiplier 0.75, result_pct 14.155; crystal_peaks multiplier 3; void_barrens multiplier 2 |
| SQ-WGE-02a (A2) | PASS | CWGConfig.java:990 defineInRange searchTimeoutSeconds default 120; toml line 606 = 120 (delete-and-reboot half optional, not run) |
| SQ-WGE-02b (A2) | PASS | three fortified locates answered (camps 1823 and 3019 blocks, ruins 5511 blocks); no timeout line, no 300 s |
| SQ-WGE-02c (A2) | PASS | [locate] minecraft:mansion: not found (timed out after 5 s) after 1 misses, 1 loads, 299 candidates, 5031 ms; fortified_ruins timed out the same way (103 candidates, 5117 ms); no Can't keep up / ticks behind line |
| SQ-WGE-03a (A3) | PASS | undead_castle True for land/plains and land/taiga, False for land/highlands; toml line 367 overrides = ["eugene:undead_castle=24,800,400"] |
| SQ-WGE-04a (A4) | PASS | 8 'weight x3 by hand' strings; weights and estimates in structure_group_estimates.md match the look list exactly (acacia 30/115, birch 24/169, cherry 51/137, desert 3/355, end 3/232, jungle 30/91, mangrove 15/765, oak 15/190) |
| SQ-WGE-05a (A5) | PASS | toml frequency 60, forceSpawnInVillages true; 0 waystones over 256 chunks (<= 4, same as the earlier PASS; about 1.4 % by chance), skipped_columns 0 |
| SQ-WGE-06d (B1) | INCONCLUSIVE | village (2000 1856) and outpost (-1408 -3920) coordinates identical after the restart, no 'Element ... is not valid'; the piece-list compare of five fresh layouts is not automated by the row, not done |
| SQ-WGE-16 (N9) | PASS | 1 check passed |
| SQ-AR-01 | PASS | rdetail: 9 blueprint recipes listed (spectral, split x2, dropper, observer, piston, note block, jukebox, thunder); every ingredients= entry NxINGREDIENT, none repeated |
| SQ-EN-25 | PASS | rdetail: oak log -> 6 oak planks, crimson stem -> 6 crimson planks, ancient planks -> 2 slabs, twisted planks -> button, oak planks -> 2 oak vertical slabs; 20 checks ok; IE sawmill secondary fields not printed by any verb (outside the row) |
| SQ-PF16-02 | BATCH-FAULT | rerun queued: one cow missed the whistle in a single-cow sample (sheep came); row now summons 3 cows, any within 4 counts; cause unproven |
| SQ-PF16-03 | PASS | 6 Pos reads: 1-2 differ (1503.89,21.07,1496.50 -> 1504.58,20,1500.34), 3-4 equal (qa 128 above), 5-6 differ (1499.21,24.01,1498.88 -> 1504.49,24.12,1503.83) |
| SQ-CDF-06 | PASS | rdetail baking/carrot_cake part=fields value=tool:creativedelight:cake_pan; the id-filter expect matched |
| SQ-FDB-06 | PASS | golems at x 54.5 and 57.5, y -60, z -15.5 (one over each soil); rich soil farmland kept, control farmland became dirt (zcount: rich_soil_farmland=1, dirt=1) |
| SQ-FGD-01 | PASS | fgdtest done all: 136 pass, 0 fail (no FAIL line, truffle pie oven recipe PASS) |
| SQ-FGD-10 | PASS | SQ-FGD-01 log stomach part: no FAIL line; run total 136 pass, 0 fail |
| SQ-MDP-06 | PASS | pot slot 4: takoyaki, bat_soup, insect_stew, brewinandchewin:creamy_onion_soup, beef_stew x1, bone_broth x2 (pack recipe bone_to_2_bone_broth); takoyaki cooked from the calamari/dough/onion inputs |
| SQ-VTD4-04 | PASS | jar A: chest under the hopper holds fermented_garlic_honey + glass_bottle (hopper empty); jar B broken with both in slots 7/9: drops glass_bottle, fermented_garlic_honey and the jar item (items stacks=3) |
| SQ-SPF-73 | PASS | two plains boxes summed: grass 2395 (generated), wild_cabbages 4 (>0); wild carrots, onions, potatoes 0 (census compare not done here) |
| SQ-SPF-40 | PASS | log: SPF40 crying (31 -61 70 crying obsidian); 'Portal Generation Attempted minecraft:overworld 36 -60 70' for the Flint and Terrasteel frame (Immersive Portals: no nether_portal block, as the row notes); recipes creativemagic n=23 incl. flint_to_flint_and_... |
| SQ-SPF-52 | PASS | curios replace feet 0 qa ok; qa curios data holds creativeequipment:red_stepstool (expect matched); step-up packet left to CQ-SPF-02 |
| SQ-VDF-04 | PASS | grid row 2 onion-free: dough, tomato_sauce, dough; sequenced assembly start = create:dough/sweet_potato_dough/oat_dough/+1 (forge:dough n=4); boat and bowl assemblies start on veggiesdelight:roasted_zucchini |
| SQ-FGD-12m | FAIL | huge forms in 37 of 400 chunks (morel 874 blocks, inky 300) against 1 in 3 inky and 1 in 4 morel; same as 2026-12-03 (39 of 400); singles (inky 51, morel 84) and colonies (95 of 95 next to dirt-like) fine; mycelium surface 224 of 400 chunks |
| SQ-FGD-15c | BATCH-FAULT | rerun queued: mooshroom sample 18 under the 20 minimum (brown 4 of 18 = 22 %, inside 10 to 40); sample raised to 30 rounds |
| SQ-HH-304 | PASS | hops_vine 0 3 skipped 0 0: sum 3 >= 1 |
| SQ-TIE-01 | PASS | built differs in 0 structures vs baseline; seconds 439 vs 448 (424 record), falseNegatives 0 vs 0 |
| SQ-GFB-01 | PASS | 2 checks passed |
| SQ-PSW-05 (ST-335) | PASS | 4 checks passed |
| SQ-EF-05 | LOOK | open look 1: crypt: ground ring at the entrance roof, no pit, rooms open (screenshots in the client block at the logged positions); record how the seabed ruins sit for brief #3 (ST-238) |
| SQ-META31-05 | PASS | [meta-structures] desert_temple_ruins at chunk [-281,-89]: anchor betterdeserttemples at -4496 120 -1424 + 3/3 small ruins at 50 to 75 blocks (badlands_structures x2, desert_structures), none on the anchor; jungle meta fitted 4/4 (judged by locate: found at... |
| SQ-META31-07 | PASS | wagon at -2003 72/78 1094: no box (witch_coven referenced, vanilla list), hut at -2013 84 1140: box witch_huts_full part swamp_hut -> witch 1; hut 24 and wagon 26 from the coven (ST-317 met, no spec conflict this boot) |
| SQ-SB-04 | PASS | 36 box lines name meta_tower_siege: anchor tower (towns_and_towers:pillager_outpost_forest, part box towers) and siege spot (illager_siege_weapons:catapult, part box vehicles); natspawn pillager 1492, vindicator 108, witch 33 |
| SQ-SB-05 | PASS | camp part (pillager_outpost_wooded_badlands) box meta_camps -> pillager/vindicator/witch/evoker; no box line with a philipsruins part (reject passed); natspawn evoker 3, pillager 355 |
| SQ-SB-06 | PASS | server half: box evoker ForgeData has box_spawn, no totem dropped (reject passed); control unmarked evoker dropped a totem (sb06-control-dropped-totem); mansion half stays client |
| SQ-MDL-02 | PASS | 27 checks passed |
| SQ-MDL-03 | PASS | 21 checks passed |
| SQ-MDL-04 | PASS | 33 checks passed |
| SQ-MDL-05 | PASS | squid 197 (170..230), glow squid 16 (10..35); listed drops sum 4172 incl. 213 squid (about 3960 fish/junk/treasure, 4000 rolls) |
| SQ-HCS-03 | FAIL | forest 10/123 chunks with a nest (0.08), old growth birch 1/51, birch 1/18: 12/192 about 1 in 16, below 0.1 to 0.25 (1 in 6); 13 nests all with leaves neighbor, but by_depth 0=12, 8=1 (one buried). Same low rate as r1203 (about 1 in 10): rate vs docs questi... |
| SQ-FF-26 | PASS | 19 checks passed |
| SQ-FTH-59 | PASS | 15 kill lines all killed=20; RECORD Herpad (scp_6108) flesh 154 plain / 225 Looting III / 215 Despoil III (doc about 160 / 280 / 280; 12-Dec-03 158/230/201) |
| SQ-PF-01 | PASS | recorded list full; not recorded names only deep launch-switch events; hooks line not-run list has no entity tick, random tick or AI goals |
| SQ-PF-02 | PASS | report perf/reports/server-20261212-115858-smoke.md: iron_golem 0.7/tick (24.1 ms longest), hopper block entity, per-dimension rows (minecraft:overworld), KubeJS handlers creativecommon:kubejs/...:49 |
| SQ-FN-02 | PASS | first river cell read terralith:gravel_beach (bad cell, 0 eggs), river2 cell read minecraft:river: salmon_eggs 70 kelp / 147 sea grass; shrimp warm kelp 73, lukewarm 59, ocean 78, cold 0, river 0; coral 48-79 only warm/lukewarm; nautilus 7-13 and heart 0-3... |
| SQ-FN-03 | PASS | junk 20, 12, 20, 15 of 400 rolls; river sea grass salmon_eggs 116, river kelp 49; ocean shrimp 151 and 69 |
| SQ-RD-26 | PASS | 15 checks passed |
| SQ-PG-01b | PASS | 7 checks passed |
| SQ-CM-09 | PASS | reg line names delightful:cantaloupe (Mini Cantaloupe, not hamimelon); count block=delightful:cantaloupe n=38 on sand 38 skipped_columns=0 |
| SQ-WCD-04 | PASS | census: farmersdelight:wild_cabbages 18 in 3 chunks (radius 400 world) |
| SQ-HOP-06 | PASS | 23 checks passed |

Counts: PASS 50, FAIL 4, BATCH-FAULT 3 (rerun queued), OWNER 1, INCONCLUSIVE 1, LOOK 1 (60 ids).

### Slice 4

Next 60 oldest (`perf/runs/r1212w5/plan.json`, 1 never run, last verdicts up to 2026-12-04 19:30; 26 steps). Prescreen
0 likely. Moved-key check (rows that edit `creativecompat-common.toml`): SQ-PS15B-24's `snowMobClimb` toml and reload
lines re-pointed to `creativeelements-common.toml` / `cdevreload elements` (w1_gameplay.qb 777-789, same cause as
SQ-PS15B-02, -05); the section's `golems cooldown` prep stays on the Compat toml, where `[golems]` still lives.

- 13:00 drive r1212w5 started (26 steps, 60 rows) while slice 3 is judged.
- 14:52 timer event: load 31 (another session's Gradle / javac build; not ours, left alone) and step 12 (w1_gameplay.qb,
  10 rows) failed: server not ready, Creative Common `NoSuchFieldError: ITEM_REGISTRY`. Cause: a parallel code
  session is rebuilding the jars, and prep_srv.sh swaps in each newer build: s10, s11, s12 each pinned a different
  creativeCommon (11:46, 14:43, 14:45), and s11 caught a broken mid-change build. Environment fix (rule 1, as r1211w2):
  snapshot of s12's 23 pinned own jars (14:45 creativeCommon, booted fine) in `perf/runs/r1212w5/jars/`; drive stopped
  at a row boundary and resumed with `OVERRIDEJARS` = the snapshot (14:55), step 12 retried on it. Every later slice
  uses the same snapshot. A `timeout 20` foreground resume probe was killed after 20 s while the setsid driver ran on;
  step 12 prep checked: its creativeCommon is the snapshot.
- 17:59 drive r1212w5 finished 26/26 (raw: PASS 20, FAIL 14, HARNESS 3, LOOK 23; many FAILs may be jar churn in steps
  s00-s10, judges told to check pinned.json against the snapshot). qclean --old + --all: 14.4 -> 28.2 GB. Three
  scratch-judge agents (s00-s08, s09-s17, s18-s25).

- 18:20 slice 4 judged (62 rows): PASS 37, FAIL 12, BATCH-FAULT 4, OWNER 3, INCONCLUSIVE 1, HARNESS 3 (2 product
  zeros). No FAIL fits a mid-change build (pinned jars checked; no NoSuchField / NoClassDef in s00-s25).
  Known product FAILs: SQ-VTD8-03 (5 pickles of 15), SQ-LGM-07 (omurice drops block + bowl, mod-updates #1),
  SQ-HH-1563 (hearth-and-harvest #7), SQ-WGE-04b (census false negatives), SQ-W3G-06 (Hostile Delight B12 Ghast Brew,
  B4 Collapsing), SQ-SRM-13 (no snow in rain), SQ-EFB-14 (server thread hang after forceload on the undead castle, the
  2026-12-03b EFB deadlock finding), SQ-W4W-06 (wild sugar cane, wild-crops #19). New: SQ-PS15B-24 (with
  `snowMobClimb=false` reloaded, the off cow still climbs onto the step: SnowLayers mobMove / SnowMobMixin, or vanilla
  step-up over the 0.75 collision, no control), SQ-SB-08 (no swamp_hut part box; the grid sits 15 blocks higher than
  on 2026-12-03: terrain changed or hut outside the grid, cause unproven), SQ-WGE-05b (7 of 10 villages with a
  waystone, accepted 8), SQ-WGE-14 (waystone count B 0), SQ-SALT-06 (`isRainingAt false` in plains after `weather
  rain`; passed 2026-12-03b), SQ-W4W-03 (no wild rice in the jungle sample; not in wild_crops.json, CR-52 expects it;
  no TODO row). BF-FIX: SQ-SRM-06 (one poppy melts about 1 in 3 per 60 s -> 16 poppies, w1_gameplay.qb; rerun
  queued `perf/runs/r1212w5/rerun.txt`). BATCH-FAULT, not simple: SQ-META31-03 (only witch caravan has hut 0/1),
  SQ-W4W-02 (natspawn in the snowy world spawns no cows), SQ-CS2-02 (`@superseded` 1.1.06 migration row).
  OWNER: SQ-WGE-01b (End sampler retired), SQ-EFB-03, -04 (side views). Fixed since last run: SQ-HH-1273 (hemp straw),
  SQ-HH-262, SQ-PS15-14, SQ-HH-307.

#### Slice 4 verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-05 / SQ-DDP-01 rerun (I1) | PASS | fresh world: [swaps] 44 lists, 49 removed ids, 50 merges, 1973 aliases; no removed-id-dropped line (expected on fresh world), no Unidentified mapping; Boot 0 world half not available here (same as prior runs) |
| SQ-VTD8-03 (Vintage -18, strict per slot) | FAIL | no line matches /verb=inv slot=7 item=vintagedelight:pickle\*15\b/; (a) 5 pickles slot 7; (b) 2,2,2 cucumbers + salt, nothing in slot 7; (c) 5 pickles only (wanted 15) after 3600 ticks; identical to r1121 and 2026-12-03 runs: product finding |
| SQ-SB-07 | PASS | unwrecked_pillager_ships box (pillager 3, vindicator 1, evoker 1, witch) at the ship near [-2832,10240] (18 lines); other located ships answer no box |
| SQ-SB-08 | FAIL | no line matches /box witch_huts_full of (minecraft:swamp_hut/creativeworldgen:meta/witch_coven, part minecraft:swamp_hut) -> \[minecraft:witch \d+ \(\d+-\d+\)\]$/; no line matches /creature at .*minecraft:swamp_hut.*minecraft:cat \d/ |
| SQ-FF-23 | PASS | 3 kubejs:incomplete_* muffin/cupcake items registered (SequencedAssemblyItem): blueberry_muffin, cranberry_muffin, sweet_potato_cupcake |
| SQ-LGM-07 | FAIL | no line matches /verb=break drops=largemeals:omurice_block:1 stacks=1\b/; PASS: servings state fits: servings=4 break drops block+bowl (2 stacks), servings=2 drops 1 bowl; row FAIL stays: full block drops 2 stacks, row wants 1 (known, TODO mod-updates #1) |
| SQ-HH-1232 | PASS | 2 checks passed |
| SQ-HH-1273 | PASS | bug fixed: bottom0 drops only immersiveengineering:seed:50, bottom4 drops straw:140 plus hemp_fiber (both checks ok) |
| SQ-HH-1563 | FAIL | both Test failed with MID_SUMMER, noon, bot beside stem, 15 s at tick speed 3000; known product bug (hearth-and-harvest #7, same as 2026-12-04) |
| SQ-HH-262 | PASS | 2 checks passed |
| SQ-FCB-01 | PASS | rdetail inputs: taco onion/roasted bell pepper, stuffing baked or sweet potato, vinegar 3 apple mash + mushroom, Caesar cabbage/tomato/cheese/bread/bowl; kelp cod recipes list only its own output |
| SQ-CS2-02 | BATCH-FAULT | reclassified from FAIL: judge r1212w5, 2026-12-12: stale 1.1.06 migration row, already @superseded (owner, 2026-11-18); expects '2 list file(s): 2 namespace move(s)' and 'minecraft:block: N id(s) remapped', log has 44 lists, 5 moves, 1973 aliases; needs a re... |
| SQ-PS15-14 | PASS | circuit_board x1 (components=3, design same) at end depot at t=1593, assembly seen 2/3 then done; depots wire_connector 8->6, resistor 8->7 (3 parts used); items=- stacks=0 loose; held-item NBT not printed by the probe |
| SQ-HH-307 | PASS | mum counts: white 2, yellow 4, orange 1, red 1, pink 4, blue 3 = 15 >= 8 |
| SQ-GFB-02 | PASS | falling blocks: 0 (no minecraft:falling_block line), gravel item count 3 (< 21); rows/SQ-GFB-02.shell.txt |
| SQ-WGE-01b (A1) | OWNER | End climate dump verb retired; no sampler output in this step; judge from SQ-WG30-E03 or owner |
| SQ-WGE-04b (A4) | FAIL | /\d+ false negatives \(prediction bug/ matched: [12Dec2026 14:18:55.086] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: [cwglocate] census done: 178619/178619 slot chunks, 4597 starts, 6725 misses, 4 false negatives (prediction bug: ; open lo... |
| SQ-WGE-05b (A5) | FAIL | count /\[cdevtest\] verb=count block=#waystones:waystones n=[1-9]/ = 7, wanted >= 8; open look 1: the villages with n=0 (accepted 2026-11-03: 8 of 10); right-click one waystone in a client session for the name screen (registered) |
| SQ-WGE-09 (A7) | PASS | first 4 locates (lost_soul_city, lost_soul_dungeon, rare_ruin, start_nether_ruin) are Could not find; later 4 found |
| SQ-WGE-11 (C4, C5) | INCONCLUSIVE | meta_shares: 10 starts, 0 wrong; decides lines for camp_siege (roll 0.626) and meteor (roll 0.380) prove those shares, great tower proven by table value + 0 wrong; no pre-change census file to compare camp/tower/meteorite counts within 15 % |
| SQ-WGE-14 (A6) | FAIL | count /\[cdevtest\] verb=count block=#waystones:waystones n=[12] on=(?!-/waystones:)\S+/ = 3, wanted == 4; open look 1: the `on` value of each count line (the waystone stands on ground blocks, not in a wall); 4 to 12 blocks from the ruin centre and the name... |
| AR-19 | PASS | 6 checks passed |
| SQ-MT-03 | PASS | 11 checks passed |
| SQ-MT-07 | PASS | 4 checks passed |
| SQ-PS15B-17 | PASS | 35 checks passed |
| SQ-PS15B-24 | FAIL | /CL off_out/ matched: [12Dec2026 15:07:29.005] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: [Not Secure] [Server] CL off_out; off cow (snowMobClimb=false, reloaded 15:06:58) Pos x 3245.74 y -59 = on the stone step like the on cows (3245.58,... |
| SQ-RPI-103 | PASS | first Pos y -56.009 (lava top, pool lava y -59..-57), after sneak y -59.0 (pool floor) |
| SQ-SRM-06 | BATCH-FAULT | rerun queued (16 poppies, `perf/runs/r1212w5/rerun.txt`); batch fault: the 2026-12-03 pass used 1 poppy |
| SQ-SRM-14 | PASS | hist=5:16,6:65,7:120,8:55 -> melted n=201: 7 59.7%, 6 32.3%, 5 8.0%, none lower |
| SQ-TN-11 | PASS | 5 checks passed |
| SQ-TN-12 | PASS | 3 checks passed |
| SQ-SRM-13 | FAIL | no line matches /verb=count .*n=[1-9]/; /SRM13 rain_falling/ matched: [12Dec2026 15:14:51.645] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: [Not Secure] [Falling Block] SRM13 rain_falling |
| SQ-SALT-01 | PASS | 15 checks passed |
| SQ-SALT-02 | PASS | 5 checks passed |
| SQ-SALT-06 | FAIL | no line matches /\[salttest\] PASS vintagedelight:salt in rain, open sky, stays/; no line matches /\[salttest\] (PASS salt:raw_rock_salt_block in rain, open sky, stays/FAIL salt:raw_rock_salt_block in rain, open sky, stays: now hearthandharvest:placed_rock_... |
| SQ-EFB-11 (log vs world) | PASS | vslog pairs recorded (log water/air vs probe water-max/over6): aquacultures_common 0/0 vs 0/0; forest_ruins:ruin_7 0/0 vs 0/0; village_plains 0/0 vs 0/0; mini_clock_tower 0/0 vs 0/0; fresh_watchtower 0/6 vs 0/0; pairs 5, flagged 0 (rows/SQ-EFB-11 (log vs wo... |
| SQ-EFB-14 (undead castle, new air limit) | FAIL | shell exit 1: / structure / chunk / logged water / air / probe water-below max / over6 / flag / /---/---/---/---/---/ pairs: 0, flagged 0; no line matches /\[cdevtest\] verb=under id=eugene:undead_castle/; INCONCLUSIVE: no probe ran: server thread silent af... |
| SQ-EFB-02 (air) | PASS | 10 checks passed |
| SQ-EFB-03 (air, mounds) | OWNER | side view needs a client or spectator bot; text: last 5 kept earth-fill lines all 0 mound columns, judge over6 0 on nonmineshaft/dungeon starts; no shot taken |
| SQ-EFB-04 (air, earthless pieces) | OWNER | side view needs a client; text: judge camp/ruin starts all over6 0 (ruin_cluster, ruin_scatter, forest_ruins:ruin_7, field_stone_ruins), gone: contradictions 0 |
| SQ-EFB-05 (water, lakes) | PASS | awk line: kept over 60:40: 0; kept 50:50 to 60:40: 0 (recorded) |
| SQ-EFB-06 (water, coast) | PASS | 11 checks passed |
| SQ-EFB-09 (earth, other grounds) | HARNESS | shell exit 1: biome minecraft:badlands: 0 of 86 starts; left out: minecraft:sparse_jungle 43, terralith:bryce_canyon 12, minecraft:wooded_badlands 10, terralith:rocky_jungle 5, terralith:brushland 4, terralith:lush; shell exit 1: biome terralith:volcanic_pe... |
| SQ-W2G-15 | PASS | 2 checks passed |
| SQ-W3G-03 | PASS | 12 checks passed |
| SQ-W3G-06 | FAIL | no line matches /name=efd .*health=16/; no line matches /name=efe .*health=14/ |
| SQ-W3G-08 | PASS | 2 checks passed |
| SQ-W3G-09 | PASS | 8 checks passed |
| SQ-W3D-12 | PASS | 19 checks passed |
| SQ-PF-13 | PASS | 3 checks passed |
| SQ-FDB-07 | PASS | 5 checks passed |
| SQ-RFX-02 | PASS | recipes 224 ONLY_BASE/385 ONLY_NEW vs baseline 2026-12-04, tags 197 block tag diffs, food 35 CHANGED: all trace to commits since 2026-12-04 (Compat block cut 613 blocks and D&D rose cut -> everycomp botania/myrtrees/quark + create_dd rose lines; D&D gilded rose... |
| SQ-META31-02 | PASS | cloud_cluster at [-227,-57]: 2 clouds (sky_temple x2); balloon_fleet [-84,97]: 5 balloons; cloud_balloons [-212,-85]: 2 clouds + 2 balloons (1-2 each); sky_village_islands [5,-60]: village y213, 5 sky_island at y 210-225, 25-60 blocks off, none inside; clie... |
| SQ-META31-03 | BATCH-FAULT | witch_cart_caravan [-19,217]: 2 wagons, hut 0/1 (optional 0-1, no short line; only one witch caravan in 300 s), so 'witch caravan has a hut' not shown by this sample; pillager_caravan carriages 3/3 and trader_caravan [-136,50] camps 2/2 + supplementaries:wa... |
| SQ-META31-06 | PASS | meteor_shower [-364,-118]: 2 ae2:meteorite craters in desert (desert_pyramid meta 140 blocks away at -5958 87 -1910); struck_monument [-269,235]: minecraft:monument at -4304 6 3759 with ae2:meteorite 8 blocks off at -4312 6 3751 |
| SQ-SVA-03 | PASS | 5 villages: beds 8/..., bell 1 each (orange/cyan/red beds >0 at all five boxes), addon house blocks [5,43,44,271,88], 5x Test passed (11,19,21,21,31); earlier village C fail not repeated |
| SQ-W4W-02 | BATCH-FAULT | reclassified from FAIL: agent judge r1212w5, 2026-12-12: natspawn on zztest snowy_plains spawns no cows (rabbit, moose, bison, raccoon, tusklin), #all=0 so the moobloom share has no sample; same fault as 2026-12-04; needs a biome with cows and few flowers (... |
| SQ-W4W-03 | HARNESS | shell exit 1: CR-52 jungle: wild rice: False |
| SQ-W4W-06 | HARNESS | shell exit 1: CR-48 beach: sugar cane: False |
| YMB-13 | PASS | 3 checks passed |

Counts: PASS 37, FAIL 12, BATCH-FAULT 4, OWNER 3, HARNESS 3, INCONCLUSIVE 1

### Slice 5

Next 60 oldest (`perf/runs/r1212w6/plan.json`, 1 never run, last verdicts up to 2026-12-06 20:11) plus slice 3's
reruns (SQ-FGD-15c, SQ-PF16-02, SQ-WGE-00b); 28 steps, on the snapshot jars (`OVERRIDEJARS` = `perf/runs/r1212w5/jars/`).
Prescreen 30 likely -> 1 (YMB-09, a client row the server drive skips): dead Compat paths with an Elements successor
re-pointed in IP.qb (5) and ip2.qb (3); fbb.qb `@@code` drops `kubejs/data/frostbittenbackport/kubejs` (removed when
Frostbitten went standalone, 9c9417f95). Moved-key check: no row edits the Compat toml.

- 18:05 drive r1212w6 started while slice 4 is judged.
- 19:43 timer STALL 13 min, slice 5 step 22 (csw.qb section 5, CSW-22): row log quiet since 19:27, server log since
  19:30 ("Can't keep up", 750 ticks behind; forceloads at chunk -102, 54). One jstack (`perf/runs/r1212w6/s21_jstack_
  1944.txt`): Server thread RUNNABLE in ChunkMap tick, JVM at 199 % CPU: generating far chunks, not hung. Waiting on.
- 20:49 drive r1212w6 finished 28/28 (raw: PASS 21, FAIL 18, HARNESS 4, LOOK 20); three scratch-judge agents (s00-s09,
  s10-s18, s19-s27). qclean --old 22.8 -> 26.5 GB.

- 21:20 slice 5 judged (63 rows). Product FAILs: SQ-IP-33 (tankard does not burn to ash: item_physics.md 162 says ash
  after 1 s, `item_physics_families.json` marks it fireproof: docs and data disagree; no row), SQ-IP-49 (lava with Fire
  Resistance not slowed, item-physics #20), CSW-24 (bare drift factor x1.59, code gives 1.5625), CSW-25 (chilly husk
  has a -0.15 slow modifier EffectRules does not give; FAST / attack modifiers missing on warm, hot, burning), CSW-45
  (leather boots + leggings bot in a 16-layer pile freezes, TicksFrozen 140; plan_cold_sweat 6.1 says protected),
  SQ-PF-43 (chest minecart not found by its tag before `/ccswap items`; same vanishing as 2026-12-06). HARNESS, known
  blockrunner #33: BR-99, BR-100 (golems in 4-layer snow take no damage), SRM-05. BATCH-FAULT not simple: YMB-02, -05,
  -09, -14 (client rows; moved to the client block), SQ-EF-14 (perf bot sends no move packets, the Shocked lock is a
  packet mixin), SQ-IP-35 (second fault), CSW-22 (target column in Terralith cave biomes), CSW-55 (chilly fish not
  slowed; docs and EffectConfig disagree: owner question). BF-FIX, rerun queued (`perf/runs/r1212w6/rerun.txt`):
  SQ-IP-50 (lava pool over the void -> stone floor at -64), CSW-10 (goat fur is `cold_sweat:goat_fur` since CS-47),
  SQ-ELB-17 (`#creativecommon:faraday_armor` also holds the 5 Dragon Loot pieces), SQ-ELB-18 (no `block_tags=` when
  none), FBB-04 (recipe is 2 snowballs + 2 ice). OWNER: SQ-IP-34 (hiss sound), BR-103, BR-104, CMP-54, SQ-PF-43 look.
  Slice 3 reruns SQ-FGD-15c, SQ-PF16-02, SQ-WGE-00b PASS. Owner questions: CSW-55 (should chilly water mobs be
  slowed? cod in the frozen-ocean tank read `creativeelements:hot` in mid winter), CSW-22 (depth curve meant for
  cave-free columns?), CSW-43 (target about 6, row says about +10: "up to 10"?).

#### Slice 5 verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-05 / SQ-DDP-01 rerun (I1) | PASS | fresh world: shell grep shows no 'removed id(s) dropped' line (expected); 49 removed ids listed at boot, no Unidentified mapping. Boot 0 half belongs to SQ-CDJ-11 |
| YMB-01 | PASS | 16 checks passed |
| YMB-05 | BATCH-FAULT | r1212 plan: client row (ymb_client.qb, do steps need capture driver) put in a server drive; rerun on a client; do needs the capture driver (qrun client on run_captures.py serve); do needs the capture driver (qrun client on run_captures.py serve); do needs t... |
| YMB-09 | BATCH-FAULT | r1212 plan: client row (ymb_client.qb, do steps need capture driver) put in a server drive; rerun on a client; do needs the capture driver (qrun client on run_captures.py serve); do needs the capture driver (qrun client on run_captures.py serve); do needs t... |
| YMB-02 | BATCH-FAULT | r1212 plan: id YMB-02 resolved to the client row in ymb_phase_b.qb (do steps need capture driver); the server row of the same id is in ymb_server.qb; rerun on a client, and plan needs per-file ids; do needs the capture driver (qrun client on run_captures.py... |
| YMB-14 | BATCH-FAULT | r1212 plan: client row (ymb_phase_b.qb, do steps need capture driver) put in a server drive; rerun on a client; do needs the capture driver (qrun client on run_captures.py serve); do needs the capture driver (qrun client on run_captures.py serve); do needs... |
| SQ-RSP-08 | PASS | 4 checks passed |
| SQ-W2FP-06 | PASS | 12 checks passed |
| SQ-W2G-09 | PASS | 7 checks passed |
| SQ-EF-14 | BATCH-FAULT | Shocked lock is a ServerGamePacketListener handleMovePlayer mixin (ServerGamePacketListenerShockedMixin); perf bot (BotPlayer) sends no move packets, so the bot walk is not blocked (reached dist 9.74). Needs a real client or a new probe: not simple (default... |
| SQ-IP-28 | PASS | read items=supplementaries:ash:16 (25 % of 64), timer checks passed |
| SQ-IP-29 | PASS | a0-a4 clear_shard 30-41, a5 dirty_glass:16; red pit dirty_glass:16 (allowed by @pass); after 14 s all dirty_shard 30-41: both paths |
| SQ-IP-30 | PASS | a2 dirty_glass_pane:32, other five clear_shard 29-49; b reads all dirty_shard 29-49: both paths |
| SQ-IP-31 | PASS | 4 checks passed |
| SQ-IP-32 | PASS | 3 checks passed |
| SQ-IP-33 | FAIL | count /\[cdevtest\] verb=items items=supplementaries:ash:\d+ stacks=/ = 1, wanted >= 2; no line matches /\] IPR D33 water bottle sank/; tankard read 2 s and 6 s after it formed is still brewinandchewin:tankard:1, no ash (item_physics.md: tankard leaves ash... |
| SQ-IP-34 | LOOK | open look 1: IP-34: a hiss each (sound, owner) |
| SQ-IP-35 | BATCH-FAULT | r1212 judge: second fault after the r1206 tp fix: bot pb35 read at 13268 112.2 12987.6 (not at the fire, 172 blocks up) 6 s after the tp; cause of the drift not proven in the log (Chilly only effect); not refixed (default 11, second fault); no line matches... |
| SQ-IP-49 | HARNESS | shell exit 1: IP49 water 0.0704 fire_res lava 0.0902 lava_vision lava 0.0705; FAIL: water 0.0704, fire resistance in lava 0.0902 (wanted < 0.6 x water), Lava Swimmer 0.0705; lava not slower than water, same as r1206 (0.0777); known, item-physics #20 |
| SQ-IP-50 | BATCH-FAULT | r1212 judge: arena had no floor (stone fill at y -65 is out of the world), cube Size 0 fell out (outOfWorld damage) before the Pos read; floor added at -64, rerun; no line matches /\] IPR M50 small on the surface/; mc0 died of outOfWorld (void under the lav... |
| SQ-PF-43 | FAIL | count /has the following entity data: "minecraft:chests/abandoned_mineshaft"/ = 0, wanted == 2; OWNER: profile part not driven here; row is a FAIL on the cart read (cart selector finds no entity even before /ccswap; scan counted 1 entity) |
| SQ-ELB-01 | PASS | 8 checks passed |
| SQ-ELB-04 | PASS | 8 checks passed |
| SQ-ELB-17 | BATCH-FAULT | r1212 judge s10-s18, 2026-12-12: stale expectation (BF-FIX in the row; rerun queued perf/runs/r1212w6/rerun.txt); no line matches /verb=tag kind=item tag=creativecommon:faraday_armor n=4 ids=(?=\S*immersiveengineering:armor_faraday_head)(?=\S*immersiveengin... |
| SQ-ELB-18 | BATCH-FAULT | r1212 judge s10-s18, 2026-12-12: stale expectation (BF-FIX in the row; rerun queued perf/runs/r1212w6/rerun.txt); no line matches /verb=tagsof id=creativeequipment:faraday_glove block_tags=\S+ item_tags=(?=\S*\bcurios:hands\b)(?=\S*creativecommon:faraday_gl... |
| SQ-EFB-10 (earth, the beard band) | PASS | desert slab: sandstone 64771, stone 9426 (sandstone/granite beside), dirt 751, sand 184, grass 0: native; plains/taiga slabs stone-dominant under mountain villages (natural rock), dirt 844 / grass 9; no shot, below-sea-level edge look not checkable |
| SQ-SALT-04 | PASS | raw_rock_salt_block count 441 before and 441 after 300 random-tick rounds (none dissolved); 5 patch_salt place lines |
| SQ-STRS-02 | PASS | nether pregen 4199/4225 chunks at 26-29 cps, overworld mean tick 4.1 ms, overall 5.4 ms, TPS 20.0; JFR saved 72 MB |
| SQ-STRS-03 | PASS | end pregen to 99.95% at 40-45 cps, overworld mean tick 3.9 ms, overall 6.3 ms, TPS 20.0; JFR saved 101 MB |
| FBB-04 | BATCH-FAULT | r1212 judge s10-s18, 2026-12-12: stale expectation (BF-FIX in the row; rerun queued perf/runs/r1212w6/rerun.txt); no line matches /verb=rdetail id=\S+ serializer=minecraft:crafting_shaped result=frostbittenbackport:ice_ball\*1 ingredients=minecraft:snow,min... |
| FBB-12 | PASS | 10 checks passed |
| CMP-54 | OWNER | restart or rejoin not driven here; owner check |
| BR-100 | HARNESS | shell exit 1: BR-100 bot y after the fall, 3 s later [-58.0, -58.0]; shell exit 1: BR-100 pig health 32 layers, stone, 4 layers [39.0, 40.0, 40.0] pig y in the pile -58.000400000000035; FAIL: moveto b100 reached ticks=369 dist=8.70 (0.0236 a tick, 0.47 bloc... |
| BR-102 | PASS | 6 checks passed |
| BR-103 | OWNER | fall speed in a pile is not timed server-side; owner or client check |
| BR-104 | OWNER | jump in a pile has no bot verb; owner or client check |
| BR-99 | HARNESS | shell exit 1: BR-99 walk ratios ['0.821', '0.431', '0.336'] want [0.953, 0.406, 0.3125] |
| SRM-01 | PASS | 7 checks passed |
| SRM-05 | HARNESS | shell exit 1: SRM-05 walk ratios ['0.792', '0.753', '0.721'] want [0.953, 0.906, 0.859]; shell exit 1: SRM-05 sprint ratios ['0.823', '0.785', '0.745'] stone bps 5.30 want [0.953, 0.906, 0.859] |
| SRM-38 | PASS | 5 checks passed |
| CSW-01 | PASS | csw01_cmp: main/item/world/client toml missing=0, no differs key; failed_to_parse_total=51 are other mods |
| CSW-06 | PASS | 6 checks passed |
| CSW-09 | PASS | 6 checks passed |
| CSW-25 | FAIL | no line matches /Value of modifier 6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5103 on attribute .* for entity c25fr is -0\.2/; no line matches /Value of modifier 6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5103 on attribute .* for entity c25co is -0\.2/; /Value of modifier 6f0b6a... |
| CSW-41 | PASS | 10 checks passed |
| CSW-45 | FAIL | /c45[cef] has the following entity data: [1-9]\d*$/ matched: [12Dec2026 19:12:54.102] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: c45c has the following entity data: 140; count /Found no elements matching TicksFrozen/ = 2, wanted >= 3; PAS... |
| CSW-10 | BATCH-FAULT | judge r1212w6, 2026-12-12: row still expected wardrobe:goat_fur; CS-47/CS-105 make cold_sweat:goat_fur the only goat fur; .qb rewritten; /cold_sweat:goat_fur:/ matched: [12Dec2026 19:15:09.781] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.Te... |
| CSW-12 | PASS | 6 checks passed |
| CSW-03 | PASS | 5 checks passed |
| CSW-16 | PASS | stalk bud age0 -> age1 -> age2 -> base+top section after 3 glowstone uses; locate found soul_sand_valley at 260 70 256; Chilled on c16 after soul sprout; natural stalks count left to owner |
| CSW-18 | PASS | 5 checks passed |
| CSW-23 | PASS | 6 checks passed |
| CSW-38 | PASS | c38 82.5 (tickwarp 200), c38b 60.0 in hoglin set: below |
| CSW-08 | PASS | winter: temperate ocean ice 0 -> 0 (cold/plain oceans do not freeze, weather.md 3.x); frozen ocean 138 -> 144; summer 144 -> 155, no melt: weather.md says frozen ocean patches freeze over and never melt, so consistent |
| CSW-22 | BATCH-FAULT | judge r1212w6 2026-12-12: column TX 0 TZ 0 at -416 32 416 sits in terralith cave biomes (deep_caves y32 and -16 read 32.5 cave, mantle_caves y-60 read 95.0 burning cave) so the plains depth curve is not read (row @fails names this); located lush caves at -2... |
| CSW-24 | FAIL | no line matches /drift x1\.56$/; PASS: Body 50.0 -> 42.0 in 100 ticks (8, about 7.8 = 5 s x 1.56); iron indoors x0.60 matches doc, leather x0.40; death reset is a client row |
| CSW-43 | PASS | values 5.983 (3 d desert) -> 5.969 after death (kept) -> 2.631 after 1 d snow: toward 0; magnitude 6 not 10 because target = share 0.5 x (surroundings - comfort center) capped at max 10 (ClothingRules.acclimationTarget); row text 'about +10' is the cap |
| CSW-55 | BATCH-FAULT | judge r1212w6 2026-12-12: row expects vanilla minecraft:slowness on the tropical fish; since the level-effect rework the fish carries creativeelements:chilly (Health 3.0, never damaged, cod no slowness). Whether chilly counts as 'slowed' is unclear (EffectC... |
| FBB-14 | PASS | 8 checks passed |
| CWG-14 | PASS | drift columns 31888 (1 in 1.5 chunks has a drift), wet 0, deep supports permafrost 497 / stone 508 / snow_block 146, no cryosol; 21 wall columns of 103041 (heights 14 to 31 layers, 2 to 4 blocks), cross-section dig stays CQ-CWG-12 |
| SQ-PF16-02 | PASS | 11 checks passed |
| SQ-FGD-15c | PASS | MF natural inky 26 morel 26 (common, with 38 mooshrooms), DF inky 8 morel 4 (rare vs 29 mooshrooms), MG morel 23; all three shell checks exit 0 |
| SQ-WGE-00b (step 3 to 5, all) | PASS | 1514 swaps in 117 templates, 0 worldgen problems in 270 files, waystone_ruins in ruins weight 1, no warn lines, moobloom check OK (38 spawn rules), END_DIVERS_PARSES |

Counts: PASS 37, BATCH-FAULT 13, FAIL 5, HARNESS 4, OWNER 3, LOOK 1 (63 rows).

Rerun-queued ids (`perf/runs/r1212w6/rerun.txt`): SQ-IP-50, CSW-10, SQ-ELB-17, SQ-ELB-18, FBB-04. Client-block ids: YMB-02, -05, -09, -14.

### Slice 6

Next 60 oldest (`perf/runs/r1212w7/plan.json`, 1 never run, last verdicts up to 2026-12-09 04:55; 50 server, 11
worldgen) plus slice 4's SQ-SRM-06 rerun; 35 steps on the snapshot jars. Prescreen 1 likely (CWG-16: its forceload is in
`zztest:snowy_slopes`, the prescreen checks only the overworld: false positive). Moved-key check: only SQ-SRM-06's
`golems cooldown` prep, correct on the Compat toml. Remaining after this slice: 54 out-of-date server ids, then the 193
wave 2 client ids and CQ-TT-07.

- 20:52 drive r1212w7 started while slice 5 is judged.
- 21:05 slice 5 judge s00-s09: `qbacklog.py` listed YMB-02, -05, -09, -14 (r1204y/ymb_client.qb, ymb_phase_b.qb) as
  server rows (ids without `CQ-`, same gap as r1210u's CSW client ids); they ran in the server drive without a capture
  driver: BATCH-FAULT, moved to the client block (`perf/runs/r1212s/client_rerun.txt`). YMB-02 also exists in
  ymb_server.qb (same id in two files). Slice 6 and the remaining plan checked: no client-phase files. Tooling gap for
  a later fix: qbacklog's client test should read the section's `@@phase` / file, not only the id prefix.
- 21:17 owner asked to wrap up: drive r1212w7 stopped at a row boundary after 5 of 35 steps (9 rows run); resumable
  with `qrun.py drive resume r1212w7` and `OVERRIDEJARS` set to the `perf/runs/r1212w5/jars/` snapshot. Check-in
  timers stopped; no game JVM left. Latest BATCH-FAULT and HARNESS verdict per id across r1212:
  `perf/runs/r1212w7/batch_faults_r1212.csv` (32 entries). RUNNER.md released 21:18.

#### Slice 6 verdicts (partial: steps s00-s04)

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-05 (SQ-DDP-01 rerun) | PASS | fresh world, swap lists parsed (44 files, 49 removed ids, 1973 aliases), no unidentified mapping |
| SQ-CDJ-12 | PASS | 21 members, 5 nested builds, all loaded; 371 ERROR lines, all third-party or worldgen (see 3.5) |
| CWG-15 | PASS | 1366 snow layers in the snowy_taiga box, no log or leaf supports |
| CWG-16 | PASS | 47 corpses in snowy_slopes, Frozen tag set, one warm piece; corpse caps still under Creative Compat |
| CSW-29 | PASS | grace 71920 -> 67080 -> 67000 after rejoin (not reset) |
| CSW-02 | PASS | 11 checks |
| CSW-07 | BATCH-FAULT | temperate plains mid_winter base prints 28.0, regex expects 32.5 (season blend, 34e008a67); docs disagree (3.5) |
| CSW-28 | PASS | 8 checks |
| CSW-54 | BATCH-FAULT | row expects slowness; plan_cold_sweat.md ruling gives mobs the player level effects (chilly / cold modifier) |

## 3. Hand-over (2026-12-12 21:20)

Results per part are in the verdict tables above; slice 6 is partial. Product findings are logged on their TODO rows
(marker `r1212`); this section lists what still needs a batch, tool or owner action.

### 3.1 Batch faults: row fixed in-run, rerun still pending

Not rerun because of the wrap-up. Queues: `perf/runs/r1212w6/rerun.txt` (SQ-IP-50, CSW-10, SQ-ELB-17, SQ-ELB-18,
FBB-04), `perf/runs/r1212w7` slice 6 (SQ-SRM-06, 16 poppies; not reached), `perf/runs/r1212s/client_rerun.txt`
(CQ-TT-07, indices +1).

### 3.2 Batch faults that need a rewrite (not simple, or a second fault)

| Id | Batch | What the rewrite needs |
|---|---|---|
| SQ-SPF-51 | SPF.qb | `useair` aim never reaches the source block; aim at the block face or use a fake-player `use` on the block |
| SQ-MELT-12 | MELT.qb | `randomtick` the lava cell (25 129 4), not the blue ice |
| SQ-OM-01 | r1203/w1_gameplay.qb | warp about 6500 ticks, or poll FermentTime instead of a fixed wait |
| SQ-PS15B-10 | PS15B.qb | Frostbitten conversion happens first: set `powderSnow=false` or probe before 22 s |
| SQ-PTH-02 | PTH.qb | razor wire lifts the z02r fixture; second fault, needs another layout |
| SQ-FGD-12, -13, -14 | r1201d/rows/FGD.qb | test squares are in the wrong biomes; use `/locate biome` coordinates |
| SQ-IP-35 | r1206/ip2.qb | bot drifts after `tp`; second fault; freeze or re-teleport before the read |
| SQ-EF-14 | r1205/S1_effects.qb | perf bot sends no move packets, and the Shocked lock is a packet mixin; needs a real client row |
| CSW-22 | r1206cs/csw.qb | column lands in Terralith cave biomes; pick a fixed surface biome |
| CSW-54, CSW-55 | r1206cs/csw.qb | rewrite checks per the CS-106 levels and EffectConfig (mobs get player level effects, not slowness); hurt level to confirm (3.5) |
| CSW-07 | r1206cs/csw.qb | mid_winter temperate base regex: 28.0 printed vs 32.5 expected; rewrite after the owner rules (3.5) |
| SQ-META31-03 | r1201d/rows/META31.qb | one witch caravan sample is too thin; a second sample or a changed pass rule |
| SQ-W4W-02 | r1204/w4_world.qb | snowy world spawns no cows; needs another world or a summoned control |
| SQ-CS2-02 | r1201d/rows/CS2.qb | superseded 1.1.06 row: retire |
| SQ-SPF-100 | bundles/c2/bundle_A1.qb | superseded by CQ-SPF-02: retire |
| CQ-IDS-06 | r1201d/rows/IDS.qb | `cdevdumpicons` is a client command: needs a capture-tool client-command step or `dumpIconsAtTitle` |
| SQ-PS15B-12, -14, -15, -16, -20, -22, -26, -27 | PS15B.qb | still name the Compat toml for keys moved to `creativeelements-common.toml` |
| SQ-MELT-24 | MELT.qb | `vanillaLightMelting` lines (MELT.qb:481, :498) still on the Compat toml |

### 3.3 Plan and tooling faults

- YMB-02, -05, -09, -14 are client rows (r1204y/ymb_client.qb, ymb_phase_b.qb) that ran in the server drive; YMB-02
  also exists in ymb_server.qb (one id in two files: rename one).
- `qbacklog.py` decides client vs server from the `CQ-` prefix only; it should read the section's `@@phase` and file
  (logged on generators-and-tests #37).
- Parallel code sessions rebuilding jars break `prep_srv.sh` mid-run (slice 4 boot crash): a long run should snapshot
  its jars and resume with `OVERRIDEJARS` (gotcha to add).

### 3.4 HARNESS verdicts on product zeros (feature looks wrong, not the batch)

SQ-W4W-03 (no wild rice), SQ-W4W-06 (wild-crops #19), BR-99, BR-100, SQ-SRM-05 (blockrunner #33), SQ-IP-49
(item-physics #20), SQ-EFB-09 (sample too thin).

### 3.5 Owner questions

SQ-PS15B-23, SQ-PS15B-24, SQ-PS15B-05, SQ-HCS-03, SQ-FGD-12m, SQ-BRA-03, SQ-WGE-05b, CSW-22, CSW-43, CSW-55, SQ-IP-33
(docs vs data in each; details in their verdict rows). From slice 6: CSW-07 temperate mid_winter base (28.0 in the
log, 32.5 in the TempParams table, 25 in CSW-81); CSW-54 whether chilly alone should slow mobs; 23 boot ERRORs
`[wild-crops] removed feature minecraft:rubber_tree_placement is still in minecraft:swamp/grove` (known?). Owner shots under `test_captures/judgement/`: CQ-CMP-14,
CQ-RB-01, CQ-IDS-02, CQ-IDS-03, CQ-IDS-04.

### 3.6 Not run

52 slice 6 rows (rest of r1212w7), slice 7's 40 out-of-date ids, the 193 wave 2 client ids, and the reruns in 3.1.
Side effect, not committed: a judge's `gen_structure_groups.py --check` rewrote
`kubejs/generation_scripts/worldgen/structure_group_estimates.md`, which was already modified in the tree.
