// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin.visceralheap;

import com.SaintAlfonzo.creativeworldgen.visceralheap.HeapHiddenItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * R64: without Creative Flesh the BOP Heap items have no creative tab ({@link HeapHiddenItems}).
 * {@code Item.getItemCategory()} ({@code m_41471_}) answers null, which {@code allowedIn}, Forge's
 * {@code getCreativeTabs()} and so {@code fillItemCategory} read (Creative Flesh's HiddenItemsTabMixin, same hook).
 */
@Mixin(value = Item.class, remap = false)
public abstract class HeapItemsTabMixin {

	@Inject(method = "m_41471_", at = @At("RETURN"), cancellable = true)
	private void creativeworldgen$heapHidden(CallbackInfoReturnable<CreativeModeTab> cir) {
		if (cir.getReturnValue() != null && HeapHiddenItems.hidden((Item) (Object) this)) cir.setReturnValue(null);
	}
}
