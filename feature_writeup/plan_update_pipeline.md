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

## AutoModpack (2026-12-28; source 0eb0206 of 2026-12-26 and its docs read, nothing installed or run)

[AutoModpack](https://github.com/Skidamek/AutoModpack) (LGPL-3.0-or-later): a mod on the server and the client. The
server publishes its pack over the Minecraft port; the client installs it on join and later updates at game start,
before mods load.

- **Versions:** 1.19.2 Forge is supported. Newest release for it 4.0.7 (2026-10-23); the v5 line the docs describe is
  beta (5.0.0-rc.11, 2026-12-24).
- **Files:** default is server `mods/` (server-only exclusion reads Fabric metadata) and `kubejs/` without
  `server_scripts`. Configs, resource packs and client-only mods are added by hand
  (`automodpack/host-modpack/main/`). Pack mods load on the client from `automodpack/client/active/mods/`, not `mods/`.
  It removes only files it installed.
- **Downloads:** Modrinth / CurseForge first; the server sends the rest (our 21 jars, about 30 MB, plus scripts and
  configs). `fallback-downloads = true` (default) also lets it send third-party jars, blocked ones included; `false`
  stops that, and blocked CurseForge files open in the player's browser.
- **Configs:** `editable` (default `options.txt`, `config/**`) keeps player changes until the server's file changes (our
  R4); `merge` (v5 after rc.10) sets single keys, which `pack_config/` cannot.
- **Trust:** pinned server fingerprint in the address; the server can put any code on players' machines. Jars on
  neither site are listed with a 10 s delay (our 21).
- **First join:** an empty Forge instance with the AutoModpack jar, or an exported starter pack (`.mrpack` lists
  ATLauncher). Existing instances keep old jars in `mods/` unless the player ticks "Move to Timeline".
- **Pack conflicts found by reading:**
  [StaleJarHandles](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/util/StaleJarHandles.java)
  only closes handles of jars in `mods/`, so a Linux client with about 420 pack jars elsewhere may hit the GLFW crash
  again. `upstream/` goes through the pack (R22). The pack version handshake and
  `pack_config/` would overlap with its update and editable rules.
- **Not checked:** behavior with our pack, load order against `PackConfigApply`, ATLauncher starter import.

## Publishing, server setup and sharing (publish script and starter zip built 2026-12-29; not used for real, not tried in game)

**Each update, on the owner's machine**, with [publish_pack.py](../tools/publish_pack.py). The owner runs `init` and
`publish` in their own terminal; the password is never an argument, and both stop when there is no terminal.

| Command | What it does |
|---|---|
| `python3 tools/publish_pack.py init` | Once: makes the signing key, encrypted with the password (gpg, AES-256), in `~/ce_publish/` |
| `python3 tools/publish_pack.py publish --version X` | Builds, signs, shows the changes, asks, pushes to the site |
| `python3 tools/publish_pack.py publish --working-tree --no-push` | The same on the current files, never pushed |
| `python3 tools/publish_pack.py verify` | 10 minutes later: the live site is the pushed one and signed by the key |
| `python3 tools/publish_pack.py invite <address>` | Prints the invite |
| `python3 tools/build_starter_zip.py` | Writes `~/ce_publish/out/CreativeEngineering2-starter.zip` |

- **Files:** the client half of a version staged by `build_deploy.py`, found by the sha1 in `deploy/history/X.json`. A file
  that changed since staging stops the run, so players and server cannot differ. Without shader packs and switched-off
  resource packs; a partial `options.txt` switches the enabled packs on.
- **Signing:** the unmodified jar runs without Minecraft and opens no port. The plain key is in `/dev/shm` only while it runs.
- **Checked before the push:** the signature is ours, the pack holds exactly the staged files, the public files hold no
  private data (`.privacy_terms`, home folder paths), and the version journal continues the published one.
- **Back up** `~/ce_publish/signing-key.gpg` and `~/ce_publish/work/` (the version journal; without it the next publish is
  refused).
- **Rehearsal 2026-12-29** (whole pack, test key, not pushed): 2729 files, 34 s, 51 MB on the public site, no donor jar
  among them, 11 browser downloads (the 9 blocked mods, `Golden crit.zip`, `create_style_pretty_fluid_pipes.zip`).
- **Site layout (R80, R97):** `v/<version>-<number>/` per version, all kept; shared `objects/`; `v/index.json`. With the
  signed server list the whole pack is about 100 MB on the site (rehearsal, 2026-12-29).
- **Starter zip:** AutoModpack rc.11, its client presets, name, icon. Placeholders in
  [settings.json](../tools/player_pack/settings.json): memory (`releases #12`), Java arguments.

**Server, once hosted (last step, R38):**

1. `build_server_setup.py --home ~/ce_publish` and its setup script (design section 7) do this step: install the pinned
   AutoModpack jar; write `automodpack/server.toml` from [automodpack_audit.md](automodpack_audit.md)
   with `modpack-host = false`, `connection-mode = "HTTP"`, the version's folder on the GitHub Pages site as `advertised-host`, port 443, and
   `[secrets] validate = false`. The server gets no signing key of ours.
2. Join once with a clean starter instance.
3. Make the invite: the server's address plus the fingerprint of the owner's key (`<address>#amp2=<fingerprint>`), and
   send it to players privately (R20). Never run `/automodpack invite` on the game server: it would print that server's
   own key.

## Player invite pipeline (R24; planned, not tried)

1. Player imports the release link in ATLauncher (a MultiMC-format zip: AutoModpack jar, `client.toml` presets, name,
   art, memory, Java arguments).
2. Player presses Play, adds the server with the invite address, presses Install; AutoModpack downloads everything
   (blocked CurseForge files through the browser).
3. Player closes the game and starts it again, then joins.

## Small test pack (server payload and publish option built 2026-12-29; not run)

Owner: "build a plan to build a small pack instance that i can test the AMP pipeline on my server", with the resource
packs and some basic mods, to see whether the transfer works. It comes before the 1.4.0 trial (R42) and replaces none
of it.

**Path under test:** the starter zip (release `starter-test-1`, imported as is) -> invite -> a small server that only
names the download address -> signed pack on the GitHub Pages site -> files from Modrinth, CurseForge, the site and the
browser -> restart -> join.

**Pack (client side):** 23 mods ([test_pack.csv](../tools/player_pack/test_pack.csv)), the 16 switched-on resource packs, the `options.txt` that switches them on, the license
notice. No configs, scripts or own content mods.

| Group | Mods | Also on the server |
|---|---|---|
| Libraries | Architectury, Cloth Config, Bookshelf, CreativeCore, Puzzles Lib, Balm, Curios, Bad Packets, Kotlin for Forge, KubeJS, Rhino | yes |
| Basic and quality of life | JEI, WTHIT, AppleSkin, Clumps, Packet Fixer, FerriteCore | yes |
| Client only | Mouse Tweaks, Controlling, Rubidium | no |
| Hosted by the site | Room for Two (our backport, 74 KB), Creative Common | yes |
| Browser download | Elytra Bombing | yes |

The two resource packs of D36 also open in the browser: 3 browser downloads.

**Built:**

- `publish_pack.py --home ~/ce_publish_test publish --list tools/player_pack/test_pack.csv` publishes the listed mods
  and the resource packs, with the same signing, checks and typed confirmation as a version. It refuses the real key's
  folder. A resource pack switched on in `options.txt` but missing from `resourcepacks/` is left out and named.
- [build_server_setup.py](../tools/build_server_setup.py) `--home ~/ce_publish_test` writes the server's setup folder. Since
  R80 the setup fetches the signed pack itself, so it needs internet ([design](design_server_updates.md) section 7).
  The first form (`build_test_server.py`, R53) carried the mods and ran on the owner's Debian server.
- Checked 2026-12-29: publish test 36/36; dry run without push: 39 files, 7 (2 MB) from the site, 4 browser downloads.
  Neither the server nor a join has been run.

**Run (owner):** `init` and `publish` in your terminal; start the server; join from the imported instance with the
invite; accept, finish the browser downloads, restart, join.

**Passes when:**

- the client's `mods/` or AutoModpack folder holds every listed file with the published sha1, and the game joins;
- the resource packs are on without touching the menu;
- the 3 browser downloads are picked up on Linux (and Windows when tried);
- a second publish (one mod removed, one added) is applied on the next join;
- a key or resolution changed by the player stays after that update.

**Afterwards:** the test files are removed from the site before 1.4.0 is published, and the test instance is deleted.
The server runs on another machine (R51), and a throwaway key signs (R52).

## Default keybinds (withdrawn 2026-12-29, R62)

The keybind lists and their tests were built and removed again the same day. They wait until later in the deploy
pipeline (`releases #4`); commit 9f812bed4 holds the working version.

## Signing tests (tools built 2026-12-29; in-game tests on hold, R63)

New in `publish_pack.py`: `check-key`, `backup <folder>`, `restore <backup>`, and `--key-home`, which signs the small
test pack with another folder's key while files and history stay in the test folder, so the real history stays unused.
`test_files/` holds extra files of the test pack (now `config/curios-client.toml`).

Offline (`tools/test_publish_pack.sh`, 55 checks), with AutoModpack's own client code: a pack signed by the saved key is
taken; an unsigned one, a damaged signature, a changed file list and another key are refused; the new pinned address is
then accepted.

In the game, in this order (R61):

| Test | Who does what | Passes when |
|---|---|---|
| 1 Update | published with the throwaway key; the owner starts the `Test` instance and joins | the update is applied; the values below that stay are unchanged; the Curios button sits bottom left |
| 2 Real key | owner: `check-key`, `backup`, then publish the test pack with `--key-home ~/ce_publish` | the `Test` instance shows "Server identity mismatch" and downloads nothing |
| 3 Invite | owner: `publish_pack.py --home ~/ce_publish_test --key-home ~/ce_publish invite <address>`, pasted into Edit Server; whitelist on | the pack syncs again; a player not on the whitelist cannot join |

The invite comes from `publish_pack.py`, never from `/automodpack invite` on the server: that one names the server's own
key, not the key that signs the pack.

Changed by hand in the `Test` instance on 2026-12-29 (old value in brackets). Must stay: render distance 9 (12), GUI scale 3 (auto), AppleSkin flash 0.3 (0.65) and exhaustion underlay off (on),
Mouse Tweaks scroll direction 1 (0). Must be replaced by the pack: Curios button X offset 15 -> 30 (was 0), corner top
left -> bottom left.

## Server updates

[design_server_updates.md](design_server_updates.md): a launcher outside the game updates the server from the same signed
site, backs up first and goes back by itself. Status: `releases #15`; the load guard waits (`releases #16`, `#17`). Until
a server runs the launcher, updates are copied by hand and applied with `apply.sh server <folder>` ([deploy.md](deploy.md)).

## Review for holes (2026-12-28; AutoModpack rc.11 source and docs, our code; nothing run)

D21 to D27 are answered: R33 to R39.

**Found, answered by the owner:**

- **Signing needs no modified AutoModpack (D21, D22).** The jar runs without Minecraft (`Server.main`), and `export-http`
  writes the pack plus a signature for any static web host (`HttpExporter`). Published that way from the owner's machine,
  the signing key never reaches the game server. A game that knows the fingerprint refuses a missing signature or
  another key (`ManifestFetcher.judgeSignature`). The game server only names the download address
  (`modpack-host = false`, `connection-mode = "HTTP"`). Needs `[secrets] validate = false`: whoever has the address can
  download the files.
- **A broken update can lock a player out (D23).** With R18 the game starts with the files on disk and asks for updates
  only on join, so a pack that crashes at start cannot fetch its own fix.
- **R31 switches off more than the version screen (D24).** The settings store reads which client configs are the
  player's from `pack_config/_player_files.txt`, and pushed defaults (`releases #7`) use the same list. AutoModpack's
  `editable` replaces a player's file whenever ours changes. `kubejs/pack_version.txt` does reach clients.
- **Players on 1.3.0 have no migration path (D25).** The zip makes a new instance. Worlds, maps and waypoints stay behind.
- **The invite belongs to one address (D26).** Moving hosts changes the address, and every player needs a new invite.
- **Losing the signing key** gives the server a new identity; every player must remove the old pin (D27).

**Agent defaults (say so to change one):**

- Moving to the new instance: the settings store brings back options, keybinds and client configs only. The landing page
  lists the folders to copy by hand (single-player worlds, Xaero maps and waypoints, Distant Horizons data).
- The settings-saving join (R37) needs AutoModpack not required on the server for that time.
- The pack is built from the staged client payload of `build_deploy.py`, not from the live server's folders: it already
  leaves out dev files and includes the client-only parts (resource packs).
- AutoModpack never goes into this dev instance; the publishing copy runs in its own folder.
- Release order: back up the world, stop the server, upload the signed pack, update the server, wait 10 minutes after
  the upload, start it, join once, tell players. GitHub Pages caches each file for 10 minutes; a game that gets a mix of
  old and new files stops with a "pack is updating" error and installs nothing (`PackUpdatingException`, from source).
  A bad release is undone by publishing a fixed or older payload as a new signed version.
- A new AutoModpack version is a hand swap of one jar by each player: it does not ship its own jar, and its self-updater
  only runs while no pack is active. So rc.11 stays until a fix is needed.
- Resource packs on neither site: `Quark Programmer Art.zip` is not ours and is switched off here, so it stays out
  (R3, enabled packs only). `CE2 Iron Armor Fix.zip` (two iron armor textures) ships from our file host.
- Players must add the server with the full invite address. A plain address trusts whatever key answers first.
- GitHub Pages ([limits](https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits)): 1 GB per
  site, 100 GB a month (soft), one such site per account. The landing page never shows the server address or the invite,
  and goes live only when R30 allows. Everything in the repository is public, unpublished jars included.

**Accepted risks:** the encrypted key has no second copy (R39), so a lost disk or forgotten password means a new invite for
every player. A hacked game server could offer an older pack that we signed (inference from the source, not tested).

**Closed by reading:** the Distant Horizons updater is off in our config. Kotlin for Forge (nested `kfflang`) is the only
jar with an early-loading service.

**For the trial (`releases #9`):** Kotlin for Forge from AutoModpack's folder; the Linux window crash
([StaleJarHandles](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/util/StaleJarHandles.java)
was written for jars in `mods/`); a pack published without Minecraft (it records no loader or game version); an update that
crashes at start, then its fix; a game server whose own key differs from the pack's (from source: only the pack's
signature is compared with the invite); an unsigned and a wrongly signed pack; Packet Fixer beside AutoModpack's login; a host
whose proxy may drop login messages.

## Message to the AutoModpack developer (draft, `releases #21`; the owner sends it)

Send once PR #607 has passed in the pipeline.

> Thank you. AutoModpack is excellent, and this is exactly the solution I needed: signed packs, static hosting and now
> version folders do everything I was hoping to build around it. The turnaround on the fixes has been remarkably fast, and
> I agree with the license.
>
> With #607 I no longer need any change to the jar. Two smaller things came up while building around it:
>
> 1. With `modpack-host = false` and a pack signed on another machine, `/automodpack invite` prints the game server's own
>    fingerprint, so that invite is refused. A setting for the publisher's fingerprint would fix it.
> 2. My publishing script calls internal classes (`SigningKeyStore`, `HeadSignature`) to create a key, print its
>    fingerprint and verify a published head. Commands for those in the standalone jar would remove that.
>
> Would you like me to write either of these, or would you rather implement them yourself?

### Bug report: downloads from GitHub Pages fail at random (draft, the owner sends it)

Not covered by #604. Found 2026-12-31 on the first install of a 44 file pack; in rc.12, #607 and `main` of that day.

> **Every request sends `Connection: TE`, and GitHub Pages closes the connection after one answer**
>
> On a first install from GitHub Pages, small files fail with `Permanently failed to download options.txt (REMOTE_SOURCE)` and the
> update stops. If the pack also has files for the browser, the manual download screen never opens.
>
> `Connection.TE_OFFER` sends `TE: ...` with `Connection: TE`. GitHub Pages (Fastly) reads a `Connection` header without
> `keep-alive` as "close": it answers one request with `Connection: close` and resets the rest of the pipeline. Each file then has
> to survive on retries, and the last ones in the queue run out of them.
>
> To see it: `curl --http1.1 -sD - -o /dev/null -H "Connection: TE" -H "TE: gzip" https://pages.github.com/` answers
> `Connection: close`. With `Connection: keep-alive, TE` it stays open.
>
> Changing only that string to `\r\nConnection: keep-alive, TE\r\n` fixed it. Same files, same host, 1.19.2 jar of #607:
> before, 11 of 16 runs lost files, with 4 to 21 retried takes per run; after, 0 of 24 runs, no retries, one lane instead of five.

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
| R17 | "automodpack is absolutely the best choice for updates at this point in pack development. curseforge publishing and a built version in the app for stable versions will be the end goal, but many mods are not ready for publish yet and will remain private" | AutoModpack updates players now, after an audit, its version clamped; CurseForge publishing later for stable versions | 2026-12-28 | chat 2026-12-28 |
| R18 | "updates wait til a player joins" | Client preset `update-selected-modpack-on-launch = false` | 2026-12-28 | chat 2026-12-28 |
| R19 | "purge any discord integration in the pack" | No Discord integration ships (`releases #8`) | 2026-12-28 | chat 2026-12-28 |
| R20 | "/automodpack invite <address> will be used, mark this as the final step in server setup and sharing" | Players get the pinned address from `invite`; it is the last step of server setup | 2026-12-28 | chat 2026-12-28 |
| R21 | "i will sign every update" | Each update is signed by the owner with a key kept off the server; design not written, needs a modified AutoModpack | 2026-12-28 | chat 2026-12-28 |
| R22 | "donor jars come from the server" | The AutoModpack pack includes `upstream/*.jar`; DonorJars stays as the fallback (replaces the audit section's "upstream/ must stay with DonorJars") | 2026-12-28 | chat 2026-12-28 |
| R23 | "automodpack will download the blocked mods, linux and windows testing is needed for forced browser download exactly as atlauncher does it" | The 9 blocked mods come through AutoModpack, not the starter pack; its browser download is tested on Linux and Windows against ATLauncher's behavior | 2026-12-28 | chat 2026-12-28 |
| R24 | "a release link will be imported into atlauncher by players, the zip will populate all atlauncher flavor data and memory/other pack settings, and the bootstrap AMP instance will download all needed files on server invite, a reboot will bring the player into the instance ready to join" | Player invite pipeline (section "Player invite pipeline") | 2026-12-28 | chat 2026-12-28 |
| R25 | "a test of the AMP transfer and of the pack zip link import is needed" | Both tested in the trial (`releases #9`) | 2026-12-28 | chat 2026-12-28 |
| R26 | D14 "5.0.0-rc.11" | AutoModpack pinned at 5.0.0-rc.11 on server and players | 2026-12-28 | prompt 2026-12-28 |
| R27 | D15 "build this and include it in the github download as soon as pack testing is started. finish pipeline before players join" | The signed-update check is built into the starter download from the start of pack testing; no player joins before the pipeline is finished | 2026-12-28 | prompt 2026-12-28 |
| R28 | D18 "needs investigation on this machine on ideal ram amount, coordinated investigating on other machines and OSs. none for now, pinned as a tsting item" | Memory is a testing item: measured here and on other machines and systems before the zip sets it; no launch commands in the zip (read from "none for now") | 2026-12-28 | prompt 2026-12-28 |
| R29 | D17 "This project's repo" | The starter zip is a release of this repository | 2026-12-28 | prompt 2026-12-28 |
| R30 | D20 "after cleanup, define info cleanup removes" | Players get the link only after `publish-readiness #2` is done | 2026-12-28 | prompt 2026-12-28 |
| R31 | D16 "off, keep code, ensure saving user configs and prompt is still enabled" | `pack_config/` copying and the version screen off on the AutoModpack route; the player settings store keeps saving client configs and prompting | 2026-12-28 | prompt 2026-12-28 |
| R32 | D19 "Yes, both" | Whitelist and online mode required | 2026-12-28 | prompt 2026-12-28 |
| R33 | D21 "Sign here, stock jar (Recommended)" | The pack is built and signed on the owner's machine with the unmodified AutoModpack and served as static files; no fork (replaces "needs a modified AutoModpack" in R21 and the jar check in R27) | 2026-12-29 | prompt 2026-12-29 |
| R34 | D22 "a github pages would be a new project that acts as a landing page for the install of the pack correct? if so use this choice" | GitHub Pages: a new repository `SaintAlfonzo.github.io` holds the install landing page and the pack files. The condition holds: a user site is served at the root of its address | 2026-12-29 | prompt 2026-12-29 |
| R35 | D23 "On at game start (Recommended)" | Client preset `update-selected-modpack-on-launch = true` (replaces R18) | 2026-12-29 | prompt 2026-12-29 |
| R36 | D24 "Keep it on (Recommended)" | `pack_config/` stays on and AutoModpack only delivers the folder (replaces that part of R31); `releases #13` is no longer needed | 2026-12-29 | prompt 2026-12-29 |
| R37 | D25 "upgrade instance, ensure player settings are saved on server, then reinstall to test entire pipeline on player machine" | Players on 1.3.0: first update the old instance and join once so the settings store saves their settings, then install fresh from the starter zip. The first player to do so is the full pipeline test. The old instance is updated by hand with the `build_deploy.py` payload (R43) | 2026-12-29 | prompt 2026-12-29 |
| R38 | D26 "server hosting and invites are the last step. the server invite will point to whatever host when up and running" | No domain is bought for this; the invite is made last, for the address of the host in use. A later address change means new invites | 2026-12-29 | prompt 2026-12-29 |
| R39 | D27 "encrypted file on this computer, prompt for my password when signing an update" | The signing key is kept encrypted on the owner's machine; the publish script asks for the password each time | 2026-12-29 | prompt 2026-12-29 |
| R40 | D28 "both intentional" | The edits in our two resource pack copies stay: `Create Tweaks Compats.zip` without `copper_ingot.png` (so the Create 6 ingot shows), `Engineers_GUIs_1.18.2_v.01.0.zip` with a changed `inventory.png` (old effect icons out, a background for the small effect boxes in). How players get them: R41 | 2026-12-29 | chat 2026-12-29 |
| R41 | "both mit!" | Both edited packs ship as they are from the public site; the publish script adds the MIT text, authors and changes as `licenses/resource_packs.txt` | 2026-12-29 | chat 2026-12-29 |
| R42 | "testing will occur with a real 1.4.0 signed update, executed after it is determined that all 1.4.0 content is complete" | The trial (`releases #9`) uses the real 1.4.0, signed and published to the site, once all 1.4.0 content is complete; no separate trial pack. The files are public from then on | 2026-12-29 | chat 2026-12-29 |
| R43 | D29 "Hand-copied update (Recommended)" | Old 1.3.0 instances get 1.4.0 as the `build_deploy.py` payload copied by hand, one last time; AutoModpack is never added to them | 2026-12-29 | prompt 2026-12-29 |
| R44 | D30 "Same world moves (Recommended)" | The current world moves to the new host, and the saved player settings inside it move along | 2026-12-29 | prompt 2026-12-29 |
| R45 | D31 "defaults for now, mark a publish pipeline low priority item to finish key assignment" | The pack ships no keybinds for now, so each mod's defaults apply. Finishing the key assignment is `releases #4`, low priority | 2026-12-29 | prompt 2026-12-29 |
| R46 | D32 "Windows, Linux" | Windows and Linux are supported and tested; macOS is not | 2026-12-29 | prompt 2026-12-29 |
| R47 | D33 "Measure in the trial (Recommended)" | Memory is measured in the 1.4.0 trial here and on the Windows test machine, and set in the zip before any invite (`releases #12`) | 2026-12-29 | prompt 2026-12-29 |
| R48 | D35 "Draft after the trial" | The landing page is written from what the trial showed; it goes live only after the cleanup (R30) | 2026-12-29 | prompt 2026-12-29 |
| R49 | D36 "Keep both" | `Golden crit.zip` and `create_style_pretty_fluid_pipes.zip` stay in the player pack: 11 browser downloads | 2026-12-29 | prompt 2026-12-29 |
| R50 | D34 "use an engineers gui treated wood background, crop it so its only wood planks, and pute the game icon inthe middle, show me previews"; then "between b and c" | The card is Engineers GUIs wood planks at 4x with the 128 px game icon in the middle ([card.png](../tools/player_pack/card.png)) | 2026-12-29 | prompt and chat 2026-12-29 |
| R51 | D37 "another machine, build me a deploy payload for the server from a fresh 1.19.2 forge instance" | The test server runs on another machine, from a zip built here on a new Forge install | 2026-12-29 | prompt 2026-12-29 |
| R52 | D38 "Throwaway key (Recommended)" | The test is signed with a key in `~/ce_publish_test`; the real key and its version history stay unused | 2026-12-29 | prompt 2026-12-29 |
| R53 | "i need a deploy payload for a new server in the old deployement pipeline style, as a file and script to copy on a flashdrive to a new machine. signing is not tested this run, that will happen after this succeeds" | The test server is carried as an archive with setup scripts. The GitHub pack goes to the client machine only. The owner's signing steps are left out of this run (replaces the `init`/`publish` steps of R52 for it) | 2026-12-29 | chat 2026-12-29 |
| R54 | "after AMP delivery is successful and before signing is tested, the AMP secure invite transfer option is needed, since this will be a whitelist server i want strict control of its users" | Order: delivery test, then secure transfer for whitelisted players only, then signing. How: D39 | 2026-12-29 | chat 2026-12-29 |
| R55 | "the github is public and im not worried about people downloading the files w/o whitelist" | The pack files may be public; the whitelist restricts joining only (narrows R54's download restriction; agent reading: the pinned invite of R20 is still wanted) | 2026-12-29 | chat 2026-12-29 |
| R56 | D39 "id like to go the custom automodpack version route for now, the bug was reported and the official version will be used when updated" | Players' starter zip carries rc.11 with two classes patched (`client_fix` in `tools/player_pack/settings.json`); GitHub Pages stays the host. Publishing and the server use the official jar. When an official version downloads from GitHub Pages: move the pin, delete the `client_fix` block (replaces the "stock jar" part of R33 for the client) | 2026-12-29 | chat 2026-12-29 |
| R57 | "build out the update signing mechanism on this machine" | Signing gets a key check, backup and restore, and the test pack signed with the real key on the test history | 2026-12-29 | chat 2026-12-29 |
| R58 | "the server update mechanism needs more design work before implementing" | Nothing is built for server updates, AutoModpack in the `build_deploy.py` payload included, until D40 to D44 are answered | 2026-12-29 | chat 2026-12-29 |
| R59 | "1.4.0 content, on server and client side, is on hold until i determine content is finished in a later session" | The 1.4.0 trial and everything after it wait for the owner's word | 2026-12-29 | chat 2026-12-29 |
| R60 | "build the default keybind system to pass keybinds on install and updates to the client and set a test of swapping sprint and crouch" | The pack can ship default keybinds from a list (section below); the list for real players stays empty until the keys are assigned (`releases #4`) | 2026-12-29 | chat 2026-12-29 |
| R61 | "the amp invite will be tested after signing is built and tested" | Order: update test, real key, invite | 2026-12-29 | chat 2026-12-29 |
| R62 | "clear any keybind work done, this will wait until later in the deploy pipeline" | Keybind lists, tests and the published swap removed (replaces R60); `releases #4` waits | 2026-12-29 | chat 2026-12-29 |
| R63 | "further testing also waits until server update pipeline is established" | The in-game signing and invite tests wait for server updates (changes the time of R61, not its order) | 2026-12-29 | chat 2026-12-29 |
| R64 | "server init can be a manual script (only done a few times), but id like updates to be applied with little to no effort" | Setup by script; updates by command or schedule | 2026-12-29 | chat 2026-12-29 |
| R65 | "a command in the server cmd or from admins in chat should look for an update, apply and reboot, and rollback to the old update if the update fails, new game crashes on start, or the game crashes shortly after the update" | One command for console and admins, with automatic rollback in these three cases | 2026-12-29 | chat 2026-12-29 |
| R66 | "worlds should always be backed up before any of these actions, and backups around updates kept for longer" | World backup before every update; own, longer retention | 2026-12-29 | chat 2026-12-29 |
| R67 | "the server should ultimately reach out to github for its updates" | Answers D40: the server fetches updates itself, from GitHub | 2026-12-29 | chat 2026-12-29 |
| R68 | "a schedule for update checking should be configurable, for example checking every day at midnight" | Check times are a setting | 2026-12-29 | chat 2026-12-29 |
| R69 | "id also like scheduled restarts and actions based on resources monitoring (restart after sustained load, kick players/disable features before they cause bigger issues" | Scheduled restarts and a load guard are part of the design | 2026-12-29 | chat 2026-12-29 |
| R70 | "investigate what resources exist for completing these actions already, and determine what needs to be implemented by the pack" | Investigation and design only; nothing is built until the open decisions are answered | 2026-12-29 | chat 2026-12-29 |
| R71 | D41 "players get new version after joining updated server for the first time" | The server decides the version by the address it names at join; no GitHub token for that (design 3.3, D50) | 2026-12-29 | chat 2026-12-29 |
| R72 | D42 "use the same signed source for both updates, the client/server mod split should be integrated to update both appropriately" | One signed publish for both; the server list carries the side of every file | 2026-12-29 | chat 2026-12-29 |
| R73 | D43 "id like play since updates that crash to be saved in case the fix is minor and the world progress can be restored, but dont restore this way by default" | Rollback puts the old world back and sets the newer one aside; a command restores it, never by itself | 2026-12-29 | chat 2026-12-29 |
| R74 | D46 "load lowering should only be worked on after live server testing with simulated loads can determine what near crashes and failure states look like" | Load guard pinned (`releases #16`) | 2026-12-29 | chat 2026-12-29 |
| R75 | D47 "investigate selectively kicking players that are causing high load during high server load times ... and to identify anomolies in loads by players ... also pinned until simulated loads on real server" | Load per player and selective kick: investigation pinned (`releases #17`) | 2026-12-29 | chat 2026-12-29 |
| R76 | D49 "browser only server updates are dropped in manually" | The check names the file; the owner puts it on the server | 2026-12-29 | chat 2026-12-29 |
| R77 | D44 "rec" | Updates carry the AutoModpack jar; its settings, whitelist and online mode are left alone, except the pack address | 2026-12-29 | chat 2026-12-29 |
| R78 | D45 "rec" | A scheduled check installs by itself: warn players, count down 10 minutes, update | 2026-12-29 | chat 2026-12-29 |
| R79 | D48 "rec" | Update backups: the newest 5 and everything under 30 days, in their own folder | 2026-12-29 | chat 2026-12-29 |
| R80 | D50 "use the version folders, keep newest 3 versions on the site" | One GitHub site with a folder per version; the server names the folder it runs. Players keep our patched AutoModpack jar until it can do this itself (narrows R56) | 2026-12-29 | chat 2026-12-29 |
| R81 | D51 "use the version folders, keep newest 3 versions on the site" | Publishing keeps the newest 3 versions and removes older ones with the files only they used | 2026-12-29 | chat 2026-12-29 |
| R82 | "id like to test amps defaul secure invite this test as well" | `/automodpack invite` on the test server joins the in-game tests, with the throwaway key only (design_server_updates.md section 8, tests 6 and 7); the real key stays off the server | 2026-12-29 | chat 2026-12-29 |
| R83 | "existing world settings skip is fine, this is a one time issue and i will manually tweaks whats needs to be" | Setup keeps skipping the world's config files when no world is there; the owner adjusts the moved world by hand | 2026-12-30 | chat 2026-12-30 |
| R84 | "memory should be 6gb on clients. server memory shouldnt be touched, resource options are optimized for the current machine" | Starter zip stays at 6 GB. The real server setup writes no memory value of its own; the owner carries memory and Java options over from the present server | 2026-12-30 | chat 2026-12-30 |
| R85 | "clearing the test site will be a first step in publishing the 1.4.0 pack to to github, and all test versions will be removed" | First step of the 1.4.0 publish: every test version, test file and test starter zip leaves the site | 2026-12-30 | chat 2026-12-30 |
| R86 | "use the custom built start script, and strip down the server of files it doesnt need or systems it doesnt use (give me a breakdown first)" | `start.sh` / `start.bat` are the only start scripts of a new server. What else leaves the server list waits for the owner's answer to the breakdown | 2026-12-30 | chat 2026-12-30 |
| R87 | "the 1.4.0 finished decision will come after 1.4.0+ testing" | 1.4.0 is staged and published only after the owner says so, after the 1.4.0+ tests (adds to R42) | 2026-12-30 | chat 2026-12-30 |
| R88 | "remove the client art and scripts, unneeded launchserver, any windows scripts" | The server list leaves out `client` files of `kubejs/`, `LaunchServer` and every Windows script; the setup folder is for Linux only (answers R86). Chat tips stay, because the server sends them | 2026-12-30 | chat 2026-12-30 |
| R89 | "set simple backups freq and storage count as update knobs, these will be tuned soon on the real server" | `world.backups.every`, `world.backups.keep` and `world.backups.space` in the launcher's settings, with the pack's values as the start | 2026-12-30 | chat 2026-12-30 |
| R90 | "dh needs a server pregen and optimization evaluation"; "chunky will be used once on the real server [...] and chunky removed"; "investigate developing a light tool to generate previews of seed biome/height generation" | Own plan: [plan_server_world.md](plan_server_world.md). Distant Horizons stays on the server; Chunky leaves the pack after the one use | 2026-12-30 | chat 2026-12-30 |
| R91 | "world edit is enabled" | WorldEdit stays on the server | 2026-12-30 | chat 2026-12-30 |
| R92 | "server assume at least 100gigs will be availible for backups" | `world.backups.space` starts at 80 GB, the other 20 GB are for update backups; whole copies stay (answers SWR-D4) | 2026-12-30 | chat 2026-12-30 |
| R93 | "move our patch to rc12 with just the version change. the invite will be built here" | AutoModpack 5.0.0-rc.12 everywhere; players get it with only the version-folder change (rc.12 has the GitHub Pages and GameMode fixes; narrows R80). Invites come from `publish_pack.py invite`, not `/automodpack invite` on the server | 2026-12-30 | chat 2026-12-30 |
| R94 | "testing this and the 2 bugfixes are the first and highest priority tasks for the deploy pipeline" | PR #607 and the two rc.12 fixes are tested before other pipeline work | 2026-12-30 | chat 2026-12-30 |
| R95 | "id like 1 to be implemented, id also like 2 implemented. the server updating chat line should encourage players to leave the game near shutdown and rejoin ... or to wait until the server restarts" | Joiners are told the new version from the last minute of the countdown and while it is checked, then refused until it has passed (changes R71). Last chance line: "server updating in 60 seconds, leave and rejoin now to predownload update" | 2026-12-30 | chat 2026-12-30 |
| R96 | "id like the next update built and test to cover updating every value ive layed out as updatable including keybinds and configs, as well as the early downloading" | One test update changes every updatable kind of value (brings keybinds back into testing, R62) | 2026-12-30 | chat 2026-12-30 |
| R97 | "keep every old version of the pack on the git site" | Replaces R81: publishing removes nothing from the site; at 950 MB it stops and the owner decides | 2026-12-31 | chat 2026-12-31 |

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
| 6 | `releases #11` | agent | 2026-12-29 | offline 31/31 (`tools/test_publish_pack.sh`), rehearsal without push | the owner runs `init`; a version staged with `build_deploy.py` |
| 7 | `releases #10` | agent | 2026-12-29 | built, not imported | placeholder: memory (`releases #12`) |
| 8 | `releases #9` | agent | no | not run | trial on a throwaway server and client with the real signed 1.4.0; needs all 1.4.0 content complete (R42) |
| 9 | `releases #9` | owner / one player | no | not run | R37 on a player's machine (Windows and Linux); needs step 8 |
| 10 | `releases #5` | agent / owner | no | not run | landing page drafted from the trial's results, owner review (R48); needs step 9; live only after R30 |
| 11 | `releases #5` | owner | no | not run | host chosen, the world moved (R44), server set up, invites sent (R38); needs step 10 and the memory value (R47) |

## Running changes

- 2026-12-31: a fresh import failed on join ("could not be acquired"): AutoModpack's `Connection: TE` header makes GitHub close the
  connection after each answer (report above). Reproduced outside the game; a one-line change fixes it. Joining again gets the rest.
- 2026-12-31: rollback by hand, world restore and the update after it passed in the game (`v/test-8`, `v/test-9`); scheduled restart under way.
  Results per test: [design_server_updates.md](design_server_updates.md) section 8.
- 2026-12-31: the site keeps every version (R97). Before, `v/test-8` had removed `v/test-5` while a server on `v/test-7` could still
  roll back to it.
- 2026-12-31: `rollback` and `world restore <name>` take `now` or minutes like the other timed commands (owner: "all serverpack
  options have time configs"). Launcher test 158/158; every form of the chat command checked against the real code without a game.
- 2026-12-31: passed in the game: scheduled update at 00:00 (`v/test-5`), `/serverpack logs`, rollback of a version that cannot start
  (`v/test-6`), `cancel`, early download in the last minute (`v/test-7`).
- 2026-12-30: `v/test-4` joined: all 44 files as published, server and client scripts, config, sprint key, mods and resource packs
  changed; the early download worked during the server's check. Not covered: the 60-second line, a setting changed by the player.
- 2026-12-30: `v/test-5` published: `/serverpack logs` and a new launcher (it takes over when `start.sh` is started again). Launcher
  test 154/154, publish test 61/61; not run in a game. Rollback version built with `--broken` in a trial, not published.
- 2026-12-30: `v/test-4` published for R96: server and client script, Curios config, sprint key, AppleSkin in, Mouse Tweaks out,
  Fancy Beds out. Publish test 60/60; not yet joined. The first join with the PR #607 jar failed on a connection record saved by
  the `-ce4` jar (version folder inside the host name); the record was deleted. Not covered by the publish test: a join with data
  saved by the previous AutoModpack jar.
- 2026-12-30: the owner's test of update 2 (`v/test-2`) worked in game. Early download built in the launcher and Creative Common
  (R95; launcher test 141/141, not in a game). PR #607 is being built from source.
- 2026-12-30: moved to AutoModpack 5.0.0-rc.12 (R93); the client jar is `-ce4`, three classes. Publish test 60/60, launcher test
  134/134; not run in a game. The test pack has to be published again, then the server setup rebuilt.
- 2026-12-29: D50, D51 answered (R80, R81), owner: "start the build". Built: version folders and the signed server list in
  `publish_pack.py`, the patched client jar (four classes), the launcher, the server setup folder. Offline only. Next: the
  in-game command in Creative Common, then the test site and starter zip again in the new layout.
- 2026-12-29: `/serverpack` built into Creative Common; setup, commands, update and rollback pass on a real Forge server with
  the small test pack, and a client joins it. Test site published as `v/test-5`, starter zip test 4, server setup folder
  built. The small test pack now has 23 mods (KubeJS, Rhino and Creative Common added). Next: the owner's tests in
  [design_server_updates.md](design_server_updates.md) section 8, then the signing tests.
- 2026-12-29: folder per version on the one site tried offline with a patched client, works; now recommended in D50; D51 opened.
- 2026-12-29: D50 rewritten: the game server hands out the signed pack, recommended over a second GitHub address.
- 2026-12-29: D44, D45, D48 answered (R77 to R79); D50 got a one-address option.
- 2026-12-29: D41 to D43, D46, D47, D49 answered (R71 to R76), D50 opened. Offline check added: a game follows the address
  the server names, back to an older signed version too (publish test 55/55).
- 2026-12-29: keybind work removed (R62), test site republished without it; server updates investigated and designed
  (R63 to R70), D40 answered, D41 to D44 rewritten, D45 to D49 opened.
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
- 2026-12-28: routes rechecked at the owner's question (docs and ATLauncher source read, nothing built).
  CurseForge's [code and file safety policy](https://support.curseforge.com/support/solutions/articles/9000305672-code-and-file-safety-policy):
  mods fetch JARs at runtime only from the CurseForge or Modrinth API, every address is written in code, no scripts or
  programs fetched. So a CurseForge-published updater reading a GitHub manifest is out, and whether DonorJars' direct CDN
  URLs pass is open (R10). ATLauncher also checks Technic and FTB packs for updates; no FTB submission route found;
  a Technic zip would redistribute every jar in it. packwiz-installer (not a mod, pre-launch command) stays possible.
- 2026-12-28: donor downloads: Modrinth's API needs no key and finds a file by sha1 (one lookup tried), covering 10 of
  the 13 donors.csv jars; the CurseForge API needs a per-developer key that its terms forbid sharing, so the 3
  CurseForge-only jars would be browser downloads. Not built. Also noted: AutoModpack lists 1.19.2 Forge releases
  (5.0.0-rc.11, 2026-12-24), not evaluated. pack/manifest.json: 402 of 423 mods have a CurseForge source; the other 21
  are ours or forks, 3 of them published per release_ledger.csv.

- 2026-12-28: AutoModpack audit written up in [automodpack_audit.md](automodpack_audit.md) (owner: AutoModpack for
  updates, private for now; CurseForge publishing and a built app version later for stable releases).

- 2026-12-28: donor licenses read (jar, Modrinth, license files): an express permission to redistribute only for Ender's
  Delight (MIT). Vinery forbids hosting elsewhere in so many words; Create (assets), Tempad (non-code), Golden Food,
  Miner's (both), Roll, Farming for Blockheads and Farmer's Structures are all rights reserved; Via Romana (RSL) bars
  public hosting; Oceanic Delight says MIT in the jar and ARR on Modrinth. R22 (serve them from the server) stands until
  the owner says otherwise. CurseForge question drafted: [curseforge_moderator_question.md](curseforge_moderator_question.md).
- 2026-12-28: AutoModpack rc.11 looks up every jar or zip on Modrinth and CurseForge wherever it sits
  (`ModpackContentType.needsPlatformLookup`, read, not run), so `upstream/*.jar` with `fallback-downloads = false`
  downloads donors from the official sites into the client's `upstream/` and the server does not send them. Meets R22
  without rehosting. In the releases #9 trial.
- 2026-12-28: starter zip format (ATLauncher source read, not tried): use the MultiMC format (`mmc-pack.json`,
  `instance.cfg`, `.minecraft/`), not the CurseForge one, which carries no memory or Java settings. `instance.cfg`:
  `name`, `iconKey` (png at the zip root), `MaxMemAlloc`, `JVMArgs`, `JavaPath`, and commands, which ATLauncher enables
  without asking (ship none). Imports from a plain URL too, such as a GitHub release asset.
- 2026-12-28: the zip link must name a fixed release tag or asset: `releases/latest/download/` points at whatever this repository released last.
- 2026-12-28: R31 needs code (read, not built): the settings store takes its client config list from
  `pack_config/_player_files.txt` and offers a restore after an update only when `kubejs/pack_version.txt` changes.
  Without both it saves `options.txt` alone and offers only on a fresh install (`releases #13`).
- 2026-12-28: plan reviewed for holes (section "Review for holes"); D21 to D27 opened; AI disclosure added to the three project pages and page_format.md.
- 2026-12-29: D21 to D27 answered (R33 to R39); publishing steps rewritten for static files signed on the owner's machine; Order steps 6 to 10 added.
- 2026-12-29: site repository live with a placeholder page; publish script and starter zip built (steps 6, 7); D28 opened (two resource packs whose copies here match no CurseForge file).
- 2026-12-29: the two resource packs of D28 compared with their CurseForge files: one file differs in each, both on purpose (R40).
- 2026-12-29: D28 answered (R41); license notice added to the published pack.
- 2026-12-29: signing tools and default keybinds built (R57, R60); update published to the test site with the throwaway key
  (1 changed: `options.txt` with the sprint and crouch swap; 1 new: a Curios config). D40 to D44 opened for server
  updates. The leftover name `Copycat Framed Block.zip` (removed 2026-12-28, CF57) is out of the owner's `options.txt`.
- 2026-12-29: fourth join test passed (owner: "success!!"): fresh import of starter zip test 3, signed pack, browser
  files, restart, join; 52 seconds in the world and a normal exit. Same pack without Nock Enough Arrows, so that mod was
  the cause of the drop. Delivery is proven on Linux with the small pack; next in R54's order: an update to an existing
  instance, then the pinned invite with the whitelist on.
- 2026-12-29: third join test (`ce2` jar): delivery worked (browser and folder buttons, 4 manual files verified, restart,
  21 mods loaded), then the client was dropped a second after login. Likely cause, from the jars: Nock Enough Arrows adds
  a recipe book type on the client only ([note](agent_notes/recipe-book-type-desync.md)); the full pack has Creative
  Common's fix, the test pack does not. The mod is out of the test pack (owner); signed update published (1 removed,
  nothing else), server files rebuilt. The next join is also the first update test.
- 2026-12-29: second join test, with the patched jar: the hosted files arrived; 4 CurseForge files wait for the browser,
  and "Open all" and "Open folder" did nothing. Cause: `UriOpener` closes the opener's output at once, and under GameMode
  (ATLauncher's "Enable Feral Gamemode", on here) every started program prints a line first, so `xdg-open` or `gio` dies
  on the closed pipe. Same code on `main`; no issue open. Output now discarded instead (`ce2` jar). With a stand-in
  `gio`: official jar 1 of 8 opened under GameMode, patched 8 of 8. Starter zip test 3 replaces test 2 on the site.
- 2026-12-29: patched client jar built (R56) by `amp.client_jar`: official jar, one class rebuilt from its patched source,
  hash pinned, notice and changed source inside, version string kept because the client compares it with the server's.
  Tested outside the game: live site 7 of 7 (official jar 0 of 7); 3 to 20 MB files 4 of 4 against a local server that
  compresses as GitHub does. No join yet. Starter zip test 2 is on the site under `starter/`; remove it at the cleanup
  (R30). The owner filed the bug report; its suggested fix leaves the header out, ours names `identity`.
- 2026-12-29: final check: the failure is an AutoModpack client bug. It sends `Accept-Encoding` with a `Range` request and
  compares the `Content-Range` length with the uncompressed size without looking at `Content-Encoding`; RFC 9110 section
  14.1.2 counts ranges in compressed bytes, so GitHub's answer is valid. Built from source, `main` (`0eb0206`) fails 7 of
  7 hosted files; the same source without `Accept-Encoding` on ranged requests gets 7 of 7 with the right sha1. The patch
  is two lines in `Connection.objectHeaders`. Bug report drafted for the owner to file. GitHub Pages has no way to turn
  compression off (no setting, no custom headers, type picked by file extension, and AutoModpack's names have none).
- 2026-12-29: web search. No AutoModpack issue about compression is open. Candidate: Cloudflare Pages built from the
  GitHub repository. Its docs: `application/octet-stream` is not among the compressed types, `Cache-Control: no-transform`
  stops compression, 25 MiB per file, 20,000 files (our largest hosted file is 9 MiB). Not tried.
- 2026-12-29: looked for a way round it. No client setting or system property controls the compression offer, and the
  50 commits on AutoModpack `main` since rc.11 do not change it. Ranged and open-ended file requests offer `zstd,gzip`;
  the small whole-file request does not, and through it a hosted jar came from GitHub Pages with the right sha1. So a
  client jar that never offers compression for files would work; stock rc.11 does not.
- 2026-12-29: first join test. The client read the signed pack from the site and accepted its signature, the Modrinth
  and CurseForge matches resolved, and all 7 files hosted on the site failed (`REMOTE_SOURCE`). Reproduced with
  AutoModpack's own client: GitHub Pages sends `/objects/<sha1>` gzip-compressed, ranges included (76,333 bytes served
  as 69,053), and rc.11 stops with `ObjectSizeMismatchException`. GitHub Pages cannot serve the pack files as planned
  (R34). `publish_pack.py verify` asked for no compression, so it passed.
- 2026-12-29: small test pack published to the site with a throwaway key kept in `~/ce_publish_test` until testing ends
  (39 entries, 7 files on the site; live site verified). No join yet. R54 recorded, D39 opened.
- 2026-12-29: server payload changed to the flash-drive form (R53).
- 2026-12-29: test server payload and `--list` publishing built (R51, R52).
- 2026-12-29: small test pack planned (section above); D37, D38 opened. Starter zip release `starter-test-1` published by
  the owner; its download matches the built zip.
- 2026-12-29: owner asked for an import test up to AutoModpack before the 1.4.0 content is complete (starter zip only, no signed pack).
  The zip goes up as pre-release `starter-test-1` of this repository (R29); this machine has no GitHub login for releases,
  so the owner uploads it. AutoModpack credit and source link added to the zip's `licenses.txt`.
- 2026-12-29: D29 to D36 answered (R43 to R50); the card art is in the starter zip, previews in
  `renders/starter_card_2026-12-29/`.
- 2026-12-29: signing key created by the owner; R42 (trial with the real 1.4.0); D29 to D36 opened from a pass over the open points.
