// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.SiegeFuse;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blocky Siege weapons lit by hand fire in generated structures too ({@link SiegeFuse}). */
@Pseudo
@Mixin(targets = {
		"net.mcreator.blockysiege.procedures.CannonBlockOnRightClickedProcedure",
		"net.mcreator.blockysiege.procedures.MortarOnBlockRightClickedProcedure",
		"net.mcreator.blockysiege.procedures.GiantCannonOnBlockRightClickedProcedure"
}, remap = false)
public abstract class SiegeUseFuseMixin {

	@Inject(method = "execute", at = @At("RETURN"), require = 1)
	private static void creativecompat$keepFuse(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
		SiegeFuse.lit(world, x, y, z);
	}
}
