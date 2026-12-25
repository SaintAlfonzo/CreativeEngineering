# /reload memory: what a startup closure keeps

Startup scripts load once and stay for the whole session. Server scripts load again on every `/reload`. A startup object
that holds anything of a server script (an event, an item list, a function) keeps that whole load alive.

- **Rhino closures keep every variable of the function they are made in**, used or not. An arrow function made inside
  `Object.keys(x).forEach(key => { var value = x[key]; ... })` keeps `value`, even when it reads only `key`.
- **The case found 2026-12-25** (performance-and-server #48): `global.NCH.forPack` made one getter per field in such a loop.
  One field held the last recipe event, so each `/reload` kept the event before it, which kept the one before that: about
  410 MB per reload.
- **Rules.** Make getters and wrappers through a small maker function that receives only what they need (`call(value)`,
  `read(key)` in `neoCraftHelper.js`). To remember "already done for this event", store `e.hashCode()`, never `e`.
- **How to check.** `SQ-RLD-01` (`tools/scratch_query/batches/r1225/perf_server.qb`): heap after a full collection, over
  several reloads, may not climb by 50 MB per reload.
