// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Mined thin ice keeps {@link IwThinIceBreakMixin}'s air (CS-153, row {@code biomes #26}, FBB-41). Mining runs two
 * steps: Forge's onDestroyedByPlayer sets the block's reported fluid (a water source) over the thin ice, which
 * IwThinIceBreakMixin turns to air unless 2 open water sources are beside it; then IceBlock.playerDestroy
 * ({@code m_6240_}, which Immersive Weathering's ThinIceBlock inherits) places water again over a solid block or a
 * liquid below. That second placement sees air, not thin ice, so it left a water source on a pillar or in the middle of
 * an iced pond. For thin ice the second placement runs only while the thin ice is still there (playerDestroy called
 * without the Forge removal), where IwThinIceBreakMixin decides; plain ice is untouched.
 */
@Mixin(value = IceBlock.class, remap = false)
public abstract class IwThinIceDestroyMixin {

	@Unique private static final ResourceLocation creativecompat$THIN_ICE = new ResourceLocation("immersive_weathering", "thin_ice");
	@Unique private static Block creativecompat$thinIceBlock;

	@Redirect(method = "m_6240_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/Level;m_46597_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean creativecompat$thinIceWater(Level level, BlockPos pos, BlockState water) {
		Block thin = creativecompat$thinIceBlock;
		if (thin == null) {
			thin = ForgeRegistries.BLOCKS.getValue(creativecompat$THIN_ICE);
			if (thin == null) thin = Blocks.AIR; // not registered: never matches
			creativecompat$thinIceBlock = thin;
		}
		if (thin != Blocks.AIR && (Object) this == thin && !level.getBlockState(pos).is(thin)) return false;
		return level.setBlockAndUpdate(pos, water);
	}
}
