// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.voidair.VoidAir;
import com.simibubi.create.content.equipment.armor.RemainingAirOverlay;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create's backtank timer also shows while a tank supplies the air in the void ({@code voidair.client.VoidAirHud}): its
 * "eyes in water" question ({@code m_204029_}) is answered yes there.
 */
@Mixin(value = RemainingAirOverlay.class, remap = false)
public abstract class CreateAirDisplayMixin {

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;m_204029_(Lnet/minecraft/tags/TagKey;)Z"), remap = false, require = 0)
	private boolean creativeatmosphere$tankInTheVoid(LocalPlayer player, TagKey<Fluid> water) {
		return VoidAir.clientState() == VoidAir.State.TANK || player.isEyeInFluid(water);
	}
}
