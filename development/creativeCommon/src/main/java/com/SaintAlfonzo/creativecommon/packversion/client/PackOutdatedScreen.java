// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.packversion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * Shown after an older client is disconnected (feature_writeup/plan_update_pipeline.md R9): both versions, how to
 * update (close, Play in ATLauncher, accept the update), a Close game button and a way back to the title screen.
 */
public class PackOutdatedScreen extends Screen {
	private final Component versions;
	private final Component howTo;
	private MultiLineLabel body = MultiLineLabel.EMPTY;

	public PackOutdatedScreen(String server, String client) {
		super(Component.translatable("creativecommon.pack_version.title"));
		this.versions = Component.translatable("creativecommon.pack_version.versions", server, client);
		this.howTo = Component.translatable("creativecommon.pack_version.how_to");
	}

	@Override
	protected void init() {
		body = MultiLineLabel.create(font, Component.empty().append(versions).append("\n\n").append(howTo), width - 50);
		int y = Math.min(height / 2 + body.getLineCount() * 9 / 2 + 20, height - 50);
		addRenderableWidget(new Button(width / 2 - 100, y, 200, 20, Component.translatable("creativecommon.pack_version.close"),
				b -> minecraft.stop()));
		addRenderableWidget(new Button(width / 2 - 100, y + 24, 200, 20, Component.translatable("creativecommon.pack_version.back"),
				b -> minecraft.setScreen(new TitleScreen())));
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		renderBackground(pose);
		int top = height / 2 - body.getLineCount() * 9 / 2;
		drawCenteredString(pose, font, title, width / 2, top - 24, 0xFFFFFF);
		body.renderCentered(pose, width / 2, top);
		super.render(pose, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
