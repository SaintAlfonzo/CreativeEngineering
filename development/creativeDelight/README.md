<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Delight

Minecraft 1.19.2, Forge 43.

Farmer's Delight and its add-ons, ports and repacks in one jar. Each nested member keeps its own mod id and
namespace; their sources are in [members/](members/). Made for the Creative Engineering pack.

## Requirements

Required: Creative Common, Creative Compat, Creative Atmosphere, Creative Loot, Farmer's Delight, KubeJS Create,
KubeJS Delight and LootJS. Integrations with other food and cooking mods are optional.

Some members read art or data from the original author's jar, which is not redistributed here. Those jars go in the
game's `upstream/` folder; at startup the game fetches what it can and names the ones it cannot.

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
