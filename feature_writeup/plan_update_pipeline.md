# Update pipeline plan (2026-12-13)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_update_pipeline.md --open`. Open decisions:
[plan_update_pipeline_decisions.md](plan_update_pipeline_decisions.md).

## Investigation (2026-12-13; docs and source read, nothing built or run)

**Today:** `tools/build_deploy.py` stages `deploy/latest/`; someone copies it to each machine and runs `apply.sh` /
`apply.ps1` ([deploy.md](deploy.md)). Nothing reaches a player by itself.

**ATLauncher's own update push** (the owner's note) does not fit:

- ATLauncher takes no new packs ([get-a-pack](https://atlauncher.com/get-a-pack): "not accepting submissions for new
  packs"; it points to Modrinth or CurseForge). Its XML `<keep>` / `<delete>` docs apply to its own packs only.
- Other packs on this machine update through CurseForge or Modrinth: the launcher asks that site for a newer version.
  Modrinth needs staff review even for unlisted packs, and since 2026-06-23 proof of permission for outside files
  ([article](https://modrinth.com/news/article/modpack-permissions/), read through a search summary). The pack's donor
  jars and local forks make that hard. CurseForge's rules were not checked.
- On such an update ATLauncher (source `InstanceInstaller.java`, master 2026-11-26) deletes every file the previous
  version shipped as an override and every pack mod, then writes the new ones. User-added mods and unshipped files stay;
  `options.txt` and `servers.dat` are restored. So a shipped config is always forced; there is no "only if absent".
- I found no in-place update for an installed ATLauncher server (`data/Server.java`).

**packwiz** ([installer](https://packwiz.infra.link/tutorials/installing/packwiz-installer/),
[index format](https://packwiz.infra.link/reference/pack-format/index-toml/)) fits the notes:

- The pack is a folder of small TOML files on any web host. Each mod is a link (CurseForge, Modrinth or our URL) plus a
  hash; scripts, configs and packs are plain files. Only changed files download.
- Players: an ATLauncher vanilla 1.19.2 Forge instance with a pre-launch command running the installer; every launch
  updates. ATLauncher substitutes `$INST_JAVA` and `$INST_DIR` in that command.
- Server: the same installer with `-g -s server` before `LaunchServer.sh`. No ATLauncher needed.
- `preserve = true` on a file = written once, never overwritten. Without it the file is forced. A file removed from the
  index is deleted. This maps onto `CONFIG_CLASSES` (`functional` = forced, `player` = preserve).
- Last installer commit: 2024-04-21.

**What we would build:** a generator beside `build_deploy.py` reusing `collect()` (file sets, sides, classes) and
`pack/manifest.json` (424 mods: 407 have a CurseForge or Modrinth source, 17 are our jars or local forks).

**Gaps either way:**

- Files we must host: the 17 jars, resource pack `CE2 Iron Armor Fix.zip` (and `Quark Programmer Art.zip`, not ours),
  two SEUS shader zips without a source (not ours: leave out or find links). Raspberry Pie, our forks and donor rules:
  [upstream-jar-distribution-policy](agent_notes/upstream-jar-distribution-policy.md). Donor jars download from their
  official pages into the `*_upstream/` folders.
- Existing worlds' `serverconfig/`: `defaultconfigs/` does not reach them. The server's world folder can be a forced
  target; single-player worlds still need a manual copy.
- A one-off push of a changed player default (`CONFIG_CLASSES` third field) has no direct `preserve` equivalent.
- Whoever can write to the pack URL can run code on every player's machine: the host needs an owner-only write path.
- Not verified: that an exported instance keeps the pre-launch command and "enable commands" setting; the installer's
  handling of CurseForge files whose authors block third-party downloads.

## CurseForge route (2026-12-13; owner: the pack will be published on CurseForge)

This replaces the packwiz recommendation above for player clients.

**Update prompt: yes.** For an instance installed from a CurseForge project, ATLauncher asks CurseForge for the
project's newest file (highest file id, limited to the installed file's release / beta channel) and offers Update
(`CurseForgeUpdateManager.java`). Updating deletes what the previous version shipped in `overrides/` and its pack mods,
then installs the new ones; user-added mods, unshipped files, `options.txt` and `servers.dat` stay. So a file a player
may edit must never be in `overrides/`; player defaults need a copy-if-absent step (ours or a mod such as Default
Options). A local CurseForge pack instance records 946 override paths (config, kubejs, `servers.dat`).

**Publishing rules** ([moderation policies](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies)):

- The pack is made with the CurseForge App; its manifest is not hand-edited.
- A mod not on CurseForge or its approved list cannot be included. Our 17 jars and forks each need a CurseForge project
  (fork rules: license allows it, original credited, changes described). Every mod update = upload, approval, then a new
  pack file.
- A server pack is an "Additional File" on the pack file. ATLauncher can install one; the server still updates by hand
  (`apply.sh`).

**Donor jars (blocker).** The ports call `UpstreamJars.verifyOrFail()` and stop the game without their donor jars in
`*_upstream/`. Several donors are 1.20.1, NeoForge or Fabric files, which a 1.19.2 Forge manifest cannot list ("matching
Mod Loader only"), and ARR jars cannot go in `overrides/`. A CurseForge player would get a pack that does not start
unless they fetch the files by hand. The 2026-11-09 publish plan (manifest downloads, Creative Common moves them) covers
only the same-version ones, and moving a jar out of `mods/` after FML has found it is untested.

**Blocked downloads.** 20 installed mods have third-party distribution off. ATLauncher takes 11 from Modrinth by hash;
players download 9 by hand in a browser: Quark Delight, Create Recycle Everything, Create Compact Exp, Nock Enough
Arrows, Portable Wardrobes, Villagers Sell Animals, Elytra Bombing, Unwrecked Ships, Volcanic Caverns (from the dev
instance's `instance.json`).

## Donor fetch, browser downloads, server update, config rule (2026-12-13)

- **Donor fetch script (built):** [DonorFetch.java](../tools/donor_fetch/DonorFetch.java) with
  [donors.csv](../tools/donor_fetch/donors.csv), 12 jars: `java DonorFetch.java <game folder>`. 9 download directly from
  Modrinth; 3 CurseForge-only files (Miner's Delight 1.19.2, Large Meals, Vinery 1.3.10) open the file page and wait
  in the downloads folder. All go to `*_upstream/`, never `mods/`, the 1.19.2 ones too (beside the ports they would load
  twice). Farmer's Structures also downloads from CurseForge in the browser. Tested on Linux 2026-12-13: 9 direct
  downloads match sha1, a renamed file in the downloads folder is picked up, a rerun skips what is there. Not tested:
  the browser opening, Windows, a headless server. Rustic Delight's jar is not listed: no port checks for it.
- **ATLauncher's browser download** (`BrowserDownloadDialog`) cannot be given our links: the installer fills it only
  from CurseForge / FTB pack files without a download URL. The script does the same thing itself (open page, watch
  downloads, check hash).
- **Server update:** `Server.hasUpdate()` compares versions of ATLauncher's own packs only, and nothing calls it; the
  server card has no update or reinstall button, and installing over an existing server name is refused (source master
  2026-11-26; the installed 3.4.43.0 has the same method only in `Server.class`). A CurseForge server cannot be updated
  from the launcher as far as this shows. Waiting on where the owner saw it (D7).
- **Config rule (R4):** ship pack configs outside `config/` (for example `overrides/pack_config/`) and apply them before
  the game reads them: target missing -> copy; pack file changed since the last applied hash -> copy (the whole file
  replaces the player's); unchanged -> leave. A state file holds the applied hashes. Not built. It must run before mods
  load their configs, so an early loader in our own jar, not the game-time mod code.
- **Shipping the script:** a mod calling the same code would need no player action; CurseForge's rule on mods that
  download at runtime was not found, and whether a `.java` file in `overrides/` passes review is unchecked (D6).

## Single upstream folder, browser downloads, other servers (2026-12-13, owner rulings R5, R6)

- **One folder (built, installed 2026-12-13 21:03):** all donor jars in `upstream/` at the game root. Creative Delight,
  Creative Brewing, Creative Worldgen and the Tempad port read it; `build_deploy.py` ships one `upstream` category with
  only the 12 pinned jars and lists the old `<name>_upstream/` paths as removals (dry run 2026-12-13). Pack ids
  (`<name>_upstream_assets`) unchanged. Other instances (the client instance, the server, CEPortTesting for
  `port_chain.sh`) still have the old folders until their next payload or a manual move.
- **Exact versions:** donors.csv = the 12 jars the ports pin by sha1 (both Miner's Delight and both Vinery jars are read).
  Direct: 10 (9 Modrinth, Farmer's Structures from the CurseForge CDN; its author allows third-party downloads).
  Browser: Miner's Delight 1.19.2 and Large Meals (CDN hashes match, but the authors' third-party setting is unknown, so
  the file page opens). No source page: Vinery `letsdo-vinery-forge-1.3.10.jar` (D8).
- **ATLauncher's browser download, step by step** (`InstanceInstaller.java`, master 2026-11-26):
  1. The pack's `manifest.json` lists CurseForge project and file ids only; there is no URL field.
  2. For each, ATLauncher asks the CurseForge API. A file whose author turned off third-party downloads comes back
     without a download URL.
  3. It then looks the file's sha1 up on Modrinth and downloads from there if found.
  4. Otherwise it opens the CurseForge file page in the browser and watches the downloads folder for that file name,
     checks the hash, and moves it in. The folder comes from the project's CurseForge class: mods -> `mods/`,
     resource packs -> `resourcepacks/`, shaders -> `shaderpacks/`.
- **Hijack: only partly possible.** Any CurseForge file listed in the manifest is fetched (directly, or by browser), and
  ATLauncher does not check its loader or Minecraft version. But:
  - CurseForge moderation allows only files of the pack's loader ("matching Mod Loader only") and no manifest edits, so
    the 1.20.1, NeoForge and Fabric donors (8 of 12) cannot be listed. The four 1.19.2 Forge donors (Miner's Delight
    1.1.2, Oceanic Delight, Golden Food, Vinery 1.3.10) could be.
  - They land in `mods/`, where they share mod ids with our ports. A mod moving them out runs too late (FML has scanned
    `mods/`); it would need an early FML service (`IModLocator` / transformation service) that runs before the scan.
    Not verified for 1.19.2.
  - Each update deletes and re-fetches them (with the browser step again for blocked files).
  So the script is still needed for 8 jars; moving the other 4 to the manifest saves little and adds an early loader.
- **How other packs update servers:**
  - Large CurseForge packs (All the Mods, Craftoria): a server pack zip as the pack file's Additional File; many use
    ServerStarter (`server-setup-config.yaml`), which downloads the manifest's mods at start with a CurseForge API key.
    Admins replace the files per release.
  - Hosting panels and the itzg Docker image (`AUTO_CURSEFORGE`): point at the pack page or a file id; it downloads the
    pack, puts mods whose authors block downloads in a `/downloads` folder by hand, and resyncs on change.
  - Small friend servers: packwiz on GitHub Pages, clients update in a pre-launch command, the server runs
    `packwiz-installer -s server` before start.
  - None of them update a server from ATLauncher. Ultimate Create 7 on this machine is a client instance; its update
    prompt is the CurseForge client update described above.

## Client update flow and packwiz (2026-12-13)

- **Donors:** 12 runtime donor jars, all now with a source (Vinery 1.3.10 = CurseForge file 4793221, sha1 matches,
  direct). Since the owner's files came from CurseForge and every download is checked against the pinned sha1, a
  Modrinth copy is byte-identical. Not donors: the Rustic Delight bake input (built into the jar); Frostbitten
  Backport already downloads the Minecraft 26.4 client assets from Mojang at first launch (`AssetCache`), a precedent
  for a mod that fetches files itself; painting `extraSources` is empty.
- **What ATLauncher already does for a CurseForge instance:** checks for a newer pack file at launcher start and again
  after the game closes (when the launcher stays open); pressing Play on an outdated instance shows "Update Available ...
  Do you want to update now?" (Yes / No / Ignore This Update / Don't Remind Me Again). Yes reinstalls the pack. It has
  no command-line option to update an instance (`--launch` only starts one), so a script cannot press Update.
- **Proposed flow (D9, D10):**
  1. Owner: mod jars -> their CurseForge projects; pack file -> CurseForge; wait for approval; then update the server.
     CurseForge review takes hours to days: a server updated first locks clients out until the pack is approved.
  2. Join: the server sends its pack version (Creative Common network handshake, no internet call). An older client
     gets a disconnect screen: "Server runs pack 1.3.1, you have 1.3.0" with a Close game button.
  3. ATLauncher re-checks on game exit; the player presses Play -> Update Available -> Yes.
  4. Game start: our mod fetches any missing donor jar (10 silent downloads; Miner's Delight 1.19.2 and Large Meals
     open their page) and applies the config rule (R4), before the ports read the jars. No separate script, no restart
     when the direct downloads succeed.
- **packwiz:** an open-source modpack format and two tools.
  - `packwiz` (author side, command line): the pack is a folder of small text files kept in git: `pack.toml` (name,
    Minecraft and Forge version), `index.toml` (every file with its hash), one `.pw.toml` per mod (download URL or
    CurseForge / Modrinth ids, hash, side: client / server / both). `packwiz curseforge add <mod>` / `packwiz update
    --all` / `packwiz refresh`; configs and scripts are plain files in the folder. Publish = push the folder to any
    static host (GitHub Pages).
  - `packwiz-installer` (player side): a small Java program run before each launch with the pack URL. It compares
    `index.toml` with what it installed last time, downloads only changed files, deletes removed ones, keeps files
    marked `preserve` once written, then lets the game start. The server runs the same with `-s server`.
  - CurseForge mods whose authors block third-party downloads need a manual download (the installer shows the list).
  - It replaces the CurseForge route rather than joining it: players would install a plain ATLauncher instance with a
    pre-launch command, not the CurseForge pack, and get no ATLauncher update prompt (the installer runs silently on
    every launch instead). Installer last changed 2024-04-21.

## Steps 2 to 4 as built (2026-12-13)

- **Donor fetch in the game (step 2, R10):** the shared
  [DonorJars](../development/shared/upstream/ce/shared/DonorJars.java) `verifyOrFail` / `fetchMissing` handle every
  missing or wrong jar before the game stops. `DIRECT`: download (10 s connect, 60 s request), sha1 check, then an
  atomic move; one failed connection skips the other ports' downloads for that start. `BROWSER` (Miner's Delight
  1.19.2): taken from `~/Downloads` when a jar there has the right sha1, otherwise its page opens (client only, once) and
  the message lists it. `PACK`: never fetched, and the message says to reinstall or update the pack. Every download is
  logged with the side (client or dedicated server); `-Dcreativeengineering.donorjars.nofetch=true` turns fetching off.
  Creative Worldgen's Farmer's Structures donor uses the same code and still only warns.
- **One source for donor URLs:** each `UpstreamJars.java` line is `new Jar(file, sha1, Fetch.X, url, source)`.
  [donors.csv](../tools/donor_fetch/donors.csv) is generated from those lines (`tools/donor_jars_md.py --write-csv`),
  and check_all `donors_csv` fails when the two differ. The `old_folder` column is gone and `needed_by` replaces it.
- **Pack version file (step 3, R9):** `kubejs/pack_version.txt` holds one line, the staged version. `build_deploy.py`
  writes it into every payload, never into the tree, so the dev instance has none and never compares. It sits under
  `kubejs/` because that ships to both sides and a CurseForge `overrides/` install puts it in place.
  [PackVersion](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/packversion/PackVersion.java)
  sends the server's version on join (channel `creativecommon:pack_version`, missing allowed). Versions compare as
  dotted numbers, and anything else is ignored. An older client leaves the server and gets `PackOutdatedScreen` (Close
  game, Back to title screen); a newer client gets one yellow chat line.
- **Config rule (step 4, R4):** `build_deploy.py` stages `pack_config/` (both sides): every shipped `config/` file at
  the same path, plus `_player_files.txt` listing the CONFIG_CLASSES `player` ones. `config/` still ships as before.
  [PackConfigApply](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/config/PackConfigApply.java)
  runs from Creative Common's mixin plugin constructor, before any mod is constructed and before Forge loads client
  and common configs (that happens right after all constructors). The mod constructor is the fallback. Rules: a
  missing file is copied; a file whose pack sha1 differs from the one last applied is copied over the player's; a
  player file is copied only when missing. The record is `config/creativecommon/pack_config_applied.csv`, never
  shipped.
- **Risks:** mods that read their file from their own mixin plugin may read it before this runs, and then see a change
  one start later: FerriteCore (`ferritecore-mixin.toml`), ModernFix (`modernfix-mixins.properties`), Rubidium
  (`rubidium-mixins.properties`), probably ImmediatelyFast (`immediatelyfast.json`) and Packet Fixer. The first update
  that brings `pack_config/` to an existing install has no record yet, so it replaces every functional config that
  differs, player edits included (agent default, unconfirmed).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "the pack will be published on curseforge" | Distribution to players is a CurseForge pack | 2026-12-13 | chat 2026-12-13 |
| R2 | "a script to pull the donor mods that 1.19.2 cant pack after the pack is installed" | Donors are fetched by script (later moved into the mods, R10) | 2026-12-13 | chat 2026-12-13 |
| R3 | "resource packs to be included as well, no shaders" | Resource packs ship (the enabled ones: agent default, unconfirmed); no shader packs | 2026-12-13 | chat 2026-12-13 |
| R4 | "only updated configs should be passed if the player is updating, all should be set on first install" | First install gets every config; an update copies only pack configs changed since the last applied version (whole file) | 2026-12-13 | chat 2026-12-13 |
| R5 | "all donor jars should go through this download script, including the 1.19.2 jars ... only download the exact version used currently" | Every pinned donor jar goes through the fetch, exact sha1 only | 2026-12-13 | chat 2026-12-13 |
| R6 | "put all donor jars into a single upstream folder at the instance root" | One `upstream/` folder (built 2026-12-13) | 2026-12-13 | chat 2026-12-13 |
| R7 | "if they are identical im fine with them from modrinth" | Modrinth copies used where the sha1 matches | 2026-12-13 | chat 2026-12-13 |
| R8 | "im most concerned about clients getting the updates they need, not so much about keeping the server up to date" | Client flow first; the server stays on `apply.sh` payloads | 2026-12-13 | chat 2026-12-13 |
| R9 | D9 "rec" | The server sends its pack version on join; an older client is disconnected with a "close and update" screen | 2026-12-13 | chat 2026-12-13 |
| R10 | D10 "rec" | Our mods fetch missing donor jars at game start; no player script | 2026-12-13 | chat 2026-12-13 |
| R11 | "do ship large meals under the pack" | Large Meals ships with the pack; replaced the same day by bundling its art and data into the Creative Delight member (other session, commit 0d642f2ab) | 2026-12-13 | chat 2026-12-13 |
| R12 | "this push and update will rely on the play option saving on a server i briefly mention in the scratchpad" | The first update that brings `pack_config/` (which replaces differing player config edits once) ships only together with the player settings store (`releases #6`), which restores them | 2026-12-13 | chat 2026-12-13 |
| R13 | "pack config can go to the sever, works as a fallback to default. risk of late perf conf, as long as they are shipped on first install and applied on the first game run" | `pack_config/` ships to the server too. Configs a mod reads before Creative Common runs are acceptable if a first install already has them and the first game run uses them | 2026-12-13 | chat 2026-12-13 |
| R14 | D11 "look good" | The server stores `options.txt` (keybinds, video, resolution, sounds) plus the client configs `CONFIG_CLASSES` marks as player settings | 2026-12-13 | chat 2026-12-13 |
| R15 | D12 "look good" | The client asks once on join ("Save your settings on this server?"), saves again on later joins; after an update or fresh install one confirmation screen restores them, then asks to restart | 2026-12-13 | chat 2026-12-13 |
| R16 | "keep pack config" | Configs ship in `pack_config/` (ATLauncher-owned, replaced each update) and Creative Common copies them into `config/` (the player's copy) per R4; only the early-read perf configs ship directly in `config/` (step 4b) | 2026-12-13 | chat 2026-12-13 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `releases #5` | agent | 2026-12-13 | offline only | none (single `upstream/` folder, donors.csv, build_deploy) |
| 2 | `releases #5` | agent | 2026-12-13 | offline harness 16/16; Creative Delight, Creative Brewing, Creative Worldgen, Tempad installed; not run in game | none |
| 3 | `releases #5` | agent | 2026-12-13 | compare harness 10/10; Creative Common installed (1.3.0+4019bca3b); not run in game | the first payload with `kubejs/pack_version.txt` |
| 4 | `releases #5` | agent | 2026-12-13 | apply harness 11/11; build_deploy dry run 2026-12-13; Creative Common installed; not run in game | mixin-plugin readers apply one start late (above) |
| 4b | `releases #5` | agent | 2026-12-24 | headless only | R13 first-run rule: early-read configs (FerriteCore, ModernFix, Rubidium, ImmediatelyFast, Packet Fixer; check each mod) ship directly in the pack's `config/` as CurseForge overrides, so a first install has them before any code runs (ATLauncher replaces override files on each update, which suits these technical files); everything else stays in `pack_config/` |
| 4c | `releases #6` | agent | 2026-12-24 | headless only | player settings store on the server (R12); blocks the first public update that carries `pack_config/` |
| 5 | `releases #5` | agent / owner | no | not run | CurseForge export: own mods as projects, pack built in the CurseForge App, resource packs in, no shaders (R3) |

## Running changes

- 2026-12-13: investigation above written; no code.
- 2026-12-13: CurseForge route checked (R1); donor jars are the blocker (decision D5).
- 2026-12-13: donor fetch script built and tested headless (R2); R3, R4 recorded.
- 2026-12-13 21:03: single `upstream/` folder built and installed (4 jars), build_deploy merged, old dev folders removed (R5, R6).
- 2026-12-13: Vinery 1.3.10 source found (direct); client flow proposed (D9, D10); packwiz defined.
- 2026-12-13: D9, D10 answered (R9, R10); build order written.
- 2026-12-13: R11 Large Meals ships in the pack; steps 2 to 4 started.
- 2026-12-13 23:00: steps 2 to 4 built (step 2 f02fb3340, step 3 fe890e0d7, step 4 505c14105 and its fix); step 2 installed in Creative Delight (1.1.0+fe890e0d7), Creative Brewing, Creative Worldgen and Tempad.
- 2026-12-13: R11 is replaced: Large Meals is bundled into its Creative Delight member (`creative-delight-members #8`) and is no
  longer a donor jar, so it is out of `donors.csv` and `UPSTREAM_DONORS`, and the earlier counts that name it are one
  fewer.
- 2026-12-13: Owner rulings table filled (R1 to R11 were cited but never written: a table-format slip).
- 2026-12-13: R12, R13 recorded; `releases #6` added (player settings store, scratchpad line "mod to store some players keybinds..."); Order 4b, 4c.
- 2026-12-13: D11, D12 answered (R14, R15).
- 2026-12-13: R16 keep the pack_config split; milestone writeup pass.
- 2026-12-13: donor count is 11 since Large Meals was bundled (R11 replaced); `tooling/generators-and-tests #12` set Testing (built as R6). Milestone writeup: deploy.md "Player updates (CurseForge)", tests PLU-01 to PLU-04.
- 2026-12-24 (plan_1.4.0_setup step 7): 4b built: `build_deploy.py --config split` is the default, `EARLY_CONFIGS` (ten files, found by scanning every mixin plugin for config file names) ship in `config/`, the rest only in `pack_config/`; files that moved are not removals. 4c built: player settings store (Creative Common `playersettings/`), deploy.md "Player settings kept on the server", PLU-05 to PLU-07. Agent defaults: one copy per player and world; the host of a single-player world is skipped; a server cannot write any file the client's own list does not name.
