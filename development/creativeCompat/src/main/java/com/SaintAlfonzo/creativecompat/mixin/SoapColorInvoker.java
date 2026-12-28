// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Supplementaries' soap, the part that takes a block's dye off (its blacklist and our undyed looks included). */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.misc.SoapWashableHelper", remap = false)
public interface SoapColorInvoker {

	@Invoker(value = "tryChangingColor", remap = false)
	static boolean creativecompat$changeColor(Level level, BlockPos pos, BlockState state) {
		throw new AssertionError();
	}
}
