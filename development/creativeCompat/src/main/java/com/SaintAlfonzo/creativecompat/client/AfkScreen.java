// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.afk.AfkPuzzle;
import com.SaintAlfonzo.creativecompat.afk.AfkTests;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;
import java.util.List;

/**
 * The AFK test on the client ({@link AfkTests}, misc-gameplay #11): a 3 x 3 grid of items over the blurred world (the game's
 * own blur post effect; with a shader pack the dark background instead), one line naming the kind to click, and a Done
 * button. Escape does not close it; the server closes it ({@link #close}) or sends the next test ({@link #show}).
 */
public final class AfkScreen extends Screen {

	private static final int CELL = 24, GAP = 4;
	private static final ResourceLocation BLUR = new ResourceLocation("shaders/post/blur.json");
	private static Method loadEffect;

	private int id;
	private String kind;
	private List<ItemStack> items;
	private int picked;
	private boolean blurred;

	private AfkScreen(AfkTests.Start start) {
		super(Component.translatable("screen.creativecompat.afk.title"));
		set(start);
	}

	private void set(AfkTests.Start start) {
		id = start.id();
		kind = start.kind();
		items = start.items();
		picked = 0;
	}

	public static void show(AfkTests.Start start) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof AfkScreen open) {
			open.set(start);
			open.rebuildWidgets();
		} else {
			mc.setScreen(new AfkScreen(start));
		}
	}

	public static void close() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof AfkScreen) mc.setScreen(null);
	}

	private int left() {
		return width / 2 - (3 * CELL + 2 * GAP) / 2;
	}

	private int top() {
		return height / 2 - (3 * CELL + 2 * GAP) / 2;
	}

	@Override
	protected void init() {
		addRenderableWidget(new Button(width / 2 - 50, top() + 3 * CELL + 2 * GAP + 12, 100, 20, CommonComponents.GUI_DONE,
				b -> AfkTests.CHANNEL.sendToServer(new AfkTests.Answer(id, picked))));
		if (!blurred && !shaderPack()) blurred = blur(true);
	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {
		int cell = cellAt(x, y);
		if (cell >= 0 && button == 0) {
			picked ^= 1 << cell;
			return true;
		}
		return super.mouseClicked(x, y, button);
	}

	private int cellAt(double x, double y) {
		for (int i = 0; i < AfkPuzzle.SIZE; i++) {
			int cx = left() + (i % 3) * (CELL + GAP), cy = top() + (i / 3) * (CELL + GAP);
			if (x >= cx && x < cx + CELL && y >= cy && y < cy + CELL) return i;
		}
		return -1;
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		if (!blurred) renderBackground(pose);
		drawCenteredString(pose, font, Component.translatable("screen.creativecompat.afk.question." + kind), width / 2, top() - 16, 0xFFFFFF);
		int hover = cellAt(mouseX, mouseY);
		for (int i = 0; i < AfkPuzzle.SIZE; i++) {
			int cx = left() + (i % 3) * (CELL + GAP), cy = top() + (i / 3) * (CELL + GAP);
			boolean on = (picked & (1 << i)) != 0;
			fill(pose, cx, cy, cx + CELL, cy + CELL, on ? 0xC060C060 : i == hover ? 0xA0909090 : 0x90000000);
			if (on) {
				fill(pose, cx, cy, cx + CELL, cy + 1, 0xFF80FF80);
				fill(pose, cx, cy + CELL - 1, cx + CELL, cy + CELL, 0xFF80FF80);
				fill(pose, cx, cy, cx + 1, cy + CELL, 0xFF80FF80);
				fill(pose, cx + CELL - 1, cy, cx + CELL, cy + CELL, 0xFF80FF80);
			}
			if (i < items.size()) itemRenderer.renderAndDecorateItem(items.get(i), cx + (CELL - 16) / 2, cy + (CELL - 16) / 2);
		}
		super.render(pose, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		if (blurred) blur(false);
		blurred = false;
	}

	private static boolean shaderPack() {
		if (!ModList.get().isLoaded("oculus")) return false;
		try {
			Object api = Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("getInstance").invoke(null);
			return (boolean) api.getClass().getMethod("isShaderPackInUse").invoke(api);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return true; // unknown: the dark background is safe
		}
	}

	/** The game's blur post effect on or off; false when it cannot be loaded. */
	private static boolean blur(boolean on) {
		GameRenderer renderer = Minecraft.getInstance().gameRenderer;
		try {
			if (!on) {
				renderer.shutdownEffect();
				return false;
			}
			if (renderer.currentEffect() != null) return false; // another effect (a spectator view) stays
			if (loadEffect == null) loadEffect = ObfuscationReflectionHelper.findMethod(GameRenderer.class, "m_109128_", ResourceLocation.class);
			loadEffect.invoke(renderer, BLUR);
			return renderer.currentEffect() != null;
		} catch (ReflectiveOperationException | RuntimeException e) {
			return false;
		}
	}
}
