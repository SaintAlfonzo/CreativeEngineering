// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Run by tools/test_loading_tips.sh: the tip loader on sample files, then every tip file the pack ships. */
public final class LoadingTipsTest {
	private static int ok, failed;

	private static void check(String what, boolean good) {
		if (good) ok++;
		else {
			failed++;
			System.out.println("FAIL " + what);
		}
	}

	private static void same(String what, Object want, Object got) {
		check(what + ": wanted " + want + ", got " + got, want == null ? got == null : want.equals(got));
	}

	/** A reader with set answers; a config key not in the map cannot be read. */
	private static final class Reads implements Tip.Reader {
		final Map<String, Object> config = new HashMap<>();
		final Set<String> visited = new HashSet<>();
		boolean operator;

		@Override
		public Object config(String key) {
			return config.get(key);
		}

		@Override
		public boolean operator() {
			return operator;
		}

		@Override
		public boolean visited(String dimension) {
			return visited.contains(dimension);
		}
	}

	private static TipFiles.Result read(String... idThenJson) {
		Map<ResourceLocation, JsonElement> files = new HashMap<>();
		for (int i = 0; i < idThenJson.length; i += 2) {
			files.put(new ResourceLocation(idThenJson[i]), JsonParser.parseString(idThenJson[i + 1].replace('\'', '"')));
		}
		return TipFiles.read(files);
	}

	private static Tip one(String fields) {
		List<Tip> tips = read("a:tips", "{'tips':[{'id':'a:one'," + fields + "}]}").tips();
		return tips.size() == 1 ? tips.get(0) : null;
	}

	public static void main(String[] args) throws Exception {
		files();
		gates();
		text();
		deck();
		sources();
		shipped(Path.of(args[0]));
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED, " + ok + " ok");
		System.exit(failed == 0 ? 0 : 1);
	}

	private static void files() {
		TipFiles.Result r = read(
				"b:tips", "{'override':true,'priority':10,'weight':2,'remove':['a:gone','a:never'],'tips':[{'id':'a:one','text':'new'},{'id':'b:two','text':'two','weight':5}]}",
				"a:tips", "{'tips':[{'id':'a:one','text':'old','admin':true},{'id':'a:gone','text':'x'},'plain',{'id':'a:one','text':'again'},{'id':'a:blank','text':' '}]}");
		same("texts", List.of("new", "plain", "two"), r.tips().stream().map(Tip::text).toList());
		same("plain string id", "a:tips/plain", r.tips().get(1).id());
		same("weights: file default, plain, own", List.of(2, 1, 5), r.tips().stream().map(Tip::weight).toList());
		check("an override replaces the gates too", !r.tips().get(0).admin());
		same("counts", "3 tips from 2 files (1 replaced, 1 removed, 1 id clashes, 1 unmatched ids)", r.toString());

		r = read("a:list", "[1,2]", "b:prio", "{'priority':'high'}", "c:tips", "{'tips':[{'text':'no id'},{'id':'c:w','text':'t','weight':'lots'},"
				+ "{'id':'c:k','text':'t','config':'no colon'},{'id':'c:v','text':'t','values':['x']},7,{'id':'c:good','text':'good'}]}", "d:tips", "{'tips':'none'}");
		same("malformed files and tips are left out, the rest stays", List.of("7", "good"), r.tips().stream().map(Tip::text).toList());
		same("malformed count", 7, r.skipped());
		same("weight limits", List.of(0, 100), read("a:t", "{'tips':[{'id':'a:a','text':'a','weight':-3},{'id':'a:b','text':'b','weight':999}]}")
				.tips().stream().map(Tip::weight).toList());
		check("own tips", one("'text':'t'").own() && !read("a:t", "{'tips':[{'id':'loading_tips:x','text':'t'}]}").tips().get(0).own());
	}

	private static void gates() {
		Reads r = new Reads();
		Tip gated = one("'text':'t','config':'x-common:a.b'");
		check("an unreadable switch shows the tip", gated.shows(r));
		r.config.put("x-common:a.b", true);
		check("switch on", gated.shows(r) && !gated.switchedOff(r));
		r.config.put("x-common:a.b", false);
		check("switch off", !gated.shows(r) && gated.switchedOff(r));
		r.config.put("x-common:a.b", 0.0);
		check("a number of 0 is off", !gated.shows(r));
		r.config.put("x-common:a.b", 3);
		check("a number above 0 is on", gated.shows(r));
		Tip two = one("'text':'t','config':['x-common:a.b','x-common:c']");
		r.config.put("x-common:c", false);
		check("a list needs all of them", !two.shows(r));

		Tip admin = one("'text':'t','admin':true");
		check("admin tip, plain player", !admin.shows(r));
		r.operator = true;
		check("admin tip, operator", admin.shows(r));

		Tip nether = one("'text':'t','dimension':'minecraft:the_nether'");
		check("Nether tip before", !nether.shows(r));
		r.visited.add("minecraft:the_end");
		check("Nether tip after the End only", !nether.shows(r));
		r.visited.add("minecraft:the_nether");
		check("Nether tip after", nether.shows(r));

		// the Book of Tips' Disabled tips: only what the switch alone hides
		Tip both = one("'text':'t','dimension':'minecraft:the_aether','config':'x-common:c'");
		check("off and not visited is not listed as disabled", !both.switchedOff(r) && !both.shows(r));
		r.visited.add("minecraft:the_aether");
		check("off and visited is", both.switchedOff(r));

		Tip value = one("'text':'every {rate} days','values':{'rate':'x-common:rate'},'fallback':'slowly'");
		same("no config value", "slowly", value.textFor(r));
		for (Object[] v : new Object[][] {{7, "7"}, {7.0, "7"}, {0.5, "0.5"}, {"WEAK", "WEAK"}}) {
			r.config.put("x-common:rate", v[0]);
			same("config value " + v[0], "every " + v[1] + " days", value.textFor(r));
		}
		r.config.clear();
		check("no value and no fallback hides the tip", !one("'text':'{n}','values':{'n':'x:y'}").shows(r));
	}

	private static void text() {
		Component c = TipText.component("Hold [{key:key.sneak}] and {this} 100%", k -> Component.literal("<" + k + ">"));
		same("key in the middle", "Hold [<key.sneak>] and {this} 100%", c.getString());
		same("key at both ends", "ab", TipText.component("{key:a}{key:b}", Component::literal).getString());
		same("no key", "plain", TipText.component("plain", k -> null).getString());
		same("lang key", "Inventory", TipText.component("key.categories.inventory", k -> null).getString());
		check("a keybind component is left for the client", TipText.component("{key:key.sneak}", Component::keybind).toString().contains("key.sneak"));
	}

	private static List<Tip> tips(int... weights) {
		List<Tip> out = new ArrayList<>();
		for (int i = 0; i < weights.length; i++) out.add(new Tip("a:" + i, "t" + i, weights[i], false, List.of(), null, Map.of(), null));
		return out;
	}

	private static void deck() {
		int[] weights = {1, 1, 1, 1, 1, 1, 1, 3, 5, 0};
		TipDeck deck = new TipDeck(tips(weights), new Random(42));
		int[] seen = new int[weights.length];
		String last = "";
		boolean twice = false;
		for (int i = 0; i < 1000; i++) {
			String id = deck.next(t -> true).id();
			twice |= id.equals(last);
			last = id;
			seen[Integer.parseInt(id.substring(2))]++;
		}
		for (int i = 0; i < weights.length; i++) {
			double want = 1000.0 * weights[i] / 15;
			check("weight " + weights[i] + " drawn " + seen[i] + " times of 1000, wanted about " + want, Math.abs(seen[i] - want) <= want * 0.1);
		}
		check("never twice in a row", !twice);

		deck = new TipDeck(tips(1, 1, 1, 1, 1, 1), new Random(7));
		for (int round = 0; round < 20; round++) {
			Set<String> ids = new HashSet<>();
			for (int i = 0; i < 6; i++) ids.add(deck.next(t -> true).id());
			// the last tip of a deck may be pushed back in the next one, never lost
			check("all six before any repeat, round " + round, ids.size() >= 5);
		}
		deck = new TipDeck(tips(1, 1, 1), new Random(7));
		for (int i = 0; i < 9; i++) check("a hidden tip is not drawn", !"a:1".equals(deck.next(t -> !t.id().equals("a:1")).id()));
		boolean opened = false;
		for (int i = 0; i < 4; i++) opened |= "a:1".equals(deck.next(t -> true).id());
		check("and comes soon after its gate opens", opened);
		check("the only tip may repeat", new TipDeck(tips(1), new Random()).next(t -> true) != null);
		TipDeck single = new TipDeck(tips(1), new Random());
		single.next(t -> true);
		check("the only tip, second time", single.next(t -> true) != null);
		check("nothing to show", single.next(t -> false) == null && new TipDeck(List.of(), new Random()).next(t -> true) == null);
	}

	private static void sources() throws Exception {
		Path assets = Files.createTempDirectory("tips");
		Path folder = Files.createDirectories(assets.resolve("a").resolve("loading_tips"));
		Files.writeString(folder.resolve("good.json"), "{\"tips\":[\"x\"]}");
		Files.writeString(folder.resolve("broken.json"), "{\"tips\":[");
		Files.writeString(folder.resolve("notes.txt"), "x");
		Files.createDirectories(assets.resolve("b").resolve("lang"));
		Map<ResourceLocation, JsonElement> files = new HashMap<>();
		TipSources.addAssets(assets, files);
		TipSources.addAssets(assets.resolve("missing"), files);
		same("a broken file is left out", Set.of(new ResourceLocation("a:good")), files.keySet());
	}

