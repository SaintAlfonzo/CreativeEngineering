<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 1 results: cheese follow-ups, window icon, kegs, Dragon Brew, potions, scripts (2026-12-28)

Built, not installed, nothing run in game. Rulings and brief: [plan](../../plan_1.4.0_build.md),
[step6_brief.md](step6_brief.md). File list: [step6_1_files.csv](step6_1_files.csv); `already committed` there means commit
be6d63aa5, which also holds the owner's own edits.
Short paths: CC, CB, CD, CCo = `development/creativeCommon`, `creativeBrewing`, `creativeDelight`, `creativeCompat`;
BW = `CB/members/brewin/src/main/`, K = `kubejs/data/creativedelight/kubejs/`.

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| B119 Cheese Mold and Cheese Curds hidden, no recipe makes or needs them, ids stay | built | `CD kubejs_startup/vintagedelight/vintage_items.js`, `K/vintagedelight/recipes.js` |
| B121 Chalky Cheese and Cyan Cheese; Cyan takes sugar | built | `CD assets/creativedelight/lang/en_us.json`, `K/brewinandchewin/cheeses.js` |
| B122 Keg fluid textures, coaster wedges | built; cans are step 7 | `CD kubejs_startup/brewinandchewin/cheese_fluids.js`, `CD assets/creativedelight/brewinandchewin/coaster/` |
| `gen_can_types.py` runs through | built | `tools/gen_can_types.py` |
| B120, `ui/misc #1` window icon | built | `CC client/WindowIcon.java` |
| B38, B49, `creative-brewing #5` kegs | built | `BW java/.../KegBlockEntity.java`, `KegBrew.java`, `KegClock.java` |
| `mod-integration #107` Dragon Brew, Dragon Tonic merged into it | built; food type and physics lists are step 7 | `BW java/.../BnCItems.java`, `kubejs/data/creativebrewing/kubejs/brewinandchewin/alcohol.js`, `CD data/creativedelight/swaps/merges_hostiledelight_dragon_brew.json` |
| `potions/potions #7` Fleet-Footed, Climbing | built; the other effects of the row stay open | `CC effect/CommonPotions.java`, `CB kubejs_startup/creativebrewing/potions.js` |
| B84 (B15) starter kit, both first-join books off | already done (step 2c) | `kubejs/server_scripts/other/starter_kit.js` |
| B20 Frostfire soul fire | built, generated | `kubejs/generation_scripts/worldgen/nether_worldgen_rules.json` |
| B21 budding blocks never drop, WTHIT "Doesn't drop" | built | `kubejs/data/geode/loot_tables/blocks/`, `tools/gen_silk_touch_blocks.py`, `CCo compat/WthitSilkTouch.java` |
| B40 bear dust | built | `kubejs/server_scripts/other/alexsmobs_loot.js` |
| B60 pack part (cows, Floralench bushes) | already done | `mob_spawns.json`, `passthrough_tags.js` |
| B98 comment | already done (step 3b) | `CCo CompatConfig.java` |
| B59 Steady, Common part | already done (step 3a), read again: speed and jump factor, `stepOn`, stuck blocks | `CC effect/SteadyRules.java` |
| Liquid Diet Log: "Already Tasted" counts like the overview | built | `development/solRaspberryPie/.../client/LiquidDietLogScreen.java` |

## 2. Keg times

1 day = 24000 ticks of the clock wine ages on: moved by sleep and `/time add`, stopped while the day clock stands
(`doDaylightCycle false`). Warmth still speeds a keg up.

| Brew | Old ticks | New ticks | Days |
|---|---|---|---|
| Beer, Mead, Rice Wine, Vodka, Egg Grog, Glittering Grenadine, Withering Dross, Moonshine | 9600 | 96000 | 4 |
| Dragon Tonic (from dragon's breath) | - | 96000 | 4 |
| Bloody Mary, Dread Nog, Pale Jane, Red Rum, Saccharine Rum, Salty Folly, Steel-Toe Stout, Strongroot Ale, Bellini Cocktail | 4800 | 48000 | 2 |
| Dragon Brew (from Dragon Tonic) | - | 48000 | 2 |
| Flaxen, Scarlet, Chalky, Cyan and goat cheese, Brine Bottle, Kombucha, Root Beer, Jerky, Cocoa Fudge | 9600 | 24000 | 1 |

The port's Kimchi and Pickled Pickles files also say 24000; the pack removes both recipes.

## 3. Defaults taken

- **Keg times:** the food brief has another table (2, 3 and 4 days); step6_brief 2.3 was used, as ordered. It does not name
  Withering Dross, whose old time was the long one: 4 days. Bellini is brewed from Rice Wine: 2 days.
- **Kegs:** a keg whose input stops matching or whose output slot is full pauses. Another recipe starts from zero. An unloaded
  keg makes the same batches a loaded one would, as long as its ingredients, water and output slot allow (the brief had one). The heat is read first on load and holds for the whole time away.
- **Old kegs:** progress keeps its share of the new time (half done stays half done).
- **Placed Cheese Wheel (B119):** `vintagedelight:blocks/cheese_wheel` still drops the hidden Cheese Slices when a placed
  wheel is broken. Kept, so nobody loses a wheel.
- **Dragon Brew:** the Dragon Tonic's effects (Strength IV and Regeneration III 30 s, Blindness II 3 s) plus Red Rum's Tipsy III
  2 min and Intoxication 90 s; no hunger, as every alcoholic drink (Dragon Tonic: 2 hunger). No glint. Hops fall back to
  wheat without Hearth and Harvest. Needs Hostile Delight and Create: Central Kitchen.
- **Dragon Tonic fluid** pours into nothing; it only goes on to Dragon Brew. A bottle of dragon's breath fills the keg
  (250 mB) and can be filled from it. Fluid tints are two colors of the approved tankard.
- **Dragon Brew on a coaster:** shows the beer tankard. A pink one made with the steps of the approved item waits for the
  owner's yes: [coaster_candidate.png](../../renders/dragon_brew/coaster_candidate.png).
- **B21:** 28 Geode budding blocks and vanilla Budding Amethyst (which never dropped) get "Doesn't drop", also with a Silk Touch
  tool in hand. Other blocks with empty tables are left out: many of them drop from code. The generator now lays the
  pack's own loot tables over the dump, so the list is already right without a new dump.
- **Potions:** 3 min, 8 min with redstone, no strong form. Climbing has Jump Boost I for the same time. Named "Potion of
  Fleet-Footed" and "Potion of Climbing".
- **Canned Powdered Milk:** the generated file had been edited by hand, which made the generator want another member. It
  now follows the generator: any milk bucket (was: milk bucket only). No other can changed.
- **Window icon:** config `[window] icon` (creativecommon-client.toml, default true). 256, 128, 64 and 32 px.

## 4. Window icon by system

| System | Result |
|---|---|
| Windows | window and taskbar |
| Linux X11, XWayland | window and taskbar; docks that match a launcher entry show the launcher's icon |
| Linux native Wayland | not possible for a program; the vanilla or launcher icon stays, no error |
| macOS | Dock icon; windows have none |

From the code and GLFW's documented behavior; none was looked at.

## 5. Player-visible changes

| What | Old | New |
|---|---|---|
| Red Mushroom Cheese, Warped Cheese (wheels, wedges, fluids) | those names | Chalky Cheese, Cyan Cheese |
| Cyan Cheese recipe | any brewing sweetener | sugar |
| Chalky and Cyan wedges on a coaster | not possible | possible |
| Cheese Mold, Cheese Curds | craftable | hidden, stacks stay |
| Window and taskbar icon | Minecraft's | the pack's |
| Keg times | 0.2 or 0.4 day | 1, 2 or 4 days (section 2) |
| Keg in an unloaded chunk | stands still | goes on |
| Keg with a missing ingredient or wrong temperature | loses progress | pauses |
| Keg time in JEI | minutes | days |
| Keg in WTHIT | percent | percent and "Time left: X days" |
| Dragon Tonic | hidden (1.4.0), pot recipe before | is a Dragon Brew, from the keg in two steps |
| Fleet-Footed, Climbing | not brewable | Swiftness II + roadrunner feather; Leaping + dried banana |
| Frostfire caves | soul fire on the ice patches | none, lanterns stay (new chunks) |
| Geode budding blocks | drop with Silk Touch | never drop |
| WTHIT on budding blocks | Silk Touch line | "Doesn't drop" |
| Bear Dust | 1% from grizzly bears | hidden, no drop |
| Canned Powdered Milk | milk bucket | any milk bucket |
| Liquid Diet Log, "Already Tasted" | counted drinks no longer in the drinks tag | same count as the overview; they stay listed |

## 6. Checks and test lines

Run: `tools/test_brewing_heat.sh` (loaded and unloaded time equal for 5 speeds and lengths, pause, old share, 16-bit bar,
days), `tools/check_all.py --fast --changed --code`, `node --check` on every script, a build of the five jars.

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Keg away | two kegs with Beer inputs, one in a far chunk, day clock running | leave the far chunk, `/time add 48000`, return | both at about 50% | server |
| Keg away, long | as above | `/time add 960000`, return | one batch of Beer, inputs used once | server |
| Keg pause | Beer at 50% | take one input out, `/time add 24000`, put it back | still 50%, then goes on | server |
| Old keg | keg from a 1.3 world at half of 9600 | load it | 50%, not finished | server |
| Keg clock | `doDaylightCycle false` | wait | no progress; `/time add` moves it | server |
| Keg lines | brewing Beer | open the screen, look at the keg, open JEI | moving bar, "Time left: X days", "4 days" | client |
| Dragon Brew 1 | 4 dragon's breath, chorus fruit, amethyst shard, Ender Cream in a keg | `/time add 96000` | 1000 mB Dragon Tonic | server |
| Dragon Brew 2 | the same keg, popped chorus fruit, 2 hops | `/time add 48000`, tankard | 4 Dragon Brews, stack to 32 | server |
| Dragon Tonic merge | `/give hostiledelight:dragontonic` in an old world | load | Dragon Brew; no pot recipe; Ender Substance takes dragon's breath | server |
| Dragon Brew look | tankard in hand, on a coaster, fluid in the keg | look | pink drink in the approved art | client |
| Potions | brewing stand | brew both, then redstone | 3 min and 8 min; Climbing with Jump Boost I; all names right | server, client |
| Cheese | JEI | search mold, curds, chalky, cyan | none, none, all items and fluids named | client |
| Cyan Cheese | keg with animal milk, its fungus inputs | with sugar, then honey | ferments, does not | server |
| Coaster | coaster | put a Chalky and a Cyan wedge on it | both show in the ripe colors | client |
| Window icon | start the game; again with `[window] icon = false` | look at window and taskbar | pack icon; vanilla icon | client |
| Frostfire | new chunks of Frostfire Caves | count soul fire | 0; soul lanterns present | server |
| Budding | Geode budding block | break with a Silk Touch pickaxe | no drop | server |
| Budding line | same, with and without Silk Touch | look | "Doesn't drop" in red | client |
| Bear dust | 500 rolls of `alexsmobs:entities/grizzly_bear` | `/loot` | no Bear Dust, fur as before | server |
| Milk can | powdered milk can recipe | craft with a wooden milk bucket | works | server |
| Liquid Diet Log | a drunk item outside `solraspberrypie:drinks` | open the log | overview and "Already Tasted" show the same number; the item is listed | client |

Existing keg tests that wait 4800 or 9600 ticks, or run with `doDaylightCycle false`, need the new times and `/time add`.
Draft test FO-83 still uses the old cheese names.

## 7. Not verified

- The Frosted Dungeon structure (Terralith) still places its own 28 soul fires in Frostfire Caves; B20 names only the patches.
- Nothing in game: the Keg screen, JEI and WTHIT text, coaster models, fluid textures, the icon on any system, brewing mixes.
- The reflection from the Keg to the wine clock, and the two-step Dragon Brew with real items.
- The licenses of the art inside the window icon (Supplementaries, Create, Farmer's Delight): check before release (B120).

## 8. What later steps owe

| Step | What |
|---|---|
| 6 part 2 | B59 in Creative Atmosphere: the list in [step3a_results.md](step3a_results.md); then the Steady text |
| 7 | the full `gen_can_types.py` run (many cans change from steps 4c and the dump), Chalky and Cyan cans |
| 7 | food type, family, stack, physics, diet and placeable lists for Dragon Brew; until then it has no `drink` food type |
| 7 | `/dumploot`, then `gen_silk_touch_blocks.py` again as a check: no change expected |
| Release | 5 jars wait for install: creativecommon, creativebrewing, creativedelight, creativecompat, solRaspberryPie |
