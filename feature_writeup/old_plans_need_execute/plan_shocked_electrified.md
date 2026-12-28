# Shocked rework and electrified blocks: plan (2026-11-29)

Owner notes of 2026-11-29 (chat) turned into a plan through the intake process; three AskUserQuestion rounds the same
day. Nothing built. Shocked effect work belongs to Creative Common (effects are Common's since 2026-11-06,
plan_cb_polish.md); electrified lanes, pylons, Faraday gloves and the insulated block set belong to Creative Engineering.
Related: [effects.md](effects.md) (Shocked rows, EF-08), [energy_basic.md](energy_basic.md) (IE tiers),
[energy_advanced.md](energy_advanced.md) (advanced mode, PG -> IE tier mapping in section 3),
[power_grid.md](power_grid.md) (Power Grid wire touch damage).

## 1. Current state (premise checks)

| Thing | Today | Where |
|---|---|---|
| Shocked | Create Crafts & Additions `createaddition:shocking`: no walking, jumping works; capped at I; only source the Tesla coil | effects.md row "Shocked", `config/creativecommon-common.toml` levelCaps |
| Shock effects | only one exists (answered 2026-10-21) | TODO `potions/potions #9` |
| Electrified revolver | IE revolver with the Amplifier Electron Tubes upgrade `immersiveengineering:toolupgrade_revolver_electro` | stack_sizes.md |
| Live wires | IE uninsulated wires hurt on contact (copper 0.5, electrum 1.0, steel 1.5, `IEWireTypes.ShockingWire`); Power Grid wires: touch and cutting damage | briefs/potions_effects.md; `development/backportedPowerGrid/.../wire/EntityWireInteraction.java`, `BaseWireEntity.java:429` |
| Passthrough connector | IE Feedthrough `immersiveengineering:feedthrough` (hammer a connector into a block) | item_dict.js |
| Faraday armor | IE Faraday set; no gloves exist | DetailArmorBarCompat.java:164 |
| Electric damage | damage tag `creativecommon:electric` | creativeCommon `data/creativecommon/damage_tags/electric.json` |
| Rubber | `create_dd:rubber` (Create: Dreams & Desires) | kubejs/exported/items_by_mod/create_dd.json |
| Curios, WTHIT | installed (Curios 5.1.6.4, WTHIT 5.36.1) | mods/ |

## 2. Intake table and owner rulings

