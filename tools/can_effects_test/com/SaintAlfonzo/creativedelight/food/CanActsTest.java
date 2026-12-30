// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Scriptable;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/** What a can does when eaten (cans/canning #20): the generated table, the acts, the random effects and the tooltip lines. */
public class CanActsTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static String fx(JsonObject can) {
		StringBuilder out = new StringBuilder();
		for (JsonElement e : can.getAsJsonArray("effects")) {
			JsonObject o = e.getAsJsonObject();
			out.append(o.get("effect").getAsString().replace("minecraft:", "")).append(' ').append(o.get("ticks").getAsInt())
					.append(' ').append(o.get("amp").getAsInt()).append("; ");
		}
		return out.toString();
	}

	static String acts(JsonObject can) {
		StringBuilder out = new StringBuilder();
		if (can.has("acts")) for (JsonElement e : can.getAsJsonArray("acts")) out.append(e.getAsString()).append("; ");
		return out.toString();
	}

	static void table(JsonObject cans) {
		for (Map.Entry<String, JsonElement> can : cans.entrySet()) {
			JsonObject c = can.getValue().getAsJsonObject();
			if (!c.has("acts")) continue;
			for (JsonElement line : c.getAsJsonArray("acts")) {
				CanActs.Act act = CanActs.parse(line.getAsString());
				check(act != null && (act.effect() == null || ForgeRegistries.MOB_EFFECTS.containsKey(act.effect())), can.getKey() + ": " + line);
			}
		}
		Map<String, String> effects = Map.of(
				"canned_pufferfishs", "hunger 300 3; nausea 300 1; poison 1200 2; ",
				"canned_rotten_flesh", "hunger 600 1; ",
				"canned_spider_eyes", "poison 100 1; ",
				"canned_posionous_potatos", "poison 100 1; ",
				"canned_glow_berries", "glowing 300 0; ",
				"canned_golden_apples", "regeneration 33 1; speed 200 1; farmersdelight:nourishment 200 0; ",
				"canned_enchanted_apples", "regeneration 133 2; speed 400 2; farmersdelight:nourishment 400 0; ",
				"canned_suspicious_stew", "",
				"canned_crab_pasta", "farmersdelight:nourishment 3600 0; ",
				"canned_lush_moss_salad", "glowing 1800 0; regeneration 82 0; ");
		effects.forEach((can, want) -> check(want.equals(fx(cans.getAsJsonObject(can))), can + " effects: " + fx(cans.getAsJsonObject(can))));
		check(fx(cans.getAsJsonObject("canned_golden_apples")).equals(fx(cans.getAsJsonObject("canned_golden_apple"))), "both golden apple cans alike");
		check(fx(cans.getAsJsonObject("canned_glow_berries")).equals(fx(cans.getAsJsonObject("canned_glow_berry"))), "both glow berry cans alike");
		Map<String, String> acts = new java.util.HashMap<>();
		String[] rows = {
				"canned_chorus_fruits", "teleport; ",
				"canned_golden_chorus_fruit", "teleport 32; ",
				"canned_enchanted_golden_chorus_fruit", "teleport 64; ",
				"canned_honey_bottles", "cure minecraft:poison; ",
				"canned_honey_bread", "cure minecraft:slowness; cure minecraft:poison; ",
				"canned_powdered_milk", "cure_all; ",
				"canned_suspicious_stew", "random_effects 3; ",
				"canned_strawberry", "heal 2; ",
				"canned_ancient_fruit", "exp 10; ",
				"canned_bowl_of_exotic_fruits", "exp 8; ",
				"canned_apple", ""};
		for (int i = 0; i < rows.length; i += 2) acts.put(rows[i], rows[i + 1]);
		acts.forEach((can, want) -> check(want.equals(acts(cans.getAsJsonObject(can))), can + " acts: " + acts(cans.getAsJsonObject(can))));
	}

	static void parse() {
		for (String bad : List.of("", "fly", "teleport 3", "teleport 16", "teleport far", "teleport 32 2", "cure", "cure Bad Id", "heal", "heal x", "heal 0", "exp -5", "random_effects 3 4")) {
			check(CanActs.parse(bad) == null, "refused: '" + bad + "'");
		}
	}

	/** How far each chorus can may send its eater (L36): the plain fruit's reach, then the golden or gilded fruit's. */
	static void teleport() {
		check(CanActs.parse("teleport").amount() == 0 && CanActs.parse("teleport 32").amount() == 32, "teleport reaches");
		RandomSource random = RandomSource.create(11);
		double[] side = new double[3];
		int[] reaches = {CanActs.CHORUS_REACH, 32, 64};
		for (int r = 0; r < 3; r++) {
			double up = 0, down = 0;
			for (int i = 0; i < 20000; i++) {
				var to = CanActs.target(100, 70, -50, reaches[r], -64, 319, random);
				side[r] = Math.max(side[r], Math.max(Math.abs(to.x - 100), Math.abs(to.z + 50)));
				up = Math.max(up, to.y - 70);
				down = Math.max(down, 70 - to.y);
			}
			check(side[r] <= reaches[r] / 2.0 && side[r] > reaches[r] / 2.0 - 0.1, "reach " + reaches[r] + " sideways: " + side[r]);
			check(up == reaches[r] - 9 && down == 8, "reach " + reaches[r] + " up " + up + ", down " + down);
		}
		check(side[0] < side[1] && side[1] < side[2], "plain, golden, gilded: each farther than the one before");
		for (int i = 0; i < 2000; i++) {
			double y = CanActs.target(0, -60, 0, 64, -64, -20, random).y;
			check(y >= -64 && y <= -20, "inside the world: " + y);
		}
		CanActs.set("minecraft:golden_apple", List.of("teleport 32"));
		CanActs.set("minecraft:chorus_fruit", List.of("teleport"));
		check(CanActs.lines(Items.GOLDEN_APPLE).get(0).toString().contains("can.teleport_far")
				&& !CanActs.lines(Items.CHORUS_FRUIT).get(0).toString().contains("far"), "tooltip tells them apart");
	}

	/** The list as cans.js hands it over: a JavaScript array, one unknown line in it. */
	static void fromScript() {
		Context cx = Context.enter();
		Scriptable scope = cx.initStandardObjects();
		Object list = cx.evaluateString(scope, "var c = {acts: ['cure minecraft:poison', 'fly', 'he' + 'al 3']}; c.acts", "cans.js", 1, null);
		check(list instanceof List<?>, "a script array is a list");
		CanActs.set("minecraft:apple", (List<?>) list);
		check(CanActs.of(Items.APPLE).equals(List.of(new CanActs.Act(CanActs.Kind.CURE, 0, new ResourceLocation("poison")),
				new CanActs.Act(CanActs.Kind.HEAL, 3, null))), "read from a script: " + CanActs.of(Items.APPLE));
		check(CanActs.of(Items.BREAD).isEmpty(), "an item without acts");
		List<Component> lines = CanActs.lines(Items.APPLE);
		check(lines.size() == 2 && lines.get(0).toString().contains("effect.minecraft.poison") && lines.get(1).toString().contains("1.5"), "lines: " + lines);
	}

	static void random() {
		Map<MobEffect, Integer> pool = CanActs.brewable(ForgeRegistries.POTIONS, UnaryOperator.identity(), e -> false);
		check(pool.get(MobEffects.POISON) == 1 && pool.get(MobEffects.MOVEMENT_SPEED) == 1 && pool.get(MobEffects.MOVEMENT_SLOWDOWN) > 1, "level II effects: " + pool);
		check(pool.get(MobEffects.NIGHT_VISION) == 0 && pool.get(MobEffects.WEAKNESS) == 0, "level I effects");
		check(!pool.containsKey(MobEffects.HEAL) && !pool.containsKey(MobEffects.HARM), "no instant effects");
		check(!pool.containsKey(MobEffects.WITHER), "only effects a potion carries");
		Map<MobEffect, Integer> ruled = CanActs.brewable(ForgeRegistries.POTIONS, e -> e == MobEffects.LUCK ? MobEffects.WITHER : e, e -> e == MobEffects.POISON);
		check(ruled.containsKey(MobEffects.WITHER) && !ruled.containsKey(MobEffects.LUCK) && !ruled.containsKey(MobEffects.POISON), "remapped and removed effects");

		RandomSource random = RandomSource.create(5);
		Set<MobEffect> seen = new HashSet<>();
		boolean three = true, length = true, level = true;
		for (int i = 0; i < 2000; i++) {
			List<MobEffectInstance> got = CanActs.randomEffects(pool, 3, random::nextInt);
			three &= got.stream().map(MobEffectInstance::getEffect).distinct().count() == 3 && got.size() == 3;
			for (MobEffectInstance e : got) {
				length &= e.getDuration() == 100;
				level &= e.getAmplifier() == (pool.get(e.getEffect()) > 0 ? 1 : 0);
				seen.add(e.getEffect());
			}
		}
		check(three, "three different effects each time");
		check(length, "5 seconds each");
		check(level, "level II, or I without a level II potion");
		check(seen.equals(pool.keySet()), "every effect of the pool comes up, harmful ones too");
		check(CanActs.randomEffects(Map.of(MobEffects.POISON, 1), 3, random::nextInt).size() == 1, "a pool smaller than three");
	}

	static void lines() {
		// no language file here: the lines are compared by their keys
		String poison = CanServingsTooltip.line(new MobEffectInstance(MobEffects.POISON, 1200, 2), 1).toString();
		String hunger = CanServingsTooltip.line(new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).toString();
		check(poison.contains("effect.minecraft.poison") && poison.contains("potion.potency.2") && poison.contains("1:00")
				&& !poison.contains("can.chance"), "a certain effect: " + poison);
		check(hunger.contains("can.chance") && hunger.contains("30") && !hunger.contains("potency"), "a chance: " + hunger);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		table(JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonObject("cans"));
		parse();
		fromScript();
		teleport();
		random();
		lines();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
