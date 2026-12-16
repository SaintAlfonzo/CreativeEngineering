<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad batch 2026-12-14: open decisions

**Type:** decisions doc for [plan_scratchpad_1214.md](plan_scratchpad_1214.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D5 to D7, D12 to D14, D16, D18, D23, D30 and D55 moved 2026-12-15 to
[plan_creative_atmosphere_decisions.md](plan_creative_atmosphere_decisions.md) as CA-1 to CA-9, CA-12 and CA-13.

D1 to D60 are answered (rulings in the plan).

## Pinned by the owner (2026-12-16, "pin for later")

The rows are Pinned and nothing is built for them.

**D61. Supplementaries cannon** (`feature-porting #2`). Its license v1.6 (sections 2.3 and 2.7) forbids ports and AI
rewrites without written permission; private use is allowed. Waits for the owner's cannonball review.
- a) No port: only the beach, shipwreck and island spawns, with Blocky Siege cannonball piles. **rec**
- b) Ask the Supplementaries team for permission.
- Answer:

**D62. Cannonballs and braziers** (`mod-integration #202`).
- a) Blocky Siege brazier becomes the Decorative Blocks brazier; single cannonballs merge into Old Guns' medium iron
  cannonball; the piles stay. **rec**
- b) Braziers only.
- Answer:

**D63. Rose gold in golden recipes** (R7). One script covers gear, the golden apple and golden food.
- a) Golden tools, armor and the golden apple need gold; other golden food and machine parts take either. **rec**
- b) All golden food needs gold too.
- c) Gear only (what is built until this is answered).
- Answer:

**D64. Flesh structures** (`mod-integration #197` houses, `#198` greenhouse, `#199` bone shipwrecks). No greenhouse
template exists to copy; the bile lakes need the unbuilt Bile fluid.
- a) The agent scripts the bone shipwrecks and the placement upside down and sideways; the owner builds houses and
  greenhouse. **rec**
- b) The agent also scripts block-swapped stand-in houses.
- Answer:

**D65. Asbestos art** (`new-blocks #2`; [sheet](renders/opening_1216/asbestos_cranberry.png)).
- a) Glow lichen mat, leather and Immersive Engineering hemp fiber in the calcite palette. **rec**
- b) Twigs petrified lichen for the mat, items as in a.
- Answer:

**D66. Ingots redrawn as vanilla iron recolors** (`metal-and-materials #3`; [all ingots](caves_and_chasms/all_metals.png)).
Pixels off the vanilla outline: zinc, Create Additions electrum, nether brass, mithril, vanadium 27 to 45; Create brass,
Create Deco cast iron, echo 12 to 14; most others 0 to 3.
- a) The first five, with red electrum, silver and nickel (R33). **rec**
- b) All eight and the three of R33.
- c) Only the three of R33.
- Answer:

**D67. Philips Ruins swaps** (`structure-contents #3`). Twins matched by name and average color. Tick any:
- Sandstone, red sandstone and soul sand bricks -> Quark's. **rec**
- Sandstone and red sandstone tiles -> vanilla cut sandstone, cut red sandstone. **rec**
- Bone chunk block, cracked bone -> vanilla bone block. **rec**
- Dark brick -> Create cut scorchia bricks. **rec**
- Kept, nothing close: mossy dark brick, obsidian brick set, bone bricks set, sculk bone set, frozen prismarine set,
  frozen sea lantern.
- Answer:

**D68. Failed portal bonus** (`tnt-and-portal #44`): a) +5 enchantability, once, kept through death **rec**; b) +10; c) +2.
- Answer:

**D69. While marked AFK** (`misc-gameplay #11`): a) no XP pickup, no fishing loot; machines, crops and items go on **rec**;
b) also no drops from mobs dying nearby; c) only the sleep count and mob invisibility.
- Answer:

**D70. Master hats** (`gear-tuning #7`): gold and iron helmets have 2, novice has 2.
- a) Gold 1.5, amethyst 1.5, diamond 2.5. **rec**
- b) Gold 2, amethyst 2, diamond 2.5 (no master below novice).
- Answer:

**D71. Dead coral End biome** (`biomes #29`): no mod with one found (CurseForge unchecked).
- a) Built by us from vanilla dead coral on end stone. **rec**
- b) Report only.
- Answer:

## Design docs waiting for approval (2026-12-16)

Nothing of these is built before you approve the doc. "Approve <doc>, rec" approves it with every recommended option.

### Via Romana addon ([design](design_via_romana_addon.md), `mod-integration #211`, `#212`)

**D72. Features first.** 2.x adds a path network, charting, named signs, a travel map, 40 % path speed and drawn terrain.
- a) All of them except the drawn terrain, which follows later. **rec**
- b) Everything at once, terrain included (the largest part).
- c) Only the network, charting and named signs.
- Answer:

**D73. The 1.1.3 sign travel.** Old links store two signs and no route.
- a) Replaced: old links are read once and keep working, drawn as a dashed line until charted again. **rec**
- b) Both run side by side; a sign belongs to one or the other.
- Answer:

