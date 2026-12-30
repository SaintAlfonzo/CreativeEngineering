// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** updater/settings.properties: written with its defaults and comments on the first start, read at every start. */
record Settings(
		String site, String fingerprint, String memory, List<LocalTime> checkTimes, boolean installOnSchedule,
		List<LocalTime> restartTimes, List<Duration> warnings, Duration startTimeout, Duration healthy, Duration watch,
		Duration stopTimeout, Duration hang, int keepBackups, Duration keepBackupsFor, int crashLimit, Duration crashWindow,
		String worldEvery, String worldKeep, String worldSpace) {

	private static final String DEFAULTS = """
			# Settings of the server launcher. Changes count from the next start of the game ("serverpack restart"); site and
			# fingerprint from the next start of the launcher. Times are HH:MM in the machine's time zone, several
			# separated by commas; lengths are like 90s, 10m, 2h or 30d.

			# The pack's download site and the fingerprint of the key that signs it. Nothing else is ever installed.
			site=https://saintalfonzo.github.io
			fingerprint=

			# Memory for the game, like 8G. Empty: the -Xmx line in user_jvm_args.txt; without one the server does not start.
			memory=

			# When to look for an update, and whether to install one that is found (after the warnings below) or only to
			# tell the admins. Empty: never by itself.
			update.check=00:00
			update.install=true

			# When to restart. Empty: never by itself.
			restart.at=

			# Players are warned this long before an update or a restart; the first one starts the countdown.
			warn=10m,5m,1m,10s

			# A start that takes longer has failed.
			start.timeout=15m
			# After an update the game has to run this long before players may join, ...
			healthy.after=2m
			# ... and a crash in this time after that brings the old version and the old world back.
			watch=30m
			# A game that has not saved and stopped after this is ended.
			stop.timeout=10m
			# A game that stops answering for this long is ended and started again (needs Creative Common on the server).
			hang=3m

			# Backups made before updates, and worlds set aside by a rollback: the newest ones and everything younger stay.
			backups.keep=5
			backups.days=30d

			# World backups while people play (the Simple Backups mod, in simplebackups/): how often, how many stay, and how much
			# space they may take; the oldest go first, whichever limit comes first. Empty: what config/simplebackups-common.toml says.
			world.backups.every=2h
			world.backups.keep=10
			world.backups.space=25 GB

			# This many crashes within this time leave the server stopped.
			crash.limit=3
			crash.window=30m
			""";

	static Settings load(Path file) throws IOException {
		if (!Files.exists(file)) Files.writeString(file, DEFAULTS);
		Properties p = new Properties();
		p.load(new java.io.StringReader(DEFAULTS));
		try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			p.load(r);
		}
		String site = text(p, "site");
		while (site.endsWith("/")) site = site.substring(0, site.length() - 1);
		if (!site.matches("https?://[^/]+")) throw new IllegalArgumentException("site must be like https://example.org");
		List<Duration> warnings = new ArrayList<>();
		for (String s : list(p, "warn")) warnings.add(duration(s));
		warnings.sort(java.util.Comparator.reverseOrder());
		return new Settings(site, text(p, "fingerprint").toLowerCase(java.util.Locale.ROOT), text(p, "memory"), times(p, "update.check"),
				Boolean.parseBoolean(text(p, "update.install")), times(p, "restart.at"), List.copyOf(warnings),
				duration(text(p, "start.timeout")), duration(text(p, "healthy.after")), duration(text(p, "watch")),
				duration(text(p, "stop.timeout")), duration(text(p, "hang")), Integer.parseInt(text(p, "backups.keep")),
				duration(text(p, "backups.days")), Integer.parseInt(text(p, "crash.limit")), duration(text(p, "crash.window")),
				minutes(text(p, "world.backups.every")), checked(text(p, "world.backups.keep"), "\\d{1,5}"),
				checked(text(p, "world.backups.space"), "\\d{1,6} (MB|GB|TB)"));
	}

	private static String minutes(String s) {
		return s.isEmpty() ? s : Long.toString(Math.max(1, duration(s).toMinutes()));
	}

	private static String checked(String s, String form) {
		if (!s.isEmpty() && !s.matches(form)) throw new IllegalArgumentException("not a value for world backups: " + s);
		return s;
	}

	private static String text(Properties p, String key) {
		return p.getProperty(key, "").trim();
	}

	private static List<String> list(Properties p, String key) {
		return java.util.Arrays.stream(text(p, key).split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
	}

	private static List<LocalTime> times(Properties p, String key) {
		return list(p, key).stream().map(LocalTime::parse).toList();
	}

	static Duration duration(String s) {
		if (!s.matches("\\d{1,6}[smhd]")) throw new IllegalArgumentException("not a length of time like 90s, 10m, 2h or 30d: " + s);
		long n = Long.parseLong(s.substring(0, s.length() - 1));
		return switch (s.charAt(s.length() - 1)) {
			case 's' -> Duration.ofSeconds(n);
			case 'm' -> Duration.ofMinutes(n);
			case 'h' -> Duration.ofHours(n);
			default -> Duration.ofDays(n);
		};
	}

	static String words(Duration d) {
		long s = d.toSeconds();
		if (s % 60 == 0 && s > 0) return s == 60 ? "1 minute" : s / 60 + " minutes";
		return s == 1 ? "1 second" : s + " seconds";
	}
}
