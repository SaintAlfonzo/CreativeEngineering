# Player changelog (title-screen "What's New")

Test prefix `CL-`. Status: shipped in 1.1.01 (deployed 2026-10-22); 1.1.01 to 1.1.04 notes shipped through it. Offline
checks pass; the owner has used the button in game (CL-13 found 2026-10-27, fixed); CL-01 to CL-13 not ticked. Open decisions in 4.1.

## 0. At a glance

<!-- generated:status_index begin open_work sha1=dd4b8d06b0ac -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 3 open TODO rows (Testing 3), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `ui/changelog #1` | Testing | S+ C~ P | Player changelog on the title screen and pause menu |
| `ui/changelog #2` | Testing | none | Historic changelogs 1.0.0 to 1.0.9 |
| `ui/changelog #3` | Testing | C P | What's New tooltip renders under the New in Version tooltip |
<!-- generated:status_index end open_work -->

| Part | Status | Where it will live |
|---|---|---|
| Changelog source files (one Markdown file per version, plus the working list) | BUILT | `kubejs/assets/creativecommon/changelog/` (`1.1.01.md` to `1.1.04.md` frozen, `unreleased.md` working list) |
| Book button on the title screen and the pause menu, with an update popup | BUILT | Creative Common `changelog/ChangelogButtons.java` (`ScreenEvent.Init.Post`, `ScreenEvent.Render.Post`) |
| Changelog screen (version list left, scrolling text right, Forge Mods-screen layout) | BUILT | Creative Common `changelog/ChangelogScreen.java`, `ChangelogPanel.java` |
| Markdown -> vanilla text (commonmark-java 0.21.0, relocated into the jar) | BUILT | Creative Common `changelog/ChangelogMarkdown.java` |
| Version list + read marker (newest version the player has opened) | BUILT | `changelog/ChangelogStore.java`; `config/creativecommon/changelog_seen.txt` (player config, git-ignored) |
| Deploy integration (ship `unreleased.md` as `<version>.md`, rename on snapshot, deployed files frozen, lint) | BUILT | `tools/build_deploy.py` (`check_changelog`, `freeze_changelog`), `tools/changelog_lint.py` |
| Writing rules for entries | DESIGN | section 3.6 of this file |
| 1.1.01 changelog (every change since 1.0.9) | DEPLOYED 2026-10-22, frozen as `changelog/1.1.01.md`. 1.1.02 deployed 2026-10-23, frozen as `changelog/1.1.02.md`; `unreleased.md` now holds the 1.1.03 working list. Written 2026-10-21, audited 2026-10-22 (section 8) | `unreleased.md`: one bullet per player-visible change in 9 families, kept true as work lands (re-synced 2026-10-22 against the working tree); lint 0 errors, length warnings only (the lint counts sub-bullets into the 300, every single bullet and sub-bullet is under it). Same-behavior ports (tier 1, Glowing Illagers, Comfortable Campfires, Bottled Air, Fast Leaf Decay's cascade) have no bullet |
| Historic changelogs 1.0.0 to 1.0.9 | WRITTEN 2026-10-31: 1.0.1 to 1.0.9 brief; 1.0.0 complete (424 bullets, 57 families: the whole pack against vanilla and the stock mods, owner request). Not shipped yet | `changelog/1.0.0.md` to `1.0.9.md`; TODO `ui/changelog #2` |

Knobs (CEConfig `[changelog]`, client side): `enabled` (true), `titleButton` (true), `pauseButton` (true),
`updatePopup` (true).

How to check: open the title screen, press the book button, read the newest version; F3+T reloads the text
without a restart.

## 1. Overview

Players get a book button on the title screen and on the pause menu. It opens a screen that lists every pack
version on the left (newest first) and shows the selected version's notes on the right: family headings,
bulleted changes with **New / Changed / Fixed / Removed** labels, bold, italics, commands and links. After an
update, a speech bubble like Quark's "Configure Quark Here!" bobs next to the button ("New in 1.1.01!") until
the player opens the changelog once.

On the dev side, `unreleased.md` is the working list for the version being built. A change gets its bullet as soon
as it can affect gameplay in the dev instance (TODO status Testing or later), written for players and ready to
ship as-is, because there may be no editing pass before a deploy. The whole working list is kept true as later
work changes earlier bullets. The deploy build ships that file under the release's version number;
`--snapshot` renames it in the tree and starts a fresh working list. Once a version is deployed, its file never
changes again.

1.1.01 is the first major version jump. Its changelog documents every change since 1.0.9 in full. Versions
1.0.0 to 1.0.9 get brief historic changelogs (TODO `ui/changelog #2`), so players can see how the pack got here.

## 2. Reference: what already exists

### 2.1 Pieces reused (no new mods)

| Need | Existing piece | Why it fits |
|---|---|---|
| Add a button to the title screen and pause menu | Forge `ScreenEvent.Init.Post` + `event.addListener(...)` | Creative Common already listens to client screen events (`devtools/DisplayNameDump.java`); no FancyMenu needed |
| Draw the popup over the menu | Forge `ScreenEvent.Render.Post` | draws after the screen, like Quark's bubble |
| Screen layout | Forge `net.minecraftforge.client.gui.ModListScreen` | a list on the left and an `InfoPanel` on the right that wraps text and opens clicked links; we copy its shape |
| Scrolling text area | Forge `net.minecraftforge.client.gui.widget.ScrollPanel` | scrollbar, mouse wheel and clipping done; `ModListScreen.InfoPanel` extends it |
| Version list | vanilla `ObjectSelectionList` | same as the Forge mod list |
| Styling | vanilla `Component` + `Style` (bold, italic, color, `ClickEvent.OPEN_URL`), `Font.split` for wrapping | links get vanilla's "open this link?" confirm screen through `Screen.handleComponentClicked` |
| Book icon | vanilla's written book item (`ItemRenderer.renderGuiItem`, 1.19.2 has no `GuiGraphics`) | no new texture; the same call JEI and WTHIT use |
| Markdown parsing | **commonmark-java** (BSD-2-Clause, about 200 KB, no dependencies), shaded into the Creative Common jar | the reference CommonMark parser; handles nesting, escapes and emphasis edge cases a hand parser gets wrong |
| Text files players get without a restart | KubeJS's `kubejs/assets/` resource pack | loaded before the title screen, reloaded by F3+T, already shipped by build_deploy (`KUBEJS_CLASSES`) |

### 2.2 Checked in the jars (2026-10-21)

- No mod in `mods/` bundles a Markdown library (searched every jar for commonmark, flexmark and intellij-markdown).
- FancyMenu is not installed (only its library Konkrete). Adding FancyMenu for one button would bring a whole
  menu editor and its own layout files.
- Quark's Q button (`QButtonHandler`) finds the title-screen button labeled "Mods", "Realms", "Options" or
  "Mod Options" and sits beside it. The book button must not take that spot; see 3.3.
- Quark's popup (`QButton`, `GeneralConfig.enableOnboarding`): a bubble with "Configure Quark Here!"
  (`quark.misc.configure_quark_here`) bobs beside the Q button on a sine of the client tick counter, until the
  Q menu has been opened once; the marker is the file `.qmenu_opened.marker` in the game folder. Ours copies the
  look and the bob, and the marker holds a version instead of being a plain file (3.3). Checked in the bytecode
  while building: the "bob" is a one-pixel step every half second (`ClientTicker.total % 20 > 10`), not a sine,
  and the bubble is 5 + 6 px end pieces from Quark's `general_icons.png` around a 1 px repeated middle. Ours
  redraws those pixels with fills (no Quark texture, no Quark dependency).
- Forge 43.3.9 has `ScrollPanel` at `net/minecraftforge/client/gui/widget/ScrollPanel` (official mappings jar in
  the Gradle cache).

### 2.3 Example of the kind of text the screen shows

For style only; the claims are not checked and the date is made up.

```markdown
# 1.1.01 - The Brewing Update

Released 2026-10-25

Drink food values, wine aging, hunger bars in food screens.

## Brewing & Drinks

- **Changed:** Alcoholic drinks fill half a hunger shank, give no saturation and give 5 seconds of Nausea. Tooltip
  shows *Intoxicating Drink*.
- **New:** Wine ages x2 in the dark, x2 in the cold, x4 in a cold, dark spot.
  - Warm spots: x0.75.

## Interface & Tooltips

- **Fixed:** Hunger and saturation bars missing in the Cooking Pot, the Keg, Vinery's recipe book and other food
  screens.
- **Fixed:** Hundreds of items showed a raw name like `item.foo.bar`.
```

## 3. What the pack will change

### 3.1 Source files

```
kubejs/assets/creativecommon/changelog/
  unreleased.md     the working list (dev only, never shipped under this name)
  1.1.01.md         one file per released version, frozen once deployed
  1.0.9.md          historic (brief), added with 1.1.01
  ...
  1.0.0.md
```

- The newest version file is the pack's current version as far as the client is concerned; nothing else needs to
  tell the client which version it runs.
- Version order compares dotted numbers segment by segment as integers (`1.1.01` > `1.0.10` > `1.0.9`). The file
  name is what the screen shows, so `1.1.01` keeps its leading zero. Two files with the same numeric version
  (`1.1.01` and `1.1.1`) are a lint error.
- Deployed files are permanent (3.5): no corrections, no notes pointing at newer versions.

### 3.2 File format (the Markdown subset)

| Element | Write | Shows as |
|---|---|---|
| Version title | `# 1.1.01` or `# 1.1.01 - The Brewing Update` (first line) | list entry + big title |
| Release date | `Released 2026-10-25` (second line; build_deploy writes it) | gray line under the title |
| Intro | a plain paragraph before the first `##` (optional, 1 to 3 sentences) | normal text |
| Family | `## Food & Cooking`, optionally `## Food & Cooking <!-- icon: farmersdelight:cooking_pot -->` | heading, with the item's icon when given |
| Change | `- **New:** text` (label one of New, Changed, Fixed, Removed) | bullet; label colored green / yellow / aqua / red |
| Detail | two-space indent: `  - text` (one level only) | indented smaller bullet |
| Emphasis | `**bold**`, `*italic*` | bold / italic |
| In-game name, command, key | `` `text` `` | gold text (no monospace font in vanilla) |
| Link | `[wiki page](https://...)` | blue underlined, confirm screen on click |
| Divider | `---` | thin line |

Anything else (tables, images, HTML other than the icon comment, deeper nesting) is not supported; the lint (3.5)
rejects it so the in-game view never shows raw syntax. The icon comment is invisible in any other Markdown viewer
too (GitHub, the IDE preview). A missing icon item draws no icon and logs one warning.

**Families grow with the changes.** A family is a feature or thing (`## Lunchboxes`, `## Powdered Sugar`,
`## Stepstools`), not a fixed category. Each version file has its own `##` headings and there is no fixed list.
- The first change to a thing goes under a broad catch-all heading (`## Food & Cooking`, `## Blocks & Building`,
  `## Gameplay`, `## Engineering & Automation`, `## Mobs & Animals`, `## Gear & Combat`, `## Performance &
  Stability`, `## Interface & Tooltips`, `## Mods Added & Removed`), created when first needed.
- When a second change touches the same thing, move both into a family named after it and add to that family from
  then on. Do this in the same session; do not wait for a cleanup pass.
- Bullets about one thing stay together even when they come from different systems (a lunchbox bullet under mobs
  belongs in `## Lunchboxes`). Group by what the player sees, not by what the code touched.
- Within its category (below), a catch-all heading sits after the feature families, which go biggest or most-played first.
- A family may be one bullet only while it is the thing's whole story; otherwise merge it back into a catch-all.
- Optional icon on feature families: `<!-- icon: namespace:id -->`.

**Order of the file (owner, 2026-11-19).** Two levels; apply both to `unreleased.md` and to every new version file.
1. **Families go in category order**, whatever their size (a family belongs to the category of what the player sees):
   1. Farming, then cooking, then homesteading (animals, salt, bees, household).
   2. World interaction (how blocks, items, fire, walking, death and exploits behave).
   3. Worldgen (biomes, structures, generated things).
   4. Mobs.
   5. Content mods (a large added mod, or several small ones of one kind; engineering, magic, gear, `## Mods Added & Removed`).
   6. Performance and stability.
   7. Bug fixes that fit no category above (`## Vanilla Bug Fixes`).
   8. Appearance and meta (interface, tips, names, mod ids, version-wide notices).
2. **Bullets inside a family go in label order**: New, Changed, Fixed, Removed. Keep the original order within a
   label, and keep a bullet's sub-bullets with it. A bullet that refers to another ("the new ...") stays after it.

When a change adds a family, place it by category; when it adds a bullet, place it under its label.

### 3.6 Writing rules (the part that matters most)

**When to write.** (owner, 2026-12-01, process slim-down.) One bullet per plan when the plan finishes, or one per
feature when a feature that is not part of a plan finishes. Not per change, not when it is planned. If the change
belongs to a family the working list has no heading for yet, add the heading then; if it touches a thing that
already has a bullet elsewhere, move them together into a family for it (3.2).

**Review pass before distribution.** Before any changelog is distributed (a release, a staged payload, a published
page), one pass reviews and rewrites `unreleased.md` as a whole: merge bullets that became one change, reword to
these rules, drop bullets for changes later reverted or pulled. Then `python3 tools/changelog_lint.py` must be clean.
The `release` skill runs this pass in its pre-checks.

**Keep the working list true.** Every later change during the same development cycle updates whatever it touches
in `unreleased.md`: rewrite a bullet when the feature changes again, merge bullets that became one change, delete
a bullet if its change was pulled. The list should read at every moment as if it were final.

**Deployed versions are permanent.** Never edit a version file after it ships, not even to point at a newer
version. If something from an older version changes, it gets its own bullet in the working list, written so it
stands on its own ("**Changed:** Wine now ages in any cold room, not only in a cellar.").
Exception: a restyle the user asks for (same facts, current format and wording; done 2026-10-31 for 1.1.01 to
1.1.04). Record each restyled file's new sha1 in `deploy/changelog_restyles.json`, or the next build fails the
frozen check.

**Who it is for.** A player who knows the game and this pack's mods but not its code, configs or history. They
read it to learn what changed. It is a change list, not a guide or a pitch.

**How a bullet reads.** (User rule 2026-10-21: efficient and clear, no flavor words, say what changed, not how to
enjoy it.)
- State the change and nothing else: what it is, where, the numbers. Old value in brackets when one changed
  ("4 Corn Kernels (was 2)").
- No benefit or selling clauses ("so you can...", "makes your catch go twice as far", "drinking is for fun"), no
  tips, no reassurance, no adjectives that carry no fact ("big", "a pile of", "proper", "nice").
- Controls and recipes are facts: give them when a new feature needs them, tersely ("press `B` to pick it up").
- One change per bullet, as short as stays clear; fragments and colons are fine ("Small: all racks. Large: Single
  Wine Rack."). Detail lists go in sub-bullets.
- Use in-game names exactly as the game shows them. Never registry ids, file names, config keys, mod internals,
  test ids or TODO ids.
- Fixes state the bug in past tense ("The Oven accepted no fuel."), adding the new behavior only if it is not
  obvious from the bug.
- Intro: one plain line of scope ("All changes since 1.0.9."), no summary of highlights.
- Commands only when players can run them, in backticks. Settings only if players can change them (client
  settings, keybinds).
- No emoji.

**What gets no bullet.**
- Tooling, generators, writeups, deploy changes, refactors, dev-only commands.
- Ports of a mod into the pack that behave the same as before (Glowing Illagers, Comfortable Campfires and Bottled
  Air in 1.1.01 changed nothing players can notice). A port that changes behavior gets a bullet about the
  behavior change only.
- Performance work players won't notice. Noticeable gains get one bullet under a performance heading ("Large
  villages generate with fewer lag spikes").

**Labels.** New = something that wasn't there. Changed = something works differently (including balance). Fixed = a
bug players could hit. Removed = something is gone (say what replaces it, if anything).

**Historic changelogs (1.0.0 to 1.0.9).** Same format and rules, but brief: an intro line and a handful of bullets
for what a player would have noticed (new mods, big systems, notable fixes), not every change. Source: the plan
docs (`plan_1.0.3.md` to `plan_1.0.9.md`), `deploy/DEPLOY_LOG.md` and `deploy/history/*.json`. Date line = the
deployed date from the log. 1.0.5 was never deployed (folded into 1.0.6), so it gets no file.

**Bad and good, side by side.**

| Dev-style or flavored (don't ship) | Player-style |
|---|---|
| Added `IntoxicatingDrinkTooltip`; Quark saturation word replaced via `[alcohol] quarkLine` | **Changed:** Alcoholic drinks show *Intoxicating Drink* in their tooltip (was "Disgusting Snack"). |
| Copper Drops loot table override (1 raw copper) | **Changed:** Copper ore drops 1 Raw Copper instead of 2 to 5. |
| Fixed SlotItemHandler.mayPickup on empty oven slots | **Fixed:** The oven's [+] button in JEI did nothing. |
| Display-name audit: 436 fixes, 116 mod names | **Fixed:** Hundreds of items, blocks and effects showed raw names (like `item.foo.bar`) or wrong capitalisation. |
| Sliced meat now fills a can at the same count, so cutting first makes your catch go twice as far! | **Changed:** Sliced meat fills a can at the same count as the whole item. |

(Check each claim against the feature's writeup before writing it; the examples above are for style, not facts.)

### 3.7 Code layout (planned)

`development/patcherMod/src/main/java/com/SaintAlfonzo/creativecommon/changelog/`:

| Class | Job |
|---|---|
| `ChangelogButtons` | `@Mod.EventBusSubscriber(value = Dist.CLIENT)`: `ScreenEvent.Init.Post` for TitleScreen / PauseScreen (button, spot picking), `ScreenEvent.Render.Post` (popup bubble) |
| `ChangelogStore` | loads version files from the resource manager, sorts versions, read marker |
| `ChangelogMarkdown` | commonmark AST -> list of blocks (title, date, paragraph, heading + optional icon, bullet + depth, rule) holding `Component`s |
| `ChangelogScreen` | version list + panel + Done, like `ModListScreen`; returns to the screen it was opened from |
| `ChangelogPanel` | `ScrollPanel` subclass: wrap, draw, icons, clicks |

Build (as built): the Shadow plugin is applied with `apply false`, only for its task type. `relocateCommonmark`
(a `ShadowJar` task over a `shade` configuration) writes `build/shade/shade-relocated.jar` with `org.commonmark`
moved to `com.SaintAlfonzo.creativeengineering.shadow.commonmark`. The source compiles against that jar
(`compileOnly`) and imports the relocated package; the `jar` task copies its classes in. So `jar -> reobfJar ->
archiveJar / installToMods` is unchanged (reobf leaves the library classes alone), and nothing in build-logic
changed. The jar gains 170 classes (about 370 KB) and `creativeengineering-NOTICE-commonmark.txt` (BSD-2-Clause).
Rebuilds stay byte-identical. Dev runs (`runClient`) would not see the library (not on the run classpath); Creative Common
is not run in dev.

## 4. Limits and decisions

- **Text lives in `kubejs/assets`, not in the Creative Common jar.** Rejected: text in the jar (a rebuild for every
  bullet, and the jar version would gate the text). Rejected: a new top-level `changelog/` folder in the instance
  (a new build_deploy category, and no F3+T reload).
- **Own screen, not Patchouli.** Patchouli is installed and has formatted books, but entries are JSON page by
  page in its own `$(l)` syntax, the page layout is small, and its book screen expects a world (locks and
  bookmarks look at the player). Rejected for authoring cost and the title-screen risk.
- **commonmark-java, not a hand parser.** Uses an existing library as asked; the shading cost is a one-time build
  change. A hand parser stays the fallback if shading fails (the subset in 3.2 is line-based, about 150 lines).
- **Not FancyMenu.** A full menu editor for one button, plus layout files to keep in step with other mods.
- **Popup bubble, not an automatic screen.** The bubble asks for attention the way Quark's does; popping the
  whole changelog open on start would get in the way of players who just want to play.
- **Families per changelog, not a fixed list** (your call, 2026-10-21). Suggested names keep versions alike; the
  lint checks shape, not names.
- **Deployed changelogs are permanent** (your call, 2026-10-21). Enforced by the history sha1 check, so a slip is
  a build error rather than a silent edit. Restyles the user asks for are allowed through
  `deploy/changelog_restyles.json` (3.6).
- **The working list is shipped as written.** The lint is the only gate, so the writing rules in 3.6 apply at the
  time of writing, not at release.

### 4.1 Open decisions

- Decided 2026-10-21: next version 1.1.01 (documents every change since 1.0.9); historic changelogs, brief (TODO
  `ui/changelog #2`); families per changelog; book icon; Quark-style update popup, acknowledged on first read;
  pause-menu button on.
- D6: bubble text. Built with the proposed "New in 1.1.01!" (lang key `creativeengineering.changelog.popup`, `%s` =
  version); alternatives "The pack was updated!" or "See what's new!" are a one-line lang change.

## 5. File map

- [../kubejs/assets/creativecommon/changelog/](../kubejs/assets/creativecommon/changelog/)
- [../development/patcherMod/src/main/java/com/SaintAlfonzo/creativecommon/changelog/](../development/patcherMod/src/main/java/com/SaintAlfonzo/creativecommon/changelog/)
- [../development/creativeCommon/build.gradle](../development/creativeCommon/build.gradle) (`shade`, `relocateCommonmark`), [../development/creativeCommon/NOTICE-commonmark.txt](../development/creativeCommon/NOTICE-commonmark.txt)
- [../tools/build_deploy.py](../tools/build_deploy.py) (`KUBEJS_CLASSES`, `CONFIG_CLASSES`, `check_changelog`, `freeze_changelog`)
- [../tools/changelog_lint.py](../tools/changelog_lint.py)
- [../tools/test_changelog.sh](../tools/test_changelog.sh), [../tools/changelog_test/](../tools/changelog_test/)
- [deploy.md](deploy.md) ("Player changelog step")
- [todo/TODO.md](todo/TODO.md) `ui/changelog #1`, `#2`

## 6. Offline checks (2026-10-21, all pass)

`bash tools/test_changelog.sh` (build the Creative Common classes first) runs:
- `ChangelogTest.java` (headless, real Creative Common classes + the relocated commonmark): version ordering (`1.0.10`
  after `1.0.9`, `1.1.01` after `1.0.10`, `1.1.01` equal to `1.1.1`), bullet detection, and Markdown -> blocks on
  the 2.3 example: kinds, title / date, label colors, bold label, italic, gold backticks, link click action
  (http/https only), sub-bullet depth, icon id, hidden HTML comment. Then every file in the changelog folder
  parses with no raw Markdown left.
- `changelog_lint.py --self-test` (24 cases: every error rule fails for its own reason, the long-bullet warning,
  the version clash, the stamp) and the lint on the real folder: 0 errors.
- `changelog_test/deploy_test.py` (scratch folder, real build_deploy functions): staging stamps `X.md` without
  touching the tree; `--snapshot` writes the shipped text and starts a fresh working list, twice is a no-op;
  editing or deleting a deployed file is an error; a tree `X.md` for the version being built is an error;
  snapshot with the payload gone rebuilds the same bytes; working list edited after staging is kept.

Also: `build_deploy.py --version 1.1.01 --dry-run` prints `changelog: .../1.1.01.md from unreleased.md` and the
payload lists `changelog/1.1.01.md`, not `unreleased.md`. The jar has the relocated classes, one manifest, the
NOTICE, and the MC overrides reobfuscated (`m_6303_`, `m_5646_`, ...).

## 7. In-game test suite (planned)

- [ ] **CL-01 button:** open the title screen -> a book button right of Singleplayer, no overlap with Quark's Q
  button or any other button; tooltip "What's New".
- [ ] **CL-02 screen:** press it -> version list newest first, the newest selected, text wraps inside the panel,
  scrollbar works with the wheel and by dragging.
- [ ] **CL-03 formatting:** family headings show their icons where given; New / Changed / Fixed / Removed labels
  colored; bold, italic and backtick text styled; sub-bullets indented; no raw Markdown visible.
- [ ] **CL-04 links:** click a link -> vanilla confirm screen; Yes opens the browser, No returns to the changelog.
- [ ] **CL-05 popup:** with a read marker older than the newest version -> the bubble bobs beside the book button
  on the title screen; open the changelog, go back -> bubble gone; restart -> still gone.
- [ ] **CL-06 update brings it back:** apply an update payload -> the bubble shows again with the new version's
  number; versions skipped since the marker carry a `*` in the list on that first visit.
- [ ] **CL-07 reload:** edit a bullet in the dev instance, F3+T, reopen -> new text.
- [ ] **CL-08 resize:** change the window size and GUI scale with the screen open -> text rewraps, nothing cut off;
  the bubble stays on screen.
- [ ] **CL-09 in development:** dev instance with bullets in `unreleased.md` -> "In development" at the top, no
  popup for it; a payload staged with `--version X` has `X.md` with the date and no `unreleased.md`.
- [ ] **CL-10 pause menu:** in a world, Esc -> the book button right of "Back to Game", the bubble too if unread;
  Done returns to the pause menu.
- [ ] **CL-11 server:** dedicated server boots with the jar (no client classes loaded server-side). Scratch server
  2026-10-21: Done in 10.8 s, `[changelog]` written to the toml, no log line from the changelog classes. Two more
  `PoseStack ... invalid dist` lines than a boot with the previous 1.1.01 dev jar (19 vs 17), both in the KubeJS load
  phase like the rest, not traced (that jar also lacks other uncommitted changes); worth a look on the real server.
- [ ] **CL-12 fresh install:** delete `config/creativecommon/changelog_seen.txt` -> the bubble shows once.
- [ ] **CL-13 tooltip not covered:** with the bubble showing, hover or Tab-focus the book button -> the bubble hides
  and the "What's New" tooltip is fully visible; it returns when the button loses hover and focus.

## 8. History

- 2026-10-21: designed (first pass: fixed families list, notes on old entries).
- 2026-10-21: revised with your answers: deployed changelogs permanent (history sha1 check), next version 1.1.01
  documents everything since 1.0.9, brief historic changelogs planned, families per changelog with an optional
  icon comment, book icon, Quark-style update popup acknowledged on first read, pause-menu button on by default.
  Nothing built.
- 2026-10-21: built. Creative Common `changelog/` (5 classes), CEConfig `[changelog]`, 5 lang keys, commonmark 0.21.0
  relocated into the jar, `changelog_lint.py`, build_deploy staging / snapshot / frozen check, `test_changelog.sh`.
  Working list started with this feature's own bullet. Changes from the design: the bob is Quark's one-pixel
  step (the design said sine), changelog files are KUBEJS class `client` (said runtime), the library is
  relocated before compiling instead of shadowing the whole jar, the read marker is git-ignored. Jar installed in
  `mods/` (md5 0dfc9245).
- 2026-10-22: audited `unreleased.md` against everything since 1.0.9 (dry-run change list, git diff from bb67d68 of
  kubejs, development/ and config, Testing rows in TODO.md). Fixed the Mortar corn yield (2 Maize = 3 Cornmeal).
  Added: baking overhaul (bases, frosting, cookie dough, oven-only pies and cookies), pie fillings in the pot,
  hand-only can servings, Canned Dough, Shulker and White Strawberry can hunger, salt yields, JEI Seasoning tab,
  fish frying, gold foods, Dog Food, tortilla, wild corn, the other hand-craft meals, Squid Ink Pasta mixing,
  Sinigang, more hand-only recipes, drink stack sizes, wine drink sound, Keg leftover overflow, more sticky note
  and label rules, baby mob XP and spawn eggs, WTHIT honey, anchor and sea pickle lines. Lint 0 errors.
  The four new server configs got bullets after the user kept them: Spice of Life (10 foods to activate, reset on
  death, 256 remembered; tier bonuses still WIP, no bullet), Create schematics 256, Netherite Backpack 8 upgrade
  slots and Looting Upgrade +5% per level, fishing experience x2 / x3 / x5.
- 2026-10-22 (doc sweep against the code): every 2026-10-22 feature has a bullet. Fixed: hand-only meals line
  (no Create recipe makes Pie Crust since the baking overhaul; Scrambled Eggs, Vegetable Omelet, Quiche and Frosting
  have Create routes through the new fluids), Dragon Bow / Crossbow lines (hits not only arrows, old value wording,
  "bleeding" is Exsanguination II), sacks "place 1" sub-bullet removed (Supplementaries' own behavior), undo refusal
  covers every block with stored data, camera bag flashes named. Added: the `/undo_excavation` logout crash fix.
  Conditional: if extra stem fruit keeps ignoring seasons (TODO `farming/crops #12`), its bullet needs "Extra fruit
  grows in any season."
- 2026-10-31: restyled the deployed 1.1.01 to 1.1.04 files to the 1.1.05 format at the user's request: feature
  families with catch-alls last, one line per bullet, multi-change bullets split, 3.6 wording. Same facts (the
  numbers in each file are unchanged). New sha1s recorded in `deploy/changelog_restyles.json`; build_deploy's frozen
  check accepts a shipped file that matches either its history sha1 or its restyle entry.
- 2026-10-31: historic changelog 1.0.9 written (TODO `ui/changelog #2`) from plan_1.0.9.md, the deploy log and the
  feature writeups, in the 1.1.05 family style. Left out as dev-only: code comments, tag and item-dictionary cleanup,
  the reload log line, server-only config sections (felsic shield, air brake), the shield class pre-load (the
  2026-09-24 shield crash was a stale jar). 1.0.0 to 1.0.8 still to write.
- 2026-10-31: historic changelogs 1.0.1 to 1.0.8 written (1.0.6 includes 1.0.5, which never deployed; 1.0.2 says it
  reached clients only, the server going from 1.0.1 to 1.0.3). Sources: plan docs, deploy log entries, git commits
  for 1.0.1 and 1.0.2 (no plans), feature writeups. Same brevity and leave-outs as 1.0.9. 1.0.0 not written.
- 2026-10-31: historic changelog 1.0.0 written at the owner's request as a complete catalog, not brief (exception to
  the 3.6 brevity rule for this one file): everything the pack adds, changes or removes against vanilla 1.19.2 and the
  stock mods, 424 bullets in 57 families. Sources: the deploy record `deploy/history/1.0.0.json` (mod list, file
  hashes), the initial commit 609cd21 (657 of 687 kubejs files and every config byte-identical to the record), and the
  deployed jar `development/creativeCommon/jar_archive/creativeengineering-1.0.0.jar` as the truth for Java (the 609cd21
  source is newer). Left out as post-deploy: everything dated 2026-09-27 in the 1.0.0-era writeups and every class
  missing from the jar (surface sticky facing, camo speed, sinking, WTHIT Run Speed, Lootr container swaps, pool
  tuner, Jetpack tooltip freeze fix, NVIDIA exit fix, Framed Copycat rename, D&D asphalt friction). Not shipped in
  1.0.0, nothing reflects it; uncertain values (structure and biome multipliers, Item Physics burn leftovers, tooltip
  lines, deployed block-runner tier contents) follow 609cd21 where the deployed copy differs. Lint 0 errors, 25 length
  warnings from sub-bullet lists.
