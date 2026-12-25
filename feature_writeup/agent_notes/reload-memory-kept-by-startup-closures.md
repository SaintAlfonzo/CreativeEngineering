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
- **Rules.** Make getters and wrappers through a small maker function that receives only what they need (`call(value)`,
  `read(key)` in `neoCraftHelper.js`). To remember "already done for this event", store `e.hashCode()`, never `e`.
- **How to check.** `SQ-RLD-01` (`tools/scratch_query/batches/r1225/perf_server.qb`): heap after a full collection, over
  several reloads, may not climb by 50 MB per reload. To name a holder: `reload_heap.sh dump FILE` on the running game,
  stop it, then `java -Xmx7g tools/scratch_query/HeapPath.java FILE dev.latvian.mods.rhino.Context`; a pack server has two
  contexts to keep (startup and the current server load), every other one is a leak; `-all ADDRESS` then lists every `global` key that
  leads to it.
