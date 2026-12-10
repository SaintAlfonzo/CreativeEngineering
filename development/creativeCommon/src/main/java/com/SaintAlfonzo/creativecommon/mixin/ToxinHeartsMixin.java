// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.Toxin;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Toxin's hearts (TODO ocean-foods #1): HEAD of {@code Gui.HeartType#forPlayer(Player)} ({@code m_168732_}) answers
 * vanilla's poisoned type while the player has Toxin, so its Wither-like damage shows poison-green hearts. The enum is
 * package-private, so its POISONED constant is found by name once. Client only.
 */
@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType", remap = false)
public abstract class ToxinHeartsMixin {

	@Unique
	private static Object creativecommon$poisoned;

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(method = "m_168732_", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecommon$toxinHearts(Player player, CallbackInfoReturnable cir) {
		if (!Toxin.EFFECT.isPresent() || !player.hasEffect(Toxin.EFFECT.get())) return;
		Object poisoned = creativecommon$poisoned;
		if (poisoned == null) {
			try {
				Class<?> type = Class.forName("net.minecraft.client.gui.Gui$HeartType");
				for (Object c : type.getEnumConstants()) {
					String name = ((Enum<?>) c).name(); // vanilla spells it POISIONED
					if (name.equals("POISIONED") || name.equals("POISONED")) poisoned = c;
				}
			} catch (ClassNotFoundException e) {
				return;
			}
			if (poisoned == null) return;
			creativecommon$poisoned = poisoned;
		}
		cir.setReturnValue(poisoned);
	}
}
