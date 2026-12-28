// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * The texture Immersive Weathering makes a tree's leaf piles and falling leaves from: it takes the first one the
 * leaves' block states name, which for Fruits Delight's trees is the flowering look. The plain leaves texture beside
 * it is used instead when there is one ({@code mixin/IwLeafPileTextureMixin}).
 */
public final class LeafPileTexture {

	private LeafPileTexture() {}

	/** {@code <tree>_flowers} or {@code <tree>_fruits} to {@code <tree>_leaves} when that texture exists. */
	public static ResourceLocation plain(ResourceManager manager, ResourceLocation found) {
		if (found == null) return null;
		try {
			String path = plainPath(found.getPath());
			if (path == null) return found;
			ResourceLocation file = new ResourceLocation(found.getNamespace(), "textures/" + path + ".png");
			return manager.getResource(file).isPresent() ? new ResourceLocation(found.getNamespace(), path) : found;
		} catch (Throwable t) {
			HookFaults.once("LeafPileTexture", t);
			return found;
		}
	}

	/** The plain leaves path for a flowering or fruiting one, else null. */
	static String plainPath(String path) {
		for (String look : new String[]{"_flowers", "_fruits"}) {
			if (path.endsWith(look)) return path.substring(0, path.length() - look.length()) + "_leaves";
		}
		return null;
	}
}
