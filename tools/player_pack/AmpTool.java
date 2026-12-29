// SPDX-License-Identifier: GPL-3.0-only
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import pl.skidam.automodpack_core.config.ClientConfigJsons.ClientConfigFieldsV3;
import pl.skidam.automodpack_core.config.ServerConfigJsons.ServerConfigFieldsV3;
import pl.skidam.automodpack_core.config.TomlConfigs;
import pl.skidam.automodpack_core.signing.HeadSignature;
import pl.skidam.automodpack_core.signing.SigningKeyStore;

/**
 * The few AutoModpack calls tools/publish_pack.py and tools/build_starter_zip.py need, made with the pinned jar itself
 * so key format, signature check and config parsing are the ones players' games use. Run with java's source launcher.
 */
public final class AmpTool {
	public static void main(String[] args) throws Exception {
		switch (args[0]) {
			// new-key <file>: creates the signing key; fingerprint <file>: of an existing key, never creates one
			case "new-key" -> {
				Path file = Path.of(args[1]);
				if (Files.exists(file)) throw new IllegalStateException(file + " exists");
				System.out.println(new SigningKeyStore(file).signer().fingerprint());
			}
			case "fingerprint" -> {
				String fingerprint = new SigningKeyStore(Path.of(args[1])).existingFingerprint();
				if (fingerprint == null) throw new IllegalStateException("no key at " + args[1]);
				System.out.println(fingerprint);
			}
			// verify <folder>: head.sig is valid and covers this head and journal; prints the signer's fingerprint
			case "verify" -> {
				Path dir = Path.of(args[1]);
				HeadSignature signature = HeadSignature.parse(Files.readAllBytes(dir.resolve("head.sig")));
				require(signature.headSha256().equals(sha(dir.resolve("head"))), "head.sig does not cover this head");
				require(signature.journalSha256().equals(sha(dir.resolve("journal"))), "head.sig does not cover this journal");
				System.out.println(signature.fingerprint());
			}
			case "client-config" -> {
				Supplier<ClientConfigFieldsV3> none = () -> { throw new IllegalStateException("missing " + args[1]); };
				ClientConfigFieldsV3 c = TomlConfigs.readOrCreate(Path.of(args[1]), ClientConfigFieldsV3.class, none);
				System.out.printf("update-selected-modpack-on-launch=%s self-updater=%s sync-automodpack-version=%s sync-versions=%s "
						+ "share-generated-modpack=%s%n", c.updateSelectedModpackOnLaunch, c.selfUpdater, c.syncAutoModpackVersion,
						c.syncVersions, c.shareGeneratedModpack);
			}
			case "server-config" -> {
				Supplier<ServerConfigFieldsV3> none = () -> { throw new IllegalStateException("missing " + args[1]); };
				ServerConfigFieldsV3 c = TomlConfigs.readOrCreate(Path.of(args[1]), ServerConfigFieldsV3.class, none);
				System.out.printf("modpack-host=%s generate=%s require=%s self-updater=%s mode=%s host=%s port=%d validate=%s%n",
						c.modpackHost, c.generateModpackOnStart, c.requireAutoModpack, c.selfUpdater, c.connectionMode,
						c.advertisedEndpointHost, c.advertisedEndpointPort, c.validateSecrets);
			}
			default -> throw new IllegalArgumentException(args[0]);
		}
	}

	private static String sha(Path file) throws Exception {
		return HeadSignature.sha256Hex(Files.readAllBytes(file));
	}

	private static void require(boolean ok, String message) {
		if (!ok) throw new IllegalStateException(message);
	}
}
