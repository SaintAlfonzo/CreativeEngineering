<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-11: build and scratch test of six plans

**Type:** running record of the orchestrator session "Orchestrating feature builds and scratch tests" (owner request
2026-12-11 00:35, unattended). Row status lives in `todo.csv`; this file holds lanes, agent briefs' rules and the log.

## Scope

| Plan | Open build rows at start | Lane |
|---|---|---|
| [plan_item_physics_3.md](../plan_item_physics_3.md) | `jei-coverage #39`, `item-physics #26` | A (Creative Elements), first |
| [plan_cold_sweat.md](../plan_cold_sweat.md) | sections 9 to 11 rework and bug rows (temperature #37 to #62 and others), rows for the section 10/11 rulings still to write | A, second |
| [plan_shocked_electrified.md](../old_plans_need_execute/plan_shocked_electrified.md) | `electrified-blocks #11`, `#14`, `#16` (`#5` advanced mode and `#6` release blocker stay pinned) | B (Creative Engineering, Creative Common), first |
| [plan_dated_fixes.md](../plan_dated_fixes.md) | crops, seasons, wild crops rows; not `creativebrewing/publish #3` (outward-facing, owner only) | B, second |
| [plan_yuushya_backport.md](../old_plans_need_execute/plan_yuushya_backport.md) | none (all rows at Testing) | test only |
| [plan_creative_oxidation.md](../old_plans_need_execute/plan_creative_oxidation.md) | build finished (owner) | test only, first |

## Rules for every agent of this orchestration

- One lane per mod: an agent edits and builds only its lane's mods; a shared helper or dict edit in Creative Common is
  announced to the orchestrator first.
- Gradle runs wrapped in `flock` on `jar_archive/session_roles/orch_gradle.lock` (one build at a time machine-wide for
  this orchestration).
- Install only when `bash tools/scratch_query/game_jvms.sh` prints nothing; otherwise leave the jar built (scratch prep
  takes build jars newer than `mods/`).
- Unattended: no questions to the owner; a new open item gets the safe default, goes into the plan's decisions doc,
  and work continues.
- Git: every stage + commit + push runs under `flock jar_archive/session_roles/orch_git.lock` (agents share one
  index; 2026-12-11 a commit swept up another agent's staged files); check `git diff --cached --name-only` inside it.
- No game JVM from a build agent; scratch runs belong to the scratch agent only.

## Hand-over (2026-12-11, wrap-up on owner request)

Row status is in `todo.csv`; this is the owner's checklist. Scratch results: [scratch_run_2026-12-11.md](scratch_run_2026-12-11.md)
(wave 1), [scratch_run_2026-12-11b.md](scratch_run_2026-12-11b.md) (waves 2 to 3d, sections 9 to 14).

### Outcome per plan

| Plan | State |
|---|---|
| Item physics 3 | Finished (changelog bullet). IP-64, CQ-IP-64, IP-65 PASS after fixes. |
| Creative Oxidation | Finished (changelog family "Copper and Iron Aging"). SQ-OXD-19 merged nugget fix (startup script) in wave 3d. |
| Cold sweat | Built through the plan finish (Temperature and Snow bullet with sub-bullets; review them in the release pass). Held: `creative-split #5` (CS-34: another session's item physics files uncommitted). Art owed: `temperature #74` dripping overlay, `#26` icons. |
| Electrified | `#11`, `#14`, `#16` built; SQ-ELB-43, SQ-ELB-45 PASS; `#5`, `#6` pinned. |
| Dated fixes | Buildable rows built; block cut (`performance-and-server #45`) PASS; `creativebrewing/publish #3` left (outward-facing). |
| Yuushya | Nothing to build; YMB-15 FAIL (`mod-integration #166`, owner question). |

### Owner decisions waiting (defaults are built unless marked question)

Owner answers of 2026-12-11/12 (CS-121 to CS-153, CS-157 to CS-174), the new work they ask for and the items not yet
asked: [orchestration_2026-12-11_answers.md](orchestration_2026-12-11_answers.md).

- [plan_cold_sweat_decisions.md](../plan_cold_sweat_decisions.md): CS-122 to CS-148 (earlier), CS-149 to CS-162 (built
  readings; CS-157 freeze recipe differs from the CS-44 wording, CS-160 structure difficulty, CS-161 layers per shape),
  CS-163 to CS-167 (questions: heated water blend, honey heat, plastic 50.0 vs 41.25, iron floor 0, 30 untagged armor
  ids), CS-168 to CS-174 (CS-172: ice crystals on bare cave stone, look wanted).
- [plan_dated_fixes_decisions.md](../plan_dated_fixes_decisions.md): DF36 to DF51 (DF46, DF47 open questions; DF48 block
  cut survivors; DF49 small Dark Fire frames; DF50 honey/slime camo; DF51 jug fills on click).
- [plan_item_physics_3_decisions.md](../plan_item_physics_3_decisions.md) Q6 to Q8;
  [plan_creative_oxidation_decisions.md](../old_plans_need_execute/plan_creative_oxidation_decisions.md) D6 (merged
  nugget inedible); [plan_scratch_fixes_1210_decisions.md](../plan_scratch_fixes_1210_decisions.md) D1 (waffle stack
  taken whole); electrified SE-35 to SE-38; R33 to R45.
- Single questions: `potion-buckets #6` (tooltip 0:27 is the scaled lingering duration; recommended: fix PB-02 and
  section 2.4 of potion_buckets.md); CQ-FDI-06 (max health 24 from the Raspberry Pie ladder vs FDI-03 "10 hearts");
  116 Domum Ornamentum cactus ids in the cut list that the current jars do not register; CSW-21 region snow text.
- License flags in sources.csv for owner-named sources: Create 6.0.10 assets ARR, Create Deco 2.1.3 ARR, Design n'
  Decor MIT and ARR.

### Owner looks (shots, all checks of the row passed)

- Block cut PF-45: `test_captures/judgement/qrun_pf45_res4/`.
- Cold sweat client rows: `test_captures/judgement/qrun_r1211_csw_client_res/`.
- Oxidation: `qrun_r1211_oxd_new_res/`, `qrun_r1211_CQ-OXD-CAP_res/`, `qrun_rows_OXD_res/CQ-OXD-01_stages_1..4.png`;
  previews `feature_writeup/renders/oxidation_compare/` (coin_final, coin_outline_preview, fluid_family_1/2,
  createdeco_family, dndecor_family); fungal icon `feature_writeup/renders/fungal_icon/out/red_colony.png`.
- CQ-ELB-45, IP-64: `qrun_r1211_w2b_rows_res/`. Yuushya: `qrun_ymb09_rerun_res/CQ-YMB-09_stonecutter.png`. WE:
  `qrun_pair_res2/CQ-WE-37_*.png`, `CQ-WE-38_hud_*.png`.
- Wave 3a/3c client rows: `qrun_rows_HH_res/`, `qrun_r1208_client_tail_res/`, `qrun_r1205_C1_gear_res/`,
  `qrun_r1205_C2_misc_client_res/`, `qrun_r1205_C2_pots_res/`, `qrun_r1205_C2_food_res/`, `qrun_r1205_C2_jei_res/`,
  `qrun_r1205_C2_potions_res/`, `qrun_rows_CNS_res/`, `qrun_r1205_C2_kitchen_res/`, `qrun_r1205_C2_roll_res/`,
  `qrun_pair_res_c3r/` (all under `test_captures/judgement/`).

### Jars and files

- 13 jars built, not installed (`python3 tools/jarstamp.py pending`): installs were held while scratch runs used the
  build jars, and are left for the owner. Creative Common needs a restart (item_dict keys, block cut swaps, dummy swap
  mixin). Builds from the working tree include another session's uncommitted `ChangelogPanel.java` edit.
- Config edits this session (each copied to `configs_edited/root_config/`): `debugify.json` (MC-214147 off),
  `frostbittenbackport-common.toml` (ice caves off, icicle item), `creativedelight-common.toml` (seasonedOverlay),
  `coldsweat/item.toml`, `coldsweat/world.toml`, `creativeelements-client.toml`, `creativecalendar-common.toml`.
- Owner's enabled resource pack "Create Tweaks Compats.zip": copper_ingot.png removed (original in
  `configs_edited/resourcepacks/original/`, R37). `server_mods/witchmobility-1.3.2-1.19.2.jar` still present (mod left
  the pack 2026-12-10).
- check_all FAILs not from this orchestration, still open: comment_dates, tab_indent, iso_dates_docs (todo.csv),
  optional_ref_audit, test_perf_gen, test_perf_hooks, test_rp_ladder (rerun gen_rp_ladder.py), test_texturetools.
- `crops #67`: 23 `removed feature minecraft:rubber_tree_placement is still in <biome>` boot errors (remove id looks
  wrong). Third-party: redeco-1.5.0 shovel/hoe tag files fail to parse.

### Testing left

- Wave 3d (run doc section 14) PASS: CSW-21, CSW-56, CSW-66, FBB-05, SQ-FBB-15b (58 Parched), SQ-OXD-19, FBB-13
  server half (1194 crystals), SQ-TPF-13. Still FAIL: Hearth/Icebox never light (CSW-04, -40, -67; HotFuel burns but
  `lit=false`), CSW-88 (supercooled skin still freezes a warm body), CR-119 (0 cane on the same seed that gave 7 in
  wave 3b; suspected product fault). To judge: SQ-NP-01, SQ-MS-01 (row likely stale), SQ-MS-02.
- Retests queued, not run: CQ-HH-101, CQ-PO-01, SQ-RE-16 (new devtools jar).
- Rows still `@draft`: CSW-84, CSW-89 (no fixture in the writeup).
- Backlog: `qrun.py drive resume r1211w3db` runs the 21 ids it did not reach (listed in run doc section 14); about 149
  more server ids in `perf/runs/r1211w3db/backlog/plan.json` and 74 client ids were never taken.

## Log

Clock times are approximate (within about 10 minutes).

- 2026-12-11 00:45: started. Peer sessions: "Cold sweat plan and decisions" built nothing, hands over the build.
- 2026-12-11 00:50: peer "Scratch testing errors from last 48 hours" (plan_scratch_fixes_1210, role impl) has G4
  editing Creative Engineering, Common, Compat, Equipment and Elements, then G5 worldgen, G6 scratch tooling; it owns
  `electrified-blocks #12` to `#15`, `item-physics #20`, `#25`, `decor-and-framed-blocks #7`. Held here until it reports
  "G4 committed": those five mods and the Yuushya backport, the oxidation and Yuushya scratch run. This session is `plan`.
- 2026-12-11 00:50: lane A agent (item physics 3) told to hold development/ edits; lane C agent started on dated fixes
  crops and seasons (`crops #65` to `#68`, `wild-crops #18`, `seasons #4`; Creative Calendar).
- 2026-12-11 01:20: lane C done: `crops #65` to `#68`, `wild-crops #18`, `seasons #4` at Testing (e6a00355a, 03c931d04);
  Creative Calendar built, not installed; tests CR-112 to CR-119, WE-37, WE-38; defaults DF36 to DF41. Not staged:
  `texture_sources/ledger.csv` (generated, mixed with other sessions' changes).
- Tooling note: `game_jvms.sh` counts headless check harness JVMs (classpath under a `/tmp/tmp.*` dir) as game JVMs,
  so installs and the watch see false positives while checks run.
- 2026-12-11 01:50: peer reports "G4 committed" (ab44488e8); G5 (creativeWorldgen, kubejs worldgen, structures,
  earth fill) runs there until "G5 committed"; `electrified-blocks #14` is an owner question there. Lane A resumed;
  lane B started (`electrified-blocks #11`, `#16`); scratch wave 1 started (oxidation, Yuushya, crops and seasons;
  run doc scratch_run_2026-12-11.md). Peer asked to warn before G6 edits tools/scratch_query.
- Queued after G5: `performance-and-server #42` (block state cut, Creative Common mixins); after lane A: cold sweat
  rework (sections 9 to 11, rows for the 10/11 rulings to write).
- 2026-12-11 02:05: `electrified-blocks #14` handed to lane B by the peer with owner ruling 2026-12-11 (only a real
  shock blames the death). Peer "G5 committed" (b9f7136b9, 2509f031c). Scratch wave 1 = run r1211w1, ETA about 05:00;
  it pauses after its server drive (about 03:00) for the peer's G6 (tools/scratch_query, Steps.java, devtools jar),
  then resumes its client block on "resume". Doc pass started: crops.md bell peppers (CR-42, -47, -52).
- 2026-12-11 02:12: lane A item physics 3 done: `jei-coverage #39` (IP-64, client), `item-physics #26` (IP-65) at
  Testing, plan finished, changelog sub-bullets added (5c2c12604); Creative Elements built, not installed; Q6, Q7
  defaults. Lane A next: cold sweat rework agent started (rows for sections 10/11 first, then phases).
- 2026-12-11 02:15: doc pass done (2d05724dd): crops.md bell pepper and RD coffee wild rows, CR-42, -47, -52. For the
  owner: crops.md ~664 and ~924 still say bell pepper and coffee are "warm wet" (may be season types, not wild spawns;
  left unchanged).
- 2026-12-11 02:18: lane B electrified done (7851a5a67): `electrified-blocks #11` (R119), `#16` (R120), `#14` (R121)
  at Testing; tests ELB-43, ELB-45, SQ-ELB-43; Creative Common and Creative Engineering built, not installed; SE-35 to
  SE-38 defaults. check_all fails in other files: iso_dates_docs, tab_indent, test_lines, test_perf_gen,
  test_perf_hooks, test_rp_ladder, test_texturetools, comment_dates. Lane B next: `performance-and-server #42`.
- 2026-12-11 02:22: r1211w1 found `seasoning #37`: installed creativedelight-1.1.0.jar (bf9c46837) fails every boot
  without the new `[food] seasonedOverlay` key (List.of in defineInList, NPE in ValueSpec.test(null)); the owner's
  config lacks the key. Sent to the peer (owner of Creative Delight, G2) to fix and install.
- 2026-12-11 02:30: peer fixed `seasoning #37` in code (CDConfig Arrays.asList) and added `seasonedOverlay = "last"` to
  config/ and configs_edited (owner's game boots on the old jar). Its Creative Delight build failed on Creative Common:
  lane B's new EveryCompatCutMixin lacked Every Compat on the compile classpath; fixed by a compile-only copy in
  development/creativeCommon/libs/ (untracked); Common builds again; peer told to build and install Creative Delight.
- 2026-12-11 02:45: cold sweat agent 1 stopped at its context budget (6ba95d670, 367b4b1e8): 46 rows written for
  sections 9 to 11, build order R1 to R8 in plan section 12; R1 part 1 at Testing (`corpses #10`, `temperature #39`,
  `#60`, `#42`, `#46`, `#40`; tests CMP-54, -55, CSW-64 to -66, FBB-07b); CS-122, CS-123; Creative Compat and Creative
  Elements built, not installed. Cold sweat agent 2 started at R1 rest (`blockrunner #33`).
- 2026-12-11 02:55: lane B `performance-and-server #42` built (54bc4e4e7; todo rows 3fb1b83cc): 613 Every Compat
  blocks cut by mixin, swaps for all, the 9 placed Workspace ids mapped; tests PF-41 (pass) to PF-45; DF42 to DF44.
  Creative Common needs `development/creativeCommon/libs/everycomp-1.19.2-2.5.36.jar` (untracked) to compile. Lane B
  next: `performance-and-server #44` (D&D rose wood). Scratch wave 2 must cover PF-42 to PF-45 and the electrified and
  cold sweat jars built after wave 1's prep.
- 2026-12-11 03:01: cold sweat agent 2 done (379570d2a): R1 part 2 at Testing (`blockrunner #33`, `corpses #11`,
  `temperature #38`, `#47`, `#44` and `#45` test fixes); CS-124 to CS-126. `temperature #37` and `#43` need a scratch
  rerun first (FBB-05; crevasse placement check): wave 2. Cold sweat agent 3 started (`mod-integration #127` onward, R2).
  Peer: `seasoning #37` fixed (b8d5a7876) and installed; G6b committed; G6a waits for "G6 go".
- 2026-12-11 03:07: lane B `performance-and-server #44` built (1390bba63, bcf913d11): D&D rose wood and Rails rose
  tracks cut (541 + 228 states), tag/recipe/loot filters, 28 swaps; fixed #42's dead removed_woods dict pairs; tests
  PF-120 (pass) to PF-124; DF45. Follow-ups: CD compost generated scripts (asked the peer), #42 Handcrafted item-only
  swaps for the other cut woods, Every Compat rose -> cherry vs D&D rose -> oak (owner look). Wave 2 must cover
  PF-42 to PF-45, PF-121 to PF-124.
- 2026-12-11 03:08: HOLD: Creative Common is not installed into mods/ by anyone until scratch wave 2 passes
  PF-42 to PF-45 and PF-121 to PF-124 (the committed block cut swaps 71 placed blocks in the owner's Workspace save on
  first load). Peer agreed to build-only for its `hearth-and-harvest #18` item_dict key (asked). Lane B follow-up
  agent started (CD compost regen with the peer's ok, Handcrafted item-only swaps, rose cherry/oak decision item).
- 2026-12-11 03:13: block cut follow-ups (8c47f1209, 8b29827a4): 35 Handcrafted item-only swaps; DF46 (rose
  and other cut woods: kept wood vs oak) and DF47 (Every Compat boards still register) open for the owner; compost
  regen not possible from the old dump. Fix agent started: 12 dead merge pairs in removed_woods.js, compost generator
  skips cut ids. `seasoning #37` retest PASS in r1211w1, set Complete by the peer; peer committed e1611b6f4 (item_dict
  key), Common built, not installed (hold).
- 2026-12-11 03:15: cold sweat agent 3 done (bb0ea6e05): `mod-integration #127` (SRM-12 test fault, rewritten),
  `#128` (winter thunder mixin; SRM-26, -36), `biomes #23` (drift fixes; CWG-12, -13, DriftMathTest 126/126); CS-127,
  CS-128; Creative Elements and Creative Worldgen built. Agent 4 started on phase R2 (armor and insulation rework).
- 2026-12-11 03:21: lane B fix done (84412534c, fb1e21e94, 51c9ee672): 12 dead removed_woods pairs and keys gone,
  compost generator skips cut ids. Lane B next: Creative Oxidation Planned rows with owner rulings (`mod-integration
  #147`, `#152`, `#153`, `#156` to `#159`, `metal-and-materials #2`); `generators-and-tests #66` waits for G6.
- 2026-12-11 03:36: cold sweat agent 4 done (7a8fb2c3a, 815f148b3): R2 part 1 at Testing (`temperature #54`,
  `#70`, `#67`, `#58`, `#41`, `#90`, `#59`, `#64`, `#50`; CSW-36 to -39, -67 to -70, -H01, -H03); CS-129 to CS-131;
  14 new item_dict tag keys (Common rebuild needed, install held). New check FAIL `test_nch_blueprint` to trace.
  Agent 5 started on R2 part 2 (`temperature #55` onward).
- 2026-12-11 03:38: oxidation agent 1 stopped at budget (9b8120f0b, 5f9a02230): `#156` breakDrops, `#153` lamp
  light, `#152` folding door partials (product) and capture placement (batch), `#158` 7 Create 6.0.10 copies (content
  landed in cold sweat commits 7a8fb2c3a, 815f148b3 by an index race -> git lock rule). `test_nch_blueprint` FAIL comes
  from #156 (aging.js stagedItemsObtainable). Oxidation agent 2 started: blueprint fix, `#159`, `metal-and-materials #2`,
  `#157`, `#147`.
- 2026-12-11 03:39: r1211w1 server drive done, runner paused; "G6 go" sent to the peer (asked to use orch_git.lock too).
- 2026-12-11 03:51: oxidation agent 2 done (f28ed6167, 9a07ca353, 3f39ca7bc, 528934ed8, b27ea869f): rows #152,
  #153, #156, #158 to Testing; `#159` (Create 6 ingot via KubeJS, ingot removed from the owner's enabled Create Tweaks
  Compats.zip, original in configs_edited/resourcepacks/original/; CQ-OXD-46) and `metal-and-materials #2` (SQ-OXD-19,
  CQ-OXD-47) at Testing; R33 to R38. Owner review: the resource pack zip edit (R37). Oxidation agent 3 started (`#157`,
  then `#147`).
- 2026-12-11 04:00: cold sweat agent 5 done (86db4c334): `temperature #55` insulation kinds, `#56` sewing table,
  `#51` JEI tab at Testing (CSW-71 to -74, -H02); Cold Sweat's insulation lists emptied in config/coldsweat/item.toml;
  CS-132 to CS-134. Agent 6 started at `temperature #57`.
- 2026-12-11 04:06: oxidation agent 3 done (696b3d257, b931ce4b5, 079f03b56): `#157` coins at Testing (CQ-OXD-36,
  -44; loose coin item-only target R39); `#147` coin family only (R40). Owner: Create Deco 2.1.3 declares All Rights
  Reserved (owner-picked source in R25, R30); preview feature_writeup/renders/oxidation_compare/coin_final.png.
  Oxidation agent 4 started on `#147` with a license gate per upstream source.
- 2026-12-11 04:09: peer "G6 committed" (cf911a887; creativedevtools 1.0.0+696b3d257 installed); runner resumed
  its client block. Wave 2 adds the peer's reruns on the fixed driver: client CQ-CR-07; CQ-FO-66, CQ-CN-01, CQ-CP-06,
  CQ-ROLL-13, CQ-FDI-06, CQ-RPI-07; CQ-FO-70, CQ-CORN-02, CQ-ROLL-12; CQ-HH-101, -105, -106, -204, -206, -304, -601,
  FF-16, PL-10, CQ-CSN-01, CQ-KT-32, CQ-POT-11; CQ-RPI-100, -101, -102; CQ-JC-06, CQ-CDFL-01; pairs SQ-TSY-02 and the C3
  pair files; server SQ-CORN-09, SQ-NP-06.
- 2026-12-11 04:14: peer finished plan_scratch_fixes_1210 (6c7cc5588), now role plan, no more builds or JVMs; hands over its wave 2 reruns and the held Creative Common install (with `hearth-and-harvest #18`). FAILs in its rows are logged on the rows for the owner.
- 2026-12-11 04:21: oxidation agent 4 done (1de76cddd): `#147` simple Create copper family (18 Create 6.0.10
  copies, CQ-OXD-48; R41). Owner: Create 6.0.10 assets are All Rights Reserved (code MIT); owner-named source R25/R26;
  sources.csv rows ~423-433 wrongly say MIT (agent 5 fixes). Agent 5 started: fluid machine family.
- 2026-12-11 04:30: oxidation agent 5 done (47df613c9): `#147` fluid machine family (43 Create 6.0.10 textures,
  93 models, 36 Create: Oxidized aged copies; CQ-OXD-49; R42); sources.csv license text fixed; previews
  fluid_family_1.png, fluid_family_2.png. Agent 6 started: Create Deco 2.1.3 targets, then Design n' Decor (R27).
- 2026-12-11 04:33: cold sweat agent 6 done (46ef4d58c): R2 finished (`temperature #57`, `#52`, `#53`, `#61`
  names, `#62`, `#89`, `#71`; CSW-75 to -80, -H25 to -H27); CS-135 to CS-137; item_dict key i.wardrobe_silk (Common
  rebuild needed). Art: Heat Immunity icon interim copy. Agent 7 started on R3. Disk 17 GB free.
- 2026-12-11 04:39: oxidation agent 6 done (577f6d935, 0ab12754e): `#147` Create Deco family (21 copies, CQ-OXD-50,
  R43; preview createdeco_family.png). Agent 7 started: Design n' Decor R27 (blockstate remap), then plan finish.
- 2026-12-11 04:58: oxidation agent 7 done (f651956aa): `#147` Design n' Decor family (2.2b art on 0.4 states, R44;
  CQ-OXD-51; preview dndecor_family.png); `#147` at Testing. Next: `generators-and-tests #66` and the plan finish.
- 2026-12-11 05:02: memory tight (r1211w1 pair server 2.5 GB + client 4.7 GB, Gradle daemon 2.2 GB; swap 10 GB, 3 GB available, PSI some 18%): build agents gate gradle on MemAvailable >= 4 GB and run `gradlew --stop` after each build.
- 2026-12-11 05:05: memory recovered (10.8 GB available). Cold sweat agent 7 done (c8e0227bd, 63a03835c, b612c375c):
  R3 at Testing (`temperature #65`, `#66`, `#63`, `#72`, `#91`, `#73`, `#77`, `#88`; CSW-81 to -88, -H28 to -H33);
  `#74` logic only (overlay art owed); CS-138 to CS-141. Agent 8 started: `#75` in Creative Brewing (peer done with
  it), then R4.
- 2026-12-11 05:08: scratch wave 1 r1211w1 done (bc35a924c, 8e3161713): crops PASS 6, FAIL 2 (CR-112, CQ-CR-112 ->
  `crops #69`), INCONCLUSIVE CR-119, WE-37 deferred; Yuushya YMB-15 FAIL (TNT drops Text Blocks; owner question
  `mod-integration #166`); oxidation server rows all PASS; owner LOOKs CQ-OXD-01, CQ-YMB-09, CQ-WE-37, CQ-WE-38
  (shots under test_captures/judgement/). Wave 2 (r1211w2) started: block cut first, then electrified, item physics 3,
  oxidation, cold sweat, peer reruns, wave 1 leftovers. `crops #69` fix agent started.
- 2026-12-11 05:14: Creative Oxidation plan FINISHED (46d2094dd): `generators-and-tests #66` Oxidized Test world
  type (OXD-20, SQ-OXD-20, R45), writeup and test list (OXD-17 to -20), changelog family "Copper and Iron Aging"
  rewritten; Creative Devtools built, not installed. Left for the final doc pass: OXD-17 to -20 lines in
  user_checks.md; aging.js header count (32 -> 37 items). Audit: no todo.csv row was dropped by today's commits (15
  rows exist only in the working tree, uncommitted intake). Lane B is idle (no open buildable rows outside lane A).
- 2026-12-11 05:21: cold sweat agent 8 done (4c2b79b98, 2e22108b3): `temperature #75` (kegs and Vinery on the pack
  scale, Creative Brewing; CSW-89, -H34), R4 `#68` HUD, `#69` thermometer gauge (CSW-90, -91, -H35); CS-142, CS-143;
  Creative Brewing and Creative Elements built. Agent 9 started at R5 (`temperature #76`).
- For the owner: configs_edited has two layouts: 14 files under `configs_edited/root_config/config/` (since 2026-11-18;
  today's creativeoxidation-common.toml and ftbquests terrain.snbt joined them) while tools/design_rules_audit.py
  expects `root_config/<path without config/>`; several of those differ from the live file. Not changed here.
- 2026-12-11 05:23: `crops #69` fixed (2360c7e92): sunflower seeds typed warm dry; retest CR-112, CQ-CR-112 added to wave 2.
- 2026-12-11 05:36: cold sweat agent 9 done (c8b713a9d, 988d274bf): R5 part 1 at Testing (`temperature #76`,
  `#78`, `#79`, `#82`, `#83`, `#48` test fault; CSW-56, -57, -59, -92 to -95, -H16, -H17, -H20, -H36, -H37); CS-144
  to CS-146. Agent 10 started: R5 rest (`#81`, `creative-split #7`, `#85`, `#80`), then R6 onward.
- 2026-12-11 05:39: r1211w2 block cut: PASS PF-42, PF-43 (27,809 states, 511 blocks), PF-121, PF-122 server,
  PF-124; FAIL PF-44, PF-123 (survivors cut/unregistered: cherry_drawer, cherry_cabinet; Domum cactus placeholders) ->
  `performance-and-server #45` (high). Common install stays held. Lane B fix agent started; retest after.
- 2026-12-11 05:49: lane A ports the four Witch Mobility hats into Creative Elements per CS-75 (mod left the pack 2026-12-10) with save swaps. For the owner: server_mods/ still holds witchmobility-1.3.2-1.19.2.jar.
- 2026-12-11 05:53: cold sweat agent 10 done (1c0f741b2, 732c6c6cf): `creative-split #7` Parched (FBB-15, -H01,
  CSW-57), `temperature #81` witch hats ported with swaps (CSW-96, -H36; Creative Elements now needs GeckoLib 3, present
  in mods/); CS-147, CS-148; Frostbitten Backport and Creative Elements built; Common rebuild needed for the hat keys.
  Agent 11 started (`#85`, `#80`, R6 onward).
- 2026-12-11 05:57: lane B block cut fix done (dc8f2cece, 59b893a30; DF48): dead cherry survivors -> Quark azalea,
  new `GameDataDummySwapMixin` hands save dummies back to the swap lists, `gen_block_cuts.py --check` rejects
  unregistered or cut survivors. Common 1.3.0+988d274bf.dirty-0c9162.2612110543 built, not installed. Runner asked
  to retest PF-44 and PF-123 (first boot of the new mixin; a start crash points there).
- 2026-12-11 06:05: cold sweat agent 11 done (c979c3d16, 8b5cf4c88): `temperature #85` pack icicle weapon (CSW-97),
  `#80` cold-biome raider gear (CSW-98, -H38), `#86` "Frost" effect names (CSW-99); CS-149, CS-150. Compat, Elements,
  Frostbitten Backport built, not installed. Agent 12 started (`#84` water freezing, then `#87`, `biomes #26`,
  `creative-split #8`, R7, R8, later, plan finish).
- 2026-12-11 06:10: block cut retest PASS (PF-42, -43, -44, -121, -122 server half, -123, -124) on Common
  1.3.0+1c0f741b2.dirty-66120a.2612110549: 116 dummied ids handed back, 0 cut ids left. PF-45 LOOK for the owner:
  test_captures/judgement/qrun_pf45_res4/. The Common install hold is lifted; installs into mods/ wait for the end of
  wave 2 (no installs during a run), then all pending jars go in through installToMods.
- 2026-12-11 06:50: cold sweat agent 12 done (f6bfebd54, 2695f396b, b3e73ef04, feb12e51f): `temperature #84` water
  freezing on random ticks (CSW-61, -62, -100, -H22..H24), `#87` thick icicle base (FBB-16), `biomes #26` crevasse
  air gap and thin ice holds water (FBB-13 needs a new world, FBB-H02); CS-151..153; lint leftovers fixed. Agent 13
  started (`creative-split #8` 26.4 ice cave port, then R7, R8, later, plan finish).
- 2026-12-11 07:05: wave 2 runner done (44b1eafd2, 96d9db7c6; record scratch_run_2026-12-11b.md section 9). Block cut
  PASS 7 / LOOK 1 (PF-45); SQ-ELB-45, SQ-CORN-09, CR-112, WE-37 PASS. FAIL: IP-65 (569 unruled items, stale rule
  data), SQ-ELB-43 (IE wire death message not from the electric pool), SQ-NP-06 (Terrasteel 1x2 frame no portal),
  CR-119 inconclusive -> `wild-crops #19` (no wild sugar cane anywhere). Wave 2b runner started (client captures,
  pairs, cold sweat scope 5, rows still to write); a fix agent takes the four failures (no Worldgen or Frostbitten
  edits while lane A holds them). Installs into mods/ wait for the hand-over (runs keep using build jars).
- 2026-12-11 07:15: cold sweat agent 13 done (0a935169b, 64c2898e4): `creative-split #8` 26.4 ice cave content in
  Frostbitten Backport, off in the pack (FBB-H03, FBB-17; CS-154, CS-155), `mod-integration #161` ice ball from
  snowballs (FBB-04, SRM-36, SRM-38). Orchestrator cleared the `ddFreezing` helper in neoCraftHelper.js for
  `mod-integration #165` (CLAUDE.md: extend the helper; Common rebuild); the 1/8 layer -> snow block chance is a
  default for the owner to confirm. Agent 14 started (R7 `biomes #25`/`#27` onward).
- 2026-12-11 07:20: fix agent done: IP-65 fixed (81496cad0; purged ids skipped, not stale rules), f979fe992 restores
  lane A rows its first commit reverted in todo.csv; SQ-ELB-43 fixed (a886d8f80; death message read from the combat
  tracker; cow row timing), SQ-NP-06 fixed (6db3e6071; DF49, Dark Fire small frames via Immersive Portals), CR-119
  probe plan in the row log (5623aa1fb). Retests and the CR-119 probe sent to the wave 2b runner. Note: Common jars
  built from the working tree include another session's uncommitted ChangelogPanel.java edit.
- 2026-12-11 07:25: cold sweat agent 14 done (3bd2738db, 589337fa0, 86f49136f, f41e9914f, 122fa9205, 396197d9b):
  `biomes #25`/`#27` drifts (CWG-12..15), `blockrunner #35`/`#36` (BR-107, BR-108, BR-100, SRM-08), `mod-integration
  #165` ddFreezing (SRM-39), `#164` storm melt (SRM-36), `corpses #12` (CWG-16); CS-156, CS-157 (owner confirm).
  Agent 15 started (`corpses #13`, `mod-integration #163`, R8, later, plan finish).
- 2026-12-11 07:35: cold sweat agent 15 done (6f33a9954, b0647d139, 8f33b3e46, 49f098507, 3a5a54bcd): `corpses #13`
  corpse kit (CWG-17), `creative-split #6` Elements optional for Creative Delight (CSW-101), `mod-integration #162`
  audit (CSW-102), `loot-tables #6` clothing pools (LOOT-15); CS-158, CS-159, CS-160 (owner confirm). Held:
  `creative-split #5` (CS-34: another session's item physics files uncommitted). Agent 16 started on
  `mod-integration #163` (Snow! Real Magic multi-layer snowy blocks) as its own plan part.
- 2026-12-11 07:48: cold sweat agent 16 done (8af4a64c0, 16bf89ac2, d444c08c8, 9dceedeca): `mod-integration #163`
  snowy SRM blocks hold layers (SRM-40..44); plan finish pass done (cold_sweat.md, changelog sub-bullets under
  Temperature and Snow); CS-161, CS-162 (owner confirm). Cold sweat build is complete except `creative-split #5`
  (held, CS-34) and owed art (`temperature #74`, `#26`). All build lanes idle; remaining work is scratch testing.
- 2026-12-11 07:55: oxidation doc leftovers done (9cadb1498): OXD-17..20 in user_checks.md, aging.js header 37 items
  x 3 stages x 2 = 222 recipes.
- 2026-12-11 11:00: wave 2b runner: server drive r1211w2bs done (18 steps), rerun drive r1211w2bsr done, client capture
  launch r1211w2bc running (client up ~55 min, log live). Seen in the capture client log: redeco-1.5.0 jar's
  mineable/shovel and mineable/hoe block tags fail to parse ("Not a JSON object: null"); third-party, noted for the
  owner, not chased.
- 2026-12-11 12:05: wave 2b runner done (eaf8cca64, ee6acf673, 529d040ae; scratch_run_2026-12-11b.md 10.4). Cold
  sweat server 31 PASS / 18 FAIL / 4 BATCH-FAULT; retests SQ-ELB-43, SQ-NP-06, CQ-CR-112 PASS, CR-119 probe shows the
  biome modifier is the cause; IP-65 down to 6 new items; FAIL SQ-OXD-19, IP-64, FBB-05, FBB-13 (old jar), CSW-66,
  -67, -68, -69, -78, -93, -97, SQ-FBB-15b, SRM-36, CQ-CSW-99; ~60 client LOOKs; C3_pair fails during the 9 GB swap
  not judged. Wave 3: fix agent C (cold sweat fails), fix agent D (IP-65, IP-64, SQ-OXD-19, CR-119), row rewrite agent
  (failed-twice rows, climate-seasonless rows, eat rows), then a wave 3 runner.
- 2026-12-11 12:30: row rewrite agent done (d1554b998): CSW-56, -61, -88, -96, CQ-CSW-66, -96, -97, CQ-POT-11, SQ-OXD-19
  checks, ten plains climate rows (snowRegion off), five eat rows (RP.qb drain); CSW-84, -89 stay drafts (no fixture in
  the writeup). Rerun list: tools/scratch_query/batches/r1211/w3_rerun_list.md. Wave 3 runner waits for fix agents C, D.
- 2026-12-11 12:11: disk LOW alert (8 GB free at 12:01); `qclean.py --old --apply` freed 18 GB of finished, judged
  scratch server dirs (list perf/cleanup/2026-12-11_1211_old.csv); 33 GB free. Wave 3a runner started (eat rows,
  CQ-POT-11, C3_pair at 5G, 14 undiagnosed client rows).
- 2026-12-11 12:40: fix agent D done: IP-65 (170750de5, fbedf1ed4; Q8), IP-64 operators see untabbed op items
  (540962882), SQ-OXD-19 merged nugget made inedible (031cfe0b3, startup script; D6), CR-119 live-feature diagnostic in
  _biome_rules.js (b6417da57; row stays Planned). Retests go to wave 3b with fix agent C's reruns.
- 2026-12-11 12:55: fix agent C done (410025a66): CSW-66, -69, -78, -97, SRM-36, CQ-CSW-99 product fixes; CSW-68, -93,
  SQ-FBB-15b test fixes; FBB-05 and CSW-67 cause not found, rows now read diagnostics; CS-163..167 owner questions,
  CS-168..170 defaults. Wave 3b runner started; waits for the wave 3a runner to release RUNNER.md.
- 2026-12-11 13:30: wave 3a runner done (f4dc679ed; run doc section 11): 25 rows, PASS 3, LOOK 11, FAIL 3 (FF-16
  placeable-food #3, CQ-HH-204 -> hearth-and-harvest #19 jug, CQ-BR-12 -> blockrunner #37 honey camo), 7 second-fault
  batch rows, CQ-SRM-04 inconclusive, CQ-FDI-06 doc conflict for the owner. Wave 3b now holds the runner slot. Fix
  agent E started (`hearth-and-harvest #19`, `blockrunner #37`, qrun driver NBT for `jei_recipes:`, the 7 row rewrites).
- 2026-12-11 14:00: fix agent E done (f995126d1): `hearth-and-harvest #19` jug fills from a fluid source on click,
  sneak places (DF51; the test loss was Quark reacharound over the void); `blockrunner #37` FramedBlocks refuses honey
  camo, tests use clay (DF50); driver `generators-and-tests #67`: SNBT in jei_recipes:/jei_uses:, creative tab list on
  a miss, sneak held 3 ticks before use; HH-106, -304, -101, -206 rewrites. Creative Delight and Creative Devtools
  built. Retests (CQ-HH-204, CQ-BR-12 pair, BR-15, CQ-JC-06, CQ-HH-101, -106, -206, -304, -601, FF-16) queued for
  wave 3c after wave 3b.
- 2026-12-11 15:00: wave 3b runner done (726b01d0e; run doc section 12): PASS 19 (CSW-68, -69, -78, -93, -97, SRM-36,
  CQ-CSW-99, IP-64, CQ-IP-64, IP-65, CSW-11, -17, -19, -20, -27, -42, -47, -61, -96), FAIL 10 (CSW-66 hide count,
  CSW-67/-04/-40 Hearth never insulates, FBB-05 skeleton never counts TicksFrozen, SQ-OXD-19 nugget script throws,
  CSW-21, CSW-56, CSW-88, FBB-13), SQ-FBB-15b test dimension spawns nothing, CR-119 0 rule features missing (river 5
  cane). Next: wave 3c runner (fix E retests), fix agent F (cold sweat), fix agent G (SQ-OXD-19, CR-119, doc 15%->40%).
- 2026-12-11 15:15: fix agent G done (3673d249e): SQ-OXD-19 script sets `item.foodProperties = null` (Rhino overload
  ambiguity; headless harness checked) and logs errors; CR-119 no product fault shown (all 7 cane in beach cells), row
  rewritten to read the biome under each cane; frostbitten_backport.md icicle share corrected. Side finding logged on
  `crops #67`: 23 `removed feature minecraft:rubber_tree_placement is still in <biome>` errors.
- 2026-12-11 15:25: fix agent F done (68fd3b957, 84abbb231): FBB-05 Debugify MC-214147 off (config + configs_edited;
  CS-171), FBB-13 crystals also on cave stone (Creative Worldgen; CS-172 owner look), test fixes for CSW-04, -40, -67
  (Hearth smokestack read on its first tick; CS-173), CSW-66 (baby hoglins), CSW-21 (CS-174), CSW-56, CSW-88,
  SQ-FBB-15b (pregen). Wave 3d queued after wave 3c: CSW-04, -21, -40, -56, -66, -67, -88, FBB-05, SQ-TPF-13, FBB-13,
  SQ-FBB-15b, SQ-OXD-19, CR-119.
- 2026-12-11 16:21: wave 3c runner done (a84ddb6bd, f98124773; run doc section 13): fix E holds (jug fills, clay camo -0.04, SNBT
  jei_recipes:, CQ-BR-12 PASS); backlog drive 24 server ids PASS; owner LOOK 8; FAIL CQ-HH-101 -> `hearth-and-harvest
  #20` (sneak + use takes a whole 4-waffle stack), CQ-PB-01 -> `potion-buckets #6` (owner: 0:27 vs doc 0:22); batch
  CQ-PO-01, SQ-RE-16. About 171 backlog server ids left. Wave 3d runner now has the slot. Fix agent H started (#20,
  CQ-PO-01, SQ-RE-16).
- 2026-12-11 16:35: fix agent H done (b614a2cbb): `hearth-and-harvest #20` is the crouch-click pile pickup (placeable-food #7,
  waffle in the pile table), kept; owner D1 in plan_scratch_fixes_1210_decisions.md; CQ-HH-101 row rewritten.
  CQ-PO-01 and SQ-RE-16 rewritten (rdetail prints IE secondary outputs, `generators-and-tests #68`, devtools built).
  `potion-buckets #6`: 0:27 is the scaled lingering duration (x1.2), PB-02 doc stale; owner question. Retests
  CQ-HH-101, CQ-PO-01, SQ-RE-16 queued for the next runner.
- 2026-12-11 17:26: wave 3d runner done (21ae6848d, 42a4ed718; run doc section 14), stopped at a step boundary on the owner's
  wrap-up. PASS CSW-21, -56, -66, FBB-05, SQ-FBB-15b, SQ-OXD-19, FBB-13 (server), SQ-TPF-13; FAIL Hearth rows, CSW-88,
  CR-119. Orchestration ended; hand-over section above. No jar installed; no game JVM of this orchestration running.
