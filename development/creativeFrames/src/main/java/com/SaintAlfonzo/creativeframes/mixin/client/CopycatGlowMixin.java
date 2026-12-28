// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A copycat block that starts to glow lights up for every player who sees it, not only after the chunk is loaded again. */
@Mixin(value = SyncedBlockEntity.class, remap = false)
public abstract class CopycatGlowMixin {

	@Inject(method = "onDataPacket", at = @At("RETURN"))
	private void creativeframes$light(CallbackInfo ci) {
		if (!(this instanceof ICopycatBlockEntity)) return;
		BlockEntity be = (BlockEntity) (Object) this;
		if (be.getLevel() != null) be.getLevel().getChunkSource().getLightEngine().checkBlock(be.getBlockPos());
	}
}
