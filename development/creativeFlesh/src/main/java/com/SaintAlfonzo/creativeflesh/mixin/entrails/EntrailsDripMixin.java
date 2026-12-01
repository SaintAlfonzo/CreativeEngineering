// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.entrails;

import architectspalette.content.blocks.entrails.DrippyBlock;
import biomesoplenty.init.ModParticles;
import net.minecraft.core.particles.SimpleParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Entrails drip BOP's blood (plan_flesh_that_hates.md 3.7, R11): Architects' Palette's {@code DrippyBlock.doParticleEffect}
 * (shared by the block, slab and vertical slab; the stairs call the block's) spawns vanilla dripping water
 * ({@code ParticleTypes.DRIPPING_WATER}, {@code f_123803_}); it reads BOP's {@code dripping_blood} instead.
 */
@Mixin(value = DrippyBlock.class, remap = false)
public abstract class EntrailsDripMixin {

	@Redirect(method = "doParticleEffect", require = 1, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lnet/minecraft/core/particles/ParticleTypes;f_123803_:Lnet/minecraft/core/particles/SimpleParticleType;"))
	private static SimpleParticleType creativeflesh$blood() {
		return ModParticles.DRIPPING_BLOOD.get();
	}
}
