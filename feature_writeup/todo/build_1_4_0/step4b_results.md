# Step 4b results: the rest of Creative Delight (2026-12-28)

Built, not installed, nothing run in game. Rulings: [plan](../../plan_1.4.0_build.md); brief:
[step4_5_7_food_brief.md](step4_5_7_food_brief.md). File list per feature: [step4b_files.csv](step4b_files.csv).
Short paths: CD = `development/creativeDelight/src/main/resources/`, CDJ = its Java package folder, MEM =
`development/creativeDelight/members/`, K = `kubejs/data/creativedelight/kubejs/`.

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| Brief 3.4 Hostile Delight, B39 guardian soup | built; Dragon Tonic only hidden (its target is step 6) | `CD kubejs_startup/hostiledelight/hostile_items.js`, `CD data/creativedelight/swaps/merges_hostiledelight_guardian.json` |
| B33 chunkwich; B54 kebab wrap, kebab sandwich, bibimbap | built: gone from the registry, stacks become nothing | `CD data/creativedelight/swaps/removed.json`, `MEM/delightful/.../ChunkwichRemovedMixin.java` |
| B44 muffins | already done (2b) | `K/creativedelight/baking.js` |
| B44 red mushroom and warped cheese | built with copied art; no wedge on a coaster | `CDJ/food/cheese/`, `K/brewinandchewin/cheeses.js` |
| B70, B71, A7 knives | built (Creative Delight part) | `K/ends_delight/recipes.js`, `merges_ends_delight_knife.json` |
| B83 grapevine pot, stomping basin | built; 2x2 existed. The Creative Brewing part is **not compiled** | `MEM/hearth/.../machine/StompForce.java`, `merges_vinery_pot.json` |
| B118 lunchbox "Next:" | built, headless test passes | `CDJ/lunchbox/LunchboxOrder.java`, `LunchboxSync.java` |
| B93 kitchen blocks | built: racks and basket (blossom, cherry), basins (5 woods), cherry composter. Trays, cutting boards: owner art | `RackWoods.java`, `BBQBlocks.java`, `WoodComposters.java`, `compat/art/` |
| B79, B55 names | built | `K/goldenfood/golden.js`, `merges_goldenfood.json` |
| B55 family tag | generator rows only; the lists change with the next dump | `tools/food_families.py` |
| B57 can sound | built (vinegar 2c, Rage Aura 4c) | `CDJ/food/CanServings.java` |
| B24, B34, B41, B50, B56 | food values and effects: 4c, not checked further here | - |
| B40 cave carrot, B48, B53, B94, B95 | already done or unchanged | results 2b |
| baked-goods #4, #13, #14 | built, but no green apple pie (no green apple in the pack) | `K/creativedelight/baking.js`, `CD kubejs_startup/delightful/pie_items.js` |
| baked-goods #5 | built, but no dragon egg cake (art) | `kubejs/assets/creativedelight/kubejs/fruitsdelight/names.js` |
| oven #6, #7 | built | `K/creativedelight/baking.js`, `CDJ/oven/OvenBlockEntity.java` |
| jars #14, #16 | built | `MEM/vintage/.../MixedMasonJarBlock.java`, `FermentingJarBlock.java` |
| dairy-fats-and-batter #6 | built | `CDJ/farm/CowMilk.java` |
| crops #50, kitchen #42, sweets #12 | built | `HHBlocks.java`, `ChopsticksCategory.java`, `BrainFreeze.java` |
| Cauldron jello, honey cake slicing, CampfireRows text | built | `JamCauldrons.java`, `SliceReassembly.java`, `CampfireRows.java` |
| Audit F BUILD 7 | built | `CDJ/mixin/alexsmobs/`, `CDJ/mixin/hostiledelight/`, `CDJ/compat/farmersrespite/client/` |
| B62 feeder | not in Creative Delight: step 6 | - |

### B118 in short

- One function picks the next food for the tooltip and for the meal, so both give the same answer.
- The server sends the box's foods in the item's share tag. The key exists only in packets; the saved box is unchanged.
- Random: a seed on the box fixes the next slot ahead of time. It is rolled when the setting is chosen, when the box is
  closed with food in it, and after each meal. An empty box or another setting drops it.
- The "between X and Y" line is gone.
- Unchanged from before: moving a filled box in the **creative** inventory still loses its food (the client sends its own
  copy). A box shared in chat carries the packet key in its display-only copy.

## 2. Player-visible changes

