<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes 2026-12-10: open decisions

**Type:** decisions doc for [plan_scratch_fixes_1210.md](plan_scratch_fixes_1210.md). Only questions still waiting on
the owner. Answer by id ("D1 rec"). An answered item becomes a ruling in the plan and leaves this file. Every
recommendation is an agent proposal.

## D1. Waffle stacks: crouch-click takes the whole stack (row `hearth-and-harvest #20`, 2026-12-11)

Found by CQ-HH-101 (r1211w3c): a sneak + empty-hand use on a 4-waffle stack gives all 4 waffles. Cause: the crouch-click
pickup of `placeable-food #7` (Creative Delight `food/PlacedFoodPickup.java`) lists Hearth and Harvest's
`FoodStackBlock` as a placed pile and runs before the block's own use, which would take one waffle per click (that
branch now only runs where the pickup stands down: adventure mode, spawn protection). Not a repeated use: the first
click already empties the block. Your ruling of 2026-12-11 keeps pancake stacks as piles (any state); waffles were not named.

- **rec (safe default, in effect):** waffles follow pancakes: one crouch-click takes the whole stack. CQ-HH-101 now
  expects that.
- **alt:** a crouch-click on a waffle stack takes one waffle (drop `FoodStackBlock` from the pile list; a Creative
  Delight rebuild). Pancake stacks unchanged.
