// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Starts and watches the game server, and updates it from the pack's signed download site
 * (feature_writeup/design_server_updates.md). Runs outside the game, so it can bring back a version that crashes.
 *
 * <p>java -jar updater/launcher.jar &lt;the command that starts the game&gt;, from the server's folder; with --install instead of
 * a command it puts the newest version into a new server and ends; with --logs [name] it saves the logs for a bug report, also
 * while no server runs. Exit codes: 0 stopped by
 * a command, 3 gave up (needs a person), 1 could not start.
 */
public final class Launcher {
	static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss");
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final int GAVE_UP = 3;
	private static final String JAVA_OPTIONS = "user_jvm_args.txt";
	private static final String HELP = "serverpack check | update [now|<minutes>] | cancel | rollback [now|<minutes>] | restart [now|<minutes>] | stop [now|<minutes>] | status | logs [name] | "
			+ "world list | world restore <name> [now|<minutes>]";
	private static Path logFile;

	private enum Kind {
		UPDATE, RESTART, ROLLBACK, WORLD, STOP
	}

	/** Something that needs the game stopped, and when. */
	private static final class Job {
		final Kind kind;
		final Duration in;
		final long at;                          // System.nanoTime
		final Deque<Duration> warnings = new ArrayDeque<>();
		Pack pack;
		Installer.Plan plan;
		Path from;
		boolean announced;                      // players are already sent to the new version

		Job(Kind kind, Duration in, List<Duration> warnings) {
			this.kind = kind;
			this.in = in;
			this.at = System.nanoTime() + in.toNanos();
			for (Duration w : warnings) if (w.compareTo(in) <= 0) this.warnings.add(w);
		}

		Duration left() {
			return Duration.ofNanos(at - System.nanoTime());
		}
	}

	/** What a background check found; run on the main loop. */
	private interface Found {
		void run() throws IOException;
	}

	private static final Duration EARLY = Duration.ofMinutes(1);
	private final Path server, updater, stateFile, closed;
	private Settings settings;
	private final Site site;
	private final Installer installer;
	private final List<String> command;
	private final ConcurrentLinkedQueue<String> typed = new ConcurrentLinkedQueue<>();
	private final ConcurrentLinkedQueue<Found> found = new ConcurrentLinkedQueue<>();
	private final Deque<Long> crashes = new ArrayDeque<>();
	private State state;
	private volatile Game game;
	private volatile boolean shuttingDown;
	private boolean busy;                     // a check or download runs in the background
	private boolean collecting;               // the logs are being saved in the background
	private Job job;
	private boolean trialAfterRollback;       // the old version was just put back: if it fails too, give up
	private LocalDateTime lastTick = LocalDateTime.now();
	private final JsonArray messages = new JsonArray();
	private long messageAt;

	public static void main(String[] args) throws Exception {
		Path server = Path.of("").toAbsolutePath();
		Path updater = Files.createDirectories(server.resolve("updater"));
		logFile = updater.resolve("launcher.log");
		if (args.length == 0) {
			System.err.println("usage, from the server's folder: java -jar updater/launcher.jar <the command that starts the game>");
			System.exit(1);
		}
		if (args[0].equals("--logs")) {
			try {
				System.out.println(Logs.collect(server, args.length > 1 ? args[1] : "logs"));
			} catch (IOException | IllegalArgumentException e) {
				System.err.println("no logs saved: " + e.getMessage());
				System.exit(1);
			}
			return;
		}
		try (FileChannel lock = FileChannel.open(updater.resolve(".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
			FileLock held = lock.tryLock();
			if (held == null) throw new IOException("another launcher already runs this server");
			Launcher launcher = new Launcher(server, updater, Arrays.asList(args));
			int code = args[0].equals("--install") ? launcher.install() : launcher.run();
			System.exit(code);
		} catch (IOException | IllegalArgumentException | java.time.DateTimeException e) {
			log("cannot start: " + e.getMessage());
			System.exit(1);
		}
	}

	private Launcher(Path server, Path updater, List<String> command) throws IOException {
		this.server = server;
		this.updater = updater;
		stateFile = updater.resolve("state.json");
		closed = updater.resolve("closed");
		settings = Settings.load(updater.resolve("settings.properties"));
		site = new Site(settings.site(), settings.fingerprint());
		installer = new Installer(server, settings.site());
		state = State.load(stateFile);
		this.command = new ArrayList<>(command);
	}

	/** The game's command with the memory setting; it has to come after the file with the Java options to count. */
	private List<String> gameCommand() throws IOException {
		List<String> out = new ArrayList<>(command);
		Path own = server.resolve(JAVA_OPTIONS);
		if (!settings.memory().isEmpty()) {
			out.removeIf(a -> a.startsWith("-Xmx"));
			out.add(out.indexOf("@" + JAVA_OPTIONS) < 0 ? 1 : out.indexOf("@" + JAVA_OPTIONS) + 1, "-Xmx" + settings.memory());
		} else if (out.stream().noneMatch(a -> a.startsWith("-Xmx"))
				&& (!Files.exists(own) || Files.readAllLines(own).stream().noneMatch(l -> l.strip().startsWith("-Xmx")))) {
			throw new IOException("no memory is set for the game: fill in memory= in updater/settings.properties");
		}
		return out;
	}

	/** Before every start: takes in changed settings and gives the world backups their limits. Returns the game's command. */
	private List<String> prepare() throws IOException {
		Settings before = settings;
		List<String> out;
		try {
			settings = Settings.load(updater.resolve("settings.properties"));
			out = gameCommand();
		} catch (IOException | IllegalArgumentException | java.time.DateTimeException e) {
			if (game == null) throw e;
			settings = before;
			out = gameCommand();
			log("settings.properties: " + e.getMessage() + "; the settings from before stay");
		}
		Path backups = server.resolve("config/simplebackups-common.toml");
		if (Files.exists(backups)) {
			String old = Files.readString(backups), text = old;
			text = value(text, "timer", settings.worldEvery());
			text = value(text, "backupsToKeep", settings.worldKeep());
			text = value(text, "maxDiskSize", settings.worldSpace().isEmpty() ? "" : '"' + settings.worldSpace() + '"');
			if (!text.equals(old)) Files.writeString(backups, text);
		}
		return out;
	}

	private static String value(String toml, String key, String value) {
		return value.isEmpty() ? toml : toml.replaceAll("(?m)^" + key + " = .*$", key + " = " + value);
	}

	/** A new server: everything of the newest version. */
	private int install() throws IOException {
		if (state.installed != null) throw new IOException("the pack is already installed; start the server and use: serverpack update");
		List<String> folders = site.folders();
		if (folders.isEmpty()) throw new IOException("nothing is published yet");
		Pack pack = site.pack(folders.get(0));
		Installer.Plan plan = installer.plan(null, pack);
		if (!plan.hand.isEmpty()) {
			throw new IOException("these files allow no automatic download; put them into updater/drop/ first: " + String.join(", ", plan.hand));
		}
		log("downloading " + pack.label() + ": " + plan.write.size() + " files, " + (plan.write.values().stream().mapToLong(e -> e.size).sum() >> 20) + " MB");
		installer.fetch(plan, site);
		installer.apply(plan, pack);
		state.installed = pack;
		state.save(stateFile);
		Disk.deleteTree(installer.staging());
		log("installed " + pack.label());
		return 0;
	}

	// ── main loop ──

	private int run() throws IOException {
		Runtime.getRuntime().addShutdownHook(new Thread(this::shutDown, "shutdown"));
		Thread console = new Thread(this::readConsole, "console");
		console.setDaemon(true);
		console.start();
		installer.finishWorld();
		if (state.phase == State.Phase.RESTORING) {
			log("a return to the old version was cut off; doing it again");
			goBack(installer.backups().resolve(state.backup), true, "return to the old version");
		} else if (state.phase == State.Phase.APPLYING) {
			log("an update was cut off while it changed files; putting the old files back");
			installer.restoreFiles(installer.backups().resolve(state.backup));
			state.phase = State.Phase.NONE;
			state.save(stateFile);
		}
		if (state.phase == State.Phase.NONE) installer.prune(settings.keepBackups(), settings.keepBackupsFor(), state.backup);
		while (true) {
			if (shuttingDown) return 0;
			setClosed(state.phase == State.Phase.CHECKING);
			// Stopped in the last minute of a countdown: the game must not send players to a version it does not run.
			if ((state.phase == State.Phase.NONE || state.phase == State.Phase.WATCHING) && state.installed != null
					&& state.installed.folder != null) installer.name(state.installed);
			trimRecordings();
			Files.deleteIfExists(updater.resolve("request.json"));
			game = new Game(server, prepare());
			Job due = watch();
			if (shuttingDown) {
				while (true) Game.pause(1000);      // the shutdown hook ends the program
			}
			if (due == null) {
				int code = ended();
				if (code >= 0) return code;
				continue;
			}
			if (due.kind == Kind.STOP) {
				stopGame();
				return 0;
			}
			perform(due);
		}
	}

	/** Runs the game until it ends (null) or a job is due. A failed first start after an update ends the game here too. */
	private Job watch() throws IOException {
		long asked = 0;
		while (game.running()) {
			Game.pause(200);
			for (Found f; (f = found.poll()) != null;) f.run();
			for (String line; (line = typed.poll()) != null;) handle(line, "console");
			request();
			schedule();
			if (!game.ready()) {
				if (game.uptime().compareTo(settings.startTimeout()) > 0) game.kill("it did not start within " + Settings.words(settings.startTimeout()));
				continue;
			}
			if (game.hanging(settings.hang())) game.kill("it has not answered for " + Settings.words(settings.hang()));
			if (state.phase == State.Phase.CHECKING || trialAfterRollback) {
				if (game.readyFor().compareTo(settings.healthy()) >= 0) {
					if (asked == 0) {
						asked = System.nanoTime();
						game.command("list");       // answered by the game's main thread
					} else if (game.answeredSince(asked)) {
						passed();
					} else if (Game.since(asked).compareTo(settings.hang()) > 0) game.kill("it started but does not answer");
				}
			}
			if (state.phase == State.Phase.WATCHING && System.currentTimeMillis() > state.watchUntil) {
				state.phase = State.Phase.NONE;
				state.save(stateFile);
				tell(state.installed.label() + " ran for " + Settings.words(settings.watch()) + " without a crash; the update is finished");
				installer.prune(settings.keepBackups(), settings.keepBackupsFor(), state.backup);
			}
			if (job != null && countDown()) {
				Job due = job;
				job = null;
				return due;
			}
		}
		return null;
	}

	private void passed() throws IOException {
		if (trialAfterRollback) {
			trialAfterRollback = false;
			tell("the server is back on " + state.installed.label());
			return;
		}
		state.phase = State.Phase.WATCHING;
		state.watchUntil = System.currentTimeMillis() + settings.watch().toMillis();
		state.save(stateFile);
		setClosed(false);
		tell("now running " + state.installed.label() + "; watching it for " + Settings.words(settings.watch()));
	}

	/** The game ended without being asked by the launcher. Returns an exit code, or -1 to start again. */
	private int ended() throws IOException {
		boolean crashed = game.crashed();
		withdraw(job);
		if (!crashed) {
			log("the game was stopped by a command");
			return 0;
		}
		report();
		if (trialAfterRollback) {
			log("GIVING UP: the version from before the update does not run either. Nothing more is changed; see logs/ and crash-reports/");
			return GAVE_UP;
		}
		if (state.phase != State.Phase.NONE) {
			boolean played = game.someoneJoined();
			tell(state.installed.label() + (state.phase == State.Phase.CHECKING ? " did not start" : " crashed shortly after the update")
					+ "; going back to the version and world from before");
			goBack(installer.backups().resolve(state.backup), played, "crash after an update");
			return -1;
		}
		long now = System.nanoTime();
		crashes.add(now);
		crashes.removeIf(t -> now - t > settings.crashWindow().toNanos());
		if (crashes.size() >= settings.crashLimit()) {
			log("GIVING UP: " + crashes.size() + " crashes within " + Settings.words(settings.crashWindow()));
			return GAVE_UP;
		}
		tell("the game crashed; starting it again");
		return -1;
	}

	// ── jobs ──

	private boolean countDown() {
		Duration left = job.left();
		String what = switch (job.kind) {
			case UPDATE -> "Server update to " + job.pack.version;
			case ROLLBACK -> "Server goes back to the version before";
			case WORLD -> "Server restores a saved world";
			case STOP -> "Server stops";
			case RESTART -> "Server restart";
		};
		Duration due = null;
		while (!job.warnings.isEmpty() && left.compareTo(job.warnings.peek()) <= 0) due = job.warnings.poll();
		if (job.kind == Kind.UPDATE && !job.announced && !left.isNegative() && !left.isZero() && left.compareTo(EARLY) <= 0) {
			announce(left);
			if (due != null && due.compareTo(EARLY) == 0) due = null;      // the last chance line said it
		}
		if (due != null && !left.isNegative()) {
			String advice = job.kind == Kind.UPDATE && due.compareTo(EARLY) > 0
					? ". Leave near the restart and rejoin to download the update early, or wait until the server restarts" : "";
			game.command("say " + what + " in " + Settings.words(due) + advice);
		}
		return left.isNegative() || left.isZero();
	}

	/** From here a join is told the new version, downloads it and is then turned away until the server runs it. */
	private void announce(Duration left) {
		long seconds = Math.min(EARLY.toSeconds(), (left.toMillis() + 999) / 1000);
		try {
			installer.name(job.pack);
			Files.writeString(closed, "The server is about to restart for an update. Your game can download it now; join again in a few minutes.\n");
			job.announced = true;
		} catch (IOException e) {
			log("players cannot be sent to the new version early: " + e);
			return;
		}
		game.command("automodpack config reload");
		game.command("say server updating in " + seconds + " seconds, leave and rejoin now to predownload update");
	}

	/** Back to the version the server runs, after a countdown that was canceled or cut short. */
	private void withdraw(Job planned) throws IOException {
		if (planned == null || !planned.announced) return;
		planned.announced = false;
		if (state.installed != null && state.installed.folder != null) installer.name(state.installed);
		setClosed(false);
	}

	private boolean stopGame() {
		log("stopping the game");
		boolean clean = game.stop(settings.stopTimeout());
		if (!clean) report();
		return clean;
	}

	private void perform(Job due) throws IOException {
		boolean clean = stopGame();
		// Before anything is saved: the backup must hold the old version's address.
		withdraw(due);
		if (due.kind == Kind.RESTART) return;
		if (!clean) {
			tell("the game did not stop cleanly, so nothing was changed; starting it again");
			return;
		}
		switch (due.kind) {
			case UPDATE -> update(due);
			case ROLLBACK -> goBack(due.from, true, "rollback by command");
			case WORLD -> {
				try {
					Installer.Backup info = installer.info(due.from);
					String id = installer.backUp(state.installed, new Installer.Plan(), "before_world_restore", "world restore");
					// The world in use is safe in the backup just made, and goes there again if the restored one crashes.
					installer.restoreWorld(due.from.resolve("world"), "replaced", false, state.installed, "world restore");
					begin(state.installed, id);
					log("restored the world of " + due.from.getFileName() + " (" + (info.installed == null ? "?" : info.installed.label()) + ")");
				} catch (IOException e) {
					installer.finishWorld();
					tell("the world was not restored: " + e.getMessage());
				}
			}
			default -> {}
		}
	}

	private void begin(Pack pack, String backup) throws IOException {
		state.installed = pack;
		state.backup = backup;
		state.phase = State.Phase.CHECKING;
		state.save(stateFile);
	}

	private void update(Job due) throws IOException {
		Pack before = state.installed;
		String id;
		try {
			// Planned again on the stopped game: a config it wrote while stopping counts.
			due.plan = installer.plan(before, due.pack);
			if (!due.plan.hand.isEmpty()) throw new IOException("missing by hand: " + String.join(", ", due.plan.hand));
			installer.fetch(due.plan, site);
			log("backing up the world and " + (due.plan.write.size() + due.plan.remove.size()) + " files");
			id = installer.backUp(before, due.plan, (before == null ? "first" : before.folder) + "_to_" + due.pack.folder, "update");
		} catch (IOException e) {
			tell("update stopped before anything was changed: " + e.getMessage());
			return;
		}
		state.backup = id;
		state.phase = State.Phase.APPLYING;
		state.save(stateFile);
		try {
			installer.apply(due.plan, due.pack);
		} catch (IOException e) {
			log("the update failed: " + e + "; putting the old files back");
			installer.restoreFiles(installer.backups().resolve(id));
			state.phase = State.Phase.NONE;
			state.save(stateFile);
			tell("update failed, still on the old version: " + e.getMessage());
			return;
		}
		begin(due.pack, id);
		Disk.deleteTree(installer.staging());
		log("installed " + due.pack.label() + ": " + due.plan.write.size() + " files written, " + due.plan.remove.size() + " removed");
	}

	/** Files and world from before; the present world is set aside when somebody may have played in it. */
	private void goBack(Path backup, boolean played, String reason) throws IOException {
		Installer.Backup info = installer.info(backup);
		Pack left = state.installed;
		state.backup = backup.getFileName().toString();
		state.phase = State.Phase.RESTORING;
		state.save(stateFile);
		installer.restoreFiles(backup);
		if (info.world) {
			installer.restoreWorld(backup.resolve("world"), left == null ? "world" : left.folder, played, left, reason);
			if (played) tell("the world as it was is kept: serverpack world list");
		}
		boolean samePack = left != null && info.installed != null && left.number == info.installed.number;
		if (left != null && !samePack && !state.bad.contains(left.number)) state.bad.add(left.number);
		state.installed = info.installed;
		state.phase = State.Phase.NONE;
		state.save(stateFile);
		trialAfterRollback = true;
	}

	// ── commands and schedule ──

	private void readConsole() {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in))) {
			for (String line; (line = in.readLine()) != null;) {
				String bare = line.strip().replaceFirst("^/", "");
				if (bare.equals("serverpack") || bare.startsWith("serverpack ")) typed.add(bare.substring("serverpack".length()).strip());
				else if (game != null) game.command(line);
			}
		} catch (IOException ignored) {
			// no console
		}
	}

	/** The in-game command leaves its words in updater/request.json. */
	private void request() {
		Path file = updater.resolve("request.json");
		if (!Files.exists(file)) return;
		try {
			JsonObject r = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			Files.delete(file);
			handle(r.get("command").getAsString(), r.has("by") ? r.get("by").getAsString() : "game");
		} catch (IOException | RuntimeException e) {
			log("unreadable request: " + e.getMessage());
			try {
				Files.deleteIfExists(file);
			} catch (IOException ignored) {
				// tried again on the next round
			}
		}
	}

	private void handle(String line, String by) {
		log("command from " + by.replaceAll("[^A-Za-z0-9_ ]", "?") + ": " + line.replaceAll("\\p{Cntrl}", "?"));
		String[] w = line.isEmpty() ? new String[]{"help"} : line.split("\\s+");
		String arg = w.length > 1 ? w[1] : "";
		boolean settled = state.phase != State.Phase.CHECKING && !trialAfterRollback;
		if (!settled && !List.of("status", "help", "stop", "cancel", "logs").contains(w[0])) {
			tell("wait until the running version has passed its first check");
			return;
		}
		try {
			switch (w[0]) {
				case "check" -> look(false, false, null);
				case "update" -> look(true, true, arg.isEmpty() ? null : delay(arg));
				case "cancel" -> {
					tell(job == null ? "nothing to cancel" : "canceled");
					if (job != null) game.command("say Canceled: the server keeps running");
					boolean sent = job != null && job.announced;
					withdraw(job);
					if (sent) game.command("automodpack config reload");
					job = null;
				}
				case "restart" -> plan(new Job(Kind.RESTART, arg.isEmpty() ? lead() : delay(arg), settings.warnings()));
				case "stop" -> plan(new Job(Kind.STOP, arg.isEmpty() ? Duration.ZERO : delay(arg), settings.warnings()));
				case "rollback" -> {
					Path back = lastUpdate();
					if (back == null) tell("there is no update to go back from");
					else {
						Job j = new Job(Kind.ROLLBACK, arg.isEmpty() ? lead() : delay(arg), settings.warnings());
						j.from = back;
						plan(j);
						tell("going back to " + installer.info(back).installed.label() + " and its world; the present world is set aside");
					}
				}
				case "world" -> world(w);
				case "status" -> tell(status());
				case "logs" -> logs(arg.isEmpty() ? "logs" : arg);
				default -> tell(HELP);
			}
		} catch (IOException | IllegalArgumentException e) {
			tell(e.getMessage());
		}
	}

	private void world(String[] w) throws IOException {
		List<Path> aside = installer.list(installer.setAside());
		if ((w.length == 3 || w.length == 4) && w[1].equals("restore")) {
			Path from = aside.stream().filter(p -> p.getFileName().toString().equals(w[2])).findFirst().orElse(null);
			if (from == null) throw new IllegalArgumentException("no such world; see: serverpack world list");
			installer.info(from);
			Job j = new Job(Kind.WORLD, w.length == 3 ? lead() : delay(w[3]), settings.warnings());
			j.from = from;
			plan(j);
			tell("restoring " + w[2] + "; the present world goes into a backup");
		} else tell(aside.isEmpty() ? "no world is set aside" : "set aside: " + String.join(", ", aside.stream().map(p -> p.getFileName().toString()).toList()));
	}

	/** In the background: large logs take a while, and the game is watched meanwhile. */
	private void logs(String label) {
		if (collecting) {
			tell("already saving the logs");
			return;
		}
		collecting = true;
		Thread t = new Thread(() -> {
			String said;
			try {
				said = Logs.collect(server, label);
			} catch (IOException | RuntimeException e) {
				said = "no logs saved: " + (e.getMessage() == null ? e.toString() : e.getMessage());
			}
			String last = said;
			found.add(() -> {
				collecting = false;
				tell(last);
			});
		}, "logs");
		t.setDaemon(true);
		t.start();
	}

	private void plan(Job next) {
		if (job != null) throw new IllegalArgumentException("already planned: " + job.kind.name().toLowerCase(java.util.Locale.ROOT) + "; use cancel first");
		job = next;
		tell(next.kind.name().toLowerCase(java.util.Locale.ROOT) + (next.in.isZero() ? " now" : " in " + Settings.words(next.in)));
	}

	private Duration lead() {
		return settings.warnings().isEmpty() ? Duration.ZERO : settings.warnings().get(0);
	}

	private static Duration delay(String s) {
		if (s.equals("now")) return Duration.ZERO;
		if (s.matches("\\d{1,4}")) return Duration.ofMinutes(Long.parseLong(s));
		return Settings.duration(s);
	}

	private void schedule() throws IOException {
		LocalDateTime now = LocalDateTime.now(), before = lastTick;
		lastTick = now;
		if (state.phase == State.Phase.CHECKING || trialAfterRollback) return;
		if (settings.restartTimes().stream().anyMatch(t -> passedTime(t, before, now)) && job == null) {
			plan(new Job(Kind.RESTART, lead(), settings.warnings()));
		}
		if (settings.checkTimes().stream().anyMatch(t -> passedTime(t, before, now))) look(settings.installOnSchedule(), false, null);
	}

	private static boolean passedTime(LocalTime at, LocalDateTime before, LocalDateTime now) {
		for (var day : List.of(before.toLocalDate(), now.toLocalDate())) {
			LocalDateTime t = day.atTime(at);
			if (t.isAfter(before) && !t.isAfter(now)) return true;
		}
		return false;
	}

	/** Looks for a newer version in the background; with install it downloads it and starts the countdown. */
	private void look(boolean install, boolean asked, Duration in) {
		if (busy) {
			tell("already checking");
			return;
		}
		busy = true;
		if (asked) tell("looking for an update");
		Pack known = state.installed;
		List<Long> bad = List.copyOf(state.bad);
		Thread t = new Thread(() -> {
			Found result;
			try {
				result = lookNow(install, asked, in, known, bad);
			} catch (IOException | RuntimeException e) {
				String why = e.getMessage() == null ? e.toString() : e.getMessage();
				result = () -> tell("update check failed, nothing was changed: " + why);
			}
			Found last = result;
			found.add(() -> {
				busy = false;
				last.run();
			});
		}, "update check");
		t.setDaemon(true);
		t.start();
	}

	private Found lookNow(boolean install, boolean asked, Duration in, Pack known, List<Long> bad) throws IOException {
		List<String> folders = site.folders();
		if (folders.isEmpty()) return () -> tell("nothing is published yet");
		Pack current = known;
		if (current == null) {
			// A fresh server: its setup named the version it was made from.
			String named = installer.namedFolder();
			if (named == null) return () -> tell("unknown which version runs here: automodpack/server.toml names no version folder");
			current = site.pack(named);
		}
		Pack now = current, next = site.pack(folders.get(0));
		if (now.number > next.number) throw new IOException("the site's newest version is older than the installed one");
		Found remember = () -> {
			if (state.installed == null) {
				state.installed = now;
				state.save(stateFile);
			}
		};
		if (next.number == now.number) return () -> {
			remember.run();
			tell("up to date: " + now.label());
		};
		if (bad.contains(next.number) && !asked) return () -> {
			remember.run();
			tell(next.label() + " failed on this server before; waiting for a newer one (serverpack update tries it again)");
		};
		Installer.Plan plan = installer.plan(now, next);
		String size = plan.write.size() + " new or changed files, " + plan.remove.size() + " removed";
		if (!plan.hand.isEmpty()) return () -> {
			remember.run();
			tell(next.label() + " is out, but these files allow no automatic download; put them into updater/drop/ and update again: "
					+ String.join(", ", plan.hand));
		};
		if (!install) return () -> {
			remember.run();
			tell("update available: " + next.label() + ", " + size + "; install with: serverpack update");
		};
		installer.fetch(plan, site);
		return () -> {
			remember.run();
			if (job != null && job.kind == Kind.RESTART) job = null;      // the update restarts anyway
			Job j = new Job(Kind.UPDATE, in == null ? lead() : in, settings.warnings());
			j.pack = next;
			j.plan = plan;
			try {
				plan(j);
				tell("downloaded " + next.label() + ": " + size);
			} catch (IllegalArgumentException e) {
				tell(e.getMessage());
			}
		};
	}

	/** The newest backup made before an update that led to the installed version. */
	private Path lastUpdate() throws IOException {
		for (Path p : installer.list(installer.backups())) {
			String name = p.getFileName().toString();
			if (state.installed == null || !name.endsWith("_to_" + state.installed.folder)) continue;
			if (Files.exists(p.resolve("info.json")) && installer.info(p).installed != null) return p;
		}
		return null;
	}

	private String status() {
		String s = state.installed == null ? "version unknown until the first check" : "running " + state.installed.label();
		if (state.phase == State.Phase.WATCHING) s += "; watched for " + Settings.words(Duration.ofSeconds(Math.max(1, (state.watchUntil - System.currentTimeMillis()) / 1000))) + " more";
		if (job != null) s += "; planned: " + job.kind.name().toLowerCase(java.util.Locale.ROOT) + " in " + Settings.words(Duration.ofSeconds(Math.max(1, job.left().toSeconds())));
		if (busy) s += "; checking for updates";
		return s;
	}

	// ── small things ──

	/** For the admins: the log, the console, and updater/status.json for the in-game command. */
	private void tell(String text) {
		log(text);
		messageAt = Math.max(messageAt + 1, System.currentTimeMillis());
		JsonObject m = new JsonObject();
		m.addProperty("at", messageAt);
		m.addProperty("text", text);
		messages.add(m);
		if (messages.size() > 20) messages.remove(0);
		try {
			JsonObject s = new JsonObject();
			s.addProperty("installed", state.installed == null ? "" : state.installed.version);
			s.addProperty("phase", state.phase.name());
			s.add("messages", messages);
			State.write(updater.resolve("status.json"), s);
		} catch (IOException e) {
			log("status.json: " + e.getMessage());
		}
	}

	static String stamp() {
		return STAMP.format(LocalDateTime.now());
	}

	static synchronized void log(String text) {
		String line = "[" + TIME.format(LocalDateTime.now()) + "] [launcher] " + text;
		System.out.println(line);
		try {
			Files.writeString(logFile, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ignored) {
			// the console has it
		}
	}

	/** Creative Common refuses joins while this file is there. */
	private void setClosed(boolean yes) throws IOException {
		if (yes) Files.writeString(closed, "The server is checking an update. Try again in a few minutes.\n");
		else Files.deleteIfExists(closed);
	}

	/** perf/report.sh collects the crash report, logs and the recording. */
	private void report() {
		Path script = server.resolve("perf/report.sh");
		if (!Files.exists(script) || System.getProperty("os.name").startsWith("Windows")) return;
		try {
			Process p = new ProcessBuilder("sh", "perf/report.sh", "30m", "launcher").directory(server.toFile()).redirectErrorStream(true)
					.redirectOutput(updater.resolve("last_report.txt").toFile()).redirectInput(ProcessBuilder.Redirect.from(Path.of("/dev/null").toFile())).start();
			if (!p.waitFor(3, TimeUnit.MINUTES)) p.destroyForcibly();
			log("crash collected by perf/report.sh, see updater/last_report.txt");
		} catch (IOException e) {
			log("perf/report.sh: " + e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** perf/exit/ must exist, or Java writes the recording to a file of that name; the newest 3 stay. */
	private void trimRecordings() throws IOException {
		Path dir = Files.createDirectories(server.resolve("perf/exit"));
		try (Stream<Path> files = Files.list(dir)) {
			List<Path> old = files.filter(f -> f.toString().endsWith(".jfr")).sorted(Comparator.comparing((Path f) -> {
				try {
					return Files.getLastModifiedTime(f);
				} catch (IOException e) {
					return FileTime.fromMillis(0);
				}
			}).reversed()).skip(3).toList();
			for (Path f : old) Files.deleteIfExists(f);
		}
	}

	/** Ctrl+C or the system stopping the service: the game still saves. */
	private void shutDown() {
		if (shuttingDown) return;
		shuttingDown = true;
		Game g = game;
		if (g != null && g.running()) g.stop(settings.stopTimeout());
	}
}