Class per the intake skill: clear / open / conflict / premise.

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "shocked should have more sources, including the electrified revolver, lightning strike, live wire contact" | clear | Sources: revolver with electro upgrade (hit target), lightning strike, IE and Power Grid wire contact, Tesla coil (kept), electrified blocks and pylons | 2026-11-29 | chat 2026-11-29 |
| R2 | Effect id (CC&A's effect or a new one) | open | New Common effect `creativecommon:shocked`; CC&A's Tesla coil routed to it and `createaddition:shocking` hidden. Icon: CC&A's icon, or another openly licensed shock icon if one is found | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R3 | "prevent walking, crouching, or looking around, changing items, using items, and applies an fov zoom in" | clear | Blocked actions, split over levels per R5 | 2026-11-29 | chat 2026-11-29 |
| R4 | "jumping, typing in chat, opening inventory (though it may get closed and items cant be moved) is enabled" | clear | Jump, chat and inventory opening allowed at every level; slot clicks refused while Shocked | 2026-11-29 | chat 2026-11-29 |
| R5 | "different voltage tiers should apply different levels of this effect, disabling more at each lv" | open | I = LV: no walking or crouching, light zoom. II = MV: + no looking around, no item switching, stronger zoom. III = HV: + no item use, open inventory gets closed, strongest zoom. Lightning gives III | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R6 | "'use items when shocked' config option, off by default ... randomly use rmb and lmb interactions with items in both hands as long as the action wouldnt break or place a block" | clear | Server config, off by default. Stripping, pathing, pickaxe stone -> cobblestone, button presses and opening a GUI are allowed; block breaks and placements are never done. In a GUI the only action is closing it | 2026-11-29 | chat 2026-11-29 |
| R7 | Random use rate | open | Server config, one rate per Shocked level (I, II, III), all editable | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R8 | "electrified blocks ... emits yellow spark particles, deals electricity damage and pushes away based on voltage lv when sides or bottom ... (similar to live wires, but doesnt burn out), and shocked when standing on top with level tied to voltage" | clear | Touch from a side or below: sparks, `creativecommon:electric` damage, push scaled by voltage level, never burns out. Standing on top: Shocked at the voltage's level | 2026-11-29 | chat 2026-11-29 |
| R9 | "an electrified block is a metal block that is between 2 connectors of the same tier that are hammered like a passthrough connector" | open | Feedthrough-style embed: the hammer merges each end connector into its end metal block (looks like the metal block with a connector stub), as IE's Feedthrough does | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R10 | "max electrification distance can be configured per metal type and block type (base distance for full blocks, fence, iron bars, then boosted by each material type by conductivity)" | clear | Config: base distance per shape (full block, fence, bars), times a conductivity factor per metal | 2026-11-29 | chat 2026-11-29 |
| R11 | Which blocks conduct | open | Tag-driven: `creativeengineering:conductive` (metal storage blocks, IE sheetmetal, metal bars, fences, doors, trapdoors, gates) plus a CSV of metal -> conductivity | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R12 | "mining or interactiing with electrified blocks counts as touching them, faraday gloves (new) are required as well as the faraday armor set to prevent this from shocking" | clear | Mining or using a live block = touch. Safe with the Faraday Gloves alone when the touch is mining or using a live block (owner, 2026-11-29). Other contact (walking into it, standing on it) is still blocked only by the full IE Faraday set plus the gloves | 2026-11-29 | chat 2026-11-29 |
| R13 | Gloves slot | open | Curios hands slot | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R14 | "doors, trapdoors, fence gates can continue or break a circuit ... evaluate as a set of and gates for each blockstate once lane is created, changes to blocks lane rebuild and gates, toggling states triggers between the 'live/dead vs broken' electrified line states" | clear | The lane object bakes one AND gate per stateful block when it is built; a block change in the lane rebuilds the lane and its gates; a state toggle only flips live/dead <-> broken through the gates | 2026-11-29 | chat 2026-11-29 |
| R15 | "circuit state is shown in wthit" | clear | WTHIT: electrified yes/no, voltage level (0 when built but unpowered), circuit state (live, dead, broken) | 2026-11-29 | chat 2026-11-29 |
| R16 | "the blocks within this path (only traverses 1 axis)" | clear | A lane is a straight line on one axis | 2026-11-29 | chat 2026-11-29 |
| R17 | Basic mode: when is a lane live | open | Power on one end -> sides and bottom shock; power on both ends -> the top also shocks (Shocked when standing on it). Advanced mode: a real-physics review decides this and most other shock behavior (phase S7) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R18 | "electrified pylon blocks are pillar-like blocks that electrify the blocks on its sides as lanes as long as they connect to another pylon or connector, pass their electrification up and down the pillar, and are powerable with connectors on the top and bottom" | clear | Pylon pillar: powered from top or bottom connectors, carries power along the pillar, each face starts a lane toward another pylon or connector | 2026-11-29 | chat 2026-11-29 |
| R19 | Pylon tiers | open | One pylon block per tier (LV, MV, HV), each takes only its own tier's connectors | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R20 | "loss along pylons is configured so that the entire pylon (configurable max length, visual gap when new pylon object starts) outputs the same voltage to the first block of the electrified row, after the average loss accross the entire pylon (similar in advanced, 'unifies' voltage accross these surfaces)" | clear | Config max pylon length; a visual gap marks where a new pylon object starts; every face of one pylon outputs the same voltage, the input minus the pylon's average loss. Advanced: same unification | 2026-11-29 | chat 2026-11-29 |
| R21 | "connectors can be put on the side of pylons to output power only, different in advanced" | open | Basic: a side connector is a one-way tap that feeds the IE wire network wired to it at the pylon's tier, no backfeed. Advanced: decided in S7 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R22 | "pylons should be live when touched and shock behavior is the same as the electrified blocks" | clear | Pylon touch = lane touch (R8, R12) | 2026-11-29 | chat 2026-11-29 |
| R23 | "rubber can be placed on each side of a pylon to make it insulated ... new texture on the side, drops when the block is broken, and connectors placed before/after the insulation is in place still connect" | clear | Per-face insulation with `create_dd:rubber`, side texture changes, rubber drops when the pylon breaks, connectors on an insulated face still connect. An axe scrapes the rubber off a face (rubber dropped) | 2026-11-29 | chat 2026-11-29 (scraping: chat 2026-11-29, second message) |
| R24 | "a wire on a pylon only electrifies the blocks touching that pylon, not blocks on the end of neighboring pylons; wire connections to neighbor pylons are required" | clear | No search across pylons: a wire powers only its own pylon and its lanes; each further pylon needs its own wire | 2026-11-29 | chat 2026-11-29 |
| R25 | "blocks part of an active pylon ... and blocks part of an electrified row ... should show the blocks as electrified and the voltage level in wthit, even if voltage is 0" | clear | WTHIT per R15 on every pylon and lane block once built | 2026-11-29 | chat 2026-11-29 |
| R26 | "metal blocks can be crafted with rubber into an single insulated block set mirroring metal blocks, not craftable back to metal, prevents shocks" | clear | Metal block + `create_dd:rubber` -> insulated block; no reverse recipe; never conducts or shocks. An axe does not scrape it (unlike pylon rubber, R23) | 2026-11-29 | chat 2026-11-29 |
| R27 | Insulated set shapes and art | open | Every lane shape (full block, fence, bars, door, trapdoor, fence gate). All metals behave the same, so one insulated block per shape (the recipe accepts any metal of that shape). Textures by `palette_swap.py`; source and palette to be picked by the owner at S5 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R28 | Pylon art | clear | Ruled (owner, 2026-12-10): base = pillar 36 (Architect's Palette nether brass pillar) in copper, electrum and steel palettes; the 3 px side border comes from the pylon top's outline (Quark mud_pillar_top, rubber recolor), picked and tweaked from a border preview. The other 2026-11-29 candidates (29, 38, 26, 25) are not used. Art rounds: section 6; build: feature_writeup/texture_sources/pylon/build_pylon_textures.py | 2026-11-29 | AskUserQuestion 2026-11-29; closed 2026-12-10 |
| R29 | "advanced mode will require voltage to be applied to the blocks, different calculations for damage based on conductivity, and block below entity touching side/bottom matter" | clear | Advanced: real voltage needed; damage from conductivity; the block under the entity (grounding) changes side and bottom shocks. Numbers from the S7 physics review | 2026-11-29 | chat 2026-11-29 |
| R30 | "make a note to add electrified blocks" | clear | Electrified blocks (S3 to S6) are planned as notes and rows; the Shocked rework (S1, S2) comes first | 2026-11-29 | chat 2026-11-29 |

### Rulings from the defaults round (AskUserQuestion 2026-11-29)

| # | Item | Ruling |
|---|---|---|
| R31 (A1) | FOV zoom | x0.85 / 0.70 / 0.55 at I / II / III, client config, visual only |
| R32 (A2) | Shocked duration | Lightning III for 5 s; revolver electro hit II for 3 s; IE and Power Grid wire contact at the wire's tier for 2 s |
| R33 (A3) | Touch damage | Matches wire damage: the IE shocking-wire values per tier (LV 0.5, MV 1.0, HV 1.5, `0.5 * (1 + ordinal)`), server config. Push: the same as live wires (owner, 2026-11-29): no custom push stat; the shock is an ordinary `hurt` with the wire-shock damage type, so the knockback is vanilla's (0.4 horizontal) with no attacker. Pushing away from the block, instead of vanilla's random direction, is an agent default, unconfirmed |
| R34 (A4) | Enforcement | Client ignores keys and mouse look; server drops movement, slot-click and use packets |
| R35 (A5) | Allowed random actions | Any interaction that changes a block in place or crafts without breaking or placing a block through the item: stripping, pathing, stone -> cobblestone, buttons, and also Immersive Weathering conversions (moss, sand, snow, and the like) and other in-place conversion or crafting interactions. The filter is "no block breaks, no block placements"; the exact allow-list is built from a dump of such interactions in S2b |
| R36 (A6) | Storage | Lane and pylon state saved per chunk (SavedData), rebuilt on load, no ticking blocks on lanes |

Push direction: ruled in R37.
### Rulings of 2026-11-29 and 2026-11-30 (open-decision prompts)

| # | Item | Ruling |
|---|---|---|
| R37 | Push direction (replaces the R33 default) | Live blocks and pylons push away from the touched face; touching the top gives no push. Wires push away from the wire and back along the path of approach. Horizontal push is preferred over vertical |
| R38 | Faraday protection | The full IE Faraday armor set blocks every electric source (wires, electro revolver, lightning, Tesla coil, electrified blocks) and includes the glove effect. The gloves are only the easier way to mine live blocks safely (replaces the "set plus gloves" half of R12) |
| R39 | Chestplate | The Faraday chestplate takes 2 Faraday Gloves to craft, renders a worn glove on both hands unless another glove overrides it, and alone gives the glove effect (safe mining and use of live blocks) |
| R40 | Shocked on mobs | I: no walking. II: also no head turning. III: also no attacking |
| R41 | Faraday armor recipes | Approved as in [faraday_recipes.png](shock_faraday/faraday_recipes.png). P aluminum plate, R `create_dd:rubber`, L ersatz leather, G matching vanilla leather piece, F Faraday Glove. Helmet ` P ` / `PGP` / `RLR`; chestplate `PRP` / `PGP` / `FPF`; leggings `PLP` / `PGP` / `R R`; boots `P P` / `PGP` / `R R`; glove ` R ` / `RPR` / `PLP` (2026-11-30, replaces ` L ` / `PPP` / ` R `). The sheet shows the chosen `feet` glove texture; [faraday_recipes_original.png](shock_faraday/faraday_recipes_original.png) shows the `original` one |
| R42 | Faraday armor stats | Same protection as iron (helmet 2, chestplate 6, leggings 5, boots 2), enchantability 5 |
| R43 | Player writeup | [shock_faraday.md](shock_faraday.md), to be published on the CurseForge project page once built |
| R44 | Glove texture at release (2026-11-30) | The `feet` texture ships at pack distribution (confirms `electrified-blocks #6`) |
| R45 | Shocked in the air; cure (2026-11-30) | While the target is airborne Shocked acts one level lower (I none, II as I, III as II). No cure; it only expires |
| R46 | Row length (replaces R10 and the per-shape distance of S3) | Good conductors (copper, gold, electrum, aluminum) 32 blocks, other metals 16; shape does not matter; configurable. Physics note: at equal budget thicker shapes reach farther (cross-section for DC, perimeter for AC), so a shape ladder would never be inverted |
| R47 | Row material | A row is one metal; any shapes of it mix, and a different metal breaks the row |
| R48 | Conductivity | Flat tiers: copper, gold, electrum, aluminum 1.0, every other metal 0.5. WTHIT shows conductivity and maximum distance on electrified blocks |
| R49 | JEI | A JEI page explains block electrification |
| R50 | Pylon defaults | 8 blocks per pylon; loss is IE's per-16-blocks wire loss of the tier, averaged over the pylon |
| R51 | Insulated recipe | 1 metal block (any shape) + 1 rubber -> 1 insulated block of that shape |
| R52 | Breaking and unhammering | Breaking a block in the row (not a state toggle) returns both connectors to the unembedded state. Unhammering one connector unembeds both. Mining the block a connector is supported by drops that connector and unembeds the other |
| R53 | Faraday recycling | Each of the four armor pieces smelts into 1 aluminum ingot (replaces IE's nugget). Glove recycling: R56 |
| R54 | Collision with a shocked entity (2026-11-30) | Any shocked mob or player passes it on to any mob or player: III gives II for 2 s, II gives I for 1 s, I gives no effect, push only. Push 0.2 away from the shocked entity and back along the direction of approach (blocks and wires 0.4), no damage. Cooldown: R57. The full Faraday set blocks it |
| R55 | Energy per shock (2026-11-30) | Each entity shocked by an electrified row or pylon uses a configurable amount of energy per voltage level, drawn as a live wire shock draws it |
| R56 | Glove recycling (completes R53) | The Faraday Glove can be recycled, as the armor pieces (1 aluminum ingot) |
| R57 | Contact cooldown and levels (completes R54) | An entity has a 1 s cooldown before it can pass Shocked back, and never passes it to an entity whose Shocked level is already equal to or higher than the level it would give |

### Rulings of 2026-12-05 (decisions prompts, SE-1 to SE-12)

| # | Item | Ruling |
|---|---|---|
| R58 (SE-1) | Touch damage (replaces the R33 values) | Immersive Engineering's real wire damage (a fully powered wire deals up to 16, 40 and 120 at LV, MV, HV). A physics audit of real-world "LV", "MV" and "HV" is also wanted (owner, 2026-12-05) |
| R59 (SE-2) | Embedded connector look | A merged block model like IE's Feedthrough, as R9 described (owner, 2026-12-05) |
| R60 (SE-3) | Pylon recipe | The built recipe (3 coil blocks of the tier in a column, rubber on both sides) with an output of 1 pylon (owner, 2026-12-05) |
| R61 (SE-6) | Shock immunity | Bosses are not exempt. Any mob or player shocked for 15 s consecutively gets 3 s of immunity to electricity: no Shocked, no electric damage, no push, and Shocked ends when the immunity starts (owner, 2026-12-05) |
| R62 (SE-7) | Advanced: damage | From the current through the body, as for Power Grid wires (owner, 2026-12-05) |
| R63 (SE-8) | Advanced: block underfoot | A side or bottom touch shocks only with a path to ground. An audit of which blocks insulate and which conduct, and at which voltage, is needed (owner, 2026-12-05) |
| R64 (SE-9) | Advanced: standing on top | The basic rule is kept: the two feet are in slightly different positions and mostly see a potential difference; only the edge case of feet lined up so that they see none is excluded (owner, 2026-12-05) |
| R65 (SE-10) | Advanced: Shocked level | From the current, same limits for every source (owner, 2026-12-05) |
| R66 (SE-11) | Advanced: pylons | One node per pylon, the pylon's resistance between the connector and that node (owner, 2026-12-05) |
| R67 (SE-12) | Advanced: side connectors | Ordinary connections on the pylon's node, power flows both ways (owner, 2026-12-05) |
| R68 (SE-4) | Rubber-covered pylon face | Sheet option B: the whole pylon side recolored in rubber. `textureswapper/palette_swap.py` (defaults), source `pylon_lv_side.png`, palette Create: Dreams & Desires `textures/item/rubber.png`; one texture for all three tiers (owner, 2026-12-05) |
| R69 | "pylons transfer power losslessly up/down, can be placed sideways, make length 64" | conflict (R50) | Pylons place upward and sideways, carry power 8 blocks, and are lossless inside the pylon; replaces the R50 loss rate (`electrified-blocks #4`) | 2026-12-05 | AskUserQuestion 2026-12-05 |
| R70 (SE-30) | Live wire hold: stuck until a jump, thrown back by hold time | Basic mode too, a fixed chance per voltage tier (`electrified-blocks #8`) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R71 (SE-24) | Touch damage scaling | Damage and energy drawn scale with what the source holds, up to 16, 40 and 120 (LV, MV, HV) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R72 (SE-25) | Shock immunity trigger (amends R61) | Unbroken Shocked only, and the threshold is 5 s of touching a wire (replaces 15 s consecutive; no reset-after-1 s rule) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R73 (SE-26) | Merged embed model | Visual only, for every shape (fence, bars, door, trapdoor, gate ends): the connector block stays, drawn sunk into the end block. Owner asked if this matches wire passthrough; agent reading: yes, R59's look-alike model, not a true single block; confirm against the code | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R74 (SE-27) | Holding the button on a live block | Shocking continues while the button is held; the mining swing animation freezes at its farthest point until the button is released | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R75 (SE-28) | Knockback "back along the approach" | Use the change of position over the last ticks, not the look direction | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R76 (SE-29) | Built defaults | A one-block row between two connectors defaults to IE's Feedthrough (owner: fine). Owner asked to define "a row ending at a pylon cannot be hammered free": agent definition, a pylon end has no loose connector to hammer, so the row is freed only by covering the face or breaking a block (R52 unhammering applies to connector ends). Agent definition and code check wait on the owner | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R77 (SE-19) | Row conductivity | Two tiers. Top tier (1.0): silver, copper, gold, aluminum, electrum, and any other pack or logically conductive metals; the rest 0.5. The agent builds the top-tier list for the owner to confirm | 2026-12-06 | AskUserQuestion 2026-12-06 |

### Rulings of 2026-12-09 (follow-ups and build prompts)

| # | Item | Ruling |
|---|---|---|
| R78 (SE-19, completes R77) | Top-tier metals | Silver, copper, gold, aluminum, electrum, rose gold, brass and zinc at 1.0; every other metal 0.5 (owner, 2026-12-09) |
| R79 (SE-26, completes R73) | Embed look | Identical to the IE Feedthrough look: the connector block stays, drawn as the Feedthrough draws its connector in the end block, and the wire end follows it (owner, 2026-12-09) |
| R80 (SE-29, replaces the R76 pylon-end definition) | Hammer on a pylon row | Hammering the connector end of a row that ends at a pylon frees it; the pylon skips that row until its connector is hammered again (owner, 2026-12-09) |
| R81 (completes R69) | Pylon length | 8 blocks by default, configurable up to 64 (owner, 2026-12-09) |
| R82 (completes R72) | Immunity sources | Any live contact counts toward the 5 s: Immersive Engineering and Power Grid wires, electrified rows and pylons; lightning, the revolver, the Tesla coil and entity contact do not (owner, 2026-12-09) |
| R83 (completes R70) | Live wire hold | Wires only. Chance per contact LV 10 %, MV 25 %, HV 50 % (server config). Faraday boots stop the hold at LV, boots and leggings up to MV, the full set at HV (owner, 2026-12-09) |
| R84 | Phase splitter | `electrified-blocks #9` stays out of this plan; its own intake later (owner, 2026-12-09) |
| R85 (replaces R61, R72, R82) | Shock immunity | Only a hold that reaches its maximum throw gives the 3 s of immunity: the entity is thrown at the maximum and then immune. The 5 s unbroken Shocked rule is gone (owner, 2026-12-09) |
| R86 (R71 vs R55) | Energy per shock | Basic mode drains what the sources hold, as IE wires do; `energyPerShock` stays removed. Advanced mode: undetermined, pinned to the advanced build (owner, 2026-12-09) |
| R87 (completes R74, R70) | Breaking a hold | The mining swing freezes halfway. Jumping or switching items breaks a hold when the Shocked level allows that action (switching is blocked from Shocked II), with the throw built up so far; a hold not broken throws at the maximum once it is reached (owner, 2026-12-09) |
| R88 (replaces the 0.4 row push) | Row and pylon push | Matches IE wires: damage / 10, up to 12 (owner, 2026-12-09) |
| R89 | Item hold | Swinging any item not tagged insulated at a live row or pylon block has the wire hold chance (R83), in the air too; Faraday protection as for wires and gloves (R38, R83) (owner, 2026-12-09) |
| R90 (replaces the ground check of R70) | Holds in basic mode | Any contact with a live source or wire shocks and can hold, airborne or standing on insulation (owner, 2026-12-09) |
| R91 (replaces the 0.2 per second rate) | Throw build-up | The maximum throw is reached after 4 s of holding (owner, 2026-12-09) |
| R92 | Mob holds | Mobs can be held too; they never break free, so they are thrown at the maximum after 4 s and get the immunity (owner, 2026-12-09) |
| R93 | Body on a row side | Wires and swung or used items hold; a body touching a live row or pylon side is shocked and pushed, never held (owner, 2026-12-09) |
| R94 (completes R87) | Jump and crouch | Jumping and crouching break a hold, in the air too; both stop working at high voltage (an HV hold runs to the maximum throw) (owner, 2026-12-09) |
| R95 (replaces R88) | Push and drain in basic mode | Everything matches IE: wires, rows and pylons push damage / 10, up to 12, and drain the connected circuit as IE does. Advanced push strength: undetermined (owner, 2026-12-09) |
| R96 (completes R89) | Hands and lift | An item in either hand counts. A throw lifts about a jump at LV, a Jump Boost I jump at MV, a Jump Boost II jump at HV (owner, 2026-12-09) |
| R97 | What counts as touching | Only interactions that reach the block: mining, using the block (when that part of the row is live), placing a block against it (refused, shocked just before) and a fishing rod line; aiming a bow or trident does not (owner, 2026-12-09) |
| R98 | Lines and live sources | Fishing rod and feather on a stick (`domesticationinnovation:feather_on_a_stick`) lines touching a live wire or block: LV holds and zaps the player, and when the hold time is up the line breaks instead of a throw; MV and HV break the line at once with an MV shock and no throw. A broken line costs the rod 20 % durability. Bolts from a crossbow with Allurement Reeling act the same toward the crossbow. Switching items breaks the line with no durability loss and stops the shocks (owner, 2026-12-09) |
| R99 | Squid grapple, vine lasso, leads | Get the line rules too; collision logic and its performance cost to be laid out first (SE-31) (owner, 2026-12-09) |
| R100 (SE-31) | Line collisions | Player lines are straight segments checked every 4 ticks (no sag); power line sag is respected (IE's catenary collision data, Power Grid wire segments). A hook, bolt or other projectile whose line back to the player crosses a live power line after a check is pulled back onto that line, visibly stuck, and the shock starts. A grappling projectile looks for live lines or blocks in nearby chunks at launch and stops checking as soon as there are none. Early outs are aggressive: checks run only while the projectile is in a 16 x 16 x 16 chunk section with live power, but then test the whole line. Leads are checked only while a player holds one; the rest only while a player is using the item; other instances never check (owner, 2026-12-09) |
| R101 (SE-31) | Line breaks | R98 rules for every line, and 20 % durability on items that have it. A lead burns out at LV (breaks, drops the lead, shocks both ends slightly) and is destroyed at MV and above. A squid grapple's line is cut and zaps the player. Vine lasso: SE-33 (owner, 2026-12-09) |
| R102 (SE-32) | Open hinged blocks | The row splits at an open door: the hinge side stays live, the far side is cut. A row analyzes and bakes a model of its makeup when it is created and on any block update in it. A door can be part of two rows and updates both when toggled. A sideways fence gate stops a row from forming. Fence gates and center-folding doors shock only when both sides are live (owner, 2026-12-09) |
| R103 (SE-33) | Vine lasso | Before it ties a mob: the rod rules (R98). After it ties a mob: the lead rules (R101), still taking durability and burning out at LV (owner, 2026-12-09) |
| R104 (completes R102) | Sideways gate | A fence gate perpendicular to the row stops it; a parallel gate is part of the row (owner, 2026-12-09) |
| R105 (completes R101) | Lead at MV and above | Destroyed; the holder gets an MV shock, the held mob a slight one (owner, 2026-12-09) |
| R106 | Wire burn-out | LV, MV and HV wire shocks never burn a wire out, unless the shock's discharge drains the energy source to 0 (owner, 2026-12-09) |
| R107 | Death messages | Deaths from electricity, and deaths that can be blamed on a shock (as vanilla's "was doomed to fall by"), say so in chat (owner, 2026-12-09) |
| R108 | Death through a line | Dying from a live wire touched through a thrown or shot line reads "... discovered the dangers of electricity" (owner, 2026-12-09) |
| R109 (completes R89) | Insulated items | The tag `creativeengineering:insulated` starts with rubber, ersatz leather, plastic, Dragon Loot gear, glass and ceramics, slag glass and the other insulators IE uses (insulating glass, duroplast, hempcrete), plus anything whose crafting recipe has one of them as its main input (recipe scan at tag build, a CSV of overrides) (owner, 2026-12-09; IE list found by the agent; hemp fabric, hemp fiber and the insulated wire coils dropped by the owner the same day) |
| R110 (extends R38) | Dragon armor | Dragon Loot armor counts as Faraday armor: the full set blocks every electric source, the boots and leggings stop holds as R83, and the chestplate (plain and upgraded) gives the glove effect as R39 (owner, 2026-12-09) |
| R111 (completes R109) | Bottles and nether bricks | Glass bottles and bottled items are not insulated; nether bricks and their blocks are (owner, 2026-12-09) |
| R112 (completes R107) | Row and pylon deaths | Default message "%1$s was electrocuted" (and a "while fighting" form); witty electricity death messages are a later row (`electrified-blocks #11`) (owner, 2026-12-09) |
| R113 (amends R109, R111) | Ceramics | Clay bricks and what is made from them are not insulated; nether bricks, red nether (wart) bricks and all their derivatives stay insulated. Pure fired ceramics are insulated: terracotta and glazed terracotta and their derivatives (Clayworks terracotta blocks and chiseled bricks, Handcrafted terracotta crockery, Botany Pots terracotta pots, SecurityCraft reinforced terracotta, Sooty Chimneys terracotta chimneys) and glass. Raw clay and the flower pot (made of bricks) are out (owner, 2026-12-10) |
| R114 (completes R98) | Line damage | Line zaps and the MV shock deal the touched source's IE damage scaled by its stored energy (R71, R95); a slight shock is Shocked I for 1 s with no damage (owner, 2026-12-10) |
| R115 (completes R98) | Line holds | An LV line on live power always holds (no chance roll) (owner, 2026-12-10) |
| R116 (completes R98) | Breaking a line hold | Jumping or crouching snaps the line and costs the 20 % durability; only switching items is free (owner, 2026-12-10) |
| R117 (completes R98, R83) | Faraday and lines | When Faraday pieces stop an LV line hold, the hook stays stuck on the wire with no hold and no zap; reeling in frees it at no cost (owner, 2026-12-10) |
| R118 | Build calls confirmed | The owner confirmed the agents' unruled build calls (2026-12-10): a gate in a vertical row always stops the row; a hinge running along the row still conducts; clicking the top of a row needs both ends powered; with Faraday gloves placing against a live block does nothing; a row shock drains everything the sources hold; a line on Power Grid wires drains nothing; a Faraday-stuck line comes free once the source goes dead; ties made before a restart are not tracked |
| R119 (SE-34, completes R107, R108, R112) | Witty death messages | One message picked at random per death from a pool, each with its "while fighting" form. Every electric cause: "%1$s was electrocuted" (default, kept), "%1$s discovered the dangers of electricity" (R108, kept), "%1$s completed the circuit", "%1$s acted as a conductor", "%1$s measured their electrical resistance". Fishing-rod line deaths also: "%1$s went fishing for volts". Shock-blamed falls: "%1$s was shocked off a ledge". The other drafted lines are dropped (owner, 2026-12-10) |
| R120 (amends R23, R68) | HV pylons | HV pylons cannot be insulated (no rubber on any face), and their tooltip says so; LV and MV keep R23 (owner, 2026-12-10) |
| R121 (amends R107) | Shock-blamed deaths | Only a real shock (row, wire or line) blames a later death on the shock; Shocked from a potion or command alone gives the generic death message (owner, 2026-12-11, relayed by the scratch fixes 1210 session; `electrified-blocks #14`) |
| R122 (SE-35 to SE-38, completes R119, R121) | Build defaults of `#11`, `#14` | SE-35 kept: lightning keeps vanilla "was struck by lightning". SE-38 kept: a death counts as shock-blamed while Shocked up to the end of the real shock's Shocked plus 5 s; Shocked passed on by touching a shocked entity counts as a real shock (owner, 2026-12-13) |
| R123 (SE-36, amends R119) | Feather on a stick | The feather's line also adds "%1$s went fishing for volts" to the death pool, like the fishing rod (owner, 2026-12-13; `electrified-blocks #11`, rebuild) |
| R124 (SE-37, amends R120) | Rubber on an HV pylon | Rubber on an HV pylon also shows an action-bar line, "HV cannot be insulated" (the owner's wording); nothing else happens and the rubber stays in hand (owner, 2026-12-13; `electrified-blocks #16`, rebuild) |
| R125 (SE-39, amends R114 for lines) | Line shock damage | A line across a live HV row or wire deals at most MV damage. The feather on a stick counts as a line, like the rod and the lead (owner, 2026-12-14; `electrified-blocks #15`) |

## 3. Development plan

| Phase | Owner jar | Work | Gate |
|---|---|---|---|
| S1 Shocked effect | Creative Common | Register `creativecommon:shocked` (levels I to III, raise the cap); icon per R2; route the CC&A Tesla coil to it and hide `createaddition:shocking` (JEI, JEED text moved); input blocks per R3 to R5 (client mixins on movement input, mouse turn, hotbar scroll and keys, use/attack; server packet guards); slot clicks refused in a container, open inventory closed at III; FOV zoom (A1); JEED description | headless logic test of the level table; EF queue rows |
| S2 Shock sources | Creative Common (+ Compat for IE and PG hooks) | Lightning strike (A2), revolver with electro upgrade on hit, IE wire contact, Power Grid wire contact; Tesla coil keeps its source | EF queue rows per source |
| S2b Random use | Creative Common | Server config `useItemsWhenShocked` (false) and a rate per level (R7); random main/offhand use and attack; simulate first and skip any action that would break or place a block (A5); in a GUI only close it | headless filter test; EF rows |
| S3 Electrified lane | Creative Engineering | `creativeengineering:conductive` tag (tag helper) + `conductivity.csv`; config base distance per shape; hammer on two same-tier connectors embeds them (R9) and builds the lane object on one axis; AND gates per stateful block (R14); basic live rules (R17); touch: sparks, damage, push, Shocked on top; mining/using = touch; WTHIT plugin (R15) | new writeup + test prefix first; owner look-check of the embedded anchor |
| S4 Faraday gloves | Creative Equipment (gear) | New item in the Curios hands slot; protection = gloves + full IE Faraday set; recipe through `global.NCH`; texture source asked before building | look-check |
| S5 Insulated set | Creative Engineering | One insulated block per shape (R27), recipe any metal of that shape + `create_dd:rubber`, no reverse; never conducts; textures by `palette_swap.py` on the owner's pick, rows in `texture_sources/sources.csv` | owner picks source and palette; look-check |
| S6 Pylons | Creative Engineering | Pylon blocks LV/MV/HV (R19), pillar objects with max length and visual gap (R20), face lanes, side tap connectors (R21), per-face rubber insulation, axe scrapes it off (R23), no cross-pylon search (R24), WTHIT (R25) | owner picks art from the preview sheet (R28); look-check |
| S7 Advanced physics review | Creative Engineering, with energy_advanced.md | Review the physics of touch voltage, current through the body, grounding through the block below, conductivity, pylon voltage unification and side taps on Power Grid; write the rules into energy_advanced.md and then build | owner rulings on the review |

Order: S1 -> S2 -> S2b, then S3 -> S4 -> S5 -> S6; S7 after S3 is built and before any advanced-mode build.
Each phase gets its feature writeup, test list, queue rows and changelog bullets when it is built.

## 4. Open items still waiting on the owner

Basic mode: no open items (R78 to R80 closed SE-19, SE-26 and SE-29 on 2026-12-09; R85 to R118 ruled and built by 2026-12-10; SE-34 ruled as R119 on 2026-12-10, built 2026-12-11 in `electrified-blocks #11`); [plan_shocked_electrified_decisions.md](../plan_shocked_electrified_decisions.md) holds SE-35 to SE-38, build defaults of `electrified-blocks #11`, `#14`, `#16` (2026-12-11), and otherwise stays for testing and fixes.
S7 and every advanced version of these mechanics (R62 to R67, SE-5, SE-13 to SE-18, SE-20 to SE-23) are pinned to the
advanced mode build (owner, 2026-12-05): [energy_advanced.md](../energy_advanced.md) section 6 step A10 and
[plan_energy_advanced_decisions.md](../plan_energy_advanced_decisions.md).

## 5. TODO rows

S1 `effects #29`, S2 `effects #30`, S2b `effects #31`, S3 `electrified-blocks #1`, S4 `electrified-blocks #2`, S5 `electrified-blocks #3`, S6 `electrified-blocks #4`, S7 `electrified-blocks #5`. State: the generated Open work block at the top.

## 6. History

- 2026-11-29: written from the owner's chat notes and three AskUserQuestion rounds (R1 to R30, R31 to R36).
- 2026-11-29: defaults round answered (R31 to R36); art sheets for pylons, gloves, rubber and metal sets made.
- 2026-11-29: owner picked pillars 36, 29, 38, 26, 25 in copper, electrum and steel palettes (previews `todo/pylon_palette_preview.png`, palettes sampled from the IE copper, electrum and steel storage blocks); rubber 4 and 6 and Faraday 9 to 12 on the falconry glove (`todo/glove_preview.png`); rubber 4 and 6 on iron-type textures for the insulated set (`todo/rubber_insulated_preview.png`). Previews only: no texture is in the repo yet, so no `sources.csv` rows until one is adopted (S4 to S6).
- 2026-11-29: owner rulings on art: pylon palettes = the wire colors of the active IE pack (`Updated_Engineering_v1.7`, `material_wire_copper/electrum/steel`), pillars 36, 29, 38, 26, 25; Faraday Gloves = falconry glove recolored with Faraday piece 10 (`palette_swap.py`); insulated set = rubber recolor (`palette_swap.py`), rubber 6 for scaffolds with the treated wood kept (`--keep-source`), renders 2x2 for iron block, trapdoor, sheetmetal, steel scaffold, two doors side by side, chain 1x2 (previews in `todo/`). Pylon pillar pick and the rubber per shape still to be chosen from the previews; no texture is in the repo yet.
- 2026-11-29: art rulings: insulated set uses rubber 6 for every texture (iron set for general blocks, aluminum set for scaffolds, wood kept); pylon base 25 dropped; second pylon set swaps edge strips for a rubber 6 recolor (26 and 38: 4 px per side; 29: 5 px per side, rivets stay metal; 36: 1 px per side plus the stairstep pixels). Faraday Gloves texture is `development/creativeEquipment/src/main/resources/assets/creativeequipment/textures/item/faraday_glove.png` (falconry glove recolored with Faraday piece 10), provenance row added; the owner edits it in place.
- 2026-11-29: pylon art round 3: 29 keeps 8 rivets metal (col 2 and 13, rows 1, 5, 9, 13); 38 rubber edge width changed (read as 3 px, to confirm); 36 stairstep read as 4 bands across each side, two candidate readings (A, B) in the preview. Insulated set gains button, pressure plate, fence and fence gate (all use the iron block rubber 6 texture). Owner edited `faraday_glove.png`; committed as the new glove.
- 2026-11-29: pylon art round 4: steel palette = bare HV wire (Updated_Engineering_v1.7 `wirecoil_steel`, spool brown dropped); pillars rendered 1x3 (tiled first, then swapped); blank copper 36 copy for the owner to mark rubber areas: `todo/pylon36_copper_edit.png`.
- 2026-11-29: pylon art round 5: 36 rubber areas from the owner's edited copper template (`todo/pylon36_copper_edit.png`, 88 marked pixels); steel palette source under review (5 options in `todo/steel_source_options.png`); the owner's current glove edit is uncommitted.
- 2026-11-29: pylon art round 6: LV, MV and HV palettes = the pack's copper, electrum and steel wire coils with the spool colors excluded; six HV palette-source options with a visible-part-only swap compared in `todo/pylon_length_preview.png`.
- 2026-11-29: pylon art round 7: pillar 36 gets the exact rubber border pixels of 38 (3 px) and 26 (4 px) as an overlay, shown with the metal swap before and after trimming; the 36 edit template removed.
- 2026-11-29: pylon art final (round 8): side = nether brass pillar (36) with the 3 px mud strip as the rubber border (middle rows repeated, mirrored), top = IE coil_mv_top with a 3 px mud ring and the 6x6 brown-edged LV capacitor center; LV copper and MV electrum from the pack coils, HV steel from the IE steel coil; swap trimmed to the visible part. Textures in `development/creativeEngineering/.../textures/block/pylon/`; sources and steps: [texture_sources/pylon_textures.md](texture_sources/pylon_textures.md), rebuilt by `texture_sources/pylon/build_pylon_textures.py`.
- 2026-11-29: Faraday Gloves recipe (owner): shaped, row 1 `L` (Immersive Engineering ersatz leather, `immersiveengineering:ersatz_leather`) in the middle, row 2 `PPP` (aluminum plates), row 3 `R` (rubber) in the middle, one glove. The gloves alone stop shocks from mining or using electrified metal blocks; the full armor set plus gloves is needed for other contact. The current glove texture (committed) is the default; one recolor per Faraday armor piece to pick from in `todo/faraday_glove_variants.png`.
- 2026-11-29: Faraday Gloves texture switch (owner): a config option picks `feet` (owner edit + feet palette + feet outline) or `original` (untuned falconry glove recolor). Dev instance runs `feet`, the distribution ships `original`, and the final distribution must switch back to `feet` (release-blocker TODO row). Textures and steps: [texture_sources/faraday_glove.md](texture_sources/faraday_glove.md). The option is built with the glove item (S4); no config key exists yet, so the dev instance value is not set. The worn glove model needs its own 32x32 texture (the falconry glove's worn model is a 5x5x6 cuboid).
- 2026-11-29: worn-model textures for both glove variants built (`faraday_glove_model_feet.png`, `faraday_glove_model_original.png`); preview of the worn cuboid with both and the four armor palettes: `todo/faraday_glove_worn_preview.png`. The code half of the switch (option, item model override, Curios renderer) is built with the glove item in S4.
- 2026-11-29: owner: the worn model uses one texture for both glove variants, the original glove palette in rank mode (`faraday_glove_model.png`); the switch only changes the item (inventory) texture. The per-variant worn textures and the swap-mode comparison were dropped.
- 2026-11-30: open-decision prompts (R37 to R43): push direction, Faraday set and chestplate, Shocked on mobs, armor recipes and stats, player writeup `shock_faraday.md` with recipe sheets. Glove recipe changed to ` R ` / `RPR` / `PLP` (owner); the `feet` texture is the chosen glove texture (the shipped default switch stays with `electrified-blocks #6`).
- 2026-11-30: second prompt round (R44 to R53): glove at release, Shocked in the air, row length and conductivity, JEI page, pylon defaults, insulated recipe, unhammering, recycling.
- 2026-12-04: S1 to S6 built (writeup [electrified_blocks.md](../electrified_blocks.md)); defaults the owner has not confirmed and the S7 physics review are in [plan_shocked_electrified_decisions.md](../plan_shocked_electrified_decisions.md). No test in game yet.
- 2026-12-05: decisions prompts: R58 to R67 (SE-1 to SE-3, SE-6 to SE-12). SE-4 and SE-5 stay open.
- 2026-12-05: SE-4 answered from the covering preview sheet (R68).
- 2026-12-05: S7 audits done (R58 real voltage bands, R63 ground path by block) with a realism review of Power Grid and of
  rulings R37, R38, R46, R48, R54, R64: energy_advanced.md section 9; questions SE-13 to SE-23. Section 4 refreshed.
- 2026-12-05: owner: advanced versions pinned to the advanced mode build; S7 leaves this plan. Review of the built code
  added SE-24 to SE-29.
- 2026-12-05: scratchpad intake: R69 (pylons) ruled; live wire hold row `electrified-blocks #8` added (SE-30); shock physics note on `electrified-blocks #5`.
- 2026-12-06: SE-30 ruled (R70).
- 2026-12-06: SE-24 to SE-29 and SE-19 ruled (R71 to R77); SE-19, SE-26, SE-29 keep a follow-up check in the decisions file.
- 2026-12-09: follow-ups and build prompts ruled (R78 to R84); build of the remaining basic-mode rulings (R58 to R61, R68 to R83, `electrified-blocks #8`) started.
- 2026-12-09: build prompts round 2 (R85 to R92): holds by item contact and in the air, immunity only after a full hold, IE push on rows; advanced notes of the same answer pinned in plan_energy_advanced_decisions.md.
- 2026-12-09: build prompts round 3 (R93 to R99); SE-31 (line collisions) and SE-32 (open door and gate potentials) opened.
- 2026-12-09: SE-31 and SE-32 answered (R100 to R102); SE-33 (vine lasso) opened.
- 2026-12-09: SE-33 and the last follow-ups answered (R103 to R105); decisions file empty again.
- 2026-12-09: owner notes R106 to R108 (burn-out, death messages); insulated materials prompt.
- 2026-12-09: insulated materials and dragon armor ruled (R109, R110); door split (R102, R104) built.
- 2026-12-09: R111, R112 ruled; insulated tag, dragon armor, burn-out and death messages built (R106, R107, R109, R110).
- 2026-12-10: R113 (ceramics) ruled; insulated materials CSV and scan regenerated.
- 2026-12-10: line collisions built (R98 to R101, R103, R105, R108, R112); line follow-ups ruled (R114 to R117).
- 2026-12-10: unruled build calls confirmed (R118).
- 2026-12-10: build check against the code: R85 to R118 all built (R114 to R117 in Creative Common `LineShocks`, `LineRules`, `WireHold`); jars current; S1, S3, S6 rows to Testing. `electrified-blocks #11` needs its message set ruled: SE-34.
- 2026-12-10: SE-34 answered (R119, witty death message pool); decisions file empty again.
- 2026-12-10: R28 closed with the 2026-11-29 picks (owner); R120 ruled (HV pylons cannot be insulated, tooltip), build row `electrified-blocks #16`.
- 2026-12-13: SE-35 to SE-38 answered (R122 to R124); decisions file empty again.
- 2026-12-13: R124 built (`electrified-blocks #16`, Creative Engineering `PylonBlock`, action-bar line); R122 needs no change (SE-35, SE-38 kept as built); R123 (`#11`) is a Creative Common `LineShocks` change, held for the orchestrator.
- 2026-12-13: R123 built (`electrified-blocks #11`, Creative Common `LineShocks.fishing`: every rod-kind line, the feather on a stick's too, adds "went fishing for volts").
- 2026-12-11: R121 ruled (owner, relayed by the scratch fixes 1210 session). Built unattended: R119 (`electrified-blocks #11`), R120 (`#16`), R121 (`#14`) in Creative Common `ShockDeaths`, `ShockRules`, `LineShocks` and Creative Engineering `PylonBlock`; build defaults SE-35 to SE-38.
