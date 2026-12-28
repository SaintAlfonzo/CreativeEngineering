package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import net.minecraft.world.item.HorseArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Protection of the dragon horse armor, a plain {@code HorseArmorItem} ({@code getProtection}, {@code m_41368_}). */
@Mixin(HorseArmorItem.class)
public abstract class DragonHorseArmorMixin {

	@Inject(method = "m_41368_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeequipment$dragon(CallbackInfoReturnable<Integer> cir) {
		if (DragonSpecials.is((HorseArmorItem) (Object) this, "dragon_horse_armor")) {
			cir.setReturnValue(DragonSpecials.horseArmor(cir.getReturnValueI()));
		}
	}
}
