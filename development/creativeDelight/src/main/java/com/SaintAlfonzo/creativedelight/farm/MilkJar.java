// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farm;

import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Milking into a Supplementaries jar in the hand. Loaded only with Supplementaries: callers check first. */
final class MilkJar {
	private MilkJar() {}

	static boolean is(ItemStack held) {
		return held.is(((Block) ModRegistry.JAR.get()).asItem());
	}

	/**
	 * One jar of {@code held} with {@code portion} (a filled bottle or bowl of the liquid) poured in, by the placed jar's own
	 * rules; empty when it does not fit: the jar is full or holds another liquid, items or a mob.
	 */
	static ItemStack pour(ItemStack held, ItemStack portion) {
		JarBlockTile jar = new JarBlockTile(BlockPos.ZERO, ((Block) ModRegistry.JAR.get()).defaultBlockState());
		BlockEntity saved = jar;   // through the vanilla type, so the build maps the calls
		CompoundTag tag = BlockItem.getBlockEntityData(held);
		if (tag != null) saved.load(tag);
		if (!jar.canInteractWithSoftFluidTank() || jar.fluidHolder.tryDrainItem(portion, null, null, false) == null) return ItemStack.EMPTY;
		ItemStack out = held.copy();
		out.setCount(1);
		saved.saveToItem(out);
		return out;
	}
}
