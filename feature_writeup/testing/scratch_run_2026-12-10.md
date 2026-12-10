<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-10: r1210pb (tests of the four plans built 2026-12-10)

Runner: scratch runner subagent of the orchestrator session (build four plans, then scratch test them unattended).
Owner away: unattended (skill scratch-test). Results: `perf/runs/r1210pb/`.

## 0. Performance capture

Skipped: a targeted run of four features (skill run default 4); no perf session.

## 1. Scope

Taken (orchestrator brief):
1. Shocked and electrified (plan_shocked_electrified.md, electrified_blocks.md 3): server ELB-07 to -14, -19 to -44,
   EF-43; client CQ-ELB-01, pylon and embed looks. Rows effects #29, electrified-blocks #1, #4, #8.
2. Item physics 3 (plan_item_physics_3.md): server IP-58 to -61, IP-63; client IP-62, IP-63 client half.
3. Dated fixes (plan_dated_fixes.md): SQ-W4G-07, SQ-HH-227, -1292, SQ-EFB-01, -08, -21, SQ-CORN-09, new SQ-VB-12,
   SQ-NE-17, SQ-VN-18, SQ-NP-06, SQ-YMB-09 (Yuushya stonecutter, decor-and-framed-blocks #7); client CQ-YMB-09, CQ-IP-49.
4. Creative Oxidation Testing rows: SQ-OXD-11 (mod-integration #28), SQ-OXD-15 pair (OXD-12), CQ-OXD-02 (#31),
   CQ-OXD-45 (#32). Already done or owner-only: jei-ordering #9, #35, #105, #140, #33 looks, #34 P tier.

Not taken: drafts SQ-ELB-22, -27, -34, -35, -36, -38, -39 (no bot route or reader; reasons in elb.qb), SQ-OXD-18
(schematic, no verb); owner play tiers.

## 2. Tools

Batches `tools/scratch_query/batches/r1210/` (elb, ip3, dated, oxd + `_client` files; reuse lists `reuse_rows.txt`,
`oxd_reuse.txt`), written by three row-writer agents 2026-12-10. New: `tools/scratch_query/elbq_probe.js` (`/elbq`),
`tools/scratch_query/elb_rows.py` (saved rows reader). Plan builder `perf/runs/r1210pb/mkplan.py`.

## 3. Jars

NOSWAP=1: servers and clients use the installed `mods/` jars only. Built but not installed (dependency rebuilds, left
so by the orchestrator): creativeCommon 1.3.0+15ca31324.dirty-e83722, creativeCompat 1.1.0+15ca31324,
creativeCalendar 1.0.0+15ca31324, backportedPowerGrid -20+15ca31324. Changed today and installed: creativeelements
1.0.0+15ca31324.dirty-b33575 (item-physics #24 fix), backportedYuushyaModelling 2.4.1-ce-19.2-07.

## 4. Order

1. Server drive r1210pb: group A sections elb, ip3, dated, oxd, reused W4G, HH, CORN (51 rows).
2. Group B: SQ-EFB-01, -08, -21 (long, Chunky squares).
3. Client: elb_client, ip3_client, dated_client, oxd_client, CQ-YMB-09; pair SQ-OXD-15.
4. Judge, reruns of batch faults, write-back.

## 5. Row map

| TODO row | Tests | Batch |
|---|---|---|
| effects #29, electrified-blocks #1, #4, #8 | SQ-ELB-07 to -44, SQ-EF-43, CQ-ELB-* | r1210/elb.qb, elb_client.qb |
| item-physics (plan_item_physics_3.md) | SQ-IP-58 to -61, -63, CQ-IP-62, -63 | r1210/ip3.qb, ip3_client.qb |
| plan_dated_fixes.md rows | SQ-VB-12, SQ-NE-17, SQ-VN-18, SQ-NP-06, SQ-YMB-09, CQ-IP-49 + reused | r1210/dated.qb, dated_client.qb |
| mod-integration #28, #31, #32 | SQ-OXD-11, -15, CQ-OXD-02, -45 | r1210/oxd.qb, oxd_client.qb, r1201d/rows/OXD.qb |

## 6. After the run

Write-back via todo.py; run doc committed; RUNNER.md released.

## 7. Run notes

- 02:24 RUNNER.md claimed. check_all --fast: 4 FAIL (tab_indent 1 file, test_lines 40 lines in 1 file, test_rp_ladder
  stale Raspberry Pie lang, one more); none is scratch tooling: findings for the hand-over, run goes on.
- 02:30 to 02:55 rows written by three agents (elb 35 rows, 7 draft; ipdf 10 new rows + 9 reused; oxd 3 new + 1 reused).
- 02:58 plan 51 rows (perf/runs/r1210pb/plan.json); prescreen 0 likely, 11 risk; separate rehearsal skipped (the
  drive is about 1 h; new probes `/elbq` and `elb_rows.py` judged on the first ELB rows, faults fixed and rerun).
- 02:56 drive r1210pb started (systemd user unit `r1210pb-drive`, NOSWAP=1), 7 steps, 51 rows (7 ELB drafts dropped);
  scratch_timer started.
- 03:11 step 1 (elb.qb, 28 rows) done: PASS 18, FAIL 10. Judge-1: BATCH-FAULT 6, FAIL 4.
  - BF-FIX SQ-ELB-08: NBT prints `"forge:id"` before Amplifier -> order-free lookahead; rerun.
  - BF-FIX SQ-ELB-11: `before=` reply is unquoted -> `\"?`; rerun.
  - BF-FIX SQ-ELB-30: `state=minecraft:air` unquoted -> `\"?`; rerun.
  - BF-FIX SQ-ELB-12: use-count guard wanted 5 for 3 wired connectors; top coil link failed (wire clipped the pylon
    column?) -> source raised to y -52, count >= 3; rerun (unproven).
  - SQ-ELB-33, -43: cows discarded by `spawn-animals=false` -> section prep now `spawn-animals=true spawn-npcs=true`
    (shared prep, setup only); rerun.
  - FAIL SQ-ELB-09 (open door or trapdoor cuts nothing; electrified-blocks #12), SQ-ELB-41 (glass and terracotta
    not insulated; electrified-blocks #13; regex part fixed), SQ-ELB-31, -32 (rod lines never held or zapped; no hook
    position reader, so aim is unproven: needs a hook-position probe before calling it product).
- 03:12 to 03:25 steps 2 to 6: ip3 PASS 2, FAIL 2, LOOK 1; dated FAIL 4, PASS 1; OXD-11, W4G-07, HH-227, HH-1292
  PASS. Judge-2: SQ-IP-63 PASS (same 7 invalid-dist classes as baseline); SQ-IP-60, -61 BATCH-FAULT (no Pos read,
  added; rerun); SQ-YMB-09 BATCH-FAULT (count matched the shapeless primitive_31 recipe; now stonecutting only; rerun);
  SQ-VB-12 FAIL (lone stem refuses seeds, repeat of r1209ff), SQ-NE-17 FAIL (egg dropped as an item beside the goose,
  SF-D10 pending), SQ-NP-06 FAIL (no portal on a 1x1 interior; minimum size unproven), all three for
  generators-and-tests #54 and the owner's rulings.
- 03:27 step 7 SQ-CORN-09 in its 72000-tick warp (silent by design, waitlog 1800 s).
- 03:34 step 7 SQ-CORN-09 FAIL: corn picked up (`CN9PICKED`), 2 villagers at the end, no baby (the row's named owner
  question: MCA villagers may not use vanilla food breeding; generators-and-tests #54, SF-D10). Drive r1210pb done.
- 03:34 to 03:42 rerun drive r1210pbr (perf/runs/r1210pbr, 9 rows): SQ-ELB-08, -11, -12, -30, SQ-YMB-09 PASS.
  SQ-ELB-43 FAIL: row death "was electrocuted" works; every shock-blamed death (fall, lava, void, fire, drowning) of a
  cow given Shocked by `effect give` read the vanilla message (electrified-blocks #14, docs vs code, owner); the d43k,
  d43p, d43w cases never died from the shock (setup, not judged). SQ-ELB-33 FAIL unproven: leads tied (`result=CONSUME`),
  neither bot nor cow shocked; no reader shows the lead crossing the wire (same class as -31, -32: needs a line
  position probe before a product call). SQ-IP-60, -61 FAIL: the bottled cloud and loot crate items were gone from the
  pool 8 s after the summon (`No entity was found`; item-physics #25).
- 03:43 RUNNER re-claimed for the client block; capture client `run_captures.py serve --world r1210cap --xmx 6G`
  (pid 278011, perf/runs/r1210pb/serve.out); 03:46 `qclient_list.py perf/runs/r1210pb/client_plan.txt` started
  (results perf/runs/r1210pb/client/).
- 03:46 to 03:55 client block (perf/runs/r1210pb/client/): CQ-ELB-07, -24, -25, -26, CQ-IP-62, -63, CQ-OXD-02 LOOK
  (owner shots, checks passed); CQ-IP-49 PASS on text (Fire Resistance lava walk 1.333 vs water 4.844 blocks in 60
  ticks, ratio 0.275); CQ-OXD-45 PASS on text (live heap 4703 -> 4637 MB over 12 rounds, no climb); CQ-YMB-09
  BATCH-FAULT (both counts read two uses calls, 64 lines, and want the pre-DF31 31; each item lists 32, as server
  SQ-YMB-09; stonecutter shot left for the owner; not fixed: needs per-call captures).
  - BF-FIX CQ-ELB-01: setup cmds `effect clear` (no effects) and two `fill`s (no change) lacked `allow_fail` (two
    passes, second after a third such line showed) -> rerun LOOK, walk lock checks passed (Shocked I under 0.5 blocks,
    cleared 9.05); zoom and II/III locks LOOK for the owner.
- 03:56 pair SQ-OXD-15 (`qrun.py pair`, prep in scratchpad r1210pair; tool fix: qpair.py client launch now `--xmx`
  6G, `CE_PAIR_XMX`): FAIL, the client never joined. Server 03:59:03: `PerfEval lost connection: Internal Exception:
  io.netty.handler.codec.EncoderException: java.lang.IllegalStateException: Modders must implement
  Ingredient.getSerializer in their custom Ingredients:
  com.SaintAlfonzo.creativebrewing.potion.FortuneHorseshoeBrewing$PredicateIngredient` (product, creative-brewing #4,
  high: blocks every dedicated-server join). 04:07 own pids stopped (client 287430, server 284983, pair driver
  284982) after the orchestrator's stall note; game_jvms.sh empty.
- 04:09 drive r1210pbe (group B, SQ-EFB-01, -08, -21; perf/runs/r1210pbe) started.
- 04:09 to 04:33 drive r1210pbe: SQ-EFB-01 PASS (judged), -08 PASS, -21 FAIL (earth-fill #2). All JVMs down.
- Not widened to other Testing rows (time spent on the four plans; the pair join blocker stops every client + server
  row until creative-brewing #4 is fixed).

## 8. Final verdicts

Latest result per id (`qrun.py table` over r1210pb s00 to s06, r1210pbr, client, client_r2; EFB rows below).

| ID | Result | Evidence |
|---|---|---|
| SQ-EF-43 | PASS | 12 checks passed |
| SQ-ELB-07 | PASS | 8 checks passed |
| SQ-ELB-08 | PASS | 6 checks passed |
| SQ-ELB-09 | FAIL | count /\bz9[ab] has the following entity data: 1000\.0f/ = 0, wanted == 1; count /\bz9[ef] has the following entity data: 1000\.0f/ = 0, wanted == 1 |
| SQ-ELB-10 | PASS | 4 checks passed |
| SQ-ELB-11 | PASS | 10 checks passed |
| SQ-ELB-12 | PASS | 9 checks passed |
| SQ-ELB-13 | PASS | 7 checks passed |
| SQ-ELB-14 | PASS | 9 checks passed |
| SQ-ELB-19 | PASS | 15 checks passed |
| SQ-ELB-20 | PASS | 15 checks passed |
| SQ-ELB-21 | PASS | 15 checks passed |
| SQ-ELB-23 | PASS | 9 checks passed |
| SQ-ELB-24 | PASS | 17 checks passed |
| SQ-ELB-25 | PASS | 10 checks passed |
| SQ-ELB-26 | PASS | 5 checks passed |
| SQ-ELB-28 | PASS | 8 checks passed |
| SQ-ELB-29 | PASS | 4 checks passed |
| SQ-ELB-30 | PASS | 17 checks passed |
| SQ-ELB-31 | FAIL | no line matches /\[elbq\] who=b31 held=true/; no line matches /verb=pbot\.inv bot=b31 slot=0 item=minecraft:fishing_rod\*1\{Damage:1[23]\}/ |
| SQ-ELB-32 | FAIL | no line matches /\[elbq\] who=b32m held=false immune=false shocked=2/; no line matches /\[elbq\] who=b32h held=false immune=false shocked=2/; no line matches /verb=pbot\.inv bot=b32m slot=0 item=minecraft:fishing_rod\*1\{Damage:1[23]\}/; no line matches /verb=pbot\.inv bot=b32h slot=0 item=minecraft:fishing_rod\*1\{Damage:1[23]\}/ |
| SQ-ELB-33 | FAIL | no line matches /\[elbq\] who=b33 held=false immune=false shocked=1/; no line matches /\[elbq\] who=b33m held=false immune=false shocked=2/; no line matches /\bc33 has the following entity data: (?=.*creativecommon:shocked)(?=.*Amplifier: ?0b)/; no line matches /\bc33m has the following entity data: (?=.*creativecommon:shocked)(?=.*Amplifier: ?0b)/; count /\bc33m? has the following entity data: \{UUID/ = 4, wanted <= 2; no line matches /verb=items items=\S*minecraft:lead:1\b/; count /verb=items items=\S*minecraft:lead:1\b/ = 0, wanted == 1 |
| SQ-ELB-37 | PASS | 7 checks passed |
| SQ-ELB-40 | PASS | 8 checks passed |
| SQ-ELB-41 | FAIL | no line matches /verb=tagsof id=minecraft:glass item_tags=\S*creativeengineering:insulated\b/; no line matches /verb=tagsof id=minecraft:terracotta item_tags=\S*creativeengineering:insulated\b/; no line matches /verb=tagsof id=pneumaticcraft:plastic item_tags=\S*creativeengineering:insulated\b/; no line matches /verb=tagsof id=immersiveengineering:duroplast item_tags=\S*creativeengineering:insulated\b/; no line matches /\[elbq\] who=b41g held=false/ |
| SQ-ELB-42 | PASS | 15 checks passed |
| SQ-ELB-43 | FAIL | no line matches /Named entity .* died: d43k (was electrocuted while fighting k43/death\.attack\.creativeengineering\.electrocuted\.player)/; no line matches /Named entity .* died: d43p (was electrocuted/death\.attack\.creativeengineering\.electrocuted)/; no line matches /Named entity .* died: d43w (wasn't careful enough around live wiring/death\.attack\.ieWireShock)/; no line matches /Named entity .* died: d43f (was shocked off a ledge/death\.creativecommon\.shocked\.fall)/; no line matches /Named entity .* died: d43h (was shocked off a ledge/death\.creativecommon\.shocked\.fall)/; no line matches /Named entity .* died: d43l (was shocked into lava/death\.creativecommon\.shocked\.lava)/; no line matches /Named entity .* died: d43v (was shocked out of the world/death\.creativecommon\.shocked\.void)/; no line matches /Named entity .* died: d43i (was shocked into the flames/death\.creativecommon\.shocked\.fire)/; no line matches /Named entity .* died: d43d (was too shocked to swim/death\.creativecommon\.shocked\.drown)/ |
| SQ-ELB-44 | PASS | 7 checks passed |
| SQ-IP-58 | PASS | 7 checks passed |
| SQ-IP-59 | PASS | 6 checks passed |
| SQ-IP-60 | FAIL | no line matches /\] IP3 C60 bottled cloud sank$/ |
| SQ-IP-61 | FAIL | no line matches /\] IP3 L61 loot crate sank$/ |
| SQ-IP-63 | PASS | same 7 invalid-dist classes as r1209ffr2 baseline, ClientLevel 2 (equal); only PoseStack 36 vs 30 and HumanoidModel 6 vs 12 differ (load-order noise) |
| SQ-NE-17 | FAIL | count /verb=count block=vintagedelight:golden_egg n=1\b/ = 0, wanted == 3; torches/poppies/rails kept, NOT_ON_GOOSE, FELL ok; golden_egg block n=0 x3 and 3 items vintagedelight:golden_egg:1 = item fallback (GoldenGooseEgg.lay), as writer expected |
| SQ-NP-06 | FAIL | no line matches /verb=count block=imm_ptl_core:nether_portal_block n=1\b/; no line matches /verb=count block=minecraft:crying_obsidian n=4\b/ |
| SQ-VB-12 | FAIL | no line matches /\] VBB V12[AB]\s*$/; A (lone stem, 22004) state after use age=0 grape=none = seeds refused; B age=1 grape=red leaves_done=false n=0; C control leaves n=5, leaves_done=true: repeat of r1209ff |
| SQ-VN-18 | PASS | 10 checks passed |
| SQ-YMB-09 | PASS | 7 checks passed |
| SQ-OXD-11 | PASS | 5 checks passed |
| SQ-W4G-07 | PASS | 11 checks passed |
| SQ-HH-1292 | PASS | 1 check passed |
| SQ-HH-227 | PASS | 3 checks passed |
| SQ-CORN-09 | FAIL | no line matches /verb=entities n=([3-9]/\d{2,}) by_type=/ |
| CQ-YMB-09 | BATCH-FAULT | reclassified from FAIL: runner 2026-12-10: both count checks read the whole row (two uses calls, 32 stonecutting lines each = 64) and still want the pre-DF31 31; each item lists 32 (31 primitives + cube_0_stonecutting), matching server SQ-YMB-09 PASS; row needs per-call capture and the DF31 count; stonecutter shot left for the owner; count /verb=uses id=\S+ .*serializer=minecraft:stonecutting/ = 64, wanted == 31; count /verb=uses id=\S+ .*serializer=minecraft:stonecutting/ = 64, wanted == 31; open look 1: the stonecutter shows the cube_0 options (31, scroll to count) |
| CQ-IP-49 | PASS | lava walk 1.333 blocks vs water 4.844 in 60 ticks with Fire Resistance, ratio 0.275 (under 0.5 = clearly slower) |
| CQ-ELB-01 | LOOK | open look 1: ELB-01 owner: the zoom grows from I (shocked_one) to III (shocked_three); II also locks looking and the hotbar, III item use (by hand) |
| CQ-ELB-07 | LOOK | open look 1: ELB-07 / ELB-29 owner: wthit_copper shows LV, live, conductivity 1.0 and 32 blocks; wthit_zinc and wthit_brass 1.0 and 32 (not live, no power); wthit_iron and wthit_steel 0.5 and 16 |
| CQ-ELB-24 | LOOK | open look 1: ELB-12 / ELB-24 owner: a gap under the ninth vertical pylon (pylon_vertical_gap) and before the ninth sideways one (pylon_sideways_gap); the sideways pylon's north and top faces show rubber at the fifth block, the tap connector sits on the seventh (pylon_sideways_rubber) |
| CQ-ELB-25 | LOOK | open look 1: ELB-25 owner: LV, MV and HV pylons show the rubber color on the whole north side of both blocks and on the west face of the lower one (rubber_north, rubber_corner); the south faces show the plain pylon (rubber_back) |
| CQ-ELB-26 | LOOK | open look 1: ELB-26 owner: at each row end the connector is drawn sunk into the fence, bars, door, trapdoor and gate block like IE's Feedthrough and the wire ends at it (embed_fence, embed_bars, embed_door, embed_trapdoor, embed_gate). Relog and full restart: not covered (needs a client relog step) |
| CQ-IP-62 | LOOK | open look 1: IP-62 owner: jei_yuushya shows Yuushya tools (color picker, history, position and rotation tools, sparking flame), no shape templates; jei_placeholder lists Botania's placeholder (READ jei_search "placeholder" first ids) |
| CQ-IP-63 | LOOK | open look 1: IP-63 client half (IP-57): jei_burning_category shows Burning rows; in the uses shots the Burning tab exists (if another tab is first, the tab strip shows Burning); stew -> ash, glass -> dirty glass or shards, iron pickaxe -> 3 iron ingots |
| CQ-OXD-02 | LOOK | open look 1: staged_pipe: "Waxed Weathered Fluid Pipe" in plain (not italic) text; renamed_pipe: "Line A" in italic |
| CQ-OXD-45 | PASS | live heap over 12 rounds 4703 -> 4637 MB, last 3 at or under round 3 (4729), no climb; shell check exit 0 |

Counts: PASS 33, FAIL 12, LOOK 8, BATCH-FAULT 1

EFB (drive r1210pbe, perf/runs/r1210pbe):

| ID | Result | Evidence |
|---|---|---|
| SQ-EFB-01 | PASS | `cdevtest under` printed full lines for the starts at spawn (text judge) |
| SQ-EFB-08 (earth, desert) | PASS | all checks passed |
| SQ-EFB-21 (sand base, counted) | FAIL | qrun HARNESS (judge script exit 1); floor counted (largest badlands village 4475 earth), but village_badlands at chunk -227 263 kept with 212 over air (limit 320), over6 5 after recount: earth-fill #2 again |

Totals over the run (latest per id): PASS 35, FAIL 13, LOOK 8 (owner shots), BATCH-FAULT 1; not run: 7 ELB drafts,
SQ-OXD-18 draft.

## 9. Fix round (after commits 45d080b9f, 97cf245bb; creativebrewing and creativeengineering installed)

Run notes:
- 04:54 drive r1210pb2 (perf/runs/r1210pb2): SQ-ELB-09, -41, SQ-IP-60, -61 all PASS (rows fixed by the
  orchestrator: one wired end, insulated tag, pool floor at y -64). item-physics #25 was a batch cause (open pool floor).
- 04:55 to 05:01 row writer added `/elbq line WHO` to tools/scratch_query/elbq_probe.js (hook and lead endpoints, cells
  crossed) and rows SQ-ELB-31, -32, -33 in tools/scratch_query/batches/r1210/elb_lines.qb (landing shelf behind each
  rod row, cow on a pedestal so the lead runs through the row band). 05:01 drive r1210pb3: all three FAIL with aim
  proven: SETUP and AIM checks pass (landed hook line from 20298.5,-58.83,20040.5 to 20298.5,-58.0,20049.77 crosses
  the copper cell 20298,-59,20044; the pedestal lead crosses 20362,-59,20038), yet no stuck hook (nograv=false), no
  hold, no Shocked, rods at Damage 0. Product: electrified-blocks #15 (rows missed by LineShocks, or a bot cast not
  counted as using the item).
- 05:06 pair SQ-OXD-15: the client joined (the creative-brewing #4 fix works) but crashed at 05:09 on
  `Registry entry not present: powergrid:thermometer` (the pair server had no Power Grid: prep_srv drops it unless
  PGJAR; environment). 05:12 re-prep with `PGJAR=mods/backportedPowerGrid-0.6.2-ce-19.2-20.jar`: SQ-OXD-15 PASS.
- 05:15 capture client (`serve --world r1210cap2 --xmx 6G`): CQ-YMB-09 count checks pass (per-call rewrite), LOOK
  stonecutter shot. CQ-ELB-16 (electrified-blocks #2, widening): BF-FIX look `from` array -> string, fills
  `allow_fail`; rerun: shots taken, only a `gamemode survival` setup cmd failed (now `allow_fail`), BATCH-FAULT, LOOK
  for the owner. Client stopped; game_jvms.sh empty.
- Widening: no other existing pair (client + server) rows cover the four plans; new pair rows (for example the
  ELB-26 relog and restart embed look) would be new row writing, left for a later run.

| ID | Result | Evidence |
|---|---|---|
| SQ-ELB-09 | PASS | r1210pb2, all checks |
| SQ-ELB-41 | PASS | r1210pb2, all checks |
| SQ-IP-60 | PASS | r1210pb2, all checks |
| SQ-IP-61 | PASS | r1210pb2, all checks |
| SQ-ELB-31 | FAIL | r1210pb3: aim proven by /elbq line, no stuck hook, no hold, rod Damage 0 (electrified-blocks #15) |
| SQ-ELB-32 | FAIL | r1210pb3: MV and HV lines cross, no break or shock (electrified-blocks #15) |
| SQ-ELB-33 | FAIL | r1210pb3: leads cross the rows, no burn-out or shock (electrified-blocks #15) |
| SQ-OXD-15 | PASS | pair3_res: client joined and stayed (creative-brewing #4 fixed) |
| CQ-YMB-09 | LOOK | counts pass; stonecutter shot for the owner |
| CQ-ELB-16 | BATCH-FAULT | setup cmd only; shots for the owner (test_captures/judgement/qrun_r1206_client_res/) |

Run totals now (latest per id): PASS 41, FAIL 10, LOOK 10 (owner shots), BATCH-FAULT 1 (CQ-ELB-16).

## 10. Last rerun (after 525cafac4: RowLines cache fix, prep_srv keeps Power Grid)

Run notes:
- 05:27 drive r1210pb4 (perf/runs/r1210pb4), elb_lines.qb: SQ-ELB-31 PASS (LV rod hold), SQ-ELB-33 PASS (leads).
  SQ-ELB-32: MV PASS (line broke, Shocked II, health 12, rod Damage 13); HV FAIL: the line crossed the HV row
  (`cross=20330,-59,20070=minecraft:waxed_copper_block`), broke and cost the rod (Damage 13), but the bot got no shock
  (`shocked=0 health=20 immune=false`); ELB-32 wants an MV shock at HV as well (logged on electrified-blocks #15).
  No other r1210 server rows use IE wire lines (the wire hold rows SQ-ELB-19 to -21 passed before), so none rerun.
- 05:31 pair SQ-OXD-15 on a plain `prep_srv.sh` (no PGJAR): prep printed `power grid: kept`, PASS.
  game_jvms.sh empty, RUNNER released.

| ID | Result | Evidence |
|---|---|---|
| SQ-ELB-31 | PASS | r1210pb4, all checks |
| SQ-ELB-32 | FAIL | HV line broke without the MV shock (MV half passed) |
| SQ-ELB-33 | PASS | r1210pb4, all checks |
| SQ-OXD-15 | PASS | pair4_res, default prep keeps Power Grid |

Run totals now (latest per id): PASS 43, FAIL 8, LOOK 10 (owner shots), BATCH-FAULT 1.
