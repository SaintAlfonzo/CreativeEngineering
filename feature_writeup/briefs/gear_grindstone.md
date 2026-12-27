# gear / grindstone: Better Grindstone evaluation

Written 2026-12-26 for TODO `gear-tuning #6`; investigation only, nothing built. Read from the decompiled
`DecompiledMods/nocube's_better_grindstone_1.0.1_forge_1.19.2.jar` (NoCube's Better Grindstone 1.0.1, All Rights
Reserved: behavior described here, no code copied), the Forge 43.3.9 grindstone code, and the grindstone hooks of the
installed Pollen, Supplementaries, Moonlight and Etched jars. Nothing was run in game.

**Plan (owner, 2026-12-26):** do not add the jar. Build our own sneak + right-click repair on the grindstone: free up to
1/3 durability, with a material up to 2/3. Grinding strips enchantments and enchant colors. Rules in section 3; planned
only, no code yet.

## 1. What Better Grindstone does

| # | Feature | Behavior in the code | Difficulty to build ourselves | Verdict |
|---|---|---|---|---|
| F1 | Sneak + right-click repair, swords and axes | Main-hand item with less than 30% durability left gains 10% of max per click, free. It stops at 30% left or more, so it never ends above 40% | Easy: one right-click handler | Build, with our own caps and stripping (R1, R4) |
| F2 | The same for every damageable item | Behind gamerule `grindstoneRepairTools`, off by default. Swords and axes ignore the gamerule | Easy: a config key instead of a gamerule | Build as a gamerule (R3) |
| F3 | Ignore tag `grindstone_ignore` | **Does nothing.** The jar ships the tag (wooden sword, wooden axe) but no class reads it | Easy: one tag check | Build, working |
| F4 | Crit particles and grindstone sound | On each repair | Trivial | Build |

Upstream faults, beyond the dead tag: an item with max durability under 10 gains 0 per click but still plays the effects.

## 2. What the grindstone does today

- **Two of the same item:** durability adds up, plus 5% of max, with no cap below full.
- **Stripping:** removes enchantments and resets the anvil repair cost. It **keeps** curses, the custom name and every other
  tag on the item (armor trim, Quark rune color, dye, mod data). R4 adds the Quark rune color to what is removed.
- **Materials:** no repair with a material.
- **Other users of the screen:** Supplementaries (enchanted golden apple and blue bomb), Etched (removes an album cover,
  through a Pollen grindstone recipe).

## 3. Our version

### Rules (owner, 2026-12-26)

| # | Rule |
|---|---|
| R1 | Sneak + right-click a grindstone with a metal sword or axe in the main hand: free repair, 10% of max per click, up to 1/3 |
| R2 | The same with the item's material in the other hand: each click uses 1 material. Below 1/3 the item jumps to 1/3 and gains the 10% at once (43%); from there 10% per click, up to 2/3 |
| R3 | Metal = a sword or axe whose anvil repair item is an ingot. Every other damageable item (wood, stone, flint and diamond tools, pickaxes, armor, bows) needs a gamerule, for R1 and R2 alike |
| R4 | Grinding removes enchantments and enchant colors (Quark runes). It keeps names, dye and stored contents. Curses stay |
| R5 | Combining two of the same item in the grindstone screen is unchanged |

Worked example, iron sword (250 durability), from 1 left:

| Click | Free | With iron ingots |
|---|---|---|
| 1 | 26 | 108 (43%) |
| 2 | 51 | 133 |
| 3 | 76 | 158 |
| 4 | 83 (cap) | 166 (cap) |

### Defaults filled in (change any of them)

- **The repair click strips too.** An enchanted sword loses its enchantments on the first click that repairs it. A click that
  repairs nothing (already at the cap) changes nothing and uses no material.
- **Free cap:** rounded down to stay just under 1/3. Burning a tool gives nuggets below 1/3 and a whole ingot from 1/3 up
  (`item-physics #12`), so a free repair to exactly 1/3 would make metal from nothing. The 2/3 cap has no such gain.
- **Above 1/3 with the wrong or no material:** nothing happens.
- **Gamerule:** `grindstoneRepairsAll`, off by default. **Ignore tag:** `creativeequipment:grindstone_ignore`, empty; blocks
  the sneak-click repair only.
- **Items without a repair material** (bow, fishing rod, shears): free repair only, with the gamerule on.
- **Armor trims and added attribute modifiers stay**, since R4 does not name them.
- **Anvil repair cost** resets, as the grindstone screen already does.

### Build steps

| Step | Work | Difficulty |
|---|---|---|
| 1 | Pure repair math (current, max, has material -> new durability) with a headless test | Easy |
| 2 | Right-click handler in Creative Equipment `gear/`. It must cancel the click on both sides whenever it repairs: with planks or cobblestone in the other hand, an uncancelled click places the block on the grindstone | Easy |
| 3 | Metal check: the item accepts something from `forge:ingots` as its anvil repair item, so `global.tuneTools` `repairWith` values and new mods work without a list; cache per item, clear on tag reload | Easy |
| 4 | One shared strip function (non-curse enchantments, `quark:RuneAttached`, `quark:RuneColor`, repair cost), used by the click and by a mixin on the grindstone screen's own strip step (`GrindstoneMenu.removeNonCurses`). Never wipe all item data: that deletes stored contents | Easy to medium |
| 5 | Gamerule, ignore tag, sound and particles, lang | Easy |
| 6 | JEI info, tooltip and loading tip (`tooltips #26`) | Easy |

Overall: easy to medium. Repairing by click avoids the grindstone screen, where Pollen cancels the result for any plain
material before Forge's grindstone event fires, and where taking the result empties both slots.

## 4. Decisions

None open; the owner answered D1 to D6 on 2026-12-26 (section 3).

## 5. Tests (drafted, ids given when built)

- [ ] **Free repair:** iron sword with 1 durability left, 5 sneak-clicks -> 26, 51, 76, 83, then no change.
- [ ] **Material repair:** the same sword, iron ingots in the other hand, 5 clicks -> 108, 133, 158, 166, then no change; 4
  ingots used.
- [ ] **Between the caps:** iron axe at 50% -> free click does nothing; with an ingot 60%.
- [ ] **Gamerule off:** diamond sword, stone axe, iron pickaxe, iron helmet, bow -> no repair, no material used.
- [ ] **Gamerule on:** the same items repair; the bow only to the free cap.
- [ ] **Other hand:** wooden sword with planks, gamerule on -> repaired, no plank block placed.
- [ ] **Stripping:** named sword with Sharpness, Curse of Vanishing and a rune color -> name and curse kept, the rest gone, by
  click and in the grindstone screen.
- [ ] **Contents:** a damageable item with stored contents or dye, gamerule on -> contents and dye kept.
- [ ] **Ignore tag:** a tagged sword -> no click repair.
- [ ] **Unchanged:** combining two worn pickaxes; enchanted golden apple; removing an album cover; plain right-click opens the
  screen.