**D74. Screens.** We may not ship 2.x art. A player could add the 2.x jar themselves as an art donor.
- a) Plain vanilla-style screens for everyone; the donor jar only changes the look. **rec**
- b) Plain screens only, no donor support.
- c) No map screen without the donor jar.
- Answer:

**D75. Where the code lives.**
- a) Its own mod, "Creative Paths", shared with desire paths; can be published alone. **rec**
- b) Part of Creative Compat.
- Answer:

### Desire paths ([design](design_desire_paths.md), `mod-integration #213`, `#214`)

**D76. Ground that may change.**
- a) Natural ground only (grass, dirt, sand, snow), never a block a player placed. Needs a record of placed blocks near
  paths. **rec**
- b) Any block in the ground list, placed or not.
- Answer:

**D77. Longest trip off the path before tracking stops.**
- a) 8 chunks and 5 minutes. **rec**
- b) 16 chunks and 10 minutes: longer shortcuts, more saved data.
- Answer:

**D78. Art for the tome and the delete tool.** No art is drawn for them.
- a) You name two existing item textures. **rec**
- b) No items: keybind and command only.
- Answer:

**D79. Snow on paths.** Width, built blocks and traffic lower the chance of each new layer.
- a) Up to 80 % fewer layers on the best paths, about 20 % on a plain footpath. **rec**
- b) The best paths stay clear.
- Answer:

### Flesh colony awareness ([design](plan_flesh_2.md#7-flesh-colony-awareness-design-2026-12-16), `mod-integration #200`)

**D80. Reaction to a remembered spot.**
- a) Living mobs walk there and new spawns favor it. **rec**
- b) Only new spawns favor it.
- Answer:

**D81. Lifeforce for extra spawns near a spot.** A small colony's tank holds 200, a big one's 1000; spawn tries come twice
as often while a spot is fresh.
- a) Until the tank is half empty. **rec**
- b) Until it is empty.
- c) No extra spawns, only their place changes.
- Answer:

**D82. Hotbar message.**
- a) "The flesh has noticed you." **rec**
- b) "The colony knows where you are."
- c) Your own wording.
- Answer:

### MCA villager inventory and armor ([design](design_mca_villager_inventory.md), `mob-and-block-tweaks #11`)

**D83. What allowed players may do.**
- a) Take and put in anything, except guards' free armor. **rec**
- b) Put in and swap, not take.
- Answer:

**D84. Clothing slots.**
- a) Four, like cosmetic armor: head, chest, legs, feet. Armor hides the clothing in the same slot. **rec**
- b) One outfit slot.
- Answer:

**D85. Where villagers get weather clothing.**
- a) Only from their own inventory. **rec**
- b) Also from chests in their home.
- Answer:

**D86. "Friends" and "village owner" (R22).** MCA calls a player a friend from 40 hearts. It has no owner; its highest
village rank is Monarch.
- a) 40 hearts; Monarch. **rec**
- b) 40 hearts; Mayor and Monarch.
- c) Other numbers: name them.
- Answer:

### MCA clothes ([design](design_mca_clothes.md), `mod-integration #210`)

**D87. New skins.** The one addon found on Modrinth is All Rights Reserved and for 1.20 and up.
- a) The agent searches for skins with an open license; you pick from a sheet. **rec**
- b) You name skins or packs; the agent checks the license.
- c) No new skins, only parts and removals.
- Answer:

**D88. MCA outfits to remove.** Sheets: [no profession](renders/mca_clothes/no_job.png),
[archer to fisherman](renders/mca_clothes/jobs_1.png), [fletcher to weaponsmith](renders/mca_clothes/jobs_2.png),
[children](renders/mca_clothes/children.png). Name them by label, such as "none female 7".
- a) The 9 exact copies, plus the ones you name. **rec**
- b) Only the ones you name.
- Answer:

**D89. Parts a player can mix.**
- a) Top, bottom, shoes and hat. **rec**
- b) Top, bottom and hat (the model already has these as separate pieces; shoes need an extra one).
- Answer:

### Config buttons of other mods (`interface #36`)

**D90. Existing players.** The five buttons are switched off in client files that a pack update leaves alone, so only new
installs lose them. The update can now replace chosen client files once (`releases #7`, `tools/player_config_versions.csv`),
but that also resets the player's other settings in the same file (Cold Sweat's gauge positions, Quark's client toggles).
- a) Leave existing players' files alone. **rec, built**
- b) Replace the five files once at the next release; the old ones are kept in `config/creativecommon/replaced_player_files/`.
- Answer:

### Investigations of 2026-12-16 (plan M; nothing built)

**D91. Shipping containers** (`mod-integration #201`, [report](briefs/item_vault_containers.md)). Two Create addons have a
shipping container that works like the item vault; neither has it for 1.19.2. The textures fit the vault without editing.
- a) New blocks: an undyed container and 16 colors, made from a vault. The item vault keeps its look. **rec**
- b) Only new textures: every item vault, also placed ones, looks like a container.
- c) Skip.
- Answer:

**D92. Which container look** (only with D91 a or b). Pictures: [all looks](renders/item_vault_containers/looks.png).
- a) Vibrant Vaults "Shipping Container", with door bars (row A). MIT. **rec**
- b) Vibrant Vaults "Basic Shipping Container", plain doors (row B). MIT.
- c) Create Deco 2 (row C). Its license differs by place: CC0, MIT and All Rights Reserved; the author would be asked first.
- Answer:

**D93. Start of the cooking minigames** (`mod-integration #209`, [report](cuisine_delight.md); the feature is `kitchen #45`, pinned).
Cuisine Delight has a skillet game of timing and stirring in 1.19.2 code (about 3,000 lines). Hands-On Delight turns the
stations we have into hands-on ones, but needs about 117,000 lines ported, with its library.
- a) Install nothing. When you unpin `kitchen #45`, its design starts from Cuisine Delight's skillet rules, cooking the
  pack's own dishes. **rec**
- b) Port Hands-On Delight and its library.
- c) Install Cuisine Delight as it is: 18 generic dishes that cans, flavors and food values do not know until bridged.
- Answer:

**D94. Newer Supplementaries features** (`mod-updates #6`, [list](briefs/supplementaries_newer_features.md)). The pack lacks
awnings, the confetti popper, the pinata, lumisene, sliding blocks, plunderer ships and others. Its license forbids
ports and AI rewrites, also from a description.
- a) Leave them out; another mod can fill a gap when you name one. **rec**
- b) Ask the Supplementaries team for permission, together with the cannon (D61 b). Name the features you want.
- Answer:

**D95. Distant terrain speed** (`performance-and-server #47`, [perf.md](perf.md) section 21). Turbo is MIT but needs Distant
Horizons 3.3.3 or newer; the pack has 3.0.2. Distant Horizons 3.4.1 for 1.19.2 has its own fast generator.
- a) Update Distant Horizons to 3.4.1 and measure it; no Turbo. The pack's settings for it have to be set again. **rec**
- b) Update it and also port Turbo (about 12,000 lines). Helps new singleplayer worlds only.
- c) Change nothing.
- Answer:

**D96. Nether portals on low-end machines** (`tnt-and-portal #42`, [immersive_portals.md](immersive_portals.md) 2.5). A client can stop
drawing the far side; walking through stays without a loading screen.
- a) A client option that closes only the view through Nether portals (solid purple sheet), as part of a low-end
  preset. Mirrors and gun portals keep their own options. **rec**
- b) Only the existing setting: no view through any portal, so mirrors and gun portals go blank too. Nothing to build.
- c) Vanilla Nether portals for the whole server: the loading screen is back, also for strong machines.
- d) Nothing.
- Answer:

### Floating islands (`sky-structures #1`)

**D97. Biomes without an island of their own.** Built: 74 of 191 surface biomes get the island with their own tree, the
other 117 the plain grass one, as you asked. [The table](sky_islands_by_biome.csv) lists each with the reason and, in the
column `could_take`, the island that comes closest: all of Biomes O' Plenty (its trees are registered in code and could not
be read; the suggestions come from knowledge of the mod), and biomes whose trees have other leaves (oases, amethyst
rainforest).
- a) Use the `could_take` column for all of them. **rec**
- b) Keep them plain.
- c) Only the ones you name.
- Answer:

### Rose gold decor (`metal-and-materials #4`)

**D98. Recolored Create Deco shapes and its license.** You asked for Create Deco's gold shapes in rose gold (R57, R62;
[preview](renders/rose_gold_decor.png)). Create Deco 1.3.3 and 2.1.3 are All Rights Reserved, and on 2026-12-15 you ruled
that altered Create Deco art is dropped (`mod-integration #170`). Rose gold versions would be new altered copies in our jar.
Nothing is built.
- a) The game makes the rose gold sprites itself at load, from the Create Deco jar the player has and the rose gold block.
  Same look as the preview, no Create Deco art in our jars; needs a small client part. **rec**
- b) Ship recolored files anyway, on the license checklist (`#172`).
- c) Ask the Create Deco authors first; the row waits.
- d) Use shapes with a free license instead (vanilla bars, Create ladder); fewer shapes.
- Answer:

### Config buttons (`interface #36`)

**D99. The Dreams & Desires config button.** Your list (R23) named Cold Sweat, Create, Create Tweaked Controllers, Quark
and Vintage Improvements; those five are gone. The client run of 2026-12-16 shows one more of the kind: Create: Dreams &
Desires still puts its own button on the pause menu, right above the wrench (the wrench list already holds that mod).
- a) Hide it too: `mainMenuConfigButtonRow` and `ingameMenuConfigButtonRow` 0 in `create_dd-client.toml`. **rec**
- b) Keep it.
- Answer:
