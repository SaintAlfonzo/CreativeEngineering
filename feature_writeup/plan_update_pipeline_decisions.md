# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D43, D46, D47 and D49 are answered (R33 to R52, R56, R67, R71 to R76). Open: server updates, designed in
[design_server_updates.md](design_server_updates.md). D50 shapes the first build step.

- **D44 AutoModpack on the server.** (a, rec) Updates carry the jar; `automodpack/server.toml`, whitelist and online mode
  are set once at setup and left alone, except
  the one line that names the pack address. (b) Updates overwrite those settings too.
  Answer:
- **D45 What may a scheduled check do?** (a, rec) Install by itself: warn players, count down 10 minutes, update. (b) Only
  when nobody is online, otherwise tell admins. (c) Only tell admins, who run the command.
  Answer:
- **D48 How long are update backups kept?** (a, rec) The newest 5 and everything under 30 days, in their own folder, outside
  Simple Backups' 25 GB. (b) The newest 3 only. For scale: the largest test world here is 7.3 GB before compression.
  Answer:
- **D50 The second public address.** The server chooses the version by naming one of two addresses (design 3.3); AutoModpack
  needs each at the root of a host name, and a GitHub account has one. (a, rec) A free GitHub organization, created by the
  owner, with its own Pages site: everything stays on GitHub, no token on the server. (b) One site and a GitHub token on
  the server that may only start the job that switches the version; the token has to be kept and renewed. (c) The game
  server sends the 51 MB itself; no second address, but one more open port and its own upload speed.
  Answer:
