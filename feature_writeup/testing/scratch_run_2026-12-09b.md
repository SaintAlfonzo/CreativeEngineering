<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run r1209ff: never-run food and farming rows (2026-12-09)

Runner: main session, unattended (owner, 2026-12-09: "run without intervention, monitor resources, check for hangs").
Plan: [plan_scratch_food_farming.md](../plan_scratch_food_farming.md). Results: `perf/runs/r1209ff/`.

## 0. Performance capture

Perf session `r1209ff` (perf_session.sh), JFR on.

## 1. Scope

Taken: rows tagged `*/*/food` or `*/*/farming` with no result in any run doc or verdict file (NEVER), newest copy of
each id, not superseded. Lists: `perf/runs/r1209ff/never_server.txt` (334 ids), `never_client.txt` (242 ids).

- Server drive plan `perf/runs/r1209ff/plan.json`: 169 rows in 41 sections (qrerun.py).
- Left out of the drive: 152 ids that live only in old-format batches (no `@@section`, r1101 to r1116 ad-hoc rerun and
  probe files; `qrows.load` refuses them, so the driver cannot plan them), 11 superseded, 2 draft. The old-format
  rows run hand-driven only if time remains after the drive and the client pass.
- Not taken: NOT-RUN, failed, BATCH-FAULT, LOOK, OWNER, DEFERRED rows (owner, 2026-12-09).

The plan's table (639 server, 293 client) counted every open row; the NEVER-only count is smaller.

## 2. Tools

- `qrerun.py` index extended to `tools/scratch_query/batches/**` (newest copy wins, old-format files skipped); before,
  it saw only the removed rows dir and planned 4 of 334 ids.
- Rehearsal skipped: `qrehearse.py` picked 156 of 169 rows (every row is never-run), so it would be the whole drive.

## 3. Jars

`jarstamp.py pending`: 0 (2026-12-09 02:05). Own stamps at preflight: creativecommon 1.3.0+8b4d1399e.dirty-e83722
(2612090203), creativecompat 1.1.0+8b4d1399e (2612090133), creativecalendar 1.0.0+8b4d1399e (2612090133),
creativedelight 1.1.0+cd695690d.dirty-16ab41, creativebrewing 1.0.0+f0b616569.dirty-bc57fc, creativedevtools
1.0.0+cd695690d.dirty-a68478, creativeengineering 2.0.0+1593c4b4e.dirty-1ace15, backportedPowerGrid
0.6.2-ce-19.2-20+8b4d1399e.

## 4. Order

1. Server drive r1209ff, plan.json (169 rows, 41 steps), phase order from the rows.
2. Judge per step block (scratch-judge), batch-fault fixes and reruns (default 11).
3. Client pass on never_client.txt, if time remains (stop rule: under 2 h left at the step boundary).
4. Old-format server rows, if time remains.

## 5. Row map

Per row in the id lists above; TODO rows are logged at write-back.

## 6. After the run

Write-back (B5), hand-over (B6), RUNNER.md release (B7).

## 7. Run notes

- 2026-12-09 02:04 RUNNER.md claimed. check_all --fast: 1 FAIL, `test_lines` (another session's uncommitted
  plan_cold_sweat.md, known; not tooling of this run), carried on.
- 02:11 qclean --old freed 12.0 GB (28 -> 40 GB free). game_jvms.sh empty. Prescreen: 41 steps, 0 likely, 14 risk,
  21 stale (`perf/runs/r1209ff/prescreen.txt`).
- 02:11 perf session r1209ff open; drive r1209ff started detached (41 steps); scratch_timer and resource_watch armed.
- 02:20 Decision: the 152 old-format ids (`perf/runs/r1209ff/deferred_oldformat.txt`) are deferred, not rewritten:
  77 are `-R` / letter-suffixed rerun copies of ids that ran in their own runs, the rest sit in r1101 to r1116 ad-hoc
  files built on retired probes (`zq`, `sA_probe.js`, `hh_*_probe.js`) and old world dirs. Rewriting them is a row
  rewrite pass, not a run step.
