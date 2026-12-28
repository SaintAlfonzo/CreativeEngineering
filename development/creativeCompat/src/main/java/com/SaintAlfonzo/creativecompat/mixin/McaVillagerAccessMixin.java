// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerAccess;
import com.SaintAlfonzo.creativecompat.villagers.VillagerInventoryMenus;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.interaction.EntityCommandHandler;
import forge.net.mca.entity.interaction.VillagerCommandHandler;
import java.util.OptionalInt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Inventory, armor, job and bed commands run only for players the villager trusts ({@link VillagerAccess}); the Inventory
 * button opens our screen with clothing and armor slots ({@link VillagerInventoryMenus}) in place of a plain chest.
 */
@Mixin(value = VillagerCommandHandler.class, remap = false)
public abstract class McaVillagerAccessMixin extends EntityCommandHandler<VillagerEntityMCA> {

	private McaVillagerAccessMixin(VillagerEntityMCA entity) {
		super(entity);
	}

	@Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
	private void ce$access(ServerPlayer player, String command, CallbackInfoReturnable<Boolean> cir) {
		if (!VillagerAccess.mayRun(this.entity, player, command)) cir.setReturnValue(false);
	}

	@Redirect(method = "handle", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerPlayer;m_5893_(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"),
			require = 1)
	private OptionalInt ce$ownScreen(ServerPlayer player, MenuProvider provider) {
		if (provider != this.entity) return player.openMenu(provider);
		VillagerInventoryMenus.open(player, this.entity);
		return OptionalInt.empty();
	}
}
