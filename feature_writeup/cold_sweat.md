# Cold Sweat: overlap and integration report

Written 2026-12-02; investigation only, nothing built. Jar `disabledmods/ColdSweat-2.4.5.jar` (mod id `cold_sweat`,
Forge 1.19.2), license GPL-3.0 (its `mods.toml` says "GNU General Public License v3.1", a
version that does not exist; read as GPL-3.0, to confirm against the upstream repository), so a fork is allowed, but none is needed: the jar runs
on 1.19.2 as is and every change below is config or data. Short name in this file: Cold Sweat. Test prefix `CSW-`.
TODO row: `largecontent/mod-additions #77` ("Cold Sweat: add or integrate?"; the owner asked for this report on
2026-11-22, with no add decision yet). Unpacked to `DecompiledMods/ColdSweat-2.4.5/` (decompiled code in `src/`).

**Scope rule.** Integration adds no recipe or mechanic that is not in the mod or set by a pack rule unless the owner asks
for it by name. Upstream bugs are fixed. Cold Sweat is mostly a mechanic (body temperature) driven by config tables.
Filling those tables for pack content (armor insulation, food temperatures, heat-source blocks) is configuration of the
mod's own mechanic, but it is still a choice, so each table is a decision in section 5 and not a default.

## 0. At a glance

| Part | Where | Status |
|---|---|---|
| Inventory: 30 items, 8 blocks + 1 fluid, 1 entity, 4 effects, 2 potions, 28 data recipes + 2 brewing, 14 loot tables, 3 loot modifiers, 3 biome modifiers, 21 advancements | section 1, 3 | read |
| Upstream bugs and oddities B1-B5 | 3.6 | found, none fixed |
| Overlap: 2 duplicate items (goat fur, hoglin hide), 1 parallel armor line (Wardrobe), seasons, water freezing, ice melting, ice drops, sleep, mob drops and spawns | section 2 | read |
| Fold-in, 18 steps | section 4 | planned |
| Decisions D1-D14 | section 5 | open |
| Tests CSW-01 to CSW-16 | section 8 | drafted |

- **Jar:** `ColdSweat-2.4.5.jar`, 1456 files, in `disabledmods/` since 2026-11-13. Never loaded in this instance: no
  `config/coldsweat/`, no log lines.
- **Dependencies:** Forge 43+ and Minecraft 1.19.2 only. Optional hooks for installed mods: Create, Curios, Immersive
  Engineering, Serene Seasons, Supplementaries, Biomes O' Plenty, Terralith (biome table), Legendary Tooltips, Iceberg.
  Ships a KubeJS plugin (`kubejs.plugins.txt`: temperature events, insulation and modifier registration).
- **Pack references:** none in `kubejs/`, `development/*/src` or `item_dict.js`. [power_grid.md](power_grid.md)
  dropped Power Grid's Cold Sweat compat because the mod was not installed (power_grid.md lines 37 and 373).
- **Already live:** nothing. The dumps in `kubejs/exported/` (display names 2026-10-20) predate any Cold Sweat load, so
  `/dumpall` is step 0 of the fold-in.

## 1. Overview

Cold Sweat gives players a body temperature, driven by a world temperature. World temperature comes from the biome
(a fixed per-biome table in its config), time of day, altitude and depth, nearby blocks (fire, lava, ice, Create blaze
burners), wetness, the season (Serene Seasons), worn armor insulation and held items. Body temperature drifts toward
it. At +100 or -100 the player takes 2 damage every 40 ticks. Before that point, cold slows movement, mining and
healing, and heat blurs and fogs the screen. Counters: the Hearth (warms or cools an enclosed space and spreads potion
effects), Boiler and Icebox (smaller heaters and coolers that also act as furnaces or iceboxes), the Sewing Table
(sews insulation onto any armor), three armor sets, the Waterskin, the Soulspring Lamp (Nether only), the Warmth,
Frigidness and Ice Resistance effects, and a tamable Chameleon whose molt makes adaptive armor.

**Facts**

