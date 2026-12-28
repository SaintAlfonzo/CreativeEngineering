// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;

/**
 * Touching a snow pile does not fill the screen with snow: the block overlay shows only while the eyes are inside the
 * snow (row temperature #137). Client only.
 */
public final class SnowOverlay {

	private SnowOverlay() {}

	public static void onOverlay(RenderBlockScreenEffectEvent event) {
		if (event.getOverlayType() != RenderBlockScreenEffectEvent.OverlayType.BLOCK || !SnowPiles.isCell(event.getBlockState())) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Vec3 eyes = event.getPlayer().getEyePosition();
		if (!SnowPileMotion.eyesCovered(mc.level, new BlockPos(eyes), eyes.y)) event.setCanceled(true);
	}
}
