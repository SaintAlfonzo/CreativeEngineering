// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A map in the offhand can be read on the move ([offhand_map] steady): it is drawn without the walking bob, the sway
 * after the view and the tilt of a hit, and it stays up while rowing a boat.
 */
@Mixin(value = ItemInHandRenderer.class, remap = false)
public abstract class OffhandMapMixin {

	@Shadow
	@Final
	private Minecraft f_109299_;
	/** The offhand stack as drawn, its height, and that height a tick ago. */
	@Shadow
	private ItemStack f_109301_;
	@Shadow
	private float f_109304_;
	@Shadow
	private float f_109305_;

	@Unique
	private static boolean creativeengineering$steady(ItemStack stack) {
		return stack.is(Items.FILLED_MAP) && CompatConfig.SPEC.isLoaded() && CompatConfig.OFFHAND_MAP.steady.get();
	}

	/** All of those movements are in the pose both hands share; the offhand's own animations start from a fresh one. */
	@ModifyArg(method = "m_109314_", at = @At(value = "INVOKE", ordinal = 1,
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;m_109371_(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"),
			index = 7, require = 1, remap = false)
	private PoseStack creativeengineering$steadyPose(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
			float swing, ItemStack stack, float lowered, PoseStack pose, MultiBufferSource buffers, int light) {
		return hand == InteractionHand.OFF_HAND && creativeengineering$steady(stack) ? new PoseStack() : pose;
	}

	/** Vanilla lowers both hands while the player rows. */
	@Inject(method = "m_109311_", at = @At("TAIL"), require = 1, remap = false)
	private void creativeengineering$staysUp(CallbackInfo ci) {
		LocalPlayer player = f_109299_.player;
		if (player == null || !player.isHandsBusy() || !creativeengineering$steady(f_109301_)
				|| !ItemStack.isSameItemSameTags(f_109301_, player.getOffhandItem())) return;
		f_109304_ = Math.min(1.0F, f_109305_ + 0.4F);
	}
}
