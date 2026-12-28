# entity-join-world-read-deadlock

> Root cause: an EntityJoinLevelEvent handler that reads the world (biome, season, height, block state) can freeze a
> server for good; Forge fires the event while a chunk is still being promoted. Fixed for UndeadClothes (temperature
> #113); the rule holds for every join handler.

Found in scratch run r1212L (2026-12-13; run doc [scratch_run_2026-12-12b.md](../testing/scratch_run_2026-12-12b.md)
section 5 and 6.2). Repo status docs win over any status line here.

**Symptom.** A dedicated server goes silent: no crash, no error, no watchdog kill, the JVM idles at about half a core,
the log stops mid-worldgen (often a `placement-priority` or `earth-fill` line). It hit three times in about 12 h of
fresh-world testing (steps 129, 138, 140), each time when a row moved far and loaded new chunks with worldgen undead.

**Stack** (`jcmd PID Thread.print`, the "Server thread", identical in two dumps a few seconds apart):
`ServerChunkCache.getChunk` (parked) <- `Level.getBiome` <- `SeasonTypes.resolve` (creativeatmosphere) <-
`UndeadClothes.onJoin` (creativeatmosphere) <- `PersistentEntitySectionManager.addEntity` <- `ChunkMap` post-load of a
chunk's entities. Dumps: `perf/runs/r1212L/s128_res/server_thread_dump_csw43.txt` and peers.

**Cause.** While a chunk is promoted to full, the server thread adds the entities worldgen placed in it (structure
mobs), and Forge fires EntityJoinLevelEvent for each with `loadedFromDisk() == false`, so a "fresh mobs only" guard does
not skip them. A handler that reads a position in a chunk that is not full yet (even the same chunk: `hasChunk` can be
true before the chunk is full, and `getHeight` then waits for it) asks the chunk system for a chunk only the waiting
server thread can finish.

**Rule.** A join handler only marks and queues (or adds goals, tags, attributes that read nothing). World reads go in a
later tick: queue the entity and handle it at `TickEvent.LevelTickEvent` END once `level.isLoaded(pos)`, with a
persistent-data mark so an entity saved before its turn is handled after it loads. Model: `UndeadClothes` (mark
`creativeatmosphere:dress_pending`, `onLevelTick`) and `FallingLayers.queue` / `onLevelTick`.

**Audit 2026-12-13.** Join handlers that read the world: only UndeadClothes (fixed). Creative Compat's SquidsAndWhales
only adds AI goals (safe). Check new handlers with
`grep -rln EntityJoinLevelEvent development/*/src/main/java | xargs grep -ln "getBiome\|SeasonTypes\|getHeight\|getBlockState"`.

**Telling a hang from a slow command** in a scratch run: a long `cdevtest tickwarp` also leaves the log silent. Take
two thread dumps a few seconds apart: a warp shows the server thread RUNNABLE in different tick code each time; the
deadlock shows the same parked `getChunk` stack. Related: [lc-map-trade-locate-hang](lc-map-trade-locate-hang.md)
(another EntityJoinLevelEvent timing gotcha).
