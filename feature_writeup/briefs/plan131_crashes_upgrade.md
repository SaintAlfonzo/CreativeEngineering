<!-- SPDX-License-Identifier: GPL-3.0-only -->
# plan_1.3.1 section 1.1: crashes and the 1.2.02 upgrade test (investigation brief)

Written 2026-12-01 by a `plan`-role agent (read-only; no code, build, run or row edit). Scope:
[plan_1.3.1.md](../plan_1.3.1.md) section 1.1 plus `generators-and-tests #46` (U10, section 9 "SQ-UPG Hearth").
Paths are repo-relative. Row status lives in `feature_writeup/todo/todo.csv`; this brief only holds evidence and plans.

## 1. UPG.qb (SQ-UPG-01 to -16), r1130w2 step 77, and `generators-and-tests #46`

**Evidence**

- `perf/runs/r1130w2/s77_res/results.md`: 13 rows (section 1 only, SQ-UPG-01 to -13); 11 FAIL, 2 LOOK (-03, -13).
  SQ-UPG-01: "timeout 60 s waiting for /[nsmfix] OK step manifest finished/ ... no line matches /[nsmfix] OK step dims
  finished/". Every other FAIL is a missing fixture line (lattice ages, Rustic states, `UPG08-ender-tes`, the moobloom
  egg, the yellowstone login), i.e. the boot-1 world was never built.
- Boot 1 log `perf/runs/r1130w2/s77/srv/logs/debug-1.log.gz` (loaded `creativecommon-1.1.0.jar`, the 1.2.02 set),
  2026-12-01 06:05:36, thread Worker-Main-13:
  ```
  EventBus: Exception caught during firing event: We are asking a region for a chunk out of bound | -4 -3
    at WorldGenRegion.getChunk(WorldGenRegion.java:149) ... getBlockState(WorldGenRegion.java:160)
    at hearthandharvest@1.4.1-ce-19.2-04 ...hearth.crow.CrowEvents.nearGeneratedNest(CrowEvents.java:213)
    at ...CrowEvents.onCheckSpawn(CrowEvents.java:198)
    at ForgeEventFactory.canEntitySpawn ... NaturalSpawner (chunk-generation spawn)
  [FATAL] ForgeMod: Preparing crash report ... (x3)
  ```
- Release source (commit `5d6ef9949`, "1.2.02 deployed", 2026-11-09), `CrowEvents.onCheckSpawn`: `int radius =
  CrowConfig.SPAWN_RADIUS.get(); if (radius > 0 && (SPAWN_NEAR_NESTS && nearGeneratedNest(level, pos, radius) ||
  cropsNearby(...)))`. `nearGeneratedNest` reads `level.getBlockState` over +-radius x/z, -4..8 y; on a
  `WorldGenRegion` that leaves the 3x3 chunk window. The fix (`creativedelight/members #54`, crows only from nests, no
  scan) was built 2026-11-10, after the 1.2.02 deploy; the current tree has no `nearGeneratedNest`.
- 1.2.02 release config (`git show 40ed32be:config/hearthandharvest-common.toml`): `[crow]` `spawnRadius = 8`, comment
  "Radius checked for nests and crops when a crow spawns. 0 skips the check."
- The row file already noted the same crash on 2026-11-26 (UPG.qb, r1126q I26 comment at the
  `execute in creativeengineering:yellowstone run forceload add -32 -32 32 32` step); the wider forceload did not help.
