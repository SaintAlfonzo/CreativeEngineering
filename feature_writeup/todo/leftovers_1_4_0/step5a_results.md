<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 5a results: Creative Atmosphere and Raspberry Pie (2026-12-29)

Built with `--offline`, not installed; nothing run in a game.

| Row | State | What |
|---|---|---|
| `gameplay/tnt-and-portal #1` | built | shrapnel `maxNearby` 64 |
| `misc-gameplay #7` | built | void air: rules, gear, HUD, End void damage from Y 0, config, death messages, two loading tips; [void_air.md](../../void_air.md) |
| `tooltips #42` | built | food that gives Intoxication or Tipsy and hunger (today Egg Grog and Dread Nog) shows Brewin's intoxication shanks |
| `ui/tooltips #2`, can line | built, in **Creative Delight** (servings live in its `CanServings`) | shanks of one serving, then "x4" for the servings left; nothing at one serving |
| `food-tuning #91` | built | the Food Dictionary's lists and count leave out `global.removedItems`, the list JEI hiding reads; eaten ones too since L43 ([step5c_results.md](step5c_results.md)) |
| `food-tuning #15` | built | `customOrder`: 1631 foods in JEI's order, written by `tools/gen_food_dict_order.py` |

**Jars to install** (all four changed): `:creativeCommon:` (the damage tag file only: Forge serves the first jar's copy of a
shared path), `:creativeAtmosphere:`, `:creativeDelight:`, `:solRaspberryPie:`. Restart needed.

## Defaults and choices

| Key or choice | Value |
|---|---|
| `[shrapnel] maxNearby` | 64 |
| `[void_air] enabled` | true |
| `[void_air] rules` | Nether above 128: 30 s, 1 every 2 s; Overworld below bottom: 30 s, 1 every 2 s; End all: 45 s, 2 every 3 s |
| `[void_air] endVoidY` | 0 |
| `[foodDictionary] customOrder` | the food section of JEI first, then edible items of other sections (crops, bubbles); no removed or merged items |
| `uneatenSort`, `eatenSort` | unchanged (`MOD_NAME`, `NEWEST_UNLOCK`); the sort button now also offers Custom |
| Create: Gravity's oxygen rule | off in dimensions that have a `[void_air]` line |
| Create gear | helmet and backtank both needed; Create's backtank timer shows |
| First hit | one interval after the air is empty |

`config/creativeatmosphere-common.toml` does not exist in this instance yet: the jar carries `creativeelements-common.toml`
over at its first start, and `[void_air]` then takes its defaults. So `maxNearby` was changed in the elements file.

## Must not break: checked in code, not in a game