| Field | Value |
|---|---|
| Mod id | `cold_sweat` |
| Items | 30: thermometer, waterskin, filled_waterskin, soulspring_lamp, minecart_insulation, insulated_minecart, goat_fur *overlaps w/ wardrobe:goat_fur*, hoglin_hide *overlaps w/ nethersdelight:hoglin_hide*, chameleon_molt, soul_sprout (food), slush_bucket, chameleon_spawn_egg, 12 armor (hoglin, goat_fur, chameleon sets), 6 block items (hearth, boiler, icebox, sewing_table, thermolith, smokestack) |
| Blocks | 8: hearth_bottom, hearth_top, boiler, icebox, sewing_table, smokestack, thermolith, soul_stalk; fluid `slush` |
| Entities | 1: `cold_sweat:chameleon` |
| Effects | 4: warmth, frigidness, ice_resistance, grace |
| Potions | 2: ice_resistance (3:00), long_ice_resistance (6:00); brewed in code (awkward + soul sprout, + redstone) |
| Recipes | 28 data: 26 shaped, 1 shapeless (hoglin hide -> 2 leather), 1 campfire (heats a filled waterskin); 2 brewing in code |
| Loot | 10 block tables (3 replacement tables for ice, packed ice, blue ice under `blocks/special/`), 3 entity tables (chameleon, chameleon shedding, goat shearing); 3 GLMs: goat +1 fur, hoglin +1-3 hide and no leather, piglin barter +soul sprout and hoglin hide |
| Trades | wandering trader: goat fur and hoglin hide for 4 emeralds each (code) |
| Worldgen | soul stalk in every `#minecraft:is_nether` biome (1 in 16 chunks) and more in `#cold_sweat:increased_soul_stalk`; goat and chameleon spawns added through a config-driven biome modifier |
| Tags | 51 tag files: own (`cold_sweat:`), `forge:furs/goat`, `forge:leather/hoglin`, `forge:scales/chameleon`, 11 `forge:dimension_type/*`, `curios:charm`, `minecraft:piglin_loved`, `freeze_immune_wearables`, mineable and tool tags |
| Advancements | 21; the pack drops all advancements |
| Lang | 11 languages; en_us has 142 config/UI keys |
| Tooltips | insulation, temperature and curio lines on items (own tooltip handler) |
| Config | `config/coldsweat/main.toml`, `world.toml`, `item.toml`, `entity.toml`, `client.toml`, plus data-driven `data/<ns>/cold_sweat/` (temp regions, entity temperatures, insulators) |
| Mixins | about 40 (section 3.4) |

## 2. Overlap

### 2.1 Items

| Item | Overlaps with | Problem | Proposal |
|---|---|---|---|
| `cold_sweat:goat_fur` | `wardrobe:goat_fur` (Wardrobe 1.0.3; drops from goats on death in code, `GoatFurDropProcedure`; makes the Wardrobe snowy armor set) | same item twice; a goat would drop both (Wardrobe on death, Cold Sweat GLM +1) and shearing gives the Cold Sweat one | merge to `wardrobe:goat_fur` (installed first; ids follow the owning mod): tag it `forge:furs/goat` (Cold Sweat recipes and armor repair read the tag), hide `cold_sweat:goat_fur`, point the GLM and `goat_shearing` table at Wardrobe's fur (D6) |
| `cold_sweat:hoglin_hide` | `nethersdelight:hoglin_hide` (Creative Delight member; Nether's Delight replaces `minecraft:entities/hoglin`) | duplicate; Cold Sweat's GLM adds 1-3 more hide on top of Nether's Delight's drop and removes leather | merge to `nethersdelight:hoglin_hide`: tag it `forge:leather/hoglin`, empty the `hide_from_hoglin` GLM, barter gives the Nether's Delight hide (D7) |
| goat fur armor (cap, parka, pants, boots) | Wardrobe snowy set (hood, chestplate, leggings, boots; made from goat fur) | two cold-weather sets from one material | keep both; Wardrobe's gets cold insulation in the insulation table (D8) |
| hoglin armor | Wardrobe desert set (heat theme) | parallel hot-weather lines | keep both; desert set gets heat insulation (D8) |
| chameleon armor, molt | none | unique | keep |
| `cold_sweat:smokestack` | 30 `railways:smokestack_*` (Steam 'n' Rails) | name clash in JEI search, different use | rename to "Hearth Smokestack" (D12) |
| `cold_sweat:boiler` | Create steam engine boiler (multiblock name), 50+ decorative boilers (Design Decor, Dave's Building, Steam 'n' Rails) | name clash only | rename to "Heating Boiler" or keep (D12) |
| `cold_sweat:icebox` | `lightmanscurrency:freezer` (shop), `engineersdecor:small_freezer` (makes ice) | different jobs | keep |
| thermometer, waterskin, Soulspring Lamp, Thermolith, Sewing Table, Hearth | nothing in the pack (no Thirst or other temperature mod; "Hearths" in the pack is a Nether biome datapack) | none | keep |
| `cold_sweat:soul_sprout` (food 3 / 0.5, always edible, fast) | nothing (nether sprouts are a block) | new food | fold in as a food (steps 7, 8) |
| `cold_sweat:slush_bucket` | nothing | new fluid bucket | stack sizes, Create and JEI fluid checks |

### 2.2 Mob drops, spawns, trades

- **Goats:** three goat fur sources if nothing is merged (Wardrobe death drop, Cold Sweat GLM, shearing). Cold Sweat
  also adds goat spawns to 9 vanilla biomes plus BOP and Terralith ones (`Goat Spawn Biomes`). This stacks on vanilla's
  goats and on any pack tuning in [mob_spawns.md](mob_spawns.md).
- **Hoglins:** Nether's Delight replaces the hoglin table; Cold Sweat's GLM runs after it (step 5).
- **Piglin barters:** +soul sprout 2-5 (weight 30) and +hoglin hide 1-2 (weight 40) in the bartering table. Weight 40 is
  heavy next to vanilla entries; check against [loot.md](loot.md) bartering notes.
- **Wandering trader:** two new trades (goat fur, hoglin hide), added in code.
- **Chameleon:** new mob in jungles (bamboo 80, jungle 80, sparse 35, desert 1, plus BOP rainforests). It does not
  overlap with Alex's Mobs (no chameleon there).

### 2.3 Effects and potions

| Cold Sweat | Pack | Relation |
|---|---|---|
| Warmth, Frigidness (from the Hearth, Boiler, Icebox) | Farmer's Delight Comfort | different (Comfort is regen and cures slowness); no merge |
| Ice Resistance (powder snow and freeze immunity) | vanilla freeze-immune wearables (leather), Vinery Frosty Armor (an armor buff) | different; new effect, so it gets a JEED line and goes through the potion pipeline (step 6) |
| Grace (no temperature damage after spawn, 5 min) | none | internal; JEED line only |
| Hearth potion spreading (any effect not blocklisted reaches everyone inside) | beacons, Botania | new mechanic of the mod; the blocklist covers only 6 harmful vanilla effects, so pack effects need review (D10) |

### 2.4 Systems

- **Seasons (Serene Seasons and Creative Calendar).** Cold Sweat reads only Serene Seasons' sub-season and day and adds a
  flat offset for every biome (summer +0.4/+0.6/+0.4, winter -0.4/-0.6/-0.4, spring and autumn ramps; MC units,
  `world.toml`). Our season rules ([weather.md](weather.md), [weather_by_biome.md](weather_by_biome.md)) do not reach
  it: the `getBaseTemperature` redirect in `SeasonHooksTypesMixin` is scoped to Serene Seasons' own call, and Cold
  Sweat uses its own biome table first. There is no double counting. However, tropical, arid, frozen and
  permanent-season biomes still get the full flat season swing, which disagrees with what the pack shows (D3).
- **Rain and wetness.** Cold Sweat wets the player when `Biome.getPrecipitation() == RAIN` and Serene Seasons' "cold
  enough to snow" hook says no. Our snow line therefore reaches it. Our arid, dry and adaptive rain rules are not read
  by its precipitation check; whether they still keep players dry depends on whether it is raining at that spot
  (unverified). Check in CSW-06.
- **Water freezing and ice melting: conflict.** `MixinFreezingWater` replaces `Biome.shouldFreeze` and ice melting with
  Cold Sweat's own temperature, and `MixinSereneIceMelt` cancels Serene Seasons' `meltInChunk`. Both are on by default
  (`Custom Freezing Behavior`). That overrides our ocean-ice rules (`SeasonHooksTypesMixin` ocean freeze hook) and
  Creative Calendar's `SereneSeasonsMeltThrottleMixin` (melt throttle in `[perf]`). Recommend turning it off (D4).
- **Ice drops.** `Custom Ice Drops` (default on) makes ice, packed ice and blue ice drop themselves with a pickaxe and
  never leave water, and makes packed ice mine 2.2x slower. That changes vanilla's silk-touch rule pack-wide and
  touches [loot.md](loot.md) and Immersive Weathering's ice. Recommend off (D5).
- **Sleep.** `Check Sleeping Conditions` (default on) refuses sleep when body temperature is past +-100 or the world is
  outside the comfortable range (50 to 100 F). This interacts with Creative Calendar's time pause and sleep skip
  ([creative_calendar.md](creative_calendar.md)) (D11).
- **Natural regen.** `MixinLimitFoodRegen` stops food regen above the frozen-hearts cap (50% of health) while frozen.
  This works alongside Spice of Life and the pack food rules; there is no conflict in code.
- **Armor.** Cold Sweat insulation is per item (`item.toml` `Insulating Armor`) plus sewn-on insulation from the
  Sewing Table. The pack's armor set bonuses ([armor_effects.md](armor_effects.md)) are separate and stay. Only
  leather and Cold Sweat's own sets have built-in insulation; every other armor in the pack (Immersive Armors,
  Wardrobe biome sets, Creative Equipment, vanilla metals) has none until it is sewn (D8).
- **Food.** Only the soul sprout (-20 for 60 s) and the filled waterskin change temperature by default. Soups, stews,
  hot drinks and ice cream are neutral (D9).
- **Heat sources.** Default block list: fire, campfire, lava, magma, lava cauldron (hot); ice, packed ice, blue ice
  (cold); furnaces while lit; Create blaze burners by heat level. No IE, Create Crafts & Additions, Power Grid or
  Immersive Petroleum blocks are listed. IE's Furnace Heater can fuel the Hearth, Boiler and Icebox (IE compat).
- **Snow Real Magic, Immersive Weathering:** no hooks either way. Snow layers and icicles do not count as cold blocks
  unless listed.
- **Curios:** Cold Sweat adds the `charm` slot to players; the pack already has it ([curios_slots.md](curios_slots.md)),
  so nothing changes. The thermometer goes in it.
- **Power Grid:** the port deleted its Cold Sweat compat (heat from devices to Cold Sweat). That can only come back
  with a port change (D14).

### 2.5 Same batch

No other mod is being integrated with this one.

## 3. New content

### 3.1 Blocks and machines

| Block | Use | Numbers (default config) |
|---|---|---|
| Hearth (2 tall, needs a Smokestack) | fills an enclosed space with Warmth or Frigidness, spreads potion effects; IE Furnace Heater compatible | range 20, max 96, volume 12000, warm-up 60 s, strength 10, fuel every 40 ticks; hot fuels planks 10, logs 40, coal 55, coal block 500, magma 333, lava bucket 1000; cold fuels snowball, clay, snow, ice, packed ice, powder snow |
| Boiler | furnace-style heater; hot fuels only; heats waterskins | range 16, volume 2000, strength 5 |
| Icebox | chest-style cooler; cold fuels only | as Boiler |
| Sewing Table | sews insulation onto armor; JEI category | leather 1/1, wool 1.5/0, goat fur 2/0, rabbit hide 0/1.5, hoglin hide 0/2, chameleon molt 2 adaptive (cold/heat) |
| Smokestack | Hearth chimney | crafted x4 from cobblestone |
| Thermolith | redstone 0-15 from world temperature; Create Display Link source | |
| Soul Stalk | Nether plant, gives soul sprout; grows faster when warm, glowstone dust grows it at once, only on soul fire base blocks | |

### 3.2 Items

| Item | Use | Stack | Values |
|---|---|---|---|
| Thermometer | shows world temperature (needed for the HUD readout, `Require Thermometer`); curio; piglins love it | 1 | |
| Waterskin / Filled Waterskin | hold or drink to warm or cool; heated in a Boiler or on a campfire, cooled in an Icebox or soul campfire | 16 / 1 | strength 50 |
| Soulspring Lamp | cools the holder in the Nether only; burns soul sprouts | 1 | strength 0.6 |
| Minecart Insulation, Minecart with Insulation | full insulation while riding | 1 | |
| Soul Sprout | food, cools | 64 | 3 hunger, 0.5 saturation modifier, always edible, fast; -20 for 60 s |
| Slush Bucket | cold fluid | 1 | |
| Goat Fur armor | cold insulation | 1 | durability factor 10, armor 1/4/5/2, enchant 15 |
| Hoglin armor | heat insulation | 1 | factor 14, armor 2/5/6/3, enchant 25, toughness 1.5 |
| Chameleon armor | adaptive insulation | 1 | factor 12, armor 2/5/6/2, enchant 15 |

### 3.3 Effects, potions, mechanics

- Warmth and Frigidness (from Hearth, Boiler, Icebox; level scales strength), Ice Resistance (potion; also 5 min on
  eating an enchanted golden apple), Grace (on first join, 5 min).
- Body temperature: damage 2 every 40 ticks past +-100; cold side slows movement, mining, knockback and healing (0.5
  each) and caps hearts; hot side gives heat blur, fog and sway. Off in Peaceful. Fire Resistance and Ice Resistance
  each give full immunity on their side.
- Wetness (water -10 F, rain soak), shade -9 F, altitude (colder toward the build limit), depth (toward 60 F at 20
  blocks down, 90 F at bedrock).
- Soul fire puts entities out and freezes them instead of burning (`Cold Soul Fire`); water next to soul fire freezes.
- Riptide works while the player is still wet, not only in water or rain.
- Goats are shearable for fur (regrows); dispensers shear them; shaved goat texture.
- Chameleon: tamed with spider eyes or fish, eats silverfish, points to cold, hot or humid biomes when fed
  (snowball, dead bush, slime ball and others), sheds molt when a player interacts.
- Only players and chameleons have temperature (`Enable Entity Climates` = false).

### 3.4 Mixins (behavior-changing ones)

`MixinIce` (ice drops, no water on break), `MixinFreezingWater` (freeze and melt), `MixinSereneIceMelt`,
`MixinLimitFoodRegen`, `MixinMobSpawning` (extra spawn check for its own entries, no config gate), `MixinCampfire`,
`MixinSoulCampfire` / `MixinSoulFire`, `MixinTridentRiptide`, `MixinSmithingRecipe` (insulation survives a netherite
upgrade), `MixinMinecart`, `MixinShearsDispenseBehavior`, `MixinPreventFreezing`, `MixinTagLoading` (config can edit
tags at load), `MixinEntityRiding`, `MixinCreateConnect` (Create pipes connect to Cold Sweat blocks), `MixinSpoiledIcebox`
(Spoiled not installed). Client: heart render, XP bar shift, goat texture, lamp pose. The rest only fire events.

### 3.5 Recipes

Shaped: boiler (cobblestone and the deepslate tag), hearth (iron ingots, nether brick ingots, soul fire base blocks,
smokestack), icebox (planks, cobblestone slab), sewing table (planks, wool), smokestack x4 (cobblestone), thermolith
(chameleon molt, terracotta), thermometer (gold, redstone), soulspring lamp (chain, gold nugget, heart of the sea, iron
ingot), waterskin x2 (leather, string), minecart insulation (leather + wool or goat fur), insulated minecart (three
ways), 12 armor pieces from their material tags. Shapeless: hoglin hide -> 2 leather. Campfire: filled waterskin
(heats it). Brewing: awkward + soul sprout -> Ice Resistance, + redstone -> long.

### 3.6 Upstream bugs and oddities

- **B1** License string "GNU General Public License v3.1" in `mods.toml` (no such version). Treat as GPL-3.0; note it in
  the mod sides row. No fix needed.
- **B2** IE compat tops up *hot* fuel on the Icebox from a Furnace Heater (`IceboxBlockEntity` around line 303), which
  works against the block's job. Fix by config if possible, otherwise leave and note.
- **B3** Breaking ice without a pickaxe still turns it into water (`IceBreakingEvents.onIceBreak`), while the mixin only
  covers correct-tool breaks. Moot if `Custom Ice Drops` is off (D5).
- **B4** `MixinBeaconEffects` is an empty class, not in the mixin json. Harmless.
- **B5** `Goat Spawn Biomes` comment in `EntitySettingsConfig` says "Chameleons" (copy-paste). Text only.

No log evidence yet (never loaded); step 0 adds a `Failed to parse` / `cold_sweat` grep of the first load.

## 4. Fold-in, in build order

Delivery: the untouched jar in `mods/` (D13). Pack-side work is configs, data overrides and KubeJS through the helpers.
Non-food data and configs go in Creative Compat ([creative_compat.md](creative_compat.md)); food steps go in the
Creative Delight trees (by mod, memory `creative-delight-routing`); the season step, if built, goes in Creative
Calendar (time and seasons are reserved for it).

0. **Add the jar and dump.** Skill `add-mod` (sides row: both sides, note B1). First load: grep `logs/latest.log` for
   `cold_sweat` and `Failed to parse`. Then `/dumpall` and the generators
   ([dumpall-refresh-workflow](agent_notes/dumpall-refresh-workflow.md)).
1. **Configs.** Write `config/coldsweat/*.toml` with the D2-D5, D11 answers (`Custom Freezing Behavior`, `Custom Ice
   Drops`, sleep check, difficulty, season offsets); copy each to `configs_edited/root_config/config/coldsweat/`.
   Check whether Cold Sweat writes these as server config (world folder) or common config, and copy to
   `server_config/` if server.
2. **Ids.** Add the 30 items and 8 blocks to `item_dict.js` / the block dict in Creative Common `_lib/`, keyed as the
   other mods are (needs a `:creativeCommon:` rebuild).
3. **Tags** via `global.tags`: `wardrobe:goat_fur` -> `forge:furs/goat`; `nethersdelight:hoglin_hide` ->
   `forge:leather/hoglin`; soul sprout into the pack's food tags; ice-family tags if D5 keeps custom drops.
4. **Item merges** ([item_merges.md](item_merges.md)): `cold_sweat:goat_fur` -> `wardrobe:goat_fur`,
   `cold_sweat:hoglin_hide` -> `nethersdelight:hoglin_hide` (D6, D7). Hide the Cold Sweat items from JEI, add them to
   the swap lists so old stacks convert.
5. **Mob loot** ([loot.md](loot.md)): override `cold_sweat:loot_modifiers/fur_from_goat` (empty it, since Wardrobe
   already drops fur on death) and `hide_from_hoglin` (empty it); `entities/goat_shearing` -> Wardrobe fur;
   `piglin_barters` -> Nether's Delight hide, weights per D7. Wandering-trader trades are added in code (`AddWanderingTrades`);
   check whether a config switch exists, otherwise they stay with the merged item swapped by the item merge.
6. **Potions** ([potions.md](potions.md)): Ice Resistance and long Ice Resistance into the potion tables, Create
   mixing, [potion_buckets.md](potion_buckets.md) (regular, splash, lingering) and tipped arrows.
7. **Effects** ([effects.md](effects.md)): JEED text for warmth, frigidness, ice_resistance, grace; review the Hearth
   potion blocklist (`mob_effect/hearth_blacklisted` tag) against the pack's harmful effects (D10).
8. **Food** (Creative Delight tree): soul sprout into `food_types.json` and [food.md](food.md) values;
   `tools/food_families.py --check`; compost entry ([composting.md](composting.md)).
9. **Recipes** through `global.NCH`: no upstream removals needed once the merges are in, because the recipes read
   tags. Hoglin hide -> leather may duplicate an existing pack recipe for the Nether's Delight hide; check and keep one.
   Waterskin campfire heating stays (a mod mechanic; not a cooking recipe).
10. **Armor insulation table** (`item.toml` `Insulating Armor`, D8): values for Wardrobe biome sets and scarves,
    Immersive Armors, Creative Equipment armor; Curios insulation for wearables if wanted.
11. **Food temperature table** (`Temperature-Affecting Foods`, D9): only if the owner says so.
12. **Heat-source blocks** (`world.toml` block temperatures): only mod-shipped defaults unless D9 adds pack machines
    (IE blast furnace, Create Crafts & Additions, Power Grid devices).
13. **Stack sizes** ([stack_sizes.md](stack_sizes.md)): 30 items into the tables (armor 1, waterskin 16, filled 1,
    slush bucket 1).
14. **Worldgen and spawns:** soul stalk is in every Nether biome; decide whether the pack's Nether biomes (Hearths,
    BOP) join `#cold_sweat:increased_soul_stalk` ([nether_worldgen.md](nether_worldgen.md)). Goat and chameleon spawn
    lists in `entity.toml`, then rerun `/dumpspawns` and [mob_spawns.md](mob_spawns.md) tuning.
