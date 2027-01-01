# Replies to the AutoModpack developer (drafts, 2026-12-31; the owner posts them)

Rows: `releases #18`, `releases #20`. No reply names another issue, and plain confirmations stay short (owner, 2026-12-31).

## 1. New issue (Feature Request form)

**Title**

```text
Keep connections to GitHub Pages open: send "Connection: keep-alive, TE"
```

**Motivation**

````markdown
With a pack on GitHub Pages, a first install often loses a few files and stops. It happened in both of my last two, with a different set of files each time, up to 1.5 MB in size. All of them were on the site and intact. From the latest, where 37 of 44 files arrived:

```
Permanently failed to download mods/roomForTwo-0.2.0-ce-19.2-01.jar (REMOTE_SOURCE)
Permanently failed to download resourcepacks/Create Tweaks Compats.zip (REMOTE_SOURCE)
Permanently failed to download mods/creativecommon-1.3.0.jar (REMOTE_SOURCE)
Permanently failed to download options.txt (REMOTE_SOURCE)
[download] resourcepacks/Engineers_GUIs_1.18.2_v.01.0.zip transfer summary: 57 takes (34 retried), 2.5 MiB over 5 lanes
java.io.IOException: One or more selected modpack objects could not be acquired
```

The other three files need the browser, but the manual download screen never opened, because it does not open when any other file is lost. After the first failure, joining again fetched the rest.

The cause is the `Connection: TE` header on every request. GitHub Pages reads a `Connection` header without `keep-alive` as "close": it answers one request and drops the connection with the rest of the pipeline on it. Each file then depends on retries, and some run out of them.
````

**Description**

````markdown
The fix is one line in `core/src/main/java/pl/skidam/automodpack_core/protocol/Connection.java`, naming `keep-alive` next to `TE`:

```diff
-	private static final String TE_OFFER = "TE: " + WireCodec.offeredEncodings() + "\r\nConnection: TE\r\n";
+	private static final String TE_OFFER = "TE: " + WireCodec.offeredEncodings() + "\r\nConnection: keep-alive, TE\r\n";
```

The header alone shows the difference:

```
curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: TE" https://pages.github.com/
  Connection: close
curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: keep-alive, TE" https://pages.github.com/
  Connection: keep-alive
```

Results with the jar's own `DownloadClient` against my live site:

| | Runs that lost files | Retried takes per run | Lanes |
|---|---|---|---|
| now | 11 of 16 | 4 to 21 | 4 to 5 |
| with the change | 0 of 24 | 0 | 1 |

In the game, a fresh install of the same pack with the change got everything in one join. The browser screen opened for the other three files, and the client joined the server after the restart:

```
[download] mods/ElytraBombing-Forge-1.19.2-1.0.0.jar transfer summary: 17 takes (0 retried), 2.9 MiB over 1 lane
Waiting for manual browser download of 3 CurseForge opt-out file(s)
Prepared update changes: 44 changed, 0 removed
```
````

**Other information**

````markdown
This is really a bug report with a one-line fix.

AutoModpack 5.0.0-rc.12, built from 031b952, with and without this line changed; `main` had the same line on 2026-12-31. Minecraft 1.19.2, Forge 43.3.9, ATLauncher, Ubuntu 22.04.

Investigated and drafted with Claude (AI). The failure and the fix were both seen in a real client.
````

## 2. Reply to #604 (gzip ranges, closed)

> Confirmed fixed in rc.12 on my GitHub Pages site: one install and five updates in a real client, and all 44 files matched the published
> ones. Ranged downloads work too. Thank you!
>
> Drafted with Claude (AI).

## 3. Reply to #605 (links under GameMode, closed)

> Confirmed fixed with the real GameMode (Ubuntu 22.04, ATLauncher through `gamemoderun`): the links open, and all three files were
> picked up from Downloads. Thank you!
>
> Drafted with Claude (AI).

## 4. Reply to #607 (version folders, pull request)

> Tested 031b952 on 1.19.2 Forge, client and server, with a signed export on GitHub Pages and `advertised-documents-path`. It all works:
>
> - Updates from folder to folder, over 6 versions
> - Switching the folder with `/automodpack config reload` while the server runs
> - Going back a version and forward again
> - Unattended rollback after an update that could not start
>
> Not tested: `advertised-path` and the `documents` option of `export-http`.
>
> Ready to merge from my side. Thank you for building it so quickly!
>
> Drafted with Claude (AI).

## 5. Reply to #606 (the request, open)

> The pull request covers this completely, including unattended rollback. Tested and working, thank you!
>
> Drafted with Claude (AI).

## After posting

- Sections 2 to 5 were posted by the owner on 2026-12-31; section 1 is ready to post: test 14 of
  [design_server_updates.md](design_server_updates.md) (R98) passed on 2026-12-31.
- The next AutoModpack release with both #607 and the `Connection: TE` fix replaces our local build (R94). Then repeat a fresh import.
- The thank-you message with the two smaller requests (`releases #20`) is separate: [plan_update_pipeline.md](plan_update_pipeline.md).
