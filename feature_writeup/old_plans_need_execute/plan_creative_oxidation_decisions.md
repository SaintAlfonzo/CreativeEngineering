<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D4** (`mod-integration #147`, R18, R25): 18 of upstream's 20 Design n' Decor aged sprites fit Design n' Decor 2.2b
  blocks that the pack's Design n' Decor 0.4 also has under other names: copper boiler (`copper_boiler`, `_large`),
  bolts (`copper_bolt`), catwalk (`copper_catwalk`), frontlight (`copper_floodlight`), sheet metal (no 0.4 block). R18
  cut them because upstream's art did not fit the 0.4 layouts; with R25 (target the newest shape) they could come back
  as targets with the 2.2b art and model. Sheets: [unused_2.png](../renders/oxidation_compare/unused_2.png),
  [unused_3.png](../renders/oxidation_compare/unused_3.png). Rec: add boiler, bolts, catwalk and floodlight as targets.
  Alt: keep R18's cut. Answer:
