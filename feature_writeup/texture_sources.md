# Texture sources

Where every pack-owned texture came from, the texture rule, and the textures that break it. One row per texture in
[texture_sources/ledger.csv](texture_sources/ledger.csv) (generated); the hand-kept part is
[texture_sources/sources.csv](texture_sources/sources.csv). Audit started 2026-11-13.

## 0. At a glance (2026-11-13)

**Tool.** The owner's texture tools (palette swap, combine, painter, editor, scale) are documented in [texture_tools.md](texture_tools.md). With dev mode on, a Run offers a provenance row for `texture_sources/sources.csv` (source, tool, use) and reminds to rerun `python3 tools/texture_provenance.py --write`; the row is appended only on confirm.

2743 PNGs under `development/**/textures` and `kubejs/assets/**/textures` (build output skipped).

| Status | Count | Meaning |
|---|---|---|
| ok | 2363 | 2022 exact copies of upstream or vanilla art, 136 Mojang 26.1 baby mobs, 203 made with the owner's tools, 2 owner drafts |
| swap | 4 | AI art (or AI-directed): replace with human art. The four echo tools |
| redo | 27 | AI transform of human art: redo with the owner's tools from the recorded source, or replace |
| confirm | 349 | No evidence either way (most predate the session logs): owner to say |

Contact sheets: [swap and redo](texture_sources/sheet_swap_redo.png),
[confirm, edited or unmatched](texture_sources/sheet_confirm_painted.png) (pixels off any clean recolour, or no
source found), [confirm, clean recolours](texture_sources/sheet_confirm_recolour.png) (a human sprite in new
colors, tool unknown).

Owner questions per item (source, palette, tool), for `textures/tools #2` to `#4`:
[owner_questions.csv](texture_sources/owner_questions.csv) (2026-11-22; the ledger now has 21 redo and 385 confirm rows).

Placeholder textures waiting for owner art (copied human art, S2 ruling 2026-11-22; agents append):
[art_needed_2026-11-22.csv](texture_sources/art_needed_2026-11-22.csv).

No texture in the pack is image-model output. The session logs show no freehand drawing into a texture: every AI
hand on a texture was a script that recoloured, shifted, grayed or split a human sprite. Shape-drawing calls in the logs
were preview and contact sheets only.

## 1. The texture rule

- Every texture is human-made: upstream or vanilla art used under its license, or the owner's own drawing.
- Or it is made from human art by the owner's tools, on a source and palette a human picked:
  `textureswapper/palette_swap.py` (recolour, bulk recolour), `combine_tex.py` (layering), `scale_tex.py` and
  `upscale_sprites.py` (nearest-neighbor scaling). `textureswapper/` is the owner's local folder (git-ignored).
  Scripts that only call these tools count (`make_seasoning.py`, `make_salt.py`, `make_psugar.py`, `gen_jam_art.py`).
  `palette_swap.py` fixes (2026-11-22, TODO `textures/food #10`, ruling R5 of plan_unblocked_batch_1121.md): new
  `--even` (even rank spacing; a palette larger than the source is split into one run per source shade and the run's
  most-used color is taken, so non-monotonic palette colors such as dark reds among browns are no longer skipped) and
  `--interpolate` now also blends when the palette has as many colors as the source or more (run means). Without
  either flag the output is unchanged. No texture was regenerated: the owner reruns on their palettes and reviews.
  Test: `tools/test_palette_swap.sh` (in `check_all.py`).
- Not allowed: AI-drawn pixels, AI-chosen palettes or ramps, and one-off AI scripts that transform pixels themselves
  (hue shifts, brightness maps, greyscale splits) instead of going through the tools above.
- Every new or altered texture the pack or its mods use or distribute (human-made, copied or derived) gets a row in
  `sources.csv` in the same session: source file(s) and jar, tool and its arguments, and what it is used for. Rerun
  `python3 tools/texture_provenance.py --write` after adding or changing textures.
- Recipe in the file (owner, 2026-12-26): a texture is approved when its `sources.csv` row has status `ok`, and written
  up when that row names its source and tool. `texture_provenance.py --write` then stores both in the PNG's `recipe`
  metadata (pixels unchanged); any repo PNG named in `source` that has a recipe is nested, so steps chain. It covers rows
  added or changed after commit b34a3e607; older textures are the backfill row under Texture Tooling. By hand:
  `python3 textureswapper/recipe_tex.py show|set|sync`. Machine paths and email addresses are refused. An image editor
  may drop the field; the next `--write` restores it from the row.
