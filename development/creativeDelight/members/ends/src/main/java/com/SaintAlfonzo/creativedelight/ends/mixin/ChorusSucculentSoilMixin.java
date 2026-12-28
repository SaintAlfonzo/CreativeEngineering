// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.ends.mixin;

import cn.foggyhillside.endsdelight.block.ChorusSucculentBlock;
import com.SaintAlfonzo.creativedelight.enders.block.EndSoil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Chorus Succulents stand on tilled end stone too, and bone meal works on them there (farming/crops #45). Upstream wants a
 * full top face ({@code mayPlaceOn}, SRG {@code m_6266_}) and an end stone below ({@code performBonemeal}, SRG
 * {@code m_214148_}).
 */
@Mixin(value = ChorusSucculentBlock.class, remap = false)
public abstract class ChorusSucculentSoilMixin {

	@Inject(method = "m_6266_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativedelight$tilledEndStone(BlockState below, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (EndSoil.isFast(below)) cir.setReturnValue(true);
	}

	@Inject(method = "m_214148_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativedelight$bonemealOnTilled(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, CallbackInfo ci) {
		if (!EndSoil.isFast(level.getBlockState(pos.below()))) return;
		level.setBlock(pos, state.setValue(ChorusSucculentBlock.Succulent, 3), 3);
		ci.cancel();
	}
}
