<!-- SPDX-License-Identifier: GPL-3.0-only -->
# MCA clothes design (2026-12-16)

**Type:** design doc ([layout.md](todo/layout.md) type d). Waits for the owner's approval; no code before it. Row:
`mod-integration #210`. Plan: [plan_scratchpad_1214.md](plan_scratchpad_1214.md), ruling R55. These are the painted
outfits on the villager's skin, not worn items: those are in
[design_mca_villager_inventory.md](design_mca_villager_inventory.md).

## 1. Goal

Villagers have more and better outfits. A player can mix a top, bottom, shoes and hat from different outfits, and the
ugly ones are gone.

## 2. What exists today (Minecraft Comes Alive 7.5.20, read from the jar; nothing was run)

| Part | Finding |
|---|---|
| Outfits | 323 normal ones, 64 x 64, for male, female and neutral; each also as zombie and burnt. 9 are exact copies of another one |
| License | The jar states GPL-3.0-only |
| Choosing | Random by gender, age and profession. Each outfit can carry a temperature value, but villagers do not use it |
| Adding more | A data file in any namespace adds outfits, with no code |
| Removing | Replacing MCA's three list files. A villager wearing a removed outfit gets a new random one on load |
| In the game | The villager editor already has a clothing page with every outfit, and a skin library that reads from and uploads to the MCA project's website |
| Drawing | One outfit texture over the whole body, on its own layer |

Contact sheets of all 323: [no profession](renders/mca_clothes/no_job.png),
[archer to fisherman](renders/mca_clothes/jobs_1.png), [fletcher to weaponsmith](renders/mca_clothes/jobs_2.png),
[children](renders/mca_clothes/children.png). Front view only, original pixels enlarged.

Search for more (Modrinth, 2026-12-16): one addon, Villager Clothing Addition, for 1.20 and up and All Rights Reserved.
It cannot be shipped. Planet Minecraft, CurseForge and the MCA library were not searched.

## 3. Constraints

- No drawn or generated art, and no edited pixels. New outfits are whole human-made skins whose license allows sharing
  in a GPL pack, each with a `sources.csv` row.
- Skins from the online library carry no license we know of, so none are copied into the pack.

## 4. Design

| Part | How it works |
|---|---|
| Whole outfits | Added with a data file; nothing to code |
| Parts | The outfit layer is drawn once per part, showing only that part of the model: hat (head), top (body and arms), bottom (legs). No texture is baked or changed, which gives the result of "baking parts into a skin" without new files |
| Shoes | The leg is one piece in the model, so shoes need their own short box over its lower third, using the same spot of the texture |
| Choosing | The editor's clothing page gets a button per part and "Whole outfit", which clears the parts |
| Random villagers | Keep whole outfits. Parts are only set by players |
| Removing | Our own copies of the three list files, written by a tool from a list of ticked outfits, so an MCA update shows as a difference |

Build steps, all `mod-integration #210`: 1. remove the ticked outfits, 2. add approved skins, 3. parts and editor buttons.

## 5. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| R55 | Both whole human-made skins and part layers combined at selection | owner | 2026-12-15 |

## 6. Owner questions

Full options: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

| # | Question | Recommended |
|---|---|---|
| D87 | Where do new skins come from? | Open: the owner wants a list of mod names with skins and licenses (`mod-integration #231`). Recommended: the agent searches for skins with an open license, you pick from a sheet |
| D88 | Which MCA outfits go? | Pinned for a later low-priority skin customization item (owner, 2026-12-16, R86) |
| D89 | Which parts? | Pinned for a later low-priority skin customization item (owner, 2026-12-16, R86) |
