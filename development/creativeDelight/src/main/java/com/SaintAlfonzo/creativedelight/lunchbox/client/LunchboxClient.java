package com.SaintAlfonzo.creativedelight.lunchbox.client;

import java.util.List;
import java.util.Objects;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.SaintAlfonzo.creativedelight.lunchbox.LunchboxOrder;
import com.SaintAlfonzo.creativedelight.lunchbox.Lunchboxes;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainer;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lunchbox looks, client side. Two item properties drive the model overrides in
 * kubejs/assets/solapplepie/models/item/ (written by tools/gen_lunchbox_looks.py):
 * {@code creativedelight:lunchbox_skin} (position in {@link Lunchboxes#SKINS} + 1, 0 = own look) and
 * {@code creativedelight:lunchbox_dyed} (1 when dyed). A dyed look's layer 0 is the greyscale base and
 * gets the dye color; layer 1 (outline and latches) is left as drawn. Called from
 * {@code CreativeEngineering.ClientModEvents} when Spice of Life is loaded.
 */
public final class LunchboxClient {

	public static final ResourceLocation SKIN = new ResourceLocation(CreativeDelight.MOD_ID, "lunchbox_skin");
	public static final ResourceLocation DYED = new ResourceLocation(CreativeDelight.MOD_ID, "lunchbox_dyed");

	private LunchboxClient() {}

	private static List<Item> boxes() {
		return Lunchboxes.TIERS.stream().filter(ForgeRegistries.ITEMS::containsKey)
				.map(ForgeRegistries.ITEMS::getValue).filter(Objects::nonNull).toList();
	}

	public static void setup(FMLClientSetupEvent event) {
		MinecraftForge.EVENT_BUS.addListener(LunchboxClient::onScreenInit);
		event.enqueueWork(() -> {
			for (Item box : boxes()) {
				ItemProperties.register(box, SKIN, (stack, level, entity, seed) -> Lunchboxes.skinIndex(stack));
				ItemProperties.register(box, DYED, (stack, level, entity, seed) -> Lunchboxes.isDyed(stack) ? 1.0F : 0.0F);
			}
		});
	}

	/** The eating order button above the box's screen, at its right end; a click goes to the next order. */
	private static void onScreenInit(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof FoodContainerScreen screen)) return;
		FoodContainer menu = screen.getMenu();
		int width = 0;
		for (LunchboxOrder order : LunchboxOrder.values()) {
			width = Math.max(width, Minecraft.getInstance().font.width(Component.translatable(order.key())) + 12);
		}
		int x = screen.getGuiLeft() + screen.getXSize() - width;
		event.addListener(new Button(x, Math.max(0, screen.getGuiTop() - 22), width, 20,
				Component.translatable(LunchboxOrder.of(menu.containerItem).key()), button -> {
					Minecraft mc = Minecraft.getInstance();
					if (mc.player == null || mc.gameMode == null) return;
					LunchboxOrder next = LunchboxOrder.of(menu.containerItem).next();
					// the menu's own box first (the server's copy may not come back while the screen is open), then the server
					if (!menu.clickMenuButton(mc.player, next.ordinal())) return;
					mc.gameMode.handleInventoryButtonClick(menu.containerId, next.ordinal());
					button.setMessage(Component.translatable(next.key()));
				}));
	}

	public static void onItemColors(RegisterColorHandlersEvent.Item event) {
		event.register((stack, tint) -> {
			if (tint != 0 || !Lunchboxes.showsLunchboxLook(stack)) return -1;
			int color = Lunchboxes.getColor(stack);
			return color < 0 ? -1 : color;
		}, boxes().toArray(new Item[0]));
	}
}
