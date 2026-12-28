<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Paths: the Via Romana addon

Mechanics and gotchas for `mod-integration #212`, `#213`, `#214`. Writeup: [creative_paths.md](../creative_paths.md); designs:
[design_via_romana_addon.md](../design_via_romana_addon.md), [design_desire_paths.md](../design_desire_paths.md),
[design_via_romana_map.md](../design_via_romana_map.md). Donor fetch pattern: [missing-upstream-warning](missing-upstream-warning.md).

- **Two Via Romana versions.** The pack has 1.1.3 (All Rights Reserved, stays the pack's jar, only its events, tag, effect and saved sign
  data are used). The 2.2.3 jar (Responsive Source License, 1.20.1) cannot load here: it is a donor file the player fetches, from which art is
  read; never bundled, never in the payload.
- **1.1.3's path tag holds air**, so `forge:via_romana_path_block` accepts any open field. The addon seeds its own tag
  `creativepaths:path_blocks` from it without air (`global.tags`, `kubejs/data/creativepaths/kubejs/tags/path_tags.js`).
- **Taking over clicks.** 1.1.3 acts on `LeftClickBlock` at normal priority and cancels. Listen at HIGHEST and cancel first; its own left-click
  listener is taken off the event bus while the addon is on (D152). Breaking a sign in 1.1.3 can fail when the partner's chunk is not loaded;
  the addon's handler runs first and clears its data.
- **Old links** are `linkedSign`, `linkedSignTop`, `linkedSignBottom` in the sign's block entity: Base64 of `px%py%pz%x%y%z%key`, numbers as
  text with decimals. They are read on click and chunk load, checked and kept as dashed edges; the data stays where it is.
- **Pure graph.** `graph/` has no Minecraft classes (headless `tools/test_paths.sh`); desire paths reuse it. The server places nodes from its own
  player position, never from a client message.
- **Config trap.** 1.1.3's dimension list in `via_romana_config.toml` says `minecraft:nether`, not `minecraft:the_nether`. The pack's config
  names the effect `via_romana:travellers_fatigue`; keep using it.
- **Test rows.** Sign rows must aim at the sign block's center with a target check (a camera at its corner clicked the floor); a bot that
  charts needs a real dirt path under it. SQ-CPT-04 needs `/cpaths track` (`#213`).
- **Snow on paths** (`#214`) needs two hooks in Snow Real Magic, not one: `WorldTickHandler.tick` calls `Hooks.convert` (first layer) and
  `Hooks.randomTick` calls `placeLayersOn` (more layers). Wrap the calls, not the methods: players and golems use the same methods (D124).
