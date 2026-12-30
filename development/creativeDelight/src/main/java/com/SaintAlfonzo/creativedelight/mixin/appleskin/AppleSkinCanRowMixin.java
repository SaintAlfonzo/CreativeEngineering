// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.appleskin;

import com.SaintAlfonzo.creativedelight.compat.CanShankRow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws a can's servings behind the shanks of one serving ({@link CanShankRow}). The text goes in right after AppleSkin's
 * shanks, before the saturation row, and widens the shank row's own width (local 2), so Raspberry Pie's one-row layout
 * places the saturation after it. SRG names, AppleSkin 2.4.2 only.
 */
@Mixin(targets = "squeek.appleskin.client.TooltipOverlayHandler$FoodTooltipRenderer", remap = false)
public abstract class AppleSkinCanRowMixin {

	@Unique
	private CanShankRow creativedelight$row;

	@Inject(method = "<init>", at = @At("RETURN"), remap = false)
	private void creativedelight$row(@Coerce Object tooltip, CallbackInfo ci) {
		creativedelight$row = tooltip instanceof CanShankRow row && row.creativedelight$servings() != null ? row : null;
	}

	@ModifyVariable(method = "m_142069_", index = 2, at = @At(value = "FIELD", opcode = 180, ordinal = 0,
			target = "Lsqueek/appleskin/client/TooltipOverlayHandler$FoodTooltip;saturationBars:I"), remap = false)
	private int creativedelight$widen(int shanks, Font font) {
		if (creativedelight$row == null) return shanks;
		return Math.max(shanks, creativedelight$row.creativedelight$shanksWidth(font::width)
				+ CanShankRow.textAfter(font.width(creativedelight$row.creativedelight$servings())));
	}

	@Inject(method = "m_183452_", at = @At(value = "FIELD", opcode = 180, ordinal = 0,
			target = "Lsqueek/appleskin/client/TooltipOverlayHandler$FoodTooltip;hungerBarsText:Ljava/lang/String;"), remap = false)
	private void creativedelight$drawServings(Font font, int x, int y, PoseStack pose, ItemRenderer items, int z, CallbackInfo ci) {
		if (creativedelight$row == null) return;
		pose.pushPose();
		pose.translate(x + creativedelight$row.creativedelight$shanksWidth(font::width), y, z);
		pose.scale(CanShankRow.SCALE, CanShankRow.SCALE, CanShankRow.SCALE);
		font.draw(pose, creativedelight$row.creativedelight$servings(), 2.0F, 2.0F, CanShankRow.COLOR);
		pose.popPose();
	}
}
