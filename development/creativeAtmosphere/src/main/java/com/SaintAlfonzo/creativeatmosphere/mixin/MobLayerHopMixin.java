// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowLayers;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mobs walking sunk in snow layers do not hop (row {@code tooling/scratch-1115-follow-ups #23}): {@code MoveControl#tick}
 * ({@code m_8126_}) jumps while the block at the mob's feet has a collision shape higher than its feet. It asks for that
 * shape without the mob, so a snow layer answers with vanilla's height although the mob stands lower in the pile, and
 * every walking mob hopped without end. A layer the mob walks through counts as empty there
 * ({@link SnowLayers#hopShape}). Vanilla-class target, SRG names, {@code remap = false}.
 */
@Mixin(value = MoveControl.class, remap = false)
public abstract class MobLayerHopMixin {

	@Shadow
	@Final
	protected Mob f_24974_;

	@ModifyVariable(method = "m_8126_", at = @At("STORE"), ordinal = 0)
	private VoxelShape creativeatmosphere$noLayerHop(VoxelShape shape) {
		try {
			return SnowLayers.hopShape(this.f_24974_, shape);
		} catch (Throwable t) {
			HookFaults.once("MobLayerHopMixin", t);
			return shape;
		}
	}
}
