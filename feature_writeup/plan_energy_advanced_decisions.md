<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Energy (advanced mode): open decisions

**Type:** decisions doc for [energy_advanced.md](energy_advanced.md). Only questions still waiting on the owner.

Pinned to the advanced mode build (TODO `mod-integration #46`; owner, 2026-12-05; pinned to that row only, no separate plan, owner 2026-12-13): not asked until that build starts, none is needed before it.
Basic mode keeps its rulings and what is built. Findings behind them: energy_advanced.md section 9.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. Every recommendation is an agent proposal.

## Shock and electrified mechanics

- **SE-5** (`effects #30`): Power Grid wires have no voltage tier. Built: Shocked II under about 500 V, III above. The
  audit is done ([energy_advanced.md](energy_advanced.md) 9.2): a barefoot body on ordinary ground passes about 19 mA at
  50 V, 66 mA at 120 V, 167 mA at 230 V and 350 mA at 400 V.
  **rec:** none under 50 V (the real safe-touch limit), I from 50 V, II from 100 V, III from 300 V; for DC the same
  values x2.4 (none under 120 V). **alt:** keep the built II / III split at 500 V. Advanced mode replaces this with the
  current model (SE-13). Answer:
- **SE-13** (`electrified-blocks #5`, R58, R62, R65): voltage names and the shock model. **rec:** real IEC bands (ELV under
  50 V, LV to 1 kV, MV to 35 kV, HV above); IE tiers stand for 230 V, 11 kV and 110 kV; the body current comes from the
  body's resistance at that voltage, the block underfoot, boots, wetness and the source's power; Shocked I from 10 mA, II
  from 50 mA, III from 200 mA; damage `I / 0.05 A` per hit, from 50 mA. **alt:** keep the game bands of section 3 (LV
  12 to 48 V, MV 120 to 260 V, HV above 500 V); real ELV then counts as LV. Answer:
- **SE-14** (R64 review, 9.4): standing on top of a live row. The numbers show the feet see microvolts, so the reason
  given for R64 does not hold. **rec:** on top only, no shock; a shock when stepping on or off with a foot on the ground,
  or when touching anything at another potential; at MV and HV a small one-time zap on first contact. **alt:** keep R64.
  Answer:
- **SE-15** (R54, R57 review, 9.5): passing Shocked on. **rec:** only while the shocked entity is still touching a live
  source; the second entity then gets the level of its own current path. **alt:** keep R54 and R57 (pass on for 2 s after).
  Answer:
- **SE-16** (R37, R54 review, 9.6): push. **rec:** AC at LV clamps and gives no push; DC and MV or HV jolts push; HV arcs
  push. **alt:** keep the push on every touch. Answer:
- **SE-17** (R38, R39 review, 9.7): glove rating. **rec:** gloves and the chestplate cover mining and using live blocks at
  LV and MV only; HV needs the full Faraday set (the real bare-hand method). **alt:** the gloves cover every tier, as built.
  Answer:
- **SE-18** (9.8, low priority): the Tesla coil works at high frequency, which burns but does not lock the muscles.
  **rec:** keep it as built (gameplay). **alt:** damage only, no Shocked. Answer:
- **SE-20** (Power Grid, 9.10): body resistance. Power Grid models 5000 ohm per contact plus 5000 ohm to ground, so 230 V
  does no harm and damage starts at about 1 kV. **rec:** the IEC body impedance by voltage plus the feet on the block
  underfoot (9.3), in both modes. **alt:** keep Power Grid's values. Answer:
- **SE-21** (Power Grid bug, 9.10): when both ends of a wire feed the body, the current through it is counted twice, so the
  damage doubles. **rec:** fix: count the current to ground once. Answer:
- **SE-22** (Power Grid, 9.10): the grounding rod counts stone, wood planks and wool as earth, and ranges from 5000 to 1
  ohm. **rec:** earth from the 9.3 block classes (wood, wool and glass are not earth); highest resistance about 200 ohm.
  **alt:** keep it. Answer:
- **SE-23** (Power Grid, 9.10): wire current limits. Copper (80 A) and insulated copper (70 A) are realistic; iron and gold
  (160 A each) are about twice what their resistance allows (about 70 A and 90 A). **rec:** iron 70 A, gold 90 A. **alt:**
  keep 160 A (gameplay: iron for long spans, gold for high current). Answer:

### Owner notes for advanced mode (2026-12-09, given with R85 to R92 of plan_shocked_electrified.md)

Not questions yet; to fold into the SE-13 to SE-23 review when the advanced build starts:
- A shock needs a path from a higher to a lower potential; every block not tagged insulated counts as ground for this.
- A slight contact (graze) with a wire zaps and pushes lightly; a fuller contact (falling or sprinting into it) zaps and
  holds, then pushes. Airborne contact follows the same graze/full split.
- Every item not tagged insulated holds on contact with a live block.
- Energy drawn per shock: undetermined (basic mode drains like IE, R86).
- Flavor: the player is always more conductive than the materials of the world; earth blocks (dirts, cobblestones,
  gravels, sands, stones) act as large neutral charges at the center of one block, so a single block can ground.
