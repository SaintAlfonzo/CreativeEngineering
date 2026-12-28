// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.config;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The pack's config rule (feature_writeup/plan_update_pipeline.md R4). The pack ships its configs in
 * {@code pack_config/} (same paths as under {@code config/}, written by tools/build_deploy.py), never straight into
 * {@code config/}, so an update does not wipe a player's own changes unless the pack changed that file. At each start,
 * before the other mods read their configs, every pack file is applied to {@code config/}:
 * <ul>
 *   <li>target missing -> copied (a first install gets every file);</li>
 *   <li>the pack file's sha1 differs from the one last applied ({@link #STATE}) -> copied over the player's file;</li>
 *   <li>otherwise left alone (the player's edits stay).</li>
 * </ul>
 * Files listed in {@link #PLAYER_LIST} (the player's own settings, build_deploy CONFIG_CLASSES 'player') are only
 * copied when missing, with one exception: a list line {@code path,version} (tools/player_config_versions.csv) replaces
 * the player's file once when that version is higher than the one last applied (row releases #7). The player's old file is
 * kept under {@link #REPLACED}. Runs once per start, first from {@code perf.CommonMixinPlugin}'s constructor (Mixin creates
 * it before any mod is constructed and before Forge loads client and common configs), else from the mod constructor.
 * Mixin config plugins of other mods may read their file before this runs: they see the change one start later.
 */
public final class PackConfigApply {
	private static final Logger LOG = LoggerFactory.getLogger("creativecommon/pack_config");
	/** From the game folder. */
	public static final String SOURCE = "pack_config";
	/** Inside {@link #SOURCE}: paths (relative to config/) copied only when missing; never itself copied. */
	public static final String PLAYER_LIST = "_player_files.txt";
	/** Below config/: the player's own copy of a player file a version replaced (the newest one only). */
	public static final String REPLACED = "creativecommon/replaced_player_files";
	/** From the game folder: {@code path,sha1} of each pack file as last applied, {@code path,v<version>} of a player file. Never shipped. */
	public static final String STATE = "config/creativecommon/pack_config_applied.csv";
	private static final String DONE_PROPERTY = "creativecommon.packconfig.applied";

	private PackConfigApply() {
	}

	/** Once per start (a system property, so the mixin plugin's and the mod's class loaders share it). Never throws. */
	public static void applyOnce() {
		if (System.getProperty(DONE_PROPERTY) != null) return;
		System.setProperty(DONE_PROPERTY, "true");
		try {
			apply(FMLPaths.GAMEDIR.get());
		} catch (Throwable t) {
			LOG.error("Could not apply pack_config/ to config/; configs stay as they are", t);
		}
		try {
			List<String> restored = com.SaintAlfonzo.creativecommon.playersettings.SettingsBundle.applyPending(FMLPaths.GAMEDIR.get());
			if (!restored.isEmpty()) LOG.info("{} of the player's settings files restored from the server's copy: {}", restored.size(), restored);
		} catch (Throwable t) {
			LOG.error("Could not restore the player's settings", t);
		}
	}

	/** What one run did, for the log and the test harness. */
	public record Result(List<String> copied, List<String> replaced, int kept) {
	}

	public static Result apply(Path game) throws IOException {
		Path source = game.resolve(SOURCE);
		List<String> copied = new ArrayList<>(), replaced = new ArrayList<>();
		if (!Files.isDirectory(source)) return new Result(copied, replaced, 0);
		Path config = game.resolve("config");
		Path stateFile = game.resolve(STATE);
		Map<String, String> state = readState(stateFile);
		Map<String, Integer> player = readPlayerList(source.resolve(PLAYER_LIST));
		List<Path> files;
		try (Stream<Path> walk = Files.walk(source)) {
			files = walk.filter(Files::isRegularFile).sorted().toList();
		}
		int kept = 0;
		boolean stateChanged = false;
		for (Path file : files) {
			String rel = source.relativize(file).toString().replace('\\', '/');
			if (rel.equals(PLAYER_LIST)) continue;
			Path target = config.resolve(rel).normalize();
			if (!target.startsWith(config)) continue;
			if (player.containsKey(rel)) {
				int version = player.get(rel);
				boolean missing = !Files.exists(target);
				if (missing) {
					copy(file, target);
					copied.add(rel);
				} else if (version > appliedVersion(state.get(rel)) && !sha1(file).equals(sha1(target))) {
					copy(target, config.resolve(REPLACED).resolve(rel));
					copy(file, target);
					replaced.add(rel);
				} else {
					kept++;
				}
				String mark = "v" + version;
				if (version > appliedVersion(state.get(rel))) {
					state.put(rel, mark);
					stateChanged = true;
				}
				continue;
			}
			String packSha = sha1(file);
			if (!Files.exists(target)) {
				copy(file, target);
				copied.add(rel);
			} else if (!packSha.equals(state.get(rel))) {
				if (!packSha.equals(sha1(target))) {
					copy(file, target);
					replaced.add(rel);
				} else {
					kept++;
				}
			} else {
				kept++;
			}
			if (!packSha.equals(state.get(rel))) {
				state.put(rel, packSha);
				stateChanged = true;
			}
		}
		if (stateChanged) writeState(stateFile, state);
		if (!copied.isEmpty() || !replaced.isEmpty()) {
			LOG.info("pack_config: {} new file(s) copied, {} replaced because the pack changed them, {} left as they are; replaced: {}",
					copied.size(), replaced.size(), kept, replaced);
		} else {
			LOG.info("pack_config: nothing changed ({} file(s) left as they are)", kept);
		}
		return new Result(copied, replaced, kept);
	}

	private static void copy(Path from, Path to) throws IOException {
		Files.createDirectories(to.getParent());
		Path part = Files.createTempFile(to.getParent(), to.getFileName().toString() + ".", ".part");
		try {
			Files.copy(from, part, StandardCopyOption.REPLACE_EXISTING);
			try {
				Files.move(part, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (java.nio.file.AtomicMoveNotSupportedException e) {
				Files.move(part, to, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(part);
		}
	}

	private static Map<String, String> readState(Path file) throws IOException {
		Map<String, String> state = new TreeMap<>();
		if (!Files.isRegularFile(file)) return state;
		List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		for (String line : lines.subList(Math.min(1, lines.size()), lines.size())) {
			int comma = line.lastIndexOf(',');
			if (comma > 0) state.put(line.substring(0, comma), line.substring(comma + 1).trim());
		}
		return state;
	}

	private static void writeState(Path file, Map<String, String> state) throws IOException {
		StringBuilder out = new StringBuilder("path,sha1\n");
		state.forEach((path, sha) -> out.append(path).append(',').append(sha).append('\n'));
		Files.createDirectories(file.getParent());
		Path part = Files.createTempFile(file.getParent(), file.getFileName().toString() + ".", ".part");
		try {
			Files.writeString(part, out, StandardCharsets.UTF_8);
			Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(part);
		}
	}

	/** The version a state entry records for a player file; 0 for none. */
	private static int appliedVersion(String state) {
		return state != null && state.startsWith("v") ? number(state.substring(1)) : 0;
	}

	private static int number(String s) {
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	/** The pack's player files (paths below config/) and their versions; empty without pack_config/. */
	public static Map<String, Integer> playerFiles(Path game) throws IOException {
		return readPlayerList(game.resolve(SOURCE).resolve(PLAYER_LIST));
	}

	/** Player files and their versions (0 without one). */
	private static Map<String, Integer> readPlayerList(Path file) throws IOException {
		Map<String, Integer> out = new HashMap<>();
		if (!Files.isRegularFile(file)) return out;
		for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
			String s = line.trim();
			if (s.isEmpty() || s.startsWith("#")) continue;
			int comma = s.lastIndexOf(',');
			if (comma < 0) out.put(s, 0);
			else out.put(s.substring(0, comma).trim(), number(s.substring(comma + 1)));
		}
		return out;
	}

	static String sha1(Path path) throws IOException {
		try (InputStream in = Files.newInputStream(path)) {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
			byte[] buffer = new byte[1 << 16];
			for (int n; (n = in.read(buffer)) > 0; ) digest.update(buffer, 0, n);
			return HexFormat.of().formatHex(digest.digest());
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
