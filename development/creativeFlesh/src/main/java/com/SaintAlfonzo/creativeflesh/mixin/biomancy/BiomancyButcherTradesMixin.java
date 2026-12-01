// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.SaintAlfonzo.creativeflesh.biomancy.BiomancyMerges;
import com.github.elenterius.biomancy.init.ModVillagerTrades;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The butcher's Biomancy trades stay upstream (R26) but name the survivors: the Expert sale gives Flesh Slices (R21),
 * the Apprentice purchase takes Elastic Fibers (R23).
 */
@Mixin(value = ModVillagerTrades.class, remap = false)
public abstract class BiomancyButcherTradesMixin {

	@Redirect(method = "addButcherTrades", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lcom/github/elenterius/biomancy/init/ModItems;FLESH_BITS:Lnet/minecraftforge/registries/RegistryObject;"))
	private static RegistryObject<?> creativeflesh$fleshSlice() {
		return BiomancyMerges.FLESH_SLICE_ITEM;
	}

	@Redirect(method = "addButcherTrades", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lcom/github/elenterius/biomancy/init/ModItems;MOB_SINEW:Lnet/minecraftforge/registries/RegistryObject;"))
	private static RegistryObject<?> creativeflesh$elasticFibers() {
		return BiomancyMerges.ELASTIC_FIBERS_ITEM;
	}
}
