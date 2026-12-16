// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wardrobe drops its goat fur from code on every goat death (an MCreator LivingDeathEvent procedure), beside any loot
 * table, so a goat killed in a hopper or by a mob still gave it. Goats drop only Cold Sweat's goat fur, 1 to 3 a kill,
 * from their loot table (plan_cold_sweat.md CS-47, row temperature #40; kubejs creativeatmosphere/coldsweat_loot.js), so
 * the procedure does nothing. Applied only with Wardrobe (AtmosphereMixinPlugin).
 */
@Pseudo
@Mixin(targets = "net.mcreator.warbrode.procedures.GoatFurDropProcedure", remap = false)
public abstract class WardrobeGoatFurDropMixin {
	@Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
			at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$noFur(Event event, LevelAccessor level, double x, double y, double z, Entity entity,
			Entity source, CallbackInfo ci) {
		ci.cancel();
	}
}
