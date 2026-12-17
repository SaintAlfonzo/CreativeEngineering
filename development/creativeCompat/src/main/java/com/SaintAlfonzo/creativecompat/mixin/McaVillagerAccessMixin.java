// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerAccess;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.interaction.EntityCommandHandler;
import forge.net.mca.entity.interaction.VillagerCommandHandler;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Inventory, armor, job and bed commands run only for players the villager trusts ({@link VillagerAccess}). */
@Mixin(value = VillagerCommandHandler.class, remap = false)
public abstract class McaVillagerAccessMixin extends EntityCommandHandler<VillagerEntityMCA> {

	private McaVillagerAccessMixin(VillagerEntityMCA entity) {
		super(entity);
	}

	@Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
	private void ce$access(ServerPlayer player, String command, CallbackInfoReturnable<Boolean> cir) {
		if (!VillagerAccess.mayRun(this.entity, player, command)) cir.setReturnValue(false);
	}
}
