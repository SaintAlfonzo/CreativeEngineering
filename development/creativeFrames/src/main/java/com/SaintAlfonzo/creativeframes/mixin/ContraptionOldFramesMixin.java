// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.convert.Conversion;
import com.SaintAlfonzo.creativeframes.convert.GameEnv;
import com.SaintAlfonzo.creativeframes.convert.NbtBlocks;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Old framed blocks on a saved contraption convert as it is read; what stays converts once it is a placed block again. */
@Mixin(value = Contraption.class, remap = false)
public class ContraptionOldFramesMixin {

	@ModifyVariable(method = "readNBT", at = @At("HEAD"), argsOnly = true)
	private CompoundTag creativeframes$convert(CompoundTag tag) {
		if (!Conversion.on() || !NbtBlocks.hasOld(tag.getCompound("Blocks").getList("Palette", 10), Conversion.oldIds())) return tag;
		CompoundTag copy = tag.copy();
		NbtBlocks.contraption(copy, Conversion.oldIds(), GameEnv.INSTANCE, Conversion::count);
		return copy;
	}
}