15. **Names and lang** ([names.md](names.md)): D12 renames, done through the pack's lang override.
16. **Mob and block audit:** mineable tags are shipped; BlockRunner tier, Item Physic families (furs and hides
    `organic`), WTHIT for the Hearth and Thermolith, chameleon in the mob audit and [baby_mobs.md](baby_mobs.md) if
    it breeds.
17. **Tooltips and JEI** ([tooltips.md](tooltips.md), [jei_coverage.md](jei_coverage.md)): Cold Sweat adds its own
    insulation tooltip lines; check they do not clash with the pack's tooltip rows. JEI has Sewing Table and fuel
    categories; check the brewing recipes show.
18. **Release:** mod sides row, changelog bullet under a "Temperature" family on finish, TODO row log, test list.

Not applicable: cans and jars (no canned food), crops and seasons for crops (the soul stalk is not a seasonal crop;
Nether), sandwiches, rolls, oven, Slice & Dice and Central Kitchen mirrors (no dishes), Display Delight (no placeable
food), chest loot (none added), structures (none), advancements (the pack drops them).

Ordering: 0 before everything; 1 before any in-game test; 2 before 3-17; 3 and 4 before 5 and 9; 6 before 7; 10 to 12
after the owner's D8-D9 answers.

## 5. Decisions for the owner

| # | Question | Recommendation | Default if not answered |
|---|---|---|---|
| D1 | Add Cold Sweat to the pack at all? It is a pack-wide survival mechanic, not content you can skip | Owner's call; if yes, start at Normal and tune after a playtest | not added; report stays planned |
| D2 | Difficulty and damage: Normal (comfortable 50-100 F, 2 damage per 40 ticks), Easy or a custom set | Normal, damage on, Peaceful off | Normal |
| D3 | Season offsets: keep Cold Sweat's flat offsets for every biome; set them to 0; or (later, Creative Calendar code) feed our season types into Cold Sweat through its KubeJS or Java modifier API | Keep the flat offsets for now and note the mismatch; a Creative Calendar modifier is a new feature the owner would have to ask for | keep flat offsets |
| D4 | `Custom Freezing Behavior` (Cold Sweat decides freezing and melting, cancels Serene Seasons melting) | Off: keeps our ocean-ice rules and the melt throttle | off |
| D5 | `Custom Ice Drops` (ice drops itself with any pickaxe, packed ice slower) | Off: vanilla silk-touch rule stays | off |
| D6 | Goat fur: merge to `wardrobe:goat_fur`, and how many fur sources (Wardrobe death drop, shearing, Cold Sweat death GLM) | Merge; keep Wardrobe death drop + shearing, empty the GLM | merge, GLM emptied |
| D7 | Hoglin hide: merge to `nethersdelight:hoglin_hide`; barter weight 40 for hide | Merge; empty the hoglin GLM; barter weight down to 10 | merge, weights as shipped |
| D8 | Armor insulation for pack armor (Wardrobe biome sets and scarves, Immersive Armors, Creative Equipment) | Only Wardrobe snowy/taiga (cold) and desert/savanna/jungle (heat) sets, values like Cold Sweat's goat fur and hoglin sets; everything else sewn by the player | none (sewing only) |
| D9 | Food temperatures for pack foods (warm soups, stews, hot drinks; cold ice cream, frozen desserts) and heat-source machines (IE, Create Crafts & Additions, Power Grid) | Neither now (scope rule); a later row if wanted | none |
| D10 | Hearth potion spreading: keep, and which pack effects to block | Keep; block the pack's harmful effects (effects.md "harmful" column) | keep, vanilla blocklist only |
| D11 | Sleep check (no sleep when too hot or cold) | On; test with the Creative Calendar time pause (CSW-11) | on |
| D12 | Rename Smokestack and Boiler | "Hearth Smokestack", keep "Boiler" | no rename |
| D13 | Delivery: untouched jar plus config and data | Untouched jar (GPL-3.0 allows a fork, nothing needs one) | untouched jar |
| D14 | Restore Power Grid's Cold Sweat compat (device heat to Cold Sweat) | Later row, only after D1 = yes | not restored |

## 6. File map (planned)

| File | Change |
|---|---|
| `mods/ColdSweat-2.4.5.jar` | moved from `disabledmods/` |
| `config/coldsweat/{main,world,item,entity,client}.toml` + `configs_edited/root_config/config/coldsweat/` | D2-D5, D8, D11 |
| Creative Common `kubejs_startup/creativecommon/_lib/item_dict.js` and block dict | 30 items, 8 blocks |
| Creative Compat data: `data/cold_sweat/loot_modifiers/{fur_from_goat,hide_from_hoglin,piglin_barters}.json`, `data/cold_sweat/loot_tables/entities/goat_shearing.json`, tag files | overrides (steps 3, 5) |
| KubeJS server scripts via `global.tags` / `global.NCH` | tags, merge recipes |
| Creative Delight tree (by mod) | soul sprout food type and compost |
| item merge swap list | goat fur, hoglin hide |
| `feature_writeup/cold_sweat.md` | this file; tests move to built when done |

## 7. Offline checks (once built)

- `python3 tools/check_all.py --fast --changed` (tag, recipe, loot and lang lints).
- `tools/food_families.py --check` after step 8.
- `python3 tools/test_prefix_lint.py` (CSW- row in the prefix index).
- Dump diff after `/dumpall`: no `cold_sweat:goat_fur` / `cold_sweat:hoglin_hide` in recipe outputs or loot.

## 8. In-game test suite (drafted)

- [ ] **CSW-01 Load:** start the pack with the jar and configs -> no `cold_sweat` errors or `Failed to parse` in
  `logs/latest.log`; `config/coldsweat/` matches `configs_edited/`.
- [ ] **CSW-02 Cold damage:** survival, no armor, frozen peaks at night, wait -> body temperature falls, slowness and
  frozen hearts at -50 and below, 2 damage every 2 s at -100.
- [ ] **CSW-03 Heat damage:** survival, no armor, desert or Nether at noon -> heat blur and fog, then damage at +100;
  Fire Resistance stops the damage.
- [ ] **CSW-04 Hearth:** build a closed room with Hearth and Smokestack, fuel with coal, stand inside in a snowy biome ->
  Warmth effect inside only; a potion in the Hearth spreads its effect; a blocklisted effect is refused.
- [ ] **CSW-05 Sewing Table:** sew goat fur onto an iron chestplate -> insulation tooltip; survives a netherite smithing
  upgrade.
- [ ] **CSW-06 Wetness:** stand in rain in a plains biome, then in a biome above the snow line in winter -> wet in rain,
  not wet where it snows.
- [ ] **CSW-07 Seasons:** `/season set` to early winter and mid summer in a temperate and a tropical biome; read the
  thermometer -> offsets as configured (D3).
