<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad batch 2026-12-14: open decisions

**Type:** decisions doc for [plan_scratchpad_1214.md](plan_scratchpad_1214.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D5 to D7, D12 to D14, D16, D18, D23, D30 and D55 moved 2026-12-15 to
[plan_creative_atmosphere_decisions.md](plan_creative_atmosphere_decisions.md) as CA-1 to CA-9, CA-12 and CA-13.

D1 to D60 are answered (rulings in the plan). D63, D64, D66, D68 to D70, D72 to D86, D88 to D90 and D93 to D96 are rulings R70 to R91 (owner, 2026-12-16).

D61, D62, D71 and D87 and the approval of [design_mca_clothes.md](design_mca_clothes.md) moved 2026-12-16 into the
decisions fields of `ports/featureporting #2`, `mod-integration #202`, `biomes #29` and `mod-integration #210`. D97 is
ruled (R95): the climate-family direction (`sky-structures #3`) replaces it.

Open since 2026-12-17: D100 to D160 (no D109; D142 to D149 and D155 to D160 found while building `mob-and-block-tweaks #11`, D150 to D154 while building `mod-integration #212`), found while writing the [build brief](briefs/misc_2026-12-17.md) of the misc rows. Each has
a default, marked "(agent default, 2026-12-17)", that a build follows until you answer. D117 to D121 belong to the review you
asked for in R100: nothing is built from them before your answer.

## Small numbers and looks

| # | Question | Default (agent default, 2026-12-17) | Other choice |
|---|---|---|---|
| D100 `gear-tuning #7` | R75: amethyst hat between gold (2) and diamond (3). There is no whole number between | armor 2 with toughness 1; diamond 3 with toughness 2 (its helmet's value), gold 2 | amethyst 3 without toughness |
| D101 `gear-tuning #7` | R75 names an iron hat; none exists | no new hat | add one: needs an art pick |
| D102 `tnt-and-portal #44` | What do +5 enchantability do? | better enchantments at the table; the level costs shown there stay the same. New stat "Enchanting Aptitude" | none in this version of the game |
| D103 `tnt-and-portal #44` | Who gets it, and what about old worlds? | the player whose flint lit the frame; earlier failures do not count, the next one does; dispensers give nobody anything | give it to all old players |
| D104 `structure-contents #3` | Philips blocks already placed in old worlds | they stay as they are; only new structures, loot and recipes change | swap them in saves too |
| D105 `structure-contents #6` | Share of cracked bone | 35 percent of the bone blocks in teeth and spines | another share |
| D106 `metal-and-materials #3`, `structure-contents #7` | Your approved recolors (R33, R98) start from art that may not be shared: Updated Engineering has no license file, Philips Ruins is All Rights Reserved | made while the game loads from the player's own files, as you ruled for rose gold (R92). Same look as the approved pictures, nothing in our jar. Without the files the old look stays. The ingots keep the hex lists of silver and nickel | keep baked files on your computer only |
| D107 `metal-and-materials #4` | Which Create Deco gold blocks? | all building blocks, four lamp colors; no coin stack | with coins |
| D108 `tnt-and-portal #42` | Start value of the Nether portal option | off as an option: portals look as today until a player turns the view off | closed view for everybody |
| D125 `metal-and-materials #3` | Updated Engineering is installed, but a player turns it off in the pack screen | the three ingots keep the recolored look: only the file has to be in the resource pack folder | recolored only while the pack is on |
| D126 `metal-and-materials #4` | Create Deco also has gold panel bars (bars flat against the edge, made from gold bars one to one) | no rose gold version; the set is 15 blocks | add it as the 16th |
| D127 `metal-and-materials #4` | Without MCA Reborn there are no rose gold colors | the blocks stay registered and look like Create Deco's gold ones | no blocks |

## Bile, wrecks, AFK test, villagers

| # | Question | Default (agent default, 2026-12-17) | Other choice |
|---|---|---|---|
| D110 `mod-integration #77` | Biomancy already has an item named Bile | fluid "Bile", bucket "Bile Bucket", the item keeps its name | rename the item too |
| D111 `mod-integration #77` | Acid already does about as much damage as lava, also to flesh mobs, and eats leaves, moss and copper near it | keep the damage; flesh mobs are immune; what it eats stays as Biomancy has it until `mod-integration #78` | weaker damage |
| D112 `mod-integration #199` | Where do the wrecks come from? | vanilla and Revamped Shipwrecks pieces up to 28 blocks long, turned to bone while the world generates, each in its own Bile pool, about 1 in 6 chunks; every third has a chest | fewer, or also the big Unwrecked Ships hulls |
| D128 `mod-integration #199` | The Heap has no chest table of its own; what is in a wreck's chest? | a new small one: bones, flesh bits, fibers, fangs and claws, with some gold, iron and emeralds and rarely a diamond | the normal shipwreck treasure |
| D129 `mod-integration #77` | What does Bile's effect call itself? | it stays "Corrosive Acid", and so do the death messages; only the liquid and the bucket are renamed | rename them too |
| D130 `mod-integration #200` | A small colony claims the place and a big one is in range: which notices? | the big one, as you ruled that small ones stay quiet then (R13) | the one claiming the place |
| D131 `mod-integration #200` | Which blocks count as stepped on? | the one a player stands on, looked at twice a second while on the ground; standing still counts once | only blocks walked over |
| D113 `misc-gameplay #11` | R20 takes AFK players out of the sleep count, R74 counts them; "AFK gains" is not defined | an AFK player counts as asleep, but only when somebody really sleeps; no experience orbs and no fishing catch while AFK; part of Creative Compat; also on in singleplayer | other gains |
| D137 `misc-gameplay #11` | Who gets the AFK test without a command? | survival and adventure players whose game has Creative Compat; creative and spectator players, bots and fake players never (`/afktest start` still works on anybody) | creative players too |
| D138 `misc-gameplay #11` | What do the three kinds show? | boats (every wood, chest boats too), minecarts (five kinds), the bell; the other items are common vanilla things (food, tools, ingots) | other kinds |
| D139 `tnt-and-portal #42` | The brief puts the option in a client file, but Creative Compat has one file for both sides | `netherPortalView` sits in `config/creativecompat-common.toml`, section `[immersive_portals]`; each player sets it in the file of their own game | a new client file |
| D114 `mob-and-block-tweaks #11` | R85 trusts "any rank in a village". The game gives every newcomer the rank Peasant, so that would open all inventories to everyone | Merchant, the first rank a player earns | Peasant, as written |
| D140 `mob-and-block-tweaks #11` | MCA shows a hired mercenary's Inventory and Work buttons to every player and does not record who hired it | a mercenary's inventory and work stay open to everyone; its armor and bed buttons follow the trust rule | the trust rule for mercenaries too |
| D141 `mob-and-block-tweaks #11` | How do the Armor and Locations buttons look to a player the villager does not trust? | grayed out, as MCA shows other buttons a player may not use; the Change Profession command also needs the Monarch rank on the server, as its button does | hidden |
| D142 `mob-and-block-tweaks #11` | (replaced by D156, owner, 2026-12-17: temperature comes only from the clothes slots) | - | - |
| D143 `mob-and-block-tweaks #11` | The design lists two hand slots, but MCA puts the very stack from storage into a hand, or a guard's weapon made from nothing, and empties the hands after a fight | no hand slots: the villager in the screen shows what it holds | hand slots anyway |
| D144 `mob-and-block-tweaks #11` | A villager that turns into a zombie loses its worn armor (the game destroys it) | its real armor goes into its storage, which the zombie keeps; clothing goes along and back; a zombie's clothing drops when it dies; a guard's free armor is gone | as the game does |
| D145 `mob-and-block-tweaks #11` | When and how does a villager change clothes? | at any level but comfortable (chilly and warm too), one piece per 10 s, only pieces right for the weather (warming in the cold; cool, sun hat or comfortable in the heat), storage first, then chests, barrels and other loot containers of the building its bed is in (16 at most, none in homes over 64 blocks); in the heat a warming piece also comes off; the old piece goes into storage, else where the new one lay | only when cold or hot |
| D146 `mob-and-block-tweaks #11` | Shift-click from the player's inventory into the villager screen | armor items (leather too) to the armor slot first, then the clothing slot, then storage | clothing first |
| D147 `mob-and-block-tweaks #11` | A second player opens a villager inventory that is already open | refused with a line above the hotbar | both share it |
| D148 `mob-and-block-tweaks #11` | Clothing and armor in one slot: what is drawn? | the armor; an apron, vest or chiton (not an armor item) is drawn too | only the armor |
| D149 `mob-and-block-tweaks #11` | D140 leaves a mercenary's inventory open to everyone: also its armor and clothing slots in the new screen? | yes, the whole screen; its armor setting follows the trust rule | storage only |
| D155 `mob-and-block-tweaks #11` | The villager inventory screen (CQ-CMP-70) has no room for the temperature level beside the title, and the Engineers GUIs pack's dark panels swallow plain labels | the screen grows 15 px: the level gets its own line directly under the Clothes row and the armor button sits below it (order swapped 2026-12-17, owner); "Armor", "Clothes" and the level each sit on a copy of the pack's title plaque (none in vanilla); the worn slots move right 8 px; the villager box gets a slot-style frame | the level inside the villager box, smaller text, screen height kept |
| D156 `mob-and-block-tweaks #11` | Replaces D142. The owner says armor slots give armor stats and clothes slots give temperature; what counts for a villager's temperature when a clothes slot is empty and the armor slot is filled? | temperature comes only from the clothes slots: the armor slot never counts, an empty clothes slot counts nothing; includes sewn insulation, Felsic pieces, the dressing task and the level in the screen. Villagers without clothing slots (not MCA) and players keep their rule (armor counts, a cosmetic slot overrides). An MCA zombie villager follows the villager rule (agent default, 2026-12-17) | the armor counts when the clothes slot is empty (D142) |
| D157 `mob-and-block-tweaks #11` | The welcome line of the new-player temperature grace at a first join ("Welcome! For your first 60 minutes of play, heat and cold will not hurt you...") | the chat line and its lang key are removed; the grace period itself (60 minutes without temperature damage for new players, `[temperature.grace]`) stays as it was (agent default, 2026-12-17) | grace off as well |
| D158 `mob-and-block-tweaks #11` | The villager's armor and clothes slots look like the player inventory's armor slots | each slot is the 18 px square at (7, 7) of the inventory texture (vanilla and the Engineers GUIs pack as they are), plus the texture's column left of and row above the first slot; the right and bottom ring pixels are left out because vanilla's next slot and player box start there; both rows show the empty-armor-slot icons (helmet, chestplate, leggings, boots) from the slots; the old chest-texture frame is gone from the worn slots, the villager box keeps it (agent default, 2026-12-17) | the chest-texture frame |
| D159 `mob-and-block-tweaks #11` | Other clothing bonuses in both slots: vanilla checks powder snow walking (leather boots) and freeze immunity (leather armor) on armor slots only, and does it for villagers too | the pack's warm-feet check (powder snow and snow layers) counts the clothes feet slot as well as the armor feet slot, and a freeze immune wearable in any clothes slot stops a villager freezing, as one in an armor slot does (agent default, 2026-12-17) | armor slots only |
| D160 `mob-and-block-tweaks #11` | Hover descriptions and the armor button label | tooltips on the Armor and Clothes plaques and on empty slots of each row (wrapped at 190 px); the armor button label is drawn at 0.75 scale, centered, smaller still if a translation is wider (agent default, 2026-12-17) | a fixed button font |

## Roads

| # | Question | Default (agent default, 2026-12-17) | Other choice |
|---|---|---|---|
| D115 `mod-integration #212` | How does a player pick a destination before the travel map is approved? | a list of discovered signs with distance, drawn with Via Romana's own art | no travel until the map is there |
| D116 `mod-integration #212` | How does the player get the 2.2.3 file? | the game downloads it from Modrinth at the first start, as for the Create 6 looks; it is never in the pack's files. If that fails: the addon is off and a chat line says what is missing | every player adds it by hand |
| D117 review, `mod-integration #229` | When is a sign discovered? | charted, clicked, or passed within 10 blocks | only when clicked |
| D118 review | How fast is a charted road? | 1.40, as Via Romana 2 and as concrete here; faster blocks keep their own speed | 1.25, like brick |
| D119 review | Drawn terrain | the server draws it from chunks that are loaded anyway, 10 chunks around the roads ([options](design_via_romana_map.md)) | none |
| D120 review | Terrain in the Nether and in caves | none, roads on plain parchment | a slice at the road's height |
| D121 review, `mod-integration #230` | Drawing the roads on Xaero's World Map works, without changing Xaero's mod. Before or instead of the drawn terrain? | after the travel map; terrain stays | Xaero layer first, terrain dropped |
| D123 `mod-integration #213` | What may a trail not touch? | claimed land of others, block entities and what carries them; at most 8 blocks change per tick | no limit in claims |
| D124 `mod-integration #214` | Snow needs two places in Snow Real Magic, not one | both are hooked, first and further layers; blizzard snow and hand-placed snow are unchanged | first layer only |
| D150 `mod-integration #212` | Via Romana 2's Charting Map opens a charting screen; without the travel map review there is none to copy | no screen: right click starts a walk, right click again finishes it, sneak and right click cancels; messages above the hotbar. A right click on a sign adds it to the nearest node within 8 blocks, or opens the sign editor when it is linked. Recipe as Via Romana 2: map, ink sac, feather, string (agent default, 2026-12-17) | a charting screen in the donor's art |
| D151 `mod-integration #212` | D117 (when a sign counts as discovered) waits for your review, but travel needs discovery now | charted to, added, or clicked by the player; passing by does not count until D117 is answered (agent default, 2026-12-17) | also passing within 10 blocks, as D117's default |
| D152 `mod-integration #212` | How is a linked sign broken, when a left click opens the destination list? | sneak and break it as any block; Via Romana 1.1.3's own left-click listener is off while the addon is on, so 1.1.3 no longer starts its two-sign linking. The node keeps the path and loses the sign (agent default, 2026-12-17) | unlink in the editor first |
| D153 `mod-integration #212` | A sign read from an old 1.1.3 link has no recorded linker | only operators may edit it; the first operator who saves it becomes its linker (agent default, 2026-12-17) | any player may claim it |
| D154 `mod-integration #212` | 1.1.3's dimension list in the pack's `via_romana_config.toml` says `minecraft:nether`, not `minecraft:the_nether`, so the Nether is not allowed, in 1.1.3 too | kept: charting and travel follow the list as it is (agent default, 2026-12-17) | correct the id so the Nether is allowed |

## New blocks

| # | Question | Default (agent default, 2026-12-17) | Other choice |
|---|---|---|---|
| D122 `mod-integration #201` | R94: "all the blocks that mod adds". 64 of them and the gauge color machines of Create 6, which the pack does not have | the 101 vault and container blocks; own jar with the mod's own ids | also wait for the rest with a Create 6 update |
| D132 `mod-integration #201` | Create: Design n' Decor (installed) already has a Red, Green and Blue "Container" that work like Create vaults, with their own look | both stay: Design n' Decor's three and the 101 new blocks; nothing merged or hidden | hide or merge Design n' Decor's three |
| D133 `mod-integration #201` | The wrench turns a vault upright or back by swapping the block, so the turned block drops its items on the ground (as upstream; Create's own vault cannot be turned this way at all) | as upstream: the items drop | the items stay inside |
| D134 `mod-integration #201` | Upstream ships a resource pack "C:VV Legacy Vaults" (an older look of the colored item vaults); in 0.2.0 its files sit at paths the mod never reads | left out | port it with fixed paths |
| D135 `mod-integration #201` | Upright blocks are named as upstream: "Red Vertical Item Vault", "Vertical Shipping Container" | upstream's names | "Upright ..." |
| D136 `mod-integration #201` | "JEI: one group per type": the pack's JEI 11 cannot fold items into groups | own creative tab "Create: Vibrant Vaults" in groups (per shape: lying, then upright; undyed first, then the 16 colors in dye order), which the JEI list follows; all 101 shown | hide the dyed ones from the list |
