// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Frozen hearts at freezing body temperature (plan_cold_sweat.md 2.6: vanilla's frozen heart for every cold use):
 * HEAD of {@code Gui.HeartType#forPlayer(Player)} ({@code m_168732_}) answers FROZEN while the player has the freezing
 * level effect. The enum is package-private, so its FROZEN constant is found by name once. Client only. Burning
 * hearts wait for their art (row temperature #26).
 */
@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType", remap = false)
public abstract class FrozenHeartsMixin {

	@Unique
	private static Object creativeatmosphere$frozen;

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(method = "m_168732_", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$frozenHearts(Player player, CallbackInfoReturnable cir) {
		try {
			if (!EffectRules.has(TempEffects.activeLevel(player), EffectRules.Feature.FROZEN_HEARTS)) return;
			Object frozen = creativeatmosphere$frozen;
			if (frozen == null) {
				Class<?> type = Class.forName("net.minecraft.client.gui.Gui$HeartType");
				for (Object c : type.getEnumConstants()) {
					if (((Enum<?>) c).name().equals("FROZEN")) frozen = c;
				}
				if (frozen == null) return;
				creativeatmosphere$frozen = frozen;
			}
			cir.setReturnValue(frozen);
		} catch (Throwable t) {
			HookFaults.once("FrozenHeartsMixin", t);
		}
	}
}
