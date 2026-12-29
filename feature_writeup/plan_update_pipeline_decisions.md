# Update pipeline: open decisions

**Type:** decisions doc for [plan_update_pipeline.md](plan_update_pipeline.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D21 to D36 are answered (R33 to R50). Open, for the [small test pack](plan_update_pipeline.md):

- **D37 Where the test server runs.** (a, rec) A new folder on this machine. (b) Another machine or a rented host.
  Answer:
- **D38 Signing key for the test.** (a, rec) A throwaway key (`--home ~/ce_publish_test`); the real key and its version
  journal stay unused. (b) The real key.
  Answer:
