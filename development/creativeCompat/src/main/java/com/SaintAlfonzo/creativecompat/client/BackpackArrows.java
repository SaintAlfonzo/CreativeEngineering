// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.compat.BackpackSteps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

/**
 * The arrows left and right of the hotbar on an open backpack (storage-and-item-loss #19, compat/BackpackSteps): shown
 * while two or more backpacks are carried, with the next backpack's name on hover. Art: vanilla's recipe book page
 * arrows, read from the resource pack in use. Only loaded with Sophisticated Backpacks.
 */
public final class BackpackArrows {

	private static final ResourceLocation RECIPE_BOOK = new ResourceLocation("textures/gui/recipe_book.png");
	private static final int W = 12, H = 17;
	private static final int FORWARD_U = 1, BACK_U = 14, V = 208, HOVER_V = 18;
	/** From the inventory label's line to the hotbar row. */
	private static final int HOTBAR_Y = 70;
	private static final int INVENTORY_W = 176, GAP = 2;
	/** The position Sophisticated Core gives is at the right end of the inventory slots, this far into the panel. */
	private static final int SLOTS_END = 170;

	private BackpackArrows() {
	}

	@SubscribeEvent
	public static void onInit(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof BackpackScreen screen) || !CompatConfig.SCREENS.backpackArrows.get()) return;
		event.addListener(new Arrow(screen, false));
		event.addListener(new Arrow(screen, true));
	}

	/** The arrows lie outside the panel, where letting go of the button with a held item would drop it. */
	@SubscribeEvent
	public static void onRelease(ScreenEvent.MouseButtonReleased.Pre event) {
		if (!(event.getScreen() instanceof BackpackScreen screen)) return;
		for (GuiEventListener widget : screen.children()) {
			if (widget instanceof Arrow arrow && arrow.covers(event.getMouseX(), event.getMouseY())) event.setCanceled(true);
		}
	}

	/** The arrows' places, for JEI to keep its item list off. */
	public static List<Rect2i> areas(BackpackScreen screen) {
		List<Rect2i> out = new ArrayList<>();
		for (GuiEventListener widget : screen.children()) {
			if (widget instanceof Arrow arrow && arrow.visible) out.add(new Rect2i(arrow.x, arrow.y, W, H));
		}
		return out;
	}

	private static final class Arrow extends Button {
		private final BackpackScreen screen;
		private final boolean forward;

		Arrow(BackpackScreen screen, boolean forward) {
			super(0, 0, W, H, Component.empty(), button -> BackpackSteps.CHANNEL.sendToServer(
					new BackpackSteps.Step(screen.getMenu().containerId, forward)));
			this.screen = screen;
			this.forward = forward;
			update();
		}

		boolean covers(double mouseX, double mouseY) {
			return visible && mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + H;
		}

		/** Upgrades change the panel's width and the player can move backpacks while it is open. */
		private void update() {
			Position slotsEnd = screen.getRightTopAbovePlayersInventory();
			int panel = screen.getGuiLeft() + slotsEnd.x() - SLOTS_END;
			this.x = forward ? panel + INVENTORY_W + GAP : panel - GAP - W;
			this.y = screen.getGuiTop() + slotsEnd.y() + HOTBAR_Y;
			Minecraft mc = Minecraft.getInstance();
			BackpackSteps.Carried to = mc.player == null ? null : BackpackSteps.next(mc.player, screen.getMenu(), forward);
			this.visible = to != null;
			if (to != null) setMessage(to.stack().getHoverName());
		}

		@Override
		public void render(PoseStack pose, int mouseX, int mouseY, float partialTicks) {
			update();
			super.render(pose, mouseX, mouseY, partialTicks);
		}

		@Override
		public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTicks) {
			RenderSystem.setShader(GameRenderer::getPositionTexShader);
			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
			RenderSystem.setShaderTexture(0, RECIPE_BOOK);
			blit(pose, x, y, forward ? FORWARD_U : BACK_U, V + (isHoveredOrFocused() ? HOVER_V : 0), W, H);
			if (isHovered) screen.renderTooltip(pose, getMessage(), mouseX, mouseY);
		}
	}
}
