// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.SaintAlfonzo.creativedelight.food.CanServings;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * AppleSkin's food tooltip row of a can: the shanks are one serving, then "x4" for the servings left (ui/tooltips #2).
 * On AppleSkin's tooltip component through mixin.appleskin.AppleSkinCanTooltipMixin; drawn by AppleSkinCanRowMixin.
 */
public interface CanShankRow {

	/** AppleSkin's own small gray text: three quarters size, 2 pixels in. */
	float SCALE = 0.75F;
	int COLOR = 0xFFAAAAAA;

	/** "x4", or null: no can, or one serving. */
	String creativedelight$servings();

	/** Where the servings start: after the shank icons and AppleSkin's own count. */
	int creativedelight$shanksWidth(java.util.function.ToIntFunction<String> fontWidth);

	static String servings(ItemStack stack) {
		int left = CanServings.servingsLeft(stack);
		return left > 1 ? "x" + left : null;
	}

	static int width(int icons, int textWidth) {
		return icons * 9 + (textWidth == 0 ? 0 : textAfter(textWidth));
	}

	/** Pixels a scaled text takes with its gap. */
	static int textAfter(int textWidth) {
		return 2 + Mth.ceil(textWidth * SCALE);
	}
}
