// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.SaintAlfonzo.creativecompat.mixin.LcTraderItemAccessor;
import com.mojang.logging.LogUtils;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.api.traders.blockentity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.common.traders.TraderSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

/**
 * What a mod keeps about a placed block outside its block entity, brought in line after {@link BlockSwap}:
 * Waystones' record of a sharestone holds the color it links to, Lightman's Currency's trader the block's item.
 */
final class SwapExtras {

	private static final Logger LOGGER = LogUtils.getLogger();

	private SwapExtras() {}

	/** What to do once the blocks are changed. */
	interface Before {
		Before NOTHING = (level, places) -> {};
		/** The swap must not happen. */
		Before REFUSED = (level, places) -> {};

		void finish(Level level, List<BlockPos> places);
	}

	/** Looked up before anything changes, so a mod that changed its classes stops the swap and loses nothing. */
	static Before before(Level level, @Nullable BlockEntity entity, Block to) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(to);
		if (id == null) return Before.REFUSED;
		if (id.getNamespace().equals("waystones") && id.getPath().endsWith("sharestone")) {
			return Sharestones.before(level, entity, to);
		}
		if (id.getNamespace().equals("lightmanscurrency") && ModList.get().isLoaded("lightmanscurrency")) return Traders.before(to);
		return Before.NOTHING;
	}

	static void after(Level level, List<BlockPos> places, Before before) {
		before.finish(level, places);
	}

	/** Waystones has no jar on the compile path. */
	private static final class Sharestones {

		private static final String CORE = "net.blay09.mods.waystones.core.";

		static Before before(Level level, @Nullable BlockEntity entity, Block to) {
			try {
				ClassLoader loader = to.getClass().getClassLoader();
				Class<?> api = Class.forName("net.blay09.mods.waystones.api.IWaystone", false, loader);
				Class<?> record = Class.forName(CORE + "Waystone", false, loader);
				Class<?> manager = Class.forName(CORE + "WaystoneManager", false, loader);
				Class<?> holder = Class.forName("net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase", false, loader);
				Method fromExisting = holder.getMethod("initializeFromExisting", ServerLevelAccessor.class, record, ItemStack.class);
				Method fromBase = holder.getMethod("initializeFromBase", holder);
				Method add = manager.getMethod("addWaystone", api);
				Object saved = manager.getMethod("get", MinecraftServer.class).invoke(null, level.getServer());
				if (!holder.isInstance(entity)) return Before.REFUSED;
				Object old = holder.getMethod("getWaystone").invoke(entity);
				if (!(boolean) api.getMethod("isValid").invoke(old)) return Before.REFUSED;

				Object color = to.getClass().getMethod("getColor").invoke(to);
				ResourceLocation type = (ResourceLocation) Class.forName(CORE + "WaystoneTypes", false, loader)
						.getMethod("getSharestone", net.minecraft.world.item.DyeColor.class).invoke(null, color);
				Constructor<?> make = record.getConstructor(ResourceLocation.class, UUID.class, ResourceKey.class, BlockPos.class,
						boolean.class, UUID.class);
				Object now = make.newInstance(type, api.getMethod("getWaystoneUid").invoke(old), api.getMethod("getDimension").invoke(old),
						api.getMethod("getPos").invoke(old), api.getMethod("wasGenerated").invoke(old), api.getMethod("getOwnerUid").invoke(old));
				record.getMethod("setName", String.class).invoke(now, api.getMethod("getName").invoke(old));
				record.getMethod("setGlobal", boolean.class).invoke(now, api.getMethod("isGlobal").invoke(old));
				return (world, places) -> {
					try {
						add.invoke(saved, now);
						BlockEntity lower = null;
						for (BlockPos p : places) {
							BlockEntity e = world.getBlockEntity(p);
							if (holder.isInstance(e) && lowerHalf(e.getBlockState())) lower = e;
						}
						if (lower == null) return;
						fromExisting.invoke(lower, world, now, ItemStack.EMPTY);
						for (BlockPos p : places) {
							BlockEntity e = world.getBlockEntity(p);
							if (e != lower && holder.isInstance(e)) fromBase.invoke(e, lower);
						}
					} catch (ReflectiveOperationException e) {
						LOGGER.error("[creativecompat] sharestone at {} keeps its old color in the list", places.get(0), e);
					}
				};
			} catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
				LOGGER.warn("[creativecompat] sharestones cannot be dyed or washed with this Waystones version", e);
				return Before.REFUSED;
			}
		}

		private static boolean lowerHalf(BlockState state) {
			return !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
					|| state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
		}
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
