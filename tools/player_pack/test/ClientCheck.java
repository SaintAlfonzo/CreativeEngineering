// SPDX-License-Identifier: GPL-3.0-only
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import pl.skidam.automodpack_core.auth.ConnectionJsons.ConnectionInfo;
import pl.skidam.automodpack_core.client.ManifestFetcher;
import pl.skidam.automodpack_core.net.AddressHelpers;
import pl.skidam.automodpack_core.net.ModpackConnectionMode;
import pl.skidam.automodpack_core.protocol.SigningPinMismatchException;
import pl.skidam.automodpack_core.protocol.Trust;
import pl.skidam.automodpack_core.update.ClientStorage;

/** What a player's game does with a pack, asked of the client code players get; used by publish_test.py. */
public final class ClientCheck {
	public static void main(String[] args) throws Exception {
		join(Path.of(args[0]), Integer.parseInt(args[1]), args[2], args[3], args[4]);
		System.exit(0);
	}

	/** <game folder> <local https port> <folder of the version, like /v/1.4.0-12> <modpack id> <saved Server fingerprint>: one line, accepted with the version's token or why not. */
	private static void join(Path game, int port, String version, String modpackId, String fingerprint) throws Exception {
		Trust.start();
		Files.createDirectories(game.resolve("mods"));
		ClientStorage storage = ClientStorage.open(game);
		ConnectionInfo info = new ConnectionInfo(InetSocketAddress.createUnresolved("127.0.0.1", 25565),
				AddressHelpers.format("localhost", port), ModpackConnectionMode.HTTP, null);
		info.documentsPath = version;
		info.expectedSigningFingerprint = fingerprint;
		var result = ManifestFetcher.requestServerModpackContentAsync(storage, info, null, false, modpackId).get(40, TimeUnit.SECONDS);
		if (result.successful()) System.out.println("RESULT accepted " + result.content().contentToken);
		else if (result.failure() instanceof SigningPinMismatchException e) {
			System.out.println("RESULT identity mismatch, presented " + e.getPresentedFingerprint());
		} else System.out.println("RESULT refused: " + result.failure());
	}
}
