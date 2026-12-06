# Caves and Chasms integration plan (2026-12-06)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find "" --plan plan_caves_and_chasms.md --open`. Open decisions:
[plan_caves_and_chasms_decisions.md](plan_caves_and_chasms_decisions.md).

## Sources

| Source | State |
|---|---|
| `disabledmods/caverns_and_chasms-1.19.2-1.0.2.jar` | the 1.19.2 jar to enable; Forge, Blueprint dependency |
| `DecompiledMods/caverns_and_chasms-1.21.1-3.0.1.jar` | 1.21.1 NeoForge, same Abnormals license; the feature source for backports (tin, copper tier, packing container, trial token, caviar, soul silver, sanguine tiles) |
| Licensing | Abnormals License: [mooblooms.md](mooblooms.md) 4.0 rules before copying any asset |

Premise check 2026-12-06: the 1.0.2 jar has no tin, no copper tools or armor and no packing container; it does have rats,
silver, necromium and sanguine armor. 3.0.1 has all of these. DecompiledMods/alexscaves-2.0.2.jar (1.20.1, LGPL) is not
part of this plan.

## Architecture

- **Creative Abnormal** (new mod): detects every loaded Abnormals mod and applies the strips and changes that give a
  license-compliant base state. Compliance layer only. Row `creative-abnormal #1`.
- **Content changes go to the owning Creative mod:** food in Creative Delight, generation in Creative Worldgen and Creative
  Caves, brewing in Creative Brewing, gear in Creative Equipment (ids follow the owning jar).
- **Creative Caves** (new submod of Creative Worldgen, nested like Creative Brewing): edits and tweaks C&C, Alex's Mobs, cave
  structure mods and other cave content. Cave food generation (for example cave carrots) is hooked and adjusted here; the
  food items stay in Creative Delight. Row `creative-caves #1`.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "build a single 'creative abnormal' mod ... license compliant" | Creative Abnormal = compliance layer for every Abnormals mod; changes live in the owning Creative mod | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R2 | "caves and chasms, alexs mobs, cave structure mods ... edited in creative caves" | Creative Caves is a submod of Creative Worldgen; food stays in Creative Delight, its generation is hooked by Caves | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R3 | row #1 source | Enable the 1.0.2 jar; backport only the wanted 3.0.1 features | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R4 | row #2 "tin become nickel" | Tin generation and items become nickel. Cassiterite is renamed Niccolite and cylindrite Pentlandite, sets kept (brick, pillar, slab, stairs, wall) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R5 | row #3 "ie silver replaces all the silver in the new silver content" | IE silver replaces C&C silver; soul silver kept (Soul Sand Valley ore, drops silver nuggets, smelts to a silver ingot) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R6 | palette "use cc tin ingot for the nickel palette and cc silver ingot for the silver pallete (ores for ores palette)" | Palette sources: C&C tin ingot -> nickel group, C&C silver ingot -> silver group, ores use their ore palettes. Which groups swap, and when, is pending (D1) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R7 | row #4 "use ap rotten flesh, quark charcoal, only existing azalea" | Architect's Palette rotten flesh block stays, C&C's goes; Quark charcoal block stays; C&C azalea wood merges into Quark's azalea (the green one) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R8 | row #4 schist | Kept as decor and worldgen stone with no function | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R9 | row #4 decorative sets "ask per set, and note how much overlap" | Each set gets its own prompt with overlap against pack content noted (D3) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R10 | row #7 rats | C&C rats kept; any cheese tames and feeds them; cheese lures or breeds them. Cheese steal and cheese drop not chosen | 2026-12-06 | AskUserQuestion 2026-12-06 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `creative-abnormal #1`, `creative-caves #1` | agent | no | not run | none (scaffold, nested build) |
| 2 | `ports/cavesandchasmsport #1` | agent | no | not run | license check per copied asset (mooblooms.md 4.0) |
| 3 | `ports/cavesandchasmsport #2`, `#3` | agent + owner | no | not run | D1 palette groups |
| 4 | `ports/cavesandchasmsport #4`, `#5` | agent | no | not run | D2, D3, D4 |
| 5 | `ports/cavesandchasmsport #6` | agent | no | not run | D5 to D13 |
| 6 | `ports/cavesandchasmsport #7` | agent | no | not run | none |

## Running changes

- 2026-12-06: plan opened from an owner prompt round; rulings R1 to R10 recorded; previews (tin vs nickel, silver vs soul silver, merges, all pack metals) were made in the session scratchpad, not tracked.
