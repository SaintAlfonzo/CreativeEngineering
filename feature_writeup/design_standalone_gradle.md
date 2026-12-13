<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Standalone Gradle build design (2026-12-12)

**Type:** design doc ([layout.md](todo/layout.md) type d). Guides exploration and decisions before code is written;
archived once built. Row: `creative-split #18` (`python3 tools/todo.py show creative-split '#18'`; status lives
there, not here). Plan: [plan_frostbitten_standalone.md](plan_frostbitten_standalone.md).

## 1. Goal

Frostbitten Backport, and any other in-tree mod meant to be distributed on its own, can be published as a
self-contained repo that builds with only `./gradlew build`: no `build-logic/` of the pack, no root
`gradle.properties`, no `tools/`, no `mods/` or `libs/` copies. The pack's own multi-project build stays the one source
of truth for the code.

**Verdict: feasible.** A scratch prototype of Frostbitten Backport built offline in 21 s and produced classes and
resources byte-identical to the in-tree jar (section 5).

## 2. Constraints

- One source of truth: the mod's `src/` and `gradle.properties` stay under `development/<mod>/`; an export must not
  become a second place to edit.
- The in-tree build must not change behavior for the other ~50 projects (reproducible jars make that checkable,
  `ce.forge-mod.gradle:292-298`; compare with `tools/jarstamp.py`'s `STAMP_FILES` excluded).
- Privacy (PV-1 to PV-9): no machine paths in an exported file. Root `gradle.properties:8` sets
  `org.gradle.java.home` to a machine path; it must not be exported (the foojay toolchain resolver,
  `settings.gradle:26`, replaces it).
- Same toolchain as the pack: Gradle 8.1.1 (`gradle/wrapper/gradle-wrapper.properties:3`), ForgeGradle `[6.0,6.2)`
  (resolves 6.0.54) and MixinGradle `0.7.+` (resolves 0.7.38) (`build-logic/build.gradle:8-9`), Forge 43.3.9, official
  mappings (`gradle.properties:12,17`).
- Owner ruling R9 of the plan: no pack comments in the jar's files. An exported build must not carry pack-only hooks
  or comments either.

## 3. The shared plugin: generic versus pack hooks

### 3.1 `build-logic/src/main/groovy/ce.forge-mod.gradle`

| Lines | Part | Kind | Standalone |
|---|---|---|---|
| 36-40 | `eclipse`, `idea`, `net.minecraftforge.gradle` | generic | keep |
| 42-52 | property reader, `version`, `group`, `archivesName = jar_name` | generic | keep |
| 54-56 | `flatDir libs/` (copies of the pack's `mods/`, git-ignored) | pack | drop; external deps need Maven coordinates (section 6) |
| 59 | Java 17 toolchain | generic | keep |
| 61-95 | `minecraft {}` mappings, runs (client, server, gameTestServer, data) | generic | keep |
| 97 | `src/generated/resources` as a resource dir | generic | keep |
| 99-120 | `shared_sources` (Sync from `development/shared/<module>` with package rewrite) | pack | export materializes the generated copy as plain sources |
| 122-126 | Forge dependency, Mixin 0.8.5 annotation processor | generic | keep |
| 128-140 | resolution forces for Forge 43.3.9 dev runs (forgespi, log4j, securemodules) | generic | keep (fixes dev runs on any 43.x project) |
| 142-150 | UTF-8; optional `disable_target_validator` | generic | keep |
| 152-191 | `resource_guard_jars` (paths from the instance root, upstream jars git-ignored) | pack | drop |
| 193-207 | `processResources` expansion of `mods.toml` and `pack.mcmeta` | generic | keep |
| 209-224 | jar manifest (Specification/Implementation, `MixinConfigs`), `finalizedBy reobfJar` | generic | keep |
| 226-290 | build stamp: `git -C <root>` sha, dirty hash, `META-INF/ce-build.json`, `Implementation-Version` | pack | drop or optional (D2); without git it writes `1.0.0+nogit.6912311800` (epoch date, lines 247, 263) |
| 292-298 | reproducible archives | generic | keep |
| 300-321 | LICENSE/NOTICE into the jar, GPL license-file check | generic | keep (error text at 311 names a pack path; reword) |
| 323-336 | `archiveJar` into `<mod>/jar_archive/` | pack | drop |
| 338-367 | `preInstallChecks` (`python3 tools/check_all.py --fast --changed`) | pack | drop |
| 369-398 | `installToMods` (`tools/install_jar.py`, `bundled_in`, `replaces_jars`, ledger) | pack | drop |

### 3.2 Other plugins

- `ce.forge-mod-refmap.gradle:14-62`: wholly generic (MixinGradle `add`/`config`, refmap declared as a compile output,
  refmap-in-jar backstop). Keep whole.
- `ce.forge-bundle.gradle`: the Jar-in-Jar nesting and `metadata.json` are generic; member paths are Gradle project
  paths (line 39, 54, 94-97), so an exported bundle must be a multi-project build with its members.
  `bundle_external_jars` reads sha1-pinned files from git-ignored `libs/`.
- `ce.forge-repack.gradle`: repacks an upstream binary from `development/creativeDelight/upstream/` (git-ignored). Not
  exportable as a source repo (the build input is a third-party jar).
- Pack hooks outside build-logic: `tools/jarstamp.py` (reads `ce-build.json`), `tools/install_jar.py` and
  `jar_archive/installed.csv`, `tools/build_deploy.py`, mod_sides rows (`tools/check_all.py`, `build_deploy.py`).
  None run during `build`, so a standalone repo loses nothing it needs.

### 3.3 Root files

- `settings.gradle:10-27` (plugin repositories, foojay): generic. Line 11 `includeBuild 'build-logic'` and everything
  from line 29 (project list) are pack.
- `gradle.properties`: lines 6-7 and 10-17 generic; line 8 machine-specific.
- Frostbitten Backport itself: `development/frostbittenBackport/build.gradle:4-6` only applies
  `ce.forge-mod-refmap`; `gradle.properties:10-21` holds the mod keys. No compile deps, no `shared_sources`, mods.toml
  depends on Forge and Minecraft only.

## 4. Minimal standalone project for Frostbitten Backport

| File | Content |
|---|---|
| `settings.gradle` | `pluginManagement` repositories (Gradle plugin portal, Forge maven, Sponge maven), foojay 0.7.0, `rootProject.name` |
| `gradle/wrapper/*`, `gradlew`, `gradlew.bat` | the pack's wrapper (Gradle 8.1.1) |
| `gradle.properties` | `org.gradle.jvmargs=-Xmx3G`, `org.gradle.daemon=false`; root keys `minecraft_version(_range)`, `forge_version(_range)`, `loader_version_range`, `mapping_channel`, `mapping_version`; the mod's own keys (`mod_*`, `jar_name`, `mixin_configs`, `refmap_name`). No `org.gradle.java.home` |
| `build.gradle` | the "keep" rows of 3.1 plus `ce.forge-mod-refmap` (appendix A) |
| `src/`, `LICENSE.txt` | copied unchanged |

Mixin and refmap: `mixin { add sourceSets.main, refmap_name; config mixin_configs }` and the refmap output declaration
from `ce.forge-mod-refmap.gradle:42-44`. `mods.toml` expansion is unchanged from `ce.forge-mod.gradle:193-207`.

## 5. Prototype results (2026-12-12)

Built in the session scratchpad (`<scratchpad>/gradle_study/`), never in the repo; the repo's
`development/frostbittenBackport` and `build-logic` stayed clean (`git status`). Command in each case:
`./gradlew build --offline` (Java 17, shared Gradle user cache).

| Variant | Result |
|---|---|
| A. `buildscript {}` classpath with Forge + Sponge + Maven Central repos | **FAILED**: `No cached version of com.google.guava:guava:31.1-jre` / `org.slf4j:slf4j-api:1.7.30` / `slf4j-simple:1.7.30 available for offline mode` (Gradle caches per repository; the pack resolved them through the Gradle plugin portal) |
| B. Same, repos = plugin portal + Forge + Sponge (as `build-logic/settings.gradle`) | **BUILD SUCCESSFUL in 21s** (11 tasks); again with foojay 0.7.0 in `settings.gradle`: successful in 25s |
| C. `plugins { id 'net.minecraftforge.gradle' version '[6.0,6.2)'; id 'org.spongepowered.mixin' version '0.7.+' }` (appendix A) | **BUILD SUCCESSFUL in 36s**; plugin markers are cached |
| D. Verbatim copy of `build-logic/` as an included build + the mod's own `build.gradle` | **BUILD SUCCESSFUL in 54s**; but it also creates `jar_archive/`, writes the bogus `nogit` stamp, and lists `installToMods`/`preInstallChecks`, which would fail (no `tools/`) |

Jar check (variants B, C, D against `development/frostbittenBackport/build/libs/frostbittenbackport-1.0.0.jar`): same
238 entries, every class, the refmap and `frostbittenbackport-LICENSE.txt` byte-identical. Differences only:
`META-INF/ce-build.json` (absent in B and C), `MANIFEST.MF` `Implementation-Version` (no stamp), and `mods.toml`
`description` (shortened on purpose in the prototype). On a machine with an empty cache the first build needs network
(Forge, Minecraft and the decompile), as for any Forge MDK.

## 6. Options for one source of truth

| Option | How it works | For | Against |
|---|---|---|---|
| (a) Generator script `tools/export_standalone.py <mod> <out>` + template | Copies `src/`, LICENSE/NOTICE, wrapper; merges root and mod `gradle.properties` (minus `java.home`); writes `settings.gradle` and a `build.gradle` from a template | Small (one script, one template); in-tree build untouched; export can be checked in `check_all` (export to a temp dir, `--offline` build, compare classes) | The template is a second copy of the generic Forge setup: drifts from `ce.forge-mod.gradle` (e.g. a future resolution force) unless a test catches it |
| (b) Split plugin: `ce.forge-base` (generic rows of 3.1 + refmap) and `ce.forge-mod` = base + pack hooks | In-tree mods keep `id 'ce.forge-mod-refmap'`; an export ships a small `build-logic/` holding only the base files under the same plugin ids, so the mod's `build.gradle` is copied unchanged | No drift: the export runs the very code the pack runs; variant D shows the included-build layout works offline | Refactor of the plugin every project uses: must prove all jars unchanged (reproducible jars, compare excluding stamp files); still needs a copy step, i.e. (a) as a thin exporter |
| (c) `git subtree split --prefix=development/frostbittenBackport` | Pushes the mod dir's history to its own repo | Keeps history | The prefix holds no settings, wrapper, root properties or plugin, so it does not build alone; adding a `settings.gradle` inside the mod dir changes what `cd <mod> && ./gradlew` does in-tree; full history carries pack comments (against R9) and passes no privacy lint (PV rules check the current tree only) |

How each handles the harder mods:

- **shared_sources** (solRaspberryPie: `mixinplugin`): (a) and (b) write the Sync output (package already rewritten
  to `shared_base`) into the export's `src/main/java`; the export then has plain sources. (c) cannot.
- **Nested members / bundles**: (a)/(b) export a multi-project build (bundle + members as subprojects, generic part of
  `ce.forge-bundle`). Members that are repacks (`ce.forge-repack`) or that compile against pack jars do not qualify.
- **External compile deps** (`local:` flatDir coordinates): the export maps them to public Maven coordinates (Modrinth
  maven or CurseMaven) from the `url` column of `development/build_jars.csv`; `bundle_external_jars` would need a
  download-and-sha1 step or a Maven dependency. Cannot be proven offline.

## 7. Which in-tree mods qualify

From each `build.gradle` (compile deps), `gradle.properties` (`shared_sources`, `bundled_in`) and mandatory
`[[dependencies]]` in `src/main/resources/META-INF/mods.toml`:

| Tier | Mods | Notes |
|---|---|---|
| 1: Forge only, no shared sources, no external deps | `frostbittenBackport`, `roomForTwo`, `backportedYuushyaModelling` (own AT, `build.gradle:20`) | Export as is. roomForTwo and Yuushya are forks of upstream mods (`replaces_jars`): standalone publishing is a separate owner call |
| 1, but bundle members | `creativeWorldgen/members/babymobs`, `creativeWorldgen/members/terrablenderstub`, `creativeDevtools/members/perfbot` | Build alone technically; ship nested today (`bundled_in`) |
| 2: public external deps only | `solRaspberryPie` (Apple Pie, Carrot, JEI, AppleSkin; `shared_sources=mixinplugin`; Jar-in-Jar externals), `exposureBackport` (Exposure deps; KubeJS, Rhino, Create only as optional `compileOnly`), `backportedPowerGrid` (Create, Architectury mandatory), `backportedTempad` (Curios, FTB, WTHIT optional; `shared_sources=packs,upstream`), `creativeDelight/members/display` (`shared_sources=cdconfig`, FD optional) | Need the Maven mapping of section 6; tier-2 exports must be verified online |
| No: repacks | `repackedStorage`, the `ce.forge-repack` Creative Delight members | Build input is an upstream binary |
| No: pack-jar or KubeJS deps | every mod with `compileOnly project(':creative...')`; `creativeLabels` (mandatory `creativecommon`, `kubejs`) | |

## 8. Recommendation and effort

**(b) with a thin (a) exporter**, scoped to tier 1 first:

1. Split `ce.forge-mod.gradle` into `ce.forge-base.gradle` (generic rows) and the pack hooks; `ce.forge-mod` applies
   both, so no mod's `build.gradle` changes. Same split for refmap. Verify: full build before and after, every shipped
   jar identical outside `STAMP_FILES`. About 0.5 session.
2. `tools/export_standalone.py`: copies `src/`, LICENSE/NOTICE, wrapper, the base plugin files as the export's
   `build-logic/` (pack comments stripped), writes `settings.gradle` and the merged `gradle.properties`; materializes
   `shared_sources`. About 0.5 session.
3. A `check_all` entry (full tier, not `--fast`: it takes about 30 to 60 s): export Frostbitten Backport to a temp dir,
   `./gradlew build --offline`, compare classes with the in-tree jar. About 0.25 session.
4. Tier 2 (Maven coordinate mapping, Jar-in-Jar externals, online verification): about 1 session more, per owner need.

Total for tier 1: about 1.25 to 1.5 sessions. Option (a) alone would be about 0.75 session but adds the drift risk;
(c) is not recommended.

Top risks: the plugin split touches every project (mitigated by the identical-jar comparison); offline builds only
work when the repository list matches the one that filled the cache (variant A); the build stamp has no meaning
outside the pack (D2); tier-2 coordinates cannot be tested offline.

## 9. Decisions to make

| # | Question | Who decides | Needed before |
|---|---|---|---|
| D1 | Option: (b)+(a) as recommended, (a) alone, or stop at this study | owner | step 1 |
| D2 | Standalone jars: drop the build stamp, or keep it computed from the export repo's own git | owner | step 2 |
| D3 | Where exports live: generated on demand into an untracked folder, or pushed to a public repo per mod (and who pushes) | owner | step 2 |
| D4 | Export history: fresh commits per export (recommended) or subtree split | owner | step 2 |
| D5 | Tier 2 dependency source: Modrinth maven or CurseMaven | owner | step 4 |
| D6 | Export extras: README, issue link (R8 repo link), `.gitignore` | owner | step 2 |

## 10. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| | none yet | | |

## 11. Build steps handed over

Rows are written after D1 (intake). Steps 1 to 4 of section 8.

## Appendix A: prototype `build.gradle` (variant C)

`settings.gradle` holds the three plugin repositories of `build-logic/settings.gradle`, foojay 0.7.0 and
`rootProject.name = 'frostbittenbackport'`.

```groovy
// SPDX-License-Identifier: GPL-3.0-only
plugins {
	id 'eclipse'
	id 'idea'
	id 'net.minecraftforge.gradle' version '[6.0,6.2)'
	id 'org.spongepowered.mixin' version '0.7.+'
}

def prop = { String k -> project.findProperty(k)?.toString() }
def modId = prop('mod_id')
version = prop('mod_version')
group = prop('mod_group_id')
base { archivesName = prop('jar_name') }
java.toolchain.languageVersion = JavaLanguageVersion.of(17)

minecraft {
	mappings channel: prop('mapping_channel'), version: prop('mapping_version')
	copyIdeResources = true
	runs {
		configureEach {
			workingDirectory project.file('run')
			property 'forge.logging.console.level', 'debug'
			mods { "${modId}" { source sourceSets.main } }
		}
		client {}
		server { args '--nogui' }
	}
}

mixin {
	add sourceSets.main, prop('refmap_name')
	config prop('mixin_configs')
}

dependencies {
	minecraft "net.minecraftforge:forge:${prop('minecraft_version')}-${prop('forge_version')}"
	annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'
}

configurations.configureEach {
	resolutionStrategy.force 'net.minecraftforge:forgespi:6.0.0', 'net.minecraftforge:unsafe:0.2.0',
			'org.apache.logging.log4j:log4j-api:2.17.0', 'org.apache.logging.log4j:log4j-core:2.17.0'
	exclude group: 'net.minecraftforge', module: 'securemodules'
	exclude group: 'net.minecraftforge', module: 'modlauncher'
	exclude group: 'org.slf4j', module: 'slf4j-simple'
}

tasks.withType(JavaCompile).configureEach { options.encoding = 'UTF-8' }
tasks.named('compileJava', JavaCompile).configure {
	outputs.file(new File(temporaryDir, 'compileJava-refmap.json')).withPropertyName('mixinRefmap')
}

tasks.withType(ProcessResources).configureEach {
	def p = ['minecraft_version', 'minecraft_version_range', 'forge_version', 'forge_version_range', 'loader_version_range',
			 'mod_id', 'mod_name', 'mod_license', 'mod_version', 'mod_authors', 'mod_description'].collectEntries { [(it): prop(it)] }
	inputs.properties p
	filesMatching(['META-INF/mods.toml', 'pack.mcmeta']) { expand p + [project: project] }
}

tasks.withType(AbstractArchiveTask).configureEach {
	preserveFileTimestamps = false
	reproducibleFileOrder = true
}

tasks.named('jar', Jar).configure {
	manifest {
		attributes('Specification-Title': modId, 'Specification-Vendor': prop('mod_authors'), 'Specification-Version': '1',
				'Implementation-Title': project.name, 'Implementation-Version': project.jar.archiveVersion,
				'Implementation-Vendor': prop('mod_authors'), 'MixinConfigs': prop('mixin_configs'))
	}
	from(projectDir) { include 'LICENSE.txt'; rename { "${prop('jar_name')}-${it}" } }
	finalizedBy 'reobfJar'
}
```
