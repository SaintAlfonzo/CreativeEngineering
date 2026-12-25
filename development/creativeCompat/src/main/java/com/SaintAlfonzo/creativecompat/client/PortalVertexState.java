package com.SaintAlfonzo.creativecompat.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * The vertex state Immersive Portals' own triangles are drawn with, bound again before the draw. Distant Horizons
 * leaves Minecraft's remembered vertex array without its index buffer; see DhBlitVertexStateMixin.
 */
public final class PortalVertexState {

	/** The least one triangle needs; Minecraft binds the shared buffer again itself when a mesh needs a larger one. */
	private static final int TRIANGLE_INDICES = 3;

	private PortalVertexState() {
	}

	public static void bindTriangles() {
		BufferUploader.reset();
		DefaultVertexFormat.POSITION_COLOR.getImmediateDrawVertexBuffer().bind();
		RenderSystem.getSequentialBuffer(VertexFormat.Mode.TRIANGLES).bind(TRIANGLE_INDICES);
	}
}
