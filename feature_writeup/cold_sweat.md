# Cold Sweat: overlap and integration report

Report written 2026-12-02; **built since and in test** (see Scope below). Jar `mods/ColdSweat-2.4.5.jar` (mod id `cold_sweat`,
Forge 1.19.2), license GPL-3.0 (its `mods.toml` says "GNU General Public License v3.1", a
version that does not exist; read as GPL-3.0, to confirm against the upstream repository), so a fork is allowed, but none is needed: the jar runs
on 1.19.2 as is and every change below is config or data. Short name in this file: Cold Sweat. Test prefix `CSW-`.
TODO row: `largecontent/mod-additions #77` ("Cold Sweat: add or integrate?"; the owner asked for this report on
2026-11-22 and chose to integrate on 2026-12-04, see section 5). Unpacked to `DecompiledMods/ColdSweat-2.4.5/` (decompiled code in `src/`).

**Scope rule.** Integration adds no recipe or mechanic that is not in the mod or set by a pack rule unless the owner asks
for it by name. Upstream bugs are fixed. Cold Sweat is mostly a mechanic (body temperature) driven by config tables.
Filling those tables for pack content (armor insulation, food temperatures, heat-source blocks) is configuration of the
mod's own mechanic, but it is still a choice, so each table is a decision in section 5 and not a default.

**Scope:** the integration is built (plan phases 0 to 7, [plan_cold_sweat.md](plan_cold_sweat.md) section 1), and so is
the rework of plan sections 9 to 11 (plan section 12 lists the phases and the rows; status is in the rows, owner art
items in the plan). Sections 1 to 6 are the original report; section 7 describes what is built, the code that replaces
Cold Sweat's temperature rules is in [creative_elements.md](creative_elements.md), the snow rules in
[snow_real_magic.md](snow_real_magic.md) and rain or snow in [weather.md](weather.md); the history is section 9.

## 0. At a glance

| Part | Where | Status |
|---|---|---|
| Inventory: 30 items, 8 blocks + 1 fluid, 1 entity, 4 effects, 2 potions, 28 data recipes + 2 brewing, 14 loot tables, 3 loot modifiers, 3 biome modifiers, 21 advancements | section 1, 3 | read |
| Upstream bugs and oddities B1-B5 | 3.6 | found, none fixed |
| Overlap: 2 duplicate items (goat fur, hoglin hide), 1 parallel armor line (Wardrobe), seasons, water freezing, ice melting, ice drops, sleep, mob drops and spawns | section 2 | read |
| Fold-in, 18 steps | section 4 | built and reworked; what is built is in section 7, status in the TODO rows |
| Decisions D1-D14 | section 5 | moved to [plan_cold_sweat.md](plan_cold_sweat.md) |
| Tests CSW-01 to CSW-246 (and headless CSW-H01 to CSW-H65, defined in `tools/temperature_test`) | section 8 | snow tests SRM-33 to SRM-45 in snow_real_magic.md |

- **Jar:** `ColdSweat-2.4.5.jar`, 1456 files, in `mods/`. When the report was written it was in
  `disabledmods/` and had never been loaded.
- **Dependencies:** Forge 43+ and Minecraft 1.19.2 only. Optional hooks for installed mods: Create, Curios, Immersive
  Engineering, Serene Seasons, Supplementaries, Biomes O' Plenty, Terralith (biome table), Legendary Tooltips, Iceberg.
  Ships a KubeJS plugin (`kubejs.plugins.txt`: temperature events, insulation and modifier registration).
- **Pack references (at report time):** none in `kubejs/`, `development/*/src` or `item_dict.js`. [power_grid.md](power_grid.md)
  dropped Power Grid's Cold Sweat compat because the mod was not installed (power_grid.md lines 37 and 373).
- **Already live (at report time):** nothing. The dumps in `kubejs/exported/` (display names 2026-10-20) predate any Cold Sweat load, so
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

