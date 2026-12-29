# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D38 are answered (R33 to R52). Open, due after the delivery test succeeds (R54):

- **D39 Where players' files come from** (GitHub Pages compresses them and stock rc.11 rejects that; R54 wants
  whitelist-only downloads; owner prefers getting content from GitHub). (a, rec) The server fetches the pack from GitHub
  and serves it to whitelisted players with the stock jar; whether it can serve a pack signed on the owner's machine is
  unchecked. (b) A patched client jar that downloads from GitHub Pages directly; files are public to anyone with the
  address, and each AutoModpack update needs the patch again.
  Answer:
