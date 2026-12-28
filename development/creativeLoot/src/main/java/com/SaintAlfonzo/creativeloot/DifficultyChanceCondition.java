// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.core.Registry;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Loot condition {@code creativeloot:difficulty_chance}: a random chance scaled by the world's difficulty when the
 * loot is rolled. The multiplier is fixed in code (CS-160, CS-187): peaceful x1.5, easy x1, normal x0.75, hard x0.5,
 * lower on harder worlds. The scaled chance is capped at 1.
 * <pre>{"condition": "creativeloot:difficulty_chance", "chance": 0.15}</pre>
 * Used by the clothing pools the loot rules add to cold and hot structure chests (data/creativeloot/kubejs/loot/
 * 07_rules.js, row loot-tables #6). Vanilla 1.19.2 has no difficulty loot condition, and the pre-roll tables are
 * built once per reload, so the difficulty is read at roll time here.
 */
public class DifficultyChanceCondition implements LootItemCondition {

	public static final DeferredRegister<LootItemConditionType> CONDITIONS =
			DeferredRegister.create(Registry.LOOT_ITEM_REGISTRY, CreativeLoot.MOD_ID);
	public static final RegistryObject<LootItemConditionType> TYPE =
			CONDITIONS.register("difficulty_chance", () -> new LootItemConditionType(new Serializer()));

	/** Multipliers by {@link Difficulty#getId()}: peaceful, easy, normal, hard. */
	static final double[] MULTIPLIER = { 1.5, 1.0, 0.75, 0.5 };

	public static void register(IEventBus modBus) {
		CONDITIONS.register(modBus);
	}

	private final float chance;

	public DifficultyChanceCondition(float chance) {
		this.chance = chance;
	}

	/** The chance used on a world of difficulty id {@code difficultyId} (0 peaceful to 3 hard), capped at 1. */
	public static double scaledChance(double base, int difficultyId) {
		int k = Math.max(0, Math.min(MULTIPLIER.length - 1, difficultyId));
		return Math.min(1.0, base * MULTIPLIER[k]);
	}

	@Override
	public LootItemConditionType getType() {
		return TYPE.get();
	}

	@Override
	public boolean test(LootContext ctx) {
		Difficulty d = ctx.getLevel().getDifficulty();
		return ctx.getRandom().nextFloat() < scaledChance(chance, d.getId());
	}

	public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<DifficultyChanceCondition> {
		@Override
		public void serialize(JsonObject json, DifficultyChanceCondition condition, JsonSerializationContext ctx) {
			json.addProperty("chance", condition.chance);
		}

		@Override
		public DifficultyChanceCondition deserialize(JsonObject json, JsonDeserializationContext ctx) {
			return new DifficultyChanceCondition(GsonHelper.getAsFloat(json, "chance"));
		}
	}
}
