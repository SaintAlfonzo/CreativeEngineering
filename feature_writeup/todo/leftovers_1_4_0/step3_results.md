<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 3 results: Creative Common and Brewing (2026-12-29)

Built, not installed; nothing run in game. Ruling L21 of [plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md).

| Row | State | Main file |
|---|---|---|
| `potions/potions #7` | built: Water Walker, Lava Walker, Magnet, Experience. No Allure brew | `CommonPotions.java`, `creativebrewing/potions.js` |
| Common keys for steps 4 to 6 | one key added: `i.t_shrimp_rice_fryables` | `_lib/item_dict.js` |

## Brews

| Potion (`creativecommon:`) | Base | Reagent | Base time | Redstone | Glowstone |
|---|---|---|---|---|---|
| `water_walker` | Awkward | lily pad | 3:00 | 8:00 | none |
| `lava_walker` | Water Walker; the long one gives the long one | fermented spider eye | 3:00 | 8:00 | none |
| `magnet` | **Thick** | iron block | 3:00 | 8:00 | 1:30, level II |
| `experience` | Awkward | bottle o' enchanting | 3:00 | 8:00 | 1:30, level II |

- **Times** are those of Common's other modded-effect potions (Fleet-Footed, Climbing, Magic Resistance); the strong form's 1:30 is that
  of Magic Resistance II.
- **Clash found:** Awkward + iron block is already Resistance, so Magnet starts from a Thick Potion (default taken, L21 names no base).
  No other mix in `potions.js` takes these reagents from the same potion, and no brewing class of an installed jar names a
  lily pad, iron block or bottle o' enchanting.
- **Levels, from Vinery's code:** the two walkers never read the level and `[effects] levelCaps` holds them at I: no strong form.
  Magnet pulls from 5 blocks, 6 at II, and twice as hard with a full inventory. Experience gives +50% per orb, +100% at II.
- **Config:** none of the four is in `[effects] removed` or `remap`, nor in JEED's `hidden_effects`.
- **Everything else follows from the registry,** as for Fleet-Footed: splash, lingering, arrows, buckets, both mixers, bottling, JEI.
  All four are registered with Vinery only.
- **Color:** taken from the effect. Vinery gives Water Walker and Lava Walker the same orange-red (`0xCC3300`), so the two bottles
  look alike. Left as is; a blue for Water Walker is one value in Vinery's `WaterWalkerEffect`. For the owner.

## Keys

Steps 4 to 6 were checked against the dicts with `display_names.json`. Only Alex's Mobs' tag of what a mantis shrimp fries had no key
(L5, `dishes/meals #10`; it holds only `#forge:crops/rice`). Already there: the egg items, wooden and goat milk buckets, jam and
fish tags, horse armors, salt lick, rock salt, sharestones, Lightman's items, guide book. No keys: Neapolitan's 7 filled cauldrons
(`jei-coverage #2`); world JEI rows are JSON with plain ids, so none was added.

## Files

- `development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/effect/CommonPotions.java`
- `development/creativeCommon/src/main/resources/assets/creativecommon/lang/en_us.json` (40 names)
- `development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js`
- `development/creativeBrewing/src/main/resources/kubejs_startup/creativebrewing/potions.js`
- `tools/effect_rules_test/potion_mixes_test.js` (new), `tools/test_effect_rules.sh`
- this file

**Jars to install:** Creative Common, Creative Brewing (both built, both needed).

## Checks run

- `tools/test_effect_rules.sh`: pass. Its new part runs `potions.js` with stubs: 88 mixes, no reagent used twice on one potion,
  every Common potion registered and named for all four bottle kinds. With Magnet on Awkward it fails, as it should.
- `node --check`, `dict_lint.py`, `check_all.py --fast --changed --code`: 43 run, 0 failed, 4 skipped as slow.

## Tests

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Brews | dev tools | `cdevtest potion` for each row of the table above, with its reagent, redstone and glowstone | the table; glowstone gives nothing on the two walkers; `strong_water_walker` and `strong_lava_walker` not registered | server |
| Clash | dev tools | `cdevtest potion minecraft:awkward minecraft:iron_block`, then `minecraft:thick` | Resistance; Magnet | server |
| Stand | brewing stands with fuel | Thick + iron block; long Water Walker + fermented spider eye; Magnet + gunpowder | Magnet; long Lava Walker; Splash Magnet | server |
| Times | a bot | drink all ten | 3600, 9600 and 1800 ticks; level II on the two strong ones | server |
| Mixer | Create mixer and basin, 1000 mB Thick `create:potion` | mix with an iron block | 1000 mB Magnet | server |
| Magnet reach | dropped item 5.8 blocks from a player with room | Magnet I, then II | stays; picked up | server |
| Experience | 10-point orbs | touch with none, I, II | 10, 15, 20 points | server |
| Load log | full pack | boot | no `[CE potions] mix skipped` | server |
| Names | four bottle kinds of all ten | tooltips | no raw key; right times | client |
| JEI pages | JEI | uses of the four reagents | the brewing pages of the table | client look |
| Colors | Water Walker and Lava Walker bottles side by side | look | same orange-red: fine or not | client look |

`h_brewing_server.qb` (PO-41) and `h_client.qb` (CQ-PO-42) are the patterns to copy.

## Writeup lines to change

- `effects.md` 210, 213, 214, 218 (Experience, Lava Walker, Magnet, Water Walker): Brew `Y (pack)`, and Arrow.
- `effects.md` F12 (803 to 806): the four have potions since 1.4.0; Allure gets none (L21). Line 899 "limited to the wine" is replaced by L21.
- `effects.md` 635 (2.10, "New potions"): add the four brews. `potions.md` 2.2: add the four rows, with the reason for the Thick base.
- `alcohol/decisions #13` (Vinery effects stay unbrewable): replaced by L21 for these four.

## Changelog

New: Potions of Water Walker (Awkward and a lily pad), Lava Walker (Water Walker and a fermented spider eye), Magnet (Thick and an iron
block) and Experience (Awkward and a bottle o' enchanting); 3 minutes, 8 with redstone; Magnet and Experience II with glowstone, 1:30.
It fits the existing bullet for Fleet-Footed and Climbing.

## Not verified

- Nothing in game: registration, brewing, the mixers, JEI pages, names, colors.
- Brews that mods build at run time from tags were not dumped; the jar scan looked for the three items by name.
- An Experience I orb worth 1 point still gives 1 (rounded down).
