// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.convert.Conversion;
import com.SaintAlfonzo.creativeframes.convert.GameEnv;
import com.SaintAlfonzo.creativeframes.convert.NbtBlocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Old framed blocks in structures and schematics convert as they are read (load, m_74638_); the file stays as it is. */
@Mixin(value = StructureTemplate.class, remap = false)
public class TemplateOldFramesMixin {

	@ModifyVariable(method = "m_74638_", at = @At("HEAD"), argsOnly = true)
	private CompoundTag creativeframes$convert(CompoundTag tag) {
		if (!Conversion.on() || !NbtBlocks.hasOld(tag.getList("palette", 10), Conversion.oldIds())) return tag;
		CompoundTag copy = tag.copy();   // the caller may keep the tag
		NbtBlocks.template(copy, Conversion.oldIds(), GameEnv.INSTANCE, Conversion::count);
		return copy;
	}
}
