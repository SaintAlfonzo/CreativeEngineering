<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-12 (orchestration pass): the owner's 2026-12-11 answers to CS-121 to CS-153, CS-157 to CS-162 and CS-165 to CS-174 (CS-139, CS-140 included) are rulings in plan sections 11.1 to 11.9 and left this file; CS-163 and CS-164 are in 11.4. Nothing is open (2026-12-13, plan 11.11). Status 2026-12-12 (later): CS-182 (body cue defaults, row `temperature #96`) answered: accepted until the in-game checks (plan 11.4). Status 2026-12-12: CS-176 (villager clothing pool rates) answered, a ruling in plan 11.4; CS-177 to CS-179, CS-181 answered 2026-12-12 (plan 11.4); CS-180 answered 2026-12-12 (fletcher's belt dropped, plan 11.4). Status 2026-12-11: CS-122 to CS-128 are build defaults of phase R1 and CS-129 to CS-137 of phase R2, CS-138 to CS-142 of phase R3, CS-143 of R4, CS-144 to CS-146, CS-147 to CS-148 and CS-149 to CS-150 of R5, CS-151 to CS-155 of R6, CS-156 to CS-158 of R7, CS-159 of R8, CS-160 of the loot update, CS-161 to CS-162 of `mod-integration #163` (plan section 12), CS-163 to CS-170 of the r1211w2b fix pass (owner questions from scratch results, and three fix defaults). Status 2026-12-10 (second round): the GUI notes, CS-67 to CS-103 and CS-118, CS-119 were answered and are rulings in
plan section 11. CS-121 answered 2026-12-11 (plan 11.4). CS-120 answered 2026-12-11 (plan 11.4).

Earlier: CS-34 to CS-66, CS-83, CS-104 to CS-117 are rulings in plan sections 9 and 10.

No open items before CS-194 (2026-12-13): CS-154 to CS-156 and CS-183 to CS-187 were answered by default and are rulings in plan section 11.11. This file stays for
questions from testing and fixes.

## Open (orchestration 2026-12-13, lane A second agent; built with the safe default)

CS-188 and CS-189 answered 2026-12-13: rulings in plan section 11.14. CS-194 and CS-195 answered 2026-12-13: rulings in plan section 11.15.

CS-190 to CS-193 (lane E defaults) answered 2026-12-13: rulings in plan section 11.13.

CS-196 to CS-200 answered 2026-12-13: rulings in plan section 11.16.

## Open (orchestration 2026-12-13, lane A fifth agent; built with the safe default)

- Open item CS-201, comfortable spans and cues (`temperature #76`, `#78`, CS-144): the fire, heat and flesh tables of
  plan 2.8 already left those mobs untouched at their ruled spans (fire burning and hot, heat hot and warm, flesh
  warm), so the spans now set only the reading interval and the body cues: a mob's breath and sweat show its level
  outside its own span (a piglin at hot no longer sweats; animals, villagers and the other level-effect kinds show
  their effective level). Flesh mobs still take no harm from heat (2.8: burn in fire, not from burning heat).
  Options: a) as built; b) flesh mobs slowed at hot or burning (outside their warm span); c) cues by the raw felt
  level as before.
- Open item CS-202, warm bugs (`temperature #103`, CS-185): "warm with harsher cold penalties" built as the 2.8 bug
  table counted from warm: comfortable Slowness I and Weakness I, chilly Slowness III and Weakness II, cold barely
  move or bite, freezing the same plus frost damage (1 heart every 10 s); burning Slowness I, warm and hot nothing.
  The cave centipede (head, body, tail) keeps the temperate table and spawns acclimated to its depth reading (cap 45
  points, `[temperature.mobs] depthAcclimation`; table size "depth"). The firefly has no entity in Supplementaries
  2.4.20, so its row waits for one (`temperature #116`). Options: a) as built; b) no frost damage; c) other steps.
- Open item CS-203, upgraded robes (`temperature #80`, CS-150): "some magic humanoids may spawn with the upgraded
  robes" built as evokers, illusioners and witches rolling each robe piece as clerics do: Divine 5% a piece, the
  chestplate 0.5%, dyed the robe's color, worn defense still offset to vanilla. Options: a) as built; b) other mobs
  or chances.
- Open item CS-204, sharp icicle off in the pack (`temperature #85`, CS-168): "disable when loaded" built as the sharp
  icicle being registered only when Immersive Weathering is not loaded (Forge registers items before configs load,
  so a config key cannot gate it); the inventory conversion is removed; a saved stack is remapped to the Immersive
  Weathering icicle by Creative Compat's swap list (merges remap ids that are no longer registered). Options: a) as
  built; b) a startup config file read before registration instead of the mod check.
- Open item CS-205, broken thin ice (`biomes #26`, CS-153): "at least 2 water source neighbors on its sides" built
  as Creative Compat's IwThinIceBreakMixin: when Immersive Weathering's thin ice would become a water source (mined,
  cracked through by a fall or by walking, melted by light), it stays water only with 2 or more of its 4 side
  neighbors being water sources that are not thin ice (open water or waterlogged blocks); otherwise it becomes air.
  Thin ice neighbors do not count, though they report water, so a broken crevasse lid or the middle of an iced-over
  pond leaves a hole (open water beside it still flows in). Options: a) as built; b) thin ice neighbors count too
  (an iced-over pond refills, a broken lid beside other lid blocks drops water into the crevasse); c) melting by
  light always leaves water, only breaking follows the rule.

## Open (orchestration 2026-12-13, lane A sixth agent: precipitation; built with the safe default)

- Open item CS-206, height snowlines (`temperature #117`, CS-197): "the warmest season's line, using the owner's fixed
  snowlines for each climate's warm seasons" built as the plan 2.4 "Cold at" column: temperate (and permanent spring,
  autumn) y320, cold y192, frozen everywhere, warm (arid, dry, tropical, permanent summer, seasonless) y448
  (`[temperature.precipitation] snowLine*`). Options: a) as built; b) worked out from each climate's warmest season
  plus the height table (temperate about y362, cold y320, warm about y427; only above the build limit); c) other
  fixed values.
- Open item CS-207, missing season types (`temperature #117`): `terralith:mountain_steppe` (base 0.40, like steppe)
  tagged cold, `terralith:skylands` (0.5) temperate in season_types.json. Options: a) as built; b) other types.
- Open item CS-208, cave biomes (`temperature #117`): a cave biome listed in `[temperature.underground] caves` snows
  when its value is cold (Terralith ice and frostfire caves) and rains otherwise; an unlisted cave biome
  (`frostbittenbackport:ice_caves`, the vanilla ones not listed) keeps Serene Seasons' answer (its own temperature).
  Options: a) as built; b) add `frostbittenbackport:ice_caves=17.5` to the caves list (also cools it underground).
- Open item CS-209, icicles (`temperature #104`, CS-198): no icicle in the pack is a projectile; Immersive
  Weathering's falling icicle (a falling block) counts when it hurts a player (6 points toward mid cold). The stray's
  icicle melee hit has no temperature effect. Options: a) as built; b) the stray's icicle hit cools too.
- Open item CS-210, generated weather table (`temperature #117`): weather_by_biome.md still models the Serene Seasons
  temperature for its snow and snow-line columns (a note at the top says so); whether anything falls and the season
  types are current. Options: a) leave it (the in-game rule is tested by CSW-H55); b) rewrite tools/gen_weather_table.py
  to the CS-197 rule.
