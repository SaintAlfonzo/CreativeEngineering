# Pet respawn: open decisions

**Type:** decisions doc for [plan_pet_respawn.md](plan_pet_respawn.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D1** (`mod-integration #131`): the human scratchpad holds a note for a shared above-the-hotbar message handler with priorities,
  shipped in Creative Compat, for the diet and pet lines. Build the pet lines on that handler as part of this plan?
  Rec: yes. Alt: pet lines only share the diet lines' queue for now. Answer:
