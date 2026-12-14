<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport standalone: open decisions

**Type:** decisions doc for [plan_frostbitten_standalone.md](plan_frostbitten_standalone.md). Only questions still
waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

The intake questions were all answered (plan, Owner rulings). Below are the standalone build questions from
[design_standalone_gradle.md](design_standalone_gradle.md) (`creative-split #18`).

- **D1**: which build route? Rec: split the shared plugin into a base part and a pack part, plus a small export script
  (about 1.25 to 1.5 sessions for Frostbitten Backport and the other Forge-only mods). Alt: export script with its own
  template (about 0.75 session, can drift from the pack's build); stop at the study. Answer:
- **D2**: build stamp in standalone jars. Rec: drop it. Alt: compute it from the export repo's git. Answer:
- **D3**: where exports live. Rec: generated on demand into an untracked folder; you push. Alt: a public repo per mod.
  Answer:
- **D4**: export history. Rec: a fresh commit per export. Alt: `git subtree split` (carries pack comments, against R9).
  Answer:
- **D5** (only for mods with outside dependencies): where they are fetched from. Rec: Modrinth maven. Alt: CurseMaven.
  Answer:
- **D6**: extras in an export. Rec: README, `.gitignore`, issue link. Answer:
