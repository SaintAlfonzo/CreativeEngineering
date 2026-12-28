// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativecompat.compat.JarLayers;
import com.SaintAlfonzo.creativecompat.compat.JarLayers.Layer;

import java.util.List;

/** Run by tools/test_jar_layers.sh. */
public class JarLayersTest {
	static int ok;
	static int bad;

	static void check(String name, Object got, Object want) {
		if (got.equals(want)) ok++;
		else {
			bad++;
			System.out.println("FAIL " + name + ": got " + got + ", want " + want);
		}
	}

	static String pack(int slots, int dustsPerLayer, Object... itemCount) {
		List<Layer<String>> in = new java.util.ArrayList<>();
		for (int i = 0; i < itemCount.length; i += 2) in.add(new Layer<>((String) itemCount[i], (Integer) itemCount[i + 1]));
		StringBuilder b = new StringBuilder();
		for (Layer<String> l : JarLayers.pack(in, String::equals, s -> s.startsWith("dust") ? dustsPerLayer : 1, slots)) {
			b.append(b.length() > 0 ? "," : "").append(l.item()).append(l.count());
		}
		return b.toString();
	}

	public static void main(String[] args) {
		check("dust capacity", JarLayers.capacity(12, 3), 36);
		check("cookie capacity", JarLayers.capacity(12, 1), 12);
		int[][] level = {{0, 0}, {1, 1}, {3, 1}, {4, 2}, {33, 11}, {34, 12}, {35, 12}, {36, 12}, {37, 12}};
		for (int[] l : level) check("level of " + l[0] + " dusts", JarLayers.level(l[0], 3, 12), l[1]);
		check("level of 5 cookies", JarLayers.level(5, 1, 12), 5);

		check("empty", pack(12, 3), "");
		check("7 dusts", pack(12, 3, "dust", 7), "dust3,dust3,dust1");
		check("gap closes", pack(12, 3, "dust", 2, "dust", 3, "dust", 3), "dust3,dust3,dust2");
		check("full jar", JarLayers.pack(List.of(new Layer<>("dust", 36)), String::equals, s -> 3, 12).size(), 12);
		check("old stack of cookies", pack(12, 3, "cookie", 5), "cookie1,cookie1,cookie1,cookie1,cookie1");
		check("mixed order kept", pack(12, 3, "a", 1, "b", 1, "a", 1), "a1,b1,a1");
		check("37 dusts keep all", pack(12, 3, "dust", 37), "dust37");
		check("tag not loaded keeps all", pack(12, 1, "dust", 3, "dust", 3, "dust", 3, "dust", 3, "dust", 3), "dust15");
		check("two kinds too many keep all", pack(3, 1, "a", 2, "b", 1, "a", 1), "a3,b1");

		boolean[][] sprite = new boolean[16][16];
		for (int y = 6; y < 12; y++) for (int x = 4; x < 13; x++) sprite[y][x] = true;
		int[] sq = JarLayers.opaqueSquare(sprite);
		check("square size", sq[2], 6);
		check("square inside", sq[1] == 6 && sq[0] >= 4 && sq[0] + 6 <= 13, true);
		check("square central", sq[0] == 5 || sq[0] == 6, true);
		check("nothing opaque", JarLayers.opaqueSquare(new boolean[16][16])[2], 0);

		System.out.println("jar layers: " + ok + " ok, " + bad + " failed");
		if (bad > 0) System.exit(1);
	}
}
