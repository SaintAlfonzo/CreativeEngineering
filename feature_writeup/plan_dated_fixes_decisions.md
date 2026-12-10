<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes: open decisions

**Type:** decisions doc for [plan_dated_fixes.md](plan_dated_fixes.md). Only questions still waiting on the owner.

Answer by id in chat ("DF1 rec, DF3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an
agent proposal.

## Open (2026-12-10)

- **DF33** Crop seasons audit (`crops #65`): [crop_season_review.csv](crop_season_review.csv) lists every crop's
  season type against its wild rule and real-world season: 12 mismatches, 11 minor, 4 untyped. Which to change?
  Rec: the 12 `mismatch` rows as their `proposal` column says (pumpkin autumn_fruit; tomato, corn, zucchini warm_dry;
  vanilla, lemon, orange warm_wet; cranberry cold; peach temperate; fig warm_dry; kiwi and sugar cane by their wild
  rule), the 4 `missing` rows typed, the `minor` rows left as they are. Alt: pick rows by name.
- **DF34** Courier Spawn Point final recipe (`mod-integration #9`; today a chest surrounded by 8 trapdoors of any kind,
  [farming_for_blockheads.md](farming_for_blockheads.md)). Rec: keep it as the final recipe. Alt: name another one.
  Its final texture (`mod-integration #8`) also waits on your art or tool source pick.

## For you to do

- `process #11`: run `/dumpall` in your game; three tests compare against a list from 2026-11-17.
- Looks in game: section 3.2 of the plan.

## Asked in another doc

Only the owner looks B-1 to B-8 in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md) are open there; REL-1, R4-3 to R4-6,
SR-D3, SR-D4, CR-D3, T-OJ6 and CR-D2 are answered (2026-12-05) and no longer listed in it.
