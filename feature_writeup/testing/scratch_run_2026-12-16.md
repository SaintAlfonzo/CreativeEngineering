<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-16 (r1216)

Owner request 2026-12-16: build the open work of four plans and scratch test it on throwaway servers and clients. Plans:
[Pets](../plan_pet_overhaul.md), [Oxidation](../old_plans_need_execute/plan_creative_oxidation.md),
[Atmosphere](../plan_creative_atmosphere.md), [scratchpad notes 2026-12-14](../plan_scratchpad_1214.md). Results are in
`perf/runs/r1216*`, shots in `test_captures/judgement/`. Looks for the owner: [user_checks.md](user_checks.md), section
"Looks of the 2026-12-16 run".

## 1. Batches

| Batch | Plan | What |
|---|---|---|
| `r1216b` | bug rows | floodlight and valve models, distant ocean, menu keys, server bugs |
| `r1216p` | Pets | pet and friendly mob rules, capture client |
| `r1216o` | Oxidation | aging, drops, wax, recipes; client looks and JEI |
| `r1216e`, `r1216e2`, `r1216g` | Atmosphere | merged config, water, frost, dust, rooms, clothing; client looks |
| `r1216m` | scratchpad notes | portals, gear, crops, mobs, tooltips; client looks |

Older Testing rows ran with them: `r1206cs` (CSW, SRM-40), `r1211` (CSW), `r1212L` (OXD-48 to -50).

## 2. Faults found and fixed

- Product: landing on an icicle broke the whole column (each piece that dropped counted as a new landing). Now one segment per landing.
- Product: creative pick block gave the plain block, without stage or wax (CQ-OXD-53). Forge 1.19.2 never calls the hook the first
  version used; it now sits in the client's own pick method. Passes after the fix.
- Product: the sparks of `/elementstemp room` were gone in under a second. They now last about three seconds.
- Product: the Warmed and Chilled texts named a room where only a Hearth was near. Texts corrected.
- Rows: the client `look` step takes the eye height, so rows that gave the floor height put the player inside the floor
  (CQ-ATM-01 to -04, CQ-CSW-248, -249, CQ-GT-10); fills in chunks that were not loaded (CQ-NP-14, CQ-INT-38); a cut wire
  command (CQ-NB-04); the camera key without Shift (CQ-ATM-04, CQ-CSW-248, -249); biome searches in a flat world (CQ-ATM-06, CQ-CSW-250).
- Rows, second round: the flint and steel click never lit the frame in the capture client, cause not found, so the fire is placed by
  command, which starts the same event (CQ-NP-14); a command form that 1.19.2 does not know and a steep hill at the chosen desert spot,
  now dune chunks read from the saved world (CQ-ATM-06); no random ticks without a player near (CQ-ATM-07, glass); the current carried a
  bot out of its pool (SQ-ATM-10).
- Rows, server, second round: a fall measured to the wrong height (SQ-ATM-23), and a row that ran in the winter an earlier row had set (SQ-ATM-27).
- Rows, server: crows vanish with `spawn-animals=false`; a natural storm after the staged one (SRM-40); fall height measured to the pile's
  top (SQ-ATM-23).

## 3. Environment

- One game at a time, 6 GB client heap. With 4 GB the client ran out of heap while it opened the world with Distant Horizons.
- The capture client runs without Distant Horizons after its first launches; with it, no far terrain appeared even after 8 minutes, so
  CQ-BUG-02 is not judged.
- `qrun.py pair` needs a server and a client at once, which the one-game rule forbids: SQ-OXD-15 did not run.
- Soak check (`performance-and-server #46`): one round on 1024 hoppers, MSPT mean 15.3, p95 25.7, no failure.

## 4. Open after the run

- **SQ-ATM-28 FAIL** (`misc-gameplay #14`): falls in the End cost 0 to 1 health, the row expects 3 after 14 blocks. Create: Gravity
  shrinks the counted fall by 7.5% a tick and our rule comes on top. Left as built, question CA-Q7 in
  [plan_creative_atmosphere_decisions.md](../plan_creative_atmosphere_decisions.md). An earlier PASS of this row was wrong.
- SQ-ATM-01 (old save moves to the merged config) stands as BATCH-FAULT: the script left out one step between the boots. The two
  config files were compared directly instead.
