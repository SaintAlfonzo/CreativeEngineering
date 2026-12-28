<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Renders: armor trims and the nine-apple blocks (2026-12-27)

**Type:** investigation report for rulings B22 (`merges/materials #4`) and B25 / B72 (`gear/tuning #16`) of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md). Taken on a throwaway client with the installed pack,
Distant Horizons removed. Nothing in the pack was changed. Capture list: [INV.json](../testing/capture_specs/INV.json).

## 1. Armor trims

**Trims do not work on five of the sets the pack lets you trim.** The pattern is never drawn. The whole suit takes the
color of the trim material instead, and all patterns look the same.

| Set | Trim pattern | Ruling B72 |
|---|---|---|
| Immersive Engineering steel (Updated Engineering texture) | not drawn, suit tinted | waited for these renders |
| PneumaticCraft compressed iron (named Steel in game) | not drawn, suit tinted | waited for these renders |
| Copper (Everything Copper) | not drawn, suit tinted | keep |
| Echo | not drawn, suit tinted | keep |
| Felsic | not drawn, suit tinted | keep |
| Iron (reference), rose gold, dragon | drawn as intended | keep |

- [All 16 patterns on Immersive Engineering steel, gold](../renders/investigations_1.4.0/ie_steel_all_trims_front.png)
- [The same steel armor untrimmed](../renders/investigations_1.4.0/ie_steel_untrimmed.png)
- [Three patterns on each other set, next to the untrimmed armor](../renders/investigations_1.4.0/trims_other_sets.png)

**Cause.** Armor Trims asks the armor item for the texture of the trim layer. These five sets always answer with their own
suit texture (`getArmorTexture` in their item classes), so the suit is drawn a second time in the trim color. The vanilla,
rose gold and dragon items have no such method.

**Ruled during the run (owner, 2026-12-27):** "drop trims from both steel armors". The remaining steel shots (backs of the
last four patterns, the eight materials) were skipped after that.

### Choice

1. **Copper, echo and felsic** have the same fault and were ruled "keep" before it was known.
   - (a) Fix it: make the trim layer use the trim texture for every item. One small client mixin in Creative Common.
     Recommended: the patterns are made for this armor shape and work on the other sets.
   - (b) Drop the three sets as well: one line in the tag script. Trims already on such armor keep their tint.
   - With (a) the steel sets could take trims too; they stay dropped as ruled.

## 2. The three nine-apple blocks

[Side by side](../renders/investigations_1.4.0/apple_blocks.png), [inventory icons](../renders/investigations_1.4.0/apple_blocks_icons.png)
(icons from left to right: Apple Bag, Fruits Delight crate, Quark crate).

| | Block | Today |
|---|---|---|
| A | Apple Crate (Quark) | recipes removed by the pack, block still exists |
| B | Apple Crate (Fruits Delight) | 9 apples to a crate and back; same pattern as C |
| C | Apple Bag (Vinery) | 9 apples to a bag, no way back; loot packs apples into it |

### Choice

2. **Preferred apple block for 1.4.0** (no merge now; looked at again with the crate and sack work, B22).
   - Recommended: B. It is the only one that unpacks, and fruit keeps wooden crates under the proposed rule of
     [storage_audit.md](../storage_audit.md).
   - Adds to the build: nothing by the ruling. The pick is recorded for the crate work.

## Not verified

- Seen on armor stands, not on a player. The layer code is the same class for both.
- Compressed iron, copper, echo, felsic, rose gold and dragon were shot with 3 of the 16 patterns, one material each.
- The fix of choice 1 was not built, so how the patterns sit on copper, echo and felsic is not known.
- The apple blocks from below were not captured (the shot came out black).
