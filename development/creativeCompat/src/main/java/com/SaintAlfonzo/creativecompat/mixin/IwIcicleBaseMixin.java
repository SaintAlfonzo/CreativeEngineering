// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativecompat.compat.ThickIcicleBase;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The thick icicle's attached base (CS-88, row {@code temperature #87}; {@link ThickIcicleBase}): Immersive
 * Weathering's IcicleBlock registers its default state unattached (constructor RETURN) and refreshes the column's base
 * when a segment is placed or removed. Neither it nor PointedDripstoneBlock overrides onPlace or onRemove, so they are
 * new methods carrying the SRG names of BlockBehaviour.onPlace ({@code m_6807_}) and onRemove ({@code m_6810_}),
 * which override them at runtime (no refmap); onRemove repeats BlockBehaviour's body (the block entity).
 */
@Mixin(targets = ThickIcicleBase.IW_ICICLE_CLASS, remap = false)
public abstract class IwIcicleBaseMixin {

	@Inject(method = "<init>", at = @At("RETURN"), remap = false)
	private void creativecompat$unattachedDefault(CallbackInfo ci) {
		ThickIcicleBase.unattachedDefault((Block) (Object) this);
	}

	public void m_6807_(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
		try {
			ThickIcicleBase.onPlace(state, level, pos, old);
		} catch (Throwable t) {
			HookFaults.once("IwIcicleBaseMixin#onPlace", t);
		}
	}

	public void m_6810_(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
		if (state.hasBlockEntity() && !state.is(now.getBlock())) level.removeBlockEntity(pos);
		try {
			ThickIcicleBase.onRemove(state, level, pos, now);
		} catch (Throwable t) {
			HookFaults.once("IwIcicleBaseMixin#onRemove", t);
		}
	}
}
