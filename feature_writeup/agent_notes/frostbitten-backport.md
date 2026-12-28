<!-- SPDX-License-Identifier: GPL-3.0-only -->
# frostbitten-backport

> Frostbitten Backport (`development/frostbittenBackport`, mod id `frostbittenbackport`, package
> `com.SaintAlfonzo.frostbittenbackport`): the home of every Minecraft 26.4 backport (row `creative-split #2`). What it
> does: [frostbitten_backport.md](../frostbitten_backport.md).

Written 2026-12-06 at part A. Row status lives in `todo.csv`; this note keeps setup facts and gotchas.

**Setup**
- Gradle: `ce.forge-mod-refmap` (mixins in Mojang names with a refmap, unlike Elements' SRG + `remap = false`), no
  compile dependency on other pack jars, no shared sources; mods.toml needs only Forge. No KubeJS script tree since
  2026-12-12 (recipes are jar JSON; the pack's ice ball recipes are in `kubejs/server_scripts/other/frostbitten_backport.js`).
  Headless: `tools/test_frostbitten.sh` (rules), `tools/test_frostbitten_assets.sh` (asset cache; needs `build/classes`
  and `build/resources`).
- The jar ships no Mojang assets (`creative-split #9`): everything 26.4-made is listed in
  `src/main/resources/frostbittenbackport/asset_manifest.csv` and built on the client's first launch. A new 26.4 texture,
  sound or model is a new manifest row (target, kind copy/sound/json/item, 26.4 source path or index name, SHA-1,
  render type), never a file under `assets/`. Only the lang file, `sounds.json` and the own `item/sharp_icicle` model
  live in `assets/`. Jar comments carry no pack references (`creative-split #14`); pack facts go in the writeup's 1.1.
- 26.4 source: the 26.4-rc-1 client jar is in ATLauncher's `libraries/net/minecraft/client/26.4-rc-1/` (unobfuscated,
  Vineflower reads it directly); sounds come from the 26.4 asset index (`assets/indexes/36.json`). The behavior is
  re-implemented, not translated; keep it that way for part B (Mojang code is ARR).
- Ids rename Frostbite to Frostbitten (entity, spawn egg, sounds, lang); everything else keeps 26.4's names (`ice_ball`,
  `freezing`). Asset file paths under `sounds/` keep 26.4's folders.

**Gotchas**
- `AddPackFindersEvent` (client resources) runs before Forge loads the client configs: a `ForgeConfigSpec` value read
  there is silently its default (`creative-split #21`, scratch r1215). `FBClientConfig.readEarly` reads the toml itself.
  The cache build is synchronous in that handler (first launch waits for the download on the loading screen).
- Missing assets: only a registered particle type without `particles/<id>.json` stops the client (`ParticleEngine` throws
  out of the resource reload); missing models, block states, sprites and sounds log a warning. A new 26.4 particle needs a
  stand-in in `src/main/resources/frostbittenbackport/fallback/` (`tools/test_frostbitten_assets.sh` checks it). Never put it
  under `assets/`: the cache pack can load below the mod jar (seen: `frostbittenbackport_assets, Default, Mod Resources`)
  and the stand-in would win (`creative-split #22`).
- 26.4 particle definitions name sprites without the `particle/` folder (`minecraft:freezing_0`); `AssetBuilder`
  special-cases `particles/`. Shaped recipes from 26.4 have ragged patterns (`"#"`, `"##"`, `"###"`); 1.19.2 needs
  equal-width rows.
- A static method with a vanilla name and signature in an entity subclass (`Frostbitten.createAttributes`) is renamed to
  the SRG name by reobf (`m_34328_`), callers too: harmless, but javap shows it.
- Vanilla 1.19.2 updates frozen ticks in `LivingEntity#aiStep` after travel (+1 in powder snow, else -2). The Freezing
  effect adds its ticks in `LivingTickEvent` (before baseTick) with last tick's `isInPowderSnow`
  (`FrostbittenRules.freezingHold`), so no mixin and no fake powder snow flag (which would start skeleton and zombie
  conversions).
- Zombie conversions call the protected `Zombie#convertToZombieType` (`m_34310_`) by reflection; conversion timers live
  in a `WeakHashMap` and the mob's persistent data `frostbittenbackport:freeze`. Creative Atmosphere's deep snow sets
  `isInPowderSnow`, so deep snow converts too (CS-86).
- Baby looks are the jar's own (`client/baby/`, `creative-split #12`), ported from Baby Mobs' undead kit without
  mixins: the renderer swaps its `model` field per entity, and replaces the armor, held-item and head layers in its
  constructor with wrappers. The head wrapper pre-applies the inverse of 1.19.2's baby head transform (translate
  (0,-1,0), scale 1/0.7, translate (0,-0.03125,0)). Baby Mobs no longer registers a Frostbitten kit. The outer frost
  layer skips babies.
- Creative Atmosphere reads `[temperature.mobs] frostbittenId` and its mob table row `frostbittenbackport:frostbitten`
  (`tools/gen_mob_temperature.py`, generic, cold).
- Two "Freezing" effects exist (this mod's and Elements' temperature level): CS-85.

**Part B (2026-12-06, `temperature #31`, `#32`)**
- Assets: a one-off copy script (not kept) from the rc1 jar: textures byte for byte, models with the namespace moved,
  `shade_direction_override` -> `"shade": false`, `render_type` added (cutout: icicles, crystal; translucent: brittle
  ice). Item models come from 26.4's `items/*.json`. Sounds: 26.4's `block.{brittle_ice,ice_crystal,icicle,packed_ice}.*`.
- The pack's icicle pieces live in three jars: Frostbitten Backport (the thin block), Creative Compat
  (`IwIciclePlaceMixin` on `BlockItem#place` m_40576_ for Immersive Weathering's item, `WthitIcicles`, `[icicles]`),
  Creative Worldgen packs (`frostbittenbackport+immersive_weathering[+terralith]`). The override halving Immersive
  Weathering's `icicles` placed feature is in `kubejs/data/immersive_weathering/`: Creative Worldgen's packs are added
  at `Pack.Position.BOTTOM`, below mod data, so they cannot override another mod's data JSON.
- Immersive Weathering thin ice reports a water source as its fluid and schedules a fluid tick on every shape update:
  over air it leaked until Creative Compat's `IwThinIceNoSpillMixin` (FlowingFluid.spread HEAD skip for thin ice,
  `biomes #26`); crevasses now use `air_gap` (0 to 3 blocks, CS-92, CS-153). Water under thin ice resets fall
  distance (its fall crack needs more than 0.5 blocks), hence the pre-cracked lower layers.
- `CrevasseConfig` is at RecordCodecBuilder's 16-field limit: pack fields past it go into an inline `MapCodec`
  (`PackFill`: `fill_to_surface`, `air_gap`), same JSON level.
- `IcicleBlock` keeps the base in `onPlace` / `onRemove` (server only, walks to the column's first segment); worldgen
  sets it directly. Thick (Immersive Weathering) icicles get the same `attached` state from Creative Compat
  (`ThickIcicleBase`, `IwIcicleBaseStateMixin` adds it in PointedDripstoneBlock's state definition only for that
  class; `temperature #87`), drawn by the pack blockstate in `kubejs/assets/immersive_weathering/`.

**Ice cave content (2026-12-11, `creative-split #8`)**
- Data from 26.4's `worldgen/feature` and `placed_feature` through a one-off converter (not kept): inline configs get
  1.19.2's `config` wrapper, block states `{"Name": ...}`, int and float providers 1.19.2's `value` object, own tags and
  26.4-only types (`sequence`, `large_speleothem`, rule tests) the `frostbittenbackport` namespace.
- 1.19.2 rule tests see only the block state: `height_match` reads a ThreadLocal set by `OreFeatureMixin` around the
  static `OreFeature.canPlaceOre` (m_225186_, which gets the tested position) and cleared at its return.
- `ChunkGenerator.featuresPerStep` is memoized from the biome source passed to the constructor, not the field: a biome
  added at runtime must go into that source's own (mutable `ObjectLinkedOpenHashSet`) possible biomes before the first
  decoration, or its features have no place in the step order. `IceCaveBiomes` does it in `ServerAboutToStartEvent`
  (before `loadLevel`). The added biome list lives in a mixin field, so `level.dat` keeps the vanilla codec data.
- 26.4's `ice_cave_gradient` noise (`base_amplitude` 1.1817...) is exactly the legacy (1.19.2) noise with first octave
  -4 and amplitudes 1, 0, 1: 26.4's `createParity` base amplitude for those values.
