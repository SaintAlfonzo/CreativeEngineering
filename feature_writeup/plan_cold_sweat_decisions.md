<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-12 (orchestration pass): the owner's 2026-12-11 answers to CS-121 to CS-153, CS-157 to CS-162 and CS-165 to CS-174 (CS-139, CS-140 included) are rulings in plan sections 11.1 to 11.9 and left this file; CS-163 and CS-164 are in 11.4. Still open: CS-154 to CS-156 (not asked) and the new CS-183 to CS-187 (palette, battery note, bug list, hat list, loot multiplier config). Status 2026-12-12 (later): CS-182 (body cue defaults, row `temperature #96`) answered: accepted until the in-game checks (plan 11.4). Status 2026-12-12: CS-176 (villager clothing pool rates) answered, a ruling in plan 11.4; CS-177 to CS-179, CS-181 answered 2026-12-12 (plan 11.4); CS-180 answered 2026-12-12 (fletcher's belt dropped, plan 11.4). Status 2026-12-11: CS-122 to CS-128 are build defaults of phase R1 and CS-129 to CS-137 of phase R2, CS-138 to CS-142 of phase R3, CS-143 of R4, CS-144 to CS-146, CS-147 to CS-148 and CS-149 to CS-150 of R5, CS-151 to CS-155 of R6, CS-156 to CS-158 of R7, CS-159 of R8, CS-160 of the loot update, CS-161 to CS-162 of `mod-integration #163` (plan section 12), CS-163 to CS-170 of the r1211w2b fix pass (owner questions from scratch results, and three fix defaults). Status 2026-12-10 (second round): the GUI notes, CS-67 to CS-103 and CS-118, CS-119 were answered and are rulings in
plan section 11. CS-121 answered 2026-12-11 (plan 11.4). CS-120 answered 2026-12-11 (plan 11.4).

Earlier: CS-34 to CS-66, CS-83, CS-104 to CS-117 are rulings in plan sections 9 and 10.

No open items before CS-188 (2026-12-13): CS-154 to CS-156 and CS-183 to CS-187 were answered by default and are rulings in plan section 11.11. This file stays for
questions from testing and fixes.

## Open (orchestration 2026-12-13, lane A; built with the safe default)

- **CS-188 Wardrobe aprons** (`temperature #50`): the untagged-armor warning of logs/latest.log lists
  `wardrobe:leather_apron`, `wardrobe:brewing_apron`, `wardrobe:fishing_apron`, which CS-167 did not name. Built
  default: chilly-weather clothing like the Vinery apron (`kubejs/data/creativeelements/kubejs/tags/temperature_tags.js`).
  Options: a) as built; b) no effect (hats family); c) cool clothing.
- **CS-189 Shipped HUD art with open license rows** (`temperature #26`): the owner's 2026-12-13 ruling put the confirmed
  set in the jar, but `feature_writeup/texture_sources/sources.csv` still marks four sources `confirm`: the chilly frame
  palette (Quark permafrost, CC BY-NC-SA), the comfortable and warm sun (Buzzier Bees) and the globe mark
  (Supplementaries, All Rights Reserved). Built default: shipped as ruled, rows kept at `confirm`. Options: a) as
  built; b) the agent asks the authors; c) swap the globe for a vanilla-sourced mark before any public release.


## Open (orchestration 2026-12-13, lane E; built with the safe default)

- **CS-190 Ice cave layout numbers** (`temperature #105`, CS-172): built reading: packed ice 1 to 2 blocks from the
  cave air, permafrost shell from 3 to 4 blocks, then stone; permafrost shows on about one wall in five (exposure
  noise); about 6 floors in 10 carry 1 to 3 blocks of ice or snow block (broad patches of each); cryosol on about half
  of the raised permafrost floor blocks (2 or more sides open); ores stay. Creative Worldgen `worldgen/icecave/IceCaveMath`.
  Options: a) as built; b) thicker ice (3 to 4 blocks) and shell; c) other numbers (say which).
- **CS-191 Extreme ice biome crystals** (`temperature #105`, CS-172): built list: frozen peaks, ice spikes, frozen and
  deep frozen ocean (icebergs), Terralith's frozen cliffs and glacial chasm; 2 to 4 groups of up to 3 crystals a chunk
  on the surface (no cave crystals there). Options: a) as built; b) add jagged peaks and snowy slopes; c) rarer (about
  1 group a chunk).
- **CS-192 Golden apple in frozen corpses** (`corpses #13`, CS-158): the corpse's 65% roll uses the vanilla igloo chest
  table as named, which always adds a golden apple to its 2 to 8 items. Options: a) as built; b) only the 2 to 8 item
  pool, no golden apple.
- **CS-193 Difficulty multiplier scope** (`loot-tables #6`, CS-160, CS-187): built on the clothing pools added to cold
  and hot structure chests only; the frozen corpse's cold equipment roll stays unscaled (always one warm piece).
  Options: a) as built; b) scale the corpse's warm piece too.
