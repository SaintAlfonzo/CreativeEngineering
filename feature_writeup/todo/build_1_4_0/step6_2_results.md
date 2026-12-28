<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 2 results: Steady, coke oven, gear upgrades, leaf piles, webs, worldgen (2026-12-28)

Built, not installed, nothing run in game. Rulings and brief: [plan](../../plan_1.4.0_build.md),
[step6_brief.md](step6_brief.md). File list: [step6_2_files.csv](step6_2_files.csv).
Short paths: CC, CA, CE, CW = `development/creativeCommon`, `creativeAtmosphere`, `creativeEngineering`, `creativeWorldgen`.

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| B59, `food-tuning #68` Steady | built, all parts (section 2) | `CC effect/SteadyRules.java`, `CC mixin/SteadyBlockSpeedMixin.java`, `CA surface/PassThrough.java` |
| Creative Flesh `EntrailsStepMixin` | already covered: it brakes in `stepOn`, which Common cancels | `CC mixin/SteadyMoveMixin.java` |
| BUILD 3, `potions/effects #15` tea from an open pipe | built, config `[effects] pipeTeaHasteSeconds` | `CE mixin/CreateTeaPipeIconMixin.java` |
| BUILD 3, `gear/tuning #4` upgrades keep enchantments, name, trim | built for sequenced assembly, compressed iron armor, fishing rods | `CC util/GearNbt.java`, `NCH.shaped(..., keepNbtFrom)` |
| B99, B104, `sawmill-and-components #17` | built | `CE coke/`, `CE mixin/CokeOvenSawdustMixin.java`, `CokeOvenMenuMixin.java` |
| BUILD 4, Fleet-Footed view | built | `CA AtmosphereConfig.java` |
| B28, `mob-and-block-tweaks #8` leaf cross | built, switch `[surface.passthrough.layers] leafCross` | `CA surface/LeafCross.java` |
| B19, `mobs/tweaks #26` | built | `passthrough_tags.js`, `CA surface/WebPaths.java` |
| `trees #8` fruit tree leaf piles | built | `CA mixin/IwLeafPileTextureMixin.java` |
| `farming/crops #44` slow crops below Y 48 | built, config `[crop_seasons] deepPenalty`, `deepBelowY` | `CA seasons/CropSeasons.java` |
| BUILD 5, `structures/earthfill #20` | built | `CW CWGConfig.java` |
| BUILD 5, `biomes #22` flesh outside the Heap | built | `CW visceralheap/HeapSpill.java` |
| B9, B77 island heights and rate | built; peak biomes for the structures were done in step 2a | `CW worldgen/SkyIslands.java`, `SkyIslandStructure.java` |
| B10 driftwood | built | `CW packs/upgrade_aquatic/.../driftwood_*.json` |
| B11 ore pile by depth | built; the refinery rate was done in step 2a | `CW worldgen/OreByDepthProcessor.java`, `kubejs/data/terralith/.../old_refinery.json` |
| B80 cave carrots | done in step 2a, now in the built jar | `mushroom_spawns.json` |
| FM13, gravel survival, mini pumpkin patch | already done (step 4a) | - |
| `wild-crops #26` jungle river filter | **not built**: the rules and features are Creative Delight's, not one of these jars | `K/_worldgen/wild_crops.json` |

## 2. Steady: every slowdown in the pack's code

| Slowdown | State |
|---|---|
| Block speed factor (soul sand, honey) and jump factor (honey) | canceled, Common |
| `stepOn` brakes (slime, flesh, soap, entrails) | canceled, Common |
| Stuck blocks (webs, bushes, powder snow, bamboo spikes, sticky basket, raspberry bush, powdered sugar) | canceled, Common |
| Speed modifiers below zero from any mod: BlockRunner surfaces, sinking in snow, sticky faces and camo, rubber, pass-through walking, Sticky, cold and freezing, frost, Frosty Armor, IE Sticky | stay on the player but do not count (`getAttributeValue` hook), so nothing needs a refresh when the effect starts or ends |
| Wading drag, fall drag, fall cap and weak jumps in snow and leaf layers; slow climbing and air control in thick webs | canceled, `PassThrough` |
| Sideways lock in snow piles, half jump out of powder snow | canceled, `SnowPileMotion` |
| Sticky fluid drag; weaker jumps from Sticky and cold; no sprint while freezing; lower slime jumps in the cold | canceled |
| Looking sunk into soft ground | canceled |
| Slowness, whatever gives it (Toxin, baton, cold mobs, Flashed) | stays, ruled |
| Pinned (pitchfork), Shocked, wire hold | stays: holds the player in place, not a slowdown |
| Wall and honey wall slide, air brake, Slow Falling, low gravity | stays: slows a fall and saves from damage |
| Water, lava, sneaking, using an item | stays: normal movement |

Fall cushioning is kept (`PassThrough.exempt()` is not used).

## 3. World generation, before and after

By calculation from the placement data; the live count is step 9. Only new chunks change.

| Feature | Before | After |
|---|---|---|
| Island features, all nine together | 443 per million chunks, 1 per 47 x 47 | 98 per million, 1 per 101 x 101 |
| Island features, height | 16 to 79 above ground or sea | y 150 to 230 |
| Island structure, height | 135 to 165 above ground | y 150 to 230 |
| Driftwood, ocean | 7.8 tries per 1000 chunks | 2.0 |
| Driftwood, beach | 62.5 | 31.3 |
| Driftwood, river | 500 | 250 |
| Driftwood, swamp | 1000 | 500 |
| Driftwood, rainforest basin | 1250 | 500 |
| Cave carrots, lush caves | 60 tries per chunk (5.2 % of moss) | 6 (about 1.1 %, estimated in step 2a) |
| Earth fill over water counts from | deeper than 2 | deeper than 1 |

Islands go higher only where the ground would come within 16 blocks, none where they would reach the build limit, none of the
nine features over the 11 peak biomes. A try for driftwood still needs its bank or water.

Ore pile of the old refinery (9 blocks, all iron before; base y -41 to 39). One ore per pile, by its lowest layer:

| Base | Share of refineries | Pile |
|---|---|---|
| y 17 and up | 28 % | coal, copper, iron: a third each |
| y 0 to 16 | 21 % | iron, gold, redstone: a third each |
| below 0 | 51 % | deepslate gold 4/12, redstone 4/12, lapis 3/12, diamond 1/12 |

At 1 refinery per 20 x 20 chunks a diamond pile is about 1 per 98 x 98 chunks.

## 4. Defaults taken

- **B104:** only the coke oven soaks sawdust. A stack waits until the tank can fill a whole sawdust; a single one takes partial
  amounts, kept in the item. The last fill happens only with room in the output slot. The 250 mB spout and bottling recipes stay.
- **gear/tuning #4:** damage is not carried over, the upgraded piece is whole. A block's contents are never copied.
- **B28:** two pairs of leaning planes, as a fire's middle flames, as tall as the pile, in its own sprite and tint; drawn for the
  local player only, also in third person; not for spectators; standing on top does not count.
- **B19:** the check failed for razor wire: every Immersive Engineering block reads as blocked for paths. Spiders now plan through
  razor wire too, as it is in the web tier; it still hurts them. The other webs already read as open. Hanging Cobweb is a web
  for everyone now, so it slows players and catches arrows as a cobweb does.
- **crops #44:** Overworld only; Nether, End, cave and mushroom crops and blocks without a crop type are not slowed; works with crop
  seasons off; bone meal is not slowed; growth that fires no crop event (fruit leaves, some bushes) is not either.
- **biomes #22:** flesh and porous flesh are swapped as they are placed, in the Nether only. Tendons, bone and hair keep their look.
- **B11:** ores and weights of the brief's table.

## 5. Player-visible changes

| What | Old | New |
|---|---|---|
| Steady | webs, soul sand, honey and stuck blocks | every slowdown but Slowness |
| Haste from tea spilling out of an open pipe | 1 s | 20 s |
| Upgrading compressed iron armor and iron, gold and diamond fishing rods | lost enchantments and name | keeps them |
| Assembly upgrades | lost armor trim and rune color | keeps them |
| Coke oven container slot | buckets | buckets and sawdust: 50 mB each, Creosote Soaked Sawdust out |
| Fleet-Footed view widening | 25 % | 12.5 % |
| Inside a leaf pile | see-through | filled with crossed leaves |
| Fruit tree leaf piles and falling leaves | flowering texture | plain leaves |
| Hanging Cobweb | slows as vines | slows as a cobweb, not spiders |
| Plantain Spider | slowed by webs | not slowed |
| Spiders | walked around razor wire | walk through it |
| Overworld crops below Y 48 | normal speed | half speed |
| Floating islands, driftwood, refinery ore, flesh outside the Heap | section 3 | section 3; rotten flesh |

## 6. Checks and test lines

