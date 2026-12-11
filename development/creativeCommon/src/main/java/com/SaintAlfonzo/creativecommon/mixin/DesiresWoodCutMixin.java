// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.mojang.logging.LogUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwu.lopyluna.create_dd.registry.helper.woodtype.WoodEntry;
import uwu.lopyluna.create_dd.registry.helper.woodtype.WoodTypes;

/**
 * Create: Dreams &amp; Desires 1.2c builds each of its woods in {@code WoodEntry.create} (Registrate) and has no switch for
 * it. For a wood listed in {@link BlockCuts} (perf.md 11.4, TODO {@code performance-and-server #44}) the call is answered
 * with the mod's own {@code WoodTypes.NA} entry: every block, item and wood type of that wood stays null and nothing is
 * registered. The readers of those fields are guarded by {@link DesiresWoodTypeCutMixin}.
 */
@Mixin(value = WoodEntry.class, remap = false)
public abstract class DesiresWoodCutMixin {

	@Inject(method = "create", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecommon$cutWood(String name, WoodTypes type, boolean flammable, boolean hasSlidingDoor, boolean folds,
			boolean orientable, boolean hasBoat, boolean hasSign, boolean hasTree, CallbackInfoReturnable<WoodEntry> cir) {
		if (type == WoodTypes.NA || !BlockCuts.isDesiresWoodCut(name)) return;
		LogUtils.getLogger().info("[block cuts] Create: Dreams & Desires {} wood left out (no blocks or items registered)", name);
		// NA builds nothing and returns an entry whose fields are all null
		cir.setReturnValue(WoodEntry.create(name, WoodTypes.NA, flammable, false, false, false, false, false, false));
	}
}
