<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-31 (r1231): 1.4.0 leftovers 2

Runs step 7 of [plan_1.4.0_leftovers_2.md](../plan_1.4.0_leftovers_2.md) (`generators-and-tests #89`). Batches: `tools/scratch_query/batches/r1231/`.
Results: `perf/runs/r1231/<boot>_res/`. Draft: the rows of steps 1, 2 and 3 and the rewritten faulted rows are written, linted and dry run; nothing
has run.

## 1. Before the first boot

- Build and install Creative Common, Compat, Delight, Worldgen, Atmosphere and Equipment of steps 1 to 3, and Power Grid
  (`python3 tools/jarstamp.py pending`).
- 12 GB of disk were free on 2026-12-31. E1 and E2 refuse to start under 9 GB; E2 cancels both jobs under 8 GB. Remove the servers of A, W and P first.

## 2. Boots

In run order. Times are estimates from the dry run and from r1228b to r1230, with the start of the game and no reruns.

| Boot | Files | What it is | Rows | Minutes |
|---|---|---|---|---|
| A | `a_server.qb` | server without Distant Horizons, new superflat, `spawn-npcs=true` | FO-106, CMP-117, FO-107, RC-221 to RC-223, FF-36, LTP-71, CP-40, PTH-31, CSW-252 to CSW-254 | 25 to 30 |
| K | `k_client.qb` | client, full pack, creative menu off, render distance 12 | FO-108, FO-109, HTD-52, HTD-53, EF-70, CMP-125, JO-27 | 20 to 25 |
| P | `p_pair.qb` | client joined to its own superflat server, creative menu on for this launch only | TP-17, CMP-113, CMP-114, CMP-115 | 20 to 25 |
| F | `k_fog.qb` | client with Distant Horizons, render distance 12 | CMP-98, CMP-124 | 20 to 35 |
| X | `f_frostbitten.qb` | client, Frostbitten Backport alone | FBB-36 | 3 to 6 |
| W | `w_world.qb` | server, new normal world, seed 8675309 | FGD-42, FGD-43, FTW-01 | 25 to 35 |
| E1 | `e_end.qb` 1, `e_pair.qb` 1 and 2 | server with Distant Horizons, End to 32 chunks; then two pairs: control, 24 chunks | CMP-116, CMP-118; CMP-119; CMP-120 to CMP-123 | 55 to 75 |
| E2 | `e_end.qb` 2, `e_pair.qb` 3 | the same world, End to 100 chunks; then a pair with the shipped 96 | CMP-126; CMP-127 | 90 to 150 |

Together about 3 hours to the end of E1, then E2. E2's time comes from Chunky's 11 to 23 chunks a second in the overworld and is not measured in the
End: `r1231_end.py report --to 100`, the last step of CMP-118, prints a better one from E1.

```
B=tools/scratch_query/batches/r1231; R=perf/runs/r1231; GAME=~/.cache/ce_capture/game; OUT=<scratchpad>/r1231a
A  $B/boot.sh prep $OUT r1231a a_server:1; $B/boot.sh up $OUT; $B/boot.sh run $OUT $R/a_res a_server; $B/boot.sh wait $R/a_res a_server; $B/boot.sh down $OUT
K  python3 tools/client_capture/run_captures.py serve --game $GAME --option renderDistance=12 \
     --file $PWD/tools/scratch_query/r1231_probe.js=kubejs/server_scripts/zz_r1231_probe.js;
   python3 tools/scratch_query/qrun.py client $GAME $B/k_client.qb $R/k_res; python3 tools/client_capture/run_captures.py stop --game $GAME
P  bash tools/scratch_query/prep_srv.sh <scratchpad>/r1231p r1231p A;
   CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair <scratchpad>/r1231p $GAME $B/p_pair.qb $R/p_res \
     --config config/creativecommon-common.toml:creative_menu:disabled=false
F  $B/client_own.sh fog $GAME $R/f_res
X  $B/client_own.sh fbb $R/x_res
W  as A with OUT=<scratchpad>/r1231w, level r1231w, w_world:1, w_world, $R/w_res
E1 $B/end.sh small <scratchpad>/r1231e $GAME $R/e_res
E2 $B/end.sh full <scratchpad>/r1231e $GAME $R/e_res
```

