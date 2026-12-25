// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecommon.swap.SwapLists;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Jars and goblets save their soft fluid as an id string ({@code FluidHolder.Fluid}, placed or as an item) and read it
 * back through {@code SoftFluidRegistry.get}, which answers "empty" for an unknown id: a renamed soft fluid empties every
 * jar of it. Soft fluids are a datapack registry that is never saved, so Forge fires no missing mapping and keeps no
 * alias for them. An id no soft fluid has is looked up in the swap lists here; the tank saves the new id from then on.
 */
@Mixin(value = SoftFluidRegistry.class, remap = false)
public abstract class SoftFluidRenameMixin {

	@ModifyVariable(method = {"get(Lnet/minecraft/resources/ResourceLocation;)Lnet/mehvahdjukaar/moonlight/api/fluids/SoftFluid;",
			"getOptional(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;"}, at = @At("HEAD"), argsOnly = true)
	private static ResourceLocation creativecompat$renamedSoftFluid(ResourceLocation id) {
		ResourceLocation to = SwapLists.get().target(id);
		if (to == null) return id;
		Registry<SoftFluid> fluids = SoftFluidRegistry.getDataPackRegistry();
		return !fluids.containsKey(id) && fluids.containsKey(to) ? to : id;
	}
}
