# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D40 are answered (R33 to R52, R56, R67). Open: server updates, designed in
[design_server_updates.md](design_server_updates.md). D41, D42 and D45 shape the first build steps.

- **D41 When do players get a new version?** Their games update at start; if the pack is live before the server has it,
  they cannot join until the server updates. (a, rec) The server makes it live itself once the new version runs, and takes
  it back after a rollback. Needs a GitHub token on the server that can only start a prepared job. (b) At publishing;
  no token, but players are locked out until the server's next check. (c) The owner makes it live by hand after each
  update.
  Answer:
- **D42 One signed source for both?** (a, rec) The server reads the same signed site as the players; the nine server-only
  files (launch script, performance tools) become public there, as they already are in this repository. (b) A separate
  signed server package as a GitHub release.
  Answer:
- **D43 A crash after players have joined.** Going back safely also means the world from before the update, so play since
  then is lost. (a, rec) By itself within 30 minutes of the start; later only by `/serverpack rollback`. The newer world
  is kept aside. (b) Files only, the world stays: no play lost, but blocks and items new in that version vanish from it.
  (c) Never by itself once someone has joined.
  Answer:
- **D44 AutoModpack on the server.** (a, rec) Updates carry the jar; `automodpack/server.toml`, whitelist and online mode
  are set once at setup and left alone. (b) Updates overwrite those settings too.
  Answer:
- **D45 What may a scheduled check do?** (a, rec) Install by itself: warn players, count down 10 minutes, update. (b) Only
  when nobody is online, otherwise tell admins. (c) Only tell admins, who run the command.
  Answer:
- **D46 Who lowers the load?** (a, rec) Our own guard with the game's view and simulation distance plus a list of commands.
  (b) Add ServerCore: more finely tuned, but it changes about 60 game classes, several in areas our mods change too.
  (c) Add Adaptive Performance Tweaks: limits items and spawns, no such changes, but players may notice fewer mobs.
  Answer:
- **D47 Who is kicked under load?** (a, rec) Nobody is singled out: joins close, idle players go, then everyone at the
  restart. (b) Also the newest arrivals, one at a time, before a restart. Admins are never kicked.
  Answer:
- **D48 How long are update backups kept?** (a, rec) The newest 5 and everything under 30 days, in their own folder, outside
  Simple Backups' 25 GB. (b) The newest 3 only. For scale: the largest test world here is 7.3 GB before compression.
  Answer:
- **D49 A changed mod that only allows browser downloads.** (a, rec) The check names the file; the owner drops it into a
  folder on the server and the update goes on. (b) Replace those mods over time so no update ever stops there.
  Answer:
