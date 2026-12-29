# gear / grindstone: Better Grindstone evaluation

Written 2026-12-26 for TODO `gear-tuning #6`; investigation only when written (built since, see below). Read from the decompiled
`DecompiledMods/nocube's_better_grindstone_1.0.1_forge_1.19.2.jar` (NoCube's Better Grindstone 1.0.1, All Rights
Reserved: behavior described here, no code copied), the Forge 43.3.9 grindstone code, and the grindstone hooks of the
installed Pollen, Supplementaries, Moonlight and Etched jars. Nothing was run in game.

**Plan (owner, 2026-12-26):** do not add the jar. Build our own sneak + right-click repair on the grindstone: free up to
1/3 durability, with a material up to 2/3. Enchanted items are refused until ground clean in the grindstone screen.
Rules in section 3.

**Status (2026-12-28):** built in 1.4.0 step 6 part 3a (Creative Equipment `gear/GrindstoneRepair`, renaming in
`gear/GrindstoneRename`), [step6_3a_results.md](../todo/build_1_4_0/step6_3a_results.md); not tested in game. The code
wins where section 3 differs.

## 1. What Better Grindstone does

| # | Feature | Behavior in the code | Difficulty to build ourselves | Verdict |
|---|---|---|---|---|
| F1 | Sneak + right-click repair, swords and axes | Main-hand item with less than 30% durability left gains 10% of max per click, free. It stops at 30% left or more, so it never ends above 40% | Easy: one right-click handler | Build, with our own caps (R1), enchanted items refused (R6) |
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

### Details (owner, 2026-12-26)

| # | Rule |
|---|---|
| R6 | The sneak-click refuses an item with a non-curse enchantment and shows a hotbar message: "Grind off enchantments first". No durability, material or enchantment changes. An item with only curses is repaired and keeps them |
| R7 | The free cap stays just under 1/3: burning a tool gives nuggets below 1/3 and a whole ingot from 1/3 up (`item-physics #12`), so exactly 1/3 would make metal from nothing |
| R8 | Gamerule `grindstoneRepairsAll`, off by default |
| R9 | Items without a repair material (bow, fishing rod, shears): free repair only, with the gamerule on |
| R10 | Nothing beyond enchantments and rune colors is removed: armor trims and added attribute modifiers stay |
| R11 | Item tag `creativeequipment:grindstone_ignore`, empty; blocks the sneak-click only, not the grindstone screen |
| R12 | A repair click resets the anvil repair cost, as the grindstone screen does |
| R13 | Create deployers can do the free repair (owner, 2026-12-26, replaces "players only"): a deployer that uses a tool on a grindstone repairs it 10% per use up to the free cap, no sneaking needed, under the same gamerule (off: metal swords and axes only). Never the material repair. Other machines are ignored |

Follows from these, not asked: the message shows only when the click would otherwise repair (right item, under its cap); a
repair click removes a rune color left on an unenchanted item (R4); a click at the cap changes nothing and uses no material.

### Build steps

| Step | Work | Difficulty |
|---|---|---|
| 1 | Pure repair math (current, max, has material -> new durability) with a headless test | Easy |
| 2 | Right-click handler in Creative Equipment `gear/`. It must cancel the click on both sides whenever it repairs or refuses: with planks or cobblestone in the other hand, an uncancelled click places the block on the grindstone | Easy |
| 3 | Metal check: the item accepts something from `forge:ingots` as its anvil repair item, so `global.tuneTools` `repairWith` values and new mods work without a list; cache per item, clear on tag reload | Easy |
| 4 | Remove `quark:RuneAttached` and `quark:RuneColor`, in the click and in a mixin on the grindstone screen's own strip step (`GrindstoneMenu.removeNonCurses`), which already handles enchantments. The click also resets the repair cost. Never wipe all item data: that deletes stored contents | Easy to medium |
| 5 | Gamerule, ignore tag, enchantment check with its hotbar message, deployer and other fake player check, sound and particles, lang | Easy |
| 6 | JEI info; tooltip and loading tips (`tooltips #26`), both with the deployer use. Later: a Ponder scene (`ponder #3`) | Easy |

Overall: easy to medium. Repairing by click avoids the grindstone screen, where Pollen cancels the result for any plain
material before Forge's grindstone event fires, and where taking the result empties both slots.

Deployer (read from Create 0.5.1.i): in use mode it fires the same right-click event but never sneaks, so the handler skips the
sneak check for it. It ignores a plain cancel and reads the event's block and item results, so both must be denied. An
enchanted tool is refused without a message, since there is no player to show it to.

## 4. Decisions

None open; the owner answered D1 to D6 and the details on 2026-12-26 (section 3, R1 to R13).

## 5. Tests (drafted, ids given when built)

- [ ] **Free repair:** iron sword with 1 durability left, 5 sneak-clicks -> 26, 51, 76, 83, then no change.
- [ ] **Material repair:** the same sword, iron ingots in the other hand, 5 clicks -> 108, 133, 158, 166, then no change; 4
  ingots used.
- [ ] **Between the caps:** iron axe at 50% -> free click does nothing; with an ingot 60%.
- [ ] **Gamerule off:** diamond sword, stone axe, iron pickaxe, iron helmet, bow -> no repair, no material used.
- [ ] **Gamerule on:** the same items repair; the bow only to the free cap.
- [ ] **Other hand:** wooden sword with planks, gamerule on -> repaired, no plank block placed.
- [ ] **Enchanted refused:** worn sword with Sharpness, ingot in the other hand -> hotbar message, sword and ingot unchanged.
- [ ] **Curse only:** worn sword with only Curse of Vanishing -> repaired, curse kept.
- [ ] **Screen strips:** named, trimmed armor with Protection, a curse and a rune color, in the grindstone screen -> name, trim
  and curse kept; Protection and rune color gone.
- [ ] **Anvil cost:** worn sword with a raised anvil cost, one repair click -> cost back to the start.
- [ ] **Deployer, free repair:** deployer in use mode with a worn iron sword, facing a grindstone, gamerule off -> repaired 10% per
  use, stops at 83 of 250.
- [ ] **Deployer, gamerule:** the same with an iron pickaxe -> no repair with the gamerule off, repaired to the free cap with it on.
- [ ] **Deployer, limits:** enchanted sword -> unchanged; punch mode -> no repair; never above the free cap.
- [ ] **Contents:** a damageable item with stored contents or dye, gamerule on -> contents and dye kept.
- [ ] **Ignore tag:** a tagged sword -> no click repair.
- [ ] **Unchanged:** combining two worn pickaxes; enchanted golden apple; removing an album cover; plain right-click opens the
  screen.
