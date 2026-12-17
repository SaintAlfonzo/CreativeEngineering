// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.portals;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.portal.PortalLike;
import qouteall.imm_ptl.core.portal.nether_portal.BreakablePortalEntity;

/**
 * The closed Nether portal view (row tnt-and-portal #42, D108; feature_writeup/immersive_portals.md 2.5): with the client
 * option {@code [immersive_portals] netherPortalView = false} a Nether portal is not drawn through ({@link PortalLimits#skip}),
 * shows the End portal's starry layer under its purple sheet (also with shader packs, which draw no sheet), takes no clicks
 * through it, and the client reports itself as slow so the server loads less of the far side. Crossing stays seamless.
 */
public final class NetherPortalView {

	private NetherPortalView() {}

	/** The option is off: Nether portals are closed. */
	public static boolean closed() {
		return CompatConfig.SPEC.isLoaded() && !CompatConfig.IMMERSIVE_PORTALS.netherPortalView.get();
	}

	public static boolean closed(PortalLike portal) {
		return closed() && PortalKind.of(portal) == PortalKind.NETHER;
	}

	/**
	 * One starry square per block of the portal, in its plane; both faces. The pose is at the portal entity's position (as
	 * for Immersive Portals' own overlay, OverlayRendering.renderBreakablePortalOverlay).
	 */
	public static void drawStars(PortalLike like, PoseStack pose, MultiBufferSource buffers) {
		if (!(like instanceof BreakablePortalEntity portal) || portal.blockPortalShape == null) return;
		VertexConsumer out = buffers.getBuffer(RenderType.endPortal());
		Matrix4f m = pose.last().pose();
		Vec3 n = portal.getNormal(), w = portal.axisW.scale(0.5), h = portal.axisH.scale(0.5), at = portal.position();
		for (BlockPos block : portal.blockPortalShape.area) {
			Vec3 c = Vec3.atCenterOf(block).subtract(at);
			c = c.subtract(n.scale(c.dot(n)));
			Vec3 a = c.subtract(w).subtract(h), b = c.add(w).subtract(h), d = c.add(w).add(h), e = c.subtract(w).add(h);
			quad(out, m, a, b, d, e);
			quad(out, m, e, d, b, a);
		}
	}

	private static void quad(VertexConsumer out, Matrix4f m, Vec3... corners) {
		for (Vec3 v : corners) out.vertex(m, (float) v.x, (float) v.y, (float) v.z).endVertex();
	}
}
