<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Duplicate decorative blocks (2027-01-02)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the evaluation and cut of duplicate
decorative blocks; any agent working on it adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_block_dedup.md --open`. Open questions:
[plan_block_dedup_decisions.md](plan_block_dedup_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| D1 | "Redeco chairs" | Cut | 2027-01-01 | AskUserQuestion |
| D2 | "use quark charcoal block, paper lantern" | Keep Quark's; cut `architects_palette:charcoal_block` and `twigs:paper_lantern` | 2027-01-02 | owner, chat |
| D3 | "use twigs bamboo matt, cobblestone and mossy cobblestone brick set" | Keep Twigs'; cut Quark's bamboo mat and its cobblestone and mossy cobblestone brick sets | 2027-01-02 | owner, chat |
| D4 | "merge the twigs and iw mossy bricks as mossy and very mossy ... 2 stages in the iw moss growth process" | Bricks grow moss in two stages: `twigs:mossy_bricks` ("Mossy Bricks"), then `immersive_weathering:mossy_bricks` ("Very Mossy Bricks"), slabs, stairs and walls alike | 2027-01-02 | owner, chat |
| D5 | "ensure the under brick texture of both matches the used vanilla brick" | Both sit on the vanilla brick (Twigs already did: 198 of 200 brick pixels) | 2027-01-02 | owner, chat |
| D6 | "pin a brick review and put both twigs and iw cracked bricks as brick variants to keep" | Keep `twigs:cracked_bricks` and `immersive_weathering:cracked_bricks`; a brick review is pinned | 2027-01-02 | owner, chat |
| D7 | "use the create deco catwalks" | Cut `design_decor:{brass,copper,iron,zinc}_catwalk` | 2027-01-02 | owner, chat |
| D8 | "architects palette cracked endstone looks much better than iw, can that cracked texture be wrapped around the rest of the set? if so, include the cracked endstone, choral endstone, heavy and cracked heavy endstone, end vertical slab, and chiseled end stone bricks as the end stone set" | The end stone set: vanilla end stone blocks, Architects Palette's cracked, choral, heavy, heavy cracked and chiseled bricks, the end stone brick vertical slab, and Immersive Weathering's cracked slab, stairs, wall and vertical slab with Architects Palette's cracked texture. Immersive Weathering's full cracked block is then the spare one (cut with step 3) | 2027-01-02 | owner, chat |
| D10 | "use iw cracked with the ap texture on in for the cracked end brick, give smooth endstone a vertical slab, give choral, heavy, and heavy cracked an endstone palette, and leave chiseled to be matched with the rest of the sets 1 off blocks like chiseled and pillars" | Replaces D8's set. Chosen sets, each a block, slab, stairs, wall and vertical slab: vanilla bricks; cracked (Immersive Weathering's blocks with Architects Palette's texture, its full block included, so Architects Palette's cracked block is the spare); choral, heavy and heavy cracked (new shapes); smooth (Geode, new vertical slab). Chiseled stays a single block, to be matched later with the other one-off blocks (chiseled, pillars) | 2027-01-02 | owner, chat |
| D11 | "drop ap cracked endstone bricks. dont show endstone lamp in the visual, put endstone in the top left to mark it as the sheet source" | Cut `architects_palette:cracked_end_stone_bricks` (swap to Immersive Weathering's); the lamp stays in the pack, off the sheet; the end stone sheet carries end stone as its source block | 2027-01-02 | owner, chat |
| D12 | "leave andesite catwalk and sheet out of the renders, give vanilla polished andesite a wall, give create cut andestie a vertical slab and call it smooth, give small brick walls a vertical slab and name small bricks as a set per stone family along with smooth. mvoe the yet unchosen sets to the lower sets" | Chosen so far: vanilla polished (with a wall), Create's cut named Smooth (with a vertical slab) and small bricks (with a vertical slab), small bricks and Smooth in every stone family. Sheets show them first (with the natural stone), the rest below. The agent applied it to every stone Create cuts, including the polished wall where the vanilla stone lacks one | 2027-01-02 | owner, chat |
| D13 | "dont build the new smooth and small bricks, the other sets need evals for what gets moved and what gets recolored" | The new Smooth and small brick shapes are not built until the sets not chosen yet are evaluated: which are moved and which recolored | 2027-01-02 | owner, chat |
| D14 | "poloshed andesite wall needs tweaks so the edges of the pillars are the only place the outline of the texture show ... outline the pillars with the andesite outline", "do the same to heavy and heavy cracked walls", "endstone heavy*", "copycat door method*" | The new polished andesite, heavy and heavy cracked end stone brick walls carry their texture's outline on the edges of the pillars only, built the way Copycats+ builds its door from a material ([preview](renders/block_cut/walls/outlined_pillars.png); templates `tools/gen_outlined_wall_models.py`). The build needs the wall block to know whether a wall stands below or above it, so that stacked pillars have no seam | 2027-01-02 | owner, chat |
| D15 | "use quarks polished andesite bricks as andesite bricks and select its for the family. .doors and bars and panels from andesite" | Quark's polished andesite brick set is a chosen andesite set, to be named Andesite Bricks. Andesite doors and bars (andesite alloy) are off the sheets (agent's reading of the shortened second sentence) | 2027-01-02 | owner, chat |
| D16 | "creates polished cut andesite or design decore castel tiles will be used as cut andesite and given a vertical slab ... dont move them to the selected family yet" | One of Create's polished cut set or Design n' Decor's castel tiles becomes each stone's Cut set, with a vertical slab, decided across all stones ([comparison](renders/block_cut/stone/cut_candidates.png)). Neither is chosen yet | 2027-01-02 | owner, chat |
| D17 | "walls are approved until an in game check" | The outlined pillar walls are approved until seen in game | 2027-01-02 | owner, chat |
| D18 | "there is a gap between top and bottom. show a 2x2 patch instead, and ensure the texture wrapping and painting over multiple blocks is accurate ... include the pillar sides in the wall renders as well" | Wall pictures are a 2 by 2 run with a pillar at each end, drawn with a depth test so that nothing shows through between blocks | 2027-01-02 | owner, chat |
| D19 | "give natural endstone a full family set" | End stone itself gets a slab, stairs, wall and vertical slab | 2027-01-02 | owner, chat |
| D20 | "build the cobblestone sheet with cobble, mossy cobble, twigs cobble briccks ... add snowy, sandy, and each of the kelps in the second row as chosen families ... actually move snowy and sandy to before mossy" | [Cobblestone sheet](renders/block_cut/stone/focus_cobblestone.png): cobblestone, snowy, sandy, mossy, Twigs bricks and mossy bricks (with vertical slabs), Twigs cracked bricks (whole set new), then Kelpy | 2027-01-02 | owner, chat |
| D21 | "stone should follow the same pattern, and put chiseled in the stone family as another row ... smoothstone gets its own complete family, no chiseled" | [Stone sheet](renders/block_cut/stone/focus_stone.png): stone, snowy, sandy, mossy; their bricks with cracked, Kelpy and small bricks, with a chiseled row; smooth stone with a complete set and no chiseled | 2027-01-02 | owner, chat |
| D22 | "remove and pin the botania building blocks to magic plan" | Botania's building blocks leave the sheets and wait for the magic update (`decor-and-framed-blocks #34`) | 2027-01-02 | owner, chat |

