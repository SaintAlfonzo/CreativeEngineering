// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.portals.NetherPortalView;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import qouteall.imm_ptl.core.block_manipulation.BlockManipulationClient;
import qouteall.imm_ptl.core.commands.PortalCommand;
import qouteall.imm_ptl.core.portal.Portal;

import java.util.Optional;

/**
 * No clicks through a closed Nether portal (portals/NetherPortalView, tnt-and-portal #42): the portal the player points at
 * is not found when it is one, so the block or air in front stays the target.
 */
@Mixin(value = BlockManipulationClient.class, remap = false)
public abstract class IPNetherClickMixin {

	@Redirect(method = "updatePointedBlock", at = @At(value = "INVOKE",
			target = "Lqouteall/imm_ptl/core/commands/PortalCommand;getPlayerPointingPortalRaw(Lnet/minecraft/world/entity/player/Player;FDZ)Ljava/util/Optional;"),
			remap = false, require = 1)
	private static Optional<Pair<Portal, Vec3>> creativecompat$noClickThrough(Player player, float tickDelta, double range, boolean includeGlobal) {
		Optional<Pair<Portal, Vec3>> found = PortalCommand.getPlayerPointingPortalRaw(player, tickDelta, range, includeGlobal);
		return found.isPresent() && NetherPortalView.closed(found.get().getFirst()) ? Optional.empty() : found;
	}
}