- 02:45 judge 1 (steps 1 to 8, s00 to s07): PASS 9, FAIL 2, BATCH-FAULT 2. Not simple (no rerun queued):
  SQ-SHB-06 courier position sampled too late (redesign of sample timing); SQ-CR-42 CR-34 expects "drain" but
  CoffeeBushRemovedMixin breaks the coffee bush and merges drops to rusticdelight:coffee_beans (crops.md G14 and CR-34
  vs SQ-MG-22: docs and code disagree, product finding). FAILs: SQ-CR-41 weeds right-click removal not built (TODO
  crops #61 Planned); SQ-SHB-52 rabbit trap catches no chicken (mod-integration #44, SQ-SHB-08 passed 2026-12-03) and
  the courier stays 75 s after the sale (may share SQ-SHB-06's timing cause, unproven).
- 03:20 judge 2 (steps 9 to 16): PASS 4, FAIL 2, BATCH-FAULT 11 (9 fixed in r1205 C2_food, C2_kitchen, C2_oven,
  C2_server_play .qb and queued in `perf/runs/r1209ff/rerun.txt`; SQ-NE-01 emu gone before nesting, SQ-BM-08 needs
  section spawn-animals=true: not simple). BF-FIX SQ-FO-21 regex for kubejs:shapeless mortar plus a reject on the
  stale Tactical Fishing recipe; SQ-KT-30, -31 ids moved to creativedelight (same rename on client row CQ-KT-34);
  SQ-OV-01 one paper per muffin (OV-07); SQ-AE-03 reject scope; SQ-AE-04, SQ-AL-07 difficulty normal and night
  (peaceful server discards zombies); SQ-AE-05 hunger 0 so the bot does not regenerate; SQ-CAL-11 waitlog regex.
  Findings: SQ-FO-21 Tactical Fishing powdered sugar bucket recipe still present (removal in
  kubejs/data/creativedelight/kubejs/vintagedelight/recipes.js uses the pre-rename creativeengineering id);
  SQ-OV-02 oven takes 3 apples where OV-18 says 2; SQ-FO-20 smoker burned coal, egg uncooked after 700 ticks.
- 03:35 Pending steps scanned for the group A spawn-animals=false / peaceful discard (gotchas "Difficulty, spawning
  and mobs"): only SQ-RPI-109 (step 40, cow, wolf, husk) was exposed; the other sections set their own `@@prep`.
  BF-FIX SQ-RPI-109 (before the drive reaches it) and SQ-BM-08 (rerun queued): row-local `edit sed
  spawn-animals=true` + `restart` at the start and back at the end, `difficulty normal` / `peaceful` around the husk.
- 04:20 judge 3 (steps 17 to 22): PASS 19, FAIL 7, BATCH-FAULT 6 (all fixed in r1205 S1_cans, S1_food, S1_respite
  .qb, rerun queued; rerun.txt 16 ids). BF-FIX SQ-CN-09 can return overwritten by `item replace` -> count useitem
  lines; SQ-FDI-06 flat Speed expected, the ladder unlocks Speed at 6 (ladder.json, raspberry_pie.md 4) -> any effect
  after 7 foods (owner may want to confirm); SQ-RSP-17, -18, -22 kettle did not brew under tickwarp -> real-time sleep
  (cause unproven; if the rerun fails it is a KettleTankMixin finding); SQ-RSP-23 recipes output truncated -> per-type
  recipe reads. Findings: SQ-CN-12 canned cheese pizza nutrition 4 vs slice 3 (can_types.json vs food_values.js);
  SQ-HTD-05 ghast drops follow hostile_delight.md 2.6 (62 tentacles, 14 tears from 10) but D4 and HTD-04 say 0-2 and
  vanilla tear (owner question: which is intended); SQ-CORN-08 empty hand does not take back a placed corn popsicle;
  SQ-CORN-09 no MCA baby in 3 days (row's own owner question); SQ-RSP-21 Wither Roots kills with generic `wither`, no
  witherRoots death message; SQ-AL-12, -13, -20 kegs stay FermentTime 0 beside the heating cask, ice crate, cold
  blocks, IE and PneumaticCraft heat (only a coal-fed Create burner works; BnCHeatSources / KegBlockEntity suspected).
- 04:55 judge 4 (steps 23 to 30): PASS 29, FAIL 12, BATCH-FAULT 13 (10 fixed in r1205 S2_fungi_food,
  S2_g5_merges_jars, S2_nests, S2_vine_shearing .qb and queued: SQ-FGD-17, -19, -24, SQ-FF-35, SQ-LGM-16, SQ-MG-52,
  -57, SQ-PO-04, SQ-NE-06, SQ-VS-10; not simple: SQ-FGD-22, -23 pig pens out of reach and breed range), SQ-MG-54
  look INCONCLUSIVE. Findings: SQ-NE-02, -03, -04, -07, -08 duck, goose and hay nests stay empty, eggs and the golden
  egg land as items (LayEggInNestGoalMixin, GooseEntityEggLayerMixin, DropSpot, GoldenEggBlock); SQ-FGD-20 wolf does
  not go to the truffle dirt; SQ-MG-54 ice beside salt blocks does not melt (SaltBlockTicks); SQ-VS-12 shears on a
  wall vine leave air, not quark:cut_vine; SQ-FF-33 campfire turtle egg cooks nothing. Owner questions: hearty_lunch
  Nourishment 4800 vs 3600 (large_meals.md); VN-16 grape seeds 3 vs 1 (vinery.md); prepared sea pickle recipe
  replaced by oceanic_delight sea_pickle_slices (food_families.md); fungi_delight.md block count 17 vs 16; pufferfish
  can poison 2 / hunger 3 vs vanilla 1 / 2 (look).
- 05:00 Environment cause found for SQ-FO-20 and the furnace half of SQ-FF-33: a vanilla furnace or smoker placed by
  `setblock {Items:[...]}` loads CookTimeTotal 0, and cooking only finishes when progress equals the total, so it never
  cooks (Container.setItem sets the total). Both reclassified BATCH-FAULT; inputs now go in by `item replace block
  ... container.0` (C2_food.qb, S2_fungi_food.qb), reruns queued (rerun.txt 28 ids). Same pattern left in
  r1101/p1_server.qb and r1201d/rows/SSP.qb (not in this run). Gotcha to add at write-back.
- 05:25 judge 5 (steps 31 to 36): PASS 25, FAIL 6, BATCH-FAULT 18 (all fixed in r1205 S2_vinery_b, S2_vinery_b_set,
  S3_a_play, S3_b_play, S4_drafts, S4_food .qb and queued; rerun.txt 46 ids; SQ-VB-45, -53 fixed for their batch half
  and will still FAIL on the product half; SQ-POT-11, SQ-VB-55 hit points guessed). Findings: SQ-VB-47 red seeds do
  not grow grape leaves on a planted stem (PaleStemBlock); SQ-VB-45 apple press never makes honey bottle
  (ApplePressBlockEntity); SQ-VB-53 last grape juice drink loses the bottle (GrapejuiceBottleItem.finishUsingItem);
  SQ-DDP-09 Beef Stew on an oak fence support=false (BlockHelper.needSupport). Owner questions: SQ-CR-03 pineapple
  sapling on farmland (crop_tags.js adds farmland soils, crops.md CR-36 says sand only); SQ-FO-26 flavors give +2
  saturation, food.md says onion and void pepper add hunger (flavors.js); BBQ-10 cumin "heal 2" vs +2 saturation.
  Gotcha candidates: `pbot inv set` echoes a pbot.inv line (counts double); bot ActiveEffects unreadable by `data`
  (use `cdevtest player effects=`); block-entity ids differ from block ids (vinery:storage,
  another_furniture:planter_box); tickwarp reads land about 20 ticks late.
- 04:59 drive r1209ff FINISHED 41/41 (the driver set RUNNER.md idle; re-claimed). 05:00 rerun drive r1209ffr started
  from rerun.txt (46 ids, 17 steps, plan `perf/runs/r1209ff/rerun.plan.json`); the first start was refused by the
  runner claim (the driver claims RUNNER.md itself: set it idle first), then `drive resume r1209ffr`. Judge 6 on steps
  37 to 41 running in parallel; its new faults go to rerun2.txt.
- 05:10 judge 6 (steps 37 to 41): PASS 10, FAIL 1, BATCH-FAULT 1. SQ-RPI-109 PASS with the row-local spawn-animals
  restart (second Done 04:52:08). BF-FIX SQ-CM-44: `$OUT` unset in the row shell -> cwd-relative stamp
  (S4_misc.qb), queued in rerun2.txt. Finding: SQ-RPI-110 a standing bot with Lava Walker and Fire Resistance sinks
  to the pool floor (y -59.0; r1203 SQ-RPI-103 passed with the bot spawned 1 block lower); suspect
  LavaWalkerEffect.applyEffectTick after the sneak change 1932fdd23; a rerun spawned at -56 would tell a fall-in
  case from a general fault.
- 06:05 judge 7 (rerun r1209ffr steps 1 to 11, 28 rows): PASS 12, FAIL 6, BATCH-FAULT 10 (second faults, rule 11: not
  fixed again). The furnace fix worked (SQ-FO-20, SQ-FF-33 furnaces and smokers cooked; their FAILs are now the
  campfire halves). The kettle sleep did not: SQ-RSP-17, -18, -22 still no brew after real-time waits, while SQ-RSP-16
  (fill only) passes, so the kettle brew is a likely product finding (KettleTankMixin or the heat source). New
  findings: SQ-FO-20 egg on a campfire gives nothing (campfirecooking/fried_egg_from_eggs, `not mod_loaded
  incubation` condition); SQ-FF-33 ghast tentacle on a campfire nothing (hostiledelight recipes.js F.meatCook),
  arthropod furnace-only by design (miners_delight recipes.js 15: row @pass disagrees, owner question); SQ-FF-35
  placed shakshouka support=false and survives the counter break (as SQ-DDP-09); SQ-AE-04 Darkness amplifier 0, doc
  armor_effects.md says Darkness II (gear_effects.js 110, owner question); SQ-RSP-23 water and copper cup Create
  filling and emptying recipes not built (farmers_respite.md K12). Second faults: SQ-KT-30 basket not a container,
  SQ-AE-03 old creativeengineering effect id in the regex, SQ-AE-05 bot regenerates, SQ-AL-07 base read empty-handed,
  SQ-FDI-06 bot has no Raspberry Pie data, SQ-FGD-24 zoglin and orb in the count, SQ-MG-57 regex waits for the raw id.
- 06:07 rerun r1209ffr finished 17/17. Judge 8 (its steps 12 to 17, 18 rows): PASS 16, FAIL 2 (SQ-VB-45, -53, the
  expected product halves). SQ-ROLL-14 look text stale (S3_b_play.qb, "rises to 20"). 06:08 rerun r1209ffr2 (SQ-CM-44)
  started; 06:09 done, checks pass, its look (odd items in `now`) stays an owner read.
- 06:12 client pass: `run_captures.py serve --xmx 6G` (default world, client pid 1304288, log
  `perf/runs/r1209ff/serve.out`), then `tools/scratch_query/qclient_list.py perf/runs/r1209ff/client_plan.txt GAME
  perf/runs/r1209ff/client --skip-pair` (new tool: one `qrun.py client` per batch line; 239 rows in 52 files; pair
  files C2_oven_pair, C3_pair skipped: they need the client's own server). Client lint: only dead `@code` paths
  (CQ-GAP-02, CQ-POT-03, -04, CQ-RPI-83, -85, -87, CQ-BR-12), metadata only. `@@prep` lines of client sections
  (tomls, difficulty) do not apply on the integrated world.
- 06:29:51 CLIENT CRASH (product finding): `FoodList$FoodListNotFoundException: Player must have food capability
  attached` from Spice of Life's `TooltipHandler.onItemTooltip` (through the `solraspberrypie` FoodList mixin), while
  rendering the capture screen of CQ-OB-01. Sequence: CQ-LCA-04 pressed F3+T at 06:27:01 (resource reload, JEI
  restart); from then on the client player had no food capability; CQ-MXS-04's tooltip read threw it at 06:27:40
  (caught, row FAIL), and the next screen render crashed the client. Evidence `perf/runs/r1209ff/client/crash/CQ-OB-01/`
  (crash report, client log). Suspect: solraspberrypie FoodListMixin / Spice of Life cap on the client player after a
  resource reload. Not patched (run default 2).
- 06:30 Tooling fault: qclient_list.py went on through lines 18 to 52 against the dead client (the cdev_channel dir
  outlives it); qrun refused each ("capture driver not serving"), no verdicts written; empty RES dirs removed. Fixed:
  `--pid` liveness check and a stop on "driver not serving".
- 06:35 client relaunched (pid 1331009, `perf/runs/r1209ff/serve2.out`); resumed from OB.qb with
  `perf/runs/r1209ff/client_plan2.txt`; the two remaining batches that press F3+T (POT.qb, C1_crops.qb) moved to the end.
- 06:45 client judge 1 (first launch, 17 r1201d batches, 50 rows): PASS 2, FAIL 8, BATCH-FAULT 19, LOOK 21 (owner
  shots). Cascade: CQ-HH-101, -105, -106 `look from` y 101 put the eye inside the platform and x.5 was doubled, the
  survival player fell into the void, and the death screen made every later `screen close` time out (CQ-HH-204 to
  -601, SQ-CDW-04). BF-FIX in HH.qb, CNS.qb, FO.qb, KT.qb (whole-block look coordinates, eye y 102.6, KT-29 closer);
  17 ids in `perf/runs/r1209ff/client_rerun.txt`. Not simple: CQ-CDFL-01 (bucketless virtual fluids have no item for
  `jei_uses`). Findings: missing item models `creativedelight:item/seasoned/{ardent_sauce, chorus_sauce, ghost_pepper,
  glowing_sauce, ice, relish}` (SQ-MIN-05) and `hearthandharvest:item/pitchfork_throwing` (CQ-HH-201); CQ-HH-102 no
  "Intoxicating Drink" tooltip on blueberry wine, lemon wine, moonshine; CQ-SLT-02 no salt dust from the salt cauldron
  click; CQ-LCA-01 71 built compartment textures where the writeup says 68 (owner question); CQ-HH-202, CQ-LCA-05
  undiagnosed.
- 07:55 client judge 2 (second launch, 28 batches without client_tail, POT, C1_crops; 112 rows): PASS 5, FAIL 28,
  BATCH-FAULT 28 (14 fixed and queued in client_rerun.txt: look aims and hit points, survival for a bucket, a hover
  spec, an echo-doubled count, an expect prefix, a stack size; 14 not simple: CQ-RPI rows and CQ-RFX-03 call `/pbot`
  and server paths the integrated server lacks (need a pair or a rewrite), CQ-VB-44 hover on the JEI recipe screen,
  CQ-WT-05 greps a winemakerIntervalTicks key that the toml lacks), LOOK 51 (owner shots). SQ-TSY-02 never ran (empty
  RES): queued. Harness gap for the hand-over: the driver's `eat` step only detects a stack-count drop, so
  multi-serving cans and foods read "nothing eaten in 200 ticks" (CQ-FO-66, CQ-CN-01, CQ-CP-06, CQ-ROLL-13,
  CQ-FDI-06, CQ-RPI-07). Findings: CQ-AL-01 beer, vodka, bellini, wodka, aegis wine lack "Intoxicating Drink" (as
  CQ-HH-102), rotten flesh lacks "Disgusting Snack", permafrost lacks its cooling lines; JEI search finds canned rice
  rolls, canned raw crab and IW permafrost where can_parity.md excludes them (CQ-ROLL-12, CQ-CP-05, CQ-MG-51);
  sliceanddice:fried_chicken missing (CQ-FO-68); JEI tag search `$creativedelight:food_type/meal` finds 0 (CQ-FO-67);
  no "Placeable" on cheese_mold (CQ-VTD-02); dragon_helmet has no "When worn" (CQ-RFX-02); CQ-C3 crafting and
  smithing rows put items in the wrong slots (undiagnosed). Owner questions: winemakerIntervalTicks kept or removed
  (CQ-WT-05); farmersdelight:fertile_soil id (CQ-RFX-03); canned rice rolls intended (CQ-ROLL-12); 32 vs 31 Yuushya
  stonecutting uses (CQ-YMB-09).
- 07:46:05 SECOND CLIENT CRASH, same FoodListNotFoundException, this time with no resource reload before it: the
  tooltip of `delightful:animal_fat` in CQ-FO-73 (r1208/client_tail.qb); blubber and whale oil tooltips (not foods)
  read fine just before. So the client player can lack the Spice of Life food capability without F3+T, and any food
  tooltip then crashes the client. Evidence `perf/runs/r1209ff/client/crash/CQ-FO-73/`. The driver aborted CQ-ROLL-14
  on the stale heartbeat; qclient_list stopped at line 35 as designed.
- 07:55 third launch (pid 1420090, `serve3.out`): the 41 client_tail ids without a verdict, POT.qb, C1_crops.qb
  (`client_plan3a.txt`, RES `perf/runs/r1209ff/client/`), then the 32 client reruns (`client_plan3r.txt`, RES
  `perf/runs/r1209ff/client_r/`, separate so first verdicts stay).
- 08:13 third-launch list done (client_tail 41, POT 2, C1_crops 8). CQ-CR-07 aborted: its `/reload` after C1_crops'
  F3+T kept the client busy over the driver's 60 s heartbeat (it recovered 08:14:29); the rerun list then refused
  ("driver not serving") as designed. 08:15 client stopped (JFR dump `perf/runs/r1209ff/client_launch3.jfr`) and a
  fresh one launched (pid 1449282, `serve4.out`) so the reruns do not start with a client that went through F3+T;
  client reruns started 08:20. Client judge 3 on client_tail, POT, C1_crops running.
- 08:30 client judge 3 (client_tail 57, POT 2, C1_crops 4): PASS 5, FAIL 9, BATCH-FAULT 30, LOOK 20 (owner shots).
  BF-FIX in r1208/client_tail.qb: all 36 `look` steps were JSON arrays (the driver reads "x y z" strings: "bad step:
  null"), now strings with whole-block x/z and eye y 102.6; CQ-RPS-16, CQ-FDI-09 get a platform before
  `gamemode survival` (RPS-16's player died of the fall at 07:34:02 and the death screen cascaded into CQ-FO-72);
  CQ-RPI-103 creative inventory screen class, -104 decimal ms, -105 no [CHAT] prefix, CQ-PS15-06 "Durability: 64".
  Queued as `client_plan4.txt` after the reruns. Findings: food tooltips throw FoodListNotFoundException in CQ-FO-73,
  CNS-02, CQ-FF-12, CQ-OB-05, FF-18; CQ-RPI-100, -101, -102 tooltips show Apple Pie's "Food Diversity" lines, not
  Raspberry Pie's "Diversity: X (contributes Y)" (raspberry_pie.md 12.7); CQ-HTD-04 Hostile Delight renames absent
  (Green Eggs and Ham, Magma Gummy, Slime Gummy). Owner question: manasteel hoe 3x3 (CR-26) or 4x4 (crops.md table
  and game) (CQ-CR-04).
- **Client crash cause, likely:** both crashes followed a player death and respawn in the same client: launch 1 had the
  CQ-HH-101/-105/-106 void falls before the F3+T and the 06:27 first throw; launch 2 had CQ-RPS-16's fall death at
  07:34:02 before the 07:41:49 first throw. A respawned client player seems to lack the Spice of Life food capability,
  and the next food tooltip crashes the game: a real-player crash (die, then hover any food). Not yet reproduced in
  isolation; a two-step check (kill the player, respawn, hover bread) confirms it.
- 08:28 client reruns (32 ids, launch 4) done; a third occurrence: PerfEval "hit the ground too hard" at 08:22:57 (a
  rerun row), food tooltips threw from 08:26 (CQ-KT-32 onward). Launch 4 stopped (JFR `client_launch4.jfr`, log
  `client_r/client_launch4.log`). 08:31 launch 5, probe batch `tools/scratch_query/batches/r1209ff/foodcap.qb`:
  CQ-RPI-121 (kill with immediate respawn, hover bread) PASS; CQ-RPI-122 (kill, stay dead, hover bread) PASS, full
  tooltip with the Spice of Life line. So neither a respawn nor a dead player alone drops the capability; the trigger
  is still open (all three times a fall death came 4 to 8 min before the first throw). Finding stands as a client crash
  on food tooltips with an unknown trigger, evidence in `perf/runs/r1209ff/client/crash/` and the launch logs.
- 08:36 launch 6 (pid 1478616) runs the 26 fixed client_tail rows (`client_plan4a.txt`, RES `client_r/`).
- 08:50 client judge 4 (client reruns, launch 4): BATCH-FAULT 20 (second faults, not fixed again), LOOK 11 (owner
  shots), no PASS. CQ-FO-70 killed the player (fall, 20 damage, though position reads showed y 101 on the platform:
  fall distance from CQ-HH-101's void fall seems to carry over a `/tp`); after it the log has "no Raspberry Pie data
  (removed player)" and "Tries to send player pos packet to a removed player": the player stayed removed, no batch
  has a respawn step, and every later row (CQ-MJ-01, CQ-ROLL-12, CQ-KT-32, CQ-VTD-03, CQ-CORN-02, CQ-POT-11) ran on
  it. Look aims still miss (the driver adds 0.5 to `at` y; `at` y about 101.0 aims at a block top). SQ-TSY-02 is a
  pair row (`srv>` lines; DriverClient.cmd takes no side): needs `qrun.py pair`.
- **Client crash cause, revised:** a removed client player (dead, never respawned, after a fall death) has no Spice
  of Life food capability, and the capture driver went on rendering food tooltips for it. A test-setup cause: real
  play shows no item tooltips to a removed player. The 2-second CQ-RPI-122 probe read before the player was removed.
  CQ-FO-73, CNS-02, CQ-FF-12, CQ-OB-05, FF-18, CQ-MXS-04 reclassified BATCH-FAULT. Product side left: Spice of Life's
  TooltipHandler throws instead of skipping a player without the capability (low impact). Harness change for a later
  session: a respawn and fall-distance reset after every survival row, and a driver check that stops a batch when the
  player is dead.
- 08:38:43 launch 6 crashed: NullPointerException in Spice of Life `UIElement.render` (null element) while rendering,
  1 min after a fall death at 08:37:48 during CQ-RPI-104 (fall distance carried from an earlier survival row): the same
  dead-player state. Evidence `perf/runs/r1209ff/client_r/crash/`. 6 of 29 client_tail reruns had a verdict.
- 08:44 setup fix (test setup only): `tools/scratch_query/batches/r1209ff/setup.qb` row CQ-SETUP-R1209 sets
  `doImmediateRespawn true` in the capture world (persists in its save) so a death respawns at once; launch 7 (pid
  1493308) runs it, then the 23 remaining client_tail reruns (`client_plan5.txt`).
- 09:02 launch 7 done, but the setup made it worse: the player respawned over a spawn area the rows had cleared and
  fell again, 38 fall deaths in a loop; its 21 FAILs reclassified BATCH-FAULT (environment). The capture world
  (`~/.cache/ce_capture/game`, world flat_creative) keeps doImmediateRespawn true and a damaged spawn area: a fresh
  capture world is needed before the next client run. Client pass ended here (no clean world left to run on).
  Client stopped 09:05 (JFR `client_launch7.jfr`, log `client_r/client_launch7.log`); game_jvms empty.
- 09:08 perf session r1209ff closed and reported: `perf/sessions/r1209ff/summary.md`.

## 8. Final verdicts

Latest verdict per id over every RES dir of the run (`perf/runs/r1209ff/final_verdicts.json`, 397 ids):

| Side | PASS | FAIL | BATCH-FAULT | LOOK |
|---|---|---|---|---|
| server (169 drive rows + reruns) | 118 | 35 | 15 | 1 |
| client (239 planned, 228 run) | 15 | 42 | 64 | 107 |

Client LOOKs are owner shots (`test_captures/judgement/qrun_*`). Client FAILs from launches 2 and 3 not named in the
judge notes are automatic and unreviewed past judge 3; the BATCH-FAULT rows with a second fault need a rewrite pass.
Not run: 152 old-format server ids (deferred), 2 pair batches (CQ-OV-03, C3_pair: CQ-WL-20, CQ-BR-12, CQ-SRM-04,
CQ-VB-54, CQ-STL-07, CQ-FX-06), SQ-TSY-02 (pair row).

Per-row tables follow (server first pass, server reruns, client passes).

| ID | Result | Evidence |
|---|---|---|
| SQ-CDJ-12 | PASS | 21 members, 5 nested builds, none NOT loaded; ERRORs all third-party |
| SQ-VP-13 | PASS | 8 checks |
| SQ-SHB-04 | PASS | 4 checks |
| SQ-SHB-06 | BATCH-FAULT | courier sampled 4 s after placement, already moved; timing redesign |
| SQ-W2D-02S | PASS | 3 checks |
| SQ-MG-65 | PASS | peel, soil rules, EnderItems rewrite; WTHIT stem name client-side |
| SQ-TSK-41 | PASS | randomtick n=3, seeds and 2 tomatoes; pick-block client-side |
| SQ-CR-41 | FAIL | weeds stay age=7 after hand and hoe use (crops #61 not built); CR-20 look PASS |
| SQ-CR-42 | BATCH-FAULT | coffee bush broken and merged to rusticdelight:coffee_beans, row expects drain |
| SQ-SHB-52 | FAIL | rabbit trap no CaughtEntity (mod-integration #44); courier not gone after 75 s |
| SQ-BBQ-54 | PASS | skewer and sneak-use counts |
| SQ-MND-59 | PASS | 5 checks |
| SQ-VB-41 | PASS | 3 checks |
| SQ-DDP-08 | PASS | 5 checks |
| SQ-FO-20 | FAIL | smoker: egg still in slot 0 after 700 ticks, coal burned |
| SQ-FO-21 | BATCH-FAULT | mortar serializer kubejs:shapeless; fixed, rerun queued |
| SQ-KT-30 | BATCH-FAULT | basket id now creativedelight; fixed, rerun queued |
| SQ-KT-31 | BATCH-FAULT | rack and basket ids moved; fixed, rerun queued |
| SQ-NE-01 | BATCH-FAULT | emu gone, no nest after 12000 ticks; cause unproven |
| SQ-OV-01 | BATCH-FAULT | one paper per muffin (OV-07); fixed, rerun queued |
| SQ-OV-02 | FAIL | apple slot empty after the bake, OV-18 says 1 left |
| SQ-AE-03 | BATCH-FAULT | reject matched the later read; fixed, rerun queued |
| SQ-AE-04 | BATCH-FAULT | peaceful discards zombies; fixed, rerun queued |
| SQ-AE-05 | BATCH-FAULT | bot regenerated before the read; fixed, rerun queued |
| SQ-AL-07 | BATCH-FAULT | peaceful, waitlog and capture regexes; fixed, rerun queued |
| SQ-BM-08 | BATCH-FAULT | spawn-animals=false discards squid and dolphin; section prep |
| SQ-CAL-11 | BATCH-FAULT | waitlog regex missed `[time] preset`; fixed, rerun queued |
| SQ-VN-03 | PASS | 5 checks |
| SQ-VTD-01 | PASS | hoe 3x3, none replanted to 0, 11 cucumbers |
| SQ-VTD-02 | PASS | 7 checks |
| SQ-BN-02 | PASS | 5 checks |
| SQ-CN-08 | PASS | 8 checks |
| SQ-CN-09 | BATCH-FAULT | item replace overwrote the returned can; fixed, rerun queued |
| SQ-CN-10 | PASS | 5 checks |
| SQ-CN-11 | PASS | 5 checks |
| SQ-CN-12 | FAIL | canned cheese pizza nutrition 4, slice 3 |
| SQ-CORN-08 | FAIL | empty-hand use leaves placed_corn_popsicle |
| SQ-CORN-09 | FAIL | 2 villagers, no baby after 72000 ticks |
| SQ-FDI-06 | BATCH-FAULT | ladder unlocks Speed at 6; fixed, rerun queued |
| SQ-HTD-05 | FAIL | ghast drops follow 2.6 table, D4 and HTD-04 disagree (owner) |
| SQ-RSP-16 | PASS | 7 checks |
| SQ-RSP-17 | BATCH-FAULT | kettle idle under tickwarp; sleep, rerun queued |
| SQ-RSP-18 | BATCH-FAULT | same; rerun queued |
| SQ-RSP-19 | PASS | 5 checks |
| SQ-RSP-20 | PASS | 4 checks |
| SQ-RSP-21 | FAIL | death by generic wither, no witherRoots message |
| SQ-RSP-22 | BATCH-FAULT | kettle idle under tickwarp; rerun queued |
| SQ-RSP-23 | BATCH-FAULT | recipes output truncated; rerun queued |
| SQ-SHB-53 | PASS | hopper 2 emeralds, bin credit 4 |
| SQ-AL-11 | PASS | 8 checks |
| SQ-AL-12 | FAIL | FermentTime 0 beside cask, ice crate, liquid blaze burner |
| SQ-AL-13 | FAIL | FermentTime 0 beside 5 cold blocks |
| SQ-AL-14 | PASS | 10 checks |
| SQ-AL-15 | PASS | 11 checks |
| SQ-AL-16 | PASS | 12 checks |
| SQ-AL-17 | PASS | 5 checks |
| SQ-AL-18 | PASS | 7 checks |
| SQ-AL-19 | PASS | 9 checks |
| SQ-AL-20 | FAIL | FermentTime 0 beside coke oven, furnace heater, compressor |
| SQ-CBR-01 | PASS | 5 checks |
| SQ-CBR-02 | PASS | 8 checks |
| SQ-BOT-09, SQ-FGD-16, -18, -21, -25 | PASS | checks passed |
| SQ-CP-05, -06, SQ-MG-51, -53, -55, SQ-MJ-05, -06, -07, SQ-PO-03 | PASS | checks passed |
| SQ-NE-05, -09, SQ-TSK-04, -05, SQ-VS-09, -11, -13, -14, SQ-VN-04, -05, -06, -08, -09 | PASS | checks passed |
| SQ-FGD-17, -19, -24, SQ-FF-35, SQ-LGM-16, SQ-MG-52, -57, SQ-PO-04, SQ-NE-06, SQ-VS-10 | BATCH-FAULT | fixed, rerun queued |
| SQ-FGD-22, -23 | BATCH-FAULT | pigs out of reach or breed range; pen redesign |
| SQ-FO-20 (reclassified), SQ-FF-33 | BATCH-FAULT | furnace CookTimeTotal 0 from setblock NBT; fixed, rerun queued |
| SQ-FGD-20 | FAIL | wolf not at the truffle dirt after 300 ticks |
| SQ-FF-34 | FAIL | sea pickle cutting gives oceanic_delight slices (owner question) |
| SQ-LGM-15 | FAIL | hearty_lunch Nourishment 4800, doc 3600 (owner question) |
| SQ-MG-54 | FAIL | ice beside salt blocks unchanged in 60 ticks; look INCONCLUSIVE |
| SQ-NE-02, -03, -04 | FAIL | duck and goose eggs on the ground, nests empty |
| SQ-NE-07 | FAIL | golden egg as an item, nest empty |
| SQ-NE-08 | FAIL | FENCE_OK not logged |
| SQ-VS-12 | FAIL | shears on wall vine leave air |
| SQ-VN-07 | FAIL | stage-3 grape drops 3 seeds, VN-16 says 1 (owner question) |
| SQ-VB-42, -43, -44, -46, -48, -49, -50, -51, -54, -56, -59, -60, -61, -62 | PASS | checks passed |
| SQ-VB-45 | FAIL | apple press makes no honey bottle |
| SQ-VB-47 | FAIL | no grape leaves on a planted stem, lone stem refused |
| SQ-VB-53 | FAIL | last juice drink leaves no bottle |
| SQ-VB-52, -55, -57, -58, -63 | BATCH-FAULT | counts, targets, hit points, read windows; fixed, rerun queued |
| SQ-CR-01 | PASS | |
| SQ-CR-02 | BATCH-FAULT | both rows max out at 12 rounds; 4 rounds, rerun queued |
| SQ-CR-03 | FAIL | pineapple sapling plants on farmland (owner question) |
| SQ-FO-22, -23, -24, -25, SQ-FL-04 | PASS | checks passed |
| SQ-DDP-09 | FAIL | stew on an oak fence support=false |
| SQ-FO-26 | FAIL | flavors +2 saturation, no +2 hunger (owner question) |
| SQ-KT-32, -33, SQ-POT-11, -12, -13, SQ-ROLL-13, -14 | BATCH-FAULT | regexes, be ids, hit points, documented values; rerun queued |
| SQ-LB-04 | BATCH-FAULT | bot invulnerable; rerun queued |
| SQ-BBQ-14, -15, -17 | PASS | checks passed |
| SQ-ABD-06, SQ-BBQ-16 | BATCH-FAULT | smoker xp 0.35, quoted item regex; rerun queued |
| SQ-CM-44 | BATCH-FAULT | `$OUT` unset in the row shell; fixed, rerun queued |
| SQ-CBA-19, SQ-RPI-106, SQ-SY-22, SQ-RPI-107, -108, -109, -111, SQ-FDI-07, SQ-RPI-104, -105 | PASS | checks passed |
| SQ-RPI-110 | FAIL | standing bot sinks to y -59 in lava with Lava Walker |

Rerun r1209ffr (latest result per id):

| ID | Result | Evidence |
|---|---|---|
| SQ-FGD-17, -19, SQ-MG-52, SQ-NE-06 | PASS | checks passed |
| SQ-KT-31, SQ-OV-01, SQ-BM-08, SQ-CAL-11, SQ-CN-09, SQ-LGM-16, SQ-PO-04, SQ-VS-10 | PASS | checks and looks from logs |
| SQ-FO-20 | FAIL | smoker cooks now; campfire egg gives nothing |
| SQ-FO-21 | FAIL | Tactical Fishing powdered sugar bucket recipe still present |
| SQ-FF-33 | FAIL | furnaces cook now; campfire ghast tentacle and arthropod give nothing |
| SQ-FF-35 | FAIL | placed shakshouka support=false, survives the counter break |
| SQ-AE-04 | FAIL | Darkness amplifier 0, doc says II (owner question) |
| SQ-RSP-23 | FAIL | no water or copper cup filling recipes |
| SQ-KT-30, SQ-AE-03, -05, SQ-AL-07, SQ-FDI-06, SQ-RSP-17, -18, -22, SQ-FGD-24, SQ-MG-57 | BATCH-FAULT | second fault, rewrite later (kettle: likely product) |
| SQ-VB-52, -55, -57, -58, -63, SQ-KT-32, -33, SQ-POT-11, -12, -13, SQ-ROLL-13, -14, SQ-CR-02, SQ-LB-04, SQ-ABD-06, SQ-BBQ-16 | PASS | checks passed after the fix |
| SQ-VB-45 | FAIL | batch half works; press makes no honey bottle |
| SQ-VB-53 | FAIL | batch half works; juice bottle not returned |

Client pass (first launch, r1201d batches):

| ID | Result | Evidence |
|---|---|---|
| SQ-BBQ-13, CQ-HH-203 | PASS | checks passed |
| CQ-HH-102 | FAIL | no Intoxicating Drink tooltip on three drinks |
| CQ-HH-201 | FAIL | model hearthandharvest:item/pitchfork_throwing missing |
| CQ-HH-202 | FAIL | JEI page title "Recipes", no Stomping; undiagnosed |
| SQ-MIN-05 | FAIL | six seasoned item models missing |
| CQ-MXS-04 | FAIL | FoodListNotFoundException after the F3+T reload |
| CQ-LCA-01 | FAIL | 71 built textures, writeup 68 (owner question) |
| CQ-LCA-05 | FAIL | no magic_resistance effect read; undiagnosed |
| CQ-SLT-02 | FAIL | no salt dust from the salt cauldron click |
| CQ-HH-101, -105, -106, CQ-CSN-01, CQ-FO-61, CQ-KT-29 | BATCH-FAULT | look coordinates; fixed, client rerun queued |
| CQ-HH-204, -205, -206, -304, -401, -502, -504, -507, -508, -509, -601 | BATCH-FAULT | death-screen cascade; client rerun queued |
| CQ-CDFL-01 | BATCH-FAULT | virtual fluids have no item for jei_uses |
| SQ-CDW-04 | BATCH-FAULT | death screen up; boot check unverified |
| CQ-CBP-01, -02, CQ-CM-42, CQ-CS-07, CQ-CDFO-01, CQ-DRK-01, -02, -03, CQ-ABD-01, CQ-FDB-01, CQ-MRD-01, CQ-GAP-02, CQ-HH-103, -301, -302, -402, -405, CQ-LCA-03, -04, CQ-OB-01, -03 | LOOK | owner shots |

