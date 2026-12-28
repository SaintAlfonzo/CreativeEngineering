// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatHomes;
import java.util.Locale;
import net.cozy.cozysimprovedcats.entity.state.CatHomeService;
import net.cozy.cozysimprovedcats.item.custom.TrainingStringItem;
import net.cozy.cozysimprovedcats.util.MessageUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Training String picks a Domestication Innovation pet bed as it did a Cat Bed ({@code m_6225_} is useOn). */
@Mixin(value = TrainingStringItem.class, remap = false)
public abstract class CozyTrainingStringBedMixin {

	@Inject(method = "m_6225_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$petBed(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if (!CatHomes.isPetBed(context.getLevel(), context.getClickedPos())) return;
		if (!(context.getLevel() instanceof ServerLevel level) || context.getPlayer() == null) {
			cir.setReturnValue(InteractionResult.SUCCESS);
			return;
		}
		CatHomes.claim(level, context.getClickedPos(), context.getPlayer());
		CatHomeService.Result result = CatHomeService.select(context.getPlayer(), level, context.getClickedPos());
		MessageUtil.send(context.getPlayer(), Component.translatable("home.cozys-improved-cats."
				+ (result == CatHomeService.Result.TOO_FAR ? "bed_too_far" : result.name().toLowerCase(Locale.ROOT))), true);
		cir.setReturnValue(result == CatHomeService.Result.SELECTED ? InteractionResult.CONSUME : InteractionResult.FAIL);
	}
}
