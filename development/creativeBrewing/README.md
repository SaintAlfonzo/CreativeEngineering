<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Brewing

Minecraft 1.19.2, Forge 43.

Brewing, alcohol and potions in one jar, made for the Creative Engineering pack:

- Vinery and Brewin' & Chewin' backported to 1.19.2, keeping their own mod ids ([members/](members/)).
- The pack's potions, potion buckets and effects, Magic Resistance, and potion machine support for Create and
  Immersive Engineering.

## Requirements

Required: Forge 43 and Creative Common 1.3.0, Creative Compat 1.0.0, Creative Atmosphere 1.0.0, Creative Delight 1.1.0,
Creative Loot 1.0.0 and MoreJS 0.3.0, or newer, with what those require (see
[Creative Delight](../creativeDelight/README.md)). Other integrations are optional.

Vinery's art and data are read from the original Vinery jars, which are not redistributed here. They go in the game's
`upstream/` folder.

## AI disclosure

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and
documentation under the author's direction; the author sets the design, makes the decisions and tests in game.
Textures are not AI-generated: they are upstream authors' art or recolors and combinations of human-made art
([texture sources](../../feature_writeup/texture_sources.md)).

## Build

Run from the repository root (Java 17). The first command downloads the third-party jars the build compiles against,
listed in [build_jars.csv](../build_jars.csv).

```
python3 tools/build_jars.py fetch --projects creativeBrewing
./gradlew :creativeBrewing:build
```

The jar is written to `development/creativeBrewing/build/libs/`.

## License

GPL-3.0-only ([LICENSE.txt](LICENSE.txt)). Upstream notices: [NOTICE-vinery-MIT.txt](NOTICE-vinery-MIT.txt), [NOTICE-logo.txt](NOTICE-logo.txt) and
the members' own notice files.
