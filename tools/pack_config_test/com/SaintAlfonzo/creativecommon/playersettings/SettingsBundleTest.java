// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.playersettings;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** tools/test_player_settings.sh: a player's settings as a zip, and what a received one may change (row releases #6). */
public final class SettingsBundleTest {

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

	private static byte[] zip(String... nameThenText) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ZipOutputStream z = new ZipOutputStream(out)) {
			for (int i = 0; i < nameThenText.length; i += 2) {
				z.putNextEntry(new ZipEntry(nameThenText[i]));
				z.write(nameThenText[i + 1].getBytes(StandardCharsets.UTF_8));
				z.closeEntry();
			}
		}
		return out.toByteArray();
	}

	private static boolean refused(Path game, byte[] zip) {
		try {
			SettingsBundle.stage(game, zip);
			return false;
		} catch (Exception e) {
			return true;
		}
	}

	private static Path game(String list) throws Exception {
		Path g = Files.createTempDirectory("playersettings");
		write(g.resolve("pack_config/_player_files.txt"), list);
		write(g.resolve("options.txt"), "fov:0.0\nlastServer:example.invalid\nkey_key.jump:key.keyboard.space\n");
		write(g.resolve("config/a-client.toml"), "mine");
		write(g.resolve("config/pack.toml"), "pack");
		return g;
	}

	public static void main(String[] args) throws Exception {
		Path old = game("a-client.toml\nsub/b.json,1\nmissing.toml\n");
		write(old.resolve("config/sub/b.json"), "b mine");
		SettingsBundle.Bundle b = SettingsBundle.collect(old);
		check("only options and listed files", List.of("config/a-client.toml", "config/sub/b.json", "options.txt"), b.files());
		check("same settings, same digest", b.sha(), SettingsBundle.collect(old).sha());
		write(old.resolve("config/pack.toml"), "changed");
		check("a pack file does not count", b.sha(), SettingsBundle.collect(old).sha());
		write(old.resolve("config/a-client.toml"), "mine 2");
		check("a changed setting changes the digest", false, b.sha().equals(SettingsBundle.collect(old).sha()));

		Path fresh = game("a-client.toml\nsub/b.json,1\n");
		write(fresh.resolve("options.txt"), "fov:1.0\nkey_new.mod:key.keyboard.k\nlastServer:other.invalid\n");
		write(fresh.resolve("config/a-client.toml"), "default");
		check("nothing waiting", List.of(), SettingsBundle.applyPending(fresh));
		check("staged", 3, SettingsBundle.stage(fresh, b.zip()).size());
		check("nothing in place before the restart", "default", Files.readString(fresh.resolve("config/a-client.toml")));
		check("applied", 3, SettingsBundle.applyPending(fresh).size());
		check("setting back", "mine", Files.readString(fresh.resolve("config/a-client.toml")));
		check("folder made", "b mine", Files.readString(fresh.resolve("config/sub/b.json")));
		check("options: saved wins, new key and own last server stay",
				"fov:0.0\nkey_new.mod:key.keyboard.k\nlastServer:other.invalid\nkey_key.jump:key.keyboard.space\n",
				Files.readString(fresh.resolve("options.txt")));
		check("applied once", List.of(), SettingsBundle.applyPending(fresh));

		Path updated = game("a-client.toml\nsub/b.json,2\n");
		check("a file the pack replaced since is left out", List.of("config/a-client.toml", "options.txt"),
				SettingsBundle.stage(updated, b.zip()));

		Path safe = game("a-client.toml\n../../evil.txt\n");
		check("only listed files are taken", List.of("config/a-client.toml"), SettingsBundle.stage(safe, zip(
				"config/a-client.toml", "x", "config/pack.toml", "x", "mods/evil.jar", "x", "../evil.txt", "x",
				"config/../mods/evil.jar", "x", "config/../../evil.txt", "x", "config/../../../evil.txt", "x", "/etc/evil", "x")));
		SettingsBundle.applyPending(safe);
		check("pack file untouched", "pack", Files.readString(safe.resolve("config/pack.toml")));
		check("nothing outside", false, Files.exists(safe.resolve("mods")) || Files.exists(safe.getParent().resolve("evil.txt")));

		String[] many = new String[600];
		for (int i = 0; i < many.length; i += 2) {
			many[i] = "f" + i;
			many[i + 1] = "";
		}
		check("too many files refused", true, refused(safe, zip(many)));
		check("too large unpacked refused", true, refused(safe, zip("options.txt", "a".repeat((int) SettingsBundle.MAX_BYTES + 1))));
		check("too large refused", true, refused(safe, new byte[SettingsBundle.MAX_ZIP + 1]));

		System.out.println(bad == 0 ? "ALL " + all + " OK" : bad + " of " + all + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
