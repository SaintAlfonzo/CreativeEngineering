# Creative Calendar: calendar, day and night, seasons and biome weather (part of Creative Atmosphere)

> Since 2026-12-16 this is the calendar part of [Creative Atmosphere](creative_atmosphere.md): mod id `creativeatmosphere`,
> config `creativeatmosphere-common.toml`, tags `creativeatmosphere:`. Paths and ids below are the old ones.

Written 2026-10-31 (reserved), execution doc since 2026-11-01. Owner, 2026-10-31: "mark the wine clock as part of a
future migration of the calendar, day-night cycles, season and effects by biomes, that both creative delight and creative
brewing would rely on, called creative calendar". Carved in wave 1 of the Creative Split
([creative_split.md](creative_split.md) 7.6), beside Creative Devtools.

**Status: carve INSTALLED 2026-11-01, scratch-verified (SQ-CAL-01 to -07 PASS, run rcs1,
[scratch_run_2026-11-01.md](testing/scratch_run_2026-11-01.md) 6); client CQ-CAL-08 and in-game CAL-01 to -04 open.**
`creativecalendar-1.0.0.jar` (`development/creativeCalendar/build/libs/`) is in `mods/` with the Creative Common, Creative
Delight and Creative Brewing jars of the same pass (section 7).

Written for: the owner and the split agents, as the working reference for Calendar. Same shape as
[creative_brewing.md](creative_brewing.md); the systems themselves stay documented in [time.md](time.md),
[weather.md](weather.md) (season types), [weather_by_biome.md](weather_by_biome.md) and [crops.md](crops.md) 2.12.1
(crop seasons). Same behavior as before the carve: no player changelog bullet.

## 0. At a glance

| | |
|---|---|
| Gradle project | `:creativeCalendar`, `development/creativeCalendar` (plain `ce.forge-mod`, no members) |
| Mod id, package | `creativecalendar`, `com.SaintAlfonzo.creativecalendar` |
| Jar | `creativecalendar-1.0.0.jar` |
| Config | `config/creativecalendar-common.toml` (`CalendarConfig`) |
| Script global | `global.CAL` (`kubejs_startup/creativecalendar/cal_core.js`) |
| Requires | `creativeengineering` (patcherMod; `creativecommon` after the Q1 swap), later `creativecompat` (creative_split.md 7.6) |
| Required by | `creativedelight`, `creativebrewing` (mandatory, `ordering="AFTER"`) |
| Ids | unchanged: tags, WTHIT option ids and lang keys keep `creativeengineering`; `/ccaltime` keeps its name |

## 1. Shape

Calendar holds the pack's time and season systems and sits below the two bundles: **Creative Delight** (crops grow by
crop season) and **Creative Brewing** (Vinery's wine clock) both require it. Creative Common does not depend on it.

### 1.1 Boundary with Creative Elements (rain or snow)

Calendar keeps time, the season types (tags `seasons/*`), crop seasons, the grass hooks, the season rain rule (arid
never rains, dry in Mid Wet only, tropical but Mid Dry), the adaptive river and beach swap, the SeasonHUD and tint
mixins and the Serene Seasons melt mixins (`SereneSeasonsMeltThrottleMixin`, `SereneSeasonsSrmMeltMixin`). Whether it
rains or snows is Creative Elements' (`temperature/Precipitation`, [weather.md](weather.md) 3.4, `temperature #117`,
CS-197): Calendar has no snow line, no y80 rule, no per-biome snow seasons (`snow_seasons`, the `snow/no_<sub_season>`
tags) and no height snow hook. `SeasonTypes.precipitationAt` is the one place Calendar answers the renderer; Elements
adds the pit floor to it (`CalendarPrecipitationMixin`) and decides the temperature at the end of Serene Seasons'
read, so both jars install as a pair (an Elements jar older than this Calendar fails at load).

## 2. Inventory before the carve (2026-10-31, kept for reference)

`PM` = `development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/`. Section 5 is what actually moved.

