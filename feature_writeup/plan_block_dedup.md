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

## Order

| Step | Work | Who | State |
|---|---|---|---|
| 1 Evaluate | Sheets: [walls](renders/block_cut/walls/), [duplicates](audits/2027-01-02/dupes.md), [calcite](renders/block_cut/stone/calcite.png), [dripstone](renders/block_cut/stone/dripstone.png), [tuff](renders/block_cut/stone/tuff.png), [end stone](renders/block_cut/stone/end_stone.png) (`tools/render_stone_grid.py`, list [blocks.csv](renders/block_cut/stone/blocks.csv)) | agent, owner marks | sheets made 2027-01-02; marks open |
| 2 Textures and names | Very Mossy Bricks texture on the vanilla brick, names | agent | done 2027-01-02 (needs a restart to see) |
| 3 Cuts | Unregister the marked ids of Quark, Twigs, Architects Palette, Design n' Decor and Redeco with a swap for each to the kept block (`tools/gen_block_cuts.py`, registration mixins) | agent, one code writer | not started: after step 1, so each jar is built once |
| 4 Moss stages | Vanilla -> Mossy -> Very Mossy in Immersive Weathering's moss spread, including recipes and shears | agent | not started |
| 5 Test | Server: ids gone, old blocks in a save become the kept ones, growth stages. Client: names, textures, JEI | runner | not started |

## Render faults in the sheets (noted by the owner, 2027-01-02; not to be fixed now)

- Crushing wheels and millstones (the grindstones) do not render right.
- SecurityCraft's reinforced blocks have the wrong tint (they come out green).

## Running changes

- 2027-01-02: plan made. Very Mossy Bricks texture and names in `kubejs/assets`. Nothing cut yet.
