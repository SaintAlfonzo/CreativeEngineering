// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MagmaHeat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A Bloviator's blast cools the player it hits (row temperature #143): TAIL of {@code BloviatorEntity#tick} (m_8119_),
 * on the server, while its blow reaches the player by its own check. Applies only with Cloud Storage.
 */
@Mixin(targets = "com.github.alexthe668.cloudstorage.entity.BloviatorEntity", remap = false)
public abstract class CloudstorageBloviatorMixin {

	@Shadow(remap = false)
	public abstract Entity getPushingEntity();

	@Shadow(remap = false)
	public abstract boolean canPush(Entity entity);

	@Inject(method = "m_8119_", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$coldBlast(CallbackInfo ci) {
		if (((Entity) (Object) this).level.isClientSide) return;
		try {
			if (getPushingEntity() instanceof Player player && canPush(player)) MagmaHeat.blast(player);
		} catch (Throwable t) {
			HookFaults.once("CloudstorageBloviatorMixin", t);
		}
	}
}
