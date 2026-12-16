<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Atmosphere

**Type:** writeup of the mod (layout: [layout.md](todo/layout.md)). Written 2026-12-16 with the merge of Creative Calendar and
Creative Elements (row `creative-split #20`, ids `creative-split #5`; plan section 14 of
[plan_creative_atmosphere.md](plan_creative_atmosphere.md)). Row status stays in `todo.csv`.

## 0. At a glance

| | |
|---|---|
| Gradle project | `:creativeAtmosphere`, `development/creativeAtmosphere` |
| Mod id, package | `creativeatmosphere`, `com.SaintAlfonzo.creativeatmosphere` |
| Config | `config/creativeatmosphere-common.toml` (`CalendarConfig`'s sections, then `AtmosphereConfig`'s), `creativeatmosphere-client.toml` |
| Scripts | `kubejs/data/creativeatmosphere/kubejs/`, `kubejs/assets/creativeatmosphere/kubejs/`, startup in the jar (`global.CAL`) |
| Requires | Creative Common, Creative Compat, Serene Seasons |
| Required by | Creative Delight, Creative Brewing |
| Optional | GeckoLib (witch hats), Cold Sweat and every other mod a hook targets |

## 1. What it contains

| Part | Package | Writeup |
|---|---|---|
| Day length, seasons, season types, crop seasons, wine clock | `time/`, `seasons/`, `CalendarPart` | [creative_calendar.md](creative_calendar.md), [time.md](time.md), [weather.md](weather.md), [crops.md](crops.md) 2.12.1 |
| Temperature, rain or snow, freezing | `temperature/` | [creative_elements.md](creative_elements.md) 2, [cold_sweat.md](cold_sweat.md) |
| Walking on blocks, pass-through, layers | `surface/` | [blockrunner.md](blockrunner.md) |
| Snow! Real Magic fold-in | `compat/` | [snow_real_magic.md](snow_real_magic.md) |
| Melting, item physics, gravity, shrapnel | `melting/`, `itemphysic/`, `gravity/`, `shrapnel/` | [melting.md](melting.md), [item_physics.md](item_physics.md) |

## 2. The merge and old worlds

Both jars and every id of theirs became `creativeatmosphere`, with the ids this code still had under `creativecompat:` (tags
`passthrough/*`, `melting/*`, `physics/*`, `snow_height/*`; the entities `falling_layer` and `shrapnel`; the block
`bamboo_leaves_full`; the chunk capability `pass_counts`).

| What an old world or config holds | Read by |
|---|---|
| Registry ids (effects, items, blocks, entities, menus) and the chunk capability | swap list `data/creativeatmosphere/swaps/atmosphere_merge.json` |
| Entity data, a player's kept data | `OldKeys.onJoin`, renamed when the entity joins |
| Waterskin and fridge item keys | `OldKeys.tag`, renamed where they are read |
| Cauldron and storm snow level data, surface height of a chunk | `OldKeys.data`, `SurfaceHeights` (old key read once, then saved under the new one) |
| `creativecalendar-common.toml`, `creativeelements-common.toml`, `creativeelements-client.toml`, and the sections older jars kept elsewhere | `MovedKeys`, before the config registers; ids in values are renamed |

Kept under their old names on purpose: the level data `creativeengineering_season_clock`, the block entity keys
`CreativeElementsLayers` and `CreativeCompatPass`, `creativecompat:risen_corpse` (Creative Compat's), the `creativeengineering.` and
`creativecompat.` lang keys, and the commands `/ccaltime`, `/elementstemp`, `/cdevreload elements`.

`mods.toml` accepts no version of `creativecalendar` or `creativeelements`: with a leftover jar Forge stops at the mod list
instead of running everything twice. `installToMods` moves both out (`replaces_jars`). None of this is ever pruned.

## 3. Tests

- **SQ-ATM-01** Old save: a world made with the two old jars, then loaded with the merged one: season and day count the same;
  a warm player, a villager's acclimation, falling layers, full bamboo leaves, a Cold potion effect and a waterskin carry over;
  no missing-registry warning; both config files carried.
- **SQ-ATM-02** A leftover `creativeelements` jar beside the merged one is refused at the mod list.
- The parts keep their own lists: `CAL-`, `CSW-`, `BR-`, `SRM-`, `MELT-`, `IPH-`.

## 4. History

- 2026-12-16: Creative Calendar (carved 2026-11-01) and Creative Elements (split 2026-12-06) merged.
