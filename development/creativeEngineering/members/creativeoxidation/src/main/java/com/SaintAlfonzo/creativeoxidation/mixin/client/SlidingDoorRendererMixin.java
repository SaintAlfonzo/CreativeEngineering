// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.mixin.client;

import com.SaintAlfonzo.creativeoxidation.client.OxidizedPartialModels;
import com.jozufozu.flywheel.core.PartialModel;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import com.simibubi.create.foundation.render.CachedBufferer;
import com.simibubi.create.foundation.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * An open or moving Create copper door is drawn by its block entity from the fold_left and fold_right partials; they
 * take the door's stage (TODO mod-integration #152: open aged doors showed plain panels).
 */
@Mixin(value = SlidingDoorRenderer.class, remap = false)
abstract class SlidingDoorRendererMixin {
	@Redirect(method = "renderSafe(Lcom/simibubi/create/content/decoration/slidingDoor/SlidingDoorBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
			remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lcom/simibubi/create/foundation/render/CachedBufferer;partial(Lcom/jozufozu/flywheel/core/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lcom/simibubi/create/foundation/render/SuperByteBuffer;"))
	private SuperByteBuffer creativeoxidation$stagedPanel(PartialModel partial, BlockState state) {
		return CachedBufferer.partial(OxidizedPartialModels.forOriginal(partial, state), state);
	}
}
