<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Void air: no air in the void

## 0. At a glance

Above the Nether roof, below the Overworld and everywhere in the End a survival player's air bar runs down; when it is
empty the player takes slow, lethal damage until there is something to breathe. A diving helmet with a filled backtank
supplies air; potions do not.

- **TODO row:** `misc-gameplay #7`; rulings L17, L18, L32 of [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md).
- **Files to open:** [voidair/](../development/creativeAtmosphere/src/main/java/com/SaintAlfonzo/creativeatmosphere/voidair/)
  (`VoidRules` numbers, `VoidAir` server rules, `VoidAirGear` Create gear, `client/VoidAirHud` bar), mixins
  `VoidAirRefillMixin`, `ServerPlayerDimensionMixin`, `CreateAirDisplayMixin`.
- **Knobs:** `config/creativeatmosphere-common.toml` `[void_air]` (section 3).
- **Art:** `textures/gui/void_bubble.png` and `void_bubble_popping.png` (rows in `texture_sources/sources.csv`).

## 1. Rules

| Where | No air | Air lasts | Then |
|---|---|---|---|
| Nether | feet at Y 128 or higher (on top of the roof) | 30 s | half a heart every 2 s (the wither rate) |
| Overworld | below the bottom, and the whole fall after it until the landing | 30 s | half a heart every 2 s |
| The End | everywhere, islands and End cities included | 45 s | 1 heart every 3 s |

- **End void damage** starts below Y 0 (vanilla: 64 blocks under the world), 2 hearts a hit as in vanilla. No instant kill.
- **Who:** players only. Creative, spectator and invulnerable players are exempt; so are test bots and fake players
  (`TestImmunity`).
- **Gear:** any Create diving helmet with any backtank Create breathes from, both worn; 1 unit of air a second as under
  water, the emptiest tank first. PneumaticCraft's helmet with the scuba upgrade and pressure: it refills the air bar
  itself once that is under half. Neither the helmet nor the tank alone is enough.
- **Effects do not protect:** Water Breathing, Conduit Power and Respiration change nothing. Foods, cans and
  items that add air on use still add their amount each time.
- **Water first:** with the eyes in water vanilla drowning runs alone, with the vanilla bar. It is the same air supply, so
  a breath half used in water is half used in the void.
- **Full air** on joining and on respawning in a place without air (not when joining under water).
- **Damage** ignores armor. Cold lowers it as it does all other damage (5 % chilly, 10 % cold, 60 % freezing;
  `TempEffects.onHurt`), and the End void damage too. Death messages: "ran out of air in the void", "... while fighting ...".

## 2. HUD

White void bubbles stand where the air bar is, counted and popping as vanilla's. Forge's own bar is canceled for that
frame, so there are never two. While a backtank supplies the air, Create's backtank timer shows as it does under water, and
the bubbles only while the bar is not full. No HUD mod of the pack replaces the air bar (ImmediatelyFast batches it,
Upgrade Aquatic draws its own only in water with a turtle helmet).

## 3. Config

| Key | Default | Meaning |
|---|---|---|
| `enabled` | true | off: no void air, vanilla End void, no air rule in the End at all |
| `rules` | the three lines of section 1 | `dimension; all / above Y / below Y / below bottom; seconds of air; damage in half hearts; seconds between damage`; the first line that covers the player counts; an unreadable line is logged and left out |
| `endVoidY` | 0 | the End's void damage starts below this height; -64 or lower = vanilla |

The mod Create: Gravity, whose End oxygen rule void air replaced, is removed from the pack; with it installed, the client
and the server refuse to start ([creative_atmosphere.md](creative_atmosphere.md)).

## 4. What it must not break, and how the code was checked

Read in the code or bytecode of the installed jars; not run in a game.

| Thing | Why it is safe |
|---|---|
| Dragon fight | only `ServerPlayer`s are touched; the damage source has no attacker, so nothing turns hostile and no kill is credited |
| End gateways, ender pearls | no teleport or entity hook. A real dimension change keeps vanilla's invulnerability: the flag is lifted for our hit only while Forgiving Void's own mark (`ForgivingVoidIsFalling`, read from `PlayerPersisted` / `BalmData`, Balm's storage) is set |
| Immersive Portals | dimension and height are read from the player every tick; no dimension event is needed, so walking through a portal switches at once |
| Overworld loop (Forgiving Void) | its mark keeps the "below" rule running until the landing; gliding or riding ends it. Without the lifted flag the falling player would be invulnerable |
| Existing air systems | vanilla's refill waits only where a rule covers the player (`increaseAirSupply`; bubble columns still give air); Create's underwater handler is untouched |
| Respawn, login | `PlayerRespawnEvent` and `PlayerLoggedInEvent` give full air |

The code is our own; nothing is copied from Void Above Nether.

## 5. Tests

Headless: `bash tools/test_void_air.sh` (rule lines, places, countdown, bubble counts, config copy, hooks into other jars).
`bash tools/test_loading_tips.sh` covers the two loading tips.

In game, in survival:

- [x] **VOID-01 Nether roof:** stand on the roof, no gear -> void bubbles run down in 30 s, then half a heart every 2 s to death; the message names the void. One block under the roof the bar refills. *2026-12-29 scratch server PASSED (r1229).*
- [x] **VOID-02 Overworld fall:** dig through the bottom and fall -> bubbles start below the world and go on after the return to the top, until the landing; then the air refills. *2026-12-30 scratch server PASSED (r1229).*
- [x] **VOID-03 End:** enter the End, no gear -> 45 s of bubbles on the island, then 1 heart every 3 s; the same in an End city. *2026-12-30 scratch server PASSED (r1229).*
- [x] **VOID-04 End void:** fall off an island -> no void damage above Y 0, 2 hearts a hit below it. *2026-12-30 scratch server PASSED (r1229).*
- [x] **VOID-05 Create gear:** diving helmet and filled backtank in the End -> no loss of air, Create's timer shows, the tank drops 1 a second; empty tank, or either piece alone -> bubbles run down. *2026-12-29 scratch server PASSED (r1229).*
- [ ] **VOID-06 PneumaticCraft:** pneumatic helmet with scuba upgrade and pressure in the End -> the bar drops to half, then refills from the pressure; no damage.
- [x] **VOID-07 Potions:** Water Breathing in the End -> no protection. *2026-12-29 scratch server PASSED (r1229).*
- [x] **VOID-08 Water:** put the head in water in the End -> the vanilla bar only, never two bars; back out -> void bubbles go on from the same air. *2026-12-29 scratch server PASSED (r1229).*
- [ ] **VOID-09 Exempt:** creative and spectator in the End -> no bar, no damage.
- [x] **VOID-10 Respawn and login:** die in the End with a respawn there, or relog with little air -> full air. *2026-12-29 scratch server PASSED (r1229).*
- [ ] **VOID-11 Travel:** pearl, End gateway and an Immersive Portals portal out of the End while out of air -> no damage or stuck bar after arrival.
- [ ] **VOID-12 Dragon fight:** fight the dragon with gear, then let the air run out -> dragon, crystals and exit portal behave as always.
- [x] **VOID-13 Off:** `enabled = false` -> no void air, and the End has no air rule at all. *2026-12-29 scratch server PASSED (r1229).*

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [ ] **VOID-14:** ([k_client.qb](../tools/scratch_query/batches/r1229/k_client.qb)) Void bubbles on the screen: running out in the End, with Create gear, under water, in creative. Expected: LOOK: as the look line says.
- [ ] **VOID-15:** ([p_pair.qb](../tools/scratch_query/batches/r1229/p_pair.qb)) Void bubbles on a dedicated server: they show in the End and are gone after leaving it. Expected: air under 260 on the server; LOOK: void bubbles in the End, none after it.
