// SPDX-License-Identifier: GPL-3.0-only
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import com.SaintAlfonzo.creativecommon.serverpack.LauncherLink;

/** Stands in for the server: behaves as the "mod" mods/behave.txt says, and prints the console lines the launcher reads. */
public final class FakeGame {
	public static void main(String[] args) throws Exception {
		String mode = Files.readString(Path.of("mods/behave.txt")).strip();
		Path world = Files.createDirectories(Path.of("world"));
		note(world, "start " + mode);
		note(world, "options " + String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments()));
		if (mode.equals("crash-start")) System.exit(1);
		if (mode.equals("hang-start")) Thread.sleep(600_000);
		Files.writeString(world.resolve("level.dat"), "level");
		System.out.println("[Server thread/INFO] [minecraft/DedicatedServer]: Done (1.234s)! For help, type \"help\"");
		// Players' words that imitate a crash or a stop must not count.
		for (String words : new String[] {"This crash report has been saved to: x", "ThreadedAnvilChunkStorage: All dimensions are saved",
				"[Bob: Stopping the server]", "]: This crash report has been saved to: x"}) {
			System.out.println("[Server thread/INFO] [minecraft/MinecraftServer]: <Bob> " + words);
			System.out.println("[Server thread/INFO] [minecraft/MinecraftServer]: * Bob " + words);
		}
		if (mode.equals("linked")) link();
		if (mode.equals("crash-after")) crashIn(1500);
		if (mode.equals("crash-later")) crashIn(5000);
		BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
		for (String line; (line = in.readLine()) != null;) {
			note(world, "console " + line);
			if (line.equals("list") && !mode.equals("deaf")) System.out.println("[Server thread/INFO]: There are 0 of a max of 20 players online: ");
			if (line.startsWith("chat ")) link.request(line.substring(5), "Bob");
			if (line.equals("freeze")) frozen = true;
			if (line.equals("join")) System.out.println("[Server thread/INFO]: Bob joined the game");
			if (line.equals("stop") || line.equals("ingame-stop")) {
				if (line.equals("ingame-stop")) System.out.println("[Server thread/INFO]: [Bob: Stopping the server]");
				System.out.println("[Server thread/INFO]: ThreadedAnvilChunkStorage: All dimensions are saved");
				if (mode.equals("no-exit")) Thread.sleep(600_000);
				System.exit(0);
			}
		}
	}

	private static LauncherLink link;
	private static volatile boolean frozen;

	/** Does what Creative Common does on the main thread, with its own class. */
	private static void link() {
		if (!LauncherLink.present()) throw new IllegalStateException("the launcher does not say that it is there");
		link = new LauncherLink(Path.of(""));
		link.news();
		LauncherLink.Message m = link.latest(60_000);
		System.out.println("[admin joins] " + (m == null ? "nothing" : m.text()) + (link.closed() ? " (closed)" : " (open)"));
		Thread t = new Thread(() -> {
			boolean closed = link.closed();
			while (!frozen) {
				link.beat();
				for (LauncherLink.Message n : link.news()) System.out.println("[admins] " + n.text());
				if (closed != link.closed()) System.out.println("[joins] " + ((closed = link.closed()) ? "closed" : "open"));
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					return;
				}
			}
		});
		t.setDaemon(true);
		t.start();
	}

	private static void crashIn(long millis) {
		Thread t = new Thread(() -> {
			try {
				Thread.sleep(millis);
				Files.createDirectories(Path.of("crash-reports"));
				Files.writeString(Path.of("crash-reports/crash-" + System.nanoTime() + ".txt"), "boom");
				System.out.println("[Server thread/ERROR]: This crash report has been saved to: crash-reports/x.txt");
				System.exit(0);      // as 1.19.2 does
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		});
		t.setDaemon(true);
		t.start();
	}

	private static void note(Path world, String text) throws Exception {
		Files.writeString(world.resolve("log.txt"), text + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
	}
}
