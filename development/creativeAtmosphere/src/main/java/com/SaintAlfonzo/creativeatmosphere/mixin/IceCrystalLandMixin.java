// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.surface.IceLandings;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Landing on an ice crystal (row temperature #138; {@link IceLandings#crystal}). Neither it nor its parents override
 * {@code Block#fallOn}, so this is a new method carrying its SRG name ({@code m_142072_}).
 */
@Pseudo
@Mixin(targets = "com.SaintAlfonzo.frostbittenbackport.block.IceCrystalBlock", remap = false)
public abstract class IceCrystalLandMixin {

	public void m_142072_(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
		IceLandings.crystal(level, state, pos, entity, distance);
	}
}
