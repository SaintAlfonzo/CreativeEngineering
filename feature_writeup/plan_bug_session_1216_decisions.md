<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Bug session 2026-12-16: open decisions

**Type:** decisions doc for [plan_bug_session_1216.md](plan_bug_session_1216.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No open questions (2026-12-16): the questions of the planning session are R1 to R13 in the plan.

Unattended run 2026-12-16: anything that comes up is added here as "(agent default, date)".

## Agent defaults of steps 1 and 2 (agent default, 2026-12-16)

Taken to keep going; each stands unless the owner says otherwise.

- **A7** (agent default, 2026-12-16): the live config files win over the backups. Reason: every key both sides have is
  equal, keys only the backups had moved to Creative Atmosphere with the same values, and the live files have newer keys.
  The five older copies under `configs_edited/root_config/config/` are removed.
- **A9** (agent default, 2026-12-16): the two Immersive Weathering growths get `block_tick`. Reason: that is what they run on
  today (the unknown value drops the whole list to the default); rain or snow would stop the fire one.
- **A10** (agent default, 2026-12-16): the bumpy filter shares its sister filter's pool at the same 20%, so a chest holds at
  most one of the two (about 18% each). Reason: no extra filters per chest.
- **A10, A11** (agent default, 2026-12-16): the Exposure and Tempad ports get a new build number (`-05`, `-02`).
- **A15** (agent default, 2026-12-16): all 143 recipes that fail to load are switched off, not only the 51 and 41 the plan
  counts. Reason: every one names an item that is gone.
- **B2** (agent default, 2026-12-16): the Rose Gold hoe keeps hitting for 1. Reason: it takes the better of both, and gold's
  hoe hits for 1, copper's now for 0.5. Delightful's copper knife follows the copper tools (level 1, 180 uses, speed 5.0,
  enchantability 9; damage stays 3). Create: Things and Misc's copper knife is a sword and keeps its values.
- **B5** (agent default, 2026-12-16): every hidden part of a compound effect leaves the inventory list, not only Phantom
  Bane. Reason: the same rule already hides them on the HUD.
- **B6** (agent default, 2026-12-16): Armor Trims' own JEI recipe call is canceled, so its untrimming text page is not
  shown. Reason: that call crashes, and the crash drops the mod's pages from the second JEI start on.

## Agent defaults of step 5 (agent default, 2026-12-17)

Taken to keep going; each stands unless the owner says otherwise.

- **End gravity (CA-31), who** (agent default, 2026-12-17): half gravity in the End holds for creative players and bosses too. Two
  exceptions keep Overworld gravity: Create's diving boots (Create: Gravity already exempts them) and gliding on an elytra.
- **End gravity (CA-31), falls** (agent default, 2026-12-17): the fall height itself counts half in the End, for mobs with their own fall
  rule (horses, goats, foxes) and boats too. Reason: changing the damage instead would miss them.
- **End gravity (CA-31), jumps** (agent default, 2026-12-17): a standing jump reaches about 2.2 blocks, a crouching one 1.2 as in the
  Overworld. `[gravity] crouchJump = false` turns the crouch rule off.
- **Ruling R14** (agent default, 2026-12-17): "tropical" is every `warm wet` biome, and swamps exclude the cold ones (ice marsh).
  Every chunk of these biomes rolls one patch of 64 tries; it still needs water beside the ground.
- **Ruling R15** (agent default, 2026-12-17): on cave floors with stone each of the four colony kinds rolls 1 in 120 chunks at a
  quarter of the old size; on the moss of lush caves 1 in 15 chunks with 12 spots, in place of grass and moss carpet.
- **Ruling R16** (agent default, 2026-12-17): rooted dirt patches roll 1 in 24 chunks outside lush caves, 2 to 4 blocks in radius,
  a quarter of the patch under mushrooms.
- **Ruling R17** (agent default, 2026-12-17): lush caves try 20 spots for wild cave carrots in every chunk, Y 44 at most.
- **Ruling R20** (agent default, 2026-12-17): the 250 blocks are a config value, `[worldgen] waystoneDistance`. Waystones' list of
  placed waystones is cleared when a world closes, so one world no longer thins out the waystones of the next.
- **CQ-FX-03** (agent default, 2026-12-17): while a Trinket Case is open, its own number key does nothing over any slot,
  not only over the case's slots.
- **jei-coverage #43** (agent default, 2026-12-17): the fix is in our Miner's Delight port (the class names Central Kitchen
  looks for), not a skip of its plugin part. Reason: every page stays, and it also brings back Central Kitchen's ponder
  scenes and stops a crash of the Miner's Cooking Guide.
