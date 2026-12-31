<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Doors, projectiles, gear and hazards: open decisions

**Type:** decisions doc for [plan_gear_hazards.md](plan_gear_hazards.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D4** (`mob-and-block-tweaks #24`) [build]: Modules: fold all module costs into the device recipe and enable every function on placement, for all devices? Rec: yes. Answer:
- **D5** (`archery #6`) [build]: Firework variety: which first, and do blasts damage blocks? Rec: impact and concussive first; no block damage. Answer:
- **D6** (`archery #6`) [clarify]: Crossbow dispenser: does a dropper become this by right-clicking a bow into it, replacing the vanilla dispenser recipe for everyone, and what happens to vanilla dispensers already placed or generated? Rec: the recipe changes; generated dispensers keep working as they do today. Answer:
- **D7** (`archery #6`) [idea]: Guns in the bow slot: now, later or never? If now, is the misfire and output slot the cost you want? Rec: later. Answer:
- **D8** (`archery #6`) [build]: Blast immunity: which items should survive (nether star style drops, keys, corpses, backpacks, quest items)? Rec: a tag for keys, backpacks and unique items; fully immune. Answer:
- **D9** (`gear-tuning #15`) [build]: Bucket set bonus: what pieces make the set (bucket with leather or iron armor), and what bonus? Can a filled bucket be worn? Rec: empty only; bucket plus a matching-material set gives a small knockback resistance. Answer:
- **D10** (`misc-gameplay #26`) [clarify]: OSHA: add the mod, or write our own selected damage (belts, crushing, saws, presses, steam)? Is there a 1.19.2 build? Not checked yet. Rec: integration report first. Answer:
- **D12** (`corpses #14`) [build]: What thaws a frozen player corpse once bleed-out is integrated (`mod-integration #5`, 1.4.1+): a heat source beside it, a warm item, another player's interaction? And may the frozen corpse itself be built before 1.4.1, without thawing? Rec: a heat source or warm item; yes, build the corpse first. Answer:
