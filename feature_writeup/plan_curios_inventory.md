<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Curios and inventory screens plan (2026-12-14)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_curios_inventory.md --open`. Open decisions:
[plan_curios_inventory_decisions.md](plan_curios_inventory_decisions.md) (none open).

Scope: the Curios and inventory screen work of [plan_1.3.1.md](plan_1.3.1.md) step 3 (rows `creative-compat-publish #36`
to `#47`, `#50`, `#51`, moved here), plus the Curios slot and inventory rows the owner added on 2026-12-14 (list under
Order). Build prompt for the agent: [curios_inventory_build_prompt.md](briefs/curios_inventory_build_prompt.md).
Causes and fix steps for `#36` to `#47`: [plan131_creative_compat.md](briefs/plan131_creative_compat.md) (E18 to E28 and E29
for the Attributes screen). How the slots and the screen work today: [curios_slots.md](curios_slots.md).

**Out of this plan (own sessions or other plans):** a cosmetic slot for every Curios slot (`creative-compat-publish #56`),
Curios render layers (`#60`), backpacks in the Curios back slot (`#59`, `gameplay/misc #24`), the MCA villager inventory
(`mob-and-block-tweaks #11`), the Sophisticated Backpacks version port (`mod-integration #176`, `mod-updates #4`), Terraria
accessories (`largecontent/mod-additions #32`), central slot registration (`mod-integration #136`), cosmetic items kept
on death (`#57`), cosmetic armor beside the armor slots (`interface #23`, owner: leave out). Not inventory UI and staying
in [plan_1.3.1.md](plan_1.3.1.md): corpse attacks (`#48`), Nether fog (`#49`). The Wayward Lantern charm stays in
[plan_pet_overhaul.md](plan_pet_overhaul.md) (`mod-integration #134`).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | CMP-D1 to CMP-D9 and CS-167 of the publish rows | As recorded in [plan_1.3.1.md](plan_1.3.1.md) section 0.1 and the rows' logs: shift-click armor fills cosmetic slots (`#43`); all five MCA rings (`#41`); Lightman's Currency buttons removed from both inventories, Team Manager kept reachable (`#45`, `#51`); the agent drafts attribute descriptions and the owner reviews them (`#47`); all elytra fit the back slot and stay on reload (`#38`) | 2026-12-05, 2026-12-11 | plan_1.3.1.md, orchestration_2026-12-11_answers.md |
| R2 | "Compass slot + HUD, Spyglass slot, Belts add charm slots, Eyes and mouth slots" | All four are built here (`#52`, `#53`, `#54`, `#58`) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R3 | "include quiver behavior, slot added by belt, quiver can be on quiver/belt/back slot in that order. spyglass can be worn on spyglass/belt slots in that order" | The quiver already works so (`temperature #101`, [curios_slots.md](curios_slots.md) section 2); the spyglass copies it: a spyglass slot a belt opens, a spyglass shift-clicked goes to the spyglass slot first, then the belt slot | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R4 | "keep open as a belt search in other mods, use saches for now as +2" | Botania sashes add 2 charm slots each, and open the quiver and spyglass slots; a basic belt from another mod is the search row `creative-compat-publish #63` (low priority) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R5 | "whole compass + distance to the left of 1 slot in hotbar" and "slot and hud, on by default" | The HUD draws the whole compass item and the distance, one slot left of the hotbar, one more slot left while the offhand box shows; a compass fits the slot (normal, recovery, soul, explorer's, nature's); the toggle covers slot and HUD together and is on by default (replaces the row's "off by default") | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R6 | "Eyes (Recommended)" for the face split | Eyes holds every mask and the Create goggles; Mouth holds the Cob Pipe, smoking pipe and chalk stick; a mask and a pipe can be worn together | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R7 | "Cosmetics on armor slots" and "No (Recommended)" | Cosmetic Curios items fit the cosmetic armor slots and armor stands, never the real armor slots (`#55`, `gameplay/misc #14`) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R8 | "Backpack arrow buttons" | Included (`storage-and-item-loss #19`), after a check that the Sophisticated Backpacks jar can be extended by mixin | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R9 | "Effect list in two rows" then "2 columns of icons, the permanant to the right of the existing vanilla location" | Already built as `interface #24`; `raspberry-pie-publish #52` needs no new code, only the in-game check | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R10 | "Approved design (Recommended)" for the Curios panel | The Curios panel is drawn in code to the 2026-12-05 design (18 px column pitch, 2 px dividers, 3 px wood margin, Engineer's wood): [preview](creative_compat_gui/curios_columns_preview.png). This fixes the misaligned icons (`interface #40`) and finishes `creative-compat-publish #44` | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R11 | "Return to inventory (Rec)" | `interface #39` removes the cosmetic head slot; a hat in it goes to the inventory (dropped when full) on next login | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R12 | "Leave out (Recommended)" for `interface #23` | Cosmetic armor stays on its own screen; the toggle buttons of `#46` are the way between the two | 2026-12-14 | AskUserQuestion 2026-12-14 |

## Order

One code session at a time (Equipment and Compat share Curios hooks). Jar and tests per step; the order is an agent default.

| Step | Rows | Jar | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|---|
| 1 Config and tags | `creative-compat-publish #37` (Simple Hats `keepHatOnDeath` false, with the `configs_edited` copy), `#41` (five MCA rings in `curios:ring`) | pack config, Creative Compat tags, Creative Common item keys | agent | yes, installed 2026-12-14 | not run | none |
| 2 Slots | `#58` (Eyes, Mouth), `#52` (compass slot), `#53` (spyglass slot), `#54` (sash +2 charm), `#40` (slot names, glove drawn), `#50` (slot dump command and audit), `interface #39` | `:creativeEquipment:`, dump command in `:creativeDevtools:` | agent | yes, installed 2026-12-14 | not run | none |
| 3 Panel | `interface #40`, `creative-compat-publish #44` (Curios sheet and the Attributes panel); `#42` closes with `interface #35` | `:creativeEquipment:`, pack art | agent, owner look-check | yes, installed 2026-12-14 | look-check shots 2026-12-15 | none |
| 4 Compass HUD | `#52` (HUD part) | `:creativeEquipment:` client | agent, owner look-check | yes, installed 2026-12-14 | look-check shots 2026-12-15 | none |
| 5 Item loss | `#38`, `#39` (elytra), `#36` (corpse layout) | `:creativeCompat:` | agent | yes, installed 2026-12-15 | not run | none |
| 6 Screen buttons | `#45` with `#51`, `#46`, `#43`, `#47` (descriptions drafted for the owner to review) | `:creativeCompat:` | agent | yes, installed 2026-12-15 | not run | none |
| 7 Cosmetic fit | `#55`, `gameplay/misc #14` | `:creativeCompat:` | agent | yes, installed 2026-12-15 | not run | none |
| 8 Backpack arrows | `storage-and-item-loss #19` | `:creativeCompat:` | agent | yes, installed 2026-12-15 | not run | none |
| 9 Docs | writeups ([curios_slots.md](curios_slots.md), [creative_compat.md](creative_compat.md)), test lists, [user_checks.md](testing/user_checks.md), changelog bullet, `check_all.py --docs` | docs | doc-pass | yes, 2026-12-15 | - | none |
| - | In-game checks only: `interface #35` (CSW-109), `interface #24`, `temperature #101` quiver (CSW-108), `raspberry-pie-publish #52` | game | owner asks | - | - | - |
| - | Search for a basic belt in other mods | `creative-compat-publish #63` | agent | no | not run | none |

Steps 5 and 6 may run before 2 to 4 if the Equipment code is busy; 1 first either way.

## Running changes

- 2026-12-14: plan made from the 1.3.1 Creative Compat rows and the owner's new Curios rows; rulings R2 to R12 from the
  owner's answers (AskUserQuestion); rows moved here. Nothing built.
- 2026-12-14: steps 1 and 2 built and installed (Common, Equipment, Compat, Delight, Devtools). The quiver classes became
  `PackSlotRules` and `PackSlots`, which hold every pack slot's rules (`tools/test_pack_slots.sh`). Agent defaults: the
  dump command is in Creative Devtools, where the other dump commands are; Mouth, spyglass and compass show a darkened
  item icon when empty (no mod has slot art for them), Eyes shows Advanced Peripherals' glasses slot icon; Quark's soul
  compass fits the slot but its module is off in the pack.
- 2026-12-15: steps 3 to 9 built, installed and documented; the rows are on Testing. Tests: CS-01 to CS-22
  ([curios_slots.md](curios_slots.md) 7), CMP-56 to CMP-66 ([creative_compat.md](creative_compat.md) 4). Look-check captures CS-11 to CS-14:
  `testing/capture_specs/CUR.json` (run with `--xmx 6G`; the default heap runs out of memory while the world loads).
- 2026-12-15: agent defaults. Alt+T opens Lightman's Currency's Team Manager, since the removed button was the only way in. The
  brief's E21 named `getCurioElytra` as render-only; flight uses it too, so the mixin hooks `tryFindElytra`. Cosmetic fit leaves out
  backpacks, rings, charms and the breathing reed (they do something when worn). The backpack arrows use vanilla's recipe
  book arrows.
