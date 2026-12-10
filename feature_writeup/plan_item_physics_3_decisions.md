<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 3: open decisions

**Type:** decisions file of [plan_item_physics_3.md](plan_item_physics_3.md). Each item is an agent reading, built as
described until the owner answers; delete it when answered; the file stays when empty, with a note saying so.

Q1 to Q3 answered 2026-12-09 (R45 to R47 in [item_physics.md](item_physics.md) 9.6.2).

- **Q4** (`jei-coverage #38`, R42, R46): technical items R46 does not name stay visible in JEI for now: creative-only
  and debug items (creative cells, controllers, upgrades, debug sticks and cards), vanilla admin blocks (command
  blocks, barrier, light, structure block and void, jigsaw), FTB Quests barriers and task screen configurator,
  Immersive Portals command stick, Decorative Blocks blockstate copy item (full split: plan log 2026-12-10). Hide
  them too (creative players then reach them only through the creative tabs or `/give`), or keep them visible? Rec:
  keep visible (they are real items for admins and creative building). Answer:
- **Q5** (`item-physics #15`): the fresh dump (2026-12-10) has 13 items no rule reaches, from mods added after the
  review: Cold Sweat chameleon and hoglin armor, chameleon molt, waterskin (empty and filled), thermometer, and the
  Frostbitten backport sharp icicle. They sink and burn until ruled. Proposals are in `proposal_note` of
  [item_physics_leftovers.csv](item_physics_leftovers.csv): armor and molt organic, waterskins container,
  thermometer machine, icicle ice. Rec: as proposed (put them in `owner_family`, an agent turns them into overrides).
  Answer:
