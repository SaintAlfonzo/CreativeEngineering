# /reload memory: what a startup closure keeps

Startup scripts load once and stay for the whole session. Server scripts load again on every `/reload`. A startup object
that holds anything of a server script (an event, an item list, a function) keeps that whole load alive.

- **Rhino closures keep every variable of the function they are made in**, used or not. An arrow function made inside
  `Object.keys(x).forEach(key => { var value = x[key]; ... })` keeps `value`, even when it reads only `key`.
- **The case found 2026-12-25** (performance-and-server #48): `global.NCH.forPack` made one getter per field in such a loop.
  One field held the last recipe event, so each `/reload` kept the event before it, which kept the one before that: about
  410 MB per reload.
- **An object literal keeps the load it was made in.** Rhino's objects hold the context of the script run that made them, even
  when empty. `global.CD._foodIds` was made with `{}` at the first call, which comes from a server script, so the first load
  after boot stayed for good (490 MB, once); the tables per file in `global.CD._gen` did the same. Make such tables at the top level of the startup script.
- **Single player has two holders of its own** (2026-12-25). KubeJS keeps the last load per thread (`ScriptManager.CURRENT_CONTEXT`):
  the world opens on the render thread, `/reload` runs on the server thread, so the first load stayed (430 MB, once). Creative
  Common's `ScriptContextRelease` gives that slot to the client scripts on join. Konkrete keeps the last opened screen after it
  closes; a JEI recipe page holds the old recipe manager, and its KubeJS recipes hold their scripts. Creative Compat's
  `KonkreteLastScreen` clears a closed screen when recipes update.
  Open: with both in, one old load still stays after the first `/reload` (CQ-RLD-02: Context 3, 4, 4, 4; no growth after it).
- **Rules.** Make getters and wrappers through a small maker function that receives only what they need (`call(value)`,
  `read(key)` in `neoCraftHelper.js`). To remember "already done for this event", store `e.hashCode()`, never `e`.
- **How to check.** `SQ-RLD-01` (`tools/scratch_query/batches/r1225/perf_server.qb`): heap after a full collection, over
  several reloads, may not climb by 50 MB per reload. To name a holder: `reload_heap.sh dump FILE` on the running game,
  stop it, then `java -Xmx7g tools/scratch_query/HeapPath.java FILE dev.latvian.mods.rhino.Context`; a pack server has two
  contexts to keep (startup and the current server load), a client three (client scripts too), every other one is a leak; `-all ADDRESS` then lists every `global` key that
  leads to it.
- **A client's dump is about 9 GB and the trace needs 7 GB more.** On this laptop (15 GB) that made systemd-oomd stop the owner's
  editor twice (2026-12-25), because the trace ran inside the editor's process group. Run it, builds and games in a group of
  their own: `systemd-run --user --scope -p MemoryMax=9G java -Xmx6g ...`; delete the dump right after.
