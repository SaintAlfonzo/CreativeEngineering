// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.SaintAlfonzo.creativecompat.mixin.LcTraderItemAccessor;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.api.traders.blockentity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.common.traders.TraderSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * What a mod keeps about a placed block outside its block entity, brought in line after {@link BlockSwap}:
 * Lightman's Currency's trader holds the block's item.
 */
final class SwapExtras {

	private SwapExtras() {}

	/** What to do once the blocks are changed. */
	interface Before {
		Before NOTHING = (level, places) -> {};
		/** The swap must not happen. */
		Before REFUSED = (level, places) -> {};

		void finish(Level level, List<BlockPos> places);
	}

	/** Asked before anything changes. */
	static Before before(Block to) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(to);
		if (id == null) return Before.REFUSED;
		// Waystones keeps the color a sharestone links to in its own list: it is dyed as an item only (owner)
		if (id.getNamespace().equals("waystones") && id.getPath().endsWith("sharestone")) return Before.REFUSED;
		if (id.getNamespace().equals("lightmanscurrency") && ModList.get().isLoaded("lightmanscurrency")) return Traders.before(to);
		return Before.NOTHING;
	}

	static void after(Level level, List<BlockPos> places, Before before) {
		before.finish(level, places);
	}

	/** The terminal's icon and the name of an unnamed trader come from the item of the block it was placed as. */
	private static final class Traders {

		static Before before(Block to) {
			return (level, places) -> {
				for (BlockPos p : places) {
					if (!(level.getBlockEntity(p) instanceof TraderBlockEntity<?> holder)) continue;
					TraderData trader = holder.getRawTraderData();
					if (trader == null) continue;
					if (trader instanceof LcTraderItemAccessor item) item.creativecompat$setTraderItem(to.asItem());
					CompoundTag change = new CompoundTag();
					change.putString("TraderBlock", ForgeRegistries.ITEMS.getKey(to.asItem()).toString());
					change.putLong("ID", trader.getID());
					TraderSaveData.MarkTraderDirty(change);
				}
			};
		}
	}
}
