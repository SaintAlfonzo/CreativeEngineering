<!-- SPDX-License-Identifier: GPL-3.0-only -->
# creative-elements-split

> Creative Elements (`development/creativeElements`, mod id `creativeelements`, package
> `com.SaintAlfonzo.creativeelements`) holds the pack's world physics split out of Creative Compat by row
> `creative-split #1` (plan_cold_sweat.md section 5): surface/, melting/, itemphysic/, gravity/, shrapnel/,
> mobs/FleetFootedFov, the Snow! Real Magic fold-in and their mixins. Temperature (Cold Sweat phases) is built here.

**2026-12-16: Creative Elements and Creative Calendar merged into Creative Atmosphere** (`development/creativeAtmosphere`,
mod id `creativeatmosphere`, row `creative-split #20`, plan_creative_atmosphere.md section 14). Read `creativeelements`
below as `creativeatmosphere`: package, config file names (`config/creativeatmosphere-*.toml`), script folder and ids. The
old config files carry over once at the first launch; old ids in saves are remapped by the swap lists.

Written 2026-12-06 at the split. Row status lives in `todo.csv`; this note keeps where things went and the gotchas.

**Where things are now**
- Java: `development/creativeElements/src/main/java/com/SaintAlfonzo/creativeelements/` with the same subpackages as
  before (`surface/`, `melting/`, `itemphysic/`, `gravity/`, `shrapnel/`, `mobs/FleetFootedFov`, `mixin/` (69
  mixins), `compat/SnowRealMagic*`, `compat/SrmLookFlag`, `compat/WthitSnowy`, `compat/jei/BurnRows`). Main class
  `CreativeElements`, config `ElementsConfig` (`config/creativeelements-common.toml`), `ElementsConfigReload`,
  `MovedKeys`, mixin plugin `compat/ElementsMixinPlugin` + `compat/ElementsMixinSwitches` (the `[mixins]` keys).
- Stayed in Compat: `compat/HookFaults` (moved code calls it across jars), the JEI World tab (`WorldRows`, `WorldTab`;
  Elements registers the Burning rows into it), `mixin/FleetFootedMixin` (the Alex's Mobs fix; only the field of view
  moved), `RareIceNoInsertMixin`. `RareIceLightMeltMixin` moved (it calls `melting/Melting`).
- Scripts: `kubejs/data/creativeelements/kubejs/` (`_elements_core.js`, `tags/surface_tags.js` = the BlockRunner part
  and dust particles of Compat's old `blocktags.js`, `passthrough_tags.js`, `melting_tags.js`,
  `item_physics_tags.js`); startup `kubejs_startup/creativeelements/item_physics.js` (defines `global.itemPhysics`).
  The generated physics family tags stay at `kubejs/data/creativecompat/tags/items/physics/` (path follows the tag
  id) and ship in the Elements jar; Compat's build excludes them.
- Headless tests: `tools/passthrough_test/com/SaintAlfonzo/creativeelements/surface/`,
  `tools/melting_test/com/SaintAlfonzo/creativeelements/melting/`; `test_passthrough.sh` / `test_melting.sh` put
  both Elements and Compat `build/classes` on the classpath. Tag sims read the new script paths.

**Gotchas**
- Ids keep the `creativecompat` namespace (`CreativeElements.NS`): entities `falling_layer`, `shrapnel`, block
  `bamboo_leaves_full` (its blockstate and models moved into the Elements jar at `assets/creativecompat/`), capability
  `pass_counts`, every tag (`creativecompat:passthrough/*`, `melting/*`, `physics/*`, ...), lang and NBT keys. So no
  swap list was needed; renaming them waits for the Creative Atmosphere merge (`creative-split #20`; the ids rename once, to the merged namespace; `creative-split #5` Pinned). Calendar and Elements install as a pair ([temperature-notes](temperature-notes.md)). `CreativeElements.MOD_ID` (`creativeelements`) is used
  for `@Mod.EventBusSubscriber`, the network channel `creativeelements:surface` and the WTHIT plugin and option ids
  (`creativeelements:run_speed`, `snowy_name`, `pass_*`: players' WTHIT toggles for these reset to default once).
- An `@Mod.EventBusSubscriber(modid = ...)` must name the jar's own mod id, or Forge never registers it.
- Config carry-over (`MovedKeys`, runs in the constructor before Forge loads configs): `[fleet_footed]`,
  `[boat_friction]`, `[shrapnel]`, `[item_physics]`, `[surface]`, `[melting]`, `[debug]`, `[mixins]` are copied from
  `creativecompat-common.toml` when the Elements file lacks them; Forge then drops Compat's `[mixins]` keys from the
  Elements file and the moved sections from Compat's. The older carries (Common `[melting]`, Raspberry Pie
  `fleetFootedFov`) moved here too. The mixin plugin reads `[mixins]` from the Elements file, or from the Compat file
  while the Elements file does not exist yet (first start after the split).
- `configs_edited/` still holds only `creativecompat-common.toml` with these sections; after the first run with the new
  jars, copy `config/creativeelements-common.toml` there (CLAUDE.md hand-edited config rule).
- Compat is 1.1.0 and Elements requires `creativecompat [1.1.0,)`: with Compat 1.0.0 the moved mixins would apply twice.
- Creative Delight uses `creativeelements` optionally since CS-37 (`creative-split #6`): salt calls
  `melting/Melting`, powdered sugar `StuckInBlock` (via `compat/ElementsRegistrations`), both only when it is loaded;
  the Salt member finds `com.SaintAlfonzo.creativeelements.melting.Melting` by reflection. Creative Devtools uses it
  optionally (`/cdevbench passthrough`, `/dumpsurface`).
- `/cdevreload elements` reloads `creativeelements-common.toml`; `/cdevreload compat` reloads both files, so older
  scratch batches that tune `[surface]` through it keep working.
- Shocked / electrified blocks and Create fan processing were not moved (plan_cold_sweat_decisions.md).
- Temperature (phase 2, 2026-12-06): `temperature/` (pure rules `TempScale`, `TempParams`, `TempCurves`, tested
  headless by `tools/test_temperature.sh`; game side `WorldTemperature`, `BodyTemperature`, `SurfaceHeights`,
  `TempConfig` = `[temperature]`, `TempClientConfig` = creativeelements-client.toml, `/elementstemp`, `coldsweat/`
  bridge loaded only with Cold Sweat). Elements now requires Creative Calendar: it sets `SeasonTypes.setHeightSnow`,
  so a Calendar jar without that hook fails Elements at load. The hook runs inside every biome temperature read: it
  must never read a biome temperature itself. Surface heights live in a field on ChunkAccess (three `*Surface*`
  mixins) and in chunk NBT, not in a capability (ProtoChunks have none). `/ce...` command names are reserved for
  Creative Engineering (id_owner_lint).
- Temperature phase 3 (2026-12-06): the six level effects (`LevelEffect`, ids `creativeelements:<level>`) are the
  source of truth for penalties: every handler reads the active effect, not the body value, so it works client side
  (effects are synced) and with `/effect give`. Their attribute modifiers share UUIDs across levels: take the old level
  effect off before adding the new one (`TempEffects.setLevel`), or the removal strips the new modifiers. Pure rules in
  `EffectRules`/`EffectParams` (headless). Cold Sweat's own body temperature is held at 0 and its visual temp effects
  read the pack's value through `ColdSweatTempEffectMixin` (Cold Sweat's `TempEffect#getTemperature`); which of its
  effects run is the data override `kubejs/data/cold_sweat/cold_sweat/entity/temp_effects/default_player.json`.
  `Gui$HeartType` is package-private: `FrozenHeartsMixin` finds FROZEN by enum name. Channel
  `creativeelements:temperature` (`TempSync`): state to the player, frost stage to trackers.
