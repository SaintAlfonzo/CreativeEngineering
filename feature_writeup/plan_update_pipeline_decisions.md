# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D6** (`releases #5`): what runs the donor fetch for players. Rec: our own mod runs it at first launch, after checking
  CurseForge's rules on runtime downloads. Alt: players run the script once by hand; players add it as an ATLauncher
  pre-launch command. Answer:
- **D7** (`releases #5`): server updates. No launcher route exists. Rec: keep `apply.sh` payloads for our server, and ship
  a CurseForge server pack (Additional File) for other hosts. Alt: a ServerStarter config in the server pack. Answer:
- **D8** (`releases #5`): the CurseForge page of Vinery `letsdo-vinery-forge-1.3.10.jar` (sha1
  fbbd4ae7c10a9d0aa13819e09b70167f3b4ff81c); the agent checks the hash. Answer:
