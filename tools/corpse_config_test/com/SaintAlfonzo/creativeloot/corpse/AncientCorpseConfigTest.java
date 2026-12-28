// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.corpse;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * FT18 (tooling/generators-and-tests #8): the {@code ancient_corpses} block of loot_config.json against its reader. The
 * reader keeps a default for a key it does not find, so a misspelled key goes unnoticed: here every value of the pack's
 * file is changed in turn, and a change the config does not show is a key nobody reads. Argument: loot_config.json.
 */
public class AncientCorpseConfigTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static AncientCorpseConfig read(JsonObject block) throws Exception {
		Constructor<AncientCorpseConfig> c = AncientCorpseConfig.class.getDeclaredConstructor(JsonObject.class);
		c.setAccessible(true);
		return c.newInstance(block);
	}

	/** Every value of the config as text (arrays by content). */
	static String dump(Object o) throws Exception {
		if (o == null) return "null";
		if (o instanceof AncientCorpseConfig) {
			StringBuilder b = new StringBuilder();
			for (Field f : AncientCorpseConfig.class.getFields()) if (!Modifier.isStatic(f.getModifiers())) b.append(f.getName()).append('=').append(dump(f.get(o))).append('\n');
			return b.toString();
		}
		if (o instanceof Record) {
			StringBuilder b = new StringBuilder("{");
			for (RecordComponent c : o.getClass().getRecordComponents()) b.append(c.getName()).append(':').append(dump(c.getAccessor().invoke(o))).append(' ');
			return b.append('}').toString();
		}
		if (o instanceof List<?> l) {
			StringBuilder b = new StringBuilder("[");
			for (Object e : l) b.append(dump(e)).append(',');
			return b.append(']').toString();
		}
		if (o instanceof Map<?, ?> m) {
			StringBuilder b = new StringBuilder("(");
			for (Object k : m.keySet().stream().map(Object::toString).sorted().toList()) b.append(k).append('=').append(dump(m.get(k))).append(',');
			return b.append(')').toString();
		}
		if (o.getClass().isArray()) {
			StringBuilder b = new StringBuilder("<");
			for (int i = 0; i < Array.getLength(o); i++) b.append(Array.get(o, i)).append(',');
			return b.append('>').toString();
		}
		return o.toString();
	}

	static JsonElement changed(JsonPrimitive p) {
		if (p.isBoolean()) return new JsonPrimitive(!p.getAsBoolean());
		if (p.isNumber()) return p.getAsDouble() == Math.rint(p.getAsDouble()) ? new JsonPrimitive(p.getAsInt() + 1) : new JsonPrimitive(p.getAsDouble() + 0.001);
		return new JsonPrimitive(p.getAsString() + "_changed");
	}

	/** Changes each value below {@code at} in turn; a config that does not change means the key is not read. */
	static void walk(JsonObject root, JsonElement at, String path, String before) throws Exception {
		if (at.isJsonObject()) {
			JsonObject o = at.getAsJsonObject();
			for (String key : new ArrayList<>(o.keySet())) {
				if (key.startsWith("_") || key.equals("requires")) continue;
				JsonElement v = o.get(key);
				if (v.isJsonPrimitive()) {
					o.add(key, changed(v.getAsJsonPrimitive()));
					check(!dump(read(root)).equals(before), "nothing reads " + path + "." + key);
					o.add(key, v);
				} else walk(root, v, path + "." + key, before);
			}
		} else if (at.isJsonArray()) {
			JsonArray a = at.getAsJsonArray();
			for (int i = 0; i < a.size(); i++) {
				JsonElement v = a.get(i);
				if (v.isJsonPrimitive()) {
					a.set(i, changed(v.getAsJsonPrimitive()));
					check(!dump(read(root)).equals(before), "nothing reads " + path + "[" + i + "]");
					a.set(i, v);
				} else walk(root, v, path + "[" + i + "]", before);
			}
		}
	}

	static boolean chance(double v) {
		return v >= 0 && v <= 1;
	}

	public static void main(String[] args) throws Exception {
		JsonObject block = JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonObject("ancient_corpses");
		AncientCorpseConfig c = read(block);
		walk(block, block, "ancient_corpses", dump(c));
		check(dump(read(block)).equals(dump(c)), "the walk left the block as it was");

		// a misspelled key is what the walk is for: prove it sees one
		JsonObject typo = JsonParser.parseString(block.toString()).getAsJsonObject();
		typo.getAsJsonObject("armor").addProperty("enchant_chanse", 0.5);
		check(dump(read(typo)).equals(dump(c)), "an unknown key changes nothing");

		// the pack's values make sense together
		check(chance(c.cave.chunkChance()) && chance(c.ocean.baseChunkChance()) && chance(c.remains.chunkChance()), "chunk chances between 0 and 1");
		for (int i = 1; i < c.cave.curveY().size(); i++) check(c.cave.curveY().get(i)[0] > c.cave.curveY().get(i - 1)[0], "y_curve heights ascend");
		check(c.cave.curveY().size() == c.cave.curveWeight().size() && c.cave.curveWeight().stream().allMatch(AncientCorpseConfigTest::chance), "y_curve weights between 0 and 1");
		check(c.armor.chances().stream().allMatch(AncientCorpseConfigTest::chance), "armor chances between 0 and 1");
		List<String> slots = List.of("feet", "legs", "chest", "head");
		for (List<String> chain : c.armor.chains()) check(chain.size() == 4 && chain.containsAll(slots), "armor chain names each slot once: " + chain);
		for (String m : c.armor.materialWeights().keySet()) check(c.armor.items().containsKey(m), "armor material " + m + " has items");
		c.armor.items().forEach((m, s) -> check(s.keySet().containsAll(slots) && c.armor.materialWeights().containsKey(m), "armor items " + m + " have four slots and a weight"));
		check(c.armor.damageMin() <= c.armor.damageMax() && c.armor.enchantLevelMin() <= c.armor.enchantLevelMax(), "armor ranges ascend");
		for (String m : c.hands.materialWeights().keySet()) check(c.hands.items().containsKey(m), "tool material " + m + " has items");
		c.hands.items().forEach((m, t) -> check(t.keySet().containsAll(c.hands.toolWeights().keySet()), "tool items " + m + " have every tool type"));
		check(c.hands.supplies().keySet().equals(java.util.Set.of("cave", "ocean")), "offhand supplies for both corpse kinds");
		c.hands.supplies().values().forEach(s -> check(s.min() >= 1 && s.min() <= s.max() && s.max() <= 64, "supply " + s));
		c.remains.drops().forEach(d -> check(d.min() <= d.max() && chance(d.chance()), "remains drop " + d));

		// without the block: the built-in defaults
		AncientCorpseConfig d = read(new JsonObject());
		check(d.enabled && d.footprint == 3 && d.headroom == 3 && d.cave.maxY() == 48 && d.cave.curveY().size() == 7, "defaults: placement");
		check(d.armor.chains().size() == 3 && d.armor.chances().size() == 4 && d.armor.items().keySet().equals(d.armor.materialWeights().keySet()), "defaults: armor");
		check(d.hands.items().keySet().equals(d.hands.materialWeights().keySet()) && d.hands.guaranteeTool() && d.remains.drops().size() == 2, "defaults: hands and remains");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
