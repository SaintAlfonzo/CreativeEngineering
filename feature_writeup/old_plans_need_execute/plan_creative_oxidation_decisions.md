<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D5** (`mod-integration #157`, R28): the loose Decorative Copper Coin has no upstream aged art. Preview:
  [coin_preview.png](../renders/oxidation_compare/coin_preview.png) (Create Deco 2.1.3 coin through `palette_swap.py
  --copper`, palette per stage: upstream's aged coinstack item; the swap flattens the coin's shading, exposed most).
  Owner 2026-12-10: slightly darken the outlines of each aged coin and pile item. Preview
  [coin_outline_preview.png](../renders/oxidation_compare/coin_outline_preview.png): the sprite's own outline colors
  through `palette_swap.py` with `--val-shift` -0.08, -0.15 or -0.25, every other color kept (on the pile the outline
  color also draws the lines between coins). Rec: -0.15. Answer (amount):
