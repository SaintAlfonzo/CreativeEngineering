<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad batch 2026-12-14: open decisions

**Type:** decisions doc for [plan_scratchpad_1214.md](plan_scratchpad_1214.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D5 to D7, D12 to D14, D16, D18, D23, D30 and D55 moved 2026-12-15 to
[plan_creative_atmosphere_decisions.md](plan_creative_atmosphere_decisions.md) as CA-1 to CA-9, CA-12 and CA-13.

D1 to D60 are answered (rulings in the plan). D63, D64, D66, D68 to D70, D72 to D86, D88 to D90 and D93 to D96 are rulings R70 to R91 (owner, 2026-12-16).

## Pinned by the owner (2026-12-16, "pin for later")

The rows are Pinned and nothing is built for them.

**D61. Supplementaries cannon** (`feature-porting #2`). Its license v1.6 (sections 2.3 and 2.7) forbids ports and AI
rewrites without written permission; private use is allowed. Waits for the owner's cannonball review.
- a) No port: only the beach, shipwreck and island spawns, with Blocky Siege cannonball piles. **rec**
- b) Ask the Supplementaries team for permission.
- Answer: no ruling yet; the cannonballs need the owner's in-game review first (`testing/user_checks.md`); D94 is ruled: no newer Supplementaries features (owner, 2026-12-16).

**D62. Cannonballs and braziers** (`mod-integration #202`).
- a) Blocky Siege brazier becomes the Decorative Blocks brazier; single cannonballs merge into Old Guns' medium iron
  cannonball; the piles stay. **rec**
- b) Braziers only.
- Answer: needs an in-game look (`testing/user_checks.md`); stays open (owner, 2026-12-16).

**D65. Asbestos art** (`new-blocks #2`; [sheet](renders/opening_1216/asbestos_cranberry.png)).
- a) Glow lichen mat, leather and Immersive Engineering hemp fiber in the calcite palette. **rec**
- b) Twigs petrified lichen for the mat, items as in a.
- Answer: partly: mountain leather should be a white "ore" texture in stone only; the owner wants a render of all ore shapes and of white source palettes (limestone, calcite, diorite and others) first (`new-blocks #5`). Stays open (owner, 2026-12-16).

**D67. Philips Ruins swaps** (`structure-contents #3`). Twins matched by name and average color. Tick any:
- Sandstone, red sandstone and soul sand bricks -> Quark's. **rec**
- Sandstone and red sandstone tiles -> vanilla cut sandstone, cut red sandstone. **rec**
- Bone chunk block, cracked bone -> vanilla bone block. **rec**
- Dark brick -> Create cut scorchia bricks. **rec**
- Kept, nothing close: mossy dark brick, obsidian brick set, bone bricks set, sculk bone set, frozen prismarine set,
  frozen sea lantern.
- Answer: not yet: the owner wants all duplicate block sets rendered next to each other first (`structure-contents #5`). Stays open (owner, 2026-12-16).

**D71. Dead coral End biome** (`biomes #29`): no mod with one found (CurseForge unchecked).
- a) Built by us from vanilla dead coral on end stone. **rec**
- b) Report only.
- Answer: check CurseForge first, a big biome mod likely has a dead coral End biome (`biomes #31`). Stays open until found (owner, 2026-12-16).

## Design docs waiting for approval (2026-12-16)

Nothing of these is built before you approve the doc. "Approve <doc>, rec" approves it with every recommended option.

### MCA clothes ([design](design_mca_clothes.md), `mod-integration #210`)

**D87. New skins.** The one addon found on Modrinth is All Rights Reserved and for 1.20 and up.
- a) The agent searches for skins with an open license; you pick from a sheet. **rec**
- b) You name skins or packs; the agent checks the license.
- c) No new skins, only parts and removals.
- Answer: the owner wants a list of mod names that have skins, with licenses (`mod-integration #231`). Stays open (owner, 2026-12-16).

### Investigations of 2026-12-16 (plan M; nothing built)

### Floating islands (`sky-structures #1`)

**D97** is ruled (R95): the climate-family direction (`sky-structures #3`) replaces it. Only biomes of loaded mods matter: Biomes O' Plenty is not loaded (see [the breakdown](sky_islands_breakdown.md)).