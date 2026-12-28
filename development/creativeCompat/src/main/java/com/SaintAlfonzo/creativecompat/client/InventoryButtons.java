// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.NotificationButton;
import io.github.lightman314.lightmanscurrency.client.gui.widget.button.inventory.TeamManagerButton;
import java.util.List;
import lain.mods.cos.impl.ModConfigs;
import lain.mods.cos.impl.ModObjects;
import lain.mods.cos.impl.client.gui.GuiCosArmorButton;
import lain.mods.cos.impl.client.gui.GuiCosArmorInventory;
import lain.mods.cos.impl.network.packet.PacketOpenCosArmorInventory;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.PacketDistributor;
import top.theillusivec4.curios.client.CuriosClientConfig;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.network.NetworkHandler;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

/**
 * Buttons on the player's inventory screens ({@code [screens]} config):
 * <ul>
 * <li>Lightman's Currency's Team Manager and notification buttons are taken off both inventories
 * (creative-compat-publish #45, #51). The Team Manager has no other way in, so it gets a key; notifications are still
 * written to the chat. The button for ejected items stays: it shows only while there are some to take back.</li>
 * <li>The Curios screen gets Cosmetic Armor's button and the Cosmetic Armor screen gets Curios' button, each where its
 * own mod puts it on the inventory, so the two screens open from each other (#46).</li>
 * </ul>
 * Each half is a nested class, loaded only with its mods.
 */
public final class InventoryButtons {

	private InventoryButtons() {
	}

	public static void register(IEventBus modEventBus) {
		ModList mods = ModList.get();
		if (mods.isLoaded("lightmanscurrency")) Lightmans.register(modEventBus);
		if (mods.isLoaded("curios") && mods.isLoaded("cosmeticarmorreworked")) {
			MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ScreenEvent.Init.Post.class, Toggle::onInit);
		}
	}

	private static final class Lightmans {

		private static final KeyMapping TEAM_MANAGER = new KeyMapping("key.creativecompat.team_manager",
				KeyConflictContext.IN_GAME, KeyModifier.ALT, InputConstants.Type.KEYSYM, InputConstants.KEY_T, "key.categories.inventory");

		static void register(IEventBus modEventBus) {
			modEventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(TEAM_MANAGER));
			// LOWEST: after Lightman's Currency has added them
			MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.Init.Post.class, Lightmans::onInit);
			MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, Lightmans::onTick);
		}

		private static void onInit(ScreenEvent.Init.Post event) {
			if (!CompatConfig.SCREENS.hideLightmansButtons.get()) return;
			if (!(event.getScreen() instanceof InventoryScreen) && !(event.getScreen() instanceof CreativeModeInventoryScreen)) return;
			for (GuiEventListener widget : List.copyOf(event.getListenersList())) {
				if (!(widget instanceof TeamManagerButton) && !(widget instanceof NotificationButton)) continue;
				event.removeListener(widget);
				// the mod asks its last button for the tooltip, removed or not
				((AbstractWidget) widget).visible = false;
				((AbstractWidget) widget).active = false;
			}
		}

		private static void onTick(TickEvent.ClientTickEvent event) {
			if (event.phase != TickEvent.Phase.END) return;
			while (TEAM_MANAGER.consumeClick()) {
				Minecraft mc = Minecraft.getInstance();
				if (mc.player != null && mc.screen == null) LightmansCurrency.PROXY.openTeamManager();
			}
		}
	}

	private static final class Toggle {

		static void onInit(ScreenEvent.Init.Post event) {
			if (!CompatConfig.SCREENS.curiosCosmeticButtons.get()) return;
			if (event.getScreen() instanceof CuriosScreen screen) {
				if (ModConfigs.CosArmorGuiButton_Hidden.get()) return;
				AbstractContainerScreen<?> gui = screen;
				event.addListener(new GuiCosArmorButton(gui.getGuiLeft() + ModConfigs.CosArmorGuiButton_Left.get(),
						gui.getGuiTop() + ModConfigs.CosArmorGuiButton_Top.get(), 10, 10, Component.translatable("cos.gui.buttoncos"),
						button -> ModObjects.network.sendToServer(new PacketOpenCosArmorInventory()), null));
			} else if (event.getScreen() instanceof GuiCosArmorInventory) {
				if (CuriosClientConfig.CLIENT.enableButton.get())
					event.addListener(new CuriosButton((AbstractContainerScreen<?>) event.getScreen()));
			}
		}
	}

	/** Curios' own inventory button (its class opens only from its own screens): same art, place and packet. */
	private static final class CuriosButton extends ImageButton {
		private static final ResourceLocation SHEET = new ResourceLocation("curios", "textures/gui/inventory.png");
		private static final int SIZE = 14;
		private static final int ART_X = 50;
		/** Curios measures the button's y offset from here. */
		private static final int Y = 83;

		private final AbstractContainerScreen<?> screen;

		CuriosButton(AbstractContainerScreen<?> screen) {
			super(0, 0, SIZE, SIZE, ART_X, 0, SIZE, SHEET, button -> open());
			this.screen = screen;
			place();
		}

		private static void open() {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			// the held item goes along, as with Curios' own button; the server keeps its own copy of it
			ItemStack held = mc.player.containerMenu.getCarried();
			mc.player.containerMenu.setCarried(ItemStack.EMPTY);
			NetworkHandler.INSTANCE.send(PacketDistributor.SERVER.noArg(), new CPacketOpenCurios(held));
		}

		/** The recipe book moves the inventory, so the place is taken again every frame. */
		private void place() {
			Tuple<Integer, Integer> offset = CuriosScreen.getButtonOffset(false);
			this.x = screen.getGuiLeft() + offset.getA();
			this.y = screen.getGuiTop() + offset.getB() + Y;
		}

		@Override
		public void render(PoseStack pose, int mouseX, int mouseY, float partialTicks) {
			place();
			super.render(pose, mouseX, mouseY, partialTicks);
		}
	}
}