In the pack since 2026-12-17 (`temperature #130`, CA-14, CA-32): the jar's Ice Resistance effect and its two potions are replaced by Creative Atmosphere's Frost Immunity (section 7, CSW-13); the soul sprout brewing recipe is removed. Ice Resistance and the soul sprout recipe in the tables and lists of sections 1 to 4 describe the jar as shipped.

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
| Warmth, Frigidness (from the Hearth, Boiler, Icebox) | Farmer's Delight Comfort | different (Comfort is regen and cures slowness); no merge; the pack uses its own Warmed and Chilled instead (section 7) |
| Ice Resistance (powder snow and freeze immunity) | vanilla freeze-immune wearables (leather), Vinery Frosty Armor (an armor buff) | different; replaced 2026-12-17 by Frost Immunity (Creative Atmosphere's own effect and potions, mint brewing, holds the body at mid chilly or warmer), which gets a JEED line and goes through the potion pipeline (step 6) |
| Grace (no temperature damage after spawn, 5 min) | none | internal; JEED line only |
| Hearth potion spreading (any effect not blocklisted reaches everyone inside) | beacons, Botania | new mechanic of the mod; the blocklist covers only 6 harmful vanilla effects, so pack effects need review (D10) |

### 2.4 Systems

- **Seasons (Serene Seasons and Creative Atmosphere).** Cold Sweat reads only Serene Seasons' sub-season and day and adds a
  flat offset for every biome (summer +0.4/+0.6/+0.4, winter -0.4/-0.6/-0.4, spring and autumn ramps; MC units,
  `world.toml`). Our season rules ([weather.md](weather.md), [weather_by_biome.md](weather_by_biome.md)) do not reach
  it: the `getBaseTemperature` redirect in `SeasonHooksTypesMixin` is scoped to Serene Seasons' own call, and Cold
  Sweat uses its own biome table first. There is no double counting. However, tropical, arid, frozen and
  permanent-season biomes still get the full flat season swing, which disagrees with what the pack shows (D3).
- **Rain and wetness.** Cold Sweat wets the player when `Biome.getPrecipitation() == RAIN` and Serene Seasons' "cold
  enough to snow" hook says no. The pack's rain-or-snow bool (CS-197) therefore reaches it. Our arid, dry and adaptive rain rules are not read
  by its precipitation check; whether they still keep players dry depends on whether it is raining at that spot
  (unverified). Check in CSW-06.
- **Water freezing and ice melting: conflict.** `MixinFreezingWater` replaces `Biome.shouldFreeze` and ice melting with
  Cold Sweat's own temperature, and `MixinSereneIceMelt` cancels Serene Seasons' `meltInChunk`. Both are on by default
  (`Custom Freezing Behavior`). That overrides our ocean-ice rules (`SeasonHooksTypesMixin` ocean freeze hook) and
  Creative Atmosphere's `SereneSeasonsMeltThrottleMixin` (melt throttle in `[perf]`). Recommend turning it off (D4).
- **Ice drops.** `Custom Ice Drops` (default on) makes ice, packed ice and blue ice drop themselves with a pickaxe and
  never leave water, and makes packed ice mine 2.2x slower. That changes vanilla's silk-touch rule pack-wide and
  touches [loot.md](loot.md) and Immersive Weathering's ice. Recommend off (D5).
- **Sleep.** `Check Sleeping Conditions` (default on) refuses sleep when body temperature is past +-100 or the world is
  outside the comfortable range (50 to 100 F). This interacts with Creative Atmosphere's time pause and sleep skip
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

- Warmth and Frigidness (from Hearth, Boiler, Icebox; level scales strength; replaced in the pack by Warmed and Chilled II, section 7), Ice Resistance (potion; also 5 min on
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
(heats it). Brewing in the jar: awkward + soul sprout -> Ice Resistance, + redstone -> long (the pack cancels both and brews Frost Immunity from Mundane + mint leaves instead, CSW-13).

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
6. **Potions** ([potions.md](potions.md)): Frost Immunity (in place of Ice Resistance since 2026-12-17) and long Frost Immunity into the potion tables, Create
   mixing, [potion_buckets.md](potion_buckets.md) (regular, splash, lingering) and tipped arrows.
7. **Effects** ([effects.md](effects.md)): JEED text for warmth, frigidness, frost_immunity (was ice_resistance), grace; review the Hearth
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

## 5. Decisions

Moved 2026-12-04. No questions are open (the decisions doc was deleted 2026-12-05); the owner's
temperature rules are in [plan_cold_sweat.md](plan_cold_sweat.md) section 2 and replace the defaults named in this report.

| Old id | Now |
|---|---|
| D1 | Yes, integrate (owner, 2026-12-04) |
| D2 | Level effects and damage: plan 2.6 |
| D3 | The pack's seasons set the temperature (plan 2.3) |
| D4, D5 | Off: Cold Sweat's freezing and ice drops (plan 2.12) |
| D6 | Cold Sweat's goat fur stays, Wardrobe's merges into it (plan 2.14) |
| D7 | Nether's Delight's hoglin hide stays (plan 2.14) |
| D8, D9 | Yes (plan 2.7, 2.11, 2.13) |
| D10 | No potions in the Hearth (plan 2.13) |
| D11 | Sleep blocked at hot, burning, cold and freezing (plan 2.13) |
| D12 | "Hearth Smokestack", "Heating Boiler" (plan 2.14) |
| D13 | Untouched jar; the pack's code goes in the new mod Creative Atmosphere (plan section 5) |
| D14 | Power Grid devices give off heat by their own heat value (plan 2.11) |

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
- `tools/test_temperature.sh` (phase 2 rule classes with the config defaults); `tools/temperature_graph.sh` redraws
  [temperature_by_height.png](cold_sweat/temperature_by_height.png).

**Temperature as built (phase 2, Creative Atmosphere `temperature/`, rows `temperature #1` to `#5`).** The pack's own
0 to 100 scale (`TempScale`: levels, units, Cold Sweat conversion); every number in `TempParams`, read from
`[temperature]` in creativeatmosphere-common.toml (`TempConfig`); the rules as pure functions (`TempCurves`); the
Minecraft side `WorldTemperature` (`at`, `level`, `explain`, `climate`), `Precipitation` (rain or snow, CS-197), `BodyTemperature` (`get`,
`level`, `lastWorld`; drift once a second), `SurfaceHeights` (chunk NBT `creativeatmosphere_surface_y`) and
`coldsweat/PackWorldModifier` (Cold Sweat modifier `creativeatmosphere:world`, first on players' WORLD trait). Display
unit: `config/creativeatmosphere-client.toml`. Readout: `/elementstemp [pos]` (operators). Readings: CS-48 to CS-55.

**What the player feels as built (phase 3, rows `temperature #6`, `#7`, `#27`, `#33`).** `temperature/LevelEffect`: six
effects `creativeatmosphere:freezing`, `cold`, `chilly`, `warm`, `hot`, `burning`, set once a second from the body
temperature by `TempEffects` (ambient, no top-right icon, milk-proof, none in creative or spectator); their attribute
changes (slowness, attack speed, attack damage, the speed trade-off) and every other penalty follow the active effect,
so `/effect give` works too. The 2.6 table and the trade-off are `EffectRules` (pure, `tools/test_temperature.sh`),
numbers in `EffectParams` / `[temperature.effects]`. The damage cut of chilly, cold and freezing (5 %, 10 %, 60 %)
counts only for attacks (mob and player melee, projectiles, thorns, stings), explosions, heat (fire, lava, magma,
other mods' heat too), impacts (falls, flying into walls, anvils, falling blocks, stalactites, stalagmites) and cactus
(`temperature #191`; tag `data/creativeatmosphere/damage_tags/cold_lowers.json`, melee in `EffectRules.coldLowers`).
Drowning, the void, magic and potions, sonic booms, Guardian beams, Wither, lightning, berry bushes, suffocation and
the cold's own damage are taken in full. Frost and heat damage every 3 s (`creativeatmosphere.hypothermia`,
`.heatstroke`), grace for new players (`TempGrace`, `[temperature.grace]`), no sleeping at freezing or burning only
(CS-123). No sprinting at freezing only (mixin `NoSprintMixin`); no heat level slows, and burning sprints at the normal
hunger cost (CS-217); frozen hearts: `FrozenHeartsMixin` (vanilla's). Cold Sweat's shivering,
ice overlay, view sway and heat blur read the pack's body value (`coldsweat/ColdSweatVisuals`,
`ColdSweatTempEffectMixin`, pack override `kubejs/data/cold_sweat/cold_sweat/entity/temp_effects/default_player.json`);
its own body temperature is held at 0, its damage, grace and HUD are off (`config/coldsweat/main.toml`,
`client.toml`). HUD icon and inventory hover: `client/TempHud`; breath and sweat: `client/TempClientFx`; frost on
players: `PlayerFrost` (server) and `client/FrostLayer` (26.4 frost layer). Sync: channel `creativeatmosphere:temperature`
(`TempSync`). Power Grid's Thermometer is "Wire Thermometer" (`kubejs/assets/creativeatmosphere/kubejs/names.js`).
Readings: CS-56 to CS-60. HUD art (`temperature #26`, plan 11.10): the owner-confirmed seven-level set of
[final_preview.png](cold_sweat/final_preview.png), copied from `cold_sweat/final/` to the jar's
`textures/gui/temperature/` (`level_<level>.png` at 112 px with the freezing and burning heart badges, `mark_globe.png`);
the head mark is drawn from the player's skin. The six mob effect icons are the final level icons scaled to 18 px (`scale_tex.py`; seen only in JEI
through Just Enough Effect Descriptions, the effect lists hide them). Test players (`TestImmunity`, `temperature #112`): Creative Devtools' perf bots, Forge
fake players and a capture client (system property `cdevcapture.plan`, claim accepted only while Creative Devtools is on
the server) get no level effects, no temperature damage, no frost and no body cues.

**Rulings built later (2026-12-13, plan section 12 progress paragraphs; details per row in the plan).**
- *Clothing families* ([cold_sweat_clothing_families.md](cold_sweat_clothing_families.md)): warm_chilly (leather and
  other temperate clothing, +1.5 levels, CS-194), warm_cold (+2.5), cool (-1.5), sun hats (cool in heat only, CS-186) and
  the comfortable family (Wardrobe aprons and five Simple Hats, 1 level toward comfortable's middle from either side, no
  slower drift, CS-188, CS-194); insulation kinds are item tags (CS-133); Felsic acts per piece (CS-135); dragon pieces give
  25% immunity each; metal floor 10 and no curio insulation (CS-166, CS-167).
- *Effects:* Warmed and Chilled (I from a meal, II from a Hearth, Boiler or Icebox, 2.5 levels) replace Cold Sweat's
  Warmth and Frigidness (CS-137); the soul sprout moves the body 10 points toward warm over 15 s (CS-195); no heat level
  slows (CS-217); sticky fluids (Create honey, chocolate, milk, slime) give Sticky I and II with fluid drag, fog and a
  per-fluid drip overlay, slime green included (CS-164, CS-200); soul fire damages at half fire's rate under a lowered
  soul flame overlay (CS-183).
- *Food numbers* (`temperature #174`, owner 2026-12-26): warm food gives Warmed, +15 body temperature up to 65; cold food
  Chilled, -15 down to 35; 3 minutes each (`[temperature.food]` `warm`, `cold`, `warmCap`, `coldCap`; a body already past
  the limit is left alone). No food changes the body at once: one without a time of its own gets the pack's. The Soul
  Sprout's 15 s pull, Spicy and the waterskin's direct change stay. Tooltips: "When consumed: +15 body temp, up to 65
  (3:00)", "-15 body temp, down to 35 (3:00)", Soul Sprout "+/-10 body temp toward 67.5 (0:15)" in place of Cold Sweat's
  own line (`TempTooltips`, `SproutTooltip`; Cold Sweat writes its line at the LOWEST priority, so ours is registered
  at LOWEST in client setup, after it). The `unit` setting's default is the 0 to 100 scale; since 1.4.0 the pack's
  `config/creativeatmosphere-client.toml` sets `gaugeUnit = "PACK"`, so the gauge beside the hotbar shows 0 to 100 too
  (ruling B146 of the build plan; it was Fahrenheit).
- *Season and weather:* a 3-day gradient and a day and night fluctuation (share 0.25) in `[temperature.season]`
  (CS-138, CS-174, CS-196); rain or snow is `Precipitation`, one bool per column with fixed height snowlines, pits and cave
  values (CS-197, CS-214; [weather.md](weather.md), [creative_elements.md](creative_elements.md)); every thunderstorm that snows is a blizzard,
  in every biome and season (CA-28); `terralith:rocky_mountains` snows through a Creative Worldgen biome modifier.
- *Sources:* heated water is a step value by distance (CS-163); the Cooking for Blockheads fridge cools waterskins to 30 at
  8 fixed times a day (CS-141); projectiles move the body 3 points (snowball) or 6 (ice ball, ice shard, stray arrow, falling
  icicle, a stray's icicle hit; Parched arrows warm) with throw cooldowns of 5 and 10 ticks (CS-198, CS-209).
- *Mobs:* flesh and heat mobs act at their scale level with the player's level effects (CS-201, CS-211); warm bugs have
  their own scale, no spawns below chilly and no frost damage, the cave centipede stays temperate (CS-202, CS-212); the
  sharp icicle is hidden and swapped for Immersive Weathering's icicle (CS-204).

## 8. In-game test suite

- [ ] **CSW-01 Load:** start the pack with the jar and configs -> no `cold_sweat` errors or `Failed to parse` in
  `logs/latest.log`; `config/coldsweat/` matches `configs_edited/`.
- [ ] **CSW-02 Cold damage:** survival, normal difficulty, no armor, frozen peaks at night, wait -> `/elementstemp` world
  freezing, body falls toward it; Chilly, then Cold, then Freezing in the inventory's permanent column; frozen hearts,
  then 1 heart every 3 s ("froze to death" if left); Cold Sweat's own gauges stay hidden.
- [ ] **CSW-03 Heat damage:** survival, no armor, Nether -> `/elementstemp` hot (82.5); Warm then Hot, view sway; at
  burning (Terralith's mantle caves, 95) heat blur, then 1 heart every 3 s; none while on fire
  or in lava; Fire Resistance stops the damage. A desert at noon in the wet season reads hot too.
- [ ] **CSW-04 Hearth:** build a closed room with a Hearth (no Smokestack through the roof: in Cold Sweat 2.4.5 a
  Smokestack chain is a pipe that lets the warm air out at its far end), fuel with coal, stand inside in a snowy biome ->
  it starts by itself and the room is warm (no Warmed effect in there, `temperature #136`); any redstone signal turns it
  off and its fuel stays (`temperature #41`). A space it reaches that is no room (over 2000 blocks, or a hole in the
  wall) -> Warmed II.
- [ ] **CSW-05 Sewing Table:** sew goat fur onto a diamond chestplate (the netherite upgrade takes diamond gear only; an iron chestplate has none) ->
  insulation tooltip; the sewn insulation survives the netherite smithing upgrade (r1217 run 1: sewing PASS, the iron chestplate row
  was the fault; fixed 2026-12-17, rerun in run 2).
- [ ] **CSW-06 Wetness:** stand in rain in a plains biome, then in Mid Winter over a plains or forest where it
  snows (CSW-21) -> wet in rain, not wet where it snows.
- [ ] **CSW-07 Seasons:** `/season set` to mid winter and mid summer in a temperate, a cold and a tropical biome; read
  `/elementstemp` -> temperate chilly then warm, cold biome cold then comfortable, tropical warm in the dry season and
  hot in the wet one (plan 2.3).
- [ ] **CSW-08 Freezing:** with D4 off, a frozen-tagged ocean and a temperate ocean in winter -> freeze as
  [weather.md](weather.md) says; ice melts at the throttled rate.
- [ ] **CSW-09 Ice drops:** break ice, packed ice and blue ice with a plain pickaxe and with silk touch -> vanilla drops
  (D5 off).
- [ ] **CSW-10 Goat fur:** kill a goat; shear a goat; dispenser-shear a goat -> only `wardrobe:goat_fur` drops, at the
  counts D6 sets; Cold Sweat goat fur armor crafts from it.
- [ ] **CSW-11 Sleep:** sleep with the body freezing (or burning), then once it is back to cold (or hot) -> refused with
  "You are too cold to sleep" ("too hot"), then allowed (CSW-216, CSW-65); time skip as in
  [creative_calendar.md](creative_calendar.md).
- [ ] **CSW-12 Hoglin hide:** kill hoglins, barter with piglins -> only `nethersdelight:hoglin_hide`; hoglin armor crafts
  from it; no leather from hoglins.
- [x] **CSW-13 Frost Immunity:** brew Mundane Potion + mint leaves, then + redstone -> Potion of Frost Immunity 3:00
  and 6:00 (Cold Sweat's Ice Resistance icon); awkward + soul sprout no longer brews anything; splash, lingering, tipped
  arrow and potion bucket forms exist; old Ice Resistance bottles, effects and the enchanted golden apple give Frost
  Immunity; powder snow does not freeze the drinker. Without Neapolitan: Fire Resistance + fermented spider eye. Client look
  CQ-CSW-13 (r1218a, mint and Mundane Potion brew it, no soul sprout tab; owner looks, [run doc](testing/scratch_run_2026-12-17.md) 9); server rows CSW-13 (13 checks) and SQ-ATM-62 (old bottles, effects and apples carry over) PASS. (`temperature #130`, CA-14, CA-32)
- [ ] **CSW-14 Waterskin:** fill, heat on a campfire and in a Boiler, cool in an Icebox, drink in the cold and the heat
  -> body temperature moves the matching way; empty waterskin returned.
- [ ] **CSW-15 No chameleon:** `/summon cold_sweat:chameleon` and a jungle search -> no chameleon joins the level;
  chameleon molt stays an item without a recipe (`temperature #62`, CS-116).
- [ ] **CSW-16 Soul stalk and lamp:** find soul stalk in the Nether, grow it with glowstone, eat a sprout -> cools; the
  Soulspring Lamp burns sprouts and cools only in the Nether.
- [ ] **CSW-17 Scale readout:** `/elementstemp` in plains at noon, mid spring, clear -> about 50 comfortable, shown as 0,
  20°C, 68°F, 293.2 K; set `unit` in creativeatmosphere-client.toml to each value -> the option saves and the
  Thermometer widget shows that unit.
- [ ] **CSW-18 Dimensions:** `/elementstemp` in the Nether (82.5 hot), in Biomes O' Plenty's visceral heap (67.5 warm)
  and in the End (17.5 cold) -> no time or weather share in any of them.
- [ ] **CSW-19 Weather:** plains in spring, `/weather rain` -> weather -15 (35); `/weather thunder` -> -30 (20); stand
  under a roof -> 0; desert, `/weather thunder` -> -15; snowy plains in a thunderstorm -> down to 0 at most.
- [ ] **CSW-20 Time of day:** plains, clear, `/time set noon` -> time 0; `/time set midnight` -> -15; `/time set 12000`
  -> about -7.5; under a roof or below y48 -> 0.
- [ ] **CSW-21 Rain or snow (CS-197):** plains in mid winter, rain: snow at every height from y48 up, day and night;
  mid spring at noon -> rain at every height below y320 (height never decides) and snow from y320 up; a taiga in mid
  summer -> rain below y192, snow from y192 up; desert never anything; a frozen biome snow everywhere. (`temperature
  #117`)
- [ ] **CSW-22 Underground:** in lush caves -> 67.5 (source cave); dripstone caves -> 32.5; an ordinary cave under
  plains in spring at y32 -> 32.5, at y-16 -> 40, at y-60 -> about 86 (source depth). Terralith fills
  nearly every column with a cave biome at y-60, and `/locate biome` may name a point that stores another cave: pick a
  moss or dripstone block with `/cdevtest spot ... biome=`, and read the depth values with `[temperature.underground]
  caves` cut to one entry (unlisted biomes go by depth); set `[temperature.underground]
  fromSurface = false`, `/cdevreload elements` -> the line reads y48.
- [ ] **CSW-23 Surface heights:** in a newly generated chunk `/elementstemp` shows a surface y near the ground (not
  the tree tops); restart -> the same value; in a chunk generated before this jar -> a value on first read, kept after a
  restart.
- [ ] **CSW-24 Body drift:** survival in frozen peaks with no armor -> `/elementstemp` body falls about 1.6 points a
  second (drift x1.56 with sky); full iron armor -> x0.60 indoors; full leather (warm clothing) -> x0.40; standing in
  snow speeds it x1.5; die -> body back to 50. Cold Sweat's thermometer shows the pack's world value in Celsius.
- [ ] **CSW-25 Level effects:** `/effect give @s creativeatmosphere:<level>` for each of the six (survival) -> the effect's
  inventory hover lists what it does (JEED); cold: slower attacks (attack cooldown), lower jumps (still clears a
  block), slower mining; hot: weaker hits; chilly: bow draws slower; freezing: sprint key does nothing; burning:
  sprinting works (CS-217); warm, hot and burning: no slowdown (F3 or a speed readout never below comfortable's speed);
  milk does not clear it; in creative the body effect is removed within a second.
- [ ] **CSW-26 Trade-off:** F3 or a speed readout at warm, hot, burning -> faster (5%, 10%, burning about Speed III with
  no 15% slowness under it, CS-217); take a fixed
  hit (a zombie) at chilly, cold, freezing -> 5%, 10%, 60% less; frost damage itself not reduced (which damage kinds count: CSW-252, CSW-253).
- [ ] **CSW-27 Hunger:** chilly or warm for 2 minutes -> hunger falls faster than comfortable; warm sprint-jumping costs
  more than at comfortable; burning sprinting costs the comfortable sprint hunger (jumping still 50% more, CS-217).
- [ ] **CSW-28 Peaceful and easy:** freezing on peaceful -> no damage; on easy -> damage stops at half a heart; hard ->
  can die.
- [ ] **CSW-29 Grace:** a new player in a fresh world -> no chat message (removed, owner, 2026-12-17); freezing does no
  damage for the grace hour but the effects show; leave and rejoin -> the inventory hover shows the minutes left; an
  existing player gets no grace.
- [ ] **CSW-30 Cold Sweat visuals:** cold -> shivering; freezing -> ice overlay at the screen edge; hot -> view sway;
  burning -> heat blur; comfortable -> none; Cold Sweat's body icon, readout and world gauge never show; the hotbar
  layout is vanilla.
- [ ] **CSW-31 HUD icon:** comfortable everywhere -> no icon; cold body in a cold place -> one cold icon between the
  hearts and the food bar (CSW-90); walk into a warm room while still cold -> two icons, cold with your skin's face,
  comfortable or warm with a globe; freezing and burning show the heart badge (CSW-213).
- [ ] **CSW-213 HUD art (client, owner's eyes):** cold body in a cold place -> one blank icon matching the cold icon
  of [final_preview.png](cold_sweat/final_preview.png); freezing and burning carry the heart badge at the top left;
  body and surroundings differing -> the body icon with your skin's face at the bottom right, the surroundings icon
  above it with the globe. (`temperature #26`, `#7`)
- [ ] **CSW-214 Perf bot immunity (server):** `/pbot spawn NAME` a perf bot in a freezing place (powder snow, ice spikes at
  night) for 60 s -> `/effect` list of the bot has no `creativeatmosphere:` level effect, its health stays full, no frost
  stage and no breath or frost particles on it; a real player beside it gets the cold level and damage.
  (`temperature #112`)
- [ ] **CSW-215 Capture player immunity (client pair):** a capture client (run_captures.py) on a scratch server with
  Creative Devtools, standing in a freezing place -> no level effect, no damage, no particles on it; the same server
  without Creative Devtools -> the capture player is cold as usual. (`temperature #112`)
- [ ] **CSW-216 Sleep at hot and cold (server):** body hot (`/effect give @s creativeatmosphere:hot`) -> a bed at night
  lets you sleep; cold the same; freezing and burning -> refused. (`temperature #42`, CS-123)
- [ ] **CSW-217 Level swap cooldown (server):** cold body, `/gamemode creative` then back to survival within 5 s -> the
  cold effect comes back at most 9 s after the last swap, not at once; the body value moves once every 3 s (watch
  `/elementstemp` body: steps of 3x the per-second step). (`temperature #52`, CS-136)
- [ ] **CSW-218 Dragon pieces (server):** in a burning place (95) with 1, 2, 3, 4 dragon pieces (or dragon-scale sewn
  pieces) -> `/elementstemp` target about 83.75, 72.5, 61.25, 50. (`temperature #54`, `#70`, CS-129, CS-131, CS-132)
- [ ] **CSW-219 Metal floor and curios (server):** full iron set at 8 -> target 8 (metal never below 10 by itself, and not at all below it),
  at 20 -> 10, at 32.5 -> 17.5; a Cold Sweat insulating curio (charm slot) -> target unchanged. (`temperature #8`, `#54`, CS-166, CS-167)
- [ ] **CSW-220 Prismarine and rain (server):** in rain, full prismarine set -> the world value keeps its rain line (same
  as bare); wetness after 60 s is lower than bare. (`temperature #54`, CS-169)
- [ ] **CSW-221 Clothing families of CS-167 (server):** server start -> the untagged-armor warning no longer lists chef's
  hats, earmuffs, goggles, the tiny potato, durian helmet, glider, backpacks, powerpack, farmer's hat or Wardrobe
  aprons (only the Power Grid portable battery). (`temperature #50`, CS-167, CS-188)
- [ ] **CSW-222 Smokestack placed later (server):** place a fueled Hearth, wait 10 s, then place its smokestack -> the
  Hearth lights (`lit=true`) and warms players in range; break the smokestack -> it stops. Same for an Icebox.
  (`temperature #41`, `#58`, CS-173)
- [ ] **CSW-223 Affected by wetness and sticky (client):** wet from water, hover the HUD icon in the inventory ->
  "Affected by: ... wetness"; standing in a sticky fluid -> "... sticky". (`temperature #53`, CS-137)
- [ ] **CSW-224 Visor helmet gone:** JEI search "visor" -> no Create: Dreams & Desires visor helmet and no recipe
  making one; `/give @s create_dd:visor_helmet` still works (the item stays registered, hidden). (`mod-integration
  #168`, CS-131)
- [ ] **CSW-225 Insulation kinds are item tags (server):** hold white wool, `/kubejs hand` -> its tags list
  `creativeatmosphere:insulation/wool`; hold leather -> `creativeatmosphere:insulation/leather`; `insulationKinds` in
  `creativeatmosphere-common.toml` names no insulator items (blank fourth field). The sewing table still sews 2 wool into
  leather boots (CSW-71) and the JEI sewing tab still shows every kind (CSW-74). (`temperature #55`, `#56`, CS-133)
- [ ] **CSW-226 Comfortable equipment and leather (server):** a Wardrobe leather apron, brewing apron or fishing apron
  plus a Simple Hats explorer hat (or fez, fishing hat, bandana, dyeable bandana) in a snowy plains at night ->
  `/elementstemp` target 7.5 above the bare one (two pieces of a 15-point full set), never past 50; in a desert at noon
  -> 7.5 below the bare one, never below 50. Full leather in the snowy plains -> 22.5 above the bare one, never past warm's
  hot edge (75, CS-194), and in the desert no cooling (leather is warm clothing for chilly weather again, CS-194); a chef's
  hat and the Vinery apron act like leather. JEI on leather boots -> the "Warm clothing" page lists leather with the
  robes and earmuffs; JEI on a Wardrobe apron -> the "Cool clothing" page names comfortable equipment's pull.
  (`temperature #106`, CS-188, CS-194)
- [ ] **CSW-227 Warmed and Chilled II from the Hearth (server):** by a fueled Hearth in the cold -> effect Warmed II,
  no Cold Sweat Warmth; eat a warm soup there -> Warmed II stays; walk out of range -> Warmed I (the meal) runs out its
  3 minutes. An Icebox in a desert -> Chilled II. (`temperature #102`, CS-137, CS-195)
- [ ] **CSW-228 Soul sprout (server):** in the Nether with the body at 95 (`/elementstemp`), eat a soul sprout -> no Chilled;
  the body falls about two thirds of a point a second for 15 seconds (CS-195), 10 points in all on top of its drift,
  never at once; in a snowy plains with the body at 20 -> about 30
  after 15 s; at 62 -> stops at 67.5 (warm's middle, not past it); a second sprout within the 15 s adds its 10 points
  and the 15 s start again (two in a row in the Nether: 95 -> about 75). The surroundings do not take the points back
  while the pull runs; after it the body drifts home as usual. (`temperature #102`, CS-137, CS-195)
- [ ] **CSW-229 Felsic per piece (server):** in a freezing place (5) with one Felsic helmet -> `/elementstemp` target a
  quarter closer to chilly's cold edge (25) than with a manasteel helmet; two pieces -> half; a full set
  reads 50, the same as netherite (Felsic is in the epic armor family; owner, 2026-12-23), and the body never falls below
  25. (`temperature #57`, `#90`, CS-135)
- [ ] **CSW-230 Season gradient and day fluctuation (server):** temperate plains at y70, `/time set` to the third
  day before Early Summer (Serene Seasons `/season set`; the day before reads about 7.3 above 50, CS-138),
  `/elementstemp` at noon -> base about 1.5 above 50 plus the day
  fluctuation; at midnight the base reads the next day's value; step 4 days on -> 67.5 plus fluctuation; the
  fluctuation changes at dawn and at dusk and stays under 4.4 points at 50 (share 0.25, CS-196); in Mid Winter the
  base never reads above 24.9 and it snows from y48 up (`temperature #65`, `#66`, `#107`, `#108`).
- [ ] **CSW-231 Projectile temperature (server):** body at 50 (`/elementstemp`), hit by a snowball -> 47; by an ice ball
  or an ice shard -> 44; by a stray's arrow at 20 -> 17.5; body 5, a snowball -> stays 5; body 40, a Parched's arrow
  -> 46; an Immersive Weathering icicle falling on the head at 50 -> 44; a stray holding an icicle (Immersive
  Weathering's) hitting in melee at 50 -> 44, the same stray's hit while the player blocks with a shield -> no change
  (CS-209). Throwing snowballs as fast as possible -> one
  every 5 ticks (the hotbar slot shows the cooldown sweep); ice balls one every 10 ticks (`temperature #104`, CS-198).
  An ice shard hurts only when a living mob or player threw it: summoned by hand it needs an `Owner`.
- [ ] **CSW-232 Soul fire overlay (client, user check):** see testing/user_checks.md (`temperature #73`, CS-183).
- [ ] **CSW-32 Inventory hover:** open the inventory, hover the icon -> body and surroundings levels and the Thermometer
  hint; put Cold Sweat's Thermometer in the inventory or the charm slot -> numbers in the client unit and the
  acclimation (drift speed) line.
- [ ] **CSW-33 Breath and sweat:** chilly -> a puff in front of the face every 2 s (third person); warm -> a drip every
  2 s; hot -> every half second.
- [ ] **CSW-34 Frost overlay:** fall into powder snow 2 blocks deep, or sink into a deep snow pile -> frost on feet, then
  hands, then shoulders by depth; climb out -> it stays about 15 s; get warm -> it melts at once; take off a boot -> it
  clears; with and without armor it sits flush, not bulging; a second player sees it.
- [ ] **CSW-35 Wire Thermometer:** Power Grid's Thermometer block shows as "Wire Thermometer" in JEI, its tooltip and as
  a display source; Cold Sweat's Thermometer is still "Thermometer".
- [ ] **CSW-36 Armor families:** `/elementstemp` in a desert at noon (hot) and a snowy plains at night (cold), each with
  no armor, full iron, diamond, netherite, Botania manasteel, leather, Wardrobe snowy, Wardrobe desert, Immersive
  Armors slime and wooden, a sombrero, full dragon; hover the HUD icon -> the target line: iron about -15 in heat and
  in cold not below the freezing edge, diamond -30; netherite pulls 30 and manasteel 45 toward comfortable and stop
  there; leather +22.5 in cold, up to warm's hot edge, nothing in heat (CS-194), snowy +37.5 never into burning; desert -22.5 in heat; sombrero
  cools in the desert only; dragon keeps comfortable. Next to a lit furnace or lava in full iron the source adds about a
  third of the heat it adds without armor. (`temperature #54`, `#64`)
- [ ] **CSW-37 Cosmetic slots and partial sets:** iron worn with leather in the Cosmetic Armor slots -> leather counts
  (the cosmetic slot overrides); 2 netherite pieces in the desert -> half of the full set's pull. (`temperature #70`)
- [ ] **CSW-38 Insulation:** sew goat fur into an iron chestplate at the Sewing Table -> the clothing line in the cold rises
  by about 0.6 per point, never past comfortable; hoglin armor cools in the Nether. (`temperature #8`)
- [ ] **CSW-39 Felsic:** full Felsic set -> no Fire Resistance; in a frozen peaks night the body never falls below
  chilly (`/elementstemp`); in the Nether it acts as epic armor (3 levels toward comfortable) and heat damage still
  hurts at burning. (`temperature #90`, `#59`)
- [ ] **CSW-40 Hearth, Boiler, Icebox (they run by themselves; `temperature #41`):** stand by a fueled Hearth in the cold
  -> the surroundings move toward comfortable and the body follows; Icebox with one Smokestack on top in a desert -> cools (without one it only chills
  its slots); no potion goes into the Hearth; clay and clay balls
  are no fuel; hover coal, blaze rod, snowball, blue ice -> "Fuel: Hearth 55 heat, Boiler 55" style line. (`temperature
  #18`)
- [ ] **CSW-41 Waterskin and soul sprout:** drink a hot and a cold waterskin, pour one over the head -> the pack's body
  value (`/elementstemp`) jumps; eat a soul sprout -> no effect icon, the body moves toward 67.5 over 15 s (CSW-228),
  from above as from below; its tooltip reads "When consumed: +/-10 body temp toward 67.5 (0:15)"; the empty waterskin
  comes back; Cold Sweat's own body readout stays 0. (`temperature #18`, `#19`, `#102`)
- [ ] **CSW-42 Food:** in the cold eat a stew -> Warmed (3:00), the body +15 (never past 65) while it lasts; in a
  desert eat ice cream -> Chilled, -15 (never past 35); eat blazing chili -> Spicy: the body rises to hot, hot penalties
  (slowness, mining fatigue, sway, sweat, hunger) gone, speed bonus kept; at burning heat damage every second, on fire
  too. Tooltips "Warm food", "Cold food", "Spicy food" with "When consumed: ..."; JEI pages. (`temperature #19`, `#174`)
- [ ] **CQ-CSW-251 Food warmth lines:** hover a warm meal, a cold one, a spicy one and the Soul Sprout -> "When consumed:
  +15 body temp, up to 65 (3:00)", "-15 ... down to 35", Soul Sprout "toward 67.5 (0:15)"; no Cold Sweat line of its own.
  (`temperature #174`)
- [ ] **CSW-43 Acclimation:** spend 3 in-game days in a desert with a Thermometer -> "Acclimation: +6, used to heat" (about 6: the target is share 0.5 x the distance from the comfort center, capped at 10; `ClothingRules.acclimationTarget`),
  the hot level reads warm; die -> kept; go to a snowy biome -> it moves back. (CS-59, CS-65)
- [ ] **CSW-44 Warm and Cool clothing tooltips:** hover leather boots -> "Warm clothing" and "Works in a cosmetic armor
  slot"; iron and diamond pieces -> "Cool clothing" and the cosmetic line; netherite and Felsic pieces -> "Temperate
  clothing" (`temperature #121`, owner, 2026-12-14; echo and dragon pieces not read in r1218); a straw
  hat (sun hat) -> "Cool clothing"; JEI (U) on iron boots -> the Cool clothing page. (`temperature #28`)
- [ ] **CSW-45 Deep snow frost:** spawn on top of a 2-block (16-layer) pile and let the player settle before reading.
  No armor -> sinks to depth 8, the powder snow frost overlay grows, then freeze damage; leather boots only -> stands
  on top, no frost (boots stand on a pile); boots, crouching under the surface at depth 8 -> freezes until leggings
  are on too; 4-block pile, sunk -> all four needed. Powder snow 1 block deep: boots and leggings enough; 2 blocks: all four.
  A zombie with one leather piece does not freeze; a tamed wolf is slowed but takes no freeze damage; a goat stands on
  top. Warm boots on top of a pile -> no frost until crouching under the surface. (`blockrunner #29`)
- [ ] **CSW-46 Water and wetness:** stand in water in a temperate biome (plains) in spring, then step out -> surroundings chilly while in
  it, wet after (Thermometer hover); wait in the sun -> dries in about 3 minutes; in rain -> wet up to half; light a
  campfire 3 blocks under the water -> the water reads warmer; a full Create diving set -> never wet; use a sponge while
  wet -> dry, wet sponge given. In the Nether dries twice as fast; in the End never. A river takes the season type of the nearest land (adaptive), so a river by a desert or jungle has warm water and may have no rain; that is intended (`temperature #44`). (`temperature #11`, `#12`, `#44`)
- [ ] **CSW-47 Heat sources:** in a chilly plains winter, stand 1, 3 and 6 blocks from a lit campfire, then put a stone
  wall between -> warmer close, less behind the wall, nothing at 6; unlit campfire, idle Blaze Burner -> nothing; a lava
  pool -> hot; blue ice in a warm room -> cooler; a burning zombie and a fueled furnace minecart warm you; a Create tank
  with one lava bucket warms only near its bottom, a full one all along; a hot Power Grid device warms. WTHIT on a lit
  campfire -> "Heat: Hot (83)". (`temperature #13`, `#14`, `#15`)
- [ ] **CSW-48 Waterskins and cauldrons:** fill a waterskin in a desert river and in a snowy one -> drinking the first
  warms, the second cools (at most 20 points); fill a cauldron with a hot skin and a cold bucket -> a skin filled from it
  is in between; in the Nether a cold skin brings burning back to hot, no lower; a hot skin in the hotbar in the cold
  warms the surroundings a little; pour one over the head -> wet at its temperature. (`temperature #10`)
- [ ] **CSW-49 Lava, soul fire, sticky, washing:** step into lava with Fire Resistance -> hot at once, burning after a
  second; stand in soul fire -> never set on fire, heat damage at half fire's rate (CSW-85), pulled toward warm and no
  further; hover a soul torch -> "Endothermic"; near a soul campfire in a desert or the snow -> pulled toward warm. Swim
  in honey or chocolate and leave -> Sticky for 30 s or until water (CSW-87); a Create fan washing stream wets you. (`temperature #16`,
  `#36`, `blockrunner #32`, `temperature #13`)
- [ ] **CSW-50 Heat-treated glass:** see user_checks CSW-50 (sparkle, recipe 8 glass + 1 diamond grit, drops itself).
  (`temperature #35`)
- [ ] **CSW-51 Soul fire drawn down:** see user_checks CSW-51. (`temperature #36`)
- [ ] **CSW-52 Glass near heat:** see user_checks CSW-52 (fire or magma on a face -> dirty glass; lava within 2 ->
  shatters into shards; tinted and heat-treated glass stay). (`temperature #34`)
- [ ] **CSW-53 Keg on the new scale:** a keg in a comfortable room, then beside a lit campfire, then in a snowy biome ->
  WTHIT "Temperature: Comfortable (50)" then Warm, then Cold, and "Keg speed" between 75% and 125%; a beer needing
  cold ferments only in the cold. (`temperature #15`)
- [ ] **CSW-54 Animals and pets:** in a snowy plains at night, `/summon` a chicken, a cow and a tamed wolf (or a tamed
  cat) and keep them in the cold: the chicken stops breeding, then is slowed; animals feel height (owner R8, 2026-12-14;
  their spawn acclimation covers the spawn height) and the 1 level pull toward their range no longer stops freezing (3
  or more levels too cold is freezing, R11); a freezing small animal loses a heart every 10 s only in a frozen biome
  (`creativeatmosphere:temperature/animal_frost`: frozen oceans and river, ice spikes, frozen and jagged peaks, snowy
  slopes, Terralith frozen cliffs and glacial chasm) or in or on a frost block (powder snow, permafrost); a parrot freezing
  in the snowy plains is not hurt, one on permafrost is; the cow only slows and stops breeding at +2; the tamed pet slows
  but never takes damage. A cow that spawned in the snowy plains (not summoned elsewhere) stays fine (spawn
  acclimation). Rewritten 2026-12-18 (`temperature #132`). (`temperature #9`)
- [ ] **CSW-55 Water mobs:** a cod in a frozen ocean and a tropical fish moved into it with a bucket -> the tropical
  fish reads the frozen water against its warm ocean spawn water and carries a cold-side `creativeatmosphere:` level
  effect, the cod in its own water none (owner R18, 2026-12-14, `temperature #110`; built 2026-12-18: a fish saves its
  spawn water at its first reading in water and a fish bucket carries it); never damaged; heated water still acts
  (CSW-86); out of the water they read the air. (`temperature #9`)
- [ ] **CSW-56 Villagers:** a new snowy village -> most villagers wear leather boots, some a leather chestplate or
  leggings; a dressed head is an armor helmet (leather or goat fur) 20% of the time (owner ruling R2, 2026-12-13,
  `temperature #118`), else a hat or hood (Snowy Hood, Snow Fox Hat); other slots keep the CS-176 rates (drawn only with MCA); none take frost damage on a blizzard night. A desert villager moved by
  boat into a snowy biome at night is slowed and stops breeding; a pillager or witch spawned in a desert (acclimated to
  it, 30 points) and moved to the same spot at night loses a heart every 10 s once it reads freezing (a witch drinks
  a Healing potion when hurt, so it shows the freezing level effect but keeps its hearts); one spawned in
  the snowy village is acclimated and takes none (CS-75). Read the pad temperature and acclimation readouts first.
  (`temperature #22`, `#48`)
- [ ] **CSW-57 Undead:** a skeleton in a snowy biome at night -> cold level effect, arrows scatter wider; cold for 1
  minute or freezing for 10 s -> turns into a stray with the stray sound; a skeleton hot for 1 minute (or burning
  for 10 s) turns into a Parched (Frostbitten Backport, `creative-split #7`). A zombie in a desert at
  noon -> hot level effect; hot for 1 minute or burning for 10 s (lava nearby or a hot source) -> turns into a husk and
  is no longer on fire; cold for 1 minute or freezing for 10 s -> Frostbitten. (`temperature #21`, `#82`, CS-76)
- [ ] **CSW-58 Nether mobs:** bring a blaze to a snowy plains (spawn egg): it is very slow and weak and loses 2 hearts
  every 5 s at cold, 2 hearts every 2.5 s at freezing (a snowy plains winter night: dead in about 12 s); in the Nether it
  is fine. Piglins and flesh mobs act at their scale level with the player's level effects: CSW-234. (`temperature #23`,
  `#45`)
- [ ] **CSW-59 Slimes and magma cubes:** a slime in a cold biome jumps half as high, at freezing not at all; beside a
  lava pool (burning, 30% a minute; watch 5 big slimes for 2 minutes, or set `splitBurning = 1.0`) it jumps higher and
  splits into two smaller slimes with no death puff (`temperature #48`: 2400 ticks of one hot slime was a 19% chance). A magma cube in
  the Overworld at comfortable jumps half as high; frozen, a big one takes damage, the smallest does not. (`temperature
  #24`)
- [ ] **CSW-60 Creepers and bugs:** let a creeper explode beside you in a snowy biome at night and in a desert at noon
  -> the same damage, knockback clearly weaker in the cold and much stronger in the heat. A spider in a snowy biome is
  slowed and weak and takes no frost damage (CSW-235); the same spider deep underground below a desert reads the desert,
  not the depth. (`temperature #25`)
- [ ] **CSW-61 Water below ice:** in a snowy plains or frozen river at freezing (`/elementstemp` reads 10 or less at
  the water), a pond with surface ice -> the water below freezes downward (`/gamerule randomTickSpeed 300` to watch
  it; at 3 each block takes about 4.6 min once allowed); at cold (11 to 25) the surface ice stays but the water below
  it stays liquid, and ice below the top touching that water thaws; an ocean's ice never grows down; a torch or lit
  campfire beside the water keeps it liquid. Waterlogged stairs under the ice stay. (`temperature #17`, `#84`, CS-79)
- [ ] **CSW-62 Water under a roof:** a covered pool (stone roof, no ice) in an ice spikes biome in winter -> every
  block of it freezes over time, not only next to ice; the same pool in a plains in summer stays water. In a cold
  biome where `/elementstemp` reads 11 to 25 the covered water stays liquid and its ice thaws. (`temperature #17`,
  `#84`, CS-80)
- [ ] **CSW-100 Open water at cold:** a pond open to the sky where `/elementstemp` at the water reads 11 to 25 (a
  cold biome's spring or a mountain) -> its top layer freezes, deeper water does not; above 25 that top ice touching
  water thaws back; leaves above the pond count as a roof (freezes only at 10 or less). (`temperature #84`, CS-79,
  CS-81)
- [ ] **CSW-63 Frozen ocean patches:** a frozen ocean with open water between icebergs -> the open water closes over
  slowly from its edges (much slower than vanilla's sheet), never all at once. (`temperature #17`)
- [ ] **CSW-64 Plains and forest seasons:** `/elementstemp` in a plains, a forest and a meadow at the surface -> the
  climate reads temperate (not seasonless): chilly in mid winter, comfortable in spring and autumn, warm in summer; no
  spring snow over plains below the height snow line; a river or beach column next to them reads the same type.
  (`temperature #39`, `#60`)
- [ ] **CSW-65 Sleep when chilly or cold:** body temperature chilly or cold (snowy taiga at night, no armor, `/elementstemp` to check)
  -> a bed lets you sleep; at freezing it refuses with the pack's cold message (not Cold Sweat's). (`temperature #42`,
  CS-123)
- [ ] **CSW-66 Goat and hoglin drops:** kill 20 goats -> each drops 1 to 3 Cold Sweat goat fur and no Wardrobe goat
  fur (also when killed by a mob or in a hopper trap); kill 20 adult hoglins with a sword -> 1 hoglin hide each and no
  leather (baby hoglins drop nothing); 20 adults with a knife -> about 1.5 hides each; JEI lists both hoglin hide -> leather ways (crafting 1 -> 2, knife
  cut 1 -> 4). (`temperature #40`)
- [ ] **CSW-67 Warmth and Frigidness:** stand by a fueled Hearth in a cold biome with no armor, in a space that is no room
  (a missing wall block; in a room the room itself is heated, `temperature #136`) -> Warmed II is on and the target is 2.5 levels (37.5) warmer, never past warm; an Icebox in
  a desert -> Chilled II, 37.5 cooler, never past chilly. (`temperature #58`, `#41`, `#102`)
- [ ] **CSW-68 Drift speed:** with `/elementstemp` once a second, no armor in a cold river -> the body moves about 1.5x
  the dry speed; set on fire in a warm biome -> it reaches burning within seconds, in lava faster still; in powder snow it
  falls fast but slower than on fire; a full set of any armor slows it 40%, of leather or fur 60%. (`temperature #67`,
  `#59`)
- [ ] **CSW-69 Prismarine:** full Immersive Armors prismarine set, stand in cold water and in the rain -> the water and
  rain lines change the surroundings by nothing; two pieces -> half. (`temperature #54`)
- [ ] **CSW-70 Untagged armor warning:** start a server -> `logs/latest.log` has one `[creativeatmosphere] [temperature]`
  line: either every armor item is in a temperature family, or a warning listing the untagged ones. (`temperature #50`)
- [ ] **CSW-71 Sewing table sews like an anvil:** right-click Cold Sweat's sewing table -> the pack's menu opens on the
  same background. Leather boots top left, 1 white wool bottom left -> no result; 2 white wool -> insulated boots on
  the right, hover shows "Insulated with White Wool"; take them -> the boots and 2 wool are used. An iron chestplate
  takes 4 wool. Leather boots with leather, goat fur boots with goat fur, a dragon chestplate with any insulator, and
  elytra -> no result. (`temperature #56`, `#55`)
- [ ] **CSW-72 Unsewing:** put the insulated boots from CSW-71 into the empty right slot -> plain boots and 2 white wool
  show on the left; take the wool -> the boots stay top left, the right slot empties; put another pair back and take
  the boots instead -> 2 wool stay. Boots sewn with 2 feathers -> unsewing gives 2 feather fluff, which sews again.
  Close the menu at any step -> nothing is lost or doubled. (`temperature #56`, CS-113)
- [ ] **CSW-73 Insulation kinds on the body:** no armor in a snowy taiga at night, note `/elementstemp` target; wear four
  iron pieces each sewn with wool -> the target rises by 0.75 levels (11.25 points) more than plain iron; in a desert
  at noon the wool does nothing and plastic-sewn pieces cool by 1.75 levels; four dragon-scale pieces -> the target sits
  at comfortable's middle. (`temperature #55`, CS-132)
- [ ] **CSW-74 JEI sewing tab:** press U on white wool -> a "Sewing Table: Insulation" tab with the sewing table as
  catalyst: armor top left cycling with the insulated piece on the right, 2 wool (4 on the chestplate page), "Cold
  insulation: 0.75 levels for 4 pieces, 0.19 each"; the feathers page says unsewing gives back Feather Fluff; leather
  armor is not on the leather pages and no dragon armor is on any page. Cold Sweat's own sewing tab shows no recipes.
  (`temperature #51`)
- [ ] **CSW-75 Temperature tooltips:** pack config `tooltipStyle = "exact"`, client unit F. Hover an iron helmet ->
  "[-5.4°F body temp while warmer than 10.4°F]"; leather boots -> "[+10.1°F body temp while colder than 104°F]" (CS-194); a Wardrobe leather apron -> "[6.8°F toward 68°F]" (comfortable equipment, CS-194); Wardrobe snowy boots -> "[+13.5°F body temp while colder than 194°F]"; a netherite
  chestplate -> "[10.8°F toward 68°F]"; an elytra, a cardboard piece and a wardrobe hat -> "[no temperature effect]"; a
  dragon piece -> "[immune to temperature]"; a Felsic piece also says "[25% less cold below 32°F]" (per piece, CS-135);
  white wool -> "Sewn into armor, per piece: [+4°F body temp while colder than 68°F]"; a wool-sewn piece shows "Insulated with White Wool" and the
  same share on an indented line under it; a warm food -> "When consumed: +15 body temp, up to 65 (3:00)". Set `simple` on the server and rejoin -> the same items read
  raises, lowers, keeps comfortable. (`temperature #57`, CS-117, CS-135)
- [ ] **CSW-76 Thermoweave and no chameleon:** JEI search `thermoweave` -> Thermoweave Fiber, Helmet, Chestplate,
  Leggings, Boots (old chameleon art until the owner's texture); no chameleon spawn egg; `/summon cold_sweat:chameleon`
  -> nothing appears; a world with a saved chameleon loads without it. (`temperature #61`, `#62`)
- [ ] **CSW-77 Silk recipe:** JEI on Wardrobe silk -> 6 string make 2 silk (not 4); the silkworm tray and silverfish
  drops still give silk. (`temperature #89`)
- [ ] **CSW-78 Level effects event-driven:** stand in a cold place until Cold; drink milk -> it stays; `/effect clear @s`
  -> back within a minute; walk between chilly and cold spots quickly -> the level swaps at most once every 5 s; switch
  to creative -> the effect goes at once, back to survival -> it returns after the 9 s swap cooldown (CS-136); rejoin -> same level as before
  (body saved); `/effect give @s creativeatmosphere:freezing 30` -> `/elementstemp` body in freezing's middle and the
  effect stays past 30 s. (`temperature #52`, CS-106, CS-136)
- [ ] **CSW-79 Level effect display:** at Cold, open the inventory -> no Cold entry in the vanilla effect list and no
  top-right effect icon, only the pack's temperature widget; hovering it adds "Affected by: armor, insulation,
  wetness, sticky, heat or cold nearby, acclimation" with those that apply. (`temperature #53`, CS-137)
- [x] **CSW-80 Spicy:** eat a spicy food -> Spicy (30 s) only, no Heat Immunity; half a heart every 3 s (5 hearts over
  the 30 s) through armor and a raised shield, the first after 3 s; fire, lava and heat do no damage meanwhile and
  nothing is doubled; the body warms to mid hot by its end and is never lowered; hovering the food reads "[Spicy 30 s:
  costs 5 hearts, warms to hot; fire does not hurt]"; dying of it reads "burned up from the inside". PASS 2026-12-17 (r1218b, CSW-80; the
  fix: Blazing Chili and its can no longer give their own Fire Resistance); the client tooltip look CQ-CSW-80 is the owner's. (`temperature #130`, CA-15, CA-16, CS-118)
- [ ] **CSW-81 Snow line region and season blend:** in a plains, `/elementstemp` in Mid Spring at y50 and y64 -> the same
  height value (the region y48 to y64 reads its average), the height table again above y64; in Mid Winter at noon the
  value is 24.9 (cold, just under cold's edge) and it snows from y48 up (CSW-237); over the 3 days around a sub-season
  change the base moves in steps once a day, not in one jump (CSW-230); `[temperature.season] dayFluctuation = false`
  -> no day or night fluctuation on the value. (`temperature #65`, `#66`, CS-48, CS-49)
- [ ] **CSW-82 Ice marsh:** Terralith ice marsh -> the Serene Seasons HUD shows the season (not "Frozen"), it rains in
  summer, and snow builds to 3 to 6 layers in winter (not 12 to 18). (`temperature #63`, CS-119)
- [ ] **CSW-83 Walls stop drying:** soaked, stand 2 blocks from a lit furnace with a stone wall between -> `/elementstemp`
  still shows the furnace's pull (halved) but wetness falls at the speed of the room without it; remove the wall ->
  it dries faster. (`temperature #72`, CS-68)
- [ ] **CSW-84 Machine heat:** beside a formed, running Immersive Engineering coke oven -> pulled toward 75, blast furnace
  82.5, a running arc furnace 90 (nothing while idle or unformed); a PneumaticCraft vortex tube running -> its cold or
  hot side, whichever is further from ambient, pulls toward its own temperature; a heat sink at ambient does nothing; a
  lit Creative Delight oven, Quark or keypad furnace -> 75. (`temperature #91`, CS-68, CS-139)
- [ ] **CSW-85 Soul fire:** step into soul fire -> never set burning (no fire left after stepping out), a lowered blue
  soul fire overlay in first person instead of the fire overlay, damage reads as a hot floor ("discovered the floor
  was lava"), Fire Resistance (shown as Fire Immunity) stops it; the body still cools toward warm. It hurts 1 health a second, half the rate of fire (CS-140): with
  `naturalRegeneration` off 100 ticks cost about 5 health; at 0 health NumaRevive downs the player for 30 s, then the
  death message comes. (`temperature #73`, CS-70, CS-140)
- [ ] **CSW-86 Heated water:** swim beside a magma block -> `/elementstemp` water burning; one block further hot, 2 to 3
  further warm; water with 1 stone block over lava hot, 2 to 3 blocks warm, 4 not heated; a cod in the burning water
  gets hot or burning effects. (`temperature #77`, CS-74)
- [ ] **CSW-87 Sticky fluids and blocks (CS-164):** swim in Create honey at comfortable -> `/elementstemp` target
  reads the fluid's heat (67.5 by default) with no slime warming on top; movement through it about lava's speed,
  sprint swimming works, the view murky like lava; drink a Sugar Rush food -> it moves as water and the view clears,
  tinted honey. Climb out -> effect Sticky II (full sticky) for 30 s: target as with slime leggings and boots worn,
  walking on stone 0.6x, no full-block jump, normal speed in the air; on a honey block (slower by itself) no extra
  slowdown; stand in it with the head out, or touch a honey or slime block -> Sticky I (half, as slime boots); a
  full slime set plus Sticky adds nothing; water or rain clears it. A cow and a zombie walking through honey get
  Sticky and slow down; a slime and the Wither never get it. (`temperature #74`, CS-71, CS-164)
- [ ] **CSW-233 Sticky drips (client, user check):** see testing/user_checks.md (`temperature #74`, CS-164).
- [ ] **CSW-88 Supercooled water:** a waterskin filled with water below 0 C (frozen biome) -> tooltip "Supercooled: ...";
  put a normal waterskin in a Cooking for Blockheads fridge, open it, wait 5 minutes, open it again -> the skin reads
  supercooled; drink it below warm -> Freezing 10 s and soaked with freezing water; drink one at warm body -> soaked,
  no Freezing. (`temperature #88`, CS-141)
- [ ] **CSW-89 Kegs and Vinery on the new scale:** a keg fermenting a long recipe at comfortable; light a campfire beside
  it just after the start -> WTHIT heat rises within 4 s but the speed line keeps the old value until the ferment
  passes a quarter, then changes; `kegHeatReads = 1` in `brewinandchewin-common.toml` -> the speed holds for the whole
  ferment. Keg item tooltip and Vinery wine rack tooltip end with the "takes time" line. A wine rack in a cold spot
  (`/elementstemp` cold) shows the cold rate; warm the spot -> the stored bottle's rate changes at the next aging day,
  not before. Headless: `tools/test_brewing_heat.sh` (CSW-H34). (`temperature #75`, CS-73)
- [ ] **CSW-90 HUD icons:** at cold body in a cold place -> one blank 16 px icon centered between the hearts and the
  food bar, on the hearts row; warm up the body with a campfire until body and surroundings differ -> the body icon
  (head mark) stays there and the surroundings icon (globe mark) sits right above it; with absorption hearts (two
  heart rows) the pair does not move; no number on either. Hover them in the inventory -> the level lines. Reach hot
  body -> Cold Sweat's heat vignette; burning -> its heat fog as well. (`temperature #68`, CS-58, 11.1, CS-143)
- [ ] **CSW-91 Thermometer widget:** a Thermometer in the hotbar -> Cold Sweat's gauge right of the hotbar with a
  whole number in F (pack config); move it to the main inventory -> gone; offhand or a Curios slot -> back. Borders:
  comfortable gray, chilly plain blue, cold small icicles, freezing large icicles, warm plain orange, hot medium
  flames, burning large flames. `gaugeUnit = "PACK"` in creativeatmosphere-client.toml -> 0 to 100; `gaugeMode =
  "DISTANCE"` -> signed, 0 at the middle of comfortable. Left-handed main arm -> left of the hotbar. Headless:
  CSW-H35 in `tools/test_temperature.sh`. (`temperature #69`, 11.1, CS-143)
- [ ] **CSW-92 Frozen mobs:** a stray, a snow golem and a Frostbitten in a snowy plains at night -> no level effect, no
  frost damage; the same in a plains at noon (comfortable) -> hot level effect (slower, weaker hits); in a desert at
  noon -> burning level effect and a heart every 10 s. A cod in a frozen ocean is unaffected; a cod in water over
  magma (burning water) gets the burning effect and stops breeding. Headless CSW-H36. (`temperature #76`, CS-74)
- [ ] **CSW-93 Mob level effects:** a zombie (spawn egg) at cold -> the cold level effect (slower, slower attacks, lower
  jumps; WTHIT or `/data get entity` shows `creativeatmosphere:cold`); at freezing -> no sprinting and a heart every 10 s
  (read within 10 s, or with `[temperature.mobs] convertExtremeTicks` raised: after that it turns Frostbitten, a frozen
  mob with no effect);
  in a desert at noon -> hot (weaker hits), burning -> heat damage; no breath or sweat particles on mobs. A creeper at
  cold acts chilly, at freezing cold, at burning comfortable (knockback table unchanged). The mob must stand in the open: under a roof, or with its feet
  inside a block, the value is half a level nearer to 50 and the extremes are not reached. Headless CSW-H16, CSW-H36.
  (`temperature #78`, `#79`)
- [ ] **CSW-94 Mob acclimation and clothes:** a new desert village -> some villagers wear Wardrobe desert boots,
  chestplate or leggings (savanna clothes in a savanna village), none take heat damage at noon; `/data get entity`
  the acclimation readout shows at most 45 for villagers (CA-22) and for animals. Headless CSW-H20, CSW-H36. (`temperature #79`, CS-75, CA-22)
- [ ] **CSW-95 Reading interval:** a zombie walked from a calm plains to the edge of a lava pool takes up to 15 s to get
  its new level effect; once beside the lava, on snow or 2 levels out its effect follows changes within 3 s. Headless
  CSW-H37.
  (`temperature #83`, CS-78)
- [ ] **CSW-96 Witch hats:** JEI lists the Apprentice, Gold, Amethyst and Diamond Witch Hats (Creative Atmosphere) with
  smithing recipes (apprentice hat + gold ingot, amethyst shard or diamond) and no crafting recipe; worn in third person
  each shows Witch Mobility's pointed hat in its colors; tooltips "10% less magic damage" (apprentice) and "25% less
  magic damage" (master), armor 1 (apprentice), 2 (gold, amethyst) and 3 (diamond); splash a Potion of Harming on yourself with and without the hat -> less damage with
  it (Instant Damage 6: 6 bare, 5.4 with the apprentice hat, 4.5 with a master hat); poison and wither ticks are thinned
  instead, one tick in ten or in four does nothing. A witch drops the hat it wears 5% of the time. An old world with Witch Mobility hats in a chest
  loads them as these hats. Headless: MobRulesTest witchHats (CSW-H36). (`temperature #81`, CS-75, CS-147, CS-148)
- [ ] **CSW-97 Pack icicle weapon:** JEI search `icicle` shows Immersive Weathering's Icicle, no Sharp Icicle; hover the
  icicle -> "When in Main Hand: 3.5 Attack Damage, 2 Attack Speed" and a durability bar after the first hit; 8 hits on a
  mob break one icicle off a stack of 4 (3 left, bar full again); right-click under ice still places an icicle. A
  Frostbitten holding one hits you 20 times and its icicle never breaks. `/give @s frostbittenbackport:sharp_icicle 3`
  -> within a second the stack is 3 Immersive Weathering icicles (Creative Compat's swap; Frostbitten Backport always
  registers the sharp icicle, CS-204). Spawn 50 Frostbitten in a snowy plains -> about 20 hold an icicle, about 12 an ice
  ball. Strays naturally spawned in a frozen biome over a night -> about 1 in 20 holds an icicle instead of a bow.
  (`temperature #85`, CS-82, CS-89, CS-149)
- [ ] **CSW-98 Raider and witch gear:** in any biome (a snowy taiga and a plains), `/summon` each of pillager,
  vindicator, evoker, illusioner and witch, wait 15 s for the first reading -> `/data get entity
  @e[type=pillager,limit=1] ArmorItems` lists the dyed set of that mob, the same in both biomes (every piece worn from the
  spawn in every biome, CS-121, CS-175): pillager leather boots, leggings and chestplate (feet 5188377, legs 1976874,
  chest 3743262), head empty; vindicator leather boots, leggings and chestplate; evoker and illusioner Immersive Armors
  robe leggings and chestplate; witch robe boots, leggings and chestplate dyed 3151693 and its hat. None of them draw the
  armor. Kill 30 pillagers -> a dyed piece now and then (8.5% a slot). Headless CSW-H38. Client check: each mob beside its
  dyed drops (user_checks.md CSW-98). (`temperature #80`, CS-75, CS-121, CS-150, CS-175)
- [ ] **CSW-234 Flesh and heat scales (CS-201, CS-211):** `/summon` a piglin and a Biomancy flesh blob in a basalt
  deltas biome (hot) and in a Visceral Heap (warm), wait 15 s each (`/effect` list via `/data get entity`): in the
  deltas the piglin has no level effect and shows neither sweat nor breath, the blob the warm level effect
  (`creativeatmosphere:warm`); in the Heap the piglin has the chilly level effect and puffs breath, the blob none. In a
  plains at noon (comfortable): piglin the cold level effect, blob the chilly one; neither has the older plain Slowness
  or Weakness effects. In a snowy plains (cold): both the freezing level effect and frost damage at the player rate
  (not 1.5x). A piglin in a lava lake (burning) takes no heat damage beyond lava's own. Headless CSW-H56.
  (`temperature #76`, `#78`, CS-144, CS-201, CS-211)
- [ ] **CSW-235 Warm bugs and the cave centipede (CS-202, CS-212):** `/summon spider` in a plains at noon
  (comfortable, below comfortable's middle on `/elementstemp`) -> after 15 s Slowness I only; in a snowy plains at
  night (cold) -> Slowness II and Weakness I, no damage, no breath puffs; in a desert at noon (hot, about 82) -> the
  warm level effect at most, no damage, no sweat; beside lava or a campfire where `/elementstemp` reads 95 to 97 -> the
  hot level effect, from 98 -> the burning level effect and heat damage, never slower than at comfortable (CS-217). With `/gamerule doMobSpawning true` in a
  snowy taiga at night, no spider or other warm bug spawns naturally where the bug would read under chilly's middle
  (32.5; spawn eggs still work). A cave centipede (`/summon alexsmobs:centipede_head`) deep underground -> no Slowness,
  and none beside lava either (CS-217);
  `/data get entity @e[type=alexsmobs:centipede_head,limit=1] ForgeData` shows a `creativeatmosphere:acclimation` value.
  Headless CSW-H57. (`temperature #103`, CS-144, CS-185, CS-202, CS-212)
- [ ] **CSW-236 Sun hats and magic robes:** hover Simple Hats' sombrero, cowboy hat, palm tree hat, farmer brim, Hearth
  and Harvest's and Wardrobe's farmer's hat -> the sun hat clothing line (cools in heat only); a new desert village ->
  now and then a villager wears one of them. Summon 60 evokers in a snowy taiga -> `/data get` on a few: robe pieces,
  and over the 60 about 3 wear a Divine piece dyed like the robe. Headless CSW-H54. (`temperature #79`, `#80`, CS-150,
  CS-186)
- [ ] **CSW-237 Rain or snow, one bool (server, CS-197):** `/weather rain`, plains at y70: Mid Winter noon and midnight
  -> snow; Mid Spring midnight -> rain; a taiga (cold) at Mid Spring midnight -> snow, at noon -> rain; `/elementstemp`
  in a plains at Mid Winter noon reads cold (24.9, not chilly) while it snows; flying up over a plains in Mid Summer ->
  rain to y319, snow from y320; over a taiga snow from y192; a desert and a badlands -> nothing in any season; a savanna
  -> rain only in Mid Wet. Terralith generates neither `terralith:mountain_steppe` nor plain `terralith:skylands`:
  check their season tags instead (`/cdevtest tag biome creativeatmosphere:seasons/cold` holds the steppe,
  `seasons/temperate` the skylands).
  Headless CSW-H55. (`temperature #117`)
- [ ] **CSW-238 Pits and caves (server, CS-197):** dig a 3x3 shaft from y64 to y0 in a plains in Mid Winter rain ->
  snow falls down to y16 and nothing below; snow layers form on ledges down to y32, none on the y20 ledge, also where
  the shaft runs through a cave biome (the usual case: Terralith's deep caves lie under most plains); in Mid Summer the
  same shaft gets rain down to y16. A cave open to the sky at y48 or above (a ravine down into a lush,
  Terralith ice, andesite or fungal cave) -> what falls is the surface biome's answer (snow in a plains column in Mid
  Winter, rain in Mid Summer), whatever the cave's value (CS-214); `/elementstemp` underground in a covered andesite
  cave reads the depth value, in a fungal cave 50 (comfortable, CS-214). `config/creativeatmosphere-common.toml`
  `[temperature.underground] caves` lists every cave biome (18, `terralith:cave/fungal_caves=50.0`; headless CSW-H58,
  CSW-H59). (`temperature #117`)
- [x] **CSW-241 Blizzards in every biome and season (server, plan 11.19, CA-28):** `/weather thunder` where it snows: a
  plains at y70 in Mid Winter and a snowy tundra or ice spikes (frozen) in Mid Winter and in Early Spring -> snow piles
  past the natural height toward the storm peak and Snow! Real Magic's falling snow drops; a warm biome in Mid Summer
  (rain) -> a plain rain storm, no blizzard; `/elementstemp` reads the blizzard line wherever it snows with thunder.
  Thunder in winter still happens (CS-127). Headless CSW-H59; PASS 2026-12-17 (r1218a, SQ-ATM-65, SQ-ATM-66; CQ-CSW-250 owner look). (`temperature
  #117`, `#153`)
- [x] **CSW-245 Frost Immunity and Fire Resistance hold the body (server, CA-7, CA-17):** in a cold climate a player with
  Frost Immunity stays at mid chilly (32.5) or warmer and one without falls below; one past the limit rises 1 level per
  2 s; in a hot climate Fire Resistance (shown as Fire Immunity) holds the body at mid warm (67.5) or cooler; during Spicy
  the Fire Resistance limit does not apply. Headless CSW-H63 (Frost Immunity and Fire Resistance limits); PASS 2026-12-17 (r1218b,
  SQ-ATM-63). (`temperature #130`)
- [ ] **CSW-246 Burning hearts (client, CA-16, CA-32):** survival, normal difficulty and hardcore: the hearts are drawn
  burning (the frozen heart recolored with the lava palette) during Spicy, at the burning level and while on fire without
  Fire Resistance; poison and wither hearts stay; none with Fire Resistance on fire. Owner look, r1218a CQ-CSW-80: orange hearts during Spicy
  and on fire, red after ([spicy](../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_spicy.png), [fire](../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_fire.png), [plain](../test_captures/judgement/qrun_r1218a_client_res/CQ-CSW-80_hearts_plain.png)). (`temperature #130`)
- [ ] **CSW-242 Rocky mountains snow (server and client, plan 11.19):** a new world (biome modifiers apply on world
  load), `/locate biome terralith:rocky_mountains`, `/weather rain` -> snow is drawn there and snow layers settle in
  every season; `latest.log` has no biome modifier error naming `creativeworldgen:precipitation`. (`temperature #117`)
- [ ] **CSW-243 Level effect icons (client, plan 11.19; user check):** JEI lists the six level effects through Just
  Enough Effect Descriptions with the 18 px icons scaled from the final level icons (preview
  [effect_icons_preview.png](cold_sweat/effect_icons_preview.png)); the inventory and HUD effect lists show none of
  them. (`temperature #26`)
- [ ] **CSW-244 Hot and burning descriptions (client, plan 11.20; user check):** JEI pages of Hot and Burning (Just
  Enough Effect Descriptions) mention no Slowness; Burning says sprinting is allowed at the normal hunger cost and no
  longer says "No sprinting"; Hot no longer says "No sleeping". (`temperature #103`, CS-217)
- [ ] **CSW-239 Client draws what the server decides (client and dedicated server, CS-197):** on the dedicated server set
  `[temperature.precipitation] snowLineTemperate = 100` (client file unchanged), restart the server, join, fly over a
  plains in Mid Summer rain -> snow drawn from y100 up and rain below, matching where snow layers form; `/reload`-free:
  edit the value again on the server -> the client follows after the config reload. (`temperature #117`)
- [ ] **CSW-99 Frost name:** `/effect give @s frostbittenbackport:freezing 10` -> the effect list says "Frost"; JEI
  search `frost` lists Potion of Frost, Splash and Lingering Potion of Frost and Arrow of Frost; at Freezing body
  temperature the pack's widget and tooltips still say "Freezing". (`temperature #86`, CS-85)
- [ ] **CSW-101 Creative Delight without Elements:** a throwaway client or server with `creativeatmosphere` taken out of
  `mods/` (and Creative Delight in) -> it loads with no missing-dependency screen and no Creative Delight error in
  `latest.log`; salt dust used on ice or snow places a salt layer (no melting step); powdered sugar still slows. With
  Elements back -> salt dust on ice melts it one stage and spends 1 dust (CS-37, `creative-split #6`).
- [ ] **CSW-102 Without Rare Ice:** a throwaway server with `rare-ice` taken out of `mods/` -> no mixin, tag or loot
  error naming Rare Ice in `latest.log` (Compat's `RareIceNoInsertMixin`, Elements' `RareIceLightMeltMixin` skipped;
  the melting tags drop it); with it back, a torch beside rare ice melts it like ice and its item drops (CS-36, CS-159,
  `mod-integration #162`).
- [ ] **CSW-240 Rare ice in ice caves, not freezing water (server, CS-159, CS-216):** a new world, `/locate biome
  terralith:cave/ice_caves`, explore several ice cave chunks -> now and then a rare ice block (items frozen inside) in
  the packed ice lining or a crevasse's ice, as often as in other ice; `latest.log` lists the pack
  `frostbittenbackport+immersive_weathering+rare_ice+terralith` as on. Freezing water: set `probabilityOfRareIce=256`
  (the most the mod takes; a higher value fails the world load) in `config/rare-ice.properties`, restart, let a 16x16 pond in a snowy plains freeze (`/gamerule randomTickSpeed
  300`) -> every frozen block is plain ice (rare ice comes from worldgen only, CS-216); set the value back to 3.
  (`mod-integration #162`)

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **CSW-252:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) A freezing body takes 40% of attacks, arrows, TNT, lava, falls, cactus, a stove, a Create lava fan and an Immersive Engineering bullet. Expected: `r1231_check.py cold`: the largest hit of each kind on the freezing bot is 0.4 of the one on the plain bot (2% off allowed).
- [ ] **CSW-253:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) A freezing body takes full damage from drowning, the void, Harming, a sonic boom, a Guardian beam, Wither, sweet berries and the cold itself. Expected: each hit is the same on both bots (2% off allowed); frost damage reads 2 (one heart).
- [ ] **CSW-254:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) Chilly takes 5% and cold 10% off a zombie's hit. Expected: the largest hit is 0.95 and 0.90 of the one on the plain bot (2% off allowed).

## 9. History

- 2026-12-26: status lines at the top corrected: the integration is built and in test, the jar is in `mods/`.
- 2026-12-02: investigation written, nothing built. Jar read from `disabledmods/`, decompiled to
  `DecompiledMods/ColdSweat-2.4.5/src`; prefix `CSW-` added to the prefix index.
- 2026-12-06: phase 1 of plan_cold_sweat.md built (jar in `mods/`, configs, merges, loot modifier overrides, Ice
  Resistance mixes, names); what was done and what is left: row `largecontent/mod-additions #77` log. The merge
  direction for goat fur is now Wardrobe's -> Cold Sweat's (plan 2.14), not as section 2.1 proposed.
- 2026-12-06: phase 2 built (temperature scale, world temperature, height, underground, body drift, graph): rows
  `temperature #1` to `#5`; CSW-02, -03, -06, -07 rewritten for the pack's scale, CSW-17 to CSW-24 added (CSW-11 waits
  for phase 4).
- 2026-12-06: phase 4 built (clothing table with cosmetic slots and Cold Sweat insulation, Hearth fuel audit and
  tooltip, food temperature with Warmed, Chilled and Spicy, Cold Sweat's Hearth, waterskin and food bridged to the
  pack's body temperature, acclimation, Warm and Cool clothing tooltips; deep snow frost): rows `temperature #8`,
  `#18`, `#19`, `#28`, `blockrunner #29`; CSW-36 to CSW-45 added; headless CSW-H01 to H07 (ClothingRulesTest) in
  `tools/test_temperature.sh`.
- 2026-12-06: phase 5 built (water and fluid temperatures, heat and cold sources, wetness and drying, waterskins and
  cauldrons, lava, sticky fluids, soul fire burning backwards and drawn down, glass near heat, heat-treated glass, kegs
  on the new scale): rows `temperature #10` to `#16`, `#34` to `#36`, `blockrunner #32`; CSW-46 to CSW-53 added;
  headless CSW-H08 to H14 (HeatRulesTest) in `tools/test_temperature.sh`.
- 2026-12-06: phase 6 built (mob temperature: kinds and ranges from feature_writeup/cold_sweat/mob_temperature.csv,
  animals, water mobs, pets, villagers with spawn acclimation and cold-biome leather, undead conversions, Nether fire and
  heat families, flesh mobs, slimes and magma cubes, creeper knockback, bugs): rows `temperature #9`, `#21` to `#25`;
  CSW-54 to CSW-60 added; headless CSW-H15 to H21 (MobRulesTest) in `tools/test_temperature.sh`.
- 2026-12-06: phase 7 built (water freezing below ice and under roofs with a thaw edge, slow frozen ocean patches,
  `[temperature.freezing]`, `temperature/Freezing`): row `temperature #17`; CSW-61 to CSW-63 added; headless CSW-H22 to
  H24 (FreezeRulesTest) in `tools/test_temperature.sh`.
- 2026-12-11: R2 part 2 (plan_cold_sweat.md section 12): insulation is a kind per piece (`[temperature.clothing]
  insulationKinds`, `temperature/InsulationKinds`, `temperature/sewing/`) and Cold Sweat's sewing table opens the pack's
  anvil-like menu: rows `temperature #55`, `#56`, and its JEI tab, `#51`; CSW-71 to CSW-74 added; headless CSW-H02 rewritten for the kinds.
- 2026-12-11: R2 part 3: temperature tooltips with `[temperature.clothing] tooltipStyle` (`temperature/TempTooltips`),
  event-driven level effects shown only by the pack's widget, Thermoweave names, no chameleon, silk 6 string -> 2, Spicy
  and Heat Immunity: rows `temperature #57`, `#52`, `#53`, `#61`, `#62`, `#89`, `#71`; CSW-75 to CSW-80 added; headless
  CSW-H25 to H27.
- 2026-12-11: rework finished (plan_cold_sweat.md section 12, phases R1 to R8 and the loot update; status per row,
  decisions CS-122 to CS-162 in plan_cold_sweat_decisions.md). Last part: Snow! Real Magic's fences, gates and walls
  hold 1 to 8 snow layers, its slab 1 to 4 and its stairs their 1-layer cap (Creative Atmosphere `compat/SrmHeldSnow`,
  `mod-integration #163`, CS-161, CS-162; SRM-40 to SRM-44). Changelog: family Temperature and Snow. Held:
  `creative-split #5` (CS-34).
- 2026-12-13: orchestration lane A first agent: HUD art (the seven-level set, `#26`, `#7`), test bot and capture player
  immunity (`TestImmunity`, `#112`), sleep refused only at freezing or burning (`#42`), swap cooldown holding the event
  evaluations (`#52`), dragon pieces 25% each (`#54`, `#70`), metal floor 10 and no curio insulation (`#8`), prismarine
  (CS-169), CS-167 families (`#50`), smokestack recheck (`#41`, `#58`), "Affected by" wetness and sticky (`#53`).
  CSW-213 to CSW-224 added.
- 2026-12-13: orchestration lane A second agent (plan 11.14): insulation kinds are item tags
  `creativeatmosphere:insulation/<kind>` (`temperature #55`, `#56`, CS-133); clothing families renamed warm_chilly,
  warm_cold, cool and leather split off as a 1-level pull both ways with the Wardrobe aprons (`#106`, CS-188, CS-194);
  Felsic per piece, indented insulation line (`#57`, CS-135); Hearth, Boiler and Icebox give Warmed or Chilled II in
  place of Cold Sweat's Warmth and Frigidness, the soul sprout pulls the body toward warm (`#102`, CS-137, CS-195).
  CSW-36, -67, -75 updated; CSW-225 to CSW-229 added; headless CSW-H41 to H43.
- 2026-12-13: orchestration lane A fourth agent (plan 11.15): leather back to warm clothing for chilly weather, the
  aprons and five Simple Hats as comfortable equipment (`#106`, CS-194); the soul sprout pull over 15 s (`#102`,
  CS-195); Sticky II and I with fluid drag, fog, Sugar Rush, mobs, honey and slime blocks and the pack's drip overlay
  (`#74`, CS-164, CS-200). CSW-36, -75, -87, -226, -228 updated; CSW-233 added; headless CSW-H49 to H51.
- 2026-12-13: orchestration lane A third agent: one season model (gradient, day fluctuation, region y48 to y64;
  `#65`, `#66`, `#107`, `#108`, CS-138, CS-174), heated water as a step value (`#77`, CS-163), supercooled Frost and the
  fridge (`#88`, CS-141), projectile temperature (`#104`, CS-198), soul fire overlay and half damage (`#73`, CS-183).
  CSW-230 to CSW-232 added; headless CSW-H44 to H48.
- 2026-12-13: orchestration lane A fifth agent: comfortable spans by kind (`#76`, `#78`, CS-144), warm bugs
  (`#103`, CS-185), sun hats (`#79`, CS-186), Divine robes on magic humanoids (`#80`, CS-150), sharp icicle not
  registered beside Immersive Weathering (`#85`, CS-168). CSW-234 to CSW-236 added; headless CSW-H52 to H54 (H52 and H53
  replaced by H56 and H57 by the seventh agent).
- 2026-12-13: orchestration lane A seventh agent (plan 11.17): flesh and heat mobs at their scale level (`#76`, `#78`,
  CS-201), warm bugs on their own scale (`#103`, CS-202), the sharp icicle always registered by Frostbitten Backport
  (`#85`, CS-204), snow on farmland and the gap filler (`mod-integration #128`, CS-170). CSW-97, -234, -235 rewritten;
  headless CSW-H56, H57.
- 2026-12-13: orchestration lane A sixth agent (plan 11.16): rain or snow is one bool from the season type, time of
  day, gradient and day fluctuation with fixed height snowlines, pits, cave values, client sync and the 25 edge
  (`#117`, CS-197; Creative Atmosphere's snow line, y80 rule, snow seasons and height snow hook removed); day fluctuation
  share 0.25 (`#107`, CS-196); projectile points 3 and 6 and throw cooldowns (`#104`, CS-198); slime drips (`#74`,
  CS-200). CSW-21, -81, -230, -231 updated; CSW-237 to CSW-239 added; headless CSW-H48 extended, CSW-H55 added.
- 2026-12-13: orchestration lane A eighth agent (plan 11.18): every cave biome in the cave list (`#117`, CS-208), the
  stray's icicle melee hit (`#104`, CS-209), flesh and heat mobs on the player level effects (`#76`, `#78`, CS-211), the
  warm bug hot band (`#103`, CS-212), rare ice in the ice caves and freezing water (`mod-integration #162`, CS-159).
  CSW-231, -234, -235, -238 updated; CSW-240 added; headless CSW-H56, H57 updated, CSW-H58 added.
- 2026-12-13: orchestration lane A ninth agent (plan 11.19): cave columns open at y48 take the surface season's rain or
  snow and fungal caves read comfortable (`#117`, CS-214); blizzards only in winter where snow is seasonal; frozen
  `terralith:rocky_mountains` declares snow through a Creative Worldgen biome modifier; rare ice in worldgen only
  (`mod-integration #162`, CS-216); the six 18 px level effect icons scaled from the final level icons. CSW-238, -240
  updated; CSW-241, CSW-242 added; headless CSW-H58 updated, CSW-H59 added; user check CSW-243.
- 2026-12-13: orchestration lane A tenth agent (plan 11.20): no heat level slows (the 15% hot-side slowness is gone, the
  cave centipede's burning Slowness I too) and burning may sprint at the normal hunger cost (`#103`, CS-217). CSW-25,
  -26, -27, -235 updated; CSW-244 added (user check); headless CSW-H60 added, CSW-H57 and the centipede check updated.
- 2026-12-17: plan 2 built, in test (r1218a): every snowy thunderstorm is a blizzard (`#153`, CA-28; CSW-241 rewritten,
  headless CSW-H59 updated); Frost Immunity replaces Ice Resistance, Fire Resistance and Frost Immunity hold the body, Heat
  Immunity removed, Spicy a steady burn, burning hearts (`#130`, CA-7, CA-14 to CA-17, CA-32; CSW-13, CSW-80, CSW-85
  rewritten, CSW-245 and CSW-246 added, headless CSW-H63 added in ClothingRulesTest). Rooms and the wall Thermometer:
  [creative_atmosphere.md](creative_atmosphere.md) 3 and 3.1.
