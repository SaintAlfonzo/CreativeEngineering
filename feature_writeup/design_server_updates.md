<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Server updates, restarts and load guard (2026-12-29)

**Type:** design doc ([layout.md](todo/layout.md) type d). Parent plan:
[plan_update_pipeline.md](plan_update_pipeline.md) (rulings R62 to R81, R97). Row with the status: `releases #15`. How the
built parts work: section 7.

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
| World backups while playing | Simple Backups, already in the pack: every 120 minutes, newest 10, 25 GB | Stays for that; the launcher sets its times and limits (R89). It cannot keep one backup longer or report that one is finished, so update backups are separate |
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
| Launcher | Small Java program, started by `start.sh` in place of the game | Starts and watches the game; checks, downloads, backs up, applies, rolls back; schedules |
| Server command and load guard | Creative Common | `/serverpack`, warnings to players, load measurements and actions |
| Publishing | `tools/publish_pack.py` and a job in the site repository | Gives players the new version when the server is ready for it |

Java because every server has it, it runs under a panel or a system service, and AutoModpack's own
signature check can be reused. A system service (`Restart=always`) then only has to keep the launcher running.

### 3.1 One source for server and players

The published site already lists nearly every file a server needs: the only server-only category in `build_deploy.py` is
the `server/` folder (`perf/`), which is public in this repository. So there is no second payload:

- `publish_pack.py` adds one signed server list: path, checksum and source of every server file, from the same tables as
  the payload (`mod_sides.md`, `CATEGORIES`). It is a file of the player pack (`kubejs/pack_server_files.json`), so the
  pack's signature covers it and the two sides cannot drift apart. Players get the list, never the server-only files.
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
(`advertised-host` in `automodpack/server.toml`), and the player's game remembers that address for its check at start.

One site with a folder per version (R80); every version stays (R97):

- `v/<version>-<number>/` holds the signed documents `head`, `head.sig` and `journal`; `v/index.json` lists the folders,
  newest first. `objects/` is shared, since files are named by their content, so a version costs only its changed files.
- The launcher takes the newest folder and names it to players with the update: `saintalfonzo.github.io/v/1.4.0-12`.
  After a rollback it names the old one again. Nothing on GitHub changes, and the server needs no token.
- A server can run or go back to any version however many were published since, and new players can still install it.
- GitHub Pages allows 1 GB per site. Each publish prints the size; past 950 MB it stops before pushing.
- AutoModpack itself refuses a folder in the address, so players need our patched jar: `AddressHelpers` accepts a folder,
  `LaneConnector` connects without it, `Connection` puts it before the three list names. Players return to the official
  jar (R56) once it can do this. The server runs the official jar.

### 3.4 Command and schedule

`/serverpack` for the console and permission level 4: `check`, `update`, `rollback`, `restart`, `stop`,
`world restore <name>`, `cancel`, `status`, `logs [name]`, `world list`. The first five after `check` take `now` or a number of
minutes at the end; without one, `stop` is at once and the others wait for the longest warning time (10 minutes). It writes a request file that the launcher reads; without the launcher it says so.

`logs` saves the logs of the last day in one zip in `updater/logs/`, with addresses, player names, ids and tokens masked
(the files and masks of `tools/collect_amp_logs.py`). With the server stopped: `java -jar updater/launcher.jar --logs <name>`.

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
| B | `publish_pack.py`: signed server list, a folder per version | Yes, on the test site with the throwaway key |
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
| R80 | A folder per version on the one site | owner | 2026-12-29 |
| R84, R86, R88, R89 | No memory value of ours; `start.sh` only; no client files or Windows scripts; world backup times in the launcher's settings | owner | 2026-12-30 |
| R97 | Every version stays on the site (replaces R81, the newest 3) | owner | 2026-12-31 |

## 7. How the built parts work

**Publishing** ([publish_pack.py](../tools/publish_pack.py)): each server file in the list is hosted by the site, has a
Modrinth or CurseForge download address, or is marked as put in by hand (`browser_only` in
[settings.json](../tools/player_pack/settings.json), and jars that arrived through the browser). Not in the list (R88):

- `kubejs/` files of the class `client` in `build_deploy.py` (textures, sounds, texts, client scripts). The chat tips are
  the exception, because the server sends them.
- What `server_leave_out` in settings.json names: `LaunchServer`, the Windows scripts in `perf/`.

The 1.4.0 working tree gives 2,050 files and 529 MB for the server (2,924 and 584 MB before), of which the 379 mods are 507 MB.
Client-only mods were never in it.

**Launcher** ([tools/server_launcher/](../tools/server_launcher)): Java 17, started by `start.sh`
with the game's start command after it. Everything of its own is in `updater/`:

| Name | What it is |
|---|---|
| `settings.properties` | Site, key fingerprint, memory, check and restart times, warnings, backup limits; every setting explained in the file. Read again at every start of the game; a file with a mistake is reported and the settings from before stay |
| `state.json` | The installed version and the step an update is in, so a power cut in the middle is finished or undone at the next start |
| `drop/` | Files that have to be put in by hand (R76) |
| `backups/`, `set_aside/` | Files and world from before an update; worlds put aside by a rollback |
| `launcher-next.jar` | A newer launcher; the start script swaps it in |
| `launcher.log` | What it did |

- Console: `serverpack check`, `update [now|minutes]`, `cancel`, `rollback [now|minutes]`, `restart [now|minutes]`,
  `stop [now|minutes]`, `status`, `logs [name]`, `world list`, `world restore <name> [now|minutes]`.
- Exit codes: 0 stopped by a command, 3 gave up, 1 could not start.
- A file an admin edited (`config/`, `defaultconfigs/`, the world's `serverconfig/`) is replaced only when the pack
  changed it.
- World backups: `world.backups.every`, `.keep` and `.space` are written into `config/simplebackups-common.toml` before each
  start. An empty one leaves that file's value. The server gets this file in `config/`, not `pack_config/`, or
  Creative Common would put the pack's values back. Starting values: every 2 hours, the newest 10, 80 GB. The server has at least 100 GB
  for backups (R92); the rest is for the copies made before updates.
- Memory: `memory=` in the settings, or an `-Xmx` line in `user_jvm_args.txt`. With neither the game is not started. Other Java
  options are the owner's, in `user_jvm_args.txt`; no update touches it.
- The newest 3 recordings in `perf/exit/` stay.
- A crash is a crash line in the console, a new crash report, or a game that ended without being told to. Only the start
  of a console message counts, so players cannot fake one with chat or `/me`.

**New server** ([build_server_setup.py](../tools/build_server_setup.py) `--home <publishing folder>`): writes a folder with
`setup.sh`, a readme and an archive: Forge, the launcher, its settings, AutoModpack's `server.toml` and the
mods no program may download. Linux only. For the real pack `memory=` is empty and `user_jvm_args.txt` holds the two options of the
performance recording; the small test pack gets 4 GB. The setup runs `launcher.jar --install`, which fetches the newest signed version. It
needs internet and Java 17 or 21. `ce2-server.service` in the new folder runs it as a system service.

**In the game** (Creative Common, `serverpack/`): `/serverpack` takes the console's words (permission level 4), admins see
what the launcher says, and joins are refused while an update is checked. The game and the launcher talk through files in `updater/`:

| File | Written by | Meaning |
|---|---|---|
| `request.json` | game | `{"command", "by"}`: a `serverpack` command from chat; written under another name and renamed |
| `status.json` | launcher | `installed`, `phase` and the last 20 `messages` (`at` in milliseconds, `text`) for admins |
| `closed` | launcher | While it exists, joins are refused at the first login packet, before AutoModpack hands out the new version |
| `heartbeat` | game | Touched from the main thread every few seconds; too old means the game hangs |

The launcher starts the game with the environment variable `CE_SERVER_LAUNCHER`; a game started without it says that there
is no launcher. A pack without Creative Common has the commands in the console only, joins stay open during the check, and
a hang is noticed only by the game's own watchdog.

**Tests without the game:** `bash tools/test_server_launcher.sh` (a stand-in game that crashes, hangs and ends on
request) and `bash tools/test_publish_pack.sh`.

**With a real server:** `python3 tools/server_launcher/test/real_server.py <empty folder>` sets up a Forge server with the
small test pack from a local site and goes through commands, an update and the rollback of a version that cannot start.
It starts the game, so only in a run the owner asked for.

## 8. Tests in the game (owner)

On the test server and the `Test` client, with the throwaway key. The agent publishes the versions.

Results up to 2026-12-31 17:39, from the owner's reports and the logs of client and server. The logs hold 14 server starts: 13 of good
versions, whose only error is the missing `server.properties` of a new server's first start, and the broken `test-6`.

| Test | Do | Passes when | Result |
|---|---|---|---|
| 1 New server | Run the setup script from `~/ce_publish_dummy/out/server_setup/` in a new folder, start `start.sh`, `/op` yourself | The server starts; `/serverpack status` in chat gets an answer | Passed 2026-12-30: installed `test-3`, `status` answered |
| 2 Join | Import the new starter zip, join with the invite | The pack downloads; after the restart you are in the world | Passed 2026-12-30 with a fresh import; the 3 blocked files were already in `Downloads`. Again 2026-12-31: the first try lost 3 files (below), the second passed, with the 3 blocked files fetched in the browser under GameMode |
| 3 Update | After a new version is published: `/serverpack update now`, stay online | You are disconnected; joining is refused for about 2 minutes; then your game downloads the new version | Passed 2026-12-30 (`test-4`): joins refused until the check was over, about 2 minutes after the start |
| 4 Rollback | After a broken version is published: `/serverpack update now` | The server comes back by itself on the version before, with the world, and says so in chat | Passed 2026-12-31 (`test-6`): back in on `test-5` 54 seconds after the stop |
| 5 By itself | Set `update.check` and `restart.at` in `updater/settings.properties` a few minutes ahead, `serverpack restart now` | Warnings appear in chat; the update and the restart happen | Update passed 2026-12-31 (`test-5`): countdown from 00:00, stopped 00:10, checked 00:12. Scheduled restart passed 2026-12-31: warnings from 18:00, stopped 18:10, joined again 18:10:51 |
| 6 Foreign key | Start the server as set up, run `/automodpack invite <address>`, put what it prints into Edit Server, join | The game shows "Server identity mismatch" and downloads nothing: the server made its own key, the pack is signed by ours | Not run |
| 7 AutoModpack's own invite | Stop the server, copy `~/ce_publish_dummy/out/invite_test/signing-key` to `automodpack/credentials/signing-key`, start, run the command again, put the result into Edit Server, join | The command prints the same line as `publish_pack.py invite`; the pack syncs | Not run |
| 8 Early download | After a new version is published: `/serverpack update 2`; at the 60-second line leave and rejoin | The game downloads the version while the old one still runs; you are turned away until the server is back | Passed: during the check 2026-12-30 (`test-4`), at the 60-second line 2026-12-31 (`test-7`) |
| 9 Logs | `/serverpack logs test`, then stop the server and run `java -jar updater/launcher.jar --logs stopped` | Chat names the zip in `updater/logs/`; both open, without player names or addresses | Chat passed 2026-12-31: 17 files, name and addresses masked. With the server stopped: passed 2026-12-31, 30 files, nothing unmasked found |
| 10 Cancel | `/serverpack restart 5`, then `/serverpack cancel` | Chat says "canceled" and the server keeps running | Passed 2026-12-31 |
| 11 Rollback by hand | After an update, place a few blocks, then `/serverpack rollback now` | The server runs the version before, with its world: the blocks are gone | Passed 2026-12-31 (`test-9` to `test-8`) |
| 12 World restore | After test 11: `/serverpack world list`, then `/serverpack world restore <name> now` | The blocks are back, the version stays | Passed 2026-12-31 on `test-8`; an unknown name was refused; `update now` to `test-9` afterwards worked |
| 13 New launcher | After an update that brings one: `/serverpack stop`, then start `start.sh` | The new launcher runs | Passed 2026-12-31: `world restore <name> now` needs the launcher of `test-8` |
| 14 Fresh import with the header fix | Import `starter/CreativeEngineering2-starter-keepalive.zip` from the site as a new instance, move the three browser files out of Downloads, join with the invite | All 44 files arrive in one join: the 41 automatic ones without an error, then the browser screen for three; the log says "0 retried" | Passed 2026-12-31 21:30: 41 files in 1.3 s, 0 retried, 1 connection; the three browser files through "Open all" and "Open folder"; joined after the restart |

Test 4: the agent publishes with `--broken` (a mod no server starts with; players' games do), only once the version before it
runs, since the server always takes the newest.

Tests 6 and 7 are for the throwaway key only (R82). The real key never goes on the server: whoever takes over the server could
then sign code for every player.

**Found in these tests**

- A saved pack address from the older patched AutoModpack jar stopped the first join ("non-LDH ASCII characters"). Deleting the
  game's saved connection fixed it. Only games that had joined with the older jar can have one.
- `rollback` and `world restore` took no time in chat: fixed in `test-8`.
- The site kept three versions, so `test-8` removed `test-5` while a rollback from `test-7` still led to it. Every version stays since
  `test-9` (R97).
- Two fresh imports (2026-12-31, 17:46 and 20:39) lost three and four files and stopped: AutoModpack's requests make GitHub close the
  connection after each answer. Fixed in the players' jar (R98), test 14 passed; cause, proof and report in [automodpack_replies.md](automodpack_replies.md).
- AutoModpack calls a data folder set to `automodpack/data` "leftovers from an older AutoModpack" and says deleting it is safe, though
  it is the folder in use: `StorageLeftovers` only knows a data folder that is the `automodpack` folder itself. Only test clients with
  `-Dautomodpack.data.root=automodpack/data` see it. Same on `main` on 2026-12-31; not reported yet.

**Not covered**

- Tests 6 and 7.
- A keybind or setting the player changed: whether an update leaves it alone (`releases #21`).
- A broken version that also stops the players' games (`releases #23`).
- More than one player, Windows, and the whole pack: all of this ran with the small test pack of 44 files.
