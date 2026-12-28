<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Wood types and Every Compat (2026-12-27)

**Type:** investigation report for rulings B14 and B75 of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md): rows `recipes/wood #5` and `wood-recipes #1`, with
`cooking/kitchen #38` and `blocks/framed-and-decor #14`, which wait for the wood list. Nothing in the pack was changed.

**Full matrix:** [wood_types.csv](wood_types.csv), 160 rows (items) by 29 woods.

## 1. Short version

- The pack has 9 vanilla woods and 20 other wood or plank types. Five of the others are close to complete and have a
  source: ancient, azalea and blossom (Quark), twisted (Architect's Palette) and cherry (Vinery).
- Every Compat never makes a vanilla wood variant, by design. It can be extended with an addon module, but the pack's
  own lists are cheaper and keep the art at build time or in existing builders. Recommendation: do not use it for the
  Creative Delight blocks.
- **Every Compat's Handcrafted furniture looks uncraftable** for all 7 woods it is made for: the board every recipe
  needs has no recipe (from code and recipe ids, not seen in game). Scripts can fix it.
- **Biomes O' Plenty variants without Biomes O' Plenty content:** Lightman's Currency, Steam 'n' Rails and Dramatic
  Doors register 275 blocks (6,171 block states) for 11 woods the pack does not have. No TODO row was found for it.
- Driftwood loses its source of planks with ruling B10 (its log crafts to oak planks). Its set is about 95 blocks and
  5,201 states.

## 2. How the counts were made

| Data | Source | Date |
|---|---|---|
| Items, recipes, tags, loot, trades | dumps in `kubejs/exported/` | 2026-12-27 (a few loot files 2026-11-10 to 2026-12-24) |
| Block states | block state list of scratch run r1222fx: 15,115 blocks, 763,791 states | 2026-12-23 |
| Every Compat behavior | decompiled `everycomp-1.19.2-2.5.36` and Moonlight 2.3.7, read only | jar 2026-04-25 |
| Structures | block palettes of 4,672 structure templates inside the jars | 2026-12-27 |
| Pack scripts and own mods | `kubejs/`, `development/` | 2026-12-27 |

CSV cells: `own` (the owning mod or the pack registers it), `every_compat`, `moonlight` (made for every detected wood by
Supplementaries, Supplementaries Squared or Immersive Weathering), and `..._no_recipe` (registered, but no recipe with
the item's id in the dump). `_no_recipe` was checked for Every Compat and Dramatic Doors only. The five `recipes` rows
hold recipe counts. Not in the CSV: 34 Every Compat leaf items (hedges, leaf carpets) and `everycomp:all_woods`.

## 3. Wood types

"Own", "EC" and "ML" count the items of the CSV per wood (own, Every Compat, Moonlight), without the recipe rows.

| Wood | Mod | How it is obtained | Own | EC | ML |
|---|---|---|---|---|---|
| oak, spruce, birch, jungle, acacia, dark oak, mangrove | Minecraft | trees | 155 each | 0 | 0 |
| crimson, warped | Minecraft | huge fungi | 149 each | 0 | 0 |
| ancient | Quark | Ancient City chests, wandering trader (sapling), then grown | 39 | 46 | 4 |
| azalea | Quark | trunk of azalea trees | 38 | 46 | 4 |
| blossom | Quark | blossom trees (6 leaf colors), wandering trader | 36 | 46 | 4 |
| bamboo | Quark | crafted from bamboo | 60 | 1 | 4 |
| twisted | Architect's Palette | warping recipes only (sapling, log, planks, leaves), no worldgen | 28 | 53 | 4 |
| cherry | Vinery (in Creative Brewing) | cherry trees in mountain forests, wandering winemaker | 27 | 54 | 4 |
| driftwood | Upgrade Aquatic | beach, ocean, river and swamp features, flotillas, fishing junk, trader | 25 | 57 | 4 |
| livingwood | Botania | pure daisy | 12 | 1 | 4 |
| dreamwood | Botania | elven trade | 12 | 1 | 4 |
| shimmerwood | Botania | craft only; planks, slab, stairs | 3 | 0 | 0 |
| rubberwood | Myrtrees | rubber trees in jungles, trader; log, planks, leaves and sapling only | 7 | 1 | 4 |
| treated, vertical treated | Immersive Engineering | planks with creosote; some village houses | 8, 6 | 0 | 0 |
| smoked | Create: Dreams & Desires | smoking recipes | 17 | 60 | 4 |
| rubber, spirit | Create: Dreams & Desires | none found; merged into oak | 14 each | 1 each | 4 each |
| river | Upgrade Aquatic | merged into oak; its sapling (Mulberry) is still sold | 29 | 1 | 4 |
| charred | Immersive Weathering | burnt or smelted planks | 7 | 0 | 0 |
| old industrial | Engineer's Decor | craft only | 4 | 0 | 0 |
| seatwood | Interiors | craft only; planks | 1 | 0 | 0 |

- Rose (Dreams & Desires) is already cut whole. Vinery's apple tree has a log and wood but no planks. Immersive
  Engineering's fiberboard is in the planks tag but is not a wood.
- Modded woods are rare in structures: only 13 jars have templates that use them.
- Older numbers in [perf.md](../perf.md) section 11 are out of date: it says 113 wood types, while
  `config/everycomp-wood_types.toml` lists 13 non-vanilla ones; it says 12.75 s of server data, while the log of
  2026-12-27 shows about 0.6 s.

### 3.1 Where the usable woods have gaps

| Item | Has it | Missing |
|---|---|---|
| Spice rack, tool rack, fruit basket (Creative Delight) | vanilla 9, ancient, azalea, twisted, bamboo, driftwood, livingwood, dreamwood, rubberwood, treated, vertical treated, smoked | **blossom, cherry** |
| Composter (Creative Delight) | vanilla 9, ancient, azalea, blossom, twisted | cherry, bamboo, driftwood, Botania, rubberwood, treated |
| Tray, basin (Barbeque's Delight, in Creative Delight) | vanilla 9 | every other wood |
| Cutting board (Farmer's Delight) | vanilla 9 | every other wood |
| Half cabinet (Hearth & Harvest) | vanilla 9 | every other wood |
| Cabinet (Farmer's Delight) | vanilla, Quark 3, twisted, cherry, driftwood, smoked, river | bamboo, Botania, rubberwood, treated |
| Storage Delight set (23 items) | vanilla 9, bamboo | every other wood |
| Wine racks (Vinery) | 7 vanilla, bamboo, cherry | crimson, warped, every other wood |
| Tracks (Steam 'n' Rails) | vanilla, Quark 3, Dreams & Desires 3 | twisted, cherry, bamboo, driftwood |
| Create saw, sawmill and cutting board recipes | vanilla 9, ancient, azalea, blossom, twisted | **cherry (none at all)**; bamboo has only log stripping, driftwood only log recipes |

Dramatic Doors registers short and tall doors for cherry (and river) without a recipe. Every Compat skips them because
the ids already exist.

## 4. Every Compat

### 4.1 What it makes today

404 items (403 plus the creative tab icon), 432 blocks with 22,555 states. The startup log's "477 compat blocks" counts
other Moonlight blocks as well. Twelve modules are active:

| Module | Items per wood | Blocks | States |
|---|---|---|---|
| Handcrafted | 16 | 147 | 5,600 |
| Another Furniture | 7 | 48 | 5,984 |
| Quark | 8 (not for Quark's own woods) | 66 | 4,433 |
| Architect's Palette | 5 (not twisted) | 30 | 2,658 |
| Decorative Blocks | 4 | 27 | 1,698 |
| Beautify | 3 | 21 | 980 |
| Twigs | 1 | 7 | 448 |
| Dramatic Doors | 2 (smoked only) | 2 | 256 |
| Create (windows) | 2 | 14 | 231 |
| Storage Drawers | 7 | 49 | 175 |
| Lightman's Currency | 4 (twisted, cherry, driftwood, smoked) | 16 | 52 |
| Farmer's Delight (cabinet) | 1 | 5 | 40 |

| Wood | Blocks | States |
|---|---|---|
| smoked | 65 | 3,713 |
| driftwood | 62 | 3,449 |
| cherry | 60 | 3,438 |
| twisted | 58 | 3,014 |
| ancient, azalea, blossom | 51 each | 2,612 each |
| leaf sets (Fruits Delight, Vinery, twisted) | 34 | 1,105 |

The pack already cuts 613 Every Compat ids for river, cactus, bamboo, rubber, spirit, rose, rubberwood, dreamwood and
livingwood (Creative Common's block cut list). Seven Handcrafted boards of those woods are left.

### 4.2 What it leaves out

- Every vanilla wood, and any variant whose id the base mod already registered.
- Mods with no module: Steam 'n' Rails tracks, Storage Delight, redeco, half cabinets, wine racks, and all of the
  pack's own blocks (composter, racks, basket, tray, basin, cutting board).
- Boats, signs and Architect's Palette vertical slabs.

### 4.3 Items without a recipe

57 of its items have no recipe with their id: 14 Handcrafted boards, 7 Handcrafted cupboards, the 16 Lightman's Currency
items (switched off in config, still registered), the driftwood post and stripped post, 17 leaf carpets, the tab icon.

**Handcrafted.** All 15 `handcrafted:oak_*` furniture recipes use the oak board. Boards come only from Handcrafted's 9
vanilla Create saw recipes. Every Compat turns the ingredient into its own board, and nothing makes that board: no
recipe, loot or trade. So the whole set of each wood (21 blocks, 800 states) should be uncraftable. The cupboard has no
recipe because of a bug in its module (it copies the counter's recipe id). This is inference from code and recipe ids.

### 4.4 Can it cover the pack's own blocks?

Yes in code, with a module in one of our mods (`EveryCompatAPI.registerModule`), but with these costs:

- Ids become `everycomp:<short>/<wood mod>/<wood>_<item>`, so the blocks no longer belong to the owning jar.
- No vanilla woods, so the existing lists for vanilla stay anyway.
- Textures are recolored from the planks at runtime. The owner asked for build time, not runtime
  (`cooking/kitchen #38`, 2026-11-17).
- The rack and basket art is itself built at client start from the planks, so Every Compat may find no base texture to
  recolor. Not tried.
- The jar gets a hard dependency on Every Compat and Moonlight.
- Config does not lower the block count: it is read for recipes, tags and tabs, never at registration. The brief
  [structures_contents.md](../briefs/structures_contents.md) step 7 expects `driftwood = false` to unregister the wood;
  it does not. Only the pack's cut list does.

Block states are the same on either route, since they depend on the block, not on who registers it:

| Item | States per wood |
|---|---|
| Spice rack, tool rack, basin | 4 each |
| Fruit basket, tray, cutting board | 8 each |
| Composter | 9 |
| **All seven** | **45 (7 blocks)** |

For comparison, one more wood in Every Compat is 51 to 65 blocks and 2,612 to 3,713 states.

## 5. Rulings that disagree

| Topic | One ruling | The other |
|---|---|---|
| Driftwood | in the default wood set (`cooking/kitchen #38`, 2026-11-17) | log crafts to oak planks (B10, 2026-12-27) |
| Botania, bamboo | Botania in the default wood set (2026-11-17) | both cut from Every Compat (2026-12-09) |
| Smoked | has racks, baskets and a full Every Compat set today | dropped (DF42 to DF48, 2026-12-13; `performance-and-server #53`, not built) |
| Treated wood | not in the default wood set | to be added to Every Compat as a standard wood (same rulings, not built) |

## 6. Choices

"Size" is blocks and states from the list of 2026-12-23, or states per block times woods for new blocks.

**1. One wood list for the pack. Recommended.** Everything else follows from it.
   - Full (every item): 9 vanilla, ancient, azalea, blossom, twisted, cherry.
   - Light (racks and basket, plus what their mod has): bamboo, livingwood, dreamwood, rubberwood, treated.
   - Dropped: driftwood, smoked, rubber, spirit, river. As they are: shimmerwood, charred, old industrial, seatwood.
   - Build cost: none by itself.

**2. Drop the driftwood set** (planks and everything made from them, keep the log). **Recommended**, because of B10.
   - Size: about -95 blocks, -5,201 states (62 blocks and 3,449 states of it Every Compat).
   - Build: cut list in Creative Common, scripts. If kept instead, B10 leaves the set with no planks.

**3. Drop smoked, rubber and spirit in 1.4.0. Recommended.** Already ruled; the row has no version set.
   - Size: smoked -86 blocks, -4,654 states; rubber and spirit are smaller.
   - Build: Creative Common jar (cut list generator, swap list to oak, lint), shared with choices 2 and 9.

**4. Handcrafted sets of Every Compat.** Check one recipe in JEI first.
   - (a) Fix: board saw recipes and cupboard recipes for ancient, azalea, blossom, twisted and cherry. 10 recipes,
     scripts only. **Recommended.**
   - (b) Drop the sets: about -105 blocks, -4,000 states for these five woods.

**5. Racks and fruit basket in blossom and cherry. Recommended.**
   - Size: +6 blocks, +32 states. Build: Creative Delight jar and the item dictionary (Creative Common jar). The art is
     built from the planks, so no new textures.

**6. Composter, tray, basin and cutting board for the full list**, with the existing lists and tools. **Recommended.**
   - Composter in cherry: +1 block, +9 states.
   - Tray and basin in the 5 modded full woods: +10 blocks, +60 states. New tray textures, made by the owner's tools.
   - Cutting board in the same 5: +5 blocks, +40 states, art from the existing build-time palette script. Two more
     (+16 states) if the Botania woods stay on the list as ruled in 2026-11-17.
   - Build: Creative Delight jar, scripts, a texture source row per texture.

**7. An Every Compat module for the Creative Delight blocks. Not recommended**, for the reasons in 4.4.

**8. Treated wood in Every Compat** (ruled 2026-12-13). **Recommend asking again before building.**
   - Size: about +61 blocks, +3,070 states, plus hanging sign and shelf (156 states). Estimate, needs a test start.
   - It has no log, so Moonlight does not detect it. It needs a hand-made wood type with a stand-in log, and recipes that
     use logs need checking one by one. Creative Common jar.

**9. Remove the Biomes O' Plenty variants. Recommended.**
   - Size: -275 blocks, -6,171 states, -308 items.

   | Mod | Blocks | States | Registered in |
   |---|---|---|---|
   | Lightman's Currency | 220 | 847 | `BOPCustomWoodTypes` |
   | Steam 'n' Rails | 33 (+ 33 unfinished track items) | 2,508 | `BiomesOPlentyTrackCompat` |
   | Dramatic Doors | 22 | 2,816 | `BiomesOPlentyCompat` |

   - Cause: Biomes O' Plenty is installed only for the Visceral Heap (8 blocks), and these mods check only that it is
     loaded. Woods: cherry, dead, fir, hellbark, jacaranda, magic, mahogany, palm, redwood, umbran, willow.
   - Build: one mixin per mod, in Creative Common next to the existing block cuts. The 220 Lightman's Currency
     recipes, which name logs that do not exist, go too.

**10. Cut leftovers of woods already cut. Recommended**, in the same jar change as 3.
   - 7 Handcrafted boards; the 16 switched-off Lightman's Currency items (52 states); hanging sign and item shelf of
     river, rubber and spirit (156 states per wood).
   - The last part cannot use Moonlight's own remover: in 2.3.7 it runs after the list is frozen and throws. A direct
     call at mod construction should work, but was not run.

**11. Processing recipes for cherry** (Create saw, sawmill, stripping, bark) and a recipe for its short and tall doors.
   **Recommended.** Scripts only, from the existing wood table. Optional: saw shapes for bamboo.

**12. No new sets for shimmerwood, charred, old industrial and seatwood. Recommended.** They are decoration or
   by-products.

**Total if all recommendations are taken:** choices 2, 3 and 9 remove more than 450 blocks and 16,000 states; choices 5
and 6 add 22 blocks and 141 states. Jars: Creative Common and Creative Delight.

## 7. Not verified

- Nothing was seen in game. The Handcrafted finding rests on code and recipe ids; the dump does not hold ingredients.
- Block states come from the list of 2026-12-23, not from the jars installed today.
- That players see the Biomes O' Plenty variants in JEI is inferred: they have a creative tab and no hide script was
  found. The three class names were found by a text search of the jars; the registration calls were not read.
- The size of treated wood in Every Compat is an estimate.
- The Every Compat module route and the direct Moonlight remover call were read from decompiled code, not built or run.
- Worldgen of Quark, Architect's Palette and Vinery trees comes from configs, data and existing docs.
- The structure count covers templates in jars, not the pack's own structure files in `kubejs/data`.
