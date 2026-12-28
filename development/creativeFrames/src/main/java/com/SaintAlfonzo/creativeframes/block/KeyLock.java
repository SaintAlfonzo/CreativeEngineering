// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

/** Netherite doors: a Supplementaries key locks them. Without Supplementaries they open by hand. */
final class KeyLock {

	private static final boolean ON = ModList.get().isLoaded("supplementaries");

	private KeyLock() {}

	/** Server side: whether this click opens the block. A click that sets or clears the key does not. */
	static boolean opens(FrameTile tile, Player player, InteractionHand hand, String name) {
		return !ON || Keys.opens(tile, player, hand, name);
	}

	/** Apart, so Supplementaries' classes load only when it is there. */
	private static final class Keys {

		static boolean opens(FrameTile tile, Player player, InteractionHand hand, String name) {
			String key = IKeyLockable.getKeyPassword(player.getItemInHand(hand)), lock = tile.password();
			if (lock == null) {
				if (key == null) return true;
				tile.setPassword(key);
				say(player, key.length() <= IKeyLockable.MAX_ITEM_NAME_LEN ? Component.translatable("message.supplementaries.safe.assigned_key", key)
						: Component.translatable("message.supplementaries.safe.assigned_key_generic"));
				click(tile);
				return false;
			}
			if (key != null && player.isSecondaryUseActive() && (player.isCreative() || key.equals(lock))) {
				tile.setPassword(null);
				say(player, Component.translatable("message.supplementaries.safe.cleared"));
				click(tile);
				return false;
			}
			if (player.isCreative()) return true;
			IKeyLockable.KeyStatus status = ItemsUtil.hasKeyInInventory(player, lock);
			if (status == IKeyLockable.KeyStatus.CORRECT_KEY) return true;
			say(player, Component.translatable(status == IKeyLockable.KeyStatus.INCORRECT_KEY ? "message.supplementaries.safe.incorrect_key"
					: "message.supplementaries." + name + ".locked"));
			return false;
		}

		private static void say(Player player, Component text) {
			player.displayClientMessage(text, true);
		}

		private static void click(FrameTile tile) {
			BlockPos pos = tile.getBlockPos();
			tile.getLevel().playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5F, 1.5F);
		}
	}
}
