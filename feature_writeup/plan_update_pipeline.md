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

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|

## Running changes

- 2026-12-13: investigation above written; no code.
- 2026-12-13: CurseForge route checked (R1); donor jars are the blocker (decision D5).
- 2026-12-13: donor fetch script built and tested headless (R2); R3, R4 recorded.
