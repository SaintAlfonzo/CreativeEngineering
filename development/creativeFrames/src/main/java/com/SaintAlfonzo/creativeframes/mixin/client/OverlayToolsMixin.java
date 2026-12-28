// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.client.screen.overlay.FrameBackgroundOverlay;
import xfacthd.framedblocks.client.screen.overlay.OneWayWindowOverlay;
import xfacthd.framedblocks.client.screen.overlay.ToggleWaterloggableOverlay;

/** The hints next to the crosshair show for the tools that took over. */
@Mixin(value = {FrameBackgroundOverlay.class, OneWayWindowOverlay.class, ToggleWaterloggableOverlay.class}, remap = false)
public abstract class OverlayToolsMixin {

	@Redirect(method = "isValidTool", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativeframes$tool(ItemStack stack, Item item) {
		return FrameTools.is(stack, item);
	}
}
