# Scratch run 2026-12-06 (r1206)

## 1. Scope

Owner request 2026-12-06 (chat, relayed by the main session a841f521): "execute scratch testing on the latest changes,
lowest effort to highest effort first". Targeted run: the work built and installed 2026-12-04 to 2026-12-05 that had
no scratch run yet. Run unattended (skill `scratch-test`, "Unattended running"); owner questions are held for the
hand-over. Perf capture skipped (targeted run).

Taken (TODO row ids):

- Serious fixes (plan_dated_fixes.md rulings): `drinks #20`, `seasoning #31`, `gear-tuning #1`, `gear-tuning #3`,
  `dyeing #7`, `dyeing #8`, `misc-gameplay #4`, `mob-and-block-tweaks #5`, `hostile-delight #2`, `hostile-delight #3`,
  `potions/potions #5`, `earth-fill #2`, `pack/server #25`, `pack/server #37`, `performance-and-server #19`,
  `server-stability #1`, `#2`, `#3`, `#5`, `#6`, `worldgen/biomes #9`, `sky-villages #1`.
- Item physics 2 steps A to D: `item-physics #12`, `#13`, `#14`, `#16`, `#17`, `#19`, `items/item-physics #7`.
- Shocked and electrified blocks: `effects #29`, `#30`, `#31`, `electrified-blocks #2`, `#3`, `#4`, `#7`.
- Creative Oxidation P5, P8c: `mod-integration #32`, `#105`.

Not taken: Yuushya (r1204y ran it), generators-and-tests and tooling rows (used only), plan_dated_fixes 3.1 backlog,
Planned rows.

## 2. Jars and setup

Every jar the rows need is in `mods/` (installs 2026-12-04 20:36 to 2026-12-06 02:51, `jar_archive/installed.csv`);
`jarstamp.py pending` lists only backportedPowerGrid (not needed). `check_all.py --fast`: 57 PASS, 1 FAIL
`spelling_docs` (a doc word, not tooling). Disk 22 GB free at preflight; `qclean.py --old` freed 2.4 GB.

Drives run from the chain `perf/runs/r1206/queue.txt` (unit `r1206-drive`, `QROWS_DIR` = r1201d rows, `JFR_MAX=300m`).
Plans and id lists: `perf/runs/r1206/`.

| Drive | Plan | Content |
|---|---|---|
| r1206a | `a.plan.json` | 17 existing superflat server rows (one-command, script and mechanics checks) |
| r1206n | `n.plan.json` | new rows `tools/scratch_query/batches/r1206/` (item physics, Shocked, electrified blocks, dumps, boot errors) |
| r1206w | `w.plan.json` | 12 worldgen and new-chunk rows (salt, earth fill, sky villages, falling blocks, pregen, End biomes) |

## 3. Run notes

- 03:27 preflight by the main session (claim, `check_all --fast`, `game_jvms.sh` empty, disk); runner subagent from 03:27.
- 03:31 rows repaired before the run (docs-led, not from a result): SQ-W2G-09 expects the brown toolbox and copper valve
  handle (DF2; dyeing.md P3), soaping a red toolbox; SQ-WO-20 teleports G back before the second punch
  (`mob-and-block-tweaks #5` log); SQ-W2E-06F and SQ-W3G-06M drafts got steps (their crash fixes are built).
