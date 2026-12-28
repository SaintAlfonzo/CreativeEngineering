<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Documentation books and the starter kit (2026-12-27)

**Type:** investigation report for `items/starter-kit #1`, ruling B15 of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md). Nothing in the pack was changed.

## Findings

- The kit itself holds no book. [starter_kit.js](../../kubejs/server_scripts/other/starter_kit.js) empties the
  inventory, sets the kit, then gives back whatever other mods put there on join.
- Three books reach a new player that way today, all from two settings that are still on. The last six logged joins say
  "3 stacks given back", which matches.
- Ruling B15 keeps only the Animal Dictionary and the Food Dictionary. The Food Dictionary is not given by anything
  today, so the kit has to add it.
- One book was switched off by hand earlier (Advanced Peripherals). Every other book was never given on join.

## Books given on first join, or switched off

| Book | Given by | State now | For the B15 kit |
|---|---|---|---|
| Animal Dictionary | Alex's Mobs, `giveBookOnStartup = true` in [alexsmobs.toml](../../config/alexsmobs.toml) | given | Kit item; turn the setting off or players get two |
| Diet Log | Raspberry Pie, `giveBooksOnFirstJoin` (default true, a per-world server setting) | given | **Must be removed by hand** (setting off) |
| Liquid Diet Log | the same Raspberry Pie setting | given | **Must be removed by hand** (same setting) |
| Advanced Peripherals manual | `givePlayerBookOnJoin` in [world.toml](../../config/Advancedperipherals/world.toml) | **removed by hand** in 1.0.6 (2026-10-14; was true) | stays off |
| Lexica Botania | `spawnWithLexicon = true` in [botania-common.toml](../../config/botania-common.toml) | not given: Garden of Glass worlds only | nothing to do |
| Food Dictionary | nothing | not given | **Added to the kit** |

The Raspberry Pie setting has no copy in `defaultconfigs/`, so every world takes the default (true). Turning it off
needs a `defaultconfigs/solraspberrypie-server.toml` for new worlds and an edit of the live server's own file. Its
public project page says new players get both logs, so the jar's default should stay as it is.

## Every other documentation book: just not given

| Book | Mod | Craft (shapeless with a book unless said) |
|---|---|---|
| Lexica Botania | Botania | any sapling |
| Engineer's Manual | Immersive Engineering | lever |
| Engineer's Decor manual | Engineer's Decor | shaped, iron nuggets |
| PneumaticCraft manual | PneumaticCraft | steel ingot (pack recipe, replaces the mod's own) |
| Advanced Peripherals manual | Advanced Peripherals | shaped, wired modem |
| SecurityCraft Manual | SecurityCraft | iron bars |
| Little Logistics Guide | Little Logistics | chest, compass |
| Sculk Transporting guide | Sculk Transporting | sculk |
| Via Romana guide | Via Romana | any sign |
| Old Guns compendium | Old Guns | leather, 3 paper, gunpowder (no book) |
| Sebastrn's mods guide | SebastrnLib (Applied Cooking) | red wool |
| Cloud Storage and You | Cloud Storage | balloon bit, cloud |
| Cat Care Guide | Cozy's Improved Cats | string |
| Quest Book | FTB Quests | any stone |
| Cooking for Blockheads I | Cooking for Blockheads | smelt a book (also lists what you can cook) |
| Cooking for Blockheads II | Cooking for Blockheads | shaped, book I, crafting tables, diamonds |
| The Encyclopedia | Yuushya Modelling | five Yuushya items, makes 16 |
| Guide | Applied Energistics 2 | no recipe found |
| [WIP] Primordial Index | Biomancy | no recipe found |
| Citadel Book | Citadel | no recipe found (library item) |

Left out because they are not documentation: Create Central Kitchen's Brewing, Cooking and Miner's Cooking Guides and the
Enchanting Guide (machine filters), Minecraft Comes Alive's books (story and villager books from loot), Ancient Tomes,
XP Tomes, colored books and decorative books.

## Choice for the owner

1. **The two diet logs.** Ruling B15 names only the two dictionaries, so by its wording both logs go. The Diet Log
   is the screen where players pick diet effects, and it is craftable from a book and any food.
   - Recommended: turn both off, as ruled.
   - Alternative: keep the Diet Log as a third kit book.
   - Adds to the build: the kit gets the two dictionaries by dictionary key (`animal_dictionary` exists; the Food
     Dictionary key must be found or added), `giveBookOnStartup = false`, a `defaultconfigs` file for Raspberry Pie
     with the setting off and the same edit on the live server, copies in `configs_edited/`. No jar.

## How it was checked

- All jars in `mods/`, nested jars included, scanned for guide-book data and for login or join handlers that name a
  book: only Alex's Mobs, Advanced Peripherals and Raspberry Pie hand one out.
- Item names and recipe ids from the dumps of 2026-12-27; crafts read from the recipe files in the jars.
- Advancement rewards do not count: the pack drops all advancements at load.

## Not verified

- The identity of the three given-back stacks comes from the code and settings; the log prints only the number.
- A book given later than 10 ticks after joining would not be in that number; no such handler was found in code.
- The live server's current Raspberry Pie setting was not read; the copies in local worlds are all true.
