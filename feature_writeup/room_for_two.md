<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Room for Two fork (RFT-)

**Type:** writeup and test list for the in-tree fork of Room for Two (`development/roomForTwo`, mod id `roomfortwo`),
rows `room-for-two-fork #1` to `#7`, plan [plan_performance.md](plan_performance.md) (rulings PFR-11, PFR-12, PFR-15,
PFR-16, PFR-19). How the fork works is written at the plan's finish; this file holds the tests until then.

## Tests

Server rows: `tools/scratch_query/batches/r1206pr/rft.qb` (written by `gen_rft.py`, probe
`tools/scratch_query/rft_probe.js`). Client check: [user_checks.md](testing/user_checks.md) RFT-08.

- [ ] **RFT-01 Fork replaces the jar (`#1`):** the fork jar is in `mods/`, the upstream `roomfortwo-forge` jar is
  not; the server boots with no mixin error from the fork and logs `Initialising RoomForTwo`.
- [ ] **RFT-02 Sleeping hitbox, first sleeper (`#2`):** an MCA villager asleep alone in a bed: a player standing at
  the bed's side and aiming at where the villager is drawn hits it, and right-clicking wakes it; over 9 beds the
  first sleepers lie right, left and face-up (PFR-11).
- [ ] **RFT-03 Sleeping hitbox, second sleeper (`#2`):** two married villagers in one bed hold different slots; each
  is hit where it is drawn and wakes on a right-click.
- [ ] **RFT-04 Unrelated villager's bed (`#4`, PFR-12):** a player clicking a bed an unrelated villager sleeps in
  kicks the villager out and does not lie down.
- [ ] **RFT-05 Partner's bed (`#4`, PFR-12):** a player married or engaged to the sleeping villager lies down beside
  it on the other slot; the villager stays asleep.
- [ ] **RFT-06 Villager couples (`#5`, PFR-15):** a married villager couple with two beds sleeps in one of them each
  night and apart on about 20 % of nights, as the couple's night plan says.
- [ ] **RFT-07 A player's spouse (`#5`, PFR-16):** the spouse sleeps in the player's bed when the player sleeps
  within 48 blocks of their spawn bed, else in the spawn bed.
- [ ] **RFT-08 Sleep position look (`#3`, PFR-11, client):** see user_checks.md.
- [ ] **RFT-09 A bed holds two (`#7`, PFR-19):** with two sleepers in a bed, a third player who clicks it gets the
  bed-occupied message and does not lie down, nobody is kicked out; a villager forced in as a third gets up again
  (server row SQ-RFT-09).