## Goal

Owner, 2027-01-02: "the end goal of building block merges will be to establish a common shape list on the
andesite/granite/diorite and other common stones, and extend this to fit every stone family." Every small brick, castel
brick, polished brick and cut brick shape would then exist in every stone type. The owner called these examples, not
decisions: the shape list itself is not chosen yet.

## Order

| Step | Work | Who | State |
|---|---|---|---|
| 1 Evaluate | Sheets: [walls](renders/block_cut/walls/), [duplicates](audits/2027-01-02/dupes.md), [calcite](renders/block_cut/stone/calcite.png), [dripstone](renders/block_cut/stone/dripstone.png), [tuff](renders/block_cut/stone/tuff.png), [end stone](renders/block_cut/stone/end_stone.png), [andesite](renders/block_cut/stone/andesite.png), [stone](renders/block_cut/stone/stone.png), [small stones](renders/block_cut/stone/small_stones.png), [all stones](renders/block_cut/stone/) (`tools/render_stone_grid.py`, list [blocks.csv](renders/block_cut/stone/blocks.csv)) | agent, owner marks | sheets made 2027-01-02; marks open |
| 2 Textures and names | Very Mossy Bricks texture on the vanilla brick, names | agent | done 2027-01-02 (needs a restart to see) |
| 1b Unchosen sets | Per stone, decide for each set not chosen yet what is moved and what is recolored (lower band of each [stone sheet](renders/block_cut/stone/)). Recolors use the owner's tools with an owner-picked source and palette | owner, agent | open; the new Smooth and small brick shapes (D12) wait for it |
| 3 Cuts | Unregister the marked ids of Quark, Twigs, Architects Palette, Design n' Decor and Redeco with a swap for each to the kept block (`tools/gen_block_cuts.py`, registration mixins) | agent, one code writer | not started: after step 1, so each jar is built once |
| 3b New shapes | The 13 end stone blocks of D10 (`decor-and-framed-blocks #33`, ids under our own mod), drawn on the sheet from the existing textures | agent, one code writer | not started: with step 3 |
| 3c Chosen-set shapes | The shapes marked new on the sheets (`decor-and-framed-blocks #35`); the Smooth and small brick ones wait for step 1b (D13) | agent, one code writer | not started |
| 4 Moss stages | Vanilla -> Mossy -> Very Mossy in Immersive Weathering's moss spread, including recipes and shears | agent | not started |
| 5 Test | Server: ids gone, old blocks in a save become the kept ones, growth stages. Client: names, textures, JEI | runner | not started |

## Render faults in the sheets (noted by the owner, 2027-01-02; not to be fixed now)

- Crushing wheels and millstones (the grindstones) do not render right.
- SecurityCraft's reinforced blocks have the wrong tint (they come out green).

## Running changes

- 2027-01-02: plan made. Very Mossy Bricks texture and names in `kubejs/assets`. Nothing cut yet.
- 2027-01-02: sheets turned so one shape is a row and one source set a column, text under the icons; lone blocks that
  duplicate nothing and SecurityCraft's blocks left out; walls, panes and bars drawn as a 2x2 run.
- 2027-01-02: Immersive Weathering's cracked end stone brick models point at Architects Palette's texture
  (`kubejs/assets/immersive_weathering/models/block/`, no art copied; seen after a resource reload).
- 2027-01-02: end stone sheet shows the six chosen sets side by side, the 13 missing blocks marked "new, not built yet".
- 2027-01-02: stone sheets show the chosen sets (natural, polished, Smooth, small bricks) above the unchosen ones;
  andesite alloy catwalk and sheet left out. Nothing built.
- 2027-01-02: owner pinned this work as a high-priority 1.4.0 item (rows `decor-and-framed-blocks #30` to
  `#33` and `#35`).
