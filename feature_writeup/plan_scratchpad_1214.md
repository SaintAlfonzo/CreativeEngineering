# Scratchpad batch 2026-12-14 plan (2026-12-14)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_scratchpad_1214.md --open`. Open decisions:
[plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | player config "force/dont_override push options" | Add a force option (per-file version) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R2 | "reduce long lint checks, dont scan documentation" | Install gate runs code checks only | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R3 | "thunder in desert" / "disable sand winds on rain" | Sand winds during thunder only, taller and wider | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R4 | "backport 2.0 features" (Via Romana) | 2.0 features before desire paths; both as an addon on 1.1.3 with the 2.0 jar as optional donor; no backport jar | 2026-12-14 | chat 2026-12-14 |
| R5 | "snowy conversion ... sooner than layers" | Layer-by-layer melting applies to snowy-turning blocks; removing snowy is one more step after all layers are gone; mining the snow skips it (replaces the D9 default in plan_scratch_fixes_1213) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R6 | moved | Oxidation: R56 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R7 | "more uses for rose gold" | Own shaped recipes for gear; golden recipes stop accepting rose gold (reverses recipes/metal #7) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R8 | "witch hats ... new tier" | Two tiers for now: novice (default) and master (all others); new hats pinned for later; hats move to Creative Magic then | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R9 | "freezing immunity" | A new Cold Immunity effect and potion; dragon armor unchanged | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R10 | "mca needs better ... armor system" | File the armor overwrite as a bug now, ahead of the rework | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R11 | "cannon ball into existing" | Backport the Supplementaries cannon first; investigate Old Guns cannonballs and merge or cut; widen the brazier search | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R12 | "temperate clothes" / "fix terrible naming" | Names used everywhere: Warm clothing, Very warm clothing, Cool clothing, Temperate clothing | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R13 | "range around cradle" | Awareness is held by the main mob claiming the colony chunks: only the large one if a large exists, the last small one if the rest are destroyed | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R14 | moved | Oxidation: R61 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R15 | moved | Oxidation: R57 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R16 | moved | Oxidation: R58 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R17 | moved | Oxidation: R59 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R18 | moved | Oxidation: R60 of [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | | |
| R19 | D1 (`process #17`) | Install gate budget 30 s, measured times replace estimates | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R20 | D2, D3 (`misc-gameplay #11`) | Test after 10 minutes without input (configurable). Ignored: marked AFK (out of sleep counts and AFK gains, invisible to mobs). Failed: repeats until passed; after 5 fails the player is let through | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R21 | D4 (`performance-and-server #46`) | Extend perf_suite: loop mode, feature selector, zipped report | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R22 | D8 (`mob-and-block-tweaks #11`) | Inventory open to family, friends, the village-player owner and creative players; armor, job and bed button commands limited to the same | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R23 | D9 (`interface #36`) | Buttons removed from pause and main menu; Cold Sweat also from Options | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R24 | D10 (`interface #37`) | New button left of the book; both icon buttons move down to the Options row | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R25 | D11 (`tooltips #27`) | Temperature text matches the temperature icon backgrounds; clothing families mirror it for warm, hot and cool; only the text naming the temperature or family is colored, not the header | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R26 | D15 (`biomes #28`) | Pinned for later | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R27 | D17 (`new-blocks #2`) | Surface mat block in mountain biomes, smelted; insulation now, fireproofing later | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R28 | D19 (`gear-tuning #7`) | Novice is today's copper hat (defense 2); gold, amethyst and diamond are master, defense slightly under the matching helmet | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R29 | D20 (`structure-contents #3`) | Agent lists each Philips block with its closest twin; the owner ticks | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R30 | D21 (`structure-contents #4`) | New mob mixes by ruin class | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R31 | D22 (`sky-structures #1`) | A third as often; unmatched biomes get the plain grass island; list every missing biome and which islands could go there | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R32 | D24 (`new-blocks #3`) | Crows rest on LV to HV wires, insulated or not, and on hemp, steel cable and the like, the same in basic and advanced mode, and take no electric damage in either. No perching on cables past a certain vertical angle; they attach to the local position of the cable. Joke option, enabled: a rare crow (5% by default) shows a fake FE buffer in WTHIT that fills the longer it sits (no wire is drained) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R33 | D25 (`metal-and-materials #3`) | Ingots are vanilla iron recolors; red electrum is the Updated Engineering electrum shape with the red ingot palette; IE silver takes the Caverns and Chasms silver palette and IE nickel its tin palette, both with `--drop-darkest 2` (previews in caves_and_chasms/, local only) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R34 | D26 (`interface #38`) | One third of the velocity and half the particles | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R35 | D28 (`dyeing #10`) | A fan or bellows blowing through a wet sponge beside a soap block; no new fluid | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R36 | D29 (`crops #70`) | The land bush stays; water gives double yield | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R37 | D31 (`tnt-and-portal #42`) | Investigate a client low-end preset without the cross-portal view first | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R38 | D32 (`biomes #29`) | No water; first investigate existing biome mods that have a dead End biome | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R39 | D33 (`mod-integration #195`) | Tooth pillars are bone blocks only | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R40 | D34 (`mod-integration #197`) | Reuse Flesh That Hates infected_pillager | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R41 | D35 (`mod-integration #199`) | Includes small whole wrecks | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R42 | D36 (`new-blocks #4`) | Pinned for later | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R43 | D37 (`mod-integration #200`) | Incubator range (70 small, 210 big); 10 flesh blocks broken or 1 attack, flesh stepped on also counts; forget after 3 days | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R44 | D38 (`interface #39`) | A hat in the removed slot returns to the inventory | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R45 | D39 (`mod-integration #201`) | Agent searches mod sites and local jars | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R46 | D40 (`feature-porting #2`) | The cannon goes into Creative Compat | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R47 | D41 (`pillagers #9`) | Part of the unified pillager spawn audit (`pillagers #10`) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R48 | D42 (`decor-and-framed-blocks #8`) | Pinned until the train hull and boiler merge | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R49 | D43 (`decor-and-framed-blocks #9`) | Pinned until the train hull and boiler merge | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R50 | D44 (`decor-and-framed-blocks #10`) | Pinned until the train hull and boiler merge | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R51 | D50 (`interface #41`) | By priority: death, lost, revival or return, gain, info; other mods' lines are never overwritten | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R52 | D51 (`tnt-and-portal #43`) | Crying obsidian ruin kept at the burst; effects for any ignition; 16 of 64 durability | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R53 | D52 (`tnt-and-portal #44`) | Permanent enchantability, shown on the Attributes screen | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R54 | D53 (`kitchen #45`) | Pinned for later | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R55 | D54 (`mod-integration #210`) | Both whole human-made skins and part layers combined at selection | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R56 | D56 (`mob-and-block-tweaks #12`) | Feathers pop out in separate directions at the same time; drops set to 2 to 4 | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R57 | D57 (`metal-and-materials #4`) | Create Deco gold shapes in rose gold | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R58 | D58 (`gear-tuning #9`) | Rose gold takes the better of copper and gold in every stat; art is the gold gear recolored with the rose gold palette, renders first | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R59 | D59 (`mod-integration #213`) | Boots plus a craftable tome that toggles it, also a keybind | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R60 | D60 (`mod-integration #213`) | Per-chunk footsteps plus leave and rejoin points; points and trampling first, then widening, then branching | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R61 | "pin for now, mark an in game review of all cannonballs" | `feature-porting #2` and `mod-integration #202` Pinned (the Supplementaries license forbids ports and AI rewrites, replaces R11 and R46 for now); owner review in [user_checks.md](testing/user_checks.md) | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R62 | "rose gold ingot palette looks good" (`gear-tuning #9`, `metal-and-materials #4`) | Gear in the rose gold ingot palette ([preview](renders/opening_1216/rose_gold.png), row B); decor keeps the block palette ([preview](renders/rose_gold_decor.png)). *Reading:* approved for building, wooden handles kept | 2026-12-16 | chat 2026-12-16 |
| R63 | Rose gold in golden recipes: "pin for later" | *Reading:* R7 applies to golden tools and armor for now; the golden apple and golden food are unchanged | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R64 | Flesh structures: "pin for later" | `mod-integration #197`, `#198`, `#199` Pinned | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R65 | "use kelp and cranberry bushes on top for cranberry crops currently" (`crops #70`) | Kelp stem in the `cranberry_bush_0` palette, existing bush stages above the water ([sheet](renders/opening_1216/asbestos_cranberry.png), row B) | 2026-12-16 | chat 2026-12-16 |
| R66 | "keep asbestos pinned" | `new-blocks #2` Pinned | 2026-12-16 | chat 2026-12-16 |
| R67 | Ingots, Philips Ruins blocks: "pin for later" | `metal-and-materials #3`, `structure-contents #3` Pinned | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R68 | Agent defaults for plan M: "pin for later" | `tnt-and-portal #44`, `misc-gameplay #11`, `gear-tuning #7`, `biomes #29` Pinned | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R69 | Design docs: "Early, alongside" | The five design docs are written while plans O and A are built | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R70 | D63 (`recipes/metal #7`) | Gear (golden tools and armor) needs real gold; golden food, including the golden apple, takes any gold (rose gold too). Gear is the only part that needs real gold; replaces R63's reading | 2026-12-16 | owner, 2026-12-16 |
| R71 | D64 (`mod-integration #197` to `#199`) | The owner builds houses and greenhouse later (`#197`, `#198` stay Pinned); bile lakes use Biomancy's bile and acid fluid, no new Bile fluid; the agent scripts bone shipwrecks and placement (`#199` unpinned) | 2026-12-16 | owner, 2026-12-16 |
| R72 | D66 (`metal-and-materials #3`) | Redraw only the three ingots of R33 (red electrum, silver, nickel); unpinned | 2026-12-16 | owner, 2026-12-16 |
| R73 | D68 (`tnt-and-portal #44`) | +5 enchantability, once, kept through death; unpinned | 2026-12-16 | owner, 2026-12-16 |
| R74 | D69 (`misc-gameplay #11`) | While AFK: counts for sleep, mobs cannot see the player, the world is blurred while in the captcha, and chunks stop ticking and loading while in the captcha (aggressive, configurable, default on); unpinned | 2026-12-16 | owner, 2026-12-16 |
| R75 | D70 (`gear-tuning #7`) | Novice hat has the leather helmet value; gold, iron and diamond hats match their helmets; amethyst sits between gold and diamond; unpinned | 2026-12-16 | owner, 2026-12-16 |
| R76 | D72 (`mod-integration #211`, `#212`) | Everything is built first except the travel map, path speed and drawn terrain, which are defined in the design doc first (`mod-integration #229`); investigate drawing the path on Xaero's map, even only via the Via Romana map widget outline and controls (`#230`); signs not discovered cannot be traveled to and no path is drawn to them | 2026-12-16 | owner, 2026-12-16 |
| R77 | D73 | Replaced: old links are read once and keep working, dashed until charted again | 2026-12-16 | owner, 2026-12-16 |
| R78 | D74 | The addon requires the donor jar; no vanilla-style fallback screens | 2026-12-16 | owner, 2026-12-16 |
| R79 | D75 | Creative Paths mod holds all Via Romana behavior and acts as the backport addon | 2026-12-16 | owner, 2026-12-16 |
| R80 | D76 (`mod-integration #213`) | Any block in the ground list may change, placed or not | 2026-12-16 | owner, 2026-12-16 |
| R81 | D77 | 8 chunks and 5 minutes | 2026-12-16 | owner, 2026-12-16 |
| R82 | D78 | The tome is a green or brown dyed book; the delete tool uses the same texture as the Via Romana tool | 2026-12-16 | owner, 2026-12-16 |
| R83 | D79 | Up to 80 percent fewer snow layers on the best paths, about 20 percent on a plain footpath | 2026-12-16 | owner, 2026-12-16 |
| R84 | D80 to D82 (`mod-integration #200`) | Living mobs walk to a remembered spot and new spawns favor it; extra spawns until the tank is half empty; hotbar message "The flesh has noticed you."; design approved with these | 2026-12-16 | owner, 2026-12-16 |
| R85 | D83 to D86 (`mob-and-block-tweaks #11`) | Allowed players take and put in anything except guards' free armor; four clothing slots; villagers get weather clothing from their own inventory and also from chests in their home; a friend is 40 hearts or any rank in a village; design approved with these | 2026-12-16 | owner, 2026-12-16 |
| R86 | D88, D89 (`mod-integration #210`) | Pinned for a later low-priority skin customization item (outfits to remove, mixable parts); marked in design_mca_clothes.md | 2026-12-16 | owner, 2026-12-16 |
| R87 | D90 (`interface #36`, `releases #7`) | Replace the five client files once at the next release (`interface #43`); the old ones stay in config/creativecommon/replaced_player_files/ | 2026-12-16 | owner, 2026-12-16 |
| R88 | D93 (`mod-integration #209`) | Install nothing; `kitchen #45` design starts from Cuisine Delight's skillet rules when unpinned | 2026-12-16 | owner, 2026-12-16 |
| R89 | D94 (`mod-updates #6`) | Leave out all newer Supplementaries features; the cannonball is the only one still open (D61) | 2026-12-16 | owner, 2026-12-16 |
| R90 | D95 (`performance-and-server #47`) | Update Distant Horizons to 3.4.1 and measure; no Turbo (`performance-and-server #49`) | 2026-12-16 | owner, 2026-12-16 |
| R91 | D96 (`tnt-and-portal #42`) | A client option: Nether portal blocks show purple with a black starry void texture on the far end until the player walks through | 2026-12-16 | owner, 2026-12-16 |
| R92 | D98 (`metal-and-materials #4`) | a: the game makes the rose gold Create Deco sprites at load from the player's Create Deco jar and the rose gold block; no Create Deco art in our jars; small client part | 2026-12-16 | owner, 2026-12-16 |
| R93 | D99 (`interface #36`) | a: hide the Dreams & Desires config button (`mainMenuConfigButtonRow` and `ingameMenuConfigButtonRow` 0 in `create_dd-client.toml`) | 2026-12-16 | owner, 2026-12-16 |
| R94 | D91, D92 (`mod-integration #201`) | Use Vibrant Vaults (MIT, jar in the decompiled mods) and add all the blocks that mod adds. Vault types and colors may not be mixed (a vault multiblock only joins the same color and type). Every shipping container item gets a tooltip like "Acts as a Create vault"; functionally an item vault. The installed Create Deco question is moot. Textures need `sources.csv` rows when built; rows `mod-integration #232` and `#233` are not needed | 2026-12-16 | owner, 2026-12-16 |
| R95 | D97 (`sky-structures #1`) | Moot: Biomes O' Plenty is not loaded (its jar is only used for the flesh heap), so its 58 biomes do not matter; the climate-family direction (`sky-structures #3`) replaces options a to c | 2026-12-16 | owner, 2026-12-16 |
| R96 | D67 (`structure-contents #3`; [sheet](renders/philips_ruins_duplicates.png)) | Sand bricks (sandstone, red sandstone, soul sand bricks) merge into Quark's equivalents; sandstone and red sandstone tiles also merge into Quark's sandstone bricks and red sandstone bricks (corrected by the owner, 2026-12-16); cracked bone and bone chunk blocks kept (flesh heap spawns cracked bone in place of bone blocks, same axis: `structure-contents #6`); dark brick -> Create cut scorchia bricks; mossy dark brick -> Create small scorchia brick; obsidian brick set kept; bone bricks set kept (skull on chiseled bone bricks toned down, wither skeleton version checked: `structure-contents #7`); sculk bone set merges into the bone (bricks) blocks; frozen prismarine set kept; frozen sea lantern not named, treated as kept (assumption) | 2026-12-16 | owner, 2026-12-16 |
| R97 | D65 (`new-blocks #2`) | Asbestos art: the ore in stone is the coal shape in the calcite palette (white ore); the item is the charcoal shape in the polished diorite palette (sheets: [shapes](renders/asbestos_ore_shapes.png), [blob shapes](renders/asbestos_blob_shapes.png)). Names: the ore block is "Mountain Leather"; the item is "Raw Asbestos"; smelting the ore block gives Raw Asbestos (reading of the owner's words, to confirm: the old row said smelted to asbestos, so a later step from Raw Asbestos to a finished asbestos may remain). The row stays Pinned (owner, 2026-12-16). |
| R98 | Chiseled bone bricks skull (`structure-contents #7`) | Option C: fractured bone bricks palette with 25% of the original kept ([renders](renders/owner_looks_1216.png), bottom row) | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R99 | Desire path tome (`mod-integration #213`, R82) | Patchouli's brown book sprite, referenced, not copied | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R100 | Travel map, path speed, drawn terrain (`mod-integration #229`, R76) | Define in the design doc, then stop for the owner's review; the rest of the addon is built | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R101 | Bile (`mod-integration #196`, `#199`) | All of `mod-integration #77` is pulled into this plan: lakes and falls, rename to Bile, placeable in the Nether, acid damage, item floating. `#78` and `#79` stay out | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R102 | Distant Horizons 3.4.1 (`performance-and-server #49`, R90) | Replaced 2026-12-27 by the owner: the update goes in, Compat's tweaks follow it, no more testing ([perf.md](perf.md) 21.1). Before: test only: measured on throwaway worlds, with the Nether teleport crash retest; `mods/` keeps 3.0.2-b until the owner decides from the numbers | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R103 | D100 to D105, D107, D108, D106 (`gear-tuning #7`, `tnt-and-portal #44`, `structure-contents #3`, `#6`, `metal-and-materials #3`, `#4`, `tnt-and-portal #42`) | Built defaults stand. D106 changed: Updated Engineering is All Rights Reserved, so no art from it may be used; every swap that starts from it is to be replaced (`texture-tooling #9`: 51 baked sprites listed in `sources.csv`, plus the load-time silver, nickel and red electrum ingots). The at-load texture work is to be benchmarked (`performance-and-server #51`). The Philips Ruins source stays on the D106 default until ruled | 2026-12-17 | owner, 2026-12-17 |
| R104 | D110, D111, D112, D128 to D131 (`mod-integration #77`, `#199`, `#200`) | The Bile item is not renamed before an in-game check of the clash with Biomancy's Bile (`mod-integration #243`). Acid inflicts its own "acid" damage type as lava inflicts fire damage; Bile is a fluid players swim in. Wreck chests use Biomancy's own chest loot table. A player fires the stepped-on-block event when touching flesh blocks; the check starts only in claimed chunks; each player handles their own cooldown. D112, D129, D130 stand | 2026-12-17 | owner, 2026-12-17 |
| R105 | D113, D114 (`misc-gameplay #11`, `mob-and-block-tweaks #11`) | AFK rules are off in singleplayer. D114 stays Merchant (owner confirmed 2026-12-17); all MCA rank tiers and their thresholds are to be written down (`mob-and-block-tweaks #19`, [note](agent_notes/mca-village-ranks.md)). Screenshots of boats, bells and similar in the world are partly obstructed: noted in [user_checks.md](testing/user_checks.md) | 2026-12-17 | owner, 2026-12-17 |
| R106 | D142 to D149 (`mob-and-block-tweaks #11`) | D142/D148 changed: with clothing and armor in one slot the clothing is drawn; the villager's armor is drawn while it is under attack; armor set to "only when attacked" stays equipped in the armor slot while clothing is worn over it. D143 and D144 stand; D145 to D149 approved as built. A code session follows | 2026-12-17 | owner, 2026-12-17 |
| R107 | D115 to D121, D123, D124, D150 to D154 (`mod-integration #212`, `#213`, `#214`, `#229`, `#230`; [design](design_via_romana_map.md)) | D117/D151: a sign is discovered when charted, added, clicked or passed within 10 blocks. D118: Via Romana never changes road speed; the pack's block runner mechanics cover speed (no 1.40 or 1.25). D119 to D121: the pack draws no terrain; terrain comes only from Xaero's. New map view: a fixed-zoom window drawn with Xaero's map, draggable to the edges of the discovered Xaero's map, with the paths on top in two colors (discovered, undiscovered); undiscovered paths are cut off at unknown terrain. The same drawing can be switched on in Xaero's World Map with a toggle button. This replaces the drawn-terrain design. No paths in caves (no path point below y=48) and none in other dimensions, so D154's Nether id question is moot. D115: travel over paths through the GUI is instant; the sign-on-paper list is the map's fallback. D116, D123, D124, D150, D152, D153 stand | 2026-12-17 | owner, 2026-12-17 |
| R108 | D122, D125 to D127, D132 to D136 (`mod-integration #201`, `metal-and-materials #3`, `#4`) | D132: Create: Design n' Decor's Red, Green and Blue Container blocks are dropped (mechanism: the pack's removed-items list pushes their ids, which hides them in JEI and strips tags; recipes and loot need their own removal; row `mod-integration #244`). D133: a wrench turn must not break a vault: the turned block keeps its content by distributing the items into the vault blocks that remain, so every item lands in the full vaults left (row `mod-integration #245`; design note in that row). D136: no own creative tab for Vibrant Vaults. D127: rose gold blocks depend on MCA loading and are not registered without it. D122, D134, D135, D125, D126 stand (D125: Updated Engineering art is all rights reserved per R103/R106, covered by `texture-tooling #9`) | 2026-12-17 | owner, 2026-12-17 |
| R109 | D137 to D141, D156 to D160 (`mob-and-block-tweaks #11`) | D156 revised: armor in the villager's armor slots applies temperature effects like clothing. When a villager wears armor and no clothes, a dimmed copy of that armor piece is drawn in the clothing slot; it must not block shift-click or placing an item into the clothing slot. D137 to D141, D157, D159, D160 stand. D158 defined in plain words: the slot frame art is the 18 px square of the vanilla (or Engineers GUIs) inventory texture that frames its armor slots, plus the texture's one-pixel column to the left and row above the first slot; the right and bottom edge pixels are left out because the next slot and the player box start there; empty slots show the empty-armor-slot icons (helmet, chestplate, leggings, boots) as the player inventory does; the villager box keeps the old chest-texture frame. D158 stands pending the owner's reading of this definition. A code session follows | 2026-12-17 | owner, 2026-12-17 |
| R110 | D155 (`mob-and-block-tweaks #11`) | D155 changed: the villager screen's labels are evenly spaced; the armor slots form a 2x4 grid placed evenly between the labels, with enough space between the labels that the 2x4 has clearance; a gold border in the Engineers GUIs palette is drawn around the villager render, and the render moves accordingly. Replaces the plaque and level-line layout of the default. A code session follows | 2026-12-17 | owner, 2026-12-17 |
| R111 | D165, Distant Horizons 3.4.1's new effects (`performance-and-server #49`) | On in the pack: plant models, with the block models they need, and the extra cloud layers. Off: textures and anti-aliasing. Recommended was all off; all five together cost 21 to 34 % of the frame rate, these three were not measured alone ([perf.md](perf.md) 21.1) | 2026-12-27 | chat 2026-12-27 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `releases #7` (`process #17` is Complete) | agent | yes | tool tests pass; first real update open | none |
| 2 | `mod-integration #211` | agent | report written | not run | approval (D72 to D89) |
| 3 | `mod-integration #212` | agent | design written | not run | approval |
| 4 | `mod-integration #213`, `mod-integration #214` | agent | no | not run | after step 3 |
| 5 | `feature-porting #2`, `mod-integration #202` | agent | no | not run | Pinned (R61) |
| 6 | `mod-integration #217` (Portable Wardrobe key crashes the client outside a world) | agent | yes | client row CQ-BUG-03 | none |

The other rows have no order between them.

## Before building

- Design doc first: MCA villager inventory, cooking minigames, the Via Romana addon (its comparison row comes first),
  flesh colony awareness (in [plan_flesh_2.md](plan_flesh_2.md)).
- Written 2026-12-16, waiting for approval (D72 to D89 in
  [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md)):
  [Via Romana addon](design_via_romana_addon.md) with the 2.x comparison, [desire paths](design_desire_paths.md),
  [flesh colony awareness](plan_flesh_2.md#7-flesh-colony-awareness-design-2026-12-16),
  [MCA villager inventory](design_mca_villager_inventory.md), [MCA clothes](design_mca_clothes.md).
- Via Romana license: the installed 1.1.3 jar says All Rights Reserved; the author's current
  [Responsive Source License](https://github.com/RasaNovum/responsive-source-license/blob/main/LICENSE.md) allows
  addons that do not bundle its code or assets, and needs permission to distribute a backport (read through a
  summarizing fetch; reread the text before publishing).
- Already covered, no new row: temperature GUI and thermometer widget (plan_cold_sweat.md 11.1), the freezing potion
  (Potion of Frost), trial chambers as their own backport (plan_caves_and_chasms.md R20), client settings store
  (`releases #6`).

## Build notes (2026-12-16, code and jars read, nothing run)

| Row | Finding |
|---|---|
| `mod-integration #208` | `frontlight.json` and `frontlight_off.json` have 1 element, `frontlight_item.json` has 3 (`kubejs/assets/design_decor/models/block/copper_floodlight/`) |
| `locate #8` | `DistantClip.fillBand` adds water only where y 48 is already water in an ocean biome; cause not proven, retest with the clip off |
| `interface #41` | the sender exists (`HotbarMessages`), pet lines have their own 3 s queue (`PetLines`); the handler is missing |
| `interface #38` | Effective's "splash abundance" to 50 plus a velocity mixin |
| `names #17` | the item is `create_dd:item_stockpile`, named in `namechanges.js` |
| `sky-structures #1` | two systems place islands: the mod's `SkyIslands.java` (150 in a million) and our `sky_island` structure (spacing 64). Both change; overlaps `structures/sky #4` |
| `structure-contents #4` | the mob mixes (R30) are still to be drafted; `spawn_boxes.json` |
| `mod-integration #201` | three Modrinth searches found no shipping-container mod; CurseForge unchecked |
| `mod-integration #196` | the Bile fluid (`mod-integration #77`) is not built |
| `mod-updates #6` | any ported Supplementaries feature meets the same license as the cannon |
| `biomes #29` (pinned) | no jar in `mods/` has a dead coral End biome; two Modrinth searches found none |
| `gear-tuning #9` | rose gold recipes: `kubejs/data/creativeengineering/kubejs/metal/rose_gold_interchange.js` covers gear and food in one script |

Build groups: bugs (`mod-integration #208`, `#217`, `locate #8`); `releases #7`; interface (`interface #36`, `#37`, `#38`,
`#41`, `tooltips #27`, `names #17`); portal (`tnt-and-portal #43`); metals (`gear-tuning #9`, `metal-and-materials #4`);
world (`sky-structures #1`, `structure-contents #4`); blocks and mobs (`new-blocks #3`, `crops #70`, `dyeing #10`,
`mob-and-block-tweaks #12`); flesh (`mod-integration #195`); tooling (`generators-and-tests #76`, `#77`,
`performance-and-server #46`); reports (`mod-integration #201`, `#209`, `#211`, `mod-updates #6`,
`performance-and-server #47`, `tnt-and-portal #42`).

## Running changes

- 2026-12-17: plan 5 finish docs for parts 1 to 11 (owner: "Finish docs now, part 12 later"). Writeups: [creative_paths.md](creative_paths.md),
  [vibrant_vaults.md](vibrant_vaults.md) (new), [design_mca_villager_inventory.md](design_mca_villager_inventory.md) 7 and 8,
  [gear_tuning.md](gear_tuning.md) 2.12, [nether_portal.md](nether_portal.md) 2.4, [immersive_portals.md](immersive_portals.md) 2.5,
  [item_merges.md](item_merges.md) 6.2, [visceral_heap.md](visceral_heap.md) 8, [creative_flesh.md](creative_flesh.md) 12.1,
  [texture_sources.md](texture_sources.md) 7.1, [creative_compat.md](creative_compat.md) 1.2, [creative_atmosphere.md](creative_atmosphere.md) 3.3,
  [tooltips.md](tooltips.md); owner looks in [user_checks.md](testing/user_checks.md) ("Misc, plan 5"); changelog families Visceral Heap, AFK Test,
  Villager Inventory, Paths and Vaults plus bullets in Gear, Mobs and World. Built and not yet changed after rulings: R104 (acid damage type,
  wreck chest table, stepped-on rule), R105 (AFK off in singleplayer), R106, R109, R110 (villager drawing, armor temperature, screen layout),
  R108 (`mod-integration #244`, `#245`). Part 12 (desire paths `#213`, snow `#214`) and the map view (`#246`) are not built.
- 2026-12-17: [build brief](briefs/misc_2026-12-17.md) of the open rows in 12 parts, defaults D100 to D124 in the decisions doc, test rows
  r1221a (not run). `mod-integration #229` and `#230` written as [design_via_romana_map.md](design_via_romana_map.md); `#229` waits for the review
  (R100). Nothing built.
- 2026-12-16: every row that needed no approval, pin or missing part is built, installed and tested (runs r1216o, r1216m2,
  r1216g; verdicts in [scratch_run_2026-12-16.md](testing/scratch_run_2026-12-16.md)). Open: `mod-integration #196` waits for the bile fluid
  (`#77`), `tnt-and-portal #42` for D96, the design rows for approval.
- 2026-12-16: five design docs written (D72 to D89); their rows wait for approval.
- 2026-12-14: intake of the human scratchpad; rows added, nothing built.
- 2026-12-15: `mod-integration #217` added: a scratch client crashed when a key press reached Portable Wardrobe while loading (null connection in its key mapping); fix is a connection check in a mixin or a patched send, not built.
- 2026-12-15: temperature, sandstorm and physics rows and their questions moved to
  [plan_creative_atmosphere.md](plan_creative_atmosphere.md); R3, R9 and R12 are repeated in its section 13.4.

## Owner notes (verbatim, 2026-12-14)

```text
- reduce long lint checks, dont scan documentation or different scan levels
- what other pack tooling/processes can be sped up? what is executed too often and slows development?

- prevent baby mobs from spawning w/ clothing

- swap unneeded/duplicate philips ruins blocks

- enforce floating island tree/biome type by surface biome, lower frequency

- sandstorms
    - thunder in desert
        - currently renders sand winds? investigate, increase vertical render height by 1.5x and wider particle range 
            - disable sand winds on rain
    - deposit sand piles 

- magma blocks should give burning on contact, (heat water to burning on contact, heat water to hot 1 block out from that, and heat water to warm 1 block out from that), and (heat air to hot on contact, warm 1 block out from that)
    - magma blockw ater seems to work, 

- curios double row
    - remove 'cosmetic head' slot
    - put 2nd/3rd row in same spot as cosmetic head slot, not a new widget
    - icons and icon slots are now unaligned, check dev screenshot 12/14 5:48pm

- clothing that pulls towards center should be 'temperate' clothes

- distant horizions oceans render as empty before generation

- cobblestone snowy walls, and other snowloggable and snowy conversion blocks
    - execute snowy conversion like usual, sooner than layers
    - then fill with layers like usual
    - layer-by-layer removal doesnt turn the snowy block back to normal, mining the snow turns the snowy block back to normal

- show villager heat on mca interact screen

- mca needs better villager inventory and armor system
    - access items in inventory, armor equipped
    - split clothing and armor slots like players, render any armor over worn clothing
    - automatically wear temp appropriate clothing from inventory
    - keep 'armor all the time/only when under attack' options for armor, store armor in inventory

- crows rest on insulated wires, any wires in advanced mode

- convert philips ruins spawners for spawn boxes

- trial chamber backport
- change all ingots to new vanilla ingot shape w/ palette swap (some already look good, review feature_writeup/caves_and_chasms/all_metals.png)

- water splash particles from moving water should have less vertical lift

- hide cold sweat config on pause screen
    - also tweaked controllers, create, quark, vintage improvements
    - add a pause screen button like the whats new that brings up creates 'access config of other mods' screen

- copper shield oxidation?

- rename item stockpile to item silo
    - investigate shipping container item vault mod source

- unified colors on tooltips for information
    - clothing/temp info seems random

- temp icons shouldnt show in creative and temp effects shouldnt apply
    - show w/ thermometer
- flip description of body and environment on hover

- merge blocky siege brazier, cannon ball into existing in pack (supps cannonball)

- blocky siege ships need more/better pillagers

- water wetness only applies if slab depth or greater water is stepped in, 1 second grace period. wetness amount is based on water exposure. walking in 1 block of water causes 50% wetness, brief exposure to water or walking through 1/2-1 blocks of water cause 25% wetness, rain starts at 25% wetness and increases to 50% wetness the longer outside, up to 3 minutes. fully submerged will give full wetness. droplet opacity is based on wetness %

- make train hull, boiler hitbox more accurate? extra width, sloped corners
    - train hull and boiler share recipe, stonecutting converts
    - review boilers/train hulls, design and decor large boilers

- oxidized
    - all copper building grouped in jei
        - all clean copper
        - exposed/weathered/oxidized families in the same order as clean, when availible
        - no waxed shown in jei
    - creative item pick grabs oxidation/waxed state
    - locked copper doors only show as half in copper test world
    - remove waterlogged states from copper test world
    - 'Oxidizes' tooltip on every item that undergoes oxidation, iron rust 
    - exposed (encased pipe, pump, fluid valve, hose pulley, item drain, spout, portable fluid interface, steam motor) has green dark inside of pipe, use non-encased pipe_inside_palette on these as well 
    - new fluid valve guage isnt rendering
    - wthit renders oxidized in their current state
    - copper door hitbox is tiny and unaligned
    - coin stacks and decorative coins need to be drops still
    - floodlight has no hood

- unified 'jukebox line' notification handler, never required but mediates multiple messages from difference sources with priority, shipped in creative compat
    - raspberry pie diet
    - cozy cats pet death, respawn, lost, and found

- water skin usable to convert lava to obsidian, even in nether
    - water skin has 4 fill/pour uses
- lava waterfalls in nether

- soapy bellowing/fan_blowing (instantly?) cleans dirty glass items/blocks, dyed items/blocks

- freezing potion
- freezing immunity
    - dragon armor
    - prevents body temp from dropping below chilly

- asbestos
    - 'mountain leather' in mountain biomes
    - smelted into asbestos
    - used as clothing insulation 
    - more uses

- lilypad regrowth
    - cut lilypad into lilypad clipping (1/4 texture of lily pad)
    - plant lilypad clipping on 2+ block underwater dirt
    - give base recolored sea grass texture and stem/bud when growing up
    - breaking lily pad leaves the stem with a bud directly below it

- make cranberries plantable underwater for better yield
    - grows like connected stem 'lily pad' plant idea in notes

- shrink rain overlay size, increase transparancy, set a higher driplet rate in thunder

- temp gui
    - center icon centered between hearts and food, 2nd icon centered between 2nd row if temps differ
    - with thermometer equiped in curios or in hotbar/slot, the default thermometer widget shows in the same place
        - only 3 borders for hot/cold temps, drop 2nd to last cold and 3rd to last warm

- witch hats
    - new tier smithed with high tier magic (sculk, end, nether materials), botania
    - diamond and gold should give defenses similar to their counterpart helmet but slightly lower, amethyst is slightly lower than iron, novice is slightly lower than copper. novice, apprentice, mage, master. novice is first, apprentice is existing, mage is echo, nether, misc materials, master is end materials. defense is still based on armor helmet. 

- flesh heap structures
    - teeth, sharp and round mostly vertical pillars from the floor and ceiling
    - bile lakes and ponds, bile-falls
    - twisted structures
        - flesh villager structures
            - manual built swaps of some common villager structures w/ flesh and biomancy blocks
            - frequently found hanging upside down from the ceiling or sticking sideways out of the wall
            - flesh pillager can spawn here
        - fleshy greenhouse
            - floor only
            - greenhouse made of flesh hosting flesh plants
        - bone shipwrecks
            - small pieces from every shipwreck shape mod swapped for bone
            - found in bile lakes
    - flesh bed, which allows sleeping upside down from the ceiling or sideways on a wall
        - bed 'hugs' you
    - flesh heap awareness
        - wider chunk range around cradle that alerts all flesh mobs of the cradle if too many flesh blocks are touched or if flesh mobs are attacked within the range
        - remember location and prioritize investigation/resources spent on spawning mobs close to spot
        - will continue to follow player if they touch more flesh blocks, making more awareness updates 
        - awareness is tied to a y-level chunk (chunklet?), and only updates if another awareness event happens in a different 32x32x32
        - hotbar message when made aware 

- audit all warm/chilly, warm/cold, cool clothing bonuses
    - fix terrible naming

- via romana
    - backport 2.0 features, check later jar
    - path traffic/size/surface (however actually tracked in mod) impacts snow forming on paths, better paths have a lower chance of forming snow layers
    - add desire path system
        - new secondary path system utilizes via romana systems
        - activated by wearing any boots and manually toggling (somehow)
            - keeps track of when player(player only system) is walking on via romana paths
        - coordinates are noted on the path when a player leaves the path onto fresh ground (grasses, dirt, snow (up to 3 layers), others). discard coords if player continues on original path
        - after enough coordinate notes in a specfic area, a desire point is create 
        - desire points are rough approximations of the start of a desire path
            - using the desire point (doesnt return to main path) 
                - determine destination
                    - track where players rejoin paths
                    - enough return destinations creates another desire point in the same way as the first
                    - desire path tracking works for entering or leaving at both points now
                    - first step, more specific tracking doesnt occur until destination is found
                - keep track of the specific non-path blocks that players walk on as leaving and returning to the path
                    - refine the desire point position, and ensure the behavior is valid for a desire path. config options can prevent path generation if enter and leave points are too far apart, wandering through 1 chunk field strip in a roughly random place starting and ending each time shouldnt count
                - concurrently keep track of the world-path of players, ensure using a fast way to compare similarities of players world paths
                    - total/max/average variation from each other 
                - enough similar paths forms desire paths, and path blocks start forming
                - players turn fresh ground to path blocks when stepping on them on newly defined paths
                - path starts as conversions of the fork point according to the enter and leave paths players take, with high detail
                - after split points are at least partially eroded by players, 'bread crumb' trail can be blueprinted on the average path, with lower detail
                - bread crumb trail becomes a shaky path, then a small footpath, then something resembling a village path in size/thickness, and a large path slightly bigger than this (requires a lot of traffic in its wide area)
                - path can amended if the players split off from the blueprinted path, return, and/or complete the path without converting blueprinted blocks when many remain uneroded 
                    - if significant enough conversion exists on the existing path, like in the case of a path upgrading but players redirecting, new path is used and old path becomes seperate branch off the desire path
                    - this assumes the desire points are still being traversed to and fro, and the new path decision happens far enough away from the fork points. attempted ammended paths that go near other unrelated paths without a desire point or too close to its own desire point are not created. these cases are handled by desire branches and desire point refining
        - desire paths are 'dormant' when players dont walk outside the path, and blocks are not converted/weathered
        
        - desire paths can branch off of dormant desire paths
            - notes coords when leaving desire path, discard coords if player continues on original desire path
        - desire paths can be manually deleted with a tool
            - used for destroying or maintaining the current size of a desire path without relying on dormant
            - desire path will not form over other final stage desire path blocks
        - max chunk length and time from original path/desire path before canceling search/tracking

- mod to store some players keybinds/resolutions/settings/client_configs on the server they join? (intake 2026-12-13 -> releases #6, plan_update_pipeline.md)
    - restore command allows reloading game with new settings, if pack needs fresh install for example. can apply stored diffs of configs after updates to client configs resets intented configs. requries a push from players, specification/select list?
    - require player to accept w/ command?

- nether portal failure
    - soul audio, purple particles in the would-be frame shape, 1/4 flint and steel damage
    - no damage explosion shortly (1/2 second) after w/ no particles, coming from the light point. dispels the purple particles into white on explosion and then nothing in 1 second
    - player gains flat bonus from first failed light (permanant enchantability bonus? other magic effect? display in stats tab)

- fall damage reduced by 50% in the end, scale to match fall speed, boost height required to take damage

- disable immersive portals nether portals on client-of-server's side? enable for low end machines, still requires loading screen?

- afk captcha test 'click the boats/minecarts/bells'
    - seen existing mod
    - dont kick if failed
    - make player invisible to mobs when in captcha

- end dead coral biome
    - check existing end biome mods in and out of pack

- immersive cooking minigames
    - minigames that take longer to cook food at existing stations
    - make optionally craftable for as many foods as possible on as many stations as possible
        - creating minigames is low priority in doing this, reusing minigames is also low but slightly higher
    - cooks in batches single minigame food craft, configurable rate per station
    - adds home-cooked flavor
        - lengthens comfort/nurishment, adds flavor slots
        - grilled should also lengthen comfort/nourishment when home-cooked is added, but for a shorter time
    - mods
        - cuisine delight
        - hands on delight
        - hands on series?
        - investigate others

- more mca clothes
    - mix and match some? as variant skins in dropdown style or multiple selectable cloths parts as an outfit style, and baking parts into a skin at selection?
    - in game clothing editor? out of game clothing on villager renderer?
    - remove ugly ones/tweaked outfits?

- item physics further
    - every non-standard item needs a weight
    - bouncy
        - heavier items bounce less
        - lighter items bounce more
        - sticky items, very light items dont bounce, and stick to the side (feathers, paper)
    - slippery
        - heavier items slide further, light items less far, sticky items dont slide
    - very light
        - item type
            - paper, feather, blueprint, maps
            - drops at low constant rate, item physics makes items rock back and forth, flip sometimes, like a falling feather/paper irl

- killing a chicken causes any feather drops to individually pop off with vertical and horizontal force in opposite directions, feather 'poof' noise, chicken feather drop chance

- more uses for rose gold
    - decorative
    - armor, weapons, tools
        - best of both toolsets

- soak test machine
    - currently controlled server usually idles
    - design scripts that can start a server, build/maintain load of desired features, measure performance and capture logs, restart upon failure, and export a result for owner and agent to analyze/debug and execute optimizations

- turbo for distant horizions, investigate
- supplementaries cannon balls?
    - should spawn in groups on beaches, underwater near shipwrecks, islands, randomly in ocean but more rare in warmer oceans
    - check newest jar in decompiled mods
    - investigate other features not in current version


- URGENT!!!!!!!!!!!!!! update pipeline for real players
    - how do players get the latest jars, configs, other tools/data/assets from updates?
    - atlauncher update push
        - investigate how this currently works in other packs
        - requires atlauncher for pack server (fine for private)
        - config force/dont_override push options
    
```
