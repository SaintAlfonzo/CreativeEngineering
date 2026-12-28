// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.changelog;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * Pause menu button that opens Create's "access configs of other mods" list, so one button stands for every mod's config
 * (row interface #37, plan_scratchpad_1214.md R24). Shown with Create only; right of the Options row, left of the book.
 */
final class ConfigsButton {

	private static final Component TOOLTIP = Component.translatable("creativecommon.mod_configs.button");

	private ConfigsButton() {}

	/** Adds the button; false without Create, switched off, or without room. */
	static boolean add(ScreenEvent.Init.Post event) {
		if (!CommonConfig.CHANGELOG.modConfigsButton.get() || !ModList.get().isLoaded("create")) return false;
		int[] row = ChangelogButtons.optionsRow(event.getListenersList());
		Screen screen = event.getScreen();
		if (row == null || !ChangelogButtons.free(screen, event.getListenersList(), row[1] + 4, row[2])) return false;
		event.addListener(new Wrench(row[1] + 4, row[2], screen));
		return true;
	}

	/** Loaded only with Create. */
	private static final class CreateScreens {
		static Screen modList(Screen parent) {
			return new com.simibubi.create.foundation.config.ui.ConfigModListScreen(parent);
		}
	}

	private static final class Wrench extends Button {
		@Nullable private static ItemStack icon;

		Wrench(int x, int y, Screen screen) {
			super(x, y, 20, 20, Component.empty(), b -> Minecraft.getInstance().setScreen(CreateScreens.modList(screen)),
					(b, pose, mouseX, mouseY) -> screen.renderTooltip(pose, TOOLTIP, mouseX, mouseY));
		}

		@Override
		public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
			super.renderButton(pose, mouseX, mouseY, partialTick);
			if (icon == null) {
				var wrench = ForgeRegistries.ITEMS.getValue(new ResourceLocation("create", "wrench"));
				icon = new ItemStack(wrench == null ? Items.COMPARATOR : wrench);
			}
			Minecraft.getInstance().getItemRenderer().renderGuiItem(icon, x + 2, y + 2);
		}

		@Override
		protected MutableComponent createNarrationMessage() {
			return wrapDefaultNarrationMessage(TOOLTIP);
		}
	}
}
