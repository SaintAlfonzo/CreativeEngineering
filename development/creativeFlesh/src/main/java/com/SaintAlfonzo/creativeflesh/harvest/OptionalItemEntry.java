// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.harvest;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

/**
 * Loot entry {@code creativeflesh:optional_item} {@code {"name": "philipsruins:broken_bone", "weight": 20}}: an item
 * entry for an item of a mod Creative Flesh does not require. When the item is not registered the entry takes no part
 * in the pool (no weight, no drop), so the table loads and the other entries share the roll. A {@code minecraft:item}
 * entry with an unknown id fails the whole table instead (creative_flesh.md 8: Philip's Ruins bones).
 */
public final class OptionalItemEntry extends LootPoolSingletonContainer {

	private final ResourceLocation id;
	private Item item;
	private boolean resolved;

	OptionalItemEntry(ResourceLocation id, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
		super(weight, quality, conditions, functions);
		this.id = id;
	}

	private Item item() {
		if (!resolved) {
			item = ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
			resolved = true;
		}
		return item;
	}

	@Override
	public LootPoolEntryType getType() {
		return Harvesting.OPTIONAL_ITEM.get();
	}

	@Override
	public boolean expand(LootContext context, Consumer<LootPoolEntry> consumer) {
		return item() != null && super.expand(context, consumer);
	}

	@Override
	protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
		Item found = item();
		if (found != null) output.accept(new ItemStack(found));
	}

	public static final class Serializer extends LootPoolSingletonContainer.Serializer<OptionalItemEntry> {
		@Override
		public void serializeCustom(JsonObject json, OptionalItemEntry entry, JsonSerializationContext context) {
			super.serializeCustom(json, entry, context);
			json.addProperty("name", entry.id.toString());
		}

		@Override
		protected OptionalItemEntry deserialize(JsonObject json, JsonDeserializationContext context, int weight, int quality,
				LootItemCondition[] conditions, LootItemFunction[] functions) {
			return new OptionalItemEntry(new ResourceLocation(GsonHelper.getAsString(json, "name")), weight, quality,
					conditions, functions);
		}
	}
}
