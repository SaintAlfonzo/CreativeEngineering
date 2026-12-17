<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Environment: merge question, precipitation inputs, fluctuation cases, LowOnFire art (2026-12-13)

**Type:** design doc ([layout.md](todo/layout.md) type d). Analysis for owner decisions before code is written;
nothing here is built. Owner 2026-12-13: merge, as Creative Atmosphere; the merge is tracked in
[plan_creative_atmosphere.md](plan_creative_atmosphere.md) section 14. Asked in the owner's CS-196 to CS-199 answers
([orchestration_2026-12-13.md](testing/orchestration_2026-12-13.md) Log, 2026-12-13). Rows: `temperature #65`, `#66`,
`#107`, `#108` (season model), `#73` (soul fire). Rulings live in [plan_cold_sweat.md](plan_cold_sweat.md) 11.x; open
items in [plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md). Code read at commit `0b345f3d8` (analysis lane,
2026-12-13); line numbers below are from that commit.

Sections: 1 merge of Creative Calendar and Creative Elements; 2 every input that decides rain or snow today and what
the CS-197 redesign does with it; 3 CS-196 cases at fluctuation share 0.25
([fluctuation_cases.csv](cold_sweat/fluctuation_cases.csv)); 4 LowOnFire fire against vanilla
([lowonfire_vs_vanilla.png](cold_sweat/cs183/lowonfire_vs_vanilla.png)).

---

## 1. Merging Creative Calendar and Creative Elements into "Creative Environment"

### 1.1 What each jar owns today

