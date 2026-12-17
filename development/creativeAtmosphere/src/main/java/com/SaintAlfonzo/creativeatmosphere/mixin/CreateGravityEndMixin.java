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
 * Create: Gravity sets no gravity in the End, {@link EndGravity} does (ruling CA-31): without a biome entry its handler
 * adds no modifier (and takes off one it added elsewhere) and does not shrink the fall distance by 7.5% a tick. Its
 * oxygen rule reads the entry on its own and stays.
 */
@Mixin(value = ForgeEvents.class, remap = false)
public abstract class CreateGravityEndMixin {

	@ModifyVariable(method = "handleGravity", at = @At("HEAD"), argsOnly = true, remap = false)
	private static ServerConfig.BiomeConfig creativeatmosphere$endGravity(ServerConfig.BiomeConfig config, LivingEntity entity) {
		return EndGravity.inEnd(entity.level) ? null : config;
	}
}
