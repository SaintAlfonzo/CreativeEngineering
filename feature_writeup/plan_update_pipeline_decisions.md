# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D39 are answered (R33 to R52, R56). Open: the design of server updates (R58). Nothing is built until these are
answered; none of them blocks the signing and invite tests.

- **D40 How an update reaches the server.** (a, rec) Settle it once the host is chosen (R38), and keep copying the
  payload by hand until then: a rented panel may only offer file upload, an own machine also SSH. (b) This machine
  pushes over SSH; needs a login on the server. (c) The server downloads it itself; server-only files would then need a
  place that is not public.
  Answer:
- **D41 Order of an update.** Players' games update at start, so a player pack that is live before the server is ready
  locks them out until it is. (a, rec) Stop the server, apply its update, publish the player pack, wait the 10 minutes
  GitHub keeps old copies, start the server. (b) Publish first; shorter downtime, but joins fail in between.
  Answer:
- **D42 Is the server's update signed too?** (a, rec) Yes, with the same key: the apply script refuses a payload whose
  signed file list does not match. (b) No, the checksums in the payload are enough.
  Answer:
- **D43 Way back after a bad update.** (a, rec) The apply script copies world, configs and mods aside first and can put
  them back; everything played since is lost then. (b) Only mods and configs; the world stays, though removed blocks
  are gone from it. (c) No copy, the owner's own backups are enough.
  Answer:
- **D44 AutoModpack on the server.** (a, rec) The payload carries the jar, so its version moves with the pack;
  `automodpack/server.toml`, whitelist and online mode are set once at server setup and updates leave them alone.
  (b) The payload carries and overwrites the settings too.
  Answer:
