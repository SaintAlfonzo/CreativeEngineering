// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerAccess;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.VillagerLike;
import forge.net.mca.entity.interaction.Constraint;
import forge.net.mca.network.c2s.GetInteractDataRequest;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashSet;
import java.util.Set;

/**
 * The screen's buttons go by the rules the server sends. A player the villager trusts ({@link VillagerAccess}) is sent
 * as family, so MCA's "family" buttons (inventory, work, and armor and locations by {@link McaButtonAccessMixin}) show.
 */
@Mixin(value = GetInteractDataRequest.class, remap = false)
public abstract class McaInteractDataMixin {

	@Redirect(method = "receive", at = @At(value = "INVOKE",
			target = "Lforge/net/mca/entity/interaction/Constraint;allMatching(Lforge/net/mca/entity/VillagerLike;Lnet/minecraft/server/level/ServerPlayer;)Ljava/util/Set;"),
			require = 1)
	private Set<Constraint> ce$trusted(VillagerLike<?> villager, ServerPlayer player) {
		Set<Constraint> all = new HashSet<>(Constraint.allMatching(villager, player));
		if (villager instanceof VillagerEntityMCA v && VillagerAccess.allowed(v, player)) {
			all.add(Constraint.FAMILY);
			all.remove(Constraint.NOT_FAMILY);
		}
		return all;
	}
}
