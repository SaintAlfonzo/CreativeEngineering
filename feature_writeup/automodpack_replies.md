# Replies to the AutoModpack developer (drafts, 2026-12-31; the owner posts them)

Rows: `releases #18`, `releases #20`. No reply names another issue, and plain confirmations stay short (owner, 2026-12-31).

## 1. New issue (Bug Report form)

**Add a title**

```text
First install from GitHub Pages loses files at random: "Connection: TE" makes the host close the connection
```

**Bug description**

````markdown
With a pack on GitHub Pages, a first install often loses a few files and stops with "One or more selected modpack objects could not be acquired". The lost files are on the site and intact, and they differ from try to try.

The cause is the `Connection: TE` header on every request. GitHub Pages reads a `Connection` header without `keep-alive` as "close": it answers one request and drops the connection with the rest of the pipeline on it. Each file then depends on retries, and some run out of them.

The fix is one line in `core/src/main/java/pl/skidam/automodpack_core/protocol/Connection.java`:

```diff
-	private static final String TE_OFFER = "TE: " + WireCodec.offeredEncodings() + "\r\nConnection: TE\r\n";
+	private static final String TE_OFFER = "TE: " + WireCodec.offeredEncodings() + "\r\nConnection: keep-alive, TE\r\n";
```

I tested it in the game: a fresh install of the same pack then got all 44 files in one join, with 0 retries.
````

**Steps to reproduce**

````markdown
1. Put a signed `export-http` pack on GitHub Pages, and point the server at it (`modpack-host = false`, `connection-mode = "HTTP"`).
2. Start a new client instance with only AutoModpack and an empty data folder.
3. Join the server and accept the download.
4. If it passes, repeat with a new instance. It is random, but both of my last two first installs failed.

The header alone shows it, without the game:

```
curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: TE" https://pages.github.com/
  Connection: close
curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: keep-alive, TE" https://pages.github.com/
  Connection: keep-alive
```
````

**Expected behavior**

````markdown
All files arrive in one join over a connection that stays open. Then the manual download screen opens for the files that need the browser.
````

**Actual behavior**

````markdown
37 of 44 files arrived. Four files from GitHub Pages were lost (1 KB to 1.5 MB), and 34 of 57 takes were retried. The other three files need the browser, but the manual download screen never opened, because it does not open when any other file is lost. After an earlier failure, joining again fetched the rest.
````

**Relevant logs**

````markdown
The full log is gone with the deleted test instance. This is the download part of it, with the long file list cut:

```
[20:39:18] [automodpack-update/INFO]: Downloading 44 files (23.5 MiB); the platforms list 33
[20:39:19] [AutoModpackHostWorker-8/ERROR]: Permanently failed to download mods/roomForTwo-0.2.0-ce-19.2-01.jar (REMOTE_SOURCE)
[20:39:19] [AutoModpackHostWorker-3/ERROR]: Permanently failed to download resourcepacks/Create Tweaks Compats.zip (REMOTE_SOURCE)
[20:39:19] [AutoModpackHostWorker-15/ERROR]: Permanently failed to download mods/creativecommon-1.3.0.jar (REMOTE_SOURCE)
[20:39:19] [AutoModpackHostWorker-10/ERROR]: Permanently failed to download options.txt (REMOTE_SOURCE)
[20:39:19] [AutoModpackHostWorker-13/INFO]: [download] resourcepacks/Engineers_GUIs_1.18.2_v.01.0.zip transfer summary: 57 takes (34 retried), 2.5 MiB over 5 lanes
[20:39:19] [automodpack-update/INFO]: Finished downloading files in 1480ms
[20:39:19] [automodpack-update/ERROR]: Remote object acquisition failed for [...]
[20:39:19] [automodpack-update/ERROR]: AutoModpack client failure [update] (automodpack.error.update) on DownloadScreen
java.io.IOException: One or more selected modpack objects could not be acquired
	at pl.skidam.automodpack_core.client.Acquisition.notAcquired(Acquisition.java:240)
	at pl.skidam.automodpack_core.client.Acquisition.downloadInBrowser(Acquisition.java:212)
	at pl.skidam.automodpack_core.client.Acquisition.download(Acquisition.java:166)
```

The same pack with the changed line:

```
[21:30:06] [automodpack-update/INFO]: Downloading 44 files (23.5 MiB); the platforms list 33
[21:30:07] [AutoModpackHostWorker-2/INFO]: [download] mods/ElytraBombing-Forge-1.19.2-1.0.0.jar transfer summary: 17 takes (0 retried), 2.9 MiB over 1 lane
[21:30:07] [automodpack-update/INFO]: Finished downloading files in 1251ms
[21:30:07] [automodpack-update/INFO]: Waiting for manual browser download of 3 CurseForge opt-out file(s)
[21:30:53] [automodpack-update/INFO]: Prepared update changes: 44 changed, 0 removed
```
````

**Minecraft & Mod Loader versions**

```text
Minecraft 1.19.2, Forge 43.3.9
```

**Minecraft launcher**

```text
ATLauncher
```

**Operating system**

```text
Ubuntu 22.04
```

**AutoModpack version**

```text
5.0.0-rc.12 (built from 031b952)
```

**Other information**

````markdown
The v5.0.0-rc.12 tag and `main` (2026-12-31) have the same line.

I also ran the jar's own `DownloadClient` against my live site, outside the game:

| | Runs that lost files | Retried takes per run | Lanes |
|---|---|---|---|
| now | 11 of 16 | 4 to 21 | 4 to 5 |
| with the change | 0 of 24 | 0 | 1 |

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
