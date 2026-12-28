// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.fizzware.dramaticdoors.forge.forge.addons.framedblocks.TallForgeFramedDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xfacthd.framedblocks.api.block.IFramedBlock;

/** A block in the other hand fills all three parts of a tall framed door, not only the lower two (plan CF38). m_6402_ = setPlacedBy. */
@Mixin(value = TallForgeFramedDoorBlock.class, remap = false)
public abstract class TallDoorFillMixin {

	@Inject(method = "m_6402_", at = @At("TAIL"))
	private void creativeframes$top(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack, CallbackInfo ci) {
		((IFramedBlock) this).tryApplyCamoImmediately(level, pos.above(2), placer, stack);
	}
}
