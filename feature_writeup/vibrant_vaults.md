<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Vibrant Vaults (colored item vaults and shipping containers)

**Type:** writeup of the port (layout: [layout.md](todo/layout.md); route: skill `port`). Written 2026-12-17 at the finish of plan 5 parts
1 to 11 ([plan_scratchpad_1214.md](plan_scratchpad_1214.md)). Row `mod-integration #201`; row status stays in `todo.csv`. The look
investigation is [briefs/item_vault_containers.md](briefs/item_vault_containers.md), the working notes are
[PORT_NOTES.md](../development/backportedVibrantVaults/PORT_NOTES.md), the build brief
[briefs/misc_2026-12-17.md](briefs/misc_2026-12-17.md) section 12.

## 0. At a glance

| | |
|---|---|
| Gradle project | `:backportedVibrantVaults`, `development/backportedVibrantVaults` (in `settings.gradle`, `IN_TREE_MODS`) |
| Mod id | `create_vibrant_vaults` (upstream ids kept; package `net.zlt.create_vibrant_vaults`) |
| Upstream | Create: Vibrant Vaults 0.2.0+1.20.1 (ZLT), MIT; written for Create 0.5.1.j, the pack has 0.5.1.i |
| License | MIT notice in the jar (`NOTICE-upstream-MIT.txt`; upstream's text is the unfilled template, no holder or year named); our code GPL-3.0-only |
| Needs | Create 0.5.1 |
| Scripts | recipes: `kubejs/server_scripts/other/vibrant_vaults.js` (306 recipes through `global.NCH`); 101 dict keys in Creative Common `item_dict.js` |
| Headless test | `tools/test_vibrant_vaults.sh` (21 checks) |
| Textures | 906 upstream files, 101 rows in `sources.csv` (one per look folder) |

## 1. What it adds

**101 blocks** (D122): the undyed Shipping Container, Basic Shipping Container (both lying and upright) and upright Item Vault (5), and
16 colors of Item Vault, Shipping Container and Basic Shipping Container, each lying and upright (96). The other 64 blocks of the
upstream mod and its gauge (packager, frogport, stock link, redstone requester, factory gauge) color machines of Create 6, which the pack
does not have: not ported.

Every block behaves as a Create item vault (R94): `VaultBlock` extends Create's `ItemVaultBlock` and `VaultBlockEntity` extends
`ItemVaultBlockEntity`, so Create's movement checks, its mounted storage on contraptions and trains, its drops and its wrench code apply
as they are. Names are upstream's ("Red Vertical Item Vault", "Vertical Shipping Container": D135). No creative tab of its own (D136).

Every container item has the gray tooltip "Acts as a Create vault" (in the jar). Create's own vault wrenched on a long side turns into the
undyed upright vault (`CreateVaultWrench`, a `RightClickBlock` listener; upstream used a mixin).

## 2. Connection rule (R94)

Create joins block entities of the same type and the same main axis. Every kind has its own block entity type, so a red container never
joins a blue one, a red vault, an undyed one or an upright one, and lying x and z rows never join. Connected textures need the same block
state as well. The Create 6 look "C:VV Legacy Vaults" resource pack is not ported (D134).

## 3. Recipes

306 recipes from the color list: dyeing 96, turning upright and back 102, Stonecutter conversion between vault and container types 102,
washing 6. Upstream's 916 data files are not in the jar. No item tags are needed; the pickaxe tag is in the jar.

## 4. Numbers

101 blocks, 101 items, 101 block entity types, 302 new block states (50 lying x 4 + 51 upright x 2). Check with `/cdevtest states` before and after.

## 5. Limits and follow-ups

- **A wrench turn keeps the items** (upstream drops them). Ruled R108/D133: the turned block's own share goes into the other blocks
  of the multiblock, the rest into the turned block itself (`VaultTurnContents`, PORT_NOTES.md; row `mod-integration #245`, VBV-07).
- **Create: Design n' Decor's Red, Green and Blue Container blocks** work like vaults with their own look; R108/D132 drops them:
  on the removed-items list (hidden in JEI, no tags), no recipe; still registered, so placed ones keep their items and a broken
  one drops an Item Vault (row `mod-integration #244`, VBV-06).
- Create 6 blocks and the gauge need Create 6 (D122).

## 6. Tests

- [x] **VBV-01 Blocks and recipes:** list the registry and the recipes -> 101 blocks; no packager, frogport, stock link, requester or gauge; every asked block has a recipe. *2026-12-17 scratch server PASSED (r1221a, SQ-VBV-01).*
- [x] **VBV-02 Joining:** place three red containers in a row, one blue, one red vault and one undyed container in a row -> the three red ones share one controller (length 3); every other block has length 1 and its own inventory. *2026-12-17 scratch server PASSED (r1221a, SQ-VBV-02).*
- [x] **VBV-03 Contents:** fill a container, cut the row, break a block -> the items stay when the row is cut and drop when the block goes; 64 iron in all after both breaks. *2026-12-17 scratch server PASSED (r1221a, SQ-VBV-03).*
- [ ] **VBV-04 Looks:** place rows of red, blue, undyed and basic containers, a red vault, upright ones and Create's vault; hover them; open the recipe page -> red and blue do not join; doors at the ends only; "Acts as a Create vault" on every container; recipes shown. Owner look CQ-VBV-01 ([user_checks.md](testing/user_checks.md); pictures in `test_captures/judgement/qrun_r1221a_client_res/CQ-VBV-01_*.png`, not read by an agent yet).
- [ ] **VBV-06 Design n' Decor containers removed [scratch]:** what makes the Red, Green and Blue Container, their item tags;
  a placed red container with 64 iron, its loot, then broken -> no recipe, no tags; the loot is one Item Vault; breaking gives
  the 64 iron and an Item Vault (`mod-integration #244`). JEI half (search "container": none of the three shown) is a line
  in [user_checks.md](testing/user_checks.md).
- [ ] **VBV-07 Wrench turn keeps the items [scratch]:** (a) three red containers in a row, 64 iron in the middle, 64 gold
  at an end, wrench the middle one's long side; (b) two upright red containers stacked, 64 iron in the top, wrench its side;
  (c) Create's vault alone with 64 iron, wrench its long side -> each turns (upright, lying, undyed upright vault) and nothing
  drops; breaking every block gives back all the iron and gold (`mod-integration #245`).
- [ ] **VBV-05 Contraption:** a vault of each type on a train or a piston contraption, and Create's wrench on each color -> contents come along; the wrench turns. Not run.

Not covered: vaults on contraptions, wrench on every color.

## 7. History

- 2026-12-17: ported, built and installed (`backportedVibrantVaults-0.2.0-ce-19.2-01`, dict keys in Creative Common, recipes in
  `kubejs/server_scripts/other/vibrant_vaults.js`); SQ-VBV-01 to -03 PASS; the look CQ-VBV-01 is the owner's. R108 ruled
  (rows `#244`, `#245`).
- 2026-12-16: R94 and D91, D92: use Vibrant Vaults (MIT), all its blocks, no mixing, tooltip on every container ([item_vault_containers.md](briefs/item_vault_containers.md)).
