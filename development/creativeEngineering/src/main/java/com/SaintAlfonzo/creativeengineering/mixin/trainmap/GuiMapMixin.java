// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.trainmap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.create6.trainmap.XaeroTrainMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xaero.map.gui.GuiMap;

/**
 * Xaero's World Map: the train map (#218) over the map, under its menus and buttons (Create 6 XaeroFullscreenMapMixin), and no pause in
 * singleplayer while it is on show (XaeroPauseScreenOverrideMixin, there for every screen). SRG names.
 */
@Mixin(value = GuiMap.class, remap = false)
public abstract class GuiMapMixin extends Screen {
	@Shadow
	private double cameraX;
	@Shadow
	private double cameraZ;
	@Shadow
	private double scale;

	@Unique
	private static boolean creativeengineering$trainMapFailed;

	private GuiMapMixin(Component title) {
		super(title);
	}

	@Inject(method = "m_6305_(Lcom/mojang/blaze3d/vertex/PoseStack;IIF)V", require = 0,
			at = @At(value = "INVOKE", target = "Lxaero/map/gui/GuiMapSwitching;renderText(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/Minecraft;IIII)V"))
	private void creativeengineering$trainMap(PoseStack pose, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (creativeengineering$trainMapFailed) return;
		try {
			XaeroTrainMap.render(pose, (GuiMap) (Object) this, cameraX, cameraZ, scale, mouseX, mouseY);
		} catch (RuntimeException | LinkageError e) {
			creativeengineering$trainMapFailed = true;
			LogUtils.getLogger().error("[{}] The train map on Xaero's World Map is off until the next start", CreativeEngineering.MODID, e);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return super.isPauseScreen() && (creativeengineering$trainMapFailed || !XaeroTrainMap.keepsGameRunning());
	}
}
