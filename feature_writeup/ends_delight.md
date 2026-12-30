# End's Delight and Ender's Delight

**Built 2026-10-25, Shipped in 1.1.03 (deployed to server and players 2026-10-26)** (section 5); scratch SQ-EDL-01 to -04, -06 PASSED 2026-10-26 (SQ-EDL-04, -06 again r1102b; SQ-EDL-03 OPEN in r1102b: void pepper spread not probed), SQ-EDL-07 partial; EN- rows not run in game. Shulker meat merge (Ender's into End's) BUILT 2026-11-02, scratch PASSED r1102b (5.8). End's Delight 2.1 is a Creative Delight member
(`repackedEnds`, now `-ce-19.2-03`); Ender's Delight 1.2.2 stays its own ARR jar, and its 1.1.4 content (mod id
`enders_additions`) is rebuilt inside the End's member (`development/creativeDelight/members/ends/`, merged 2026-11-02,
section 5.9; built, not in a CD jar yet). Decision rows: `largecontent/mod-additions
#4`, `#15`, `#28`, `#29` and `creativedelight/members #7` in [todo/TODO.md](todo/todo.csv). Test prefix `EN-` (section 5.6).

Split out of the former combined add-ons survey (survey written 2026-10-23, planned rows added 2026-10-24).
"Pack" means everything installed in `mods/` plus the Veggies and Vintage ports. Item lists were read from the jars' `assets/*/models/item`, recipes and loot modifiers from `data/`.

