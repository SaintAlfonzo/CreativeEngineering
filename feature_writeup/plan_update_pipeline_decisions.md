# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D38 are answered (R33 to R52). Open, due after the delivery test succeeds (R54):

- **D39 Downloads for whitelisted players only.** AutoModpack's download check (`[secrets] validate = true`) works only
  when the game server serves the files; files on GitHub Pages are open to anyone with the address (R34). (a, rec) The
  server hosts the pack itself with the check on; first find out from the source whether it can serve a pack signed on
  the owner's machine (R21, R33). (b) Keep GitHub Pages; only joining the game is restricted by the whitelist.
  Answer:
