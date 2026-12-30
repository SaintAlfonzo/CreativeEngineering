// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** One run of the game: its console, and what can be told from outside about how it is doing. */
final class Game {
	private static final Pattern READY = Pattern.compile("Done \\([\\d.,]+s\\)! For help");
	private static final Pattern STOPPING = Pattern.compile("(\\[[^\\]]+: )?Stopping the server\\]?");
	private static final Pattern COLORS = Pattern.compile("\u001B\\[[\\d;]*m");
	private static final Duration LINGER = Duration.ofSeconds(Integer.getInteger("launcher.linger", 60));

	private final Path server;
	private final Process process;
	private final long started = System.nanoTime();
	private final long startedAt = System.currentTimeMillis();
	private final Set<Path> oldReports;
	private volatile long readyAt;
	private volatile long endingAt;        // saved or crashed: only the program itself still has to end
	private volatile boolean stoppedByCommand, crashLine, someoneJoined;
	private volatile long answeredAt;
	private boolean stopRequested, killed;
	private Thread reader;

	Game(Path server, List<String> command) throws IOException {
		this.server = server;
		oldReports = crashReports();
		ProcessBuilder start = new ProcessBuilder(command).directory(server.toFile()).redirectErrorStream(true);
		start.environment().put("CE_SERVER_LAUNCHER", "1");      // tells Creative Common that commands have a reader
		process = start.start();
		reader = new Thread(this::read, "game output");
		reader.setDaemon(true);
		reader.start();
	}

	private void read() {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
			for (String line; (line = in.readLine()) != null;) {
				System.out.println(line);
				// Only how a message begins counts: chat, /me and item names carry players' words, but never at the start.
				line = COLORS.matcher(line).replaceAll("");
				int start = line.indexOf("]: ");
				if (start < 0) continue;
				String text = line.substring(start + 3);
				if (readyAt == 0 && READY.matcher(text).lookingAt()) readyAt = System.nanoTime();
				if (STOPPING.matcher(text).matches()) stoppedByCommand = true;
				if (text.startsWith("This crash report has been saved to")) crashLine = true;
				if (text.endsWith(" joined the game")) someoneJoined = true;
				if (text.startsWith("There are ") && text.contains("players online")) answeredAt = System.nanoTime();
				if (endingAt == 0 && (crashLine || text.startsWith("ThreadedAnvilChunkStorage: All dimensions are saved"))) endingAt = System.nanoTime();
			}
		} catch (IOException ignored) {
			// the game ended
		}
	}

	void command(String line) {
		try {
			OutputStream out = process.getOutputStream();
			synchronized (this) {
				out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
				out.flush();
			}
		} catch (IOException ignored) {
			// ended meanwhile; the main loop sees that
		}
	}

	boolean running() {
		// After a crash or a finished save some mods keep the program alive for good.
		if (process.isAlive() && endingAt != 0 && since(endingAt).compareTo(LINGER) > 0) kill("it has finished but does not end");
		return process.isAlive();
	}

	boolean ready() {
		return readyAt != 0;
	}

	Duration uptime() {
		return since(started);
	}

	Duration readyFor() {
		return readyAt == 0 ? Duration.ZERO : since(readyAt);
	}

	boolean answeredSince(long nanos) {
		return answeredAt != 0 && answeredAt - nanos > 0;
	}

	boolean someoneJoined() {
		return someoneJoined;
	}

	/** Creative Common touches updater/heartbeat every few seconds from the game's main thread. */
	boolean hanging(Duration limit) {
		if (readyAt == 0 || stopRequested || stoppedByCommand) return false;      // saving may take long
		try {
			FileTime beat = Files.getLastModifiedTime(server.resolve("updater/heartbeat"));
			return beat.toMillis() > startedAt && System.currentTimeMillis() - beat.toMillis() > limit.toMillis();
		} catch (IOException e) {
			return false;
		}
	}

	/** Asks the game to stop and waits; true when it saved and ended by itself. */
	boolean stop(Duration timeout) {
		stopRequested = true;
		command("stop");
		long asked = System.nanoTime();
		while (running() && since(asked).compareTo(timeout) < 0) pause(200);
		if (process.isAlive()) kill("it did not stop in " + Settings.words(timeout));
		finish();
		return endingAt != 0 && !crashed() || !killed && !crashed();
	}

	void kill(String why) {
		killed = true;
		Launcher.log("ending the game: " + why);
		threadDump();
		process.descendants().forEach(ProcessHandle::destroyForcibly);
		process.destroyForcibly();
		try {
			process.waitFor(30, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private void threadDump() {
		try {
			Path file = server.resolve("updater/threads_" + Launcher.stamp() + ".txt");
			Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "jcmd").toString(),
					Long.toString(process.pid()), "Thread.print").redirectErrorStream(true).redirectOutput(file.toFile()).start();
			if (!p.waitFor(20, TimeUnit.SECONDS)) p.destroyForcibly();
		} catch (IOException e) {
			Launcher.log("no thread dump: " + e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** After the end: did it crash? The exit code alone does not say, 1.19.2 ends a crash in the tick loop with 0. */
	boolean crashed() {
		finish();
		if (crashLine || !oldReports.containsAll(crashReports())) return true;
		if (stopRequested) return false;
		if (stoppedByCommand && endingAt != 0) return false;     // saved; ended by hand only because it lingered
		return killed || !stoppedByCommand || process.exitValue() != 0;
	}

	private void finish() {
		try {
			reader.join(5000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private Set<Path> crashReports() {
		try (Stream<Path> files = Files.list(server.resolve("crash-reports"))) {
			return files.collect(Collectors.toSet());
		} catch (IOException e) {
			return Set.of();       // no such folder: no reports
		}
	}

	static Duration since(long nanos) {
		return Duration.ofNanos(System.nanoTime() - nanos);
	}

	static void pause(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
