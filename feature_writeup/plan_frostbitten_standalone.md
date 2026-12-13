<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport standalone plan (2026-12-12)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of making Frostbitten Backport publishable on
its own; any agent working on it adds to it. Row status and row text stay in `todo.csv`: link row ids. What the mod
does: [frostbitten_backport.md](frostbitten_backport.md).

Rows: `python3 tools/todo.py find "" --plan plan_frostbitten_standalone.md --open`. Open decisions:
[plan_frostbitten_standalone_decisions.md](plan_frostbitten_standalone_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "built with the minimum 26.4 content as donor jar/assets obtained from mojang ... a full game download, extraction, and deletion of unneeded data on first install" | The client gets textures, sounds and models at first launch (installed 26.4 jar first, else Mojang's download); the jar ships none | 2026-12-12 | chat |
| R2 | Scope of the download | Assets only; converted worldgen, loot and tag JSON keep shipping as data; the server never downloads | 2026-12-12 | AskUserQuestion |
| R3 | Download impossible | Warn and keep going (missing textures, silent sounds), retry next launch, config key for a local jar | 2026-12-12 | AskUserQuestion |
| R4 | "add the vanilla recipes for the items and blocks to the jar, and only use the pack helper for anything that differs" | 26.4 recipes as jar JSON; ice ball recipe and hammering (not in 26.4) in a pack script | 2026-12-12 | chat |
| R5 | "extend this to the freezing brewing recipes" | Jar registers the 26.4 brews; no pack difference, so the pack copy goes | 2026-12-12 | chat |
| R6 | "the freezing rename is fine" | The pack keeps renaming Freezing to Frost; no change | 2026-12-12 | chat |
| R7 | "build the vanilla baby frostbitten in the jar, the baby mods jar shouldnt change anything" | Jar renders the baby; Baby Mobs drops its Frostbitten kit | 2026-12-12 | chat |
| R8 | "the current code is all public, use the repo link for all jars currently" | Repo link in every in-tree jar's mods.toml; ports keep upstream displayURL (agent default, unconfirmed) | 2026-12-12 | chat |
| R9 | "drop any pack comments in the jar" | Every file under development/frostbittenBackport | 2026-12-12 | chat |
| R10 | Ice caves default | Stays on (26.4) in the jar, tested in the standalone flow; pack config keeps it off | 2026-12-12 | AskUserQuestion |
| R12 | "use 26.4 defaults for the collar" | Jar icicle base defaults are 26.4's (every column); the pack config keeps 4 and 2/3 | 2026-12-12 | chat |
| R13 | Listing icon: "use 2" | Isometric Frostbitten head (22 px per texel) on 2x2 Packed Ice Bricks (26.4), Powder Snow frost scaled to 64x64 with scale_tex.py; listing only, untracked | 2026-12-12 | chat |
| R11 | "build a scratch testing flow, client and server, that tests the features of this jar" | Standalone jar set only (Forge + Frostbitten Backport), run unattended once built | 2026-12-12 | AskUserQuestion |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `creative-split #13`, `#14` | agent | 2026-12-12 | none (metadata, comments) | none |
| 2 | `creative-split #10`, `#11`, `#12` | agent | 2026-12-12 | not run | install waits for another session's scratch run |
| 3 | `creative-split #9` | agent | 2026-12-12 | FBB-H04 pass; not run in game | same |
| 4 | `creative-split #15` | agent | flow written | not run | pinned by the owner 2026-12-12; runs when asked |

## Running changes

- 2026-12-12: plan and rows written from the owner's rulings (intake).
- 2026-12-12: rows #9 to #14 built (jar 254 KB, no Mojang files; 275-file asset manifest pinned to the 26.4 release;
  FBB-H04 pass; one real download 8 s); Creative Brewing and Creative Worldgen built for #11 and #12. Flow for #15
  written by a subagent (tools/scratch_query/batches/r1212fbb/, modset fbb_standalone): 17 server and 8 client rows,
  lint clean. The icicle base defaults of the jar became 26.4's (confirmed, R12; pack values kept in config).
- 2026-12-12 17:20: test run pinned by the owner before it started (`creative-split #15` Pinned); the wait for the
  r1212w5 runner claim stopped. Rows #9 to #12 stay Testing until the run.
- 2026-12-12: history rewrite (`creative-split #17`, owner go-ahead in chat): the 274 Minecraft 26.4 files (the jar's
  former assets and `cold_sweat/mc264_rc1/`) removed from every agent_staging commit since 2026-12-05 with
  `git filter-repo --invert-paths --refs <parent of 63eca42f6>..agent_staging`; 289 commits got new ids, tip tree
  unchanged, main and tags untouched, force-pushed with a lease (old tip a31c1ccc7, new 91c76ed78). Old ids cited in
  docs resolve through [history_rewrite_2026-12-12.csv](history_rewrite_2026-12-12.csv). FBB-H04 now reads its
  reference from an untracked copy (`frostbittenbackport_assets/reference/`). Not removable by us: GitHub's read-only
  `refs/pull/*` still reach the old objects (a full purge needs GitHub support), and the local reflog keeps them until
  it expires.
