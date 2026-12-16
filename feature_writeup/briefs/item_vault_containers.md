<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shipping container look for the item vault

Investigation for `mod-integration #201` (R45), 2026-12-16. Nothing built. Questions: D91 and D92 in
[plan_scratchpad_1214_decisions.md](../plan_scratchpad_1214_decisions.md).

**Answer:** two Create addons have it. **Create: Vibrant Vaults** is the one to use (MIT). **Create Deco 2** has a
brighter set. Neither has a 1.19.2 version with containers.

Pictures: [all looks next to the current vault](../renders/item_vault_containers/looks.png).

| | Create: Vibrant Vaults | Create Deco 2 |
|---|---|---|
| Where | [Modrinth](https://modrinth.com/mod/create-vibrant-vaults), [GitHub](https://github.com/ZLT9/create-vibrant-vaults) | [Modrinth](https://modrinth.com/mod/create-deco), [GitHub](https://github.com/talrey/CreateDeco) |
| Containers | "Shipping Container" (door bars) and "Basic Shipping Container" (plain doors), each undyed and in 16 colors | 16 colors, door bars |
| Also adds | colored item vaults, upright versions of everything | the rest of Create Deco |
| Minecraft | 1.20.1, 1.21.1 | containers from 2.0.0 on (1.20.1, 1.21.1); the pack's 1.3.3 has none |
| Create version | 0.2.0 is for 0.5.1.j, the closest to the pack's 0.5.1.i; 0.3.0 and later need Create 6 | 2.0.2 is for 0.5.1; 2.0.3 and later need Create 6 |
| License | MIT in the jar, the repository and on Modrinth | unclear: CC0 text in the repository (1.20 and 1.21 branches), MIT on Modrinth, All Rights Reserved on CurseForge, a placeholder in the 2.0.2 jar |

## Findings

- Both sets use the same 12 file names and sizes as Create's own vault (`vault_front_large.png` and so on, 64 x 64 and
  16 x 16), so either can replace the vault's textures without any editing.
- Colored blocks need code: each color is its own vault block that joins only with its own kind. Vibrant Vaults 0.2.0
  does it with one shared block class, one texture class per color and three small mixins (wrench, movement checks,
  storage on moving contraptions).
- No jar in `mods/`, `disabledmods/`, `devmods/` or `jar_archive/` and no pack in `resourcepacks/` has container textures. The
  Creative Delight Shipping Bin is a different block.
- Two resource packs with similar names do not fit: "Create: Shipping Bin" retextures another mod's bin, "CREATE - VAULT CHEST"
  turns the vanilla chest into a vault.

## Ways to build it

| Way | Work | Result |
|---|---|---|
| New blocks | small port of the MIT code: 17 blocks (undyed and 16 colors), recipes to dye and to turn a vault into a container, names, tags, `sources.csv` rows | the item vault keeps its look; containers are a choice |
| Retexture only | 12 copied textures and `sources.csv` rows | every item vault, also placed ones, looks like a container |

Checks to plan with the new blocks: contents kept when broken and wrenched, hoppers, funnels and comparators, a
container on a train or a moving contraption, colors not joining each other.
