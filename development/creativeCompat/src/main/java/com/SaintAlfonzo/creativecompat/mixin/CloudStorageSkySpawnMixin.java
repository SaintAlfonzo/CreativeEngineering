// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cloud Storage's sky mobs spawn only in land that is loaded (performance-and-server #40, owner ruling R13). The spawner
 * read the height and the block of a random place 24 to 48 blocks from the player, and the server waited for that chunk
 * (one tick of 6.0 s). A place in an unfinished chunk now counts as blocked, so the next of its ten tries runs.
 */
@Pseudo
@Mixin(targets = "com.github.alexthe668.cloudstorage.world.SkyMobSpawner", remap = false)
public abstract class CloudStorageSkySpawnMixin {

	/** Blocks around the place that the spawn itself reads. */
	private static final int CREATIVECOMPAT$MARGIN = 4;

	@Redirect(method = "generateFarAwayPos", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/server/level/ServerLevel;m_6924_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
	private int creativecompat$heightOfLoaded(ServerLevel level, Heightmap.Types type, int x, int z) {
		return ReadyChunks.around(level, x, z, 0) ? level.getHeight(type, x, z) : level.getMinBuildHeight();
	}

	@Redirect(method = "generateFarAwayPos", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/server/level/ServerLevel;m_46859_(Lnet/minecraft/core/BlockPos;)Z"))
	private boolean creativecompat$emptyAndLoaded(ServerLevel level, BlockPos pos) {
		return ReadyChunks.around(level, pos.getX(), pos.getZ(), CREATIVECOMPAT$MARGIN) && level.isEmptyBlock(pos);
	}
}
