# weather-by-biome

> Season types for Serene Seasons (arid/frozen/dry/tropical/temperate/adaptive) in Creative Common seasons/SeasonTypes; tagged biomes override SS blacklist (oceans); weather.md (WE-) + weather_by_biome.md

Moved from agent memory 2026-11-16 (last edited there 2026-10-09). Repo status docs win over any status line here.

Built 2026-10-08. Writeup `feature_writeup/weather.md` (WE-01..17, all pending), generated catalog `feature_writeup/weather_by_biome.md` via `python3 tools/gen_weather_table.py` (generators.json `weather_by_biome`; exit 1 on bad season_types.json).

- Lists: `kubejs/generation_scripts/worldgen/season_types.json` -> `kubejs/server_scripts/tags/seasontags.js` -> biome tags `creativeengineering:seasons/{arid,frozen,dry,tropical,temperate,adaptive}`.
- 2026-10-09 user decisions: **dry** = every savanna + hot dry grasslands (arid_highlands, shrublands, brushland, savanna_badlands), rain Mid Wet only (SS default for savanna; the 2026-10-08 3-wet-season rule is gone). **temperate** tag = SS offset even above 0.8 (redirect Biome.getBaseTemperature m_47554_): temperate_highlands, ocean, cold ocean. painted_mountains arid. Oceans tagged (frozen->frozen, warm/lukewarm->tropical, my call for lukewarm/ocean) and `enablesSeasonalEffects` returns true for any tagged biome. Ocean ice: only frozen-tagged oceans freeze (owner, 2026-10-09); others answer shouldFreezeWarmEnoughToRainHook with vanilla temp (oceanIce inject). Mountains: rocky_mountains frozen, stony/volcanic peaks + crater tropical. Jar present in mods/ 2026-10-09. Scratch probe 6.3 green. weather.md 4.1 mountain neighbors (grid sample), 4.2 rain frequency (SS cuts dry spell by temperate season: winter 43% raining, spring 25%, summer/autumn 16%), 4.3 cold non-frozen biomes + generation snow.
- **Pretty Rain (particlerain) replaces the vanilla weather renderer** (cancels renderSnowAndRain/tickRain at HEAD), so SS + our renderer mixins never draw anything; it reads raw Biome.getPrecipitation. 2026-10-09: PrettyRainSeasonMixin (@Pseudo, client) redirects both reads to SeasonTypes.precipitationAt. Any render-side weather fix must go through precipitationAt, not just LevelRenderer. Jar built 2026-10-09 22:28, not in mods/; WE-24.
- Scratch-server gotchas: Biome.getTemperature is cached by position, so probe each biome at its own pos; remove DistantHorizons from scratch mods before generating chunks (server-side LOD building -> GC thrash at 6G).
- Code: Creative Common `seasons/SeasonTypes.java` + 8 `Season*Mixin` (3 common on SS BiomeConfig/SeasonHooks/ModFertility, 5 client: SeasonHooks renderer, LevelRenderer column recorder (SRG names), SeasonColorUtil, SeasonHUD ForgeSeasonHelper + CurrentSeason). CEConfig `[seasons] enabled, adaptiveRadius`.
- Root causes it fixes: SS tropical = list OR base > 0.8 (deserts were tropical, Mid Wet rained regardless of declared NONE); rivers 0.5 (incl. terralith:warm_river, hot band only, not in #is_river) snowed next to jungles/deserts.
- SS renderer method getLevelRendererPrecipitation gets no pos and is @OnlyIn(CLIENT) -> client mixin list; position recorded via redirect of MutableBlockPos.set in renderSnowAndRain (can't redirect getBiome there: SS already does).
- Scratch-server probe (zz_season_probe.js in scratchpad srv only) confirmed server side; client (render, tint, HUD) checks: feature_writeup/weather.md. `Level.isRaining()` needs rain level ramped: set weather, wait, then probe.

Follows memory `feature-writeup-pattern`; mixin conventions in [creative-common-coremod](creative-common-coremod.md); scratch boot per memory `scratch-server-verify`.

**2026-10-11 snow line + snow seasons (weather.md 3.4, WE-26..31):** `SeasonTypes.applySnowRules` at RETURN of SS `getBiomeTemperature(Level,...)` (SeasonHooksTypesMixin): below CEConfig `[seasons] snowLineMinY` (500) a sub-0.15 column reads 0.15 if the same column at y80 rains (asks SS again at pos.atY(80); Biome.getTemperature(BlockPos) is private in 1.19.2, no AT in Creative Common), and biomes in tag `creativeengineering:snow/no_<sub_season>` read 0.15 (whitelisted dims only). Frozen skipped. Data: season_types.json `snow_seasons` {biome: [sub-season or season names]} ([] = never) -> seasontags.js. Set: ocean + deep_ocean ["winter"], skylands_summer []. Generator models both; weather_by_biome.md 2.8 = biomes still snowing outside winter (31; user to pick). Pretty Rain `cloudHeight` 191 -> 500 (spawn y clamp; above ~y201 particles died on tick 1 via removeIfOOB; perf = same as ground rain, capped 1500).

**2026-10-11 later (user's picks, weather.md 3.4, WE-26..36):** new type `cold` (21 biomes incl. cold/deep cold ocean moved from temperate; snow exactly LAu..ESp via `SeasonTypes.seasonTemperature` cap 0.1 / floor 0.15). Rest of the old 2.8 list -> `snow_seasons` ["winter"] (meadow, basalt_cliffs, blooming_plateau, granite_cliffs, lush_valley, valley_clearing, white_cliffs, forested_highlands — forested_highlands assumed, user said "highlands"). Permanent seasons `permanent_spring|summer|autumn|winter` = the 4 skylands: no offset; winter = frozen but HUD "Winter"; summer never snows; spring/autumn year split Early 1/4, Mid 1/2, Late 1/4 with the snowy quarter on the WORLD's winter (spring year starts at world EWi, autumn at world ESp) so temperature reads it from SubSeason alone. HUD via hudTypeAt in SeasonHudHelperMixin, tint by re-calling SeasonColorUtil with own sub-season, crops via ISeasonState.getSeason redirect. Snow line now `snowLineY` 320 (renamed from snowLineMinY): above it temperate/cold always snow (height gauge). Pretty Rain cloudHeight 350; Rubidium Extra cloud_height 350 — but visible clouds are Distant Horizons' (vanilla clouds off; DH CloudRenderHandler puts them at maxHeight+200 = y520 each frame). Server sub_season_duration is 10 (single-player 8).

**2026-10-11 end:** forested_highlands -> cold (22). `DhCloudHeightMixin` (client, @Pseudo, require 1): redirects ILevelWrapper.getMaxHeight in DH CloudRenderHandler.preRender to vanilla cloud height - 200, so DH clouds follow Rubidium Extra cloud_height (350). DH jar copied to creativeCommon/libs for compile. Not run in game (WE-36).

## Gotcha: solid blocks never see the sky (2026-11-21)

Serene Seasons' `underground_fertility_level` (32 in this pack) makes a position below it neutral when
`level.canSeeSky(pos)` is false. A solid block (grass block, any full-cube spreader) never sees the sky at its own
position, so a season check on the block itself is neutral below y 32, including every superflat scratch pad (y -61).
Read seasons for spreading blocks one block up (`CropSeasons.refuseSpread` does since plan_scratch_findings_1121 F2).

## Rain or snow moved to Creative Atmosphere (2026-12-13, CS-197, `temperature #117`)

The snow line, the y80 rule, `snow_seasons` and the `HeightSnow` hook are gone from Creative Atmosphere. Creative
Elements' `temperature/Precipitation` sits at RETURN of Serene Seasons' `getBiomeTemperature(Level, ...)`
(`SereneSeasonsPrecipitationMixin`; Calendar's HEAD inject still resolves rivers and beaches first) and clamps to 0.1
(snow) or 0.15 (rain), so the renderer, Pretty Rain, Cool Rain, snow layers, ice and melting all follow it. The pit
floor is a HEAD inject on `isRainingAtHook` and on Calendar's `SeasonTypes.precipitationAt` (`CalendarPrecipitationMixin`).
Pretty Rain passes the particle position, so the snowline shows in the air above the ground. The client uses the
server's numbers from TempSync message 6 (cleared on logout). An Elements jar older than this Calendar crashes at load
(`setHeightSnow` gone): install both together.

## The weather table runs the Elements rule (2026-12-13, CS-210)

`tools/gen_weather_table.py` no longer models rain or snow from Serene Seasons temperatures where Creative Atmosphere
decides (season-typed biomes, the extreme cold tag, listed cave biomes). It compiles
`tools/temperature_test/.../PrecipTable.java` against `development/creativeAtmosphere/build/classes` and runs
`TempCurves.precipSnows` (the method `Precipitation.snows` calls) over 4 years from a new world with the numbers of
`config/creativeatmosphere-common.toml`, so a rule change shows only after `:creativeAtmosphere:compileJava` (the
generator warns when `Temp*.java` is newer than the classes). Cells `sNN` = snow NN% of storm time (mostly night: cold
shoulder seasons and temperate Early/Late Winter cross 25 with the night offset). Whether anything falls (season rain
rule, declared none) and untagged biomes are still restated in Python. `tools/test_temperature.sh` checks the harness
(frozen always snow, tropical never, fixed snowlines).
