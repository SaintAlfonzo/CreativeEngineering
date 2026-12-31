<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Player services and world start: open decisions

**Type:** decisions doc for [plan_player_services.md](plan_player_services.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D1** (`misc-gameplay #22`) [clarify]: Mailbox form. A `/mail` command is the quickest; a Wares delivery block gives gifts a physical place; a custom mailbox block with a screen is the most work. Rec: Wares-style mailbox block that holds letters and item parcels, with a `/mail` command for text. Answer:
- **D2** (`misc-gameplay #22`) [build]: Who may send? Admin broadcasts and rewards only, or also player to player (text, items, or both)? May mail reach offline players and other dimensions? Rec: admins send anything, players send letters and one parcel, delivered offline. Answer:
- **D3** (`misc-gameplay #22`) [idea]: Should each pack update deliver a written guide book by mail on first join after it, generated from the changelog? Rec: yes, one short book per version. Answer:
- **D4** (`misc-gameplay #23`) [clarify]: Voice mod: Simple Voice Chat (has an add-on API, so a call item is possible) or Plasmo Voice? Both need a UDP port on the host and a client mod. Rec: Simple Voice Chat. Answer:
- **D5** (`misc-gameplay #23`) [build]: During a call, "calls override proximity" can mean: the other caller hears you only through the call; or you also go silent to people standing near you. Which? Rec: callers hear each other only through the call; bystanders still hear you by proximity. Answer:
- **D6** (`misc-gameplay #23`) [idea]: What is the call item (crystal ball, enchanted shell, rotary phone) and its cost? Should it need a charge, ring, or cross dimensions? Rec: a paired shell, crafted mid-game, rings, works across dimensions. Answer:
- **D7** (`performance-and-server #77`) [clarify]: Hub tutorial: a built hub dimension with stations, an FTB Quests chapter, a Patchouli book, or Ponder scenes? Is the hub the same place as the starter towns? Rec: small built hub with signs and stations plus one quest chapter. Answer:
- **D8** (`performance-and-server #77`) [build]: Is "computing? tv/game" in the showcase only if Creative Computers is in the release then? Rec: yes, leave it out until then. Answer:
- **D9** (`performance-and-server #77`) [clarify]: Install profiles: config presets only (one download, a low/mid/high switch), or separate packs with different mod lists? Rec: config presets first; mod differences only if a measurement asks. Answer:
- **D10** (`performance-and-server #78`) [build]: Starter towns: how many, which climates, and hand-placed in the chosen seed or generated near spawn? How does a player pick one? This depends on the seed work in [plan_server_world.md](plan_server_world.md). Rec: 4 towns (temperate, cold, warm dry, warm wet) placed after the seed is picked, chosen at a hub. Answer:
- **D11** (`performance-and-server #78`) [clarify]: "determine claiming features": which of these to decide: claim limits, force loading, explosion and mob protection, offline protection, ally permissions? Rec: an investigation of FTB Chunks options with a proposed server config. Answer:
- **D12** (`performance-and-server #78`) [clarify]: `rtp` is off now. Turn it on with the reach limit? Is "furthest player has reached" the all-time record (grows only) or the furthest current player, and what is the first radius before anyone explores? Rec: on; all-time record rounded up to 500; first radius 500; capped by the world border. Answer:
- **D13** (`performance-and-server #78`) [clarify]: `rtp` will be enabled. Is "the furthest player has reached" the all-time record (grows only) or the furthest current player, and what is the first radius before anyone explores? Rec: all-time record rounded up to 500; first radius 500; capped by the world border. Answer:
- **D14** (`publish-readiness #13`) [idea]: Which iso renders first: pack icon, menu button art, quest icons, or a showcase page per feature? Rec: pack icon and menu buttons; needs you to pick the source art or tool. Answer:
