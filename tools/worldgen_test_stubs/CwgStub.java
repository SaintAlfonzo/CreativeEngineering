// SPDX-License-Identifier: GPL-3.0-only
import dev.latvian.mods.rhino.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Shared by the worldgen Rhino harnesses (bee nests, mob spawns, wild flowers, wild crops / mushroom spawns): loads
 * Creative Worldgen's real startup core (kubejs_startup/creativeworldgen/cwg_core.js, global.CWG) after the harness
 * prelude, with ModDataPacks stubbed by the same index the jar builds: worldgen ids defined only in
 * development/creativeWorldgen/src/main/resources/packs/<mods>/ are available only while none of those mods is in the
 * harness's missing set. Call install(...) right after the prelude.
 */
public final class CwgStub {
	private CwgStub() {}

	public static final class Packs {
		final Map<String, Boolean> packOnly = new HashMap<>();

		Packs(Path res, Set<String> missing) throws IOException {
			Set<String> base = new HashSet<>();
			collect(res.resolve("data"), base);
			Path root = res.resolve("packs");
			if (!Files.isDirectory(root)) return;
			try (Stream<Path> dirs = Files.list(root)) {
				for (Path dir : dirs.filter(Files::isDirectory).toList()) {
					boolean on = Arrays.stream(dir.getFileName().toString().split("\\+")).noneMatch(missing::contains);
					Set<String> ids = new HashSet<>();
					collect(dir.resolve("data"), ids);
					for (String id : ids) if (!base.contains(id)) packOnly.merge(id, on, Boolean::logicalOr);
				}
			}
		}

		public boolean available(String id) {
			Boolean on = packOnly.get(id);
			return on == null || on;
		}

		static void collect(Path data, Set<String> out) throws IOException {
			if (!Files.isDirectory(data)) return;
			try (Stream<Path> nss = Files.list(data)) {
				for (Path nsDir : nss.filter(Files::isDirectory).toList()) {
					String ns = nsDir.getFileName().toString();
					List<Path> kinds = new ArrayList<>();
					Path worldgen = nsDir.resolve("worldgen");
					if (Files.isDirectory(worldgen)) try (Stream<Path> k = Files.list(worldgen)) { kinds.addAll(k.filter(Files::isDirectory).toList()); }
					Path modifiers = nsDir.resolve("forge").resolve("biome_modifier");
					if (Files.isDirectory(modifiers)) kinds.add(modifiers);
					for (Path kind : kinds) {
						try (Stream<Path> files = Files.walk(kind)) {
							files.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
								String rel = kind.relativize(p).toString().replace('\\', '/');
								out.add(ns + ":" + rel.substring(0, rel.length() - 5));
							});
						}
					}
				}
			}
		}
	}

	public static void install(Context cx, ScriptableObject scope, Path root, Set<String> missing) throws IOException {
		Path res = root.resolve("development/creativeWorldgen/src/main/resources");
		ScriptableObject.putProperty(scope, "__PACKS", Context.javaToJS(cx, new Packs(res, missing), scope), cx);
		cx.evaluateString(scope, String.join("\n",
			"(function () {",
			"  var orig = Java.loadClass",
			"  Java.loadClass = function (n) {",
			"    if (String(n).indexOf('ModDataPacks') >= 0) return { available: function (id) { return __PACKS.available(String(id)) } }",
			"    return orig(n)",
			"  }",
			"  if (!global.NCH.registerConfig) global.NCH.registerConfig = function () {}",
			"})()"), "cwg_stub", 1, null);
		cx.evaluateString(scope, Files.readString(res.resolve("kubejs_startup/creativeworldgen/cwg_core.js")), "cwg_core.js", 1, null);
	}
}