Run: `tools/check_all.py --fast --changed --code` (105 run, 0 failed, 1 skipped as slow), a build of the five jars, and new or
extended headless tests: `test_sawdust_soak.sh`, `test_gear_nbt.sh`, `test_effect_rules.sh`, `test_passthrough.sh`,
`test_worldgen_tools.sh` step 13. `assembly_clash.py`: 0 problems.

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Steady walk | 20-block lanes of soul sand, honey, web, corn, 7 snow layers, 8-layer leaf pile, mud | walk each with and without `fruitsdelight:astringent` | with it, the time of a stone lane | server |
| Steady start and end | stand on soul sand | give, then clear the effect without moving | speed attribute read as full, then slow again | server |
| Steady and Slowness | both effects | walk on stone | Slowness still slows | server |
| Steady jumps | honey, 6 snow layers, Sticky, cold | jump | normal height | server |
| Steady fall | 20-block fall into a full leaf pile | fall with the effect | cushioned as without it | server |
| Steady texts | - | JEED page, Raspberry Pie ladder, WTHIT on corn | new wording; no speed below 1.00x | client |
| Tea pipe | open pipe spilling Builder's Tea on a player | read the effect | Haste about 20 s | server |
| Gear upgrade | enchanted, named, trimmed iron armor and rod | craft compressed iron armor, iron, gold and diamond rod; one assembly | all kept, Damage 0 | server |
| Sawdust | oven with 500 mB creosote | 10 Sawdust in the slot | 10 Creosote Soaked Sawdust, tank 0 | server |
| Sawdust partial | tank 30 mB, 1 sawdust; later 20 mB more | reload the chunk between | 30 of 50 mB kept, then soaked | server |
| Sawdust full output | output slot full of another item | wait | nothing lost, tank unchanged | server |
| Sawdust hopper | hopper with sawdust and buckets into the oven, one below | run | same totals in and out | server |
| Leaf cross | 2, 5 and 8-layer oak, cherry and azalea piles, day | stand in one of two side by side, first and third person; switch off | cross only in that pile, right leaf and tint; none when off | client |
| Fruit leaves | Fruits Delight leaf piles, 2 and 8 layers | look | no flowers or fruit | client |
| Spider paths | corridor closed by each web, wire and Hanging Cobweb in turn, target behind | spider, cave spider, Plantain Spider, zombie | the three spiders get through unslowed; the zombie does not plan through razor wire | server |
| Deep crops | wheat at Y 47 and Y 48, same light, 200 plants each | raise `randomTickSpeed` | half the growth at 47; Nether Wart equal | server |
| Crop seasons off | `[crop_seasons] enabled = false` | the same | the same | server |
| Islands | new world, 200 x 200 chunks or `/place feature sky_structures:grass_island_oak` | read the `[sky-islands]` log line and heights | about 4, bottom at y 150 to 230, none over peaks | server |
| Island structure | `/place structure creativeworldgen:sky_island` over sea and at Y 200 | read the box | y 150 to 230; at least 16 above ground | server |
| Refinery | `/place structure terralith:underground/old_refinery` 30 times | count ores by height | one ore per pile, as the table | server |
| Flesh | Heap beside warped and crimson forest (SQ-VH-06c) | count flesh outside the Heap | 0; rotten flesh blocks instead | server |
| Driftwood | new ocean, river, beach and swamp chunks | count | half of before, ocean a quarter | server |

## 7. Not verified

- Nothing in game: mixins apply only on paper (`mixin_audit` passes), above all `HeapSpillMixin`, `IwLeafPileTextureMixin`,
  `CokeOvenMenuMixin` and `PressurizableArmorMixin`.
- The leaf cross under shaders, and whether it hides too much; the owner wants captures (B28).
- Steady for other players seen by a client: sinking is drawn from the own player's effect only.
- `waterReach` 1: how many structures move. The effect on structure rates was not calculated.
- Razor wire has collision boxes beside walls; a spider may still climb there.
- The refinery pool file sits in `kubejs/data/terralith` because a jar's data pack may lose to Terralith's; it needs the Creative
  Worldgen jar, or the world will not load.

## 8. What later steps owe

| Step | What |
|---|---|
| 6 part 3 | build the Creative Equipment jar: it carries the new `fishing_rods.js` |
| 6 part 3 | B17, B18 (Creative Compat) |
| Creative Delight | `wild-crops #26`: a placement filter "jungle near this river" and two patches, sugar cane and rice at 167 per 1000 chunks |
| 7 | after the dump: Hanging Cobweb in lists made from the web and vine tags |
| Close | `blockrunner #44` asks for the same cross as B28 |
| Release | jars to install: creativecommon, creativeengineering, creativeatmosphere, creativeworldgen, solRaspberryPie; then creativeequipment |
| Writeups | `effects.md` (Steady, two places) and `raspberry_pie.md` (ladder line): "No slipping, no slowdowns but Slowness; does not trigger plates, tripwires or dripleaf"; `structure_tuning.md` 3.12 and `creative_worldgen.md` still name the old driftwood rates and island heights |

## 9. Found after the build, fixed in part 3b

- Razor wire divides an entity's motion by 5 in its own collision code, which no hook covers: it still slows a Steady player, and spiders.
- A Steady player walking in 6 or 7 leaf layers counts as sprinting (`LeafThorns`) and is pricked.
- The sky island's lowest layer is one block low: y 149 to 229.
- Hanging Cobweb is not registered in the pack (`HeapAllowlist`), so its change has no effect.
