# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D49 are answered (R33 to R52, R56, R67, R71 to R79). Open: server updates, designed in
[design_server_updates.md](design_server_updates.md). D50 shapes the first build step.

- **D50 The second public address.** The server chooses the version by naming one of two addresses (design 3.3); AutoModpack
  needs each at the root of a host name, and a GitHub account has one. (a, rec) A free GitHub organization, created by the
  owner, with its own Pages site: everything stays on GitHub, no token on the server. (b) One site and a GitHub token on
  the server that may only start the job that switches the version; the token has to be kept and renewed. (c) The game
  server sends the 51 MB itself; no second address, but one more open port and its own upload speed.
  (d) One address and nothing else: the new version replaces the old one at publishing. Players who join before the server
  has updated get the wrong version and cannot play, and after a rollback the owner has to publish the old version again,
  with the password. Works if the owner always publishes and updates the server in one go.
  Answer:
