<!-- SPDX-License-Identifier: GPL-3.0-only -->
# frostbitten-backport

> Frostbitten Backport (`development/frostbittenBackport`, mod id `frostbittenbackport`, package
> `com.SaintAlfonzo.frostbittenbackport`): the home of every Minecraft 26.4 backport (row `creative-split #2`). What it
> does: [frostbitten_backport.md](../frostbitten_backport.md).

Written 2026-12-06 at part A. Row status lives in `todo.csv`; this note keeps setup facts and gotchas.

**Setup**
- Gradle: `ce.forge-mod-refmap` (mixins in Mojang names with a refmap, unlike Elements' SRG + `remap = false`), no
  compile dependency on other pack jars; mods.toml needs only Forge. Script tree `kubejs/data/frostbittenbackport/kubejs/`
  copied into the jar (`build.gradle`), registered in `tools/build_deploy.py` (IN_TREE_MODS, extra sources, staging) and
  `tools/guard_check.py`. Headless: `tools/test_frostbitten.sh` (needs `build/classes`).
- 26.4 source: the 26.4-rc-1 client jar is in ATLauncher's `libraries/net/minecraft/client/26.4-rc-1/` (unobfuscated,
  Vineflower reads it directly); sounds come from the 26.4 asset index (`assets/indexes/36.json`). The behavior is
  re-implemented, not translated; keep it that way for part B (Mojang code is ARR).
- Ids rename Frostbite to Frostbitten (entity, spawn egg, sounds, lang); everything else keeps 26.4's names (`ice_ball`,
  `freezing`). Asset file paths under `sounds/` keep 26.4's folders.

**Gotchas**
- A static method with a vanilla name and signature in an entity subclass (`Frostbitten.createAttributes`) is renamed to
  the SRG name by reobf (`m_34328_`), callers too: harmless, but javap shows it.
- Vanilla 1.19.2 updates frozen ticks in `LivingEntity#aiStep` after travel (+1 in powder snow, else -2). The Freezing
  effect adds its ticks in `LivingTickEvent` (before baseTick) with last tick's `isInPowderSnow`
  (`FrostbittenRules.freezingHold`), so no mixin and no fake powder snow flag (which would start skeleton and zombie
  conversions).
- Zombie conversions call the protected `Zombie#convertToZombieType` (`m_34310_`) by reflection; conversion timers live
  in a `WeakHashMap` and the mob's persistent data `frostbittenbackport:freeze`. Creative Elements' deep snow sets
  `isInPowderSnow`, so deep snow converts too (CS-86).
- Baby looks are Baby Mobs' kit (`UndeadBabies`, registered by id `frostbittenbackport:frostbitten`): a Creative
  Worldgen rebuild when it changes. The outer frost layer skips babies.
- Creative Elements reads `[temperature.mobs] frostbittenId` and its mob table row `frostbittenbackport:frostbitten`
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
