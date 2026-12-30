// SPDX-License-Identifier: GPL-3.0-only
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import pl.skidam.automodpack_core.auth.ConnectionJsons.ConnectionInfo;
import pl.skidam.automodpack_core.client.ManifestFetcher;
import pl.skidam.automodpack_core.config.merge.ConfigMerger;
import pl.skidam.automodpack_core.config.merge.MergeReceipt;
import pl.skidam.automodpack_core.net.ModpackConnectionMode;
import pl.skidam.automodpack_core.protocol.SigningPinMismatchException;
import pl.skidam.automodpack_core.protocol.Trust;
import pl.skidam.automodpack_core.update.ClientStorage;

/** What a player's game does with a pack, asked of the pinned jar's own client code; used by publish_test.py. */
public final class ClientCheck {
	public static void main(String[] args) throws Exception {
		if (args[0].equals("join")) join(Path.of(args[1]), Integer.parseInt(args[2]), args[3], args[4]);
		else merge(args);
		System.exit(0);
	}

	/** join <empty folder> <local https port> <modpack id> <saved Server fingerprint>: one line, accepted or why not. */
	private static void join(Path game, int port, String modpackId, String fingerprint) throws Exception {
		Trust.start();
		Files.createDirectories(game.resolve("mods"));
		ClientStorage storage = ClientStorage.open(game);
		ConnectionInfo info = new ConnectionInfo(InetSocketAddress.createUnresolved("127.0.0.1", 25565),
				InetSocketAddress.createUnresolved("localhost", port), ModpackConnectionMode.HTTP, null);
		info.expectedSigningFingerprint = fingerprint;
		var result = ManifestFetcher.requestServerModpackContentAsync(storage, info, null, false, modpackId).get(40, TimeUnit.SECONDS);
		if (result.successful()) System.out.println("RESULT accepted");
		else if (result.failure() instanceof SigningPinMismatchException e) {
			System.out.println("RESULT identity mismatch, presented " + e.getPresentedFingerprint());
		} else System.out.println("RESULT refused: " + result.failure());
	}

	/** merge <player file> <step>...: pack:<file> applies a pack version, set:<key>:<value> is the player's change; prints the file. */
	private static void merge(String[] args) throws Exception {
		byte[] live = Files.readAllBytes(Path.of(args[1]));
		MergeReceipt receipt = null;
		for (int i = 2; i < args.length; i++) {
			if (args[i].startsWith("pack:")) {
				byte[] patch = Files.readAllBytes(Path.of(args[i].substring(5)));
				ConfigMerger.requireMergeable("options.txt", List.of(patch));
				var merged = ConfigMerger.apply("options.txt", live, List.of(new ConfigMerger.Layer(patch, true)), receipt);
				live = merged.bytes();
				receipt = merged.receipt();
			} else {
				String line = args[i].substring(4);
				String key = line.substring(0, line.indexOf(':') + 1);
				String text = new String(live, StandardCharsets.UTF_8);
				live = text.lines().map(l -> l.startsWith(key) ? line : l).reduce("", (a, b) -> a + b + "\n").getBytes(StandardCharsets.UTF_8);
			}
		}
		System.out.println(new String(live, StandardCharsets.UTF_8));
	}
}
