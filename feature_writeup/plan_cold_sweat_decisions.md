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

CS-201 to CS-205 answered 2026-12-13: rulings in plan section 11.17.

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

## Open (orchestration 2026-12-13, lane A seventh agent; built with the safe default)

- Open item CS-211, flesh and heat effects (`temperature #76`, `#78`, CS-201): "follow these scales fully" built as the
  2.8 Slowness, Weakness and frost damage steps applied at the scale level (heat: chilly Slowness I, cold Slowness I
  and Weakness I, freezing Slowness III, Weakness I and frost damage 1.5x; flesh: chilly Slowness I and Weakness I,
  cold Slowness II and Weakness I, freezing Slowness III, Weakness II and frost damage 1.5x); the player level effect
  (speed, attack speed and damage modifiers) is not added on top, and a flesh mob at warm or hot gets nothing (2.8:
  heat never hurts it). Options: a) as built; b) the player level effect at the scale level instead of the 2.8 steps;
  c) both.
- Open item CS-212, warm bug heat and spawns (`temperature #103`, CS-202): the felt heat above hot's middle rises in a
  straight line from comfortable's top edge (60) at hot's middle (82.5) to 100 at 100, so a bug feels warm from 82.5,
  hot from about 90.9 and burning from about 99.4; that level gives no effect (burning no slowness, no heat damage).
  "No spawns below chilly" built as natural spawns denied when the bug would feel cold or freezing (felt under chilly's
  middle, 32.5), read at the spawn spot; chunk generation, spawners and eggs not checked. Options: a) as built; b) the
  hot side gives the player level effect (warm, hot, burning); c) spawns denied only below chilly's low edge (25).
- Open item CS-213, snow gap filler (`mod-integration #128`, CS-170): "the first layer renders as 2" built for every
  layer count: any snow on a dirt path or farmland (or a modded subclass) draws one extra layer below it reaching into
  the path's missing pixel, so 4 layers also sit flush. Options: a) as built; b) only a single layer gets the filler.
