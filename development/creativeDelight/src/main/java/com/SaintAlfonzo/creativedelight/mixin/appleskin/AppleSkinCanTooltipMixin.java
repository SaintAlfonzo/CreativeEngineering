// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.appleskin;

import com.SaintAlfonzo.creativedelight.compat.CanShankRow;
import java.util.function.ToIntFunction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** AppleSkin's food tooltip component tells the servings of its can ({@link CanShankRow}). AppleSkin 2.4.2 only. */
@Mixin(targets = "squeek.appleskin.client.TooltipOverlayHandler$FoodTooltip", remap = false)
public abstract class AppleSkinCanTooltipMixin implements CanShankRow {

	@Shadow
	private ItemStack itemStack;
	@Shadow
	private int hungerBars;
	@Shadow
	private String hungerBarsText;

	@Override
	public String creativedelight$servings() {
		return CanShankRow.servings(itemStack);
	}

	@Override
	public int creativedelight$shanksWidth(ToIntFunction<String> fontWidth) {
		return CanShankRow.width(hungerBars, hungerBarsText == null ? 0 : fontWidth.applyAsInt(hungerBarsText));
	}
}
