// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecompat.compat.JarLayers;
import com.SaintAlfonzo.creativecompat.compat.JarMixing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * Dust in a Supplementaries jar ({@link JarMixing}, {@code items/jars #2}): a level like a fluid's, one step per layer,
 * covered with the dust's own item texture. An item sprite has a transparent border, so the largest fully opaque square
 * of it ({@link JarLayers#opaqueSquare}) is repeated over the faces, one texture pixel per block pixel. No texture of its
 * own. Used by the placed jar's renderer and the jar item's.
 */
public final class JarDustRenderer {

	/** The space of a jar's fluid (JarBlockTileRenderer.LIQUID_DIMENSIONS), in block pixels. */
	private static final float WIDTH = 8;
	private static final float HEIGHT = 12;
	private static final float BOTTOM = 1;

	/** Sprites are new objects after a resource reload. */
	private static final Map<TextureAtlasSprite, int[]> PATCHES = Collections.synchronizedMap(new WeakHashMap<>());

	private JarDustRenderer() {}

	public static boolean draw(Container jar, PoseStack pose, MultiBufferSource buffer, int light, boolean shading) {
		List<ItemStack> stacks = new ArrayList<>();
		for (int i = 0; i < jar.getContainerSize(); i++) {
			if (!jar.getItem(i).isEmpty()) stacks.add(jar.getItem(i));
		}
		return draw(stacks, jar.getContainerSize(), light(jar, light), pose, buffer, shading);
	}

	/** A jar item's saved stacks (none empty). Items are lit evenly and draw without shading, as jar fluids do. */
	public static boolean draw(List<ItemStack> stacks, PoseStack pose, MultiBufferSource buffer, int light, boolean shading) {
		return draw(stacks, CommonConfigs.Functional.JAR_CAPACITY.get(), light, pose, buffer, shading);
	}

	private static int light(Container jar, int light) {
		int glow = JarMixing.light(jar);
		return glow <= LightTexture.block(light) ? light : LightTexture.pack(glow, LightTexture.sky(light));
	}

	/** False when the contents are no dust and have to be drawn in layers. */
	private static boolean draw(List<ItemStack> stacks, int slots, int light, PoseStack pose, MultiBufferSource buffer, boolean shading) {
		if (stacks.isEmpty() || !JarMixing.isDust(stacks.get(0))) return false;
		ItemStack dust = stacks.get(0);
		int total = 0;
		for (ItemStack s : stacks) total += s.getCount();
		float height = HEIGHT * JarLayers.level(total, JarMixing.perLayer(dust), slots) / slots;

		Minecraft mc = Minecraft.getInstance();
		TextureAtlasSprite sprite = mc.getItemRenderer().getModel(dust, null, null, 0).getParticleIcon();
		int color = mc.getItemColors().getColor(dust, 0);
		VertexConsumer to = buffer.getBuffer(RenderType.cutout());
		float lo = (16 - WIDTH) / 2;
		float hi = lo + WIDTH;
		float top = BOTTOM + height;
		Face f = new Face(pose.last(), to, sprite, PATCHES.computeIfAbsent(sprite, JarDustRenderer::patch), color, light, shading);
		// corner where the texture starts, the way it runs along, the way it runs down, the face's normal
		f.fill(lo, top, lo, 1, 0, 0, 0, 0, 1, WIDTH, WIDTH, 0, 1, 0);
		f.fill(lo, top, hi, 1, 0, 0, 0, -1, 0, WIDTH, height, 0, 0, 1);
		f.fill(hi, top, lo, -1, 0, 0, 0, -1, 0, WIDTH, height, 0, 0, -1);
		f.fill(hi, top, hi, 0, 0, -1, 0, -1, 0, WIDTH, height, 1, 0, 0);
		f.fill(lo, top, lo, 0, 0, 1, 0, -1, 0, WIDTH, height, -1, 0, 0);
		return true;
	}

	/** The square of the sprite that is repeated; the whole sprite when it has no opaque pixel. */
	private static int[] patch(TextureAtlasSprite sprite) {
		boolean[][] opaque = new boolean[sprite.getHeight()][sprite.getWidth()];
		for (int y = 0; y < opaque.length; y++) {
			for (int x = 0; x < opaque[y].length; x++) {
				opaque[y][x] = (sprite.getPixelRGBA(0, x, y) >>> 24) == 255;
			}
		}
		int[] patch = JarLayers.opaqueSquare(opaque);
		return patch[2] > 0 ? patch : new int[] {0, 0, Math.min(sprite.getWidth(), sprite.getHeight())};
	}

	private record Face(PoseStack.Pose pose, VertexConsumer to, TextureAtlasSprite sprite, int[] patch, int color, int light, boolean shading) {

		/** Repeats the patch over a w by h face from (x, y, z), along (ax, ay, az) and down (dx, dy, dz), all in pixels. */
		void fill(float x, float y, float z, int ax, int ay, int az, int dx, int dy, int dz, float w, float h, int nx, int ny, int nz) {
			float texel = 16.0F / sprite.getWidth();
			float step = patch[2] * texel;
			float shade = !shading || ny != 0 ? 1.0F : nz != 0 ? 0.8F : 0.6F;
			for (float b = 0; b < h; b += step) {
				float bEnd = Math.min(h, b + step);
				for (float a = 0; a < w; a += step) {
					float aEnd = Math.min(w, a + step);
					float u0 = sprite.getU(patch[0] * texel);
					float u1 = sprite.getU(patch[0] * texel + aEnd - a);
					float v0 = sprite.getV(patch[1] * texel);
					float v1 = sprite.getV(patch[1] * texel + bEnd - b);
					vertex(x + a * ax + b * dx, y + a * ay + b * dy, z + a * az + b * dz, u0, v0, shade, nx, ny, nz);
					vertex(x + a * ax + bEnd * dx, y + a * ay + bEnd * dy, z + a * az + bEnd * dz, u0, v1, shade, nx, ny, nz);
					vertex(x + aEnd * ax + bEnd * dx, y + aEnd * ay + bEnd * dy, z + aEnd * az + bEnd * dz, u1, v1, shade, nx, ny, nz);
					vertex(x + aEnd * ax + b * dx, y + aEnd * ay + b * dy, z + aEnd * az + b * dz, u1, v0, shade, nx, ny, nz);
				}
			}
		}

		private void vertex(float x, float y, float z, float u, float v, float shade, int nx, int ny, int nz) {
			float r = (color >> 16 & 255) / 255.0F * shade;
			float g = (color >> 8 & 255) / 255.0F * shade;
			float b = (color & 255) / 255.0F * shade;
			to.vertex(pose.pose(), x / 16, y / 16, z / 16).color(r, g, b, 1.0F).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
					.uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
		}
	}
}
