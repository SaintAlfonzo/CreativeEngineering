// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.util.Utils;

/** A reinforced copycat block gives its Framed Reinforcement back however it is taken away, the wrench included (premises L13). */
public final class ReinforcementDrop extends LootModifier {

	static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CreativeFrames.ID);

	private static final Supplier<Codec<ReinforcementDrop>> CODEC =
			Suppliers.memoize(() -> RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, ReinforcementDrop::new)));

	static {
		SERIALIZERS.register("reinforcement", CODEC);
	}

	public ReinforcementDrop(LootItemCondition[] conditions) {
		super(conditions);
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
		BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
		if (state != null && state.getBlock() instanceof ICopycatBlock && state.getBlock().getLootTable().equals(context.getQueriedLootTableId())
				&& FrameExtras.get(context.getParamOrNull(LootContextParams.BLOCK_ENTITY), FrameConverter.REINFORCED) && !onlyPart(state, context))
			loot.add(new ItemStack(Utils.FRAMED_REINFORCEMENT.get()));
		return loot;
	}

	/** Copycats+ takes one layer, board or slab half off by asking for the drops of a block of that part alone; the reinforced rest stays. */
	private static boolean onlyPart(BlockState asked, LootContext context) {
		Vec3 at = context.getParamOrNull(LootContextParams.ORIGIN);
		BlockState there = at == null ? null : context.getLevel().getBlockState(new BlockPos(at));
		return there != null && there.is(asked.getBlock()) && there != asked;
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec() {
		return CODEC.get();
	}
}
