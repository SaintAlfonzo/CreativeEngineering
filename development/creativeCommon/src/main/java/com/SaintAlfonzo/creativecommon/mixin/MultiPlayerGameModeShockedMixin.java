// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.client.ShockedClient;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shocked: items in an open container cannot be moved. {@code handleInventoryMouseClick} is {@code m_171799_}. */
@Mixin(value = MultiPlayerGameMode.class, remap = false)
public abstract class MultiPlayerGameModeShockedMixin {

	@Inject(method = "m_171799_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedClick(int containerId, int slot, int button, ClickType type, Player player, CallbackInfo ci) {
		if (ShockedClient.blocks(ShockRules.WALK)) ci.cancel();
	}
}
