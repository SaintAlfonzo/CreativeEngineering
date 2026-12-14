<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Common

Minecraft 1.19.2, Forge 43.

The shared core of the Creative mods; every Creative jar requires it.

- **Content:** Magic Resistance, Wither Immunity and Brain Freeze effects, and potions of 12 vanilla effects.
- **Library:** config framework, KubeJS scripts loaded from mod jars (recipe, tag, compost, trade and JEI helpers),
  armor and tool effect frameworks, item, block, fluid and food dictionaries that skip absent mods, renamed-id swaps.
- **Interface:** in-game changelog viewer, loading screen tips, mod display names.
- **Fixes and performance:** a set of crash, stall and sync fixes for large packs. Each optional behavior has a config
  switch.

## Requirements

Required: KubeJS (with Rhino and Architectury). Everything else it touches is optional and applies only when installed.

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
