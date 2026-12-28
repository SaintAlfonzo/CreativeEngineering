// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.death.KeepScope;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** keepInventory reads as on inside a {@link KeepScope}: vanilla and every mod in the pack ask {@code getBoolean} for it. */
@Mixin(value = GameRules.class, remap = false)
public abstract class GameRulesKeepScopeMixin {

	@Inject(method = "m_46207_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativecompat$keep(GameRules.Key<GameRules.BooleanValue> key, CallbackInfoReturnable<Boolean> cir) {
		if (key == GameRules.RULE_KEEPINVENTORY && KeepScope.keeping()) cir.setReturnValue(true);
	}
}