| Area | Where it was |
|---|---|
| Calendar and the `[time]` master (day length, season length, pause when empty, `/ccaltime`) | `PM/time/`: CalendarDate, SeasonClock, TimeClient, TimeCommand, TimeDate, TimePause, TimePresets, TimePush, TimeSettings |
| Wine clock | `PM/time/WineTime.java`, `[time.wine]`, `[time.wine.boosts]`; read by CB's Vinery (`net/satisfy/vinery/forge/PackTime.java`) |
| Day and night cycle (Better Days) | mixins BetterDaysConfig, BetterDaysTimePause, ServerLevelTimePause |
| Seasons (Serene Seasons clock, types, colors, melt, time skip; SeasonHUD; Xaero's time line) | `PM/seasons/SeasonTypes.java`; 11 Season* / SereneSeasons* / SeasonHud* / XaeroTimeInfo mixins; `[seasons]` |
| Crop seasons | `PM/seasons/CropSeasons.java`, `CropSeasonTooltip.java`, `compat/WthitCropSeasons`; mixins CropSeasonGrowHook, SeasonFertility; `[crop_seasons]`; `server_scripts/tags/cropseasontags.js` |
| Weather by biome | mixins SeasonRainColumn, PrettyRainSeason; `server_scripts/tags/seasontags.js` |

## 3. Rules (the creative_split.md 3 rules as they apply here)

1. **Ids stay** (3.1, no conversions). Calendar registers nothing in a registry. Its tags
   (`creativeengineering:seasons/*`, `crop_seasons/*`) and every lang key keep the
   `creativeengineering` namespace: `CreativeCalendar.NAMESPACE`. `CreativeCalendar.MOD_ID` is for the
   `@Mod.EventBusSubscriber` annotations, the config file, the script packs and, since 2026-11-07
   ([plan_owner_ids.md](old_plans_need_execute/plan_owner_ids.md)), the WTHIT plugin id and line ids (`creativecalendar:crop_seasons`,
   `crop_out_of_season`), which are not saved anywhere.
2. **Dependencies point down.** Calendar calls no Creative Common Java (it keeps `compileOnly project(':creativeCommon')` for the
   later Common APIs). CD and CB call down into Calendar; Calendar never names CD or CB.
3. **Config keys moved with their feature**, names and comments unchanged (4.3).
4. **Mixins moved unchanged** apart from their package (SRG names, `remap = false`), each on the side it had.
5. **Scripts** follow rule 3.9: startup in the jar, server tree authored in `kubejs/data/creativecalendar/kubejs/`,
   one folder per mod, `// requires: <modid>` headers, no underscore in folder names.
6. **Seasons are Serene Seasons' saved state**; moving the mixins changes no world data.

## 4. The framework

### 4.1 Build and Java

`ce.forge-mod` with `shared_sources=mixinplugin` (`GatedMixinPlugin` compiled in as
`com.SaintAlfonzo.creativecalendar.shared.GatedMixinPlugin`), `disable_target_validator=true`, no refmap.
`build.gradle` compiles against patcherMod and the Serene Seasons, SeasonHUD and WTHIT jars in `development/creativeCommon/libs/`,
copies the server script tree into the jar, and fails the jar task when `kubejs_startup/creativecalendar/` or
`data/creativecalendar/kubejs/` has no `.js`.

- `CreativeCalendar` (the `@Mod`): registers the config, the mod-bus listeners `TimePush::onConfigReload` and
  `TimePresets::onConfigLoading`, and on the Forge bus `TimePush`, `SeasonClock`, `TimeCommand` (the registrations that
  were at `CreativeEngineering.java` 225-231). `SeasonTypes`, `CropSeasons`, `CropSeasonTooltip` (client) and `TimeClient`
  (client) subscribe themselves (`@Mod.EventBusSubscriber(modid = creativecalendar)`). Logs
  `[creativecalendar] time, seasons and crop seasons loaded`; a fresh calendar file takes the old sections through `ConfigRename.carrySections` (4.3).
- `compat/CalendarMixinPlugin`: the table form of `GatedMixinPlugin`. Each mixin applies only when one of its mods is
  loaded: Serene Seasons for the 10 Serene Seasons mixins and `SeasonRainColumnMixin` (vanilla target, reads
  `SeasonTypes`), `betterdays`, `seasonhud`, `xaerominimap`, `particlerain`; `CropSeasonGrowHookMixin` on any of
  `immersiveengineering`, `the_dirty_stuff`, `nethersdelight`. `ServerLevelTimePauseMixin` (vanilla) always applies.
- `creativecalendar.mixins.json`: 10 common, 8 client, no `injectors.defaultRequire` (as Creative Common's, so every
  injector's `require` is what it was).
- `waila_plugins.json`: the `creativecalendar:crop_seasons` entry (required `sereneseasons`), now pointing at
  `com.SaintAlfonzo.creativecalendar.compat.WthitCropSeasons`.
- `assets/creativeengineering/lang/en_us.json`: the 31 Calendar lang keys (crop season lines, calendar tooltip,
  SeasonHUD "Arid" / "Frozen", the WTHIT plugin name). Minecraft merges every jar's file for the namespace.

### 4.2 Load order and dependencies

`mods.toml`: `creativeengineering` mandatory `[1.1.04,)` AFTER; `sereneseasons` mandatory (2026-11-06: the season and time classes import it directly, so without it the jar
failed at load with NoClassDefFoundError; it was wrongly optional after the carve); `betterdays`, `seasonhud` optional, no
ordering (Creative Common never declared them, so the load order is the one it had). CD's and CB's `mods.toml` require
`creativecalendar` `[1.0.0,)` AFTER, so the startup script packs run: Creative Common, `startup_scripts/`, Calendar, CD, CB.

The Vinery member compiles against `project(':creativeCalendar')`. `PackTime` imports
`com.SaintAlfonzo.creativecalendar.time.WineTime` and calls it directly: the `ModList.isLoaded` guard is gone because
CB requires Calendar. Creative Delight has no Java or script edge into Calendar: its wild crops and the Hearth and
Harvest tags read the pack file `kubejs/generation_scripts/worldgen/crop_seasons.json` (and `biome_traits.json`), which
stays in the pack folder; the dependency is load order and the crop-season growth CD crops get.

### 4.3 Config: `config/creativecalendar-common.toml` (CalendarConfig)

| Section | Keys | From |
|---|---|---|
| `[seasons]` | `enabled`, `adaptiveRadius` (no snow keys: rain or snow is Creative Elements', 1.1) | `CEConfig.Seasons` |
| `[crop_seasons]` | `enabled`, `fertileBonus`, `offPenalty`, `grassOffPenalty` (new 2026-11-03, 0.5: grass spread in winter), `greenhouse`, `caveFertileBelowY`, `caveOffAboveY` | `CEConfig.CropSeasons` |
| `[time]`, `.day`, `.seasons`, `.wine`, `.wine.boosts` | the 16 `[time]` keys | `CEConfig.Time` |
| `[perf]` | `seasonsMeltIntervalTicks` (read by `SereneSeasonsMeltThrottleMixin`) | `CEConfig.Perf` |
| `[wthit]` | `cropSeasons`, `cropOutOfSeason` (read by `WthitCropSeasons`) | `CEConfig.Wthit` |

The feature switches are the three `enabled` keys: `CalendarConfig.feature("seasons" | "crop_seasons" | "time")`, in
scripts `global.CAL.feature(id)`. Every edited value in `config/creativeengineering-common.toml` equalled the default on
2026-11-01; the new file was written by hand with Forge's comments (`config/` and
`configs_edited/root_config/creativecalendar-common.toml`). The moved sections were deleted from
`configs_edited/root_config/creativeengineering-common.toml`. Forge's correction never dropped them from the live file (r1103 still had them), so 2026-11-03 (plan_scratch_bugfix_1103 7.7): the 29 values were diffed against the new file (all equal), and the three sections plus the three strays were deleted from `config/creativeengineering-common.toml` by hand. On any other install a missing `creativecalendar-common.toml` is made at construction from those sections of the CE file by Common's `ConfigRename.carrySections` (`[seasons]`, `[crop_seasons]`, `[time]`, `[perf]`, `[wthit]`; Forge's correction drops the keys Calendar does not define). An existing calendar file is left as it is (since 2026-11-17, V-07; `CalendarConfigMigration` did a key-by-key merge before).

### 4.4 Scripts

| Type | Authored in | In the jar | Core file |
|---|---|---|---|
| Startup | `development/creativeCalendar/src/main/resources/kubejs_startup/creativecalendar/` | same path | `cal_core.js`: `global.CAL` (`on`, `feature`, `recipes`) |
| Server | `kubejs/data/creativecalendar/kubejs/<modid>/` | `data/creativecalendar/kubejs/` | `core/cal_server.js` (checks `global.CAL` on load) |
| Client | none yet | | |

`sereneseasons/seasontags.js` (season type tags) and `sereneseasons/cropseasontags.js` (crop season tags,
greenhouse glass), both `// requires: sereneseasons`, moved from `kubejs/server_scripts/tags/` (those files are left
holding a one-line pointer, as CB's moved files were). `global.CAL.recipes(fn)` writes `creativecalendar:` recipe ids;
Calendar has no recipes yet. Server scripts load from the pack folder on `/reload`; the startup script needs a rebuild
and restart.

## 5. Move list (2026-11-01)

| What | From | To |
|---|---|---|
| 10 classes | `PM/time/` | `creativecalendar/time/` |
| 3 classes | `PM/seasons/` | `creativecalendar/seasons/` |
| `WthitCropSeasons` | `PM/compat/` | `creativecalendar/compat/` (Interface row showing only Calendar data, creative_split.md 2.4) |
| 18 mixins (10 common: CropSeasonGrowHook, SereneSeasonsMeltThrottle, SereneSeasonsClock, SereneSeasonsTimeSkip, BetterDaysConfig, BetterDaysTimePause, ServerLevelTimePause, SeasonBiomeConfig, SeasonHooksTypes, SeasonFertility; 8 client: SereneSeasonsClientClock, XaeroTimeInfo, SeasonHooksClient, SeasonRainColumn, SeasonColorUtil, SeasonHudHelper, SeasonHudCurrentSeason, PrettyRainSeason) | `PM/mixin/`, `creativeengineering.mixins.json` | `creativecalendar/mixin/`, `creativecalendar.mixins.json` |
| Config sections and keys (4.3) | `CEConfig` | `CalendarConfig` |
| Registrations | `CreativeEngineering.java` 225-231 | `CreativeCalendar` |
| WTHIT plugin entry, 31 lang keys | Creative Common resources | Calendar resources |
| 2 server scripts | `kubejs/server_scripts/tags/` | `kubejs/data/creativecalendar/kubejs/sereneseasons/` |

**Doubtful rows, decided in this carve:**

- `IEConcreteSetTimeMixin` (listed "check" in 2): **stays in Creative Common** (Engineering later). It lowers IE liquid
  concrete's set time from 32 to 30 s for the JEI Concrete Hardening tab and reads no `[time]` value; the earlier brief's
  "tied to day length" reason does not hold.
- `CampfireRain` and `campfire/`: **stay** (owner 7.6: Compat).
- `SeasonedItemModelMixin`: **stays** (seasonings, food).
- `server_scripts/_lib/dump_crop_growth.js`: dev dump, Devtools' row.
- The pack data files `crop_seasons.json`, `season_types.json`, `biome_traits.json` stay in
  `kubejs/generation_scripts/worldgen/` (read at runtime from the game folder, shipped by `build_deploy.py` as before).
- Sweep B named the Dirty Stuff id `thedirtystuff`; the real id is `the_dirty_stuff` (the gate uses that).

**Not moved, still correct:** the third-party configs the push writes (`betterdays-common.toml`, the world's
`sereneseasons-server.toml`, `seasonhud-server.toml`); `config/sereneseasons/fertility.toml`; Vinery's own
`vinery-common.toml`.

## 6. Tests

Scratch server: SQ-CAL-01 to -07 and client CQ-CAL-08 in `scratch_queue.md` (removed 2026-12-01) (section "SQ-CAL").
The moved features keep their own suites: TI- ([time.md](time.md)), WE- ([weather.md](weather.md)), CR-89 to CR-97
([crops.md](crops.md)), SQ-TD and SQ-CS. In game (after install):

- [ ] **CAL-01 Mod list:** "Creative Calendar" is listed; Creative Delight and Creative Brewing name it as a dependency.
- [ ] **CAL-02 Old world:** the season, day and wine ages of an existing world are where they were; `/ccaltime date` agrees
  with SeasonHUD.
- [ ] **CAL-03 Config:** `config/creativecalendar-common.toml` holds the sections of 4.3 with the values from before; no
  `[time]`, `[seasons]` or `[crop_seasons]` left in `creativeengineering-common.toml`, and on a copy of the server's old CE file an edited
  `[time.day] dayMinutes` lands in the new file (`moved edited values` line);
  editing `[time.day] dayMinutes` in Create's Configs screen pushes again (`[time]` lines in latest.log).
- [ ] **CAL-04 Log:** latest.log has `[creativecalendar] time, seasons and crop seasons loaded`; startup.log lists
  `creativecalendar` before `creativedelight` and `creativebrewing`.

## 7. Install (game closed)

All four in one go (a new Creative Common without the Calendar jar loses `/ccaltime` and the seasons; the old Creative Common with it
applies every season mixin twice): `./gradlew :creativeCommon:installToMods :creativeCalendar:installToMods
:creativeDelight:installToMods :creativeBrewing:installToMods --offline`. The dedicated server (CreEngServer) needs
the same four jars at the next deploy. Calendar's `creativeengineering` range `[1.1.04,)` cannot tell the old Creative Common
1.1.04 from the new one: raise it with the next Creative Common version bump (8, Q1).

## 8. Open questions

| # | Question | Recommendation |
|---|---|---|
| Q1 | Creative Common's version: the carve leaves it at 1.1.04 | Bump with the wave-1 commit and set Calendar's range to that version, so an old Creative Common beside Calendar refuses to load instead of doubling the mixins |
| Q2 | Calendar's `creativecompat` dependency | Added when Compat is carved (creative_split.md 7.6) |
| Q3 | License audit for publishing (Q7: CB's chain) | Calendar is all own code (GPLv3); no donor files, no ARR content |

## 9. History

- 2026-10-31: reserved (owner); WineTime marked; inventory from names only.
- 2026-11-01: carved (creative_split.md 7.6 wave 1): 13 classes, `WthitCropSeasons`, 18 mixins, 3 config sections and 3
  keys, 2 server scripts, 31 lang keys and the WTHIT entry moved; CD and CB require Calendar; Vinery's `PackTime` calls
  it directly. Creative Common, Calendar, CD and CB compile; SQ-CAL rows queued; not installed.

Lines moved out of code comments (2026-11-17, plan_rules_fixes.md section 17):

- 2026-10-30: Greenhouse rule (owner, 2026-10-30): a greenhouse removes season fertility (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/seasons/CropSeasons.java)
- 2026-11-01: Every section moved from creativeengineering-common.toml on 2026-11-01 with its keys and comments unchanged (rule 3.3 of creative_split.md): {@code [seasons]}, {@code [crop_seasons]}, {@code [time]} (with {@code .day}, {@code .seasons}, {@code .wine}, {@code .wine.boosts}), and the two keys of other sections that only Calendar reads, kept under their old section names: {@code [perf] seasonsMeltIntervalTicks} and {@code [wthit] cropSeasons} / {@code cropOutOfSeason} (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/CalendarConfig.java)
- 2026-11-01: Creative Calendar (feature_writeup/creative_calendar.md 4.4); moved from kubejs/server_scripts/tags/ on 2026-11-01 (kubejs/data/creativecalendar/kubejs/sereneseasons/cropseasontags.js)
- 2026-11-01: Creative Calendar (feature_writeup/creative_calendar.md 4.4); moved from kubejs/server_scripts/tags/ on 2026-11-01 (kubejs/data/creativecalendar/kubejs/sereneseasons/seasontags.js)
- 2026-11-01: Creative Calendar (feature_writeup/creative_calendar.md): moved here from Creative Common's time/ package on 2026-11-01 with the rest of [time]; the class name and getters are the contract with the Vinery port's PackTime (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/time/WineTime.java)
- 2026-11-01: creativeCalendar: Creative Calendar (mod id creativecalendar, feature_writeup/creative_calendar.md), carved out of Creative Common on 2026-11-01 (development/creativeCalendar/build.gradle)
- 2026-11-01: Creative Calendar (feature_writeup/creative_calendar.md): the pack's calendar, day and night length, seasons, season types by biome and crop seasons, carved out of Creative Common on 2026-11-01 (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/CreativeCalendar.java)
- 2026-11-02: Adding every forward client step instead (before 2026-11-02) counted a jump twice when it came with its sync ({@code /ccaltime date}, /time add): the server's value already held it, and Better Days then glides the client's time of day up to the new one, adding it again (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/mixin/SereneSeasonsClientClockMixin.java)
- 2026-11-02: LoadingModList, not ModList: IW builds its grass block in vanilla bootstrap, before ModList exists (boot crash 2026-11-02, r1102b) (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/seasons/GrassSeasonHook.java)
- 2026-11-07: Xaero's World Map calls the resolver up to 9 times per map pixel and chunk meshing once per tinted block; on 2026-11-07 that was about 6% of the render thread (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/seasons/SeasonAnswers.java)
- 2026-11-10: The namespace of every tag this mod keys (its own mod id since 2026-11-10) (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/CreativeCalendar.java)
- 2026-11-10: Tags (season types, snow seasons, crop seasons) are under this jar's own namespace ({@link #NAMESPACE}) since 2026-11-10 (namespace_move.md step 6); they were {@code creativeengineering:} until then (development/creativeCalendar/src/main/java/com/SaintAlfonzo/creativecalendar/CreativeCalendar.java)
- 2026-11-17: [seasons], [crop_seasons], [time] config, WineTime and the season tags moved into Creative Calendar from Creative Common (CalendarConfig, WineTime)


## 10. License audit (2026-11-04, plan_cb_publish.md Step 2)

`creativecalendar-1.0.0.jar` (23:34): 65 classes, 25 mixins (Serene Seasons, Better Days, IW, Botania, Vinery, Vintage,
Xaero, SeasonHUD, Pretty Rain, Cool Rain), 4 scripts, lang, `waila_plugins.json`. No textures, no `@Overwrite`, no shaded
library, no copied-code markers. mods.toml `GPL-3.0-only`, `creativecalendar-LICENSE.txt` present. Verdict OK: Q3 "all
own code" holds against the built jar. Summary row in [creative_brewing.md](creative_brewing.md) 9.2.
- 2026-11-17 (plan_rules_fixes.md P3b, 12f): `VintageLushGrassSeasonMixin` deleted (Vintage Delight's lush grass in
  Creative Delight calls `GrassSeasonHook.refuse` itself); `time.DateMoves`: jars register a listener that
  `/ccaltime date` calls on a backward move; the Vinery class-name fallback stays until the Vinery port registers
  (Creative Brewing, P3c). Queue SQ-PST-10c.
- 2026-11-17: `CalendarConfigMigration` deleted (design_rules V-07): a fresh `creativecalendar-common.toml` now takes
  `[seasons]`, `[crop_seasons]`, `[time]`, `[perf]` and `[wthit]` from `creativeengineering-common.toml` through Common's
  `ConfigRename.carrySections` (Forge's correction drops the other `[perf]` and `[wthit]` keys). The old file is no longer
  stripped and an existing Calendar file is no longer patched.

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-CAL-02 PASS (calendar toml sections present, no calendar sections in the CE common toml); SQ-CAL-03 PASS (pack order lists creativecalendar before creativedelight and creativebrewing).
