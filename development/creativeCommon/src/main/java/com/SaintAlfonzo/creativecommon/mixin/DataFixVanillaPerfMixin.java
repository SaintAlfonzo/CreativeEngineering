// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T5 perf hook (perf.md 3.9): the vanilla DataFixerUpper part of NbtUtils.update (m_129218_), around its
 * DataFixer.update call; the caller-side time (DataFixCallerPerfMixin) minus this is the mods' fixer hooks. Also hands
 * PerfLoad the class whose merged mixins name those hooks.
 */
@Mixin(value = NbtUtils.class, remap = false)
public abstract class DataFixVanillaPerfMixin {
	private static final String DFU = "Lcom/mojang/datafixers/DataFixer;update(Lcom/mojang/datafixers/DSL$TypeReference;"
			+ "Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;";

	@Inject(method = "m_129218_", remap = false, require = 0, at = @At(value = "INVOKE", target = DFU, remap = false))
	private static void creativecommon$perfVanillaStart(CallbackInfoReturnable<CompoundTag> cir) {
		if (PerfLoad.fixerHost == null) PerfLoad.fixerHost = NbtUtils.class;
		PerfLoad.vanillaStart();
	}

	@Inject(method = "m_129218_", remap = false, require = 0,
			at = @At(value = "INVOKE", target = DFU, shift = At.Shift.AFTER, remap = false))
	private static void creativecommon$perfVanillaEnd(CallbackInfoReturnable<CompoundTag> cir) {
		PerfLoad.vanillaEnd();
	}
}
