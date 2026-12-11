<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 3: open decisions

**Type:** decisions file of [plan_item_physics_3.md](plan_item_physics_3.md). Each item is an agent reading, built as
described until the owner answers; delete it when answered; the file stays when empty, with a note saying so.

Q1 to Q3 answered 2026-12-09 (R45 to R47 in [item_physics.md](item_physics.md) 9.6.2); Q4 and Q5 answered 2026-12-10
(R48 to R50 there). Q6 and Q7 are agent readings of 2026-12-11 (unattended build of `jei-coverage #39` and
`item-physics #26`), built as described; Q8 an agent reading of 2026-12-11 (IP-65 fix), built as described.

## Q6. Which items JEI shows to operators only (R48, `jei-coverage #39`)

Reading built: the tag `creativecompat:physics/jei_operator_only` (50 items, `JEI_ALWAYS` and `JEI_CREATIVE_RX` in
`tools/item_physics_audit.py`) holds (a) every technical-family item `JEI_HIDE` leaves visible except the real player
items R46 keeps for everyone (spawn eggs, the FTB Quests loot crate, Botania placeholder, `kubejs:incomplete_item`,
Yuushya tools and sparking flame), and (b) every item of any family whose id path has the word `creative` or `debug`
(Create creative motor, crate and fluid tank, AE2 creative energy cell, Botania creative pool, IE creative capacitor,
PneumaticCraft creative compressor, Create: Dreams & Desires creative casing, Power Grid creative sources). The
recipe dump has no recipe producing any of (b). Options: keep; drop (b) (creative machines visible to all); move
spawn eggs into the gated list too.

## Q7. Unruled warning scope (R50, `item-physics #26`)

Reading built: the exclude list `tools/item_physics_unruled_exclude.csv` starts empty; the pack's removed items
(`global.removedItems`) are excluded without a row. Besides unclassified items, the lint also fails when the generated
family tags miss an item of the dump (tags older than the dump: rerun the audit), since the game reads the tags. The
server-start warning prints one summary line instead of one per item when over half the items are in no family tag
(tags not loaded). Options: keep; warn per item always.

## Q8. Items newer than the dump, and the buttercup (IP-65, `item-physics #26`)

Finding: the six items IP-65 reported (2026-12-11) were four Creative Elements witch hats and Frostbitten Backport's
Parched spawn egg, all newer than the 2026-12-10 dump, and `buzzier_bees:buttercup`, which More Mooblooms takes out of
every item tag (the foliage family tag too). Reading built: (a) exact-id rows of `tools/item_physics_overrides.csv`
for a dumped mod now rule an item the dump does not list yet; the four hats are fiber (R40 hats; the gold, amethyst and
diamond trim does not make a cloth hat fireproof), the Parched egg technical like every spawn egg (JEI-visible, R46);
(b) More Mooblooms' tag strip keeps the `creativecompat:physics/*` tags, so a buttercup still in a world floats and
burns as foliage. Options: keep; diamond witch hat lavaproof (like diamond names); exclude the buttercup instead.
