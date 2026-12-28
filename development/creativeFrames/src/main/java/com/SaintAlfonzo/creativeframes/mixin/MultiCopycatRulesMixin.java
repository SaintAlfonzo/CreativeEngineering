// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.FrameRules;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same as {@link CopycatRulesMixin} for the copycat blocks with an inner block per part; Copycats+ adds only two of the methods there. */
@Mixin(value = {MultiStateCopycatBlock.class, CopycatCogWheelBlock.class}, priority = 1500, remap = false)
public abstract class MultiCopycatRulesMixin extends Block {

	private MultiCopycatRulesMixin(Properties properties) {
		super(properties);
	}

	@Inject(method = "getLightEmission", at = @At("HEAD"), cancellable = true)
	private void creativeframes$glow(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		if (FrameRules.glowing(level, pos)) cir.setReturnValue(15);
	}

	@Inject(method = "getExplosionResistance(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;)F", at = @At("RETURN"), cancellable = true)
	private void creativeframes$resist(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion, CallbackInfoReturnable<Float> cir) {
		cir.setReturnValue(FrameRules.resistance(level, pos, cir.getReturnValue()));
	}

	@Override
	public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
		return true;
	}

	@Override
	public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
		return super.canEntityDestroy(state, level, pos, entity) && !FrameRules.withstands(level, pos, entity)
				&& FrameRules.innerDestroyable(state, level, pos, entity);
	}

	@Override
	public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		return FrameRules.flammable(state, level, pos, face);
	}

	@Override
	public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		return FrameRules.flammability(state, level, pos, face);
	}

	@Override
	public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		return FrameRules.fireSpread(state, level, pos, face);
	}

	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction side, IPlantable plant) {
		return FrameRules.sustains(state, level, pos, side, plant);
	}
}
