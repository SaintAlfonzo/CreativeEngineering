// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFunctions;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T2 perf hook (perf.md 3.8): command blocks and command block minecarts by position (BaseCommandBlock.performCommand, m_45414_). */
@Mixin(value = BaseCommandBlock.class, remap = false)
public abstract class CommandBlockPerfMixin {
	@Inject(method = "m_45414_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfCommandBlockStart(Level level, CallbackInfoReturnable<Boolean> cir) {
		if (!level.isClientSide) PerfFunctions.commandBlockStart((BaseCommandBlock) (Object) this);
	}

	@Inject(method = "m_45414_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfCommandBlockEnd(Level level, CallbackInfoReturnable<Boolean> cir) {
		if (!level.isClientSide) PerfFunctions.commandBlockEnd((BaseCommandBlock) (Object) this);
	}
}
