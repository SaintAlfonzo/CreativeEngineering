# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D49 are answered (R33 to R52, R56, R67, R71 to R79). Open: server updates, designed in
[design_server_updates.md](design_server_updates.md). D50 shapes the first build step; D51 follows from D50 (a).

- **D50 How do players get the version their server runs?** GitHub can hold several versions, but AutoModpack always asks
  an address for `/head`, with no version or folder, so one address offers one version. (a, rec, changed 2026-12-29) Teach
  the client jar folders: the site keeps each version's signed list in `v/<version>/`, all versions share the files, and
  the server names the folder it runs. One GitHub site, no token, no upload or port on the server. About 25 lines in three
  classes of the jar we already patch; tried offline, works. Price: players stay on our patched jar until AutoModpack
  offers this itself, so R56's return to the official jar waits for that. (b) The game server hands the pack out; official
  jar possible, but one more port and about 51 MB upload per new player. (c) A second GitHub address from a free
  organization; official jar possible, two versions at most.
  Answer:
- **D51 How many versions stay on the site?** (a, rec) The newest 3; publishing removes older ones and the files only they
  used. (b) Only the current and the previous one.
  Answer:
