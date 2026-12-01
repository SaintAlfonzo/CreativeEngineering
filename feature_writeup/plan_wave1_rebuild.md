# Plan: wave 1 rebuild and upload (Creative Common 1.3.0, Creative Compat 1.0.0, Raspberry Pie 1.0.0)

<!-- SPDX-License-Identifier: GPL-3.0-only -->

Owner request (chat 2026-11-28): a next steps plan for publishing the three mods, with the changes ruled that day.
Replaces phase W-P8 of [plan_wave1_publish.md](plan_wave1_publish.md): the `ca3a3fa7b` jars are not the upload set any
more. Inputs: [page audit](project_pages/page_audit_2026-11-26.md), scratch run r1126q
([scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md)) and its fix plan
[plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md), the owner screenshot review of 2026-11-28.

## 0. Intake

<!-- generated:status_index begin open_work sha1=15771801b87a -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 13 open TODO rows (Planned 2, In Progress 1, Testing 10), 1 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `creative-common-publish #9` | Planned |  | P8 release: tag creativecommon-1.3.0, upload Common first, then the dependents |
| `generators-and-tests #30` | Planned | CQ-MELT-02 CQ-CMP-21 CQ-CMP-26 CQ-RPS-14 CQ-RPS-15 | Row fixes from the owner screenshot review: CQ-MELT-02 capture shows no tooltip; CQ-CMP-21 belt and elytra not judgeable; CQ-RPS-15 food dict shots inconclusive |
| `publish-readiness #4` | In Progress |  | Release ledger (version, tag, sha1, date, site); Common 1.2.0 recorded as published |
| `creative-common-publish #24` | Testing | CQ-CC13-05 | Potion names missing from the Common jar |
| `creative-common-publish #25` | Testing |  | Project page corrections from the 2026-11-26 audit |
| `creative-compat-publish #26` | Testing | CQ-CMP-41 SQ-CMP-40 | Remove the one-color Nether fog from Creative Compat: [nether_fog] setting, NetherFogColour, pack config line and project page line; every Nether biome keeps its own fog color, through portals too |
| `creative-compat-publish #27` | Testing | SQ-CMP-43 SQ-CMP-44 SQ-CMP-45 | Standalone features that depend on pack scripts |
| `creative-compat-publish #28` | Testing |  | Project page corrections from the 2026-11-26 audit |
| `creative-compat-publish #29` | Testing | S | Salt sources that do not random tick (The Salt's Salt Dust Block, the Hearth and Harvest salt licks) never melted packed ice beside them, and the Salt Dust Block never dissolved in water: added to [melting] extraRandomTickBlocks |
| `publish-readiness #9` | Testing | CQ-CMP-21 CQ-CMP-26 CQ-RPS-15 | Wave 1 rebuild: release jars from a clean commit and the targeted gate on them (plan sections 3 and 4) |
| `raspberry-pie-publish #36` | Testing |  | Project page corrections and Carrot hearts decision from the 2026-11-26 audit |
| `raspberry-pie-publish #37` | Testing | CQ-RPS-14 | Drop confirm panel counts the lowered Adjustment entry and shows its icon, marked as lowered (it said 0 foods age out) |
| `raspberry-pie-publish #38` | Testing | SQ-RPS-16 | Raspberry Pie jar turns Carrot Edition hearts and milestones off by default |
<!-- generated:status_index end open_work -->

| # | Item (owner's words) | Class | Found |
|---|---|---|---|
| I1 | "sneak click on trashcans works" | clear | CQ-CMP-37 confirmed; no work |
| I2 | "define the purpose of the nether fog when added (through portals?, should be recolored to own biomes fog)" | premise | Recorded as one fog color for the whole Nether (owner request 2026-11-07, perf.md 19.3); no reason recorded. Portal fog is separate (`portals/PortalFog.java`) and already uses the viewed dimension's color |
| I3 | "drop3_confirm doesnt show any foods aging out on # or icons" | premise | After `/solrp diversity set` the drop lowers the Adjustment entry; `SlotActions` `Sim.preview` lists only removed foods |
| I4 | "after_drop3, change1_confirm, death_1/2, three slots, all look good" | clear | No work |
| I5 | "tweleve_p1-3 all have 17 meals shown, changed_p1-3 are identical" | premise | 17 is what the row eats (stale shot names); the page flip never happens, so the Diet Log history is unverified |
| I6 | Audit: Compat features that need pack scripts | open | Both tags are filled only by `kubejs/server_scripts/tags/blocktags.js`; Cozy changes apply standalone |
| I7 | Audit: Carrot Edition hearts standalone | open | Only the pack turns them off (`defaultconfigs/solcarrot-server.toml`) |
| I8 | Nightstand hopper test (SQ-NS-01) | premise | `compat/NightstandStorage.java` gives nightstands an item handler on purpose |

## 1. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| N1 | I2 | open | Remove the one-color Nether fog from Compat; portal fog distance stays | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N2 | I3 | open | The confirm panel counts and shows the lowered Adjustment entry, marked as lowered | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N3 | I6 | open | Fix in the jar: Compat fills both tags itself; the Cozy guide rewrite and trade removal stop applying standalone | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N4 | I7 | open | The Raspberry Pie jar turns Carrot's hearts off by default | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N5 | I8: "nightstand hopper behavior is disables, mark as intentional" | premise | Block hoppers and pipes: nightstand storage is player access only, and that is intended | 2026-11-28 | chat and AskUserQuestion 2026-11-28 |
| N6 | Test gate | open | Targeted gate, about 3 to 4 hours | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N7 | `#27` Cozy gate | open | The Cozy guide rewrite and trade removal apply only when Creative Delight is loaded (as built) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N8 | `#37` lowered mark | open | "-" in the stack-count corner plus the "Lowered" tooltip line (as built) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N9 | `#27` tiers without BlockRunner | open | Compat fills the tier tags with or without BlockRunner | 2026-11-28 | AskUserQuestion 2026-11-28 |
| N10 | `#38` Carrot milestones | open | One unreachable milestone (100000), as the pack config | 2026-11-28 | AskUserQuestion 2026-11-28 |

Agent defaults (unconfirmed):

- D1: versions stay 1.3.0, 1.0.0, 1.0.0 (none of them is uploaded).
- D2: SQ-TER-07 gates the upload only if it shows a fault on a Common-only install; the missing structure datapacks are
  pack files.
- D3: not in these releases: `raspberry-pie-publish #34` (ladder redesign), `items/item-physics #7`, the Distant
  Horizons Nether teleport crash.

## 2. State at writing (2026-11-28)

- The r1126q fix session has committed its phases A to E. Common and Compat in `mods/` are now builds from a dirty tree
  (`5f2cecc32`, 19:59 and 20:04); Raspberry Pie is still `ca3a3fa7b`.
- Already built there and waiting for a test: spelling (`conventions #41`), Rustic coffees (`item-physics #11`),
  structure tags (`terrain-adaptation #1`). The pot finding was a false premise, no code change
  (`decor-and-framed-blocks #1`).
- The tags `creativecommon-1.3.0`, `creativecompat-1.0.0` and `solraspberrypie-1.0.0` point at `2f752e3a5`.

## 3. Phases

| Phase | Work | Rows | Needs |
|---|---|---|---|
| P1 Common | Move the 12 potion item names into the jar's lang file | `creative-common-publish #24` | `impl` slot free |
| P2 Compat | Remove the Nether fog (N1); fill the two tags in the jar and gate the Cozy changes to the pack (N3); remove the nightstand item handler (N5) | `creative-compat-publish #26`, `#27`; `decor-and-framed-blocks #3` | `impl` |
| P3 Raspberry Pie | Drop panel (N2); Carrot hearts off by default (N4) | `raspberry-pie-publish #37`, `#38` | `impl` |
| P4 Rows | Rewrite CQ-CMP-41 (fog removed, add a portal view), SQ-CMP-40, SQ-NS-01 (no transfer); fix captures of CQ-MELT-02, CQ-CMP-21, CQ-CMP-26, CQ-RPS-14, CQ-RPS-15; new rows for potion names, standalone tags and Carrot default | `generators-and-tests #30` and the phase rows | with P1 to P3 |
| P5 Pages and docs | Three project pages from the audit, as the code stands after P3; file changelogs; writeups; changelog bullets | `creative-common-publish #25`, `creative-compat-publish #28`, `raspberry-pie-publish #36` | P1 to P3 |
| P6 Release builds | Commit everything; build the three jars from a clean commit with checks on; install | `publish-readiness #9` | P1 to P5 |
| P7 Gate | Targeted run on the P6 jars (section 4), then the owner screenshot review | `publish-readiness #9` | P6; no other run |
| P8 Release | Owner steps (section 5) | `creative-common-publish #9`, `publish-readiness #4` | P7 clean |

P1 to P3 are one code session. A product fix after P6 sends that jar back to P6 and reruns its rows.

## 4. Gate rows (P7)

| Set | Rows |
|---|---|
| Boots | SQ-CC12-01 (Common only), SQ-CC12-02 (Common and Compat), SQ-RPS-01, -04, -10, -11 (Raspberry Pie isolated), full-pack boot |
| Changes since the last gate | SQ-TER-07, SQ-RDB-02, SQ-RFX-28, SQ-POT-02, SQ-NS-01, SQ-CMP-40, SQ-SRM-05, new P4 rows |
| Open verdicts | SQ-CCO-08, SQ-MELT-11, -17, -18, -20, SQ-RPI-11, -12, -13, -92 |
| Client | CQ-CC13-02, CQ-CMP-21, -26, -33, -36, -41, CQ-MELT-02, CQ-RPS-14, -15, the potion names row |

Time: about 3 to 4 hours, with row fixes and one rerun.

Pass condition: no product FAIL in these rows. A FAIL goes to the owner with a hold or ship choice.

## 5. Owner actions (P8)

1. Judge the P7 screenshots. Done 2026-11-29 (CQ-CMP-21, -26 PASS with a player check owed; CQ-RPS-15 PASS except the Already Tasted hover, `raspberry-pie-publish #39`).
2. Move the three tags to the P6 build commit (annotated, as the earlier Common tags) and push them. The agent push of
   tags was refused on 2026-11-26.
3. Upload Common, then Compat, then Raspberry Pie, each jar with a stamp equal to the tag commit. Page text:
   `project_pages/<mod>.md`; file changelogs beside it.
4. Raspberry Pie GitHub release on its tag with the source zips: `python3 tools/rp_libs.py sources DIR`.
5. Give the agent the uploaded jars' sha1 for [release_ledger.csv](release_ledger.csv).

Not blocking: the GitHub Support request (`publish-readiness #2`, pinned), the cardboard box texture.

## 6. History

- 2026-11-28: plan written; rulings N1 to N6.
- 2026-11-28: owner rulings (AskUserQuestion): this plan is the upload set, not the `ca3a3fa7b` jars; the r1126q
  rerun drive ([plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md) section 9) runs in the P7 campaign on the
  P6 jars; for P8 the agent moves the tags locally and stages jars, sha1s, file changelogs and the Raspberry Pie
  source zips, the owner pushes the tags, uploads and makes the GitHub release, the agent then writes the ledger rows.
  Execution started by one orchestrating session (phase agents one at a time).
- 2026-11-28: P6 built and installed on `e6bb01ddc` (clean stamps, checks on, `check_all --fast` 47 run, 0 failed):
  `creativecommon-1.3.0.jar` 1.3.0+e6bb01ddc.2611282058 sha1 `f3b3ad2a059211e031c716c4797b52321a21762b`,
  `creativecompat-1.0.0.jar` 1.0.0+e6bb01ddc.2611282058 sha1 `30d584af4cc59d8bd62b381e5f6efcc1f4d03fc0`,
  `solRaspberryPie-1.0.0.jar` 1.0.0+e6bb01ddc.2611282058 sha1 `735a868d88b8021aa121a37570346eed6b94f28d`;
  capture driver `creativedevtools-1.0.0.jar` rebuilt on the same commit (not a release jar).
- 2026-11-28: P7 gate found SQ-MELT-11 salt_pk a product gap: neither packed ice nor The Salt's salt block random ticked
  (probe perf/runs/r1128g/prb_saltpk_states.txt). Owner ruling: the salt block gets the random tick, not packed ice.
  Fixed by the owner's other session (`creative-compat-publish #29`, 64ea788ce, comment-date fix 1b3c60f03), which also moved the
  other five Rustic coffees to food (owner, 2026-11-28). Compat back to P6: `creativecompat-1.0.0.jar`
  1.0.0+1b3c60f03.2611282309 sha1 `54d99f4d68244fa44064c3dc7645089cafbf8824`; its tag goes on `1b3c60f03`. Common and
  Raspberry Pie stay on `e6bb01ddc` (Common's only later source change is the working changelog).
- 2026-11-29: owner ruling (chat): r1128q steps 60 to 87 (r1126q rerun rows past the last Compat gate rerun at step 59)
  go aside for a later fix; they do not gate the wave 1 upload. The drive stops after step 59 and stays resumable
  (`qrun.py drive resume r1128q`); the deferred ids are listed in testing/scratch_run_2026-11-28.md. P7 finishes with
  the CQ-CMP-21/-26 diagnostic client and the CQ-RPS-15 rerun.
- 2026-11-29 00:35: owner stop. P7 interim: 37 gate rows PASS 27, FAIL 2 (SQ-MELT-11 fixed in Compat 1b3c60f03,
  SQ-MELT-18 row fault fixed), BATCH-FAULT 5, LOOK 3 (scratch_run_2026-11-28.md 8.1, 8.2). No product FAIL open.

## 7. Handover (2026-11-29)

Release jars (in `mods/`, clean, checks on):

| Jar | Stamp | sha1 | Tag commit |
|---|---|---|---|
| `creativecommon-1.3.0.jar` | 1.3.0+e6bb01ddc.2611282058 | `f3b3ad2a059211e031c716c4797b52321a21762b` | `e6bb01ddc` |
| `creativecompat-1.0.0.jar` | 1.0.0+1b3c60f03.2611282309 | `54d99f4d68244fa44064c3dc7645089cafbf8824` | `1b3c60f03` |
| `solRaspberryPie-1.0.0.jar` | 1.0.0+e6bb01ddc.2611282058 | `735a868d88b8021aa121a37570346eed6b94f28d` | `e6bb01ddc` |

Left to finish P7 (one short run, about 1 hour; not the r1128q resume):
1. Judge the gate rows already run in r1128q steps 11 to 13: SQ-CC12-02, -03, SQ-CCO-08 (logs perf/runs/r1128q/s10
   to s12 `_res`).
2. Server rows on the Compat 1b3c60f03 jar: SQ-SLT-03, SQ-MELT-11, -17, -18, -20, SQ-RDB-02, SQ-RFX-28.
3. Client rows: CQ-CMP-21, -26 diagnostic client (reads in scratch_run_2026-11-28.md 8.2), CQ-RPS-15 with
   `--config extraWidth="x"`.
4. Done 2026-11-29: owner judged the CQ-CMP-41, CQ-CMP-33, CQ-RPS-14 shots all good (PASS).
5. Done 2026-11-29 (r1129g, scratch_run_2026-11-28.md 8.3): items 1 to 3 run; every server row PASS (row fixes only:
   SQ-CCO-08 `/reload`, SQ-MELT-20 longer wait), no product FAIL, no rebuild; CQ-CMP-21, -26 (client without NumaRevive,
   which downs instead of killing) and CQ-RPS-15 passed every check; owner shot review done 2026-11-29 (see item 1 of section 5). P8 agent part done:
   tags moved locally (not pushed), upload folder `deploy/wave1_upload/`.
A product FAIL sends that jar back to P6 (rebuild clean, new sha1, its tag moves) and goes to the owner as hold or ship.

P8 (after P7 is clean): agent moves the tags locally (annotated, as the earlier Common tags: `git tag -f -a
creativecommon-1.3.0 e6bb01ddc -m "Creative Common 1.3.0"`, `creativecompat-1.0.0 1b3c60f03`, `solraspberrypie-1.0.0
e6bb01ddc`) and stages one folder: the three jars from `mods/` (sha1 checked against the table), the file changelogs
`project_pages/creative_common_changelog_1_3_0.md`, `creative_compat_changelog_1_0_0.md`,
`raspberry_pie_changelog_1_0_0.md`, the page texts `project_pages/<mod>.md`, and the Raspberry Pie source zips
(`python3 tools/rp_libs.py sources DIR`). Owner: `git push -f origin creativecommon-1.3.0 creativecompat-1.0.0
solraspberrypie-1.0.0`, uploads in order Common, Compat, Raspberry Pie, the Raspberry Pie GitHub release on its tag
with the zips. Agent: ledger rows in release_ledger.csv with the uploaded sha1s; close `creative-common-publish #9`,
`publish-readiness #4`, `#9`.

Noted for later (none blocks the upload):
- Set aside by the owner: r1128q steps 21 to 87 (r1126q rerun rows, 127; steps 60 to 87 explicitly for a later fix);
  resume with `qrun.py drive resume r1128q` after dropping the gate rows above from it. Steps 5 to 20 ran but are
  not judged (list in the run doc 8.2).
- SQ-ROLL-11 FAIL: the golden roll is eaten at full hunger; roll_delight.md ROLL-25 and the food docs disagree
  (`food/types-and-tuning #3`, owner decision).
- Capture driver: `cdevcapture/Widgets.java` `click_widget` misses widgets on the scaled Diet Log screen (it uses
  book coordinates, the screen unscales again); rows CQ-RPS-14, -15 flip pages by scroll instead. Devtools only.
- SQ-CMP-45 is a draft: `/cdevtest` has no trade verb.
- SQ-CMP-44: 11 of 29 tier tags differ from the dump, explained; rs_connector / rs_relay and ctd_ entries lost from
  the tiers since the tag move to the jar (owner check).
- SQ-RFX-28: a dev date in a player-facing config comment (cosmetic).
- Side effect of `creative-compat-publish #29`: The Salt's Salt Dust Block now random ticks and dissolves in touching
  water (changelog bullet under Salt; SQ-SLT-03 covers it).
- Project pages: two claims left unverified (Snow! Real Magic overrides the light melting switch; cosmetic armor and
  corpse "needs two named mods"); audit items not done: JEED compound lines, extra WTHIT lines, Default column,
  optional mods split by dependency, screenshot comment placement, the audit's omitted-content sweep.
- Process: another session installed a dirty Creative Worldgen jar under the running capture client (2026-11-28
  22:52; crashed CQ-CMP-41's first try), and its uncommitted worldgen scripts ran against the older installed jar
  (`bee_nests.js#117 Cannot find function idLoaded`). Installed Creative Worldgen is still
  1.0.0+08161b8ba.dirty-a26ac2; its guard commit b9a62fc49 came later. Rebuild and install it clean before the next
  full-pack run.
- `jarstamp.py pending`: creativeCalendar, creativeLoot built on 5f2cecc32, not installed.
- `config/` holds about 15 uncommitted changes from game boots, left for the owner.

## 8. Owner review of the r1130pub shots and in-game checks (2026-11-30)

Rulings (chat and AskUserQuestion, 2026-11-30):

- CQ-CMP-36, -37: PASS.
- Corpse rows CQ-CMP-14, -15, -18, -19, -20, -21, -22, -26: screenshot checks closed; each needs an in-game check.
- Raspberry Pie rows CQ-RPI-94, CQ-RPS-05, -09, -12, -14, -15: screenshot checks closed; each needs an in-game check.
- CQ-CMP-41: Compat's forced Distant Horizons Nether fog stays, in the biome's color; no code change
  (`config/DistantHorizons.toml` has `colorMode = "USE_WORLD_FOG_COLOR"`). Portal fog tint is checked in game.
- CQ-CC13-02, -03: handled by another session (scratch_run_2026-11-30.md 2.4: -02 PASS, -03 INCONCLUSIVE).
- CQ-RPI-94, CQ-RPS-12 and CQ-CMP-41 confirmed as in-game checks where the run doc had recorded otherwise; CQ-CMP-41
  needs no rerun.
- Every in-game check below passes before upload, on the rebuilt release jars. **Superseded 2026-12-01 (owner, chat):**
  the checks below moved to [plan_wave1_update.md](plan_wave1_update.md) and gate the next update of the three jars,
  not the wave 1 upload. Release jars rebuilt on 2026-12-01 (section 9).

| Rows | In-game check | Setup |
|---|---|---|
| CQ-CMP-14, -20 | Corpse armor and held item disappear as taken; Nether corpse is a wither skeleton; the corpse wears its own cosmetic armor, not yours | Full pack; die in creative with `/kill` (NumaRevive downs a survival player) |
| CQ-CMP-15, -19 | Cosmetic armor and curios return to their own slots by click, shift-click and Transfer Items; extra items show under Additional Items | Same |
| CQ-CMP-18 | Corpse screen: armor row, curio side panel, second column past 12, slot-type tooltip on hover | Same |
| CQ-CMP-21, -22 | Player and skeleton corpses show belt, necklace and elytra until taken | Same; look from several sides |
| CQ-CMP-26 | Skeleton wings show the Customizable Elytra dye and banner; vanilla elytra shows vanilla wings | Same |
| CQ-CMP-41 | Through a Nether portal: clear near the portal, full fog by about 32 blocks, in the far biome's color | Full pack |
| CQ-RPI-94 | Fleet-Footed view shift follows Compat `[fleet_footed] fov`; the old Raspberry Pie value carries over | Full pack; the carry-over line is already checked in the log |
| CQ-RPS-05, -14 | Eating, respec, drop and death change diversity and the Last meals grid and history as the rows say | Raspberry Pie standalone defaults, not the pack config |
| CQ-RPS-09 | Effect picker offers the right effects per diversity level; Adjustment meal hover | Same |
| CQ-RPS-12 | A dedicated server's diversity table reaches the client; Liquid Diet Log order | Prepared server and client pair (server jar carries a test table) |
| CQ-RPS-15 | Food Dictionary Hardest and Easiest order the uneaten foods; Diet Log width | Standalone defaults |


## 9. Release jars rebuilt (2026-12-01)

Owner request (chat 2026-12-01): section 8 moved to [plan_wave1_update.md](plan_wave1_update.md); rebuild the jars,
update the file changelogs, tag commands to the owner. Built from the clean commit `a45e4bc73` with checks on
(`installToMods` ran `check_all --fast --changed`, no override) and installed. It carries every fix since the 2026-11-29
set: Compat melting, snow layer, web and BlockRunner tier fixes (r1130pub), Common's Splash Milk namespace alias and
plantable tooltip line, Raspberry Pie's `/solrp reset ... carrot`. These jars were not run through a scratch gate; the
r1130pub and r1130w2 runs used builds of the same sources up to `ed36f14dd` (Raspberry Pie `aa7d35f00.dirty`).

| Jar | Stamp | sha1 | Tag commit |
|---|---|---|---|
| `creativecommon-1.3.0.jar` | 1.3.0+a45e4bc73.2612010038 | `55e7883ec6750c1e67f3bec8416142f25da7314b` | `a45e4bc73` |
| `creativecompat-1.0.0.jar` | 1.0.0+a45e4bc73.2612010038 | `587798a9bd9d46a278da51fcebae11f4d51bbcb4` | `a45e4bc73` |
| `solRaspberryPie-1.0.0.jar` | 1.0.0+a45e4bc73.2612010038 | `64bfa65470239f113e3c818e3cfd95d57cca63c5` | `a45e4bc73` |

Upload folder `deploy/wave1_upload/`: the three jars, SHA1SUMS.txt, the file changelogs and page texts as committed at
`a45e4bc73`, the Raspberry Pie source zips (bundled libraries unchanged). The 2026-11-29 jars are kept in
`deploy/wave1_upload/previous_2026-11-29/`. File changelogs updated: Common (plantable tooltip line, profiling events),
Raspberry Pie (`reset` with `carrot`); Compat unchanged (first release, the later fixes are inside its summary lines).

Owner steps: move and push the tags (commands in the hand-over), upload Common, Compat, Raspberry Pie, the Raspberry
Pie GitHub release with the source zips, then the sha1s to the agent for release_ledger.csv.
