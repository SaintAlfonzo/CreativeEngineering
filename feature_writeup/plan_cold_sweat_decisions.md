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

CS-206 to CS-213 answered 2026-12-13: rulings in plan section 11.18.

## Open (orchestration 2026-12-13, lane A eighth agent; built with the safe default)

- Open item CS-214, by-depth caves and rain (`temperature #117`, CS-208): the Terralith andesite, diorite, granite,
  tuff, fungal, infested and crystal caves (plan 2.5: temperature by depth) are listed as `depth`; rain or snow there is
  always rain (they have no cave value of their own). Options: a) as built; b) they take the surface column's season
  answer; c) give each a cave value (also fixes their temperature).
- Open item CS-215, snowlogged partial block readings (`mod-integration #163`, CS-161, CS-162): stairs follow the slab
  rule (walk-through until 4 layers, then solid at 14 px, a full snow layer's collision); snow gets under a top slab only
  by hand (a snow layer used on the slab) or by snow placed in that cell, never by snowfall; salt takes 2 layers from
  every snow-holding block (fences and walls too) whatever `saltMeltSnowLayers` (4) and the salt block odds say for
  plain snow. Options: a) as built; b) stairs collide like vanilla snow (one layer lower than drawn) from 2 layers;
  c) salt on holders follows the plain snow numbers.
- Open item CS-216, rare ice chance (`mod-integration #162`, CS-159): "Rare Ice's chance" read as its worldgen density:
  in the ice caves its own vein and placement run again after the lining and crevasses (count fixed at 3 in the data
  pack, the pack's `probabilityOfRareIce`); freezing water becomes rare ice at about 1 in 830 per frozen block
  (`probabilityOfRareIce` x 32.9 vein blocks / 81920, read live from Rare Ice's setting). Options: a) as built; b) a
  higher freezing chance (a config key); c) rare ice only in worldgen, not freezing water.
- Open item CS-217, warm bug hot band (`temperature #103`, CS-212): hot from 95 and burning from 98 on the bug's scale
  (warm from hot's middle, 82.5); warm, hot and burning give the player level effect and burning heat damage at the
  player rate (CS-202's "burning gives no slowness" no longer holds if the burning level effect slows). Options: a) as
  built; b) other band edges; c) no heat damage at burning.