- Temperature phase 4 (2026-12-06): the body drifts to `Clothing.target` (clothing table, Cold Sweat insulation, its
  Warmth/Frigidness effects from the Hearth, Boiler and Icebox), not the raw world value; levels read
  `BodyTemperature.felt` (body + food offset - acclimation), so any new reader of the body level should use `level`/`felt`,
  never `get`. Pure rules in `ClothingRules` (headless `ClothingRulesTest`). Spicy food cancels hot-side penalties through
  `EffectRules.active(level, feature, spicy)`; the Spicy effect re-applies the level effect's attribute modifiers when it
  comes and goes (`LevelEffect.refresh`), because the modifiers are worked out when the level effect is applied.
  Acclimation (`Acclimation`, persistent data, any LivingEntity) is the API for phase 6 mobs. Cold Sweat bridge: its
  `TempModifierEvent.Add` for waterskin and food modifiers on players is canceled and turned into the pack's body or
  food effects; `InsulationTickEvent` feeds insulation. Cosmetic Armor Reworked is read by reflection
  (`CosArmorAPI.getCAStacks`, slots in armor inventory order). `TempSync` protocol is "2" (state carries acclimation and
  target). Deep snow frost (`surface/SnowFrost`, mixin `DeepSnowFrostMixin`): sets `isInPowderSnow` at HEAD of
  `LivingEntity#aiStep` (`Entity#baseTick` clears it each tick) and answers `canFreeze` for players by depth.

- Temperature phase 6 (2026-12-06, mobs): `MobTemperature` (game side) + pure `MobRules`/`MobParams` (headless
  `MobRulesTest`), config `MobConfig` = `[temperature.mobs]`. Kinds and ranges come from
  `feature_writeup/cold_sweat/mob_temperature.csv` (generated by `tools/gen_mob_temperature.py`, copied into the jar as
  `creativeelements/mob_temperature.csv` by build.gradle) plus `overrides`; unlisted mobs fall back by class. A mob is
  read every `interval` ticks staggered by entity id (`(tickCount + id) % interval`), readings shared per 8x8x8 cell +
  sky + water for the interval. Per-mob state is a server-only `WeakHashMap<Mob, State>` (not saved); spawn acclimation
  and leather run once per mob at its first reading, not on join (persistent flag `creativeelements:mob_temp_init`). Hooks for others: `profile(mob)`,
  `lastLevel(mob)`; mixins `MobJumpMixin` (Slime and MagmaCube `m_6135_`), `CreeperKnockbackMixin` (Explosion
  `m_46061_`, scales both the server velocity and `getHitPlayers`), `SkeletonAimMixin`. The cold zombie conversion looks
  up `[temperature.mobs] frostbittenId` in the entity registry at runtime and does nothing while it is missing.
- Temperature phase 7 (2026-12-06, water freezing, `temperature #17`): `Freezing` (game side) + pure `FreezeRules`/
  `FreezeParams` (headless `FreezeRulesTest`), config `FreezeConfig` = `[temperature.freezing]`. Hooks: ice random
  tick (`WaterFreezeBlockStateMixin`, same `m_222972_` HEAD as the melt mixin; the thaw cancels the ice's own tick),
  `WaterFreezeChunkMixin` (ServerLevel.tickChunk `m_8714_` HEAD, one column per chunk every seedOneIn ticks; runs
  beside Snow! Real Magic's replaced snow and ice roll) and `FrozenOceanPatchMixin` (Biome.shouldFreeze `m_47480_`
  RETURN, patch = `TemperatureModifier.FROZEN.modifyTemperature(pos, -1)` answering 0.2). The temperature is
  `WorldTemperature.steady` (explain with sky forced off: no weather, no time) plus `BlockHeat.withSources`. In this
  pack frozen oceans are Calendar `frozen`-typed, so Serene Seasons already caps the patches at 0.1 and vanilla freezes
  them; the mixin only slows that (without seasons the patches stay open as in vanilla).
