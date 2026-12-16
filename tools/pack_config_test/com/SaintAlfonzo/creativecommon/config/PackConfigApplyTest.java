// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** tools/test_pack_config.sh: what a start does to config/ (plan_update_pipeline.md R4, row releases #7). */
public final class PackConfigApplyTest {

	private static int bad, all;

	private static void check(String what, Object want, Object got) {
		all++;
		if (want.equals(got)) return;
		bad++;
		System.out.println("FAIL " + what + ": want " + want + ", got " + got);
	}

	private static void write(Path p, String s) throws Exception {
		Files.createDirectories(p.getParent());
		Files.writeString(p, s);
	}

	public static void main(String[] args) throws Exception {
		Path g = Files.createTempDirectory("packconfig");
		Path pack = g.resolve("pack_config"), cfg = g.resolve("config");
		Path list = pack.resolve(PackConfigApply.PLAYER_LIST);
		write(list, "# player files\na-client.toml\nb-client.toml\n");
		write(pack.resolve("a-client.toml"), "a1");
		write(pack.resolve("b-client.toml"), "b1");
		write(pack.resolve("f.toml"), "f1");

		var r = PackConfigApply.apply(g);
		check("first install copies all", 3, r.copied().size());

		write(cfg.resolve("a-client.toml"), "mine");
		write(cfg.resolve("f.toml"), "mine");
		write(pack.resolve("a-client.toml"), "a2");
		write(pack.resolve("f.toml"), "f2");
		r = PackConfigApply.apply(g);
		check("changed pack file replaces, player file stays", List.of("f.toml"), r.replaced());
		check("player file kept", "mine", Files.readString(cfg.resolve("a-client.toml")));

		write(list, "a-client.toml,1\nb-client.toml\n");
		r = PackConfigApply.apply(g);
		check("version 1 forces once", List.of("a-client.toml"), r.replaced());
		check("new default in place", "a2", Files.readString(cfg.resolve("a-client.toml")));
		check("old copy kept", "mine", Files.readString(cfg.resolve(PackConfigApply.REPLACED).resolve("a-client.toml")));

		write(cfg.resolve("a-client.toml"), "mine again");
		r = PackConfigApply.apply(g);
		check("same version leaves later edits", List.of(), r.replaced());
		write(pack.resolve("a-client.toml"), "a3");
		r = PackConfigApply.apply(g);
		check("a changed default without a new version stays away", "mine again", Files.readString(cfg.resolve("a-client.toml")));
		write(list, "a-client.toml,2\nb-client.toml\n");
		r = PackConfigApply.apply(g);
		check("version 2 forces again", "a3", Files.readString(cfg.resolve("a-client.toml")));

		Files.delete(cfg.resolve("b-client.toml"));
		r = PackConfigApply.apply(g);
		check("missing player file comes back", List.of("b-client.toml"), r.copied());

		// a new player who installs with a version already in the list is not "replaced" at the second start
		Path h = Files.createTempDirectory("packconfig");
		write(h.resolve("pack_config").resolve(PackConfigApply.PLAYER_LIST), "a-client.toml,2\n");
		write(h.resolve("pack_config/a-client.toml"), "a3");
		PackConfigApply.apply(h);
		write(h.resolve("config/a-client.toml"), "mine");
		check("new install keeps edits", List.of(), PackConfigApply.apply(h).replaced());

		System.out.println(bad == 0 ? "ALL " + all + " OK" : bad + " of " + all + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
