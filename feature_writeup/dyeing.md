# Dyeing

Block and item dyeing ideas, and the in-world dye and soap audit. Open work: `blocks/dyeing` in [todo/TODO.md](todo/todo.csv).

## 0. At a glance

Dye and soap work on placed blocks, with contents kept (Creative Compat, `dyeing/`, section 3). Section 2 is the audit of
2026-10-27, made before the build: it records what the pack did then. Built, not tested in game. Tests: 2.9, 3.9 and
[Tests](#tests).

## 1. Owner ideas (scratchpad 2026-10-26)

- Glow dye item (`blocks/dyeing #4`): an efficient glow-to-dye ratio, and glow plus dye in one step instead of two.
- Related rows: block dyeing and soaping audit (#1, section 2), colored water dyeing (#2), placeable recoloured string (#3).

## 2. In-world dye and soap audit (2026-10-27, `blocks/dyeing #1`)

Sources: the `/dumpworldjei` dump `kubejs/exported/world_jei/tool_pairs.json` (2026-10-26: 160 color sets, 466
dye-blocked blocks, 2751 soap pairs), `config/supplementaries-common.toml`, the JEI world tab manual rows
(`kubejs/assets/creativecommon/jei_world/{dyeing,soaping}/manual.json`), and the bytecode of every mod jar whose
block or interaction code reads a dye (`DyeItem`, `DyeColor.getColor(ItemStack)`, `#forge:dyes`) or the soap item.
Block families were found from `kubejs/exported/tags/block_tags_by_block.json` (blocks in no tag are not scanned).
Nothing was changed in game; "verify" marks a result read from code that still needs an in-game check (2.9).

### 2.1 Mechanisms in the pack

| ID | Mechanism | What it does | Where |
|---|---|---|---|
| D1 | Supplementaries `[tweaks.dye_blocks]` | Dye on any member of a Moonlight color set swaps it for that color (`BlocksColorAPI.changeColor`, block state copied, block entity not). Skipped for every block with a block entity and `#creativecompat:no_world_dye` (empty) | `SupplementariesDyeBlocksMixin` |
| D2 | Create's own blocks | Sails (and the sail frame), seats, valve handles, toolboxes: swap block. Belts, nixie tubes, flap displays: color in the block entity (flap displays also take glow ink) | `SailBlock`, `SeatBlock`, `ValveHandleBlock`, `ToolboxBlock`, `BeltBlock`, `NixieTubeBlock`, `FlapDisplayBlock` |
| D3 | Cooking for Blockheads | Cooking table, counter, corner, hanging corner, fridge, sink recolour (block entity color) | `BlockDyeableKitchen` |
| D4 | Sign text | Vanilla signs, Farmer's Delight canvas signs (D1 skips them), FramedBlocks framed signs, plus glow ink | vanilla, `AbstractFramedSignBlock` |
| D5 | Other blocks with their own dye | FramedBlocks framed target; Steam Rails smokestacks and buffers / headstocks; PneumaticCraft pneumatic door and aphorism tile; CC: Tweaked turtles; Creative Labels notes and labels | per mod |
| D6 | Entities | Sheep, wolf and cat collars (vanilla); Labels entity, Botania sparks, Breezy hot air balloon | per mod |
| S1 | Supplementaries soap, color | Color-set member back to the set's base, or to the white member when the set has no base. Block-entity data copied. `clean_blacklist` = glazed terracotta; beds skipped | `SoapWashableHelper` |
| S2 | Supplementaries soap, metal | Wax off and every oxidation stage back to the first (114 pairs); name parse for exposed / weathered iron and copper families (221 pairs: Immersive Weathering iron, Everything Copper, Dramatic Doors, SecurityCraft copper ...); sticky piston to piston | same |
| S3 | Supplementaries soap, own blocks | Sepia globe to globe; tipped bamboo spikes to plain; blackboard (glow, then wax, then drawing); skull candles; text wipe on signs, sign posts, hanging signs, doormat; Via Romana signs | `IWashable`, text holders |
| S4 | Supplementaries soap, entities | Dyed sheep to white; own wolf's collar to red (other pets only get the bath effect) | `SoapItem.interactWithPet` |
| W1 | Water, not soap | CC: Tweaked turtle: water bucket clears the dye. Create belt: a held water item (bucket, fluid container holding water) appears to clear it (verify) | `TileTurtle`, `BeltBlock` |
| W2 | Create fan washing (bulk) | Wool, stained glass and panes, concrete powder to the undyed block. It adds moss (Create Deco bricks) and rust (pack recipes to Dustrial Decor rusty sheet metal), never removes them | `create:splashing` |
| W3 | Non-soap cleaning tools | Immersive Weathering: shears remove moss (`moss_shearing`), axe scrapes exposed iron; Sooty Chimneys: dirty chimney back to clean (scrape) | per mod |

The vanilla cauldron (washing leather, banners, shulker box items) and crafting-grid dye / soap recipes are items, not
in world, and out of scope.

### 2.2 Dye and soap both work (block, in world)

D1 plus S1 work on every color set below; a set marked "white" washes to its white member because it has no base.

| Group | Sets |
|---|---|
| Vanilla | wool, carpet, concrete, concrete powder (white); terracotta, stained glass, stained glass pane, candle, candle cake (to undyed) |
| Building | Clayworks terracotta shapes and bricks (9); Quark shingles (4), framed glass and pane; Twigs packed silt, silt shingles (5); IE colored sheet metal and slab (white); PneumaticCraft plastic bricks and smooth plastic bricks (white); Create D&D padded rubber (5) and velvet, asphalt (white); Design Decor metal plate / sheet shapes (8), wallpapers (3, white); Create Framed stained framed and tiled glass, panes, trapdoor; Create Deco decals (white); CfB kitchen floor (white) |
| Rail and steam | Steam Rails locometal (13 sets, incl. boilers and wrapped variants); Dave's Building steel shapes (17), boilers, buffers, funnels, cow catchers, quilted wool (white) |
| Furniture | Another Furniture curtain, lamp, sofa, stool, tall stool; Redeco fluffy carpet, lamp, ottoman, paper lantern, pet bed, sofa; Interiors chair and floor chair; Handcrafted cushion; Quark stool; Create seats (D2) and sails (D2) (white) |
| Light and misc | Supplementaries candle holders, Supp Squared gold candle holders; Beautify candelabra; Vintage Delight salt lamps; PneumaticCraft wall lamps (2); Compressed Creativity plastic brackets; Chalk marks (soap removes the mark, `UndyedLook`); Colored Water fluid block (white) and water cauldron; Farmer's Respite and Neapolitan candle cakes (7) |
| Botania | none: mystical, shiny, double flowers, buried petals, mushrooms and petal blocks are in `#creativecompat:no_world_dye`, so neither dye nor soap changes them (dyeing #8, #9) |

Other pairs that work both ways: sign text (D4 dye, S3 wipe), Creative Labels notes (own dye, eraser), sheep (vanilla
dye, S4), wolf collar (vanilla dye, S4).

### 2.3 Soap works, in-world dye does not

These color sets have a block entity, so D1 skips them (the 2026-10-20 fix for sacks losing their contents). S1 still
washes them and copies the block entity.

| Blocks | Dye in world | Soap result |
|---|---|---|
| Banners, wall banners, Supplementaries ceiling banners, flags | none | white (patterns kept) |
| Shulker boxes, Supp Squared sacks, presents, trapped presents | none | undyed |
| Waystones sharestones, Well wells, Twigs silt pots | none | undyed |
| Tinted Campfires | none | vanilla campfire |
| ProjectRed illumar lamps and inverted lamps | none | white |
| Domestication Innovation pet beds | none | white |
| Create Framed stained framed glass doors | none | white |
| Botania floating flowers | none | white |
| Farmer's Delight canvas signs | dye goes to the text (D4) | plain canvas sign |
| Create toolboxes, valve handles | Create's own (D2) | brown toolbox, copper valve handle (`UndyedLook`, DF2) |

Bringing in-world dye back for these needs a dye path that carries the block entity over (as S1 does); the owner
asked about shulker boxes, banners and presents in the TODO row.

### 2.4 Dye works, soap does not

| Blocks | Dye | Why no soap | Could soap |
|---|---|---|---|
| Glazed terracotta | D1 | `clean_blacklist`; there is no undyed glazed terracotta | no (no target), keep |
| CfB cooking table, counter, corners, fridge, sink | D3 | color is a block entity value, not a color set | yes: back to CfB's default color |
| Create belts, nixie tubes, flap displays | D2 | own color field; belts may take water (W1) | yes: clear the color (nixie back to orange) |
| Steam Rails smokestacks, buffers, headstocks | D5 | own color field | yes: clear the color |
| PneumaticCraft pneumatic door, aphorism tile | D5 | own color field | yes: default color |
| FramedBlocks framed target | D5 | own color field | yes: default overlay |
| CC: Tweaked turtles | D5 | washes with a water bucket instead (W1) | optional: soap as a second wash |
| Cat collars | vanilla | S4 handles only own wolves | yes: collar back to red |
| Sign text color | D4 | soap wipes the whole text, there is no "back to black" | optional |

### 2.5 Wrong or risky results (verify)

1. **Tag-joined members may change variant when dyed.** Moonlight color sets include blocks added through tags: Fantasy
   Furniture venthyr and bone candles, Buzzier Bees soul candle, Supplementaries soul candle holder, Farmer's Respite
   coffee candle cakes. The audit expected dye to turn them into the vanilla colored block; that was not checked in game
   (DY-01, DY-02). Beds are now left alone by dye and soap (`ColorFamilies`), and so is every block with a block entity
   outside `#creativecompat:world_dye_keeps_data`. Membership in a Moonlight set does not by itself make dye work on a
   block: the families the sets miss are listed in `ColorFamilies.OWN`, not registered with Moonlight (3.5).
2. **Valve handles** wash to the copper valve handle (fixed: `UndyedLook`, DF2; before it was the white handle).
3. **Toolboxes** wash to the brown toolbox, Create's crafted one (fixed the same way; before it was white).
4. **Rusted iron does not wash, oxidized copper does.** S2 takes exposed and weathered Immersive Weathering iron
   back to clean, but not rusted (11 blocks). Waxed rusted only loses the wax.
5. **Chalk marks** come off with soap (fixed in `UndyedLook`; before they washed to a white mark).
6. Canvas signs are both a color set (S1) and a text holder (S3); soap takes the color first and keeps the text (DY-04, 2026-12-24).
7. Create sails: soap gives the white sail; shears already cut any sail back to the sail frame (Create), so no fix needed.

### 2.6 Neither works, both could

Colored families that are not Moonlight color sets (the color sits in the middle of the id, or the set is short).

| Family | Colors | Notes | Candidate |
|---|---|---|---|
| SecurityCraft reinforced wool, carpet, concrete, terracotta, glazed terracotta, stained glass, pane | 16 each | infix naming; reinforced blocks have a block entity (owner) | yes, needs owner carry-over |
| Clayworks chiseled terracotta bricks | 16 | infix naming; undyed `chiseled_terracotta_bricks` exists | yes |
| Create Framed horizontal and vertical stained framed glass and panes | 16 x 4 | infix | yes |
| Glow Ink Plus glow wool and glow carpet | 16 x 2 | infix; soap could also take off the glow (to plain wool) | yes |
| Colored Water condensed / luminous cauldrons | 16 x 3 | infix | yes |
| Create nixie tubes | 15 + orange | Create's own dye (D2), no soap | soap only (2.4) |
| Create D&D blueprint blocks | 14 | short set | yes if the base exists |
| Create Deco placards | 15 | holds an item, so likely a block entity (not read) | yes, needs carry-over |
| Dave's Building gilded boilers | 16 (was 14: red and black are registered as `guilded`, mapped since 1.4.0) | full set | yes |
| Dustrial Decor neon lights | 8 | short set | dye within the 8 only |
| Lightman's Currency vending machines, large vending machines, freezers, card displays (13 woods) | 15 each | block entity with stock | no (stock loss risk), or with carry-over |

Not dye families: Quark corundum and crystal lamps (own colors), blossom trees, tulips, Rustic Delight bell peppers.

### 2.7 Soap without dye: unclean states

No block in the pack is bloody. Cracked blocks are damage, charred logs are burnt, and snowy / frosty blocks melt on
their own: none of those are soap cases. The rest:

| State | Blocks | Clean twin | Existing clean | Soap candidate |
|---|---|---|---|---|
| Mossy | vanilla 9 (incl. infested mossy stone bricks), Immersive Weathering 11, Quark 7, Twigs 8, SecurityCraft 8, Botania 6 (livingrock, livingwood, dreamwood), Create Deco 140 (8 brick colors x shapes), Architect's Palette heavy, Philips Ruins, Redeco stepping stones, mossy waystone | all of these | IW shears on its own list (coverage of the mod blocks not checked); none for Create Deco, Botania, SecurityCraft | yes, the main gap; Create Deco is mossed by fan washing with no way back |
| Overgrown | Architect's Palette overgrown algal bricks (5 shapes) | algal bricks | none | yes |
| Rusty | Dustrial Decor 16 (pack fan recipes rust them), Quark rusty iron plate 4, Dramatic Doors rusty doors 4, IW rusted 11 | all | none (IW axe scrapes exposed only) | yes |
| Dirty | Quark dirty glass and pane | glass, pane | none | yes |
| Sooty | Sooty Chimneys dirty chimneys 7 | clean chimney | scraping | optional, as a second way |
| Sandy | Immersive Weathering sandy stone, cobblestone, stone bricks, chiseled (16 shapes) | stone family | IW's own removal not checked | yes |
| Ashen | Supplementaries ashen basalt | basalt | none | yes |
| Muddy | muddy mangrove roots | mangrove roots | none | maybe (gives up the mud) |
| Floral moss | Floral Enchantment flower mossy cobblestone / stone brick (34) | mossy block (flower off) | none | no (decoration, not dirt) |

Not soap cases: Botania mossy apothecary (its own block), sandy waystone (a style, no dirt).

### 2.8 Proposals (for the owner)

| # | Proposal | Work | Size |
|---|---|---|---|
| P1 | Add the 2.5.1 tag-joined members to `#creativecompat:no_world_dye` | KubeJS tag via `global.tags` | small |
| P2 | Soap on unclean blocks (2.7): mossy, overgrown, rusty, dirty, sandy, ashen, rusted IW iron; a pair list generated from the dump and applied by the same soap hook | Creative Common (soap mixin on `SoapWashableHelper`), generator | medium |
| P3 | Fix soap targets: valve handle to copper, toolbox to brown, chalk mark removed | Creative Common (same hook) | small |
| P4 | Soap clears block-entity colours: CfB units, Create belts / nixie / flap displays, Steam Rails, PneumaticCraft, framed target, cat collars | Creative Common, one adapter per mod | medium |
| P5 | Infix color families (2.6) as color sets (Moonlight lets addons register sets) | Creative Common | medium |
| P6 | In-world dye for block-entity sets (2.3) with block-entity carry-over, at least banners, shulker boxes, presents, flags | Creative Common (replace the skip with a copying swap) | medium, needs a dupe check |

### 2.9 In-game checks

- [ ] **DY-01:** dye a placed Fantasy Furniture bed (single and double) with red dye. Expected today (2.5.1): it may turn into
  half a vanilla red bed. Record what happens.
- [ ] **DY-02:** dye a Buzzier Bees soul candle, a Supplementaries soul candle holder and a Farmer's Respite coffee candle cake.
  Record whether the variant is kept.
- [ ] **DY-03:** dye a Create belt, then right-click it with a water bucket (W1). Record whether the color clears and the
  bucket stays full.
- [x] **DY-04:** write on a dyed canvas sign, use soap. *PASSED 2026-12-24 (SQ-DY-02): the sign turns plain and keeps its text.*
- [ ] **DY-05:** soap a brown Create toolbox holding items, and a red valve handle. Expected: brown toolbox, contents kept;
  copper valve handle. *2026-12-06 scratch server (r1206, SQ-W2G-09): PASS. The text said white toolbox and valve handle until 2026-12-09; section 3.3 and the code (`UndyedLook`) give brown and copper.*
- [ ] **DY-06:** shear a Create Deco mossy brick, a Quark mossy cobblestone brick and a SecurityCraft reinforced mossy
  cobblestone. Record which lose their moss (IW shears coverage, 2.7).

## 3. How it works (owner decisions of 2026-10-27, built 2026-12-28)

Row: `blocks/dyeing #1`; rulings B63 and B64 of [plan_1.4.0_build.md](plan_1.4.0_build.md); build record:
[step6_3d_results.md](todo/build_1_4_0/step6_3d_results.md). Code: `development/creativeCompat`, `dyeing/`. A dye click is
answered by `WorldDye` (in place of Supplementaries' dye tweak), soap by the same class; `ColorFamilies` says what a block
becomes, `BlockOwners` who may do it, `BlockSwap` changes it. One dye or one soap is used, and only when a block changed.
The client shows the new color when the server answers. Dye also works on the undyed block of a family.

**Who may.** A claim or another owner's block (FTB Chunks, SecurityCraft, another player's trader) refuses dye and soap:
nothing changes, nothing is used. Lightman's machines ask for the trader's `editSettings` right. Sharestones are not dyed in the world (3.1); their breaking and naming follow
Waystones (`restrictRenameToOwner = false` in this pack: anyone).

### 3.1 Off

| What | Rule |
|---|---|
| Colored Water fluid block and cauldrons | no in-world dye (`#creativecompat:no_world_dye`) |
| Botania flowers, mushrooms, petal blocks, floating flowers | neither dye nor soap (`no_world_dye`, `no_soap_wash`) |
| Sharestones | neither dye nor soap on a placed one (B144, `SwapExtras.before`: Waystones keeps a sharestone's color in its own list); dye the item |
| Canvas signs | dye colors the text only; soap makes a plain sign and keeps the text |
| Banners and flags with a pattern | neither dye nor soap in the world; the crafting table recipes work on any banner |
| Water on belts, water bucket on CC: Tweaked turtles | no longer washes the color off; soap does |
| Vibrant vaults, shipping containers | neither: storage of many blocks that spills on a block change |
| Beds, bedrolls, hammocks, sleeping bags, skull candles | left alone (one half would change, or the skull is lost) |
| Reinforced SecurityCraft and Colored Water cauldron families | no dye; soap on reinforced mossy blocks works for their owner only |

### 3.2 Contents

A block with a block entity takes part only when it is in `#creativecompat:world_dye_keeps_data`
(`kubejs/data/creativecompat/kubejs/tags/blocktags.js`): shulker boxes, sacks, presents, sharestones (listed, but refused in the world, 3.1), wells, silt and
botany pots, campfires (vanilla, soul, tinted), banners and flags, ProjectRed lamps, pet beds, Framed glass doors,
toolboxes, valve handles, placards, canvas signs, Lightman's vending machines, freezers and card displays.

- When the new block uses the same kind of block entity, that block entity stays in the world; the old block's removal code
  does not run. Nothing is copied, spilled or doubled.
- When the kind differs or the color is part of it (banners), a new one is filled first; the block changes only when it holds
  every tag of the old one. One tag may go: Unlit Campfire's burn time, from a vanilla campfire to a tinted one
  (`BlockSwap.mayGo`). A dyed campfire burns without end; soap gives a plain campfire with a full burn time (in this pack
  every campfire burns without end).
- All parts of a block change together; if the level refuses one part, all are put back.
- Trader stock, trades, money, owner and number stay.

**Other mods' own dyeing** is stopped where it gave free dye or ignored claims: Tinted Campfires' click listener
(`TintedCampfiresNoOwnDyeMixin`), Create toolboxes, valve handles and seats (`CreateNoFreeDyeMixin`). Create sails still
pass a color to the sails beside them for free, but only for players who may build there (`CreateSailDyeMixin`). A
dispenser with a dye before a campfire works as Tinted Campfires has it.

### 3.3 Soap targets

| Block | Soap result |
|---|---|
| Create toolbox (any color) | brown toolbox (Create's crafted color), contents kept |
| Create valve handle (any color) | copper valve handle |
| Any dyed glass (Create Framed, stained glass, Quark framed glass) | clear glass, never white |
| Glazed terracotta | nothing (no undyed target) |

### 3.4 Soap for blocks that keep their own color

`SoapAdapters`, one per mod:

| Blocks | Soap result |
|---|---|
| CfB cooking table, counter, corners, fridge, sink | CfB default color, both halves of a fridge |
| Create belts, flap displays | color cleared |
| Create nixie tubes | orange |
| Steam Rails smokestacks, buffers, headstocks | color cleared |
| PneumaticCraft pneumatic door, aphorism tile | default color |
| FramedBlocks framed target | default overlay |
| CC: Tweaked turtles | color cleared |
| Own wolf, cat, shiba collars; sheep | collar red; sheep white; other players' pets unchanged |
| Sign text | unchanged: soap wipes the whole text |

Soap on a waxed or oxidized door changes both halves. Soapy air (section 5) runs no adapters and no unclean pairs, and leaves
owned blocks alone.

### 3.5 Families outside Moonlight's color sets

Listed in `ColorFamilies.OWN` (registering a set with Moonlight does not make dye work on it): Clayworks chiseled terracotta
bricks, Create Framed horizontal and vertical stained framed glass and panes, glow wool and glow carpet, D&D blueprint
blocks, Create Deco placards (the plain one is white), Dave's gilded boilers, Dustrial Decor neon lights (dye within the 8,
no soap), Lightman's vending machines, large vending machines, freezers and card displays.

Glow wool and carpet wash in two steps (color off, then glow off). Glow ink on wool or carpet gives the glow version of the
same color, 1 ink each; plain white gives white glow wool.

### 3.6 Soap on unclean blocks

Soap turns mossy, overgrown, rusty, dirty, sooty, sandy, ashen, muddy and floral-mossy blocks into their clean twin, shape
kept. The pair list (296 pairs) comes from `tools/gen_unclean_blocks.py`; `UncleanBlocks` applies it. A mossy waystone stays
a waystone.

### 3.7 Tools

| Tool | Block | Result |
|---|---|---|
| Shears | overgrown blocks, Floral Enchantment flower mossy blocks | clean twin, 1 durability, nothing drops |
| Hoe | muddy mangrove roots | mangrove roots, 1 durability |
| Shovel | Immersive Weathering sandy blocks | steps down (the mod's own) |
| Steel wool | rusty blocks | as before |

### 3.8 Not built (1.4.1 or later)

Crushed glow ink dye (dye and glow in one use) and glow chalk (light 7, marks only, dyes no block, washes off fully). No
chalk dyeing of wool or carpet (owner, 2026-12-27). The chalk and crushed dye parts of DY-14 wait with them.

Offline check: `tools/test_dyeing.sh` (in `check_all.py`) runs the swaps on the real mod jars without the game. JEI: the
dyeing and soap tabs are generated from `/dumpworldjei` (`tools/gen_jei_world.py`).

### 3.9 In-game checks (add to 2.9)

- [ ] **DY-07:** dye a filled shulker box, sack, present and Lightman's vending machine in world: contents kept, no duplicate on
  breaking. Soap each back.
- [ ] **DY-08:** dye and soap a plain banner in world (works), then a banner with a pattern (nothing happens); both still work in the
  crafting table.
- [ ] **DY-09:** right-click an IW sandy stone brick with a shovel (steps down), and with soap (clean stone).
- [ ] **DY-10:** soap a dyed Create Framed glass, a stained glass and a Quark framed glass: each becomes clear glass, not white. *2026-12-04 scratch server FAILED (r1204, SQ-W2G-09): soap on a red `createframed` stained framed glass gave `createframed:white_stained_framed_glass`; fixed by `UndyedLook` (Create's clear `create:framed_glass`), PASS in r1206 (2026-12-06).*
- [ ] **DY-11:** soap a colored glow wool: white glow wool; soap again: plain wool; glow ink on wool: glow wool.
- [ ] **DY-12:** dye a Botania flower with dye and soap: nothing. Colored water: dye interaction off. Turtle with a water bucket:
  dye stays. *2026-12-04 scratch server FAILED (r1204, SQ-W2G-09): blue dye turns `botania:red_mystical_flower` into `botania:blue_mystical_flower` in the world.*
  *Dye half PASS in r1206 (2026-12-06). Soap half fixed 2026-12-09 (`dyeing #9`): soap now honors `#creativecompat:no_world_dye` like dye (`SupplementariesSoapUndyedMixin`); retest both halves.*
- [ ] **DY-14:** crushed glow ink dye on white wool and carpet: glow version in the dye colour. Chalk on wool and carpet dyes it; glow chalk gives the glow version; glow ink costs 1 per block.
- [ ] **DY-13:** shears on overgrown algal bricks and floral mossy cobblestone; hoe on muddy mangrove roots; soap on one of each of
  the 3.6 states.

- 2026-10-28: planned from the scratchpad: water in a cauldron for decor washing recipes, e.g. old and weathered cardboard boxes (TODO `blocks/dyeing #5`). No code changed.

## 5. Soapy air (`dyeing #10`, plan_scratchpad_1214 R35, 2026-12-16)

A Create fan or Supplementaries bellows blowing through a **wet sponge that touches a soap block** washes what is behind the
sponge (Creative Compat `compat/SoapyAir`). Supplementaries already made bubbles with that setup; there is no new fluid.

| What | Result |
|---|---|
| Dirty glass and panes, as blocks or items | clean glass, panes |
| Dyed blocks in the airflow, up to the block that stops it | their undyed look, by the same rules as soap in the hand (2.1, 3.3; `no_world_dye` blocks stay) |
| Dyed items: thrown, and for a fan also on belts and depots | what the crafting grid gives for the item and one soap, whole stack |

Blocks are washed within half a second; a fan's items take Create's normal processing time, the bellows wash them at
once. Copper keeps its patina: only soap in the hand takes that off. Fans blow through wet sponges for this
(`#create:fan_transparent`); a fan that pulls washes nothing.

- [ ] **DY-40 Soapy fan:** fan, wet sponge in front of it, soap block on the sponge, red wool three blocks on -> bubbles in
  the airflow, the wool turns white. Throw dyed terracotta in between -> it comes out undyed. Take the soap away -> nothing.
- [ ] **DY-41 Soapy bellows:** the same with powered bellows; also dirty glass.

## Tests

### 1.4.0 build tests (open)

DY-16 to DY-28 and CQ-DY-29 to -31 are the drafted form of DY-07 and DY-09 to DY-13. The draft README expects
DY-18 and DY-22 to fail; their causes are fixed (3.2) and the rows state the fixed result.

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **DY-16:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Filled blocks keep everything through dye, a saved and reloaded area, soap and breaking: shulker box, sack, presents, toolbox, pots, placard, well, valve handle, glass door. Action: a bot places 14 kinds twice each and fills them (up to 5 stacks with a named worn sword and a potion, a present with names and note, a full well). The first of each: lime dye twice, blue dye twice, the area unloaded and loaded, compared, soap twice, lime dye, broken. The second is broken as it is. Expected: 7 of 7 clicks per kind say ok=true: right color, all parts, same items and data, nothing on the ground, 1 item used, 0 for the repeated click; the read after the reload is ok=true; the drops of the dyed one equal those of the never dyed one, item by item.
- [ ] **DY-17:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Lightman's machines with stock, money, a trade and a name keep all of it through dye, reload, soap and breaking; every part changes. Action: the owner places each machine twice; 640 diamonds, a named worn sword, coins worth 12345, one trade with a price, a shop name; the first one gets the walk of DY-16, the second is only broken. Expected: as DY-16; parts=2, 4, 2 and 1 at every step; the drops hold at least 641 items and are equal to the never dyed machine.
- [ ] **DY-18:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Campfires with food: vanilla and soul ones take a dye, tinted ones another color, soap gives the plain campfire; the food stays; the same dye again is not used up. Action: a lit campfire and a lit soul campfire with beef and a potato get the walk of DY-16 (soul: soap gives a normal campfire); a red tinted one gets red dye, blue dye, soap. Expected: 7 of 7 steps ok=true for both, the read after the reload too, drops equal; tinted: red dye used 0, blue dye gives the blue one, soap the plain one, beef inside each time.
- [ ] **DY-19:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) A second player dyes and soaps a block while the first has its screen open: the screen stays valid, taking items out neither loses nor doubles any. Action: bot 1 opens a filled sack, shulker box, toolbox, present; bot 2 dyes it lime; a second later bot 1 shift-clicks a stack out; bot 2 soaps it; bot 1 takes another. Then bot 2 has the trade screen of bot 1's vending machine open while bot 1 dyes it. Expected: every menu line says valid=true and not InventoryMenu; every take line equal=true (block, bag and ground counted together), the first with taken above 0.
- [ ] **DY-20:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Blocks left out stay as they are: vaults, shipping containers, beds, sleeping bags, skull candles take neither dye nor soap; soapy air washes a filled sack and leaves an owned machine and a sharestone. Action: a filled red item vault, a filled red shipping container, a red bed, a red sleeping bag and a skull candle get blue dye and soap; three fan lanes with a wet sponge and a soap block blow on a filled red sack, a blue vending machine and a red sharestone. Expected: 10 clicks with the block unchanged and nothing used, both stores still hold every item, nothing on the ground; after 20 s the sack is plain with its 23 diamonds, the machine blue and the sharestone red.
- [ ] **DY-21:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Dye and soap where a player may not build: another team's claim, a reinforced block, another's shop: nothing changes and nothing is used up; the owner can. Action: bot 1 claims a chunk with red wool, a filled red sack, a toolbox and mossy cobblestone; bot 2 clicks each with dye and soap, shears on overgrown bricks and glow ink on wool too; then bot 1. Outside the claim: reinforced mossy cobblestone and a stocked vending machine of bot 1, both halves. Expected: stranger: every click leaves block, contents and item as they were; owner: every click works for 1 item, the reinforced block becomes reinforced cobblestone and still names its owner. Reinforced red wool takes neither from anybody.
- [ ] **DY-22:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) A claim that lets others use blocks but not change them: dye and soap still do nothing there. Action: the owner sets "block interact" to public and leaves "block edit" at allies; a stranger clicks red wool, a filled sack, a toolbox, a valve handle and a red tinted campfire with blue dye, then wool and sack with soap. Expected: 7 clicks with the block unchanged and nothing used, the sack still full.
- [ ] **DY-23:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Every block of the pack that has a color family: blue dye gives its blue member, soap its undyed one, glass never turns white. Action: the probe sets every block of the registry that ColorFamilies knows, clicks it with dye, sets it again, clicks it with soap; in 8 parts. Expected: bad=0, white_glass=0 and ground=0 in all 8 parts; no bad line.
- [ ] **DY-24:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Moss, rust, sand, flowers and dirt: soap cleans each of the listed pairs; shears and hoe where the list names them; glow ink and the two soap steps of glow wool; a shovel on sandy bricks. Action: every row of unclean_blocks.csv except the mossy waystone (DY-28), as an owned block where it is a reinforced one; then wool and carpet with glow ink, dye, soap, soap; sandy stone bricks with a shovel. Expected: pairs good=335 bad=0 with_tool=40 (295 with soap, 40 with a tool), 1 soap or 1 durability each, nothing on the ground; glow ink costs 1 each time; glow wool loses the color first, then the glow.
- [ ] **DY-25:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Banners and flags: plain ones take dye and soap in every form; one with a pattern takes neither and keeps its pattern. Action: a standing, wall and ceiling banner and a flag, all red without pattern, get blue dye and soap; a red standing banner and a red flag with a white stripe get both. Expected: plain: blue, then white, 1 item each; patterned: nothing changes, nothing used, Patterns still there.
- [ ] **DY-26:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Families and own-color blocks that were only read: lamps, chiseled bricks, blueprints, boilers, neon, cauldrons, large pet beds; Rails, Pneumatic, framed target, turtle and fridge give their first look back with soap. Action: 9 blocks get blue dye and soap, the boiler and the neon also a color they do not have; a large pet bed one click of each; 12 blocks with a color of their own are placed, dyed by their mod, soaped twice; a dyed turtle gets a water bucket. Expected: the 9 as listed (glazed terracotta, blueprints and neon take no soap, the flower neither, the cauldron no dye); the pet bed changes all 4 parts; adapt lines dyed=true back=true used=1 again=0 same_block=true; the fridge has_color=false; the turtle still red after the water.
- [ ] **DY-27:** ([l_dyeing_server.qb](todo/build_1_4_0/tests_draft/l_dyeing_server.qb)) Soap on animals: an own wolf's, cat's and shiba's collar goes back to red, a sheep to white; a stranger's pet stays. Action: blue collars on a wolf, a cat and a shiba, tamed by bot 1; bot 2 uses soap on each, then bot 1 twice; bot 2 soaps a red sheep twice. Expected: stranger: blue, used=0; owner: red, used=1, the second time used=0; sheep: white, used=1, then used=0.
- [ ] **DY-28:** ([l_dyeing_server.qb](../tools/scratch_query/batches/r1228b/l_dyeing_server.qb)) Dye and soap leave a placed sharestone alone (B144); a mossy waystone soaped from either half stays the same waystone. Action: two sharestones, a plain and a red one, get names; red and blue dye on the plain one, soap on the red one, on both halves; two named mossy waystones get soap on the lower and on the upper half. Expected: the four clicks change nothing and use nothing, both stones stay in the list of their color; the waystones are waystones:waystone on both halves with name and id as before.
- [ ] **CQ-DY-29** ([l_client.qb](todo/build_1_4_0/tests_draft/l_client.qb)): Dyed and soaped blocks as a client draws them: color on all parts, contents still shown. Action: fourteen filled blocks in two rows, one shot as placed, one after lime dye, one after soap; a close shot of campfire, placard, banner and sharestone each time. Expected: every click ok=true. LOOK: in the dyed shots every block but the sharestone is lime on all its parts and the sharestone unchanged, in the soaped shots they are plain again (the campfire was red and the pet bed red before); beef on the fire, the sword on the placard, the goods in the machine and freezer windows, the water in the well and the stone above the sharestone are there in all of them.
- [ ] **CQ-DY-30** ([l_client.qb](todo/build_1_4_0/tests_draft/l_client.qb)): Dye and soap with the hand: the client shows the new color, one item is gone, the same dye again and a block that takes none do nothing. Action: lime dye, the same again (sneaking is not needed on wool), then soap on wool, a stocked sack and a toolbox; dye on a red vault and a vanilla bed is not used. Expected: after each click the block under the crosshair, as the client sees it, has the new id, and the hand holds one item less; no screen opens at a click that worked; the second click on lime wool leaves the count; vault and bed unchanged.
- [ ] **CQ-DY-31** ([l_client.qb](todo/build_1_4_0/tests_draft/l_client.qb)): The screen of a sack, shulker box and toolbox stays open and right while somebody else dyes and soaps the block. Action: the client opens each block; a fake player dyes it blue, then soaps it; after each the first slot is read, then a stack is taken out with a shift-click. Expected: the same screen is still open, the slots show the same items; the taken stack is in the bag and not in the block after opening it again; the block behind the screen has its new color. LOOK: the sack and toolbox screens are drawn as before.
- [ ] **DY-42:** ([k_ui.qb](../tools/scratch_query/batches/r0101/k_ui.qb)) Dye and soap on a sharestone do nothing; a campfire takes the dye and keeps its food. Expected: the sharestone stays plain and no dye or soap is used; the campfire becomes lime, then plain again, the beef on it both times, one item used each. (TODO `creative-compat-publish #67`, `blocks/dyeing #1`)
- [x] **DY-43:** ([p_ui.qb](../tools/scratch_query/batches/r0101/p_ui.qb)) Dye and soap by a client on a dedicated server: sharestone unchanged, campfire and wool change once, both sides agree. Expected: the block under the crosshair and the server's block are the same each time; the sharestone plain with 5 dyes and 5 soaps left; one dye for the campfire, one for the wool; the beef stays. (TODO `creative-compat-publish #67`, `blocks/dyeing #1`) *2027-01-01 scratch client PASSED (r0101, DY-43).*
