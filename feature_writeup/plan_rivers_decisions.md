<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rivers and streams: open decisions

**Type:** decisions doc for [plan_rivers.md](plan_rivers.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

**First: these decide the design**

- **RIV-D2** (`biomes #35`): how does water go down? Rec: vanilla water in flat steps with rapids and falls, and a current. Alt: own water blocks with a true slope, as in the 1.12 Streams mod. Answer:
- **RIV-D3** (`biomes #35`): what is it built on? Rec: our own planner, plus the placing and sealing part of Dynamic Waters ported. Alt: port all of Dynamic Waters; write everything ourselves. Answer:

Behavior of each mod for both: [river_mods.md](briefs/river_mods.md) 2a.

**Later: can wait for the first trial picture**

- **RIV-D5** (`biomes #35`): the settlement maps of seeds 34 to 36 start towns at river junctions, so new rivers move towns. Rec: redraw them once, when the river rules are settled. Alt: keep the old rivers for
  the structure maps. Answer:
- **RIV-D6** (`biomes #35`): jungle rivers may cut open gorges up to y 170 today (CNT-41), against the wish for tunnels instead of valleys. Rec: keep the gorges in jungle only. Alt: tunnels there too. Answer:

Answered: RIV-D1 (RIV-8), RIV-D4 (RIV-9 to RIV-11, RIV-13), RIV-D7 (RIV-14, RIV-16, RIV-17).