	// ── the shipped files ───────────────────────────────────────────────

	private static final Pattern ID = Pattern.compile("[a-z0-9_]+:[a-z0-9_]+");
	private static final Pattern KEY = Pattern.compile("\\{key:([^{}\\s]+)}");
	/** Key mappings the tips name; add one here after checking its name in the mod's code or lang file. */
	private static final Set<String> KEYS = Set.of("key.sneak", "key.attack", "key.sprint", "key.jump", "supplementaries.keybind.quiver", "key.creativecompat.share");
	private static final Set<String> DIMENSIONS = Set.of("minecraft:the_nether", "minecraft:the_end");
	/** Longest text, key names counted as 10 letters. */
	private static final int MAX_LENGTH = 135;

	private static void shipped(Path root) throws Exception {
		Map<ResourceLocation, JsonElement> files = new HashMap<>();
		List<Path> assets = new ArrayList<>(List.of(
				root.resolve("development/creativeCommon/src/main/resources/resourcepacks/loading_tips/assets"), root.resolve("kubejs/assets")));
		try (Stream<Path> jars = Files.list(root.resolve("development"))) {
			jars.map(p -> p.resolve("src/main/resources/assets")).filter(Files::isDirectory).sorted().forEach(assets::add);
		}
		int sources = 0;
		for (Path p : assets) {
			int before = files.size();
			TipSources.addAssets(p, files);
			if (files.size() > before) sources++;
			try (Stream<Path> all = Files.walk(p, 3)) {
				long there = all.filter(f -> f.getParent().endsWith("loading_tips") && f.toString().endsWith(".json")).count();
				check("every tip file of " + root.relativize(p) + " parses under its own id", files.size() - before == there);
			}
		}
		TipFiles.Result r = TipFiles.read(files);
		check("shipped files: " + r, r.clashes() == 0 && r.unmatched() == 0 && r.skipped() == 0);
		Map<String, CommentedConfig> configs = new HashMap<>();
		Set<String> texts = new HashSet<>();
		int own = 0;
		Reads reads = new Reads();
		reads.operator = true;
		reads.visited.addAll(DIMENSIONS);
		for (Tip t : r.tips()) {
			check(t.id() + " repeats a text", texts.add(t.text()));
			check(t.id() + " has an unknown dimension " + t.dimension(), t.dimension() == null || DIMENSIONS.contains(t.dimension()));
			List<String> keys = new ArrayList<>(t.config());
			keys.addAll(t.values().values());
			for (String key : keys) {
				Object value = config(root, configs, key);
				check(t.id() + " names a config key that is not in config/: " + key, value != null);
				reads.config.put(key, value);
			}
			check(t.id() + " does not show with the pack's config", t.shows(reads));
			if (!t.own()) continue;
			own++;
			check(t.id() + " is not a plain id", ID.matcher(t.id()).matches());
			check(t.id() + " ends with a period", !t.text().endsWith("."));
			Matcher m = KEY.matcher(t.text());
			while (m.find()) check(t.id() + " names an unchecked key " + m.group(1), KEYS.contains(m.group(1)));
			String shown = m.replaceAll("0123456789");
			check(t.id() + " has a value its text or fallback lacks", t.values().isEmpty() || t.fallback() != null);
			for (String name : t.values().keySet()) shown = shown.replace("{" + name + "}", "00");
			check(t.id() + " has an unknown placeholder: " + shown, !shown.contains("{"));
			check(t.id() + " is " + shown.length() + " characters long", shown.length() <= MAX_LENGTH);
		}
		System.out.println("note shipped: " + r + ", " + own + " own tips, " + sources + " places");
	}

	private static Object config(Path root, Map<String, CommentedConfig> configs, String key) {
		int colon = key.indexOf(':');
		CommentedConfig c = configs.computeIfAbsent(key.substring(0, colon), name -> {
			// a config the pack renamed is only in the edited copies until the new jar has run
			for (String dir : List.of("config", "configs_edited/root_config")) {
				Path file = root.resolve(dir).resolve(name + ".toml");
				if (!Files.isRegularFile(file)) continue;
				try (Reader in = Files.newBufferedReader(file)) {
					return new TomlParser().parse(in);
				} catch (Exception e) {
					throw new IllegalStateException(file.toString(), e);
				}
			}
			return CommentedConfig.inMemory();
		});
		return c.get(key.substring(colon + 1));
	}
}
