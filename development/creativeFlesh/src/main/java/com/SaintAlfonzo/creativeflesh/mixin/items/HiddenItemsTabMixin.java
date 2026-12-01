// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.items;

import com.SaintAlfonzo.creativeflesh.items.HiddenItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hidden items ({@link HiddenItems}) have no creative tab: {@code Item.getItemCategory()} ({@code m_41471_}) answers
 * null, which {@code allowedIn}, Forge's {@code getCreativeTabs()} and so {@code fillItemCategory} read (the same hook as
 * Creative Common's ItemOrphanTabMixin, the other way round).
 */
@Mixin(value = Item.class, remap = false)
public abstract class HiddenItemsTabMixin {

	@Inject(method = "m_41471_", at = @At("RETURN"), cancellable = true)
	private void creativeflesh$hidden(CallbackInfoReturnable<CreativeModeTab> cir) {
		if (cir.getReturnValue() != null && HiddenItems.hidden((Item) (Object) this)) cir.setReturnValue(null);
	}
}
