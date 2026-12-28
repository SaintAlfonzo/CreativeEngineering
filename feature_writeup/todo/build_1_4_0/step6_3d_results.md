<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 3d results: dyeing and soaping placed blocks (2026-12-28)

Built, nothing run in game. The fixes of section 2.1 came after the first install and need the new `creativecompat` jar. Rulings: B63 and B64 in the [plan](../../plan_1.4.0_build.md); design:
[dyeing.md](../../dyeing.md) 2 and 3. File list: [step6_3d_files.csv](step6_3d_files.csv).
Short path: CP = `development/creativeCompat` (Java package folders left out).

**Install the new `creativecompat` jar before the next start or `/reload`.** These files describe the new jar:
`kubejs/data/creativecompat/kubejs/tags/blocktags.js` (with the installed older jar, soap no longer cleans colored water cauldrons and
canvas signs), `kubejs/assets/creativecommon/jei_world/dyeing/manual.json` and `soaping/manual.json` (rows that would promise too much).

## 1. What was done

| dyeing.md 3.8 | State | Main file |
|---|---|---|
| 1 disables (3.1) | built; Botania was already excluded, now also the floating flowers. Water no longer washes belts and turtles | `blocktags.js`, `CP mixin/CcTurtleNoWaterWashMixin.java`, `CreateBeltNoWaterWashMixin.java` |
| 2 soap targets (3.3) | was there (`UndyedLook`, DF2); kept, now reached through the new swap | `CP dyeing/ColorFamilies.java` |
| 3 dye with contents (3.2) | built | `CP dyeing/BlockSwap.java`, `mixin/BlockStateSwapMixin.java` |
| 4 soap adapters (3.4) | built | `CP dyeing/SoapAdapters.java` |
| 5 new families, glow in two steps, glow ink (3.5) | built | `CP dyeing/ColorFamilies.java`, `DyeClicks.java` |
| 5b | out: 1.4.1 or later. Chalk: no mod here dyes wool or carpet with it, nothing to turn off | - |
| 6 unclean pairs and tools (3.6, 3.7) | built, 296 pairs. Shovel on sandy blocks and steel wool on rust were there | `tools/gen_unclean_blocks.py`, `CP dyeing/UncleanBlocks.java` |
| 7 JEI | rows by hand and generators only; the generated tabs wait for `/dumpworldjei` | `tools/jei_world/tab_tools.py` |

## 2. How contents stay

- **Kept:** when the new block uses the same kind of block entity, that very block entity stays in the world. The old block's removal code
  and the new block's placing code do not run at that place, so nothing is copied, spilled or doubled.
- **Moved:** when the kind differs, or the color is part of it (banners), a new one is made and filled first. Only when it holds every
  tag of the old one is the block changed.
- All parts of a block change in one go. If the level refuses one part, all are put back.
- A block with a block entity takes part only when it is in `#creativecompat:world_dye_keeps_data`.
- **One tag may go:** Unlit Campfire's burn time (`CampfireLitTime`), only from the vanilla campfire block entity to one of Tinted
  Campfires (`BlockSwap.mayGo`). Any other tag that would be lost still stops the change.

### 2.1 Fixes after the first review

| Bug | Cause | Fix |
|---|---|---|
| Plain and soul campfires took no dye in the pack | Unlit Campfire writes a burn time into them, a tinted campfire has no place for it, so the check refused | the named exception above |
| A tinted campfire took the same dye again; without edit rights it was recolored and its food spilled | not the blocks' `use()`, which ignores dye, but Tinted Campfires' click listener. It takes the dye of the main hand whichever hand clicks and asks for no rights | `CP mixin/TintedCampfiresNoOwnDyeMixin.java` turns that listener off; it does nothing else. Food, shovel, flint and steel and fire charge are in `use()`, untouched |
| Toolboxes and valve handles took Create's free dye where ours refused | their own `use()` and `clicked()` | `CP mixin/CreateNoFreeDyeMixin.java`: a dye counts as any other item there. The toolbox opens, the handle turns |

**Burn time.** A dyed campfire has none: it burns without end, and rain does not put it out. Soap gives back a plain campfire, lit or unlit as
the tinted one was, with a full burn time and without Unlit Campfire's "burns without end" mark (`infinite`, set on generated campfires).
In this pack nothing changes by that: `campfireLitTime` and `soulCampfireLitTime` are 0, so every campfire burns without end anyway.

**The same pattern elsewhere.** Every class in `mods/` that knows dyes and block clicks was listed by its class file, then read once.

