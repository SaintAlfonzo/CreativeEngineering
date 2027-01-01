<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Spice of Life: Raspberry Pie Edition

Minecraft 1.19.2, Forge 43.

Selectable diet bonuses on top of Spice of Life: Apple Pie Edition: a configurable ladder of hearts, attribute tiers,
flat effects, effect slots and one-time effect unlocks, driven by food diversity. Drinks leave the food diet and are
kept in the Liquid Diet Log.

## Requirements

Required: Forge 43 and Spice of Life: Apple Pie Edition 2.2.0 for 1.19.2 (that version only). Optional: JEI 11 or newer
(client), Spice of Life: Carrot Edition 1.14.0 or newer, AppleSkin 2.4 or newer (client).

## AI disclosure

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and
documentation under the author's direction; the author sets the design, makes the decisions and tests in game.
Textures are not AI-generated: they are human-made art or recolors of it
([texture sources](../../feature_writeup/texture_sources.md)).

## Build

Run from the repository root (Java 17). The first command downloads the third-party jars the build compiles against,
listed in [build_jars.csv](../build_jars.csv).

```
python3 tools/build_jars.py fetch --projects solRaspberryPie
./gradlew :solRaspberryPie:build
```

The jar is written to `development/solRaspberryPie/build/libs/`.

## License

GPL-3.0-only ([LICENSE.txt](LICENSE.txt)). Credits: Spice of Life: Apple Pie Edition (tarinoita) and the Potato and Carrot Edition teams it was forked
from; see [NOTICE-nested-LGPL.txt](NOTICE-nested-LGPL.txt).
