<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-11: CS-122 to CS-128 are build defaults of phase R1 (plan section 12). Status 2026-12-10 (second round): the GUI notes, CS-67 to CS-103 and CS-118, CS-119 were answered and are rulings in
plan section 11. Open: CS-121 (waits on a render the owner asked for). CS-120 answered 2026-12-11 (plan 11.4).

Earlier: CS-34 to CS-66, CS-83, CS-104 to CS-117 are rulings in plan sections 9 and 10.

CS-121. **Mob armor drop renders (plan 11.4).** Render each standard pillager type, the evoker, the illusioner and the
witch beside the armor pieces it may drop (leather dyed its cloth color, robe pieces), for the owner to review the
slots and colors.
- Answer: after the render.

CS-122. **Which biomes CS-104 tags temperate (agent default 2026-12-11, built, unconfirmed).** Built as: the 24
untagged overworld land biomes (plains, sunflower plains, forest, flower, dark and birch forests, meadow and 17
Terralith ones, base temperature 0.4 to 0.8) are listed in `season_types.json` under temperate; the three cave biomes
stay untagged (caves set their own temperature). Rows `temperature #39`, `#60`; per-biome result in
[weather_by_biome.md](weather_by_biome.md).
- a: as built (rec)
- b: a code rule instead: every untagged land biome takes temperate or tropical from its base temperature
- Answer:

CS-123. **Cold Sweat's own sleep check (agent default 2026-12-11, built, unconfirmed).** Cold Sweat's "Check Sleeping
Conditions" (world.toml `[Misc]`) is turned off: it read Cold Sweat's world value and refused sleep at chilly; the
pack's check (no sleep at hot, burning, cold, freezing body) stays the only one. Row `temperature #42`.
- a: as built (rec)
- Answer:

CS-124. **Cold equipment warm piece (agent default 2026-12-11, built, unconfirmed).** The loot table's warm piece came
from `#minecraft:freeze_immune_wearables` expanded at weight 3 per item (41 items: Pneumatic armor, the ice pendant,
horse armor and the Create backtank among them), which swamped leather boots (12 of 200 rolls). Now a fixed list, one
piece a roll: leather boots 8, the other leather pieces 2 each, Cold Sweat goat fur, Wardrobe snowy and taiga and
Immersive Armors robe pieces 1 each, Alex's Mobs frontier cap 1 (boots in about 2 rolls of 5). Row `corpses #11`.
- a: as built (rec)
- b: a curated item tag instead, so other packs' warm wear joins by tag
- Answer:

CS-125. **Cold sources never warm (agent default 2026-12-11, built, unconfirmed).** A block source under comfortable
(packed ice and powder snow 17.5, ice 25) pulled a colder place up toward its value, so a bare player on frozen peaks
stalled at cold. Now a source under comfortable only cools; heat sources and soul fire are unchanged. Row
`temperature #47`.
- a: as built (rec)
- Answer:

CS-126. **Deep snow slowdown stacks frost (agent reading 2026-12-11).** In piles of 8 layers and more a bare player
also freezes (SN-7), and vanilla's frozen slowdown (down to half) stacks on the pile's walk value: 8 layers 0.41x and
16 layers 0.31x of ground walking once fully frozen (the BR-99 test now expects that). The second stacked slowdown,
BlockRunner's Snow tier read from the lower cell of a 16-layer pile, is removed. Row `blockrunner #33`.
- a: as built (rec)
- b: the frozen slowdown does not apply in snow piles (the walk table holds as written)
- Answer:

CS-127. **Thunder in winter (agent default 2026-12-11, built, unconfirmed).** Serene Seasons ends every thunder storm
in winter (`change_weather_frequency`, on in the pack), so storm snow piling (SN-H10) and falling snow (R13) never ran
in winter; run r1206cs5 SRM-26 and SRM-36 saw rain-height piles only. Built: a new `[snow] winterThunder` (default true)
keeps winter thunder; Serene Seasons' other weather changes stay. Row `mod-integration #128`.
- a: as built (rec)
- b: no thunder in winter (storm snow only in the other seasons, in always-cold biomes)
- Answer:

CS-128. **Snowfield rate and shallow plains piles (agent reading 2026-12-11, nothing changed).** Run r1206cs6 CWG-12:
0.66 to 0.69 of snowy plains, grove, slopes and jagged peaks chunks hold drift snow, 0.10 in snowy taiga; 146 of 162
snowy-plains shapes peak under 8 layers, so they carry no debug glass (a snowfield is FLAT: it rises at most a block,
so a center under 8 layers never makes a full cell). Reading: these are the 6.6.2 snowfields (center 4 to 16 layers,
1 per 8 chunks, 16 to 32 wide, so one spans several chunks and the chunk share is not the rate). Kept as built. Row
`biomes #23`.
- a: as built (rec)
- b: rarer snowfields (say 1 in 16 chunks)
- c: deeper snowfields (center 8 to 16 layers, so each shows full cells)
- Answer:
