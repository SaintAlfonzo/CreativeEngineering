// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * The held item gets a click on a zombie horse before the ride does (LTP-26). Survivality's {@code rideable_zombie_horses}
 * mounts the player at the head of {@code ZombieHorse.mobInteract}, whatever is in the hand, so a Sinister Carrot (skeleton
 * horse) and a name tag did nothing. Vanilla asks the item first, too. Registered only with Survivality.
 */
public final class ZombieHorseItems {

	private ZombieHorseItems() {}

	public static void onInteract(PlayerInteractEvent.EntityInteract event) {
		if (!(event.getTarget() instanceof ZombieHorse horse) || !horse.isAlive()) return;
		Player player = event.getEntity();
		ItemStack held = event.getItemStack();
		if (held.isEmpty() || player.isSpectator()) return;
		int count = held.getCount();
		InteractionResult result = held.interactLivingEntity(player, horse, event.getHand());
		if (!result.consumesAction()) return;
		// as in Player.interactOn: a creative player keeps the item
		if (player.getAbilities().instabuild && held.getCount() < count) held.setCount(count);
		event.setCanceled(true);
		event.setCancellationResult(result);
	}
}
