<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Create: Vibrant Vaults 0.2.0 port: working notes (project `:backportedVibrantVaults`)

Brief: [misc_2026-12-17.md](../../feature_writeup/briefs/misc_2026-12-17.md) section 12; row `mod-integration #201`;
rulings R94 and D122 in [plan_scratchpad_1214.md](../../feature_writeup/plan_scratchpad_1214.md), defaults D132 to
D136 in [plan_scratchpad_1214_decisions.md](../../feature_writeup/plan_scratchpad_1214_decisions.md). Mod id
`create_vibrant_vaults` (upstream ids kept). Report and looks: [item_vault_containers.md](../../feature_writeup/briefs/item_vault_containers.md).

## 1. Status (2026-12-17)

- Java compiles (`./gradlew :backportedVibrantVaults:compileJava --offline`); assets and data in; headless test
  `tools/test_vibrant_vaults.sh` 21 checks OK. No jar built yet, nothing installed, never run in game.
- Waiting (section 6): the item_dict keys and the recipe script, both paste-ready in `waiting/`.

## 2. Source and license

- Upstream: Create: Vibrant Vaults 0.2.0+1.20.1 (ZLT), Modrinth version gXaE3F6E. Jar sha1
  8f9bacf3e48b1792cd185048b453c22696312c7a, sources jar sha1 60caa6806ae5738145984f59b186b6943522f285, both in
  `DecompiledMods/create_vibrant_vaults-0.2.0/` (git-ignored; read only, nothing run from them).
- MIT (mods.toml `license="MIT"`; neither jar has a license file; upstream's MIT text is the unfilled template, no holder or year named, see the [renders README](../../feature_writeup/renders/item_vault_containers/README.md)).
  `NOTICE-upstream-MIT.txt` keeps the notice; our code is GPL-3.0-only (`LICENSE.txt`); `mod_license=MIT AND GPL-3.0-only`.
- 0.2.0 is built on Create 0.5.1.j, the pack has 0.5.1.i: every Create class it uses exists in 0.5.1.i with the same
  members (checked by compiling).

## 3. What changed from upstream

| Upstream (0.2.0) | Port |
|---|---|
| 101 block, 101 block entity, 101 item and 101 CT behaviour classes, one per color and look; `AllSpriteShifts` with 302 fields | `VaultKind` (the 101 kinds as data: shape, color, orientation) and one class each: `VaultBlock`, `VerticalVaultBlock`, `VaultBlockEntity`, `VaultItem`, `client/VaultCTBehaviour` (sprite paths from `VaultKind.sprite`, the same files) |
| `AbstractItemVaultBlock extends Block` | `VaultBlock extends` Create's `ItemVaultBlock`: Create's `BlockMovementChecks` ("instanceof ItemVaultBlock" -> joined parts move together) and its drop and wrench code apply as they are. Replaces mixin `CreateBlockMovementChecksMixin` |
| `AbstractItemVaultBlockEntity extends SmartBlockEntity` | `VaultBlockEntity extends` Create's `ItemVaultBlockEntity`: Create's `MountedStorage` takes it as a vault on contraptions and trains (no fuel use, inventory moved and put back). Replaces mixin `CreateMountedStorageMixin`. Overrides only what Create ties to `create:item_vault`: the item capability (parts of its own type), `removeController` and `notifyMultiUpdated` (the `large` state of its own block), `updateComparators` (fixed: Create's loop reads an axis field it never sets), `getMaxLength` for upright ones |
| mixin `ItemVaultBlockIWrenchableMixin` (Create's vault wrenched on a long side becomes the undyed upright vault) | `CreateVaultWrench`, a `PlayerInteractEvent.RightClickBlock` listener (wrench, not sneaking, `mayBuild`, Create's vault, long side). The jar has no mixins |
| `CreativeModeTab.builder()` (1.20) | `VaultCreativeTab` subclass, same title key and icon |
| block properties `mapColor(DyeColor)` / `MapColor.TERRACOTTA_BLUE` | 1.19.2 `color(MaterialColor)`: the dye's material color, terracotta blue for the undyed ones; gold block base, netherite sounds, blast resistance 1200 as upstream |
| loot tables with `random_sequence` (1.20) | the same tables without that key |
| 306 recipe JSONs, 46 item tags | not in the jar: `waiting/vibrant_vaults_recipes.js` makes the same 306 recipes from the color list through `global.NCH` (brief step 3); no item tags needed |
| built-in resource pack "C:VV Legacy Vaults" | not ported (D134): its textures sit under `textures/block/vault/<color>/`, a path 0.2.0's models and sprite shifts never read |
| Registrate datagen (`blockstate`, `pickaxeOnly`, lang) | not run: the jar ships upstream's generated blockstates, models, lang and `minecraft:mineable/pickaxe` |

Added for the pack: the tooltip line "Acts as a Create vault" on the 68 container items (R94), in Java (`VaultItem`,
lang key `tooltip.create_vibrant_vaults.acts_as_vault`, gray), so it needs no KubeJS. Color order in the tab is
vanilla's dye order (upstream: alphabetical); ids are unchanged (D136).

Added for the pack (2026-12-18, `mod-integration #245`, R108/D133): a wrench turn between lying and upright keeps the
turned block's items. Each block holds its own share (Create's `getInventoryOfBlock`) and Create's `onRemove` drops it
when the block changes; `VaultTurnContents` takes the share out first and puts it into the other blocks of the
multiblock, the rest into the turned block. Used by `VaultBlock.onWrenched` (its turn moved to `turn`, which
`VerticalVaultBlock` overrides) and `CreateVaultWrench`. Build `-02`.

## 4. The connection rule (R94)

Create's `ConnectivityHandler` joins only block entities of the same `BlockEntityType` and the same main axis. Every
kind registers its own type under its own id (`VaultBlocks.register`), valid for its own block only, so a red
container never joins a blue one, a red vault, an undyed one or an upright one, and lying x and z rows never join.
Connected textures need `state == other` as well. Checked headless (`tools/test_vibrant_vaults.sh`), live in SQ-VBV-02.

## 5. Numbers

- 101 blocks, 101 items, 101 block entity types; Create 6 blocks (packager, frogport, stock link, redstone requester,
  factory gauge): none (D122).
- Block states: 50 lying blocks x 4 (`axis` x, z; `large`) + 51 upright x 2 (`large`) = **302 new states**. Check with
  `/cdevtest states` before and after the install (brief trap).
- Assets: 101 blockstates, 102 block models (101 + the shared `item_vault` parent), 101 item models, 906 textures (12
  per lying look, 6 per upright look; one `sources.csv` row per look folder, 101 rows, plus the logo), lang with 103
  lines. Data: 101 loot tables, the pickaxe tag.

## 6. Waiting list (after the orchestrator's "free")

1. **item_dict keys** (Creative Common, other agent's jar): paste `waiting/item_dict_block.js` into
   `development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js` (101 keys
   `i.<id path>`, none taken; `i.item_vault` already exists), rebuild and install Creative Common.
2. **Recipes**: copy `waiting/vibrant_vaults_recipes.js` to `kubejs/server_scripts/other/vibrant_vaults.js`; 306
   recipes (dye 96, turn 102, stonecutter 102, washing 6), checked with a node dry run (unique ids, no missing key).
3. **Tags**: none needed (the recipes list items; the pickaxe tag is in the jar).
4. **Tooltips**: in the jar. Doc lines still to add at plan finish: `feature_writeup/tooltips.md` (DR-P13) and the
   CQ-VBV-01 check in `feature_writeup/testing/user_checks.md`.
5. **JEI**: nothing to paste (D136: the creative tab order is the grouping).
6. **Build and install**: `./gradlew :backportedVibrantVaults:build --offline`, then `:backportedVibrantVaults:installToMods`;
   then `/dumpall`, `/cdevgen run all dumps` (item weights, physics families, display names) per the add-mod skill.