- `end.sh` writes the server's `serverGeneration` and `sendStoredTerrain` between the launches, empties the client's store of server terrain (one from
  before the run is kept as `Distant_Horizons_server_data.before_r1231`) and takes no flight recordings.
- CMP-119 leaves the player in the End, so the later launches log in there.
- Numbers of the End (time of each job, sizes, heap): `r1231_end.json` in the results of E1 and E2; they go to `deploy/RUNBOOK.md` section 7 step 5.
- Two probes outside the batch folder: `tools/scratch_query/r1231_probe.js` (`/zr31`), and for F the `tweaks_probe.js` of
  `todo/build_1_4_0/tests_draft/`: the copy in `tools/scratch_query/` has no `/zct fog`.
- W uses no probe: the `/reload` that brings one in drops Chunky's commands. `wait` ends after 580 s; call it again.
- FO-106 reads `logs/latest.log`, which rolls at midnight.

## 3. Rewritten rows

| Row | Fault before | Now |
|---|---|---|
| CQ-FF-04 | its reject also read the list of the potato uses (twice, r1230) | FF-36, server row (named FF-04 in the logs, a number a sea pickle test has): only the summary line of each item is judged, no reject over a list |
| SQ-PTH-31 | the only spider of the barbed wire corridor climbed and died of the wire (r1230) | PTH-31: three spiders per corridor, 400 health, no collision, the fastest counts |
| CQ-FTW-01 | the 2 loose moss carpets of Terralith's witch hut counted as washed out | FTW-01, server row: three caves, other plants judged strictly, up to 4 carpets allowed; the look passed on 2026-12-24 |
| FBB-36 | deferred for want of a 26.4 client jar | the launcher has one (26.4-rc-1); `offline = true` cannot fill a cache by design, so the row uses the jar and the local sounds |
| CQ-CMP-98 | `vista *` without a biome left the soul sand valley (r1228b) | CMP-98: the biome is named, distances of M8 (64 or 96 to 128), render distance 12 |
| SQ-TP-17 | a boot reject matched another mod's class; the aim hit the floor | TP-17: narrow reject, each aim proved by a target read; one client and one server bot |

## 4. The count of mushroom colonies (FGD-43)

`r1231_check.py colonies` counts the starts of each placed feature that end on a fitting floor in the generated terrain itself, and makes the expected
number of chunks from the rates. The accepted range is that number with 2.6 standard deviations and the error of the count (40 %, in caves up to 3 times).

- Checked on three saved worlds with their old rates: cave carrots 430 chunks found, 384 expected; colonies in lush caves 4 and 7, in caves 3 and 0.6.
- In those worlds no colony stands on stone or deepslate: 22 blocks on moss, 5 on rooted dirt, 1 on blackstone. The rule tries stone floors, but
  `MushroomColonyBlock.canSurvive` wants less than 13 light there, and a chunk that is being generated has no light data yet (likely cause, not
  proved in a game). If stone held them, the new rates would give about 12 times as many cave colonies.

- The main session leaves the light rule as it is and records the question for the owner: FGD-43 reports the cave colonies and does not judge them.

## 5. What the rows do not cover

