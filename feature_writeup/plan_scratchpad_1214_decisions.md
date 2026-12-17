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

**D91. Shipping containers** (`mod-integration #201`, [report](briefs/item_vault_containers.md)). Two Create addons have a
shipping container that works like the item vault; neither has it for 1.19.2. The textures fit the vault without editing.
- a) New blocks: an undyed container and 16 colors, made from a vault. The item vault keeps its look. **rec**
- b) Only new textures: every item vault, also placed ones, looks like a container.
- c) Skip.
- Answer: the owner wants the two addons listed by name (`mod-integration #232`); stays open until D92 is checked (owner, 2026-12-16).

**D92. Which container look** (only with D91 a or b). Pictures: [all looks](renders/item_vault_containers/looks.png).
- a) Vibrant Vaults "Shipping Container", with door bars (row A). MIT. **rec**
- b) Vibrant Vaults "Basic Shipping Container", plain doors (row B). MIT.
- c) Create Deco 2 (row C). Its license differs by place: CC0, MIT and All Rights Reserved; the author would be asked first.
- Answer: the owner asks whether the installed Create Deco already has shipping containers; if not, use the Vibrant Vaults jar in the decompiled mods (`mod-integration #233`). Stays open (owner, 2026-12-16).

### Floating islands (`sky-structures #1`)

**D97. Biomes without an island of their own.** Built: 74 of 191 surface biomes get the island with their own tree, the
other 117 the plain grass one, as you asked. [The table](sky_islands_by_biome.csv) lists each with the reason and, in the
column `could_take`, the island that comes closest: all of Biomes O' Plenty (its trees are registered in code and could not
be read; the suggestions come from knowledge of the mod), and biomes whose trees have other leaves (oases, amethyst
rainforest).
- a) Use the `could_take` column for all of them. **rec**
- b) Keep them plain.
- c) Only the ones you name.
- Answer: postponed: the owner said "come back to" (2026-12-16).

### Rose gold decor (`metal-and-materials #4`)

**D98. Recolored Create Deco shapes and its license.** You asked for Create Deco's gold shapes in rose gold (R57, R62;
[preview](renders/rose_gold_decor.png)). Create Deco 1.3.3 and 2.1.3 are All Rights Reserved, and on 2026-12-15 you ruled
that altered Create Deco art is dropped (`mod-integration #170`). Rose gold versions would be new altered copies in our jar.
Nothing is built.
- a) The game makes the rose gold sprites itself at load, from the Create Deco jar the player has and the rose gold block.
  Same look as the preview, no Create Deco art in our jars; needs a small client part. **rec**
- b) Ship recolored files anyway, on the license checklist (`#172`).
- c) Ask the Create Deco authors first; the row waits.
- d) Use shapes with a free license instead (vanilla bars, Create ladder); fewer shapes.
- Answer: postponed: the owner said "come back to" (2026-12-16).

### Config buttons (`interface #36`)

**D99. The Dreams & Desires config button.** Your list (R23) named Cold Sweat, Create, Create Tweaked Controllers, Quark
and Vintage Improvements; those five are gone. The client run of 2026-12-16 shows one more of the kind: Create: Dreams &
Desires still puts its own button on the pause menu, right above the wrench (the wrench list already holds that mod).
- a) Hide it too: `mainMenuConfigButtonRow` and `ingameMenuConfigButtonRow` 0 in `create_dd-client.toml`. **rec**
- b) Keep it.
- Answer: postponed: the owner said "come back to" (2026-12-16).
