<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Animals: open decisions

**Type:** decisions doc for [plan_animals.md](plan_animals.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D3** (`mob-and-block-tweaks #22`) [build]: Diets and breeding foods for the rest (sheep, rabbits, goats, horses, ducks and the modded animals): should I propose a table for you to edit? Rec: yes, a CSV of animal, eats, breeds with. Answer:
- **D4** (`mob-and-block-tweaks #22`) [build]: Sleep: which animals, and do nocturnal ones sleep by day? Closed eyes need textures per animal: which source and palette, or skip eyes and use posture only? Rec: farm animals only, posture first, eyes when you give art. Answer:
- **D6** (`mob-and-block-tweaks #22`) [build]: Horse kick: damage, chance and warning? Untamed horses only, as written? Rec: untamed only, 6 damage, ear-pin sound first, short cooldown. Answer:
- **D7** (`mob-and-block-tweaks #23`) [build]: Predator kills: what share of meat drops, do bones replace the missing count one for one, and do pets hunting for the player count? Rec: half meat rounded down, bones one for one, pets excluded. Answer:
- **D8** (`mob-and-block-tweaks #23`) [clarify]: Poison or wither: the effect active at death, or the killing blow only? Do leather, feathers and wool stay as usual? Rec: effect active at death; other drops unchanged. Answer:
- **D9** (`blocks/new #22`) [clarify]: "throw manure brick": as a ranged attack on players, at each other for play, or only when angry? Rec: thrown only when angry, small damage and nausea. Answer:
- **D10** (`blocks/new #22`) [idea]: What is manure for? Fertilizer (ties to the daily fertilizer rule), compost, fuel, bricks? Rec: fertilizer tier and compost input, dried into the brick. Answer:
- **D11** (`mob-and-block-tweaks #22`) [build]: Numbers: graze cap and food cap per animal, and the breeding cooldown in days at nutrition 0 and at 7? Rec: graze 2 chicken, 4 sheep and goat, 6 cow; food cap 2, 3, 4; cooldown 12 days at 0, 3 days at 7. Answer:
- **D12** (`mob-and-block-tweaks #22`) [build]: Affinity: how many levels, and which level unlocks which WTHIT lines and bonuses? Rec: 5 levels; caps at 1, nutrition at 2, production rate at 3, double-yield chance at 4 and 5. Answer:
- **D13** (`mob-and-block-tweaks #22`) [clarify]: Are cows, sheep, goats and chickens the only grazers? Pigs and rabbits give no byproduct. Rec: yes, only those four and modded milk, wool or egg animals. Answer:
