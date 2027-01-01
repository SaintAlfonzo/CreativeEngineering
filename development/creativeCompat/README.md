<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Compat

Minecraft 1.19.2, Forge 43.

Compatibility fixes and tweaks for other mods, among them Quark, Supplementaries, Handcrafted, FTB, Lightman's
Currency, Polymorph, Sophisticated Backpacks, Pretty Pipes, TrashSlot, MCA, ItemPhysic, Immersive Paintings and Corpse.
A mod's tweaks apply only when that mod is installed. Also: glass shards from broken glass with Quark, sneak pick-up
into sacks, a fix for Alex's Mobs' Fleet-Footed, and changes to vanilla behavior, each with a switch in the `[mixins]`
section of `creativecompat-common.toml` (all on by default).

## Requirements

Required: Forge 43 and Creative Common 1.3.0 or newer (and through it KubeJS, Rhino and Architectury). Every other mod is
optional.

## AI disclosure

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and
documentation under the author's direction; the author sets the design, makes the decisions and tests in game.
Textures are not AI-generated: they are human-made art or recolors of it
([texture sources](../../feature_writeup/texture_sources.md)).

## Build

Run from the repository root (Java 17). The first command downloads the third-party jars the build compiles against,
listed in [build_jars.csv](../build_jars.csv).

```
python3 tools/build_jars.py fetch --projects creativeCompat
./gradlew :creativeCompat:build
```

The jar is written to `development/creativeCompat/build/libs/`.

## License

GPL-3.0-only ([LICENSE.txt](LICENSE.txt)). Third-party art and its notices: [NOTICE-thirdparty-various.txt](NOTICE-thirdparty-various.txt).
