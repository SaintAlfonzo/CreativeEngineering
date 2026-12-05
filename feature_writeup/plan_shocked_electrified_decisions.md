<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shocked and electrified blocks: open decisions

**Type:** decisions doc for [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md). Only
questions still waiting on the owner.

Answer by id in chat ("SE-1 rec, SE-2 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. Every recommendation is an agent proposal.

## Built with a default, waiting for a yes or no

- **SE-1** (`electrified-blocks #1`, R33): touch damage. The plan's 0.5, 1.0 and 1.5 are the strengths of Immersive
  Engineering's wires, not their damage: a fully powered wire deals up to 16, 40 and 120. Built: 0.5, 1.0 and 1.5. Rec: 2, 4
  and 8. Alt: keep; the wires' real values. Answer:
- **SE-2** (`electrified-blocks #1`, R9): an embedded connector keeps its normal look. Rec: keep. Alt: a merged block model
  like the Feedthrough's. Answer:
- **SE-3** (`electrified-blocks #4`): the plan names no pylon recipe. Built: 3 coil blocks of the tier (LV, MV, HV) in a
  column, rubber on both sides, gives 3 pylons. Rec: keep. Answer:
- **SE-4** (`electrified-blocks #4`, R23): no texture was picked for a pylon face covered with rubber. Built: the insulated
  block texture. Rec: keep. Answer:
- **SE-5** (`effects #30`): Power Grid wires have no voltage tier. Built: Shocked II under about 500 V, III above. Rec:
  keep. Answer:
- **SE-6** (`effects #29`): bosses can be shocked and frozen like other mobs. Rec: exempt bosses. Alt: keep. Answer:

## Physics review for advanced mode (`electrified-blocks #5`, R17, R21, R29)

Nothing is built. Power Grid already simulates a touched wire: the entity is a resistor (`entityResistance`) between the
wire and the ground, and the ground half exists only when the entity stood on the ground as it touched the wire. Damage
follows the current. Rows and pylons can use the same circuit.

- **SE-7** what decides the damage. Rec: the current through the body, as for Power Grid wires, so voltage matters and the
  metal's conductivity only through the voltage lost along the row. Alt: damage directly from conductivity. Answer:
- **SE-8** the block underfoot. Rec: a side or bottom touch shocks only with a path to ground; insulated blocks, wool, wood
  and glass underfoot block it, other blocks conduct. Alt: every block counts as ground. Answer:
- **SE-9** standing on top. Both feet are on the same voltage, so real current is near zero. Rec: no shock on top unless
  the body also touches something grounded or at another voltage. Alt: keep the basic rule (power at both ends).
  Answer:
- **SE-10** Shocked level. Rec: from the current, with the same limits for every source. Alt: from the voltage. Answer:
- **SE-11** pylons. Rec: one node per pylon, so every face has the same voltage, with the pylon's resistance between the
  connector and that node. Answer:
- **SE-12** connectors on a pylon's side. Rec: ordinary connections on that node, so power flows both ways. Alt: output
  only, as in basic mode. Answer:
