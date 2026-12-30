<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Server updates, restarts and load guard (2026-12-29)

**Type:** design doc ([layout.md](todo/layout.md) type d). Nothing here is built. Parent plan:
[plan_update_pipeline.md](plan_update_pipeline.md) (rulings R62 to R79); open questions:
[plan_update_pipeline_decisions.md](plan_update_pipeline_decisions.md). Row: `releases #15`.

## 1. Goal (owner, 2026-12-29)

- First setup of a server may be a manual script. Updates should need little to no effort.
- One command, from the server console or an admin in chat: look for an update, apply it, restart.
- Back to the old version by itself when the update fails, the game crashes on start, or it crashes shortly after.
- The world is always backed up first; backups around updates are kept longer.
- The server gets its updates from GitHub. A configurable schedule checks for them, for example daily at midnight.
- Scheduled restarts, and actions on load before the server goes down: restart after sustained load, kick players,
  switch features off.

## 2. What exists

| Need | Found | Verdict |
|---|---|---|
| Update, health check, rollback | [packctl](https://github.com/sennecools/packctl) (MIT, pre-1.0): staged update and rollback; no world backup, health check, schedule or GitHub source. [beaconsync](https://github.com/RealDoc06/beaconsync) (MIT, alpha): backup and rollback, but its own hub and a Fabric-only companion | None fits; both are young projects. Used as patterns |
| The same in a script | [Minecraft_moded pull request 172](https://github.com/limanov7kiy/Minecraft_moded/pull/172): the server follows a git tag, copies first, puts back on an error | Closest pattern; no crash check after start |
| Panels | Pterodactyl, Pelican, Crafty, CubeCoders AMP: schedules, backups, restart after a crash | None documents a signed pack update with rollback. Our launcher has to run under one, not need one |
| World backups while playing | Simple Backups, already in the pack: every 120 minutes, newest 10, 25 GB | Stays for that. It cannot keep one backup longer or report that one is finished, so update backups are separate |
| Scheduled and load restarts | [Auto Restart](https://www.curseforge.com/minecraft/mc-mods/auto-restart) 2.0.1 (2022, All Rights Reserved): times with warnings, low TPS restart | Would work, but something outside still has to start the server again, and that part can do the schedule too |
| Lower load by itself | [ServerCore](https://github.com/Wesley1808/ServerCore) 1.3.6 (2024): lowers random-tick distance, simulation distance, view distance and mob cap when a tick takes over 35 ms; off by default. Its jar changes about 60 game classes (villagers, mob AI range, spawning, chunk ticking) | Good idea, wide overlap with our own changes; decided after the load tests |
| | Adaptive Performance Tweaks 11.6.1 (2026, MIT): limits items, spawns and game rules by load, no mixins | The same |
| Kick by load | No 1.19.2 Forge mod found | Ours |
| Diagnosis | `perf/report.sh` and the always-on recording, already in the pack | Used by the launcher after each crash |

`LaunchServer.sh` starts the game once and then waits for a key. `apply.sh` checks, removes and copies files, but has no
backup and no way back.

**A crash cannot be read from the exit code.** After a crash in the tick loop, 1.19.2 runs its normal shutdown and sets no
error code (read in the game's classes; only the watchdog calls `System.exit`). The launcher looks for a stop it did not
ask for, a new file in `crash-reports/`, and a server that stops answering.

## 3. Design

Three parts. The first must be outside the game: a mod cannot restart or roll back a game that crashed.

| Part | Where | Job |
|---|---|---|
| Launcher | Small Java program, started by `LaunchServer.sh` in place of the game | Starts and watches the game; checks, downloads, backs up, applies, rolls back; schedules |
| Server command and load guard | Creative Common | `/serverpack`, warnings to players, load measurements and actions |
| Publishing | `tools/publish_pack.py` and a job in the site repository | Gives players the new version when the server is ready for it |

Java because every server has it, it runs on Debian and Windows, under a panel or a system service, and AutoModpack's own
signature check can be reused. A system service (`Restart=always`) then only has to keep the launcher running.

### 3.1 One source for server and players

The published site already lists nearly every file a server needs: the only server-only category in `build_deploy.py` is
nine files (`LaunchServer`, `perf/`), which are public in this repository. So there is no second payload:

- `publish_pack.py` adds one signed server list: path, checksum, and server, client or both, from the same tables as
  today's payload (`mod_sides.md`, `CATEGORIES`). The server skips client files; players never get the nine.
  The list and the player pack come from one publish, so the two sides cannot drift apart.
- The launcher has the signing key's fingerprint from the setup script and refuses any list not signed by it.
- Of the 380 server mods, 243 can come from Modrinth and 115 from CurseForge (nine of them only through a browser); 22 are our own,
  from the site.
- Those nine (plan section "CurseForge route") cannot be fetched by a program. They are already on a set-up server. When one changes, the check names the file and stops before anything is touched;
  the owner drops the file into a folder on the server and the update goes on (R76).

### 3.2 An update, step by step

| # | Step | If it fails |
|---|---|---|
| 1 | Check the signed list; compare versions | Nothing happened; admins are told |
| 2 | Download everything into a side folder while the game runs; compare checksums; check disk space for the backup | Same |
| 3 | Warn players, count down, stop the game, wait until it has really ended | The game did not end: no files are touched, admins are told |
| 4 | Copy the world, configs and every file about to change; compare the copy | Start the old version again |
| 5 | Remove files the pack dropped, copy the new ones, name the new pack address to players (3.3). Never touched: world, whitelist, ops, `server.properties`, `automodpack/server.toml` (except that address) | Put the copy back, start the old version |
| 6 | Start with joins closed; passed when the game reports it is done and answers for 2 minutes | Put files **and world** back, start the old version. Nobody has joined yet, so nothing is lost |
| 7 | Open joins; watch for 30 minutes | A crash in this time: old files and the world from before the update; the newer world is set aside (R73) |

After a rollback the version is marked bad, so the schedule does not try it again. The broken world and logs are kept
aside, and `perf/report.sh` collects the crash. If the old version does not start either, the launcher stops trying and
keeps everything as it is.

**Getting the set-aside world back (R73).** Never by itself. When a small fix is out and running, `/serverpack world
restore` puts the set-aside world in place: it backs up the current world, stops, swaps and starts, with the same crash
watch. The two worlds cannot be merged, so play on the old version since the rollback is then in the backup only.

### 3.3 When players get it (R71)

Players get a version when they first join a server that runs it. The server says at every join where its pack is
(`advertised-host` in `automodpack/server.toml`), and the player's game remembers that address for its check at start. So
two public addresses are enough, and the server picks between them:

1. The owner publishes and signs as now. The files go to the address the server is **not** using.
2. The server checks both addresses and finds the newer version. With the update the launcher sets that
   address in `server.toml`. Nothing on GitHub changes.
3. A player's game starts with the version of the server it last joined, gets the new one at the next join, and restarts.
4. After a rollback the server names the old address again, whose files were never touched.

The server only reads public files, so it needs no GitHub token. An earlier draft had one site with one live version;
switching that version means changing the site, and that is what needed a token.

- Checked offline (`tools/test_publish_pack.sh`, 2026-12-29, AutoModpack's own client code): one game sent to the old, new,
  old and new address takes the matching signed version each time. This covers the signed list, not installing the files.
- AutoModpack needs the files at the root of an address, and a GitHub account has one such address. The second one comes
  from a free GitHub organization or another host (D50). The whole pack is about 51 MB on the site.
- `publish_pack.py` has to know which address is in use: it asks the server, or the owner when the server is not reachable.
- If a third version is published before the server took the second, it replaces the second. A player who last joined on
  the first version may then get the third at start and go back to the server's version at the join: one extra restart.

**Now recommended instead of two addresses (D50 a): one site with a folder per version.**

- `v/<version>/` holds `head`, `head.sig` and `journal`; `objects/` is shared, since files are named by their content. A
  second version costs only its changed files. The newest 3 versions stay (D51).
- The server names `saintalfonzo.github.io/v/<version>`. The unpatched client refuses a folder there, so players need the
  patched jar: `AddressHelpers` accepts a folder, `LaneConnector` connects without it, `Connection` puts it before the
  three list names.
- Tried 2026-12-29 outside the project, with AutoModpack's client code and two signed versions on one local site: old,
  new, old, new each gave the right list and files. Not tried: in the game, from GitHub, with the real server naming the
  folder.
- The other route is the launcher handing the pack out from the server itself (D50 b).

### 3.4 Command and schedule

`/serverpack` for the console and permission level 4: `check`, `update [now|minutes]`, `cancel`, `rollback`,
`restart [minutes]`, `status`, `world list`, `world restore`. It writes a request file that the launcher reads; without the launcher it says so.

One settings file for the launcher: check times, restart times, warning times, what a scheduled check may do (default: install, R78), backup
limits (R79). Three crashes within 30 minutes outside an update leave the server stopped.

### 3.5 Load guard (pinned, R74, R75)

Waits for tests with simulated load on the real server, which have to show what trouble looks like before a crash. The
levels below are a first idea, not a plan (`releases #16`). The launcher restarting a server that does not answer is not part of this wait.

Measured every few seconds, acted on only when it lasts: average tick time, memory still used after a cleanup, free disk
space. The numbers are guesses until then.

| Level | When (start value) | Action |
|---|---|---|
| 1 | Tick over 50 ms for 1 minute | Simulation distance, then view distance, down in steps; the settings' list of commands runs, for example `chunky pause` |
| 2 | Still over 50 ms after 3 minutes, or memory over 90 % | No new joins except admins; idle players are kicked; admins are told |
| 3 | Over 100 ms for 5 minutes, or memory over 95 % | Save, warn, restart in 2 minutes |
| Outside | No answer for 3 minutes | The launcher collects a report, ends the process and starts it again |

Low disk space stops backups from failing silently: admins are told, and updates are refused. Each level steps back when
the load has been normal for 5 minutes. After two load restarts within an hour the guard stops restarting and tells
admins, since a restart does not help then.

**Finding and kicking the player who causes the load (R75, `releases #17`, pinned too).** Meant for destructive bugs, and to
spot unusual load per player early. To find out in the load tests:

- Which cost can be tied to a player: ticking entities and block entities in the chunks only that player keeps loaded, new
  chunks generated, packets and commands sent. Shared bases and machines left running have no single owner.
- Whether a kick helps: it unloads the player's chunks, but not force-loaded ones, and the bug may start again at the next
  join, so a kick may need a short join block and a note of the place for admins.
- What normal looks like, per player, so that a report can name what is unusual without kicking anyone.

## 4. What the pack has to build

| Part | Work | Tested without the game |
|---|---|---|
| A | Launcher: start, watch, schedule, update, backup, rollback; setup script adds it | Yes, against a stand-in program that starts, hangs or crashes on request |
| B | `publish_pack.py`: signed server list, two addresses | Yes, on the test site with the throwaway key |
| C | Creative Common: `/serverpack`, warnings | Partly |
| D | Creative Common: load guard, load per player | Pinned until the load tests |

Order: B, A, C, then one live run on a test server when the owner says so. D waits for the load tests.
The signing and invite tests of the plan follow (R63).

## 5. Agent defaults (say so to change one)

- The first start after an update has 15 minutes before it counts as failed.
- Players see warnings at 10, 5 and 1 minutes and at 10 seconds.
- An update backup that does not fit on the disk stops the update; old update backups are never deleted to make room.
- The launcher replaces itself only at its next start.
- `apply.sh` stays for the last hand-copied update (R43).

## 6. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| R62 to R79 | Goal in section 1; exact words in the plan's rulings table | owner | 2026-12-29 |
| D50, D51 | Open, in the decisions file | owner | |