- [ ] **CSW-08 Freezing:** with D4 off, a frozen-tagged ocean and a temperate ocean in winter -> freeze as
  [weather.md](weather.md) says; ice melts at the throttled rate.
- [ ] **CSW-09 Ice drops:** break ice, packed ice and blue ice with a plain pickaxe and with silk touch -> vanilla drops
  (D5 off).
- [ ] **CSW-10 Goat fur:** kill a goat; shear a goat; dispenser-shear a goat -> only `wardrobe:goat_fur` drops, at the
  counts D6 sets; Cold Sweat goat fur armor crafts from it.
- [ ] **CSW-11 Sleep:** sleep in a cold room without heat, then with a Hearth -> refused, then allowed; time skip as in
  [creative_calendar.md](creative_calendar.md).
- [ ] **CSW-12 Hoglin hide:** kill hoglins, barter with piglins -> only `nethersdelight:hoglin_hide`; hoglin armor crafts
  from it; no leather from hoglins.
- [ ] **CSW-13 Ice Resistance:** brew awkward + soul sprout, then + redstone -> 3:00 and 6:00 potions; splash, lingering,
  tipped arrow and potion bucket forms exist; powder snow does not freeze the drinker.
- [ ] **CSW-14 Waterskin:** fill, heat on a campfire and in a Boiler, cool in an Icebox, drink in the cold and the heat
  -> body temperature moves the matching way; empty waterskin returned.
- [ ] **CSW-15 Chameleon:** find one in a jungle, tame with a spider eye, feed a snowball -> points to a cold biome; sheds
  molt on interaction; chameleon armor crafts.
- [ ] **CSW-16 Soul stalk and lamp:** find soul stalk in the Nether, grow it with glowstone, eat a sprout -> cools; the
  Soulspring Lamp burns sprouts and cools only in the Nether.

## 9. History

- 2026-12-02: investigation written, nothing built. Jar read from `disabledmods/`, decompiled to
  `DecompiledMods/ColdSweat-2.4.5/src`; prefix `CSW-` added to the prefix index.
