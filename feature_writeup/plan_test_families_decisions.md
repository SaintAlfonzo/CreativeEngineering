# Test families: open decisions

**Type:** decisions doc for [plan_test_families.md](plan_test_families.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D6** (`generators-and-tests #55`): Cozy's Improved Cats `bedRevivalEnabled` is false while cozy_cats decision D10
  says on. Answered 2026-12-08 "probably turned off because domestic innovation pet bed is used instead", but: the value
  has been false (the mod default) since the config was added; D1 says cats use the Cozy collar and skip DI's respawn,
  and that skip is not built (`largecontent/mod-additions #34`); `mod-integration #6` plans to merge the beds (DI bed
  becomes the cozy bed). Options: (a) DI beds handle cats: D1 and D10 change, value stays false, SQ-CIC-02, CIC-06 and
  CIC-09 expect DI revival; (b) keep D1 and D10: set true, build the D1 skip. Answer:
