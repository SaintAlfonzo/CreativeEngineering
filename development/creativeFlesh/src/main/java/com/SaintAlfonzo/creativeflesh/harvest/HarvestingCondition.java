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

/** Loot condition {@code creativeflesh:harvesting} {@code {"min": 1}}: the killer's Harvesting level is at least min. */
public final class HarvestingCondition implements LootItemCondition {

	private final int min;

	public HarvestingCondition(int min) {
		this.min = min;
	}

	@Override
	public LootItemConditionType getType() {
		return Harvesting.LEVEL_CONDITION.get();
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.KILLER_ENTITY);
	}

	@Override
	public boolean test(LootContext context) {
		return Harvesting.level(context) >= min;
	}

	public static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<HarvestingCondition> {
		@Override
		public void serialize(JsonObject json, HarvestingCondition condition, JsonSerializationContext context) {
			json.addProperty("min", condition.min);
		}

		@Override
		public HarvestingCondition deserialize(JsonObject json, JsonDeserializationContext context) {
			return new HarvestingCondition(GsonHelper.getAsInt(json, "min", 1));
		}
	}
}
