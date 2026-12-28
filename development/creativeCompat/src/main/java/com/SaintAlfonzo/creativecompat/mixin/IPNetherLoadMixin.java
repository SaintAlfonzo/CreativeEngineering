// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.portals.NetherPortalView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import qouteall.imm_ptl.core.chunk_loading.PerformanceLevel;
import qouteall.imm_ptl.core.miscellaneous.ClientPerformanceMonitor;

/**
 * With closed Nether portals the client tells the server it is slow (PerformanceLevel.bad: portals within 1 chunk, the far
 * side 2 chunks around), so less of the far side is loaded (portals/NetherPortalView, tnt-and-portal #42). Never less:
 * crossing a portal whose far side is not loaded shows a loading screen. Only what is sent changes; the client's own level
 * (its portal render distance) stays.
 */
@Mixin(value = ClientPerformanceMonitor.class, remap = false)
public abstract class IPNetherLoadMixin {

	@ModifyArg(method = "updateAndSend", at = @At(value = "INVOKE",
			target = "Lqouteall/q_misc_util/api/McRemoteProcedureCall;tellServerToInvoke(Ljava/lang/String;[Ljava/lang/Object;)V"),
			index = 1, remap = false, require = 1)
	private static Object[] creativecompat$reportSlow(Object[] args) {
		return NetherPortalView.closed() ? new Object[]{PerformanceLevel.bad} : args;
	}
}
