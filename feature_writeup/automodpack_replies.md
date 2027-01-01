# Replies to the AutoModpack developer (drafts, 2026-12-31; the owner posts them)

Rows: `releases #18`, `releases #20`. Order: the new issue first, since the replies to #604 and #607 name it (replace `#NEW`).

## 1. New issue

Title: `Connection: TE makes GitHub Pages close the connection after every answer, so first installs lose files`

> ### Bug description
>
> With a pack on GitHub Pages, a first install often fails on a few small files. It is not #604: that fix works. Every request carries
> `Connection: TE` (`Connection.TE_OFFER`). GitHub Pages reads a `Connection` header without `keep-alive` as "close", so it answers one
> request and drops the connection with the rest of the pipeline on it. Each file then depends on retries, and some run out of them.
>
> If the pack also has files for the browser, the manual download screen never opens, because the lost files have no page to open.
>
> ### Steps to reproduce
>
> The header alone:
>
> ```
> curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: TE" https://pages.github.com/
>   Connection: close
> curl --http1.1 -s -D - -o /dev/null -H "TE: gzip" -H "Connection: keep-alive, TE" https://pages.github.com/
>   Connection: keep-alive
> ```
>
> In the game: put a static export with several small files on GitHub Pages, and join with a client that has no stored objects. It is
> timing, so it can take a few tries.
>
> ### Expected behavior
>
> All files download over a connection that stays open.
>
> ### Actual behavior
>
> 38 of 44 files arrived. Three small ones failed, and the three browser files were never offered:
>
> ```
> Permanently failed to download options.txt (REMOTE_SOURCE)
> Permanently failed to download config/curios-client.toml (REMOTE_SOURCE)
> Permanently failed to download kubejs/client_scripts/pipeline_test.js (REMOTE_SOURCE)
> java.io.IOException: One or more selected modpack objects could not be acquired
>     at pl.skidam.automodpack_core.client.Acquisition.notAcquired(Acquisition.java:240)
> ```
>
> Joining again fetched the rest.
>
> ### Versions
>
> Minecraft 1.19.2, Forge 43.3.9, ATLauncher, Ubuntu 22.04. AutoModpack 5.0.0-rc.12 with #607 (031b952). `main` still had the same
> line on 2026-12-31.
>
> ### Other information
>
> This one change fixed it for me:
>
> ```java
> private static final String TE_OFFER = "TE: " + WireCodec.offeredEncodings() + "\r\nConnection: keep-alive, TE\r\n";
> ```
>
> Results with the jar's own `DownloadClient` against my live site, 9 files, in half of the runs with 3 more that the site answers with 404:
>
> | | Runs that lost files | Retried takes per run | Lanes |
> |---|---|---|---|
> | rc.12 with #607 | 11 of 16 | 4 to 21 | 4 to 5 |
> | with the change | 0 of 24 | 0 | 1 |
>
> The changed line has been tested in that harness, not in a game yet. In plain sockets, 6 requests on one connection got 1 answer with
> `Connection: TE` (16 of 16 tries) and all 6 with `keep-alive, TE`, or with `TE` and no `Connection` header (16 of 16 each).
>
> Disclosure: investigated and drafted with Claude (AI). First seen in a real client.

## 2. Reply to #604 (gzip ranges, closed)

> Confirmed fixed in a real client, thank you. Tested with rc.12 plus #607 (Forge 1.19.2) on GitHub Pages:
>
> - The client installed one signed version and updated through five more. No `ObjectSizeMismatchException` any more.
> - After one update I compared all 44 pack files with the published ones: identical.
> - Ranges work as well: an update rebuilt a 1.4 MiB jar from its installed version with 125 KiB over the wire.
>
> First installs from GitHub Pages can still lose files for a different reason, the `Connection: TE` header. I opened #NEW for it, with a
> one-line fix.
>
> Disclosure: drafted with Claude (AI).

## 3. Reply to #605 (links under GameMode, closed)

Before posting: confirm that "Open folder" opened the folder. The logs cannot show it; delete that line if it was not tried.

> You asked about the real GameMode: it works. Tested with rc.12 plus #607 on Ubuntu 22.04 (GNOME), started by ATLauncher through
> `gamemoderun`, where nothing opened before:
>
> - The download pages opened from the manual download screen.
> - "Open folder" opened the folder.
> - All three CurseForge files were found in Downloads and verified within 30 seconds, and the update finished.
>
> Disclosure: drafted with Claude (AI).

## 4. Reply to #607 (version folders, pull request)

> Tested against my setup, and it does everything I asked for in #606. Thank you for building it, and so quickly. It replaces my own
> patch completely.
>
> Setup: 031b952 built for 1.19.2-forge, unchanged, on client and server. Signed static export on GitHub Pages, shared `/objects/`,
> `advertised-documents-path = "/v/test-N"`, `modpack-host = false`.
>
> | Tested in the game | Result |
> |---|---|
> | Join with a fresh client | Works, apart from #NEW, which is not caused by this PR |
> | Update from one folder to the next, 6 published versions | The client followed the server each time |
> | Change the folder, then `/automodpack config reload` | Joining clients got the new version while the old one still ran |
> | Go back a version (`/v/test-9` to `/v/test-8`) and forward again | The client followed both ways, with nothing stale |
> | Server update that cannot start, unattended rollback | The server returned to the previous folder by itself, and the client could join again |
>
> Not tested: `advertised-path`, the `documents` option of `export-http` (my script lays out the folders), Windows, other Minecraft
> versions.
>
> From my side this is ready to merge. The only open point is #NEW, which affects every GitHub Pages host, with or without folders.
>
> Disclosure: tested by me, results collected and drafted with Claude (AI).

## 5. Reply to #606 (the request, open)

> #607 covers this completely, including the unattended rollback that was the reason for the request. Test results are in the pull
> request. This can be closed when it is merged.

## After posting

- The next AutoModpack release with both #607 and the fix for #NEW replaces our local build (R94). Then repeat a fresh import.
- The thank-you message with the two smaller requests (`releases #20`) is separate: [plan_update_pipeline.md](plan_update_pipeline.md).
