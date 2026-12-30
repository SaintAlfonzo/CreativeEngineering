// SPDX-License-Identifier: GPL-3.0-only
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

import pl.skidam.automodpack_core.signing.HeadSignature;
import pl.skidam.automodpack_core.signing.HybridSigner;
import pl.skidam.automodpack_core.signing.SigningKeyStore;

/** Signs test versions: prints the key's fingerprint, then signs head and journal of every folder named on its input. */
public final class SignTool {
	public static void main(String[] args) throws Exception {
		HybridSigner signer = new SigningKeyStore(Path.of(args[0])).signer();
		System.out.println(signer.fingerprint());
		BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
		for (String line; (line = in.readLine()) != null;) {
			Path dir = Path.of(line);
			Files.write(dir.resolve("head.sig"), HeadSignature.sign(signer, Files.readAllBytes(dir.resolve("head")), Files.readAllBytes(dir.resolve("journal")), ""));
			System.out.println("signed");
		}
	}
}
