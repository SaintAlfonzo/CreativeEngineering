// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.harvest;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

/**
 * Loot modifier {@code creativeflesh:harvesting} (plan_creative_flesh.md section 7; replaces {@code biomancy:despoil},
 * which Creative Flesh switches off). Definition {@code data/creativeflesh/loot_modifiers/harvesting.json}: player kill
 * of a non-baby mob by a killer with Harvesting (R14; no empty-hand roll). Rolls the mob's own table
 * {@code creativeflesh:harvesting/<namespace>/<path>} once into the drops, only for the mob's own death table (not for
 * other tables rolled with the same context); a mob without a table (flesh mobs R35, Biomancy blobs A12) gets nothing.
 * A held Harvesting Sickle loses 1 durability per harvest.
 */
public final class HarvestingModifier extends LootModifier {

	public static final Supplier<Codec<HarvestingModifier>> CODEC = Suppliers.memoize(() ->
			RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, HarvestingModifier::new)));

	public HarvestingModifier(LootItemCondition[] conditions) {
		super(conditions);
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec() {
		return CODEC.get();
	}

	@Nonnull
	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
		Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
		if (!(entity instanceof LivingEntity victim)) return loot;
		ResourceLocation queried = context.getQueriedLootTableId();
		if (queried != null && !queried.equals(victim.getLootTable())) return loot;
		Entity killer = context.getParamOrNull(LootContextParams.KILLER_ENTITY);
		if (Harvesting.level(killer) <= 0) return loot;
		ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(victim.getType());
		if (type == null) return loot;
		LootTable table = context.getLevel().getServer().getLootTables().get(Harvesting.table(type));
		if (table == LootTable.EMPTY) return loot;
		table.getRandomItemsRaw(context, loot::add);
		Harvesting.wearSickle(killer);
		return loot;
	}
}