- Judge verdicts (`s77_res/verdicts/*.json`, [scratch_run_2026-12-01.md](../testing/scratch_run_2026-12-01.md) "judge
  r2-7"): PASS 2 (-03, -13), BATCH-FAULT 11; SQ-UPG-02 has a second fault: the fixture expects
  `solapplepie:netherite_lunchbox`, which the 1.2.02 jar set does not have (nsmfix MISSING, CMDFAIL).
- New since the run: `deploy/latest/` was restaged for 1.3.0 on 2026-12-01 16:28 to 16:38 (`mods/creativecommon-1.3.0.jar`;
  `verify/` now empty). Modset `tools/scratch_query/modsets/release_1202.toml` takes `source = "deploy"` (deploy/latest
  plus `verify/server.installed.sha1`), so any rerun now boots 1.3.0 jars, not 1.2.02, as "boot 1".
- The `.qb` rows were removed from the tree on 2026-12-01 (scratch queue removal); UPG.qb survives only in git
  (`git show 819129056^:feature_writeup/testing/rows/UPG.qb`). Section 2 (SQ-UPG-14 to -16, CDNS fixture) was not in
  r1130w2; its last results (r1120nv s131, r1126q2a s147) were SQ-UPG-14 FAIL on fixture CMDFAIL lines.

**Verdict**: batch fault, not product (confidence high). The 11 FAILs share one cause: the 1.2.02 Hearth jar crashes
chunk generation in the modded dimensions on boot 1, so the old world is incomplete. No upgrade defect of the new jars is
shown, but the 1.2.02 -> current upgrade has also not been proven end to end (it has failed the same way since r1126q).
Side note: the crash is a live risk only for worlds still on 1.2.02 jars; 1.3.0 removes the scan.

**Fix (`generators-and-tests #46`), recommended option first**

1. Config step, no jar change: add `@@prep toml hearthandharvest-common.toml crow spawnRadius 0` to section 1 (and to
   section 2, which also boots release_1202). Radius 0 short-circuits both scans in the release code; crows are then
   denied by `denySpawnsElsewhere` on boot 1 only, which no section-1 row needs (SQ-UPG-02's crow note is a "may").
   Boot 2 runs the pack config.
2. Patched boot-1 jar: a 1.2.02 `creativedelight-1.1.0` rebuilt with the #54 fix. More work, and boot 1 stops being the
   shipped release.
3. Drop the yellowstone / hub dimension step on boot 1: loses SQ-UPG-05 (dimension carry-over).

**Other prerequisites for a rerun**

- Freeze the 1.2.02 jar set: copy the 1.2.02 Creative jars and `server.installed.sha1` (from
  `deploy/history/1.2.02.json` and the `jar_archive` copies, for example `jar_archive/cdns_full/creativecommon-1.1.0.jar`)
  into one archive dir and point `release_1202.toml` at it (needs a `qmodset.py` source option; code work, `impl`).
- SQ-UPG-02: drop `solapplepie:netherite_lunchbox` from the fixture expectation (absent in 1.2.02), or add it with an
  `@absent` guard.
- Restore UPG.qb from git into the run's batch dir (`tools/scratch_query/batches/r<MMDD>/UPG.qb`) when the owner asks
  for the run (skill `scratch-test`).

**Tests**: SQ-UPG-01 to -13 (section 1) and SQ-UPG-14 to -16 (section 2), tier T3, scratch server only.
**Class**: test infrastructure (batch fault); no product code.
**Decisions**: D1 Hearth workaround: config `spawnRadius 0` (recommended) / patched jar / drop dimension step.
D2 After 1.3.0 ships, should boot 1 move to the 1.3.0 set (the upgrade 1.3.1 players actually make), keeping 1.2.02 as a
second modset? Recommended: yes, keep both.

## 2. `performance-and-server #8`: client SIGSEGV on a teleport into the Nether with Distant Horizons

**Evidence** (`perf/runs/r1126gp/crash_cmp41/`: `hs_err_pid1468957.log`, `.jfr`, `client_latest.log`; the only hs_err
in `perf/runs` besides the phase 10 portal set; none in the instance root)

- 2026-11-26 01:00:33, 203 s after launch; JDK 17.0.15 (Microsoft build); AMD Ryzen 5 5600H with Radeon Graphics,
  Mesa `radeonsi_dri.so`.
  ```
  SIGSEGV (0xb) ... Problematic frame: C [libc.so.6+0x1a0900]   (memcpy-class; radeonsi frames on the stack)
  J GL11C.nglDrawElements
  J BufferUploader.m_231209_        (drawWithShader / immediate upload)
  J RenderTarget.m_83971_           (blitToScreen)
  J LevelRenderer.m_109769_
  j GameRenderer.m_109093_ (render)
  ```
- Last client log lines, same second: DH "Unloading client level ... minecraft:overworld", "Shutting down
  ClientRenderState", "WorldRenderer reloaded minecraft:the_nether", then on the Render thread four DH shader loads and
  twice "Vertex Attribute (GL43+) completed. It contains 1 binding points" (DH builds new VAOs for the Nether), crash.
- Same stack as `gameplay/tnt-and-portal #38` (Immersive Portals portal render) and the archived End-entry crash
  (`pack/server #33`). The row notes the same teleport passed on a client without DH.
- Pack render mods: `DistantHorizons-3.0.2-b-1.19.2-fabric-forge.jar`, `ImmediatelyFast-Forge-1.4.0+1.19.2.jar`
  (`config/immediatelyfast.json` `fast_buffer_upload: true`), Rubidium 0.6.2c, Rubidium Extra.
- Unrelated DH entries in `crash-reports/` (2026-11-06, -09, -18, -20): `NoClassDefFoundError: DhApiWorldUnloadEvent`
  in `SharedApi.setDhWorld` on disconnect (DH's own class missing at runtime; typical of a jar swapped under a running
  client). Not this crash; worth its own row if it recurs.

**Hypothesis** (medium confidence): vanilla caches the bound vertex array / index buffer (`BufferUploader` last-buffer
state). DH binds its own GL43 VAOs while rebuilding for the new dimension and does not restore the binding, so the next
vanilla immediate draw (the final screen blit) runs `glDrawElements` with a VAO that has no element buffer; Mesa treats
the index offset as a client pointer and the copy faults in libc. ImmediatelyFast's `fast_buffer_upload` (its own
persistent buffers and state cache) is the second suspect and is common to both this crash and #38.

**Next diagnostic** (client, owner-gated live run): repeat the r1126gp cmp41 teleport (`/execute in
minecraft:the_nether run tp`) three times each with (a) `fast_buffer_upload: false`, DH on; (b) DH 3.0.2 replaced by
the newest 1.19.2 DH build; (c) baseline. One change per launch (same rule as CQ-PS15-02). If (a) passes, it likely also
settles #38.

**Fix options**: (1) config: `fast_buffer_upload: false` if (a) passes (cost: measure FPS with `tools/perf/rpack`);
(2) a client mixin in Creative Common calling the vanilla `BufferUploader.invalidate()` (Mojmap name) after DH's level
load and before `RenderTarget.blitToScreen`, behavior-neutral; (3) DH update. **Tests**: C tier (client teleport row
from r1126gp cmp41), plus SQ-PG-01c if the fix is the ImmediatelyFast toggle. **Class**: compat / render-mod conflict.
**Decisions**: D3 run the bisect in 1.3.1 (recommended), or pin like #38 until seen in play.

## 3. `tooling/scratch-1115-follow-ups #2` and `gameplay/tnt-and-portal #38` (AMD portal SIGSEGV)

Pinned by the owner 2026-11-29 "until observed in game again"; the CQ-PS15-02 bisect (one change per launch:
ImmediatelyFast `fast_buffer_upload`, Rubidium, DH) waits for that. Plan decision **CP-2** (plan_1.3.1 section 9): keep
pinned or drop. Only link to item 2: the same `nglDrawElements` stack, so a passing item-2 bisect is evidence for
unpinning; it does not change the pin by itself.

## 4. `cooking/kitchen #35`: knife disappears on pickup from a cutting board

**Evidence**: Farmer's Delight is repacked inside Creative Delight (`repackedFarmers-1.19.2-1.2.4-ce-19.2-04.jar` in
`creativedelight-1.1.0.jar`); no source in tree, read with `javap`. `CuttingBoardBlock.use` (`m_6227_`), empty main
hand on a full board, bytecode 245 to 304:
```
if (!player.isCreative()) {
    if (!player.getInventory().add(board.removeItem()))
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), board.removeItem());
} else {
    board.removeItem();      // creative: the stored item is discarded
}
```
Placing (bytecode 133 to 152): `player.getAbilities().instabuild ? heldStack.copy() : heldStack` -> in creative the board
gets a copy and the hand keeps the knife. Pack code touching boards does not alter `use`:
`CuttingBoardRendererOffsetMixin` (render offset), `CounterToppers` (model offset on a Cooking for Blockheads counter),
`FDBackportEvents` (pie placement defers to the board), the stone boards (`FDBackportRegistry`, same FD class). No
KubeJS server script touches `cutting_board`.

**Cause** (high confidence for creative mode): upstream Farmer's Delight design. In creative the board item is
deleted on pickup; it only looks like loss when the board's item is not also in the inventory (placed in survival,
by another player, or the hand stack moved since). In survival nothing is lost: a full inventory drops the knife at the
block's corner (integer coordinates, not the center), where it can land out of sight behind a counter (low confidence
as the reported case).

**Reproduction**: creative, iron knife on a cutting board, switch to survival and back or place it with a second
player, then empty-hand pick up in creative -> knife gone, inventory unchanged. Survival control: same with a full
inventory -> item entity at the board's corner.

**Fix options**: (1) Creative Delight mixin on `CuttingBoardBlock.use`: in creative, give the stack when the inventory
does not already hold an equal one (vanilla creative pick-up semantics); survival unchanged. (2) Close as upstream
behavior with a note. (3) Also drop the survival overflow at the block center. **Tests**: P tier: a new kitchen test
(prefix from test_prefix_index.md) for creative and full-inventory pickup; UI note in `testing/user_checks.md`.
**Class**: Creative Delight Java (compat mixin). **Decisions**: D4 confirm R2 reading (creative mode); then fix (1)
(recommended) or close (2).

## 5. Ordered next steps

1. Owner decisions D1 to D4.
2. `generators-and-tests #46`: config `spawnRadius 0` prep line, frozen 1.2.02 jar set and modset source, SQ-UPG-02
   fixture fix (impl session; scratch rows only when a run is asked for).
3. Rerun SQ-UPG sections 1 and 2 on the next owner-requested scratch run.
4. `performance-and-server #8` bisect (a)/(b)/(c) on a client when the owner allows a live run.
5. `cooking/kitchen #35` mixin (fix 1) after D4; P-tier test.
6. #38 / scratch-1115 #2 stay pinned (CP-2) unless item 4 points at ImmediatelyFast.
