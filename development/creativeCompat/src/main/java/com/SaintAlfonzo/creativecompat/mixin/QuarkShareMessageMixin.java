// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.quark.base.network.message.ShareItemMessage;

/**
 * The server drops Quark's share packet, which carries any stack the client makes up ({@code share.ShareChat} replaces
 * it). Done in the packet, not in {@code ItemSharingModule}: that class is full of client types.
 */
@Mixin(value = ShareItemMessage.class, remap = false)
public abstract class QuarkShareMessageMixin {

	@Inject(method = "receive", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$dropped(NetworkEvent.Context context, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(true);
	}
}
