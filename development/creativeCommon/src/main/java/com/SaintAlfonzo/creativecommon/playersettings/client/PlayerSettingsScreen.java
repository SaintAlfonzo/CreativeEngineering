// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.playersettings.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The three questions of {@link PlayerSettingsClient}: keep the settings on this server, bring the stored ones back,
 * restart now. Escape answers nothing: the first two are asked again on the next join.
 */
public final class PlayerSettingsScreen extends Screen {
	private static final String KEY = "creativecommon.player_settings.";

	private record Choice(Component label, Runnable run) {
	}

	private final Component text;
	private final Choice[] choices;
	private MultiLineLabel body = MultiLineLabel.EMPTY;

	private PlayerSettingsScreen(String key, Component text, Choice... choices) {
		super(Component.translatable(KEY + key + ".title"));
		this.text = text;
		this.choices = choices;
	}

	static Screen askSave() {
		return new PlayerSettingsScreen("ask", Component.translatable(KEY + "ask.text"),
				new Choice(Component.translatable(KEY + "ask.yes"), PlayerSettingsClient::save),
				new Choice(Component.translatable(KEY + "ask.no"), PlayerSettingsClient::never));
	}

	static Screen askRestore(String when) {
		return new PlayerSettingsScreen("restore", Component.translatable(KEY + "restore.text", when),
				new Choice(Component.translatable(KEY + "restore.yes"), PlayerSettingsClient::restore),
				new Choice(Component.translatable(KEY + "restore.no"), PlayerSettingsClient::save));
	}

	static Screen restart(int files) {
		return new PlayerSettingsScreen("restart", Component.translatable(KEY + "restart.text", files),
				new Choice(Component.translatable(KEY + "restart.now"), () -> Minecraft.getInstance().stop()),
				new Choice(Component.translatable(KEY + "restart.later"), () -> { }));
	}

	@Override
	protected void init() {
		body = MultiLineLabel.create(font, text, Math.min(width - 50, 320));
		int y = Math.min(height / 2 + body.getLineCount() * 9 / 2 + 16, height - 52);
		for (Choice c : choices) {
			addRenderableWidget(new Button(width / 2 - 100, y, 200, 20, c.label, b -> {
				onClose();
				c.run.run();
			}));
			y += 24;
		}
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
	public boolean isPauseScreen() {
		return false;
	}
}
