// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.entity.BigSCP6106Entity;
import net.mcreator.fleshthathates.entity.SmallSCP6106Entity;
import net.mcreator.fleshthathates.procedures.MobAngerProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Incubators do nothing when they pick a target (FTH plan 3.3): upstream they spawned a free pack (Bulwarks included),
 * read Call of the Hive and gave it to nearby mobs. Their spawning comes back paid from lifeforce (FTH plan section 5).
 * The other mobs' target reactions stay; their {@code /fill} block removal is dropped by FthNoFillMixin.
 */
@Mixin(value = MobAngerProcedure.class, remap = false)
public abstract class FthMobAngerMixin {

	@Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
			at = @At("HEAD"), cancellable = true, require = 1)
	private static void creativeflesh$noIncubatorPacks(Event event, LevelAccessor world, double x, double y, double z,
			Entity target, Entity source, CallbackInfo ci) {
		if (source instanceof SmallSCP6106Entity || source instanceof BigSCP6106Entity) ci.cancel();
	}
}
