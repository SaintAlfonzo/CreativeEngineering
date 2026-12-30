// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client.title;

import com.SaintAlfonzo.creativecompat.Checks;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/** The title panorama's sets, pick and record (interface #32), and the pack's own pictures. */
public final class TitlePanoramaTest {

	private static final String NETHER = "minecraft:the_nether", END = "minecraft:the_end", HOME = "minecraft:overworld";

	private TitlePanoramaTest() {}

	public static void run() throws IOException {
		List<ResourceLocation> files = new ArrayList<>();
		for (String set : List.of("a:always/one", "a:always/two", "b:always/one", "b:nether/lava", "c:end/isle")) add(files, set, 6);
		add(files, "a:always/half", 5);
		files.add(new ResourceLocation("a", "textures/gui/title_panorama/sometimes/x/panorama_0.png"));
		files.add(new ResourceLocation("a", "textures/gui/title_panorama/readme.txt"));
		List<PanoramaSets.Entry> sets = PanoramaSets.read(files);
		Checks.eq("complete sets of every mod, a set with a side missing left out", sets.stream().map(e -> name(e)).toList(), List.of("a:always/one", "a:always/two", "b:always/one", "b:nether/lava", "c:end/isle"));
		Checks.eq("a side's path", sets.get(0).side(4), new ResourceLocation("a", "textures/gui/title_panorama/always/one/panorama_4.png"));

		Checks.eq("no Nether or End picture before going there", pool(sets, Set.of(HOME), ""), Set.of("a:always/one", "a:always/two", "b:always/one"));
		Checks.eq("after the Nether", pool(sets, Set.of(HOME, NETHER), ""), Set.of("a:always/one", "a:always/two", "b:always/one", "b:nether/lava"));
		Checks.eq("after both, all", pool(sets, Set.of(NETHER, END), "").size(), 5);
		Checks.eq("not the last start's", pool(sets, Set.of(), base("a:always/one")), Set.of("a:always/two", "b:always/one"));
		Checks.eq("the only one stays", pool(sets.subList(0, 1), Set.of(), base("a:always/one")), Set.of("a:always/one"));
		Checks.eq("none, vanilla's", PanoramaSets.pick(List.of(), Set.of(), "", new Random(1)), null);
		Checks.eq("only locked ones, vanilla's", PanoramaSets.pick(sets.subList(4, 5), Set.of(HOME), "", new Random(1)), null);

		record();
		pack();
	}

	private static void record() throws IOException {
		Path dir = Files.createTempDirectory("title");
		Path file = dir.resolve("local/x/title_panorama.json");
		try {
			VisitRecord r = VisitRecord.load(file);
			Checks.eq("a new record is empty", r.visitedOnLast(), Set.of());
			String world = VisitRecord.key("world:My World"), server = VisitRecord.key("server:play.example.org");
			r.enter(world, HOME);
			r.enter(world, NETHER);
			r.show("a:x");
			r = VisitRecord.load(file);
			Checks.eq("read back at the next start", r.visitedOnLast(), Set.of(HOME, NETHER));
			Checks.eq("the set shown is read back", r.shown(), "a:x");
			r.enter(server, HOME);
			Checks.eq("another server starts over", VisitRecord.load(file).visitedOnLast(), Set.of(HOME));
			r.enter(world, HOME);
			Checks.eq("back in the first world, its Nether counts", VisitRecord.load(file).visitedOnLast(), Set.of(HOME, NETHER));
			String text = Files.readString(file);
			Checks.eq("no world name or address in the file", text.contains("My World") || text.contains("example"), false);
			Files.writeString(file, "{broken");
			Checks.eq("a broken file starts over", VisitRecord.load(file).visitedOnLast(), Set.of());
			Files.writeString(file, "{}");
			Checks.eq("an empty file reads as empty", VisitRecord.load(file).shown(), "");
		} finally {
			try (Stream<Path> all = Files.walk(dir)) {
				for (Path p : all.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
			}
		}
	}

	/** The pack's pictures as the game lists them: seven for every start, one for the End, square and of one size. */
	private static void pack() throws IOException {
		Path assets = Path.of("kubejs/assets");
		Map<ResourceLocation, Path> found = new TreeMap<>();
		try (Stream<Path> all = Files.walk(assets)) {
			for (Path p : all.filter(p -> p.toString().replace('\\', '/').contains("/" + PanoramaSets.FOLDER + "/")).filter(Files::isRegularFile).toList()) {
				Path in = assets.relativize(p);
				found.put(new ResourceLocation(in.getName(0).toString(), in.subpath(1, in.getNameCount()).toString().replace('\\', '/')), p);
			}
		}
		List<PanoramaSets.Entry> sets = PanoramaSets.read(found.keySet());
		Checks.eq("every picture belongs to a complete set", sets.size() * 6, found.size());
		if (found.isEmpty()) {
			// the captures wait for the owner's pick of a size (interface #32): until then the static picture must stay
			Checks.eq("the static picture ships while no set does", Files.exists(assets.resolve("minecraft/textures/gui/title/background/panorama_0.png")), true);
			return;
		}
		Checks.eq("the owner's picks", sets.stream().filter(e -> e.when().equals("always")).count() + " " + sets.stream().filter(e -> e.when().equals("end")).count(), "7 1");
		Set<String> sizes = new TreeSet<>();
		for (Path p : found.values()) {
			try (var in = new java.io.DataInputStream(Files.newInputStream(p))) {
				in.skipNBytes(16);
				sizes.add(in.readInt() + "x" + in.readInt());
			}
		}
		Checks.eq("square pictures of one size " + sizes, sizes.size() == 1 && sizes.iterator().next().matches("(\\d+)x\\1"), true);
		Checks.eq("the old static picture is gone", Files.exists(assets.resolve("minecraft/textures/gui/title/background/panorama_0.png")), false);
	}

	private static void add(List<ResourceLocation> files, String set, int sides) {
		for (int n = 0; n < sides; n++) files.add(new ResourceLocation(base(set) + "_" + n + ".png"));
	}

	private static String base(String set) {
		return set.replace(":", ":" + PanoramaSets.FOLDER + "/") + "/panorama";
	}

	private static String name(PanoramaSets.Entry e) {
		return e.base().toString().replace(PanoramaSets.FOLDER + "/", "").replace("/panorama", "");
	}

	/** Every set that comes up in many picks. */
	private static Set<String> pool(List<PanoramaSets.Entry> sets, Set<String> visited, String last) {
		Set<String> out = new TreeSet<>();
		Random random = new Random(7);
		for (int n = 0; n < 500; n++) out.add(name(PanoramaSets.pick(sets, visited, last, random)));
		return out;
	}
}
