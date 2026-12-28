package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Definition;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Entry;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Key;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Placement;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Placements;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Sorter;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.TypedId;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.ScriptableObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Runs the pack's JEI order definition in the pack's own Rhino, then places and sorts every id of the dumps
 * (kubejs/exported) with {@link PackOrderTree}, as the client does. Usage: JeiOrderTest <instance root> [list|order];
 * list prints each section's members per mod, order every ingredient with its place, in JEI's order.
 */
public final class JeiOrderTest {

	private static final String CC = "development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/";
	private static final String[] SCRIPTS = {
			"tools/jei_order_test/prelude.js", CC + "_lib/item_dict.js", CC + "_lib/fluid_dict.js", CC + "_lib/effect_dict.js",
			CC + "_lib/multiblock_dict.js", CC + "func/tag_helper.js",
			"development/creativeEngineering/src/main/resources/kubejs_startup/creativeengineering/func/copper_families.js",
			"development/creativeCompat/src/main/resources/kubejs_startup/creativecompat/func/jei_order.js",
			"kubejs/startup_scripts/jei/mod_homes.js", "kubejs/startup_scripts/jei/frames.js", "kubejs/startup_scripts/jei/order.js", "tools/jei_order_test/collect.js"};
	/** plan_jei_order.md section 2, guns after arrows (B31). */
	private static final List<String> SECTIONS = List.of("gear", "arrows", "guns", "wood", "resources", "metal", "nether_materials",
			"end_materials", "pets", "music_discs", "exposure", "spawn_eggs", "bubbles", "utility", "engineering", "farming", "food",
			"environment", "vegetation", "earth", "nether_earth", "end_earth", "building_sets", "decor", "train_decor", "oxidized",
			"cosmetics", "simple_magic", "magic_mods", "botania", "flesh", "potions", "effects", "technical");

	/** The block table of Creative Frames, in JEI order. */
	private static final String FRAMES = "development/creativeFrames/src/main/resources/creativeframes/blocks.json";

	private static final Pattern GEN_JSON = Pattern.compile("global\\.genJson\\('(kubejs/[^']+)'\\)");

	private static int failed;

	public static void main(String[] args) throws Exception {
		Path root = Path.of(args[0]);
		long start = System.nanoTime();
		JsonObject ran = JsonParser.parseString(runScripts(root)).getAsJsonObject();
		System.out.println("      scripts ran in " + (System.nanoTime() - start) / 1_000_000 + " ms");
		packDefinition(root, ran, args.length > 1 ? args[1] : "");
		groupings(ran);
		rules();
		variants(root);
		System.out.println(failed == 0 ? "all JEI order checks passed" : failed + " check(s) FAILED");
		System.exit(failed == 0 ? 0 : 1);
	}

	private static void check(boolean ok, String what) {
		if (!ok) failed++;
		System.out.println((ok ? "ok    " : "FAIL  ") + what);
	}

	private static void same(Object got, Object want, String what) {
		check(want.equals(got), what + (want.equals(got) ? "" : "\n        got  " + got + "\n        want " + want));
	}

	private static String runScripts(Path root) throws Exception {
		Context cx = Context.enter();
		ScriptableObject scope = cx.initStandardObjects();
		Object out = null;
		for (String script : SCRIPTS) {
			String text = Files.readString(root.resolve(script));
			// global.genJson (Creative Common func/gen_data.js) reads files through Java: hand the script the ones it names
			for (Matcher m = GEN_JSON.matcher(text); m.find(); ) {
				cx.evaluateString(scope, "genFiles['" + m.group(1) + "'] = " + Files.readString(root.resolve(m.group(1))), m.group(1), 1, null);
			}
			out = cx.evaluateString(scope, text, script, 1, null);
		}
		return String.valueOf(out);
	}

	// ---- the pack's definition over the dumps ----

	private static void packDefinition(Path root, JsonObject ran, String print) throws Exception {
		JsonArray warnings = ran.getAsJsonArray("warnings");
		check(warnings.isEmpty(), "definition loads without warnings " + warnings);
		Definition def = Definition.parse(ran.get("definition").toString());
		same(new ArrayList<>(def.root("item").children.keySet()), SECTIONS, "the plan's sections, in order");

		Map<String, Set<ResourceLocation>> ids = dumpIds(root, def);
		long start = System.nanoTime();
		Map<String, Map<ResourceLocation, Set<ResourceLocation>>> tags = resolveTags(ran.getAsJsonObject("tags"), ids);
		System.out.println("      tag patterns resolved in " + (System.nanoTime() - start) / 1_000_000 + " ms, definition " + ran.get("definition").toString().length() / 1024 + " KB");
		Placements placed = Placements.build(def, (type, action) -> tags.getOrDefault(type, Map.of()).forEach(action));
		same(placed.conflicts.stream().map(Arrays::toString).toList(), List.of(), "no id on two branches");
		same(List.copyOf(placed.undefinedPaths), List.of(), "every tag path and home is a node");

		List<String> missing = new ArrayList<>();
		def.root("item").forEach(node -> node.listIndex.keySet().forEach(id -> {
			if (!ids.getOrDefault(id.type(), Set.of()).contains(id.id())) missing.add(node.pathString() + " " + id);
		}));
		same(missing, List.of(), "every listed id is in the dumps");

		List<Entry> entries = new ArrayList<>();
		for (String type : def.types) {
			for (ResourceLocation id : ids.get(type)) entries.add(entry(type, id.toString(), null, entries.size()));
		}
		// NBT: a staged Create item, and a fluid with a tag (its id's place)
		entries.add(entry("item", "create:copper_casing", stage("oxidized", false), entries.size()));
		entries.add(entry("item", "create:copper_casing", stage("exposed", false), entries.size()));
		CompoundTag potion = new CompoundTag();
		potion.putString("Potion", "minecraft:swiftness");
		entries.add(entry("fluid", "create:potion", potion, entries.size()));
		List<Entry> sorted = sort(def, placed, Map.of(), entries);

		Set<String> homeless = new LinkedHashSet<>();
		Map<String, Map<String, Integer>> members = new LinkedHashMap<>();
		List<String> order = new ArrayList<>();
		for (Entry e : sorted) {
			Placement p = placed.placeOf(new TypedId(e.type(), e.id()));
			String section = e.tag() != null && e.type().equals("item") ? "oxidized" : p == null ? "(none)" : p.segs.get(0);
			if (p == null) homeless.add(e.type() + " " + e.id().getNamespace());
			if (order.isEmpty() || !order.get(order.size() - 1).equals(section)) order.add(section);
			members.computeIfAbsent(p == null ? "(none)" : p.pathString() + (p.isHome() ? " (home)" : ""), k -> new TreeMap<>())
					.merge(e.id().getNamespace() + (e.type().equals("item") ? "" : " " + e.type()), 1, Integer::sum);
		}
		same(List.copyOf(homeless), List.of(), "every ingredient has a place");
		same(order, SECTIONS.stream().filter(order::contains).toList(), "sorted list runs through the sections once, in order");
		System.out.println("      " + sorted.size() + " ingredients; empty sections: " + SECTIONS.stream().filter(s -> !order.contains(s)).toList());
		if (print.equals("order")) sorted.forEach(e -> {
			Placement p = placed.placeOf(new TypedId(e.type(), e.id()));
			System.out.println("order\t" + (p == null ? "(none)" : p.pathString() + (p.isHome() ? " (home)" : "")) + "\t" + new TypedId(e.type(), e.id()) + (e.tag() == null ? "" : e.tag().toString()));
		});
		if (print.equals("list")) members.forEach((path, mods) -> System.out.println("      " + path + ": " + mods));

		List<String> names = sorted.stream().map(e -> new TypedId(e.type(), e.id()) + (e.tag() == null ? "" : e.tag().toString())).toList();
		int buckets = names.indexOf("minecraft:water_bucket");
		same(names.subList(buckets, buckets + 4), List.of("minecraft:water_bucket", "minecraft:lava_bucket", "fluid:minecraft:water", "fluid:minecraft:lava"),
				"a chain: all buckets, then all fluids (R6)");
		int milk = names.indexOf("minecraft:milk_bucket");
		same(names.get(milk + 1), "fluid:minecraft:milk", "a lone fluid follows its bucket (R6, R8)");
		int oven = names.indexOf("multiblock:immersiveengineering:multiblocks/coke_oven");
		check(names.indexOf("immersiveengineering:cokebrick") < oven && oven < names.indexOf("pneumaticcraft:air_compressor"), "multiblocks sit between IE and PneumaticCraft");
		int exposed = names.indexOf("create:copper_casing" + stage("exposed", false));
		int oxidized = names.indexOf("create:copper_casing" + stage("oxidized", false));
		check(exposed > 0 && oxidized == exposed + 1, "NBT stages side by side in the oxidized section, by stage");
		int cut = names.indexOf("minecraft:exposed_cut_copper");
		same(names.subList(cut, cut + 3), List.of("minecraft:exposed_cut_copper", "minecraft:weathered_cut_copper", "minecraft:oxidized_cut_copper"), "id stages in the oxidized section, by stage");
		check(names.indexOf("minecraft:cut_copper") < cut, "the clean item stays in its own section");
		check(names.indexOf("effect:minecraft:speed") > names.indexOf("minecraft:tipped_arrow"), "effects after potions");
		check(names.indexOf("ftbquests:barrier") > names.indexOf("effect:minecraft:luck"), "technical items end the list");
		frames(root, ran.getAsJsonArray("framesHidden"), placed, names);
	}

	/** Creative Frames: the shown items stand together in the table's order, the hidden ones are not among them. */
	private static void frames(Path root, JsonArray hidden, Placements placed, List<String> names) throws Exception {
		List<String> want = new ArrayList<>();
		Set<String> gone = new TreeSet<>();
		for (JsonElement e : frameRows(root)) {
			JsonObject row = e.getAsJsonObject();
			if (row.has("replaces")) row.getAsJsonArray("replaces").forEach(old -> gone.add(old.getAsString()));
			(row.has("order") ? want : gone).add(row.get("id").getAsString());
		}
		List<String> got = names.stream().filter(n -> {
			Placement p = n.contains("{") || n.startsWith("fluid:") || n.startsWith("effect:") || n.startsWith("multiblock:") ? null
					: placed.placeOf(new TypedId("item", new ResourceLocation(n)));
			return p != null && !p.isHome() && p.pathString().equals("building_sets/frames");
		}).toList();
		same(got.stream().filter(want::contains).toList(), want, "framed blocks in the order of creative_frames_blocks.csv");
		// every style of the headstock is an item; the table has one row for all
		same(got.stream().filter(n -> !want.contains(n)).collect(Collectors.toCollection(TreeSet::new)),
				names.stream().filter(n -> n.startsWith("railways:copycat_headstock_")).collect(Collectors.toCollection(TreeSet::new)),
				"the other headstock styles, nothing else");
		int plain = got.indexOf("railways:copycat_headstock");
		check(got.subList(plain, plain + 7).stream().allMatch(n -> n.startsWith("railways:copycat_headstock")), "headstock styles side by side");
		int start = names.indexOf(got.get(0));
		same(names.subList(start, start + got.size()), got, "framed blocks stand together, " + got.size() + " items");
		Set<String> hides = new TreeSet<>();
		hidden.forEach(e -> hides.add(e.getAsString()));
		same(hides, gone, "hidden: the " + gone.size() + " replaced and dropped items");
		same(hides.stream().filter(id -> !names.contains(id)).toList(), List.of(), "every hidden id is in the dumps");
		// neither shown nor hidden: a new or renamed item the table lacks
		same(names.stream().filter(n -> n.matches("(framedblocks|copycats|creativeframes):.*|create:copycat_.*") && !got.contains(n) && !hides.contains(n)).toList(),
				List.of(), "no framed or copycat item is in neither list");
	}

	private static JsonArray frameRows(Path root) throws Exception {
		return JsonParser.parseString(Files.readString(root.resolve(FRAMES))).getAsJsonObject().getAsJsonArray("rows");
	}

	private static Map<String, Set<ResourceLocation>> dumpIds(Path root, Definition def) throws Exception {
		Map<String, Set<ResourceLocation>> ids = new HashMap<>();
		def.types.forEach(t -> ids.put(t, new LinkedHashSet<>()));
		try (var files = Files.list(root.resolve("kubejs/exported/items_by_mod"))) {
			for (Path f : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
				JsonParser.parseString(Files.readString(f)).getAsJsonObject().getAsJsonArray("items").forEach(e -> ids.get("item").add(new ResourceLocation(e.getAsString())));
			}
		}
		// the mod's own new items, until a dump holds them
		frameRows(root).forEach(e -> {
			String id = e.getAsJsonObject().get("id").getAsString();
			if (id.startsWith("creativeframes:")) ids.get("item").add(new ResourceLocation(id));
		});
		for (String id : JsonParser.parseString(Files.readString(root.resolve("kubejs/exported/fluids.json"))).getAsJsonObject().keySet()) {
			if (!id.contains("flowing") && !id.equals("minecraft:empty")) ids.get("fluid").add(new ResourceLocation(id));
		}
		for (Map.Entry<String, JsonElement> mod : JsonParser.parseString(Files.readString(root.resolve("kubejs/exported/mob_effects.json"))).getAsJsonObject().entrySet()) {
			mod.getValue().getAsJsonObject().keySet().forEach(id -> ids.get("effect").add(new ResourceLocation(id)));
		}
		// multiblocks have no dump: the dict's ids, plus one the definition does not list
		def.root("multiblock").forEach(n -> n.listIndex.keySet().stream().filter(t -> t.type().equals("multiblock")).forEach(t -> ids.get("multiblock").add(t.id())));
		ids.get("multiblock").add(new ResourceLocation("immersivepetroleum:multiblocks/pumpjack"));
		return ids;
	}

	/** The recorded tag event calls over the dump ids: exact ids, '@mod' and '/regex/' entries, as KubeJS resolves them. */
	private static Map<String, Map<ResourceLocation, Set<ResourceLocation>>> resolveTags(JsonObject calls, Map<String, Set<ResourceLocation>> ids) {
		Map<String, Map<ResourceLocation, Set<ResourceLocation>>> out = new HashMap<>();
		for (String type : calls.keySet()) {
			Map<ResourceLocation, Set<ResourceLocation>> tags = out.computeIfAbsent(type, k -> new LinkedHashMap<>());
			for (JsonElement el : calls.getAsJsonArray(type)) {
				JsonArray call = el.getAsJsonArray();
				Set<ResourceLocation> members = tags.computeIfAbsent(new ResourceLocation(call.get(1).getAsString()), k -> new LinkedHashSet<>());
				String entry = call.get(2).getAsString();
				Collection<ResourceLocation> hit;
				if (entry.startsWith("@")) hit = ids.get(type).stream().filter(id -> id.getNamespace().equals(entry.substring(1))).toList();
				else if (entry.startsWith("/")) {
					Pattern pattern = Pattern.compile(entry.substring(1, entry.length() - 1));
					hit = ids.get(type).stream().filter(id -> pattern.matcher(id.toString()).find()).toList();
				}
				else hit = ids.get(type).contains(new ResourceLocation(entry)) ? List.of(new ResourceLocation(entry)) : List.of();
				if (call.get(0).getAsString().equals("add")) members.addAll(hit);
				else members.removeAll(hit);
			}
		}
		return out;
	}

	// ---- the player options, on the pack's own facets ----

	private static void groupings(JsonObject ran) {
		JsonObject def = ran.getAsJsonObject("definition").deepCopy();
		def.add("trees", JsonParser.parseString("""
				{"main": [
					{"id": "wood", "sort": ["group:wood"], "list": ["minecraft:dark_oak_log", "minecraft:oak_log", "minecraft:oak_planks", "minecraft:dark_oak_planks",
						"minecraft:stripped_oak_log", "minecraft:oak_stairs", "quark:vertical_oak_planks"]},
					{"id": "sets", "sort": ["group:color"], "list": ["minecraft:light_blue_wool", "minecraft:blue_concrete", "minecraft:white_concrete", "minecraft:blue_wool",
						"minecraft:white_wool", "minecraft:light_blue_concrete_powder", "minecraft:light_blue_concrete", "quark:blue_concrete_slab"]}]}"""));
		def.add("modHome", new JsonObject());
		def.add("typeHome", new JsonObject());
		Definition parsed = Definition.parse(def.toString());
		same(ids(parsed, Map.of("wood", "form", "color", "color")), List.of(
				"oak_planks", "vertical_oak_planks", "dark_oak_planks", "oak_stairs", "oak_log", "dark_oak_log", "stripped_oak_log",
				"white_wool", "white_concrete", "light_blue_wool", "light_blue_concrete", "light_blue_concrete_powder", "blue_wool", "blue_concrete", "blue_concrete_slab"),
				"wood by form, sets by color (defaults)");
		same(ids(parsed, Map.of("wood", "wood", "color", "material")), List.of(
				"oak_planks", "vertical_oak_planks", "oak_stairs", "oak_log", "stripped_oak_log", "dark_oak_planks", "dark_oak_log",
				"white_wool", "light_blue_wool", "blue_wool", "white_concrete", "light_blue_concrete", "blue_concrete", "blue_concrete_slab", "light_blue_concrete_powder"),
				"wood by type, sets by material");
		same(ids(parsed, Map.of()), ids(parsed, Map.of("wood", "form", "color", "color")), "no option: the first value of each grouping");
	}

	private static List<String> ids(Definition def, Map<String, String> options) {
		Placements placed = Placements.build(def, (type, action) -> { });
		List<Entry> entries = new ArrayList<>();
		def.root("item").forEach(n -> n.listIndex.keySet().forEach(id -> entries.add(entry(id.type(), id.id().toString(), null, entries.size()))));
		return sort(def, placed, options, entries).stream().map(e -> e.id().getPath()).toList();
	}

	// ---- placement rules on small definitions ----

	private static void rules() {
		Definition def = Definition.parse("""
				{"types": [["item", "multiblock", "fluid"], "effect"], "modOrder": ["b", "a"],
				 "modHome": {"a": "one", "b": "one", "c": "one/kid", "t": "tech"},
				 "trees": {"main": [
					{"id": "tech", "atEnd": true},
					{"id": "one", "list": ["a:own"], "children": [{"id": "kid", "sort": ["list"], "list": ["a:kid", "fluid:a:kid"]}]},
					{"id": "nbt", "nbt": [
						{"type": "fluid", "id": "create:potion", "values": {"Bottle": "SPLASH"}},
						{"type": "item", "values": {"Bottle": "SPLASH"}}]},
					{"id": "plain", "list": ["a:plain"]},
					{"id": "beside", "besideParent": true, "follow": {"a:own": ["a:after"]}}]}}""");
		Placements placed = Placements.build(def, (type, action) -> { });
		CompoundTag splash = new CompoundTag();
		splash.putString("Bottle", "SPLASH");
		CompoundTag regular = new CompoundTag();
		regular.putString("Bottle", "REGULAR");
		List<Entry> entries = List.of(
				entry("effect", "a:fx", null, 0), entry("item", "x:nohome", null, 1), entry("item", "t:tool", null, 2), entry("item", "a:home", null, 3),
				entry("fluid", "b:home", null, 4), entry("multiblock", "b:home", null, 5), entry("item", "b:home", null, 6), entry("item", "a:own", null, 7),
				entry("fluid", "a:kid", null, 8), entry("item", "a:kid", null, 9), entry("item", "c:home", null, 10), entry("item", "a:after", null, 11),
				entry("fluid", "create:potion", splash, 12), entry("fluid", "create:potion", regular, 13), entry("item", "a:plain", splash, 14), entry("item", "a:plain", null, 15));
		List<String> got = sort(def, placed, Map.of(), entries).stream().map(e -> new TypedId(e.type(), e.id()) + (e.tag() == null ? "" : e.tag().getString("Bottle"))).toList();
		same(got, List.of("a:own", "a:after", "a:kid", "fluid:a:kid", "c:home", "b:home", "multiblock:b:home", "fluid:b:home", "a:home",
				"a:plainSPLASH", "fluid:create:potionSPLASH", "a:plain", "x:nohome", "fluid:create:potionREGULAR", "t:tool", "effect:a:fx"),
				"own, beside, child, child's home, homes by mod order then type, NBT by stack id, unplaced, atEnd, next tree");
	}

	// ---- the sorts by potion and by enchantment, over every potion of the dump ----

	private static void variants(Path root) throws Exception {
		Definition def = Definition.parse("""
				{"types": [["item", "fluid", "effect"]], "typeHome": {"effect": "effects"}, "trees": {"main": [
					{"id": "books", "sort": ["enchantment", "list"], "list": ["minecraft:enchanted_book", "quark:ancient_tome"]},
					{"id": "potions", "sort": ["potion", "list"], "list": ["minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion",
						"potionbundles:potion_bundle", "creativebrewing:potion_bucket", "fluid:create:potion", "minecraft:tipped_arrow"]},
					{"id": "effects", "sort": ["list"], "list": ["effect:minecraft:speed", "effect:minecraft:slowness", "effect:minecraft:poison"]}]}}""");
		Placements placed = Placements.build(def, (type, action) -> { });
		List<Entry> entries = new ArrayList<>();
		Set<String> effects = new LinkedHashSet<>();
		List<String> forms = List.of("item minecraft:tipped_arrow 0", "fluid create:potion 2", "fluid create:potion 0", "fluid create:potion 1",
				"item creativebrewing:potion_bucket 0", "item potionbundles:potion_bundle 0", "item minecraft:lingering_potion 0",
				"item minecraft:splash_potion 0", "item minecraft:potion 0");
		int potions = 0;
		for (String form : forms) {
			String[] f = form.split(" ");
			for (Map.Entry<String, JsonElement> mod : JsonParser.parseString(Files.readString(root.resolve("kubejs/exported/potions.json"))).getAsJsonObject().entrySet()) {
				for (Map.Entry<String, JsonElement> potion : mod.getValue().getAsJsonObject().entrySet()) {
					JsonArray of = potion.getValue().getAsJsonObject().getAsJsonArray("effects");
					List<String> ids = new ArrayList<>();
					of.forEach(e -> ids.add(e.getAsJsonObject().get("effect").getAsString()));
					// one effect JEI does not list
					ids.stream().filter(id -> !id.equals("minecraft:luck")).forEach(effects::add);
					JsonObject first = of.isEmpty() ? null : of.get(0).getAsJsonObject();
					entries.add(variant(f[0], f[1], potion.getKey(), entries.size(), new PackOrderTree.Variant(PackOrderTree.POTION,
							first == null ? potion.getKey() : String.join(" ", ids), first == null ? null : new ResourceLocation(ids.get(0)),
							Integer.parseInt(f[2]), first == null ? 0 : first.get("amplifier").getAsInt(), first == null ? 0 : first.get("duration").getAsInt())));
					potions++;
				}
			}
		}
		effects.forEach(id -> entries.add(entry("effect", id, null, entries.size())));
		// as the creative tabs list them: the highest level first, the others later
		String[][] books = {{"minecraft:enchanted_book", "sharpness", "5"}, {"minecraft:enchanted_book", "mending", "1"}, {"quark:ancient_tome", "sharpness", "6"},
				{"minecraft:enchanted_book", "sharpness", "1"}, {"minecraft:enchanted_book", "sharpness", "10"}, {"minecraft:enchanted_book", "sharpness", "2"}};
		for (String[] b : books) {
			entries.add(variant("item", b[0], b[1] + " " + b[2], entries.size(), new PackOrderTree.Variant(PackOrderTree.ENCHANTMENT, b[1], null, 0, Integer.parseInt(b[2]), 0)));
		}
		List<Entry> sorted = sort(def, placed, Map.of(), entries);
		same(sorted.subList(0, books.length).stream().map(e -> e.tag().getString("is")).toList(),
				List.of("sharpness 1", "sharpness 2", "sharpness 5", "sharpness 10", "sharpness 6", "mending 1"), "per enchantment the books by level, then the tomes");

		List<Entry> bottles = sorted.subList(books.length, books.length + potions);
		List<String> groups = new ArrayList<>();
		for (Entry e : bottles) {
			String group = e.variant().group();
			if (groups.isEmpty() || !groups.get(groups.size() - 1).equals(group)) groups.add(group);
		}
		same(groups.size(), new LinkedHashSet<>(groups).size(), "each effect's potions stay together");
		check(groups.indexOf("minecraft:water") < groups.indexOf("minecraft:speed"), "potions without effects first");
		check(groups.indexOf("minecraft:speed") + 1 == groups.indexOf("minecraft:slowness") && groups.indexOf("minecraft:slowness") < groups.indexOf("minecraft:poison"),
				"effects in the order of the effects section");
		same(groups.get(groups.size() - 1), "minecraft:luck", "potions of an effect JEI lacks last");
		same(bottles.stream().filter(e -> e.variant().group().equals("minecraft:poison")).map(e -> e.id().getPath() + " " + e.variant().form() + " "
				+ e.tag().getString("is").substring("minecraft:".length())).toList(), poison(), "drink, splash, lingering, bundle, bucket, fluid, arrow, each by level and length");
	}

	private static List<String> poison() {
		List<String> out = new ArrayList<>();
		for (String form : List.of("potion 0", "splash_potion 0", "lingering_potion 0", "potion_bundle 0", "potion_bucket 0", "potion 0", "potion 1", "potion 2", "tipped_arrow 0")) {
			for (String kind : List.of("poison", "long_poison", "strong_poison")) out.add(form + " " + kind);
		}
		return out;
	}

	private static Entry variant(String type, String id, String is, int index, PackOrderTree.Variant variant) {
		CompoundTag tag = new CompoundTag();
		tag.putString("is", is);
		ResourceLocation rl = new ResourceLocation(id);
		return new Entry(type, rl, tag, rl.getNamespace(), index, index, rl::getPath, variant);
	}

	// ---- shared ----

	private static CompoundTag stage(String stage, boolean waxed) {
		CompoundTag tag = new CompoundTag();
		tag.putString("CreativeOxidationStage", stage);
		tag.putBoolean("CreativeOxidationWaxed", waxed);
		return tag;
	}

	private static Entry entry(String type, String id, CompoundTag tag, int index) {
		ResourceLocation rl = new ResourceLocation(id);
		return new Entry(type, rl, tag, rl.getNamespace(), index, index, rl::getPath, null);
	}

	private static List<Entry> sort(Definition def, Placements placed, Map<String, String> options, List<Entry> entries) {
		Sorter sorter = new Sorter(def, placed, options);
		entries.forEach(sorter::add);
		Map<Entry, Key> keys = new java.util.IdentityHashMap<>();
		entries.forEach(e -> keys.put(e, sorter.keyOf(e)));
		List<Entry> sorted = new ArrayList<>(entries);
		sorted.sort((a, b) -> keys.get(a).compareTo(keys.get(b)));
		return sorted;
	}
}
