<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad batch 2026-12-14: open decisions

**Type:** decisions doc for [plan_scratchpad_1214.md](plan_scratchpad_1214.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D1** (`process #17`): Time budget for the install gate. Rec: 30 s with measured times replacing estimates. Alt: 60 s; no budget. Answer:
- **D2** (`misc-gameplay #11`): What happens on a failed or unanswered test, and which gains are excluded. Rec: marked AFK: excluded from sleep counts and AFK gains, invisible to mobs; no test if damaged in the last 30 s. Alt: invisible only; repeat until passed. Answer:
- **D3** (`misc-gameplay #11`): When it triggers, and which existing mod you saw. Rec: after 10 minutes without input (configurable). Alt: at random; admin command. Answer:
- **D4** (`performance-and-server #46`): "Server usually idles": an idle second machine, or an under-loaded test server. Rec: extend perf_suite with a loop mode, feature selector and zipped report. Alt: new standalone tool. Answer:
- **D5** (`temperature #119`): Are MCA children dressed when grown, and vanilla armor on babies. Rec: no pack clothing on any baby, vanilla armor untouched, dressed when grown. Alt: never dressed; also strip vanilla armor. Answer:
- **D6** (`temperature #120`): What "burning on contact" sets. Rec: surroundings jump to burning while touching; fire-immune mobs exempt; sneaking or Frost Walker exempts. Alt: body jumps to burning at once, like lava. Answer:
- **D7** (`temperature #123`): What the MCA screen shows. Rec: the level icon with its name on hover, comfortable included. Alt: only when uncomfortable; degrees with a thermometer. Answer:
- **D8** (`mob-and-block-tweaks #11`): Who may open a villager inventory. Rec: spouse, family, or hearts above a friend threshold. Alt: anyone. Answer:
- **D9** (`interface #36`): Which menus lose the buttons. Rec: pause and main menu, plus Cold Sweat on Options. Alt: pause and Options only. Answer:
- **D10** (`interface #37`): Where the new button sits. Rec: left of Back to Game, mirroring the book. Alt: beside the book. Answer:
- **D11** (`tooltips #27`): Color scheme. Rec: one block per item: warming gold, cooling aqua, temperate green, immune light purple. Alt: gray with colored headers. Answer:
- **D12** (`temperature #125`): Creative with a thermometer. Rec: icons and gauge both show. Alt: gauge only. Answer:
- **D13** (`temperature #127`): Rain 25% timing, shallow water below slab depth, waist-deep water. Rec: rain 25% after the 1 s grace then linear to 50% at 180 s; below slab depth 0%; waist deep 50% until eyes are under. Answer:
- **D14** (`temperature #128`): What one use affects. Rec: one source to obsidian, flowing to cobblestone. Alt: sources only; splash covers neighbors. Answer:
- **D15** (`biomes #28`): Do existing single springs count as lava waterfalls. Rec: check in game first. Alt: more frequent springs; new tall wide falls. Answer:
- **D16** (`temperature #130`): What brews or grants Cold Immunity. Rec: mirror the Heat Immunity source with a cold-side food or brew; you name the ingredient. Answer:
- **D17** (`new-blocks #2`): Source form and other uses. Rec: surface mat block in mountain biomes, smelted; insulation now, fireproofing later. Alt: underground ore vein. Answer:
- **D18** (`temperature #131`): "Rain overlay" means the screen droplets or world rain. Rec: screen droplets, built with the wetness change. Alt: world rain. Answer:
- **D19** (`gear-tuning #7`): Which existing hat textures and defense values the two tiers use. Rec: novice is today's copper hat (defense 2); gold, amethyst and diamond are master, defense slightly under their helmet. Alt: defense stays 2 for all. Answer:
- **D20** (`structure-contents #3`): Which Philips blocks count as duplicates. Rec: agent lists each with its closest twin, you tick. Alt: only sandstone and obsidian bricks. Answer:
- **D21** (`structure-contents #4`): Mob mix per spawn box. Rec: same mob as each spawner, through box pools. Alt: new mixes by ruin class. Answer:
- **D22** (`sky-structures #1`): How much less often, and biomes with no matching island. Rec: half; skip those biomes. Alt: a third; plain grass island. Answer:
- **D23** (`misc-gameplay #13`): Where sand piles and how deep. Rec: sand-surface arid biomes, 4 layers max, slowly eroding. Alt: uncapped like snow; also desert edges. Answer:
- **D24** (`new-blocks #3`): Meaning of advanced mode; do bare wires shock crows. Rec: the pack energy advanced mode; no harm. Alt: a crow config switch; shocks the crow. Answer:
- **D25** (`metal-and-materials #3`): Donor shape for the new ingots, and whether it replaces the R74 nickel and silver art. Rec: recolor of the newer vanilla ingot, you tick keepers on a sheet; keep R74 art if on shape. Alt: another donor. Answer:
- **D26** (`interface #38`): How much less lift. Rec: half the vertical velocity. Alt: also lower abundance. Answer:
- **D27** (`shields #7`): Add oxidation and waxing to the copper shield. Rec: yes, like other copper gear. Alt: no. Answer:
- **D28** (`dyeing #10`): What makes airflow soapy. Rec: Create fan through soapy water, bellows with soapy water. Alt: Supplementaries bubbles. Answer:
- **D29** (`crops #70`): Keep the land bush. Rec: keep it; water gives double yield. Alt: replace the land bush. Answer:
- **D30** (`misc-gameplay #14`): Height, damage and who. Rec: 3 more safe blocks, half damage, all living things. Alt: players only; also lower End gravity. Answer:
- **D31** (`tnt-and-portal #42`): Which option to investigate first. Rec: client low-end preset without cross-portal view. Alt: vanilla portals server-wide. Answer:
- **D32** (`biomes #29`): Water in the biome. Rec: dry dead reef. Alt: with pools. Answer:
- **D33** (`mod-integration #195`): Tooth material. Rec: bone blocks plus Upgrade Aquatic tooth blocks. Alt: bone only. Answer:
- **D34** (`mod-integration #197`): Flesh pillager. Rec: reuse Flesh That Hates infected_pillager. Alt: reskinned pillager. Answer:
- **D35** (`mod-integration #199`): What "small pieces" means. Rec: broken sections only. Alt: whole small wrecks. Answer:
- **D36** (`new-blocks #4`): Bed hug, spawn point, villagers. Rec: closing-flap animation, sets spawn, villagers do not use it. Answer:
- **D37** (`mod-integration #200`): Range, threshold and forgetting. Rec: the incubator range (70 small, 210 big); 10 flesh blocks broken or 1 attack; forget after 3 days. Alt: 5 chunks. Answer:
- **D38** (`interface #39`): A hat already in the removed cosmetic slot. Rec: return it to the inventory. Alt: move to the Curios head slot. Answer:
- **D39** (`mod-integration #201`): Where you saw the shipping container look. Rec: send a link or name. Alt: agent searches. Answer:
- **D40** (`feature-porting #2`): Own backport mod, and overlap with Old Guns. Rec: own mod holding cannon and cannonballs with pack spawns. Answer:
- **D41** (`pillagers #9`): More crew, better gear, or both; which ships. Rec: raise the ship mob cap on every boat-box ship. Alt: gear and guns via mobs/pillagers #8; both plus a captain. Answer:
- **D42** (`decor-and-framed-blocks #8`): Sloped collision or stepped approximation. Rec: stepped voxel octagon for collision and outline. Alt: true slopes. Answer:
- **D43** (`decor-and-framed-blocks #9`): Yields. Rec: one crafting recipe gives the hull, stonecutter converts 1:1. Alt: keep yields, add conversions. Answer:
- **D44** (`decor-and-framed-blocks #10`): Review output. Rec: a comparison sheet you pick keep, hide or merge from. Alt: agent dedupes by metal. Answer:
- **D45** (`tooltips #28`): Wording for iron and waxed items. Rec: "Rusts" on iron, "Oxidizes" on copper, no line on waxed. Alt: "Oxidizes" on both. Answer:
- **D46** (`mod-integration #204`): Which palette file for the pipe interior (none named pipe_inside_palette in the repo). Rec: you point to the palette, then palette_swap.py. Alt: swatch from the plain exposed pipe for your approval. Answer:
- **D47** (`mod-integration #205`): Which gauge: the fluid valve window or the steam engine gauge. Rec: send a screenshot. Answer:
- **D48** (`mod-integration #206`): Which door and state shows it. Rec: check an open Create copper door in a normal world first. Alt: only in the test world. Answer:
- **D49** (`mod-integration #207`): "need to be drops still": stacks must drop staged coins, coins leave oxidation, or a drip visual. Rec: breaking a stack drops coins that keep their stage. Alt: remove coins from oxidation; a visual. Answer:
- **D50** (`interface #41`): Priority order, and other mods' lines. Rec: death, lost, revival or return, gain, info; other lines never overwritten. Alt: plain first in first out. Answer:
- **D51** (`tnt-and-portal #43`): Is the frame still ruined; which ignitions; how much damage. Rec: keep the crying obsidian ruin at the burst; effects for any ignition; 16 of 64 durability. Alt: frame survives. Answer:
- **D52** (`tnt-and-portal #44`): Which bonus. Rec: permanent enchantability shown on the Attributes screen. Alt: another effect; statistics entry only. Answer:
- **D53** (`kitchen #45`): Base mod, stacking with Grilled, buff size, batches. Rec: Cuisine Delight first; slots add with a cap; Comfort and Nourishment x1.5; per-station batch, one game per batch. Alt: own framework only; higher bonus wins. Answer:
- **D54** (`mod-integration #210`): Clothing source, mix and match, removals. Rec: human-made packs with a usable license, whole skins, you mark removals on a sheet. Alt: part layers composed at selection. Answer:
- **D55** (`item-physics #28`): Weight source and the meaning of non-standard. Rec: default per item family with a CSV override and a sticky flag; every item gets a class. Alt: hand-assigned. Answer:
- **D56** (`mob-and-block-tweaks #12`): What "drop chance" changes. Rec: keep 0 to 2 feathers, add only the pop and sound. Alt: give a new number; per-feather chance of the effect. Answer:
- **D57** (`metal-and-materials #4`): Which decor set. Rec: mirror an existing copper or gold family. Answer:
- **D58** (`gear-tuning #9`): Stats and art source. Rec: iron durability and tier with gold speed and enchantability; you pick the source art or palette. Answer:
- **D59** (`mod-integration #213`): Activation and what may convert. Rec: boots plus a keybind toggle; natural ground only, never player-placed. Alt: upgrade item; a block tag for others. Answer:
- **D60** (`mod-integration #213`): Tracking model and order of work. Rec: per-chunk footsteps plus leave and rejoin points; points and trampling first, then widening, then branching. Alt: full trace similarity; all at once. Answer:
