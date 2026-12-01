// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.init.FleshThatHatesModGameRules;
import net.mcreator.fleshthathates.procedures.SCP6105OnEntityTickUpdateProcedure;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Snatcher keeps its pull but no longer turns the block under it into flesh (S4): its tick reads
 * {@code enableFleshGrow} only for that conversion, so the rule reads false here.
 */
@Mixin(value = SCP6105OnEntityTickUpdateProcedure.class, remap = false)
public abstract class FthSnatcherTickMixin {

	@Redirect(method = "execute", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/GameRules;m_46207_(Lnet/minecraft/world/level/GameRules$Key;)Z"))
	private static boolean creativeflesh$noConversion(GameRules rules, GameRules.Key<GameRules.BooleanValue> key) {
		if (key == FleshThatHatesModGameRules.ENABLE_FLESH_GROW) return false;
		return rules.getBoolean(key);
	}
}
