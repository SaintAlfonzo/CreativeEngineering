<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Delight

Minecraft 1.19.2, Forge 43.

Farmer's Delight and its add-ons, ports and repacks in one jar. Each nested member keeps its own mod id and
namespace; their sources are in [members/](members/). Made for the Creative Engineering pack.

## Requirements

Required: Forge 43 and:

- Creative Common 1.4.0, Creative Compat 1.0.0, Creative Atmosphere 1.0.0 and Creative Loot 1.0.0, or newer
- KubeJS Create 1902.2.4 or newer (which needs Create), KubeJS Delight 1.1.2 or newer, LootJS 2.9.1 or newer

Farmer's Delight 1.2.4 is nested in this jar; do not install it separately. Integrations with other food and cooking
mods are optional.

Some members read art or data from the original author's jar, which is not redistributed here. Those jars go in the
game's `upstream/` folder; at startup the game fetches what it can and names the ones it cannot.

## AI disclosure

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and
documentation under the author's direction; the author sets the design, makes the decisions and tests in game.
Textures are not AI-generated: they are upstream authors' art, human drawings, or recolors and combinations of
human-made art ([texture sources](../../feature_writeup/texture_sources.md)).

## Build

Run from the repository root (Java 17). The first command downloads the third-party jars the build compiles against,
listed in [build_jars.csv](../build_jars.csv).

```
python3 tools/build_jars.py fetch --projects creativeDelight
./gradlew :creativeDelight:build
```

The jar is written to `development/creativeDelight/build/libs/`.

## License

GPL-3.0-only ([LICENSE.txt](LICENSE.txt)). Members carry their upstream authors' notices in their own folders; see also
[NOTICE-thirdparty-various.txt](NOTICE-thirdparty-various.txt) and [NOTICE-logo.txt](NOTICE-logo.txt).
