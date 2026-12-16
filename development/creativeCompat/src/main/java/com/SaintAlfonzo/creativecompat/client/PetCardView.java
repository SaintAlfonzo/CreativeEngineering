// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.pets.PetCard;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** Draws {@link PetCard}s: the pet under its name, then its stats. Called from mixin/PetCardHoverMixin. */
public final class PetCardView {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** A shown card is asked for again after this long, an unanswered one too. */
	private static final long REFRESH_MS = 5000;

	private static final class Shown {
		long asked;
		PetCard.Card card;
		LivingEntity pet;
	}

	private static final Map<UUID, Shown> CARDS = new HashMap<>();

	private PetCardView() {}

	/** Forge bus: cards hold entities of the world that is left. */
	public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		CARDS.clear();
	}

	/** Whether a card was drawn, in which case the game's own tooltip is not. */
	public static boolean hover(Screen screen, PoseStack pose, Style style, int x, int y) {
		HoverEvent hover = style == null ? null : style.getHoverEvent();
		HoverEvent.EntityTooltipInfo info = hover == null ? null : hover.getValue(HoverEvent.Action.SHOW_ENTITY);
		Minecraft mc = Minecraft.getInstance();
		// advanced tooltips keep the game's type and id lines
		if (info == null || mc.level == null || mc.getConnection() == null || mc.options.advancedItemTooltips
				|| !PetCard.CHANNEL.isRemotePresent(mc.getConnection().getConnection())) return false;
		Shown shown = CARDS.computeIfAbsent(info.id, id -> new Shown());
		long now = System.currentTimeMillis();
		if (now - shown.asked > REFRESH_MS) {
			shown.asked = now;
			PetCard.CHANNEL.sendToServer(new PetCard.Ask(info.id));
		}
		if (shown.card == null) return false;
		List<Component> lines = new ArrayList<>();
		lines.add(info.name != null ? info.name : Component.translatable(info.type.getDescriptionId()));
		for (Component line : shown.card.lines()) lines.add(line.copy().withStyle(ChatFormatting.GRAY));
		screen.renderTooltip(pose, lines, Optional.ofNullable(shown.pet).map(Picture::new), x, y);
		return true;
	}

	public static void received(PetCard.Card card) {
		Shown shown = CARDS.computeIfAbsent(card.pet(), id -> new Shown());
		shown.card = card;
		shown.pet = null;
		Minecraft mc = Minecraft.getInstance();
		var type = ForgeRegistries.ENTITY_TYPES.getValue(card.type());
		if (mc.level == null || type == null) return;
		try {
			if (type.create(mc.level) instanceof LivingEntity pet) {
				if (card.data() != null) pet.getEntityData().assignValues(card.data());
				// the name stands above it already
				pet.setCustomName(null);
				pet.setCustomNameVisible(false);
				shown.pet = pet;
			}
		} catch (RuntimeException e) {
			LOGGER.warn("[creativecompat] no picture for pet type {}", card.type(), e);
		}
	}

	public record Picture(LivingEntity pet) implements TooltipComponent {}

	/** Mod bus. */
	public static void onFactories(RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(Picture.class, PictureComponent::new);
	}

	private record PictureComponent(Picture picture) implements ClientTooltipComponent {

		private static final int SIZE = 40;

		@Override
		public int getHeight() {
			return SIZE + 6;
		}

		@Override
		public int getWidth(Font font) {
			return SIZE + 10;
		}

		@Override
		public void renderImage(Font font, int x, int y, PoseStack pose, ItemRenderer items, int blitOffset) {
			LivingEntity pet = picture.pet();
			// a horse's head stands well above its hitbox
			float height = pet.getBbHeight() * (pet instanceof AbstractHorse ? 1.45F : 1);
			int scale = (int) Math.max(1, SIZE / Math.max(1.0F, Math.max(height, pet.getBbWidth() * 1.2F)));
			// the inventory's own drawing sits at depth 50, behind a tooltip's box at 400
			PoseStack view = RenderSystem.getModelViewStack();
			view.pushPose();
			view.translate(0, 0, blitOffset + 100);
			InventoryScreen.renderEntityInInventory(x + SIZE / 2 + 5, y + SIZE + 1, scale, -30, -8, pet);
			view.popPose();
			RenderSystem.applyModelViewMatrix();
		}
	}
}
