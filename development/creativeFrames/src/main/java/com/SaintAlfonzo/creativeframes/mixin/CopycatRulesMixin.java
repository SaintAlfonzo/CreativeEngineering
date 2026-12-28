// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.FrameRules;
import com.copycatsplus.copycats.content.copycat.button.CopycatWoodButtonBlock;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorBlock;
import com.copycatsplus.copycats.content.copycat.fence.CopycatFenceBlock;
import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.ladder.CopycatLadderBlock;
import com.copycatsplus.copycats.content.copycat.pane.CopycatPaneBlock;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatPressurePlateBlock;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatWeightedPressurePlate;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftBlock;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlock;
import com.copycatsplus.copycats.content.copycat.stairs.CopycatStairsBlock;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorBlock;
import com.copycatsplus.copycats.content.copycat.wall.CopycatWallBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlock;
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

/**
 * FramedBlocks' rules on the copycat blocks with one inner block ({@link FrameRules}). Copycats+ adds the four injected methods with
 * a mixin of the default priority, so this one must come later (1500).
 */
@Mixin(value = {CopycatWoodButtonBlock.class, CopycatDoorBlock.class, CopycatFenceBlock.class, CopycatFenceGateBlock.class, CopycatFluidPipeBlock.class, CopycatGlassFluidPipeBlock.class, CopycatLadderBlock.class, CopycatPaneBlock.class, CopycatPressurePlateBlock.class, CopycatWeightedPressurePlate.class, CopycatShaftBlock.class, CopycatSlidingDoorBlock.class, CopycatStairsBlock.class, CopycatTrapdoorBlock.class, CopycatWallBlock.class, CCCopycatBlock.class}, priority = 1500, remap = false)
public abstract class CopycatRulesMixin extends Block {

	private CopycatRulesMixin(Properties properties) {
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

	@Inject(method = "canHarvestBlock", at = @At("HEAD"), cancellable = true)
	private void creativeframes$alwaysDrop(BlockState state, BlockGetter level, BlockPos pos, Player player, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(true);
	}

	@Inject(method = "canEntityDestroy", at = @At("HEAD"), cancellable = true)
	private void creativeframes$withstand(BlockState state, BlockGetter level, BlockPos pos, Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (FrameRules.withstands(level, pos, entity)) cir.setReturnValue(false);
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
