// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.trees;

import com.SaintAlfonzo.creativedelight.CDConfig;
import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Saplings from the leaves of a fruit tree that keeps growing ({@link FruitTrees}) are kept with chance
 * {@code [fruit_tree_growth] saplingDropFactor}: such a tree has ever more leaves, so each gives fewer. Broken and
 * decayed leaves alike; every other drop is left alone. Definition {@code loot_modifiers/fruit_tree_saplings.json},
 * listed in {@code glm_entries.json} (Creative Loot's GlmMerge).
 */
public class FruitTreeSaplingsModifier extends LootModifier {

	private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CreativeDelight.MOD_ID);

	public static final Supplier<Codec<FruitTreeSaplingsModifier>> CODEC = Suppliers.memoize(() ->
			RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, FruitTreeSaplingsModifier::new)));

	static {
		SERIALIZERS.register("fruit_tree_saplings", CODEC);
	}

	public FruitTreeSaplingsModifier(LootItemCondition[] conditions) {
		super(conditions);
	}

	public static void register(IEventBus modBus) {
		SERIALIZERS.register(modBus);
	}

	@Override
	@Nonnull
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
		BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
		if (state == null || loot.isEmpty() || FruitTrees.of(state.getBlock()) == null) return loot;
		double keep = CDConfig.FRUIT_TREES.saplingDropFactor.get();
		if (keep < 1) loot.removeIf(s -> s.getItem() instanceof BlockItem b && b.getBlock() instanceof SaplingBlock
				&& context.getRandom().nextDouble() >= keep);
		return loot;
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec() {
		return CODEC.get();
	}
}
