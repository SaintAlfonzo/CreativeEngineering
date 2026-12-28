// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import dev.ftb.mods.ftbchunks.data.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.data.Protection;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.api.traders.blockentity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.common.traders.permissions.Permissions;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Who may change the look of a block: only those who may edit it. A trader asks its own permissions, SecurityCraft's
 * blocks and Waystones' records their owner, FTB Chunks the claim. The client knows none of these for certain, so it
 * answers yes and the server decides.
 */
public final class BlockOwners {

	private BlockOwners() {}

	/** {@code player} may change the block at {@code pos} and all its parts. */
	public static boolean mayEdit(Level level, Player player, InteractionHand hand, BlockPos pos, BlockState state) {
		if (!Utils.mayBuild(player, pos)) return false;
		if (level.isClientSide) return true;
		for (BlockPos part : BlockParts.of(level, pos, state)) {
			if (!level.mayInteract(player, part)) return false;
			if (ModList.get().isLoaded("ftbchunks") && Claims.closed(player, hand, part)) return false;
			BlockEntity entity = level.getBlockEntity(part);
			if (entity == null) continue;
			if (ModList.get().isLoaded("lightmanscurrency") && !Traders.mayEdit(entity, player)) return false;
			if (!Reflected.mayEdit(level, entity, player)) return false;
		}
		return true;
	}

	/** Somebody's own block, for changes nobody makes by hand (soapy air). */
	public static boolean owned(Level level, BlockPos pos, BlockState state) {
		for (BlockPos part : BlockParts.of(level, pos, state)) {
			BlockEntity entity = level.getBlockEntity(part);
			if (entity == null) continue;
			if (ModList.get().isLoaded("lightmanscurrency") && entity instanceof TraderBlockEntity<?>) return true;
			if (Reflected.owned(entity)) return true;
		}
		return false;
	}

	private static final class Claims {
		static boolean closed(Player player, InteractionHand hand, BlockPos pos) {
			return FTBChunksAPI.isManagerLoaded() && FTBChunksAPI.getManager().protect(player, hand, pos, Protection.EDIT_BLOCK, null);
		}
	}

	private static final class Traders {
		static boolean mayEdit(BlockEntity entity, Player player) {
			if (!(entity instanceof TraderBlockEntity<?> holder)) return true;
			TraderData trader = holder.getRawTraderData();
			return trader == null || trader.hasPermission(player, Permissions.EDIT_SETTINGS);
		}
	}

	/** SecurityCraft and Waystones have no jar on the compile path. A class that changed answers no. */
	private static final class Reflected {

		static boolean mayEdit(Level level, BlockEntity entity, Player player) {
			try {
				Class<?> ownable = type("securitycraft", "net.geforcemods.securitycraft.api.IOwnable");
				if (ownable != null && ownable.isInstance(entity)) {
					return (boolean) ownable.getMethod("isOwnedBy", Player.class).invoke(entity, player);
				}
				Class<?> holder = type("waystones", "net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase");
				if (holder != null && holder.isInstance(entity)) {
					Class<?> api = type("waystones", "net.blay09.mods.waystones.api.IWaystone");
					Method may = type("waystones", "net.blay09.mods.waystones.core.PlayerWaystoneManager")
							.getMethod("mayEditWaystone", Player.class, Level.class, api);
					Object answer = may.invoke(null, player, level, holder.getMethod("getWaystone").invoke(entity));
					return "ALLOW".equals(((Enum<?>) answer).name());
				}
				return true;
			} catch (ReflectiveOperationException | LinkageError e) {
				return false;
			}
		}

		static boolean owned(BlockEntity entity) {
			try {
				Class<?> ownable = type("securitycraft", "net.geforcemods.securitycraft.api.IOwnable");
				Class<?> holder = type("waystones", "net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase");
				return ownable != null && ownable.isInstance(entity) || holder != null && holder.isInstance(entity);
			} catch (ReflectiveOperationException | LinkageError e) {
				return true;
			}
		}

		private static Class<?> type(String mod, String name) throws ClassNotFoundException {
			return ModList.get().isLoaded(mod) ? Class.forName(name) : null;
		}
	}
}