- 03:31 chain started with r1206a (12 steps, 32 rows including setup rows, ETA 05:22).
- 03:45 new rows in `tools/scratch_query/batches/r1206/` (lint clean, never run): `ip2.qb` SQ-IP-28 to -46, -49, -50
  (item physics 2), `shock.qb` SQ-ELB-01, -02, -04, -05, -12, -15, -17, -18 (written by a row-writer agent; SQ-ELB-06
  and -13 left `@draft`: random use needs a client answer, row power needs IE's wire network), `misc.qb` SQ-TL-13
  (dumps off tick), SQ-PF-43 (`/ccswap items` keeps unrolled loot), SQ-PF-42 (fresh-boot ERROR lines), `client.qb`
  CQ-ELB-01 (client walk lock), CQ-ELB-16 (worn gloves, shots), CQ-IP-46 (JEI names). Pre-screen: 0 likely findings
  for n.plan.json; w.plan.json 1 (SQ-SVA-06 `locate` position, not a load: false positive). Rehearsal skipped: every
  new row is short and never ran, so drive r1206n is the rehearsal; faults are fixed and rerun (run default 11).
- 03:49 queue: r1206a, then r1206n (32 rows, 4 steps), then r1206w (12 rows, 6 steps); client rows after the drives.
- Held (row writer): SQ-EF-14 probably cannot fail-or-pass on a bot: the server walk lock drops player move packets
  (`ServerGamePacketListenerShockedMixin`), perfBot `moveto` moves with server physics and sends none. CQ-ELB-01
  tests the lock on a real client instead.
- 04:19 r1206a done (12 of 12 steps); r1206n started 04:16 by the chain. Judged by the runner: SQ-CC12-02, SQ-CIF-04b,
  SQ-GAP-03 LOOKs PASS. SQ-CIF-04b boot (Common + Compat + Calendar + Equipment) still logs 2 NCH ERRORs in startup.log:
  `shaped arrow_to_1_air_by_shaped` and `shaped leather_to_1_air_by_shaped` (likely archery.js line 279 split arrow and
  line 296 quiver, unguarded): `gear-tuning #1` not fully fixed.
- 04:25 FAIL SQ-W2G-09 (DY-12 soap part): blue dye leaves the red mystical flower alone (dyeing #8 fixed), but soap turns
  it into `botania:white_mystical_flower`; DY-12 says soap does nothing. DY-05 (brown toolbox, copper valve handle) and
  DY-10 (framed glass clear) pass.
- 04:25 FAIL SQ-W2FP-06: HTD-11 bot in water with Dioxide 14 s: air -17, health 20, effect list empty (r1204: air 2,
  Dioxide kept); the Blazing Apple gives Fire Resistance I, not II (same in r1204e5).
- 04:26 BF SQ-EF-14 (not simple: bots send no move packets; CQ-ELB-01 covers EF-08 on a client). BF-FIX SQ-W2E-08: the
  four DF4-capped effects read amplifier 0 now (armor_effects.md still says II); rerun queued.
- 04:28 new row SQ-DSP-01 (misc.qb): SQ-W2G-01 covers only the fire charge dispenser, not flint and steel, so
  `misc-gameplay #4` had no check; queued with the rerun (`perf/runs/r1206/rerun.txt`).
- 04:37 r1206n done (4 of 4 steps). Judged: 18 PASS (IP-28, -31, -32, -34, -36 to -46, ELB-01, -02, -05, -12, -15,
  -17; TL-13; PF-42). FAIL SQ-IP-49: walking speed in 2 deep lava with Fire Resistance 0.0777 blocks a tick, in water
  0.0707, with Lava Swimmer 0.0702: Fire Resistance lava is not slower than water (IP-49: about a quarter).
  SQ-TL-13: /dumpall 22 dumps in 27.5 s with one 27.5 s tick (was up to 326 s); writes are off the tick (698 `dump
  written` lines), the conversion is not (known open part). SQ-PF-42: 312 ERROR lines, 0 NoneBiomeModifier; new
  signatures against the baseline: Separated Leaves 18, HangingEntity invalid position 3, EventSubclassTransformer
  ClassNotFound TextureSheetParticle 3.
- 04:40 BF-FIX (rerun drive r1206r2, 8 rows): SQ-IP-29, -30 (shard path faster than the per-round counts assumed; the
  outcomes were right), SQ-IP-33 (sunk-bottle box too low; tankard still a tankard 2 s after it formed: read again
  later), SQ-IP-35 and SQ-ELB-04 (bots not where they spawned: tp added), SQ-IP-50 (Peaceful despawns the cubes: own
  Normal section), SQ-ELB-18 (IE armor results print `{Damage:0}`). SQ-PF-43 FAIL: the chest minecart was gone after
  `/ccswap items` (chest LootTable kept, stone kept); the row now reads the cart before the scan too.
- 04:39 r1206r1 done: SQ-W2E-08 PASS on the DF4 levels; SQ-DSP-01 PASS (dispenser flint and steel lights a fire, keeps
  the tool with 1 damage, throws nothing). 04:38 r1206w started (8 steps, 17 rows incl. setup); r1206r2 runs after it.
- 04:50 SQ-SALT-04 FAIL (r1206w step 3): 26 salt layers on `hearthandharvest:placed_rock_salt_block` (9) and stone
  (17), no `salt:raw_rock_salt_block`, no salt block. SQ-GFB-03 PASS. SQ-EFB-10 ran without a freeze (look open).
- 05:05 owner (via the main session): wrap up gently. 05:06 chain stopped (`queue.txt.stop`), `drive stop r1206w`; the
  driver stopped in step 4 (SVA) before its first row; `game_jvms.sh` empty.

## 4. Verdicts

Latest result per row (r1206a, r1206n, r1206r1, r1206w steps 1 to 3; Wise Oak setup rows left out). Counts: PASS 39,
FAIL 4 (+ SQ-IP-49 judged FAIL, shown HARNESS for its shell exit), BATCH-FAULT 8, LOOK 1.

| ID | Result | Evidence |
|---|---|---|
| SQ-CC12-02 | PASS | shell: config written; 0 KubeJS errors in server.log and startup.log (s00 boot) |
| SQ-CIF-04b | PASS | mods: architectury, cdevperfbot, calendar, common, compat, devtools, equipment, kubejs, rhino, Serene Seasons only; no class or mixin error. Note: startup.log has 2 NCH ERRORs (shaped arrow_to_1_air, leather_to_1_air: archery.js split_arrow line 279 and quiver line 296 unguarded), gear-tuning #1 |
| SQ-RSP-08 | PASS | 4 checks passed |
| SQ-WO-19 | PASS | 7 checks passed |
| SQ-WO-20 | PASS | 3 checks passed |
| SQ-WO-21 | PASS | 3 checks passed |
| SQ-GAP-03 | PASS | 5 bushierflowers biome modifier files each 1 creativeworldgen:off; region census 0 bushierflowers blocks in 1444 chunks; boot log 0 NoneBiomeModifier lines, 316 ERROR lines |
| SQ-W2FP-06 | FAIL | no line matches /verb=player name=w2ba effects=(\S*,)?minecraft:fire_resistance:1:5\d\d\b/; /verb=player name=w2wa .* health=20\b/ matched: [06Dec2026 04:01:30.789] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=player name=w2wa dim=minecraft:overworld x=885.5 y=-60 
| SQ-W2FR-07 | PASS | 3 checks passed |
| SQ-W2E-06F | PASS | 6 checks passed |
| SQ-W2E-08 | PASS | 15 checks passed |
| SQ-W2G-01 | PASS | 10 checks passed |
| SQ-W2G-09 | FAIL | no line matches /\] W2D flower_kept/ |
| SQ-W3D-08 | PASS | 20 checks passed |
| SQ-W3G-06M | PASS | 5 checks passed |
| SQ-EF-14 | BATCH-FAULT | reclassified from FAIL: r1206 runner 2026-12-06: perfBot moveto moves with server physics and sends no move packets; the Shocked walk lock drops player move packets (ServerGamePacketListenerShockedMixin), so a bot always walks (reached, 9.74 blocks). Not simple: needs a client row (CQ-ELB-01); no line 
| SQ-OXD-17 | PASS | 11 checks passed |
| SQ-IP-28 | PASS | 19 ash from 64 planks, no planks left (4 s) |
| SQ-IP-29 | BATCH-FAULT | reclassified from FAIL: r1206 runner: the per-pit count assumed both rounds differ; 2 of 6 pits were already dirty shards at 7 s (shard path faster than the 5 s step), so counts 4 and 9. Outcomes: dirty glass 16 x3, clear shard 48, final dirty shards 35 to 48 in all 6; red pit dirty shards at 7 s (red 
| SQ-IP-30 | BATCH-FAULT | reclassified from FAIL: r1206 runner: same round-count fault as SQ-IP-29; dirty panes 32 x3, clear shards 33 x2, one already dirty at 7 s; final dirty shards 24 to 33 in all 6; count /\[cdevtest\] verb=items items=(quark:dirty_glass_pane:32/quark:clear_shard:([1-9]/[1-5]\d/6[0-4])/-) stacks=/ = 5, want
| SQ-IP-31 | PASS | 4 checks passed |
| SQ-IP-32 | PASS | 3 checks passed |
| SQ-IP-33 | BATCH-FAULT | reclassified from FAIL: r1206 runner: water channel 1 deep (y -61 block), the sunk bottle rests at -61.0, outside the y -62 dy 0.9 test box; other reads: stew 1 ash, glass bottle, bucket, tankard; tankard still a tankard 2 s later (read again later in the rerun); no line matches /\] IPR D33 water bottl
| SQ-IP-34 | PASS | all three pits empty at 5 s; the hiss is a sound (not judged) |
| SQ-IP-35 | BATCH-FAULT | reclassified from FAIL: r1206 runner: bot spawned at 13283.5 13002.5 was found at 13266 12985 (no tp after spawn), 17 blocks from the fire, so no splash reached it; the lingering cloud was there; no line matches /name=pb35 .*effects=\S*minecraft:speed/ |
| SQ-IP-36 | PASS | 3 checks passed |
| SQ-IP-37 | PASS | reads in order: 2 ingots (+1 ash), 1 ingot (+1 ash), 3 nuggets (+1 ash), shovel 2 nuggets |
| SQ-IP-38 | PASS | stone pickaxe 3 cobblestone; 20 wooden pickaxes 6 ash; lava basin empty |
| SQ-IP-39 | PASS | 5 checks passed |
| SQ-IP-40 | PASS | 6 checks passed |
| SQ-IP-41 | PASS | 4 checks passed |
| SQ-IP-42 | PASS | 8 checks passed |
| SQ-IP-43 | PASS | 4 checks passed |
| SQ-IP-44 | PASS | Pos y: leaves -59.0 on soul sand, mud, honey; planks -59.125, -59.125, -59.0625 |
| SQ-IP-45 | PASS | server part: 6 recipes with 1 output, no Quark/Clayworks clean glass; JEI view left to the owner (client) |
| SQ-IP-46 | PASS | server part: makes n=0 for the 5 gilded rose tools and the drill; JEI search is CQ-IP-46 |
| SQ-IP-49 | HARNESS | shell exit 1: IP49 water 0.0707 fire_res lava 0.0777 lava_vision lava 0.0702; FAIL: speed_bpt water 0.0707, Fire Resistance in lava 0.0777, Lava Swimmer in lava 0.0702: fire-resistance lava walking is not slower than water (IP-49 wants about a quarter); bots walk on the channel floor, server physics |
| SQ-IP-50 | BATCH-FAULT | reclassified from FAIL: r1206 runner: group A superflat runs Peaceful, both magma cubes despawned before the Pos read; moved to its own Normal section, rerun; no line matches /\] IPR M50 small on the surface/; open look 1: IP-50: small one stands and hops on the surface (y about -60.11 or above), the l
| SQ-PF-43 | FAIL | no line matches /has the following entity data: "minecraft:chests/abandoned_mineshaft"/; open look 1: PF-43 profile part (ItemMerges#onServerTick under 2 ms a tick under bot load) is not driven here |
| SQ-TL-13 | PASS | 22 dumps done in 27.5 s; 698 'dump written' lines, writer idle; one 27.5 s tick (Can't keep up 27479ms; was up to 326 s): the conversion is still on the tick (open part of server-stability #5) |
| SQ-ELB-01 | PASS | 8 checks passed |
| SQ-ELB-02 | PASS | 3 checks passed |
| SQ-ELB-04 | BATCH-FAULT | reclassified from FAIL: r1206 runner: bots were not teleported after the join (SQ-IP-35 saw one 17 blocks off), so zombie A (Shocked I) had no target to turn to; B stayed and kept yaw, C walked; tp added, rerun; no line matches /\] ELB4 A_TURNED\s*$/ |
| SQ-ELB-05 | PASS | 3 checks passed |
| SQ-ELB-12 | PASS | 15 checks passed |
| SQ-ELB-15 | PASS | 26 checks passed |
| SQ-ELB-17 | PASS | 7 checks passed |
| SQ-ELB-18 | BATCH-FAULT | reclassified from HARNESS: r1206 runner: IE armor results print {Damage:0} after *1 in the makes reply; captures allow it, rerun; capture FH: no line matches /verb=makes id=(\S+) result=immersiveengineering:armor_faraday_head\*1 serializer=minecraft:crafting_shaped/; capture FC: no line matches /verb=
| SQ-PF-42 | PASS | 312 ERROR lines (baseline 361 less 69 BE-01 = 292, cap 330); 0 NoneBiomeModifier; new signatures not in the baseline: Separated Leaves 'Block biomesoplenty:... from' 18, HangingEntity invalid position 3, EventSubclassTransformer 'error building event handler' (ClassNotFound TextureSheetParticle) 3 |
| SQ-DSP-01 | PASS | 4 checks passed |
| SQ-GFB-03 | PASS | 6 checks passed |
| SQ-EFB-10 (earth, the beard band) | LOOK | open look 1: the three count blocks (plains, river, desert village; box = start box, 8 layers under its bottom): the fill is native ground (dirt and grass in plains, sand and sandstone in desert), stone only where the ground was stone; LOOK at one desert village edge from below the se
| SQ-SALT-04 | FAIL | no line matches /verb=count block=vintagedelight:salt n=[1-9]\d* on=\S*salt:raw_rock_salt_block/; no line matches /verb=count block=salt:raw_rock_salt_block n=[1-9]/; after 300 random-tick rounds raw rock salt count still 0 (no salt:raw_rock_salt_block placed at all) |

## 5. Wrap-up (owner, 2026-12-06 05:05; last server stopped 05:06)

### Not run (deferred, owner wrap-up)

- r1206w steps 4 to 8: SQ-SVA-06, SQ-EFB-04, -07, -09, -21, SQ-GFB-02, -04, SQ-WGE-01b, SQ-W4W-03.
- r1206r2 (reruns of the repaired rows): SQ-IP-29, -30, -33, -35, -50, SQ-ELB-04, -18, SQ-PF-43.
- Client rows (`batches/r1206/client.qb`): CQ-ELB-01, CQ-ELB-16, CQ-IP-46; and CQ-OXD-05 (`batches/r1205/C1_compat.qb`).
- Drafts: SQ-ELB-06 (needs a client), SQ-ELB-13 (row power through IE's wire network).

### Resume

1. `rm -f perf/runs/r1206/queue.txt.stop`; claim RUNNER.md.
2. `queue.txt` still lists r1206w (resumes at step 4) and r1206r2. Start: `systemd-run --user --unit=r1206-drive --collect
   -p OOMPolicy=continue -E PATH="$PATH" -E QROWS_DIR="$PWD/tools/scratch_query/batches/r1201d/rows" -E JFR_MAX=300m
   --working-directory="$PWD" bash tools/scratch_query/drive_chain.sh perf/runs/r1206/queue.txt`
3. Then the client rows: `run_captures.py serve`, `qrun.py client GAME tools/scratch_query/batches/r1206/client.qb RES`.

### Owner questions

DF14 to DF18 in [plan_dated_fixes_decisions.md](../plan_dated_fixes_decisions.md); findings in
[plan_dated_fixes.md](../plan_dated_fixes.md) 3.5.

### Open looks

SQ-EFB-10 (desert village edge from below). Client looks: ELB-01 zoom and II/III locks, ELB-16 worn gloves, IP-45 and
IP-47 JEI, OXD-09 and OXD-16 (CQ-OXD-05).
