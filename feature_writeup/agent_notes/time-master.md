# time-master

> CEConfig [time] master (Creative Common time/ package) drives Better Days, Serene Seasons, SeasonHUD and the Vinery port; feature_writeup/time.md (TI-)

Moved from agent memory 2026-11-16 (last edited there unknown). Repo status docs win over any status line here.

Writeup: [time.md](../time.md) (tests TI-): the `[time]` section in `creativeengineering-common.toml` is the only place
day length, seasons and wine aging are set; how it reaches Better Days, Serene Seasons, SeasonHUD and the Vinery port,
presets and the deploy gotcha.

- Never cancel `ServerLevel.tickTime` to pause the sun (it also advances game time); redirect only its `setDayTime`.
- Serene Seasons and SeasonHUD use Forge SERVER configs: the values are set and saved (`SPEC.save()`) at
  ServerAboutToStartEvent and on every toml save.

Related: [backported-vinery](backported-vinery.md), [weather-by-biome](weather-by-biome.md), [creative-common-coremod](creative-common-coremod.md).
