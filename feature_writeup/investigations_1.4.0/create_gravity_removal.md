<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Create: Gravity: can the jar go? (2026-12-29)

**Type:** investigation for [plan_1.4.0_leftovers.md](../plan_1.4.0_leftovers.md). Read from the jar's bytecode and the pack's
source; nothing was built, removed or run in a game.

## 1. Verdict: remove after small tweaks

With the shipped config the mod does nothing a player can notice: the pack switches off its gravity, its fall rule and its
oxygen rule, and each has a replacement in Creative Atmosphere. **Do not just delete the jar:** two parts of the
replacement still hang on the mod being loaded.

1. **All 7 `LowGravity*` mixins load only when `create_gravity` is loaded** (`AtmosphereMixinPlugin`, `NEEDS_MOD` and
   `NEEDS_ALL`). Without the jar, dropped items, falling blocks, TNT, minecarts, XP orbs, arrows, thrown projectiles and
   boats would fall at full Overworld speed in the End while players and mobs keep half gravity.
2. **The diving boots exception reads the mod's tag** `create_gravity:anti_low_gravity_boots` (`EndGravity.BOOTS`). Without
   the jar the tag is empty and the boots stop giving Overworld gravity in the End.

Neither would crash or log an error. The fix is about 10 lines in Creative Atmosphere, whose own classes use no mod code.

## 2. What the jar does, and who does it now

Whole jar: 1 mixin, 1 event class, 1 player capability with a sync packet, a per-world config, 4 tags, 1 advancement and 5
texts. It has no items, blocks, fluids, recipes, commands, effects or attributes of its own, and nothing for Create
contraptions or non-living entities. All worlds here have its default config (`#minecraft:is_end;;`: gravity -80%, oxygen
factor 100).

| Feature of the jar | State in the pack | Replacement |
|---|---|---|
| Gravity of living things in listed biomes (transient modifier) | off everywhere, `CreateGravityFallMixin` | `EndGravity`, `[gravity] end` = 0.5 |
| Fall distance x0.925 a tick | off everywhere, same mixin | `EndFallMixin`: a block fallen counts as half |
| Exempt: `anti_low_gravity_boots` tag (Create's two diving boots) | **still read by our code** | gap 2; `#creativeatmosphere:diving/boots` has the same two items |
| Exempt: elytra gliding; bosses, creative and spectator players | off with the rule | gliding kept by `EndGravity`; the others have half gravity on purpose (CA-31) |
| Oxygen: air loss, tank use, 6 damage every 3 s | off where a `[void_air]` line covers the dimension (the End does) | `voidair/`: 45 s of air, then 2 damage every 3 s |
| Stops vanilla's air refill (its one mixin, `LivingEntity.baseTick`) | off, `CreateGravityOxygenMixin` | `VoidAirRefillMixin` |
| Tags `backtanks`, `diving_helmets` | read only by its oxygen rule | `VoidAirGear` asks Create itself |
| Action bar texts, death message; advancement for a banner in the End | never shown; the pack drops all advancements | void bubbles, Create's timer, own death messages |
| Runs for every living entity each tick | limited to the End by Common's `CreateGravityDimensionMixin` | not needed without the jar |

The only behavior lost is a fallback: with `[void_air] enabled = false` the mod's End oxygen rule comes back today; afterwards
the End would have no air rule at all.

## 3. Who depends on it

No other mod in `mods/` names it in `mods.toml`, classes or data. The pack's own:

| Place | What | On removal |
|---|---|---|
| Creative Atmosphere `AtmosphereMixinPlugin`, `EndGravity` | the two gaps above | must change |
| Creative Atmosphere `CreateGravityFall`, `-Oxygen`, `-ServerStart` mixins | patch the mod | skipped by the plugin; may stay |
| Creative Common `CreateGravityDimensionMixin`, `GravityDimensions`, `[perf] gravityLimitDimensions` / `gravityDimensions` | patch the mod | skipped; both keys do nothing |
| `mods.toml` of Atmosphere, Common, Compat; Common's `damage_tags` (`out_of_oxygen`) | optional dependency; a damage id | harmless |
| `kubejs/data/creativecompat/kubejs/tags/misctags.js`, lines 37 to 40 | fills two of its tags | delete, nothing reads them |
| `tools/test_void_air.sh` | wants `CreateGravityOxygenMixin` to find its target in `mods/` | fails until that check goes |
| `mod_sides.md`, `pack/manifest.json`, `pack/MODLIST.md` | mod lists | row out, regenerate |

No recipe, quest, loot table, item dictionary entry or loading tip uses it.

## 4. Saved worlds

No registered object, so **no swap entries**. Player data holds one leftover capability (`create_gravity:gravity_data`, a
damage counter; found in the player files of all four local worlds), which Forge drops at the next save. The gravity
modifier is transient and never saved: none in the player files or in 2190 End entity chunks. Each world keeps an unused
`serverconfig/create_gravity-server.toml`.

## 5. Steps

| # | Step | Size |
|---|---|---|
| 1 | `AtmosphereMixinPlugin`: drop the 6 `LowGravity*` rows from `NEEDS_MOD`; `LowGravityItemPhysicMixin` needs only `itemphysic` | 7 lines |
| 2 | `EndGravity.BOOTS` -> `creativeatmosphere:diving/boots` (filled by `heat_tags.js`, also used by the temperature rules) | 1 line |
| 3 | Comments that name the mod as the source of the rule (`LowGravity*`, `AtmosphereConfig`, `[void_air]` config text and its `configs_edited` copy) | text only |
| 4 | `misctags.js` lines out; `test_void_air.sh` check out | 5 lines |
| 5 | Build and install Creative Atmosphere, **then** take the jar out of `mods/` (client and server) in the same release | 1 jar |
| 6 | Mod lists, a changelog bullet, `void_air.md` (section 3, VOID-13), `creative_atmosphere.md` 1.1 | docs |
| 7 | Optional: delete the 4 `CreateGravity*` mixins, `GravityDimensions` and the two `[perf]` keys | about 200 lines, 2 jars; see question 1 |

Tests: one boot with no mixin error; a drop test in the End for items, sand, TNT, arrows, pearls and a boat (half pull, the
`SQ-CGE-08` method); SQ-ATM-28 (falls, diving boots); VOID-03 and VOID-05. SQ-ATM-70 and SQ-CGE-16 no longer apply.

## 6. Risks and gain

- **Order:** the jar out before step 1 ships gives the silent split of section 1.
- **Joining:** its network channel wants the same version on both sides, so an old client and a new server (or the reverse)
  should refuse each other until both are updated, as with other pack mods that check their channel.
- **MixinExtras** is bundled in the jar (0.3.5); Cozy's Improved Cats brings 0.5.4 on both sides, so nothing loses it.
- **Gain is small:** 198 KB less download, 1 mixin of its own and 4 of ours no longer applied, no event call per living
  entity per tick (outside the End already canceled at once; in the End it still builds a modifier object per entity per
  tick for nothing), no biome cache listener, no login packet. The main gain is one gravity system instead of two.

## 7. Open owner questions

1. **Keep the four `CreateGravity*` mixins in the published jars?** Keep (suggested): another pack that has both mods gets no
   doubled gravity or oxygen, at no cost here. Delete: less code, but the two rules would stack in such a pack.
2. **Is it fine that `[void_air] enabled = false` then means no End air rule at all?** Suggested: yes, that is what "off" says.
