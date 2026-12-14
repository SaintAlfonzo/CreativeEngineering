# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D6** (`releases #5`): what runs the donor fetch for players. Rec: our own mod runs it at first launch, after checking
  CurseForge's rules on runtime downloads. Alt: players run the script once by hand; players add it as an ATLauncher
  pre-launch command. Answer:
- **D9** (`releases #5`): how a client learns it is out of date. Rec: the server sends its pack version on join; an older
  client is disconnected with a "close and update" screen. Alt: the client asks CurseForge on the title screen (needs a
  CurseForge API key inside the mod); rely on ATLauncher's own Play prompt only. Answer:
- **D10** (`releases #5`): who fetches donor jars. Rec: our mod at game start (no script, no restart). Alt: the
  standalone script, run by hand after each install or update. Answer:
