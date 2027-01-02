# Performance: always-on server recording and the per-mod report

Test prefix **PF-** · Last updated **2026-10-26** · Overall status **BUILT** (the Linux path works end to end on a
scratch copy of the server, the server report included; ships with the next deploy build; the Windows scripts are untested).
The pack's own JFR events (3.6, 2026-10-26) are built, headless-tested, scratch test queued (SQ-PF).

## 0. At a glance

The server records what it spends CPU time on, all the time, at a cost too small to measure: Java Flight
Recorder (JFR), built into Java, no mod. When it lags, `perf/dump.sh` on the server saves the last minutes to a
`.jfr` file. On the dev machine, `tools/perf/perf_report.py` turns that file into one HTML page that answers
**which mod's code the server thread runs, in which part of the tick, and how sure that is.**

| Part | Where | Status |
|---|---|---|
| Recording settings | `server/perf/ce-server.jfc` | BUILT; A/B-tested (section 6) |
| Launch options (+ arg-passing fix) | `user_jvm_args.txt` of a server set up by `tools/build_server_setup.py`; `server/LaunchServer.sh`, `.bat` (`JVMARGS` line) for a hand-copied one | BUILT; `.sh` tested with the real starter jar; `.bat` untested |
| Dump helpers | `server/perf/dump.sh`, `dump.bat` + `dump.ps1` | BUILT; `.sh` tested; Windows untested |
| Shipping | `tools/build_deploy.py` category `server` -> server root | BUILT; dry run lists the 7 files |
| Report | `tools/perf/perf_report.py` (+ `PerfParse.java`, `modindex.py`, `report_html.py`) | BUILT; run on scratch recordings |
| Server docs | `server/perf/README.md` (ships with the server) | written |
| Server report (crash/lag bundle) | `server/perf/report.sh` | BUILT 2026-09-30; live, crashed and watchdog paths tested on a scratch server; Linux only |
| Report intake | `tools/perf/ingest_report.py` | BUILT 2026-09-30; tested on the three scratch archives |
| Dump on exit | `dumponexit=true,filename=perf/exit` in the `JVMARGS` line | BUILT 2026-09-30; watchdog crash wrote a 254 MB recording |
| Pack events (exact tick, dimension, chunk-wait, KubeJS-script, entity-type times) | Creative Common `perf/` + 9 mixins, `ce-server.jfc` (3.6) | BUILT 2026-10-26 (Creative Common 1.1.03); JFR logic and report tested headless; scratch test queued (SQ-PF) |
| `/cdevperf status`, `/cdevperf dump [tag]` | Creative Common `perf/PerfCommand` (3.6) | BUILT 2026-10-26; scratch test queued |

**After a crash or lag (preferred):** on the server, `perf/report.sh` (section 3.5). Copy the zip here and run
`python3 tools/perf/ingest_report.py <zip>`, then open `perf/incoming/<name>/index.html`.

**Recording only:** on the server, `perf/dump.sh 10m` (or in game, as an op: `/cdevperf dump`, the whole kept window). Copy the file to `perf/recordings/` here. Then run
`python3 tools/perf/perf_report.py perf/recordings/<file>.jfr` and open `perf/reports/<file>.html`. Add
`--baseline perf/reports/<older>.summary.json` to see what changed between two recordings.

**Knobs:** the `JVMARGS` line (`maxage=30m`, `maxsize=512m`; delete the two `-XX:` options to turn it off) and
the sample period in `ce-server.jfc` (10 ms).

## 1. Overview

JFR is a profiler inside HotSpot, made for production use. Every 10 ms it takes the stack of a few running
threads, and it logs GC, allocation, lock waits and any custom events. Minecraft 1.19.2 defines its own JFR
events (`minecraft.ServerTickTime`, `ChunkGeneration`, `NetworkSummary`, `LoadWorld`). They fire in any
recording that enables them, not only in vanilla's `/jfr`.

A recording started with `-XX:StartFlightRecording` keeps a rolling window on disk (here the last 30 minutes,
at most 512 MB). `jcmd <pid> JFR.dump` copies it out without stopping anything; it took 0.5 s in testing.

## 2. Reference: what the report shows

Sections, in page order:

1. **Tiles**: tick time (median, p95, max of Minecraft's 100-tick average), estimated server-thread busy share,
   sample count, GC pauses, allocation rate.
2. **Timelines**: tick time, per-second busy share (estimate), CPU (JVM vs whole machine), heap after GC.
3. **Measured by the pack's hooks** (recordings from Creative Common 1.1.03 on; section 3.6): exact single-tick times
   (median, p95, p99, longest per second) and busy share, each dimension's share of the tick, chunk waits with
   the mod and call site that asked, KubeJS handlers by script and line, entity and block entity time by registered
   type with the positions of slow single ticks.
4. **Server thread: who does the work**: share of server-thread samples per mod, with a 95% range bar, each
   mod's top methods and who called it.
5. **Tick phases**: entity tick, block entity tick, mob spawning, random ticks, scheduled ticks, block events,
   raids, player packets, chunk system, Forge tick events, tasks between ticks, and so on, with the mods
   inside each.
6. **Event handlers**: the Forge handler each sample ran under, e.g. `LevelTickHandler#onWorldTick`
   (snowundertrees) or `KubeJSWorldEventHandler#levelPostTick` (all KubeJS `LevelEvents.tick` scripts together).
7. **Entities / Block entities**: the class whose tick was running.
8. **Busy seconds**: mod shares in the seconds where the server thread was at least 50% busy, against the
   whole window. This is the lag-spike view.
9. **Server thread waiting**: parks over 50 ms and lock contention over 20 ms.
10. **All threads**: every thread pool's share and its mods: worldgen (`Worker-Main`), Distant Horizons,
   netty, and so on.
11. **Allocation and GC**: MB/s of garbage per mod, collections, stop-the-world VM operations.
12. **Chunk generation**: Minecraft's per-stage timing.
13. **Hottest methods**: self time on the server thread.
14. **Method and limits**, plus any mixin frames that could not be traced to a mod.

Example (scratch server, 60 s idle, no players, 137 samples, so each share is +/- 5-8 points): KubeJS 21%
(`levelPostTick`), snowundertrees 12% (`SereneSeasonsHandler#tryMeltSnowUnderTrees`), sereneseasons 9%
(`RandomUpdateHandler#onWorldTick`), lootr 4% (`TileTicker#serverTick`).

## 3. What the pack does

### 3.1 Recording settings (`server/perf/ce-server.jfc`)

It is the JDK 17 `default` preset with these changes:

- CPU sampling every 10 ms (the preset uses 20).
- `OldObjectSample` off.
- `ThreadSleep` and `JavaMonitorWait` off, and `ThreadPark` only over 50 ms. Distant Horizons' idle threads
  otherwise log about 400,000 of these in 5 minutes, and the server thread barely uses them.
- The four Minecraft events above on; per-packet events off.

### 3.2 Launch options

- `-XX:FlightRecorderOptions=stackdepth=256,repository=perf/jfr-repo`
  - At the default depth of 64, 14% of worldgen stacks and 2% of server-thread stacks lose their root, which
    is the part that says which tick phase they belong to.
  - The repository lives in the server folder, so a crash leaves the last minutes there.
- `-XX:StartFlightRecording=name=ce,settings=perf/ce-server.jfc,disk=true,maxage=30m,maxsize=512m`

**Arg-passing fix, found while wiring this.** `server.jar` is NeoForge's ServerStarterJar. It runs Forge in its
own JVM and drops every `-X` option from `user_jvm_args.txt`, so JVM options only work on the `java` command
line.

- The pack's `LaunchServer.bat` cleared `finaljavaargs` before launching, so Windows servers started without
  `-Xmx6G`, or any other option at all.
- `LaunchServer.sh` meant to do the same, but its line `$FINALJAVAARGS=` only printed "command not found", so
  the options survived by accident.

Both scripts now keep the options on the command line on purpose.

### 3.3 Dumping

`dump.sh` finds the java process whose command line has `StartFlightRecording=name=ce` and whose working
folder is this server. It prints PIDs only, never command lines, because a client's command line holds its
login token. It then runs `jcmd JFR.dump` with that JVM's own `jcmd`. `dump.ps1` does the same on Windows by
command line alone; with several servers running it asks for `-ServerPid`.

### 3.4 Report pipeline

1. `PerfParse.java` streams the recording through `jdk.jfr.consumer` into TSV/JSONL files, cached in
   `perf/parsed/<name>/`. It accepts a file or a repository folder; a chunk that won't parse is skipped with a
   note.
2. `modindex.py` maps every class in the mod jars to its mod. It also reads each mod's mixin configs and
   `@Mixin` targets, so a merged method like `BlockStateBase#handler$cej000$customOcclusion` is credited to
   copycats. Checked against the client's `-Dmixin.debug.export` dump: 2009 of 2116 injected methods exact,
   90 shared by two candidates (both listed), 1 wrong, 16 unresolved. The index is cached in `perf/.cache/`.
3. `perf_report.py` walks each stack from the running method outward:
   - The first frame owned by a mod gets the sample. Library mods (Rhino, Architectury, ...) pass it on to
     their caller, and the outermost mod is recorded as the entry point.
   - Tick phases come from vanilla marker frames, with SRG names built in so no mappings file is needed. The
     most specific marker wins.
   - The window starts at the first tick (after `ServerStartedEvent` handlers such as WorldEdit's registry
     build) and ends when Forge starts stopping the server. `--include-startup` keeps both ends.
4. `report_html.py` writes one self-contained page: inline SVG and JS, light and dark mode, a table under
   every chart.

### 3.5 Server report: `report.sh` on the server, `ingest_report.py` here

One command on the server gathers everything a crash or lag investigation needs into one archive; one command
here turns it into a start page. Designed in [plan_1.0.3.md](plans_archive/plan_1.0.3.md) section 2 (PR).

**`server/perf/report.sh [window] [tag]`** (default window 30m) -> `perf/reports/<date>-<time>[-tag].zip`
(`.tar.gz` without `zip`). The table of contents is in `server/perf/README.md`. Behaviour:

- **Finding the server.** Any `java` process whose working folder is the server folder; PIDs only, never
  command lines. Running: the window ends now. Not running: it ends at the last write to `logs/latest.log`, so
  after a crash the excerpts hold the minutes before it.
- **Recording.** Running: `jcmd JFR.dump maxage=<window>`, or a copy of this run's `perf/jfr-repo/*_<pid>/`
  without jcmd. Previous run: the newest `perf/exit/*.jfr` from the last 24 h and the newest leftover
  `perf/jfr-repo/` folder from the last 24 h go to `previous-run/`.
- **JVM shutting down.** The watchdog's `System.exit` can leave the JVM alive for up to 10 s.
  `JFR.dump` then says "No recordings", and REPORT.md says the JVM is shutting down.
- **Logs.** `*.window.log` excerpts parse the Forge timestamp (`[30Sep2026 22:39:38.778]`). Lines without a
  timestamp (stack traces) go with the line above.
- **Redaction.** Every copied text file goes through one awk pass. It replaces, literally, the values of
  `password`/`token`/`secret`/`apikey` keys (4+ characters) from `server.properties`, `config/*.toml`,
  `defaultconfigs/*.toml` and `<level-name>/serverconfig/*.toml`. It also masks `/a.b.c.d[:port]`. A Forge
  "Incorrect key ... was corrected from {token=...}" line was caught too, since it holds the same value.
- **`files.sha1`.** Hashes (`find -L`, so symlinked jars count) let the intake name the version and list config
  drift without shipping any config.

**Dump on exit.** Found while testing: a watchdog crash exits through `System.exit`, JFR's shutdown hook then
deletes the repository folder, and the minutes before the hang were lost. Before this, the README said the
folder stays after a crash, which was only true for hard kills. `dumponexit=true,filename=perf/exit` writes the
recording on every exit. Checked on Java 17.0.20 and 21.0.7: `System.exit` writes
`hotspot-pid-<pid>-id-1-<time>.jfr`, and `Runtime.halt` leaves the repo folder instead. Gotcha: if `perf/exit`
doesn't exist, JFR writes a *file* named `exit`. The launch scripts create the folder and keep the newest 3.

**`tools/perf/ingest_report.py <zip | tar.gz | folder>`** -> `perf/incoming/<name>/index.html`:

- **Version.** The server's `mods/` hashes are matched against every `deploy/history/*.json`. The best version
  is shown, with "mods differ" when the match isn't exact. Changed / missing / extra files are listed for
  `mods`, `config`, `defaultconfigs` and `kubejs`.
- **Jars for attribution.** Each server jar is found by sha1 in `mods/`, `deploy/latest/mods`,
  `server_mods/`, `development/creativeCommon/jar_archive` and `development/creativeCommon/build/libs`, and symlinked into
  `perf/incoming/<name>/mods/`. `perf_report.py` then attributes with the jars that server actually ran;
  `deploy/latest/mods` is only an update payload now. Jars with no local copy are listed. Hashes are cached in
  `perf/.cache/jar_sha1.json`.
- **perf_report runs.** `perf.html` for the live recording and `previous-<run>.html` for each `previous-run/`
  entry, with `--name incoming-<name>[...]`. `--name` is new, so the parse caches don't collide on
  `recording`.
  - If the window after boot is under 30 s, or comes out empty, the run is redone with
    `--include-startup`. The tick-time event reads 0 for a while after boot, so a server that lagged
    straight after starting showed a 5 s window.
- **Timeline.** Tick time from the recording, with "Can't keep up" lines (orange) and crash reports (red) on
  the same axis. Server-local log times are converted with the `%z` offset in REPORT.md. A hung tick never
  completes, so a watchdog hang shows as a flat line up to the red mark.
- **Logs and crashes.**
  - Lag lines.
  - Crash report heads: description, exception plus 16 frames with the transformer lists stripped, and the
    mod jars named in the stack. On the 7 external-server reports in `debug/` this named Regrowth for the RNG
    crash and Collective + nohostilesaroundcampfire for the 2026-09-28 hang, as the hand triage did.
  - `hs_err` heads, KubeJS "Error occurred while handling event" grouped, exceptions by type, ERROR lines by
    logger with numbers normalised.
  - The Server thread from each live thread dump, and system.txt.

### 3.6 The pack's own events (Creative Common, 2026-10-26)

Closes the blind spots of sampling (section 4) with measured times. Creative Common defines ten JFR events
(`perf/PerfJfrEvents`), fired by mixins; `ce-server.jfc` enables them all. They show in the report's
"Measured by the pack's hooks" section, and in JDK Mission Control under Creative Engineering / Performance.

| Event | Hook (SRG) | What it records |
|---|---|---|
| `ServerTick` | `MinecraftServer#tickServer` (m_5705_), `ServerTickPerfMixin` | every tick's duration, tick number, players |
| `LevelTick` | `ServerLevel#tick` (m_8793_), `ServerLevelTickPerfMixin` | each dimension's part of the tick, loaded chunks, players |
| `ChunkWait`, `ChunkWaitStats` | `ServerChunkCache#getChunk` (m_7587_) and `getChunkFuture` (m_8431_) around `managedBlock` (m_18701_), `ServerChunkCacheWaitPerfMixin` | waits over 1 ms with the stack that asked; per second: cache misses, time waited, longest |
| `KubeJSHandler`, `KubeJSHandlerStats` | `EventHandler#listen`/`listenJava` and `EventHandlerContainer.<init>` (KubeJS), wrapping each handler in `KubeJSHandlerTiming` | calls over 5 ms (jfc threshold) with event, script and line; per second and handler: calls, time, longest |
| `SlowEntityTick`, `EntityTypeTicks` | `Level#guardEntityTick` (m_46653_), `LevelEntityTickPerfMixin`; totals on the type (`EntityTypePerfStatsMixin`) | ticks over 2 ms with type, dimension, position; per second and registered type: ticks, time, longest |
| `SlowBlockEntityTick`, `BlockEntityTypeTicks` | `LevelChunk$BoundTickingBlockEntity#tick` (m_142224_), `BlockEntityTickPerfMixin`; `BlockEntityTypePerfStatsMixin` | the same for block entities |

- **Switching.** `PerfEvents` reads from JFR once a second (at the end of a tick) which events a running recording
  enables; a hook whose events are off only reads a static boolean. A client or a server without a recording pays
  nothing else. Set `enabled` to `false` in `ce-server.jfc` to drop one; a recording started later with `jcmd` is
  picked up within a second. Events a `.jfc` does not name are on by their defaults (an older server `.jfc` records them).
- **Thresholds.** `ServerTick`, `LevelTick` and `KubeJSHandler` use JFR's own duration, so their jfc threshold
  applies. The slow-tick and chunk-wait events carry their time in a field and use fixed thresholds in `PerfEvents`
  (2 ms entity, 2 ms block entity, 1 ms chunk wait); their JFR duration is 0.
- **Totals.** The per-second totals are plain fields owned by the server thread and written as events at the end
  of the first tick after each second. KubeJS totals count server-thread calls only (client and startup scripts
  would race the flush); the slow-call event covers every thread. Totals are kept per event + script + line, so
  `/reload` reuses them.
- **Cost.** Two `System.nanoTime()` calls and a field update per entity and block entity tick (tens of
  nanoseconds), one event per tick and dimension, one per type and handler per second: an estimated 300 events/s and
  roughly 25 MB per 30-minute window on a busy server, inside `maxsize=512m`. A/B timing is SQ-PF-04.
- **Chunk waits** include the main-thread tasks the server runs while it waits (chunk promotions, queued packets),
  as `managedBlock` does; the report blames each recorded wait on the first mod frame past `getChunk`.
- **Hooks are optional** (`require = 0`): a mod that changes one of these methods leaves that event empty
  instead of crashing the server. `/cdevperf status` lists hooks that never ran.
- **`/cdevperf status`** (op level 3): the running recording, which pack events it records, hooks that have not run
  yet, and how many KubeJS handlers are wrapped. **`/cdevperf dump [tag]`** saves the whole kept window (up to 30
  minutes) to `perf/recordings/server-<time>[-tag].jfr` on a background thread, like `dump.sh`, for admins without
  shell access. It cannot cut a shorter window (Java 17's API has no `maxage` for a dump); use
  `perf_report.py --last` instead.
- **Tests.** Headless (2026-10-26, scratchpad harness on the built classes and a real JFR recording): flags follow
  the recording, the KubeJS wrapper times and names handlers (3 slow calls, 3 and 100 calls in totals), nested and
  unbalanced chunk waits, `PerfParse` passes the events and the ChunkWait stack, and the report renders every
  table on a synthetic 20 s recording and still renders a 1.0.x recording with a note. Mixin application, the SRG
  targets in a live JVM and the overhead need the scratch server (SQ-PF).

### 3.7 Markdown report and `sp.sh wait` (2026-11-29, T1 of [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 3b, TODO `performance-and-server #14`)

`perf_report.py` writes `perf/reports/<name>.md` next to the HTML report (unchanged; `--no-html` skips it). Code:
`tools/perf/report_md.py`. Sections, in order:

1. **Header**: 100-tick average and measured single-tick times. **Run conditions**: window, sampling, level (normal /
   deep windows and deep cost, from T2's `PerfLevel` event), render and simulation distance (T2's `RunConditions`
   event, else the `sp.sh wait` sidecar, else `options.txt` with whether it held during the recording), loaded chunks
   per dimension, entities and block entities ticked per tick (top types), heap, RAM, swap (sidecar), other game JVMs
   (the recording's `jdk.SystemProcess` list, own pid left out), JVM, CPU, OS, jar set.
2. **Top causes: server tick**: one row shape (scope, mod, feature, where, ms/tick, share, measured or sampled). Sampled
   rows are tick phase x the mod whose code ran, with the 95% range, times the mean tick; measured rows are entity and
   block entity types, KubeJS handlers, chunk waits and GC pauses. Measured rows overlap the sampled ones (an entity
   type sits inside `entity tick`). **Top causes: loading**: log stages and log timings over 5 s (the idle title screen
   left out).
3. **Slow ticks** (`--slow-tick MS`, default 100): every measured tick over the threshold with the GC pauses, slow
   entity and block entity ticks, chunk waits and slow KubeJS calls inside it, the time per dimension, and the samples
   inside it (phases, mods, top method). JFR samples a few threads per period, so a slow tick gets few server-thread
   samples (the report states how many per second the thread got); those columns are hints.
4. **Server tick by dimension**, **tick phases (sampled)**, then one section per scope in `report_md.SCOPES`:
   entities, block entities, KubeJS, chunk waits (built, 3.6); random ticks and weather, spawning, datapack functions,
   scheduled ticks and neighbor updates, event listeners, AI and pathfinding (T2); world generation, lighting (T3);
   client frames (T4); loading (T5). Each scope names its pack events; one without data says why, per reason: **old
   jar** (the recording does not define the event type), **off in the recording settings** (`.jfc`), **deep level off**
   (a deep event outside a deep window), **hook not applied or never ran**, or recorded outside the window. It then shows
   the sampled stand-in: the matching tick phase, frame matches (`pathfinder.*`, `ai.goal.*`, `lighting.*`), the Forge
   handler table, `minecraft.ChunkGeneration` and the worldgen threads, or the render thread's mods.
5. **Loading**: the measured T5 tables (3.9) when the recording has them, then the coarse timeline: stages from the log (mod loading, resource reload, title screen, world datapacks,
   integrated server start, spawn area, server ready, player joined, JEI start, JEI ingredient filter, JEI done) plus the
   JVM start time and the first tick from the recording; per stage the longest log timings (`... took N s`) and the
   sampled mods per thread; spans (start to title, world opened to join, server start to join, JEI). The log is found
   by time for a `sp-*.jfr` recording (`logs/latest.log` or `logs/<date>-N.log.gz`), else `--log FILE`. Lines with a
   token or a player name are never quoted.
6. **Threads**, **memory and GC**, drill-downs, **method and limits**.

**Contract for T2 to T5.** The event names in `SCOPES` are the planned ones (`RandomTickStats`, `SpawnStats`,
`FunctionStats`, `ListenerStats`, `PathfindStats`, `ChunkStatusStats`, `FeatureStats`, `LightStats`, `ClientFrame`,
`RenderStageStats`, `LoadStage`, `ReloadListener`, `JeiStage`, ...; deep ones `RandomTickSlow`, `SpawnAttempt`,
`FunctionLine`, `ListenerSlow`, `DensityFunctionStats`, ...). A row that builds a hook keeps the name or renames it in
`SCOPES`. An event that is present but has no renderer yet is shown by a generic table (grouped by its text fields,
counts and `time` added up, `longest*` the maximum, ms/s), so a new hook shows up without report code.

**Drill-down.** `--stacks <phase|mod|method>` (repeatable) prints and appends the call chains behind a share: a tick
phase name (server thread), a mod id (anchored at its outermost frame), or any `class#method` substring. It lists the
callers outward from the anchor and a call tree inward from it (branches under 2% left out). Add `--include-startup`
to drill into loading.

**Parse cache.** `PerfParse` writes `types.tsv` (every `creativecommon.*` type the recording defines, with its enabled
setting) and `version`; a cache with another version is parsed again. It keeps `jdk.ContainerMemoryUsage` and, from
`jdk.SystemProcess`, only the pid and whether it is a game JVM. It drops `jdk.JVMInformation`'s application arguments:
a client's hold its login token, which earlier caches stored (scrubbed from `perf/parsed/` 2026-11-29).

**`tools/perf/sp.sh wait [30m] [tag]`** replaces the hand-run attach watcher. It waits for a java process whose
working folder is this instance (pids only), attaches as soon as `jcmd` answers (`stackdepth=256`), starts recording
`ce` with `ce-server.jfc`, the given `maxage`, `maxsize=1g` and `dumponexit=true,filename=perf/recordings/sp-<time>[-tag]-exit.jfr`,
writes the run-conditions sidecar `<name>.cond.json` (`tools/perf/run_conditions.py`: render and simulation distance,
RAM and swap, other game JVMs by pid) and again after the exit, then builds both reports. Mod construction before
the attach is not covered; `sp.sh launch-args` (3.9) records from launch.

Checked on the 2026-11-28 baseline (`sp-20261128-234030-exit.jfr`): single ticks median 48.3 ms (100-tick average
49.3), command functions 10.3% +/- 0.5, Room For Two 3.6% (drill-down: `getExpandedSleepingBox` -> `isSleeping` ->
the synced-data read lock), JEI 34.2 s with the ingredient filter 18.8 s, server start to join 56 s with Steam 'n'
Rails the top sampled mod on the server thread; 71 ticks over 100 ms, most of them hammerhead shark ticks up to 986 ms
and one 950 ms GC pause.

Tests:

- [x] **PF-23 Markdown report offline:** `tools/test_perf_report.sh` (in `check_all.py`): sections, top cause, a slow
  tick explained by GC and a slow entity, the four missing-event reasons, a T2-style event in the generic table,
  loading timeline and spans from a log, drill-down, nothing quoted from a token or join line; `PerfParse` on a real
  recording of a JVM started with a fake token writes `types.tsv` and `version` and no token (2026-11-29).
- [ ] **PF-24 `sp.sh wait` live:** recording from attach to exit, sidecar written twice, both reports built, the
  Loading section covers the stages after the attach (CQ-PF-03).

### 3.8 Server tick hooks, normal and deep level (2026-11-29, T2 of [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 3b, TODO `performance-and-server #15`)

Measured times for the parts of the server tick that 3.6 only saw in CPU samples. Code in Creative Common
`perf/` (`PerfTickEvents` the events, `PerfT2` switching, levels and the per-second flush, `PerfTimer` nested timers,
`PerfStat` the per-second tables, `PerfTicks`, `PerfSpawns`, `PerfFunctions`, `PerfAi`, `PerfListeners`) and ten mixins
(`*PerfMixin`, all `require = 0`). The Markdown report (3.7) shows each scope as "Normal level" and "Deep level" tables
per id, and the biggest ids join the top causes (by self time where the hook has one).

| Scope | Hook (SRG) | Normal level (per second) | Deep level adds |
|---|---|---|---|
| Random ticks | `BlockStateBase#randomTick` (m_222972_), `FluidState#randomTick` (m_230562_) | `RandomTickStats`: calls, time, self, longest per block or fluid and dimension | `RandomTickSlow`: ticks over 0.5 ms with the position |
| Chunk ticks, weather | `ServerLevel#tickChunk` (m_8714_), split at the profiler's `tickBlocks` mark | `WeatherStats`: chunks, time in thunder, ice and snow, precipitation; time in the random tick loop, per dimension | (per block changed: deferred) |
| Spawning | `NaturalSpawner#spawnCategoryForChunk` (m_47045_) and the checks inside `spawnCategoryForPosition`; `ServerLevel#tickCustomSpawners` (m_8799_) around each `CustomSpawner#tick` | `SpawnStats`: chunks, attempts (a position with a player in range), spawns, time per dimension and category; custom spawners as `custom: <class>` | `SpawnAttempt`: per entity type the result (too close or not loaded, no spawn entry, failed placement or spawn rules, failed the mob's position check, spawned, passed the rules then capped, too dense or denied by Forge) |
| Datapack functions, command blocks | `ServerFunctionManager#execute` (m_179960_), `BaseCommandBlock#performCommand` (m_45414_) | `FunctionStats`: calls, commands, time per outermost function (nested calls are inside it); `CommandBlockStats` per position and command | `FunctionLine`: per command line (entry number, comments left out) of `QueuedCommand#execute` (m_179985_), the line's own time |
| Scheduled ticks, neighbor updates | `ServerLevel#tickBlock` (m_184112_) / `tickFluid` (m_184076_), `BlockStateBase#neighborChanged` (m_60690_) | `ScheduledTickStats`, `NeighborUpdateStats`: per id and dimension, with self time | `ScheduledTickSlow`: calls over 0.5 ms with the position |
| Event listeners | Forge's main event bus, wrapped after load (spike below) | `ListenerStats`: calls, time per event class, listener (`class#method`, or `class (lambda)`) and module, server thread | `ListenerSlow`: calls over 2 ms on any thread, with the stack (the report names who posted the event) |
| AI and pathfinding | `PathFinder#findPath` (m_77427_) | `PathfindStats`: searches, searches without a path, time per entity type | `GoalStats`: `WrappedGoal#canUse` (m_8036_) and `#tick` (m_8037_) per entity type and goal class; `PathSlow`: searches over 2 ms with the position |

- **Levels.** Normal events are on in `ce-server.jfc`; deep events are `@Enabled(false)` and off there too. The deep
  level is a second recording `ce-deep` that enables only them, for a window: `/cdevperf deep <seconds>` (and
  `/cdevperf deep off`; Creative Devtools), `tools/perf/sp.sh deep [60] | off` on a client, or on a server `jcmd <pid>
  JFR.start name=ce-deep settings=perf/ce-deep.jfc duration=60s`. JFR records the union of the running recordings'
  settings, so a dump of the main recording holds the deep events of the window (checked headless). With no other
  recording running, `/cdevperf deep` writes its own `perf/recordings/deep-<time>.jfr`. The hooks read which events
  are enabled once a second, as in 3.6. `/cdevperf status` shows the level, the listener wrapping and the T2 hooks
  that never ran.
- **PerfLevel and RunConditions events** (the ones T1 reads): `PerfLevel` `normal` when a recording is first seen,
  `deep-start` when a window opens (`until` = its planned end), `deep` when it closes (start time = window start,
  `until` = end, `deepCostPct`). `RunConditions` once a minute: view and simulation distance, players, dedicated,
  `timerPairNanos`, `strides`. The report's Run conditions show the deep windows, their cost and the hook timer line.
- **Self time.** Hooks that nest (a neighbor update inside a scheduled or random tick, a function inside a command
  block) share one timer stack (`PerfTimer`): `time` is the total, `self` leaves out timed hooks inside it. Starts and
  ends pair by key identity, so a start whose end never ran (another mod canceled the method after our HEAD inject,
  an exception) is dropped, and the stack is cleared at the end of every server tick.
- **The clock is not free.** `System.nanoTime()` costs about 1.2 us on the dev machine (its clock source is HPET;
  2026-11-29, `/sys/devices/system/clocksource/clocksource0/current_clocksource`), tens of nanoseconds with TSC.
  Timing every random tick, neighbor update or listener call would then cost milliseconds per tick. Each
  high-frequency hook kind (random ticks, chunk ticks, scheduled ticks, neighbor updates, spawning, listeners, goals)
  spends at most 50 us of clock reads per tick: once a second its stride (time one call in 2^k) is set from the last
  second's calls per tick and the clock cost measured at load. Every call is still counted; time and self are scaled
  up to all calls; the events carry `timed`, and the report says "measured on N% of the calls" (or "N% timed" in the
  top causes). A call inside an already timed hook is always timed, so self times stay exact; listener calls are the exception (they keep their own stride: no parent subtracts them, and with the nested rule events posted inside timed entity ticks made about 1,000 listener calls a tick timed, 2.8 ms per tick with HPET; fixed 2026-11-29, SQ-PF-16). Path searches,
  functions and command blocks are rare and always timed. The deep level times every call of its hooks; its cost
  estimate (deep timer calls x clock pair cost / server tick time of the window) is in the report header.
  The 3.6 entity and block entity hooks time every tick, so on this machine they cost about 2.4 us per entity tick
  while a recording runs. The report takes that out again (`report_md.py` `drop_hook_cost`, 2026-12-24,
  `performance-and-server #21`): the clock cost the game measured at load times the timed calls. Run conditions show it
  per tick beside the mean tick without it, and the entity and block entity tables, the mods and Top causes have it
  subtracted. Without a recording a hook reads one flag (owner, 2026-12-24: hooks may cost time only while testing).
- **Overhead with recording off:** one static boolean per hook call (0.6 ns per random tick start and end pair,
  headless). At the normal level on the HPET machine: about 165 ns per random tick at a 1/16 stride, headless; the
  live A/B is SQ-PF-16.
- **Random ticks after the idle rules.** `IdleRandomTickMixin` answers `isRandomlyTicking` first, so `tickChunk` never
  calls `randomTick` for a state the idle rules stop: the hooks measure what is left. Random ticks a mod calls itself
  (growth accelerators) count too.
- **Event listener spike (done first):** the event bus loads before mixins, so no mixin can time it. Wrapping works
  and is built: once a recording enables `ListenerStats` or `ListenerSlow`, `PerfListeners` replaces every listener
  of Forge's main bus with a timing wrapper in both places the bus keeps it (`EventBus.listeners`, which `unregister`
  reads, and each event's `ListenerListInst.priorities` under its write lock, then `forceRebuild`), so unregistering
  still works; listeners added later are wrapped by the next scan (once a second when the bus's target count changed,
  and every 30 s); `EventPriority` markers are left alone. Checked headless on eventbus 6.0.3 (the pack's version):
  calls timed once each, unregister removes a wrapped listener, a late listener gets wrapped. If the bus internals
  differ (another eventbus), nothing is wrapped, `/cdevperf status` says why, and the report keeps the sampled handler
  table. Mod buses (FML lifecycle) are not wrapped. On a client the same bus carries client events: other threads are
  timed only for the deep slow-call event; render-thread calls have their own totals since T4 (3.11).
- **Not built (deferred):** weather "per block changed" at the deep level (it needs the precipitation call's
  arguments; the chunk tick split above stands); villager and piglin brain behaviors (CPU samples, `ai.behavior`
  frames); spawn counts of custom spawners (their time only).

Tests:

- [x] **PF-26 Hooks headless:** `tools/test_perf_hooks.sh` (in `check_all.py`; `PerfHooksTest` on Creative Common's
  build/classes after `Bootstrap.bootStrap()`, a real JFR recording): nested timers and self time, orphan starts,
  tables and stride scaling, strides from the last second's calls, flags following the recording, `RandomTickStats`
  and `NeighborUpdateStats` with ids, the deep level from a second recording landing in the main one with the
  `PerfLevel` marks and cost, the Forge bus wrapping (eventbus 6.0.3), listener names, the cost with recording off
  (2026-11-29). `tools/test_perf_report.sh` covers the report side (T2 tables, deep window and cost, top causes, slow
  places, who posted a slow listener call).
- [x] **PF-27 Normal level live:** mixins apply, every T2 hook runs, the `.md` tables fill (SQ-PF-14). PASS r1129pf 2026-11-29.
- [x] **PF-28 Deep level live:** `/cdevperf deep 60`, the window and cost in the report, the deep tables (SQ-PF-15). PASS r1129pf 2026-11-29.
- [x] **PF-29 Normal-level cost A/B:** within run-to-run noise (SQ-PF-16). PASS r1129pf 2026-11-29 after the listener stride fix (db1d73598): mean tick 18.5, 17.2 ms on vs 17.0, 16.8 ms off; before it 19.8, 19.1 vs 17.0, 16.2.

### 3.9 Loading events and recording from launch (2026-11-29, T5 of [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 3b, TODO `performance-and-server #18`)

Measured times for loading, which 3.7's Loading section only had from log lines and samples. Code in Creative Common
`perf/` (`PerfLoadEvents` the events, `PerfLoad` the logic, `PerfLoadStages` the stage marks on both sides) and
`client/PerfLoadClient` (client marks), eight mixins (all `require = 0`; KubeJS and JEI ones gated in
`CommonMixinPlugin`, JEI `[11.8.1.1034,11.9)`). The events are on in `ce-server.jfc` (threshold 0); loading is rare
work, so every call is timed, except the JEI filter parts (below). The hooks ask JFR on each call whether their event is
on (`EventType.isEnabled`, a field read), because loading runs before the first server tick where 3.6 and 3.8 refresh
their flags.

| Event | Hook (SRG) | What it records |
|---|---|---|
| `LoadStage` | Common's constructor, `FMLCommonSetupEvent`, `FMLLoadCompleteEvent`, `ServerAboutToStartEvent`, `ServerStartingEvent`, `ServerStartedEvent`, the first `PlayerLoggedInEvent`, `ServerStoppedEvent`; client: `FMLClientSetupEvent`, the first `TitleScreen` init, `ClientPlayerNetworkEvent.LoggingIn`, the first client tick after it with a player and no screen | stage, time since JVM start, world number, side. Stages: mods constructing (a point inside it: mods construct in parallel), common setup, client setup, mods loaded, title screen, world open, server starting, server started, first player joined (server), join, ready (client: after the level screen and JEI's start; dedicated server: server started), world closed |
| `ReloadListener` | `SimpleReloadInstance.<init>` around `StateFactory#create` (m_10863_): the listener's background and game-thread executors wrapped (as vanilla's `ProfiledReloadInstance` does; the listener itself is not replaced) | per listener of each reload when it is done: name, class, kind (`resource packs` when a listener is a client class, else `data packs`), prepare CPU time and tasks (worker threads, overlapping other listeners), apply time and tasks (game thread), the reload's time from start to done as the duration |
| `ScriptLoad` | KubeJS `ScriptFile#load` | script type, pack, file, time to evaluate the file (its event handlers run later and are 3.6's `KubeJSHandler`) |
| `SavedDataRead` | `DimensionDataStorage#readTagFromDisk` (m_78158_) | per saved-data file: id, read and parse time, data fixer time with the vanilla DataFixerUpper part apart, data versions, and the mixins that hook the data fixer |
| `DataFixStats` | callers of `NbtUtils#update` (m_129213_, m_129218_): saved data, `ChunkStorage#upgradeChunkTag` (m_188288_), `EntityStorage#upgradeChunkTag` (m_156572_), `PlayerDataStorage#load` (m_78435_), `StructureTemplateManager#readStructure` (m_230404_), `StructureCheck#tryLoadFromStorage` (m_226733_); the vanilla part around `DataFixer#update` inside m_129218_ | per fix type, written at every stage and once a second while the server ticks: calls, calls on older data, time, vanilla time, longest, fixers |
| `JeiStage` | JEI `LoggedTimer#start`/`stop` (both copies, `mezz.jei.core.util` and `mezz.jei.common.util`); `PluginCaller#callOnPlugins` (the per-plugin function wrapped) | JEI's start steps (Starting JEI, Building ingredient list, Building ingredient filter, Building runtime, Building recipe registry, Rebuilding ingredient filter) and each plugin's part of a plugin step with its uid |
| `JeiFilterPart` | JEI `PrefixInfo#getStrings` while "Building ingredient filter" runs, on that thread only | per search prefix (name, `@` mod name, `#` tooltip, `$` tag, `^` color, `&` resource id): calls, strings made, time, longest; the rest of the filter step is the search tree |

- **Data fixer from the caller side.** Steam 'n' Rails hooks `NbtUtils.update` at RETURN and cancels with its own
  result, which skips any RETURN inject applied after it, so the time is taken around the call in each caller (a
  pass-through `@ModifyArg` on the fix type starts it, an inject after the call stops it). Fixers are named from the
  `@MixinMerged` annotations on `NbtUtils` methods with a `DataFixer` or `DataFixTypes` parameter (our own left out);
  the report maps each mixin class to its mod. The time minus the vanilla part is what the hooks cost.
- **JEI filter parts on a slow clock.** About 200,000 `getStrings` calls per build: with the HPET clock (3.8) one call
  in 4 is timed per prefix (a shared counter would time the same prefixes every time, as JEI calls them in a fixed
  order) and the time is scaled up; `timed` says how many.
- **`/cdevperf status`** lists the seven events under "recorded" with a `loading:` label, and the loading hooks under
  "not run yet" until they ran (the JEI ones never run on a dedicated server).
- **Recording from launch: `tools/perf/sp.sh launch-args`** prints the Java argument
  `-XX:FlightRecorderOptions=stackdepth=256 -XX:StartFlightRecording=name=ce,settings=<instance>/server/perf/ce-server.jfc,disk=true,maxsize=1g,dumponexit=true,filename=<instance>/perf/recordings/sp-launch-exit.jfr`
  and where it goes (ATLauncher: the instance's Settings, Java/Minecraft tab, Java Arguments; added by hand, the tool
  never edits the launcher's files). `launch-args off` prints it again to take out, `launch-args check` reads whether
  `instance.json` has it (yes or no only). The recording is named `ce`, so `dump`, `deep` and `stop` work as usual; do
  not also run `wait`. It keeps up to 1 GB, so the loading part goes after a few hours of play. Java 17 does not expand
  `%t` in the file name, so every launch writes `sp-launch-exit.jfr`; `sp.sh report` renames it to
  `sp-<time>-launch-exit.jfr` first. Dedicated servers already record from launch (3.2); the loading events are in a
  dump taken within 30 minutes of the start.
- **Report** (Loading section of 3.7): with T5 events, first **measured spans** (JVM start to title screen, world open to
  join, join to ready, world open to ready), the **stage table** (stage, side, world, start since JVM start, length to
  the next mark, the biggest measured items inside, sampled mods; a "JVM start" row covers launcher and mod discovery
  before the first mark), then **Reload listeners** (per reload: listeners, time to done, prepare and apply in all;
  the 15 biggest listeners with their mod), **KubeJS script files** (per type and the biggest files), **Saved-data
  files** (reads, read and parse, fixer, vanilla and hook seconds, the fixer mixins with their mod; ids grouped with
  numbers as `#`), **Data fixes by type**, **JEI steps**, **JEI plugins** and **JEI ingredient filter parts** (share of
  the filter step). The log timeline of 3.7 follows as "From the log (coarse)", and stays the whole section when the
  events are missing (the reason line says why; "recording started N s after JVM start" when it was attached late, "JEI
  runs on clients only" on a dedicated server). **Top causes: loading** takes the measured stages (instead of the log
  stages), the measured items over 1 s and the log timings JEI's own events do not cover.
- **Not built (deferred):** per-mod construction times (FML constructs mods in parallel inside ModLauncher, before any
  mixin can apply; samples from launch show them); the time of KubeJS `ServerEvents.tags` and recipe handlers during a
  reload (3.6's handler totals refresh on server ticks, so the first load reaches only the slow-call event); a reload
  listener's wait inside the preparation barrier.

Tests:

- [x] **PF-30 Loading hooks headless:** `tools/test_perf_hooks.sh` runs `PerfLoadTest` (in `check_all.py`): once-only
  stages and world numbers, reload executors timed per listener and written when the reload is done, a script event, a
  saved-data read with fixer time split into vanilla and hooks and the Rails mixin named from `@MixinMerged` (a class
  built with ASM), data fix totals per type, JEI steps, plugins and filter parts with the per-prefix stride, everything
  passed through with recording off (a data fix hook pair about 11 ns). `tools/test_perf_report.sh` covers the report
  side (stage table, spans, saved data with the fixer's mod, data fixes, JEI parts, the loading causes) (2026-11-29).
- [x] **PF-31 Server boot capture:** a dump after boot has the measured Loading section (SQ-PF-17). PASS r1129pf 2026-11-29.
- [ ] **PF-32 Client from launch:** `sp.sh launch-args`, the whole timeline from JVM start to ready, JEI plugins and
  filter parts (CQ-PF-05). partial r1129pf 2026-11-29: the capture client records from JVM start (eval_client.py), Loading timeline, JEI steps, plugins and filter parts all filled; `sp.sh launch-args` itself not used (the owner's launcher config is not edited unattended).

### 3.10 World generation and lighting (2026-11-29, T3 of [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 3b, TODO `performance-and-server #16`)

Measured times for chunk generation and the light engine, which 3.6 to 3.8 only saw as the `Worker-Main` share of the
samples and vanilla's `minecraft.ChunkGeneration`. Code in Creative Common `perf/` (`PerfGenEvents` the events, `PerfGen`
worldgen hooks, switching, strides and the flush of every T3 event, `PerfLight` lighting, `PerfDensity` noise detail,
`PerfGenStat` thread-safe totals, `PerfGenTimer` per-thread timer stacks) and eighteen mixins (`*PerfMixin`, all
`require = 0`; Blueprint's gated in `CommonMixinPlugin`, `[6.2.0,6.3)`). Report: `tools/perf/report_t3.py`, called by
`report_md.py` for the World generation and Lighting sections.

| Scope | Hook (SRG) | Normal level (per second) | Deep level adds |
|---|---|---|---|
| Chunk statuses | `ChunkStatus#generate` (m_223279_) | `ChunkStatusStats`: chunks per dimension, status and thread group; time on the calling thread; wall time until the status is done (`whenComplete` on the returned future: the async noise fill and the wait for a worker included); longest of each | |
| Queues | sampled each server tick | `ChunkQueueStats`: per dimension, chunk statuses in flight (our own count), main-thread chunk tasks (`ServerChunkCache#getPendingTasksCount`), light tasks waiting; the worker pool's queued tasks (`Util.backgroundExecutor()`) | |
| Placed features | `PlacedFeature#placeWithBiomeCheck` (m_226377_): the top level of the features status only | `FeatureStats`: calls, placed, time per dimension and placed feature id | |
| Carvers | `ConfiguredWorldCarver#carve` (m_224898_) | `CarverStats`: calls, carved, time per configured carver | |
| Structures | `ChunkGenerator#tryGenerateStructure` (m_223104_, priority 900), `StructureStart#placeInChunk` (m_226850_) | `StructureStats`: `start` (calls, made, canceled) and `place` per structure | |
| Surface | `NoiseBasedChunkGenerator#buildSurface` (m_214194_) | `SurfaceStats`: chunks, time per noise settings | |
| Biome lookups | `getNoiseBiome(int, int, int, Sampler)` (m_203407_) of `MultiNoiseBiomeSource`, `TheEndBiomeSource` and Blueprint's `ModdedBiomeSource` | `BiomeLookupStats`: calls and time per source class, outermost call only (Blueprint's wraps the vanilla one) | |
| Noise | `NoiseChunk#fillSlice` (m_209220_) and `#getInterpolatedState` (m_209247_), `Aquifer$NoiseBasedAquifer#computeSubstance` (m_207104_), the ore vein filler `OreVeinifier` m_209660_ (lambda), `Beardifier#compute` (m_207386_) | sampled: the report's share of worker samples per density function class (innermost on the stack, with the part inside `levelgen.synth` noise sampling) | `NoiseRouterStats`: cell corners, block states, aquifer, ore veins, structure terrain shaping, with self times; **launch switch**: `DensityFunctionStats` per named density function (compute and fillArray) |
| Lighting | `ThreadedLevelLightEngine#runUpdate` (m_9366_), `#addTask` (m_9317_), `LayerLightEngine#runUpdates` (m_5738_) | `LightStats`: batches, tasks queued, time, block and sky pass apart, longest batch, longest queue at a batch start | `LightCause`: per block placed by `Level#setBlock` (m_6933_) when it queues a light check (the `checkBlock` m_7174_ call), per dimension |

- **Off the server thread.** Worldgen runs on the worker pool and the server thread at once, lighting on the light
  mailbox; T2's `PerfStat` tables and `PerfTimer` are server-thread only, so T3 keeps `LongAdder` totals per id (one
  thread-local identity cache per thread in front of one shared map by name) and a timer stack per thread. The flush
  runs once a second from `PerfT2.second` and, while no server tick runs (world creation, a stalled tick), from a chunk
  status hook at most every 2 s; the flags refresh there too, so a recording from launch sees the spawn area. Queue
  samples come from `PerfT2.tickEnded`. The report gives these sections in milliseconds per second of the window,
  summed over threads, and they join no tick top causes (they are not part of the server tick).
- **Strides.** Features, carvers, structures, biome lookups, the noise parts and density functions are counted on every
  call and timed on one call in 2^k of each id (a per-id counter: features run in the same order in every chunk, so a
  shared counter would always time the same ones); k is set once a second so each kind spends at most 5 ms of clock
  reads per second across all threads (deep kinds 50 ms), from 3.8's measured clock cost. Statuses, surface building and
  light batches are few and always timed. The events carry `timed`; the report says "measured on N% of the calls".
  Inside the noise stack a call within a timed one is always timed, so the deep self times are exact.
- **Structures and Creative Worldgen.** Our `tryGenerateStructure` HEAD runs before the structure frequency mixin's
  cancelable HEAD (priority 900 against 1000), so a vetoed attempt is counted (`canceled` = calls that never reached
  RETURN) and takes no time; the time is scaled to the attempts that ran. Creative Worldgen's ground match
  (`StructureStart`), DistantClip and sky islands (`ConfiguredFeature#place`, inside our feature hook), Beardifier and
  NoiseChunk mixins sit inside or beside these hooks and are timed as part of them; BiomeLayoutTuner is not touched.
- **Density function spike (done first): named functions need the world load.** A named density function is a registry
  reference (`DensityFunctions.HolderHolder` over a `Holder.Reference`, or a spline coordinate's holder) in the noise
  settings. `RandomState` wires the router once per level when the level loads, and `HolderHolder.mapAll` and
  `Spline.Coordinate.mapAll` replace each reference by a direct holder there: every router a chunk sees has no names
  left (checked headless: 30 named functions in the vanilla overworld settings, 0 in the router `RandomState.create`
  returns). Wrapping them later would mean swapping the level's `RandomState` under running worldgen, so this part of the
  deep level is a **launch switch**: `-Dcreativecommon.perf.densityFunctions=true` (or a recording that enables
  `DensityFunctionStats` when the world loads) marks `RandomState`'s visitor (`@ModifyArg` on `NoiseRouter.mapAll`
  m_224412_ in its constructor), and the `HolderHolder` (m_207456_) and `Spline$Coordinate` (m_224127_) hooks wrap each
  named function in `PerfDensity.Timed` while the names exist. The wrapper delegates `compute`, `fillArray`, min and max
  (same values, checked headless) and keeps itself through `NoiseChunk`'s `mapAll`; with the deep level off it costs one
  flag read per call; `codec()` throws as vanilla's `HolderHolder` does. Without the switch nothing is wrapped and the
  report says "Named density functions: not wrapped" with the argument. The router parts (`NoiseRouterStats`) are method
  hooks and work in any deep window.
- **Deep cost** is worker time, not tick time: the report's "Deep worldgen timers" line is timed calls x clock pair cost
  per second of the window. 3.8's `deepCostPct` covers the T2 hooks only.
- **`/cdevperf status`** lists the T3 events under "recorded" (`worldgen:`, `lighting:`, `deep:` labels) and the T3
  hooks under "not run yet" until they ran; `/cdevperf deep` and `ce-deep.jfc` switch the three deep events.
- **Not built (deferred):** positions of slow features or chunks (a slow-call event per call over a threshold); time per
  biome of surface rules (one call covers a chunk); light time per triggering block (the deep level counts the checks a
  block queued, the batch that runs them is shared); the old block of a light change (a local of `setBlock`).

Tests:

- [x] **PF-36 Worldgen hooks headless:** `tools/test_perf_gen.sh` (in `check_all.py`; `PerfGenTest` on Creative Common's
  build/classes, a real JFR recording): 4 threads on one id counted exactly, per-id strides and scaling, flags following
  the recording, biome lookups at the outermost call, a light batch with block and sky passes apart, nested noise parts
  with self times, the density spike (names in the settings, none in the wired router), the marked visitor, the timed
  wrapper's values, fills and `mapAll`, a hook pair with recording off about 6 ns; then `perf_tests_t3.py` renders both
  report sections from a synthetic parse cache (statuses in pipeline order, queues, features, canceled starts, the
  wrapping biome source's mod, deep router parts, named functions and the not-wrapped line, light per dimension, light
  causes, sampled density function classes) (2026-11-29).
- [x] **PF-37 Normal level live:** a pregen square fills World generation and Lighting (SQ-PF-18). PASS r1129pf 2026-11-29.
- [x] **PF-38 Deep level live:** router parts and light causes in a deep window, the not-wrapped line (SQ-PF-19). PASS r1129pf 2026-11-29.
- [x] **PF-39 Launch switch:** named density functions timed, no codec exception (SQ-PF-20). PASS r1129pf 2026-11-29.
- [x] **PF-40 Normal-level cost A/B:** pregen rate within run-to-run noise (SQ-PF-21). PASS r1129pf 2026-11-29: 729 chunks in 57, 54 s with the hooks, 55, 53 s without (same-setting spread 2 to 3 s).

### 3.11 Client frames (2026-11-29, T4 of [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 3b, TODO `performance-and-server #17`)

Measured frame times on a client, which 3.7's Client frames section only had from render-thread samples. Code in
Creative Common `perf/` (`PerfFrameEvents` the events, `PerfFrames` the logic, `PerfMixinScan` the other-mixin names),
`client/PerfFramesClient` (renderer and layer names, client conditions) and six client mixins (`*FramePerfMixin`,
`RubidiumChunkBuildPerfMixin`), all `require = 0` and at priority 1500, so they apply after the default-priority
mixins of the rendering mods. Nothing runs on a dedicated server; the events are on in `ce-server.jfc` (threshold 0),
so `sp.sh wait`, `sp.sh launch-args` and `sp.sh start` record them.

**Stages from the profiler sections.** The client mixins pass every `ProfilerFiller` push, popPush and pop inside the
hooked methods to one stack of sections; each clock read gives the time since the last one to the section on top, so a
section's time is its self time and a frame's sections add up to the frame. A hooked method opens a context (its base
cannot be popped by its own sections), and its end pops down to that base, so a section left open by a canceled or
thrown call ends with its method. A few single calls are measured parts: the buffer swap, the frame limiter, the
screen, the loading overlay and each chunk layer.

| Context (hook, SRG) | Sections and parts | Report group |
|---|---|---|
| frame: `Minecraft#runTick` (m_91383_) | scheduledExecutables, tick, sound, render, display, gameRenderer, toasts, fpsPie, blit, updateDisplay, yield; parts `buffer swap` (`Window#updateDisplay` m_85435_), `frame limiter` (`RenderSystem#limitDisplayFPS` m_69830_) | tasks, swap, frame limiter, GUI (toasts), other |
| client tick: `Minecraft#tick` (m_91398_) | gui, gameMode, textures, Keybindings, gameRenderer, levelRenderer, level, animateTick, particles, pendingConnection, keyboard | client tick |
| game render: `GameRenderer#render` (m_109093_) | level, gui; parts `screen` (`ForgeHooksClient#drawScreen`), `loading overlay` (`Overlay#render` m_6305_) | GUI, other |
| world render: `GameRenderer#renderLevel` (m_109089_) | pick, center, camera, hand | other (inside level) |
| level render: `LevelRenderer#renderLevel` (m_109599_) | light_update_queue, light_updates, culling, captureFrustum, clear, sky, fog, terrain_setup, compilechunks, terrain, entities, blockentities, destroyProgress, outline, translucent, string, particles, clouds, weather, ...; parts `layer <type>` around each `renderChunkLayer` call (m_172993_) | lighting, chunk setup, chunk layers, entities, block entities, particles, sky and weather, other |

| Event | Level | What it records |
|---|---|---|
| `ClientFrame` | normal, one per frame | interval since the previous frame start, frame time, CPU (frame minus swap and frame limiter), client ticks and their time, tasks, level renders and level time, the groups above (they add up to the frame), and on frames over 50 ms the biggest sections (`context/section ms; ...`) |
| `RenderStageStats` | normal, per second | per context and section: group, calls, self time, longest, frames it ran in |
| `RendererStats` | normal, per second | per entity and block entity type (`id`, mod, renderer class): render calls that completed (`EntityRenderDispatcher#render` m_114384_, `BlockEntityRenderDispatcher#render` m_112267_), timed calls, time scaled up, longest |
| `ClientTickStats` | normal, per second | client ticks, time, longest, frames, most ticks in one frame |
| `ClientListenerStats` | normal, per second | Forge bus listener calls on the render thread per event class and listener (the T2 wrapping of 3.8, extended): calls, timed, time scaled up, longest |
| `ChunkBuildStats` | normal, per second | Rubidium chunk section meshes built on the builder threads (`ChunkRenderRebuildTask#performBuild`): builds, time summed, longest, threads |
| `ClientHooks` | normal, when a recording is first seen and once a minute | frames and frames in a level, the T4 hooks that never ran, the other mods' mixins on the hooked methods (`PerfMixinScan`, from `@MixinMerged` at our postApply), render and simulation distance, frame rate limit, vsync, graphics, window size and GUI scale, integrated server, clock cost, strides |
| `RendererSlow` | deep (`ce-deep.jfc`, `/cdevperf deep`, `sp.sh deep`) | one entity or block entity render call over 1 ms with type, renderer and position; at the deep level every render call is timed, and `ListenerSlow` (3.8) covers slow render-thread listener calls |

- **GPU time is not measured.** `swap` is the CPU waiting in `Window#updateDisplay` (glfwSwapBuffers: the wait for
  vsync, or the driver waiting for the GPU when the GPU is the bottleneck), `fpsWait` the frame limiter's sleep, `cpu`
  the rest. A GPU-bound frame shows as a long swap; GL calls that sync with the GPU elsewhere land in their section.
- **Clock and strides.** One section transition is one `System.nanoTime()` read: 1.26 us on the dev machine (HPET,
  timer pair 2.49 us; headless 2026-11-29), so a frame of about 45 transitions costs about 60 us. Renderers and
  render-thread listeners use strides as in 3.8: per kind (entity renderers, block entity renderers, listeners) at most
  40 us of clock reads per frame, the stride set once a second from the last second's calls per frame; every call is
  counted, times are scaled, the events carry `timed`. With no recording every hook reads one static boolean (0.9 ns
  per push and pop pair, headless); while off, the frame hook reads the event switches every 32 frames.
- **Deep level.** `RendererSlow` is a "deep:" event in `PerfT2` (so `/cdevperf deep` enables it) and in `ce-deep.jfc`.
  With an integrated server its PerfLevel marks are the server's (3.8); on a remote server the client writes them and
  the cost estimate is client timer pairs over frame time.
- **`/cdevperf status`** lists the seven normal events under "recorded" as `client: ...` and the client hooks that
  never ran (only once a frame ran), next to T2's and T5's.

**Rendering mods on the hooked methods** (read from the jars in `mods/`, 2026-11-29; `ClientHooks` names them live):

| Mod | What it does on the hooked methods | Effect on the hooks |
|---|---|---|
| Rubidium 0.6.2c | overwrites `renderChunkLayer`, `setupRender`, `renderClouds`; injects its block entity pass into `renderLevel` at the `globalBlockEntities` field; HEAD inject on `runTick`, cancellable HEAD on `renderSky` | layers are timed around the call in `renderLevel` (the call stays), so they cover Sodium's chunk drawing; `terrain_setup` holds Sodium's culling, rebuild scheduling and uploads; its block entities go through `BlockEntityRenderDispatcher#render` (hooked); mesh builds hooked on its builder threads |
| Immersive Portals 2.3.7 | redirects `GameRenderer#render`'s call to `renderLevel` and renders the world and each portal view itself; injects and redirects all over `LevelRenderer#renderLevel` (renderEntity, chunk updates, layer begin and end); cancellable HEAD on `setupRender`, `renderSky`, `BlockEntityRenderDispatcher#render` | contexts come from the HEAD and RETURN of both `renderLevel` methods, so every view is counted (`levelRenders` above 1, sections add up across views); a canceled call is popped by its context |
| Flywheel 0.6.11 (inside Create) | HEAD on `setupRender` and TAIL on `renderChunkLayer` post `BeginFrameEvent` and `RenderLayerEvent` on the Forge bus; instanced block entities are taken out of the vanilla list | instanced rendering is in the chunk layer times and named as render-thread listeners (module `flywheel`); instanced block entities never reach the block entity renderer hook |
| Distant Horizons 3.0.2 | cancellable HEAD on `renderChunkLayer` (its LOD pass) and `renderClouds` | the LOD pass is inside the layer part (timed in the caller) |
| Entity Culling 1.6.1 | cancellable HEAD on `LevelRenderer#renderEntity` and `BlockEntityRenderDispatcher#render` | culled calls are not counted (renderer hooks count at RETURN) |
| ImmediatelyFast 1.4.0, Rubidium Extra 0.4.19, ModernFix 5.18.1 | HUD batching in `Gui`/`ForgeGui` methods, sky redirects inside `renderSky`, an INVOKE inject around `renderLevel` in `GameRenderer#render`, `Minecraft#tick` HEAD | inside the sections; none removes a hooked call |

Oculus, Embeddium and OptiFine are not in the pack. If a mod redirects or removes a call a hook needs, the hook
does not apply (require 0) and shows in "Hooks that never ran".

- **Report** (Client frames section of 3.7, `report_md.render_client`; `--slow-frame MS`, default 50): client
  conditions from `ClientHooks`; **Frames**: fps mean and 1% low, interval median, p90, p99, p99.9, longest, level
  renders per frame; CPU against waiting (swap, frame limiter) and the frame split table; **Long frames**: each frame
  over the threshold with its three biggest parts, GC pauses inside it, slow render and listener calls (deep), its top
  sections and the render-thread samples inside it (mods, top method); **Render stages** per context and section;
  **Renderers** per type with the stride; **Client ticks**; **Event listeners on the render thread**; **Chunk builds**;
  the deep slow render calls; the hooks that never ran and the other mixins. **Top causes: client frame** ranks stages
  (self time), renderers and listeners by milliseconds per frame, waiting left out. A dedicated server recording says
  so instead of listing missing events.
- **Field names:** no pack event field may be called `type` (PerfParse writes the event type under that key, and the
  field would replace it): the renderer events use `id`.
- **Not built (deferred):** the vanilla chunk builder's worker time without Rubidium (only its render-thread side is
  measured, in `compilechunks`); per-renderer time of Flywheel instances (their listeners only); GPU timer queries;
  the normal-level client cost A/B (FPS with and without the recording at one spot) has no queue row yet.

Tests:

- [x] **PF-33 Frame hooks headless:** `tools/test_perf_hooks.sh` runs `PerfFramesTest` (in `check_all.py`): self times
  that add up to the frame, popPush at a context base, a section left open by a canceled call popped by its context,
  parts that only close themselves, ClientFrame groups with swap and frame limiter apart, a long frame's sections,
  per-type renderer totals with ids and the stride, client ticks, render-thread listener totals on a wrapped bus, the
  other-mixin names from `@MixinMerged` (overwrite and handler, ours left out), the cost with recording off.
  `tools/test_perf_report.sh` (`test_report_t4`) covers the report side (2026-11-29).
- [x] **PF-34 Normal level live:** the mixins apply in the full pack, every hook runs, the Client frames section fills (CQ-PF-06). PASS r1129pf 2026-11-29 (capture client, Workspace copy).
- [x] **PF-35 Deep level live:** `sp.sh deep 60` during play, slow render calls and every renderer call timed (CQ-PF-07). PASS r1129pf 2026-11-29 (`/cdevperf deep 60` in game).

## 4. Limits and decisions

**Blind spots of sampling, and what patches them (3.6, Creative Common 1.1.03 on):**

- **Waiting.** Waiting on the server thread isn't sampled. It waits for chunks in 0.1 ms parks, which also stay
  under the park threshold. Patched for chunk waits (`ChunkWait`); other waits (a mod's `join()` on a future)
  still only show as parks over 50 ms.
- **KubeJS.** Sampling sees KubeJS per event, not per script: Rhino interprets scripts, so no script name
  appears on the stack. Patched: `KubeJSHandlerStats` times each handler by script and line. Time inside one
  handler is still not split further.
- **No dimension, entity or position.** The runtime class is also not visible when a mob inherits `tick()`.
  Patched: `LevelTick` per dimension, totals per registered entity and block entity type, positions for single
  ticks over 2 ms. Many cheap ticks of one type at one place (a hopper wall) show as a type total, not a place.
- **Busy-seconds undercount.** JFR samples a few threads per period, so the busy-share estimate reads low
  while many threads are busy. Patched: the measured busy share is tick time over wall time.
- **Smoothed tick time.** The tick-time series is Minecraft's 100-tick average, which smears short spikes.
  Patched: `ServerTick` records every tick.
- **Still open:** per-mod shares stay samples (with their error bars); the client is not covered (no recording
  there); Windows scripts are untested.

**Rejected or deferred options:**

- **spark.** An interactive call tree rather than a ranked report, uploads to spark.lucko.me by default, and
  its fast engine is a native agent. Still worth using for bug reports to mod authors.
- **Observable.** Only covers entities and block entities. It remains the tool for "which one, at which
  position", and it is not in this pack's mods.
- **Vanilla `/jfr start`.** Its settings take a stop-the-world heap census (`jdk.ObjectCount`) and log every
  file read and write.
- **Creative Common JFR events (the user's option 3).** Deferred on 2026-09-28, built 2026-10-26 (3.6): per-tick
  and per-dimension timing, chunk-wait events with stacks, KubeJS handler timing by script, entity and block
  entity totals by type, `/cdevperf status` and `/cdevperf dump`.

## 5. File map

- [../server/LaunchServer.sh](../server/LaunchServer.sh), [../server/LaunchServer.bat](../server/LaunchServer.bat)
- [../server/perf/ce-server.jfc](../server/perf/ce-server.jfc), [../server/perf/README.md](../server/perf/README.md)
- [../server/perf/dump.sh](../server/perf/dump.sh), [../server/perf/dump.bat](../server/perf/dump.bat), [../server/perf/dump.ps1](../server/perf/dump.ps1)
- [../server/perf/report.sh](../server/perf/report.sh), [../tools/perf/ingest_report.py](../tools/perf/ingest_report.py)
- [../tools/perf/perf_report.py](../tools/perf/perf_report.py), [../tools/perf/PerfParse.java](../tools/perf/PerfParse.java), [../tools/perf/modindex.py](../tools/perf/modindex.py), [../tools/perf/report_html.py](../tools/perf/report_html.py)
- Markdown report and client recording (3.7): [../tools/perf/report_md.py](../tools/perf/report_md.py),
  [../tools/perf/run_conditions.py](../tools/perf/run_conditions.py), [../tools/perf/sp.sh](../tools/perf/sp.sh),
  tests [../tools/perf/perf_tests.py](../tools/perf/perf_tests.py) via [../tools/test_perf_report.sh](../tools/test_perf_report.sh)
- [../tools/build_deploy.py](../tools/build_deploy.py) (`server` category)
- patcherMod: [perf/](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/perf/) (`PerfJfrEvents`,
  `PerfEvents`, `PerfStatsHolder`, `KubeJSHandlerTiming`, `PerfCommand`) and the mixins `ServerTickPerfMixin`,
  `ServerLevelTickPerfMixin`, `ServerChunkCacheWaitPerfMixin`, `LevelEntityTickPerfMixin`, `BlockEntityTickPerfMixin`,
  `EntityTypePerfStatsMixin`, `BlockEntityTypePerfStatsMixin`, `KubeJSEventHandlerListenMixin`,
  `KubeJSEventHandlerContainerMixin`
- Pack evaluation (section 10): [../tools/perf/eval/eval_server.sh](../tools/perf/eval/eval_server.sh),
  [../tools/perf/eval/eval_client.py](../tools/perf/eval/eval_client.py) (+ scratch-only `sp_drive.js`, `client_fps_log.js`),
  [../tools/perf/eval/entity_census.py](../tools/perf/eval/entity_census.py), [../tools/perf/eval/report_text.py](../tools/perf/eval/report_text.py),
  [../tools/perf/log_timings.py](../tools/perf/log_timings.py) (startup and join times from any `logs/` folder)
- Perf session (section 14): [../tools/perf/session/perf_session.sh](../tools/perf/session/perf_session.sh),
  [../tools/perf/session/collect.sh](../tools/perf/session/collect.sh), [../tools/perf/session/session_report.py](../tools/perf/session/session_report.py)
- Server tick hooks (3.8): Creative Common `perf/` (`PerfTickEvents`, `PerfT2`, `PerfTimer`, `PerfStat`, `PerfTicks`,
  `PerfSpawns`, `PerfFunctions`, `PerfAi`, `PerfListeners`) and the mixins `RandomTickPerfMixin`,
  `FluidRandomTickPerfMixin`, `ServerLevelT2PerfMixin`, `NaturalSpawnerPerfMixin`, `FunctionPerfMixin`,
  `FunctionLinePerfMixin`, `CommandBlockPerfMixin`, `PathFinderPerfMixin`, `WrappedGoalPerfMixin`,
  `LevelEntityGoalScopePerfMixin`; [../server/perf/ce-deep.jfc](../server/perf/ce-deep.jfc); `/cdevperf deep` in
  Creative Devtools `perf/PerfCommand`; tests [../tools/test_perf_hooks.sh](../tools/test_perf_hooks.sh)
  ([../tools/perf_hooks_test/](../tools/perf_hooks_test/))
- Loading events (3.9): Creative Common `perf/` (`PerfLoadEvents`, `PerfLoad`, `PerfLoadStages`), `client/PerfLoadClient`
  and the mixins `ReloadListenerPerfMixin`, `SavedDataReadPerfMixin`, `DataFixCallerPerfMixin`, `DataFixVanillaPerfMixin`,
  `KubeJSScriptLoadPerfMixin`, `JeiLoggedTimerPerfMixin`, `JeiPluginCallerPerfMixin`, `JeiPrefixInfoPerfMixin`;
  `sp.sh launch-args`; tests `PerfLoadTest` in [../tools/perf_hooks_test/](../tools/perf_hooks_test/)
- World generation and lighting (3.10): Creative Common `perf/` (`PerfGenEvents`, `PerfGen`, `PerfLight`, `PerfDensity`,
  `PerfGenStat`, `PerfGenTimer`) and the mixins `ChunkStatusPerfMixin`, `PlacedFeaturePerfMixin`, `ConfiguredCarverPerfMixin`,
  `ChunkGeneratorStructurePerfMixin`, `StructureStartPerfMixin`, `NoiseSurfacePerfMixin`, `BiomeSourcePerfMixin`,
  `BlueprintBiomeSourcePerfMixin`, `NoiseChunkPerfMixin`, `AquiferPerfMixin`, `OreVeinPerfMixin`, `BeardifierPerfMixin`,
  `RandomStateDensityPerfMixin`, `HolderHolderPerfMixin`, `SplineCoordinatePerfMixin`, `LightEnginePerfMixin`,
  `LayerLightEnginePerfMixin`, `LevelLightCausePerfMixin`; [../tools/perf/report_t3.py](../tools/perf/report_t3.py); tests
  [../tools/test_perf_gen.sh](../tools/test_perf_gen.sh) (`PerfGenTest`, [../tools/perf/perf_tests_t3.py](../tools/perf/perf_tests_t3.py))
- Client frames (3.11): Creative Common `perf/` (`PerfFrameEvents`, `PerfFrames`, `PerfMixinScan`, the render-thread part
  of `PerfListeners`), `client/PerfFramesClient` and the client mixins `MinecraftFramePerfMixin`,
  `GameRendererFramePerfMixin`, `LevelRendererFramePerfMixin`, `EntityRenderFramePerfMixin`,
  `BlockEntityRenderFramePerfMixin`, `RubidiumChunkBuildPerfMixin`; `report_md.render_client`; tests `PerfFramesTest` in
  [../tools/perf_hooks_test/](../tools/perf_hooks_test/) and `test_report_t4` in [../tools/perf/perf_tests.py](../tools/perf/perf_tests.py)
- Untracked output: `perf/recordings/`, `perf/parsed/`, `perf/reports/`, `perf/incoming/`, `perf/.cache/`, `perf/sessions/`

## 6. Offline checks (done 2026-09-28, scratch server from `deploy/latest`, 338 jars)

- **Overhead A/B.** Same seed, Chunky radius 400 (2601 chunks):

  | Run | Boot | Pregen | Idle tick |
  |---|---|---|---|
  | No recording | 51.2 s | 1:34 | 1.33 ms |
  | Recording | 51.2 s | 1:34 | 1.36 ms |
  | No recording | 51.0 s | 1:34 | 1.72 ms |

  A first recorded run looked 20% slower only because analysis ran on the same machine at the same time. Don't
  do that during an A/B.
- **Launch path.** `LaunchServer.sh` with the starter jar showed `Started recording 1` and created
  `perf/jfr-repo/<run>/`. `dump.sh` and `dump.sh 20s idle` both wrote files. A clean stop removed the run
  folder.
- **Report inputs.** `perf_report.py` read a dumped file and the live repository folder, including the chunk
  still being written.
- **Mixin resolver.** Checked against the `.mixin.out` ground truth (numbers in 3.4).

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **PF-125:** ([d_wood_before.qb](todo/build_1_4_0/tests_draft/d_wood_before.qb)) Wood world, before: every row of the step 3c table placed and filled. Action: `wood_world.py feed table`: 72 blocks placed without neighbor updates, contents merged in; the old jars checked by the boot log. Expected: fixture: every block placed, every content accepted, the 7 traders registered with their stock and money; the log shows the old cut (613 Every Compat blocks, 28 other ids).
- [ ] **PF-126:** ([d_wood_before.qb](todo/build_1_4_0/tests_draft/d_wood_before.qb)) Wood world, before: every cut block once, every cut item in a chest. Action: `wood_world.py feed sweep` (410 blocks in their default state, 2 apart) and `feed items` (19 chests; the last holds two filled drawers as items). Expected: fixture: every id of step3c_cuts.csv and the three smoked racks exists on the old jars and is placed.
- [ ] **PF-127:** ([d_wood_before.qb](todo/build_1_4_0/tests_draft/d_wood_before.qb)) Wood world, before: a train on a curved track in smoked and in fir, standard, wide and narrow. Action: six lanes: two straight legs, a bot joins them with a curve, two stations, a one-bogey train assembled and sent round by a computer; the first train carries a filled smoked chest and smoked planks. Expected: fixture: six curves with the right track material, six trains assembled, each seen at both ends of its lane.
- [ ] **PF-128:** ([d_wood_before.qb](todo/build_1_4_0/tests_draft/d_wood_before.qb)) Wood world, before: a picked-up drawer, a bot's inventory, then saved, checked and copied. Action: a survival bot breaks a filled smoked drawer and keeps it; another holds six kinds of cut items and one in its ender chest; both leave; `save-all flush`; `wood_world.py snapshot` and `known`; the world copied with saving off. Expected: the saved world holds exactly what wood_world.py placed (`known ok=N bad=0`); perf/runs/wood140/before_world and before.json exist.
- [ ] **PF-129:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: boot log on an old world. Action: boot log of the current jars on the saved before world. Expected: 698 Every Compat blocks and 409 other ids cut, one wood merged into oak, the four Create: Dreams & Desires woods, Lightman's Currency and Dramatic Doors Biomes O' Plenty parts and river left out; no survivor missing, no track material lost, no dictionary id missing.
- [ ] **PF-130:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: the old world loads as oak, nothing lost. Action: all chunks of the fixture loaded, the two bots join and leave, every chunk, the trader data and the track graph touched (`feed marks`), `save-all flush`; `wood_world.py snapshot`, then `compare` with the before save. Expected: `compare ... bad=0`: every cut block and item is its oak one with the same state; contents, cushions, sheets, drawer counts, upgrade, lock, sign text, trader stock, price and money kept; curves keep their gauge; kept woods unchanged; one retype line per old block entity type.
- [ ] **PF-131:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: the swapped containers, doors and traders work in play. Action: `/cdevtest inv`, `state` and `be` on one block of each table row; a bot opens the double chest, the cupboard and a trapped chest; the smoked drawer takes one more item; the open door closes. Expected: the double chest is one of 54 slots; each opens a menu; the drawer counts one more cobblestone; doors keep half, hinge and open; the trader still knows its trader id.
- [ ] **PF-132:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: the six trains still run on oak track of the same gauge. Action: after the load, `wood_world.py trains 90` looks at both ends of every lane; the curve material and the first train's cargo read with `data get`. Expected: every lane that ran in PF-127 is seen at WEST and at EAST; curves read `railways:oak`, `_wide`, `_narrow`; the train carries a Quark oak chest and oak planks.
- [ ] **PF-133:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: saved, loaded again and compared again. Action: a restart on the same world; the chunks loaded and touched again (`feed marks2`), `save-all flush`; compared with the before save and with the first after save. Expected: both comparisons `bad=0`; the second load retypes nothing: no `saved block entity` line; the trains still run.
- [ ] **PF-134:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: a filled smoked drawer picked up before the cut keeps its contents when placed. Action: the bot that broke the drawer in PF-128 puts it down again. Expected: a Storage Drawers oak drawer with 432 cobblestone and 21 wheat.
- [ ] **PF-135:** ([d_wood_after.qb](todo/build_1_4_0/tests_draft/d_wood_after.qb)) Wood cut: rubber, treated wood, driftwood washing, river bark and the Banker without the cut woods. Action: `/cdevtest makes` and `rdetail`; a river log stripped with an axe; four Bankers at each of levels 2, 3 and 4, their offers listed. Expected: rubber has its recipes; treated wood from `minecraft:planks` with 125 mB creosote in a Spout and a Bottling Machine; driftwood planks still come from washing; the stripped river log drops nothing; no Banker offer has an empty item.
- [x] **CQ-PNE-10:** ([k_ui.qb](../tools/scratch_query/batches/r0101/k_ui.qb)) Distant Horizons draws and makes nothing in the Nether, and still works in the Overworld. Expected: the Nether is ignored, the Overworld is not and has a level of its own; no level of the Nether generates. (TODO `creative-compat-publish #66`, `pack/server #38`) *2027-01-01 scratch client PASSED (r0101, CQ-PNE-10).*
- [x] **CQ-PNE-11:** ([k_ui.qb](../tools/scratch_query/batches/r0101/k_ui.qb)) The benchmark reads Distant Horizons' database beside the running client without killing it. Expected: at least ten reads give a count, the client answers afterwards, no hs_err file. (TODO `performance-and-server #67`) *2027-01-01 scratch client PASSED (r0101, CQ-PNE-11).*

## 7. Known issues: third-party hot spots (fixed 2026-10-03)

Found in the first server profile. Each is a throttle in Creative Common (the jar, 1.0.4, built, not in `mods/`) or
a KubeJS change, with its dial in `config/creativeengineering-common.toml` under `[perf]` (read live).
Checked on a scratch dedicated server (all 347 server jars, new jar): it booted, the mixin export shows every
one applied, and there are no errors from them in the log. None of it is tested under real load.

| Issue | Fix | Where | Dial |
|---|---|---|---|
| Horse armor effect used too many resources, was disabled | Back on, but the all-entities walk runs once per interval (not every tick) and effects last interval + 40 ticks. **Also fixed:** the registration used `minecraft:strong_regeneration`, a potion id, so the horse never got any effect even before it was disabled; now `minecraft:regeneration`; since 2026-10-31 Regeneration II, Health Boost II and Resistance II (armor_effects.md F9) | `server_scripts/magic/armor_effects.js`, `startup_scripts/func/armor_effects.js` | `mountEffectIntervalTicks` = 100 |
| Quark feeding trough re-searched constantly | After a miss (no trough, no real player tempting) the goal skips the search for 30 s. Hits are never stamped, so cached troughs are unchanged | `FeedingTroughModuleMixin`, `TemptGoalTroughRetryMixin`, `compat/TroughRetryAccess` | `troughMissCooldownTicks` = 600 |
| Create: Gravity ran for every entity in every dimension | `ForgeEvents#handleLogic` is canceled outside the listed dimensions (the End). An entity still carrying the low-gravity modifier runs it once more so the modifier is removed | removed 2026-12-29 with the mod Create: Gravity | none |
| Serene Seasons melt check every tick | `RandomUpdateHandler#onWorldTick` runs every 4th tick and the melt chance roll gets 4x the chance (`nextInt(bound / 4)`); same average rate for the mod's bounds 16/12/8/4 | `SereneSeasonsMeltThrottleMixin` | `seasonsMeltIntervalTicks` = 4 |
| Fruits Delight leaves tested the tag on every collision query | The handler's `is(BlockTags.LEAVES)` is rewritten to a projectile-first test (`FruitsDelightHooks.isLeafForProjectile`); same result. Mixin cannot inject into another mixin's handler, so this is a bytecode edit in a mixin config plugin. Moved to Creative Delight's `fruitsdelight` compartment 2026-10-27 (applies with Fruits Delight 0.5.11 only) | CD `mixin/fruitsdelight/FruitsDelightLeafCheckMixin` (empty anchor), CD `compat/CDMixinPlugin`, CD `compat/FruitsDelightHooks` | none (applies at launch) |

Notes:

- Snow Under Trees (the other half of the original melt-check finding) was removed from the pack in 1.0.2; only
  Serene Seasons' own handler is left.
- The Fruits Delight patch does nothing if the handler is missing or looks different, so a Fruits Delight update
  can only lose the saving, never break the game. Check the mixin export for `isLeafForProjectile` after updating it.
- Trough: an ineligible animal (baby, in love) also counts as a miss, so its first search comes up to 30 s after it
  becomes eligible.

## 8. In-game test suite

- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): PASS SQ-ATC-02, -03, -04, SQ-PF-02, -05, SQ-WE-03, -04; not run SQ-WE-04b.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-WE-04b.
- SQ-PF-01 FAIL 2026-12-01 (r1130w2): `/cdevperf status` hooks line lists entity tick, random tick, chunk tick, natural spawning and others as not run with a pig and hopper ticking (TODO `pack/server #9`)
- SQ-PF-02 FAIL 2026-12-01 (r1130w2): report has no Entity types table (no minecraft:pig) with a pig ticking, same cause as SQ-PF-01 (TODO `pack/server #9`)

- [ ] **PF-01 recording starts:** deploy the build that includes `server/` and start the server with
  `LaunchServer.sh`/`.bat` -> the console shows `Started recording 1`, `perf/jfr-repo/<date>_<pid>/` exists,
  and the launch line shows `-Xmx6G -XX:FlightRecorderOptions=...`.
- [ ] **PF-02 no slowdown:** play normally for 30 minutes -> `/forge tps` and the feel match the previous
  session, and there are no new errors in the log.
- [ ] **PF-03 disk stays bounded:** after an hour or more of play -> `perf/jfr-repo/` stays under about 512 MB.
- [ ] **PF-04 dump:** `perf/dump.sh 10m` (or `perf\dump.bat 10m`) -> prints `Saved ... to perf/recordings/server-...jfr`.
- [ ] **PF-05 report:** copy the file here and run `perf_report.py` on it -> the page opens, the server thread
  has several thousand samples, and the mods table and tick phases are filled in.
- [ ] **PF-06 lag capture:** when the server lags, dump within a few minutes -> "Busy seconds" lists the lag
  seconds and the mods whose share jumps.
- [ ] **PF-07 clean stop:** `stop` the server -> the run folder under `perf/jfr-repo/` is removed and
  `perf/exit/hotspot-pid-<pid>-...jfr` appears (at most 3 kept after the next launch).
- [ ] **PF-08 compare:** run a later recording with `--baseline <earlier>.summary.json` -> "change" columns
  appear.

- [ ] **PF-09 report, server running:** `perf/report.sh 10m` -> prints the window summary and
  `Saved ... perf/reports/<name>.zip`; the zip has `recording.jfr`, `jvm/threads-1..3.txt`, `logs/`,
  `system.txt`, `files.sha1`, `REPORT.md`. (Scratch: done, 13.5 s, 28 MB zip for a 5 min window.)
- [ ] **PF-10 no secrets:** `unzip -p <zip> '*' | grep -c '<discord token>\|<rcon password>'` -> 0, and a
  player's IP from a login line shows as `/<ip>`. (Scratch with fake values: 0 hits.)
- [ ] **PF-11 after a crash:** after a watchdog crash (or a stop), `perf/report.sh` -> the zip has
  `previous-run/hotspot-pid-...jfr` and the crash report. After a `kill -9` it has the leftover
  `perf/jfr-repo/<folder>/` instead. (Scratch: the watchdog case was done; kill -9 was not tested.)
- [ ] **PF-12 intake:** `python3 tools/perf/ingest_report.py <zip>` -> `perf/incoming/<name>/index.html` shows
  the right pack version, the timeline with lag/crash marks, and links to `perf.html` / `previous-*.html`
  with no "unattributed jars" warning. (Scratch: done; 1.0.2 "mods differ", as expected for dev jars.)
- [ ] **PF-13 Windows:** no `report.ps1` yet; build it if a Windows server ever needs it.

Pack events (3.6), scratch-queue rows SQ-PF-01 to -06:

- [x] **PF-14 hooks load:** PASSED 2026-10-26 after a fix (the 9 mixins sat in the client list and never applied on a
  dedicated server; moved to `mixins`): all hooks run, 320 KubeJS handlers wrapped, no mixin warning. boot with the recording -> no mixin warning for the 9 perf mixins; `/cdevperf status`
  shows recording `ce`, all 10 events recorded, every hook run but chunk wait, and some KubeJS handlers wrapped.
- [x] **PF-15 dump and report:** PASSED 2026-10-26 (scratch nb2). `/cdevperf dump smoke` -> `perf/recordings/server-...-smoke.jfr`; its report has the
  measured section: ticks, one row per dimension, KubeJS handlers named `server_scripts:...:line`, entity and
  block entity types.
- [ ] **PF-16 chunk waits:** partial 2026-10-26: one sync load (`spreadplayers`, no player to `/tp`) listed with
  caller `Level#getChunk` and phase; the player-teleport caller is still unchecked. in a fresh normal world, `/tp` into unexplored land a few times, then dump -> Chunk
  waits lists them with the caller (the teleport / player move).
- [ ] **PF-17 overhead:** partial 2026-10-27 (section 10): 5:26 with the events, 5:12 without, one run each; repeat the pair. Chunky pregen of 2601 chunks with the pack events on and with them off (copy of the jfc)
  -> the same time within noise (1:34 in the 2026-09-28 A/B).
- [x] **PF-18 reload:** PASSED 2026-10-26 (320 before and after). `/reload` twice, `/cdevperf status` -> the wrapped-handler count does not grow; no KubeJS errors.
- [ ] **PF-19 client:** a client (no recording) boots and plays as before; `/cdevperf status` in single player says
  no recording.

## 9. History

- 2026-10-27: Pack evaluation (section 10): server boot, pregen and idle on three scratch servers (DH on / events off /
  DH off), a throwaway client for startup, world join, FPS and single-player exploring. Biggest findings: Armor Trims'
  JEI page costs 58 s per join; Distant Horizons' server and client threads; heap near the cap; worldgen 3.5x slower than
  2026-09-28. PF-17 partial.

- 2026-10-26: Pack events built (3.6, TODO `server #9`): ten `creativecommon.*` JFR events from 9 patcherMod
  mixins, `/cdevperf status|dump`, the events in `ce-server.jfc`, `PerfParse` and `perf_report.py` read them (new
  "Measured by the pack's hooks" section). Headless JFR and report tests pass; Creative Common 1.1.03 rebuilt;
  live checks queued as SQ-PF-01 to -06.
- 2026-10-26 (scratch run nb2): the 9 perf mixins were in the `client` list of `creativeengineering.mixins.json`, so a
  dedicated server never applied them (`/cdevperf status`: no hook run, 0 handlers wrapped); moved to the common list,
  Creative Common 1.1.03 rebuilt and installed 15:54. PF-14, PF-15, PF-18 PASSED, PF-16 partial; PF-17, PF-19 open.

- 2026-10-03: Known issues (section 7) fixed: 5 throttles in Creative Common `[perf]` plus the horse armor pass, and a
  wrong effect id found while doing it. Scratch-server boot and mixin export checked. Creative Common 1.0.4 jar built, not
  installed to `mods/`.

- 2026-09-30: Server report built (3.5): `server/perf/report.sh`, `tools/perf/ingest_report.py`,
  `perf_report.py --name`, and the dump on exit in both launch scripts. That fixes the recording a watchdog
  crash used to delete. Tested on a scratch server running, crashed (before the fix: no recording) and after a
  watchdog crash (254 MB exit dump).

- 2026-09-28: Studied the options (JFR vs spark vs Observable vs vanilla `/jfr`), prototyped on a scratch
  server, and A/B-tested the overhead. Built `tools/perf/`, `server/` (launch scripts with the recording and the
  arg-passing fix, dump helpers, settings, README) and the deploy category. BUILT, not deployed.
  - First findings on a playerless scratch server, all to confirm on the live server:
    - idle: snowundertrees, KubeJS `LevelEvents.tick` (the `armor_effects.js` horse walk runs
      `getAllEntities()` every tick in every dimension), sereneseasons
    - worldgen: blueprint's biome wrapper 8.8%, the copycats `customOcclusion` mixin 8.3%, immersive_weathering
      icicles 3.3%
    - Distant Horizons' server-side LOD builders: about 28% of all CPU samples and 23% of allocation during pregen

## 10. Pack evaluation, 2026-10-27

One session, the `mods/` jars of 2026-10-27 00:14 (Creative Common 1.1.03 23:36, CD 22:30; 368 server jars, 413 client
jars), Ryzen 5 5600H (12 threads), 14.5 GB RAM, Java 17. Server: three scratch dedicated servers on seed
-8188900049893920259 (`tools/perf/eval/eval_server.sh`, normal world with structures, `-Xmx6G` as shipped, JFR with
`ce-server.jfc`). Client: a throwaway client with the user's options (windowed, FPS uncapped, no pause on lost focus),
`-Xmx10240M` and G1 flags from the real launch, JFR from JVM start, the pe3 world copied into `saves/`; a scratch
server script idled at spawn, then teleported the player 6 times 1500 blocks apart in spectator
(`tools/perf/eval/eval_client.py`). Reports: `perf/reports/eval1-*`, `eval3-*`, `eval-client` (untracked).

### 10.1 Numbers

| Measure | Result | Earlier |
|---|---|---|
| Server boot, launch to `Done` (wall) | 225 s, 224 s (DH on); 212 s (DH off) | |
| of which: JVM start to datapacks loaded | 91 s | |
| of which: "Preparing level" to spawn region | 52 s (EarthFill structure veto 31% of worker samples, stronghold-ring biome search 29%) | |
| of which: spawn region (441 chunks) | 65 s (DH on), 62 s (DH off) | |
| `Done (...)` figure | 118.7 s, 118.6 s, 114.3 s | 51.2 s (2026-09-28, 338 jars) |
| Server `/reload` | 28 s | |
| Idle MSPT, no player (`/forge tps`, after 4 min) | 5.5 ms (events on), 4.8 ms (events off), 5.1 ms (DH off) | 1.3-1.7 ms |
| Pregen, Chunky radius 400 at 4000 4000 (2601 chunks) | 5:26 (events on), 5:12 (events off), 4:21 (DH off) | 1:34 |
| Pregen: heap after GC, `-Xmx6G` | 4.7-5.5 GB; 696 young GCs, 10.2 s of pauses, longest 1.19 s | |
| Pregen: per-chunk stage means | noise 177 ms, light 93 ms, features 81 ms, full 31 ms, biomes 18 ms | |
| Client launch to "Sound engine started" | 100 s; 97 s without ATLauncher's debug log config | user's logs: 63 s (May), 81 s (Jul), 82 s (Sep), 92 s (Oct median) |
| Client launch to usable title menu | about 139 s; about 133 s without the debug log config | |
| World join, Play clicked to playable (existing world) | 95 s to "joined", about 190 s to playable (cold); 180 s (second launch) | user's logs (integrated server start to joined only): 28 s (May), 31 s (Aug), 58 s (Oct median) |
| of which: datapack load before the integrated server starts | 62 s, 62 s | |
| of which: JEI start after joining | 89 s, 77 s; Armor Trims' trim page 58.7 s, 58.2 s | |
| Client FPS, uncapped (render distance 8) | 156-481, averages 174-403 at spawn and in new land | user caps at 30 |
| Single player integrated server, idle at spawn | median 26.5 ms, p95 48.5 ms, 73 ticks over 50 ms in 95 s | |
| Single player, exploring (6 teleports to new land) | 11.8 TPS, median 23.9 ms, 129 ticks over 50 ms, one 29 s tick; heap after GC 6.6-9.0 GB of 10 GB | |
| Single player, back at spawn | 20 TPS, median 12.0 ms, p95 14.3 ms | |
| Probe suites run (`/fdtest all`, `/cdjtest`, `/fgdtest all`, `/kttest`, `/sntest`, `/vtdtest all`, `/mgtest`) | median tick 15.7 ms, 15 ticks over 50 ms, longest 5.7 s (`/vtdtest` serializing 12,683 loot tables) | |
| Block states | 770,959 of 1,048,576 | same as 2026-10-26 |

Client startup and join times come from `python3 tools/perf/log_timings.py --months logs` (user's real launches, by
month). The log's join number starts at "Starting integrated minecraft server", so it leaves out the 62 s datapack
load and the JEI start: a real join is about 3x what the log says.

### 10.2 Findings, biggest first

1. **Armor Trims JEI page: 58 s of every world join (client).** `SmithingTemplateJEI#registerRecipes` calls Armor
   Trims' `ArmortrimRecipeMaker.getTrimmingRecipes`; each `TrimmableItem#applyTrim` calls
   `LargeItemLists.getAllTrimmable` -> `getAllItemsOfType` -> `getAllItems`, which rebuilds a list of every registered
   item each time (92% of the render thread in the JEI window; 110 MB/s allocation). It makes only 288 trim recipes.
   Fix: cache `LargeItemLists.getAllItems` / `getAllItemsOfType` (the item registry is frozen by then) with a
   Creative Common mixin, or build the 288 recipes from the pack's own list. Expected: join about 60 s shorter.
2. **Distant Horizons.** Server, no player: the DH LOD builder takes 71% of all CPU samples and 72 MB/s of
   allocation while idle; during pregen 37% of samples, 211 MB/s, and the longest tick 664 ms (62 ms without DH);
   pregen 25% slower (5:26 vs 4:21); boot 12 s slower. Single player: DH's world-gen thread is 42% of all client JVM
   samples, more than vanilla worldgen (20%); the integrated server fell to 11.8 TPS while exploring. `mod_sides.md`
   lists DH as optional on the server. Options: drop it from the server jar set, or cap its server threads; on the
   client, lower DH's generation threads / distant generation.
3. **Heap close to the cap.** Server `-Xmx6G`: 4.7-5.5 GB live after GC during pregen (the 1.19 s young pause and
   10 s of pauses per 5 min come from that). Client `-Xmx10240M`: 6.6-9.0 GB live while exploring (6.1 s of GC pauses
   in 5 min). Same pattern as the 2026-10-03 G1Full spiral (section 7 notes). The machine has 14.5 GB, so the client
   cannot simply get more; cutting DH and the item-list churn above lowers it.
4. **Worldgen cost grew 3.5x since 2026-09-28** (1:34 -> 5:26 for the same pregen; DH explains about 1:05 of it).
   Noise stage 177 ms per chunk (Tectonic density functions, Blueprint's modded biome source 6.9% of worker samples);
   the pack's own EarthFill (`EarthFill$1#column` from `EarthCheck#cancels` / `countEarth`) 7.6% of worker samples in
   pregen and 31% of the pre-spawn gap; PlacementPriority `predictSet` 14% of that; Twigs `ObeliskStructure#canGenerate`
   5.8%; copycats `customOcclusion` 2.5%. A column-height cache for EarthFill (same columns are sampled by `footprint`
   and `countEarth`) is the cheapest pack-side win.
5. **Cave plants pop off as items when a chunk first ticks.** After boot the spawn area held 672 item entities, 98%
   below y 50: 299 moss carpet, 65 wheat seeds, 58 cocoa beans, 53 azalea, 42 IE hemp seeds, 35 flowering azalea,
   glow berry pips, Miner's Delight gossypium and cave carrots, 16 torches; plus 227 falling sand / gravel entities.
   Chunks that were only pregenerated hold none, so it happens when chunks become ticking around a player. With
   them ticking, item entities were 29% of tick time in the probe window (458 per tick, 14 µs each with ItemPhysic).
   Cause traced 2026-10-27, fix built: section 10.6.
6. **KubeJS per-level tick handlers.** `armor_effects.js:81` and `dragon_autorepair.js:73` (`LevelEvents.tick`) run
   in every one of 16 dimensions every tick: 66,272 calls each in 211 s, 0.6 ms per tick together, single calls up to
   555 ms. One `ServerEvents.tick` handler that checks the interval first would cut this to one cheap call per tick.
7. **MCA villager spawn stalled the server 5.1 s** during pregen: `forge.net.mca.util.WorldUtils#spawnEntity` loaded an
   ungenerated chunk on the server thread (ChunkWait event).
8. **Client startup:** CTM's `TextureMetadataHandler` is 14% of all startup samples; ATLauncher's debug log config adds
   about 5 s and writes a 162 MB `debug.log` and 5,575 dumped class files (44 MB, `/tmp/classDump*`, 173 MB there now) per
   session.
9. **Pack events overhead (PF-17, SQ-PF-04):** pregen 5:26 with the events on, 5:12 off (one run each, 4%); idle 5.5 vs
   4.8 ms. Not decided: needs a repeat pair before calling it noise.

Not a problem: client frame rate (uncapped 156-481 FPS); the dimension count (15 empty dimensions about 0.07 ms each).

### 10.3 Fix for finding 1: Armor Trims list cache (built 2026-10-27, scratch server PASSED 2026-10-27, client check open)

Bytecode read of Armor Trims 1.3.3 `LargeItemLists`: `getAllItemsOfType(Class)` copies the whole item registry
(`getAllItems`) and grows its result one `ArrayUtils.add` at a time; `getAllTrimmable` calls it for each class in
`allTrimmableClasses` (only `ArmorItem` in this pack) and adds the items of `allTrimmableTags`. Callers besides the
JEI maker (`TrimmableItem#applyTrim`): the trimmed-item decorator mixin (every rendered stack), the smithing screen
(every frame) and `UntrimmingSpecialRecipe#matches` / `assemble` (every crafting grid change). All only read the
list or call `contains`.

`mixin/ArmorTrimsLargeItemListsMixin` (HEAD + RETURN injects on both methods) and `compat/ArmorTrimsItemCache`:

- nothing is cached until `ForgeRegistry#isLocked` on the item registry, so Armor Trims' common-setup calls run as before;
- `getAllItemsOfType`: one read-only copy per class for the session;
- `getAllTrimmable`: one read-only list per tag generation (bumped on `TagsUpdatedEvent`) and per size of the two
  Armor Trims lists; `contains` answers from a set. Same entries and order as Armor Trims builds.

Tests: SQ-ATC-01 to -04 (scratch server, probe `tools/armor_trims_cache_test/atc_probe.js`), CQ-ATC-01 to -03
(client, JEI start time and trim rendering) in `scratch_queue.md` (removed 2026-12-01).

### 10.4 Fix for finding 6: horse walks (built 2026-10-27; scratch 2026-10-27 found `level.players()` broken, fixed; player check PASSED on a bot 2026-10-28, SQ-HT-02 / -03)

The horse passes of `server_scripts/magic/armor_effects.js` (mount effects) and
`server_scripts/equipment/dragon_autorepair.js` (horse armor repair) moved from `LevelEvents.tick` to one
`ServerEvents.tick` each. The handler checks its interval first (`[perf] mountEffectIntervalTicks`,
`[dragon_gear.autorepair] intervalTicks`), then walks `getAllEntities()` only in levels whose `players()` is not empty.
Before: 16 Rhino calls per tick per script, and a full entity walk of every loaded dimension each interval. After:
1 call per tick per script, which returns at the modulo check on all but one tick per interval.
Side effect: a horse in a loaded dimension with no player in it (spawn chunks, chunk loaders) no longer gets the
effect or the repair until a player enters. The player-slot passes (`PlayerEvents.tick`) are unchanged.
Tests: SQ-HT-01 to -03 in `scratch_queue.md` (removed 2026-12-01), AE-11 / AE-12 in game.

### 10.5 CTM model bake (finding 8, investigated 2026-10-27; CTM removed 2026-10-27, out of 1.1.04)

`eval-client.jfr`: 1,547 samples in `team.chisel.ctm.client.util.TextureMetadataHandler#onModelBake`, all on the
render thread, from 00:54:36 to 00:54:56 (about 20 s of startup; the handler also runs on every resource reload).
For every baked model it calls `getMaterials` on the root unbaked model, then on each dependency, and reads the CTM
metadata of each texture. All states of a multipart block share one `MultiPart`, so the whole texture walk repeats
once per state: `MultiPart#getMaterials` / `getDependencies` are 741 of the 1,547 samples, `MultiVariant` 131,
`BlockModel` parent resolution most of the rest. The metadata lookup itself is cached (`ResourceUtil.metadataCache`,
about 160 samples).

What uses CTM in this pack:
- Hard dependencies: none. Fantasy Furniture (optional, `side BOTH`) and FramedBlocks (optional, client; lets framed
  blocks connect when camouflaged with a CTM block) only.
- Model or blockstate JSON with a CTM loader: none in any jar or resource pack.
- CTM texture metadata that renders: Pneumaticcraft's pressure chamber window, FTB Quests' open barrier. Every
  Compat ships CTM metadata for Chipped variants (Chipped is not installed); Fantasy Furniture's
  `mod_support/ctm` pack is not enabled in `options.txt`.

Options were: remove CTM (those two blocks lose connected textures, about 20 s back), or a Creative Common mixin caching
`getMaterials` / `getDependencies` per unbaked model inside `onModelBake`. No 1.19.2 Forge replacement found.

**Done 2026-10-27: CTM removed.** Jar moved to `disabledmods/`, `mod_sides.md` row deleted, `pack/manifest.json` and
`MODLIST.md` regenerated (412 mods). Test: CQ-CTM-01 in `scratch_queue.md` (removed 2026-12-01).

### 10.6 Fix for finding 5: no drops from first-tick water (built 2026-10-27, scratch server PASSED 2026-10-27)

Cause: generated water flowing for the first time. Vanilla `ChunkMap.prepareTickingChunk` calls
`LevelChunk.postProcessGeneration` when a chunk first becomes ticking (not when it reaches FULL, so pregen never runs
it). That ticks every fluid in the chunk's `PostProcessing` marks (aquifer and carver water edges), and the fluid ticks
that springs scheduled during generation fire on the first ticks. Water that was standing as a wall then flows into
caves: `FlowingFluid.spreadTo` replaces moss carpet, grass (wheat and hemp seeds), azalea, cave vines (glow berries),
torches, cocoa and Miner's Delight plants with drops, and the block updates of the flow make gravel and sand fall.

Evidence, read-only scan of the pregenerated, never-inhabited FULL chunks of `saves/WorldG` (603 chunks, 30 region
files; scripts in the session scratchpad):
- about 900 `PostProcessing` marks per chunk, almost all water; plus 13,155 pending water `fluid_ticks` below y 50;
- of 21,000 cave plants below y 50 only 11 stand on air, so placement is not the cause;
- 389 water marks or ticks border open space (367 below y 50); a flood fill from them inside each chunk reaches
  100 grass, 62 moss carpet, 22 azalea / flowering azalea, 10 cave vines: the same mix as the eval's items.

Fix (Creative Common `worldgen/FirstTickWater`, `LevelChunkFirstTickWaterMixin`, `FlowingFluidSettleMixin`,
`BlockPopResourceSettleMixin`). The water moves as in vanilla; only the items are dropped:
- `postProcessGeneration` HEAD opens a settling window on the chunk when it has `PostProcessing` marks or
  `InhabitedTime` 0;
- a fluid tick in a settling chunk, or at a position settling water spread to (carried by `spreadTo` and refreshed on
  each spread, so a flood keeps the rule past the chunk edge), is settling;
- while a settling fluid tick runs, `Block.popResource` (the private `Supplier` overload every block drop goes through)
  spawns nothing. That covers the blocks the water replaces and the plants that lose their support in the same tick
  (cave vines, carpets on a washed block, torches). Lava drops nothing in vanilla anyway;
- nothing runs during generation (no startup or pregen cost); outside a window a fluid tick costs one map lookup.
- 2026-11-03 (now in Creative Worldgen): the settling flag is cleared at the end of every level tick and the drop hook
  checks the thread that set it. RETURN of `FlowingFluid.tick` does not run when the tick throws or another mod cancels
  it after the HEAD hook; a flag left set skipped every block drop in the world (suspected cause of SQ-LBS-04, r1103).
- Config: `[worldgen.systems] firstTickWater` (default on; off = vanilla drops) and `[worldgen.first_tick_water]
  windowTicks` (default 600 = 30 s, 0 to 72000; 0 = no window). Both apply at once.

Changed 2026-10-27 at the owner's request: the first build made settling water flow around plants (`canHoldFluid`
refused them) so they stayed in place; now the water flows as in vanilla and the plants it reaches are removed without
items.

Side effects: inside the window a player's water, or any block a fluid tick breaks there, also drops nothing (only in
never-visited land). Not covered: drops from later scheduled block ticks (sugar cane, cactus, bamboo checking their
support a tick after the flow), and the falling gravel and sand from generated `block_ticks`.
Tests: SQ-FTW-01 to -05, CQ-FTW-01 in `scratch_queue.md` (removed 2026-12-01); count with
`python3 tools/perf/eval/entity_census.py WORLD`.

### 10.7 Finding 4 traced: EarthFill and the noise stage (investigated 2026-10-27; options 1-4 built, 10.8)

Source: `perf/recordings/eval1-pregen.jfr` (Overworld only, 52,720 worker samples), stacks read from
`perf/parsed/eval1-pregen`; density functions read from the Tectonic 2.3.5a and Terralith 2.3.12 jars. Shares are
of all worldgen worker samples.

**One root cause under both.** `ChunkGenerator#getBaseColumn` / `getBaseHeight` (`iterateNoiseColumn`) is 19.7% of
worker CPU. Callers: EarthFill 8.7%, Twigs' obelisk 5.1%, vanilla 2.6%, MES 1.1%, PlacementPriority 1.0%,
MetaStructure 0.8%. Each call builds a new `NoiseChunk` (its constructor re-wraps the whole noise router and hashes
every density-function record, `Objects#hashCode` + `HashMap$TreeNode`: 31% of an EarthFill column read), then
evaluates the full 384-block column with 2x2 interpolation corners (about 40x more corner work per column than a
chunk fill).

**Noise stage (fill 27.9% of worker CPU, 168 ms per chunk):**

| Part | Share of worker | Cause |
|---|---|---|
| Tectonic `legacy/cliffs` per block | 9.9% in fill + 3.6% in column reads | terratonic's `final_density` ends in `min(..., tectonic:overworld/legacy/cliffs)`, outside `interpolated`, so vanilla's per-block `cache_all_in_cell` evaluates it for every block. Its inner spline's coordinate is `y + 2 * (noise offset/1 + noise offset/2)` and its nested points read `noise cliffs/rarity`: three 2D noises (`y_scale 0`) with no `flat_cache`, sampled per block. 35% of fill |
| Aquifer `computeSubstance` | about 4% | vanilla aquifer, per block |
| Material rules (aquifer + ore veins) | about 2.7% | vanilla |
| Beardifier | about 1.5% | vanilla + soft beard (`TerrainAdaptation#addSoft` 0.4%) + YUNG |
| Tectonic Java DFs | 2.4% | `ErosionNoiseDensityFunction` 1.5%, `DynamicReferenceDensityFunction` 0.8% (Terralith extras; its `mapAll` does not visit its targets, so NoiseChunk caches never reach inside) |

The pack's `kubejs/data/minecraft/worldgen/noise_settings/overworld.json` (a copy of Terralith's, written by
`gen_nether_worldgen.py` for the surface rules) has `size_vertical 1`; Tectonic's own has `2`. That only doubles
interpolation corners (`advanceCellX` + `initializeForFirstCellX`, 7% of fill), so it is not the main cost.

**EarthFill (8.8% of worker CPU, 31% of the pre-spawn gap):** 99.7% is column reads (`predicted` -> `getBaseColumn`);
the counting itself is negligible. Paths: real starts 72%, PlacementPriority predictions 18%, `skipVetoedSlot`
meta re-tries 10%. The column cache lives for one `filter` call, so each start, each prediction and the later real
start of the same chunk read their columns again. Inside a read: NoiseChunk build 31%, the cliffs term 15%.

**Structures that cannot place in this dimension.** 1.19.2 runs every structure set in every noise dimension and
checks the biome only after `findGenerationPoint` (1.19.3 added the up-front filter). In this Overworld-only pregen:
Twigs' bloodstone obelisk (Nether, 36 `getBaseColumn` per try) 5.1%, `NetherFossilStructure` 1.3%, MES End
structures 1.1%, and an unknown part of `JigsawStructure` (2.1%, assembles before the biome check).

**Options, best first:**

1. **Skip impossible structures (Creative Common, exact).** HEAD of `tryGenerateStructure` (beside `skipVetoedSlot`):
   return false when the structure's biome set has no biome in the generator's `possibleBiomes()`. The weighted pick
   still rolls the same randoms, so every world generates the same. About 7.5% of worker CPU, plus jigsaw time.
2. **Cache the cliffs noise (datapack override of `tectonic:overworld/legacy/cliffs`).** Wrap the offset sum and the
   rarity noise in `interpolated(flat_cache(...))`, keep `y` exact. 2D noise drops from per block to per column;
   up to 13.5% of worker CPU, about a third of the noise stage. Not exact: cliff tops move by a fraction of a block,
   so new chunks next to old ones can show a seam at cliffs. Needs a decision for existing worlds.
3. **Shared EarthFill column cache (Creative Common).** One bounded cache per `RandomState` and grid cell, shared by
   predictions, retries and the real start, storing only what `Terrain` needs (top, top-is-water, air/water/solid
   runs) instead of a 384-entry `NoiseColumn`. Exact. Removes the repeat reads (at least the 28% from predictions
   and retries). Twigs / MES `getBaseColumn` could go through the same cache with a redirect.
4. **`sampleGrid` 2 -> 4** (config only). 4x fewer cold reads; terrain between 4-block noise corners is linear except
   the cliffs term. Rerun `tools/earth_fill_sim.sh` first to check cancel rates.
5. **Reuse predicted starts (NOT TO BE BUILT, owner decision 2026-10-27).** PlacementPriority's prediction already builds the start the chunk will later make;
   keeping the `StructureStart` (not only boxes) and handing it to the real `tryGenerateStructure` would skip the
   second assembly and EarthFill pass. Larger change; touches the determinism contract above.
6. Not worth it alone: `size_vertical` 2 (7% of fill, changes terrain); a NoiseChunk wrap cache (record hashing,
   about 2% of worker; options 1 and 3 cut the calls instead).

### 10.8 Worldgen hot spots built: options 1-4 of 10.7 (2026-10-27)

Owner decision 2026-10-27: build options 1-4, the cliffs change to terrain accepted. Option 5 is NOT TO BE BUILT (owner decision 2026-10-27: small gain, touches the determinism contract; TODO
`perf #13`). Status: BUILT, installed 2026-10-27 15:14, scratch server PASSED 2026-10-27 except SQ-WGP-06 (cliffs alone) and the client rows
(SQ-WGP-01 to -08, CQ-WGP-01/-02 in `scratch_queue.md` (removed 2026-12-01)).

| Option | What was built | Exact? | Switch |
|---|---|---|---|
| 1. Skip impossible structures | `worldgen/DimensionFilter` + the end of `ChunkGeneratorStructureFrequencyMixin#skipVetoedSlot` (HEAD of `tryGenerateStructure`, after the veto and the meta-slot decision): returns false when no biome in the generator's `possibleBiomes()` passes `MetaSlots.canSpawnAmong` (biome rules and fits applied). Meta structures are not filtered. Cached per (biome source, structure), cleared on `TagsUpdatedEvent` and `ServerStoppedEvent`. Census reason `DIMENSION` | Yes: the biome rules and the replacement narrowing only narrow the biome test, the pick's randoms are rolled by the caller | `[worldgen.systems] dimensionFilter` (true) |
| 2. Cache the cliffs noise | `kubejs/data/tectonic/worldgen/density_function/overworld/legacy/cliffs.json`: Tectonic 2.3.5a's file (MIT, the same in its `tectonic` and `terratonic` packs) with the `2 * (offset/1 + offset/2)` term of the y spline's coordinate and both `cliffs/rarity` coordinates wrapped in `interpolated(flat_cache(...))`; `y` stays exact. 3 noises per block become 3 per 4x4 column corner | No: those terms are bilinear across each 4x4 cell, so cliff faces move by a fraction of a block; new chunks next to old ones can show a step (CQ-WGP-01) | delete the file (pack data; it outranks Tectonic only if KubeJS's folder pack sits above `tectonic/terratonic`, SQ-WGP-02 checks) |
| 3. Shared terrain cache | `EarthFill.predicted` reads through a Guava cache per (generator, RandomState, grid, min y, height), 65,536 columns each, cleared on `ServerStoppedEvent`; a per-start map still fronts it. Columns are packed 2 bits per y (air / water / other) with top and top-is-water, about 100 bytes. `getBaseColumn` is not touched by any pack mixin (DistantClip only clamps `fillFromNoise` and `NoiseChunk#forChunk`), so a cached column is what a fresh read returns | Yes (offline: EarthFillTest 7, 2000 random columns, 0 mismatches) | `[worldgen.systems] sharedTerrainCache` (true) |
| 4. `sampleGrid` 4 | CEConfig default 2 -> 4, the instance toml too; `tools/earth_fill_sim.sh` takes `GRID=n` (default 4) | No: earth/water counts at shores and cliffs move by a few blocks; cancel rates below | `[worldgen.earth_fill] sampleGrid` |

Expected gain from the 10.7 shares (of worker CPU in the eval pregen): option 1 about 7.5% plus jigsaw time, option 2
up to 13.5%, option 3 at least the 28% of EarthFill's 8.8% that predictions and retries re-read, option 4 most of the
rest of EarthFill's cold reads. Measured 2026-10-27 (10.9): pregen 5:26 -> 3:50, `Done` 119 s -> 86 s.

**`sampleGrid` 4 vs 2 offline** (`GRID=2|4 tools/earth_fill_sim.sh 4242 60`, vanilla terrain, 60 sites each, 2026-10-27):
cancel rates at every candidate limit pair moved by at most 4 points (1-2 starts of 60); medians and p90 of earth over
water / air moved by at most 7 blocks. Canceled % at (24, 64) / (48, 128), grid 2 -> 4: plains 67/35 -> 70/33, desert
77/48 -> 77/52, savanna 95/88 -> 95/90, snowy 77/48 -> 78/45, taiga 78/45 -> 75/45, mansion 13/0 -> 12/0; outpost and
igloo 0 in both. No family shifts one way, so grid 4 is kept.

### 10.9 Measured on scratch servers: did the fixes help? (2026-10-27 evening)

Yes. Same seed, square, jar set and machine as the 10.1 evaluation; one scratch server per world, one at a time
(`tools/perf/eval/wgp_run.sh`, series and group A run in `scratch_queue.md` (removed 2026-12-01) Run log).
Jar: Creative Common 1.1.03 built 13:45 (options 1-4, Armor Trims cache, first-tick water), installed 15:14 and hard-linked
into every world, so all seven ran the same build. DH on in all. `wgp_old` = every new option off and first-tick water
off: the same-day "before"; `wgp_new` = as shipped.

| Measure | Eval (10.1, morning) | `wgp_old` (all off) | `wgp_new` (as shipped) | `wgp_new_eo` (as shipped, pack events off) |
|---|---|---|---|---|
| `Done (...)` | 118.7 s | 119.3 s | **85.8 s** | 101.0 s |
| Launch to `Done` (wall) | 224 s | 222 s | **190 s** | 180 s |
| Idle MSPT at Done + 4 min (`/forge tps`) | 5.5 ms | 4.8 ms | **4.5 ms** | 4.9 ms |
| Pregen, Chunky radius 400 at 4000 4000 (2601 chunks) | 5:26 | 4:53 | **3:50** | 3:48 |
| Item entities at spawn, Done + 2 min | 672 | 593 (FTW off) | **72** | 72 |
| MSPT right after the pregen | | 14.1 ms | 11.2 ms | 10.2 ms |
| `/cwglocate census 96` (100,765 slot chunks) | | 886 s | **424 s** | not run |
| Pack share of worldgen CPU (Worker-Main, JFR) | 7.6% (EarthFill) | 11.2% | **5.3%** | |

Pregen 21% faster than the same-day all-off world and 29% faster than the morning eval; `Done` 28% faster. The
4:53 vs 5:26 gap between the eval and `wgp_old` (same options) is the horse-walk change (10.4) and run-to-run noise.

**Per option** (each world turns on one option against `wgp_old`; time to 500 / 2601 chunks from Chunky's progress lines):

| World | Option | `Done` | to 500 | Pregen | Idle MSPT | Exact? |
|---|---|---|---|---|---|---|
| `wgp_old` | none | 119.3 s | 79 s | 4:53 | 4.8 ms | |
| `wgp_df` | 1. DimensionFilter | 113.4 s | 64 s | **4:16** | 4.4 ms | yes: fill lines a subset of `wgp_old`'s; no structure lost (SQ-WGP-03) |
| `wgp_tc` | 3. shared terrain cache | 116.4 s | 78 s | 4:50 | 4.5 ms | yes (SQ-WGP-04) |
| `wgp_g4` | 4. `sampleGrid` 4 | **92.6 s** | 72 s | 4:33 | 4.3 ms | no (as designed) |
| `wgp_cl` | 2. cliffs override | 118.0 s | 90 s | stalled (below) | 6.4 ms | no |
| `wgp_new` | 1-4 | 85.8 s | 51 s | 3:50 | 4.5 ms | |

- The DimensionFilter gives the most pregen time (37 s); `sampleGrid` 4 gives most of the boot gain (27 s of `Done`,
  the EarthFill pre-spawn work). The terrain cache alone is within noise for pregen (it saves re-reads that grid 4
  already makes cheap).
- Cliffs alone is NOT measured: its world stalled (below) and ran with a high idle MSPT (6.4 ms against 4.3-4.9 in the
  rest), so the machine was likely busy (a parallel session's build). Indirect evidence that it helps: the others add
  up to about 56 s to 500 chunks, `wgp_new` took 51 s; Tectonic's `ImprovedNoise#p` was the top Worker-Main frame in
  `wgp_old` (14%) and is gone from the top in `wgp_new`. Rerun `wgp_cl` (SQ-WGP-06) for a number.
- Per-stage means from `minecraft.ChunkGeneration` are wall times on contended threads: `wgp_new` and `wgp_new_eo`
  (same pregen time) read noise 96 vs 223 ms. Use pregen wall time and Worker-Main shares, not stage means.
- Pack events (PF-17, SQ-PF-04): 3:50 on, 3:48 off. With the eval's 5:26 / 5:12 the pair says no measurable cost.
- Structures: census `wgp_old` 2858 starts, `wgp_new` 2855; 6 structures differ by 1-5 (options 2 and 4 move terrain).
  The census shows 5 / 10 false negatives in both worlds, all Terralith underground (`old_refinery`,
  `mining_outpost`, reason biome): a prediction gap that predates these options (TODO `worldgen/locate`).
- The DimensionFilter skips 68 of 466 structures in the Overworld (Nether-only, End-only and never-placeable ones such
  as Beautify's botanist houses, 66 slots and 0 starts in the filter-off census), 421 in the Nether, 415 in the End,
  328-429 in the pack's own dimensions.

**Other fixes, same run:**

- Armor Trims cache (10.3): 288 calls of `getAllTrimmable` / `getAllItemsOfType` take 0-2 ms in total (uncached about
  0.2 s each); lists match a registry scan (226 items), rebuilt after `/reload` (SQ-ATC-01 to -04 PASS). The join-time
  gain itself needs a client (CQ-ATC-01).
- First-tick water (10.6): 593 -> 72 items at spawn; what is left is mostly gravel from falling blocks (245 falling
  blocks remain, as expected), 14 moss carpet, glow berries. Outside the window a washed torch drops as in vanilla;
  inside it, no drop; `windowTicks = 0` drops again (SQ-FTW-01, -02, -04, -05, -06 PASS).
- Open cave check, rewritten from CQ-FTW-01:
  - [ ] **FTW-01:** ([w_world.qb](../tools/scratch_query/batches/r1231/w_world.qb)) New lush caves: aquifer water washes no plants off the cave floor. Expected: no seed, azalea, glow berry, small dripleaf or spore blossom item in any of three caves; at most 4 moss carpets each.
- Horse walks (10.4): the new handlers threw `TypeError: Cannot call property players` every interval in every world
  (`level.players` is a KubeJS bean property, not a method), so mount effects and the dragon horse armor repair never
  ran. Fixed to `level.getPlayers()` in both scripts; no error after the fix (SQ-HT-01). SQ-HT-02 and -03 need a player.

**Problems found:**

1. **Chunk saved corrupt (third party, rare).** In `wgp_cl` the IO worker hit a `ConcurrentModificationException` in
   `CompoundTag.write` while storing chunk [254, 261]: another thread changed the chunk's NBT while it was being
   written. The chunk file was then unreadable (`Failed to read chunk`) and Chunky waited on it forever (stalled at
   513 of 2601). Once in 7 worlds, never in the user's logs; no pack code hooks chunk saving. Suspects: DH's server-side
   LOD builder, mods that write into the chunk tag on save. Trace in `perf/wgp/wgp_cl_stalled/latest.log.gz`. TODO `perf #23`.
2. The parallel session's Creative Common installed 17:47 crashes at mod loading: `ImmersivePostsValidItemMixin` uses
   `@Redirect(method = "*")` with a static handler, which also matches instance methods of `PostBaseBlock`. Reported to
   that work (TODO `perf #21`); it blocked the `wgp_cl` rerun.

## 11. Load-time study: pack load, world open, server start (2026-10-27)

Section 10 measured load times; this section says what fills them. Sources: the user's real launch of 2026-10-27
00:31 (`logs/latest.log`, world `Workspace`, before CTM was removed), the eval recordings `eval-client.jfr` and
`eval1-startup.jfr` (parsed in `perf/parsed/`). Seconds are the wall span of a method's samples in the recording
(first to last sample). The method was checked against Armor Trims: 58.7 s, the same as 10.2 #1. Shares are of the
named threads in the window. Nothing was changed; status: INVESTIGATED.

### 11.1 Where a single player join goes (user's run, Play clicked to "joined" = 255 s)

| Phase | Wall | What fills it |
|---|---|---|
| Registry snapshot from the world | 12 s | `GameData#injectSnapshot` -> `ForgeRegistry#bake` -> `BlockCallbacks#onBake`: the state-id map of 770,959 states rebuilt (10.5 s in the eval) |
| Generated packs | 23 s | Every Compat server data 12.75 s (+1.8 s the second time), Immersive Weathering 1.5 s; the Vinery / Miner's / Farmer's Structures / Rustic donor reads 3 s |
| `biome_overrides.js` | 12 s | `BiomeLayoutTuner#run` re-solves the biome layout (10 s in the eval, 11 s on a dedicated boot) |
| Worldgen registries | 10 s | datapack worldgen load (`RegistryLoader`) |
| Reload listeners | 28 s | TagManager 17.3 s, RecipeManager 21.5 s (KubeJS recipe events 12.2 s), LootTables 8.4 s, advancements 7.0 s for 0 kept (run in parallel; 20.2 s blocking) |
| After the reload | 23 s | unattributed in the log; vanilla `BlockStateBase#initCache` for all states after tags load is 22% of the eval's datapack window (9.8% of a dedicated boot) |
| Level creation | 32 s | silent in the log; in the eval this window is 67% stronghold ring placement (11.3) |
| Spawn region and server start | 87 s | 44 s silent between the FTB Quests load and the next line: the point where `ServerStartedEvent` runs, which is where WorldEdit's init sits (11.2; 15 s in the eval) |

### 11.2 Findings, by seconds saved per start

1. **WorldEdit platform init: 13 s per server boot, 15 s per single player world open.** On `ServerStartedEvent`,
   WorldEdit 7.2.12's `Capability.WORLD_EDITING` init walks `getAllStates` of every block type to register internal
   ids (`BlockState#generateStateMap` / `populate`): 63% of the server thread in the eval's start window. It scales
   with the state count. Options: A, leave WorldEdit out of the player and server jar sets and keep it in the dev
   instance (`mod_sides.md` lists it `both`); B, a Creative Common mixin that defers the registration to first use.
   B BUILT 2026-10-27 (TODO server #17). How the init works: `Capability$4.ready` loops `BlockType.REGISTRY`,
   calls `getAllStates()` (which runs `BlockState.generateStateMap`: a cartesian product of property values, a
   `TreeMap` and an `ImmutableMap` key and a `populate` neighbor table per state), then for each state
   `ForgeBlockRegistry.getInternalBlockStateId`, which maps it back to the vanilla state through
   `ForgeTransmogrifier` and returns `Block.getId`. The stored id is only vanilla's `BLOCK_STATE_REGISTRY` id, so
   the table can be filled on demand. Both `ForgeAdapter.adapt` directions already fall back to
   `ForgeTransmogrifier` when an id is missing. The fix: `WorldEditSkipStateIdInitMixin` cancels `ready`;
   `WorldEditBlockStateIdAccessMixin` gives `getBlockStateId` a lazy `Block.getId(transmogToMinecraft(state))` and
   records it in a `ConcurrentHashMap` read by `getBlockStateById` and emptied by `clear()`. WorldEdit state objects
   are then only built for block types an edit touches. Open: `ForgeWorldNativeAccess` also reads
   `BlockStateIdAccess`; investigate whether it needs the same path. Tests: scratch queue SQ-WE-01 to -04.
2. **Stronghold ring placement: 12 s (dedicated) and 15 s (client) on worker threads, every server start.** 1.19.2
   recomputes the 128 ring positions on each start (`ChunkGenerator#generateRingPositions`, a `findBiomeHorizontal`
   per stronghold through Blueprint's `ModdedBiomeSource` and the Tectonic climate noise). It blocks the first chunk
   that needs structure starts, so a new world's "Preparing level" waits on it (29% of that gap in 10.1). Fix: a
   Creative Common cache of the positions in the world's data, keyed by seed, the stronghold structure set and a biome
   source fingerprint. Exact. BUILT 2026-10-27 (TODO server #18): `ChunkGeneratorRingCacheMixin` on
   `generateRingPositions` (`m_223148_`); HEAD returns a completed future when `RingPositionCache` has the key,
   RETURN chains a store onto vanilla's future on a miss. File: `<world>/data/creativeengineering_ring_positions.json`
   (SHA-256 key -> set id + chunk x,z pairs, last 32 keys, written via a temp file). Key: seed (0 when flat), set id,
   distance / spread / count, preferred biome ids, biome source class, its codec encoding (Blueprint's codec writes
   only the wrapped vanilla source) and possible biomes, mod list with versions, selected data packs, and a probe of
   biome + raw climate point at 64 angles on every ring radius (covers Blueprint's slices and Tectonic's noise). The
   key costs tens of ms (the multi-noise encoding is the largest part). A changed input is a new key and a normal
   compute. No server (`ServerLifecycleHooks`) or a key error: vanilla path. Each lookup logs one `[rings]` line in
   `creativeengineering/worldgen`. Tests: scratch queue SQ-RING-01 to -03.
3. **`BiomeLayoutTuner` solve: 10-11 s on the first datapack load of every JVM** (server boot, each single player
   launch). The result is cached in memory only (`cacheKey`), and its inputs (config, baselines, climate samples)
   rarely change. Fix: keep the result files on disk under the same fingerprint and read them back when it
   matches. Exact. BUILT 2026-10-27 (TODO server #19): `kubejs/generation_scripts/worldgen/biome_layout_cache.json.gz`
   holds the last clean solve (format, key, the dimension files, the messages); `run()` checks memory, then the
   file, then solves. Key: the existing fingerprint (solver settings, config, baselines, samples) plus a SHA-256 of
   the solver's own class files (`BiomeLayoutTuner`, `$Quant`, `$DimResult`), so a changed solver re-solves. The hash
   is of the reobf'd classes in the jar, which differ from `build/classes`: a cache seeded headless must use the
   jar's classes. A run with errors is not written; a missing, corrupt or other-key file is a solve. The file ships
   (`build_deploy.py` runtime row), so players skip the solve too while the inputs and jar match; else they solve
   once and the file is rewritten in their instance. Headless (`tools/test_worldgen_tools.sh` #11, 14 checks): disk
   hit equals the solve, config untouched, wrong key / corrupt / edited sample re-solve. Seeded with the installed
   jar's classes: solve 9.3 s, disk hit 0.68 s in a cold JVM (the input hash included). Tests: scratch queue
   SQ-BLC-01 to -03.
4. **Item merge swaps: about 4 s + up to 5 s of the 12 s recipe event, every datapack load and `/reload`.**
   `global.itemMergeSwaps` runs twice (pack, then Creative Delight). Each run does 15 pairs x 2 sides, and each one is a
   KubeJS filtered scan of all data recipes plus a Rhino walk of every added recipe (`NCH._replaceInAdded`). The
   Creative Delight run repeats the data-recipe scan the pack run already swapped. Fix: the second run walks only the added
   recipes; both walk the added recipes once with an id lookup instead of 30 filtered scans. Exact. The 5 s
   estimate is a log gap that also holds Creative Delight's other late scripts. BUILT 2026-10-27 (TODO server #20):
   the merges are split into a `pack` group (rocky dirt, the 92 removed-wood pairs) and a `creativedelight` group (the
   14 food pairs), each swapped by one run only; `NCH.replaceItems` does one filtered pass over the data recipes and
   one prefiltered walk of the added ones per run (item_merges.md 1.1). The pair count had grown to 107 since the
   measurement, so the old cost was higher than above. Tests: scratch queue SQ-IMS-01 to -04.
5. **Block state count (770,959) multiplies the rest.** It drives the snapshot bake (10.5 s), `initCache` after
   every tag load (boot, join, `/reload`), WorldEdit (finding 1) and FerriteCore's maps. Largest holders (state dump of
   2026-10-04): Immersive Posts 75k (15 materials, each a truss at 3,072 and a post at 1,920; cut to 6 materials,
   30k, on 2026-10-27, see 11.3), Every Compat 50k, Create Deco 43k, Immersive
   Weathering 41k (3 sandy walls at 7,128 each), Quark 33k, Create 31k, Redeco 28k; single blocks: Pretty Pipes and
   PP Fluids pipes 8,192 each, ComputerCraft cable 6,400. Each 10% of states cut is roughly 1 s off the snapshot bake.
6. **Every Compat: 12.75 s of server data on the first load,** 1.8 s on the second, 1.45 s of client assets, 50k
   states; 113 wood types x 8 mod modules all on in `everycomp-wood_types.toml`; 44 "recipe template returned null"
   errors (Botania, Myrtrees, Upgrade Aquatic woods). Option: turn off the entries or wood types the pack does not
   want (content decision; cuts states too).
7. **Client startup reload: 109 s** (user's run with CTM still in; `Resource reload finished after 109402 ms`).
   ModelManager 88.9 s (33.3 s preparing, 55.6 s applying; CTM was about 20 s of the applying part, removed in
   10.5). Other preparers over 5 s: Forge client mod loader 25.7 s, particles 8.6 s, paintings 8.3 s, mob effect
   sprites 7.9 s, JEI sprites 7.1 s, Upgrade Aquatic glow squid sprites 7.3 s, Dimensional Paintings 5.7 s (these
   run in parallel). In the JFR: Forge resource listing (`PathPackResources#getResources`) 11.4%, mixin transforms
   4.4%, access transformer lookups 3.7% of startup samples.
8. **ATLauncher debug log config is still in the instance's Java arguments**
   (`-Dlog4j.configurationFile=.../client-1.19-debug.xml`): about 5 s per launch (10.2 #8), a 162 MB `debug.log`
   and 44 MB of dumped classes per launch in `/tmp/classDump*` (4 folders there now). Fix: remove that argument in
   ATLauncher's instance settings (user setting, not shipped).
   Decision 2026-10-27: the debug log config stays active; no change. **Reversed 2026-11-07: argument removed from
   `instance.json` (section 18).**
9. **ModernFix is not in the pack.** It has a Forge 1.19.2 build (LGPL-3.0) aimed at exactly these costs: lazy
   model loading (ModelManager and client heap, 10.2 #3), fewer block-state cache rebuilds, skipping the duplicate
   datapack load at world open (the generated packs and tag events above run twice), faster registry and resource
   handling. Untested here: needs a version pick, a compat pass (model loaders, FramedBlocks, Rubidium) and an
   A/B on the client startup and join.

### 11.3 Immersive Posts materials cut (built 2026-10-27, TODO `perf #21`)

Immersive Posts 4.3.0 registers a post (waterlogged 2 x facing 4 x flipstate 3 x type 5 x four arms 16 = 1,920
states) and a horizontal truss (waterlogged 2 x facing 4 x type 6 x four panels 16 x two connector points 4 = 3,072)
for each of its 15 materials: 74,880 states. Every property is read by the blockstate models, so none can be dropped
without rewriting the mod's models; the material count was the lever. The mod has no config for it (its only option
is `maxTrussLength`).

Kept: wood, aluminium, steel, iron, copper, nickel (29,952 states). Dropped: nether brick, gold, lead, silver,
constantan, electrum, uranium, concrete, leaded concrete (44,928 states, about 5.8% of the pack's 770,959).

Creative Common 1.1.03:
- `ImmersivePostsRegistrationMixin` redirects `EnumPostMaterial.values()` in the static-init lambdas of
  `IPOContent$Blocks$Posts` and `$HorizontalTruss` to the kept list, so the dropped blocks are never registered.
  `Posts.get` / `HorizontalTruss.get` already return null for a material missing from their map.
- `ImmersivePostsValidItemMixin` redirects `IPostMaterial.isValidItem` in `PostBaseBlock` and `PostBlock`: a dropped
  material's fence is not a post material. Without it, using that fence on a post base calls
  `getPostState(material)`, gets a null block and throws.
- The kept list is `compat/ImmersivePostsMaterials.KEPT`, in code: the mod registers in its own class init, before
  any config is read.

Block ids, items, recipes: posts have no items of their own (a post base is extended by using a fence on it), and
no pack script names a post or truss id. Loot tables and blockstate files of the dropped blocks stay in the jar and
are ignored. Existing worlds: placed posts of a dropped material are missing registry entries and load as air.
Tests: scratch queue SQ-IPO-01 to -03.

Fixed 2026-10-27 night (section 12.2): the valid-item mixin's handler was static on an instance method (crash at
load), and the mod's own tag files listing the dropped blocks made `minecraft:mineable/pickaxe`, `needs_stone_tool`,
`needs_iron_tool` and IE's `mineable/drill` fail to load; `TagLoaderImmersivePostsMixin` removes those entries.

Not measured yet: the `Workspace` world's 32 s and 44 s silent stretches are attributed above by phase only. A
client JFR of the next real launch would confirm them (`tools/perf/eval/eval_client.py` flags).

Worldgen and runtime: section 10 (options 1-4 of 10.7 built, Distant Horizons decision open in TODO
`pack/server #11`).

### 11.4 Every Compat block cut (built 2026-12-11, TODO `performance-and-server #42`, decision DF11) and D&D rose wood (`#44`)

**Also cut since 1.4.0** (2026-12-29, `wood-recipes #11`, built, not run): 80 Lightman's Currency ids for Quark's woods
(ancient, azalea, bamboo, blossom; `LightmansWoodCutMixin`) and 4 Every Compat driftwood ids; placed ones become oak and
keep their contents.

The owner marked 613 Every Compat blocks cut in [block_state_cut_list.csv](block_state_cut_list.csv) (marks
2026-12-09, [block_state_cut_list.md](block_state_cut_list.md) "Owner marks"). These are all the furniture and decor of
river (Upgrade Aquatic), cactus and cactus extra (Domum Ornamentum), bamboo (Quark), rubber, spirit and rose (Create:
Dreams & Desires), rubberwood (MyrTrees), and dreamwood and livingwood (Botania). That is 15,036 counted states,
about 30,000 real.

Every Compat 2.5.36 has no switch for it: its wood and entry config is read for tabs, tags, recipes and assets, never
at registration. Creative Common:
- `EveryCompatCutMixin` (on `CompatModule.isEntryAlreadyRegistered`, HEAD) answers "already registered" for a cut id.
  Every entry set (`SimpleEntrySet`, `ItemOnlyEntrySet`, `QuarkSimpleEntrySet`) asks this before it builds a block,
  so a cut block gets no block, no item, no place in its set's block entity type and no generated assets, tags or
  recipes. Sets built on another set skip on their own: Quark trapped chests check the chest set, and Handcrafted
  counter and cupboard items check `counter_1` / `cupboard_1`. The mixin needs `everycomp` in its tested range
  (`CommonMixinPlugin`). Compiling it needs the Every Compat jar in `development/creativeCommon/libs/`.
- `compat/BlockCuts` reads the ids from `creativecommon/block_cuts.csv` in the jar. The list is in the jar because
  Every Compat registers before any config is read. The boot log has one line:
  `[block cuts] 613 Every Compat blocks listed as cut`.
- Save swaps: `data/creativecommon/swaps/block_cuts.json` (`replaces`) moves every cut id to the same Every Compat
  block in a kept wood (decision DF42). The block kind and its block entity type carry over, so a placed chest or
  drawer keeps its contents. Every Compat's Quark chests, Storage Drawers and Handcrafted sets have block entity types
  of their own, so a vanilla or base-mod target would leave the saved block entity on the wrong block.
- Handcrafted item-only ids (2026-12-11, decision DF47): Every Compat's counter, cupboard, drawer and shelf items of a
  wood register only while its base block (`counter_1`, `cupboard_1`, `shelf_1`) does, so they vanish with the cut;
  the board item has no condition and still registers. The same swap file moves the 35 `everycomp:hc/<wood>_board`,
  `_counter`, `_cupboard`, `_drawer` and `_shelf` ids of dreamwood, livingwood, rubber, spirit, rubberwood, bamboo
  and river to the same item in DF42's kept wood (checked against the item dump; never cut ids, so the board swaps
  stay inert while boards register). Rose's five are in the D&D list below. Survivor rules of the merged woods
  versus the cut: DF46.
- Both files come from `tools/gen_block_cuts.py`, which reads the owner marks. The `block_cuts` check in check_all
  fails when they are out of date, or when a survivor is not usable (2026-12-11, `performance-and-server #45`): a cut
  id itself (either list), not registered on the current jars (the item dump; a Handcrafted numbered block counts when
  its wood has a Handcrafted item; `--blocks <state range dump>` adds a block list), or hanging on a cut set (a Quark
  trapped chest on its chest, a Handcrafted counter, cupboard, drawer or shelf item on its `_1` block, anything of a
  wood whose planks `MOD_CUTS` cuts). Candidates that fail are skipped in the DF42 order. Some rows the cut list keeps
  are not registered at all (`everycomp:af/vinery/cherry_drawer`, `everycomp:fd/vinery/cherry_cabinet`), so the rose
  drawer goes to the Quark azalea drawer and the rose and rubberwood cabinets to the Quark azalea cabinet.
  Rerun the tool after a mark changes.
- Ids a save holds as Forge dummies: once a world loads with an id gone and no swap for it, Forge 1.19.2 keeps a
  one-state dummy block under the id and lists it as `dummied` in the save; every later load re-creates the dummy
  before `MissingMappingsEvent`, so no swap fires. The Domum Ornamentum cactus ids (116; the current jars register
  none of them, cut or not) were dummies in `Workspace` this way. `GameDataDummySwapMixin` (on
  `GameData.injectSnapshot`, HEAD) takes every dummied id a swap list moves, and whose survivor is registered, off the
  save's dummied list, so it is missing as usual and `SwapRemapper` remaps it. Boot log:
  `[swaps] N dummied id(s) in the save handed back to the swap lists`. Ids listed as removed keep the dummy.

`Workspace` census (`tools/block_census.py`, all statuses, 2026-12-10/11): 9 cut ids placed, 71 blocks in 4 overworld
chunks:

| Placed id | Count | Chunk | Survivor |
|---|---|---|---|
| `everycomp:af/create_dd/rose_drawer` | 1 | 14 5 | `everycomp:af/quark/azalea_drawer` |
| `everycomp:fd/botania/dreamwood_cabinet` | 1 | 14 5 | `everycomp:fd/quark/ancient_cabinet` |
| `everycomp:q/create_dd/rose_chest` | 1 | 14 5 | `everycomp:q/vinery/cherry_chest` |
| `everycomp:q/botania/dreamwood_ladder` | 7 | 4 7 | `everycomp:q/vinery/cherry_ladder` |
| `everycomp:q/botania/livingwood_ladder` | 9 | 4 7 | `everycomp:q/vinery/cherry_ladder` |
| `everycomp:q/domum_ornamentum/cactus_extra_ladder` | 7 | 4 7 | `everycomp:q/vinery/cherry_ladder` |
| `everycomp:q/domum_ornamentum/cactus_ladder` | 43 | 4 7 | `everycomp:q/vinery/cherry_ladder` |
| `everycomp:q/domum_ornamentum/cactus_chest` | 1 | 3 -2 | `everycomp:q/vinery/cherry_chest` |
| `everycomp:sd/quark/bamboo_full_drawers_1` | 1 | 13 2 | `everycomp:sd/quark/azalea_full_drawers_1` |

Catalogs cleaned: the 368 `item_dict.js` entries for cut ids (no script used their keys), and the three cut
picture-frame lines in `kubejs/data/creativeengineering/kubejs/engineering/fabric.js`. Left to regenerate from the next
dump (not hand-edited): the physics family tags (`required: false` entries, `item_physics_audit.py`), the WTHIT
silk-touch list (`gen_silk_touch_blocks.py`) and `jei_world/stripping/generated.json`. The JEI world tab skips ids that
are not registered.

Create: Dreams & Desires rose wood (built 2026-12-11, TODO `performance-and-server #44`, decision DF45): its own 13
blocks (541 real states: planks 1, slab 6, stairs 80, four logs and woods 12, fence 32, fence gate 64, pressure plate
2, button 24, trapdoor 64, sliding door 256), the Steam 'n' Rails rose tracks built on it (standard, wide and narrow, 76
states each, 228) and their 3 incomplete items, and the ids other mods build from the rose wood type: Supplementaries
hanging sign and sign post, Supplementaries Squared item shelf, Immersive Weathering bark, and the 5 Handcrafted items of
Every Compat whose blocks #42 already cut. That is 769 states, plus the hanging sign and shelf blocks. D&D has no
switch; Creative Common:
- `DesiresWoodCutMixin` (on `WoodEntry.create`, HEAD) answers a cut wood with the mod's own `WoodTypes.NA` entry, which
  registers nothing and leaves every field null. The wood is cut when `create_dd:<wood>_planks` is in the list.
- `DesiresWoodTypeCutMixin` guards the two runtime readers of those fields: the sliding door block entity type's valid
  blocks (class init; a null supplier would throw when the type is built) and `regStrippables(entry)` at common setup
  (`entry.log.get()`). Not guarded because they never run in a game: `CuttingRecipeGen` (data generation only) and the
  folding door partial model, which only names a model file in the jar.
- `RailwaysDesiresTrackCutMixin` takes the cut wood out of Steam 'n' Rails' D&D track list
  (`DreamsAndDesiresTrackCompat.register`). Without it Railways registers the rose tracks anyway: its
  `shouldRegisterMissing` is true while D&D is loaded, with a missing slab as the sleeper.
- With the rose planks gone, Moonlight finds no rose wood type, so the Every Compat, Supplementaries, Supplementaries
  Squared and Immersive Weathering rose ids vanish without a mixin of their own.
- `TagLoaderBlockCutsMixin` removes the listed ids from every loaded tag file before the tags are built. D&D names its
  rose wood in about fifty vanilla, Forge and Create tags, and Railways its tracks in `create:tracks`,
  `create:girdable_tracks`, `minecraft:mineable/pickaxe` and two relocation tags. A required entry that names an
  unregistered id would drop the whole tag (the 11.3 crash cause).
- `JsonReloadBlockCutsMixin` (on `SimpleJsonResourceReloadListener.prepare`, RETURN) leaves out every recipe that names a
  listed id and the block loot table of every listed block, before vanilla or KubeJS parse them: 18 recipes (15 D&D, 3
  Railways track assemblies) and 16 block loot tables in the current jars. Without it they would fail to parse, or,
  once the swap aliases are in, turn into copies of the oak recipes.
- The list is `creativecommon/mod_block_cuts.csv` in the jar (28 ids), the swaps
  `data/creativecommon/swaps/mod_block_cuts.json`. Both come from the `MOD_CUTS` table in `tools/gen_block_cuts.py`,
  which also checks every survivor against the item dumps (check_all `block_cuts`). The mixins are gated on
  `create_dd` `[1.2c.Beta Mid-Dev,1.3)` and `railways` `[1.6.6+forge-mc1.19.2,1.7)`. Compiling needs the Steam 'n' Rails
  jar in `development/creativeCommon/libs/`.
- Survivors (DF45): the oak twins the pack already merged rose into (`removed_woods.js`, recipes_wood.md 2.6): D&D
  blocks to vanilla oak (the sliding door to `minecraft:oak_door`), tracks to Railways' oak tracks, the sign and hanging
  sign to Supplementaries oak and the bark to oak bark. The Every Compat items follow DF42 (Vinery cherry, the drawer to
  Quark azalea), and the shelf goes to Supplementaries Squared's Vinery cherry shelf, the same block kind.
- `Workspace` census (`block_census.py`, all three dimensions, all statuses): none of the 18 rose block ids is placed.
- Catalogs: the 28 ids' `item_dict.js` keys and the `removedWoods.rose` group are gone. The rose tracks left
  `global.removedWoodTracks`. The other groups also lost 162 pairs whose keys #42 had removed: undefined keys made
  `NCH.remove` refuse the whole purge in `server_scripts/wood/removed_woods.js`.

Tests:
- [x] **PF-41 Cut list and swaps headless:** `python3 tools/gen_block_cuts.py --check` (check_all `block_cuts`): 613
  ids, 351 survivors, outputs current (376 survivors since the 35 Handcrafted item swaps, 2026-12-11). Every survivor is in the kept rows of the cut list and in the 2026-12 dumps.
  Creative Common builds (2026-12-11).
- [ ] **PF-42 Boot clean:** server boot with the new Creative Common -> the log has `[block cuts] 613 Every Compat
  blocks listed as cut`. No mixin apply error for `EveryCompatCutMixin`, no `[creativecommon]` skip warning for
  `everycomp`, and no tag or recipe load error naming an `everycomp:` id. `/give @p everycomp:q/create_dd/rose_chest`
  fails with an unknown item, while `/give @p everycomp:q/vinery/cherry_chest` and
  `/give @p everycomp:hc/vinery/cherry_counter` work.
- [x] **PF-43 State count:** turn on `[debug.block_state_sync] enabled=true` (creativedevtools-common.toml) and boot
  once with the old Creative Common and once with the new one -> sum the state column of
  `logs/cdev_block_state_ranges_server.txt` for both. The new file has 613 fewer `everycomp:` blocks and about 30,000
  fewer states (record the exact drop here).
  **PASS 2026-12-23** (r1222fx, [run doc](testing/scratch_run_2026-12-22.md) 8; old = the deployed 1.3.0 set, new =
  the pack of that day):

  | Count | Old (1.3.0) | New | Drop |
  |---|---|---|---|
  | All blocks | 15,363 | 15,115 | 248 (515 ids gone, 267 new) |
  | All states | 775,846 | 763,791 | 12,055 net |
  | `everycomp:` blocks | 929 | 432 | 497 |
  | `everycomp:` states | | | 27,490 |
  | D&D rose blocks (`#44`) | 16 | 0 | 16 (769 states) |

  The Every Compat drop is the cut alone: every one of the 497 ids gone is on the cut list, none of the 613 is left, and
  no `everycomp:` id was added. The other 116 listed ids (Domum Ornamentum cactus) are in neither set (no Domum
  Ornamentum blocks), so the drop is 497 and not 613. The net total is smaller than 27,490 because other mods added blocks since 1.3.0.
- [ ] **PF-44 Save swap:** on a copy of `saves/Workspace` (never the original) with the new jar -> the log's
  `[swaps]` lines show the 9 placed ids remapped, a `dummied id(s) in the save handed back` line (the Domum
  Ornamentum cactus ids, dummies in `Workspace`) and no `survivor is not registered`. After a save,
  `block_census.py <copy> <the 9 ids>` finds 0 and the survivors are in chunks 14 5, 4 7, 3 -2 and 13 2 (the rose
  drawer as `everycomp:af/quark/azalea_drawer`, 2026-12-11). The cherry chests and the azalea drawers hold the same
  items as the rose and cactus chests, the rose drawer and the bamboo drawer did: use
  `/data get block` on the copy before (old jar) and after. Handcrafted items: with the old jar put
  `everycomp:hc/botania/dreamwood_counter`, `everycomp:hc/upgrade_aquatic/river_shelf` and
  `everycomp:hc/quark/bamboo_drawer` in a chest of the copy (`/item replace block`) -> after the new jar the chest
  holds `everycomp:hc/quark/ancient_counter`, `everycomp:hc/upgrade_aquatic/driftwood_shelf` and
  `everycomp:hc/quark/azalea_drawer`.
- [ ] **PF-45 Client look:** on a client of that copy -> the swapped chests, drawers, cabinet and ladders render with
  their textures (no purple-black), the chests open, and JEI lists no Every Compat item of the cut woods (search
  `rose_`, `dreamwood_`, `river_`), except the Handcrafted boards, which still register (DF47).
- [x] **PF-120 Rose cut list headless:** `python3 tools/gen_block_cuts.py --check` -> "other mods: 28 ids, 28
  survivors", every survivor in the item dumps. A javac harness on the built classes: `BlockCuts` cuts D&D Rose and the
  rose tracks and keeps Smoked, Rubber and Spirit, and the `create_dd:rose_logs` tag is not listed. Creative Common
  builds (2026-12-11).
- [ ] **PF-121 Rose boot clean:** server boot with the new Creative Common -> the log has `[block cuts] 28 block and item
  ids of cut woods of other mods listed`, `[block cuts] Create: Dreams & Desires Rose wood left out`, `[block cuts] 18
  recipes of cut woods left out` and `[block cuts] 16 block loot tables of cut woods left out`. No mixin apply error for
  the three D&D and Railways mixins, no `[creativecommon]` skip warning for `create_dd` or `railways`, no `Couldn't load
  tag` and no recipe or loot parse error naming `create_dd:` or `railways:`. Railways logs `Registering tracks for
  Dreams and Desires` once. `[removedWoods] 3 woods merged into oak`, no `[itemMerges] ... already merged` line, and
  the `removed_woods.js` recipe purge raises no `remove refused`. `/reload` repeats the two "left out" lines and no
  error.
- [ ] **PF-122 Rose ids gone:** `/give @p create_dd:rose_planks`, `create_dd:rose_door`,
  `railways:track_create_dd_rose` and `supplementaries:create_dd/hanging_sign_rose` fail with an unknown item.
  `/give @p create_dd:smoked_door` and `railways:track_create_dd_smoked` work. A smoked sliding door placed and opened
  slides (its block entity loads), a stripped smoked log comes from axing a smoked log, and an oak or smoked plank still
  mines faster with an axe (`minecraft:mineable/axe` intact). JEI search `rose` shows no rose wood, track, sign, shelf or
  bark.
- [ ] **PF-123 Rose swap:** on a copy of `saves/Workspace` (never the original) with the old jar, fill a chest with
  `/item replace block <chest> container.N with ...` (not through the inventory: the pack's merge turns rose items in
  a player's inventory into oak): a rose plank, rose sliding door, rose track and rose hanging sign. Then load the copy
  with the new jar -> the chest holds
  oak planks, an oak door, an oak track and a Supplementaries oak hanging sign, and the log's `[swaps]` lines name no
  `survivor is not registered`. Add `everycomp:hc/create_dd/rose_counter` and `everycomp:hc/create_dd/spirit_shelf`
  (the latter from the 2026-12-11 Handcrafted swaps): they come back as `everycomp:hc/vinery/cherry_counter` and
  `everycomp:hc/architects_palette/twisted_shelf`.
- [ ] **PF-124 Rose state count:** with `[debug.block_state_sync] enabled=true`, sum `logs/cdev_block_state_ranges_server.txt`
  for the old and new Creative Common (PF-43's two boots can serve) -> no `create_dd:*rose*` or
  `railways:track_create_dd_rose*` row; record the drop here (expected about 770 more states than the Every Compat cut
  alone).

## 12. Overall measurement, 2026-10-27 night (all changes together)

Owner request: one overall before/after, no per-fix worlds. Same seed (-8188900049893920259), square, machine and
`-Xmx6G` / client arguments as 10.1. Jars: `mods/` at 18:29 for the first boot (Creative Common with the fixes below,
Creative Delight 17:20), then the 18:44 Creative Common and 18:43 Creative Delight (same tree plus a parallel session's
changes) for boots 2-5 and the client. Includes everything in 10.3-10.8 and 11.2-11.3: ModernFix 5.18.1, Distant
Horizons `numberOfThreads = 1` / request distances 256, CTM removed, WorldEdit lazy ids, stored ring positions, biome
tuner disk cache, item merge split, Immersive Posts cut. Kit: `tools/perf/eval/overall_run.sh` (boot, idle, pregen,
`/reload`, leaves the server up), `overall_reboot.sh`, `client_drive.sh` (drives `eval_client.py`'s client: title
screen, Play, sp_drive phases, JFR dump). Results in `perf/overall/ov1/` (untracked); reports `perf/reports/ov1-idle`,
`ov1-pregen`.

### 12.1 Numbers

| Measure | Eval 10.1 (morning) | `wgp_new` (10.9) | Now |
|---|---|---|---|
| `Done (...)`, new world | 118.7 s | 85.8 s | **78.9 s** |
| Launch to `Done` (wall), new world | 224 s | 190 s | **133 s** |
| Restart of the same world: `Done` / wall | | | 5.3-6.3 s / 59-60 s (69 s with a biome tuner solve) |
| Idle MSPT, Done + 4 min | 5.5 ms (p95 41 ms, 8 ticks over 50 ms) | 4.5 ms | 5.7 ms (boot 1, builds running); 6.0 ms steady on boot 2 (p95 6.5 ms, 0 over 50 ms) |
| Idle allocation | 92 MB/s (DH 72) | | 10 MB/s (DH 0.8) |
| Pregen, Chunky radius 400 (2601 chunks) | 5:26 | 3:50 | **2:46** |
| MSPT right after the pregen | | 11.2 ms | 9.1 ms |
| Item entities at spawn, Done + 2 min | 672 | 72 | 73 |
| `/reload` | 28 s | | **9-10 s** (three runs) |
| KubeJS recipe event ("Found" to "Added") | 12.2 s | 9.7 s | **2.7 s** |
| Block states | 770,959 | | 726,031 |
| Client launch to "Sound engine started" | 100 s | | **66 / 64 / 66 s** (three launches) |
| Startup resource reload | 109 s (user's run, with CTM) | | **28.5 / 27.7 / 29.6 s** |
| Launch to title screen usable | about 139 s | | about 76 s |
| Play clicked to "joined" | 95 s | | **30 / 29 / 27 s** |
| Play clicked to playable (JEI done) | about 190 s cold, 180 s | | **48 / 48 / 47 s** |
| JEI start | 89 s, 77 s | | **15.8 / 18.6 / 17.0 s** |
| Single player idle at spawn | median 26.5 ms, p95 48.5 ms, 73 ticks over 50 ms in 95 s | | median 13.3 ms, p95 24.3 ms, 9 over 50 ms in 114 s (one 4.3 s tick right after the join) |
| Single player exploring (6 teleports) | 11.8 TPS, median 23.9 ms, 129 over 50 ms, one 29 s tick | | **19.8 TPS**, median 17.4 ms, 62 over 50 ms, longest 1.7 s |
| Single player back at spawn | 20 TPS, median 12.0 ms, p95 14.3 ms | | 20 TPS, median 11.3 ms, p95 13.7 ms |
| Client heap after GC (10 GB) | 6.6-9.0 GB exploring | | at most 5.0 GB |
| Client FPS, uncapped, render distance 8 | averages 174-403 | | medians 292 (spawn), 298 (exploring), 317 (back); p5 66 / 122 / 205 |

Single player ticks are run 2's `creativecommon.ServerTick` events; FPS is run 3 (the logger was broken in runs
1-2, below).

Reading it:
- Everything a player waits on is 2-4x shorter: a client is playable about 2 minutes after launch (eval about 5.5).
- Pregen: Distant Horizons' LOD builders fell from 37.6% to 20.4% of sampled CPU (one thread), worldgen workers rose
  from 50.6% to 70.0%. That is most of 3:50 -> 2:46.
- Idle MSPT did not improve on a dedicated server. The idle JFR (`ov1-idle` against `eval1-idle`): pack code
  0.72 -> 0.32 ms/tick, ItemPhysic 0.21 -> 0.04 (first-tick water), but entity ticking and mob spawning (Alex's Mobs
  +0.32, ducks +0.21, Domestication Innovation +0.12, mob spawning 12.7% vs 2.8% of the thread) rose: boot 2 ran after
  about 20 minutes of spawning around spawn, the eval reading on a fresh world. The spikes are gone (p95 41 -> 6.5 ms).
  ModernFix shows 0.20 ms/tick, but that is vanilla structure-template reading under ModernFix's replacement reader.

### 12.2 Problems found and fixed in this run

1. **Immersive Posts mixin crashed at mod loading** (10.9 problem 2): `ImmersivePostsValidItemMixin` had a static
   `@Redirect` handler with `method = "*"`; both call sites are in the instance method `use` (`m_6227_`). Now
   `method = "m_6227_"`, handler not static.
2. **The Immersive Posts cut broke three vanilla tags.** The mod's own `minecraft:mineable/pickaxe`,
   `needs_stone_tool` and `needs_iron_tool` files list every post and truss; a required entry naming an unregistered
   block makes 1.19.2 drop the whole tag ("Couldn't load tag ... missing following references"), and IE's
   `mineable/drill` (which includes `#minecraft:mineable/pickaxe`) failed with it: pickaxes would have lost every
   block. Fix: `TagLoaderImmersivePostsMixin` on `TagLoader#load` (`m_144495_`) RETURN drops the dropped materials' ids
   (`ImmersivePostsMaterials.isDroppedBlock`, matched on `TagEntry.toString()`, which is not remapped) before the tags
   are built. Checked: no IPO tag error; the iron post and iron ore are in `mineable/pickaxe`; IE's drill tag loads.
3. **ModernFix pre-empted the ring cache.** Its `mixin.perf.cache_strongholds` hooks the same
   `generateRingPositions` HEAD and RETURN; at RETURN it calls `setReturnValue`, which returns at once, so the pack's
   store never ran (it saves its own `mfix_strongholds.dat`, keyed by nothing: stale after a biome change).
   `config/modernfix-mixins.properties` now sets `mixin.perf.cache_strongholds=false` (copy in `configs_edited`).
4. Kit fixes: `client_fps_log.js` used KubeJS 5's `java()` and then the class-filtered `java.lang.Runtime` (the 10.1
   FPS column did not come from it); now FPS only, heap from JFR. `client_drive.sh` resolves its results path
   (jcmd writes relative to the client's cwd); `eval_client.py` adds `dumponexit`. `merge_core_probe.js` expectations
   updated (107 merges, 4-bottle milk recipes, `creativedelight:` cake cutting id).

### 12.3 Open

- SQ-IMS-04: `vintagedelight:salt_block` is still an input of 3 Vintage fermenting recipes (ochre, pearlescent,
  verdant froglight) and `vintagedelight:salt_bucket` the output of `tactical_fishing:fishing_vintagedelight_salt_bucket`
  (the salt merge, SQ-SALT-01).
- ModernFix warns "outdated structure file, can cause worldgen lag" for 18 namespaces (Terralith, YUNG's, Subterrestrial,
  Domestication Innovation, Chef's Delight, ...): NBT templates of old data versions run through DataFixerUpper on
  every load. A one-time upgrade of those templates (a pack data overlay) would remove it; not measured.
- Idle MSPT on a populated world: mob counts, not the pack (12.1). A fair before/after needs the same world age.
- Resource packs were not measured here (the eval client ran them all, unsplit). Per-pack cost: [perf_rpack.md](perf_rpack.md)
  (built 2026-10-29, client run CQ-RP queued).

## 13. Follow-ups to the overall run (built 2026-10-27 late, Creative Common 1.1.03, installed 20:44)

From the ranking of the overall run (`ov1-idle`, `ov1-pregen`, and `ov1-client` made from `perf/overall/ov1/client.jfr`
with `--mods mods`). Scratch tests SQ-STC-01/02, SQ-GFB-01 to -04, SQ-HRU-01/02; client check CQ-STC-01. TODO
`server #24` to `#26`.

### 13.1 Season type cache (client chunk meshing)

`SeasonTypes.tagged` was 20% of the client's `Chunk Render Task Executor` (95% of the pack's share there) and showed on
the render thread: Serene Seasons' grass and foliage color handlers reach it through `SeasonColorUtilMixin` and
`SeasonBiomeConfigMixin` once per tinted block, and each call ran up to ten biome tag lookups. Now the result is cached
per biome holder (`TYPE_CACHE`, a `ConcurrentHashMap` keyed by registry references; direct holders are not cached).
`TagsUpdatedEvent` (server reload and the client's tag packet) swaps in a new map, so a lookup racing the reload lands
in the old one. `enabled()` is still read on every call. Same results; nothing changes for players but the cost.

### 13.2 Generated falling blocks wait for a real update

The entity census of the overall run found 193 `minecraft:falling_block` (69 sand, 66 gravel) of 339 entities around
spawn. Generation never makes them fall; they fall when the chunk first ticks, and in the outer ring of loaded chunks
block ticks run but entities do not, so the falling entity never lands and stays saved. Three triggers:
`LevelChunk.postProcessGeneration` re-running `updateShape` on marked positions (blocks above carvers and lakes),
generated water settling (10.6 window) and updating its neighbors, and ticks a feature scheduled during generation.

`worldgen/GeneratedFallingBlocks` (`[worldgen.systems] holdGeneratedFallingBlocks`, default on):
- `FallingBlockHoldMixin`: `FallingBlock.updateShape` (m_7417_) HEAD returns the state without scheduling the fall
  while post-processing runs (flag set by `LevelChunkFirstTickWaterMixin` HEAD to RETURN) or a settling fluid tick
  runs (`FirstTickWater.settlingTick`). Concrete powder's override calls super and is covered.
- `ProtoChunkTicksFallingMixin`: `ProtoChunkTicks.schedule` (m_183393_) drops ticks for a `FallingBlock` scheduled
  during generation.
- `FirstTickWater` now opens its window when either switch is on; drops are skipped only with `firstTickWater` on.

Any later update next to the block (digging under it, water outside the window, a piston) calls `updateShape` again and
it falls as in vanilla. Not covered: a mod's falling block that does not extend `FallingBlock`.

Measured 2026-10-27 late (ov2, same seed and square as ov1): 102 falling blocks (61 sand, 41 gravel, no red sand)
against 193. Half fixed; the trigger behind the remaining sand is open (scratch_queue.md run log).

### 13.3 Copycats `customOcclusion`: unkeyed holders

Copycats' `BlockStateBaseMixin.customOcclusion` runs at HEAD of `canOcclude` (light engine, DH LOD builder: almost every
block) and asks `getBlockHolder().is(create:copycat_base)` inside `catch (IllegalStateException)`. For a holder with no
registry key, vanilla `Holder.Reference.key()` builds `"Trying to access unbound value '" + block + "' from registry " +
registry` and throws (Forge 43.2.3 `Holder$Reference` line 143): 558 of Copycats' 936 pregen samples were that string
concat. `HolderReferenceUnboundMixin` makes `Holder.Reference.is(ResourceLocation)` (m_203373_) return false when the
key is null: Copycats' result is unchanged (it read the exception as false), other callers get false instead of a
throw. It logs the class of the first 20 unkeyed values once ("Holder with no registry key asked is(...)"), which
answers which blocks have no key; that cause is still unknown (not the Immersive Posts cut: Copycats showed the cost in
September).

ov2 run: the 20 logged classes are MoreWires connectors, Immersive Petroleum and IE multiblock / cloth / concrete
blocks, all logged on `main` during mod loading; Copycats is gone from the pregen profile (ov1 0.04%, 0.52 MB/s).

- 2026-10-28: planned from the scratchpad: measure the resource pack's cost to the client (TODO `pack/server #27`). No code changed.

## 14. Perf session: every scratch run recorded (built 2026-10-28)

Each bulk scratch-queue run is also a performance run: every server records, and each queue entry is a measured
segment. Benchmarks with fixed windows (boot, idle, pregen, reload) are the perf suite's G scenarios
([perf_suite.md](perf_suite.md), its own runner, bot players from `development/creativeDevtools/members/perfbot`); this section covers
queue runs driven through `scratch_server.sh` only. Servers the suite owns (`srv/perf_suite.owner`) are skipped.

| Part | Status |
|---|---|
| `scratch_server.sh setup` adds the recording to every scratch server (`ce-server.jfc`, no `maxage`, `maxsize=${JFR_MAX:-1g}`, exit dump to `perf/exit`; `CE_PERF=0` turns it off) | BUILT |
| `scratch_server.sh` boot / cmd / stop write a timeline line while a session is open; `cmd` and `stop` give up after 10 s when no JVM reads the fifo ("server not reading"); `stop` kills only its own fifo feeder (`srv/feeder.pid`) | BUILT; the timeout tested on a fifo with no reader |
| `eval_server.sh wait` prints `DEAD` (exit 3) when no java has its cwd in `srv/` | BUILT |
| `tools/perf/session/perf_session.sh start [NAME]`, `mark TEXT`, `status`, `stop`, `process`, `report [--baseline DIR] [--prune]` | BUILT; start / mark / status / stop tested with no server |
| `collect.sh` (background, every 5 s): per boot `boots/NN_level/meta.env` (start, level, type, seed, jar-list hash, JVM args), `proc.tsv` (CPU seconds, RSS, threads), `latest.log` every 30 s; at exit it moves `perf/exit/hotspot-pid-PID-*.jfr` in (or copies the left-over `jfr-repo` folder), with the console tail and crash reports | BUILT; first live use is the next bulk run |
| `session_report.py`: per boot `perf_report.py` HTML and `ticks.tsv` (ServerTick, ChunkWait, slow KubeJS); `summary.md` / `summary.json` with boots (launch to Done, `Done (`, KubeJS recipe event, RSS, how it ended), segments by mark (tick median / p95 / max / over 50 ms, busy %, CPU cores, chunk waits, slow KubeJS calls, change against a baseline session) and every tick over 50 ms with the commands sent in the 60 s before (`summary.json`, `worst_ticks.tsv`; `summary.md` shows the 50 longest; the cap of 25 was lifted 2026-10-28, owner: summaries never capped); malformed `proc.tsv` rows skipped | BUILT; first live run 2026-10-28 (session `q1028`, 8 boots: collector, exit-recording move, killed-boot `repo/` copy and segment stats all worked; run `report` between boots to keep the summary current) |

How to use it in a bulk run: `scratch_queue.md` (removed 2026-12-01), "Perf session". Output in
`perf/sessions/<name>/` (untracked). The collector never parses while a server is up (that would load the CPU it
measures); run `report` after the last server stops. Segments assume one scratch server at a time (the
one-JVM rule); a mark applies to whichever server is up.

Known limit: when a boot is followed at once by a reboot of the same `srv/`, the collector skips the final `latest.log`
copy (the new boot owns the file), so the earlier boot's Ended column reads "no clean stop in the log". Cosmetic: the
real end is in the rotated `srv/logs/*.log.gz`.

Tests (live, next bulk run):
- [x] **PS-01:** *(PASSED 2026-10-28, session q1028)* `perf_session.sh start`, run the queue, `stop`, `report --prune` -> one `boots/` folder per boot, each
  with a recording before `report` and a `report.html` after; `summary.md` lists every entry that was marked.
- [x] **PS-02:** *(PASSED 2026-10-28)* a boot stopped with `scratch_server.sh stop` -> "clean stop"; the `hotspot-pid-*.jfr` was moved out
  of `srv/perf/exit/`.
- [x] **PS-03:** *(PASSED 2026-10-28; the earlier boot's Ended column reads "no clean stop" because its final latest.log copy is skipped, cosmetic)* two boots of one `srv/` back to back -> two boot folders, each with its own `latest.log`.

## 15. Immersive Weathering cost in perf suite g1 (studied 2026-10-28)

Source: the suite run `g1` recordings (`perf/suite/g1/jfr/`, parsed to `perf/parsed/g1_<scenario>/`), Immersive
Weathering 1.2.10. Shares are of Server thread CPU samples (JFR only samples running code, so a share of a scenario's
mean MSPT is a fair ms estimate). Classes read with vineflower from the jar.

### 15.1 Numbers

| Scenario | MSPT | tickChunk | IW total | IW `tickBlock` (random tick) | sky tick | `MossyBlock` isRandomlyTicking | Growth work done | Mossable neighbor cascade |
|---|---|---|---|---|---|---|---|---|
| G03a one bot, day | 18.5 | 16.8% | 3.31% | 2.57% | 0.10% | 0.22% | 0.08% | 0 |
| G03b one bot, night | 16.3 | 19.5% | 3.00% | 2.26% | 0.16% | 0.31% | 0.07% | 0 |
| G04 four bots | 50.1 | 15.9% | 2.70% | 1.93% | 0.11% | 0.20% | 0.06% | 0 |
| G05a travel 30 b/s | 29.0 | 4.3% | 2.44% | 0.58% | 0.08% | 0.13% | 0.03% | 1.35% |
| G06 save-all | 49.9 | 15.1% | 2.34% | 1.77% | 0.06% | 0.32% | 0.04% | 0 |
| G12 soak 45 min | 32.0 | 16.6% | 2.85% | 2.23% | 0.15% | 0.23% | 0.09% | 0.01% |

IW is about 17% of the random-tick phase in every scenario with players, about 0.6 ms of an 18 ms tick (G03a) to
1.35 ms of a 50 ms tick (G04). It is also 5.5 to 6.4% of all Server thread allocation (G12: 18.7 GB sampled over
45 min, 17.4 GB of it two objects, see below). Worldgen threads: icicle feature only, negligible. Entity AI
(`FollowLeafCrownGoal`) 0.02%.

### 15.2 Where it goes

1. **`BlockGrowthHandler.tickBlock` dispatch, 75 to 80% of IW's time, almost none of it growth.** IW's
   `ServerLevelMixin.callTick` injects into vanilla's random-tick loop at `getFluidState`, so it runs for every
   random-tick position in a ticking section whatever the block (stone, air, dirt), re-reads the block state from
   the palette, and calls `tickBlock`. Every call: `CommonConfigs.BLOCK_GROWTHS.get()` (Forge 43 does not cache
   config values: `ConfigValue#getRaw` walks the night-config path, 21% of IW leaf time), allocates a
   `Suppliers.memoize` and its lambda for a lazy biome lookup (the two objects above), an `EnumMap` lookup, a
   `HashMap` iterator for the source's universal set, an `Optional` and an `IdentityHashMap` lookup (15% of leaf
   time) for the block's own growths. The block has no growth on nearly every call: frames inside a growth class
   are 0.03 to 0.09% of the Server thread, 3% of IW's time. For `block_tick` there are no universal growths
   (only `block_sandcover`, `block_snowcover`, `icicle_from_snow`, `lightning_vitrified_sand`, on rain, snow and
   lightning), so every block without an owner-listed growth can return before any of this.
2. **`MossyBlock#isRandomlyTicking` (0.2 to 0.3%).** Vanilla asks it on every random-tick position that lands on a
   mossy block; IW answers with `hasProperty` + `getValue` (FerriteCore `FastMap#getKeyFor`) instead of a cached flag.
3. **Mossable neighbor cascade (1.35% in G05a only).** Scheduled ticks left in pregenerated chunks fire when a
   player first loads them: `MossableBlock#tick` calls `updateNeighborsAt`, each mossable neighbor runs
   `updateWeatheredStateOnNeighborChanged` -> `PatchSpreader#getWantedWeatheringState` (scans faces), and a state
   change schedules the next tick. A one-off per chunk; gone in G05b and the soak.
4. **Sky-access tick (0.1%), grass spreading (`ModGrassBlock` randomTick, mostly the vanilla `super` call),
   fluid generators (0.2% in G05a):** not worth touching.

### 15.3 Candidates

| # | Change | Expected | Behavior change |
|---|---|---|---|
| A | Creative Common mixin on `BlockGrowthHandler.tickBlock`: cache `block_growths` (refresh on config load), look up the block's growth set and the source's universal set first, return when both are empty, only then build the biome supplier | most of item 1: about 1.5 to 2% of the Server thread (0.5 to 1 ms per tick with players), most of IW's allocation | none |
| B | A plus a precomputed per-block flag (an `IdentityHashMap` set at rebuild, or a field on the block) so the early return skips the hash lookup too | a further share of the 15% lookup | none |
| C | Replace IW's `callTick` injection (mixin plugin cancel in the coremod) with one that only calls when the block has growths for `block_tick`, skipping the palette re-read | the remaining PalettedContainer re-read (2 to 4% of IW) | none if the re-read is kept for blocks that have growths |
| D | `MossyBlock` / `MossableBlock` `isRandomlyTicking`: read a precomputed per-state boolean | item 2, 0.2 to 0.3% | none |
| E | Mossable cascade: leave | one-off per chunk | |

A is the clear first step: small, no behavior change, and it applies to every scenario with players. Measure with
the suite (G03a, G04, G12) against `g1`. TODO `server #29`.

### 15.4 Built: A, B and C (2026-10-28, Creative Common 1.1.03, installed in `mods/` 2026-10-28)

- `perf/IwGrowthFast`: `tickBlock` reads the block's growth sets from a field on the block (B), returns when neither
  the block nor the tick source has growths, reads `block_growths` once per game tick, and only then builds the
  memoized biome supplier (A). Universal sets first, then the block's, the same `Set` objects IW iterates, so the
  same growths run in the same order.
- `mixin/IwBlockGrowthHandlerMixin`: `@Overwrite` of `BlockGrowthHandler.tickBlock` (no CallbackInfo per call),
  keeping IW 1.2.10's body for the off switch; a RETURN inject on `rebuild` refills the tables from IW's maps
  (`GROWTH_FOR_BLOCK`, `UNIVERSAL_GROWTHS`) after every tag update. `mixin/IwBlockGrowthHolderMixin` adds the field
  to `Block` (`perf/IwGrowthHolder`).
- C: `perf/CommonMixinPlugin` is now the mixin config plugin of `creativeengineering.mixins.json`. On the post-apply of
  the empty marker `mixin/IwServerLevelTickMixin` (ServerLevel, priority 1500) it finds IW's merged handler (name
  ends `$callTick`, `@MixinMerged` from IW's `ServerLevelMixin` or the exact 1.2.10 descriptor) and replaces its
  body with a call to `IwGrowthFast.blockTick`, which uses the state vanilla already read unless the block
  random-ticked (only its random tick runs between vanilla's read and the hook). An unknown descriptor or a missing
  handler logs a warning and leaves IW's code as it is.
- Off switch for A/B measurements: JVM property `-Dcreativecommon.iwFastTick=false` (all three parts).
- Checked headless (scratchpad harness): the rewrite on IW's real `callTick` bytecode gives a 9-instruction body that
  passes ASM's type-aware verifier as a ServerLevel method; another mixin's handler and other post-applies are left
  alone. Mixin application, growth behavior and the gain need a server: SQ-IWF-01 to -05 (scratch_queue.md).
  Scratch r1031 (2026-10-31): SQ-IWF-01, -02, -02b, -03, -04b PASSED (fast path on and off grow the same: 15 / 14 leaf
  piles; growths off grows nothing; caveat: -04b used persistent leaves). SQ-IWF-05 (the gain) not run.

## 16. Four spread-out players: whistle goal and underground bees (built 2026-10-28, Creative Common 1.1.03 installed)

Suite `g1` G04 (four bots 600 apart, 50.1 ms mean) had the server at its tick budget (scratch run 2026-10-28,
finding 10). Inclusive shares of the 18,725 Server thread samples in `perf/suite/g1/jfr/G04-1.jfr`:

| What | Share | Per 50 ms tick | Note |
|---|---|---|---|
| Hostile mobs (`world.entity.monster`) | 22.0% | about 11 ms | about 310 hostiles = four monster caps of 70; G03b (one bot, 75 hostiles) runs at 16.3 ms |
| Natural spawning | 5.3% | about 2.7 ms | |
| Bees (49 in the census) | 5.9% | about 3 ms | `Mob.serverAiStep` 710 of 1107 samples (wander goal flight pathing), travel 212 |
| Nock Enough Arrows `TemptByWhistleGoal#canUse` | 1.9% | about 1 ms | an entity query for `WhistlingArrow` in 12 blocks, on every mob, with no arrow anywhere |

The mob cap is not changed here; section 17 adds cap levels.

### 16.1 Whistle goal skip (no behavior change)

`perf.WhistleArrowTracker` keeps the server's live whistling arrows (weak set, join and leave events, matched by class
name). `NeaWhistleGoalSkipMixin` (Pseudo, `m_8036_` HEAD) returns false while the set is empty, before the query.
`canContinueToUse` ends with `canUse`, so a tempted mob still stops when the last arrow goes. Expected: the whole
1.9%.

### 16.2 Bees below y 32 idle without a player

`MobBeeIdleMixin` (`Mob.serverAiStep`, `m_6140_` HEAD): a `Bee` below y 32 with no living player within 32 blocks
skips its AI step (goals, sensing, navigation, move and look controls). Travel, gravity and damage still tick; the
bee resumes when a player comes within 32 blocks. Behavior change: an underground bee farm below y 32 does not
pollinate or return to its hive while nobody is near. Bees inside hives are block entity data and unaffected.
Expected: up to about 65% of the bee cost for bees below y 32 (the census has no bee heights, so the share of
underground bees is not known).

Tests: scratch queue "Whistle goal skip and underground bees" (SQ-PF16-01 to 04). TODO `server #30`. Scratch r1031
(2026-10-31): SQ-PF16-01 (mixins), -03 (underground bee frozen with no player near, moves again) PASSED; -02 (whistling
arrow still pulls) client check pending; -04 not run.

## 17. Mob cap levels by spawnable chunks, spawn edge and vertical limits (BUILT 2026-10-28, Creative Common 1.1.03 installed; BROKEN: SQ-MCL-04 FAIL r1031)

Follows section 16 and finding 10: in G04 four spread-out players ran four full monster caps (about 310 hostiles, 22.0%
of the Server thread, plus 5.3% natural spawning). Nothing in the pack changes caps or despawn today; they are vanilla.
Built 2026-10-28 as cap levels (17.2), a spawn radius per level (17.3) and a vertical band per level (17.4), all
driven by the same level. Code: `perf.MobCapLevels`, `MobCapLevelTickMixin` (ServerChunkCache `m_8490_`, ModifyArg on
`NaturalSpawner.createState`'s chunk count, unchanged), `MobCapMixin` (Redirect of `getMaxInstancesPerChunk` in
`SpawnState.canSpawnForCategory` `m_186548_` and `LocalMobCapCalculator$MobCounts.canSpawn` `m_186522_`),
`MobCapSpawnAreaMixin` (NaturalSpawner `m_47045_` spawnCategoryForChunk HEAD for the radius, `m_220421_`
isValidSpawnPostitionForType HEAD for the band). Config `[perf]` in the common config, read live. `/cdevperf mobcap`
prints each dimension's spawnable chunks and level. Botania's `NaturalSpawnerMixin` touches the same class (not the
same methods).

### 17.1 Vanilla facts this rests on (1.19.2)

| Fact | Detail |
|---|---|
| Cap | `category cap x spawnable chunks / 289` (`NaturalSpawner$SpawnState`). Spawnable chunks = the union of the chunks within 8 chunks of any player. Overlapping players share cap; spread-out players each add a whole one |
| Caps | monster 70, creature 10 (persistent), ambient 15, water_creature 5, water_ambient 20, underground_water_creature 5, axolotls 5 |
| Despawn | per mob, by the nearest player: instant beyond 128 blocks, a 1/800 chance per tick between 32 and 128 after 30 s of life. Persistent mobs (`creature`, named, leashed) skip it |
| Spawn reach | spawn positions come from chunks within 8 chunks of a player, so a diagonal chunk is up to about 181 blocks away, past the 128-block instant-despawn line |
| Shipped distances | view 10, simulation 8 (128 blocks). Mobs past simulation distance do not tick |

### 17.2 Cap levels, driven by total spawnable chunks

The player count is not the input; the spawnable chunk total is (what vanilla already counts, so two players standing
together are not penalised). A mixin on the cap read (`MobCategory#getMaxInstancesPerChunk` at return, or
`SpawnState#canSpawnForCategory`) picks a level from the current total and returns the reduced per-chunk cap.

| Level | Monster cap | Other capped categories | Total monsters at 1 / 2 / 4 areas (289 chunks each) |
|---|---|---|---|
| 0 (vanilla) | 70 | vanilla | 70 / 140 / 280 |
| 1 | 50 | scaled by 50/70 | 50 / 100 / 200 |
| 2 | 25 | scaled by 25/70 | 25 / 50 / 100 |

Rules:
- `creature` is never scaled (persistent, cap 10, herds are placed at chunk generation).
- Lowering a cap removes no mobs; it only blocks new spawns until the count falls below it.
- The chunk thresholds for level 1 and level 2 are not decided. Starting guess: level 0 up to about 1.5 areas
  (about 430 chunks), level 1 up to about 3 areas (about 870), level 2 above. To be set from G03/G04 and a run with
  two and three bots; add a hysteresis margin so the level does not flip each tick when a player walks.
- A single player alone (289 chunks) stays at vanilla. Whether an open-world player in one area should ever drop
  below 70 is not planned.
- Config in `CEConfig` `[perf]`: `mobCapLevels` (off switch), `mobCapForceLevel` (-1 auto, 0 to 2 forced, for the
  suite runs), `mobCapLevel1Chunks` 430, `mobCapLevel2Chunks` 870, `mobCapHysteresisChunks` 30 (a level is left only
  30 chunks below its threshold), `mobCapLevel1Monster` 50, `mobCapLevel2Monster` 25, `mobCapScaledCategories`
  (all capped categories except `creature`). Other categories get `round(vanilla x cap / 70)`, at least 1.
- Built: both the dimension cap and the per-player cap (`LocalMobCapCalculator`) read the level's value. The level
  is per dimension, from that dimension's count. Thresholds are the starting guesses above, still to tune (17.5).

### 17.3 Spawn edge and spawn radius per level

Result of the investigation (bytecode, 1.19.2): vanilla already rejects a natural spawn position farther than the
category's despawn distance (128) from the nearest player, in `isValidSpawnPostitionForType`, unless the type has
`canSpawnFarFromPlayer`. So the instant pop in and out below does not happen and needs no code. Random despawn only
starts after 30 s without action, so spawns at 100 to 128 blocks are not wasted at once either.

Built instead (owner, 2026-10-28): a spawn radius per level. At level 1 the scaled categories only spawn in chunks
within 6 chunks of some non-spectator player (Chebyshev distance on chunk coordinates), at level 2 within 5 (vanilla
8). The check is at the head of `spawnCategoryForChunk`, so a chunk outside it skips the position roll and every
check after it. Config `spawnChunksLevel1` 6, `spawnChunksLevel2` 5 (0 = vanilla). The cap is still computed from
vanilla's spawnable chunk count, so the level's cap is filled from fewer chunks (13 x 13 = 169 or 11 x 11 = 121
instead of 289 per player): mobs spawn closer, not fewer than the cap. The chunk count that picks the level is not
changed either.

Original investigation notes:

Problem: a spawn rolled in a chunk farther than 128 blocks from every player is removed by the instant-despawn check
within a tick or so, wasting the spawn attempt, the placement checks and the despawn check. Mobs spawned between about
100 and 128 blocks also despawn at random as soon as a player moves a little, and they are outside simulation
distance when beyond 128.

To investigate:
- How many spawns in G04 land beyond 128 blocks (log in the existing `CheckSpawn` path, `SpawnPlacementsConditionsMixin`
  is the nearest hook) and how many despawn within, say, 100 ticks of spawning. This decides whether it matters.
- Reject a spawn position when the nearest player is farther than a limit (128, or a margin such as 120) in the same
  `CheckSpawn` event or the mixin; the attempt then costs one distance check.
- A smaller radius also shrinks the effective spawnable chunk count the cap uses, which interacts with 17.2: if only
  chunks within the radius spawn, the cap should be computed from those, or the same cap would be spread over the
  same chunks anyway. Decide whether to leave the vanilla chunk count alone.
- Whether the lower bound (24 blocks, vanilla no-spawn zone) should rise per level, so close-in surface spawns are
  also thinner at higher levels.

### 17.4 Vertical spawn limits per level (built: monster only, 64 / 32)

Built as proposed: `spawnBandLevel1` 64, `spawnBandLevel2` 32 (0 = no limit), `spawnBandCategories` `monster`. The
band is measured from the nearest player (3D, spectators included as vanilla's own lookup does) at the head of
`isValidSpawnPostitionForType`, so a rejected position costs one player lookup. Spawners and structure spawns are
not natural spawns and are not affected.


Vanilla lets a monster attempt pick any height from the world bottom up to the surface of the chosen column, so a
player on the surface has caves 200 blocks below counted in the cap and ticked. Proposal: a vertical band around the
player per level, enforced in the same check as 17.3 (reject the position when `abs(spawn y - player y)` exceeds the
band, nearest player).

| Level | Vertical band (to decide) |
|---|---|
| 0 | vanilla (no limit) |
| 1 | wide, for example 64 blocks up and down |
| 2 | narrow, for example 32 blocks up and down |

Open questions: whether the band applies to monsters only (underground water categories and bats have their own
heights), how it treats players in deep caves with the surface far above (band is relative to the player, so fine),
and whether it affects spawner-like structure spawns (those are not natural spawns and skip it). Values above are
placeholders to tune.

### 17.5 Measurement plan

Re-run suite `g1` G04 (four bots) with level 1 and level 2 forced on, compare mean and p95 tick, the monster entity
share and the natural spawning share to section 16's numbers, and add a two-bot and three-bot plan for the thresholds.
A level also needs a play check on the real server: how empty an area feels at 25. Queue: scratch queue "Mob cap
levels" (SQ-MCL-01 to 06). TODO `server #31`.

Scratch r1031 (2026-10-31): SQ-MCL-01 (mixins), -02 (one player: level 0), -03 (two players apart: level 1, back to 0),
-05 (forced level 2, normal world: monsters only inside the 32 band) PASSED. SQ-MCL-04 FAILED: forced level 2 on the
superflat spawned 0 monsters in 8 min for one bot (level 0: 13 zombies); suspects `MobCapSpawnAreaMixin.outsideRadius`
and the local-cap path in `MobCapMixin`. Note: `#forge:monsters` does not hold zombies in this pack. SQ-MCL-06 not run.

## 18. Dev client froze the PC, 2026-11-07 (session 13:02 to 13:20)

### 18.1 What the logs showed

- Server ticks fell behind from 13:10 (3 s, then 19.6 s and 29 s), a ModernFix watchdog reported one 41 s tick at
  13:19:37, ComputerCraft's own thread was stalled 11.7 s at 13:19:52, and the machine rebooted at 13:20:31. The
  desktop log shows "your system is too slow" and dropped mouse input from 13:15: the whole system was thrashing,
  no OOM kill, no GPU fault, no Java crash report.
- Memory: 14 GB RAM, integrated AMD GPU (shares RAM), `-Xmx10240M`. The 12:55 crash report of the session before had
  10176 of 10240 MiB committed (6.2 GB used). Java's off-heap memory comes on top. Recommended max 7 to 8 GB
  (ATLauncher instance setting, not changed here).
- Distant Horizons: `distantGeneratorMode = "FEATURES"` with `lodChunkRenderDistanceRadius = 192` (about 147,000
  chunks of pack worldgen to generate around the player).
- Debug log config still on (11.2 #8): 163 MB `debug.log` and 5,903 dumped classes for the session; disk 98% full.
- Xaero's World Map, accurate colors (`block_colors = 0`): 666 texture PNGs read and decoded on the render thread
  (`MapWriter.loadBlockColourFromTexture`), each leaving the resource stream open (the 1,292 "Leaked resource ...
  Finalizer" warnings, 703 from Xaero, the rest from reload listeners).

### 18.2 Changed (2026-11-07)

- `config/DistantHorizons.toml` `lodChunkRenderDistanceRadius` 64 [192] (+ `configs_edited/root_config/`). A `player`
  config in `build_deploy.py`: reaches new installs and `--config full` only. Generator mode left at FEATURES.
- `instance.json` `javaArguments`: `-Dlog4j.configurationFile=.../client-1.19-debug.xml` removed (only `latest.log`
  now, no `debug.log`, no class dumps); old `debug*.log*` deleted (175 MB).
- Creative Compat `XaeroAtlasColourMixin` (client, gated on `xaeroworldmap`, @Pseudo): a redirect on the
  `textureColours.get(name)` call (HashMap.get ordinal 1) fills a miss from the block atlas sprite already in memory
  (`getPixelRGBA(0, x, y)`, same sampling as Xaero: side min(w, h), step max(1, min(4, side / 8)), alpha-0 and zero
  pixels skipped, average of A, R, G, B). No file read, no stream. Sprite not on the block atlas, or an all-black
  average: returns null and Xaero's own PNG path runs. Xaero still clears its in-memory caches on every resource
  reload; the refill is now an in-memory sample. Built and installed 2026-11-07 13:35. Test: CQ-XAC-01.
- Not done: DH generator mode, `-Xmx`, Xaero `map_writing_distance` (-1, unlimited).

## 19. Live client recording, 2026-11-07 17:01 to 17:16 (singleplayer, Nether + overworld)

`tools/perf/sp.sh start` attached to the running client (no JFR launch args, so stackdepth stayed 64), dumped after
25 min; report `perf/reports/sp-20261107-171623.html` (15:23 window, 414 jars). Analysis only, nothing changed.

- **Memory is the problem.** Live heap after each GC is flat at 4.2 to 4.7 GB (no leak), but the heap is committed to
  the full 8 GB and the JVM was 7.9 GB resident plus 6.2 GB in swap (machine: 14.5 GB RAM, integrated GPU, 9.4 GB swap
  in use, 308 MB free). One collection at 17:14:33 (7.1 to 4.3 GB) took 14.3 s because it touched swapped-out pages:
  the whole game froze, server logged 14,315 ms behind and an 8.2 s Nether tick. All other pauses under 0.5 s except
  one 1.06 s. Same cause as the 13:20 freeze (section 18). Candidate: `-Xmx6G` (headroom over the 4.7 GB live peak),
  and less DH off-heap work (generator mode, radius).
- **Server is fine** apart from that freeze: median tick 3.7 ms (pack hooks 2.8), p95 9.8, Nether 44% of tick time
  (1,416 chunks loaded). Server thread: modernfix 13% (chunk system), Immersive Portals 13% (`BreakableMirror` 5.5%
  of the thread, portal entities).
- **Client threads**: DH Render Loader 23% and DH World Gen 19% of all CPU samples, Render thread 20%, Server 10%,
  CullThread 9%. DH also allocates 40 MB/s of the 117 MB/s total.
- **Render thread** (innermost mod frame): Xaero's World Map 22% (`BiomeColorCalculator.getBiomeColor` 8.8% alone,
  `MapPixel`/`MapWriter.loadPixel` 6%), Immersive Portals 18.5% (rendering the world through portals 5.4%, remote-world
  random ticks 4.9%, chunk manager 3.1%, player render 2.9%), Rubidium 12%.
- **Log spam**: 440,000 warnings in 15 min, `latest.log` 130 MB: Better Fortresses and Better Dungeons each warn on every
  out-of-region basalt columns placement made by DH's world-gen threads in the Nether. Candidate: a log filter for
  those two messages (or YUNG's own option, if any).
- **Recording bloat**: 13.4 M `jdk.Deoptimization` events (361 MB of the 504 MB dump), almost all DH
  `BlockStateWrapper_forge.calculateEDhApiBlockMaterialId` with `unstable_if`/action none (an uncommon trap on every
  call, not a recompile loop). Candidate: disable `jdk.Deoptimization` in `server/perf/ce-server.jfc` so the 512 MB cap
  keeps the full 30 min.

### 19.1 Built (2026-11-07 evening; Creative Compat and Creative Atmosphere built, NOT installed: game running)

- **Log spam**: Compat `compat/LogSpamFilter`, a config-level filter on the running log4j context (installed in the
  Compat constructor). Each listed message passes once per session after an info note, the rest are denied. Listed:
  Better Fortresses' and Better Dungeons' `NoBasaltColumnsInStructuresMixin` warning ("Detected a mod with a broken
  basalt columns configuredfeature"): their check asks the WorldGenRegion for the neighbor chunk, which DH's
  generator regions do not have. YUNG's check itself still runs.
- **No DH generation in the Nether**: Compat `mixin/DhNoGenerationMixin` (common list, gated on distanthorizons,
  @Pseudo) cancels `AbstractDhServerLevel.shouldDoWorldGen()` with false for the dimensions in
  `compat/DhDimensions.NO_GENERATION` (`minecraft:the_nether`); the answer is computed once per DH level. Covers
  `DhClientServerLevel` (singleplayer) and `DhServerLevel` (calls super). Loaded chunks still become LODs.
- **Nether LOD radius and fog**: Compat `compat/DhDimensionView` (client, Forge bus, HIGHEST): on a client
  `LevelEvent.Load` in the Nether it sets DH API overrides `chunkRenderDistance` 32 (config 64), `enableDhFog` true,
  `farFogEndDistance` 1.0, `farFogMaxThickness` 1.0; any other level and logout clear them. API overrides are not
  written to `DistantHorizons.toml`. DH scales far-fog distances by the LOD radius (fog shader reads
  `lodChunkRenderDistanceRadius`), so the fog edge follows the radius; start (0.4), falloff (EXPONENTIAL_SQUARED),
  density (2.5) and color stay configured, about 99.8% thick at the edge.
- **Xaero biome color time**: 85% of `BiomeColorCalculator.getBiomeColor` was Serene Seasons' grass/foliage
  resolver, which Xaero calls up to 9 times per pixel (biome blending) and chunk meshing once per tinted block. Per
  call it scanned the biome blacklist, tropical list, less-color list and dimension whitelist and read two
  ForgeConfigSpec values. Calendar `seasons/SeasonAnswers` keeps those answers per biome holder (references only) and
  per dimension: `SeasonBiomeConfigMixin` (HEAD returns a known answer, RETURN stores; the tag overrides store too),
  new `SeasonServerConfigMixin` (`isDimensionWhitelisted`), `SeasonColorUtilMixin` @Redirect of the two
  `BooleanValue.get()` (require 2). Cleared on TagsUpdatedEvent (`SeasonTypes.onTagsUpdated`) and on
  ModConfigEvent Loading/Reloading of Creative Atmosphere and of Serene Seasons (its own mod bus through
  `FMLModContainer.getEventBus()`). Season and sub-season are still read live. Expected: about 350 of the 546
  getBiomeColor samples gone; the rest is Xaero's registry lookup (`MappedRegistry.get`, 44) and the color math.
  Xaero's biome blending is off since 1.4.0 (owner, 2027-01-01), on the world map (`biome_blending`) and the minimap
  (`minimap_biome_blending`): one call per pixel instead of up to 9, with hard biome edges on both maps.
- **Recording**: `server/perf/ce-server.jfc` `jdk.Deoptimization` disabled.
- [x] **CQ-PNE-12:** ([fu_client.qb](../tools/scratch_query/batches/r0102/fu_client.qb)) Xaero's biome blending stays off after a start: `biome_blending` and `minimap_biome_blending` read false in the files the game wrote back. (TODO `pack/server #38`) *2027-01-02 scratch client PASSED (r0102).*
- Tests: CQ-PNE-01..07 (scratch_queue.md). Changelog: 4 bullets under Performance & Stability. TODO `pack/server #38`.

Since 1.4.0 the Nether has no distant terrain and no Nether overrides (19.4).

### 19.2 Rubidium on the render thread (2026-11-07 recording, categorized)

699 render-thread samples (11.4%) had Rubidium as the innermost mod frame (vanilla callees counted to it). By
Rubidium entry point; "via portals" = inside Immersive Portals' world-through-portal render (29% of the total):

| Category | Samples | % of render thread | via portals | What |
|---|---|---|---|---|
| Chunk visibility and render lists (`updateChunks`) | 234 | 3.8 | 48 | the section-graph walk (`DirectionUtil.getOpposite` 91), render-list building (`addAll` 63), `tickVisibleRenders` 20 |
| Block entities (`renderTileEntities`) | 221 | 3.6 | 55 | vanilla BE renderers, mostly **signs** (`SignRenderer` 111, 1.8% alone, text drawn every frame), model quads 31, banners |
| Fog color sampling (`FastCubicSampler.sampleColor`) | 93 | 1.5 | 77 | Sodium's smooth fog color (biome sample per frame); repeated for every portal view |
| Terrain draw calls (`drawChunkLayer`) | 72 | 1.2 | 1 | uploading uniforms and issuing the chunk-layer draws |
| Entity vertex output (`VertexDrain`) | 44 | 0.7 | 6 | entity and item vertex writes |
| Other | 35 | 0.6 | | rebuild scheduling, entity visibility |

Candidates (not built): sign text culling by distance (a mod such as a sign-render-distance option, or a mixin
skipping text past N blocks); Immersive Portals' portal render limits (another session's `IPPortalRenderLimitsMixin`
work) cut the "via portals" share, fog color sampling most of all.

### 19.3 Sign text distance and Nether fog color (built 2026-11-07 evening, Compat, not installed)

- **Sign text**: Compat `mixin/SignTextDistanceMixin` (client list, SRG names, remap off): `SignRenderer.m_6922_`
  (render) cancels at the `SignBlockEntity.m_155717_` (getRenderMessages) call when the sign center is more than 24
  blocks from the camera, popping the one outer pose still open (the model's inner pose is already popped). The sign
  model is still drawn; text stays while scoping (`isScoping`, as vanilla's glowing outline). Covers modded wood signs
  that use the vanilla renderer. The cost was about 80% text (line widths through `StringSplitter`, glyphs) and 20%
  model. Test CQ-PNE-08.
- **Nether fog color** (removed 2026-11-28, `creative-compat-publish #26`, owner ruling N1: each Nether biome keeps its own fog color): Compat `compat/NetherFogColour` (client, Forge bus, LOW): `ViewportEvent.ComputeFogColor` sets
  #3F0905 when the drawn level (`Minecraft.level`, so also Immersive Portals' Nether views) is the Nether, the camera is
  in no fluid and the camera entity has neither Blindness nor Darkness. Clear color, terrain fog and DH's world-colored
  far fog follow. The biome fog sample (Rubidium's `FastCubicSampler`, 19.2) still runs; skipping it would need a second
  redirect on a call Rubidium already redirects. Owner request 2026-11-07. Test CQ-PNE-09.

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-HT-02 BATCH-FAULT (not judged: scratch server spawn-animals=false discards summoned horses; needs @@prep spawn-animals=true on HT.qb section 1, rerun in R2); SQ-IPO-01 BATCH-FAULT (not judged, stale 770,959 baseline in the shell guard, now the 2^20 ceiling, rerun queued); SQ-IPO-02 BATCH-FAULT (not judged: no truss formed at 2706 -57, needs Immersive Posts truss mechanics, rewrite pass).

### 19.4 Distant terrain in the Nether and the End since 1.4.0

- **Nether:** no distant terrain (`creative-compat-publish #68`). Distant Horizons counts it as one of its ignored
  dimensions (`mixin/DhIgnoredDimensionMixin`) and generates nothing for it, so the 19.1 radius and edge fog and the
  `netherFarTerrain` keys are gone. The only fog is the game's own: full at `[fog] netherEnd = 128` blocks
  ([creative_compat.md](creative_compat.md) 1.3).
- **End:** distant terrain to `[fog] endFarTerrain = 96` chunks (`compat/DhDimensionView`), purple fog closing at
  that edge. A dedicated server sends what it has stored there, `[distant_horizons] sendStoredTerrain =
  ["minecraft:the_end=96"]`, after a pregeneration (`creative-compat-publish #69`).
  Measured to 100 chunks (r1231, laptop, server with 6 GB): Chunky 40,401 chunks in 988 s (41 a second), Distant
  Horizons 35 s after it; End folder 32 -> 239 MB, its database 26 to 30 MB; live server heap 2.2 GB before and after,
  2.5 GB right after Chunky. With one player who got 2,345 sections in under six minutes: 2.2 GB, nothing generated.
- The overrides are cleared in every other dimension, also when another world is seen through an Immersive Portals
  portal.

## 20. World load and server tick fixes (2026-11-29, [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md))

Design, baseline and rulings are in the plan; status in the TODO rows `performance-and-server #9` to `#11`.

- **Steam 'n' Rails data fixer off** (P1): `disableDatafixer = true` in `config/railways-common.toml` (backup in
  `configs_edited/root_config/`). Rails 1.6.6 ran its own fixer from version 0 on every tag without
  `Railways_DataVersion`, and saved-data files (1,761 Immersive Petroleum reservoir files in `Workspace`) never get that
  tag, so they paid on every load. The file is a functional config: `build_deploy.py` ships it to client and server.
  Accepted limit (owner): pre-Create 0.5.1 monobogeys and the old smokestack / smokebox facing fixes are not converted.
- **eugene ticks only when needed** (P2, `kubejs/data/eugene/functions/`): `check.mcfunction` (started by `load`,
  rescheduled every second) sets `#ser_marrow`, `#pig_ranger`, `#fake_trader`, `#lost_llama` in objective
  `eugene_flags` from typed `limit=1` selectors (`#lost_llama`: a wandering trader with `lost_llama`, `llama_quest` or
  `llama_found`) and hides a boss bar once when its flag goes 1 -> 0. `tick.mcfunction` holds only
  `execute if score` lines; `tick_lost_llama_trader` runs once, not once per wandering trader. `summon_pig_ranger` and
  `mount_ser_marrow` set their flag at once. Entity types from the summons and structure NBT: `ser_marrow` skeleton,
  `marrow_steed` skeleton horse, `pig_ranger` piglin (the hoglin carries only team `ranger`), `fake` / `lost_llama` /
  `llama_quest` / `llama_found` wandering trader, `the_lost_llama` trader llama. Every selector is typed except the
  llama quest's spawn anchor (any entity 96 to 128 blocks from the trader, kept as upstream).
- **Villager sleeping flag cached** (P3): Compat `mixin/VillagerSleepCacheMixin` on `LivingEntity`, gated on Room For
  Two. HEAD of `onSyncedDataUpdated` (`m_7350_`) stores whether `SLEEPING_POS_ID` (`f_20942_`) is present; HEAD of
  `isSleeping` (`m_5803_`) returns it for villagers. Room For Two 0.2.0's `EntityMixin` (`getBoundingBox` TAIL) calls
  `Villager.isSleeping` on every box read; MCA's `VillagerEntityMCA` extends `Villager` and its `onSyncedDataUpdated`
  calls super, so both kinds are covered.
- **JEI search cache** (P5, row `#13`; built 2026-12-24, Creative Compat `compat/jei/JeiSearchCache`): the tooltip
  strings (`#`) and colors (`^`) of every JEI entry are stored in `config/creativecompat/jei_search_cache.gz` (untracked,
  not shipped) and used at the next JEI start; in the measured join they were 7.4 of the filter step's 11.1 s. The search
  tree is still built each time. Stale: colors when a jar, resource pack, pack asset or startup script changed; tooltips
  also on any script, data or config change (configs by content; `FolderState` lists what is skipped), the language and
  the advanced-tooltip setting. The log names the first five changes. After a cached start the tooltips are made again,
  1 ms per client tick, and changed ones are stored for the next join. On-screen tooltips are always live. Known stale
  until then: food history and tag lines. Switch `[jei] searchCache`; off deletes the file. Tests
  `tools/test_jei_search_cache.sh`, CQ-PF-09, CQ-PF-10.
- **JEI start cheap fixes** (P4, row `#12`; measured in the final pass):
  - The plantable tooltip line moved from `kubejs/client_scripts/plantable_tooltip.js` (now an empty stub, so a pack
    update overwrites it) to Common `client/PlantableTooltip`, run by `client/AllItemTooltips` through
    `mixin/KubeJSAllItemTooltipsMixin`: injected in KubeJS 1902.6.2 `KubeJSClientEventHandler.itemTooltip` before the
    first `staticItemTooltips.getOrDefault`, the spot where KubeJS runs `addAdvancedToAll` handlers, so line order is
    kept. Handlers run by `order` (plantable 100; Creative Delight's placeable lines are to take 200, they loaded after
    it). Creative Delight's `_qol/placeable_tooltip.js` is not moved yet.
  - Creative Labels `DonorItems.resolve()` on common setup resolves the three donor items once; `isHidden` then compares
    references (the registry name lookup stays only for calls before setup).
  - Raspberry Pie `logic/PatternMemo` with `mixin/ApplePieConfigPatternMixin` and `CarrotConfigPatternMixin`: the
    nested Spice of Life configs' `matchesAnyPattern(id, patterns)` answered once per item id and pattern list (keyed by
    the list's identity, which Forge's ConfigValue cache replaces on load and reload), cleared on `onConfigReload`.

Measured 2026-11-29 (r1129pf, numbers in [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md) 4.1): server start to join
56 -> 12 s, command functions 10.3% -> 0.1%, Room For Two hook gone from the sampled mods; P4 gave no measurable JEI
gain (filter about 12 s either way, JEI start 1 to 2 s slower on the perf hold jars).

Tests (queue PF.qb section 2):

- [ ] **PF-20 Rails fixer off:** config shipped and read; Rails blocks survive a restart (SQ-PF-07); `Workspace` start
  to join about 30 s shorter, no reservoir samples under `updateWithAllFixers` (CQ-PF-01). partial r1129pf 2026-11-29: SQ-PF-07 PASS; start to join 56 -> 12 s on a Workspace copy, fixer 0.0 s; the old Rails blocks in Workspace not looked at.
- [x] **PF-21 eugene:** flags 0 with nothing present and command functions near zero in a recording (SQ-PF-08); pig
  ranger, Ser Marrow (also after a restart), fake trader and lost llama quest work from summon or structure
  (SQ-PF-09 to -12). PASS r1129pf 2026-11-29 (functions 10.3% -> 0.1%).
- [ ] **PF-22 villager sleep cache:** the flag follows NBT load and waking for vanilla and MCA villagers (SQ-PF-13);
  sleeping, waking and Room For Two's share-a-bed look as before on the client (CQ-PF-02). partial r1129pf 2026-11-29: SQ-PF-13 batch fault (vanilla NBT-summoned villagers wake within 2 s with or without the mixin), MCA part as designed; Room For Two gone from the sampled mods; CQ-PF-02 not run.
- [ ] **PF-25 JEI cheap fixes:** tooltips, `#sapling` / `#placeable` / `^red` results and the hidden donor items the
  same on the release and the held jars, filter and JEI start times noted (CQ-PF-04, queue section 4). partial r1129pf 2026-11-29: tooltip lines of 1,549 items identical; filter and JEI start times in plan_load_tick_perf.md 4.1 (no gain); JEI search results and donor items not compared (needs typing into the JEI field).

## 21. Distant Horizons 3.4.1, and Turbo

### 21.1 Update to 3.4.1 (`performance-and-server #49`)

Ruling: the pack updates to 3.4.1 and the existing tweaks follow it, no more testing (owner, 2026-12-27; replaces R102's "test only").
Measured in run r1227dh (2026-12-27) with `tools/perf/dh_bench.py`: capture client, 6 GB heap, seed 8675309, unexplored land, 64-chunk radius,
frame limit off. A section is 64 x 64 blocks; the view holds 1600.

| | 3.0.2 | 3.4.1, new effects off | 3.4.1, new effects on |
|---|---|---|---|
| Sections after 4 min | 114, 119 | 1600, 1600 | 1600 |
| Sections after 8 min | 318, 320 | 1600 | 1600 |
| of these in full detail | all | about 420 | about 400 |
| Frames per second, 4 directions | 121 / 80 / 87 / 91 and 123 / 81 / 85 / 80 | 102 / 74 / 76 / 78 | 73 / 49 / 60 / 60 |
| Processor cores in use while filling | 5.8 | 6.4 | 6.5 |
| Live heap | 4.9 GB | 4.6 GB | 5.0 GB |

- The speed comes from the rough surface pass (ground only, no trees or villages), about 1200 sections in one minute. Full detail follows at the
  old pace. With `generatorPlan = "CHUNKS_ONLY"` (no rough pass) 407 sections after 8 min.
- One run per 3.4.1 column (a second run with the effects off died after 5 min), two for 3.0.2; the repeats were cut off when testing ended.
- Terrain saved by 3.0.2 carries over: all 474 sections were there on the first join with 3.4.1.
- Nether trips: 3.4.1 still crashes without `DhBlitVertexStateMixin` (2 of 2 launches, trip 1); with it ten trips pass
  ([fixes_compat.md](fixes_compat.md) 2.35).
- Unexplained: one run per version died in the Java garbage collector (`G1RebuildRemSetClosure`, `G1CMOopClosure`: a damaged heap), and one
  3.0.2 run in the mod's SQLite library while the benchmark had the live database open. The benchmark reads a copy since. Rows `performance-and-server #66` and `#67`.

**What the pack does with it**

- `config/DistantHorizons.toml`: format 4 -> 6. The mod deletes an older file and starts over (radius 256, updater on), so the pack's
  values were carried into a file 3.4.1 wrote (`dh_bench.py port`) and `tools/player_config_versions.csv` replaces each player's file once.
- New effects (R111, owner, 2026-12-27): plant models (`enableNonCollidingBlockModels`, needs `enableBlockModels`) and the extra cloud
  layers (`enableMultiLayerClouds`) are on; textures and anti-aliasing are off. The table's "on" column has all five on; this mix was
  not measured and should cost at most that.
- `enableServerGeneration` is gone: one `generatorPlan` covers singleplayer and servers. Compat's `[distant_horizons] serverGeneration`
  (pack: false, PFR-9) turns the plan off on a dedicated server through the mod's API (`compat/DhServerGeneration`), so players on it do not
  ask for terrain either. Set it to true before `/dh pregen`. In the dimensions of `sendStoredTerrain` (the End)
  players are sent the stored terrain all the same ([creative_compat.md](creative_compat.md) 1.3).
- Compat's Distant Horizons mixins are for `[3.4.1,3.5)`. Clouds: the mod adds 100 to the build height (was 200), so
  `DhCloudHeightMixin` subtracts 100.

- `numberOfThreads` is 2 for now (3 before; owner, 2026-12-27) until the comparison in 21.3 is run.

### 21.2 Turbo (investigated 2026-12-16, nothing built)

Row `performance-and-server #47`; question D95 in [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

**Answer: skip the port for now, update Distant Horizons first.** Distant Horizons 3.4.1 exists for 1.19.2 (2026-12-09), and
since 3.3.0 it has its own fast surface generator for 1.19.2 and newer. The pack has 3.0.2-b.

| | Turbo 1.6.6 (2026-12-15) |
|---|---|
| License | MIT ([source](https://github.com/Pocky-l/dhturbo)); a port is allowed with the notice |
| Versions | 1.20.1 to 26.3; needs Distant Horizons 3.3.3 to 3.4 |
| Method | Distant Horizons asks it for far terrain. It computes the ground height from the world's noise without generating chunks, then adds the surface rules, trees and structures with the game's own seeds. 16 mixins into Distant Horizons also change loading order and drawing |
| Its own numbers | whole view 3 s instead of 44 s in a new world; about 7 times faster than Distant Horizons' generator with under a fifth of the CPU time; 94 to 98 % of land heights exact. Not measured by us; the Distant Horizons version it was compared with is not stated |
| Terralith and Tectonic | supported; Tectonic takes it about twice as long |
| Port size | about 12,000 lines without its test tools; all Distant Horizons classes it names exist in 3.4.1 for 1.19.2 |

What it would not do here:

- **Dedicated server:** it helps a new singleplayer world. A server that has Distant Horizons installed keeps its seed, so
  players there do not generate distant terrain with Turbo, and ours has server generation off (PFR-9,
  [plan_performance.md](plan_performance.md)).
- **Pack worldgen:** terrain changes made by Creative Worldgen mixins during chunk generation would be missing in the
  distance unless each is added. Creative Worldgen also has its own shortcut for distant chunks (`DistantClip`), which
  Turbo would go around.
- **Memory:** the heap cost of Distant Horizons (`performance-and-server #33`) is in storing and building its terrain,
  which Turbo keeps.

What the Distant Horizons update brings (from its changelogs): the fast surface generator, generation pausing while the
server is busy or the player moves fast, about half the disk load, fixes for memory leaks, and a fix for drawing with
Immersive Portals present. That last one and the rendering rewrite make it a candidate for the Nether teleport crash
(`performance-and-server #8`), whose notes already name a newer Distant Horizons as the next test.

Checked in 21.1: 3.3.3 resets the Distant Horizons config, so the pack's values have to be set again;
OpenGL 3.3 becomes the minimum (3.2.0); whether distant terrain already saved in a world carries over.
Creative Compat's two mixins still find their targets in the 3.4.1 jar (`AbstractDhServerLevel.shouldDoWorldGen`, the height
call in `CloudRenderHandler`); read from the classes only, not run. If distant terrain is still slow after that, Turbo can be ported onto 3.4.1.

### 21.3 Threads and generator plans (`performance-and-server #65`, not run)

Runs, settings and what decides: [plan_dh_threads.md](plan_dh_threads.md).

- [ ] **CQ-DHT-01** 1, 2 and 3 threads, two runs each, full pack, unexplored land -> a table of full-detail sections after 8 min, frame rate
  while filling and server tick time per count, and no client crash
- [ ] **CQ-DHT-02** generator plans `DISABLED`, `SURFACE_ONLY` and `CHUNKS_ONLY` at 2 threads against `SURFACE_THEN_CHUNKS` -> the same table per
  plan

## 22. Idle tick time and laptop reboots (measured 2026-12-25, `performance-and-server #5`)

Question: idle ticks went from 1.2-2.5 ms to 5-6 ms on 2026-11-21. Is that the machine or the pack?

**Finding: the machine.** The speed changes only where the laptop was restarted, and it changed back once with the full
pack (tick medians in [perf_digest.csv](testing/perf_digest.csv), restarts from `last -x reboot`):

| Laptop started | Idle and light ticks |
|---|---|
| 2026-11-07 13:20 | 1.2-2.5 ms |
| 2026-11-20 17:41, 11-26, 11-28, 12-01, 12-03 | 5-6 ms |
| 2026-12-05 01:10 | 1.5-2.5 ms (r1206a to r1206cs6, 385 to 387 jars) |
| 2026-12-10 01:31, 2026-12-13 15:04 | 5-6 ms; r1225idle G02: mean 5.82, p95 6.44, 2,209 chunks |

- A pack that only grows cannot go fast, slow, fast, slow. The old jar set is gone, so no direct old-against-new run was made.
- Which machine setting differs is not known. The kernel is the same (6.5.0-45), and on 2026-12-25 the energy setting and the
  power profile both read performance.
- `tools/perf/BurstCheck.java` times fixed work without the game. In this slow laptop start: 3.9 ms back to back, 5.4 ms at 20 a
  second, 5.3 ms with two other cores busy. So pauses between ticks explain about a third extra, not the whole step.
- To confirm: run it again after the next reboot, and compare when idle ticks are fast.
- Compare tick times only between runs of the same laptop start. Before and after numbers that cross a reboot can be off by 3x.
