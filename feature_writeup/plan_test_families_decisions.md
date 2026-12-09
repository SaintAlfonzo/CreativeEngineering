# Test families: open decisions

**Type:** decisions doc for [plan_test_families.md](plan_test_families.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D5** (`generators-and-tests #55`): SQ-MND-59 tests the copper cup family, removed with `dishes/meals #53`. Rec:
  turn it into an absence check (no cup ids, no recipes). Alt: retire the row. Answer:
- **D6** (`generators-and-tests #55`): Cozy's Improved Cats `bedRevivalEnabled` is false in the config and its
  configs_edited copy, while decision D10 says bed revival is on; SQ-CIC-02's lava half fails until they agree. Rec: set
  it true to match D10. Alt: D10 changes to off and the row expects no revival. Answer:
- **D7** (`generators-and-tests #55`): SQ-WG30-C02 pregen is 1000 blocks (DF13) but its census radius is 96 chunks
  (1,536 blocks), and the last run had too few settlement slots to judge. Rec: pregen 1,536 blocks to cover the census.
  Alt: census 64 chunks inside the 1000-block pregen. Answer:
- **D8** (`generators-and-tests #55`): Exposure test EX-18 says remote control of a camera stand works to 100 blocks;
  the code ends control at interaction range and uses 100 blocks only for shots (CQ-EX-05). Rec: the code is intended;
  fix the writeup test. Alt: the 100 blocks is intended, a product bug. Answer:
