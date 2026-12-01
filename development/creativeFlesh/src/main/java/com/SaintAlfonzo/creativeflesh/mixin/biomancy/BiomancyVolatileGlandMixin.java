// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.SaintAlfonzo.creativeflesh.biomancy.BiomancyMerges;
import com.github.elenterius.biomancy.item.VolatileGlandItem;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The 1 to 6 bits a Volatile Gland scatters when it kills its eater are Flesh Slices (R21, section 6.1). */
@Mixin(value = VolatileGlandItem.class, remap = false)
public abstract class BiomancyVolatileGlandMixin {

	@Redirect(method = "spawnFleshBits", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lcom/github/elenterius/biomancy/init/ModItems;FLESH_BITS:Lnet/minecraftforge/registries/RegistryObject;"))
	private RegistryObject<?> creativeflesh$fleshSlice() {
		return BiomancyMerges.FLESH_SLICE_ITEM;
	}
}
