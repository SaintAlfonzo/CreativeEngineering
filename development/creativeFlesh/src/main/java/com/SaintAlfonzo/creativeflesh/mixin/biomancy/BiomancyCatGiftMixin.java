// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.SaintAlfonzo.creativeflesh.biomancy.BiomancyMerges;
import com.github.elenterius.biomancy.loot.CatMorningGiftLootModifier;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A cat's morning gift stays upstream (R26) but gives a Flesh Slice where it gave Flesh Bits (R21). */
@Mixin(value = CatMorningGiftLootModifier.class, remap = false)
public abstract class BiomancyCatGiftMixin {

	@Redirect(method = "doApply", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lcom/github/elenterius/biomancy/init/ModItems;FLESH_BITS:Lnet/minecraftforge/registries/RegistryObject;"))
	private RegistryObject<?> creativeflesh$fleshSlice() {
		return BiomancyMerges.FLESH_SLICE_ITEM;
	}
}