| Blocks | Finding |
|---|---|
| Create seats and sails | same as the toolbox: free dye, no rights asked. Fixed in the same mixin; a refused dye sits down, or does nothing on a sail |
| Create sails, dye of the same color | kept (`CP mixin/CreateSailDyeMixin.java`): Create passes the color on to the sails beside it for free, up to about 100. Now only for those who may build there |
| Chalk on those four Create blocks | counted as a dye there (its items are in `forge:dyes`) and recolored for free. Stopped too |
| Sharestones, pet beds, Botany Pots, Lightman's, wells, silt pots, presents, flags, stools | no dye code of their own |
| Cooking for Blockheads; Create belts, nixie tubes, display boards; Rails smokestacks, buffers, headstocks; Pneumatic door, aphorism tile; framed target and signs; Power Grid screens, lamps, displays and plotter; Cozy's cat beds; Botania mana pool | only their own mod dyes them, ours never does, so no dye is used twice. Their dye still follows their own rules where a claim allows use only (cat beds ask for the owner). Left as it is |
| Dispenser with a dye before a campfire | Tinted Campfires' own: works as before, spills the food and uses a dye also for the same color. Not a click, left as it is |

## 3. Every block family

"Tested": real mod classes in `tools/test_dyeing.sh`. "Read": the mod's code only.

| Family | Dye | Soap | Contents | Checked |
|---|---|---|---|---|
| Wool, carpet, concrete, candles and other plain color sets | yes | as before | none | tested for the loaded mods |
| Glass, terracotta and other undyed members | yes, new | clear glass, never white | none | tested |
| Glazed terracotta | as before | no | none | read |
| Shulker boxes | yes | plain box | kept | tested, full |
| Sacks | yes | plain sack | kept, also a waiting tick | tested, full |
| Presents, trapped presents, packed or open | yes | plain | kept, with names and note | tested |
| Create toolboxes | yes, now 1 dye | brown | kept | tested, full |
| Create seats, sails | yes, now 1 dye | white | none | tested |
| Create valve handles | yes, now 1 dye | copper | kept | tested |
| Placards (Create, Create Deco) | yes; the plain one is white | plain | moved | tested, with an item |
| Lightman's vending machines, large ones, freezers, card displays | yes, trader's `editSettings` right | plain | kept: stock, trades, money, owner, number | tested: 1, 2 and 4 parts in 4 directions; stock, owner and stranger on the vending machine |
| Sharestones | yes, both halves; links to its new color | plain | kept, with name, owner and id | tested |
| Wells, standing and hanging | yes, both halves | plain | kept, with water | tested |
| Silt pots, botany pots | yes | plain | kept (soap used to double the items) | tested; a plain block change spills them |
| Campfires, soul and tinted | yes | plain campfire | moved, with food; the burn time goes (2) | tested with Unlit Campfire |
| Banners, wall and ceiling banners, flags | one color only | white, one color only | moved | tested; with a pattern nothing happens |
| Pet beds, large pet beds | yes, all 4 parts | white | kept | tested; that pets stay linked was read |
| Create Framed glass doors | yes, both halves | plain door | moved | tested |
| Framed glass, horizontal, vertical, panes | yes | clear | none | tested |
| Glow wool, glow carpet | yes | color first, then the glow | none | tested |
| Wool, carpet with glow ink | 1 ink each | - | none | tested |
| ProjectRed lamps | yes | plain | none | read |
| Clayworks chiseled bricks, D&D blueprints, gilded boilers | yes | base; boilers white | none | read |
| Neon lights | within the 8 | no | none | read |
| Canvas signs | text only, as before | plain sign, text stays | kept | read |
| Nixie tubes, belts, display boards | Create's own | orange; plain | block entity untouched | tested |
| Cooking for Blockheads | its own | default color, both halves of a fridge | untouched | tested on the fridge |
| Rails smokestacks, buffers, headstocks; Pneumatic door, aphorism tile; framed target; turtles | their own | default color | untouched | read |
| Mossy, overgrown, rusty, floral, sandy, muddy, dirty, sooty, ashen blocks | - | clean twin | mossy waystone kept | tested: 1 mossy block, the waystone, the loaded pairs; rest read |
| Overgrown and floral with shears, muddy roots with a hoe | - | - | none | hoe tested, shears read |
| Wolf, cat and shiba collars; sheep | - | red; white | none | read |

## 4. Left out

| Block | Why |
|---|---|
| Vibrant vaults, shipping containers | storage of many blocks that spills when a block changes. Soap in the world is now off too: it doubled items |
| Beds, bedrolls, hammocks, sleeping bags | one half changes, sleepers are bound to the block |
| Skull candles | the skull is not kept |
| Colored water, Botania | by 3.1 |
| Reinforced and Colored Water families | by 3.5. Soap on reinforced mossy blocks works for their owner only |

## 5. Player-visible changes

| What | Old | New |
|---|---|---|
| Dye on blocks that hold things | nothing, or Create's free dye | 1 dye, contents stay |
| Dye on Create seats and sails | free | 1 dye for each block; the same color again still spreads over the sails for free |
| Soap on a door's wax or patina | one half changed, the door broke | both halves |
| Soap on wolves, cats and sheep | nothing: Supplementaries compares the wrong thing | collar red, wool white, 1 soap |
| Water on belts, water bucket on turtles | washed the color off | nothing; soap does it |
| Dye or soap in a claim, on another's trader or SecurityCraft block | not asked | nothing happens, nothing is used |
| Soapy air | every block | leaves owned blocks alone |

## 6. Tests

`tools/test_dyeing.sh` (new, 77911 checks, about 13 s, in `check_all.py`): loads 19 real mod jars from `mods/` beside the Forge patched
classes, with a real chunk. It applies our mixins, and on the same methods those of Creative Atmosphere (`onPlace`, chunk block change)
and Creative Oxidation (soap). Each swap is made from every part, there and back; both hands, survival and creative, server and client.
Run without `BlockStateSwapMixin`, hundreds of checks fail, so the test does notice a loss.
Unlit Campfire's own two mixins run too. `OwnDye.java` sends each click on to the other mod's code when ours refused or was not asked: both
hands, claim and adventure mode, same color. Without each fix of 2.1 the test fails. Mixins are applied by a small stand-in, not by Mixin itself.

Other checks: `gen_unclean_blocks.py --check`, `node --check`, and `mixin_audit.py`: the new mixins find their targets, except
`BlockStateSwapMixin`, whose nested class name the tool cannot read (the test covers it). WorldEdit's hook on the chunk's block change was
only read. `check_all.py --fast --changed --code`: 110 run, 0 failed, 1 skipped for the first build; 25 run, 0 failed, 3 skipped (slow) for the fixes of 2.1.

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| DY-07 | full shulker box, sack, present, toolbox, silt and botany pot, stocked vending machine | dye, soap, break | same items, once; nothing on the ground | server |
| Open screen | two players, one has the sack or box open | the other dyes it | the screen keeps working, no doubled items | client and server |
| Trader | stocked machine, two players | both dye both halves | only the owner's click works; terminal icon changes | client and server |
| Sharestone | red and blue pair | dye one, use it, reopen the world | links to its new color, name kept | client and server |
| Claims | FTB claim, reinforced block of another player | dye, soap | nothing changes, nothing used | server |
| Campfires | lit plain, soul and tinted campfire with food | same dye twice, other hand, then soap; food, shovel, flint and steel, fire charge | 1 dye per new color, food stays, the tools work | client and server |
| Create in a claim | toolbox, valve handle, seat, sail where use is allowed and editing not | dye | color stays, no dye used; opens, turns, sits | server |
| Look | every family of section 3 | dye and soap | the color shows at once, no flicker, contents drawn (campfire, placard) | client |
| Adapters | smokestack, buffer, headstock, pneumatic door, aphorism tile, framed target, turtle | soap | default color, 1 soap; a second one is not used | client and server |
| Pets | own and foreign wolf, cat, shiba; sheep | soap | own ones red, sheep white, foreign ones nothing | server |
| Tools | overgrown and floral block, muddy roots | shears, hoe | clean, 1 durability, no drops | server |

## 7. Defaults taken

- Dye works on the undyed block too. Toolboxes and valve handles cost 1 dye like all others.
- Who may dye a sharestone follows Waystones: with `restrictRenameToOwner = false` in this pack, anyone.
- Lightman's machines ask for the `editSettings` right. Soap on a display board clears all lines and keeps their glow.
- The client no longer shows the new color before the server answers.
- Soapy air does no adapters and no unclean pairs, so it does not take moss off.
- Botany pots were added to dye.

## 8. Not verified

- Everything in game: looks, sounds, open screens, JEI rows, saving and loading a world with changed blocks.
- Sitting down on a seat after a refused dye (the test stops where the seat makes its entity).
- FTB Chunks and SecurityCraft rights, and all rows marked "read".

## 9. What later steps owe

| Step | What |
|---|---|
| 7 | `/dumpworldjei` with both new jars, then `python3 tools/gen_jei_world.py`. Not before: with today's dump the soap tab would list the vaults. The dump gains a section `dyeing` |
| Writeups | `dyeing.md`: 2.5.1 is wrong (registering a set with Moonlight does not make dye work on it), sections 3.2 to 3.7 as built; test list DY-07 to DY-14; changelog bullet |
| Release | jars: creativecompat; creativedevtools (for the dump) |
