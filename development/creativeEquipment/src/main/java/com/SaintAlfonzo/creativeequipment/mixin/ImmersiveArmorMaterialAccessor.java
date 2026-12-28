// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import immersive_armors.armorEffects.ArmorEffect;
import immersive_armors.item.ExtendedArmorMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * The live effect list of an Immersive Armors material ({@code getEffects()} hands back an empty list while the
 * player's Immersive Armors config turns effects off). robes/RobeArmors swaps the robe and Divine effects in it
 * (temperature #92).
 */
@Mixin(value = ExtendedArmorMaterial.class, remap = false)
public interface ImmersiveArmorMaterialAccessor {

	@Accessor("effects")
	List<ArmorEffect> creativeequipment$effects();
}
