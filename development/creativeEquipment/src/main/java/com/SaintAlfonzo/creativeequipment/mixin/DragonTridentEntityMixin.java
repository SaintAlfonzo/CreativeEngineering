package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Damage of a thrown dragon trident; Dragon Loot hardcodes the vanilla 8. */
@Pseudo
@Mixin(targets = "net.dragonloot.entity.DragonTridentEntity", remap = false)
public abstract class DragonTridentEntityMixin {

	@ModifyConstant(method = "m_5790_", constant = @Constant(floatValue = 8.0F))
	private float creativeequipment$thrown(float vanilla) {
		return DragonSpecials.tridentThrown();
	}
}
