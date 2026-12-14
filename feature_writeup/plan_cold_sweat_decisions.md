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

CS-188 and CS-189 answered 2026-12-13: rulings in plan section 11.14.

- Open item CS-194, leather as its own family (`temperature #106`, CS-188): the ruling calls leather a neutral pull, but leather
  armor was chilly-weather clothing (+1.5 warmer, up to warm's hot edge). Built reading: leather (armor, Vinery
  apron set, chef's hats, Wardrobe aprons) pulls 1.0 level toward comfortable's middle from either side, so it now
  also cools in heat; IA robes, IA divine and IE earmuffs stay warm clothing for chilly weather (1.5). Options:
  a) as built; b) leather stays chilly-weather clothing (+1.5) with the aprons in it, and cool clothing goes 1.5 ->
  2.25 to reach 1.5x; c) other numbers.
- Open item CS-195, Warmed and Chilled merge and soul sprout (`temperature #102`, CS-137): built reading: the Hearth, Boiler and
  Icebox give Warmed or Chilled II (Cold Sweat's Warmth and Frigidness are refused on players) with Warmth's old
  effect (2.5 levels on the target, never past warm or chilly); a meal gives level I (1 level, never past
  comfortable), which waits under a Hearth's II. The soul sprout gives no Chilled: eating one moves the body at once
  20 Cold Sweat units (its old size) toward warm's middle from either side, never past it. Options: a) as built;
  b) one strength for every source; c) the soul sprout as a timed pull (a minute) in place of the instant one.

CS-190 to CS-193 (lane E defaults) answered 2026-12-13: rulings in plan section 11.13.

## Open (orchestration 2026-12-13, lane A third agent; built with the safe default)

- Open item CS-196, day fluctuation in a snow season (`temperature #107`, CS-138): the pick may reach 0.45 of the
  distance to the nearest neighboring season value or level middle; a temperate winter sits on cold's top edge (25),
  so an upward pick would turn mid-winter snow to rain. Built: in a snow season the pick never lifts the value past 25
  (downward picks stay). Options: a) as built; b) no cap (winter days may rain); c) no fluctuation in snow seasons.
- Open item CS-197, gradient for season effects (`temperature #108`, CS-138): built where the pack's temperature
  decides (rain or snow through the height snow hook, the temperature value). The seasonal rain chance (dry rains in
  Mid Wet only, arid never) is Creative Calendar's and still steps at each change. Options: a) as built; b) give the
  rain chance the same 3-day gradient in Creative Calendar (lane C).
- Open item CS-198, projectile strength (`temperature #104`, CS-171): "cool the player to mid cold" read as one level
  (15 points) toward the middle of cold per hit, never past it, never warming a colder body (Parched arrows the
  mirror toward warm); `alexsmobs:ice_shard` and `frostbittenbackport:ice_ball` are the ice projectiles. Options:
  a) as built; b) a hit sets the body straight to the middle of cold or warm; c) other points or projectiles.
- Open item CS-199, LowOnFire art (`temperature #73`, CS-183): the lowered soul fire overlay is a palette swap of the
  LowOnFire resource pack's lowered fire_1 (Haikis); the zip states no license. Options: a) add it to the release
  license checklist (permission or replace before any distribution); b) other source.
