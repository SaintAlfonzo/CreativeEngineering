// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.harvest;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.Set;

/**
 * Loot condition {@code creativeflesh:harvesting_chance} {@code {"chance": 0.25}}: passes with chance x the killer's
 * Harvesting level, capped at 1 (R36, R37). With no Harvesting the chance applies once (A11), so a flesh mob table can
 * use it for drops that need no Harvesting.
 */
public final class HarvestingChanceCondition implements LootItemCondition {

	private final float chance;

	public HarvestingChanceCondition(float chance) {
		this.chance = chance;
	}

	@Override
	public LootItemConditionType getType() {
		return Harvesting.CHANCE_CONDITION.get();
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.KILLER_ENTITY);
	}

	@Override
	public boolean test(LootContext context) {
		float scaled = Math.min(1.0F, chance * Math.max(1, Harvesting.level(context)));
		return context.getRandom().nextFloat() < scaled;
	}

	public static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<HarvestingChanceCondition> {
		@Override
		public void serialize(JsonObject json, HarvestingChanceCondition condition, JsonSerializationContext context) {
			json.addProperty("chance", condition.chance);
		}

		@Override
		public HarvestingChanceCondition deserialize(JsonObject json, JsonDeserializationContext context) {
			return new HarvestingChanceCondition(GsonHelper.getAsFloat(json, "chance"));
		}
	}
}
