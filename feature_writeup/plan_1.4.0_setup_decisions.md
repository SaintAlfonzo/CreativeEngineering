<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 setup: open decisions

**Type:** decisions doc for [plan_1.4.0_setup.md](plan_1.4.0_setup.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

The planning questions are rulings S1 to S26 in the plan. The run adds its new questions here.

## Questions

**Q5. Distant Horizons threads: 3 or 1?** `config/DistantHorizons.toml` ships `numberOfThreads = 3` since the 1.3.0 commit (2026-12-02);
[perf.md](perf.md) and the backup copy in `configs_edited/` still say 1, the value picked on 2026-10-27 for less load. Measured on an idle server
with 3 threads: 4.9 ms per tick (limit 5.5), server generation is off, so the value matters mostly for players' own machines: 3 builds the far
view faster, 1 leaves more of the processor to the game. Default until answered: 3 stays, nothing changed.

Answer: determine later, keep 3 for now (owner, 2026-12-26). Now 2, until the comparison in [plan_dh_threads.md](plan_dh_threads.md) is run
(owner, 2026-12-27).
