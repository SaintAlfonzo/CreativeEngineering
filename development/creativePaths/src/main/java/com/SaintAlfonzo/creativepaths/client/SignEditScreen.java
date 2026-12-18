// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.client;

import com.SaintAlfonzo.creativepaths.graph.SignRules;
import com.SaintAlfonzo.creativepaths.net.PathsNet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The sign editor (design section 4 "Sign links"): name, icon and access of a network sign, on Via Romana 2.2.3's
 * parchment. Players who are neither its linker nor an operator see it read-only. The server checks the edit again.
 */
public final class SignEditScreen extends Screen {

	private static final int TEX = 256, INK = 0x3B2A17, FADED = 0x7A6650, MARK = 0x60FFFFFF;
	private static final int NAME_Y = 62, ICONS_Y = 96, ACCESS_Y = 130, BUTTONS_Y = 176;

	private final PathsNet.OpenEdit sign;
	private String icon, access;
	private EditBox name;
	private int left, top;

	public SignEditScreen(PathsNet.OpenEdit sign) {
		super(Component.translatable("screen.creativepaths.sign_edit"));
		this.sign = sign;
		this.icon = SignRules.validIcon(sign.icon()) ? sign.icon() : SignRules.ICONS.get(0);
		this.access = SignRules.validAccess(sign.access()) ? sign.access() : SignRules.ACCESS.get(0);
	}

	@Override
	protected void init() {
		left = (width - TEX) / 2;
		top = (height - TEX) / 2;
		String typed = name == null ? sign.name() : name.getValue();
		name = new EditBox(font, left + 40, top + NAME_Y + 12, 176, 16, Component.translatable("screen.creativepaths.sign_edit.name"));
		name.setMaxLength(SignRules.MAX_NAME);
		name.setValue(typed);
		name.setEditable(sign.canEdit());
		addRenderableWidget(name);
		if (sign.canEdit()) setInitialFocus(name);
	}

	private static void blit(PoseStack pose, ResourceLocation tex, int x, int y, int w, int h) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, tex);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		GuiComponent.blit(pose, x, y, 0, 0, w, h, w, h);
	}

	private int iconX(int i) {
		return left + 40 + i * 22;
	}

	private int accessX(int i) {
		return left + 40 + i * 60;
	}

	private int checkX() {
		return left + TEX / 2 - 30;
	}

	private int cancelX() {
		return left + TEX / 2 + 14;
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		renderBackground(pose);
		blit(pose, DonorLooks.BACKGROUND, left, top, TEX, TEX);
		Component title = Component.translatable("screen.creativepaths.sign_edit");
		font.draw(pose, title, left + (TEX - font.width(title)) / 2f, top + 42, INK);
		font.draw(pose, Component.translatable("screen.creativepaths.sign_edit.name"), left + 40, top + NAME_Y, FADED);
		font.draw(pose, Component.translatable("screen.creativepaths.sign_edit.icon"), left + 40, top + ICONS_Y, FADED);
		for (int i = 0; i < SignRules.ICONS.size(); i++) {
			String id = SignRules.ICONS.get(i);
			int x = iconX(i), y = top + ICONS_Y + 12;
			if (id.equals(icon)) fill(pose, x - 2, y - 2, x + 18, y + 18, MARK);
			blit(pose, DonorLooks.marker(id), x, y, 16, 16);
		}
		font.draw(pose, Component.translatable("screen.creativepaths.sign_edit.access"), left + 40, top + ACCESS_Y, FADED);
		for (int i = 0; i < SignRules.ACCESS.size(); i++) {
			String id = SignRules.ACCESS.get(i);
			Component label = Component.translatable("screen.creativepaths.access." + id);
			int x = accessX(i), y = top + ACCESS_Y + 14;
			if (id.equals(access)) fill(pose, x - 2, y - 3, x + font.width(label) + 2, y + 11, MARK);
			font.draw(pose, label, x, y, id.equals(access) ? INK : FADED);
		}
		Component hint = Component.translatable("screen.creativepaths.access." + access + ".hint");
		font.draw(pose, hint, left + (TEX - font.width(hint)) / 2f, top + ACCESS_Y + 30, FADED);
		if (sign.canEdit()) {
			blit(pose, DonorLooks.CHECK, checkX(), top + BUTTONS_Y, 16, 16);
			blit(pose, DonorLooks.CANCEL, cancelX(), top + BUTTONS_Y + 3, 17, 10);
		} else {
			Component ro = Component.translatable("screen.creativepaths.sign_edit.read_only");
			font.draw(pose, ro, left + (TEX - font.width(ro)) / 2f, top + BUTTONS_Y + 4, FADED);
		}
		super.render(pose, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0 && sign.canEdit()) {
			for (int i = 0; i < SignRules.ICONS.size(); i++) {
				if (inside(mouseX, mouseY, iconX(i), top + ICONS_Y + 12, 16, 16)) {
					icon = SignRules.ICONS.get(i);
					return true;
				}
			}
			for (int i = 0; i < SignRules.ACCESS.size(); i++) {
				Component label = Component.translatable("screen.creativepaths.access." + SignRules.ACCESS.get(i));
				if (inside(mouseX, mouseY, accessX(i) - 2, top + ACCESS_Y + 11, font.width(label) + 4, 14)) {
					access = SignRules.ACCESS.get(i);
					return true;
				}
			}
			if (inside(mouseX, mouseY, checkX(), top + BUTTONS_Y, 16, 16)) {
				String clean = SignRules.cleanName(name.getValue());
				if (!clean.isEmpty()) PathsNet.toServer(new PathsNet.EditSign(sign.pos(), clean, icon, access));
				onClose();
				return true;
			}
			if (inside(mouseX, mouseY, cancelX(), top + BUTTONS_Y, 17, 16)) {
				onClose();
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
