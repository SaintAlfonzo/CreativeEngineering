<!-- SPDX-License-Identifier: GPL-3.0-only -->
# plan_1.3.1 tooling: investigations, execution order and section 9 decisions

Written 2026-12-01 (plan session, read-only) for [plan_1.3.1.md](../plan_1.3.1.md) sections 3.3b F4, 3 (E36, E37),
4 (`generators-and-tests #32` to `#39`) and 9. Row status lives in [todo.csv](../todo/todo.csv); this brief only
says what the code and repo show and what to do next. The scratch queue is gone (todo layout 2026-12-01): tests are
writeup test ids plus the row's `tests` tier.

Skipped here (other agents): SQ-UPG Hearth (`generators-and-tests #46`), BF1, BF7, CP-1 to CP-3, RP-1 to RP-5, the
new perfBot `use` fallback row.

## 1. F4 test infrastructure

### 1.1 Capture-client heap (`generators-and-tests #45`)

Found: `tools/item_repro/launch_client.py` `build_args` sets `-Xmx5G`, but `tools/perf/eval/eval_client.py`
`launch()` (line 98) swaps it back to the owner's last logged ATLauncher value, `-Xmx7168M`. Every capture client
(`tools/client_capture/run_captures.py` calls `eval_client.launch`) so runs with a 7 GB heap; the 9.4 GB resident
figure is that heap plus native and direct memory. Machine: 14 GB total.

Steps:
1. `eval_client.launch(..., xmx=None)`: `None` keeps the logged value (perf evals stay comparable with earlier
   baselines); a string replaces it. Also read env `CE_CLIENT_XMX` so `qrun.py client` and `serve` pick it up.
2. `run_captures.py` launch and `serve`: pass `xmx="-Xmx4G"` by default, a `--xmx` flag overrides it.
3. Optional: `-XX:MaxDirectMemorySize=1G` on capture launches only.
4. Offline check: an arg-list unit test (no game). Live: record `ps -o rss` of the client pid in the next client
   block's run doc (the row's `tests` is `none`, so this is a measurement note, not a test).

### 1.2 Teleport-acking bot (`generators-and-tests #33`, product row `misc-gameplay #3`)

Found: `development/creativeDevtools/members/perfbot/.../BotConnection.java` drops every packet in `send()`. Vanilla
`teleport()` sets `awaitingPositionFromClient` and sends `ClientboundPlayerPositionPacket`; nothing ever answers, so
Forgiving Void skips the bot (C4 in `misc-gameplay #3`).

Steps (one Creative Devtools build, shared with `#37` verb, `#38`, `#39`):
1. In `BotConnection.send(packet, listener)`: when `packet instanceof ClientboundPlayerPositionPacket p` and ack is on,
   queue `p.getId()`.
2. On the next server tick (`TickEvent.ServerTickEvent` END, or `server.execute`), call
   `((ServerGamePacketListenerImpl) getPacketListener()).handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id))`,
   which clears `awaitingPositionFromClient` and moves the player as a client ack does. Deferring one tick avoids
   re-entering `teleport()`.
3. `BotCommands`: `/pbot ack NAME on|off`, default on (plan_batch_faults_perf_1129 A2; off for rows that test the wait).
4. Tests: a new `SQ-CDV-` id for the ack (prefix per that plan section 5); product checks SQ-CWG-09 and SQ-SPF-72
   (Forgiving Void lifts the bot). `misc-gameplay #3` closes when both pass.

### 1.3 `/dumpall` baselines (`generators-and-tests #47`)

Already done: `logs/latest.log` has `[dumpall] 28/28 ok in 365.3s` at 2026-12-01 18:27, and 224 of 236 files under
`kubejs/exported/recipes` and `tags` are dated 2026-12-01. What is left is running SQ-RFX-02, -03, -08, -11, -19 and
the held SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 against it, so the row moves to Testing.
Side effect: `farming/crops #3` was waiting on a `/dumpall`; its next step (`/cdevgen run crop_harvest_coverage`)
is unblocked.

### 1.4 SQ-FGD-15 forced spawn (`generators-and-tests #48`)

Found: the Fungi cows are separate entity types placed by biome spawn lists (`ModCommonEvent` uses the vanilla
mooshroom rule); `/summon` uses `MobSpawnType.COMMAND` and does not sample those lists. The r1102 row text (batch
`r1102/b5_groupB.qb`) counts natural entities in five squares; r1130w2 found too few. `fungi_delight.md` retired
FGD-15 into FGD-30, so the id lives only in the row's `tests`.

Options (recommended first):
- A. Split it: the biome ratio half reads the spawn weights from `kubejs/exported/spawns.json` (refreshed by the
  2026-12-01 `/dumpall`, `/dumpspawns`, table via `tools/gen_spawn_table.py`); the summoned and egg half (all red)
  stays live. No new code.
- B. Devtools verb `cdevtest spawnsample POS CATEGORY N`: N weighted picks from `ChunkGenerator.getMobsAt` (Forge
  potential-spawns event included), counts per type as READ lines, no entities. Goes in the `#38` build.
- C. Keep natural spawns but pregenerate targets with `#35` (target finder plus Chunky census). Slowest.

## 2. E36 and E37: page shots

### 2.1 E36 capture pipeline (`generators-and-tests #43`)

Exists: `tools/client_capture/run_captures.py` (specs to plan, throwaway client, crop), the `cdevcapture` driver
(steps `cmd`, `look`, `wait`, `screen` (inventory, JEI), `tooltip`, `hover` with relative anchors, `click_widget`,
`click_slot`, `scroll`, `press`, readbacks, the `clean_shot` macro), `serve --bare --drop` for a reduced modset,
`crop.py` and `crop_regions.json`. Reference: [client_capture.md](../client_capture.md) 2.2 to 2.11.

Missing:
1. An `eat` step: survival, hold use until the held stack count drops (or a timeout), log a READ line. `/solrp` has
   no add-a-meal command (literals: carrot, diversity get/set, ladder, list, pause, reset, resume), and `walk` with
   `keys: use` is timing-fragile.
2. Food sets as a loop: one spec group (for example `RP-PAGE.json`) with a `reset_rp` macro (`/solrp reset @s`,
   Carrot reset, `/clear`, `/effect clear`, fixed `look`), then per set: eat list, open book page, hover/capture
   sequence. A generator expanding a CSV of sets into spec tests is enough; no driver loop verb.
3. Page output: `--out pages` copies the crops to `feature_writeup/project_pages/images/raspberry_pie/shots/` under
   the shot name (the owner judges; `build_collages.sh` builds the collages). No agent visual verdict.
4. Depends on `#39` (clicks on scaled screens: the Diet Log) and `#45` (heap) before a long run.
5. Vanilla-look modset: `serve --bare` plus `--drop` of everything but Raspberry Pie, Apple Pie and Carrot Edition.

Order: `#45`, `#39` driver parts, then the `eat` step and page output (same Devtools build), then the spec generator.
Tests: `CQ-CC-` ids for the new steps (tier C).

### 2.2 E37 shot list (`generators-and-tests #44`)

Placeholders in [raspberry_pie.md](../project_pages/raspberry_pie.md) (`<!-- screenshot -->` lines 39, 45, 51, 79,
80, 92, 102, 108, 124, 130, 136, 152, 158, 164) and setups in [screenshots.md](../project_pages/screenshots.md) RP1
to RP10 cover the owner's list. One spec test per shot:

| Shot | Setup the spec needs |
|---|---|
| Ladder and Diet Bonuses after diversity up then down | `/solrp diversity set` high, fill slots, set lower; page 2 and the P screen |
| Inventory diet bar | RP6: inventory, recipe book closed, `hover` one bar icon |
| Full diet (vanilla) | eat 32 vanilla foods (needs `eat`), page 1 |
| Carrot dict hover eaten and uneaten | `solcarrot:food_book`, `hover` on each list |
| Grayed slot that kept its choice | fill 3 slots, set below 27.5 |
| Readable action bar | capture within a few ticks of the message (fade) |
| Drop confirm panel | 3 slots filled, `click_widget` Drop |
| Slot covered by a permanent buff | Regeneration in a slot below 15, then reach the buff |
| Gate line plus drink tooltip | `--config` Apple Pie `minFoodsToActivate` above 0; `tooltip` on a drink |
| Diet Log and Liquid Diet Log in JEI | `screen: jei_recipes:<id>` (stills; GIFs are out of scope) |
| Liquid Diet Log open | drink milk and a potion, open it, hover one |
| More: Overview gate line, uneaten pages, custom order | sort button clicks (`click_widget`) |

Needs E36. No textures involved.

## 3. Section 4 tooling rows from plan_batch_faults_perf_1129 (A1 to A8)

The plan's order (its section 6), restated against today's repo (`qlint.py`, `qrowlint.py`, `qrerun.py` exist;
no `waituntil`, `lootroll`, `qbaseline` or `qtarget` yet; `testing/rows/` is gone, so tools act on batch `.qb` files
and writeup test ids):

| Order | Row | Scope (one line) | Needs |
|---|---|---|---|
| 1 | `#32` | `qrerun`/`qrun plan` trace captures, `pbot spawn`, forceloads and toml edits to the row that makes them; reruns pull it in as setup-only | none |
| 1 | `#36` | `qlint` pre-checks: ids vs dumps and swap lists, command roots, namespaces vs modset, looks without a read, self-echo rejects, random-tick odds | fresh dumps (done 2026-12-01) |
| 1 | `#37` (qrun part) | read a row's segment across the midnight `.log.gz` rotation | none |
| 1 | `#34` (tool part) | `qbaseline.py refresh NAME`: dated baselines from a gate boot, diffs ignore absent mods | none; the refresh itself is a boot |
| 2 | `#33` | perfBot teleport ack (1.2 above) | Devtools build |
| 2 | `#37` (verb) | `cdevtest waituntil POS STATE TIMEOUT` and an entity-count form | same build |
| 2 | `#38` | `cdevtest sleep`, `cdevtest trades` (plus `lootroll` from its log; `spawnsample` if 1.4 option B) | same build |
| 2 | `#39` | capture driver: scaled-screen clicks, `jei_search` with a count, `sp.sh wait --pid`, jars copied not linked | same build |
| 3 | `#35` | `qtarget.py`: located biome and structure targets per seed (census boot with Chunky) | owner says run |
| 4 | `#40` | rewrite pass of the covered rows on the new tools | 1 to 3 |

Order 1 is tools only (offline `PROC-` tests, a commit per row). Order 2 is one Creative Devtools build and install.

## 4. Section 9 decisions (CM, BF, OJ)

| Id | Still open? | Finding | Recommended | Alternatives |
|---|---|---|---|---|
| CM-1 | open | `performance-and-server #12` In Progress: r1129pf showed no measurable JEI gain (JEI start 1 to 2 s slower on the perf jars); part 1b unbuilt. `#13` Planned | Hold `#13` until B5 and B6 are measured (plan_batch_faults_perf_1129 4.4) | Build `#13` now; drop `#13` |
| CM-2 | stale | `jarstamp.py pending`: 0 built, not installed. The installed Common and Compat (`d42da0849`) and Raspberry Pie (`b749ad60b`) jars already contain the perf commits (`8af4d87e4`, `40bc5af4f`, `a1ec37ac8`); the 7 jars in `jar_archive/perf_hold/` are superseded | Close: R12 hold ended by the 2026-12-01 builds; log it, owner may move `perf_hold/` to `displaced/` | Keep the folder as an A/B reference |
| CM-3 | open (owner) | `ui/loadingtips #3` In Progress, verdicts R1 to R7 open; `#2` waits. Both rows still name plan_combined_other_jars | Owner review of the 199 drafts as an AskUserQuestion round | Ship only the 92 agent "keep" tips |
| CM-4 | settled | `performance-and-server #27` Complete 2026-11-29 (dev options only, pack default 12) | Drop CM-4 | none |
| BF2 | open (owner) | owner look at the `wthit_snow_3` shot | Owner look, then log on the shot's row | none |
| BF3 | open, mostly superseded | `#23`, `#24` Testing, tier S, their R7 rerun never ran | Drop R7 as a run; put the remaining ids in the F5 rerun list | Run R7 as a separate block |
| BF4 | stale | `tooling/process #5` "tiered scratch queue with expiry": the queue was removed 2026-12-01 | Close as superseded by the slim-down (log); never-run pass drops | Keep for PROC-13, -15 only |
| BF5 | open (priority) | `performance-and-server #1` Planned, 91 failed recipes | Keep Planned, priority low, after 1.3.1 | Do it in U-P2 |
| BF6 | open (owner) | `tooling/scratch-1115-follow-ups #16` Planned, no log | Owner look in the next play session | Drop |
| OJ1 | open (owner) | No single row; blubber is `dishes/ingredients #10` (Testing), pizza is `baking/baked-goods #20` (Pinned). Not 1.3.1 tooling | Ask the four values in one round when plan_combined_other_jars restarts | none |
| OJ2 | open | `dairy-fats-and-batter #2` Planned | Drop the route (no cauldron mechanic) | Build a cauldron-recipe helper |
| OJ3 | open (owner art) | `baking/baked-goods #20` Pinned until owner textures | Keep pinned | none |
| OJ4 | open (owner art) | `#36`, `dishes/ingredients #7`, `placeable-food #1` Pinned; `#2` In Progress | Keep pinned | none |
| OJ5 | open | `farming/crops #56`: adzuki replant mixin unpicked, peanut soil Pinned | Keep as is (no mixin) | Replant mixin |
| OJ6 | open (owner) | `blocks/flower-pots #10`: owner looks in the Flower Test world (R11) | Owner look | none |
| OJ7 | open | `creativebrewing/publish #3` In Progress, blockers R1 to R6 from 2026-11-05 | Re-check against later runs first (agent), then ask | none |
| OJ8 | open (owner palettes) | `sweets #10` Planned | Wait for palettes | none |
| OJ9 | ruled, unbuilt | `food/seasoning #3` In Progress (R28, R31) | Build in a later code session; no question | none |
| OJ10 | settled | plan_hearth_crow_swap is closed with a header saying check; `creativedelight/members #54` Complete; Creative Delight installed again 2026-12-01 | Close, no row | none |
| OJ11 | settled | Ruled 2026-11-22 (F8, F9) and built: `baking-types-and-bakeware #1` (smoker and oven gingerbread), `crops #59` (fungus gating, no water plants), both Testing | Close, no row | none |

No `none (check)` item needs a new row.

## 5. Testing rows of plan_1.3.1

218 rows on the plan: Testing 128, Planned 77, In Progress 6, Bug 4, Pinned 3.

| `tests` of the Testing rows | Rows |
|---|---|
| Named test ids | 41 (21 tooling, 9 creative_mods) |
| S and C open | 24 |
| S, C and P open | 4 |
| C and P open | 7 |
| S and P open (one also T) | 3 |
| Only C open | 21 |
| Only S open (`~` counts as open) | 17 |
| Only P open | 9 |
| No tier | 2: `creative-delight-members #1`, `tooling/process #3` |

Completable from the logs (single test id, logged PASS, fix held 2026-11-30): `creative-common-publish #22`
(CQ-CC13-02), `creative-compat-publish #22` (CQ-CMP-33), `creative-compat-publish #23` (CQ-CMP-36).
Only play left (owner), among the 9: `food-tuning #2`, `recipes/metal #3`, `performance-and-server #10`, `#16`, `#17`.