- CSW-253: drowning, sonic boom, Guardian beam and berry bush come from the probe with the game's own damage sources. A real Guardian adds a melee
  hit after its beam (from the game's code, not tested), which the melee rule lowers.
- CMP-115: the upgrade in the Skyhook is not one it takes; only its storage is tested.
- The End inside 24 chunks is the center island and empty space, so CMP-118 builds 16 white towers there to make the fog visible. The outer islands
  are in CMP-127 only.

## 6. Verdicts

Judged 2026-12-31 from `perf/runs/r1231/a_res` and `k_res` (boots A and K): PASS 11, BATCH-FAULT 7, product FAIL 1 (HTD-53), LOOK 1
(EF-70). Passed: CMP-117, CP-40, FF-36, FO-106, FO-107, FO-108, FO-109, JO-27, LTP-71, RC-221, RC-222.

| Row | Result | Evidence |
|---|---|---|
| RC-223 | BATCH-FAULT | 0 recipes make or take only these items (`alone=0`); the 2 shared ones take any food (diet log, Biomancy digesting). All 3 gives worked; the line has 4 spaces after `Gave 1` |
| SQ-PTH-31 | BATCH-FAULT | The one reinforced cobweb spider hung in front of the web; timing started one block before it. From the first web block: 36 ticks, open lane 30; every check passes on the same log |
| CSW-252 | BATCH-FAULT | 8 sources 0.4. Fan lava first hits 1.6 against 4 (0.4); after 4 s the fan had warmed the bot out of Freezing (inferred: both its hits unreduced from there), so the largest hit read 0.75 |
| CSW-253 | BATCH-FAULT | Drowning, sonic boom, beam, berry bush, Harming and Wither 1.0. No void hit: Forgiving Void catches the bot first; its fall hit (64 to 25.6) is lowered like any fall |
| CSW-254 | BATCH-FAULT | Chilly 2.85 against 3 (0.95). Cold: no hit on the freezing bot; a clay golem (takesapillage) was attacking the zombies on its side |
| HTD-52 | BATCH-FAULT | Blazing Sauce reads `Fire Immunity (3:00)`, the pack's name of Fire Resistance; the other 11 checks passed |
| CMP-125 | BATCH-FAULT | Fog 96-128 (wastes) and 83-128 (soul sand valley) pass; the boot reject matched Mixin's WARN about the absent `ClientApi` target of `DhPortalPassMixin` (`@Pseudo`, gated off without Distant Horizons). The shots' look is open |
| HTD-53 | FAIL | 985 foods read, 0 doubled lines. 1 food flagged: Cave Skewer draws `Hunger potion.potency.7 (0:03)`, a raw key |
| EF-70 | LOOK | Shots match the 4 looks: 2 frost icons alone; 2 frost then iron, 9.5 in all; 12 with netherite, 2 on a second row; 10 netherite and no frost after. Final look: owner |
| CMP-124 | PASS | Boot F. No crash in 11 trips; both shots show the same terrain edge, about 700 blocks out (render distance 12 alone ends at 192), the same sky; the Nether's fog still ended at 128 |
| CMP-98 | BATCH-FAULT | Boot F. All five fog distances pass (96, 64, 96, 96, 74 to 128), three shots show it; the crimson shot stood in front of a wall and the warped one in a hollow, though the probe called both views free. Rerun |
| FBB-36 | PASS | Boot X. 275 files, 106 from the local jar and 169 launcher sounds, no download; the Parched is textured |
| FGD-42 | to rerun | Boot W ran on a flat world (rig: `chain.sh` passed no world group), so its rows say nothing; FGD-43 and FTW-01 with it |

Reruns of the same day (`a_rerun`, `k_rerun`, `f_rerun`; Creative Delight reinstalled 2026-12-31 08:07):

| Row | Result | Evidence |
|---|---|---|
| RC-223, CSW-254, HTD-52 | PASS | - |
| HTD-53 | PASS | 0 raw level names after `potion.potency.6` to `.9` were added; the fault below is fixed |
| CMP-98 | PASS | Fog 96, 64, 93, 96, 74 to 128; five long views, each closed at 8 chunks, no distant terrain. The owner's look stays in user_checks |
| CMP-125 | PASS | `k_rerun2`: both views closed at 8 chunks, colors as in CMP-98 (`k_rerun` was shot 3 s after arrival, with chunks missing; the row now waits 25 s) |
| CSW-252 | PASS | `a_rerun2`: 9 kinds 0.4 (before, the zombies had pushed the bot out of the arrow's line) |
| CSW-253 | PASS | `a_rerun2`: 8 kinds 1.0, frost damage given directly (an effect given by command does not cool the body) |
| PTH-31 | PASS | `a_rerun2`: every web and wire lane crossed, reinforced cobweb 2 of 3 at the speed of the open lane; its zombie part passed too. 0 of 3 in `a_rerun` was the rig: most spiders do not see the golem under the low ceiling |
| CMP-113, CMP-114, CMP-115 | PASS | Boot P with 4.5 and 2.6 GB heaps |
| TP-17 | PASS | Twice stopped under 1.5 GB of free memory (client 5 GB, server 4, then 3). Third time: marker, chronomark and twister open, the looks pass; the metronome was uncharged (opens nothing by design) and the workstation stood one block nearer than the row read. `p_rerun`, both corrected: every screen opens, the looks pass |
| FGD-42, FGD-43 | PASS | 12,996 chunks of a normal world; counts in the [decisions doc](../plan_1.4.0_leftovers_2_decisions.md), L2-D1 |
| FTW-01 | PASS | Failed first: 1 glow berry and 1 glow berry pip in one of three caves: a cave vine under a washed-out piece breaks one tick later. Fixed in Creative Worldgen (`FirstTickWater.onSchedule`), installed 09:20. `w_rerun` in a new world: no plant item but 2 jungle saplings (leaves) |
| CMP-116, CMP-118 | PASS | Boot E1: Chunky 4,225 chunks in 84 s, Distant Horizons 4,096 in 11 s (mostly empty space); End files 31 MB, database 0.7 to 3.5 MB |
| CMP-119 | PASS | Nothing past 12 chunks. Two earlier runs do not count: in the first the client had no server entry, in the second it logged in at the edge, which the row did not allow for (now it does) |
| CMP-120, CMP-121, CMP-122 | PASS | 41 of 41 sections within 24 chunks, none past them; the rest of the area without a new login; ten trips; the server's files unchanged. Two faults first, below |
| CMP-123 | LOOK (owner) | Agent's reading: the towers at 12, 16, 20 and 23 chunks fade into the purple in all four directions, no edge or hole |
| CMP-126 | PASS | Boot E2: Chunky 40,401 chunks in 988 s, Distant Horizons 40,000 in 35 s; End folder 239 MB, database 30 MB; live heap 2.2 GB |
| CMP-127 | LOOK (owner) | Checks pass: 1,754 of 1,761 sections within 96 chunks, none past them, the server's files unchanged, live heap 2.2 GB. Agent's reading: outer islands on the horizon in all four directions, fading into the purple |

**Product FAIL, fixed (HTD-53).** `CanServingsTooltip.line`
(`development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/food/CanServingsTooltip.java:52`) builds the level as
`potion.potency.<amplifier>`; vanilla names only 0 to 5, and the Cave Skewer gives Hunger with amplifier 7
(`development/creativeDelight/src/main/resources/kubejs_startup/hostiledelight/hostile_items.js:51`). Proposed fix: add
`potion.potency.6` to `potion.potency.9` (`VII` to `X`) to an English lang file of ours.

**Rig fault, fixed (CMP-119 to CMP-121).** The test client joins with `--server`, which leaves no server entry; Distant Horizons takes that
session for a replay and ignores every message of the server. `CaptureDriver.setServerEntry` sets one at the join.

**Product FAIL, fixed (CMP-120).** 33 of 41 sections came: Distant Horizons 3.4.1 takes a point 8 chunks southeast for the middle of an area
(`DhChunkPos.centerBlockPos`), so 96 chunks around 0, 0 were about -88 to 103. `DhStoredTerrain.centerChunk` names the chunk that puts the
middle at 0, 0 (24 -> -28 to 27, 96 -> -100 to 99, on the real classes). Installed 2026-12-31 10:47.

Batch fixes (default 11), expected behavior unchanged unless said:

- BF-FIX CMP-98: `tweaks_probe.js` used `Math.PI`, which this script engine does not have, so every direction read the player's block 0,0,0 as
  free; the number is written out now (both copies of the probe; no pack script uses a `Math` constant).
- BF-FIX boot W: `boot.sh prep` takes the world group from `GROUP`, and `chain.sh` passes B (normal world).
- BF-FIX RC-223: shared recipes allowed, only the diet log and Biomancy digesting ids (changed expectation: they take any food, not these
  items); `Gave 1 +\[`.
- BF-FIX PTH-31: `r1231_check.py spiders` times from the first web block.
- BF-FIX CSW-252: lava fan runs 1 s (was 5).
- BF-FIX CSW-253: the void hit is `OUT_OF_WORLD` from `/zr31 hit`, no fall under the world (`r1231_probe.js` kind `void`).
- BF-FIX CSW-254: clay golems and other entities in the cell area are killed before the zombies.
- BF-FIX HTD-52: expects `Fire Immunity` (changelog 1.3.0 rename); the Suspicious Stew reject lists both names.
- BF-FIX CMP-125: the boot reject skips Mixin's `Error loading class:` WARN lines only.

Reruns: the five server rows are in `perf/runs/r1231/rerun.plan.json` (`qrun.py drive start r1231r --plan-json perf/runs/r1231/rerun.plan.json`);
HTD-52 and CMP-125 need the K client of `chain.sh` (then `qrun.py client GAME tools/scratch_query/batches/r1231/k_client.qb
perf/runs/r1231/k_rerun --rows HTD-52,CMP-125`).
