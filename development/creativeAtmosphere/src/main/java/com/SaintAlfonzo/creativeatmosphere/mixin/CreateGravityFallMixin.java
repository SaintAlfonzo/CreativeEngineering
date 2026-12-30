// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.gravity.EndGravity;
import de.cadentem.create_gravity.config.ServerConfig;
import de.cadentem.create_gravity.events.ForgeEvents;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * No Create: Gravity falling effect anywhere (ruling CA-35, row misc-gameplay #18; CA-31 had it off in the End only):
 * its gravity handler always gets no biome entry, so it adds no gravity modifier (and takes off one it added before)
 * and never shrinks the fall distance by 7.5% a tick, whatever its biome_configs list. The pack's own End gravity and
 * falls ({@link EndGravity}) are the only fall rule. Its oxygen rule reads the entry on its own ({@link CreateGravityOxygenMixin}).
 */
@Mixin(value = ForgeEvents.class, remap = false)
public abstract class CreateGravityFallMixin {

	@ModifyVariable(method = "handleGravity", at = @At("HEAD"), argsOnly = true, remap = false)
	private static ServerConfig.BiomeConfig creativeatmosphere$noFallEffects(ServerConfig.BiomeConfig config, LivingEntity entity) {
		return null;
	}
}
