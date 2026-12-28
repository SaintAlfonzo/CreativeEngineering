package com.SaintAlfonzo.creativeequipment.gear.client;

import com.SaintAlfonzo.creativeequipment.gear.GrindstoneRename;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The name box in the grindstone screen, below the result slot. Shown while exactly one item is in the input slots; it
 * starts without the focus, so the inventory key still closes the screen until the box is clicked.
 */
public final class GrindstoneNameBox {

	private static final int LEFT = 88;
	private static final int TOP = 56;
	private static final int WIDTH = 80;
	private static final int HEIGHT = 12;

	private static GrindstoneScreen screen;
	private static EditBox box;
	private static ItemStack shown = ItemStack.EMPTY;
	private static boolean filling;

	private GrindstoneNameBox() {
	}

	@SubscribeEvent
	public static void onInit(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof GrindstoneScreen grindstone)) {
			return;
		}
		// A resize calls this again for the same screen: the text typed so far stays.
		String typed = grindstone == screen && box != null ? box.getValue() : null;
		EditBox made = new EditBox(Minecraft.getInstance().font, grindstone.getGuiLeft() + LEFT, grindstone.getGuiTop() + TOP,
				WIDTH, HEIGHT, Component.translatable("creativeequipment.grindstone.name"));
		made.setMaxLength(GrindstoneRename.MAX_LENGTH);
		if (typed == null) {
			shown = ItemStack.EMPTY;
			made.setVisible(false);
		} else {
			made.setValue(typed);
			made.moveCursorToStart();
			made.setVisible(!shown.isEmpty());
		}
		made.setResponder(GrindstoneNameBox::typed);
		screen = grindstone;
		box = made;
		event.addListener(made);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || box == null) {
			return;
		}
		if (Minecraft.getInstance().screen != screen) {
			if (Minecraft.getInstance().screen == null) {
				screen = null;
				box = null;
				shown = ItemStack.EMPTY;
			}
			return;
		}
		ItemStack input = input();
		if (!GrindstoneRename.sameItem(shown, input)) {
			shown = input.copy();
			filling = true;
			box.setValue(input.isEmpty() ? "" : input.getHoverName().getString());
			box.moveCursorToStart();
			filling = false;
			box.setVisible(!input.isEmpty());
			box.setFocus(false);
		}
		box.tick();
	}

	private static ItemStack input() {
		return GrindstoneRename.single(screen.getMenu().getSlot(0).getItem(), screen.getMenu().getSlot(1).getItem());
	}

	private static void typed(String text) {
		ItemStack input = input();
		if (filling || input.isEmpty()) {
			return;
		}
		// Back at the item's own name: nothing to rename.
		String name = !input.hasCustomHoverName() && text.equals(input.getHoverName().getString()) ? "" : text;
		((GrindstoneRename.Menu) screen.getMenu()).creativeequipment$setName(name);
		GrindstoneRename.sendName(screen.getMenu().containerId, name);
	}

	/** While the box has the focus, every key but Escape belongs to it: the inventory key must not close the screen. */
	@SubscribeEvent
	public static void onKey(ScreenEvent.KeyPressed.Pre event) {
		if (box != null && event.getScreen() == screen && box.canConsumeInput() && event.getKeyCode() != InputConstants.KEY_ESCAPE) {
			box.keyPressed(event.getKeyCode(), event.getScanCode(), event.getModifiers());
			event.setCanceled(true);
		}
	}
}
