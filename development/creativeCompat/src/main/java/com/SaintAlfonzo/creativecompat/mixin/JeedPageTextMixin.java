// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.SaintAlfonzo.creativecompat.compat.jei.EffectPages;

import net.minecraft.world.effect.MobEffect;

/**
 * How much text JEED puts on one effect page before it starts another ({@code EffectInfoRecipe#create}): the height of
 * {@link EffectPages}, less one row of slots when the effect's providers are collapsed.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.jeed.plugin.jei.display.EffectInfoRecipe", remap = false)
public abstract class JeedPageTextMixin {

	@ModifyConstant(method = "create(Lnet/minecraft/world/effect/MobEffect;)Ljava/util/List;",
			constant = @Constant(intValue = 90), require = 1, remap = false)
	private static int creativeengineering$textHeight(int height) {
		return EffectPages.textHeight();
	}

	@ModifyVariable(method = "create(Lnet/minecraft/world/effect/MobEffect;)Ljava/util/List;",
			at = @At(value = "STORE", ordinal = 0), ordinal = 0, require = 1, remap = false)
	private static int creativeengineering$oneRow(int listHeight, MobEffect effect) {
		return listHeight > EffectPages.ONE_ROW && EffectPages.collapsed(effect) ? EffectPages.ONE_ROW : listHeight;
	}
}
