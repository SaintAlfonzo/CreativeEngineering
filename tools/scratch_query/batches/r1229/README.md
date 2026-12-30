<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run r1229: 1.4.0 leftovers, step 8 (2026-12-29)

94 rows for steps 2, 3, 4a, 4b, 5a, 5b, 5c, 5d, 6a and 6b of [plan_1.4.0_leftovers.md](../../../../feature_writeup/plan_1.4.0_leftovers.md).
No row has run. All files pass `qrun.py lint` with 0 errors (`--client` for `k_*` and `p_*`).

## Before the first boot

- Install every built jar (`python3 tools/jarstamp.py pending`). `create_gravity-1.19.2-1.2.0-all.jar` must be in neither `mods/` nor
  `server_mods/`: the new Creative Atmosphere refuses to start beside it
  ([step5d_results.md](../../../../feature_writeup/todo/leftovers_1_4_0/step5d_results.md)).
- One game at a time. `mkdir -p perf/runs/r1229` (the title rows write there).
- Disk: 20 GB was free on 2026-12-29. Delete each server folder after judging; keep `perf/runs/r1229/old_world` until O2 passed.
- Servers use [boot.sh](boot.sh) (`prep`, `up`, `run`, `wait`, `down`), clients `tools/client_capture/run_captures.py serve` and
  `qrun.py client GAME BATCH RES`.

## Boots in order

Unproven mixins come first, then cheap before expensive. Minutes are estimates with boot time included, from the `qrun.py dry` ranges and
earlier runs.

| Boot | File, sections | World and launch | Rows | Minutes |
|---|---|---|---|---|
| A1 | [a_mixins.qb](a_mixins.qb), 1 then 2 | server, new superflat | EDL-33; VOID-01 to 05, 07, 08, 10, 13, TN-15 | 25 to 45 |
| A2 | [b_server.qb](b_server.qb), 1 to 5 | same boot as A1 | section 1: RD-49, PO-43, CP-32, RC-208; 2: PO-44, PO-45, PO-46, EF-65, EF-66; 3: CP-33, CP-34, CP-13, CP-35, LB-29, FO-95; 4: FO-96, EDL-34, FO-97, FO-98, FO-99, HNH-107, HNH-108, HNH-104; 5: GR-60, FGD-41, JW-33 to JW-37 | 30 to 50 |
| A3 | [c_book_cans.qb](c_book_cans.qb), 1 to 3 | same boot as A1 | section 1: ATM-83, ATM-84, ATM-85; 2: CP-37, CP-38; 3: LTP-63, LTP-64 | 3 to 8 |
| P | [p_pair.qb](p_pair.qb), 1 and 2 | client joined to its own superflat server, creative menu on | LB-25 to LB-28; VOID-15 | 15 to 20 |
| K0 | [k_book.qb](k_book.qb) | same launch as K1, before it | LTP-65 to LTP-68, CP-39 | 5 to 10 |
| K1 | [k_client.qb](k_client.qb), 1 to 4 | client, void capture world, menu disabled as shipped | section 1: CP-36, TT-46, TT-47, PO-47; 2: JW-29 to JW-32 (JW-32 holds JW-38), JC-37, JC-36, EF-67; 3: HNH-110, PO-48, CQ-JW-33; 4: VOID-14, RC-209, FDI-11 | 15 to 20 |
| K3 to K6 | [k_title.qb](k_title.qb), one section a launch | four client launches, same game folder, `--keep` | CMP-108, CMP-109, CMP-110, CMP-111 | 25 to 35 |
| K2 | [k_fog.qb](k_fog.qb) | client with Distant Horizons | CMP-107 | 10 to 35 |
| O1 | [o_old_before.qb](o_old_before.qb) | server, new superflat, old jars | SWP-39, SWP-37 | 10 |
| O2 | [o_old_after.qb](o_old_after.qb) | server, world saved by O1, installed jars | SWP-38, SWP-40 | 10 |
| O2 | [s_speed.qb](s_speed.qb), then `r1229_tips/a_live.qb --rows LTP-49` | same boot | BR-113, LTP-49 | 3 |
| W1 | [w_world.qb](w_world.qb) | server, new normal world, seed 8675309 | ST-346, ST-214, ST-347, ST-344, ST-345, ST-213, HNH-109 | 50 to 75 |
| W2 | [w_biomes.qb](w_biomes.qb) | server, new world, seed 8675309, six one-biome dimensions | CR-131, WG-44, ST-348 | 30 to 60 |
| Z | by hand, below | the server folder of any boot, last; one client launch | the refusal beside Create: Gravity | 5 to 10 |

Together about 4 to 6 hours of machine time without reruns.

- A1 to A3: `boot.sh prep OUT world a_mixins:1`, then `up` and `run`. A boot that also runs r1229_tips needs `spawn-npcs=true` in `server.properties` (LTP-29). All ten sections have the same prep. EDL-33 must be the first
  row: it needs an End where no dragon died.
