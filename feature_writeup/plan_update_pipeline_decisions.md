# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D38 are answered (R33 to R52). Open, due after the delivery test succeeds (R54):

- **D39 How players get the files** (GitHub Pages compresses them and stock rc.11 rejects that; files may be public,
  R55). (a, rec) Cloudflare Pages publishes the GitHub repository with compression off; stock jar; needs a free Cloudflare
  account; to be tested. (b) A patched client jar against GitHub Pages; the patch is redone at each AutoModpack update.
  (c) The game server serves the files; signing there unchecked.
  Answer:
