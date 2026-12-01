# Scratch queue archive

Queue sections whose rows all PASSed on the jars still installed (`qrun.py archive`, plan_process_overhaul.md P2.5), with their verdict history. Generated from `feature_writeup/testing/rows/*.qb` (`@@archived`) by `python3 tools/status_index.py`; never hand-edited. The rows stay data: `qrun.py plan` plans them again when a jar or source changes.

<!-- generated:status_index begin rows_ATC_1 sha1=6d80807f6df5 -->
## Armor Trims list cache, 2026-10-27 ([perf.md](../perf.md) 10.3, TODO `perf #10`)

Target: Creative Common 1.1.03 built 2026-10-27 13:08 (in `mods/` since 13:22, rebuilt with the first-tick water fix below); copy it
into the scratch `mods/` over the 2026-10-26 jar. Probe: copy `tools/armor_trims_cache_test/atc_probe.js` into
`srv/kubejs/server_scripts/zz_atc_probe.js` before boot. Output `[atctest] PASS|FAIL|INFO ATC-nn ...` in
`logs/latest.log`. Optional baseline for SQ-ATC-03: boot once with the 2026-10-26 jar from `mods/`; the probe then
shows the uncached timing (ATC-03 and ATC-06 FAIL there, which is expected).

| ID | World | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-ATC-01 | A | Boot; grep latest.log for `ArmorTrimsLargeItemListsMixin`, `armor_trims`, `LargeItemLists` | No mixin warning or error for the new mixin; Armor Trims' common setup runs (no exception from `LargeItemLists`) | Injection failure: the 1.3.3 method descriptors in the mixin (`getAllItemsOfType(Ljava/lang/Class;)`, `getAllTrimmable()`); a crash at setup: `ArmorTrimsItemCache.ready()` true too early |
| SQ-ATC-02 | same | `/atctest` (correctness) | `INFO ATC-01` 1 class; ATC-02 reads `FAIL ... getAllTrimmable 50 entries, 50 items, reference <n>; missing ...` by design: since `gear/tuning #14` (2026-11-02) the cached list keeps only the 50 items of `creativecommon:trimmable_armor` ([gear_tuning.md](../gear_tuning.md) 2.10), while the probe's reference is every ArmorItem plus Armor Trims' trimmable tags (226 on 2026-11-30), so the dropped sets show as missing; no `extra` id; `PASS ATC-04` (ArmorItem list = registry scan); `PASS ATC-05` (chestplate in, stick out) | Entries other than 50, or an `extra` id: Creative Common `compat/ArmorTrimsItemCache` tag filter, or the tag (`kubejs/exported/tags/item_tags.json` `creativecommon:trimmable_armor`; a deliberate tag change updates gear_tuning.md 2.10 and this row); an entry present only uncached means the cache was filled before tags loaded |
| SQ-ATC-03 | same | Same run (performance): read `ATC-03`, `ATC-06` | `PASS ATC-03` (second call returns the same list); `PASS ATC-06`: 288 calls of each list well under 50 ms in total (the uncached jar: roughly 0.2 s per call, the 58 s JEI page) | ATC-03 FAIL: `ready()` false on a running server (registry not reported locked), so nothing is cached |
| SQ-ATC-04 | same | `/reload`, wait for it, `/atctest` again | `PASS ATC-07` (trimmable list rebuilt after the tag reload), ATC-02 to -06 PASS again, same counts as before the reload; reload time no worse than 28 s | NOT rebuilt: `TagsUpdatedEvent` listener not registered (`ArmorTrimsItemCache.init` in `CreativeEngineering`) |

Client checks (no scratch server; throwaway client or the user's game after the jar is installed):

- **CQ-ATC-01** (performance) Join the pe3 world (or any existing world): latest.log `[jei] Armor Trims pages: 288 trim
  recipe(s)` and JEI's start time. Expected: JEI start about 60 s shorter than 89 s / 77 s (perf.md 10.1); join to
  playable about 60 s shorter. A JFR from join, if taken, shows no `LargeItemLists.getAllItems` hot spot.
- **CQ-ATC-02** (correctness) JEI Armor Trimming page: 288 recipes, the same templates, armor and materials as before;
  the Item Upgrading page and the hidden netherite smithing recipes unchanged (SmithingTemplateJEI log lines).
- **CQ-ATC-03** (correctness) Trim a chestplate at the smithing table (preview shows, result trimmed), trimmed armor
  draws its trim in the inventory and hotbar, untrim it in the crafting grid; after `/reload` the same still works.

Results 2026-10-27 evening run (Run log): SQ-ATC-01 to -04 PASS (probe fixed: `java.lang.System` is class-filtered): 226 items = registry scan, 288 calls 0-2 ms, list rebuilt after `/reload`. CQ-ATC-01 to -03 open (client). 2026-10-27 night (perf.md 12, throwaway client, three joins): CQ-ATC-01 PASS: `[jei] Armor Trims pages: 288 trim recipe(s), 25 template upgrade recipe(s)`, JEI start 15.8 / 18.6 / 17.0 s (89 / 77 s), Play to playable 47-48 s; no JEI plugin over 1.2 s. CQ-ATC-02, -03 not run (need eyes on the page and a smithing table).

**Verdict history** (archived 2026-12-01):

- SQ-ATC-01: PASS r1130w2 (2026-12-01); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-ATC-02: PASS r1130w2 (2026-12-01); PASS r1130w2r1 (2026-11-30); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-ATC-03: PASS r1130w2 (2026-12-01); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-ATC-04: PASS r1130w2 (2026-12-01); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
<!-- generated:status_index end rows_ATC_1 -->

<!-- generated:status_index begin rows_BREED_1 sha1=1fe20b207840 -->
## SQ-BREED Animal breeding and bee flower audit, 2026-11-10 ([breeding_audit.md](../breeding_audit.md) section 7; TODO `mobs/tweaks #14`, `mobs/bees #1`)

Driver prep (`@@prep`, applied before each boot): `A: spawn-animals=true`

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-BREED-01 | A | needs a new `/dumpbreeding` in Creative Devtools (not written yet; until then the scratch probe `zp9 breed` writes the same dump, r1115 `perf/runs/r1115_p9_a1/breeding_dump.json`, results in breeding_audit.md 3 and 4): for every `Animal` entity type, `isFood` against every registered item; for every block that is a `FlowerBlock` or `TallFlowerBlock`, whether item and block are in `#minecraft:flowers`; write `kubejs/exported/breeding_dump.json` | maned wolf, duck, goose, Crab, Toretoise rows filled; F-B7 candidates (shiny flowers, Creeper's Crush, firefly bush, Floral Enchantment bushes, Buzzier Bees four-leaf clover) classed by block class | edit the section 3 and 4 rows of the report |
| SQ-BREED-02 | A+client | after the Creative Compat and Creative Delight jars are installed: `/reload`, then `/dumptags item,block`; JEI, Just Enough Breeding pages | `#minecraft:flowers` items have no `wild_` item, no `botania:special_flowers` member, no flower crown or leaf pile; block flowers hold `wild_onions`, `wild_carrots`, `wild_potatoes` and no other `wild_`; `blueprint:pig_food` 3 items, `cat_food` and `ocelot_food` 2; no `alexmobs:bison_breedables`; JEI shows breeding pages for duck, goose, BB grizzly bear, both Fungi cows and the Cozy cat; latest.log has `[jei] Just Enough Breeding: 6 extra breeding page(s)` | wild list: `flower_tags.js` / `animal_tags.js` regex; page missing: entity id in `BreedingPagesJEI` |
| SQ-BREED-03 | A | `/reload`; feed a pig carrot, a cat and an ocelot cod, a bee a wild carrot item and a poppy; place a wild carrot and a wild rice near a hive | pig, cat, ocelot breed; the bee refuses the wild carrot and accepts the poppy; bees pollinate the wild carrot and ignore the wild rice | tags above |

**Verdict history** (archived 2026-12-01):

- SQ-BREED-01: PASS r1126q2a (2026-11-27); PASS r1115 (2026-11-15)
- SQ-BREED-02: PASS r1126q2a (2026-11-27); PASS r1120nv (2026-11-21)
- SQ-BREED-03: PASS r1129qr (2026-11-29); BATCH-FAULT r1128q (2026-11-29); BATCH-FAULT r1126q2a (2026-11-27); PASS r1114 (2026-11-14)
<!-- generated:status_index end rows_BREED_1 -->

<!-- generated:status_index begin rows_BREED_2 sha1=ae63cc5df4f3 -->
## SQ-BREED flower tag cascade fix, 2026-11-16 ([plan_small_fixes_1116.md](../plan_small_fixes_1116.md) P7; [breeding_audit.md](../breeding_audit.md) section 8 last row; TODO `mobs/bees #4`)

Targets the instance's `kubejs/server_scripts/tags/animal_tags.js` as of 2026-11-16 (`/reload`). Group A. Rerun SQ-RDB-02 beside it.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-BREED-04 | A | `/cdevtest tag item minecraft:flowers`; `/cdevtest tag item creativecompat:physics/floats`; `/cdevtest tag item another_furniture:planter_box_placeables`; `/cdevtest tag item creativecompat:flower_box_plants`; `/cdevtest tag block creativeworldgen:ground_match/plants`; `/cdevtest tag block creativeworldgen:template_trim/plants`; `/cdevtest tag block chalk:chalk_cannot_draw_on` | `minecraft:flowers` items: no `wild_` id, no flower crown or leaf pile; physics/floats: wild plants, `botania:` special flowers, the flower crown and both azalea leaf piles; planter_box_placeables and flower_box_plants: the small-flower wild plants (for example `rusticdelight:wild_cotton` if it was a small flower); ground_match/plants, template_trim/plants and chalk_cannot_draw_on: the wild crop blocks (Farmer's Delight, Corn, Delightful, Miner's, Rustic) | `flower_tags.js` (item tags) or `animal_tags.js` (block tags) `keep(...)` runs after `t.remove`, or a tag owner script replaces the tag later (priority) |

**Verdict history** (archived 2026-12-01):

- SQ-BREED-04: PASS r1126q2a (2026-11-27); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_BREED_2 -->

<!-- generated:status_index begin rows_CDFW_1 sha1=1dd32e0500ea -->
## SQ-CDFW CD framework: juice keys, generators into CD, family rows, 2026-11-01 ([creative_delight.md](../creative_delight.md) 35; TODO `creativedelight/framework #4`, `#7`, `#12`)

Needs the Creative Delight jar built 2026-11-01 20:38 or later (cd_core genPut/genMerge, startup `<mod>/can_types.js` and `can_servings.js`, cans.js) and the pack's `kubejs/data/creativedelight/kubejs` tree: full restart. Group A (superflat). Offline already PASSED: CDT-08, CDT-10, CDT-13, CDT-14, FFH-03.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-CDFW-01 | A | Boot; `grep -n "\[cans\]\|\[food types\]\|\[placeable\]\|\[can servings\]\|\[mortar\]\|genPut\|genMerge" logs/kubejs/startup.log logs/kubejs/server.log \| head -20`; `grep -n "Error occurred while handling event" logs/latest.log \| head` | `[cans] registered N generated cans` (301 on r1130w2, 307 on r1120lr); `[food types] ... in 32 types` (food_catalog.md); `[placeable]` counts; `[can servings] 338 cans` (= the 338 keys of the record `kubejs/generation_scripts/food/can_servings.json`, written by `tools/gen_can_types.py`; 344 until the golden and gilded cans were removed 2026-11-23, food/types-and-tuning #26; fewer only if a can's mod is absent); `[mortar] 6 of 6 catalog crafts`; no "no ... member scripts loaded" error | a member script did not load: check its `// requires:` mod id and that the jar loader honors `requires`; rerun `tools/test_gen_members.py` |
| SQ-CDFW-02 | A | `/dumptags item`; compare `creativedelight:food_type/*`, `creativedelight:canned_source`, `creativedelight:cans/servings/*` sizes (moved from `creativeengineering:`, ids follow the owning mod) with `python3 tools/test_gen_members.py` (46 tags, 2724 entries) | same members as before the change (sizes equal to the last dump less items of absent mods) | genMerge lost a part: compare the merged data with the JSON records |
| SQ-CDFW-03 | A | `/dumptags item` placeable tags; hover a Farmer's Delight pie and a Vinery wine bottle | `#creativedelight:placeable` (was `creativeengineering:`), `/sneak`, `_on_plate`, `_on_small_plate`, `_on_coaster` as before; tooltip lines shown | placeable member scripts or reader |
| SQ-CDFW-04 | A | Recipe lookup: `creativedelight:shapeless/*` mortar crafts (create_wheat, create_sugar_cane, farmersdelight rice x2, cocoa powder, garlic clove); craft one canned food and one Canned Goods can, check the Servings line | 6 mortar crafts; cans craft, servings bar and tooltip as before | canning.js / can_tags.js reader |
| SQ-CDFW-05 | A | Recipe lookup for outputs Baked Durian, Baked Pear, Dried Persimmon | exactly one furnace, one smoker and one campfire recipe each, all `creativedelight:`, 0.35 xp, 200 / 100 / 600 ticks; no `fruitsdelight:*_smoking` / `*_campfire` left | the family removal does not match a tag input: add id removals or fix `_cook`'s filter |
| SQ-CDFW-06 | A | Same lookup for Grilled Ghast, Cooked Rotten Ham, Fried Turtle Egg, Cooked Arthropod, Cooked Duck Fillet, Cooked Perch / Pike Slice, Roasted Acorn, Farmer's Delight Fried Egg | ghast, ham, arthropod, duck, perch, pike, acorn: smelting, smoking and campfire (three each); Fried Turtle Egg and Fried Egg: smoking and campfire only (no furnace recipe by design, food.md 3.7), all `creativedelight:`, 0.35 xp, 200 / 100 / 600; no `hostiledelight:cghast_*`, `cookrothamrecp*`, `fteggrecp*`, `miners_delight:cooked_arthropod`, `abnormals_delight:upgrade_aquatic/cooked_*_slice*` | family removal missed a mod recipe |
| SQ-CDFW-07 | A | Cutting board with a knife: raw catfish, salmon, cod; `#forge:raw_duck` item | catfish 6 slices + bone meal; salmon / cod 6 + bone meal; Untitled Duck raw duck 2 fillets; a duck fillet has no cutting recipe (no fillet -> fillet loop, plan_scratch_bugfix_1103 2.1); no `alexsdelight:cutting/raw_catfish_slice`, `farmersdelight:cutting/salmon`, `/cod` | `_board` removal |
| SQ-CDFW-08 | A | Craft a Golden Apple from 8 rose gold ingots + apple, and a Golden Carrot; recipe lookup `creativedelight:shaped/golden_apple`, `golden_carrot`, `createmixing/golden_*_gilding`, `iearcfurnace/golden_*_arc_gilding`, `createsequencedassembly/enchanted_golden_apple_sequenced_assembly` | both craft; no `minecraft:golden_apple` / `minecraft:golden_carrot` shaped recipe; mixer 6, arc 5, assembly 4 loops | goldenGild / goldenEnchant |
| SQ-CDFW-09 | A | Recipe lookup: Farmer's assemblies (`barbecue_stick_`, `grilled_salmon_`, `bacon_and_eggs_`, `salmon_roll_`, `cod_roll_`, `kelp_roll_`, `rice_roll_medley_block_`, `roasted_mutton_chops_`, `shepherds_pie_block_`, `stuffed_potato_`, `steak_and_potatoes_`, `mutton_wrap_`, `fruit_salad_sequenced_assembly`); heatless `*_cooked_manual_only` of Farmer's, Fruits, Alex's, Abnormals, Delightful | all present with the old steps and loops (rolls make 3, fruit salad 2); heatless rows unchanged; `logs/kubejs/server.log` no "incomplete(... not registered" | incKey picked the wrong transition item key |

**Verdict history** (archived 2026-12-01):

- SQ-CDFW-01: PASS r1130w2 (2026-12-01); PASS r1130w2r2 (2026-11-30); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121b (2026-11-21)
- SQ-CDFW-02: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-CDFW-03: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-CDFW-04: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-CDFW-05: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-CDFW-06: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121b (2026-11-21); BATCH-FAULT r1120lr (2026-11-20)
- SQ-CDFW-07: PASS r1130w2 (2026-12-01); PASS r1126qr (2026-11-26); LOOK r1126q (2026-11-26); LOOK r1126 (2026-11-26); LOOK r1120lr (2026-11-20)
- SQ-CDFW-08: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-CDFW-09: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
<!-- generated:status_index end rows_CDFW_1 -->

<!-- generated:status_index begin rows_CDJ4_1 sha1=93e978d6239c -->
## SQ-CDJ4 Creative Delight carve: kitchen and food Java, members, 2026-11-01 ([creative_delight.md](../creative_delight.md) 34, TODO `creativesplit/cdcb #7`)

Driver prep (`@@prep`, applied before each boot): `A: spawn-animals=true`

Run 2026-11-01 (rcs234, [scratch_run_2026-11-01.md](scratch_run_2026-11-01.md) 7): -01 crashed the server first (`MobCobPipeSlotMixin` on the wrong class), -05 / -06 FAILED (`NCH.cfg` returned undefined for moved sections); both fixed, then -01 to -07 PASS (-07 server half); -08 PARTIAL (nest id is `incubation_additions:emu_nest`; a baby squid needs `spawn-animals=true`). Client rows open.

Run after SQ-CS2, SQ-CMP and SQ-CBJ4 pass, in the same boot as SQ-CDS. Jars: `creativeengineering-1.1.07.jar`,
`creativedelight-1.0.0.jar` (nests Baby Mobs and Incubation Additions; CD requires `[1.1.07,)`), Compat, Calendar, CB;
no standalone `babyMobs-*` / `incubationAdditions-*` in the scratch `mods/`. Scratch copy: put the old sections back in
the scratch `creativeengineering-common.toml` with one edited value (`[canning] emptyCanChance = 0.5`, `[perf]
troughMissCooldownTicks = 300`) and delete them from the scratch `creativedelight-common.toml`, so the merge path runs.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-CDJ4-01 | A | `grep -E "creativedelight.mixins.json\|Mixin apply.*creativedelight\|\[creativedelight\]" logs/latest.log`; `grep -c "from creativedelight.mixins.json" logs/debug.log` | No mixin apply error; the 22 moved common mixins apply on a server (compartments `minecraft`, `quark`, `alexsmobs`, `immersive_weathering`, `farmersdelight`, `canned_goods`, `the_dirty_stuff`, `salt` with their mods loaded); none from `creativeengineering.mixins.json` for these names | A compartment name is not the mod id, or Creative Common still lists a moved mixin |
| SQ-CDJ4-02 | A | Same boot: `grep "\[swaps\] config sections" logs/latest.log`; read `config/creativedelight-common.toml`; restart, `grep "still has entries that moved" logs/latest.log` | Merge line names the six sections and `perf`; CD file has `emptyCanChance = 0.5` and `[perf]` with only `troughMissCooldownTicks = 300`; CE file has none of them after the boot; second boot no WARN | `mergeSections` ran after config load, or Forge kept the other `[perf]` keys |
| SQ-CDJ4-03 | A | Same boot: `grep "\[creativedelight\] members" logs/latest.log`; `grep -E "babymobs\|incubation_additions" logs/latest.log \| head` | Member list ends with `babymobs, incubation_additions`; no "is loaded from ... not from the Creative Delight jar" ERROR | A standalone jar left in `mods/`, or the bundle missed a member |
| SQ-CDJ4-04 | A | Same boot: `/give @p creativeengineering:oven`, place it over a lit campfire, `/data get block ~ ~ ~` | Block and block entity exist (`creativeengineering:oven`); no missing registry lines for `oven`, `powdered_sugar_block`, `placed_*` | `OvenRegistry` / `PowderedSugarRegistry` / `DisplayDelightDishes` not registered from CD |
| SQ-CDJ4-05 | A | Same boot: `grep -E "NCH.cfg\] (no .*COOKING\|no .*CROP_DROPS\|creativedelight:)" logs/kubejs/server.log \| head`; `grep "creativedelight config class" logs/kubejs/server.log` | No "no COOKING section" / "no CROP_DROPS section" warning; overridden values name `creativedelight:` | `cd_core.js` did not register CDConfig, or ran after the first `cfg` call |
| SQ-CDJ4-06 | A | Same boot: `/reload`, `grep -iE "soil_yield\|crop_drops" logs/kubejs/server.log \| head` | Soil yield and bell pepper tables built as before, no "no switch in CDConfig" warnings | `soil_yield.js` still loading CEConfig |
| SQ-CDJ4-07 | A | Same boot: `/give @p solapplepie:lunchbag`, `/give @p minecraft:smithing_table`; check the recipe list for `creativeengineering:lunchbox_*` (`/recipe give @p *` then search the log or JEI dump) | Lunchbox serializers present (`LunchboxRecipes` registered from CD when Spice of Life is loaded) | Lunchbox registration guard or class path wrong |
| SQ-CDJ4-08 | A | Same boot: `/give @p incubation_additions:emu_nest` (the baby squid half is SQ-CDJ4-08b) | nest item exists (Incubation Additions content, now CD compartments) | Member not nested or its mixin config missing in the nested jar |
| SQ-CDJ4-08b | A | Scratch server with `spawn-animals=true` (prep_srv.sh `spawn-animals=true`): `/summon minecraft:squid ~ ~ ~ {Age:-24000,PersistenceRequired:1b}` in water, `/data get entity @e[type=squid,limit=1,sort=nearest] Age` | Age stays negative (Baby Mobs, nested in the Creative Worldgen jar); with `spawn-animals=false` vanilla discards the squid on its next tick | Baby Mobs member not nested |

In game (client): CDJ4-C1 bake one oven recipe with a bowl ingredient, WTHIT shows "Holding: 1 Bowl" on the oven, a
cooking pot and a kettle (Common reads through RemainderView); CDJ4-C2 upgrade a lunchbox to Netherite, dye it, read
"Slots"; CDJ4-C3 season a food (tooltip line), open a can ("Servings" line), JEI Seasoning, Canning, Using Cans, Feast
Plating and Baking pages; CDJ4-C4 Quark hoe 3x3 on wheat and an animal near a feeding trough; CDJ4-C5 seagulls ignore a
lunchbox, a dyed canned golem keeps its color, a cob pipe renders on the head.

| SQ-LEM-01 | A | boot; harvest a ripe lemon tree (age 4, lower half), by right-click pick and by breaking, 10 times each; grep `latest.log` for `LemonTreePickYieldMixin` | each pick gives 2 to 5 lemons (rerun after the 2026-11-02 mixin; r1102b gave 1 to 2) and resets the tree to age 2; each break 2 to 5 (more with Fortune); no mixin apply error | `farming/trees #3`, CD `LemonTreePickYieldMixin` (pick), `data/fruitsdelight/loot_tables/blocks/lemon_tree.json` (break) |
| SQ-LEM-02 | A | recipe probe (RecipeManager id dump) or JEI: `creativedelight:farmersdelightcutting/lemon_slice_from_whole` (knife) and `creativedelight:createsaw/lemon_slice_from_whole` (saw) | knife gives 5 Lemon Slices and 1 Lemon Seeds (plan_food_batch_1119.md A6, 2026-11-19; was 8); the saw recipe present; `fruitsdelight:lemon_cutting` and `fruitsdelight:cutting/lemon_slice` absent | `creativedelight/fruit_cuts.js` lemon row (moved from `fruitsdelight/recipes.js`). r1120lr batch fault: the row predated A6 |
| SQ-JSL-01 | A | recipe probe: `farmersdelight:cooking/orange_jelly`, `farmersdelight:cooking/lemon_jelly`, `fruitsdelight:mixing/flowing_orange_jam`, `fruitsdelight:mixing/flowing_lemon_jam` ingredient lists | each whole-fruit slot is `#forge:fruits/orange` or Orange Slice (lemon: `#forge:fruits/lemon` or Lemon Slice); the lemon recipes keep their separate Lemon Slice slot; pot container `vintagedelight:empty_mason_jar`; `creative_delight:farmersdelightcooking/{orange,lemon}_jam_from_slices`, `creative_delight:createmixing/{orange,lemon}_jam_from_slices` and their `sliceanddice:cooking/creative_delight/...` copies absent | `baking/sweets #6`, `dishes/jams #6`, CD `fruitsdelight/recipes.js` Jams take slices |
| SQ-JSL-02 | A | Cooking Pot (heated, Empty Mason Jar in the container slot): 2 Orange Slices + Sugar + Lemon Slice; then 3 Lemon Slices + Sugar | Orange Jam, then Lemon Jam, each in the mason jar | same |

**Verdict history** (archived 2026-12-01):

- SQ-CDJ4-01: PASS r1130w2 (2026-12-01); PASS r1124fx (2026-11-24); FAIL r1101 (2026-11-01)
- SQ-CDJ4-02: PASS r1101 (2026-11-01)
- SQ-CDJ4-03: PASS r1101 (2026-11-01)
- SQ-CDJ4-04: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1101 (2026-11-01)
- SQ-CDJ4-05: PASS r1130w2 (2026-12-01); PASS r1124fx (2026-11-24); FAIL r1101 (2026-11-01)
- SQ-CDJ4-06: PASS r1130w2 (2026-12-01); PASS r1124fx (2026-11-24); FAIL r1101 (2026-11-01)
- SQ-CDJ4-07: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1101 (2026-11-01)
- SQ-CDJ4-08: PASS r1130w2 (2026-12-01); PASS r1126q2a (2026-11-27); BATCH-FAULT r1124fxr (2026-11-24); BATCH-FAULT r1124fx (2026-11-24); PARTIAL r1101 (2026-11-01)
- SQ-CDJ4-08b: PASS r1130w2 (2026-12-01); PASS r1124fx (2026-11-24); FAIL r1123cd (2026-11-23); FAIL r1123 (2026-11-23); PASS r1121b (2026-11-21)
- SQ-LEM-01: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1120lr (2026-11-20); PASS r1120 (2026-11-20)
- SQ-LEM-02: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121b (2026-11-21); BATCH-FAULT r1120lr (2026-11-20)
- SQ-JSL-01: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121b (2026-11-21); BATCH-FAULT r1120lr (2026-11-20)
- SQ-JSL-02: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121br (2026-11-21); BATCH-FAULT r1121b (2026-11-21)
<!-- generated:status_index end rows_CDJ4_1 -->

<!-- generated:status_index begin rows_CSI_1 sha1=72d642fb6bd0 -->
## SQ-CSI Curios slots by IMC, 2026-11-01 ([curios_slots.md](../curios_slots.md) 0)

Needs the Creative Common jar with `compat/CuriosSlots` (built 2026-11-01). The slots were datapack JSON in the 1.20 format, which
Curios 5.1.6.4 ignores. Group A.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-CSI-01 | A | Boot; join a bot or player; `/curios list` | `hands`, `face`, `feet` listed alongside head, back, etc.; no IMC error naming creativeengineering in `logs/latest.log` | listener not added (`CreativeEquipment` curios branch, `compat/CuriosSlots`) or jar stale |
| SQ-CSI-02 | A | `/curios list <bot>` on a bot that joined an existing world | the bot has 1 slot each of hands, face, feet | existing saves not getting new IMC slots (then note in curios_slots.md) |

**Verdict history** (archived 2026-12-01):

- SQ-CSI-01: PASS r1130w2 (2026-12-01); PASS r1121b (2026-11-21); BATCH-FAULT r1120lr (2026-11-20); BATCH-FAULT r1120 (2026-11-20)
- SQ-CSI-02: PASS r1130w2 (2026-12-01); PASS r1121b (2026-11-21); BATCH-FAULT r1120lr (2026-11-20); BATCH-FAULT r1120 (2026-11-20)
<!-- generated:status_index end rows_CSI_1 -->

<!-- generated:status_index begin rows_EX_1 sha1=daeab5d17617 -->
## SQ-EX Exposure Extras camera bag ids through Common's swap list, 2026-11-17 ([exposure.md](../exposure.md) 8, design_rules V-06; TODO `conventions #23`)

The hand `MissingMappingsEvent` in `ExposureExtras` is gone: `creativeengineering:<tier>_camera_bag` (before Creative Common 1.0.3) and `exposure_extras:*` are `replaces` entries in `data/exposureextras/swaps/owner_namespace.json`. Runs in boot 2 of SQ-RFX-25 (rows/RFX.qb section 6); the NBT alias half is SQ-RFX-27.
| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-EX-01 | A (no old save) | `> setblock 30 -61 0 chest{Items:[...]}` with `creativeengineering:iron_camera_bag` and `exposure_extras:leather_camera_bag` (each with a `CameraBag` tag); `> data get block 30 -61 0 Items`; `> give @p exposureextras:leather_camera_bag` | the chest holds `exposureextras:iron_camera_bag` and `exposureextras:leather_camera_bag` with their `CameraBag` tags; the give works; no `[exposureextras]` remap line; no missing-registry warning for any `camera_bag` | the bag gone: the `creativeengineering:` / `exposure_extras:` entries are missing from Exposure's swap list (Creative Common reads `data/exposureextras/swaps/`) |

**Verdict history** (archived 2026-12-01):

- SQ-EX-01: PASS r1130w2 (2026-12-01); PASS r1121b (2026-11-21); BATCH-FAULT r1120nv (2026-11-21)
<!-- generated:status_index end rows_EX_1 -->

<!-- generated:status_index begin rows_FDI_1 sha1=fc5663f4ac0c -->
## SQ-FDI Food Dictionary and Diet Tracker, 2026-11-10 ([food_dictionary.md](../food_dictionary.md); TODO `food/types-and-tuning #16`)

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-FDI-01 | A | After the jar is in `mods/`: boot; `grep -n "solcarrot\|Failed to parse" logs/latest.log`; `/give @s solcarrot:food_book` | mod loads, no parse errors; item named Food Dictionary | check `defaultconfigs/solcarrot-server.toml` parses (milestones list) |
| SQ-FDI-02 | A | Eat 20 different foods, `/attribute @s minecraft:generic.max_health get` | 20.0 (no Carrot hearts) | `heartsPerMilestone` not read from the world's serverconfig copy: edit `saves/<world>/serverconfig/solcarrot-server.toml` |
| SQ-FDI-03 | A | Creative Delight jar of 2026-11-10 23:24 and the Carrot jar installed. Survival: bite a placed Farmer's Delight pie, a vanilla cake, a vanilla candle cake and a Creative Delight cake; open the Food Dictionary (FDI-06). Also cut a pie with a knife (FDI-07) | each slice item (vanilla cake: Cake Slice) moves to Already Tasted; Diet Tracker records each once (vanilla cake not twice); the knife cut unlocks nothing until the slice is eaten | `PlacedFoodSol$CarrotBridge` missing from the jar (stale jar) or `isLoaded("solcarrot")` false |
| SQ-FDI-04 | A | Eat food from each lunchbox tier (lunchbag, lunchbox, golden, netherite), check both books (FDI-09) | food tasted, lunchbox not; Diet Tracker queue gets one entry per bite | add a lunchbox Finish handler calling the `PlacedFoodSol` bridges (food_dictionary.md P3 fallback) |
| SQ-FDI-05 | A | Blacklist is set in `defaultconfigs/` (new worlds) and the three worlds' Apple Pie copies; check `saves/<world>/serverconfig/solcarrot-server.toml` has it too. Put each food kind into a lunchbox; open both books; hover a lunchbox (FDI-08, FDI-10) | no lunchbox listed in the Food Dictionary; lunchbox still accepts foods; lunchbox tooltip says it does not contribute to food diversity | blacklist hits the container slots: drop it and filter the book list instead |

**Verdict history** (archived 2026-12-01):

- SQ-FDI-01: PASS r1130w2 (2026-12-01); PASS r1126q2a (2026-11-27); BATCH-FAULT r1123cd (2026-11-23); BATCH-FAULT r1123 (2026-11-23); PASS r1120nv (2026-11-21)
- SQ-FDI-02: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1114 (2026-11-14)
- SQ-FDI-03: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1115 (2026-11-15); FAIL r1114 (2026-11-14)
- SQ-FDI-04: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1115 (2026-11-15)
- SQ-FDI-05: PASS r1130w2 (2026-12-01); PASS r1123cd (2026-11-23); PASS r1123 (2026-11-23); PASS r1121b (2026-11-21); BATCH-FAULT r1120nv (2026-11-21)
<!-- generated:status_index end rows_FDI_1 -->

<!-- generated:status_index begin rows_GSH_1 sha1=7b10c04165a0 -->
## SQ-GSH Every glass block and pane breaks into shards, 2026-11-21 ([glass_shards.md](../glass_shards.md) 7, GSH-01 to GSH-07; [plan_wood_bucket_batch_1121.md](../plan_wood_bucket_batch_1121.md) R3, R19, D1; TODO `gameplay/misc #22`)

Targets the Creative Compat jar (moved from Common 2026-11-24) (global loot modifier `creativecompat:glass_shards`, read by Creative Loot's GlmMerge) with Quark's Glass Shard module on. `/cdevtest loot X Y Z [tool=ITEM] rolls=20` runs the block's own table (and the loot modifiers) 20 times and sums the drops, so 1 to 3 shards per break reads 20 to 60, 1 to 2 reads 20 to 40, Quark's 2 to 4 reads 40 to 80. Tinted glass gives the dirty shard (R19). Group A, area x 5344 to 5359, z 5200 to 5215.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-GSH-01 | A | boot; grep latest.log for `[GlmMerge]` | the `[GlmMerge] N entries (lists: ..., fragments: ...)` line is there with no `could not read`; no `skipped:` line names `creativecompat:glass_shards` | `data/creativecompat/glm_entries.json` (the fragment) or the definition `loot_modifiers/glass_shards.json`; the codec registration in `CreativeCompat.java` (`GLOBAL_LOOT_MODIFIER_SERIALIZERS`) |
| SQ-GSH-02 | A | `createframed:red_stained_framed_glass_pane`; `/cdevtest loot` no tool, rolls 20 | red shards 20 to 40 in total; the pane itself not dropped | color read: `#forge:glass_panes/red` or the color word in the id (`GlassShardsModifier`); the pane missing from `#forge:glass_panes` |
| SQ-GSH-03 | A | `create:framed_glass`, `botania:mana_glass`; `/cdevtest loot` each, rolls 20 | clear shards 20 to 60 each, unless that block's own table already drops the block (then the block and no shards: writeup 2 rule 3, note which) | `#forge:glass` membership of the block or its item; clear-shard fallback |
| SQ-GSH-04 | A | `minecraft:blue_stained_glass_pane`, `minecraft:glass_pane`; `/cdevtest loot` each, rolls 20 | blue shards 20 to 40; clear shards 20 to 40 | vanilla panes are in `#forge:glass_panes` and have empty tables without Silk Touch; the modifier's pane count `pane_min` / `pane_max` |
| SQ-GSH-05 | A | `minecraft:glass`, `minecraft:red_stained_glass`; `/cdevtest loot` each, rolls 20 | clear shards 40 to 80 and red shards 40 to 80, each the only drop (one id per line) | rule 3 of the writeup (drops already holding a `#quark:shards` item are left); a doubled stack means the shard check missed Quark's items |
| SQ-GSH-06 | A | `/cdevtest loot` with a Silk Touch diamond pickaxe, rolls 20, on the blocks of SQ-GSH-02 to -05 and tinted glass | each line is the block itself 20 times and no `_shard` | Silk Touch check in `GlassShardsModifier` (match tool predicate); a self-drop removed for tinted glass under Silk Touch |
| SQ-GSH-07 | A | `minecraft:tinted_glass`, `createframed:tinted_framed_glass_pane`; `/cdevtest loot` no tool, rolls 20 | tinted glass: dirty shards 20 to 60, no tinted glass; tinted pane: dirty shards 20 to 40, no pane | tinted exception (R19: `#forge:glass/tinted`, `#forge:glass_panes/tinted` or `tinted` in the id) in `GlassShardsModifier`; Quark's dirty shard id `quark:dirty_shard` |

**Verdict history** (archived 2026-12-01):

- SQ-GSH-01: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-02: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-03: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-04: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-05: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-06: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
- SQ-GSH-07: PASS r1130w2 (2026-12-01); PASS r1124nw (2026-11-24)
<!-- generated:status_index end rows_GSH_1 -->

<!-- generated:status_index begin rows_PL_2 sha1=35cfe296ab69 -->
## CQ-PL Pies show the Placeable line once, 2026-11-30 ([placeable_food.md](../placeable_food.md) 3, 7 PL-11, TODO `placeable-food #5`)

Delightful added its own "Placeable" line to every Farmer's Delight pie after the pack's line, so pies read "Placeable" twice (judge finding, r1130pub CQ-TT-07). Needs the Creative Delight jar of 2026-11-30 or later.
| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| CQ-PL-03 | client | Served client (`qrun.py client`); read the Apple Pie, Chocolate Pie, Sweet Berry Pie and Pumpkin Pie tooltips; `latest.log` has no mixin error for PieTooltipPlaceableMixin | each has exactly one "Placeable" line, line 1 (no other line above it); Pumpkin Pie also has "Placeable on plate" and "Placeable on a coaster" once each | Creative Delight jar older than the mixin, or Delightful renamed `PieEvents.onPieTooltip` (mixin not applied: two "Placeable" lines again) |

**Verdict history** (archived 2026-12-01):

- CQ-PL-03: PASS r1130pub (2026-11-30); PASS r1130 (2026-11-30)
<!-- generated:status_index end rows_PL_2 -->

<!-- generated:status_index begin rows_PROC_1 sha1=e3656e3b0916 -->
## SQ-PROC Build stamps boot line, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P1.2; TODO `tooling/process #2`)

Needs a Creative Common jar built after 2026-11-16 21:30 (BuildStamps); any scratch run with it covers the row.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-PROC-01 | A | Boot the scratch server; `grep "\[creativecommon\] builds:" logs/latest.log`; `python3 tools/jarstamp.py <srv>/mods` | one boot line listing every own jar with its stamp (no third-party jar among them: zero mismatches reported); each stamp equals the `jarstamp.py` stamp of the jar in `srv/mods`, and for jars installed from `mods/`, the last `jar_archive/installed.csv` row of that jar | `creativecommon.util.BuildStamps` (ModList mod files, `findResource("META-INF","ce-build.json")`); no line at all: Common jar older than the stamp build |

**Verdict history** (archived 2026-12-01):

- SQ-PROC-01: PASS r1128q (2026-11-29); HARNESS r1126q2a (2026-11-27)
<!-- generated:status_index end rows_PROC_1 -->

<!-- generated:status_index begin rows_RE_1 sha1=70b76102ce33 -->
## SQ-RE engineering findings F4, F5, F9, 2026-11-16 ([plan_small_fixes_1116.md](../plan_small_fixes_1116.md) P7; [recipes_engineering.md](../recipes_engineering.md) RE-31 to RE-33; TODO `recipes/engineering #3`)

Targets the instance's `kubejs/data/creativeengineering/kubejs/engineering/` scripts as of 2026-11-16 (`/reload` is enough). Group A, recipe manager only.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-RE-31 | A | `/cdevtest makes minecraft:diamond`; `/cdevtest bytype pneumaticcraft:pressure_chamber max=400` | a `pneumaticcraft:pressure_chamber` recipe makes `minecraft:diamond*1` from 8 coal blocks (the ingredient shows `minecraft:coal_block`; the count is in `part=fields` or the JSON); the shard recipe from 4 is unchanged | `crystal.js` `Item.of(i.coal_block, 8)` |
| SQ-RE-32 | A | `/cdevtest rdetail cinder_redstone_filling`; `/cdevtest rdetail cinder_glowstone_filling`; `/cdevtest rdetail cinder_gunpowder_filling` | three `create:filling` recipes, each one cinder flour -> 1 `minecraft:redstone` / `minecraft:glowstone_dust` / `minecraft:gunpowder`; the fluid (the potion) 25 mB as the other seven singles | `dust.js` createFilling calls |
| SQ-RE-33 | A | `/cdevtest rdetail thunder_detector` | the sequenced assembly's filling step fluid NBT has `Bottle:"REGULAR"` and `Potion:"minecraft:mundane"`; in game a splash mundane potion fluid does not advance it (RE-33) | `redstone.js` filling NBT |
| SQ-RE-34 | A | `/cdevtest rdetail` on each of the 9 recipes Create warns about at load (`more item inputs (N) than supported (9)`): ash to tuff compacting, deepslate bulk heated and superheated, andesite generation heated and superheated, basalt generation heated and superheated, sand vibrating to shells; then a client check that one heated mixing of each kind runs in a basin | every id is listed with its ingredients (16, 32, 10, 11 entries; 6 vibrating outputs); in a basin the recipe runs and gives its output | a recipe not loaded (rdetail n=0); in game the basin never starts: split the recipe into stacks of 9 or fewer inputs |

**Verdict history** (archived 2026-12-01):

- SQ-RE-31: PASS r1130w2 (2026-12-01); PASS r1121br (2026-11-21); BATCH-FAULT r1121b (2026-11-21); BATCH-FAULT r1120nv (2026-11-21)
- SQ-RE-32: PASS r1130w2 (2026-12-01); PASS r1120nv (2026-11-21)
- SQ-RE-33: PASS r1130w2 (2026-12-01); PASS r1120nv (2026-11-21)
- SQ-RE-34: PASS r1130w2 (2026-12-01); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_RE_1 -->

<!-- generated:status_index begin rows_RFX_6 sha1=d935344484d6 -->
## SQ-RFX Rules fixes P4 on an old-id save: More Mooblooms, Baby Mobs and Exposure Extras ids, 2026-11-17 ([plan_rules_fixes.md](../plan_rules_fixes.md) 14 and 12 V-06; TODO `conventions #30`, `conventions #23`)

Mod ids `more_mooblooms` -> `moremooblooms` and `baby_mobs` -> `babymobs` (Worldgen members). Saves: `data/moremooblooms/swaps/owner_namespace.json` (namespace move plus aliases for the entity type and the spawn egg), saved `Variant` ids read through `MoobloomVariants.legacy`, member config files carried by Worldgen's `ConfigRename.carryOver`. Exposure Extras: the `creativeengineering:<tier>_camera_bag` ids are `replaces` entries now (the hand `MissingMappingsEvent` is gone). One old-id world: boot 1 writes it with the pre-rename Worldgen jar `jar_archive/p4_oldid/creativeworldgen-1.0.0.jar` (commit 5d1ed0a1; every other jar the installed one), boot 2 loads it after `tools/scratch_query/oldsave_swap.sh OUT` (the 2026-11-17 builds). The world must be fresh: a world opened once with the new jars and no swap list loses the old ids from level.dat ([forge-missing-mappings-staging](../agent_notes/forge-missing-mappings-staging.md)). SQ-BM-03 and SQ-EX-01 run in the same two boots.
| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-RFX-25 | A (old save, two boots) | Boot 1: `NOSWAP=1` prep, replace `OUT/srv/mods/creativeworldgen-1.0.0.jar` with `jar_archive/p4_oldid/creativeworldgen-1.0.0.jar`, new superflat world; set `squidBabyChance = 0.75` in `config/baby_mobs-common.toml` and `regrowChance = 0.6` in `config/more_mooblooms-common.toml` (stop, edit, start); `> summon more_mooblooms:moobloom 0 -60 4 {NoAI:1b,Variant:"more_mooblooms:sunbloom",Tags:["p4a"]}`, the same with `more_mooblooms:rosebloom` at 0 -60 6 and an `Age:-24000` calf of `more_mooblooms:lilybloom` at 0 -60 8; `> setblock 0 -61 10 chest{Items:[{Slot:0b,id:"more_mooblooms:moobloom_spawn_egg",Count:3b,tag:{EntityTag:{Variant:"more_mooblooms:peonybloom"}}}]}`; `> summon squid 0 -59 12 {Age:-24000,NoAI:1b}` in a water pool; `> save-all`; stop. Run `oldsave_swap.sh OUT`; boot 2 on the SAME world; grep latest.log | boot 2 log: `[swaps] ... namespace move(s)` counts the list, `[swaps] minecraft:entity_type: 1 id(s) remapped` and the same for `minecraft:item`; `[swaps] config more_mooblooms-common.toml carried over to moremooblooms-common.toml` and the `baby_mobs` one; no `Identifier .* is missing` / missing registry entry naming `more_mooblooms` or `baby_mobs`; `config/` holds `moremooblooms-common.toml` (`regrowChance = 0.6`) and `babymobs-common.toml` (`squidBabyChance = 0.75`), the old files gone | ids missing: the swap list is not in the moreMooblooms member jar (`data/moremooblooms/swaps/`) or the world was opened once without it; a config at defaults: `CreativeWorldgen` did not call `carryOver` before Forge read the COMMON configs |
| SQ-RFX-26 | A (old save, boot 2 of SQ-RFX-25) | `/cdevtest entities 0 -60 6 8 type=moremooblooms:moobloom`; `> data get entity @e[type=moremooblooms:moobloom,tag=p4a,limit=1,sort=nearest] Variant` for each; `> data get block 0 -61 10 Items`; take one egg and use it on the ground at 4 -60 4; `> data get entity @e[type=moremooblooms:moobloom,limit=1,sort=nearest,x=4,y=-60,z=4] Variant` | three mooblooms load as `moremooblooms:moobloom` with `Variant: "moremooblooms:sunbloom"`, `"moremooblooms:rosebloom"`, `"moremooblooms:lilybloom"` (the calf still a calf), no `unknown variant` WARN; the chest holds 3 `moremooblooms:moobloom_spawn_egg`; the egg spawns a peonybloom | a moobloom gone: the entity type was not remapped (SQ-RFX-25); a plain `moremooblooms:moobloom` variant with an `unknown variant` WARN: `MoobloomVariants.legacy` not applied in `Moobloom.readAdditionalSaveData`; an egg giving a random variant: `MoobloomSpawnEggItem.variantOf` |
| SQ-RFX-27 | A | Fresh world, new jars: `> setblock 20 -61 0 chest{Items:[{Slot:0b,id:"more_mooblooms:moobloom_spawn_egg",Count:1b},{Slot:1b,id:"creativeengineering:leather_camera_bag",Count:1b},{Slot:2b,id:"creativeengineering:iron_camera_bag",Count:1b},{Slot:3b,id:"creativeengineering:netherite_camera_bag",Count:1b},{Slot:4b,id:"exposure_extras:camera_bag",Count:1b}]}`; `> data get block 20 -61 0 Items`; `> setblock 22 -61 0 spawner{SpawnData:{entity:{id:"more_mooblooms:moobloom"}}}`; `> data get block 22 -61 0 SpawnData` | the chest lists `moremooblooms:moobloom_spawn_egg`, `exposureextras:leather_camera_bag`, `exposureextras:iron_camera_bag`, `exposureextras:netherite_camera_bag`, and in slot 4 a second `exposureextras:leather_camera_bag` from the old plain `exposure_extras:camera_bag` (owner R2 2026-11-21) (5 stacks, none `minecraft:air`); the spawner keeps a moobloom; boot log: `[swaps] N permanent alias(es) in the active registries` (N counts these 6 ids among the rest) | slot 4 gone or `[swaps] unresolved exposure_extras:camera_bag` in the log: its `replaces` entry under leather_camera_bag; a camera bag gone: the `creativeengineering:` ids are not `replaces` entries in Exposure's `owner_namespace.json` (V-06); the egg gone: the moremooblooms `replaces` entry |

**Verdict history** (archived 2026-12-01):

- SQ-RFX-25: none
- SQ-RFX-26: none
- SQ-RFX-27: PASS r1130w2 (2026-12-01); PASS r1124fx (2026-11-24); PASS r1121b (2026-11-21); FAIL r1120nv (2026-11-21)
<!-- generated:status_index end rows_RFX_6 -->

<!-- generated:status_index begin rows_SMK_4 sha1=80954228dd1c -->
## SQ-SMK Creative Magic smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Creative Magic boots with its mixins and script, carries its recipes, and Flint and Terrasteel lights Dark Fire.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-12 | A | Boot; grep `logs/latest.log` for `[creativemagic]` and `[jar-startup] creativemagic`; count `from creativemagic.mixins.json` in `logs/debug.log` | `[creativemagic] loaded (config/creativemagic-common.toml)`; `core finished`; `N of N files loaded from its jar`; jar found; at least one mixin applied; no ERROR line or mixin failure naming `creativemagic` | Jar missing, a mixin target renamed (Botania, PneumaticCraft, Immersive Portals, Sophisticated) |
| SQ-SMK-13 | A | `/cdevtest reg item ^creativemagic: max=1`; `/cdevtest reg block ^creativemagic:dark_fire$`; `/cdevtest recipes creativemagic: max=1`; `/cdevtest makes creativemagic:flint_and_terrasteel` | at least one item; the Dark Fire block (`n=1`); 7 or more `creativemagic` recipes (9 on 2026-11-15); a recipe makes Flint and Terrasteel | `CreativeMagic` registries not run, server scripts not in the jar (`data/creativemagic/kubejs/`) |
| SQ-SMK-14 | A | `forceload add 9000 9000 9100 9100`; `setblock 9018 -61 9010 minecraft:stone`; `/cdevtest use 9018 -61 9010 held=creativemagic:flint_and_terrasteel face=up`; `/cdevtest state 9018 -60 9010` | the use succeeds; the block above the stone is `creativemagic:dark_fire` | `FlintAndTerraSteelItem.useOn` not reached, Dark Fire removed at once (`canSurvive`) |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-12: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-13: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-14: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_4 -->

<!-- generated:status_index begin rows_SMK_7 sha1=ba1516820a76 -->
## SQ-SMK Creative Calendar smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Creative Calendar boots with time, seasons and crop seasons, `/ccaltime` answers, and the season biome tags are filled.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-21 | A | Boot; grep `logs/latest.log` for `[creativecalendar]`; count `from creativecalendar.mixins.json` in `logs/debug.log` | `[creativecalendar] time, seasons and crop seasons loaded`; `N of N files loaded from its jar`; `server scripts ready, features on: seasons, crop_seasons, time`; jar found; at least one mixin applied; no ERROR line or mixin failure naming `creativecalendar` | Jar missing, a feature switched off by a config migration, a mixin target renamed (Serene Seasons, Better Days) |
| SQ-SMK-22 | A | `/ccaltime` | prints `Preset:` and the world day line (`... day + ... night = ...`); no unknown command | `TimeCommand` not registered, `[time]` switched off (`[time] is off` line) |
| SQ-SMK-23 | A | `/cdevtest tag biome creativecalendar:seasons/arid`; `/cdevtest tag biome creativecalendar:seasons/frozen` | the arid tag holds `minecraft:desert`; the frozen tag is not empty | `SeasonTypes` tag data missing from the jar or the pack |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-21: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-22: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-23: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_7 -->

<!-- generated:status_index begin rows_SMK_11 sha1=1cb741a3fcd8 -->
## SQ-SMK Creative Brewing smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Creative Brewing boots with Vinery and Brewin' from its own jar, brews its potions, carries its recipes, and the keg, wines and potion buckets work.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-37 | A | Boot; grep `logs/latest.log` for `[creativebrewing]` and the fluid brewing lines; count `from creativebrewing.mixins.json`, `from vinery.mixins.json`, `from brewinandchewin.mixins.json` in `logs/debug.log` | `[creativebrewing] members: [vinery, brewinandchewin]`; `N of N files loaded from its jar`; `server scripts ready, members on: vinery, brewinandchewin`; `registered N dragon-breath fluid-brewing recipes`; `Lingerification: registered refinery list generator`; `potion bucket dispense handler installed`; jar found; mixins from all three configs; no ERROR line or mixin failure naming `creativebrewing` | A member not nested or shadowed by a loose jar, a mixin target renamed, a member script throwing |
| SQ-SMK-38 | A | `/cdevtest reg potion ^creativebrewing: max=1`; `/cdevtest potion creativecommon:magic_resistance minecraft:redstone,minecraft:glowstone_dust` | at least one `creativebrewing` potion; redstone brews Magic Resistance into the long potion, glowstone into the strong one | `potions.js` mixes (`CB_POTION_MIXES`) not registered |
| SQ-SMK-39 | A | `/cdevtest recipes creativebrewing: max=1`; `/cdevtest bytype brewinandchewin:fermenting max=1`; `/cdevtest bytype vinery:wine_fermentation max=1` | 2300 or more `creativebrewing` recipes (2840 on 2026-11-15); 20 or more keg recipes (25); 25 or more wine barrel recipes (33) | Server scripts not in the jar (`data/creativebrewing/kubejs/`), a member serializer not registered |
| SQ-SMK-40 | A | `forceload add 9000 9000 9100 9100`; `/cdevtest place 9060 -60 9010 brewinandchewin:keg`; `/cdevtest state`; `/cdevtest food vinery:red_wine`; `/cdevtest food brewinandchewin:beer`; `/cdevtest item creativebrewing:potion_bucket` | the keg places with a `brewinandchewin` block entity; both drinks are food; the potion bucket is registered | Brewin' member not loaded, alcohol food values (`alcohol_drinks.js`) breaking a drink, `potion_buckets.js` not run |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-37: PASS r1126q2a (2026-11-27); PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-38: PASS r1126q2a (2026-11-27); PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-39: PASS r1126q2a (2026-11-27); PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-40: PASS r1126q2a (2026-11-27); PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_11 -->

<!-- generated:status_index begin rows_SMK_12 sha1=017c089e2d0e -->
## SQ-SMK Exposure Backport smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Exposure Backport boots with its five mods and mixins, registers its items and recipes, and the lightroom places with its inventory.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-41 | A | Boot; grep `logs/debug.log` for the jar and `from exposure-common.mixins.json`; grep `logs/latest.log` for the catalog and Polaroid lines | jar found with `{exposure,exposure_expanded,exposure_polaroid,exposure_catalog,exposureextras}`; `Loaded exposure_catalog <version>`; `Exposure Polaroid hook successful.`; at least one mixin applied; no ERROR line or mixin failure naming `exposure` | Jar missing, a member mod id dropped from mods.toml, a mixin target renamed |
| SQ-SMK-42 | A | `/cdevtest reg item ^exposure: max=1`; `/cdevtest makes exposure:camera`; `/cdevtest bytype exposure:film_developing max=1`; `/cdevtest item exposure:camera` | 15 or more items (19 on 2026-11-15); a recipe makes the camera; two film developing recipes; the camera has a stack size of 1 | Backport recipe codecs (`BackportRecipes`) refusing a recipe, a serializer not registered |
| SQ-SMK-43 | A | `forceload add 9000 9000 9100 9100`; `/cdevtest place 9066 -60 9010 exposure:lightroom`; `/cdevtest state`; `/cdevtest inv` | placed with block entity `exposure:lightroom`; an inventory with slots | Block entity type not registered, the lightroom's item handler capability missing |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-41: PASS r1120nv (2026-11-21)
- SQ-SMK-42: PASS r1120nv (2026-11-21)
- SQ-SMK-43: PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_12 -->

<!-- generated:status_index begin rows_SMK_13 sha1=42ae2c464797 -->
## SQ-SMK Backported Power Grid smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)

Driver prep (`@@prep`, applied before each boot): `PGJAR=1`
Backported Power Grid boots with its wire types and components, its registries are filled, `/powergrid` answers, and a battery places.
prep_srv.sh drops the Power Grid jar unless `PGJAR=1` (newest build jar) or `PGJAR=<path>` is set: prepare this section's server with it.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-44 | A | Boot; grep `logs/latest.log` for the Power Grid start line, wire types and component items; count `from powergrid.mixins.json` in `logs/debug.log` | `Power grid starting, prepare to be electrocuted (1.19.2 port, phase N)`; `Loaded N wire types`; `Loaded N component items`; jar found with `{powergrid}`; at least one mixin applied; no mixin, tag or loot error naming `powergrid` | Jar missing from `srv/mods`, wire type or component data not read, a mixin target renamed (Create) |
| SQ-SMK-45 | A | `/cdevtest reg item ^powergrid: max=1`; `/cdevtest reg block ^powergrid: max=1`; `/cdevtest recipes powergrid: max=1`; `/cdevtest makes powergrid:wire_cutter` | 100 or more items (119 on 2026-11-15), 60 or more blocks (71), 90 or more `powergrid` recipes (115); a recipe makes the wire cutter | Registrate entries dropped, the port's recipe data missing |
| SQ-SMK-46 | A | `/powergrid debug problems`; `/powergrid performance get NetSolve` | `Last measurement:` printed; no unknown command; no unexpected error | Command tree not registered on the server |
| SQ-SMK-47 | A | `forceload add 9000 9000 9100 9100`; `/cdevtest place 9072 -60 9010 powergrid:battery`; `/cdevtest state 9072 -60 9010` | placed as `powergrid:battery` with a `powergrid` block entity | Block or block entity not registered, electrical node setup throwing on placement |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-44: PASS r1120nv (2026-11-21)
- SQ-SMK-45: PASS r1120nv (2026-11-21)
- SQ-SMK-46: PASS r1120nv (2026-11-21)
- SQ-SMK-47: PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_13 -->

<!-- generated:status_index begin rows_SMK_14 sha1=33fcd410f861 -->
## SQ-SMK Backported Tempad smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Backported Tempad boots with its translated upstream data, registers its items and recipes, and a metronome places.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-48 | A | Boot; grep `logs/latest.log` for `Tempad upstream data`; grep `logs/debug.log` for the jar | `Tempad upstream data: N files served`; jar found with `{tempad}`; no ERROR line naming `tempad` | Jar missing, the upstream donor jar not found by `UpstreamTranslator` |
| SQ-SMK-49 | A | `/cdevtest reg item ^tempad: max=1`; `/cdevtest makes tempad:tempad`; `/cdevtest bytype tempad:upgrade max=1` | 18 or more items (21 on 2026-11-15); a recipe makes the Tempad; two upgrade recipes | Upstream recipe data not served, upgrade serializer not registered |
| SQ-SMK-50 | A | `forceload add 9000 9000 9100 9100`; `/cdevtest place 9078 -60 9010 tempad:metronome`; `/cdevtest state 9078 -60 9010` | placed and read back as `tempad:metronome` | Block not registered |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-48: PASS r1120nv (2026-11-21)
- SQ-SMK-49: PASS r1120nv (2026-11-21)
- SQ-SMK-50: PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_14 -->

<!-- generated:status_index begin rows_SMK_15 sha1=2bfa6a3e291d -->
## SQ-SMK Storage Delight repack smoke rows, 2026-11-16 ([plan_process_overhaul.md](../plan_process_overhaul.md) P2.2)
Storage Delight (repackedStorage) boots after Farmer's Delight, registers its cabinets and recipes, and a drawer holds items.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-SMK-51 | A | Boot; grep `logs/debug.log` for the jar; grep `logs/latest.log` for errors | jar found with `{storagedelight}`; no dependency error; no ERROR line naming `storagedelight` | Jar missing, the upstream `storagedelight-*.jar` loaded beside it, a replaced registry class broken |
| SQ-SMK-52 | A | `/cdevtest reg item ^storagedelight: max=1`; `/cdevtest recipes storagedelight: max=1`; `/cdevtest makes storagedelight:acacia_drawer`; `/cdevtest reg block ^storagedelight:bamboo_drawer$` | 130 or more items (140 on 2026-11-15); 130 or more recipes (140); a recipe makes the acacia drawer; the added bamboo drawer is registered | The repack's replaced `BlockRegistry` / `ItemRegistry` dropping entries, overlay recipes missing |
| SQ-SMK-53 | A | `forceload add 9000 9000 9100 9100`; `/cdevtest place 9084 -60 9010 storagedelight:acacia_drawer`; apple x3 in slot 0; `/cdevtest inv 9084 -60 9010` | placed with a `storagedelight` block entity; slot 0 holds `minecraft:apple*3` | Block entity type (`EntityTypesRegistry`) not bound to the block, container broken |

**Verdict history** (archived 2026-12-01):

- SQ-SMK-51: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-52: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
- SQ-SMK-53: PASS r1125pub (2026-11-25); PASS r1124w7 (2026-11-25); PASS r1124 (2026-11-24); PASS r1120nv (2026-11-21)
<!-- generated:status_index end rows_SMK_15 -->

<!-- generated:status_index begin rows_VS_1 sha1=89837ff3258a -->
## Vine shearing, 2026-10-31 ([vine_shearing.md](../vine_shearing.md), TODO `potions/enchanting #5`)

Creative Common 1.1.04 build of 2026-10-31 (`VineShearing`, `VineBlockShearMixin`). Group A (superflat). Shearing needs a
player, so the server checks place the sheared state directly; the shears interaction and the look are VS-01 to VS-11
in game. Each growth check: `/gamerule randomTickSpeed 300`, wait 60 s, look, set it back to 3.

| ID | Group | Commands | Pass | If it fails |
|---|---|---|---|---|
| SQ-VS-01 | A | Boot | `Done (`; no mixin error naming `VineBlockShearMixin`; no blockstate/model warning for `floralench:*_vine` or `botania:solid_vine` | Mixin error: SRG names `m_7926_` / `m_213898_`; a model warning means a variant file names every property and needs `fertile` |
| SQ-VS-02 | A | Stone wall 8 high; `/setblock` at the top on its face `floralench:poppy_vine[north=true,fertile=false]` and 6 blocks along `floralench:poppy_vine[north=true]` | Sheared: still one block (`/execute if block ... floralench:poppy_vine[fertile=false]`); unsheared: has grown down or sideways | Sheared one grew: the randomTick cancel is not applied (check the mixin loaded) |
| SQ-VS-03 | A | `/setblock` `minecraft:weeping_vines[age=25]` and `minecraft:weeping_vines[age=0]` under a ceiling 10 up, 6 apart | age 25: still one block; age 0: grown down | Vanilla, not this feature: re-read `GrowingPlantHeadBlock#isRandomlyTicking` |
| SQ-VS-04 | A | `/setblock ~ ~ ~ floralench:poppy_vine` (no properties) | Placed state has `fertile=true` (`/execute if block ... [fertile=true]`) | Default flipped: a vine constructor sets defaults from a state with `fertile=false`; set it in the mixin |

**Verdict history** (archived 2026-12-01):

- SQ-VS-01: PASS r1130w2 (2026-12-01); PASS r1031 (2026-10-31)
- SQ-VS-02: PASS r1130w2 (2026-12-01); PASS r1031 (2026-10-31)
- SQ-VS-03: PASS r1130w2 (2026-12-01); PASS r1031 (2026-10-31)
- SQ-VS-04: PASS r1130w2 (2026-12-01); PASS r1031 (2026-10-31)
<!-- generated:status_index end rows_VS_1 -->
