<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shocked and electrified blocks: open decisions

**Type:** decisions doc for [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md). Only
questions still waiting on the owner. Advanced mode questions: [plan_energy_advanced_decisions.md](plan_energy_advanced_decisions.md).

Answer by id in chat ("SE-24 rec, SE-25 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. Every recommendation is an agent proposal.

## Basic mode

- **SE-24** (`electrified-blocks #1`, R55, R58): IE's wire damage as the touch damage. A live side hurts again about
  every 0.6 s and ignores armor, so a player dies in two LV touches or one MV or HV touch; any energy in the source
  counts as powered. **rec:** damage and the energy drawn scale with what the source has, up to 16, 40 and 120. **alt:**
  full damage whenever the source holds anything. Answer:
- **SE-25** (`effects #29`, R61): what "15 s consecutively" means. **rec:** time counts while Shocked or taking electric
  damage, and resets after 1 s of neither. **alt:** only unbroken Shocked. Answer:
- **SE-26** (`electrified-blocks #1`, R59): the merged embed model, also for fence, bars, door, trapdoor and gate ends.
  **rec:** visual only: the connector block stays and is drawn sunk into the end block, for every shape. **alt:** a true
  merge into one block, as IE's Feedthrough. Answer:
- **SE-27** (`electrified-blocks #1`, R12): touching by hand is tied to the click, so holding the button to mine shocks
  once as far as the code shows. **rec:** repeat while mining, at the body contact rate. **alt:** keep. Answer:
- **SE-28** (`effects #30`, R37): the server does not know how a player moves, so "back along the approach" uses their
  look direction. **rec:** use the change of position over the last ticks. **alt:** keep the look direction. Answer:
- **SE-29** (`electrified-blocks #1`): built defaults to confirm: one full block between two connectors stays IE's
  Feedthrough, so it is never a row; a row that ends at a pylon cannot be hammered free (cover the face or break a
  block). **rec:** keep both. Answer:
- **SE-19** (R46, R48 review, [energy_advanced.md](energy_advanced.md) 9.9): row conductivity. A block row's resistance is negligible, so the length limits are
  gameplay. The config has silver at 0.5 (silver is the best conductor of all) and electrum at 1.0 (an alloy, about 20 % of
  copper). **rec:** keep two tiers, sorted by real conductivity: 1.0 for silver, copper, gold and aluminum; 0.5 for the rest,
  electrum included. **alt A:** real values (conductivity = % of copper / 100). **alt B:** leave the table as built.
  Answer:
