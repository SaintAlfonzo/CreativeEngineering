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

D100 to D108, D110 to D114, D128 to D131 and D142 to D149 are rulings R103 to R106 (owner, 2026-12-17; D109 was never used).

D115 to D127, D132 to D141 and D150 to D160 except D155 are rulings R107 to R109 (owner, 2026-12-17).

D155 is ruling R110 in the plan (owner, 2026-12-17).

D165 is ruling R111 in the plan (owner, 2026-12-27).

No question is open. The file stays for reuse by testing and fixes.

## Agent defaults of the unattended run r1218 (agent default, 2026-12-18)

Taken to keep going; each stands unless the owner says otherwise.

- **D163, `mod-integration #244`** (agent default, 2026-12-18): "loot" is read as the blocks' own drop, since no chest table
  holds them: a broken Red, Green or Blue Container drops an Item Vault (the block its stonecutting recipe was made from) in
  place of itself, and its items spill as before. Reason: nothing placed is lost, and the removed item does not come back.
  Alternative: no drop at all, or the container itself.
- **D164, `mod-integration #245`** (agent default, 2026-12-18): what the remaining blocks cannot take goes into the turned
  block itself, which has the same room, so nothing drops; a vault of one block keeps its items in itself.
- **D161, `mob-and-block-tweaks #20`** (agent default, 2026-12-18): the dimmed armor copy in an empty clothes slot is drawn
  as the recipe book draws its ghost items (the item with a light wash over it); hovering that slot shows the clothes row
  tooltip, which now adds "An empty slot uses the armor worn there, shown faded", not the armor's own tooltip.
  Alternative: a darker wash, or the armor tooltip.
- **D162, `mob-and-block-tweaks #20`** (agent default, 2026-12-18): dressing for the weather compares a new piece with what
  counts now, the armor stand-in included: in the heat a villager takes a warming clothing piece off when the armor under
  it fits the weather better, and in the cold it puts clothing on only when it beats the armor already counted. Reason:
  R109 makes the armor count, so the dressing follows what counts. Alternative: dressing ignores armor (the old D156 rule).

Answer:
