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

## 11. r1210u never-run backlog (wave 1)

Owner request 2026-12-10 (via the orchestrator session): run the largest backlogs of never-run scratch rows, then the
stalest, until the owner says stop. Wave 1 = every never-run server test id of the open-tier TODO rows: 49 ids in 33
file-sections, `perf/runs/r1210u/plan.json` (from `qbacklog.py` r1210bk / r1210bkn, ids with no verdict anywhere under
`perf/runs/*/*_res/verdicts/`). Targeted run: no perf session (run default 4; section 0 above did the same).

- Driven: `perf/runs/r1210u/plan_srv.json`, 43 ids (the drive brings 2 lower-boot rows along: 36 steps, 45 rows).
- Not driven: the 6 ids of `r1206cs/csw_client.qb` (CSW-30, -32b, -33, -40b, -44, -53b). That file is `@@phase client`
  (run through `run_captures.py serve` + `qrun.py client`, shots for the owner), but the ids lack the `CQ-` prefix, so
  `qbacklog.py` listed them as server rows (`client: False`). Deferred to a client block.
- Rehearsal skipped: every row is never-run, so `qrehearse.py` picked 20 rows in 18 sections, nearly every step of the
  drive twice; the prescreen fixes below cover its likely faults.
- Jars (`jarstamp.py pending`, 08:20): built newer than `mods/`, swapped in and pinned by prep_srv.sh: backportedPowerGrid
  0.6.2-ce-19.2-20+a923ec06c, creativeCalendar 1.0.0+94e2ac28e, creativeCommon 1.3.0+a923ec06c.dirty-e83722, creativeCompat
  1.1.0+a923ec06c, creativeElements 1.0.0+94e2ac28e, creativeLoot 1.0.0+94e2ac28e.
- Results: `perf/runs/r1210u/sNN/` (one RES per step), drive state `perf/runs/r1210u/drive/`.

Preflight findings (check_all --fast, run by the orchestrator 08:2x): 4 FAIL, none scratch tooling: `comment_dates`,
`tab_indent`, `test_lines`, `test_rp_ladder` (stale). Logged here for the hand-over; the run went on.

