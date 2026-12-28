// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.fruitsdelight;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.SaintAlfonzo.creativecommon.effect.EffectRules;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

/**
 * A food with jam or jelly on it builds its effects per stack from the jelly's fruit, past the item's own food
 * properties. An effect the pack removed ({@code [effects] removed}: Suspicious Smell of the durian, Brightening of the
 * blueberry) is left out there too, so the tooltip does not name an effect that is never applied ({@code effects #27}).
 */
@Pseudo
@Mixin(targets = "dev.xkmc.fruitsdelight.content.item.FDFoodItem", remap = false)
public abstract class FruitsDelightRemovedEffectsMixin {

	@Redirect(method = "getFoodProperties", require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/food/FoodProperties$Builder;effect(Ljava/util/function/Supplier;F)Lnet/minecraft/world/food/FoodProperties$Builder;"))
	private FoodProperties.Builder creativedelight$skipRemoved(FoodProperties.Builder builder, Supplier<MobEffectInstance> effect,
			float chance) {
		MobEffectInstance instance = effect.get();
		return instance != null && EffectRules.isRemoved(instance.getEffect()) ? builder : builder.effect(effect, chance);
	}
}
