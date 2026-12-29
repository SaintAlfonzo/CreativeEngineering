<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 4a results: Creative Delight, first half (2026-12-29)

Built, not installed; nothing run in game. Rulings: [plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md) L4 to L6 and
[plan_1.4.0_build.md](../../plan_1.4.0_build.md) B161, B162, B166. Left for step 4b: `cans/canning #20`, `storage-and-item-loss #22`.

| Row | State | What |
|---|---|---|
| `farming/crops #46`, `#33` | built | five watering cans have their own art; copper keeps its art |
| `cakes-and-pies #1` | built | the egg returns after every dragon; Artificial Dragon Egg; both eggs cut with a Nether Star; tooltip on both |
| `dishes/ingredients #45` | built | fermented spider eye: 2 hunger, 3.2 saturation, no poison |
| `cans/canning #1` | built | Bayberry can is a drink; no placeholder text left |
| `dishes/jams #3` | built | Mulberry Bread is Bread with Jam |
| `ports/fungiport #2` | built, checked | two names; stems and edge walk like the caps; 7 items got a JEI place |
| `dishes/meals #10` | built | a tamed mantis shrimp also takes cooked and fried rice; JEI note |
| `dishes/meals #37` | checked, no change | coverings, JEI note and tooltip agree with Supplementaries' code |
| `seasoning #45` | built | cooked fish takes every flavor meat takes |
| `crops #73` | **was already built**, no change | adult goats give milk to a wooden bucket |
| `mod-integration #264` | built | Rock Salt Block refills the lick and its empty tray; lick melts no ice; tooltip |

## How it works

- **Dragon egg.** `EnderDragon.tickDeath` calls `EndDragonFight.setDragonKilled` with `previouslyKilled` false for the length of the call
  and restores it after. Vanilla and YUNG's Better End Island (which replaces the method and places its own egg) both read that flag, and
  only one of them runs. No other jar or config drops or places an egg. The egg has one fixed spot, so an unclaimed egg
  stays one egg. Experience of later dragons stays 500.
- **Mantis shrimp.** `EntityMantisShrimp.mobInteract` and `MantisShrimpAIFryRice` are the only readers of
  `#alexsmobs:shrimp_rice_fryables`. It fries one item in about 200 ticks on a furnace (lit or not) or campfire with air above, within 8 blocks.
- **Goats.** `WoodenBucketMilking` (hand) handles cows and goats in the same event, adults only, and cancels it. A Deployer raises the same
  event (`DeployerHandler` -> `ForgeHooks.onInteractEntity`) and stops when it is canceled, so one click fills one bucket. The iron bucket
  has its own handler (`AnimalEvents`) for another item. Goats have no milk limit, unlike cows (B136).
- **Salt Lick.** `SaltLick.refilled` decides for hand and dispenser: Rock Salt or a Rock Salt Block on a worn lick, waxed or not; only the
  block on an empty tray (3 blocks refill it, a new lick costs 4). A dispenser works from all six sides. On a full lick Rock Salt drops as
  before; a Rock Salt Block stays in the dispenser (Quark's block placing fails). The lick left `melting/salt` and `extraRandomTickBlocks`.

## Defaults taken

- **For the owner: Rock Salt (the item) still adds a layer**, as before. Four of them make one block, so the item stays four times cheaper
  than the ruled block refill. B166 does not name it; dropping it is one condition in `SaltLick.refilled`.
- "Refill tray" in B166 is read as: the empty tray takes blocks too. Sneaking places the block against the lick instead.
- `canned_mulberry_bread` becomes `canned_goods:canned_bread`: 18 / 14.4 per serving -> 10 / 12.
- Bread with Jam is also made from bread and a sweet jam jar of the pack (not pepper jam); Fruits Delight's recipe with its jam effect stays.
- Fungi foods outside the type bands keep their values ("review and exempt", food.md 3.5): cleaned cap 4 (1 to 3), truffle 6 (1 to 3),
  truffle slice 0.2 (0.3 to 0.4), Inky Caps Salad 0.75 (0.5 to 0.7), Truffle Ice Cream 7 (1 to 6), Truffle Pasta 15 (10 to 14).
- Pancake quirk left alone (Supplementaries): covering with sweet berries hands back a free glass bottle.

## Files

- Hearth member: `salt/{SaltLick,SaltEvents,SaltLickBlock}.java`, `lang/en_us.json`, five `models/item/*_watering_can.json`, five
  `textures/item/*_watering_can.png`
- Ends member: `ends/KilledBefore.java`, `ends/mixin/{DragonEggEachKillMixin,EndDragonFightFlagMixin}.java`, `ends_delight.ce.mixins.json`
- Fungi member: `lang/en_us.json`
- Creative Delight: `swaps/{cans,cd_namespace,merges_upgrade_aquatic_bread}.json`, `creativedelight/flavors.js`,
  `minecraft/minecraft_foods.js` (new), `fruitsdelight/` and `upgrade_aquatic/` can and compost scripts
- Creative Common: `_lib/food_dict.js`, `_lib/item_dict.js`. Creative Atmosphere: `AtmosphereConfig.java`
- Config: `config/creativeelements-common.toml` (the new jar carries it over), `configs_edited/root_config/creativeatmosphere-common.toml`
- `kubejs/data/creativedelight/kubejs/`: `creativedelight/{canning,food_types}.js`, `upgrade_aquatic/food_types.js`,
  `vintagedelight/jams.js`, `ends_delight/recipes.js`, `alexsmobs/tags.js`
- `kubejs/data/creativeatmosphere/kubejs/tags/{surface_tags,melting_tags}.js`, `kubejs/startup_scripts/jei/order.js`
- `kubejs/assets/creativedelight/kubejs/`: `ends_delight/{names,tooltips}.js`, `alexsmobs/jei_info.js`
- Generators and their output: `tools/{gen_can_types,food_catalog,food_families}.py`, `kubejs/generation_scripts/food/*.json`,
  `feature_writeup/food_families.md`
- Tests: `tools/test_salt_lick.sh`, `tools/salt_lick_test/` (new)
- `feature_writeup/seasoning_effects.md`, `texture_sources/{sources,ledger}.csv`
- `texture_provenance.py --write` also put its recipe text into `gingerdough_block.png`, `nut_dough_block.png` and `tools/player_pack/card.png`
  (approved rows; pixels compared, identical). Commit them with this step.

**Jars to install:** Creative Delight, Creative Common, Creative Atmosphere; then a full restart. `/dumpall` after it: the fermented spider
eye gets its food type and the removed can leaves the dumps.

## Checks run

- Builds of `:creativeCommon`, `:creativeAtmosphere` and `:creativeDelight`: successful.
- `check_all.py --fast --changed --code`: 65 run, 3 skipped as slow, 1 failed (`comment_dates`, a date in a comment of
  `gen_can_types.py`); fixed, that check alone rerun: pass.
- New `test_salt_lick.sh` (17 checks: both items, 1 to 3 layers, waxed or not, tray, wrong items) and `test_cow_milk.sh` (8): pass.
- `--check` of `food_catalog.py`, `food_dict.py`, `gen_can_types.py`, `food_families.py`: up to date. `gen_compost_values.py --check`
  fails on `immersive_weathering/compost_values.js`, as it did before this step.
- `palette_swap.py` with the recorded arguments gives the five picked pictures again, pixel for pixel.

## Tests

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Egg, second kill | End, dragon killed once, egg taken | summon and kill a second dragon | one egg on the exit portal; 500 experience, not 12,000 | server |
| Egg, not taken | egg still on the portal | kill another dragon | still one egg, none dropped as an item | server |
| Egg cutting | cutting board | either egg with a Nether Star | Liquid Dragon Egg and Half Dragon Egg Shell | server |
| Spider eye | player at 10 hunger | eat a fermented spider eye | 12 hunger, no poison | server |
| Bayberry can | Canned Bayberry Juice | drink a serving | 4 servings, Leaf Piercing 10 s | server |
| Old bayberry can | an opened can with 8 servings from before | load, drink | opens with 4 at most, no error | server |
| Mulberry Bread | `/give` the old bread and old can | load the world; craft bread and mulberry jam | Bread with Jam; Canned Bread; Bread with Jam | server |
| Mantis shrimp | tamed shrimp, furnace within 8 blocks, air above | use cooked rice, then fried rice | takes it, gives Shrimp Fried Rice | server |
| Cooked fish | cooked cod and each of Ghost Pepper, Barbeque, Chorus, Glowing, Blazing, Relish | season | each applies | server |
| Goat, hand | adult and kid | wooden bucket on both | one Wooden Goat Milk Bucket; kid gives nothing | server |
| Goat, Deployer | Deployer with 2 wooden buckets facing a goat, then a kid | power it | one bucket filled per use, bucket count unchanged; kid gives nothing | server |
| Lick, block | lick with 1 layer, 3 Rock Salt Blocks | use three times | 2, 3 layers; the third block is placed as a block | server |
| Lick, tray | `salt_lick_tray` | Rock Salt, then a Rock Salt Block | nothing; lick with 1 layer | server |
| Lick, dispenser | six dispensers around licks with 1 layer, both items | power each | one layer, one item spent, from every side | server |
| Lick, full | dispenser with a Rock Salt Block at a full lick | power | block stays in the dispenser | server |
| Lick, ice | ice, packed ice and snow around a lick, no other heat or salt, cold biome | wait 5 minutes | nothing melts | server |
| Walking speed | mushroom stems and edge | walk | same speed as on the caps | server |
| Cans | the six watering cans | look | own art per tier | client look |
| Tooltips | both dragon eggs, Salt Lick | look | "Can be cut with a Nether Star"; "Refill: Rock Salt or a Rock Salt Block adds one layer" | client look |
| JEI | Salt Lick, rice, Shrimp Fried Rice, Bread with Jam, huge mushroom blocks | open | notes and recipes; no Mulberry Bread; blocks among the plants | client look |

HNH-104 (`r1228b/n_step7ef.qb`) is the pattern for the lick rows; it must still pass.

## Writeup lines to change

- `salt.md` 8.1: rows Tray ("Takes no salt back") and Refill, the "Agent defaults" line; line 3 (lick as a melting source).
  `melting.md` 93 and 199: the lick is no source.
- `seasonings.md` 147 to 149: B142 -> B161, every meat flavor.
- `can_parity.md` 15, 425 (soup -> drink, 2.15), 464, 604, 629, 1228 to 1232 ("placeholder"), 1254 (settled, owner 2026-12-26 CK2), 1564,
  1998; and the Mulberry Bread can is gone.
- `fungi_delight.md` 4.0 and 130: stack 16 -> 32, names. `comfort_nourishment.md` 565, 577, 636, 654: "with Mushrooms".
- `creative_delight.md`: Non Hatchable -> Artificial Dragon Egg. `item_merges.md`: the bread merge and the can.

## Changelog

- The dragon egg returns after every Ender Dragon (only the first).
- Non Hatchable Dragon Egg renamed Artificial Dragon Egg; the vanilla egg is cut with a Nether Star too.
- Fermented Spider Eye can be eaten: 2 hunger, 3.2 saturation, no poison.
- Canned Bayberry Soup is Canned Bayberry Juice: 4 servings (8), Leaf Piercing 10 s (7.5 s), new recipe.
- Mulberry Bread is now Bread with Jam: 8 hunger, 8 saturation (9, 7.2); its can is Canned Bread, 10 / 12 per serving (18 / 14.4).
- Tamed mantis shrimps also fry cooked and fried rice.
- Cooked fish takes Ghost Pepper, Barbeque, Chorus, Glowing, Blazing and Relish.
- Salt Lick: refilled with Rock Salt Blocks too, also when empty; no longer melts ice.
- Watering cans: own look per tier.
- Goat milking is no change of this step; check that the wooden bucket bullet names goats.

## Not verified

- Nothing in game. The two dragon mixins are compiled and packed, not applied; the order against YUNG's mixin was read in its bytecode.
- The Deployer on a goat was read in Create's bytecode, not run.
