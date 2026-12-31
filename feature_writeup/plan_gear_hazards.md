<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Doors, projectiles, gear and hazards plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_gear_hazards.md --open`. Open decisions:
[plan_gear_hazards_decisions.md](plan_gear_hazards_decisions.md). Version and update assignment: later (owner, 2026-12-30).

Dangers and defenses: what mobs can break into, what players shoot, wear and build for protection, and how they die.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "securitycraft block state rework should be investigated if security craft is used" | Investigate the block state rework while SecurityCraft is in the pack; replaces the 2026-12-22 drop on `mod-integration #117` | 2026-12-30 | chat 2026-12-30 |
| 3 | "the bleed out mod is a 1.4.1+ integration row" | Bleed-out stays `mod-integration #5` (1.4.1+); corpse thawing by others waits for it | 2026-12-30 | chat 2026-12-30 |
| 4 | "door breaking mechanic is extended to normal, but wooden doors simple open when broken down in normal or hard (block doesnt break)" | Door breaking also happens on Normal; on Normal and Hard a broken-down wooden door opens and the block stays | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 5 | "Frosted skeleton look" | An emptied frozen player corpse takes the frosted skeleton look and despawns like other corpses | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 6 | "Reinforce and lock" | A reinforced door resists being forced; a lock with a key keeps others from opening it | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| humanoid enemies break down doors by opening them in normal, require door rienforcement and add door locks to all doors | open | "by opening them in normal" read as: on Normal they open doors | `mob-and-block-tweaks #24` |
| securitycraft reiforcemnt: hopefully a block state, totally remove otherwise; dont dim, show in wthit and on break attempts | conflict | owner 2026-12-22 on `mod-integration #117`: "dropped; separate reinforced blocks stay" | `mob-and-block-tweaks #24` |
| securitycraft modules: tedious, count cost in original device craft and allow all functions on placements | open |  | `mob-and-block-tweaks #24` |
| test crossbow firework rockets, interaction with enchantments; more firework variety (impact, large blast, firey, concussive blind); rocket length tweaking; part of creative equipment | open |  | `archery #6` |
| crossbow dispensers: crafted as droppers with a bow slot; accepts bow or crossbow, enchantments apply to projectiles; hover describes accepted items and enchantments; power throws further, multishot 3; bows take damage per shot but dont break past 1 durability; accept guns, misfire and space for output downsides? | open | gun support marked as a question by you | `archery #6` |
| make items immune to explosions, identify few cases where this would be useful (immune to multiple blasts, or only some items blastproof with aggressive protection on anything valuable) | open | investigation first | `archery #6` |
| wear wooden, iron buckets on head: give defense, set bonuses (only show set bonus tooltip when equipped) | open | which set is not said | `gear-tuning #15` |
| add create: osha violations, or at least audit and replicate some of its damage | open | not installed | `misc-gameplay #26` |
| death to freezing leaves corps vertically frozen in place; frost overlay; capture arm/leg/head positions and set corpse articulation the same | clear | frozen corpses exist for mobs and world loot (family Corpses) | `corpses #14` |
| corpse changes to frostbitten when emptied and despawns after timer just like other corpses | open | "frostbitten" the mob or a corpse look | `corpses #14` |
| integrate with bleedout mod, can be thawed by others in this time | premise | `numarevive-1.19-1.2-RELEASE.jar.disabled` in `mods/`: disabled now, while `mod-integration #5` plans to use it | `corpses #14` |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `mob-and-block-tweaks #24` | agent | no | not run | decisions |
| 2 | `archery #6` | agent | no | not run | decisions |
| 3 | `gear-tuning #15`, `misc-gameplay #26` | agent | no | not run | decisions |
| 4 | `corpses #14`, `mod-integration #5` | agent | no | not run | decisions |

## Notes

SecurityCraft rework history: `mod-integration #117`. Armor and set rules: family Gear Tuning.

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.
- 2026-12-30: owner rulings recorded (table above).

## Owner notes, verbatim

```text
- wear wooden, iron buckets on head
    - give defense, set bonuses (only show set bonus tooltip when equipped)

- humanoid enemies break down doors by opening them in normal, require door rienforcement and add door locks to all doors

- securitycraft
    - reiforcemnt
        - hopefully a block state, totally remove otherwise
        - dont dim, show in wthit and on break attempts
    - modules
        - tedious, count cost in original device craft and allow all functions on placements

- add create: osha violations, or at least audit and replicate some of its damage

- test crossbow firework rockets, interaction with enchantments, more firework variety for projectile variety (impact firework (explodes on contact w/ more damage based on remaining rocket), large blast firework, firey firework, concussive firework (blind debuff) etc), require rocket length tweaking for best ammo use, part of creative equipment

- crossbow dispensers? dispensers arent crafted with a bow, but are crafted as droppers with a bow slot. dropper turns to dispenser once filled bow slot, accepts bow or crossbow, and enchantments on these apply to the projectiles. in-dispenser info hover describes the items accepted in the bow slot and what the enchantments do. projectiles get enchantments like usual, power throws items further, multishot shoots 3 items, etc. bows and crossbows take damage for each projectile but wont break the item past 1 durability left. accept guns, misfire and space for output downsides?

- make items immune to explosions, identify few cases where this would be useful and find ways to make them possible with immunity (items immune to multiple blasts before destroying, or only some items blastproof with an aggressive protection on anything valuable)

- death to freezing leaves corps vertically frozen in place
    - add frost overlay and capture player arm/leg/head positions upon death and set corpse articultiono to be the same
    - corpse changes to frostbitten when emptied and despawns after timer just like other corpses
    - integrate with bleedout mod, can be thawed by others in this time
```
