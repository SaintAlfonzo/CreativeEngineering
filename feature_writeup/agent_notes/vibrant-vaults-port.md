<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Vibrant Vaults port: how it fits Create's vault

Mechanics and gotchas for `mod-integration #201`. Writeup: [vibrant_vaults.md](../vibrant_vaults.md); working notes in
`development/backportedVibrantVaults/PORT_NOTES.md`.

- **Extend Create's classes instead of mixing in.** `VaultBlock extends ItemVaultBlock` and `VaultBlockEntity extends ItemVaultBlockEntity`:
  Create's `BlockMovementChecks` (`instanceof ItemVaultBlock`), its `MountedStorage` on contraptions and trains, its drops and its wrench code
  then apply as they are. Upstream used mixins (`CreateBlockMovementChecksMixin`, `CreateMountedStorageMixin`); the port has none.
- **Joining.** Create's `ConnectivityHandler` joins block entities of the same `BlockEntityType` and the same main axis. One type per kind
  (101 of them) gives "same color and type only" with no code; connected textures also compare the full block state.
- **Create 6 content is out.** 64 of upstream's blocks and the gauge color machines Create 6 has (packager, frogport, stock link, requester,
  factory gauge). Version 0.2.0 is written for Create 0.5.1.j and compiles against 0.5.1.i; 0.3.0 and later need Create 6.
- **Wrench.** Create's own vault wrenched on a long side becomes the undyed upright one (a `RightClickBlock` listener). The swap drops the
  items unless taken out first: each block holds its own share (`getInventoryOfBlock`), and Create's `onRemove` drops it when
  the block changes. `VaultTurnContents` moves the share into the other blocks, then the turned one (`mod-integration #245`).
  Same-block turns (axis on the top face) keep the block entity and need nothing.
- **Counts to check after a change:** 101 blocks, 101 block entity types, 302 new block states (`/cdevtest states` before and after),
  906 textures with 101 `sources.csv` rows, 306 recipes made from the color list in `kubejs/server_scripts/other/vibrant_vaults.js`.
