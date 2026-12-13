<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D5 answered (2026-12-10: D1, D2 by R25, D3 by R26, D4 by R27, D5 by R30). D6 answered 2026-12-13 (inedible nugget kept).

D6 answered 2026-12-13: the merged copper nugget stays inedible (built fix kept, SQ-OXD-19 as written).

## D7 Design n' Decor 2.2b art is ARR (mod-integration #172, 2026-12-13)

Finding: the Design n' Decor repository (DrMango14/Create-Design-n-Decor) licenses code MIT and art ARR. Its ART
section allows use and adaptation when the published assets are obtained from the valid download links (Modrinth,
CurseForge); anything else needs the owners' permission. Every file copied under `kubejs/assets/design_decor/` is
art in that sense: the 6 textures (boiler, bolt, 3 catwalk sheets plus the connected sheet, floodlight) and the 20
models and 1 blockstate. Recorded in the `kubejs/assets/design_decor/textures/block/*.png` row of
[sources.csv](../texture_sources/sources.csv) (status confirm).

- **A (rec, safe default in effect):** accept as with Create 6 (R47): keep the 2.2b art and models as built.
- **B:** drop the copied 2.2b files; the copper boiler, bolt, catwalk and floodlight go back to Design n' Decor 0.4's
  own art (they stay oxidation targets only if aged art exists for 0.4's shapes; otherwise R18's cut returns).

Answer:

