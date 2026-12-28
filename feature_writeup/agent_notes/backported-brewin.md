# backported-brewin

> Brewin' & Chewin' 4.5.0 full port to Forge 1.19.2 in development/creativeBrewing/members/brewin (Creative Brewing member since 2026-10-31); plan + status in feature_writeup/alcohol.md (AL-)

Moved from agent memory 2026-11-16 (last edited there unknown). Repo status docs win over any status line here.

The port is a Creative Brewing member: build and install only through `:creativeBrewing:`. Writeup:
[alcohol.md](../alcohol.md) Part A (decisions, port notes, tests AL-) and [creative_brewing.md](../creative_brewing.md).
Asset and data conversion rules live in `tools/port_resources.py` in the member folder (rerun after changing them);
`tools/check_data.py` checks ids against the dumps.

- Keep the shape of `KegBlockEntity.updateTemperature`: Create Central Kitchen has a required mixin on it.
- Keep the signature of `BnCHeatSources.climate(Level, BlockPos)`: Vinery calls it by reflection.
- A shipped jar version is never rebuilt under the same name (clients would not get it): bump first.

Related: [backported-vinery](backported-vinery.md), [recipe-book-type-desync](recipe-book-type-desync.md), [damage-types](damage-types.md).
