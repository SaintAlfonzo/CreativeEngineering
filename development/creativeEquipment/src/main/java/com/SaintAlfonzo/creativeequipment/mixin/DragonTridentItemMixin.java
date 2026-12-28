package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Melee damage of the dragon trident: replaces the bonus Dragon Loot adds to the vanilla trident's modifier. */
@Pseudo
@Mixin(targets = "net.dragonloot.item.DragonTridentItem", remap = false)
public abstract class DragonTridentItemMixin {

	@ModifyVariable(method = "m_7167_", at = @At("STORE"), ordinal = 0)
	private double creativeequipment$melee(double bonus) {
		return DragonSpecials.tridentMeleeBonus();
	}
}
