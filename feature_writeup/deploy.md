# Deploy pipeline: update payloads, deployment snapshots, kubejs classes

BUILT 2026-09-30; offline checks passed (section 6). Every deploy is a bullet in [section 8](#8-history) and an
entry in [deploy/DEPLOY_LOG.md](../deploy/DEPLOY_LOG.md). The deployed version per side and the last marks are in
[deploy/DEPLOYED.json](../deploy/DEPLOYED.json) (written by `build_deploy.py`).

Payloads are copied to a machine by hand. How players' own installs are to get updates (CurseForge) is in
[Player updates](#player-updates-curseforge).

## 0. At a glance

| Part | Status | Open |
|---|---|---|
| Deployment snapshot (`--snapshot`, `deploy/DEPLOYED.json`) | BUILT; the deployed versions are the generated block at the top | [tools/build_deploy.py](../tools/build_deploy.py), [deploy/DEPLOYED.json](../deploy/DEPLOYED.json) |
| `update` / `install` payload modes | BUILT; scratch-tested (DP-01..DP-04 offline) | `select_payload`, `render_readme` |
| `verify.sh` / `verify.ps1` | BUILT; sh tested, ps1 not run (no PowerShell here). 2026-10-22: `--installed` / `-Installed` checks against the new version (`verify/<target>.installed.*`, both modes); ps1 usage line no longer has a tab for `\t` | `VERIFY_SH`, `VERIFY_PS1` |
| `apply.sh` / `apply.ps1`: verify (update; stops on DRIFT unless `--force`), removals, copy each folder to its place per target (`CATEGORIES`), `world_serverconfig/` into the server's `level-name` world or the client's `--world` saves, keeps `MEMORY`/`JAVAPATH` (`.bat`: `maxmemory`/`javapath`), verify `--installed`. Install mode moves old jars to `mods_before_<version>/` | BUILT 2026-10-22; sh scratch-tested (synthetic payload: update server + client, rerun refused as DRIFT, install mode, unsafe removal path skipped), ps1 not run | `APPLY_SH`, `APPLY_PS1`, `write_scripts` |
| kubejs file classes (`KUBEJS_CLASSES`) | BUILT; every kubejs file classified (2026-10-11: 9 new worldgen files, 6 runtime + 3 dev; 2026-10-14: block swap tables, 2 runtime + 1 dev) | `KUBEJS_CLASSES` |
| Mod sides (`mod_sides.md`): a jar with no row stops the build; a row whose side changed is listed under "Mods whose side changed" and the jar moves between `mods/` and `client_mods/` | BUILT; 2026-10-11: 4 rows added (Breedable Killer Rabbit server, Cool Rain both, MEED both, Pretty Rain client), JEED moved client -> both; 2026-10-14: 4 rows (Campsite Structures, restApi, Unlit Campfire both; rsec server), 417 rows | [mod_sides.md](../mod_sides.md) |
| Display Delight item models: preflight warns when `gen_display_delight_models.py --check` fails or the DD export is older than the jar ([wthit_lines.md](wthit_lines.md) F3) | BUILT 2026-10-20; passes | `check_display_delight_models` |
| In-tree mods (`IN_TREE_MODS`): Creative Common, exposureBackport, incubationAdditions, moreMooblooms, backportedVinery and backportedBrewin (2026-10-18; the two ports replaced by the `creativeBrewing` bundle 2026-10-31, which nests them); preflight checks `mods/` equals the build, the shipped jar is archived | BUILT; two jars with one mod id in `mods/` stop the build since 1.0.9 (4) | `IN_TREE_MODS` |
| Donor jars (`upstream` category, both sides): only the jars the ports pin in their `UpstreamJars.java` ship, from the one `upstream/` folder; the old `<name>_upstream` categories are retired, so a payload lists their files as removals. Preflight: while a port is in `mods/`, each of its donor jars must exist with the pinned sha1. A missing or wrong jar on a machine is fetched by the game itself ([Player updates](#player-updates-curseforge)) | BUILT 2026-10-18 (Vinery); one folder 2026-12-13, dry run only | `UPSTREAM_DONORS`, `upstream_jars`, `collect` |
| Raspberry Pie nested jars ([plan_rp_standalone.md](old_plans_need_execute/plan_rp_standalone.md) P1, A1): Apple Pie 2.2.0 and Carrot 1.14.0 ship inside `solRaspberryPie-<ver>.jar` (Jar-in-Jar, unmodified, LGPL-2.1, sha1-pinned in its `bundle_external_jars`), the recorded exception to the no-hosting rule ([upstream-jar-distribution-policy](agent_notes/upstream-jar-distribution-policy.md)). A loose `solapplepie` or `SoL-Carrot` jar beside it is a duplicate mod id and stops the stage; `gen_pack_manifest.py` lists them under the bundle ("nested") and leaves a loose copy out | BUILT 2026-11-21, not run | `collect` (duplicate ids), `gen_pack_manifest.py` `nested_mods` |
| `world_serverconfig/` payload folder: the full serverconfig set every build, with README steps to copy it into existing worlds (server and single-player saves) | BUILT 2026-10-21; scratch server PASSED 2026-10-22 (SQ-OM-17 scratch build, SQ-OM-18 world boot); a real release build and a single-player save in game (DP-08) | `main` (after `select_payload`), `render_readme` |
| Mod-update checklist: [Mod updates](#mod-updates-version-pinned-fixes) lists the version-pinned fixes; preflight warns when a pinned jar in `mods/` changed (`PINNED_MODS`, `check_pinned_mods`) | BUILT 2026-10-26; the check passes on the current `mods/` and warns on a changed file (offline) | `PINNED_MODS` |
| Player updates: `kubejs/pack_version.txt` and `pack_config/` in every payload, donor fetch and join handshake in our mods ([Player updates](#player-updates-curseforge)) | BUILT 2026-12-13, not run in game; CurseForge export not built | [plan_update_pipeline.md](plan_update_pipeline.md) |
| Climate samples gzipped and moved out of `exported/` | BUILT (Creative Common 1.0.3, copied to `mods/`); tuner output byte-identical | [BiomeLayoutTuner.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativeengineering/worldgen/BiomeLayoutTuner.java), [dump_climate.js](../kubejs/server_scripts/_lib/dump_climate.js) |

**Day to day:**

```
python3 tools/build_deploy.py --notes "..."          # update payload from the deployed version
# copy deploy/latest/ out, then on each machine: sh apply.sh server|client <folder> (verifies before and after)
python3 tools/build_deploy.py --snapshot             # record that deploy/latest's version is now deployed
```

**What to measure:** the `- Payload:` line of each DEPLOY_LOG entry (files and MB shipped).

## 1. Overview

Until 1.0.2 every payload was the whole pack (465 MB, 429 MB of it jars) even when four jars had changed.
Now a build diffs against the version the machines actually run, the **deployment snapshot**. You record
that snapshot by hand after copying a payload out. The payload then holds only new or changed files, in
every folder: jars, scripts, datapack files, configs and packs. Deleted files go in the removals lists.

Because a diff is only correct if the machine really is at the base version, every update payload carries
a verify script. It hashes the target's `mods/` against the base version's history before anything is
copied.

The data in `kubejs/` was cut down at the same time: nothing in `kubejs/exported/` ships any more, and
`generation_scripts/` ships only the files the game reads.

## 2. Reference

### Commands

| Command | Does |
|---|---|
| `build_deploy.py` | Builds the next patch version. Uses update mode when DEPLOYED.json has a version, otherwise install mode |
| `build_deploy.py --mode install` | Builds a full payload (new machine, or a machine where verify found drift) |
| `build_deploy.py --from 1.0.1` | Builds an update from a version other than the deployed one. Warns when that version has no snapshot |
| `build_deploy.py --dry-run` | Prints the log entry, including the `- Payload:` size, and writes nothing |
| `build_deploy.py --snapshot [VER] [--target server\|client] [--date ISO] [--notes TEXT]` | Records VER (default: `deploy/latest/VERSION.txt`) as deployed and adds a `- Deployed:` line to its log entry |

### deploy/DEPLOYED.json

```json
{
 "server": {"version": "1.0.2", "date": "2026-09-30", "snapshotSha1": "b786...", "notes": "..."},
 "client": {"version": "1.0.2", "date": "2026-09-30", "snapshotSha1": "b786..."},
 "log": [{"version": "1.0.2", "date": "2026-09-30", "targets": ["server", "client"]}]
}
```

`snapshotSha1` is the hash of `history/<version>.json` at snapshot time. An update refuses to build when
that file has changed since. An update starts from the **older** of the two marks, so one payload brings
both sides up to date.

### Payload (update mode)

```
deploy/latest/
  VERSION.txt              1.0.3 (update from 1.0.2)
  README.md                verify, then server and client steps; this version's changes; removals
  verify.sh  verify.ps1    sh verify.sh server /path/to/server  |  verify.ps1 client "C:\...\instance"
                           --installed / -Installed: the same check against this version, after applying
  verify/server.sha1 verify/client.sha1   the base version's jars per target (sha1sum format)
  verify/<target>.installed.sha1          this version's jars per target (both modes)
  apply.sh  apply.ps1      sh apply.sh server /path/to/server  |  apply.ps1 client "C:\...\instance" -World saves\<w>
  removals_server.txt removals_client.txt
  mods/ client_mods/ kubejs/ config/ defaultconfigs/ server/ resourcepacks/ shaderpacks/ upstream/ pack_config/
                           only the new and changed files; folders with nothing new are absent
  world_serverconfig/      every pack serverconfig file (defaultconfigs + configs_edited/server_config), complete
                           in both modes; README: copy into <world>/serverconfig/ of existing worlds by hand
```

`defaultconfigs/` reaches a world only when Forge finds that world's serverconfig file missing, so worlds
made before a serverconfig change keep the old values. `world_serverconfig/` is that set again, always
whole (a world can be any number of versions behind), and the README's server and client steps say to
copy it into the existing worlds that need it, listing the files changed since the from-version. It is
not a tracked category: no history entry, removals or verify (which worlds get it is decided by hand).

verify prints `MISSING`, `CHANGED` and `EXTRA` lines and exits 1 on any of them. It exits 0 with `OK`
when the machine matches. It checks `mods/` only: configs and the tuner-written kubejs files change on the
machines by design.
Jars the payload itself copies into `mods/` are left out of `verify/<target>.sha1`: a missing or
disabled jar the update restores is not drift (2026-10-27, Pretty Rain client -> both while clients had it
turned off). The `.installed` lists keep every jar.

### kubejs classes

Every kubejs file matches one rule in `KUBEJS_CLASSES` (first match wins). A file that matches none stops
the build.

| Class | Ships | Paths |
|---|---|---|
| runtime | yes | `startup_scripts/`, `server_scripts/` (incl. `loot/loot_config.json`, `loot_index.json`), `data/`, `config/`, and the allow-listed `generation_scripts/` inputs below |
| client | yes (one kubejs folder for both sides; the server ignores them) | `client_scripts/`, `assets/` |
| dev | never | `exported/`, `archive/`, `quest_working/`, `recipes/` (not a KubeJS load path), `startup_scripts/todo/`, every `*.md`, `README.txt`, `generation_scripts/recipes/`, `generation_scripts/sawmill.js`, `generation_scripts/worldgen/biome_merge_proposals.json` |

Runtime inputs in `generation_scripts/`, with their readers:

| File | Read by |
|---|---|
| `worldgen/climate/*.json.gz` | BiomeLayoutTuner |
| `worldgen/biome_baselines/*.json`, `worldgen/biome_config.json` | BiomeLayoutTuner |
| `worldgen/biome_merges.json` | `server_scripts/worldgen/biome_merges.js` |
| `worldgen/loot_container_swaps.json` | LootContainerSwaps |
| `worldgen/pool_config.json`, `worldgen/pool_tags.json` | PoolTuner |
| `worldgen/structure_config.json`, `structure_groups.json`, `structure_tags.json` | `structure_overrides.js` (+ MassPlacer for tags) |
| `food/food_types.json`, `food/can_servings.json` | `tags/foodtypetags.js`, `tags/cantags.js` |
| `food/can_types.json` | `items/cans.js` (generated per-type cans) |
| `food/mortar_catalog.json` | `cooking/mortar.js` (added 2026-10-22) |
| `food/placed_food_slices.json` | Creative Common `PlacedFoodSol` (added 2026-10-22) |
| `food/placeable.json` | `tags/placeabletags.js` |
| `stacks/stack_sizes.json` | `changes/stack_sizes.js` |
| `worldgen/wild_crops.json` | `worldgen/wild_crops.js` |
| `worldgen/mob_spawns.json` | `worldgen/mob_spawns.js` (SpawnTuning) |
| `worldgen/bee_nests.json` | `worldgen/bee_nests.js` (BeeNests) |
| `worldgen/wild_flowers.json`, `worldgen/flower_features.json` (snapshot) | `worldgen/wild_flowers.js` |
| `worldgen/meta_structures.json`, `worldgen/biome_fits.json` | `structure_overrides.js` (MetaStructure, StructureBiomeFits) |
| `worldgen/season_types.json` | Calendar `sereneseasons/seasontags.js` (SeasonTypes) |

Generator-only files stay home (dev): e.g. `biome_merge_proposals.json`, `bee_nests_baseline.json`,
`soil_compat_manifest.json`, `terrain_adaptation_scan.json`.

### config classes (functional vs full)

`--config split` (the default since 2026-12-24, plan_update_pipeline.md step 4b) puts only `EARLY_CONFIGS` into `config/`:
the ten files a mod or FML reads before Creative Common runs. Every other config reaches the player through `pack_config/`
([section](#pack_config-and-config)), so an update no longer overwrites or removes them by itself. The two older modes
stay for a hand-applied payload:
`--config functional` ships the pack's settings and leaves players' own alone; `--config full`
ships every config file. Each file under `config/` matches a rule in `CONFIG_CLASSES` (first match wins);
an unmatched file is functional.
Every shipped `config/` file is also staged in `pack_config/` ([Player updates](#player-updates-curseforge)).

| Class | Ships | Paths |
|---|---|---|
| functional | always | everything not listed below, incl. `jei/blacklist.cfg`, the three JEI sort orders (`recipe-category-sort-order.ini`, `ingredient-list-mod-sort-order.ini`, `ingredient-list-type-sort-order.ini`) and Xaero's server side (`xaero/*/common.cfg`, `xaero/*/server_profiles/`, `*_server.json`) |
| player | `--config full` only | `*-client.*` / `*_client.*` (every mod's client config), `jei/` (options, colors, per-world bookmarks), `xaero/` (minimap and world map), `waila/`, `pneumaticcraft/PneumaticArmorHUDLayout.cfg`, `presencefootsteps/`, `spyglass-improvements/`, `betterf3.toml`, `betterthirdperson-common.toml`, `detailarmorbar.json`, `enchdesc.json`, `MouseTweaks.cfg`, `notenoughanimations.json`, `panorama.json`, `rubidium-options.json`, `sodium-extra-options.json`, `sidebar_buttons.json`, `transition.json`, `trender.json` |
| player, one-off | functional mode too, up to the version in the rule's third field | `trashslot-common.toml` (through 1.0.3) |

- A player file is never a removal. When the pack stops shipping one, the changelog lists it as "no longer
  shipped (player settings, left in place)" and the machine keeps whatever the player has.
- `history/<ver>.json` records only what that version shipped, and `payload.config` records the mode.
- To push a changed default once, add the version as the rule's third field, e.g.
  `('trashslot-common.toml', 'player', '1.0.3')`.

### Player changelog step

From 1.1.01 every payload carries the players' notes for its version ([changelog.md](changelog.md) 3.5,
`check_changelog` / `freeze_changelog` in build_deploy.py).

- `kubejs/assets/creativecommon/changelog/unreleased.md` is the working list: KUBEJS_CLASSES `dev`, never
  shipped under that name. The other `*.md` files there are `client`.
- Staging `X`: when the working list has bullets, the payload gets `.../changelog/X.md` with `# X` (the
  working list's subtitle kept) and `Released <today>` on top. The tree is not touched, so restaging just
  takes the newer text. No bullets = warning. An `X.md` already in the tree = error.
- `--snapshot X`: the text that shipped (the payload copy, or the working list restamped with the history
  date when the payload is gone) becomes the tree's `X.md`, and `unreleased.md` starts over as `# Unreleased`.
  If the working list changed after staging, it is left alone and the script says to trim it by hand.
- Preflight: `tools/changelog_lint.py` errors are errors; every changelog file a deployed version shipped must
  still match the sha1 in that version's history json (edited or deleted = error).
- `CONFIG_CLASSES`: `creativecommon/changelog_seen.txt` (the read marker) is `player`; it is git-ignored too.

### New world pregen

When the final server world is created (not on updates): Chunky around spawn, then Distant Horizons `dh pregen`, with
nobody online. Set Creative Compat's `[distant_horizons] serverGeneration` to true for the pregen (the pack ships false). Steps in `deploy/RUNBOOK.md` section 7 (shipped in every payload); background and decisions in
[briefs/worldgen_locate.md](briefs/worldgen_locate.md) `locate #3`. Test LO-21.

### Mod updates (version-pinned fixes)

Some Creative Common fixes target one exact third-party jar. Before an updated jar of one of these mods goes into `mods/`,
recheck its fix here, rerun the listed tests, then update `PINNED_MODS` in build_deploy.py (prefix -> pinned file).
Preflight warns while `mods/` holds anything other than the pinned file for a prefix (`check_pinned_mods`), so an
update is flagged at staging. "Loud" = the game stops at launch with a mixin error; "silent" = it starts and the fix
just stops working (at most a log warning) or breaks later in play. The pack's mixin config sets no
`defaultRequire`, so an injector without its own `require` is silent when its target is gone.

| Mod (pinned jar) | Fix and class | On an update | Recheck | Tests |
|---|---|---|---|---|
| Create: Dreams & Desires (`Create-DnDesire-1.19.2-1.2c.Beta Mid-Dev.jar`) | Drill and saw server crash ([fixes_compat.md](fixes_compat.md) 2.3): `ExcavationDrillItemMixin` (2 redirects, `require = 2`), `DeforesterSawItemMixin` (2 redirects, `require = 1`) | Loud if the call sites move. Silent if D&D adds a new client-only call elsewhere: the dedicated server crashes in play instead | Boot the dedicated server; if upstream fixed the crash, drop both mixins | FX-05, FX-06 (dedicated server) |
| Supplementaries (`supplementaries-1.19.2-2.4.20.jar`) + Breezy (`breezy-1.19.2-1.0.8.jar`) | Wind vane with Breezy ([fixes_compat.md](fixes_compat.md) 2.11): `SupplementariesBreezyCompatMixin` (`@Overwrite` of `BreezyCompatImpl.getWindDirection`, named by string) | Silent. A Breezy update that changes `BreezyNetworking.CLIENT_CACHE` or `NewWindSavedData.getWindAtHeight` crashes the client when the first wind vane ticks. A Supplementaries update that renames the class or method leaves its own (possibly broken) code running | Check both names still exist in the new jars (`javap -p`); if Supplementaries now supports Breezy 1.0.8+, drop the mixin | FX-14 (client) |
| Create (`create-1.19.2-0.5.1.i.jar`) | Text fields in the Configs screen ([fixes_compat.md](fixes_compat.md) 2.8): `SubMenuConfigScreenMixin` (`@Inject` into `lambda$init$12`, `CAPTURE_FAILEXCEPTION`) | Silent if the lambda is renumbered (no `require`): text values show "Impl missing" again. A changed local list throws when the screen opens | `javap -c -p` on `SubMenuConfigScreen`: the lambda that builds `ConfigScreenList$LabeledEntry` must still be `lambda$init$12` with the same captured locals | FX-11 (client) |
| Easy Elytra Takeoff (`easyelytratakeoff-1.19.2-4.2.jar`) | Rocket takeoff with the dragon chestplate ([gear_tuning.md](gear_tuning.md) F11): `EasyElytraTakeoffGroundCheckMixin` (`@ModifyVariable` on local slot 8 of `ElytraEvent.onFirework`), `EasyElytraTakeoffHelperMixin` (`@Inject` at the head of `ForgeElytraEventHelper.isWearingAnElytra`) | Silent, both (no `require`). Worse for the slot mixin: if slot 8 is another boolean now, it rewrites the wrong variable | `javap -c -p` on `ElytraEvent`: slot 8 must still be `inAir`, loaded once, right after the scan loop; `isWearingAnElytra` must still exist | GR-23, GR-29 |


## 3. What the pack changes

- **Climate samples.** `/dumpclimate` writes `kubejs/generation_scripts/worldgen/climate/<ns>__<dim>.json.gz`.
  The format is compact JSON, one point per line, integer climate values (the game quantizes to x10000
  anyway), gzipped with no timestamp. All three dimensions take 217 KB, down from 3.08 MB pretty-printed.
  `WorldgenFiles.readGzipText` / `writeGzipText` are new. BiomeLayoutTuner reads the gz first and falls
  back to the old `exported/` JSON. The dump script falls back to the old writer under a pre-1.0.3 jar.
  `biome_config.json`'s `samples.file` now points at `climate/...json.gz`.
- **Sizes, full kubejs:** 1116 files, 9.93 MB (1.0.2) -> 891 files, 6.49 MB. `exported/` 3.08 MB -> 0.
  `data/` stays 1.86 MB: its 120 `.nbt` files are already gzipped (recompressing at level 9 saves 0.2%),
  and compacting its 274 JSON files would save 48 KB. In update mode it ships per changed file instead.
- **Update from 1.0.2 (as built now, without the rest of 1.0.3):** 20 files, 3.0 MB (1 jar, 15 kubejs, 4
  config), 236 removals per side, almost all of them dev-only files leaving the machines.

## 4. Limits and decisions

- **Owner rule (2026-09-30): no content test before a deploy.** Stage, copy the deploy folder out, record the
  snapshot; content is tested in the scratch queue, not as a release gate.
- **Owner rule (2026-10-04): Distant Horizons settings are player config.** `DistantHorizons.toml` shipped once in
  1.0.4 and is classed `player` in `CONFIG_CLASSES` since; it is never pushed again.

- **The samples ship rather than being dumped at runtime.** They depend on the seed, but the solver only
  needs the climate distribution, which is the same for any seed at 3000 columns. A runtime dump can't
  serve the first world creation anyway: the tuner runs at datapack load, before any level exists. The
  server's existing world doesn't use them at all, since biome tuning applies only when a world is created.
- **Per-file diff for kubejs/config too, not "copy whole".** A machine's runtime-rewritten files (tuner
  stats, Forge-rewritten tomls) are left alone unless the dev copy changed.
- **verify checks jars only.** A drifted jar breaks the game; a drifted config doesn't, and configs drift
  by design.
- **A deployed version can't be rebuilt.** Its history json is what verify and the next diff read. Fix-ups
  go in the next patch version.
- **Install mode ships every resource and shader pack.** Before, packs shipped only when new or changed,
  even in what was effectively an install.
- **Not done:** zipping the payload (the jars are already compressed, so it only saves a step); separate
  server and client payloads (one payload from the older mark is enough while both sides move together).
- **Two jars with one mod id aren't caught.** Mod changes are keyed by mod id, so a second jar for an id that is
  already shipped is neither listed as added nor stopped by preflight. 1.0.7 shipped `backportedBrewin-...-01.jar`
  beside `BrewinAndChewin-1.19-2.0.jar` this way ([plan_1.0.7.md](plans_archive/plan_1.0.7.md) 2.2). Proposed: a preflight error
  when `mods/` (or `client_mods/`) holds two jars with one mod id. Built 2026-10-19 in `collect()` (dev instance only; an installed folder is recorded as it is).
- **`rustic_upstream/` is no longer shipped** (2026-11-10, [plan_rustic_fold_in.md](old_plans_need_execute/plan_rustic_fold_in.md)). Rustic
  Delight's MIT art and data are baked into the `backportedRustic` member (from `-02`), so `build_deploy.py` dropped the
  folder from the payload, `UPSTREAM_DONORS` and the README note. A machine that still has the folder from an older
  version ignores it; players may delete it. The jar stays in the dev instance as the bake script's pinned source.
- `pool_config.json` (1.1 MB) is the largest runtime input left. It's hand-edited and rewritten by
  PoolTuner, so it stays readable.

## 5. File map

- Player updates: [DonorJars.java](../development/shared/upstream/ce/shared/DonorJars.java),
  [PackVersion.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/packversion/PackVersion.java),
  [PackConfigApply.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/config/PackConfigApply.java)
- [tools/build_deploy.py](../tools/build_deploy.py): `KUBEJS_CLASSES`, `snapshot`, `load_base`, `select_payload`, `write_scripts`, `render_readme`
- [deploy/DEPLOYED.json](../deploy/DEPLOYED.json), [deploy/DEPLOY_LOG.md](../deploy/DEPLOY_LOG.md), `deploy/history/<ver>.json`
- [WorldgenFiles.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativeengineering/worldgen/WorldgenFiles.java): gzip read/write
- [BiomeLayoutTuner.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativeengineering/worldgen/BiomeLayoutTuner.java): `readSamples`, `SAMPLE_DIR`, `LEGACY_SAMPLE_DIR`
- [dump_climate.js](../kubejs/server_scripts/_lib/dump_climate.js)
- [kubejs/generation_scripts/worldgen/climate/](../kubejs/generation_scripts/worldgen/climate/)

## 6. Offline checks (2026-09-30)

- `tools/test_pack_version.sh`: offline test of the pack version handshake's version comparison.
- `deploy/latest/` (the 1.0.2 payload) matched `history/1.0.2.json` file for file before the snapshot (1974 files, 0 mismatches).
- Headless BiomeLayoutTuner run (scratch copies, gz only vs legacy only): identical override files for all three dimensions, 0 errors, `biome_config.json` stats identical apart from `samples.file`.
- Rhino (the pack's fork): the dump writer keeps integers as integers, `writeGzipText` skips unchanged content, and probing a missing static method reads as absent.
- Scratch build (patched `OUT`/`HISTORY`/`LOG`/`DEPLOYED`): update from 1.0.2 staged, 20 files.
- A fake 1.0.2 server built from the real 1.0.2 payload: verify OK. After applying removals and copying the payload, its `mods/` (340) and `kubejs/` (891) equal `history/1.0.3.json` exactly. One corrupted jar, a missing jar and an extra jar: three lines, DRIFT, exit 1.
- Guards: `--version 1.0.2` refused; a history json edited after its snapshot refused; the base moves to 1.0.3 only after both targets are snapshotted.

## Player updates (CurseForge)

How a player who installed the pack from its CurseForge page is to receive an update. The mod side and the two payload
outputs are built and installed (2026-12-13), not run in game; the CurseForge export is not built. Order, rulings and
what is still open: [plan_update_pipeline.md](plan_update_pipeline.md), rows `releases #5` and `releases #6`
([todo.csv](todo/todo.csv)). The server is still updated by hand with a payload (R8).

### ATLauncher's update

- For an instance installed from a CurseForge project, ATLauncher asks CurseForge for the project's newest file in the
  installed file's channel. Pressing Play on an outdated instance shows "Update Available"; Yes reinstalls the pack. It
  has no command-line option to update, so the player has to accept.
- The update deletes every file the previous version shipped in `overrides/` and every pack mod, then writes the new
  ones. User-added mods, files the pack never shipped, `options.txt` and `servers.dat` stay.
- So a file a player may edit must never be in `overrides/`: it would be replaced on each update.

(Read from ATLauncher's source on 2026-12-13, not run.)

### Donor jars

The ports read art and data from unmodified third-party jars in `upstream/` at the game root, never `mods/`, pinned by
sha1. The list is the `new Jar(...)` lines of each port's `UpstreamJars.java`;
[donors.csv](../tools/donor_fetch/donors.csv) is generated from them. At game start
[DonorJars](../development/shared/upstream/ce/shared/DonorJars.java) checks each port's jars and fetches what is missing
or wrong (R5, R10):

| Kind | What happens | If it cannot be fetched |
|---|---|---|
| `DIRECT` | Downloaded, sha1 checked, moved into `upstream/`; client and dedicated server | The game stops with the path and URL. After one failed connection the other downloads are skipped for that start |
| `BROWSER` (the author blocks third-party downloads) | Any jar in the player's Downloads folder with the right sha1 is copied; otherwise the file page opens (client only, once per port) | The game stops with the list; the player puts the file in `upstream/` or leaves it in Downloads and starts again |
| `PACK` (ships with the pack) | Never fetched | The message says to reinstall or update the pack |

`-Dcreativeengineering.donorjars.nofetch=true` turns fetching off. Creative Worldgen's Farmer's Structures donor uses
the same code and only warns. [DonorFetch.java](../tools/donor_fetch/DonorFetch.java) does the same from a command
line.

### Pack version handshake

`build_deploy.py` writes the staged version into `kubejs/pack_version.txt` in every payload (never into the tree, so the
dev instance has none and never compares). On join, a server with Creative Common sends its version
([PackVersion](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/packversion/PackVersion.java),
no internet call) (R9):

- Client older: it leaves the server and shows the outdated screen ("Pack update needed": both versions, how to update,
  Close game, Back to title screen).
- Client newer: one yellow chat line; it stays connected.
- Equal, not a dotted number, or the file missing on either side: nothing.

Order for a release: publish the CurseForge pack file and wait for its approval, then update the server. A server
updated first turns away every client that cannot update yet.

### `pack_config/` and `config/`

`config/` is the player's copy. The pack's configs ship in `pack_config/`, which ATLauncher replaces on each update, and
[PackConfigApply](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/config/PackConfigApply.java)
copies them over at game start, before Forge loads client and common configs (R4, R16):

| Case | Result |
|---|---|
| File missing in `config/` | Copied (a first install gets every file) |
| Pack file changed since the one last applied | Copied over the player's file (the whole file) |
| Pack file unchanged | Left alone |
| File listed in `pack_config/_player_files.txt` (`CONFIG_CLASSES` `player`) | Copied only when missing |

- The record of applied hashes is `config/creativecommon/pack_config_applied.csv`; it is never shipped.
- The first start with `pack_config/` on an existing install has no record, so every non-player file that differs is
  replaced once, player edits included. The first public update that carries it therefore ships together with the player
  settings store below (R12).
- A mod that reads its config from its own mixin plugin may read it before the copy and see a change one start later.
  Those files (`EARLY_CONFIGS` in `build_deploy.py`: FML, FerriteCore, ModernFix, Rubidium, Sodium Extra, ImmediatelyFast,
  Packet Fixer, Debugify, Polymorph integrations, Dramatic Doors) also ship directly in `config/` (R13, R16), the only
  ones that do.
- The server gets `pack_config/` too (R13).

### Player settings kept on the server

[playersettings/](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/playersettings/) in Creative
Common (`releases #6`; R12, R14, R15). The server a player joins can keep a copy of `options.txt` (keybinds, video, sound)
and of the files on `pack_config/_player_files.txt`. The last server's address in `options.txt` is left out.

| On join | The client |
|---|---|
| No answer for this server yet, no copy there | asks "Save your settings on this server?" once (save / never) |
| Copy there, and the game folder has no answer (fresh install) or another pack version (update), and the settings differ | asks whether to restore; then "Restart the game" (close / later) |
| Otherwise, answer "save" | sends the settings again when they changed |
| Answer "never" | does nothing |

- Escape answers nothing: the question comes back on the next join.
- Restored files wait in `config/creativecommon/restore_pending/` and are put in place at the next start, after
  `pack_config/`: the running game writes `options.txt` when it closes. `options.txt` is merged by key (saved values win,
  keybinds of new mods stay).
- A file the pack replaced since (higher version in `_player_files.txt`, `releases #7`) is not restored.
- A client takes only `options.txt` and files on its own player list from a server, at most 256 files and 8 MiB.
- Server side: `<world>/creativecommon/player_settings/<uuid>.zip` with a `.properties` (time, digest), at most 1 MiB,
  one upload per player in 10 s. The host of a single-player world is skipped.
- Commands for the player: `/playersettings save`, `restore`, `forget` (deletes the copy and stops asking). Switch:
  `[player_settings] enabled` in `creativecommon-common.toml`.
- The client's answers: `config/creativecommon/player_settings.csv` (random id per server, answer, pack version).
- Offline check: `tools/test_player_settings.sh`.

### Build outputs

`build_deploy.py` stages `kubejs/pack_version.txt` (`stage_pack_version`) and `pack_config/` with `_player_files.txt`
(`stage_pack_config`) in every payload, for both sides. The CurseForge pack has to carry both, plus the resource packs
and no shader packs (R3); our own jars and forks each need a CurseForge project (step 5, not built). Tests: PLU-01 to
PLU-07 in [section 7](#7-in-game-test-suite).

## 7. In-game test suite

- [x] **DP-01 install payload:** PASSED 2026-10-11 (`--version 1.0.5 --mode install --dry-run`: 2121 files, 518 MB, every category). Was: `--mode install --dry-run` -> lists every jar, kubejs runtime/client file, config, pack (1792 files at 1.0.3).
- [x] **DP-02 update payload:** PASSED (1.0.3, 1.0.4 and 1.0.5 built as updates; 1.0.5: `update from 1.0.4`, 146 files, removals = the two old in-tree jars + `item_properties.js`, matching Changes). Was: the next real build -> `- Payload: update from 1.0.2`, only changed jars, removals match the Changes section.
- [ ] **DP-03 verify on the real server:** `sh verify.sh server <server folder>` before applying -> `OK ... matches 1.0.2 (340 jars)`.
- [ ] **DP-04 apply on the real server:** removals + copy -> server boots; `[biome-tuning]` logs `override` for 3 dimensions (samples found); no KubeJS errors.
- [ ] **DP-05 client:** `verify.sh client` (or `verify.ps1` on Windows) -> OK; apply; single-player world creation logs the biome overrides.
- [x] **DP-06 snapshot:** PASSED (1.0.3 and 1.0.4 recorded; the 1.0.5 build said `update from 1.0.4`). Was: `--snapshot` after DP-04/05 -> DEPLOYED.json at 1.0.3, `- Deployed:` line in the log, next `--dry-run` says `update from 1.0.3`.
- [ ] **DP-08 world serverconfig:** *Server half: scratch server PASSED 2026-10-22 (SQ-OM-17: a scratch build with `tools/changelog_test/scratch_deploy_build.py` holds 8 files, each equal to its source, also in an update build, both README steps name them; SQ-OM-18: mod defaults 2000 / 160 / 2000 without them, 0 / -1 / 0 read from the world's `serverconfig/` with them).* next build (`--dry-run` is not enough, it writes no folder) -> `deploy/latest/world_serverconfig/` holds every `defaultconfigs` file incl. `configs_edited/server_config` (4 at 1.0.9: brickhopper, seasonhud, sereneseasons, unlitcampfire), in an update too; README server and client steps each have the Existing worlds line naming the changed files. Copy into an existing world's `serverconfig/` -> the world boots with the pack values (e.g. sereneseasons settings in `latest.log`/in game).
- [ ] **DP-09 apply script:** on the real server, `sh apply.sh server <server folder>` -> verify `OK ... matches 1.0.9`, removals deleted, folders copied, `LaunchServer.sh` keeps its `MEMORY`/`JAVAPATH`, world `serverconfig/` refreshed, ends `OK ... is at 1.1.01`; server boots. On the Windows client, `apply.ps1 client <instance> -World saves\<world>` -> the same, ends `OK`; game starts.
- [ ] **DP-10 pinned-mod warning:** first real staging after 2026-10-26 -> no `version-pinned fixes` warning while
  `mods/` holds the pinned jars. *Offline 2026-10-26: quiet on the current `mods/`; a changed pinned name warns.*
- [ ] **DP-07 /dumpclimate:** in a world, `/dumpclimate` -> writes `generation_scripts/worldgen/climate/*.json.gz` (about 0.2 MB total), `/reload` solves with them.

Player updates (`releases #5`), on a throwaway instance or a copy, never by editing the tree's files:

- [ ] **PLU-01 direct donor download:** client, delete `upstream/endersdelight-1.1.4.jar`, start the game -> it reaches
  the title screen, the jar is back, `latest.log` has `Donor jar endersdelight-1.1.4.jar is missing or not the pinned
  file: downloading it on this client` and `downloaded and checked`.
- [ ] **PLU-02 browser donor:** client, delete `upstream/miners_delight-1.19.2-1.1.2.jar`, no copy in the Downloads
  folder, start -> the CurseForge file page opens once and the game stops with a message naming the missing path, the
  URL and the Downloads option. Download the file, leave it in Downloads (renamed is fine), start again -> the log says
  `copied from the Downloads folder`, the jar is in `upstream/`, the game starts.
- [ ] **PLU-03 pack version:** server with `1.3.1` in `kubejs/pack_version.txt`. Client with `1.3.0`, join -> it is
  disconnected onto the outdated screen with both versions; Back to title screen works; join again, Close game exits.
  Client with `1.3.2` -> joins, one yellow chat line that the server runs the older pack. Client with `1.3.1`, or without
  the file -> joins, nothing shown.
- [ ] **PLU-04 pack_config:** instance with a `pack_config/` folder (a payload's) and an empty `config/`, start -> every
  file is copied (`pack_config: N new file(s) copied`) and `config/creativecommon/pack_config_applied.csv` is written.
  Edit two files in `config/`, change one of the same two in `pack_config/`, start -> the changed one is replaced, the
  other keeps the edit. Change a file listed in `_player_files.txt` in `pack_config/` -> `config/` keeps its copy; delete
  that file from `config/`, start -> it is copied back.
- [ ] **PLU-05 settings saved:** client joins a dedicated server for the first time -> after about two seconds the
  question "Save your settings on this server?"; Save them here -> chat line "Your settings are saved on this server.",
  the world has `creativecommon/player_settings/<uuid>.zip` without a `lastServer` line in its `options.txt`. Change a
  keybind, join again -> no question, saved again. Do not save -> never asked again.
- [ ] **PLU-06 settings restored:** second game folder with the same account and other keybinds, join -> the restore
  question with the time of the copy; Restore -> "Restart the game"; Close game, start -> the keybinds and client configs
  of the first folder, `latest.log` names the restored files. The same after changing `kubejs/pack_version.txt` on both
  sides in the first folder (settings changed since the copy).
- [ ] **PLU-07 settings commands:** `/playersettings forget` -> the zip is gone, no question on the next join;
  `/playersettings restore` without a copy -> "This server has no copy of your settings."; single player -> "This server
  does not keep player settings."
- [ ] **CQ-PLU-08 settings, first start:** jump bound to J before the start; join, "Save them here" -> the server's copy
  holds jump on J.
- [ ] **CQ-PLU-09 settings, fresh install:** answers file gone and jump back on Space; join, "Restore the saved settings",
  "Later" -> the restore question, then "Restart the game".
- [ ] **CQ-PLU-10 settings, third start:** jump is on J in `options.txt`; no settings question within 10 s.
- [ ] **PLU-11:** ([s_ui.qb](../tools/scratch_query/batches/r0101/s_ui.qb)) Signed updates: the offline test signs, refuses, backs up, pushes to a local repository and builds the site. Expected: the script ends with its number of passed checks, 60 or more, and no FAIL. (TODO `releases #11`)
- [ ] **PLU-12:** ([s_ui.qb](../tools/scratch_query/batches/r0101/s_ui.qb)) Starter zip: the six files of a MultiMC pack, the same bytes at every build, no launch command. Expected: reproducible, only the six files, license notice, no launch commands. (TODO `releases #10`)

## 8. History

`--snapshot` appends its own bullet here (date, version, targets, the DEPLOY_LOG payload line, stamp count, notes)
from the DEPLOYED.json mark it writes; `--backfill-history VERSION...` adds missing ones once (1.2.00 to 1.2.02 added
2026-11-16). Other bullets (staging, tool changes) are still written by hand.

- 2026-09-30: built. Deployment snapshot + update/install modes + verify scripts; kubejs classes; climate samples gzipped into `generation_scripts/worldgen/climate/` (Creative Common 1.0.3 rebuilt and copied to `mods/`). 1.0.2 snapshotted as deployed on both sides ("last night", the 00:14 staging).
- 2026-10-02: the server never got 1.0.2, so DEPLOYED.json marks the server 1.0.1 and the client 1.0.2. Payload
  files come from the older mark, but removals and verify lists are per target (`fromByTarget`,
  `verify/<target>.version`). `deploy/RUNBOOK.md` ships in every payload. Config classes added
  (`--config functional|full`, default functional).
- 2026-10-02: `--snapshot 1.0.3 --target both --date 2026-10-02T15:55` recorded the 1.0.3 deploy (it had been copied out without a snapshot). `--version 1.0.4 --dry-run` then said `update from 1.0.3`: 26 files, 5.7 MB, removals = the two old in-tree jars + the T&T waystones patch zip. In-tree mods bumped to Creative Common 1.0.4 / exposureBackport `-02`.
- 2026-10-11: 1.0.5 restaged (`--version 1.0.5`, it was never copied out): update from 1.0.4, 146 files / 13.7 MB (mods 8,
  client_mods 1, kubejs 126, config 10, resourcepacks 1); removals 3 per side. Preflight first stopped on 4 jars with no
  mod_sides row and 9 unclassified worldgen files; rows and `KUBEJS_CLASSES` rules added (runtime: bee_nests,
  biome_fits, meta_structures, season_types, wild_flowers, flower_features; dev: bee_nests_baseline,
  soil_compat_manifest, terrain_adaptation_scan). JEED moved client -> both so its recipe types (and MEED's data) exist
  on a dedicated server. Afterwards Creative Common `mod_version` -> 1.0.6 for the next build (not built).
- 2026-10-14: **1.0.6 staged** (`--version 1.0.6`): update from 1.0.4 (both sides still run it), 1255 files / 23.2 MB
  (mods 28, client_mods 4, kubejs 1205, config 16, defaultconfigs 1, resourcepacks 1), removals 5 per side. Folds in the
  never-deployed 1.0.5 (its history json stays as an undeployed version; the changelog counts from it). Structure tuning
  ships INCOMPLETE ([plan_1.0.6.md](plans_archive/plan_1.0.6.md)). New `KUBEJS_CLASSES` rules for `meat_block_swaps.json` and
  `nether_block_swaps.json` (runtime, read by TemplateBlockSwaps) and `nether_swap_rules.json` (dev); 4 mod_sides rows;
  `pack/manifest.json` regenerated. Staging archived the shipped 1.0.6 jar over the unshipped 2026-10-11 build of the same
  version (lost nothing: its source is in the shipped jar). Next: copy out, then `--snapshot 1.0.6`.
- 2026-10-14 13:01: 1.0.6 copied out and recorded with `--snapshot 1.0.6` (both sides).
- 2026-10-18: `vinery_upstream` category (both sides, sha1 checked against the port's `UpstreamJars` pins),
  backportedVinery and backportedBrewin in `IN_TREE_MODS`. 1.0.7 staged at 18:20 (from `dc669e2`), went onto the
  server, which crashed on the Vinery port; restaged at 19:29 with the hotfix under the same jar name (allowed: not
  yet snapshotted), deployed and recorded 19:43 (both sides). An 18:36 build had auto-bumped to 1.0.8 and left a log
  section with no history json.
- 2026-10-19: 1.0.8 STAGED 01:16, update from 1.0.7: 38 files, 5.4 MB; the stray 1.0.8 section was replaced.
  `pack/manifest.json` regenerated first. Found while writing [plan_1.0.7.md](plans_archive/plan_1.0.7.md): 1.0.7 shipped two
  Brewin' jars with one mod id unnoticed (4, not fixed). Next: copy out, then `--snapshot 1.0.8`.
- 2026-10-19: preflight error for two jars with one mod id in `mods/` ([plan_1.0.9.md](plans_archive/plan_1.0.9.md)).
- 2026-10-19: 1.0.8 restaged 10:06 (replaces the 01:16 staging, whose Creative Common jar could not boot a dedicated server),
  copied out and recorded 10:20 (both sides). 1.0.9 staged and deployed 15:54 (update from 1.0.8, 35 files, 5.5 MB;
  both sides), with the warning that `pack/manifest.json` is out of date with `mods/` (TODO `pack/release #1`).
- 2026-10-20: preflight warning `check_display_delight_models`: runs `tools/gen_display_delight_models.py --check` and
  warns when DD item models are missing or stale, or the `/dumpitemsbymod displaydelight` export is older than the DD
  jar ([wthit_lines.md](wthit_lines.md) F3). Passes on the current tree.
- 2026-10-21: player changelog step (staging stamp, `--snapshot` freeze, frozen deployed changelogs, lint in
  preflight), see "Player changelog step" above. Checked with `tools/test_changelog.sh` (scratch-folder deploy test)
  and `--version 1.1.01 --dry-run` (payload lists `changelog/1.1.01.md`, not `unreleased.md`).
- 2026-10-22 (second bulk run, SQ-OM-17): the release preflight refused to build because `mortar_catalog.json` and
  `placed_food_slices.json` had no `KUBEJS_CLASSES` rule; both are runtime now. New
  `tools/changelog_test/scratch_deploy_build.py` runs the release build into a scratch folder. DP-08 server half
  passed (SQ-OM-17, SQ-OM-18).
- 2026-10-22: `apply.sh` / `apply.ps1` added to every payload, and `verify --installed` (`write_verify` -> `write_scripts`;
  the four templates now use `@name@` tokens instead of `str.format`). The staged 1.1.01 payload got the new scripts,
  `verify/*.installed.*` and README from its history json without a rebuild (payload files unchanged).
- 2026-10-23: 1.1.02 restaged (undistributed; the server is on 1.1.01). The earlier client `--snapshot` had marked it
  deployed and frozen `changelog/1.1.02.md`; both were undone (client mark back to 1.1.01, the file merged back into
  `unreleased.md`) so `--version 1.1.02` could rebuild. pack/manifest.json regenerated. Update from 1.1.01: 98 files /
  8.2 MB, removals 3 server / 3 client. Next: copy, then `--snapshot 1.1.02`.
- 2026-10-24: `--snapshot 1.1.02 --date 2026-10-23` run after the fact (deployed to players 2026-10-23, exact time not
  recorded; DEPLOYED.json and the DEPLOY_LOG "Deployed" line say 2026-10-23). It froze `changelog/1.1.02.md` (the text that
  shipped) and flagged `unreleased.md` as edited since staging; the shipped bullets were removed from it by hand, the
  post-1.1.02 bullets stay (next version is 1.1.03). Next update builds from 1.1.02.
- 2026-10-26: "Mod updates" checklist for the version-pinned Creative Common fixes (D&D, Supplementaries + Breezy, Create,
  Easy Elytra Takeoff) and preflight `check_pinned_mods` (`PINNED_MODS`): warns when the jar in `mods/` for a pinned
  prefix is not the pinned file ([TODO](todo/todo.csv) `pack/server #7`, closes [fixes_compat.md](fixes_compat.md) F3).
- 2026-10-26: 1.1.03 staged (undistributed; server and players are on 1.1.02). Update from 1.1.02: 267 files / 22.0 MB
  (8 mods, 234 kubejs, 12 config), removals 205 server / 206 client. Preflight fixes: `KUBEJS_CLASSES` rules for
  `food_families.json` (runtime, read by CD `seasoning_tags.js`) and `food_dict_index.json` (dev); the duplicate-mod-id
  check no longer flags third-party Jar-in-Jar libraries nested in two different jars (xaerolib, spectrelib, mixinextras,
  create_dragon_lib), only a clash with a top-level jar or a Creative Delight member. `pack/manifest.json` regenerated.
  Remaining warnings: Display Delight export older than the jar, uncommitted tree, changelog bullets over 300 characters.
  Not booted: SQ-VP-00 and the scratch queue have not run on these jars. Next: copy, then `--snapshot 1.1.03`.
- 2026-10-29: 1.1.04 built as an install payload (3438 files, 543 MB) and applied to the CreativeEngineeringClient instance
  (it failed verify against 1.1.03 with 9 drift jars, so a full install; old jars in `mods_before_1.1.04/`). Snapshot recorded
  for the client only (2026-10-29T17:16). The server is still on 1.1.03: its update payload must be rebuilt with
  `build_deploy.py --version 1.1.04 --mode update --from 1.1.03` before copying. patcherMod is now 1.1.04 (installed in
  `mods/`, old jar archived); two KUBEJS_CLASSES rules added (`wthit/silk_touch_blocks.json` runtime, `physics/item_physics_families.json` dev).
  The changelog gained a WorldEdit start-time bullet before the build; `unreleased.md` was restarted.
- 2026-10-30 00:49: 1.1.04 re-staged as an update from 1.1.03 for the server (DEPLOY_LOG: 410 files, 16.2 MB; notes
  "re-staged from the client instance state actually deployed"; `history/1.1.04.json` rewritten), not copied, no
  server snapshot. Built with warnings (Creative Common and Vintage sources newer than the jars in `mods/`). Found by the
  2026-10-31 TODO scan: the payload's `creativeengineering-1.1.04.jar` (2026-10-29 22:02, 3,283,729 bytes) and
  `creativedelight-1.0.0.jar` (2026-10-29 18:18) are not the jars in the client instance (both 2026-10-29 17:16), so
  this payload would give the server a different 1.1.04 than the client: check before copying ([TODO](todo/todo.csv)
  `pack/release #7`). Since then Creative Common 1.1.04 (2026-10-31 00:44), Creative Delight (00:29), Vinery `-06` (00:41),
  Brewin' `-04` (00:30) and three new third-party jars (Botany Pots, Cozy's Improved Cats, Room for Two) went into
  `mods/`; they belong to the next version.

- 2026-11-02, owner: the Creative Delight cutover goes in the next deployment (unless a fix has to be pushed first); the Creative Split deployment is **1.2.00**. Release numbers are not yet staged.
- 2026-11-02 night (plan_creative_delight.md K): `build_deploy.py` `CATEGORIES` gained `oceanic_upstream` and `enders_upstream`
  (missing, so every deploy build raised a KeyError) and `goldenfood_upstream`, each with server and client copy steps;
  `UPSTREAM_DONORS` gained the Golden Food pin and points `enders_upstream` at `creativeDelight/members/ends`. Dry run:
  the only preflight error left is three FTB jars with no `mod_sides.md` row. Next deployment (Creative Delight cutover,
  then 1.2.00), server by hand: copy `goldenfood_upstream/` (and `oceanic_upstream/`, `enders_upstream/`) beside `mods/`;
  remove `salt-1.19.2-1.2.4.1.jar`, `create_salt 1.19.2-1.1.0.jar`, `CannedGoods-1.19.2-3.jar`, `goldenfood-1.19.2-2.0.0.jar`
  (now Creative Delight members) and `moreMooblooms-1.1.0.jar` (now in Creative Worldgen); install
  `creativedelight-1.0.0.jar`, `creativeengineering-1.1.08.jar`, `creativeworldgen-1.0.0.jar` (and `creativebrewing-1.0.0.jar`
  of 2026-11-03). None of these has booted in the dev instance yet (last boot 2026-10-31).
- 2026-11-03: 1.2.00 staged as a full install payload (`--version 1.2.00 --mode install`, config functional): 2870 files,
  549.2 MB; removals 1102 per side. Every in-tree mod (Creative Common, exposureBackport, creativeLabels, the five Creative
  bundles, creativeDevtools) rebuilt from source and installed first (Vinery and Brewin' members clean-built for the
  missing refmap). Preflight warnings left: Display Delight dump older than the CD jar (model check passes), 67 uncommitted
  changes. Applied 2026-11-03 20:40 to CreativeEngineeringClient (`apply.sh client --no-world`: old jars to
  `mods_before_1.2.00/`, 1085 removals, verify --installed OK, 407 jars); snapshot client 1.2.00, server still 1.1.05. The dev
  instance is the build source (already 1.2.00). Not booted on these jars yet.
- 2026-11-03 20:55: 1.2.00 recorded as deployed with `--snapshot` (server, client). Payload: install, config functional: 2870 files, 549.2 MB.
- 2026-11-04 22:15: 1.2.01 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.2.00, config functional: 65 files, 15.9 MB.
- 2026-11-09 17:46: 1.2.02 recorded as deployed with `--snapshot` (client). Payload: update from 1.2.01, config functional: 191 files, 32.9 MB.
- 2026-11-09 17:59: 1.2.02 recorded as deployed with `--snapshot` (server). Payload: update from 1.2.01, config functional: 191 files, 32.9 MB.
- 2026-10-22 22:39: 1.1.01 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.0.9, config functional: 245 files, 11.2 MB.
- 2026-10-26 19:04: 1.1.03 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.1.02, config functional: 267 files, 22.0 MB.
- 2026-10-31 12:42: 1.1.04 recorded as deployed with `--snapshot` (server). Payload: update from 1.1.03, config functional: 410 files, 16.2 MB.
- 2026-10-31 12:51: 1.1.05 recorded as deployed with `--snapshot` (client). Payload: update from 1.1.04, config functional: 108 files, 18.8 MB.
- 2026-10-31 12:52: 1.1.05 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.1.04, config functional: 108 files, 18.8 MB.
- 2026-10-31 17:58: 1.1.06 recorded as deployed with `--snapshot` (client). Payload: install, config functional: 3798 files, 547.9 MB.
- 2026-11-22: `resourcepacks/Copycat Framed Block.zip` rewritten without `assets/framedblocks/lang/en_us.json` (the other 60
  entries byte-identical; backup in `configs_edited/resourcepacks/`), so framed blocks keep their Framed Blocks names
  (`blocks/framed-and-decor #2`, D4 in plan_easy_fixes_1122.md). The next client payload carries it as 1 resource pack file.
- 2026-12-02 00:13: 1.3.0 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.2.02, config functional: 402 files, 61.8 MB. Build stamps for 17 own jars.
- 2026-12-04 12:53: 1.3.0 recorded as deployed with `--snapshot` (server, client). Payload: update from 1.2.02, config functional: 402 files, 61.8 MB. Build stamps for 17 own jars. Notes: Shipped to client and servers; replaces the 2026-12-02 mark, the payload holds the reworded changelog.

## Owner notes (scratchpad 2026-11-07)

- Upstream folders: download an upstream jar into `mods/` first, then move it into an upstream folder system; unify the ten `*_upstream/` root folders under one `/upstream`. Row `tooling/generators-and-tests #12`. The one
  folder is built (2026-12-13, [Donor jars](#donor-jars)); the game downloads into `upstream/` directly, not through
  `mods/`.
