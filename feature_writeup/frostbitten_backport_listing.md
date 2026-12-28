<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport: listing page text

**Type:** listing draft (CurseForge and Modrinth). Row: `creative-split #19`. Facts come from
[frostbitten_backport.md](frostbitten_backport.md) sections 1, 1.2 and 2 and the config classes, with code winning;
nothing from the pack-only section 1.1 is used. Everything below the line is the text to paste. Drafted 2026-12-12.

---

## Modrinth summary (under 256 characters)

Minecraft 26.4's frost content on 1.19.2: the Frostbitten and Parched mobs, ice balls, the Freezing effect, powder snow conversions, snow and ice bricks, icicles, brittle ice and the ice caves biome.

## Description

**Frostbitten Backport** brings the cold content of Minecraft 26.4 to Forge 1.19.2.

### What it adds

- **Frostbitten**: 26.4's Frostbite zombie under a new name. It throws ice balls, freezes what it hits, walks on powder
  snow without slowing, never freezes itself and spawns in snowy biomes in groups of four. Spawn egg included.
- **Parched**: the desert skeleton, with weaker, slower bow shots whose arrows give Weakness. Spawns in deserts.
- **Ice ball**: thrown like a snowball. Frostbitten drop them, and they are a potion ingredient.
- **Sharp icicle**: a small weapon with four uses.
- **Freezing effect and potions**: awkward potion + ice ball gives Freezing (45 s), plus redstone makes it long (90 s).
  Water + ice ball gives a mundane potion. Splash, lingering and tipped arrow versions follow vanilla.
- **Powder snow conversions**: after 7 seconds in powder snow plus 15 more, a zombie turns into a Frostbitten and a
  husk or drowned turns into a zombie. Any freeze-immune armor piece, such as leather, stops it, and leaving the snow
  cancels it. Skeletons keep turning into strays by the same rule.
- **Snow bricks and packed ice bricks**: slabs, stairs, walls, chiseled packed ice, 26.4's crafting and stonecutter
  recipes and its new packed ice sounds.
- **Ice crystal**: a crystal cluster that grows on any sturdy face, waterloggable, and chimes on packed ice.
- **Icicles**: hang from or stand on sturdy faces, grow under packed ice, melt in light or heat, and hurt when they fall.
- **Brittle ice**: cracks under what stands on it and breaks into nothing. Strays and Frostbitten never crack it.
- **Ice caves biome**: cold, dry caves with packed ice and calcite bands, large icicles, crevasses and their own ores.
  It is placed without TerraBlender and can be switched off in the config.

### First launch: the 26.4 art and sounds

The mod ships **no Mojang art or sounds**. On the first launch the client gets them like this:

1. It looks for a Minecraft 26.4 client you already have: the `localJar` path from the config if set, otherwise the
   folders of common launchers.
2. If none is found, it downloads the official 26.4 client jar from Mojang (about 42 MB), reads what it needs and
   deletes the jar. The 26.4 sounds are fetched the same way from Mojang's asset servers.
3. It keeps about 4 MB of needed files in `frostbittenbackport_assets/` in your game folder and deletes the rest.
   Delete that folder to rebuild it.

Every file is checked against a known hash. Servers download nothing. If you are offline the game still loads without
the 26.4 art and sounds, shows one chat line and a log warning, and tries again on the next launch.

### Configuration

`config/frostbittenbackport-common.toml` (client and server), defaults are 26.4's:

| Key | Default | Meaning |
| --- | --- | --- |
| `[frostbitten] iceBallChance` | 0.25 | Chance a Frostbitten spawns holding an ice ball |
| `[frostbitten] icicleChance` | 0.15 | Chance one without a ball holds a sharp icicle (not in 26.4) |
| `[frostbitten] icicleItem` | `frostbittenbackport:sharp_icicle` | Item it holds; an unknown id falls back |
| `[conversions] powderSnow` | true | Zombie, husk and drowned conversions in powder snow |
| `[conversions] skeletonLeather` | true | Freeze-immune armor stops skeletons turning into strays |
| `[icicles] baseMinLength` | 1 | Column length from which the frosty base shows (1 to 16) |
| `[icicles] baseShare` | 1.0 | Share of long enough columns that show the base |
| `[iceCaves] generate` | true | Add the ice caves biome to new worlds |

`config/frostbittenbackport-client.toml` (client only):

| Key | Default | Meaning |
| --- | --- | --- |
| `[assets] localJar` | empty | Path to a 26.4 client jar to read first; empty searches launchers, then downloads |
| `[assets] offline` | false | Use only `localJar`: no launcher search, no download |

### Compatibility

- Forge 1.19.2 only. Needed on both client and server. No other mods are required.
- **Debugify**: its fix for MC-214147 asks `Skeleton.canFreeze()`, which vanilla answers with false, so with that fix on
  no skeleton turns into a stray in powder snow (vanilla behavior is broken the same way). To restore the conversion,
  set the MC-214147 fix to false in `config/debugify.json`. Zombies, husks and drowned are not affected.
- **Other biome mods**: the ice caves are added to the vanilla overworld biome source when a world loads. Mods that
  replace the overworld biome source may not show them. Turn off `[iceCaves] generate` to leave the biomes alone; the
  saved world does not depend on the switch.

### License and source

GPL-3.0-only. Source: `<source repo URL>`.

### Credits and legal

The behavior is re-implemented from what 26.4 does; the mod contains no Mojang code. This is not an official Minecraft
product and is not approved by or associated with Mojang or Microsoft.

---

## Modrinth metadata suggestions

- Categories: Mobs, Adventure, Worldgen (optionally Decoration for the brick sets).
- Client side: required. Server side: required.
- Loader: Forge. Game version: 1.19.2.
- License: GPL-3.0-only. Dependencies: none.
- CurseForge: category Mobs plus World Gen; same game version and loader.
