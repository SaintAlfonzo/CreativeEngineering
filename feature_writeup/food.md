# Food: types, values, Spice of Life and canned parity

Test prefix **FO-** · Last updated **2026-10-30** · Overall status **DEPLOYED** (types, tags, can recipes, servings,
fried eggs shipped from 1.0.2 on, generated cans 1.0.6; FO-01 PASSED, FO-02 to FO-28 not run); the tuning system in
3.5 and the egg migration in 3.8 aren't built. Build plan: [briefs/food_types-and-tuning.md](briefs/food_types-and-tuning.md)

The full per-item reference (hunger, saturation, effects, type, Spice of Life value, canned version, recipe chains,
canned parity) is generated: **[food_catalog.md](food_catalog.md)**. This file explains how the pieces fit, what is
wrong today and how tuning will work.

## 0. At a glance

The pack has **1030 edible items** from 40 mods (plus 139 food blocks: placed cakes, pies, feasts and jelly bottles, and 33
drinks with no food value). Every one of them is sorted into **one of 31 types** (raw vegetable, cooked meat, soup, prepared meal, drink,
golden food and so on), and each type is an item tag, so recipes can target "every cooked fish" or "every raw food"
without listing items. The next step is a tuning layer that sets hunger, saturation, effects and Spice of Life value
per type, with per-item exceptions, and gives every can the value of what went into it.

| Part | Layer | Status |
|---|---|---|
| `/dumpfood` export | KubeJS command, `_lib/dump_food.js` | Works: ran 2026-09-28 19:24 (629 foods), FO-01 PASSED. Re-run 2026-10-02 22:13 after the 1.0.4 mods: 856 foods, 138 food blocks, 26 drinks, 27,499 recipes. Now part of `/dumpall`. Re-run 2026-10-20 23:12 on a scratch server: 1030 foods, 139 food blocks, 33 drinks, 28,031 recipes (server-side names are raw lang keys for KubeJS items; the export keeps the client names from the 2026-10-18 dump) |
| Food types (31) + canned map | [food_types.json](../kubejs/generation_scripts/food/food_types.json) | BUILT: 1016 foods typed, 14 excluded, 242 cans mapped to 252 sources (227 new foods typed 2026-10-02, 3.2; 5 on 2026-10-20) |
| Type tags `#creativedelight:food_type/...` + `#creativedelight:canned_source` | [foodtypetags.js](../kubejs/data/creativedelight/kubejs/creativedelight/food_type_tags.js) | DEPLOYED with 1.0.2. FO-02 to FO-08 |
| item_dict keys for the 216 foods it lacked + 32 tag keys | generated block at the end of [item_dict.js](../kubejs/startup_scripts/_lib/item_dict.js) | BUILT, `node --check` clean |
| Classifier, checker and catalog | `tools/food_catalog.py` -> [food_catalog.md](food_catalog.md) | BUILT; `--check` passes |
| Canned Goods recipes removed, new empty-can recipes | [canning.js](../kubejs/data/creativedelight/kubejs/creativedelight/canning.js) | DEPLOYED with 1.0.2. FO-09 to FO-13 |
| Multi-serving cans, chance can return, cans in recipes | Creative Common `food/CanServings` + `ItemStackCanServingsMixin`, CEConfig `[canning]`, [can_servings.json](../kubejs/generation_scripts/food/can_servings.json), [cantags.js](../kubejs/data/creativedelight/kubejs/creativedelight/can_tags.js), NCH `cans` argument | DEPLOYED (1.0.2 notes "multi-serving cans"; 3.6). FO-14 to FO-22 |
| Food canning: raw veggie, fruit, meat | [canning.js](../kubejs/data/creativedelight/kubejs/creativedelight/canning.js), 36 cans in [cans.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/cans.js) (beetroot can sprite), servings in can_servings.json | DEPLOYED with 1.0.2. Cooked/prepared cans: next row |
| Food canning: cookies, cooked veggie/meat/fish, bread, salad, soup, golden | [tools/gen_can_types.py](../tools/gen_can_types.py) -> [can_types.json](../kubejs/generation_scripts/food/can_types.json); items/overrides in cans.js, recipes via `canSection()` in canning.js | BUILT 2026-10-04, 113 new cans + 13 Canned Goods cans re-valued; DEPLOYED with 1.0.6 (2026-10-14); single player 2026-10-11 logged `[cans] registered 113 generated cans`; recipes not checked in game. Pie, feast, meals, drinks, special not built |
| Tuning system (values, effects, SoL complexity, canned parity) | design in 3.5 | Not built. Decisions D1 to D6 (4.3) first |
| Fried egg furnace/smoker/campfire restored; cooking oil from pumpkin seeds too; own mixer ratio | [cooking.js](../kubejs/server_scripts/cooking/cooking.js), [cookingtags.js](../kubejs/server_scripts/tags/cookingtags.js), NCH `smoking` xp/time | DEPLOYED with 1.0.2. FO-23 to FO-27 |
| Vanilla egg -> `#forge:eggs` migration | list in 3.8 | TODO, not built |
| Every raw egg stacks to 64 | now a rule of the stack size policy ([stack_sizes.js](../kubejs/startup_scripts/changes/stack_sizes.js), `tools/gen_stack_sizes.py`); `item_properties.js` is removed in 1.0.5 | DEPLOYED with 1.0.6; single player 2026-10-11 logged `[stack_sizes] set 1052 stack sizes`. FO-28 |
| Glistering Melon Slice edible (Golden Melon Slice values, no effects) | [food_values.js](../kubejs/startup_scripts/cooking/food_values.js), `golden` type in food_types.json | built, scratch server PASSED 2026-10-22 (SQ-OF-12), not run in game (3.10). FO-29 |
| Flavor JEI page, was Seasoning (salting off the Crafting and Mixing pages) | Creative Delight `compat/jei/FlavorJEI` + `FlavorCategory`, Creative Compat `[jei] pagesOff` id `seasoning` | BUILT 2026-10-21, deployed with 1.1.01 (3.11). FO-30, FO-31 |
| Pack seasonings framework (NBT seasonings, combine rules, bonus on eating; test set cheese / onion / garlic on popcorn) | Creative Common `food/Seasonings`, `SeasoningRecipe`, `SeasoningTooltip`; [seasonings.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/seasonings.js), [seasoning.js](../kubejs/data/creativedelight/kubejs/creativedelight/seasoning.js), NCH `season` | BUILT 2026-10-23, deployed with 1.1.03 (2026-10-26); logic harness 11/11; scratch server PASSED 2026-10-25 (SQ-SN-00, -01) and 2026-10-26 (SQ-SNF-01 to -03, by food family) (3.12). FO-45 to FO-48, FO-56 |
| Spice of Life pack config (10 foods to activate, reset on death, queue 256; tier bonuses still WIP) | `defaultconfigs/solapplepie-server.toml` = `configs_edited/server_config/solapplepie-server.toml` | Shipped with 1.1.01 through the deploy's `defaultconfigs`; the instance copy added 2026-10-22. New-world values: scratch server PASSED 2026-10-22 (SQ-CF-01). Last milestone `generic.movement_speed` fix shipped with 1.1.05, not run (SQ-CF-02). FO-32 |
| Bites from placed pies and cakes count for Spice of Life | Creative Common `food/PlacedFoodSol` + `mixin/ServerPlayerGameModePlacedFoodMixin`, [placed_food_slices.json](../kubejs/generation_scripts/food/placed_food_slices.json) | BUILT 2026-10-22, deployed with 1.1.01 (4.2 finding 5); scratch server PASSED 2026-10-22 (SQ-SOL-01: load, 14 map entries, mixin); the bite: FO-43 in game |

**Open first:** [food_catalog.md](food_catalog.md) (every food), [food_types.json](../kubejs/generation_scripts/food/food_types.json)
(who is in which type), section 2.3 (Spice of Life), section 4.2 (what is broken today).

**Knobs today:**
- Move a food to another type: move its item_dict key between lists in `food_types.json`, then `/reload`.
- Exclude an edible item from typing: add its key under `excluded` with a reason.
- Mark a food as having a can: `canned` maps each can's key to the keys of what it holds.
- Spice of Life: the pack copy `defaultconfigs/solapplepie-server.toml` (new worlds; keep it equal to
  `configs_edited/server_config/solapplepie-server.toml`), then each world's `saves/<world>/serverconfig/` copy (2.3).
- Placed cakes for Spice of Life: block -> slice item in `kubejs/generation_scripts/food/placed_food_slices.json`
  (restart). Pies need no entry.

**Recipes:** reference the tags through the dict keys, e.g. `i.t_food_cooked_meat` (`#creativedelight:food_type/cooked/meat`),
`i.t_food_raw` (every raw food), `i.t_canned_source`. The list is at the end of item_dict.js.

**Refreshing:** after adding a food mod, run `/dumpfood` in game, then `python3 tools/food_catalog.py`. New foods get a
type (printed so you can move them) and an item_dict key; nothing you placed moves. Restart for new keys.

---

## 1. Overview: how food works in 1.19.2 with these mods

- **Hunger (nutrition)** is how many half shanks a food fills. **Saturation** is a hidden buffer drained before the
  hunger bar; a food adds `hunger x saturation modifier x 2` points, never beyond the current hunger level. Steak is
  8 hunger and 0.8 modifier: 12.8 saturation points. The modifier is the value mods tune; anything above 1.2 (golden
  apple) is unusual, and past about 1.25 every bite simply tops saturation up to the hunger level.
- **Flags:** meat (wolves eat it), always edible (eat at full hunger), fast (16 ticks instead of 32). Effects come
  with a chance each. Items can also hand something back (bowl, bottle, tankard, stick, empty can).
- **Farmer's Delight effects** carry most of the value of prepared food: *Nourishment* stops hunger from draining
  while it lasts, except when saturation heals you (plated meals); *Comfort* gives natural regeneration however hungry you
  are (warm bowls). Their duration matters more than hunger.
- **Placed food:** cakes and pies are eaten bite by bite from the block, feasts (roast chicken, honey glazed ham,
  shepherd's pie, stuffed pumpkin, rice roll medley, Nether's Delight hoglin) are served into bowls.
  Create: Central Kitchen turns the vanilla pumpkin pie into a placed pie, so `minecraft:pumpkin_pie` isn't edible as an item here.
- **Salt** (`salt` mod): a salted food (NBT on any of the 117 foods in `salt:can_be_salted`) gives +2 hunger and +0.1
  modifier, flat, from `config/salt-common.toml` (`SaltingFoodValues` can set it per item).
- **Survivality** `more_snacks`: cookies, sweet berries and glow berries are eaten faster.
- **AppleSkin** shows hunger and saturation in tooltips and on the HUD, from the same food properties, so tuned
  values show up there automatically.
- **Spice of Life** (the jar is "Apple Pie Edition", the code is *Sweet Potato*, `com.tarinoita.solsweetpotato`):
  rewards a varied diet with permanent bonuses. Mechanics in 2.3.

Where the 856 foods come from (2026-10-02 export): Fruits Delight 107, Farmer's Delight 74, Delightful 46, Golden
Food 45, Canned Goods 39, vanilla 39, Neapolitan 38, Vinery 38, Create Confectionery 37, the pack's own cans 36,
Rustic Delight 34, More Delight 31, Farmer's Respite 30, Brewin' & Chewin' 29, Abnormals Delight 28, Alex's Delight
23, Create: Central Kitchen 22, Alex's Mobs 20, Ender's Delight 20, Corn Delight 19, Create: Factory 19, Nether's
Delight 14, Upgrade Aquatic 11, Quark Delight 9, 16 more mods with 1 to 7 each (Untitled Duck Mod 4).

## 2. Reference

### 2.1 Food types

One type per food. A `/` nests a type under its parent, and the tag of a nested type is also in every parent:
`raw/meat/sliced` is in `raw/meat`, `raw` and the root `#creativedelight:food_type`. Counts are from the
2026-10-02 export; values are hunger and modifier medians (the full spread is in the catalog summary).

| Type | Covers | Foods | Median hunger / mod | Examples |
|---|---|---:|---|---|
| `raw/veggie` | raw vegetables, herbs, fungi, grain | 14 | 1.5 / 0.3 | carrot, cabbage, onion, bell peppers, gongylidia |
| `raw/veggie/sliced` | cut raw vegetables | 4 | 1.5 / 0.35 | cabbage leaf, potato slices, pumpkin slice |
| `raw/fruit` | fruit, berries, nuts | 41 | 2 / 0.3 | apple, sweet berries, strawberries, grapes, acorn, Fruits Delight's fruits and slices |
| `raw/meat` | raw meat, whole | 15 | 3 / 0.3 | beef, porkchop, ham, raw bison, hoglin loin |
| `raw/meat/sliced` | cuts, chops, mince, bacon, fillets | 15 | 2 / 0.3 | minced beef, bacon, chicken cuts, duck fillet |
| `raw/fish` | fish and seafood, whole | 13 | 2 / 0.3 | cod, salmon, pike, crab leg, calamari |
| `raw/fish/sliced` | fish slices | 7 | 1 / 0.1 | cod slice, pike slice, shulker filet |
| `cooked/veggie` | baked, roasted, dried, pickled vegetables, cooked rice | 17 | 4 / 0.4 | baked potato, dried kelp, roasted peppers, kimchi |
| `cooked/veggie/sliced` | cooked cut vegetables | 1 | 3 / 0.6 | baked potato slices |
| `cooked/fruit` | cooked or dried fruit | 4 | 4 / 0.3 | dried banana |
| `cooked/meat` | cooked meat, whole; patties, jerky, glazed cuts | 20 | 6.5 / 0.8 | steak, smoked ham, beef patty, glazed porkchop |
| `cooked/meat/sliced` | cooked cuts | 10 | 3.5 / 0.7 | cooked bacon, cooked mutton chops |
| `cooked/fish` | cooked fish, whole | 10 | 6 / 0.68 | cooked cod, cooked pike |
| `cooked/fish/sliced` | cooked slices | 6 | 3 / 0.65 | cooked salmon slice |
| `egg` | egg on its own | 4 | 4 / 0.6 | fried egg, scrambled eggs, boiled emu egg |
| `baked` | bread and buns | 12 | 5 / 0.4 | bread, sourdough bread, banana bread, adzuki bun |
| `dairy` | cheese | 2 | 4 / 1 | flaxen and scarlet cheese wedges |
| `sweet` | cake/pie slices, cookies, candy, chocolate, ice cream | 185 | 4 / 0.35 | cake slice, cookie, candies, waffles, ice cream |
| `sweet/pancake` | pancakes eaten as items (added 2026-11-02, pancake family, [food_families.md](food_families.md) 4.7) | 7 | 4 / 0.6 | Rustic's six flavored pancakes, Sweet Potato Pancakes |
| `handheld` | sandwiches, burgers, wraps, rolls, skewers, stuffed veg | 52 | 10 / 0.8 | hamburger, kelp roll, barbecue stick, pizza slice |
| `salad` | salads | 11 | 6 / 0.6 | mixed salad, fruit salad, potato salad |
| `soup` | soups, stews, broths | 31 | 10 / 0.7 | beef stew, chicken soup, bone broth, rabbit stew |
| `meal` | plated meals | 65 | 12 / 0.8 | steak and potatoes, fried rice, pasta, curry |
| `meal/feast` | servings from a placed feast | 10 | 14 / 0.75 | roast chicken, shepherd's pie, stuffed hoglin |
| `drink` | non-alcoholic drinks | 62 | 0 / 0 | coffee, milkshakes, tea, honey bottle, soda |
| `drink/alcohol` | wine, beer, spirits | 41 | 1 / 0 | Vinery wines, Brewin' & Chewin' boozes |
| `golden` | golden apple tier | 25 | 4 / 1.2 | golden apple, golden carrot, Golden Food's golden_* |
| `golden/enchanted` | notch apple tier | 25 | 8 / 8 | enchanted golden apple, Golden Food's enchanted_* |
| `ingredient` | edible intermediates | 42 | 4 / 0.3 | dough, raw pasta, tomato sauce, cooking oil, jam |
| `hazard` | eaten for the downside or in a pinch | 11 | 1 / 0.2 | rotten flesh, spider eye, pufferfish, soap |
| `special` | magic, joke or utility food | 15 | 1 / 0.2 | chorus fruit, mana cookie, icicle, dog food |
| `canned` | Canned Goods cans and the pack's own food cans | 72 | 5 / 0.8 | canned steak, canned rabbit stew |
| (excluded) | edible in code, not food | 14 | | Central Kitchen's `incomplete_*` assembly items, the Spice of Life lunchboxes |

"Sliced" is a form, not a food group: it only exists under raw and cooked, where a cut changes the numbers (a cod
slice is 1 hunger, a cod is 2). How the classifier decides is in 3.2.

### 2.2 Recipe chains of base ingredients

For every raw base the catalog lists: compressed (9 into a crate, sack, basket or block), cooked (furnace, smoker,
campfire), sliced (cutting board, Create saw), sliced and cooked (either order), its cans, and how many recipes use
it. Examples from [food_catalog.md](food_catalog.md#base-ingredients-recipe-chains):

| Base | Compressed | Cooked | Sliced | Sliced, cooked | Can | Used in |
|---|---|---|---|---|---|---:|
| Raw Beef 3/0.3 | | Steak 8/0.8 | Minced Beef 2/0.3 | Beef Patty 4/0.8 | canned_beef | 28 |
| Raw Cod 2/0.1 | | Cooked Cod 5/0.6 | Cod Slice 1/0.1 | Cooked Cod Slice 3/0.5 | canned_fish | 37 |
| Potato 1/0.3 | potato crate | Baked Potato 5/0.6 | Potato Slices 1/0.3 | Baked Potato Slices 3/0.6 | canned_potatos, canned_baked_potato | 63 |
| Carrot 3/0.6 | carrot crate | | | | (none, see 4.2) | 75 |
| Raw Pike 3/0.3 | | Cooked Pike 8/0.8 | Pike Slice 1/0.3 | Cooked Pike Slice 4/0.8 | | 33 |
| Green Bell Pepper 1/0.1 | pepper crate | Roasted 5/0.8 | | | | 30 |

Machine routes (IE squeezer and bottler, Create mixing to fluids) aren't in the chains: IE's recipe classes don't
expose their inputs to the export (4.1).

### 2.3 Spice of Life: how it rates a meal

Read from the bytecode of `solapplepie-1.19.2-2.2.0.jar` (2026-09-28).

**What gets tracked.** Only a finished eat of an item that has food properties
(`LivingEntityUseItemEvent.Finish` + `isEdible()`), plus one special case: a bite of the vanilla cake block, recorded
as Farmer's Delight's cake slice. Bites from other placed cakes and pies, potions, milk, and the 21 drinks with no
food value never count.
//TODO: Update SOL with placed 

**The queue.** The player remembers the last `queueSize` (32) foods. Each distinct food appears once, with its age
in meals: eating a food resets its age to 0 and ages everything else by 1; a food reaching age 32 drops out.
Eating the same thing twice adds nothing new, it only refreshes that food.

**Diversity** = the sum over remembered foods of `complexity x age penalty`. With the defaults
(`startDecay 0`, `endDecay 32`, `minContribution 0`) the penalty is `1 - age/32`: a food eaten just now counts fully,
one eaten 16 meals ago counts half.

**Complexity** ("meal quality") is what a food is worth:
1. The value in the config's `complexityUnparsed` list, if the item is there (tags not supported).
2. Otherwise from its food properties: `q = (hunger + hunger x modifier) / 2`, then
   `complexity = q / 5` when `q < 5`, else `1 + 4 x log10(q - 4)` (times `defaultContribution`, 1.0).

| Food | Hunger / mod | q | Complexity |
|---|---|---:|---:|
| Carrot | 3 / 0.6 | 2.4 | 0.48 |
| Bread | 5 / 0.6 | 4.0 | 0.80 |
| Cooked Chicken | 6 / 0.6 | 4.8 | 0.96 (just below the curve's break) |
| Steak | 8 / 0.8 | 7.2 | 3.02 by formula, **2** from the default config list |
| Beef Stew | 12 / 0.8 | 10.8 | 4.33 |
| Roast Chicken (feast) | 14 / 0.75 | 12.25 | 4.66 |
| Enchanted golden anything (Golden Food) | 8 / 8 | 36 | 7.02 (notch apple: 10 from config) |
| Canned Suspicious Stew | 26 / 42 | 559 | 11.98 |

Medians by type today: raw 0.1 to 0.4, cooked 0.5 to 1.8, handheld 3.4, soup 3.5, meal 4.3, feast 4.7, golden 0.9,
enchanted golden 7.0, canned 7.8. The formula rewards the saturation modifier, which is why the cans (4.2 finding 1)
and Golden Food's enchanted foods top the list.

**Benefits.** 17 thresholds (2, 5, 7, 10, 15, 20, 25, 30, 35, 40, 45, 50, 60, 70, 80, 90, 100). The defaults give
Speed I at 2, then +1 max health (half a heart) at each later threshold, with Haste, Strength (up to III at 90),
Regeneration, Luck, armor toughness and full knockback resistance (at 40) along the way.

**What diets reach today** (steady state of a repeating rotation of distinct foods; diversity for `k` foods of
average complexity `c` is `c x (k - k(k-1)/64)`):

| Diet | Foods | Diversity now | Tiers now | With the proposed values (3.5) |
|---|---:|---:|---:|---:|
| Steak only | 1 | 2.0 | 1 | 0.5 |
| Vanilla 5 (steak, baked potato, bread, chicken, apple) | 5 | 4.8 | 1 | 2.3 |
| Farmer's Delight kitchen (4 meals, 2 soups, 2 handhelds, 2 cooked, a slice, a drink) | 12 | 34.5 | 8 | 15.1 |
| Chef (12 meals, 6 soups, 6 handhelds, 4 sweets, 4 cooked) | 32 | 48.9 | 11 | 26.9 |
| 16 prepared meals | 16 | 48.8 | 11 | 30.6 |
| 16 enchanted golden foods | 16 | 86.0 | 15 | 12.3 |
| 16 cans | 16 | 101.0 | **17 (all)** | about 8 (cans at their source's value) |

So today the best way to max Spice of Life is to eat 16 different cans, and the second best is Golden Food.
Re-measured 2026-11-20 (cans now take family values, Raspberry Pie's 30-meal window): [food_diversity_audit.md](food_diversity_audit.md).

**Config is per world.** The server config lives in each world's `serverconfig/`. Until 2026-10-22 there was no pack
copy in `defaultconfigs/`, so every new world got the mod defaults (since then: `defaultconfigs/solapplepie-server.toml`,
shipped with 1.1.01). WorldC has the defaults; Workspace was hand-edited
(queue 1000, 10 foods before any benefit, reset on death, and 31 benefit entries for 17 thresholds).

### 2.4 Canned Goods

Every can is 2 of a food plus an iron ingot, and eating one gives the empty can back (smelts to an ingot). 34 cans
hold a food; `canned_food` comes from the butcher, and Soda, Reef-Cola, Oculemonade and the Hot Hot Hotpot are drinks
or dishes of their own. Foods with a can are in `#creativedelight:canned_source` and have the Canned column
filled in the catalog. Values and parity per can: [food_catalog.md](food_catalog.md#canned-goods-can-vs-what-goes-in).
Some cans apply effects in code on top of their food properties (golden apple cans, pufferfish, spider eye,
suspicious stew and others); the catalog lists them as `code:`.

## 3. What the pack changes

### 3.1 `/dumpfood` (works)

`kubejs/server_scripts/_lib/dump_food.js`, op level 2, same pattern as `/dumpgear`. It reads the live registries, so
it sees values after every mod and KubeJS edit. Output in `kubejs/exported/food/`: `foods.json` (every edible item:
hunger, modifier, saturation points, flags, effects with chances, eat/drink animation and time, what it leaves
behind, class chain, tags, Spice of Life complexity and whether it came from the config), `food_blocks.json`,
`drinks.json` (drinkable, no food), `recipes.json` (every recipe with an item or fluid output: raw ingredient JSON so
tags survive, outputs with chances, fluid inputs, heat, cook time, container). It also refreshes the item tag export.
Every call into a mod class goes through `guardThrowable`, so one odd item or recipe can't end the command silently.

### 3.2 Food types (DEPLOYED with 1.0.2)

- **Assignments** live in [food_types.json](../kubejs/generation_scripts/food/food_types.json): type -> item_dict keys,
  plus `excluded` (key -> reason) and `canned` (can key -> source keys). It sits in `generation_scripts/` beside the
  worldgen configs because the tuning config will join it there.
- **Tags:** [foodtypetags.js](../kubejs/data/creativedelight/kubejs/creativedelight/food_type_tags.js) reads the file on every tag load and adds
  each type through `global.tags.addTag`, so the parents fill themselves. Tag ids come from the `i.t_food_*` dict
  keys. It warns when a key is in two types, when a key isn't an item id in item_dict (new keys before a restart),
  and logs `[food types] 615 foods in 31 types, 33 canned sources`.
- **item_dict:** 216 foods had no key (Golden Food, Canned Goods, Neapolitan, Rustic Delight, Abnormals Delight,
  Nether's Delight, Upgrade Aquatic, Berry Good, Spice of Life had no entries at all). They now have keys in a
  generated block before `// Validation`, with the two can items the canning recipes will need (`empty_can`,
  `crushed_empty_can`) and the 32 tag keys. Bare path when free, `<ns>_<path>` on a clash
  (`neapolitan_banana`, `abnormals_delight_chocolate_cake_slice`). Only these namespaces' foods were added, not their
  blocks.
- **Classifier** (`tools/food_catalog.py`, only for foods in no type yet): exclusions, then a hand override table,
  then fixed lists (hazard, special), then name and class rules in this order: canned, enchanted golden, golden,
  feast serving (from the feast blocks), alcohol (Booze/DrinkBlock classes, Vinery's wine tag), ingredient (jams and
  jellies included, so a jam with a drinking animation never becomes a drink; `food-tuning #67`, 2026-11-24), soup,
  drink (drink animation or name), salad, sweet, handheld (not when it comes in a bowl), egg, meal (name or a bowl),
  baked, dairy, and last raw/cooked. Cooked means a cooked-sounding name or being the output of a furnace, smoker or
  campfire recipe; the group is fruit, fish, meat (the meat flag or a meat name) or veggie; sliced needs a cut name.
- **Canned map:** from the recipes, corrected by what each can holds (4.2 finding 2): `canned_carrots` holds pumpkin
  pie, `canned_pumpkin_pie` and `canned_golden_carrot` hold golden carrots, `canned_mushrooms` holds mushroom stew.

### 3.3 Cans (built)

[canning.js](../kubejs/data/creativedelight/kubejs/creativedelight/canning.js) removes all 35 Canned Goods food-can recipes (the 34
"2 x food + iron ingot" cans and the Hot Hot Hotpot), its two can recipes (ingot -> empty can, ingot -> crushed can)
and the can -> iron ingot smelting and blasting (with 4 or more cans per ingot, that would duplicate iron). No can
of food is craftable until food canning is rebuilt on the type tags. Kept: Soda, Reef-Cola, Oculemonade and Mini
Fizz (drinks made in an empty can), canned dirt and the canned golem.

New empty-can recipes, cans per ingot rising with the station:

| Station | Recipe | Cans per ingot |
|---|---|---:|
| Stonecutter | 1 iron ingot -> 4 | 4 |
| Crafting table | 2 iron plates stacked (`#forge:plates/iron`, so Create's iron sheet works) -> 12 | 6 |
| Create deployer | iron plate deployed onto an iron plate -> 12 | 6 |
| IE Engineer's Workbench (components blueprint) | 4 IE iron plates -> 32 | 8 |

Side effect: the crushed can has no recipe now, so canned dirt and the canned golem (both need crushed cans) can't be
made. The crushed can -> iron nugget recipes are still there.

### 3.4 Catalog tool (built)

`python3 tools/food_catalog.py` (classify new foods, write the JSON, the item_dict block and the catalog) and
`--check` (writes nothing, exits 1 if a food has no type or key, a key is in two types, or a typed item vanished).
It also prints a PROBLEM for a jam or jelly (`_jam`, `_jam_jar`, `_jam_bottle`, `_jelly`) placed in a drink or hazard
type: jams are foods and count in the Diet Log (owner, 2026-11-23, `food-tuning #67`).
The catalog also writes `kubejs/exported/food/catalog.json` (per food: type, values, flags, effects, code effects,
current and formula SoL complexity, cans), which the tuning step will start from.

### 3.5 Tuning system (design, not built)

Goal: every food's hunger, saturation, effects and Spice of Life value follow its type, with named exceptions, and
every can is worth what went into it. No recipe changes in this step.

**One config.** `kubejs/generation_scripts/food/food_tuning.json`:
- `types`: per type a hunger band, a modifier band, the Spice of Life complexity, and optional default effects
  (for example Nourishment seconds per hunger point for meals) and salt bonus.
- `items`: per item_dict key, any of `hunger`, `modifier`, `alwaysEat`, `fast`, `meat`, `effects`, `sol`, or
  `exempt: true` (keep the mod's values; the band doesn't apply).
- `canned`: the parity rule (below).
The tool gets a `--report` that lists every food outside its band and seeds `items` with the ones you accept.

**Applying values: startup.** `startup_scripts/food/food_tuning.js` on `ItemEvents.modification`:
`e.modify(id, item => item.setFoodProperties(food => { food.hunger(n); food.saturation(m); ... }))`. KubeJS's
consumer form starts from the item's current properties (bytecode-checked: `new FoodBuilder(existing)`), so only the
named fields change. Needs a restart. Changes show up in AppleSkin, the mods' own tooltips and Spice of Life's
formula at once. Both one-argument overloads of `setFoodProperties` (`FoodProperties` and a consumer) work in this
Rhino build: cans.js uses the consumer form on the Canned Goods cans and food_values.js / alcohol_drinks.js pass a
built `FoodProperties`, and the 2026-10-20 `/dumpfood` shows their values. The consumer form keeps the old meat /
always-edible / fast flags and effects unless the script sets them (`meat(false)` etc.).

**Code-side effects are separate.** Canned Goods' procedures, Brewin' & Chewin's Tipsy, Vinery's age-scaled wines,
Neapolitan's healing items and Farmer's Delight's hot cocoa / milk bottle act in `finishUsingItem`, not through food
properties, so the step above can't change them. Options per mod: an `ItemEvents.foodEaten` handler that corrects the
effect a tick later, or a Creative Common mixin that skips the procedure. Decision D4.

**Spice of Life: server.** `server_scripts/food/sol_complexity.js` fills
`com.tarinoita.solsweetpotato.ConfigHandler.complexityMap` (public, a plain HashMap, rebuilt only at server start)
from the type values and item overrides on `ServerEvents.loaded`, then calls `ConfigHandler.syncConfig(player)` for
anyone online; players who log in later get the map in the mod's own login sync. The dump already loads these
classes, so reflection access is proven. Thresholds and benefits go into a pack
`defaultconfigs/solapplepie-server.toml` (plus the `configs_edited/server_config` copy), and existing worlds' copies
are updated by hand.

**Proposed starting values** (all knobs; "outside" counts today's foods outside the band):

| Type | Hunger | Modifier | SoL | Outside |
|---|---|---|---:|---:|
| raw/veggie, raw/veggie/sliced | 1-3, 1-2 | 0.3-0.6, 0.3-0.4 | 0.25 | 5/12, 1/3 |
| raw/fruit | 2-4 | 0.1-0.3 | 0.25 | 6/21 |
| raw/meat, raw/meat/sliced | 2-4, 1-2 | 0.2-0.4 | 0.25 | 5/13, 5/15 |
| raw/fish, raw/fish/sliced | 1-3, 1 | 0.1-0.3 | 0.25 | 3/13, 0/7 |
| cooked/veggie, sliced | 3-6, 2-3 | 0.5-0.8, 0.5-0.7 | 0.5 | 7/13, 0/1 |
| cooked/fruit | 3-5 | 0.3-0.6 | 0.5 | 0/1 |
| cooked/meat, sliced | 5-8, 3-4 | 0.6-0.8 | 0.5 | 7/18, 5/10 |
| cooked/fish, sliced | 5-6, 2-3 | 0.6-0.8, 0.5-0.8 | 0.5 | 4/10, 2/6 |
| egg | 3-6 | 0.4-0.6 | 0.5 | 1/4 |
| baked | 5-7 | 0.6-0.8 | 0.75 | 4/7 |
| dairy | 3-4 | 0.6-1.0 | 0.5 | 0/2 |
| sweet | 1-6 | 0.1-0.5, fast | 0.5 | 62/136 |
| handheld | 8-12 | 0.6-0.9 | 1.5 | 24/38 |
| salad | 5-8 | 0.5-0.7 | 1.0 | 3/8 |
| soup | 6-14 | 0.6-0.8, Comfort | 1.5 | 6/26 |
| meal | 10-14 | 0.75-0.9, Nourishment | 2.5 | 19/46 |
| meal/feast | 12-16 | 0.75-0.9, Nourishment | 3.0 | 2/7 |
| drink, drink/alcohol | 0-6 | 0-0.6, 0-0.3 | 0.25 | 7/27, 0/41 |
| golden | 4-6 | 1.2 | 0.5 | 1/25 |
| golden/enchanted | 4-8 | 1.2 | 1.0 | 25/25 |
| ingredient | 1-3 | 0.1-0.3 | 0 | 9/18 |
| hazard, special | as they are | as they are | 0, 0.25 | |
| canned | parity | parity | the source's | |

213 of 553 banded foods are outside these bands, most by a little (0.85 against 0.8). The recommendation is to
review, not snap (D1): hard rules everywhere (modifier at most 1.2 outside golden foods, always-edible only for
golden foods, drinks and sweets), bands as a report, exemptions for foods that are deliberately different.

With those complexities the thresholds need rescaling. A ladder of 1, 2, 3, 4, 5, 6.5, 8, 9.5, 11, 12.5, 14, 16, 18,
20, 22, 24, 26 gives: steak only 0 tiers, vanilla 5 foods 2, the Farmer's Delight kitchen 11, the chef's 32 foods
all 17, 16 enchanted golden foods 9 (D3).

**Canned parity rule.** A can of 2 x source gets: hunger = the sum of the sources' hunger; modifier = the sources'
combined saturation points / (2 x hunger), which for two of the same food is the source's own modifier; the source's
effects at the same level (durations doubled, D4); the source's meat flag; the source's Spice of Life value (D5).
Canned steak becomes 16 / 0.8 (25.6 saturation points) instead of 16 / 24 (768). Placed-food sources count the whole
block (2 cakes = 28 hunger, 5.6 points; 2 pumpkin pies = 24 hunger, 14.4 points).

**Salt (optional).** Generate `SaltingFoodValues` per type (for example +1 / +0.05 on raw food, +2 / +0.1 on meals,
0 on sweets and drinks) instead of the flat +2 / +0.1 that triples a 1-hunger raw food.

**Workflow once built:** `/dumpfood` -> `python3 tools/food_catalog.py --report` -> edit `food_tuning.json` ->
restart (values) or `/reload` plus rejoin (SoL values, if the script re-applies on reload) -> `/dumpfood` again and
compare the catalog.

### 3.6 Multi-serving cans (DEPLOYED with 1.0.3)

A can holds several servings. Eating one takes a serving; the last serving leaves an empty can, a crushed can
or nothing. A KubeJS shaped or shapeless recipe can use a can the same way: one serving per craft.

**How many servings.** [can_servings.json](../kubejs/generation_scripts/food/can_servings.json) maps item_dict
keys to a count. [cantags.js](../kubejs/data/creativedelight/kubejs/creativedelight/can_tags.js) turns it into
`#creativedelight:cans/servings/<n>`, which chains up to `#creativedelight:cans/servings` and
`#creativedelight:cans` (keys `i.t_can_servings`, `i.t_cans`). `/reload` applies a change. A can that isn't
listed keeps the Canned Goods behaviour: one serving, always an empty can back. Today 247 cans are listed, from
1 to 10 servings (spread in [cans.md](cans.md) 2.1): most generated cans hold 3 to 8 (a can of n x source holds n
servings), golden cans 10, `canned_food` and the Hot Hot Hotpot 2; Soda, Reef-Cola and Oculemonade hold 1, so
they only get the return roll. Mini Fizz isn't a can (it hands nothing back) and isn't listed.

**Value per serving.** Each serving gives the can's full food value and effects. Canned Goods sized its values
for 2 foods, so at 2 servings a can is now worth twice as much until the parity tuning (3.5) runs. The parity
rule fits servings well: a can of n x source holds n servings, each worth one source.

**Servings, not durability.** The servings left are an NBT int (`CanServings`), written only on a can that has
been opened. Real durability would force a stack size of 1 (cans stack to 64) and make cans enchantable. A full
can carries no NBT, so new cans stack as before. An opened can draws a bar like a damaged tool's (width and
green-to-red color from the servings left), and every can with more than one serving has a tooltip line
`Servings: x / y`.

**Eating.** A mixin on `ItemStack#finishUsingItem` runs the can's own `finishUsingItem` on a one-can copy, so
food, effects and Canned Goods' procedures (golden apple cans, Soda and so on) apply to each serving; the empty
can that code hands back is discarded. Then one serving is taken:
- from the can in hand if it is already open;
- otherwise from the most-eaten open can of the same kind in the inventory, so a stack of full cans doesn't
  open a new can per bite;
- otherwise from one can of the held stack, and the opened can goes to the inventory (or drops if it's full).
Creative mode takes nothing. Spice of Life counts each serving as eating that can.

**Return roll.** On the last serving, CEConfig `[canning]`: `emptyCanChance` 0.7 empty can,
`crushedCanChance` 0.25 crushed can, the rest nothing. Wanted result (owner,
2026-12-27): 25% crushed, about 10% nothing, the rest the whole empty can. 200 eaten cans gave 65.5 / 24 / 10.5% with these
settings (`canning #28`), so they stay; lowering `emptyCanChance` could make more cans vanish. If the two add up past 1, the crushed chance is cut to
fit. `emptyCanItem` and `crushedCanItem` name the items. `enabled = false` turns everything off. Crushed cans
now have a source again, so canned dirt and the canned golem can be made again, and crushed can -> iron nugget
recycles them.

**Recipes.** `R.shaped(output, pattern, keys, e, id, damage, cans)` and
`R.shapeless(output, input, e, id, damage, replace, cans)`: `cans = true` covers every can slot, or pass a filter
or an array of filters (item, `#tag`, slot index). NCH attaches the KubeJS custom ingredient action
`creativeengineering:can_serving` (Java: `compat/KubeJSCanAction`), which leaves the can with one serving less
in the grid, or rolls the return on the last serving. Example in canning.js:
`R.shapeless(Item.of(i.beef_cooked), [i.canned_beef], e, 'uncan_beef', null, null, true)`.
KubeJS empties its custom action map on every server script load, so NCH registers the callback again on
each call; common setup also registers it for clients of a dedicated server.

**Limits.**
- A grid slot holding a stack of full cans opens a new can per craft, and the opened can goes to the
  inventory (vanilla's remainder rule). To drain one can, put it in the grid on its own.
- Only KubeJS shaped/shapeless recipes made through NCH with `cans` use servings. Other recipes (Create
  mixing, mechanical crafting, other mods' recipes) use up the whole can as before.
- An auto-feeder that calls `Item#finishUsingItem` directly, not through the stack, eats the whole can as one
  serving.
- On a dedicated server the client briefly guesses nothing for a last-serving craft; the server's roll then
  shows.
- Cans in play come from the canning recipes (every food type section, [can_parity.md](can_parity.md)), loot,
  the butcher (`canned_food`) and the drink recipes. (Until the generated cans, 2026-10-04, none of the food
  cans had a canning recipe.)

### 3.7 Cooking oil and fried eggs (DEPLOYED with 1.0.2)

**What was wrong (found 2026-09-29).** Only one recipe made a fried egg: Rustic Delight's egg + cooking oil in the
Cooking Pot (plus its Slice & Dice mixer copy). Abnormals Delight ships its own `farmersdelight:fried_egg`,
`fried_egg_from_smoking` and `fried_egg_from_campfire_cooking` with a `forge:not mod_loaded incubation` condition,
replacing Farmer's Delight's. Incubation is installed, so none of the three load. cooking.js then removes
Incubation's own three fried egg recipes as redundant. Everything on `#forge:cooked_eggs` (egg sandwich, bacon and
eggs, noodle soup, the deploying step in cooking.js) needed a cotton farm first.

**Fix.** cooking.js re-adds Farmer's Delight's three recipes through NCH with its values: furnace 200 ticks, smoker
100, campfire 600, 0.35 xp each, input the vanilla egg (as Farmer's Delight had it; see 3.8). Ids are
`creativeengineering:smelting|smoking|campfirecooking/...`. Incubation's fried egg stays removed. NCH `smoking` now
takes `xp` and `cookingtime` like `smelting` (defaults 0 and 100, the old behavior).

**Cooking oil.** `rusticdelight:cooking_oil` is a drinkable bottle (stacks to 16, 2 hunger, 50% Nausea 20 s, gives the
bottle back). It feeds fried chicken, fried calamari, fried mushrooms, fruit beignet, spring rolls, the oil fried
egg and an oil-for-egg fried rice.

| Change | Before | Now |
|---|---|---|
| `#rusticdelight:cooking_oil_ingredients` | cotton seeds | cotton seeds, pumpkin seeds (`i.t_cooking_oil_ingredients`) |
| Cooking Pot | 6 seeds + bottles -> 2 oil (`rusticdelight:cooking/cooking_oil`) | same recipe, id `creativeengineering:farmersdelightcooking/cooking_oil_manual_only` |
| Create mixer (heated) | Slice & Dice copy: 6 seeds + 1 bottle -> 2 oil | 3 seeds + 1 bottle -> 1 oil (`creativeengineering:createmixing/cooking_oil_heated_mixing`) |

Slice & Dice builds its mixing copies at the end of KubeJS's recipe event (a mixin on `RecipesEventJS.post`), so
`R.remove` on a `sliceanddice:` id finds nothing. It skips any Cooking Pot recipe whose id ends in `_manual_only`,
so the pot recipe is removed and re-added under that suffix, and the mixer recipe is written by hand. The other
oil recipes keep their Slice & Dice copies.

**2026-11-16 (`dishes/meals #23`, R13, [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md) P2).** Rustic Delight's
`rusticdelight:fried_egg_from_cooking_oil` is removed (its Slice & Dice mixer copy goes with it). New Cooking Pot recipes
(Creative Delight, through `R.fdCooking`, 0.35 xp, 200 ticks): `creativedelight:farmersdelightcooking/fried_eggs_from_cooking_oil`
(cooking oil + 3 eggs -> 3 fried eggs; `rusticdelight/recipes.js`) and
`creativedelight:farmersdelightcooking/omelettes_from_fried_eggs` (4 `#forge:cooked_eggs` -> 4 More Delight omelettes;
`moredelight/recipes.js`). No egg dish cooks in a furnace any more: the CD egg cook family has furnace 0 (no
`creativedelight:smelting/fried_egg_from_egg`, no `..._friedturtleegg_from_turtle_egg`), and
`moredelight:omelette_smelting`, `ends_delight:food_smelting/fried_dragon_egg`, `ends_delight:food_smelting/shulker_omelette`
and Alex's Mobs' `alexsmobs:boiled_emu_egg` are removed. Smoker and campfire forms stay. FO-62 (FO-23 rewritten).

**2026-11-20 (`rice-egg-and-sushi #1`, [plan_owner_rows_1120.md](old_plans_need_execute/plan_owner_rows_1120.md) R4, D19; built, not run).** Every
bird egg fries into the Farmer's Delight fried egg: new tag `#creativedelight:eggs/fryable` (`i.t_eggs_fryable`; chicken,
duck and goose eggs; CD `farmersdelight/tags.js`). The egg cook family (smoker and campfire, `farmersdelight/recipes.js`,
ids `creativedelight:smoking|campfirecooking/fried_egg_from_eggs/fryable`) and the oil batch (cooking oil + 3 eggs) take the
tag. Parrot, turtle, crocodile and terrapin eggs do not fry; the emu egg keeps only its Boiled Emu Egg; the turtle egg keeps
Hostile's Fried Turtle Egg. Rustic Delight's `#rusticdelight:raw_cooked_eggs` (upstream: all of `#forge:eggs` plus
`#forge:cooked_eggs`) is rebuilt as the fryable eggs plus `#forge:cooked_eggs`. The dict key is in Creative Common's
source: until a Creative Common jar with `i.t_eggs_fryable` is installed, the recipes fall back to the vanilla egg alone.
SQ-FO-16.

### 3.8 Vanilla egg -> `#forge:eggs` migration (TODO, not built)

Recipes that take `minecraft:egg` as an item don't accept the other eggs. `#forge:eggs` holds 12 items: vanilla,
turtle (Supplementaries), the Alex's Mobs crocodile, emu and terrapin eggs, 5 Quark parrot eggs (Quark Delight), and
Untitled Duck Mod's duck and goose eggs (since 1.0.2). From the 2026-09-28 dump (it can't read IE machine recipes, so
rescan first; a 2026-10-21 jar rescan, with current ids, is in
[briefs/food_types-and-tuning.md](briefs/food_types-and-tuning.md) #6: the Brewin' 4.5.0 port already uses
`#forge:eggs` for the omelet and egg grog, Dread Nog takes a turtle egg, and its bacon quiche id is `quiche_from_bacon`):

| Recipe | Migrate? |
|---|---|
| `creativeengineering:` smelting, smoking and campfire fried egg (3.7) | yes |
| `rusticdelight:cooking/fried_egg_from_cooking_oil` | yes |
| `brewinandchewin:cooking/vegetable_omelet` | yes |
| `brewinandchewin:quiche_bacon`, `quiche_mushroom` | yes |
| `brewinandchewin:fermenting/egg_grog`, `dread_nog` | yes |
| `create_factory:cake_paste`, `create_deep_dark:compacting_echo_cake_base` | yes |
| `incubation:chicken_egg_crate` | no: storage block, must stay vanilla eggs |
| `mca:potion_of_feminity`, `potion_of_masculinity` | probably no: not food |

Notes for the build:
- Use `R.replaceInput` with a per-recipe id filter, not a pack-wide swap, so the crate keeps its egg.
- Slice & Dice copies (vegetable omelet, oil fried egg) follow on their own: they're built from the source recipe
  after KubeJS runs.
- Decide first whether turtle and parrot eggs belong in `#forge:eggs` at all. Turtle eggs are placeable blocks,
  and parrot eggs hatch parrots, so a fried egg from them may not be wanted.

### 3.9 Egg stack size (DEPLOYED with 1.0.6)

Since 2026-10-05 this is the `egg` rule of the stack size policy: `tools/gen_stack_sizes.py` gives every item in
`#forge:eggs` 64, and [stack_sizes.js](../kubejs/startup_scripts/changes/stack_sizes.js) applies the generated
`stack_sizes.json` (see [stack_sizes.md](stack_sizes.md)). `item_properties.js`, which did it before, is deleted on both
machines by the 1.0.5 removals. The rule covers all 12 raw eggs in
`#forge:eggs`: vanilla egg, turtle egg, the Alex's Mobs crocodile, emu and terrapin eggs, the 5 Quark parrot
eggs, and the Untitled Duck Mod duck and goose eggs. They are listed by item_dict key, because tags aren't loaded yet when the startup event runs: if a mod adds an
egg to `#forge:eggs` later, rerun `tools/gen_stack_sizes.py` after a tag dump. Not changed: cooked eggs (fried eggs, boiled emu egg), the
dragon egg and spawn eggs.

### 3.10 Glistering Melon Slice edible (BUILT 2026-10-21)

Vanilla's Glistering Melon Slice (a brewing ingredient) was not food. [food_values.js](../kubejs/startup_scripts/cooking/food_values.js)
now copies Golden Food's `golden_melon_slice` onto it, the golden food made from the same base item: 4 hunger, 1.2
modifier (4.8 saturation). The older text that every `golden` food is always edible at 4 / 1.2 is stale: golden foods now scale from their input food ([golden_food.md](golden_food.md) 3.6; the Golden Roll is 20 / 0.6, always edible from its input). Effects are
left out for now: the copy entry is `{ from: 'golden_melon_slice', effects: false }`, which rebuilds the properties
without them. It is in the `golden` type in food_types.json, so it joins `#creativedelight:food_type/golden`.
Brewing is unchanged. Note: in this pack `minecraft:golden_carrot` is not effect-free: the 2026-10-20 `/dumpfood` has it at
4 / 1.2 with Regeneration II 5 s and Absorption 2 min, the same as the golden apple. Until the next `/dumpfood`,
`food_catalog.py --check` reports the slice as "no longer edible" (the export predates the change). FO-29.

### 3.11 Flavor JEI page (BUILT 2026-10-21 as Seasoning)

Salt shows its one `salt:salting` special craft as a Crafting-page extension, and Create: The Salt adds 65
`create:mixing` recipes (food + `#forge:salts` -> the same food with `{Salted:1b}`), one Mixing page each. Creative Delight's
`FlavorJEI` (a `@JeiPlugin`, client only) moves them onto one **Flavor** page (`creativedelight:flavor`,
icon: salt; catalysts: crafting table, mechanical mixer):
- the salting craft: one page, machine slot = crafting table, every `#salt:can_be_salted` food + salt -> the salted
  food. Food and output cycle together (a JEI focus link), so "uses of" / "recipes for" a food shows that food only;
- Create: The Salt's mixes: one page, machine slot = mechanical mixer, the foods those mixes cover. A mix is folded in
  only if its result carries `Salted`, it has exactly two ingredients and one of them matches the result's item;
- the pack's flavor crafts (`FlavorRecipe`) and crafting recipes whose id starts `creativedelight:shapeless/flavor/`,
  a page each.

`onRuntimeAvailable` hides exactly the recipes it re-showed (by recipe id) from the Crafting and Mixing pages; if
building the page throws, nothing is hidden. The crafts themselves are unchanged (the grid and basin still do them).
Salted items keep Salt's own "Salted: +N nutrition" tooltip, so the page adds none. Off switch: add `seasoning` to
`[jei] pagesOff` in `creativecompat-common.toml`. Compiles against `development/creativeCommon/libs/salt-1.19.2-1.2.4.1.jar`
(git-ignored, copied from `mods/`). FO-30, FO-31.

### 3.12 Pack seasonings framework (BUILT 2026-10-23)

**Renamed Flavor 2026-11-19** ([seasonings.md](seasonings.md) section 7, `food/seasoning #25`): read "flavor" for "seasoning" below; class, NBT, recipe, tag, lang and config names changed as listed there.

`food/seasoning #3`'s mechanism, separate from Salt's `Salted`. A seasoning is NBT on the food,
`Seasonings:["creativeengineering:garlic", ...]`, kept sorted so the order they went on doesn't split stacks.
- **Definitions:** [seasonings.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/seasonings.js) (`global.seasoning`, startup, both
  sides) holds each seasoning once: id, display name, grid item, bonus (`nutrition` hunger points, `saturation` points
  capped at the food level, `heal` health points, timed `effects`) and `combines` (keys it may share a food with;
  either side listing the other is enough, unlisted pairs don't combine). It passes each one to Creative Common
  `food/Seasonings.define` as JSON. The client lang hook [seasoning_lang.js](../kubejs/assets/creativedelight/kubejs/creativedelight/seasoning_lang.js)
  adds the names (`seasoning.<ns>.<path>`).
- **Craft:** recipe type `creativeengineering:seasoning` (`food/SeasoningRecipe`, special shapeless): one food
  matching `food` + one of each listed seasoning's item gives the same food (all NBT kept, so salted food stays salted)
  with those seasonings added, count 1. No match if the food already has one of them or any pair among old + new
  doesn't combine, or the food is outside the seasonable tag of any seasoning it adds (below). Emitted by
  `NCH.season(food, key | [keys], e)`; [seasoning.js](../kubejs/data/creativedelight/kubejs/creativedelight/seasoning.js) makes them from the
  definitions: one craft per seasoning (`shapeless/season/<key>`, food = its seasonable tag) and one per pair that
  combines (`shapeless/season/<a>_<b>`, the first key's tag; the craft checks the food is in both).
- **Which foods (2026-10-26), by family first:** each seasoning's foods are the item tag `#<ns>:seasonable/<path>`,
  built by [seasoning_tags.js](../kubejs/data/creativedelight/kubejs/creativedelight/seasoning_tags.js) from the definition, in order:
  `families` (every member of each listed food family and its subfamilies, [food_families.md](food_families.md)),
  then `add` (single items or tags), then `remove` (single items; an item that comes in only through a tag in `add`
  can't be removed). The same script builds `#creativedelight:food_family/<path>` for every family (a subfamily is
  also in its parents) from `generation_scripts/food/food_families.json`, which `tools/food_families.py` now writes
  next to the tables. A seasoning with no foods gets no craft. Salt keeps its own `#salt:can_be_salted`.
- **Eating:** `Seasonings.onEaten` (`LivingEntityUseItemEvent.Finish`, server, players, edible items) applies each
  seasoning's bonus after the food's own.
- **Tooltip:** `food/SeasoningTooltip`, one line per seasoning under the name: "Garlic: Speed (0:10)", "Onion: +2
  nutrition". The name is lang key `seasoning.<ns>.<path>`, from seasoning_lang.js (a CD client script under
  `assets/`). From the 2026-10-27 move until 2026-10-31 that script did not load at game start (KubeJS loads resource client
  scripts only on F3+T), so the line showed the raw key; Creative Common `KubeJSClientResourceScriptsMixin` loads them at
  start (creative_delight.md 10.2). FO-59.
- **JEI:** each seasoning recipe is a page on the Flavor tab (3.11): food | seasoning item(s) -> seasoned food,
  food and result cycling together.

**Current values (placeholder, owner 2026-12-10, `food-tuning #74`):** every flavor gives +2 saturation points and no
nutrition or healing (flavors.js, owner R3, R20); effects (garlic Speed) and kinds stay. The +2 stands in for most
flavors until the full flavor integration sets their real bonuses. The first test set below is history.

Test set on popcorn only (2026-10-26: no family yet, popcorn by `add`; first values, not tuned): Cheese (any cheese
wedge) +2 saturation; Onion (any onion) +2 nutrition; Garlic Speed I 10 s; Void Pepper (Ender's Delight's Crushed Void
Pepper) +2 nutrition and +0.4 saturation, which is Salt's bonus (`SaltingNutrition` 2, modifier 0.1 x 2 x 2 hunger);
a `needs` field skips a seasoning's tag and crafts while its member (`enders_additions`) is off. Void pepper combines
with nothing. Sugar is defined with no foods (its waffle
test craft is gone; popcorn + sugar stays Corn Delight's caramel popcorn). Onion and garlic combine (garlic popcorn + onion, onion popcorn + garlic, or both at
once give the same stack, both bonuses apply); cheese combines with nothing. `heal` is supported but no seasoning uses
it yet.

AppleSkin: `compat/AppleSkinSeasonings` (registered only if AppleSkin is loaded) listens to AppleSkin's
`FoodValuesEvent` and adds each seasoning's nutrition and absolute saturation to `modifiedFoodValues`, so the tooltip
bar and HUD overlay show the seasoned total (saturation modifier recomputed from the new hunger). Compiles against
`libs/appleskin-forge-mc1.19-2.4.2.jar`. Heal and effects are not shown. FO-49. Salt has its own AppleSkin handler
for `Salted` (hunger + Salt's nutrition, modifier + Salt's modifier, as its eating mixin does). Since 2026-10-26 the
pack handler runs at `LOWEST` priority, after Salt's, so a salted and seasoned food shows salt's total plus the pack
bonus; before, the order was undefined and Salt's modifier could be added on top of the pack's recomputed one. FO-54.

**Barbeque's Delight fold (2026-11-03, `food/seasoning #11`, `#13`; [barbeques_delight.md](barbeques_delight.md) 4.5):**
built, installed in the CD jar 2026-11-03 00:08, not booted (SQ-BBQF-01 to -07). New definition kinds: `fast`, `alwaysEdible`, `damage` (+ `damageType`), `transform`
{chance, duration, amplifier} rewriting the food's own effects, `station` (no craft; `grilled`) and `combinesAll`.
`damage` and the bonuses run in `onEaten` (damage before heal) for any food; `fast`, `alwaysEdible` and `transform` need
the item to call `Seasonings.foodProperties(stack, base)` from its `getFoodProperties(stack, entity)`, which only the
Barbeque's Delight skewers and combos do now (Forge 43 eating reads the stack's food properties). Cap: `canAdd` refuses
past `creativedelight-common.toml [food] maxSeasonings` (default 2); station seasonings count only with
`grilledCountsTowardMax` (default false). Crafts never put a station seasoning on (`SeasoningRecipe`). The tooltip line
gains "eaten fast", "edible when full", "1 heart of burn damage", "effect chance x2", "effect duration /2", "effect level
+1". Seven new definitions in `seasonings.js`: the six BBQ seasonings and `grilled` (+2 saturation, put on by the Grill).
Members reach the framework by reflection (`backportedBarbeques` `compat/PackSeasonings`). No seasoned-icon overlays for
the seven yet.

**Seasoned icons (2026-10-26):** Creative Common `food/SeasonedItemModel` (client) draws one overlay per seasoning over a
seasoned food's own model, salt first (Salt's `salt:item/salted_overlay`), then each pack seasoning in NBT order
(`creativeengineering:item/seasoned/<path>`, a missing model draws nothing). Hooked by `mixin/SeasonedItemModelMixin`
at the return of `ItemRenderer.getModel`, so inventory, hand, dropped items and JEI show it; cached per base model and
seasoning list, cleared on resource reload; custom-rendered items are left alone. The overlays keep the shape of Salt's
salted overlay in three shades of the seasoning's own item (cheese wedge, onion bulb, garlic, sugar), made by
[textureswapper/seasoning/make_seasoning.py](../textureswapper/seasoning/make_seasoning.py) into `kubejs/assets/creativeengineering/textures/item/seasoned/`
(a new seasoning needs a source texture and a row in the script; they were hand-picked shades before the move to the
texture swapper, so the colors shifted slightly). Salt's own overlay is off (`config/salt-client.toml` `SaltingOverlayEnabled =
false`, backup in `configs_edited/`): Salt caches its layered model per item, so it would show the first seasoned stack's
icon on every salted one. All overlays share one shape, so on a food with several the last one drawn covers the
others. FO-55. **Top right (2026-11-02, TODO `food/seasoning #15`):** every overlay, Salt's salted overlay included
(pack copy `kubejs/assets/salt/textures/item/salted_overlay.png`, source `textureswapper/seasoning/src/salt_overlay.png`),
moved from the top-left to the top-right corner of the item (x 10 to 14, `SHIFT_X = 9` in make_seasoning.py); only the
textures changed, the models and the code are the same. FO-60.
**Flavors switched off (`food/seasoning #20`):** ghost pepper, ice, chorus sauce, glowing sauce, blazing (ardent) sauce
and relish have no icon of their own yet, so they season nothing (`off: true` in `flavors.js`: no craft, tag, pair,
effect or overlay). Their items, recipes and trades stay, food that already carries one keeps its name, and the Ghost
Pepper Popcorn Box is hidden without a recipe. The icons come with the food additions update. Test FO-107. Grilled,
cumin, pepper, chili, honey mustard, buffalo and barbeque have their own icons, and every flavor overlay sits at the
top left (`seasoning #41`).

**Powdered sugar block in WTHIT (2026-11-02, TODO `food/seasoning #14`):** WTHIT's vanilla plugin shows every
`PowderSnowBlock` as a snow block (its `override_powder_snow` option), so the powdered sugar block read "Snow Block" /
Minecraft. Creative Delight `compat/wthit/WthitPowderedSugar` (plugin `creativedelight:powdered_sugar_name`, client)
overrides the powdered sugar block first (priority 0) with its own state, so WTHIT shows the block's own name and mod;
real powder snow keeps WTHIT's default. FO-61.

Limits: a seasoned food used as a
recipe input loses the seasoning; JEI shows seasoned and plain popcorn as one entry (no subtype interpreter). Not built
from row 3: pepper, dill, cream and onion, ice cubes, popcorn variants. FO-45 to FO-48.

### 3.13 Powdered sugar (BUILT 2026-10-25, rebalanced 2026-10-29; scratch r1031 2026-10-31: recipes PASSED, the 0.5 second results client check pending)

2026-10-31 (owner): block texture is the sugar cube palette on vitrified sand (`textureswapper/powdered_sugar/out2/vitrified_sand__sugar_cube.png`, `make_moss_candidates.py`); replaces the moss shape. WTHIT: no pick item, so the block model is the icon and the name is the block's own, "Powdered Sugar" (check PS-WT in game).

`dishes/ingredients #16`, with the sugar seasoning of `food/seasoning #5`. Three pieces, all `creativeengineering:`:
- **Item** `powdered_sugar` (KubeJS, [baking_ingredients.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/baking_ingredients.js)):
  ground sugar. Create crushing and Millstone: 1 sugar -> 1 powdered sugar plus a 50% second (1.5 on average); mortar:
  3 sugar -> 4 (`NCH.foodGrinding`, mortar ratio set by hand; `dishes/ingredients #23`, 2026-10-29, was 1 -> 1 on all
  three). In `#forge:sugar`
  ([cookingtags.js](../kubejs/server_scripts/tags/cookingtags.js)), so it goes wherever the pack-wide sugar swap
  (cooking.js "Sugar") or a pack recipe takes `i.any_sugar`.
- **Block** `powdered_sugar_block` (Creative Common `food/PowderedSugarBlock`, extends `PowderSnowBlock`, powder snow's
  properties): sink in it, leather boots walk on it, no fall damage, no block item, drops nothing (as powder snow).
  Unlike powder snow it does not freeze, burning mobs don't melt it, and it makes no snow particles. Inside it there is
  no powder snow fog (vanilla checks the powder snow block itself).
- **Bucket** `powdered_sugar_bucket` (`food/PowderedSugarRegistry`, a `SolidBucketItem`): places the block, an empty
  bucket picks it back up; leaves its bucket in a crafting grid.
- **Recipes** ([powdered_sugar.js](../kubejs/data/creativedelight/kubejs/creativedelight/powdered_sugar.js); `dishes/ingredients #23`, 2026-10-29):
  Vacuum Chamber, evacuating, bucket + 4 sugar -> powdered sugar bucket, 600 ticks (mirrors Vintage Improvements'
  bucket + snow block -> powder snow bucket; `NCH.viVacuumizing`; was 3 sugar); the best rate, 2 powdered sugar a
  sugar. Grid: powdered sugar bucket -> 8 powdered sugar, bucket stays (was 3); bucket + 8 powdered sugar -> powdered
  sugar bucket (new). Tactical Fishing's catch recipe for the bucket is removed (CD `vintagedelight/recipes.js`, with the
  salt bucket's).
- **Seasoning** `sugar` ([seasonings.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/seasonings.js)): sugar or powdered sugar
  (not glycerol), +1 nutrition (placeholder). Test food: Create Factory's waffle. Popcorn is out: Corn Delight's
  popcorn + sugar is caramel popcorn. Which foods take it is still open (`food/seasoning #5`).
- **Textures** (`textureswapper/powdered_sugar/make_psugar.py`, sheet `preview_sheet.png`): item = sugar's palette on
  Create Confectionery's cocoa powder; block = the sugar cube palette on Immersive Weathering's vitrified sand (owner, 2026-10-31, see above; LGPLv3
  credited in CD's NOTICE-thirdparty.txt; 2026-10-29 it was the vanilla moss block, `block_moss_soft1`; before that `block_soft`, sugar and sugar cube palettes on powder
  snow, which read as snow); bucket = sugar and sugar cube palettes on the powder snow bucket's snow pixels. The block
  model keeps powder snow's (inner-face) shape.
- **JEI** (2026-10-29, open): the block has no item of its own. The bucket is a `SolidBucketItem` (a `BlockItem`), so
  Forge maps the block to it: pick-block, WTHIT and any JEI slot that shows the block show the Powdered Sugar Bucket.
  No code path found that shows snow or powder snow for it; which JEI view showed snow is not known yet (FO-52).

FO-50 to FO-53. Scratch: SQ-PS-06 (milling / crushing second-result chance by recipe probe, no JEI needed; added deep scan 2026-11-02).

### 3.14 Sweeteners (BUILT 2026-10-25, not run; TODO `dishes/ingredients #3`)

Owner, 2026-10-25 (revised the same day): a sugar slot takes a sweetener tag by kind of recipe. Tags in CD
`creativedelight/tags.js`; honeycomb and the honey bottle stay out of `#forge:sugar`, so cans and the strict recipes
do not take them.

| Kind | Tag (`i.` key) | Takes |
|---|---|---|
| Cooking (the rest) | `#creativedelight:sweeteners` (`any_sweetener`) | sugar, powdered sugar, glycerol, honey bottle, honeycomb |
| Drinks | `sweeteners/drink` (`any_sweetener_drink`) | sugar, powdered sugar, honey bottle |
| Keg and wine brewing | `sweeteners/brewing` (`any_sweetener_brewing`) | sugar, powdered sugar, honey bottle, honeycomb |
| Not food | `sweeteners/plain` (`any_sweetener_plain`) | sugar, powdered sugar |
| Strict | plain `minecraft:sugar` | powdered sugar, its bucket, the sugar cube |

- **Data recipes:** four disjoint swap passes in CD `minecraft/recipes.js` (a swapped slot holds a tag with sugar in it, so
  a later pass would match it again): brewing (Brewin' keg, Vinery wine), plain (Botania, Pretty Pipes and SecurityCraft
  modules, PNC speed upgrade and ethanol, bioethanol, blaze cake, potions, fermented spider eye), drinks (the drink food
  type plus 20 recipe ids: fluid drinks, and Farmer's hot cocoa and melon juice, which have no food type), then cooking.
  Lists from a scan of every jar's recipes taking `minecraft:sugar` (215 with nested jars; none take `#forge:sugar`).
- **Script recipes:** cooking slots use `i.any_sweetener` (pie / cake `SWEET` is the one tag); drink slots (Veggies
  juices, chorus juice, melon juice, IE cider, Kettle cider / melon juice / hot cocoa, pickerelweed juice) use
  `i.any_sweetener_drink`; the pack's keg flaxen cheese and pale jane (`alcohol.js`) use `i.any_sweetener_brewing`.
- The sugar seasoning (3.12) stays sugar or powdered sugar.
- Test: RC-25 (SQ-CDB-02).

### 3.15 Batter grains (BUILT 2026-10-29, recipe slots scratch server PASSED r1031 2026-10-31 (SQ-PS-05); TODO `dishes/ingredients #24`)

Each grain slot of Rustic Delight's batter takes wheat flour, cornmeal or rice (`[i.t_flour_or_cornmeal, i.rice]`, the
pancake recipes' ingredient). Pot: milk + egg + 2 grain -> 2 batter, swapped in place in
[baked_goods.js](../kubejs/data/creativedelight/kubejs/creativedelight/baked_goods.js) (`replaceInput` on wheat, which
also reaches Slice & Dice's heated-mixer copy; was wheat flour since the oven audit, wheat upstream). Heated mixing:
2 grain + 2 bowls + 250 mB egg solution -> 2 batter
([rusticdelight/recipes.js](../kubejs/data/creativedelight/kubejs/rusticdelight/recipes.js); was 2 wheat flour). Cornbread
batter (Corn Delight, cornmeal) is a different item and unchanged. FO-58.

### 3.16 Golden and gilded food (DECIDED 2026-11-02; values, names and recipes BUILT 2026-11-03, [golden_food.md](golden_food.md) 3.4 to 3.7)

Owner decisions. Replaces the "enchanted golden foods 8 / 8" values (TODO `food/types-and-tuning #3`) and the old D2.

**Names.** The enchanted golden foods are called **gilded** everywhere in language (lang only; ids stay `enchanted_golden_*`). "Golden" is the plain tier.

**Values: multipliers of the input food.** A golden food's hunger and saturation are its input food's hunger and saturation times a golden multiplier; a gilded food's are the input's times a gilded multiplier. The two tiers have different multipliers. Both multipliers are derived from the vanilla ratios: golden apple, golden carrot and enchanted golden apple against apple and carrot.

Vanilla 1.19.2 for reference (nutrition / saturation points = nutrition x 2 x modifier):

| Food | Nutrition | Modifier | Saturation points |
|---|---:|---:|---:|
| Apple | 4 | 0.3 | 2.4 |
| Carrot | 3 | 0.6 | 3.6 |
| Golden apple | 4 | 1.2 | 9.6 |
| Golden carrot | 6 | 1.2 | 14.4 |
| Enchanted golden apple | 4 | 1.2 | 9.6 |

Vanilla ratios: hunger x1 (apple to golden apple) and x2 (carrot to golden carrot); saturation points x4 for both, and the enchanted golden apple equals the golden apple, so vanilla alone cannot separate the tiers.

**Set by the owner 2026-11-02: golden = x2, gilded = x4, hunger capped at 20 per food** (golden and gilded alike; the cap applies after the multiplier), applied to both hunger and saturation points (so the saturation modifier is unchanged from the input food). The multipliers are config values in `food_tuning.json`, not constants.

**Effects.** Keep today's effects on every golden and gilded food for now. Later (row `food/types-and-tuning #24`): golden foods get a buff by food family (sweets speed, fruit regeneration, veggie strength, and so on; the table is a later decision).

**Recipes (new rule).**
- **Golden food:** shaped, the input food plus **8 gold nuggets** (replaces whatever the goldenfood recipes use today).
- **Gilded food:** a **sequenced assembly** (Create) on the golden food: 8 loops, each adding 1 gold ingot and 125 mB of experience fluid (8 ingots and 1000 mB in total). The result is the gilded food. Confirmed by the owner 2026-11-03 for every gilded food, the gilded apple included; built in the `goldenEnchant` helper (press step kept).
- **Built 2026-11-03 (golden_food.md 3.4a, 3.6, 3.7):** multipliers in `kubejs/generation_scripts/food/food_tuning.json` `golden`, applied by CD `goldenfood/golden_values.js` to the apple, carrot and Golden Food's 21 food pairs (the saturation modifier stays the input's, so a capped food's saturation is capped with it); gilded names by client lang. Open: the golden apple recipe (still 8 ingots), the two cakes' values, the pack's other golden foods (glistering melon, moss clump, nutritional bar, roll).
- Rows `food/types-and-tuning #22` (recipes) and `#23` (gilded names).

### 3.17 Raw meat, cans and Spice of Life (DECIDED 2026-11-02, not built)

- **Raw meat Hunger chance.** All raw meat and fish (and raw skewers) use raw chicken's Hunger chance and show it the same way in AppleSkin (the shank color of a food that can give Hunger). **Raw chicken alone** keeps an additional poison chance. No new "nasty" food type: the downside is folded into the vanilla raw-chicken behaviour. Supersedes the "nasty food type" wording of the Barbeque's Delight owner decisions O26 and O27.
- **Cans in Spice of Life.** A can is not a unique food. It counts as the food that went into it (the `canned` parity rule's "source's Spice of Life value" stays; the separate-food reading is rejected).
- **Out-of-band values** are reviewed and exempted, not snapped (D1).

### 3.18 Canned effects and canned golden food (decided 2026-11-02, built for 1.4.0 on 2026-12-29, not run)

**General rule.** A canned food gains the effects of its input food, and the length and strength of each effect roughly match the total of the input (a can of N servings is worth N of the food, per serving). This replaces the "one level stronger than the source" behavior of Canned Goods' own code for foods that have a source.

**Canned golden food.** Golden and gilded cans follow one value rule: a can's hunger and saturation come from the canned parity rule applied to the golden or gilded food's own (multiplied, capped, 3.16) values. Canned golden apples and canned gilded (enchanted) apples follow it like every other golden can. Their effects follow the general rule from the golden and gilded apple.

**Per can** (Canned Goods code effects, `CANNED_CODE_EFFECTS` in `tools/food_catalog.py`):

| Can | Decision |
|---|---|
| Pufferfish, rotten flesh, spider eyes, poisonous potatoes | **Keep** today's effects (Hunger IV, Nausea II, Poison III; Hunger II always; Poison II; Poison II always) |
| Honey bottles | Same effect as the vanilla honey bottle (clears poison) |
| Glow berries | Glowing I 15 s (was Glowing II 3 s) |
| Chorus fruit | Random teleport as the vanilla fruit (before 1.4.0 the can did not teleport, it dropped random blocks). Golden and gilded chorus cans then teleport again, up to 16 and 32 blocks to each side (L36 of [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md)) |
| Golden and enchanted apples | The general rule from the golden and gilded apple (3.16): Regeneration II 1.65 s, Speed II and Nourishment 10 s; enchanted: Regeneration III 6.65 s, Speed III and Nourishment 20 s |
| Suspicious stew | Each serving applies 3 random brewable effects, 5 s, level II (I when no potion has a level II) |
| Hot hot hotpot, soda, oculemonade, reef cola | Not discussed; unchanged |

**How it is built.** Canned Goods' own effect code is off for the cans (`CannedGoodsEffectsMixin`). Plain effects are food
effects, so JEED and the can tooltip read them; the rest are acts of the can (`food/CanActs`, set by
`tools/gen_can_types.py`), run by the server at the end of the bite: the teleports, clearing effects, healing, experience,
air and the stew's random effects. Only a can that cures (it ends effects: honey, milk powder and the like) can be eaten at full hunger;
a can that only heals or gives Regeneration needs hunger (`canning #30`). "Brewable" is any effect a registered potion carries, good or bad, without instant
ones and effects the pack removed. A seasoned food loses its seasoning in a can.

### 3.19 Food value copies and absolute rows

One applier, Creative Delight's `kubejs_startup/creativedelight/food_value_copies.js`, sets food values that are not
the item's own. Each owning script adds a row to `global.foodValueCopies` (target item_dict key -> row):

- `'source_key'`: the target takes the source's whole food (values, effects, flags).
- `{ from: 'source_key', effects: false }`: the same without the effects.
- `{ absolute: { ... } }` (new, design rule V-36): values set directly. Fields `nutrition`, `saturationMod` (the
  modifier), `meat`, `alwaysEat`, `fast`, `effects`, `keepEffects`, `dropEffects`, `dedupeEffects`,
  `requireEffects`; a field left out keeps the target's own value (0 or false when the item is not a food). `effects`
  is a list of `{ effect, ticks, amplifier, chance, visible, unlessHas }` with an effect id or a `global.effect` key,
  resolved through `global.effect.resolve`; they are added after the target's own effects when `keepEffects` is true
  (the default when `effects` is left out), else in their place; `visible: false` hides the particles and the icon, as
  Brewin's own Intoxication; `unlessHas` skips the effect when the list already holds one of those effects.
  `dropEffects` removes effects from the target's own list, then `dedupeEffects` keeps the longest entry of each
  effect. `requireEffects`: a row whose listed effect is not registered is skipped (the food stays as shipped).
  Two scripts may fill one row: `global.foodValueCopies.absolute(key, fields)` merges into an existing absolute row.

Absolute rows in use (built 2026-11-17, P3b): Delightful's 3.8.1 hunger and saturation (`delightful_foods.js`, one
row per `delightfulFoodValues` pair), the Bellini Cocktail (`fruits_foods.js`, `dedupeEffects`) and Ghost Charcoal
(`vintage_items.js`); their hand `FoodProperties$Builder` rebuilds are gone. Creative Brewing's `alcohol_drinks.js`
(P3c): one row per alcoholic drink (hunger 1, saturation 0, always edible, own effects but Nausea, hidden Intoxication
unless it has one, Nausea unless Tipsy), merged into the Bellini's row; it still logs `[alcohol] food values set on N
of 44 drinks`. The `/dumpall` food dump diff must be empty (SQ-RFX-09, SQ-RFX-19).

Rows added 2026-11-19 (plan_food_batch_1119.md; written as plain `{ absolute }` rows because these files load before
the applier defines `absolute()`): `creativedelight/cheese_values.js` (dishes whose milk became cheese, 3.20),
`creativedelight/edible_seeds.js` (3.21) and the warm drinks in `creativedelight/drinks.js`
([creative_delight_drinks.md](creative_delight_drinks.md) 4.3).

### 3.20 Cheese for milk (`dishes/meals #45`, 2026-11-19)

Dishes whose milk stood for cheese take any cheese (`#forge:cheese`: flaxen wedge, cheese slice; Scarlet is not in
it): Veggies Delight lasagna, Corn Delight nachos, FD stuffed potato (shapeless and assembly), Fungi truffle pasta, More
Delight creamy pastas (and the Veggies compat copies), Brewin' fiery fondue pot, and the pack's grid routes for broccoli
soup, pasta with broccoli, truffle pasta and the creamy pastas. Veggies' milk broccoli soup and pasta pot recipes are
removed (its Vintage compat cheese versions stay). Mashed potatoes keep milk. Data: `creativedelight/cheese_for_milk.js`
and the mods' grid lines. Values (R13 "compensate"): +3 hunger for a bowl dish, +1 per feast serving, modifier kept
(the soup rule draft of `food/types-and-tuning #8`). Tests SQ-FF-03, SQ-FF-04.

### 3.21 Edible seeds (`dishes/ingredients #40`, 2026-11-19)

Sunflower seeds and corn kernels: 1 hunger, modifier 0.25 (0.5 saturation points); pumpkin, oat and mixed seeds: 1
hunger, no saturation (owner R15). Tag `#creativedelight:edible_seeds` (the five; `i.t_edible_seeds`) replaces
`#forge:seeds` in trail mix and Delightful's stuffed cantaloupe; no other food recipe took a seed (scan of every
recipe jar, 2026-11-19; Create Crafts & Additions' seed oil and PneumaticCraft's vegetable oil keep `#forge:seeds`).
Test SQ-FF-09.

### 3.22 Fats and oils (`dishes/ingredients #10`, 2026-11-19)

Owner R12, R19, R22 (plan_food_batch_1119.md wave D). Each part has a `[fats]` switch in `creativedelight-common.toml`
(`global.CD.fats(id)`, CDConfig `fats`): off drops its recipes, tags and drop on `/reload`; the items stay registered.

| Part (switch) | What |
|---|---|
| Blubber (`blubber`) | `creativedelight:blubber` (own recolored texture, 3.22.1). The Alex's Mobs cachalot whale drops 3-6 (Creative Loot drop rule; its own table is empty). A Knife cuts one into 2 animal fat. In `#forge:animal_fat`; soap fat (Compat `other/misc_mods.js`) |
| Whale oil (`whaleOil`) | `creativedelight:whale_oil` bottle (container glass bottle) and fluid (own recolored textures, 3.22.1). Made only in the whale oil cauldron (3.22.1); Spout / Item Drain move 250 mB between bottle and fluid. Fluid in `#forge:lubricant`; soap fat |
| Animal fat oil (`animalFatOil`) | 2 animal fat + bottle -> 1 Cooking Oil in the pot; Delightful's animal oil bottle recipe removed and the item merged into Cooking Oil (swaps `merges_delightful_oil.json`) |
| Seed oil (`seedOil`) | `#forge:seeds` joins `#rusticdelight:cooking_oil_ingredients` (Rustic's pot and mixer cooking oil recipes); Spout: bottle + 250 mB Crafts & Additions seed oil -> Cooking Oil |
| Fish oil (`fishOil`) | `alexsmobs:fish_oil` joins `#rusticdelight:cooking_oil`; 2 raw fish (`#forge:raw_fishes`) + bottle -> 1 fish oil in the pot (its 4-blobfish craft stays). Recipes that took the Cooking Oil item take the tag (fried eggs, cultured meats, cider donut, hops salad) |

#### 3.22.1 Whale oil cauldron (`dairy-fats-and-batter #4`, owner 2026-12-26)

Built 2026-12-26: block `creativedelight:whale_oil_cauldron` (CD `fats/WhaleOilCauldronBlock`; recipe type `creativedelight:cauldron_boiling`, shared with the sap cauldron), recipe
`R.cauldronBoiling(whale_oil, glass_bottle, whale_oil_cauldron, 480)` in CD `fats.js` behind `whaleOil`. This is the only
route (owner, 2026-12-26): no Cooking Pot and no mixer recipe.

- A Blubber used on an empty cauldron starts level 1; 3 Blubber fill it. Fewer than 3 do not boil.
- Over heat (the sap cauldron's sources) a full cauldron loses one level every 480 ticks, showing oil from the first
  step, down to level 1; a Glass Bottle then takes one Whale Oil and leaves an empty cauldron.
- Broken with Blubber in it, it drops the cauldron and the Blubber; with oil, the cauldron alone. It and the sap cauldron
  are mined with a pickaxe.
- JEI information page on Whale Oil and Blubber (`hearthandharvest/jei_info.js`).

Ruled:
- Template: Hearth & Harvest's sap boiling (`SapCauldronBlock`, `R.cauldronBoiling`), same times and rates; the vanilla
  iron cauldron.
- Blubber goes in, one level per blubber, 3 levels. One glass bottle takes one level of whale oil.
- Blubber in the cauldron is the blubber slime block shrunk to 12 px (3/4), inside the walls (x, z 2 to 14), its top at
  the vanilla fill heights y 9, 12 and 15 (levels 1 to 3), cut off below the cauldron floor. It is translucent, with the
  Banana Slug Slime Block's inner bubbles.
- Whale oil uses the still fluid texture at the same heights.

Textures (sources in [sources.csv](texture_sources/sources.csv), authors in the jar's NOTICE):

| Use | Texture |
|---|---|
| Blubber item | [item/blubber.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/item/blubber.png) |
| Blubber block side | [block/blubber_slime.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/block/blubber_slime.png) |
| Blubber block top and bottom | [block/blubber_slime_top.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/block/blubber_slime_top.png) |
| Blubber bubbles | [block/blubber_slime_bubble.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/block/blubber_slime_bubble.png) |
| Whale Oil item | [item/whale_oil.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/item/whale_oil.png) |
| Whale oil fluid, still | [fluid/whale_oil_still.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/fluid/whale_oil_still.png) |
| Whale oil fluid, flowing | [fluid/whale_oil_flow.png](../development/creativeDelight/src/main/resources/assets/creativedelight/textures/fluid/whale_oil_flow.png) |

**Whale Oil Lamp** (`dairy-fats-and-batter #1`, 2026-11-22, plan_unblocked_batch_1121.md R13). `creativedelight:whale_oil_lamp`
(CD `fats/WhaleOilLamp`, `WhaleOilLampBlock`, a `LanternBlock` with `lit`): stands or hangs and waterlogs like a lantern,
same shape, strength and sound; placed unlit (light 0), lit by hand with flint and steel (1 durability) or a fire charge
(used up) to light 15, the lantern's. Water puts it out and an unlit waterlogged lamp cannot be lit. Recipe 8 iron nuggets
around a Whale Oil (`fats.js`, behind `whaleOil`); `#minecraft:mineable/pickaxe`; drops itself. Model parents
`template_lantern` / `template_hanging_lantern` (cutout), one pair lit and one unlit. Textures
(`dairy-fats-and-batter #10`, owner 2026-12-28): the vanilla lantern recolored with `palette_swap.py`, lighter iron for the
metal, sunny quartz for the lit flame, stone for the unlit flame (still, no flicker); the item keeps the lit look.

Oil tank (`dairy-fats-and-batter #3`, owner values 2026-11-22, F3; CD `fats/WhaleOilLampBlockEntity`, `WhaleOilLampItem`,
config `[whale_oil_lamp]` in `creativedelight-common.toml`, read live): `tankMb` 1000, a crafted lamp (no
`BlockEntityTag`) is full; while lit it burns `burnMb` 1 every `burnTicks` 24 and goes out (unlit) at 0; an empty lamp
cannot be lit. Refill by hand: a Whale Oil bottle adds `bottleMb` 250 when that much fits (the glass bottle comes back);
any fluid container item holding the whale oil fluid gives up to `bucketMb` 1000 (the pack has no whale oil bucket item:
the fluid is `noBucket`). Broken, it keeps its oil (`copy_nbt` Oil -> `BlockEntityTag.Oil` in the loot table); the
item tooltip reads "Oil: N / 1000 mB". Light is not configurable (block light is fixed per state at registration).
Tests SQ-FO-17, SQ-FO-18, CQ-FO-63.

### 3.23 Cauldron recipe helpers (`dairy-fats-and-batter #4`, 2026-12-24)

Owner T-OJ2. Two helpers in `neoCraftHelper.js`, one per mechanic; the numbers live in the scripts, not in Java or JSON.

| Helper | What it writes | Used by |
|---|---|---|
| `R.cauldronBoiling(output, container, cauldron, stepTicks, e, id)` | A `hearthandharvest:cauldron_boiling` recipe (hearth member `machine/CauldronBoilingRecipe`, synced to clients): over heat the block loses a level per `stepTicks`, at the last level the container item takes the output | Sap: `sap_cauldron`, 480 ticks a level, glass bottle -> 1 syrup (CD `hearthandharvest/recipes.js`; same numbers as before) |
| `R.cauldronEvaporation(output, [1 level, 2 levels, full], e)` | The Salt's three `cauldron_evaporation` loot tables, in `ServerEvents.highPriorityData` | Salt 3, 5, 8 (CD `creativedelight/salt.js`) |

The whale oil cauldron (3.22.1) is the helper's second user. A new boiling cauldron also needs its block: fill, levels and art are Java (`SapCauldronBlock`). Without a recipe a filled
cauldron stays as it is. The sap recipe does not depend on the `[recipes]` switch. Tests: SQ-SALT2-02, HNH-69 and its SQ-HH rows.

### 3.24 Bread slicing (`dish-merges #3`, 2026-12-26)

One cutting recipe (CD `creativedelight/bread_recipes.js` `bread_slice`, knife, with More Delight loaded): any loaf in
`#creativedelight:sliceable_bread` -> 4 Bread Slice. It replaces More Delight's and Veggies Delight's slicing recipes. The
tag (`bread_tags.js`): `#creativedelight:bread_loaf` (bread, cornbread, cauliflower bread, sourdough) plus banana,
cantaloupe and nether wart sourdough bread. Not gingerbread (owner), and not garlic bread (a slice toasts and toast makes
garlic bread, which would copy items). Sandwiches taking slices waits for
[plan_food_farming.md](plan_food_farming.md) 4.15. Test SQ-RC-20 ([recipes_cooking.md](recipes_cooking.md) 7).

## 4. Limits and decisions

### 4.1 Limits
- The export reads `getIngredients()`; IE machine recipes don't fill it, so IE routes are missing from the chains.
  7 recipes couldn't be read at all.
- Code-side effects aren't in the export; Canned Goods' are listed by hand in the tool (`CANNED_CODE_EFFECTS`),
  other mods' are only flagged by class in `catalog.json`.
- Types are for the recipe and tuning layers only. Nothing in game shows a food's type yet (a tooltip line would go
  in [tooltips.md](tooltips.md)).
- New item_dict keys need a restart; until then the tag script warns and skips those foods.
- Spice of Life counts a can and its source as two different foods; there's no way to merge them in the mod.

### 4.2 Findings (2026-09-28)

1. **Canned Goods saturation is broken** (FIXED for every Canned Goods food can 2026-10-21: the reused cans since 1.0.6,
   the 15 no recipe makes now take their family's values from gen_can_types.py, [can_parity.md](can_parity.md) 8). Its modifiers are 1 to 42 where the game expects about 0.1 to 1.2 (the
   MCreator field was filled with saturation points). Every can refills saturation to the hunger level; canned steak
   is 16 / 24, 30 times the saturation of two steaks. The same numbers make cans the top Spice of Life foods
   (canned suspicious stew 11.98, canned steak 10.17): 16 cans reach every threshold.
2. **Canned Goods ids are crossed.** `canned_carrots` is "Canned Pumpkin Pies" (sized for 2 pies) and the 2-carrot
   recipe makes it too, so carrots have no can of their own; `canned_pumpkin_pie` is "Canned Golden Carrots";
   `canned_golden_carrot` is a second golden carrot can with no recipe; `canned_beetroot_soup` is labeled
   "Canned Bread"; `canned_mushrooms` ("Canned Mushroom Stew") is made from 1 brown + 1 red mushroom but valued as 2
   stews. Canned cookies and the golden and notch apple cans are flagged as meat. Oculemonade runs Soda's effect
   (Speed II). The golden apple cans amplify their source (regeneration III, absorption V).
3. **Golden Food changes vanilla.** Golden carrot is 4 hunger here (vanilla 6), and the enchanted golden apple plus
   all 23 enchanted golden foods are 8 / 8 (vanilla 4 / 1.2), worth 7 Spice of Life each.
4. **Spice of Life config drift.** Per world; a `defaultconfigs` copy since 2026-10-22 (2.3, FO-32), older worlds
   keep their own. Workspace has 31 benefit entries for
   17 thresholds. The default benefits include `attribute,generic.speed,2`, not a real attribute name (probably
   skipped; check the log on the next start). The default complexity list names two mods that weren't installed
   then (`farmersrespite`, `largemeals`): harmless. Farmer's Respite was added 2026-10-02, so its 10 entries (black tea twice;
   6 teas at 3, rose hip pie and coffee cake slices at 4, Blazing Chili at 5) now apply; only the 4 `largemeals` entries are dead (the jar's
   `ComplexityParser` logs `Item is not food: largemeals:...` for each). The Large Meals port
   ([large_meals.md](large_meals.md), built 2026-11-01, not installed) makes the entries live. Unknown benefit attributes are dropped
   silently (`AttributeBenefit.createAttribute` marks them invalid, no log line). Fixed 2026-10-27 in the pack copy
   (`defaultconfigs/` and `configs_edited/server_config/`): `attribute,generic.movement_speed,0.01`; worlds made before
   keep the old line until their `serverconfig/` copy is replaced (TODO `food/types-and-tuning #4`).
5. **Placed pies and non-vanilla cakes** didn't count for Spice of Life when bitten from the block (only the vanilla
   cake does, as Farmer's Delight's cake slice); their slices do when eaten from the hand. FIXED 2026-10-22
   (`types-and-tuning #5`): Creative Common `food/PlacedFoodSol` + `mixin/ServerPlayerGameModePlacedFoodMixin`
   (`useItemOn` HEAD/RETURN state compare, server side, no fake players, nothing with a knife in hand) records the
   slice through SoL's `FoodTracker.updateFoodList`. Pies (any FD `PieBlock`) count as their slice item; cakes and
   puddings come from `kubejs/generation_scripts/food/placed_food_slices.json` (own slice where one exists:
   Neapolitan -> Abnormals Delight slices, coffee cake, Create C&A's chocolate cake -> Abnormals Delight's chocolate
   slice (what the knife gives since the merge, item_merges.md 2.3; was Central Kitchen's slice until 2026-10-22),
   C&A's honey cake -> Central Kitchen's honey slice, fig pudding; golden
   cakes have none and count as `farmersdelight:cake_slice` like the vanilla cake; mangosteen cake counts as its
   own edible item). Candle cakes count as the cake they turn into (vanilla's included: SoL skips those). The map
   must name food items (SoL drops non-food entries on load). Read at server start. FO-43.
6. **item_dict** (FIXED 2026-10-19, [plan_1.0.9.md](plans_archive/plan_1.0.9.md)): `i.catfish_slice` points at `alexsmobs:raw_catfish_slice`, which
   doesn't exist (it's `alexsdelight:`; `cooking.js` overrides it at runtime); `i.bacon` is
   `farmersdelight:cooked_bacon` (the raw bacon's key is another).

### 4.3 Decisions for you before the tuning build

Answered by the owner 2026-11-02 except D3 (pinned) and D4 (open).

- **D1** (answered) Bands: **review and exempt**. The `--report` lists foods outside their band; the ones kept get `exempt: true`. Nothing is snapped.
- **D2** (answered, replaces the "back to vanilla" idea) Golden and gilded food follow the multiplier rule in 3.16.
- **D3** (PINNED 2026-11-02) Spice of Life complexities, ladder and benefit trim wait until the majority of food effects are determined. Golden buffs by family are a later row (3.16).
- **D4** (answered 2026-11-02, suspicious stew still to confirm) Canned effects follow the input food (3.18, row `cans/canning #20`).
- **D5** (answered) A can is not a separate food in Spice of Life: it counts as the food inside it (3.17).
- **D6** (answered) Every raw meat and fish takes the raw chicken Hunger chance, shown the same way in AppleSkin. Chicken alone has the extra poison chance. No new "nasty" food type (3.17).

### 4.4 Rejected
- **Types as hand-written tag lists in a script:** 615 foods would make the script the place to edit, and the tool
  couldn't check it. JSON keyed by item_dict keys keeps ids in the dict and lets the tool add and check.
- **Item ids in food_types.json:** would define ids a second time (item_dict is the one place for ids).
- **Editing the per-world Spice of Life toml as the source of truth:** differs per world and resets with new worlds;
  the KubeJS map fill applies pack-wide.
- **Fried eggs as a `kubejs/data/farmersdelight/recipes/` override** (would keep Farmer's Delight's ids): recipes go
  through NCH in this pack; the NCH ids are fine.
- **Removing the Slice & Dice oil copy with `R.remove`:** does nothing, the copy doesn't exist yet when KubeJS
  removes (3.7). Turning off `basin_cooking` in `sliceanddice-common.toml` would drop every copy.
- **Scratch dedicated server for the dump:** the client was using 10 of 14 GB, so the dump ran in your world instead.

### 4.5 Planned (scratchpad 2026-10-21)
- **Fats and oils** ([TODO](todo/todo.csv) `dishes/ingredients #10`): animal fat drops only from cows, pigs and nether
  cows (knives give more meat and fat); whales drop blubber, made into whale oil that works the same; tallow crafted
  from animal fat (no tallow drops); animal oil removed, animal fat cooks into cooking oil, which takes animal oil's
  crafts; more seeds into cooking oil, bottled seed oil; fish oil counts as cooking oil, more fish into fish oil.
- **Sweets:** the single smoothie goes or becomes a type with variants (`baking/sweets #5`); matcha and salmonberry ice
  creams made not gross, ice cream parity (`baking/sweets #4`); every ice food takes ice or ice blocks (`dishes/ingredients #5`).

### 4.6 Planned from the scratchpad (2026-10-24)
- **Merge salts, pink salt** ([TODO](todo/todo.csv) `food/seasoning #6`): the salt items of The Salt and Vintage Delight
  become one, Vintage's pink salt dust (textures, recipes, tags). Open: which salt wins (recommend Vintage's `salt_dust`).
- **Salt layers** (`food/seasoning #7`): place a layer while standing in it without being pushed up, and retexture the
  layer as a palette swap of another layer block. Port change (`SaltLayerBlock`, a snow layer). No open decision beyond
  which layer block is the palette source.
- **AppleSkin** (`food/seasoning #8`): BUILT 2026-10-26 (3.12): Salt's handler already showed `Salted`; the pack
  handler now runs after it, so salted and seasoned food shows both. FO-54.
- **Seasoned icons** (`food/seasoning #9`): BUILT 2026-10-26 (3.12): one overlay per seasoning, salt's shape in the
  seasoning's colours. FO-55.
- **Honeycomb** (`dishes/ingredients #22`): counts as sugar in heated mixing (2 sugar per honeycomb) and as honey in some
  recipes; spreads on toast. Open: which recipes.
- **Jams** (`dishes/jams #1`, `#5`): one jam family (Fruits Delight's jam item, Vintage's jam block, mason jars take glass
  panes, recolour per jam) and nut butter merged with nut mash. Open: which jar item stays, which nut item survives.
- **Seasoning JEI split** (`food/seasoning #1`, future): one JEI category per seasoning type instead of the single
  Seasoning page of 3.11.

## 5. File map

- [dump_food.js](../kubejs/server_scripts/_lib/dump_food.js): `/dumpfood`
- [food_types.json](../kubejs/generation_scripts/food/food_types.json): types, exclusions, canned map
- [foodtypetags.js](../kubejs/data/creativedelight/kubejs/creativedelight/food_type_tags.js): the tags
- [item_dict.js](../kubejs/startup_scripts/_lib/item_dict.js): generated "Food mods" block before `// Validation`
- `tools/food_catalog.py`: classifier, checker, catalog writer
- [cooking.js](../kubejs/server_scripts/cooking/cooking.js) "Protein / Egg": fried egg restore, cooking oil pot and mixer
- [cookingtags.js](../kubejs/server_scripts/tags/cookingtags.js): pumpkin seeds in `#rusticdelight:cooking_oil_ingredients`
- [neoCraftHelper.js](../kubejs/startup_scripts/func/neoCraftHelper.js): `smoking(output, input, e, id, xp, cookingtime)`
- [food_values.js](../kubejs/startup_scripts/cooking/food_values.js): one food's values copied onto another (cantaloupe slice, glistering melon slice)
- [stack_sizes.js](../kubejs/startup_scripts/changes/stack_sizes.js): egg stack sizes (the `egg` rule; `item_properties.js` removed in 1.0.5)
- patcherMod [compat/jei/SeasoningJEI.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/compat/jei/SeasoningJEI.java)
  and [SeasoningCategory.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/compat/jei/SeasoningCategory.java): the Seasoning JEI page (3.11)
- Pack seasonings (3.12): Creative Common `food/Seasonings.java`, `SeasoningRecipe.java`, `SeasoningTooltip.java`;
  [seasonings.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/seasonings.js) (definitions), [seasoning.js](../kubejs/data/creativedelight/kubejs/creativedelight/seasoning.js) (crafts),
  [seasoning_lang.js](../kubejs/assets/creativedelight/kubejs/creativedelight/seasoning_lang.js) (names), NCH `season`; [seasoning_tags.js](../kubejs/data/creativedelight/kubejs/creativedelight/seasoning_tags.js)
  (family and seasonable tags); `food/SeasonedItemModel.java` + `mixin/SeasonedItemModelMixin.java` and
  [make_seasoning.py](../textureswapper/seasoning/make_seasoning.py) (icons)
- Powdered sugar (3.13): Creative Common `food/PowderedSugarBlock.java`, `PowderedSugarRegistry.java`;
  [powdered_sugar.js](../kubejs/data/creativedelight/kubejs/creativedelight/powdered_sugar.js) (recipes), item in `baking_ingredients.js`, NCH `viVacuumizing`
- [food_catalog.md](food_catalog.md): generated reference; `kubejs/exported/food/catalog.json` (not in git)
- Spice of Life config: `defaultconfigs/solapplepie-server.toml` (pack copy), `saves/<world>/serverconfig/solapplepie-server.toml`, client `config/solapplepie-client.toml`
- Placed food for Spice of Life: Creative Common `food/PlacedFoodSol.java`, `mixin/ServerPlayerGameModePlacedFoodMixin.java`; `kubejs/generation_scripts/food/placed_food_slices.json`; scratch probe `tools/food_drinks_probe/food_drinks_probe.js` (`/fdtest sol`)
- Related configs: `config/salt-common.toml`, `config/farmersdelight-common.toml` (vanilla soups get FD effects,
  stack to 16), `config/survivality-common.toml` (`more_snacks`)

## 6. Offline checks

- `python3 tools/food_catalog.py --check`: exit 0 = every food typed, every key resolves, no key in two types, no
  typed item gone. Passes 2026-09-28.
- `node --check kubejs/startup_scripts/_lib/item_dict.js kubejs/data/creativedelight/kubejs/creativedelight/food_type_tags.js`: syntax.
- After a mod update: `/dumpfood`, then the tool without `--check`; it prints every new food and its type.

## 7. In-game test suite

- [ ] **SQ-FO-27 Whale oil cauldron boils:** 4 Blubber on a cauldron over a lit campfire, one by one -> levels 1, 2, 3, the
  fourth refused; oil at level 2 after 480 ticks, level 1 after 960, still 1 later; a Glass Bottle takes nothing at level
  2, one Whale Oil at level 1, leaving an empty cauldron.
- [ ] **SQ-FO-28 Whale oil cauldron, no heat and drops:** a full Blubber cauldron on stone for 3000 ticks does not boil;
  broken it drops the cauldron and 1, 2, 3 Blubber, with oil the cauldron alone; both filled cauldrons need a pickaxe.
- [ ] **SQ-FO-29 One route:** one boiling recipe and the Spout filling make Whale Oil; Blubber is used only by the Knife
  cut and soap; no Cooking Pot, no mixer.
- [ ] **CQ-FO-80 Whale oil looks:** seven cauldrons on campfires (3 Blubber heights, 3 oil heights) each with its model;
  the JEI pages of Whale Oil and Blubber show the cauldron route only.
- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): PASS SQ-PS-03, -04.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-CF-02, SQ-FO-01, -05, -02, -03, -04, SQ-PS-06.
- [ ] **CQ-FO-87 Whale oil boiling look:** fill a cauldron with 3 Blubber on stone, then light a campfire under it
  (or move the heat in). Expected: the floating globs inside the Blubber disappear, bubbles pop on the surface, and after
  24 seconds it shows oil as before; a full cauldron without heat keeps the globs.

Restart the game first (item_dict gained keys), then load WorldC.

Scratch halves (deep scan 2026-11-02): FO-02 to FO-08 type tags SQ-FO-01, -02; FO-09 to FO-13 empty-can recipes SQ-FO-03;
FO-14 to FO-22 cans ran as SQ-OF-00 to -03 (PASS 2026-10-22); FO-23 to FO-27 fried egg and oil SQ-FO-04; FO-28 egg stacks SQ-FO-05.

- [x] **FO-01 dump:** `/dumpfood` -> chat `Dumped 629 foods, 132 food blocks, 21 drinks, 26533 recipes`; four files
  in `kubejs/exported/food/`. PASSED 2026-09-28 19:24.
- [ ] **FO-02 tags load:** after the restart, `logs/kubejs/server.log` has
  `[food types] 842 foods in 31 types, 76 canned sources` and no `[food types]` warning (seen on the 2026-10-02
  scratch server; food_types.json now has 1016 typed keys and 252 canned-source keys, so expect about
  `1016 foods in 31 types, 252 canned sources`).
- [ ] **FO-03 nested tags:** hold Raw Bacon (`farmersdelight:bacon`), `/kubejs hand` -> tags include
  `creativedelight:food_type/raw/meat/sliced`, `.../raw/meat`, `.../raw` and `creativedelight:food_type`.
- [ ] **FO-04 canned source:** hold a Cooked Porkchop, `/kubejs hand` -> `creativedelight:food_type/cooked/meat` and
  `creativedelight:canned_source`. A Carrot also has `canned_source` (its generated raw veggie can, accepted 2026-11-03).
- [ ] **FO-05 new keys:** hold Neapolitan Strawberries (a food whose key is new) -> `creativedelight:food_type/raw/fruit`.
- [ ] **FO-06 JEI:** search `$food_type/meal/feast` -> the 10 feast servings;
  `$food_type/meal` -> 75 items (JEI's tag search matches the tag path, not `creativedelight:`).
- [ ] **FO-07 startup validation:** `logs/kubejs/startup.log` has no new `[item_dict] Missing/invalid` lines for the
  food block (the pre-existing `catfish_slice`, `jei_bucket_*`, `tmted_*`, `rs_*` lines are old).
- [ ] **FO-08 round trip:** `/dumpfood`, then `python3 tools/food_catalog.py --check` exits 0 and
  `kubejs/exported/tags/item_tags.json` lists 842 members under `creativedelight:food_type`.

- [ ] **FO-09 food cans gone:** after `/reload`, JEI shows no crafting recipe for any Canned Goods food can (e.g.
  Canned Steak, Canned Apples, Hot Hot Hotpot); Soda and Reef-Cola still have theirs.
- [ ] **FO-10 stonecutter:** an iron ingot in the stonecutter offers 4 Empty Cans; the crushed can option is gone.
- [ ] **FO-11 crafting:** two iron plates stacked in one column give 12 Empty Cans; two Create iron sheets do too.
- [ ] **FO-12 deployer:** a deployer holding an iron plate over an iron plate on a belt or depot makes 12 Empty Cans.
- [ ] **FO-13 workbench and recycling:** the components blueprint in the Engineer's Workbench makes 32 Empty Cans
  from 4 IE iron plates; an Empty Can in a furnace or blast furnace no longer smelts to an iron ingot.

- [ ] **FO-14 restart and tags:** after deploying the jar and restarting, `logs/kubejs/server.log` has
  `[can servings] 336 cans: 3 x 1, 20 x 2, 52 x 3, 105 x 4, 13 x 5, 29 x 6, 68 x 8, 46 x 10` (scratch server log
  2026-12-16 18:28; was `247 cans` earlier and `39 cans: 3 x 1, 36 x 2` before the generated cans) and no `[can servings]` warning. `/kubejs hand` on a Canned Beef lists
  `creativedelight:cans/servings/3`, `creativedelight:cans/servings` and `creativedelight:cans`.
  Canned Beef holds 3 servings (since 1.0.6, a cooked meat can; `can_servings.json`).
- [ ] **FO-15 tooltip:** a Canned Beef shows `Servings: 3 / 3` under its name; a Soda shows no servings line.
- [ ] **FO-16 first serving:** hold one Canned Beef (survival), eat it. You get the food, the can stays in hand
  with a bar at two thirds width and `Servings: 2 / 3`; no empty can appears.
- [ ] **FO-17 last serving:** eat it twice more. The can is replaced by an empty can, a crushed can or nothing.
  Repeat with 20 or so cans (`/give @s canned_goods:canned_beef 20`): roughly 14 empty, 5 crushed, 1 nothing.
- [ ] **FO-18 stack and open cans first:** hold 5 full Canned Beef and eat once: 4 stay in hand, an opened can
  (2 / 3) goes to the inventory. Eat again from the stack: the opened can drops to 1 / 3 and the hand still has 4.
- [ ] **FO-19 stacking:** full cans stack with new full cans; two opened cans at 2 / 3 stack together; an opened
  can doesn't stack with a full one.
- [ ] **FO-20 effects per serving:** eat a Canned Golden Apples twice: its effects apply both times.
- [ ] **FO-21 config:** set `[canning] emptyCanChance = 0`, `crushedCanChance = 1` in the Configs screen, empty a
  can: always a crushed can. `enabled = false`: no tooltip line, no bar, eating gives an empty can every time
  (Canned Goods behavior). Put both back.
- [ ] **FO-22 crafting:** add the `uncan_beef` example from canning.js's header comment as a real line (or any recipe with `cans`),
  `/reload`. One full Canned Beef in the grid -> cooked beef, and the grid keeps the can at 2 / 3; craft again ->
  cooked beef and the rolled return in the grid. No `[NCH] ... KubeJSCanAction not available` warning in the log.

Cooking oil and fried eggs (3.7), after a restart:
- [ ] **FO-23 fried egg:** JEI uses of Egg show Fried Egg in the smoker (5 s) and campfire (30 s), not the furnace
  (removed 2026-11-16, FO-62); cook one in each. JEI shows no Incubation fried egg recipe.
- [ ] **FO-24 seeds tag:** hold Pumpkin Seeds, `/kubejs hand` -> tags include `rusticdelight:cooking_oil_ingredients`.
- [ ] **FO-25 cooking pot:** 3 cotton seeds + 3 pumpkin seeds in a heated Cooking Pot -> 2 Cooking Oil, one bottle
  per oil. JEI lists one Cooking Pot recipe for Cooking Oil (`cooking_oil_manual_only`).
- [ ] **FO-26 mixer:** a heated basin with 3 pumpkin seeds + 1 glass bottle -> 1 Cooking Oil. JEI lists one mixing
  recipe for Cooking Oil (3 seeds, 1 bottle), no `sliceanddice:` one.
- [ ] **FO-27 other oil copies kept:** JEI still shows the Slice & Dice mixing recipe for Fried Chicken; the log has
  no NCH warning for `cooking_oil`.
- [ ] **FO-28 egg stacks:** `/give @s minecraft:egg 64`, `/give @s quark:egg_parrot_blue 64` and
  `/give @s alexsmobs:emu_egg 64`: each is one full stack. Chickens' eggs picked up merge past 16.
  `logs/kubejs/startup.log` has `[stack_sizes] set N stack sizes` and no `no item_dict key` warning.
- [ ] **FO-29 glistering melon:** (values, no effects, golden type: scratch server PASSED 2026-10-22, SQ-OF-12; eating and brewing: in game) after a restart, hold a Glistering Melon Slice in survival with a full hunger bar and
  eat it: AppleSkin shows 4 hunger / 4.8 saturation (same as a Golden Melon Slice), no effect is applied. It still
  brews Healing in a brewing stand. `logs/kubejs/startup.log` has `[food values] 2 foods copied` and no warning.
- [ ] **FO-30 Flavor page:** after installing the Creative Delight jar and restarting, `logs/latest.log` has
  `[jei] Flavor page: 21 page(s), moved 20 crafting and 284 mixing recipe(s)` and `[jei] hid 285 flavor recipe(s)`
  (counts may differ if Create: The Salt recipes are removed). Press U on Salt: a Flavor tab, with two salt pages
  (crafting table, mechanical mixer) among the flavor pages; the Crafting tab no longer shows the "food + salt" page. R on Cooked Beef: the
  Mixing tab has no cooked beef + salt mix; the Flavor pages show cooked beef -> salted cooked beef.
- [ ] **FO-31 still crafts, off switch:** cooked beef + salt in the grid still gives salted cooked beef, and a basin
  under a mixer still salts it. Add `seasoning` to `[jei] pagesOff` in `config/creativecompat-common.toml`,
  rejoin: no Flavor tab, salting back on the Crafting and Mixing tabs.
- [ ] **FO-32 Spice of Life defaults in a new world** (scratch server PASSED 2026-10-22, SQ-CF-01, with the same
  file through the deploy's `defaultconfigs`; the 2026-10-27 movement speed milestone fix (1.1.05) is SQ-CF-02, not run; left: one single-player world, client): create a new world: its
  `serverconfig/solapplepie-server.toml` has `minFoodsToActivate = 10`, `resetOnDeath = true`, `queueSize = 256`
  (copied from `defaultconfigs/`, added 2026-10-22).
- [ ] **FO-43 Placed pies and cakes count for Spice of Life** (client: needs a real player, fake players are skipped
  on purpose): in survival, hungry, bite a placed Apple Pie, a Chocolate Cake (Create Crafts & Additions'), a
  Strawberry Cake, a Golden Cake and a vanilla candle cake (one bite each); open the food book: Slice of Apple Pie,
  Chocolate Cake Slice (Abnormals Delight's, the one a knife gives), Strawberry Cake Slice and Slice of Cake are
  listed. A knife on a placed pie drops a slice and adds
  nothing until the slice is eaten. A Create deployer biting a cake adds nothing. `logs/latest.log` has no
  `PlacedFoodSol` warning.
- [x] **FO-44 Placed food map loads:** (scratch server PASSED 2026-10-22, SQ-SOL-01: 14 entries, chocolate cake -> Abnormals Delight's slice) after a boot with the Creative Common jar,
  `logs/latest.log` has no `PlacedFoodSol` warning or error and no mixin failure for
  `ServerPlayerGameModePlacedFoodMixin`; every block in `placed_food_slices.json` exists and maps to an edible item
  (`/fdtest sol`).
- [ ] **FO-45 Seasoning crafts:** (load and recipe ids: scratch SQ-SN-00, 01) Popcorn + any Cheese Wedge, Popcorn +
  Onion, Popcorn + Garlic, Popcorn + Garlic + Onion each craft one seasoned popcorn. The tooltip under the name reads
  "Cheese: +2 saturation", "Onion: +2 saturation", "Garlic: +2 saturation" and "Speed (0:10)" (both onion and garlic
  lines on the last; +2 saturation is the placeholder bonus of every flavor, `food-tuning #74`).
  Popcorn + Salt still salts it. JEI: U on Garlic shows two Seasoning pages (garlic, garlic + onion).
- [ ] **FO-46 Combine rules:** Garlic Popcorn + Onion and Onion Popcorn + Garlic both give popcorn that stacks with the
  Garlic + Onion craft's. Garlic Popcorn + Garlic, Cheese Popcorn + Onion, Cheese Popcorn + Garlic and Onion Popcorn +
  Cheese give no result.
- [ ] **FO-47 Bonus on eating** (survival, `/effect clear`, hunger at about 10: `/effect give @s hunger 30 100`, then
  clear): AppleSkin's numbers before and after eating each: onion and cheese popcorn each give 2 more saturation than plain
  popcorn (never above the hunger bar; the placeholder +2, no extra hunger), garlic popcorn gives Speed I for 10 s, garlic + onion popcorn
  both. Plain popcorn gives none of these.
- [ ] **FO-49 AppleSkin:** hover plain popcorn, then onion popcorn: the same hunger bar, saturation 2 points longer (the
  placeholder +2, `food-tuning #74`); cheese popcorn's saturation icon is 2 points longer; hold onion popcorn: HUD overlay
  previews the extra saturation. Eating it
  fills by the amount shown. Plain popcorn unchanged.
- [ ] **FO-48 Stacking:** 2 Garlic + Onion popcorns made in different orders stack in one slot; seasoned and plain
  popcorn don't. `logs/latest.log` has no `Seasonings` error.
- [ ] **FO-50 Powdered sugar item:** (restart; new Creative Common and Creative Delight jars in `mods/`) JEI shows Powdered
  Sugar (white pile) and Powdered Sugar Bucket. JEI uses of Sugar: Crushing and Milling give 1 Powdered Sugar plus a
  second at 50%; the mortar craft takes 3 Sugar for 4 Powdered Sugar. Powdered Sugar shows in a `#forge:sugar` recipe
  (e.g. Frosting: Powdered Sugar + 2 Milk in the grid) and the craft works. Rerun 2026-10-29 (`ingredients #23`).
- [ ] **FO-51 Bucket recipes:** a Vacuum Chamber (evacuating) with a Bucket and 4 Sugar gives a Powdered Sugar Bucket
  (JEI lists it; no 3-sugar recipe). Powdered Sugar Bucket alone in the grid gives 8 Powdered Sugar and the empty Bucket
  stays. Bucket + 8 Powdered Sugar in the grid gives a Powdered Sugar Bucket. JEI uses of the bucket: no Tactical
  Fishing catch. Rerun 2026-10-29.
- [ ] **FO-52 Block:** place the bucket on the ground: a powdered sugar block with the grainy vitrified-sand-pattern sugar texture
  (not the snow-like one), empty bucket in hand; pick-block and WTHIT show the Powdered Sugar Bucket. Note any JEI view
  that still shows snow or powder snow for it (2026-10-29 owner report, source not found). Walk in: you sink
  slowly, no frost overlay or freezing damage after 20 s. With leather boots you stand on top. Fall 10 blocks into it: no
  damage. Right-click it with an empty bucket: the block goes, Powdered Sugar Bucket in hand. Break it by hand: no drop.
- [ ] **FO-58 Batter grains:** (restart; Creative Delight jar in `mods/`) JEI recipes for Batter: Cooking Pot (milk,
  egg, 2 grain) and both heated mixer recipes (Slice & Dice's pot copy, and egg solution + 2 grain + 2 bowls) cycle Wheat
  Flour, Cornmeal and Rice in each grain slot, no Wheat. Cook one with Rice and one with Cornmeal in the pot: 2 Batter
  each. *2026-12-04 scratch server (r1204, SQ-W3D-04): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **FO-53 Sugar seasoning (no foods since 2026-10-26):** Waffle + Sugar gives nothing; the Seasoning JEI tab has no
  Sugar page. Popcorn + Sugar still gives Caramel Popcorn.
- [ ] **FO-54 AppleSkin with salt:** (restart, Creative Common with this change) hover plain popcorn, salted popcorn, onion
  popcorn and salted onion popcorn. Salted shows Salt's extra hunger and saturation; salted onion shows that plus 2
  saturation (the placeholder +2); salted cheese popcorn shows
  salted popcorn's saturation plus 2. Eat each at about 10 hunger: the bars fill by what was shown.
- [ ] **FO-55 Seasoned icons:** (restart; `salt-client.toml` overlay off) popcorn with Cheese, Onion, Garlic each shows
  the salt-shaped sparkle in yellow, tan, pale pink; salted popcorn shows Salt's white one as before; in the hotbar,
  held in hand, dropped on the ground and on the JEI Seasoning page. Plain popcorn has none. Salted cooked beef still
  shows the salt overlay. A food with Ghost Pepper, Ice, Relish, Chorus, Glowing or Ardent Sauce shows Salt's white
  sparkle. F3+T: still shown, no missing-texture squares. (Those six are switched off now, FO-107: only food that already
  carries one shows it.)
- [ ] **FO-57 Void pepper:** Popcorn + Crushed Void Pepper gives popcorn with the line "Void Pepper: +2 nutrition, +0.4
  saturation" and a dark purple sparkle; eating it at about 10 hunger gives 2 more hunger and 0.4 more saturation than
  plain popcorn, same as salted popcorn. Void pepper popcorn + Onion, + Cheese, + Garlic give nothing. Salted void pepper
  popcorn shows both overlays and both bonuses in AppleSkin. Tortilla Chip + Crushed Void Pepper gives nothing.
- [ ] **FO-56 Seasonings by family:** `/kubejs hand` (or JEI tag view) on Popcorn lists `creativeengineering:seasonable/cheese`,
  `/onion`, `/garlic` and `creativedelight:food_family/snack`; Tortilla Chip has the family tag but no seasonable
  tag. Tortilla Chip + Cheese Wedge, Waffle + Onion give nothing; Popcorn + Cheese Wedge works. JEI: the Seasoning tab
  shows one page per seasoning (cheese, onion, garlic) and one for garlic + onion, each with popcorn only.
  Server half PASSED on a scratch server 2026-10-26 (SQ-SNF-01 to -03: tags, recipe ids, `/sntest` grid matches 5/5);
  the JEI tab is the open client half.
- [ ] **FO-59 Seasoning names at game start:** (restart with the new Creative Common jar, no F3+T) Popcorn + Garlic shows
  "Garlic: Speed (0:10)", not `seasoning.creativeengineering.garlic`; Cheese, Onion and Void Pepper lines show their
  names too. `logs/kubejs/client.log` lists `Loaded script creativedelight:kubejs/creativeengineering/seasoning_lang.js`
  (and the other `creativedelight:kubejs/...` client scripts) once, before any F3+T. Placeable food lines (PL-01) show
  without F3+T.
- [ ] **FO-60 Seasoned icons top right:** (client, CQ-FO-60; Creative Delight jar of 2026-11-02 13:19 or later, in `mods/` since 14:01, and the pack's `kubejs/assets`)
  Popcorn + Cheese, + Onion, + Garlic, + Crushed Void Pepper, salted popcorn and salted cooked beef show their sparkle in
  the top-right corner of the item (hotbar, hand, dropped, JEI Seasoning page), nothing left in the top-left corner;
  F3+T keeps it there; no missing-texture squares.
- [ ] **FO-61 Powdered sugar in WTHIT:** (client, CQ-FO-61; fix in the `mods/` Creative Delight jar of 2026-11-02 14:01) place powdered sugar from its bucket and look at it: WTHIT reads
  "Powdered Sugar" with the mod Creative Engineering (or Creative Delight), not "Snow Block" / Minecraft. Real powder
  snow still reads as WTHIT shows it by default (Snow Block unless `override_powder_snow` is off).
- [ ] **FO-62 Eggs without a furnace (3.7, 2026-11-16):** a heated Cooking Pot with cooking oil + 3 eggs -> 3 fried eggs (the
  bottle comes back as Rustic's recipes do); 4 fried eggs -> 4 omelettes. JEI: no furnace recipe makes a fried egg,
  fried turtle egg, omelette, fried dragon egg, shulker omelette or boiled emu egg; the smoker and campfire forms are
  there. No `rusticdelight:fried_egg_from_cooking_oil` (or its Slice & Dice copy). Queue SQ-FO-06, SQ-FO-07.

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **FO-81:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Plain food holds one flavor or salt, Grilled food three with salt. Action: 13 crafts read through a 3x3 grid: flavors and salt on cooked beef that is plain, seasoned, salted or grilled; an old popcorn with two flavors. Expected: ok1 to ok6 give the food with the new flavor or salt; no1 to no7 give "no recipe"; the old popcorn still has onion and garlic.
- [ ] **FO-82:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Cow milk runs out: a bucket and two bottles, the third refused, a bucket again after 65 s; the same for a wooden bucket and a Deployer. Action: one cow milked by hand with a bucket, three bottles and a wooden bucket, then again after 1300 ticks; a mooshroom and a goat with two buckets each; two Deployers with 8 buckets over a cow for 500 ticks. Expected: bucket and two bottles fill, the third bottle and the wooden bucket are refused and stay empty in the hand; after the wait the wooden bucket fills; the mooshroom refuses its second bucket, the goat does not; each Deployer has filled one bucket and its cow holds 500 mB.
- [ ] **FO-83:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Chalky and Cyan Cheese (ids red_mushroom_cheese, warped_cheese): fermented, ripened, cut into 4 wedges, 4 wedges make a wheel. Action: an unripe wheel of each given 300 random ticks, cut four times with a knife; unripe and whole wheels broken; the 2x2 craft; cutting, pouring and fermenting recipes; a Keg with milk, two red mushrooms and sugar beside a campfire. Expected: each ripens to a whole wheel, gives 4 wedges and is gone; broken wheels drop themselves; four wedges craft a wheel; the Keg ends with 1000 mB of Chalky Cheese, one day of fermenting after two days of clock.
- [ ] **FO-84:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) After `/reload` and a server restart: mixed jars, Pickling Jar contents, a placed Grapevine Pot and a milked cow are as before. Action: the four set up, `/reload`, a restart, all read; the mixed jars then broken. Keep this row last: it is the only one that restarts. Expected: three jars with the salt on the apple sauce, 3 diamonds and 2 emeralds, 9 grapes, 500 mB of milk; the broken jars drop once each.
- [ ] **FO-86:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Every food in the game has the hunger, saturation and effects the scripts and the generator give it. Action: `/dumpfood`; `food_values.py --check` and `gen_dish_values.py --check` on that dump. Expected: "0 of N foods differ from the dump" and "would change: nothing".
- [ ] **FO-87:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Raw meat can give Hunger, raw perch and pike not; raw skewers give the stick or blaze rod back; the Cooking Pot makes 2 meat cultures. Action: food properties of 17 raw foods; a bot eats one Raw Beef Skewer, one of two, and a Raw Nether Skewer; Beef Culture, bone meal and Cooking Oil in a Cooking Pot over a campfire; the recipes that make Beef Culture. Expected: Hunger 30 s at 30 % on 8, with Poison 5 s at 10 % on the 3 chicken ones, nothing on the 6 fish ones; stick, 1 skewer and a stick, blaze rod; 2 cultures in the pot's output, 3 in the mixer recipe.
- [ ] **FO-88:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Mango foods and smoothies: Strength III, no Rage Aura; a raw ghost pepper gives Rage Aura for 10 s. Action: `food` of five mango foods, three mango smoothies and the ghost pepper; a bot drinks a Mango Pineapple Smoothie and eats a pepper. Expected: Strength III for 20, 20, 10, 30 and 10 s, smoothies 10, 10 and 20 s, the other effects as before; only the pepper has Rage Aura, 200 ticks.
- [ ] **FO-89:** ([h_brewing_server.qb](todo/build_1_4_0/tests_draft/h_brewing_server.qb)) Dragon Tonic becomes Dragon Brew, Bear Dust is no longer dropped, Canned Powdered Milk takes any milk bucket. Action: `makes`, `uses` and `rdetail`; `/ccswap items` on a chest; 1000 rolls of the grizzly bear's drops. Expected: 3 Dragon Tonics in a chest become 3 Dragon Brews; nothing makes the tonic or the old pot recipe; Ender Substance takes dragon's breath; no Bear Dust in 1000 rolls, fur still there, the item still exists; the can takes the wooden milk bucket.
- [ ] **FO-91:** ([n_step7ef.qb](../tools/scratch_query/batches/r1228b/n_step7ef.qb)) Whale oil cauldron: the boiling state follows the heat below, the step to oil and the time stay (the look is CQ-FO-87).
- [ ] **FO-92:** ([n_step7bcd.qb](../tools/scratch_query/batches/r1228b/n_step7bcd.qb)) Dough blocks: potato, nut and nether sourdough pack and unpack, smoke into a Bread Block; Nut Dough and the Nether Sourdough Loaf.
- [ ] **FO-93:** ([n_step7bcd.qb](../tools/scratch_query/batches/r1228b/n_step7bcd.qb)) Stew by the bucket and bottle from a mooshroom and a moobloom, goat milk without limit, no jar of either; the effect survives; a bucket gives four bowls.
- [ ] **FO-94:** ([n_step7bcd.qb](../tools/scratch_query/batches/r1228b/n_step7bcd.qb)) Cooked fish takes seven more flavors; sugar, cheese and raw fish do not.
- [ ] **CQ-FO-85** ([f_client.qb](todo/build_1_4_0/tests_draft/f_client.qb)): JEI: chopsticks page, the Oven beside the Smoker, the chorus pie's two loops, one Golden Melon Slice, removed foods gone. Action: the three pages; searches for new, merged and removed names. Expected: the pages exist; the searches find the kept item and none of the merged, hidden or removed ones; LOOK: the pages read well.
- [ ] **CQ-FO-86** ([f_client.qb](todo/build_1_4_0/tests_draft/f_client.qb)): JEI: Vintage's cheese wheel, slice, mold and curds are gone; the names Chalky and Cyan Cheese. Action: JEI searches by name and by mod; tooltip names of the wheels and wedges; the two burgers' recipe pages. Expected: text only: no search finds a hidden item, every search finds the item that stays; the four names are new.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **FO-95:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Fermented spider eye feeds 2 and is no poison; Canned Bayberry Juice holds 4 servings, an old can with 7 left opens with 4 at most. Expected: 12 hunger, no effect; Leaf Piercing 10 s; 3 servings left after the first bite of either can. *2026-12-29 scratch server PASSED (r1229).*
- [x] **FO-96:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Cooked cod takes Ghost Pepper, Barbeque, Chorus, Glowing, Blazing and Relish; bread and mulberry jam make Bread with Jam. Expected: the cod carries each flavor; the bread is Bread with Jam. *2026-12-29 scratch server PASSED (r1229).* Since then only Barbeque of these flavors is on (FO-107).
- [x] **FO-97:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) A tamed mantis shrimp takes cooked rice and fried rice and fries both on a furnace. Expected: the rice leaves the hand; one Shrimp Fried Rice in each pen, in its claws or on the ground. *2026-12-29 scratch server PASSED (r1229).*
- [x] **FO-98:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Wooden bucket on a goat by hand: Wooden Goat Milk Bucket; a kid gives nothing. Expected: one Wooden Goat Milk Bucket from the adult; the bucket stays empty at the kid. *2026-12-29 scratch server PASSED (r1229).*
- [x] **FO-99:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Deployer with Wooden Buckets: one bucket filled per use over a goat, none over a kid. Expected: the first holds Wooden Goat Milk Buckets, 2 buckets in all, empty and full together; the second still its 2 empty ones. *2026-12-29 scratch server PASSED (r1229).*

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **FO-106:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) Boot log: 12 seasoning flavors and 2 pairs, no script error. Expected: 12 `[flavor] defined` lines (cheese, onion, garlic, sugar, void pepper, cumin, pepper, chili, honey mustard, buffalo, barbeque, grilled), 2 pairs (onion + garlic, salt + pepper), KubeJS loaded its scripts with 0 errors.
- [ ] **FO-107:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) Six flavors are off: ghost pepper, ice, chorus, glowing, blazing sauce and relish season nothing; their items keep their recipes. Expected: garlic on beef and garlic on popcorn craft, the seven others give no recipe; no flavor recipe has one of the six names; every item still has a recipe.
- [ ] **FO-108:** ([k_client.qb](../tools/scratch_query/batches/r1231/k_client.qb)) Shulker Omelette, its mixture and the Ghost Pepper Popcorn Box are not in JEI; the seasoning items of the six flavors are. Expected: the Garlic Popcorn Box, a Steamed Dragon Egg and the Ghost Pepper Powder are found; the three items are not.
- [ ] **FO-109:** ([k_client.qb](../tools/scratch_query/batches/r1231/k_client.qb)) Mushroom Soup and Suspicious Soup: bottle and bucket carry the new names. Expected: the four names read Mushroom Soup Bottle, Mushroom Soup Bucket, Suspicious Soup Bottle, Suspicious Soup Bucket; nothing is called Mushroom Stew or Suspicious Stew.
- [x] **CQ-FO-106:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Pancake: its name, two tooltip lines, the pot recipe; Rustic's single pancake is gone. Expected: the item is called Pancake, says what covers it and that 8 stack; the pot makes 4 from 3 batter; nothing is called Stackable Pancake. (TODO `merges/baking #1`, `dishes/meals #37`) *2027-01-01 scratch client PASSED (r0101, CQ-FO-106).*
- [x] **CQ-FO-107:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Kettle pages for Creamy Corn Drink and Cloud Latte. Expected: both drinks have a Kettle tab; corn and bottled cloud each have one; Prickly Pear Juice is not in JEI. (TODO `food/drinks #7`) *2027-01-01 scratch client PASSED (r0101, CQ-FO-107).*
- [x] **CQ-FO-108:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) The 18 skewers are skewers; corn dogs are plain handheld food. Expected: n=18 with the Barbecue Stick and the Nether Skewer; the corn dog is handheld and no skewer. (TODO `dishes/meals #13`) *2027-01-01 scratch client PASSED (r0101, CQ-FO-108).*
- [x] **CQ-FO-109:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Fermented Spider Eye: no poison on the tooltip, eaten with no effect. Expected: the Spider Eye line says Poison, the fermented one has none; hunger rises and the effect list is empty. (TODO `ingredients #45`) *2027-01-01 scratch client PASSED (r0101, CQ-FO-109).*
- [ ] **CQ-FO-110:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Pancakes stack and take syrup in the world. Expected: pancakes=3; the other stack gets topping=syrup and keeps its count; LOOK: both stacks. (TODO `merges/baking #1`, `dishes/meals #37`)

## 8. History

- 2026-12-17: popcorn takes salt (`seasoning #38`): the popcorn item is in the saltable tag, so popcorn + salt gives salted popcorn with the salted flavor note, as garlic does (run 1 reading SQ-BS-22: no recipe in either order). Tests SQ-BS-22 (crafting table; PASS 2026-12-17, r1217b: salt dust gives `Salted:1b` in both orders) and CQ-FO-76 (rerun pending) (the can and the note on the stack; its look half is an owner check).
- 2026-11-17: absolute rows gained `dropEffects`, `unlessHas`, `visible`, `requireEffects` and the merging `global.foodValueCopies.absolute`; Creative Brewing's alcoholic drinks became rows (plan_rules_fixes.md V-36, P3c; SQ-RFX-19).
- **2026-11-17** Absolute rows in the food value applier (3.19, plan_rules_fixes.md section 12, V-36); no rows use them yet.

- **2026-11-02** Owner decisions recorded: D1 review and exempt, D2 golden multiplier rule (golden x2, gilded x4) with gilded tier and new recipes (3.16), D5 cans count as their contents, D6 raw meat follows raw chicken (3.17). D3 pinned until most food effects are set, D4 answered (3.18).

- **2026-09-28** First writeup for 1.0.2. `/dumpfood` built and run in WorldC. 31 food types, food_types.json,
  foodtypetags.js, 216 item_dict keys + 32 tag keys, `tools/food_catalog.py` and the generated catalog. Spice of
  Life mechanics read from bytecode; Canned Goods values, crossed ids and code effects read from its jar. Tuning
  system designed (3.5), not built.
- **2026-09-28** canning.js: Canned Goods food-can, can and can-recycling recipes removed; empty cans from the
  stonecutter (4 per ingot), crafting table and deployer (12 per 2 plates) and Engineer's Workbench (32 per 4
  plates). Food canning not built yet. FO-09 to FO-13.
- **2026-09-28** Multi-serving cans (3.6): servings from `can_servings.json` tags, NBT servings with a bar and
  tooltip, open cans eaten first, empty/crushed/nothing roll on the last serving (CEConfig `[canning]`), NCH
  `cans` argument for shaped/shapeless recipes. Creative Common built; the jar isn't in `mods/` yet. FO-14 to FO-22.
- **2026-09-29** Food canning for raw veggie (2 Baked Potato meals, salt), raw fruit (3 meals of 5/3, sugar) and
  raw meat (4 meals of 5/3, bone broth): 36 new `creativeengineering:canned_*` items on the Canned Goods beetroot
  sprite, basic ~80% / additive ~60% of the ingredients a can is worth, grid-capped at 8 / 6. Every canning recipe has an
  explicit id (the auto id only uses the first input, so basic and additive recipes collided).
- **2026-09-29** Fried eggs (3.7): Abnormals Delight's Incubation-conditioned overrides had removed Farmer's
  Delight's furnace, smoker and campfire fried egg; re-added through NCH (NCH `smoking` gained xp and time).
  Cooking oil: pumpkin seeds join cotton seeds; the Slice & Dice mixer copy is replaced by 3 seeds + 1 bottle -> 1
  oil (pot recipe moved to a `_manual_only` id). Vanilla egg -> `#forge:eggs` migration listed as TODO (3.8).
  FO-23 to FO-27.
- **2026-09-29** Egg stack size (3.9): the 10 raw eggs in `#forge:eggs` stack to 64. FO-28.
- **2026-10-02** Refresh for the mods added since 2026-09-28 (Fruits Delight, More Delight, Farmer's Respite, Corn Delight,
  Untitled Duck Mod): `/dumpfood` re-run on a scratch server (856 foods) and added to `/dumpall`. The classifier
  typed 227 new foods; 74 of its picks were moved by hand to match earlier calls: bottled jellies -> `ingredient`
  (like jam bottles), jellos, muffins, tarts, single pies, custard, shaved ice, hawberry candy and sweet toasts ->
  `sweet`, corn dogs, tacos, jelly bread and egg toast -> `handheld`, tortilla and bread slice -> `baked`, baked/dried
  fruit -> `cooked/fruit`, durian flesh and orange slice -> `raw/fruit`, diced potatoes -> `raw/veggie/sliced`,
  tortilla chips -> `cooked/veggie`, raw tortilla -> `ingredient`. Scratch server logs `842 foods in 31 types,
  76 canned sources`. FO-02/06/08 expectations updated.
- **2026-10-11** Ships in pack 1.0.5 (staged, not deployed): the generated per-type cans (`can_types.json`, 113 cans)
  and the egg stack sizes, now from the stack size policy (`stack_sizes.js`; `item_properties.js` is in the 1.0.5
  removals). Single player with the staged files logged 113 generated cans and 1052 stack sizes, no warnings. 3.9,
  FO-28 and the file map updated.
- 2026-10-13: raw cans trimmed (mint, acorn, grapes, mite crust, raw ham/chevon/hoglin/kangaroo/moose/bison/bunfungus
  removed), White Strawberries got `canned_white_strawberry`, `canned_cactus` -> `canned_cactus_flesh` and the item
  Cactus Chunk renamed Cactus Flesh. Per-food can coverage now lives in [can_parity.md](can_parity.md) (`CP-`).
- 2026-10-14: the generated per-type cans and stack sizes (staged for 1.0.5, never deployed) and the 2026-10-13 can
  parity changes ship in pack **1.0.6** (STAGED 2026-10-14, [plan_1.0.6.md](plans_archive/plan_1.0.6.md)).
- 2026-10-19: 4.2 finding 6 fixed: `i.catfish_slice` is the Alex's Delight id, `i.bacon` is raw bacon ([plan_1.0.9.md](plans_archive/plan_1.0.9.md)).
- 2026-10-19: 3.6 numbers updated (247 cans, 1 to 10 servings; canning recipes exist), [cans.md](cans.md) F1.
- 2026-10-20: food audit. Fresh `/dumpfood` (scratch server, every jar in mods/ incl. Brewin -03, Vinery -04): 1030 foods,
  none new to the pack, 5 gone (Brewin's apple jelly, glow berry marmalade and sweet berry jam are no longer food;
  Vinery's King Danis wine and duplicate mead removed by the port). Typed 5: Beer, Vodka, Dread Nog, Miss Lilitus Wine
  (`vinery:lilitu_wine`) -> drink/alcohol (Dread Nog moved by hand from drink), Scarlet Pierogi -> meal (the stale
  `scarlet_pierogies` key dropped). Name scan of every type found no misfiles. `gen_can_types.py` rerun on the new catalog:
  4 cans follow Brewin 4.5.0 values (Kimchi and Pickled Pickles lose their effects, Cheesy Pasta 11 / 0.716 with longer
  Nourishment, Creamy Onion Soup Comfort -> Nourishment). food_catalog.py keeps hand comments in its item_dict block now.
  New potential cans in [can_parity.md](can_parity.md).
- 2026-10-20: `gen_stack_sizes.py` rerun on the fresh food export: `scarlet_pierogies` -> `scarlet_pierogi` (fixes the
  startup `[stack_sizes] no item_dict key` warning), Beer / Vodka / Dread Nog / Miss Lilitus Wine and the two golden
  milk bucket cans added, golden cakes now by dict key.
- 2026-10-21: Glistering Melon Slice edible at Golden Melon Slice values (4 / 1.2, always edible), no effects;
  food_values.js entries can drop effects; added to the `golden` type (3.10). FO-29.
- 2026-10-21: Seasoning JEI page (3.11): Salt's salting craft and Create: The Salt's 65 salting mixes moved off the
  Crafting and Mixing pages onto one Seasoning page; `creativeengineering:shapeless/season/...` crafts join it.
  Creative Common built, jar not installed. FO-30, FO-31.
- 2026-10-22: Spice of Life pack config in `defaultconfigs/` (FO-32, new-world values passed on the scratch server,
  SQ-CF-01). Placed pies and cakes count for Spice of Life (4.2 finding 5, Creative Common `PlacedFoodSol`, jar in
  `mods/`, not run; FO-43 in game, FO-44 / SQ-SOL-01 on a scratch server). Doc audit: Create C&A's chocolate cake
  bite now counts as Abnormals Delight's chocolate slice (the knife's slice after the merge), not Central Kitchen's.
- **2026-10-22** Glistering Melon Slice values (3.10, FO-29: hunger and modifier of the Golden Melon Slice, always
  edible, no effects, golden type) queued as scratch SQ-OF-12 (`tools/older_food_probe.js`); eating it stays in game.
- 2026-10-22 (second bulk run): SQ-SOL-01 and SQ-OF-12 PASS on the scratch server. FO-44 done; FO-29 and FO-43 in game.
- 2026-10-23: Pack seasonings framework (3.12, `food/seasoning #3` mechanism): NBT seasonings with combine rules and a
  bonus on eating; test set cheese / onion / garlic on popcorn. Creative Common 1.1.02 jar installed (also carries the 3.11
  Seasoning page). FO-45 to FO-48; scratch SQ-SN-00, 01 queued.
- 2026-10-26: Seasonings by food family (3.12): `seasonable/<seasoning>` tags from families, then single adds and
  removals; `food_family/<path>` tags from the new `food_families.json`; crafts generated per seasoning and per
  combining pair. Popcorn only for now (cheese, onion, garlic); sugar's waffle craft removed. AppleSkin handler after
  Salt's (FO-54); seasoned icons per seasoning, Salt's overlay drawn by the pack (FO-55, FO-56). Creative Common 1.1.03 and
  Creative Delight rebuilt, not installed.
- 2026-10-26 (later): Void Pepper seasoning (Crushed Void Pepper, Salt's bonus, popcorn only; FO-57). The seasoning
  overlays are generated by `textureswapper/seasoning/make_seasoning.py` (palette_swap, sources in `src/`) instead of the
  hand-picked-shade script, which is removed. Creative Delight rebuilt, not installed.
- 2026-10-24: planned from the scratchpad (4.6): merged pink salt, salt layers placed from inside, seasoning on AppleSkin and per-seasoning icons, honeycomb as sugar, one jam family and merged nut butter. Nothing built.
- 2026-10-29: powdered sugar rebalance (3.13, `dishes/ingredients #23`): 4 sugar a vacuum bucket, bucket <-> 8,
  mortar 3 -> 4, machines 1 -> 1 + 50%; block texture from the moss block; JEI snow report not traced. Batter grains
  (3.15, `#24`). FO-50 to FO-52 rerun, FO-58 new. Not built.
- 2026-10-25: Powdered sugar (3.13, `dishes/ingredients #16`): item, powder-snow-like block and bucket, vacuum
  chamber bucket recipe, `#forge:sugar`, sugar seasoning (sugar or powdered sugar) tested on the waffle. Creative Common
  built, not installed. FO-50 to FO-53.
- 2026-10-25: the `powdered_sugar` item was never registered (missing from `baking_ingredients.js`, so every recipe
  and tag naming it would have failed); added. Textures checked against `make_psugar.py`'s picks (item_cocoa_powder,
  block_soft, bucket_soft): all three installed files match.
- **2026-10-25** Food types for the 233 foods of Hostile, End's, Miner's, Ocean's and Oceanic Delight (2026-10-24
  dump): `food_catalog.py` keyed them, then 93 of its guesses were moved by hand (its default `raw/veggie` took candied
  slime, takoyaki, the brownies and pies; guardian food is fish, as Ocean's Delight has it; cups are soups). Removed or
  merged items moved to `excluded`: Incubation's fried egg, More Delight's diced potatoes, venison (6), chevon (2),
  passion fruit glazed duck, Canned Food, Hot Hot Hotpot (types-and-tuning #10 built, [food_families.md](food_families.md) 4.4).
  `gen_can_types.py` rerun: the 20 configured Vintage and Fungi cans built (`AWAIT_DUMP` emptied); the five new mods are
  held out of the type loops (`UNDECIDED_MODS`) until their cans are decided.
- **2026-11-16** Eggs (`dishes/meals #23`): oil + 3 eggs -> 3 fried eggs and 4 fried eggs -> 4 omelettes in the Cooking Pot; Rustic's oil fried egg and every furnace egg recipe removed (3.7); FO-62, FO-23 rewritten; queue SQ-FO-06, -07 (plan_small_fixes_1116.md). Not run.

## Owner ideas (scratchpad 2026-10-26)

- Spice of Life Food Dictionary: crafted from a book and a carrot (owner, 2026-11-28): `food/types-and-tuning #16`.
