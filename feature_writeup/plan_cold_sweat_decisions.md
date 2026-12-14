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

CS-214 to CS-216 answered 2026-12-13: rulings in plan section 11.19. CS-217 answered 2026-12-13: ruling in plan
section 11.20.

## Open (orchestration 2026-12-13, lane A tenth agent; nothing changed)

- Open item CS-218, effect icon variants (`temperature #26`, plan 11.20): the variants asked (freezing and burning at 18
  px without the heart badge, and with the badge scaled on its own then combined) need a badge-free icon and a
  separate badge. The repo holds neither: `cold_sweat/final/level_freezing.png` and `level_burning.png` have the badge
  drawn in (built 2026-12-05 in a scratchpad that was not kept), and the preview sheets (`extreme_overlays.png`
  "current", `levels_picked.png`) are scaled previews, not sources. Options: a) rebuild both pieces from the 2026-12-05
  recipe in the `sources.csv` rows (vanilla round frame `scale_tex.py --crop 52,128,26,26`, `palette_swap.py` with the
  lapis lazuli and red nether bricks palettes, the snowflake or flame by `combine_tex.py`, outline as recorded; the
  badge from vanilla `gui/icons.png`'s frozen heart, for burning palette swapped with the lava still frame), check the
  rebuilt badged icon matches `final/` pixel for pixel, then make the variants; b) the owner supplies the badge-free
  icons and badges; c) keep the shipped icons, no variants. Safe default: c) (nothing changed).
  Update 2026-12-13 (owner: "rebuild the base from the recorded recipe"): option a) done. Both badged icons rebuilt
  with `palette_swap.py`, `scale_tex.py` and `combine_tex.py` only are pixel-identical to `final/` (0 pixels differ,
  raw RGBA). The full chains (the elided arguments, the 1 px outlines made from four shifted silhouettes) are in the
  `sources.csv` rows of `cold_sweat/effect_icon_variants/` and the notes of the two `final/` rows. Variants for the
  pick, sheet [effect_icons_variants.png](cold_sweat/effect_icons_variants.png) (shipped 18 px, a, b per icon):
  a) badge-free base `--down 7 --canvas 18 --anchor center` (the shipped icons' command); b) the same base with the
  heart badge at its native vanilla 9 px, top left (`--canvas 18 --anchor topleft`, then `combine_tex.py`). No jar asset
  changed. Still open: the owner picks shipped, a or b for freezing and burning; a pick of a or b copies the 18 px file
  over `creativeelements/textures/mob_effect/<level>.png` with a copy row.

- Open item CS-217, burning slows (`temperature #103`, CS-212; plan 11.19): the burning level effect does slow, through
  the hot side's attribute, not the vanilla Slowness effect. Burning (`EffectRules` features from warm, hot and
  burning; `LevelEffect.addAttributeModifiers`, numbers from `[temperature.effects]`): movement speed -15%
  ("temperature slowness", `slowness` 0.15, from hot) and +60% (`speedBurning` 0.6), both multiply-total, so x1.36
  walking; no sprinting; sprinting costs extra hunger and jumps (`sprintJumpExtra` 0.5); hunger 0.05 a second; mining
  fatigue (`miningPenalty` 0.3); attack damage -15% (`hotAttackDamage`); heat damage (heatstroke) with the burning
  hearts; sweat, view sway and heat blur; no sleeping. A warm bug at burning gets the same attribute pair (x1.36, no
  Slowness effect), plus heat damage; a depth-acclimated bug (cave centipede) also gets vanilla Slowness I. Options:
  a) as built (burning slows 15% but the speed bonus outweighs it); b) bugs skip the hot-side slowness at burning
  (CS-202's "burning gives no slowness"); c) burning drops the slowness for players too. Safe default: a) (nothing
  changed).
