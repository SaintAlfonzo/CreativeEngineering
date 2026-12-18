<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Bug session 2026-12-16: open decisions

**Type:** decisions doc for [plan_bug_session_1216.md](plan_bug_session_1216.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

The questions of the planning session are R1 to R13 in the plan.

## Open

- **D1, Nether loot** (2026-12-17): mobs in the Nether drop no loot and no XP. `config/pdgamerules-common.toml` still holds the
  example that Per-Dimension Game Rules ships as its default (`doMobLoot` off in the Nether); no ruling or doc asks for it.
  Turn loot on there? Rec: yes (patch ready, not applied: `tools/scratch_query/batches/r1217/step4_nether_loot_held.patch`).
  Alt: keep it off; then conversions in the Visceral Heap leave no drops either. Answer:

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
- **Ruling R17** (agent default, 2026-12-17): lush caves try 60 spots for wild cave carrots in every chunk, Y 44 at most
  (first 20; r1217b measured 2.7 times the rate of other caves per open floor block, 60 gives 4.7 times, r1217br).
- **Ruling R20** (agent default, 2026-12-17): the 250 blocks are a config value, `[worldgen] waystoneDistance`. Waystones' list of
  placed waystones is cleared when a world closes, so one world no longer thins out the waystones of the next.
- **CQ-FX-03** (agent default, 2026-12-17): while a Trinket Case is open, its own number key does nothing over any slot,
  not only over the case's slots.
- **jei-coverage #43** (agent default, 2026-12-17): the fix is in our Miner's Delight port (the class names Central Kitchen
  looks for), not a skip of its plugin part. Reason: every page stays, and it also brings back Central Kitchen's ponder
  scenes and stops a crash of the Miner's Cooking Guide.

## Agent defaults of step 4 (agent default, 2026-12-17)

Taken to keep going; each stands unless the owner says otherwise.

- **C3, `blockrunner #26`** (agent default, 2026-12-17): the rule of SRM-08 and CS-109 stays: a pile of at most one block
  stops a fall on its top, with full damage, for players and mobs. Only the test asked for less. Alternative: such a pile lets
  you sink to the walk height and takes 25% (4 layers) to 50% (8 layers) off the damage.
- **C4, `tooling/scratch-1115-follow-ups #23`** (agent default, 2026-12-17): a sunk mob no longer hops on the spot; it still
  climbs out when it walks into the side of a pile.
- **C6, `gameplay/tnt-and-portal #3`** (agent default, 2026-12-17): when TNT bursts on the ground, the pieces aimed down fly up at
  the same angle instead. Reason: they hit the ground within two ticks, so about a quarter of the burst was lost.
- **C9, `biomes #23`** (agent default, 2026-12-17): a snow drift no longer digs the shore block beside open water; snow may
  still lie on top of it, unless water stands beside that layer too.
- **C10, `performance-and-server #40`** (agent default, 2026-12-17): only players skip collisions with chunks that are not
  generated yet. Mobs, boats and minecarts the server moves still wait, and so does a player at a portal. Reason: they could sink
  into land that is not there yet.
- **`mod-integration #38`** (agent default, 2026-12-17): a player who logs out while bleeding and bleeds out after the login gets a plain
  death message ("died"), because NuMa Revive does not save who hit them.
- **A15, Dramatic Doors** (agent default, 2026-12-17): the recipes of doors whose base door is not in the pack are dropped in code;
  the short blossom door is cut from Quark's blossom door (the mod names a door that does not exist).

## Agent defaults of the client fixes (agent default, 2026-12-17)

Taken to keep going; each stands unless the owner says otherwise.

- **Frostbitten Backport without its 26.4 assets** (agent default, 2026-12-17): only the freezing particle gets a stand-in (vanilla's
  small round puffs). Textures, models and sounds stay missing until the download works, as the chat line says.
- **Pancake plates** (agent default, 2026-12-17): up to six pancakes read "4 / 6", a higher stack "8 / 12". Alternative: always
  "n / 12", which reads as half empty on a freshly placed plate.
- **Lunchbox pages in JEI** (agent default, 2026-12-17): the looks get one Smithing page per box and look (22 pages), since JEI's
  Smithing page shows one result. Dye and soap cycle on crafting pages.
- **CQ-GR-50, rocket takeoff with elytra** (agent default, 2026-12-17): Quark's Better Elytra Rocket stays on, so any elytra takes off
  from any ground, also from one glass block. Writeup and test now say so; Easy Elytra Takeoff's ground rule only counts for
  gear Forge does not see as an elytra.
- **C5, air brake (`gear-tuning #10`)** (agent default, 2026-12-17): no change. The climb was measured while the rocket still pushed; a running
  rocket beats the brake, and after it ends the brake stops the climb (4.5 blocks of momentum). To make the brake win against a rocket, raise
  `[air_brake] upwardDecelerationPerTick` (0.05).
- **C10, the player's tick** (agent default, 2026-12-17): while the land at a player's feet is still generating, the server pauses that
  player's tick (hunger, effects, temperature, damage over time) as the client does. Away from that nothing changes. Each part has a switch
  in `creativecompat-common.toml` `[mixins]`.

## Agent defaults of the unattended run r1218 (agent default, 2026-12-18)

Taken to keep going; each stands unless the owner says otherwise.

- **R21, `mob-and-block-tweaks #16`** (agent default, 2026-12-18): `config/pdgamerules-common.toml` keeps one line, Nether
  `doMobLoot = "true"` (the vanilla value), in place of the example. Reason: Kiwi writes the mod's built-in example (Nether
  loot off) back into a file without entries, and an empty `[rules]` table is saved as an empty file, so a cleared file brings
  the example back from the second start on. `doMobLoot` also covers XP from mobs.