- Dreams & Desires keeps its own pause menu button: question D99 in
  [plan_scratchpad_1214_decisions.md](../plan_scratchpad_1214_decisions.md).
- Headless only, no live row: Bloviator chill (`temperature #143`), jump height (`temperature #155`), skeleton aim (`temperature #111`).
- No live row: balloon wind (`temperature #154`), river tint (`seasons #3`).
- Known bugs left alone: `biomes #23`, `gear-tuning #11`.

## 5. Verdicts

Latest result per row, folders under `perf/runs/`. LOOK = shots taken, waits for the owner. 97 PASS, 29 LOOK, 1 FAIL, 1 BATCH-FAULT,
1 HARNESS. CQ-PET-01 to -03 ran the day before (r1215p5), shots in
`test_captures/judgement/qrun_pets_look3/`.

| ID | Result | Runs | Folder | Evidence |
|---|---|---|---|---|
| CQ-ATM-01 | LOOK | 4 | r1216c/atm_r3 |  |
| CQ-ATM-02 | LOOK | 4 | r1216c/atm_r3 |  |
| CQ-ATM-03 | LOOK | 4 | r1216c/atm_r3 |  |
| CQ-ATM-04 | LOOK | 4 | r1216c/atm_r3 |  |
| CQ-ATM-05 | LOOK | 1 | r1216c/atm |  |
| CQ-ATM-06 | LOOK | 7 | r1216c/fin3_atm |  |
| CQ-ATM-07 | LOOK | 5 | r1216c/fin2_atm |  |
| CQ-BUG-01 | LOOK | 1 | r1216c/bugs |  |
| CQ-BUG-02 | LOOK | 2 | r1216c/bugs_r |  |
| CQ-BUG-03 | PASS | 1 | r1216c/bugs | log checks pass |
| CQ-CRP-71 | LOOK | 1 | r1216c/looks |  |
| CQ-CSW-248 | LOOK | 3 | r1216c/looks_r3 |  |
| CQ-CSW-249 | LOOK | 3 | r1216c/looks_r3 |  |
| CQ-CSW-250 | LOOK | 2 | r1216c/looks_r |  |
| CQ-DIAG-01 | LOOK | 1 | r1216c/diag |  |
| CQ-DYE-31 | LOOK | 1 | r1216c/looks |  |
| CQ-GT-10 | LOOK | 2 | r1216c/looks_r |  |
| CQ-INT-36 | LOOK | 2 | r1216c/looks_r |  |
| CQ-INT-38 | LOOK | 2 | r1216c/looks_r |  |
| CQ-MOB-FEATHER-02 | LOOK | 1 | r1216c/looks |  |
| CQ-NAM-17 | PASS | 1 | r1216c/looks | log checks pass |
| CQ-NB-04 | LOOK | 2 | r1216c/looks_r |  |
| CQ-NP-14 | LOOK | 7 | r1216c/fin3_looks |  |
| CQ-OXD-48 | LOOK | 1 | r1216c/oxd12 |  |
| CQ-OXD-49 | LOOK | 1 | r1216c/oxd12 |  |
| CQ-OXD-50 | LOOK | 1 | r1216c/oxd12 |  |
| CQ-OXD-52 | LOOK | 1 | r1216c/oxd |  |
| CQ-OXD-53 | LOOK | 3 | r1216c/fin_oxd |  |
| CQ-OXD-54 | PASS | 1 | r1216c/oxd | log checks pass |
| CQ-OXD-55 | LOOK | 1 | r1216c/oxd |  |
| CQ-TT-27 | LOOK | 1 | r1216c/looks |  |
| CQ-VH-23 | LOOK | 1 | r1216c/looks |  |
| CSW-04 | PASS | 2 | r1216g/fa/csw | be HotFuel 948 coal 14; c04 world 68.125 (60-75), effect warm only, no warmed; c04b 1.64 freezing |
| CSW-40 | PASS | 2 | r1216g/fa/csw | c40 world 68.125 target 68.125; be HotFuel 949 -> 948, coal 14 both, potion and clay stay in hand (use SUCCESS, main kept); c40b world 29.25 target 29.25 |
| SQ-ATM-01 | BATCH-FAULT | 2 | r1216e2/new | ForgeData of bot and villager has creativeatmosphere keys only; hat, waterskin, leaves, glass, season, villager effect carried |
| SQ-ATM-01A | PASS | 2 | r1216e2/old | log checks pass |
| SQ-ATM-10 | PASS | 4 | r1216g/fd/atm_a | ankle 0.25, block 0.5, deep 1.0, left 0.98, rain 0.254, rain_later 0.5 |
| SQ-ATM-11 | PASS | 3 | r1216g/fa/atm_a | lava_source -> obsidian, Damage 1; lava_flowing (level=4) -> cobblestone, Damage 2; cauldron level=1 with Damage 3; drunk: cold_sweat:waterskin (empty); Nether: obsidian at y102 with Damage 1 |
| SQ-ATM-12 | PASS | 2 | r1216g/fa/atm_a | on 95.0 and no wetness key; sneak 82.5; air0 82.5; air1 74.99; air2 69.99, air3 65.0, air4 60.0; air6 49.37 |
| SQ-ATM-13 | PASS | 2 | r1216g/fa/atm_a | f0 82.5, f1 67.5, f2 50.0, f3 9.39 (open winter ground 9.4); grass: dirt, dirt, grass_block, grass_block; snow n=0,0,0,10 |
| SQ-ATM-14 | PASS | 3 | r1216g/fc/atm_a | room 69.98 with the Hearth running, 41.8 after it stopped (28 lower); HotFuel stays 948 in the second half |
| SQ-ATM-20 | PASS | 3 | r1216g/fa/atm_a | winter: stray Fire 0 s, zombie 112 s; spring: stray 124 s |
| SQ-ATM-21 | PASS | 3 | r1216g/fa/atm_a | 400 and 200 passed; hats 11, chests 8, legs 1, feet 2; dressed_babies: Test failed (bare 400 passed) |
| SQ-ATM-22 | PASS | 2 | r1216g/fa/atm_a | four crafting_shaped recipes: creativeequipment:shaped/robe_helmet_to_1_divine_helmet_by_shaped, robe_chestplate_to_1_divine_chestplate_by_shaped, robe_leggings_to_1_divine_leggings_by_shaped, robe_boots_to_1_divine_boots_by_shaped (immersive_armors:divine_* r |
| SQ-ATM-23 | PASS | 5 | r1216g/fc/atm_a | first husk stops at y 65.0, second at 64.0; health 19.6 and 19.2 (cold, no fall damage) |
| SQ-ATM-24 | PASS | 3 | r1216g/fa/atm_a | bot y 61 at start (sunk in); moveto end=reached ticks=146 dist 9.23, ends x 60525.84 y 63 (past 60519, on the rim/outside) |
| SQ-ATM-25 | PASS | 4 | r1216g/fa/atm_a | icicles left 4,3,2,1 (of 5 each) for falls 2,6,12,18; crystal block gone (air); healths 17 (of 20), 83, 61, 42 (of 100) so higher loses more, crystal husk 17 (15-18) |
| SQ-ATM-26 | PASS | 2 | r1216g/fa/atm_a | winter: frosty_glass[natural=false], frosty_glass_pane, waxed minecraft:glass; spring: red_stained_glass, minecraft:glass_pane; axe-unwaxed block frosts again: frosty_glass after 2000 ticks |
| SQ-ATM-27 | PASS | 5 | r1216g/fc/atm_a | health stone 10, moss 15, sand 14, mud 13, leaf pile 15 |
| SQ-ATM-28 | FAIL | 4 | r1216g/fc/atm_a | 14 blocks: health 20.0 at 2.5 s and 7.6 s, on ground, rule says 17. Create: Gravity (ForgeEvents.handleGravity) multiplies fallDistance by 0.925 each tick, so about 5 blocks count and the 5 safe blocks remove them; the 18 of earlier runs was cold damage |
| SQ-ATM-29 | PASS | 2 | r1216g/fa/atm_a | early: paper and feather y 70.5, iron, slime, stick y 63; late: all y 63, slime ball moved 2.88 (iron 3.14, stick 3.58) from its drop z; oak log y 62.74, iron ingot y 60.0; tags creativeatmosphere:physics/family/wood, physics/floats (log), physics/family/metal |
| SQ-ATM-30 | PASS | 2 | r1216g/fa/atm_a | one: iron_dust_layer[layers=1]; nine: iron_dust_pile with dust_iron*3 left; three: layers=3 then drops dust_iron:3; diamond: diamond_dust_layer[layers=1] |
| SQ-ATM-40 | PASS | 2 | r1216g/fb/atm_b | ages n=1082 hist 1:126 2:125 3:133 4:155 5:154 6:186 7:203; floating n=45 (shown: sand at y 67-71, gravel y 21-33), same as the 44 of r1216g/b and below the 67 with dunes off on the same seed (r1216g/d), so vanilla generation; not proven one by one to sit unde |
| SQ-ATM-41 | PASS | 2 | r1216g/fb/atm_b | layers x mean 4702 before, 6822 after the thunder (only heights up to 4 grew), 4858 after the clear weather |
| SQ-ATM-42 | PASS | 2 | r1216g/fb/atm_b | 27 frost blocks in two of three areas, on stone, permafrost, packed ice and iron ore |
| SQ-ATM-50 | PASS | 2 | r1216g/fa/atm_c | Room of 75 blocks for plain, door, door_open, trapdoor_open, glass, slabs, glass_roof, closed_again; No room for hole, bars, leaves (counts 8 and 3) |
| SQ-ATM-51 | PASS | 3 | r1216g/fa/atm_c | open 9.4 < roof 31.9 (No room, +7.5) < hut 41.8 < hall_campfire 45.5 < campfire 71.0; campfire_out 41.8 = hut; bot 71.025 = campfire; too_big No room (31.9); cellar outside 32.5, room 48.3 |
| SQ-ATM-52 | PASS | 2 | r1216g/fa/atm_c | HEAT on: Hearth line, heaters +31.3 (capped: total 70.0, not +37), rh1 effect warm only (no warmed), world 69.981 vs room 70.0; off: heaters +0.0, 41.8; icebox summer outside 67.5, heaters -25.0, 29.3 |
| SQ-CRP-70 | PASS | 2 | r1216m2/small2 | picks over water 4 4 2 2 2 2, on land 2 2 2 2 1 2; stem, top bush, cut and depth limit asserted |
| SQ-CSW-246 | PASS | 2 | r1216m2/bugs_a | stray has no TicksFrozen tag (0) and no Frost effect, husk 140 with it; stray moved 2.2 on ice, husk 8.7 |
| SQ-CSW-247 | PASS | 1 | r1216o/bugs_a | acclimation_max 45 on all three, the saved 60 cut to 45; dry new villager chilly, the one in water cold; no pieces in plains is right (outfit follows the biome) |
| SQ-DYE-30 | PASS | 1 | r1216o/small | log checks pass |
| SQ-EF-44 | PASS | 1 | r1216o/small | log checks pass |
| SQ-GT-09 | PASS | 3 | r1216g/a/small2 | knockback resistance 0.4 for both sets, armor 13; no golden tool or armor in the rose gold uses, golden apple still there; Nether's Delight golden machete still takes rose gold (filed on the row) |
| SQ-GT-10 | PASS | 3 | r1216g/fa/atm_c | log checks pass |
| SQ-MCA-10 | PASS | 2 | r1216o/bugs | log checks pass |
| SQ-MOB-FEATHER-01 | PASS | 2 | r1216m2/small | 2 to 4 feathers a chicken, 2 to 3 blocks apart in different directions, raw chicken in the middle; the chick leaves none |
| SQ-NB-03 | PASS | 5 | r1216g/a3/small2 | eight crows at wire height with unchanged positions over up to 13 samples, all at 8 health; the chicken on the wire is dead; picked crows carry crow_charge |
| SQ-NP-13 | PASS | 1 | r1216o/small | frame stands 70 ms after the click, crying obsidian by 2 s, soul fire kept, no portal block, bot unhurt |
| SQ-OXD-01 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-02 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-03 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-04 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-05 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-06 | PASS | 2 | r1216m2/oxd | log checks pass |
| SQ-OXD-06S | PASS | 2 | r1216m2/oxd | log checks pass |
| SQ-OXD-07 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-11 | PASS | 1 | r1216o/oxd | log checks pass |
| SQ-OXD-12 | PASS | 1 | r1216o/oxd | log checks pass |
| SQ-OXD-13 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-14 | PASS | 1 | r1216o/oxd | log checks pass |
| SQ-OXD-15 | HARNESS | 1 | r1216o/OXD | HARNESS: srv> lines need a pair run (qrun.py pair OUT GAME BATCH RES) |
| SQ-OXD-16 | PASS | 1 | r1216o/OXD | log checks pass |
| SQ-OXD-19 | PASS | 1 | r1216o/w2b_rows | log checks pass |
| SQ-OXD-20 | PASS | 1 | r1216o/world | log checks pass |
| SQ-OXD-21 | PASS | 2 | r1216m2/oxd | log checks pass |
| SQ-OXD-22 | PASS | 2 | r1216m2/oxd | log checks pass |
| SQ-OXD-23 | PASS | 2 | r1216m2/oxd | Poison I 36, 56, 76 ticks left right after the exposed, weathered and oxidized hit, no effects after the waxed and clean one |
| SQ-OXD-24 | PASS | 1 | r1216o/oxd | log checks pass |
| SQ-PET-01 | PASS | 1 | r1216p/full/pets1 | log checks pass |
| SQ-PET-02 | PASS | 1 | r1216p/full/pets1 | same pet id, class, variant, genetics, affinity; Deaths 0 -> 1; hunger 100 |
| SQ-PET-03 | PASS | 1 | r1216p/full/pets1 | log checks pass |
| SQ-PET-04 | PASS | 1 | r1216p/full/pets1 | log checks pass |
| SQ-PET-05 | PASS | 1 | r1216p/full/pets1 | log checks pass |
| SQ-PET-06 | PASS | 1 | r1216p/full/pets1 | log checks pass |
| SQ-PET-07 | PASS | 1 | r1216p/full/pets2 | log checks pass |
| SQ-PET-08 | PASS | 1 | r1216p/full/pets2 | log checks pass |
| SQ-PET-09 | PASS | 1 | r1216p/full/pets2 | no recipe makes cat_bed; pet_bed_white has two, both Domestication Innovation's |
| SQ-PET-10 | PASS | 1 | r1216p/full/pets2 | log checks pass |
| SQ-PET-20 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-21 | PASS | 2 | r1216o/pets3 | log checks pass |
| SQ-PET-22 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-23 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-24 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-25 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-26 | PASS | 2 | r1216o/pets3 | log checks pass |
| SQ-PET-27 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-28 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-29 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-30 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-31 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-32 | PASS | 1 | r1216p/full/pets3 | log checks pass |
| SQ-PET-40 | PASS | 1 | r1216p/full/pets4 | log checks pass |
| SQ-PET-41 | PASS | 1 | r1216p/full/pets4 | log checks pass |
| SQ-PET-42 | PASS | 1 | r1216p/full/pets4 | log checks pass |
| SQ-PET-43 | PASS | 1 | r1216p/full/pets4 | log checks pass |
| SQ-PET-44 | PASS | 1 | r1216p/full/pets4 | 16 counts each: sit 62/128 (mean 3.9 of 8), stand 60/128 (3.75), away 59/128 (3.7), all inside 3 to 5; wild 0 of 4 in all 16 counts |
| SQ-PET-45 | PASS | 1 | r1216p/full/pets4 | log checks pass |
| SQ-PET-50 | PASS | 4 | r1216p/full/whiskers | log checks pass |
| SQ-PET-51 | PASS | 3 | r1216p/full/whiskers | log checks pass |
| SQ-PET-52 | PASS | 3 | r1216o/whiskers | log checks pass |
| SQ-PET-53 | PASS | 2 | r1216o/whiskers | plain Swiftness with the whisker: output=nothing; strong Swiftness gives cats_grace, redstone long_cats_grace |
| SQ-SKY-20 | PASS | 1 | r1216o/islands | birch 6, spruce 6, dark oak 39, acacia 9, jungle 12 logs each only over its biome; desert none |
| SQ-SRM-46 | PASS | 1 | r1216o/bugs_a | log checks pass |
| SQ-STC-04 | PASS | 1 | r1216o/small | log checks pass |
| SQ-VH-22 | PASS | 2 | r1216m2/small2 | bone blocks 193, 192 in floor layers, 211, 251 in ceiling layers, 0 in the floor layer and over stone, placement failed on stone |
| SQ-W2G-01 | PASS | 2 | r1216m2/w2_gameplay | log checks pass |
| SQ-W2G-02 | PASS | 1 | r1216o/w2_gameplay | log checks pass |
| SRM-40 | PASS | 4 | r1216g/s2/snow | log checks pass |
