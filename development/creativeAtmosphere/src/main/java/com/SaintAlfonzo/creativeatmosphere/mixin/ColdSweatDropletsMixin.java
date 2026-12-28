// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.client.ScreenDrops;

import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cold Sweat's water drops on the screen follow the pack's wetness (row temperature #127): how many come is read from it
 * instead of Cold Sweat's own value, and drops and trails are drawn as faint as the player is little wet. Client only,
 * applies only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.client.event.WetnessRenderer", remap = false)
public abstract class ColdSweatDropletsMixin {

	@Redirect(method = "onRenderOverlay", at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElse(Ljava/lang/Object;)Ljava/lang/Object;"),
			remap = false)
	private static Object creativeatmosphere$packWetness(Optional<?> own, Object none) {
		double wet = ScreenDrops.wetness();
		return Double.isNaN(wet) ? ((Optional<Object>) own).orElse(none) : (Object) wet;
	}

	/** More drops at once and more often in a thunderstorm (row temperature #131). */
	@ModifyConstant(method = "onRenderOverlay", constant = @Constant(intValue = 5), remap = false)
	private static int creativeatmosphere$most(int own) {
		return ScreenDrops.pouring() ? own * 2 : own;
	}

	@ModifyConstant(method = "onRenderOverlay", constant = @Constant(floatValue = 0.0015F), remap = false)
	private static float creativeatmosphere$rate(float own) {
		return ScreenDrops.pouring() ? own * 2 : own;
	}

	/** Cold and frozen water colors (rows temperature #149, #161); the spyglass view keeps them, drawn over the same event. */
	@Redirect(method = "onRenderOverlay", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/BiomeColors;m_108811_(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I"),
			remap = false)
	private static int creativeatmosphere$color(BlockAndTintGetter level, BlockPos pos) {
		return ScreenDrops.color(ScreenDrops.around(Minecraft.getInstance().player), BiomeColors.getAverageWaterColor(level, pos));
	}

	@ModifyArg(method = "onRenderOverlay", at = @At(value = "INVOKE",
			target = "Lcom/momosoftworks/coldsweat/client/event/WetnessRenderer;renderQuadDirect(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIFFFFFII)V"),
			index = 10, remap = false)
	private static float creativeatmosphere$opacity(float alpha) {
		return alpha * ScreenDrops.opacity();
	}
}
