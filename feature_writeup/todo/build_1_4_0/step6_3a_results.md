<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 3a results: Creative Equipment, shields, gear stats, grindstone (2026-12-28)

Built, not installed, nothing run in game. Rulings and brief: [plan](../../plan_1.4.0_build.md),
[step6_design.md](step6_design.md) section 3, [gear_grindstone.md](../../briefs/gear_grindstone.md). File list:
[step6_3a_files.csv](step6_3a_files.csv).
Short paths: CC, EQ = `development/creativeCommon`, `development/creativeEquipment` (Java package folders left out).

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| B74, B87 to B91, B106, B109, B115 shields | built as designed | `EQ shield/ShieldBlocking.java`, `ShieldBlockHandler.java`, `CC data/creativecommon/damage_tags/` |
| `gear/shields #3` freeze ticks | built | `EQ shield/ShieldTickGate.java`, `freeze_tick.json` |
| B2 `gear/echo #1` | built: four tools and the sword; the mod's own sword effects are off | `kubejs_startup/creativeequipment/gear_effects.js`, `EQ mixin/EchoSword*Mixin.java` |
| B3 `gear/tuning #5` | built, config `[dragon_gear.specials]` | `EQ gear/DragonSpecials.java` |
| B4 `potions/effects #6` Haste | built | `gear_effects.js` |
| B70, B71 `gear/tuning #17`, `#22` | built, with the magic damage hook | `func/tune_tools.js`, `EQ gear/MagicWeapons.java` |
| `gear-tuning #6` click repair, R1 to R13 | built | `EQ gear/GrindstoneRepair.java` |
| `gameplay/misc #9` renaming | built | `EQ gear/GrindstoneRename.java`, `gear/client/GrindstoneNameBox.java`, `mixin/GrindstoneMenuMixin.java` |
| `tooltips #26` | built: tooltip, JEI page, 3 new tips, 1 changed | `kubejs/assets/creativetips/loading_tips/tips.json`, `jei_grindstone.js` |
| `items/storage-and-item-loss #11` storage pot skin | **partial**: skin added; contents are not shown in the placed backpack | `kubejs/data/creativeequipment/kubejs/other/backpack_skins.js` |
| `ports/featureporting #3` Bottled Air | built | `EQ item/BottledAir.java` |
| `interface #27` armor bar | built | `EQ mixin/ArmorBarRendererFirstRowMixin.java`, `compat/ArmorOverflowRenderer.java` |
| ShieldTier comment | done | `EQ shield/ShieldTier.java` |
| `fishing_rods.js` | nothing to change; it is in the newly built jar | - |
| CT-005, CT-009 | not shipped, nothing to change | - |
| CT-102, CT-271 knife drops | already right (step 4) | - |

The pot has a normal block model, so it is not invisible as a skin; Vinery draws only its contents with a renderer. The backpack
does not send its contents to the client, so showing them needs a new packet. The basket does not show them either.

## 2. What each shield blocks

Percent of the hit, shield raised and facing it. From `tools/shield_check.py`; the headless test checks the same table.

| Damage | Copper | Gold | Iron | Diamond | Netherite | Echo | Felsic | Dragon |
|---|---|---|---|---|---|---|---|---|
| Physical | 40 | 50 | 60 | 70 | 80 | 90 | 95 | 100 |
| Thorn and contact ticks | 0 | 0 | 0 | 70 | 80 | 90 | 95 | 100 |
| Fire | 0 | 50 | 25 | 65 | 100 | 100 | 100 | 100 |
| Burning ticks | 0 | 0 | 0 | 0 | 100 | 100 | 100 | 100 |
| Half fire, half physical | 20 | 50 | 42.5 | 67.5 | 90 | 95 | 97.5 | 100 |
| Magic | 0 | 30 | 0 | 25 | 50 | 60 | 75 | 100 |
| Electric | 50 | 30 | 0 | 0 | 0 | 50 | 75 | 100 |
| Cold | 0 | 0 | 0 | 0 | 0 | 50 | 75 | 100 |
| Chemical | 0 | 30 | 0 | 0 | 0 | 50 | 75 | 100 |
| Standing in lava, effect ticks | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |

## 3. Gear stats, old and new

| Item | Stat | Old | New | Plain version |
|---|---|---|---|---|
| Dragon bow, crossbow | arrow base damage | 3.5 | 4.0 | 2.0 |
| Dragon trident | melee damage | 10.2 | 18 | 9 |
| Dragon trident | thrown damage | 8 | 16 | 8 |
| Dragon bow, crossbow, trident | enchantability | 1 | 25 | 1 |
| Dragon bow, crossbow, trident, horse armor | rarity | common | epic | common |
| Dragon horse armor | armor | 18 | 15 | diamond 11, netherite 13 |
| Purpur knife | durability | 200 | 131 | as flint |
| End stone knife | all | | as stone | |
| Dragon tooth knife | damage, durability | 5.5, 1561 | 6.5, 3350 | netherite knife below it |
| Dragon tooth knife | damage type | physical | magic, ignores armor | |

Dragon tooth knife also: attack speed 2.0, mining speed 12, enchantability 25, mining level 4, epic, fireproof.

## 4. Defaults taken

- Echo Darkness is given at II as ruled; the pack's level cap lowers it to I, and the tooltip now shows I.
- Dragon horse armor is still made from diamond horse armor. A horse shows the new value after the armor is put on again or
  the horse loads.
- `powergrid:generator_rotor` from the shield design does not exist; the two induction rotors are in the block tag.
- Grindstone name box: shown only while exactly one input slot is filled, not focused at first, so the inventory key closes the
  screen until the box is clicked. Renaming works on whole stacks, costs nothing and gives no experience. A blank name removes a
  custom name. A typed name is dropped when the item changes.
- With two items in, the box is hidden and combining works as before.
- Shift-clicking any grindstone result needs room for all of it, else nothing moves. Without this, a stack that fits only in
  part would lose the rest.
- A sneak-click with a worn item that is already at its cap does nothing and places no block from the other hand.
- An unworn item, and an item outside the rules, clicks as before.
- Bottled Air: the bottle never becomes a water bottle beside fire, so no inventory slot changes. A break uses up that glass
  bottle. Chance 50 %, unchanged.
- Armor bar: Detail Armor Bar's low durability and enchantment outlines now follow the first 20 points.
- The config sync also wrote keys the shipped toml lacked from earlier versions, with their code defaults
  (`copper_poisoning`, `[curios]` compass and disabledSlots).

## 5. Player-visible changes

| What | Old | New |
|---|---|---|
| Diamond shield, fire | 50 % | 65 % |
| Gold shield, fire / cold | 30 % / 30 % | 50 % / 0 % |
| Echo, Felsic shield, fire | 50 %, 75 % | 100 % |
| Echo tools | - | Weakness II, Darkness, Blindness for 5 s, Slowness II for 3 s on hit |
| Felsic / dragon pickaxe, axe, shovel | - | Haste I / II while held and not crouching |
| Grindstone, sneak and right-click | - | repairs a metal sword or axe, 10 % per click, to 1/3; with its ingot to 2/3 |
| Grindstone screen | - | renames an item for free |
| Grinding an item | keeps Quark rune colors | removes them |
| Gamerule `grindstoneRepairsAll` | - | off; on: every item with durability |
| Bottled Air beside fire | an older water bottle was used up | the water just filled evaporates |
| Armor bar above 20 points | bottom row held the remainder | bottom row full, the rest above it |
| Backpack skins | basket | basket, storage pot |

Section 3 has the weapon numbers. The other shield changes (facing, machines, freezing, lava) are in the design, section 3.

## 6. Checks

- `tools/test_shields.sh` 105 ok, new `tools/test_gear.sh` 42 ok, `tools/test_effect_rules.sh`, `tools/test_backpack_skins.sh`,
  `tools/test_loading_tips.sh` ok.
- All mixins of the built Equipment jar were applied to the pack's own game and mod classes outside the game (53 target classes, no
  failure). Pollen's and Supplementaries' grindstone mixins were applied with them; ours runs first.
- The real grindstone menu with our mixin was clicked through outside the game (22 cases: click, right-click, drop, number key,
  shift-click with an empty, full and nearly full inventory, double click): no item lost or doubled.
- `check_all.py --fast --changed --code`: one FAIL left, `tab_indent`, for `tests_draft/gameplay_check.py` and
  `tests_draft/steady_check.py` (the test agent's files). `test_queue_rows` was skipped as slow.

## 7. Tests to run

| # | Side | Setup | Action | Expected |
|---|---|---|---|---|
| 1 | server | player with each shield raised, dummy attacker in front | one hit per damage kind of section 2 | the damage left matches the table |
| 2 | server | shield raised | attacker behind hits; then a falling block lands on the holder looking ahead, and looking up | not blocked from behind; the falling block only while looking up |
| 3 | server | netherite shield raised | burn; then stand in lava | burning blocked; lava not blocked |
| 4 | server | zombie, echo sword, then echo pickaxe | hit once | Weakness II, Darkness I and Blindness I for 5 s, Slowness II for 3 s |
| 5 | server | dragon pickaxe in hand | stand, crouch, switch item | Haste II; gone when crouching or switching |
| 6 | server | armored and bare zombie, dragon tooth knife | hit each | same damage, about 6.5 |
| 7 | server | dragon bow and plain bow, dragon crossbow and plain crossbow | full shot at a dummy | about twice the damage |
| 8 | client | dragon trident, bow, crossbow, horse armor | hover in JEI | epic; trident 18 attack damage; horse armor +15 |
| 9 | client | horse in dragon horse armor | read its armor | 15 |
| 10 | client | iron sword with 1 durability left, grindstone | 5 sneak-clicks | 26, 51, 76, 83, no change |
| 11 | client | the same, iron ingots in the other hand | 5 sneak-clicks | 108, 133, 158, 166, no change; 4 ingots used |
| 12 | client | worn Sharpness sword, ingot in the other hand | sneak-click | "Grind off enchantments first"; nothing changes |
| 13 | client | worn wooden sword, planks in the other hand, `/gamerule grindstoneRepairsAll` true, then false | sneak-click | true: repaired, no plank block placed; false: no repair |
| 14 | server | deployer in use mode with a worn iron sword, facing a grindstone | run it | 10 % per use, stops at 83; an iron pickaxe is not repaired |
| 15 | client | Sharpness sword in the grindstone screen | click the box, type a name with "e" in it, take the result | screen stays open; sword renamed, Sharpness kept, no experience |
| 16 | client | the same, name left alone | take the result | enchantment gone, experience given |
| 17 | client | 64 stone in the screen, name typed, full inventory | shift-click the result; close; break the grindstone while open | nothing moves; 64 stone come back each time |
| 18 | client | grindstone screen with and without Engineers GUIs | look | the box is below the result slot, over no other part |
| 19 | client | under water, water bottle in slot 9, glass bottles in hand, lava bucket in the other hand | right-click | air refilled; slot 9 unchanged; the glass bottle stays or breaks |
| 20 | client | 25 and 41 armor points | look at the armor bar | 10 icons at the bottom, 2.5 above; three rows, the third half an icon |
| 21 | client | backpack smithed with a storage pot | hold, place, open | looks like an empty pot, turned like the backpack |

## 8. Not verified

- Nothing was run in game. The mixins were not applied next to every other mod's mixins on the same classes.
- The look of the name box, the pot skin and the armor rows.
- The click handler with a real player, a real deployer and the gamerule packet; only its rules are tested.
- Bottled Air has no headless test (it needs a player in water).

## 9. Left for others

- Runner: install the Creative Common and Creative Equipment jars together (damage tags, `block_dict.js`, `armor_effects.js`); update
  shields.md, gear_tuning.md, armor_effects.md, backpack_skins.md, the Bottled Air part of feature_porting.md and the brief's status.
  shields_matrix.csv and loading_tips_list.md were regenerated.
- Owner: whether the placed storage pot should show the backpack's contents, and whether dragon horse armor should be made from
  netherite horse armor.
- Part 3b: nothing from here. Step 7: nothing from here.
- Later: a Ponder scene for the grindstone (`ponder #3`).
