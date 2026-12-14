<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes 2026-12-13: open decisions

**Type:** decisions doc for [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md). Only questions still waiting on
the owner.

## D1 Keg heat from one source (step 1 build, 2026-12-13)

Finding: `SQ-AL-16` (two kegs) and `SQ-AL-20` (compressor keg) fail because the test site is not warm enough on the
pack heat scale, not because of keg code. Each scratch step boots a fresh world at the start of Early Spring, where the
season blend (2026-12-11) gives a temperate base of 42.4. A keg beside one lit campfire then reads 59.1 and a keg two
blocks from a running air compressor 55.8: both are comfortable (keg step 3), and Pale Jane and Jerky need warm (step
4, from 60). In Mid Spring the same kegs read 63.2 and 60.4 (warm); in Mid Winter 53.0 and 48.8. Headless numbers:
`HeatRules.applySources` with the shipped defaults (reach 5, share 0.5, source 82.5). The third `SQ-AL-16` keg passed
only because it finished its last 10 ticks on the old heat count before its first 80-tick heat read.

Question: should one campfire or one machine beside a keg be enough for a warm brew in any season?

- **Safe default (applied): no change.** The pack scale stays as built; the tests set Mid Summer (or add a second
  source) before the keg reads, so they test the keg and not the season. Consequence: in cool seasons a player needs
  two or more heat sources, or a hotter one, for warm brews.
- Alternative: a keg counts a heat source at full strength within 2 blocks (old Brewin' rule), so one campfire always
  makes it warm. Consequence: kegs ignore the season beside any source.


## D2 A mob with no path in powder snow (step 3 build, 2026-12-14)

Finding: in `BR-108` (r1212L s78) the bare bot climbs out of the 3-deep powder snow hole in 144 ticks, but the zombie
reads exactly y -60.0 at the end: it never moved, so the 400-tick bound (O4) does not matter. The climb
(`SnowPileMotion.motion`, CS-40) runs when a walker jumps or walks into a side. Vanilla pathfinding gives powder snow
the malus -1, so a zombie standing in powder snow finds no path to its target and never walks into the wall.

Question: should a mob trapped in powder snow get out on its own?

- **Safe default (applied): no change.** Mobs climb powder snow only while they walk into a side or jump, as players do;
  a mob with no path stays in, so powder snow traps (skeleton to stray, `FBB-05` conversions) keep working. The fixer
  rewrites the zombie half of `BR-108` (a zombie that can path, e.g. a 1-deep step, or drop the zombie half).
- Alternative: a mob with an attack target in powder snow climbs out toward it. Consequence: hostile mobs escape
  powder snow traps whenever a player is near.
