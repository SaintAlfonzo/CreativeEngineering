<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Daily progression: open decisions

**Type:** decisions doc for [plan_daily_cycle.md](plan_daily_cycle.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D1** (`time #8`) [build]: Which things move to one step at dawn? Kegs run continuously now (CS-142). Move all of the listed ones, or leave kegs and wine as they are? Rec: crops, fruit, milk, salt lick, cheese, breeding move; kegs and wine stay. Answer:
- **D2** (`time #8`) [build]: Unloaded chunks: should crops catch up the missed days on load? Rec: yes, apply missed dawns, capped at 7. Answer:
- **D3** (`time #8`) [clarify]: Once-a-day fertilizer replaces instant bone meal on which plants: crops only, or also saplings, grass, flowers and fruit bushes? Rec: crops and saplings; grass and flower spreading stays vanilla. Answer:
- **D4** (`time #8`) [build]: "different fertilizers do different things": should I draft a table (fertilizer, growth boost, other effect) from the fertilizers in the pack for you to edit? Also, does a can fertilizing count as the crop's one application of the day? Rec: yes to both. Answer:
- **D5** (`time #8`) [build]: Does rain water crops, and do irrigated farmland, sprinklers and Create spouts count as watered? Rec: rain and Create spouts count; wet farmland alone does not. Answer:
- **D6** (`time #8`) [build]: Day length: what target, given 45 + 15 min now? Rec: 30 + 10 min. Answer:
- **D7** (`time #8`) [idea]: Weather totems: one totem per weather (clear, rain, storm) that sets the next day, used up on use? Rec: yes, one use, cooldown of one day per world. Answer:
- **D8** (`time #8`) [idea]: Magic bonemeal: from which tier (Botania, Ars Nouveau, other) and at what cost? Rec: late magic tier, expensive. Answer:
- **D9** (`time #9`) [clarify]: Server events: set by admin command, by a schedule file, or by players too? Rec: schedule file plus admin command. Answer:
- **D10** (`time #9`) [build]: Daily variety: which to build first (trades, sales, weather, luck)? Is luck shown to players? Rec: weather and luck first, both shown on the calendar with a one-day forecast. Answer:
- **D11** (`time #9`) [idea]: Bundles: fixed town bundles that unlock things, or rotating delivery orders for rewards through Wares? Rec: rotating Wares orders plus a few fixed town bundles. Answer:
- **D12** (`misc-gameplay #24`) [build]: Algae: walkable or breaks like a lily pad, harvestable for food or compost, and may it spread outside swamps? Rec: breaks like a lily pad, compostable, swamp biomes only. Answer:
