package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The dragon bow doubles a plain arrow ({@link DragonSpecials}) in place of Dragon Loot's x 1.25 + 1. */
@Pseudo
@Mixin(targets = "net.dragonloot.item.DragonBowItem", remap = false)
public abstract class DragonBowMixin {

	@Inject(method = "customArrow", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$arrow(AbstractArrow arrow, CallbackInfoReturnable<AbstractArrow> cir) {
		DragonSpecials.scaleBowArrow(arrow);
		cir.setReturnValue(arrow);
	}
}