| Thing | Check |
|---|---|
| Dragon fight | only `ServerPlayer`s are touched, damage source without attacker |
| Gateways, pearls | no teleport or entity hook; a real dimension change keeps its invulnerability (the flag is lifted only with Forgiving Void's mark) |
| Immersive Portals | dimension and height read from the player each tick, no dimension event needed |
| Air systems | vanilla refill held only where a rule covers the player; Create's water handler untouched; PneumaticCraft's scuba refills the same bar under half |
| Respawn, login | both events set full air (not when joining under water) |
| HUD mods | nothing in the pack replaces `AIR_LEVEL`; ours cancels it for the frame and draws in its place |

## Files

- Creative Atmosphere: `voidair/` (`VoidRules`, `VoidAir`, `VoidAirGear`, `VoidAirSync`, `DimensionFlag`, `client/VoidAirHud`),
  mixins `VoidAirRefillMixin`, `ServerPlayerDimensionMixin`, `CreateGravityOxygenMixin`, `CreateAirDisplayMixin`;
  `AtmosphereConfig`, `CreativeAtmosphere`, `AtmosphereMixinPlugin`, `creativeatmosphere.mixins.json`, `en_us.json`,
  `tips.json`; comments in `EndGravity`, `CreateGravityFallMixin`.
- Creative Common: `data/creativecommon/damage_tags/suffocation.json`.
- Raspberry Pie: `client/AlcoholShanks`, `client/FoodRow`, `compat/PackRemoved`, `mixin/client/CarrotFoodItemsMixin`,
  `AppleSkinTooltipMixin`, `AppleSkinTooltipRendererMixin`, `RpMixinPlugin`, `solraspberrypie.mixins.json`, `build.gradle`.
- Creative Delight: `compat/CanShankRow`, `mixin/appleskin/AppleSkinCanTooltipMixin`, `AppleSkinCanRowMixin`,
  `CDMixinPlugin`, `creativedelight.mixins.json`.
- Configs: `config/creativeelements-common.toml`, `config/solraspberrypie-client.toml`,
  `configs_edited/root_config/creativeatmosphere-common.toml`, `configs_edited/root_config/solraspberrypie-client.toml`.
- Tools: `gen_food_dict_order.py`, `test_void_air.sh`, `void_air_test/`, `test_food_tooltips.sh`, `food_tooltip_test/`;
  `food_dict.py` (`removed_ids` split out of `excluded_ids`, same result).
- Docs: `void_air.md`, its line in `README.md`, prefix `VOID-` in `testing/test_prefix_index.md`.

## Tests

Headless, all passed 2026-12-29: `test_void_air.sh` (328), `test_food_tooltips.sh` (20, mixin targets, shank art, order
`--check`), `test_loading_tips.sh`, `test_can_effects.sh`, `test_rp_ladder.sh`, `test_temperature.sh`, `test_jei_order.sh`;
`check_all.py --fast --changed --code`: 58 run, 0 failed, 4 skipped as slow (frames, publish pack, queue rows, texture tools).

| Id | Setup | Action | Expected | Kind |
|---|---|---|---|---|
| VOID-01 to VOID-13 | in [void_air.md](../../void_air.md) section 5 | | | server and client look |
| shrapnel | 4 TNT side by side | light one | more pieces than before, at most 64 near the blast | server |
| alcohol shanks | Egg Grog, Dread Nog, bread | hover | yellow intoxication shanks on the first two, plain on bread; saturation icons unchanged | client look |
| can row | a full can of 4 servings, one at 2, one at 1 | hover | one serving's shanks, then x4, x2, nothing; saturation beside or under it not overlapped | client look |
| removed foods | new world; then a player who ate one | Food Dictionary, eaten and uneaten pages | no removed food (Kippers), total smaller | client look |
| custom order | same | sort button to Custom (eaten pages); `uneatenSort = "CUSTOM"` | JEI's food order | client look |

## Writeup lines to change

- `tnt_shrapnel.md`: lines 11, 17, 50, 76 and TN-12 (line 123), chain cap 32 -> 64.
- `creative_engineering.md` 7.4 "End oxygen (kept)" and `creative_atmosphere.md` line 42: the oxygen rule is now replaced by void air.
- `food_dictionary.md`: custom order and its generator; removed foods left out.
- `tooltips.md` section 8: can servings, alcohol shanks.
- `loading_tips_list.md`: rerun `python3 tools/loading_tips_md.py` (it also adds the tips of 12 other jars, the file is old).
- `tip_families.csv` has no row for the two new tips.

## Changelog values

| What | New | Old |
|---|---|---|
| TNT shrapnel pieces near a blast | 64 | 32 |
| End air | 45 s, then 1 heart every 3 s; helmet and backtank | about 290 s, then 3 hearts every 3 s; backtank alone |
| Above the Nether roof, below the Overworld | 30 s, then half a heart every 2 s | no rule |
| End void damage | below Y 0 | below Y -64 |
| Cans, alcohol | servings beside the shanks; intoxication shanks | plain shanks |
| Food Dictionary | removed foods gone; Custom sort in JEI order | listed; no Custom sort |

## Not verified

- Nothing ran in a game: mixins applying, the bar's look, real damage and gear drain, both tooltip rows, the dictionary.
- PneumaticCraft, Create: Gravity, Forgiving Void and the HUD mods were read in bytecode only.
- `foods.json` is this morning's dump: foods added after it are missing from `customOrder` (they show last) until a new
  `/dumpfood` and a rerun. `test_food_tooltips.sh` fails when the order is stale.
