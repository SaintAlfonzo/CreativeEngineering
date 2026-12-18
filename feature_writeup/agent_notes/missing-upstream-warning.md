<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Missing upstream warning: one chat line, then the feature stays off

Owner rule (2026-12-17). Every mod of the pack that depends on an upstream (donor) mod or donor jar prints the same
warning and link message that Creative Paths prints when its Via Romana 2.2.3 file is missing, then keeps its feature
off. It is a backup layer: many of our mods with an upstream would fail earlier than that point (the donor fetch stops
the game, or the mod's own class loading fails), so the line only shows where the mod still loads.

## What Creative Paths does today

- **Donor list:** `development/creativePaths/.../donor/UpstreamJars.java` holds one pinned
  `new Jar("file", "sha1", Fetch.X, "url", "source")` line (Via Romana 2.2.3 for Forge 1.20.1, Modrinth, `Fetch.DIRECT`)
  and the folder name `upstream` (a folder of the game directory, never `mods/`).
- **Fetch and check:** `donor/Donor.java` starts a daemon thread from the mod constructor
  (`CreativePaths.java`, `Donor.start()`), which calls `DonorJars.fetchMissing(folder, jar)`. `DonorJars` is the shared
  source in `development/shared/upstream/ce/shared/DonorJars.java`, compiled into each jar under its own package
  (`<mod package>.shared.DonorJars`): DIRECT jars download (temp file, sha1 check, atomic move), BROWSER jars come from
  the Downloads folder or open their page, PACK jars ship with the pack. An empty result means the jar is in place.
  `Donor.present()` / `decided()` / `await(millis)` answer the rest of the mod.
- **The chat line:** `Donor.missingLine(where)` builds a yellow translatable component
  `message.creativepaths.donor_missing` with four arguments: where (`the server`, `your game`), the file name, the folder
  and a clickable aqua underlined link (`ClickEvent.Action.OPEN_URL`) to the jar's official address (`Jar.url()`). The
  string (`assets/creativepaths/lang/en_us.json`): "Creative Paths is off in %1$s: it needs %2$s in the folder %3$s of
  the game directory. Get it from the official address %4$s and start the game again; Via Romana works as before until
  then."
- **Where it is sent:** `PathsServer` (on a player's login when the addon is not active, and when a player uses a
  feature that needs the donor, `sendSystemMessage(Donor.missingLine(...))`) and `ClientPaths` (client side, `your game`).
  Without the jar the addon registers its item but changes nothing.

## The rule

1. A mod with an upstream or donor jar lists it in its own `UpstreamJars` (already required for `tools/build_deploy.py`
   and `tools/donor_jars_md.py`), and keeps a `Donor`-style check (`present()`).
2. When the file is missing or has the wrong sha1, the mod prints one chat line to each player on join (and once to the
   server log), shaped like `missingLine`: the mod's name, that it is off, the file name, the folder, the official address
   as a clickable link, and what keeps working. One line per player per session, not per action.
3. Then the feature stays off: no half-working state, no crash. Where the mod cannot even load, the existing early stop of
   `DonorJars.verifyOrFail` stays as it is; this line is the second layer, not a replacement.
4. The lang key goes in the mod's own lang file (American spelling, no ids or paths beyond file and folder names). Make the
   builder shared if two mods would copy the same code: extend the shared `DonorJars` source (or a small shared helper next
   to it) instead of pasting `missingLine` into every mod.

## Which mods

A list to be found later: walk `tools/donor_fetch/donors.csv` (column `needed_by`) and each mod's `UpstreamJars`
(grep `new Jar(` under `development/`), then check per mod whether the mod can still load without the file. Candidates
seen in the donor list: Creative Delight members (Ender's Delight and others), Creative Brewing (Vinery), Creative
Tempad, Creative Paths (done). Do not implement it in the other mods until the list exists.

Row: `publish-readiness #12`.
See also: [upstream-jar-distribution-policy](upstream-jar-distribution-policy.md).
