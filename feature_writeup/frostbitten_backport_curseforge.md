<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport: CurseForge page

**Type:** listing draft, short form for CurseForge. Row: `creative-split #19`. Facts are cut down from the long draft,
[frostbitten_backport_listing.md](frostbitten_backport_listing.md), which keeps the config tables and details.
Everything below the line is the text to paste. Written 2026-12-12.

- Project icon: `frostbittenbackport_assets/renders/icon/pick_packed_ice_bricks_frost64_head22.png` (untracked;
  source row in `texture_sources/sources.csv`, ruling R13).
- Summary field: Minecraft 26.4's frost content for Forge 1.19.2: Frostbitten, ice balls, Freezing, icicles, brittle
  ice, ice bricks and ice caves.
- Categories: Mobs, World Gen. Loader Forge, game version 1.19.2, license GPL-3.0-only, no dependencies.

---

# Frostbitten Backport

The cold content of **Minecraft 26.4**, on **Forge 1.19.2**.

## Features

- **Frostbitten**: the frozen zombie. Throws ice balls, walks on powder snow, spawns in snowy biomes.
- **Parched**: the desert skeleton, whose arrows cause Weakness.
- **Ice balls and Freezing**: brew awkward potion + ice ball for Freezing, with splash, lingering and arrow versions.
- **Powder snow conversions**: zombies freeze into Frostbitten; husks and drowned turn back into zombies.
- **Building blocks**: snow bricks, packed ice bricks, chiseled packed ice, ice crystals.
- **Icicles and brittle ice**: icicles grow, melt and fall; brittle ice cracks underfoot.
- **Ice caves**: a new cave biome with large icicles and crevasses (can be switched off).

## First launch

The jar contains no Mojang art or sounds. On first launch the client takes them from a Minecraft 26.4 client you
already have, or downloads it from Mojang, keeps about 4 MB and deletes the rest. Servers download nothing. Offline,
the game still starts and tries again next launch.

## Good to know

- Install on both client and server. No other mods required.
- **Debugify** users: its MC-214147 fix stops skeletons turning into strays in powder snow; set it to `false` in
  `config/debugify.json` to restore that.

## Links

- Source and issues: [github.com/SaintAlfonzo/CreativeEngineering](https://github.com/SaintAlfonzo/CreativeEngineering)
- License: GPL-3.0-only

*Icon: made from Minecraft textures (26.4 Packed Ice Bricks and Frostbite, 1.19.2 powder snow frost), © Mojang.
Not an official Minecraft product; not approved by or associated with Mojang or Microsoft.*
