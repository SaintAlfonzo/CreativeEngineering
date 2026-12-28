<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Steps 2 and 3 build brief: rulings without food, and audit F BUILD 1 and 2

**Type:** premise check of 2026-12-27 for [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Read-only: nothing was
built, run or changed. "Default" marks an agent pick, not a ruling. HL = headless check, CL = client look.
Rates are in-memory estimates from `tools/gen_structure_groups.py`; "1 per N" means one per N x N chunks.

## 1. Before anything else

### 1.1 Which jar each ruling needs

| Ruling | Plan says | Needs |
|---|---|---|
| B2, B3, B4 | Creative Common | Creative **Equipment** (rows and mixins). Only B4's `unlessCrouching` framework is Common |
| B9 | no jar | data for the rates; Creative **Worldgen** for the heights and the island features |
| B10 | no jar | driftwood rates are in the Creative **Worldgen** jar; the flotilla rate and recipes are data |
| B11 | no jar | data for the tag and the rate; Creative **Worldgen** for ore by depth |
| B12 | - | comment only, in the Creative **Brewing** jar |
| B17 | Common "if Java" | Creative **Compat** (the JEED mixins live there) |
| B63, B64 | Creative Common | Creative **Compat** (dye and soap code moved there; `briefs/blocks_dyeing.md` names old paths) |
| B66, B67 | Common | Common (loader), Creative Labels (sticky note tooltip) |
| B68 | Common | data only; the JEI wording is in Creative **Delight** |
| B6, B7, B8, B13, B14, B72, B74 | no jar | no jar. B13 and the B10 recipes need new dict keys first (1.2) |

### 1.2 Creative Common first: dict keys and helpers

- **B10** driftwood keys missing in `item_dict.js` (`upgrade_aquatic:driftwood_*` and the add-on variants): beehive, boards,
  bookshelf, chest, trapped chest, ladder, post, stripped post, stairs, vertical slab, vertical planks, large boat, short and
  tall doors, hanging sign, sign post, item shelf. Present: log, wood, stripped, slab, planks, door, trapdoor, sign, fence,
  fence gate, pressure plate, button, cabinet, boats, basket, racks, bark.
- **B13** tag keys (default names) `t_grass_like` and `t_tall_grass_like`.
- **B63** block tag keys for `world_dye_keeps_data` and a soap-only exclusion (section 5).
- **Audit F:** `blackstone_blast_furnace` (`nethersdelight:blackstone_blast_furnace`), `ac_wheel`, `ac_animal_cart`,
  `ac_supply_cart`, `ac_plow` (`astikorcarts:*`), `bound_leather`, `hardened_leather` (`wardrobe:*`), a tag key for hardened +
  ersatz leather. All confirmed missing.
- Confirmed present: every B2, B4, B14, B68 key; `golden_egg`, `magic_peanut`, `waterwheel_segment`, `storage_pot`, the five
  `plate_*` and `plate_block_*` pairs.
- `item_dict.js` and `food_dict.js` hold another session's uncommitted edits: add to them, stage by path.

### 1.3 Already done

| Row | Evidence |
|---|---|
| B67 R2 | Cooking pot, copper pot and kettle keep their contents (`CookwareContents.java`). [loading_tips.md](../../investigations_1.4.0/loading_tips.md) 3: only the CT-026 wording is left |
| B67 R5, main part | Sticky notes keep their text: `FaceContent.drops()` -> `NoteData.toItem()`, and `StickyNoteItem.appendHoverText` shows it. Left: one tooltip line, the tip |
| B67 R7, tooltip | `HoeHarvestTooltip.java:23-29` puts the area line at index 1, before the "how" line. Left: tip text only |
| B63 step 2, most of 1 | Section 5 |
| B63 chalk | Chalk items are removed from `forge:dyes/*` in `kubejs/data/creativecompat/kubejs/tags/misctags.js:23-26`; the tag dump confirms it. Chalk has no dyeing code. Nothing to turn off |
| B68, first three fuels | `CampfireSignalFuelMixin` (Common): coal block and both charcoal blocks give rain proofing and tall smoke |
| B11, structures | `config/Advancedperipherals/world.toml` `enableVillagerStructures=false`. Left: the dead tag entry |
| B12 | Nothing to build |
| B74, code | Defaults in `ShieldTier.java:55-64` already have the new values; only the shipped config is old |

## 2. Gear (B2, B3, B4, B72, B74)

### 2.1 B2 echo hits

| | Now | New |
|---|---|---|
| Weakness | II, 100 ticks | same |
| Darkness | I, 100 ticks | same |
| Blindness | - | I, 100 ticks |
| Slowness | - | II, 60 ticks |

- `development/creativeEquipment/src/main/resources/kubejs_startup/creativeequipment/gear_effects.js:110-113` (`echoHit`,
  registered `:125-128` for pickaxe, axe, shovel, hoe; comments `:11-25`, `:102-109`).
- **Conflict:** the ruling says Darkness II, but `config/creativecommon-common.toml:123` caps Darkness and Blindness at level
  I (ruling DF4). Default: keep level I and write "Darkness".
- Sword: Create Deep Dark hardcodes its effects in `EchoSwordEffectProcedure.execute(Event, Entity, Entity)` and three
  tooltip lines in `EchoSwordItem#m_7373_`. Add an `EchoSwordEffectProcedureMixin` (cancel at HEAD) and a tooltip mixin after
  the pattern of `EchoArmorEffectProcedureMixin` and `EchoArmorTooltipMixin`; register both in the mixins JSON and in
  `EquipmentMixinPlugin` for `create_deep_dark`; then `global.toolEffects.onHit(i.echo_sword, echoHit)`.
- HL: fake player hits a zombie with each tool, read ActiveEffects. Tests AE-13, AE-14.

### 2.2 B3 dragon gear

The numbers below follow from the ladder; they are defaults to log, not questions.

| Item | Now | New |
|---|---|---|
| Bow, arrow base damage | 2.0 x 1.25 + 1 = 3.5 | 4.0 (2x plain) |
| Crossbow, arrow base damage | 3.5 | 4.0 |
| Trident melee, tooltip | 10.2 at speed 1.1 | 17 (18.7 per second; sword 19.25, axe 19.2) |
| Trident thrown | 8 | 16 |
| Horse armor | 18 | 15 (diamond 11, netherite 13) |
| Enchantability of all three weapons | 1 | 25 |
| Durability | 3350 | same |
| Rarity | common | epic |

- `tuneTools` and KubeJS cannot reach these. Equipment mixins: `DragonTridentItem.m_7167_` (attribute),
  `DragonTridentEntity.m_5790_` (flat 8.0), bow `customArrow`, Dragon Loot's `CrossbowItemMixin.scaleArrow`, `m_6473_`
  (enchantability), horse armor protection. Rarity: a `tune(...)` row at `func/tune_tools.js:138-144`.
- Do not raise `dragon_item_base_damage` in `dragonloot-common.toml`: other dragon items read it.
- Optional, from the brief: horse armor recipe base diamond -> netherite, `kubejs/data/creativeequipment/kubejs/equipment/end_gear.js:145`.
- HL: attributes and enchantability by command, arrow damage on a target. GR-36.

### 2.3 B4 held effects

1. Common, `kubejs_startup` `effects/tool_effects.js` and `kubejs/data/creativecommon/kubejs/effects/tool_effects.js:64-73`: spec
   field `unlessCrouching: true`, skipped while `player.isCrouching()`. Use a duration of 10 ticks so Haste lapses by itself.
   Never call removeEffect: it would strip a beacon's Haste.
2. Tooltip note through `global.armorEffects._buildTooltipLines`.
3. Equipment `gear_effects.js`: felsic pickaxe, axe, shovel Haste I; dragon pickaxe, axe, shovel Haste II; guards `felsic_gear`
   and `dragonloot`. The dragon axe and shovel already have a held effect: append.
4. The refresh change of audit F effects #23 must not reach held tools (section 7.2).

HL: ActiveEffects standing, crouching, and under a beacon. AE-31.

### 2.4 B72 trims

- `kubejs/data/creativeequipment/kubejs/tags/equipmenttags.js:24`: drop `'leather', 'chainmail'`. Change the comment `:19-22`.
- Tag dump: 54 entries -> 46. Row SQ-ATC-02 pins 50 from its probe; recount it. Tests GR-43, GR-44, CQ-PSU-04.
- `upgraded_dragon_chestplate` stays (dragon set). Immersive Engineering steel and compressed iron stay.

### 2.5 B74 shields

`[shields.<tier>.reduction] physical` in `config/creativeequipment-common.toml` and its identical copy in
`configs_edited/root_config/`:

| Tier | Line | Now | New |
|---|---|---|---|
| copper | 767 | 20 | 40 |
| gold | 843 | 30 | 50 |
| diamond | 919 | 50 | 70 |
| netherite | 995 | 60 | 80 |
| echo | 1071 | 70 | 90 |
| felsic | 1147 | 80 | 95 |
| dragon | 1223 | 100 | 100 |
| iron | 1297 | 40 | 60 |

Next Equipment build: correct the comment `ShieldTier.java:43-44`. HL: `tools/shield_check.py`, `tools/test_shields.sh`.
`tools/shield_check.py` has uncommitted edits of another session.

## 3. Structures (B6 to B11)

Files in `kubejs/generation_scripts/worldgen/` unless named. New chunks only. After the edits run the sync and report once
for all rulings together. **Never run `--fit-rates`:** a simulation changes 25 structures, reverts the owner's x3 pillager
tower weights of 2026-11-01, and still leaves the watchtower at 1 per 79.5.

### 3.1 B6 sieges

| Change | Now | New | Rate |
|---|---|---|---|
| six `illager_siege_weapons:*`, frequency | 1.0 | 0.5 | 1 per 165 -> 245 |
| `pillager_tower_siege` share | 0.35 | 0.175 | 88 -> 131 |
| `pillager_great_tower_siege` | 0.30 | 0.15 | 276 -> 410 |
| `pillager_stronghold_siege` | 0.40 | 0.20 | 105 -> 157 |
| `pillager_camp_siege` | 0.20 | 0.10 | 138 -> 205 |
| `village_siege_ring`, `village_siege_camp` | 0.04 | 0.02 | 294 -> 415 |
| `pillager_settlements`, `vehicles` exclusion zone | 4 chunks | 8 chunks | below |

- The exclusion zone counts from the village's start chunk. What really holds the distance is `priority.peaceful` for
  settlements: 5 chunks from the building boxes. Default: raise that 5 -> 8 too.
- That setting has no value per hostile group, so 8 also applies to surface dungeons, desert temples and witch huts.
- Side effect: all pillager outposts, camps and towers about 9 % fewer (outpost 66.5 -> 69.8); caravan 269 -> 282.

### 3.2 B7

| Change | Now | New | Rate |
|---|---|---|---|
| shipwreck frequency | 1.0 | 0.4 | 1 per 19.7 -> 31.2 |
| beached shipwreck frequency | 0.4444 | 0.1778 | 12.0 -> 19.0 |
| jungle temple frequency, in its own group | 0.7481 | 0.561 | 19.5 -> 45.0 |
| fresh watchtower weight | 160 | 245 | 80 -> 67 |

- Debris follows 35 -> 55, ship graveyard 53 -> 84, jungle pyramid 58 -> 135, jungle ruins 31 -> 72.
- New tag `group/jungle_temples` in `structure_tags.json` (Better Jungle Temples, vanilla pyramid, `meta/jungle_temple_ruins`);
  exclude it from `group/surface_dungeons`. Write its group by hand **before** the sync: spacing 32, separation 20, own salt,
  rank 81, and in `peaceful.hostile`.
- The watchtower's neighbors in `remote` lose 1 to 10 % (fisher campsite and fish shop the most).
- The sky village does not change.

### 3.3 B8 priority

- New tag `priority/landmarks` after the pattern of `priority/big_settlements` (`structure_tags.json:1962`), and
  `"#priority/landmarks": 97` beside `structure_groups.json:2353` (big settlements 100, settlements 95, pillagers 90).
- Members: mansion; Better Desert Temples and vanilla pyramid with their two metas; jungle temples with their meta;
  `eugene:undead_castle`; `mysticrift_pillagers_towers_aris:*` with `meta/pillager_great_tower_siege`; `#type/fort` with the
  stronghold siege meta; `philipsruins:ocean_fortress`. Metas must be listed by name.
- Villages lose nothing: peaceful structures ignore hostile ones. HL: ST-219, `[placement-priority]` log.

### 3.4 B9 sky

| Change | Now | New | Rate |
|---|---|---|---|
| `sky` group separation | 16 | 12 | - |
| `ae2:meteorite` frequency | 0.985 | 0.040 | 1 per 125 -> 600 |
| `creativeworldgen:sky_island` frequency | 0.985 | 0.293 | 1 per 218 -> 401 |

- **Islands also come from outside the group.** `SkyIslands.java` (Worldgen) rolls nine island features in every chunk, about
  **1 per 47**. With them on, the ruled 1 per 400 has no visible effect. Owner question Q1. Row `structures/sky #4` lists
  these features as left to fold in.
- **Heights.** `structure/sky_island.json` says 135 to 165 above the *surface*; the ruling is y 150 to 230. Exact: a small change
  in `SkyIslandStructure` (absolute y, kept above ground plus a gap and below the build limit). Data only: 87 to 167 above
  the surface, approximate. The same structure is a part of `meta/sky_village_islands`: check it.
- **No peaks.** `land/peaks` in `biome_fits.json` has 11 biomes. Balloons, temple and islands allow all 11; the sky village only
  `terralith:basalt_cliffs`. The rules cannot negate, so add a fit "overworld without peaks" with `inherit: false`, and drop
  basalt cliffs from `land/sky`. Rates move under 0.4 %.

### 3.5 B10 driftwood

**Stale path in the brief:** the features are now in
`development/creativeWorldgen/src/main/resources/packs/upgrade_aquatic/data/upgrade_aquatic/worldgen/placed_feature/`.

| File | Now | New |
|---|---|---|
| `driftwood_ocean.json` rarity | 128 | 512 |
| `driftwood_beach.json` rarity | 16 | 32 |
| `driftwood_river.json` rarity | 2 | 4 |
| `driftwood_swamp.json` | 1 per chunk | rarity 2 |
| `driftwood_extra.json` | 1 to 2 per chunk | rarity 2 |
| `flotsam` group spacing (data) | 32 | 24 (1 per 32 -> 24) |

- Recipes: driftwood logs -> 4 oak planks replaces `upgrade_aquatic:driftwood_planks`.
- The rest of the set (stairs, doors, boats): the ruling names only the log. Default: the river pattern,
  `kubejs/startup_scripts/removed/removed_woods.js` with oak twins; `kubejs/server_scripts/wood/removed_woods.js` does the rest.
- Default: leave `config/everycomp-wood_types.toml:71 driftwood = true`. Turning it off unregisters about 60 blocks and deletes
  them from worlds. Hide them and remove their recipes instead.
- Also names driftwood: `creativedelight/kubejs/farmersdelight/recipes.js:99-108`, `cookingforblockheads/kitchen.js:18`,
  `creativeengineering/kubejs/wood/bark.js:30-31`, `jei/order.js:60`.

### 3.6 B11

- `pool_tags.json`: delete the `mod/advancedperipherals` entry (`:25-28`) and its use in `tech` (`:33`). Clears the warning in
  `pool_tag_report.md`.
- The "mining dredge with iron ore pile" is **`terralith:underground/old_refinery`**: of the underground structures scanned in all
  jars, the only one with an iron ore mound (9 blocks). Set `terralith:underground`, frequency 0.1166 -> 0.0583 (1 per 14.2 -> 20.1).
- Ore by depth: template swaps apply when the template loads and cannot see y. It needs a small structure processor in the
  Worldgen jar, attached by a pool override. Default table: y above 16 coal, copper, iron; 0 to 16 iron, gold, redstone;
  below 0 deepslate gold, redstone, lapis, diamond (rare). HL: `/place` at three heights, count ores.

## 4. Recipes and small rulings (B12, B13, B14, B17, B68)

### 4.1 B12

Close `potions/potions #4` and `#10`. `development/creativeBrewing/src/main/resources/kubejs_startup/creativebrewing/potions.js`:
delete the TODO at `:114`, drop "placeholder" at `:63`. Goes out with the next Brewing build.

### 4.2 B13 any leaves, any grass

Checked against the live recipe list. Most leaf recipes already take `#minecraft:leaves`. To widen:

- `yuushya:sprouting_dirt`: oak or birch leaves -> any leaves.
- `hostiledelight:csaladrecp`: fern -> any grass or fern.
- `creativedelight:duck_nest`, `goose_nest`: grass and tall grass -> also ferns.

Keep single leaf where the product is made of that leaf: Quark hedges, Immersive Weathering leaf piles, Botania and
Architect's Palette leaf crafts, teas, mint, azalea. `forge:mulch/green` already holds the four grass and fern items.

### 4.3 B14 wooden water bucket

1. `kubejs/server_scripts/tags/feature_port_tags.js:10`: `i.wooden_water_bucket` into `forge:buckets/water`.
2. `R.replaceInput(..., i.water_bucket, i.t_buckets_water, e)` for the 17 `davebuildingmod:rec_*`, Create dough, Supplementaries
   soap, Lightman's Currency washing, Biomancy clay, the D&D splashing sail, dripleaf terrarium, Cooking for Blockheads
   sink, Engineer's Decor freezer, Immersive Engineering redstone acid.
3. Pack scripts naming the bucket: `corn_delight/recipes.js:80`, `create/recipes.js:52` (both have uncommitted edits).
4. **Risk:** about 84 `colored_water:*` recipes use their own type; `replaceInput` probably misses them. Check one first, else
   rewrite the JSON in a helper.
5. The recipe must give back the **wooden** bucket; engineer's decor (conditional) and redstone acid (no container item) need a look.
6. Skip `create_dd:freezing/water_bucket`: there the bucket itself is changed. HL: craft each type with both buckets.

### 4.4 B17 JEI effect page

- **False premise:** neither effect has a long provider list from a script. **Collapsing has no provider at all.** Dioxide has
  its raw fillet, patty and one potion (`hostiledelight:dioxiding`), which JEED repeats for about 13 potion carriers.
- Audit F jei-coverage #32 (step 5) removes that potion's brew. The carriers stay on the page while the potion is registered.
- Default for one entry: JEED filters by JEI visibility, so hide the Dioxiding potion items in JEI together with #32. Fillet and
  patty remain. Collapsing: no change; it already has a description.
- Box: JEED hardcodes 160 x 125. A Creative **Compat** mixin (`@ModifyConstant`) on `EffectRecipeCategory` (constructor 125,
  `draw` 125, `setRecipe` 126) and `EffectInfoRecipe.create` (90):

| | Now | New |
|---|---|---|
| Page height | 125 | 188 |
| Text space constant | 90 | 153 |
| Lines without / with a two-row item list | 8 / 4 | 13 / 10 |

- All three constants must move by the same 63. CL: one page with a long text and a two-row list, at GUI scale 3 and 4.

### 4.5 B68 campfire fuel

- One tag drives both rules (`creativecommon:campfire/rain_proof_fuel`). Add in
  `kubejs/data/creativecompat/kubejs/tags/blocktags.js:25`: `hay_bale`, `straw_bale`, `thatch`, `bamboo_thatch`, `frond_thatch`,
  `beachgrass_thatch`, `coke`, `petcoke_block`, `biomass_pellet_block`, `dried_kelp_block`, `kelp_block`, `ochre_kelp_block`,
  `polar_kelp_block`, `thorny_kelp_block`, `tongue_kelp_block` (all `i.*`, all exist).
- **Today a hay bale gives tall smoke but does not stop rain.** The tag fixes that. No jar for the behavior.
- Texts: `kubejs/client_scripts/tooltips.js:312-314` (one line per fuel) and `:332-333`; the tip at
  `kubejs/assets/creativetips/loading_tips/tips.json:352`. JEI row text "on coal or charcoal" in `CampfireRows.java` (Creative
  Delight jar, step 5); the row's block list follows the tag by itself.
- The barbeque grill is in `rain_douses`, so it gets the same fuels. HL: SQ-OM-06 pattern for one fuel of each kind, rice bale
  as the negative; `signal_fire` state.

## 5. B63 and B64 dyeing: ordered steps

All Java is in `development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/`. dyeing.md 3 "nothing is built" is stale.

Already built: soap targets of 3.3 (`compat/UndyedLook`, `dyeing #7` Complete); Botania flowers, mushrooms, buried petals and petal blocks
left alone by dye and soap (`#creativecompat:no_world_dye`, 96 blocks; `#8`, `#9`); chalk marks wash off; chalk does not dye.

1. **Finish the disables.**
   - Colored Water: its 16 fluid blocks and 16 water cauldrons are color sets, so the tag is enough for dye. **But
     `no_world_dye` also blocks soap**, and soap -> plain water cauldron is a ruled, built result. Split first: a soap-only
     exclusion tag with the Botania entries, read by `SupplementariesSoapUndyedMixin`; `no_world_dye` then stops dye only.
   - Banners with a pattern layer: soap does nothing (dye already skips block entities).
   - ComputerCraft turtle: cancel the water bucket wash in `TileTurtle.onActivate`. Do it with step 4's soap adapter, or the
     color can't be washed off at all.
2. **Soap targets that are left:** Create Framed horizontal and vertical glass (named open in `dyeing #7`).
3. **Dye with carry-over (3.2).** In `SupplementariesDyeBlocksMixin`, replace the block entity skip by a copying swap for a new
   allow-list tag only: save the data, remove the old block entity, set the block without drops, load the data. Everything not
   on the list keeps today's skip. **Gate: DY-07 passes before it ships.** The sack loss of 2026-10-20 came from here.
4. **Soap adapters (3.4),** one class per mod behind `ModList.isLoaded`: Cooking for Blockheads, Create belts, flap displays and
   nixie tubes, Steam Rails, PneumaticCraft, framed target, turtles, pet collars.
5. **New families (3.5):** Clayworks, Create Framed variants, D&D blueprints, Create Deco placards, gilded boilers, neon lights,
   Lightman's blocks (stock kept: DY-07). Glow wool and carpet: two-step soap, and glow ink gives the glow version for 1 ink
   per block (B64).
6. **Unclean pairs and tools (3.6, 3.7):** generator `tools/gen_unclean_pairs.py` -> data file -> soap hook; shears on overgrown and
   floral blocks, hoe on muddy mangrove roots, no drops. Sandy blocks with a shovel already work in the mod.
7. **JEI world tabs:** `/dumpworldjei` (needs a game run), then the generator. `WorldJeiToolPairs` (Devtools) must ask `UndyedLook`.

Skip step 5b (crushed glow ink dye, glow chalk: 1.4.1+). Reword DY-14: chalk on wool draws a mark or does nothing.
HL: DY-07, 08, 10, 12 on a server; the rest CL. Steps 1 to 3 are one session; 4 to 6 are the bulk. If the build runs short,
stop after step 3: each step stands alone.

## 6. B66 and B67 loading tips: ordered steps

The tip loader is the pack's own (`development/creativeCommon/.../loadingtips/`). `mods/loadingscreentips-1.1.0.jar` is a Fabric jar and
does nothing. [loading_tips.md](../../investigations_1.4.0/loading_tips.md) 5 and 8 agree.

1. **B66 (R1).** No placeholder exists, but adding one is small, and it closes `interface #44`: `{key:key.sneak}` in a tip, replaced
   in `LoadingTipBar.onScreenRender` by the bound key's name; an unbound key shows its action name. B66's "if not, use default
   keys" was written for a foreign mod, so this is a choice to log. Tips: CT-013, 017, 025, 026, 064, 090, 140, 191, 228, 230, 248, 249.
2. **R4 gate and R6 admin flag, with `weight` (audit F interface #33),** in one change to `LoadingTips` (a record in place of the
   text string) and `LoadingTipBar.nextTip`. Optional fields: `config` (`"<file>:<key path>"`), `admin`, `weight`. Default: a config that cannot be
   read shows the tip. The key table for the gates is in loading_tips.md 4.
   - **Limit:** before a server is joined the client knows neither the server's config nor the operator level. Default: read the
     local config; show admin tips in single player with cheats, or after the last join gave permission level 2 or higher.
3. **ui/loadingtips #2** (a tip every 20 minutes) uses the same list: build it after 2.
4. **R2:** CT-026 names the cooking pot, copper pot and kettle. No code.
5. **R5:** one line in the Creative Labels tooltip ("Keeps its text when picked up"; lang `creativelabels.tooltip.note.*`), then CT-262. The day
   and the placer do not travel with the item.
6. **R7:** CT-097 merged into CT-046. The tooltip already lists the area first.
7. Write the tips the owner approved (B65) last: CT-007, 008, 012, 013, 075 and 099 depend on B2, B4, B68 and B74.

Another session owns `investigations_1.4.0/`; its section 8 holds nine owner choices. Do not ask them twice.
HL: loader test with sample files (gate off, admin, weight counts over 1000 draws, key text). CL: one loading screen.

## 7. Audit F BUILD 1 and 2: spot check

### 7.1 BUILD 1 (no jar): premises hold

| Row | Checked | Note |
|---|---|---|
| interface #30 | file exists | two lines in `splashes.txt` |
| recipes/progression #1, magic #1 | `tooltips.js:24` | one edit |
| item-physics #30 | sinks list `:58-61` | key exists |
| worldgen/biomes #3 | `mob_spawns.json:186` | B60: `cow_sky` weight 8 -> 24, group 4 |
| potions/enchanting #8 | `passthrough_tags.js:114` | comment `:105-106` says the owner left the bushes out; B60 overrides it |
| ports/vintageport #6 | `rusticdelight/trades.js` is the model | the script goes to the Creative Delight folder |
| engineering-recipes #5 | `create_utilities.js` exists, no water wheel line yet | trades sell water wheels: unchanged |
| engineering-recipes #3 | `metal_base_materials.js:618-646` | all ten keys exist; plate block names stay as they are |
| interface #26 | files exist | lines not compared mob by mob |
| structures/contents #10 | - | the tag only stops the drop; the break itself needs Compat Java |

### 7.2 BUILD 2 (Creative Common)

- **recipes/engineering #1:** targets `transport.js:93-100`. Holds.
- **effects #27:** also remove the effect in `development/creativeDelight/src/main/resources/kubejs_startup/fruitsdelight/can_types.js:1361`
  and `:1584` (canned Durian foods). The audit misses these; needs the Creative Delight jar.
- **effects #23:** `GearEffects.keep` renews within `min(10, duration / 2)` ticks of the full time. Give it a "renew below" argument and
  pass 800 and 200 from `armor_effects.js` only; `tool_effects.js:70` keeps today's call. `armor_effects.js:103` adds
  `interval + REFRESH_TICKS` for mobs: check it stays sensible at 800.
- **potions/effects #17:** `MDPotions.registerBrewing` adds seven mixes; the copper carrot one is `:42`, Mining Fatigue `:45`.
- **mob-and-block-tweaks #14:** both files exist. B60 gives the numbers: flee within 16 blocks, gone after 10 s, config.
- **gear/tuning #8:** the two Wardrobe ids are confirmed in `briefs/gear_tuning.md` 300-314.
- **ui/misc #1:** art; the ruled render does not exist. Owner's tool needed.
- recipes/engineering #4, interface #33, ui/loadingtips #2: section 1.2 and section 6.

## 8. Order inside the steps

1. Step 2a, no jar: B6, B7, B8, B9 rates, B11 tag and rate, flotilla, B14, B68 tag and tooltips, B72, B74, BUILD 1.
2. Step 3 Common: dict keys (1.2), B4 framework, tip loader, BUILD 2.
3. After Common is installed: B10 recipes, B13.
4. Equipment jar: B2, B3, B4 rows, the shield comment. Compat jar: B17, B63 and B64. Both can go with step 6.
5. Worldgen jar (step 6): B9 heights and features, B10 rates, B11 processor. Generate test worlds once, after this.

## 9. Owner questions

- **Q1 sky islands (B9).** Nearly all floating islands come from features rolled in each chunk, about 1 per 47 chunks; the
  ruled number only changes the separate structure (1 per 218 -> 400). (a) Turn the features off: 1 per 400 overall, about
  70 times fewer islands than today; (b) keep them, moved to y 150 to 230; (c) thin them to about 1 per 100.
  Safest default: (a), behind a config switch, because the ruling and row `structures/sky #4` say so.
- **Q2 driftwood set (B10).** The log stays. (a) Stairs, doors, boats and the rest turn into oak like the river wood; (b) they stay
  craftable from oak planks. Safest default: (a) with item swaps and the Every Compat blocks left registered, so nothing
  placed is lost.

## 10. Not verified

- Nothing ran in a game. Rates are estimates; the island feature rate is computed from the code's per-million chances.
- `HorseArmorItem` protection (`m_41368_`) comes from the brief, not from bytecode.
- Whether `replaceInput` reaches `colored_water` and conditional recipes.
- That the old refinery is what the owner calls the dredge: identified by its iron ore mound.
- Whether hiding the Dioxiding potion in JEI removes every carrier from the JEED page.
- Supplementaries caches which items can dye. Its map must not have been built before the chalk tag removal, or chalk would
  undye wool: one HL check, chalk on red wool.
- Create belts, flap displays and the seven other soap adapters: classes not read.
- BUILD 2: Astikor Carts recipes, Mining Fatigue potion ids and window icon code not read.
