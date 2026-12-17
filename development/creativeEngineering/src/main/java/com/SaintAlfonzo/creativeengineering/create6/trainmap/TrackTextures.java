// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.level.ChunkPos;

/** The drawn tracks on the graphics card, a texture per section (Create 6 TrainMapRenderer). Render thread only. */
final class TrackTextures {
	private static final int SIZE = TrainMapPixels.SIZE;

	private final Long2ObjectMap<DynamicTexture> textures = new Long2ObjectOpenHashMap<>();

	void upload(TrainMapPixels pixels) {
		for (ObjectIterator<Long2ObjectMap.Entry<DynamicTexture>> it = textures.long2ObjectEntrySet().iterator(); it.hasNext(); ) {
			Long2ObjectMap.Entry<DynamicTexture> old = it.next();
			if (pixels.sections().containsKey(old.getLongKey())) continue;
			old.getValue().close();
			it.remove();
		}
		pixels.sections().long2ObjectEntrySet().forEach(section -> {
			DynamicTexture texture = textures.computeIfAbsent(section.getLongKey(), key -> new DynamicTexture(SIZE, SIZE, false));
			NativeImage image = texture.getPixels();
			int[] colors = section.getValue();
			for (int i = 0; i < colors.length; i++) image.setPixelRGBA(i % SIZE, i / SIZE, colors[i]);
			texture.upload();
		});
	}

	void clear() {
		textures.values().forEach(DynamicTexture::close);
		textures.clear();
	}

	/** {@code pose}: blocks from the view's corner. Opaque: a pixel's alpha is its height. */
	void draw(PoseStack pose, MapView view, boolean smooth) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.disableBlend();
		Matrix4f matrix = pose.last().pose();
		textures.long2ObjectEntrySet().forEach(section -> {
			double x = ChunkPos.getX(section.getLongKey()) * (double) SIZE;
			double z = ChunkPos.getZ(section.getLongKey()) * (double) SIZE;
			if (!view.sees(x, z, x + SIZE, z + SIZE)) return;
			float x1 = (float) (x - view.left());
			float z1 = (float) (z - view.top());
			DynamicTexture texture = section.getValue();
			texture.setFilter(smooth, false);
			RenderSystem.setShaderTexture(0, texture.getId());
			BufferBuilder buffer = Tesselator.getInstance().getBuilder();
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
			buffer.vertex(matrix, x1, z1 + SIZE, 0).uv(0, 1).endVertex();
			buffer.vertex(matrix, x1 + SIZE, z1 + SIZE, 0).uv(1, 1).endVertex();
			buffer.vertex(matrix, x1 + SIZE, z1, 0).uv(1, 0).endVertex();
			buffer.vertex(matrix, x1, z1, 0).uv(0, 0).endVertex();
			BufferUploader.drawWithShader(buffer.end());
		});
		RenderSystem.enableBlend();
	}
}