Prescreen (`qprescreen.py --plan-json`, 33 steps): 10 likely findings on 10 rows, 4 risk, 26 stale.
- SQ-EF-08: `/place structure` at 1840 -3249 etc. with no forceload -> forceloads of both sites added before the places.
- SQ-TN-13: section stale since the Creative Elements split (creative-split #1): `@@prep` wrote
  `creativecompat-common.toml [shrapnel]`; now `creativeelements-common.toml`, `@@jars` / `@@code` to Elements. The entity
  id stays `creativecompat:shrapnel` (`CreativeElements.NS`). SQ-TN-14 (not in this run) still edits the Compat toml with
  `/cdevreload compat`: stale, rewrite before it runs.
- False positives: SQ-EDL-07, SQ-SVA-06 (`locate`, no load needed), SQ-WGE-12 (`execute positioned ... forceload ~`).
- CSW-*: not driven (above).

Run notes:
- 08:20 RUNNER.md claimed; game_jvms.sh empty; 31.6 GB free (`qclean --old --need 25`: nothing needed).
- 08:21 `qrun.py drive start r1210u --plan-json perf/runs/r1210u/plan_srv.json`: 36 steps, ETA 18:36; scratch_timer started.
- 08:25 step 1 SQ-TN-13 FAIL: all three `entities type=creativecompat:shrapnel` reads n=0. Config fine (Elements toml
  `speed = 0.2` kept). First read came 6.9 s after the light (`sleep 5` plus pacing), about 2.9 s after the blast, when
  pieces at 0.2 blocks a tick are near the 12-block stop. Row fixed (`sleep 3`, plus an untyped entities read), queued
  in `perf/runs/r1210u/rerun.txt`; cause not yet proven (shrapnel may not fire at all).
- 08:33 step 2 SQ-PS15-29 HARNESS (shell exit 1): 0 `rusticdelight:wild_bell_peppers` with the switch off and 0 with it
  on, 676 chunks each of the all-jungle scratch dimension `zztest:ps15_jungle`. Vanilla jungle features are there
  (40,624 jungle logs, 812 bamboo, 528 melons, 651 cocoa in the off square) but no Rustic Delight or Farmer's Delight
  wild crop at all. crops.md: bell peppers 1/15 per chunk in `#minecraft:is_jungle` (about 45 patches expected). Product
  or scratch-dimension question, not a timing fault; for the judge.
- 08:56 step 3 SQ-SVA-06 PASS (21 checks; SQ-SVA-03 ran along as its setup). 09:03 step 4 SQ-PS15-11 PASS.
- 09:53 step 5 (WGE.qb group B): SQ-WGE-05c LOOK (judge); SQ-WGE-12 (B2) FAIL -> batch fault: the meta log says
  `meteorite_desert_pyramid at chunk [-54, -86]: not placed, core part [minecraft:desert_pyramid] placed 0`; ocean ruins
  and shipwrecks start 230 blocks away, so -864 -1376 is not desert on this world. BF-FIX: the row now locates
  `minecraft:desert` from there and places at the capture; queued in rerun.txt. SQ-WGE-13 HARNESS (shell exit 1): chunky
  finished the 2000 x 2000 square, `AeMeteoriteHeightMixin` applied (debug.log), but `meteor_heights.py` found only 2
  meteorites (5648 6676 and 6926 5483, both surface); the row wants 8 or more with surface, underground and air kinds.
  Environment sound: product finding (meteorite count or height spread).
- 09:56 step 6 (MIN.qb): SQ-CDW-01, SQ-CDW-03b FAIL -> batch fault: the rows need a boot without myrtrees and
  fruitsdelight but nothing removed them (packs line `off (mod not loaded): none`, `jar gone` check empty). BF-FIX:
  SQ-CDW-01 now unlinks both jars from srv/mods, renames the level and restarts; SQ-CDW-03b (`@needs SQ-CDW-01`) reads
  that boot and puts the jars and level back with a restart. Queued in rerun.txt.
- 10:12 steps 7 to 12: SQ-PS15-15 LOOK, SQ-PWG-80b LOOK (judge), SQ-WCT-05, SQ-CIC-03, SQ-WGE-10 (C3) PASS. SQ-PB-01
  FAIL -> batch fault: the three potion remainders passed; `cdevtest reg recipe_serializer tipped_arrow` gave n=0, the
  vanilla id is `crafting_special_tippedarrow`. BF-FIX: regex `tipped_?arrow`; queued.
- 10:22 steps 13 to 15: SQ-CDJ-05 / SQ-DDP-01 rerun (I1) LOOK (judge), SQ-MDP-01 PASS, SQ-EDL-07 PASS. SQ-EDL-05 FAIL:
  every check but one passed; no `stuffed_shulker_cooked_manual_only` recipe (the 4 other Ender's Delight heatless
  meals are there, `endersdelight:cooking/stuffed_shulker` exists). Stuffed Shulker is a placed feast block
  (can_parity.md), so the row's "5 heatless grid meals" may be stale: question for the judge / owner, not edited.
- 10:39 steps 16 to 18: SQ-EF-12 PASS, SQ-EF-01 LOOK (judge). SQ-DY-01 FAIL -> batch fault: `expect verb=count n=5`
  vs the reply `verb=count block=create:belt n=5 on=minecraft:stone:5`. The look data is in the log (dye gives
  `Dye:"RED"`, the water bucket clears it, no water placed, bucket kept: creative bot). BF-FIX: regex
  `verb=count .*\bn=5\b`; queued.
- 10:49 steps 19 to 21: SQ-LT-03 PASS, SQ-CS-09 LOOK (judge). SQ-NP-01 FAIL -> batch fault, not simple: the Terrasteel
  flint lit the frame (`imm_ptl_core:nether_portal_block n=6`), the bot walked into the portal plane (z 11010.4) and
  stayed in the Overworld. Immersive Portals moves a player when its client reports the crossing; a fake player has no
  client, so no bot row can pass through an Immersive Portals portal (no earlier row did). Needs a client or the
  owner (portal walk-through); not rerun.
- 10:53 steps 22, 23: SQ-RE-16 LOOK (judge). SQ-MS-01 FAIL: `/dumpall` ran 22 dumps without `/dumpspawns`.
  `kubejs/data/creativedevtools/kubejs/dump/dump_all.js` (2026-11-22) lists `dumpspawns` in `WORLDGEN_COMMANDS`, run
  only by `/dumpall full`; the row and the writeup test MS-02 expect plain `/dumpall`. Docs and code disagree: judged
  BATCH-FAULT (stale row; rewrite to `/dumpall full` or `/dumpspawns` and update MS-02), not rerun (the full dumps
  are slow).
- 11:00 steps 24, 25: SQ-WG-01 LOOK (judge), SQ-AE-01, SQ-AV-05 PASS. SQ-CB-01 FAIL: the blue-dyed Leather Camera Bag
  crafts (`display:{color:...}`), but `cdevtest use` on a level-3 water cauldron returns `result=PASS`, the bag keeps
  `display:{color:3949738}` and the cauldron stays level 3 (no wash). No earlier row proves a fake-player cauldron wash,
  so a leather-armor control is the next check; for now a
  product finding (no cauldron interaction for the camera bag).
- 11:06 SQ-CB-01: a dyed leather helmet control wash (say S3A CB1CONTROL, read by hand) added before the bag; queued.
- 11:09 step 26 SQ-EF-08 FAIL, cause unproven: the `short:` boot check passed, `not placed, no anchor fits` missing,
  but neither latest.log nor console.log holds a reply to the new forceloads or the four `place structure` commands
  (no `Marked`, no `Generated new structure`, no error), although qrun reports the 2 forceload boxes released; the JVM
  ended `Killed` at the step's stop. Queued for one rerun to get clean evidence.
- 11:12 step 27 (S3_b_nether): SQ-NW-01 LOOK (judge). SQ-NW-05 HARNESS: `locate` found `eugene:red_roof_castle` at
  -442 507, but `cdevtest under -442 507 2 eugene:red_roof_castle` replied `starts=0 skipped_chunks=0`, so the NEB
  capture stayed unset and the counts never ran. No drop line for the castle in the log; a locate can name a start
  that later fails to build, so cause unproven (batch: radius or timing; or product). For the judge.
- 11:45 main drive done (36/36 steps, 11:44). Judges (3 scratch-judge agents over 12 RES dirs, grouped instead of one per dir to keep context small) filled the LOOKs. Rerun drive r1210ur started from rerun.txt (8 rows, 7 sections).
- 11:51 r1210ur: SQ-PB-01 PASS (BF-FIX held). SQ-DY-01 PASS (look filled: dye gives `Dye:"RED"`, the water bucket
  clears it, no water placed, bucket kept by the creative bot). SQ-CB-01 FAIL confirmed: the control dyed leather
  helmet washes (`result=CONSUME`, cauldron level 2, `display:{}`), the camera bag does not (`result=PASS`, level 3,
  color kept): product finding.
- 11:54 r1210ur SQ-TN-13: shrapnel does fire (the new untyped read: 17 `creativecompat:shrapnel` + 6 items about 1 s
  after the blast), but the primed TNT falls the 20 blocks and blows up on the superflat floor (pieces at y -60), so
  the typed reads at y -40 r 16 see none. Second fault on the row: BATCH-FAULT, rewrite (TNT on a support block or
  reads at the floor), not rerun again.
- 12:02 r1210ur SQ-EF-08 BATCH-FAULT again: with the 60 s wait and the looser regex, still no reply anywhere to the
  forceloads or the `place structure` commands. Same fault twice: deferred (hand-driven check needed).
- 12:10 r1210ur SQ-CDW-01, SQ-CDW-03b PASS (BF-FIX held: packs line off fruitsdelight, myrtrees; 17 quiet needs-fruitsdelight skips).
- 12:23 r1210ur SQ-WGE-12 (B2) FAIL: my batch-fault reading was wrong. `locate biome minecraft:desert` from -864
  -1376 answers "0 blocks away", and the meta log again says `core part [minecraft:desert_pyramid] placed 0 of at
  least 1`: product finding (the locate step stays in the row, harmless). Rerun drive done 12:22, 7/7 steps;
  game_jvms.sh empty.

Verdicts (latest per id; RES `perf/runs/r1210u/sNN_res`, reruns `perf/runs/r1210ur/sNN_res`):

| ID | Result | Evidence |
|---|---|---|
| SQ-SVA-06, SQ-PS15-11, SQ-WCT-05, SQ-CIC-03, SQ-WGE-10 (C3), SQ-MDP-01, SQ-EDL-07, SQ-EF-12, SQ-LT-03, SQ-AE-01, SQ-AV-05, SQ-RDB-01, SQ-MT-12, SQ-HCS-01 | PASS | all checks |
| SQ-WGE-05c, SQ-PWG-80b, SQ-CDJ-05 / SQ-DDP-01 rerun (I1), SQ-EF-01, SQ-CS-09, SQ-RE-16, SQ-NW-01, SQ-CBC-06, SQ-FGD-07, SQ-MD-01, SQ-PF-19 | PASS | looks filled from text (CDJ-05: fresh-world half only; RE-16: IE half is RE-16b) |
| SQ-PB-01, SQ-DY-01, SQ-CDW-01, SQ-CDW-03b | PASS | r1210ur after BF-FIX |
| SQ-WGE-13 | FAIL | 2 meteorites in 2000 x 2000, both surface (biomes #24) |
| SQ-PS15-29 | FAIL (HARNESS) | 0 wild bell peppers either way in the jungle scratch dimension (wild-crops #17) |
| SQ-PS15-15 | FAIL | water + redstone made a mundane potion, no acid (hearth-and-harvest #15) |
| SQ-EDL-05 | FAIL | no stuffed_shulker manual_only recipe (creative-delight-members #7) |
| SQ-CB-01 | FAIL | camera bag does not wash; leather helmet control does (camera-bags #6) |
| SQ-PF-17 | FAIL | no Saved-data files line or Data fixes in the report (performance-and-server #43) |
| SQ-WGE-12 (B2) | FAIL | desert pyramid core placed 0 in a desert, twice (meta-structures #3) |
| SQ-TN-13, SQ-NP-01, SQ-MS-01, SQ-EF-08, SQ-NW-05 | BATCH-FAULT | causes in the notes above; rewrites needed |
| SQ-WG-01, SQ-TER-05 | LOOK | owner (world creation time; earth-fill calibration) |
| CSW-30, -32b, -33, -40b, -44, -53b | deferred | client rows (csw_client.qb), not driven |

Totals (43 driven ids): PASS 29, FAIL 7, BATCH-FAULT 5, LOOK 2; 6 client ids deferred.

## 12. r1210c never-run backlog (wave 2, client ids)

Owner request 2026-12-10 (via the orchestrator session), wave 2: the never-run client test ids of the open-tier TODO
rows, 181 ids in `perf/runs/r1210c/client_unrun.txt` (from `perf/runs/r1210bk/backlog/client_ids.txt`). No perf
session (as wave 1, section 11).

- Scope correction: the "no verdict" filter looked only at `perf/runs/*/*_res/verdicts/`; client results sit one level
  deeper (`perf/runs/r1209ff/client/*_res/`, `r1206cs/client/`, ...). 128 of the 181 ids do have an earlier verdict
  (`perf/runs/r1210c/had_verdict.txt`: LOOK 50, BATCH-FAULT 43, FAIL 17, PASS 16, OWNER 2). Taken: launch 1 = the 53
  truly never-run ids plus the 6 csw_client ids wave 1 deferred (CSW-30, -32b, -33, -40b, -44, -53b), 59 ids
  (`plan1_all.txt`); launch 2 = the 59 ids whose latest verdict is BATCH-FAULT or FAIL (most from the r1209ff
  dead-player launches), as reruns on a clean world (`plan2_all.txt`). Not taken: the 68 ids whose latest result is
  PASS, LOOK (owner shots waiting) or OWNER (`scope_skipped.txt`).
- Pair rows (client + own server, `qrun.py pair`, NOSWAP=1 prep): CQ-WL-10, CQ-WL-20, CQ-TSY-01, SQ-TSY-02, SQ-TP-17.
- Clean start (memory rule "client rows start clean", generators-and-tests #58 still open): new setup batch
  `tools/scratch_query/batches/r1210c/reset.qb` (respawn if dead, creative on the floor, clean_shot macro, loose
  entities killed, origin area cleared) runs before the first line and after every batch line, and every survival row
  runs on its own line followed by a reset. Each `run_captures.py serve` launch recreates the capture world. F3+T rows
  (CQ-LTP-11) and the restart row (CQ-RPI-39) run last in their launch. Plans: `perf/runs/r1210c/client_plan1.txt`,
  `client_plan2.txt` (qclient_list.py).
- Jars: the client hard-links the instance `mods/` (installed jars); built but not installed (`jarstamp.py pending`):
  backportedPowerGrid, creativeCalendar, creativeCommon, creativeCompat, creativeElements, creativeLoot (stamps in
  section 11). Verdicts are for the installed jars.

Run notes:
- 12:33 launch 1: `run_captures.py serve --world r1210c1 --xmx 6G` (427 jars, client pid 1668684, `perf/runs/r1210c/serve1.out`); `qclient_list.py perf/runs/r1210c/client_plan1.txt GAME perf/runs/r1210c/client1 --pid 1668684` started.
- 13:01 launch 1 done (65 lines, 54 ids; 1 death respawned by the reset row): FAIL 15, HARNESS 1, LOOK 34, PASS 4 before judging. Client stopped (F3+T in CQ-LTP-11 -> fresh client for launch 2); log `perf/runs/r1210c/client1/client_launch1.log`. Server-side rows found in the list (`@client false`, pbot): CQ-PSU-05, CQ-WC-06, CQ-SINK-04, -07 (ran on the client, wrong side), CQ-SLT-02, CQ-RPI-01, -39, CQ-OB-04 (taken out of launch 2): run on a group A scratch server after the clients (`server_rows.txt`).
- 13:04 launch 2: `serve --world r1210c2 --xmx 6G` (client pid 1673443, `serve2.out`), `qclient_list.py perf/runs/r1210c/client_plan2.txt GAME perf/runs/r1210c/client2 --pid 1673443` (55 reruns, 85 lines).
- 13:10 judge on launch 1 (scratch-judge): PASS 5, FAIL 2, BATCH-FAULT 14, LOOK 33 (25 shot rows, 8 hand checks).
  BF-FIX CQ-UI-01: "Stackable Pancake" stale (renamed Pancake) -> expect fixed (UI.qb). BF-FIX CQ-IDS-03: look `from`
  .5 and `use: true` -> whole numbers, `"use": "block"` (IDS.qb). BF-FIX CQ-VH-04: `-0\.04\b` cannot match a float
  read -> `-0\.04\d*`, `-0\.055\d*` (VH.qb). BF-FIX CQ-WL-08: look aimed at the block bottom -> y 103 to y 101
  (C2_wthit.qb). BF-FIX CQ-BP-01: target 5.1 blocks from the eye -> shortened (C1_gear.qb). BF-FIX CSW-53b: array `at`,
  fractional `from` -> strings, whole numbers (csw_client.qb). Reruns queued in `perf/runs/r1210c/client_rerun.txt`.
  Not simple: CQ-CCB-03 (needs a no-JEI modset launch), CQ-JC-06 (`jei_uses:create:potion` is a fluid; the driver's
  screen step resolves items only), CQ-WL-01 (WTHIT config key unbound in the scratch client), CQ-VH-02 (no Visceral
  Heap in the capture world, capture H unset), the 4 wrong-side server rows (rerun on a server).
  FAIL CQ-OXD-01: `cdevtest place createdeco:copper_coinstack_block[creativeoxidation_stage=...]` -> "does not have
  property" 8 times (other targets placed; CQ-OXD-36 placed it in r1208oxd). FAIL CQ-TTP-03: Glycerol tooltip has no
  "Tastes sweet!" line; tooltips.md and fixes_compat.md N-02 say the override exists, no glycerol key in
  kubejs/assets/pneumaticcraft/lang/en_us.json (docs and code disagree: owner question).
- 13:08 launch 2 CLIENT CRASH during CQ-RPI-106 (line 12): fall deaths inside survival rows (CM-10 at 13:06:48 and 13:08:12, 20 fall damage on their y 100 platforms), then FoodListNotFoundException and the Spice of Life UIElement.render NPE on the removed player (the r1209ff dead-player state, generators-and-tests #58). Evidence `perf/runs/r1210c/client2/crash_launch2/`. Setup fix: reset.qb now sets `gamerule fallDamage false` (no planned row tests fall damage). 13:12 launch 3 (`serve --world r1210c3`, pid 1686374, `serve3.out`), plan 2 resumed `--from 11`.
- 13:37 plan 2 done on launch 3 (no further deaths); 13:39 the 6 BF-FIX reruns (`perf/runs/r1210c/client_r/`): CQ-UI-01
  PASS; CQ-IDS-03, CQ-VH-04, CSW-53b LOOK (shots); CQ-WL-08, CQ-BP-01 BATCH-FAULT again (second fault).
- 13:50 judge 2 (client2 + client_r): LOOK 38 (shots), BATCH-FAULT 17, PASS 4, FAIL 2. CQ-RPI-104 PASS from text
  (Diet Log open timings). Second faults, not fixed again: CM-10, CQ-FF-10, FF-16, CQ-PL-10, CQ-WL-08 (driver
  `look.at` adds 0.5 to y, so `at` y 101 aims half a block over the block top: owner/tooling question), CQ-BP-01
  (creative inventory screen; needs survival before the inventory), CQ-RPS-16 (refusal text only in the step detail,
  not [CHAT]), FBB-01b, -07b, -10b (`look.from` y 100 is the floor; eye inside stone; FBB-07b's Brittle Ice n 0 is stale).
  Not simple: CQ-CN-01 (driver `eat` counts stack drops, generators-and-tests #57), CQ-AL-01 (wrong permafrost id;
  "Intoxicating Drink" is a GatherComponents line `tooltip_text` cannot read), CQ-RPI-100, -101, -102 (same
  GatherComponents limit), CQ-LCA-01 (log says 71 textures, row and creative_delight.md 40.1 say 68: owner question).
  BF-FIX CQ-HH-401: `salt:salt_block` is the Salt Dust Block -> `salt:raw_rock_salt_block` (HH.qb); 13:50 rerun
  (`client_r2/`): checks pass, LOOK (shots). FAIL CQ-HTD-04: Hostile Delight names not applied (Bacon and Eggs, Magma
  Brownie, Slime Brownie keep old names; old-name jei_search n not 0; names.js loads). FAIL SQ-MIN-05: "Unable to load
  model" for `creativedelight:item/seasoned/*` (relish, glowing_sauce, chorus_sauce, ghost_pepper, ice, ardent_sauce, ...).
- 13:51 client stopped (log `client2/client_launch3.log`); game_jvms empty; 28 GB free. Next: pair rows, server rows.
- 13:53 pair rows (`perf/runs/r1210c/pairs.sh`, NOSWAP=1 prep group A in the scratchpad, one `qrun.py pair` per row, results `perf/runs/r1210c/pair/ID/`): CQ-WL-10, CQ-WL-20, SQ-TP-17, CQ-TSY-01, SQ-TSY-02.
- 14:17 pairs: CQ-WL-10, CQ-WL-20, SQ-TSY-02 LOOK; SQ-TP-17 FAIL -> BF-FIX: `srv:bootreject ...(tempad|client)` matched Sodium's `me/jellysquid/mods/sodium/client/world/WorldSlice` mixin WARN (every other check passed) -> `.*tempad` (TP.qb); CQ-TSY-01 FAIL -> BF-FIX: the client's `[trade sync] applied` came at 14:08:39 during the join, before the row began (14:11:18), so the row-window waitlog and srv expect missed it -> `bootexpect` (C2_tradesync_pair.qb). 14:18 both rerun (`pairs_r.sh`, results `perf/runs/r1210c/pair_r/`).
- 14:26 pair reruns: SQ-TP-17 LOOK (all checks pass; blocks shot), CQ-TSY-01 LOOK (log checks pass; JER pages shots). SQ-TSY-02 PASS from text (applied 14:16:32 before Starting JEI 14:16:34). game_jvms empty. 14:27 server drive r1210cs: `perf/runs/r1210c/server_plan.json` (8 server rows, 6 sections; prep default swaps as wave 1).
- 14:27 to 14:49 server drive r1210cs (6 steps, `perf/runs/r1210cs/sNN_res/`): CQ-SLT-02, CQ-OB-04, CQ-RPI-01, -39,
  CQ-SINK-04, CQ-WC-06 PASS (SQ-PSU-05 came along as setup, LOOK). CQ-PSU-05 FAIL -> BF-FIX: the mulberry jam bottle is
  merged into `vintagedelight:mulberry_jam_jar` (item_physics_audit.md "removed or merged"); the bot ate the jar and got
  the empty mason jar (`PSU5 mulberry_jam_bottle` said), only the waitlog named the old id -> `item=(...bottle|...jar)`
  (PSU.qb); rerun drive r1210csr 14:51. CQ-SINK-07 FAIL: no cow with tag sink07 left at the Health read ("No entity
  was found"; the client run had 1 of 11); the 11 summons all reported, environment sound: product finding (fall
  damage onto layers kills the cows, or another removal), TODO row added.
- 14:53 rerun r1210csr: CQ-PSU-05 PASS. game_jvms empty.
- 14:54 write-back: `todo.py log` on 110 TODO rows (map `perf/runs/r1210c/todo_map.json`), `C+` on 10 rows whose every
  client id passed (dishes/jams #1, creativedelight/members #49, dishes/meals #54, farming/crops #34, food-tuning #23,
  food/types-and-tuning #15, #21, ui/loadingtips #1, temperature #18, ui/names #12). New Bug rows for the FAILs:
  mod-integration #160 (CQ-OXD-01), tooltips #25 (CQ-TTP-03), ocean-foods #4 (CQ-HTD-04), seasoning #35 (SQ-MIN-05),
  blockrunner #34 (CQ-SINK-07). Gotchas added (Clients). Shots for the owner: `test_captures/judgement/qrun_*`
  folders written from 12:33 on (26 folders; batch-named ones such as `qrun_rows_UI_res`, `qrun_r1205_C2_wthit_res`,
  `qrun_r1206cs_csw_client_res`, and `qrun_CQ-WL-10`, `qrun_CQ-WL-20`, `qrun_CQ-TSY-01`, `qrun_SQ-TP-17`).
- Owner questions: (1) CQ-TTP-03: Glycerol "Tastes sweet!" override documented (tooltips.md, fixes_compat.md N-02) but
  absent from the lang file: restore it or drop the expectation? (2) CQ-LCA-01: boot log builds 71 textures, the row
  and creative_delight.md 40.1 say 68: is 71 right? (3) Capture driver `look.at` adds 0.5 to y: change the driver or
  rewrite the 7 rows? (4) CQ-WL-01: bind WTHIT's config key in the scratch client config so the row can open it?

Final verdicts r1210c (latest per id; client RES `perf/runs/r1210c/client1/`, `client2/`, `client_r/`, `client_r2/`, `pair/`, `pair_r/`; server `perf/runs/r1210cs/`, `r1210csr/`):

| ID | Result | Evidence |
|---|---|---|
| CQ-HTD-04 | FAIL | tooltip_text: tooltip_text: no line matches / 0: .*Green Eggs and Ham$/; tooltip_text: tooltip_text: no line matches / 0: .*Magma Gummy$/; tooltip_text: tooltip_text: ... |
| CQ-OXD-01 | FAIL | /\[cdevtest\] .*(done=0/error=)/ matched: [12:43:31] [Server thread/INFO]: [cdevtest] verb=place error="CommandSyntaxException: Block createdeco:copper_coinstack_block... |
| CQ-SINK-07 | FAIL | count /Cow has the following entity data: 2\.0f/ = 0, wanted == 11; count /Cow has the following entity data:/ = 0, wanted == 11 |
| CQ-TTP-03 | FAIL | tooltip_text: tooltip_text: no line matches /Tastes sweet!/; open look 1: plain: gray wrapped description, no blue or aqua, no Hold Shift line; with Shift: PNC's aqua ... |
| SQ-MIN-05 | FAIL | boot log: /(Unable to load model/Exception loading blockstate definition).*(creativeengineering/creativedelight/creativecommon/creativecompat/creativeequipment/creativ... |
| CM-10 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second look-aim fault after an earlier fix: step look.at adds +0.5 to every axis (Steps.java Look: dy=at_y+0.5-eye_... |
| CQ-AL-01 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, (1) quark:permafrost (Froststone) is 'no' in alcohol.md 2.7; the tagged one is immersive_weathering:permafrost, so ... |
| CQ-BP-01 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second fault after the target fix: look.at +0.5 aim puts the placed backpack at z 12073 while the state/be reads us... |
| CQ-CCB-03 | BATCH-FAULT | reclassified from FAIL: r1210c judge, 2026-12-10, row needs a no-JEI modset launch (@modset cpp_chain compat), ran on full-pack client; rerun in its own launch; shell ... |
| CQ-CN-01 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, driver eat step only sees a stack-count drop (Steps.java Eat; gotchas, generators-and-tests #57), so a multi-servin... |
| CQ-FF-10 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second look-aim fault after an earlier fix: step look.at adds +0.5 to every axis (Steps.java Look: dy=at_y+0.5-eye_... |
| CQ-JC-06 | BATCH-FAULT | reclassified from FAIL: r1210c judge, 2026-12-10, jei_uses:create:potion is a fluid; capture screen step only resolves items (CaptureJeiPlugin has no fluid lookup): ne... |
| CQ-LCA-01 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, stale count: boot log reads '71 textures built from installed mods' (CompartmentArt), row and creative_delight.md 4... |
| CQ-RPI-100 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, the 'Food Diversity:' line removal and the 'Diversity: X (contributes Y)' line are made in FoodTooltips on RenderTo... |
| CQ-RPI-101 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, the 'Food Diversity:' line removal and the 'Diversity: X (contributes Y)' line are made in FoodTooltips on RenderTo... |
| CQ-RPI-102 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, the 'Food Diversity:' line removal and the 'Diversity: X (contributes Y)' line are made in FoodTooltips on RenderTo... |
| CQ-RPS-16 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second fault after an earlier fix: a failed command's error text is logged only in the step detail ('STEP 0 cmd ok ... |
| CQ-VH-02 | BATCH-FAULT | reclassified from HARNESS: r1210c judge, 2026-12-10, capture world has no visceral_heap biome (locate: Could not find), so capture H unset; needs a Heap seed or coordi... |
| CQ-WL-01 | BATCH-FAULT | reclassified from FAIL: r1210c judge, 2026-12-10, WTHIT openConfig keybind is unbound (waila.json5 key.keyboard.unknown) and is not a vanilla KeyMapping, so press key.... |
| CQ-WL-08 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second look-aim fault after an earlier fix: step look.at adds +0.5 to every axis (Steps.java Look: dy=at_y+0.5-eye_... |
| FBB-01b | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second fault after the look-format fix: look.from y is the eye height, rows use 100 (floor top) so the eye is insid... |
| FBB-07b | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second fault: look.from y 100 inside the floor (target miss); and jei_search 'Brittle Ice' expects n 0 but frostbit... |
| FBB-10b | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second fault: look.from y 100 is the eye height inside the floor (target reads minecraft:stone at 79 99 -1); use 10... |
| FF-16 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second look-aim fault after an earlier fix: step look.at adds +0.5 to every axis (Steps.java Look: dy=at_y+0.5-eye_... |
| PL-10 | BATCH-FAULT | reclassified from FAIL: r1210c judge 2, 2026-12-10, second look-aim fault after an earlier fix: step look.at adds +0.5 to every axis (Steps.java Look: dy=at_y+0.5-eye_... |
| SQ-TP-17 | BATCH-FAULT | reclassified from FAIL: r1210c runner, 2026-12-10, bootreject regex matched Sodium client mixin WARN; fixed to .*tempad, rerun pair_r; boot log: /(NoClassDefFoundError... |
| CNS-02 | PASS | 6 checks passed |
| CQ-FF-12 | PASS | 6 checks passed |
| CQ-JT-01 | PASS | 5 checks passed |
| CQ-LTP-11 | PASS | 8 checks passed |
| CQ-OB-04 | PASS | 7 checks passed |
| CQ-PSU-02 | PASS | 5 checks passed |
| CQ-PSU-05 | PASS | 5 checks passed |
| CQ-RPI-01 | PASS | 3 checks passed |
| CQ-RPI-104 | PASS | three lines in the row log: pages 0.6/0.5/0.3 ms (diversity icon 0.1/0.1/0.0, meals grid 0.0, first frame 0.3/0.3/0.2); no limit documented |
| CQ-RPI-39 | PASS | 12 checks passed |
| CQ-SINK-04 | PASS | 10 checks passed |
| CQ-SLT-02 | PASS | 4 checks passed |
| CQ-UI-01 | PASS | 9 checks passed |
| CQ-VH-01 | PASS | bootreject (mixin apply, BOP tag/load failures) no match; the client booted and the driver loaded the world |
| CQ-WC-06 | PASS | 2 checks passed |
| CSW-40b | PASS | 8 checks passed |
| SQ-TSY-02 | PASS | client log: [trade sync] applied 14:16:32, Starting JEI 14:16:34 (applied before JEI's reload); server built lines 1 |
| CQ-ABD-01 | LOOK | open look 1: furnace XP 0.35 on the perch and pike slices; Adzuki Curry grid recipe; milk: bucket + 4 bottles -> 4 Milk Bottles and back; driftwood door salvage and th... |
| CQ-BM-15 | LOOK | open look 1: BM-16: MCA babies in MCA skins; BM-15: adults as vanilla, spawn egg icons fine |
| CQ-CDFL-03 | LOOK | open look 1: CQ-CDFL-02: jei_bone_broth shows the Bone Broth fluid as a tan soup, not purple-black or missing texture; the basin, the spout filling a bowl and the 250 ... |
| CQ-CS-07 | LOOK | open look 1: WTHIT on the A1 wheat (30 -60 30): the crop's seasons and whether it is fertile or offseason here. hand: hover the three seeds (fertile / offseason season... |
| CQ-CSW-50 | LOOK | open look 1: CQ-CSW-50: sparkles in glass_dark_a or _b; glass_recipe 8 glass + 1 diamond grit |
| CQ-DRK-01 | LOOK | open look 1: the inventory shot: 14 sprites (mug teas, bottle juices), none purple-black; tooltip READ lines give the names (Turnip Juice is the renamed `turnip_tea`; ... |
| CQ-DRK-02 | LOOK | open look 1: JEI shows the Bayberry Juice fluid by that name; fill the jar with a juice bottle by hand if the empty jar shot is all there is (pouring is a use with the... |
| CQ-DRK-03 | LOOK | open look 1: shots: three tinted lemon juice glasses beside the lemon juice; the mixer and Kettle runs stay hand checks (the runner notes each output) |
| CQ-ELB-16 | LOOK | open look 1: ELB-16 owner: gloves on the arm in first person (glove_first_person, chestplate_first_person); the inventory doll shows them in third person (chestplate_i... |
| CQ-FCB-07 | LOOK | open look 1: shots: polished stone on every face of the three, no dark edge line or stretched strip; the carrot sits on the andesite board |
| CQ-FDB-01 | LOOK | open look 1: the ten 1.3.4 icons, no purple squares; a Display Delight plate of Vegetable Soup and a can that borrows one of these icons show the new art (place one by... |
| CQ-FDI-10 | LOOK | open look 1: CQ-FDI-04: dict_page3 is two pages on from dict_page1; dict_back equals dict_page1 (stops at the first page); dietlog_page2 is the Diet Ladder page; page ... |
| CQ-FDI-11 | LOOK | open look 1: CQ-FDI-01: uneaten_mod_name, _name, _easiest, _hardest in that order as @pass |
| CQ-FDI-12 | LOOK | open look 1: food-tuning #27 (raspberry_pie.md 12.7): eaten_highest_food lists the 5 eaten foods by hunger (bread first), eaten_highest_saturation by saturation points... |
| CQ-FO-73 | LOOK | open look 1: dishes/ingredients #10 log: cooking_oil lists animal fat -> cooking oil and seed -> cooking oil; blubber_uses shows a knife cut to 2 animal fat and soap |
| CQ-GF31-01 | LOOK | open look 1: hand: JEI uses of oak slab / stairs / door in the IE Sawmill: 2 / 3 / 4 sticks plus sawdust |
| CQ-GF31-05 | LOOK | open look 1: hand: hover it: "Points to any structure!" and "Not craftable" |
| CQ-GF31-06 | LOOK | open look 1: bark sides textured (no purple-black checker) on the log and the filled log (myrtrees has no rubberwood wood block) |
| CQ-HH-401 | LOOK | open look 1: info page "Keeps animals near..." on the four unwaxed stages; scarecrow (hay bale + hat + sticks) and crow nest (straw + sticks) recipes and info pages, l... |
| CQ-IDS-02 | LOOK | open look 1: the 19 World tabs right after Tipped Arrows, the four Delight tabs where they were, Baking unchanged, pages filled (compare with the 2026-11-06 client cap... |
| CQ-IDS-03 | LOOK | open look 1: the title plaque stretches to fit the name (shot); the overflow file was written now and holds the chest entry |
| CQ-IDS-04 | LOOK | open look 1: the overflow tint draws over the armor bar (more than 20 points with Detail Armor Bar) |
| CQ-IDS-06 | LOOK | open look 1: the icon dump file is written now; the driver itself loaded the world (this row runs on it); the grep prints nothing (no tool passes the old -Dcecapture.p... |
| CQ-JW-02 | LOOK | open look 1: jw04: Lightning Conversion, four copper rows and sand -> vitrified sand 40% fulgurite; jw11_ham: Knife and Machete Drops pig row as the pass says; jw11_gr... |
| CQ-LCA-02 | LOOK | open look 1: textured like the art in textureswapper/rack/ (one row per kind, 10 woods), no purple-black; tool rack hooks grey |
| CQ-LCA-05 | LOOK | open look 1: both icons are the vanilla Resistance icon |
| CQ-MJ-01 | LOOK | open look 1: MJ-01: three layers bottom to top cookie, lemon cookie, honey cookie; MJ-02: no apple; MJ-07: the same layers in hand, in the inventory and on the replace... |
| CQ-MXS-04 | LOOK | open look 1: icon and name in the JEI shot; the info page is listed |
| CQ-OAT-01 | LOOK | open look 1: bushy at every stage; ripe two tall (VTD-78); an "Unknown block" or bad property = id or age range differs (record) |
| CQ-OB-05 | LOOK | open look 1: dishes/ingredients #43: cave_carrot_uses has a cutting board page with 2 veggie patties as output |
| CQ-PNE-01 | LOOK | open look 1: the printed lines show the mixins applied and the overrides registered (no failure or refusal line) |
| CQ-PRI-02 | LOOK | open look 1: new texture, no magenta checker, edges tile seamlessly (an "Unknown block" = id differs: hand JEI search) |
| CQ-RPI-106 | LOOK | open look 1: food-tuning #4: overview, ladder and effect_screen print 4.99 (never 5 or 5.00); the milestone at 5 is grayed on the ladder |
| CQ-RPI-107 | LOOK | open look 1: CQ-RPI-49: *_default vs *_edited: the diversity page smaller and further right, the ladder page larger and lower; bar and key hovers by hand |
| CQ-RPI-108 | LOOK | open look 1: CQ-RPI-50 (owner): width_40 has no visible seam or gap in the repeated strip; width_0 is Apple Pie's book; GUI scale 4 by hand |
| CQ-RPI-109 | LOOK | open look 1: CQ-RPI-53: as @pass; in ladder_low the unlocks reached at 30 keep the purple frame |
| CQ-RPI-110 | LOOK | open look 1: CQ-RPI-54 / CQ-RPI-31 with the pack gate of 5 (defaultconfigs minFoodsToActivate 5, GATE-1): the counts as @pass |
| CQ-RPI-111 | LOOK | open look 1: CQ-RPI-55: as @pass; the Change hover "5 foods age out" and the Drop hover matching the panel count by hand (hover targets need widget positions) |
| CQ-RPI-112 | LOOK | open look 1: food-tuning #20 / #21: as @pass |
| CQ-RPI-113 | LOOK | open look 1: CQ-RPI-59: grid_after has 5 fewer meals than grid_before, packed from the top left; if change_panel shows no confirm panel, the Change step missed: do it ... |
| CQ-RPI-114 | LOOK | open look 1: food-tuning #18 / #47 / #48 / #60: as @pass (pages past the last Milestones page show the food history; ignore them) |
| CQ-RPI-115 | LOOK | open look 1: food-tuning #19 / #26: icon_fresh shows a fallback item, icon_eaten one of apple, bread, carrot, cookie, melon slice, cooked beef |
| CQ-RPI-117 | LOOK | open look 1: CQ-RPI-66: bonuses_40 shows the permanent Night Vision icon with a green bar (on); click it twice by hand for off / on |
| CQ-RPI-118 | LOOK | open look 1: CQ-RPI-44 / CQ-RPI-33: as @pass |
| CQ-RPI-119 | LOOK | open look 1: CQ-RPI-32: neither shot shows an Apple Pie benefits page |
| CQ-RPI-120 | LOOK | open look 1: CQ-RPI-65: pepper_meals shows three red slices; hover diversity (the family value) by hand |
| CQ-RW-23 | LOOK | open look 1: hand: recipes_wood.md RW-23 to RW-26: smoker and a Create fan with a Smoking Sail on oak, spruce, azalea, crimson; spout and IE Bottling Machine creosote ... |
| CQ-RW-29 | LOOK | open look 1: RW-19: every WTHIT name and the JEI list read Mulberry, no River |
| CQ-SB-09 | LOOK | open look 1: judge the shots |
| CQ-TD-06 | LOOK | open look 1: SeasonHUD "Autumn, Day 13/24 7:30 pm", Xaero time line "Day 253, 19:30", the world re-tints once. hand: calendar item tooltip Year 3 |
| CQ-TSK-01 | LOOK | open look 1: textures present (treated_sticks.md TSK-01 to TSK-05) |
| CQ-TSY-01 | LOOK | open look 1: page through the JER villager category (widget from the `widgets` read, or by hand from the shots): Butcher with the six Barbeque's Delight seasonings and... |
| CQ-TTP-02 | LOOK | open look 1: the Slot line is gold, under the name (stepstool shot); Simple Hats mask, Falconry Glove and Lightman's wallet: hover by hand once (ids not in this row) |
| CQ-TX-01 | LOOK | open look 1: the four shots walk the four crops (coffee, bell, pale and dark pepper, two of each) through their stages under a high randomTickSpeed: no purple-black st... |
| CQ-TX-03 | LOOK | open look 1: the white box on top has a texture and fills the block (CfB's own fridge_top, fridge_side, fridge_back) |
| CQ-UI-02 | LOOK | open look 1: WTHIT names, not translation keys, in each shot (an "Unknown block" chat error = crop id differs: read the id from the item_dict). hand: Amberveils, Ether... |
| CQ-UI-03 | LOOK | open look 1: hand: open the inventory, hover slot 1: "Requires a soul soil and the heat of the nether to grow" |
| CQ-UI-04 | LOOK | open look 1: hand: put water and tea leaves in the Kettle, open it, screenshot with the bar at GUI scale 2; JEI Kettle page: bar 3 px wide centred in the old 5 px slot... |
| CQ-VH-04 | LOOK | open look 1: jump height on porous flesh about half (the jump READ lines: dy); no bounce after the 5-block drop (the after ticks: dy stays 0 once on ground) |
| CQ-VTD-03 | LOOK | open look 1: salt_stage, salt_hand and salt_jei show the thin layer item |
| CQ-WL-07 | LOOK | open look 1: Level lines as the pass says |
| CQ-WL-09 | LOOK | open look 1: Barrier and Structure Void named by WTHIT |
| CQ-WL-10 | LOOK | open look 1: WL-42: opped shows "Barrier"; deopped shows the oak planks behind it or nothing; opped_again shows "Barrier" again without a relog |
| CQ-WL-11 | LOOK | open look 1: honey_6 "(6 / 12)", honey_12 "(12 / 12)"; goblet "Contents: Water" no numbers; splash healing "(1 / 12)" + blue Instant Health II; regen 1:30; lingering 0... |
| CQ-WL-15 | LOOK | open look 1: grass: Burns forever + Rain: Puts it out; coal: green Safe line; soul: Burns forever only; rain frames: red Going out in 8s counting down, then out and no... |
| CQ-WL-16 | LOOK | open look 1: keg_normal Temperature: Normal; keg_lava Warm or Hot; keg_ice a cold reading |
| CQ-WL-19 | LOOK | open look 1: WL-28: station_alone has a red "Device Offline"; station_linked a green "Device Online" and "Connected to ME Security Terminal at 70267, 101, 4" |
| CQ-WL-20 | LOOK | open look 1: hive_server: Bees 2 / 3 then Honey Level 3 / 5; keg: Normal, then Warm or Hot |
| CSW-30 | LOOK | open look 1: CSW-30: hot_nether sway, cold_end shivering, comfortable none; no Cold Sweat gauges in any shot (owner) |
| CSW-32 | LOOK | open look 1: CSW-32: hover the temperature icon (left of the offhand slot) in hover_inventory_open: no hover coordinates are known for the icon yet, so the owner hover... |
| CSW-32b | LOOK | open look 1: CSW-32b: owner hovers the icon with the Thermometer carried and reads the three lines |
| CSW-33 | LOOK | open look 1: CSW-33: breath puffs (End) and sweat drips (Nether) visible in third person (owner) |
| CSW-44 | LOOK | open look 1: CSW-44: jei_iron_boots shows the Cool clothing information page |
| CSW-53b | LOOK | open look 1: CSW-53b: the five WTHIT shots read as the pass says (owner) |
| FF-18 | LOOK | open look 1: FF-18: potato_dough shows the two shapeless recipes (3 dough), potato_dough_uses the knife cut to 2 gnocchi; tofu the Cooking Pot recipe (2 mushrooms + nu... |

Totals (118 driven ids): PASS 17, FAIL 5, BATCH-FAULT 21, LOOK 75 (owner shots or hand checks). Not taken: 68 ids with an earlier PASS / LOOK / OWNER (`perf/runs/r1210c/scope_skipped.txt`).

## 13. r1210s1 stalest wave

Owner request 2026-12-10 (via the orchestrator session): after the never-run waves, keep running the stalest rows until
the owner says stop. Wave 3 = the 60 server test ids of the open-tier TODO rows whose newest verdict (any
`perf/runs/**/verdicts/ID.json`) is oldest, 2026-11-20 to 2026-11-29: `perf/runs/r1210s1/plan.json` (from the
`qbacklog.py` backlog `perf/runs/r1210bk/backlog/plan.json`, ordered oldest verdict first; ids in
`perf/runs/r1210s1/ids.txt`). 51 server, 6 worldgen, 2 long (SQ-EF-02, -06), 1 priority (SQ-PRI-02); 38 drive steps.
Targeted run: no perf session (run default 4; sections 11 and 12 did the same).

- Jars (`jarstamp.py pending`, 14:58): the same 6 build jars newer than `mods/` as section 11 (backportedPowerGrid,
  creativeCalendar, creativeCommon, creativeCompat, creativeElements, creativeLoot), swapped in and pinned by prep_srv.sh.
- Rehearsal: `qrehearse.py` picked 1 row (SQ-GLD-03, last FAIL); not run apart (one extra boot for one row), it runs in
  the drive.
- Preflight: check_all --fast not rerun (orchestrator's 08:15 run, section 11; no tools/ code changed here).

Prescreen (`qprescreen.py --plan-json`, 38 steps; `perf/runs/r1210s1/prescreen*.txt`): 74 likely findings on 10 rows,
4 risk, 37 stale.
- Dead `@code` / `@@code` / `@@sources` paths (BBQ, GAP, MT, PS15B, PTH): the pass-through, boat friction and item
  physics code moved from Creative Compat to Creative Elements in the split (de498278c, 2026-12-06, creative-split #1),
  after every last verdict of this wave. Paths rewritten to the Elements files that exist (metadata only).
- SQ-MT-01 rewritten: `[boat_friction]` is read from `config/creativeelements-common.toml` (MovedKeys carries
  `fleet_footed`, `boat_friction`, `shrapnel`, `item_physics`, `surface`, `melting`, `debug`, `mixins`); `[golems]`
  stays in Compat's file. Lint clean.
- SQ-PTH-07: its section's `@@prep toml creativecompat-common.toml surface.passthrough ...` lines are kept: they apply
  before boot 1, and Elements copies the moved sections into its new file at that boot. NBT key `CreativeCompatPass` and
  the tag namespace `creativecompat:` are unchanged in Elements.
- 37 stale rows (sources changed after `@reviewed`): diffs read; they are file moves to `old_plans_need_execute/`,
  generated open-work tables dropped from writeups, link fixes and rulings that do not touch the rows' steps (Bibimbap
  hidden but still registered with its compost entry, SQ-BBQ-04). All set `@reviewed 2026-12-10`
  (`perf/runs/r1210s1/stale_ids.txt`).
- False positives: SQ-EF-06 (`locate`), SQ-PF-03 (the bot's own tp loads the chunks), SQ-HH-218 and SQ-PTH-07 (bot,
  forceload and marker come from earlier section rows the drive adds as setup, qneeds).

Run notes:
- 14:58 RUNNER.md claimed; game_jvms.sh empty; 26 GB free (need about 13 GB + 10 margin: no cleanup).
- 15:01 `qrun.py drive start r1210s1 --plan-json perf/runs/r1210s1/plan.json` (detached, driver pid 1824958): 39 steps,
  63 rows (setup only: SQ-HH-209 for bot hb1, SQ-EF-05 for a forceload, SQ-PTH-06 for the i06 marker); scratch_timer started.
- 15:02 to 17:13 steps 1 to 37 ran without a stall event (37 boots, about 3.5 min each).
- 16:50 owner asked to wrap up gently (via the orchestrator). 17:13 `qrun.py drive stop r1210s1`: step 38 (PS15B.qb,
  SQ-PTH-25c) was booting, its wait was cut (`failed: server not ready`, a stop artifact, gotchas.md), step 39 (PTH.qb
  section 2, SQ-PTH-07 with setup SQ-PTH-06) never started. Both ids deferred (owner wrap-up); resumable `qrun.py drive
  resume r1210s1`. No reruns. 17:14 game_jvms.sh empty; scratch_timer stopped.
- 17:15 judges (3 scratch-judge agents: s00 to s10, s11 to s22, s23 to s36) filled the LOOKs; no reruns.
  - BF SQ-MDP-17: boot refused, `creativedelight requires creativeelements 1.0.0`: `modsets/port_chain.toml` had no
    Elements jar since the split. Fixed (chain group gets `creativeelements-*.jar`; qtests 29/29), not rerun. The fix
    reaches every `port_chain` row.
  - BF SQ-GAP-04: every rdetail as expected, but the row never read the gold ingot (nuggets) and gold block recipes, so
    the "literal gold only" half was unchecked; rdetail of both added to the row, not rerun.
  - BF SQ-GLD-03: golden honey bottle and milk bucket were removed 2026-11-22 (food/types-and-tuning #26); GLD.qb
    already marks the row superseded by SQ-GLD-17: drop it from run lists.
  - SQ-LE-00 PASS with stale row text: startup.log now says `[jeiRemove] 398 removed items registered`; the row's
    "+22" expectation is stale (rewrite pass).
  - SQ-PS15-16 PASS: the look text says "mulberry leaves"; the override uses `upgrade_aquatic:river_leaves` (wording).

Verdicts (latest per id; RES `perf/runs/r1210s1/sNN_res`; `perf/runs/r1210s1/final_verdicts.json`):

| ID | Result | Evidence |
|---|---|---|
| SQ-LGM-01, -10, SQ-ENC-01, -02, SQ-LBS-00, -03, -04, SQ-PF-03, SQ-PJL-01, SQ-FN-01, -04, SQ-TI-01, SQ-LE-00, SQ-MDP-14, -16, SQ-VP-00, SQ-RDX-03, SQ-EFB-00, SQ-EFB-17, SQ-BBQ-04, -06, -07, -10, SQ-BBQ2-01 | PASS | checks, looks filled from text |
| SQ-CS-01, -04, SQ-CUP-01, SQ-PST-01, -08, SQ-PRI-02, SQ-BREED-02, SQ-VTD8-01, SQ-CDS-02, SQ-HH-228, -448 | PASS | CS-04 spring/summer 1.289 |
| SQ-PS15-16, -24, -30, SQ-RPS-01, SQ-RDB-02, SQ-PROC-01, -10, SQ-PWG-98, SQ-VTD9-01, SQ-SALT2-19, SQ-CCO-08, SQ-CDV-03, SQ-MT-01, SQ-OXD-01, SQ-RD-01, SQ-GAP-04 rdetail half | PASS | MT-01 on the Elements toml |
| SQ-HH-218 | FAIL | water bucket on a trough: PASS, Tank 8, bucket kept; bottle half fine (hearth-and-harvest #16) |
| SQ-HH-1300 | FAIL | Tempting on bot1, cow goals 0, 13.87 blocks away (hearth-and-harvest #17) |
| SQ-MDP-17, SQ-GAP-04, SQ-GLD-03 | BATCH-FAULT | above; MDP-17 and GAP-04 fixed, need a rerun |
| SQ-EF-02, SQ-EF-06, SQ-META31-04 | LOOK | owner: text halves pass (EF-06 sample 1 castle, kept); tp / client look needed |
| SQ-PTH-25c, SQ-PTH-07 | deferred | owner wrap-up |

Totals (60 ids): PASS 50, FAIL 2, BATCH-FAULT 3, LOOK 3 (owner), deferred 2. Write-back: 56 TODO rows logged, `S+` on
30 rows whose every server id now has a latest PASS; new rows hearth-and-harvest #16, #17. 17:20 released.
