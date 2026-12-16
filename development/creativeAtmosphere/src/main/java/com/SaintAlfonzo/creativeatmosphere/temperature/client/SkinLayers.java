// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/**
 * Which limbs of a player's skin draw anything on the outer layer (sleeves, trouser legs): many skins leave it empty,
 * and frost fitted over an empty layer floats around the arm (row temperature #156). Read back once from the skin
 * texture, at render time.
 */
final class SkinLayers {

	private SkinLayers() {}

	/** An outer-layer limb: its bit, its model part and the 16x16 corner of its sheet in a 64x64 skin. */
	record Limb(int bit, PlayerModelPart part, int u, int v) {}

	static final Limb RIGHT_ARM = new Limb(1, PlayerModelPart.RIGHT_SLEEVE, 40, 32);
	static final Limb LEFT_ARM = new Limb(2, PlayerModelPart.LEFT_SLEEVE, 48, 48);
	static final Limb RIGHT_LEG = new Limb(4, PlayerModelPart.RIGHT_PANTS_LEG, 0, 32);
	static final Limb LEFT_LEG = new Limb(8, PlayerModelPart.LEFT_PANTS_LEG, 0, 48);
	private static final Limb[] ALL = {RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG};

	/** Every limb drawn: the old fit, for a skin that cannot be read. */
	private static final int UNKNOWN = 15;

	private static final Map<ResourceLocation, Integer> CACHE = new HashMap<>();

	/** Bits of the limbs with anything on the outer layer. Render thread only. */
	static int of(AbstractClientPlayer player) {
		ResourceLocation skin = player.getSkinTextureLocation();
		Integer known = CACHE.get(skin);
		if (known != null) return known;
		int bits;
		try {
			bits = read(skin);
		} catch (RuntimeException unreadable) {
			bits = UNKNOWN;
		}
		if (CACHE.size() > 512) CACHE.clear();
		CACHE.put(skin, bits);
		return bits;
	}

	private static int read(ResourceLocation skin) {
		AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(skin);
		int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		RenderSystem.bindTexture(texture.getId());
		try {
			int w = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
			int h = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
			if (w < 64 || h != w || w > 1024) return UNKNOWN;
			int k = w / 64;
			try (NativeImage image = new NativeImage(w, h, false)) {
				image.downloadTexture(0, false);
				int bits = 0;
				for (Limb limb : ALL) if (drawn(image, limb.u() * k, limb.v() * k, 16 * k)) bits |= limb.bit();
				return bits;
			}
		} finally {
			RenderSystem.bindTexture(before);
		}
	}

	private static boolean drawn(NativeImage image, int x0, int y0, int size) {
		for (int y = y0; y < y0 + size; y++) {
			for (int x = x0; x < x0 + size; x++) {
				if ((image.getPixelRGBA(x, y) >>> 24) > 25) return true;
			}
		}
		return false;
	}
}
