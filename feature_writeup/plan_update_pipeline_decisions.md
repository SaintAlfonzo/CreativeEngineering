# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D49 are answered (R33 to R52, R56, R67, R71 to R79). Open: server updates, designed in
[design_server_updates.md](design_server_updates.md). D50 shapes the first build step.

- **D50 Who hands the pack to players?** A player's game asks for "the pack" at every join, on an old server too, and takes
  whatever is at the address it is given; it never asks for a version. (a, rec, changed 2026-12-29) The game server: the
  launcher downloads the signed pack from the one GitHub site, keeps the current and the previous version, and hands
  players the one the server runs. One GitHub address, no token. Costs one more open port and the server's upload: about
  51 MB for a new player, only changed files after that; other authors' mods still come from Modrinth and CurseForge.
  (b) GitHub, with a second address from a free GitHub organization; the server names the matching one. (c) GitHub, with
  one address: players who join before the server has updated cannot play, and after a rollback the owner publishes again.
  (d) GitHub, with a token on the server that switches the version.
  Answer:
