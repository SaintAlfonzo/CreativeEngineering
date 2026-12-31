<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rivers and streams: open decisions

**Type:** decisions doc for [plan_rivers.md](plan_rivers.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

**First: these decide the design**

- **RIV-D1** (`biomes #35`): at what height do rivers cross the plains? They lie at about y 82, sea level is 63, so a sea level river there is a trench of about 20 blocks. Rec: rivers run at ground level and fall
  to the sea near the coast; a few main rivers per continent stay at sea level from coast to coast, in a wide, gentle valley. Alt: all at ground level, sea level water only on ground up to about y 75 and in
  tunnels; all at sea level in wide valleys, which lowers much of the plains. Answer:
- **RIV-D2** (`biomes #35`): how does water go down? Rec: vanilla water in flat steps with rapids and falls, and a current. Alt: own water blocks with a true slope, as in the 1.12 Streams mod. Answer:
- **RIV-D3** (`biomes #35`): what is it built on? Rec: our own planner, plus the placing and sealing part of Dynamic Waters ported. Alt: port all of Dynamic Waters; write everything ourselves. Answer:
- **RIV-D4** (`biomes #35`): "have streams split off". Rec: streams join large rivers, and on flat ground some side arms leave them for a pond, a lake or another river. Alt: only joining; side arms only
  where they come back to the same river. Answer:

**Later: can wait for the first trial picture**

- **RIV-D5** (`biomes #35`): the settlement maps of seeds 34 to 36 start towns at river junctions, so new rivers move towns. Rec: redraw them once, when the river rules are settled. Alt: keep the old rivers for
  the structure maps. Answer:
- **RIV-D6** (`biomes #35`): jungle rivers may cut open gorges up to y 170 today (CNT-41), against the wish for tunnels instead of valleys. Rec: keep the gorges in jungle only. Alt: tunnels there too. Answer:
- **RIV-D7** (`biomes #35`): look of the topographic map ([three looks](seed_preview/topo_34_looks.png)). Rec: `height`, with height lines every 10 blocks. Alt: `cover`; `lines`; own changes. Answer:
