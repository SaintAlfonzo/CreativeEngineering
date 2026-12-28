// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import com.SaintAlfonzo.creativeengineering.create6.Create6ClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** The button on a map that shows and hides the overlay; it sets the client switch. */
record TrainMapButton(int x, int y) {
	/** Over the map and the overlay. */
	private static final int LAYER = 300;

	void draw(PoseStack pose) {
		pose.pushPose();
		pose.translate(0, 0, LAYER);
		TrainMapSprite.BUTTON.draw(pose, x, y);
		(Create6ClientConfig.SHOW_TRAIN_MAP.get() ? TrainMapSprite.BUTTON_ON : TrainMapSprite.BUTTON_OFF).draw(pose, x + 18, y + 3);
		pose.popPose();
	}

	boolean isHovered(double mouseX, double mouseY) {
		return mouseX >= x && mouseX < x + TrainMapSprite.BUTTON.width && mouseY >= y && mouseY < y + TrainMapSprite.BUTTON.height;
	}

	void press() {
		Create6ClientConfig.SHOW_TRAIN_MAP.set(!Create6ClientConfig.SHOW_TRAIN_MAP.get());
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
	}
}
