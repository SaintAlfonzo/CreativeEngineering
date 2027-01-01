<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Common

Minecraft 1.19.2, Forge 43.

The shared core of the Creative mods; every jar with a Creative name requires it.

- **Content:** Magic Resistance, Wither Immunity and Brain Freeze effects, and potions of 12 vanilla effects.
- **Library:** config framework, KubeJS scripts loaded from mod jars (recipe, tag, compost, trade and JEI helpers),
  armor and tool effect frameworks, item, block, fluid and food dictionaries that skip absent mods, renamed-id swaps.
- **Interface:** in-game changelog viewer, loading screen tips, mod display names.
- **Fixes and performance:** a set of crash, stall and sync fixes for large packs. Each optional behavior has a config
  switch.

## Requirements

Required: Forge 43 and KubeJS 1902.6.2-build.73 or newer (below 1902.7), with its own requirements Rhino and
Architectury. Everything else it touches is optional and applies only when installed.

## AI disclosure

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and
documentation under the author's direction; the author sets the design, makes the decisions and tests in game.
Textures are not AI-generated: they are human-made art (vanilla and other mods') or recolors of it
([texture sources](../../feature_writeup/texture_sources.md)).

## Build

Run from the repository root (Java 17). The first command downloads the third-party jars the build compiles against,
listed in [build_jars.csv](../build_jars.csv).

```
python3 tools/build_jars.py fetch --projects creativeCommon
./gradlew :creativeCommon:build
```

The jar is written to `development/creativeCommon/build/libs/`.

## License

GPL-3.0-only ([LICENSE.txt](LICENSE.txt)). Third-party parts and their notices: [NOTICE-thirdparty-various.txt](NOTICE-thirdparty-various.txt),
[NOTICE-commonmark-BSD.txt](NOTICE-commonmark-BSD.txt).
