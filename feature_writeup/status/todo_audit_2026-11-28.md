# TODO audit 2026-11-28: open questions

Rows were checked against run results (all rows) and against code and data (Bug, Planned, Pinned and In Progress
rows, plus Testing rows with a failed test). Applied changes are logged on each row (`Audit:` entries). This file
lists what was left for the owner. Line numbers and run facts are as of 2026-11-28.

## Answered (owner, 2026-11-28)

| Item | Ruling |
|---|---|
| `baking/baked-goods #9`, `tooling/scratch-1115-follow-ups #7` | Superseded; closed |
| `food/types-and-tuning #16` | The Food Dictionary keeps the book and carrot recipe |
| Prickly Pear Juice (`food/drinks #7`, `drinks #19`) | Keep tags and families; drop the juice unless a prickly pear is present |
| Other questions answered 2026-11-28 and 2026-11-29 | Removed from the lists below; each ruling is in the row's Decisions and log |

## Coverage limits

- Many Planned and Pinned idea rows had only a name search or a read of the row text. "Left unchanged" means no
  evidence was found, not that the work was proven absent.
- Testing rows without a failed test had only their scratch tier judged; their other text was not re-checked.
- Complete rows were not re-checked.
- The recipe dump used for some checks (2026-11-19) predates the 2026-11-22 and 2026-11-23 food changes.
- A scratch run was in progress; rows waiting on it need another look.

## Found during the audit, not fixed

- `creativedelight/framework #5`, `#11` and `creativedelight/members #2`: every listed tier passed but the text
  still names open work.
- `tooling/scratch-1115-follow-ups #18` and `largecontent/mod-additions #82` describe an acid recipe removed
  2026-11-17.
- `creativebrewing/publish #24`: the 2026-11-25 chain boot still logs NCH errors that the test grep misses.
- SQ-RD-08 pass text says 5 emeralds (ruled 48); SQ-PS15-14 and `mod_sides.md` still name the Power Grid -19 jar.
- `feature_writeup/immersive_portals.md` section 0 is out of date.

## Questions, group A

- dishes/pickles-and-ferments #16: Hearth and Harvest pickled carrots (and 1.2.02 pickled potatoes) have their own art; does that satisfy the texture part?

## Questions, group B

mobs/pillagers #6: SQ-SB-04 FAIL (r1124fxr2: no evoker or illusioner at meta/pillager_tower_siege) is unaddressed; SQ-PSM-02 (r1126q2a) shows tower and camp parts resolve to meta_tower_siege, so the fault may be the row (240 s sample, weight 3 of 19). Move to Bug (spawn boxes shipped) or keep Testing and rewrite SQ-SB-04?
mobs/pillagers #4: spawn boxes already add vindicators (lone T&T and vanilla towers 15 pillager : 4 vindicator : 1 witch, sieges and large towers more); template single-mob pools are unswapped. Is the box share enough, or In Progress?
mobs/pillagers #7, #8: both ask for pillager guns (#7 option b is #8). Merge? No pillager gun code found.
mobs/pillagers #1: details repeat "spawners removed" status text; lone pillager spawn rules absent from mob_spawns.json. Rewrite details to the remaining work only?
mob-and-block-tweaks #2 vs biomes #17: the 2026-11-19 web question looks answered by the 2026-11-23 ruling (BOP webs in infested caves). Close #2 as duplicate?
farming/composting #8: the 2026-11-22 audit found no Sophisticated Backpacks compost upgrade and recommends closing. Close?
farming/crops #43: "no strawberry storage block" conflicts with data: neapolitan:strawberry_basket (and white) is craftable. Did the owner mean a sack, or not know the basket?
farming/crops #42: every crop_season lang key CropSeasonTooltip uses exists in Creative Calendar en_us.json; not reproduced. Same report as ui/wthit #14? Close or merge?
farming/wild-crops #10: duplicates tooling/scratch-1115-follow-ups #14 (Testing, same SQ-RD-26 and canopy switch). Merge, or mark #10 In Progress? Latest SQ-RD-26 verdict is HARNESS in the table while the run doc says FAIL.
farming/crops #16: SQ-VF-01 to -05 never run; details carry old status text. Move to Testing for the built village half and split the ruins / pillager system into its own row?
farming/crops #56: unchanged (no adzuki replant mixin in Creative Delight); Q4 mixin-or-keep still unconfirmed.
mobs/nests #3: nests #2 solved the license by building textures from Incubation's jar (no new art). Does "textures wait on art (#2)" still stand for #3? SQ-NEST-02 (r1126q2a) is LOOK with zero worldgen nests in 147 chunks: tune rarity?
mobs/mooblooms #3: the first-pass shares are built and shipped; only retuning is open. Move to Testing (tier T)?
mobs/spawns #5: one spawn box per structure still blocks a second (creature) box on pillager structures; SQ-MOB-N6 row renamed command, rerun open. No change proposed.
structures/rates-and-groups #11: SQ-WGE-14 (probable FAIL, r1103) belongs to the ruin waystones in structures/new #5; SQ-WGE-05b accepted at 8 of 10. Drop WGE-14 from #11, or send #11 to Bug?
structures/new #5: waystone_ruins part is unchanged since the r1103 probable FAIL (not covered by the 2026-11-28 "dry" part flag). Still wanted as is?
structures/metas #4: meta/raft_convoy (rafts in groups) predates the row; is the ask peaceful merchant boats (brief: merchant_convoy)?
structures/earthfill #20: assumed "2-block cancel depth" = [worldgen.earth_fill] waterReach. Confirm.
tooling/scratch-1115-follow-ups #16: SQ-VH-06c FAIL r1126q is the known spill; CQ-PS15-03 deferred. No change.
trees #8, #9, wild-crops #12, #13, loot-tables #1, #2, structure-contents #1, #2, structure-rates-and-groups #1, biomes #16, #17, mob-and-block-tweaks #3, wild-flowers #1, #2: empty tests (some also work and decisions) cells. Fill tiers?

## Questions, group C

gear/tuning #10: same request as potions/enchanting #9 (Fortune on shears; #10 ruled "allow" 2026-10-29, #9 still asks which harvests); merge, or keep both?
potions/enchanting #9: see gear/tuning #10; neither is implemented (crop yields explicitly ignore Fortune, no shears rule found).
gameplay/tnt-and-portal #37: duplicate of gameplay/tnt-and-portal #39 (portal may move within the same spot); close which one?
gameplay/tnt-and-portal #39: see #37.
effects #23: duplicate of effects #28; archive #23 into #28?
effects #28: see effects #23.
textures/art #3: duplicate of textures/tools #2 (swap the AI echo tool textures); keep which id?
gameplay/tnt-and-portal #38: duplicate of tooling/scratch-1115-follow-ups #2; also performance-and-server #8 shows the same glDrawElements stack with Distant Horizons. Fold into one row? The owner machine facts in plan A2 say AMD Mesa.
tooling/scratch-1115-follow-ups #2: see gameplay/tnt-and-portal #38.
gameplay/tnt-and-portal #15: stays Testing in the proposals although SQ-PG-01c (in its queue) failed; that failure is the render crash tracked in #38, and the 1115 A1 wall-exit fix has its own row (tooling/scratch-1115-follow-ups #1, CQ-PS15-01 not run). Drop SQ-PG-01c from its queue, or move to Bug / In Progress?
gameplay/tnt-and-portal #2: the 2026-10-29 ruling still contradicts itself (keep lighter immunity vs shrapnel hurts the igniter); code keeps the owner immune (ShrapnelEntity.canHitEntity). Ask the owner.
blockrunner #21: snow_real_magic.md history calls it pinned, the row is Planned; set Pinned (on per-tier numbers)? The owner scratchpad (uncommitted, idea section, not to be written up unless directed) adds "passthrough layers by height, not snow/sand".
engineering-recipes #2: owner deferred it to the Extra Delight mixing bowl ("no Create basin variant"); Pinned on largecontent/mod-additions #11, or closed?
potions/effects #17: still Pinned; every source already gives vanilla Haste and the 2026-11-21 ruling keeps both potion lines (while effects #25 removes Miner's Copper Carrot haste mixes). Is the row obsolete, and what is it pinned on?
effects #25: "Both haste lines stay" vs removing Miner's three haste mixes: confirm Miner's haste potions remain registered without a brew.
potions/potions #6: asks for a strong Saturation brew (owner, 2026-10-30) but potions/potions #8 records "Satiated brew dropped" (2026-11-21); is #6 superseded?
potions/potions #7: Climbing overlaps the Clinging ruling in #8; trim the list?
recipes/engineering #1: process.js reads as a deliberate "deepslate or blackstone only" blast furnace and Little Logistics accepts those; can the row close?
recipes/engineering #9: does "iron bucket" also mean recipes taking the empty bucket? Proposal only treats filled water as open.
gameplay/blockrunner #14: tests cell is empty; set S C P?
misc-gameplay #1: proposed Complete on verdicts, no product change was identified between the r1120nv FAIL and the later PASS; confirm no live report of campfires staying lit.
gameplay/tnt-and-portal #10: outside this group but seen: Testing with only tier S and a recorded scratch PASS (r1107tp2); #12 likewise. Candidates for Complete.
gameplay/tnt-and-portal #34: the Timeline "missing language entry" was not reproduced from code (upstream lang has app.tempad.timeline keys); needs the owner's exact text.

## Questions, group D

creative-delight-members #3: no rotten flesh change found in Miner's recipes; which recipes does the owner mean?
creativedelight/framework #9: tools/build_jars.py (publish-readiness #3) now fetches build-time donor jars; runtime donor folders (miners_upstream etc.) are still hand-filled. Narrow the row to runtime donors or close it?
creativedelight/members #50: queue still names superseded SQ-GLD-03 (use SQ-GLD-17), and food-tuning #31 tests it too; enchanted golden cake is in stack group 8, confirm that fits the "stack 16" ruling.
creativedelight/members #53: should the in-world slice reassembly (decision 2026-11-18) get its own row? No other row carries it.
creativedelight/members #45: r1103 listed SQ-RD-10b as open and it has no later verdict; still wanted?
items/storage-and-item-loss #8: is the 2026-11-02 Sophisticated Storage screen with magnet and slot upgrades dropped by the 2026-11-23 ruling? If not, keep Planned and narrow to that.
storage-and-item-loss #16: duplicates kitchen #43 (lunchbox random/loop order; that row also holds the diversity ruling); merge which way?
storage-and-item-loss #18: overlaps farming/crops #43 (sacks and crates); merge?
items/storage-and-item-loss #14: "Apple Pie versions" now ship through Raspberry Pie; confirm the Lunchbag, Copper and Iron boxes are still to be removed given the shipped four tiers (#9).
items/jars #7: close as a duplicate of jars #15 instead of moving to Bug?
items/jars #13: do Supplementaries cookie jars with mixing (baking/baked-goods #11) cover this row?
items/jars #2: candies can already be mixed in jars (jar_tags.js families); trim "all candy mixes" from the list?
blocks/framed-and-decor #6: FAIL on record (SQ-POT-04, -04v) judged environment/row fault; stay Testing until the rerun (assumed) or move to In Progress?
blocks/framed-and-decor #13: same as ui/tooltips #7 (catenary)?
ui/tooltips #7: "Canernary" is probably Catenary / Connectible Chains; confirm.
tooltips #17: is this the same idea as ui/loadingtips #2 (tips announced in chat)?
ui/wthit #14: Compat now adds pass-through lines to grass and leaf piles (surface/WthitRunSpeed); is the report still reproducible? farming/crops #42 depends on it.
ui/wthit #16: row asked to decide wording and default; the existing lines are on by default; accept as ruled?
jei/jei-ordering #6: is "where the guns go" settled by the current misc placement?
jei/jei-coverage #8: nothing since 2026-11-02; no trim investigation recorded and CQ-JT-10 never run.
interface #30: splashes.txt has "Support Free and Open Source Software!" only; the two ruled splashes are still missing (no change proposed).
ui/names #11: no code found; stays Planned.

## Questions, group E

- publish-readiness #9: touched 2026-11-28, not proposed: log shows P6 built and r1128g gate ran (PASS 20, BATCH-FAULT 7, FAIL 0 at first judge; client rows partly CRASH from a jar swap) but status is Planned -> In Progress or Testing once the publish session finishes?
- creative-common-publish #9: touched 2026-11-28: tags creativecommon-1.3.0, creativecompat-1.0.0, solraspberrypie-1.0.0 already exist at 2f752e3a5 (2026-11-26), older than the P6 build e6bb01ddc; plan_wave1_rebuild.md section 2 knows -> tags need moving before upload.
- publish-readiness #4: touched 2026-11-28: release_ledger.csv still has no 1.3.0 sha1 (not uploaded) and no Compat or Raspberry Pie rows.
- hearth-and-harvest #2: touched 2026-11-28; r1128q rerun was in progress, no change proposed; hearth_and_harvest FAIL list should be re-read after it (plan C6 adds 228, 448, 1300 which the change line already holds).
- largecontent/mod-additions #30: touched 2026-11-28; Testing, rerun of SQ-FSD-05 pending.
- mod-integration #44: touched 2026-11-28; Testing, r1128q rerun of SQ-SHB-08, -09 pending.
- mod-integration #45: touched 2026-11-28; not verified beyond the row.
- generators-and-tests #30: touched 2026-11-28; rows rewritten; r1128g client block ran CQ-CMP-21 (FAIL, target not found), CQ-CMP-26 LOOK -> still not judgeable?
- creativecompat/publish #1: confirm CQ-CCB-03 is the only open tier (S+ proposed from other Common + Compat boots, not from this row).
- creativebrewing/publish #3: very long In Progress row with 2026-11-05 blockers; not re-verified; check against plan_wave2_publish.md.
- largecontent/mod-additions #73: trim details to open items 3 to 6? Item 5 and 6 need an owner baseline.
- tooling/scratch-1115-follow-ups #17: Complete proposed; SQ-PS15-14 should be superseded by SQ-PWG-98 (still copies the -19 jar).
- performance-and-server #4: partly stale (salt_probe.js still lacks the placed rock salt block, SQ-PWG-90 still names -17); items not each verified.
- process #11: only the SQ-RFX baseline refresh is left; kubejs/exported dates 2026-11-19 or older.