- W1: keep the row order, ST-344 reads what the census rows save. W1 and W2 use no probe, because the `/reload` that brings one in
  drops Chunky's commands.
- K0: LTP-66 needs a game folder where nobody was in the Nether or the End. Delete `config/creativecommon/loading_tips_seen.csv` in it
  before the launch if it is there; VOID-14 of K1 goes to the End.
- O1: SWP-39 fills its chest before SWP-37 saves the world; run both. Its prep runs `wood_prep.sh before` (old jars from `jar_archive/pre_3c/`, scripts of commit `0cdd02ed5`) and only reads the live tree.

Launch options:

```
P       CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair OUT GAME tools/scratch_query/batches/r1229/p_pair.qb RES \
          --config config/creativecommon-common.toml:creative_menu:disabled=false
K0, K1  run_captures.py serve --game GAME
K2      run_captures.py serve --game GAME --dh --xmx 6G --option renderDistance=8 \
          --file $PWD/feature_writeup/todo/build_1_4_0/tests_draft/tweaks_probe.js=kubejs/server_scripts/zz_tweaks_probe.js
K3-K6   run_captures.py serve --game GAME --keep local/creativecompat/title_panorama.json
```

## Rerun after the pause of 2026-12-29 23:16

First install Creative Atmosphere, Brewing, Delight and Compat (product fixes, none tried in game yet). New superflat, `spawn-npcs=true`:

1. `a_mixins`: EDL-33 (first), VOID-02, VOID-03, VOID-04
2. `b_server`: RD-49, PO-46, EF-66, CP-13, CP-35, LB-29, JW-37
3. `c_book_cans`: ATM-85
4. `r1229_tips/a_data`: LTP-23
5. `r1229_tips/a_live`: LTP-25, LTP-26, LTP-29, LTP-32, LTP-33, LTP-35, then LTP-36 to LTP-59 (first run)

Everything else of boots A1 to A3 passed. Then boots P to Z of the table.

## The refusal beside Create: Gravity (boot Z, by hand)

Expected line in `logs/latest.log`: `Unsupported installed optional dependencies: Mod ID: 'create_gravity', Requested by:
'creativeatmosphere'`. `tools/test_gravity_conflict.sh` proves the check without a game.

- **Server:** last boot of a server folder: copy `jar_archive/removed/create_gravity-1.19.2-1.2.0-all.jar` into `OUT/srv/mods/`, then
  `boot.sh up OUT`. It must stop by itself before "Done (" with that line. `wait_boot.sh` may wait its full time.
- **Client:** the same jar in the mods folder of a throwaway client: Forge's error screen with the text of
  [step5d_results.md](../../../../feature_writeup/todo/leftovers_1_4_0/step5d_results.md), no way into a world. The capture channel is
  not up on that screen, so a person looks.
- Delete the copied jars afterwards. Never copy it into the pack's own `mods/`.

The loading tips themselves have their rows in [r1229_tips/](../r1229_tips/a_live.qb): `a_data`, `a_live` (superflat, fits A2) and
`client` (fits K1).

## Rigs that were never tried

A failure here is first a fault of the batch:

- [dragon_probe.js](dragon_probe.js): the dragon is respawned with four crystals (EDL-33). Fallback: `zeg crystals near`.
- [r1229_check.py](r1229_check.py) modes `bunkers`, `bunkers-sum` and `hills` never read real data; `bunkers` loads chunks through the
  server's `in.fifo` (ST-344). The other modes ran on old files or an example log.
- The reference dimension of the witch village (ST-348); a basin filled with a potion by NBT (PO-46).
- JEI's recipe key pressed over its item list (LTP-65); `click_widget` on the pages of a Patchouli book, a config file changed while the
  book is open (LTP-67), F3+T with it open (LTP-68).
- The marker on the map (JW-33), arrows shot by a bot (JW-36), old trader NBT (SWP-37).
- Middle button and drop in the creative menu (LB-27), chest slots 54 and 55 (LB-28), the way back to the title (CMP-108 to 111).

## Only a person can judge

- Every named shot: void bubbles, watering cans, potion colors, title pictures, distant Nether fog, new JEI pages, the Book of Tips
  (landing page at the pack's GUI scale, a family, a page, Disabled tips).
- The wording of the new tooltip lines (TT-47); the look of a witch village in a normal world.
- By hand: PneumaticCraft scuba gear in the End (VOID-06), pearls, gateways and portals (VOID-11), a full dragon fight with void air
  (VOID-12), pressing the lab furnace choice button, the Crafting Blueprint pick, Create Additions' creative tab, the uneaten pages
  and Custom sort button of the Food Dictionary, a click through JEED's Poison page.

## Not covered

- Pregeneration speed, old against new: needs the old jars and a quiet machine.
- Old cans in a player's inventory, and the old can ids of the namespace before the split (`creativeengineering:`): only
  `tools/test_bread_can.sh` tests them.
- The Book of Tips on a dedicated server with a guest who is not an operator: the operator tip must be missing there.