- Enforced since 2026-12-01: `texture_provenance.py --commits` (check_all `texture_rows`, git only) FAILs when a texture
  under `development/` or `kubejs/assets/` added or changed after commit 819129056 has no row. Older textures: pixel
  copies are covered by the ledger's match; the rest were backfilled (240 rows, notes "backfill 2026-12-01", source by
  pixel test plus a name or shared-pixel rule, tool not recorded); the 93 whose source was not found are listed for the
  owner in [source_unknown.csv](texture_sources/source_unknown.csv), kept as they are. `--backlog` lists any left.
- Copper rule (owner, 2026-12-09): a copper oxidation palette swap leaves non-copper colors out on both sides, via
  `palette_swap.py --copper`. Source pixels that are not copper (grays, black, indicator lights) stay as they are, while
  pale cream highlights count as copper (owner, 2026-12-09); a part the owner leaves out by position is pasted back
  from the source with `combine_tex.py --rect`; palette pixels that are not copper (steel grays, black, a valve handle, marker pixels) are not sampled. The
  two selections are `COPPER_SOURCE_KEEP` and `COPPER_PALETTE` in `texturetools/core/palette.py`. `texture_rows` FAILs
  a `sources.csv` row under `creativeoxidation/` or a stage folder (`exposed/`, `weathered/`, `oxidized/`) whose tool
  runs `palette_swap` without `--copper`. Not covered (2026-12-18, `texture-tooling #8`): a one-color edit (inline
  `colors:` with `--keep-source`, no palette sampled, as the pipe interior rows of R60) and a swap whose source art is not
  copper (vanilla's iron cauldron, R82/R89), which `--copper` would leave unchanged. Applied backwards: the five Creative Oxidation swap rows (15 textures) were
  rebuilt on 2026-12-09 (TODO `mod-integration #141`).
- Shape rule for art fitted to another layout: the output has exactly the target layout's shape (alpha). Build on
  the palette-swapped target sheet and paste the other art only where it has the same part, cut with
  `combine_tex.py --rect` and moved with `--offset`; never use the other art as the base, since `combine_tex.py`
  pastes and never erases.

## 2. Statuses and what to do

| Status | Origin(s) | Action |
|---|---|---|
| ok | upstream, vanilla, mojang-26.1, human, owned-tool | none |
| swap | ai-drawn, or ai-transform the owner wants replaced | new art by the owner, or a fresh owned-tool derivation from a human sprite |
| redo | ai-transform | rerun from the recorded source with `palette_swap.py` / `combine_tex.py`; the result usually looks the same |
| confirm | unknown, mixed | owner says who made it and how; the answer becomes a `sources.csv` row |

## 3. How the ledger is built

`tools/texture_provenance.py` (about a minute):

1. **Pixel copy.** Every texture in every third-party jar and folder on disk (`mods/`, `server_mods/`, `devmods/`,
   `disabledmods/`, `jar_archive/`, `DecompiledMods/`, `*_upstream/`, member `libs/`, vanilla 1.19.2, resource pack zips;
   about 155k textures; the pack's own jars are skipped) is indexed by RGBA content. Same pixels = `copy`.
2. **Recolour test.** Otherwise a third-party sprite with the same alpha silhouette (for opaque squares, one sharing a
   name word) is compared color by colour. Every source color going to exactly one output color = `recolour`
   (`consistency=1.000`); pixels that break that map = `edited`, with the count in `offmap_px`. No candidate =
   `unmatched`. A match from an unrelated file (`unchanged=0.00`, different name) is a lead, not proof: few-color
   sources recolour onto almost anything.
3. **Session logs.** Claude Code transcripts (`~/.claude/projects/...`, from 2026-10-14; earlier work has none) are
   scanned for tool calls that name the file: `owned` (called the owner's tools), `paint` (ad-hoc pixel code that
   saved images), `script` (a generator). The current audit's own calls are skipped.
4. **sources.csv** rows override 1 to 3 (first matching glob wins). Rows it does not cover get an automatic origin:
   copy = upstream/vanilla ok; owned-only evidence = owned-tool ok; paint without owned = ai-transform redo;
   anything else = confirm.

Limits: textures from before 2026-10-14 have no log evidence, so a clean recolour made with `palette_swap.py` and one
made by an AI script look the same; those stay `confirm`. Mojang 26.1 files are not hash-checked (no 26.1 jar on disk).

## 4. Swap: AI art

| Texture | What it is | Source | Note |
|---|---|---|---|
| Creative Equipment `item/echo_axe`, `echo_pickaxe`, `echo_shovel`, `echo_hoe` (+ `.mcmeta`) | 12-frame animated strips | vanilla `diamond_<tool>` shape | Owner flagged. Frame 0 is an exact one-color-to-one-color recolour of the vanilla diamond tool, so not freehand, but `tools/echo_texture.py` (AI-written) picked the 12-step glow ramp and which pixels glow. Replace: owner draws frame 0 in the ramp colors (or a `palette_swap.py` of the diamond tool onto a human-picked echo palette), then `echo_texture.py animate` only steps the ramp |

## 5. Redo: AI transforms of human art

| Texture(s) | Source (human) | How it was made | Redo with |
|---|---|---|---|
| Rustic member `block/glowing_calamari_crate_side`, `_top` | Rustic Delight 1.7.0 `calamari_crate_side`, `_top` | ad-hoc brightness remap onto the Glowing Calamari colors (14 to 14 colors, wood unchanged) | `palette_swap.py` with the calamari shades only, glow ink sac palette. Owner flagged; the plain Calamari Crate is an exact Rustic copy (ok) |
| `kubejs/assets/wares/textures/block/*` (cardboard box, package sides) | Wares packages and boxes; Dustrial Decor cardboard colors | `make_cardboard.py` own remap with a tape mask | `palette_swap.py` (`--drop` for the tape) |
| Creative Engineering `block/weathered_cardboard_box` | Design and Decor box sheet | `make_cardboard.py` graying | `palette_swap.py` onto a gray palette |
| `kubejs/assets/solapplepie/textures/items/lunchbox_dye/*` (8) | the four lunchbox looks | `gen_lunchbox_looks.py` greyscale split into dye base + overlay | `palette_swap.py` onto a gray ramp for the base; overlay by hand or `combine_tex.py` |
| Canned food: CD `canned_cabbage` (8 px edited), `canned_carrot`; `canned_goods` `canned_fish`, `canned_mushrooms` | Canned Goods can sprites | ad-hoc recolour (2026-10-21) | `palette_swap.py` from the Canned Goods can |
| CD `item/cornmeal` | Create `wheat_flour` | ad-hoc recolour | `palette_swap.py` |
| CD `item/wooden_bucket`, `wooden_water_bucket` | a bucket sprite (nearest matches Extra Delight / Everything Copper buckets, about 57 px off-map) | ad-hoc pixel edits (2026-10-30) | owner check: most likely needs own art |
| CD `block/dough_block/cucumber_dough_block` | another dough block (match is a lead only) | ad-hoc recolour (2026-11-04) | `palette_swap.py` from the dough block the family uses |
| `kubejs/assets/vintagedelight` `item/cucumber_dough`, `cucumber_noodles` | Vintage KOTS `cucumber_dough`; Farmer's Delight `raw_pasta` | ad-hoc recolour | `palette_swap.py` |
| Hearth member `block/sunflower_stem` | a stem sprite (match is a lead only) | ad-hoc recolour (2026-11-09) | `palette_swap.py` |
| `kubejs/assets/beautify` `blocks/hanging_pot` | Beautify `hanging_pot` (36 px changed) | color-map `putpixel` script | `palette_swap.py --drop`, or `combine_tex.py` |
| Brewin' member `gui/keg` | Brewin' & Chewin' 4.5.0 `gui/keg` (98 % unchanged) | ad-hoc pixel edit of the GUI | owner check: hand edit in an image editor |

The full list with the matched source per file: `ledger.csv` rows with status `redo`.

## 6. Confirm: owner to say

Grouped by family. Recolour = a clean recolour of the named human sprite (only the tool is unknown); edited / unmatched =
pixels no recolour explains, or no source found.

| Family | Count | Pixel test | Question |
|---|---|---|---|
| CE `item/` components, grits, wires, dusts | 39 | 37 recolour (Immersive Engineering, Updated Engineering pack) | made with `palette_swap.py`? |
| CE `block/coil_block` (20), `dust_pile` (16), `plate_block` (11) | 47 | recolours of IE / Updated Engineering sprites | same |
| Beautify pots (`kubejs/assets/beautify/textures/blocks/pots`) | 50 | edited, 36 px each against Beautify's pot | flowers laid on with `combine_tex.py`, or by hand? |
| Creative Delight `item/` (cans, baking sheet, cake pan, teas, syringe) | 53 | 40 recolour, 11 edited, 2 unmatched | per file; `sample_syringe` has a working copy in `textureswapper/tex/` |
| Canned golem coats (`kubejs/assets/creativedelight/textures/entity/canned_golem`) | 15 | recolours of Canned Goods' golem | tool? |
| Creative Equipment shields | 14 | recolours of vanilla shield; `_nopattern` 2 to 21 px edited; felsic 19 to 21 px | hand-edited? |
| Creative Equipment GUI tints (`gui/*_tint.png`) | 12 | unmatched, 27x9 armor-stripe swatches | who drew them? |
| More Mooblooms coats | 11 | unmatched | README says "drawn for this mod": by the owner? `sunbloom` was recoloured from allium by `make_dandelion_texture.py` |
| Lunchbox looks (copper, iron, netherite + outlines) | 5 | recolours of Spice of Life's lunchbox; outlines unmatched | owner's art? (hand-named working file `ntherite_lunchbox_outline.png`) |
| Farmer's Delight cutting boards (stone, wood) | 11 | recolours of FD's board, stone ones edited | tool? |
| Barbeque's Delight trays (9 woods) | 9 | recolours | tool? |
| CD culture blocks (7), dough blocks (5) | 12 | edited / unmatched | tool? (dough blocks 2026-10-25 logs show both the owner's tools and pixel code) |
| `kubejs/assets/vintagedelight/textures/block` oat stages | 10 | recolours; `oat_stage0` unmatched | tool? |
| Title panoramas (`kubejs/assets/minecraft/textures/gui/title/background`) | 6 | unmatched | owner's screenshots? |
| Smaller: Lightman's Currency coins (4), Vintage Improvements springs (4), Creative Brewing potion buckets (6, `potion_bucket_texture.py` layer split of the vanilla water bucket), Hearth salt licks (3, `generate_salt_lick_textures.py` brightness ratio) and tilled end stone (2), Rustic pancakes (6), Creative Magic dark fire (2), Exposure camera bag (2), Solraspberry `liquid_diet_log`, CE `creosote_soaked_sawdust`, `amethyst_lens`, `layered_obsidian`, `felsic_block`, Create crushed aluminium, arrows | about 45 | mixed | per file; the potion bucket split and salt lick ratio are AI-written transforms, so they are `redo` unless the owner counts a layer split as a combine |

## 7. Derived textures: sources and use

Every owned-tool texture's source, tool and use is in `sources.csv` (families) and `ledger.csv` (per file, columns
`source`, `tool`, `used_for`). Families recorded so far:

| Family | Source | Tool | Used for |
|---|---|---|---|
| Seasoned overlays (CD `item/seasoned/*`) | The Salt's salted overlay shape; palettes from Brewin' cheese, FD onion, Veggies garlic, vanilla sugar, Ender's void pepper | `palette_swap.py` (`make_seasoning.py`) | overlay drawn over a seasoned dish |
| Pink salt (`kubejs/assets/salt`, Vintage `block/salt`) | The Salt 1.2.4.1 shapes; Vintage Delight pink salt palette | `palette_swap.py` (`make_salt.py`); lamp side = recolour + upstream wood combined | The Salt's blocks, ores, cauldron, lamp, items; Salt Layer |
| Powdered Sugar Block | vanilla moss block; powdered sugar item palette | `palette_swap.py` (`make_psugar.py`) | Powdered Sugar Block |
| Pack jam line (Vintage member jars, jellos, jam / jello blocks, interiors) | Fruits Delight jar, jam, jello textures; one color sample per jam | `palette_swap.py` (`gen_jam_art.py`) | jam jars, jellos, jam and jello blocks, mason jar fillings |
| Glowing Calamari items (CD) | Rustic calamari, slice, roll; glow ink sac palette; rice layer combined back | `palette_swap.py` (art notice) | Glowing Calamari, Slice, Roll |
| Cardboard Box and Package items | owner's drafts | by hand | Wares items |

## 7.1 Sprites made while the game loads (`RCL-`, built 2026-12-17)

Rows `metal-and-materials #3`, `#4`, `structure-contents #7` (R33, R92, R98, D106, D125, D126, D127). The sources of these recolors may not
be shared (Updated Engineering: no license file, Abnormals License; Philips Ruins and Create Deco: All Rights Reserved), so nothing of them is
in our jars or on disk. Creative Common `recolor/RecolorPack` (modeled on `Create6Looks`, a `MemoryPackResources` pack above the
player's resource packs through `BuiltInPacks.addOnTop`) reads the shape from the player's own installed file, applies the owner's
palette with `recolor/PaletteSwap` (the rank mode of `textureswapper/palette_swap.py`, with `--drop-darkest` and `--preserve`) in memory
and serves the result. Client only. A missing file: the sprite keeps its own look and the log has one line. `tools/test_recolor_pack.sh`
runs the Python tool and the Java code on the same files and compares every pixel.

| Sprite | Shape from | Palette | Overrides |
|---|---|---|---|
| red electrum ingot | Updated Engineering electrum ingot | ProjectRed red ingot | `projectred_core:item/red_ingot` |
| silver ingot | Updated Engineering silver ingot | 9 listed colors, the darkest 2 dropped | `immersiveengineering:item/metal_ingot_silver` |
| nickel ingot | Updated Engineering nickel ingot | 9 listed colors, the darkest 2 dropped | `immersiveengineering:item/metal_ingot_nickel` |
| chiseled bone bricks | Philips Ruins chiseled bone bricks | fractured bone bricks, 25 percent of the original kept | `philipsruins:block/chiseled_bone_bricks` |
| 14 rose gold decor sprites | the player's Create Deco 1.3.3 gold sprites (sheet metal, catwalks, bars, hull, ladder, support, chain link, cage lamp) | `mca:rose_gold_block` | new ids under `creativeengineering:block/palettes` |

- The pack must lie above the player's resource packs because Updated Engineering is an enabled pack with the same ingot paths. The ingots
  keep the recolored look even when the player turns Updated Engineering off in the pack screen, as long as its file is in the
  resource pack folder (D125). Without the file the ingots keep their own look; no fallback shape.
- **Updated Engineering is All Rights Reserved** (R103, 2026-12-17): every swap that starts from it is to be replaced, 51 baked sprites
  listed in `sources.csv` plus these three ingots (`texture-tooling #9`). The Philips Ruins source stays on the D106 default until ruled.
  The load-time work is to be benchmarked (`performance-and-server #51`).
- No wither version of the chiseled bricks exists; Architect's Palette has its own withered bricks and skull block, unchanged.
- Rose gold decor blocks: 15 blocks `creativeengineering:rose_gold_*` (sheet metal with slab, vertical slab and stairs, bars, mesh fence,
  hull, catwalk, catwalk stairs, ladder, support, cage lamp in four colors), registered only with Create Deco and, per R108/D127, only
  with MCA Reborn loaded; built from Create Deco's public block classes, blockstates and models rewritten from the jar (no copied json),
  loot, tags, `global.NCH` recipes from `vintageimprovements:rose_gold_sheet` and `mca:rose_gold_ingot`, dict keys, lang. No coin stack (D107)
  and no panel bars (D126).

Tests:

- [x] **RCL-01 Rose gold decor registry:** list the blocks -> 15 blocks; ten drop themselves; 15 have a recipe. *2026-12-17 scratch server PASSED (r1221a, SQ-RCL-01).*
- [ ] **RCL-02 Ingots and skull:** red electrum, silver and nickel ingots beside iron, gold and steel (hand bar and tooltips), and a wall of chiseled, fractured and plain bone bricks -> the three ingots have the Updated Engineering shape in red, pale blue gray and brown gray; the skull is faint against the bricks. Owner look CQ-RCL-01 ([user_checks.md](testing/user_checks.md)).
- [ ] **RCL-03 Rose gold decor look:** every rose gold block in front of its gold twin, a 4 x 4 wall of sheet metal, four lamps -> no purple and black, the same shapes as gold in the rose gold color, the wall joins into one sheet. Owner look CQ-RCL-02.
- [ ] **RCL-04 Without the files:** remove the Updated Engineering and Create Deco files, start the client -> the old ingot art, no rose gold decor sprites, one log line each, no crash. Not run.

## 8. History

- 2026-12-01: rows required for every new or altered texture, commit check, backlog backfill and the unknown-source
  list (process slim-down session 4, [report](todo/slimdown_report_4.md)).
- 2026-11-13: texture rule set by the owner; `tools/texture_provenance.py`, ledger, sources table, sheets. Owner
  flagged the echo tools and the calamari crate: echo tools swap, glowing crate redo, plain crate is upstream.
- 2026-12-17: 7.1 written: sprites recolored while the game loads (ingots, chiseled bone bricks, rose gold decor); R103 ruled Updated Engineering art may not be used (`texture-tooling #9`).
