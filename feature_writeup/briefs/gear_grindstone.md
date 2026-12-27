# gear / grindstone: Better Grindstone evaluation

Written 2026-12-26 for TODO `gear-tuning #6`; investigation only, nothing built. Read from the decompiled
`DecompiledMods/nocube's_better_grindstone_1.0.1_forge_1.19.2.jar` (NoCube's Better Grindstone 1.0.1, All Rights
Reserved: behavior described here, no code copied), the Forge 43.3.9 grindstone code, and the grindstone hooks of the
installed Pollen, Supplementaries, Moonlight and Etched jars. Nothing was run in game.

**Recommendation:** do not add the jar. Build one feature of our own: material repair in the grindstone screen, capped
at 2/3 durability, which strips the item as any grindstone use does. Skip the free sneak-click repair.

## 1. What Better Grindstone does

| # | Feature | Behavior in the code | Difficulty to build ourselves | Verdict |
|---|---|---|---|---|
| F1 | Sneak + right-click repair, swords and axes | Main-hand item with less than 30% durability left gains 10% of max per click, free. It stops at 30% left or more, so it never ends above 40% | Easy: one right-click handler | Skip: free and unlimited, and it keeps enchantments (breaks the fixed rule) |
| F2 | The same for every damageable item | Behind gamerule `grindstoneRepairTools`, off by default. Swords and axes ignore the gamerule | Easy: a config key instead of a gamerule | Skip with F1 |
| F3 | Ignore tag `grindstone_ignore` | **Does nothing.** The jar ships the tag (wooden sword, wooden axe) but no class reads it | Easy: one tag check | Keep the idea for our own version |
| F4 | Crit particles and grindstone sound | On each repair | Trivial | Already played by the grindstone screen (sound) |

Upstream faults, beyond the dead tag: an item with max durability under 10 gains 0 per click but still plays the effects.

## 2. What the grindstone does today

- **Two of the same item:** durability adds up, plus 5% of max, with no cap below full.
- **Stripping:** removes enchantments and resets the anvil repair cost. It **keeps** curses, the custom name and every other
  tag on the item (armor trim, Quark rune color, dye, mod data). The fixed rule ("always removes enchantments and other
  special item characteristics") therefore needs our code even without material repair.
- **Materials:** no repair with a material.
- **Other users of the screen:** Supplementaries (enchanted golden apple and blue bomb), Etched (removes an album cover,
  through a Pollen grindstone recipe).

## 3. Our version: material repair

Tool or armor in one slot, its repair material in the other, the repaired and stripped item in the output.

- **Accepted material:** the item's own anvil repair item, so `global.tuneTools` `repairWith` values apply by themselves.
  Items without one (bow, fishing rod, shears) are not accepted.
- **Amount:** 25% of max per material, the anvil's rate, clamped to 2/3 of max. An empty tool takes 3 materials. Only the
  materials needed are used; an item already at 2/3 or above gives no output.
- **Cost:** no experience levels. The price is the lost enchantments and the cap, so the anvil stays the better repair.
- **Salvage loop:** burning a stick-handled tool at 2/3 or below returns 1 material (`item-physics #12`), less than the
  materials spent getting it there, except where one material alone is enough: nothing is gained there either.

### Build steps and difficulty

| Step | Work | Difficulty |
|---|---|---|
| 1 | Let the material into the calculation. Pollen cancels the result at the start of `GrindstoneMenu.createResult` when a slot holds an item that is not damageable, enchanted or an enchanted book, **before** Forge's `GrindstoneEvent.OnplaceItem` fires. An event handler alone would never run, so this needs a mixin that acts before or inside Pollen's check | Medium: the only risky step; prove it first |
| 2 | Compute the output (material match, 25% steps, 2/3 clamp, ignore tag) | Easy; testable without the game |
| 3 | Take step. Forge empties **both** slots by default, so a stack of 64 ingots would be lost; `GrindstoneEvent.OnTakeItem` must put the unused ones back | Easy, but must not be missed |
| 4 | Strip rule on every grindstone output: enchantments plus a fixed list of tags. **Never wipe all item data:** that would also delete stored contents, fluids and energy on modded items | Easy for the list, medium to audit which tags belong on it |
| 5 | Config (on/off, cap, amount per material), ignore tag, JEI entry, then the tooltip and loading tip (`tooltips #26`) | Easy |

Home: Creative Equipment (it already holds the shield repair mixins). Overall: medium, a small feature with one risky step.

## 4. Decisions for the owner

| # | Question | Recommendation |
|---|---|---|
| D1 | Build material repair as in section 3? | Yes |
| D2 | Free sneak-click repair (F1, F2)? | No |
| D3 | Are curses removed too? Vanilla keeps them, and removing them makes the grindstone a cheap curse remover | Keep curses |
| D4 | Which "special characteristics" go, besides enchantments? | Armor trim, Quark rune color and added attribute modifiers go; custom name, dye and stored contents stay |
| D5 | Does the 2/3 cap also apply to combining two of the same item? | No, keep vanilla (up to full) |
| D6 | Material amount: 25% each, or less? | 25% |

## 5. Tests (drafted, ids given when built)

- Worn iron pickaxe (1 durability left) + 64 iron ingots -> output at 2/3 of max; 61 ingots left in the slot.
- Same pickaxe with Efficiency and a name -> no enchantment on the output, name kept (D4).
- Pickaxe at 2/3 or above + ingot -> no output.
- Pickaxe + gold ingot, bow + string, ignore-tagged tool + its material -> no output.
- Two worn pickaxes; enchanted golden apple; music disc with a cover -> unchanged from today.
- Close the screen with items in it -> everything returned.
