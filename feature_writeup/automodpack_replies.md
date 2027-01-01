# Replies to the AutoModpack developer (drafts, 2026-12-31; the owner posts them)

Rows: `releases #18`, `releases #20`. No reply names another issue, and plain confirmations stay short (owner, 2026-12-31).

## 1. New issue

Title: `Connection: TE makes GitHub Pages close the connection after every answer, so first installs lose files`

> ### Bug description
>
> With a pack on GitHub Pages, a first install often fails on a few small files. Every request carries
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
> Minecraft 1.19.2, Forge 43.3.9, ATLauncher, Ubuntu 22.04. AutoModpack 5.0.0-rc.12, built from 031b952. `main` still had the same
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
> | 031b952 unchanged | 11 of 16 | 4 to 21 | 4 to 5 |
> | with the change | 0 of 24 | 0 | 1 |
>
> The changed line has been tested in that harness, not in a game yet. In plain sockets, 6 requests on one connection got 1 answer with
> `Connection: TE` (16 of 16 tries) and all 6 with `keep-alive, TE`, or with `TE` and no `Connection` header (16 of 16 each).
>
> Disclosure: investigated and drafted with Claude (AI). First seen in a real client.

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

- The next AutoModpack release with both #607 and the `Connection: TE` fix replaces our local build (R94). Then repeat a fresh import.
- The thank-you message with the two smaller requests (`releases #20`) is separate: [plan_update_pipeline.md](plan_update_pipeline.md).
