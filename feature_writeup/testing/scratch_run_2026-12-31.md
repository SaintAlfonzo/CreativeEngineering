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
| A | `a_server.qb` | server without Distant Horizons, new superflat, `spawn-npcs=true` | FO-106, CMP-117, FO-107, RC-221 to RC-223, FF-04, LTP-71, CP-40, PTH-31, CSW-252 to CSW-254 | 25 to 30 |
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
| CQ-FF-04 | its reject also read the list of the potato uses (twice, r1230) | FF-04, server row: only the summary line of each item is judged, no reject over a list |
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

None yet.
