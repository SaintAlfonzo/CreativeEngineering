// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.harvest;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

/**
 * Loot function {@code creativeflesh:harvesting_looting} {@code {"count": 1, "limit": 0}}: adds a uniform 0 to
 * {@code count x (Looting level + Harvesting level)} to the stack (R34: Harvesting levels count as Looting levels on
 * parts and flesh mobs). {@code limit} above 0 caps the stack. Use it in place of {@code minecraft:looting_enchant}, not
 * with it.
 */
public final class HarvestingLootingFunction extends LootItemConditionalFunction {

	private final int count;
	private final int limit;

	HarvestingLootingFunction(LootItemCondition[] conditions, int count, int limit) {
		super(conditions);
		this.count = count;
		this.limit = limit;
	}

	@Override
	public LootItemFunctionType getType() {
		return Harvesting.LOOTING_FUNCTION.get();
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.KILLER_ENTITY);
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		int levels = context.getLootingModifier() + Harvesting.level(context);
		if (levels > 0 && count > 0) {
			stack.grow(context.getRandom().nextInt(levels * count + 1));
			if (limit > 0 && stack.getCount() > limit) stack.setCount(limit);
		}
		return stack;
	}

	public static final class Serializer extends LootItemConditionalFunction.Serializer<HarvestingLootingFunction> {
		@Override
		public void serialize(JsonObject json, HarvestingLootingFunction function, JsonSerializationContext context) {
			super.serialize(json, function, context);
			json.addProperty("count", function.count);
			if (function.limit > 0) json.addProperty("limit", function.limit);
		}

		@Override
		public HarvestingLootingFunction deserialize(JsonObject json, JsonDeserializationContext context, LootItemCondition[] conditions) {
			return new HarvestingLootingFunction(conditions, GsonHelper.getAsInt(json, "count", 1), GsonHelper.getAsInt(json, "limit", 0));
		}
	}
}
