// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.packversion;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/**
 * FT01 (tooling/generators-and-tests #8): the pack version check on join. An older client is thrown out, so the compare
 * must never call an equal or newer one older. Arguments: the version file, then the pack's released versions, oldest
 * first.
 */
public class PackVersionTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static void order(String older, String newer) {
		Integer a = PackVersion.compare(older, newer), b = PackVersion.compare(newer, older);
		check(a != null && a < 0 && b != null && b > 0, older + " is older than " + newer + " (got " + a + ", " + b + ")");
	}

	static void same(String a, String b) {
		check(Integer.valueOf(0).equals(PackVersion.compare(a, b)) && Integer.valueOf(0).equals(PackVersion.compare(b, a)), a + " equals " + b);
	}

	static void unknown(String a, String b) {
		check(PackVersion.compare(a, b) == null && PackVersion.compare(b, a) == null, a + " with " + b + ": no action");
	}

	static String file(Path f, String text) throws Exception {
		Files.writeString(f, text);
		return PackVersion.readFile(f);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();

		same("1.4.0", "1.4.0");
		same("1.2.02", "1.2.2");
		same("1.4", "1.4.0");
		order("1.9", "1.10");
		order("1.3.9", "1.4.0");
		order("1.2.02", "1.2.10");
		order("1.4", "1.4.1");
		order("9.9.9", "10.0");
		order("1.0", "1.999999999");
		unknown(null, "1.4.0");
		unknown(null, null);
		unknown("", "1.4.0");
		unknown("1.4.0-beta", "1.4.0");
		unknown("v1.4.0", "1.4.0");
		unknown("1..4", "1.4.0");
		unknown("1.4.", "1.4.0");
		unknown("1.99999999999999999999", "1.4.0");

		Path dir = Files.createTempDirectory("pack_version");
		Path f = dir.resolve("v.txt");
		check(PackVersion.readFile(f) == null, "a missing file reads as unknown");
		check(file(f, "") == null && file(f, "\n1.4.0\n") == null, "an empty first line reads as unknown");
		check("1.4.0".equals(file(f, "1.4.0\n")) && "1.4.0".equals(file(f, "  1.4.0 \r\nsecond line")), "the first line, trimmed");

		String own = PackVersion.readFile(Path.of(args[0]));
		if (own != null) check(PackVersion.compare(own, "0") != null, "the pack's own version " + own + " can be compared");
		List<String> released = List.of(args).subList(1, args.length);
		check(released.size() > 3, "released versions given");
		for (int i = 1; i < released.size(); i++) order(released.get(i - 1), released.get(i));

		PackVersion.ServerVersion sent = new PackVersion.ServerVersion("1.4.0");
		net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		sent.encode(buf);
		check(sent.equals(PackVersion.ServerVersion.decode(buf)) && buf.readableBytes() == 0, "the packet reads back");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
