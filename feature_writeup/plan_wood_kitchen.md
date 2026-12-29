# Wood kitchen blocks plan (2026-12-28)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_wood_kitchen.md --open`. Open decisions:
[plan_wood_kitchen_decisions.md](plan_wood_kitchen_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "drop living wood from all wood integration work and mark a note in magic to turn it to a form of green plank, pin all wood intregration with living wood until then" | Livingwood is out of this and all wood integration; a magic row turns it into a green plank form first | 2026-12-28 | chat |
| R2 | "blossom wood should be lightened, it is too close to cherry" | Blossom is lightened | 2026-12-28 | chat |
| R3 | "build out the texture tools to allow the cutting board and tray texture creations, and extend this work to spice racks fruit baskets etc" | The texture tools make these textures | 2026-12-28 | chat |
| R4 | "drop all rubberwood integration work and pin it until creative engineering" | Rubberwood pinned; then keep, recolor or drop | 2026-12-28 | chat |
| R5 | "treated wood, driftwood, dreamwood, bamboo, cherry, and the quark woods should all have these kitchen blocks integrated" | Those woods get the kitchen blocks | 2026-12-28 | chat |
| R6 | "rebuild all the textures to match and build cherry at runtime" | All these textures are rebuilt the same way; cherry's are built on the client | 2026-12-28 | chat |
| R7 | "log outside texture remains the same, stripped texture and log end need to be adjusted to matchc the targeted planks" | Blossom bark unchanged; planks, stripped log and both log ends follow the picked planks color | 2026-12-28 | AskUserQuestion |
| R8 | "All wood parts" | Blossom door, trapdoor, ladder, bookshelf, sign and boat follow too (leaves and saplings stay), built on the client | 2026-12-28 | AskUserQuestion |
| R9 | "seven now, pin half cabinets and other blocks for compat in building plan" | Board, tray, spice rack, tool rack, fruit basket, basin, composter; the rest pinned to the building update | 2026-12-28 | AskUserQuestion |
| R10 | "remove, potentially inetgrate when that wood work is done" | The Livingwood and Rubberwood racks and baskets are removed (placed and stored ones become oak); may return with that wood's work | 2026-12-28 | AskUserQuestion |
| R11 | twisted was not listed | Twisted stays in (agent default, unconfirmed: B93 already includes it) | 2026-12-28 | plan_1.4.0_build.md B93 |
| R12 | "board a plain, tray a plain are used for the the picks" | Boards and trays use method A, a plain palette swap (`texturetools/specs/wood_kit_kitchen.json`) | 2026-12-28 | chat |
| R13 | "treated wood (non vertical) should be used for that palette" | Treated wood kitchen textures take the horizontal planks palette | 2026-12-28 | chat |
| R14 | "use d3 for the base blossom for now" | Blossom base (provisional): cell D3 of the Ancient blend grid (45% Ancient, richer) | 2026-12-28 | chat |
| R15 | "keep the blossom adjusted version, not every compat" | Cherry ladder and bookshelf are ours (from Blossom's); Every Compat's two ids are not used; they are cut in Build list step 7 | 2026-12-28 | chat |
| R16 | "use p3 pale 3 but mark another review woth this render" | Blossom is P3 pale 3, to be reviewed again | 2026-12-28 | chat |
| R17 | "use w1 for ancient" | Ancient is recolored to W1 pure white (bark kept), built on the client | 2026-12-28 | chat |
| R18 | "these choices look good" | Blossom P3 pale 3 and Ancient W1 confirmed; the second review is done | 2026-12-28 | chat |
| R19 | "no vertical treated wood block types, any treated wood plank should count for the treated wood family" | One treated wood family; recipes take `#forge:treated_wood`; the vertical treated spice rack, tool rack and fruit basket are removed (placed ones become treated wood: agent default, unconfirmed) | 2026-12-28 | chat |
| R20 | "use the treated wood for the basin and tray" | Treated tray and basin are made from treated planks; the basin uses the planks texture (horizontal, R13) | 2026-12-28 | chat |
| R21 | "all ingredient basins should use plansk instead of stripped log" | Every Ingredients Basin, the 9 vanilla ones included, takes its wood's planks texture; recipes unchanged | 2026-12-28 | chat |
| R22 | "blossom color should be changed to p3 pale 1" | Blossom is P3 pale 1 (replaces R16 and R18 for Blossom); twisted stays in (R11) and placed vertical treated racks become treated wood (R19), both confirmed | 2026-12-28 | AskUserQuestion |

## Where things stand (checked 2026-12-28)

| Block | Woods built today | Art today |
|---|---|---|
| Cutting board | 9 vanilla | one-off script `members/farmers/tools/wood_cutting_boards.py` |
| Tray | 9 vanilla | one-off script, not saved ([barbeques_delight.md](barbeques_delight.md) 3.11) |
| Ingredients Basin | 9 vanilla, ancient, azalea, blossom, twisted, cherry | stripped log texture on the model |
| Spice rack, tool rack, fruit basket | `RackWoods.WOODS` (21, with livingwood and rubberwood) | built on the client (`compat/art/`) |
| Composter | 9 vanilla, ancient, azalea, blossom, twisted, cherry | shipped PNGs, cherry on the client |

Current boards and trays: [current.png](renders/wood_boards_trays/current.png);
[missing.png](renders/wood_boards_trays/missing.png).

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `texture-tooling #14` | agent | board and tray 2026-12-28; other blocks no | unit test only | none |
| 2 | `wood-recipes #7` | agent | no | not run | none |
| 3 | `wood-recipes #8`, `#4`, `#10` | agent | no | not run | none |
| - | `magic-recipes #1`, `wood-recipes #6` | owner | no | not run | pinned |

## Build list (queued for 1.4.0, owner 2026-12-28)

Run as step 7b of [plan_1.4.0_build.md](plan_1.4.0_build.md). Approved look:
[kitchen blocks](renders/wood_boards_trays/kitchen_iso.png), [families](renders/wood_boards_trays/families_iso.png),
[treated wood](renders/wood_boards_trays/treated_iso.png) (renders are local, not committed).

1. Look-check first: render Quark's Blossom and Ancient chests (all variants, Lootr ones too), placed signs and boats in
   the new colors and show the owner.
2. Recolor at runtime (client): the Blossom and Ancient sets, cherry's kitchen textures, the cherry ladder and bookshelf.
3. Kit: add spice rack, tool rack, basket, basin and composter; rebuild the 9 existing boards and trays.
4. New blocks: board and tray in ancient, azalea, blossom, twisted, cherry, bamboo, driftwood, dreamwood, treated (18);
   basin and composter in bamboo, driftwood, dreamwood, treated (8); cherry ladder and bookshelf (2).
5. Every basin takes the planks texture. Recipes, names, loot, tags, JEI order; the spruce board and oak tray fallbacks
   must leave these woods out. Treated recipes take `#forge:treated_wood`.
6. Remove the Livingwood, Rubberwood and vertical treated spice racks, tool racks and fruit baskets (9 blocks), with
   save swaps (vertical treated -> treated: agent default, unconfirmed; the other two -> oak).
7. Cut `everycomp:q/vinery/cherry_ladder` and `cherry_bookshelf` (set their `mark` in block_state_cut_list.csv only in
   this step, with our twins registered as `gen_block_cuts.py` survivors: an earlier mark fails check `block_cuts`); check that Every Compat's other Blossom and Ancient
   blocks pick up the new colors.
8. `sources.csv` rows, tests, user checks, writeup, changelog bullet.

## Color rules (as previewed)

Lab conversions, `mix` and `hsv_shift_color` are the ones in `texturetools/core/`. A color rule applies to wood pixels
only; kept as drawn: the bark (log side), the 1 px bark ring of the log top, leaves, saplings, the sign post
(y >= 11), bookshelf books (x 1..14, y 2..6 and 9..14, HSV value > 0.45).

- **Blossom wood pixel:** HSV hue <= 18 or >= 340 degrees, saturation > 0.3, value between 0.08 and 0.62.
- **Blossom P3 pale 1**, per pixel color `c`:
  1. Planks pairs: `a` in Quark `blossom_planks`, `b` the same pixel after a plain palette swap of those planks onto
     `ancient_planks`; `d` = `mix(a, b, 0.45, lab)` with saturation +0.12; delta = Lab(d) - Lab(a), mean per color `a`.
  2. D3(c) = Lab(c) + the delta interpolated by c's Lab L (clamped at the ends).
  3. P3(c) = D3(c) with hue -24 degrees, then D3(c)'s Lab L put back.
  4. Result: Lab L + 7 (clamped to 0..100), a and b times 0.86.
- **Ancient W1:** wood pixel = HSV saturation < 0.25; Lab L + 1, a and b times 0.1.
- **Cherry ladder and bookshelf:** Quark's original Blossom ones, wood pixels plain-swapped onto Vinery's
  `dark_cherry_planks`.
- **Kitchen textures** (each from the wood's planks after the rules above): board = plain swap of Farmer's Delight
  `cutting_board`; tray = of `crate_bottom`; spice rack and tool rack = of Cooking for Blockheads' art (tool rack hooks
  (1,3) (2,3) (0,4) (1,4) (2,4) (3,4) kept); composter = of vanilla's three faces; basin and basket = the planks.

## Running changes

- 2026-12-28: plan made; current state rendered; rulings R1 to R6 recorded.
- 2026-12-28: wood kit built (`texturetools/core/woodkit.py`, `cli/wood_kit.py`, board and tray only); two methods rendered (D5); Blossom grids rendered (D4). No game textures or blocks changed yet.
- 2026-12-28: owner picked method A and a provisional Blossom base; [pinker versions on the whole set](renders/wood_boards_trays/blossom_pink_set.png) rendered (D4).
- 2026-12-28: owner approved the renders and queued the build for 1.4.0; nothing built in game yet.
- 2026-12-28: R22, Blossom moves to P3 pale 1; the approved kitchen renders still show pale 3.
