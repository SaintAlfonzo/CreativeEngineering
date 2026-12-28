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

Found 2026-12-17 from `tools/donor_fetch/donors.csv` (`needed_by`) and `grep -rn "new Jar(" development/`. The deciding
question is where the mod reads the donor: a mod whose constructor calls `UpstreamJars.verifyOrFail()` cannot load
without it (the game stops at start with the file list), so the warning is not applicable; a mod that only calls
`DonorJars.fetchMissing` and carries on does load, and gets the line.

| Mod (donor jar) | Reads donor | Decision |
|---|---|---|
| Creative Paths (Via Romana 2.2.3) | `Donor.start()` background fetch | Finished earlier: shared builder, own sending (join and per action) |
| Creative Engineering (Create 6.0.10) | `Create6Looks`, background fetch, falls back to Create's own looks | Applies: line on joining a world (client), key `message.creativeengineering.donor_missing` |
| Creative Worldgen (Farmer's Structures 1.0.6) | `FarmersDonor`, `fetchMissing` at first data read, falls back to the Farmer's Structures 1.0.0 data | Applies: line on a player's login (server side, so single-player too), key `message.creativeworldgen.donor_missing` |
| Creative Brewing, Vinery (two jars) | `verifyOrFail()` in the constructor | Not applicable: cannot load, early stop stays |
| Creative Delight members Ender's Delight Additions, Golden Food, Miner's Delight (two jars), Oceanic Delight, Roll Delight | `verifyOrFail()` in each constructor | Not applicable: cannot load, early stop stays |
| Creative Delight Shipping Bin (Farming for Blockheads) | `verifyOrFail()` in `ShippingBin` | Not applicable: cannot load, early stop stays |
| Backported Tempad (Tempad 3.0.4) | `verifyOrFail()` in `Tempad` | Not applicable: cannot load, early stop stays |

No other jar has a `new Jar(` line (the Ender's Delight copy under `moved_code_backup` is an old backup, not built).

## How it is built

- `development/shared/upstream/ce/shared/DonorWarning.java` (compiled into each jar under its own package, next to
  `DonorJars`, so every jar consuming the `upstream` module carries it): one instance per mod,
  `new DonorWarning("message.<modid>.donor_missing", folder, jar)`. `line(where)` is the yellow component with the four
  arguments and the aqua underlined `OPEN_URL` link; the static `line(key, where, folder, jar)` is for a caller that keeps
  its own sending (Creative Paths); `where(dedicatedServer)` gives "the server" or "your game"; `tell(uuid, where, send)`
  sends at most once per player until `reset()` (a client leaving a world).
- Each mod keeps a `volatile boolean` set when its donor-reading code finds the jar unusable (missing, wrong sha1, still
  downloading, unreadable), sends the line on login, and keeps its feature off exactly as before (Create's own looks,
  the Farmer's Structures 1.0.0 data). Nothing else changes.
- Offline check: `tools/test_donor_warning.sh` (components, link, once-per-player rule).

### Tests (live, owner)

- [ ] **UPW-01 Create 6 donor line:** move `create-1.21.1-6.0.10.jar` out of `upstream/`, start with
  `-Dcreativeengineering.donorjars.nofetch=true` (or offline) and join a world -> one yellow chat line names the file and
  folder, the aqua underlined address opens the Modrinth page on a click, the older Create looks show; rejoining a world gives
  the line once more; with the jar in place there is no line.
- [ ] **UPW-02 Farmer's Structures donor line:** the same for `FarmersStructures-1.0.6-1.21.1_neoforge.jar` on a single-player
  world and on a dedicated server ("the server") -> one line per player per session, the structures stay on the 1.0.0 data
  that ships with the mod.

Row: `publish-readiness #12`.
See also: [upstream-jar-distribution-policy](upstream-jar-distribution-policy.md).
