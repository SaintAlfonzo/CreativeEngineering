// SPDX-License-Identifier: GPL-3.0-only
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Stands in for the server: behaves as the "mod" mods/behave.txt says, and prints the console lines the launcher reads. */
public final class FakeGame {
	public static void main(String[] args) throws Exception {
		String mode = Files.readString(Path.of("mods/behave.txt")).strip();
		Path world = Files.createDirectories(Path.of("world"));
		note(world, "start " + mode);
		if (mode.equals("crash-start")) System.exit(1);
		if (mode.equals("hang-start")) Thread.sleep(600_000);
		Files.writeString(world.resolve("level.dat"), "level");
		System.out.println("[Server thread/INFO] [minecraft/DedicatedServer]: Done (1.234s)! For help, type \"help\"");
		// Chat that imitates a crash must not count.
		System.out.println("[Server thread/INFO] [minecraft/MinecraftServer]: <Bob> This crash report has been saved to: x");
		if (mode.equals("crash-after")) crashIn(1500);
		if (mode.equals("crash-later")) crashIn(5000);
		BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
		for (String line; (line = in.readLine()) != null;) {
			note(world, "console " + line);
			if (line.equals("list") && !mode.equals("deaf")) System.out.println("[Server thread/INFO]: There are 0 of a max of 20 players online: ");
			if (line.equals("join")) System.out.println("[Server thread/INFO]: Bob joined the game");
			if (line.equals("stop") || line.equals("ingame-stop")) {
				if (line.equals("ingame-stop")) System.out.println("[Server thread/INFO]: [Bob: Stopping the server]");
				System.out.println("[Server thread/INFO]: ThreadedAnvilChunkStorage: All dimensions are saved");
				if (mode.equals("no-exit")) Thread.sleep(600_000);
				System.exit(0);
			}
		}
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
