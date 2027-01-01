<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Continents: open decisions

**Type:** decisions doc for [plan_continents.md](plan_continents.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Answered: CNT-D1 to CNT-D39 (rulings CNT-9 to CNT-139). CNT-D41 (badlands village in savanna): out, CNT-138.

**CNT-D40. Street surface by climate and size.** Every village has a surface of its own today ([list](seed_preview/village_streets_today.csv)). The trial table has nine climates and three sizes: trodden, gravel or cobblestone, paved ([picture](renders/structures/street_surfaces.png)). Which villages follow it?

- (a) All villages; what a village has today is replaced. One rule, but the Iberian, Tudor or Mediterranean village loses its own pattern outside its climate.
- (b) The fortified towns, vanilla's villages and the plain Towns & Towers ones follow the table. Villages with a building style (Iberian, Tudor, Mediterranean, Swedish, Rustic, Classic) keep their pattern and change only with size: gaps and dirt when small, closed when large. **rec**
- (c) Only the towns.

Name any cell of the picture that should have other blocks; desert and red desert are the least convincing.

Answer:

**CNT-D42. Where thin, average and far begin.** [Today and trial](seed_preview/ocean_depth_trial.png); table in plan section 2.34.

- (a) Thin under 700 blocks, far over 2,100: 54 % of the sea is deep. **rec**
- (b) Thin under 1,000, far over 3,000: fewer strips, blobs start 1,000 blocks off the shore, less deep sea.
- (c) As (a), but with less deep sea along the outer coasts.

Answer:
