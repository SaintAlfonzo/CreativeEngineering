<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Create: Waxed Up: overlap and integration report

Written 2026-12-16 as an investigation; the sprays were built 2026-12-17 (section 10). TODO row `mod-integration #188`, plan
[plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) phase O7. Jar:
`DecompiledMods/create-waxed-up-1.21.1-neoforge-1.0.0.jar` (mod id `waxedup`, Minecraft 1.21.1, NeoForge, Create 6
optional), MIT, author Mr.Mulle, who also wrote Create: Oxidized, the source of our Creative Oxidation. A port to Forge 1.19.2 is needed. Short name: **Waxed Up**. Test prefix `WXU-`.

Scope rule: integration adds no recipe or mechanic that is not in the mod or defined by a pack rule unless the owner
asks by name; upstream bugs are fixed.

## 0. At a glance

| Part | Where | Status |
|---|---|---|
| Inventory: 2 items, 2 fluids, 6 recipes, 1 sound, 3 config values, 11 classes | 1, 3 | read |
| Overlap: waxing is covered by honeycomb; aging a placed block by hand is new | 2 | 6 rows |
| Upstream bugs B1, B2 | 3.4 | found in code |
| Fold-in into Creative Oxidation | 4 | 7 steps |
| Decision | 5 | D20 answered (R80): both sprays |
| Built 2026-12-17 | 10 | sprays, mixing and filling recipes; tests WXU-01 to WXU-07 map to SQ-OXD-29 to -31 |

- License: the jar's mod file says MIT; the jar holds no license text. Code, 2 sprites and 1 sound would be used with a notice, as for Create: Oxidized.
- Dependencies: none beyond NeoForge; Create is optional.
- Pack references: none in scripts. Creative Oxidation dropped upstream's Waxed Up support because the mod was not in
  the pack ([creative_oxidation.md](creative_oxidation.md) section 7).

## 1. Overview

Two spray bottles with 128 uses. **Copper Coating Spray** waxes a copper block; **Oxidiser Spray** ages one by a stage.
Held in the off hand, a spray treats every copper block as it is placed. With Create, both are made as fluids in a
heated mixer and bottled by a spout, and a deployer holding a spray treats copper items on a belt or depot.

| Field | Value |
|---|---|
| Mod id | `waxedup` |
| Items | `copper_coating`, `oxidiser` (durability 128 each) |
| Blocks | none; the fluids have no bucket and cannot be placed |
| Fluids | `copper_coating_mixture`, `oxidiser_mixture` (vanilla water texture, tinted) |
| Effects, potions, loot, entities, worldgen | none |
| Recipes | 6: crafting 2, mixing 2, filling 2 |
| Tags | 2 fluid tags |
| Advancements | none |
| Lang, tooltips | 8 keys, 1 tooltip line per spray |
| Config | crafting recipes with Create installed (false), uses per spray (128, 128) |
| Art and sound | 2 item sprites (16x16), 1 spray sound |

## 2. Overlap

| Thing | Overlaps with | Problem | Proposal |
|---|---|---|---|
| Waxing by hand | Honeycomb on vanilla, Create and staged blocks *overlaps w/ Creative Oxidation* | Same result; a spray gives 128 uses for 3 honeycomb and a slime ball, honeycomb gives 1 each | D20 |
| Aging by hand | Nothing. Creative Oxidation ages by random tick, spout and fan (R2) | None: the only new mechanic for placed blocks | port with D20 |
| Off-hand treatment while placing | Nothing; a waxed or aged item already places as such | Convenience | port with D20 |
| Deployer on placed blocks | Creative Oxidation: deployers already wax and scrape placed blocks with honeycomb and an axe | Same hook, so a spray works there too | comes free |
| Deployer on items | Create's 40 waxing recipes (vanilla copper, shingles, tiles) | None for the staged items. Aging items has spout and fan recipes already | leave out |
| Scraping and soap (R9) | Axe, steel wool, soap | None: Waxed Up only adds wax or a stage, never removes | none |

The sprays use vanilla's wax and aging tables, which do not know our staged Create blocks. Create: Oxidized bridged that
in its own code; our port of that code left it out, so the bridge (two checks in `OxidationEvents`) has to come back.

## 3. New content

### 3.1 Items

| Item | Right-click | Off hand | When used up |
|---|---|---|---|
| Copper Coating Spray | waxes the block, 1 use | waxes copper as it is placed | glass bottle back |
| Oxidiser Spray | ages the block one stage, 1 use; nothing on waxed or fully oxidized | ages copper one stage as it is placed | glass bottle back |

### 3.2 Recipes

| Recipe | Input | Output |
|---|---|---|
| Crafting (off with Create) | 3 honeycomb, slime ball, glass bottle | Copper Coating Spray |
| Crafting (off with Create) | 3 spider eyes, copper ingot, glass bottle | Oxidiser Spray |
| Mixing, heated | the same without the bottle | 250 mB of the mixture |
| Filling | glass bottle, 250 mB | the spray |

A glass bottle used on a tank holding 250 mB of a mixture also fills it.

### 3.3 Balance

Waxing gets about 43 times cheaper in honeycomb (128 uses for 3). The oxidizer ages 128 blocks by a stage for 3 spider
eyes and a copper ingot; a spout needs 250 mB of water per item and stage, a fan only time.

### 3.4 Upstream bugs

- **B1.** A spray used up by a deployer on a belt or depot vanishes without its bottle: Create damages the stack itself
  and never reaches the code that returns the bottle.
- **B2.** On a belt or depot the spray looks at the item's default state only, so staged Creative Oxidation items would
  lose or ignore their stage. Moot if item treatment is left out.

## 4. Fold-in, in build order

Home: Creative Oxidation, a Creative Engineering member. No jar is added.

1. Dumps: run `/dumpall` after the items exist (current name dump: 2026-10-20).
2. Items `creativeoxidation:copper_coating` and `creativeoxidation:oxidizer` (own namespace, American spelling), names
   "Copper Coating Spray" and "Oxidizer Spray", keys in `item_dict.js`.
3. `OxidationEvents`: both sprays on right-click and on placing, for staged blocks and, through vanilla's tables, for
   vanilla, Create and Everything Copper blocks. On 1.19.2 a door half that becomes another block can break the other half: set both.
4. Recipes: upstream's two crafting recipes through `NCH`. The fluids, the two mixing and two filling recipes and the
   bottle-on-tank click are left out (two fluids that only fill one bottle each).
5. Config: uses per spray, in the one section R51 makes. JEI world rows gain the sprays beside honeycomb; WTHIT needs nothing.
6. Art: 2 sprites and 1 sound as exact copies with `sources.csv` rows and the MIT notice. Tooltips by
   [tooltips.md](tooltips.md).
7. Changelog bullet under Copper and Iron Aging; tests move to [creative_oxidation.md](creative_oxidation.md).

None (no such content): mob loot, potions, effects, food, cans, crops, seasons, worldgen, trades, merges.
Order: 2 before 3 and 4; 1 last.

**Format changes.** NeoForge events to Forge ones; data components and `EquipmentSlot` damage call to the 1.19.2
`hurtAndBreak` with a break callback; `DeferredHolder` to `RegistryObject`; recipe folder and result format.

## 5. Decisions for the owner

Options and answer: [plan_creative_oxidation_decisions.md](old_plans_need_execute/plan_creative_oxidation_decisions.md), heading O7.

| # | Question | Recommendation | Default if not answered |
|---|---|---|---|
| D20 | Add the sprays to Creative Oxidation | both sprays, no fluids | not added |

## 6. File map (planned)

`development/creativeEngineering/members/creativeoxidation/`: one item class, edits to `OxidationEvents` and
`OxidationConfig`, 2 sprites, 1 sound; the recipes beside
`kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js`.

## 7. Offline checks (once built)

`tools/test_creative_oxidation.sh` with new cases: each spray on each stage, waxed and not; uses counted; bottle returned.

## 8. In-game test suite (drafted)

- [x] **WXU-01 Coating:** Copper Coating Spray on a weathered Fluid Tank, a vanilla Cut Copper block and a Copper Shingles block -> each is waxed at its stage, 1 use each.
- [x] **WXU-02 Oxidizer:** Oxidizer Spray on clean Copper Casing 4 times -> exposed, weathered, oxidized, then nothing and no use spent.
- [x] **WXU-03 Waxed block:** Oxidizer Spray on a waxed block -> nothing happens.
- [x] **WXU-04 Off hand:** place 5 Fluid Pipes with the coating in the off hand -> all waxed, 5 uses spent.
- [x] **WXU-05 Doors:** each spray on one half of a Create copper door and of an Everything Copper door -> both halves change, nothing breaks.
- [x] **WXU-06 Used up:** spend the last use by hand and with a deployer -> a glass bottle remains both times.
- [x] **WXU-07 Deployer:** a deployer holding the oxidizer in front of Copper Casing -> one stage per use.

## 10. Built 2026-12-17 (`mod-integration #226`, R80, D29, D40)

Both sprays are in Creative Oxidation ([creative_oxidation.md](creative_oxidation.md) 2.1): 128 uses each, glass bottle back at the last
use, off hand while placing, both door halves, all copper by id, never iron; upstream's bugs B1 (a deployer lost the bottle) and B2
(staged items ignored) are fixed. The two fluids have no bucket or block; two heated mixing and two filling recipes make the sprays; no
crafting recipe. Art: exact copies of upstream's two sprites and the spray sound, rows in `sources.csv`. Tests: SQ-OXD-29 (by hand),
SQ-OXD-30 (off hand, doors, deployer), SQ-OXD-31 (recipes), CQ-OXD-59 (look); they cover WXU-01 to WXU-07, SQ-OXD-29, -30, -31 PASS (r1219b to r1219d); CQ-OXD-59 is an owner look that reads right.

### Owner looks on client captures (2026-12-28)

- CQ-OXD-59 (Oxidizer Spray picture, name, tooltip) passed.

## 9. History

- 2026-12-16: investigation written, nothing built (`mod-integration #188`).
- 2026-12-17: sprays built (section 10).
