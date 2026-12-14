# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.



- **D11** (`releases #6`): which player files the server stores. Rec: `options.txt` (keybinds, video, resolution, sounds) plus
  the client config files `CONFIG_CLASSES` marks as player settings. Alt: options.txt only; everything under config/ the
  player changed. Answer:
- **D12** (`releases #6`): how storing and restoring is triggered. Rec: the client offers it on join with one confirmation
  ("Save your settings on this server?"), saves again on each later join, and restores automatically after an update
  or fresh install with one confirmation screen, then asks to restart. Alt: commands only (`/settings save`,
  `/settings restore`); fully automatic, no prompts. Answer:
