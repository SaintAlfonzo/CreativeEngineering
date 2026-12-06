// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.block;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Minecraft 26.4's ice crystal (row {@code temperature #31}): a crystal cluster 7 high and 10 wide on any sturdy face,
 * waterloggable, light 4. On packed ice it chimes now and then (1 in 250 animate ticks).
 */
public class IceCrystalBlock extends AmethystClusterBlock {
	public IceCrystalBlock(Properties properties) {
		super(7, 3, properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(250) == 0 && level.getBlockState(pos.below()).is(FBTags.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS)) {
			level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), FBRegistry.ICE_CRYSTAL_AMBIENT.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
		}
	}

	/** No amethyst chime when hit (26.4's crystal is not an amethyst block). */
	@Override
	public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
	}
}
