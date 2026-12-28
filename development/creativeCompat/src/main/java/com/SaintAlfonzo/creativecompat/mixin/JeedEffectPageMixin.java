// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.SaintAlfonzo.creativecompat.compat.jei.EffectPages;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

/** Lets the page mixins read the effect and the providers of a JEED page ({@link EffectPages.Page}). */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.jeed.common.EffectInfo", remap = false)
public abstract class JeedEffectPageMixin implements EffectPages.Page {

	@Shadow(remap = false) @Final
	protected MobEffectInstance effect;

	@Shadow(remap = false)
	public abstract List<ItemStack> getInputItems();

	@Override
	public MobEffectInstance creativeengineering$effect() {
		return effect;
	}

	@Override
	public List<ItemStack> creativeengineering$providers() {
		return getInputItems();
	}
}