**Licence:** End's Delight is MIT; Ender's Delight is All Rights Reserved (owner-supplied 2026-10-25, matching the installed
jars' `mods.toml` as described in 3.2).

Related pages: [ocean_delight.md](ocean_delight.md), [hostile_delight.md](hostile_delight.md), [miners_delight.md](miners_delight.md).

## 0. At a glance

| Mod | Jar | Version | Items | Loot / worldgen | Verdict so far |
|---|---|---|---|---|---|
| End's Delight | `ends_delight-1.19.2-2.1.jar` | 2.1 | 64 | Dragon, shulker, enderman, endermite drops (loot modifiers); 1 worldgen file | Overlaps Ender's Delight on chorus and shulker; see section 1 |
| Ender's Delight | `endersdelight-1.19-1.2.2` | 1.2.2 | 28 | knife / loot drops | existing |

Needs Farmer's Delight only.

## 1. End's Delight vs Ender's Delight (installed: `endersdelight-1.19-1.2.2`)

Both are "End food" add-ons. Neither depends on the other, they do not share ids, and each brings its own stove.

| Theme | Ender's Delight (existing, 28 items) | End's Delight (new, 64 items) | Overlap |
|---|---|---|---|
| Stove | `endstone_stove` | `end_stove` | Duplicate function, two blocks. Pick one or let both exist |
| Chorus | `chorus_crate`, `chorus_juice`, `chorus_pie` + slice, `chorus_stew` | `chorus_fruit_crate`, `chorus_fruit_pie` + slice, `chorus_flower_pie`, `chorus_fruit_milk_tea`, `chorus_fruit_popsicle`, `chorus_fruit_wine`, `chorus_sauce`, `chorus_cookie`, `chorus_fruit_grain`, dried / succulent / flower tea | Direct: crate, pie + slice. Pie slice is the same concept twice. Fruits Delight chorus jam / jello and Create Central Kitchen chorus pies (recipe-only) also exist |
| Shulker | `shulker_filet`, `shulker_mollusk`, `shulker_bowl`, `stuffed_shulker` (+ bowl) | `shulker_meat` + slice, `roasted_shulker_meat` + slice, `grilled_shulker`, `shulker_omelette`, `shulker_soup`, `stir_fried_shulker_meat` | Direct: both turn shulkers into meat and dishes. Needs a shared tag |
| Enderman | `enderman_sight`, `sight_fragment`, `uncanny_cookies` | `enderman_gristle`, `enderman_gristle_stew`, `ender_noodle`, `ender_sausage` | Same mob, different drop; both are knife/loot-modifier drops |
| Endermite | `mite_crust`, `endermite_stew` (+ wood) | `raw_ender_mite_meat`, `dried_endermite_meat` | Same mob, two drops; tag `forge:raw_ender_mite_meat` is End's only |
| Pearl | `pearl_pasta` (+ wood), `ender_paella` (+ wood), `strange_eclair`, `crispy_skewer`, `crawling_sandwich`, `twisted_cereal` | `ender_pearl_grain`, `ender_bamboo_rice`, `ender_congee`, `stuffed_rice_cake` | Rice-style dishes overlap the pearl pasta / paella idea |
| Unique to End's | | Dragon meat line (`raw_dragon_meat`, `roasted_dragon_meat`, `dragon_leg`, `dragon_meat_stew`, steak, smoked leg), dragon egg line (`fried_dragon_egg`, `steamed_dragon_egg`, `liquid_dragon_egg`), dragon tooth / egg shell / end stone / purpur knives, bubble tea, dragon breath soda / soup | Dragon meat has no equivalent in the pack. Dropped by the Ender Dragon when killed with a tool from the `ends_delight:dragon_loot_tools` tag, or with a Nether's Delight machete (the `nd_add_*` modifiers) |
| Unique to Ender's | `shulker_bowl` set, wooden-bowl variants of every stew | | |

Files in End's Delight touch `create` (belt-upright tag) and `forge:tools/knives`; it adds knife tags, so its four
knives join the knife set the pack tunes (`tuneTools`). Its loot modifiers come in two sets (`add_*` and `nd_add_*`),
the `nd_` set being the same drops for Nether's Delight machetes (installed), so machetes can harvest dragon, shulker, endermite and enderman parts too.

Open decision: keep both, keep one, or keep both and merge the duplicated ingredient lines (chorus crate, shulker meat
tags). Recommendation: keep both (little real clash beyond the stove and chorus pie), tag the shared ingredients, and
let the owner pick which chorus pie the pack's fruit/jam recipes use.

## 2. Integration checklist (End's rows of `mod-additions #4` / `#9`)

### 2.1 Integration work common to all five (checklist for `mod-additions #4`)

| `mod_sides.md` rows | One row per jar: all five are `both`, none has a library dependency beyond Farmer's Delight (Oceanic: check AppleSkin / JEED / JEI entries) |
| Tag unification | Squid tentacles, shulker meat, sea pickles, shrimp, chorus pie slices; add through `global.tags` |
| Food tuning | Run the new items through the food-tuning rules and the saturation word; the pack's `food_types.json` generator reads `/dumpall` output |
| Cans | Decide which new foods get a can type (`gen_can_types.py`) |
| JEI / names | JEI coverage and missing-names audit |
| Loot | Several loot modifiers target the same mobs (squid x3, shulker x2, enderman x2); check the loot system and the mob-drop rules |
| Advancements | None of these mods may use advancements for unlocks (pack drops them) |
| Done docs | Writeup, test list, changelog bullet (`unreleased.md`) on each integration step |

## 3. Planned (scratchpad 2026-10-24)

Rows added to [TODO](todo/todo.csv); nothing is built, so the test list stays empty.

- [TODO](todo/todo.csv) `largecontent/mod-additions #4`: gains the succulent and fungus options, tracked as
  `largecontent/mod-additions #15`.
- [TODO](todo/todo.csv) `largecontent/mod-additions #15`: decide whether `chorus_succulent` (a worldgen plant, 9 food recipes) is kept
  or replaced, and widen the fungus inputs (crimson fungus today) to more End and Nether fungi with `ports/fungiport`.
  Open: keep or replace the succulent.

## 3.1 Newer jars reviewed (2026-10-25)

Plans only; nothing here is built. The newer jars sit in `DecompiledMods/` as references and are **not** 1.19.2 builds, so
nothing is installed from them: `endersdelight-1.1.4.jar` (1.20.1; installed is 1.2.2, whose number is higher only because the
1.20 line is numbered separately) and `ends_delight-2.6.1+forge.1.20.1.jar` (installed is 2.1). Both newer jars declare MIT
(`mods.toml`, no LICENSE file); the installed Ender's 1.2.2 declares **All rights reserved** (see 3.2). Anything adopted is
rebuilt in the pack, same behavior, no old-version or cross-mod conversions. The diff was made against the installed jars.

Real new content is in Ender's Delight only (4 End plants, 6 items, 1 structure, 2 block loot tables). End's Delight 2.6.1 has
no new items; its changes are drops, recipes and tags.

### Decided 2026-10-25

**Ender's Delight: plants and the Void Pepper**

| Change | Decision | Plan |
|---|---|---|
| 4 new End plants: **Amberveils** (`amberveil_mushroom`, drops `amberveil`), **Ethereal Saffron** (`ethereal_saffron_bush`, drops `ethereal_saffron`), **Chorusflame** (`chorus_flame_block`, age 0 to 2, drops `chorusflame`: 1 / 2 / 3 by age, Fortune adds), **Void Pepper Sprout** (`voidpepper_block`, drops `voidpepper`) | Fold into the pack's wild plant generation | One rule per plant in `wild_crops.json` ([briefs/farming_wild-crops.md](briefs/farming_wild-crops.md), applier `wild_crops.js`), End land biomes only (the mod used barrens, highlands, midlands, small islands; chance 1 in 10 / 15 / 15 / 25 per chunk for amberveil / chorusflame / void pepper / saffron). Do not ship the mod's four biome modifiers (they would double the generation). Densities go in the generator's table like the other wild crops |
| **Void Pepper** is a spice | Mark it for the spice work | `crushed_voidpepper` (and `voidpepper`) are the first members of a `#creativedelight:spices` tag, created with the spice work in [briefs/food_seasoning.md](briefs/food_seasoning.md) (it says there is no pepper or spice item in the dictionary today). Until then it is only an ingredient. Saffron is a spice candidate too: see "needs a decision" |
| Void Pepper **behavior** | Implement it | The sprout is a multiface block (one boolean per face, glow-lichen style, per-face collision shape) with `spreading` and `pepper` states. Random tick (2026-11-23, `creative-delight-members #4`): a tick that passes the soil tier's chance fruits an unfruited sprout; it no longer spreads (was: 2/3 spread to a free spot within 7 blocks that touches end stone, 1/3 fruit). The `spreading` state stays and drives nothing. A fruiting sprout drops 3 `voidpepper`, a non-fruiting one 1 (Fortune adds to both). Needs Java (multiface shapes, a block entity that stores its origin), so a small in-tree mod in the `incubationAdditions` pattern, e.g. `development/endersDelightAdditions`, plus a `mod_sides.md` row. The `end_flames` particle (Chorusflame) comes with it. Confirm the in-tree mod route before building |
| **Ground rule** for all 4 plants | Survive and grow only on **end stone** (slower) and **tilled end stone** (faster) | Tilled end stone is Endercrop's `endercrop:tilled_end_stone` (installed; a `FarmBlock`, dry and moist textures). The mod's bush base class also allowed any farmland: drop that. Put the two soils in tags (e.g. `end_plant_soil_slow`, `end_plant_soil_fast`) so a third soil can be added without code, and the growth chance per tier in CEConfig. Amberveils and Ethereal Saffron have **no growth stage** in the mod (place and pick), so "grow" needs a design: give them an age stage with a random-tick growth like Chorusflame, wild ones spawning mature. Open: does Endercrop's moist / dry state count as two speeds |
| **Fertile end stone** | Mark as future | A new block above tilled end stone. **Craft and texture are not designed**; role beyond "best soil" is open. Listed here so the soil tags leave room for it |

**Ender's Delight: structure, loot and recipes**

| Change | Decision | Plan |
|---|---|---|
| New structure **End House** (`end_house`: jigsaw pool, 25 / 15 spacing, End highlands and midlands, `beard_thin`; the template `end_house.nbt` has no chests, barrels or spawners, so it needs no loot table) | Same pool as the End pillager towers | Add it to the `type/end_constructed` tag in `structure_tags.json` and give it a biome fit; the pack's group grid and spacing replace the mod's own `structure_set`. Note: the Mysticrift End pillager tower is today in `land/end` and in `group/pillager_settlements`, **not** in `type/end_constructed` (that tag holds end cities, MES, Philip's End ruins and gate fortress). Which of the two the user means is a decision below. The mod uses its own structure type (`EndHouseStructure`, not read yet): check whether it is only `minecraft:jigsaw` with a surface check, and if so use plain jigsaw so no Java is needed. Terrain: the soft-beard adaptation system |
| **Uncanny Cookies**: newer recipe is 1 mite crust + sugar + 2 wheat for 1 (was mite crust + 2 wheat for 8), plus the `supplementaries:cookies` tag | Keep the current implementation | No change. The cookie is already in the mixed jar families ([mixed_jars.md](mixed_jars.md)) |
| **Chorus Crate and End Stone Stove** loot tables | Checked | See "Loot table check" below: the installed 1.2.2 jar has none, so both drop nothing today. Add self-drop tables (the newer jar's two files are plain self drops) |
| Mob loot that needs a knife | JEI info lines and tooltips | See "Knife drops" below |
| 5 new **dishes** | Not mentioned; listed so none is lost | See the dish table below |

*Loot table check (installed `endersdelight-1.19-1.2.2`).* The jar ships `loot_modifiers` and tags only; it has **no
`loot_tables`** directory, and the pack has none for it either (`kubejs/data` has no `endersdelight`). Of its four blocks
(`chorus_crate`, `chorus_pie`, `endstone_stove`, `stuffed_shulker_block`) the newer jar adds tables for the crate and the
stove only (both drop themselves). So in survival the crate and the stove drop nothing when broken, by the jar's contents;
**not yet seen in game** (queue the check). Fix: two self-drop loot tables in `kubejs/data/endersdelight/loot_tables/blocks/`,
and mining tags (the newer jar tags the crate for axes and the stove for pickaxes; the pack's `blocktags.js` lists
`chorus_crate` only in the BlockRunner wood list, which is a different tag). The pie and the stuffed shulker block behave
like Farmer's Delight feast blocks and got no table in the newer jar either.

*Knife drops (JEI info lines and tooltips).* Mob loot that needs a knife (`farmersdelight:tools/knives`):

| Item | Mod | Mob | Newer jar's info line |
|---|---|---|---|
| Enderman Sight | Ender's | Enderman | "Obtained by killing an Enderman with a Knife" |
| Mite Crust | Ender's | Endermite | "Obtained by killing an Endermite with a Knife" |
| Shulker Mollusk | Ender's | Shulker | "Obtained by killing a Shulker with a Knife" |
| Enderman Gristle | End's | Enderman | none in the mod |
| Raw Ender Mite Meat, Dried Endermite Meat | End's | Endermite | none in the mod |
| Shulker Meat | End's | Shulker | none in the mod |

Add a JEI info page and an item tooltip for each (same pattern as the shrimp and caviar pages in
[ocean_delight.md](ocean_delight.md) section 5; tooltips per [tooltips.md](tooltips.md)). The "Knife and Machete Drops"
JEI tab ([jei_world_tabs.md](jei_world_tabs.md)) lists the active loot modifiers separately and is unaffected.

**End's Delight: dragon, tea, knife**

| Change | Decision | Plan |
|---|---|---|
| **Dragon drops**: in 2.1, raw dragon meat, dragon leg and dragon tooth drop only when the Ender Dragon is killed with a tool in the `ends_delight:dragon_loot_tools` tag, or with a Nether's Delight machete. 2.6.1 drops them with **no tool** and adds extra meat and an extra tooth when killed with a knife | Adopt: no tool needed, tooltip about the knife extras | Override the three `add_dragon_*` loot modifiers in `kubejs/data` without the killer tool condition, and add two extras gated on `farmersdelight:tools/knives` (use `farmersdelight:add_item`; the newer meat extra uses an `ends_delight:dragon_leg` serializer type, check which types 2.1 registers). Tooltip on Raw Dragon Meat, Dragon Leg and Dragon Tooth: extra drops when the dragon is killed with a knife. Add the extras to the JEI info page. The `dragon_loot_tools` tag becomes unused. There is no existing "no tool needed" row in the TODO; this is its own change |
| **Machete drops** (the seven `nd_add_*` modifiers: dragon meat / leg / tooth, endermite meat, dried endermite meat, shulker meat, enderman gristle, for Nether's Delight machetes) | Mark for a future machete review | Leave them active as in 2.1 (2.6.1 removed them all). The review decides, together with the other machete drops, whether machetes keep harvesting End parts |
| **Dragon Tooth Knife** recipe: 2.6.1 smiths the Dragon Egg Shell Knife with a Dragon Tooth (plus the 1.20 netherite upgrade template); 2.1 crafts them shapeless | Adopt the smithing recipe; mark for the End gear system | 1.19.2 smithing has two inputs, so: base = egg shell knife, addition = dragon tooth, no template. Through `global.NCH.smithing(...)`, replacing the shapeless craft. **Future:** fold into the End gear system with the other above-netherite recipes, values from CEConfig ([TODO](todo/todo.csv) `gear #12` "End gear recipes configurable", dragon gear) |
| **Chorus Succulent** (worldgen plant, 9 food recipes): 2.1 has a malformed single file (`worldgen/configured-feature/configured-feature.json`, a folder name the game does not read) plus a Java feature; 2.6.1 has a proper configured + placed feature and a biome modifier | Add to the current world generation system | A `wild_crops.json` rule like the Ender's plants, End biomes. First confirm whether 2.1 generates any succulent in the End at all (scratch check). Answers the "keep or replace the succulent" half of `largecontent/mod-additions #15` with **keep** (the row itself is not edited yet) |
| **Bubble Tea** (and its pot / Respite recipes) | Mark: original recipe in the Respite brewing, a more expensive version in the Cooking Pot; leave current for now | The Respite brewing recipe stays as 2.1 has it: Chorus Fruit Milk Tea + Ender Pearl Grain. 2.1 already has a Cooking Pot recipe too (milk + chorus fruit or grain + ender pearl grain, unchanged in 2.6.1, so it is live in the pack today); 2.6.1 only drops the Respite one (3.3). The pot version should cost **more** than the Respite one, so the live pot recipe changes; amount to decide. Nothing changes now. Related: [TODO](todo/todo.csv) `food/drinks #7` (teas in both the Kettle and the pot; the pot uses 2 fruit per tea) |

**Ender's Delight: the 5 new dishes** (all served in the Shulker Bowl; no wooden-bowl variants exist for them, and the
newer jar dropped the Twisted Cereal wooden-bowl recipe, an item the pack already removes)

| Dish | Pot recipe | Food (hunger / saturation) and effect |
|---|---|---|
| Amberveil Stew | amberveil, crushed void pepper, ethereal saffron, chorus flower | 4 / 0.5, Regeneration 0:30 |
| Amberveiled Curry | amberveil, crushed void pepper, chorus flower | 5 / 0.5, Absorption 3:00 |
| Veil of Flames Risotto | amberveil, ethereal saffron, chorus flower | 7 / 0.9, Fire Resistance 2:00 |
| End Chicken Curry (was Chicken Curry; renamed 2026-11-01, Large Meals keeps the name) | amberveil, ethereal saffron, crushed void pepper, chicken, chicken cuts, rice | 7 / 0.9, Nourishment 5:00 |
| Steak With French Fries | crushed void pepper, beef, milk bottle, potato | 6 / 0.7 |

Crushed Void Pepper: Farmer's Delight knife, voidpepper to 2; Create milling, voidpepper to 2 with a 30% chance of a third.
Through the item dictionary, `global.NCH`, food tuning and a can decision like any new food (the section 3 checklist). The item dictionary has no other saffron, risotto or fries; it has three other curries (coconut, tea, adzuki) under different names, so no merge.

### Other End changes that need a decision

| Change | Why it needs a decision | Recommendation |
|---|---|---|
| **Which pool for the End House** | The tower is in `group/pillager_settlements` (47 members, one shared grid with the outposts) and `land/end`; `type/end_constructed` does not list it. The house is a house, not a pillager camp | `type/end_constructed` plus its own biome fit; do not put it on the pillager grid. Resolve with the pending "Nether / End / underground grouping pass" of 7.1. Also decide whether the tower should join `type/end_constructed` |
| **House biomes**: mod uses End highlands and midlands only | The tower uses all `land/end` biomes | Highlands and midlands (as the mod), unless the biome-fit pass says otherwise |
| **Saffron as a spice** | It is the classic spice but the user named only Void Pepper | Yes, add Ethereal Saffron to the spice tag with the spice work |
| **Tea moves** (End's 2.6.1 drops the Respite brewing of Chorus Flower Tea and Chorus Fruit Milk Tea, like the Bubble Tea; their pot recipes are in 2.1 already) | Same pattern as the Bubble Tea decision | Same rule: Respite keeps the original, the pot gets a pricier version, with `food/drinks #7` |
| **`forge:storage_blocks/chorus_fruit`** tag (new in 2.6.1: End's `chorus_fruit_crate`) | Would join End's crate with Ender's `chorus_crate`; the TODO "chorus crate machine unpacking missing" is the same crate | Yes: tag both crates through `global.tags`, one unpack route for both |
| **Mortar / spice route for Crushed Void Pepper** | The pack has a mortar catalog; the mod offers knife and Create milling only | Add mortar if the spice work uses it for other spices; otherwise knife and milling only |
| **Stuffed Shulker message**: "You need a Shulker Bowl to eat this" (was "a bowl") | One-line lang fix | Adopt through a lang override |
| **Chorusflame, Amberveils, Saffron as farmable crops** | No seeds exist: the items place the block. Do the plants replant, or only generate wild | Plant from the item (as the mod), farmable on the two soils; confirm |
| **1.20 data-only changes**: `was_watered` damage type and renamed death message key, `enderman_gristle_teleport` damage type, Create belt tag, 1.20 loot / tag folder renames | Not applicable to 1.19.2 (damage sources are Java here) | No action |

### Proposed checks (queue when built)

| ID | Check |
|---|---|
| EDL-01 | A broken Chorus Crate and End Stone Stove drop themselves (first run on the unchanged pack to confirm they drop nothing today) |
| EDL-02 | The 4 plants generate wild in the End on end stone only, at the table's density; none generates twice |
| EDL-03 | Each plant places and survives only on end stone and tilled end stone; breaks on farmland, dirt, grass |
| EDL-04 | Growth is slower on end stone than on tilled end stone (measure over 20 random-tick samples) |
| EDL-05 | Void Pepper Sprout does not spread (2026-11-23, was: spreads within 7 blocks); a random tick fruits it; drops 3 when fruiting, 1 when not |
| EDL-06 | End House generates in the chosen biomes, on the chosen pool's spacing; no chests; never over the void or below y 50 |
| EDL-07 | Dragon killed bare-handed drops meat, leg and tooth; with a knife it drops extra meat and an extra tooth |
| EDL-08 | Tooltips and JEI pages on the knife drops (6 items) and on the dragon drops |
| EDL-09 | Dragon Tooth Knife smithed from the egg shell knife and a tooth; the shapeless craft is gone |
| EDL-10 | Chorus Succulent generates in the End (and whether it did before) |

Changelog: no bullet yet (plans only). The bullets come with the build.

## 3.2 Ender's Delight devmods evaluation (method pass, 2026-10-25)

The [devmods_evaluation.md](devmods_evaluation.md) method run on `endersdelight-1.19-1.2.2` -> `endersdelight-1.1.4`
(`tools/jar_diff.py`, `javap` on `ModFoods` / `ModItems` / `ModBlocks` / `EndHouseStructure`, template NBT read). It confirms
3.1 (77 files added, 1 removed, 17 changed; the 14 new lang keys are the 4 plants, 6 items, 3 JEI info lines and the death
message) and adds the following. TODO: `largecontent/mod-additions #28`.

| Finding | Class | Decision |
|---|---|---|
| **Licence:** 1.1.4 declares `license="MIT"` (author Axedgaming); the installed 1.2.2 declares "All rights reserved" (Ax3dgaming and Furti Two). The MIT grant covers what 1.1.4 ships, which includes art for all 28 existing items | license | owner's call: this may open a third route beside [creative_delight.md](creative_delight.md) 2.1 (a) / (b): a 1.19.2 build made from the MIT 1.1.4 sources and assets. Open question: does Furti Two's part of 1.2.2 appear in 1.1.4 (1.1.4 lists only Axedgaming)? Ask upstream before relying on it |
| Food values of the 13 existing food definitions (finger, meal, feast, pasta, diet and the rest) | value change | none: identical. Only the 5 new dish foods are added (values in the dish table above) |
| The 5 wooden-bowl variants (`chorus_stew_wood`, `endermite_stew_wood`, `ender_paella_wood`, `pearl_pasta_wood`, `twisted_cereal_wood`) are no longer registered | removal | none: the pack already removes all five (`removed_items.js`, `cooking.js`) |
| 12 retextured items: Strange Eclair, Mite Crust, Shulker Bowl, Pearl Pasta, Ender Paella, Chorus Stew, Stuffed Shulker (block item and bowl), Sight Fragment, Enderman Sight, Twisted Cereal, Endermite Stew. Most are small touch-ups; Mite Crust is reshaped, and the Stuffed Shulker bowl item goes from a wooden bowl to a Shulker Bowl | art | proposed: carry over at least the Stuffed Shulker bowl (matches the "Shulker Bowl" lang fix above) as a resource-pack override, MIT notice with it; the other 11 owner's call |
| **End House structure type** (open in 3.1): `EndHouseStructure` is plain jigsaw (same fields as `minecraft:jigsaw`, size 1, max distance 64) plus one check: skip unless the world-surface height at the chunk center is 50 or more, so it never spawns over the void | code | use `minecraft:jigsaw` and rebuild the height check in the pack (ground matching, [structure_tuning.md](structure_tuning.md) 3.8, only swaps base blocks and does not reject a void start): check first whether an existing biome-fit or placement filter already covers it, else a small Creative Common check; add the void case to EDL-06 |
| End House template: `end_house.nbt` is a 1.20.1 save (DataVersion 3465), 9 x 6 x 16, no entities, no containers. It places `amberveil_mushroom`, `chorus_flame_block`, `voidpepper_block` and `endstone_stove`, plus a Farmer's Delight skillet; all vanilla blocks exist in 1.19.2 | format | the house ships only after the plants exist (else those blocks load as air); re-save at 1.19.2 DataVersion through `port_structure_jars.py` |
| `examplemod.mixins.json` (empty, its one client mixin class is not in the jar), `accesstransformer.cfg`, particle and block entity registries, `ModTags` dropped (tags now data-only) | code-only | skip |

## 3.3 End's Delight devmods evaluation (method pass, 2026-10-25)

The [devmods_evaluation.md](devmods_evaluation.md) method run on `ends_delight-1.19.2-2.1` -> `ends_delight-2.6.1+forge.1.20.1`
(`tools/jar_diff.py`, both jars decompiled with Vineflower: `FoodList`, item and material registries, item and block
classes). 8 files added, 11 removed, 37 changed; no item, block or lang name added or removed (the only lang change is
3 tooltip keys renamed for FD 1.3's `TextUtils`). It confirms 3.1 (dragon drops, `nd_` machete modifiers removed, smithed
Dragon Tooth Knife, succulent worldgen, `forge:storage_blocks/chorus_fruit`) and adds the following. Both jars are MIT,
author FoggyHillside. TODO: `largecontent/mod-additions #29`.

| Finding | Class | Decision |
|---|---|---|
| **Tea recipes** (correction to 3.1): 2.1 already ships Cooking Pot recipes for Bubble Tea, Chorus Fruit Milk Tea and Chorus Flower Tea, identical in 2.6.1; 2.6.1 only removes the three Respite brewing recipes. The pot Bubble Tea takes milk + chorus fruit or grain + ender pearl grain, so it does not need a Milk Tea as the Respite one does | data | 3.1 decision stands (Respite keeps the original); "pot costs more" means changing the live pot recipes, with `food/drinks #7` |
| **Knife tiers:** Dragon Egg Shell mining speed 4 -> 6, enchantability 5 -> 14. Dragon Tooth mining speed 4 -> 8, harvest level 2 -> 3, enchantability 5 -> 10, repair item Bone Block -> Dragon Tooth (the Bone Block looks like an upstream slip). Durability and damage unchanged; End Stone and Purpur unchanged. `tuneTools` does not touch these knives today | value change (Java tier) | proposed: carry over the Dragon Tooth repair fix; the speed / level / enchantability values go to the End gear review (`gear #12`) with the smithing recipe |
| **Dragon Breath and Chorus Soup:** 2.1 teleports and clears one milk-curable harmful effect; 2.6.1 only teleports (now a drink), while its tooltip still says it clears a debuff | behavior | keep 2.1 (2.6.1 looks like a regression) |
| 13 retextures: Shulker Meat and Slice, Roasted Shulker Meat and Slice, Stir-Fried Shulker Meat, Shulker Omelette, Raw Ender Sausage, Ender Sausage, Dragon Leg, Smoked Dragon Leg, Chorus Fruit Wine, and the Dragon Meat Stew / Steamed Dragon Egg feast detail. Redraws of the same items (sausages and the omelette reshaped, the rest touch-ups) | art | owner's call; MIT, so a resource-pack override with the notice is possible |
| Food values (all 46 definitions), stack sizes, bowl / bottle remainders, sneak-to-teleport on the cookie, rice cake and pies, Enderman Gristle teleport, config options | none | unchanged (the gristle items gain FD's effect tooltip only) |
| End Stove rebuilt on FD 1.3's `AbstractStoveBlockEntity` (same 6 slots, campfire recipes); chorus pie model parent `pie` -> `template_pie`; `enderman_gristle_teleport` damage type; package rename; `zh_tw` lang; advancement root | code-only / format | skip (same behavior, or 1.20 only) |

## 4. Status

| Item | Status |
|---|---|
| Newer-jar review (sections 3.1, 3.2, 3.3) | Written 2026-10-25 |
| Overlap survey (section 1) | Written 2026-10-23 |
| End's 2.6.1 changes, Ender's 1.1.4 content, End House, integration rows (section 5) | BUILT 2026-10-25 in the CD jar (`creativedelight-1.0.0.jar` with `repackedEnds-1.19.2-2.1-ce-19.2-02`, `endersAdditions-1.1.4-ce-19.2-01`); shipped 1.1.03; scratch per 5.6; EN- rows not run in game (deep scan 2026-11-02) |
| Food tuning, cans, names audit for the new items | Open: needs `/dumpall` after install (section 5.5) |
| Tower spacing / End grouping pass; strict y 50 House check | Open decisions (section 5.5) |
| Ender's 1.1.4 art and data via donor jar (`members #9`, section 5.3) | BUILT 2026-11-01, folded into `repackedEnds` -03 on 2026-11-02 (row below; donor read unchanged) (`endersAdditions-1.1.4-ce-19.2-03` in the CD jar; in `mods/` since the CD jar of 2026-11-02 14:01, not played); needs `enders_upstream/endersdelight-1.1.4.jar` on server and clients; SQ-DNR-E queued, not run (not in r1102b's scope); donor route kept, member merged into End's (5.9) |
| Ender's 1.1.4 content merged into the End's member (`members #46`, plan J1, section 5.9) | BUILT 2026-11-02 (`repackedEnds-1.19.2-2.1-ce-19.2-03`, two mods in one jar); nested in the CD jar installed 2026-11-02 23:16 (and 2026-11-03 00:08); old member `members/enders` deleted; not booted; SQ-ENM-01 to -05 queued (SQ-CDJ6) |

## 5. Built 2026-10-25

Owner decisions of 2026-10-25 (this session) on top of 3.1: both mods' changes; Ender's 1.1.4 content in a new CD member
with `endersdelight:` ids; Amberveils and Ethereal Saffron stay place-and-pick (no growth stage); End House and the
Mysticrift End tower in `type/end_constructed`; mortar route for Crushed Void Pepper; only Void Pepper is a spice
(saffron not); all 25 retextures; machete dragon kills give the knife extras; heatless grid routes for End's pot meals too.

### 5.1 End's Delight (member `repackedEnds`, overlay)

| Change | Where |
|---|---|
| Dragon drops with no tool (2.1's dragon_meat 5 to 7, dragon_leg 2, dragon_tooth 1 or 2); knife extras +2 meat, +1 tooth (2.6.1's files); machete: `nd_add_dragon_meat` / `_tooth` rewritten to the same extras, `nd_add_dragon_leg` taken off the list; the other four `nd_` (mob parts) unchanged. `dragon_loot_tools` tag now unused | `members/ends/src/main/resources/data/ends_delight/loot_modifiers/`, `data/forge/loot_modifiers/global_loot_modifiers.json` (pinned in `replaced_resources`) |
| Dragon Tooth tier repairs with a Dragon Tooth (was Bone Block); other tier values stay 2.1's (`gear #12`) | overlay mixin `com.SaintAlfonzo.creativedelight.ends.mixin.DragonToothTierMixin` (target `MaterialRegistry$4.m_6282_`), `ends_delight.ce.mixins.json` |
| 13 retextures from 2.6.1 | overlay `assets/ends_delight/textures/`, pinned; NOTICE updated |
| Dragon Tooth Knife smithed (egg shell knife + tooth), shapeless craft removed; crimson fungus inputs of Assorted Salad, Roasted Dragon Steak, Dragon Leg with Sauce -> `#creativedelight:cookable_fungi` (crimson, warped, inky cap, morel, truffle; Ender Noodle already took 4 options, unchanged); End's crate unpack removed (shared route); heatless grid routes for the 9 pot meals | `kubejs/data/creativedelight/kubejs/ends_delight/recipes.js` |
| Tags: crate in `forge:storage_blocks/chorus_fruit` (block: axe), pie slice in `#creativedelight:chorus_pie_slice`, shulker meat and slice in `#endersdelight:shulker_loot`, the fungus tag | `ends_delight/tags.js` |
| Chorus Succulent kept: 2.1 places it from Java (`ends_delight:chorus_succulent`, 1 in 8 chunks, 20 tries) in End Highlands; now the wild-crops rule `chorus_succulent` with the same feature type and biome, 2.1's modifier `forge:none` | `_worldgen/wild_crops.json`, `worldgen/*/wild/chorus_succulent.json` |
| Drop tooltips and JEI pages (7 items) | `kubejs/assets/creativedelight/kubejs/ends_delight/` |

### 5.2 Ender's Delight (non-member, pack rows in CD's `endersdelight` folder)

| Change | Where |
|---|---|
| One unpack route for both crates (`#forge:storage_blocks/chorus_fruit` -> 9 chorus fruit), Ender's unpack removed | `endersdelight/recipes.js` |
| Mining tags (crate axe, stove pickaxe), Shulker Filet in `#forge:shulker_meat` (End's pot meals take it), pie slice tag, soils, spice tag | `endersdelight/tags.js` |
| Self-drop loot tables for Chorus Crate and Endstone Stove (1.1.4's files) | `enders_additions` jar `data/endersdelight/loot_tables/blocks/` |
| 12 retextures from 1.1.4 (MIT notice beside them) | `kubejs/assets/endersdelight/textures/item/` (the KubeJS pack sits above mod jars; a member jar cannot override the ARR jar's paths) |
| Knife drop tooltips and JEI pages (sight, crust, mollusk); "You need a Shulker Bowl to eat this" | `kubejs/assets/creativedelight/kubejs/endersdelight/client.js` |

### 5.3 Ender's 1.1.4 content (mod `endersadditions`, `enders_additions` before 2026-11-23)

**Owner decision 2026-11-02 (superseding): the 1.2.2 donor route is dropped (creative_delight.md 38.5). Ender's 1.2.2 stays its own jar; this member's content folds into the End's member (done 2026-11-02, section 5.9) and registers whether or not `endersdelight` is present (plan J1.2; old worlds without Ender's may lose the 1.2.2 items, accepted).** Earlier decision, void: Owner decision 2026-11-02: Ender's Delight 1.2.2 itself is also nested in Creative Delight on the Oceanic donor route** (our own code for every upstream id, art and data read from the unmodified `enders_upstream/endersdelight-1.2.2.jar`, nothing of it shipped, the installed jar leaves `mods/`), absorbing this member. TODO `creativedelight/members #33`; plan in creative_delight.md 38.1. Not built.


Mod id `endersadditions` (`enders_additions` until 2026-11-23, renamed for DR-C10; see 5.9), registers under `endersdelight:` (Forge may log an "alternative prefix" warning); hard
dependency on `farmersdelight`, optional (load-after) on `endersdelight` since the merge (5.9; before: hard). Build guard `checkNoArrResources` fails on any path the ARR jar has.
Blocks `amberveil_mushroom`, `ethereal_saffron_bush`, `chorus_flame_block` (age 0 to 2), `voidpepper_block` (multiface,
no block entity: 1.1.4's was dead code); items `amberveil`, `ethereal_saffron`, `chorusflame`, `voidpepper`,
`crushed_voidpepper` and five Shulker Bowl dishes (1.1.4 food values: stew and curry also give Speed 2:00). Names:
the pepper item reads "Void Pepper", the spice "Crushed Void Pepper" (1.1.4: "Void Pepper Sprout" / "Void Pepper").

- Soil: all four survive only on `#creativedelight:end_plant_soil_slow` (end stone) or `_fast` (Endercrop's tilled end
  stone); the void pepper on any attached face. Growth chances in `config/endersadditions-common.toml [growth]`:
  `chorusflameGrowthSlow` 0.1, `chorusflameGrowthFast` 0.2 (1.1.4: 1/5), `voidpepperTickSlow` 0.5, `voidpepperTickFast` 1.0 (since 2026-11-23: the chance per random tick to fruit; the sprout no longer spreads).
- Void pepper blockstate fixed so the plain and fruiting vines no longer overlap. (Spread, and its wait for loaded chunks, removed 2026-11-23.)
- Recipes (`endersdelight/additions.js`): 1.1.4's five pot recipes; heatless grid routes; knife 1 -> 2 crushed;
  `foodGrinding` (milling 2 + 30%, mortar 2; no crushing wheel). Spice tag `#creativedelight:spices` = the two peppers.
- Wild: `end_amberveil` (1 in 10), `end_chorusflame` (15), `end_saffron` (25), `end_voidpepper` (15), 1.1.4's patches
  but each block on end stone; biomes: the four vanilla End land biomes plus Nullscape's crystal peaks, shadowlands,
  void barrens. `tools/gen_crop_worldgen_table.py` now accepts registered non-Overworld biomes in `add` and knows the
  five End crops.
- Not ported: the `end_flames` particle (1.1.4 uses it on its own stove only).

**Donor jar (2026-11-01, TODO `creativedelight/members #9`, owner: donor route in case of license issues).** The member
jar (`endersAdditions-1.1.4-ce-19.2-03`) no longer carries any 1.1.4 file. The art and data are read at load from the
unmodified `endersdelight-1.1.4.jar` (sha1 `d1541d70c7dbae71c2a7e1693f512f2166908802`) in `<game dir>/enders_upstream/`
(`upstream/UpstreamJars`, shared `DonorJars` / `BuiltInPacks`), as two always-on bottom packs `enders_upstream_assets` /
`enders_upstream_data`; the game stops with a message naming the folder and file when it is missing or a different file.
`upstream/EndersTranslator` takes only the 48 listed paths (the set the member shipped, reviewed 2026-10-25), none of
which exists in the installed 1.2.2 jar, so 1.2.2's own look and data are untouched. Still in the jar: our code,
`mods.toml`, `pack.mcmeta`, the lang file (our names for the 1.1.4 keys) and the MIT notice. Build guard
`checkNoArrResources` now checks against both the 1.2.2 jar and the donor.

Review of the shipped files against the donor: 38 assets and 4 data files were byte-identical (blockstates, models,
textures, the End House pool and set); `end_house.nbt` and the `endstone_stove` table differed only in compression /
formatting (same content). Edited, now done in memory by the translator: the `voidpepper_block` blockstate (each
multipart case states `pepper`, so plain and fruiting vines no longer overlap), the `end_house` structure (type
`minecraft:jigsaw`, `minecraft:` biome ids), the six block loot tables (1.20 `random_sequence` dropped, `type`
`minecraft:block`; Chorus Crate also gets `survives_explosion`). An offline harness checked that all 48 translated files
equal the previously shipped ones (JSON compared as data), so nothing changes in game. Registry ids unchanged (same id
strings in `EABlocks` / `EAItems` as -01 and -02).

### 5.4 End House

Files in the member (`data/endersdelight/structures|worldgen/`), type `minecraft:jigsaw`. Tags `mod/endersdelight`,
`type/end_constructed`, `land/end` (end highlands and midlands, which `land/end` already was). No End group grid exists
yet, so the House keeps its own set (25/15). Soft beard; in `earth_fill/stone_base`, which cancels void starts (its
bottom layers read as all air), so the mod's y 50 check is covered except a solid low island. `tools/gen_structure_config.py`
now scans jars nested in `META-INF/jarjar/`. The Mysticrift End tower is in `type/end_constructed` too, but keeps its
`group/pillager_settlements` slots (a structure is in one group only).

### 5.5 Open

- Tower: keep on the pillager grid (now), standalone set, or a new `group/end_constructed` (the pending End pass).
- Strict y 50 House check (Creative Common `min_surface` tag proposal, ~40 lines) or earth fill only.
- After install: `/dumpall`, then the food tuning (`food_types.json`), can decision, names and JEI audits for the 10
  new items and End's integration rows; `/cdevgen run worldgen` (or `gen_structure_config.py` + `gen_structure_groups.py`).
- `food/drinks #7` (pot teas cost more), machete review, End gear values (`gear #12`) unchanged.

### 5.6 Tests

- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): PASS SQ-EDL-04, -06; OPEN (no verdict, rerun row written) SQ-EDL-03.
- **plan_scratch_bugfix_1103 2026-11-03 (built, CD jar 19:43 and Creative Brewing jar 19:45, not installed):** the switch is back:
  `members/ends/gradle.properties` `bundle_extra_mods=enders_additions`, and `writeMembersList` (CD and Creative Brewing
  `build.gradle`) writes every member's extra mod ids, so `creativedelight_members.txt` lists `enders_additions` and
  `CDConfig` gives it a `[members]` switch. Levitation: the reagent is `ends_delight:shulker_meat_slice` (shulker shell if
  the slice is missing), and `mix()` skips an unknown or empty reagent with a warning, so no boot stops without Ender's 1.2.2.
  Rerun SQ-ENM-03, -04b, -05b.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-ENM-02o, -01, -02, -04, -05, SQ-EDL-03; FAIL SQ-ENM-04b: the `[members] enders_additions` switch is gone: no row in `creativedelight_members.txt`, so always on (`CDConfig.readMembers`; build-logic members task); FAIL SQ-ENM-03: without endersdelight-1.19-1.2.2.jar, `MoreJSEvents.registerPotionBrewing` throws "Ingredient must have at least one item" and startup stops (Creative Brewing `potions.js` line 47, levitation reagent `endersdelight:shulker_filet`, no mod-loaded guard); SQ-ENM-05b OPEN: unrun, needs the boot without Ender's 1.2.2, blocked by SQ-ENM-03.

| ID | Check |
|---|---|
| EDL-01 | A broken Chorus Crate and Endstone Stove drop themselves; axe / pickaxe mine them faster |
| EDL-02 | The 4 plants generate wild in End land biomes on end stone only; none twice (no 1.1.4 modifiers) |
| EDL-03 | Each plant places and survives only on end stone and tilled end stone; breaks on farmland, dirt, grass, and when its soil goes |
| EDL-04 | Chorusflame and Void Pepper grow slower on end stone than tilled (config values to 0 stop growth) |
| EDL-05 | Void Pepper does not spread (2026-11-23; was: spreads within 7 blocks); a random tick fruits the sprout; drops 3 fruiting, 1 not (+Fortune); right face, no z-fighting |
| EDL-06 | End House in end highlands / midlands, no chests, floor on end stone, never over the void (earth fill log CANCELED); tower rate unchanged |
| EDL-07 | Dragon bare-handed: 5-7 meat, 2 legs, 1-2 teeth; knife and machete: +2 meat, +1 tooth |
| EDL-08 | Tooltips and JEI pages on the 7 End's and 3 Ender's drops |
| EDL-09 | Dragon Tooth Knife smithed from the egg shell knife and a tooth; no shapeless craft; repairs with a Dragon Tooth in the anvil |
| EDL-10 | Chorus Succulent generates in new End Highlands chunks at the old density, not twice |
| EDL-11 | The 5 dishes: pot and grid recipes, Shulker Bowl back, effects, steak fries no effect line |
| EDL-12 | Crushed Void Pepper by knife (2), Millstone (2 + 30%), mortar (2) |
| EDL-13 | Both crates unpack to 9 chorus fruit through one recipe; End's shulker-meat pot recipes take a Shulker Filet; fungus recipes take warped / inky cap / morel / truffle |
| EDL-14 | End's 9 heatless grid routes craft; Create does not auto-craft them |
| EDL-15 | 25 retextures show (Stuffed Shulker bowl item purple); Stuffed Shulker message names the Shulker Bowl |
| EDL-16 | Boot: `enders_additions` and `repackedEnds` mixin load, no missing model / texture for `endersdelight:` plants |

Scratch server 2026-10-26 (`scratch_queue.md` (removed 2026-12-01) run log): EDL-01, EDL-03, EDL-04, EDL-07, EDL-09 (anvil) and
EDL-16 (server half) PASSED (`tools/cdb_en_probe/cdb_en_probe.js`). The boot first failed on the Chorus Succulent configured
feature (type `ends_delight:chorus_succulent_feature`; registered id `ends_delight:chorus_succulent`), fixed. EDL-06 partial (house
located, ground check not run); EDL-02, EDL-05, EDL-08, EDL-10 to EDL-15 open.

Changelog: bullets added 2026-10-25 (Farming, Food, World Generation, Loot, Gear, Interface families).

Scratch r1102b (2026-11-02, `perf/runs/r1102b/s3/`): SQ-EDL-04 (dragon drops) and SQ-EDL-06 (knife repair) PASS again;
SQ-EDL-03 OPEN (soils and growth PASS; void pepper spreading, fruiting and the 3 / 1 drops not probed). Since 2026-11-23 the row checks that the sprout count stays 1 and the origin fruits.

### 5.7 Ender's Delight 1.2.2 inventory (`creativedelight/members #33` step 1, 2026-11-02)

Read from the installed `mods/endersdelight-1.19-1.2.2.jar` (ARR, mod id `endersdelight`, needs Farmer's Delight
`[1.19-1.2,)`, no mixins, no entities) against the pack. Inventory only: the member (`portedEnders`) is not built.

| Kind | Upstream 1.2.2 | Where the pack touches it |
|---|---|---|
| Items (24 + 4 block items) | chorus_juice, chorus_pie_slice, chorus_stew(_wood), crawling_sandwich, crispy_skewer, ender_paella(_wood), ender_shard, enderman_sight, endermite_stew(_wood), mite_crust, pearl_pasta(_wood), shulker_bowl, shulker_filet, shulker_mollusk, sight_fragment, strange_eclair, stuffed_shulker_bowl, twisted_cereal(_wood), uncanny_cookies | `item_dict.js` (41 `endersdelight:` keys, 1.1.4 content included), `food_dict.js`, `tool_dict.js` / `misc_dict.js` (shulker_bowl, the `_wood` stews, ender_shard, enderman_sight, sight_fragment, chorus_crate, endstone_stove), CD `endersdelight/food_types.js`, `placeable.js`, startup `endersdelight/can_types.js`, `creativedelight/baked_goods.js` (strange_eclair), Moonlight soft fluids (`chorus_stew`, `endermite_stew`) |
| Blocks (4) | chorus_crate, chorus_pie, endstone_stove, stuffed_shulker_block (blockstates: the same four) | `block_dict.js` (chorus_crate, endstone_stove); the stove is in Farmer's `heat_sources` block tag (upstream data) |
| Block entity (1) | endstone stove (FD stove behaviour: cooks up to 6 items on top, burns entities standing on it), with its renderer | Creative Common damage tags `burn_tick`, `fire` name the `endersdelight.endstone_stove` damage |
| Effect (1) | `endersdelight:phasing` (acts when the player is attacked, class `WhenPlayerIsAttacked`; exact behavior to read in game); damage source `wasWatered` | `ShieldConfig` default list (`endersdelight:phasing`), damage tags `armor_piercing`, `environmental` (`wasWatered`) |
| Recipes (21) | chorus_crate, chorus_fruit_from_crate, chorus_juice, chorus_pie, chorus_pie_slice, cooking/{chorus_stew, ender_paella, endermite_stew, pearl_pasta, stuffed_shulker}, crawling_sandwich, crispy_skewer, cutting/{ender_shard, shulker_filet, sight_fragment}, endstone_stove, shulker_bowl, strange_eclair, twisted_cereal, twisted_cereal_wood, uncanny_cookies | CD `endersdelight/recipes.js` removes and rebuilds 5 (chorus_fruit_from_crate, shulker_bowl, crispy_skewer, crawling_sandwich, twisted_cereal_wood) and adds the rest of its rows under `creativedelight:`; `ends_delight/recipes.js` shares the chorus crate unpack |
| Loot modifiers (4) | scavenging enderman sight (enderman), mite crust (endermite), shulker mollusk (shulker); slicing chorus pie | none in the pack (loot overhaul does not name them) |
| Tags (4 files) | `endersdelight:items/enderman_loot`, `enderman_sight`, `shulker_loot`; `farmersdelight:blocks/heat_sources` | CD `endersdelight/tags.js` and `ends_delight/tags.js` (End's shulker meat in `#endersdelight:shulker_loot`) |
| Lang (4 non-item keys) | `death.attack.wasWatered`, `effect.endersdelight.phasing`, `endersdelight.block.stuffed_shulker.use_shulker_bowl`, `itemGroup.endersdelighttab` | CD client `creativedelight/names.js` renames the 1.1.4 blocks only |
| Art | 51 textures, 46 models (28 item), 5 blockstates | read from the donor jar by the member, never copied (ARR) |
| Classes (30) | blocks (stove, pie, stuffed shulker feast), the stove block entity and renderer, items (consumable, drinkable, chorus juice, stew), foods, creative tab, JEI plugin, effect and attack hook, damage source, tags, data generator, text util | the member writes its own for each, from behavior |

- **Overlap with `enders_additions` (1.1.4 member):** none by id. 1.1.4's 14 registrations (amberveil, amberveil_mushroom,
  amberveil_stew, amberveiled_curry, chicken_curry, chorusflame, chorus_flame_block, crushed_voidpepper, ethereal_saffron,
  ethereal_saffron_bush, steak_fries, veil_of_flames_risotto, voidpepper, voidpepper_block) are not in 1.2.2; both use
  the `endersdelight` namespace, so folding them into one member (C2) is a merge of registers and donor reads, not a rename.
  The 1.1.4 End House structure and its 48 donor paths stay as they are.
- **Old worlds:** every id above and the four block state definitions must stay as 1.2.2 has them; nothing converts.
- **Member build (steps 2 to 5 of 38.1, not started):** our code for the 28 items, 4 blocks, the stove block entity, the
  Phasing effect and `wasWatered`; 1.2.2 art, models, lang, recipes, loot modifiers and tags read from
  `enders_upstream/endersdelight-1.2.2.jar` (sha1 to pin) beside the 1.1.4 file; then the standalone jar leaves `mods/`.

### 5.8 Shulker meat from End's Delight only (2026-11-02, TODO `dishes/ingredients #32`)

BUILT 2026-11-02 (food and cooking batch, [plan_food_cooking_batch.md](old_plans_need_execute/plan_food_cooking_batch.md)): Ender's
`shulker_mollusk` merges into End's `shulker_meat`, `shulker_filet` into `shulker_meat_slice` (CD startup
`endersdelight/item_merges.js`); Ender's knife loot modifier off, the filet cut removed, Canned Shulker Flesh on End's
meat. End's own textures kept; the owner updates them later. Scratch r1102b: SQ-FCB-04e (knife kills: End's meat in 46
of 50 rolls, never 2, no mollusk) and SQ-FCB-05 (old items in an inventory turn into the survivors) PASS. Not played.

**Reversed 2026-11-18** (owner, 2026-11-17, [plan_misc_1117.md](old_plans_need_execute/plan_misc_1117.md) 2; the 2026-11-04 partial undo had
left only the End Skewer on the mollusk): Ender's Shulker Mollusk and Filet are the shulker meat. End's `shulker_meat`
merges onto `shulker_mollusk` and `shulker_meat_slice` onto `shulker_filet` (CD swap list `merges_ends_delight.json`;
recipes, loot, tags and stacks in the world follow). Ender's knife drop and mollusk-to-filet cut stay; End's knife drop
is off (overlay `loot_modifiers/add_shulker_meat.json`, a chance 0 condition), its Nether's Delight machete drop gives
the mollusk (`nd_add_shulker_meat.json`), and End's meat-to-slice cut is removed. The stuffed shulker (pot and heatless)
and Canned Shulker Flesh take the mollusk and filet; the can's values follow the mollusk's food (8 pieces a can [1],
Nausea (10 s), plus a 50% chance of Levitation II for 4 s (owner, 2026-11-18) [Levitation II every time]). End's roasted shulker meat now cooks from the mollusk. SQ-BBQ2-08, SQ-FCB-05.

### 5.9 Ender's 1.1.4 content merged into the End's member (2026-11-02, plan_creative_delight.md J1, TODO `creativedelight/members #46`)

BUILT 2026-11-02: `./gradlew :repackedEnds:build --offline` passes, `repackedEnds-1.19.2-2.1-ce-19.2-03.jar` (was `-02`).
Nested in `mods/creativedelight-1.0.0.jar` (installed 2026-11-02 23:16 by the plan-K session, again 2026-11-03 00:08);
Ender's Delight 1.2.2 stays its own jar in `mods/`. Not booted (last boot 2026-10-31).

- **Shape:** the `ce.forge-repack` overlay already compiled Java (the Dragon Tooth mixin), so the `enders_additions` code
  (package `com.SaintAlfonzo.creativedelight.enders`, unchanged), its lang file and its MIT notice
  (`NOTICE-upstream-MIT-enders.txt`) moved into `members/ends/` as overlay files. No change to the repack plugin or any
  other member. `members/ends/build.gradle` gained the Farmer's Delight `compileOnly` (`libs/`, git-ignored);
  `gradle.properties` gained `shared_sources=packs,upstream` with `shared_base=com.SaintAlfonzo.creativedelight.enders`
  and the `resource_guard_*` keys of the old member. 1.1.4's `pack.mcmeta` was dropped (End's upstream one ships).
- **One jar, two mods:** `META-INF/mods.toml` has two `[[mods]]` entries, `ends_delight` (End's Delight (Creative
  Delight)) and `enders_additions` (Ender's Delight Additions (Creative Delight), version `1.1.4-ce-19.2-04`, written out
  in full since the expansion keys are End's). Keeping the mod id keeps `config/enders_additions-common.toml`, the
  `[members] enders_additions` switch, `global.CD.on('enders_additions')`, the wild-crops `requires`, `seasonings.js`
  `needs`, and the startup error text. Registry ids unchanged (`endersdelight:`), so old worlds keep every 1.1.4 block
  and item. `endersdelight` is now `mandatory=false`, `ordering=AFTER`.
- **Rename 2026-11-23** (publish-readiness #6, PR-CM-14, DR-C10): the mod id is `endersadditions` (version
  `1.1.4-ce-19.2-05`, inside `repackedEnds` `-04`). Creative Delight's constructor carries `config/enders_additions-common.toml`
  to `endersadditions-common.toml` (Common's `ConfigRename.carryOver`) and the `[members] enders_additions` value to
  `[members] endersadditions` (`MemberConfigMove.carryRenamedMemberSwitches`); scripts, the wild-crops `requires` and
  `flavors.js` `needs` use the new id. Registry ids stay `endersdelight:`, so saves need no swap list (SQ-RFX-34).
- **Without Ender's 1.2.2:** the 14 registrations, End House, donor packs and wild plants still load. The five dishes
  return 1.2.2's Shulker Bowl when present (`ShulkerBowlDishItem` looks it up at use) and nothing otherwise; their pot
  and grid recipes need the bowl, so they run only with `endersdelight`.
- **Scripts:** `endersdelight/additions.js` dropped `// requires: endersdelight` (keeps `requires: enders_additions`);
  its meal rows check `global.CD.on('endersdelight')`; the spice tag and the End plant soil tags moved there from
  `endersdelight/tags.js` (which keeps its header, all its other rows name 1.2.2 content).
- **Donor:** unchanged. `upstream/UpstreamJars` still pins `enders_upstream/endersdelight-1.1.4.jar` (sha1 `d1541d70...`)
  and stops the game when it is missing or different; `checkNoArrResources` runs on the End's member against the 1.2.2
  jar and the donor (checked 2026-11-02: an added 1.1.4 model path fails the build). `data/forge/loot_modifiers/
  global_loot_modifiers.json` is a guard own-file (End's edited copy; the 1.2.2 jar has the same path). There was never
  a `check_donor.py` for Ender's. `tools/build_deploy.py` `UPSTREAM_DONORS['enders_upstream']` must point at
  `creativeDelight/members/ends` (package path unchanged).
- **Old member:** backed up to `development/creativeDelight/moved_code_backup/2026-11-02-j1-enders/members/enders/`
  (source, libs, released jars). `members/enders`, its `settings.gradle` entry and its `bundle_members` row were removed
  together (2026-11-02 night, plan K), and `tools/build_deploy.py` `UPSTREAM_DONORS['enders_upstream']` now points at
  `members/ends`; the installed CD jar nests `enders_additions` once (inside `repackedEnds`).

Tests (scratch queue SQ-ENM-01 to -05; SQ-DNR-E-01 to -04 and SQ-EDL-01, -03, -05, -07 rerun on the merged jar):

| ID | Check |
|---|---|
| ENM-01 | Boot with Ender's 1.2.2: mod list shows `ends_delight` and `endersadditions` once each, from the CD jar; no duplicate-mod error |
| ENM-02 | Old world (1.1.03+) with the 1.1.4 plants, dishes and an End House: no missing ids, art and models as before |
| ENM-03 | Boot without Ender's 1.2.2: the 14 `endersdelight:` ids register, End plants grow, no meal recipe errors; dishes eat with no bowl back |
| ENM-04 | `config/endersadditions-common.toml` read; `[members] endersadditions = false` skips the 1.1.4 recipes and tags |
| ENM-06 | Old save and configs from the release jars (`enders_additions`): blocks and items stay, the config file and `[members]` switch carry over to `endersadditions` (queue SQ-RFX-34) |
| ENM-05 | Spice and soil tags present with and without Ender's 1.2.2 |

### 5.10 Dragon eggs (1.4.0, built 2026-12-29, not run)

The vanilla Dragon Egg appears after every Ender Dragon, not only the first, on the exit portal's one fixed spot, so an
unclaimed egg stays one egg; later dragons still give 500 experience (`ends/mixin/DragonEggEachKillMixin`,
`EndDragonFightFlagMixin`). The Non Hatchable Dragon Egg is named Artificial Dragon Egg. Either egg is cut with a Nether
Star on a cutting board into Liquid Dragon Egg and Half Dragon Egg Shell, and both tooltips say so
(`cakes-and-pies #1`).

## Tests

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **EDL-32:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) End crops: planted and growing on tilled end stone only, standing plants stay on end stone. Action: six End plants used on end stone and on tilled end stone; four plants set on end stone get a new neighbor; 80 random ticks on chorusflame and void pepper on both soils. Expected: amberveil, ethereal saffron, chorusflame and void pepper are planted on tilled end stone only, chorus succulent and chorus flower on both; the standing plants stay; on end stone nothing grows (mean age 0, no pepper), on tilled end stone both do.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **EDL-33:** ([a_mixins.qb](../tools/scratch_query/batches/r1229/a_mixins.qb)) Dragon egg after every kill: first dragon, a respawned second with the egg taken, a third with the egg left. Expected: one egg on the exit portal after each death, also after the third, whose egg found the old one there; no egg as an item; the second and third dragon leave about 500 experience, never 12000; PreviouslyKilled still true. *2026-12-30 scratch server PASSED (r1229).*
- [x] **EDL-34:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Either dragon egg cut with a Nether Star on a cutting board: Liquid Dragon Egg and Half Dragon Egg Shell. Expected: both items from both eggs. *2026-12-29 scratch server PASSED (r1229).*

## Owner note (scratchpad 2026-11-13, not built)

TODO `gear/tuning #22`: rework the Dragon Tooth Knife and remove the Dragon Egg Shell Knife. This replaces the decision in `devmods_evaluation.md` 3.1 to smith the tooth knife from the egg shell knife.

## History

Lines moved out of code comments (2026-11-17, plan_rules_fixes.md section 17):

- 2026-11-01: <p> Changes made in memory (the same edits the member shipped as files until 2026-11-01): <ul> (development/creativeDelight/members/ends/src/main/java/com/SaintAlfonzo/creativedelight/enders/upstream/EndersTranslator.java)
- 2026-11-02: Since 2026-11-02 (plan J1, ends_delight.md 5.9) the overlay also holds the enders_additions mod (Ender's Delight 1.1.4's End plants and dishes, our code, package com.SaintAlfonzo.creativedelight.enders), folded in from the former endersAdditions member; its art and data are read at runtime from enders_upstream/ (development/creativeDelight/members/ends/build.gradle)
- 2026-11-17: the second section 3 ("Integration work common to all five") is now 2.1; 5.6 Tests moved before 5.7 (numbers unchanged; plan_rules_fixes.md V-53).
