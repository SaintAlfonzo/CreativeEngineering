<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Room climate and air: open decisions

**Type:** decisions doc for [plan_room_climate.md](plan_room_climate.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D1** (`temperature #188`) [build]: Which machines heat a room: Create blaze burners and steam engines, IE furnaces and generators, PneumaticCraft heat, running motors? Only while running? Rec: running blaze burners, engines and furnaces, weighted by type. Answer:
- **D2** (`temperature #188`) [build]: Hot and burning: does enough machinery in a small room cause real heat damage to players? Rec: yes at burning, so rooms need cooling or size. Answer:
- **D3** (`temperature #188`) [clarify]: Greenhouse: how much of the ceiling must be glass, and what does a greenhouse give (season protection, warmth, growth bonus)? Rec: 25% glass; off-season penalty removed. Answer:
- **D4** (`temperature #189`) [clarify]: Rooms now work in the End and Nether. Void air also covers the Nether roof and below the Overworld: can a sealed room there hold air too? Rec: yes, everywhere void air applies. Answer:
- **D5** (`temperature #189`) [clarify]: Air loss through an open door: D5 treats open doors as sealed for heat. Should doors leak for air only, or for heat too? Rec: air only. Answer:
- **D6** (`temperature #189`) [build]: Passive air: how many plants keep one player breathing in what room size, and do leaves, saplings and crops count differently? Rec: a value per plant tag, about 12 leafy plants per player. Answer:
- **D7** (`temperature #189`) [idea]: Machine air sources too (PneumaticCraft compressor, Create encased fan from outside, airlock door)? Rec: plants first, one powered source later. Answer:
- **D9** (`temperature #190`) [build]: Snowy state: how is it gained (standing in snowfall, powder snow, snowball hits), how many levels, and what clears it besides melting? Rec: snowfall and powder snow, 3 levels, shaken off by sprinting out of snow. Answer:
