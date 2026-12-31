# Scratch testing gotchas

What goes wrong on scratch servers, scratch clients and qrun batches, and what to do instead. Consolidated
2026-11-16 (plan_process_overhaul.md P2.5): the per-run "Found in rXXXX" sections were merged into the topics below,
with run ids or dates in brackets as provenance. New findings go under the matching topic with "(rXXXX)" provenance
(skill step B5.4), never in a per-run section. A line starting "Enforced:" names the check that now catches it; "partly
checked" means the rule still applies beyond what the tool catches. The queue's own "Setup notes" (config keys,
defaultconfigs, no-player gaps, KubeJS renames) are in
the removed `feature_writeup/testing/scratch_queue.md` under "World groups" (git history:
`git log --diff-filter=D -- feature_writeup/testing/scratch_queue.md`, then `git show <commit>^:<path>`); read both.

## Server prep, jars and mod sets

- `NAME.refmap.json is not in backportedX.jar` from Gradle after an incremental compile: `./gradlew :backportedX:compileJava --rerun
  --offline`, then build again (r1223, Vinery and Vintage).
- A hard-linked srv jar is the same file as the `mods/` jar: an install that overwrites in place (copy2 onto the
  same name) writes into the jar a running scratch server has open, and the next class it loads from it fails with
  NoClassDefFoundError / ClassNotFoundException (r1206ps STRS-18, `performance-and-server #34`, read first as a
  module-visibility bug). `tools/install_jar.py` writes a temp file and renames since 29da74310; the perf suite's
  `eval_server.sh` still hard-links, so a crash naming one of our classes right after a `jar_archive/installed.csv`
  row is this first.
- A non-target own jar whose installed build breaks every boot (r1125pub: Creative Delight's rabbit trap, `Failed to load datapacks`, logged only in debug.log as an NPE in `SimpleJsonResourceReloadListener.prepare`): `OVERRIDEJARS="path"` in the drive's env makes prep_srv.sh copy the last good build over it; `run_captures.py serve --jar PATH` does the same for a client. Keep the jar in the run folder, report the bug, defer the rows that need the new build (r1125pub).

- Enforced: own jars hard-linked or symlinked, own jars changed after prep, jars in srv/mods with no mod_sides.md row:
  `qpin.py` (prep_srv.sh pins real copies and writes OUT/pinned.json; `qrun.py run` refuses on `qpin.py verify`).
  Symptoms seen before the pin: ClassNotFoundException / NoClassDefFoundError in RegisterEvent and "rolling back to
  VANILLA" (parallel `installToMods` during boot), `NoSuchFieldError: ENTITY_TYPE_REGISTRY` (parallel Gradle build
  rewrote a hard-linked jar in place), `NoSuchMethodError` on a Mojang name or ClassNotFoundException mid-load (Gradle's
  `jar` step leaves an un-reobfuscated file), a boot-crashing mixin installed mid-run, Immersive Portals 2.3.7 + Serene
  Seasons' ChunkMap wildcard AT crash at world creation (`MixinChunkMap_C ... cannot reduce visibility`) from an
  unlisted jar (2026-10-21, 2026-10-25, 2026-10-27, 2026-11-01, 2026-11-06, r1102b, r1108hh). Earlier workarounds, now covered by the pin:
  copying dev jars (`COPYDEV=1`, `split_w234.sh`, `drive.sh` decouple), checking jar times before each boot or rerun.
- Never `cp` onto a name that already exists in `srv/mods/` before the pin: those files are hard links to the
  instance's `mods/`, so the copy writes THROUGH into the pack's jar (r1106cbb: prep_srv's swap, stale SWAPS row, `cp -l`
  failed on the existing name, plain `cp` fallback, overwrote `mods/creativecommon-1.1.0.jar`). prep_srv and port_chain
  now `rm -f` the target name first (partly checked: qpin.py pin replaces links with copies after the swaps).
- Server base: libraries + run.sh from `~/.local/share/atlauncher/servers/Minecraft1192withForge` (Forge 43.3.9);
  scratch_server.sh / prep_srv.sh handle it. The old Trash CreEngServer is gone (2026-10-19).
- Mods for the server: every `mods/*.jar` except `client` rows in mod_sides.md; never `server_mods/` (stale).
- Every `*_upstream/` donor folder in the instance root (`ls -d *_upstream`) must be linked into srv/ BEFORE the boot;
  ports that refuse to load without theirs (Vinery, Tempad) fail mod construction. A bundle loads every nested member,
  so a donor is needed for any jar that nests its port, not only the port's own jar (until 2026-11-07 Tempad was nested
  in Compat and a Common + Compat boot failed this way; Tempad is its own jar since then).
- prep_srv's SWAPS table has to follow jar renames: after the 2026-11-04 Common swap the `creativeengineering-*` glob is
  the Engineering jar. Rows pick the newest build jar per project (`newest()`); read the `swap:` lines before booting
  (r1106cbb).
- Power Grid: since 2026-12-10 prep_srv.sh KEEPS the installed `mods/backportedPowerGrid-*.jar` (a 'both' mod_sides.md
  row since 2026-11-16) and prints "power grid: kept ...". Before, it dropped it unless PGJAR named one, and a `qrun.py
  pair` client (which has it) crashed on join with `Registry entry not present: powergrid:thermometer` (r1210pb3).
  PGJAR=<path> replaces it, PGJAR=1 takes the newest build jar, PGJAR=0 boots without it; a pair matrix case that wants
  the mismatch uses `srv_drop`. PGJAR paths resolve against the instance root ("PGJAR NOT FOUND" when missing).
- (r1216s) Donor jars sit in one `upstream/` folder since 2026-12-13 (releases #5), hard-linked into `srv/upstream/`, and
  the game downloads a missing one. A "donor missing" row removes the file there and adds
  `-Dcreativeengineering.donorjars.nofetch=true` to `user_jvm_args.txt` (DNR.qb); `noupstream=NAME` in a mod set does both
  (every jar with NAME in its file name). Remove before you copy: writing through the hard link changes the pack's own jar.
- (r1216s) A drive imports `qmodset.py` and its own code once, at start: a tool fix made while it runs only reaches a
  drive started later (rerun those rows after it ends). Row files (`.qb`) are read per step.
- No server boots without Creative Compat: 8 own jars, Devtools included, declare it mandatory (FML refuses at once)
  (r1116). The full pack cannot boot without Creative Delight (Farmer's Delight is nested in it), so a jar-out row for
  CD, Calendar or Compat belongs on the port chain, not the full pack (r1106spfx).
- A boot-2 `@@prep boot=2: modset ...` switch (qmodset.py) deletes `config/` and `defaultconfigs/` (rmtree) before the
  mod can carry boot-1 edited configs over: the carry-over test reads the defaults (SQ-UPG-06, -09, -11, r1203c; no
  carried-over log line). Overlay instead of replace on that switch, as `update_sim.py` copies over.
- Reduced and chain jar sets are manifests in `tools/scratch_query/modsets/` (qmodset.py; since r1118 R4 B1):
  `@@modset NAME [VARIANT] [+GLOB] [-GLOB] [-@GROUP]` on the section (`@modset` on a row, `@modset none` = full pack)
  and the driver builds the step from it; port_chain.sh, cc_only_srv.sh and cpp_chain_srv.sh are thin wrappers over
  the same build. A set's jars from CEPortTesting or deploy/latest pin without a mod_sides.md row only when its
  manifest sets `unlisted_ok` (OUT/modset.json; owner ruling 3, 2026-11-18). Enforced: `qrun.py lint` E modset and
  the rows-file load (unknown manifest, variant, group or option); `require` / `forbid` fail the build. A `deploy`
  set's release filter drops every jar not in the release except `dev_keep` (default `cdevperfbot-*.jar`: prep_srv.sh's
  perfBot and its `-Dcdevperfbot.out` JVM arg stay); no `@@prep copy` of perfBot (r1118 follow-up, 2026-11-19).
- Never edit a jar in `srv/mods/` in place: the build hard-links the pack's jars (link count in the hundreds), so a
  `zip` or `sed` on it changes the pack's own jar. Write a new file and rename it over the link (`jar_modver.py`).
- A port_chain set without Creative Delight must also drop `kubejsdelight-*.jar` (`-kubejsdelight-*.jar`; r1106cbp).
- The cc_only set must keep the dev perfBot jar (bots) and drop the pack's `kubejs/data/`: that folder holds Terralith
  noise overrides and crashes world creation without Terralith ("unbound value ... density_function") (r1107cco).
  `kubejs = "probes"` keeps only `server_scripts/zz_*_probe.js` and `data/zq`.
- `scratch_server.sh setup` copies the Creative Labels probe (`zz_cl_probe.js`); in a reduced set without Labels it is a
  KubeJS load error that trips `kjsreject error`. Fixed in qmodset.py (not a check): removed in every set without a
  Labels jar (cpp_chain_srv.sh did it since r1114).
- Third-party fix rows: `tools/scratch_query/tpf_srv.sh` builds the srv and writes the Packet Fixer and Debugify configs
  (header there) (r1114).
- Moving Curios out of a full-pack srv takes its hard dependents (Botania and its addons, Charm of Undying, Corpse
  Curios Compat, Elytra Slot, Shulker Box Slot, Simple Hats) plus Wardrobe and Portable Wardrobe, which use Curios
  without declaring it (crash `NoClassDefFoundError ... ICurioItem`); FTB Teams takes FTB Chunks, FTB Quests, Quests
  Additions, FTBQuestsOptimizer. Compute the closure from mods.toml (`mandatory = true`) before booting (r1107tp).
- Removing a mod jar for a boot: use a fresh `level-name` when the world already holds that mod's blocks (r1116).
- A new own jar's `versionRange` on a third-party mod must use that jar's reported version, often `<mc>-<ver>`
  (`${file.jarVersion}` from the manifest): Raspberry Pie's `[2.2.0]` against Apple Pie's `1.19.2-2.2.0` failed mod
  loading (r1112). Read the dependency's `Implementation-Version` before trusting a range.
- `srv/kubejs/data` is a copy made at prep and outranks the jar: a script fix needs that copy updated or a new prep
  (r1108hh). A probe copied into OUT at setup stays the old copy on a restart of the same OUT (`cbo_run.sh` REUSE): copy
  it in again with PRE after editing it (r1106cbo).
- Chain/instance boots: an empty chain can hide behind a bug that "works" in the full pack (first entry present).
  Compare counts with the full pack (`Found N tags, added X objects`, `removed N recipes`) rather than only checking for
  errors (r1106cbb).
- `/` can be nearly full: check `df -h /`; JFR is capped per boot (`JFR_MAX`).
- A mod-set manifest that takes jars from another instance breaks when that instance changes (r1120nv: port_chain read
  CEPortTesting, whose chain jars moved to disabledmods/ 2026-11-13; it blocked every port_chain step in r1118, r1119 and
  r1120nv). port_chain now uses `source = "pack"`. A chain group also goes stale when an own jar gains a mandatory
  dependency (Creative Loot after its carve): check `mods.toml` mandatory deps of each own jar in a set. qmodset `require`
  skips globs the spec drops on purpose (it used to fail every `-GLOB` of a chain jar). A spec that drops creativedelight
  must also drop kubejsdelight (needs Farmer's Delight, nested in Creative Delight) (r1120nv SQ-CBP-08).
- A hand claim of RUNNER.md blocks `qrun.py drive start|resume`: `qdrive.claim` accepts a held claim only when its `Run:` line starts with the drive's run id. Write `Run: <run id> ...` in the claim, or leave RUNNER idle and let the driver claim it (2026-11-21).
- A `@group` text starting with B is world group B (`qdrive.world_letter`), even a batch label like `b1`; the section's `@@prep A:` lines are then skipped. Start such groups with the world letter (`A b1 ...`) (r1122cc, SQ-CGE section 2).

- Jars another session or the owner put in `mods/` without a mod_sides.md row make every full-pack step refuse at the
  pin check. For a run that tests the known pack, `DROPJARS="glob ..."` in the driver's environment makes prep_srv.sh
  remove them from `srv/mods` before the pin; `run_captures.py serve --drop GLOB` does the same for a client. Say so in
  the run notes; the sides rows are the add-mod pass's (r1123cc).
- A modset variant's keep globs draw only from its source (`mods/` for `source = "pack"`): `rps loose` found no loose Apple Pie jar (it lives in `jar_archive/displaced/`) and booted without it. Copy such a jar in with a section `@@prep run cp`; `qpin.py verify` then refuses it for lacking a mod_sides.md row unless it is in qpin's EXTRAS (SQ-RPS-04, r1123rp 2026-11-23).
- A stub class fixture that must fail a ClassNode member check: rename the member's CONSTANT_Utf8 (declaration and every Fieldref follow) instead of dropping the declaration; a constructor that writes the dropped field throws `NoSuchFieldError` at registry time and the boot dies (`rps_fixture.py stub`, SQ-RPS-08, r1123rp).

- A drive's `DROPJARS` / `OVERRIDEJARS` come from the driver's environment at start or resume and cannot change while it runs. To change the jar set between steps without touching the running step, write `perf/runs/RUN/drive/STOP` by hand (no signal: `qrun.py drive stop` also sends SIGTERM and stops after the current row); the driver checks the file at each step start and ends there, then `drive resume` with the new environment. A jar another session installs mid-run (r1129cmr: a Creative Flesh build whose mixin failed every boot at 20:41) makes every later step fail at boot within 3 minutes; drop it with `DROPJARS` and resume (r1129cmr).
- A `@@modset release_130` boot (blockcut.qb PF-43) failed mod loading: Oceanic Delight, Golden Food (nested in
  creativedelight) and Tempad found no `*_upstream` donor folder in srv/. Those jars read per-mod `NAME_upstream` folders,
  not the merged `upstream/`: a release manifest from before the merge sets `upstream = "legacy"` (qmodset.py
  LEGACY_UPSTREAM; release_130 has it since 2026-12-23).

## Boot and shutdown
- `run_captures.py serve` returns once the client is up: start it in a `systemd-run --user --scope`, never a service unit, or the unit stops and kills the client with it (r1125pub). A mod-construction crash (`Crash report saved to`) used to hold a drive step for its 600 s cap; qdrive.py now returns at that line and reboots once on the construction-time `ConcurrentModificationException` flake (r1125pub).

- A multi-boot section runs its boots only under the driver (`qrun.py drive`, `@boot N` + `@@prep boot=N:`): a plain
  `qrun.py run` on the file runs every row on the one boot it is given, boot-2 rows included; run it per boot with
  `--rows` and `qrun.py prep FILE SECTION A --boot N --out OUT` between (r1118 R4 A1). A resumed multi-boot step
  needs its OUT from the earlier boots (the driver refuses when it is gone). Enforced: `qrun.py lint` E boot (not a
  whole number), W boot (a lower boot after a higher one in the file, within one driver step: section, world group,
  effective `@modset` and `@phase`; client, draft and superseded rows skipped); `@@prep` boot lines are checked when the rows
  file loads (UPPERCASE prep_srv.sh keys and `fresh` refused where they cannot work).
- A restart inside a row is the `restart [SECS]` directive with `edit CMD` lines before it, not `> stop` and a
  shell boot: a sent `stop` ends the batch, the crash watch reads the exit as the end, a boot wipes `latest.log` (the
  row's offsets go with it) and config edits made while the server runs are often missed (r1118 R4 A2, SQ-WO-10,
  SQ-HH-274). Enforced: `qrun.py lint` E restart (an `edit` with no `restart` after it in the row, `restart` in a
  client batch).
- One game JVM at a time: `game_jvms.sh` empty before every boot. `scratch_server.sh stop` and `stop_wait.sh` can return
  while the JVM is still saving, and a boot then starts a second JVM that hangs in mod loading (2026-10-25, r1108cge2)
  (partly checked: prep_srv.sh and `qrun.py drive` refuse while a game JVM is up; a reboot of an existing OUT through
  `scratch_server.sh boot` does not check).
- Never pipe `scratch_server.sh boot` into `tail`/`head`: the server child keeps the pipe open and the command hangs
  until the JVM exits (r1111 twice, r1113). Boot with `> OUT/boot.out 2>&1 < /dev/null &`, then `wait_boot.sh` under
  `timeout 590`.
- About 60 to 100 s to `Done (`. Wait on `[ -f logs/latest.log ] && grep 'Done (' logs/latest.log`; console.log still
  holds the previous boot until the JVM truncates it.
- Known third-party boot flakes, just reboot: ConcurrentModificationException in Create's
  ArmInteractionPointType.register (Crafts & Additions), SecurityCraft ConfigHandler.loadEffects ArrayList race, and
  "Failed to load datapacks" with an NPE `frame is null` in Rhino `Interpreter.getSourcePositionFromStack` from KubeJS
  `TagLoaderKJS.customTags` console.info on a worker thread (a parallel tag-load race, not our jars; the JVM sits idle:
  stop it and reboot; r1115 phase 4, clean on reboot). Also seen as ArrayIndexOutOfBounds in the same frame (r1121 step 95). Since 2026-11-21 `qrun.py drive` stops waiting at "Failed to load datapacks", kills its own JVM after every stop and reboots once on this flake.
- After an FML crash, a missing-dependency or donor-jar stop, "Failed to load datapacks" or "Failed to start the
  minecraft server", the JVM stays alive, writes its crash report and never reads the fifo, so `scratch_server.sh stop`
  hangs: kill your own pid (cwd under the scratchpad) (r1106cba, r1115). `stop_wait.sh` kills its own pid after 180 s;
  `wait_boot.sh` returns CRASH, MISSING, DATAPACK or FAILED at once instead of waiting out its cap (r1106cbo, r1115).
- `wait_boot.sh` reports CRASH for any old file in `srv/crash-reports/`: move old reports out before the next boot
  (r1102b, r1107tp).
- "Address already in use": a previous scratch JVM still alive with cwd "srv (deleted)" after srv/ was rebuilt; match
  `readlink /proc/PID/cwd` against your scratchpad, kill -9 (partly checked: under `qrun.py drive` the qdrive.py watchdog
  stops the step's server when the driver dies).
- Fixed in scratch_server.sh (not a check): a `stop` left in `in.fifo` by a hung JVM stopping the next boot right after
  `Done` (boot kills the old feeder and makes a fresh fifo; stop's kill line no longer aborts under `set -e`)
  (r1108hh, r1115).
- `stop` hangs after "All dimensions are saved" while an Async Locator search runs: kill the pid after the save line. A
  `/locate` of a rare meta can run 30+ minutes and cannot be cancelled: restart.
- A boot crash on our own files blocks the dev client too (r1103 Boot 0): a `@ModifyArg` handler may take only the
  invoked method's arguments, not the enclosing method's params ("targets a method with an invalid signature"); and
  KubeJS refuses an upper-case file name anywhere under `kubejs/data/*/kubejs/` ("Invalid file name: Uppercase",
  reported as "startup script syntax errors"). Report both to the owner as found in the installed jars / pack.
- Mixins: a Creative Common mixin with a wrong target applies silently (no defaultRequire); Creative Delight / Creative
  Brewing set `defaultRequire: 1`, so the same mixin crashes them. A mixin config plugin's `preApply` runs after Mixin
  conforms visibility (`MixinPreProcessorStandard.attach`): it cannot rescue another mod's `@Overwrite` from an
  access-transformer clash (r1106spfx).
- A data pack that only fails on worldgen registries ("Unbound values in registry worldgen/biome") stops the boot after
  the KubeJS server scripts ran, so their log lines (structure gate, tuning) can still be judged from `latest.log`
  (r1106cbb).
- Never run `scratch_server.sh boot` with captured stdout/stderr: the fifo feeder inherited the pipe and a `subprocess.run(capture_output=True)` never returned (r1118 drive hang; feeder now writes stderr to /dev/null, qdrive logs boot to drive/sNN_boot.txt).

- `game_jvms.sh` used to list the ATLauncher launcher itself (`ATLauncher.jar`) as a game JVM; it is skipped since
  r1123cc. A client the owner starts from the launcher (`--launchTarget forgeclient`, cwd the instance) is a real game
  JVM: wait for it to exit, never kill it (r1123cc lost 10 minutes to one).
- A wait loop `while pgrep -f "drive resume RUN"` matches its own shell's command line and never ends: use a bracket
  pattern (`pgrep -f "[q]run.py drive resume RUN"`) (r1123cc).
- `game_jvms.sh` skips headless test-harness JVMs (classpath under `/tmp/tmp.*`, from check_all) since r1211w1; they
  had refused a drive start twice.
## Driving the server and processes

- A refused `qrun.py drive start` can leave `perf/runs/RUN/drive/`, and the next start then asks for `resume`: start under a
  new run name (r1223sr).
- A running driver keeps the `qrows.py` it started with: a new row or section field added to the parser while it runs
  (r1208fr, 2026-12-08: `@@family`) and then written into a pending step's `.qb` kills the driver at that step start
  ("unknown section field"). Before adding new fields to a live drive's files, `drive stop` it at a row boundary, edit,
  then `drive resume` (the new process loads the current parser).

- A detached drive (`setsid nohup`) stays in the editor's cgroup: systemd-oomd killed the whole editor scope under memory
  pressure and took the driver, its server and the perf collector with it, no crash report or hs_err (r1124nw, 09:50).
  Start long drives and the collector as user units: `systemd-run --user --unit=RUN-drive --working-directory=INST -E
  DROPJARS=... bash -c 'exec python3 tools/scratch_query/qrun.py drive start|resume RUN ...'`; the drive log stays the place
  to watch. A wait loop that greps `pgrep -f "qrun.py drive"` matches its own `bash -c` line and never ends.
- Commands go through the stdin fifo (`scratch_server.sh cmd`); console is op, positioned at world spawn. `cmd`/`stop`
  time out after 10 s with "server not reading" when no JVM reads the fifo.
- Kill by recorded pid only. `pkill -f <text>` / `grep "[x]yz"` on ps also matches your own shell when your command line
  contains that text (exit 144); kill qrun by pid from `/proc/PID/cmdline` (r1113). The fifo feeder pid is in
  `srv/feeder.pid`; never `pkill -fx 'sleep infinity'` (kills every session's feeder).
- Waiting on qrun: wait on its pid (`kill -0`) or its output file (`until grep -q "LASTROW \.\.\. [A-Z]" OUT`), never
  `pgrep -f "qrun.py run"` inside `bash -c` / `timeout ... bash -c` (the wait's own command line matches, so it never
  ends) (r1116). Do not wrap `qrun.py run` in `timeout 590`: it kills the batch mid-row; run qrun detached and wait with
  capped waits (r1115). `qrun.py drive` runs detached and resumes after a dead runner (qdrive.py).
- Background `run_in_background` shells and Monitor here do not see the game's pids (`kill -0` / `pgrep` fail): wait on
  files (results `totals:` line, drive logs) with a foreground `timeout 590 tail -f | grep -m1` (r1102b) (partly
  checked: qwatch.py falls back to a files-only crash watch and says so).
- Enforced: a server that died mid-batch making every later row FAIL on timeouts: qwatch.py ends the row CRASH at once
  (dead JVM, new hs_err or crash-reports file). Cause seen: a probe calling `r.getType()` on every recipe (r1102b).
- A console command that throws a `java.lang.Error` crashes the server (see memory `rhino-fieldandmethods-gotcha`).
- `/reload` takes about 50 s here; console commands queued meanwhile all run in the same tick after it (r1115 phase 11).
- `datapack enable "file/x"` answers "Unknown data pack" until a /reload has discovered the pack; a scratch
  `srv/kubejs/data` file is simpler (r1115 phase 11).
- Scratchpad wipes happen mid-run (session restarts): guard multi-step commands with `cd "$OUT" || exit 1`, keep scripts
  in `tools/` and positions or batch results in the run doc as well.
- A driver that deletes a crashed srv dir must copy `logs/kubejs/startup.log`, `logs/latest.log` and `crash-reports/`
  out first (r1103 lost the SQ-ENM-03 startup log and needed a repro boot).
- Tick stalls: a srv-only tick timer script + `jstack <scratch pid>` shows what the server thread waits on.
- `set -o pipefail` with `| grep -q`: grep exits at the first match, the writer dies on SIGPIPE, the pipeline reads as
  "not found". Capture the output first (r1108cge2) (partly checked: qlint W pipefail, batch shell steps only).
- A step wait without a stall check (`drive_wait.sh` until a step number) sat 90 minutes on a step whose server had
  stopped writing (r1126q step 38). Wait with `tools/scratch_query/drive_stallwait.sh RUN [UNTIL] [MIN]`: it also returns
  when neither the step server's latest.log nor a RES row log was written for MIN minutes (default 10), which is the
  skill's B3 check interval.
- `qrun.py drive stop` during a boot ends the step "failed: server not ready in 600 s" (the stop shuts the booting
  server down); `drive resume` resets failed and incomplete steps to pending and reruns them first. A driver code change
  needs a stop and resume to load; qrun changes reach the next step without one (r1120nv).
- The driver loop claims RUNNER.md itself: `drive start` refuses while RUNNER.md says running, so set it idle first (the runner re-claims after), then `drive resume` (r1209ff).
- `tools/scratch_query/qclient_list.py PLAN GAME RESDIR [--skip-pair] [--pid]` (new, r1209ff) runs one `qrun.py client` per batch line of a plan file against one serving capture client; it stops when the client pid is gone or the driver answers "not serving" (the cdev_channel dir outlives a dead client). Pair batches (`srv>` lines) are skipped with `--skip-pair` and need the client's own server (r1209ff).

- `qrun.py drive stop RUN` while a step is booting ends that step `failed: server not ready in 600 s` within
  seconds: the stop flag cuts the boot wait. Not a boot fault; the step stays resumable (r1210s1).
- `qrun.py drive start RUN` refuses while RUNNER.md is claimed unless its `Run:` line starts with that RUN id: a
  runner that claimed under a parent id sets `Run: <drive run id> ...` before each drive (r1211w2).

## Configs and /reload

- A toml key a jar defines with `defineInList(..., List.of(...))` and the file lacks crashes the boot (NPE in
  `ForgeConfigSpec$ValueSpec.test`; seasoning #37, fixed b8d5a7876): a boot NPE there is a product bug, not a stale
  srv; work around in OUT/srv only with `@@prep toml FILE SECTION KEY VALUE` (r1211w1).
- Live toml edits are not picked up on scratch servers: the Forge config watcher thread is parked in ModernFix's
  NightConfigWatchThrottler (same family as SQ-WO-34). An in-place rewrite (`sed > tmp; cat tmp > file`, even a
  same-length `os.write`) is not seen either (no "changed" line in debug.log; r1114 fix_c3a1 FCK-13, PRT-05, superseding
  an r1113 note that it works; not within 30 s in r1116). Set every value with `qrun.py toml` before a boot and split
  value cases across boots (r1108cge, r1114, r1115) (partly checked: qlint W cfgedit).
  Cause (plan_post_scratch_1115b.md E3): night-config's watcher skips MODIFY events with count > 1 (Linux folds
  truncate + write into 2) and never sees a rename. Since the Creative Common build of 2026-11-17 (G11), Common watches
  our own mods' config files itself (MODIFY + CREATE, 1 s debounce, `[creativecommon] <file> reloaded` in the log), so
  an in-place or rename save of an own toml applies about 1 s later; third-party tomls keep the old behavior. Rows on
  an older Common jar keep the qrun.py-before-boot rule.
- `world/serverconfig/*.toml`: edit only while the server is stopped. Forge writes the in-memory config back on
  shutdown, so an edit made while up is overwritten (r1108cge).
- Creative Compat's toml: since 2026-11-15 `/cdevreload compat` (server, op 3) and `/cdevreloadclient compat` (client)
  re-read it at once. The watcher also misses saves by rename (plan_post_scratch_1115b.md E1). For live-reload rows, a
  rename save (`sed -i`, or copy + `qrun.py toml` + `mv` inside `config/` for a key repeated per table) then
  `/cdevreload compat` applies at once (r1116).
- `/reload` does NOT reload WorldgenConfig or other toml values (restart); it re-solves biome_config and scripts but not
  worldgen registries, and drops Chunky's commands (so to load a fixed probe, fix it in tools/ and rerun its rows at the
  next boot; r1103w).
- qrun's probe install (`zz_` copy, then one `/reload` after Done) dropped Chunky's commands for a whole drive step: every
  `chunky ...` answered "Unknown or incomplete command" and each `Task finished` wait ran out its 5400 s cap
  (r1126q step 38, SQ-FGD-12m). Fixed in qdrive.py (not a check): `preinstall_probes` copies the step's probes before
  the boot, so no reload is sent. A hand `qrun.py run` on a booted server still reloads: copy probes before the boot.
- `/reload` truncates `logs/kubejs/server.log`: read probe results from `logs/latest.log`, and put `kjsexpect` rows
  before any `/reload` (partly checked: qlint W kjs). A manual `/reload` spoils any "as booted" check of that boot
  (r1108cge).
- `ServerEvents.loaded` lines print once per boot, not on /reload: check them with `bootexpect` (r1106cbo).
- KubeJS removed-recipe logging: `srv/local/kubejs/dev.properties` with `logRemovedRecipes=true` (not
  `kubejs/config/`); read at startup only, `/reload` does not pick it up. To find which call removed what, add
  `tools/scratch_query/nch_remove_diag.js` to `srv/kubejs/startup_scripts/` (logs every `global.NCH.remove` filter to
  latest.log, skips filters with an undefined value). A filter like `{output: undefined}` is match-all in KubeJS
  (r1106cba).
- A member config carry (SALT2-08, MemberConfigMove) skips keys the target file already has: the scratch srv copies the
  instance's filled `creativedelight-common.toml`, so strip the target sections before a carry test (r1113).

## Batches: rows, captures and selection
- A volume selector (`dy=` without `x`/`z`) inside `execute as @e[tag=X] if entity @s[y=..,dy=..]` boxes the command source's x/z (spawn), not the entity: add `at @s` (r1125pub SQ-IP-18 to -20). A water or lava source block's surface is its y + 8/9 (r1125pub). `/cdevtest state` quotes the state value (`state="minecraft:campfire[...]"`). A survival bot within about 1.3 blocks picks up drops: `pbot pickup NAME off` when a row counts dropped items (SQ-SRM-09). `qrun.py pair --drop` takes globs: a jar name with `[...]` must be written with `?` (r1125pub).

- Enforced: `grep -c` in a shell step without `; true` (0 matches exits 1 = false FAIL; r1106spfx, r1113, r1114):
  `qrun.py lint` E grepc, and `qrun.py run` marks a row HARNESS when a shell exit code is its only failure while its log
  checks pass. Shell output is in `rows/ID.shell.txt`.
- Enforced: a capture (`{SBH}`, markers) set in a row that `--from ID` / `--rows` skips ("Expected integer" on every
  use; r1103 boot 4 retry): `qrun.py lint` E var, and `qrun.py run` marks the row HARNESS. Use `--rows SETUP,ID,...`.
- `qrun.py --rows` also skips setup lines (forceload, bot spawn) that live in an earlier row: put each row's setup in the
  row (r1108cge) (partly checked: qlint W unloaded for forceloads, not bot spawns).
- Reruns of rows written for an older run's world (markers like `s1home`, `rhome` made by earlier boots) need their
  marker setup rows on a fresh world (r1103 phase 2: 13 faults) (partly checked: qlint W marker). Summon a marker only
  after its chunk is forceloaded (partly checked: qlint W unloaded).
- Enforced: a directive (`bootreject`, `bootexpect`) before the first `## ID` row (qrun refuses the batch): `qrun.py lint`
  E parse. Put boot-wide checks inside the first row (r1106cbp).
- Enforced: forceload box over 256 chunks (an unaligned 256-block box spans 17 chunks per axis, "Too many chunks 289";
  r1115): `qrun.py lint` E forceload. Use 240-block boxes.
- Enforced: `execute if biome` (1.19.3+; r1108cge): `qrun.py lint` E cmd119. Read the biome with a probe (`/zgv cfg`,
  `/cdevtest state X Y Z`). Not covered by the lint: 1.19.2 also has no `contents` slot for item entities (`item replace ... from entity
  @e[type=item] contents` = "Unknown slot") and no `execute if loaded` (r1107tp2).
- A big up-front `forceload add` over every test area (SQ-PWG-P11A) breaks rows that unload a chunk on purpose
  (SQ-PWG-21 "chunk 65 loaded=false"): rows that test unloading need an area outside the blanket forceload (r1114 P11).
- A regression batch that copies rows from many gate batches keeps their hidden dependencies: a "boot row" the plan drops
  can be the one that builds a fixture (SQ-PWG-76 built the chain source board for -78 to -82). Grep the later rows for
  coordinates no remaining row places before dropping a row (r1114 P11).
- Moving a row to new coordinates with a regex shift: also shift the coordinates inside the expect regexes (`basin at
  114[26] -60 1890` kept the old X and failed a passing row) (r1114 P11).
- A new probe command gets one live call before its batch relies on it (r1103w).
- Falling block placed with `setblock` schedules its own fall 2 ticks later: a `/cdevtest blocktick` sent at pace 2 sees
  air. Send both under `pace 0`. Same for a 40-tick `/cdevtest watch` (2 s): the change must go in under `pace 0` with a
  short `sleep` (r1116).
- `latest.log` rolls over at midnight; qrun reads a row's segment across it (2026-12-04). Other tools read `latest.log` only.
- Rows written for the r1103 slice batches use `{SAH1..3}` / `{SBH1,3}` home captures that only
  `tools/scratch_query/batches/r1103/sA_*.qb` / `sB_*.qb` set: in a rows-file run they are never set (r1120nv, 20 rows
  HARNESS in the first 10 steps). Each row summons and captures its own `sahome` / `sbhome` marker (model:
  `cdj5home` in CDJ.qb) (checked: qlint W var, `qprescreen.py` class likely).
- Marking a row `@superseded` after a drive was planned: the step keeps the id in its row list; qrun prints
  `SUPERSEDED ... not run` and qdrive drops it, so the step does not end `incomplete` (r1120fix).
- Lint every planned section with the drive's own row selection before starting (`qprescreen.py RUN`, or `qrun.py lint
  FILE --rows ...`): a never-only plan drops rows that ran before, and rows that read `{SAH*}` / `{SBH*}` from the old r1103
  home batches never get them (r1120nv: 20 rows HARNESS).
- Enforced: row ids holding "/" (`SQ-CDJ-05 / SQ-DDP-01 rerun (I1)`) crashed qrun on the per-row file name, and ids holding
  "," (`SQ-VTD8-03 (Vintage -18, strict per slot)`) never matched the comma-joined `--rows` (silent skip); qrun's fsid() and
  picked() handle both since r1120nv. Keep new ids plain anyway; never put a result in a row id (WG30 rows).
- A row's `@modset`, `@boot` or `@group` changed after the drive was planned does not reach the step (the step key and
  boot phases were fixed at plan time): put the id in `perf/runs/RUN/drive/skip.txt` (read at each step start) and on the
  rerun list (`qrerun.py --add`), whose fresh plan picks up the change (r1120nv SQ-FSD-02, SQ-VH-12, SQ-FTW-02).
  `@superseded` and `@draft` marks are dropped at step start without that.
- Dedicated-server dumps carry raw lang keys (517 food names untranslated), so a row comparing names with the client-made pack dump in `kubejs/exported/` sees noise; a row that diffs against a dump runs its own `/dumpall` first (r1120nv SQ-RFX-09, -30).

- Common's `[swaps] load report: every listed id resolved` line is written at server stop (SwapReport onStopping), not
  at boot: a row reads it after a `restart`, from the newest `logs/qrun_bootN.log` (r1123cc SQ-SMK-01).
- A plan that picks rows out of a section without its setup row loses that row's world state: SQ-TPF-00's forceload, SQ-PS15B-01's `difficulty normal`, night and bot spawn. Prescreen catches the unloaded coordinates but not difficulty, time or a missing bot. Rows run alone must set these themselves (r1129cmr: 10 batch faults). Group A superflat starts at day: summoned zombies and skeletons burn (`onFire` in DamageTagLogger, `[zpth] mod ... none found`); add `> time set night` (r1129cmr).
- `qrerun.py` finds ids only in the standard rows dirs: ids from `batches/rMMDD/*.qb` are "not in any rows file".
  Build the rerun plan from the batch file (list of `{id, file, section, phase, state, why, tier, client}`), as
  r1206cs did with perf/runs/r1206cs/mkplan.py.
- `qprescreen.py` reads `execute in DIM run forceload add` as an overworld forceload: rows in scratch dimensions show
  "likely unloaded" false positives (r1206cs).
- Rows' `$OUT` is unset in the row shell: a stamp written to `$OUT/...` lands cwd-relative; take the path from the row's own prep or a literal run dir (r1209ff SQ-CM-44).
- Block-entity ids differ from block ids: `vinery:storage` for the Vinery storage blocks, `another_furniture:planter_box` for planter boxes; a `data get` or `expect` on the block id finds nothing (r1209ff).
- Capture-driver `look` (generators-and-tests #61, fixed): `from` and `at` take an `"x y z"` string or a JSON array
  `[x, y, z]`. `at` names the target block itself (the floor block at y 100, not the air cell above it): a whole
  number aims at that block's center on its axis (+0.5), a decimal (`101.2`, `4.5`) is the exact point and gets no
  +0.5. `from` is the eye: y always exact, x and z follow the same rule. `qrun.py lint` reports a malformed look as
  E look. Before the fix every `at` component got +0.5 (decimals too) and a decimal `from` x / z was doubled; rows
  written for that (`at` y one above the block, "101.5" for a center) now aim half a block lower.
- Since the Creative Atmosphere split (de498278c, 2026-12-06) the `[fleet_footed]`, `[boat_friction]`, `[shrapnel]`,
  `[item_physics]`, `[surface]`, `[melting]`, `[debug]`, `[mixins]` sections live in `creativeatmosphere-common.toml`.
  A boot-1 `@@prep toml creativecompat-common.toml ...` still works (MovedKeys copies the sections into the new file at
  that boot); a read or a mid-run `qrun.py toml` of the Compat file does not. Tags (`creativeatmosphere:physics/*`,
  `passthrough/*`) and the `CreativeCompatPass` NBT key kept their names. `@@modset port_chain` needed
  `creativeatmosphere-*.jar` (Creative Delight requires it; added r1210s1) (r1210s1).
- A `shell` step has `$INST` but not `$OUT` (that is set for `edit` only): use `..` for the OUT dir. Its output is
  not in the row's log segment; lines appended to `logs/latest.log` are overwritten by log4j's random-access appender.
  Send them to the console instead: `... | while IFS= read -r l; do echo "say [qshell] $l" > in.fifo; sleep 0.3; done`
  (cwd is OUT/srv), then `sleep 2` and check `\[qshell\] .*key=value` (r1211w2 blockcut.qb).
- `cdevtest rdetail` truncates long ingredient lists (`+N`), prints no cooking container and no `part=results` for IE
  sawmill, `ingredients=-` for IE arc recipes, and no `part=numbers` for vintagedelight:fermenting; `cdevtest uses` does
  not list IE machine recipes (empty `getIngredients`). `TestArgs.tokens` drops double quotes: write held NBT with
  single quotes (r1222reh).
- A vanilla composter at level 0 always accepts the first item: start composter chance rows at level 1 (r1222reh VTD-53).

## Regexes and log matching
- (r1210u) `cdevtest count` replies `verb=count block=<id> n=N on=...`: write `verb=count .*\bn=N\b`, never
  `verb=count n=N` (SQ-DY-01). The vanilla tipped arrow serializer is `crafting_special_tippedarrow` (no underscore).

- Enforced: a regex that does not compile, or with `(?i)` after its start (Python 3.10 warns and applies it to the whole
  regex; r1107cco): `qrun.py lint` E regex, and `qrun.py run` marks the row HARNESS.
- Enforced: a waitlog that matches an earlier row's reply, incl. a `/locate` waitlog caught by an EARLIER locate's late
  reply (rerun_b's third corn maze search answered inside c4_b's savanna locate wait; r1114): `qrun.py lint` W waitlog.
  Make every locate waitlog name its own target (`The nearest <id> is at|Could not find a structure of type "<id>"`).
- Fixed in qrun (not a check): the same waitlog pattern twice in one row used to return at once on the first's line
  (r1115); since r1118 (judge-14) a repeat waits for one more matching line than the earlier waitlog saw, so the
  W waitlog2 lint is gone. Two replies landing before the first waitlog returns still leave the repeat waiting.
- `bootreject` matches the whole log, including the replies to the batch's own commands (a `give` of an unknown item
  prints `Unknown item`): exclude the console reply with a lookahead, `^(?!.*MinecraftServer/\]: Unknown item 'x').*`
  (r1113).
- Anchor words with `\b`: `[Cc]ycle` as a bootreject matched Forge's "recycleShowTicks" config line (r1106cbo).
- Captures (`{F1}` and the like) are substituted in `waitlog`, not inside `expect`, `reject` or `count`: the placeholder
  stays literal and the regex can never match (SQ-GFB-03, r1203a). Write the regex position-free.
- An `expect` can match the echo of the batch's own command, not the reply: `cflesh incubator lf 200` printed `lf=200.0`,
  which satisfied the next `expect` (SQ-FTH-42, r1203a). Anchor a `say` mark as `expect \] MARK$` (the line ends at the
  mark; the echo of the command does not), and pin read values with a lookahead such as `lf=(?!200\.0)`.
- `bootexpect` and `bootreject` read only the LAST boot: a row with a later `restart` (a revert at its end) reads the
  revert boot and fails although the test boot was fine (SQ-META31-02, -03, -06, r1203b). Use `expect` / `reject` over
  the row log, or put the boot check in the boot the row ends on. About 27 rows had a `bootexpect` before a `restart`.
- Mixin's "Static binding violation ... cannot reduce visibiliy" (its typo) is a WARN, not the Immersive Portals crash: a
  regex for "cannot reduce visibility" must exclude "Static binding violation" lines (r1107cco).
- Mixin compartment names have `_`: match `Mixing [A-Za-z_.]*`.
- Goggle tooltips (`addToGoggleTooltip`) on gauges call `Minecraft.getInstance()`: on a dedicated server that is a
  RuntimeDistCleaner ERROR and the probe command aborts. Wrap in try/catch; never use a blanket `/ERROR\]` reject in
  batches that read gauges (`reject ^(?!.*RuntimeDistCleaner).*(Exception|/ERROR\]).*(mod)`) (r1113).
- `kjsexpect` reads `logs/kubejs/server.log` only; startup-script prints (`console.log` in startup scripts, `[NCH]
  removed`, `transition items`, `[compost]`) are in `startup.log`: check them with `shell grep ...
  logs/kubejs/startup.log` (r1106cbo, r1106cbp).
- Output formats: `data get block` prints `Slot: 7` for a byte in some containers and `Slot: 7b` in others (write
  `Slot: 7b?`; r1113). NBT dumps do not sort keys (`{id: ..., Count: 1b}`) and floats print in full (0.3 is
  0.30000001192092896): write row regexes for both (r1108hh). Command output pads "Gave 1    [", and attribute lines read
  "for entity NAME" (r1115). Swap remaps log only a summary line `[swaps] minecraft:item: N id(s) remapped`, not per-id
  lines (r1115).
- The system grep is ugrep: long `{0,300}` regexes fail ("exceeds complexity limits"); parse big logs in python (partly
  checked: qlint W ugrep, batch steps only).
- Not ours (ignore): optional-mixin "Error loading class" WARNs, advancement parse errors, the Discord bot JDA error,
  MoreJS "Sell item cannot be empty", `PoolElementStructurePiece ... minecraft:empty is not valid` at save, 7 Create
  Mechanical Extruder recipes with an abstract `getType()` in `dumprecipes`.
- Dedicated-server dumps: recipes, tags, loot, structures, biomes, spawns, trades are good; names, stacks, effects, gear,
  food, crops, compost, paintings need the client. The /dumpall recipe dump has only id + type: use `/cdevtest rdetail`.
- A reject on `Unknown command` never matches: 1.19.2 prints "Unknown or incomplete command"; reject `Unknown or incomplete command|Incorrect argument` (r1118 judge-2).
- After a row's `restart` the row segment holds the whole new boot log, so a broad `reject` (SQ-RPI-08 `_modifier_` hit a dynamicvillagertrades `placement_modifier` line) fails on boot noise: anchor rejects to the command reply. A `shell` after `restart` printed the previous boot's `latest.log` lines (SQ-RPI-03); `bootexpect` read the new boot correctly; judge counts from `logs/qrun_bootN.log` (r1123rp 2026-11-23).
- Fixed in qrun (not a check): every full-pack boot logs ~90 upstream data errors naming absent mods' items (KubeJS
  `Error parsing recipe create:*/compat/<mod>/...` and `railways:...` with an ignored forge:mod_loaded condition, 8
  unconditional fulleng / alexsdelight / create_confectionery / design_decor recipes, dramaticdoors and fulleng recipe
  advancements), which a generic `reject Unknown (item|block)` hit after a restart (SQ-WT-04, SQ-ENM-03, r1126q 7.3
  fault 1). Since 2026-11-28 `qrun.BENIGN_BOOT` / `benign()` drops exactly those lines from reject, bootreject and
  kjsreject (not expect, count, waitlog, capture); own namespaces never match. Not covered: `shell` greps of a log
  (exclude with `^(?!.*Error parsing recipe )`). A new benign line goes into BENIGN_BOOT with its run, never a
  per-row lookahead; offline test PROC-30 in qtests.py.
- Breaking a JSON fixture by deleting "the first comma" can hit a comma inside a string (`_comment`) and leave valid JSON: truncate the file instead (SQ-RPI-04, r1123rp).
- log4j rolls `logs/latest.log` at midnight: a row's `shell` step that greps or awks `logs/latest.log` after 00:00
  sees only the lines written since then (SQ-PS15B-16 read one label of seven, r1217bf). The row's own log
  (`RES/rows/ID.log`) keeps every line; judge from it, and rerun the row (r1217bf).
- Paced commands hold a bot input longer than the row's `sleep`: `> zpth input BOT jump`, `sleep 0.2`, `> zpth input BOT
  none` holds the jump for the 2 s command pace too, so the bot jumps again on landing. A watch shorter than the pace
  ends before the next command lands (SQ-PS15B-16, r1217bf).

## World, chunks and ticking

- Forgiving Void (config `triggerAtDistanceBelow = 32`, all dimensions) catches a falling player or bot before vanilla void damage starts: a `tp` far below the world gives a `fall` hit on landing, never `outOfWorld`. Give the void source from a probe instead (r1231 CSW-253).
- (r1210u) TNT set in open air falls when lit: the primed entity drops to the floor and blows up there, so reads at the
  block's height miss the blast (SQ-TN-13). Put the TNT on a support block, or read at the floor.
- (r1217bf) `execute ... positioned over <heightmap>` is 1.19.4 syntax: 1.19.2 answers `...<--[HERE]` and runs nothing
  (SQ-MELT-P2's surface marker; also in r1109wo / r1111wo `b7_worldgen.qb` and r1216m `looks_client.qb`). Read a surface
  height another way (a `cdevtest` read, or a marker summoned high and a `tp` down onto the ground).
- (r1217bf) A `capture` right after a far `/locate` reads the log before the answer comes: put `waitlog nearest X is at`
  (with a cap) between them (SQ-MELT-P2, 1946 blocks).
- (r1218a) A `[temperature.climate]` list of 12 equal values counts as an all-snow season and is capped from y 63 up
  (it broke CSW-80 and the hot half of SQ-ATM-63): give one month a colder value.
- (r1210u) `/dumpall` skips the worldgen dumps (`dumpbiomes`, `dumpspawns`, `dumpstructures`, climate) unless it is
  `/dumpall full` (dump_all.js, 2026-11-22).

- Forceloaded chunks with no player get no random ticks (`/cdevtest randomtick BOX N` gives them without one). To force
  a leaf decay check, `fill` stone next to the leaves then air. After a restart wait about 30 s after `forceload add`
  before scheduling block ticks.
- A restart with no bot or player online gives forceloaded chunks no random ticks: crop/hops rows after a restart need a
  bot beside the site (r1113 rerun_a2). After a restart, lanes outside the setup forceload do not tick: forceload again
  after every boot (r1115 phase 11).
- A level with no player and no forced chunk stops ticking entities 300 ticks after start: effects on summoned mobs never
  apply (golems stayed at 100.0). `forceload add` the chunk first (r1106cba).
- An entity summoned right after `forceload add` in an unloaded dimension is not found by the next command: wait a few
  seconds.
- Platforms in unloaded chunks are not placed: `forceload add` before `fill`, or bots fall into caves (r1107cco).
- Big `/forceload add` (100+ chunks) generates synchronously: `max-tick-time=-1` (set by scratch_server.sh).
- A fresh world can start in rain: rain-fed blocks (Hearth and Harvest troughs) fill with water and then refuse items.
  `weather clear` does not stop it at once (the rain level fades over several seconds): wait about 20 s, then place
  (r1112, SQ-HH-223, -233).
- End main island: y 70 at 0 0 is inside the terrain; NoAI mobs summoned there suffocate within about 10 s (use y 75)
  (r1108cge).
- A wide entity at the edge of a cleared column wedges in the terrain (a boat is 1.375 wide, drop 0.000): clear a margin
  (r1108cge2).
- Block drops here scatter more than 8 blocks from a survival break: collect with a radius of about 24 (r1107tp).
- Dropped items and orbs held in webs keep ageing and despawn at 5 minutes: a restart half must read them within 5
  minutes of their summon (r1115 and r1116 both lost a first try). Summon them in the boot before the restart, right
  before `save-all`.
- Empty minecarts on rails lose 4 % speed a tick: start them close to the target (r1115 phase 11).
- A salt or snow layer resting ON ice pops as an item the moment the ice melts (support loss in the same `setBlock`), so
  a melt listener that removes the source layer never sees it. Put the source beside the target (r1116 phase 3).
- Melt targets in 1-deep holes (y -61 on the flat world) keep the melt water from flowing; `randomtick` only the target
  cell (`nofluids`) so neighboring salt does not get its own dissolving tick (r1116 phase 3).
- Grass spreads onto fresh dirt or farmland-turned-dirt during `randomtick`: a row that wants bare dirt or farmland to stay as it
  is puts the soil in stone or away from grass (SQ-W3G-03, r1204).
- A row that builds at y -60 assumes the superflat (group A); in a group B normal world it builds underground and finds nothing (SQ-BREED-03, r1118). Keep such rows in group A or build relative to the surface.
- With no player online and no forced chunk, entities stop ticking: spawn a bot (or forceload) before entity rows (SQ-EFX-02, -04, r1118). Console command pacing is too slow to catch short-lived entities such as TNT shrapnel: slow them with a `@@prep` config value.
- A big `forceload add` box in a fresh normal world generates every chunk synchronously on the server thread, inside the console command; all later console lines, `stop` included, wait behind it (and SIGTERM's shutdown waits too). Six 169-chunk boxes held a group B server for over 10 minutes after its rows ended (SQ-HCS, r1118). Keep forceload boxes small in group B, or `/cdevtest tickwarp` after each one.
- A vanilla furnace or smoker placed by `setblock ... {Items:[...]}` loads CookTimeTotal 0 and never cooks (cooking finishes when progress equals the total; `Container.setItem` sets it). Put inputs in with `item replace block X Y Z container.0 with ...` (r1209ff SQ-FO-20, SQ-FF-33).
- Tickwarp reads land about 20 ticks late: a value read right after a warp is already the later state; sample inside the warp or widen the window (r1209ff). A kettle also did not brew under tickwarp, but real-time waits did not fix it either (product, drinks #22).
- (r1216s) No rain or snow reaches a superflat world's surface: since 2026-12-13 nothing falls below `precipFloorY`
  (Creative Atmosphere, `Precipitation.reaches`, temperature #117) and that world sits at y -60. `weather rain` still says
  it rains. Build rain rows at y 70 (SQ-BBQ-05, SQ-HH-230, -231); an older PASS at y -60 no longer counts.
- Rain never reaches y -60 on superflat (`precipFloorY`): put rain and campfire-dowse rows on stone at y 69/70
  (r1222reh SQ-OM-06). Season crop samples at y -60 are under the underground level: sample at y 70 (CR-99).
- A second `/cdevtest tickwarp` while one is running errors `a warp is running (N left)`: wait for the first to
  end before starting the next (r1222s2 AL-80).

## Difficulty, spawning and mobs

- prep_srv servers run `spawn-animals=false` (peaceful; set `spawn-npcs` too): ServerLevel DISCARDS every `Animal`,
  `WaterAnimal` and `Npc` on its next tick, summoned and NoAI ones too (pigs, cows, wolves, striders, villagers gone a
  tick later: "No entity was found"). Rows with animals or villagers need `prep_srv.sh OUT LEVEL A spawn-animals=true
  spawn-npcs=true` (gamerule doMobSpawning false still stops natural spawns); iron golems survive either way (r1114).
  Test servers run `spawn-animals=false` unless the row's own `@@prep` sets it: SQ-MG-18, -19 lost their gliders and
  SQ-UPG-01 summons a squid with it off (r1203); check the prep of every row that summons an animal.
- Peaceful difficulty removes summoned hostiles (witch, husk) (r1113). `cc_only_srv.sh` and `cpp_chain_srv.sh` servers
  are peaceful unless `difficulty=normal` is passed (r1108cge).
- Peaceful refills food (1 per 10 ticks while hungry), players and bots alike: a `hunger 0` then an eat 2 s later reads
  +4 over the item's nutrition (r1113 c2a1 "every eat +4"), and `pbot hunger A 10` is back at 20 before an eat at pace 2
  (`result=FAIL`). Set `gamerule naturalRegeneration false` in the setup row of any row that reads foodLevel deltas
  (r1114), or `difficulty easy` for the row and back to `peaceful` after (r1116 group A).
- Chunk-generation animal spawns are sparse in this pack: to test a spawn hook, a scratch-only
  `kubejs/data/zz_test/forge/biome_modifier` forcing the mob. Adding a placed feature to another biome in the same step =
  feature order cycle crash at spawn.
- Phantoms (SQ-PSU-04, SQ-CC-10b): the group A superflat reports sea level 63 and the phantom spawner skips every player
  below sea level, so bots at y -60 never get one (r1102b's and r1107cc's first two tries). Put the bots on platforms at
  y 70 (sky above), with `spawn-monsters=true`. `/zph N` (`cc_phantom_probe.js`) runs N fresh spawner passes at once.
- NoAI mobs do not move at all in 1.19 (no fall): use a mob with AI (Silent) for fall or gravity checks (r1107cco).
- `summon ... {ActiveEffects:[...]}` is ignored in this pack: a slowness NBT does not slow the mob. For standing mobs set
  base `generic.movement_speed` to 0; push them with a probe motion command when a row needs them moving (r1115 phase
  11).
- Zombies do not chase perfBot bots, and bots are invulnerable by default: damage rows need a mob (100 hp zombie)
  instead (r1115 phase 11).
- `@e[...]` with no x/y/z/distance searches every dimension, even under `execute in`: pin cross-dimension selectors
  (r1107cco).
- `@e` (and `@e[tag=...]`) never matches a dead entity (the selector adds `Entity::isAlive`): select a dying mob by UUID
  string (`data get entity 00014b89-0000-0001-0000-000200000003 DeathTime` for `UUID:[I;84873,1,2,3]`) (r1114).
- `/cdevtest kill` reports `xp=` from the orbs: 1.19.2 drops them inside `die()`, so xp is above 0 for animals (r1116).
- `zpth watchnew` tags every entity of the type in its box that lacks the new tag, so an earlier projectile still hanging
  there joins the new watch and its `count`: use a fresh box or kill the old one first. A per-5-tick `zpth watch` hides
  climb and sink rates in webs; use every 1 tick for rate rows (r1116 phase 2).
- Summoned mobs take the spawn biome's Creative Atmosphere acclimation (-30 in snow), so a cold-biome mob test shows no
  effect until `ForgeData."creativeatmosphere:acclimation"` is reset to 0 (after a `sleep`, the summon is not ready at
  once under lag). Superflat plains is `seasonless` (50 all year): rows that need cold set `temperature.climate
  seasonless` per row and reset it. A joining bot gets the starter kit (leather boots) about 5 s later: `sleep 6`
  then `clear` for a bare body (r1206cs).
- **Tamed mob with an absent owner sits** (r1222 prep, SQ-FGD-20, SQ-CAT-07): vanilla `SitWhenOrderedToGoal.canUse` is
  true when the owner is not online, so an `Owner:[I;1,2,3,4]` wolf or cat holds MOVE and never runs a lower-priority goal
  (truffle hunt, breeding). Make a bot the owner (`data modify entity @s Owner set from entity BOT UUID`) and keep it near.
- **`spawn-animals=false` discards summoned Animals** (r1222 prep, SQ-NE-01, CSW-86): `ServerLevel.shouldDiscardEntity`
  drops every Animal on its first tick, with no death line. Rows that summon animals need `@@prep spawn-animals=true`.

## Bots and fake players
- (r1210u) A fake player cannot pass through an Immersive Portals portal: IP moves a player when its client reports the
  crossing, and a bot has no client (SQ-NP-01 walked into the lit portal and stayed in the Overworld). Portal travel
  rows need a client, or `execute in ... run tp` for the arrival half.

- perfBot (`/pbot spawn NAME X Y Z`, `hold`, `use`) gives rows that "need a player". Bots are invulnerable unless `pbot
  vulnerable NAME on` (kept across a respawn). Since 2026-11-15 the jar has test verbs (attack, interact, punch, break,
  useitem / eat with a real ticked use, hunger, sneak, look / lookat, moveto with physics, inv get / set / select, pickup
  on / off): prefer them over a KubeJS player probe (creative_devtools.md). Details: memory `perf-suite-bot-players`.
- Bots, FakePlayers and the capture player are temperature-immune (temperature #112): rows that test bot temperature
  must `tag <bot> add ce_temp_on` first (2026-12-14).
- perfBot bots are real ticking ServerPlayers: they pick up XP orbs, Mending repairs on them, and
  `tryToStartFallFlying` makes them glide (SQ-QN runs on a bot via `zqn_probe.js`) (r1115).
- A bot within about 2 blocks picks up item entities and XP orbs, creative mode included: stand it 6+ blocks off when a
  row counts items on the ground or orbs, and read the bot's `Inventory` as well as `drops` (r1108hh, r1112, SQ-HH-461,
  -1529). Bots also get the starter kit a few seconds after spawn, off-hand item included: `clear` after a wait (r1108hh).
- The starter kit (`starter_kit.js`) removes all effects, empties the inventory and sets the kit armor about 10 ticks
  after a bot joins: a row that gives effects or equips armor waits for it first, `waitlog \[starter-kit\] .* kit given to
  NAME 30` right after `pbot spawn` (CSW-36, SQ-RPI-110; r1213b).
- `cdevtest uses` and `makes` take no options (`max=3000` is refused as an unknown option). `use ... as=BOT` ignores `stand=`
  (it moves only the fake player: `tp` the bot) and `sneak` (use `pbot sneak NAME on`). `result=PASS` of a use means that nothing
  handled the click: an item's right-click event needs `hand=client`, and the starter kit's off-hand shield catches bot uses
  until `clear` and `effect clear` run (then `result=CONSUME` and `off=empty`) (r1204f, r1204i).
- Slowness given in summon NBT (`ActiveEffects`) never adds its movement modifier in 1.19.2: the mob still walks
  (r1130pub SQ-PS15B-23: a cow and a wolf walked into the pen walls and climbed). To pin a mob that must still fall,
  set `Attributes:[{Name:"minecraft:generic.movement_speed",Base:0d}]` in the summon NBT (NoAI mobs do not fall).
- A perfBot sends no client move packet, so with a Creative Devtools jar older than 2026-12-14 `doCheckFallDamage` never
  ran (`ServerPlayer.checkFallDamage` is empty): no fall distance, and after a fall or a tp onto a full-height block
  nothing re-read the block under it, so BlockRunner reported "no modifier" there (r1130pub, SQ-BRA-05 to -07,
  64684b6c9). Since the 2026-12-14 BotPlayer (`checkFallDamage` -> `doCheckFallDamage`) a bot builds fall distance like
  a client: a dropped bot follows fall rules (snow fall-in, BR-100 sinks to -59) and may trample farmland; it stays
  invulnerable, so fall damage is still read on mobs (pigs with movement 0). Spawning the bot on top of the block
  (`pbot spawn ... X -60 Z`) stays the safe way for modifier reads.
- `pbot eat` needs food below 20 (`pbot hunger NAME 10`) unless the food is always edible; its result line comes when the
  use finishes (`verb=pbot.useitem ... end=finish`, 32 ticks for bread), not with the command reply.
- `pbot attack ... weak` reads the bot's real charge: 2 s of pace recharges it to `strength=1`. Under `pace 0` the weak
  hit lands in the target's hurt cooldown (no damage), which is vanilla (r1116).
- `pbot hold P ITEM` puts a FRESH stack into slot 0 (replacing what was there); it does not select an inventory stack.
  Charge or tag the held item after the hold (`/ztp setchr P 0 N`), or set the hand with `item replace entity P
  weapon.mainhand with ITEM{nbt}` to re-place a dropped block with its exact NBT (r1107tp2). A `/give` to a bot fills
  slot 0 = the main hand, and `item replace ... weapon.mainhand` overwrites slot 0: keep the item under test (a Tempad)
  in another hotbar slot (r1107tp).
- Sneaking: `pbot use` is a plain use (on a chest it opens it; r1111). Shift-use needs `p.setShiftKeyDown(true)` (`/ztp
  sneak P on`, r1107tp); since 2026-11-15 perfBot has a `sneak` verb. To place items onto interactive blocks, call the
  item's placement code from KubeJS or write the block entity NBT (r1111).
- Bots never close a screen themselves: after a block or item use opened a menu, `containerMenu` stays that menu, so inventory
  clicks go nowhere. `pbot close NAME` closes it (Escape); `closeContainer` is not callable from Rhino on a BotPlayer
  (r1107tp).
- Turning bots: Rhino finds no `setYRot` on perfBot's BotPlayer (nor on a FakePlayer, r1113): use `tp <bot> ~ ~ ~ <yaw>
  <pitch>` (r1115 phase 11).
- perfBot relogs a bot that dies (`/kill`: remove + spawn, then `PlayerEvent.Clone` and the respawn event, as a real
  death fires them; no walk back to a bed). Never call `PlayerList.respawn` on a
  bot as well: perfBot keeps ticking the stale object and the server crashes (`DistanceManager` NPE in
  `Bots.onServerTick`).
- `pbot spawn` loads the saved player (dimension, inventory, respawn point) and then teleports to the given position;
  read the login dimension with a `PlayerEvents.loggedIn` probe (`nsm_probe.js`). A killed bot respawns by logging in
  again, so a bed-respawn walk cannot be judged with a bot (r1111). A row that restarts a world reloads the bot's saved
  inventory (SQ-CGE-10 kept the backtank from -10b): clear the slot at the start of the row (r1108cge2). A bot keeps its
  effects across `pbot remove-all` / respawn: `effect clear` before a control pass (r1107cco).
- Loading Protection (`protectionDuration = 150` in the pack) cancels every `LivingAttackEvent` whose attacker is a
  player in the first 150 s after that player logs in: a row that spawns a bot and hits with it does nothing ("hit result
  false"). Set `qrun.py toml OUT/srv/config/loadingprotection-common.toml <section> protectionDuration 1` before the
  boot, or hit with a non-player source (r1111 SQ-HH-424, -425, -453). Since 2026-11-15 perfBot bots are exempt one tick
  after `pbot spawn` (login spot set one block above the target, so the spawn teleport counts as a move; SQ-TX-12 checks
  it); real players are not.
- Player-only command trees (FTB Teams `party create / invite / join`) do not parse for `execute as <bot>` ("Incorrect
  argument"): call the mod's API from a probe (`/ztp ftbparty`) (r1107tp).
- `/cdevtest` without `as=NAME` acts as a Forge fake player of that dimension: no ticking (no use duration), inventory
  cleared every call. Use a bot (`as=NAME`) when the row needs a real player's state.
- Forge FakePlayer from KubeJS: `FakePlayerFactory.get` + `p.gameMode.useItemOn(...)` / `destroyBlock` / `useItem`;
  menus open (check `containerMenu`). FakePlayer does not tick, so `startUsingItem` never completes: eat with
  `finishUsingItem` + `ForgeEventFactory.onItemUseFinish` (`tools/kitchen_probe/serve_items_probe.js`).

- A bot that has eaten 7 or more different foods carries Raspberry Pie diet effects (800 t, ambient, no particles; flat
  Speed at 7 in the default ladder), re-added the tick after milk or `/effect clear` by design (raspberry_pie.md 9.3).
  Rows that check "no effects" after a cure use their own fresh bot that has eaten nothing (r1120nv SQ-GLD-03).
- Farmer's Respite 1.19-2.0 kettle water is the `water_level` blockstate (`farmersrespite:kettle[water_level=4]`), not a FluidTank NBT merge; a dry kettle never brews (r1120nv SQ-STN-04).
- `pbot inv set` echoes a `pbot.inv` line, so a count regex on the log counts every item twice; match the first line or `expect` the exact doubled count (r1209ff).
- A bot's ActiveEffects are not readable by `data get entity`; use `cdevtest player effects=` (r1209ff SQ-AE-05, SQ-RPI-110).

- `cdevtest natspawn` caps `calls` at 50000 ("calls out of range 1..50000"), and needs a bot 24 to 128 blocks from the
  sampled chunk surface, else it reports `nearest_player=none mobs=0` (r1211w2b FBB-13, SQ-FBB-15b).
## Rhino and KubeJS probes

- `level.clip(...)` called from a script ran on without an end and generated chunks until the heap was full (r1228b, cause unknown): step along
  the line yourself, with a limit and `isLoaded` first. `p.teleportTo(level, x, y, z, yaw, pitch)` is ambiguous: use the `tp` command.
- NEVER load an ungenerated chunk from a KubeJS command (`getChunkAt`, `getBiome`, `getHeight` on new land): the server
  thread holds Rhino's lock while waiting for generation and a worldgen worker needs it = deadlock, kill -9. `forceload
  add` first (vanilla, no Rhino), probe, `forceload remove`. Biome without chunk loads:
  `getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(qx, 16, qz, randomState().sampler())`.
- Ready probes: `/cdevtest` first (Java, cannot crash the server or deadlock; creative_devtools.md), then
  `tools/creative_labels_test/server_probe.js`, `tools/leaf_path_probe.js`
  (place a ConfiguredFeature).
- Never call `r.getType()` while looping `getRecipeManager().getRecipes()`: Mechanical Extruder's
  `ExtrudingRecipe.getType()` throws AbstractMethodError, a Java Error that Rhino's try/catch does not stop, and the
  server crashes (r1102b, r1113 c4_a). Use `getAllRecipesFor(RECIPE_TYPE.get(rl))` or
  `ForgeRegistries.RECIPE_SERIALIZERS.getKey(r.getSerializer())`.
- KubeJS class filter ("Class is not allowed by class filter": the whole script fails to load and its command never
  registers): `net.minecraftforge.fml.ModList` (use `Platform.isLoaded(modid)` / `Platform.getMods()`, a map id -> mod
  info with `getVersion()`), `io.netty.*` (no `Unpooled` buffers: packet round trips cannot run in a probe),
  `getClass()` (use `instanceof`), `java.nio.file` (write files with `JsonIO.write`) (r1106cbo, r1113, r1115).
- Any probe class import from an optional Creative jar must be lazy (the retired `/zq` loaded the Calendar class lazily; `/cdevtest season` reads it reflectively), or the probe
  fails to register in boots without that jar (r1106cbp).
- Shared script scope: unique local names; find a level by iterating `server.getAllLevels()` (getLevel overloads are
  ambiguous); a dimension string argument stops at `:`.
- `level.dimension` is a ResourceLocation property in KubeJS: `l.dimension.location()` throws, `level.dimension()` is
  ambiguous (use KubeJS `getDimension()`; r1108cge), and on a level from `server.getAllLevels()` `level.dimension()`
  throws "not a function" (read it in a try, fall back to `level.dimension`; r1114). Outside a JS try in a command
  handler such an error surfaces only as "An unexpected error occurred trying to execute that command" (no stack trace),
  and every call of that command fails (r1103 zlbs / zsb). Use `server.overworld()`.
- Declarations: a loop-body `const` keeps its first value (memory `rhino-fieldandmethods-gotcha`;
  `tools/rhino_const_loop_check.py` lists them). A `const` inside a function that has a `try` (or inside the `try` of a
  nested function) throws `InternalError: TypeError: redeclaration of var X` at call time: use `let` or `var` (r1108cge,
  r1113 pg_solver_probe.js, pwg_probe.js). A `function f() {}` declared inside an `if` / `else if` block of a probe
  command is undefined inside that block's `forEach` closures ("f is not a function, it is undefined"): use `let f =
  function () {}` (r1103w `/zq under`).
- Two script packs each have their own `Object.prototype`, so `Object.getPrototypeOf(v) === Object.prototype` in a
  startup helper is false for every object a server script builds: use `Object.prototype.toString.call(v)`.
  `tools/rhino_scope_test/run.sh` runs a snippet in the pack's Rhino with two scopes (r1106cbb).
- JDK private collection classes: calling a member on what `Collections.unmodifiableMap(...).entrySet()` (or any
  `Collections$Unmodifiable*`, `HashMap$KeySet`, ...) returns throws `IllegalAccessException ... cannot access a member
  of class java.util.Collections$UnmodifiableMap$UnmodifiableEntrySet`. Copy into public classes first: `new
  HashMap(map)`, then `new ArrayList(hm.keySet()).forEach(k => hm.get(k))` (r1103w `/zq under`).
- A `/cmd` argument is a Java String: `String(arg).trim().split(/\s+/)` before a JS regex split, or it never splits
  (r1108hh, r1113 zc4).
- Ambiguous overloads (`The choice of Java method ... is ambiguous`) and fixes: `Entity.setDeltaMovement(3 numbers)` (use
  the 8-argument ItemEntity constructor); `moveTo(5 numbers)` resolves to `teleportTo` (use `absMoveTo`);
  `BlockPos.relative(dir, n)` and `Direction.getStepX` (step by axis by hand); `ItemStack.is(TagKey)` and
  `BlockState.is(TagKey)`, whose explicit-signature form is not remapped either (use
  `ForgeRegistries.X.tags().getTag(key).contains(...)`); `new ItemStack(item)` (use `item.getDefaultInstance()`);
  `AllDisplayBehaviours.sourcesOf` and `ChrononHandler.of(blockEntity)` (call by signature, e.g.
  `$Cls['of(net.minecraft.world.level.block.entity.BlockEntity)'](be)`); `isFluidEqual(fs)` (ItemStack overload)
  (r1107cc, r1107tp, r1113, r1115). `Entity.distanceToSqr` with 3 numbers picks the `Vec3` overload (`m_20238_`) and
  throws: compute the distance from `getX/getY/getZ` (r1111 `hh_crow_probe.js`). `new SimpleContainer(2)` resolves to
  the varargs constructor (size 1) (r1115). `JsonObject.addProperty('k', 400)` and `addProperty('k',
  Integer.valueOf(400))` both write the STRING "400.0": use `json.add('k', JsonParser.parseString('400'))` (r1107cc).
- Creative Atmosphere `CropSeasons.typeOf` / `displayTypeOf` / `fertility` are overloaded (BlockState, ItemStack, Level
  forms): call them by signature, `CS['typeOf(net.minecraft.world.level.block.state.BlockState)'](state)` (r1211w1;
  `tools/scratch_query/csf_probe.js`).
- Names Rhino does not reach: `Ingredient.getItems` (use `getStacks().toList()`); `ItemStack.getTag` (use `getNbt()` /
  `.nbt`; on a stack from `getMainHandItem()` or `ItemEntity#getItem` "Cannot find function getTag": save the stack to a
  CompoundTag); `ItemStack.hasTag()` (read `.nbt`); `level.getGameTime` (use `getLevelData().getGameTime()`);
  `getStringUUID`; `DamageSource.getMsgId` (read the field); static getters like `ModdedFluids.acid()` (look fluids and
  items up by registry id) (r1107cc, r1107tp, r1108hh, r1113, r1115). `java.lang.Integer` as a bare global throws an
  uncatchable error inside a command handler: use `Java.loadClass` (r1107cc).
- MCA villagers (r1206pr `rft_probe.js`): `getUUID()` is "Cannot find function" (MCA's EntityRelationship declares its
  own unmapped `getUUID`): use `FamilyTree.get(level).getOrCreate(e).id()`; a player's Brain has no HOME (`getMemory`
  throws "Unregistered memory fetched"); a static method overloaded on `int` and an entity type (the fork's
  `BedOccupancyTracker.getSlot`) picks the `int` one: call `$C['getSlot(net.minecraft.world.entity.LivingEntity)'](e)`.
  A probe changed mid-run is not recopied by `qrun.py run` (it copies only a missing file): copy it and `/reload`.
- Vanilla: `tp NAME 9 -60 11` centers whole numbers (x 9.5); write coordinates with a decimal point. A player lying
  down sets its spawn to that bed (`spawnpoint` after the lie-down to test a different spawn bed) (r1206pr SQ-RFT-07).
- `ForgeRegistries.ENTITY_TYPES.getKey(e.getType())` and `Registry.ENTITY_TYPE.getKey` return `minecraft:pig` for every
  entity from Rhino (a contraption scan reported "contraptions 0" for a working bearing; r1113 pwg10b, r1114 `zc3
  portals` read 0): use `e.getEncodeId()`. KubeJS `entity.getType()` returns the id string (r1108cge). A goal's
  `String(goal)` is `Class@hash`; use `getClass().getSimpleName()` (r1111; note `getClass()` is class-filtered in other
  probes, r1103, r1113). Avoid `getClass()` in probes.
- FluidStacks: KubeJS converts every FluidStack argument and a raw one does not survive (`fl.isFluidStackIdentical(fl)`
  is false; IE's `FluidTagInput.testIgnoringAmount` / `BottlingMachineRecipe.findRecipe` / `RefineryRecipe.findRecipe`
  rejected everything, which made every IE fluid recipe look broken): pass `Fluid.of(id, amount, nbtString)`
  (`cc_seqasm_probe.js` `zsaFluid`; r1107cc). A Forge `FluidStack` built in a script can reach `fill()` as a
  non-matching stack (accepted 0; use `Fluid.of(id, n).getFluidStack()`, r1108hh) or arrive EMPTY in Java (r1113): fill
  tanks by writing their NBT (`TankContent`, `InputTanks`, `Tanks`) instead.
- KubeJS `stack.enchant(...)` returns a COPY. Create's `SequencedAssemblyRecipe.advance` is private: walk an assembly
  with the public `SequencedAssemblyRecipe.getRecipe(level, stack, type, ProcessingRecipe)` and the step's
  `rollResults()` (`/zsa <id>`) (r1107cc).
- KubeJS 1902.6.2-build.73 never posts `ServerEvents.afterRecipes`: a listener there never runs (no error either)
  (r1106cbo).
- A probe that samples running goals misses a flee that ends during a `sleep` before the watch: start the watch right
  after the summon (r1111).
- Probe command arguments: `/cdevtest` box verbs take `dim=` (the retired `zq count` took an 8th argument, the
  dimension), default the caller's level, overworld from the console (r1106spfx). `zpwg ns` prints only the first 20 ids per registry; `zpwg ns <ns> all` prints every id
  (r1114). `/syt` with a tool string carrying NBT (`id{...}`) throws "An unexpected error occurred": use
  `<id>@fortune=N` (r1115). `/cbo effects` counts ITEM namespaces of the Armor / Tool Effects rows; a mod that only
  contributes effect ids never appears there (r1106cbo).

## Mod-specific behavior

- Loose items in new land are not always drops: Terralith's `underground/witchhut_01.nbt` saves 2 moss carpets as item
  entities. Read `Age` (`data get entity`): thousands of ticks right after the chunk loads means a template (r1223).
- Immersive Portals builds its own nether portal block, the Nether side first, seconds after the portal attempt line: sleep
  before counting portal blocks, and expect `Broke NetherPortalEntity` lines at cleanup (SQ-W2G-01, r1204).
- Alex's Mobs trader deadlock: a structure piece adds a wandering trader while its chunk generates, Alex's Mobs may add a trader
  elephant, and `EntityElephant.canSpawnWithTraderHere` reads the live level, so the chunk waits for itself (server hangs).
  `tools/scratch_query/srv_scripts/zz_am_trader_deadlock.js` (copied by `prep_srv.sh`) sets the elephant chance to 0 on scratch
  servers; remove it when the pack fixes the bug (r1204).
- Create: machines placed before their creative motor often stay at speed 0: place the motor (and shaft or gearbox)
  first, then the machine, and read `speed` before relying on it; creative motor default is 16 RPM (r1113). A mixer or
  arm turns only from a meshing cogwheel, not a gearbox under it; an undrained millstone deletes outputs once its slots
  fill (r1113 pwg17, c4_ar). Fluid tanks ignore bucket use from a bot, vanilla water included (r1108hh). Create 0.5.1's
  value box input handler skips `testHit` for a FakePlayer and replays the click as `BlockState.use` at the block
  centre: a probe clicking a value-box block (modular display slots) must call `BlockState.use` itself (r1113).
- Create Gravity 1.2.0 on a dedicated server was inert until a `/reload` (its biome list is built only on
  TagsUpdatedEvent after its server config loads); Common 2026-11-08 00:49 builds it at server start, so with an older Common
  a gravity row needs a `/reload` first (r1108cge). The low-gravity modifier is added only while an entity falls (on the
  Common-only set it was never added at all, TODO `creativecommon/publish #3`; r1107cco) and is transient: `data get
  entity ... Attributes` never shows it; read it with `attribute <target> forge:entity_gravity get` (0.016 = factor
  -0.8) (r1108cge).
- MCA replaces summoned villagers, so `kill @e[type=minecraft:villager]` misses them (kill by box) and they regenerate
  (compare health as deltas) (r1113). With `overwriteOriginalZombieVillagers` true a summoned
  `minecraft:zombie_villager` is replaced on join by an MCA one that has lost its vehicle and `ConversionTime` (-1):
  summon `mca:male_zombie_villager` directly; it converts to `mca:male_villager` (match `type=#zq:villagers`). Tags do
  not survive the conversion (r1114).
- `summon mca:male_villager ... {NBT}` skips MCA's spawn setup (vanilla runs it only for a summon without NBT): no
  clothes or hair texture (the body draws magenta and black, log `Failed to load texture: minecraft:`) and ageState 0,
  a short villager under a level crosshair. In client rows put `ageState:5,gender:1,clothes:"mca:skins/clothing/normal/male/farmer/0.png",hair:"mca:skins/hair/male/5.png"`
  (plus `gene_*` floats) in the NBT, aim at the legs (pitch 20 at 3 blocks) and right-click with `{"use": "entity"}`,
  which fails when no entity is targeted (`use: true` falls back to the held item: `item -> PASS`) (r1221gc
  CQ-CMP-70). A villager with AI walks off in the seconds before a later `effect give` slowness: pin it with
  `Attributes:[{Name:"minecraft:generic.movement_speed",Base:0d}]` in the summon (r1221g SQ-CMP-71, 4.7 blocks).
- Alex's Mobs crows pick up ground items and fly off with them; with `spawn-animals=true` a "missing" dropped item may be
  in a crow's HandItems (find it with `region_ids.py` on `entities/`) (r1111).
- Serene Seasons melts open-sky ice and snow at any randomTickSpeed (seasonal surface melt), which confounds every melt
  row: no-source controls melt too. Put a glass block right above every ice or snow target (Serene Seasons skips covered
  blocks) and keep one roofed no-source control per batch. Generators: `tools/scratch_query/melt_gen_p3r.py` (r1115).
- Rare Ice (`config/rare-ice.properties` `allowInsertingItemsToIce=true`) takes a right click on `minecraft:ice` with any
  item and turns the ice into `rare-ice:rare_ice` holding it: a row that clicks plain ice tests Rare Ice, not the item;
  set `allowInsertingItemsToIce=false` in the srv copy (read at common setup: restart) to test the item's own code
  (r1116 phase 3). A bare `setblock rare-ice:rare_ice` becomes plain ice; it needs an item in its block entity (r1115).
- Bare tilled end stone (Ender Crop's after the swap) turns back into end stone on its first random tick (r1115).
- Botany Pots 9.0.44: right-clicking a pot opens its GUI (nothing inserted); `getRequiredGrowthTime` is on
  `be.getInventory()`. Use `/syt potset` and `/syt pot` (r1115).
- Supplementaries jars refuse Forge water through the fluid handler; write
  `FluidHolder:{Fluid:"minecraft:water",Count:4}` (r1111).
- Gun portals: the heartbeat is phased per portal and the tick count restarts at load, so a long `heartbeatSeconds` beat
  can fire seconds after Done: rows that read saved portals after a restart need a beat longer than the read (600)
  (r1114). Gun portals despawn on reload. Plain ignition fails by design: light frames with
  `creativemagic:flint_and_terrasteel`. A walkable wall portal from `zc3 shoot`: 2.5 blocks from the wall, pitch 20
  (r1115 phase 10).
- Translated donor data can vanish silently: a port that converts upstream data at load may drop whole files (debug.log
  only). `/loot spawn ~ ~ ~ loot <ns>:blocks/<block>` = "Dropped 0 items" is the quick check (r1107tp).
- A mixin applies only when its target class loads. Pathfinding targets (`NodeEvaluator`, `WalkNodeEvaluator`) load when the first mob paths, about 1 s after `Done (`, so a mixin-count check right at boot misses them; summon a mob and wait first (SQ-CMP-01). Client-only targets (Supplementaries `BreezyCompatImpl`, called by a ticking wind vane) never apply on a dedicated server: check the gate, not the apply line (SQ-CMP-23, r1123cx 2026-11-23).
- A drive refused at start (RUNNER claim) still leaves `perf/runs/RUN/drive/state.json`, so the next `drive start` of the same id refuses with "state.json exists": `drive resume RUN` it (r1123cx 2026-11-23).
- `todo.py set|log` take the row id as separate words with the `#n` last (`todo.py log decor-and-framed-blocks "#3" TEXT`); a quoted `"family #3"` one-word id answers `row id like "food/salt #3"`.

- **NumaRevive downs players instead of killing them** (r1129g, 2026-11-29): with `numarevive` in the set, `/kill` and any
  lethal hit put a player into its critical state (Health reads 20, no death, no corpse; `damage = false` ignores later
  hits) until `death_time` (30 s) runs out. A row that needs a player death (corpses, death drops, respawn) drops it:
  `serve --drop "numarevive-*.jar"` on a client, `-"numarevive-*"` in a server modset.
- **Create Gravity without Compat on a dedicated server** (r1129g): its biome list is built only by Compat's
  `CreateGravityServerStartMixin`; a set without Compat gets no low gravity until a `/reload` (wait for
  `CreateGravity/]: Reloaded configuration`).
- **Slow-tier melts are 5 % rolls** (r1129g): packed ice and shaped AP packed ice step on `slowMeltChance` 0.05 about
  every 100 ticks, so a 6000-tick wait misses a block about 4.6 % of the time; use 24000 for a row with several cells.
- **Sticks and blaze rods are no use-probe items** (r1130pub SQ-PS15-27b): Supplementaries `[tweaks.placeable_sticks]`
  places them as `supplementaries:stick` on the clicked face (use CONSUME, hand empty, target block unchanged). Probe a
  "keeps the item" use with flint or an emerald; books and gunpowder are placeable too.

## Worldgen and structures

- `chunky world NAME` with a dimension the server does not have changes nothing, and `chunky start` then runs in the overworld: the row's
  `waitlog Task finished for NAME` waits its full hour on an idle server (r1228b, `f_world`: a section's `@@prep` line had been replaced by
  another section's). Compare the dimensions a section uses with those its `@@prep` writes before the boot, and watch for a silent log.
- `/dumpall` (its trade dump) queues hundreds of treasure-map searches in Async Locator's one thread; a later `/locate` waits
  behind them for many minutes. Restart the server between the dump and any locate (r1204t).
- `/place feature` of a feature with a rarity filter (1 in 10) prints "Failed to place feature" most tries: repeat it 40 times, not 10
  (SQ-SALT-04, r1204c).
- A boot that reads the shipped biome solver cache logs only `inputs unchanged, reusing the last solve (disk)`: no `override` or note
  lines. Deleting the cache in the scratch copy no longer forces a solve: `WorldgenFiles.readGzipText` falls back to the
  copy inside the Creative jar when the instance file is missing (r1217bf). The cache key hashes the raw config text, so
  change the scratch copy's `biome_config.json` instead (an appended newline is enough; the solve takes about 10 s)
  (SQ-WG30-E03, r1204, r1217bf).
- New level-name per run = fresh world; any worldgen-registry or biome-layout change needs one. Repeat searches in the
  same world reuse checked chunks: use `execute positioned X 70 Z run locate ...` from a fresh far origin.
- Rare structures: pregen + offline beats `/locate`: `structureDensity` x4 in the srv toml, Chunky square, then read
  starts / pieces / biomes from region files (`tools/seabed_heights.py` nbt reader; it runs main on import, copy its
  `nbt()`; patch it to read type 11 int arrays). Earth-fill `log = ALL` lines also name starts checked during other
  locates. Give pregen waits a timeout (a third-party chunk-save CME once stalled Chunky forever).
- Creative Worldgen ends every structure search after `[worldgen.locate] searchTimeoutSeconds` (120 s shipped) whatever
  the batch's waitlog says: a row that needs a longer search sets that key in the srv toml before the boot (corn maze
  from the c4b spawn took 424 s) (r1114).
- `creativeworldgen:meta/*` are structure ids and `creativeworldgen:group/*` structure sets, not structure tags:
  `/locate structure creativeworldgen:meta/waystone_ruins` (no `#`); a group is checked through a member or `/cwglocate
  census <radius>` (the radius is required) (r1114) (partly checked: qrowlint.py flags an unknown `#tag` in row
  commands).
- Seed 8675309: spawn area is 76% ocean; 2144 -2592 is 92% land. structure_starts-status chunks have placeholder biomes
  (use getNoiseBiome). Jigsaw biome check point = center of the start piece.
- `locate structure #tag` logging `NamedSet(...)[[]]` = the tag is empty at runtime.
- Serene Seasons `/season set` takes CAPITAL sub-season names (`MID_SUMMER`); `mid_summer` is refused with "Enum
  constant must be one of ..." and the season never changes, so a season sweep passes falsely. Rows carry `reject Enum
  constant must be one of` (r1211w1).
- A `locate biome` point can sit just outside the biome at the probe's y (seed 8675309 savanna -> forest, taiga + 1 ->
  beach): read placed blocks with `/csf near` (first spot of the biome in the located chunk), not the bare point (r1211w1).
- Seed 8675309: the nearest Mushroom Fields is about 6150 blocks from spawn (-4272 63 -4430), at the edge of the 6400
  locate radius; one boot answered "Could not find a biome of type ... within reasonable distance" (that wording, not
  "could not find minecraft:X"). Locate it with `execute positioned -4000 64 -4000 run locate biome ...` (r1211w1u).
- Wild sugar cane counted 0 in single-biome zztest dimensions and in 128 x 128 river and beach squares of the real
  overworld (r1211w1): vanilla cane is removed and the pack's rarity-6 feature is sparse; a cold-biome absence row needs
  a positive control that actually grows cane before it can judge.
- `weather thunder N` does not make `isThundering()` true at once (the thunder level ramps over a few seconds), and
  `/season set` can end the weather: re-issue `weather thunder` after each season set, `sleep 8`, then read (r1211w1).
- Checks: `[structure-tuning]`, `[structure-frequency]`, `[pool-tuning]`, `[biome-merges]` lines; `dumpstructuregen` then
  `tools/check_structure_live.py`; `/cdevplace structures @ns ...` proves templates load.
- Earth fill judges (`efb_judge.py --except`): a bare `mine` in the regex matches every `minecraft:` id and hides all
  vanilla structures; write `:mines?\b|_mine\b` (r1103w). `/cdevtest under` lines (and the retired `[zq] under` lines) carry no dimension: keep Nether and End
  probes out of an Overworld judge's log window. `/place structure` stores no start and runs no earth fill, so a placed
  structure is invisible to `/cdevtest under`; earth fill rows need natural starts.

- `@phase worldgen` rows with `@group A` or `C` get a superflat world from the driver, so `locate` of a structure or biome answers "Could not find" in milliseconds (SQ-PST-12, SQ-TER-01b, SQ-META31-04b in r1129cmr). Such rows need `@group B` (or a fresh normal world) or a `/place` rewrite.
## Clients

- **Smooth clients (r1228b)**: capture clients start with 6 GB and 30 FPS (`run_captures.py` defaults). At 4 GB the full pack keeps about
  3.9 GB alive: 159 full collections took 149 s of 10 minutes, seen as 15 FPS and then 90. Measure before blaming the machine:
  `jstat -gcutil PID` (column FGC) and the load.
- The session that runs a game declares `session_role.py test`. In the `impl` role its own Stop hook starts the heavy checks beside the game
  after every reply (load 20 to 28 on 12 threads). Run the code checks yourself between launches.
- `click` goes through Forge's mouse events since r1228b (`Widgets.mouseDown`). Before, a click missed everything that listens to
  `ScreenEvent.MouseButtonPressed`, such as the diet bar: an older FAIL of that kind is the tool's.
- `T` in the creative menu opens the Search tab, as vanilla's chat key does: open `creative:inventory` again after a row pressed it. A plain
  `screen inventory` in creative opens Building Blocks.
- The capture driver fails a step whose command returns 0, so `data get ... Fire` reading 0 needs `"allow_fail": true` plus an
  `expect` on the text (r1223 FBB-35).
- Item searches and hovers are evaluated only in JEI, never in the creative menu search (owner, 2026-12-23): a row that
  checks a name, a search or a tooltip line searches in JEI and hovers the result there (CQ-GAP-02).
- (r1218a) `serve --world NAME` without `--world-src` deletes the save of that name and makes a superflat one, so `locate biome` finds
  nothing and an old world is lost. For real terrain give a new name and `--world-src` a server world (`perf/runs/<run>/sNN/srv/<world>`).

- Client launches run fullscreen so the mouse is captured (owner, 2026-12-13): `run_captures.py` and
  `eval_client.py setup` write `fullscreen:true` into the client's options.txt; `CE_CLIENT_FULLSCREEN=0` gives the old
  1280x720 window (r1213b).
- `run_captures.py serve --help` has no help mode: it launches a capture client (r1211w3a, r1211w3c). Read the
  script's docstring (`sed -n 1,60p`) instead, and check `game_jvms.sh` after any run_captures call.
- `item replace ... with ITEM 64` is refused for an item that stacks lower ("can only stack up to 16", Yuushya
  primitives): the row then shoots an empty screen; give the item's own stack size (r1211w1, CQ-YMB-09).
- A pair client teleported to a fixed y falls (survival): put a barrier platform under it first, `srv> fill {X1-1} Y-1
  {X3-1} {X1+1} Y-1 {X3+1} minecraft:barrier` (r1211w1, CQ-WE-37).
- Clean shots (owner rule 2026-11-30, r1130pub review: pigs afloat under Nausea at night, a full hotbar in frame): every
  client row that takes shots starts with `do {"macro": "clean_shot"}` (effect clear, `doDaylightCycle false`, `time set
  day`, `doWeatherCycle false`, `weather clear`, `clear @s`; capture_specs/_macros.json, inlined by `qrun.py client`)
  and ends with `do {"macro": "clean_shot_end"}` (both cycles back on). Not on rows that test effects, time or weather,
  or inventory contents (CQ-CC13-03, CQ-RPS, CQ-RPI-94, the trash-can rows CQ-CMP-36/-37, Corpse rows); those set their
  own state. The capture world is a void world with platforms near y 100: build a stone platform under anything a
  shot needs to stand on, and never leave a creative player above the void (CQ-CMP-41 died there, r1130pub).
- Rows that need a client AND a dedicated server up together are run by the agent (owner ruling 2026-11-16; the
  r1108cge2 note that they go to the owner is void): boot the run's own server, then the client with
  `eval_client.py launch ... ownsrv=PID` (r1115 phase 10), or `qrun.py pair` (qpair.py). Both JVMs are the run's own;
  nothing else may be up. One-off client steps: `tools/scratch_query/cli_do.py`.
- `eval_client.py` hard-links the instance `mods/`, so a jar only in build/libs is not in the client. A scratch world goes
  into the client with `sp_world.py` (allowCommands on). `qrun.py client` types chat via xdotool.
- (r1124w7) 421 jars started fine on 2026-11-25 (`run_captures.py serve`, the 4 unlisted jars dropped): the limit below
  is not current; count anyway and note it if a launch dies at window creation.
- 420 or more jars in the client's mods/ kill it natively at window creation (`*** stack smashing detected ***:
  terminated` in launch.out, about 23 s after launch, right after KubeJS "Loaded client.properties"); 419 start. Any jar
  tips it (Packet Fixer alone, Debugify alone, both swapped against Clear Void tested r1114). Count `ls GAME/mods/*.jar
  | wc -l` before a client launch; the instance mods/ had 421 on 2026-11-14.
- `eval_client.py setup` always copies `zz_perfeval_drive.js` into the client's server_scripts: it sets spectator and
  teleports the player every 30 s for 3 min after the join. Delete it before any gate or queue client batch (r1114).
- A throwaway client needs `config/debugify.json` (tpf_debugify_cfg.py): the instance has none, so Debugify would run all
  69 fixes, including MC-121706 that crashes the integrated server boot (r1114).
- This client log has no `Resource reload finished` line: do not wait on it to open a world (open by hand or wait on
  `Sound engine started` plus time) (r1108cge2).
- Typing: on a hitch, right after closing a screen or during a join hitch the opening `t` can land in the chat box (the
  command goes out as a chat message, `<Player> t/...`), letters can become hotkeys, or trailing characters are lost;
  `cmd` now waits longer and clears the line (r1108cge2, r1115 phase 10). A `/reload` in a client batch swallows the
  next commands typed during its hitch: install datapacks before launch (r1108cge2). xdotool `key space` is too short
  for the elytra jump: hold 0.3 s (r1115 phase 10).
- Client batches: `tp @s x y z` stays in the current dimension (use `execute in`); `fill` fails on chunks the player has
  not loaded, so arrive first; a creative player who is not flying still falls (put the camera on glass); typed summons
  are about 5 s apart, so use one `/function` for anything that must happen together (r1108cge2).
- Client speeds: read them from client position steps; server-side motion values for a real player are not the client's
  (r1115 phase 11).
- `do {"look": ...}` coordinates: see the Capture-driver `look` entry above (whole number = block center, decimal = exact; CQ-TSL-02, r1123cx 2026-11-23, superseded by generators-and-tests #61).

- `do {"look": {"from": ...}}` `from` is the eye position: on a floor whose top is y -61 use y -58.38; `-60` puts the
  feet in the ground and a survival player suffocates. A death screen makes every later `screen` step time out (601
  ticks), across rows and batches: respawn with `tools/scratch_query/batches/r1124w7/respawn.qb`. Put a survival
  player on the floor (`tp`) before `gamemode survival`, or fall damage kills it the same way (r1124w7).
- `--config FILE:SECTION:KEY=-1` on an int key below its range is clamped to the range bound by Forge 43, not reset to
  the default; a wrong type (`KEY='"x"'`) resets it to the default (r1124w7, CQ-RPS-15).
- Capture-driver `look` takes `"x y z"` or `[x, y, z]` (arrays since generators-and-tests #61; before, "bad step:
  null"). `cmd` steps that legitimately change nothing (`/gamemode` to the same mode, `/fill` on
  air) fail unless `"allow_fail": true`. `wait` over 600 ticks times out: split it (r1206cs).
- Client heap: with the 2026-12-06 jars (Cold Sweat, Creative Atmosphere, Frostbitten Backport) the 4 GB default died with
  OutOfMemoryError (Distant Horizons world gen, then JEI plugin load without it): `serve --xmx 6G --drop
  'DistantHorizons-*.jar'` (r1206cs). r1208oxd: `--xmx 6G` alone (Distant Horizons kept) joined and ran 34 rows. `qrun.py pair` launched its client at the default and never joined in 590 s.
- Capture client, dead player (r1209ff; driver fix generators-and-tests #58: every run_captures test and every qrun
  client row now starts with a `{"respawn": true}` step that respawns a dead player into creative flight and zeroes
  fall distance and fire on both sides; a player still dead after 200 ticks stops the batch, `ABORT: player dead`.
  A death inside a row stays allowed, so `wait screen:DeathScreen` rows work; the result gets `player_dead`). Before:
  no batch respawned a dead player and later rows run on a removed player (position packets to a removed player, no Spice of Life capability), so food tooltips throw FoodListNotFoundException or UIElement.render NPEs and the client crashed three times; fall distance also carries across `/tp`, so a survival row can die on a platform. `doImmediateRespawn true` in the capture world (batches/r1209ff/setup.qb) keeps a death from looping on the death screen, but over a cleared spawn area it loops deaths; give survival rows a respawn and a fall-distance reset (generators-and-tests #58). The death screen also makes every later `screen close` time out.
- Capture driver heartbeat (generators-and-tests #60, fixed): a daemon thread writes `state.json` every 2 s with `time`
  (the write) and `tick_time` (the last client tick). chan.py gives up when `time` is over 60 s old (JVM gone) or no
  client tick came for 900 s (hung), so a `/reload` after F3+T that blocks the client thread a few minutes is waited
  for (r1209ff CQ-CR-07 aborted on the old 60 s tick heartbeat). A driver jar older than the fix still has the 60 s limit.
- The driver `eat` step (generators-and-tests #57, fixed) counts a serving as eaten on Forge's finish-using event, any
  change of the held stack (count, item, data) or a hunger or saturation rise, so multi-serving cans and foods that
  return a bowl read as eaten; the note says which. Capture world (#59): `run_captures.py serve` deletes
  `GAME/saves/<world>` on every launch and the driver creates a fresh flat world, so a damaged spawn area or a
  persisted `doImmediateRespawn` lasts one launch only (not with `--world-src`, whose copy is kept).
- `tooltip_text` reads the final lines (generators-and-tests G6a): the ItemTooltipEvent lines plus the item's tooltip
  image, then Forge's `RenderTooltipEvent.GatherComponents`, as the screen does before drawing; so Quark's saturation
  word (Intoxicating Drink, Disgusting Snack) and the pack's render-time edits (Raspberry Pie's Diversity line) are in.
  A non-text component reads `[ClassName]` (Quark's `[FoodComponent]`); `"gather": false` gives the old lines.
- JEI screens take fluids: `jei_uses:fluid:<id>` / `jei_recipes:fluid:<id>`; an id with no item but a fluid
  (`jei_uses:create:potion`) is taken as the fluid (generators-and-tests G6a).
- `srv>` / `cli>` / `srv:expect` lines run only in `qrun.py pair`: a plain client or server run marks the row
  INCONCLUSIVE (HARNESS) instead of sending them to the one game, and `qrun.py lint --client` reports E pair unless the
  file name or the row's @group says pair (generators-and-tests #62).

- (r1210c) Capture batches: `tools/scratch_query/batches/r1210c/reset.qb` (respawn if dead, creative on the floor,
  clean_shot, `gamerule fallDamage false`, loose entities killed, origin cleared) between every `qclient_list.py`
  line kept a whole client pass alive; without fallDamage off, survival rows still died of fall damage inside the row
  on their y 100 platforms and the client crashed on the dead player (generators-and-tests #58).
- (r1210c) `look.at` names the block itself: an `at` y of 101 on a block whose top is 101 (block y 100) aims at the
  air cell above it, so `use` and `target` hit the floor or the block behind (CM-10, CQ-FF-10, FF-16, CQ-PL-10,
  CQ-WL-08). `look.from` y is the eye: on a y 100 floor top use about 101.6 (FBB-01b, -07b, -10b).
- (r1210c) Client id lists: some `CQ-` rows are server rows (`@client false`, pbot verbs, `@group A`: CQ-PSU-05,
  CQ-WC-06, CQ-SINK-*, CQ-RPI-01, -39, CQ-OB-04, CQ-SLT-02); check `@client` before planning a client launch. Client
  RES dirs sit one level deeper (`perf/runs/RUN/client/*_res/`): a "never run" filter on `perf/runs/*/*_res/` misses them.
- (r1210c) Pair rows: lines logged during the join (`[trade sync] applied`, `sent N trade list(s)`) come before the row
  window opens; `waitlog` / `expect` miss them, use `cli:bootexpect` / `srv:bootexpect` (CQ-TSY-01).
- JEI's `@` search filter matches the mod NAME, not the mod id: `@create_dd`, `@railways`, `@immersive_weathering`
  find nothing even for kept items; use `@dreams`, `@steam`, `@weathering`, `@squared` and add a kept-item control
  that expects `n [1-9]` (r1211w2 PF-45).
- A `--world-src` copy of a big real save with Distant Horizons on the client: the first join sat in JOINING over 7 minutes
  (JEI tooltip indexing on the render thread, integrated server "Can't keep up"); `--xmx 6G --drop
  'DistantHorizons-*.jar'` served in 3 minutes (r1211w2).

- `qrun.py pair` starts its client at `CE_PAIR_XMX` (default 6G): with the pair server that is about 2.5 + 7.2 GB RSS
  and pushed swap to 9 GB with 19% IO wait on the 14 GB machine; rows then fail on "moved too quickly" kicks. Start
  pairs with `CE_PAIR_XMX=5G` and MemAvailable >= 8 GB (r1211w2b C3_pair).
- Captured tooltip lines can carry `[ItemModelComponent]` / `[AttributeComponent]` placeholders: the name sits on line
  1 padded and attribute lines (`+2 Armor`, attack damage) are not in the text; check names with `\d: *Name *$` and
  read attributes by shot or a server probe (r1211w2b CQ-CSW-76, -96, -97).
- A world with cheats off for operator rows (IP-64): copy a stopped scratch server world unpatched and serve it with
  `--world-src DIR --world NAME` (sp_world.py turns cheats on). Pause menu widgets read "Open to LAN", then
  "Allow Cheats: OFF" / "Start LAN World" (r1211w2b).
- The capture driver's `look at X Y Z` aims at the block center (y + 0.5): thin blocks (coaster, potted plant, wall
  lattice) are overshot and the ray hits the floor behind; give a decimal point inside the shape (`at "x 101.03 z"`).
  An eye y of 102.6 over a y-100 floor puts the feet inside the block (use 102.62). `player_pos` and `target` READ
  payloads carry no `player_pos ` / `target ` prefix: expect `\S+ 102(\.0+)? `, `block minecraft:oak_log`. A
  survival row in the void capture world needs its own floor and `fallDamage false`, or a fall death crashes the client
  on the next Spice of Life screen. `screen jei_recipes:ID` takes no NBT (ResourceLocationException) (r1211w3a).
- A setup `tp` in a pair row is followed by server "moved too quickly! 20.2,1.0,-6.0" lines (the full tp delta);
  a sprint reject must allow those: `moved (wrongly|too quickly! -?\d\.\d+,)` (r1211w3a CQ-SRM-04, CQ-BR-12).
- `click_widget {"class": "Button", "n": 0}` matches every class whose name contains Button, such as the page arrows of a
  book (`PageFlipButton`): print `{"widgets": true}` first and count n in that list (r1228b CQ-RPI-131).
- A capture `do {"hover"}` followed by a separate `shot` loses the hover: use `shot NAME hover=x,y`,
  `hover=center:x,y` (from the middle of the screen, the same at every GUI scale), `hover=gui:x,y` (container screens), or
  `hover=jei:ID` for an entry of JEI's list (item tooltips are judged only there; owner, 2026-12-23). In the creative
  inventory, slot 36 is a grid item, not the hotbar (r1222c CQ-CMP-71).

## Perf and timing

- Boot-to-boot time spread is about 9 s: compare means of 3+ boots for A/B timing (`bench_boot.sh`).
- Perf numbers: per-stage ChunkGeneration means are wall time on contended threads; compare pregen wall time and
  time-to-N-chunks. A run with high idle MSPT = busy machine: discard it.
- The perf suite measures `mods/` jars only; pass `PERF_JARS="a.jar b.jar"` (tools/perf/suite/server.py) for build jars,
  and copy the jar under test aside first (another session may rebuild build/libs mid-run) (r1115 phase 11).

## Old-save fixtures

- Build an old save from the release jars (`deploy/latest/mods/`) plus the config and kubejs trees of the release commit
  (`git archive`); drop every jar not in `deploy/latest/verify/server.installed.sha1` (Biomes O' Plenty needs the
  TerraBlender stub only the new Worldgen nests; Devtools is built against the new Common).
  `tools/scratch_query/nsm_fixture.sh` does this (r1111 NSM).
- A copy of a real save keeps the save's registry snapshot: ids it names that the jars lack are one-state Forge dummies,
  so block-state counts on it are skewed; measure state counts on a fresh world (r1211w2 PF-43). Prune a save copy to
  the region files the rows need (r.0.0 / r.0.-1 with entities and poi) and leave out `data/DistantHorizons.sqlite`
  (7.3 GB -> 58 MB for Workspace).

## Disk cleanup during a live drive

- `qclean.py --old` keeps the whole live run, so freeing a running drive's finished steps is by hand. `qrun.py drive
  status` numbers steps from 1, but step dirs start at `s00`: status step N running = dir `s(N-1)`. Stop a hand
  cleanup at `s(N-2)`. r1201d (2026-12-02) deleted three running steps' worlds this way and lost five results.

- **A wait loop that greps for its own command (2026-12-07, r1206pr):** `until ! pgrep -f "perf_suite.py run X" ...`
  inside a `bash -c` matches the loop's own command line and never ends (7.5 h lost). Wait on the recorded pid
  (`while kill -0 PID`), or run the tool in the foreground of a background Bash call so its exit is the event.
- (r1208oxd) A `look` teleport can be followed by a drift of a few blocks before the shot (2.5 blocks on CQ-OXD-28):
  repeat the look 2 ticks before `shot`, and check the sidecars with `tools/scratch_query/capture_drift.py BATCH SHOTDIR`.
  `shot NAME hide=hud` keeps the hand and crosshair out (qrun passes the list to the driver's capture).
- (r1210pb) `qrun.py pair` clients now launch with `--xmx 6G` (`CE_PAIR_XMX` overrides). A pair client that sits at "Connecting to 127.0.0.1" with a silent log has usually been dropped by the server: read the server's `lost connection: Internal Exception` line first (r1210pb: a custom Ingredient without a serializer broke the recipe sync, creative-brewing #4) and stop your own pids; qpair keeps waiting.
- (r1210pb) NBT of an effect prints `"forge:id": "<effect>"` before `Amplifier`, and `cdevtest break` / `state` replies are unquoted for plain blocks (`before=minecraft:x`, `state=minecraft:air`): write `\"?` and order-free lookaheads.

## Long runs beside code sessions (r1212)

- (r1212) `prep_srv.sh` swaps in any build jar newer than `mods/`, so a code session rebuilding jars mid-run can hand a
  later step a half-changed jar (slice 4: Creative Common `NoSuchFieldError: ITEM_REGISTRY` at boot). For a run longer
  than a few hours, copy a known-good step's pinned jars to `perf/runs/RUN/jars/`, `drive stop`, and resume every later
  drive with `OVERRIDEJARS` pointing there.
- (r1212) `qbacklog.py` marks a row as client only by the `CQ-` prefix; client rows with other ids (YMB-*, CSW-*) land
  in the server drive and fail with no capture driver. Check the plan's server block for files with a client
  `@@phase` before starting the drive.
- (r1213b) `drive status` can say "driver not running" for a few seconds after a `setsid` `drive resume` (before the
  driver writes its pid). Never answer that with a second `drive resume`: read `drive/drive.log` for a fresh `resume`
  line first. Two drivers fight over one JVM ("a game JVM is still up") and the row in flight ends CRASH.
- (r1212) A `qrun.py drive` started with `setsid` keeps running when a foreground `timeout N` probe of `drive resume`
  is killed; check `drive status` before restarting, so you do not start a second driver.

## Silent servers, headers and JVM checks (r1212L)

- (r1212L) A server that goes silent mid-row is either a long `cdevtest tickwarp` (a 72000-tick warp took 17 min) or a
  real hang. Two `jcmd PID Thread.print` dumps a few seconds apart tell them apart: a warp shows the "Server thread"
  RUNNABLE in different tick code; a hang shows the same parked stack. Save the dump in the step's `_res/` dir before
  killing your own server. The r1212L hangs were a product deadlock (agent note
  feature_writeup/agent_notes/entity-join-world-read-deadlock.md), found this way.
- (r1212L) The row whose waits time out is not always the row that hung the server: the previous row's last command
  may be the trigger (CSW-36's far forceload froze the server; CSW-43 only showed the stall).
- (r1212L) Row headers must be `## ID | title`. `## ID (note)` (no `|`) parses as the id "ID (note)": `--rows ID`
  selects nothing, and the row's `@group B` is read as group A, so it runs on the wrong world (9 rows skipped, 9 on a
  flat world). Fix the header (`sed -E 's/^## ((SQ|CQ)-[A-Za-z0-9]+-[0-9A-Za-z]+) (\([^|]*)$/## \1 | \3/'`).
- (r1212L) Drive step N runs in folder s(N-1) (step 129 in `s128`): give judges folder ranges, not step ranges.
- (r1212L) `game_jvms.sh` used to count another session's single-file `java PerfParse.java ...` runs (seconds each,
  cwd the instance root) as game JVMs, and `drive start` refused. It skips `java X.java` launches now.
- (r1212L) `scratch_timer.py start RUN` right after a refused `drive start` arms a timer for a drive that never ran;
  it reports TIMER-DEAD later. Start the timer after `drive status` shows the driver alive.

## Long client lists (r1215)

- Each `/reload` in a single-player client keeps about 430 MB of heap (performance-and-server #48), so a 6 GB capture client dies after three to
  five, mostly with full GCs back to back and no crash report. Run long lists with `tools/scratch_query/client_chunks.py LIST RESDIR --chunk N -- SERVE
  ARGS`: a fresh client every N batches, one retry of a batch after a client death.
- Driver READ values carry no name in front (`player_pos`, `held`, `effects`, `slot_item N`, `target`): an `expect` that starts with the
  verb name never matches.
- `press` takes a full mapping name, matched with its case (`key.togglePerspective`), or a physical key name (lowercased).
  The pack's camera key is Shift+V (`{"press": "v", "shift": true}`), offhand swap `f`, Curios `g`.
- `look.from` y is the eye: floor top + 1.62. A survival player killed by `/kill` is downed for 30 s by NumaRevive: go creative first. Close any
  screen at the start of a row. `hover anchor gui` needs a container screen. One `wait` or `reload` ends at about 600 ticks.
- Read the launch notes in a batch's header and its TODO row before adding it to the shared client list: own-launch rows gave void
  verdicts, and a pinned row was run without the owner's word.
- `--drop` aborts a launch when its glob matches nothing, also when an earlier `--drop` already took the jar.
- `qrun.py judge` writes to the folder it is given: with reruns in their own folder, judge the rerun's folder, or the newest verdict stays LOOK.
- `shot_sheet.py --since "YYYY-MM-DD HH:MM"` keeps shots of earlier runs of the same row out of the sheets.
- Server boots too can hit the construction-time race (`ConcurrentModificationException`, 2026-12-16 in Create: Dreams & Desires): boot once more before looking for a cause.
- **Distant Horizons is off by default** in every throwaway server and client (owner ruling S18): keep it only for a row
  that depends on it, with `@@prep DH=1` (server batch), `serve --dh` (client), `qpair.py --dh` or `PERF_DH=1` (perf suite).
- The capture client needs `serve --xmx 6G --drop "DistantHorizons*"` with the full pack: the 4 GB default runs out of heap while the world opens (2026-12-16); keep Distant Horizons only for rows that test it.
- `{"use": true}` uses the held item, not the block or entity in view: light a portal or talk to a villager with `{"press": "key.use"}`.
- Forge 1.19.2 never calls `ForgeHooks.onPickBlock`; pick block runs in `Minecraft.pickBlock`. Hook the latter.
- The driver lets go of the virtual mouse and held modifiers at the end of every `do` line: a `hover` and the `press`, `click` or `type_into` that needs it go in the same `do` list (CQ-PET-10, 2026-12-17).
- `summon` with NBT skips the mob's own spawn setup: a Minecraft Comes Alive villager then has no skin (purple and black).
  Summon it plain, then `data merge`.

- (r1218c) The capture game's `upstream/` is a link to the instance's `upstream/`, so donor jars there (Via Romana 2.2.3) are in every
  capture launch; a "without the donor" row needs that link swapped for a folder of links without the file for its launch only
  (`batches/r1218/client_end.sh cpt02`). A list built from ids (`lists.py`) also took batches whose header asks for their own launch
  (bare Frostbitten, `--world-src` normal world, Distant Horizons kept, a config value): read each header before the list runs.
- (r1218c) A pair at `CE_PAIR_XMX=5G` still takes about 10.7 GB RSS (server 5.8 to 6.6 GB, client 4.9 GB): MemAvailable fell under
  1.5 GB on the 14 GB machine during both pair lines; start each pair only with the previous JVMs gone and memory back.

- (r1219a) A deployer takes its held item from `Inventory:[{Slot:0b,...}]` in the `setblock` data, read once before its first tick; `HeldItem` is only for the client, and a later `data merge` does nothing. Add `Mode:"USE"`: without it the deployer is in punch mode and leaves depots and belts alone (r1219c).
- (r1219a) `cdevtest use` prints the new `state=` too: a `count state=...` over use and state lines counts each target once more.
- (r1219a) The server world folder is `level-name` in server.properties (the run name), not `world/`: read it before writing files such as `computercraft/computer/N/startup.lua`.
- (r1219e) A train built with commands: the first bogey stands one block past the station mark (`TargetTrack`) in the direction of `TargetDirection` (1b is the positive axis), else `assemble` fails.
- (r1220a) `expect` reads one line at a time: a pattern over several lines never matches; count each value instead.
- (r1220a) A cat in Follow or Wander leaves the spot between two steps: `tp` it back before each `pbot interact`; Cozy refuses an owner more than 8 blocks off.
- (r1220dc) A jar built against a newer Creative Common needs that Common installed with it: Engineering with a new Common class (recolor/PaletteSwap) on the old Common broke the startup load of every jar's client scripts (NoClassDefFoundError in latest.log; client.log says "global.tooltips missing"), so all jar tooltips were gone. Before a client run, `jarstamp.py pending` must not list creativeCommon when a member was installed after it.
- (r1220dc) The driver's `press` with `"shift": true` puts shift in the event's modifiers only; code that reads the live keyboard (`KeyModifier.isActive`, `Screen.hasShiftDown`) sees no shift.

- (r1219c) Never edit a runner shell script while a copy of it runs: bash reads the file as it goes, so an insert shifts
  its read offset and the rest of the run executes cut-up lines. Run long chains from a copy (`cp X.sh RUNDIR/X.run.sh`;
  a copy four levels under the instance keeps a `cd "$(dirname "$0")/../../../.."` header working).
- (r1219c) The capture driver's `{"slot": N}` is 0-based (`hotbar.0` = slot 0): `slot 1` after `item replace ... hotbar.0`
  leaves the hand empty and `use` returns PASS on the block. Add `{"held": true, "expect": "main ID"}` after it.
- (r1219c) A row that sets up a timed process before the client reads its start state (an oven over a lit campfire,
  a furnace) can finish before the menu opens: place the heat source unlit and light it after the start reads.
- (r1219c) Launch notes hide in more places than headers: a row's own `@commands` (CQ-TT-04 `paletteDemo = true`) and
  `@modset` (CQ-CCB-03 reduced set) also ask for their own launch; check both before a list runs.
- `cdevtest state` shape_top is the block's outline shape (getShape), not its collision shape; never compare a player's y with it (r1222 CQ-SRM-04).

## Pair joins, JEI search and hollow passes (r1230)

- A pair client's join asks "Save your settings on this server?": the screen stays open and blocks walking, WTHIT and hovers. Start each pair
  row with `sleep 5` and `do [{"screen":"close"}]`. A player who died in the row before stays down: set creative, then clear the platform.
- In JEI's search `%` is a creative tab search with no result here (`%oak` finds nothing) and `@ends_delight` finds nothing; `oak` and
  `@minecraft concrete` work. A search with 0 results lets a "none of these is listed" check pass: first expect a count above 0.
- A row that opens a container must read something only that screen has (a slot, the title). BP-10 passed all its checks with no screen
  open. The lunchbox opens with sneak and use (`{"walk": 12, "keys": "sneak use"}`), not with a plain use.
- `run_captures.py serve --config creativecompat-common.toml:jei:orderReport=true` did not hold: set it in the running game's file with
  `qrun.py toml`, then `/reload`.
- `READ` output is matched line by line, so one `expect` cannot span two tooltip lines: write one expect per line.
