// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerAccess;
import forge.net.mca.network.c2s.InteractionVillagerMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** A villager command from a player more than 8 blocks away is dropped; MCA ran it for any villager in the level. */
@Mixin(value = InteractionVillagerMessage.class, remap = false)
public abstract class McaInteractReachMixin {

	@Shadow
	@Final
	private UUID villagerUUID;

	@Inject(method = "receive", at = @At("HEAD"), cancellable = true, require = 1)
	private void ce$reach(ServerPlayer player, CallbackInfo ci) {
		Entity villager = player.getLevel().getEntity(this.villagerUUID);
		if (villager != null && !VillagerAccess.inReach(player, villager)) ci.cancel();
	}
}
