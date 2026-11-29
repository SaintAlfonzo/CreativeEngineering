// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import java.util.List;

import com.SaintAlfonzo.creativecommon.client.AllItemTooltips;

import dev.latvian.mods.kubejs.client.KubeJSClientEventHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs Creative Common's Java all-item tooltip handlers (client.AllItemTooltips) at the spot KubeJS 1902.6.2 runs its
 * {@code addAdvancedToAll} handlers: in {@code KubeJSClientEventHandler.itemTooltip}, after the tag-name lines and
 * just before the first {@code staticItemTooltips.getOrDefault} (the all-item list, then the per-item list). So the
 * lines keep the position the replaced scripts gave them (plan_load_tick_perf.md Phase 2, row P4).
 */
@Mixin(value = KubeJSClientEventHandler.class, remap = false)
public class KubeJSAllItemTooltipsMixin {
	@Inject(method = "itemTooltip", remap = false, require = 1,
			at = @At(value = "INVOKE", target = "Ljava/util/Map;getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
					ordinal = 0, remap = false))
	private void creativecommon$allItemTooltips(ItemStack stack, List<Component> lines, TooltipFlag flag, CallbackInfo ci) {
		AllItemTooltips.run(stack, flag.isAdvanced(), lines);
	}
}
