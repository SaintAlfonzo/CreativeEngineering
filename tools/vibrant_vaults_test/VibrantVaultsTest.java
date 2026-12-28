// SPDX-License-Identifier: GPL-3.0-only
import net.zlt.create_vibrant_vaults.VaultKind;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/**
 * Headless checks of the Vibrant Vaults port (mod-integration #201, brief misc_2026-12-17 section 12): the 101 kinds
 * (D122), the joining rule (R94: one block entity type per kind, so no join across type, color or orientation), the
 * wrench turn, and that every blockstate, model, texture, CT sprite, lang line, loot table and mining tag entry is there
 * for the 101 blocks. Runs VaultKind (no Minecraft classes) and reads the resources; no game. Run by
 * tools/test_vibrant_vaults.sh. The live checks are SQ-VBV-01 to -03 and CQ-VBV-01.
 */
public class VibrantVaultsTest {
	static final String NS = "create_vibrant_vaults";
	static int fails = 0, checks = 0;
	static Path res, src;
	static ZipFile createJar;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static String read(Path p) {
		try {
			return Files.readString(p);
		} catch (IOException e) {
			return null;
		}
	}

	static List<String> all(Pattern p, String text) {
		List<String> out = new ArrayList<>();
		Matcher m = p.matcher(text);
		while (m.find())
			out.add(m.group(1));
		return out;
	}

	/** Does the asset {@code ns:path} (under assets/ns/<kind>/path<ext>) exist in our resources or in Create's jar? */
	static boolean asset(String ref, String kind, String ext) {
		String ns = ref.contains(":") ? ref.substring(0, ref.indexOf(':')) : "minecraft";
		String path = ref.contains(":") ? ref.substring(ref.indexOf(':') + 1) : ref;
		String rel = "assets/" + ns + "/" + kind + "/" + path + ext;
		if (ns.equals(NS))
			return Files.isRegularFile(res.resolve(rel));
		if (ns.equals("minecraft") && path.equals("block/block"))
			return true;   // vanilla's root model
		if (ns.equals("create"))
			return createJar == null || createJar.getEntry(rel) != null;
		return false;
	}

	public static void main(String[] args) throws Exception {
		res = Path.of(args[0]);
		src = Path.of(args[1]);
		if (args.length > 2 && Files.isRegularFile(Path.of(args[2])))
			createJar = new ZipFile(args[2]);
		else
			System.out.println("skip create: references (no Create jar in libs/)");

		// --- the 101 kinds (D122) ---
		List<VaultKind> kinds = VaultKind.ALL;
		Set<String> ids = new LinkedHashSet<>();
		kinds.forEach(k -> ids.add(k.id()));
		check(kinds.size() == 101, "101 kinds (" + kinds.size() + ")");
		check(ids.size() == kinds.size(), "ids unique");
		check(kinds.stream().filter(k -> k.color() == null).count() == 5, "5 undyed (2 lying containers, 3 upright)");
		check(kinds.stream().filter(k -> k.color() != null).count() == 96, "96 dyed: 16 colors x 3 shapes x 2 orientations");
		check(!ids.contains("item_vault"), "no lying undyed item vault: that one is create:item_vault");
		check(ids.stream().noneMatch(i -> i.matches(".*(packager|frogport|stock_link|requester|gauge).*")),
				"none of the Create 6 blocks (packager, frogport, stock link, requester, gauge)");
		Set<String> states = new HashSet<>();
		try (var s = Files.list(res.resolve("assets/" + NS + "/blockstates"))) {
			s.forEach(p -> states.add(p.getFileName().toString().replace(".json", "")));
		}
		check(states.equals(ids), "the blockstate files are exactly the 101 ids (upstream 0.2.0's blocks)");
		check(ids.containsAll(List.of("shipping_container", "red_shipping_container", "blue_shipping_container",
						"basic_shipping_container", "red_item_vault", "vertical_item_vault", "vertical_shipping_container")),
				"the ids the r1221a rows use exist");

		// --- joining rule (R94) ---
		// ConnectivityHandler.partAt joins only block entities of one type and of one main axis; VaultBlocks registers
		// one type per kind under the kind's own id. Distinct ids therefore mean no join across type, color or
		// orientation; lying x and z never join because the axes differ (Create's rule).
		String reg = read(src.resolve("net/zlt/create_vibrant_vaults/block/VaultBlocks.java"));
		check(reg != null && reg.contains("r.blockEntity(kind.id(), VaultBlockEntity::new)") && reg.contains(".validBlocks(block)"),
				"VaultBlocks registers one block entity type per kind, valid for that kind's block only");
		int joinPairs = 0, distinct = 0;
		for (VaultKind a : kinds)
			for (VaultKind b : kinds)
				if (a != b) {
					joinPairs++;
					if (!a.id().equals(b.id()))
						distinct++;
				}
		check(joinPairs == distinct, "every pair of different kinds has different block entity ids (" + distinct + " pairs)");
		VaultKind red = new VaultKind(VaultKind.Shape.SHIPPING_CONTAINER, "red", false);
		VaultKind blue = new VaultKind(VaultKind.Shape.SHIPPING_CONTAINER, "blue", false);
		VaultKind redVault = new VaultKind(VaultKind.Shape.ITEM_VAULT, "red", false);
		VaultKind plain = new VaultKind(VaultKind.Shape.SHIPPING_CONTAINER, null, false);
		VaultKind redUp = new VaultKind(VaultKind.Shape.SHIPPING_CONTAINER, "red", true);
		check(Set.of(red.id(), blue.id(), redVault.id(), plain.id(), redUp.id()).size() == 5,
				"SQ-VBV-02's row: red, blue, red vault, undyed and upright red container are 5 types");
		String be = read(src.resolve("net/zlt/create_vibrant_vaults/block/VaultBlockEntity.java"));
		check(be != null && be.contains("ConnectivityHandler.partAt(getType(), level"),
				"the inventory gathers parts of its own type only (Create's looks up create:item_vault)");

		// --- wrench turn ---
		boolean turnOk = true;
		for (VaultKind k : kinds) {
			VaultKind t = k.turned();
			if (t == null) {
				turnOk &= k.vertical() && k.shape() == VaultKind.Shape.ITEM_VAULT && k.color() == null;
				continue;
			}
			turnOk &= t.vertical() != k.vertical() && t.shape() == k.shape() && java.util.Objects.equals(t.color(), k.color())
					&& ids.contains(t.id()) && k.equals(t.turned());
		}
		check(turnOk, "the wrench turns every kind into the other orientation of its shape and color; the upright undyed vault into create:item_vault");

		// --- blockstates and models ---
		Pattern modelRef = Pattern.compile("\"model\"\\s*:\\s*\"([^\"]+)\"");
		Pattern parentRef = Pattern.compile("\"parent\"\\s*:\\s*\"([^\"]+)\"");
		Pattern texRef = Pattern.compile("\"(?!parent\")[a-z0-9_]+\"\\s*:\\s*\"((?:[a-z0-9_]+:)?block/[^\"]+)\"");
		Pattern variantKey = Pattern.compile("\"([a-z=,_]*)\"\\s*:\\s*\\{\\s*\"model\"");
		List<String> missing = new ArrayList<>();
		for (VaultKind k : kinds) {
			String bs = read(res.resolve("assets/" + NS + "/blockstates/" + k.id() + ".json"));
			if (bs == null) {
				missing.add("blockstate " + k.id());
				continue;
			}
			Set<String> variants = new HashSet<>(all(variantKey, bs));
			Set<String> want = k.vertical() ? Set.of("") : Set.of("axis=x,large=false", "axis=x,large=true", "axis=z,large=false", "axis=z,large=true");
			if (!variants.equals(want))
				missing.add("variants of " + k.id() + " " + variants);
			for (String m : all(modelRef, bs)) {
				// walk the parent chain; every texture on the way must exist
				String model = m;
				for (int depth = 0; model != null && depth < 5; depth++) {
					if (!asset(model, "models", ".json")) {
						missing.add("model " + model + " (" + k.id() + ")");
						break;
					}
					if (!model.startsWith(NS + ":"))
						break;
					String json = read(res.resolve("assets/" + NS + "/models/" + model.substring(NS.length() + 1) + ".json"));
					for (String t : all(texRef, json))
						if (!asset(t, "textures", ".png"))
							missing.add("texture " + t + " (" + model + ")");
					List<String> parents = all(parentRef, json);
					model = parents.isEmpty() ? null : parents.get(0);
				}
			}
			String item = read(res.resolve("assets/" + NS + "/models/item/" + k.id() + ".json"));
			if (item == null || !item.contains("\"" + NS + ":block/" + k.id() + "\""))
				missing.add("item model " + k.id());
		}
		check(missing.isEmpty(), "blockstates (4 lying, 1 upright variant), block models with their parents and textures, item models: complete for 101" + (missing.isEmpty() ? "" : " " + missing.subList(0, Math.min(8, missing.size()))));

		// --- connected texture sprites (VaultCTBehaviour asks these at stitch time) ---
		List<String> sprites = new ArrayList<>();
		int spriteCount = 0;
		for (VaultKind k : kinds)
			for (String face : k.faces())
				for (String size : VaultKind.SIZES) {
					spriteCount++;
					if (!Files.isRegularFile(res.resolve("assets/" + NS + "/textures/" + k.sprite(face, size) + ".png")))
						sprites.add(k.sprite(face, size));
				}
		check(sprites.isEmpty(), "CT sprites small, medium, large of every face: " + spriteCount + " files" + (sprites.isEmpty() ? "" : " missing " + sprites.subList(0, Math.min(8, sprites.size()))));
		check(spriteCount == 50 * 12 + 51 * 6, "12 sprites per lying look, 6 per upright look (906)");

		// --- lang ---
		String lang = read(res.resolve("assets/" + NS + "/lang/en_us.json"));
		List<String> badLang = new ArrayList<>();
		for (VaultKind k : kinds)
			if (lang == null || !lang.contains("\"block." + NS + "." + k.id() + "\": \"" + k.englishName() + "\""))
				badLang.add(k.id());
		check(badLang.isEmpty(), "en_us names every block as upstream" + (badLang.isEmpty() ? "" : " " + badLang));
		check(lang != null && lang.contains("\"tooltip." + NS + ".acts_as_vault\": \"Acts as a Create vault\""), "tooltip line \"Acts as a Create vault\" (R94)");
		check(lang != null && lang.contains("\"itemGroup." + NS + ".base\""), "creative tab name");

		// --- data: loot tables and the pickaxe tag ---
		List<String> badLoot = new ArrayList<>();
		for (VaultKind k : kinds) {
			String loot = read(res.resolve("data/" + NS + "/loot_tables/blocks/" + k.id() + ".json"));
			if (loot == null || !loot.contains("\"name\": \"" + NS + ":" + k.id() + "\"") || loot.contains("random_sequence"))
				badLoot.add(k.id());
		}
		check(badLoot.isEmpty(), "a 1.19.2 loot table (no random_sequence) dropping the block itself, for each" + (badLoot.isEmpty() ? "" : " " + badLoot));
		String pick = read(res.resolve("data/minecraft/tags/blocks/mineable/pickaxe.json"));
		check(pick != null && ids.stream().allMatch(i -> pick.contains("\"" + NS + ":" + i + "\"")), "every block is mineable with a pickaxe");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