| Thing | Before | After |
|---|---|---|
| Hostile Delight: Guardian Patty, Guardian Soup | items | Guardian Fillet; Bowl of Guardian Soup |
| Guardian Burger, Sandwich and Cookie, Magma Cookie, Pearl Cookie, Magma Jelly, Soda, Blazing Ale, Marine Cocktail, Sunset Ade, Dragon Tonic | craftable | hidden, no recipe, stacks stay |
| Ardent Sauce, Emitting Cookie | names | Blazing Sauce, Blazing Cookie |
| Blazing Sauce | 2 blaze powder | Apple Sauce jar, 2 blaze powder, bowl (jar comes back) |
| Blazing Cookie | blaze rod | blaze powder |
| Chunkwich, Kebab Wrap, Kebab Sandwich, Bibimbap | hidden or uncraftable | removed |
| Red Mushroom Cheese, Warped Cheese | - | new, made and ripened like Flaxen Cheese |
| Dragon egg knife | from the Dragon Egg Shell Knife | from the Netherite Knife; the shell knife becomes a Netherite Knife |
| Grapevine Pot | block | becomes a Stomping Basin; a placed pot gives its grapes back when broken |
| Stomping Basin, 11 or more armor points | no effect (the old pot: +10 % at 15) | +34 %: three landings press four recipes |
| Lunchbox tooltip | "between X and Y" for random; wrong or empty on servers until opened | names the next food in every setting |
| Pies: Cherry, Blueberry | slices or blocks without an item | whole pie items, 4 slices |
| Pie assembly | few pies | every fruit pie; Chorus Pie takes 250 mB chorus juice and 1 fruit, twice |
| Pie slices without a pie, Aloe, Passionfruit, Yucca, Pumpkin and Sweet Berry cake slices, 2 berry sacks | in JEI | hidden |
| Mangosteen Cake | name | Mangosteen Platter |
| Flavored breads | crafted or not in the oven | baked in the oven; Banana Bread only there |
| Oven | baking only | also cooks smoker foods, one at a time, alone, without bakeware |
| Cow | unlimited milk | holds 1500 mB, refills 16 mB/s; bucket 1000, bottle 250 |
| Pickling jar | broken by hand: contents drop | sneak + right click or breaking keeps the contents, like cookware |
| Mason jars | one kind per block | up to 4, kinds can be mixed; breaking drops all of them |
| Glistering Melon Slice | vanilla name; crafted next to Golden Food's Golden Melon Slice | named Golden Melon Slice, the only one; also from the Heated Mixer (6 nuggets) and Arc Furnace (5); input of the Gilded Melon Slice. Its can and crate follow |
| Racks, Fruit Basket | 19 woods | + Blossom, Cherry |
| Ingredients Basin | 9 vanilla woods | + Ancient, Azalea, Blossom, Twisted, Cherry; those logs no longer give the oak basin (still the oak tray) |
| Composter | 12 woods | + Cherry |
| Jello from a cauldron | slime ball | Refined Gelatin |
| Corn Husk Bundle | one direction | turns like a log |
| Ice foods under Frost Immunity | brain freeze | none |
| Opening a full can | quiet | snap sound |
| JEI | - | chopsticks page; oven listed for smoking; Kettle areas clickable |

## 3. Defaults taken

1. Oven smoking is Java (config `cooking.ovenSmoking`), not about 160 copied recipes.
2. Mixed jars: a plain click with a jar on a block of jars adds it, so a jam is not eaten while pointing at jars. Sneak
   to place beside it. A block with one kind left turns back into that jar's own block.
3. The oak basin leaves out the five logs with their own basin; the oak tray keeps them.
4. Modded basins use oak planks' hardness and map color.
5. Cherry art is built on the client from Vinery's own planks (Vinery's art may not ship in our jar).
6. The Dragon Egg Shell Knife and Golden Food's melon slice stay registered, purged and merged.
7. Glistering Melon Crate is called Golden Melon Crate.
8. Cow milk: 1500 mB and 16 mB/s; a cow never milked is full; mooshrooms count, goats do not.
9. Heavy landing starts at 11 armor points.

## 4. Test lines

Two marked D need a dedicated server.

| # | Setup | Action | Expected |
|---|---|---|---|
| 1 D | lunchbox, 3 foods, slot by slot; relog, do not open it | hover | "Next:" names slot 1's food |
| 2 D | same | eat | that food's effects and hunger; "Next:" names slot 2 at once |
| 3 D | same, setting random | hover, eat, five times | the named food is the one eaten each time |
| 4 D | same, setting best | eat, also eat a food outside the box, hover | the name changes when the diversity does and matches the meal |
| 5 D | open box | swap foods, change the setting, close | "Next:" is right without opening it again |
| 6 D | random box with 1 food | eat it, then `/data get entity @s SelectedItem` | no `CELunchboxSeed`; no "Next:" line |
| 7 | pack client | load | no missing model or texture for `creativedelight:cherry_*`, `blossom_*`, `barbequesdelight:*_basin`, `vintagedelight:mixed_mason_jars` |
| 8 | stonecutter | ancient, azalea, blossom, twisted, cherry log | 2 own basins and 4 oak trays, no oak basin; oak log gives the oak basin |
| 9 | each new basin | place, 2 foods, stick, break | works like oak, drops itself and the foods |
| 10 | cherry and blossom slabs | craft racks, basket; cherry composter | made, placed, dropped |
| 11 | strawberry jam jar placed | click with an apple sauce jar, a Fruits Delight jam, an empty jar | 4 jars in one block, each with its look; WTHIT lists them |
| 12 | same block | empty hand twice; then break the rest | last jar out first; all jars come back, once each |
| 13 | mixed block of 2 kinds | take the odd one out | the block is the plain jar block again; a fifth jar is never lost |
| 14 | mixed block | relog, `/reload`, explode with TNT | jars still there; TNT drops them |
| 15 | melon slice + 8 gold nuggets | craft | one result, Golden Melon Slice; no second item in JEI |
| 16 | old world with `goldenfood:golden_melon_slice` and its can | load | vanilla slice, Canned Golden Melon Slice |
| 17 | Golden Melon Slice | gilded assembly | Gilded Melon Slice |
| 18 | cow | bucket, bottle, bottle, bottle, wait 63 s | the third bottle is refused with a message; a bucket works again |
| 19 | same with a Deployer and a wooden bucket | milk | same limit |
| 20 | pickling jar with contents | pick up, place, break in survival and creative | contents kept once, never doubled |
| 21 | Stomping Basin, 11+ armor | 3 landings | 4 recipes pressed |
| 22 | old world with a filled grapevine pot | load | Stomping Basin |
| 23 | oven | 1 raw beef alone; with a second food; with a baking sheet | cooks; does not; does not |
| 24 | pie crust in Create | each pie's assembly | the right pie; chorus takes 500 mB juice |
| 25 | red and warped mushroom | keg, ripen, slice, 4 wedges | cheese as Flaxen |
| 26 | old world with the four removed foods | load | slots empty, no error |

## 5. Checks

- `:creativeCommon:build :creativeDelight:build --offline`: successful.
- `tools/test_lunchbox_recipes.sh` 112 OK; `tools/test_loading_tips.sh` 1841 OK.
- `tools/assembly_clash.py` (runs the scripts): 374 assemblies, 0 problems. `tools/mixin_audit.py creativeDelight`: nothing
  reported for the new mixins except that the Lunchbox classes were not in the jars it searched.
- `check_all.py --fast --changed --code`: 63 run, 0 failed.

**Not verified:** anything in game, so no look, sound, sync or drop. `tools/recipe_clash.py` reads the last dump and
cannot see the new recipes. The Creative Brewing edits have not been compiled. The cow and stomping numbers were only
worked out by hand.

## 6. Owed

| Who | What |
|---|---|
| 4c | Values and effects: B54 tables, B34, B41, B46, B50; Blazing Apple 6 / 0.3 with Fire Resistance 180 s; Golden Melon Slice 4 / 0.3 with the golden fruit set (still copies Golden Food's slice); ghost pepper Rage Aura 10 s; B24 comfort; golden always-eat; both cheeses, Cherry and Blueberry Pie |
| 6 | Creative Brewing build (pot, JEI page, tooltip, JEED line); knife stats; Dragon Tonic into Dragon Brew; feeder B62; bear dust; keg times of the two cheeses |
| 7 | New dump, then food families and types, cans (Cherry and Blueberry Pie filling), stack sizes, physics lists and JEI order; drop the bibimbap row of `tools/item_physics_unruled_exclude.csv` |
| Runner | TODO row for real muffin and cheese art; changelog, writeups, test lists; `python3 tools/texture_provenance.py --write` (the ledger still lists three deleted PNGs) |
| Owner | Art for trays, cutting boards and the dragon egg cake |
