// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.client.screen.overlay.CamoRotationOverlay;
import xfacthd.framedblocks.client.screen.overlay.PrismOffsetOverlay;
import xfacthd.framedblocks.client.screen.overlay.SplitLineOverlay;
import xfacthd.framedblocks.client.screen.overlay.ToggleYSlopeOverlay;

/** As {@link OverlayToolsMixin}, for the hints that compare the item itself. */
@Mixin(value = {CamoRotationOverlay.class, PrismOffsetOverlay.class, SplitLineOverlay.class, ToggleYSlopeOverlay.class}, remap = false)
public abstract class OverlayItemToolsMixin {

	@Redirect(method = "isValidTool", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41720_()Lnet/minecraft/world/item/Item;"))
	private Item creativeframes$tool(ItemStack stack) {
		return FrameTools.asFramed(stack);
	}
}
