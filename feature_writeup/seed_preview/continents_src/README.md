<!-- SPDX-License-Identifier: GPL-3.0-only -->
# How the continent pictures were made

Snapshot of the programs behind `continent_*.png` (2026-12-30), kept because [plan_continents.md](../../plan_continents.md) section 3 has to give the same result.
Not a maintained tool; they ran in a scratch folder, and the paths in `lib.py` need setting before a new run.

| File | Does |
|---|---|
| `Cont.java` | Continentalness for any seed with Minecraft's noise classes, Tectonic's curve included |
| `links.py` | Thin land (`opened`) and the strips that join two bodies (`links`) |
| `wide.py` | Settings C and D (`SET`), the minimum distance between landmasses |
| `isl.py` | Clumped islands (`base`, `clump`); strengths in `islsheet.py` (`Q`) |
| `lib.py`, `draw2.py`, `look.py`, `islsheet.py` | Shared parts and drawing |
