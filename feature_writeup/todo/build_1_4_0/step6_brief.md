<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 build brief: Engineering, Atmosphere, Worldgen, Equipment, Compat (and JEI, step 7)

**Type:** premise check of 2026-12-27 for [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Read-only: nothing was
built, run or changed. "Default" marks an agent pick, not a ruling. HL = headless check, CL = client look.

## 1. Before anything else

- **Creative Common must carry first (step 3):**
  - Keys: `i.food_dictionary = 'solcarrot:food_book'` (missing; id confirmed in `kubejs/exported`). Present already:
    `i.animal_dictionary`, `i.bear_dust`, `i.roadrunner_feather`, `i.dried_banana`, `ef.climbing`,
    `i.any_sweetener_drink`, `i.rotten_flesh_block`.
  - Code: potions of section 5.5, Steady (3.4), the freeze shield tag (4.1), NCH `bncFermenting` default time (2.3),
    phantoms (B60), loading tips (B29).
- **Wrong or stale premises**
  - B30 is Creative **Common** (`mixin/EffectColumnsMixin.java`), not Raspberry Pie: it belongs to step 3, not 5.
  - B19 `worldgen/biomes #2` and B29 `tooltips #17` are already Complete. Still open: `mobs/tweaks #26`, `ui/loadingtips #2`.
  - Audit F `config/DistantHorizons.toml:707` is now line **186** (`enableVanillaFog = false`).
  - Shield code is in Creative **Equipment**; `briefs/gear_shields.md` names old paths.
  - `briefs/items_starter-kit.md` names the Diet Log as the food book.
  - FTB jars are both installed; the deploy tool ships their configs under names the mods never read (5.2).
  - The Stomping Basin has no stomp count, so "3 stomps" has nothing to act on yet (2.4).

## 2. Script-only and Creative Brewing

### 2.1 B15 starter kit: not built, no jar for the kit

- `kubejs/server_scripts/other/starter_kit.js:18-21`: both dictionaries in a free slot of both kits.
- Join gifts, from [starter_books.md](../../investigations_1.4.0/starter_books.md):
  - `config/alexsmobs.toml:4` `giveBookOnStartup` true -> false, plus the `configs_edited/root_config` copy. Else two copies.
  - Raspberry Pie `giveBooksOnFirstJoin` true -> false through a new `defaultconfigs/solraspberrypie-server.toml`, and by
    hand in existing worlds. The jar default stays true.
- Existing players get no second kit. HL: fake player first join (FP-03, FP-10).

### 2.2 B20, B21 (pack part), B40, B60 (pack part)

- **B20**, not built, no jar. One `features` rule in `kubejs/generation_scripts/worldgen/nether_worldgen_rules.json`:
  `terralith:cave/frostfire/frostfire_patch`, `minecraft:soul_fire` -> `minecraft:air`. Leave `frostfire_ceiling` (lanterns)
  alone. `python3 tools/gen_nether_worldgen.py --dry-run`, then the real run. New chunks only. HL: NW-20.
- **B21**, not built, Compat jar and pack data.
  - 28 tables `geode:blocks/budding_*` drop themselves with silk touch: override each with empty pools under
    `kubejs/data/geode/loot_tables/blocks/`. Default: all 28 (the brief had proposed 3).
  - `tools/gen_silk_touch_blocks.py`: `classify` returns None for such tables; add a `never` list. New tag
    `creativecommon:wthit/doesnt_drop` in `kubejs/data/creativecommon/kubejs/tags/wthittags.js`.
  - `creativeCompat/.../compat/WthitSilkTouch.java`: new line "Doesn't drop", lang in
    `assets/creativecompat/lang/en_us.json`. It returns early when the tool has Silk Touch: the new line must come before that.
  - The generator needs a `/dumploot` taken after the overrides. HL: loot roll with silk touch. CL: the line.
- **B40 bear dust**, not built, no jar. Only source: pool `bear_dust` (1 %, +1 % per looting) in
  `alexsmobs:entities/grizzly_bear`, no recipes. Drop the pool with `global.LOOT` `L.rewrite` (pattern
  `kubejs/data/creativeflesh/kubejs/alexsmobs.js:24`); add `i.bear_dust` to `global.removedItems`
  (`kubejs/startup_scripts/removed/removed_items.js`). The item stays registered: no swap, no loss. HL: loot roll.
- **B60 pack part**, step 2: `mob_spawns.json` add `cow_sky` weight 8 -> 24, group 4, like `chicken_sky`;
  `passthrough_tags.js` ~114-117 `floralench:*_bush` -> `PASS.wild_crop`.

### 2.3 B38, B49 kegs: not built, Creative Brewing (and Common, Creative Delight)

- `development/creativeBrewing/members/brewin/.../block/entity/KegBlockEntity.java` counts per game tick.
- Build: save the last-seen Vinery `VintageClock` time and catch up on load, reading temperature first; at most the batch
  in the keg. Keep the shape of `updateTemperature` (Create Central Kitchen's mixin needs it).
- The clock is overworld day time: 24000 per day, moved by sleep and `/time`. An Atmosphere day is 60 real minutes.
- **Sync limit:** `ContainerData` carries 16-bit values. Any total over 32767 breaks the progress bar. Sync a 0 to 1000 scale.
- Times, now -> proposed (B49 lets the run pick):

| Group | Now (ticks) | Proposed (clock ticks) |
|---|---|---|
| First-stage alcohol | 9600 | 96000 (4 days) |
| Second-stage (bloody mary, dread nog, pale jane, red rum, saccharine rum, salty folly, steel toe stout, strongroot ale) | 4800 | 48000 (2 days) |
| Cheese, brine, kombucha, root beer | 9600 or recipe value | 24000 (1 day) |

- For comparison, a wine barrel takes 6000 ticks, then 8 days per effect level.
- Places: 22 `brewin` jar recipes `data/brewinandchewin/recipes/fermenting/*.json`; `KegFermentingRecipe.java:258`;
  `neoCraftHelper.js:1880`; `kubejs/data/creativebrewing/kubejs/brewinandchewin/alcohol.js:31-67`;
  `kubejs/data/creativedelight/kubejs/hearthandharvest/recipes.js` 41, 145, 146, 181.
- JEI (`FermentingRecipeCategory.java:235`) and WTHIT (`KegWthit.java:71-72`) must show days.
- Kegs in progress: scale `FermentTime` by new total / old total, so no batch is lost or finished early.
- HL: chunk unloaded, clock moved, chunk loaded, progress read.

### 2.4 `alcohol/vineryport #29`: not built, Creative Brewing and Creative Delight

- Pot today: 12 grapes, 4 stomps, 4 bottles; heavy armor 15+, +10 % (`GrapevinePotBlock.java:77-109`,
  `config/vinery-common.toml:28-32`, `VineryConfig.java:130`).
- Basin today: each landing runs one recipe at once (3 grapes + bottle -> juice), no progress, no armor rule
  (`StompingBasinBlockEntity.tryProcess`). All 8 pressings exist in `hearthandharvest/vinery_stomping.js`.
- Four plain stomps therefore already give 4 bottles. Default for "3 stomps": a lander with 11+ armor adds 34 % carry per
  recipe, and a full 100 % runs one extra recipe, so 3 stomps give 4 bottles (3 x 34 = 102). Config in `HHConfig`.
- Grape recipes have 4 ingredients, so they need the 2x2 basin. One pot becomes four basins.
- Pot after the change: no fall handling, no JEI category or catalyst (`VineryJEIPlugin` 47, 66, 87), no WTHIT stomp line,
  new tooltip (`kubejs/assets/creativebrewing/kubejs/vinery/tooltips.js:17`).
- **Data loss:** `onRemove` returns grapes only at progress 0. A half-stomped pot would lose them. Return `STORAGE` grapes
  at any stage below 6, and keep bottling from stage 6.
- Creative Brewing without Creative Delight would have no grape pressing: keep pot stomping when the basin is absent.
- HL: fake player falls at 0 and 11 armor.

## 3. Creative Engineering, Atmosphere, Worldgen

### 3.1 Audit F BUILD 3 to 5: premises hold

- BUILD 3: `CreateTeaPipeIconMixin` handles only index 5; `SequencedAssemblyRecipeMixin` `GEAR_NBT_KEYS` as described.
- BUILD 4: fov 0.25 -> 0.125 at `AtmosphereConfig.java:75`, `configs_edited/root_config/creativeatmosphere-common.toml`
  (~1089) and `config/creativeelements-common.toml:7`. The last one holds uncommitted owner edits: do not commit it blind.
- BUILD 5: waterReach 2 -> 1 at `CWGConfig.java:706`, `WorldgenConfig.java:130`, `config/creativeworldgen-common.toml:392`
  and its `configs_edited` copy.

### 3.2 B19 `mobs/tweaks #26`: slowdown done, paths mostly open

- Spider and cave spider are already in `passthrough_exempt/cobweb` (`passthrough_tags.js:135`).
- Barbed wire, razor wire and both furniture webs declare no path type of their own, so they should be path-open like
  vanilla webs. Reinforced cobweb was not opened.
- Left: `biomesoplenty:hanging_cobweb` is in the **vine** tier (`:81`), so it still slows spiders: move it to cobweb.
  `neapolitan:plantain_spider` is not exempt: add it.
- Java only if the check fails; pattern `creativeAtmosphere/.../mixin/LeafPilePathMixin.java`. HL: spider path through each web.

### 3.3 B28 leaf pile cross: not built, Atmosphere

- New client class on `RenderLevelStageEvent`, drawn only in the pile cells the local player stands in, using the pile's own
  leaf sprite (`surface/LeafPileModels.java`, `treeOf`). No new texture. Config switch.
- CL; the owner asked for captures.

### 3.4 B59 Steady: not built, Common first, then Atmosphere (and Creative Flesh)

- Rule: every slowdown is canceled except the Slowness effect. Base: Common `effect/SteadyRules.java`, `fruitsdelight:astringent`.
- Common: block speed factor and jump factor below 1 -> 1 (honey, soul sand), momentum cuts in `Block.stepOn`.
- Atmosphere: `BlockRunnerBlockStateMixin`, `SurfaceLayers.sunkInSnow` and `afterBlockRunner`, `temperature/Sticky`,
  `SinkingRender.depth()`, `PassThrough` (`apply`, `jumpPower`, `surroundedInput`, `surroundedMotion`), `MakeStuckInBlockMixin`,
  `SnowPileMotion`. Creative Flesh: `EntrailsStepMixin`.
- Do not use `PassThrough.exempt()`: it would also remove fall cushioning.
- BlockRunner re-evaluates only on a block change: refresh when the effect starts or ends.
- Texts: `effect_names.js:12-18`, `rp_ladder.csv:9`, `effects.md:156`, `raspberry_pie.md:1107-1111`. HL: speed attribute and timed walk.

## 4. Creative Equipment

- **4.1 `gear/shields #3`**, not built. `shield/ShieldTier.java`, `ShieldTickGate.java`, `ShieldConfig`, Common
  `damage_tags/freeze_tick.json`, per `briefs/gear_shields.md:133-147`. `blocksFreezeTicks` true from echo up; gold stops.
  - The id `freeze` is also used by the Dreams & Desires freezing fan and PneumaticCraft's cold heat sink; they follow the gate.
  - Merge with B74 (40 to 100): same config file and `configs_edited` copy. HL: `tools/test_shields.sh`, SH-new2 and SH-new3.
- **4.2 `gameplay/misc #9`, `gear-tuning #6`**, not built. Rules R1 to R13 in `briefs/gear_grindstone.md`. Sword of 250:
  free 26/51/76/83, with material 108/133/158/166.
  - Renaming in the grindstone has no interface design anywhere: question Q1.
- **4.3** Rest of BUILD 6 (storage pot skin, Bottled Air, armor overflow): not re-checked.

## 5. Creative Compat

### 5.1 B27, B45 Rare Ice: not built

- New `development/creativeCompat/src/main/resources/data/creativecompat/swaps/rare_ice.json` with
  `"replaces": {"minecraft:ice": ["rare-ice:rare_ice"]}`; format as `sharp_icicle.json`. Not in the generated block cut lists.
- Then the jar -> `disabledmods/`, `mod_sides.md:388`, manifest and mod list (skill `add-mod`).
- **Order:** the swap jar must be installed before or with the removal. Otherwise placed Rare Ice loads as air.
- **Lost:** items frozen inside Rare Ice (block entity contents); the ruling covers the block only.
- `loot_config.json` and `loot_index.json` name `rare-ice:chests/rare_ice` (4 places seen): rerun `tools/gen_loot_config.py`
  after a dump. Tests CSW-240 and FBB-39 become obsolete. `config/rare-ice.properties` holds uncommitted owner edits.
- HL: a world with Rare Ice loads as ice, log line "[swaps] ... remapped".

### 5.2 B32 FTB: not built; no download needed

- Installed: `ftb-essentials-forge-1902.3.5-build.120.jar`, `ftb-chunks-forge-1902.4.7-build.420.jar`.
- **Essentials** reads `<world>/serverconfig/ftbessentials.snbt`, seeded from `defaultconfigs/ftbessentials-server.snbt`.
  - `enabled: false` for `warp`, `rtp`, `kickme`, `trashcan`, `enderchest`, `leaderboard`, `rec`, `nick`.
  - Keep `home`, `back`, `spawn`, `tpa`. Already operator only: setwarp, delwarp, tpl, tpx, hat, heal, fly, god, invsee, mute.
  - There is no per-command permission without FTB Ranks, so "off" is off for operators too.
- **Chunks** reads `<world>/serverconfig/ftbchunks-world.snbt`, seeded from `defaultconfigs/ftbchunks/ftbchunks-world.snbt` (now `{ }`).
  - `max_force_loaded_chunks` 25 -> 0, `force_disable_minimap` false -> true, claims stay 500.
  - Client file: `in_world_waypoints` and `death_waypoints` true -> false (Xaero draws them).
- **Existing worlds:** both seeds apply only when the world file is missing. `tools/build_deploy.py` copies the seed names into
  `serverconfig/`, which neither mod reads. Map the names in the tool or edit the live files by hand.
- **Claims on Xaero:** nothing exists; Xaero supports only Open Parties and Claims. Default: do both readings.
  - Show: a `ChunkHighlighter` in Xaero's `HighlighterRegistry`, fed from FTB's client `MapDimension`.
  - Claim: entries in `GuiMap.getRightClickOptions()` over `mapTileSelection`, sent as `RequestChunkChangePacket` (0 claim,
    1 unclaim). The server uses the player's own dimension: refuse others. Pattern: Engineering `mixin/trainmap/GuiMapMixin.java`.
- HL: commands as a non-operator, claim limit. CL: map.

### 5.3 B18 villager screen, B61 fog, B62 feeder

- **B18** (`client/VillagerInventoryScreen.java`, `villagers/VillagerInventoryMenu.java:42`; mirror in
  `tools/villager_inventory_preview.py`). Built: 2x4 slots with inventory frame.
  - Text rows at y 6, 21, 39, 58 -> 6, 24, 42, 60: `ARMOR_Y` 17 -> 20, `CLOTHES_Y` 35 -> 38, button 69 -> 71, `STORAGE_Y` 92 -> 94.
  - Preview box 44 x 72 -> about 36 x 60; border in the Engineers GUIs gold, `0xFFB5873E` sampled from its `inventory.png`. CL.
  - The row's log also wants sweat, shivering, frost and burning marks on the preview; none found in code.
- **B61**, not built. New fog hook at the tail of `FogRenderer.setupFog`, where `mixin/IPPortalFogMixin.java` already works with
  vanilla fog off. Start 96, end 192 blocks, colors per biome in config through `ViewportEvent.ComputeFogColor`.
  - Not named `[nether_fog]` unless SQ-CMP-40 is rewritten. Biomes the ruling does not name keep their color. CL, one shot per biome.
- **B62**, not built. Alex's Mobs `BlockHummingbirdFeeder` compares `Items.SUGAR` only (0 -> 2, 1 -> 3). Accept
  `#creativedelight:sweeteners/drink` (sugar, powdered sugar, honey bottle) there and return the glass bottle. The tag comes from
  Creative Delight: fall back to sugar and honey bottle ids. This overrides audit F "No honey". HL: fake player use.

### 5.4 `misc-gameplay #5` End death: not built, no brief

- Before the first dragon kill, a death in the End respawns at the player's own spawn with items kept and the action bar line.
- Corpse takes drops in `LivingDropsEvent` at LOWEST, the cosmetic armor bridge at HIGHEST; Curios keeps its own path.
  Decide at `LivingDeathEvent`, then stop every one of the three, and restore once in `PlayerEvent.Clone`.
- **Risk:** duplicated or lost items. HL: a filled inventory, Curios, cosmetic slots and backpack, counted before and after; also a
  death after the kill, which must still make a corpse.

### 5.5 `potions/potions #7`: not built, Common and Creative Brewing

- Potions in Common `effect/CommonPotions.java` (KubeJS registers too early for modded effects). Mixes in
  `creativebrewing/potions.js` `CB_POTION_MIXES:60`.
- `minecraft:strong_swiftness` + `i.roadrunner_feather` -> Fleet-Footed (`alexsmobs:fleet_footed`).
- `minecraft:leaping` + `i.dried_banana` -> Climbing with Jump Boost I. The helper `add` takes one effect: register this directly.
- Default 3:00, long 8:00, no strong; 4 lang keys per potion. HL: registry and mix list.

### 5.6 BUILD 8 rest

- Confirmed: waystone list 0.6 (jar 11.4.2) -> 0.85; `block/MossTint.java` pattern for vines.
- Not re-checked: `/cc nv`, names, 'Smelts N items', JEI aliases, squid scale, empty corpse, wardrobe names, wthit #18, map.

## 6. JEI order (step 7): B31, B69

- `kubejs/startup_scripts/jei/order.js` (399 lines): steps 1 and 2 built, 34 sections; `guns` stands at :298, before `arrows`.
- **B31:** move `guns` after `arrows`; its `modOrder` (Old Guns, Immersive Engineering, PneumaticCraft) is right already. There is
  no `misc` node: plan_jei_order R13 (2026-12-25) made guns and arrows sections of their own. Default: keep both sections, swap them.
- **B69:** nodes with no content yet: `metal`, `nether_materials`, `end_materials`, `pets`, `music_discs`, `exposure`, `spawn_eggs`,
  `bubbles`, `redstone`, `create`, `immersiveengineering`, `pneumaticcraft`, `computing`, `farming`, `environment`, `vegetation`,
  `earth`, `nether_earth`, `end_earth`, `decor`, `train_decor`, `simple_magic`, `magic_mods`, `botania`, `flesh`. They show mod homes only.
- Step 6 of that plan (potion and enchantment sorting) is Compat Java: `PackIngredientOrder.java`, `PackOrderTree.java`. Put it in
  the step 6 jar.
- Run after the last Creative Delight build and a new dump. Tests: `tools/test_jei_order.sh`, `tools/jei_order_report.py`; JO-16.
  CL: linked screenshots.

## 7. Owner questions

- **Q1 grindstone rename.** Ruled: free, never grinds enchantments. Not designed: how the name is typed.
  - (a) default: a text box in the grindstone screen, active with one item in, taking the item only renames it.
  - (b) no text box: item plus a named name tag, which is used up. Smaller and no screen change.
- **Q2 grapevine pot.** It loses its only function. (a) default: stays craftable as decoration, filled pots give everything back.
  (b) recipe removed and hidden in JEI, placed pots stay.

## 8. Not verified

- Nothing ran. Client looks, fog through DH and Xaero drawing are design claims from code.
- Force-loaded chunks after the limit becomes 0; reinforced cobweb path type; loot scripts with the Rare Ice table absent;
  Curios' own death handling; the live server's config files.
- B11 (step 2): the Advanced Peripherals structures are village houses (`data/advancedperipherals/structures/villages`). The mod
  stays, so built houses keep their blocks; the structure list was not read further.
