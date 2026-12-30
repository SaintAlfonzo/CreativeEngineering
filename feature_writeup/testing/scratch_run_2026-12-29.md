<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-29 (r1229): 1.4.0 leftovers

Step 8 of [plan_1.4.0_leftovers.md](../plan_1.4.0_leftovers.md), authorized by the owner; product bugs are fixed and rerun. Batches and boot order:
[r1229](../../tools/scratch_query/batches/r1229/README.md) and [r1229_tips](../../tools/scratch_query/batches/r1229_tips/a_live.qb). Results:
`perf/runs/r1229/<boot>_res/`. Targeted run, so no perf session.

## 1. Run notes

- 2026-12-29 22:32 claimed; `jarstamp.py pending`: 0; Create: Gravity is in neither `mods/` nor `server_mods/`; 20G free.
- 22:33 A1 up (new superflat, 382 jars), boot 8 s after load, no crash.
- Boot log: no error from our mods or scripts. 135 loot tables of Steam 'n' Rails tracks do not parse (Twilight Forest woods); the last finished run logged the same.
- BF-FIX EDL-33: the probe counted dragons with `getDragons()`, which leaves out a dying one, so "dead" came 10 s before the egg
  -> it counts entities; the row needs a fresh End, so it runs again on the next new superflat.
- **Product bug, fixed:** VOID-02, the air came back at the top after a fall out of the Overworld. Forgiving Void keeps its mark through Balm, under
  `PlayerPersisted` / `BalmData`; `VoidAir` read the top level. Lookup corrected, `test_void_air.sh` checks both keys in Balm's jar.
- BF-FIX VOID-02: Forgiving Void had already sent the bot up when the first reading came -> the readings start at the drop.
- BF-FIX VOID-03, VOID-04: hits were 1.8 and 3.8 instead of 2 and 4. The End is chilly to cold, and cold takes 5 or 10 % off all damage (temperature trade-off CS-33),
  drowning included -> both values count.
- New: `tools/crop_spawn_census.py` and row CR-132 (`wild-crops #27`), an "Inside" column in `crops_by_biome.md`.
- 22:49 A1 done: 6 PASS, VOID-01 judged PASS, VOID-02 product bug (fixed, rerun), three batch faults. b_server follows on the same server.
- BF-FIX RD-49: the share counts per roll and an ancient city chest rolls about 7 times -> 230 to 430 of 5000, a third of the old rate. BF-FIX PO-46: the tank pattern did not allow the potion's tag; the mixer gives 1000 mB Magnet.
- **Product bug, fixed:** EF-66, the Experience effect never gave more points: Clumps takes over the orb pickup at its head, so Vinery's hook did not run (the wine had the same
  fault). Now hooked into Clumps' own value event (`ClumpsCompat`); without Clumps the old hook stays.
- BF-FIX CP-13, CP-35: the bots were full, and cans that are not always edible refuse then -> hunger 10 first.
- **Product bug, fixed:** LB-29, a can with servings left vanished from a lunchbox after the first bite when it was the last of its slot (Raspberry Pie's box drops a result that is
  food). It stays in its slot now (`LunchboxOrderMixin.keepOpened`).
- BF-FIX JW-37: the leaves were placed unripe -> age 3. JW-33: a map without markers also uses a level of water. JW-34: a Milk Bottle does not pour back into a milk cauldron.
- Our End gravity replaces Create: Gravity one to one: nine object types fall at 0.500 of the Overworld pull (ATM-84), the pull at the main island is unchanged (ATM-83).
- BF-FIX ATM-85: husks freeze in the End, so cold takes 60 % off their fall damage: 0.4 and 1.6 stand for 1 and 4.
- BF-FIX LTP-23: ancient debris drops `raw_debris`, which the pattern left out; redstone's Fortune III is only 1.33 times -> limit 1.15. All ten ores multiply.
- LTP-25: pigs refuse golden carrots, so tip OT-015 is false; the row now expects that. The text waits for the owner's tip notes (`tooltips #45`), with seven other false tips of
  `tip_tests.csv`.
- **Product bug, fixed:** LTP-26, a sinister carrot (and any item, name tags too) did nothing on a zombie horse: Survivality's rideable zombie horses take the click first. The item
  goes first now (`ZombieHorseItems` in Creative Compat).
- Setup fault LTP-29: the server ran with `spawn-npcs=false` (settings of `a_mixins`), which removes villagers at once -> boots with tips rows take `spawn-npcs=true`.
- LTP-32 failed through the runner's own probe batch, whose end released all loaded chunks: never run a second `qrun.py` on a server while a batch runs.
- BF-FIX LTP-33: jelly sticks to the ground like slime -> two blocks higher; the sparking flint block is Supplementaries', not Architects Palette's. BF-FIX LTP-35: the bot stood
  12 blocks from the cows, wheat draws them from 10.
- 23:16 paused for the update pipeline session (`releases #15`), on the owner's word to that session. Server A is down; LTP-36 to LTP-59 have not run.
- 2026-12-29 23:46 A2 up (new superflat, `spawn-npcs=true`, all four fixed jars), no new error; `/serverpack` and the login mixin of the update pipeline load clean.
- 2026-12-30 00:13 A2 done: 43 rows, 23 PASS on the first go. All product fixes of A1 hold: VOID-02, EF-66, LB-29, LTP-26. VOID-03, VOID-04, LTP-53, LTP-59 judged PASS from
  the log.
- BF-FIX EDL-33: eggs right after all three dragons, but the probe counted experience as value times count, which is wrong for orbs merged by Clumps -> it reads Clumps' own map.
- **Product gap, fixed:** LTP-49, composters took straw and bark but not Immersive Engineering's sawdust (`dust_wood`); the rule only matched ids with "sawdust" in them.
- Two more false tips, both noted in `tip_tests.csv` for `tooltips #45`: OT-014 (one cobweb only softens a fall, the pack's own rule) and OT-064 (a cauldron does not
  wipe a map: Quark's Map Washing gives way to Supplementaries, which washes markers off).
- BF-FIX LTP-58: only dreamwood **logs** stop a cart off a spectral rail (Botania's `ghost_rail_barrier` tag); the frame's key is `IsGlowing`. The tip says "dreamwood", which is loose.
- BF-FIX LTP-57: a bot takes its own rope arrow back in the tick it leaves the bow (`RopeArrowEntity` asks for no ground) -> summoned here, shot by a player in LTP-69. Nock Enough
  Arrows' torch arrow is hidden, the row uses Quark's.
- LTP-29 and the hands of LTP-48 need a client: new rows LTP-69 and LTP-70 (K1).
- BF-FIX CP-35 (health read before the heal), ATM-85 (husks not frozen this time: 1 and 4), LTP-23 (caviar is `salmon_eggs`), LTP-36 (the shulker box goes to the hand), LTP-39 (the
  cow died of the spikes), LTP-41 (dirt may turn to grass), LTP-46 (limit 260), LTP-51 (zombies ignore invulnerable villagers), LTP-54 (the second fruit waits 10 game minutes).
- 2026-12-30 00:36 reruns done with new bot names (a returning bot gets no starter kit, so its row waits 30 s and fails): all corrected rows PASS. EDL-33 judged PASS from the raw orbs:
  4 x 80 + 180 = 500 experience, one egg after each of five dragons. ATM-85 judged PASS: each husk is either frozen or not, both damages are right.
- Finding `misc-gameplay #21`: the first dragon of a world also gives 500, not 12,000, because YUNG's Better End Island leaves the killed flag on. Older than this work.
- LTP-51: a head on a fence does not stop a zombie with a target (Quark's flee goal ranks below the attack) -> false tip number 11.
- LTP-58: a cart leaves dreamwood logs on the far side but no longer floats: stone behind them stops it.
- Owner marks for the block speed outliers built (plan L48): BR-113 joins boot O2, with LTP-49 (sawdust).
- 00:41 server A2 down; Creative Delight and Creative Atmosphere built.
- 2026-12-30 00:58 paired server and client (P): LB-25, LB-26, LB-28 and VOID-15 run; the lunchbox keeps its food through the creative menu on a server.
- 01:14 client (K0, K1): 27 rows, no crash. Faults of the rows, corrected: LTP-66 to LTP-68 (a page turn is a step of its own in Patchouli's history), CP-39 (Canned Cornbread Stuffing is
  another food), EF-67 (the can is named Canned Night Berries), JW-29 (expect), JW-31 (the ash of the row is Immersive Weathering's), CQ-JW-33 (in creative the empty map stays in
  the hand), FDI-11 (the reply is no chat line), RC-209 (`item replace block` does not reach Engineer's Decor furnaces), LTP-61 (Quark drops a beam that is sent sideways and never
  turned up again), LB-27 (the click outside the menu landed on JEI's side).
- JC-36 moved to the paired launch: operators see creative items in JEI on purpose, and the player of a single-player capture is always one.
- LTP-70 stays with live play: villagers summoned without data are babies.
- 01:28 title pictures (K3 to K6): CMP-108 to CMP-111 checks pass, four different pictures of the pack in four starts, the End one never before the End was visited.
- 01:35 fog (K2): only the Nether wastes shot has a long view. BF-FIX CMP-107: the probe stepped over thin walls and kept the biome under the player, not the one asked for; rerun
  after boot Z.
- 01:41 pair again (P2): LB-27 PASS, the copy and the dropped box both hold 2 apples and 1 bread; JC-36 PASS, creative yes, operator yes, survival without operator rights no.
- 01:49 client again (K2): eight corrected rows run clean. BF-FIX LTP-66 to LTP-68: the search field of a family page in Patchouli takes the backspace key, so the Back arrow is clicked;
  they run once more with the fog.
- 01:50 O1 refused to start, a game process this run did not start was up; the scripts wait now.
- 01:57 old world (O1, O2): SWP-37, SWP-39, SWP-40 PASS; SWP-38 PASS by reading, only its pattern was wrong (auction stands have no properties): shelves, displays, stands and
  traders are oak and stocked, no old id in the trader file, the can keeps 3 servings.
- BR-113 PASS, every marked block has its new speed; LTP-49 PASS, sawdust composts.
- 01:59 boot Z: the server stops before "Done (" with Forge's line about `create_gravity` and Creative Atmosphere's reason; the copied jar is deleted.
- 02:11 client (K3): LTP-66 to LTP-68 and CP-39 run clean. CMP-107: open views in four biomes, no seam seen; none found in the crimson forest.
- 02:16 world generation (W1): both censuses in range, 0 false negatives. Then `r1229_check.py bunkers` force loaded 20 far-apart chunks at once and the 6 GB heap ran full: the workers
  died and every later row waited on nothing. The server's flight recording shows 3.7 to 3.9 GB through both censuses, so no leak. BF-FIX: four chunks at a time.
- 04:14 W1 again from ST-344 on the same world: ST-344, ST-213, HNH-109, CR-132 PASS. ST-345 PASS by reading (`execute if loaded` is not in 1.19.2; line removed).
- 04:35 one-biome worlds (W2): CR-131, ST-348 PASS. WG-44: river 7.7 per 1000 chunks; the world of beach only has hardly any shore (1.2), beaches of the ordinary world W1 have
  driftwood in 15 of 866 chunks (17 per 1000): PASS by reading.
- Finding for `farming/wild-crops #27` (12,996 chunks, most of them ocean): wild rice stands 9 times where 100 were tried, so it is about as common as carrots and not four times as
  common (its ruling); morel 4, inky cap 2 and the four mushroom colonies 3 to 6 plants in all of them, about 1 in 3000 chunks. Nothing was changed.
- Owner notes on the pictures (L51, L52): Nether fog distances per biome and several tips a page; built and installed 05:08, CMP-107 and LTP-66 to LTP-68 run again.
- 05:19 client (kf3, k4): fog distances read from the game, near and far alike: 96-192 in the wastes and both forests, 64-192 in the deltas, 74-192 in the soul sand valley at a biome
  border (the blend). Book of Tips: line 16 of a full page lay on the page border, so a page now ends after 15 lines.
- 05:35 client (k5): LTP-66 to LTP-68 run clean, whole tips and nothing on the border.
- 05:48 dump r1229d (`dump_client.sh --install`): 27 of 28 dumps (dumpclimatecaves needs a normal world). `food_values.py --check`: only Canned Pufferfishs, Nausea I in the game where
  the script says II (no difference to a player). Full `check_all`: 142 run, 0 failed.

## 2. Verdicts

The last result of each row. PASS 102, OWNER 28 (texts pass, the look is the owner's: [user_checks.md](user_checks.md), block r1229). The others:

| Row | Result | Why |
|---|---|---|
| LTP-51 | FAIL | the loading tip is false (tip list, `tooltips #45`), the game is as before |
| ATM-85, EDL-33, SWP-38, ST-345, WG-44, CMP-107 | PASS by reading | the row's own check was wrong; reasons in the notes above |
| LTP-48 | PASS on the client | a bot has no hit height |
| LTP-29, LTP-70 | live play | matchmaker rings need two grown villagers and a player |
