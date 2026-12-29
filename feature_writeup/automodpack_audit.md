# AutoModpack security audit (2026-12-28)

**Changed 2026-12-29:** the pack is signed on the owner's machine and served from GitHub Pages (R33, R34 in
[plan_update_pipeline.md](plan_update_pipeline.md)). Where this audit's `server.toml` or signing advice differs, the plan
section "Publishing, server setup and sharing" applies.

Static read of v5.0.0-rc.11 (`e4666c2`), compared with 4.0.7, by two agents. Nothing was built or run, nothing
exploited. Not reviewed in depth: waiting-music decoding, the merge engine, nested-jar extraction. Plan:
[plan_update_pipeline.md](plan_update_pipeline.md).

## Verdict

Use v5, not 4.0.7. In rc.11 no path traversal, authentication bypass or unauthenticated file read was found. A
compromised server or stolen signing key runs code on every client; no setting prevents that.

4.0.7: its path check passes any path without `..`, so a server can write and (hash-matched) delete outside the game
folder; allocation from attacker lengths before login; no signing key.

## Findings (rc.11)

| Sev | Finding | Closing it |
|---|---|---|
| High | Server or `automodpack/credentials/signing-key` compromise = code on every client; the unknown-jar warning covers jars, not KubeJS or configs | Guard the key; `update-selected-modpack-on-launch = false` (review on join); `pin` bootstrap, not `install`; players leave "Trust this modpack" unticked |
| High until pinned | First join offers Skip, which pins whoever answered | Ship the fingerprint (`pin` bootstrap or `address#amp2=`); removing Skip needs a source patch |
| High if misconfigured | No denylist for server secrets; a wide `from-server` glob publishes `server.properties`, player lists, worlds; a custom `exclude` replaces the default list | Config below; `generate preview` before each publish |
| Medium | Server-only Forge jars ship to players (the filter reads Fabric markers) | `exclude` them by name |
| Medium | `install` bootstrap secret skips login, whitelist and bans, never expires | Never hand one out; delete `provisioning-secret` to revoke |
| Medium | Access is only as strong as Minecraft login | `online-mode=true`, `white-list=true`, `enforce-whitelist=true` |
| Medium | A network attacker with an old signed pack could roll a client back (inference) | Source patch only |
| Medium | Server picks the client's AutoModpack version (from Modrinth) | Pin, below |
| Medium | One main developer; releases unsigned, built from `main`, not the tag | Pin the jar by hash; read the diff before updating |
| Low to medium | rc.11 skips the 30 s login limit before authentication (fixed on `main`) | Next release; firewall per-IP limit |
| Low | Path denylist allows launcher files inside the game folder; SHA-1 file ids; unauthenticated pack name and size on the game port; keys readable by any server mod; private jar hashes sent to Modrinth and CurseForge | Narrow globs; neutral pack name; own OS user for the server |

## Version pin

- Client `automodpack/client.toml`: `self-updater = false`, `sync-automodpack-version = false`, `sync-versions = false`,
  `update-selected-modpack-on-launch = false`, `share-generated-modpack = false`. A server cannot override these; a
  player or an installed mod can.
- Server: `self-updater = false`, `require-automodpack = true`.
- Upgrades are then a new jar on server and clients by hand. rc.11 GitHub SHA-256:
  `171646a9aca5e4bd28b07796c14628c879d79cc7c6070fb5e302ca4752625642`.

## Hardened `automodpack/server.toml` (untested)

```toml
modpack-host = true
generate-modpack-on-start = false
require-automodpack = true
self-updater = false

[modpack]
name = "Private pack"
exclude = ["**/.*", "**/.*/**", "**/*.{tmp,disabled,bak,log,pem,key,p12,jks,env}",
  "kubejs/server_scripts/**", "server.properties",
  "{ops,whitelist,banned-players,banned-ips,usercache,usernamecache}.json",
  "world/**", "**/serverconfig/**", "**/playerdata/**", "backups/**", "simplebackups/**",
  "mods/lightmansdiscord*.jar"]

[groups.main]
selection = "REQUIRED"
from-server = ["mods/*.jar", "kubejs/**", "upstream/*.jar"]

[network]
connection-mode = "HOLEPUNCH"
disable-internal-tls = false
accept-proxy-protocol = false
fallback-downloads = false

[secrets]
validate = true
lifetime-hours = 168
```

Match `world/**` to `level-name`. Client configs go in `automodpack/host-modpack/main/`, not a `config/**` glob.

## Found on the way (not AutoModpack)

`lightmansdiscord` 0.2.0.3 registers its config, bot token included, as Forge type `SERVER` (bytecode checked). Forge
sends such configs to joining clients, so a real token reaches every player (inference, not tested in game). Local
`serverconfig/` copies found hold placeholders; the live server was not checked.
