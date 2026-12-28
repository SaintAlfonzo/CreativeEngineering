<!-- SPDX-License-Identifier: GPL-3.0-only -->
# MCA village ranks (started 2026-12-17)

Row `mob-and-block-tweaks #19`, for the villager trust rule (D114 in [plan_scratchpad_1214_decisions.md](../plan_scratchpad_1214_decisions.md), ruled Merchant).

**Determined from the MCA 7.5.20 jar (Rank enum, lang file):** six tiers, in order Outlaw, Peasant, Merchant, Noble, Mayor, Monarch.
`Rank` has `promote`, `degrade` and `fromName`. The lang file says Merchant is "your first rank in a village" (advancement text;
the pack drops advancements) and a newcomer starts as Peasant (see D114). The blueprint screen shows "You need a higher rank"
when a rank is too low, and Monarch is needed for the Change Profession command (D141).

**Not yet determined:** what promotes or demotes a player (reputation, taxes, population, buildings), per tier. The jar
is classes only; read the village and reputation code (decompile `net.mca.resources.Rank` users) and write one table row per tier here.

Merchant as the trust tier (D114) (owner confirmed 2026-12-17).
