// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T5 perf hook (perf.md 3.9): one event per saved-data file read (DimensionDataStorage.readTagFromDisk, m_78158_),
 * with the data fixer time inside it (DataFixCallerPerfMixin). This is where Steam 'n' Rails' fixer ran on every
 * Immersive Petroleum reservoir file (plan_load_tick_perf.md 2).
 */
@Mixin(value = DimensionDataStorage.class, remap = false)
public abstract class SavedDataReadPerfMixin {
	@Inject(method = "m_78158_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfSavedStart(String name, int version, CallbackInfoReturnable<CompoundTag> cir) {
		PerfLoad.savedStart(name);
	}

	@Inject(method = "m_78158_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfSavedEnd(String name, int version, CallbackInfoReturnable<CompoundTag> cir) {
		PerfLoad.savedEnd(name);
	}
}