| | Creative Calendar (`creativecalendar`) | Creative Elements (`creativeelements`) |
|---|---|---|
| Java | 49 files, about 4,400 lines: `time/` (calendar date, time pause, presets, `/ccaltime`, Vinery wine time), `seasons/` (season types, crop seasons, grass hook, fungal sky), `compat/`, 27 mixins | 275 files, about 30,000 lines: `temperature/` (73 files, 12,000 lines), `surface/` (61 files, 7,800 lines: BlockRunner, pass-through), `itemphysic/`, `melting/`, `gravity/`, `shrapnel/`, `glass/`, `mobs/` (witch hats), 95 mixins |
| Jar | 176 KB, version 1.0.0 | 1,188 KB, version 1.0.0 |
| Registry ids | none (no DeferredRegister) | items, blocks, entities, mob effects, menus (62 `creativeelements:` ids in Creative Common's dicts) |
| Saved state | level data `creativeengineering_season_clock` (not mod-id based) | 30 `creativeelements:` NBT and persistent-data keys (wetness, wet temperature, fridge time, mob temperature, soul sprout), capability `creativecompat:pass_counts`, chunk surface heights in chunk NBT |
| Config | `creativecalendar-common.toml` | `creativeelements-common.toml`, `creativeelements-client.toml` |
| Scripts | `kubejs/data/creativecalendar/kubejs/` (season and crop season tags), startup `cal_core.js` | `kubejs/data/creativeelements/kubejs/` (12 scripts), startup tree |
| Required deps | Forge, Creative Common, Creative Compat, Serene Seasons | the same plus **Creative Calendar** and **GeckoLib 3** (mandatory); 20 optional |
| Tags it owns | `creativecalendar:seasons/*`, `snow/no_*`, `crop_seasons/*` (biome and item tags) | `creativeelements:clothing/*`, item and block tags; many ids still `creativecompat:` from the split |

Who depends on whom (mods.toml and imports):
- Creative Delight requires Calendar (mandatory) and uses Elements optionally (salt melting, powdered sugar). Members
  Vintage Delight (`LushGrassBlock` -> `GrassSeasonHook`) and Salt (reflection on `melting/Melting`) reach in.
- Creative Brewing requires Calendar (mandatory): Vinery `PackTime` imports `DateMoves`, `WineTime`;
  `SpreadableGrassSlabBlock` imports `GrassSeasonHook`. Brewin' finds Elements' `BlockHeat` by reflection.
- Creative Elements requires Calendar: `SeasonTypes.setHeightSnow` (the height snow hook), `SeasonTypes.tagged`,
  `resolve`, `precipitationAt`.
- Creative Devtools uses both optionally (`TestJudges` reflects on `SeasonTypes`; benches and dumps on Elements).
- Creative Worldgen names `creativeelements:clothing/warm_*` item tags (`FrozenCorpse`).
- Pack scripts: `kubejs/server_scripts/tags/seasontags.js`, `cropseasontags.js`, Compat's `_compat_core.js`,
  Loot's `07_rules.js`, Devtools dumps.

### 1.2 Duplication between the two

- **Two climate models.** Calendar's `SeasonTypes.Type` (10 values) and the Serene Seasons float temperature with the
  0.15 rain threshold (`SeasonTypes.seasonTemperature`, SeasonTypes.java:276) beside Elements' `TempCurves.Climate`
  (the same 10 plus extreme cold and seasonless) and the 0 to 100 scale (TempParams.java:32-47). Cold biomes snow Late
  Autumn to Early Spring in both, written twice (`COLD_SNOW` and `TempParams.cold`).
- **The snow decision is split across jars.** Calendar's `applySnowRules` (SeasonTypes.java:396) runs inside every
  Serene Seasons temperature read and calls back into Elements through the `HeightSnow` interface
  (`WorldTemperature.heightSnows`, WorldTemperature.java:197). Calendar still carries its own snow line
  (`snowLineY`) and the y80 rule, both dead while Elements is loaded, which it always is.
- **Weather and melt handlers mixed from both sides.** Calendar mixes into Serene Seasons' `RandomUpdateHandler`
  (`SereneSeasonsMeltThrottleMixin`, `SereneSeasonsSrmMeltMixin`); Elements mixes into the same class
  (`SereneSeasonsWinterThunderMixin`) and into Snow! Real Magic's tick (`SrmWorldTickMixin`). Melting lives in
  Elements, the season melt throttle in Calendar.
- **Fake optionality.** Elements reads Calendar's tags by id "so Calendar stays optional" (`SnowHeights`), yet requires
  Calendar in mods.toml since temperature phase 2.

### 1.3 Positives of a merge

1. One owner for season, weather, temperature and snow: the `HeightSnow` cross-jar hook, the dead snow line and y80
   rule, and the second climate enum go away. The CS-197 one-bool rule becomes one function in one jar.
2. One jar to install instead of two that must match (Elements fails to load against a Calendar without the hook).
3. Both already always ship together; the split buys nothing at run time.
4. One mixin plugin and one config file for every Serene Seasons and Snow! Real Magic mixin, so two jars no longer
   mix into the same Serene Seasons class.
5. Calendar has no registry ids, so folding Calendar into Elements needs no swap list.

### 1.4 Negatives of a merge

1. **Creative Delight and Creative Brewing would require the big jar.** Today they need only the 176 KB Calendar
   (crop seasons, grass hook, wine time). After a merge they need the 1.2 MB environment jar and, through it,
   GeckoLib 3 (mandatory in Elements). A pack or player that wants the food mods without temperature loses that.
2. **The name only half fits.** About half of Elements is not environment: walking surfaces (BlockRunner), item
   physics, shrapnel, gravity, glass, witch hats. Calendar's time features (time pause, Better Days, Xaero clock,
   wine time) are not environment either.
3. **A new mod id costs saves** (ids follow the owning mod, memory note `ids-follow-owning-mod`). Renaming to
   `creativeenvironment` moves 62 registry ids (swap list in `data/creativeenvironment/swaps/`), 30 NBT and
   persistent-data keys (SwapRemapper does not touch these; each needs a read-old-key-once migration or players lose
   wetness, mob temperature, fridge timers), the network channels (`creativeelements:temperature`, `:surface`),
   WTHIT option ids (players' toggles reset), the `creativeelements:clothing/*` tags read by Worldgen, the script
   folder `data/creativeelements/kubejs/`, and both config files (a `MovedKeys` carry from two old files).
4. **Build and check cost.** Every Calendar change then rebuilds and checks the 30,000-line jar; the `impl` Stop hook
   runs heavier checks on every Calendar edit. Headless tests (`test_temperature.sh`, `test_melting.sh`,
   `test_passthrough.sh`, `test_snow_drifts.sh`) gain Calendar classes on their classpath.
5. **Release churn.** Delight and Brewing mods.toml dependencies change, `publish_readiness` and license rows for one
   jar replace two, changelog bullets, and the deploy payload drops a jar (players must delete `creativecalendar`).
6. **Timing.** A Creative Elements agent is building CS-197 now; a merge in parallel collides with that work.

Naming rule: `creativeenvironment` meets it (no underscore; memory note `creative-mod-naming`). Package
`com.SaintAlfonzo.creativeenvironment`, config `creativeenvironment-common.toml`, script folder `creativeenvironment`.

### 1.5 Recommendation

Do not merge now. **Redraw the boundary instead**, which gets most of positives 1 and 4 without negatives 1 to 5:

- Calendar keeps what the food mods need: time, date, season types (`tagged`, `resolve`), crop seasons, grass and
  fertility hooks, HUD and client clock.
- Every rule that turns a season into weather, temperature or snow moves to Elements as part of the CS-197 build:
  `applySnowRules` becomes one call into Elements (or Elements mixes into `SeasonHooks.getBiomeTemperature` itself),
  Calendar's `snowLineY`, y80 rule and `seasonTemperature` snow caps are retired, and the two Serene Seasons
  `RandomUpdateHandler` melt mixins move next to `SereneSeasonsWinterThunderMixin`.

Revisit a full merge at a release boundary only if the owner wants one jar badly enough to accept negatives 1 and 3.

### 1.6 Rough step list if the owner still wants the merge (nothing built)

1. Finish CS-197 first; wait for no Elements agent to hold the code slot.
2. Choose the id: keep `creativeelements` with display name "Creative Environment" (no save impact; id and name
   differ), or `creativeenvironment` (clean name; swap list and NBT migration).
3. Move `creativecalendar` packages under the Elements tree; keep tag namespaces `creativecalendar:` (tags are not
   saved), keep the season clock level data name.
4. Merge mixin configs and plugins; carry `creativecalendar-common.toml` keys with `MovedKeys`.
5. Change Delight and Brewing mods.toml and gradle `compileOnly` to the merged project; Vinery and Vintage Delight
   imports follow the package move.
6. With a new id: swap list for every registry id, a one-time read of each old NBT key, channel and WTHIT id
   renames, script folder move, Worldgen tag ids, `id_owner_lint` update.
7. Retire the Calendar jar in `build_deploy.py`, publish readiness and license rows; changelog bullet.
8. Full headless checks, then a scratch server with an old save (season clock, wetness and crops carry over).

---

## 2. Precipitation inputs (CS-197)

The owner's model: rain or snow is one bool from the biome's season type + time of day + season gradient + day
fluctuation, for all ground above y48 up to the first height snowline; height temperature never decides snow.
Owner's question: "am I missing any world temp effects that would affect rain? I don't think biome directly affects
rain/snow, I think it's totally determined by the season of the biome."

Short answer: the season type covers most of it, but the **biome itself still decides "nothing"** (its declared
precipitation and the season rain rule), a few per-biome snow exceptions exist, and the model leaves some places
undefined (below y48, above the snowline, untagged biomes, other dimensions, the client).

### 2.1 Every input today, with its code path and what the redesign does

Whether anything falls at all (the level's weather):

| # | Input | Code path | Redesign |
|---|---|---|---|
| W1 | Level rain and thunder state | `Level.isRaining`, `getRainLevel`, `getThunderLevel` | keep (decides when, not what) |
| W2 | Serene Seasons weather frequency | `RandomUpdateHandler.adjustWeatherFrequency` (decompiled): winter caps clear time and stops thunder, spring more rain, summer more thunder | keep; Elements' `SereneSeasonsWinterThunderMixin` already keeps winter thunder (`[snow] winterThunder`) |
| W3 | Sky access | `SeasonHooks.isRainingAtHook`: `canSeeSky` and the MOTION_BLOCKING heightmap | keep |

Whether this column gets rain/snow or nothing:

| # | Input | Code path | Redesign |
|---|---|---|---|
| N1 | **Biome's declared precipitation** (1.19.2 `Biome.getPrecipitation`: NONE, RAIN, SNOW) | read by `SeasonHooks.getLevelRendererPrecipitation`, `isRainingAtHook`, Calendar `precipitationAt` (SeasonTypes.java:532), Elements `SrmSnowfall` (line 58) | **not in the owner's model.** NONE biomes: desert, savannas, badlands, 10 Terralith arid, 7 Terralith dry, `terralith:gravel_desert` (frozen-tagged but NONE: never snows). Proposed: keep NONE as "nothing" except where the season rain rule overrides it (N2) |
| N2 | Season rain rule | `SeasonHooks.shouldRainInBiomeInSeason` + Calendar `typedRain` (SeasonHooksTypesMixin.java:71-78): arid and fungal never; dry only Mid Wet; tropical never Mid Dry, always Mid Wet (even a NONE biome); others the biome's declaration | keep (it is season-type driven, as the owner says) |
| N3 | Seasonal-effects switch | `BiomeConfig.enablesSeasonalEffects` (Calendar: every tagged biome yes); untagged and blacklisted biomes use vanilla rules (`isRainingAtHook` first branch) | covered once the season bool applies to every overworld biome; see gap G3 |
| N4 | Dimension whitelist | `ServerConfig.isDimensionWhitelisted`: overworld only; Nether and End biomes are NONE | keep vanilla (gap G5) |

Rain or snow:

| # | Input | Code path | Redesign |
|---|---|---|---|
| S1 | Vanilla temperature and the 0.15 threshold | `Biome.warmEnoughToRain` / `coldEnoughToSnow`; `getHeightAdjustedTemperature`: base + temperature modifier, above y80 minus `(noise*8 + y - 80) * 0.05 / 40` (noise at x/8, z/8) | replace (height and its noise never decide) |
| S2 | Frozen temperature modifier | `Biome.TemperatureModifier.FROZEN`: frozen oceans get 0.2 patches by two noises | replace; frozen oceans are frozen-tagged, so "always snow" (Calendar caps them at 0.1 today too) |
| S3 | Serene Seasons seasonal offset | `SeasonHooks.getBiomeTemperatureInSeason`: -0.1 Late Spring and Early Autumn, -0.2 Mid Spring and Mid Autumn, -0.4 Early Spring and Late Autumn, -0.8 winter, only base <= 0.8 and not tropical (Calendar: temperate and cold capped at 0.8, arid, frozen and permanent skipped) | replace by the season values (`TempParams.temperate`, `cold`) |
| S4 | Calendar season caps | `SeasonTypes.seasonTemperature` (SeasonTypes.java:276): frozen and permanent winter <= 0.1, cold snows Late Autumn to Early Spring, permanent spring/autumn snow in world winter, permanent summer never | replace (the same facts are in `TempParams`) |
| S5 | Calendar snow line and y80 rule | `applySnowRules` (SeasonTypes.java:396-418): with no Elements hook, at or above `snowLineY` (320) temperate always snows; a column warm enough at y80 rains all the way up | drop (dead while Elements is loaded) |
| S6 | **Per-biome snow seasons** | `creativecalendar:snow/no_<sub_season>` tags from `season_types.json` `snow_seasons`: ocean, deep ocean, meadow and six Terralith cliffs and valleys snow in winter only | **not in the owner's model** (biome, not season type). Proposed: drop; temperate values already snow only in winter, so the tags mostly matter for the old vanilla-temperature model. Keeping them stops the rare early-spring night snow in those biomes |
| S7 | Elements height snow hook | `WorldTemperature.heightSnows` -> `TempCurves.snows` (TempCurves.java:318-326): lowered season value + height offset + time of day <= 25 | replace by the one bool (height removed) |
| S8 | Snow line region and snow-season lowering | `TempParams` regionY 48, regionTopY 64, regionSnowValue 25 (TempParams.java:89-90); `TempCurves.regionValues`, `snowCap` | keep the lowering as part of "the season value": it is what makes temperate winter (chilly, 32.5) snow at noon (25). See gap G7 |
| S9 | Time of day | `TempCurves.timeOffset` (-15 at midnight, flat quarters) and the night lead (`nightLeadDays` 1) | keep |
| S10 | Gradient | `TempCurves.blended`, `dayPos` (once a day), `gradientDays` 3 | keep |
| S11 | Day fluctuation | `TempCurves.fluctuationLimit`, `fluctuationPick` (seeded by the half-day, same on both sides); never lifts a snow-season value past 25 | keep, share 0.25 (CS-196) |
| S12 | River and beach resolution | `SeasonTypes.resolve` (ring vote for the land biome) in `getBiomeTemperature` and `isRainingAtHook` | keep (it maps a biome to its season type) |
| S13 | Untagged or extreme climates | `WorldTemperature.climate`: `creativecompat:snow_height/frozen` tag -> extreme cold 5 (always snow); no season type -> seasonless 50 (never snows below about y300 today) | keep, but see gap G3 |

What reads the decision (they follow it automatically; no own temperature):

| # | Consumer | Code path | Redesign |
|---|---|---|---|
| C1 | Client rain and snow rendering | Serene Seasons coremod on `LevelRenderer`, `SeasonRainColumnMixin` + `SeasonHooksClientMixin` (column), Pretty Rain and Cool Rain through `precipitationAt` | follows; see gap G6 |
| C2 | Snow layers and ice forming | vanilla `ServerLevel.tickChunk` hooks (`tickChunkColdEnoughToSnowHook`, `shouldFreezeWarmEnoughToRainHook`; oceans not frozen-tagged freeze by vanilla temperature, SeasonHooksTypesMixin.java:65) | follows; ocean ice stays on vanilla temperature |
| C3 | Snow! Real Magic accumulation | `SrmSnowfall` (pack tick, `[snow] ownSnowfall`): `ModUtil.coldEnoughToSnow` -> `SereneSeasonsCompat.coldEnoughToSnow` -> `SeasonHooks.getBiomeTemperature < 0.15`; natural height and storm peak from `SnowHeights` | follows; note G8 |
| C4 | Thunder | `SrmSnowfall`: thunder piles to the storm peak and drops SRM's falling snow where cold; `TempCurves.weather` cools the temperature (blizzard, thunder) | keep; weather offsets never decide snow, which already matches the model |
| C5 | Frostbitten Backport | no weather code; adds the ice caves biome (`frostbittenbackport:ice_caves`: precipitation snow, temperature 0.0, a cave biome) | no change (below y48) |
| C6 | Melting | Serene Seasons melt (`RandomUpdateHandler.meltInChunk`, throttled by Calendar), Elements `melting/` | follows (melt asks the same temperature) |

### 2.2 Gaps in the owner's model, each with a proposed handling

- **G1 Precipitation NONE biomes** (desert, savannas, badlands, Terralith arid and dry, `gravel_desert`). Biome does
  decide here. Proposed: NONE stays nothing; the tropical and dry Mid Wet override keeps making savannas rain.
- **G2 Always-snow biomes** (frozen, permanent winter, extreme cold tag). Their season value never rises above cold
  (17.5 and 5; fluctuation reaches 20.6 at most), so the bool already says snow. Proposed: no special case.
- **G3 Biomes without a season type**: vanilla `dripstone_caves`, `lush_caves`, `deep_dark`, `the_void`; Terralith
  `mountain_steppe`, `skylands` and the 14 `cave/*` biomes. Seasonless 50 never snows under the model, even on top of
  `mountain_steppe`. Proposed: tag `mountain_steppe` and `skylands` (cold or temperate), and let cave biomes take the
  surface biome's season type (as `WorldTemperature` already does below the underground line).
- **G4 Below y48.** The rule starts at y48, but an open pit, ravine or low basin below y48 with sky access still gets
  weather, and the biome there may be a cave biome. Proposed: apply the same bool all the way down (with the surface
  biome's season type), so there is no second rule; height never decides anyway.
- **G5 Nether, End and non-whitelisted dimensions.** Not seasonal; their biomes are NONE. Proposed: keep vanilla.
- **G6 Client side.** The client works out rain or snow per column itself, from its own `creativeelements-common.toml`
  (COMMON config, not synced; `TempSync` sends no season keys). A server with edited season keys would render rain
  where it snows. Proposed: send the season keys on join, or document that the files must match.
- **G7 "Season value" and the snow-season lowering.** Without the lowering (S8), temperate winter is chilly (32.5)
  and snows only at night. Proposed: keep it and say so in the rule ("in its snow season the value is at most 25").
- **G8 Above the first height snowline.** `TempCurves.snowLine` is the lowest y where the *coldest* season plus height
  is cold, capped at `regionTopY` 64; for cold biomes it is y64 itself. Read literally, "always snow above it" makes
  taiga snow in summer from y65. Proposed: define the height snowline from the *warmest* season (temperate about y362,
  cold y320, so only the very tallest peaks), or as a fixed per-climate y the owner picks.
- **G9 Per-biome snow seasons (S6).** Proposed above: drop.
- **G10 Snow piling ignores N1 and N2.** `SrmSnowfall` adds layers wherever it is cold and the level rains, without
  checking the biome's NONE or the season rule. Harmless today (NONE biomes are never cold). Proposed: no change, note
  it.
- **G11 Height still shows on the HUD.** At y160 in `terralith:alpine_highlands` a summer midnight reads 23.75 (cold)
  and it rains (section 3, row 7). This is the ruling working as asked; worth knowing before players report it.

---

## 3. CS-196 cases: day fluctuation share 0.25

Table: [fluctuation_cases.csv](cold_sweat/fluctuation_cases.csv), 528 rows: 11 biomes, 12 sub-seasons, the first and
the fifth day of each sub-season (day 1 sits in the gradient, day 5 on the plateau), noon and midnight. Worked out by a
scratch `javac` harness that calls the committed pure classes (`TempCurves`, `TempParams`, `TempScale` at
`0b345f3d8`) with `fluctuationShare = 0.25` (owner ruling; code default is still 0.45, TempParams.java:104).
Serene Seasons sub-season length 8 days (`configs_edited/server_config/sereneseasons-server.toml`). Not kept under
`tools/`: a one-off; the same numbers come from `TempCurves.overworld` and `seasonBase`.

Formulas used (all from the code): season value = `seasonBase` (TempCurves.java:270-305: gradient over 3 days each
side of a change, read once a day, night lead 1 day, snow-season lowering to 25 from y48); fluctuation limit =
0.25 x distance to the nearest neighboring season value or other level middle (TempCurves.java:244-253), never above
25 in a snow season (line 303); temperature = season value + height + time of day (`overworld`, lines 479-513, no
weather). The `precip_new_*` columns apply the CS-197 rule (season value + time of day <= 25, no height; NONE by N1 and
N2); `precip_built_no_fluct` is today's `TempCurves.snows` (with height).

Columns: `season_value` (no fluctuation), `fluct_limit`, `temp_no_fluct`, `temp_max_down`, `temp_max_up`, the three
levels, `precip_new_no_fluct`, `precip_new_max_down`, `precip_new_max_up`, `precip_built_no_fluct`.

Representative rows (temperature, level and new-rule precipitation as max down / none / max up):

| # | Biome, y | Sub-season, day, time | Season value | Limit | Temperature | Level | New rule | Built |
|---|---|---|---|---|---|---|---|---|
| 1 | plains, 64 | Early Winter, day 1, noon | 35.42 | 0.73 | 34.69 / 35.42 / 35.42 | chilly | rain | rain |
| 2 | plains, 64 | Early Winter, day 1, midnight | 31.25 | 0.31 | 15.94 / 16.25 / 16.25 | cold | snow | snow |
| 3 | plains, 64 | Mid Winter, day 5, noon | 25.00 | 1.88 | 23.13 / 25.00 / 25.00 | cold / chilly / chilly | snow | snow |
| 4 | plains, 64 | Mid Summer, day 5, noon | 67.50 | 3.75 | 63.75 / 67.50 / 71.25 | warm | rain | rain |
| 5 | taiga, 64 | Mid Spring, day 1, noon | 26.25 | 1.56 | 24.69 / 26.25 / 27.81 | cold / chilly / chilly | snow / rain / rain | rain |
| 6 | alpine highlands, 160 | Mid Spring, day 1, noon | 26.25 | 1.56 | 13.44 / 15.00 / 16.56 | cold | snow / rain / rain | snow |
| 7 | alpine highlands, 160 | Mid Summer, day 5, midnight | 50.00 | 4.38 | 19.38 / 23.75 / 28.13 | cold / cold / chilly | rain | snow |
| 8 | snowy plains, 64 | Mid Summer, day 5, noon | 17.50 | 3.13 | 14.38 / 17.50 / 20.63 | cold | snow | snow |
| 9 | jungle, 64 | Late Summer (Mid Dry), day 5, noon | 67.50 | 3.75 | 63.75 / 67.50 / 71.25 | warm | nothing | nothing |

Findings:
- At 0.25 the fluctuation flips rain and snow in only 2 of 528 cases (rows 5 and 6: day 1 of Mid Spring in cold
  biomes, inside the gradient); 0.45 gives the same 2. It changes the level in 84 cases (117 at 0.45).
- Temperate winter snows day and night at every fluctuation (rows 3): the snow-season cap holds the value at 25.
  The first winter day rains at noon and snows at midnight (rows 1, 2): the night lead.
- **Edge:** at exactly 25 the HUD reads chilly (levels use `< 25`) while it snows (`<= 25`; row 3). Proposed: snow at
  `< 25` with a cap of 24.9, or show cold at 25.
- Height no longer decides snow: `terralith:temperate_highlands` and `alpine_highlands` at y160 change from snow to
  rain in 11 and 13 of 48 cases (spring and summer nights; rows 6, 7).
- Tropical and dry biomes never come near snow (lowest 48.75); desert 64.38 to 85.63, never any precipitation.

---

## 4. CS-199: LowOnFire fire against the vanilla fire overlay

Sheet: [lowonfire_vs_vanilla.png](cold_sweat/cs183/lowonfire_vs_vanilla.png) (doc preview, plain PIL sheet,
nearest-neighbor x6, never shipped). Per frame, top to bottom: vanilla 1.19.2 `fire_1`, vanilla `fire_1` lowered
5 px, LowOnFire `fire_1`, a diff (grey same, yellow off by 1, red removed, green added), vanilla `fire_0` lowered
5 px. Source: `resourcepacks/LowOnFire v26.1§8.zip` (LowOnFire 1.2 by Haikis, the source row of
`soul_fire_overlay.png` in [sources.csv](texture_sources/sources.csv)); vanilla from the 1.19.2 client jar.

**Verdict: shifted vanilla pixels, not custom art.** LowOnFire's `fire_1` (the overlay Minecraft draws on screen
when burning) is vanilla `fire_1` moved down 5 px, frame by frame (all 32 frames, same frame order):
- Shape: in rows 0 to 14 every frame's opaque pixels match vanilla lowered 5 px exactly: 0 pixels added, 0 removed.
- Bottom row: row 15 is cleared in frames 0 to 30 (415 pixels removed in all); frame 31 keeps it.
- Color: of 1,903 opaque pixels, 919 are identical and 984 differ by exactly 1 in one or two RGB channels (all but
  2 a hair darker); 0 differ by more. No color outside vanilla's palette. That is re-save rounding, invisible.

Other files in the pack: `fire_0` is vanilla pixel for pixel (its `.mcmeta` only starts the animation at frame 16);
`fire_2` is a copy of vanilla `fire_1`, and the pack's five block fire models point at it, so placed fire keeps
full height while the overlay uses the lowered `fire_1`.

So the soul fire overlay (palette swap of LowOnFire `fire_1`) could equally be made from vanilla `soul_fire_1`
lowered 5 px with its bottom row cleared, with no third-party art in the chain; that would need the owner's choice of
tool (`scale_tex.py --canvas` with an anchor, or a new shift option in the texture tools) and a new sources.csv row.
