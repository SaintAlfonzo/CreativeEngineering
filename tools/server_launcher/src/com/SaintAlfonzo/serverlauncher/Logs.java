// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * serverpack logs: the logs of the last day in one zip for a bug report, with addresses, player names, ids, invite
 * fingerprints, tokens and home folders masked. The same files and masks as tools/collect_amp_logs.py, which
 * launcher_test.py compares. Reads line by line: a debug log can be larger than the launcher's memory.
 */
final class Logs {
	private static final List<String> WANTED = List.of("logs/latest.log", "logs/debug.log", "logs/launcher_log.txt", "logs/kubejs/startup.log",
			"logs/kubejs/server.log", "logs/kubejs/client.log", "updater/launcher.log", "updater/state.json", "updater/status.json",
			"updater/settings.properties", "automodpack/server.toml", "automodpack/client.toml", "automodpack/helper/last-helper-run.log",
			"automodpack/helper/last-gui-run.log");
	private static final long DAY = 24 * 3600_000L;
	private static final Pattern NAMES = Pattern.compile("Setting user: (\\w{2,16})|UUID of player (\\w{2,16}) is|\\]: (\\w{2,16}) joined the game"
			+ "|(\\w{2,16}) has not installed AutoModpack|\\]: (\\w{2,16})\\[/|command from (?!console:|game:)(\\w{2,16}):");

	private record Mask(Pattern what, String with) {
		Mask(String what, String with) {
			this(Pattern.compile(what), with);
		}
	}

	private static final List<Mask> MASKS = List.of(
			new Mask("(--(?:accessToken|uuid|username|xuid|clientId)[= ,]+)[^ ,\\]]+", "$1***"),
			new Mask("((?:secret|token|password)[\"']?\\s*[=:]\\s*[\"']?)[^\\s\"',}]+", "$1***"),
			new Mask("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}", "<uuid>"),
			new Mask("\\b(amp[12]=)[0-9a-f]{64}", "$1<fingerprint>"),
			new Mask("(/\\[)[0-9a-fA-F:.%]+(\\]:\\d)", "$1<address>$2"),
			new Mask("\\b(?!127\\.0\\.0\\.1\\b)(?!0\\.0\\.0\\.0\\b)(?:\\d{1,3}\\.){3}\\d{1,3}\\b(?![-+\\w])", "<address>"),
			new Mask("(/home/|/Users/|C:\\\\Users\\\\)[^/\\\\\\s:\"']+", "$1<user>"));

	private interface Line {
		void take(String line) throws IOException;
	}

	private Logs() {}

	/** Writes updater/logs/&lt;time&gt;_&lt;label&gt;.zip; what to tell the admins. */
	static String collect(Path server, String label) throws IOException {
		if (!label.matches("[A-Za-z0-9_-]{1,40}")) throw new IllegalArgumentException("a name for the logs has only letters, digits, - and _");
		List<String> found = files(server);
		if (found.isEmpty()) throw new IOException("there are no logs yet");
		TreeSet<String> names = new TreeSet<>();
		for (String f : found) {
			lines(server.resolve(f), line -> {
				for (Matcher m = NAMES.matcher(line); m.find();) {
					for (int i = 1; i <= m.groupCount(); i++) if (m.group(i) != null) names.add(m.group(i));
				}
			});
		}
		List<Mask> masks = new ArrayList<>(MASKS);
		int n = 0;
		for (String name : names) masks.add(new Mask("\\b" + Pattern.quote(name) + "\\b", "<player" + ++n + ">"));
		String file = "updater/logs/" + Launcher.stamp() + "_" + label + ".zip";
		Path out = server.resolve(file), part = out.resolveSibling(out.getFileName() + ".part");
		Files.createDirectories(out.getParent());
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(part), StandardCharsets.UTF_8)) {
			for (String f : found) {
				zip.putNextEntry(new ZipEntry(f.endsWith(".gz") ? f.substring(0, f.length() - 3) : f));
				lines(server.resolve(f), line -> {
					String masked = line;
					for (Mask m : masks) masked = m.what.matcher(masked).replaceAll(m.with);
					zip.write((masked + "\n").getBytes(StandardCharsets.UTF_8));
				});
				zip.closeEntry();
			}
		} catch (IOException | RuntimeException e) {
			Files.deleteIfExists(part);
			throw e;
		}
		Files.move(part, out, StandardCopyOption.REPLACE_EXISTING);
		return "logs saved on the server: " + file + " (" + found.size() + " files, " + names.size() + " player name(s) masked)";
	}

	/** The wanted files that exist, and the game's older logs and crash reports of the last day. */
	private static List<String> files(Path server) throws IOException {
		List<String> found = new ArrayList<>();
		for (String f : WANTED) if (Files.isRegularFile(server.resolve(f))) found.add(f);
		for (String folder : List.of("logs", "crash-reports")) {
			if (!Files.isDirectory(server.resolve(folder))) continue;
			try (Stream<Path> all = Files.list(server.resolve(folder))) {
				for (Path p : all.sorted().toList()) {
					String name = p.getFileName().toString(), f = folder + "/" + name;
					if ((name.endsWith(".log.gz") || name.endsWith(".txt")) && !found.contains(f) && Files.isRegularFile(p)
							&& System.currentTimeMillis() - Files.getLastModifiedTime(p).toMillis() < DAY) found.add(f);
				}
			}
		}
		return found;
	}

	private static void lines(Path file, Line to) throws IOException {
		try (InputStream raw = Files.newInputStream(file); InputStream in = file.toString().endsWith(".gz") ? new GZIPInputStream(raw) : raw;
				BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			for (String line; (line = reader.readLine()) != null;) to.take(line);
		}
	}
}
