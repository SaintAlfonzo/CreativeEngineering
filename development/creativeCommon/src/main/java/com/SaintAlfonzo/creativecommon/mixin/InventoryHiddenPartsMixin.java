// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.CompoundEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Leaves a compound effect's hidden parts (Caffeinated's Phantom Bane, {@link CompoundEffects#isHiddenPart}) out of the
 * inventory's effect list ({@code mob-and-block-tweaks #13}). Vanilla's list ignores the "no icon" flag that hides them
 * on the HUD; this Forge hook is the filter it runs on every effect, its only caller.
 */
@Mixin(value = ForgeHooksClient.class, remap = false)
public class InventoryHiddenPartsMixin {

	@Inject(method = "shouldRenderEffect", at = @At("RETURN"), cancellable = true)
	private static void creativecommon$hideParts(MobEffectInstance instance, CallbackInfoReturnable<Boolean> cir) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (cir.getReturnValueZ() && player != null && CompoundEffects.isHiddenPart(instance, player.getActiveEffects())) {
			cir.setReturnValue(false);
		}
	}
}
