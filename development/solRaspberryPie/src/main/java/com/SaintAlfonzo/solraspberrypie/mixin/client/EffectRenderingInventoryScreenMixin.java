// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.SaintAlfonzo.solraspberrypie.client.EffectFilter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collection;

/**
 * The inventory's effect list (9.5): diet effects hide while the widget is on (it shows them instead). Filters the
 * stored list and not the {@code getActiveEffects} call: Cold Sweat puts the unfiltered list back at the same store, so
 * this mixin applies after it (higher priority) and filters what Cold Sweat stored as well.
 */
@Mixin(value = EffectRenderingInventoryScreen.class, priority = 1500)
public abstract class EffectRenderingInventoryScreenMixin {
	@ModifyVariable(method = "renderEffects", at = @At("STORE"), ordinal = 0, require = 0) // a changed method only disables this filter (PR-RP-09)
	private Collection<MobEffectInstance> solrp$filterInventory(Collection<MobEffectInstance> effects) {
		return EffectFilter.inventory(effects, (Screen) (Object) this);
	}
}
