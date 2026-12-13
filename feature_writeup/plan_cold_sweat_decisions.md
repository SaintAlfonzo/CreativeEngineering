<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-12 (orchestration pass): the owner's 2026-12-11 answers to CS-121 to CS-153, CS-157 to CS-162 and CS-165 to CS-174 (CS-139, CS-140 included) are rulings in plan sections 11.1 to 11.9 and left this file; CS-163 and CS-164 are in 11.4. Still open: CS-154 to CS-156 (not asked) and the new CS-183 to CS-187 (palette, battery note, bug list, hat list, loot multiplier config). Status 2026-12-12 (later): CS-182 (body cue defaults, row `temperature #96`) answered: accepted until the in-game checks (plan 11.4). Status 2026-12-12: CS-176 (villager clothing pool rates) answered, a ruling in plan 11.4; CS-177 to CS-179, CS-181 answered 2026-12-12 (plan 11.4); CS-180 answered 2026-12-12 (fletcher's belt dropped, plan 11.4). Status 2026-12-11: CS-122 to CS-128 are build defaults of phase R1 and CS-129 to CS-137 of phase R2, CS-138 to CS-142 of phase R3, CS-143 of R4, CS-144 to CS-146, CS-147 to CS-148 and CS-149 to CS-150 of R5, CS-151 to CS-155 of R6, CS-156 to CS-158 of R7, CS-159 of R8, CS-160 of the loot update, CS-161 to CS-162 of `mod-integration #163` (plan section 12), CS-163 to CS-170 of the r1211w2b fix pass (owner questions from scratch results, and three fix defaults). Status 2026-12-10 (second round): the GUI notes, CS-67 to CS-103 and CS-118, CS-119 were answered and are rulings in
plan section 11. CS-121 answered 2026-12-11 (plan 11.4). CS-120 answered 2026-12-11 (plan 11.4).

Earlier: CS-34 to CS-66, CS-83, CS-104 to CS-117 are rulings in plan sections 9 and 10.

CS-154. **Ice cave bands as a feature (agent default 2026-12-11, built, unconfirmed).** 26.4's band rule (calcite and
packed ice by a 3D gradient noise) is a surface rule there; 1.19.2's surface rules have no 3D noise condition and their
context is not public, so Frostbitten Backport places the same bands with a first-step feature of the ice caves biome
(`frostbittenbackport:ice_cave_bands`): stone and deepslate in ice caves cells turn calcite or packed ice by 26.4's
thresholds and noise (`ice_cave_gradient`, first octave -4, amplitudes 1, 0, 1, which equals 26.4's base amplitude
1.18). It runs after carving, so cave walls are banded the same; ore veins of the noise step keep their blocks. Row
`creative-split #8`.
- a: as built (rec)
- b: a surface rule through an access transformer and a mixin into the overworld's noise settings
- Answer:

CS-155. **Ice caves placed by extending the overworld's multi-noise source (agent default 2026-12-11, built,
unconfirmed).** "Own biome source" (CS-93) is built as a runtime extension, not a new saved biome source type: before
the levels load, with `[iceCaves] generate` on, the overworld's multi-noise source answers from its own biome points
plus 26.4's ice caves point (nearest point wins, as in 26.4), and the biome joins its possible biomes. The world's
saved settings keep the plain source, so a world made with it on still loads without the jar (chunks already made keep
the biome id). A non-multi-noise overworld (flat, single biome, another mod's source) gets no ice caves; a source that
already lists `frostbittenbackport:ice_caves` is left alone. Jar default on (26.4), pack config off. Row
`creative-split #8`.
- a: as built (rec)
- b: a saved biome source type (`frostbittenbackport:ice_caves` wrapping the overworld's) through a world preset
- Answer:

CS-156. **Drift fixes read from CS-112, CS-97 to CS-99 (agent reading 2026-12-11, built, unconfirmed).** Each shape
of a biome group rolls on its own (forests: patch 1 in 12 and ball 1 in 20; mountains: ball 1 in 8 and mound 1 in 20),
so a chunk may get two drifts and they merge (a later drift never lowers snow an earlier one wrote). "At most a
1-block rise" caps every column's snow surface at 1 block over its own ground, buried balls' filled hollows included;
the mound keeps its planned 1 or 2 block rise. "Layer counts vary like generated snow" is read as a random change of
the top by up to 1 layer (rim) or 2 layers (columns of 8 layers or more), then the wall cap again. Ice that can be
carved: `minecraft:ice`, `packed_ice`, `blue_ice` (not frosted ice), only when no fluid is under it. A plant column
(Snow! Real Magic snowy plant) keeps at most 3 layers and nothing above. The CWG-12 rate in run r1206cs counted 3+
layer piles that were mostly natural accumulated snow, so no rate constant changed. Rows `biomes #25`, `#27`.
- a: as built (rec)
- b: other jitter amplitude, or the mound also capped at 1 block
- Answer:

CS-183. **Soul fire overlay palette (CS-140, row `temperature #73`, owner ruling 2026-12-11).** The owner wants to see the
vanilla fire overlay, the lowered fire overlay, the vanilla soul fire overlay as drawn now and a lowered soul fire
overlay made by `textureswapper/palette_swap.py` from the lowered fire. The palette is the owner's pick (textures only
through the owner's tools, CLAUDE.md); the agent renders the four overlays side by side with the candidate palettes
once the owner names one or asks for options.
- a: the palette of the vanilla soul fire sprite (rec, the same colors as the soul fire in the world)
- b: another palette (name it)
- Answer:

CS-184. **Power Grid portable battery note (CS-167, row `temperature #50`, owner 2026-12-11).** The owner marked the
battery "mark for integration in basic/advanced mode". Read as: the battery is metal armor and fits the Curios back slot
now, and it is flagged for the later Power Grid basic and advanced modes (row `mod-integration #46`, advanced mode runs
on Create: Power Grid energy) where it would hold or drain energy.
- a: record the flag on `mod-integration #46`; no change to the battery now (rec)
- b: something else (describe: what should basic mode and advanced mode do with the battery)
- Answer:

CS-185. **Which mobs count as bugs (CS-144, row `temperature #103`, owner 2026-12-11).** Bugs get comfortable at warm and
harsher cold penalties; the cave centipede is exempt. The agent lists the current bug mobs (from the mob kind tables
and the 28 mob audit [no_spawn_mob_audit.csv](cold_sweat/no_spawn_mob_audit.csv)) for the owner's review before the
change is built.
- a: the audit list as presented, reviewed by the owner (rec)
- b: the owner names the bugs
- Answer:

CS-186. **Which hats and hoods count as desert or heat wear (CS-145, row `temperature #79`, owner 2026-12-11).** Besides
the hats already given to arid and dry villagers, the owner wants other desert or heat hats and hoods identified. The
agent lists the candidates (from the sun, summer and hood items in the pack) for review.
- a: the agent's list as presented, reviewed by the owner (rec)
- b: the owner names them
- Answer:

CS-187. **Is the clothing loot difficulty multiplier config (CS-160, row `loot-tables #6`, owner 2026-12-11).** The owner
fixed the multiplier at peaceful x1.5, easy x1, normal x0.75, hard x0.5 on the clothing loot tables.
- a: fixed values in code (rec, as the owner stated them)
- b: a config list of four numbers
- Answer:

