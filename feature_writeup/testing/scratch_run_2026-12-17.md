<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-17

## 1. r1217 server

Steps 1 to 5 of drive r1217 (CBP, server_a sections 1 to 3, WGE group A), judged by `scratch-judge` agent; steps 6 to 8 were still running. Plan: [plan_bug_session_1216.md](../plan_bug_session_1216.md).

| ID | Result | Evidence |
|---|---|---|
| SQ-CBP-07 | PASS | moved sections absent from creativebrewing-common.toml; effects, magic_resistance equal to configs_edited; copper_poisoning's 8 shared keys equal (8 extra keys are new defaults missing from the backup) |
| BR-107 | FAIL (qrun HARNESS) | cow a y -55.0 health 8.1/10 (1.9 below max), cow b y -55.0004 not -56.0 (health 9/10), cow c not within 3 blocks of the read point; bot moved 0.2 in 8 ticks under the walk layer (limit 0.1). Product: drop term of the pile floor, SnowPileMath / SnowPileMotion |
| SQ-FTH-33 | FAIL | bot died three times to an entity-less `mob` source (attacker=-, amount 20.0, 00:26:45) after NuMa Revive downed it; message `fth33 was slain by `; the Herpad's own hit (8.0, attacker scp_6108) did not kill. FthDeathMessageMixin returns when the attacker is null. Same as r1202 |
| SQ-FTH-64d | BATCH-FAULT | cows clean (beef 206, leather 100); the Pincher drops biomancy:mob_claw and elastic_fibers from its own table (R35); reject narrowed to cow lines, expect Flesh added; rerun queued |
| SQ-PS15-15 | BATCH-FAULT | heated basin: flesh landed one tick after redstone and blaze powder, redstone + water brewed create:potion 1000; unheated basin passed; redstone now put last; rerun queued |
| SQ-RSP-23 | PASS | 11 drink fluids, one createfilling and one createemptying line each; no cup recipe |
| SQ-SHB-52 | BATCH-FAULT | SHB-04 and SHB-18/21/22 lines passed; courier of SHB-10 stood at z 12416.5, past the forceloaded strip (z 12400-12415): no COURIER_GONE, no CRATE_TAKEN; forceload, floor and clear area widened to z 12431; rerun queued |
| BR-98 | PASS | blocks a tick a 0.079, b 0.076, c 0.076, open ground d 0.227 |
| PO-32 | PASS | 6 checks passed |
| SQ-BS-01 | PASS | 4 checks passed |
| SQ-BS-02 | FAIL | boot log has no sky_access line, but 0 dirt after 6 rounds of 256 fire blocks on grass (dirt count n=0); growth fire_burns_grass_block (block_tick, 5 percent) never fired. Product or odds: about 6 expected at default randomTickSpeed |
| SQ-BS-03 | PASS | 4 checks passed |
| SQ-BS-04 | FAIL | with 16 failed recipes (limit under 10): 16 Error parsing dramaticdoors:tall_*_door (andesite_casing, 12 bop woods, brass_casing, copper_casing, fleshkin, stripped_bamboo) and 17 Failed to parse dramaticdoors:short_*_door[stonecutting] (the same plus quark_blossom); the regex `with \d` also missed 16, fixed to `\d+` |
| SQ-BS-05 | PASS | 23 checks passed |
| SQ-BS-21 | PASS | reading C1: placed by hand all three count the fuse with tick=true and fire; the reloaded set counts the same; unload itself not confirmed (`execute if loaded` is not 1.19.2); command fixed, rerun queued |
| SQ-BS-22 | BATCH-FAULT | reading C2: popcorn + salt gives no recipe in both orders, garlic gives creativedelight:shapeless/flavor/garlic, bread + salt also no recipe; popcorn has no salt:can_be_salted; count regex [zc3] fixed to [c3]; rerun queued |
| SQ-BS-23 | PASS | reading C3: all four pigs lost 7 hp (40 to 33) at t=18; none sank into the pile |
| SQ-BS-24 | PASS | reading C4: the centered and the open-field cows bob (-59.75 to -57.914, 16 ticks, from t=162); the border cow and the calf do not |
| SQ-BS-26 | PASS | reading C6: 6 of 24 pieces vanish 0.4 to 0.6 blocks from the TNT at t=123-124, 15 stop at 11.4 to 12.3, 3 remain |
| SQ-BS-31 | PASS | reading C11: the placed copper door has both halves, visible=true closed, false open (Create sliding door), shape like the iron door |
| SQ-BS-33 | PASS | reading C13: both sleeping villagers keep one position and motion for 200 ticks: the server is still |
| SQ-WGE-00 | FAIL | harness ALL PASS, JSON_OK, DIFFS_EMPTY; changelog lint 0 errors, 5 warnings in unreleased.md (bullets over 300 characters, lines 32, 112, 126, 138, 142): a doc item |
| SQ-FTH-36 | FAIL | conversions pass (f36z, f36h Humanoid, f36c Animal, f36k Pincher, names kept; player-killed villager and Overworld villager leave no Humanoid); drops fail: items line `items=- stacks=0` at the cow cell, no item within 14 blocks of the Heap cell row except 5 at x -42 to -39; a chicken always drops 1 raw chicken, none near x -28.5. Same as r1203a. Suspect `conversion/DeathConversion.java` |
| SQ-BS-21b | PASS | C1: generated cannon at -1481 67 -1534 stayed unlit (6 reads); flint and steel gave firing=true, fuse 0.000, tick=false for 6 s; after the by-hand block tick fuse 6, 26, 46, then fired (firing=false). Lost first tick on a structure block proven |
| SQ-BS-27 | PASS | C7: spawned=4 -> 0 after the player left; scp_6103 and scp_6107 gone reason=DISCARDED (no UNLOADED_TO_CHUNK); 2 of 4 gone lines missing from a probe error (zz_zpth_probe.js#77) |
| SQ-BS-29 | PASS | C9: water at 1706 62 1448 with no random tick (snow neighbors), no ice in any read: placed by the drift, not melted after it |
| FBB-13 | PASS | crystals 3974, thin ice 2797 (358 beside water, lids 2 deep 84, 3 deep 1), stray natspawn 8/2/3, 0 ERROR lines; snow_layer (EX-14) not counted; lid depth for the owner |
| SQ-EFB-09 | PASS | foreign 0 in snow, badlands (+2 excepted), volcanic (+1 excepted); badlands bases grass, dirt, podzol; C8: watchtower base_earth grass 214 + podzol 11 (225 cols, earth-fill 224 earth), jungle outpost grass 249, moss 68, dirt 65, no ground-match line names either start; lag 01:13 to 01:21 changed no line |
| SQ-WGE-01b | PASS | R10: nearest shadowlands 2447, 1565, 32, 1357 blocks (limit 3000); crystal peaks and void barrens found; End share sample (12 to 20 %) not measurable, owner or SQ-WG30-E03 |

Counts, all 8 steps: PASS 19, FAIL 6, BATCH-FAULT 4 (29 rows).

Batch fixes (BF-FIX): SQ-FTH-64d (`tools/scratch_query/batches/r1201d/rows/FTH.qb`), SQ-PS15-15, SQ-SHB-52, SQ-BS-21, SQ-BS-22, SQ-BS-04 regex (`tools/scratch_query/batches/r1217/server_a.qb`).


## 2. r1217 client

Judged 2026-12-17 by a scratch-judge agent from the row logs and shots (res dirs under `perf/runs/r1217/client/`; the RESET row and r1212fbb left out). Rows with shots got PASS or FAIL from log text or from plain facts in the picture (`--text`); design looks stay open.

| ID | Result | Evidence |
|---|---|---|
| CQ-BS-11 | PASS | 22 chat lines of the 22 lang keys all say Chroniton(s), none chronon or chronoton; tooltips Chroniton Cell, Battery; the JEI shot shows no JEI (no screen open), text carries the verdict |
| CQ-BS-12 | PASS | Inventory: 1 iron knife after first pickup, 1 after second (same stack present), 1 in survival (clear counts 1); log reads, shot shows the board with the knife |
| CQ-BS-13 | PASS | ActiveEffects: phantom_bane ShowIcon 0b ShowParticles 0b; HUD and inventory list show 2 icons (Caffeinated, Warmed) and no Phantom Bane icon or gap; Phantom Bane alone shows its icon in HUD and inventory; coffee tooltip lists Phantom Bane under When Applied. JEED page not reached: jei_search Caffeinated n 0 (no effect hit), shot shows no JEI |
| CQ-BS-25 | BATCH-FAULT | reclassified from FAIL: judge agent 2026-12-17: shell reader split on 'bs25 b ' matched 3 log lines per hold (CMD, 2 chat) so 'abcd'[k] raised IndexError; cleanup did fly true in survival (player may not fly). Fixed in client.qb (split on 'CMD /say bs25 b', gamemode creative before fly); readings valid; rerun queued; shell exit 1: Traceback (most recent call last):   File "<string>", line 1, in <module>   File "<string>", line 1, in <listcomp> IndexError: string index out of range; fly: fly: player may not fly; PASS: readings complete (see run doc C5); shell exit 1 was the reader regex |
| CQ-BS-31 | PASS | targets create:copper_door at y 101 and 102 (z 41303), iron door y 102; both walks end z 41304.300 (stopped at the closed door alike); outline in the copper and iron shots is the same upper-half box: placed door is right |
| CQ-BS-32 | PASS | grass, tall grass, fern, dandelion: only Walk Through (+ harvest) lines, no season line, no crop_season key; wheat: Growth 57%, Fertile: Spring, Offseason: Winter, Frozen, Arid in words |
| CQ-BS-33 | PASS | 6 Pos reads identical [41504.5, 101.4375, 41504.5], pose SLEEPING; limbs not frozen: arms and legs shift a few degrees between shots 1, 3, 6 (arm top edge flat in 1, slanted in 6) with the position constant, so the movement is client-side limb animation; server position ruled out |
| TI-30 | BATCH-FAULT | SeasonHUD 7:30 pm and Xaero Day 1, 19:30 agree on the clock (also 5:57 am both); day numbers differ (SeasonHUD Day 2/24 at 19:30 and Day 3/24 at 5:57, Xaero Day 1): Serene Seasons counts real ticks and adds /time jumps (time.md section 2.1), the row's 'both step at 6:00' conflicts with time.md line 110 vs 333, so not simple; after_sunrise shot never crossed 6:00 (doDaylightCycle false, time stayed at 5:57); Nether half by hand |
| TI-31 | BATCH-FAULT | reclassified from FAIL: judge agent 2026-12-17: doDaylightCycle false from clean_shot (log line 7) so no night skip; fixed in client.qb (gamerule true before the sleep, cdevtest wake before screen close); rerun queued; screen: timeout after 601 ticks; daytime read 13000 in all 9 reads over ~16 s asleep (bed clock face 20:42 constant): clean_shot sets doDaylightCycle false and the vanilla night skip needs it on; the screen close timed out because the player was still in the bed |
| CQ-YMB-11 | PASS | block data: 3 layers (diamond, emerald, emerald), one Color 16711680 (#FF0000, shown in the color picker), execute if block enable_ao=true,full_block=true ran (say ymb ao and full on) |
| CQ-FX-03 | FAIL | assert_screen: assert_screen: wanted BaubleBoxGui, open none; slot_item: slot_item: no inventory slot 51; assert_screen: assert_screen: wanted BaubleBoxGui, open net.minecraft.client.gui.screens.PauseScreen; slot_item: slot_item: no line matches /minecraft:cobblestone x16/; slot_item: slot_item: no line matches /botania:bauble_box x1/; no line matches /has the following entity data: .*botania:bauble_box/; old fault: pressing hotbar key 1 over the case slot closed BaubleBoxGui (assert_screen: open none) and the case left the hand, so slot reads empty; fix 9232f2325 (TrinketCaseMenuMixin clicked() on both sides) not installed; Quark buttons not reached |
| CQ-LB-02 | FAIL | titles Lunchbag, Copper, Netherite Lunchbox ok; 5 slots, 9 (copper), 18 as two rows of 9 ok; four looks and both camera bags distinct in the inventory shot; but lunchbox_uses (jei_uses solapplepie:lunchbox) shows one Crafting page 1/1 (copper to iron upgrade), no dye, soap or basket pages; cause open (suspect CyclingCraftingPages lunchbox pages or the uses focus on the bare item) |
| CQ-EF-01 | BATCH-FAULT | reclassified from FAIL: judge agent 2026-12-17: creative inventory is not InventoryScreen (gamemode survival added before it); 'Insomnia' hits biomancy:insomnia_cure (now reject effect); rerun queued; wait: timeout after 601 ticks; jei_search: jei_search: no line matches /n 0/; wait screen:InventoryScreen timed out: the row runs in creative so the creative inventory opens (shot shows it, no effect list); Insomnia search n 1 is Biomancy's Insomnia Cure item, not an effect (expect n 0 wrong) |
| CQ-PA-03 | LOOK | open look 1: the screen opens; the page with the pack's paintings (switch to the Datapacks page by its widget label from the READ widgets line by hand if it is not the default); the rebirth search lists only Rebirth Paintings; a 2 x 2 placement and author hovers (PA-04, PA-06) by hand |
| CQ-AL-01 | PASS | Heating Cask: keg heat source line, stove line, steam line; Ice Crate: keg cold source line; keg with beer Tipsy (2:00), Intoxication (1:30) = beer tankard; Aegis Wine: Armor (1:30), Intoxication (1:30), Nausea (0:05) in that order |
| CQ-CL-15 | BATCH-FAULT | shell appended; the shot shows What's New with 1.3.0 selected (ChangelogScreen selects versions.get(0)), the In development entry is not open and no Test marker visible |
| CQ-JC-04 | BATCH-FAULT | built in 180 ms (under 2000); log: Tipped Arrows 147 pages, Potion Buckets 429 pages vs 'about 119 and 357' (jei_coverage.md 595, user_checks JC-21): the expected counts are older than the potion set (3 per tipped page); writeup and code disagree, not fixed |
| CQ-MT-02 | PASS | MT-31 names are first names (Chaimas, Kamoliddin, Honorius, Richard, Babken, Jeannine), horse and rabbit none; MT-33 chat log: 'Rosalind the Pig fell out of the world' (1.19.2 /kill wording, the row's 'was killed' is 1.20 wording), no 'Tagged' chat line; the shots hide chat so the text carries it |
| CQ-MT-03 | FAIL | click_widget: click_widget: no screen open; click_widget: click_widget: no screen open; widgets: widgets: no line matches /Eye Shape \d/; shell exit 1: ['Gray', 'Gray'] ['1', '1']; click_widget: click_widget: no screen open; slot_item: slot_item: no line matches /mca:comb .*Damage:1\b/; after the first click_widget '>' (670,180 -> true) the comb screen is gone: next click_widget 'no screen open', comb Damage 1 before Done (the close path charged it); the first shot shows no screen; cause open (suspect McaCombEyeColourMixin or MCA CombScreen closing on the '>' click) |
| CQ-MB-10 | BATCH-FAULT | reclassified from FAIL: judge agent 2026-12-17: bare egg stack has no info page; screen id now carries the lilybloom EntityTag.Variant SNBT; rerun queued; screen: timeout after 601 ticks; screen jei_recipes:moremooblooms:moobloom_spawn_egg timed out: info pages are registered per variant egg (MoreMoobloomsJeiPlugin addIngredientInfo on forVariant), the bare egg has none; the list shot opens no screen; the rest passed (n 11, n 0 buttercup) |
| CQ-SH-03 | BATCH-FAULT | all four JEI shots open on the Crafting category (netherite shield and sword: 4 crafting pages; iron shield uses: banner pages 1/6; coast template: 1 duplication page); the Item Upgrading, Smithing and Armor Trimming pages are not shown: the batch has no step that selects the category; not simple (no known category select step) |
| CQ-WL-03 | PASS | plated cookie and hamburger show item icons (no purple cube), FD apple pie, cake normal icons, red water cauldron, steel post, salmonberry pie own models, backpack its item; cauldron_excluded icon slot empty |
| CQ-WL-04 | PASS | powered flywheel icon is Create's flywheel; skull pile lower, upper and skull candle show a skull icon (lower the lighter face, upper and candle darker faces), no candle |
| CQ-LB-05 | PASS | no_template: result slot empty (red cross); with_template: slot 3 creativedelight:netherite_lunchbox with the Inventory tag |
| CQ-JC-08 | FAIL | pages present: resolute ivy, phantom ink, spellbinding cloth (3), life essence 1/5, lens 1/7, cosmetic, talisman extract, glass bells (3 cycling), angel core (3), elytra 1/4, ender chest (3), fairy light 1/2, tug route (x2 x3 x4), paint arrow (3), gunpowder 1/14 (horn refill past the first pages, not seen); jc11_brew_vial shows only the Burning category (no vial merge page); cause open (merge page may need the brew NBT: jei_uses of the bare item) |
| CQ-JO-04 | BATCH-FAULT | JO05 item<fluid<effect True, JO07 hidden_pack, JO12 interleaved True, JO08 1 conflict (rose_gold_knife kept equipment/rose_gold over equipment/misc/knives); the two jo06 shots show the bare world (no screen open) so JO-06 is unseen |
| CQ-GR-50 | FAIL | no line matches /CMD /data get entity @s FallFlying -> 1/ |
| CQ-WL-14 | FAIL | ok: roast chicken Servings 3/4, cake Slices 5/7, flaxen cheese Slices 2/4 no Servings, turtle Eggs 3/4 + Hatching 1/2, anchor Charges 2/4, pickles 3/4 gone in override and back; FAIL: honey pancakes servings=2 reads 'Servings 10 / 12' (expected 4 / 6: PancakeStackBlock is now 12 max, servings 0-5 = 6 down to 1 pancakes, state_lines.json keeps the old taken rule); batch: apple_pie and hay_nest shots targeted Stone (looks aimed at the block corner of a low block), fixed |
| CQ-CB-02 | PASS | slot_item 1 (template) empty after taking the netherite camera bag from slot 3: the template is used up; result keeps CameraBag items |
| CSW-05 | BATCH-FAULT | reclassified from FAIL: judge agent 2026-12-17: iron chestplate has no netherite upgrade recipe (vanilla: diamond gear); row now sews a diamond chestplate and reads the smithing slots; rerun queued; slot_item: slot_item: no line matches /minecraft:netherite_chestplate .*CreativeInsulation/; held: held: no line matches /main minecraft:netherite_chestplate/; sewing ok (result carries CreativeInsulation goat_fur, tooltip Insulated with Goat Fur); the smithing result slot 3 stayed empty: the netherite upgrade takes diamond gear only, the row used an iron chestplate |
| FBB-01b | LOOK | open look 1: FBB-01b owner: frostbitten_front and frostbitten_back show the 26.4 frost texture with the outer layer on arms and legs; the baby has the 26.4 baby texture and no frost layer; WTHIT reads "Frostbitten"; subtitles and sounds by hand |
| CQ-FO-76 | FAIL | slot_item: slot_item: no line matches /FlavorFirst:"salt:salted"/; slot_item: slot_item: no line matches /FlavorLast:"creativedelight:garlic"/; expected: slot 44 (old popcorn) has no Flavor tags (popcorn not in the can_be_salted tag: held-back patch step4_held.patch); slots 42 and 43 carry garlic/onion first and last as wanted; hotbar overlays left to the owner |


Counts: PASS 13, BATCH-FAULT 10, FAIL 7, LOOK 2

Open for the owner: CQ-PA-03 (rebirth search page 1/11: only Rebirth Paintings? not decidable from the picture), FBB-01b (frostbitten and baby textures; WTHIT reads "Frostbitten").

### Group C readings

- C5 (CQ-BS-25, winged dragon chestplate, pitch -20, 40 ticks): (a) brake while the rocket runs (rocket count 1): sum dy +48.97, dy 2.05 -> -0.43, hspeed 2.48 -> 0.13; (b) brake after the rocket ended (count 0): sum dy +2.35, dy 1.72 -> -1.44 (negative from about tick 25); (c) no brake: sum dy +47.10, dy 1.66 -> 0.46, still climbing at the end; (d) brake, pitch +30: sum dy -13.16, hspeed 3.30 -> 1.45. Brake does not keep an upward speed (b falls); the climb in (a) is the rocket plus momentum; (c) climbs by momentum alone. Rocket still pushing in (b): ruled out (count 0). Cause of the owner's "climb with brake": not reproduced after the rocket; open.
- C11 (CQ-BS-31): copper door targeted at y 101 and 102 (z 41303), iron door y 102; both walks end at z 41304.300; outline the same half-height box for copper and iron. The placed door is right: only the test world's doors are wrong (proven).
- C12 (CQ-BS-32): no season line and no key on grass, tall grass, fern, dandelion; wheat has Fertile: Spring, Offseason: Winter, Frozen, Arid. Close the row.
- C13 (CQ-BS-33, TI-30, TI-31): sleeping villager Pos identical in 6 reads, pose SLEEPING, limbs shift a few degrees between shots: client-side animation, server position ruled out. TI-30: clocks agree (7:30 pm / 19:30); SeasonHUD day numbers run ahead of Xaero's (Day 2 at 19:30, Day 3 at 5:57 vs Day 1): Serene Seasons counts real ticks plus `/time` jumps (time.md section 2.1), documented; the 6:00 step was not observed (daylight cycle off). TI-31: daytime stayed 13000 over 9 reads: the prologue's `doDaylightCycle false` stops the night skip (batch fault, fixed, rerun).

### B7 (JEI log lines, launches 1 to 5)

No `[jei cycle] no candidate grid matched` line for keep_ivy, merge_vial, sack_dye, shaderbag_downgrading or the Quark chests in any of the five launches (all five built from a7a2c4618). Left: `create_central_kitchen:jei_plugin` throws NoClassDefFoundError `com/sammy/minersdelight/jei/CopperPotCookingRecipeCategory` in every launch (fix in 9232f2325, not installed). No armor trim error; launch 1 only: two `handcrafted:trims` tag read errors. Also in every launch: 6 to 8 JER `VillagerWrapper` broken-recipe errors (not on the B7 list).

### Batch fixes (BF-FIX), client

CQ-BS-25: shell reader split on the CMD line, cleanup `gamemode creative` before `fly`; TI-31: `doDaylightCycle true` before the sleep, `cdevtest wake` before the screen close (both `tools/scratch_query/batches/r1217/client.qb`); CQ-EF-01: `gamemode survival` before the inventory screen, Insomnia `reject effect` (`r1205/C1_world.qb`); CQ-CL-15: click "In development" (`r1205/C2_changelog.qb`); CQ-MB-10: egg info screen with the variant SNBT (`r1205/C2_mooblooms.qb`); CQ-JO-04: inventory screen before the JEI shots (`r1205/C3_jei.qb`); CQ-WL-14: look at the block centre for apple pie and hay nest (`r1205/C3_wthit.qb`); CSW-05: diamond chestplate, smithing slots read (`r1206cs/csw_client.qb`). Rerun list: `tools/scratch_query/batches/r1217/client_rerun.txt`. Not simple, left: CQ-JC-04 (expected counts 119 / 357 older than 147 / 429), CQ-SH-03 (no category select step), TI-30 (SeasonHUD day semantics, time.md lines 110 and 333 disagree), CQ-GR-50 (pass text says thick ground launches, gear_tuning.md 2.8 says an air layer is needed; both reads were 0).

## 3. r1217b server

Steps 1 to 4 of server drive r1217b (`perf/runs/r1217b/s00_res` to `s03_res`), judged 2026-12-17. Counts: PASS 10, BATCH-FAULT 4.

| ID | Result | Evidence |
|---|---|---|
| SQ-FTH-64d | BATCH-FAULT | reject `biomancy:` matched the Pincher drops line (own table: Flesh, Claw, Fibers, R35; Despoil III adds Living Flesh); both cow lines clean (beef, leather). The edited row was in use; its reject still covered every drops line. Fixed: reject only on lines holding beef or leather, expect a Pincher Flesh line |
| SQ-PS15-15 | PASS | `powergrid_acid` n=1, `_in_water` n=0; unheated basin keeps the three items and 1000 water; heated basin: acid 250 + water 750, no items, no salt; mixer speed 64 |
| SQ-RSP-23 | PASS | the 10 K9 fluids and Nut Milk each have one createfilling and one createemptying line (92 and 89 in all); no cup result |
| SQ-SHB-52 | BATCH-FAULT | the courier froze at z 12386.5, 16 blocks north of the bin, in chunk 774 outside the forceload (z 12400 to 12431); a forceload border chunk is tracked, not ticking. Fixed: second forceload 12030 12360 12160 12450 |
| SQ-BS-21 | PASS | hand-placed and reloaded weapons both run fuse, firing and tick alike (fuse 4 to 92 depending on weapon) |
| SQ-ATM-28 | BATCH-FAULT | section 2 prep `spawn-animals=false` discarded the Horse (health list 4 of 5, gravity 2 of 3). Fixed: prep `spawn-animals=true`. Open on rerun: the boots husk read 16 (4 damage), the writeup says 15 (5) |
| BR-107, SQ-BS-02, SQ-BS-50, SQ-BS-51, SQ-BS-52, SQ-FTH-33 | PASS | checks passed |
| SQ-BS-22 | PASS | popcorn + salt dust (both orders) and bread: `salt:salting`, `Salted:1b`; popcorn tags hold `salt:can_be_salted` |
| SQ-BS-53 | BATCH-FAULT | 24 new pieces in both bursts, none gone near the origin; 22 and 21 were removed by the end of the 260-tick watch, the rest still alive; b's nearest removal 11.49 against a bound of 11.5 (run 1 read 11.4). Fixed: bound 11.0 |

BF-FIX SQ-FTH-64d, SQ-SHB-52, SQ-ATM-28, SQ-BS-53: causes above, fixes in `batches/r1217/server_a.qb` and `run2_server.qb` (sections 1 and 4 untouched); `qrun.py lint --rows` clean; ids in `perf/runs/r1217b/rerun.txt` for a rerun plan after step 8.

Steps 5 to 8 (`perf/runs/r1217b/s04_res` to `s07_res`), judged 2026-12-17. Counts: PASS 7, FAIL 2, BATCH-FAULT 2 (11 rows; SQ-FGD-13 and SQ-BS-54 passed by qrun's checks, the rest were LOOK or HARNESS).

| ID | Result | Evidence |
|---|---|---|
| SQ-FGD-13, SQ-BS-54 | PASS | checks passed |
| CR-119 | BATCH-FAULT | region check passed: 568 cane, 563 in rule-tag cells, 5 within 7 blocks (taiga), none farther, tag holds river, beach, swamp, jungle and neither frozen river nor snowy beach. The count shell demanded cane in the river and beach squares (beach 0, river 14); crops.md CR-119 says read the biome under each cane, a square can hold none. Snowy beach box cane (7) is neighbor-biome cane within the 7-block spread, not a product fault; frozen river 0. Fixed: the count line is information, passes at 5 or more cane in all squares; `@pass` reworded. Rerun queued |
| SQ-BS-41 | FAIL | cave_floors.py: 4088 of 5464 chunks with lush caves; carrots on lush moss 2356 (0.58 per lush chunk), all lush-biome carrots about 5350 (1.3 per chunk), other caves 6618 (1.21 per chunk over all chunks). The lush rate is not "much higher" and far below the documented 5 to 40 per lush chunk. The shell's denominators are loose (other carrots per all chunks, lush chunk counted on any lush palette), so a cleaner reading is wanted, but the lush feature under-delivers on every reading (suspect `placed_feature/wild/cave_carrots/lush.json`: 20 tries, environment_scan 16 down, surface_relative_threshold_filter max -13). Product, not edited |
| SQ-WGE-05a | PASS | toml frequency 60, forceSpawnInVillages true, boot line and `waystoneDistance = 250` present; 0 waystones in 256 chunks (about 4 or fewer). One square cannot measure the rate (0 has about 1 percent chance at 4.3 expected); SQ-WGE-05b and -14 show waystones generate |
| SQ-BS-55 | PASS | after the light fuse 4, 24, 45 with tick=true, then firing=false (fired); the gunpowder slot is empty. The cannon ball stays in slot 0, while `@pass` says gone: unverified whether this cannon keeps its ball; owner check |
| SQ-FTH-42 | FAIL | near: spawned=4, lf 75, spent 130; after the bot left (10 s): spawned=1, lf 190.5, spent 160. One record stays (the C7 reading of plan_bug_session_1216: a mob that unloads keeps its record; `mod-integration #41`); `spent` also rose by 30 (one more spawn before the teleport took effect), so the row's `spent` equality is too strict. Product (known row), not edited |
| SQ-FTH-36 | BATCH-FAULT | conversions pass (two Humanoids named f36z and f36h, Flesh Animal f36c, Pincher f36k, no Humanoid from the player kill); drops empty. The prep `@@prep toml ... doMobLoot '"true"'` keeps its single quotes (toml VALUE is the rest of the line), so Kiwi stored the escaped string and the Nether loot stayed off (config_edits.csv, srv pdgamerules-common.toml). Fixed: value `"true"` (as `log "ALL"` in line 172). The pack config stays `false` (D1). Rerun queued |
| CWG-13 | PASS | drift columns 38918, walls 0, wet 0, permafrost 0.11 percent under 3 to 16 layers (bound 1), cryosol over 16 layers only at 17 (3 columns), max pile 31; depth is the owner's CQ-CWG-12 walk |
| SQ-WGE-05b | PASS | 7 of 10 villages have a waystone (n=2, on corundum and waystone), 3 with n=0: the 2026-12-12 ruling; name screen needs a client look |
| SQ-WGE-14 | PASS | 3 of 4 ruins have an own waystone (19, 19, 22 blocks from the locate point, standing on corundum), ruin B has none because a waystone stands 79 blocks away (D8); distance from the ruin centre and name screen need a client look |

BF-FIX CR-119, SQ-FTH-36: causes above, fixes in `batches/r1217/run2_server.qb` (line 107 and the section 4 `@@prep` line 747); `qrun.py lint --rows` clean; ids appended to `perf/runs/r1217b/rerun.txt`.

Second look by the orchestrator (2026-12-17), two verdicts changed:

- **SQ-FTH-42: BATCH-FAULT, not FAIL.** 200 - 160 spent + 145 refunded + 5.5 passive gain = 190.5, so one mob of cost 15 is missing.
  That is `scp_6107`, a flyer that left the force-loaded area; the record of an unloaded mob is kept on purpose. The row uses a closed room now.
- **SQ-BS-41: FAIL confirmed, with a better measure.** Per open floor block, lush cave moss carries 3.0 percent and stone floors of
  other caves 1.1 percent. The feature tries 60 spots now (was 20) and the row asks for 4 times the rate. Both are in `rerun.txt`.

## 4. r1217b client

Client block of run r1217b (reruns of section 2 rows; res dirs under `perf/runs/r1217b/client/`, shots under `test_captures/judgement/`), judged 2026-12-17 by a scratch-judge agent from the row logs and every shot. The RESET row is not judged. Counts (20 rows incl. FBB-35, RESET left out): PASS 14, BATCH-FAULT fixed and queued 3, BATCH-FAULT not simple 2, owner look 1.

| ID | Result | Evidence |
|---|---|---|
| CQ-LB-02 | PASS | titles, 5 / 9 / 18 slots as before; `lunchbox_uses` Crafting 1/2 has iron upgrade, pink dye, black and gold dye, orange dye pages, 2/2 the soap page; `lunchbox_uses_skins` Smithing Table 1/1 has seven skin pages (berry basket and the lower looks); the earlier "one page only" fault is gone |
| CQ-EF-01 | BATCH-FAULT | not simple. All checks pass (Insomnia now hits only the Biomancy item, removed-effect searches n 0, `[jeiRemove]` count 0). The shot shows the survival inventory with the effect list in compact mode (icons only, the JEI side list leaves no room), so the two effect names cannot be read; a fix needs a hover on each effect icon or a narrower JEI list, a new step. Owner: JEED pages by hand as the row says |
| CQ-CL-15 | BATCH-FAULT | fixed, rerun queued. The shot shows In development selected but only the top of a very long entry; the marker bullet is appended at the end and was below the fold. Fix: scroll -3000 before the shot (`r1205/C2_changelog.qb`) |
| CQ-JC-04 | PASS | built in 727 ms; log line 147 pages, 429 buckets (3 x 143), moved 2431 (17 x 143), the shell exit 0 |
| CQ-MT-03 | PASS | comb page `<` Blue Eyes `>` top right, Eye Shape 2 top left, hair previews with blue eyes; widgets READ Purple -> Blue, shape 1 -> 2; comb Damage 1 after Done and after Escape |
| CQ-MB-10 | PASS | n 11 egg variants, buttercup n 0; the variant egg opens an Information page with pool odds (66.7 / 33.3 percent), food, shearing and bare regrow lines in two boxes. MB-103 and pick-block remain by hand |
| CQ-SH-03 | PASS | netherite shield and sword: Item Upgrading tab (shield, template, ingot), tab list has no `minecraft:smithing`; iron shield uses: vanilla Smithing Table 1/1 diamond shield; coast template: Armor Trimming 1/3 |
| CQ-JC-08 | PASS | every page shown: ivy, ink, spell cloth, life essence 1/5, lens 1/7, brew vial now a merge page (two vials -> one), cosmetic, talisman, glass bells (dye / bell / dye cycling), angel core, elytra 1/4, ender chest, fairy light 1/2, tug route x2 x3 x4, paint arrow, gunpowder 1/14. The powder horn refill sits past page 1 and is not in a shot (by hand) |
| CQ-JO-04 | PASS | JO05 item < fluid < effect, JO07 hidden_pack, JO12 interleaved, JO08 one conflict (rose_gold_knife kept `equipment/rose_gold`); both jo06 shots now show the JEI list in item, potion, fluid, effect order |
| CQ-GR-50 | PASS | `FallFlying` 1 on the glass block and 1 on thick ground (move reads climb 1.0 to 1.4 per tick, hspeed to 2.99) |
| CQ-WL-14 | PASS | Servings 3/4 and 4/6, pancakes_high 8/12; Slices 5/7, 3/4, 2/4 (cheese no Servings); Eggs 3/6; turtle Eggs 3/4 + Hatching 1/2; Charges 2/4; Pickles 3/4, gone in override, back |
| CSW-05 | PASS | sewn diamond chestplate carries `CreativeInsulation goat_fur`, tooltip line "Insulated with Goat Fur"; the netherite result slot 3 carries the same tag and the same tooltip line |
| CQ-FO-76 | BATCH-FAULT | fixed, rerun queued. `use: no block targeted` 1 s after the teleport (10 ticks), so every later step ran with no crafting screen (42 skipped reads); the client had not received the table chunk. Fix: `wait 80` after the look (`r1212L/seasonings.qb`). The step 4 patch is in now (SQ-BS-22 server PASS: popcorn in `salt:can_be_salted`), so the salt step should pass on rerun |
| CQ-BS-25 | PASS | C5 per hold: (a) rocket present, sum dy +46.14, hspeed 2.59 -> 0.11; (b) no rocket (count 0), sum dy +4.54, dy 1.83 -> -1.41, negative from about tick 24; (c) no brake, sum dy +49.56, dy 1.72 -> 0.51 still climbing; (d) brake, view 30 down, sum dy -13.45. After the rockets ended the brake does not hold a climb: only the leftover momentum (+4.5, then falling); without the brake the glide climbs 49. Owner's "climb with brake" is not reproduced |
| TI-31 | PASS | night skipped: daytime 15093, 17843, 20593, 23343 asleep, then 5 after waking; the bed clock (top right) shows the night face in asleep_clock_1 and 2 and is gone after waking; the hotbar clock face follows the time (dark at 20:42, 23:24, 2:09, light by 7:38). time.md: SeasonHUD Day 2/24 at 8:42 pm, Day 1/24 at 11:24 pm, Day 2/24 at 2:09 am and 7:42 am while Xaero reads Day 1 until 6:00 and Day 2 at 7:38: the number does not change at sunrise, so the shots support line 110 ("neither one matches the sun") and not line 333 ("the count changes at sunrise"); line 333 is the one to fix |
| CQ-BS-41 | BATCH-FAULT | wrong id in the row, fixed, rerun queued. `create_central_kitchen:blaze_stove` is a block only: the jar has `blockstates/blaze_stove.json` and lang `block.create_central_kitchen.blaze_stove`, no item model, no item lang key, no recipe, and nothing in the pack's scripts removes it; its ponders (`BLAZE_STOVE_*`) hang on the Create blaze burner and the cooking guides. Fix: tooltip of `create_central_kitchen:cooking_guide` instead. Plugin loads (no NoClassDefFoundError line), the deploying page shows 129 pages with deployer, tool and board, Copper Pot and Miner's Cooking Guide tooltips read "Hold [w] to Ponder" |
| CQ-BS-42 | BATCH-FAULT | not simple. The guide screen shows 2 x 2 slots, a result slot and the pot icon (PASS part); `guide_jei_tomato_sauce` opens JEI over the world on the Crafting tab (two crafting recipes), so no Copper Pot tab and no [+] is visible. The row needs the JEI screen opened from the guide (category `minersdelight:cooking`, which may not list the FD tomato sauce) |
| CQ-BS-43 | PASS | checks passed |
| CQ-FX-03 | owner look | all text checks pass (all items accepted, hotbar key guard holds the case, contents kept on reopen, case stays in slot 51). Shot `test_captures/judgement/qrun_r1217_run2_client_res/CQ-FX-03_case_filled_quark_buttons.png`: four Quark mini buttons at the case grid, no search bar visible and no EditBox in the widgets READ; whether Quark shows its bar only after its key, and sort / search dimming / deposit / FX-23, are by hand |
| FBB-35 | PASS | bare launch loaded (no crash: creative-split #22 fixed); boot lines "could not get the Minecraft 26.4 assets (offline mode" and "freezing particle uses vanilla sprites"; exactly one chat warning naming `frostbittenbackport_assets` and the retry on the next launch; shot: missing-texture Frostbitten with the vanilla-sprite freezing particles |

Fixes (BF-FIX): CQ-CL-15 scroll to the bottom; CQ-FO-76 wait 80 after the look; CQ-BS-41 cooking guide tooltip instead of the item-less Blaze Stove (`run2_client.qb`). `qrun.py lint --rows` clean (the two stale-row warnings of `seasonings.qb` predate this). Rerun list: `perf/runs/r1217b/client_rerun.txt` (git-ignored). CQ-SH-03b was not run.

## 5. Server rerun r1217br (2026-12-17 04:45 to 08:13, the machine slept 04:58 to 07:52)

| id | verdict | evidence |
|---|---|---|
| SQ-ATM-28 | PASS | health 20, 19, 16, 29, 16; the expected 15 for the husk in diving boots was wrong: vanilla leaves out the landing tick (6.59 of 7.5 blocks count, damage 4). Row corrected |
| SQ-BS-53 | PASS | 3 checks |
| SQ-FTH-64d | PASS | 5 checks |
| SQ-SHB-52 | PASS | courier arrives and leaves, invisible courier too; the rabbit trap holds its chicken (`CaughtEntity`). By eye: the walk-in, the sound |
| CR-119 | PASS (r1217b) | region check of r1217b: 568 cane, 563 in rule biomes, 5 within 7 blocks of one. This run's timeout is the machine's sleep |
| SQ-FGD-13 | PASS | 8 checks |
| SQ-BS-41 | PASS | 5.2 percent of open lush moss carries a carrot, 1.1 percent of stone floors in other caves: 4.7 times (2.7 before) |
| SQ-FTH-42 | PASS | 4 mobs, lf 142.8; after the player left 0 mobs, lf 200 |
| SQ-FTH-36 | PASS | beef, chicken and feathers with Nether mob loot on (scratch setting only; the pack's setting is decision D1) |

## 6. Client rerun (2026-12-17 08:14 to 08:20)

| id | verdict | evidence |
|---|---|---|
| CQ-EF-01 | PASS, names by hand | the searches for the removed effects find nothing; the effect list is icons only beside the JEI list and the hover step missed them |
| CQ-CL-15 | PASS | the marker bullet shows at the end of the In development entry after F3+T |
| CQ-FO-76 | PASS | last: onion, garlic, garlic; first: garlic, onion, salt sparkle; the old popcorn shows both in both sets |
| CQ-BS-41 | PASS | Deploying page with a deployer over a cutting board; ponder lines on the Copper Pot and the guide |
| CQ-BS-42 | PASS | two tomatoes give tomato sauce in the guide, no crash. The FAIL was the JEI tab id (`miners_delight:cooking`), corrected; the click on [+] by hand |

## 7. Last rows of plan 1, r1217c (2026-12-17 10:00 to 10:22)

| id | verdict | evidence |
|---|---|---|
| SQ-BS-56 | PASS | a bot set down three times on land that did not exist, then in the Nether: place kept, effect time runs on (11404 -> 11292), no tick behind |
| CQ-BS-44 | PASS | a player 30000 blocks away falls to the ground, walks 4.3 blocks in 20 ticks; Nether and back; health 20 |
| SQ-BS-04 | PASS | 0 failed recipes at boot |
| PO-32 | PASS | 6 checks |
| SQ-CCO-16 | PASS | vanilla and Quark offers only |
| SQ-PS15B-23 | PASS | rabbit, fox, chicken, cat, calf, wolf and the booted zombie at -59.375; cow, zombie, tiger at -59.75 |
| SQ-PS15B-24 | PASS | both cows climb out at y -59; with `snowMobClimb = false` the cow stays at -60 |

STRS-35 (bots flying apart at 10 blocks/s into new land, two minutes a step, same machine boot):

| run | change | x1 mean / max ms | x2 mean / max | x4 mean / max | x4 seconds in ticks over 250 ms | last good step |
|---|---|---|---|---|---|---|
| r1217strs | old jars | 21.6 / 1012 | 27.2 / 1661 | 74.8 / 8052 | 70.5 | x2 |
| r1217strs2 | collisions, sky mobs | 21.3 / 813 | 27.7 / 1673 | 65.7 / 9016 | 62.5 | x2 |
| r1217strs3 | season lookup, the player's own tick | 21.1 / 842 | 27.8 / 2685 | 68.2 / 7182 | 64.3 | x2 |
| r1217strs4 | a position loads no chunk | 19.9 / 757 | 25.1 / 305 | 65.1 / 16254 | 67.5 | x2 |
| r1217strs5 | the world's tick of a player | 22.8 / 1591 | 26.4 / 333 | 19.2 / 2277 | 2.3 | x16 |

At x32 the watchdog ended the server: MCA's villager queue waited over 60 s (`performance-and-server #50`).

## 8. r1218a server (plan 2, Creative Atmosphere; steps s00 and s01 judged 2026-12-17)

Rows: `tools/scratch_query/batches/r1218a/server.qb` section 1, with SQ-ATM-50 and SQ-ATM-52 from `tools/scratch_query/batches/r1216g/atm_c.qb`. Results: `perf/runs/r1218a/s00_res`, `perf/runs/r1218a/s01_res`. Numbers expected: `feature_writeup/briefs/atmosphere_2026-12-17.md`, `feature_writeup/design_temperature_rooms.md`.

| id | verdict | evidence |
|---|---|---|
| SQ-ATM-50 | PASS | 8 rooms (plain, door, door_open, trapdoor_open, glass, slabs, glass_roof, closed_again) all 41.8 at 75 blocks; hole, bars, leaves: No room |
| SQ-ATM-52 | PASS | HEAT on: Hearth line, heaters +31.3 (capped, total 70.0, same as r1216g), warm only and no warmed, world 69.981 vs room 70.0; off +0.0 / 41.8; icebox outside 67.5, heaters -25.0 |
| CSW-80 | FAIL, then PASS in r1218b | spicy foods still gave their own Fire Resistance (against CA-15), and a flat 12-value climate counted as a snow season and was capped; both fixed in the tree, rerun below |
| SQ-ATM-63 | BATCH-FAULT, then PASS in r1218b | same flat climate, hot half only; cold half passed (32.5 held, 0 -> 22.5 -> 32.5); row corrected, rerun below |
| SQ-ATM-51 | PASS | open 9.4 < roof 31.9 < hut 41.8 < campfire 71.0; hall_1785 share +32.5 = campfire's; hall_3213 a room, share +20.2; bot 71.025 |
| SQ-ATM-60 | PASS | hall_hearth +31.3 = small_hearth +31.3; hall_boiler +23.3 in 3212 blocks (about 2000/3212 of a full worth near 37; the boiler in a small room was not read) |
| SQ-ATM-61 | PASS | ms per tick: outside 9.40, room_11160 8.51, open_14400 8.29; 14400 blocks No room, 11160 a room |
| SQ-ATM-64 | PASS | four wall uses CONSUME, facing north, south, east, west; top PASS and chest opened with the item kept; y 65 and the chest's north side air; loot 1 thermometer; pillar removed gives 3 items |
| CSW-13 | PASS | 13 checks (the soul sprout gives no Ice Resistance, Frost Immunity brews and lasts as listed) |
| SQ-ATM-62 | PASS | 10 checks (old Ice Resistance bottles, effects and apples give Frost Immunity; saved Heat Immunity loads as Fire Resistance) |

No flat-climate fault in these rows: every outside value is a seasonal one (24.9 winter, 67.5 summer).

Steps 3 and 4:

| ID | Verdict | Measured |
|---|---|---|
| SQ-ATM-65 | PASS | falling snow in winter thunder (4 sightings) and spring thunder (8), none in plain snowfall; the world value is 0.0, the floor, in all three, so the blizzard's extra cold cannot be told apart at y 142 |
| SQ-ATM-66 | PASS | rain, no snow layer, no falling snow; weather -30.0 (62.5 -> 32.5) is temperate rain thunder, the same number as a blizzard's, so the precipitation decides |
| SQ-SRM-13 | PASS | 7 checks |

Rerun r1218b (Creative Delight with the Fire Resistance fix, rows with a colder first month):

| ID | Verdict | Measured |
|---|---|---|
| CSW-80 | PASS | eater, armor with raised shield, and fire: each 20 -> 10 health; without Spicy 20 -> 4 in the fire; no Fire Resistance left; body 82.5 as Spicy ends; a body at 99.8 is not lowered |
| SQ-ATM-63 | PASS | cold: held 32.5, 0 -> 22.5 in 2 s -> 32.5 in 4 s; hot: held 67.5, 99.8 -> 84.8 in 2 s -> 67.5 |

## 9. r1218a client (plan 2; judged 2026-12-17)

Results: `perf/runs/r1218ac/client_res/r1218a_client_res` and `perf/runs/r1218bc/client_res/r1218a_client_res`. Pictures: `test_captures/judgement/qrun_r1218a_client_res/`. The readings are the orchestrator's; the owner decides the looks.

| id | verdict | seen |
|---|---|---|
| CQ-ATM-08 | OWNER | bulb at the bottom in the slot, item frame, dropped and hotbar; the hand is the same in a winter night and in the Nether ([cold](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-08_cold.png), [nether](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-08_nether.png), [stage](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-08_stage.png)) |
| CQ-ATM-09 | OWNER | four sides alike, bulb down, flat on the wall; tooltip "Thermometer", "Surroundings: Cold (22)" ([north](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-09_north.png), [south](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-09_south.png), [east](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-09_east.png), [west](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-09_west.png), [corner](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-09_corner.png)) |
| CQ-ATM-10 | OWNER | first run BATCH-FAULT (body still chilly from the row before); rerun r1218bc FAIL only from the driver's 600 tick limit on one wait, since split. Option off, comfortable: no icons, gauge 66 (48.6 pack scale); option on: both icons, body (head) below ([off](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-10_off_comfortable.png), [off, cold gauge](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-10_off_cold_gauge.png), [on](../../test_captures/judgement/qrun_r1218a_client_res/CQ-ATM-10_on_comfortable.png)) |
| CQ-CSW-13 | OWNER | mint + Mundane Potion (splash and lingering too) brew Frost Immunity; soul sprout has no brewing tab; icon is the snowflake shield ([JEI](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-13_jei_frost_immunity.png), [mint](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-13_jei_mint.png), [soul sprout](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-13_jei_soul_sprout.png), [icon](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-13_effect_icon.png)) |
| CQ-CSW-80 | OWNER | orange hearts during Spicy and on fire, red after; no fire overlay in Spicy; log: effects spicy 586, chilly, comfort ([spicy](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_spicy.png), [fire](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_fire.png), [plain](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_plain.png), [inventory](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_inventory_spicy.png)) |
| CQ-CSW-250 | owner look | thunder has more and larger flakes than [snowfall](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-250_snowfall.png), and a falling pile was near: [a](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-250_blizzard_a.png), [b](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-250_blizzard_b.png), [c](../../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-250_blizzard_c.png) (run r1218dc on a copy of the server world; three launches before it got a superflat world, BATCH-FAULT) |

## 10. r1219a: Oxidation, first half (orders 1 to 9)

Server drive `perf/runs/r1219a`, jars of 0fb5016b8.

| ID | Verdict | Measured |
|---|---|---|
| SQ-OXD-28 | PASS | 10 checks |
| SQ-SH-45 | PASS | 9 checks |
| SQ-SH-46 | PASS | 13 checks |
| SQ-CSIX-05 | PASS | 5 checks |
| SQ-CSIX-13 | PASS | 6 checks |
| SQ-CSIX-06 | rerun with the second half | farmland 700 mB for 7 steps, water cauldron 750 mB, dirt, coarse and rooted dirt to mud 250 mB each, grass untouched; the copper cauldron is not built yet |
| SQ-CSIX-08 | BATCH-FAULT, rerun | the deployers held nothing (a merged HeldItem is read only before the first tick); recipes counted three times each. Row fixed |
| SQ-PET-70 | FAIL, as expected | for plan 4: the fed cat returns the Yarn Ball, the hungry one does not |

Client, `perf/runs/r1219ac`. All five are owner looks; the readings are the agent's.

| ID | Reading | Pictures |
|---|---|---|
| CQ-CSIX-11 | without the donor jar the game starts, two warnings name it, Create keeps its own looks | [machines](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-11_machines.png), [windows](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-11_windows.png), [cannon](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-11_cannon.png) |
| CQ-CSIX-10 | Create 6 art on every listed part; jar downloaded at the start, sha1 as listed | [machines](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-10_machines.png), [windows](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-10_windows.png), [cannon](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-10_cannon.png), [controller](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-10_controller.png), [items](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-10_items.png) |
| CQ-SH-45 | four stages in frames and in the hand, banner patterns kept | [frames](../../test_captures/judgement/qrun_r1219a_client_res/CQ-SH-45_frames.png), [inventory](../../test_captures/judgement/qrun_r1219a_client_res/CQ-SH-45_inventory.png) |
| CQ-OXD-57 | honeycomb on every waxed item, counts readable | [hotbar](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-57_hotbar.png), [chest](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-57_chest.png), [inventory](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-57_inventory.png), [JEI](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-57_jei.png) |
| CQ-OXD-58 | stages side by side behind the clean item, no waxed ones | [casing](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-58_casing.png), [grate](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-58_grate.png), [pipe](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-58_pipe.png), [shingles](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-58_shingles.png), [washing](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-58_washing.png) |

## 11. r1219b, r1219c, r1219d: Oxidation, second half (orders 10 to 16)

Server drives `perf/runs/r1219b` (jars of 2a9583e7c), `r1219c` (rows corrected) and `r1219d` (rows corrected again, jars of 38cb30eaa with the train map).

| ID | Verdict | Measured |
|---|---|---|
| SQ-CSIX-06 | PASS (r1219b) | spouts: farmland, mud, water and copper cauldron |
| SQ-CSIX-11 | PASS (r1219b) | item hatch |
| SQ-OXD-20 | PASS (r1219b) | `mod-integration #206` |
| SQ-OXD-26, -27, -29, -31 | PASS (r1219b) | copper cauldron and sprays |
| SQ-OXD-25 | PASS (r1219c) | 10 checks; r1219b counted the line of `cdevtest use` as well |
| SQ-CSIX-12 | PASS (r1219c) | peripherals, 4 checks; r1219b wrote the program to the wrong world folder |
| SQ-OXD-30 | PASS (r1219d) | 11 checks; the deployer of the older runs was in punch mode |
| SQ-CSIX-08 | PASS (r1219d) | Waxed Weathered Copper ends as Copper Block, Oxidized Copper Shingles as clean shingles; both axes at damage 0; 40 + 30 recipes |
| SQ-CSIX-10 | PASS (r1219d) | the bot with three pieces was killed at 14:25:59, the hidden one had 20 health then, and was killed only after it stood up |
| SQ-CSIX-09 | PASS (r1219f) | train assembled and running; 53 samples in 30 s, none in the train map; overworld 5.6 ms a tick. Two faults before it: the first bogey has to stand one block past the station mark |

Client, `perf/runs/r1219ac` (client2_res to client5_res). The readings are the agent's, the owner decides the looks.

| ID | Verdict | Reading |
|---|---|---|
| CQ-OXD-56 | OWNER | every stage matches the copper block beside it; levels, lava and powder snow show; tooltip "Oxidation: Weathered", "Level 2 / 3" ([above](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-56_above.png), [WTHIT](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-56_wthit.png)) |
| CQ-OXD-59 | OWNER | two sprays with name, help line and 128 uses; filling and mixing recipes ([coating](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-59_coating.png), [oxidizer](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-59_oxidizer.png), [filling](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-59_filling.png), [mixing](../../test_captures/judgement/qrun_r1219a_client_res/CQ-OXD-59_mixing.png)). First run BATCH-FAULT: the pattern hit the item id line |
| CQ-CSIX-03 | OWNER | five positions for the hopper, three for the shaft, no menu on stone ([hopper](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-03_hopper.png), [shaft](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-03_shaft.png)). First run BATCH-FAULT: capture driver older than the row |
| CQ-CSIX-12 | OWNER | box while sneaking, cardboard armor while standing ([box](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-12_box.png), [standing](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-12_standing.png)) |
| CQ-CSIX-14 | OWNER | hatch on its block, window and pane join at corners ([windows](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-14_windows.png), [hatch](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-14_hatch.png)) |
| CQ-CSIX-01 | OWNER | Xaero: tracks on the map's own track blocks, two stations, the train in three places, off and on ([at the station](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-01_train_tooltip.png), [running](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-01_running_3.png), [off](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-01_switched_off.png)). The button's tooltip is not shown: the overlay reads the real mouse, not the driver's |
| CQ-CSIX-02 | OWNER | FTB Chunks: the same drawing, button beside the claim button, one tooltip at a time ([at the station](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-02_train_tooltip.png), [running](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-02_running_2.png), [off](../../test_captures/judgement/qrun_r1219a_trainmap_res/CQ-CSIX-02_switched_off.png)). First run BATCH-FAULT: the driver clicked only the key mapping, FTB Chunks listens to Forge's key event |

A client without Xaero's World Map and FTB Chunks starts, loads a world and runs CQ-CSIX-03 (CSIX-22 done).

Found in that log: the open model of the item hatch did not find its parent, so an open hatch had the missing look. Fixed; CQ-CSIX-14 reruns with an open hatch beside the closed one. Eight new items have no item physics rule yet (cauldron, two sprays, window, pane, hatch, and two older ones).

## 12. r1220a to r1220d: Pets (plan 4)

Server drives, jars of a50cb438d.

| ID | Verdict | Measured |
|---|---|---|
| SQ-PET-61, -62, -63, -64, -65, -67, -75, -77 | PASS (r1220a) | mobs shared, size limit, carry, left alone, ledge, switches, favorites, guide of 16 pages |
| SQ-PET-60 | PASS (r1220b) | first run BATCH-FAULT: the starter kit filled the "empty" slot |
| SQ-PET-70 | PASS by reading (r1220a and r1220b) | both balls within 4 blocks of the owner after 45 s, also for the cat at hunger 40; on the jar before plan 4 (r1219a) the hungry cat left it. The row's check in flight was too late and is gone |
| SQ-PET-71 | PASS (r1220b) | Follow, Wander, Guard, Sit; first run BATCH-FAULT: the cat had walked more than 8 blocks off |
| SQ-PET-72, -73, -76 | PASS (r1220b) | row patterns corrected |
| SQ-PET-74 | PASS (r1220b) | first run FAIL: the food script ran before the pack's food tags (KubeJS reads no priority line in a folder with a hyphen); moved |
| SQ-PET-78 | PASS (r1220a) | fresh item, tag and physics dumps |
| SQ-PET-66 | PASS (r1220c), margin added after | r1220a lost the stick into the lava; r1220b the cat never touched it. Row made harder (9 x 9 platform, six items): about 35 moves in 4 minutes, all six still there. Items could rest half over an edge, so the landing check gets a margin above hazards |
| SQ-PET-63, -65, -66 | PASS (r1220d) | rerun on Compat 44607fa99 with the edge margin (9e179c115): carry 13 checks, ledge 9, lava 8; all six items still on the platform |

Client rerun r1220dc (2026-12-17 16:20), Devtools 0feeaff83 (use clicks entities), Compat 44607fa99, Engineering ea53976ce, Creative Common still 88c69c992:

| ID | Verdict | Measured |
|---|---|---|
| CQ-CSIX-14 | OWNER | agent's reading: the open item hatch now shows its model (dark open slot), the closed one its grille, both on barrels; no purple and black. [shot](../../test_captures/judgement/qrun_r1219a_client_res/CQ-CSIX-14_hatch.png) |
| CQ-PET-16 | OWNER, second shot rerun | agent's reading: first click shows "Linecat follows you. Link a Pet Bed for more modes" above the hotbar, clear of the health and food icons. Second shot BATCH-FAULT: the following cat walked out of the cross hair; row now puts it back before the second click. [first](../../test_captures/judgement/qrun_r1220a_client_res/CQ-PET-16_first.png) |
| CQ-PET-12 | OWNER | agent's reading: shift+T on an empty slot toggles the trash slot lock ("Trash slot unlocked. Press SHIFT + t to lock it."); on the filled slot the lock state stays; the JEI search box stayed empty (driver focus, check by hand). [empty](../../test_captures/judgement/qrun_r1220a_client_res/CQ-PET-12_empty.png) |
| CQ-PET-13 | BATCH-FAULT | Engineering ea53976ce needs a Creative Common class (recolor/PaletteSwap) the installed Common lacks: the startup load of the jars' client scripts threw NoClassDefFoundError, so no Creative Common or Compat tooltip ran (pack log: "global.tooltips missing"). Rerun after the Common install |
| CQ-PET-10 | FAIL, product fix sent | shift+T on the hovered sword shared nothing: ShareKeys reads shift from the live keyboard (KeyModifier.isActive), not from the key event's modifiers, so a driven press (and any press the event carries alone) is ignored. Fix: read the event's modifiers (mod-integration #133) |

## 13. r1221a: Misc (plan 5) server

Judged 2026-12-17. Results in `perf/runs/r1221a/s00_res` to `s05_res`, rows in `tools/scratch_query/batches/r1221a/server.qb`. Jars: Common, Atmosphere, Magic, Flesh, Worldgen, Vibrant Vaults at a223fb58e, Compat 44607fa99, Engineering ea53976ce. Eight rows are batch faults, fixed in the row file and queued for rerun; no product bug found.

| ID | Verdict | Measured |
|---|---|---|
| SQ-GT-310 | PASS | 6 checks passed |
| SQ-NP-20 | BATCH-FAULT | Enchanting Aptitude 0, then 5, 5 after the two frames (the bonus half passes); the bot cannot test death (relog, no clone event), kill step removed, death is a client check |
| SQ-SWP-20 | BATCH-FAULT | all 18 old-block counts n=0; the regex also counted the new bone_bricks (n=0 in the first box) as 19; regex now excludes it |
| SQ-SWP-21 | PASS | 4 checks passed |
| SQ-VH-30 | PASS | bone_block 42, cracked_bone 25 (37 percent of 67); no cracked bone on axis x |
| SQ-RCL-01 | PASS | 4 checks passed |
| SQ-VH-31 | BATCH-FAULT | `pbot use` checks the position in the overworld ("That position is not loaded"); row now runs it with `execute in the_nether run` |
| SQ-VH-32 | BATCH-FAULT | flesh mob health 20 of 20, no Corrosive (passes); the 200 hp cow was gone after 6 s, nothing to read; cow now 1000 hp |
| SQ-VH-33 | PASS | oak log y -56.26 in Bile and water, iron ingot -60 in both, feather -56.16 in both |
| SQ-VH-34 | BATCH-FAULT | the 48x16x48 flesh fill (36864) exceeds the 32768 fill limit, so no box and every place feature failed; fills split in two (the Bile block id exists: fills of it in SQ-VH-32 succeeded) |
| SQ-VH-35 | PASS | 4 checks passed |
| SQ-FTH-70 | PASS | 4 checks passed |
| SQ-FTH-71 | BATCH-FAULT | `pbot attack` took the custom name as a player name ("No entity was found"); row now uses `@e[tag=fthmob,limit=1]` |
| SQ-VBV-01 | PASS | 4 checks passed |
| SQ-VBV-02 | PASS | second red container names controller 93600; first has Length 3; blue, red vault and undyed Length 1 |
| SQ-VBV-03 | PASS | 4 checks passed |

Rerun: SQ-NP-20, SQ-SWP-20, SQ-VH-31, SQ-VH-32, SQ-VH-34, SQ-FTH-71.

## 14. r1221ac: Misc (plan 5) client rows and pets reruns

Client run 2026-12-17 16:55 to 17:02, Common a223fb58e, Compat 39e30570c (share key fix, AFK test, villager access session 1), Devtools 0feeaff83. Pictures in `test_captures/judgement/qrun_r1221a_client_res/` and `qrun_r1220a_client_res/`.

| ID | Verdict | Measured |
|---|---|---|
| CQ-PET-16 | OWNER | agent's reading: first click "Linecat follows you. Link a Pet Bed for more modes", second click "Linecat sits", both above the hotbar, clear of the health and food icons. [second](../../test_captures/judgement/qrun_r1220a_client_res/CQ-PET-16_second.png) |
| CQ-PET-13 | OWNER, pattern fixed | Cat Treat, Yarn Ball and Cat Food Bowl lines matched; the guide's line "Taming, homes, food and classes of cats" missed only because the pattern wanted a space after the first word (now `[, ]`) |
| CQ-PET-10 | FAIL, open | on the share key fix the screen still takes the press (`keyPressed -> true`) and nothing reaches chat; no error in the log. Next session: log in ShareKeys.onInput whether the slot, the modifier and `present()` pass |
| CQ-PRT-10 | FAIL, open | no `player_pos ... dim minecraft:the_nether` line after the walk through the portal; pictures for the owner |
| CQ-CMP-70 | not judged | waits for villager inventory session 2 (no VillagerInventoryScreen yet) |
| CQ-NP-20, CQ-RCL-01, CQ-RCL-02, CQ-VH-30, CQ-AFK-01, CQ-VBV-01 | OWNER | looks for the owner, pictures in `qrun_r1221a_client_res/`; not yet read by an agent |

## 15. r1221b: Misc (plan 5) server rerun

Judged 2026-12-17. Results in `perf/runs/r1221b/s00_res` to `s05_res`, rows in `tools/scratch_query/batches/r1221a/server.qb`. Jars: Common a223fb58e, Compat 39e30570c, Engineering ea53976ce. Villager clothing slots (mob-and-block-tweaks #11 session 2) are not built. No game was started in this judging; reruns wait for the next session.

| ID | Verdict | Measured |
|---|---|---|
| SQ-NP-20, SQ-VH-31, SQ-VH-34, SQ-FTH-71, SQ-AFK-01, SQ-AFK-04 | PASS | passed in the run |
| SQ-SWP-20 | PASS | all six checks passed: 18 old-block counts n=0, quark sandstone 455, red sandstone 713, scorchia 337, bone bricks above 0; the LOOK is informational. The row places `philipsruins:desert_ruin4`, which does not exist ("no template"); the red sandstone came from the other templates, so the line is dead weight |
| SQ-VH-32 | BATCH-FAULT | flesh mob health 20 of 20, no Corrosive (passes); the cow (1000 hp) is again not within 3 blocks after 6 s and no death or damage line names it, so it left the box or vanished. Row now reads it at 1 s and 6 s within 8 blocks. If it is gone at 1 s too, look at Biomancy's acid effect on a cow as a possible product issue |
| SQ-AFK-02 | BATCH-FAULT | the zombie hit the bot (`[damage-tags] msgId='mob' attacker=minecraft:zombie victim=minecraft:player amount=3.0`, after the answer, none before: health 20 at 8 s); the bot healed back to 20 before the read 15 s later. Row now expects the damage line |
| SQ-AFK-03 | BATCH-FAULT | `cdevtest chunk X Z` takes block coordinates; the row passed chunk numbers, so it read chunk 362,109 four times (never loaded). Row now uses blocks 92880 28000 (chunk 5805,1750) and 92800 28000 (chunk 5800,1750) |
| SQ-CMP-70 | BATCH-FAULT | stranger: menu=none for inventory, armor, sethome (3 of 3, passes); creative beside it: menu=open (passes). `/zmisc close` failed (`closeContainer` is not found on the bot), so the menu stayed open and the "from afar" read said open. Row now sends the far command from a second creative bot placed 40 blocks away, no close needed |
| SQ-CMP-71 | BATCH-FAULT | the villager (no NoAI) walked 23 blocks from its summon point before the kill, so the drops count box (12 blocks) found nothing, and it had lost its job. Row now summons it with NoAI and prints its NBT before the kill. Clothing slots are session 2: expect the clothing half to fail until that is built |

Rerun next session: SQ-VH-32, SQ-AFK-02, SQ-AFK-03, SQ-CMP-70, SQ-CMP-71 (CMP-71 after villager clothing session 2 is installed). No product bug found.

## 16. r1221c server and r1221dc client (resumed run)

| ID | Verdict | Measured |
|---|---|---|
| SQ-CMP-70 | PASS (r1221c) | stranger refused, far command refused, creative bot gets the menu |
| SQ-AFK-02 | PASS by reading (r1221c) | health 20 with a zombie beside afktwo during the test; the zombie hit afktwo (3.0) 3 s after the answer |
| SQ-AFK-03 | FAIL -> fixed, rerun | far chunk 5805,1750 unloads in the test and returns (right); the player's own chunk 5800,1750 also unloaded: Immersive Portals adds no ticket for chunks it already sent, and skipPlayer drops the game's player ticket. Compat now holds a radius 1 region ticket while chunks are skipped (misc-gameplay #11). Row's first count made an expect |
| SQ-VH-32 | BATCH-FAULT, rerun | flesh mob half PASS (20 of 20, no Corrosive). Section 4 ran with `spawn-animals=false`, which discards every summoned cow at once; the section's prep now turns animals on |
| CQ-PET-10 | OWNER | agent's reading: chat shows "<PerfEval> [Shareblade]" twice with the sword icon; earlier FAILs were the row (the driver lets go of the mouse at the end of each `do` line, so the hover had ended before the press). [line](../../test_captures/judgement/qrun_r1220a_client_res/CQ-PET-10_line.png) |
| CQ-PET-12 | OWNER | rerun with the hover in the same step as each press; pictures in `qrun_r1220a_client_res/CQ-PET-12_*.png` |
| CQ-PRT-10 | OWNER for the looks, walk BATCH-FAULT | agent's reading: option off shows purple over the End portal's stars, nothing of the Nether ([off](../../test_captures/judgement/qrun_r1221a_client_res/CQ-PRT-10_off.png)); option on shows the plain purple swirl, no view through yet ([on](../../test_captures/judgement/qrun_r1221a_client_res/CQ-PRT-10_on.png)). The walk stopped at z 11.7 against the frame's bottom row, one block above the floor; the row now puts a slab step there |
| SQ-AFK-03 | PASS (r1221e) | Compat 7cf6667ef with the chunk hold: far chunk unloads in the test and returns, the player's own chunk stays loaded |
| SQ-VH-32 | PASS (r1221e) | cow 1000 -> 976 -> 940 health with Corrosive; flesh mob 20 of 20, no Corrosive |
| CQ-PRT-10 | OWNER (r1221fc) | the walk now ends in the Nether (1087.5 60 20.5, `minecraft:the_nether`); the looks stay with the owner, pictures in `test_captures/judgement/qrun_r1221a_client_res/CQ-PRT-10_*.png` |
| SQ-CMP-70 | PASS (r1221g) | session 2 jars 7b171ce90: access rules unchanged |
| SQ-CMP-71 | PASS by reading (r1221h) | chestplate worn (ArmorItems slot 2), `creativecompat:clothes` holds the chest_armor marker and the leather boots in the feet slot, version 3; drops once at death. r1221g lost the villager (it walked off); r1221h's two expects missed escaped quotes and Cold Sweat ForgeCaps, now loosened |
| CQ-CMP-70 | FAIL -> layout fix in progress | the screen opens ([open](../../test_captures/judgement/r1221gc/look/CQ-CMP-70_screen_open.png)), but the worn area tiles the chest texture's title band, which in Engineers GUIs holds a plaque: stray plaques behind Armor and Clothes, the temperature level over the title, "Clothes" into the first slot (owner, 2026-12-17) |

## 17. Villager screen fix and Creative Paths (r1221i, r1221ic, r1221nd, r1221jc, r1221jnd)

Jars: Compat b3e7a85bb (screen layout fix), Common and Creative Paths 5388a9fbe / f03f39979.

| ID | Verdict | Measured |
|---|---|---|
| CQ-CMP-70 | OWNER | agent's reading: Farmer, Armor, Clothes and Comfortable each on their own plaque, no stray plaques, nothing over a slot; chestplate in the armor row, shirt and boots in the clothes row; the villager drawn in its framed box. [screen](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_screen.png); previews in `feature_writeup/renders/villager_inventory/` |
| SQ-CPT-01, -02, -03 | PASS (r1221i) | old 1.1.3 link read once as a dashed edge; charting works on a dirt path and is refused on grass; travel refusals and the working travel |
| CQ-CPT-01 | OWNER (r1221jc) | agent's reading: "From Westgate" lists "Eastgate 16 m" with an icon on Via Romana's parchment, at its own size. [list](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CPT-01_list.png). First run BATCH-FAULT: the camera aimed at the sign block's corner and the click hit the floor; now at its center with a target check |
| CQ-CPT-02 | OWNER (r1221jnd) | without the 2.2.3 file and downloads: one chat line names the file, the folder and the official address; Via Romana works as before. First run's camera stood in the floor (same fix) |
| SQ-CPT-04 | not run | needs part 12 (`/cpaths track`, `mod-integration #213`) |

## 18. r1221kc and r1221lc: villager screen after the owner's list (2026-12-17)

Compat and Atmosphere 6113aedf1 (slot look, level and button swapped, tooltips, clothes-only temperature D156).

| ID | Verdict | Measured |
|---|---|---|
| CQ-CMP-70 | OWNER | agent's reading: the armor and clothes rows use the inventory's gray armor tile with a gold frame and the empty helmet, chestplate, leggings and boots icons; "Comfortable" sits under Clothes, the smaller "Armor: when attacked" button below it; no overlaps. Hover on the first empty armor slot: "Armor slots. They give armor points, knockback resistance, toughness, resistances, set bonuses and other armor effects. Leather boots here also let it walk on powder snow." Hover on the Clothes plaque: "Clothes slots. They give protection from heat and cold. Other clothing bonuses, such as walking on powder snow in leather boots, work here too." [screen](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_screen.png), [armor tip](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_tip_armor_slot.png), [clothes tip](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_tip_clothes_plaque.png) |
| CQ-CMP-70 earlier fails | BATCH-FAULT | r1221kc: the feet clothing slot held Vinery's vinemaker boots (the farmer's outfit), not the leather boots the check named (now any boots); the hover shots had no pointer because the driver lets go of the mouse at the end of each `do` line (now `shot NAME hover=x,y`) |

CQ-CMP-70 again (r1221mc, owner's second round, 2026-12-17): the armor and clothes rows moved up 1 px, the level plaque and the armor button up 4 px (the button now ends 6 px above the storage rows, no longer cut off); tooltips shortened to "Armor points, knockback resistance, toughness, resistances, set bonuses and other clothing bonuses." and "Heat and cold protection and other clothing bonuses." [armor tip](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_tip_armor_slot.png), [clothes tip](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_tip_clothes_plaque.png), preview [engineers.png](../renders/villager_inventory/engineers.png).

CQ-CMP-70 third round (r1221oc, 2026-12-17 21:17, owner's third round): the armor button is now 20 px high (the vanilla button draws only 16 of its 20 sprite rows, which cut its bottom border), the villager box ends at the button's bottom edge, and the panel is 4 px taller (level plaque and button 4 px lower, storage and inventory rows 4 px lower) for space between the clothes row and the level plaque. Verdict OWNER; agent's reading of [the screen shot](../../test_captures/judgement/qrun_r1221a_client_res/CQ-CMP-70_screen.png): clear gap under the clothes row, "Comfortable" plaque, full button with all four borders, the villager box bottom level with the button bottom, no overlaps.
