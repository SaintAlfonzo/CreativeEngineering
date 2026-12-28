# Draft server rows for 1.4.0 build steps 3a to 3d

Written 2026-12-28 against commit 369dd4560. Linted and dry-run only: no row has run. The rows of steps 1 and 2 are in
[README.md](README.md). Later build steps can change expected values, most of all step 6.

**Postponed (owner, 2026-12-28):** every Steady row waits until the rest of Steady is built in step 6. `EF-57` is in its own file,
`e_steady_after_step6.qb`; the older Steady rows (`food-tuning #51`, `#68`, `#76`) wait with it.

## Boots and order

| Boot | File | World | Mods and scripts | Dry-run minutes, without boots |
|---|---|---|---|---|
| C1 | [c_gameplay.qb](c_gameplay.qb), 16 rows | new superflat | current | 13 to 23 |
| D1 | [d_wood_before.qb](d_wood_before.qb), 4 rows | new superflat | before step 3c | 4 to 8 |
| D2 | [d_wood_after.qb](d_wood_after.qb), 7 rows | the world D1 saved | current | 6 to 27, with one restart |

- One game at a time. C1 stands alone. D1 comes before D2; D1 does not depend on the final build, so it can run first.
- Keep the row order in C1: `EF-53` to `EF-55` move the clock. In D1 and D2 every row needs the ones before it.
- Batches: copy the three `.qb` files to `tools/scratch_query/batches/r<MMDD>/`. The helpers stay here, the rows call them
  through `$INST`.

Each boot, with its own `OUT` and `LEVEL`:

```
python3 tools/scratch_query/qrun.py prep <batch>.qb 1 --out OUT --level LEVEL
bash tools/creative_labels_test/scratch_server.sh boot OUT
python3 tools/scratch_query/qrun.py run OUT <batch>.qb RES
bash tools/creative_labels_test/scratch_server.sh stop OUT
```

## The two boots of the wood world

1. **Before (D1).** The prep line runs [wood_prep.sh](wood_prep.sh) `before` in the throwaway server folder. It replaces our jars
   there with copies of the 23 in `jar_archive/pre_3c/`, and drops our jars that commit 0cdd02ed5 did not have. It then
   replaces the server's `config`, `defaultconfigs` and `kubejs` with `git archive 0cdd02ed5 config defaultconfigs kubejs`,
   which only reads the repository. The live tree, the index and the branch are not touched, and the script refuses to run
   in the instance folder. The runner's own probe scripts are kept.
2. `PF-125` to `PF-127` place and fill the world, `PF-128` saves it, writes the known contents to
   `perf/runs/wood140/before.json` and copies the world to `perf/runs/wood140/before_world` (git-ignored).
3. **Check before going on.** `PF-128` runs `wood_world.py known`: a `BAD` line there means the fixture itself is wrong
   (a block not placed, a chest not filled). Fix the fixture and repeat D1; D2 would only repeat the error.
4. **After (D2).** Prepared as usual with the current mods and scripts; `wood_prep.sh after` then copies the saved world in.
   The copy in `perf/runs/wood140/` is not changed, so D2 can be repeated.
5. `PF-130` compares each position, `PF-133` restarts and compares twice more.

A lost item, text, amount of money, track gauge or a changed kept-wood block is a FAIL. [wood_world.py](wood_world.py)
holds the fixture and the comparison: 72 blocks for the table in
[step3c_results.md](../step3c_results.md), one block for each of the 410 cut block ids, 19 chests of items, six train lanes.
Its `selftest` passes and catches 13 made-up kinds of loss.

## Rigs that were never tried

- **Trains on curves (`PF-127`, `PF-132`).** A bot lays curves by clicking with the track item, on wide and narrow gauge too. If
  that fails, the straight lanes still cover the ids, the gauge and a running train; draw the curves by hand in a client
  joined to the D1 server before `PF-128`.
- The trader block with stock and money, the drawer picked up and placed again, and the Banker (summoned as a Minecraft Comes
  Alive villager). Lint does not know `/lcadmin` (`PF-131`).
- Reading traders and train data from a saved world: tested on made-up data only.
- `EF-57`: two bots' speeds on soul sand. Cobwebs and soul sand also pass through Creative Atmosphere, whose Steady part is
  step 6; before that a FAIL there is no finding.
- `LTP-19` reads the sent tips from `logs/debug.log` of the throwaway server.

## Rows

| Test id | TODO row | What it proves | Boot | Existing row it corrects |
|---|---|---|---|---|
| AE-35 | effects #23 | Armor effects run 40 s, are renewed near 11 s, outlast the armor | C1 | SQ-W2E-06 |
| AE-36 | effects #23 | The same for echo armor and dragon horse armor | C1 | SQ-W2E-06 |
| EF-53 | mob-and-block-tweaks #14 | 4 sleepless nights no phantoms, 5 nights some, a slept night starts again | C1 | |
| EF-54 | mob-and-block-tweaks #14 | A phantom attacks only a player with 5 sleepless nights | C1 | |
| EF-55 | mob-and-block-tweaks #14 | Phantom Bane: flight, gone after 10 s, a named phantom stays | C1 | SQ-CCO-10, SQ-PSU-04, SQ-CC-10b |
| PO-39 | potions/effects #17, effects #25 | Brewing of the one Haste potion, Night Vision from a Copper Carrot | C1 | SQ-MDP-11, SQ-W2D-04 |
| PO-40 | potions/effects #17 | Old Haste bottles still work | C1 | |
| MJ-22 to MJ-24 | items/jars #2 | Dust jars: 36 dusts, refusals, reload, light, comparator, hoppers | C1 | |
| MJ-25 | items/jars #2 | Sweets, gems and fuels groups | C1 | |
| EF-56 | effects #27 | Durian foods without Suspicious Smell | C1 | |
| EF-57 | food-tuning #68 | Steady in cobwebs and on soul sand | after step 6 | |
| RC-201 | recipes/engineering #1, #4, gear/tuning #8 | Engines, cart wheel, plow, hardened leather | C1 | SQ-RE-48 |
| LTP-19, LTP-20 | ui/loadingtips #2 | Tips in chat, the player's switch and the world switch | C1 | |
| PF-125 to PF-128 | wood-recipes #2 | Build and save the old world | D1 | |
| PF-129 | wood-recipes #2, performance-and-server #53 | Boot log of the cuts on the old world | D2 | PF-42, PF-121, PF-122 |
| PF-130 | wood-recipes #2 | Nothing lost at any position | D2 | PF-44, PF-123 |
| PF-131 | wood-recipes #2 | Swapped chests, menus, doors and the trader in use | D2 | |
| PF-132 | wood-recipes #2 | Trains run on the swapped tracks, gauge and cargo kept | D2 | |
| PF-133, PF-134 | wood-recipes #2 | Same after a restart; a picked-up drawer keeps its items | D2 | |
| PF-135 | wood-recipes #2 | Rubber, treated wood, driftwood, river bark, Banker trades | D2 | SQ-RW-23, SQ-RW-24, SQ-RW-28 |

Old rows and writeup tests that assert the state before step 3: [rows_to_correct_step3.csv](rows_to_correct_step3.csv);
`(check)` marks a suspicion. They were found by searching the batches, not by running them.

## Only a person or a client can judge

- Dust layers in a jar (placed and in hand), jar tooltip and WTHIT line.
- Trims on armor; the HUD icon of a worn effect not blinking, Night Vision not flickering; effect columns.
- Swapped furniture, signs, doors and tracks: textures, and a train ride through a curve.
- JEI search `smoked` finds food only; the durian tooltips.
- Tips: text and clicks in chat, tips and key names on the loading screen.
- How the phantom's flight looks.

## Not covered

- Held gear effects and Creative Atmosphere's part of Steady: build step 6.
- The Upgrade Aquatic potions Insomnia and Restfulness are removed from the pack (`potions/effects #9`), so the change of B117 does not
  touch them. Biomancy's Insomnia Cure resets time since rest, and with it the count of nights.
